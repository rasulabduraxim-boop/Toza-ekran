package uz.toza

import android.content.SharedPreferences

// tartib: uz|ru|en|kaa|kk|ky
private val table = """
welcome=Xush kelibsiz!|Добро пожаловать!|Welcome!|Xosh keldińiz!|Қош келдіңіз!|Кош келиңиз!
pin=Parol|Пароль|Password|Parol|Құпиясөз|Сырсөз
new=Yangi parol (kamida 4 raqam)|Новый пароль (от 4 цифр)|New password (4+ digits)|Jańa parol (keminde 4 san)|Жаңа құпиясөз (4+ сан)|Жаңы сырсөз (4+ сан)
repeat=Parolni takrorlang|Повторите пароль|Repeat password|Paroldi qaytalań|Құпиясөзді қайталаңыз|Сырсөздү кайталаңыз
old=Eski parol|Старый пароль|Old password|Eski parol|Ескі құпиясөз|Эски сырсөз
mismatch=Parollar mos emas yoki qisqa|Пароли не совпадают или коротки|Passwords differ or too short|Paroller sáykes emes|Құпиясөздер сәйкес емес|Сырсөздөр дал келбейт
forgot=Diqqat! Parolni unutsangiz, telefonni zavod holatiga qaytarishga to‘g‘ri kelishi mumkin.|Внимание! Забыв пароль, возможно, придётся сбросить телефон.|Warning! If you forget it, you may need to reset the phone.|Dıqqat! Paroldi umıtsańız, telefondı sbros etiwge tuwra keliwi múmkin.|Назар аударыңыз! Ұмытсаңыз, телефонды қалпына келтіру қажет болуы мүмкін.|Көңүл буруңуз! Унутсаңыз, телефонду баштапкы абалга кайтарууга туура келиши мүмкүн.
save=Saqlash|Сохранить|Save|Saqlaw|Сақтау|Сактоо
enter=Kirish|Войти|Sign in|Kiriw|Кіру|Кирүү
bio=Barmoq izi / yuz|Отпечаток / лицо|Fingerprint / face|Barmaq izi / júz|Саусақ ізі / бет|Манжа изи / жүз
enable=Filtrni yoqish|Включить фильтр|Enable filter|Filtrdi qosıw|Сүзгіні қосу|Чыпканы күйгүзүү
battery=Fonda to‘xtab qolmasin|Не отключать в фоне|Keep running|Fonda toqtamasın|Фонда тоқтамасын|Фондо токтобосун
guide=Qo‘llanma|Инструкция|Guide|Qollanba|Нұсқаулық|Колдонмо
lang=Tilni o‘zgartirish|Сменить язык|Change language|Tildi ózgertiw|Тілді өзгерту|Тилди өзгөртүү
notify=Bloklanganda bildirishnoma|Уведомление при блокировке|Notify when blocked|Bloklanǵanda xabar|Бұғатталғанда хабарлау|Бөгөттөлгөндө билдирүү
admin=O‘chirishdan himoya|Защита от удаления|Uninstall protection|Óshiriwden qorǵaw|Жоюдан қорғау|Өчүрүүдөн коргоо
change=Parolni o‘zgartirish|Изменить пароль|Change password|Paroldi ózgertiw|Құпиясөзді өзгерту|Сырсөздү өзгөртүү
kids=Shorts/Reels yopiq|Shorts/Reels закрыты|Block Shorts/Reels|Shorts/Reels jabıq|Shorts/Reels жабық|Shorts/Reels жабык
low=Yengil daraja|Лёгкий уровень|Light level|Jeńil dáreje|Жеңіл деңгей|Жеңил деңгээл
mid=O‘rta daraja|Средний уровень|Medium level|Orta dáreje|Орташа деңгей|Орто деңгээл
high=Yuqori daraja|Высокий уровень|High level|Joqarı dáreje|Жоғары деңгей|Жогорку деңгээл
test=Diqqat: dastur hozir sinov (test) rejimida ishlamoqda.|Внимание: приложение работает в тестовом режиме.|Note: this app is in test mode.|Dıqqat: baǵdarlama sınaq rejiminde.|Назар аударыңыз: қолданба сынақ режимінде.|Эскертүү: колдонмо сыноо режиминде.
thanks=Farzandlar xavfsizligi uchun bizni tanlaganingizga rahmat! Dastur bepul. Xohlasangiz, uni rivojlantirishga ixtiyoriy yordam berish mumkin.|Спасибо, что заботитесь о детях с нами! Приложение бесплатное, поддержать его можно добровольно.|Thank you for protecting children with us! The app is free; donations are optional.|Balalar qáwipsizligi ushın bizdi tańlaǵanıńızǵa raxmet! Baǵdarlama biypul, járdem ıqtıyarlı.|Балалар қауіпсіздігі үшін бізді таңдағаныңызға рахмет! Қолданба тегін, қолдау ерікті.|Балдардын коопсуздугу үчүн бизди тандаганыңызга рахмат! Колдонмо акысыз, жардам ыктыярдуу.
donate=Yordam berish|Поддержать|Donate|Donat|Қолдау|Колдоо
cont=Davom etish|Продолжить|Continue|Dawam etiw|Жалғастыру|Улантуу
contact=Telegram orqali murojaat|Написать в Telegram|Contact on Telegram|Telegram arqalı múrájat|Telegram арқылы хабарласу|Telegram аркылуу кайрылуу
back=Orqaga|Назад|Back|Artqa|Артқа|Артка
locked=Bloklandi. Ota-ona parolini kiriting.|Заблокировано. Введите родительский пароль.|Locked. Enter the parent password.|Bloklandı. Ata-ana parolin kirgiziń.|Бұғатталды. Ата-ана құпиясөзін енгізіңіз.|Бөгөттөлдү. Ата-эненин сырсөзүн киргизиңиз.
settings=Sozlamalar uchun parolni kiriting.|Введите пароль для настроек.|Enter the password for settings.|Sazlawlar ushın parol kirgiziń.|Параметрлер үшін құпиясөз енгізіңіз.|Жөндөөлөр үчүн сырсөз киргизиңиз.
open=Ochish|Открыть|Unlock|Ashıw|Ашу|Ачуу
exit=Chiqish|Выйти|Exit|Shıǵıw|Шығу|Чыгуу
wrong=Parol xato|Неверный пароль|Wrong password|Parol qáte|Құпиясөз қате|Сырсөз ката
wait=Kuting (soniya):|Подождите (сек):|Wait (seconds):|Kútiń (sekund):|Күтіңіз (сек):|Күтүңүз (сек):
adminWhy=Bolalarni ruxsatsiz kontentdan himoya qilish uchun dasturni o‘chirishga qarshi himoya.|Защита приложения от удаления ради безопасности ребёнка.|Protects the app from being removed, for child safety.|Balanı qorǵaw ushın baǵdarlamanı óshiriwden saqlaw.|Баланы қорғау үшін қолданбаны жоюдан сақтау.|Баланы коргоо үчүн колдонмону өчүрүүдөн сактоо.
filterStatus=Filtr xizmati|Служба фильтра|Filter service|Filtr xizmeti|Сүзгі қызметі|Чыпка кызматы
beforeEnable=Diqqat! Filtrni yoqishdan keyin, nomaqbul video o‘tkazilsa-yu orqaga qaytarilsa, bu sanaladi. 5 marta qaytarilsa, dastur bloklanadi.|Внимание! После включения фильтра возврат к пропущенному видео считается. На 5-й раз — блокировка.|Warning! After enabling, going back to a skipped video is counted. On the 5th time, it locks.|Dıqqat! Filtr qosılǵannan soń, ótkerilgen videoǵa qaytıw esapqa alınadı. 5-inshi ret bloklanadı.|Назар аударыңыз! Сүзгі қосылғаннан кейін өткізілген видеоға қайту саналады. 5-ші рет бұғатталады.|Көңүл буруңуз! Чыпка күйгөндөн кийин өткөрүлгөн видеого кайтуу эсептелет. 5-жолу бөгөттөлөт.
timers=Boshqa ilovalarga vaqt chegarasi|Лимит времени для других приложений|Time limits for other apps|Basqa qosımşalarǵa waqıt sheklewi|Басқа қолданбаларға уақыт шегі|Башка колдонмолорго убакыт чеги
timeUp=Vaqt tugadi|Время вышло|Time is up|Waqıt tawsıldı|Уақыт бітті|Убакыт бүттү
safeRemove=Dasturni o‘chirishga tayyorlash|Подготовка к удалению|Prepare for removal|Óshiriwge tayarlaw|Жоюға дайындау|Жоюга даярдоо
safeRemoveText=Parolni kiritsangiz, himoya o‘chiriladi va Maxsus imkoniyatlar sahifasi ochiladi. U yerda filtrni o‘zingiz o‘chiring, shundan keyingina dasturni oddiy usulda o‘chirishingiz mumkin.|Введите пароль — защита отключится и откроется страница спецвозможностей. Отключите фильтр там, затем удалите приложение обычным способом.|Enter the password to remove protection and open Accessibility settings. Turn the filter off there, then uninstall normally.|Paroldi kiritiwińiz menen qorǵaw óshedi hám arnawlı imkaniyatlar betin ashadı. Filtrdi sol jerde óshiriń, sodan soń ádetegidey óshiriń.|Құпиясөзді енгізсеңіз, қорғау өшеді және арнайы мүмкіндіктер беті ашылады. Сүзгіні сол жерде өшіріңіз, содан кейін әдеттегідей жойыңыз.|Сырсөздү киргизсеңиз, коргоо өчөт жана атайын мүмкүнчүлүктөр бети ачылат. Чыпканы ошол жерден өчүрүңүз, андан кийин кадимкидей жойуңуз.
safeRemoveDone=Himoya o‘chirildi. Endi "Toza Ekran"ni o‘chiring, keyin dasturni oddiy usulda o‘chirishingiz mumkin.|Защита отключена. Теперь отключите «Toza Ekran» и удалите приложение.|Protection is off. Now disable "Toza Ekran" and uninstall.|Qorǵaw óshirildi. Endi "Toza Ekran"di óshiriń hám baǵdarlamanı óshiriń.|Қорғау өшірілді. Енді "Toza Ekran"ды өшіріңіз, содан соң жойыңыз.|Коргоо өчүрүлдү. Эми "Toza Ekran"ды өчүрүңүз, андан соң жойуңуз.
settingsGuard=Kuchli himoya: Sozlamalarni cheklash|Усиленная защита: ограничить настройки|Strong protection: restrict Settings|Kúshli qorǵaw: Sazlawlardı sheklew|Күшті қорғау: Параметрлерді шектеу|Күчтүү коргоо: Параметрлерди чектөө
settingsGuardInfo=Yoqilsa: bola Sozlamalarga kirishga urinish qilsa ham, parolsiz hich narsani o‘chira olmaydi — hatto Sozlamalarning o‘zi yopiladi. Chalkashlik bo‘lsa (masalan, Sozlamalarga kirib bo‘lmasa), buni o‘chiring.|Если включено: даже сами Настройки будут закрываться без пароля. При проблемах — выключите эту опцию.|If on, even Settings itself closes without the password. If it causes trouble, turn it off.|Qosılsa: Sazlawlardıń ózi de parolsiz jabıladı. Máseleler bolsa, buny óshiriń.|Қосылса: Параметрлердің өзі де құпиясөзсіз жабылады. Мәселе болса, мұны өшіріңіз.|Күйгүзүлсө: Параметрлердин өзү да сырсөзсүз жабылат. Көйгөй болсо, муну өчүрүңүз.
recoveryTitle=Qayta tiklash kaliti|Код восстановления|Recovery key|Qalpına keltiriw kodı|Қалпына келтіру коды|Калыбына келтирүү коду
recoveryWarn=Bu kalitni yozib qo‘ying (skrinshot qiling). Parolni unutsangiz, faqat shu kalit bilan ilovaga kirishingiz mumkin. U faqat shu telefonda ishlaydi va qayta ko‘rsatilmaydi.|Запишите этот код (сделайте скриншот). Если забудете пароль, войти можно только по нему. Он работает только на этом телефоне и больше не покажется.|Write this down (screenshot it). If you forget the password, only this key gets you back in. It works only on this phone and won't be shown again.|Bul kodtı jazıp qoyıń (skrinshot alıń). Paroldi umıtsańız, tek usı kod menen kiriwińiz múmkin. Ol tek usı telefonda isleydi hám qayta kórsetilmeydi.|Осы кодты жазып қойыңыз (скриншот жасаңыз). Құпиясөзді ұмытсаңыз, тек осы код арқылы кіре аласыз. Ол тек осы телефонда жұмыс істейді және қайта көрсетілмейді.|Бул кодду жазып коюңуз (скриншот алыңыз). Сырсөздү унутсаңыз, ушул код менен гана кире аласыз. Ал бул телефондо гана иштейт жана кайра көрсөтүлбөйт.
recoveryGot=Yozib oldim, davom etish|Записал, продолжить|Saved it, continue|Jazıp aldım, dawam etiw|Жаздым, жалғастыру|Жаздым, улантуу
""".trim().lines().associate { it.substringBefore('=') to it.substringAfter('=').split('|') }

private val codes = listOf("uz", "ru", "en", "kaa", "kk", "ky")

fun tr(p: SharedPreferences, key: String): String =
    table.getValue(key)[maxOf(0, codes.indexOf(p.getString("lang", "uz")))]
