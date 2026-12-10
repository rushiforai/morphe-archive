package app.geminipatch.extension;

import android.content.Context;
import java.util.Locale;

/**
 * Localized UI strings for the hybrid Google Drive / microG Drive file picker.
 * Covers 20 major global languages with Android framework strings and English fallback.
 */
final class DrivePickerStrings {
    final String title;
    final String tabRecent;
    final String tabMyDrive;
    final String tabShared;
    final String tabStarred;
    final String searchHint;
    final String cancel;
    final String select;
    final String empty;
    final String retry;
    final String loadMore;
    final String noAccount;
    final String loadFailed;
    final String modifiedPrefix;
    final String openedPrefix;
    final String folder;
    final String driveAppBtn;
    final String resolving;
    final String mismatchBanner;
    final String switchDialogTitle;
    final String switchDialogMessage;
    final String openBuiltInPicker;

    private DrivePickerStrings(
            String title,
            String tabRecent,
            String tabMyDrive,
            String tabShared,
            String tabStarred,
            String searchHint,
            String cancel,
            String select,
            String empty,
            String retry,
            String loadMore,
            String noAccount,
            String loadFailed,
            String modifiedPrefix,
            String openedPrefix,
            String folder,
            String driveAppBtn,
            String resolving,
            String mismatchBanner,
            String switchDialogTitle,
            String switchDialogMessage,
            String openBuiltInPicker) {
        this.title = title;
        this.tabRecent = tabRecent;
        this.tabMyDrive = tabMyDrive;
        this.tabShared = tabShared;
        this.tabStarred = tabStarred;
        this.searchHint = searchHint;
        this.cancel = cancel;
        this.select = select;
        this.empty = empty;
        this.retry = retry;
        this.loadMore = loadMore;
        this.noAccount = noAccount;
        this.loadFailed = loadFailed;
        this.modifiedPrefix = modifiedPrefix;
        this.openedPrefix = openedPrefix;
        this.folder = folder;
        this.driveAppBtn = driveAppBtn;
        this.resolving = resolving;
        this.mismatchBanner = mismatchBanner;
        this.switchDialogTitle = switchDialogTitle;
        this.switchDialogMessage = switchDialogMessage;
        this.openBuiltInPicker = openBuiltInPicker;
    }

