package dev.vortexnode.sbrowserx.extension;

import java.util.HashMap;
import java.util.Map;

/**
 * Localized strings for the v1.4.1 Native Start Page upgrades & Experimental badge across all 20 languages.
 */
final class SBrowserXStartPageLocales {
    private SBrowserXStartPageLocales() {}

    private static final String[] KEYS = {
        "sp_hide_labels",
        "sp_hide_labels_sum",
        "sp_glass_opacity",
        "sp_tile_size",
        "sp_top_offset",
        "sp_wx_style",
        "sp_wx_style_std",
        "sp_wx_style_compact",
        "sp_wx_style_hero",
        "sp_wx_updated",
        "sp_hide_fabs",
        "sp_hide_fabs_sum",
        "sp_fab_pos",
        "sp_fab_tr",
        "sp_fab_br",
        "sp_fab_tl",
        "sp_fab_bl",
        "sp_startup_mode",
        "sp_startup_last",
        "sp_startup_clean",
        "sp_move_left",
        "sp_move_right",
        "sp_wx_clear",
        "sp_wx_partly",
        "sp_wx_cloudy",
        "sp_wx_fog",
        "sp_wx_rain",
        "sp_wx_snow",
        "sp_wx_showers",
        "sp_wx_storm",
        "badge_experimental",
        "sp_wx_forecast",
        "sp_wx_fc_both",
        "sp_wx_fc_hourly",
        "sp_wx_fc_daily",
        "sp_wx_fc_off",
    };

