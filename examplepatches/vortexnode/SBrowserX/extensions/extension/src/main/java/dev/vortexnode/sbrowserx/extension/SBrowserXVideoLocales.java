package dev.vortexnode.sbrowserx.extension;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Localized strings for Video Assistant Pro across all 20 SBrowserX languages,
 * with automatic fallback to English for any other browser locale.
 */
final class SBrowserXVideoLocales {
    private SBrowserXVideoLocales() {}

    static final String HOLD_2X_TITLE = "va_hold_2x_title";
    static final String HOLD_2X_SUMMARY = "va_hold_2x_summary";
    static final String DTAP_TITLE = "va_dtap_title";
    static final String SEC_SHORT = "va_sec_short";
    static final String SEC_UNIT = "va_sec_unit";
    static final String MIN_SHORT = "va_min_short";
    static final String MIN_UNIT = "va_min_unit";
    static final String MINUTES_UNIT = "va_minutes_unit";
    static final String MENU_DOWNLOAD = "va_menu_download";
    static final String MENU_EXT_PLAYER = "va_menu_ext_player";
    static final String MENU_CAPTURE = "va_menu_capture";
    static final String MENU_LOOP_PREFIX = "va_menu_loop_prefix";
    static final String MENU_SLEEP_PREFIX = "va_menu_sleep_prefix";
    static final String MENU_DTAP_PREFIX = "va_menu_dtap_prefix";
    static final String STATE_ON = "va_state_on";
    static final String STATE_OFF = "va_state_off";
    static final String SLEEP_END_LABEL = "va_sleep_end_label";
    static final String SLEEP_END_BADGE = "va_sleep_end_badge";
    static final String SLEEP_TITLE = "va_sleep_title";
    static final String SLEEP_TURN_OFF = "va_sleep_turn_off";
    static final String SLEEP_AT_END = "va_sleep_at_end";
    static final String TOAST_LOOP_ON = "va_toast_loop_on";
    static final String TOAST_LOOP_OFF = "va_toast_loop_off";
    static final String TOAST_SLEEP_OFF = "va_toast_sleep_off";
    static final String TOAST_SLEEP_SET_END = "va_toast_sleep_set_end";
    static final String TOAST_SLEEP_SET_MIN = "va_toast_sleep_set_min";
    static final String TOAST_SLEEP_PAUSED = "va_toast_sleep_paused";
    static final String TOAST_SLEEP_END_PAUSED = "va_toast_sleep_end_paused";
    static final String TOAST_DL_UNAVAILABLE = "va_toast_dl_unavailable";
    static final String TOAST_DL_STARTED = "va_toast_dl_started";
    static final String TOAST_DL_FAILED = "va_toast_dl_failed";
    static final String TOAST_EXT_UNAVAILABLE = "va_toast_ext_unavailable";
    static final String TOAST_EXT_NONE = "va_toast_ext_none";
    static final String TOAST_FRAME_SAVED = "va_toast_frame_saved";
    static final String TOAST_FRAME_FAILED = "va_toast_frame_failed";
    static final String TOAST_LINK_COPIED = "va_toast_link_copied";
    static final String DLG_STREAM_TITLE = "va_dlg_stream_title";
    static final String DLG_STREAM_MSG = "va_dlg_stream_msg";
    static final String DLG_EXT_TITLE = "va_dlg_ext_title";
    static final String DLG_EXT_MSG = "va_dlg_ext_msg";
    static final String BTN_COPY = "va_btn_copy";
    static final String BTN_SHARE = "va_btn_share";
    static final String BTN_OPEN = "va_btn_open";
    static final String BTN_CANCEL = "va_btn_cancel";
    static final String CHOOSER_DOWNLOADER = "va_chooser_downloader";
    static final String CHOOSER_EXT_PLAYER = "va_chooser_ext_player";
    static final String CHOOSER_OTHER_APP = "va_chooser_other_app";
    static final String REMEMBER_BRIGHTNESS_TITLE = "va_remember_brightness_title";
    static final String REMEMBER_BRIGHTNESS_SUMMARY = "va_remember_brightness_summary";

    private static final String[] KEYS = {
        HOLD_2X_TITLE, HOLD_2X_SUMMARY, DTAP_TITLE,
        SEC_SHORT, SEC_UNIT, MIN_SHORT, MIN_UNIT, MINUTES_UNIT,
        MENU_DOWNLOAD, MENU_EXT_PLAYER, MENU_CAPTURE,
        MENU_LOOP_PREFIX, MENU_SLEEP_PREFIX, MENU_DTAP_PREFIX,
        STATE_ON, STATE_OFF, SLEEP_END_LABEL, SLEEP_END_BADGE,
        SLEEP_TITLE, SLEEP_TURN_OFF, SLEEP_AT_END,
        TOAST_LOOP_ON, TOAST_LOOP_OFF,
        TOAST_SLEEP_OFF, TOAST_SLEEP_SET_END, TOAST_SLEEP_SET_MIN,
        TOAST_SLEEP_PAUSED, TOAST_SLEEP_END_PAUSED,
        TOAST_DL_UNAVAILABLE, TOAST_DL_STARTED, TOAST_DL_FAILED,
        TOAST_EXT_UNAVAILABLE, TOAST_EXT_NONE,
        TOAST_FRAME_SAVED, TOAST_FRAME_FAILED, TOAST_LINK_COPIED,
        DLG_STREAM_TITLE, DLG_STREAM_MSG,
        DLG_EXT_TITLE, DLG_EXT_MSG,
        BTN_COPY, BTN_SHARE, BTN_OPEN, BTN_CANCEL,
        CHOOSER_DOWNLOADER, CHOOSER_EXT_PLAYER, CHOOSER_OTHER_APP,
        REMEMBER_BRIGHTNESS_TITLE, REMEMBER_BRIGHTNESS_SUMMARY
    };

    private static volatile Map<String, Map<String, String>> sCatalog;

    private static void put(Map<String, Map<String, String>> cat, String lang, String... vals) {
        Map<String, String> m = new HashMap<>(KEYS.length * 2);
        int n = Math.min(KEYS.length, vals.length);
        for (int i = 0; i < n; i++) {
            m.put(KEYS[i], vals[i]);
        }
        cat.put(lang, m);
    }