    static DrivePickerStrings resolve(Context context) {
        String cancelStr = "Cancel";
        try {
            cancelStr = context.getString(android.R.string.cancel);
        } catch (Throwable ignored) {
        }

        Locale locale = Locale.getDefault();
        String lang = locale.getLanguage().toLowerCase(Locale.ROOT);
        String country = locale.getCountry().toUpperCase(Locale.ROOT);
        String script = locale.getScript();

        if ("ko".equals(lang)) {
            return new DrivePickerStrings(
                    "항목 선택",
                    "최근",
                    "내 드라이브",
                    "공유 문서함",
                    "중요 문서함",
                    "Drive에서 검색",
                    cancelStr,
                    "선택",
                    "표시할 항목이 없습니다.",
                    "다시 시도",
                    "더 불러오기",
                    "사용 가능한 microG 계정이 없습니다.",
                    "Google Drive 항목을 불러오지 못했습니다.",
                    "수정됨 ",
                    "열어봄 ",
                    "폴더",
                    "Drive 앱",
                    "Drive 파일 확인 중...",
                    "선택한 파일을 현재 계정(%s)의 Drive에서 찾지 못해 microG 피커로 전환했습니다.",
                    "microG Drive",
                    "순정 Drive 앱에 현재 계정(%s)이 보이지 않나요? 내장 microG Drive 피커를 열 수 있습니다.",
                    "내장 피커 열기"
            );
        }

        if ("ja".equals(lang)) {
            return new DrivePickerStrings(
                    "アイテムを選択",
                    "最近使用したアイテム",
                    "マイドライブ",
                    "共有アイテム",
                    "スター付き",
                    "ドライブを検索",
                    cancelStr,
                    "選択",
                    "表示するアイテムがありません。",
                    "再試行",
                    "さらに読み込む",
                    "利用可能な microG アカウントがありません。",
                    "Google ドライブの項目を読み込めませんでした。",
                    "更新: ",
                    "閲覧: ",
                    "フォルダ",
                    "Drive アプリ",
                    "ドライブのファイルを確認中...",
                    "選択したファイルが現在のアカウント(%s)に見つからないため、内蔵 microG ピッカーに切り替えました。",
                    "microG Drive",
                    "Google ドライブアプリに現在のアカウント(%s)が表示されませんか？内蔵の microG ドライブピッカーを開けます。",
                    "内蔵ピッカーを開く"
            );
        }

        if ("zh".equals(lang)) {
            boolean traditional = "Hant".equalsIgnoreCase(script)
                    || "TW".equals(country)
                    || "HK".equals(country)
                    || "MO".equals(country);
            if (traditional) {
                return new DrivePickerStrings(
                        "選取項目",
                        "最近存取",
                        "我的雲端硬碟",
                        "與我共用",
                        "已加星號",
                        "在雲端硬碟中搜尋",
                        cancelStr,
                        "選取",
                        "沒有可顯示的項目。",
                        "重試",
                        "載入更多",
                        "找不到可用的 microG 帳戶。",
                        "無法載入 Google 雲端硬碟項目。",
                        "修改時間：",
                        "開啟時間：",
                        "資料夾",
                        "雲端硬碟應用程式",
                        "正在確認雲端硬碟檔案...",
                        "在目前帳戶 (%s) 中找不到所選檔案，已切換至內建 microG 選擇器。",
                        "microG Drive",
                        "在 Google 雲端硬碟應用程式中看不到 %s 嗎？您可以改用內建 microG 選擇器。",
                        "開啟內建選擇器"
                );
            }
            return new DrivePickerStrings(
                    "选择项目",
                    "最近使用",
                    "我的云端硬盘",
                    "与我共享",
                    "已加星标",
                    "在云端硬盘中搜索",
                    cancelStr,
                    "选择",
                    "没有可显示的项目。",
                    "重试",
                    "加载更多",
                    "没有可用的 microG 账号。",
                    "无法加载 Google 云端硬盘项目。",
                    "修改时间：",
                    "打开时间：",
                    "文件夹",
                    "云端硬盘应用",
                    "正在确认云端硬盘文件...",
                    "在当前账号 (%s) 中未找到所选文件，已切换到内置 microG 选择器。",
                    "microG Drive",
                    "在 Google 云端硬盘应用中看不到 %s？您可以改用内置 microG 选择器。",
                    "打开内置选择器"
            );
        }

        if ("es".equals(lang)) {
            return new DrivePickerStrings(
                    "Seleccionar elemento",
                    "Recientes",
                    "Mi unidad",
                    "Compartido conmigo",
                    "Destacados",
                    "Buscar en Drive",
                    cancelStr,
                    "Seleccionar",
                    "No se encontraron elementos.",
                    "Reintentar",
                    "Cargar más",
                    "No hay ninguna cuenta de microG disponible.",
                    "Error al cargar los elementos de Google Drive.",
                    "Modificado: ",
                    "Abierto: ",
                    "Carpeta",
                    "App de Drive",
                    "Verificando archivo de Drive...",
                    "No se encontró el archivo seleccionado en %s. Se cambió al selector integrado de microG.",
                    "microG Drive",
                    "¿No ves %s en la app de Google Drive? Puedes abrir el selector integrado de microG.",
                    "Abrir selector integrado"
            );
        }

        if ("fr".equals(lang)) {
            return new DrivePickerStrings(
                    "Sélectionner un élément",
                    "Récents",
                    "Mon Drive",
                    "Partagés avec moi",
                    "Suivis",
                    "Rechercher dans Drive",
                    cancelStr,
                    "Sélectionner",
                    "Aucun élément trouvé.",
                    "Réessayer",
                    "Charger plus",
                    "Aucun compte microG disponible.",
                    "Impossible de charger les éléments Google Drive.",
                    "Modifié le ",
                    "Ouvert le ",
                    "Dossier",
                    "Appli Drive",
                    "Vérification du fichier Drive...",
                    "Fichier introuvable dans %s. Basculement vers le sélecteur microG intégré.",
                    "microG Drive",
                    "Vous ne voyez pas %s dans Google Drive ? Ouvrez le sélecteur microG intégré.",
                    "Ouvrir le sélecteur intégré"
            );
        }

        if ("de".equals(lang)) {
            return new DrivePickerStrings(
                    "Element auswählen",
                    "Zuletzt verwendet",
                    "Meine Ablage",
                    "Für mich freigegeben",
                    "Markiert",
                    "In Drive suchen",
                    cancelStr,
                    "Auswählen",
                    "Keine Elemente gefunden.",
                    "Erneut versuchen",
                    "Mehr laden",
                    "Kein microG-Konto verfügbar.",
                    "Google Drive-Elemente konnten nicht geladen werden.",
                    "Geändert: ",
                    "Geöffnet: ",
                    "Ordner",
                    "Drive-App",
                    "Drive-Datei wird überprüft...",
                    "Die ausgewählte Datei wurde in %s nicht gefunden. Zum integrierten microG-Picker gewechselt.",
                    "microG Drive",
                    "Siehst du %s nicht in der Google Drive-App? Öffne stattdessen den integrierten microG-Picker.",
                    "Integrierten Picker öffnen"
            );
        }

        if ("pt".equals(lang)) {
            return new DrivePickerStrings(
                    "Selecionar item",
                    "Recentes",
                    "Meu Drive",
                    "Compartilhados comigo",
                    "Com estrela",
                    "Pesquisar no Drive",
                    cancelStr,
                    "Selecionar",
                    "Nenhum item encontrado.",
                    "Tentar novamente",
                    "Carregar mais",
                    "Nenhuma conta microG disponível.",
                    "Falha ao carregar itens do Google Drive.",
                    "Modificado em ",
                    "Aberto em ",
                    "Pasta",
                    "App Drive",
                    "Verificando arquivo do Drive...",
                    "Arquivo selecionado não encontrado em %s. Alternado para o seletor microG integrado.",
                    "microG Drive",
                    "Não vê %s no app Google Drive? Você pode abrir o seletor microG integrado.",
                    "Abrir seletor integrado"
            );
        }

        if ("it".equals(lang)) {
            return new DrivePickerStrings(
                    "Seleziona elemento",
                    "Recenti",
                    "Il mio Drive",
                    "Condivisi con me",
                    "Speciali",
                    "Cerca in Drive",
                    cancelStr,
                    "Seleziona",
                    "Nessun elemento trovato.",
                    "Riprova",
                    "Carica altri",
                    "Nessun account microG disponibile.",
                    "Impossibile caricare gli elementi di Google Drive.",
                    "Modificato: ",
                    "Aperto: ",
                    "Cartella",
                    "App Drive",
                    "Verifica file Drive in corso...",
                    "File selezionato non trovato in %s. Passaggio al selettore microG integrato.",
                    "microG Drive",
                    "Non vedi %s nell'app Google Drive? Puoi aprire il selettore microG integrato.",
                    "Apri selettore integrato"
            );
        }

        if ("ru".equals(lang)) {
            return new DrivePickerStrings(
                    "Выбрать элемент",
                    "Недавние",
                    "Мой диск",
                    "Доступные мне",
                    "Помеченные",
                    "Поиск на Диске",
                    cancelStr,
                    "Выбрать",
                    "Элементы не найдены.",
                    "Повторить",
                    "Загрузить ещё",
                    "Нет доступного аккаунта microG.",
                    "Не удалось загрузить файлы Google Диска.",
                    "Изменено: ",
                    "Открыто: ",
                    "Папка",
                    "Приложение Диск",
                    "Проверка файла на Диске...",
                    "Выбранный файл не найден в %s. Выполнен переход к встроенному выбору microG.",
                    "microG Drive",
                    "Нет аккаунта %s в приложении Google Диск? Можно открыть встроенный выбор microG.",
                    "Открыть встроенный выбор"
            );
        }

        if ("uk".equals(lang)) {
            return new DrivePickerStrings(
                    "Вибрати елемент",
                    "Нещодавні",
                    "Мій диск",
                    "Відкриті для мене",
                    "Із зірочкою",
                    "Пошук на Диску",
                    cancelStr,
                    "Вибрати",
                    "Елементів не знайдено.",
                    "Повторити",
                    "Завантажити ще",
                    "Немає доступного облікового запису microG.",
                    "Не вдалося завантажити файли Google Диска.",
                    "Змінено: ",
                    "Відкрито: ",
                    "Папка",
                    "Додаток Диск",
                    "Перевірка файлу на Диску...",
                    "Вибраний файл не знайдено в %s. Перемкнуто на вбудований вибір microG.",
                    "microG Drive",
                    "Не бачите %s у додатку Google Диск? Можна відкрити вбудований вибір microG.",
                    "Відкрити вбудований вибір"
            );
        }

        if ("pl".equals(lang)) {
            return new DrivePickerStrings(
                    "Wybierz element",
                    "Ostatnie",
                    "Mój dysk",
                    "Udostępnione dla mnie",
                    "Oznaczone gwiazdką",
                    "Szukaj na Dysku",
                    cancelStr,
                    "Wybierz",
                    "Nie znaleziono elementów.",
                    "Ponów",
                    "Załaduj więcej",
                    "Brak dostępnego konta microG.",
                    "Nie udało się załadować elementów Dysku Google.",
                    "Zmodyfikowano: ",
                    "Otwarto: ",
                    "Folder",
                    "Aplikacja Dysk",
                    "Sprawdzanie pliku na Dysku...",
                    "Nie znaleziono wybranego pliku na koncie %s. Przełączono na wbudowany wybór microG.",
                    "microG Drive",
                    "Nie widzisz konta %s w aplikacji Dysk Google? Możesz otworzyć wbudowany wybór microG.",
                    "Otwórz wbudowany wybór"
            );
        }

        if ("nl".equals(lang)) {
            return new DrivePickerStrings(
                    "Item selecteren",
                    "Recent",
                    "Mijn Drive",
                    "Gedeeld met mij",
                    "Met ster",
                    "Zoeken in Drive",
                    cancelStr,
                    "Selecteren",
                    "Geen items gevonden.",
                    "Opnieuw proberen",
                    "Meer laden",
                    "Geen microG-account beschikbaar.",
                    "Kan Google Drive-items niet laden.",
                    "Gewijzigd: ",
                    "Geopend: ",
                    "Map",
                    "Drive-app",
                    "Drive-bestand controleren...",
                    "Geselecteerd bestand niet gevonden in %s. Overgeschakeld naar de ingebouwde microG-kiezer.",
                    "microG Drive",
                    "Zie je %s niet in de Google Drive-app? Open in plaats daarvan de ingebouwde microG-kiezer.",
                    "Ingebouwde kiezer openen"
            );
        }

        if ("tr".equals(lang)) {
            return new DrivePickerStrings(
                    "Öğe seçin",
                    "Son kullanılanlar",
                    "Drive'ım",
                    "Benimle paylaşılanlar",
                    "Yıldızlı",
                    "Drive'da ara",
                    cancelStr,
                    "Seç",
                    "Öğe bulunamadı.",
                    "Tekrar dene",
                    "Daha fazla yükle",
                    "Kullanılabilir microG hesabı yok.",
                    "Google Drive öğeleri yüklenemedi.",
                    "Değiştirildi: ",
                    "Açıldı: ",
                    "Klasör",
                    "Drive uygulaması",
                    "Drive dosyası doğrulanıyor...",
                    "Seçilen dosya %s hesabında bulunamadı. Yerleşik microG seçiciye geçildi.",
                    "microG Drive",
                    "Google Drive uygulamasında %s görünmüyor mu? Yerleşik microG seçiciyi açabilirsiniz.",
                    "Yerleşik seçiciyi aç"
            );
        }

        if ("ar".equals(lang)) {
            return new DrivePickerStrings(
                    "اختيار عنصر",
                    "الأخيرة",
                    "ملفاتي",
                    "تمت مشاركتها معي",
                    "المميّزة بنجمة",
                    "البحث في Drive",
                    cancelStr,
                    "اختيار",
                    "لم يتم العثور على عناصر.",
                    "إعادة المحاولة",
                    "تحميل المزيد",
                    "لا يوجد حساب microG متاح.",
                    "تعذّر تحميل عناصر Google Drive.",
                    "تعديل: ",
                    "فُتح: ",
                    "مجلد",
                    "تطبيق Drive",
                    "جارٍ التحقق من ملف Drive...",
                    "تعذّر العثور على الملف المحدد في %s. تم التبديل إلى منتقي microG المدمج.",
                    "microG Drive",
                    "ألا يظهر %s في تطبيق Google Drive؟ يمكنك فتح منتقي microG المدمج بدلاً من ذلك.",
                    "فتح المنتقي المدمج"
            );
        }

        if ("hi".equals(lang)) {
            return new DrivePickerStrings(
                    "आइटम चुनें",
                    "हाल के",
                    "मेरी ड्राइव",
                    "मुझसे शेयर किए गए",
                    "स्टार लगे हुए",
                    "Drive में खोजें",
                    cancelStr,
                    "चुनें",
                    "कोई आइटम नहीं मिला।",
                    "फिर से कोशिश करें",
                    "और लोड करें",
                    "कोई microG खाता उपलब्ध नहीं है।",
                    "Google Drive आइटम लोड नहीं हो सके।",
                    "बदलाव: ",
                    "खोला गया: ",
                    "फ़ोल्डर",
                    "Drive ऐप",
                    "Drive फ़ाइल की जांच हो रही है...",
                    "चुनी गई फ़ाइल %s में नहीं मिली। बिल्ट-इन microG पिकर पर स्विच किया गया।",
                    "microG Drive",
                    "क्या Google Drive ऐप में %s नहीं दिख रहा है? आप बिल्ट-इन microG पिकर खोल सकते हैं।",
                    "बिल्ट-इन पिकर खोलें"
            );
        }

        if ("id".equals(lang) || "in".equals(lang)) {
            return new DrivePickerStrings(
                    "Pilih item",
                    "Terbaru",
                    "Drive Saya",
                    "Dibagikan kepada saya",
                    "Berbintang",
                    "Telusuri di Drive",
                    cancelStr,
                    "Pilih",
                    "Tidak ada item ditemukan.",
                    "Coba lagi",
                    "Muat lainnya",
                    "Tidak ada akun microG yang tersedia.",
                    "Gagal memuat item Google Drive.",
                    "Diubah ",
                    "Dibuka ",
                    "Folder",
                    "Aplikasi Drive",
                    "Memeriksa file Drive...",
                    "File yang dipilih tidak ditemukan di %s. Beralih ke pemilih microG bawaan.",
                    "microG Drive",
                    "Tidak melihat %s di aplikasi Google Drive? Anda dapat membuka pemilih microG bawaan.",
                    "Buka pemilih bawaan"
            );
        }

        if ("vi".equals(lang)) {
            return new DrivePickerStrings(
                    "Chọn mục",
                    "Gần đây",
                    "Drive của tôi",
                    "Được chia sẻ với tôi",
                    "Có gắn dấu sao",
                    "Tìm trong Drive",
                    cancelStr,
                    "Chọn",
                    "Không tìm thấy mục nào.",
                    "Thử lại",
                    "Tải thêm",
                    "Không có tài khoản microG khả dụng.",
                    "Không thể tải các mục trên Google Drive.",
                    "Đã sửa đổi ",
                    "Đã mở ",
                    "Thư mục",
                    "Ứng dụng Drive",
                    "Đang xác minh tệp Drive...",
                    "Không tìm thấy tệp đã chọn trong %s. Đã chuyển sang bộ chọn microG tích hợp.",
                    "microG Drive",
                    "Không thấy %s trong ứng dụng Google Drive? Bạn có thể mở bộ chọn microG tích hợp.",
                    "Mở bộ chọn tích hợp"
            );
        }

        if ("th".equals(lang)) {
            return new DrivePickerStrings(
                    "เลือกรายการ",
                    "ล่าสุด",
                    "ไดรฟ์ของฉัน",
                    "แชร์กับฉัน",
                    "ติดดาว",
                    "ค้นหาในไดรฟ์",
                    cancelStr,
                    "เลือก",
                    "ไม่พบรายการ",
                    "ลองอีกครั้ง",
                    "โหลดเพิ่มเติม",
                    "ไม่มีบัญชี microG ที่พร้อมใช้งาน",
                    "ไม่สามารถโหลดรายการจาก Google ไดรฟ์ได้",
                    "แก้ไขเมื่อ ",
                    "เปิดเมื่อ ",
                    "โฟลเดอร์",
                    "แอปไดรฟ์",
                    "กำลังตรวจสอบไฟล์ไดรฟ์...",
                    "ไม่พบไฟล์ที่เลือกใน %s จึงเปลี่ยนไปใช้ตัวเลือก microG ในตัว",
                    "microG Drive",
                    "ไม่พบบัญชี %s ในแอป Google ไดรฟ์ใช่ไหม คุณสามารถเปิดตัวเลือก microG ในตัวแทนได้",
                    "เปิดตัวเลือกในตัว"
            );
        }

        // Default English fallback
        return new DrivePickerStrings(
                "Select item",
                "Recent",
                "My Drive",
                "Shared with me",
                "Starred",
                "Search in Drive",
                cancelStr,
                "Select",
                "No items found.",
                "Retry",
                "Load more",
                "No microG account available.",
                "Failed to load Google Drive items.",
                "Modified ",
                "Opened ",
                "Folder",
                "Drive app",
                "Resolving Drive file...",
                "Couldn't find the selected file in %s. Switched to the built-in microG picker.",
                "microG Drive",
                "Don't see %s in the Google Drive app? You can open the built-in microG Drive picker instead.",
                "Open built-in picker"
        );
    }
}
