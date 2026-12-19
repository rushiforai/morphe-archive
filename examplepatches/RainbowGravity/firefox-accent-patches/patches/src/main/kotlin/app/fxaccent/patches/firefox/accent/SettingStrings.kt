package app.fxaccent.patches.firefox.accent

/**
 * The texts of the settings this patch adds to Settings > Customize, for every language Firefox 162 has.
 *
 * Each entry is: title of the switch, its summary, title of the restart button, its summary.
 * Keys are the qualifiers of the `values-*` directories of Firefox.
 */
internal object SettingStrings {

    private val EN = listOf(
        "Material You colors",
        "Use the colors of the system wallpaper and theme.",
        "Update colors",
        "Restart Firefox with the new colors, for example after changing the wallpaper or turning off Material You colors. Private tabs close.",
    )

    private val EN_GB = listOf(
        "Material You colours",
        "Use the colours of the system wallpaper and theme.",
        "Update colours",
        "Restart Firefox with the new colours, for example after changing the wallpaper or turning off Material You colours. Private tabs close.",
    )

    private val RU = listOf(
        "Цвета Material You",
        "Брать цвета из обоев и темы системы.",
        "Обновить цвета",
        "Перезапустить Firefox с новыми цветами, например после смены обоев или выключения цветов Material You. Приватные вкладки закроются.",
    )

    private val ES = listOf(
        "Colores de Material You",
        "Usar los colores del fondo de pantalla y el tema del sistema.",
        "Actualizar colores",
        "Reiniciar Firefox con los nuevos colores, por ejemplo, después de cambiar el fondo de pantalla o desactivar los colores de Material You. Se cerrarán las pestañas privadas.",
    )

    private val FR = listOf(
        "Couleurs Material You",
        "Utiliser les couleurs du fond d’écran et du thème du système.",
        "Mettre à jour les couleurs",
        "Redémarrer Firefox avec les nouvelles couleurs, par exemple après un changement de fond d’écran ou la désactivation des couleurs Material You. Les onglets privés seront fermés.",
    )

    private val FA = listOf(
        "رنگ‌های Material You",
        "استفاده از رنگ‌های تصویر زمینه و پوستهٔ سامانه.",
        "به‌روزرسانی رنگ‌ها",
        "راه‌اندازی دوبارهٔ Firefox با رنگ‌های جدید، مثلاً پس از تغییر تصویر زمینه یا خاموش کردن رنگ‌های Material You. زبانه‌های خصوصی بسته می‌شوند.",
    )

    private val UR = listOf(
        "Material You کے رنگ",
        "سسٹم کے وال پیپر اور تھیم کے رنگ استعمال کریں۔",
        "رنگ اپ ڈیٹ کریں",
        "نئے رنگوں کے ساتھ Firefox دوبارہ شروع کریں، مثلاً وال پیپر بدلنے یا Material You کے رنگ بند کرنے کے بعد۔ نجی ٹیب بند ہو جائیں گے۔",
    )

    private val PA_PK = listOf(
        "Material You دے رنگ",
        "سسٹم دے وال پیپر تے تھیم دے رنگ ورتو۔",
        "رنگ اپ ڈیٹ کرو",
        "نویں رنگاں نال Firefox مڑ شروع کرو، جیویں وال پیپر بدلن یا Material You دے رنگ بند کرن توں بعد۔ نجی ٹیباں بند ہو جان گیاں۔",
    )

    private val HI = listOf(
        "Material You रंग",
        "सिस्टम के वॉलपेपर और थीम के रंगों का उपयोग करें।",
        "रंग अपडेट करें",
        "नए रंगों के साथ Firefox को फिर से शुरू करें, जैसे वॉलपेपर बदलने या Material You रंग बंद करने के बाद। निजी टैब बंद हो जाएंगे।",
    )

    private val UZ = listOf(
        "Material You ranglari",
        "Tizim fon rasmi va mavzusi ranglaridan foydalanish.",
        "Ranglarni yangilash",
        "Firefoxni yangi ranglar bilan qayta ishga tushirish, masalan, fon rasmini almashtirgandan yoki Material You ranglarini oʻchirgandan keyin. Maxfiy varaqlar yopiladi.",
    )

    private val PT_BR = listOf(
        "Cores do Material You",
        "Usar as cores do papel de parede e do tema do sistema.",
        "Atualizar cores",
        "Reiniciar o Firefox com as novas cores, por exemplo, após trocar o papel de parede ou desativar as cores do Material You. As abas privativas serão fechadas.",
    )

