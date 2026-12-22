package uz.toza

class Guide(val name: String, val next: String, val text: String)

val guides = linkedMapOf(
"uz" to Guide("🇺🇿  O‘zbekcha", "Davom etish", """QANDAY ISHLAYDI
YouTube, Instagram va Telegram ochiqligida ekranni telefonning o‘zida tekshiradi. Nomaqbul narsa topsa, keyingi videoga o‘tkazadi. 5-marta topilganda bloklaydi, ochish uchun ota-ona paroli kerak. Ovozni eshitmaydi va 100% aniq emas.

TELEFON QAChON O‘ChIRIB QO‘YADI
• Batareyani tejash yoki «uxlayotgan ilovalar» yoqilganda.
• Ilova majburan to‘xtatilganda yoki qayta o‘rnatilganda.
• Ilova xato bilan yopilganda.

NIMA QILISh KERAK
1. Sozlamalar → Ilovalar → Toza Ekran → Batareya → Cheklanmagan.
2. Uxlayotgan ilovalar ro‘yxatida bo‘lmasin.
3. Maxsus imkoniyatlarda Toza Ekran yoqilganini tekshiring.
4. Ekranda qalqon belgisi ko‘rinmasa, o‘chirib qayta yoqing."""),
"ru" to Guide("🇷🇺  Русский", "Продолжить", """КАК РАБОТАЕТ
Пока открыты YouTube, Instagram или Telegram, приложение проверяет экран прямо на телефоне. Найдя неподходящее, переключает на следующее видео. На 5-й раз блокирует, для разблокировки нужен родительский пароль. Звук не слышит и ошибается.

КОГДА ТЕЛЕФОН ВЫКЛЮЧАЕТ
• Экономия батареи или «спящие приложения».
• Принудительная остановка или переустановка.
• Сбой приложения.

ЧТО ДЕЛАТЬ
1. Настройки → Приложения → Toza Ekran → Батарея → Без ограничений.
2. Уберите приложение из спящих.
3. Проверьте, что оно включено в спец. возможностях.
4. Если щита на экране нет, выключите и включите снова."""),
"en" to Guide("🇬🇧  English", "Continue", """HOW IT WORKS
While YouTube, Instagram or Telegram is open, the app checks the screen on the phone itself. It skips unsuitable content. The 5th time it locks, and the parent password is needed. It cannot hear sound and is not 100% accurate.

WHEN THE PHONE TURNS IT OFF
• Battery saving or sleeping apps.
• Force stop or reinstall.
• The app crashes.

WHAT TO DO
1. Settings → Apps → Toza Ekran → Battery → Unrestricted.
2. Remove it from sleeping apps.
3. Check that it is on in Accessibility.
4. If the shield is missing, turn it off and on again."""),
"kaa" to Guide("🇺🇿  Qaraqalpaqsha", "Dawam etiw", """QALAY ISLEYDI
YouTube, Instagram yamasa Telegram ashıq waqıtta ekrandı telefonnıń ózinde tekseredi. Unamsız nárse tapsa, keyingi videoǵa ótkeredi. 5-ret tabılǵanda bloklaydı, ashıw ushın ata-ana paroli kerek. Dawıstı esitpeydi hám 100% anıq emes.

TELEFON QASHAN ÓSHIRIP QOYADI
• Batareyanı únemlew yamasa uyqıdaǵı baǵdarlamalar qosılǵanda.
• Baǵdarlama májbúriy toqtatılǵanda yamasa qayta ornatılǵanda.
• Baǵdarlama qátelik penen jabılǵanda.

NE ISLEW KEREK
1. Sazlawlar → Baǵdarlamalar → Toza Ekran → Batareya → Sheklewsiz.
2. Uyqıdaǵı dizimnen alıp taslań.
3. Arnawlı imkaniyatlarda qosılǵanın tekseriń.
4. Qalqan kórinbese, óshirip qayta qosıń."""),
"kk" to Guide("🇰🇿  Қазақша", "Жалғастыру", """ҚАЛАЙ ЖҰМЫС ІСТЕЙДІ
YouTube, Instagram не Telegram ашық кезде экранды телефонның өзінде тексереді. Жағымсыз нәрсе тапса, келесі видеоға өткізеді. 5-ші рет бұғаттайды, ашу үшін ата-ана құпиясөзі керек. Дыбысты естімейді және 100% дәл емес.

ТЕЛЕФОН ҚАШАН ӨШІРЕДІ
• Батареяны үнемдеу не ұйқыдағы қолданбалар қосылғанда.
• Мәжбүрлеп тоқтатқанда не қайта орнатқанда.
• Қолданба қатемен жабылғанда.

НЕ ІСТЕУ КЕРЕК
1. Параметрлер → Қолданбалар → Toza Ekran → Батарея → Шектеусіз.
2. Ұйқыдағы тізімнен алып тастаңыз.
3. Арнайы мүмкіндіктерде қосулы екенін тексеріңіз.
4. Қалқан көрінбесе, өшіріп қайта қосыңыз."""),
"ky" to Guide("🇰🇬  Кыргызча", "Улантуу", """КАНТИП ИШТЕЙТ
YouTube, Instagram же Telegram ачык турганда экранды телефондун өзүндө текшерет. Жагымсыз нерсе тапса, кийинки видеого өткөрөт. 5-жолу бөгөттөйт, ачуу үчүн ата-эненин сырсөзү керек. Үндү укпайт жана 100% так эмес.

ТЕЛЕФОН КАЧАН ӨЧҮРӨТ
• Батареяны үнөмдөө же уктап жаткан колдонмолор күйгөндө.
• Мажбурлап токтотулганда же кайра орнотулганда.
• Колдонмо ката менен жабылганда.

ЭМНЕ КЫЛУУ КЕРЕК
1. Жөндөөлөр → Колдонмолор → Toza Ekran → Батарея → Чектөөсүз.
2. Уктоочу тизмеден алып салыңыз.
3. Атайын мүмкүнчүлүктөрдө күйүк экенин текшериңиз.
4. Калкан көрүнбөсө, өчүрүп кайра күйгүзүңүз.""")
)
