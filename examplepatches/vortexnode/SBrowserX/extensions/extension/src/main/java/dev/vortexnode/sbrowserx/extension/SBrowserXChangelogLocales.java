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

    public static String getTelegramPromo(String lang) {
        if (lang == null) lang = "en";
        switch (lang) {
            case "ru": return "Подписывайтесь на Telegram-канал @vortex_node: там публикуются анонсы обновлений, тестовые сборки и новости проекта.";
            case "uk": return "Підписуйтеся на Telegram-канал @vortex_node: там публікуються анонси оновлень, тестові збірки та новини проєкту.";
            case "es": return "Suscríbete al canal de Telegram @vortex_node para enterarte de las actualizaciones, compilaciones de prueba y novedades del proyecto.";
            case "pt": return "Inscreva-se no canal do Telegram @vortex_node para acompanhar anúncios de atualizações, versões de teste e novidades do projeto.";
            case "de": return "Abonniere den Telegram-Kanal @vortex_node für Update-Ankündigungen, Testbuilds und Neuigkeiten zum Projekt.";
            case "fr": return "Abonnez-vous à la chaîne Telegram @vortex_node pour suivre les annonces de mises à jour, les versions de test et les actualités du projet.";
            case "it": return "Iscriviti al canale Telegram @vortex_node per rimanere aggiornato su annunci, build di test e novità del progetto.";
            case "pl": return "Subskrybuj kanał Telegram @vortex_node, aby otrzymywać zapowiedzi aktualizacji, wersje testowe i wiadomości o projekcie.";
            case "tr": return "Güncelleme duyuruları, test sürümleri ve proje haberleri için @vortex_node Telegram kanalına abone olun.";
            case "ar": return "اشترك في قناة Telegram @vortex_node لمتابعة إعلانات التحديثات والإصدارات التجريبية وأخبار المشروع.";
            case "fa": return "برای اطلاع از به‌روزرسانی‌ها، نسخه‌های آزمایشی و اخبار پروژه در کانال تلگرام @vortex_node عضو شوید.";
            case "hi": return "अपडेट घोषणाओं, टेस्ट बिल्ड और प्रोजेक्ट समाचारों के लिए @vortex_node Telegram चैनल को सब्सक्राइब करें।";
            case "zh": return "欢迎订阅 @vortex_node Telegram 频道，获取更新公告、测试版本与项目动态。";
            case "ja": return "アップデートの告知、テストビルド、プロジェクトの最新情報は Telegram チャンネル @vortex_node で公開しています。";
            case "ko": return "업데이트 공지, 테스트 빌드 및 프로젝트 소식을 받아보려면 @vortex_node Telegram 채널을 구독하세요.";
            case "id": return "Berlangganan saluran Telegram @vortex_node untuk pengumuman pembaruan, versi uji coba, dan berita proyek.";
            case "vi": return "Đăng ký kênh Telegram @vortex_node để nhận thông báo cập nhật, bản thử nghiệm và tin tức dự án.";
            case "nl": return "Abonneer je op het Telegram-kanaal @vortex_node voor update-aankondigingen, testbuilds en projectnieuws.";
            case "sw": return "Jiunge na kituo cha Telegram @vortex_node kwa matangazo ya masasisho, matoleo ya majaribio na habari za mradi.";
            default: return "Subscribe to the @vortex_node Telegram channel for update announcements, test builds, and project news.";
        }
    }

    public static String[][] getHistory(String lang) {
        if ("ru".equals(lang)) {
            return new String[][] {
                {
                    "v1.5.4",
                    "Фикс ложных срабатываний Samsung Pass и Telegram-канал Vortex Node",
                    "• Полностью устранены ложные окна «Сохранить пароль в Samsung Pass?» в адресной строке, окне поиска и после закрытия браузера при сохранении работы автозаполнения на сайтах.\n\n• Добавлены кликабельные ссылки на Telegram-канал Vortex Node в окне «Что нового» и экране «Поддержать автора»."
                },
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
                    "v1.5.4",
                    "Фікс хибних спрацьовувань Samsung Pass і Telegram-канал Vortex Node",
                    "• Повністю усунуто хибні вікна «Зберегти пароль у Samsung Pass?» в адресному рядку, вікні пошуку та після закриття браузера зі збереженням автозаповнення на сайтах.\n\n• Додано клікабельні посилання на Telegram-канал Vortex Node у вікні «Що нового» та на екрані «Підтримати автора»."
                },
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
                "v1.5.4",
                "Samsung Pass false-trigger fix & Vortex Node Telegram channel",
                "• Eliminated false \"Save password to Samsung Pass?\" prompts in the address bar, search window, and after closing the browser while keeping webpage autofill working.\n\n• Added clickable Vortex Node Telegram channel links in What's New and Support the Author."
            },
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
                "★ Video Assistant Pro: Стеклянная панель One UI и PiP",
                "Обновил плавающую панель управления видео в стиле One UI 8.5 и добавил гибкую настройку режима PiP:\n\n• Единая стеклянная панель One UI: разрозненные кружки заменены на цельную матовую панель с векторными иконками и настраиваемым временем показа (1/3/5/8/10 сек или «Пока видео на экране»).\n\n[[img:v160_pill_gray]]\n\n• Экспериментальный режим PiP (по умолчанию выключен): в настройках «Полезные функции → Видео» появился отдельный тумблер. Когда он выключен, PiP работает как в оригинальном браузере; при включении видео переходит в PiP без чёрных полей даже на сайтах без поддержки (включая YouTube).\n\n[[img:v160_va_settings]]\n\n• Кнопка PiP перенесена на правый край панели: синяя при активном экспериментальном режиме и серая в обычном.\n\n[[img:v160_pill_blue]]\n\n• Убран светлый зазор над верхним градиентом в полноэкранном плеере.",
                "Новые функции",
                "• Галерея онлайн-обоев Bing: на стартовой странице и в её настройках появилась плавная карусель с датой, названием, значком текущих обоев, быстрым применением и сохранением в Галерею.\n\n[[img:v160_bing_gallery]]\n\n• Отладка и логи: в настройках SBrowserX появился раздел «Отладка и логи» с записью подробных событий, выгрузкой в Загрузки, отправкой лога и окном отчёта после сбоев.\n\n[[img:v160_debug_logs]]",
                "Улучшения и оптимизация",
                "• Оптимизация работы новой вкладки: более быстрое и аккуратное открытие без лишних дубликатов.\n\n• Проведена дальнейшая оптимизация движка Chromium для ускорения работы браузера и более быстрого отклика даже при холодном старте.\n\n• Улучшена загрузка значков: иконки сайтов и закладок (в том числе восстановленных из резервной копии) теперь подгружаются быстрее и стабильнее, без пустых заглушек.\n\n• Повышена чёткость отображения обоев высокого разрешения на стартовой странице.\n\n• Расширенное меню стартовой страницы: удержание пальца на пустой области теперь открывает больше возможностей (добавление сайта, создание папки, переход в галерею онлайн-обоев и быстрый доступ к настройкам стартовой).\n\n[[img:v160_sp_longpress]]",
                "От меня",
                "Проект разрабатывается и поддерживается полностью бесплатно, своими силами и в свободное время. Буду очень благодарен за понимание и терпение, если на исправления или новые идеи уходит чуть больше времени.\n\nЕсли вы нашли ошибку или хотите предложить новую функцию, лучше всего писать в Issues на GitHub: в соцсетях и чатах приходит слишком много уведомлений, поэтому там легко что-то упустить. Спасибо, что пользуетесь SBrowserX и помогаете делать его лучше! 😊",
                "Спасибо, всё понятно",
                "↓ Пролистайте список до конца",
                "Закрытые issues",
                "• #51: исправлен светлый зазор над верхним градиентом в полноэкранном видеоплеере и отступ на стартовой странице.",
            };
            case "uk": return new String[] {
                "Що нового в SBrowserX",
                "★ Video Assistant Pro: Скляна панель One UI та PiP",
                "Оновив плаваючу панель керування відео у стилі One UI 8.5 і додав гнучке налаштування режиму PiP:\n\n• Єдина скляна панель One UI: окремі кружки замінено на цільну матову панель з векторними іконками та вибором часу показу (1/3/5/8/10 сек або «Поки відео на екрані»).\n\n[[img:v160_pill_gray]]\n\n• Експериментальний режим PiP (вимкнено за замовчуванням): у «Корисні функції → Відео» з'явився окремий перемикач. Коли вимкнено, PiP працює як в оригінальному браузері; при увімкненні відео переходить у PiP без чорних полів навіть на сайтах без підтримки (включно з YouTube).\n\n[[img:v160_va_settings]]\n\n• Кнопку PiP перенесено на правий край панелі: синя в експериментальному режимі та сіра у звичайному.\n\n[[img:v160_pill_blue]]\n\n• Прибрано світлий зазор над верхнім градієнтом у повноекранному плеєрі.",
                "Нові функції",
                "• Галерея онлайн-шпалер Bing: на стартовій сторінці та в її налаштуваннях з'явилася плавна карусель із датою, назвою, позначкою поточних шпалер, швидким застосуванням і збереженням у Галерею.\n\n[[img:v160_bing_gallery]]\n\n• Налагодження і логи: у налаштуваннях SBrowserX з'явився розділ із записом детальних логів, збереженням у Завантаження, надсиланням і вікном звіту після збоїв.\n\n[[img:v160_debug_logs]]",
                "Покращення та оптимізація",
                "• Оптимізація роботи нової вкладки: швидше та охайніше відкриття без зайвих дублікатів.\n\n• Проведено подальшу оптимізацію рушія Chromium для прискорення роботи браузера та швидшого відгуку навіть під час холодного старту.\n\n• Покращено завантаження значків: іконки сайтів і закладок (зокрема відновлених із резервної копії) тепер підвантажуються швидше й стабільніше, без порожніх заглушок.\n\n• Підвищено чіткість відображення шпалер високої роздільної здатності на стартовій сторінці.\n\n• Розширене меню стартової сторінки: утримання пальця на порожній області тепер відкриває більше можливостей (додавання сайту, створення папки, перехід до галереї онлайн-шпалер і швидкий доступ до налаштувань стартової).\n\n[[img:v160_sp_longpress]]",
                "Від мене",
                "Проєкт розробляється та підтримується повністю безкоштовно, власними силами й у вільний час. Буду дуже вдячний за розуміння і терпіння, якщо на виправлення чи нові ідеї йде трохи більше часу.\n\nЯкщо ви знайшли помилку або хочете запропонувати нову функцію, найкраще писати в Issues на GitHub: у соцмережах і чатах занадто багато сповіщень, тому там легко щось пропустити. Дякую, що користуєтеся SBrowserX і допомагаєте робити його кращим! 😊",
                "Дякую, все зрозуміло",
                "↓ Прогорніть список до кінця",
                "Закриті issues",
                "• #51: виправлено світлий зазор над верхнім градієнтом у повноекранному відеоплеєрі та відступ на стартовій сторінці.",
            };
            case "es": return new String[] {
                "Novedades en SBrowserX",
                "★ Video Assistant Pro: Panel de cristal One UI y PiP",
                "Actualizada la barra flotante de vídeo al estilo One UI 8.5 con control flexible de PiP:\n\n• Panel de cristal unificado: iconos vectoriales y duración configurable (1/3/5/8/10 s o mientras el vídeo esté visible).\n\n[[img:v160_pill_gray]]\n\n• Modo PiP experimental (desactivado por defecto): en Funciones útiles → Vídeo. Desactivado mantiene el PiP original; activado permite PiP sin bordes negros incluso en sitios no compatibles como YouTube.\n\n[[img:v160_va_settings]]\n\n• Botón PiP movido al extremo derecho del panel (azul si está activo, gris en modo original).\n\n[[img:v160_pill_blue]]\n\n• Corregido el hueco superior sobre el degradado en pantalla completa.",
                "Nuevas funciones",
                "• Galería de fondos en línea de Bing: carrusel fluido desde la Página de inicio y sus ajustes con fecha, título, insignia actual, aplicación directa y guardado en la Galería.\n\n[[img:v160_bing_gallery]]\n\n• Depuración y registros: nueva sección en Ajustes de SBrowserX para registro detallado, exportación, envío y diálogo tras cierres inesperados.\n\n[[img:v160_debug_logs]]",
                "Mejoras y optimización",
                "• Optimización de la nueva pestaña: apertura más rápida y ordenada sin duplicados innecesarios.\n\n• Se ha optimizado aún más el motor Chromium para acelerar la navegación y mejorar la respuesta incluso en arranques en frío.\n\n• Carga de iconos mejorada: los iconos de sitios web y marcadores (incluidos los restaurados) ahora cargan más rápido y con mayor estabilidad, sin marcadores vacíos.\n\n• Mayor nitidez al mostrar fondos de pantalla de alta resolución en la Página de inicio.\n\n• Menú ampliado en la Página de inicio: mantener pulsado un espacio vacío ahora ofrece más opciones (añadir sitio, crear carpeta, abrir la galería de fondos en línea e ir a los ajustes de la Página de inicio).\n\n[[img:v160_sp_longpress]]",
                "De mi parte",
                "Este proyecto se desarrolla y mantiene totalmente gratis, por mi cuenta y en mi tiempo libre. Agradezco mucho tu comprensión y paciencia cuando las correcciones o nuevas ideas toman un poco más de tiempo.\n\nSi encuentras un error o quieres sugerir una función, el mejor lugar es GitHub Issues: en redes sociales y chats llegan demasiadas notificaciones y es fácil perder algo. ¡Gracias por usar SBrowserX y ayudar a mejorarlo! 😊",
                "Entendido, gracias",
                "↓ Desplázate hasta el final",
                "Issues cerrados",
                "• #51: corregido el espacio superior sobre el degradado del reproductor en pantalla completa y el margen de la Página de inicio.",
            };
            case "pt": return new String[] {
                "Novidades no SBrowserX",
                "★ Video Assistant Pro: Painel de vidro One UI e PiP",
                "Atualizada a barra flutuante de vídeo no estilo One UI 8.5 com novo controle de PiP:\n\n• Painel de vidro unificado: ícones vetoriais e tempo de exibição configurável (1/3/5/8/10 s ou enquanto o vídeo estiver visível).\n\n[[img:v160_pill_gray]]\n\n• Modo PiP experimental (desativado por padrão): em Recursos úteis → Vídeo. Desativado mantém o PiP original; ativado habilita PiP sem barras pretas mesmo em sites sem suporte como o YouTube.\n\n[[img:v160_va_settings]]\n\n• Botão PiP movido para a extremidade direita do painel (azul quando ativo, cinza no modo padrão).\n\n[[img:v160_pill_blue]]\n\n• Corrigida a faixa superior no modo tela cheia.",
                "Novos recursos",
                "• Galeria de papéis de parede online do Bing: carrossel suave na Página inicial e nas configurações com data, título, selo atual, aplicação rápida e salvamento na Galeria.\n\n[[img:v160_bing_gallery]]\n\n• Depuração e logs: nova seção nos ajustes do SBrowserX para registro detalhado, exportação, compartilhamento e relatório automático de falhas.\n\n[[img:v160_debug_logs]]",
                "Melhorias e otimizações",
                "• Otimização da nova guia: abertura mais rápida e organizada, sem duplicatas desnecessárias.\n\n• Otimização adicional do motor Chromium para acelerar a navegação e garantir resposta mais ágil mesmo na inicialização a frio.\n\n• Carregamento de ícones aprimorado: ícones de sites e favoritos (incluindo os restaurados) agora carregam mais rápido e com mais estabilidade, sem espaços vazios.\n\n• Maior nitidez na exibição de papéis de parede em alta resolução na Página inicial.\n\n• Menu expandido na Página inicial: manter o dedo pressionado em uma área vazia agora oferece mais recursos (adicionar site, criar pasta, abrir a galeria de papéis de parede online e acessar os ajustes da Página inicial).\n\n[[img:v160_sp_longpress]]",
                "De mim",
                "Este projeto é desenvolvido e mantido totalmente de graça, por conta própria e no meu tempo livre. Agradeço muito pela compreensão e paciência quando correções ou novas ideias levam um pouco mais de tempo.\n\nSe encontrar um erro ou quiser sugerir um recurso, o melhor lugar é o GitHub Issues: em redes sociais e chats há notificações demais e algo pode passar despercebido. Obrigado por usar o SBrowserX e ajudar a torná-lo melhor! 😊",
                "Entendi, obrigado",
                "↓ Role até o final",
                "Issues fechados",
                "• #51: corrigido o espaço acima do gradiente superior no player em tela cheia e o espaçamento da Página inicial.",
            };
            case "de": return new String[] {
                "Neu in SBrowserX",
                "★ Video Assistant Pro: One UI Glasleiste & PiP",
                "Schwebende Videoleiste im One UI 8.5 Stil aktualisiert und PiP flexibel gemacht:\n\n• Einheitliche Glasleiste: Vektorsymbole und einstellbare Anzeigedauer (1/3/5/8/10 Sek. oder solange das Video sichtbar ist).\n\n[[img:v160_pill_gray]]\n\n• Experimenteller PiP-Modus (standardmäßig AUS): unter Nützliche Funktionen → Video. Aus behält das Standard-PiP bei; Ein aktiviert PiP ohne schwarze Ränder auch auf nicht unterstützten Seiten wie YouTube.\n\n[[img:v160_va_settings]]\n\n• PiP-Taste ganz nach rechts verschoben (blau wenn aktiv, grau im Standardmodus).\n\n[[img:v160_pill_blue]]\n\n• Oberen Randabstand im Vollbild korrigiert.",
                "Neue Funktionen",
                "• Bing Online-Hintergrundgalerie: flüssiges Karussell auf der Startseite und in den Einstellungen mit Datum, Titel, Aktuell-Abzeichen und Speichern in der Galerie.\n\n[[img:v160_bing_gallery]]\n\n• Debug & Protokolle: neuer Bereich in den SBrowserX-Einstellungen für detaillierte Logs, Export, Teilen und Absturzberichte.\n\n[[img:v160_debug_logs]]",
                "Verbesserungen & Optimierung",
                "• Optimierung neuer Tabs: schnelleres und saubereres Öffnen ohne unnötige Duplikate.\n\n• Weitere Optimierung der Chromium-Engine für schnelleres Surfen und direktere Reaktion selbst beim Kaltstart.\n\n• Verbessertes Laden von Symbolen: Website- und Lesezeichen-Symbole (einschließlich wiederhergestellter Lesezeichen) laden jetzt schneller und zuverlässiger ohne leere Platzhalter.\n\n• Schärfere Darstellung hochauflösender Hintergrundbilder auf der Startseite.\n\n• Erweitertes Startseiten-Menü: Langes Drücken auf eine leere Fläche bietet jetzt deutlich mehr Möglichkeiten (Website hinzufügen, Ordner erstellen, Online-Hintergrundgalerie öffnen und Startseiten-Einstellungen aufrufen).\n\n[[img:v160_sp_longpress]]",
                "Von mir",
                "Dieses Projekt wird komplett kostenlos, eigenständig und in meiner Freizeit entwickelt und gepflegt. Vielen Dank für dein Verständnis und deine Geduld, wenn Fehlerbehebungen oder neue Ideen etwas mehr Zeit brauchen.\n\nWenn du einen Fehler findest oder eine Funktion vorschlagen möchtest, melde dich am besten über GitHub Issues: in sozialen Netzwerken und Chats gehen Nachrichten leicht unter. Danke, dass du SBrowserX nutzt und hilfst, es besser zu machen! 😊",
                "Verstanden, danke",
                "↓ Bis zum Ende scrollen",
                "Geschlossene issues",
                "• #51: hellen Spalt über dem oberen Vollbild-Player-Verlauf und Startseiten-Abstand behoben.",
            };
            case "fr": return new String[] {
                "Nouveautés dans SBrowserX",
                "★ Video Assistant Pro : Barre en verre One UI et PiP",
                "Barre vidéo flottante repensée dans le style One UI 8.5 avec un contrôle PiP dédié :\n\n• Barre en verre unifiée : icônes vectorielles et durée d'affichage réglable (1/3/5/8/10 s ou tant que la vidéo est visible).\n\n[[img:v160_pill_gray]]\n\n• Mode PiP expérimental (désactivé par défaut) : dans Fonctions utiles → Vidéo. Désactivé conserve le PiP d'origine ; activé permet le PiP sans bandes noires même sur des sites non pris en charge comme YouTube.\n\n[[img:v160_va_settings]]\n\n• Bouton PiP déplacé tout à droite du panneau (bleu si actif, gris sinon).\n\n[[img:v160_pill_blue]]\n\n• Correction de l'espace supérieur en plein écran.",
                "Nouvelles fonctionnalités",
                "• Galerie de fonds d'écran en ligne Bing : carrousel fluide depuis la Page d'accueil et ses paramètres avec date, titre, badge actuel, application directe et enregistrement.\n\n[[img:v160_bing_gallery]]\n\n• Débogage et journaux : nouvelle section dans les paramètres SBrowserX pour journaux détaillés, export, partage et rapport après plantage.\n\n[[img:v160_debug_logs]]",
                "Améliorations et optimisation",
                "• Optimisation du nouvel onglet : ouverture plus rapide et plus nette sans doublons inutiles.\n\n• Optimisation supplémentaire du moteur Chromium pour une navigation plus fluide et une réactivité accrue, même au démarrage à froid.\n\n• Chargement des icônes amélioré : les icônes des sites et des favoris (y compris ceux restaurés) se chargent désormais plus vite et plus durablement, sans icônes vides.\n\n• Affichage plus net des fonds d'écran haute résolution sur la Page d'accueil.\n\n• Menu étendu sur la Page d'accueil : un appui long sur une zone vide offre désormais plus d'options (ajouter un site, créer un dossier, ouvrir la galerie de fonds d'écran en ligne et accéder aux paramètres de la Page d'accueil).\n\n[[img:v160_sp_longpress]]",
                "De ma part",
                "Ce projet est développé et maintenu entièrement gratuitement, par mes propres moyens et sur mon temps libre. Je vous remercie vivement pour votre compréhension et votre patience lorsque les corrections ou nouvelles idées demandent un peu plus de temps.\n\nSi vous trouvez un bug ou souhaitez proposer une fonctionnalité, le mieux est d'écrire dans GitHub Issues : sur les réseaux sociaux et chats, les notifications sont trop nombreuses et on peut facilement rater un message. Merci d'utiliser SBrowserX et d'aider à l'améliorer ! 😊",
                "Compris, merci",
                "↓ Faites défiler jusqu'en bas",
                "Issues fermées",
                "• #51 : correction de l'espace clair au-dessus du dégradé supérieur du lecteur plein écran et de la marge d'accueil.",
            };
            case "it": return new String[] {
                "Novità in SBrowserX",
                "★ Video Assistant Pro: Barra in vetro One UI e PiP",
                "Rinnovata la barra video flottante in stile One UI 8.5 con controllo PiP dedicato:\n\n• Barra in vetro unificata: icone vettoriali e durata regolabile (1/3/5/8/10 s o finché il video è visibile).\n\n[[img:v160_pill_gray]]\n\n• Modalità PiP sperimentale (disattiva di default): in Funzioni utili → Video. Disattiva mantiene il PiP originale; attiva abilita il PiP senza bande nere anche su siti non supportati come YouTube.\n\n[[img:v160_va_settings]]\n\n• Pulsante PiP spostato all'estrema destra della barra (blu se attivo, grigio altrimenti).\n\n[[img:v160_pill_blue]]\n\n• Corretto lo spazio superiore a schermo intero.",
                "Nuove funzionalità",
                "• Galleria sfondi online Bing: carosello fluido dalla Pagina iniziale e dalle impostazioni con data, titolo, badge attuale, applicazione rapida e salvataggio in Galleria.\n\n[[img:v160_bing_gallery]]\n\n• Debug e log: nuova sezione nelle impostazioni SBrowserX per log dettagliati, esportazione, condivisione e segnalazione crash.\n\n[[img:v160_debug_logs]]",
                "Miglioramenti e ottimizzazione",
                "• Ottimizzazione della nuova scheda: apertura più rapida e ordinata senza duplicati superflui.\n\n• Ulteriore ottimizzazione del motore Chromium per velocizzare la navigazione e migliorare la reattività anche all'avvio a freddo.\n\n• Caricamento icone migliorato: le icone di siti e segnalibri (inclusi quelli ripristinati) ora si caricano più velocemente e in modo più stabile, senza segnaposto vuoti.\n\n• Maggiore nitidezza degli sfondi ad alta risoluzione nella Pagina iniziale.\n\n• Menu esteso nella Pagina iniziale: tenere premuto su un'area vuota ora offre più funzioni (aggiungere un sito, creare una cartella, aprire la galleria sfondi online e accedere alle impostazioni della Pagina iniziale).\n\n[[img:v160_sp_longpress]]",
                "Da parte mia",
                "Questo progetto è sviluppato e mantenuto completamente gratis, da solo e nel mio tempo libero. Ti ringrazio molto per la comprensione e la pazienza se le correzioni o le nuove idee richiedono un po' più di tempo.\n\nSe trovi un errore o vuoi suggerire una funzione, il posto migliore è GitHub Issues: su social e chat arrivano troppe notifiche ed è facile perdere qualcosa. Grazie per usare SBrowserX e aiutare a migliorarlo! 😊",
                "Capito, grazie",
                "↓ Scorri fino in fondo",
                "Issues chiuse",
                "• #51: corretto il margine chiaro sopra il gradiente superiore del lettore a schermo intero e la spaziatura della Pagina iniziale.",
            };
            case "pl": return new String[] {
                "Nowości w SBrowserX",
                "★ Video Assistant Pro: Szklany panel One UI i PiP",
                "Odświeżono pływający panel wideo w stylu One UI 8.5 i dodano ustawienia PiP:\n\n• Jednolity szklany panel: ikony wektorowe i regulowany czas wyświetlania (1/3/5/8/10 s lub dopóki wideo jest widoczne).\n\n[[img:v160_pill_gray]]\n\n• Eksperymentalny tryb PiP (domyślnie WYŁ.): w Przydatne funkcje → Wideo. Wyłączony zachowuje oryginalny PiP; włączony uruchamia PiP bez czarnych pasów nawet na nieobsługiwanych stronach, takich jak YouTube.\n\n[[img:v160_va_settings]]\n\n• Przycisk PiP przeniesiony na prawą krawędź panelu (niebieski gdy aktywny, szary w trybie standardowym).\n\n[[img:v160_pill_blue]]\n\n• Poprawiono górny gradient pełnego ekranu.",
                "Nowe funkcje",
                "• Galeria tapet online Bing: płynna karuzela dostępna ze Strony startowej i jej ustawień z datą, tytułem, plakietką bieżącej tapety i zapisem do Galerii.\n\n[[img:v160_bing_gallery]]\n\n• Debugowanie i logi: nowa sekcja w ustawieniach SBrowserX do szczegółowego logowania, zapisu, udostępniania i raportów awarii.\n\n[[img:v160_debug_logs]]",
                "Ulepszenia i optymalizacja",
                "• Optymalizacja nowej karty: szybsze i bardziej uporządkowane otwieranie bez zbędnych duplikatów.\n\n• Dalsza optymalizacja silnika Chromium przyspieszająca działanie przeglądarki i reakcję nawet przy zimnym starcie.\n\n• Ulepszone ładowanie ikon: ikony stron i zakładek (w tym przywróconych z kopii) ładują się teraz szybciej i stabilniej, bez pustych symboli zastępczych.\n\n• Wyraźniejsze wyświetlanie tapet w wysokiej rozdzielczości na Stronie startowej.\n\n• Rozszerzone menu Strony startowej: przytrzymanie palca na pustym obszarze daje teraz znacznie więcej możliwości (dodanie strony, utworzenie folderu, galeria tapet online i szybkie przejście do ustawień Strony startowej).\n\n[[img:v160_sp_longpress]]",
                "Ode mnie",
                "Projekt jest rozwijany i utrzymywany całkowicie za darmo, samodzielnie i w moim wolnym czasie. Będę bardzo wdzięczny za wyrozumiałość i cierpliwość, gdy poprawki lub nowe pomysły zajmują trochę więcej czasu.\n\nJeśli znajdziesz błąd lub chcesz zaproponować nową funkcję, najlepiej napisać w GitHub Issues: w mediach społecznościowych i na czatach przychodzi zbyt wiele powiadomień i łatwo coś przeoczyć. Dziękuję, że korzystasz z SBrowserX i pomagasz go ulepszać! 😊",
                "Rozumiem, dzięki",
                "↓ Przewiń do końca",
                "Zamknięte issues",
                "• #51: naprawiono jasną przerwę nad górnym gradientem odtwarzacza pełnoekranowego i odstęp strony startowej.",
            };
            case "tr": return new String[] {
                "SBrowserX Yenilikleri",
                "★ Video Assistant Pro: One UI Cam Panel ve PiP",
                "Yüzen video denetim paneli One UI 8.5 tarzında yenilendi ve PiP kontrolü eklendi:\n\n• Birleşik cam panel: vektör simgeler ve ayarlanabilir görünüm süresi (1/3/5/8/10 sn veya video ekrandayken).\n\n[[img:v160_pill_gray]]\n\n• Deneysel PiP modu (varsayılan KAPALI): Yararlı özellikler → Video altında. Kapalıyken orijinal PiP korunur; açıkken YouTube dahil desteklenmeyen sitelerde bile siyah kenarlıksız PiP çalışır.\n\n[[img:v160_va_settings]]\n\n• PiP düğmesi panelin en sağına taşındı (etkinken mavi, normalde gri).\n\n[[img:v160_pill_blue]]\n\n• Tam ekran üst gradyan boşluğu düzeltildi.",
                "Yeni özellikler",
                "• Bing Çevrimiçi Duvar Kağıdı Galerisi: Başlangıç Sayfası ve ayarlarından tarih, başlık, geçerli rozet, tek dokunuşla uygulama ve Galeriye kaydetme özellikli akıcı karusel.\n\n[[img:v160_bing_gallery]]\n\n• Hata ayıklama ve günlükler: SBrowserX ayarlarında ayrıntılı günlük kaydı, dışa aktarma, paylaşma ve çökme raporu bölümü.\n\n[[img:v160_debug_logs]]",
                "İyileştirmeler ve optimizasyon",
                "• Yeni sekme optimizasyonu: gereksiz kopyalar olmadan daha hızlı ve düzenli açılış.\n\n• Soğuk başlangıçta bile daha hızlı gezinme ve tepki süresi için Chromium motorunda ek optimizasyonlar yapıldı.\n\n• Simge yüklemesi iyileştirildi: site ve yer imi simgeleri (geri yüklenenler dahil) artık boş yer tutucular olmadan daha hızlı ve kararlı yükleniyor.\n\n• Başlangıç Sayfasında yüksek çözünürlüklü duvar kağıtları daha net görüntüleniyor.\n\n• Genişletilmiş Başlangıç Sayfası menüsü: boş bir alana uzun basmak artık daha fazla seçenek sunuyor (site ekleme, klasör oluşturma, çevrimiçi duvar kağıdı galerisi ve Başlangıç Sayfası ayarları).\n\n[[img:v160_sp_longpress]]",
                "Benden",
                "Bu proje tamamen ücretsiz olarak, kendi imkanlarımla ve boş zamanlarımda geliştirilip sürdürülüyor. Düzeltmeler veya yeni fikirler biraz daha fazla zaman aldığında göstereceğiniz anlayış ve sabır için çok teşekkür ederim.\n\nBir hata bulursanız veya yeni bir özellik önermek isterseniz en iyi yer GitHub Issues: sosyal medya ve sohbetlerde çok fazla bildirim geldiği için gözden kaçabiliyor. SBrowserX kullandığınız ve gelişmesine yardımcı olduğunuz için teşekkürler! 😊",
                "Anladım, teşekkürler",
                "↓ Sona kadar kaydırın",
                "Kapatılan issues",
                "• #51: tam ekran video oynatıcı üst gradyan boşluğu ve Başlangıç Sayfası üst boşluğu düzeltildi.",
            };
            case "ar": return new String[] {
                "الجديد في SBrowserX",
                "★ Video Assistant Pro: لوحة One UI الزجاجية و PiP",
                "تم تحديث شريط التحكم العائم بالفيديو بأسلوب One UI 8.5 مع إضافة تحكم مرن في وضع PiP:\n\n• لوحة زجاجية موحدة: أيقونات متجهة ومدة عرض قابلة للتخصيص (1/3/5/8/10 ثوانٍ أو أثناء ظهور الفيديو).\n\n[[img:v160_pill_gray]]\n\n• وضع PiP التجريبي (معطّل افتراضيًا): في الميزات المفيدة ← الفيديو. عند التعطيل يعمل كالأصلي، وعند التفعيل يعمل PiP دون حواف سوداء حتى على المواقع غير المدعومة مثل YouTube.\n\n[[img:v160_va_settings]]\n\n• نقل زر PiP إلى أقصى يمين اللوحة (أزرق عند التفعيل ورمادي في الوضع العادي).\n\n[[img:v160_pill_blue]]\n\n• إزالة الفراغ العلوي في وضع ملء الشاشة.",
                "ميزات جديدة",
                "• معرض خلفيات Bing عبر الإنترنت: شريط تمرير سلس من صفحة البداية وإعداداتها مع التاريخ والعنوان وشارة الخلفية الحالية والتطبيق الفوري والحفظ في المعرض.\n\n[[img:v160_bing_gallery]]\n\n• التصحيح والسجلات: قسم جديد في إعدادات SBrowserX لتسجيل الأحداث المفصل والتصدير والمشاركة وتقارير الأعطال.\n\n[[img:v160_debug_logs]]",
                "تحسينات وأداء",
                "• تحسين عمل علامة التبويب الجديدة: فتح أسرع وأكثر تنظيمًا دون تكرار غير ضروري.\n\n• مزيد من التحسينات على محرك Chromium لتسريع التصفح وتحسين الاستجابة حتى عند التشغيل البارد.\n\n• تحسين تحميل الأيقونات: أصبحت أيقونات المواقع والإشارات المرجعية (بما في ذلك المستعادة) تُحمّل بشكل أسرع وأكثر استقرارًا دون أيقونات فارغة.\n\n• عرض أكثر وضوحًا لخلفيات الشاشة عالية الدقة في صفحة البداية.\n\n• قائمة موسّعة في صفحة البداية: الضغط المطوّل على مساحة فارغة يوفّر الآن خيارات أكثر (إضافة موقع، إنشاء مجلد، معرض الخلفيات عبر الإنترنت، والانتقال السريع إلى إعدادات صفحة البداية).\n\n[[img:v160_sp_longpress]]",
                "منّي إليكم",
                "يتم تطوير هذا المشروع وصيانته مجاناً بالكامل بجهدي الشخصي وفي وقت فراغي. أقدّر كثيراً تفهمكم وصبركم إذا استغرقت الإصلاحات أو الأفكار الجديدة وقتاً أطول قليلاً.\n\nإذا وجدت خطأ أو أردت اقتراح ميزة جديدة، فمن الأفضل الكتابة في GitHub Issues لأن كثرة الإشعارات في الشبكات الاجتماعية والدردشات تجعل من السهل تفويت الرسائل. شكراً لاستخدامكم SBrowserX ومساهمتكم في تحسينه! 😊",
                "فهمت، شكراً",
                "↓ مرر حتى النهاية",
                "issues مغلقة",
                "• #51: إصلاح الفجوة العلوية فوق التدرج في مشغل الفيديو بملء الشاشة وهامش صفحة البداية.",
            };
            case "fa": return new String[] {
                "تغییرات جدید SBrowserX",
                "★ Video Assistant Pro: پنل شیشه‌ای One UI و PiP",
                "پنل شناور کنترل ویدیو به سبک One UI 8.5 به‌روزرسانی شد و تنظیمات منعطف PiP اضافه گردید:\n\n• پنل شیشه‌ای یکپارچه: آیکون‌های برداری و مدت زمان نمایش قابل تنظیم (1/3/5/8/10 ثانیه یا تا زمانی که ویدیو روی صفحه است).\n\n[[img:v160_pill_gray]]\n\n• حالت آزمایشی PiP (به‌صورت پیش‌فرض خاموش): در ویژگی‌های مفید ← ویدیو. در حالت خاموش مانند مرورگر اصلی کار می‌کند و در حالت روشن حتی در سایت‌های پشتیبانی‌نشده مثل YouTube بدون حاشیه سیاه اجرا می‌شود.\n\n[[img:v160_va_settings]]\n\n• انتقال دکمه PiP به لبه راست پنل (در حالت فعال آبی و در حالت عادی خاکستری).\n\n[[img:v160_pill_blue]]\n\n• برطرف شدن فاصله روشن بالای گرادیانت در پخش‌کننده تمام‌صفحه.",
                "ویژگی‌های جدید",
                "• گالری تصاویر زمینه آنلاین Bing: کاروسل روان در صفحه شروع و تنظیمات آن همراه با تاریخ، عنوان، نشان تصویر فعلی، اعمال سریع و ذخیره در گالری.\n\n[[img:v160_bing_gallery]]\n\n• اشکال‌زدایی و گزارش‌ها: بخش جدید در تنظیمات SBrowserX برای ثبت جزئیات، ذخیره در دانلودها، اشتراک‌گذاری و گزارش خطا پس از کرش.\n\n[[img:v160_debug_logs]]",
                "بهبودها و بهینه‌سازی",
                "• بهینه‌سازی عملکرد زبانه جدید: باز شدن سریع‌تر و مرتب‌تر بدون زبانه‌های تکراری اضافی.\n\n• بهینه‌سازی بیشتر موتور Chromium برای سرعت بالاتر مرورگر و پاسخ‌دهی سریع‌تر حتی در اجرای سرد.\n\n• بهبود بارگذاری آیکون‌ها: آیکون وب‌سایت‌ها و نشانک‌ها (از جمله موارد بازیابی‌شده) اکنون سریع‌تر و پایدارتر و بدون آیکون خالی بارگذاری می‌شوند.\n\n• نمایش شفاف‌تر تصاویر زمینه باکیفیت در صفحه شروع.\n\n• منوی گسترده‌تر صفحه شروع: نگه داشتن انگشت روی فضای خالی صفحه اکنون امکانات بیشتری ارائه می‌دهد (افزودن سایت، ساخت پوشه، گالری تصاویر زمینه آنلاین و دسترسی سریع به تنظیمات صفحه شروع).\n\n[[img:v160_sp_longpress]]",
                "از طرف من",
                "این پروژه کاملاً رایگان، به‌صورت مستقل و در اوقات فراغت من توسعه و پشتیبانی می‌شود. از درک و صبوری شما در زمانی که رفع خطاها یا ایده‌های جدید کمی بیشتر طول می‌کشد بسیار سپاسگزارم.\n\nاگر خطایی پیدا کردید یا پیشنهادی دارید، بهترین جا GitHub Issues است چون در شبکه‌های اجتماعی و چت‌ها اعلان‌ها زیاد است و ممکن است پیامی جا بماند. ممنون که از SBrowserX استفاده می‌کنید و به بهتر شدنش کمک می‌کنید! 😊",
                "متوجه شدم، ممنون",
                "↓ تا پایین پیمایش کنید",
                "issues بسته‌شده",
                "• #51: رفع شکاف روشن بالای گرادیانت پخش‌کننده تمام‌صفحه و حاشیه صفحه شروع.",
            };
            case "hi": return new String[] {
                "SBrowserX में नया क्या है",
                "★ Video Assistant Pro: One UI ग्लास पैनल और PiP",
                "One UI 8.5 शैली में फ़्लोटिंग वीडियो कंट्रोल पैनल को अपडेट किया गया है और लचीली PiP सेटिंग जोड़ी गई है:\n\n• एकीकृत ग्लास पैनल: वेक्टर आइकन और समायोज्य प्रदर्शन समय (1/3/5/8/10 सेकंड या जब तक वीडियो स्क्रीन पर हो)।\n\n[[img:v160_pill_gray]]\n\n• प्रायोगिक PiP मोड (डिफ़ॉल्ट रूप से बंद): उपयोगी सुविधाएँ → वीडियो में नया टॉगल। बंद रहने पर मूल ब्राउज़र की तरह काम करता है; चालू करने पर YouTube सहित असमर्थित साइटों पर भी बिना काली पट्टियों के PiP चलता है।\n\n[[img:v160_va_settings]]\n\n• PiP बटन को पैनल के दाएँ किनारे पर ले जाया गया (सक्रिय होने पर नीला, सामान्य में ग्रे)।\n\n[[img:v160_pill_blue]]\n\n• फ़ुलस्क्रीन प्लेयर में ऊपरी खाली जगह ठीक की गई।",
                "नई सुविधाएँ",
                "• Bing ऑनलाइन वॉलपेपर गैलरी: स्टार्ट पेज और सेटिंग्स में तारीख, शीर्षक, वर्तमान बैज, तुरंत लागू करने और गैलरी में सहेजने के साथ स्मूद कैरसेल।\n\n[[img:v160_bing_gallery]]\n\n• डीबग और लॉग: SBrowserX सेटिंग्स में विस्तृत लॉगिंग, डाउनलोड में सेव, शेयर और क्रैश रिपोर्ट डायलॉग के साथ नया सेक्शन।\n\n[[img:v160_debug_logs]]",
                "सुधार और अनुकूलन",
                "• नए टैब का अनुकूलन: अनावश्यक डुप्लिकेट के बिना तेज़ और साफ टैब खोलना।\n\n• कोल्ड स्टार्ट पर भी तेज़ ब्राउज़िंग और बेहतर प्रतिक्रिया के लिए Chromium इंजन का और अधिक अनुकूलन किया गया है।\n\n• आइकन लोडिंग में सुधार: वेबसाइट और बुकमार्क आइकन (पुनर्स्थापित बुकमार्क सहित) अब बिना खाली प्लेसहोल्डर के तेज़ी से और अधिक स्थिरता से लोड होते हैं।\n\n• स्टार्ट पेज पर उच्च-रिज़ॉल्यूशन वॉलपेपर अधिक स्पष्ट दिखते हैं।\n\n• विस्तारित स्टार्ट पेज मेनू: खाली जगह पर देर तक दबाने पर अब अधिक विकल्प मिलते हैं (साइट जोड़ें, फ़ोल्डर बनाएँ, ऑनलाइन वॉलपेपर गैलरी खोलें और स्टार्ट पेज सेटिंग्स में जाएँ)।\n\n[[img:v160_sp_longpress]]",
                "मेरी ओर से",
                "यह प्रोजेक्ट पूरी तरह मुफ़्त, मेरे अपने प्रयासों से और खाली समय में विकसित और मेंटेन किया जाता है। सुधारों या नए विचारों में थोड़ा अधिक समय लगने पर आपकी समझ और धैर्य के लिए बहुत धन्यवाद।\n\nअगर आपको कोई बग मिले या नई सुविधा का सुझाव देना हो, तो GitHub Issues सबसे बेहतर जगह है क्योंकि सोशल मीडिया और चैट में बहुत सारे नोटिफिकेशन आते हैं। SBrowserX का उपयोग करने और इसे बेहतर बनाने में मदद करने के लिए धन्यवाद! 😊",
                "समझ गया, धन्यवाद",
                "↓ नीचे तक स्क्रॉल करें",
                "बंद किए गए issues",
                "• #51: फुलस्क्रीन वीडियो प्लेयर के ऊपरी ग्रेडिएंट के ऊपर का हल्का गैप और स्टार्ट पेज मार्जिन ठीक किया गया।",
            };
            case "zh": return new String[] {
                "SBrowserX 更新内容",
                "★ Video Assistant Pro：One UI 玻璃控制栏与 PiP",
                "采用 One UI 8.5 风格重制了悬浮视频控制栏，并新增灵活的画中画（PiP）设置：\n\n• 一体化玻璃控制栏：采用矢量图标，支持自定义显示时长（1/3/5/8/10 秒或播放期间常驻）。\n\n[[img:v160_pill_gray]]\n\n• 实验性 PiP 模式（默认关闭）：位于「实用功能 → 视频」。关闭时保持原版行为；开启后即使在 YouTube 等不支持的网站上也能实现无黑边画中画。\n\n[[img:v160_va_settings]]\n\n• PiP 按钮移至控制栏最右侧（开启实验模式时为蓝色，常规模式为灰色）。\n\n[[img:v160_pill_blue]]\n\n• 修复了全屏播放器顶部渐变上方的浅色间隙。",
                "新功能",
                "• 必应在线壁纸图库：在起始页及其设置中新增流畅轮播，支持查看日期与标题、当前壁纸标识、一键应用及保存到相册。\n\n[[img:v160_bing_gallery]]\n\n• 调试与日志：SBrowserX 设置新增调试区，支持详细日志记录、导出到下载、分享日志及崩溃后自动弹出报告。\n\n[[img:v160_debug_logs]]",
                "改进与优化",
                "• 新标签页优化：打开更快、更整洁，减少不必要的重复标签页。\n\n• 进一步优化 Chromium 内核，提升浏览速度与冷启动响应表现。\n\n• 图标加载改进：网站图标与书签图标（包括从备份恢复的书签）现在加载更快、更稳定，不再出现空白占位符。\n\n• 起始页高分辨率壁纸显示更加清晰锐利。\n\n• 增强的起始页长按菜单：长按起始页空白区域现在提供更多选项（添加网站、创建文件夹、在线壁纸图库以及快速进入起始页设置）。\n\n[[img:v160_sp_longpress]]",
                "开发者寄语",
                "本项目完全免费，由我在业余时间独立开发和维护。如果修复问题或实现新想法需要多一点时间，非常感谢你的理解与耐心。\n\n如果你发现了问题或想提出新功能建议，最好在 GitHub Issues 中反馈：社交平台和群聊通知太多，很容易遗漏。感谢你使用 SBrowserX 并帮助它变得更好！😊",
                "明白了，谢谢",
                "↓ 向下滚动到底部",
                "已关闭的 issues",
                "• #51：修复全屏视频播放器顶部渐变上方亮色缝隙及起始页顶部间距。",
            };
            case "ja": return new String[] {
                "SBrowserX の新機能",
                "★ Video Assistant Pro：One UI ガラスパネルと PiP",
                "One UI 8.5 スタイルでフローティング動画パネルを刷新し、柔軟な PiP 設定を追加しました：\n\n• 一体型ガラスパネル：ベクターアイコンと表示時間の調整（1/3/5/8/10秒または動画表示中）。\n\n[[img:v160_pill_gray]]\n\n• 実験的 PiP モード（初期設定オフ）：「便利な機能 → 動画」に追加。オフ時は純正ブラウザと同じ動作、オン時は YouTube などの非対応サイトでも黒帯なしの PiP が可能です。\n\n[[img:v160_va_settings]]\n\n• PiP ボタンをパネル右端に配置（有効時は青、通常時はグレー）。\n\n[[img:v160_pill_blue]]\n\n• 全画面プレーヤー上部の明るい隙間を修正しました。",
                "新機能",
                "• Bing オンライン壁紙ギャラリー：スタートページと設定から日付・タイトル・現在使用中バッジ付きカルーセルで壁紙を適用・保存できます。\n\n[[img:v160_bing_gallery]]\n\n• デバッグとログ：SBrowserX 設定に詳細ログ記録、保存、共有、クラッシュレポート表示を追加しました。\n\n[[img:v160_debug_logs]]",
                "改善と最適化",
                "• 新しいタブの最適化：不要な重複を作らず、より速くすっきりと開けます。\n\n• コールドスタート時でもより速く快適に動作するよう Chromium エンジンをさらに最適化しました。\n\n• アイコン読み込みの改善：サイトやブックマーク（復元したものを含む）のアイコンが、空白の仮アイコンにならずより速く安定して読み込まれます。\n\n• スタートページの高解像度壁紙をより鮮明に表示します。\n\n• スタートページの拡張メニュー：空白部分を長押しすると、より多くの操作（サイト追加、フォルダ作成、オンライン壁紙ギャラリー、スタートページ設定）を利用できます。\n\n[[img:v160_sp_longpress]]",
                "開発者より",
                "このプロジェクトは完全に無料で、自分の空き時間に一人で開発・維持しています。修正や新しいアイデアの実装に少し時間がかかることもありますが、ご理解とご協力に感謝します。\n\nバグを見つけた場合や新機能の提案は、GitHub Issues にお願いします。SNSやチャットは通知が多く見落としやすいためです。SBrowserX をご利用いただきありがとうございます！😊",
                "了解しました",
                "↓ 最後までスクロールしてください",
                "完了した issues",
                "• #51：全画面動画プレーヤー上部グラデーションの隙間とスタートページの上部余白を修正。",
            };
            case "ko": return new String[] {
                "SBrowserX 새로운 기능",
                "★ Video Assistant Pro: One UI 글래스 패널 및 PiP",
                "One UI 8.5 스타일로 플로팅 비디오 제어 패널을 새로 디자인하고 유연한 PiP 설정을 추가했습니다:\n\n• 통합 글래스 패널: 벡터 아이콘과 표시 시간 설정 지원(1/3/5/8/10초 또는 동영상이 화면에 있는 동안).\n\n[[img:v160_pill_gray]]\n\n• 실험적 PiP 모드(기본 꺼짐): '유용한 기능 → 동영상'에 추가되었습니다. 끄면 순정 브라우저처럼 작동하며, 켜면 YouTube 등 미지원 사이트에서도 검은 여백 없이 PiP가 실행됩니다.\n\n[[img:v160_va_settings]]\n\n• PiP 버튼을 패널 오른쪽 끝으로 이동(실험 모드 활성 시 파란색, 일반 시 회색).\n\n[[img:v160_pill_blue]]\n\n• 전체 화면 플레이어 상단 그라데이션 위의 밝은 틈을 수정했습니다.",
                "새 기능",
                "• Bing 온라인 배경화면 갤러리: 시작 페이지와 설정에서 날짜, 제목, 현재 배경화면 배지, 바로 적용 및 갤러리 저장을 지원하는 부드러운 캐러셀.\n\n[[img:v160_bing_gallery]]\n\n• 디버그 및 로그: SBrowserX 설정에 상세 로그 기록, 저장, 공유 및 충돌 후 보고서 대화상자가 추가되었습니다.\n\n[[img:v160_debug_logs]]",
                "개선 및 최적화",
                "• 새 탭 최적화: 불필요한 중복 없이 더 빠르고 깔끔하게 열립니다.\n\n• 콜드 스타트에서도 더 빠른 브라우징과 반응성을 위해 Chromium 엔진을 한층 더 최적화했습니다.\n\n• 아이콘 로딩 개선: 사이트 및 북마크 아이콘(복원된 북마크 포함)이 빈 아이콘 없이 더 빠르고 안정적으로 로드됩니다.\n\n• 시작 페이지의 고해상도 배경화면이 더욱 선명하게 표시됩니다.\n\n• 확장된 시작 페이지 메뉴: 빈 공간을 길게 누르면 더 다양한 기능(사이트 추가, 폴더 만들기, 온라인 배경화면 갤러리, 시작 페이지 설정)을 바로 사용할 수 있습니다.\n\n[[img:v160_sp_longpress]]",
                "개발자 한마디",
                "이 프로젝트는 완전히 무료로, 제가 여가 시간에 혼자 개발하고 유지하고 있습니다. 오류 수정이나 새로운 아이디어 구현에 시간이 조금 더 걸릴 때 이해해 주시고 기다려 주셔서 감사합니다.\n\n오류를 발견하거나 새 기능을 제안하고 싶다면 GitHub Issues에 남겨 주세요. SNS나 채팅은 알림이 너무 많아 놓치기 쉽습니다. SBrowserX를 사용해 주셔서 감사합니다! 😊",
                "확인했습니다",
                "↓ 끝까지 스크롤하세요",
                "해결된 issues",
                "• #51: 전체 화면 동영상 플레이어 상단 그라데이션 위 밝은 틈새와 시작 페이지 상단 여백 수정.",
            };
            case "id": return new String[] {
                "Yang Baru di SBrowserX",
                "★ Video Assistant Pro: Panel Kaca One UI & PiP",
                "Panel kontrol video mengambang diperbarui dengan gaya One UI 8.5 dan pengaturan PiP yang fleksibel:\n\n• Panel kaca terpadu: ikon vektor dan durasi tampil yang dapat diatur (1/3/5/8/10 detik atau selama video di layar).\n\n[[img:v160_pill_gray]]\n\n• Mode PiP eksperimental (default NONAKTIF): di Fitur berguna → Video. Nonaktif menjaga PiP bawaan; aktif memungkinkan PiP tanpa bilah hitam termasuk di situs yang belum mendukung seperti YouTube.\n\n[[img:v160_va_settings]]\n\n• Tombol PiP dipindah ke sisi paling kanan panel (biru saat aktif, abu-abu saat normal).\n\n[[img:v160_pill_blue]]\n\n• Celah terang di atas gradien pemutar layar penuh diperbaiki.",
                "Fitur baru",
                "• Galeri wallpaper online Bing: karusel halus dari Halaman Awal dan pengaturannya dengan tanggal, judul, lencana saat ini, terapkan cepat, dan simpan ke Galeri.\n\n[[img:v160_bing_gallery]]\n\n• Debug & log: bagian baru di pengaturan SBrowserX untuk pencatatan detail, ekspor, berbagi, dan laporan otomatis setelah crash.\n\n[[img:v160_debug_logs]]",
                "Peningkatan & optimasi",
                "• Optimalisasi tab baru: pembukaan lebih cepat dan rapi tanpa duplikat yang tidak perlu.\n\n• Optimalisasi lanjutan pada mesin Chromium untuk penjelajahan lebih cepat dan respons lebih sigap bahkan saat mulai dingin.\n\n• Pemuatan ikon ditingkatkan: ikon situs dan bookmark (termasuk yang dipulihkan) kini dimuat lebih cepat dan lebih stabil tanpa placeholder kosong.\n\n• Tampilan wallpaper resolusi tinggi di Halaman Awal lebih tajam.\n\n• Menu Halaman Awal yang diperluas: menekan lama area kosong kini menyediakan lebih banyak opsi (tambah situs, buat folder, galeri wallpaper online, dan pintasan ke pengaturan Halaman Awal).\n\n[[img:v160_sp_longpress]]",
                "Dari saya",
                "Proyek ini dikembangkan dan dipelihara sepenuhnya gratis secara mandiri di waktu luang saya. Terima kasih banyak atas pengertian dan kesabaran jika perbaikan atau ide baru membutuhkan sedikit lebih banyak waktu.\n\nJika kamu menemukan bug atau ingin menyarankan fitur baru, tempat terbaik adalah GitHub Issues karena notifikasi di media sosial dan chat terlalu banyak sehingga mudah terlewat. Terima kasih sudah menggunakan SBrowserX! 😊",
                "Mengerti, terima kasih",
                "↓ Gulir sampai bawah",
                "Issues ditutup",
                "• #51: memperbaiki celah terang di atas gradien pemutar video layar penuh dan jarak atas Halaman Awal.",
            };
            case "vi": return new String[] {
                "Có gì mới trong SBrowserX",
                "★ Video Assistant Pro: Thanh kính One UI & PiP",
                "Làm mới thanh điều khiển video nổi theo phong cách One UI 8.5 và thêm tùy chỉnh PiP linh hoạt:\n\n• Thanh kính thống nhất: biểu tượng vector và thời gian hiển thị tùy chỉnh (1/3/5/8/10 giây hoặc khi video còn trên màn hình).\n\n[[img:v160_pill_gray]]\n\n• Chế độ PiP thử nghiệm (mặc định TẮT): trong Tính năng hữu ích → Video. Tắt để giữ PiP gốc; bật để dùng PiP không viền đen ngay cả trên trang chưa hỗ trợ như YouTube.\n\n[[img:v160_va_settings]]\n\n• Nút PiP được chuyển sang mép phải thanh điều khiển (xanh dương khi bật, xám ở chế độ thường).\n\n[[img:v160_pill_blue]]\n\n• Đã sửa khe sáng phía trên dải chuyển sắc ở chế độ toàn màn hình.",
                "Tính năng mới",
                "• Thư viện hình nền trực tuyến Bing: băng chuyền mượt mà từ Trang bắt đầu và cài đặt với ngày, tiêu đề, huy hiệu hiện tại, áp dụng nhanh và lưu vào Thư viện.\n\n[[img:v160_bing_gallery]]\n\n• Gỡ lỗi & nhật ký: mục mới trong cài đặt SBrowserX để ghi log chi tiết, lưu, chia sẻ và báo cáo sau sự cố.\n\n[[img:v160_debug_logs]]",
                "Cải thiện & tối ưu",
                "• Tối ưu hóa thẻ mới: mở thẻ nhanh và gọn hơn, tránh tạo thẻ trùng lặp không cần thiết.\n\n• Tiếp tục tối ưu hóa nhân Chromium giúp duyệt web nhanh hơn và phản hồi mượt hơn ngay cả khi khởi động nguội.\n\n• Cải thiện tải biểu tượng: biểu tượng trang web và dấu trang (bao gồm dấu trang đã khôi phục) nay tải nhanh và ổn định hơn, không còn biểu tượng trống.\n\n• Hình nền độ phân giải cao trên Trang bắt đầu hiển thị sắc nét hơn.\n\n• Menu Trang bắt đầu mở rộng: nhấn giữ vào vùng trống nay có nhiều tùy chọn hơn (thêm trang web, tạo thư mục, thư viện hình nền trực tuyến và mở nhanh cài đặt Trang bắt đầu).\n\n[[img:v160_sp_longpress]]",
                "Từ mình",
                "Dự án này được mình phát triển và duy trì hoàn toàn miễn phí trong thời gian rảnh. Rất cảm ơn sự thông cảm và kiên nhẫn của bạn nếu việc sửa lỗi hoặc thêm tính năng mới mất thêm chút thời gian.\n\nNếu bạn phát hiện lỗi hoặc muốn đề xuất tính năng, nơi tốt nhất là GitHub Issues vì mạng xã hội và nhóm chat có quá nhiều thông báo nên rất dễ bị sót. Cảm ơn bạn đã sử dụng SBrowserX! 😊",
                "Đã hiểu, cảm ơn",
                "↓ Cuộn xuống cuối",
                "Issues đã đóng",
                "• #51: sửa khe sáng phía trên dải chuyển sắc của trình phát toàn màn hình và khoảng đệm Trang bắt đầu.",
            };
            case "nl": return new String[] {
                "Nieuw in SBrowserX",
                "★ Video Assistant Pro: One UI Glaspaneel & PiP",
                "De zwevende videobalk is vernieuwd in One UI 8.5-stijl en voorzien van flexibele PiP-bediening:\n\n• Geïntegreerd glaspaneel: vectorpictogrammen en instelbare weergaveduur (1/3/5/8/10 sec of zolang de video zichtbaar is).\n\n[[img:v160_pill_gray]]\n\n• Experimentele PiP-modus (standaard UIT): onder Handige functies → Video. Uit behoudt standaard PiP; Aan maakt PiP zonder zwarte balken mogelijk, ook op niet-ondersteunde sites zoals YouTube.\n\n[[img:v160_va_settings]]\n\n• PiP-knop naar de rechterrand van het paneel verplaatst (blauw indien actief, grijs in standaardmodus).\n\n[[img:v160_pill_blue]]\n\n• Lichte kier boven de bovenste gradiënt op volledig scherm verholpen.",
                "Nieuwe functies",
                "• Bing online achtergronden-galerij: vloeiende carrousel via Startpagina en instellingen met datum, titel, huidige badge, direct toepassen en opslaan in Galerij.\n\n[[img:v160_bing_gallery]]\n\n• Foutopsporing & logboeken: nieuwe sectie in SBrowserX-instellingen voor uitgebreide logging, exporteren, delen en crashrapportage.\n\n[[img:v160_debug_logs]]",
                "Verbeteringen & optimalisatie",
                "• Optimalisatie van nieuw tabblad: sneller en netter openen zonder onnodige duplicaten.\n\n• Verdere optimalisatie van de Chromium-engine voor sneller browsen en vlottere reactietijd, zelfs bij een koude start.\n\n• Verbeterd laden van pictogrammen: website- en bladwijzerpictogrammen (ook herstelde bladwijzers) laden nu sneller en stabieler zonder lege tijdelijke aanduidingen.\n\n• Scherpere weergave van achtergronden met hoge resolutie op de Startpagina.\n\n• Uitgebreid Startpagina-menu: lang indrukken op een lege plek biedt nu veel meer opties (site toevoegen, map maken, online achtergronden-galerij en directe toegang tot Startpagina-instellingen).\n\n[[img:v160_sp_longpress]]",
                "Van mij",
                "Dit project wordt volledig gratis, zelfstandig en in mijn vrije tijd ontwikkeld en onderhouden. Heel erg bedankt voor je begrip en geduld wanneer oplossingen of nieuwe ideeën iets meer tijd kosten.\n\nAls je een fout vindt of een functie wilt voorstellen, kun je dat het beste melden via GitHub Issues: op sociale media en in chats komen te veel meldingen binnen waardoor iets makkelijk gemist wordt. Bedankt dat je SBrowserX gebruikt! 😊",
                "Begrepen, bedankt",
                "↓ Scroll helemaal naar beneden",
                "Gesloten issues",
                "• #51: lichte kier boven het bovenste verloop van de videospeler op volledig scherm en Startpagina-marge opgelost.",
            };
            case "sw": return new String[] {
                "Vipya katika SBrowserX",
                "★ Video Assistant Pro: Paneli ya Kioo ya One UI na PiP",
                "Upau wa kudhibiti video unaoelea umesasishwa kwa mtindo wa One UI 8.5 pamoja na mipangilio ya PiP:\n\n• Paneli ya kioo iliyounganishwa: aikoni za vekta na muda wa kuonekana unaoweza kubadilishwa (sekunde 1/3/5/8/10 au video inapoonekana).\n\n[[img:v160_pill_gray]]\n\n• Hali ya majaribio ya PiP (IMEZIMWA kwa chaguomsingi): katika Vipengele muhimu → Video. Ikizimwa hubaki kama kivinjari asili; ikiwashwa huwezesha PiP bila kingo nyeusi hata kwenye tovuti zisizosaidiwa kama YouTube.\n\n[[img:v160_va_settings]]\n\n• Kitufe cha PiP kimehamishiwa upande wa kulia wa paneli (bluu kikiwashwa, kijivu kikawaida).\n\n[[img:v160_pill_blue]]\n\n• Nafasi nyepesi juu ya skrini nzima imerekebishwa.",
                "Vipengele vipya",
                "• Matunzio ya mandhari ya mtandaoni ya Bing: mzunguko laini kutoka Ukurasa wa Mwanzo na mipangilio yenye tarehe, kichwa, beji ya sasa, kutumia haraka na kuhifadhi kwenye Matunzio.\n\n[[img:v160_bing_gallery]]\n\n• Utatuzi na kumbukumbu: sehemu mpya katika mipangilio ya SBrowserX kwa kurekodi kwa kina, kuhifadhi, kushiriki na ripoti za kuacha kufanya kazi.\n\n[[img:v160_debug_logs]]",
                "Maboresho na ufanisi",
                "• Uboreshaji wa kichupo kipya: kufungua kwa haraka na kwa mpangilio bila nakala zisizo za lazima.\n\n• Uboreshaji zaidi wa injini ya Chromium kwa kuvinjari kwa kasi zaidi na mwitikio wa haraka hata wakati wa kuanza upya.\n\n• Upakiaji bora wa aikoni: aikoni za tovuti na alamisho (pamoja na zilizorejeshwa) sasa hupakia haraka na kwa uthabiti zaidi bila alama tupu.\n\n• Mandhari za ubora wa juu kwenye Ukurasa wa Mwanzo zinaonekana kwa uwazi zaidi.\n\n• Menyu iliyopanuliwa ya Ukurasa wa Mwanzo: kubonyeza kwa muda mrefu eneo tupu sasa kunatoa chaguo zaidi (kuongeza tovuti, kuunda folda, matunzio ya mandhari ya mtandaoni na mipangilio ya Ukurasa wa Mwanzo).\n\n[[img:v160_sp_longpress]]",
                "Kutoka kwangu",
                "Mradi huu unatengenezwa na kudumishwa bure kabisa kwa juhudi zangu binafsi wakati wa mapumziko. Nashukuru sana kwa uelewa na uvumilivu wako ikiwa marekebisho au mawazo mapya yatachukua muda kidogo zaidi.\n\nUkipata hitilafu au unataka kupendekeza kipengele kipya, mahali bora zaidi ni GitHub Issues kwa sababu arifa za mitandao ya kijamii ni nyingi sana. Asante kwa kutumia SBrowserX! 😊",
                "Nimeelewa, asante",
                "↓ Sogeza hadi mwisho",
                "Issues zilizofungwa",
                "• #51: pengo la juu juu ya mteremko wa kicheza video cha skrini nzima na nafasi ya Ukurasa wa Mwanzo vimerekebishwa.",
            };
            default: return new String[] {
                "What's New in SBrowserX",
                "★ Video Assistant Pro: One UI Glass Panel & PiP",
                "Updated the floating video control panel in One UI 8.5 style and added flexible PiP settings:\n\n• Unified One UI glass panel: replaced separate circles with a single frosted panel featuring vector icons and configurable display duration (1/3/5/8/10s or \"While video is on screen\").\n\n[[img:v160_pill_gray]]\n\n• Experimental PiP mode (OFF by default): added a dedicated toggle under Useful features → Videos. When OFF, PiP works like the stock browser; when ON, videos enter PiP without black borders even on unsupported sites (including YouTube).\n\n[[img:v160_va_settings]]\n\n• Moved the PiP button to the far right edge of the panel: blue when experimental mode is active and gray in normal mode.\n\n[[img:v160_pill_blue]]\n\n• Removed the bright gap above the top gradient in the fullscreen player.",
                "New features",
                "• Bing Online Wallpaper Gallery: added a smooth snapping wallpaper carousel accessible from both the Start Page and Start Page settings, with date, title, current-wallpaper badge, instant apply, and Save to Gallery.\n\n[[img:v160_bing_gallery]]\n\n• Debug & Logs: added a dedicated section in SBrowserX Settings for detailed logging, saving logs to Downloads, sharing, and an automatic report dialog after crashes.\n\n[[img:v160_debug_logs]]",
                "Improvements & optimization",
                "• New tab optimization: faster, cleaner tab opening without unnecessary duplicates.\n\n• Further Chromium engine optimization for faster browsing and snappier responsiveness, even on cold startup.\n\n• Improved icon loading: website and bookmark icons (including restored bookmarks) now load faster and more reliably without missing placeholders.\n\n• Sharper rendering for high-resolution wallpapers on the Start Page.\n\n• Expanded Start Page menu: long-pressing an empty area on the Start Page now offers much more (add a site, create a folder, open the online wallpaper gallery, or jump straight to Start Page settings).\n\n[[img:v160_sp_longpress]]",
                "From me",
                "This project is developed and maintained completely free of charge, on my own and in my spare time. I truly appreciate your understanding and patience when fixes or new ideas take a little longer.\n\nIf you find a bug or want to suggest a feature, the best place to reach me is GitHub Issues: social media and chat groups generate too many notifications, making it easy to miss messages. Thank you for using SBrowserX and helping make it better! 😊",
                "Got it, thanks",
                "↓ Scroll to the bottom",
                "Closed issues",
                "• #51: fixed the light gap above the fullscreen video player top gradient and Start Page top spacing.",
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
