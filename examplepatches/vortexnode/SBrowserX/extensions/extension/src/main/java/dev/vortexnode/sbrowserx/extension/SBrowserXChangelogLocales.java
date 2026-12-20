package dev.vortexnode.sbrowserx.extension;

/**
 * Localized changelog, collapsible version history & first-install welcome strings for SBrowserX (20 languages).
 */
public final class SBrowserXChangelogLocales {
    private SBrowserXChangelogLocales() {}

    public static String getHistoryTitle(String lang) {
        if (lang == null) lang = "en";
        switch (lang) {
            case "ru": return "История предыдущих версий";
            case "uk": return "Історія попередніх версій";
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
            default: return "Previous versions";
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

    public static String getCommunityHeader(String lang) {
        if (lang == null) lang = "en";
        switch (lang) {
            case "ru": return "Канал и исходный код";
            case "uk": return "Канал і вихідний код";
            case "es": return "Canal y código fuente";
            case "pt": return "Canal e código-fonte";
            case "de": return "Kanal & Quellcode";
            case "fr": return "Chaîne et code source";
            case "it": return "Canale e codice sorgente";
            case "pl": return "Kanał i kod źródłowy";
            case "tr": return "Kanal ve kaynak kodu";
            case "ar": return "القناة والشفرة المصدرية";
            case "fa": return "کانال و کد منبع";
            case "hi": return "चैनल और सोर्स कोड";
            case "zh": return "频道与源代码";
            case "ja": return "チャンネルとソースコード";
            case "ko": return "채널 및 소스 코드";
            case "id": return "Saluran & kode sumber";
            case "vi": return "Kênh & mã nguồn";
            case "nl": return "Kanaal en broncode";
            case "sw": return "Kituo na msimbo chanzo";
            default: return "Channel & source code";
        }
    }

    public static String getCommunityBody(String lang) {
        if (lang == null) lang = "en";
        switch (lang) {
            case "ru": return "Анонсы обновлений и тестовые сборки в Telegram, релизы и issues на GitHub.";
            case "uk": return "Анонси оновлень і тестові збірки в Telegram, релізи та issues на GitHub.";
            case "es": return "Anuncios de actualizaciones y versiones de prueba en Telegram, lanzamientos e issues en GitHub.";
            case "pt": return "Anúncios de atualizações e versões de teste no Telegram, lançamentos e issues no GitHub.";
            case "de": return "Update-Ankündigungen und Testbuilds auf Telegram, Releases und Issues auf GitHub.";
            case "fr": return "Annonces de mises à jour et versions de test sur Telegram, versions et issues sur GitHub.";
            case "it": return "Annunci di aggiornamenti e build di test su Telegram, rilasci e issues su GitHub.";
            case "pl": return "Zapowiedzi aktualizacji i wersje testowe na Telegramie, wydania i issues na GitHubie.";
            case "tr": return "Güncelleme duyuruları ve test sürümleri Telegram'da, sürümler ve issues GitHub'da.";
            case "ar": return "إعلانات التحديثات والإصدارات التجريبية على Telegram، والإصدارات و issues على GitHub.";
            case "fa": return "اعلان‌های به‌روزرسانی و نسخه‌های آزمایشی در Telegram، و انتشارها و issues در GitHub.";
            case "hi": return "अपडेट घोषणाएँ और टेस्ट बिल्ड Telegram पर, रिलीज़ और issues GitHub पर।";
            case "zh": return "Telegram 获取更新公告与测试版本，GitHub 查看发布与 issues。";
            case "ja": return "アップデート告知とテストビルドは Telegram、リリースと issues は GitHub で確認できます。";
            case "ko": return "업데이트 공지 및 테스트 빌드는 Telegram에서, 릴리스와 issues는 GitHub에서 확인할 수 있습니다.";
            case "id": return "Pengumuman pembaruan dan build uji di Telegram, rilis dan issues di GitHub.";
            case "vi": return "Thông báo cập nhật và bản thử nghiệm trên Telegram, bản phát hành và issues trên GitHub.";
            case "nl": return "Update-aankondigingen en testbuilds op Telegram, releases en issues op GitHub.";
            case "sw": return "Matangazo ya masasisho na matoleo ya majaribio kwenye Telegram, matoleo na issues kwenye GitHub.";
            default: return "Update announcements and test builds on Telegram, releases and issues on GitHub.";
        }
    }

    public static String[][] getHistory(String lang) {
        if ("ru".equals(lang)) {
            return new String[][] {
                {
                    "v1.6.2",
                    "Хотфикс краша настроек с Accessibility на Android 17",
                    "• Исправлен ClassCastException (SpannableString -> String) при прокрутке настроек с бирюзовыми точками на Android 17 и с активными сервисами Accessibility."
                },
                {
                    "v1.6.1",
                    "Перетаскиваемый Video Assistant, долгое нажатие «Вкладки» и ярлыки",
                    "• Перетаскиваемая панель Video Assistant с кнопкой Mute, опция PiP поверх других источников звука и работа в split-screen.\n\n• Долгое нажатие «Вкладки» для закрытия фоновых вкладок, исправленные ярлыки на рабочем столе, AMOLED #000000 в режиме чтения и бэкап плиток Quick Access. Закрыты issues: #56, #57, #58, #59, #60, #63, #64."
                },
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
                    "v1.6.2",
                    "Хотфікс вильоту налаштувань з Accessibility на Android 17",
                    "• Виправлено ClassCastException (SpannableString -> String) під час прокручування налаштувань з бірюзовими точками на Android 17 та з активним Accessibility."
                },
                {
                    "v1.6.1",
                    "Перетягуваний Video Assistant, довге натискання «Вкладки» та ярлики",
                    "• Перетягувана панель Video Assistant з кнопкою Mute, опція PiP поверх інших джерел звуку та робота в split-screen.\n\n• Довге натискання «Вкладки» для закриття фонових вкладок, виправлені ярлики, AMOLED #000000 у режимі читання та бекап плиток Quick Access. Закриті issues: #56, #57, #58, #59, #60, #63, #64."
                },
                {
                    "v1.6.0",
                    "Video Assistant Pro (One UI 8.5), галерея Bing і розділ налагодження",
                    "• Цільна скляна панель Video Assistant у стилі One UI 8.5, експериментальний режим PiP без чорних полів і перенесення кнопки PiP.\n\n• Галерея онлайн-шпалер Bing на стартовій сторінці, розділ «Налагодження та логи» і розширене меню довгого натискання на стартовій."
                },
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
                "v1.6.2",
                "Settings Accessibility Crash Hotfix (Android 17)",
                "• Fixed ClassCastException (SpannableString -> String) when scrolling settings with teal dot highlights on Android 17 or with Accessibility enabled."
            },
            {
                "v1.6.1",
                "Draggable Video Assistant, Tabs Long-Press & Shortcuts",
                "• Draggable Video Assistant bar with Mute button, PiP ignoring audio focus loss, and split-screen support.\n\n• Long-press Tabs to close background tabs, fixed home-screen shortcuts, AMOLED #000000 Reader Mode, and Quick Access backup. Closed issues: #56, #57, #58, #59, #60, #63, #64."
            },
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
                "Главное",
                "Редизайн настроек браузера, база Samsung Internet обновлена до 31.0.2.62 (arm64-v8a), доработаны закладки с быстрыми действиями, добавлен акцент Material You и оптимизирована работа WebAPK.",
                "Новые функции",
                "• Акцент Material You в отдельном блоке настроек: системная палитра обоев (Android 12+) подхватывается в настройках, меню дополнительных опций, иконках нижней панели и диалоге обновлений.\n\n• Масштабная реорганизация и редизайн настроек: хаб SBrowserX разгружен, все опции разнесены по своим подразделам, а в хабе остались только специфичные настройки.\n\n• Нативный экран «О SBrowserX» в стиле One UI: живая проверка обновлений на GitHub, карточка с версией и именем пакета (копирование по тапу), быстрые ссылки на GitHub, Telegram и Morphe.\n\n• Явная кнопка ⋮ справа в каждой строке закладок и папок: копирование ссылки, добавление на стартовую SBrowserX, открытие в новой или секретной вкладке, сплошная заливка цвета папки (8 оттенков One UI) и открытие всей папки в новых вкладках. В режиме редактирования и сортировки кнопка скрывается автоматически.\n\n• Новый экран настройки поисковой системы из китайской (CHC) версии браузера с нативным тумблером One UI.\n\n• Раздельные окна «Что нового в v1.6.3» и «История версий» внизу главного экрана настроек с автоматической подгрузкой скриншотов и анимаций прошлых релизов (с зумом и очисткой памяти при сворачивании). Теперь их можно открыть в любой момент.\n\n• Встроенные ползунки размытия и прозрачности с живым отображением процентов прямо внутри экранов настроек (неактивные скрываются при выключенном тумблере).",
                "Улучшения и исправления",
                "• Улучшена подгрузка иконок сайтов на стартовой странице SBrowserX: переход на нативный метод (Google оставлен резервным), локальное повышение разрешения и резкости для мелких иконок, обновлена подложка в духе One UI.\n\n• Оптимизирована работа клавиатуры в браузере: устранены лаги и подвисания при раскрытии и сворачивании.\n\n• Полностью переработан поиск по настройкам и кнопка-лупа в шапке: теперь он соответствует интерфейсу, все настройки (включая Material You) проиндексированы на всех 20 языках, поиск работает быстро и сразу открывает нужный результат.\n\n• Переработана логика перезапуска браузера: после изменения настроек теперь всплывает окно с предложением перезапуска, а иконка со стрелкой в правом верхнем углу убрана.\n\n• Закладки: исправлен подсчет элементов в папках (реальное число вместо 0), увеличен лимит строк для заголовков, чтобы домен не обрезался, убраны остаточные HTML-теги вроде <nobr> и HTML-сущности.\n\n• Экспорт/импорт закладок и поиск дубликатов: нормализация URL, восстановление иерархии корневых папок, сохранение пустых папок и многопоточная подгрузка иконок с проверкой формата.\n\n• Приведены к единому стилю One UI 8 все тумблеры и ползунки, исправлено отображение цветных подписей в английской локали.\n\n• Переработан хаб SBrowserX: разделы «Отладка и логи», «Подсветка новых настроек» и «Перезапустить браузер» логично выстроены друг за другом, а ссылки на GitHub и Telegram перенесены на экран «О SBrowserX». Ссылки GitHub и Morphe теперь открываются в Custom Tab, а Telegram сразу в приложении.\n\n• Обновлена работа «Стороннего загрузчика файлов»: вместо старого переключателя для картинок появился параметр «Минимальный размер для менеджера» (по умолчанию от 1 МБ, файлы меньшего размера качаются самим браузером). Можно выбрать готовый пресет, задать свой порог или выставить 0, чтобы передавать вообще все файлы. Если размер файла неизвестен, картинки остаются в браузере, а остальные файлы уходят в выбранный менеджер ещё до показа диалога «Сохранить как».\n\n• Полностью переработано окно предупреждения о новых патчах: корректный ручной вызов проверки, отсутствие гонки с окном «Что нового», закрытие по тапу вне карточки, учет цвета Material You и автопроверка каждые 4 часа вместо 6.\n\n• Оптимизирована работа WebAPK: больше не запрашивает повторно подпись с серверов Google/Samsung, не вылетает и работает стабильно. Подчищены остаточные фоновые сервисы и телеметрия.\n\n• Изменена логика работы функции «Подсветка новых настроек»: теперь все новые, изменённые и исправленные пункты подсвечиваются бирюзовой точкой на главном экране, в подразделах и внутри настроек в течение заданного количества дней. Подсветка больше не сбрасывается случайно, а убрать её вручную можно кнопкой «Отметить все».",
                "От автора",
                "Проект разрабатывается и поддерживается полностью бесплатно, своими силами и в свободное время. Буду очень благодарен за понимание и терпение, если на исправления или новые идеи уходит чуть больше времени.\n\nЕсли вы нашли ошибку или хотите предложить новую функцию, лучше всего писать в Issues на GitHub: в соцсетях и чатах приходит слишком много уведомлений, поэтому там легко что-то упустить. Спасибо, что пользуетесь SBrowserX и помогаете делать его лучше! 😊",
                "Спасибо, всё понятно",
                "↓ Пролистайте список до конца",
                "Закрытые issues",
                "• #73: поиск по настройкам.\n\n• #66: настройка поисковой системы.\n\n• #71: акцент Material You.\n\n• #70: фикс стартовой страницы после выхода из альбомной ориентации.",
            };
            case "uk": return new String[] {
                "Що нового в SBrowserX",
                "Головне",
                "Редизайн налаштувань браузера, базу Samsung Internet оновлено до 31.0.2.62 (arm64-v8a), доопрацьовано закладки зі швидкими діями, додано акцент Material You та оптимізовано роботу WebAPK.",
                "Нові функції",
                "• Акцент Material You в окремому блоці налаштувань: системна палітра шпалер (Android 12+) підхоплюється в налаштуваннях, меню додаткових опцій, іконках нижньої панелі та діалозі оновлень.\n\n• Масштабна реорганізація і редизайн налаштувань: хаб SBrowserX розвантажено, усі опції рознесено по своїх підрозділах, а в хабі залишилися лише специфічні налаштування.\n\n• Нативний екран «Про SBrowserX» у стилі One UI: жива перевірка оновлень на GitHub, картка з версією та назвою пакета (копіювання по тапу), швидкі посилання на GitHub, Telegram і Morphe.\n\n• Явна кнопка ⋮ праворуч у кожному рядку закладок і папок: копіювання посилання, додавання на стартову SBrowserX, відкриття в новій або секретній вкладці, суцільна заливка кольору папки (8 відтінків One UI) і відкриття всієї папки у нових вкладках. У режимі редагування і сортування кнопка ховається автоматично.\n\n• Новий екран налаштування пошукової системи з китайської (CHC) версії браузера з нативним перемикачем One UI.\n\n• Окремі вікна «Що нового у v1.6.3» та «Історія версій» унизу головного екрана налаштувань з автоматичним підвантаженням скріншотів та анімацій минулих релізів (із зумом і очищенням пам'яті при згортанні).\n\n• Вбудовані повзунки розмиття і прозорості з живим відображенням відсотків прямо всередині екранів налаштувань.",
                "Покращення та виправлення",
                "• Покращено підвантаження іконок сайтів на стартовій сторінці SBrowserX: нативний метод (Google як резерв), локальне підвищення чіткості та оновлена підкладка у стилі One UI.\n\n• Оптимізовано роботу клавіатури в браузері: усунуто лаги та зависання при відкритті й закритті.\n\n• Повністю перероблено пошук по налаштуваннях і кнопку-лупу в шапці: швидкий індекс усіх налаштувань (включно з Material You) на всіх 20 мовах.\n\n• Замість іконки зі стрілкою у правому верхньому кутку тепер з'являється вікно з пропозицією перезапустити браузер після змін.\n\n• Закладки: реальна кількість елементів у папках замість 0, збільшено ліміт рядків для заголовків, прибрано зайві HTML-теги на кшталт <nobr>.\n\n• Експорт/імпорт закладок і пошук дублікатів: нормалізація URL, відновлення ієрархії кореневих папок, збереження порожніх папок і багатопотокове завантаження іконок.\n\n• Єдиний стиль One UI 8 для всіх перемикачів і повзунків, виправлено кольорові підписи в англійській локалі.\n\n• Перероблено хаб SBrowserX: розділи «Налагодження та логи», «Підсвічування нових налаштувань» і «Перезапустити браузер» вибудувано послідовно, а посилання на GitHub і Telegram перенесено на екран «Про SBrowserX». GitHub і Morphe відкриваються в Custom Tab, Telegram одразу в додатку.\n\n• Оновлено роботу «Стороннього завантажувача файлів»: замість перемикача для картинок з'явився параметр «Мінімальний розмір для менеджера» (за замовчуванням від 1 МБ, менші файли качає сам браузер). Можна обрати пресет, вказати свій поріг або поставити 0 для передачі всіх файлів. Якщо розмір невідомий, зображення лишаються в браузері, а інші файли передаються менеджеру ще до діалогу «Зберегти як».\n\n• Перероблено вікно попередження про нові патчі: ручна перевірка, захист від гонки з «Що нового», закриття тапом поза карткою, підтримка Material You та перевірка кожні 4 години замість 6.\n\n• Оптимізовано WebAPK: без повторного запиту підпису, без вильотів. Очищено залишкові фонові сервіси та телеметрію.\n\n• Змінено логіку функції «Підсвічування нових налаштувань»: тепер усі нові, змінені та виправлені пункти підсвічуються бірюзовою точкою на головному екрані, у підрозділах і всередині налаштувань протягом заданої кількості днів. Підсвічування більше не скидається випадково, а прибрати його вручну можна кнопкою «Позначити все».",
                "Від автора",
                "Проєкт розробляється та підтримується повністю безкоштовно, власними силами й у вільний час. Буду дуже вдячний за розуміння і терпіння, якщо на виправлення чи нові ідеї йде трохи більше часу.\n\nЯкщо ви знайшли помилку або хочете запропонувати нову функцію, найкраще писати в Issues на GitHub: у соцмережах і чатах занадто багато сповіщень, тому там легко щось пропустити. Дякую, що користуєтеся SBrowserX і допомагаєте робити його кращим! 😊",
                "Дякую, все зрозуміло",
                "↓ Прогорніть список до кінця",
                "Закриті issues",
                "• #73: пошук по налаштуваннях.\n\n• #66: налаштування пошукової системи.\n\n• #71: акцент Material You.\n\n• #70: фікс стартової сторінки після виходу з альбомної орієнтації.",
            };
            case "es": return new String[] {
                "Novedades en SBrowserX",
                "Lo principal",
                "Rediseño de ajustes, base Samsung Internet actualizada a 31.0.2.62 (arm64-v8a), marcadores mejorados con acciones rápidas, acento Material You y optimización de WebAPK.",
                "Nuevas funciones",
                "• Acento Material You (Android 12+) en ajustes, menú, iconos de la barra inferior y diálogos de actualización.\n\n• Reorganización completa de ajustes y nueva pantalla nativa \"Acerca de SBrowserX\" con comprobación de actualizaciones en GitHub, copia de versión/paquete y enlaces rápidos.\n\n• Botón ⋮ en marcadores y carpetas: copiar enlace, añadir a la página de inicio, abrir en pestaña nueva o secreta, colores sólidos One UI y abrir toda la carpeta.\n\n• Pantalla de buscadores CHC, controles de desenfoque/opacidad integrados con porcentaje en vivo y separación de \"Novedades\" e \"Historial de versiones\".",
                "Mejoras y correcciones",
                "• Nuevo buscador de ajustes indexado en 20 idiomas (incluyendo Material You) y diálogo de reinicio tras los cambios.\n\n• Gestor de descargas externo: se reemplazó el interruptor de imágenes por \"Tamaño mínimo para el gestor\" (1 MB por defecto, ajustes rápidos, valor propio o 0 para todo).\n\n• Corrección del destello blanco al iniciar en modo oscuro, mejoras de teclado, iconos de la página de inicio, WebAPK, importación/exportación de marcadores y aviso de nuevos parches cada 4 horas.\n\n• Nueva lógica de resaltado con puntos turquesa para ajustes nuevos y actualizados.",
                "Del autor",
                "Este proyecto se desarrolla y mantiene de forma totalmente gratuita, por mi cuenta y en mi tiempo libre. Agradezco mucho tu comprensión y paciencia cuando las correcciones o nuevas ideas tardan un poco más.\n\nSi encuentras un error o quieres sugerir una función, GitHub Issues es el mejor lugar. ¡Gracias por usar SBrowserX y ayudar a mejorarlo! 😊",
                "Entendido, gracias",
                "↓ Desplázate hasta el final",
                "Issues cerrados",
                "• #73: búsqueda de ajustes.\n\n• #66: configuración de buscador.\n\n• #71: acento Material You.\n\n• #70: corrección de la página de inicio tras salir del modo horizontal.",
            };
            case "pt": return new String[] {
                "Novidades no SBrowserX",
                "Destaques",
                "Redesign das configurações, base Samsung Internet atualizada para 31.0.2.62 (arm64-v8a), favoritos aprimorados com ações rápidas, destaque Material You e WebAPK otimizado.",
                "Novos recursos",
                "• Destaque Material You (Android 12+) nas configurações, menus, ícones da barra inferior e diálogos de atualização.\n\n• Reorganização das configurações e nova tela nativa \"Sobre o SBrowserX\" com verificação de atualizações no GitHub, cópia rápida de versão/pacote e links úteis.\n\n• Botão ⋮ em favoritos e pastas: copiar link, adicionar à página inicial, abrir em nova aba ou secreta, cores sólidas One UI e abrir toda a pasta.\n\n• Tela de mecanismos de busca CHC, controles de desfoque/opacidade com porcentagem ao vivo e separação de \"Novidades\" e \"Histórico de versões\".",
                "Melhorias e correções",
                "• Nova busca nas configurações indexada em 20 idiomas e diálogo de reinício após alterações.\n\n• Gerenciador de downloads externo: substituído o botão de imagens por \"Tamanho mínimo para o gerenciador\" (padrão 1 MB, pré-definições, valor próprio ou 0 para tudo).\n\n• Correção do clarão branco ao abrir no modo escuro, melhorias no teclado, ícones da página inicial, WebAPK, exportação/importação de favoritos e aviso de novos patches a cada 4 horas.\n\n• Nova lógica de destaque com pontos turquesa para ajustes novos e alterados.",
                "Do autor",
                "Este projeto é desenvolvido e mantido de forma totalmente gratuita, por conta própria e no meu tempo livre. Agradeço muito sua compreensão e paciência quando correções ou novas ideias levam um pouco mais de tempo.\n\nSe encontrar um erro ou quiser sugerir um recurso, o GitHub Issues é o melhor lugar. Obrigado por usar o SBrowserX e ajudar a melhorá-lo! 😊",
                "Entendi, obrigado",
                "↓ Role até o final",
                "Issues fechados",
                "• #73: busca nas configurações.\n\n• #66: configuração de mecanismo de busca.\n\n• #71: destaque Material You.\n\n• #70: correção da página inicial após sair do modo paisagem.",
            };
            case "de": return new String[] {
                "Neu in SBrowserX",
                "Highlights",
                "Überarbeitete Einstellungen, Samsung Internet Basis auf 31.0.2.62 (arm64-v8a) aktualisiert, Lesezeichen mit Schnellaktionen, Material You Akzent und optimiertes WebAPK.",
                "Neue Funktionen",
                "• Material You Akzentfarben (Android 12+) in Einstellungen, Menüs, Symbolen der unteren Leiste und Update-Dialogen.\n\n• Neue Struktur der Einstellungen und nativer One UI Bildschirm \"Über SBrowserX\" mit GitHub-Update-Prüfung, kopierbarer Versionskarte und Direktlinks.\n\n• Menü-Taste ⋮ bei Lesezeichen und Ordnern: Link kopieren, zur Startseite hinzufügen, in neuem oder Geheim-Tab öffnen, One UI Ordnerfarben und ganzen Ordner öffnen.\n\n• CHC-Suchmaschinen-Bildschirm, integrierte Weichzeichner-/Transparenzregler mit Live-Prozenten sowie getrennte Einträge \"Was ist neu\" und \"Versionsverlauf\".",
                "Verbesserungen & Korrekturen",
                "• Komplett neue Einstellungssuche in 20 Sprachen und Neustart-Dialog nach Änderungen.\n\n• Externer Download-Manager: Bild-Schalter ersetzt durch \"Mindestgröße für Download-Manager\" (Standard 1 MB, Presets, eigener Wert oder 0 für alle Dateien).\n\n• Weißes Aufblitzen beim Start im dunklen Modus behoben, Tastatur-Verzögerungen reduziert, Startseiten-Icons, WebAPK, Lesezeichen-Import/Export und 4-Stunden-Patchprüfung verbessert.\n\n• Neue türkise Punkt-Markierung für neue und geänderte Einstellungen.",
                "Vom Autor",
                "Dieses Projekt wird komplett kostenlos, allein und in meiner Freizeit entwickelt und gepflegt. Vielen Dank für euer Verständnis und eure Geduld, wenn Korrekturen oder neue Ideen etwas länger dauern.\n\nWenn du einen Fehler findest oder eine Funktion vorschlagen möchtest, ist GitHub Issues der beste Ort. Danke, dass du SBrowserX nutzt und besser machst! 😊",
                "Verstanden, danke",
                "↓ Bis nach unten scrollen",
                "Geschlossene issues",
                "• #73: Einstellungssuche.\n\n• #66: Suchmaschinen-Konfiguration.\n\n• #71: Material You Akzentfarben.\n\n• #70: Startseiten-Fix nach Verlassen des Querformats.",
            };
            case "fr": return new String[] {
                "Nouveautés de SBrowserX",
                "Points forts",
                "Refonte des paramètres, base Samsung Internet mise à jour en 31.0.2.62 (arm64-v8a), favoris améliorés avec actions rapides, accent Material You et WebAPK optimisé.",
                "Nouvelles fonctionnalités",
                "• Accent Material You (Android 12+) dans les paramètres, menus, icônes de la barre inférieure et dialogues de mise à jour.\n\n• Réorganisation complète des paramètres et nouvel écran natif \"À propos de SBrowserX\" avec vérification des mises à jour GitHub, copie rapide des infos et liens directs.\n\n• Bouton ⋮ sur chaque favori et dossier : copier le lien, ajouter à la page d'accueil, ouvrir dans un onglet nouveau ou secret, couleurs de dossier One UI et ouvrir tout le dossier.\n\n• Écran des moteurs de recherche CHC, curseurs de flou/transparence intégrés avec pourcentage en direct et séparation \"Nouveautés\" / \"Historique des versions\".",
                "Améliorations et correctifs",
                "• Nouvelle recherche dans les paramètres indexée en 20 langues et dialogue de redémarrage après modification.\n\n• Gestionnaire de téléchargement externe : interrupteur d'images remplacé par \"Taille minimale pour le gestionnaire\" (1 Mo par défaut, préréglages, valeur perso ou 0 pour tout).\n\n• Flash blanc au démarrage en mode sombre corrigé, clavier plus fluide, icônes de la page d'accueil, WebAPK, import/export de favoris et vérification des correctifs toutes les 4 heures.\n\n• Nouvelle logique des points turquoise pour les paramètres nouveaux et modifiés.",
                "De l'auteur",
                "Ce projet est développé et maintenu entièrement gratuitement, seul et sur mon temps libre. Merci beaucoup pour votre compréhension et votre patience si les correctifs ou nouvelles idées prennent un peu plus de temps.\n\nSi vous trouvez un bug ou souhaitez suggérer une fonction, GitHub Issues est le meilleur endroit. Merci d'utiliser SBrowserX ! 😊",
                "Compris, merci",
                "↓ Faites défiler jusqu'en bas",
                "Issues fermés",
                "• #73 : recherche dans les paramètres.\n\n• #66 : configuration du moteur de recherche.\n\n• #71 : accent Material You.\n\n• #70 : correctif de la page d'accueil après le mode paysage.",
            };
            case "it": return new String[] {
                "Novità in SBrowserX",
                "In evidenza",
                "Impostazioni ridisegnate, base Samsung Internet aggiornata a 31.0.2.62 (arm64-v8a), segnalibri migliorati con azioni rapide, accento Material You e WebAPK ottimizzato.",
                "Nuove funzioni",
                "• Accento Material You (Android 12+) in impostazioni, menu, icone della barra inferiore e finestre di aggiornamento.\n\n• Riorganizzazione delle impostazioni e nuova schermata nativa \"Info su SBrowserX\" con controllo aggiornamenti GitHub, copia rapida versione/pacchetto e link rapidi.\n\n• Pulsante ⋮ su segnalibri e cartelle: copia link, aggiungi alla pagina iniziale, apri in nuova scheda o segreta, colori solidi One UI e apri tutta la cartella.\n\n• Schermata motori di ricerca CHC, cursori di sfocatura/trasparenza integrati con percentuale live e voci separate \"Novità\" e \"Cronologia versioni\".",
                "Miglioramenti e correzioni",
                "• Ricerca impostazioni completamente rifatta in 20 lingue e finestra di riavvio dopo le modifiche.\n\n• Download manager esterno: opzione immagini sostituita da \"Dimensione minima per il manager\" (1 MB predefinito, preset, valore personalizzato o 0 per tutto).\n\n• Corretto il flash bianco all'avvio in modalità scura, tastiera più fluida, icone pagina iniziale, WebAPK, import/export segnalibri e controllo patch ogni 4 ore.\n\n• Nuova logica dei punti turchesi per impostazioni nuove e aggiornate.",
                "Dall'autore",
                "Questo progetto è sviluppato e mantenuto gratuitamente, da solo e nel mio tempo libero. Apprezzo molto la vostra comprensione e pazienza quando correzioni o nuove idee richiedono un po' più di tempo.\n\nPer segnalare bug o proporre funzioni, GitHub Issues è il posto migliore. Grazie per usare SBrowserX! 😊",
                "Ho capito, grazie",
                "↓ Scorri fino in fondo",
                "Issues chiusi",
                "• #73: ricerca impostazioni.\n\n• #66: configurazione motore di ricerca.\n\n• #71: accento Material You.\n\n• #70: fix pagina iniziale dopo uscita da orizzontale.",
            };
            case "pl": return new String[] {
                "Co nowego w SBrowserX",
                "Najważniejsze",
                "Przeprojektowane ustawienia, baza Samsung Internet zaktualizowana do 31.0.2.62 (arm64-v8a), ulepszone zakładki z szybkimi akcjami, akcent Material You i optymalizacja WebAPK.",
                "Nowe funkcje",
                "• Akcent Material You (Android 12+) w ustawieniach, menu, ikonach dolnego paska i oknie aktualizacji.\n\n• Przeorganizowane ustawienia i nowy natywny ekran \"O SBrowserX\" ze sprawdzaniem aktualizacji na GitHubie, kopiowaniem wersji/pakietu i szybkimi linkami.\n\n• Przycisk ⋮ przy zakładkach i folderach: kopiowanie linku, dodanie do strony startowej, otwarcie w nowej/tajnej karcie, kolory folderów One UI i otwarcie całego folderu.\n\n• Ekran wyszukiwarek CHC, wbudowane suwaki rozmycia i przezroczystości z procentami na żywo oraz osobne pozycje \"Co nowego\" i \"Historia wersji\".",
                "Ulepszenia i poprawki",
                "• Nowa wyszukiwarka ustawień w 20 językach oraz okno restartu po wprowadzeniu zmian.\n\n• Zewnętrzny menedżer pobierania: zamiast przełącznika obrazów wprowadzono \"Minimalny rozmiar dla menedżera\" (domyślnie 1 MB, gotowe progi, własna wartość lub 0 dla wszystkiego).\n\n• Usunięto biały błysk przy starcie w trybie ciemnym, przyspieszono klawiaturę, poprawiono ikony startowej, WebAPK, import/eksport zakładek i sprawdzanie poprawek co 4 godziny.\n\n• Nowa logika turkusowych kropek dla nowych i zmienionych ustawień.",
                "Od autora",
                "Ten projekt tworzę i rozwijam całkowicie za darmo, samodzielnie i w wolnym czasie. Bardzo dziękuję za wyrozumiałość i cierpliwość, gdy poprawki lub nowe pomysły zajmują trochę więcej czasu.\n\nJeśli znajdziesz błąd lub masz pomysł na nową funkcję, najlepiej napisać w GitHub Issues. Dziękuję za korzystanie z SBrowserX! 😊",
                "Rozumiem, dzięki",
                "↓ Przewiń na sam dół",
                "Zamknięte issues",
                "• #73: wyszukiwarka ustawień.\n\n• #66: konfiguracja wyszukiwarki.\n\n• #71: akcent Material You.\n\n• #70: poprawka strony startowej po wyjściu z trybu poziomego.",
            };
            case "tr": return new String[] {
                "SBrowserX Yenilikler",
                "Öne çıkanlar",
                "Yeniden tasarlanan ayarlar, 31.0.2.62 (arm64-v8a) tabanına güncellenen Samsung Internet, hızlı eylemli yer imleri, Material You vurgusu ve WebAPK optimizasyonu.",
                "Yeni özellikler",
                "• Material You dinamik vurgu rengi (Android 12+): ayarlar, menüler, alt çubuk simgeleri ve güncelleme penceresinde.\n\n• Sadeleştirilen ayarlar ve GitHub güncelleme kontrolü, kopyalanabilir sürüm/paket kartı ve hızlı bağlantılar içeren yeni \"SBrowserX Hakkında\" ekranı.\n\n• Yer imleri ve klasörlerde ⋮ menü düğmesi: bağlantı kopyalama, Başlangıç Sayfasına ekleme, yeni/gizli sekmede açma, One UI klasör renkleri ve tüm klasörü açma.\n\n• CHC arama motoru ayar ekranı, canlı yüzdeli bulanıklık/şeffaflık kaydırıcıları ve ayrı \"Yenilikler\" / \"Sürüm geçmişi\" menüleri.",
                "İyileştirmeler ve düzeltmeler",
                "• 20 dilde indekslenen yeni ayar araması ve değişiklik sonrası yeniden başlatma penceresi.\n\n• Harici indirme yöneticisi: görsel anahtarı yerine \"Yönetici için minimum boyut\" (varsayılan 1 MB, hazır değerler, özel eşik veya tümü için 0).\n\n• Karanlık mod açılışındaki beyaz parlama giderildi, klavye akıcılığı, başlangıç simgeleri, WebAPK, yer imi yedekleme ve 4 saatlik yama kontrolü iyileştirildi.\n\n• Yeni ve değiştirilen ayarlar için güncellenen turkuaz nokta vurgusu.",
                "Geliştiriciden",
                "Bu proje tamamen ücretsiz olarak, tek başıma ve boş zamanlarımda geliştiriliyor. Düzeltmeler veya yeni fikirler biraz zaman aldığında gösterdiğiniz anlayış ve sabır için çok teşekkür ederim.\n\nHata bildirimi veya özellik önerisi için en iyi yer GitHub Issues. SBrowserX kullandığınız için teşekkürler! 😊",
                "Anladım, teşekkürler",
                "↓ En aşağı kaydırın",
                "Kapatılan issues",
                "• #73: ayar araması.\n\n• #66: arama motoru yapılandırması.\n\n• #71: Material You vurgu renkleri.\n\n• #70: yatay moddan çıkış sonrası başlangıç sayfası düzeltmesi.",
            };
            case "ar": return new String[] {
                "الجديد في SBrowserX",
                "أبرز الميزات",
                "إعادة تصميم الإعدادات، تحديث قاعدة Samsung Internet إلى 31.0.2.62 (arm64-v8a)، ترقية الإشارات المرجعية بإجراءات سريعة، ألوان Material You، وتحسين WebAPK.",
                "ميزات جديدة",
                "• ألوان Material You الديناميكية (Android 12+) في الإعدادات والقوائم وأيقونات الشريط السفلي ونوافذ التحديث.\n\n• إعادة تنظيم الإعدادات وشاشة أصلية جديدة \"حول SBrowserX\" مع فحص تحديثات GitHub ونسخ معلومات الإصدار والحزمة.\n\n• زر ⋮ بجانب الإشارات والمجلدات: نسخ الرابط، إضافة إلى صفحة البداية، فتح في تبويب جديد أو سري، ألوان مجلدات One UI، وفتح المجلد بالكامل.\n\n• شاشة محركات البحث CHC، أشرطة ضبابية وشفافية مدمجة مع النسبة المباشرة، وفصل \"ما الجديد\" عن \"سجل الإصدارات\".",
                "تحسينات وإصلاحات",
                "• بحث إعدادات معاد تصميمه بالكامل بـ 20 لغة ونافذة إعادة تشغيل بعد التغييرات.\n\n• مدير التنزيل الخارجي: استبدال خيار الصور بخيار \"الحد الأدنى لحجم الملف للمدير\" (الافتراضي 1 ميجابايت، أو قيمة مخصصة، أو 0 للكل).\n\n• إصلاح الوميض الأبيض عند التشغيل بالوضع الداكن، تحسين سرعة لوحة المفاتيح وأيقونات البداية وWebAPK واستيراد/تصدير الإشارات وفحص التحديثات كل 4 ساعات.\n\n• تحديث منطق النقاط الفيروزية لتمييز الإعدادات الجديدة والمحدثة.",
                "من المطور",
                "يتم تطوير هذا المشروع وصيانته مجانًا بالكامل، بمفردي وفي وقت فراغي. أقدّر تفهمكم وصبركم عندما تستغرق الإصلاحات أو الأفكار الجديدة وقتًا أطول قليلاً.\n\nللإبلاغ عن الأخطاء أو اقتراح ميزات، فإن GitHub Issues هو أفضل مكان. شكرًا لاستخدامكم SBrowserX! 😊",
                "حسنًا، شكرًا",
                "↓ مرر إلى الأسفل",
                "issues المغلقة",
                "• #73: بحث الإعدادات.\n\n• #66: إعدادات محرك البحث.\n\n• #71: ألوان Material You.\n\n• #70: إصلاح صفحة البداية بعد الخروج من الوضع الأفقي.",
            };
            case "fa": return new String[] {
                "تغییرات جدید در SBrowserX",
                "نکات اصلی",
                "بازطراحی تنظیمات، به‌روزرسانی پایه Samsung Internet به 31.0.2.62 (arm64-v8a)، ارتقای نشانک‌ها با اقدامات سریع، رنگ تأکیدی Material You و بهینه‌سازی WebAPK.",
                "قابلیت‌های جدید",
                "• رنگ تأکیدی پویای Material You (Android 12+) در تنظیمات، منوها، آیکون‌های نوار پایین و پنجره‌های به‌روزرسانی.\n\n• سازماندهی مجدد تنظیمات و صفحه جدید \"درباره SBrowserX\" با بررسی به‌روزرسانی GitHub و کپی سریع نسخه/بسته.\n\n• دکمه ⋮ در نشانک‌ها و پوشه‌ها: کپی لینک، افزودن به صفحه شروع، باز کردن در تب جدید یا مخفی، رنگ‌های One UI و باز کردن کل پوشه.\n\n• صفحه موتور جستجوی CHC، نوارهای مات‌شدن و شفافیت با درصد زنده و جداسازی \"تازه‌ها\" و \"تاریخچه نسخه‌ها\".",
                "بهبودها و رفع اشکالات",
                "• جستجوی کاملاً جدید تنظیمات به ۲۰ زبان و پنجره پیشنهاد راه‌اندازی مجدد پس از تغییرات.\n\n• دانلود منیجر خارجی: جایگزینی گزینه تصاویر با \"حداقل حجم برای دانلود منیجر\" (پیش‌فرض ۱ مگابایت، مقدار دلخواه یا ۰ برای همه).\n\n• رفع چشمک سفید در حالت تاریک هنگام اجرا، روان‌تر شدن کیبورد، بهبود آیکون‌های صفحه شروع، WebAPK و بررسی پچ‌ها هر ۴ ساعت.\n\n• به‌روزرسانی منطق نقطه‌های فیروزه‌ای برای تنظیمات جدید و تغییر یافته.",
                "از طرف سازنده",
                "این پروژه کاملاً رایگان، به صورت انفرادی و در اوقات فراغت من توسعه و نگهداری می‌شود. از صبر و درک شما برای رفع اشکالات و پیاده‌سازی ایده‌های جدید سپاسگزارم.\n\nبرای گزارش باگ یا پیشنهاد ویژگی، GitHub Issues بهترین مکان است. از استفاده از SBrowserX متشکرم! 😊",
                "متوجه شدم، ممنون",
                "↓ تا انتها اسکرول کنید",
                "issues بسته شده",
                "• #73: جستجوی تنظیمات.\n\n• #66: پیکربندی موتور جستجو.\n\n• #71: رنگ تأکیدی Material You.\n\n• #70: رفع مشکل صفحه شروع پس از خروج از حالت افقی.",
            };
            case "hi": return new String[] {
                "SBrowserX में नया क्या है",
                "मुख्य आकर्षण",
                "सेटिंग्स का नया डिज़ाइन, Samsung Internet बेस 31.0.2.62 (arm64-v8a) पर अपडेट, त्वरित एक्शन वाले बुकमार्क, Material You एक्सेंट और बेहतर WebAPK।",
                "नई सुविधाएँ",
                "• Material You डायनामिक एक्सेंट (Android 12+): सेटिंग्स, मेन्यू, निचले बार के आइकन और अपडेट डायलॉग में।\n\n• बेहतर सेटिंग्स लेआउट और नया \"SBrowserX के बारे में\" One UI स्क्रीन (GitHub अपडेट जांच, कॉपी करने योग्य वर्ज़न कार्ड और लिंक)।\n\n• बुकमार्क और फ़ोल्डर में ⋮ बटन: लिंक कॉपी, स्टार्ट पेज पर जोड़ें, नए/सीक्रेट टैब में खोलें, One UI फ़ोल्डर रंग और पूरा फ़ोल्डर खोलें।\n\n• CHC सर्च इंजन स्क्रीन, लाइव प्रतिशत के साथ इनलाइन ब्लर/पारदर्शिता स्लाइडर और अलग \"नया क्या है\" / \"संस्करण इतिहास\"।",
                "सुधार और बग फ़िक्स",
                "• 20 भाषाओं में नई सेटिंग्स खोज और बदलाव के बाद रीस्टार्ट प्रॉम्प्ट डायलॉग।\n\n• बाहरी डाउनलोड मैनेजर: इमेज टॉगल की जगह \"मैनेजर के लिए न्यूनतम आकार\" (डिफ़ॉल्ट 1 MB, कस्टम मान या सभी के लिए 0)।\n\n• डार्क मोड स्टार्टअप पर सफ़ेद फ्लैश ठीक किया गया, कीबोर्ड स्मूथनेस, स्टार्ट पेज आइकन, WebAPK और 4 घंटे की पैच जांच बेहतर हुई।\n\n• नई और बदली गई सेटिंग्स के लिए फिरोज़ी बिंदु हाइलाइट लॉजिक अपडेट।",
                "डेवलपर की ओर से",
                "यह प्रोजेक्ट पूरी तरह मुफ़्त, अकेले और मेरे खाली समय में विकसित किया जाता है। सुधारों या नए विचारों में थोड़ा समय लगने पर आपके धैर्य के लिए धन्यवाद।\n\nबग या सुझाव के लिए GitHub Issues सबसे अच्छी जगह है। SBrowserX उपयोग करने के लिए धन्यवाद! 😊",
                "समझ गया, धन्यवाद",
                "↓ नीचे तक स्क्रॉल करें",
                "बंद issues",
                "• #73: सेटिंग्स खोज।\n\n• #66: सर्च इंजन सेटिंग।\n\n• #71: Material You एक्सेंट।\n\n• #70: लैंडस्केप मोड के बाद स्टार्ट पेज फ़िक्स।",
            };
            case "zh": return new String[] {
                "SBrowserX 更新内容",
                "主要亮点",
                "设置界面全面改版，Samsung Internet 底座升级至 31.0.2.62 (arm64-v8a)，书签新增快捷操作，加入 Material You 动态取色并优化 WebAPK。",
                "新功能",
                "• Material You 动态主题色（Android 12+），支持设置、菜单、底栏图标及更新弹窗。\n\n• 设置结构重构，新增原生 One UI \"关于 SBrowserX\" 页面（支持 GitHub 检查更新、一键复制版本/包名及快捷链接）。\n\n• 书签与文件夹行右侧新增 ⋮ 菜单：复制链接、添加到起始页、新标签/私密标签打开、One UI 文件夹纯色及打开整个文件夹。\n\n• 引入 CHC 搜索引擎设置页，内联模糊与透明度滑块（实时百分比），拆分\"更新内容\"与\"版本历史\"。",
                "改进与修复",
                "• 重构 20 种语言的设置搜索，修改设置后改为弹出重启提示框。\n\n• 外部下载器：将原图片开关替换为\"交给下载器的最小文件大小\"（默认 1 MB，可预设、自定义或设 0 全部转交）。\n\n• 修复深色模式冷启动白屏闪烁，优化键盘流畅度、起始页图标、WebAPK 及 4 小时补丁检测。\n\n• 优化新设置与修改项的青色圆点提示逻辑。",
                "开发者的话",
                "本项目完全免费，由我利用业余时间独立开发和维护。感谢大家在修复或新功能开发期间的理解与耐心。\n\n如果遇到问题或有功能建议，欢迎在 GitHub Issues 反馈。感谢使用 SBrowserX！😊",
                "知道了，谢谢",
                "↓ 请滚动到底部",
                "已关闭的 issues",
                "• #73：设置搜索。\n\n• #66：搜索引擎配置。\n\n• #71：Material You 主题色。\n\n• #70：修复退出横屏后的起始页问题。",
            };
            case "ja": return new String[] {
                "SBrowserX の新機能",
                "主な変更点",
                "設定画面のリデザイン、Samsung Internet ベースを 31.0.2.62 (arm64-v8a) に更新、ブックマークのクイック操作強化、Material You アクセント追加、WebAPK 最適化。",
                "新機能",
                "• Material You ダイナミックアクセント（Android 12+）を設定・メニュー・下部バー・更新ダイアログに適用。\n\n• 設定を再構成し、GitHub 更新確認・バージョン情報コピー・各種リンクを備えたネイティブ One UI「SBrowserX について」画面を追加。\n\n• ブックマークとフォルダに ⋮ ボタンを追加：リンクコピー、スタートページ追加、新規/シークレットタブ、One UI フォルダ色、フォルダ一括起動。\n\n• CHC 検索エンジン設定画面、リアルタイム％表示のぼかし/透明度スライダー、「新機能」と「バージョン履歴」の分離。",
                "改善と修正",
                "• 20言語対応の新しい設定検索と、設定変更後の再起動確認ダイアログを実装。\n\n• 外部ダウンローダー：画像トグルを「ダウンローダーに渡す最小サイズ」（既定 1 MB、カスタム値、0 ですべて）に変更。\n\n• ダークモード起動時の白いフラッシュを修正。キーボード動作、アイコン読込、WebAPK、4時間ごとのパッチ確認を改善。\n\n• 新規・変更項目のターコイズドット表示ロジックを更新。",
                "作者より",
                "このプロジェクトは完全に無料で、個人で空いた時間に開発・保守しています。修正や新機能にお時間をいただく際のご理解とご協力に感謝します。\n\n不具合や要望は GitHub Issues へお寄せください。SBrowserX を使っていただきありがとうございます！😊",
                "わかりました",
                "↓ 下までスクロールしてください",
                "解決済み issues",
                "• #73：設定検索。\n\n• #66：検索エンジン設定。\n\n• #71：Material You アクセント。\n\n• #70：横画面解除後のスタートページ修正。",
            };
            case "ko": return new String[] {
                "SBrowserX 새로운 기능",
                "주요 내용",
                "설정 화면 전면 개편, Samsung Internet 기반 31.0.2.62 (arm64-v8a) 업데이트, 북마크 빠른 작업 추가, Material You 강조 색상 및 WebAPK 최적화.",
                "새 기능",
                "• Material You 동적 강조 색상(Android 12+): 설정, 메뉴, 하단 바 아이콘, 업데이트 창에 적용.\n\n• 설정 구조 개편 및 네이티브 One UI 'SBrowserX 정보' 화면 추가(GitHub 업데이트 확인, 버전/패키지 복사, 바로가기 링크).\n\n• 북마크 및 폴더 행에 ⋮ 메뉴 버튼 추가: 링크 복사, 시작 페이지 추가, 새 탭/비밀 탭 열기, One UI 폴더 색상, 폴더 전체 열기.\n\n• CHC 검색 엔진 설정 화면, 실시간 % 표시 블러/투명도 슬라이더, '새로운 기능'과 '버전 기록' 분리.",
                "개선 및 수정",
                "• 20개 언어 지원 새 설정 검색과 변경 후 재시작 안내 대화상자 도입.\n\n• 외부 다운로더: 이미지 토글을 '다운로더 최소 파일 크기'(기본 1MB, 사용자 지정, 전체 0)로 교체.\n\n• 다크 모드 실행 시 흰색 깜빡임 수정, 키보드 반응성, 시작 페이지 아이콘, WebAPK 및 4시간 패치 확인 개선.\n\n• 신규 및 변경 항목의 청록색 점 표시 로직 개편.",
                "개발자 한마디",
                "이 프로젝트는 완전히 무료로, 혼자서 여가 시간에 개발하고 유지보수하고 있습니다. 수정이나 새 아이디어에 시간이 조금 더 걸릴 때 너그럽게 이해해 주셔서 감사합니다.\n\n버그나 기능 제안은 GitHub Issues에 남겨 주세요. SBrowserX를 이용해 주셔서 감사합니다! 😊",
                "알겠습니다",
                "↓ 끝까지 스크롤하세요",
                "해결된 issues",
                "• #73: 설정 검색.\n\n• #66: 검색 엔진 설정.\n\n• #71: Material You 강조 색상.\n\n• #70: 가로 모드 종료 후 시작 페이지 수정.",
            };
            case "id": return new String[] {
                "Yang baru di SBrowserX",
                "Sorotan",
                "Desain ulang pengaturan, basis Samsung Internet diperbarui ke 31.0.2.62 (arm64-v8a), bookmark dengan aksi cepat, aksen Material You, dan optimasi WebAPK.",
                "Fitur baru",
                "• Aksen dinamis Material You (Android 12+) di pengaturan, menu, ikon bilah bawah, dan dialog pembaruan.\n\n• Penataan ulang pengaturan dan layar asli \"Tentang SBrowserX\" dengan cek pembaruan GitHub, salin versi/paket, dan tautan cepat.\n\n• Tombol ⋮ di bookmark dan folder: salin tautan, tambah ke halaman awal, buka di tab baru/rahasia, warna folder One UI, dan buka seluruh folder.\n\n• Layar mesin pencari CHC, slider blur/transparansi bawaan dengan persentase langsung, serta menu \"Yang baru\" dan \"Riwayat versi\" terpisah.",
                "Peningkatan & perbaikan",
                "• Pencarian pengaturan baru di 20 bahasa dan dialog prompt mulai ulang setelah perubahan.\n\n• Pengunduh eksternal: sakelar gambar diganti dengan \"Ukuran minimum untuk pengelola\" (bawaan 1 MB, nilai kustom, atau 0 untuk semua).\n\n• Kilatan putih saat mulai dalam mode gelap diperbaiki, kelancaran keyboard, ikon halaman awal, WebAPK, dan cek patch tiap 4 jam ditingkatkan.\n\n• Logika titik pirus untuk pengaturan baru dan yang diperbarui disempurnakan.",
                "Dari pembuat",
                "Proyek ini dikembangkan dan dipelihara sepenuhnya gratis, sendirian di waktu luang saya. Terima kasih banyak atas pengertian dan kesabaran jika perbaikan atau ide baru memerlukan waktu lebih lama.\n\nJika menemukan bug atau punya saran fitur, GitHub Issues adalah tempat terbaik. Terima kasih telah menggunakan SBrowserX! 😊",
                "Mengerti, terima kasih",
                "↓ Gulir sampai ke bawah",
                "Issues ditutup",
                "• #73: pencarian pengaturan.\n\n• #66: konfigurasi mesin pencari.\n\n• #71: aksen Material You.\n\n• #70: perbaikan halaman awal setelah keluar dari mode lanskap.",
            };
            case "vi": return new String[] {
                "Có gì mới trong SBrowserX",
                "Điểm nổi bật",
                "Thiết kế lại cài đặt, cập nhật nền Samsung Internet lên 31.0.2.62 (arm64-v8a), nâng cấp dấu trang với thao tác nhanh, màu nhấn Material You và tối ưu WebAPK.",
                "Tính năng mới",
                "• Màu nhấn động Material You (Android 12+) trong cài đặt, menu, biểu tượng thanh dưới và hộp thoại cập nhật.\n\n• Sắp xếp lại cài đặt và màn hình \"Giới thiệu SBrowserX\" gốc One UI với kiểm tra cập nhật GitHub, sao chép phiên bản/gói và liên kết nhanh.\n\n• Nút ⋮ trên dấu trang và thư mục: sao chép liên kết, thêm vào trang bắt đầu, mở ở tab mới/ẩn danh, màu thư mục One UI và mở cả thư mục.\n\n• Màn hình công cụ tìm kiếm CHC, thanh trượt làm mờ/độ trong suốt tích hợp kèm phần trăm trực tiếp, tách riêng \"Có gì mới\" và \"Lịch sử phiên bản\".",
                "Cải tiến & sửa lỗi",
                "• Làm mới hoàn toàn tìm kiếm cài đặt với 20 ngôn ngữ và hộp thoại đề xuất khởi động lại sau khi thay đổi.\n\n• Trình tải xuống ngoài: thay công tắc ảnh bằng \"Kích thước tối thiểu cho trình tải\" (mặc định 1 MB, tùy chỉnh hoặc 0 cho tất cả).\n\n• Sửa chớp trắng khi mở ở chế độ tối, cải thiện bàn phím, biểu tượng trang bắt đầu, WebAPK và kiểm tra bản vá mỗi 4 giờ.\n\n• Cập nhật logic chấm xanh ngọc cho các cài đặt mới và đã thay đổi.",
                "Từ tác giả",
                "Dự án này được phát triển và duy trì hoàn toàn miễn phí, bởi riêng tôi trong thời gian rảnh. Cảm ơn các bạn đã thông cảm và kiên nhẫn khi bản sửa lỗi hoặc ý tưởng mới cần thêm chút thời gian.\n\nNếu gặp lỗi hoặc muốn đề xuất tính năng, GitHub Issues là nơi tốt nhất. Cảm ơn bạn đã sử dụng SBrowserX! 😊",
                "Đã hiểu, cảm ơn",
                "↓ Cuộn xuống cuối danh sách",
                "Issues đã đóng",
                "• #73: tìm kiếm cài đặt.\n\n• #66: cấu hình công cụ tìm kiếm.\n\n• #71: màu nhấn Material You.\n\n• #70: sửa trang bắt đầu sau khi thoát chế độ ngang.",
            };
            case "nl": return new String[] {
                "Nieuw in SBrowserX",
                "Hoogtepunten",
                "Vernieuwde instellingen, Samsung Internet basis bijgewerkt naar 31.0.2.62 (arm64-v8a), verbeterde bladwijzers met snelle acties, Material You accent en WebAPK-optimalisatie.",
                "Nieuwe functies",
                "• Material You dynamisch accent (Android 12+) in instellingen, menu's, onderbalk-iconen en updatedialogen.\n\n• Herziene instellingen en nieuw One UI-scherm \"Over SBrowserX\" met GitHub-updatecheck, kopieerbare versiekaart en snelle links.\n\n• ⋮-knop bij bladwijzers en mappen: link kopiëren, toevoegen aan startpagina, openen in nieuw/geheim tabblad, One UI-mapkleuren en hele map openen.\n\n• CHC-zoekmachinescherm, ingebouwde vervagings-/transparantieschuifregelaars met live percentage en aparte items \"Nieuw\" en \"Versiegeschiedenis\".",
                "Verbeteringen & fixes",
                "• Volledig vernieuwd zoeken in instellingen (20 talen) en herstartdialoog na wijzigingen.\n\n• Externe downloadmanager: afbeeldingenschakelaar vervangen door \"Minimale grootte voor manager\" (standaard 1 MB, eigen waarde of 0 voor alles).\n\n• Witte flits bij opstarten in donkere modus opgelost, vloeiender toetsenbord, startpagina-iconen, WebAPK en patchcontrole elke 4 uur.\n\n• Vernieuwde logica voor turquoise stippen bij nieuwe en gewijzigde instellingen.",
                "Van de auteur",
                "Dit project wordt volledig gratis, zelfstandig en in mijn vrije tijd ontwikkeld en onderhouden. Bedankt voor jullie begrip en geduld als fixes of nieuwe ideeën iets langer duren.\n\nVoor bugs of suggesties is GitHub Issues de beste plek. Bedankt voor het gebruiken van SBrowserX! 😊",
                "Begrepen, bedankt",
                "↓ Scroll helemaal naar beneden",
                "Gesloten issues",
                "• #73: zoeken in instellingen.\n\n• #66: zoekmachine-instellingen.\n\n• #71: Material You accent.\n\n• #70: fix voor startpagina na liggende stand.",
            };
            case "sw": return new String[] {
                "Kilicho kipya katika SBrowserX",
                "Vivutio",
                "Muundo mpya wa mipangilio, msingi wa Samsung Internet umesasishwa hadi 31.0.2.62 (arm64-v8a), alamisho zimeboreshwa, rangi ya Material You na uboreshaji wa WebAPK.",
                "Vipengele vipya",
                "• Rangi za Material You (Android 12+) katika mipangilio, menyu, aikoni za chini na madirisha ya masasisho.\n\n• Mpangilio mpya na skrini ya \"Kuhusu SBrowserX\" yenye ukaguzi wa GitHub, kunakili toleo/kifurushi na viungo vya haraka.\n\n• Kitufe cha ⋮ kwenye alamisho na folda: nakili kiungo, ongeza kwenye ukurasa wa mwanzo, fungua kwenye kichupo kipya au siri, rangi za One UI na fungua folda yote.\n\n• Skrini ya injini ya utafutaji ya CHC, vitelezi vya ukungu/uwazi na asilimia ya moja kwa moja, na kutenganisha \"Kilicho kipya\" na \"Historia ya matoleo\".",
                "Maboresho na marekebisho",
                "• Utafutaji mpya wa mipangilio katika lugha 20 na dirisha la kuanzisha upya baada ya mabadiliko.\n\n• Kidhibiti cha upakuaji cha nje: kigeuzi cha picha kimebadilishwa na \"Ukubwa wa chini kwa kidhibiti\" (chaguomsingi 1 MB, thamani maalum au 0 kwa vyote).\n\n• Mwangaza mweupe wa kuanza kwenye hali ya giza umerekebishwa, kibodi laini zaidi, aikoni za mwanzo, WebAPK na ukaguzi wa viraka kila saa 4.\n\n• Mantiki mpya ya nukta za feruzi kwa mipangilio mipya na iliyobadilishwa.",
                "Kutoka kwa mwandishi",
                "Mradi huu unatengenezwa na kudumishwa bure kabisa, peke yangu katika muda wangu wa mapumziko. Asante sana kwa uelewa na subira yako.\n\nKwa hitilafu au mapendekezo, GitHub Issues ndio mahali bora. Asante kwa kutumia SBrowserX! 😊",
                "Nimeelewa, asante",
                "↓ Sogeza hadi mwisho",
                "Issues zilizofungwa",
                "• #73: utafutaji wa mipangilio.\n\n• #66: mipangilio ya injini ya utafutaji.\n\n• #71: rangi ya Material You.\n\n• #70: marekebisho ya ukurasa wa mwanzo baada ya mlalo.",
            };
            default: return new String[] {
                "What's new in SBrowserX",
                "Highlights",
                "Redesigned browser settings, Samsung Internet base updated to 31.0.2.62 (arm64-v8a), upgraded bookmarks with quick actions, added Material You accent colors, and optimized WebAPK.",
                "New features",
                "• Material You accent colors in a standalone section: system wallpaper palette (Android 12+) applies across settings, More menu, bottom bar icons, and the update dialog.\n\n• Major settings reorganization and redesign: the SBrowserX Hub is streamlined, with options moved into their proper subsections.\n\n• Native One UI \"About SBrowserX\" screen: live GitHub update check, version and package card (tap to copy), and quick links to GitHub, Telegram, and Morphe.\n\n• Explicit ⋮ button on the right edge of every bookmark and folder row: copy link, add to SBrowserX Start Page, open in new or Secret tab, solid filled folder colors (8 One UI shades), and open entire folder in new tabs. Automatically hidden in edit and reorder mode.\n\n• New search engine setup screen imported from the Chinese (CHC) version with a native One UI toggle.\n\n• Separate \"What's new in v1.6.3\" and \"Version history\" items at the bottom of settings with lazy-loaded release screenshots and animations (zoom and memory cleanup on collapse).\n\n• Built-in blur and opacity sliders with live percentage directly inside settings screens.",
                "Improvements & fixes",
                "• Improved Start Page favicon loading: switched to native loading (Google as fallback), local upscaling/sharpening for low-res icons, and refined One UI tile backing.\n\n• Optimized keyboard handling in the browser: eliminated lag and stutters when opening and closing.\n\n• Completely redesigned settings search and header magnifying glass: matches the browser UI and indexes all settings (including Material You) across all 20 locales.\n\n• Redesigned browser restart flow: changing a setting now opens a restart prompt dialog instead of the top-right arrow icon.\n\n• Bookmarks: fixed real folder item counts (instead of 0), increased title line limit so the domain line never clips, and stripped leftover HTML tags like <nobr>.\n\n• Bookmark export/import and duplicate finder: normalized URLs, root folder hierarchy restore, empty folder preservation, and multi-threaded favicon loading.\n\n• Unified One UI 8 style for all switches and sliders, and fixed colored summary text in the English locale.\n\n• Reorganized the SBrowserX Hub: Debug & Logs, Highlight new settings, and Restart browser are placed in a clear sequence, while GitHub and Telegram links moved to \"About SBrowserX\". GitHub and Morphe open in a Custom Tab, and Telegram opens directly in the app.\n\n• Updated External download manager: replaced the legacy image toggle with \"Minimum size for download manager\" (default 1 MB; smaller files stay in the browser). You can pick a preset, enter a custom threshold, or set 0 to forward all files. For unknown file sizes, images stay in the browser while other files hand off before the Save As dialog.\n\n• Reworked update warning popup: manual check support, race guard against What's New, outside-tap dismiss, Material You accent, and 4-hour check interval instead of 6.\n\n• Optimized WebAPK (no redundant signature checks, smooth and crash-free). Cleaned up leftover background services and telemetry.\n\n• Updated the \"Highlight new settings\" logic: all new, changed, and fixed items stay marked with a turquoise dot on the main screen, subsections, and inside settings for the configured number of days. Dots no longer disappear unexpectedly and can be cleared manually with \"Mark all as viewed\".",
                "From the author",
                "This project is developed and maintained completely free of charge, on my own and in my free time. I really appreciate your understanding and patience when fixes or new ideas take a bit longer.\n\nIf you find a bug or want to suggest a feature, GitHub Issues is the best place: social media and chats get too many notifications, so things can easily get missed. Thank you for using SBrowserX and helping make it better! 😊",
                "Got it, thanks",
                "↓ Scroll to the bottom",
                "Closed issues",
                "• #73: settings search.\n\n• #66: search engine configuration.\n\n• #71: Material You accent colors.\n\n• #70: Start Page fix after exiting landscape orientation.",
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
