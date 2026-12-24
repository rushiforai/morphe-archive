package io.github.forsigh.waze.extension.alertdistances;

import java.util.HashMap;

/**
 * Translations of every visible string, for the 24 languages Waze 5.29 ships (its language splits)
 * plus Traditional Chinese. Literals rather than resources: an extension ships no resource table.
 * A language missing from an entry reads English. Keys are looked up by {@link Texts}.
 *
 * Language codes are {@code Locale.getLanguage()} values, except "zh_TW" (Traditional script) and
 * "id", which also stands for Android's legacy "in".
 */
final class Strings {

    private static final HashMap<String, HashMap<String, String>> TABLE = new HashMap<>();

    private Strings() {
    }

    /** The text for [key] in [lang], else English, else the key itself. */
    static String get(String key, String lang) {
        HashMap<String, String> entry = TABLE.get(key);
        if (entry == null) {
            return key;
        }
        String value = entry.get(lang);
        if (value == null && "zh_TW".equals(lang)) {
            value = entry.get("zh");
        }
        return value != null ? value : entry.get("en");
    }

    /** One entry: the English text, then language/text pairs. */
    private static void s(String key, String english, String... pairs) {
        HashMap<String, String> entry = new HashMap<>();
        entry.put("en", english);
        for (int i = 0; i + 1 < pairs.length; i += 2) {
            entry.put(pairs[i], pairs[i + 1]);
        }
        TABLE.put(key, entry);
    }