    private static Map<String, Map<String, String>> getCatalog() {
        if (sCatalog != null) return sCatalog;
        Map<String, Map<String, String>> c = new HashMap<>(32);

        put(c, "en",
            "Hold video for 2x speed", "Press and hold in fullscreen player for 2.0x playback speed", "Double-tap seek step",
            "s", "sec", "m", "min", "minutes",
            "Download video", "Open in external player", "Capture frame",
            "Loop video: ", "Sleep timer: ", "Double-tap seek: ",
            "On", "Off", "End of video", "End",
            "Sleep timer", "Turn off timer", "End of video",
            "Video loop enabled", "Video loop disabled",
            "Sleep timer off", "Will pause at end of current video", "Playback will pause in %d min",
            "Sleep timer: playback paused", "Sleep timer: video ended, paused",
            "Video URL unavailable", "Video download started", "Failed to download video",
            "Direct video URL unavailable", "No external player found",
            "Frame saved to Gallery", "Failed to capture frame", "Link copied",
            "Stream video", "This site streams video (HLS/MSE), so the built-in downloader cannot save it directly.\n\nEnable an external downloader in SBrowserX settings, or share the link to a downloader app (1DM+, Seal, YTDLnis).",
            "External player", "This site uses a protected stream (MSE/blob), so direct playback in an external video player is unavailable.\n\nYou can copy the page link or open it in another app.",
            "Copy", "Share", "Open", "Cancel",
            "Send to downloader (Seal / 1DM+)", "Open in external player", "Open in another app",
            "Remember video brightness", "Keep the last brightness level set in fullscreen video player");

        put(c, "ru",
            "Удержание пальца для 2x скорости", "Удерживайте палец в полноэкранном плеере для ускорения 2.0x", "Шаг перемотки двойным тапом",
            "с", "сек", "м", "мин", "минут",
            "Скачать видео", "Открыть во внешнем плеере", "Скриншот кадра",
            "Повтор видео: ", "Таймер сна: ", "Шаг двойного тапа: ",
            "Вкл", "Выкл", "Конец видео", "Конец",
            "Таймер сна", "Выключить таймер", "По окончании видео",
            "Повтор видео включён", "Повтор видео выключен",
            "Таймер сна выключен", "Пауза по окончании текущего видео", "Пауза через %d мин",
            "Таймер сна: воспроизведение остановлено", "Таймер сна: видео завершено, пауза",
            "Ссылка на видео недоступна", "Загрузка видео начата", "Не удалось скачать видео",
            "Прямая ссылка на видео недоступна", "Не найдено подходящего плеера",
            "Кадр сохранён в Галерею", "Не удалось захватить кадр", "Ссылка скопирована",
            "Потоковое видео", "Этот сайт отдаёт видео потоком (HLS/MSE), поэтому встроенный загрузчик не может сохранить его напрямую.\n\nВключите внешний загрузчик в настройках SBrowserX или передайте ссылку в сторонний загрузчик (1DM+, Seal, YTDLnis).",
            "Внешний плеер", "Этот сайт отдаёт закрытый видеопоток (MSE/blob), поэтому прямая передача во внешний плеер недоступна.\n\nВы можете скопировать ссылку на страницу или открыть её в другом приложении.",
            "Копировать", "Поделиться", "Открыть", "Отмена",
            "Открыть в загрузчике (Seal / 1DM+)", "Открыть во внешнем плеере", "Открыть в другом приложении",
            "Запоминать яркость видеоплеера", "Сохранять последний уровень яркости в полноэкранном плеере");

        put(c, "uk",
            "Утримання пальця для 2x швидкості", "Утримуйте палець у повноекранному плеєрі для прискорення 2.0x", "Крок перемотування подвійним дотиком",
            "с", "сек", "хв", "хв", "хвилин",
            "Завантажити відео", "Відкрити у зовнішньому плеєрі", "Знімок кадру",
            "Повтор відео: ", "Таймер сну: ", "Подвійний дотик: ",
            "Увімк", "Вимк", "Кінець відео", "Кінець",
            "Таймер сну", "Вимкнути таймер", "Після завершення відео",
            "Повтор відео увімкнено", "Повтор відео вимкнено",
            "Таймер сну вимкнено", "Пауза після завершення відео", "Пауза через %d хв",
            "Таймер сну: відтворення зупинено", "Таймер сну: відео завершено, пауза",
            "Посилання на відео недоступне", "Завантаження відео розпочато", "Не вдалося завантажити відео",
            "Пряме посилання недоступне", "Зовнішній плеєр не знайдено",
            "Кадр збережено в Галерею", "Не вдалося зберегти кадр", "Посилання скопійовано",
            "Потокове відео", "Цей сайт передає відео потоком (HLS/MSE), тому вбудований завантажувач не може зберегти його напряму.\n\nУвімкніть зовнішній завантажувач у налаштуваннях SBrowserX або передайте посилання у сторонній завантажувач (1DM+, Seal, YTDLnis).",
            "Зовнішній плеєр", "Цей сайт використовує захищений потік (MSE/blob), тому пряма передача у зовнішній плеєр недоступна.\n\nВи можете скопіювати посилання або відкрити його в іншому додатку.",
            "Копіювати", "Поділитися", "Відкрити", "Скасувати",
            "Передати в завантажувач (Seal / 1DM+)", "Відкрити у зовнішньому плеєрі", "Відкрити в іншому додатку",
            "Запам'ятовувати яскравість відеоплеєра", "Зберігати останній рівень яскравості в повноекранному плеєрі");

        put(c, "es",
            "Mantener para velocidad 2x", "Mantén pulsado en pantalla completa para acelerar a 2.0x", "Salto con doble toque",
            "s", "seg", "m", "min", "minutos",
            "Descargar video", "Abrir en reproductor externo", "Capturar fotograma",
            "Repetir video: ", "Temporizador: ", "Doble toque: ",
            "Sí", "No", "Fin del video", "Fin",
            "Temporizador", "Apagar temporizador", "Al finalizar el video",
            "Repetición activada", "Repetición desactivada",
            "Temporizador desactivado", "Se pausará al terminar el video", "Pausa en %d min",
            "Temporizador: reproducción pausada", "Temporizador: video finalizado, pausado",
            "URL del video no disponible", "Descarga iniciada", "Error al descargar",
            "Enlace directo no disponible", "No se encontró reproductor externo",
            "Fotograma guardado en Galería", "Error al capturar fotograma", "Enlace copiado",
            "Video en streaming", "Este sitio transmite video (HLS/MSE) y no se puede descargar directamente.\n\nActiva un gestor externo en los ajustes de SBrowserX o comparte el enlace a una app (1DM+, Seal, YTDLnis).",
            "Reproductor externo", "Este sitio usa un flujo protegido (MSE/blob), por lo que no se puede enviar directamente a un reproductor externo.\n\nPuedes copiar el enlace o abrirlo en otra app.",
            "Copiar", "Compartir", "Abrir", "Cancelar",
            "Enviar al descargador (Seal / 1DM+)", "Abrir en reproductor externo", "Abrir en otra app",
            "Recordar brillo del vídeo", "Mantener el último nivel de brillo en el reproductor a pantalla completa");

        put(c, "pt",
            "Segurar para velocidade 2x", "Pressione e segure em tela cheia para velocidade 2.0x", "Avanço por toque duplo",
            "s", "seg", "m", "min", "minutos",
            "Baixar vídeo", "Abrir em player externo", "Capturar quadro",
            "Repetir vídeo: ", "Timer de sono: ", "Toque duplo: ",
            "Ativado", "Desativado", "Fim do vídeo", "Fim",
            "Timer de sono", "Desativar timer", "Fim do vídeo",
            "Repetição ativada", "Repetição desativada",
            "Timer desativado", "Pausará ao fim do vídeo atual", "Pausa em %d min",
            "Timer: reprodução pausada", "Timer: vídeo encerrado, pausado",
            "URL do vídeo indisponível", "Download iniciado", "Falha ao baixar vídeo",
            "Link direto indisponível", "Nenhum player externo encontrado",
            "Quadro salvo na Galeria", "Falha ao capturar quadro", "Link copiado",
            "Vídeo em streaming", "Este site transmite vídeo (HLS/MSE) e o gerenciador interno não pode salvá-lo diretamente.\n\nAtive um gerenciador externo nos ajustes do SBrowserX ou compartilhe o link (1DM+, Seal, YTDLnis).",
            "Player externo", "Este site usa stream protegido (MSE/blob), impedindo a reprodução direta em player externo.\n\nVocê pode copiar o link ou abrir em outro app.",
            "Copiar", "Compartilhar", "Abrir", "Cancelar",
            "Enviar ao downloader (Seal / 1DM+)", "Abrir em player externo", "Abrir em outro app",
            "Lembrar brilho do vídeo", "Manter o último nível de brilho definido no player em tela cheia");

        put(c, "de",
            "Gedrückt halten für 2x Tempo", "Im Vollbild gedrückt halten für 2.0x Wiedergabe", "Doppeltipp-Sprungweite",
            "s", "Sek", "m", "Min", "Minuten",
            "Video herunterladen", "In externem Player öffnen", "Standbild speichern",
            "Wiederholen: ", "Sleep-Timer: ", "Doppeltipp: ",
            "Ein", "Aus", "Videoende", "Ende",
            "Sleep-Timer", "Timer ausschalten", "Am Ende des Videos",
            "Wiederholung aktiviert", "Wiederholung deaktiviert",
            "Sleep-Timer aus", "Pausiert am Ende des Videos", "Pause in %d Min",
            "Sleep-Timer: Wiedergabe pausiert", "Sleep-Timer: Video beendet, pausiert",
            "Video-URL nicht verfügbar", "Download gestartet", "Download fehlgeschlagen",
            "Direkter Videolink nicht verfügbar", "Kein externer Player gefunden",
            "Bild in Galerie gespeichert", "Aufnahme fehlgeschlagen", "Link kopiert",
            "Streaming-Video", "Diese Website streamt Videos (HLS/MSE) und erlaubt keinen direkten Download.\n\nAktiviere einen externen Downloader in den SBrowserX-Einstellungen oder teile den Link (1DM+, Seal, YTDLnis).",
            "Externer Player", "Diese Website nutzt einen geschützten Stream (MSE/blob), sodass keine direkte Wiedergabe im externen Player möglich ist.\n\nDu kannst den Link kopieren oder in einer anderen App öffnen.",
            "Kopieren", "Teilen", "Öffnen", "Abbrechen",
            "An Downloader senden (Seal / 1DM+)", "In externem Player öffnen", "In anderer App öffnen",
            "Videohelligkeit merken", "Zuletzt eingestellte Helligkeit im Vollbild-Videoplayer beibehalten");

        put(c, "fr",
            "Maintenir pour vitesse 2x", "Maintenez en plein écran pour accélérer à 2.0x", "Saut au double appui",
            "s", "s", "m", "min", "minutes",
            "Télécharger la vidéo", "Ouvrir dans un lecteur externe", "Capturer l'image",
            "Répéter : ", "Minuteur : ", "Double appui : ",
            "Oui", "Non", "Fin de vidéo", "Fin",
            "Minuteur de veille", "Désactiver le minuteur", "Fin de la vidéo",
            "Répétition activée", "Répétition désactivée",
            "Minuteur désactivé", "Pause à la fin de la vidéo", "Pause dans %d min",
            "Minuteur : lecture en pause", "Minuteur : vidéo terminée, en pause",
            "URL vidéo indisponible", "Téléchargement démarré", "Échec du téléchargement",
            "Lien direct indisponible", "Aucun lecteur externe trouvé",
            "Image enregistrée dans la Galerie", "Échec de la capture", "Lien copié",
            "Vidéo en streaming", "Ce site diffuse en streaming (HLS/MSE), le téléchargement direct est impossible.\n\nActivez un gestionnaire externe dans les paramètres SBrowserX ou partagez le lien (1DM+, Seal, YTDLnis).",
            "Lecteur externe", "Ce site utilise un flux protégé (MSE/blob), la lecture directe dans un lecteur externe n'est pas disponible.\n\nVous pouvez copier le lien ou l'ouvrir dans une autre application.",
            "Copier", "Partager", "Ouvrir", "Annuler",
            "Envoyer au téléchargeur (Seal / 1DM+)", "Ouvrir dans un lecteur externe", "Ouvrir dans une autre app",
            "Mémoriser la luminosité vidéo", "Conserver le dernier niveau de luminosité du lecteur plein écran");

        put(c, "it",
            "Tieni premuto per velocità 2x", "Tieni premuto a schermo intero per velocità 2.0x", "Salto doppio tocco",
            "s", "sec", "m", "min", "minuti",
            "Scarica video", "Apri in lettore esterno", "Cattura fotogramma",
            "Ripeti video: ", "Timer spegnimento: ", "Doppio tocco: ",
            "On", "Off", "Fine video", "Fine",
            "Timer spegnimento", "Disattiva timer", "Alla fine del video",
            "Ripetizione attivata", "Ripetizione disattivata",
            "Timer disattivato", "Pausa alla fine del video", "Pausa tra %d min",
            "Timer: riproduzione in pausa", "Timer: video terminato, in pausa",
            "URL video non disponibile", "Download avviato", "Download non riuscito",
            "Link diretto non disponibile", "Nessun lettore esterno trovato",
            "Fotogramma salvato in Galleria", "Impossibile catturare fotogramma", "Link copiato",
            "Video in streaming", "Questo sito trasmette in streaming (HLS/MSE), impossibile salvare direttamente.\n\nAttiva un downloader esterno nelle impostazioni di SBrowserX o condividi il link (1DM+, Seal, YTDLnis).",
            "Lettore esterno", "Questo sito usa uno stream protetto (MSE/blob), la riproduzione diretta in un lettore esterno non è disponibile.\n\nPuoi copiare il link o aprirlo in un'altra app.",
            "Copia", "Condividi", "Apri", "Annulla",
            "Invia al downloader (Seal / 1DM+)", "Apri in lettore esterno", "Apri in un'altra app",
            "Ricorda luminosità video", "Mantieni l'ultimo livello di luminosità nel lettore a schermo intero");

        put(c, "pl",
            "Przytrzymaj dla prędkości 2x", "Przytrzymaj na pełnym ekranie, aby przyspieszyć do 2.0x", "Skok podwójnym stuknięciem",
            "s", "sek", "m", "min", "minut",
            "Pobierz wideo", "Otwórz w zewnętrznym odtwarzaczu", "Zrzut klatki",
            "Powtarzanie: ", "Wyłącznik czasowy: ", "Podwójne stuknięcie: ",
            "Wł", "Wył", "Koniec wideo", "Koniec",
            "Wyłącznik czasowy", "Wyłącz timer", "Po zakończeniu wideo",
            "Powtarzanie włączone", "Powtarzanie wyłączone",
            "Timer wyłączony", "Pauza po zakończeniu wideo", "Pauza za %d min",
            "Timer: odtwarzanie wstrzymane", "Timer: koniec wideo, pauza",
            "Adres wideo niedostępny", "Rozpoczęto pobieranie", "Nie udało się pobrać",
            "Brak bezpośredniego linku", "Nie znaleziono odtwarzacza",
            "Klatka zapisana w Galerii", "Błąd zapisu klatki", "Link skopiowany",
            "Strumień wideo", "Ta strona przesyła strumień (HLS/MSE), więc wbudowany menedżer nie może go zapisać bezpośrednio.\n\nWłącz zewnętrzny menedżer w ustawieniach SBrowserX lub udostępnij link (1DM+, Seal, YTDLnis).",
            "Zewnętrzny odtwarzacz", "Ta strona używa chronionego strumienia (MSE/blob), więc bezpośrednie odtwarzanie nie jest dostępne.\n\nMożesz skopiować link lub otworzyć go w innej aplikacji.",
            "Kopiuj", "Udostępnij", "Otwórz", "Anuluj",
            "Wyślij do menedżera (Seal / 1DM+)", "Otwórz w zewnętrznym odtwarzaczu", "Otwórz w innej aplikacji",
            "Zapamiętaj jasność wideo", "Zachowaj ostatni poziom jasności w pełnoekranowym odtwarzaczu");

        put(c, "tr",
            "2x hız için basılı tut", "Tam ekranda 2.0x hız için basılı tutun", "Çift dokunuşla sarma",
            "sn", "sn", "dk", "dk", "dakika",
            "Videoyu indir", "Harici oynatıcıda aç", "Kare yakala",
            "Tekrarla: ", "Uyku zamanlayıcı: ", "Çift dokunuş: ",
            "Açık", "Kapalı", "Video sonu", "Son",
            "Uyku zamanlayıcı", "Zamanlayıcıyı kapat", "Video bitince",
            "Video tekrarı açık", "Video tekrarı kapalı",
            "Zamanlayıcı kapatıldı", "Video bitince duraklatılacak", "%d dk sonra duraklatılacak",
            "Zamanlayıcı: oynatma duraklatıldı", "Zamanlayıcı: video bitti, duraklatıldı",
            "Video bağlantısı yok", "İndirme başlatıldı", "İndirme başarısız",
            "Doğrudan video bağlantısı yok", "Harici oynatıcı bulunamadı",
            "Kare Galeriye kaydedildi", "Kare yakalanamadı", "Bağlantı kopyalandı",
            "Akış videosu", "Bu site videoyu akış (HLS/MSE) olarak yayınlıyor, doğrudan indirilemez.\n\nSBrowserX ayarlarından harici indiriciyi açın veya bağlantıyı paylaşın (1DM+, Seal, YTDLnis).",
            "Harici oynatıcı", "Bu site korumalı akış (MSE/blob) kullanıyor, harici oynatıcıya doğrudan aktarılamaz.\n\nBağlantıyı kopyalayabilir veya başka bir uygulamada açabilirsiniz.",
            "Kopyala", "Paylaş", "Aç", "İptal",
            "İndiriciye gönder (Seal / 1DM+)", "Harici oynatıcıda aç", "Başka uygulamada aç",
            "Video parlaklığını hatırla", "Tam ekran video oynatıcıda son parlaklık seviyesini koru");

        put(c, "ar",
            "اضغط مطولاً لسرعة 2x", "اضغط مطولاً في وضع ملء الشاشة للتسريع إلى 2.0x", "خطوة التقديم بالنقر المزدوج",
            "ث", "ثانية", "د", "دقيقة", "دقيقة",
            "تنزيل الفيديو", "فتح في مشغل خارجي", "التقاط لقطة",
            "تكرار الفيديو: ", "مؤقت النوم: ", "النقر المزدوج: ",
            "تشغيل", "إيقاف", "نهاية الفيديو", "النهاية",
            "مؤقت النوم", "إيقاف المؤقت", "عند انتهاء الفيديو",
            "تم تفعيل التكرار", "تم إيقاف التكرار",
            "تم إيقاف مؤقت النوم", "سيتوقف عند انتهاء الفيديو", "إيقاف بعد %d د",
            "مؤقت النوم: تم إيقاف التشغيل", "مؤقت النوم: انتهى الفيديو، تم الإيقاف",
            "رابط الفيديو غير متاح", "بدأ تنزيل الفيديو", "فشل تنزيل الفيديو",
            "الرابط المباشر غير متاح", "لم يتم العثور على مشغل خارجي",
            "تم حفظ اللقطة في المعرض", "فشل التقاط اللقطة", "تم نسخ الرابط",
            "فيديو بث مباشر", "هذا الموقع يبث الفيديو (HLS/MSE) ولا يمكن تنزيله مباشرة.\n\nفعّل أداة تنزيل خارجية من إعدادات SBrowserX أو شارك الرابط (1DM+, Seal, YTDLnis).",
            "مشغل خارجي", "هذا الموقع يستخدم بثاً محمياً (MSE/blob)، لذلك لا يمكن التشغيل المباشر في مشغل خارجي.\n\nيمكنك نسخ الرابط أو فتحه في تطبيق آخر.",
            "نسخ", "مشاركة", "فتح", "إلغاء",
            "إرسال إلى أداة التنزيل", "فتح في مشغل خارجي", "فتح في تطبيق آخر",
            "تذكر سطوع الفيديو", "الاحتفاظ بآخر مستوى سطوع في مشغل الفيديو بملء الشاشة");

        put(c, "fa",
            "نگه‌داشتن برای سرعت 2x", "در حالت تمام‌صفحه برای سرعت 2.0x انگشت را نگه دارید", "گام جابه‌جایی با دو ضربه",
            "ث", "ثانیه", "د", "دقیقه", "دقیقه",
            "دانلود ویدیو", "باز کردن در پخش‌کننده خارجی", "ثبت تصویر از فریم",
            "تکرار ویدیو: ", "تایمر خواب: ", "دو ضربه: ",
            "روشن", "خاموش", "پایان ویدیو", "پایان",
            "تایمر خواب", "خاموش کردن تایمر", "در پایان ویدیو",
            "تکرار ویدیو روشن شد", "تکرار ویدیو خاموش شد",
            "تایمر خواب خاموش شد", "توقف در پایان ویدیو", "توقف پس از %d دقیقه",
            "تایمر خواب: پخش متوقف شد", "تایمر خواب: ویدیو تمام شد، متوقف شد",
            "لینک ویدیو در دسترس نیست", "دانلود ویدیو آغاز شد", "دانلود ویدیو ناموفق بود",
            "لینک مستقیم ویدیو در دسترس نیست", "پخش‌کننده خارجی پیدا نشد",
            "فریم در گالری ذخیره شد", "ثبت فریم ناموفق بود", "لینک کپی شد",
            "ویدیوی استریم", "این سایت ویدیو را به‌صورت استریم (HLS/MSE) پخش می‌کند و دانلود مستقیم ممکن نیست.\n\nدانلود منیجر خارجی را در تنظیمات SBrowserX فعال کنید یا لینک را به اشتراک بگذارید (1DM+, Seal, YTDLnis).",
            "پخش‌کننده خارجی", "این سایت از استریم محافظت‌شده (MSE/blob) استفاده می‌کند و ارسال مستقیم به پخش‌کننده خارجی ممکن نیست.\n\nمی‌توانید لینک را کپی کنید یا در برنامه دیگری باز کنید.",
            "کپی", "اشتراک", "باز کردن", "لغو",
            "ارسال به دانلود منیجر", "باز کردن در پخش‌کننده خارجی", "باز کردن در برنامه دیگر",
            "به خاطر سپردن روشنایی ویدیو", "حفظ آخرین سطح روشنایی در پخش‌کننده تمام‌صفحه");

        put(c, "hi",
            "2x गति के लिए दबाए रखें", "फ़ुलस्क्रीन में 2.0x गति के लिए दबाए रखें", "डबल-टैप स्किप समय",
            "से", "सेकंड", "मि", "मिनट", "मिनट",
            "वीडियो डाउनलोड करें", "बाहरी प्लेयर में खोलें", "फ़्रेम कैप्चर करें",
            "लूप वीडियो: ", "स्लीप टाइमर: ", "डबल-टैप: ",
            "चालू", "बंद", "वीडियो का अंत", "अंत",
            "स्लीप टाइमर", "टाइमर बंद करें", "वीडियो समाप्त होने पर",
            "वीडियो लूप चालू", "वीडियो लूप बंद",
            "स्लीप टाइमर बंद", "वीडियो समाप्त होने पर रुकेगा", "%d मिनट में रुकेगा",
            "स्लीप टाइमर: प्लेबैक रोका गया", "स्लीप टाइमर: वीडियो समाप्त, रोका गया",
            "वीडियो URL उपलब्ध नहीं", "डाउनलोड शुरू हुआ", "डाउनलोड विफल रहा",
            "सीधा वीडियो लिंक उपलब्ध नहीं", "कोई बाहरी प्लेयर नहीं मिला",
            "फ़्रेम गैलरी में सहेजा गया", "फ़्रेम कैप्चर विफल", "लिंक कॉपी किया गया",
            "स्ट्रीम वीडियो", "यह साइट स्ट्रीम (HLS/MSE) भेजती है, इसलिए सीधे डाउनलोड नहीं हो सकता।\n\nSBrowserX सेटिंग्स में बाहरी डाउनलोडर चालू करें या लिंक शेयर करें (1DM+, Seal, YTDLnis)।",
            "बाहरी प्लेयर", "यह साइट सुरक्षित स्ट्रीम (MSE/blob) उपयोग करती है, बाहरी प्लेयर में सीधे चलाना उपलब्ध नहीं है।\n\nआप लिंक कॉपी कर सकते हैं या किसी अन्य ऐप में खोल सकते हैं।",
            "कॉपी करें", "शेयर करें", "खोलें", "रद्द करें",
            "डाउनलोडर में भेजें (Seal / 1DM+)", "बाहरी प्लेयर में खोलें", "अन्य ऐप में खोलें",
            "वीडियो ब्राइटनेस याद रखें", "फ़ुलस्क्रीन वीडियो प्लेयर में अंतिम ब्राइटनेस स्तर सहेजें");

        put(c, "zh",
            "长按 2x 倍速播放", "在全屏播放器中长按以 2.0x 速度播放", "双击快进/快退步长",
            "秒", "秒", "分", "分钟", "分钟",
            "下载视频", "在外部播放器中打开", "截取当前画面",
            "循环播放：", "定时关闭：", "双击步长：",
            "开", "关", "本视频结束", "结尾",
            "定时关闭", "关闭定时", "当前视频结束后",
            "已开启循环播放", "已关闭循环播放",
            "已关闭定时", "将在当前视频结束后暂停", "将在 %d 分钟后暂停",
            "定时关闭：已暂停播放", "定时关闭：视频已结束并暂停",
            "无法获取视频链接", "已开始下载视频", "下载视频失败",
            "无法获取直链", "未找到外部播放器",
            "画面已保存到相册", "截图失败", "链接已复制",
            "流媒体视频", "该网站使用流媒体 (HLS/MSE)，内置下载器无法直接保存。\n\n请在 SBrowserX 设置中开启外部下载器，或分享链接至第三方下载工具 (1DM+, Seal, YTDLnis)。",
            "外部播放器", "该网站使用受保护流媒体 (MSE/blob)，无法直接传给外部播放器。\n\n您可以复制链接或在其它应用中打开。",
            "复制", "分享", "打开", "取消",
            "发送到下载器 (Seal / 1DM+)", "在外部播放器中打开", "在其它应用中打开",
            "记住视频亮度", "在全屏视频播放器中保留上次设置的亮度");

        put(c, "ja",
            "長押しで 2x 再生", "全画面再生中に長押しで 2.0x 速再生", "ダブルタップのシーク幅",
            "秒", "秒", "分", "分", "分",
            "動画をダウンロード", "外部プレイヤーで開く", "フレームを保存",
            "ループ再生: ", "スリープタイマー: ", "ダブルタップ: ",
            "オン", "オフ", "動画の終了時", "終了",
            "スリープタイマー", "タイマーをオフ", "動画の終了時",
            "ループ再生をオンにしました", "ループ再生をオフにしました",
            "タイマーをオフにしました", "動画の終了時に一時停止します", "%d 分後に一時停止します",
            "タイマー: 再生を一時停止しました", "タイマー: 動画終了のため一時停止",
            "動画URLを取得できません", "ダウンロードを開始しました", "ダウンロードに失敗しました",
            "直接リンクを取得できません", "外部プレイヤーが見つかりません",
            "ギャラリーに保存しました", "フレームの保存に失敗しました", "リンクをコピーしました",
            "ストリーミング動画", "このサイトはストリーム配信 (HLS/MSE) のため直接保存できません。\n\nSBrowserX設定で外部ダウンローダーを有効にするか、リンクを共有してください (1DM+, Seal, YTDLnis)。",
            "外部プレイヤー", "このサイトは保護されたストリーム (MSE/blob) のため、外部プレイヤーへ直接渡せません。\n\nリンクをコピーするか、別のアプリで開いてください。",
            "コピー", "共有", "開く", "キャンセル",
            "ダウンローダーに送る (Seal / 1DM+)", "外部プレイヤーで開く", "別のアプリで開く",
            "動画の明るさを記憶", "全画面動画プレーヤーで最後に設定した明るさを保持");

        put(c, "ko",
            "길게 눌러 2x 배속", "전체 화면에서 길게 눌러 2.0x 배속 재생", "두 번 탭 탐색 간격",
            "초", "초", "분", "분", "분",
            "동영상 다운로드", "외부 플레이어에서 열기", "화면 캡처",
            "반복 재생: ", "취침 타이머: ", "두 번 탭: ",
            "켜짐", "꺼짐", "동영상 종료 시", "종료",
            "취침 타이머", "타이머 끄기", "현재 동영상 종료 시",
            "반복 재생 켜짐", "반복 재생 꺼짐",
            "취침 타이머 꺼짐", "동영상 종료 시 일시정지됩니다", "%d분 후 일시정지됩니다",
            "취침 타이머: 재생 일시정지됨", "취침 타이머: 동영상 종료, 일시정지됨",
            "동영상 URL을 찾을 수 없습니다", "다운로드 시작됨", "다운로드 실패",
            "직접 링크를 찾을 수 없습니다", "외부 플레이어를 찾을 수 없습니다",
            "갤러리에 저장되었습니다", "프레임 캡처 실패", "링크가 복사되었습니다",
            "스트리밍 동영상", "이 사이트는 스트리밍(HLS/MSE)을 사용하여 직접 다운로드할 수 없습니다.\n\nSBrowserX 설정에서 외부 다운로더를 켜거나 링크를 공유하세요 (1DM+, Seal, YTDLnis).",
            "외부 플레이어", "이 사이트는 보호된 스트림(MSE/blob)을 사용하여 외부 플레이어로 직접 전달할 수 없습니다.\n\n링크를 복사하거나 다른 앱에서 열 수 있습니다.",
            "복사", "공유", "열기", "취소",
            "다운로더로 보내기 (Seal / 1DM+)", "외부 플레이어에서 열기", "다른 앱에서 열기",
            "동영상 밝기 기억", "전체 화면 동영상 플레이어에서 마지막 밝기 수준 유지");

        put(c, "id",
            "Tahan untuk kecepatan 2x", "Tekan lama di layar penuh untuk kecepatan 2.0x", "Langkah lompat ketuk ganda",
            "d", "dtk", "m", "mnt", "menit",
            "Unduh video", "Buka di pemutar eksternal", "Tangkap bingkai",
            "Ulangi video: ", "Timer tidur: ", "Ketuk ganda: ",
            "Aktif", "Mati", "Akhir video", "Akhir",
            "Timer tidur", "Matikan timer", "Akhir video",
            "Pengulangan aktif", "Pengulangan mati",
            "Timer tidur dimatikan", "Jeda di akhir video saat ini", "Jeda dalam %d mnt",
            "Timer tidur: pemutaran dijeda", "Timer tidur: video selesai, dijeda",
            "URL video tidak tersedia", "Unduhan dimulai", "Gagal mengunduh video",
            "Tautan langsung tidak tersedia", "Pemutar eksternal tidak ditemukan",
            "Bingkai disimpan ke Galeri", "Gagal menangkap bingkai", "Tautan disalin",
            "Video streaming", "Situs ini menggunakan streaming (HLS/MSE), sehingga tidak bisa diunduh langsung.\n\nAktifkan pengunduh eksternal di pengaturan SBrowserX atau bagikan tautan (1DM+, Seal, YTDLnis).",
            "Pemutar eksternal", "Situs ini menggunakan aliran terproteksi (MSE/blob), sehingga pemutaran langsung di pemutar eksternal tidak tersedia.\n\nAnda bisa menyalin tautan atau membukanya di aplikasi lain.",
            "Salin", "Bagikan", "Buka", "Batal",
            "Kirim ke pengunduh (Seal / 1DM+)", "Buka di pemutar eksternal", "Buka di aplikasi lain",
            "Ingat kecerahan video", "Simpan tingkat kecerahan terakhir di pemutar video layar penuh");

        put(c, "vi",
            "Nhấn giữ để tua tốc độ 2x", "Nhấn giữ ở toàn màn hình để phát tốc độ 2.0x", "Bước tua khi chạm đúp",
            "g", "giây", "p", "phút", "phút",
            "Tải video", "Mở bằng trình phát ngoài", "Chụp khung hình",
            "Lặp lại video: ", "Hẹn giờ tắt: ", "Chạm đúp: ",
            "Bật", "Tắt", "Hết video", "Hết",
            "Hẹn giờ tắt", "Tắt hẹn giờ", "Khi hết video",
            "Đã bật lặp lại", "Đã tắt lặp lại",
            "Đã tắt hẹn giờ", "Tạm dừng khi hết video này", "Tạm dừng sau %d phút",
            "Hẹn giờ: đã tạm dừng phát", "Hẹn giờ: hết video, đã tạm dừng",
            "Không có liên kết video", "Đã bắt đầu tải video", "Tải video thất bại",
            "Không có liên kết trực tiếp", "Không tìm thấy trình phát ngoài",
            "Đã lưu khung hình vào Thư viện", "Chụp khung hình thất bại", "Đã sao chép liên kết",
            "Video phát trực tuyến", "Trang này phát luồng (HLS/MSE) nên trình tải mặc định không thể lưu trực tiếp.\n\nHãy bật trình tải ngoài trong cài đặt SBrowserX hoặc chia sẻ liên kết (1DM+, Seal, YTDLnis).",
            "Trình phát ngoài", "Trang này dùng luồng bảo vệ (MSE/blob) nên không thể chuyển trực tiếp sang trình phát ngoài.\n\nBạn có thể sao chép liên kết hoặc mở trong ứng dụng khác.",
            "Sao chép", "Chia sẻ", "Mở", "Hủy",
            "Gửi tới trình tải (Seal / 1DM+)", "Mở bằng trình phát ngoài", "Mở trong ứng dụng khác",
            "Nhớ độ sáng video", "Giữ mức độ sáng gần nhất trong trình phát video toàn màn hình");

        put(c, "nl",
            "Ingedrukt houden voor 2x snelheid", "Houd ingedrukt in volledig scherm voor 2.0x snelheid", "Dubbeltik-sprong",
            "s", "sec", "m", "min", "minuten",
            "Video downloaden", "Openen in externe speler", "Frame vastleggen",
            "Herhalen: ", "Slaaptimer: ", "Dubbeltik: ",
            "Aan", "Uit", "Einde video", "Einde",
            "Slaaptimer", "Timer uitschakelen", "Aan het einde van de video",
            "Herhalen ingeschakeld", "Herhalen uitgeschakeld",
            "Slaaptimer uitgeschakeld", "Pauzeert aan het einde van de video", "Pauzeert over %d min",
            "Slaaptimer: afspelen gepauzeerd", "Slaaptimer: video afgelopen, gepauzeerd",
            "Video-URL niet beschikbaar", "Download gestart", "Downloaden mislukt",
            "Directe videolink niet beschikbaar", "Geen externe speler gevonden",
            "Frame opgeslagen in Galerij", "Frame vastleggen mislukt", "Link gekopieerd",
            "Streamingvideo", "Deze site streamt video (HLS/MSE) en kan niet direct worden opgeslagen.\n\nSchakel een externe downloader in bij SBrowserX-instellingen of deel de link (1DM+, Seal, YTDLnis).",
            "Externe speler", "Deze site gebruikt een beveiligde stream (MSE/blob), dus direct afspelen in een externe speler is niet mogelijk.\n\nJe kunt de link kopiëren of openen in een andere app.",
            "Kopiëren", "Delen", "Openen", "Annuleren",
            "Verzenden naar downloader (Seal / 1DM+)", "Openen in externe speler", "Openen in andere app",
            "Videohelderheid onthouden", "Laatst ingestelde helderheid in volledig scherm onthouden");

        put(c, "sw",
            "Shikilia kwa kasi ya 2x", "Bonyeza na ushikilie skrini nzima kwa kasi ya 2.0x", "Hatua ya kugonga mara mbili",
            "s", "sek", "d", "dak", "dakika",
            "Pakua video", "Fungua kwenye kichezaji cha nje", "Piga picha ya fremu",
            "Rudia video: ", "Kipima muda: ", "Gonga mara mbili: ",
            "Washa", "Zima", "Mwisho wa video", "Mwisho",
            "Kipima muda", "Zima kipima muda", "Mwisho wa video",
            "Urudiaji umewashwa", "Urudiaji umezimwa",
            "Kipima muda kimezimwa", "Itasimama mwisho wa video hii", "Itasimama baada ya dak %d",
            "Kipima muda: video imesimamishwa", "Kipima muda: video imeisha, imesimama",
            "Kiungo cha video hakipatikani", "Upakuaji umeanza", "Imeshindwa kupakua video",
            "Kiungo cha moja kwa moja hakipatikani", "Hakuna kichezaji cha nje",
            "Fremu imehifadhiwa kwenye Matunzio", "Imeshindwa kupiga fremu", "Kiungo kimenakiliwa",
            "Video ya mtiririko", "Tovuti hii inatumia mtiririko (HLS/MSE), hivyo haiwezi kupakuliwa moja kwa moja.\n\nWasha kipakuaji cha nje katika mipangilio ya SBrowserX au shiriki kiungo (1DM+, Seal, YTDLnis).",
            "Kichezaji cha nje", "Tovuti hii inatumia mtiririko uliohifadhiwa (MSE/blob), hivyo uchezaji wa moja kwa moja haupatikani.\n\nUnaweza kunakili kiungo au kufungua katika programu nyingine.",
            "Nakili", "Shiriki", "Fungua", "Ghairi",
            "Tuma kwa kipakuaji (Seal / 1DM+)", "Fungua kwenye kichezaji cha nje", "Fungua katika programu nyingine",
            "Kumbuka mwangaza wa video", "Hifadhi kiwango cha mwisho cha mwangaza kwenye kichezaji cha video");

        sCatalog = c;
        return c;
    }

