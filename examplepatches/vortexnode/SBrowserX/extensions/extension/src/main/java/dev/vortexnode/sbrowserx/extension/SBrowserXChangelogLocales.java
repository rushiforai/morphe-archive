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
                "★ Глубокая оптимизация фоновых процессов и сети",
                "Проведена глубокая чистка лишних фоновых процессов и остаточных сетевых обращений Samsung, чтобы браузер запускался быстрее, открывал сайты отзывчивее и меньше нагружал батарею в фоне.\n\n• Отключены остаточные сетевые запросы: полностью отрезаны фоновые обращения к sia.internet.apps.samsung.com и QuickAccess#backgroundInfoUrl, которые могли тормозить загрузку страниц и вызывать таймауты при использовании блокировщиков или Private DNS.\n\n• Вырезаны фоновые планировщики и спам: отключён планировщик телеметрии SILoggingScheduler и устранён постоянный спам ошибками конфигурации read_highlights_aloud при каждом обновлении панели.\n\n• Убраны лишние системные IPC-вызовы: отключены неиспользуемые фоновые обращения к сервисам Samsung (Privacy Pass, Bixby App State, Parental Control, Continuity/Handoff), которые не работают без системной подписи и только тратили ресурсы в фоне.",
                "Новая стеклянная иконка от Eatos (OneGlass)",
                "• Добавлен третий вариант иконки приложения: полупрозрачная стеклянная иконка OneGlass от автора Eatos, которая аккуратно ложится прямо поверх ваших обоев.\n\n• Выбрать новую иконку можно перед патчем в Morphe Manager: откройте настройки патча «Change package and app name» (настройки имени пакета) → «App icon» → «OneGlass (Eatos)».",
                "Долгий тап по кнопке «Домой»",
                "• Исправлена работа долгого нажатия по кнопке «Домой» для закрытия фоновых вкладок и возврата на стартовую страницу: теперь функция стабильно работает при любом выбранном имени пакета.",
                "От меня",
                "Проект разрабатывается и поддерживается полностью бесплатно, своими силами и в свободное время. Буду очень благодарен за понимание и терпение, если на исправления или новые идеи уходит чуть больше времени.\n\nЕсли вы нашли ошибку или хотите предложить новую функцию, лучше всего писать в Issues на GitHub: в соцсетях и чатах приходит слишком много уведомлений, поэтому там легко что-то упустить. Спасибо, что пользуетесь SBrowserX и помогаете делать его лучше! 😊",
                "Спасибо, всё понятно",
                "↓ Пролистайте список до конца",
                "Закрытые issues",
                "• #43: Исправлен долгий тап по кнопке «Домой» (закрытие фоновых вкладок и возврат на стартовую страницу) при любом пользовательском имени пакета.",
            };
            case "uk": return new String[] {
                
                "Що нового в SBrowserX",
                "★ Глибока оптимізація фонових процесів і мережі",
                "Проведено глибоке очищення зайвих фонових процесів і залишкових мережевих запитів Samsung, щоб браузер запускався швидше, відкривав сайти плавніше та менше витрачав заряд у фоні.\n\n• Вимкнено залишкові мережеві запити: повністю відрізано фонові звернення до sia.internet.apps.samsung.com та QuickAccess#backgroundInfoUrl, які могли сповільнювати завантаження сторінок із блокувальниками або Private DNS.\n\n• Прибрано фонові планувальники та спам: вимкнено планувальник телеметрії SILoggingScheduler і усунено постійний спам помилками конфігурації read_highlights_aloud.\n\n• Вимкнено зайві системні IPC-виклики: прибрано невикористовувані фонові звернення до сервісів Samsung (Privacy Pass, Bixby App State, Parental Control, Continuity/Handoff).",
                "Нова скляна іконка від Eatos (OneGlass)",
                "• Додано третій варіант іконки програми: напівпрозора скляна іконка OneGlass від автора Eatos, яка охайно відображається прямо поверх ваших шпалер.\n\n• Обрати нову іконку можна перед патчем у Morphe Manager: відкрийте налаштування патчу «Change package and app name» (налаштування імені пакета) → «App icon» → «OneGlass (Eatos)».",
                "Довге натискання на кнопку «Додому»",
                "• Виправлено роботу довгого натискання на кнопку «Додому» для закриття фонових вкладок і повернення на стартову сторінку: тепер функція стабільно працює з будь-яким іменем пакета.",
                "Від мене",
                "Проєкт розробляється та підтримується повністю безкоштовно, власними силами й у вільний час. Буду дуже вдячний за розуміння і терпіння, якщо на виправлення чи нові ідеї йде трохи більше часу.\n\nЯкщо ви знайшли помилку або хочете запропонувати нову функцію, найкраще писати в Issues на GitHub: у соцмережах і чатах занадто багато сповіщень, тому там легко щось пропустити. Дякую, що користуєтеся SBrowserX і допомагаєте робити його кращим! 😊",
                "Дякую, все зрозуміло",
                "↓ Прогорніть список до кінця",
                "Закриті issues",
                "• #43: Виправлено довге натискання на кнопку «Додому» (закриття фонових вкладок і перехід на стартову сторінку) з будь-яким власним іменем пакета.",
            };
            case "es": return new String[] {
                
                "Novedades en SBrowserX",
                "★ Optimización profunda de procesos en segundo plano y red",
                "He realizado una limpieza profunda de procesos en segundo plano y peticiones de red residuales de Samsung para que el navegador arranque más rápido, cargue sitios con mayor agilidad y consuma menos batería.\n\n• Peticiones de red residuales eliminadas: bloqueadas por completo las llamadas en segundo plano a sia.internet.apps.samsung.com y QuickAccess#backgroundInfoUrl que podían ralentizar la apertura de páginas con bloqueadores o Private DNS.\n\n• Programadores y errores repetitivos eliminados: desactivado el programador de telemetría SILoggingScheduler y corregido el spam constante de errores read_highlights_aloud.\n\n• Llamadas IPC innecesarias desactivadas: eliminadas las conexiones en segundo plano a servicios de Samsung sin uso (Privacy Pass, Bixby App State, Parental Control, Continuity/Handoff).",
                "Nuevo icono de cristal por Eatos (OneGlass)",
                "• Añadida una tercera opción de icono de la aplicación: el icono translúcido OneGlass del autor Eatos, que luce limpiamente sobre tu fondo de pantalla.\n\n• Puedes elegir el nuevo icono antes de parchear en Morphe Manager: entra en las opciones de «Change package and app name» (ajustes de nombre de paquete) → «App icon» → «OneGlass (Eatos)».",
                "Pulsación larga en el botón Inicio",
                "• Corregida la pulsación larga en el botón Inicio para cerrar las pestañas en segundo plano y volver a la página de inicio: ahora funciona de forma fiable con cualquier nombre de paquete personalizado.",
                "De mi parte",
                "Este proyecto se desarrolla y mantiene totalmente gratis, por mi cuenta y en mi tiempo libre. Agradezco mucho tu comprensión y paciencia cuando las correcciones o nuevas ideas toman un poco más de tiempo.\n\nSi encuentras un error o quieres sugerir una función, el mejor lugar es GitHub Issues. ¡Gracias por usar SBrowserX y ayudar a mejorarlo! 😊",
                "Entendido, gracias",
                "↓ Desplázate hasta el final",
                "Issues cerrados",
                "• #43: Corregida la pulsación larga en el botón Inicio para cerrar pestañas en segundo plano y volver a la página de inicio con cualquier nombre de paquete.",
            };
            case "pt": return new String[] {
                
                "Novidades no SBrowserX",
                "★ Otimização profunda de processos em segundo plano e rede",
                "Fiz uma limpeza profunda nos processos em segundo plano e requisições de rede residuais da Samsung para deixar o navegador mais rápido, responsivo ao abrir sites e mais econômico em bateria.\n\n• Requisições residuais removidas: bloqueadas totalmente as chamadas em segundo plano para sia.internet.apps.samsung.com e QuickAccess#backgroundInfoUrl, evitando atrasos com bloqueadores ou Private DNS.\n\n• Agendadores e erros repetitivos removidos: desativado o agendador de telemetria SILoggingScheduler e eliminado o spam constante de erros read_highlights_aloud.\n\n• Chamadas IPC desnecessárias desativadas: removidas tentativas em segundo plano de conectar serviços da Samsung não utilizados (Privacy Pass, Bixby App State, Parental Control, Continuity/Handoff).",
                "Novo ícone de vidro por Eatos (OneGlass)",
                "• Adicionada uma terceira opção de ícone do aplicativo: o ícone translúcido OneGlass do autor Eatos, que se integra diretamente sobre o seu papel de parede.\n\n• Você pode escolher o novo ícone antes de aplicar o patch no Morphe Manager: abra as configurações de «Change package and app name» (opções de nome do pacote) → «App icon» → «OneGlass (Eatos)».",
                "Toque longo no botão Início",
                "• Corrigido o toque longo no botão Início para fechar abas em segundo plano e voltar à página inicial: agora funciona perfeitamente com qualquer nome de pacote personalizado.",
                "De mim",
                "Este projeto é desenvolvido e mantido totalmente de graça, por conta própria e no meu tempo livre. Agradeço muito pela compreensão e paciência quando correções ou novas ideias levam um pouco mais de tempo.\n\nSe encontrar um bug ou quiser sugerir algo, o melhor lugar é o GitHub Issues. Obrigado por usar o SBrowserX e ajudar a melhorá-lo! 😊",
                "Entendi, obrigado",
                "↓ Role até o final",
                "Issues fechados",
                "• #43: Corrigido o toque longo no botão Início para fechar abas em segundo plano e voltar à página inicial com qualquer nome de pacote.",
            };
            case "de": return new String[] {
                
                "Neu in SBrowserX",
                "★ Tiefgehende Optimierung von Hintergrundprozessen & Netzwerk",
                "Ich habe unnötige Hintergrundprozesse und verbliebene Samsung-Netzwerkanfragen gründlich bereinigt, damit der Browser schneller startet, Websites flotter lädt und weniger Akku im Hintergrund verbraucht.\n\n• Verbliebene Netzwerkanfragen entfernt: Hintergrundverbindungen zu sia.internet.apps.samsung.com und QuickAccess#backgroundInfoUrl wurden vollständig deaktiviert, damit Werbeblocker oder Private DNS keine Verzögerungen mehr verursachen.\n\n• Hintergrund-Planer und Fehler-Spam entfernt: Der Telemetrie-Planer SILoggingScheduler sowie der ständige Konfigurationsfehler-Spam read_highlights_aloud wurden abgeschaltet.\n\n• Unnötige IPC-Aufrufe deaktiviert: Ungenutzte Hintergrundbindungen zu Samsung-Diensten (Privacy Pass, Bixby App State, Parental Control, Continuity/Handoff) wurden sauber entfernt.",
                "Neues Glas-App-Symbol von Eatos (OneGlass)",
                "• Eine dritte App-Symbol-Option wurde hinzugefügt: das halbtransparente OneGlass-Symbol von Eatos direkt über deinem Hintergrundbild.\n\n• Du kannst das neue Symbol vor dem Patchen im Morphe Manager auswählen: öffne die Optionen von «Change package and app name» (Paketnamen-Einstellungen) → «App icon» → «OneGlass (Eatos)».",
                "Langes Drücken auf die Startseite-Taste",
                "• Das lange Drücken der Startseite-Taste zum Schließen von Hintergrund-Tabs und Zurückkehren zur Startseite wurde korrigiert und funktioniert nun zuverlässig mit jedem beliebigen Paketnamen.",
                "Von mir",
                "Dieses Projekt entwickle und pflege ich komplett kostenlos, allein und in meiner Freizeit. Vielen Dank für dein Verständnis und deine Geduld, wenn Korrekturen oder neue Ideen etwas mehr Zeit brauchen.\n\nWenn du einen Fehler findest oder eine Idee hast, melde sie am besten in GitHub Issues. Danke, dass du SBrowserX nutzt und besser machst! 😊",
                "Verstanden, danke",
                "↓ Bis zum Ende scrollen",
                "Geschlossene Issues",
                "• #43: Langes Drücken der Startseite-Taste (Hintergrund-Tabs schließen & zur Startseite wechseln) funktioniert nun mit jedem benutzerdefinierten Paketnamen.",
            };
            case "fr": return new String[] {
                
                "Nouveautés de SBrowserX",
                "★ Optimisation approfondie des processus en arrière-plan et du réseau",
                "J'ai effectué un nettoyage approfondi des processus en arrière-plan et des requêtes réseau résiduelles de Samsung afin d'accélérer le démarrage, l'ouverture des sites et de réduire la consommation en arrière-plan.\n\n• Requêtes réseau résiduelles supprimées : blocage complet des appels en arrière-plan vers sia.internet.apps.samsung.com et QuickAccess#backgroundInfoUrl qui pouvaient ralentir le chargement avec un bloqueur ou Private DNS.\n\n• Planificateurs et spam d'erreurs éliminés : désactivation du planificateur de télémétrie SILoggingScheduler et correction du spam d'erreurs read_highlights_aloud.\n\n• Appels IPC inutiles désactivés : suppression des tentatives de connexion en arrière-plan aux services Samsung inutilisés (Privacy Pass, Bixby App State, Parental Control, Continuity/Handoff).",
                "Nouvelle icône en verre par Eatos (OneGlass)",
                "• Ajout d'une troisième option d'icône d'application : l'icône en verre semi-transparent OneGlass par Eatos, qui s'affiche proprement sur votre fond d'écran.\n\n• Vous pouvez choisir cette nouvelle icône avant de patcher dans Morphe Manager : ouvrez les options de « Change package and app name » (paramètres du nom de paquet) → « App icon » → « OneGlass (Eatos) ».",
                "Appui long sur le bouton Accueil",
                "• Correction de l'appui long sur le bouton Accueil pour fermer les onglets en arrière-plan et revenir à la page de démarrage : la fonction marche désormais avec n'importe quel nom de paquet personnalisé.",
                "De ma part",
                "Ce projet est développé et maintenu entièrement gratuitement, seul et sur mon temps libre. Merci infiniment pour votre compréhension et votre patience lorsque les correctifs ou nouvelles idées prennent un peu plus de temps.\n\nSi vous trouvez un bug ou souhaitez proposer une idée, le meilleur endroit reste GitHub Issues. Merci d'utiliser SBrowserX et de m'aider à l'améliorer ! 😊",
                "Compris, merci",
                "↓ Faites défiler jusqu'en bas",
                "Issues fermés",
                "• #43 : Correction de l'appui long sur le bouton Accueil (fermeture des onglets en arrière-plan et retour à la page de démarrage) avec tout nom de paquet personnalisé.",
            };
            case "it": return new String[] {
                
                "Novità in SBrowserX",
                "★ Ottimizzazione profonda di processi in background e rete",
                "Ho ripulito in profondità i processi in background e le richieste di rete residue di Samsung per rendere il browser più scattante all'avvio, più veloce ad aprire i siti e più leggero sulla batteria.\n\n• Richieste di rete residue rimosse: bloccate del tutto le chiamate in background verso sia.internet.apps.samsung.com e QuickAccess#backgroundInfoUrl che potevano rallentare il caricamento con ad-blocker o Private DNS.\n\n• Scheduler ed errori ripetitivi eliminati: disattivato lo scheduler di telemetria SILoggingScheduler e risolto lo spam continuo di errori read_highlights_aloud.\n\n• Chiamate IPC inutili disattivate: rimossi i tentativi in background verso servizi Samsung inutilizzati (Privacy Pass, Bixby App State, Parental Control, Continuity/Handoff).",
                "Nuova icona in vetro di Eatos (OneGlass)",
                "• Aggiunta una terza scelta per l'icona dell'app: l'icona semitrasparente OneGlass realizzata da Eatos, che si fonde direttamente sullo sfondo.\n\n• Puoi scegliere la nuova icona prima della patch in Morphe Manager: apri le impostazioni di «Change package and app name» (nome pacchetto) → «App icon» → «OneGlass (Eatos)».",
                "Pressione prolungata sul pulsante Home",
                "• Risolta la pressione prolungata sul pulsante Home per chiudere le schede in background e tornare alla pagina iniziale: ora funziona in modo affidabile con qualsiasi nome pacchetto personalizzato.",
                "Da parte mia",
                "Questo progetto è sviluppato e mantenuto completamente gratis, da solo e nel mio tempo libero. Grazie di cuore per la comprensione e la pazienza quando correzioni o nuove idee richiedono un po' più di tempo.\n\nSe trovi un bug o vuoi proporre una funzione, il posto migliore è GitHub Issues. Grazie per usare SBrowserX e aiutarmi a migliorarlo! 😊",
                "Capito, grazie",
                "↓ Scorri fino in fondo",
                "Issues chiusi",
                "• #43: Risolta la pressione prolungata sul pulsante Home per chiudere le schede in background e tornare alla pagina iniziale con qualsiasi nome pacchetto.",
            };
            case "pl": return new String[] {
                
                "Co nowego w SBrowserX",
                "★ Głęboka optymalizacja procesów w tle i sieci",
                "Przeprowadziłem dokładne czyszczenie zbędnych procesów w tle i pozostałych zapytań sieciowych Samsunga, aby przeglądarka uruchamiała się szybciej, sprawniej otwierała strony i mniej obciążała baterię.\n\n• Usunięto pozostałe zapytania sieciowe: całkowicie odcięto połączenia w tle do sia.internet.apps.samsung.com oraz QuickAccess#backgroundInfoUrl, które mogły spowalniać ładowanie stron przy blokerach lub Private DNS.\n\n• Wyłączono harmonogramy i spam błędów: wyłączono harmonogram telemetrii SILoggingScheduler i usunięto ciągły spam błędów read_highlights_aloud.\n\n• Odłączono zbędne wywołania IPC: wyłączono nieużywane usługi Samsunga w tle (Privacy Pass, Bixby App State, Parental Control, Continuity/Handoff).",
                "Nowa szklana ikona od Eatos (OneGlass)",
                "• Dodano trzecią opcję ikony aplikacji: półprzezroczystą szklaną ikonę OneGlass autorstwa Eatos, która czysto prezentuje się bezpośrednio na tapecie.\n\n• Nową ikonę można wybrać przed patchowaniem w Morphe Manager: otwórz ustawienia «Change package and app name» (ustawienia nazwy pakietu) → «App icon» → «OneGlass (Eatos)».",
                "Długie przytrzymanie przycisku Home",
                "• Naprawiono długie przytrzymanie przycisku Home zamykające karty w tle i wracające na stronę startową: funkcja działa teraz niezawodnie przy dowolnej nazwie pakietu.",
                "Ode mnie",
                "Projekt rozwijam i utrzymuję całkowicie za darmo, samodzielnie i w wolnym czasie. Bardzo dziękuję za wyrozumiałość i cierpliwość, gdy poprawki lub nowe pomysły wymagają nieco więcej czasu.\n\nJeśli znajdziesz błąd lub chcesz zaproponować funkcję, najlepiej napisz w GitHub Issues. Dziękuję za korzystanie z SBrowserX! 😊",
                "Rozumiem, dzięki",
                "↓ Przewiń do końca",
                "Zamknięte issues",
                "• #43: Naprawiono długie przytrzymanie przycisku Home (zamykanie kart w tle i powrót na stronę startową) dla dowolnej własnej nazwy pakietu.",
            };
            case "tr": return new String[] {
                
                "SBrowserX Yenilikleri",
                "★ Arka Plan Süreçleri ve Ağ Optimizasyonu",
                "Tarayıcının daha hızlı açılması, siteleri daha seri yüklemesi ve arka planda daha az pil tüketmesi için gereksiz arka plan süreçleri ve kalan Samsung ağ istekleri derinlemesine temizlendi.\n\n• Kalan ağ istekleri kesildi: reklam engelleyici veya Private DNS ile sayfa açılışını yavaşlatabilen sia.internet.apps.samsung.com ve QuickAccess#backgroundInfoUrl arka plan istekleri tamamen devre dışı bırakıldı.\n\n• Zamanlayıcılar ve hata spami kaldırıldı: SILoggingScheduler telemetri zamanlayıcısı ve sürekli tekrarlayan read_highlights_aloud yapılandırma hatası temizlendi.\n\n• Gereksiz IPC çağrıları kapatıldı: kullanılmayan Samsung arka plan servisleri (Privacy Pass, Bixby App State, Parental Control, Continuity/Handoff) devre dışı bırakıldı.",
                "Eatos'tan Yeni Cam Simge (OneGlass)",
                "• Üçüncü uygulama simgesi seçeneği eklendi: duvar kağıdınız üzerinde yarı saydam görünen Eatos yapımı OneGlass cam simgesi.\n\n• Yeni simgeyi yama yapmadan önce Morphe Manager içinden seçebilirsiniz: «Change package and app name» (paket adı ayarları) → «App icon» → «OneGlass (Eatos)».",
                "Ana Sayfa Düğmesine Uzun Basma Düzeltmesi",
                "• Arka plandaki sekmeleri kapatıp başlangıç sayfasına dönmek için Ana Sayfa düğmesine uzun basma özelliği düzeltildi ve artık tüm özel paket adlarıyla sorunsuz çalışıyor.",
                "Benden",
                "Bu projeyi tamamen ücretsiz, tek başıma ve boş zamanlarımda geliştirip sürdürüyorum. Düzeltmeler veya yeni fikirler biraz zaman aldığında gösterdiğiniz anlayış ve sabır için çok teşekkür ederim.\n\nBir hata bulursan veya önerin varsa en iyi yer GitHub Issues. SBrowserX'i kullandığın ve geliştirmeme yardım ettiğin için teşekkürler! 😊",
                "Anladım, teşekkürler",
                "↓ Devam etmek için aşağı kaydırın",
                "Kapatılan issues",
                "• #43: Herhangi bir özel paket adıyla Ana Sayfa düğmesine uzun basıldığında arka plan sekmelerinin kapanması ve başlangıç sayfasına dönülmesi düzeltildi.",
            };
            case "ar": return new String[] {
                
                "الجديد في SBrowserX",
                "★ تحسين عميق لعمليات الخلفية والشبكة",
                "تم إجراء تنظيف شامل لعمليات الخلفية وطلبات الشبكة المتبقية من Samsung لتسريع تشغيل المتصفح وفتح المواقع وتقليل استهلاك البطارية في الخلفية.\n\n• إيقاف طلبات الشبكة المتبقية: تم قطع الاتصالات الخلفية إلى sia.internet.apps.samsung.com وQuickAccess#backgroundInfoUrl التي قد تبطئ فتح الصفحات مع مانعات الإعلانات أو Private DNS.\n\n• إزالة المجدولات وأخطاء الخلفية: تم تعطيل مجدول القياس SILoggingScheduler وإصلاح التكرار المستمر لأخطاء read_highlights_aloud.\n\n• تعطيل استدعاءات IPC غير الضرورية: تم إيقاف محاولات الاتصال الخلفية بخدمات Samsung غير المستخدمة (Privacy Pass وBixby App State وParental Control وContinuity/Handoff).",
                "أيقونة زجاجية جديدة من Eatos (OneGlass)",
                "• تمت إضافة خيار ثالث لأيقونة التطبيق: أيقونة OneGlass الزجاجية شبه الشفافة من المصمم Eatos، والتي تظهر بنعومة فوق خلفية الشاشة.\n\n• يمكنك اختيار الأيقونة الجديدة قبل التعديل في Morphe Manager من إعدادات «Change package and app name» (إعدادات اسم الحزمة) ← «App icon» ← «OneGlass (Eatos)».",
                "إصلاح الضغط المطول على زر الصفحة الرئيسية",
                "• تم إصلاح الضغط المطول على زر الصفحة الرئيسية لإغلاق علامات التبويب في الخلفية والعودة إلى صفحة البداية ليعمل بثبات مع أي اسم حزمة مخصص.",
                "مني",
                "أطور هذا المشروع وأدعمه مجاناً بالكامل بمجهودي الشخصي وفي وقت فراغي. أقدر جداً تفهمكم وصبركم عندما تستغرق الإصلاحات أو الأفكار الجديدة وقتاً إضافياً.\n\nإذا وجدت مشكلة أو لديك اقتراح، فأفضل مكان هو GitHub Issues. شكراً لاستخدامك SBrowserX ومساعدتك في تحسينه! 😊",
                "حسناً، شكراً",
                "↓ مرر للأسفل للمتابعة",
                "Issues المغلقة",
                "• #43: إصلاح الضغط المطول على زر الصفحة الرئيسية لإغلاق علامات التبويب في الخلفية والعودة إلى صفحة البداية مع أي اسم حزمة مخصص.",
            };
            case "fa": return new String[] {
                
                "تغییرات جدید SBrowserX",
                "★ بهینه‌سازی عمیق فرآیندهای پس‌زمینه و شبکه",
                "پاکسازی عمیقی روی فرآیندهای اضافی پس‌زمینه و درخواست‌های شبکه باقیمانده سامسونگ انجام شد تا مرورگر سریع‌تر اجرا شود، سایت‌ها روان‌تر باز شوند و مصرف باتری کمتر شود.\n\n• حذف درخواست‌های شبکه باقیمانده: ارتباطات پس‌زمینه به sia.internet.apps.samsung.com و QuickAccess#backgroundInfoUrl که می‌توانستند با مسدودکننده‌ها یا Private DNS باعث کندی شوند به طور کامل قطع شدند.\n\n• حذف زمان‌بندها و خطاهای تکراری: زمان‌بند تله‌متری SILoggingScheduler و خطاهای مداوم read_highlights_aloud غیرفعال شدند.\n\n• قطع فراخوانی‌های IPC اضافی: سرویس‌های بلااستفاده سامسونگ در پس‌زمینه (Privacy Pass، Bixby App State، Parental Control، Continuity/Handoff) غیرفعال شدند.",
                "آیکون شیشه‌ای جدید از Eatos (OneGlass)",
                "• گزینه سوم آیکون برنامه اضافه شد: آیکون شیشه‌ای نیمه‌شفاف OneGlass اثر Eatos که به زیبایی روی تصویر زمینه قرار می‌گیرد.\n\n• می‌توانید آیکون جدید را قبل از پچ در Morphe Manager انتخاب کنید: تنظیمات «Change package and app name» (نام بسته) ← «App icon» ← «OneGlass (Eatos)».",
                "اصلاح لمس طولانی دکمه خانه",
                "• لمس طولانی دکمه خانه برای بستن تب‌های پس‌زمینه و بازگشت به صفحه شروع اصلاح شد و اکنون با هر نام بسته دلخواه به درستی کار می‌کند.",
                "از طرف من",
                "این پروژه را کاملاً رایگان، به تنهایی و در وقت آزادم توسعه می دهم. از درک و صبوری شما وقتی رفع خطاها یا ایده های جدید کمی بیشتر زمان می برد صمیمانه سپاسگزارم.\n\nبرای گزارش خطا یا پیشنهاد، بهترین جا GitHub Issues است. ممنون که از SBrowserX استفاده می کنید! 😊",
                "متوجه شدم، ممنون",
                "↓ برای ادامه به پایین بروید",
                "Issues بسته شده",
                "• #43: اصلاح لمس طولانی دکمه خانه (بستن تب‌های پس‌زمینه و بازگشت به صفحه شروع) برای هر نام بسته سفارشی.",
            };
            case "hi": return new String[] {
                
                "SBrowserX में नया क्या है",
                "★ बैकग्राउंड प्रोसेस और नेटवर्क का गहरा ऑप्टिमाइजेशन",
                "ब्राउज़र को तेज़ स्टार्ट करने, वेबसाइट्स जल्दी खोलने और बैटरी बचाने के लिए अनावश्यक बैकग्राउंड प्रोसेस और बचे हुए Samsung नेटवर्क अनुरोधों को पूरी तरह साफ कर दिया गया है।\n\n• बचे हुए नेटवर्क अनुरोध बंद: sia.internet.apps.samsung.com और QuickAccess#backgroundInfoUrl के बैकग्राउंड कॉल पूरी तरह हटा दिए गए हैं जो एड-ब्लॉकर या Private DNS के साथ लोडिंग को धीमा कर सकते थे।\n\n• शेड्यूलर और एरर स्पैम हटाया गया: SILoggingScheduler टेलीमेट्री शेड्यूलर और बार-बार आने वाला read_highlights_aloud एरर स्पैम बंद कर दिया गया।\n\n• अनावश्यक IPC कॉल बंद: उपयोग न होने वाली Samsung सेवाओं (Privacy Pass, Bixby App State, Parental Control, Continuity/Handoff) के बैकग्राउंड कॉल हटा दिए गए।",
                "Eatos का नया ग्लास ऐप आइकन (OneGlass)",
                "• तीसरा ऐप आइकन विकल्प जोड़ा गया: Eatos द्वारा बनाया गया पारदर्शी OneGlass आइकन जो सीधे आपके वॉलपेपर के ऊपर साफ दिखता है।\n\n• पैच करने से पहले Morphe Manager में नया आइकन चुन सकते हैं: «Change package and app name» (पैकेज नाम सेटिंग्स) → «App icon» → «OneGlass (Eatos)»।",
                "होम बटन लॉन्ग-प्रेस फिक्स",
                "• बैकग्राउंड टैब बंद करने और स्टार्ट पेज पर लौटने के लिए होम बटन पर लॉन्ग-प्रेस को ठीक किया गया है ताकि यह किसी भी कस्टम पैकेज नाम के साथ सही काम करे।",
                "मेरी तरफ से",
                "मैं यह प्रोजेक्ट पूरी तरह मुफ्त, अकेले और अपने खाली समय में बनाता व संभालता हूं। सुधार या नए फीचर्स में थोड़ा समय लगने पर आपकी समझदारी और धैर्य के लिए दिल से धन्यवाद।\n\nबग या सुझाव के लिए सबसे अच्छी जगह GitHub Issues है। SBrowserX इस्तेमाल करने के लिए धन्यवाद! 😊",
                "समझ गया, धन्यवाद",
                "↓ आगे बढ़ने के लिए नीचे स्क्रॉल करें",
                "बंद किए गए issues",
                "• #43: किसी भी कस्टम पैकेज नाम के साथ होम बटन लॉन्ग-प्रेस (बैकग्राउंड टैब बंद करना और स्टार्ट पेज पर जाना) ठीक किया गया।",
            };
            case "zh": return new String[] {
                
                "SBrowserX 更新日志",
                "★ 深度优化后台进程与网络请求",
                "对多余的后台进程与残留的三星网络请求进行了深度清理，让浏览器启动更快、网页打开更流畅并降低后台耗电。\n\n• 移除残留网络请求：彻底切断对 sia.internet.apps.samsung.com 和 QuickAccess#backgroundInfoUrl 的后台连接，避免在开启广告拦截或 Private DNS 时拖慢网页加载。\n\n• 清理后台调度与报错刷屏：禁用遥测调度器 SILoggingScheduler，并消除每次刷新工具栏时反复出现的 read_highlights_aloud 配置报错。\n\n• 停用多余系统 IPC 调用：关闭未使用的三星后台服务绑定（Privacy Pass、Bixby App State、Parental Control、Continuity/Handoff）。",
                "新增 Eatos 玻璃风格图标（OneGlass）",
                "• 新增第三款应用图标：来自作者 Eatos 的半透明玻璃图标 OneGlass，直接与桌面壁纸自然融合。\n\n• 你可以在修补前于 Morphe Manager 中选择新图标：打开「Change package and app name」（包名设置）→「App icon」→「OneGlass (Eatos)」。",
                "修复长按主页按钮",
                "• 修复了长按主页按钮关闭后台标签页并返回起始页的功能，现在在任意自定义包名下都能稳定生效。",
                "来自作者",
                "本项目由我利用业余时间独立且完全免费地开发和维护。当修复问题或实现新想法需要多一点时间时，非常感谢大家的理解与耐心等待。\n\n如发现问题或有功能建议，欢迎在 GitHub Issues 提交。感谢使用 SBrowserX 并帮助它变得更好！😊",
                "知道了，谢谢",
                "↓ 请向下滚动到底部",
                "已关闭的 issues",
                "• #43：修复了在任意自定义包名下长按主页按钮关闭后台标签页并返回起始页的问题。",
            };
            case "ja": return new String[] {
                
                "SBrowserX の新機能",
                "★ バックグラウンド処理とネットワークの徹底最適化",
                "起動の高速化、ページ読み込みの軽快化、バッテリー消費の低減のため、不要なバックグラウンド処理と残存していたSamsungのネットワーク通信を徹底的に整理しました。\n\n• 残存ネットワーク通信を遮断：広告ブロッカーやPrivate DNS使用時に読み込み遅延の原因となり得る sia.internet.apps.samsung.com および QuickAccess#backgroundInfoUrl への通信を完全に停止しました。\n\n• スケジューラとエラー出力を解消：テレメトリ用 SILoggingScheduler を無効化し、read_highlights_aloud の設定エラー連発を修正しました。\n\n• 不要なIPC呼び出しを停止：未使用のSamsungバックグラウンドサービス（Privacy Pass、Bixby App State、Parental Control、Continuity/Handoff）への接続を無効化しました。",
                "Eatos作の新しいガラスアイコン（OneGlass）",
                "• 3つ目のアプリアイコン選択肢として、壁紙に自然に馴染むEatos作の半透明ガラスアイコン OneGlass を追加しました。\n\n• パッチ適用前にMorphe Managerで選択できます：「Change package and app name」（パッケージ名設定）→「App icon」→「OneGlass (Eatos)」。",
                "ホームボタン長押しの修正",
                "• バックグラウンドタブを閉じてスタートページに戻るホームボタン長押しを修正し、任意のカスタムパッケージ名でも確実に動作するようにしました。",
                "作者より",
                "このプロジェクトは空き時間を使い、個人で完全無料にて開発・維持しています。修正や新機能に少し時間がかかることもありますが、ご理解と温かいお待ちに心から感謝します。\n\n不具合報告や機能提案は GitHub Issues へお寄せください。SBrowserX をお使いいただきありがとうございます！😊",
                "わかりました",
                "↓ 下までスクロールしてください",
                "解決済みの issues",
                "• #43：任意のカスタムパッケージ名でホームボタン長押し（バックグラウンドタブ終了＆スタートページへ移動）が動作するよう修正。",
            };
            case "ko": return new String[] {
                
                "SBrowserX 새로운 기능",
                "★ 백그라운드 프로세스 및 네트워크 심층 최적화",
                "브라우저 실행 속도 향상, 빠른 웹페이지 로딩, 배터리 절약을 위해 불필요한 백그라운드 프로세스와 잔여 삼성 네트워크 요청을 깔끔하게 정리했습니다.\n\n• 잔여 네트워크 요청 차단: 광고 차단기나 Private DNS 사용 시 페이지 로딩을 지연시킬 수 있는 sia.internet.apps.samsung.com 및 QuickAccess#backgroundInfoUrl 요청을 완전히 차단했습니다.\n\n• 백그라운드 스케줄러 및 오류 스팸 제거: SILoggingScheduler 텔레메트리 스케줄러를 비활성화하고 반복되던 read_highlights_aloud 설정 오류를 수정했습니다.\n\n• 불필요한 IPC 호출 중단: 미사용 삼성 백그라운드 서비스(Privacy Pass, Bixby App State, Parental Control, Continuity/Handoff) 연결 시도를 제거했습니다.",
                "Eatos의 새 글래스 아이콘 (OneGlass)",
                "• 세 번째 앱 아이콘 옵션으로 배경화면 위에 자연스럽게 어우러지는 Eatos 제작 반투명 글래스 아이콘 OneGlass를 추가했습니다.\n\n• 패치 전 Morphe Manager에서 새 아이콘을 선택할 수 있습니다: «Change package and app name»(패키지 이름 설정) → «App icon» → «OneGlass (Eatos)».",
                "홈 버튼 길게 누르기 수정",
                "• 백그라운드 탭을 닫고 시작 페이지로 이동하는 홈 버튼 길게 누르기 기능을 수정해 어떤 사용자 지정 패키지 이름에서도 안정적으로 작동합니다.",
                "개발자 한마디",
                "이 프로젝트는 여가 시간에 혼자서 완전 무료로 개발하고 유지하고 있습니다. 수정이나 새 아이디어에 시간이 조금 더 걸리더라도 너그러이 이해하고 기다려 주셔서 진심으로 감사합니다.\n\n버그 제보나 기능 제안은 GitHub Issues에 남겨 주세요. SBrowserX를 사용해 주셔서 감사합니다! 😊",
                "확인했습니다",
                "↓ 끝까지 아래로 스크롤하세요",
                "해결된 issues",
                "• #43: 모든 사용자 지정 패키지 이름에서 홈 버튼 길게 누르기(백그라운드 탭 닫기 및 시작 페이지 이동)가 정상 작동하도록 수정.",
            };
            case "id": return new String[] {
                
                "Yang Baru di SBrowserX",
                "★ Optimasi Mendalam Proses Latar Belakang & Jaringan",
                "Pembersihan menyeluruh pada proses latar belakang dan permintaan jaringan Samsung yang tersisa agar browser terbuka lebih cepat, memuat situs lebih responsif, dan lebih hemat baterai.\n\n• Permintaan jaringan sisa dihapus: memutus total koneksi latar belakang ke sia.internet.apps.samsung.com dan QuickAccess#backgroundInfoUrl yang dapat memperlambat pembukaan halaman saat memakai pemblokir iklan atau Private DNS.\n\n• Penjadwal & spam error dibersihkan: menonaktifkan penjadwal telemetri SILoggingScheduler serta menghilangkan spam error read_highlights_aloud.\n\n• Panggilan IPC tak terpakai dimatikan: menonaktifkan koneksi latar belakang ke layanan Samsung yang tidak digunakan (Privacy Pass, Bixby App State, Parental Control, Continuity/Handoff).",
                "Ikon Kaca Baru dari Eatos (OneGlass)",
                "• Menambahkan pilihan ikon aplikasi ketiga: ikon kaca semi-transparan OneGlass karya Eatos yang menyatu rapi di atas wallpaper Anda.\n\n• Anda dapat memilih ikon baru sebelum patching di Morphe Manager: buka opsi «Change package and app name» (pengaturan nama paket) → «App icon» → «OneGlass (Eatos)».",
                "Perbaikan Tekan Lama Tombol Beranda",
                "• Memperbaiki tekan lama tombol Beranda untuk menutup tab latar belakang dan kembali ke halaman awal agar bekerja konsisten dengan nama paket kustom apa pun.",
                "Dari saya",
                "Proyek ini saya kembangkan dan rawat sepenuhnya gratis, sendiri, dan di waktu luang. Terima kasih banyak atas pengertian dan kesabarannya jika perbaikan atau ide baru butuh sedikit waktu lebih.\n\nJika menemukan bug atau punya saran, tempat terbaik adalah GitHub Issues. Terima kasih telah menggunakan SBrowserX! 😊",
                "Mengerti, terima kasih",
                "↓ Gulir ke bawah untuk melanjutkan",
                "Issues yang ditutup",
                "• #43: Memperbaiki tekan lama tombol Beranda (tutup tab latar belakang dan kembali ke halaman awal) untuk semua nama paket kustom.",
            };
            case "vi": return new String[] {
                
                "Có gì mới trong SBrowserX",
                "★ Tối ưu sâu tiến trình nền và mạng",
                "Đã dọn dẹp triệt để các tiến trình chạy nền thừa và yêu cầu mạng còn sót của Samsung giúp trình duyệt khởi động nhanh hơn, mở trang mượt hơn và tiết kiệm pin hơn.\n\n• Cắt bỏ yêu cầu mạng dư thừa: vô hiệu hóa hoàn toàn các kết nối nền tới sia.internet.apps.samsung.com và QuickAccess#backgroundInfoUrl vốn có thể làm chậm tải trang khi dùng chặn quảng cáo hoặc Private DNS.\n\n• Tắt bộ lập lịch và lỗi lặp: vô hiệu hóa bộ lập lịch thu thập dữ liệu SILoggingScheduler và xử lý triệt để lỗi cấu hình read_highlights_aloud.\n\n• Ngắt các lệnh gọi IPC không cần thiết: tắt kết nối nền tới các dịch vụ Samsung không sử dụng (Privacy Pass, Bixby App State, Parental Control, Continuity/Handoff).",
                "Biểu tượng kính mới từ Eatos (OneGlass)",
                "• Thêm lựa chọn biểu tượng ứng dụng thứ ba: biểu tượng kính bán trong suốt OneGlass của tác giả Eatos, hiển thị gọn gàng trực tiếp trên hình nền.\n\n• Bạn có thể chọn biểu tượng mới trước khi vá trong Morphe Manager: mở tùy chọn «Change package and app name» (cài đặt tên gói) → «App icon» → «OneGlass (Eatos)».",
                "Sửa lỗi nhấn giữ nút Trang chủ",
                "• Đã sửa tính năng nhấn giữ nút Trang chủ để đóng các thẻ nền và quay về trang bắt đầu, nay hoạt động ổn định với mọi tên gói tùy chỉnh.",
                "Từ tôi",
                "Dự án này được tôi phát triển và duy trì hoàn toàn miễn phí, một mình và trong thời gian rảnh. Cảm ơn bạn rất nhiều vì sự thông cảm và kiên nhẫn khi các bản sửa lỗi hoặc ý tưởng mới cần thêm chút thời gian.\n\nNếu bạn gặp lỗi hoặc muốn góp ý, nơi tốt nhất là GitHub Issues. Cảm ơn bạn đã dùng SBrowserX! 😊",
                "Đã hiểu, cảm ơn",
                "↓ Cuộn xuống cuối để tiếp tục",
                "Issues đã đóng",
                "• #43: Sửa lỗi nhấn giữ nút Trang chủ (đóng thẻ nền và về trang bắt đầu) khi dùng bất kỳ tên gói tùy chỉnh nào.",
            };
            case "nl": return new String[] {
                
                "Nieuw in SBrowserX",
                "★ Diepe optimalisatie van achtergrondprocessen en netwerk",
                "Overbodige achtergrondprocessen en resterende Samsung-netwerkverzoeken zijn grondig opgeschoond zodat de browser sneller start, pagina's vlotter opent en minder batterij verbruikt.\n\n• Resterende netwerkverzoeken verwijderd: achtergrondverbindingen naar sia.internet.apps.samsung.com en QuickAccess#backgroundInfoUrl zijn volledig uitgeschakeld om vertragingen met adblockers of Private DNS te voorkomen.\n\n• Planners en foutspam verwijderd: de telemetrieplanner SILoggingScheduler en herhaalde read_highlights_aloud-configuratiefouten zijn uitgeschakeld.\n\n• Onnodige IPC-aanroepen gestopt: ongebruikte Samsung-achtergrondservices (Privacy Pass, Bixby App State, Parental Control, Continuity/Handoff) zijn netjes uitgeschakeld.",
                "Nieuw glazen app-icoon van Eatos (OneGlass)",
                "• Een derde icoonoptie toegevoegd: het halftransparante OneGlass-icoon van Eatos dat strak direct over je achtergrond wordt weergegeven.\n\n• Je kiest het nieuwe icoon vóór het patchen in Morphe Manager: open de opties van «Change package and app name» (pakketnaam-instellingen) → «App icon» → «OneGlass (Eatos)».",
                "Lang indrukken van de Start-knop opgelost",
                "• Lang indrukken van de Start-knop om achtergrondtabbladen te sluiten en terug te keren naar de startpagina werkt nu betrouwbaar met elke aangepaste pakketnaam.",
                "Van mij",
                "Dit project ontwikkel en onderhoud ik volledig gratis, alleen en in mijn vrije tijd. Heel erg bedankt voor je begrip en geduld wanneer fixes of nieuwe ideeën iets meer tijd kosten.\n\nAls je een fout vindt of een idee hebt, is GitHub Issues de beste plek. Bedankt voor het gebruiken van SBrowserX! 😊",
                "Begrepen, bedankt",
                "↓ Scroll omlaag om door te gaan",
                "Gesloten issues",
                "• #43: Lang indrukken van de Start-knop (achtergrondtabbladen sluiten en terug naar startpagina) opgelost voor elke aangepaste pakketnaam.",
            };
            case "sw": return new String[] {
                
                "Mapya katika SBrowserX",
                "★ Uboreshaji wa Kina wa Michakato ya Nyuma na Mtandao",
                "Nimefanya usafishaji wa kina wa michakato isiyo ya lazima ya nyuma na maombi yaliyosalia ya mtandao ya Samsung ili kivinjari kifunguke haraka, tovuti zipakie kwa wepesi na betri idumu zaidi.\n\n• Maombi yaliyosalia ya mtandao yamezimwa: miunganisho ya nyuma kwenda sia.internet.apps.samsung.com na QuickAccess#backgroundInfoUrl imekatwa kabisa.\n\n• Ratiba na makosa ya mara kwa mara yameondolewa: SILoggingScheduler na makosa ya mara kwa mara ya read_highlights_aloud yamezimwa.\n\n• Huduma za IPC zisizotumika zimezimwa: Privacy Pass, Bixby App State, Parental Control na Continuity/Handoff zimeondolewa kwenye michakato ya nyuma.",
                "Aikoni Mpya ya Kioo kutoka Eatos (OneGlass)",
                "• Chaguo la tatu la aikoni ya programu limeongezwa: aikoni ya kioo nusu-angavu ya OneGlass iliyotengenezwa na Eatos.\n\n• Unaweza kuchagua aikoni mpya kabla ya kuweka viraka kwenye Morphe Manager: fungua «Change package and app name» → «App icon» → «OneGlass (Eatos)».",
                "Marekebisho ya Kubonyeza Muda Mrefu Kitufe cha Nyumbani",
                "• Kubonyeza kwa muda mrefu kitufe cha Nyumbani ili kufunga vichupo vya nyuma na kurudi kwenye ukurasa wa mwanzo sasa kunafanya kazi vizuri na jina lolote la kifurushi.",
                "Kutoka kwangu",
                "Mradi huu ninauendeleza na kuutunza bure kabisa, peke yangu na kwa muda wangu wa ziada. Asante sana kwa uelewa na uvumilivu wako pale marekebisho au mawazo mapya yanapochukua muda kidogo zaidi.\n\nUkipata hitilafu au una pendekezo, sehemu bora ni GitHub Issues. Asante kwa kutumia SBrowserX! 😊",
                "Nimeelewa, asante",
                "↓ Sogeza chini ili kuendelea",
                "Issues zilizofungwa",
                "• #43: Kubonyeza muda mrefu kitufe cha Nyumbani (kufunga vichupo vya nyuma na kurudi ukurasa wa mwanzo) kumerekebishwa kwa majina yote ya vifurushi.",
            };
            default: return new String[] {
                
                "What's New in SBrowserX",
                "★ Deep Background Process & Network Optimization",
                "Performed a deep cleanup of residual background processes and unnecessary Samsung network requests so the browser launches faster, opens pages more responsively, and uses less battery in the background.\n\n• Residual network requests stripped: completely blocked background connections to sia.internet.apps.samsung.com and QuickAccess#backgroundInfoUrl that could slow down page loads when using ad blockers or Private DNS.\n\n• Background schedulers & error spam removed: disabled the SILoggingScheduler telemetry scheduler and fixed the constant read_highlights_aloud config type-mismatch error spam.\n\n• Unused Samsung IPC calls disabled: cleanly turned off unused background service bindings (Privacy Pass, Bixby App State, Parental Control, Continuity/Handoff) that cannot run without Samsung's system signature.",
                "New Glass App Icon by Eatos (OneGlass)",
                "• Added a third app icon choice: the semi-transparent OneGlass icon by Eatos, rendered cleanly right over your wallpaper.\n\n• You can pick the new icon before patching in Morphe Manager: open the «Change package and app name» patch options → «App icon» → «OneGlass (Eatos)».",
                "Long-Press Home Button Fix",
                "• Fixed long-pressing the Home button to close background tabs and return to the Start Page so it works reliably with any custom package name.",
                "From me",
                "This project is developed and maintained completely free of charge, on my own and in my spare time. I truly appreciate your understanding and patience whenever fixes or new ideas take a little extra time.\n\nIf you find a bug or want to suggest a feature, the best place is GitHub Issues: social media and chats get too many notifications, making it easy to miss messages. Thank you for using SBrowserX and helping make it better! 😊",
                "Got it, thanks",
                "↓ Scroll down to continue",
                "Closed issues",
                "• #43: Fixed long-pressing the Home button (close background tabs & return to Start Page) across all custom package names.",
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
