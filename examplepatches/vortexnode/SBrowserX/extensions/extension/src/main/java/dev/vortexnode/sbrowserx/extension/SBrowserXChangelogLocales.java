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
                "★ Стартовая страница, строка поиска, погода и обои Samsung",
                "Верхняя поисковая строка в стандартном макете\n• Починил пропавшую поисковую строку на фирменной стартовой странице SBrowserX, когда выбран стандартный макет (адресная строка сверху): теперь между погодой и ярлыками отображается аккуратная стеклянная строка поиска в стиле One UI, которая по тапу сразу открывает ввод адреса.\n\nПереключение на стоковую стартовую Samsung\n• Добавил в раздел «Домашняя страница» живой тумблер «Фирменная стартовая SBrowserX». Выключаете его, и в 1 тап возвращается родная стартовая страница Samsung вместе с её настройками (и по шестерёнке в «Домашней странице», и по кнопке на самой стартовой). Обратно можно вернуться так же в 1 тап.\n\nОбои и цвета Samsung для фирменной стартовой SBrowserX\n• Добавил «Обои и цвета Samsung» прямо в «Источник обоев» фирменной стартовой страницы SBrowserX: теперь можно выбирать любые фоны из встроенной галереи Samsung («Рекомендуемые» и «Цвета») и использовать их вместе с ярлыками, погодой и стеклом SBrowserX.\n\nПрогноз по часам и по дням в крупном виджете погоды\n• Добавил в настройки виджета погоды пункт «Прогноз (крупный виджет)»: когда выбран крупный макет (Hero), можно включить прогноз по часам, по дням, оба сразу или оставить только текущую погоду.",
                "Стабильность расширений, светлая тема и улучшения",
                "Исправление вылета при обновлении расширений\n• Устранил критический краш браузера при фоновом автообновлении расширений из Chrome Web Store (например, uBlock Origin Lite и др.): теперь обновления расширений скачиваются и применяются штатно без вылетов.\n\nПолировка светлой темы, статус-бара и компактного макета\n• Вернул блюр статус-бара при вводе адреса в компактном режиме, починил бесшовное отображение обоев и AMOLED на панели навигации (и на кнопках, и на жестах), исправил контраст значков статус-бара во всех 3 макетах на стартовой и на сайтах, а также поднял читаемость светлого молочного стекла в панелях, боковом меню и окне «Дополнения» поверх тёмных обоев.\n\nЯрлыки в адресной строке и история версий\n• По нажатию на ярлык в выпадающей карточке адресной строки режим ввода URL, блюр и клавиатура теперь закрываются автоматически. Ниже в этом окне добавил сворачиваемую историю прошлых версий (v1.4.4..v1.4.1).",
                "Решённые issues на GitHub",
                "• В этом обновлении решены и закрываются issues: #16, #18, #19, #23.",
                "От автора проекта",
                "SBrowserX разрабатывается и поддерживается полностью бесплатно, своими силами и в свободное время. Буду очень благодарен за понимание и терпение, если на исправления или новые идеи уходит чуть больше времени.\n\nЕсли вы нашли ошибку или хотите предложить новую функцию, лучше всего писать в Issues на GitHub: в соцсетях и чатах приходит слишком много уведомлений, поэтому там легко что-то упустить. Спасибо, что пользуетесь SBrowserX и помогаете делать его лучше! 😊",
                "Спасибо, всё понятно",
                "↓ Пролистайте список до конца",
            };
            case "uk": return new String[] {
                "Що нового в SBrowserX",
                "★ Стартова сторінка, рядок пошуку, погода та шпалери Samsung",
                "• Повернув скляний рядок пошуку One UI на фірмовій стартовій сторінці SBrowserX у стандартному верхньому макеті.\n• Додав у «Домашню сторінку» живий перемикач «Фірмова стартова SBrowserX» для миттєвого повернення рідної стартової Samsung.\n• Додав «Шпалери та кольори Samsung» у джерела шпалер фірмової стартової сторінки SBrowserX.\n• Додав погодинний і денний прогноз у великому віджеті погоди (Hero) з вибором у налаштуваннях.",
                "Стабільність розширень, світла тема та покращення",
                "• Виправив критичний збій браузера під час фонового оновлення розширень із Chrome Web Store (зокрема uBlock Origin Lite).\n• Повернув розмиття статус-бара в компактному режимі, виправив безшовну панель навігації (шпалери та AMOLED), контраст іконок статус-бара та читабельність світлого скла панелей, меню та вікна «Доповнення».\n• Автозакриття адресного рядка після натискання ярлика та розгортувана історія версій нижче.",
                "Вирішені issues на GitHub",
                "• У цьому оновленні вирішено та закрито issues: #16, #18, #19, #23.",
                "Від автора проєкту",
                "SBrowserX розробляється та підтримується повністю безкоштовно, власними силами й у вільний час. Буду вдячний за розуміння і терпіння.\n\nЯкщо знайшли помилку або маєте ідею, найкраще писати в Issues на GitHub. Дякую, що користуєтеся SBrowserX! 😊",
                "Дякую, все зрозуміло",
                "↓ Прогорніть список до кінця",
            };
            case "es": return new String[] {
                "Novedades en SBrowserX",
                "★ Página de inicio SBrowserX, barra de búsqueda, clima y fondos Samsung",
                "• Restauré la barra de búsqueda en la Página de inicio de SBrowserX para el diseño estándar superior.\n• Añadí un interruptor en Página de inicio para volver a la página de inicio original de Samsung en un toque.\n• Añadí 'Fondos y colores de Samsung' como fuente para la Página de inicio de SBrowserX.\n• Añadí pronóstico por horas y por días en el widget de clima grande (Hero), configurable en ajustes.",
                "Estabilidad de extensiones, tema claro y mejoras",
                "• Corregí un cierre crítico al actualizar extensiones de Chrome Web Store en segundo plano (como uBlock Origin Lite).\n• Restauré el desenfoque de la barra de estado en modo compacto, corregí la barra de navegación (fondos y AMOLED), el contraste de iconos y el cristal claro en paneles, menú y ventana de Extensiones.\n• Cierre automático al pulsar un acceso en la barra de direcciones e historial desplegable de versiones.",
                "Issues resueltos en GitHub",
                "• Esta actualización resuelve y cierra los issues: #16, #18, #19, #23.",
                "Del desarrollador",
                "Desarrollo y mantengo SBrowserX gratis en mi tiempo libre. Si encuentras un error o tienes una idea, escríbeme en GitHub Issues. ¡Gracias por usar SBrowserX! 😊",
                "Entendido, gracias",
                "↓ Desplázate hasta el final",
            };
            case "pt": return new String[] {
                "Novidades no SBrowserX",
                "★ Página inicial SBrowserX, barra de busca, clima e papéis de parede Samsung",
                "• Restaurei a barra de busca na Página inicial do SBrowserX no layout padrão superior.\n• Adicionei um interruptor em Página inicial para alternar para a página inicial original da Samsung.\n• Adicionei 'Papéis de parede e cores Samsung' para a Página inicial do SBrowserX.\n• Adicionei previsão por hora e por dia no widget de clima grande (Hero), selecionável nas configurações.",
                "Estabilidade de extensões, tema claro e melhorias",
                "• Corrigi uma falha crítica durante atualizações automáticas de extensões da Chrome Web Store (como uBlock Origin Lite).\n• Restaurei o desfoque da barra de status no modo compacto, corrigi a barra de navegação, o contraste dos ícones e o vidro claro nos painéis, menu e janela de Extensões.\n• Fechamento automático ao tocar em atalhos na barra de endereços e histórico de versões abaixo.",
                "Issues resolvidos no GitHub",
                "• Esta atualização resolve e fecha os issues: #16, #18, #19, #23.",
                "Do desenvolvedor",
                "Desenvolvo e mantenho o SBrowserX gratuitamente no meu tempo livre. Para bugs ou sugestões, use o GitHub Issues. Obrigado por usar o SBrowserX! 😊",
                "Entendi, obrigado",
                "↓ Role até o final",
            };
            case "de": return new String[] {
                "Neu in SBrowserX",
                "★ SBrowserX-Startseite, Suchleiste, Wettervorhersage & Samsung-Hintergründe",
                "• Suchleiste im Standard-Layout auf der SBrowserX-Startseite wiederhergestellt.\n• Live-Schalter in den Startseiten-Einstellungen hinzugefügt, um zur originalen Samsung-Startseite zu wechseln.\n• 'Samsung-Hintergründe & Farben' als Quelle für die SBrowserX-Startseite hinzugefügt.\n• Stündliche und tägliche Vorhersage im großen Wetter-Widget (Hero) über die Einstellungen wählbar.",
                "Erweiterungsstabilität, helles Design & Verbesserungen",
                "• Kritischen Absturz bei automatischen Updates von Chrome Web Store Erweiterungen (z. B. uBlock Origin Lite) behoben.\n• Statusleisten-Blur im Kompaktmodus, nahtlose Navigationsleiste, Statusleisten-Kontrast und helles Milchglas für Leisten, Menü und Erweiterungs-Popup verbessert.\n• Automatisches Schließen der Adressleiste beim Tippen auf Verknüpfungen sowie ausklappbarer Versionsverlauf.",
                "Gelöste GitHub-Issues",
                "• Dieses Update löst und schließt die issues: #16, #18, #19, #23.",
                "Vom Entwickler",
                "Ich entwickle und pflege SBrowserX kostenlos in meiner Freizeit. Fehler und Ideen bitte direkt über GitHub Issues melden. Danke für die Nutzung von SBrowserX! 😊",
                "Verstanden, danke",
                "↓ Bis nach unten scrollen",
            };
            case "fr": return new String[] {
                "Nouveautés de SBrowserX",
                "★ Page d'accueil SBrowserX, barre de recherche, météo et fonds Samsung",
                "• Barre de recherche One UI restaurée sur la page d'accueil SBrowserX en disposition standard.\n• Interrupteur ajouté dans Page d'accueil pour revenir à la page d'accueil Samsung d'origine.\n• Ajout de 'Fonds d'écran et couleurs Samsung' pour la page d'accueil SBrowserX.\n• Prévisions horaires et journalières dans le grand widget météo (Hero), réglables dans les paramètres.",
                "Stabilité des extensions, thème clair et améliorations",
                "• Correction d'un crash critique lors des mises à jour automatiques des extensions Chrome Web Store (ex. uBlock Origin Lite).\n• Flou de la barre d'état en mode compact restauré, barre de navigation transparente/AMOLED corrigée, contraste des icônes et verre dépoli clair améliorés (barres, menu et popup Extensions).\n• Fermeture automatique de la barre d'adresse au clic sur un raccourci et historique des versions ci-dessous.",
                "Issues résolus sur GitHub",
                "• Cette mise à jour résout et ferme les issues : #16, #18, #19, #23.",
                "Du développeur",
                "Je développe SBrowserX gratuitement sur mon temps libre. Pour tout bug ou suggestion, utilisez GitHub Issues. Merci d'utiliser SBrowserX ! 😊",
                "Compris, merci",
                "↓ Faites défiler jusqu'en bas",
            };
            case "it": return new String[] {
                "Novità in SBrowserX",
                "★ Pagina iniziale SBrowserX, barra di ricerca, meteo e sfondi Samsung",
                "• Ripristinata la barra di ricerca One UI nella Pagina iniziale SBrowserX in layout standard.\n• Aggiunto interruttore in Pagina iniziale per tornare alla pagina iniziale Samsung originale.\n• Aggiunti 'Sfondi e colori Samsung' come sorgente per la Pagina iniziale SBrowserX.\n• Previsioni orarie e giornaliere nel widget meteo grande (Hero), configurabili nelle impostazioni.",
                "Stabilità estensioni, tema chiaro e miglioramenti",
                "• Risolto un crash critico durante gli aggiornamenti automatici delle estensioni del Chrome Web Store (es. uBlock Origin Lite).\n• Ripristinata sfocatura barra di stato in modalità compatta, corretta barra di navigazione, contrasto icone e vetro chiaro su barre, menu e popup Estensioni.\n• Chiusura automatica barra indirizzi al tocco delle scorciatoie e cronologia versioni qui sotto.",
                "Issues risolti su GitHub",
                "• Questo aggiornamento risolve e chiude gli issues: #16, #18, #19, #23.",
                "Dallo sviluppatore",
                "Sviluppo SBrowserX gratuitamente nel tempo libero. Per bug o proposte scrivi su GitHub Issues. Grazie per usare SBrowserX! 😊",
                "Capito, grazie",
                "↓ Scorri fino in fondo",
            };
            case "pl": return new String[] {
                "Nowości w SBrowserX",
                "★ Strona startowa SBrowserX, pasek wyszukiwania, pogoda i tapety Samsung",
                "• Przywróciłem pasek wyszukiwania One UI na stronie startowej SBrowserX w układzie standardowym.\n• Dodałem przełącznik w ustawieniach Strony głównej pozwalający wrócić do domyślnej strony startowej Samsung.\n• Dodałem 'Tapety i kolory Samsung' jako źródło tła strony startowej SBrowserX.\n• Dodałem prognozę godzinową i dzienną w dużym widżecie pogody (Hero) z wyborem w ustawieniach.",
                "Stabilność rozszerzeń, jasny motyw i poprawki",
                "• Naprawiłem krytyczny błąd zamykający przeglądarkę podczas automatycznej aktualizacji rozszerzeń z Chrome Web Store (np. uBlock Origin Lite).\n• Przywróciłem rozmycie paska stanu w trybie kompaktowym, poprawiłem pasek nawigacji, kontrast ikon oraz czytelność jasnego szkła w panelach, menu i oknie Rozszerzenia.\n• Automatyczne zamykanie paska adresu po kliknięciu skrótu oraz rozwijana historia wersji poniżej.",
                "Rozwiązane issues na GitHubie",
                "• Ta aktualizacja rozwiązuje i zamyka issues: #16, #18, #19, #23.",
                "Od autora projektu",
                "Tworzę i rozwijam SBrowserX całkowicie za darmo w wolnym czasie. Błędy i pomysły najlepiej zgłaszać w GitHub Issues. Dzięki za korzystanie z SBrowserX! 😊",
                "Rozumiem, dzięki",
                "↓ Przewiń do samego dołu",
            };
            case "tr": return new String[] {
                "SBrowserX Yenilikleri",
                "★ SBrowserX Başlangıç Sayfası, Arama Çubuğu, Hava Tahmini ve Samsung Duvar Kağıtları",
                "• Standart üst düzende SBrowserX Başlangıç Sayfasına One UI cam arama çubuğu geri eklendi.\n• Ana Sayfa ayarlarına Samsung'un stok başlangıç sayfasına tek dokunuşla geçiş anahtarı eklendi.\n• SBrowserX Başlangıç Sayfası için 'Samsung Duvar Kağıtları ve Renkleri' kaynağı eklendi.\n• Büyük hava durumu widget'ına (Hero) ayarlardan seçilebilen saatlik ve günlük tahmin eklendi.",
                "Uzantı Kararlılığı, Açık Tema ve İyileştirmeler",
                "• Chrome Web Mağazası uzantılarının otomatik güncellenmesi sırasında yaşanan kritik çökme (örn. uBlock Origin Lite) düzeltildi.\n• Kompakt modda durum çubuğu bulanıklığı, kesintisiz gezinme çubuğu, durum çubuğu simge kontrastı ve paneller, menü ile Uzantılar penceresindeki açık tema cam okunabilirliği iyileştirildi.\n• Adres çubuğunda kısayola dokununca otomatik kapanma ve aşağıda açılır sürüm geçmişi eklendi.",
                "Çözülen GitHub issues",
                "• Bu güncelleme şu issues kayıtlarını çözer ve kapatır: #16, #18, #19, #23.",
                "Geliştiriciden",
                "SBrowserX'i boş zamanlarımda tamamen ücretsiz geliştiriyorum. Hata ve öneriler için GitHub Issues en iyi yerdir. SBrowserX kullandığınız için teşekkürler! 😊",
                "Anlaşıldı, teşekkürler",
                "↓ Listenin sonuna kaydırın",
            };
            case "ar": return new String[] {
                "الجديد في SBrowserX",
                "★ صفحة البداية SBrowserX وشريط البحث والطقس وخلفيات Samsung",
                "• استعادة شريط البحث الزجاجي في صفحة بداية SBrowserX ضمن التخطيط القياسي العلوي.\n• إضافة مفتاح في إعدادات الصفحة الرئيسية للعودة إلى صفحة بداية Samsung الأصلية بنقرة واحدة.\n• إضافة «خلفيات وألوان Samsung» كمصدر لصفحة بداية SBrowserX.\n• إضافة توقعات الطقس بالساعة وباليوم في أداة الطقس الكبيرة (Hero) مع إمكانية الاختيار من الإعدادات.",
                "استقرار الإضافات والوضع الفاتح والتحسينات",
                "• إصلاح انهيار حرج عند التحديث التلقائي لإضافات متجر Chrome (مثل uBlock Origin Lite).\n• استعادة تمويه شريط الحالة في الوضع المضغوط وإصلاح شريط التنقل وتباين أيقونات شريط الحالة وقابلية القراءة في الوضع الفاتح للأشرطة والقائمة ونافذة الإضافات.\n• إغلاق شريط العنوان تلقائياً عند النقر على اختصار وإضافة سجل الإصدارات السابقة بالأسفل.",
                "مشكلات GitHub المحلولة (issues)",
                "• يحل هذا التحديث ويغلق issues: #16, #18, #19, #23.",
                "من مطور المشروع",
                "أطور SBrowserX مجاناً بالكامل في وقت فراغي. لأي أخطاء أو اقتراحات يرجى الكتابة في GitHub Issues. شكراً لاستخدام SBrowserX! 😊",
                "حسناً، شكراً",
                "↓ مرّر إلى الأسفل",
            };
            case "fa": return new String[] {
                "تغییرات جدید SBrowserX",
                "★ صفحه شروع SBrowserX، نوار جستجو، پیش‌بینی آب‌وهوا و والپیپرهای Samsung",
                "• بازگرداندن نوار جستجوی شیشه‌ای در صفحه شروع SBrowserX برای چیدمان استاندارد بالایی.\n• افزودن کلید زنده در تنظیمات صفحه اصلی برای بازگشت به صفحه شروع پیش‌فرض Samsung.\n• افزودن «والپیپرها و رنگ‌های Samsung» به منابع صفحه شروع SBrowserX.\n• افزودن پیش‌بینی ساعتی و روزانه در ویجت بزرگ آب‌وهوا (Hero) قابل انتخاب در تنظیمات.",
                "پایداری افزونه‌ها، تم روشن و بهبودها",
                "• رفع کرش بحرانی هنگام به‌روزرسانی خودکار افزونه‌های Chrome Web Store (مانند uBlock Origin Lite).\n• بازگرداندن تاری نوار وضعیت در حالت فشرده، اصلاح نوار ناوبری، کنتراست آیکون‌ها و خوانایی شیشه روشن در نوارها، منو و پنجره افزونه‌ها.\n• بستن خودکار نوار آدرس با لمس میانبر و تاریخچه بازشونده نسخه‌های قبلی در پایین.",
                "issues حل‌شده در GitHub",
                "• این نسخه issues زیر را حل و بسته می‌کند: #16, #18, #19, #23.",
                "از توسعه‌دهنده",
                "من SBrowserX را کاملاً رایگان در وقت آزاد توسعه می‌دهم. برای گزارش خطا یا پیشنهاد از GitHub Issues استفاده کنید. ممنون از استفاده شما! 😊",
                "متوجه شدم، ممنون",
                "↓ تا انتها اسکرول کنید",
            };
            case "hi": return new String[] {
                "SBrowserX में नया क्या है",
                "★ SBrowserX स्टार्ट पेज, सर्च बार, मौसम पूर्वानुमान और Samsung वॉलपेपर",
                "• स्टैंडर्ड लेआउट में SBrowserX स्टार्ट पेज पर One UI ग्लास सर्च बार वापस जोड़ा गया।\n• होमपेज सेटिंग्स में स्टॉक Samsung स्टार्ट पेज पर लौटने के लिए लाइव टॉगल जोड़ा गया।\n• SBrowserX स्टार्ट पेज के लिए 'Samsung वॉलपेपर और रंग' स्रोत जोड़ा गया।\n• बड़े मौसम विजेट (Hero) में प्रति घंटा और दैनिक पूर्वानुमान का विकल्प जोड़ा गया।",
                "एक्सटेंशन स्थिरता, लाइट थीम और सुधार",
                "• Chrome Web Store एक्सटेंशन के ऑटो-अपडेट (जैसे uBlock Origin Lite) के दौरान होने वाले क्रैश को ठीक किया।\n• कॉम्पैक्ट मोड में स्टेटस बार ब्लर, नेविगेशन बार, स्टेटस बार आइकन कंट्रास्ट और पैनल, मेन्यू व एक्सटेंशन पॉपअप के लाइट ग्लास में सुधार किया।\n• एड्रेस बार शॉर्टकट पर टैप करने पर ऑटो-क्लोज़ और नीचे पिछले संस्करणों का इतिहास जोड़ा गया।",
                "हल किए गए GitHub issues",
                "• इस अपडेट में issues हल और बंद किए गए हैं: #16, #18, #19, #23.",
                "डेवलपर की ओर से",
                "मैं अपने खाली समय में SBrowserX को पूरी तरह मुफ्त बनाता हूँ। बग या सुझाव के लिए GitHub Issues का उपयोग करें। धन्यवाद! 😊",
                "समझ गया, धन्यवाद",
                "↓ नीचे तक स्क्रॉल करें",
            };
            case "zh": return new String[] {
                "SBrowserX 更新内容",
                "★ SBrowserX 起始页、搜索栏、天气预报与三星壁纸",
                "• 在标准顶部布局的 SBrowserX 起始页中恢复了 One UI 毛玻璃搜索栏。\n• 在主页设置中新增开关，可一键切换回三星原生起始页及其设置。\n• 为 SBrowserX 起始页新增“三星壁纸与颜色”来源。\n• 为大号天气组件（Hero）新增逐小时和逐日预报，可在天气设置中自由选择。",
                "扩展稳定性、浅色主题优化与改进",
                "• 修复了 Chrome 应用店扩展（如 uBlock Origin Lite）后台自动更新导致的严重崩溃。\n• 恢复紧凑模式地址编辑时的状态栏模糊，修复无缝导航栏、状态栏图标对比度，并提升浅色模式下工具栏、菜单和扩展弹窗在深色壁纸上的可读性。\n• 点击地址栏快捷方式后自动关闭输入模式与键盘，下方新增可折叠历史版本记录。",
                "已解决的 GitHub issues",
                "• 本次更新解决并关闭了 issues: #16, #18, #19, #23。",
                "来自开发者",
                "我在业余时间完全免费开发和维护 SBrowserX。如有问题或建议，欢迎在 GitHub Issues 反馈。感谢使用 SBrowserX！😊",
                "知道了，谢谢",
                "↓ 请滚动到底部",
            };
            case "ja": return new String[] {
                "SBrowserX の新機能",
                "★ SBrowserX スタートページ、検索バー、天気予報、Samsung 壁紙",
                "• 標準レイアウトの SBrowserX スタートページに One UI ガラス検索バーを復元しました。\n• ホームページ設定に純正 Samsung スタートページへ戻せるトグルを追加しました。\n• SBrowserX スタートページの壁紙ソースに「Samsung 壁紙とカラー」を追加しました。\n• ラージ天気ウィジェット（Hero）に時間ごと・日ごとの予報表示を追加し、設定から選択可能にしました。",
                "拡張機能の安定性・ライトテーマ・改善",
                "• Chrome ウェブストア拡張機能（uBlock Origin Lite など）の自動更新時に発生するクラッシュを修正しました。\n• コンパクトモードのステータスバーぼかし、ナビゲーションバー、ステータスバーアイコンの視認性、ライトテーマ時のパネル・メニュー・拡張機能ポップアップの読みやすさを改善しました。\n• アドレスバーのショートカットタップ時の自動終了と、折りたたみ式のバージョン履歴を追加しました。",
                "解決済みの GitHub issues",
                "• このアップデートで解決・クローズした issues: #16, #18, #19, #23。",
                "開発者より",
                "SBrowserX は空き時間に完全無料で開発・保守しています。不具合や要望は GitHub Issues までお願いします。ご利用ありがとうございます！😊",
                "了解しました",
                "↓ 最後までスクロールしてください",
            };
            case "ko": return new String[] {
                "SBrowserX 새 소식",
                "★ SBrowserX 시작 페이지, 검색바, 일기예보 및 삼성 배경화면",
                "• 기본 상단 레이아웃의 SBrowserX 시작 페이지에 One UI 글래스 검색바를 복원했습니다.\n• 홈페이지 설정에 기본 삼성 시작 페이지로 즉시 전환하는 스위치를 추가했습니다.\n• SBrowserX 시작 페이지의 배경 소스에 '삼성 배경화면 및 색상'을 추가했습니다.\n• 크게 보기(Hero) 날씨 위젯에 시간별 및 일별 예보를 추가하고 설정에서 선택할 수 있게 했습니다.",
                "확장 프로그램 안정성, 라이트 테마 및 개선",
                "• Chrome 웹 스토어 확장 프로그램(예: uBlock Origin Lite) 자동 업데이트 시 발생하던 크래시를 수정했습니다.\n• 컴팩트 모드 상태바 블러, 내비게이션 바, 상태바 아이콘 대비 및 라이트 테마의 툴바, 메뉴, 확장 프로그램 팝업 가독성을 개선했습니다.\n• 주소창 바로가기 클릭 시 자동 닫기 및 접이식 이전 버전 기록을 추가했습니다.",
                "해결된 GitHub issues",
                "• 이번 업데이트로 해결 및 종료된 issues: #16, #18, #19, #23.",
                "개발자의 한마디",
                "SBrowserX는 여가 시간에 완전히 무료로 개발하고 있습니다. 버그나 제안은 GitHub Issues에 남겨주세요. 이용해 주셔서 감사합니다! 😊",
                "확인했습니다",
                "↓ 끝까지 스크롤해 주세요",
            };
            case "id": return new String[] {
                "Yang baru di SBrowserX",
                "★ Halaman Awal SBrowserX, Bilah Pencarian, Prakiraan Cuaca & Wallpaper Samsung",
                "• Mengembalikan bilah pencarian kaca One UI di Halaman Awal SBrowserX untuk tata letak standar.\n• Menambahkan sakelar di pengaturan Beranda untuk beralih ke Halaman Awal bawaan Samsung.\n• Menambahkan 'Wallpaper & warna Samsung' sebagai sumber untuk Halaman Awal SBrowserX.\n• Menambahkan prakiraan per jam dan harian di widget cuaca besar (Hero) yang dapat dipilih di pengaturan.",
                "Stabilitas Ekstensi, Tema Terang & Perbaikan",
                "• Memperbaiki crash kritis saat pembaruan otomatis ekstensi Chrome Web Store (seperti uBlock Origin Lite).\n• Mengembalikan blur bilah status mode ringkas, memperbaiki bilah navigasi, kontras ikon bilah status, dan keterbacaan kaca terang pada panel, menu, serta popup Ekstensi.\n• Penutupan otomatis saat mengetuk pintasan bilah alamat dan riwayat versi di bawah.",
                "GitHub issues terselesaikan",
                "• Pembaruan ini menyelesaikan dan menutup issues: #16, #18, #19, #23.",
                "Dari pengembang",
                "Saya mengembangkan SBrowserX secara gratis di waktu luang. Untuk bug atau saran, silakan tulis di GitHub Issues. Terima kasih telah menggunakan SBrowserX! 😊",
                "Mengerti, terima kasih",
                "↓ Gulir sampai bawah",
            };
            case "vi": return new String[] {
                "Có gì mới trong SBrowserX",
                "★ Trang bắt đầu SBrowserX, Thanh tìm kiếm, Dự báo thời tiết & Hình nền Samsung",
                "• Khôi phục thanh tìm kiếm kính One UI trên Trang bắt đầu SBrowserX ở bố cục tiêu chuẩn.\n• Thêm công tắc trong cài đặt Trang chủ để chuyển về Trang bắt đầu gốc của Samsung.\n• Thêm 'Hình nền & màu sắc Samsung' cho Trang bắt đầu SBrowserX.\n• Thêm dự báo theo giờ và theo ngày cho tiện ích thời tiết lớn (Hero), chọn trong cài đặt.",
                "Ổn định tiện ích, Giao diện sáng & Cải tiến",
                "• Khắc phục lỗi văng ứng dụng khi tự động cập nhật tiện ích Chrome Web Store (như uBlock Origin Lite).\n• Khôi phục làm mờ thanh trạng thái chế độ gọn, sửa thanh điều hướng, độ tương phản biểu tượng và kính sáng trên thanh công cụ, menu và cửa sổ Tiện ích.\n• Tự động đóng thanh địa chỉ khi chạm lối tắt và thêm lịch sử phiên bản bên dưới.",
                "GitHub issues đã giải quyết",
                "• Bản cập nhật này giải quyết và đóng issues: #16, #18, #19, #23.",
                "Từ nhà phát triển",
                "Tôi phát triển SBrowserX hoàn toàn miễn phí trong thời gian rảnh. Nếu gặp lỗi hoặc có ý tưởng mới, hãy gửi tại GitHub Issues. Cảm ơn bạn đã dùng SBrowserX! 😊",
                "Đã hiểu, cảm ơn",
                "↓ Cuộn xuống cuối",
            };
            case "nl": return new String[] {
                "Nieuw in SBrowserX",
                "★ SBrowserX-startpagina, zoekbalk, weersverwachting & Samsung-achtergronden",
                "• One UI-zoekbalk hersteld op de SBrowserX-startpagina in de standaard indeling.\n• Schakelaar toegevoegd in Startpagina-instellingen om terug te keren naar de standaard Samsung-startpagina.\n• 'Samsung-achtergronden en kleuren' toegevoegd voor de SBrowserX-startpagina.\n• Uur- en dagverwachting toegevoegd aan de grote weerwidget (Hero), instelbaar via de instellingen.",
                "Extensiestabiliteit, licht thema & verbeteringen",
                "• Kritieke crash opgelost bij automatische updates van Chrome Web Store-extensies (zoals uBlock Origin Lite).\n• Statusbalk-vervaging in compacte modus, naadloze navigatiebalk, icooncontrast en leesbaarheid van licht glas op balken, menu en Extensies-popup verbeterd.\n• Automatisch sluiten van de adresbalk bij tikken op snelkoppelingen en uitklapbare versiegeschiedenis.",
                "Opgeloste GitHub issues",
                "• Deze update lost issues op en sluit ze: #16, #18, #19, #23.",
                "Van de ontwikkelaar",
                "Ik ontwikkel SBrowserX volledig gratis in mijn vrije tijd. Meld bugs of ideeën via GitHub Issues. Bedankt voor het gebruiken van SBrowserX! 😊",
                "Begrepen, bedankt",
                "↓ Scroll helemaal naar beneden",
            };
            case "sw": return new String[] {
                "Mapya katika SBrowserX",
                "★ Ukurasa wa Kuanzia wa SBrowserX, Upau wa Utafutaji, Hali ya Hewa na Mandhari ya Samsung",
                "• Nimerejesha upau wa utafutaji wa glasi kwenye Ukurasa wa Kuanzia wa SBrowserX katika mpangilio wa kawaida.\n• Nimeongeza swichi katika mipangilio ya Ukurasa wa Nyumbani kurudi ukurasa wa asili wa Samsung.\n• Nimeongeza 'Mandhari na rangi za Samsung' kwa Ukurasa wa Kuanzia wa SBrowserX.\n• Nimeongeza utabiri wa kila saa na kila siku kwenye wijeti kubwa ya hali ya hewa (Hero).",
                "Uthabiti wa Viendelezi, Mandhari Angavu na Maboresho",
                "• Nimerekebisha hitilafu ya kufunga programu wakati viendelezi vya Chrome Web Store (kama uBlock Origin Lite) vinasasishwa.\n• Nimerejesha ukungu wa upau wa hali, kurekebisha upau wa urambazaji, utofautishaji wa aikoni na uwazi wa glasi angavu kwenye menyu na dirisha la Viendelezi.\n• Kufunga kiotomatiki upau wa anwani na historia ya matoleo yaliyopita hapa chini.",
                "GitHub issues zilizotatuliwa",
                "• Toleo hili linatatua na kufunga issues: #16, #18, #19, #23.",
                "Kutoka kwa msanidi",
                "Ninaunda SBrowserX bure kabisa kwa muda wangu wa ziada. Kwa hitilafu au mapendekezo tumia GitHub Issues. Asante kwa kutumia SBrowserX! 😊",
                "Nimeelewa, asante",
                "↓ Sogeza hadi chini",
            };
            default: return new String[] {
                "What's new in SBrowserX",
                "★ SBrowserX Start Page, Search Pill, Weather Forecast & Samsung Wallpapers",
                "Top search bar in Standard layout\n• Restored the missing search bar on the SBrowserX Start Page when using the Standard top-bar layout: a clean One UI frosted-glass search pill now appears between Weather and Shortcuts and opens URL editing in one tap.\n\nLive toggle to stock Samsung Start Page\n• Added a live 'SBrowserX Start Page' switch inside Homepage settings so you can switch back to the stock Samsung Start Page (along with its native gear settings) in one tap, and switch back anytime.\n\nSamsung Wallpapers & Colors for the SBrowserX Start Page\n• Added 'Samsung Wallpapers & Colors' as a wallpaper source for the SBrowserX Start Page, letting you pick Featured wallpapers and solid colors from Samsung's built-in picker.\n\nHourly & daily forecast in the large Weather widget\n• Added a 'Large widget forecast' setting for the Hero weather style so you can show hourly forecast, 5-day daily forecast, both, or current weather only.",
                "Extension Stability, Light Theme Polish & Improvements",
                "Crash fix for Chrome Web Store extension auto-updates\n• Fixed a critical browser crash triggered during background extension updates from the Chrome Web Store (such as uBlock Origin Lite): extensions now update cleanly without crashing.\n\nLight theme, status bar & Compact layout polish\n• Restored status bar blur during URL editing in Compact mode, fixed edge-to-edge wallpaper and AMOLED navigation bars (3-button and gesture), fixed status bar icon contrast across all 3 layouts on Start Page and websites, and boosted light-mode frosted glass readability on panels, the side menu, and the Extensions popup over dark wallpapers.\n\nAddress bar shortcuts & version history\n• Tapping a shortcut in the address bar popup now auto-closes URL edit mode, blur, and the keyboard. Added a collapsible history of previous versions below.",
                "Resolved GitHub issues",
                "• This update resolves and closes issues: #16, #18, #19, #23.",
                "From the developer",
                "I build and maintain SBrowserX completely free in my spare time. I really appreciate your patience and understanding when fixes or new ideas take a little extra time.\n\nIf you spot a bug or want to suggest a feature, GitHub Issues is the best place to reach me so nothing gets lost in chats. Thank you for using SBrowserX and helping make it better! 😊",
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