    static String get(String key) {
        Map<String, Map<String, String>> cat = getCatalog();
        String lang = Locale.getDefault().getLanguage().toLowerCase(Locale.ROOT);
        Map<String, String> langMap = cat.get(lang);
        if (langMap != null) {
            String v = langMap.get(key);
            if (v != null && !v.isEmpty()) return v;
        }
        Map<String, String> enMap = cat.get("en");
        if (enMap != null) {
            String v = enMap.get(key);
            if (v != null) return v;
        }
        return key;
    }

    static String format(String key, Object... args) {
        try {
            return String.format(Locale.getDefault(), get(key), args);
        } catch (Throwable ignored) {
            return get(key);
        }
    }

    static String getPillTimeoutTitle() {
        String lang = Locale.getDefault().getLanguage().toLowerCase(Locale.ROOT);
        if ("ru".equals(lang)) return "Время отображения панели";
        if ("uk".equals(lang)) return "Час відображення панелі";
        return "Video Assistant display duration";
    }

    static String getPillTimeoutWhileVisible() {
        String lang = Locale.getDefault().getLanguage().toLowerCase(Locale.ROOT);
        if ("ru".equals(lang)) return "Пока видео на экране";
        if ("uk".equals(lang)) return "Поки відео на екрані";
        return "While video is on screen";
    }

