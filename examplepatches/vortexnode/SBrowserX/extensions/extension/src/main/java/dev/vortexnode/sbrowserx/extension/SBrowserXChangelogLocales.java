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
                    "v1.4.6",
                    "Виджет погоды Hero, принудительный режим чтения, масштаб сайтов и закрытие последней вкладки",
                    "• Обновлён виджет погоды Hero с векторными иконками и опцией динамического фона, выровнена единая ширина элементов стартовой.\n\n• Добавлены принудительный режим чтения на любых сайтах, закрытие последней вкладки на стартовую и индивидуальный масштаб для каждого домена с сохранением в бэкап.\n\n• Выполнено полное дублирование настроек и бирюзовые индикаторы новинок. Закрыты issues: #24, #25, #32, #35."
                },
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
                    "v1.4.6",
                    "Віджет погоди Hero, примусовий режим читання, масштаб сайтів і закриття останньої вкладки",
                    "• Оновлено віджет погоди Hero з векторними іконками та опцією динамічного фону, вирівняно ширину елементів стартової.\n\n• Додано примусовий режим читання на будь-яких сайтах, закриття останньої вкладки на стартову та індивідуальний масштаб для кожного домену з бекапом.\n\n• Повне дублювання налаштувань і бірюзові індикатори. Закрито issues: #24, #25, #32, #35."
                },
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
                "v1.4.6",
                "Hero weather redesign, Force Reader Mode, Per-Site Zoom & Close Last Tab to Start Page",
                "• Refreshed Hero weather card with vector icons, dynamic weather background toggle, and unified Start Page width.\n\n• Added Force Reader Mode, Close Last Tab to Start Page, and Per-Site Zoom with local and Google Drive backup.\n\n• Full settings parity and turquoise new-feature indicators. Closed issues: #24, #25, #32, #35."
            },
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
                "★ Папки на стартовой в стиле One UI",
                "Стартовая страница SBrowserX получила полноценные папки для ярлыков, спроектированные в духе One UI 8.5/9.\n\nСоздавайте папки прямо на стартовой, переносите в них уже существующие сайты или выносите обратно, меняйте порядок и открывайте их плавной стеклянной карточкой по центру экрана с живым размытием фона.\n\nВсе папки, вложенные сайты, выбранные цвета с прозрачностью и недавние оттенки автоматически сохраняются в локальных резервных копиях и на Google Диске.",
                "Палитра One UI и долгое нажатие",
                "• Палитра цвета для каждой папки в стиле One UI: вкладка образцов цветов (сетка оттенков), 2D-спектр с отдельной регулировкой яркости, ползунок прозрачности, ручной ввод Hex, значения RGB, 5 недавно использовавшихся цветов и сброс на стандартное стекло в одно касание.\n\n• Долгое нажатие по любому свободному месту на стартовой странице теперь открывает быстрое стеклянное меню: можно мгновенно добавить сайт, создать папку или перейти в настройки стартовой, даже если кнопки «+» и «⚙» полностью скрыты для минималистичного экрана.\n\n• Умный контраст внутри папки: цвет заголовка, подписей и иконок в шапке (⊕, динамический кружок цвета и ⋮) автоматически подстраивается под яркость выбранного фона папки.",
                "Обновлённый стеклянный интерфейс",
                "• Адаптивная светлая и тёмная тема для всех всплывающих окон и папок на стартовой: плотное молочное стекло в светлом режиме и глубокое тёмное в ночном, чтобы интерфейс никогда не сливался с обоями.\n\n• Все тонкие символы заменены на чёткие векторные иконки в стиле One UI, а в окне редактирования ярлыка кнопка удаления вынесена в верхний угол, чтобы «Отмена» и «Сохранить» свободно помещались в одну строку на всех 20 языках.\n\n• Переименование и цвет папки разделены на отдельные пункты меню, а размытие фона больше не пропадает при переходах между диалогами. Закрыт issue #10.",
                "От меня",
                "Этот релиз я полностью посвятил стартовой странице и папкам, чтобы они ощущались не как сторонняя надстройка, а как родная часть One UI.\n\nСпасибо всем, кто тестирует сборки, присылает идеи и открывает issues на GitHub. Если заметишь мелочь или захочешь предложить улучшение, пиши в репозиторий! 😊",
                "Спасибо, всё понятно",
                "↓ Пролистайте список до конца",
            };
            case "uk": return new String[] {
                "Що нового в SBrowserX",
                "★ Папки на стартовій у стилі One UI",
                "Стартова сторінка SBrowserX отримала повноцінні папки для ярликів у дусі One UI 8.5/9.\n\nСтворюйте папки просто на стартовій, переносьте туди існуючі сайти або виносьте назад, змінюйте порядок і відкривайте їх плавною скляною карткою по центру екрана з живим розмиттям фону.\n\nУсі папки, сайти всередині, кольори з прозорістю та недавні відтінки автоматично зберігаються у локальних бекапах і на Google Диску.",
                "Палітра One UI та довге натискання",
                "• Палітра кольорів для кожної папки в стилі One UI: вкладка зразків, 2D-спектр із яскравістю, повзунок прозорості, ручний ввід Hex, RGB, 5 недавніх кольорів і скидання на стандартне скло в один дотик.\n\n• Довге натискання на будь-яке вільне місце стартової відкриває швидке скляне меню: можна миттєво додати сайт, створити папку або відкрити налаштування стартової, навіть якщо кнопки «+» і «⚙» приховані.\n\n• Розумний контраст усередині папки автоматично підбирає колір тексту та іконок шапки під яскравість фону папки.",
                "Оновлений скляний інтерфейс",
                "• Адаптивна світла та темна тема для всіх спливаючих вікон і папок: щільне молочне скло у світлому режимі та глибоке темне у нічному.\n\n• Чіткі векторні іконки One UI, оновлене вікно редагування ярлика без перенесення кнопок на всіх 20 мовах, розділені пункти «Перейменувати» і «Колір папки» та стабільне розмиття фону. Закрито issue #10.",
                "Від мене",
                "Цей реліз я повністю присвятив стартовій сторінці та папкам, щоб вони відчувалися як рідна частина One UI.\n\nДякую всім, хто тестує збірки та відкриває issues на GitHub! 😊",
                "Дякую, все зрозуміло",
                "↓ Прогорніть список до кінця",
            };
            case "es": return new String[] {
                "Novedades en SBrowserX",
                "★ Carpetas en la Página de inicio estilo One UI",
                "La Página de inicio de SBrowserX ahora incluye carpetas completas de accesos directos diseñadas al estilo de One UI 8.5/9.\n\nCrea carpetas directamente en el inicio, mueve sitios dentro o fuera, cambia el orden y ábrelas en una tarjeta de cristal centrada con desenfoque en vivo.\n\nTodas las carpetas, sitios, colores con opacidad y colores recientes se guardan automáticamente en las copias locales y de Google Drive.",
                "Selector de color One UI y pulsación larga",
                "• Selector de color One UI para cada carpeta: cuadrícula de muestras, espectro 2D con brillo, opacidad, Hex editable, valores RGB, 5 colores recientes y reinicio al cristal predeterminado.\n\n• Mantén pulsado cualquier espacio vacío en la Página de inicio para abrir un menú rápido de cristal y añadir un sitio, crear una carpeta o abrir los ajustes, incluso con los botones '+' y '⚙' ocultos.\n\n• Contraste adaptativo automático para textos e iconos dentro de cada carpeta.",
                "Interfaz de cristal mejorada",
                "• Tema claro y oscuro adaptativo en todas las ventanas y carpetas para que nunca se mezclen con el fondo.\n\n• Iconos vectoriales One UI, barra de Guardar y Cancelar en una sola línea en los 20 idiomas, opciones separadas de Renombrar y Color, y desenfoque continuo. Cierra el issue #10.",
                "De mi parte",
                "He dedicado este lanzamiento por completo a la Página de inicio y a las carpetas para que se sientan nativas de One UI.\n\nGracias a todos los que prueban compilaciones y abren issues en GitHub! 😊",
                "Entendido, gracias",
                "↓ Desplázate hasta el final",
            };
            case "pt": return new String[] {
                "Novidades no SBrowserX",
                "★ Pastas na Página inicial no estilo One UI",
                "A Página inicial do SBrowserX agora traz pastas completas de atalhos no estilo do One UI 8.5/9.\n\nCrie pastas direto na tela inicial, mova sites para dentro ou fora, reordene e abra tudo em um cartão de vidro central com desfoque ao vivo.\n\nTodas as pastas, sites, cores com opacidade e cores recentes são salvos automaticamente no backup local e no Google Drive.",
                "Seletor de cores One UI e toque longo",
                "• Seletor de cores One UI para pastas: amostras, espectro 2D com brilho, opacidade, Hex editável, RGB, 5 cores recentes e restauração para o vidro padrão em um toque.\n\n• Pressione e segure qualquer espaço vazio na Página inicial para abrir o menu rápido e adicionar um site, criar pasta ou abrir as configurações, mesmo com '+' e '⚙' ocultos.\n\n• Contraste adaptativo automático para textos e ícones dentro da pasta.",
                "Interface de vidro refinada",
                "• Tema claro e escuro adaptativo em todos os popups e pastas para ótima leitura sobre qualquer papel de parede.\n\n• Ícones vetoriais One UI, barra Salvar/Cancelar sem quebras nos 20 idiomas, Renomear e Cor separados e desfoque contínuo. Fecha o issue #10.",
                "De mim",
                "Dediquei esta versão inteira à Página inicial e às pastas para parecerem parte nativa do One UI.\n\nObrigado a todos que testam e abrem issues no GitHub! 😊",
                "Entendi, obrigado",
                "↓ Role até o final",
            };
            case "de": return new String[] {
                "Neu in SBrowserX",
                "★ Startseiten-Ordner im One UI Stil",
                "Die SBrowserX Startseite bietet jetzt vollständige Verknüpfungsordner im Stil von One UI 8.5/9.\n\nErstelle Ordner direkt auf der Startseite, verschiebe Websites hinein oder heraus, ordne sie neu und öffne sie als zentrierte Glaskarte mit Live-Unschärfe.\n\nAlle Ordner, Websites, Farben mit Deckkraft und zuletzt verwendete Farben werden automatisch lokal und in Google Drive gesichert.",
                "One UI Farbwähler & langes Drücken",
                "• Vollständiger One UI Farbwähler für Ordner: Farbfelder, 2D-Spektrum mit Helligkeit, Deckkraft-Regler, bearbeitbarer Hex-Wert, RGB, 5 letzte Farben und Reset auf Standardglas.\n\n• Langes Drücken auf eine freie Fläche der Startseite öffnet ein schnelles Glasmenü für Website hinzufügen, Ordner erstellen oder Startseiten-Einstellungen, auch wenn '+' und '⚙' ausgeblendet sind.\n\n• Adaptiver Kontrast passt Text und Symbole im Ordner automatisch an die Hintergrundhelligkeit an.",
                "Verfeinerte Glas-Oberfläche",
                "• Adaptives helles und dunkles Glas für alle Popups und Ordner.\n\n• Klare One UI Vektorsymbole, zweispaltige Speichern/Abbrechen-Leiste ohne Umbruch in allen 20 Sprachen, getrenntes Umbenennen und Ordnerfarbe sowie durchgehende Unschärfe. Schließt Issue #10.",
                "Von mir",
                "Ich habe dieses gesamte Update der Startseite und den Ordnern gewidmet, damit sie sich wie ein echter Teil von One UI anfühlen.\n\nDanke an alle, die testen und Issues auf GitHub melden! 😊",
                "Verstanden, danke",
                "↓ Bis zum Ende scrollen",
            };
            case "fr": return new String[] {
                "Nouveautés de SBrowserX",
                "★ Dossiers de la page d'accueil style One UI",
                "La page d'accueil de SBrowserX intègre désormais de vrais dossiers de raccourcis dans le style One UI 8.5/9.\n\nCréez des dossiers directement sur l'accueil, déplacez des sites dedans ou dehors, réorganisez-les et ouvrez-les dans une carte en verre centrée avec flou d'arrière-plan.\n\nTous les dossiers, sites, couleurs avec opacité et couleurs récentes sont sauvegardés localement et sur Google Drive.",
                "Sélecteur de couleur One UI et appui long",
                "• Sélecteur de couleur One UI pour chaque dossier : nuancier, spectre 2D avec luminosité, opacité, code Hex modifiable, RGB, 5 couleurs récentes et réinitialisation en un geste.\n\n• Un appui long sur un espace vide de la page d'accueil ouvre un menu rapide en verre pour ajouter un site, créer un dossier ou ouvrir les réglages, même si '+' et '⚙' sont masqués.\n\n• Contraste adaptatif automatique des textes et icônes selon le fond du dossier.",
                "Interface en verre affinée",
                "• Thème clair et sombre adaptatif pour toutes les fenêtres et dossiers.\n\n• Icônes vectorielles One UI, boutons Enregistrer/Annuler sur une seule ligne dans les 20 langues, actions Renommer et Couleur séparées et flou continu. Ferme l'issue #10.",
                "De ma part",
                "J'ai entièrement dédié cette version à la page d'accueil et aux dossiers pour qu'ils s'intègrent naturellement à One UI.\n\nMerci à tous ceux qui testent et ouvrent des issues sur GitHub ! 😊",
                "Compris, merci",
                "↓ Faites défiler jusqu'en bas",
            };
            case "it": return new String[] {
                "Novità in SBrowserX",
                "★ Cartelle nella Pagina iniziale in stile One UI",
                "La Pagina iniziale di SBrowserX include ora cartelle complete per le scorciatoie in stile One UI 8.5/9.\n\nCrea cartelle direttamente nella home, sposta i siti dentro o fuori, riordinali e aprile in una scheda di vetro centrale con sfocatura in tempo reale.\n\nTutte le cartelle, i siti, i colori con opacità e i colori recenti vengono salvati nei backup locali e su Google Drive.",
                "Selettore colori One UI e pressione prolungata",
                "• Selettore colori One UI per cartelle: campioni, spettro 2D con luminosità, opacità, Hex modificabile, RGB, 5 colori recenti e ripristino rapido al vetro predefinito.\n\n• Tieni premuto su uno spazio vuoto della Pagina iniziale per aprire il menu rapido e aggiungere un sito, creare una cartella o aprire le impostazioni anche con '+' e '⚙' nascosti.\n\n• Contrasto adattivo automatico per testi e icone della cartella.",
                "Interfaccia in vetro perfezionata",
                "• Tema chiaro e scuro adattivo per tutti i popup e le cartelle.\n\n• Icone vettoriali One UI, barra Salva/Annulla pulita in tutte le 20 lingue, Rinomina e Colore separati e sfocatura continua. Chiude l'issue #10.",
                "Da parte mia",
                "Ho dedicato questo intero aggiornamento alla Pagina iniziale e alle cartelle per renderle parte nativa di One UI.\n\nGrazie a tutti per i test e gli issues su GitHub! 😊",
                "Capito, grazie",
                "↓ Scorri fino in fondo",
            };
            case "pl": return new String[] {
                "Co nowego w SBrowserX",
                "★ Foldery na Stronie startowej w stylu One UI",
                "Strona startowa SBrowserX zyskała pełnoprawne foldery skrótów w stylu One UI 8.5/9.\n\nTwórz foldery bezpośrednio na starcie, przenoś witryny do środka lub na zewnątrz, zmieniaj kolejność i otwieraj je w wyśrodkowanej szklanej karcie z rozmyciem tła.\n\nWszystkie foldery, witryny, kolory z przezroczystością i ostatnie kolory zapisują się automatycznie w kopii lokalnej i na Google Drive.",
                "Paleta One UI i długie przytrzymanie",
                "• Paleta kolorów One UI dla folderów: siatka próbek, spektrum 2D z jasnością, suwak przezroczystości, edytowalny Hex, RGB, 5 ostatnich kolorów i reset do domyślnego szkła.\n\n• Długie przytrzymanie pustego miejsca na Stronie startowej otwiera szybkie menu dodawania witryny, tworzenia folderu i ustawień nawet po ukryciu przycisków '+' i '⚙'.\n\n• Inteligentny kontrast automatycznie dopasowuje kolor tekstu i ikon w folderze.",
                "Ulepszony szklany interfejs",
                "• Adaptacyjny jasny i ciemny motyw szkła dla wszystkich okien i folderów.\n\n• Wyraźne ikony wektorowe One UI, szeroki pasek Zapisz/Anuluj bez zawijania w 20 językach, rozdzielone Zmień nazwę i Kolor folderu oraz ciągłe rozmycie tła. Zamyka issue #10.",
                "Ode mnie",
                "To wydanie w całości poświęciłem Stronie startowej i folderom, aby wyglądały jak natywna część One UI.\n\nDziękuję wszystkim za testy i issues na GitHubie! 😊",
                "Rozumiem, dzięki",
                "↓ Przewiń do końca",
            };
            case "tr": return new String[] {
                "SBrowserX Yenilikleri",
                "★ One UI Tarzı Başlangıç Sayfası Klasörleri",
                "SBrowserX Başlangıç Sayfası artık One UI 8.5/9 tarzında tam kısayol klasörlerine sahip.\n\nDoğrudan başlangıçta klasör oluştur, siteleri içeri veya dışarı taşı, sırala ve canlı arka plan bulanıklığıyla ortada açılan cam kartta görüntüle.\n\nTüm klasörler, siteler, opaklıklı renkler ve son kullanılan renkler yerel ve Google Drive yedeklerine otomatik dahil edilir.",
                "One UI Renk Seçici ve Uzun Basma",
                "• Klasörler için tam One UI renk seçici: örnekler ızgarası, parlaklık ayarlı 2D spektrum, opaklık kaydırıcısı, düzenlenebilir Hex, RGB, son 5 renk ve varsayılan cama tek dokunuşla sıfırlama.\n\n• '+' ve '⚙' düğmeleri gizli olsa bile Başlangıç Sayfasında boş bir alana uzun basarak site ekleme, klasör oluşturma veya ayarlar menüsünü açabilirsin.\n\n• Uyarlanabilir kontrast, klasör içi metin ve başlık simgelerini arka plana göre otomatik ayarlar.",
                "Yenilenen Cam Arayüz",
                "• Tüm açılır pencereler ve klasörler için uyarlanabilir açık/koyu cam teması.\n\n• Keskin One UI vektör simgeleri, 20 dilde taşmayan Kaydet/İptal çubuğu, ayrılmış Yeniden Adlandır ve Klasör Rengi menüsü ve kesintisiz bulanıklık. Issue #10 kapatıldı.",
                "Benden",
                "Bu sürümü tamamen Başlangıç Sayfasına ve klasörlere ayırdım ki One UI'ın doğal bir parçası gibi hissettirsin.\n\nTest eden ve GitHub'da issue açan herkese teşekkürler! 😊",
                "Anladım, teşekkürler",
                "↓ Devam etmek için aşağı kaydırın",
            };
            case "ar": return new String[] {
                "الجديد في SBrowserX",
                "★ مجلدات صفحة البداية بأسلوب One UI",
                "تضم صفحة البداية في SBrowserX الآن مجلدات اختصارات كاملة بأسلوب One UI 8.5/9.\n\nأنشئ مجلدات مباشرة على صفحة البداية وانقل المواقع داخلها أو خارجها وافتحها في بطاقة زجاجية مركزية مع تمويه حي للخلفية.\n\nيتم حفظ جميع المجلدات والمواقع والألوان والشفافية تلقائياً في النسخ الاحتياطي المحلي وGoogle Drive.",
                "منتقي ألوان One UI والضغط المطول",
                "• منتقي ألوان One UI كامل للمجلدات: عينات الألوان، طيف ثنائي الأبعاد مع السطوع، شريط الشفافية، Hex قابل للتعديل، RGB، آخر 5 ألوان، وإعادة ضبط سريعة.\n\n• الضغط المطول على أي مساحة فارغة في صفحة البداية يفتح قائمة سريعة لإضافة موقع أو إنشاء مجلد أو فتح الإعدادات حتى عند إخفاء أزرار '+' و '⚙'.\n\n• تباين ذكي يضبط لون النص والأيقونات تلقائياً حسب خلفية المجلد.",
                "تحسينات الواجهة الزجاجية",
                "• مظهر زجاجي فاتح وداكن متكيف لجميع النوافذ والمجلدات مع أيقونات One UI متجهة، وفصل إعادة التسمية عن لون المجلد، وتمويه مستمر دون انقطاع.\n\n• يغلق issue #10 على GitHub.",
                "مني",
                "خصصت هذا الإصدار بالكامل لصفحة البداية والمجلدات لتبدو كجزء أصيل من One UI.\n\nشكراً لكل من يختبر الإصدارات ويفتح issues على GitHub! 😊",
                "حسناً، شكراً",
                "↓ مرر للأسفل للمتابعة",
            };
            case "fa": return new String[] {
                "تغییرات جدید SBrowserX",
                "★ پوشه های صفحه شروع به سبک One UI",
                "صفحه شروع SBrowserX اکنون دارای پوشه های کامل میانبر به سبک One UI 8.5/9 است.\n\nپوشه ها را مستقیم در صفحه شروع بسازید، سایت ها را جابه جا کنید و با کارت شیشه ای وسط صفحه و محوشدگی زنده باز کنید.\n\nتمام پوشه ها، سایت ها و رنگ ها به صورت خودکار در پشتیبان محلی و Google Drive ذخیره می شوند.",
                "انتخابگر رنگ One UI و لمس طولانی",
                "• انتخابگر رنگ کامل One UI: نمونه رنگ ها، طیف دو بعدی با روشنایی، شفافیت، کد Hex، مقادیر RGB، 5 رنگ اخیر و بازنشانی سریع.\n\n• لمس طولانی روی فضای خالی صفحه شروع منوی سریع افزودن سایت، ساخت پوشه و تنظیمات را حتی هنگام مخفی بودن دکمه های '+' و '⚙' باز می کند.\n\n• کنتراست هوشمند رنگ متن و آیکون های داخل پوشه را خودکار تنظیم می کند.",
                "رابط شیشه ای بهبود یافته",
                "• تم روشن و تاریک تطبیقی برای تمام پنجره ها و پوشه ها، آیکون های برداری One UI، جداسازی تغییر نام و رنگ پوشه و محوشدگی پیوسته.\n\n• issue #10 بسته شد.",
                "از طرف من",
                "این نسخه را به طور کامل به صفحه شروع و پوشه ها اختصاص دادم تا حس بومی One UI داشته باشد.\n\nاز همه کسانی که تست می کنند و در GitHub issue ثبت می کنند ممنونم! 😊",
                "متوجه شدم، ممنون",
                "↓ برای ادامه به پایین بکشید",
            };
            case "hi": return new String[] {
                "SBrowserX में नया क्या है",
                "★ One UI स्टाइल स्टार्ट पेज फ़ोल्डर",
                "SBrowserX स्टार्ट पेज में अब One UI 8.5/9 स्टाइल के पूर्ण शॉर्टकट फ़ोल्डर हैं।\n\nसीधे स्टार्ट पेज पर फ़ोल्डर बनाएँ, साइट्स को अंदर या बाहर ले जाएँ और लाइव बैकड्रॉप ब्लर के साथ बीच में खुलने वाले ग्लास कार्ड में देखें।\n\nसभी फ़ोल्डर, साइट्स, रंग और पारदर्शिता लोकल और Google Drive बैकअप में अपने आप सेव होते हैं।",
                "One UI कलर पिकर और लॉन्ग-प्रेस मेनू",
                "• फ़ोल्डर के लिए पूरा One UI कलर पिकर: स्वॉच ग्रिड, ब्राइटनेस के साथ 2D स्पेक्ट्रम, ओपैसिटी स्लाइडर, Hex, RGB, 5 हाल के रंग और वन-टैप रीसेट।\n\n• स्टार्ट पेज पर किसी भी खाली जगह पर लॉन्ग-प्रेस करके साइट जोड़ें, फ़ोल्डर बनाएँ या सेटिंग्स खोलें, भले ही '+' और '⚙' बटन छिपे हों।\n\n• स्मार्ट कॉन्ट्रास्ट फ़ोल्डर के अंदर टेक्स्ट और आइकन का रंग अपने आप एडजस्ट करता है।",
                "बेहतर ग्लास इंटरफ़ेस",
                "• सभी पॉपअप और फ़ोल्डरों के लिए अनुकूली लाइट और डार्क ग्लास थीम, One UI वेक्टर आइकन, अलग Rename और Folder Color विकल्प और निरंतर बैकड्रॉप ब्लर।\n\n• GitHub issue #10 बंद किया गया।",
                "मेरी ओर से",
                "मैंने यह पूरा अपडेट स्टार्ट पेज और फ़ोल्डरों को समर्पित किया है ताकि वे One UI का असली हिस्सा लगें।\n\nटेस्ट करने और GitHub पर issues खोलने वाले सभी लोगों का धन्यवाद! 😊",
                "समझ गया, धन्यवाद",
                "↓ जारी रखने के लिए नीचे स्क्रॉल करें",
            };
            case "zh": return new String[] {
                "SBrowserX 更新内容",
                "★ One UI 风格起始页文件夹",
                "SBrowserX 起始页现已支持 One UI 8.5/9 风格的完整快捷方式文件夹。\n\n可直接在起始页创建文件夹、自由移入或移出网站、调整排序，并以居中展开的毛玻璃卡片与实时背景模糊打开。\n\n所有文件夹、网站、自定义颜色与透明度及最近颜色都会自动同步到本地与 Google Drive 备份。",
                "One UI 调色板与长按快捷菜单",
                "• 完整的 One UI 文件夹调色板：色板网格、带亮度滑块的 2D 色谱、透明度滑块、可编辑 Hex、RGB 数值、5 个最近使用颜色以及一键重置。\n\n• 长按起始页任意空白处即可弹出玻璃快捷菜单，快速添加网站、新建文件夹或进入起始页设置，即使隐藏了「+」和「⚙」按钮也同样方便。\n\n• 文件夹内标题与顶栏图标会根据背景亮度自动适配对比度。",
                "玻璃界面全面打磨",
                "• 所有弹窗与文件夹均支持自适应浅色/深色毛玻璃主题、全新 One UI 矢量图标、重命名与颜色菜单分离以及连续不中断的背景模糊。\n\n• 关闭 GitHub issue #10。",
                "来自开发者",
                "本次版本我全部投入在起始页与文件夹体验上，让它们像 One UI 原生组件一样自然顺手。\n\n感谢所有测试并在 GitHub 提交 issues 的朋友！😊",
                "知道了，谢谢",
                "↓ 向下滚动继续",
            };
            case "ja": return new String[] {
                "SBrowserX の新機能",
                "★ One UI スタイルのスタートページフォルダ",
                "SBrowserX のスタートページに One UI 8.5/9 スタイルのショートカットフォルダを追加しました。\n\nスタートページ上でフォルダ作成、サイトの移動、並べ替えができ、ライブ背景ブラー付きの中央ガラスカードで開けます。\n\nフォルダやサイト、色・透明度、最近使った色はローカルおよび Google Drive バックアップに自動保存されます。",
                "One UI カラーピッカーと長押しメニュー",
                "• One UI 準拠のカラーピッカー：スウォッチ、明るさ付き 2D スペクトル、不透明度スライダー、Hex 編集、RGB、最近使った 5 色、ワンタップリセット。\n\n• 「+」「⚙」ボタンを非表示にしていても、スタートページの空きスペースを長押しすればサイト追加・フォルダ作成・設定へすぐアクセスできます。\n\n• フォルダ背景の明るさに応じて文字やアイコンのコントラストを自動調整します。",
                "洗練されたガラス UI",
                "• 全ポップアップとフォルダがライト/ダークテーマに適応し、One UI ベクターアイコン、名前変更と色の分離、途切れない背景ブラーを実現しました。\n\n• GitHub issue #10 をクローズします。",
                "私から",
                "今回のアップデートはスタートページとフォルダの完成度に全力を注ぎました。\n\nテストや GitHub での issues 報告ありがとうございます！😊",
                "了解しました",
                "↓ 下までスクロールしてください",
            };
            case "ko": return new String[] {
                "SBrowserX 새로운 기능",
                "★ One UI 스타일 시작 페이지 폴더",
                "SBrowserX 시작 페이지에 One UI 8.5/9 스타일의 바로가기 폴더를 추가했습니다.\n\n시작 페이지에서 폴더 생성, 사이트 이동, 순서 변경이 가능하며 실시간 배경 블러가 적용된 중앙 글래스 카드로 열립니다.\n\n모든 폴더, 사이트, 투명도 포함 색상 및 최근 색상은 로컬과 Google Drive 백업에 자동 포함됩니다.",
                "One UI 색상 선택기 및 길게 누르기",
                "• One UI 폴더 색상 선택기: 견본 그리드, 밝기 슬라이더가 포함된 2D 스펙트럼, 투명도 슬라이더, Hex 입력, RGB, 최근 색상 5개 및 기본 글래스 초기화.\n\n• '+' 및 '⚙' 버튼을 숨겨도 시작 페이지 빈 공간을 길게 눌러 사이트 추가, 폴더 만들기, 설정을 바로 열 수 있습니다.\n\n• 폴더 배경 밝기에 따라 제목과 헤더 아이콘 대비가 자동 조정됩니다.",
                "향상된 글래스 인터페이스",
                "• 모든 팝업과 폴더에 라이트/다크 적응형 글래스, 선명한 One UI 벡터 아이콘, 이름 변경과 색상 분리 메뉴, 끊김 없는 배경 블러를 적용했습니다.\n\n• GitHub issue #10 해결.",
                "개발자 한마디",
                "이번 릴리스는 시작 페이지와 폴더가 One UI의 기본 기능처럼 느껴지도록 집중해서 만들었습니다.\n\n테스트와 GitHub issues 제보에 감사드립니다! 😊",
                "확인했습니다",
                "↓ 계속하려면 아래로 스크롤하세요",
            };
            case "id": return new String[] {
                "Yang Baru di SBrowserX",
                "★ Folder Halaman Awal Gaya One UI",
                "Halaman Awal SBrowserX kini memiliki folder pintasan lengkap bergaya One UI 8.5/9.\n\nBuat folder langsung di Halaman Awal, pindahkan situs masuk atau keluar, atur urutan, dan buka dalam kartu kaca di tengah dengan blur latar langsung.\n\nSemua folder, situs, warna dengan opasitas, dan warna terbaru otomatis tersimpan di cadangan lokal dan Google Drive.",
                "Pemilih Warna One UI & Tekan Lama",
                "• Pemilih warna folder One UI lengkap: contoh warna, spektrum 2D dengan kecerahan, opasitas, Hex, RGB, 5 warna terbaru, dan reset cepat.\n\n• Tekan lama area kosong mana pun di Halaman Awal untuk membuka menu cepat tambah situs, buat folder, atau pengaturan meski tombol '+' dan '⚙' disembunyikan.\n\n• Kontras adaptif otomatis menyesuaikan teks dan ikon di dalam folder.",
                "Antarmuka Kaca yang Disempurnakan",
                "• Tema kaca terang dan gelap adaptif untuk semua popup dan folder, ikon vektor One UI, pemisahan menu Ubah Nama dan Warna Folder, serta blur latar tanpa putus.\n\n• Menutup issue GitHub #10.",
                "Dari Saya",
                "Saya mendedikasikan rilis ini sepenuhnya untuk Halaman Awal dan folder agar terasa asli seperti One UI.\n\nTerima kasih untuk semua yang menguji dan membuka issues di GitHub! 😊",
                "Mengerti, terima kasih",
                "↓ Gulir ke bawah untuk melanjutkan",
            };
            case "vi": return new String[] {
                "Tính năng mới trong SBrowserX",
                "★ Thư mục Trang bắt đầu phong cách One UI",
                "Trang bắt đầu SBrowserX nay có thư mục lối tắt đầy đủ theo phong cách One UI 8.5/9.\n\nTạo thư mục ngay trên Trang bắt đầu, di chuyển trang web vào hoặc ra, sắp xếp lại và mở bằng thẻ kính ở giữa màn hình với làm mờ nền trực tiếp.\n\nMọi thư mục, trang web, màu sắc và độ mờ đều tự động lưu trong sao lưu cục bộ và Google Drive.",
                "Bảng màu One UI & Nhấn giữ",
                "• Bảng màu thư mục One UI đầy đủ: mẫu màu, quang phổ 2D kèm độ sáng, thanh độ mờ, chỉnh sửa Hex, RGB, 5 màu gần đây và đặt lại nhanh.\n\n• Nhấn giữ vùng trống bất kỳ trên Trang bắt đầu để mở menu nhanh thêm trang web, tạo thư mục hoặc mở cài đặt ngay cả khi đã ẩn nút '+' và '⚙'.\n\n• Độ tương phản thông minh tự điều chỉnh chữ và biểu tượng trong thư mục.",
                "Giao diện kính tinh chỉnh",
                "• Giao diện kính sáng/tối thích ứng cho mọi cửa sổ bật lên và thư mục, biểu tượng vector One UI sắc nét, tách riêng Đổi tên và Màu thư mục, làm mờ nền liền mạch.\n\n• Đóng issue GitHub #10.",
                "Từ tôi",
                "Tôi dành trọn bản cập nhật này cho Trang bắt đầu và thư mục để mang lại cảm giác tự nhiên như One UI.\n\nCảm ơn mọi người đã thử nghiệm và gửi issues trên GitHub! 😊",
                "Đã hiểu, cảm ơn",
                "↓ Cuộn xuống để tiếp tục",
            };
            case "nl": return new String[] {
                "Nieuw in SBrowserX",
                "★ Startpaginamappen in One UI-stijl",
                "De SBrowserX Startpagina heeft nu volledige snelkoppelingsmappen in de stijl van One UI 8.5/9.\n\nMaak mappen direct op de startpagina, verplaats sites in of uit mappen en open ze in een gecentreerde glaskaart met live achtergrondvervaging.\n\nAlle mappen, sites, kleuren met dekking en recente kleuren worden automatisch opgenomen in lokale en Google Drive back-ups.",
                "One UI-kleurkiezer & lang indrukken",
                "• Volledige One UI-kleurkiezer: stalenraster, 2D-spectrum met helderheid, dekkingsregelaar, bewerkbare Hex, RGB, 5 recente kleuren en directe reset.\n\n• Houd een lege plek op de startpagina lang ingedrukt voor een snelmenu om een site toe te voegen, een map te maken of instellingen te openen, ook als '+' en '⚙' verborgen zijn.\n\n• Adaptief contrast past tekst en pictogrammen automatisch aan de mapkleur aan.",
                "Verfijnde glasinterface",
                "• Adaptieve lichte en donkere glasstijl voor alle pop-ups en mappen, strakke One UI-vectorpictogrammen, gescheiden Hernoemen en Mapkleur en ononderbroken vervaging.\n\n• Sluit GitHub issue #10.",
                "Van mij",
                "Ik heb deze hele release gewijd aan de startpagina en mappen zodat ze aanvoelen als een echt onderdeel van One UI.\n\nBedankt aan iedereen die test en issues opent op GitHub! 😊",
                "Begrepen, bedankt",
                "↓ Scroll omlaag om door te gaan",
            };
            case "sw": return new String[] {
                "Mapya katika SBrowserX",
                "★ Folda za Ukurasa wa Mwanzo za One UI",
                "Ukurasa wa Mwanzo wa SBrowserX sasa una folda kamili za njia za mkato kwa mtindo wa One UI 8.5/9.\n\nUnda folda moja kwa moja, hamisha tovuti ndani au nje na ufungue kwenye kadi ya kioo katikati yenye ukungu wa moja kwa moja.\n\nFolda zote, tovuti na rangi huhifadhiwa kiotomatiki kwenye nakala rudufu za ndani na Google Drive.",
                "Kichagua Rangi cha One UI na Kubonyeza Muda Mrefu",
                "• Kichagua rangi kamili cha One UI: sampuli za rangi, wigo wa 2D wenye mwangaza, uwazi, Hex, RGB, rangi 5 za hivi karibuni na kurejesha haraka.\n\n• Bonyeza kwa muda mrefu nafasi tupu kwenye Ukurasa wa Mwanzo kufungua menyu ya haraka ya kuongeza tovuti, kuunda folda au kufungua mipangilio hata vitufe '+' na '⚙' vikiwa vimefichwa.\n\n• Utofautishaji mahiri hurekebisha maandishi na aikoni ndani ya folda kiotomatiki.",
                "Mwonekano Bora wa Kioo",
                "• Mandhari ya kioo nyepesi na nyeusi kwa madirisha na folda zote, aikoni za vekta za One UI, kutenganisha Badili jina na Rangi ya folda, na ukungu endelevu.\n\n• Inafunga issue #10 ya GitHub.",
                "Kutoka Kwangu",
                "Nimeweka toleo hili lote kwa Ukurasa wa Mwanzo na folda ili zihisi kama sehemu halisi ya One UI.\n\nAsante kwa wote wanaofanya majaribio na kufungua issues kwenye GitHub! 😊",
                "Nimeelewa, asante",
                "↓ Sogeza chini kuendelea",
            };
            default: return new String[] {
                "What's New in SBrowserX",
                "★ One UI Start Page Folders",
                "The SBrowserX Start Page now features full shortcut folders crafted in the style of One UI 8.5/9.\n\nCreate folders right on the Start Page, move existing sites in or out, reorder them freely, and open folders in a smooth center-expanding glass card with live backdrop blur.\n\nEvery folder, nested site, custom color with opacity, and recent swatch is automatically preserved in both local and Google Drive backups.",
                "One UI Color Picker & Long-Press Menu",
                "• Full One UI folder color picker: Swatches grid, 2D Color Spectrum with a dedicated brightness slider, opacity slider with checkerboard preview, editable Hex, RGB values, 5 recently used colors, and one-tap reset to default glass.\n\n• Long-press any empty space on the Start Page to open a quick glass menu to add a site, create a folder, or jump straight into Start Page settings, even when the '+' and '⚙' buttons are hidden for a minimalist screen.\n\n• Adaptive contrast inside folders automatically tunes titles, labels, and header icons (⊕, dynamic color ring, and ⋮) to stay crisp against any folder background.",
                "Refined Glass UI & Polish",
                "• Adaptive Light and Dark glass styling across all Start Page popups and folders so dialogs never blend into wallpapers.\n\n• Crisp One UI vector icons throughout, a clean two-button Save and Cancel bar that never wraps across all 20 languages, separated Rename and Folder Color actions, and uninterrupted backdrop blur across dialog transitions.\n\n• Closes GitHub issue #10.",
                "From Me",
                "I dedicated this entire release to the Start Page and folders so they feel like a native part of One UI rather than an add-on.\n\nThank you to everyone testing builds, sharing ideas, and opening issues on GitHub. If you spot anything or want to suggest an improvement, feel free to open an issue in the repository! 😊",
                "Got it, thanks",
                "↓ Scroll down to continue",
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
