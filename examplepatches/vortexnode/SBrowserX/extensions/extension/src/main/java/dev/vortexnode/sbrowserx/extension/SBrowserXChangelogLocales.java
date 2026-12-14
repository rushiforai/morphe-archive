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
                    "v1.6.0",
                    "Video Assistant Pro (One UI 8.5), галерея Bing и раздел отладки",
                    "• Цельная стеклянная панель Video Assistant в стиле One UI 8.5, экспериментальный режим PiP без чёрных полей и перенос кнопки PiP.\n\n• Галерея онлайн-обоев Bing на стартовой странице, раздел «Отладка и логи» и расширенное меню долгого нажатия на стартовой."
                },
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
                "v1.6.0",
                "Video Assistant Pro (One UI 8.5), Bing Gallery & Debug Logs",
                "• Unified One UI 8.5 frosted glass Video Assistant bar, experimental borderless PiP toggle, and repositioned PiP button.\n\n• Bing online wallpaper gallery on the Start Page, Debug & Logs section in Settings, and expanded Start Page long-press menu."
            },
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
                "❤️ Спасибо за вашу поддержку!",
                "Хочу от всего сердца поблагодарить каждого, кто поддерживает развитие SBrowserX — пожертвованиями на Boosty, звёздами Telegram и криптовалютой.\n\nЯ вижу вашу поддержку и искренне ценю каждый вклад. Для меня это гораздо больше, чем просто помощь проекту.\n\nСпасибо за ваше доверие, добрые слова и желание помочь SBrowserX развиваться. Это действительно вдохновляет и даёт силы двигаться дальше!\n\nОгромное вам спасибо! ❤️\n\nVortex Node",
                "Новые функции",
                "• Перетаскиваемая панель Video Assistant и кнопка Mute: плавающую панель управления видео теперь можно свободно перемещать по экрану, а кнопка отключения звука (Mute) позволяет мгновенно убрать звук без изменения громкости системы.\n\n[[img:v161_va_mute]]\n\n• Не ставить PiP на паузу при звуке из других приложений: новый переключатель в «Полезные функции → Видео» позволяет видео в мини-окне продолжать воспроизведение, даже если другое приложение запускает аудио или видео.\n\n[[img:v161_pip_audio]]\n\n• Долгое нажатие «Вкладки» закрывает фоновые вкладки: удерживайте кнопку «Вкладки» (~500 мс), чтобы мгновенно закрыть все фоновые вкладки и открыть чистую стартовую страницу. Долгое удержание «Домой» и «Вкладки» может работать как по отдельности, так и вместе без конфликтов.\n\n[[img:v161_tabs_longpress]]",
                "Улучшения и оптимизация",
                "• Исправлены ярлыки на рабочем столе и в меню иконки: полностью переработана поддержка статических и закрепляемых ярлыков (новая вкладка, секретная вкладка, поиск, закладки), теперь они запускаются напрямую в SBrowserX без ошибок доступа.\n\n[[img:v161_shortcuts_anim]]\n\n• Video Assistant в режиме разделённого экрана: панель управления видео теперь корректно отображается и работает, когда браузер открыт в split-screen.\n\n• Чистый AMOLED-чёрный режим чтения: тёмная тема режима чтения теперь использует истинный чёрный фон (#000000) для OLED-экранов.\n\n• Стабильность запуска и скорость интерфейса: устранено падение браузера при открытии (#56), убрана лишняя задержка появления клавиатуры и оптимизирована проверка автозаполнения в окне поиска.\n\n• Ярлыки оригинальной стартовой страницы Samsung в бэкапе: добавлено сохранение и восстановление плиток быстрого доступа оригинальной стартовой страницы в общий JSON-бэкап.",
                "От меня",
                "Проект разрабатывается и поддерживается полностью бесплатно, своими силами и в свободное время. Буду очень благодарен за понимание и терпение, если на исправления или новые идеи уходит чуть больше времени.\n\nЕсли вы нашли ошибку или хотите предложить новую функцию, лучше всего писать в Issues на GitHub: в соцсетях и чатах приходит слишком много уведомлений, поэтому там легко что-то упустить. Спасибо, что пользуетесь SBrowserX и помогаете делать его лучше! 😊",
                "Спасибо, всё понятно",
                "↓ Пролистайте список до конца",
                "Закрытые issues",
                "• #56: устранено падение браузера при открытии.\n\n• #57: исправлен запуск ярлыков на рабочем столе и при долгом нажатии на иконку браузера.\n\n• #58: добавлена опция продолжения воспроизведения PiP при звуке из других приложений.\n\n• #59: плавающая панель Video Assistant сделана перетаскиваемой.\n\n• #60: добавлено сохранение и восстановление плиток быстрого доступа Samsung в JSON-бекапе.\n\n• #63: исправлена работа Video Assistant в режиме разделённого экрана.\n\n• #64: добавлен чистый AMOLED-чёрный фон (#000000) для режима чтения.",
            };
            case "uk": return new String[] {
                "Що нового в SBrowserX",
                "❤️ Дякуємо за вашу підтримку!",
                "Хочу від усього серця подякувати кожному, хто підтримує розвиток SBrowserX пожертвами на Boosty, зірками Telegram та криптовалютою.\n\nЯ бачу вашу підтримку і щиро ціную кожен внесок. Для мене це набагато більше, ніж просто допомога проєкту.\n\nДякую за вашу довіру, теплі слова та бажання допомогти SBrowserX розвиватися. Це справді надихає і дає сили рухатися далі!\n\nЩиро вам дякую! ❤️\n\nVortex Node",
                "Нові функції",
                "• Перетягувана панель Video Assistant і кнопка Mute: плаваючу панель керування відео тепер можна вільно переміщати по екрану, а кнопка вимкнення звуку дозволяє миттєво прибрати звук.\n\n[[img:v161_va_mute]]\n\n• Не ставити PiP на паузу при звуці з інших додатків: новий перемикач у «Корисні функції → Відео» дає змогу відео у міні-вікні грати далі, навіть якщо інший додаток запускає аудіо чи відео.\n\n[[img:v161_pip_audio]]\n\n• Довге натискання «Вкладки» закриває фонові вкладки: утримуйте кнопку «Вкладки» (~500 мс), щоб закрити всі фонові вкладки та відкрити чисту стартову сторінку. Утримання «Додому» та «Вкладки» може працювати як окремо, так і разом без конфліктів.\n\n[[img:v161_tabs_longpress]]",
                "Покращення та оптимізація",
                "• Виправлено ярлики на робочому столі та в меню іконки: повністю перероблено статичні та закріплені ярлики (нова вкладка, секретна вкладка, пошук, закладки) для прямого запуску в SBrowserX.\n\n[[img:v161_shortcuts_anim]]\n\n• Video Assistant у розділеному екрані: панель керування відео тепер коректно працює в режимі split-screen.\n\n• Чистий AMOLED-чорний режим читання: темна тема режиму читання тепер використовує справжній чорний фон (#000000).\n\n• Стабільність запуску та швидкість інтерфейсу: усунуто виліт під час відкриття браузера (#56), прибрано зайву затримку клавіатури та оптимізовано перевірку автозаповнення у вікні пошуку.\n\n• Ярлики оригінальної стартової сторінки Samsung у бекапі: додано збереження і відновлення плиток швидкого доступу оригінальної стартової сторінки у загальний JSON-бекап.",
                "Від мене",
                "Проєкт розробляється та підтримується повністю безкоштовно, власними силами й у вільний час. Буду дуже вдячний за розуміння і терпіння, якщо на виправлення чи нові ідеї йде трохи більше часу.\n\nЯкщо ви знайшли помилку або хочете запропонувати нову функцію, найкраще писати в Issues на GitHub: у соцмережах і чатах занадто багато сповіщень, тому там легко щось пропустити. Дякую, що користуєтеся SBrowserX і допомагаєте робити його кращим! 😊",
                "Дякую, все зрозуміло",
                "↓ Прогорніть список до кінця",
                "Закриті issues",
                "• #56: усунуто виліт браузера під час відкриття.\n\n• #57: виправлено запуск ярликів на робочому столі та при утриманні іконки браузера.\n\n• #58: додано опцію продовження відтворення PiP при звуці з інших додатків.\n\n• #59: плаваючу панель Video Assistant зроблено перетягуваною.\n\n• #60: додано збереження і відновлення плиток швидкого доступу Samsung у JSON-бекапі.\n\n• #63: виправлено роботу Video Assistant у режимі розділеного екрана.\n\n• #64: додано чистий AMOLED-чорний фон (#000000) для режиму читання.",
            };
            case "es": return new String[] {
                "Novedades en SBrowserX",
                "❤️ ¡Gracias por tu apoyo!",
                "Quiero agradecer de corazón a todos los que apoyan el desarrollo de SBrowserX mediante donaciones en Boosty, estrellas de Telegram y criptomonedas.\n\nVeo vuestro apoyo y valoro sinceramente cada aportación. Para mí significa mucho más que una simple ayuda al proyecto.\n\nGracias por vuestra confianza, vuestras amables palabras y las ganas de ayudar a que SBrowserX siga creciendo. ¡De verdad inspira y da fuerzas para seguir adelante!\n\n¡Muchas gracias! ❤️\n\nVortex Node",
                "Nuevas funciones",
                "• Barra de Video Assistant arrastrable y botón Silenciar: ahora puedes mover la barra flotante libremente por la pantalla y silenciar el vídeo al instante.\n\n[[img:v161_va_mute]]\n\n• Seguir reproduciendo PiP con otras apps: un nuevo ajuste en Funciones útiles → Vídeo mantiene el vídeo PiP activo aunque otra app use el audio.\n\n[[img:v161_pip_audio]]\n\n• Mantener Pestañas cierra pestañas en segundo plano: mantén pulsado Pestañas (~500 ms) para cerrar las pestañas en segundo plano y abrir una página de inicio limpia. Mantener Inicio y Pestañas puede funcionar por separado o a la vez sin conflictos.\n\n[[img:v161_tabs_longpress]]",
                "Mejoras y optimización",
                "• Accesos directos corregidos: se ha reescrito el soporte de accesos directos del escritorio y del icono de la app para abrir SBrowserX directamente sin errores.\n\n[[img:v161_shortcuts_anim]]\n\n• Video Assistant en pantalla dividida: la barra flotante funciona correctamente en modo de pantalla dividida.\n\n• Modo Lectura AMOLED negro puro: el tema oscuro del modo lectura ahora usa negro puro (#000000).\n\n• Estabilidad de inicio y fluidez: corregido el cierre inesperado al abrir (#56), reducida la latencia del teclado y optimizada la comprobación de autocompletado en la búsqueda.\n\n• Accesos directos de la página de inicio original de Samsung en la copia de seguridad: añadido el guardado y restauración de los mosaicos de Acceso rápido en el archivo JSON general.",
                "De mi parte",
                "Este proyecto se desarrolla y mantiene totalmente gratis, por mi cuenta y en mi tiempo libre. Agradezco mucho tu comprensión y paciencia cuando las correcciones o nuevas ideas toman un poco más de tiempo.\n\nSi encuentras un error o quieres sugerir una función, el mejor lugar es GitHub Issues: en redes sociales y chats llegan demasiadas notificaciones y es fácil perder algo. ¡Gracias por usar SBrowserX y ayudar a mejorarlo! 😊",
                "Entendido, gracias",
                "↓ Desplázate hasta el final",
                "Issues cerrados",
                "• #56: corregido el cierre inesperado al abrir el navegador.\n\n• #57: corregidos los accesos directos en el escritorio y en el menú del icono.\n\n• #58: añadida opción para seguir reproduciendo PiP con otras apps.\n\n• #59: barra flotante de Video Assistant ahora arrastrable.\n\n• #60: incluidos los mosaicos de Acceso rápido en la copia y restauración JSON.\n\n• #63: corregido Video Assistant en modo de pantalla dividida.\n\n• #64: añadido fondo negro AMOLED puro (#000000) para el modo lectura.",
            };
            case "pt": return new String[] {
                "Novidades no SBrowserX",
                "❤️ Obrigado pelo seu apoio!",
                "Quero agradecer de coração a todos que apoiam o desenvolvimento do SBrowserX com doações no Boosty, estrelas do Telegram e criptomoedas.\n\nEu vejo o apoio de vocês e valorizo sinceramente cada contribuição. Para mim, isso significa muito mais do que apenas ajudar o projeto.\n\nObrigado pela confiança, pelas palavras gentis e pela vontade de ajudar o SBrowserX a crescer. Isso realmente inspira e dá forças para continuar!\n\nMuito obrigado! ❤️\n\nVortex Node",
                "Novos recursos",
                "• Barra do Video Assistant arrastável e botão Silenciar: agora você pode mover a barra flutuante pela tela e silenciar o vídeo instantaneamente.\n\n[[img:v161_va_mute]]\n\n• Manter vídeo PiP reproduzindo com outros apps: nova opção em Recursos úteis → Vídeo mantém o PiP ativo mesmo quando outro app usa o áudio.\n\n[[img:v161_pip_audio]]\n\n• Segurar Abas fecha abas em segundo plano: segure Abas (~500 ms) para fechar todas as abas em segundo plano e abrir uma página inicial limpa. Segurar Início e Abas funciona separadamente ou em conjunto sem conflitos.\n\n[[img:v161_tabs_longpress]]",
                "Melhorias e otimizações",
                "• Atalhos corrigidos: suporte completo aos atalhos na tela inicial e no ícone do app para abrir o SBrowserX diretamente sem erros.\n\n[[img:v161_shortcuts_anim]]\n\n• Video Assistant em tela dividida: o painel flutuante funciona normalmente no modo tela dividida.\n\n• Modo Leitura AMOLED preto puro: o tema escuro do modo leitura agora usa fundo preto puro (#000000).\n\n• Estabilidade ao abrir e fluidez: corrigido o fechamento ao iniciar (#56), reduzido o atraso do teclado e otimizada a verificação de preenchimento automático na busca.\n\n• Atalhos da página inicial original da Samsung no backup: adicionado o salvamento e restauração dos blocos de Acesso rápido no backup JSON geral.",
                "De mim",
                "Este projeto é desenvolvido e mantido totalmente de graça, por conta própria e no meu tempo livre. Agradeço muito pela compreensão e paciência quando correções ou novas ideias levam um pouco mais de tempo.\n\nSe encontrar um erro ou quiser sugerir um recurso, o melhor lugar é o GitHub Issues: em redes sociais e chats há notificações demais e algo pode passar despercebido. Obrigado por usar o SBrowserX e ajudar a torná-lo melhor! 😊",
                "Entendi, obrigado",
                "↓ Role até o final",
                "Issues fechados",
                "• #56: corrigido o travamento ao abrir o navegador.\n\n• #57: corrigidos os atalhos na tela inicial e no toque longo do ícone.\n\n• #58: adicionada opção para manter o PiP reproduzindo com outros apps.\n\n• #59: barra flutuante do Video Assistant agora arrastável.\n\n• #60: incluídos os blocos do Acesso rápido no backup e restauração JSON.\n\n• #63: corrigido o Video Assistant no modo tela dividida.\n\n• #64: adicionado fundo preto AMOLED puro (#000000) ao modo leitura.",
            };
            case "de": return new String[] {
                "Neu in SBrowserX",
                "❤️ Danke für eure Unterstützung!",
                "Ich möchte mich von Herzen bei allen bedanken, die die Entwicklung von SBrowserX durch Spenden auf Boosty, Telegram-Sterne und Kryptowährungen unterstützen.\n\nIch sehe eure Unterstützung und schätze jeden einzelnen Beitrag aufrichtig. Für mich bedeutet das viel mehr als nur Hilfe für das Projekt.\n\nVielen Dank für euer Vertrauen, eure freundlichen Worte und euren Wunsch, SBrowserX voranzubringen. Das inspiriert mich wirklich und gibt Kraft zum Weitermachen!\n\nHerzlichen Dank! ❤️\n\nVortex Node",
                "Neue Funktionen",
                "• Verschiebbare Video-Assistant-Leiste und Stumm-Taste: Die schwebende Videoleiste lässt sich jetzt frei verschieben und bietet eine direkte Stummschaltung.\n\n[[img:v161_va_mute]]\n\n• PiP bei Ton aus anderen Apps weiter abspielen: Neuer Schalter unter Nützliche Funktionen → Video hält PiP aktiv, auch wenn eine andere App Audio startet.\n\n[[img:v161_pip_audio]]\n\n• Tabs gedrückt halten schließt Hintergrund-Tabs: Tabs (~500 ms) gedrückt halten schließt alle Hintergrund-Tabs und öffnet eine saubere Startseite. Gedrückthalten von Start und Tabs funktioniert sowohl einzeln als auch zusammen ohne Konflikte.\n\n[[img:v161_tabs_longpress]]",
                "Verbesserungen & Optimierung",
                "• Verknüpfungen korrigiert: Desktop- und App-Symbol-Verknüpfungen öffnen jetzt direkt SBrowserX ohne Berechtigungsfehler.\n\n[[img:v161_shortcuts_anim]]\n\n• Video Assistant im geteilten Bildschirm: Die Videoleiste funktioniert nun zuverlässig im Split-Screen-Modus.\n\n• Reines AMOLED-Schwarz im Lesemodus: Der dunkle Lesemodus nutzt jetzt echtes Schwarz (#000000).\n\n• Startstabilität und Tempo: Startabsturz behoben (#56), Tastatur-Verzögerung minimiert und Autofill-Prüfung im Suchfenster optimiert.\n\n• Verknüpfungen der originalen Samsung-Startseite im Backup: Speichern und Wiederherstellen der Schnellzugriffskacheln im allgemeinen JSON-Backup hinzugefügt.",
                "Von mir",
                "Dieses Projekt wird komplett kostenlos, eigenständig und in meiner Freizeit entwickelt und gepflegt. Vielen Dank für dein Verständnis und deine Geduld, wenn Fehlerbehebungen oder neue Ideen etwas mehr Zeit brauchen.\n\nWenn du einen Fehler findest oder eine Funktion vorschlagen möchtest, melde dich am besten über GitHub Issues: in sozialen Netzwerken und Chats gehen Nachrichten leicht unter. Danke, dass du SBrowserX nutzt und hilfst, es besser zu machen! 😊",
                "Verstanden, danke",
                "↓ Bis zum Ende scrollen",
                "Geschlossene issues",
                "• #56: Absturz beim Öffnen behoben.\n\n• #57: Desktop- und App-Symbol-Verknüpfungen behoben.\n\n• #58: PiP-Wiedergabe bei Ton aus anderen Apps hinzugefügt.\n\n• #59: schwebende Video-Assistant-Leiste verschiebbar gemacht.\n\n• #60: Samsung-Schnellzugriffskacheln in JSON-Backup und Wiederherstellung aufgenommen.\n\n• #63: Video Assistant im geteilten Bildschirm behoben.\n\n• #64: Reines AMOLED-Schwarz (#000000) für den Lesemodus hinzugefügt.",
            };
            case "fr": return new String[] {
                "Nouveautés dans SBrowserX",
                "❤️ Merci pour votre soutien !",
                "Je tiens à remercier du fond du cœur tous ceux qui soutiennent le développement de SBrowserX par des dons sur Boosty, des étoiles Telegram et des cryptomonnaies.\n\nJe vois votre soutien et j'apprécie sincèrement chaque contribution. Pour moi, c'est bien plus qu'une simple aide au projet.\n\nMerci pour votre confiance, vos mots chaleureux et votre envie d'aider SBrowserX à grandir. Cela m'inspire vraiment et me donne la force de continuer !\n\nUn immense merci à vous ! ❤️\n\nVortex Node",
                "Nouvelles fonctionnalités",
                "• Barre Video Assistant déplaçable et bouton Muet : la barre flottante peut désormais être déplacée librement à l'écran avec un bouton pour couper le son instantanément.\n\n[[img:v161_va_mute]]\n\n• Continuer la lecture PiP avec d'autres applis : nouvelle option dans Fonctions utiles → Vidéo pour garder la fenêtre PiP active même si une autre appli joue du son.\n\n[[img:v161_pip_audio]]\n\n• Appui long sur Onglets : maintenez Onglets (~500 ms) pour fermer tous les onglets en arrière-plan et ouvrir une page d'accueil vierge. L'appui long sur Accueil et Onglets fonctionne séparément ou ensemble sans conflit.\n\n[[img:v161_tabs_longpress]]",
                "Améliorations et optimisation",
                "• Raccourcis corrigés : les raccourcis sur l'écran d'accueil et le menu de l'icône ouvrent désormais SBrowserX directement sans erreur.\n\n[[img:v161_shortcuts_anim]]\n\n• Video Assistant en écran partagé : la barre flottante fonctionne correctement en mode écran scindé.\n\n• Mode Lecture noir pur AMOLED : le thème sombre du mode lecture utilise désormais un noir pur (#000000).\n\n• Stabilité au démarrage et réactivité : plantage à l'ouverture corrigé (#56), délai du clavier réduit et vérification du remplissage automatique optimisée dans la recherche.\n\n• Raccourcis de la page d'accueil Samsung d'origine dans la sauvegarde : ajout de l'enregistrement et de la restauration des tuiles d'Accès rapide dans la sauvegarde JSON globale.",
                "De ma part",
                "Ce projet est développé et maintenu entièrement gratuitement, par mes propres moyens et sur mon temps libre. Je vous remercie vivement pour votre compréhension et votre patience lorsque les corrections ou nouvelles idées demandent un peu plus de temps.\n\nSi vous trouvez un bug ou souhaitez proposer une fonctionnalité, le mieux est d'écrire dans GitHub Issues : sur les réseaux sociaux et chats, les notifications sont trop nombreuses et on peut facilement rater un message. Merci d'utiliser SBrowserX et d'aider à l'améliorer ! 😊",
                "Compris, merci",
                "↓ Faites défiler jusqu'en bas",
                "Issues fermées",
                "• #56 : correction du plantage au lancement du navigateur.\n\n• #57 : correction des raccourcis sur l'écran d'accueil et l'icône de l'application.\n\n• #58 : option ajoutée pour continuer la lecture PiP avec d'autres applis.\n\n• #59 : barre flottante Video Assistant désormais déplaçable.\n\n• #60 : ajout des tuiles d'Accès rapide Samsung dans la sauvegarde/restauration JSON.\n\n• #63 : correction de Video Assistant en mode écran partagé.\n\n• #64 : ajout du noir pur AMOLED (#000000) pour le mode lecture.",
            };
            case "it": return new String[] {
                "Novità in SBrowserX",
                "❤️ Grazie per il vostro supporto!",
                "Desidero ringraziare di cuore tutti coloro che sostengono lo sviluppo di SBrowserX con donazioni su Boosty, stelle Telegram e criptovalute.\n\nVedo il vostro supporto e apprezzo sinceramente ogni contributo. Per me significa molto più di un semplice aiuto al progetto.\n\nGrazie per la vostra fiducia, le belle parole e la voglia di far crescere SBrowserX. Tutto questo mi ispira davvero e mi dà la forza di andare avanti!\n\nGrazie infinite! ❤️\n\nVortex Node",
                "Nuove funzionalità",
                "• Barra Video Assistant trascinabile e tasto Muto: la barra video mobile ora può essere spostata liberamente sullo schermo con il tasto rapido per disattivare l'audio.\n\n[[img:v161_va_mute]]\n\n• Continua riproduzione PiP con altre app: nuova opzione in Funzioni utili → Video per non mettere in pausa il PiP quando un'altra app usa l'audio.\n\n[[img:v161_pip_audio]]\n\n• Pressione lunga su Schede: tieni premuto Schede (~500 ms) per chiudere le schede in background e aprire una pagina iniziale pulita. La pressione lunga su Home e Schede funziona sia singolarmente che insieme senza conflitti.\n\n[[img:v161_tabs_longpress]]",
                "Miglioramenti e ottimizzazione",
                "• Scorciatoie corrette: le scorciatoie su schermata Home e sull'icona dell'app ora avviano SBrowserX direttamente senza errori.\n\n[[img:v161_shortcuts_anim]]\n\n• Video Assistant in schermo diviso: la barra funziona correttamente anche in modalità split-screen.\n\n• Modalità Lettura AMOLED nero puro: il tema scuro della modalità lettura ora usa il nero puro (#000000).\n\n• Stabilità all'avvio e reattività: risolto il crash all'apertura (#56), ridotto il ritardo della tastiera e ottimizzato il controllo dell'autocompilazione nella ricerca.\n\n• Collegamenti della pagina iniziale originale Samsung nel backup: aggiunti salvataggio e ripristino dei riquadri di Accesso rapido nel backup JSON generale.",
                "Da parte mia",
                "Questo progetto è sviluppato e mantenuto completamente gratis, da solo e nel mio tempo libero. Ti ringrazio molto per la comprensione e la pazienza se le correzioni o le nuove idee richiedono un po' più di tempo.\n\nSe trovi un errore o vuoi suggerire una funzione, il posto migliore è GitHub Issues: su social e chat arrivano troppe notifiche ed è facile perdere qualcosa. Grazie per usare SBrowserX e aiutare a migliorarlo! 😊",
                "Capito, grazie",
                "↓ Scorri fino in fondo",
                "Issues chiuse",
                "• #56: risolto il crash all'apertura del browser.\n\n• #57: risolti i collegamenti su schermata Home e menu dell'icona.\n\n• #58: aggiunta opzione per continuare la riproduzione PiP con altre app.\n\n• #59: barra mobile Video Assistant resa trascinabile.\n\n• #60: inclusi i riquadri di Accesso rapido Samsung nel backup/ripristino JSON.\n\n• #63: risolto Video Assistant in modalità schermo diviso.\n\n• #64: aggiunto nero puro AMOLED (#000000) in modalità lettura.",
            };
            case "pl": return new String[] {
                "Nowości w SBrowserX",
                "❤️ Dziękujemy za wsparcie!",
                "Chcę z całego serca podziękować każdemu, kto wspiera rozwój SBrowserX poprzez darowizny na Boosty, gwiazdki Telegram i kryptowaluty.\n\nWidzę Wasze wsparcie i szczerze doceniam każdy wkład. Dla mnie to znacznie więcej niż zwykła pomoc dla projektu.\n\nDziękuję za zaufanie, miłe słowa i chęć wspierania rozwoju SBrowserX. To naprawdę inspiruje i daje siłę do dalszej pracy!\n\nOgromne dzięki! ❤️\n\nVortex Node",
                "Nowe funkcje",
                "• Przesuwany pasek Video Assistant i przycisk Wycisz: pływający pasek wideo można teraz swobodnie przesuwać po ekranie i natychmiast wyciszać dźwięk.\n\n[[img:v161_va_mute]]\n\n• Odtwarzaj PiP mimo dźwięku z innych aplikacji: nowy przełącznik w Przydatne funkcje → Wideo utrzymuje odtwarzanie PiP, gdy inna aplikacja uruchomi dźwięk.\n\n[[img:v161_pip_audio]]\n\n• Przytrzymanie Karty zamyka karty w tle: przytrzymaj Karty (~500 ms), aby zamknąć karty w tle i otworzyć czystą stronę startową. Przytrzymanie Start i Karty działa zarówno osobno, jak i razem bez konfliktów.\n\n[[img:v161_tabs_longpress]]",
                "Ulepszenia i optymalizacja",
                "• Naprawione skróty na pulpicie i ikonie: skróty (nowa karta, karta prywatna, wyszukiwanie, zakładki) uruchamiają SBrowserX bezpośrednio bez błędów.\n\n[[img:v161_shortcuts_anim]]\n\n• Video Assistant na podzielonym ekranie: pasek wideo działa poprawnie w trybie split-screen.\n\n• Czysta czerń AMOLED w trybie czytania: ciemny motyw trybu czytania używa teraz prawdziwej czerni (#000000).\n\n• Stabilność uruchamiania i szybkość: usunięto błąd zamykania przy starcie (#56), skrócono opóźnienie klawiatury i zoptymalizowano sprawdzanie autouzupełniania w oknie wyszukiwania.\n\n• Skróty oryginalnej strony startowej Samsung w kopii zapasowej: dodano zapisywanie i przywracanie kafelków Szybkiego dostępu w ogólnej kopii JSON.",
                "Ode mnie",
                "Projekt jest rozwijany i utrzymywany całkowicie za darmo, samodzielnie i w moim wolnym czasie. Będę bardzo wdzięczny za wyrozumiałość i cierpliwość, gdy poprawki lub nowe pomysły zajmują trochę więcej czasu.\n\nJeśli znajdziesz błąd lub chcesz zaproponować nową funkcję, najlepiej napisać w GitHub Issues: w mediach społecznościowych i na czatach przychodzi zbyt wiele powiadomień i łatwo coś przeoczyć. Dziękuję, że korzystasz z SBrowserX i pomagasz go ulepszać! 😊",
                "Rozumiem, dzięki",
                "↓ Przewiń do końca",
                "Zamknięte issues",
                "• #56: usunięto zamykanie się przeglądarki przy uruchomieniu.\n\n• #57: naprawiono skróty na pulpicie oraz w menu ikony aplikacji.\n\n• #58: dodano opcję dalszego odtwarzania PiP przy dźwięku z innych aplikacji.\n\n• #59: pływający pasek Video Assistant jest teraz przesuwalny.\n\n• #60: dodano kafelki Szybkiego dostępu Samsung do kopii i przywracania JSON.\n\n• #63: naprawiono działanie Video Assistant na podzielonym ekranie.\n\n• #64: dodano czystą czerń AMOLED (#000000) dla trybu czytania.",
            };
            case "tr": return new String[] {
                "SBrowserX Yenilikleri",
                "❤️ Desteğiniz için teşekkürler!",
                "SBrowserX'in gelişimini Boosty bağışları, Telegram yıldızları ve kripto para ile destekleyen herkese yürekten teşekkür etmek istiyorum.\n\nDesteğinizi görüyorum ve her katkıyı içtenlikle takdir ediyorum. Benim için bu, projeye yapılan bir yardımdan çok daha fazlası.\n\nGüveniniz, güzel sözleriniz ve SBrowserX'in gelişmesine katkı sağlama isteğiniz için teşekkür ederim. Bu gerçekten ilham veriyor ve devam etme gücü veriyor!\n\nÇok teşekkürler! ❤️\n\nVortex Node",
                "Yeni özellikler",
                "• Sürüklenebilir Video Assistant çubuğu ve Sessiz düğmesi: yüzen video çubuğu artık ekranda serbestçe taşınabiliyor ve sesi anında kapatabiliyor.\n\n[[img:v161_va_mute]]\n\n• Diğer uygulamalarda PiP oynatmayı sürdür: Yararlı özellikler → Video altındaki yeni seçenek, başka bir uygulama ses çalsa bile PiP videosunun devam etmesini sağlar.\n\n[[img:v161_pip_audio]]\n\n• Sekmelere uzun basma arka plan sekmelerini kapatır: Sekmeler düğmesini basılı tutarak (~500 ms) arka plan sekmelerini kapatıp temiz başlangıç sayfasını açabilirsiniz. Ana Sayfa ve Sekmeler uzun basma özellikleri ayrı ayrı veya birlikte sorunsuz çalışır.\n\n[[img:v161_tabs_longpress]]",
                "İyileştirmeler ve optimizasyon",
                "• Masaüstü ve simge kısayolları düzeltildi: yeni sekme, gizli sekme, arama ve yer imleri kısayolları artık doğrudan SBrowserX'te hatasız açılıyor.\n\n[[img:v161_shortcuts_anim]]\n\n• Bölünmüş ekranda Video Assistant: video çubuğu artık split-screen modunda sorunsuz çalışıyor.\n\n• Saf AMOLED siyah Okuma Modu: karanlık okuma modu artık gerçek siyah (#000000) arka plan kullanıyor.\n\n• Açılış kararlılığı ve hız: başlangıç çökmesi giderildi (#56), klavye gecikmesi azaltıldı ve arama penceresindeki otomatik doldurma kontrolü optimize edildi.\n\n• Yedeklemede orijinal Samsung başlangıç sayfası kısayolları: Hızlı Erişim kutucuklarının genel JSON yedeğine kaydedilmesi ve geri yüklenmesi eklendi.",
                "Benden",
                "Bu proje tamamen ücretsiz olarak, kendi imkanlarımla ve boş zamanlarımda geliştirilip sürdürülüyor. Düzeltmeler veya yeni fikirler biraz daha fazla zaman aldığında göstereceğiniz anlayış ve sabır için çok teşekkür ederim.\n\nBir hata bulursanız veya yeni bir özellik önermek isterseniz en iyi yer GitHub Issues: sosyal medya ve sohbetlerde çok fazla bildirim geldiği için gözden kaçabiliyor. SBrowserX kullandığınız ve gelişmesine yardımcı olduğunuz için teşekkürler! 😊",
                "Anladım, teşekkürler",
                "↓ Sona kadar kaydırın",
                "Kapatılan issues",
                "• #56: açılışta çökme sorunu giderildi.\n\n• #57: ana ekran ve uygulama simgesi kısayolları düzeltildi.\n\n• #58: diğer uygulamalarda PiP oynatmayı sürdürme seçeneği eklendi.\n\n• #59: yüzen Video Assistant çubuğu sürüklenebilir yapıldı.\n\n• #60: Samsung Hızlı Erişim kutucukları JSON yedekleme ve geri yüklemeye eklendi.\n\n• #63: bölünmüş ekran modunda Video Assistant düzeltildi.\n\n• #64: okuma modu için saf AMOLED siyah (#000000) eklendi.",
            };
            case "ar": return new String[] {
                "الجديد في SBrowserX",
                "❤️ شكرًا لدعمكم!",
                "أود أن أتقدم بخالص الشكر من القلب لكل من يدعم تطوير SBrowserX عبر التبرعات على Boosty ونجوم Telegram والعملات الرقمية.\n\nأرى دعمكم وأقدّر بصدق كل مساهمة. بالنسبة لي، هذا يعني أكثر بكثير من مجرد مساعدة للمشروع.\n\nشكرًا لثقتكم وكلماتكم الطيبة ورغبتكم في مساعدة SBrowserX على التطور. هذا يلهمني حقًا ويمنحني القوة للمواصلة!\n\nشكرًا جزيلًا لكم! ❤️\n\nVortex Node",
                "ميزات جديدة",
                "• شريط Video Assistant قابل للسحب وزر كتم الصوت: يمكنك الآن تحريك شريط الفيديو العائم بحرية وكتم الصوت فورًا.\n\n[[img:v161_va_mute]]\n\n• استمرار تشغيل PiP مع التطبيقات الأخرى: خيار جديد في الميزات المفيدة ← الفيديو يبقي الفيديو المصغر قيد التشغيل حتى عند تشغيل صوت من تطبيق آخر.\n\n[[img:v161_pip_audio]]\n\n• الضغط المطول على التبويبات يغلق تبويبات الخلفية: اضغط مطولًا على التبويبات (~500 مللي ثانية) لإغلاق التبويبات الخلفية وفتح صفحة بداية جديدة. يعمل الضغط المطول على الرئيسية والتبويبات بشكل منفصل أو معًا دون أي تعارض.\n\n[[img:v161_tabs_longpress]]",
                "تحسينات وأداء",
                "• إصلاح اختصارات الشاشة الرئيسية وأيقونة التطبيق: تعمل الاختصارات الآن مباشرة داخل SBrowserX دون أخطاء صلاحيات.\n\n[[img:v161_shortcuts_anim]]\n\n• Video Assistant في تقسيم الشاشة: يعمل الشريط العائم بسلاسة في وضع تقسيم الشاشة.\n\n• وضع القراءة بلون AMOLED أسود نقي: يستخدم المظهر الداكن لوضع القراءة خلفية سوداء بالكامل (#000000).\n\n• استقرار التشغيل وسرعة الواجهة: إصلاح الإغلاق المفاجئ عند الفتح (#56)، وتقليل تأخير ظهور لوحة المفاتيح، وتحسين فحص الملء التلقائي في نافذة البحث.\n\n• اختصارات صفحة البداية الأصلية من سامسونج في النسخ الاحتياطي: تمت إضافة حفظ واستعادة مربعات الوصول السريع ضمن ملف النسخ الاحتياطي JSON العام.",
                "منّي إليكم",
                "يتم تطوير هذا المشروع وصيانته مجاناً بالكامل بجهدي الشخصي وفي وقت فراغي. أقدّر كثيراً تفهمكم وصبركم إذا استغرقت الإصلاحات أو الأفكار الجديدة وقتاً أطول قليلاً.\n\nإذا وجدت خطأ أو أردت اقتراح ميزة جديدة، فمن الأفضل الكتابة في GitHub Issues لأن كثرة الإشعارات في الشبكات الاجتماعية والدردشات تجعل من السهل تفويت الرسائل. شكراً لاستخدامكم SBrowserX ومساهمتكم في تحسينه! 😊",
                "فهمت، شكراً",
                "↓ مرر حتى النهاية",
                "issues مغلقة",
                "• #56: إصلاح تعطل المتصفح عند الفتح.\n\n• #57: إصلاح اختصارات الشاشة الرئيسية والضغط المطول على الأيقونة.\n\n• #58: إضافة خيار استمرار تشغيل PiP مع التطبيقات الأخرى.\n\n• #59: جعل شريط Video Assistant العائم قابلًا للسحب.\n\n• #60: تضمين مربعات الوصول السريع في النسخ الاحتياطي والاستعادة بصيغة JSON.\n\n• #63: إصلاح Video Assistant في وضع تقسيم الشاشة.\n\n• #64: إضافة خلفية AMOLED سوداء نقية (#000000) لوضع القراءة.",
            };
            case "fa": return new String[] {
                "تغییرات جدید SBrowserX",
                "❤️ از حمایت شما سپاسگزارم!",
                "می‌خواهم از صمیم قلب از همه کسانی که از توسعه SBrowserX با کمک‌های مالی در Boosty، ستاره‌های تلگرام و ارز دیجیتال حمایت می‌کنند تشکر کنم.\n\nحمایت شما را می‌بینم و از هر کمکی صمیمانه قدردانی می‌کنم. برای من این بسیار فراتر از یک کمک ساده به پروژه است.\n\nبابت اعتماد، سخنان دلگرم‌کننده و اشتیاق شما برای پیشرفت SBrowserX سپاسگزارم. این واقعاً انگیزه و توان ادامه دادن به من می‌دهد!\n\nبسیار سپاسگزارم! ❤️\n\nVortex Node",
                "ویژگی‌های جدید",
                "• نوار قابل جابه‌جایی Video Assistant و دکمه بی‌صدا: نوار شناور ویدیو اکنون آزادانه روی صفحه جابه‌جا می‌شود و دکمه بی‌صدا دارد.\n\n[[img:v161_va_mute]]\n\n• ادامه پخش PiP همراه با سایر برنامه‌ها: گزینه جدید در ویژگی‌های مفید ← ویدیو باعث می‌شود پخش PiP با صدای برنامه‌های دیگر متوقف نشود.\n\n[[img:v161_pip_audio]]\n\n• نگه‌داشتن زبانه‌ها برگه‌های پس‌زمینه را می‌بندد: دکمه زبانه‌ها را (~500 میلی‌ثانیه) نگه دارید تا برگه‌های پس‌زمینه بسته شوند. نگه‌داشتن خانه و زبانه‌ها به‌صورت جداگانه یا هم‌زمان بدون تداخل کار می‌کند.\n\n[[img:v161_tabs_longpress]]",
                "بهبودها و بهینه‌سازی",
                "• رفع مشکل میانبرهای صفحه اصلی و آیکون برنامه: میانبرها اکنون مستقیماً در SBrowserX بدون خطای دسترسی باز می‌شوند.\n\n[[img:v161_shortcuts_anim]]\n\n• Video Assistant در حالت تقسیم صفحه: نوار کنترل ویدیو در حالت split-screen به‌درستی کار می‌کند.\n\n• حالت مطالعه AMOLED کاملاً مشکی: پس‌زمینه مشکی خالص (#000000) در تم تیره حالت مطالعه.\n\n• پایداری اجرا و سرعت رابط: رفع کرش هنگام باز شدن مرورگر (#56)، کاهش تأخیر نمایش کیبورد و بهینه‌سازی بررسی تکمیل خودکار در پنجره جستجو.\n\n• میانبرهای صفحه شروع اصلی سامسونگ در پشتیبان‌گیری: ذخیره و بازیابی کاشی‌های دسترسی سریع صفحه شروع اصلی به فایل پشتیبان JSON کلی اضافه شد.",
                "از طرف من",
                "این پروژه کاملاً رایگان، به‌صورت مستقل و در اوقات فراغت من توسعه و پشتیبانی می‌شود. از درک و صبوری شما در زمانی که رفع خطاها یا ایده‌های جدید کمی بیشتر طول می‌کشد بسیار سپاسگزارم.\n\nاگر خطایی پیدا کردید یا پیشنهادی دارید، بهترین جا GitHub Issues است چون در شبکه‌های اجتماعی و چت‌ها اعلان‌ها زیاد است و ممکن است پیامی جا بماند. ممنون که از SBrowserX استفاده می‌کنید و به بهتر شدنش کمک می‌کنید! 😊",
                "متوجه شدم، ممنون",
                "↓ تا پایین پیمایش کنید",
                "issues بسته‌شده",
                "• #56: رفع کرش مرورگر هنگام باز شدن.\n\n• #57: رفع مشکل میانبرهای صفحه اصلی و منوی آیکون مرورگر.\n\n• #58: افزودن گزینه ادامه پخش PiP همراه با سایر برنامه‌ها.\n\n• #59: قابلیت جابه‌جایی نوار شناور Video Assistant اضافه شد.\n\n• #60: افزودن کاشی‌های دسترسی سریع سامسونگ به پشتیبان‌گیری و بازیابی JSON.\n\n• #63: رفع مشکل Video Assistant در حالت تقسیم صفحه.\n\n• #64: افزودن پس‌زمینه مشکی خالص AMOLED (#000000) برای حالت مطالعه.",
            };
            case "hi": return new String[] {
                "SBrowserX में नया क्या है",
                "❤️ आपके समर्थन के लिए धन्यवाद!",
                "मैं Boosty पर दान, Telegram स्टार्स और क्रिप्टोकरेंसी के ज़रिए SBrowserX के विकास का समर्थन करने वाले हर व्यक्ति का तहे दिल से धन्यवाद करना चाहता हूँ।\n\nमैं आपका समर्थन देखता हूँ और हर योगदान की सच्चे दिल से कद्र करता हूँ। मेरे लिए यह केवल प्रोजेक्ट की मदद से कहीं बढ़कर है।\n\nआपके भरोसे, अच्छे शब्दों और SBrowserX को आगे बढ़ाने की चाहत के लिए धन्यवाद। यह सच में प्रेरित करता है और आगे बढ़ने की ताकत देता है!\n\nबहुत-बहुत धन्यवाद! ❤️\n\nVortex Node",
                "नई सुविधाएँ",
                "• ड्रैग करने योग्य Video Assistant बार और म्यूट बटन: फ़्लोटिंग वीडियो बार को अब स्क्रीन पर कहीं भी ले जाया जा सकता है और तुरंत म्यूट किया जा सकता है।\n\n[[img:v161_va_mute]]\n\n• अन्य ऐप्स के साथ PiP वीडियो चालू रखें: उपयोगी सुविधाएँ → वीडियो में नया टॉगल दूसरे ऐप के ऑडियो पर भी PiP को रुकने नहीं देता।\n\n[[img:v161_pip_audio]]\n\n• टैब दबाए रखने से बैकग्राउंड टैब बंद होते हैं: सभी बैकग्राउंड टैब बंद करने और नया स्टार्ट पेज खोलने के लिए टैब (~500 ms) दबाए रखें। होम और टैब दोनों को दबाए रखने की सुविधा अलग-अलग या एक साथ बिना किसी टकराव के काम करती है।\n\n[[img:v161_tabs_longpress]]",
                "सुधार और अनुकूलन",
                "• डेस्कटॉप और ऐप आइकन शॉर्टकट ठीक किए गए: नया टैब, गुप्त टैब, खोज और बुकमार्क शॉर्टकट अब बिना किसी अनुमति त्रुटि के सीधे SBrowserX में खुलते हैं।\n\n[[img:v161_shortcuts_anim]]\n\n• स्प्लिट-स्क्रीन में Video Assistant: वीडियो बार अब स्प्लिट-स्क्रीन मोड में सही काम करता है।\n\n• शुद्ध AMOLED काला रीडर मोड: डार्क रीडर मोड अब असली काले (#000000) बैकग्राउंड का उपयोग करता है।\n\n• स्टार्टअप स्थिरता और तेज़ी: खोलते समय क्रैश की समस्या ठीक की गई (#56), कीबोर्ड खुलने की देरी कम की गई और सर्च विंडो में ऑटोफ़िल जांच को तेज़ किया गया।\n\n• बैकअप में मूल Samsung स्टार्ट पेज शॉर्टकट: सामान्य JSON बैकअप में मूल स्टार्ट पेज की त्वरित पहुँच टाइलों को सहेजना और पुनर्स्थापित करना जोड़ा गया।",
                "मेरी ओर से",
                "यह प्रोजेक्ट पूरी तरह मुफ़्त, मेरे अपने प्रयासों से और खाली समय में विकसित और मेंटेन किया जाता है। सुधारों या नए विचारों में थोड़ा अधिक समय लगने पर आपकी समझ और धैर्य के लिए बहुत धन्यवाद।\n\nअगर आपको कोई बग मिले या नई सुविधा का सुझाव देना हो, तो GitHub Issues सबसे बेहतर जगह है क्योंकि सोशल मीडिया और चैट में बहुत सारे नोटिफिकेशन आते हैं। SBrowserX का उपयोग करने और इसे बेहतर बनाने में मदद करने के लिए धन्यवाद! 😊",
                "समझ गया, धन्यवाद",
                "↓ नीचे तक स्क्रॉल करें",
                "बंद किए गए issues",
                "• #56: ब्राउज़र खोलते समय होने वाला क्रैश ठीक किया गया।\n\n• #57: होम स्क्रीन और ऐप आइकन शॉर्टकट ठीक किए गए।\n\n• #58: अन्य ऐप्स के साथ PiP वीडियो चालू रखने का विकल्प जोड़ा गया।\n\n• #59: Video Assistant फ़्लोटिंग बार को ड्रैग करने योग्य बनाया गया।\n\n• #60: JSON बैकअप और रिस्टोर में Samsung त्वरित पहुँच टाइलें शामिल की गईं।\n\n• #63: स्प्लिट-स्क्रीन मोड में Video Assistant ठीक किया गया।\n\n• #64: रीडर मोड के लिए शुद्ध AMOLED काला (#000000) जोड़ा गया।",
            };
            case "zh": return new String[] {
                "SBrowserX 更新内容",
                "❤️ 感谢大家的支持！",
                "我想由衷感谢每一位通过 Boosty 赞助、Telegram 星星和加密货币支持 SBrowserX 发展的朋友。\n\n我看到了大家的支持，也真诚珍惜每一份心意。对我来说，这远远不止是对项目的帮助。\n\n感谢你们的信任、鼓励的话语以及希望帮助 SBrowserX 变得更好的心意。这真的让我深受鼓舞，也给了我继续前进的力量！\n\n非常感谢大家！❤️\n\nVortex Node",
                "新功能",
                "• 可拖动 Video Assistant 工具栏与静音按钮：悬浮视频控制栏现可自由拖动，并支持一键静音。\n\n[[img:v161_va_mute]]\n\n• 允许画中画与其他应用同时播放：在「实用功能 → 视频」中新增开关，即使其他应用播放音频，画中画也不会暂停。\n\n[[img:v161_pip_audio]]\n\n• 长按“标签页”关闭后台标签页：长按标签页按钮（约 500 毫秒）即可关闭所有后台标签页并打开干净的主页。长按“主页”和长按“标签页”可单独或同时启用，互不冲突。\n\n[[img:v161_tabs_longpress]]",
                "改进与优化",
                "• 修复桌面与图标快捷方式：彻底修复新建标签页、隐私标签页、搜索和书签快捷方式，现在可直接拉起 SBrowserX。\n\n[[img:v161_shortcuts_anim]]\n\n• 分屏模式下的 Video Assistant：修复了分屏模式下视频控制栏的显示与交互。\n\n• 纯净 AMOLED 黑色阅读模式：深色阅读模式现采用纯黑背景（#000000）。\n\n• 启动稳定性与界面响应：修复打开浏览器时的闪退问题（#56），减少键盘弹出延迟，并优化搜索窗口中的自动填充检测。\n\n• 备份支持原版三星主页快捷方式：在通用 JSON 备份与恢复中加入原版起始页快速访问瓷砖的保存与还原。",
                "开发者寄语",
                "本项目完全免费，由我在业余时间独立开发和维护。如果修复问题或实现新想法需要多一点时间，非常感谢你的理解与耐心。\n\n如果你发现了问题或想提出新功能建议，最好在 GitHub Issues 中反馈：社交平台和群聊通知太多，很容易遗漏。感谢你使用 SBrowserX 并帮助它变得更好！😊",
                "明白了，谢谢",
                "↓ 向下滚动到底部",
                "已关闭的 issues",
                "• #56：修复启动浏览器时闪退的问题。\n\n• #57：修复桌面快捷方式与长按应用图标快捷方式。\n\n• #58：新增允许画中画与其他应用同时播放开关。\n\n• #59：支持自由拖动悬浮 Video Assistant 工具栏。\n\n• #60：在 JSON 备份与恢复中加入三星快速访问瓷砖。\n\n• #63：修复分屏模式下的 Video Assistant。\n\n• #64：为阅读模式添加纯 AMOLED 黑色背景（#000000）。",
            };
            case "ja": return new String[] {
                "SBrowserX の新機能",
                "❤️ ご支援ありがとうございます！",
                "Boosty でのご寄付、Telegram スター、暗号資産を通じて SBrowserX の開発を支援してくださるすべての方に、心より感謝申し上げます。\n\n皆様からのご支援はしっかりと届いており、一つひとつのご厚意を大切に思っています。私にとってそれは単なるプロジェクトへの支援以上の意味を持っています。\n\n温かいお言葉と信頼、そして SBrowserX をより良くしたいというお気持ちに感謝します。それが本当に大きな励みとなり、前に進む力になっています！\n\n本当にありがとうございます！❤️\n\nVortex Node",
                "新機能",
                "• ドラッグ可能な Video Assistant バーとミュートボタン：フローティング動画バーを画面上で自由に移動でき、ワンタップで消音できるようになりました。\n\n[[img:v161_va_mute]]\n\n• 他のアプリ再生中も PiP を継続：「便利な機能 → 動画」に新しいスイッチを追加し、他アプリで音声が流れても PiP を維持できます。\n\n[[img:v161_pip_audio]]\n\n• 「タブ」長押しで背景タブを閉じる：「タブ」ボタンを長押し（約500ms）すると、背景タブをすべて閉じて新しいスタートページを開きます。「ホーム」と「タブ」の長押しは個別でも同時でも競合せず動作します。\n\n[[img:v161_tabs_longpress]]",
                "改善と最適化",
                "• ホーム画面・アイコンショートカットを修正：新規タブ・シークレットタブ・検索・ブックマークのショートカットが権限エラーなく SBrowserX を直接開くようになりました。\n\n[[img:v161_shortcuts_anim]]\n\n• 分割画面での Video Assistant：マルチウィンドウ表示でも動画バーが正しく動作します。\n\n• 純黒 AMOLED リーダーモード：ダークテーマのリーダーモードに完全な黒（#000000）を適用しました。\n\n• 起動の安定性と応答速度：起動時のクラッシュを修正し（#56）、キーボード表示の遅延を削減、検索ウィンドウの自動入力チェックを最適化しました。\n\n• 純正 Samsung スタートページのショートカットをバックアップに対応：共通 JSON バックアップにクイックアクセスタイルの保存と復元を追加しました。",
                "開発者より",
                "このプロジェクトは完全に無料で、自分の空き時間に一人で開発・維持しています。修正や新しいアイデアの実装に少し時間がかかることもありますが、ご理解とご協力に感謝します。\n\nバグを見つけた場合や新機能の提案は、GitHub Issues にお願いします。SNSやチャットは通知が多く見落としやすいためです。SBrowserX をご利用いただきありがとうございます！😊",
                "了解しました",
                "↓ 最後までスクロールしてください",
                "完了した issues",
                "• #56：起動時のクラッシュを修正。\n\n• #57：ホーム画面およびアプリアイコン長押しのショートカットを修正。\n\n• #58：他アプリ再生中も PiP を継続する設定を追加。\n\n• #59：Video Assistant のフローティングバーをドラッグ可能に。\n\n• #60：JSON バックアップと復元に Samsung クイックアクセスを追加。\n\n• #63：分割画面モードでの Video Assistant の動作を修正。\n\n• #64：リーダーモードに純黒 AMOLED 背景（#000000）を追加。",
            };
            case "ko": return new String[] {
                "SBrowserX 새로운 기능",
                "❤️ 응원해 주셔서 감사합니다!",
                "Boosty 후원, Telegram 스타, 암호화폐를 통해 SBrowserX 개발을 지원해 주시는 모든 분들께 진심으로 감사드립니다.\n\n여러분의 응원을 보고 있으며, 보내주신 모든 정성에 깊이 감사드립니다. 저에게 이는 단순한 프로젝트 후원 이상의 큰 의미가 있습니다.\n\n보내주신 신뢰와 따뜻한 말씀, 그리고 SBrowserX가 발전하길 바라는 마음에 감사드립니다. 이것이 정말 큰 영감과 계속 나아갈 힘이 됩니다!\n\n진심으로 감사드립니다! ❤️\n\nVortex Node",
                "새 기능",
                "• 드래그 가능한 Video Assistant 바 및 음소거 버튼: 플로팅 비디오 바를 화면 어디로든 옮길 수 있고 즉시 음소거할 수 있습니다.\n\n[[img:v161_va_mute]]\n\n• 다른 앱 재생 중에도 PiP 계속 재생: '유용한 기능 → 동영상'의 새 토글로 다른 앱에서 소리가 나도 PiP 재생이 유지됩니다.\n\n[[img:v161_pip_audio]]\n\n• 탭 길게 눌러 배경 탭 닫기: 탭 버튼을 길게(~500ms) 누르면 배경 탭을 모두 닫고 깔끔한 시작 페이지를 엽니다. 홈 및 탭 길게 누르기는 개별 또는 동시 사용 시 충돌 없이 작동합니다.\n\n[[img:v161_tabs_longpress]]",
                "개선 및 최적화",
                "• 홈 화면 및 앱 아이콘 바로가기 수정: 새 탭, 비밀 탭, 검색, 북마크 바로가기가 오류 없이 SBrowserX를 직접 실행합니다.\n\n[[img:v161_shortcuts_anim]]\n\n• 분할 화면에서 Video Assistant 지원: 분할 화면 모드에서도 비디오 바가 정상 작동합니다.\n\n• 순수 AMOLED 블랙 읽기 모드: 다크 읽기 모드에 완전한 블랙(#000000) 배경을 적용했습니다.\n\n• 실행 안정성 및 반응 속도 개선: 브라우저 시작 시 충돌 문제를 해결하고(#56) 키보드 표시 지연과 검색창 자동완성 검사 부하를 줄였습니다.\n\n• 기본 삼성 시작 페이지 바로가기 백업 지원: 통합 JSON 백업 및 복원에 기본 시작 페이지 빠른 실행 타일 저장 및 복원을 추가했습니다.",
                "개발자 한마디",
                "이 프로젝트는 완전히 무료로, 제가 여가 시간에 혼자 개발하고 유지하고 있습니다. 오류 수정이나 새로운 아이디어 구현에 시간이 조금 더 걸릴 때 이해해 주시고 기다려 주셔서 감사합니다.\n\n오류를 발견하거나 새 기능을 제안하고 싶다면 GitHub Issues에 남겨 주세요. SNS나 채팅은 알림이 너무 많아 놓치기 쉽습니다. SBrowserX를 사용해 주셔서 감사합니다! 😊",
                "확인했습니다",
                "↓ 끝까지 스크롤하세요",
                "해결된 issues",
                "• #56: 실행 시 충돌 문제 해결.\n\n• #57: 홈 화면 및 앱 아이콘 바로가기 실행 오류 수정.\n\n• #58: 다른 앱 재생 중에도 PiP 계속 재생 옵션 추가.\n\n• #59: 플로팅 Video Assistant 바를 드래그할 수 있도록 개선.\n\n• #60: JSON 백업 및 복원에 삼성 빠른 실행 타일 포함.\n\n• #63: 분할 화면 모드에서 Video Assistant 작동 수정.\n\n• #64: 읽기 모드용 순수 AMOLED 블랙(#000000) 배경 추가.",
            };
            case "id": return new String[] {
                "Yang Baru di SBrowserX",
                "❤️ Terima kasih atas dukungan Anda!",
                "Saya ingin mengucapkan terima kasih yang tulus kepada setiap orang yang mendukung pengembangan SBrowserX melalui donasi di Boosty, bintang Telegram, dan mata uang kripto.\n\nSaya melihat dukungan Anda dan sangat menghargai setiap kontribusi. Bagi saya, ini jauh lebih berarti daripada sekadar bantuan untuk proyek.\n\nTerima kasih atas kepercayaan, kata-kata baik, dan keinginan Anda untuk membantu SBrowserX berkembang. Ini benar-benar menginspirasi dan memberi kekuatan untuk terus melangkah!\n\nTerima kasih banyak! ❤️\n\nVortex Node",
                "Fitur baru",
                "• Bilah Video Assistant yang dapat digeser & tombol Bisukan: panel video mengambang kini bisa dipindahkan bebas dan membisukan audio secara instan.\n\n[[img:v161_va_mute]]\n\n• Tetap putar video PiP bersama aplikasi lain: opsi baru di Fitur berguna → Video menjaga PiP tetap berjalan saat aplikasi lain memutar audio.\n\n[[img:v161_pip_audio]]\n\n• Tekan lama Tab untuk menutup tab latar belakang: tahan tombol Tab (~500 md) untuk menutup semua tab latar belakang dan membuka halaman awal yang bersih. Tekan lama Beranda dan Tab dapat berfungsi terpisah maupun bersamaan tanpa konflik.\n\n[[img:v161_tabs_longpress]]",
                "Peningkatan & optimasi",
                "• Pintasan layar utama & ikon diperbaiki: pintasan tab baru, tab rahasia, pencarian, dan markah kini membuka SBrowserX langsung tanpa error.\n\n[[img:v161_shortcuts_anim]]\n\n• Video Assistant di layar terpisah: panel kontrol video kini berfungsi normal di mode split-screen.\n\n• Mode Baca hitam pekat AMOLED: tema gelap mode baca kini memakai latar hitam murni (#000000).\n\n• Stabilitas saat dibuka & responsivitas: crash saat membuka browser diperbaiki (#56), jeda keyboard dikurangi, dan pemeriksaan isi otomatis di jendela pencarian dioptimalkan.\n\n• Pintasan halaman awal asli Samsung di cadangan: menambahkan penyimpanan dan pemulihan ubin Akses Cepat ke cadangan JSON umum.",
                "Dari saya",
                "Proyek ini dikembangkan dan dipelihara sepenuhnya gratis secara mandiri di waktu luang saya. Terima kasih banyak atas pengertian dan kesabaran jika perbaikan atau ide baru membutuhkan sedikit lebih banyak waktu.\n\nJika kamu menemukan bug atau ingin menyarankan fitur baru, tempat terbaik adalah GitHub Issues karena notifikasi di media sosial dan chat terlalu banyak sehingga mudah terlewat. Terima kasih sudah menggunakan SBrowserX! 😊",
                "Mengerti, terima kasih",
                "↓ Gulir sampai bawah",
                "Issues ditutup",
                "• #56: crash saat membuka peramban diperbaiki.\n\n• #57: pintasan di layar utama dan menu ikon aplikasi diperbaiki.\n\n• #58: opsi tetap putar video PiP bersama aplikasi lain ditambahkan.\n\n• #59: bilah Video Assistant mengambang kini dapat digeser.\n\n• #60: ubin Akses Cepat Samsung disertakan dalam cadangan dan pemulihan JSON.\n\n• #63: Video Assistant di mode layar terpisah diperbaiki.\n\n• #64: latar hitam murni AMOLED (#000000) ditambahkan untuk mode baca.",
            };
            case "vi": return new String[] {
                "Có gì mới trong SBrowserX",
                "❤️ Cảm ơn sự ủng hộ của bạn!",
                "Tôi xin chân thành cảm ơn tất cả mọi người đã ủng hộ sự phát triển của SBrowserX thông qua quyên góp trên Boosty, sao Telegram và tiền mã hóa.\n\nTôi thấy sự ủng hộ của các bạn và thực sự trân trọng từng đóng góp. Với tôi, điều đó có ý nghĩa lớn lao hơn rất nhiều so với một sự trợ giúp đơn thuần cho dự án.\n\nCảm ơn sự tin tưởng, những lời động viên tốt đẹp và mong muốn giúp SBrowserX phát triển. Điều đó thực sự truyền cảm hứng và tiếp thêm sức mạnh để tôi bước tiếp!\n\nCảm ơn các bạn rất nhiều! ❤️\n\nVortex Node",
                "Tính năng mới",
                "• Thanh Video Assistant kéo được và nút Tắt tiếng: thanh điều khiển video nổi nay có thể di chuyển tự do và tắt tiếng tức thì.\n\n[[img:v161_va_mute]]\n\n• Tiếp tục phát video PiP cùng ứng dụng khác: tùy chọn mới trong Tính năng hữu ích → Video giúp PiP không bị tạm dừng khi ứng dụng khác phát âm thanh.\n\n[[img:v161_pip_audio]]\n\n• Nhấn giữ Thẻ để đóng các thẻ nền: giữ nút Thẻ (~500 ms) để đóng toàn bộ thẻ nền và mở trang bắt đầu sạch sẽ. Nhấn giữ Trang chủ và Thẻ có thể hoạt động riêng lẻ hoặc cùng lúc mà không xung đột.\n\n[[img:v161_tabs_longpress]]",
                "Cải thiện & tối ưu",
                "• Sửa lối tắt màn hình chính và biểu tượng ứng dụng: các lối tắt mở trực tiếp SBrowserX ổn định, không còn lỗi quyền truy cập.\n\n[[img:v161_shortcuts_anim]]\n\n• Video Assistant trong chế độ chia đôi màn hình: thanh điều khiển hoạt động chuẩn xác khi chia màn hình.\n\n• Chế độ Đọc nền đen AMOLED thuần: giao diện tối của chế độ đọc nay dùng nền đen tuyệt đối (#000000).\n\n• Ổn định khởi động và độ mượt: khắc phục lỗi thoát ứng dụng khi mở (#56), giảm độ trễ hiện bàn phím và tối ưu kiểm tra tự động điền trong ô tìm kiếm.\n\n• Lối tắt trang bắt đầu gốc của Samsung trong bản sao lưu: bổ sung lưu và khôi phục các ô Truy cập nhanh vào tệp sao lưu JSON chung.",
                "Từ mình",
                "Dự án này được mình phát triển và duy trì hoàn toàn miễn phí trong thời gian rảnh. Rất cảm ơn sự thông cảm và kiên nhẫn của bạn nếu việc sửa lỗi hoặc thêm tính năng mới mất thêm chút thời gian.\n\nNếu bạn phát hiện lỗi hoặc muốn đề xuất tính năng, nơi tốt nhất là GitHub Issues vì mạng xã hội và nhóm chat có quá nhiều thông báo nên rất dễ bị sót. Cảm ơn bạn đã sử dụng SBrowserX! 😊",
                "Đã hiểu, cảm ơn",
                "↓ Cuộn xuống cuối",
                "Issues đã đóng",
                "• #56: khắc phục lỗi văng trình duyệt khi mở.\n\n• #57: sửa lỗi lối tắt trên màn hình chính và khi nhấn giữ biểu tượng.\n\n• #58: thêm tùy chọn tiếp tục phát PiP cùng ứng dụng khác.\n\n• #59: thanh Video Assistant nổi có thể kéo di chuyển.\n\n• #60: hỗ trợ sao lưu và khôi phục các ô Truy cập nhanh Samsung trong JSON.\n\n• #63: sửa lỗi Video Assistant khi chia đôi màn hình.\n\n• #64: thêm nền đen AMOLED thuần (#000000) cho chế độ đọc.",
            };
            case "nl": return new String[] {
                "Nieuw in SBrowserX",
                "❤️ Bedankt voor jullie steun!",
                "Ik wil iedereen uit de grond van mijn hart bedanken die de ontwikkeling van SBrowserX steunt met donaties op Boosty, Telegram-sterren en cryptovaluta.\n\nIk zie jullie steun en waardeer elke bijdrage oprecht. Voor mij betekent dit veel meer dan alleen hulp voor het project.\n\nBedankt voor jullie vertrouwen, lieve woorden en de wens om SBrowserX verder te laten groeien. Dit inspireert mij enorm en geeft kracht om door te gaan!\n\nOntzettend bedankt! ❤️\n\nVortex Node",
                "Nieuwe functies",
                "• Versleepbare Video Assistant-balk en Mute-knop: de zwevende videobalk kan nu vrij over het scherm worden verplaatst en direct worden gedempt.\n\n[[img:v161_va_mute]]\n\n• PiP-video blijven afspelen bij andere apps: nieuwe schakelaar onder Handige functies → Video houdt PiP actief als een andere app geluid afspeelt.\n\n[[img:v161_pip_audio]]\n\n• Tabbladen lang indrukken sluit achtergrondtabbladen: houd Tabbladen (~500 ms) ingedrukt om achtergrondtabbladen te sluiten en een schone startpagina te openen. Lang indrukken van Start en Tabbladen werkt zowel afzonderlijk als samen zonder conflicten.\n\n[[img:v161_tabs_longpress]]",
                "Verbeteringen & optimalisatie",
                "• Snelkoppelingen hersteld: snelkoppelingen op het startscherm en het app-pictogram openen SBrowserX nu direct zonder foutmeldingen.\n\n[[img:v161_shortcuts_anim]]\n\n• Video Assistant in gesplitst scherm: de videobalk werkt nu naar behoren in split-screen.\n\n• Puur AMOLED-zwart in Leesmodus: het donkere thema van de leesmodus gebruikt nu echt zwart (#000000).\n\n• Opstartstabiliteit en snelheid: crash bij het openen verholpen (#56), toetsenbordvertraging verlaagd en autofill-controle in het zoekvenster geoptimaliseerd.\n\n• Snelkoppelingen van de originele Samsung-startpagina in back-up: opslaan en herstellen van Snelle toegang-tegels toegevoegd aan de algemene JSON-back-up.",
                "Van mij",
                "Dit project wordt volledig gratis, zelfstandig en in mijn vrije tijd ontwikkeld en onderhouden. Heel erg bedankt voor je begrip en geduld wanneer oplossingen of nieuwe ideeën iets meer tijd kosten.\n\nAls je een fout vindt of een functie wilt voorstellen, kun je dat het beste melden via GitHub Issues: op sociale media en in chats komen te veel meldingen binnen waardoor iets makkelijk gemist wordt. Bedankt dat je SBrowserX gebruikt! 😊",
                "Begrepen, bedankt",
                "↓ Scroll helemaal naar beneden",
                "Gesloten issues",
                "• #56: crash bij het openen van de browser verholpen.\n\n• #57: snelkoppelingen op het startscherm en het app-pictogram opgelost.\n\n• #58: optie toegevoegd om PiP-video te blijven afspelen bij andere apps.\n\n• #59: zwevende Video Assistant-balk versleepbaar gemaakt.\n\n• #60: Samsung Snelle toegang-tegels opgenomen in JSON-back-up en herstel.\n\n• #63: Video Assistant in gesplitst scherm opgelost.\n\n• #64: puur AMOLED-zwart (#000000) toegevoegd aan de leesmodus.",
            };
            case "sw": return new String[] {
                "Vipya katika SBrowserX",
                "❤️ Asante kwa msaada wako!",
                "Ningependa kumshukuru kwa dhati kila mtu anayeunga mkono maendeleo ya SBrowserX kupitia michango kwenye Boosty, nyota za Telegram na sarafu za kidijitali.\n\nNinaona msaada wenu na ninathamini kwa dhati kila mchango. Kwangu mimi, hii ina maana kubwa zaidi kuliko msaada wa kawaida wa mradi.\n\nAsante kwa imani yenu, maneno mema na nia ya kusaidia SBrowserX kukua. Hili hunipa motisha halisi na nguvu ya kuendelea mbele!\n\nAsante sana! ❤️\n\nVortex Node",
                "Vipengele vipya",
                "• Upau wa Video Assistant unaoburutika na kitufe cha Nyamazisha: upau unaoelea sasa unaweza kuhamishwa kwa uhuru na kunyamazisha sauti papo hapo.\n\n[[img:v161_va_mute]]\n\n• Endelea kucheza video ya PiP na programu nyingine: chaguo jipya katika Vipengele muhimu → Video huweka PiP ikiendelea hata programu nyingine ikicheza sauti.\n\n[[img:v161_pip_audio]]\n\n• Kubonyeza Vichupo kwa muda hufunga vichupo vya nyuma: shikilia Vichupo (~500 ms) kufunga vichupo vya nyuma na kufungua ukurasa safi wa mwanzo. Kubonyeza Nyumbani na Vichupo kwa muda kunafanya kazi peke yake au pamoja bila mgongano.\n\n[[img:v161_tabs_longpress]]",
                "Maboresho na ufanisi",
                "• Njia za mkato zimerekebishwa: njia za mkato kwenye skrini ya mwanzo na aikoni ya programu sasa hufungua SBrowserX moja kwa moja bila hitilafu.\n\n[[img:v161_shortcuts_anim]]\n\n• Video Assistant kwenye skrini iliyogawanywa: upau wa video unafanya kazi ipasavyo katika split-screen.\n\n• Hali ya Kusoma nyeusi kabisa ya AMOLED: mandhari ya giza ya hali ya kusoma sasa hutumia weusi halisi (#000000).\n\n• Uthabiti wa kuanza na kasi: tatizo la programu kufungika ikifunguliwa limerekebishwa (#56), ucheleweshaji wa kibodi umepunguzwa, na ukaguzi wa kujaza kiotomatiki kwenye utafutaji umeboreshwa.\n\n• Njia za mkato za ukurasa wa mwanzo asili wa Samsung kwenye nakala rudufu: imeongezwa kuhifadhi na kurejesha vigae vya Ufikiaji wa Haraka kwenye nakala rudufu ya jumla ya JSON.",
                "Kutoka kwangu",
                "Mradi huu unatengenezwa na kudumishwa bure kabisa kwa juhudi zangu binafsi wakati wa mapumziko. Nashukuru sana kwa uelewa na uvumilivu wako ikiwa marekebisho au mawazo mapya yatachukua muda kidogo zaidi.\n\nUkipata hitilafu au unataka kupendekeza kipengele kipya, mahali bora zaidi ni GitHub Issues kwa sababu arifa za mitandao ya kijamii ni nyingi sana. Asante kwa kutumia SBrowserX! 😊",
                "Nimeelewa, asante",
                "↓ Sogeza hadi mwisho",
                "Issues zilizofungwa",
                "• #56: tatizo la kivinjari kufunga ghafla linapofunguliwa limerekebishwa.\n\n• #57: njia za mkato za skrini ya mwanzo na aikoni ya programu zimerekebishwa.\n\n• #58: chaguo la kuendelea kucheza video ya PiP na programu nyingine limeongezwa.\n\n• #59: upau unaoelea wa Video Assistant sasa unaweza kuburutwa.\n\n• #60: vigae vya Ufikiaji wa Haraka vimejumuishwa kwenye nakala rudufu na urejesho wa JSON.\n\n• #63: Video Assistant katika skrini iliyogawanywa imerekebishwa.\n\n• #64: rangi nyeusi halisi ya AMOLED (#000000) imeongezwa kwenye hali ya kusoma.",
            };
            default: return new String[] {
                "What's New in SBrowserX",
                "❤️ Thank you for your support!",
                "I want to thank from the bottom of my heart everyone who supports the development of SBrowserX through Boosty donations, Telegram Stars, and cryptocurrency.\n\nI see your support and sincerely appreciate every single contribution. For me, it means far more than just helping the project.\n\nThank you for your trust, kind words, and desire to help SBrowserX grow. It truly inspires me and gives me the strength to keep moving forward!\n\nThank you so much! ❤️\n\nVortex Node",
                "New features",
                "• Draggable Video Assistant bar & Mute button: the floating video control bar can now be freely dragged anywhere on screen, with a quick Mute button.\n\n[[img:v161_va_mute]]\n\n• Allow PiP video to keep playing with other apps: a new toggle under Useful features → Videos keeps PiP playback going even when another app takes audio focus.\n\n[[img:v161_pip_audio]]\n\n• Long-press Tabs closes background tabs: hold the Tabs button (~500 ms) to close all background tabs and open a clean Start Page. Long-pressing Home and Tabs can work either separately or together without conflicts.\n\n[[img:v161_tabs_longpress]]",
                "Improvements & optimization",
                "• Fixed desktop & app-icon shortcuts: rebuilt support for pinned and static launcher shortcuts (New tab, Secret tab, Search, Bookmarks) so they launch SBrowserX directly without permission errors.\n\n[[img:v161_shortcuts_anim]]\n\n• Video Assistant in split-screen: the floating video bar now works properly when using split-screen mode.\n\n• Pure AMOLED black Reader Mode: dark Reader Mode now uses a true black (#000000) background.\n\n• Startup stability & snappiness: fixed the crash on opening (#56), reduced soft keyboard show delay, and optimized autofill checks in the search window.\n\n• Original Samsung Start Page shortcuts in backup: added saving and restoring native Quick Access tiles into the unified JSON backup.",
                "From me",
                "This project is developed and maintained completely free of charge, on my own and in my spare time. I truly appreciate your understanding and patience when fixes or new ideas take a little longer.\n\nIf you find a bug or want to suggest a feature, the best place to reach me is GitHub Issues: social media and chat groups generate too many notifications, making it easy to miss messages. Thank you for using SBrowserX and helping make it better! 😊",
                "Got it, thanks",
                "↓ Scroll to the bottom",
                "Closed issues",
                "• #56: fixed browser crash on startup.\n\n• #57: fixed home screen and app-icon long-press shortcuts.\n\n• #58: added option to keep PiP video playing when another app takes audio focus.\n\n• #59: made the floating Video Assistant bar draggable.\n\n• #60: included native Samsung Quick Access tiles in JSON backup and restore.\n\n• #63: fixed Video Assistant in split-screen mode.\n\n• #64: added pure AMOLED black (#000000) background for Reader Mode.",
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