    static String getPillTimeoutSummary(int sec) {
        if (sec == 0) return getPillTimeoutWhileVisible();
        return sec + " " + get(SEC_UNIT);
    }

    static String getExperimentalPipTitle() {
        String lang = Locale.getDefault().getLanguage().toLowerCase(Locale.ROOT);
        if ("ru".equals(lang)) return "Экспериментальный режим PiP";
        if ("uk".equals(lang)) return "Експериментальний режим PiP";
        return "Experimental PiP mode";
    }

    static String getExperimentalPipSummary() {
        String lang = Locale.getDefault().getLanguage().toLowerCase(Locale.ROOT);
        if ("ru".equals(lang)) return "Воспроизведение видео в режиме PiP для сайтов без поддержки";
        if ("uk".equals(lang)) return "Відтворення відео в режимі PiP для сайтів без підтримки";
        return "Enable PiP video playback for unsupported sites";
    }

    static String getPipIgnoreAudioFocusTitle() {
        String lang = SBrowserXStrings.getAppLang();
        switch (lang) {
            case "ru": return "Не ставить PiP на паузу при звуке из других приложений";
            case "uk": return "Не ставити PiP на паузу при звуці з інших додатків";
            case "es": return "Seguir reproduciendo PiP con otras apps";
            case "pt": return "Manter vídeo PiP reproduzindo com outros apps";
            case "de": return "PiP bei Ton aus anderen Apps weiter abspielen";
            case "fr": return "Continuer la lecture PiP avec d'autres applis";
            case "it": return "Continua riproduzione PiP con altre app";
            case "pl": return "Odtwarzaj PiP mimo dźwięku z innych aplikacji";
            case "tr": return "Diğer uygulamalarda PiP oynatmayı sürdür";
            case "ar": return "استمرار تشغيل PiP مع التطبيقات الأخرى";
            case "fa": return "ادامه پخش PiP همراه با سایر برنامه‌ها";
            case "hi": return "अन्य ऐप्स के साथ PiP वीडियो चलाते रहें";
            case "zh": return "允许画中画与其他应用同时播放";
            case "ja": return "他のアプリ再生中も PiP を継続";
            case "ko": return "다른 앱 재생 중에도 PiP 계속 재생";
            case "id": return "Tetap putar video PiP bersama aplikasi lain";
            case "vi": return "Tiếp tục phát video PiP cùng ứng dụng khác";
            case "nl": return "PiP-video blijven afspelen bij andere apps";
            case "sw": return "Endelea kucheza video ya PiP na programu nyingine";
            default: return "Allow PiP video to keep playing with other apps";
        }
    }

