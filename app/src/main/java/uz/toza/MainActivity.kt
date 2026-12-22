package uz.toza

import android.app.Activity
import android.content.SharedPreferences
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.hardware.biometrics.BiometricManager
import android.hardware.biometrics.BiometricPrompt
import android.os.CancellationSignal
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.provider.Settings
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.widget.*

// Telegram foydalanuvchi nomi (@ belgisisiz). Bo‘sh bo‘lsa, tugma ko‘rinmaydi.
private const val SUPPORT = ""

class MainActivity : Activity() {
    private val prefs by lazy { getSharedPreferences("toza", Context.MODE_PRIVATE) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (prefs.getString("lang", null) == null) chooseLang() else enter()
    }

    private var needPin = false

    // ilovadan chiqib qaytilsa, parol qayta so‘raladi
    override fun onStop() {
        super.onStop()
        if (prefs.getString("pin", null) != null) needPin = true
    }

    override fun onStart() {
        super.onStart()
        if (needPin) {
            needPin = false
            prefs.edit().remove("allow").apply()
            askPin()
        }
    }

    private fun enter() {
        if (prefs.getString("pin", null) == null) createPin() else askPin()
    }

    private fun t(k: String) = tr(prefs, k)

    private fun chooseLang(done: () -> Unit = ::enter) {
        val buttons = guides.map { (code, g) ->
            button(g.name) {
                prefs.edit().putString("lang", code).apply()
                showGuide(done)
            }
        }
        page("Til / Язык / Language", *buttons.toTypedArray())
    }

    private fun showGuide(done: () -> Unit) {
        val g = guides[prefs.getString("lang", "uz")] ?: guides.getValue("uz")
        page(g.name, label(g.text, 16f).apply { gravity = Gravity.START }, button(g.next) { done() })
    }

    private fun thanks() = page("❤", label(t("thanks"), 17f), label(t("test"), 15f),
        // karta raqami shu yerga yoziladi
        label("💳 0000 0000 0000 0000", 20f).apply { setTextIsSelectable(true) },
        button(t("cont")) { showHome() })

    private fun newPin(oldNeeded: Boolean) {

        val old = field(t("old"))
        val first = field(t("new"))
        val second = field(t("repeat"))
        val items = mutableListOf<View>()
        if (oldNeeded) items.add(old) else items.add(label(t("forgot"), 15f))
        items.add(first)
        items.add(second)
        items.add(button(t("save")) {
            val error = (if (oldNeeded) checkPin(prefs, old.text.toString()) else null)
                ?: if (first.text.length < 4 || first.text.toString() != second.text.toString())
                    t("mismatch") else null
            if (error == null) {
                prefs.edit().putString("pin", first.text.toString()).apply()
                if (oldNeeded) home() else { allow(); askNotifications(); thanks() }
            } else Toast.makeText(this, error, Toast.LENGTH_LONG).show()
        })
        if (oldNeeded) items.add(button(t("back")) { home() })
        page(t("pin"), *items.toTypedArray())
    }

    private fun createPin() {
        val key = (1..16).map { (0..9).random() }.joinToString("")
        prefs.edit().putString("recovery", hash(key)).apply()
        page(t("recoveryTitle"),
            label(t("recoveryWarn"), 15f),
            label(key, 26f).apply { setTextIsSelectable(true) },
            button(t("recoveryGot")) { newPin(false) })
    }

