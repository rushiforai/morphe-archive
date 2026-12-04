package dev.vortexnode.sbrowserx.extension;

/**
 * Localized changelog, collapsible version history & first-install welcome strings for SBrowserX (20 languages).
 */
public final class SBrowserXChangelogLocales {
    private SBrowserXChangelogLocales() {}

    public static String getHistoryTitle(String lang) {
        if (lang == null) lang = "en";
        switch (lang) {
            case "ru": return "История предыдущих версий (нажмите, чтобы раскрыть)";
            case "uk": return "Історія попередніх версій (натисніть, щоб розгорнути)";
            case "es": return "Historial de versiones anteriores (toca para desplegar)";
            case "pt": return "Histórico de versões anteriores (toque para expandir)";
            case "de": return "Verlauf früherer Versionen (zum Aufklappen tippen)";
            case "fr": return "Historique des versions précédentes (appuyer pour déplier)";
            case "it": return "Cronologia versioni precedenti (tocca per espandere)";
            case "pl": return "Historia poprzednich wersji (dotknij, aby rozwinąć)";
            case "tr": return "Önceki sürümlerin geçmişi (genişletmek için dokunun)";
            case "ar": return "سجل الإصدارات السابقة (اضغط للتوسيع)";
            case "fa": return "تاریخچه نسخه‌های قبلی (برای باز شدن ضربه بزنید)";
            case "hi": return "पिछले संस्करणों का इतिहास (खोलने के लिए टैप करें)";
            case "zh": return "历史版本记录（点击展开）";
            case "ja": return "過去のバージョン履歴（タップで展開）";
            case "ko": return "이전 버전 기록 (탭하여 펼치기)";
            case "id": return "Riwayat versi sebelumnya (ketuk untuk membuka)";
            case "vi": return "Lịch sử các phiên bản trước (chạm để mở rộng)";
            case "nl": return "Geschiedenis van eerdere versies (tik om uit te klappen)";
            case "sw": return "Historia ya matoleo yaliyopita (gusa kufungua)";
            default: return "Previous versions (tap to expand)";
        }
    }

    public static String[][] getHistory(String lang) {
        if ("ru".equals(lang)) {
            return new String[][] {
                {
                    "v1.4.5",
                    "Стартовая страница, погода, обои Samsung и стабильность расширений",
                    "• Верхняя поисковая строка в стандартном макете, живое переключение на стоковую стартовую Samsung и выбор «Обои и цвета Samsung».\n• Почасовой и дневной прогноз в крупном виджете погоды.\n• Исправлен краш при фоновом обновлении расширений, возвращён блюр статус-бара и улучшено светлое стекло.\n• Закрыты issues: #16, #18, #19, #23."
                },
                {
                    "v1.4.4",
                    "Нативный тёмный режим Chromium, ярлыки в адресной строке и One UI 8",
                    "• Нативный тёмный режим Chromium Blink CIELAB без тонированного шейдера Samsung (VAX) и вуали NightDim + чистый AMOLED #000000.\n• Встроена защита иконок и логотипов прямо в патч тёмного режима.\n• Добавлены ярлыки стартовой в адресной строке (выкл по умолчанию) и опциональный патч Dark Mode: Auto High Contrast.\n• Нативные тумблеры One UI 8, исправленные ползунки и новая логика бирюзовых точек.\n• Закрыты issues: #12, #14, #16, #17, #20."
                },
                {
                    "v1.4.3",
                    "Режим чтения в Custom Tabs и умный блюр",
                    "• Полноценный режим чтения во встроенных вкладках (Telegram, WhatsApp, Discord, Gmail и др.) с матовой панелью One UI.\n• Мгновенный запуск с чистой стартовой страницы без мигания прошлого сайта.\n• Двухстрочные подписи ярлыков и автоматический плотный фон меню «...» на устройствах без аппаратного размытия."
                },
                {
                    "v1.4.2",
                    "Ручной переключатель темы сайтов и стабильность стартовой",
                    "• Исправлено мгновенное переключение «Светлый/Тёмный» из меню «...» и добавлена защита логотипов в тёмной теме.\n• Улучшена читаемость панели «Дополнения» и работа с фоном."
                },
                {
                    "v1.4.1",
                    "Нативная стартовая страница и 3 стиля погоды",
                    "• Полностью нативная стартовая страница без мигания с бесшовными обоями в компактном режиме.\n• 3 стиля виджета погоды Open-Meteo, живые ползунки размера плиток, отступа и прозрачности стекла."
                }
            };
        }
        if ("uk".equals(lang)) {
            return new String[][] {
                {
                    "v1.4.5",
                    "Стартова сторінка, погода, шпалери Samsung і стабільність розширень",
                    "• Рядок пошуку в стандартному макеті, перемикач на рідну стартову Samsung і «Шпалери та кольори Samsung».\n• Погодинний та денний прогноз у великому віджеті погоди.\n• Виправлено збій під час фонового оновлення розширень, повернуто розмиття статус-бара.\n• Закрито issues: #16, #18, #19, #23."
                },
                {
                    "v1.4.4",
                    "Нативний темний режим Chromium, ярлики в адресному рядку та One UI 8",
                    "• Нативний темний режим Chromium Blink CIELAB без шейдера Samsung (VAX) і NightDim + чистий AMOLED #000000.\n• Захист іконок вбудовано в основний патч темного режиму.\n• Ярлики в адресному рядку, опціональний патч Dark Mode: Auto High Contrast і системні перемикачі One UI 8.\n• Закрито issues: #12, #14, #16, #17, #20."
                },
                {
                    "v1.4.3",
                    "Режим читання в Custom Tabs і розумне розмиття",
                    "• Режим читання у вбудованих вкладках (Telegram, WhatsApp, Discord тощо) із панеллю One UI.\n• Миттєвий чистий старт, дворядкові назви ярликів та щільний фон меню без апаратного розмиття."
                },
                {
                    "v1.4.2",
                    "Перемикач теми сайтів і стабільність",
                    "• Миттєве перемикання «Світлий/Темний» у меню «...» та захист іконок у темній темі."
                },
                {
                    "v1.4.1",
                    "Нативна стартова сторінка і 3 стилі погоди",
                    "• Повністю нативна стартова без спалахів, 3 стилі погоди Open-Meteo та живі повзунки налаштування."
                }
            };
        }
        return new String[][] {
            {
                "v1.4.5",
                "Start Page, weather forecast, Samsung wallpapers & extension stability",
                "• Restored top search bar in standard layout, live toggle to stock Samsung Start Page and Samsung Wallpapers & Colors source.\n• Hourly & daily forecast in Hero weather widget.\n• Fixed background extension update crash, restored status bar blur and light glass readability.\n• Closed issues: #16, #18, #19, #23."
            },
            {
                "v1.4.4",
                "Native Chromium Dark Mode, Address Bar Shortcuts & One UI 8",
                "• Native Chromium Blink CIELAB dark mode without Samsung's VAX tint or NightDim veil + True #000000 AMOLED.\n• Built-in icon and logo protection merged directly into the dark mode patch.\n• Optional Start Page shortcuts in the address bar, standalone Dark Mode: Auto High Contrast patch, native One UI 8 switches, and reworked turquoise 'New' dots.\n• Closed issues: #12, #14, #16, #17, #20."
            },
            {
                "v1.4.3",
                "Custom Tabs Reader Mode & Smart Blur Fallback",
                "• Full Reader Mode inside in-app Custom Tabs (Telegram, WhatsApp, Discord, Gmail, etc.) with a One UI frosted-glass dock.\n• Instant Clean Start Page on cold launch, 2-line wrapping shortcut labels, and automatic solid menu fallback on devices without hardware window blur."
            },
            {
                "v1.4.2",
                "Live Site Theme Toggle & Extensions Polish",
                "• Instant Light/Dark switching from the ... menu, logo protection in Dark Mode, and improved Extensions popup contrast."
            },
            {
                "v1.4.1",
                "Native Start Page & 3 Weather Widget Styles",
                "• Full-native zero-flicker Start Page with edge-to-edge Compact Mode wallpapers, 3 Open-Meteo weather styles, and live tile/offset/glass sliders."
            }
        };
    }