    static String getPipIgnoreAudioFocusSummary() {
        String lang = SBrowserXStrings.getAppLang();
        switch (lang) {
            case "ru": return "Видео в мини-окне продолжит играть, даже если другое приложение запустит аудио или видео";
            case "uk": return "Відео у міні-вікні продовжить грати, навіть якщо інший додаток запустить аудіо чи відео";
            case "es": return "Mantiene el vídeo PiP activo incluso si otra app toma el foco de audio";
            case "pt": return "Mantém o vídeo em PiP tocando mesmo quando outro app usa o áudio";
            case "de": return "Spielt das PiP-Video weiter, auch wenn eine andere App den Audiofokus übernimmt";
            case "fr": return "Laisse la vidéo PiP jouer même lorsqu'une autre application prend le focus audio";
            case "it": return "Mantiene il video PiP in riproduzione anche quando un'altra app usa l'audio";
            case "pl": return "Utrzymuje odtwarzanie wideo PiP, nawet gdy inna aplikacja przejmie dźwięk";
            case "tr": return "Başka bir uygulama ses odağı alsa bile PiP videosunu oynatmaya devam eder";
            case "ar": return "يبقي فيديو PiP قيد التشغيل حتى عند تشغيل صوت من تطبيق آخر";
            case "fa": return "پخش ویدیو در پنجره کوچک را حتی هنگام پخش صدا از برنامه دیگر ادامه می‌دهد";
            case "hi": return "किसी अन्य ऐप द्वारा ऑडियो लेने पर भी PiP वीडियो चालू रखें";
            case "zh": return "即使其他应用占用音频焦点，也保持画中画视频继续播放";
            case "ja": return "他のアプリが音声を再生しても PiP 動画を停止しません";
            case "ko": return "다른 앱이 오디오 포커스를 가져가도 PiP 동영상을 계속 재생합니다";
            case "id": return "Tetap memutar video PiP meski aplikasi lain mengambil fokus audio";
            case "vi": return "Giữ video PiP tiếp tục phát ngay cả khi ứng dụng khác phát âm thanh";
            case "nl": return "Houdt PiP-video spelend, ook als een andere app de audiofocus overneemt";
            case "sw": return "Huendeleza video ya PiP ikicheza hata programu nyingine ikitumia sauti";
            default: return "Keep PiP video playing even when another app takes audio focus";
        }
    }