    // telefondagi barmoq izi yoki yuz
    private fun biometric() {
        BiometricPrompt.Builder(this)
            .setTitle("Toza Ekran")
            .setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_WEAK)
            .setNegativeButton("Parol", mainExecutor) { _, _ -> }
            .build()
            .authenticate(CancellationSignal(), mainExecutor,
                object : BiometricPrompt.AuthenticationCallback() {
                    override fun onAuthenticationSucceeded(r: BiometricPrompt.AuthenticationResult) {
                        prefs.edit().putBoolean("locked", false).putInt("warns", 0).apply()
                        home()
                    }
                })
    }

    private fun askPin() {
        val input = field(t("pin"))
        val useBio = prefs.getBoolean("bio", true) && getSystemService(BiometricManager::class.java)
            .canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_WEAK) ==
            BiometricManager.BIOMETRIC_SUCCESS
        page("Assalomu alaykum!", input, button(t("enter")) {
            val error = checkPin(prefs, input.text.toString())
            if (error == null) home() else Toast.makeText(this, error, Toast.LENGTH_SHORT).show()
            input.setText("")
        }, button(t("bio")) { biometric() }.apply {
            visibility = if (useBio) View.VISIBLE else View.GONE
        })
        if (useBio) biometric()
    }

    private fun allow() {
        prefs.edit().putLong("allow", System.currentTimeMillis() + 180000).apply()
    }

    private fun home() {
        askNotifications()
        showHome()
    }

    private fun askNotifications() {
        if (android.os.Build.VERSION.SDK_INT >= 33)
            requestPermissions(arrayOf("android.permission.POST_NOTIFICATIONS"), 1)
    }

    private fun accessibilityOn(): Boolean {
        val v = Settings.Secure.getString(contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES) ?: ""
        return v.contains("$packageName/")
    }

    private fun mark(on: Boolean) = (if (on) "✅ " else "❌ ")

    private fun adminLabel(): String {
        val on = getSystemService(DevicePolicyManager::class.java).isAdminActive(ComponentName(this, Admin::class.java))
        return mark(on) + t("admin")
    }

    private fun showHome(): Unit = page(t("test"),
        label(mark(accessibilityOn()) + t("filterStatus"), 16f),
        button(t("enable")) {
            android.app.AlertDialog.Builder(this)
                .setMessage(t("beforeEnable"))
                .setPositiveButton("OK") { _, _ ->
                    allow()
                    startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                }
                .setNegativeButton(t("back"), null).show()
        },
        button(t("battery")) {
            allow()
            startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
        },
        modes(),
        button(t("guide")) { showGuide(::showHome) },
        button(t("lang")) { chooseLang(::showHome) },
button(adminLabel()) {
            val dpm = getSystemService(DevicePolicyManager::class.java)
            val admin = ComponentName(this, Admin::class.java)
            if (dpm.isAdminActive(admin)) {
                dpm.removeActiveAdmin(admin)
                home()
            } else try {
                allow()
                startActivity(Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN)
                    .putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, admin)
                    .putExtra(DevicePolicyManager.EXTRA_ADD_EXPLANATION, t("adminWhy")))
            } catch (e: Exception) {
                Toast.makeText(this, "XATO: ${e}", Toast.LENGTH_LONG).show()
            }
        },
        button(t("change")) { newPin(true) },
        button("❤ " + t("donate")) { thanks() },
        button("✈ " + t("contact")) { contact() }.apply {
            visibility = if (SUPPORT.isEmpty()) View.GONE else View.VISIBLE
        },
        toggle(t("bio"), "bio", true),
        toggle(t("notify"), "notify", true),
        toggle(t("kids"), "kids", false),
        button(t("timers")) { timers() },
        toggle(t("settingsGuard"), "settingsGuard", true),
        label(t("settingsGuardInfo"), 13f),
        button(t("safeRemove")) { safeRemove() })

    private fun contact() {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, android.net.Uri.parse("https://t.me/$SUPPORT")))
        } catch (e: Exception) {
            Toast.makeText(this, "t.me/$SUPPORT", Toast.LENGTH_LONG).show()
        }
    }

    private fun safeRemove() {
        val input = field(t("pin"))
        page(t("safeRemove"), label(t("safeRemoveText"), 15f), input, button(t("save")) {
            if (checkPin(prefs, input.text.toString()) == null) {
                getSystemService(DevicePolicyManager::class.java)
                    .removeActiveAdmin(ComponentName(this, Admin::class.java))
                prefs.edit().putBoolean("locked", false).apply()
                android.app.AlertDialog.Builder(this).setMessage(t("safeRemoveDone"))
                    .setPositiveButton("OK") { _, _ ->
                        allow()
                        startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                    }.show()
            } else Toast.makeText(this, t("wrong"), Toast.LENGTH_SHORT).show()
        })
    }

    // boshqa ilovalarga kunlik vaqt chegarasi
    private fun timers() {
        val pkg = field("com.example.app (paket nomi)")
        val minutes = field("Daqiqa / kun")
        val list = StringBuilder()
        TimerStore.all(prefs).forEach { (p, m2) -> list.append("$p — $m2 daq/kun\n") }
        page(t("timers"), label(if (list.isEmpty()) "—" else list.toString(), 14f), pkg, minutes,
            button(t("save")) {
                val mins = minutes.text.toString().toIntOrNull()
                if (pkg.text.isNotBlank() && mins != null && mins > 0) {
                    TimerStore.set(prefs, pkg.text.toString().trim(), mins)
                    timers()
                }
            }, button(t("back")) { showHome() })
    }

    private fun modes() = RadioGroup(this).apply {
        listOf("low", "mid", "high").forEachIndexed { i, key ->
            addView(RadioButton(context).apply {
                id = 100 + i
                text = t(key)
                setTextColor(Color.WHITE)
            })
        }
        check(100 + prefs.getInt("mode", 1))
        setOnCheckedChangeListener { _, id -> prefs.edit().putInt("mode", id - 100).apply() }
    }

    private fun page(subtitle: String, vararg items: View) {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(64, 120, 64, 64)
        }
        box.addView(ImageView(this).apply { setImageResource(R.drawable.icon) },
            LinearLayout.LayoutParams(300, 300))
        box.addView(label("Toza Ekran", 30f))
        box.addView(label(subtitle, 16f))
        items.forEach {
            box.addView(it, LinearLayout.LayoutParams(-1, -2).apply { topMargin = 36 })
        }
        setContentView(ScrollView(this).apply {
            isFillViewport = true
            background = GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                intArrayOf(Color.parseColor("#064E3B"), Color.parseColor("#0F172A")))
            addView(box)
        })
    }

    private fun label(t: String, size: Float) = TextView(this).apply {
        text = t
        textSize = size
        setTextColor(Color.WHITE)
        gravity = Gravity.CENTER
    }

    private fun button(t: String, action: () -> Unit) = Button(this).apply {
        text = t
        isAllCaps = false
        setTextColor(Color.WHITE)
        background = GradientDrawable().apply {
            setColor(Color.parseColor("#059669"))
            cornerRadius = 48f
        }
        setOnClickListener { action() }
    }

    private fun field(t: String) = EditText(this).apply {
        hint = t
        setTextColor(Color.WHITE)
        setHintTextColor(Color.LTGRAY)
        gravity = Gravity.CENTER
        inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_VARIATION_PASSWORD
    }

    private fun toggle(t: String, key: String, default: Boolean) = Switch(this).apply {
        text = t
        setTextColor(Color.WHITE)
        isChecked = prefs.getBoolean(key, default)
        setOnCheckedChangeListener { _, on -> prefs.edit().putBoolean(key, on).apply() }
    }
}