    public static String[] get(String lang) {
        if (lang == null) lang = "en";
        switch (lang) {
            case "ru": return new String[] {
                "Что нового в SBrowserX",
                "★ Стартовая страница, виджет погоды и интерфейс",
                "Виджет погоды (One UI 8.5/9)\n• Обновлён дизайн карточки погоды: векторные иконки, компактный двухколоночный заголовок и новый переключатель «Динамический фон погоды» (по умолчанию выключен).\n\nСетка, отступы и адресная строка\n• Выровнена единая ширина карточки погоды, строки поиска и быстрых ссылок (4 и 5 колонок), оптимизирован верхний отступ и исправлен скачок ширины при открытии.\n• Исправлено размытие статус-бара в компактном режиме при вводе адреса и восстановлено отображение быстрых ссылок в адресной строке при выключенной истории поиска.",
                "Новые функции и настройки",
                "Принудительный режим чтения\n• Новая опция (по умолчанию выключена) делает иконку режима чтения доступной на любых страницах, включая форумы и блоги.\n\nЗакрытие последней вкладки на стартовую\n• Новая опция (по умолчанию выключена) открывает чистую стартовую страницу вместо выхода из браузера при нажатии [×] на единственной открытой веб-вкладке.\n\nИндивидуальный масштаб сайтов\n• Новая опция (по умолчанию выключена) запоминает ручной масштаб отдельно для каждого сайта, не меняя общий масштаб браузера, и автоматически сохраняет эти настройки в локальный и Google Drive бэкап.\n\nНастройки и индикаторы новинок\n• Все настройки (кроме внутренних параметров стартовой страницы) продублированы и в хабе SBrowserX, и в штатных разделах браузера. Бирюзовые точки отображаются сквозно на всех уровнях меню до переключения настройки, нажатия «Отметить всё просмотренным» или истечения заданного срока.",
                "Отработанные issues на GitHub",
                "• Issue #32 (Ошибка сборки в Morphe 2.10+): был запрошен фикс сбоя при применении патчей в новых версиях Morphe. Ошибка устранена, совместимость подтверждена. Issue закрывается.\n• Issue #25 (Режим чтения на всех страницах): было запрошено принудительное отображение кнопки режима чтения на любых сайтах и форумах. Добавлен переключатель для принудительного режима чтения. Issue закрывается.\n• Issue #35 (Возврат на стартовую при закрытии последней вкладки): было запрошено открытие стартовой страницы вместо закрытия браузера при нажатии [×] на единственной веб-вкладке. Добавлена соответствующая опция. Issue закрывается.\n• Issue #24 (Индивидуальный масштаб сайтов): в рамках запроса предложено запоминание масштаба отдельно для каждого сайта. Добавлен по-доменный масштаб с сохранением в локальный и Google Drive бэкап. Issue закрывается.",
                "От автора проекта",
                "SBrowserX разрабатывается и поддерживается полностью бесплатно, своими силами и в свободное время. Буду очень благодарен за понимание и терпение.\n\nЕсли вы нашли ошибку или хотите предложить новую функцию, лучше всего писать в Issues на GitHub. Спасибо, что пользуетесь SBrowserX и помогаете делать его лучше! 😊",
                "Спасибо, всё понятно",
                "↓ Пролистайте список до конца",
            };
            case "uk": return new String[] {
                "Що нового в SBrowserX",
                "★ Стартова сторінка, віджет погоди та інтерфейс",
                "• Оновлений дизайн картки погоди (One UI 8.5/9) з векторними іконками, двоколонковим заголовком і новим перемикачем «Динамічний фон погоди» (вимкнено за замовчуванням).\n• Вирівняна єдина ширина картки погоди, рядка пошуку та швидких посилань (4/5 колонок), оптимізовано верхній відступ.\n• Виправлено розмиття статус-бара в компактному режимі та відображення швидких посилань в адресному рядку при вимкненій історії пошуку.",
                "Нові функції та налаштування",
                "• Примусовий режим читання (вимкнено за замовчуванням): кнопка читання доступна на будь-яких сторінках, включно з форумами.\n• Закриття останньої вкладки на стартову (вимкнено за замовчуванням): натискання [×] на єдиній веб-вкладці відкриває стартову сторінку замість виходу.\n• Індивідуальний масштаб сайтів (вимкнено за замовчуванням): запам'ятовує ручний масштаб для кожного домену зі збереженням у локальний і Google Drive бекап.\n• Повне дублювання налаштувань між хабом і штатними розділами та наскрізні бірюзові точки на всіх рівнях меню.",
                "Вирішені issues на GitHub",
                "• Issue #32: запитано виправлення збою патчів у Morphe 2.10+. Сумісність відновлено. Issue закривається.\n• Issue #25: запитано примусовий режим читання на всіх сайтах. Додано відповідний перемикач. Issue закривається.\n• Issue #35: запитано повернення на стартову при закритті останньої веб-вкладки кнопкою [×]. Реалізовано опцію. Issue закривається.\n• Issue #24: у межах запиту запропоновано індивідуальний масштаб для кожного сайту. Реалізовано з бекапом. Issue закривається.",
                "Від автора проєкту",
                "SBrowserX розробляється безкоштовно у вільний час. Повідомляйте про помилки та ідеї в GitHub Issues. Дякую, що користуєтеся SBrowserX! 😊",
                "Дякую, все зрозуміло",
                "↓ Прогорніть список до кінця",
            };
            case "es": return new String[] {
                "Novedades en SBrowserX",
                "★ Página de inicio, widget de clima e interfaz",
                "• Nuevo diseño Hero del widget de clima (One UI 8.5/9) con iconos vectoriales, encabezado de 2 columnas y el interruptor «Fondo dinámico del clima» (desactivado por defecto).\n• Ancho unificado entre tarjeta de clima, barra de búsqueda y accesos rápidos (4/5 columnas) y margen superior optimizado.\n• Corregido el desenfoque de la barra de estado en modo compacto y los accesos en la barra de direcciones con el historial de búsqueda desactivado.",
                "Nuevas funciones y ajustes",
                "• Modo lectura forzado (desactivado por defecto): botón de lectura disponible en cualquier página, incluidos foros.\n• Cerrar última pestaña a Inicio (desactivado por defecto): pulsar [×] en la única pestaña web abre la Página de inicio en lugar de salir.\n• Zoom por sitio (desactivado por defecto): recuerda el zoom manual por dominio y lo guarda en copias locales y de Google Drive.\n• Duplicación completa de ajustes entre el hub y las secciones del navegador con puntos turquesa en todos los niveles.",
                "Issues resueltos en GitHub",
                "• Issue #32: se pidió corregir el fallo al aplicar parches en Morphe 2.10+. Corregido y verificado. Se cierra el issue.\n• Issue #25: se pidió modo lectura en todas las páginas. Opción añadida. Se cierra el issue.\n• Issue #35: se pidió abrir Inicio al cerrar la última pestaña web con [×]. Opción añadida. Se cierra el issue.\n• Issue #24: se propuso zoom por sitio guardado en copias de seguridad. Implementado. Se cierra el issue.",
                "Del desarrollador",
                "Desarrollo SBrowserX gratis en mi tiempo libre. Si encuentras un error o tienes una idea, escríbeme en GitHub Issues. ¡Gracias por usar SBrowserX! 😊",
                "Entendido, gracias",
                "↓ Desplázate hasta el final",
            };
            case "pt": return new String[] {
                "Novidades no SBrowserX",
                "★ Página inicial, widget de clima e interface",
                "• Novo visual Hero do widget de clima (One UI 8.5/9) com ícones vetoriais, cabeçalho em 2 colunas e opção «Fundo dinâmico do clima» (desativado por padrão).\n• Largura unificada para clima, barra de busca e atalhos (4/5 colunas) com margem superior otimizada.\n• Corrigido o desfoque da barra de status no modo compacto e os atalhos na barra de endereços com histórico desativado.",
                "Novos recursos e configurações",
                "• Modo leitura forçado (desativado por padrão): ícone de leitura disponível em qualquer página, incluindo fóruns.\n• Fechar última aba para Início (desativado por padrão): tocar em [×] na única aba web abre a Página inicial em vez de fechar o app.\n• Zoom por site (desativado por padrão): lembra o zoom manual por domínio e inclui no backup local e do Google Drive.\n• Espelhamento completo entre o hub e as seções nativas com pontos azul-petróleo em todos os níveis.",
                "Issues resolvidos no GitHub",
                "• Issue #32: solicitada correção de falha no Morphe 2.10+. Corrigido e verificado. Issue fechado.\n• Issue #25: solicitado modo leitura em todas as páginas. Opção adicionada. Issue fechado.\n• Issue #35: solicitado abrir Início ao fechar a última aba com [×]. Opção adicionada. Issue fechado.\n• Issue #24: proposto zoom por site salvo em backup. Implementado. Issue fechado.",
                "Do desenvolvedor",
                "O SBrowserX é desenvolvido gratuitamente no meu tempo livre. Reporte bugs ou ideias no GitHub Issues. Obrigado por usar o SBrowserX! 😊",
                "Entendi, obrigado",
                "↓ Role até o final",
            };
            case "de": return new String[] {
                "Neu in SBrowserX",
                "★ Startseite, Wetter-Widget & Oberfläche",
                "• Neues Hero-Wetter-Widget (One UI 8.5/9) mit Vektorsymbolen, 2-spaltiger Kopfzeile und Schalter «Dynamischer Wetterhintergrund» (standardmäßig aus).\n• Einheitliche Breite für Wetterkarte, Suchleiste und Verknüpfungen (4/5 Spalten) sowie optimierter oberer Abstand.\n• Statusleisten-Unschärfe im Kompaktmodus und Adressleisten-Verknüpfungen bei deaktiviertem Suchverlauf korrigiert.",
                "Neue Funktionen & Einstellungen",
                "• Erzwungener Lesemodus (standardmäßig aus): Lese-Symbol auf jeder Webseite verfügbar, auch in Foren.\n• Letzten Tab zur Startseite schließen (standardmäßig aus): Tippen auf [×] beim einzigen Web-Tab öffnet die Startseite statt die App zu beenden.\n• Zoom pro Website (standardmäßig aus): merkt sich den manuellen Zoom pro Domain inklusive lokalem und Google Drive Backup.\n• Vollständige Spiegelung zwischen Hub und Browser-Einstellungen mit türkisen Punkten auf allen Ebenen.",
                "Gelöste GitHub-Issues",
                "• Issue #32: Absturz beim Patchen in Morphe 2.10+ gemeldet. Behoben und verifiziert. Issue geschlossen.\n• Issue #25: Lesemodus auf allen Seiten gewünscht. Option hinzugefügt. Issue geschlossen.\n• Issue #35: Startseite beim Schließen des letzten Tabs via [×] gewünscht. Option hinzugefügt. Issue geschlossen.\n• Issue #24: Seitenweiser Zoom mit Backup vorgeschlagen. Umgesetzt. Issue geschlossen.",
                "Vom Entwickler",
                "SBrowserX wird kostenlos in meiner Freizeit entwickelt. Fehler und Ideen bitte in GitHub Issues melden. Danke! 😊",
                "Verstanden, danke",
                "↓ Bis zum Ende scrollen",
            };
            case "fr": return new String[] {
                "Nouveautés de SBrowserX",
                "★ Page d'accueil, widget météo et interface",
                "• Nouveau design Hero du widget météo (One UI 8.5/9) avec icônes vectorielles, en-tête sur 2 colonnes et option « Fond météo dynamique » (désactivée par défaut).\n• Largeur unifiée entre météo, barre de recherche et raccourcis (4/5 colonnes) et marge supérieure optimisée.\n• Flou de la barre d'état en mode compact et raccourcis de la barre d'adresse avec historique désactivé corrigés.",
                "Nouvelles fonctions et paramètres",
                "• Mode lecture forcé (désactivé par défaut) : icône de lecture disponible sur toutes les pages, y compris les forums.\n• Fermer le dernier onglet vers l'accueil (désactivé par défaut) : appuyer sur [×] sur l'unique onglet web ouvre l'accueil au lieu de quitter.\n• Zoom par site (désactivé par défaut) : mémorise le zoom manuel par domaine avec sauvegarde locale et Google Drive.\n• Parité complète entre le hub et les sections natives avec indicateurs turquoise à tous les niveaux.",
                "Issues GitHub résolus",
                "• Issue #32 : crash de patch sous Morphe 2.10+ signalé. Corrigé et vérifié. Issue fermé.\n• Issue #25 : mode lecture forcé sur toutes les pages demandé. Option ajoutée. Issue fermé.\n• Issue #35 : retour à l'accueil à la fermeture du dernier onglet via [×] demandé. Option ajoutée. Issue fermé.\n• Issue #24 : zoom par site avec sauvegarde proposé. Implémenté. Issue fermé.",
                "Du développeur",
                "SBrowserX est développé gratuitement sur mon temps libre. Signalez vos bugs ou idées sur GitHub Issues. Merci ! 😊",
                "Compris, merci",
                "↓ Faites défiler jusqu'en bas",
            };
            case "it": return new String[] {
                "Novità in SBrowserX",
                "★ Pagina iniziale, widget meteo e interfaccia",
                "• Nuovo widget meteo Hero (One UI 8.5/9) con icone vettoriali, intestazione a 2 colonne e opzione «Sfondo meteo dinamico» (disattivata per impostazione predefinita).\n• Larghezza unificata per meteo, barra di ricerca e scorciatoie (4/5 colonne) e margine superiore ottimizzato.\n• Risolti la sfocatura della barra di stato in modalità compatta e le scorciatoie nella barra degli indirizzi con cronologia disattivata.",
                "Nuove funzioni e impostazioni",
                "• Modalità lettura forzata (disattivata di default): icona di lettura disponibile su qualsiasi pagina, inclusi i forum.\n• Chiudi ultima scheda alla Pagina iniziale (disattivata di default): toccare [×] sull'unica scheda web apre la Pagina iniziale invece di uscire.\n• Zoom per sito (disattivata di default): ricorda lo zoom manuale per dominio e lo include nei backup locali e Google Drive.\n• Duplicazione completa tra hub e sezioni del browser con punti turchesi a tutti i livelli.",
                "Issue GitHub risolti",
                "• Issue #32: segnalato errore di patch in Morphe 2.10+. Risolto e verificato. Issue chiuso.\n• Issue #25: richiesta modalità lettura su tutte le pagine. Opzione aggiunta. Issue chiuso.\n• Issue #35: richiesta apertura Pagina iniziale alla chiusura dell'ultima scheda con [×]. Opzione aggiunta. Issue chiuso.\n• Issue #24: proposto zoom per sito salvato nei backup. Implementato. Issue chiuso.",
                "Dallo sviluppatore",
                "SBrowserX è sviluppato gratuitamente nel tempo libero. Segnala bug e idee su GitHub Issues. Grazie! 😊",
                "Capito, grazie",
                "↓ Scorri fino in fondo",
            };
            case "pl": return new String[] {
                "Co nowego w SBrowserX",
                "★ Strona startowa, widżet pogody i interfejs",
                "• Odświeżony widżet pogody Hero (One UI 8.5/9) z ikonami wektorowymi, 2-kolumnowym nagłówkiem i przełącznikiem «Dynamiczne tło pogody» (domyślnie wyłączony).\n• Ujednolicona szerokość karty pogody, paska wyszukiwania i skrótów (4/5 kolumn) oraz poprawiony górny odstęp.\n• Naprawiono rozmycie paska stanu w trybie kompaktowym oraz skróty w pasku adresu przy wyłączonej historii wyszukiwania.",
                "Nowe funkcje i ustawienia",
                "• Wymuszony tryb czytania (domyślnie wyłączony): ikona czytania dostępna na każdej stronie, także na forach.\n• Zamknij ostatnią kartę na Stronę startową (domyślnie wyłączony): dotknięcie [×] na jedynej karcie otwiera Stronę startową zamiast zamykać przeglądarkę.\n• Powiększenie dla witryn (domyślnie wyłączone): zapamiętuje ręczne powiększenie dla każdej domeny i zapisuje je w kopii lokalnej oraz Google Drive.\n• Pełna spójność między hubem a ustawieniami przeglądarki oraz turkusowe kropki na wszystkich poziomach menu.",
                "Rozwiązane issues na GitHubie",
                "• Issue #32: zgłoszono błąd podczas nakładania łatek w Morphe 2.10+. Naprawiono. Issue zamknięte.\n• Issue #25: poproszono o tryb czytania na wszystkich stronach. Dodano opcję. Issue zamknięte.\n• Issue #35: poproszono o otwieranie strony startowej po zamknięciu ostatniej karty przez [×]. Dodano opcję. Issue zamknięte.\n• Issue #24: zaproponowano zapamiętywanie powiększenia dla witryn w kopii zapasowej. Wdrożono. Issue zamknięte.",
                "Od autora projektu",
                "SBrowserX tworzę za darmo w wolnym czasie. Błędy i pomysły zgłaszaj w GitHub Issues. Dziękuję za korzystanie z SBrowserX! 😊",
                "Rozumiem, dzięki",
                "↓ Przewiń do końca",
            };
            case "tr": return new String[] {
                "SBrowserX Yenilikleri",
                "★ Başlangıç Sayfası, hava durumu ve arayüz",
                "• Vektör simgeli, 2 sütunlu başlıklı ve «Dinamik hava durumu arka planı» anahtarlı (varsayılan olarak kapalı) yenilenmiş Hero hava durumu widget'ı (One UI 8.5/9).\n• Hava durumu kartı, arama çubuğu ve kısayollar (4/5 sütun) için birleşik genişlik ve optimize üst boşluk.\n• Kompakt modda durum çubuğu bulanıklığı ve arama geçmişi kapalıyken adres çubuğu kısayolları düzeltildi.",
                "Yeni özellikler ve ayarlar",
                "• Zorunlu Okuma Modu (varsayılan kapalı): forumlar dahil tüm sayfalarda okuma simgesi kullanılabilir.\n• Son sekmeyi Başlangıç Sayfasına kapat (varsayılan kapalı): tek açık web sekmesinde [×] dokununca çıkmak yerine Başlangıç Sayfasını açar.\n• Site bazlı yakınlaştırma (varsayılan kapalı): alan adına göre manuel yakınlaştırmayı hatırlar ve yerel/Google Drive yedeklerine ekler.\n• Hub ile tarayıcı ayarları arasında tam eşleştirme ve tüm menü seviyelerinde turkuaz noktalar.",
                "Çözülen GitHub issues",
                "• Issue #32: Morphe 2.10+ yama hatası bildirildi. Düzeltildi. Issue kapatıldı.\n• Issue #25: Tüm sayfalarda okuma modu istendi. Seçenek eklendi. Issue kapatıldı.\n• Issue #35: Son sekme [×] ile kapatılınca Başlangıç Sayfasına dönülmesi istendi. Seçenek eklendi. Issue kapatıldı.\n• Issue #24: Yedeklemeli site bazlı yakınlaştırma önerildi. Uygulandı. Issue kapatıldı.",
                "Geliştiriciden",
                "SBrowserX'i boş zamanlarımda ücretsiz geliştiriyorum. Hataları ve fikirleri GitHub Issues üzerinden iletin. Teşekkürler! 😊",
                "Anladım, teşekkürler",
                "↓ Sona kadar kaydırın",
            };
            case "ar": return new String[] {
                "ما الجديد في SBrowserX",
                "★ صفحة البداية وأداة الطقس والواجهة",
                "• تصميم Hero محدث لأداة الطقس (One UI 8.5/9) مع أيقونات متجهة وخيار «خلفية طقس ديناميكية» (معطل افتراضيا).\n• توحيد عرض بطاقة الطقس وشريط البحث والاختصارات (4/5 أعمدة) وتحسين الهامش العلوي.\n• إصلاح تمويه شريط الحالة في الوضع المضغوط وإظهار اختصارات شريط العنوان عند إيقاف سجل البحث.",
                "ميزات وإعدادات جديدة",
                "• وضع القراءة الإجباري (معطل افتراضيا): إتاحة زر القراءة في جميع الصفحات والمنتديات.\n• إغلاق آخر تبويب إلى صفحة البداية (معطل افتراضيا): الضغط على [×] يفتح صفحة البداية بدلا من إغلاق المتصفح.\n• تكبير مخصص لكل موقع (معطل افتراضيا): حفظ مستوى التكبير لكل نطاق وتضمينه في النسخ الاحتياطي المحلي وGoogle Drive.\n• تطابق كامل بين مركز الإعدادات وأقسام المتصفح مع نقاط فيروزية على جميع المستويات.",
                "مشكلات GitHub المحلولة",
                "• Issue #32: إصلاح خطأ التجميع في Morphe 2.10+. تم الحل والإغلاق.\n• Issue #25: طلب تفعيل وضع القراءة في جميع الصفحات. تمت الإضافة والإغلاق.\n• Issue #35: طلب فتح صفحة البداية عند إغلاق آخر تبويب. تمت الإضافة والإغلاق.\n• Issue #24: اقتراح تكبير مخصص لكل موقع مع النسخ الاحتياطي. تم التنفيذ والإغلاق.",
                "من المطور",
                "أقوم بتطوير SBrowserX مجانا في وقت فراغي. يرجى إرسال الملاحظات عبر GitHub Issues. شكرا لاستخدامك! 😊",
                "حسنا، شكرا",
                "↓ مرر للأسفل للنهاية",
            };
            case "fa": return new String[] {
                "تغییرات SBrowserX",
                "★ صفحه شروع، ویجت آب و هوا و رابط کاربری",
                "• طراحی جدید Hero برای ویجت آب و هوا (One UI 8.5/9) با آیکون های برداری و گزینه «پس زمینه پویای آب و هوا» (به طور پیش فرض خاموش).\n• یکسان سازی عرض کارت آب و هوا، نوار جستجو و میانبرها (4/5 ستون) و بهینه سازی فاصله بالا.\n• رفع مشکل تاری نوار وضعیت در حالت فشرده و نمایش میانبرهای نوار آدرس هنگام خاموش بودن تاریخچه جستجو.",
                "امکانات و تنظیمات جدید",
                "• حالت مطالعه اجباری (پیش فرض خاموش): فعال شدن دکمه مطالعه در همه صفحات و انجمن ها.\n• بستن آخرین برگه به صفحه شروع (پیش فرض خاموش): با زدن [×] روی تنها برگه باز، صفحه شروع باز می شود.\n• بزرگنمایی جداگانه برای هر سایت (پیش فرض خاموش): ذخیره بزرگنمایی هر دامنه در پشتیبان محلی و Google Drive.\n• همخوانی کامل تنظیمات در هاب و بخش های مرورگر همراه با نشانگر فیروزه ای در همه سطوح.",
                "موارد حل شده در GitHub",
                "• Issue #32: رفع خطای ساخت در Morphe 2.10+. برطرف شد و بسته می شود.\n• Issue #25: درخواست حالت مطالعه در همه صفحات. اضافه شد و بسته می شود.\n• Issue #35: درخواست باز شدن صفحه شروع هنگام بستن آخرین برگه. اضافه شد و بسته می شود.\n• Issue #24: پیشنهاد بزرگنمایی جداگانه برای هر سایت با پشتیبان. اجرا شد و بسته می شود.",
                "از توسعه دهنده",
                "SBrowserX به صورت رایگان در اوقات فراغت توسعه داده می شود. لطفا خطاها و ایده ها را در GitHub Issues ثبت کنید. ممنون! 😊",
                "متوجه شدم، ممنون",
                "↓ تا انتها اسکرول کنید",
            };
            case "hi": return new String[] {
                "SBrowserX में नया क्या है",
                "★ स्टार्ट पेज, मौसम विजेट और इंटरफेस",
                "• वेक्टर आइकन और नए «डायनामिक वेदर बैकग्राउंड» टॉगल (डिफ़ॉल्ट रूप से बंद) के साथ नया Hero मौसम विजेट (One UI 8.5/9)।\n• मौसम कार्ड, सर्च बार और शॉर्टकट ग्रिड (4/5 कॉलम) की एकसमान चौड़ाई और बेहतर ऊपरी मार्जिन।\n• कॉम्पैक्ट मोड में स्टेटस बार ब्लर और सर्च हिस्ट्री बंद होने पर एड्रेस बार शॉर्टकट ठीक किए गए।",
                "नए फीचर्स और सेटिंग्स",
                "• फोर्स रीडर मोड (डिफ़ॉल्ट बंद): फ़ोरम सहित किसी भी वेबपेज पर रीडर आइकन उपलब्ध।\n• अंतिम टैब बंद करने पर स्टार्ट पेज खोलें (डिफ़ॉल्ट बंद): एकमात्र टैब पर [×] दबाने से ब्राउज़र बंद होने के बजाय स्टार्ट पेज खुलता है।\n• प्रत्येक साइट के लिए ज़ूम (डिफ़ॉल्ट बंद): प्रति डोमेन मैन्युअल ज़ूम याद रखता है और बैकअप में सहेजता है।\n• हब और ब्राउज़र सेटिंग्स के बीच पूर्ण समानता और सभी स्तरों पर टील डॉट्स।",
                "GitHub पर हल किए गए issues",
                "• Issue #32: Morphe 2.10+ में पैच क्रैश ठीक किया गया। Issue बंद किया गया।\n• Issue #25: सभी पेजों पर रीडर मोड का अनुरोध। विकल्प जोड़ा गया। Issue बंद किया गया।\n• Issue #35: अंतिम टैब बंद करने पर स्टार्ट पेज खोलने का अनुरोध। विकल्प जोड़ा गया। Issue बंद किया गया।\n• Issue #24: बैकअप सहित प्रति-साइट ज़ूम का सुझाव। लागू किया गया। Issue बंद किया गया।",
                "डेवलपर की ओर से",
                "SBrowserX मेरे खाली समय में मुफ्त विकसित किया जाता है। कृपया बग और सुझाव GitHub Issues पर साझा करें। धन्यवाद! 😊",
                "ठीक है, धन्यवाद",
                "↓ अंत तक स्क्रॉल करें",
            };
            case "zh": return new String[] {
                "SBrowserX 更新内容",
                "★ 起始页、天气小组件与界面",
                "• 全新 One UI 8.5/9 Hero 天气小组件，配备矢量图标、双栏标题以及「动态天气背景」开关（默认关闭）。\n• 统一天气卡片、搜索栏与快捷方式网格（4/5 列）宽度，并优化顶部间距。\n• 修复简洁模式下输入地址时的状态栏模糊，以及关闭搜索历史时地址栏快捷方式的显示。",
                "新功能与设置",
                "• 强制阅读模式（默认关闭）：包括论坛在内的所有网页均可使用阅读模式按钮。\n• 关闭最后一个标签页时返回起始页（默认关闭）：点击唯一网页标签的 [×] 将打开起始页而非退出浏览器。\n• 按网站记忆缩放比例（默认关闭）：按域名记住手动缩放比例并自动包含在本地与 Google Drive 备份中。\n• 中心设置与浏览器原生设置完全同步，所有层级均支持青色新功能圆点。",
                "已解决的 GitHub issues",
                "• Issue #32：修复 Morphe 2.10+ 打包崩溃问题，已关闭。\n• Issue #25：应要求新增全网页强制阅读模式开关，已关闭。\n• Issue #35：应要求新增关闭最后标签页返回起始页开关，已关闭。\n• Issue #24：应建议新增支持备份的按网站独立缩放功能，已关闭。",
                "来自开发者",
                "SBrowserX 完全免费且利用业余时间开发维护。如有问题或建议欢迎在 GitHub Issues 反馈，感谢支持！😊",
                "知道了，谢谢",
                "↓ 请滚动到底部",
            };
            case "ja": return new String[] {
                "SBrowserX の新機能",
                "★ スタートページ、天気ウィジェット、UI",
                "• ベクターアイコンと「動的天気背景」トグル（デフォルトオフ）を備えた新しい Hero 天気ウィジェット (One UI 8.5/9)。\n• 天気カード、検索バー、ショートカットグリッド (4/5 列) の幅を統一し、上部余白を最適化。\n• コンパクトモードでのステータスバーぼかしと、検索履歴オフ時のアドレスバーショートカット表示を修正。",
                "新機能と設定",
                "• 強制リーダーモード（デフォルトオフ）：フォーラムを含むあらゆるページでリーダーアイコンを表示。\n• 最後のタブを閉じてスタートページを開く（デフォルトオフ）：最後のウェブタブの [×] で終了せずスタートページを開きます。\n• サイトごとのズーム倍率（デフォルトオフ）：ドメイン別に手動ズームを記憶し、ローカルおよび Google Drive バックアップに保存。\n• ハブとブラウザ設定の完全な同期および全階層でのティールドット表示。",
                "解決済みの GitHub issues",
                "• Issue #32: Morphe 2.10+ でのパッチエラーを修正。クローズします。\n• Issue #25: 全ページでの強制リーダーモードの要望に対応。クローズします。\n• Issue #35: 最後のタブを [×] で閉じた際にスタートページを開く要望に対応。クローズします。\n• Issue #24: バックアップ対応のサイト別ズームの提案を実装。クローズします。",
                "開発者より",
                "SBrowserX は空き時間に無料で開発しています。バグや提案は GitHub Issues までお願いします。ありがとうございます！😊",
                "了解しました",
                "↓ 最後までスクロールしてください",
            };
            case "ko": return new String[] {
                "SBrowserX 새 기능",
                "★ 시작 페이지, 날씨 위젯 및 UI",
                "• 벡터 아이콘과 «동적 날씨 배경» 토글(기본값 꺼짐)이 적용된 새로운 Hero 날씨 위젯(One UI 8.5/9).\n• 날씨 카드, 검색창, 바로가기 그리드(4/5열)의 너비를 통일하고 상단 여백을 최적화.\n• 컴팩트 모드 URL 입력 시 상태 표시줄 블러 및 검색 기록 꺼짐 시 주소창 바로가기 표시 수정.",
                "새 기능 및 설정",
                "• 강제 읽기 모드(기본값 꺼짐): 포럼을 포함한 모든 웹페이지에서 읽기 모드 버튼 사용 가능.\n• 마지막 탭 닫기 시 시작 페이지 열기(기본값 꺼짐): 유일한 웹 탭의 [×]를 누르면 앱 종료 대신 시작 페이지로 이동.\n• 사이트별 확대/축소(기본값 꺼짐): 도메인별 수동 확대/축소를 기억하고 로컬 및 Google Drive 백업에 포함.\n• 허브와 브라우저 기본 설정 간 완전한 동기화 및 모든 메뉴 계층의 청록색 점 표시.",
                "해결된 GitHub issues",
                "• Issue #32: Morphe 2.10+ 패치 오류 수정 요청 완료. 이슈를 닫습니다.\n• Issue #25: 모든 페이지에서 읽기 모드 지원 요청 완료. 이슈를 닫습니다.\n• Issue #35: 마지막 탭 [×] 닫기 시 시작 페이지 이동 요청 완료. 이슈를 닫습니다.\n• Issue #24: 백업 지원 사이트별 확대/축소 제안 구현 완료. 이슈를 닫습니다.",
                "개발자 안내",
                "SBrowserX는 여가 시간에 무료로 개발되고 있습니다. 버그나 아이디어는 GitHub Issues에 남겨주세요. 감사합니다! 😊",
                "확인했습니다",
                "↓ 끝까지 스크롤하세요",
            };
            case "id": return new String[] {
                "Yang Baru di SBrowserX",
                "★ Halaman Awal, widget cuaca & antarmuka",
                "• Desain ulang Hero widget cuaca (One UI 8.5/9) dengan ikon vektor, header 2 kolom, dan sakelar «Latar cuaca dinamis» (nonaktif secara default).\n• Lebar seragam untuk kartu cuaca, bilah pencarian, dan pintasan (4/5 kolom) serta margin atas yang dioptimalkan.\n• Memperbaiki blur bilah status pada mode ringkas dan pintasan bilah alamat saat riwayat pencarian dimatikan.",
                "Fitur dan pengaturan baru",
                "• Mode Baca Paksa (nonaktif default): ikon baca tersedia di halaman mana pun termasuk forum.\n• Tutup tab terakhir ke Halaman Awal (nonaktif default): mengetuk [×] pada satu-satunya tab web membuka Halaman Awal alih-alih keluar.\n• Zoom per situs (nonaktif default): mengingat zoom manual per domain dan menyimpannya ke cadangan lokal & Google Drive.\n• Duplikasi penuh antara hub dan bagian pengaturan browser dengan titik biru-kehijauan di semua level.",
                "Issues GitHub yang diselesaikan",
                "• Issue #32: permintaan perbaikan crash patch di Morphe 2.10+. Diperbaiki dan ditutup.\n• Issue #25: permintaan mode baca di semua halaman. Ditambahkan dan ditutup.\n• Issue #35: permintaan membuka Halaman Awal saat menutup tab terakhir dengan [×]. Ditambahkan dan ditutup.\n• Issue #24: usulan zoom per situs dengan cadangan. Diterapkan dan ditutup.",
                "Dari pengembang",
                "SBrowserX dikembangkan gratis di waktu luang. Laporkan bug atau ide di GitHub Issues. Terima kasih! 😊",
                "Mengerti, terima kasih",
                "↓ Gulir sampai ke bawah",
            };
            case "vi": return new String[] {
                "Tính năng mới trên SBrowserX",
                "★ Trang bắt đầu, tiện ích thời tiết & giao diện",
                "• Thiết kế Hero mới cho tiện ích thời tiết (One UI 8.5/9) với biểu tượng vector và nút «Nền thời tiết động» (mặc định tắt).\n• Đồng bộ chiều rộng thẻ thời tiết, thanh tìm kiếm và lưới lối tắt (4/5 cột) cùng khoảng cách trên tối ưu.\n• Sửa làm mờ thanh trạng thái ở chế độ gọn và hiển thị lối tắt thanh địa chỉ khi tắt lịch sử tìm kiếm.",
                "Tính năng và cài đặt mới",
                "• Ép bật Chế độ đọc (mặc định tắt): biểu tượng đọc khả dụng trên mọi trang web kể cả diễn đàn.\n• Đóng thẻ cuối về Trang bắt đầu (mặc định tắt): chạm [×] ở thẻ web duy nhất sẽ mở Trang bắt đầu thay vì thoát.\n• Thu phóng theo trang web (mặc định tắt): ghi nhớ mức thu phóng theo từng tên miền và lưu vào sao lưu cục bộ & Google Drive.\n• Đồng bộ đầy đủ giữa trung tâm và cài đặt trình duyệt với chấm xanh ngọc xuyên suốt các cấp.",
                "Các issues GitHub đã xử lý",
                "• Issue #32: sửa lỗi đóng gói trên Morphe 2.10+. Đã khắc phục và đóng issue.\n• Issue #25: thêm chế độ đọc bắt buộc cho mọi trang. Đã thêm và đóng issue.\n• Issue #35: thêm tùy chọn mở Trang bắt đầu khi đóng thẻ cuối bằng [×]. Đã thêm và đóng issue.\n• Issue #24: triển khai thu phóng theo tên miền có sao lưu. Đã xong và đóng issue.",
                "Từ nhà phát triển",
                "SBrowserX được phát triển miễn phí trong thời gian rảnh. Vui lòng báo lỗi hoặc góp ý tại GitHub Issues. Cảm ơn bạn! 😊",
                "Đã hiểu, cảm ơn",
                "↓ Cuộn xuống cuối danh sách",
            };
            case "nl": return new String[] {
                "Nieuw in SBrowserX",
                "★ Startpagina, weerwidget & interface",
                "• Vernieuwde Hero-weerwidget (One UI 8.5/9) met vectoriconen, 2-koloms koptekst en schakelaar «Dynamische weerachtergrond» (standaard uit).\n• Eén uniforme breedte voor weerkaart, zoekbalk en snelkoppelingen (4/5 kolommen) met geoptimaliseerde bovenmarge.\n• Statusbalkvervaging in compacte modus en adresbalk-snelkoppelingen bij uitgeschakelde zoekgeschiedenis hersteld.",
                "Nieuwe functies en instellingen",
                "• Geforceerde leesmodus (standaard uit): leesicoon beschikbaar op elke webpagina, inclusief forums.\n• Laatste tabblad sluiten naar Startpagina (standaard uit): tikken op [×] bij het enige webtabblad opent de Startpagina in plaats van af te sluiten.\n• Zoom per website (standaard uit): onthoudt handmatige zoom per domein en bewaart dit in lokale en Google Drive-back-ups.\n• Volledige spiegeling tussen hub en browserinstellingen met turquoise stippen op alle niveaus.",
                "Opgeloste GitHub-issues",
                "• Issue #32: patchcrash in Morphe 2.10+ gemeld. Opgelost en gesloten.\n• Issue #25: leesmodus op alle pagina's gevraagd. Toegevoegd en gesloten.\n• Issue #35: Startpagina openen bij sluiten laatste tabblad via [×] gevraagd. Toegevoegd en gesloten.\n• Issue #24: zoom per site met back-up voorgesteld. Geïmplementeerd en gesloten.",
                "Van de ontwikkelaar",
                "SBrowserX wordt gratis ontwikkeld in mijn vrije tijd. Meld bugs of ideeën via GitHub Issues. Bedankt! 😊",
                "Begrepen, bedankt",
                "↓ Scrol helemaal naar beneden",
            };
            case "sw": return new String[] {
                "Mapya katika SBrowserX",
                "★ Ukurasa wa Mwanzo, wijeti ya hali ya hewa & muonekano",
                "• Muundo mpya wa Hero kwa wijeti ya hali ya hewa (One UI 8.5/9) yenye ikoni za vekta na swichi ya «Mandharinyuma hai ya hali ya hewa» (imezimwa kwa chaguo-msingi).\n• Upana sawa wa kadi ya hali ya hewa, upau wa utafutaji na njia za mkato (safu 4/5).\n• Imerekebisha ukungu wa upau wa hali katika hali fupi na njia za mkato kwenye upau wa anwani.",
                "Vipengele na mipangilio mipya",
                "• Hali ya Kusoma ya Lazima (imezimwa kwa chaguo-msingi): ikoni ya kusoma inapatikana kwenye kurasa zote.\n• Funga kichupo cha mwisho kwenda Ukurasa wa Mwanzo (imezimwa kwa chaguo-msingi): kugusa [×] hufungua Ukurasa wa Mwanzo badala ya kufunga programu.\n• Ukubwa wa kipekee kwa kila tovuti (imezimwa kwa chaguo-msingi): hukumbuka ukubwa kwa kila kikoa na kuhifadhi kwenye nakala rudufu.\n• Usawazishaji kamili wa mipangilio na nukta za kijani kibichi katika viwango vyote.",
                "Issues za GitHub zilizotatuliwa",
                "• Issue #32: hitilafu ya Morphe 2.10+ imerekebishwa na kufungwa.\n• Issue #25: ombi la hali ya kusoma kwenye kurasa zote limeongezwa na kufungwa.\n• Issue #35: ombi la Ukurasa wa Mwanzo kufunguka badala ya kutoka limeongezwa na kufungwa.\n• Issue #24: pendekezo la ukubwa kwa kila tovuti limekamilika na kufungwa.",
                "Kutoka kwa msanidi",
                "SBrowserX hutengenezwa bure katika muda wa ziada. Ripoti hitilafu kwenye GitHub Issues. Asante! 😊",
                "Nimeelewa, asante",
                "↓ Sogeza chini hadi mwisho",
            };
            default: return new String[] {
                "What's New in SBrowserX",
                "★ Start Page, weather widget & UI",
                "Weather Widget (One UI 8.5/9)\n• Refreshed Hero weather card with vector icons, a 2-column header and a new \"Dynamic weather background\" toggle (disabled by default).\n\nGrid, margins & address bar\n• Unified width across the weather card, search bar and shortcuts grid (4/5 columns), optimized top offset and fixed opening width jump.\n• Fixed status bar blur during compact URL edit mode and restored address bar shortcuts when search history is disabled.",
                "New features & settings",
                "Force Reader Mode\n• New option (disabled by default) makes the Reader Mode button available on any webpage, including forums and blogs.\n\nClose last tab to Start Page\n• New option (disabled by default) opens a clean Start Page instead of exiting the browser when tapping [×] on the only open webpage tab.\n\nPer-site zoom\n• New option (disabled by default) remembers manual page zoom per domain without changing global zoom and includes it in local and Google Drive backups.\n\nSettings parity & teal indicators\n• All settings (except internal Start Page options) are mirrored between the SBrowserX Hub and browser settings sections, with teal indicator dots shown across all menu levels until toggled, marked viewed or expired.",
                "Resolved GitHub issues",
                "• Issue #32 (Morphe 2.10+ build error): requested a fix for patching failure on newer Morphe versions. Resolved and verified. Issue closed.\n• Issue #25 (Reader Mode on all pages): requested forcing Reader Mode availability on any webpage or forum. Added opt-in Force Reader Mode toggle. Issue closed.\n• Issue #35 (Close last tab to Start Page): requested returning to Start Page instead of exiting when closing the last webpage tab with [×]. Added opt-in toggle. Issue closed.\n• Issue #24 (Per-site zoom): proposed per-domain zoom remembered across sessions. Implemented per-site zoom with local and Google Drive backup support. Issue closed.",
                "From the developer",
                "SBrowserX is developed and maintained completely free in my spare time. I appreciate your patience and support.\n\nIf you find a bug or have a feature idea, please report it on GitHub Issues. Thank you for using SBrowserX! 😊",
                "Got it, thanks",
                "↓ Scroll to the bottom",
            };
        }
    }