    static String getMuteLabel() {
        String lang = SBrowserXStrings.getAppLang();
        switch (lang) {
            case "ru": return "Выключить звук";
            case "uk": return "Вимкнути звук";
            case "es": return "Silenciar";
            case "pt": return "Silenciar";
            case "de": return "Stumm";
            case "fr": return "Muet";
            case "it": return "Muto";
            case "pl": return "Wycisz";
            case "tr": return "Sessiz";
            case "ar": return "كتم الصوت";
            case "fa": return "بی‌صدا";
            case "hi": return "म्यूट";
            case "zh": return "静音";
            case "ja": return "ミュート";
            case "ko": return "음소거";
            case "id": return "Bisukan";
            case "vi": return "Tắt tiếng";
            case "nl": return "Dempen";
            case "sw": return "Nyamazisha";
            default: return "Mute";
        }
    }

    static String getMuteToast(boolean muted) {
        String lang = SBrowserXStrings.getAppLang();
        switch (lang) {
            case "ru": return muted ? "Звук выключен" : "Звук включён";
            case "uk": return muted ? "Звук вимкнено" : "Звук увімкнено";
            case "es": return muted ? "Silenciado" : "Con sonido";
            case "pt": return muted ? "Sem som" : "Com som";
            case "de": return muted ? "Stummgeschaltet" : "Ton an";
            case "fr": return muted ? "Son coupé" : "Son activé";
            case "it": return muted ? "Audio disattivato" : "Audio attivato";
            case "pl": return muted ? "Wyciszono" : "Dźwięk włączony";
            case "tr": return muted ? "Sesi kapatıldı" : "Sesi açıldı";
            case "ar": return muted ? "تم كتم الصوت" : "تم تشغيل الصوت";
            case "fa": return muted ? "بی‌صدا شد" : "صدا وصل شد";
            case "hi": return muted ? "म्यूट किया गया" : "अनम्यूट किया गया";
            case "zh": return muted ? "已静音" : "已取消静音";
            case "ja": return muted ? "ミュート" : "ミュート解除";
            case "ko": return muted ? "음소거됨" : "음소거 해제됨";
            case "id": return muted ? "Dibisukan" : "Suara aktif";
            case "vi": return muted ? "Đã tắt tiếng" : "Đã bật tiếng";
            case "nl": return muted ? "Gedempt" : "Geluid aan";
            case "sw": return muted ? "Imenyamazishwa" : "Sauti imewashwa";
            default: return muted ? "Muted" : "Unmuted";
        }
    }

}