    val BY_QUALIFIER: Map<String, List<String>> = mapOf(
        "" to EN,
        "en-rCA" to EN_GB,
        "en-rGB" to EN_GB,
        "ru" to RU,
        "uk" to listOf(
            "Кольори Material You",
            "Брати кольори зі шпалер і теми системи.",
            "Оновити кольори",
            "Перезапустити Firefox з новими кольорами, наприклад після зміни шпалер або вимкнення кольорів Material You. Приватні вкладки закриються.",
        ),
        "be" to listOf(
            "Колеры Material You",
            "Браць колеры з шпалер і тэмы сістэмы.",
            "Абнавіць колеры",
            "Перазапусціць Firefox з новымі колерамі, напрыклад пасля змены шпалер або выключэння колераў Material You. Прыватныя карткі закрыюцца.",
        ),
        "de" to listOf(
            "Material You-Farben",
            "Farben aus Hintergrundbild und Design des Systems verwenden.",
            "Farben aktualisieren",
            "Firefox mit den neuen Farben neu starten, z. B. nach dem Wechsel des Hintergrundbilds oder dem Ausschalten der Material You-Farben. Private Tabs werden geschlossen.",
        ),
        "fr" to FR,
        "es" to ES,
        "es-rAR" to ES,
        "es-rCL" to ES,
        "es-rES" to ES,
        "es-rMX" to ES,
        "it" to listOf(
            "Colori Material You",
            "Usa i colori dello sfondo e del tema di sistema.",
            "Aggiorna colori",
            "Riavvia Firefox con i nuovi colori, ad esempio dopo aver cambiato lo sfondo o disattivato i colori Material You. Le schede anonime verranno chiuse.",
        ),
        "pt-rBR" to PT_BR,
        "pt-rPT" to listOf(
            "Cores do Material You",
            "Utilizar as cores da imagem de fundo e do tema do sistema.",
            "Atualizar cores",
            "Reiniciar o Firefox com as novas cores, por exemplo, depois de mudar a imagem de fundo ou desativar as cores do Material You. Os separadores privados serão fechados.",
        ),
        "pl" to listOf(
            "Kolory Material You",
            "Używaj kolorów tapety i motywu systemu.",
            "Zaktualizuj kolory",
            "Uruchom ponownie Firefoksa z nowymi kolorami, np. po zmianie tapety lub wyłączeniu kolorów Material You. Prywatne karty zostaną zamknięte.",
        ),
        "cs" to listOf(
            "Barvy Material You",
            "Používat barvy tapety a motivu systému.",
            "Aktualizovat barvy",
            "Restartovat Firefox s novými barvami, například po změně tapety nebo vypnutí barev Material You. Anonymní panely se zavřou.",
        ),
        "sk" to listOf(
            "Farby Material You",
            "Používať farby tapety a témy systému.",
            "Aktualizovať farby",
            "Reštartovať Firefox s novými farbami, napríklad po zmene tapety alebo vypnutí farieb Material You. Súkromné karty sa zatvoria.",
        ),
        "nl" to listOf(
            "Material You-kleuren",
            "De kleuren van de achtergrond en het thema van het systeem gebruiken.",
            "Kleuren bijwerken",
            "Firefox herstarten met de nieuwe kleuren, bijvoorbeeld na het wijzigen van de achtergrond of het uitschakelen van Material You-kleuren. Privétabbladen worden gesloten.",
        ),
        "fy-rNL" to listOf(
            "Material You-kleuren",
            "De kleuren fan de eftergrûn en it tema fan it systeem brûke.",
            "Kleuren bywurkje",
            "Firefox opnij starte mei de nije kleuren, bygelyks nei it wizigjen fan de eftergrûn of it útskeakeljen fan Material You-kleuren. Priveeljepblêden wurde sluten.",
        ),
        "sv-rSE" to listOf(
            "Material You-färger",
            "Använd färgerna från systemets bakgrundsbild och tema.",
            "Uppdatera färger",
            "Starta om Firefox med de nya färgerna, till exempel efter byte av bakgrundsbild eller när Material You-färger stängs av. Privata flikar stängs.",
        ),
        "nb-rNO" to listOf(
            "Material You-farger",
            "Bruk fargene fra systemets bakgrunnsbilde og tema.",
            "Oppdater farger",
            "Start Firefox på nytt med de nye fargene, for eksempel etter å ha byttet bakgrunnsbilde eller slått av Material You-farger. Private faner lukkes.",
        ),
        "nn-rNO" to listOf(
            "Material You-fargar",
            "Bruk fargane frå bakgrunnsbiletet og temaet til systemet.",
            "Oppdater fargar",
            "Start Firefox på nytt med dei nye fargane, til dømes etter at du har bytt bakgrunnsbilete eller slått av Material You-fargar. Private faner vert late att.",
        ),
        "da" to listOf(
            "Material You-farver",
            "Brug farverne fra systemets baggrundsbillede og tema.",
            "Opdater farver",
            "Genstart Firefox med de nye farver, fx efter skift af baggrundsbillede, eller når Material You-farver slås fra. Private faneblade lukkes.",
        ),
        "fi" to listOf(
            "Material You -värit",
            "Käytä järjestelmän taustakuvan ja teeman värejä.",
            "Päivitä värit",
            "Käynnistä Firefox uudelleen uusilla väreillä, esimerkiksi taustakuvan vaihtamisen tai Material You -värien poistamisen käytöstä jälkeen. Yksityiset välilehdet suljetaan.",
        ),
        "is" to listOf(
            "Material You-litir",
            "Nota liti úr bakgrunnsmynd og þema kerfisins.",
            "Uppfæra liti",
            "Endurræsa Firefox með nýju litunum, t.d. eftir að skipt er um bakgrunnsmynd eða slökkt er á Material You-litum. Huliðsflipum verður lokað.",
        ),
        "et" to listOf(
            "Material You värvid",
            "Kasuta süsteemi taustapildi ja teema värve.",
            "Värskenda värve",
            "Taaskäivita Firefox uute värvidega, näiteks pärast taustapildi vahetamist või Material You värvide väljalülitamist. Privaatsed kaardid suletakse.",
        ),
        "lt" to listOf(
            "Material You spalvos",
            "Naudoti sistemos ekrano fono ir temos spalvas.",
            "Atnaujinti spalvas",
            "Paleisti „Firefox“ iš naujo su naujomis spalvomis, pvz., pakeitus ekrano foną ar išjungus Material You spalvas. Privačios kortelės bus užvertos.",
        ),
        "hu" to listOf(
            "Material You-színek",
            "A rendszer háttérképének és témájának színeit használja.",
            "Színek frissítése",
            "A Firefox újraindítása az új színekkel, például háttérképcsere vagy a Material You-színek kikapcsolása után. A privát lapok bezáródnak.",
        ),
        "ro" to listOf(
            "Culori Material You",
            "Folosește culorile imaginii de fundal și ale temei sistemului.",
            "Actualizează culorile",
            "Repornește Firefox cu noile culori, de exemplu după schimbarea imaginii de fundal sau dezactivarea culorilor Material You. Filele private se vor închide.",
        ),
        "bg" to listOf(
            "Цветове Material You",
            "Използване на цветовете от тапета и темата на системата.",
            "Обновяване на цветовете",
            "Рестартиране на Firefox с новите цветове, например след смяна на тапета или изключване на цветовете Material You. Поверителните раздели ще бъдат затворени.",
        ),
        "sr" to listOf(
            "Material You боје",
            "Користи боје позадине и теме система.",
            "Ажурирај боје",
            "Поново покрени Firefox са новим бојама, на пример након промене позадине или искључивања Material You боја. Приватни језичци ће бити затворени.",
        ),
        "hr" to listOf(
            "Boje Material You",
            "Koristi boje pozadine i teme sustava.",
            "Ažuriraj boje",
            "Ponovno pokreni Firefox s novim bojama, npr. nakon promjene pozadine ili isključivanja boja Material You. Privatne kartice će se zatvoriti.",
        ),
        "bs" to listOf(
            "Boje Material You",
            "Koristi boje pozadine i teme sistema.",
            "Ažuriraj boje",
            "Ponovo pokreni Firefox s novim bojama, npr. nakon promjene pozadine ili isključivanja boja Material You. Privatni tabovi će se zatvoriti.",
        ),
        "sl" to listOf(
            "Barve Material You",
            "Uporabi barve ozadja in teme sistema.",
            "Posodobi barve",
            "Znova zaženi Firefox z novimi barvami, na primer po zamenjavi ozadja ali izklopu barv Material You. Zasebni zavihki se bodo zaprli.",
        ),
        "sq" to listOf(
            "Ngjyrat Material You",
            "Përdor ngjyrat e sfondit dhe të temës së sistemit.",
            "Përditëso ngjyrat",
            "Rinis Firefox-in me ngjyrat e reja, për shembull pas ndryshimit të sfondit ose çaktivizimit të ngjyrave Material You. Skedat private do të mbyllen.",
        ),
        "el" to listOf(
            "Χρώματα Material You",
            "Χρήση των χρωμάτων της ταπετσαρίας και του θέματος του συστήματος.",
            "Ενημέρωση χρωμάτων",
            "Επανεκκίνηση του Firefox με τα νέα χρώματα, π.χ. μετά από αλλαγή ταπετσαρίας ή απενεργοποίηση των χρωμάτων Material You. Οι ιδιωτικές καρτέλες θα κλείσουν.",
        ),
        "tr" to listOf(
            "Material You renkleri",
            "Sistemin duvar kâğıdı ve temasındaki renkleri kullan.",
            "Renkleri güncelle",
            "Firefox’u yeni renklerle yeniden başlat, örneğin duvar kâğıdını değiştirdikten veya Material You renklerini kapattıktan sonra. Gizli sekmeler kapanacak.",
        ),
        "az" to listOf(
            "Material You rəngləri",
            "Sistemin divar kağızı və mövzusunun rənglərindən istifadə et.",
            "Rəngləri yenilə",
            "Firefox-u yeni rənglərlə yenidən başlat, məsələn divar kağızını dəyişdikdən və ya Material You rənglərini söndürdükdən sonra. Məxfi vərəqlər bağlanacaq.",
        ),
        "kk" to listOf(
            "Material You түстері",
            "Жүйенің тұсқағазы мен тақырыбының түстерін қолдану.",
            "Түстерді жаңарту",
            "Firefox-ты жаңа түстермен қайта іске қосу, мысалы тұсқағазды ауыстырғаннан немесе Material You түстерін өшіргеннен кейін. Жекелік беттер жабылады.",
        ),
        "uz" to UZ,
        "tt" to listOf(
            "Material You төсләре",
            "Система обоясы һәм темасы төсләрен куллану.",
            "Төсләрне яңарту",
            "Firefox-ны яңа төсләр белән яңадан башлау, мәсәлән, обоиларны алыштырганнан яки Material You төсләрен сүндергәннән соң. Хосусый таблар ябылачак.",
        ),
        "tg" to listOf(
            "Рангҳои Material You",
            "Истифодаи рангҳои тасвири замина ва мавзӯи низом.",
            "Навсозии рангҳо",
            "Firefox-ро бо рангҳои нав аз нав оғоз кунед, масалан, пас аз иваз кардани тасвири замина ё хомӯш кардани рангҳои Material You. Варақаҳои махфӣ пӯшида мешаванд.",
        ),
        "ka" to listOf(
            "Material You-ის ფერები",
            "სისტემის ფონისა და თემის ფერების გამოყენება.",
            "ფერების განახლება",
            "Firefox-ის ხელახლა გაშვება ახალი ფერებით, მაგალითად ფონის შეცვლის ან Material You-ის ფერების გამორთვის შემდეგ. პირადი ჩანართები დაიხურება.",
        ),
        "hy-rAM" to listOf(
            "Material You գույներ",
            "Օգտագործել համակարգի պաստառի և թեմայի գույները։",
            "Թարմացնել գույները",
            "Վերագործարկել Firefox-ը նոր գույներով, օրինակ՝ պաստառը փոխելուց կամ Material You գույներն անջատելուց հետո։ Գաղտնի ներդիրները կփակվեն։",
        ),
        "ar" to listOf(
            "ألوان Material You",
            "استخدام ألوان خلفية النظام وسمته.",
            "تحديث الألوان",
            "إعادة تشغيل Firefox بالألوان الجديدة، مثلًا بعد تغيير الخلفية أو إيقاف ألوان Material You. ستُغلق الألسنة الخاصة.",
        ),
        "fa" to FA,
        "iw" to listOf(
            "צבעי Material You",
            "שימוש בצבעים של רקע המסך וערכת הנושא של המערכת.",
            "עדכון הצבעים",
            "הפעלה מחדש של Firefox עם הצבעים החדשים, למשל לאחר החלפת רקע או כיבוי צבעי Material You. הלשוניות הפרטיות ייסגרו.",
        ),
        "ur" to UR,
        "ckb" to listOf(
            "ڕەنگەکانی Material You",
            "ڕەنگەکانی وێنەی باکگراوند و ڕووکاری سیستەم بەکاربهێنە.",
            "نوێکردنەوەی ڕەنگەکان",
            "Firefox بە ڕەنگە نوێیەکان دووبارە دەست پێبکەرەوە، بۆ نموونە دوای گۆڕینی وێنەی باکگراوند یان کوژاندنەوەی ڕەنگەکانی Material You. تابە تایبەتەکان دادەخرێن.",
        ),
        "kmr" to listOf(
            "Rengên Material You",
            "Rengên wêneyê paşxanê û rûkara pergalê bi kar bîne.",
            "Rengan nû bike",
            "Firefoxê bi rengên nû ji nû ve bide destpêkirin, wek mînak piştî guhertina wêneyê paşxanê an jî girtina rengên Material You. Hilpekînên taybet dê bên girtin.",
        ),
        "ug" to listOf(
            "Material You رەڭلىرى",
            "سىستېمىنىڭ تام قەغىزى ۋە ئۇسلۇبىنىڭ رەڭلىرىنى ئىشلىتىدۇ.",
            "رەڭلەرنى يېڭىلاش",
            "Firefox نى يېڭى رەڭلەر بىلەن قايتا قوزغىتىڭ، مەسىلەن تام قەغىزىنى ئالماشتۇرغاندىن ياكى Material You رەڭلىرىنى تاقىغاندىن كېيىن. شەخسىي بەتكۈچلەر تاقىلىدۇ.",
        ),
        "hi-rIN" to HI,
        "bn" to listOf(
            "Material You রং",
            "সিস্টেমের ওয়ালপেপার ও থিমের রং ব্যবহার করুন।",
            "রং আপডেট করুন",
            "নতুন রং দিয়ে Firefox পুনরায় চালু করুন, যেমন ওয়ালপেপার বদলানোর বা Material You রং বন্ধ করার পরে। ব্যক্তিগত ট্যাব বন্ধ হয়ে যাবে।",
        ),
        "gu-rIN" to listOf(
            "Material You રંગો",
            "સિસ્ટમના વૉલપેપર અને થીમના રંગોનો ઉપયોગ કરો.",
            "રંગો અપડેટ કરો",
            "નવા રંગો સાથે Firefox ફરી શરૂ કરો, જેમ કે વૉલપેપર બદલ્યા પછી અથવા Material You રંગો બંધ કર્યા પછી. ખાનગી ટૅબ બંધ થઈ જશે.",
        ),
        "mr" to listOf(
            "Material You रंग",
            "प्रणालीच्या वॉलपेपर आणि थीमचे रंग वापरा.",
            "रंग अपडेट करा",
            "नवीन रंगांसह Firefox पुन्हा सुरू करा, उदा. वॉलपेपर बदलल्यानंतर किंवा Material You रंग बंद केल्यानंतर. खाजगी टॅब बंद होतील.",
        ),
        "pa-rIN" to listOf(
            "Material You ਰੰਗ",
            "ਸਿਸਟਮ ਦੇ ਵਾਲਪੇਪਰ ਅਤੇ ਥੀਮ ਦੇ ਰੰਗ ਵਰਤੋ।",
            "ਰੰਗ ਅੱਪਡੇਟ ਕਰੋ",
            "ਨਵੇਂ ਰੰਗਾਂ ਨਾਲ Firefox ਮੁੜ ਚਾਲੂ ਕਰੋ, ਜਿਵੇਂ ਵਾਲਪੇਪਰ ਬਦਲਣ ਜਾਂ Material You ਰੰਗ ਬੰਦ ਕਰਨ ਤੋਂ ਬਾਅਦ। ਨਿੱਜੀ ਟੈਬਾਂ ਬੰਦ ਹੋ ਜਾਣਗੀਆਂ।",
        ),
        "pa-rPK" to PA_PK,
        "ne-rNP" to listOf(
            "Material You रङहरू",
            "प्रणालीको वालपेपर र थिमका रङहरू प्रयोग गर्नुहोस्।",
            "रङहरू अद्यावधिक गर्नुहोस्",
            "नयाँ रङहरूसहित Firefox पुनः सुरु गर्नुहोस्, जस्तै वालपेपर परिवर्तन गरेपछि वा Material You रङहरू बन्द गरेपछि। निजी ट्याबहरू बन्द हुनेछन्।",
        ),
        "or" to listOf(
            "Material You ରଙ୍ଗ",
            "ସିଷ୍ଟମର ୱାଲପେପର ଓ ଥିମର ରଙ୍ଗ ବ୍ୟବହାର କରନ୍ତୁ।",
            "ରଙ୍ଗ ଅପଡେଟ କରନ୍ତୁ",
            "ନୂଆ ରଙ୍ଗ ସହ Firefox ପୁଣି ଆରମ୍ଭ କରନ୍ତୁ, ଯେପରି ୱାଲପେପର ବଦଳାଇବା କିମ୍ବା Material You ରଙ୍ଗ ବନ୍ଦ କରିବା ପରେ। ବ୍ୟକ୍ତିଗତ ଟ୍ୟାବ ବନ୍ଦ ହୋଇଯିବ।",
        ),
        "ta" to listOf(
            "Material You நிறங்கள்",
            "அமைப்பின் வால்பேப்பர் மற்றும் கருப்பொருளின் நிறங்களைப் பயன்படுத்து.",
            "நிறங்களைப் புதுப்பி",
            "புதிய நிறங்களுடன் Firefox-ஐ மீண்டும் தொடங்கு, எ.கா. வால்பேப்பரை மாற்றிய பின் அல்லது Material You நிறங்களை முடக்கிய பின். தனிப்பட்ட கீற்றுகள் மூடப்படும்.",
        ),
        "te" to listOf(
            "Material You రంగులు",
            "సిస్టమ్ వాల్‌పేపర్ మరియు థీమ్ రంగులను వాడు.",
            "రంగులను అప్‌డేట్ చేయి",
            "కొత్త రంగులతో Firefoxను పునఃప్రారంభించు, ఉదా. వాల్‌పేపర్ మార్చిన తర్వాత లేదా Material You రంగులను ఆఫ్ చేసిన తర్వాత. అంతరంగిక ట్యాబులు మూసివేయబడతాయి.",
        ),
        "kn" to listOf(
            "Material You ಬಣ್ಣಗಳು",
            "ವ್ಯವಸ್ಥೆಯ ವಾಲ್‌ಪೇಪರ್ ಮತ್ತು ಥೀಮ್‌ನ ಬಣ್ಣಗಳನ್ನು ಬಳಸಿ.",
            "ಬಣ್ಣಗಳನ್ನು ಅಪ್‌ಡೇಟ್ ಮಾಡಿ",
            "ಹೊಸ ಬಣ್ಣಗಳೊಂದಿಗೆ Firefox ಅನ್ನು ಮರುಪ್ರಾರಂಭಿಸಿ, ಉದಾ. ವಾಲ್‌ಪೇಪರ್ ಬದಲಾಯಿಸಿದ ಅಥವಾ Material You ಬಣ್ಣಗಳನ್ನು ಆಫ್ ಮಾಡಿದ ನಂತರ. ಖಾಸಗಿ ಟ್ಯಾಬ್‌ಗಳು ಮುಚ್ಚುತ್ತವೆ.",
        ),
        "ml" to listOf(
            "Material You നിറങ്ങൾ",
            "സിസ്റ്റത്തിന്റെ വാൾപേപ്പറിന്റെയും തീമിന്റെയും നിറങ്ങൾ ഉപയോഗിക്കുക.",
            "നിറങ്ങൾ അപ്ഡേറ്റ് ചെയ്യുക",
            "പുതിയ നിറങ്ങളോടെ Firefox പുനരാരംഭിക്കുക, ഉദാ. വാൾപേപ്പർ മാറ്റിയ ശേഷം അല്ലെങ്കിൽ Material You നിറങ്ങൾ ഓഫാക്കിയ ശേഷം. സ്വകാര്യ ടാബുകൾ അടയ്ക്കും.",
        ),
        "si" to listOf(
            "Material You වර්ණ",
            "පද්ධතියේ බිතුපත සහ තේමාවේ වර්ණ භාවිතා කරන්න.",
            "වර්ණ යාවත්කාලීන කරන්න",
            "නව වර්ණ සමඟ Firefox නැවත අරඹන්න, උදා. බිතුපත වෙනස් කළ පසු හෝ Material You වර්ණ අක්‍රිය කළ පසු. පෞද්ගලික පටිති වැසේ.",
        ),
        "th" to listOf(
            "สี Material You",
            "ใช้สีจากภาพพื้นหลังและธีมของระบบ",
            "อัปเดตสี",
            "เริ่ม Firefox ใหม่ด้วยสีใหม่ เช่น หลังจากเปลี่ยนภาพพื้นหลังหรือปิดสี Material You แท็บส่วนตัวจะถูกปิด",
        ),
        "lo" to listOf(
            "ສີ Material You",
            "ໃຊ້ສີຈາກຮູບພື້ນຫຼັງ ແລະ ຮູບແບບສີສັນຂອງລະບົບ.",
            "ອັບເດດສີ",
            "ເລີ່ມ Firefox ໃໝ່ດ້ວຍສີໃໝ່, ເຊັ່ນ ຫຼັງຈາກປ່ຽນຮູບພື້ນຫຼັງ ຫຼື ປິດສີ Material You. ແທັບສ່ວນຕົວຈະຖືກປິດ.",
        ),
        "km" to listOf(
            "ពណ៌ Material You",
            "ប្រើពណ៌ពីផ្ទាំងរូបភាព និងស្បែករបស់ប្រព័ន្ធ។",
            "ធ្វើបច្ចុប្បន្នភាពពណ៌",
            "ចាប់ផ្ដើម Firefox ឡើងវិញជាមួយពណ៌ថ្មី ឧ. បន្ទាប់ពីប្ដូរផ្ទាំងរូបភាព ឬបិទពណ៌ Material You។ ផ្ទាំងឯកជននឹងត្រូវបិទ។",
        ),
        "my" to listOf(
            "Material You အရောင်များ",
            "စနစ်၏ နောက်ခံပုံနှင့် အပြင်အဆင်မှ အရောင်များကို သုံးပါ။",
            "အရောင်များ အပ်ဒိတ်လုပ်ပါ",
            "အရောင်အသစ်များဖြင့် Firefox ကို ပြန်စတင်ပါ၊ ဥပမာ နောက်ခံပုံ ပြောင်းပြီးနောက် သို့မဟုတ် Material You အရောင်များ ပိတ်ပြီးနောက်။ သီးသန့် တဘ်များ ပိတ်သွားမည်။",
        ),
        "vi" to listOf(
            "Màu Material You",
            "Dùng màu từ hình nền và chủ đề của hệ thống.",
            "Cập nhật màu",
            "Khởi động lại Firefox với màu mới, ví dụ sau khi đổi hình nền hoặc tắt màu Material You. Các thẻ riêng tư sẽ bị đóng.",
        ),
        "in" to listOf(
            "Warna Material You",
            "Gunakan warna dari wallpaper dan tema sistem.",
            "Perbarui warna",
            "Mulai ulang Firefox dengan warna baru, misalnya setelah mengganti wallpaper atau menonaktifkan warna Material You. Tab pribadi akan ditutup.",
        ),
        "su" to listOf(
            "Warna Material You",
            "Paké warna tina wallpaper jeung téma sistem.",
            "Mutahirkeun warna",
            "Mimitian deui Firefox kalayan warna anyar, contona sanggeus ngaganti wallpaper atawa mareuman warna Material You. Tab pribadi bakal ditutup.",
        ),
        "tl" to listOf(
            "Mga kulay ng Material You",
            "Gamitin ang mga kulay ng wallpaper at tema ng system.",
            "I-update ang mga kulay",
            "I-restart ang Firefox gamit ang mga bagong kulay, halimbawa pagkatapos palitan ang wallpaper o i-off ang mga kulay ng Material You. Isasara ang mga private tab.",
        ),
        "ja" to listOf(
            "Material You の色",
            "システムの壁紙とテーマの色を使用します。",
            "色を更新",
            "新しい色で Firefox を再起動します (壁紙を変更した後や Material You の色をオフにした後など)。プライベートタブは閉じられます。",
        ),
        "ko" to listOf(
            "Material You 색상",
            "시스템 배경화면과 테마의 색상을 사용합니다.",
            "색상 업데이트",
            "새 색상으로 Firefox를 다시 시작합니다(예: 배경화면을 바꾸거나 Material You 색상을 끈 후). 사생활 보호 탭이 닫힙니다.",
        ),
        "zh-rCN" to listOf(
            "Material You 颜色",
            "使用系统壁纸和主题的颜色。",
            "更新颜色",
            "使用新颜色重启 Firefox，例如更换壁纸或关闭 Material You 颜色后。隐私标签页将被关闭。",
        ),
        "zh-rTW" to listOf(
            "Material You 色彩",
            "使用系統桌布與佈景主題的色彩。",
            "更新色彩",
            "以新色彩重新啟動 Firefox，例如更換桌布或關閉 Material You 色彩後。隱私分頁將被關閉。",
        ),
        "am" to listOf(
            "የMaterial You ቀለሞች",
            "የሥርዓቱን የግድግዳ ወረቀት እና ገጽታ ቀለሞች ይጠቀሙ።",
            "ቀለሞችን አዘምን",
            "Firefoxን በአዲሶቹ ቀለሞች እንደገና ያስጀምሩ፣ ለምሳሌ የግድግዳ ወረቀት ከቀየሩ ወይም የMaterial You ቀለሞችን ካጠፉ በኋላ። የግል ትሮች ይዘጋሉ።",
        ),
        "ca" to listOf(
            "Colors de Material You",
            "Utilitza els colors del fons de pantalla i el tema del sistema.",
            "Actualitza els colors",
            "Reinicia el Firefox amb els colors nous, per exemple després de canviar el fons de pantalla o de desactivar els colors de Material You. Es tancaran les pestanyes privades.",
        ),
        "eu" to listOf(
            "Material You koloreak",
            "Erabili sistemaren horma-paperaren eta gaiaren koloreak.",
            "Eguneratu koloreak",
            "Berrabiarazi Firefox kolore berriekin, adibidez horma-papera aldatu edo Material You koloreak desaktibatu ondoren. Fitxa pribatuak itxiko dira.",
        ),
        "gl" to listOf(
            "Cores de Material You",
            "Usar as cores do fondo de pantalla e do tema do sistema.",
            "Actualizar as cores",
            "Reiniciar Firefox coas novas cores, por exemplo despois de cambiar o fondo de pantalla ou desactivar as cores de Material You. Pecharanse as lapelas privadas.",
        ),
        "ast" to listOf(
            "Colores de Material You",
            "Usar los colores del fondu de pantalla y del tema del sistema.",
            "Anovar los colores",
            "Reaniciar Firefox colos colores nuevos, por exemplu dempués de camudar el fondu de pantalla o desactivar los colores de Material You. Les llingüetes privaes van zarrase.",
        ),
        "an" to listOf(
            "Colors de Material You",
            "Usar as colors d’o fondo de pantalla y d’o tema d’o sistema.",
            "Actualizar as colors",
            "Reiniciar Firefox con as colors nuevas, per eixemplo dimpués de cambiar o fondo de pantalla u desactivar as colors de Material You. Se zarrarán as pestanyas privadas.",
        ),
        "oc" to listOf(
            "Colors Material You",
            "Utilizar las colors del fons d’ecran e del tèma del sistèma.",
            "Actualizar las colors",
            "Reaviar Firefox amb las colors novèlas, per exemple aprèp aver cambiat lo fons d’ecran o desactivat las colors Material You. Los onglets privats seràn tampats.",
        ),
        "co" to listOf(
            "Culori Material You",
            "Impiegà i culori di u fondu di screnu è di u tema di u sistema.",
            "Aghjurnà i culori",
            "Rilancià Firefox cù i culori novi, per indettu dopu à u cambiamentu di u fondu di screnu o a disattivazione di i culori Material You. L’unghjette private seranu chjose.",
        ),
        "fur" to listOf(
            "Colôrs Material You",
            "Dopre i colôrs dal fonts dal schermi e dal teme dal sisteme.",
            "Inzorne i colôrs",
            "Torne invie Firefox cui gnûfs colôrs, par esempli dopo vê cambiât il fonts dal schermi o distudât i colôrs Material You. Lis schedis privadis a vignaran sieradis.",
        ),
        "lij" to listOf(
            "Coî Material You",
            "Deuvia i coî do sfondo e do tema do sistema.",
            "Agiorna i coî",
            "Reavvia Firefox co-i coî neuvi, presempio dòppo avei cangiou o sfondo ò dizativou i coî Material You. E schede privæ saian særæ.",
        ),
        "vec" to listOf(
            "Cołori Material You",
            "Dòpara i cołori del sfondo e del tema de sistema.",
            "Ajorna i cołori",
            "Riavia Firefox coi cołori novi, par esempio dopo ver canbià el sfondo o dezativà i cołori Material You. Łe schede private łe vegnarà sarae.",
        ),
        "scn" to listOf(
            "Culura Material You",
            "Usa i culura dû sfunnu e dû tema dô sistema.",
            "Aggiorna i culura",
            "Arriavvia Firefox chî culura novi, pi esempiu doppu aviri canciatu u sfunnu o disattivatu i culura Material You. I schedi privati sarannu chiusi.",
        ),
        "sc" to listOf(
            "Colores de Material You",
            "Imprea sos colores de s’isfundu e de su tema de su sistema.",
            "Atualiza sos colores",
            "Torra a aviare Firefox cun sos colores noos, pro esempru a pustis de àere cambiadu s’isfundu o disativadu sos colores de Material You. Sas ischedas privadas s’ant a serrare.",
        ),
        "rm" to listOf(
            "Colurs Material You",
            "Utilisar las colurs dal maletg dal fund e dal tema dal sistem.",
            "Actualisar las colurs",
            "Reaviar Firefox cun las novas colurs, per exempel suenter avair midà il maletg dal fund u deactivà las colurs Material You. Tabs privats vegnan serrads.",
        ),
        "ia" to listOf(
            "Colores Material You",
            "Usar le colores del fundo e del thema del systema.",
            "Actualisar le colores",
            "Reinitiar Firefox con le nove colores, per exemplo post cambiar le fundo o disactivar le colores Material You. Le schedas private essera claudite.",
        ),
        "eo" to listOf(
            "Koloroj de Material You",
            "Uzi la kolorojn de la sistema ekranfono kaj etoso.",
            "Ĝisdatigi kolorojn",
            "Restartigi Firefox kun la novaj koloroj, ekzemple post ŝanĝo de ekranfono aŭ malŝalto de la koloroj de Material You. Privataj langetoj fermiĝos.",
        ),
        "cy" to listOf(
            "Lliwiau Material You",
            "Defnyddio lliwiau papur wal a thema’r system.",
            "Diweddaru lliwiau",
            "Ailgychwyn Firefox gyda’r lliwiau newydd, er enghraifft ar ôl newid y papur wal neu ddiffodd lliwiau Material You. Bydd tabiau preifat yn cau.",
        ),
        "ga-rIE" to listOf(
            "Dathanna Material You",
            "Úsáid dathanna chúlbhrat agus théama an chórais.",
            "Nuashonraigh na dathanna",
            "Atosaigh Firefox leis na dathanna nua, mar shampla tar éis an cúlbhrat a athrú nó dathanna Material You a mhúchadh. Dúnfar na cluaisíní príobháideacha.",
        ),
        "gd" to listOf(
            "Dathan Material You",
            "Cleachd dathan pàipear-balla is ùrlar an t-siostaim.",
            "Ùraich na dathan",
            "Ath-thòisich Firefox leis na dathan ùra, can às dèidh dhut am pàipear-balla atharrachadh no dathan Material You a chur dheth. Thèid na tabaichean prìobhaideach a dhùnadh.",
        ),
        "br" to listOf(
            "Livioù Material You",
            "Implijout livioù skeudenn drekleur ha neuz ar reizhiad.",
            "Hizivaat al livioù",
            "Adloc’hañ Firefox gant al livioù nevez, da skouer goude bezañ kemmet ar skeudenn drekleur pe diweredekaet livioù Material You. Serret e vo an ivinelloù prevez.",
        ),
        "hsb" to listOf(
            "Barby Material You",
            "Barby pozadkoweho wobraza a drasty systema wužiwać.",
            "Barby aktualizować",
            "Firefox z nowymi barbami znowa startować, na přikład po změnje pozadkoweho wobraza abo po znjemóžnjenju barbow Material You. Priwatne rajtarki so začinja.",
        ),
        "dsb" to listOf(
            "Barwy Material You",
            "Barwy slězynowego wobraza a drastwy systema wužywaś.",
            "Barwy aktualizěrowaś",
            "Firefox z nowymi barwami znowego startowaś, na pśikład pó změnje slězynowego wobraza abo pó znjemóžnjenju barwow Material You. Priwatne rejtariki se zacynju.",
        ),
        "szl" to listOf(
            "Farby Material You",
            "Używej farb tapety i motywu systymu.",
            "Zaktualizuj farby",
            "Zrestartuj Firefox z nowymi farbami, np. po zmianie tapety abo wyłōnczyniu farb Material You. Prywatne karty sie zawrōm.",
        ),

        "yo" to listOf(
            "Àwọn àwọ̀ Material You",
            "Lo àwọn àwọ̀ láti inú àwòrán ẹ̀yìn àti àkòrí sístẹ́mù.",
            "Ṣe ìmúdójúìwọ̀n àwọn àwọ̀",
            "Tún Firefox bẹ̀rẹ̀ pẹ̀lú àwọn àwọ̀ tuntun, fún àpẹẹrẹ lẹ́yìn tí o bá yí àwòrán ẹ̀yìn padà tàbí pa àwọn àwọ̀ Material You. Àwọn táàbù àdáni yóò padé.",
        ),

        // Languages for which a reliable translation was not possible: the language their speakers
        // also read, rather than a poor translation.
        "ab" to RU,
        "kaa" to UZ,
        "azb" to FA,
        "bqi" to FA,
        "brh" to UR,
        "skr" to PA_PK,
        "sat" to HI,
        "meh" to ES,
        "trs" to ES,
        "cak" to ES,
        "gn" to ES,
        "ff" to FR,
        "kab" to FR,
    )

    /** Escapes [text] for a string resource: backslashes, quotes and apostrophes. */
    fun escape(text: String) = text.replace("\\", "\\\\").replace("'", "\\'").replace("\"", "\\\"")
}
