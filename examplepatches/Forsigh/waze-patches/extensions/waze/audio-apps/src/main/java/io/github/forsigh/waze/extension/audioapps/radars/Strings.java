package io.github.forsigh.waze.extension.audioapps.radars;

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
                "fi", "Varoitusetäisyydet", "et", "Hoiatuste kaugused", "hu", "Figyelmeztetési távolságok");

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
                "hu", "Milyen messziről figyelmeztet a Waze. A módosítások a Waze újraindítása után lépnek életbe.");

        s("rb_row_sub", "Speed cameras from Radarbot",
                "fr", "Radars de la base Radarbot", "de", "Blitzer aus Radarbot", "es", "Radares de Radarbot",
                "it", "Autovelox da Radarbot", "pt", "Radares do Radarbot", "nl", "Flitspalen van Radarbot",
                "pl", "Fotoradary z Radarbot", "ru", "Камеры из Radarbot", "uk", "Камери з Radarbot",
                "tr", "Radarbot'tan radarlar", "ar", "كاميرات السرعة من Radarbot", "hi", "Radarbot से स्पीड कैमरे",
                "id", "Kamera kecepatan dari Radarbot", "ms", "Kamera laju daripada Radarbot",
                "th", "กล้องจับความเร็วจาก Radarbot", "vi", "Camera tốc độ từ Radarbot", "ja", "Radarbotの取締機",
                "ko", "Radarbot 과속 카메라", "zh", "来自 Radarbot 的测速摄像头", "zh_TW", "來自 Radarbot 的測速照相",
                "sv", "Fartkameror från Radarbot", "fi", "Nopeuskamerat Radarbotista", "et", "Kiiruskaamerad Radarbotist",
                "hu", "Traffipaxok a Radarbotból");

        s("rb_subtitle", "Fixed speed cameras from the Radarbot database, shown as a card about 1 km ahead.",
                "fr", "Radars fixes de la base Radarbot, affichés sur une carte environ 1 km avant.",
                "de", "Feste Blitzer aus der Radarbot-Datenbank, etwa 1 km vorher als Karte angezeigt.",
                "es", "Radares fijos de la base de datos de Radarbot, mostrados en una tarjeta unos 1 km antes.",
                "it", "Autovelox fissi dal database Radarbot, mostrati in una scheda circa 1 km prima.",
                "pt", "Radares fixos do banco de dados Radarbot, mostrados em um cartão cerca de 1 km antes.",
                "nl", "Vaste flitspalen uit de Radarbot-database, ongeveer 1 km vooraf als kaart getoond.",
                "pl", "Stacjonarne fotoradary z bazy Radarbot, pokazywane na karcie około 1 km wcześniej.",
                "ru", "Стационарные камеры из базы Radarbot, показываются карточкой примерно за 1 км.",
                "uk", "Стаціонарні камери з бази Radarbot, показуються карткою приблизно за 1 км.",
                "tr", "Radarbot veritabanındaki sabit radarlar, yaklaşık 1 km önce bir kartta gösterilir.",
                "ar", "كاميرات السرعة الثابتة من قاعدة بيانات Radarbot، تظهر في بطاقة قبل نحو 1 كم.",
                "hi", "Radarbot डेटाबेस के स्थिर स्पीड कैमरे, लगभग 1 किमी पहले एक कार्ड में दिखाए जाते हैं।",
                "id", "Kamera kecepatan tetap dari database Radarbot, ditampilkan sebagai kartu sekitar 1 km sebelumnya.",
                "ms", "Kamera laju tetap daripada pangkalan data Radarbot, dipaparkan sebagai kad kira-kira 1 km sebelum.",
                "th", "กล้องจับความเร็วแบบติดตั้งถาวรจากฐานข้อมูล Radarbot แสดงเป็นการ์ดล่วงหน้าประมาณ 1 กม.",
                "vi", "Camera tốc độ cố định từ cơ sở dữ liệu Radarbot, hiển thị dạng thẻ trước khoảng 1 km.",
                "ja", "Radarbotデータベースの固定式取締機を、約1 km手前からカードで表示します。",
                "ko", "Radarbot 데이터베이스의 고정식 과속 카메라를 약 1km 전부터 카드로 표시합니다.",
                "zh", "来自 Radarbot 数据库的固定测速摄像头，约提前 1 公里以卡片显示。",
                "zh_TW", "來自 Radarbot 資料庫的固定測速照相，約提前 1 公里以卡片顯示。",
                "sv", "Fasta fartkameror från Radarbots databas, visas som ett kort cirka 1 km före.",
                "fi", "Kiinteät nopeuskamerat Radarbotin tietokannasta, näytetään korttina noin 1 km ennen.",
                "et", "Radarboti andmebaasi statsionaarsed kiiruskaamerad, kuvatakse kaardina umbes 1 km enne.",
                "hu", "Fix traffipaxok a Radarbot adatbázisából, nagyjából 1 km-rel előtte kártyán megjelenítve.");

        // endregion

        // region alert distances sheet

        s("lvl_standard", "Standard",
                "fr", "Standard", "de", "Standard", "es", "Estándar", "it", "Standard", "pt", "Padrão",
                "nl", "Standaard", "pl", "Standardowy", "ru", "Стандарт", "uk", "Стандарт", "tr", "Standart",
                "ar", "قياسي", "hi", "मानक", "id", "Standar", "ms", "Standard", "th", "มาตรฐาน",
                "vi", "Tiêu chuẩn", "ja", "標準", "ko", "표준", "zh", "标准", "zh_TW", "標準",
                "sv", "Standard", "fi", "Vakio", "et", "Tavaline", "hu", "Normál");

        s("lvl_moderate", "Moderate",
                "fr", "Modéré", "de", "Mittel", "es", "Moderado", "it", "Moderato", "pt", "Moderado",
                "nl", "Gemiddeld", "pl", "Umiarkowany", "ru", "Умеренный", "uk", "Помірний", "tr", "Orta",
                "ar", "متوسط", "hi", "मध्यम", "id", "Sedang", "ms", "Sederhana", "th", "ปานกลาง",
                "vi", "Vừa", "ja", "やや早め", "ko", "보통", "zh", "适中", "zh_TW", "適中",
                "sv", "Måttlig", "fi", "Kohtalainen", "et", "Mõõdukas", "hu", "Mérsékelt");

        s("lvl_heavier", "Heavier",
                "fr", "Fort", "de", "Stark", "es", "Alto", "it", "Alto", "pt", "Alto",
                "nl", "Sterk", "pl", "Mocny", "ru", "Сильный", "uk", "Сильний", "tr", "Yüksek",
                "ar", "مرتفع", "hi", "अधिक", "id", "Tinggi", "ms", "Tinggi", "th", "สูง",
                "vi", "Cao", "ja", "早め", "ko", "강하게", "zh", "较远", "zh_TW", "較遠",
                "sv", "Kraftig", "fi", "Voimakas", "et", "Tugev", "hu", "Erős");

        s("prio_title", "Priority alert",
                "fr", "Alerte prioritaire", "de", "Vorrangige Warnung", "es", "Alerta prioritaria",
                "it", "Avviso prioritario", "pt", "Alerta prioritário", "nl", "Voorrangswaarschuwing",
                "pl", "Ostrzeżenie priorytetowe", "ru", "Приоритетное оповещение", "uk", "Пріоритетне сповіщення",
                "tr", "Öncelikli uyarı", "ar", "تنبيه ذو أولوية", "hi", "प्राथमिक अलर्ट",
                "id", "Peringatan prioritas", "ms", "Amaran keutamaan", "th", "การแจ้งเตือนสำคัญ",
                "vi", "Cảnh báo ưu tiên", "ja", "優先する警告", "ko", "우선 경고",
                "zh", "优先警报", "zh_TW", "優先警示", "sv", "Prioriterad varning",
                "fi", "Ensisijainen varoitus", "et", "Eelistatud hoiatus", "hu", "Elsőbbségi figyelmeztetés");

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
                "hu", "Megtartja a sávot akkor is, ha egy másik figyelmeztetés közelebb van");

        s("prio_none", "None",
                "fr", "Aucune", "de", "Keine", "es", "Ninguna", "it", "Nessuno", "pt", "Nenhum",
                "nl", "Geen", "pl", "Brak", "ru", "Нет", "uk", "Немає", "tr", "Yok",
                "ar", "لا شيء", "hi", "कोई नहीं", "id", "Tidak ada", "ms", "Tiada", "th", "ไม่มี",
                "vi", "Không", "ja", "なし", "ko", "없음", "zh", "无", "zh_TW", "無",
                "sv", "Ingen", "fi", "Ei mitään", "et", "Puudub", "hu", "Nincs");

        s("prio_police", "Police",
                "fr", "Police", "de", "Polizei", "es", "Policía", "it", "Polizia", "pt", "Polícia",
                "nl", "Politie", "pl", "Policja", "ru", "Полиция", "uk", "Поліція", "tr", "Polis",
                "ar", "الشرطة", "hi", "पुलिस", "id", "Polisi", "ms", "Polis", "th", "ตำรวจ",
                "vi", "Cảnh sát", "ja", "警察", "ko", "경찰", "zh", "警察", "zh_TW", "警察",
                "sv", "Polis", "fi", "Poliisi", "et", "Politsei", "hu", "Rendőrség");

        s("prio_camera", "Speed cams",
                "fr", "Radars", "de", "Blitzer", "es", "Radares", "it", "Autovelox", "pt", "Radares",
                "nl", "Flitspalen", "pl", "Fotoradary", "ru", "Камеры", "uk", "Камери", "tr", "Radarlar",
                "ar", "كاميرات السرعة", "hi", "स्पीड कैमरे", "id", "Kamera kecepatan", "ms", "Kamera laju",
                "th", "กล้องจับความเร็ว", "vi", "Camera tốc độ", "ja", "速度取締機", "ko", "단속 카메라",
                "zh", "测速摄像头", "zh_TW", "測速照相", "sv", "Fartkameror", "fi", "Nopeuskamerat",
                "et", "Kiiruskaamerad", "hu", "Traffipaxok");

        s("prio_accident", "Crashes",
                "fr", "Accidents", "de", "Unfälle", "es", "Accidentes", "it", "Incidenti", "pt", "Acidentes",
                "nl", "Ongevallen", "pl", "Wypadki", "ru", "ДТП", "uk", "ДТП", "tr", "Kazalar",
                "ar", "الحوادث", "hi", "दुर्घटनाएं", "id", "Kecelakaan", "ms", "Kemalangan", "th", "อุบัติเหตุ",
                "vi", "Tai nạn", "ja", "事故", "ko", "사고", "zh", "事故", "zh_TW", "事故",
                "sv", "Olyckor", "fi", "Onnettomuudet", "et", "Õnnetused", "hu", "Balesetek");

        s("prio_hazard", "Hazards",
                "fr", "Dangers", "de", "Gefahren", "es", "Peligros", "it", "Pericoli", "pt", "Perigos",
                "nl", "Gevaren", "pl", "Zagrożenia", "ru", "Опасности", "uk", "Небезпеки", "tr", "Tehlikeler",
                "ar", "المخاطر", "hi", "खतरे", "id", "Bahaya", "ms", "Bahaya", "th", "อันตราย",
                "vi", "Nguy hiểm", "ja", "危険", "ko", "위험", "zh", "危险", "zh_TW", "危險",
                "sv", "Faror", "fi", "Vaarat", "et", "Ohud", "hu", "Veszélyek");

        s("prio_zone", "Zones",
                "fr", "Zones", "de", "Zonen", "es", "Zonas", "it", "Zone", "pt", "Zonas",
                "nl", "Zones", "pl", "Strefy", "ru", "Зоны", "uk", "Зони", "tr", "Bölgeler",
                "ar", "المناطق", "hi", "ज़ोन", "id", "Zona", "ms", "Zon", "th", "โซน",
                "vi", "Khu vực", "ja", "取締区域", "ko", "단속 구역", "zh", "区域", "zh_TW", "區域",
                "sv", "Zoner", "fi", "Alueet", "et", "Tsoonid", "hu", "Zónák");

        s("refresh_title", "Alert updates",
                "fr", "Mise à jour des alertes", "de", "Warnungs-Updates", "es", "Actualización de alertas",
                "it", "Aggiornamento avvisi", "pt", "Atualização dos alertas", "nl", "Waarschuwingsupdates",
                "pl", "Aktualizacja ostrzeżeń", "ru", "Обновление оповещений", "uk", "Оновлення сповіщень",
                "tr", "Uyarı güncellemeleri", "ar", "تحديث التنبيهات", "hi", "अलर्ट अपडेट",
                "id", "Pembaruan peringatan", "ms", "Kemas kini amaran", "th", "การอัปเดตการแจ้งเตือน",
                "vi", "Cập nhật cảnh báo", "ja", "警告の更新", "ko", "경고 업데이트",
                "zh", "警报更新", "zh_TW", "警示更新", "sv", "Varningsuppdateringar",
                "fi", "Varoitusten päivitys", "et", "Hoiatuste uuendamine", "hu", "Figyelmeztetések frissítése");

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
                "hu", "Gyakrabban: az új figyelmeztetések hamarabb érkeznek. Újraindítás után");

        s("key_traffic", "Traffic jams",
                "fr", "Embouteillages", "de", "Staus", "es", "Atascos", "it", "Code", "pt", "Congestionamentos",
                "nl", "Files", "pl", "Korki", "ru", "Пробки", "uk", "Затори", "tr", "Trafik sıkışıklığı",
                "ar", "الازدحام المروري", "hi", "ट्रैफ़िक जाम", "id", "Kemacetan", "ms", "Kesesakan",
                "th", "รถติด", "vi", "Tắc đường", "ja", "渋滞", "ko", "교통 체증", "zh", "拥堵", "zh_TW", "壅塞",
                "sv", "Köer", "fi", "Ruuhkat", "et", "Ummikud", "hu", "Dugók");

        s("key_streets", "Speed cams, streets",
                "fr", "Radars en ville", "de", "Blitzer, innerorts", "es", "Radares, ciudad",
                "it", "Autovelox, città", "pt", "Radares, cidade", "nl", "Flitspalen, bebouwde kom",
                "pl", "Fotoradary, miasto", "ru", "Камеры, город", "uk", "Камери, місто",
                "tr", "Radarlar, şehir içi", "ar", "كاميرات السرعة، داخل المدن", "hi", "स्पीड कैमरे, शहर",
                "id", "Kamera kecepatan, jalan kota", "ms", "Kamera laju, jalan bandar",
                "th", "กล้องจับความเร็ว ในเมือง", "vi", "Camera tốc độ, nội đô", "ja", "速度取締機（一般道）",
                "ko", "단속 카메라, 시내", "zh", "测速摄像头，城市道路", "zh_TW", "測速照相，市區道路",
                "sv", "Fartkameror, tätort", "fi", "Nopeuskamerat, taajama", "et", "Kiiruskaamerad, linnas",
                "hu", "Traffipaxok, lakott terület");

        s("key_highways", "Speed cams, highways",
                "fr", "Radars sur route", "de", "Blitzer, Landstraße", "es", "Radares, carretera",
                "it", "Autovelox, extraurbane", "pt", "Radares, rodovia", "nl", "Flitspalen, buitenweg",
                "pl", "Fotoradary, poza miastem", "ru", "Камеры, трасса", "uk", "Камери, траса",
                "tr", "Radarlar, şehirlerarası", "ar", "كاميرات السرعة، الطرق الرئيسية", "hi", "स्पीड कैमरे, मुख्य सड़क",
                "id", "Kamera kecepatan, jalan raya", "ms", "Kamera laju, jalan utama",
                "th", "กล้องจับความเร็ว ทางหลวง", "vi", "Camera tốc độ, quốc lộ", "ja", "速度取締機（幹線道路）",
                "ko", "단속 카메라, 국도", "zh", "测速摄像头，公路", "zh_TW", "測速照相，公路",
                "sv", "Fartkameror, landsväg", "fi", "Nopeuskamerat, maantie", "et", "Kiiruskaamerad, maanteel",
                "hu", "Traffipaxok, országút");

        s("key_freeways", "Speed cams, freeways",
                "fr", "Radars sur autoroute", "de", "Blitzer, Autobahn", "es", "Radares, autopista",
                "it", "Autovelox, autostrada", "pt", "Radares, autoestrada", "nl", "Flitspalen, snelweg",
                "pl", "Fotoradary, autostrada", "ru", "Камеры, автомагистраль", "uk", "Камери, автомагістраль",
                "tr", "Radarlar, otoyol", "ar", "كاميرات السرعة، الطرق السريعة", "hi", "स्पीड कैमरे, एक्सप्रेसवे",
                "id", "Kamera kecepatan, jalan tol", "ms", "Kamera laju, lebuh raya",
                "th", "กล้องจับความเร็ว ทางด่วน", "vi", "Camera tốc độ, cao tốc", "ja", "速度取締機（高速道路）",
                "ko", "단속 카메라, 고속도로", "zh", "测速摄像头，高速公路", "zh_TW", "測速照相，高速公路",
                "sv", "Fartkameror, motorväg", "fi", "Nopeuskamerat, moottoritie", "et", "Kiiruskaamerad, kiirteel",
                "hu", "Traffipaxok, autópálya");

        s("key_blocked", "Blocked lanes",
                "fr", "Voies bloquées", "de", "Gesperrte Spuren", "es", "Carriles bloqueados",
                "it", "Corsie bloccate", "pt", "Faixas bloqueadas", "nl", "Geblokkeerde rijstroken",
                "pl", "Zablokowane pasy", "ru", "Перекрытые полосы", "uk", "Перекриті смуги",
                "tr", "Kapalı şeritler", "ar", "مسارات مغلقة", "hi", "बंद लेन", "id", "Lajur tertutup",
                "ms", "Lorong tersekat", "th", "ช่องทางถูกปิด", "vi", "Làn đường bị chặn", "ja", "車線規制",
                "ko", "차단된 차로", "zh", "车道封闭", "zh_TW", "車道封閉", "sv", "Blockerade körfält",
                "fi", "Suljetut kaistat", "et", "Suletud sõidurajad", "hu", "Lezárt sávok");

        s("key_between", "Gap between alerts",
                "fr", "Écart entre deux alertes", "de", "Abstand zwischen Warnungen", "es", "Separación entre alertas",
                "it", "Distanza tra avvisi", "pt", "Intervalo entre alertas", "nl", "Afstand tussen waarschuwingen",
                "pl", "Odstęp między ostrzeżeniami", "ru", "Интервал между оповещениями", "uk", "Інтервал між сповіщеннями",
                "tr", "Uyarılar arası mesafe", "ar", "المسافة بين التنبيهات", "hi", "अलर्ट के बीच दूरी",
                "id", "Jarak antar peringatan", "ms", "Jarak antara amaran", "th", "ระยะห่างระหว่างการแจ้งเตือน",
                "vi", "Khoảng cách giữa các cảnh báo", "ja", "警告の間隔", "ko", "경고 간 간격",
                "zh", "警报间隔", "zh_TW", "警示間隔", "sv", "Avstånd mellan varningar",
                "fi", "Varoitusten väli", "et", "Hoiatuste vahe", "hu", "Figyelmeztetések közötti távolság");

        s("key_cameras", "Speed cams, all types",
                "fr", "Radars, tous types", "de", "Blitzer, alle Arten", "es", "Radares, todos los tipos",
                "it", "Autovelox, tutti i tipi", "pt", "Radares, todos os tipos", "nl", "Flitspalen, alle soorten",
                "pl", "Fotoradary, wszystkie typy", "ru", "Камеры, все типы", "uk", "Камери, усі типи",
                "tr", "Radarlar, tüm türler", "ar", "كاميرات السرعة، كل الأنواع", "hi", "स्पीड कैमरे, सभी प्रकार",
                "id", "Kamera kecepatan, semua jenis", "ms", "Kamera laju, semua jenis",
                "th", "กล้องจับความเร็ว ทุกประเภท", "vi", "Camera tốc độ, mọi loại", "ja", "速度取締機（すべて）",
                "ko", "단속 카메라, 전체", "zh", "测速摄像头，全部类型", "zh_TW", "測速照相，所有類型",
                "sv", "Fartkameror, alla typer", "fi", "Nopeuskamerat, kaikki tyypit", "et", "Kiiruskaamerad, kõik tüübid",
                "hu", "Traffipaxok, minden típus");

        s("key_zones", "Enforcement zones",
                "fr", "Zones de contrôle", "de", "Kontrollzonen", "es", "Zonas de control",
                "it", "Zone di controllo", "pt", "Zonas de fiscalização", "nl", "Controlezones",
                "pl", "Strefy kontroli", "ru", "Зоны контроля", "uk", "Зони контролю",
                "tr", "Denetim bölgeleri", "ar", "مناطق المراقبة", "hi", "निगरानी क्षेत्र",
                "id", "Zona penegakan", "ms", "Zon penguatkuasaan", "th", "เขตตรวจจับ",
                "vi", "Khu vực kiểm soát", "ja", "取締区域", "ko", "단속 구역", "zh", "执法区域", "zh_TW", "執法區域",
                "sv", "Kontrollzoner", "fi", "Valvonta-alueet", "et", "Kontrollialad", "hu", "Ellenőrzési zónák");

        s("waze_value", "Waze's value",
                "fr", "Valeur de Waze", "de", "Wert von Waze", "es", "Valor de Waze", "it", "Valore di Waze",
                "pt", "Valor do Waze", "nl", "Waarde van Waze", "pl", "Wartość Waze", "ru", "Значение Waze",
                "uk", "Значення Waze", "tr", "Waze değeri", "ar", "قيمة Waze", "hi", "Waze का मान",
                "id", "Nilai Waze", "ms", "Nilai Waze", "th", "ค่าของ Waze", "vi", "Giá trị của Waze",
                "ja", "Wazeの値", "ko", "Waze 기본값", "zh", "Waze 默认值", "zh_TW", "Waze 預設值",
                "sv", "Wazes värde", "fi", "Wazen arvo", "et", "Waze'i väärtus", "hu", "Waze értéke");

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
                "hu", "Egyéni · koppints a visszavonáshoz");

        s("from_level", "Level",
                "fr", "Niveau", "de", "Stufe", "es", "Nivel", "it", "Livello", "pt", "Nível", "nl", "Niveau",
                "pl", "Poziom", "ru", "Уровень", "uk", "Рівень", "tr", "Seviye", "ar", "المستوى", "hi", "स्तर",
                "id", "Level", "ms", "Tahap", "th", "ระดับ", "vi", "Mức", "ja", "レベル", "ko", "단계",
                "zh", "级别", "zh_TW", "等級", "sv", "Nivå", "fi", "Taso", "et", "Tase", "hu", "Szint");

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
                "hu", "Waze újraindítása az alkalmazáshoz");

        s("done", "Done",
                "fr", "Terminé", "de", "Fertig", "es", "Listo", "it", "Fine", "pt", "Concluído", "nl", "Klaar",
                "pl", "Gotowe", "ru", "Готово", "uk", "Готово", "tr", "Bitti", "ar", "تم", "hi", "हो गया",
                "id", "Selesai", "ms", "Selesai", "th", "เสร็จสิ้น", "vi", "Xong", "ja", "完了", "ko", "완료",
                "zh", "完成", "zh_TW", "完成", "sv", "Klar", "fi", "Valmis", "et", "Valmis", "hu", "Kész");

        // endregion

        // region radarmod sheet

        s("radars_title", "Cameras: Radarbot database",
                "fr", "Radars : base Radarbot", "de", "Blitzer: Radarbot-Datenbank",
                "es", "Radares: base de datos de Radarbot", "it", "Autovelox: database Radarbot",
                "pt", "Radares: banco de dados Radarbot", "nl", "Flitspalen: Radarbot-database",
                "pl", "Fotoradary: baza Radarbot", "ru", "Камеры: база Radarbot", "uk", "Камери: база Radarbot",
                "tr", "Radarlar: Radarbot veritabanı", "ar", "الكاميرات: قاعدة بيانات Radarbot",
                "hi", "कैमरे: Radarbot डेटाबेस", "id", "Kamera: database Radarbot",
                "ms", "Kamera: pangkalan data Radarbot", "th", "กล้อง: ฐานข้อมูล Radarbot",
                "vi", "Camera: cơ sở dữ liệu Radarbot", "ja", "取締機：Radarbotデータベース",
                "ko", "카메라: Radarbot 데이터베이스", "zh", "摄像头：Radarbot 数据库", "zh_TW", "照相：Radarbot 資料庫",
                "sv", "Kameror: Radarbots databas", "fi", "Kamerat: Radarbotin tietokanta",
                "et", "Kaamerad: Radarboti andmebaas", "hu", "Traffipaxok: Radarbot adatbázis");
        s("radars_caption", "Radarbot database (170+ countries), refreshed weekly and whenever a new country is entered. Position within a few metres, not guaranteed",
                "fr", "Base Radarbot (170+ pays), mise à jour chaque semaine et dès qu'un nouveau pays est franchi. Position à quelques mètres près, non garantie",
                "de", "Radarbot-Datenbank (170+ Länder), wöchentlich und bei jedem neuen Land aktualisiert. Position auf wenige Meter genau, ohne Gewähr",
                "es", "Base de datos de Radarbot (170+ países), actualizada cada semana y al entrar en un país nuevo. Posición con precisión de pocos metros, no garantizada",
                "it", "Database Radarbot (170+ paesi), aggiornato ogni settimana e quando si entra in un nuovo paese. Posizione precisa a pochi metri, non garantita",
                "pt", "Banco de dados Radarbot (170+ países), atualizado toda semana e ao entrar em um novo país. Posição com precisão de poucos metros, sem garantia",
                "nl", "Radarbot-database (170+ landen), wekelijks bijgewerkt en bij elk nieuw land. Positie op enkele meters nauwkeurig, niet gegarandeerd",
                "pl", "Baza Radarbot (170+ krajów), aktualizowana co tydzień i po wjeździe do nowego kraju. Pozycja z dokładnością do kilku metrów, bez gwarancji",
                "ru", "База Radarbot (170+ стран), обновляется еженедельно и при въезде в новую страну. Точность — несколько метров, без гарантии",
                "uk", "База Radarbot (170+ країн), оновлюється щотижня та при в'їзді до нової країни. Точність — кілька метрів, без гарантії",
                "tr", "Radarbot veritabanı (170+ ülke), her hafta ve yeni bir ülkeye girildiğinde güncellenir. Konum birkaç metre hassasiyetinde, garanti edilmez",
                "ar", "قاعدة بيانات Radarbot (أكثر من 170 دولة)، تُحدَّث أسبوعيًا وعند دخول دولة جديدة. الموقع بدقة بضعة أمتار، غير مضمون",
                "hi", "Radarbot डेटाबेस (170+ देश), हर हफ़्ते और नए देश में प्रवेश पर अपडेट। स्थिति कुछ मीटर तक सटीक, गारंटी नहीं",
                "id", "Database Radarbot (170+ negara), diperbarui setiap minggu dan saat memasuki negara baru. Posisi akurat dalam beberapa meter, tidak dijamin",
                "ms", "Pangkalan data Radarbot (170+ negara), dikemas kini setiap minggu dan apabila memasuki negara baharu. Kedudukan tepat dalam beberapa meter, tidak dijamin",
                "th", "ฐานข้อมูล Radarbot (170+ ประเทศ) อัปเดตทุกสัปดาห์และเมื่อเข้าสู่ประเทศใหม่ ตำแหน่งแม่นยำในระดับไม่กี่เมตร ไม่รับประกัน",
                "vi", "Cơ sở dữ liệu Radarbot (170+ quốc gia), cập nhật hằng tuần và khi vào quốc gia mới. Vị trí chính xác trong vài mét, không đảm bảo",
                "ja", "Radarbotデータベース（170か国以上）。毎週、および新しい国に入ったときに更新。位置の誤差は数メートル程度で、保証はありません",
                "ko", "Radarbot 데이터베이스(170개국 이상), 매주 및 새 국가 진입 시 업데이트. 위치는 수 미터 이내이며 보장되지 않음",
                "zh", "Radarbot 数据库（170+ 个国家），每周更新，进入新国家时也会更新。位置精确到几米，不作保证",
                "zh_TW", "Radarbot 資料庫（170+ 個國家），每週更新，進入新國家時也會更新。位置精確到幾公尺，不保證",
                "sv", "Radarbots databas (170+ länder), uppdateras varje vecka och när du kommer in i ett nytt land. Position inom några meter, utan garanti",
                "fi", "Radarbotin tietokanta (170+ maata), päivitetään viikoittain ja uuteen maahan saavuttaessa. Sijainti muutaman metrin tarkkuudella, ei taattu",
                "et", "Radarboti andmebaas (170+ riiki), uuendatakse iga nädal ja uude riiki sisenedes. Asukoht mõne meetri täpsusega, garantiita",
                "hu", "Radarbot adatbázis (170+ ország), hetente és új országba lépéskor frissül. A pozíció néhány méter pontos, nem garantált");
        s("units_title", "Units",
                "fr", "Unités", "de", "Einheiten", "es", "Unidades", "it", "Unità", "pt", "Unidades",
                "nl", "Eenheden", "pl", "Jednostki", "ru", "Единицы", "uk", "Одиниці", "tr", "Birimler",
                "ar", "الوحدات", "hi", "इकाइयाँ", "id", "Satuan", "ms", "Unit", "th", "หน่วย", "vi", "Đơn vị",
                "ja", "単位", "ko", "단위", "zh", "单位", "zh_TW", "單位", "sv", "Enheter", "fi", "Yksiköt",
                "et", "Ühikud", "hu", "Mértékegységek");
        s("units_caption", "Speeds and distances shown by the mod. Waze: same as Waze's settings",
                "fr", "Vitesses et distances affichées par le mod. Waze : comme dans les réglages de Waze",
                "de", "Geschwindigkeiten und Entfernungen des Mods. Waze: wie in den Waze-Einstellungen",
                "es", "Velocidades y distancias que muestra el mod. Waze: igual que en los ajustes de Waze",
                "it", "Velocità e distanze mostrate dalla mod. Waze: come nelle impostazioni di Waze",
                "pt", "Velocidades e distâncias exibidas pelo mod. Waze: igual às configurações do Waze",
                "nl", "Snelheden en afstanden van de mod. Waze: zoals in de instellingen van Waze",
                "pl", "Prędkości i odległości pokazywane przez moda. Waze: jak w ustawieniach Waze",
                "ru", "Скорость и расстояния в моде. Waze: как в настройках Waze",
                "uk", "Швидкість і відстані в моді. Waze: як у налаштуваннях Waze",
                "tr", "Modun gösterdiği hız ve mesafeler. Waze: Waze ayarlarındaki gibi",
                "ar", "السرعات والمسافات التي يعرضها التعديل. Waze: كما في إعدادات Waze",
                "hi", "मॉड द्वारा दिखाई गई गति और दूरी। Waze: Waze की सेटिंग्स जैसा",
                "id", "Kecepatan dan jarak yang ditampilkan mod. Waze: sama seperti pengaturan Waze",
                "ms", "Kelajuan dan jarak yang dipaparkan mod. Waze: sama seperti tetapan Waze",
                "th", "ความเร็วและระยะทางที่ม็อดแสดง Waze: ตามการตั้งค่าของ Waze",
                "vi", "Tốc độ và khoảng cách do mod hiển thị. Waze: giống cài đặt của Waze",
                "ja", "MODが表示する速度と距離。Waze：Wazeの設定どおり",
                "ko", "모드가 표시하는 속도와 거리. Waze: Waze 설정과 동일",
                "zh", "模组显示的速度和距离。Waze：与 Waze 设置相同",
                "zh_TW", "模組顯示的速度和距離。Waze：與 Waze 設定相同",
                "sv", "Hastigheter och avstånd som modden visar. Waze: som i Wazes inställningar",
                "fi", "Modin näyttämät nopeudet ja etäisyydet. Waze: kuten Wazen asetuksissa",
                "et", "Modi näidatud kiirused ja vahemaad. Waze: nagu Waze'i seadetes",
                "hu", "A mod által mutatott sebességek és távolságok. Waze: a Waze beállításai szerint");
        s("on", "On",
                "fr", "Activés", "de", "An", "es", "Activado", "it", "Attivo", "pt", "Ativado", "nl", "Aan",
                "pl", "Włączone", "ru", "Вкл.", "uk", "Увімк.", "tr", "Açık", "ar", "تشغيل", "hi", "चालू",
                "id", "Aktif", "ms", "Hidup", "th", "เปิด", "vi", "Bật", "ja", "オン", "ko", "켜기",
                "zh", "开", "zh_TW", "開", "sv", "På", "fi", "Päällä", "et", "Sees", "hu", "Be");
        s("off", "Off",
                "fr", "Désactivés", "de", "Aus", "es", "Desactivado", "it", "Disattivo", "pt", "Desativado",
                "nl", "Uit", "pl", "Wyłączone", "ru", "Выкл.", "uk", "Вимк.", "tr", "Kapalı", "ar", "إيقاف",
                "hi", "बंद", "id", "Nonaktif", "ms", "Mati", "th", "ปิด", "vi", "Tắt", "ja", "オフ", "ko", "끄기",
                "zh", "关", "zh_TW", "關", "sv", "Av", "fi", "Pois", "et", "Väljas", "hu", "Ki");

        // endregion

        // region camera card

        s("cam_generic", "SPEED CAMERA",
                "fr", "RADAR", "de", "BLITZER", "es", "RADAR", "it", "AUTOVELOX", "pt", "RADAR", "nl", "FLITSPAAL",
                "pl", "FOTORADAR", "ru", "КАМЕРА СКОРОСТИ", "uk", "КАМЕРА ШВИДКОСТІ", "tr", "HIZ RADARI",
                "ar", "كاميرا سرعة", "hi", "स्पीड कैमरा", "id", "KAMERA KECEPATAN", "ms", "KAMERA LAJU",
                "th", "กล้องจับความเร็ว", "vi", "CAMERA TỐC ĐỘ", "ja", "速度取締機", "ko", "과속 단속 카메라",
                "zh", "测速摄像头", "zh_TW", "測速照相", "sv", "FARTKAMERA", "fi", "NOPEUSKAMERA",
                "et", "KIIRUSKAAMERA", "hu", "TRAFFIPAX",
                "bg", "КАМЕРА ЗА СКОРОСТ", "cs", "RYCHLOSTNÍ KAMERA", "da", "FARTKAMERA",
                "el", "ΚΑΜΕΡΑ ΤΑΧΥΤΗΤΑΣ", "hr", "KAMERA ZA BRZINU", "lt", "GREIČIO KAMERA", "nb", "FARTSKAMERA",
                "ro", "CAMERĂ DE VITEZĂ", "sk", "RÝCHLOSTNÁ KAMERA", "sl", "MERILNIK HITROSTI");
        s("cam_fixed", "FIXED SPEED CAMERA",
                "fr", "RADAR FIXE", "de", "FESTER BLITZER", "es", "RADAR FIJO", "it", "AUTOVELOX FISSO",
                "pt", "RADAR FIXO", "nl", "VASTE FLITSPAAL", "pl", "FOTORADAR STACJONARNY", "ru", "СТАЦИОНАРНАЯ КАМЕРА",
                "uk", "СТАЦІОНАРНА КАМЕРА", "tr", "SABİT RADAR", "ar", "كاميرا سرعة ثابتة", "hi", "स्थिर स्पीड कैमरा",
                "id", "KAMERA KECEPATAN TETAP", "ms", "KAMERA LAJU TETAP", "th", "กล้องจับความเร็วแบบติดตั้งถาวร",
                "vi", "CAMERA TỐC ĐỘ CỐ ĐỊNH", "ja", "固定式取締機", "ko", "고정식 단속 카메라",
                "zh", "固定测速摄像头", "zh_TW", "固定測速照相", "sv", "FAST FARTKAMERA", "fi", "KIINTEÄ NOPEUSKAMERA",
                "et", "STATSIONAARNE KIIRUSKAAMERA", "hu", "FIX TRAFFIPAX",
                "bg", "СТАЦИОНАРНА КАМЕРА ЗА СКОРОСТ", "cs", "PEVNÁ RYCHLOSTNÍ KAMERA", "da", "FAST FARTKAMERA",
                "el", "ΣΤΑΘΕΡΗ ΚΑΜΕΡΑ ΤΑΧΥΤΗΤΑΣ", "hr", "FIKSNA KAMERA ZA BRZINU",
                "lt", "STACIONARI GREIČIO KAMERA", "nb", "FAST FARTSKAMERA", "ro", "CAMERĂ FIXĂ DE VITEZĂ",
                "sk", "PEVNÁ RÝCHLOSTNÁ KAMERA", "sl", "STACIONARNI MERILNIK HITROSTI");
        s("cam_red", "RED LIGHT CAMERA",
                "fr", "RADAR FEU ROUGE", "de", "ROTLICHTBLITZER", "es", "CÁMARA DE SEMÁFORO", "it", "T-RED",
                "pt", "RADAR DE SINAL VERMELHO", "nl", "ROODLICHTCAMERA", "pl", "KAMERA CZERWONEGO ŚWIATŁA",
                "ru", "КАМЕРА НА СВЕТОФОРЕ", "uk", "КАМЕРА НА СВІТЛОФОРІ", "tr", "KIRMIZI IŞIK KAMERASI",
                "ar", "كاميرا الإشارة الحمراء", "hi", "रेड लाइट कैमरा", "id", "KAMERA LAMPU MERAH",
                "ms", "KAMERA LAMPU MERAH", "th", "กล้องจับฝ่าไฟแดง", "vi", "CAMERA ĐÈN ĐỎ", "ja", "信号無視取締機",
                "ko", "신호 위반 카메라", "zh", "闯红灯摄像头", "zh_TW", "闖紅燈照相", "sv", "RÖDLJUSKAMERA",
                "fi", "PUNAISTEN VALOJEN KAMERA", "et", "PUNASE TULE KAAMERA", "hu", "PIROS LÁMPÁS KAMERA",
                "bg", "КАМЕРА НА СВЕТОФАР", "cs", "KAMERA NA ČERVENOU", "da", "RØDLYSKAMERA",
                "el", "ΚΑΜΕΡΑ ΦΑΝΑΡΙΟΥ", "hr", "KAMERA NA SEMAFORU", "lt", "RAUDONOS ŠVIESOS KAMERA",
                "nb", "RØDLYSKAMERA", "ro", "CAMERĂ LA SEMAFOR", "sk", "KAMERA NA ČERVENÚ",
                "sl", "KAMERA NA SEMAFORJU");
        s("cam_section", "AVERAGE-SPEED SECTION",
                "fr", "RADAR TRONÇON", "de", "ABSCHNITTSKONTROLLE", "es", "TRAMO DE VELOCIDAD MEDIA",
                "it", "TUTOR", "pt", "TRECHO DE VELOCIDADE MÉDIA", "nl", "TRAJECTCONTROLE",
                "pl", "ODCINKOWY POMIAR PRĘDKOŚCI", "ru", "КОНТРОЛЬ СРЕДНЕЙ СКОРОСТИ",
                "uk", "КОНТРОЛЬ СЕРЕДНЬОЇ ШВИДКОСТІ", "tr", "ORTALAMA HIZ BÖLÜMÜ", "ar", "مقطع متوسط السرعة",
                "hi", "औसत-गति सेक्शन", "id", "RUAS KECEPATAN RATA-RATA", "ms", "SEKSYEN KELAJUAN PURATA",
                "th", "ช่วงวัดความเร็วเฉลี่ย", "vi", "ĐOẠN ĐO TỐC ĐỘ TRUNG BÌNH", "ja", "平均速度区間",
                "ko", "구간 단속", "zh", "区间测速", "zh_TW", "區間測速", "sv", "MEDELHASTIGHETSKONTROLL",
                "fi", "KESKINOPEUSVALVONTA", "et", "KESKMISE KIIRUSE LÕIK", "hu", "ÁTLAGSEBESSÉG-MÉRÉS",
                "bg", "КОНТРОЛ НА СРЕДНА СКОРОСТ", "cs", "ÚSEKOVÉ MĚŘENÍ", "da", "GENNEMSNITSFARTSKONTROL",
                "el", "ΕΛΕΓΧΟΣ ΜΕΣΗΣ ΤΑΧΥΤΗΤΑΣ", "hr", "KONTROLA DIONICE", "lt", "ATKARPOS KONTROLĖ",
                "nb", "STREKNINGSKONTROLL", "ro", "CONTROL DE TRONSON", "sk", "ÚSEKOVÉ MERANIE",
                "sl", "NADZOR ODSEKA");
        s("cam_tunnel", "TUNNEL SPEED CAMERA",
                "fr", "RADAR EN TUNNEL", "de", "TUNNELBLITZER", "es", "RADAR EN TÚNEL", "it", "AUTOVELOX IN GALLERIA", "pt", "RADAR EM TÚNEL", "nl", "TUNNELFLITSER", "pl", "FOTORADAR W TUNELU", "ru", "КАМЕРА В ТОННЕЛЕ", "uk", "КАМЕРА В ТУНЕЛІ", "tr", "TÜNEL RADARI", "ar", "كاميرا سرعة في نفق", "hi", "सुरंग स्पीड कैमरा", "id", "KAMERA KECEPATAN TEROWONGAN", "ms", "KAMERA LAJU TEROWONG", "th", "กล้องจับความเร็วในอุโมงค์", "vi", "CAMERA TỐC ĐỘ TRONG HẦM", "ja", "トンネル内取締機", "ko", "터널 단속 카메라", "zh", "隧道测速摄像头", "zh_TW", "隧道測速照相", "sv", "TUNNELKAMERA", "fi", "TUNNELIKAMERA", "et", "TUNNELI KIIRUSKAAMERA", "hu", "ALAGÚTI TRAFFIPAX",
                "bg", "КАМЕРА ЗА СКОРОСТ В ТУНЕЛ", "cs", "RYCHLOSTNÍ KAMERA V TUNELU",
                "da", "FARTKAMERA I TUNNEL", "el", "ΚΑΜΕΡΑ ΤΑΧΥΤΗΤΑΣ ΣΕ ΣΗΡΑΓΓΑ",
                "hr", "KAMERA ZA BRZINU U TUNELU", "lt", "GREIČIO KAMERA TUNELYJE", "nb", "FARTSKAMERA I TUNNEL",
                "ro", "CAMERĂ DE VITEZĂ ÎN TUNEL", "sk", "RÝCHLOSTNÁ KAMERA V TUNELI",
                "sl", "MERILNIK HITROSTI V PREDORU");
        s("cam_red_speed", "RED LIGHT & SPEED CAMERA",
                "fr", "RADAR FEU ROUGE ET VITESSE", "de", "ROTLICHT- UND TEMPOBLITZER", "es", "CÁMARA DE SEMÁFORO Y VELOCIDAD", "it", "T-RED E AUTOVELOX", "pt", "RADAR DE SINAL VERMELHO E VELOCIDADE", "nl", "ROODLICHT- EN SNELHEIDSCAMERA", "pl", "KAMERA ŚWIATŁA I PRĘDKOŚCI", "ru", "КАМЕРА СВЕТОФОРА И СКОРОСТИ", "uk", "КАМЕРА СВІТЛОФОРА І ШВИДКОСТІ", "tr", "KIRMIZI IŞIK VE HIZ KAMERASI", "ar", "كاميرا الإشارة الحمراء والسرعة", "hi", "रेड लाइट और स्पीड कैमरा", "id", "KAMERA LAMPU MERAH & KECEPATAN", "ms", "KAMERA LAMPU MERAH & LAJU", "th", "กล้องจับไฟแดงและความเร็ว", "vi", "CAMERA ĐÈN ĐỎ VÀ TỐC ĐỘ", "ja", "信号無視・速度取締機", "ko", "신호·과속 단속 카메라", "zh", "闯红灯和测速摄像头", "zh_TW", "闖紅燈及測速照相", "sv", "RÖDLJUS- OCH FARTKAMERA", "fi", "PUNAISTEN VALOJEN JA NOPEUDEN KAMERA", "et", "PUNASE TULE JA KIIRUSE KAAMERA", "hu", "PIROS LÁMPÁS ÉS SEBESSÉGMÉRŐ KAMERA",
                "bg", "КАМЕРА НА СВЕТОФАР И ЗА СКОРОСТ", "cs", "KAMERA NA ČERVENOU A RYCHLOST",
                "da", "RØDLYS- OG FARTKAMERA", "el", "ΚΑΜΕΡΑ ΦΑΝΑΡΙΟΥ ΚΑΙ ΤΑΧΥΤΗΤΑΣ",
                "hr", "KAMERA ZA SEMAFOR I BRZINU", "lt", "RAUDONOS ŠVIESOS IR GREIČIO KAMERA",
                "nb", "RØDLYS- OG FARTSKAMERA", "ro", "CAMERĂ DE SEMAFOR ȘI VITEZĂ",
                "sk", "KAMERA NA ČERVENÚ A RÝCHLOSŤ", "sl", "KAMERA ZA SEMAFOR IN HITROST");
        s("cam_temp", "TEMPORARY SPEED CAMERA",
                "fr", "RADAR TEMPORAIRE", "de", "TEMPORÄRER BLITZER", "es", "RADAR TEMPORAL", "it", "AUTOVELOX TEMPORANEO", "pt", "RADAR TEMPORÁRIO", "nl", "TIJDELIJKE FLITSER", "pl", "FOTORADAR TYMCZASOWY", "ru", "ВРЕМЕННАЯ КАМЕРА", "uk", "ТИМЧАСОВА КАМЕРА", "tr", "GEÇİCİ RADAR", "ar", "كاميرا سرعة مؤقتة", "hi", "अस्थायी स्पीड कैमरा", "id", "KAMERA KECEPATAN SEMENTARA", "ms", "KAMERA LAJU SEMENTARA", "th", "กล้องจับความเร็วชั่วคราว", "vi", "CAMERA TỐC ĐỘ TẠM THỜI", "ja", "臨時取締機", "ko", "임시 단속 카메라", "zh", "临时测速摄像头", "zh_TW", "臨時測速照相", "sv", "TILLFÄLLIG FARTKAMERA", "fi", "TILAPÄINEN NOPEUSKAMERA", "et", "AJUTINE KIIRUSKAAMERA", "hu", "IDEIGLENES TRAFFIPAX",
                "bg", "ВРЕМЕННА КАМЕРА ЗА СКОРОСТ", "cs", "DOČASNÁ RYCHLOSTNÍ KAMERA",
                "da", "MIDLERTIDIG FARTKAMERA", "el", "ΠΡΟΣΩΡΙΝΗ ΚΑΜΕΡΑ ΤΑΧΥΤΗΤΑΣ",
                "hr", "PRIVREMENA KAMERA ZA BRZINU", "lt", "LAIKINA GREIČIO KAMERA",
                "nb", "MIDLERTIDIG FARTSKAMERA", "ro", "CAMERĂ TEMPORARĂ DE VITEZĂ",
                "sk", "DOČASNÁ RÝCHLOSTNÁ KAMERA", "sl", "ZAČASNI MERILNIK HITROSTI");
        s("cam_check", "SPEED CHECK",
                "fr", "CONTRÔLE DE VITESSE", "de", "GESCHWINDIGKEITSKONTROLLE", "es", "CONTROL DE VELOCIDAD", "it", "CONTROLLO DELLA VELOCITÀ", "pt", "CONTROLE DE VELOCIDADE", "nl", "SNELHEIDSCONTROLE", "pl", "KONTROLA PRĘDKOŚCI", "ru", "КОНТРОЛЬ СКОРОСТИ", "uk", "КОНТРОЛЬ ШВИДКОСТІ", "tr", "HIZ KONTROLÜ", "ar", "مراقبة السرعة", "hi", "गति जाँच", "id", "PEMERIKSAAN KECEPATAN", "ms", "PEMERIKSAAN LAJU", "th", "ตรวจจับความเร็ว", "vi", "KIỂM TRA TỐC ĐỘ", "ja", "速度取締り", "ko", "속도 단속", "zh", "速度检查", "zh_TW", "測速取締", "sv", "HASTIGHETSKONTROLL", "fi", "NOPEUSVALVONTA", "et", "KIIRUSE KONTROLL", "hu", "SEBESSÉGELLENŐRZÉS",
                "bg", "КОНТРОЛ НА СКОРОСТТА", "cs", "MĚŘENÍ RYCHLOSTI", "da", "FARTKONTROL",
                "el", "ΕΛΕΓΧΟΣ ΤΑΧΥΤΗΤΑΣ", "hr", "KONTROLA BRZINE", "lt", "GREIČIO KONTROLĖ",
                "nb", "FARTSKONTROLL", "ro", "CONTROL DE VITEZĂ", "sk", "MERANIE RÝCHLOSTI",
                "sl", "KONTROLA HITROSTI");
        s("zone_mobile", "MOBILE CAMERA ZONE",
                "fr", "ZONE DE RADARS MOBILES", "de", "ZONE MOBILER BLITZER", "es", "ZONA DE RADARES MÓVILES", "it", "ZONA AUTOVELOX MOBILI", "pt", "ZONA DE RADARES MÓVEIS", "nl", "ZONE MOBIELE FLITSERS", "pl", "STREFA FOTORADARÓW MOBILNYCH", "ru", "ЗОНА МОБИЛЬНЫХ КАМЕР", "uk", "ЗОНА МОБІЛЬНИХ КАМЕР", "tr", "MOBİL RADAR BÖLGESİ", "ar", "منطقة كاميرات متنقلة", "hi", "मोबाइल कैमरा क्षेत्र", "id", "ZONA KAMERA BERGERAK", "ms", "ZON KAMERA BERGERAK", "th", "เขตกล้องเคลื่อนที่", "vi", "KHU VỰC CAMERA DI ĐỘNG", "ja", "移動式取締りエリア", "ko", "이동식 단속 구역", "zh", "流动测速区域", "zh_TW", "流動測速區域", "sv", "ZON FÖR MOBILA KAMEROR", "fi", "LIIKKUVAN VALVONNAN ALUE", "et", "MOBIILSETE KAAMERATE ALA", "hu", "MOBIL TRAFFIPAX ZÓNA",
                "bg", "ЗОНА С МОБИЛНИ КАМЕРИ", "cs", "ZÓNA MOBILNÍHO MĚŘENÍ", "da", "ZONE MED MOBILE KAMERAER",
                "el", "ΖΩΝΗ ΚΙΝΗΤΩΝ ΚΑΜΕΡΩΝ", "hr", "ZONA MOBILNIH KAMERA", "lt", "MOBILIŲ KAMERŲ ZONA",
                "nb", "SONE MED MOBILE KAMERAER", "ro", "ZONĂ CU CAMERE MOBILE", "sk", "ZÓNA MOBILNÉHO MERANIA",
                "sl", "OBMOČJE MOBILNIH MERILNIKOV");
        s("zone_blackspot", "ACCIDENT BLACKSPOT",
                "fr", "ZONE ACCIDENTOGÈNE", "de", "UNFALLSCHWERPUNKT", "es", "PUNTO NEGRO", "it", "PUNTO NERO", "pt", "PONTO NEGRO", "nl", "ONGEVALLENZWARTE PLEK", "pl", "CZARNY PUNKT", "ru", "АВАРИЙНО-ОПАСНЫЙ УЧАСТОК", "uk", "АВАРІЙНО-НЕБЕЗПЕЧНА ДІЛЯНКА", "tr", "KAZA KARA NOKTASI", "ar", "نقطة حوادث خطرة", "hi", "दुर्घटना संभावित स्थान", "id", "TITIK RAWAN KECELAKAAN", "ms", "KAWASAN KEMALANGAN", "th", "จุดเกิดอุบัติเหตุบ่อย", "vi", "ĐIỂM ĐEN TAI NẠN", "ja", "事故多発地点", "ko", "사고 다발 지점", "zh", "事故多发点", "zh_TW", "事故多發點", "sv", "OLYCKSDRABBAD PLATS", "fi", "ONNETTOMUUSALTIS KOHTA", "et", "ÕNNETUSOHTLIK KOHT", "hu", "BALESETVESZÉLYES PONT",
                "bg", "УЧАСТЪК С КОНЦЕНТРАЦИЯ НА ПТП", "cs", "MÍSTO ČASTÝCH NEHOD",
                "da", "UHELDSBELASTET STRÆKNING", "el", "ΕΠΙΚΙΝΔΥΝΟ ΣΗΜΕΙΟ ΑΤΥΧΗΜΑΤΩΝ", "hr", "CRNA TOČKA",
                "lt", "AVARINGA VIETA", "nb", "ULYKKESUTSATT STREKNING", "ro", "PUNCT NEGRU",
                "sk", "MIESTO ČASTÝCH NEHÔD", "sl", "ČRNA TOČKA");
        s("cam_access", "ACCESS CONTROL CAMERA",
                "fr", "CAMÉRA DE CONTRÔLE D'ACCÈS", "de", "ZUFAHRTSKONTROLLE", "es", "CÁMARA DE ACCESO RESTRINGIDO", "it", "VARCO ZTL", "pt", "CÂMERA DE ACESSO RESTRITO", "nl", "TOEGANGSCAMERA", "pl", "KAMERA KONTROLI WJAZDU", "ru", "КАМЕРА КОНТРОЛЯ ВЪЕЗДА", "uk", "КАМЕРА КОНТРОЛЮ В'ЇЗДУ", "tr", "GİRİŞ KONTROL KAMERASI", "ar", "كاميرا مراقبة الدخول", "hi", "प्रवेश नियंत्रण कैमरा", "id", "KAMERA AKSES TERBATAS", "ms", "KAMERA KAWALAN MASUK", "th", "กล้องควบคุมการเข้า", "vi", "CAMERA KIỂM SOÁT RA VÀO", "ja", "進入規制カメラ", "ko", "진입 통제 카메라", "zh", "限行区域摄像头", "zh_TW", "管制區照相", "sv", "INFARTSKAMERA", "fi", "KULUNVALVONTAKAMERA", "et", "LIGIPÄÄSU KONTROLLKAAMERA", "hu", "BEHAJTÁS-ELLENŐRZŐ KAMERA",
                "bg", "КАМЕРА ЗА КОНТРОЛ НА ДОСТЪПА", "cs", "KAMERA KONTROLY VJEZDU",
                "da", "ADGANGSKONTROLKAMERA", "el", "ΚΑΜΕΡΑ ΕΛΕΓΧΟΥ ΠΡΟΣΒΑΣΗΣ",
                "hr", "KAMERA ZA KONTROLU PRISTUPA", "lt", "ĮVAŽIAVIMO KONTROLĖS KAMERA",
                "nb", "ADGANGSKONTROLLKAMERA", "ro", "CAMERĂ DE CONTROL AL ACCESULUI",
                "sk", "KAMERA KONTROLY VJAZDU", "sl", "KAMERA ZA NADZOR DOSTOPA");
        s("cam_belt", "SEAT BELT & PHONE CAMERA",
                "fr", "CAMÉRA CEINTURE ET TÉLÉPHONE", "de", "GURT- UND HANDYKAMERA", "es", "CÁMARA DE CINTURÓN Y MÓVIL", "it", "TELECAMERA CINTURE E CELLULARE", "pt", "CÂMERA DE CINTO E TELEMÓVEL", "nl", "GORDEL- EN TELEFOONCAMERA", "pl", "KAMERA PASÓW I TELEFONU", "ru", "КАМЕРА РЕМНЯ И ТЕЛЕФОНА", "uk", "КАМЕРА РЕМЕНЯ І ТЕЛЕФОНУ", "tr", "KEMER VE TELEFON KAMERASI", "ar", "كاميرا حزام الأمان والهاتف", "hi", "सीट बेल्ट और फ़ोन कैमरा", "id", "KAMERA SABUK & PONSEL", "ms", "KAMERA TALI PINGGANG & TELEFON", "th", "กล้องตรวจเข็มขัดและโทรศัพท์", "vi", "CAMERA DÂY AN TOÀN VÀ ĐIỆN THOẠI", "ja", "シートベルト・携帯取締機", "ko", "안전벨트·휴대폰 단속 카메라", "zh", "安全带和手机抓拍", "zh_TW", "安全帶及手機照相", "sv", "BÄLTES- OCH MOBILKAMERA", "fi", "TURVAVYÖ- JA PUHELINKAMERA", "et", "TURVAVÖÖ JA TELEFONI KAAMERA", "hu", "BIZTONSÁGI ÖV ÉS TELEFON KAMERA",
                "bg", "КАМЕРА ЗА КОЛАН И ТЕЛЕФОН", "cs", "KAMERA NA PÁSY A TELEFON", "da", "SELE- OG MOBILKAMERA",
                "el", "ΚΑΜΕΡΑ ΖΩΝΗΣ ΚΑΙ ΚΙΝΗΤΟΥ", "hr", "KAMERA ZA POJAS I MOBITEL",
                "lt", "DIRŽŲ IR TELEFONO KAMERA", "nb", "BELTE- OG MOBILKAMERA",
                "ro", "CAMERĂ PENTRU CENTURĂ ȘI TELEFON", "sk", "KAMERA NA PÁSY A TELEFÓN",
                "sl", "KAMERA ZA PAS IN TELEFON");
        s("cam_possible", "POSSIBLE CHECK",
                "fr", "CONTRÔLE POSSIBLE", "de", "MÖGLICHE KONTROLLE", "es", "POSIBLE CONTROL", "it", "POSSIBILE CONTROLLO", "pt", "POSSÍVEL CONTROLO", "nl", "MOGELIJKE CONTROLE", "pl", "MOŻLIWA KONTROLA", "ru", "ВОЗМОЖНЫЙ КОНТРОЛЬ", "uk", "МОЖЛИВИЙ КОНТРОЛЬ", "tr", "OLASI KONTROL", "ar", "مراقبة محتملة", "hi", "संभावित जाँच", "id", "KEMUNGKINAN PEMERIKSAAN", "ms", "KEMUNGKINAN PEMERIKSAAN", "th", "อาจมีการตรวจ", "vi", "CÓ THỂ CÓ KIỂM TRA", "ja", "取締りの可能性", "ko", "단속 가능 지점", "zh", "可能有检查", "zh_TW", "可能有取締", "sv", "MÖJLIG KONTROLL", "fi", "MAHDOLLINEN VALVONTA", "et", "VÕIMALIK KONTROLL", "hu", "LEHETSÉGES ELLENŐRZÉS",
                "bg", "ВЪЗМОЖНА ПРОВЕРКА", "cs", "MOŽNÁ KONTROLA", "da", "MULIG KONTROL", "el", "ΠΙΘΑΝΟΣ ΕΛΕΓΧΟΣ",
                "hr", "MOGUĆA KONTROLA", "lt", "GALIMA KONTROLĖ", "nb", "MULIG KONTROLL", "ro", "POSIBIL CONTROL",
                "sk", "MOŽNÁ KONTROLA", "sl", "MOŽEN NADZOR");
        s("src_rb", "Source: Radarbot database",
                "fr", "Source : base Radarbot", "de", "Quelle: Radarbot-Datenbank",
                "es", "Fuente: base de datos de Radarbot", "it", "Fonte: database Radarbot",
                "pt", "Fonte: banco de dados Radarbot", "nl", "Bron: Radarbot-database",
                "pl", "Źródło: baza Radarbot", "ru", "Источник: база Radarbot", "uk", "Джерело: база Radarbot",
                "tr", "Kaynak: Radarbot veritabanı", "ar", "المصدر: قاعدة بيانات Radarbot",
                "hi", "स्रोत: Radarbot डेटाबेस", "id", "Sumber: database Radarbot",
                "ms", "Sumber: pangkalan data Radarbot", "th", "แหล่งที่มา: ฐานข้อมูล Radarbot",
                "vi", "Nguồn: cơ sở dữ liệu Radarbot", "ja", "出典：Radarbotデータベース",
                "ko", "출처: Radarbot 데이터베이스", "zh", "来源：Radarbot 数据库", "zh_TW", "來源：Radarbot 資料庫",
                "sv", "Källa: Radarbots databas", "fi", "Lähde: Radarbotin tietokanta",
                "et", "Allikas: Radarboti andmebaas", "hu", "Forrás: Radarbot adatbázis",
                "bg", "Източник: база данни на Radarbot", "cs", "Zdroj: databáze Radarbot",
                "da", "Kilde: Radarbot-databasen", "el", "Πηγή: βάση δεδομένων Radarbot",
                "hr", "Izvor: baza Radarbota", "lt", "Šaltinis: Radarbot duomenų bazė",
                "nb", "Kilde: Radarbot-databasen", "ro", "Sursă: baza de date Radarbot",
                "sk", "Zdroj: databáza Radarbot", "sl", "Vir: baza Radarbot");
        s("map_source", "Radarbot · not shown by Waze",
                "fr", "Radarbot · absent de Waze", "de", "Radarbot · nicht in Waze", "es", "Radarbot · no aparece en Waze",
                "it", "Radarbot · assente in Waze", "pt", "Radarbot · ausente no Waze", "nl", "Radarbot · niet in Waze",
                "pl", "Radarbot · brak w Waze", "ru", "Radarbot · нет в Waze", "uk", "Radarbot · немає у Waze",
                "tr", "Radarbot · Waze'de yok", "ar", "Radarbot · غير موجودة في Waze", "hi", "Radarbot · Waze में नहीं",
                "id", "Radarbot · tidak ada di Waze", "ms", "Radarbot · tiada dalam Waze", "th", "Radarbot · ไม่มีใน Waze",
                "vi", "Radarbot · không có trong Waze", "ja", "Radarbot・Wazeに未表示", "ko", "Radarbot · Waze에 없음",
                "zh", "Radarbot · Waze 中没有", "zh_TW", "Radarbot · Waze 中沒有", "sv", "Radarbot · saknas i Waze",
                "fi", "Radarbot · ei Wazessa", "et", "Radarbot · Waze'is puudub", "hu", "Radarbot · nincs a Waze-ben",
                "bg", "Radarbot · не се показва от Waze", "cs", "Radarbot · Waze neukazuje",
                "da", "Radarbot · vises ikke af Waze", "el", "Radarbot · δεν εμφανίζεται από το Waze",
                "hr", "Radarbot · Waze ne prikazuje", "lt", "Radarbot · Waze nerodo",
                "nb", "Radarbot · vises ikke av Waze", "ro", "Radarbot · nu apare în Waze",
                "sk", "Radarbot · Waze neukazuje", "sl", "Radarbot · Waze ne prikaže");
        s("reliability", "Reliability: %s",
                "fr", "Fiabilité : %s", "de", "Zuverlässigkeit: %s", "es", "Fiabilidad: %s",
                "it", "Affidabilità: %s", "pt", "Confiabilidade: %s", "nl", "Betrouwbaarheid: %s",
                "pl", "Wiarygodność: %s", "ru", "Надёжность: %s", "uk", "Надійність: %s",
                "tr", "Güvenilirlik: %s", "ar", "الموثوقية: %s", "hi", "विश्वसनीयता: %s",
                "id", "Keandalan: %s", "ms", "Kebolehpercayaan: %s", "th", "ความน่าเชื่อถือ: %s",
                "vi", "Độ tin cậy: %s", "ja", "信頼度：%s", "ko", "신뢰도: %s", "zh", "可靠性：%s",
                "zh_TW", "可靠度：%s", "sv", "Tillförlitlighet: %s", "fi", "Luotettavuus: %s",
                "et", "Usaldusväärsus: %s", "hu", "Megbízhatóság: %s",
                "bg", "Надеждност: %s", "cs", "Spolehlivost: %s", "da", "Pålidelighed: %s",
                "el", "Αξιοπιστία: %s", "hr", "Pouzdanost: %s", "lt", "Patikimumas: %s", "nb", "Pålitelighet: %s",
                "ro", "Fiabilitate: %s", "sk", "Spoľahlivosť: %s", "sl", "Zanesljivost: %s");
        s("rel_high", "VERY HIGH",
                "fr", "TRÈS ÉLEVÉE", "de", "SEHR HOCH", "es", "MUY ALTA", "it", "MOLTO ALTA", "pt", "MUITO ALTA",
                "nl", "ZEER HOOG", "pl", "BARDZO WYSOKA", "ru", "ОЧЕНЬ ВЫСОКАЯ", "uk", "ДУЖЕ ВИСОКА",
                "tr", "ÇOK YÜKSEK", "ar", "عالية جدًا", "hi", "बहुत अधिक", "id", "SANGAT TINGGI",
                "ms", "SANGAT TINGGI", "th", "สูงมาก", "vi", "RẤT CAO", "ja", "非常に高い", "ko", "매우 높음",
                "zh", "非常高", "zh_TW", "非常高", "sv", "MYCKET HÖG", "fi", "ERITTÄIN HYVÄ",
                "et", "VÄGA KÕRGE", "hu", "NAGYON MAGAS",
                "bg", "МНОГО ВИСОКА", "cs", "VELMI VYSOKÁ", "da", "MEGET HØJ", "el", "ΠΟΛΥ ΥΨΗΛΗ",
                "hr", "VRLO VISOKA", "lt", "LABAI DIDELIS", "nb", "SVÆRT HØY", "ro", "FOARTE MARE",
                "sk", "VEĽMI VYSOKÁ", "sl", "ZELO VISOKA");
        s("rel_medium", "MEDIUM",
                "fr", "MOYENNE", "de", "MITTEL", "es", "MEDIA", "it", "MEDIA", "pt", "MÉDIA", "nl", "GEMIDDELD",
                "pl", "ŚREDNIA", "ru", "СРЕДНЯЯ", "uk", "СЕРЕДНЯ", "tr", "ORTA", "ar", "متوسطة", "hi", "मध्यम",
                "id", "SEDANG", "ms", "SEDERHANA", "th", "ปานกลาง", "vi", "TRUNG BÌNH", "ja", "中", "ko", "보통",
                "zh", "中等", "zh_TW", "中等", "sv", "MEDEL", "fi", "KOHTALAINEN", "et", "KESKMINE", "hu", "KÖZEPES",
                "bg", "СРЕДНА", "cs", "STŘEDNÍ", "da", "MIDDEL", "el", "ΜΕΤΡΙΑ", "hr", "SREDNJA",
                "lt", "VIDUTINIS", "nb", "MIDDELS", "ro", "MEDIE", "sk", "STREDNÁ", "sl", "SREDNJA");

        // endregion

        // region banner "next alert" line

        s("next", "Next: %s",
                "fr", "Ensuite : %s", "de", "Danach: %s", "es", "Después: %s", "it", "Poi: %s",
                "pt", "Depois: %s", "nl", "Daarna: %s", "pl", "Następnie: %s", "ru", "Далее: %s",
                "uk", "Далі: %s", "tr", "Sonra: %s", "ar", "التالي: %s", "hi", "इसके बाद: %s",
                "id", "Berikutnya: %s", "ms", "Seterusnya: %s", "th", "ถัดไป: %s", "vi", "Tiếp theo: %s",
                "ja", "次：%s", "ko", "다음: %s", "zh", "接下来：%s", "zh_TW", "接下來：%s",
                "sv", "Sedan: %s", "fi", "Seuraavaksi: %s", "et", "Järgmisena: %s", "hu", "Utána: %s");

        s("also", "Also: %s",
                "fr", "Aussi : %s", "de", "Auch: %s", "es", "También: %s", "it", "Anche: %s",
                "pt", "Também: %s", "nl", "Ook: %s", "pl", "Także: %s", "ru", "Также: %s",
                "uk", "Також: %s", "tr", "Ayrıca: %s", "ar", "أيضًا: %s", "hi", "साथ ही: %s",
                "id", "Juga: %s", "ms", "Juga: %s", "th", "และ: %s", "vi", "Cũng có: %s",
                "ja", "ほかに：%s", "ko", "또한: %s", "zh", "另有：%s", "zh_TW", "另有：%s",
                "sv", "Även: %s", "fi", "Myös: %s", "et", "Ka: %s", "hu", "Továbbá: %s");

        s("k_zone", "enforcement zone",
                "fr", "zone de contrôle", "de", "Kontrollzone", "es", "zona de control", "it", "zona di controllo",
                "pt", "zona de fiscalização", "nl", "controlezone", "pl", "strefa kontroli", "ru", "зона контроля",
                "uk", "зона контролю", "tr", "denetim bölgesi", "ar", "منطقة مراقبة", "hi", "निगरानी क्षेत्र",
                "id", "zona penegakan", "ms", "zon penguatkuasaan", "th", "เขตตรวจจับ", "vi", "khu vực kiểm soát",
                "ja", "取締区域", "ko", "단속 구역", "zh", "执法区域", "zh_TW", "執法區域",
                "sv", "kontrollzon", "fi", "valvonta-alue", "et", "kontrolliala", "hu", "ellenőrzési zóna");

        s("k_police", "police",
                "fr", "police", "de", "Polizei", "es", "policía", "it", "polizia", "pt", "polícia", "nl", "politie",
                "pl", "policja", "ru", "полиция", "uk", "поліція", "tr", "polis", "ar", "شرطة", "hi", "पुलिस",
                "id", "polisi", "ms", "polis", "th", "ตำรวจ", "vi", "cảnh sát", "ja", "警察", "ko", "경찰",
                "zh", "警察", "zh_TW", "警察", "sv", "polis", "fi", "poliisi", "et", "politsei", "hu", "rendőrség");

        s("k_crash", "crash",
                "fr", "accident", "de", "Unfall", "es", "accidente", "it", "incidente", "pt", "acidente",
                "nl", "ongeval", "pl", "wypadek", "ru", "ДТП", "uk", "ДТП", "tr", "kaza", "ar", "حادث",
                "hi", "दुर्घटना", "id", "kecelakaan", "ms", "kemalangan", "th", "อุบัติเหตุ", "vi", "tai nạn",
                "ja", "事故", "ko", "사고", "zh", "事故", "zh_TW", "事故", "sv", "olycka", "fi", "onnettomuus",
                "et", "õnnetus", "hu", "baleset");

        s("k_camera", "speed cam",
                "fr", "radar", "de", "Blitzer", "es", "radar", "it", "autovelox", "pt", "radar", "nl", "flitspaal",
                "pl", "fotoradar", "ru", "камера", "uk", "камера", "tr", "radar", "ar", "كاميرا سرعة",
                "hi", "स्पीड कैमरा", "id", "kamera kecepatan", "ms", "kamera laju", "th", "กล้องจับความเร็ว",
                "vi", "camera tốc độ", "ja", "速度取締機", "ko", "단속 카메라", "zh", "测速摄像头", "zh_TW", "測速照相",
                "sv", "fartkamera", "fi", "nopeuskamera", "et", "kiiruskaamera", "hu", "traffipax");

        s("k_jam", "traffic jam",
                "fr", "embouteillage", "de", "Stau", "es", "atasco", "it", "coda", "pt", "congestionamento",
                "nl", "file", "pl", "korek", "ru", "пробка", "uk", "затор", "tr", "trafik sıkışıklığı",
                "ar", "ازدحام", "hi", "ट्रैफ़िक जाम", "id", "kemacetan", "ms", "kesesakan", "th", "รถติด",
                "vi", "tắc đường", "ja", "渋滞", "ko", "교통 체증", "zh", "拥堵", "zh_TW", "壅塞",
                "sv", "kö", "fi", "ruuhka", "et", "ummik", "hu", "dugó");

        s("k_blocked", "blocked lane",
                "fr", "voie bloquée", "de", "gesperrte Spur", "es", "carril bloqueado", "it", "corsia bloccata",
                "pt", "faixa bloqueada", "nl", "geblokkeerde rijstrook", "pl", "zablokowany pas",
                "ru", "перекрытая полоса", "uk", "перекрита смуга", "tr", "kapalı şerit", "ar", "مسار مغلق",
                "hi", "बंद लेन", "id", "lajur tertutup", "ms", "lorong tersekat", "th", "ช่องทางถูกปิด",
                "vi", "làn bị chặn", "ja", "車線規制", "ko", "차로 차단", "zh", "车道封闭", "zh_TW", "車道封閉",
                "sv", "blockerat körfält", "fi", "suljettu kaista", "et", "suletud sõidurada", "hu", "lezárt sáv");

        s("k_closure", "closure",
                "fr", "route fermée", "de", "Sperrung", "es", "corte de vía", "it", "strada chiusa",
                "pt", "via interditada", "nl", "afsluiting", "pl", "zamknięta droga", "ru", "перекрытие",
                "uk", "перекриття", "tr", "yol kapalı", "ar", "طريق مغلق", "hi", "सड़क बंद",
                "id", "jalan ditutup", "ms", "jalan ditutup", "th", "ถนนปิด", "vi", "đường bị đóng",
                "ja", "通行止め", "ko", "도로 폐쇄", "zh", "道路封闭", "zh_TW", "道路封閉",
                "sv", "avstängd väg", "fi", "tiesulku", "et", "teesulg", "hu", "útlezárás");

        s("k_danger", "danger zone",
                "fr", "zone dangereuse", "de", "Gefahrenzone", "es", "zona peligrosa", "it", "zona pericolosa",
                "pt", "zona de perigo", "nl", "gevarenzone", "pl", "strefa niebezpieczna", "ru", "опасная зона",
                "uk", "небезпечна зона", "tr", "tehlikeli bölge", "ar", "منطقة خطرة", "hi", "खतरनाक क्षेत्र",
                "id", "zona berbahaya", "ms", "zon bahaya", "th", "เขตอันตราย", "vi", "khu vực nguy hiểm",
                "ja", "危険地帯", "ko", "위험 지역", "zh", "危险区域", "zh_TW", "危險區域",
                "sv", "farozon", "fi", "vaara-alue", "et", "ohtlik ala", "hu", "veszélyes zóna");

        s("k_hazard", "hazard",
                "fr", "danger", "de", "Gefahr", "es", "peligro", "it", "pericolo", "pt", "perigo", "nl", "gevaar",
                "pl", "zagrożenie", "ru", "опасность", "uk", "небезпека", "tr", "tehlike", "ar", "خطر",
                "hi", "खतरा", "id", "bahaya", "ms", "bahaya", "th", "อันตราย", "vi", "nguy hiểm",
                "ja", "危険", "ko", "위험", "zh", "危险", "zh_TW", "危險", "sv", "fara", "fi", "vaara",
                "et", "oht", "hu", "veszély");

        // endregion

        // region units (imperial ones stay English outside the countries that use them)

        s("u_m", "m", "ru", "м", "uk", "м", "ar", "م", "hi", "मी", "th", "ม.", "zh", "米", "zh_TW", "公尺",
                "bg", "м", "cs", "m", "da", "m", "el", "μ.", "hr", "m", "lt", "m", "nb", "m", "ro", "m",
                "sk", "m", "sl", "m");
        s("u_km", "km", "ru", "км", "uk", "км", "ar", "كم", "hi", "किमी", "th", "กม.", "zh", "公里", "zh_TW", "公里",
                "bg", "км", "cs", "km", "da", "km", "el", "χλμ.", "hr", "km", "lt", "km", "nb", "km", "ro", "km",
                "sk", "km", "sl", "km");
        s("u_kmh", "km/h", "ru", "км/ч", "uk", "км/год", "ar", "كم/س", "hi", "किमी/घं", "th", "กม./ชม.",
                "zh", "公里/小时", "zh_TW", "公里/小時",
                "bg", "км/ч", "cs", "km/h", "da", "km/t", "el", "χλμ./ώρα", "hr", "km/h", "lt", "km/h",
                "nb", "km/t", "ro", "km/h", "sk", "km/h", "sl", "km/h");
        s("u_ft", "ft",
                "bg", "фт", "cs", "ft", "da", "ft", "el", "πόδια", "hr", "ft", "lt", "pėd.", "nb", "fot",
                "ro", "ft", "sk", "ft", "sl", "ft");
        s("u_mi", "mi",
                "bg", "мили", "cs", "mi", "da", "mi", "el", "μίλια", "hr", "mi", "lt", "myl.", "nb", "mi",
                "ro", "mi", "sk", "mi", "sl", "mi");
        s("u_mph", "mph",
                "bg", "мили/ч", "cs", "mph", "da", "mph", "el", "μίλια/ώρα", "hr", "mph", "lt", "myl./val.",
                "nb", "mph", "ro", "mph", "sk", "mph", "sl", "mph");
        s("u_min", "min", "ru", "мин", "uk", "хв", "ar", "د", "hi", "मि", "th", "นาที", "tr", "dk",
                "ja", "分", "ko", "분", "zh", "分钟", "zh_TW", "分鐘");
        s("u_s", "s", "ru", "с", "uk", "с", "ar", "ث", "hi", "से", "th", "วิ", "tr", "sn",
                "ja", "秒", "ko", "초", "zh", "秒", "zh_TW", "秒");

        // endregion
    }
}
