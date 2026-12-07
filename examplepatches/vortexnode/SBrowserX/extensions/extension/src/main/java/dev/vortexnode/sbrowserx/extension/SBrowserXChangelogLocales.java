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
                    "v1.5.0",
                    "Оптимизация фоновых процессов, стеклянная иконка и кнопка «Домой»",
                    "• Отключены остаточные фоновые запросы и неиспользуемые сервисы Samsung для более быстрого запуска и экономии батареи.\n\n• Добавлена полупрозрачная стеклянная иконка приложения (выбирается при патче в Morphe Manager).\n\n• Исправлено долгое нажатие на кнопку «Домой» при любом имени пакета. Закрыт issue #43."
                },
                {
                    "v1.4.9",
                    "Установка сайтов как приложений (WebAPK) и системное имя браузера",
                    "• Полноценная автономная установка любых сайтов как отдельных Android-приложений (включая YouTube) прямо на устройстве, с тёмным экраном запуска без белых вспышек.\n\n• Исправлено системное отображение пользовательского имени приложения во всех списках Android и устранён сбой в настройках."
                },
                {
                    "v1.4.8",
                    "Video Assistant Pro, плавный зум и стабильность компактной панели",
                    "• Полноэкранный видеоплеер получил 11 скоростей от 0.25x до 4.0x, ускорение 2.0x по удержанию пальца, скачивание видео и потоков, открытие во внешнем плеере, скриншот кадра, повтор и таймер сна.\n\n• Убраны микрофризы при зуме щипком и прокрутке, а компактная адресная панель больше не пропадает после сворачивания и закрытия мини-окна видео. Закрыты issues: #6, #26, #40."
                },
                {
                    "v1.4.7",
                    "Папки на стартовой в стиле One UI, палитра цветов и долгое нажатие",
                    "• Полноценные папки для ярлыков на стартовой странице в стиле One UI 8.5/9 с переносом сайтов, изменением порядка и автосохранением в локальный и Google Drive бэкап.\n\n• Палитра One UI для каждой папки (образцы, 2D-спектр, прозрачность, Hex, RGB, 5 недавних цветов и сброс) и быстрое меню по долгому нажатию на свободное место стартовой.\n\n• Адаптивное светлое и тёмное стекло, векторные иконки One UI и обновлённое окно редактирования ярлыка. Закрыт issue #10."
                },
                {
                    "v1.4.6",
                    "Виджет погоды Hero, принудительный режим чтения, масштаб сайтов и закрытие последней вкладки",
                    "• Обновлён виджет погоды Hero с векторными иконками и опцией динамического фона, выровнена единая ширина элементов стартовой.\n\n• Добавлены принудительный режим чтения на любых сайтах, закрытие последней вкладки на стартовую и индивидуальный масштаб для каждого домена с сохранением в бэкап.\n\n• Выполнено полное дублирование настроек и бирюзовые индикаторы новинок. Закрыты issues: #24, #25, #32, #35."
                },
                {
                    "v1.4.5",
                    "Стартовая страница, погода, обои Samsung и стабильность расширений",
                    "• Верхняя поисковая строка в стандартном макете, живое переключение на стоковую стартовую Samsung и выбор «Обои и цвета Samsung».\n\n• Почасовой и дневной прогноз в крупном виджете погоды.\n\n• Исправлен краш при фоновом обновлении расширений, возвращён блюр статус-бара и улучшено светлое стекло. Закрыты issues: #16, #18, #19, #23."
                },
                {
                    "v1.4.4",
                    "Нативный тёмный режим Chromium, ярлыки в адресной строке и One UI 8",
                    "• Нативный тёмный режим Chromium Blink CIELAB без тонированного шейдера Samsung (VAX) и вуали NightDim + чистый AMOLED #000000.\n\n• Встроена защита иконок и логотипов, добавлены ярлыки в адресной строке и опциональный патч Dark Mode: Auto High Contrast.\n\n• Нативные тумблеры One UI 8 и бирюзовые точки новинок. Закрыты issues: #12, #14, #16, #17, #20."
                },
                {
                    "v1.4.3",
                    "Режим чтения в Custom Tabs и умный блюр",
                    "• Полноценный режим чтения во встроенных вкладках (Telegram, WhatsApp, Discord, Gmail и др.) с матовой панелью One UI.\n\n• Мгновенный запуск с чистой стартовой страницы без мигания прошлого сайта и плотный фон меню «...» без аппаратного размытия."
                },
                {
                    "v1.4.2",
                    "Ручной переключатель темы сайтов и стабильность стартовой",
                    "• Исправлено мгновенное переключение «Светлый/Тёмный» из меню «...» и добавлена защита логотипов в тёмной теме.\n\n• Улучшена читаемость панели «Дополнения» и работа с фоном."
                },
                {
                    "v1.4.1",
                    "Нативная стартовая страница и 3 стиля погоды",
                    "• Полностью нативная стартовая страница без мигания с бесшовными обоями в компактном режиме.\n\n• 3 стиля виджета погоды Open-Meteo, живые ползунки размера плиток, отступа и прозрачности стекла."
                }
            };
        }
        if ("uk".equals(lang)) {
            return new String[][] {
                {
                    "v1.5.0",
                    "Оптимізація фонових процесів, скляна іконка та кнопка «Додому»",
                    "• Вимкнено залишкові фонові запити та невикористовувані сервіси Samsung для швидшого запуску й економії заряду.\n\n• Додано напівпрозору скляну іконку програми (обирається під час патчу в Morphe Manager).\n\n• Виправлено довге натискання на кнопку «Додому» з будь-яким іменем пакета. Закрито issue #43."
                },
                {
                    "v1.4.9",
                    "Встановлення сайтів як програм (WebAPK) і системна назва браузера",
                    "• Повноцінне автономне встановлення будь-яких сайтів як окремих Android-програм (зокрема YouTube) прямо на пристрої з темним екраном запуску без білих спалахів.\n\n• Виправлено системне відображення власної назви браузера в усіх списках Android та усунуто збій у налаштуваннях."
                },
                {
                    "v1.4.8",
                    "Video Assistant Pro, плавний зум і стабільність компактної панелі",
                    "• Повноекранний відеоплеєр отримав 11 швидкостей від 0.25x до 4.0x, прискорення 2.0x при утриманні пальця, завантаження відео, зовнішній плеєр, знімок кадру, повтор і таймер сну.\n\n• Прибрано мікрофризи під час зуму щипком і прокрутки, а компактна адресна панель більше не зникає після згортання та закриття міні-вікна відео. Закрито issues: #6, #26, #40."
                },
                {
                    "v1.4.7",
                    "Папки на стартовій у стилі One UI, палітра кольорів і довге натискання",
                    "• Повноцінні папки для ярликів на стартовій у стилі One UI 8.5/9 з автозбереженням у локальний і Google Drive бекап.\n\n• Палітра One UI для кожної папки та швидке меню за довгим натисканням на вільне місце стартової.\n\n• Адаптивне світле і темне скло та векторні іконки One UI. Закрито issue #10."
                },
                {
                    "v1.4.6",
                    "Віджет погоди Hero, примусовий режим читання, масштаб сайтів і закриття останньої вкладки",
                    "• Оновлено віджет погоди Hero з векторними іконками та опцією динамічного фону, вирівняно ширину елементів стартової.\n\n• Додано примусовий режим читання на будь-яких сайтах, закриття останньої вкладки на стартову та індивідуальний масштаб для кожного домену з бекапом.\n\n• Повне дублювання налаштувань і бірюзові індикатори. Закрито issues: #24, #25, #32, #35."
                },
                {
                    "v1.4.5",
                    "Стартова сторінка, погода, шпалери Samsung і стабільність розширень",
                    "• Рядок пошуку в стандартному макеті, перемикач на рідну стартову Samsung і «Шпалери та кольори Samsung».\n\n• Погодинний та денний прогноз у великому віджеті погоди.\n\n• Виправлено збій під час фонового оновлення розширень, повернуто розмиття статус-бара. Закрито issues: #16, #18, #19, #23."
                },
                {
                    "v1.4.4",
                    "Нативний темний режим Chromium, ярлики в адресному рядку та One UI 8",
                    "• Нативний темний режим Chromium Blink CIELAB без шейдера Samsung (VAX) і NightDim + чистий AMOLED #000000.\n\n• Захист іконок вбудовано в основний патч темного режиму.\n\n• Ярлики в адресному рядку, опціональний патч Dark Mode: Auto High Contrast і системні перемикачі One UI 8. Закрито issues: #12, #14, #16, #17, #20."
                },
                {
                    "v1.4.3",
                    "Режим читання в Custom Tabs і розумне розмиття",
                    "• Режим читання у вбудованих вкладках (Telegram, WhatsApp, Discord тощо) із панеллю One UI.\n\n• Миттєвий чистий старт, дворядкові назви ярликів та щільний фон меню без апаратного розмиття."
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
                "v1.5.0",
                "Background optimization, translucent Glass icon & Home long-press",
                "• Disabled residual Samsung background telemetry, schedulers, and unused IPC services for faster startup and better battery life.\n\n• Added a translucent Glass app icon option in Morphe Manager.\n\n• Fixed long-pressing the Home button under any custom package name. Closed issue #43."
            },
            {
                "v1.4.9",
                "Install Websites as Standalone Apps (WebAPK) & Custom App Name Fix",
                "• Full on-device installation of any website as a standalone Android app (including YouTube) with a dark/AMOLED launch screen and zero white flashes.\n\n• Fixed system-wide custom app name display across Android Settings and Share menus, plus resolved a Settings crash."
            },
            {
                "v1.4.8",
                "Video Assistant Pro, smooth pinch-to-zoom & Compact Bar fix",
                "• Upgraded the fullscreen video player with 11 speeds (0.25x to 4.0x), hold-for-2x speed, smart video downloads, external player handoff, frame capture, loop, and sleep timer.\n\n• Eliminated pinch-to-zoom and scrolling micro-stutters and fixed the Compact address bar disappearing after returning from background or closing YouTube PiP. Closed issues: #6, #26, #40."
            },
            {
                "v1.4.7",
                "One UI Start Page folders, color picker & long-press menu",
                "• Full One UI 8.5/9 shortcut folders on the Start Page with moving, reordering, and automatic local & Google Drive backup.\n\n• Full One UI color picker per folder (swatches, 2D spectrum, opacity, Hex, RGB, 5 recent colors, reset) and a quick long-press menu on any empty space.\n\n• Adaptive light/dark glass dialogs and crisp One UI vector icons. Closed issue #10."
            },
            {
                "v1.4.6",
                "Hero weather redesign, Force Reader Mode, Per-Site Zoom & Close Last Tab to Start Page",
                "• Refreshed Hero weather card with vector icons, dynamic weather background toggle, and unified Start Page width.\n\n• Added Force Reader Mode, Close Last Tab to Start Page, and Per-Site Zoom with local and Google Drive backup.\n\n• Full settings parity and turquoise new-feature indicators. Closed issues: #24, #25, #32, #35."
            },
            {
                "v1.4.5",
                "Start Page, weather forecast, Samsung wallpapers & extension stability",
                "• Restored top search bar in standard layout, live toggle to stock Samsung Start Page and Samsung Wallpapers & Colors source.\n\n• Hourly & daily forecast in Hero weather widget.\n\n• Fixed background extension update crash, restored status bar blur and light glass readability. Closed issues: #16, #18, #19, #23."
            },
            {
                "v1.4.4",
                "Native Chromium Dark Mode, Address Bar Shortcuts & One UI 8",
                "• Native Chromium Blink CIELAB dark mode without Samsung's VAX tint or NightDim veil + True #000000 AMOLED.\n\n• Built-in icon and logo protection merged directly into the dark mode patch.\n\n• Optional Start Page shortcuts in the address bar, standalone Dark Mode: Auto High Contrast patch, and native One UI 8 switches. Closed issues: #12, #14, #16, #17, #20."
            },
            {
                "v1.4.3",
                "Custom Tabs Reader Mode & Smart Blur",
                "• Full Reader Mode inside Custom Tabs (Telegram, WhatsApp, Discord, Gmail, etc.) with a frosted One UI toolbar.\n\n• Instant clean Start Page launch without flashing the previous site and adaptive solid More menu fallback."
            },
            {
                "v1.4.2",
                "Manual Site Dark Mode Toggle & Start Page Stability",
                "• Instant Light/Dark switching from the '...' menu and icon/logo protection in Dark Mode."
            },
            {
                "v1.4.1",
                "Native Start Page & 3 Weather Styles",
                "• Rebuilt native zero-flicker Start Page, 3 Open-Meteo weather styles and live customization sliders."
            }
        };
    }

    public static String[] get(String lang) {
        if (lang == null) lang = "en";
        switch (lang) {
            case "ru": return new String[] {
                "Что нового в SBrowserX",
                "★ Стартовая страница, фавиконки и яркость видеоплеера",
                "В этом обновлении я сделал фирменную стартовую страницу ещё удобнее, исправил загрузку и вид иконок сайтов, добавил запоминание яркости в видеоплеере и закрыл сразу несколько заметных ошибок.\n\n• Свободное перемещение ярлыков и папок: зажмите плитку на ~0.4 сек и потяните в нужное место сетки. Если просто зажать и отпустить без сдвига, как и раньше откроется меню настроек.\n\n• Перенос в папки и обратно одним движением (как в One UI): удерживайте ярлык над папкой ~0.4 сек, чтобы она раскрылась прямо под пальцем и вы сразу поставили сайт на нужное место внутри. Чтобы вытащить сайт обратно на стартовую, просто зажмите его в папке и вытяните за пределы окна папки.",
                "Новые возможности и улучшенные иконки",
                "• Округлые фавиконки в едином стиле: все иконки сайтов на стартовой, в мини-сетке 2x2 на папках, внутри открытой папки и в карточке адресной строки получили аккуратные скруглённые углы в тон стеклянным плиткам.\n\n• Надёжная подгрузка иконок: добавлен многоуровневый поиск фавиконок (включая резервные сервисы, прямой поиск на сайте и проверку корневого домена), чтобы иконки стабильно загружались даже для сложных сайтов и зеркал.\n\n• Запоминание яркости видеоплеера: полноэкранный плеер теперь сохраняет последний выставленный уровень яркости и восстанавливает его в следующем видео. Новый тумблер доступен в «Полезные функции -> Видео» и автоматически сохраняется в локальный и Google Drive бэкап.",
                "Исправления и стабильность",
                "• Убран спам «Save sign-in info to Samsung Pass?»: если на устройстве системным сервисом автозаполнения выбран Samsung Pass, браузер больше не отправляет туда случайные формы со страниц. Сторонние менеджеры паролей (Bitwarden, 1Password, Proton Pass, KeePassDX, Google) продолжают работать как прежде.\n\n• Отключён повторный системный запрос доступа к Samsung Account после перезагрузки и в фоне без влияния на настройки браузера.\n\n• Ускорено открытие клавиатуры (убраны лишние системные проверки при фокусе на полях ввода и оптимизировано позиционирование карточки ярлыков) и устранено мерцание при запуске в плавающем окне на HyperOS 3.1.",
                "От меня",
                "Проект разрабатывается и поддерживается полностью бесплатно, своими силами и в свободное время. Буду очень благодарен за понимание и терпение, если на исправления или новые идеи уходит чуть больше времени.\n\nЕсли вы нашли ошибку или хотите предложить новую функцию, лучше всего писать в Issues на GitHub: в соцсетях и чатах приходит слишком много уведомлений, поэтому там легко что-то упустить. Спасибо, что пользуетесь SBrowserX и помогаете делать его лучше! 😊",
                "Спасибо, всё понятно",
                "↓ Пролистайте список до конца",
                "Закрытые issues",
                "• #49: Добавлено запоминание уровня яркости в полноэкранном видеоплеере с отдельным тумблером в настройках.\n\n• #48: Устранён спам всплывающим окном Samsung Pass на обычных страницах без форм входа.\n\n• #46: Исправлено мерцание и сбой запуска браузера в плавающем окне на HyperOS 3.1.\n\n• #45: Уменьшены задержки при открытии виртуальной клавиатуры в адресной строке и текстовых полях сайтов.",
            };
            case "uk": return new String[] {
                "Що нового в SBrowserX",
                "★ Стартова сторінка, фавіконки та яскравість відеоплеєра",
                "У цьому оновленні я зробив фірмову стартову сторінку ще зручнішою, виправив завантаження та вигляд іконок сайтів, додав запам'ятовування яскравості у відеоплеєрі та закрив кілька важливих помилок.\n\n• Вільне переміщення ярликів і папок: затисніть плитку та перетягніть у потрібне місце сітки. Якщо затиснути й відпустити без руху, як і раніше відкриється меню налаштувань.\n\n• Перенесення сайтів у папки перетягуванням: наведіть ярлик сайту на папку й відпустіть. Папка стала просторішою та одразу відкриється, щоб ви могли перемістити ярлик на потрібне місце всередині.",
                "Нові можливості та оновлені іконки",
                "• Округлі фавіконки в єдиному стилі: усі іконки сайтів на стартовій, у міні-сітці 2x2 папок, усередині відкритої папки та в картці адресного рядка отримали м'які закруглені кути.\n\n• Надійне завантаження іконок: додано багаторівневий пошук фавіконок із резервними сервісами для складних сайтів і дзеркал.\n\n• Запам'ятовування яскравості відеоплеєра: повноекранний плеєр зберігає останній рівень яскравості. Новий перемикач доступний у «Корисні функції -> Відео» та автоматично входить у локальний і Google Drive бекап.",
                "Виправлення та стабільність",
                "• Прибрано спам «Save sign-in info to Samsung Pass?» на звичайних сторінках без форм входу; сторонні менеджери паролів (Bitwarden, 1Password, Proton Pass, KeePassDX, Google) працюють без змін.\n\n• Вимкнено повторний фоновий запит доступу до Samsung Account.\n\n• Пришвидшено відкриття клавіатури та усунено мерехтіння під час запуску в плаваючому вікні на HyperOS 3.1.",
                "Від мене",
                "Проєкт розробляється та підтримується повністю безкоштовно, власними силами й у вільний час. Буду дуже вдячний за розуміння і терпіння, якщо на виправлення чи нові ідеї йде трохи більше часу.\n\nЯкщо ви знайшли помилку або хочете запропонувати нову функцію, найкраще писати в Issues на GitHub: у соцмережах і чатах занадто багато сповіщень, тому там легко щось пропустити. Дякую, що користуєтеся SBrowserX і допомагаєте робити його кращим! 😊",
                "Дякую, все зрозуміло",
                "↓ Прогорніть список до кінця",
                "Закриті issues",
                "• #49: Додано запам'ятовування яскравості в повноекранному відеоплеєрі.\n\n• #48: Усунено спам вікном Samsung Pass на звичайних сторінках.\n\n• #46: Виправлено мерехтіння та збій запуску в плаваючому вікні на HyperOS 3.1.\n\n• #45: Зменшено затримки під час відкриття клавіатури.",
            };
            case "es": return new String[] {
                "Novedades en SBrowserX",
                "★ Arrastrar accesos y carpetas, iconos redondeados y brillo del vídeo",
                "En esta actualización he mejorado la página de inicio, corregido los favicons y añadido memoria de brillo en el reproductor de vídeo.\n\n• Reordenación libre: mantén pulsado un acceso o carpeta y arrástralo a otra posición. Si sueltas sin moverlo, se abre el menú de opciones.\n\n• Arrastrar sitios a carpetas: suelta un sitio sobre una carpeta para añadirlo; la carpeta se abre automáticamente con más espacio para colocarlo donde quieras.",
                "Novedades e iconos mejorados",
                "• Iconos redondeados uniformes en la página de inicio, carpetas y barra de direcciones.\n\n• Carga de favicons mejorada con múltiples fuentes de respaldo.\n\n• Recordar brillo del vídeo en pantalla completa desde Funciones útiles -> Vídeo (incluido en copias de seguridad).",
                "Correcciones y estabilidad",
                "• Eliminados los avisos repetitivos de Samsung Pass en páginas sin inicio de sesión, manteniendo intactos Bitwarden y otros gestores.\n\n• Desactivadas las solicitudes en segundo plano de Samsung Account.\n\n• Menor retraso al abrir el teclado y mejor estabilidad en ventanas flotantes en HyperOS 3.1.",
                "De mi parte",
                "Este proyecto se desarrolla y mantiene totalmente gratis, por mi cuenta y en mi tiempo libre. Agradezco mucho tu comprensión y paciencia cuando las correcciones o nuevas ideas toman un poco más de tiempo.\n\nSi encuentras un error o quieres sugerir una función, el mejor lugar es GitHub Issues. ¡Gracias por usar SBrowserX y ayudar a mejorarlo! 😊",
                "Entendido, gracias",
                "↓ Desplázate hasta el final",
                "Issues cerrados",
                "• #49: Memoria de brillo en el reproductor de vídeo.\n\n• #48: Corregidos los avisos repetitivos de Samsung Pass.\n\n• #46: Corregido el parpadeo en ventana flotante en HyperOS 3.1.\n\n• #45: Reducido el retraso al abrir el teclado.",
            };
            case "pt": return new String[] {
                "Novidades no SBrowserX",
                "★ Arrastar atalhos e pastas, ícones arredondados e brilho do vídeo",
                "Nesta atualização melhorei a página inicial, corrigi os favicons e adicionei memória de brilho no player de vídeo.\n\n• Reorganização livre: pressione e arraste atalhos ou pastas pela grade. Soltar sem mover continua abrindo o menu de opções.\n\n• Arrastar sites para pastas: solte um site sobre uma pasta; ela abre automaticamente com mais espaço para posicioná-lo onde quiser.",
                "Novos recursos e ícones",
                "• Ícones arredondados uniformes na página inicial, pastas e barra de endereços.\n\n• Carregamento de favicons aprimorado com fontes alternativas.\n\n• Lembrar brilho do vídeo em tela cheia em Recursos úteis -> Vídeo (salvo no backup local e Google Drive).",
                "Correções e estabilidade",
                "• Removidos os avisos repetidos do Samsung Pass em páginas sem login, mantendo Bitwarden e outros gerenciadores funcionando.\n\n• Desativadas solicitações em segundo plano da Samsung Account.\n\n• Menor atraso ao abrir o teclado e mais estabilidade em janela flutuante no HyperOS 3.1.",
                "De mim",
                "Este projeto é desenvolvido e mantido totalmente de graça, por conta própria e no meu tempo livre. Agradeço muito pela compreensão e paciência quando correções ou novas ideias levam um pouco mais de tempo.\n\nSe encontrar um bug ou quiser sugerir algo, o melhor lugar é o GitHub Issues. Obrigado por usar o SBrowserX e ajudar a melhorá-lo! 😊",
                "Entendi, obrigado",
                "↓ Role até o final",
                "Issues fechados",
                "• #49: Memória de brilho no player de vídeo.\n\n• #48: Corrigido spam do Samsung Pass em páginas comuns.\n\n• #46: Corrigida instabilidade em janela flutuante no HyperOS 3.1.\n\n• #45: Reduzido o atraso ao abrir o teclado.",
            };
            case "de": return new String[] {
                "Neu in SBrowserX",
                "★ Drag-and-Drop auf der Startseite, runde Icons & Videohelligkeit",
                "In diesem Update habe ich die Startseite verbessert, fehlende Favicons behoben und eine Helligkeitsspeicherung für den Videoplayer hinzugefügt.\n\n• Freies Verschieben von Verknüpfungen und Ordnern durch Gedrückthalten und Ziehen. Halten ohne Bewegen öffnet wie gewohnt das Menü.\n\n• Websites direkt in Ordner ziehen: Beim Ablegen öffnet sich der größere Ordner automatisch zum direkten Platzieren.",
                "Neue Funktionen & verbesserte Icons",
                "• Einheitlich abgerundete Website-Icons auf Startseite, in Ordnern und in der Adressleiste.\n\n• Zuverlässigeres Laden von Favicons über mehrere Fallback-Quellen.\n\n• Videohelligkeit merken unter Nützliche Funktionen -> Video (automatisch im Backup enthalten).",
                "Fehlerbehebungen & Stabilität",
                "• Wiederholte Samsung-Pass-Popups auf normalen Seiten behoben; Drittanbieter-Passwortmanager (Bitwarden usw.) bleiben voll funktionsfähig.\n\n• Hintergrund-Zugriffsanfragen für Samsung Account deaktiviert.\n\n• Verzögerung beim Öffnen der Tastatur reduziert und Schwebefenster-Ruckeln unter HyperOS 3.1 behoben.",
                "Von mir",
                "Dieses Projekt entwickle und pflege ich komplett kostenlos, allein und in meiner Freizeit. Vielen Dank für dein Verständnis und deine Geduld, wenn Korrekturen oder neue Ideen etwas mehr Zeit brauchen.\n\nWenn du einen Fehler findest oder eine Idee hast, melde sie am besten in GitHub Issues. Danke, dass du SBrowserX nutzt und besser machst! 😊",
                "Verstanden, danke",
                "↓ Bis zum Ende scrollen",
                "Geschlossene Issues",
                "• #49: Videoplayer merkt sich die letzte Helligkeit.\n\n• #48: Samsung-Pass-Spam auf Nicht-Login-Seiten behoben.\n\n• #46: Schwebefenster-Ruckeln unter HyperOS 3.1 behoben.\n\n• #45: Tastatur-Verzögerung reduziert.",
            };
            case "fr": return new String[] {
                "Nouveautés de SBrowserX",
                "★ Glisser-déposer sur l'accueil, icônes arrondies et luminosité vidéo",
                "Dans cette mise à jour j'ai amélioré la page d'accueil, corrigé les favicons et ajouté la mémorisation de la luminosité vidéo.\n\n• Réorganisation libre par appui long et glisser pour les raccourcis et dossiers. Relâcher sans bouger ouvre toujours le menu.\n\n• Glisser un site dans un dossier : le dossier plus spacieux s'ouvre automatiquement pour placer le raccourci où vous voulez.",
                "Nouveautés et icônes",
                "• Icônes arrondies uniformes sur l'accueil, les dossiers et la barre d'adresse.\n\n• Chargement multi-sources des favicons pour les sites manquants.\n\n• Mémoriser la luminosité vidéo dans Fonctions utiles -> Vidéo (inclus dans la sauvegarde).",
                "Corrections et stabilité",
                "• Suppression des fenêtres Samsung Pass intempestives sur les pages sans connexion tout en préservant Bitwarden et autres gestionnaires.\n\n• Désactivation des demandes d'accès Samsung Account en arrière-plan.\n\n• Ouverture du clavier plus fluide et stabilité accrue en fenêtre flottante sous HyperOS 3.1.",
                "De ma part",
                "Ce projet est développé et maintenu entièrement gratuitement, seul et sur mon temps libre. Merci infiniment pour votre compréhension et votre patience lorsque les correctifs ou nouvelles idées prennent un peu plus de temps.\n\nSi vous trouvez un bug ou souhaitez proposer une idée, le meilleur endroit reste GitHub Issues. Merci d'utiliser SBrowserX et de m'aider à l'améliorer ! 😊",
                "Compris, merci",
                "↓ Faites défiler jusqu'en bas",
                "Issues fermés",
                "• #49: Mémorisation de la luminosité du lecteur vidéo.\n\n• #48: Correction des popups Samsung Pass sur les pages ordinaires.\n\n• #46: Correction du scintillement en fenêtre flottante sous HyperOS 3.1.\n\n• #45: Réduction du délai d'ouverture du clavier.",
            };
            case "it": return new String[] {
                "Novità in SBrowserX",
                "★ Trascinamento su Home, icone arrotondate e luminosità video",
                "In questo aggiornamento ho migliorato la pagina iniziale, sistemato le favicon e aggiunto la memoria della luminosità video.\n\n• Riordino libero trascinando scorciatoie e cartelle con pressione prolungata. Rilasciando senza spostare si apre il menu.\n\n• Trascina i siti nelle cartelle: la cartella più ampia si apre automaticamente per posizionare il collegamento dove preferisci.",
                "Novità e icone migliorate",
                "• Favicon arrotondate uniformi su Home, cartelle e barra degli indirizzi.\n\n• Caricamento favicon multi-sorgente più affidabile.\n\n• Ricorda luminosità video in Funzioni utili -> Video (salvato nel backup).",
                "Correzioni e stabilità",
                "• Eliminati i popup ripetuti di Samsung Pass su pagine senza login, mantenendo funzionanti Bitwarden e altri gestori.\n\n• Disattivate le richieste di accesso Samsung Account in background.\n\n• Ridotto il ritardo della tastiera e migliorata la stabilità della finestra mobile su HyperOS 3.1.",
                "Da parte mia",
                "Questo progetto è sviluppato e mantenuto completamente gratis, da solo e nel mio tempo libero. Grazie di cuore per la comprensione e la pazienza quando correzioni o nuove idee richiedono un po' più di tempo.\n\nSe trovi un bug o vuoi proporre una funzione, il posto migliore è GitHub Issues. Grazie per usare SBrowserX e aiutarmi a migliorarlo! 😊",
                "Capito, grazie",
                "↓ Scorri fino in fondo",
                "Issues chiusi",
                "• #49: Memoria luminosità nel lettore video.\n\n• #48: Risolti i popup Samsung Pass su pagine normali.\n\n• #46: Risolto il problema della finestra mobile su HyperOS 3.1.\n\n• #45: Ridotto il ritardo all'apertura della tastiera.",
            };
            case "pl": return new String[] {
                "Co nowego w SBrowserX",
                "★ Przeciąganie skrótów i folderów, zaokrąglone ikony i jasność wideo",
                "W tej aktualizacji ulepszyłem stronę startową, poprawiłem ładowanie ikon i dodałem zapamiętywanie jasności odtwarzacza wideo.\n\n• Swobodne przesuwanie skrótów i folderów przez przytrzymanie i przeciągnięcie. Przytrzymanie bez ruchu nadal otwiera menu.\n\n• Przeciąganie stron do folderów: po upuszczeniu większy folder otwiera się automatycznie, aby ustawić skrót w wybranym miejscu.",
                "Nowości i ulepszone ikony",
                "• Jednolicie zaokrąglone ikony stron na startowej, w folderach i pasku adresu.\n\n• Wielostopniowe pobieranie brakujących favikon.\n\n• Zapamiętywanie jasności wideo w Przydatne funkcje -> Wideo (zapisywane w kopii zapasowej).",
                "Poprawki i stabilność",
                "• Usunięto powtarzające się okna Samsung Pass na zwykłych stronach przy zachowaniu działania Bitwarden i innych menedżerów.\n\n• Wyłączono żądania dostępu Samsung Account w tle.\n\n• Szybsze otwieranie klawiatury i stabilniejsze okno pływające na HyperOS 3.1.",
                "Ode mnie",
                "Projekt rozwijam i utrzymuję całkowicie za darmo, samodzielnie i w wolnym czasie. Bardzo dziękuję za wyrozumiałość i cierpliwość, gdy poprawki lub nowe pomysły wymagają nieco więcej czasu.\n\nJeśli znajdziesz błąd lub chcesz zaproponować funkcję, najlepiej napisz w GitHub Issues. Dziękuję za korzystanie z SBrowserX! 😊",
                "Rozumiem, dzięki",
                "↓ Przewiń do końca",
                "Zamknięte issues",
                "• #49: Zapamiętywanie jasności w odtwarzaczu wideo.\n\n• #48: Usunięto spam Samsung Pass na stronach bez logowania.\n\n• #46: Poprawiono okno pływające na HyperOS 3.1.\n\n• #45: Zmniejszono opóźnienie otwierania klawiatury.",
            };
            case "tr": return new String[] {
                "SBrowserX Yenilikleri",
                "★ Kısayol sürükleme, yuvarlatılmış simgeler ve video parlaklığı",
                "Bu güncellemede başlangıç sayfasını geliştirdim, eksik site simgelerini düzelttim ve video oynatıcı parlaklık hafızası ekledim.\n\n• Kısayol ve klasörleri basılı tutup sürükleyerek serbestçe sıralama. Hareket ettirmeden bırakmak ayar menüsünü açar.\n\n• Siteleri klasöre sürükleme: klasör daha geniş açılır ve kısayolu istediğiniz yere yerleştirebilirsiniz.",
                "Yeni Özellikler ve Simgeler",
                "• Başlangıç sayfası, klasörler ve adres çubuğunda uyumlu yuvarlatılmış site simgeleri.\n\n• Çok kaynaklı favicon yükleme ile eksik simgeler düzeltildi.\n\n• Yararlı özellikler -> Video altında video parlaklığını hatırlama (yedeklemeye dahil).",
                "Düzeltmeler ve Kararlılık",
                "• Giriş formu olmayan sayfalarda Samsung Pass açılır pencere spamı giderildi; Bitwarden ve diğer parola yöneticileri sorunsuz çalışır.\n\n• Arka plandaki Samsung Account erişim istekleri kapatıldı.\n\n• Klavye açılma gecikmesi azaltıldı ve HyperOS 3.1 yüzer pencere titremesi giderildi.",
                "Benden",
                "Bu projeyi tamamen ücretsiz, tek başıma ve boş zamanlarımda geliştirip sürdürüyorum. Düzeltmeler veya yeni fikirler biraz zaman aldığında gösterdiğiniz anlayış ve sabır için çok teşekkür ederim.\n\nBir hata bulursan veya önerin varsa en iyi yer GitHub Issues. SBrowserX'i kullandığın ve geliştirmeme yardım ettiğin için teşekkürler! 😊",
                "Anladım, teşekkürler",
                "↓ Devam etmek için aşağı kaydırın",
                "Kapatılan issues",
                "• #49: Tam ekran video oynatıcı parlaklık hafızası eklendi.\n\n• #48: Samsung Pass gereksiz kaydetme uyarıları giderildi.\n\n• #46: HyperOS 3.1 yüzer pencere sorunu düzeltildi.\n\n• #45: Klavye açılma gecikmesi azaltıldı.",
            };
            case "ar": return new String[] {
                "الجديد في SBrowserX",
                "★ سحب الاختصارات والمجلدات، أيقونات دائرية وسطوع الفيديو",
                "في هذا التحديث طورت الصفحة الرئيسية وأصلحت تحميل الأيقونات وأضفت تذكر سطوع مشغل الفيديو.\n\n• إعادة ترتيب حرة بالضغط المطول والسحب للاختصارات والمجلدات، مع بقاء قائمة الإعدادات عند الإفلات بدون تحريك.\n\n• سحب المواقع مباشرة إلى المجلدات: يُفتح المجلد الأكبر تلقائياً لوضع الاختصار في المكان المطلوب.",
                "ميزات جديدة وأيقونات محسنة",
                "• زوايا دائرية موحدة لجميع أيقونات المواقع في الصفحة الرئيسية والمجلدات وشريط العناوين.\n\n• تحميل أيقونات متعدد المصادر للمواقع التي لم تكن تظهر أيقوناتها.\n\n• تذكر سطوع الفيديو في الميزات المفيدة -> الفيديو (يُحفظ تلقائياً في النسخ الاحتياطي).",
                "إصلاحات واستقرار",
                "• إيقاف نوافذ Samsung Pass المتكررة في الصفحات العادية مع استمرار عمل Bitwarden ومديري كلمات المرور.\n\n• تعطيل طلبات الوصول الخلفية لحساب Samsung Account.\n\n• تقليل تأخر فتح لوحة المفاتيح وتحسين النافذة العائمة على HyperOS 3.1.",
                "مني",
                "أطور هذا المشروع وأدعمه مجاناً بالكامل بمجهودي الشخصي وفي وقت فراغي. أقدر جداً تفهمكم وصبركم عندما تستغرق الإصلاحات أو الأفكار الجديدة وقتاً إضافياً.\n\nإذا وجدت مشكلة أو لديك اقتراح، فأفضل مكان هو GitHub Issues. شكراً لاستخدامك SBrowserX ومساعدتك في تحسينه! 😊",
                "حسناً، شكراً",
                "↓ مرر للأسفل للمتابعة",
                "Issues المغلقة",
                "• #49: إضافة تذكر سطوع مشغل الفيديو.\n\n• #48: إيقاف نوافذ Samsung Pass المزعجة.\n\n• #46: إصلاح اهتزاز النافذة العائمة على HyperOS 3.1.\n\n• #45: تقليل تأخر ظهور لوحة المفاتيح.",
            };
            case "fa": return new String[] {
                "تغییرات جدید SBrowserX",
                "★ جابه‌جایی میانبرها، آیکون‌های گرد و حافظه روشنایی ویدیو",
                "در این نسخه صفحه شروع را بهبود دادم، بارگذاری آیکون‌ها را اصلاح کردم و ذخیره روشنایی پخش‌کننده ویدیو را اضافه کردم.\n\n• چیدمان آزاد با نگه داشتن و کشیدن میانبرها و پوشه‌ها؛ رها کردن بدون حرکت همچنان منوی تنظیمات را باز می‌کند.\n\n• کشیدن سایت به داخل پوشه: پوشه بزرگ‌تر به‌طور خودکار باز می‌شود تا میانبر را در جای دلخواه قرار دهید.",
                "قابلیت‌های جدید و آیکون‌ها",
                "• گوشه‌های گرد یکدست برای تمام آیکون‌های سایت در صفحه شروع، پوشه‌ها و نوار آدرس.\n\n• بارگذاری چندمنبعی آیکون سایت‌ها.\n\n• به خاطر سپردن روشنایی ویدیو در ویژگی‌های مفید -> ویدیو (ذخیره در بکاپ).",
                "رفع خطاها و پایداری",
                "• حذف پنجره‌های تکراری Samsung Pass در صفحات عادی در حالی که Bitwarden و سایر مدیران رمز عبور بدون مشکل کار می‌کنند.\n\n• غیرفعال شدن درخواست‌های پس‌زمینه Samsung Account.\n\n• کاهش تاخیر باز شدن کیبورد و رفع لرزش پنجره شناور در HyperOS 3.1.",
                "از طرف من",
                "این پروژه را کاملاً رایگان، به تنهایی و در وقت آزادم توسعه می دهم. از درک و صبوری شما وقتی رفع خطاها یا ایده های جدید کمی بیشتر زمان می برد صمیمانه سپاسگزارم.\n\nبرای گزارش خطا یا پیشنهاد، بهترین جا GitHub Issues است. ممنون که از SBrowserX استفاده می کنید! 😊",
                "متوجه شدم، ممنون",
                "↓ برای ادامه به پایین بروید",
                "Issues بسته شده",
                "• #49: اضافه شدن حافظه روشنایی پخش‌کننده ویدیو.\n\n• #48: رفع پیام‌های تکراری Samsung Pass.\n\n• #46: رفع مشکل پنجره شناور در HyperOS 3.1.\n\n• #45: کاهش تاخیر باز شدن کیبورد.",
            };
            case "hi": return new String[] {
                "SBrowserX में नया क्या है",
                "★ शॉर्टकट ड्रैग-एंड-ड्रॉप, गोल आइकन और वीडियो ब्राइटनेस",
                "इस अपडेट में मैंने स्टार्ट पेज को बेहतर बनाया, साइट आइकन लोडिंग ठीक की और वीडियो प्लेयर ब्राइटनेस मेमोरी जोड़ी।\n\n• शॉर्टकट और फ़ोल्डर को दबाकर खींचें और कहीं भी रखें; बिना हिलाए छोड़ने पर पहले जैसा सेटिंग्स मेन्यू खुलता है।\n\n• साइट को फ़ोल्डर में खींचकर छोड़ें: बड़ा फ़ोल्डर अपने आप खुल जाता है ताकि आप शॉर्टकट को सही जगह रख सकें।",
                "नई सुविधाएं और बेहतर आइकन",
                "• स्टार्ट पेज, फ़ोल्डर और एड्रेस बार में सभी वेबसाइट आइकन अब एक समान गोल कोनों के साथ दिखते हैं।\n\n• मल्टी-सोर्स फ़ेविकॉन लोडर से छूटे हुए आइकन भी लोड होते हैं।\n\n• फ़ुलस्क्रीन वीडियो प्लेयर अब अंतिम ब्राइटनेस याद रखता है (बैकअप में स्वतः शामिल)।",
                "सुधार और स्थिरता",
                "• सामान्य पेजों पर बार-बार आने वाला Samsung Pass पॉपअप बंद किया गया, जबकि Bitwarden व अन्य पासवर्ड मैनेजर सामान्य रूप से काम करते हैं।\n\n• बैकग्राउंड Samsung Account एक्सेस प्रॉम्प्ट बंद किए गए।\n\n• कीबोर्ड खुलने की देरी कम की गई और HyperOS 3.1 फ़्लोटिंग विंडो झिलमिलाहट ठीक की गई।",
                "मेरी तरफ से",
                "मैं यह प्रोजेक्ट पूरी तरह मुफ्त, अकेले और अपने खाली समय में बनाता व संभालता हूं। सुधार या नए फीचर्स में थोड़ा समय लगने पर आपकी समझदारी और धैर्य के लिए दिल से धन्यवाद।\n\nबग या सुझाव के लिए सबसे अच्छी जगह GitHub Issues है। SBrowserX इस्तेमाल करने के लिए धन्यवाद! 😊",
                "समझ गया, धन्यवाद",
                "↓ आगे बढ़ने के लिए नीचे स्क्रॉल करें",
                "बंद किए गए issues",
                "• #49: वीडियो प्लेयर ब्राइटनेस मेमोरी जोड़ी गई।\n\n• #48: Samsung Pass स्पैम पॉपअप ठीक किया गया।\n\n• #46: HyperOS 3.1 फ़्लोटिंग विंडो समस्या ठीक की गई।\n\n• #45: कीबोर्ड खुलने में देरी कम की गई।",
            };
            case "zh": return new String[] {
                "SBrowserX 更新日志",
                "★ 起始页自由拖拽、圆角图标与视频亮度记忆",
                "本次更新优化了自定义起始页，修复了缺失与直角图标问题，新增视频播放器亮度记忆并修复了多项错误。\n\n• 自由拖拽排序：长按快捷方式或文件夹即可拖动调整位置；原地松手仍会打开设置菜单。\n\n• 拖入文件夹：将网站拖到文件夹上松手即可加入，更大的文件夹窗口会自动展开以便调整内部顺序。",
                "新功能与图标优化",
                "• 统一圆角图标：起始页、文件夹预览、文件夹内部及地址栏快捷方式图标均采用柔和圆角。\n\n• 多源图标加载：新增备用图标源与站点直取，大幅提升图标加载成功率。\n\n• 记住视频亮度：全屏播放器会记忆上次亮度，可在「实用功能 -> 视频」中开关（自动同步至备份）。",
                "问题修复与稳定性",
                "• 修复普通网页反复弹出 Samsung Pass 保存提示的问题，同时保留 Bitwarden 等第三方密码管理器正常使用。\n\n• 禁用后台 Samsung Account 权限请求弹窗。\n\n• 降低键盘弹出延迟，并修复 HyperOS 3.1 悬浮窗启动闪烁问题。",
                "来自作者",
                "本项目由我利用业余时间独立且完全免费地开发和维护。当修复问题或实现新想法需要多一点时间时，非常感谢大家的理解与耐心等待。\n\n如发现问题或有功能建议，欢迎在 GitHub Issues 提交。感谢使用 SBrowserX 并帮助它变得更好！😊",
                "知道了，谢谢",
                "↓ 请向下滚动到底部",
                "已关闭的 issues",
                "• #49: 新增全屏视频播放器亮度记忆功能。\n\n• #48: 修复非登录页面的 Samsung Pass 弹窗干扰。\n\n• #46: 修复 HyperOS 3.1 悬浮窗启动闪烁问题。\n\n• #45: 优化虚拟键盘弹出延迟。",
            };
            case "ja": return new String[] {
                "SBrowserX の新機能",
                "★ スタートページのドラッグ移動・角丸アイコン・動画の明るさ記憶",
                "今回のアップデートではスタートページの操作性を強化し、ファビコン表示と動画プレーヤーの明るさ記憶を追加しました。\n\n• ショートカットとフォルダの自由な並べ替え：長押ししてドラッグで移動、動かさず離すと設定メニューが開きます。\n\n• フォルダへのドロップ：サイトをフォルダに落とすと広くなったフォルダが自動で開き、内部でも自由に並べ替えできます。",
                "新機能とアイコン改善",
                "• すべてのサイトアイコンをガラスタイルに合わせた滑らかな角丸に統一。\n\n• 複数ソースのフォールバック読み込みで未表示だったファビコンを改善。\n\n• 全画面動画プレーヤーの明るさ記憶を「便利な機能 -> 動画」に追加（バックアップ対応）。",
                "修正と安定性",
                "• ログイン画面以外での Samsung Pass ポップアップ連発を修正（Bitwarden 等のパスワード管理はそのまま動作）。\n\n• バックグラウンドの Samsung Account アクセス要求を無効化。\n\n• キーボード表示の遅延軽減と HyperOS 3.1 フローティングウィンドウのちらつきを修正。",
                "作者より",
                "このプロジェクトは空き時間を使い、個人で完全無料にて開発・維持しています。修正や新機能に少し時間がかかることもありますが、ご理解と温かいお待ちに心から感謝します。\n\n不具合報告や機能提案は GitHub Issues へお寄せください。SBrowserX をお使いいただきありがとうございます！😊",
                "わかりました",
                "↓ 下までスクロールしてください",
                "解決済みの issues",
                "• #49: 動画プレーヤーの明るさ記憶機能を追加。\n\n• #48: Samsung Pass の誤ポップアップを修正。\n\n• #46: HyperOS 3.1 フローティングウィンドウの不具合を修正。\n\n• #45: キーボード表示の遅延を改善。",
            };
            case "ko": return new String[] {
                "SBrowserX 새로운 기능",
                "★ 시작 페이지 드래그 정렬, 둥근 아이콘 및 동영상 밝기 기억",
                "이번 업데이트에서는 시작 페이지 편집성을 높이고 파비콘 로딩과 동영상 플레이어 밝기 기억 기능을 추가했습니다.\n\n• 바로가기 및 폴더 자유 이동: 길게 눌러 드래그해 순서를 바꾸고, 움직이지 않고 떼면 기존 설정 메뉴가 열립니다.\n\n• 폴더로 드래그 추가: 사이트를 폴더에 놓으면 더 넓어진 폴더 창이 자동으로 열려 내부 위치도 바로 정리할 수 있습니다.",
                "새 기능 및 아이콘 개선",
                "• 시작 페이지, 폴더 미리보기, 열린 폴더 및 주소창 카드의 모든 아이콘에 균일한 둥근 모서리 적용.\n\n• 다중 소스 파비콘 로더로 누락되던 사이트 아이콘 개선.\n\n• 유용한 기능 -> 동영상에 동영상 밝기 기억 토글 추가(백업 자동 포함).",
                "수정 및 안정성",
                "• 일반 페이지에서 반복되던 Samsung Pass 팝업 문제를 수정했으며 Bitwarden 등 타사 비밀번호 관리자는 정상 작동합니다.\n\n• 백그라운드 Samsung Account 접근 요청 팝업 비활성화.\n\n• 키보드 열림 지연 개선 및 HyperOS 3.1 플로팅 창 깜박임 수정.",
                "개발자 한마디",
                "이 프로젝트는 여가 시간에 혼자서 완전 무료로 개발하고 유지하고 있습니다. 수정이나 새 아이디어에 시간이 조금 더 걸리더라도 너그러이 이해하고 기다려 주셔서 진심으로 감사합니다.\n\n버그 제보나 기능 제안은 GitHub Issues에 남겨 주세요. SBrowserX를 사용해 주셔서 감사합니다! 😊",
                "확인했습니다",
                "↓ 끝까지 아래로 스크롤하세요",
                "해결된 issues",
                "• #49: 전체 화면 동영상 플레이어 밝기 기억 기능 추가.\n\n• #48: 일반 페이지의 Samsung Pass 반복 팝업 수정.\n\n• #46: HyperOS 3.1 플로팅 창 오류 수정.\n\n• #45: 키보드 열림 지연 개선.",
            };
            case "id": return new String[] {
                "Yang Baru di SBrowserX",
                "★ Seret pintasan & folder, ikon membulat, dan kecerahan video",
                "Pada pembaruan ini saya meningkatkan halaman awal, memperbaiki favicon, dan menambahkan pengingat kecerahan pemutar video.\n\n• Atur ulang bebas dengan tekan lama dan seret pintasan atau folder; melepas tanpa menggeser tetap membuka menu.\n\n• Seret situs ke folder: jendela folder yang lebih lega otomatis terbuka agar Anda bisa langsung mengatur posisinya.",
                "Fitur Baru & Ikon Lebih Rapi",
                "• Sudut membulat seragam untuk semua ikon situs di halaman awal, folder, dan bilah alamat.\n\n• Pengambilan favicon multi-sumber agar ikon yang sebelumnya kosong dapat dimuat.\n\n• Ingat kecerahan video di Fitur berguna -> Video (otomatis tersimpan di cadangan).",
                "Perbaikan & Stabilitas",
                "• Menghentikan popup Samsung Pass berulang di halaman biasa sambil menjaga Bitwarden dan pengelola sandi lain tetap berfungsi.\n\n• Menonaktifkan permintaan akses Samsung Account di latar belakang.\n\n• Mengurangi jeda saat membuka keyboard dan memperbaiki kedipan jendela mengambang di HyperOS 3.1.",
                "Dari saya",
                "Proyek ini saya kembangkan dan rawat sepenuhnya gratis, sendiri, dan di waktu luang. Terima kasih banyak atas pengertian dan kesabarannya jika perbaikan atau ide baru butuh sedikit waktu lebih.\n\nJika menemukan bug atau punya saran, tempat terbaik adalah GitHub Issues. Terima kasih telah menggunakan SBrowserX! 😊",
                "Mengerti, terima kasih",
                "↓ Gulir ke bawah untuk melanjutkan",
                "Issues yang ditutup",
                "• #49: Menambahkan pengingat kecerahan pemutar video.\n\n• #48: Memperbaiki popup Samsung Pass berulang.\n\n• #46: Memperbaiki kedipan jendela mengambang di HyperOS 3.1.\n\n• #45: Mengurangi jeda pembukaan keyboard.",
            };
            case "vi": return new String[] {
                "Có gì mới trong SBrowserX",
                "★ Kéo thả lối tắt & thư mục, biểu tượng bo tròn và độ sáng video",
                "Trong bản cập nhật này tôi đã nâng cấp trang bắt đầu, sửa lỗi thiếu biểu tượng trang web và thêm ghi nhớ độ sáng trình phát video.\n\n• Kéo thả tự do để sắp xếp lối tắt và thư mục; nhấn giữ rồi thả tại chỗ vẫn mở menu cài đặt.\n\n• Kéo trang web vào thư mục: cửa sổ thư mục rộng hơn sẽ tự động mở để bạn đặt đúng vị trí mong muốn.",
                "Tính năng mới & Biểu tượng",
                "• Bo tròn đồng nhất cho toàn bộ biểu tượng trang web trên trang bắt đầu, thư mục và thanh địa chỉ.\n\n• Tải favicon đa nguồn giúp hiển thị ổn định các biểu tượng trước đây bị thiếu.\n\n• Nhớ độ sáng video trong Tính năng hữu ích -> Video (tự động lưu vào bản sao lưu).",
                "Sửa lỗi & Ổn định",
                "• Dừng thông báo Samsung Pass lặp lại trên các trang không đăng nhập, vẫn giữ Bitwarden và trình quản lý mật khẩu khác hoạt động bình thường.\n\n• Tắt yêu cầu quyền truy cập Samsung Account chạy nền.\n\n• Giảm độ trễ mở bàn phím và khắc phục nhấp nháy cửa sổ nổi trên HyperOS 3.1.",
                "Từ tôi",
                "Dự án này được tôi phát triển và duy trì hoàn toàn miễn phí, một mình và trong thời gian rảnh. Cảm ơn bạn rất nhiều vì sự thông cảm và kiên nhẫn khi các bản sửa lỗi hoặc ý tưởng mới cần thêm chút thời gian.\n\nNếu bạn gặp lỗi hoặc muốn góp ý, nơi tốt nhất là GitHub Issues. Cảm ơn bạn đã dùng SBrowserX! 😊",
                "Đã hiểu, cảm ơn",
                "↓ Cuộn xuống cuối để tiếp tục",
                "Issues đã đóng",
                "• #49: Thêm ghi nhớ độ sáng trình phát video.\n\n• #48: Sửa lỗi popup Samsung Pass trên trang thường.\n\n• #46: Sửa lỗi cửa sổ nổi trên HyperOS 3.1.\n\n• #45: Giảm độ trễ khi mở bàn phím.",
            };
            case "nl": return new String[] {
                "Nieuw in SBrowserX",
                "★ Snelkoppelingen slepen, afgeronde iconen en videohelderheid",
                "In deze update heb ik de startpagina verbeterd, ontbrekende favicons verholpen en helderheidsgeheugen voor de videospeler toegevoegd.\n\n• Vrij herschikken door snelkoppelingen of mappen lang ingedrukt te houden en te slepen; loslaten zonder bewegen opent het menu.\n\n• Sites in mappen slepen: de ruimere map opent automatisch zodat je de snelkoppeling direct op de juiste plek kunt zetten.",
                "Nieuwe functies & iconen",
                "• Uniform afgeronde website-iconen op de startpagina, in mappen en in de adresbalk.\n\n• Betrouwbaarder laden van favicons via meerdere fallback-bronnen.\n\n• Videohelderheid onthouden onder Handige functies -> Video (automatisch meegenomen in back-up).",
                "Oplossingen & stabiliteit",
                "• Herhaalde Samsung Pass-popups op gewone pagina's verholpen terwijl Bitwarden en andere wachtwoordmanagers normaal blijven werken.\n\n• Achtergrondverzoeken voor Samsung Account uitgeschakeld.\n\n• Vertraging bij het openen van het toetsenbord verminderd en zwevend venster op HyperOS 3.1 verbeterd.",
                "Van mij",
                "Dit project ontwikkel en onderhoud ik volledig gratis, alleen en in mijn vrije tijd. Heel erg bedankt voor je begrip en geduld wanneer fixes of nieuwe ideeën iets meer tijd kosten.\n\nAls je een fout vindt of een idee hebt, is GitHub Issues de beste plek. Bedankt voor het gebruiken van SBrowserX! 😊",
                "Begrepen, bedankt",
                "↓ Scroll omlaag om door te gaan",
                "Gesloten issues",
                "• #49: Helderheidsgeheugen voor de videospeler toegevoegd.\n\n• #48: Herhaalde Samsung Pass-popups verholpen.\n\n• #46: Zwevend venster op HyperOS 3.1 verbeterd.\n\n• #45: Vertraging bij openen van toetsenbord verminderd.",
            };
            case "sw": return new String[] {
                "Mapya katika SBrowserX",
                "★ Kuburuta njia za mkato, aikoni za mviringo na mwangaza wa video",
                "Katika toleo hili nimeboresha ukurasa wa mwanzo, kurekebisha upakiaji wa aikoni za tovuti na kuongeza kumbukumbu ya mwangaza wa video.\n\n• Panga upya njia za mkato na folda kwa kushikilia na kuburuta; kuachia bila kusogeza hufungua menyu ya mipangilio.\n\n• Buruta tovuti ndani ya folda: folda pana hufunguka kiotomatiki ili upange nafasi yake moja kwa moja.",
                "Vipengele Vipya na Aikoni",
                "• Kona laini za mviringo kwa aikoni zote za tovuti kwenye ukurasa wa mwanzo, folda na upau wa anwani.\n\n• Upakiaji wa favicon kutoka vyanzo vingi kwa tovuti zilizokosa aikoni.\n\n• Kumbuka mwangaza wa video katika Vipengele muhimu -> Video (huhifadhiwa kwenye nakala rudufu).",
                "Marekebisho na Uthabiti",
                "• Kuzuia ujumbe wa Samsung Pass unaojirudia kwenye kurasa za kawaida huku Bitwarden na vidhibiti vingine vikiendelea kufanya kazi.\n\n• Kuzima maombi ya Samsung Account ya nyuma.\n\n• Kupunguza kuchelewa kwa kibodi na kurekebisha dirisha linaloelea kwenye HyperOS 3.1.",
                "Kutoka kwangu",
                "Mradi huu ninauendeleza na kuutunza bure kabisa, peke yangu na kwa muda wangu wa ziada. Asante sana kwa uelewa na uvumilivu wako pale marekebisho au mawazo mapya yanapochukua muda kidogo zaidi.\n\nUkipata hitilafu au una pendekezo, sehemu bora ni GitHub Issues. Asante kwa kutumia SBrowserX! 😊",
                "Nimeelewa, asante",
                "↓ Sogeza chini ili kuendelea",
                "Issues zilizofungwa",
                "• #49: Kumbukumbu ya mwangaza wa kichezaji video imeongezwa.\n\n• #48: Ujumbe wa Samsung Pass unaojirudia umeondolewa.\n\n• #46: Tatizo la dirisha linaloelea kwenye HyperOS 3.1 limerekebishwa.\n\n• #45: Kuchelewa kwa kibodi kumepunguzwa.",
            };
            default: return new String[] {
                "What's New in SBrowserX",
                "★ Start Page Drag-and-Drop, Rounded Icons & Video Brightness",
                "In this update I made the custom Start Page more flexible, fixed missing and sharp-edged favicons, added video player brightness memory, and resolved several reported bugs.\n\n• Free drag-to-reorder for shortcuts and folders: press and hold any tile and slide it to a new slot. Holding and releasing without moving still opens the familiar settings menu.\n\n• Seamless drag into and out of folders (One UI style): hold a dragged site over a folder (~0.4s) to pop it open right under your finger and drop it into any exact slot inside. To pull a site back out to the Start Page, simply drag it outside the open folder window.",
                "New Features & Polished Icons",
                "• Uniform rounded favicons: all website icons on the Start Page, inside folder 2x2 previews, inside open folders, and in the address bar shortcuts card now have smooth rounded corners matching the glass tiles.\n\n• Resilient multi-source favicon loading: added fallback icon providers, direct site icon discovery, and root-domain fallback so previously missing icons load reliably.\n\n• Remember video player brightness: the fullscreen video player now remembers your last brightness level across videos. Toggle it in Useful features -> Video (automatically included in local and Google Drive backups).",
                "Fixes & Stability",
                "• Stopped repeated \"Save sign-in info to Samsung Pass?\" popups on non-login pages while keeping third-party password managers (Bitwarden, 1Password, Proton Pass, KeePassDX, Google Password Manager) working normally.\n\n• Disabled background Samsung Account access request prompts after reboots without affecting browser settings.\n\n• Reduced keyboard opening delay in text fields and the address bar, and prevented floating window launch stutter on HyperOS 3.1.",
                "From me",
                "This project is developed and maintained completely free of charge, on my own and in my spare time. I truly appreciate your understanding and patience whenever fixes or new ideas take a little extra time.\n\nIf you find a bug or want to suggest a feature, the best place is GitHub Issues: social media and chats get too many notifications, making it easy to miss messages. Thank you for using SBrowserX and helping make it better! 😊",
                "Got it, thanks",
                "↓ Scroll down to continue",
                "Closed issues",
                "• #49: Added fullscreen video player brightness memory with a dedicated toggle in Useful features.\n\n• #48: Stopped repeated Samsung Pass save prompts on random non-login pages.\n\n• #46: Fixed floating window stutter and launch issues on HyperOS 3.1.\n\n• #45: Reduced lag when opening the virtual keyboard in web inputs and the address bar.",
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