    static void applyAll(Map<String, Map<String, String>> catalog) {
        put(catalog, "en", "Hide shortcut labels", "Show clean icons only without text labels", "Card & button glass opacity", "Shortcut tile size", "Vertical top offset", "Weather widget style", "Standard (default)", "Compact (single line)", "Large (Hero)", "Weather updated", "Hide action buttons (+ and ⚙)", "Minimalist screen (settings remain available via Homepage settings)", "Action buttons position (+ and ⚙)", "Top right", "Bottom right", "Top left", "Bottom left", "On browser startup", "Resume last open tab", "Always open clean Start Page", "← Move left", "Move right →", "Clear", "Partly cloudy", "Cloudy", "Fog", "Rain", "Snow", "Showers", "Thunderstorm", "  • Experimental", "Large widget forecast", "Hourly and daily", "Hourly", "Daily", "Current only");
        put(catalog, "ru", "Скрыть подписи под ярлыками", "Показывать только чистые иконки без текста", "Прозрачность стекла карточек", "Размер плиток ярлыков", "Вертикальный отступ сетки", "Стиль виджета погоды", "Обычный (по умолчанию)", "Компактный (одна строка)", "Крупный (Hero)", "Погода обновлена", "Скрыть кнопки (+ и ⚙)", "Минималистичный экран (настройки доступны через Домашнюю страницу)", "Расположение кнопок (+ и ⚙)", "Правый верхний угол", "Правый нижний угол", "Левый верхний угол", "Левый нижний угол", "При запуске браузера", "С последней открытой вкладки", "Всегда открывать пустую стартовую страницу", "← Влево", "Вправо →", "Ясно", "Переменная облачность", "Облачно", "Туман", "Дождь", "Снег", "Ливень", "Гроза", "  • Экспериментально", "Прогноз (крупный виджет)", "По часам и по дням", "По часам", "По дням", "Только текущая");
        put(catalog, "uk", "Приховати підписи під ярликами", "Показувати лише чисті іконки без тексту", "Прозорість скла карток", "Розмір плиток ярликів", "Вертикальний відступ сітки", "Стиль віджета погоди", "Звичайний (за замовчуванням)", "Компактний (один рядок)", "Великий (Hero)", "Погоду оновлено", "Приховати кнопки (+ і ⚙)", "Мінімалістичний екран (налаштування доступні через Домашню сторінку)", "Розташування кнопок (+ і ⚙)", "Правий верхній кут", "Правий нижній кут", "Лівий верхній кут", "Лівий нижній кут", "Під час запуску браузера", "З останньої відкритої вкладки", "Завжди відкривати чисту стартову сторінку", "← Ліворуч", "Праворуч →", "Ясно", "Мінлива хмарність", "Хмарно", "Туман", "Дощ", "Сніг", "Злива", "Гроза", "  • Експериментально", "Прогноз (великий віджет)", "Погодинно та по днях", "Погодинно", "По днях", "Лише поточна");
        put(catalog, "es", "Ocultar nombres de accesos", "Mostrar solo iconos limpios sin texto", "Opacidad del cristal", "Tamaño de los iconos", "Margen superior vertical", "Estilo del widget del clima", "Estándar (predeterminado)", "Compacto (una línea)", "Grande (Hero)", "Clima actualizado", "Ocultar botones (+ y ⚙)", "Pantalla minimalista (ajustes disponibles en Página de inicio)", "Posición de los botones (+ y ⚙)", "Arriba a la derecha", "Abajo a la derecha", "Arriba a la izquierda", "Abajo a la izquierda", "Al iniciar el navegador", "Reanudar última pestaña", "Abrir siempre Página de inicio limpia", "← Izquierda", "Derecha →", "Despejado", "Parcialmente nublado", "Nublado", "Niebla", "Lluvia", "Nieve", "Chubascos", "Tormenta", "  • Experimental", "Pronóstico (widget grande)", "Por horas y días", "Por horas", "Por días", "Solo actual");
        put(catalog, "pt", "Ocultar legendas dos atalhos", "Mostrar apenas ícones limpos sem texto", "Opacidade do vidro dos cartões", "Tamanho dos ícones", "Espaçamento superior vertical", "Estilo do widget de clima", "Padrão", "Compacto (uma linha)", "Grande (Hero)", "Clima atualizado", "Ocultar botões (+ e ⚙)", "Tela minimalista (configurações disponíveis na Página inicial)", "Posição dos botões (+ e ⚙)", "Superior direito", "Inferior direito", "Superior esquerdo", "Inferior esquerdo", "Ao abrir o navegador", "Retomar última aba aberta", "Sempre abrir Página inicial limpa", "← Esquerda", "Direita →", "Céu limpo", "Parcialmente nublado", "Nublado", "Neblina", "Chuva", "Neve", "Pancadas", "Tempestade", "  • Experimental", "Previsão (widget grande)", "Por hora e por dia", "Por hora", "Por dia", "Apenas atual");
        put(catalog, "de", "Verknüpfungsnamen ausblenden", "Nur saubere Symbole ohne Text anzeigen", "Glas-Deckkraft der Karten", "Kachelgröße", "Vertikaler oberer Abstand", "Wetter-Widget-Stil", "Standard", "Kompakt (einzeilig)", "Groß (Hero)", "Wetter aktualisiert", "Schaltflächen (+ und ⚙) ausblenden", "Minimalistische Ansicht (Einstellungen über Startseite erreichbar)", "Position der Schaltflächen (+ und ⚙)", "Oben rechts", "Unten rechts", "Oben links", "Unten links", "Beim Browserstart", "Letzten offenen Tab fortsetzen", "Immer leere Startseite öffnen", "← Nach links", "Nach rechts →", "Klar", "Teilweise bewölkt", "Bewölkt", "Nebel", "Regen", "Schnee", "Schauer", "Gewitter", "  • Experimentell", "Vorhersage (großes Widget)", "Stündlich und täglich", "Stündlich", "Täglich", "Nur aktuell");
        put(catalog, "fr", "Masquer les titres des raccourcis", "Afficher uniquement des icônes sans texte", "Opacité du verre des cartes", "Taille des tuiles", "Marge verticale supérieure", "Style du widget météo", "Standard (par défaut)", "Compact (une ligne)", "Grand (Hero)", "Météo mise à jour", "Masquer les boutons (+ et ⚙)", "Écran minimaliste (réglages accessibles via Page d'accueil)", "Position des boutons (+ et ⚙)", "En haut à droite", "En bas à droite", "En haut à gauche", "En bas à gauche", "Au démarrage du navigateur", "Reprendre le dernier onglet", "Toujours ouvrir une page d'accueil vierge", "← Gauche", "Droite →", "Dégagé", "Partiellement nuageux", "Nuageux", "Brouillard", "Pluie", "Neige", "Averses", "Orage", "  • Expérimental", "Prévisions (grand widget)", "Par heure et par jour", "Par heure", "Par jour", "Actuelle uniquement");
        put(catalog, "it", "Nascondi etichette scorciatoie", "Mostra solo icone pulite senza testo", "Opacità vetro delle schede", "Dimensione tessere", "Spaziatura verticale superiore", "Stile widget meteo", "Standard (predefinito)", "Compatto (una riga)", "Grande (Hero)", "Meteo aggiornato", "Nascondi pulsanti (+ e ⚙)", "Schermata minimalista (impostazioni accessibili da Pagina iniziale)", "Posizione pulsanti (+ e ⚙)", "In alto a destra", "In basso a destra", "In alto a sinistra", "In basso a sinistra", "All'avvio del browser", "Riprendi ultima scheda aperta", "Apri sempre la Pagina iniziale pulita", "← Sinistra", "Destra →", "Sereno", "Parzialmente nuvoloso", "Nuvoloso", "Nebbia", "Pioggia", "Neve", "Rovesci", "Temporale", "  • Sperimentale", "Previsioni (widget grande)", "Orarie e giornaliere", "Orarie", "Giornaliere", "Solo attuale");
        put(catalog, "pl", "Ukryj podpisy skrótów", "Pokazuj tylko czyste ikony bez tekstu", "Przezroczystość szkła kart", "Rozmiar kafelków", "Górny odstęp pionowy", "Styl widżetu pogody", "Standardowy (domyślny)", "Kompaktowy (jedna linia)", "Duży (Hero)", "Pogoda zaktualizowana", "Ukryj przyciski (+ i ⚙)", "Minimalistyczny ekran (ustawienia dostępne w Stronie głównej)", "Położenie przycisków (+ i ⚙)", "Prawy górny róg", "Prawy dolny róg", "Lewy górny róg", "Lewy dolny róg", "Przy uruchomieniu przeglądarki", "Wznów ostatnią otwartą kartę", "Zawsze otwieraj czystą stronę startową", "← W lewo", "W prawo →", "Bezchmurnie", "Częściowe zachmurzenie", "Pochmurno", "Mgła", "Deszcz", "Śnieg", "Przelotny deszcz", "Burza", "  • Eksperymentalne", "Prognoza (duży widżet)", "Godzinowa i dzienna", "Godzinowa", "Dzienna", "Tylko bieżąca");
        put(catalog, "tr", "Kısayol etiketlerini gizle", "Metin olmadan yalnızca temiz simgeleri göster", "Kart cam opaklığı", "Kısayol kutu boyutu", "Üst dikey boşluk", "Hava durumu widget stili", "Standart (varsayılan)", "Kompakt (tek satır)", "Büyük (Hero)", "Hava durumu güncellendi", "Düğmeleri gizle (+ ve ⚙)", "Minimalist ekran (ayarlar Ana Sayfa ayarlarında kalır)", "Düğme konumu (+ ve ⚙)", "Sağ üst", "Sağ alt", "Sol üst", "Sol alt", "Tarayıcı açılışında", "Son açık sekmeyi sürdür", "Her zaman temiz Başlangıç Sayfasını aç", "← Sola", "Sağa →", "Açık", "Parçalı bulutlu", "Bulutlu", "Sisli", "Yağmurlu", "Karlı", "Sağanak", "Fırtına", "  • Deneysel", "Tahmin (büyük widget)", "Saatlik ve günlük", "Saatlik", "Günlük", "Yalnızca güncel");
        put(catalog, "ar", "إخفاء أسماء الاختصارات", "إظهار الأيقونات فقط بدون نصوص", "شفافية زجاج البطاقات", "حجم أيقونات الاختصارات", "الهامش العلوي العمودي", "نمط أداة الطقس", "قياسي (افتراضي)", "مضغوط (سطر واحد)", "كبير (Hero)", "تم تحديث الطقس", "إخفاء الأزرار (+ و ⚙)", "شاشة بسيطة (الإعدادات متاحة عبر إعدادات الصفحة الرئيسية)", "موضع الأزرار (+ و ⚙)", "أعلى اليمين", "أسفل اليمين", "أعلى اليسار", "أسفل اليسار", "عند تشغيل المتصفح", "متابعة آخر تبويب مفتوح", "فتح صفحة البداية النظيفة دائماً", "← يسار", "يمين →", "صافٍ", "غائم جزئياً", "غائم", "ضباب", "مطر", "ثلج", "زخات مطر", "عاصفة رعدية", "  • تجريبي", "التوقعات (الأداة الكبيرة)", "بالساعة واليوم", "بالساعة", "باليوم", "الحالي فقط");
        put(catalog, "fa", "پنهان کردن برچسب میانبرها", "نمایش فقط آیکون‌های تمیز بدون متن", "شفافیت شیشه کارت‌ها", "اندازه کاشی میانبرها", "فاصله عمودی از بالا", "سبک ویجت آب‌وهوا", "استاندارد (پیش‌فرض)", "فشرده (تک‌خطی)", "بزرگ (Hero)", "آب‌وهوا به‌روزرسانی شد", "پنهان کردن دکمه‌ها (+ و ⚙)", "صفحه مینیمال (تنظیمات از صفحه اصلی در دسترس است)", "موقعیت دکمه‌ها (+ و ⚙)", "بالا راست", "پایین راست", "بالا چپ", "پایین چپ", "هنگام اجرای مرورگر", "ادامه آخرین برگه باز", "همیشه صفحه شروع تمیز باز شود", "← چپ", "راست →", "صاف", "نیمه‌ابری", "ابری", "مه", "باران", "برف", "رگبار", "توفان", "  • آزمایشی", "پیش‌بینی (ویجت بزرگ)", "ساعتی و روزانه", "ساعتی", "روزانه", "فقط فعلی");
        put(catalog, "hi", "शॉर्टकट लेबल छिपाएँ", "बिना टेक्स्ट के केवल साफ आइकन दिखाएँ", "कार्ड ग्लास अपारदर्शिता", "शॉर्टकट टाइल आकार", "ऊपरी वर्टिकल अंतर", "मौसम विजेट शैली", "मानक (डिफ़ॉल्ट)", "कॉम्पैक्ट (एक पंक्ति)", "बड़ा (Hero)", "मौसम अपडेट हुआ", "बटन छिपाएँ (+ और ⚙)", "मिनिमलिस्ट स्क्रीन (सेटिंग्स होमपेज सेटिंग्स में उपलब्ध हैं)", "बटन की स्थिति (+ और ⚙)", "ऊपर दाएँ", "नीचे दाएँ", "ऊपर बाएँ", "नीचे बाएँ", "ब्राउज़र शुरू होने पर", "अंतिम खुला टैब जारी रखें", "हमेशा साफ स्टार्ट पेज खोलें", "← बाएँ", "दाएँ →", "साफ", "आंशिक बादल", "बादल", "कोहरा", "बारिश", "बर्फबारी", "बौछारें", "आंधी-तूफान", "  • प्रयोगात्मक", "पूर्वानुमान (बड़ा विजेट)", "प्रति घंटा और दैनिक", "प्रति घंटा", "दैनिक", "केवल वर्तमान");
        put(catalog, "zh", "隐藏快捷方式名称", "仅显示简洁图标，不显示文字", "卡片毛玻璃透明度", "图标瓷贴大小", "顶部垂直偏移", "天气组件样式", "标准（默认）", "紧凑（单行）", "大号（Hero）", "天气已更新", "隐藏操作按钮（+ 和 ⚙）", "极简界面（仍可在主页设置中打开）", "操作按钮位置（+ 和 ⚙）", "右上角", "右下角", "左上角", "左下角", "启动浏览器时", "恢复上次打开的标签页", "始终打开干净的起始页", "← 左移", "右移 →", "晴朗", "多云", "阴天", "雾", "小雨", "降雪", "阵雨", "雷暴", "  • 实验性", "天气预报（大号组件）", "逐小时和逐日", "逐小时", "逐日", "仅当前天气");
        put(catalog, "ja", "ショートカット名を非表示", "テキストなしでアイコンのみ表示", "カードのガラス不透明度", "タイルのサイズ", "上部の縦方向オフセット", "天気ウィジェットのスタイル", "標準（デフォルト）", "コンパクト（1行）", "ラージ（Hero）", "天気を更新しました", "ボタンを非表示（+ と ⚙）", "ミニマル表示（設定はホームページ設定から開けます）", "ボタンの位置（+ と ⚙）", "右上", "右下", "左上", "左下", "ブラウザ起動時", "最後に開いていたタブを再開", "常にクリーンなスタートページを開く", "← 左へ", "右へ →", "晴れ", "晴れ時々曇り", "曇り", "霧", "雨", "雪", "にわか雨", "雷雨", "  • 試験的", "天気予報（ラージ）", "時間ごと・日ごと", "時間ごと", "日ごと", "現在のみ");
        put(catalog, "ko", "바로가기 이름 숨기기", "텍스트 없이 깔끔한 아이콘만 표시", "카드 글래스 투명도", "바로가기 타일 크기", "상단 세로 여백", "날씨 위젯 스타일", "기본 (표준)", "컴팩트 (한 줄)", "크게 (Hero)", "날씨가 업데이트되었습니다", "버튼 숨기기 (+ 및 ⚙)", "미니멀 화면 (홈페이지 설정에서 계속 접근 가능)", "버튼 위치 (+ 및 ⚙)", "오른쪽 상단", "오른쪽 하단", "왼쪽 상단", "왼쪽 하단", "브라우저 시작 시", "마지막 열린 탭 이어서 보기", "항상 새 시작 페이지 열기", "← 왼쪽", "오른쪽 →", "맑음", "구름 조금", "흐림", "안개", "비", "눈", "소나기", "뇌우", "  • 실험적", "일기예보 (크게 보기)", "시간별 및 일별", "시간별", "일별", "현재 날씨만");
        put(catalog, "id", "Sembunyikan label pintasan", "Tampilkan ikon bersih tanpa teks", "Opasitas kaca kartu", "Ukuran ubin pintasan", "Jarak vertikal atas", "Gaya widget cuaca", "Standar (bawaan)", "Ringkas (satu baris)", "Besar (Hero)", "Cuaca diperbarui", "Sembunyikan tombol (+ dan ⚙)", "Layar minimalis (pengaturan tetap tersedia di Pengaturan Beranda)", "Posisi tombol (+ dan ⚙)", "Kanan atas", "Kanan bawah", "Kiri atas", "Kiri bawah", "Saat membuka browser", "Lanjutkan tab terakhir", "Selalu buka Halaman Awal bersih", "← Geser kiri", "Geser kanan →", "Cerah", "Berawan sebagian", "Berawan", "Kabut", "Hujan", "Salju", "Hujan deras", "Badai petir", "  • Eksperimental", "Prakiraan (widget besar)", "Per jam dan harian", "Per jam", "Harian", "Saat ini saja");
        put(catalog, "vi", "Ẩn tên lối tắt", "Chỉ hiển thị biểu tượng gọn gàng không có chữ", "Độ mờ kính của thẻ", "Kích thước ô lối tắt", "Khoảng cách dọc phía trên", "Kiểu tiện ích thời tiết", "Tiêu chuẩn (mặc định)", "Gọn (một dòng)", "Lớn (Hero)", "Đã cập nhật thời tiết", "Ẩn nút thao tác (+ và ⚙)", "Màn hình tối giản (vẫn mở được cài đặt trong Trang chủ)", "Vị trí nút (+ và ⚙)", "Góc trên bên phải", "Góc dưới bên phải", "Góc trên bên trái", "Góc dưới bên trái", "Khi mở trình duyệt", "Tiếp tục tab mở gần nhất", "Luôn mở Trang bắt đầu mới", "← Sang trái", "Sang phải →", "Quang đãng", "Ít mây", "Nhiều mây", "Sương mù", "Mưa", "Tuyết", "Mưa rào", "Giông bão", "  • Thử nghiệm", "Dự báo (tiện ích lớn)", "Theo giờ và theo ngày", "Theo giờ", "Theo ngày", "Chỉ hiện tại");
        put(catalog, "nl", "Snelkoppelingslabels verbergen", "Alleen strakke pictogrammen zonder tekst tonen", "Glasdekking van kaarten", "Tegelgrootte", "Verticale bovenmarge", "Stijl van weerwidget", "Standaard", "Compact (één regel)", "Groot (Hero)", "Weer bijgewerkt", "Knoppen (+ en ⚙) verbergen", "Minimalistisch scherm (instellingen blijven bereikbaar via Startpagina)", "Positie van knoppen (+ en ⚙)", "Rechtsboven", "Rechtsonder", "Linksboven", "Linksonder", "Bij het starten van de browser", "Laatst geopende tabblad hervatten", "Altijd schone startpagina openen", "← Naar links", "Naar rechts →", "Helder", "Half bewolkt", "Bewolkt", "Mist", "Regen", "Sneeuw", "Buien", "Onweer", "  • Experimenteel", "Verwachting (grote widget)", "Per uur en per dag", "Per uur", "Per dag", "Alleen actueel");
        put(catalog, "sw", "Ficha majina ya njia za mkato", "Onyesha aikoni safi pekee bila maandishi", "Uwazi wa kioo cha kadi", "Ukubwa wa vigae", "Nafasi ya wima juu", "Mtindo wa wijeti ya hali ya hewa", "Kawaida (chaguo-msingi)", "Fupi (mstari mmoja)", "Kubwa (Hero)", "Hali ya hewa imesasishwa", "Ficha vitufe (+ na ⚙)", "Skrini safi (mipangilio inapatikana kupitia Ukurasa wa Nyumbani)", "Nafasi ya vitufe (+ na ⚙)", "Juu kulia", "Chini kulia", "Juu kushoto", "Chini kushoto", "Wakati wa kufungua kivinjari", "Endelea na kichupo cha mwisho", "Fungua ukurasa safi wa kuanzia daima", "← Kushoto", "Kulia →", "Angavu", "Mawingu kiasi", "Mawingu", "Ukungu", "Mvua", "Theluji", "Manyunyu", "Radi na ngurumo", "  • Majaribio", "Utabiri (wijeti kubwa)", "Kwa saa na kwa siku", "Kwa saa", "Kwa siku", "Ya sasa pekee");
    }

    private static void put(Map<String, Map<String, String>> catalog, String lang, String... vals) {
        Map<String, String> m = catalog.get(lang);
        if (m == null) {
            m = new HashMap<>();
            catalog.put(lang, m);
        }
        int n = Math.min(KEYS.length, vals.length);
        for (int i = 0; i < n; i++) {
            m.put(KEYS[i], vals[i]);
        }
    }
}
