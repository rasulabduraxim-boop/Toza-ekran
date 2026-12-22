package uz.toza

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Bitmap
import android.graphics.Path
import android.os.Handler
import android.os.Looper
import android.view.Display
import android.view.accessibility.AccessibilityEvent
import android.widget.Toast
import ai.onnxruntime.OnnxTensor
import ai.onnxruntime.OrtEnvironment
import ai.onnxruntime.OrtSession
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.content.Intent
import android.graphics.PixelFormat
import android.os.PowerManager
import android.view.Gravity
import android.view.WindowManager
import android.widget.ImageView
import android.widget.TextView
import android.graphics.Color
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import java.nio.FloatBuffer
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import java.util.concurrent.Executors

class FilterService : AccessibilityService() {
    private val apps = setOf(
        "com.instagram.android",
        "com.google.android.youtube",
        "org.telegram.messenger",
        "org.telegram.messenger.web",
        "com.zhiliaoapp.musically",   // TikTok
        "com.ss.android.ugc.trill",
        "com.lemon.lvoverseas",       // CapCut
        "video.like",
        "com.android.chrome", "com.sec.android.app.sbrowser", "org.mozilla.firefox",
        "com.opera.browser", "com.UCMobile.intl", "com.brave.browser"
    )
    private val threshold = 0.4f   // kichraytirsangiz, filtr qattiqlashadi
    private val worker = Executors.newSingleThreadExecutor()
    private val handler = Handler(Looper.getMainLooper())
    private val env = OrtEnvironment.getEnvironment()
    private lateinit var model: OrtSession
    private var sexyHits = 0
    // ichki kiyim / cho‘milish kiyimini baholovchi ikkinchi model
    private val sexyModel by lazy {
        val bytes = assets.open("nsfw.tflite").readBytes()
        val buffer = java.nio.ByteBuffer.allocateDirect(bytes.size)
            .order(java.nio.ByteOrder.nativeOrder())
        buffer.put(bytes)
        buffer.rewind()
        org.tensorflow.lite.Interpreter(buffer)
    }