    static {
        // region settings entries

        s("mod_section", "Mod settings",
                "fr", "Réglages du mod", "de", "Mod-Einstellungen", "es", "Ajustes del mod",
                "it", "Impostazioni mod", "pt", "Configurações do mod", "nl", "Mod-instellingen",
                "pl", "Ustawienia moda", "ru", "Настройки мода", "uk", "Налаштування мода",
                "tr", "Mod ayarları", "ar", "إعدادات التعديل", "hi", "मॉड सेटिंग्स",
                "id", "Pengaturan mod", "ms", "Tetapan mod", "th", "การตั้งค่าม็อด",
                "vi", "Cài đặt mod", "ja", "Mod設定", "ko", "모드 설정",
                "zh", "模组设置", "zh_TW", "模組設定", "sv", "Modinställningar",
                "fi", "Modin asetukset", "et", "Modi seaded", "hu", "Mod beállítások");

        s("ad_title", "Alert distances",
                "fr", "Distances des alertes", "de", "Warnabstände", "es", "Distancias de alerta",
                "it", "Distanze degli avvisi", "pt", "Distâncias dos alertas", "nl", "Waarschuwingsafstanden",
                "pl", "Odległości ostrzeżeń", "ru", "Дистанции оповещений", "uk", "Відстані сповіщень",
                "tr", "Uyarı mesafeleri", "ar", "مسافات التنبيهات", "hi", "अलर्ट दूरी",
                "id", "Jarak peringatan", "ms", "Jarak amaran", "th", "ระยะการแจ้งเตือน",
                "vi", "Khoảng cách cảnh báo", "ja", "警告距離", "ko", "경고 거리",
                "zh", "警报距离", "zh_TW", "警示距離", "sv", "Varningsavstånd",
                "fi", "Varoitusetäisyydet", "et", "Hoiatuste kaugused", "hu", "Figyelmeztetési távolságok",
                "bg", "Разстояния за предупреждения", "cs", "Vzdálenosti upozornění", "da", "Advarselsafstande",
                "el", "Αποστάσεις ειδοποιήσεων", "hr", "Udaljenosti upozorenja", "lt", "Įspėjimų atstumai",
                "nb", "Advarselsavstander", "ro", "Distanțe pentru alerte", "sk", "Vzdialenosti upozornení",
                "sl", "Razdalje opozoril");

        s("ad_subtitle", "How far ahead Waze warns you. Changes apply when Waze restarts.",
                "fr", "À quelle distance Waze vous prévient. Les changements s'appliquent au redémarrage de Waze.",
                "de", "Wie weit im Voraus Waze dich warnt. Änderungen gelten nach einem Neustart von Waze.",
                "es", "Con cuánta antelación te avisa Waze. Los cambios se aplican al reiniciar Waze.",
                "it", "Con quanto anticipo Waze ti avvisa. Le modifiche si applicano al riavvio di Waze.",
                "pt", "Com quanta antecedência o Waze avisa você. As alterações valem quando o Waze reiniciar.",
                "nl", "Hoe ver vooruit Waze je waarschuwt. Wijzigingen gelden na een herstart van Waze.",
                "pl", "Jak wcześnie Waze cię ostrzega. Zmiany obowiązują po ponownym uruchomieniu Waze.",
                "ru", "Как заранее Waze предупреждает вас. Изменения вступят в силу после перезапуска Waze.",
                "uk", "Наскільки заздалегідь Waze попереджає вас. Зміни набудуть чинності після перезапуску Waze.",
                "tr", "Waze'in sizi ne kadar önceden uyaracağı. Değişiklikler Waze yeniden başlatılınca geçerli olur.",
                "ar", "إلى أي مدى مسبقًا ينبهك Waze. تُطبَّق التغييرات عند إعادة تشغيل Waze.",
                "hi", "Waze आपको कितनी दूर पहले चेतावनी देता है। बदलाव Waze के दोबारा शुरू होने पर लागू होते हैं।",
                "id", "Seberapa jauh di depan Waze memperingatkan Anda. Perubahan berlaku saat Waze dimulai ulang.",
                "ms", "Sejauh mana di hadapan Waze memberi amaran. Perubahan berkuat kuasa apabila Waze dimulakan semula.",
                "th", "Waze จะเตือนคุณล่วงหน้าไกลแค่ไหน การเปลี่ยนแปลงจะมีผลเมื่อเริ่ม Waze ใหม่",
                "vi", "Waze cảnh báo bạn từ khoảng cách bao xa. Thay đổi có hiệu lực khi khởi động lại Waze.",
                "ja", "Wazeがどれだけ手前で警告するか。変更はWazeの再起動後に反映されます。",
                "ko", "Waze가 얼마나 앞에서 경고할지 설정합니다. 변경 사항은 Waze를 다시 시작하면 적용됩니다.",
                "zh", "Waze 提前多远发出警报。更改将在 Waze 重启后生效。",
                "zh_TW", "Waze 提前多遠發出警示。變更會在 Waze 重新啟動後生效。",
                "sv", "Hur långt i förväg Waze varnar dig. Ändringar gäller när Waze startas om.",
                "fi", "Kuinka kaukaa Waze varoittaa sinua. Muutokset tulevat voimaan, kun Waze käynnistetään uudelleen.",
                "et", "Kui kaugelt Waze sind hoiatab. Muudatused rakenduvad Waze'i taaskäivitamisel.",
                "hu", "Milyen messziről figyelmeztet a Waze. A módosítások a Waze újraindítása után lépnek életbe.",
                "bg", "Колко напред те предупреждава Waze. Промените се прилагат след рестарт на Waze.",
                "cs", "Jak daleko dopředu vás Waze upozorní. Změny se projeví po restartu Waze.",
                "da", "Hvor langt i forvejen Waze advarer dig. Ændringer træder i kraft, når Waze genstartes.",
                "el", "Πόσο νωρίτερα σε ειδοποιεί το Waze. Οι αλλαγές εφαρμόζονται μετά την επανεκκίνηση του Waze.",
                "hr", "Koliko unaprijed te Waze upozorava. Promjene vrijede nakon ponovnog pokretanja Wazea.",
                "lt", "Kiek iš anksto Waze tave įspėja. Pakeitimai įsigalioja perkrovus Waze.",
                "nb", "Hvor langt i forkant Waze varsler deg. Endringene gjelder når Waze starter på nytt.",
                "ro", "Cu cât timp înainte te avertizează Waze. Modificările se aplică după repornirea Waze.",
                "sk", "Ako ďaleko dopredu vás Waze upozorní. Zmeny sa prejavia po reštarte Waze.",
                "sl", "Kako zgodaj te Waze opozori. Spremembe veljajo po ponovnem zagonu Wazea.");

        // endregion

        // region alert distances sheet

        s("lvl_standard", "Standard",
                "fr", "Standard", "de", "Standard", "es", "Estándar", "it", "Standard", "pt", "Padrão",
                "nl", "Standaard", "pl", "Standardowy", "ru", "Стандарт", "uk", "Стандарт", "tr", "Standart",
                "ar", "قياسي", "hi", "मानक", "id", "Standar", "ms", "Standard", "th", "มาตรฐาน",
                "vi", "Tiêu chuẩn", "ja", "標準", "ko", "표준", "zh", "标准", "zh_TW", "標準",
                "sv", "Standard", "fi", "Vakio", "et", "Tavaline", "hu", "Normál",
                "bg", "Стандартно", "cs", "Standardní", "da", "Standard", "el", "Κανονικό", "hr", "Standardno",
                "lt", "Standartinis", "nb", "Standard", "ro", "Standard", "sk", "Štandardné", "sl", "Standardno");

        s("lvl_moderate", "Moderate",
                "fr", "Modéré", "de", "Mittel", "es", "Moderado", "it", "Moderato", "pt", "Moderado",
                "nl", "Gemiddeld", "pl", "Umiarkowany", "ru", "Умеренный", "uk", "Помірний", "tr", "Orta",
                "ar", "متوسط", "hi", "मध्यम", "id", "Sedang", "ms", "Sederhana", "th", "ปานกลาง",
                "vi", "Vừa", "ja", "やや早め", "ko", "보통", "zh", "适中", "zh_TW", "適中",
                "sv", "Måttlig", "fi", "Kohtalainen", "et", "Mõõdukas", "hu", "Mérsékelt",
                "bg", "Умерено", "cs", "Střední", "da", "Moderat", "el", "Μέτριο", "hr", "Umjereno",
                "lt", "Vidutinis", "nb", "Moderat", "ro", "Moderat", "sk", "Stredné", "sl", "Zmerno");

        s("lvl_heavier", "Heavier",
                "fr", "Fort", "de", "Stark", "es", "Alto", "it", "Alto", "pt", "Alto",
                "nl", "Sterk", "pl", "Mocny", "ru", "Сильный", "uk", "Сильний", "tr", "Yüksek",
                "ar", "مرتفع", "hi", "अधिक", "id", "Tinggi", "ms", "Tinggi", "th", "สูง",
                "vi", "Cao", "ja", "早め", "ko", "강하게", "zh", "较远", "zh_TW", "較遠",
                "sv", "Kraftig", "fi", "Voimakas", "et", "Tugev", "hu", "Erős",
                "bg", "Силно", "cs", "Silné", "da", "Kraftig", "el", "Έντονο", "hr", "Jako", "lt", "Stiprus",
                "nb", "Kraftig", "ro", "Puternic", "sk", "Silné", "sl", "Močno");

        s("prio_title", "Priority alert",
                "fr", "Alerte prioritaire", "de", "Vorrangige Warnung", "es", "Alerta prioritaria",
                "it", "Avviso prioritario", "pt", "Alerta prioritário", "nl", "Voorrangswaarschuwing",
                "pl", "Ostrzeżenie priorytetowe", "ru", "Приоритетное оповещение", "uk", "Пріоритетне сповіщення",
                "tr", "Öncelikli uyarı", "ar", "تنبيه ذو أولوية", "hi", "प्राथमिक अलर्ट",
                "id", "Peringatan prioritas", "ms", "Amaran keutamaan", "th", "การแจ้งเตือนสำคัญ",
                "vi", "Cảnh báo ưu tiên", "ja", "優先する警告", "ko", "우선 경고",
                "zh", "优先警报", "zh_TW", "優先警示", "sv", "Prioriterad varning",
                "fi", "Ensisijainen varoitus", "et", "Eelistatud hoiatus", "hu", "Elsőbbségi figyelmeztetés",
                "bg", "Приоритетно предупреждение", "cs", "Prioritní upozornění", "da", "Prioriteret advarsel",
                "el", "Ειδοποίηση προτεραιότητας", "hr", "Prioritetno upozorenje",
                "lt", "Prioritetinis įspėjimas", "nb", "Prioritert varsel", "ro", "Alertă prioritară",
                "sk", "Prioritné upozornenie", "sl", "Prednostno opozorilo");

        s("prio_caption", "Keeps the banner even when another alert is nearer",
                "fr", "Garde le bandeau même si une autre alerte est plus proche",
                "de", "Behält das Banner, auch wenn eine andere Warnung näher ist",
                "es", "Mantiene el aviso aunque otra alerta esté más cerca",
                "it", "Mantiene il banner anche se un altro avviso è più vicino",
                "pt", "Mantém o banner mesmo quando outro alerta está mais perto",
                "nl", "Houdt de banner vast, ook als een andere waarschuwing dichterbij is",
                "pl", "Zachowuje baner, nawet gdy inne ostrzeżenie jest bliżej",
                "ru", "Сохраняет баннер, даже если другое оповещение ближе",
                "uk", "Зберігає банер, навіть якщо інше сповіщення ближче",
                "tr", "Başka bir uyarı daha yakın olsa bile bandı korur",
                "ar", "يُبقي الشريط حتى لو كان تنبيه آخر أقرب",
                "hi", "दूसरा अलर्ट पास होने पर भी बैनर बनाए रखता है",
                "id", "Tetap menampilkan banner meski peringatan lain lebih dekat",
                "ms", "Kekalkan sepanduk walaupun amaran lain lebih dekat",
                "th", "คงแบนเนอร์ไว้แม้มีการแจ้งเตือนอื่นที่ใกล้กว่า",
                "vi", "Giữ biểu ngữ ngay cả khi có cảnh báo khác gần hơn",
                "ja", "別の警告の方が近くてもバナーを維持します",
                "ko", "다른 경고가 더 가까워도 배너를 유지합니다",
                "zh", "即使有更近的警报也保留横幅", "zh_TW", "即使有更近的警示也保留橫幅",
                "sv", "Behåller bannern även när en annan varning är närmare",
                "fi", "Pitää bannerin, vaikka toinen varoitus olisi lähempänä",
                "et", "Hoiab bännerit ka siis, kui mõni teine hoiatus on lähemal",
                "hu", "Megtartja a sávot akkor is, ha egy másik figyelmeztetés közelebb van",
                "bg", "Банерът остава, дори ако друго предупреждение е по-близо",
                "cs", "Banner zůstane, i když je jiné upozornění blíž",
                "da", "Beholder banneret, selv når en anden advarsel er tættere på",
                "el", "Το πλαίσιο μένει ακόμη κι αν άλλη ειδοποίηση είναι πιο κοντά",
                "hr", "Natpis ostaje i kad je drugo upozorenje bliže",
                "lt", "Juosta lieka, net kai kitas įspėjimas yra arčiau",
                "nb", "Beholder banneret selv om et annet varsel er nærmere",
                "ro", "Păstrează bannerul chiar dacă altă alertă e mai aproape",
                "sk", "Banner zostane, aj keď je iné upozornenie bližšie",
                "sl", "Pasica ostane, tudi če je drugo opozorilo bližje");

        s("prio_none", "None",
                "fr", "Aucune", "de", "Keine", "es", "Ninguna", "it", "Nessuno", "pt", "Nenhum",
                "nl", "Geen", "pl", "Brak", "ru", "Нет", "uk", "Немає", "tr", "Yok",
                "ar", "لا شيء", "hi", "कोई नहीं", "id", "Tidak ada", "ms", "Tiada", "th", "ไม่มี",
                "vi", "Không", "ja", "なし", "ko", "없음", "zh", "无", "zh_TW", "無",
                "sv", "Ingen", "fi", "Ei mitään", "et", "Puudub", "hu", "Nincs",
                "bg", "Няма", "cs", "Žádné", "da", "Ingen", "el", "Καμία", "hr", "Nijedno", "lt", "Nėra",
                "nb", "Ingen", "ro", "Niciuna", "sk", "Žiadne", "sl", "Brez");

        s("prio_police", "Police",
                "fr", "Police", "de", "Polizei", "es", "Policía", "it", "Polizia", "pt", "Polícia",
                "nl", "Politie", "pl", "Policja", "ru", "Полиция", "uk", "Поліція", "tr", "Polis",
                "ar", "الشرطة", "hi", "पुलिस", "id", "Polisi", "ms", "Polis", "th", "ตำรวจ",
                "vi", "Cảnh sát", "ja", "警察", "ko", "경찰", "zh", "警察", "zh_TW", "警察",
                "sv", "Polis", "fi", "Poliisi", "et", "Politsei", "hu", "Rendőrség",
                "bg", "Полиция", "cs", "Policie", "da", "Politi", "el", "Αστυνομία", "hr", "Policija",
                "lt", "Policija", "nb", "Politi", "ro", "Poliție", "sk", "Polícia", "sl", "Policija");

        s("prio_camera", "Speed cams",
                "fr", "Radars", "de", "Blitzer", "es", "Radares", "it", "Autovelox", "pt", "Radares",
                "nl", "Flitspalen", "pl", "Fotoradary", "ru", "Камеры", "uk", "Камери", "tr", "Radarlar",
                "ar", "كاميرات السرعة", "hi", "स्पीड कैमरे", "id", "Kamera kecepatan", "ms", "Kamera laju",
                "th", "กล้องจับความเร็ว", "vi", "Camera tốc độ", "ja", "速度取締機", "ko", "단속 카메라",
                "zh", "测速摄像头", "zh_TW", "測速照相", "sv", "Fartkameror", "fi", "Nopeuskamerat",
                "et", "Kiiruskaamerad", "hu", "Traffipaxok",
                "bg", "Камери", "cs", "Radary", "da", "Fartkameraer", "el", "Κάμερες", "hr", "Kamere",
                "lt", "Kameros", "nb", "Fartskameraer", "ro", "Camere", "sk", "Radary", "sl", "Radarji");

        s("prio_accident", "Crashes",
                "fr", "Accidents", "de", "Unfälle", "es", "Accidentes", "it", "Incidenti", "pt", "Acidentes",
                "nl", "Ongevallen", "pl", "Wypadki", "ru", "ДТП", "uk", "ДТП", "tr", "Kazalar",
                "ar", "الحوادث", "hi", "दुर्घटनाएं", "id", "Kecelakaan", "ms", "Kemalangan", "th", "อุบัติเหตุ",
                "vi", "Tai nạn", "ja", "事故", "ko", "사고", "zh", "事故", "zh_TW", "事故",
                "sv", "Olyckor", "fi", "Onnettomuudet", "et", "Õnnetused", "hu", "Balesetek",
                "bg", "Катастрофи", "cs", "Nehody", "da", "Uheld", "el", "Ατυχήματα", "hr", "Nesreće",
                "lt", "Eismo įvykiai", "nb", "Ulykker", "ro", "Accidente", "sk", "Nehody", "sl", "Nesreče");

        s("prio_hazard", "Hazards",
                "fr", "Dangers", "de", "Gefahren", "es", "Peligros", "it", "Pericoli", "pt", "Perigos",
                "nl", "Gevaren", "pl", "Zagrożenia", "ru", "Опасности", "uk", "Небезпеки", "tr", "Tehlikeler",
                "ar", "المخاطر", "hi", "खतरे", "id", "Bahaya", "ms", "Bahaya", "th", "อันตราย",
                "vi", "Nguy hiểm", "ja", "危険", "ko", "위험", "zh", "危险", "zh_TW", "危險",
                "sv", "Faror", "fi", "Vaarat", "et", "Ohud", "hu", "Veszélyek",
                "bg", "Опасности", "cs", "Nebezpečí", "da", "Farer", "el", "Κίνδυνοι", "hr", "Opasnosti",
                "lt", "Pavojai", "nb", "Farer", "ro", "Pericole", "sk", "Nebezpečenstvá", "sl", "Nevarnosti");

        s("prio_zone", "Zones",
                "fr", "Zones", "de", "Zonen", "es", "Zonas", "it", "Zone", "pt", "Zonas",
                "nl", "Zones", "pl", "Strefy", "ru", "Зоны", "uk", "Зони", "tr", "Bölgeler",
                "ar", "المناطق", "hi", "ज़ोन", "id", "Zona", "ms", "Zon", "th", "โซน",
                "vi", "Khu vực", "ja", "取締区域", "ko", "단속 구역", "zh", "区域", "zh_TW", "區域",
                "sv", "Zoner", "fi", "Alueet", "et", "Tsoonid", "hu", "Zónák",
                "bg", "Зони", "cs", "Zóny", "da", "Zoner", "el", "Ζώνες", "hr", "Zone", "lt", "Zonos",
                "nb", "Soner", "ro", "Zone", "sk", "Zóny", "sl", "Območja");

        s("refresh_title", "Alert updates",
                "fr", "Mise à jour des alertes", "de", "Warnungs-Updates", "es", "Actualización de alertas",
                "it", "Aggiornamento avvisi", "pt", "Atualização dos alertas", "nl", "Waarschuwingsupdates",
                "pl", "Aktualizacja ostrzeżeń", "ru", "Обновление оповещений", "uk", "Оновлення сповіщень",
                "tr", "Uyarı güncellemeleri", "ar", "تحديث التنبيهات", "hi", "अलर्ट अपडेट",
                "id", "Pembaruan peringatan", "ms", "Kemas kini amaran", "th", "การอัปเดตการแจ้งเตือน",
                "vi", "Cập nhật cảnh báo", "ja", "警告の更新", "ko", "경고 업데이트",
                "zh", "警报更新", "zh_TW", "警示更新", "sv", "Varningsuppdateringar",
                "fi", "Varoitusten päivitys", "et", "Hoiatuste uuendamine", "hu", "Figyelmeztetések frissítése",
                "bg", "Обновяване на предупрежденията", "cs", "Aktualizace upozornění",
                "da", "Opdatering af advarsler", "el", "Ενημέρωση ειδοποιήσεων", "hr", "Osvježavanje upozorenja",
                "lt", "Įspėjimų atnaujinimas", "nb", "Oppdatering av varsler", "ro", "Actualizarea alertelor",
                "sk", "Aktualizácia upozornení", "sl", "Posodabljanje opozoril");

        s("refresh_caption", "More often: new alerts arrive sooner. After a restart",
                "fr", "Plus souvent : nouvelles alertes plus vite. Après redémarrage",
                "de", "Häufiger: neue Warnungen kommen früher an. Nach einem Neustart",
                "es", "Más a menudo: las nuevas alertas llegan antes. Tras reiniciar",
                "it", "Più spesso: i nuovi avvisi arrivano prima. Dopo il riavvio",
                "pt", "Com mais frequência: novos alertas chegam antes. Após reiniciar",
                "nl", "Vaker: nieuwe waarschuwingen komen sneller binnen. Na een herstart",
                "pl", "Częściej: nowe ostrzeżenia docierają szybciej. Po ponownym uruchomieniu",
                "ru", "Чаще: новые оповещения приходят быстрее. После перезапуска",
                "uk", "Частіше: нові сповіщення надходять швидше. Після перезапуску",
                "tr", "Daha sık: yeni uyarılar daha erken gelir. Yeniden başlatmadan sonra",
                "ar", "أكثر تكرارًا: تصل التنبيهات الجديدة أسرع. بعد إعادة التشغيل",
                "hi", "अधिक बार: नए अलर्ट जल्दी आते हैं। दोबारा शुरू करने के बाद",
                "id", "Lebih sering: peringatan baru datang lebih cepat. Setelah dimulai ulang",
                "ms", "Lebih kerap: amaran baharu tiba lebih awal. Selepas dimulakan semula",
                "th", "บ่อยขึ้น: การแจ้งเตือนใหม่มาเร็วขึ้น หลังจากเริ่มใหม่",
                "vi", "Thường xuyên hơn: cảnh báo mới đến sớm hơn. Sau khi khởi động lại",
                "ja", "頻度を上げると新しい警告が早く届きます。再起動後に反映",
                "ko", "자주 할수록 새 경고가 빨리 도착합니다. 다시 시작 후 적용",
                "zh", "更频繁：新警报更快到达。重启后生效", "zh_TW", "更頻繁：新警示更快送達。重新啟動後生效",
                "sv", "Oftare: nya varningar kommer snabbare. Efter omstart",
                "fi", "Useammin: uudet varoitukset saapuvat nopeammin. Uudelleenkäynnistyksen jälkeen",
                "et", "Sagedamini: uued hoiatused jõuavad kiiremini. Pärast taaskäivitust",
                "hu", "Gyakrabban: az új figyelmeztetések hamarabb érkeznek. Újraindítás után",
                "bg", "По-често: новите предупреждения идват по-рано. След рестарт",
                "cs", "Častěji: nová upozornění přijdou dřív. Po restartu",
                "da", "Oftere: nye advarsler kommer hurtigere. Efter en genstart",
                "el", "Πιο συχνά: οι νέες ειδοποιήσεις φτάνουν νωρίτερα. Μετά από επανεκκίνηση",
                "hr", "Češće: nova upozorenja stižu ranije. Nakon ponovnog pokretanja",
                "lt", "Dažniau: nauji įspėjimai gaunami greičiau. Po perkrovimo",
                "nb", "Oftere: nye varsler kommer raskere. Etter omstart",
                "ro", "Mai des: alertele noi ajung mai repede. După repornire",
                "sk", "Častejšie: nové upozornenia prídu skôr. Po reštarte",
                "sl", "Pogosteje: nova opozorila pridejo prej. Po ponovnem zagonu");

        s("key_traffic", "Traffic jams",
                "fr", "Embouteillages", "de", "Staus", "es", "Atascos", "it", "Code", "pt", "Congestionamentos",
                "nl", "Files", "pl", "Korki", "ru", "Пробки", "uk", "Затори", "tr", "Trafik sıkışıklığı",
                "ar", "الازدحام المروري", "hi", "ट्रैफ़िक जाम", "id", "Kemacetan", "ms", "Kesesakan",
                "th", "รถติด", "vi", "Tắc đường", "ja", "渋滞", "ko", "교통 체증", "zh", "拥堵", "zh_TW", "壅塞",
                "sv", "Köer", "fi", "Ruuhkat", "et", "Ummikud", "hu", "Dugók",
                "bg", "Задръствания", "cs", "Zácpy", "da", "Trafikpropper", "el", "Μποτιλιαρίσματα",
                "hr", "Prometne gužve", "lt", "Spūstys", "nb", "Trafikkorker", "ro", "Ambuteiaje", "sk", "Zápchy",
                "sl", "Zastoji");

        s("key_streets", "Speed cams, streets",
                "fr", "Radars en ville", "de", "Blitzer, innerorts", "es", "Radares, ciudad",
                "it", "Autovelox, città", "pt", "Radares, cidade", "nl", "Flitspalen, bebouwde kom",
                "pl", "Fotoradary, miasto", "ru", "Камеры, город", "uk", "Камери, місто",
                "tr", "Radarlar, şehir içi", "ar", "كاميرات السرعة، داخل المدن", "hi", "स्पीड कैमरे, शहर",
                "id", "Kamera kecepatan, jalan kota", "ms", "Kamera laju, jalan bandar",
                "th", "กล้องจับความเร็ว ในเมือง", "vi", "Camera tốc độ, nội đô", "ja", "速度取締機（一般道）",
                "ko", "단속 카메라, 시내", "zh", "测速摄像头，城市道路", "zh_TW", "測速照相，市區道路",
                "sv", "Fartkameror, tätort", "fi", "Nopeuskamerat, taajama", "et", "Kiiruskaamerad, linnas",
                "hu", "Traffipaxok, lakott terület",
                "bg", "Камери, градски улици", "cs", "Radary ve městě", "da", "Fartkameraer, byveje",
                "el", "Κάμερες, δρόμοι πόλης", "hr", "Kamere, gradske ulice", "lt", "Kameros, gatvės",
                "nb", "Fartskameraer, bygater", "ro", "Camere, străzi", "sk", "Radary v meste",
                "sl", "Radarji, mestne ceste");

        s("key_highways", "Speed cams, highways",
                "fr", "Radars sur route", "de", "Blitzer, Landstraße", "es", "Radares, carretera",
                "it", "Autovelox, extraurbane", "pt", "Radares, rodovia", "nl", "Flitspalen, buitenweg",
                "pl", "Fotoradary, poza miastem", "ru", "Камеры, трасса", "uk", "Камери, траса",
                "tr", "Radarlar, şehirlerarası", "ar", "كاميرات السرعة، الطرق الرئيسية", "hi", "स्पीड कैमरे, मुख्य सड़क",
                "id", "Kamera kecepatan, jalan raya", "ms", "Kamera laju, jalan utama",
                "th", "กล้องจับความเร็ว ทางหลวง", "vi", "Camera tốc độ, quốc lộ", "ja", "速度取締機（幹線道路）",
                "ko", "단속 카메라, 국도", "zh", "测速摄像头，公路", "zh_TW", "測速照相，公路",
                "sv", "Fartkameror, landsväg", "fi", "Nopeuskamerat, maantie", "et", "Kiiruskaamerad, maanteel",
                "hu", "Traffipaxok, országút",
                "bg", "Камери, главни пътища", "cs", "Radary na silnicích", "da", "Fartkameraer, landeveje",
                "el", "Κάμερες, εθνικοί δρόμοι", "hr", "Kamere, glavne ceste",
                "lt", "Kameros, magistraliniai keliai", "nb", "Fartskameraer, landeveier",
                "ro", "Camere, drumuri naționale", "sk", "Radary na cestách", "sl", "Radarji, glavne ceste");

        s("key_freeways", "Speed cams, freeways",
                "fr", "Radars sur autoroute", "de", "Blitzer, Autobahn", "es", "Radares, autopista",
                "it", "Autovelox, autostrada", "pt", "Radares, autoestrada", "nl", "Flitspalen, snelweg",
                "pl", "Fotoradary, autostrada", "ru", "Камеры, автомагистраль", "uk", "Камери, автомагістраль",
                "tr", "Radarlar, otoyol", "ar", "كاميرات السرعة، الطرق السريعة", "hi", "स्पीड कैमरे, एक्सप्रेसवे",
                "id", "Kamera kecepatan, jalan tol", "ms", "Kamera laju, lebuh raya",
                "th", "กล้องจับความเร็ว ทางด่วน", "vi", "Camera tốc độ, cao tốc", "ja", "速度取締機（高速道路）",
                "ko", "단속 카메라, 고속도로", "zh", "测速摄像头，高速公路", "zh_TW", "測速照相，高速公路",
                "sv", "Fartkameror, motorväg", "fi", "Nopeuskamerat, moottoritie", "et", "Kiiruskaamerad, kiirteel",
                "hu", "Traffipaxok, autópálya",
                "bg", "Камери, магистрали", "cs", "Radary na dálnicích", "da", "Fartkameraer, motorveje",
                "el", "Κάμερες, αυτοκινητόδρομοι", "hr", "Kamere, autoceste", "lt", "Kameros, automagistralės",
                "nb", "Fartskameraer, motorveier", "ro", "Camere, autostrăzi", "sk", "Radary na diaľniciach",
                "sl", "Radarji, avtoceste");

        s("key_blocked", "Blocked lanes",
                "fr", "Voies bloquées", "de", "Gesperrte Spuren", "es", "Carriles bloqueados",
                "it", "Corsie bloccate", "pt", "Faixas bloqueadas", "nl", "Geblokkeerde rijstroken",
                "pl", "Zablokowane pasy", "ru", "Перекрытые полосы", "uk", "Перекриті смуги",
                "tr", "Kapalı şeritler", "ar", "مسارات مغلقة", "hi", "बंद लेन", "id", "Lajur tertutup",
                "ms", "Lorong tersekat", "th", "ช่องทางถูกปิด", "vi", "Làn đường bị chặn", "ja", "車線規制",
                "ko", "차단된 차로", "zh", "车道封闭", "zh_TW", "車道封閉", "sv", "Blockerade körfält",
                "fi", "Suljetut kaistat", "et", "Suletud sõidurajad", "hu", "Lezárt sávok",
                "bg", "Блокирани ленти", "cs", "Zablokované pruhy", "da", "Spærrede vognbaner",
                "el", "Κλειστές λωρίδες", "hr", "Blokirane trake", "lt", "Užblokuotos juostos",
                "nb", "Sperrede felt", "ro", "Benzi blocate", "sk", "Zablokované pruhy", "sl", "Zaprti pasovi");

        s("key_between", "Gap between alerts",
                "fr", "Écart entre deux alertes", "de", "Abstand zwischen Warnungen", "es", "Separación entre alertas",
                "it", "Distanza tra avvisi", "pt", "Intervalo entre alertas", "nl", "Afstand tussen waarschuwingen",
                "pl", "Odstęp między ostrzeżeniami", "ru", "Интервал между оповещениями", "uk", "Інтервал між сповіщеннями",
                "tr", "Uyarılar arası mesafe", "ar", "المسافة بين التنبيهات", "hi", "अलर्ट के बीच दूरी",
                "id", "Jarak antar peringatan", "ms", "Jarak antara amaran", "th", "ระยะห่างระหว่างการแจ้งเตือน",
                "vi", "Khoảng cách giữa các cảnh báo", "ja", "警告の間隔", "ko", "경고 간 간격",
                "zh", "警报间隔", "zh_TW", "警示間隔", "sv", "Avstånd mellan varningar",
                "fi", "Varoitusten väli", "et", "Hoiatuste vahe", "hu", "Figyelmeztetések közötti távolság",
                "bg", "Интервал между предупрежденията", "cs", "Rozestup mezi upozorněními",
                "da", "Afstand mellem advarsler", "el", "Απόσταση μεταξύ ειδοποιήσεων",
                "hr", "Razmak između upozorenja", "lt", "Tarpas tarp įspėjimų", "nb", "Avstand mellom varsler",
                "ro", "Interval între alerte", "sk", "Rozostup medzi upozorneniami", "sl", "Razmik med opozorili");

        s("key_cameras", "Speed cams, all types",
                "fr", "Radars, tous types", "de", "Blitzer, alle Arten", "es", "Radares, todos los tipos",
                "it", "Autovelox, tutti i tipi", "pt", "Radares, todos os tipos", "nl", "Flitspalen, alle soorten",
                "pl", "Fotoradary, wszystkie typy", "ru", "Камеры, все типы", "uk", "Камери, усі типи",
                "tr", "Radarlar, tüm türler", "ar", "كاميرات السرعة، كل الأنواع", "hi", "स्पीड कैमरे, सभी प्रकार",
                "id", "Kamera kecepatan, semua jenis", "ms", "Kamera laju, semua jenis",
                "th", "กล้องจับความเร็ว ทุกประเภท", "vi", "Camera tốc độ, mọi loại", "ja", "速度取締機（すべて）",
                "ko", "단속 카메라, 전체", "zh", "测速摄像头，全部类型", "zh_TW", "測速照相，所有類型",
                "sv", "Fartkameror, alla typer", "fi", "Nopeuskamerat, kaikki tyypit", "et", "Kiiruskaamerad, kõik tüübid",
                "hu", "Traffipaxok, minden típus",
                "bg", "Камери, всички видове", "cs", "Radary, všechny typy", "da", "Fartkameraer, alle typer",
                "el", "Κάμερες, όλοι οι τύποι", "hr", "Kamere, sve vrste", "lt", "Kameros, visų tipų",
                "nb", "Fartskameraer, alle typer", "ro", "Camere, toate tipurile", "sk", "Radary, všetky typy",
                "sl", "Radarji, vse vrste");

        s("key_zones", "Enforcement zones",
                "fr", "Zones de contrôle", "de", "Kontrollzonen", "es", "Zonas de control",
                "it", "Zone di controllo", "pt", "Zonas de fiscalização", "nl", "Controlezones",
                "pl", "Strefy kontroli", "ru", "Зоны контроля", "uk", "Зони контролю",
                "tr", "Denetim bölgeleri", "ar", "مناطق المراقبة", "hi", "निगरानी क्षेत्र",
                "id", "Zona penegakan", "ms", "Zon penguatkuasaan", "th", "เขตตรวจจับ",
                "vi", "Khu vực kiểm soát", "ja", "取締区域", "ko", "단속 구역", "zh", "执法区域", "zh_TW", "執法區域",
                "sv", "Kontrollzoner", "fi", "Valvonta-alueet", "et", "Kontrollialad", "hu", "Ellenőrzési zónák",
                "bg", "Зони за контрол", "cs", "Zóny kontroly", "da", "Kontrolzoner", "el", "Ζώνες ελέγχου",
                "hr", "Zone nadzora", "lt", "Kontrolės zonos", "nb", "Kontrollsoner", "ro", "Zone de control",
                "sk", "Zóny kontroly", "sl", "Območja nadzora");

        s("waze_value", "Waze's value",
                "fr", "Valeur de Waze", "de", "Wert von Waze", "es", "Valor de Waze", "it", "Valore di Waze",
                "pt", "Valor do Waze", "nl", "Waarde van Waze", "pl", "Wartość Waze", "ru", "Значение Waze",
                "uk", "Значення Waze", "tr", "Waze değeri", "ar", "قيمة Waze", "hi", "Waze का मान",
                "id", "Nilai Waze", "ms", "Nilai Waze", "th", "ค่าของ Waze", "vi", "Giá trị của Waze",
                "ja", "Wazeの値", "ko", "Waze 기본값", "zh", "Waze 默认值", "zh_TW", "Waze 預設值",
                "sv", "Wazes värde", "fi", "Wazen arvo", "et", "Waze'i väärtus", "hu", "Waze értéke",
                "bg", "Стойността на Waze", "cs", "Hodnota z Waze", "da", "Wazes værdi", "el", "Τιμή του Waze",
                "hr", "Wazeova vrijednost", "lt", "Waze reikšmė", "nb", "Wazes verdi", "ro", "Valoarea Waze",
                "sk", "Hodnota z Waze", "sl", "Vrednost Wazea");

        s("custom", "Custom · tap to undo",
                "fr", "Personnalisé · toucher pour annuler", "de", "Eigener Wert · zum Zurücksetzen tippen",
                "es", "Personalizado · toca para deshacer", "it", "Personalizzato · tocca per annullare",
                "pt", "Personalizado · toque para desfazer", "nl", "Aangepast · tik om te herstellen",
                "pl", "Własne · dotknij, aby cofnąć", "ru", "Своё · нажмите для отмены",
                "uk", "Власне · торкніться, щоб скасувати", "tr", "Özel · geri almak için dokunun",
                "ar", "مخصص · انقر للتراجع", "hi", "कस्टम · पूर्ववत करने के लिए टैप करें",
                "id", "Kustom · ketuk untuk membatalkan", "ms", "Tersuai · ketik untuk buat asal",
                "th", "กำหนดเอง · แตะเพื่อยกเลิก", "vi", "Tùy chỉnh · chạm để hoàn tác",
                "ja", "カスタム · タップで元に戻す", "ko", "사용자 지정 · 탭하여 되돌리기",
                "zh", "自定义 · 点按以撤销", "zh_TW", "自訂 · 輕觸以復原", "sv", "Anpassat · tryck för att ångra",
                "fi", "Mukautettu · napauta kumotaksesi", "et", "Kohandatud · puuduta tühistamiseks",
                "hu", "Egyéni · koppints a visszavonáshoz",
                "bg", "По избор · докосни за отмяна", "cs", "Vlastní · klepnutím vrátíte",
                "da", "Tilpasset · tryk for at fortryde", "el", "Προσαρμοσμένο · πάτα για αναίρεση",
                "hr", "Prilagođeno · dodirni za poništavanje", "lt", "Pasirinktinis · paliesk, kad atšauktum",
                "nb", "Egendefinert · trykk for å angre", "ro", "Personalizat · atinge pentru anulare",
                "sk", "Vlastné · ťuknutím vrátite", "sl", "Po meri · tapni za razveljavitev");

        s("from_level", "Level",
                "fr", "Niveau", "de", "Stufe", "es", "Nivel", "it", "Livello", "pt", "Nível", "nl", "Niveau",
                "pl", "Poziom", "ru", "Уровень", "uk", "Рівень", "tr", "Seviye", "ar", "المستوى", "hi", "स्तर",
                "id", "Level", "ms", "Tahap", "th", "ระดับ", "vi", "Mức", "ja", "レベル", "ko", "단계",
                "zh", "级别", "zh_TW", "等級", "sv", "Nivå", "fi", "Taso", "et", "Tase", "hu", "Szint",
                "bg", "Ниво", "cs", "Stupeň", "da", "Niveau", "el", "Επίπεδο", "hr", "Razina", "lt", "Lygis",
                "nb", "Nivå", "ro", "Nivel", "sk", "Stupeň", "sl", "Stopnja");

        s("restart", "Restart Waze to apply",
                "fr", "Redémarrer Waze pour appliquer", "de", "Waze neu starten, um anzuwenden",
                "es", "Reiniciar Waze para aplicar", "it", "Riavvia Waze per applicare",
                "pt", "Reiniciar o Waze para aplicar", "nl", "Waze herstarten om toe te passen",
                "pl", "Uruchom ponownie Waze, aby zastosować", "ru", "Перезапустить Waze для применения",
                "uk", "Перезапустити Waze, щоб застосувати", "tr", "Uygulamak için Waze'i yeniden başlat",
                "ar", "أعد تشغيل Waze للتطبيق", "hi", "लागू करने के लिए Waze दोबारा शुरू करें",
                "id", "Mulai ulang Waze untuk menerapkan", "ms", "Mulakan semula Waze untuk menggunakan",
                "th", "เริ่ม Waze ใหม่เพื่อใช้การตั้งค่า", "vi", "Khởi động lại Waze để áp dụng",
                "ja", "Wazeを再起動して適用", "ko", "적용하려면 Waze 다시 시작",
                "zh", "重启 Waze 以应用", "zh_TW", "重新啟動 Waze 以套用", "sv", "Starta om Waze för att tillämpa",
                "fi", "Käynnistä Waze uudelleen ottaaksesi käyttöön", "et", "Rakendamiseks taaskäivita Waze",
                "hu", "Waze újraindítása az alkalmazáshoz",
                "bg", "Рестартирай Waze, за да се приложи", "cs", "Restartovat Waze",
                "da", "Genstart Waze for at anvende", "el", "Επανεκκίνηση του Waze για εφαρμογή",
                "hr", "Ponovno pokreni Waze za primjenu", "lt", "Perkraukite Waze, kad įsigaliotų",
                "nb", "Start Waze på nytt for å bruke det", "ro", "Repornește Waze ca să aplice",
                "sk", "Reštartovať Waze", "sl", "Znova zaženi Waze za uveljavitev");

        s("done", "Done",
                "fr", "Terminé", "de", "Fertig", "es", "Listo", "it", "Fine", "pt", "Concluído", "nl", "Klaar",
                "pl", "Gotowe", "ru", "Готово", "uk", "Готово", "tr", "Bitti", "ar", "تم", "hi", "हो गया",
                "id", "Selesai", "ms", "Selesai", "th", "เสร็จสิ้น", "vi", "Xong", "ja", "完了", "ko", "완료",
                "zh", "完成", "zh_TW", "完成", "sv", "Klar", "fi", "Valmis", "et", "Valmis", "hu", "Kész",
                "bg", "Готово", "cs", "Hotovo", "da", "Færdig", "el", "Τέλος", "hr", "Gotovo", "lt", "Atlikta",
                "nb", "Ferdig", "ro", "Gata", "sk", "Hotovo", "sl", "Končano");

        // endregion

        // region banner "next alert" line

        s("next", "Next: %s",
                "fr", "Ensuite : %s", "de", "Danach: %s", "es", "Después: %s", "it", "Poi: %s",
                "pt", "Depois: %s", "nl", "Daarna: %s", "pl", "Następnie: %s", "ru", "Далее: %s",
                "uk", "Далі: %s", "tr", "Sonra: %s", "ar", "التالي: %s", "hi", "इसके बाद: %s",
                "id", "Berikutnya: %s", "ms", "Seterusnya: %s", "th", "ถัดไป: %s", "vi", "Tiếp theo: %s",
                "ja", "次：%s", "ko", "다음: %s", "zh", "接下来：%s", "zh_TW", "接下來：%s",
                "sv", "Sedan: %s", "fi", "Seuraavaksi: %s", "et", "Järgmisena: %s", "hu", "Utána: %s",
                "bg", "Следва: %s", "cs", "Dále: %s", "da", "Derefter: %s", "el", "Ακολουθεί: %s",
                "hr", "Zatim: %s", "lt", "Toliau: %s", "nb", "Deretter: %s", "ro", "Urmează: %s",
                "sk", "Ďalej: %s", "sl", "Nato: %s");

        s("also", "Also: %s",
                "fr", "Aussi : %s", "de", "Auch: %s", "es", "También: %s", "it", "Anche: %s",
                "pt", "Também: %s", "nl", "Ook: %s", "pl", "Także: %s", "ru", "Также: %s",
                "uk", "Також: %s", "tr", "Ayrıca: %s", "ar", "أيضًا: %s", "hi", "साथ ही: %s",
                "id", "Juga: %s", "ms", "Juga: %s", "th", "และ: %s", "vi", "Cũng có: %s",
                "ja", "ほかに：%s", "ko", "또한: %s", "zh", "另有：%s", "zh_TW", "另有：%s",
                "sv", "Även: %s", "fi", "Myös: %s", "et", "Ka: %s", "hu", "Továbbá: %s",
                "bg", "Също: %s", "cs", "Také: %s", "da", "Også: %s", "el", "Επίσης: %s", "hr", "Također: %s",
                "lt", "Taip pat: %s", "nb", "Også: %s", "ro", "De asemenea: %s", "sk", "Tiež: %s",
                "sl", "Tudi: %s");

        s("k_zone", "enforcement zone",
                "fr", "zone de contrôle", "de", "Kontrollzone", "es", "zona de control", "it", "zona di controllo",
                "pt", "zona de fiscalização", "nl", "controlezone", "pl", "strefa kontroli", "ru", "зона контроля",
                "uk", "зона контролю", "tr", "denetim bölgesi", "ar", "منطقة مراقبة", "hi", "निगरानी क्षेत्र",
                "id", "zona penegakan", "ms", "zon penguatkuasaan", "th", "เขตตรวจจับ", "vi", "khu vực kiểm soát",
                "ja", "取締区域", "ko", "단속 구역", "zh", "执法区域", "zh_TW", "執法區域",
                "sv", "kontrollzon", "fi", "valvonta-alue", "et", "kontrolliala", "hu", "ellenőrzési zóna",
                "bg", "зона за контрол", "cs", "zóna kontroly", "da", "kontrolzone", "el", "ζώνη ελέγχου",
                "hr", "zona nadzora", "lt", "kontrolės zona", "nb", "kontrollsone", "ro", "zonă de control",
                "sk", "zóna kontroly", "sl", "območje nadzora");

        s("k_police", "police",
                "fr", "police", "de", "Polizei", "es", "policía", "it", "polizia", "pt", "polícia", "nl", "politie",
                "pl", "policja", "ru", "полиция", "uk", "поліція", "tr", "polis", "ar", "شرطة", "hi", "पुलिस",
                "id", "polisi", "ms", "polis", "th", "ตำรวจ", "vi", "cảnh sát", "ja", "警察", "ko", "경찰",
                "zh", "警察", "zh_TW", "警察", "sv", "polis", "fi", "poliisi", "et", "politsei", "hu", "rendőrség",
                "bg", "полиция", "cs", "policie", "da", "politi", "el", "αστυνομία", "hr", "policija",
                "lt", "policija", "nb", "politi", "ro", "poliție", "sk", "polícia", "sl", "policija");

        s("k_crash", "crash",
                "fr", "accident", "de", "Unfall", "es", "accidente", "it", "incidente", "pt", "acidente",
                "nl", "ongeval", "pl", "wypadek", "ru", "ДТП", "uk", "ДТП", "tr", "kaza", "ar", "حادث",
                "hi", "दुर्घटना", "id", "kecelakaan", "ms", "kemalangan", "th", "อุบัติเหตุ", "vi", "tai nạn",
                "ja", "事故", "ko", "사고", "zh", "事故", "zh_TW", "事故", "sv", "olycka", "fi", "onnettomuus",
                "et", "õnnetus", "hu", "baleset",
                "bg", "катастрофа", "cs", "nehoda", "da", "uheld", "el", "ατύχημα", "hr", "nesreća",
                "lt", "eismo įvykis", "nb", "ulykke", "ro", "accident", "sk", "nehoda", "sl", "nesreča");

        s("k_camera", "speed cam",
                "fr", "radar", "de", "Blitzer", "es", "radar", "it", "autovelox", "pt", "radar", "nl", "flitspaal",
                "pl", "fotoradar", "ru", "камера", "uk", "камера", "tr", "radar", "ar", "كاميرا سرعة",
                "hi", "स्पीड कैमरा", "id", "kamera kecepatan", "ms", "kamera laju", "th", "กล้องจับความเร็ว",
                "vi", "camera tốc độ", "ja", "速度取締機", "ko", "단속 카메라", "zh", "测速摄像头", "zh_TW", "測速照相",
                "sv", "fartkamera", "fi", "nopeuskamera", "et", "kiiruskaamera", "hu", "traffipax",
                "bg", "камера", "cs", "radar", "da", "fartkamera", "el", "κάμερα", "hr", "kamera", "lt", "kamera",
                "nb", "fartskamera", "ro", "cameră", "sk", "radar", "sl", "radar");

        s("k_jam", "traffic jam",
                "fr", "embouteillage", "de", "Stau", "es", "atasco", "it", "coda", "pt", "congestionamento",
                "nl", "file", "pl", "korek", "ru", "пробка", "uk", "затор", "tr", "trafik sıkışıklığı",
                "ar", "ازدحام", "hi", "ट्रैफ़िक जाम", "id", "kemacetan", "ms", "kesesakan", "th", "รถติด",
                "vi", "tắc đường", "ja", "渋滞", "ko", "교통 체증", "zh", "拥堵", "zh_TW", "壅塞",
                "sv", "kö", "fi", "ruuhka", "et", "ummik", "hu", "dugó",
                "bg", "задръстване", "cs", "zácpa", "da", "trafikprop", "el", "μποτιλιάρισμα", "hr", "gužva",
                "lt", "spūstis", "nb", "kø", "ro", "ambuteiaj", "sk", "zápcha", "sl", "zastoj");

        s("k_blocked", "blocked lane",
                "fr", "voie bloquée", "de", "gesperrte Spur", "es", "carril bloqueado", "it", "corsia bloccata",
                "pt", "faixa bloqueada", "nl", "geblokkeerde rijstrook", "pl", "zablokowany pas",
                "ru", "перекрытая полоса", "uk", "перекрита смуга", "tr", "kapalı şerit", "ar", "مسار مغلق",
                "hi", "बंद लेन", "id", "lajur tertutup", "ms", "lorong tersekat", "th", "ช่องทางถูกปิด",
                "vi", "làn bị chặn", "ja", "車線規制", "ko", "차로 차단", "zh", "车道封闭", "zh_TW", "車道封閉",
                "sv", "blockerat körfält", "fi", "suljettu kaista", "et", "suletud sõidurada", "hu", "lezárt sáv",
                "bg", "блокирана лента", "cs", "zablokovaný pruh", "da", "spærret vognbane",
                "el", "κλειστή λωρίδα", "hr", "blokirana traka", "lt", "užblokuota juosta", "nb", "sperret felt",
                "ro", "bandă blocată", "sk", "zablokovaný pruh", "sl", "zaprt pas");

        s("k_closure", "closure",
                "fr", "route fermée", "de", "Sperrung", "es", "corte de vía", "it", "strada chiusa",
                "pt", "via interditada", "nl", "afsluiting", "pl", "zamknięta droga", "ru", "перекрытие",
                "uk", "перекриття", "tr", "yol kapalı", "ar", "طريق مغلق", "hi", "सड़क बंद",
                "id", "jalan ditutup", "ms", "jalan ditutup", "th", "ถนนปิด", "vi", "đường bị đóng",
                "ja", "通行止め", "ko", "도로 폐쇄", "zh", "道路封闭", "zh_TW", "道路封閉",
                "sv", "avstängd väg", "fi", "tiesulku", "et", "teesulg", "hu", "útlezárás",
                "bg", "затворен път", "cs", "uzavírka", "da", "lukket vej", "el", "κλειστός δρόμος",
                "hr", "zatvorena cesta", "lt", "uždarytas kelias", "nb", "stengt vei", "ro", "drum închis",
                "sk", "uzávierka", "sl", "zaprta cesta");

        s("k_danger", "danger zone",
                "fr", "zone dangereuse", "de", "Gefahrenzone", "es", "zona peligrosa", "it", "zona pericolosa",
                "pt", "zona de perigo", "nl", "gevarenzone", "pl", "strefa niebezpieczna", "ru", "опасная зона",
                "uk", "небезпечна зона", "tr", "tehlikeli bölge", "ar", "منطقة خطرة", "hi", "खतरनाक क्षेत्र",
                "id", "zona berbahaya", "ms", "zon bahaya", "th", "เขตอันตราย", "vi", "khu vực nguy hiểm",
                "ja", "危険地帯", "ko", "위험 지역", "zh", "危险区域", "zh_TW", "危險區域",
                "sv", "farozon", "fi", "vaara-alue", "et", "ohtlik ala", "hu", "veszélyes zóna",
                "bg", "опасна зона", "cs", "nebezpečná zóna", "da", "farezone", "el", "ζώνη κινδύνου",
                "hr", "zona opasnosti", "lt", "pavojinga zona", "nb", "faresone", "ro", "zonă periculoasă",
                "sk", "nebezpečná zóna", "sl", "nevarno območje");

        s("k_hazard", "hazard",
                "fr", "danger", "de", "Gefahr", "es", "peligro", "it", "pericolo", "pt", "perigo", "nl", "gevaar",
                "pl", "zagrożenie", "ru", "опасность", "uk", "небезпека", "tr", "tehlike", "ar", "خطر",
                "hi", "खतरा", "id", "bahaya", "ms", "bahaya", "th", "อันตราย", "vi", "nguy hiểm",
                "ja", "危険", "ko", "위험", "zh", "危险", "zh_TW", "危險", "sv", "fara", "fi", "vaara",
                "et", "oht", "hu", "veszély",
                "bg", "опасност", "cs", "nebezpečí", "da", "fare", "el", "κίνδυνος", "hr", "opasnost",
                "lt", "pavojus", "nb", "fare", "ro", "pericol", "sk", "nebezpečenstvo", "sl", "nevarnost");

        // endregion

        // region units (imperial ones stay English outside the countries that use them)

        s("u_m", "m", "ru", "м", "uk", "м", "ar", "م", "hi", "मी", "th", "ม.", "zh", "米", "zh_TW", "公尺",
                "bg", "м", "cs", "m", "da", "m", "el", "μ.", "hr", "m", "lt", "m", "nb", "m", "ro", "m",
                "sk", "m", "sl", "m");
        s("u_km", "km", "ru", "км", "uk", "км", "ar", "كم", "hi", "किमी", "th", "กม.", "zh", "公里", "zh_TW", "公里",
                "bg", "км", "cs", "km", "da", "km", "el", "χλμ.", "hr", "km", "lt", "km", "nb", "km", "ro", "km",
                "sk", "km", "sl", "km");
        s("u_ft", "ft",
                "bg", "фт", "cs", "ft", "da", "ft", "el", "πόδια", "hr", "ft", "lt", "pėd.", "nb", "fot",
                "ro", "ft", "sk", "ft", "sl", "ft");
        s("u_mi", "mi",
                "bg", "мили", "cs", "mi", "da", "mi", "el", "μίλια", "hr", "mi", "lt", "myl.", "nb", "mi",
                "ro", "mi", "sk", "mi", "sl", "mi");
        s("u_min", "min", "ru", "мин", "uk", "хв", "ar", "د", "hi", "मि", "th", "นาที", "tr", "dk",
                "ja", "分", "ko", "분", "zh", "分钟", "zh_TW", "分鐘",
                "bg", "мин", "cs", "min", "da", "min", "el", "λεπ.", "hr", "min", "lt", "min.", "nb", "min",
                "ro", "min", "sk", "min", "sl", "min");
        s("u_s", "s", "ru", "с", "uk", "с", "ar", "ث", "hi", "से", "th", "วิ", "tr", "sn",
                "ja", "秒", "ko", "초", "zh", "秒", "zh_TW", "秒",
                "bg", "с", "cs", "s", "da", "s", "el", "δευτ.", "hr", "s", "lt", "s", "nb", "s", "ro", "s",
                "sk", "s", "sl", "s");

        // endregion
    }
}
