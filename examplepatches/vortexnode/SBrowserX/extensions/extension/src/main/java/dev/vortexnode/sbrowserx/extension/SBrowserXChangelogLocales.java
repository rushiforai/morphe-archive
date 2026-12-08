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
                    "v1.5.3",
                    "Боковое меню: два стабильных режима и возврат надёжного автозаполнения",
                    "• Боковое меню переведено в два стабильных режима (тумблер ВКЛ: штатное полупрозрачное меню без тёмной вуали; ВЫКЛ: полностью штатное меню).\n\n• На сайтах восстановлена проверенная логика автозаполнения для Bitwarden, 1Password, Proton Pass, KeePassDX и Google Менеджера паролей."
                },
                {
                    "v1.5.2",
                    "Стекло дополнений, нативные тумблеры One UI, Галерея и бэкап расширений",
                    "• Независимый тумблер и ползунок прозрачности окна дополнений, контрастные иконки и единые штатные тумблеры One UI на всех экранах.\n\n• Верхний отступ стартовой страницы увеличен до 54dp, выбор обоев переведён напрямую на Галерею.\n\n• Локальный и Google Drive бэкапы теперь сохраняют и восстанавливают установленные расширения Chrome."
                },
                {
                    "v1.5.1",
                    "Перетаскивание на стартовой как в One UI, округлые фавиконки и память яркости плеера",
                    "• Свободное перетаскивание ярлыков и папок по сетке, перенос сайтов в папки и обратно одним движением.\n\n• Единые округлые фавиконки и многоуровневая подгрузка иконок для сложных сайтов и зеркал.\n\n• Запоминание яркости в полноэкранном видеоплеере, ускорение открытия клавиатуры и исправление плавающего окна на HyperOS 3.1. Закрыты issues: #45, #46, #48, #49."
                },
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
                    "v1.5.3",
                    "Бічне меню: два стабільні режими та повернення надійного автозаповнення",
                    "• Бічне меню переведено у два стабільні режими (перемикач УВІМК: штатне напівпрозоре меню без темної вуалі; ВИМК: повністю штатне меню).\n\n• На сайтах відновлено перевірену логіку автозаповнення для Bitwarden, 1Password, Proton Pass, KeePassDX і Google Менеджера паролів."
                },
                {
                    "v1.5.2",
                    "Скло доповнень, нативні тумблери One UI, Галерея та бекап розширень",
                    "• Незалежний тумблер і повзунок прозорості вікна доповнень, контрастні іконки та єдині штатні тумблери One UI на всіх екранах.\n\n• Верхній відступ стартової сторінки збільшено до 54dp, вибір шпалер переведено напряму на Галерею.\n\n• Локальний та Google Drive бекапи тепер зберігають і відновлюють встановлені розширення Chrome."
                },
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
                "v1.5.3",
                "Side Menu two-mode rollback & autofill stability",
                "• Simplified the Side Menu into two stable modes (toggle ON: stock translucent menu without dark dim veil; OFF: completely stock menu).\n\n• Restored proven webpage autofill behavior for Bitwarden, 1Password, Proton Pass, KeePassDX, and Google Password Manager."
            },
            {
                "v1.5.2",
                "Extensions Glass, Native One UI Switches, Direct Gallery & Extension Backup",
                "• Independent toggle and transparency slider for the Extensions Popup, high-contrast action icons, and unified native One UI switches across all screens.\n\n• Default Start Page vertical grid top offset increased to 54dp, and wallpaper picker switched directly to Gallery.\n\n• Local and Google Drive backups now save and restore installed Chrome extensions."
            },
            {
                "v1.5.1",
                "One UI Start Page Drag-and-Drop, Rounded Favicons & Video Brightness Memory",
                "• Free drag-to-reorder for shortcuts and folders, plus continuous drag into and out of inline folders.\n\n• Uniform rounded favicons with multi-source fallback loader.\n\n• Fullscreen video player brightness memory, faster keyboard opening, and HyperOS 3.1 floating window fix. Closed issues: #45, #46, #48, #49."
            },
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
                "★ Исправление ложных срабатываний Samsung Pass",
                "Полностью устранены ложные срабатывания Samsung Pass на устройствах, где он выбран менеджером паролей по умолчанию:\n\n• Заблокирована передача структуры и данных адресной строки и окна поиска в системный Android Autofill, поэтому на сайтах и после закрытия браузера больше не всплывают ложные окна «Сохранить пароль в Samsung Pass?» и «Переместить данные входа в Samsung Pass?».\n\n• Дополнительно полностью отключены внутренние диалоги переноса и активации Samsung Pass в самом браузере.\n\n• Автозаполнение на самих веб-страницах продолжает стабильно работать для любого выбранного менеджера паролей: Samsung Pass, Bitwarden, 1Password, Proton Pass, KeePassDX и Google Менеджера паролей.",
                "Телеграм канал Vortex Node",
                "Теперь у меня есть Telegram-канал! Там я буду публиковать анонсы обновлений, важные новости по проекту и тестовые сборки. Подписывайтесь, чтобы ничего не пропустить.\n\nЧуть позже я также включу там обратную связь, чтобы вы могли быстро связываться со мной, отправлять скриншоты и видео с багами или предлагать новые идеи, так как многим неудобно пользоваться GitHub.",
                "",
                "",
                "От меня",
                "Проект разрабатывается и поддерживается полностью бесплатно, своими силами и в свободное время. Буду очень благодарен за понимание и терпение, если на исправления или новые идеи уходит чуть больше времени.\n\nЕсли вы нашли ошибку или хотите предложить новую функцию, лучше всего писать в Issues на GitHub: в соцсетях и чатах приходит слишком много уведомлений, поэтому там легко что-то упустить. Спасибо, что пользуетесь SBrowserX и помогаете делать его лучше! 😊",
                "Спасибо, всё понятно",
                "↓ Пролистайте список до конца",
                "",
                "",
            };
            case "uk": return new String[] {
                "Що нового в SBrowserX",
                "★ Виправлення хибних спрацьовувань Samsung Pass",
                "Повністю усунено хибні спрацьовування Samsung Pass на пристроях, де його обрано менеджером паролів за замовчуванням:\n\n• Заблоковано передачу структури й даних адресного рядка та вікна пошуку в системний Android Autofill, тож на сайтах і після закриття браузера більше не з'являються хибні вікна «Зберегти пароль у Samsung Pass?» і «Перемістити дані входу в Samsung Pass?».\n\n• Додатково повністю вимкнено внутрішні діалоги перенесення та активації Samsung Pass у самому браузері.\n\n• Автозаповнення на самих вебсторінках продовжує стабільно працювати для будь-якого обраного менеджера паролів: Samsung Pass, Bitwarden, 1Password, Proton Pass, KeePassDX і Google Менеджера паролів.",
                "Телеграм канал Vortex Node",
                "Тепер у мене є Telegram-канал! Там я публікуватиму анонси оновлень, важливі новини проєкту та тестові збірки. Підписуйтесь, щоб нічого не пропустити.\n\nТрохи згодом я також увімкну там зворотний зв'язок, щоб ви могли швидко зв'язуватися зі мною, надсилати скриншоти й відео з багами або пропонувати нові ідеї, адже багатьом незручно користуватися GitHub.",
                "",
                "",
                "Від мене",
                "Проєкт розробляється та підтримується повністю безкоштовно, власними силами й у вільний час. Буду дуже вдячний за розуміння і терпіння, якщо на виправлення чи нові ідеї йде трохи більше часу.\n\nЯкщо ви знайшли помилку або хочете запропонувати нову функцію, найкраще писати в Issues на GitHub: у соцмережах і чатах занадто багато сповіщень, тому там легко щось пропустити. Дякую, що користуєтеся SBrowserX і допомагаєте робити його кращим! 😊",
                "Дякую, все зрозуміло",
                "↓ Прогорніть список до кінця",
                "",
                "",
            };
            case "es": return new String[] {
                "Novedades en SBrowserX",
                "★ Corrección de falsos avisos de Samsung Pass",
                "Se eliminaron por completo los avisos falsos de Samsung Pass en dispositivos donde está configurado como gestor de contraseñas predeterminado:\n\n• Se bloqueó el envío de la estructura de la barra de direcciones y la ventana de búsqueda a Android Autofill, evitando las ventanas falsas de «¿Guardar contraseña en Samsung Pass?» en sitios web y al cerrar el navegador.\n\n• También se desactivaron por completo los diálogos internos de migración y activación de Samsung Pass en el navegador.\n\n• El autocompletado en páginas web sigue funcionando con normalidad para cualquier gestor: Samsung Pass, Bitwarden, 1Password, Proton Pass, KeePassDX y Google.",
                "Canal de Telegram de Vortex Node",
                "¡Ahora tengo un canal de Telegram! Allí publicaré anuncios de actualizaciones, noticias importantes del proyecto y compilaciones de prueba. Suscríbete para no perderte nada.\n\nUn poco más adelante también activaré los comentarios allí para que puedas contactarme rápidamente, enviar capturas o videos de errores y proponer ideas sin tener que usar GitHub.",
                "",
                "",
                "De mi parte",
                "Este proyecto se desarrolla y mantiene totalmente gratis, por mi cuenta y en mi tiempo libre. Agradezco mucho tu comprensión y paciencia cuando las correcciones o nuevas ideas toman un poco más de tiempo.\n\nSi encuentras un error o quieres sugerir una función, el mejor lugar es GitHub Issues: en redes sociales y chats llegan demasiadas notificaciones y es fácil perder algo. ¡Gracias por usar SBrowserX y ayudar a mejorarlo! 😊",
                "Entendido, gracias",
                "↓ Desplázate hasta el final",
                "",
                "",
            };
            case "pt": return new String[] {
                "Novidades no SBrowserX",
                "★ Correção de falsos avisos do Samsung Pass",
                "Eliminados por completo os falsos avisos do Samsung Pass em dispositivos onde ele está definido como gerenciador de senhas padrão:\n\n• A barra de endereços e a janela de pesquisa foram bloqueadas de expor estrutura ao Android Autofill, evitando janelas falsas como «Salvar senha no Samsung Pass?» em sites e após fechar o navegador.\n\n• Os diálogos internos de migração e ativação do Samsung Pass no navegador também foram totalmente desativados.\n\n• O preenchimento automático em páginas da web continua funcionando normalmente para qualquer gerenciador: Samsung Pass, Bitwarden, 1Password, Proton Pass, KeePassDX e Google.",
                "Canal do Telegram do Vortex Node",
                "Agora eu tenho um canal no Telegram! Lá vou publicar anúncios de atualizações, novidades importantes do projeto e builds de teste. Inscreva-se para não perder nada.\n\nUm pouco mais tarde também vou ativar o feedback por lá para você falar comigo rapidamente, enviar capturas ou vídeos de bugs e sugerir ideias sem precisar usar o GitHub.",
                "",
                "",
                "De mim",
                "Este projeto é desenvolvido e mantido totalmente de graça, por conta própria e no meu tempo livre. Agradeço muito pela compreensão e paciência quando correções ou novas ideias levam um pouco mais de tempo.\n\nSe encontrar um erro ou quiser sugerir um recurso, o melhor lugar é o GitHub Issues: em redes sociais e chats há notificações demais e algo pode passar despercebido. Obrigado por usar o SBrowserX e ajudar a torná-lo melhor! 😊",
                "Entendi, obrigado",
                "↓ Role até o final",
                "",
                "",
            };
            case "de": return new String[] {
                "Neu in SBrowserX",
                "★ Behebung falscher Samsung Pass-Meldungen",
                "Falsche Samsung Pass-Abfragen auf Geräten mit Samsung Pass als Standard-Passwortmanager wurden vollständig behoben:\n\n• Adressleiste und Suchfenster geben keine Autofill-Struktur mehr an Android Autofill weiter, sodass auf Websites und nach dem Schließen des Browsers keine falschen „Passwort in Samsung Pass speichern?“-Fenster mehr erscheinen.\n\n• Interne Migrations- und Aktivierungsdialoge von Samsung Pass im Browser wurden ebenfalls vollständig deaktiviert.\n\n• Das Ausfüllen auf Webseiten funktioniert weiterhin zuverlässig mit jedem gewählten Manager: Samsung Pass, Bitwarden, 1Password, Proton Pass, KeePassDX und Google.",
                "Vortex Node Telegram-Kanal",
                "Ich habe jetzt einen Telegram-Kanal! Dort poste ich Update-Ankündigungen, wichtige Projektnews und Test-Builds. Abonniere ihn, um nichts zu verpassen.\n\nEtwas später aktiviere ich dort auch Feedback, damit du mich schnell erreichen, Screenshots oder Videos von Bugs senden und neue Ideen vorschlagen kannst, ohne GitHub nutzen zu müssen.",
                "",
                "",
                "Von mir",
                "Dieses Projekt wird komplett kostenlos, eigenständig und in meiner Freizeit entwickelt und gepflegt. Vielen Dank für dein Verständnis und deine Geduld, wenn Fehlerbehebungen oder neue Ideen etwas mehr Zeit brauchen.\n\nWenn du einen Fehler findest oder eine Funktion vorschlagen möchtest, melde dich am besten über GitHub Issues: in sozialen Netzwerken und Chats gehen Nachrichten leicht unter. Danke, dass du SBrowserX nutzt und hilfst, es besser zu machen! 😊",
                "Verstanden, danke",
                "↓ Bis zum Ende scrollen",
                "",
                "",
            };
            case "fr": return new String[] {
                "Nouveautés dans SBrowserX",
                "★ Correction des faux déclenchements Samsung Pass",
                "Les faux messages de Samsung Pass sur les appareils où il est défini par défaut ont été entièrement corrigés :\n\n• La barre d'adresse et la fenêtre de recherche ne transmettent plus de structure à Android Autofill, supprimant les fenêtres « Enregistrer le mot de passe dans Samsung Pass ? » sur les sites et à la fermeture du navigateur.\n\n• Les dialogues internes de migration et d'activation de Samsung Pass ont également été désactivés.\n\n• Le remplissage automatique sur les pages web fonctionne toujours pour tous les gestionnaires : Samsung Pass, Bitwarden, 1Password, Proton Pass, KeePassDX et Google.",
                "Chaîne Telegram Vortex Node",
                "J'ai maintenant une chaîne Telegram ! J'y publierai les annonces de mises à jour, les actualités importantes du projet et les versions de test. Abonnez-vous pour ne rien manquer.\n\nUn peu plus tard, j'y activerai aussi les retours pour que vous puissiez me contacter rapidement, envoyer des captures ou vidéos de bugs et proposer des idées sans devoir passer par GitHub.",
                "",
                "",
                "De ma part",
                "Ce projet est développé et maintenu entièrement gratuitement, par mes propres moyens et sur mon temps libre. Je vous remercie vivement pour votre compréhension et votre patience lorsque les corrections ou nouvelles idées demandent un peu plus de temps.\n\nSi vous trouvez un bug ou souhaitez proposer une fonctionnalité, le mieux est d'écrire dans GitHub Issues : sur les réseaux sociaux et chats, les notifications sont trop nombreuses et on peut facilement rater un message. Merci d'utiliser SBrowserX et d'aider à l'améliorer ! 😊",
                "Compris, merci",
                "↓ Faites défiler jusqu'en bas",
                "",
                "",
            };
            case "it": return new String[] {
                "Novità in SBrowserX",
                "★ Correzione dei falsi avvisi di Samsung Pass",
                "Eliminati del tutto i falsi avvisi di Samsung Pass sui dispositivi in cui è impostato come gestore password predefinito:\n\n• Barra degli indirizzi e finestra di ricerca non espongono più la struttura ad Android Autofill, fermando i popup «Salvare la password in Samsung Pass?» sui siti e alla chiusura del browser.\n\n• Disattivati completamente anche i dialoghi interni di migrazione e attivazione di Samsung Pass nel browser.\n\n• La compilazione automatica sulle pagine web continua a funzionare per qualsiasi gestore: Samsung Pass, Bitwarden, 1Password, Proton Pass, KeePassDX e Google.",
                "Canale Telegram Vortex Node",
                "Ora ho un canale Telegram! Lì pubblicherò annunci sugli aggiornamenti, novità importanti sul progetto e build di test. Iscriviti per non perdere nulla.\n\nPiù avanti attiverò anche il feedback per contattarmi rapidamente, inviare screenshot o video dei bug e proporre nuove idee senza dover usare GitHub.",
                "",
                "",
                "Da parte mia",
                "Questo progetto è sviluppato e mantenuto completamente gratis, da solo e nel mio tempo libero. Ti ringrazio molto per la comprensione e la pazienza se le correzioni o le nuove idee richiedono un po' più di tempo.\n\nSe trovi un errore o vuoi suggerire una funzione, il posto migliore è GitHub Issues: su social e chat arrivano troppe notifiche ed è facile perdere qualcosa. Grazie per usare SBrowserX e aiutare a migliorarlo! 😊",
                "Capito, grazie",
                "↓ Scorri fino in fondo",
                "",
                "",
            };
            case "pl": return new String[] {
                "Nowości w SBrowserX",
                "★ Naprawa fałszywych komunikatów Samsung Pass",
                "Całkowicie wyeliminowano fałszywe komunikaty Samsung Pass na urządzeniach, gdzie jest on ustawiony jako domyślny menedżer haseł:\n\n• Zablokowano przekazywanie struktury paska adresu i okna wyszukiwania do Android Autofill, dzięki czemu na stronach i po zamknięciu przeglądarki nie pojawiają się już okna „Zapisać hasło w Samsung Pass?”.\n\n• Dodatkowo całkowicie wyłączono wewnętrzne okna migracji i aktywacji Samsung Pass w samej przeglądarce.\n\n• Autouzupełnianie na stronach internetowych nadal działa stabilnie dla każdego menedżera: Samsung Pass, Bitwarden, 1Password, Proton Pass, KeePassDX i Google.",
                "Kanał Telegram Vortex Node",
                "Mam teraz kanał na Telegramie! Będę tam publikować zapowiedzi aktualizacji, ważne wiadomości o projekcie i wersje testowe. Zasubskrybuj, aby nic nie przegapić.\n\nNieco później włączę tam również kontakt zwrotny, abyś mógł szybko się ze mną skontaktować, wysłać zrzuty ekranu lub wideo błędów i zaproponować pomysły bez konieczności używania GitHuba.",
                "",
                "",
                "Ode mnie",
                "Projekt jest rozwijany i utrzymywany całkowicie za darmo, samodzielnie i w moim wolnym czasie. Będę bardzo wdzięczny za wyrozumiałość i cierpliwość, gdy poprawki lub nowe pomysły zajmują trochę więcej czasu.\n\nJeśli znajdziesz błąd lub chcesz zaproponować nową funkcję, najlepiej napisać w GitHub Issues: w mediach społecznościowych i na czatach przychodzi zbyt wiele powiadomień i łatwo coś przeoczyć. Dziękuję, że korzystasz z SBrowserX i pomagasz go ulepszać! 😊",
                "Rozumiem, dzięki",
                "↓ Przewiń do końca",
                "",
                "",
            };
            case "tr": return new String[] {
                "SBrowserX Yenilikleri",
                "★ Samsung Pass Yanlış Uyarı Düzeltmesi",
                "Samsung Pass'ın varsayılan parola yöneticisi olduğu cihazlardaki yanlış Samsung Pass uyarıları tamamen giderildi:\n\n• Adres çubuğu ve arama penceresinin Android Autofill'e yapı göndermesi engellendi; böylece sitelerde ve tarayıcı kapatıldıktan sonra «Parola Samsung Pass'a kaydedilsin mi?» pencereleri artık çıkmıyor.\n\n• Tarayıcı içindeki Samsung Pass aktarım ve etkinleştirme pencereleri de tamamen kapatıldı.\n\n• Web sayfalarındaki otomatik doldurma tüm yöneticiler için sorunsuz çalışmaya devam ediyor: Samsung Pass, Bitwarden, 1Password, Proton Pass, KeePassDX ve Google.",
                "Vortex Node Telegram Kanalı",
                "Artık bir Telegram kanalım var! Orada güncelleme duyurularını, önemli proje haberlerini ve test sürümlerini paylaşacağım. Hiçbir şeyi kaçırmamak için abone olabilirsiniz.\n\nBiraz sonra orada geri bildirimi de açacağım; böylece GitHub kullanmakta zorlananlar bana hızlıca ulaşabilecek, hata ekran görüntüsü veya videosu gönderebilecek ve yeni fikirler önerebilecek.",
                "",
                "",
                "Benden",
                "Bu proje tamamen ücretsiz olarak, kendi imkanlarımla ve boş zamanlarımda geliştirilip sürdürülüyor. Düzeltmeler veya yeni fikirler biraz daha fazla zaman aldığında göstereceğiniz anlayış ve sabır için çok teşekkür ederim.\n\nBir hata bulursanız veya yeni bir özellik önermek isterseniz en iyi yer GitHub Issues: sosyal medya ve sohbetlerde çok fazla bildirim geldiği için gözden kaçabiliyor. SBrowserX kullandığınız ve gelişmesine yardımcı olduğunuz için teşekkürler! 😊",
                "Anladım, teşekkürler",
                "↓ Sona kadar kaydırın",
                "",
                "",
            };
            case "ar": return new String[] {
                "الجديد في SBrowserX",
                "★ إصلاح التنبيهات الخاطئة في Samsung Pass",
                "تم القضاء تماماً على نوافذ Samsung Pass الخاطئة على الأجهزة التي تستخدمه كمدير كلمات مرور افتراضي:\n\n• تم منع شريط العناوين ونافذة البحث من إرسال بنية الحقول إلى Android Autofill، مما يوقف ظهور نوافذ «حفظ كلمة المرور في Samsung Pass؟» على المواقع وبعد إغلاق المتصفح.\n\n• كما تم تعطيل نوافذ الترحيل والتفعيل الداخلية الخاصة بـ Samsung Pass داخل المتصفح.\n\n• يستمر الملء التلقائي على صفحات الويب بالعمل بثبات مع أي مدير كلمات مرور تختاره: Samsung Pass وBitwarden و1Password وProton Pass وKeePassDX وGoogle.",
                "قناة تيليجرام Vortex Node",
                "لدي الآن قناة على تيليجرام! سأنشر فيها إعلانات التحديثات وأخبار المشروع المهمة والنسخ التجريبية. اشترك حتى لا يفوتك أي جديد.\n\nلاحقاً سأفعّل هناك أيضاً خيار التواصل والملاحظات لتتمكن من مراسلتي بسرعة وإرسال لقطات شاشة أو فيديو للأخطاء أو اقتراح أفكار جديدة دون الحاجة لاستخدام GitHub.",
                "",
                "",
                "منّي إليكم",
                "يتم تطوير هذا المشروع وصيانته مجاناً بالكامل بجهدي الشخصي وفي وقت فراغي. أقدّر كثيراً تفهمكم وصبركم إذا استغرقت الإصلاحات أو الأفكار الجديدة وقتاً أطول قليلاً.\n\nإذا وجدت خطأ أو أردت اقتراح ميزة جديدة، فمن الأفضل الكتابة في GitHub Issues لأن كثرة الإشعارات في الشبكات الاجتماعية والدردشات تجعل من السهل تفويت الرسائل. شكراً لاستخدامكم SBrowserX ومساهمتكم في تحسينه! 😊",
                "فهمت، شكراً",
                "↓ مرر حتى النهاية",
                "",
                "",
            };
            case "fa": return new String[] {
                "تغییرات جدید SBrowserX",
                "★ رفع هشدارهای اشتباه Samsung Pass",
                "پنجره‌های اشتباه Samsung Pass در دستگاه‌هایی که به‌عنوان مدیر گذرواژه پیش‌فرض انتخاب شده است به‌طور کامل برطرف شد:\n\n• نوار آدرس و پنجره جستجو از ارسال ساختار به Android Autofill مسدود شدند تا دیگر در وب‌سایت‌ها و پس از بستن مرورگر پیام «ذخیره گذرواژه در Samsung Pass؟» ظاهر نشود.\n\n• همچنین پنجره‌های داخلی انتقال و فعال‌سازی Samsung Pass در مرورگر کاملاً غیرفعال شدند.\n\n• تکمیل خودکار در صفحات وب همچنان برای همه مدیران گذرواژه به‌خوبی کار می‌کند: Samsung Pass، Bitwarden، 1Password، Proton Pass، KeePassDX و Google.",
                "کانال تلگرام Vortex Node",
                "اکنون یک کانال تلگرام دارم! در آنجا اطلاعیه‌های به‌روزرسانی، اخبار مهم پروژه و نسخه‌های آزمایشی را منتشر می‌کنم. برای از دست ندادن خبرها عضو شوید.\n\nکمی بعد قابلیت بازخورد را هم در آنجا فعال می‌کنم تا بتوانید سریع با من در ارتباط باشید، اسکرین‌شات یا ویدیوی خطاها را بفرستید و ایده‌های جدید پیشنهاد دهید بدون اینکه نیاز به کار با GitHub داشته باشید.",
                "",
                "",
                "از طرف من",
                "این پروژه کاملاً رایگان، به‌صورت مستقل و در اوقات فراغت من توسعه و پشتیبانی می‌شود. از درک و صبوری شما در زمانی که رفع خطاها یا ایده‌های جدید کمی بیشتر طول می‌کشد بسیار سپاسگزارم.\n\nاگر خطایی پیدا کردید یا پیشنهادی دارید، بهترین جا GitHub Issues است چون در شبکه‌های اجتماعی و چت‌ها اعلان‌ها زیاد است و ممکن است پیامی جا بماند. ممنون که از SBrowserX استفاده می‌کنید و به بهتر شدنش کمک می‌کنید! 😊",
                "متوجه شدم، ممنون",
                "↓ تا پایین پیمایش کنید",
                "",
                "",
            };
            case "hi": return new String[] {
                "SBrowserX में नया क्या है",
                "★ Samsung Pass के गलत पॉपअप का समाधान",
                "जिन डिवाइस पर Samsung Pass डिफ़ॉल्ट पासवर्ड मैनेजर है, वहाँ आने वाले गलत Samsung Pass पॉपअप पूरी तरह हटा दिए गए हैं:\n\n• एड्रेस बार और सर्च विंडो को Android Autofill को स्ट्रक्चर भेजने से रोक दिया गया है, जिससे वेबसाइटों पर और ब्राउज़र बंद करने के बाद «Samsung Pass में पासवर्ड सेव करें?» जैसे गलत पॉपअप नहीं आते।\n\n• ब्राउज़र के अंदर मौजूद Samsung Pass माइग्रेशन और एक्टिवेशन डायलॉग भी पूरी तरह बंद कर दिए गए हैं।\n\n• वेब पेजों पर ऑटोफ़िल सभी पासवर्ड मैनेजरों के लिए स्थिर रूप से काम करता रहता है: Samsung Pass, Bitwarden, 1Password, Proton Pass, KeePassDX और Google।",
                "Vortex Node टेलीग्राम चैनल",
                "अब मेरा एक टेलीग्राम चैनल है! वहाँ मैं अपडेट की घोषणाएँ, प्रोजेक्ट की महत्वपूर्ण खबरें और टेस्ट बिल्ड साझा करूँगा। कुछ भी मिस न करने के लिए सब्सक्राइब करें।\n\nथोड़े समय बाद मैं वहाँ फ़ीडबैक भी चालू करूँगा ताकि आप मुझसे जल्दी संपर्क कर सकें, बग के स्क्रीनशॉट या वीडियो भेज सकें और बिना GitHub इस्तेमाल किए नए विचार सुझा सकें।",
                "",
                "",
                "मेरी ओर से",
                "यह प्रोजेक्ट पूरी तरह मुफ़्त, मेरे अपने प्रयासों से और खाली समय में विकसित और मेंटेन किया जाता है। सुधारों या नए विचारों में थोड़ा अधिक समय लगने पर आपकी समझ और धैर्य के लिए बहुत धन्यवाद।\n\nअगर आपको कोई बग मिले या नई सुविधा का सुझाव देना हो, तो GitHub Issues सबसे बेहतर जगह है क्योंकि सोशल मीडिया और चैट में बहुत सारे नोटिफिकेशन आते हैं। SBrowserX का उपयोग करने और इसे बेहतर बनाने में मदद करने के लिए धन्यवाद! 😊",
                "समझ गया, धन्यवाद",
                "↓ नीचे तक स्क्रॉल करें",
                "",
                "",
            };
            case "zh": return new String[] {
                "SBrowserX 更新内容",
                "★ 修复 Samsung Pass 误触发弹窗",
                "彻底修复了将 Samsung Pass 设为默认密码管理器时的误触发弹窗问题：\n\n• 已阻止地址栏和搜索窗口向 Android Autofill 暴露视图结构，在网页上及关闭浏览器后不再误弹“将密码保存到 Samsung Pass？”窗口。\n\n• 同时完全禁用了浏览器内部自带的 Samsung Pass 迁移与激活弹窗。\n\n• 网页表单自动填充仍可稳定支持所有主流密码管理器：Samsung Pass、Bitwarden、1Password、Proton Pass、KeePassDX 和 Google 密码管理器。",
                "Vortex Node Telegram 频道",
                "我现在有了 Telegram 频道！我会在那里发布更新公告、项目重要动态和测试版本，欢迎订阅以免错过任何消息。\n\n稍后我还会在频道中开启反馈入口，方便大家快速联系我、发送 Bug 截图或视频以及提出新想法，无需再为使用 GitHub 而困扰。",
                "",
                "",
                "开发者寄语",
                "本项目完全免费，由我在业余时间独立开发和维护。如果修复问题或实现新想法需要多一点时间，非常感谢你的理解与耐心。\n\n如果你发现了问题或想提出新功能建议，最好在 GitHub Issues 中反馈：社交平台和群聊通知太多，很容易遗漏。感谢你使用 SBrowserX 并帮助它变得更好！😊",
                "明白了，谢谢",
                "↓ 向下滚动到底部",
                "",
                "",
            };
            case "ja": return new String[] {
                "SBrowserX の新機能",
                "★ Samsung Pass の誤作動ポップアップを修正",
                "Samsung Pass をデフォルトのパスワードマネージャーに設定している端末での誤作動ポップアップを完全に解消しました：\n\n• アドレスバーと検索ウィンドウが Android Autofill にビュー構造を渡さないよう遮断し、サイト閲覧中やブラウザ終了後に「Samsung Pass にパスワードを保存しますか？」が誤表示されなくなりました。\n\n• ブラウザ内部の Samsung Pass 移行・有効化ダイアログも完全に無効化しました。\n\n• ウェブページ上の自動入力は Samsung Pass、Bitwarden、1Password、Proton Pass、KeePassDX、Google パスワードマネージャーすべてで安定して動作します。",
                "Vortex Node Telegram チャンネル",
                "Telegram チャンネルを開設しました！アップデートの告知、プロジェクトの重要なお知らせ、テストビルドなどを配信しますので、ぜひ登録してください。\n\nもう少ししたらフィードバック機能も有効にする予定ですので、GitHub の操作が難しい方でも、バグのスクリーンショットや動画の送信、新機能の提案などで気軽に連絡できるようになります。",
                "",
                "",
                "開発者より",
                "このプロジェクトは完全に無料で、自分の空き時間に一人で開発・維持しています。修正や新しいアイデアの実装に少し時間がかかることもありますが、ご理解とご協力に感謝します。\n\nバグを見つけた場合や新機能の提案は、GitHub Issues にお願いします。SNSやチャットは通知が多く見落としやすいためです。SBrowserX をご利用いただきありがとうございます！😊",
                "了解しました",
                "↓ 最後までスクロールしてください",
                "",
                "",
            };
            case "ko": return new String[] {
                "SBrowserX 새로운 기능",
                "★ Samsung Pass 오작동 팝업 수정",
                "Samsung Pass가 기본 비밀번호 관리자로 설정된 기기에서 발생하던 오작동 팝업을 완전히 해결했습니다:\n\n• 주소창과 검색 창이 Android Autofill에 뷰 구조를 노출하지 않도록 차단하여 웹사이트나 브라우저 종료 후 «Samsung Pass에 비밀번호를 저장할까요?» 팝업이 뜨지 않습니다.\n\n• 브라우저 내부의 Samsung Pass 마이그레이션 및 활성화 대화상자도 완전히 비활성화했습니다.\n\n• 웹페이지 자동 완성은 Samsung Pass, Bitwarden, 1Password, Proton Pass, KeePassDX, Google 비밀번호 관리자 모두에서 안정적으로 작동합니다.",
                "Vortex Node Telegram 채널",
                "이제 Telegram 채널이 생겼습니다! 업데이트 공지, 프로젝트 주요 소식, 테스트 빌드를 그곳에 올릴 예정이니 놓치지 않도록 구독해 주세요.\n\n조금 뒤에는 피드백 기능도 열어 GitHub 사용이 번거로운 분들도 저에게 빠르게 연락하고 버그 스크린샷이나 영상을 보내거나 새 아이디어를 제안하실 수 있게 할 예정입니다.",
                "",
                "",
                "개발자 한마디",
                "이 프로젝트는 완전히 무료로, 제가 여가 시간에 혼자 개발하고 유지하고 있습니다. 오류 수정이나 새로운 아이디어 구현에 시간이 조금 더 걸릴 때 이해해 주시고 기다려 주셔서 감사합니다.\n\n오류를 발견하거나 새 기능을 제안하고 싶다면 GitHub Issues에 남겨 주세요. SNS나 채팅은 알림이 너무 많아 놓치기 쉽습니다. SBrowserX를 사용해 주셔서 감사합니다! 😊",
                "확인했습니다",
                "↓ 끝까지 스크롤하세요",
                "",
                "",
            };
            case "id": return new String[] {
                "Yang Baru di SBrowserX",
                "★ Perbaikan Pemicu Palsu Samsung Pass",
                "Masalah pop-up palsu Samsung Pass pada perangkat yang menjadikannya pengelola sandi default kini teratasi sepenuhnya:\n\n• Bilah alamat dan jendela pencarian diblokir agar tidak mengirim struktur ke Android Autofill, sehingga pop-up «Simpan kata sandi ke Samsung Pass?» tidak lagi muncul di situs maupun setelah menutup browser.\n\n• Dialog internal migrasi dan aktivasi Samsung Pass di dalam browser juga dinonaktifkan sepenuhnya.\n\n• Isi otomatis pada halaman web tetap berjalan stabil untuk semua pengelola sandi: Samsung Pass, Bitwarden, 1Password, Proton Pass, KeePassDX, dan Google.",
                "Saluran Telegram Vortex Node",
                "Sekarang saya punya saluran Telegram! Saya akan membagikan pengumuman pembaruan, berita penting proyek, dan build uji coba di sana. Silakan berlangganan agar tidak ketinggalan.\n\nNanti saya juga akan mengaktifkan masukan di sana agar Anda bisa menghubungi saya dengan cepat, mengirim tangkapan layar atau video bug, maupun mengusulkan ide baru tanpa harus memakai GitHub.",
                "",
                "",
                "Dari saya",
                "Proyek ini dikembangkan dan dipelihara sepenuhnya gratis secara mandiri di waktu luang saya. Terima kasih banyak atas pengertian dan kesabaran jika perbaikan atau ide baru membutuhkan sedikit lebih banyak waktu.\n\nJika kamu menemukan bug atau ingin menyarankan fitur baru, tempat terbaik adalah GitHub Issues karena notifikasi di media sosial dan chat terlalu banyak sehingga mudah terlewat. Terima kasih sudah menggunakan SBrowserX! 😊",
                "Mengerti, terima kasih",
                "↓ Gulir sampai bawah",
                "",
                "",
            };
            case "vi": return new String[] {
                "Có gì mới trong SBrowserX",
                "★ Sửa lỗi bật nhầm thông báo Samsung Pass",
                "Đã khắc phục hoàn toàn tình trạng bật nhầm thông báo Samsung Pass trên các thiết bị đặt nó làm trình quản lý mật khẩu mặc định:\n\n• Chặn thanh địa chỉ và cửa sổ tìm kiếm gửi cấu trúc tới Android Autofill, giúp không còn hiện nhầm cửa sổ «Lưu mật khẩu vào Samsung Pass?» trên trang web và sau khi đóng trình duyệt.\n\n• Vô hiệu hóa hoàn toàn các hộp thoại di chuyển và kích hoạt Samsung Pass nội bộ trong trình duyệt.\n\n• Tính năng tự động điền trên trang web vẫn hoạt động ổn định với mọi trình quản lý: Samsung Pass, Bitwarden, 1Password, Proton Pass, KeePassDX và Google.",
                "Kênh Telegram Vortex Node",
                "Giờ đây tôi đã có kênh Telegram! Tôi sẽ đăng thông báo cập nhật, tin tức quan trọng của dự án và các bản thử nghiệm tại đó. Hãy theo dõi để không bỏ lỡ.\n\nMột chút nữa tôi cũng sẽ bật phản hồi tại đó để bạn có thể liên hệ nhanh với tôi, gửi ảnh hoặc video lỗi và đề xuất ý tưởng mới mà không cần dùng GitHub.",
                "",
                "",
                "Từ mình",
                "Dự án này được mình phát triển và duy trì hoàn toàn miễn phí trong thời gian rảnh. Rất cảm ơn sự thông cảm và kiên nhẫn của bạn nếu việc sửa lỗi hoặc thêm tính năng mới mất thêm chút thời gian.\n\nNếu bạn phát hiện lỗi hoặc muốn đề xuất tính năng, nơi tốt nhất là GitHub Issues vì mạng xã hội và nhóm chat có quá nhiều thông báo nên rất dễ bị sót. Cảm ơn bạn đã sử dụng SBrowserX! 😊",
                "Đã hiểu, cảm ơn",
                "↓ Cuộn xuống cuối",
                "",
                "",
            };
            case "nl": return new String[] {
                "Nieuw in SBrowserX",
                "★ Oplossing voor valse Samsung Pass-meldingen",
                "Valse meldingen van Samsung Pass op apparaten waarop dit de standaard wachtwoordbeheerder is, zijn volledig verholpen:\n\n• De adresbalk en het zoekvenster geven geen structuur meer door aan Android Autofill, waardoor er geen valse vensters zoals «Wachtwoord opslaan in Samsung Pass?» meer verschijnen op websites en na het sluiten van de browser.\n\n• Interne migratie- en activeringsvensters van Samsung Pass in de browser zijn ook volledig uitgeschakeld.\n\n• Automatisch invullen op webpagina's blijft stabiel werken voor elke wachtwoordbeheerder: Samsung Pass, Bitwarden, 1Password, Proton Pass, KeePassDX en Google.",
                "Vortex Node Telegram-kanaal",
                "Ik heb nu een Telegram-kanaal! Daar deel ik update-aankondigingen, belangrijk projectnieuws en testbuilds. Abonneer je om niets te missen.\n\nIets later schakel ik daar ook feedback in zodat je snel contact met me kunt opnemen, screenshots of video's van bugs kunt sturen en nieuwe ideeën kunt voorstellen zonder GitHub te hoeven gebruiken.",
                "",
                "",
                "Van mij",
                "Dit project wordt volledig gratis, zelfstandig en in mijn vrije tijd ontwikkeld en onderhouden. Heel erg bedankt voor je begrip en geduld wanneer oplossingen of nieuwe ideeën iets meer tijd kosten.\n\nAls je een fout vindt of een functie wilt voorstellen, kun je dat het beste melden via GitHub Issues: op sociale media en in chats komen te veel meldingen binnen waardoor iets makkelijk gemist wordt. Bedankt dat je SBrowserX gebruikt! 😊",
                "Begrepen, bedankt",
                "↓ Scroll helemaal naar beneden",
                "",
                "",
            };
            case "sw": return new String[] {
                "Vipya katika SBrowserX",
                "★ Marekebisho ya Arifa za Uongo za Samsung Pass",
                "Arifa za uongo za Samsung Pass kwenye vifaa vilivyomweka kama kidhibiti chaguomsingi cha manenosiri zimeondolewa kabisa:\n\n• Upau wa anwani na dirisha la utafutaji vimezuiwa kutuma muundo kwa Android Autofill, hivyo madirisha ya «Hifadhi nenosiri kwenye Samsung Pass?» hayatokei tena kwenye tovuti wala baada ya kufunga kivinjari.\n\n• Madirisha ya ndani ya uhamishaji na uwashaji wa Samsung Pass ndani ya kivinjari pia yamezimwa kabisa.\n\n• Ujazaji otomatiki kwenye kurasa za wavuti unaendelea kufanya kazi vizuri kwa kidhibiti chochote: Samsung Pass, Bitwarden, 1Password, Proton Pass, KeePassDX na Google.",
                "Kituo cha Telegram cha Vortex Node",
                "Sasa nina kituo cha Telegram! Nitachapisha matangazo ya masasisho, habari muhimu za mradi na matoleo ya majaribio huko. Jiunge ili usikose chochote.\n\nBaadaye kidogo nitawasha pia maoni huko ili uweze kuwasiliana nami haraka, kutuma picha au video za hitilafu na kupendekeza mawazo mapya bila kulazimika kutumia GitHub.",
                "",
                "",
                "Kutoka kwangu",
                "Mradi huu unatengenezwa na kudumishwa bure kabisa kwa juhudi zangu binafsi wakati wa mapumziko. Nashukuru sana kwa uelewa na uvumilivu wako ikiwa marekebisho au mawazo mapya yatachukua muda kidogo zaidi.\n\nUkipata hitilafu au unataka kupendekeza kipengele kipya, mahali bora zaidi ni GitHub Issues kwa sababu arifa za mitandao ya kijamii ni nyingi sana. Asante kwa kutumia SBrowserX! 😊",
                "Nimeelewa, asante",
                "↓ Sogeza hadi mwisho",
                "",
                "",
            };
            default: return new String[] {
                "What's New in SBrowserX",
                "★ Samsung Pass False-Trigger Fix",
                "Completely eliminated false Samsung Pass prompts on devices where Samsung Pass is set as the default password manager:\n\n• Blocked the address bar and search window from exposing autofill structure to Android Autofill, stopping false \"Save password to Samsung Pass?\" and \"Save sign-in info to Samsung Pass?\" popups on websites and after closing the browser.\n\n• Unconditionally disabled Samsung Internet's internal Samsung Pass migration and activation dialogs.\n\n• Webpage autofill continues to work reliably for any selected system password manager: Samsung Pass, Bitwarden, 1Password, Proton Pass, KeePassDX, and Google Password Manager.",
                "Vortex Node Telegram Channel",
                "I now have a Telegram channel! I will post update announcements, important project news, and test builds there. Subscribe so you don't miss anything.\n\nA bit later I will also enable feedback there so you can quickly reach me, share screenshots or videos of bugs, and suggest new ideas without having to use GitHub.",
                "",
                "",
                "From me",
                "This project is developed and maintained completely free of charge, on my own and in my spare time. I truly appreciate your understanding and patience when fixes or new ideas take a little longer.\n\nIf you find a bug or want to suggest a feature, the best place to reach me is GitHub Issues: social media and chat groups generate too many notifications, making it easy to miss messages. Thank you for using SBrowserX and helping make it better! 😊",
                "Got it, thanks",
                "↓ Scroll to the bottom",
                "",
                "",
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