    // ichki kiyim barcha rejimda ushlanadi; kichik ko‘rinmasligi uchun bo‘laklab tekshiriladi
    private fun isSexy(screen: Bitmap): Boolean {
        val (sexyMin, need) = when (mode()) {
            0 -> 0.8f to 2
            1 -> 0.65f to 2
            else -> 0.5f to 1
        }
        var hit = false
        for (r in listOf(body(screen)) + tiles(screen, 1f)) {
            val crop = Bitmap.createBitmap(screen, r.left, r.top, r.width(), r.height())
            val small = Bitmap.createScaledBitmap(crop, 224, 224, true)
            val pixels = IntArray(224 * 224)
            small.getPixels(pixels, 0, 224, 0, 0, 224, 224)
            val input = java.nio.ByteBuffer.allocateDirect(224 * 224 * 3 * 4)
                .order(java.nio.ByteOrder.nativeOrder())
            for (p in pixels)
                for (shift in intArrayOf(16, 8, 0)) input.putFloat((p shr shift and 255) / 255f)
            val out = Array(1) { FloatArray(5) }  // drawings, hentai, neutral, porn, sexy
            sexyModel.run(input, out)
            if (out[0][4] > sexyMin || out[0][3] > 0.7f) { hit = true; break }
        }
        // oddiy videolarni adashtirmaslik uchun ketma-ket kadr talab qilinadi
        sexyHits = if (hit) sexyHits + 1 else 0
        if (sexyHits < need) return false
        sexyHits = 0
        return true
    }
    private var current = ""
    private val lock by lazy { Lock(this) }
    private val reader by lazy { TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS) }
    private val badWords by lazy {
        assets.open("words.txt").bufferedReader().readLines()
            .map { normalize(it).trim() }.filter { it.isNotEmpty() }
    }
    private var pausedUntil = 0L

    private val loop = object : Runnable {
        override fun run() {
            var delay = 3000L
            try {
                if (getSystemService(PowerManager::class.java).isInteractive) delay = tick()
            } catch (e: Exception) { report(e.toString()) }
            handler.postDelayed(this, delay)
        }
    }

    private fun tick(): Long {
            val active = rootInActiveWindow?.packageName?.toString() ?: ""
            current = active
            if (lock.shown && active.isNotEmpty() && active != packageName && active !in apps &&
                    !active.contains("honeyboard") && !active.contains("inputmethod")) {
                lock.hide()
            } else if (active in apps) {
                if (lock.locked) lock.show()
                else if (System.currentTimeMillis() > pausedUntil && !closeShorts()) check()
            }
            if (guard(active)) return 700L
            if (lock.locked && active in apps && !lock.shown) lock.show()
            val prefs = getSharedPreferences("toza", MODE_PRIVATE)
            val now = System.currentTimeMillis()
            val dt = if (lastTick > 0) (now - lastTick) / 1000 else 0
            lastTick = now
            if (dt in 1..10 && active.isNotEmpty() && TimerStore.addSeconds(prefs, active, dt)) {
                performGlobalAction(GLOBAL_ACTION_HOME)
                Toast.makeText(this, "⏰ ${tr(prefs, "timeUp")}", Toast.LENGTH_LONG).show()
            }
            badge(active in apps && !lock.shown)
            return if (active in apps) 1200L else 500L
    }


    // ishlayotganini bildiruvchi belgi; bosilsa ilova ochiladi
    private var icon: ImageView? = null
    private fun badge(show: Boolean) {
        val wm = getSystemService(WindowManager::class.java)
        if (show && icon == null) {
            icon = ImageView(this).apply {
                setImageResource(R.drawable.icon)
                alpha = 0.7f
                setOnClickListener {
                    startActivity(Intent(context, MainActivity::class.java)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                }
            }
            val place = WindowManager.LayoutParams(90, 90,
                WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE, PixelFormat.TRANSLUCENT)
            place.gravity = Gravity.START or Gravity.CENTER_VERTICAL
            wm.addView(icon, place)
        } else if (!show && icon != null) {
            wm.removeView(icon)
            icon = null
        }
    }

    override fun onServiceConnected() {
        persistentNotice()
        model = env.createSession(assets.open("320n.onnx").readBytes())
        handler.post(loop)
    }

    // Reels / Shorts ochilsa, orqaga qaytaradi (ogohlantirish sanalmaydi)
    private fun closeShorts(): Boolean {
        if (!getSharedPreferences("toza", MODE_PRIVATE).getBoolean("kids", false)) return false
        val root = rootInActiveWindow ?: return false
        val ids = listOf(
            "com.google.android.youtube:id/reel_recycler",
            "com.instagram.android:id/clips_viewer_view_pager")
        if (ids.none { id -> root.findAccessibilityNodeInfosByViewId(id).any { it.isVisibleToUser } })
            return false
        performGlobalAction(GLOBAL_ACTION_BACK)
        pausedUntil = System.currentTimeMillis() + 1500
        Toast.makeText(this, "Bolalar rejimida yopiq", Toast.LENGTH_SHORT).show()
        return true
    }

    private val frames = mutableListOf<IntArray>()
    private var since = 0L
    private var changed = false

    private fun inReels(): Boolean {
        val root = rootInActiveWindow ?: return false
        return listOf("com.google.android.youtube:id/reel_recycler",
            "com.instagram.android:id/clips_viewer_view_pager")
            .any { id -> root.findAccessibilityNodeInfosByViewId(id).any { it.isVisibleToUser } }
    }

    // video boshidagi kadr qaytsa, demak video tugab qaytadan boshlangan
    private fun autoNext(screen: Bitmap) {
        if (!getSharedPreferences("toza", MODE_PRIVATE).getBoolean("auto", false) || !inReels()) {
            frames.clear()
            return
        }
        val mid = Bitmap.createBitmap(screen, 0, screen.height / 5, screen.width * 4 / 5, screen.height / 2)
        val t = IntArray(256)
        Bitmap.createScaledBitmap(mid, 16, 16, true).getPixels(t, 0, 16, 0, 0, 16, 16)
        for (i in t.indices) t[i] = ((t[i] shr 16 and 255) + (t[i] shr 8 and 255) + (t[i] and 255)) / 3
        val now = System.currentTimeMillis()
        if (frames.isEmpty()) { since = now; changed = false }
        val diffs = frames.take(3).map { old -> t.indices.sumOf { kotlin.math.abs(t[it] - old[it]) } / 256 }
        if (diffs.isNotEmpty() && diffs.min() > 25) changed = true
        val looped = changed && now - since > 6000 && diffs.min() < 8
        frames.add(t)
        if (looped || now - since > 90000) {
            frames.clear()
            swipeUp()
        }
    }

    private fun swipeUp() {
        val m = resources.displayMetrics
        val path = Path().apply {
            moveTo(m.widthPixels / 2f, m.heightPixels * 0.75f)
            lineTo(m.widthPixels / 2f, m.heightPixels * 0.25f)
        }
        dispatchGesture(GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(path, 0, 200)).build(), null, null)
    }

    private var lastTick = 0L
    private var reported = 0L
    private fun report(message: String) {
        if (System.currentTimeMillis() - reported < 10000) return
        reported = System.currentTimeMillis()
        handler.post { Toast.makeText(this, "XATO: ${message.take(150)}", Toast.LENGTH_LONG).show() }
    }

    // Sozlamalarda Toza Ekran sahifasi parolsiz ochilsa, chiqarib yuboradi
    private fun guard(active: String): Boolean {
        val prefs = getSharedPreferences("toza", MODE_PRIVATE)
        if (!prefs.getBoolean("settingsGuard", true)) return false
        if (!(active.contains("settings") || active.contains("packageinstaller") ||
                active.contains("accessibility"))) return false
        if (!lock.locked && System.currentTimeMillis() < prefs.getLong("allow", 0)) return true
        // o‘rnatuvchi oynasi faqat Toza Ekran haqida bo‘lsa yopiladi
        if (active.contains("packageinstaller") &&
            rootInActiveWindow?.findAccessibilityNodeInfosByText("Toza Ekran").isNullOrEmpty()) return false
        badge(false)
        lock.show(settings = true)
        return true
    }

    // ekran ustidagi katta ogohlantirish, 6 soniya turadi
    private fun banner(message: String) {
        val wm = getSystemService(WindowManager::class.java)
        val view = TextView(this).apply {
            text = message
            textSize = 18f
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.parseColor("#B91C1C"))
            setPadding(40, 40, 40, 40)
            gravity = Gravity.CENTER
        }
        val place = WindowManager.LayoutParams(-1, -2,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE, PixelFormat.TRANSLUCENT)
        place.gravity = Gravity.TOP
        wm.addView(view, place)
        handler.postDelayed({ wm.removeView(view) }, 6000)
    }

    // har doim ko'rinadigan, o'chirib bo'lmaydigan ogohlantirish: yashirincha
    // nazorat qilishning oldini olish uchun — kim qurilmani ushlab tursa ham bilib tursin
    private fun persistentNotice() {
        val nm = getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(
            NotificationChannel("active", "Toza Ekran faol", NotificationManager.IMPORTANCE_LOW))
        nm.notify(2, Notification.Builder(this, "active")
            .setSmallIcon(R.drawable.icon)
            .setContentTitle("Toza Ekran faol")
            .setContentText("Ekran mazmuni ushbu qurilmada tekshirilmoqda")
            .setOngoing(true)
            .build())
    }

    private fun notice(message: String) {
        if (!getSharedPreferences("toza", MODE_PRIVATE).getBoolean("notify", true)) return
        val nm = getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(
            NotificationChannel("warn", "Toza Ekran", NotificationManager.IMPORTANCE_HIGH))
        nm.notify(1, Notification.Builder(this, "warn")
            .setSmallIcon(R.drawable.icon)
            .setContentTitle("Toza Ekran")
            .setContentText(message)
            .setStyle(Notification.BigTextStyle().bigText(message))
            .build())
    }

    private fun mode() = getSharedPreferences("toza", MODE_PRIVATE).getInt("mode", 1)
    private fun strict() = mode() == 2

    @Volatile private var busy = false

    private fun check() {
        if (busy) return  // oldingi kadr hali tekshirilmoqda
        busy = true
        takeScreenshot(Display.DEFAULT_DISPLAY, worker, object : TakeScreenshotCallback {
            override fun onSuccess(shot: ScreenshotResult) {
              try {
                val buffer = shot.hardwareBuffer
                val hw = Bitmap.wrapHardwareBuffer(buffer, shot.colorSpace)
                val soft = hw?.copy(Bitmap.Config.ARGB_8888, false)
                buffer.close()
                if (soft == null) return
                handler.post { autoNext(soft) }
                if (isBad(soft)) handler.post { remember(soft) } else checkText(soft)
              } catch (e: Throwable) { report(e.toString()) }
              finally { busy = false }
            }
            override fun onFailure(errorCode: Int) { busy = false; report("skrinshot xatosi $errorCode") }
        })
    }

    private class Face(val box: RectF, val score: Float)

    private var zoomStart = 0
    private var kissHits = 0

    // yuqori va pastki panellarsiz ekran
    private fun body(screen: Bitmap) =
        Rect(0, screen.height / 20, screen.width, screen.height - screen.height / 20)

    // ekranni ustma-ust tushadigan kvadrat bo‘laklarga bo‘ladi: uzoqdagi odam kattaroq ko‘rinadi
    private fun tiles(screen: Bitmap, part: Float): List<Rect> {
        val area = body(screen)
        val side = (minOf(area.width(), area.height()) * part).toInt()
        fun starts(length: Int): List<Int> {
            val n = maxOf(if (length > side) 2 else 1, Math.ceil(length.toDouble() / side).toInt())
            return (0 until n).map { if (n == 1) 0 else (length - side) * it / (n - 1) }
        }
        return starts(area.height()).flatMap { y ->
            starts(area.width()).map { x ->
                Rect(area.left + x, area.top + y, area.left + x + side, area.top + y + side)
            }
        }
    }

    // bitta bo‘lakni NudeNet bilan tekshiradi; yuzlarni ham yig‘adi
    private fun scan(screen: Bitmap, region: Rect, faces: MutableList<Face>): Boolean {
        val scale = 320f / maxOf(region.width(), region.height())
        val small = Bitmap.createBitmap(320, 320, Bitmap.Config.ARGB_8888)
        Canvas(small).drawBitmap(screen, region,
            RectF(0f, 0f, region.width() * scale, region.height() * scale), Paint(Paint.FILTER_BITMAP_FLAG))
        val pixels = IntArray(320 * 320)
        small.getPixels(pixels, 0, 320, 0, 0, 320, 320)
        val input = FloatBuffer.allocate(3 * 320 * 320)
        for (shift in intArrayOf(16, 8, 0))
            for (p in pixels) input.put((p shr shift and 255) / 255f)
        input.rewind()
        var found = false
        OnnxTensor.createTensor(env, input, longArrayOf(1, 3, 320, 320)).use { tensor ->
            model.run(mapOf(model.inputNames.first() to tensor)).use { result ->
                @Suppress("UNCHECKED_CAST")
                val out = (result[0].value as Array<Array<FloatArray>>)[0]
                fun top(c: Int) = out[4 + c].maxOrNull() ?: 0f
                // ochiq tana qismlari sinflari
                var best = maxOf(top(2), top(3), top(4), top(6), top(14))
                found = best > threshold
                // ichki kiyim (barcha rejim)
                if (top(0) > 0.45f || (top(16) > 0.5f && top(13) > 0.35f)) found = true
                // ochiq-sochiq kiyim
                if (mode() > 0 && (top(13) > 0.5f || top(17) > 0.55f)) found = true
                if (mode() == 2 && (top(16) > 0.45f || top(17) > 0.35f ||
                        top(13) > 0.3f || top(0) > 0.35f)) found = true
                if (mode() == 2) for (i in out[0].indices) {
                    val conf = maxOf(out[4 + 1][i], out[4 + 12][i])  // ayol va erkak yuzi
                    if (conf < 0.35f) continue
                    val cx = out[0][i] / scale + region.left
                    val cy = out[1][i] / scale + region.top
                    val w = out[2][i] / scale
                    val h = out[3][i] / scale
                    if (w < screen.width * 0.07f) continue
                    faces.add(Face(RectF(cx - w / 2, cy - h / 2, cx + w / 2, cy + h / 2), conf))
                }
            }
        }
        return found
    }

    private fun overlap(a: RectF, b: RectF): Float {
        val w = minOf(a.right, b.right) - maxOf(a.left, b.left)
        val h = minOf(a.bottom, b.bottom) - maxOf(a.top, b.top)
        if (w <= 0 || h <= 0) return 0f
        val common = w * h
        return common / (a.width() * a.height() + b.width() * b.height() - common)
    }

    // ikki yuz bir-biriga tegib tursa: o‘pishish yoki yaqin quchoqlashish
    private fun closeFaces(all: List<Face>): Boolean {
        val faces = mutableListOf<Face>()
        for (f in all.sortedByDescending { it.score })
            if (faces.none { overlap(it.box, f.box) > 0.45f }) faces.add(f)
        for (i in faces.indices) for (j in i + 1 until faces.size) {
            val a = faces[i].box
            val b = faces[j].box
            if (minOf(a.width(), b.width()) / maxOf(a.width(), b.width()) < 0.6f) continue
            val dx = a.centerX() - b.centerX()
            val dy = a.centerY() - b.centerY()
            if (Math.hypot(dx.toDouble(), dy.toDouble()) < (a.width() + b.width()) / 2 * 1.05f) return true
        }
        return false
    }

    private fun isBad(screen: Bitmap): Boolean {
        val faces = mutableListOf<Face>()
        for (r in listOf(body(screen)) + tiles(screen, 1f))
            if (scan(screen, r, faces)) return true
        // mayda bo‘laklar navbat bilan: har safar 4 tasi (batareyani tejash uchun)
        val zoom = tiles(screen, 0.6f)
        val count = minOf(4, zoom.size)
        val start = zoomStart
        zoomStart = (start + count) % zoom.size
        for (k in 0 until count)
            if (scan(screen, zoom[(start + k) % zoom.size], faces)) return true
        if (mode() == 2) {
            kissHits = if (closeFaces(faces)) kissHits + 1 else 0
            if (kissHits >= 2) { kissHits = 0; return true }
        }
        return try { isSexy(screen) } catch (e: Throwable) { report(e.toString()); false }
    }

    private fun normalize(s: String) =
        s.lowercase().replace(Regex("[‘’ʻʼ`']"), "")

    private fun checkText(screen: Bitmap) {
        reader.process(InputImage.fromBitmap(screen, 0)).addOnSuccessListener { result ->
            val words = normalize(result.text).split(Regex("[^\\p{L}]+")).joinToString(" ", " ", " ")
            val found = badWords.firstOrNull { " $it " in words }
            if (found != null) remember(screen) else checkReturn(screen)
        }
    }

    // bloklangan videolar: pastki yozuvlar va kadr "izi"
    private class Mark(val words: Set<String>, val hash: Long)
    private val seen = ArrayDeque<Mark>()

    private fun frameHash(screen: Bitmap): Long {
        val mid = Bitmap.createBitmap(screen, 0, screen.height / 5, screen.width * 4 / 5, screen.height / 2)
        val p = IntArray(72)
        Bitmap.createScaledBitmap(mid, 9, 8, true).getPixels(p, 0, 9, 0, 0, 9, 8)
        fun gray(c: Int) = (c shr 16 and 255) + (c shr 8 and 255) + (c and 255)
        var hash = 0L
        for (y in 0 until 8) for (x in 0 until 8)
            if (gray(p[y * 9 + x]) > gray(p[y * 9 + x + 1])) hash = hash or (1L shl (y * 8 + x))
        return hash
    }

    private fun readMark(screen: Bitmap, done: (Mark) -> Unit) {
        val hash = frameHash(screen)
        val part = Bitmap.createBitmap(screen, 0, (screen.height * 0.68f).toInt(),
            (screen.width * 0.8f).toInt(), (screen.height * 0.25f).toInt())
        reader.process(InputImage.fromBitmap(part, 0)).addOnCompleteListener { task ->
            // sonlar (layk, vaqt) o‘zgarib turadi, shuning uchun faqat so‘zlar
            val words = if (task.isSuccessful) normalize(task.result.text)
                .split(Regex("[^\\p{L}_.]+")).filter { it.length > 2 }.toSet()
            else emptySet()
            done(Mark(words, hash))
        }
    }

    private fun similar(a: Set<String>, b: Set<String>, minCommon: Int, min: Float): Boolean {
        val common = (a intersect b).size
        return common >= minCommon && common.toFloat() / (a union b).size >= min
    }

    private fun sameFrame(a: Long, b: Long) =
        java.lang.Long.bitCount(a) in 10..54 && java.lang.Long.bitCount(a xor b) <= 8

    private fun remember(screen: Bitmap) = readMark(screen) { mark ->
        val returned = seen.any { similar(it.words, mark.words, 2, 0.45f) || sameFrame(it.hash, mark.hash) }
        skip(mark, returned)
    }

    // orqaga qaytilganda model kadrni tanimasa ham, eslab qolingan videoni ushlaydi
    private fun checkReturn(screen: Bitmap) {
        if (seen.isEmpty() || !inReels()) return
        readMark(screen) { mark ->
            if (seen.any { similar(it.words, mark.words, 4, 0.7f) ||
                    (sameFrame(it.hash, mark.hash) && similar(it.words, mark.words, 2, 0.4f)) })
                skip(mark, true)
        }
    }

    private fun skip(mark: Mark, returned: Boolean) {
        if (System.currentTimeMillis() < pausedUntil || current !in apps || lock.locked) return
        pausedUntil = System.currentTimeMillis() + 2500
        val text = messages[getSharedPreferences("toza", MODE_PRIVATE)
            .getString("lang", "uz")] ?: messages.getValue("uz")
        if (returned) {
            // faqat orqaga qaytib ko‘rilganda sanaladi
            if (lock.warn()) {
                notice(text.second)
                lock.show()
                return
            }
        } else {
            seen.addLast(mark)
            if (seen.size > 50) seen.removeFirst()
        }
        banner(text.first.format(5 - lock.warnings()))
        if (current.startsWith("org.telegram")) {
            performGlobalAction(GLOBAL_ACTION_BACK)
            return
        }
        swipeUp()
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // foydalanuvchi boshqa videoga o‘tsa, hisobni qaytadan boshlaymiz
        if (event?.eventType == AccessibilityEvent.TYPE_VIEW_SCROLLED) frames.clear()
    }
    override fun onInterrupt() {}
    override fun onDestroy() {
        handler.removeCallbacks(loop)
        super.onDestroy()
    }
}