    public static String[] getWelcome(String lang) {
        if (lang == null) lang = "en";
        switch (lang) {
            case "ru": return new String[] {
                "Добро пожаловать в SBrowserX",
                "★ С чего начать",
                "Всё управление модом собрано в «Настройки → SBrowserX». Загляните туда, чтобы в пару кликов поставить расширения, настроить стартовую страницу, оформление, приватность и резервное копирование.",
                "Что уже доступно",
                "• Расширения Chrome: установка из Chrome Web Store, файлов .crx/.zip или из готового набора (uBlock Origin Lite, Bitwarden, SponsorBlock и др.).\n"
                + "• Переводчик и ИИ-сводка: 5 движков перевода (Bing, Google, Яндекс, DeepL, Gemini AI) и быстрая сводка страниц в «Ассистенте по просмотру».\n"
                + "• Внешний вид и стартовая страница: настраиваемые ярлыки, обои, погода, AMOLED-тема и «живой» блюр панелей One UI.\n"
                + "• Приватность и свобода: защита от утечек WebRTC/Fingerprint, Секретный режим с биометрией и поддержка сторонних менеджеров паролей.",
                "Совет: подключите Gemini API",
                "Откройте «Настройки → Ассистент по просмотру», создайте бесплатный ключ Gemini API в Google AI Studio и вставьте его в поле ключа - это сразу включит ИИ-сводку страниц и самый точный контекстный перевод.",
                "",
                "",
                "Понятно, поехали!",
                "↓ Пролистайте список до конца"
            };
            case "uk": return new String[] {
                "Ласкаво просимо до SBrowserX",
                "★ З чого почати",
                "Усе керування модом зібрано в «Налаштування → SBrowserX». Зазирніть туди, щоб у кілька кліків встановити розширення, налаштувати стартову сторінку, вигляд, приватність і резервне копіювання.",
                "Що вже доступно",
                "• Розширення Chrome: встановлення з Chrome Web Store, файлів .crx/.zip або готового набору (uBlock Origin Lite, Bitwarden, SponsorBlock тощо).\n"
                + "• Перекладач і ШІ-зведення: 5 рушіїв перекладу (Bing, Google, Яндекс, DeepL, Gemini AI) та швидке зведення сторінок в «Асистенті перегляду».\n"
                + "• Вигляд і стартова сторінка: ярлики, шпалери, погода, AMOLED-тема та «живий» блюр панелей One UI.\n"
                + "• Приватність і свобода: захист від витоків WebRTC/Fingerprint, Секретний режим із біометрією та підтримка сторонніх менеджерів паролів.",
                "Порада: підключіть Gemini API",
                "Відкрийте «Налаштування → Асистент перегляду», створіть безкоштовний ключ Gemini API в Google AI Studio та вставте його - це одразу ввімкне ШІ-зведення сторінок і найточніший контекстний переклад.",
                "",
                "",
                "Зрозуміло, поїхали!",
                "↓ Прогорніть список до кінця"
            };
            case "es": return new String[] {
                "Bienvenido a SBrowserX",
                "★ Por dónde empezar",
                "Todos los ajustes del mod están en «Ajustes → SBrowserX». Ábrelo para instalar extensiones, personalizar la página de inicio, la apariencia, la privacidad y las copias de seguridad.",
                "Qué incluye",
                "• Extensiones de Chrome: instala desde Chrome Web Store, archivos .crx/.zip o el paquete recomendado (uBlock Origin Lite, Bitwarden, SponsorBlock, etc.).\n"
                + "• Traductor y Resumen IA: 5 motores de traducción (Bing, Google, Yandex, DeepL, Gemini AI) y resumen instantáneo en «Asistente de navegación».\n"
                + "• Diseño y Página de inicio: accesos directos, fondos, clima, tema AMOLED y desenfoque vivo de One UI.\n"
                + "• Privacidad y libertad: protección WebRTC/Fingerprint, Modo Secreto con biometría y gestores de contraseñas de terceros.",
                "Consejo: conecta Gemini API",
                "Abre «Ajustes → Asistente de navegación» y pega una clave gratuita de Gemini API de Google AI Studio para activar el resumen IA y la traducción más precisa.",
                "",
                "",
                "¡Entendido, vamos!",
                "↓ Desplázate hasta el final"
            };
            case "pt": return new String[] {
                "Bem-vindo ao SBrowserX",
                "★ Por onde começar",
                "Todos os controles do mod ficam em «Configurações → SBrowserX». Abra lá para instalar extensões, personalizar a página inicial, visual, privacidade e backup.",
                "O que já está disponível",
                "• Extensões do Chrome: instale pela Chrome Web Store, arquivos .crx/.zip ou pelo pacote recomendado (uBlock Origin Lite, Bitwarden, SponsorBlock, etc.).\n"
                + "• Tradutor e Resumo IA: 5 motores (Bing, Google, Yandex, DeepL, Gemini AI) e resumo rápido no «Assistente de navegação».\n"
                + "• Visual e Página Inicial: atalhos, papéis de parede, clima, tema AMOLED e desfoque ao vivo da One UI.\n"
                + "• Privacidade e liberdade: proteção WebRTC/Fingerprint, Modo Secreto com biometria e gerenciadores de senhas de terceiros.",
                "Dica: conecte a Gemini API",
                "Abra «Configurações → Assistente de navegação» e cole uma chave gratuita da Gemini API do Google AI Studio para ativar resumos com IA e tradução contextual.",
                "",
                "",
                "Entendi, vamos lá!",
                "↓ Role até o final"
            };
            case "de": return new String[] {
                "Willkommen bei SBrowserX",
                "★ Erste Schritte",
                "Alle Mod-Optionen findest du unter «Einstellungen → SBrowserX». Dort kannst du Erweiterungen installieren sowie Startseite, Design, Datenschutz und Backups einrichten.",
                "Das ist bereits dabei",
                "• Chrome-Erweiterungen: Installation aus dem Chrome Web Store, aus .crx/.zip-Dateien oder dem empfohlenen Paket (uBlock Origin Lite, Bitwarden, SponsorBlock usw.).\n"
                + "• Übersetzer & KI-Zusammenfassung: 5 Engines (Bing, Google, Yandex, DeepL, Gemini AI) plus Seitenzusammenfassung im «Browsing-Assistent».\n"
                + "• Design & Startseite: anpassbare Verknüpfungen, Hintergrundbilder, Wetter, AMOLED-Theme und Live-Blur im One-UI-Stil.\n"
                + "• Datenschutz & Freiheit: WebRTC-/Fingerprint-Schutz, Geheimer Modus mit Biometrie und Drittanbieter-Passwortmanager.",
                "Tipp: Gemini API verbinden",
                "Öffne «Einstellungen → Browsing-Assistent» und füge einen kostenlosen Gemini-API-Key aus Google AI Studio ein - für KI-Zusammenfassungen und präzise Übersetzungen.",
                "",
                "",
                "Verstanden, los geht's!",
                "↓ Bis zum Ende scrollen"
            };
            case "fr": return new String[] {
                "Bienvenue dans SBrowserX",
                "★ Pour bien démarrer",
                "Tous les réglages du mod sont regroupés dans « Paramètres → SBrowserX » : extensions, page de démarrage, apparence, confidentialité et sauvegarde.",
                "Ce qui est déjà inclus",
                "• Extensions Chrome : installez depuis le Chrome Web Store, des fichiers .crx/.zip ou le pack recommandé (uBlock Origin Lite, Bitwarden, SponsorBlock, etc.).\n"
                + "• Traducteur et Résumé IA : 5 moteurs (Bing, Google, Yandex, DeepL, Gemini AI) et résumé instantané dans « Assistant de navigation ».\n"
                + "• Design et Page de démarrage : raccourcis, fonds d'écran, météo, thème AMOLED et flou dynamique One UI.\n"
                + "• Confidentialité et liberté : protection WebRTC/Fingerprint, Mode Secret biométrique et gestionnaires de mots de passe tiers.",
                "Astuce : connectez Gemini API",
                "Ouvrez « Paramètres → Assistant de navigation » et collez une clé gratuite Gemini API (Google AI Studio) pour activer les résumés IA et la traduction contextuelle.",
                "",
                "",
                "Compris, c'est parti !",
                "↓ Faites défiler jusqu'en bas"
            };
            case "it": return new String[] {
                "Benvenuto in SBrowserX",
                "★ Da dove iniziare",
                "Tutte le opzioni della mod sono in «Impostazioni → SBrowserX»: installa estensioni e personalizza pagina iniziale, aspetto, privacy e backup.",
                "Cosa è già disponibile",
                "• Estensioni Chrome: dal Chrome Web Store, da file .crx/.zip o dal pacchetto consigliato (uBlock Origin Lite, Bitwarden, SponsorBlock, ecc.).\n"
                + "• Traduttore e Riepilogo IA: 5 motori (Bing, Google, Yandex, DeepL, Gemini AI) e riepilogo rapido nell'«Assistente navigazione».\n"
                + "• Aspetto e Pagina iniziale: scorciatoie, sfondi, meteo, tema AMOLED e sfocatura live One UI.\n"
                + "• Privacy e libertà: protezione WebRTC/Fingerprint, Modalità Segreta con biometria e gestori di password di terze parti.",
                "Consiglio: collega Gemini API",
                "Apri «Impostazioni → Assistente navigazione» e inserisci una chiave gratuita Gemini API di Google AI Studio per attivare i riepiloghi IA e la traduzione contestuale.",
                "",
                "",
                "Capito, iniziamo!",
                "↓ Scorri fino in fondo"
            };
            case "pl": return new String[] {
                "Witaj w SBrowserX",
                "★ Od czego zacząć",
                "Wszystkie ustawienia moda znajdziesz w «Ustawienia → SBrowserX» - zainstalujesz tam rozszerzenia, ustawisz stronę startową, wygląd, prywatność i kopie zapasowe.",
                "Co jest już dostępne",
                "• Rozszerzenia Chrome: z Chrome Web Store, plików .crx/.zip lub gotowego pakietu (uBlock Origin Lite, Bitwarden, SponsorBlock itp.).\n"
                + "• Tłumacz i Podsumowanie AI: 5 silników (Bing, Google, Yandex, DeepL, Gemini AI) oraz szybkie podsumowania w «Asystencie przeglądania».\n"
                + "• Wygląd i Strona startowa: skróty, tapety, pogoda, motyw AMOLED i żywy blur pasków One UI.\n"
                + "• Prywatność i swoboda: ochrona WebRTC/Fingerprint, Tryb Tajny z biometrią oraz zewnętrzne menedżery haseł.",
                "Wskazówka: podłącz Gemini API",
                "Otwórz «Ustawienia → Asystent przeglądania» i wklej darmowy klucz Gemini API z Google AI Studio - włączy to podsumowania AI i najdokładniejsze tłumaczenie.",
                "",
                "",
                "Jasne, zaczynajmy!",
                "↓ Przewiń do końca"
            };
            case "tr": return new String[] {
                "SBrowserX'e Hoş Geldiniz",
                "★ Nereden Başlamalı",
                "Tüm mod ayarları «Ayarlar → SBrowserX» altındadır. Eklentileri kurmak, başlangıç sayfasını, görünümü, gizliliği ve yedeklemeyi ayarlamak için oraya göz atın.",
                "Neler Sunuyor",
                "• Chrome Eklentileri: Chrome Web Mağazası'ndan, .crx/.zip dosyalarından veya önerilen paketten kurulum (uBlock Origin Lite, Bitwarden, SponsorBlock vb.).\n"
                + "• Çevirmen ve Yapay Zeka Özeti: 5 çeviri motoru (Bing, Google, Yandex, DeepL, Gemini AI) ve «Tarama asistanı» ile hızlı sayfa özeti.\n"
                + "• Görünüm ve Başlangıç Sayfası: kısayollar, duvar kağıtları, hava durumu, AMOLED tema ve canlı One UI bulanıklığı.\n"
                + "• Gizlilik ve Özgürlük: WebRTC/Fingerprint koruması, biyometrik Gizli Mod ve üçüncü taraf şifre yöneticileri.",
                "İpucu: Gemini API Bağlayın",
                "«Ayarlar → Tarama asistanı» bölümüne Google AI Studio'dan ücretsiz Gemini API anahtarı ekleyerek yapay zeka özetlerini ve en doğru çeviriyi açın.",
                "",
                "",
                "Anladım, başlayalım!",
                "↓ Listenin sonuna kaydırın"
            };
            case "ar": return new String[] {
                "مرحباً بك في SBrowserX",
                "★ من أين تبدأ",
                "تجد جميع إعدادات التعديل في «الإعدادات ← SBrowserX» لتثبيت الإضافات وتخصيص صفحة البداية والمظهر والخصوصية والنسخ الاحتياطي.",
                "ما المتوفر حالياً",
                "• إضافات Chrome: التثبيت من سوق Chrome أو ملفات .crx/.zip أو الحزمة المقترحة (uBlock Origin Lite وBitwarden وSponsorBlock وغيرها).\n"
                + "• المترجم وملخص الذكاء الاصطناعي: 5 محركات ترجمة (Bing وGoogle وYandex وDeepL وGemini AI) وملخص فوري في «مساعد التصفح».\n"
                + "• المظهر وصفحة البداية: اختصارات وخلفيات وطقس ووضع AMOLED وتضبيب One UI الحي.\n"
                + "• الخصوصية والحرية: حماية WebRTC/Fingerprint والوضع السري بالبصمة ودعم مديري كلمات المرور الخارجيين.",
                "نصيحة: اربط Gemini API",
                "افتح «الإعدادات ← مساعد التصفح» وأضف مفتاح Gemini API مجانياً من Google AI Studio لتفعيل ملخصات الذكاء الاصطناعي وأدق ترجمة سياقية.",
                "",
                "",
                "فهمت، لنبدأ!",
                "↓ مرر إلى الأسفل للمتابعة"
            };
            case "fa": return new String[] {
                "به SBrowserX خوش آمدید",
                "★ از کجا شروع کنیم",
                "همه تنظیمات مود در «تنظیمات ← SBrowserX» قرار دارد؛ از آنجا می‌توانید افزونه نصب کنید و صفحه شروع، ظاهر، حریم خصوصی و پشتیبان‌گیری را تنظیم کنید.",
                "امکانات آماده استفاده",
                "• افزونه‌های کروم: نصب از Chrome Web Store، فایل‌های .crx/.zip یا بسته پیشنهادی (uBlock Origin Lite، Bitwarden، SponsorBlock و غیره).\n"
                + "• مترجم و خلاصه هوش مصنوعی: ۵ موتور ترجمه (Bing، Google، Yandex، DeepL، Gemini AI) و خلاصه‌سازی صفحات در «دستیار مرور».\n"
                + "• ظاهر و صفحه شروع: میانبرها، پس‌زمینه، آب‌وهوا، تم AMOLED و محوشدگی زنده One UI.\n"
                + "• حریم خصوصی و آزادی: محافظت WebRTC/Fingerprint، حالت محرمانه با بیومتریک و پشتیبانی از مدیران رمز عبور.",
                "نکته: اتصال Gemini API",
                "در «تنظیمات ← دستیار مرور» یک کلید رایگان Gemini API از Google AI Studio وارد کنید تا خلاصه هوش مصنوعی و دقیق‌ترین ترجمه فعال شود.",
                "",
                "",
                "متوجه شدم، بزن بریم!",
                "↓ تا انتها اسکرول کنید"
            };
            case "hi": return new String[] {
                "SBrowserX में आपका स्वागत है",
                "★ शुरुआत कहाँ से करें",
                "मॉड की सभी सेटिंग्स «सेटिंग्स → SBrowserX» में हैं - वहाँ से एक्सटेंशन इंस्टॉल करें और स्टार्ट पेज, थीम, प्राइवेसी व बैकअप सेट करें।",
                "पहले से क्या उपलब्ध है",
                "• Chrome एक्सटेंशन: Chrome Web Store, .crx/.zip फ़ाइलों या सुझाए गए पैक से इंस्टॉल करें (uBlock Origin Lite, Bitwarden, SponsorBlock आदि)।\n"
                + "• ट्रांसलेटर और AI सारांश: 5 अनुवाद इंजन (Bing, Google, Yandex, DeepL, Gemini AI) और «ब्राउज़िंग असिस्ट» में तेज़ पेज सारांश।\n"
                + "• लुक और स्टार्ट पेज: कस्टम शॉर्टकट, वॉलपेपर, मौसम, AMOLED थीम और लाइव One UI ब्लर।\n"
                + "• प्राइवेसी और आज़ादी: WebRTC/Fingerprint सुरक्षा, बायोमेट्रिक सीक्रेट मोड और थर्ड-पार्टी पासवर्ड मैनेजर सपोर्ट।",
                "सुझाव: Gemini API जोड़ें",
                "«सेटिंग्स → ब्राउज़िंग असिस्ट» में Google AI Studio से मुफ़्त Gemini API कुंजी जोड़ें - इससे AI सारांश और सबसे सटीक अनुवाद चालू हो जाएगा।",
                "",
                "",
                "समझ गया, शुरू करें!",
                "↓ नीचे तक स्क्रॉल करें"
            };
            case "zh": return new String[] {
                "欢迎使用 SBrowserX",
                "★ 快速上手",
                "所有增强设置均集中在「设置 → SBrowserX」中，可一键安装扩展、定制起始页、外观、隐私保护及备份恢复。",
                "核心功能一览",
                "• Chrome 扩展：支持从 Chrome 网上应用店、.crx/.zip 文件或推荐套装安装（uBlock Origin Lite、Bitwarden、SponsorBlock 等）。\n"
                + "• 智能翻译与 AI 摘要：内置 5 大翻译引擎（Bing、Google、Yandex、DeepL、Gemini AI）及「浏览助手」网页摘要。\n"
                + "• 外观与起始页：自定义快捷方式、壁纸、天气、AMOLED 纯黑主题与 One UI 实时毛玻璃模糊。\n"
                + "• 隐私与自由：WebRTC/指纹防护、保密模式指纹解锁与第三方密码管理器自动填充。",
                "小贴士：配置 Gemini API",
                "前往「设置 → 浏览助手」填入 Google AI Studio 免费获取的 Gemini API 密钥，即可开启 AI 网页摘要与高质量上下文翻译。",
                "",
                "",
                "明白了，开始体验！",
                "↓ 请滚动到底部"
            };
            case "ja": return new String[] {
                "SBrowserX へようこそ",
                "★ はじめに",
                "すべてのカスタム設定は「設定 → SBrowserX」にまとまっています。拡張機能の導入、スタートページ、外観、プライバシー、バックアップをすぐに調整できます。",
                "利用できる主な機能",
                "• Chrome 拡張機能：Chrome ウェブストア、.crx/.zip、おすすめパック（uBlock Origin Lite、Bitwarden、SponsorBlock 等）から導入可能。\n"
                + "• 翻訳と AI 要約：5 つの翻訳エンジン（Bing・Google・Yandex・DeepL・Gemini AI）と「ブラウジングアシスト」の AI 要約。\n"
                + "• 外観とスタートページ：ショートカット、壁紙、天気、AMOLED テーマ、One UI のライブブラー。\n"
                + "• プライバシーと自由度：WebRTC/フィンガープリント保護、生体認証シークレットモード、外部パスワードマネージャー対応。",
                "ヒント：Gemini API を設定",
                "「設定 → ブラウジングアシスト」に Google AI Studio の無料 Gemini API キーを設定すると、AI 要約と高精度な文脈翻訳が使えます。",
                "",
                "",
                "OK、始めましょう！",
                "↓ 最後までスクロールしてください"
            };
            case "ko": return new String[] {
                "SBrowserX에 오신 것을 환영합니다",
                "★ 시작하기",
                "모든 모드 설정은 «설정 → SBrowserX»에 모여 있습니다. 확장 프로그램 설치, 시작 페이지, 디자인, 개인정보 보호, 백업을 간편하게 설정해 보세요.",
                "주요 기능",
                "• Chrome 확장 프로그램: Chrome 웹 스토어, .crx/.zip 파일 또는 추천 팩(uBlock Origin Lite, Bitwarden, SponsorBlock 등)으로 설치.\n"
                + "• 번역기 및 AI 요약: 5개 번역 엔진(Bing, Google, Yandex, DeepL, Gemini AI)과 «브라우징 어시스트» AI 페이지 요약.\n"
                + "• 디자인 및 시작 페이지: 바로가기, 배경화면, 날씨, AMOLED 테마, One UI 실시간 블러.\n"
                + "• 개인정보 및 자유도: WebRTC/지문 추적 방지, 생체 인증 비밀 모드, 타사 비밀번호 관리자 지원.",
                "팁: Gemini API 연결",
                "«설정 → 브라우징 어시스트»에 Google AI Studio의 무료 Gemini API 키를 입력하면 AI 요약과 가장 정확한 문맥 번역이 활성화됩니다.",
                "",
                "",
                "알겠어요, 시작할게요!",
                "↓ 끝까지 스크롤하세요"
            };
            case "id": return new String[] {
                "Selamat Datang di SBrowserX",
                "★ Mulai dari Sini",
                "Semua pengaturan mod ada di «Pengaturan → SBrowserX». Buka di sana untuk memasang ekstensi, mengatur halaman awal, tampilan, privasi, dan cadangan.",
                "Yang Sudah Tersedia",
                "• Ekstensi Chrome: pasang dari Chrome Web Store, file .crx/.zip, atau paket rekomendasi (uBlock Origin Lite, Bitwarden, SponsorBlock, dll.).\n"
                + "• Penerjemah & Ringkasan AI: 5 mesin terjemahan (Bing, Google, Yandex, DeepL, Gemini AI) dan ringkasan cepat di «Asisten Penjelajahan».\n"
                + "• Tampilan & Halaman Awal: pintasan, wallpaper, cuaca, tema AMOLED, dan blur langsung One UI.\n"
                + "• Privasi & Kebebasan: perlindungan WebRTC/Fingerprint, Mode Rahasia biometrik, dan pengelola sandi pihak ketiga.",
                "Tips: Hubungkan Gemini API",
                "Buka «Pengaturan → Asisten Penjelajahan» dan tempel kunci Gemini API gratis dari Google AI Studio untuk mengaktifkan ringkasan AI dan terjemahan paling akurat.",
                "",
                "",
                "Paham, ayo mulai!",
                "↓ Gulir ke bagian bawah"
            };
            case "vi": return new String[] {
                "Chào mừng đến với SBrowserX",
                "★ Bắt đầu nhanh",
                "Mọi tùy chỉnh mod đều nằm tại «Cài đặt → SBrowserX». Mở mục này để cài tiện ích mở rộng, tùy biến trang bắt đầu, giao diện, quyền riêng tư và sao lưu.",
                "Tính năng nổi bật",
                "• Tiện ích Chrome: cài từ Chrome Web Store, tệp .crx/.zip hoặc bộ đề xuất (uBlock Origin Lite, Bitwarden, SponsorBlock, v.v.).\n"
                + "• Dịch thuật & Tóm tắt AI: 5 công cụ dịch (Bing, Google, Yandex, DeepL, Gemini AI) và tóm tắt nhanh trong «Trợ lý duyệt web».\n"
                + "• Giao diện & Trang bắt đầu: lối tắt, hình nền, thời tiết, giao diện AMOLED và làm mờ động One UI.\n"
                + "• Riêng tư & Tự do: chống rò rỉ WebRTC/Fingerprint, Chế độ Bí mật sinh trắc học và hỗ trợ trình quản lý mật khẩu bên thứ ba.",
                "Mẹo: Kết nối Gemini API",
                "Vào «Cài đặt → Trợ lý duyệt web» và dán khóa Gemini API miễn phí từ Google AI Studio để bật tóm tắt AI và bản dịch theo ngữ cảnh chính xác nhất.",
                "",
                "",
                "Hiểu rồi, bắt đầu thôi!",
                "↓ Cuộn xuống cuối danh sách"
            };
            case "nl": return new String[] {
                "Welkom bij SBrowserX",
                "★ Zo begin je",
                "Alle mod-instellingen staan in «Instellingen → SBrowserX». Daar installeer je extensies en pas je startpagina, uiterlijk, privacy en back-ups aan.",
                "Wat er al klaarstaat",
                "• Chrome-extensies: installeer via de Chrome Web Store, .crx/.zip-bestanden of het aanbevolen pakket (uBlock Origin Lite, Bitwarden, SponsorBlock, enz.).\n"
                + "• Vertaler & AI-samenvatting: 5 vertaalengines (Bing, Google, Yandex, DeepL, Gemini AI) plus paginasamenvatting in «Browse-assistent».\n"
                + "• Uiterlijk & Startpagina: snelkoppelingen, achtergronden, weer, AMOLED-thema en live One UI-blur.\n"
                + "• Privacy & vrijheid: WebRTC-/Fingerprint-bescherming, Geheime modus met biometrie en externe wachtwoordmanagers.",
                "Tip: koppel Gemini API",
                "Open «Instellingen → Browse-assistent» en plak een gratis Gemini API-sleutel uit Google AI Studio voor AI-samenvattingen en nauwkeurige vertalingen.",
                "",
                "",
                "Begrepen, aan de slag!",
                "↓ Scroll naar beneden"
            };
            case "sw": return new String[] {
                "Karibu kwenye SBrowserX",
                "★ Mahali pa Kuanza",
                "Mipangilio yote ya mod iko kwenye «Mipangilio → SBrowserX». Fungua hapo ili kuweka viendelezi, kurekebisha ukurasa wa mwanzo, muonekano, faragha na nakala rudufu.",
                "Vilivyopo Tayari",
                "• Viendelezi vya Chrome: sakinisha kutoka Chrome Web Store, faili za .crx/.zip au kifurushi kilichopendekezwa (uBlock Origin Lite, Bitwarden, SponsorBlock n.k.).\n"
                + "• Mtafsiri na Muhtasari wa AI: injini 5 za tafsiri (Bing, Google, Yandex, DeepL, Gemini AI) na muhtasari wa haraka kwenye «Msaidizi wa kuvinjari».\n"
                + "• Muonekano na Ukurasa wa Mwanzo: njia za mkato, picha za usuli, hali ya hewa, mandhari ya AMOLED na ukungu wa moja kwa moja wa One UI.\n"
                + "• Faragha na Uhuru: ulinzi wa WebRTC/Fingerprint, Hali ya Siri kwa alama ya vidole na meneja wa nywila wa nje.",
                "Kidokezo: Unganisha Gemini API",
                "Fungua «Mipangilio → Msaidizi wa kuvinjari» na uweke ufunguo wa bure wa Gemini API kutoka Google AI Studio ili kuwasha muhtasari wa AI na tafsiri sahihi.",
                "",
                "",
                "Nimeelewa, tuanze!",
                "↓ Sogeza hadi chini"
            };
            default: return new String[] {
                "Welcome to SBrowserX",
                "★ Where to Start",
                "All mod controls live in Settings → SBrowserX. Open it to install extensions, customize your Start Page, appearance, privacy, and backups in a few taps.",
                "What's Already Built In",
                "• Chrome Extensions: install from the Chrome Web Store, .crx/.zip files, or the curated starter pack (uBlock Origin Lite, Bitwarden, SponsorBlock, etc.).\n"
                + "• Translator & AI Summary: 5 translation engines (Bing, Google, Yandex, DeepL, Gemini AI) plus instant page summaries in Browsing Assist.\n"
                + "• Look & Start Page: custom shortcuts, wallpapers, weather, AMOLED theme, and live One UI frosted blur.\n"
                + "• Privacy & Freedom: WebRTC/Fingerprint protection, biometric Secret Mode, and third-party password manager autofill.",
                "Tip: Connect Gemini API",
                "Open Settings → Browsing Assist and paste a free Gemini API key from Google AI Studio to unlock AI page summaries and the most accurate context-aware translations.",
                "",
                "",
                "Got it, let's go!",
                "↓ Scroll to the bottom"
            };
        }
    }
}
