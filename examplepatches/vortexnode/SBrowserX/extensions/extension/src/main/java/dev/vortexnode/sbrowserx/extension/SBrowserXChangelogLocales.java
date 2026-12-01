package dev.vortexnode.sbrowserx.extension;

/**
 * Localized changelog & first-install welcome strings for SBrowserX (20 languages).
 */
public final class SBrowserXChangelogLocales {
    private SBrowserXChangelogLocales() {}

    public static String[] get(String lang) {
        if (lang == null) lang = "en";
        switch (lang) {
            case "ru": return new String[] {
                "Что нового в SBrowserX",
                "★ Режим чтения во встроенных вкладках (Custom Tabs)",
                "Удобное чтение статей прямо в Telegram, WhatsApp, Discord, Gmail, X, Reddit и других приложениях\n• Как было: когда вы открываете ссылку из Telegram или другого приложения во встроенной вкладке (Custom Tab, без полноценного перехода в браузер), родной режим чтения был недоступен, а статьи приходилось читать среди рекламы и лишних блоков.\n• Как стало: прямо во встроенных вкладках появился полноценный режим чтения. Его можно запустить кнопкой Aa на всплывающей панели перевода или через пункт «Режим чтения» в меню «...» (как показано на скриншоте ниже).\n\nМатовая панель управления One UI и работа с переводом\n• Внизу экрана появляется аккуратная плавающая панель с матовым стеклом (синхронизирована с прозрачностью нижней панели и автоматически прячется при прокрутке): размер шрифта A- / A+, три темы (Светлая, Сепия, Тёмная) и кнопка закрытия.\n• Корректно подгружаются отложенные картинки и подписи к ним, а сам режим чтения работает даже поверх уже переведённых страниц.",
                "Чистый старт и подписи ярлыков",
                "Мгновенный запуск с чистой стартовой страницы\n• Как было: при включённой опции «Всегда открывать чистую стартовую» после закрытия браузера через ✕ или выгрузки из недавних всё равно открывалась последняя посещённая вкладка.\n• Как стало: браузер мгновенно запускается сразу с чистой стартовой страницы без мелькания прошлого сайта. Все ранее открытые вкладки бережно сохраняются в фоне, а внешние ссылки, поворот экрана и секретный режим работают без изменений.\n\nДвухстрочные названия ярлыков на стартовой\n• Как было: длинные названия ярлыков на стартовой странице обрезались на первой строке.\n• Как стало: названия аккуратно переносятся до 2 строк по ширине ячейки и не накладываются на нижний ряд ярлыков.",
                "Читаемость меню «...» и окна «Дополнения»",
                "Защита меню «...» и «Дополнения» на устройствах без аппаратного размытия\n• Как было: на смартфонах без аппаратного оконного размытия (например, линейка Galaxy A или при включённой опции «Уменьшить прозрачность») всплывающее меню «...» становилось полупрозрачным без размытия, и текст страницы просвечивал сквозь пункты.\n• Как стало: браузер проверяет поддержку аппаратного размытия. На флагманах сохраняется привычное матовое стекло, а на устройствах без оконного размытия автоматически включается чистый плотный фон с отличной читаемостью.\n\nКонтраст окна «Дополнения» и чистый поиск\n• Исправлены плохо заметные иконки (шестерёнка, крестик, булавка, три точки) в тёмной теме и блёклые заголовки секций («Доступ не требуется») в светлой теме окна «Дополнения» поверх любых обоев.\n• При тапе по адресной строке на сайтах больше не вылезает стоковая стена промо-ярлыков Samsung (при включённой стартовой SBrowserX).",
                "От автора проекта",
                "SBrowserX разрабатывается и поддерживается полностью бесплатно, своими силами и в свободное время. Буду очень благодарен за понимание и терпение, если на исправления или новые идеи уходит чуть больше времени.\n\nЕсли вы нашли ошибку или хотите предложить новую функцию, лучше всего писать в Issues на GitHub: в соцсетях и чатах приходит слишком много уведомлений, поэтому там легко что-то упустить. Спасибо, что пользуетесь SBrowserX и помогаете делать его лучше! 😊",
                "Спасибо, всё понятно",
                "↓ Пролистайте список до конца",
            };
            case "uk": return new String[] {
                "Що нового в SBrowserX",
                "★ Режим читання у вбудованих вкладках (Custom Tabs)",
                "Зручне читання статей у Telegram, WhatsApp, Discord, Gmail, X, Reddit та інших додатках\n• Як було: у посиланнях, відкритих у вбудованій вкладці (Custom Tab, без повного переходу в браузер), режим читання був недоступний.\n• Як стало: додано повноцінний режим читання у вбудованих вкладках. Запускається кнопкою Aa на панелі перекладу або через пункт «Режим читання» в меню «...» (як на скріншоті нижче). Є матова нижня панель One UI (A- / A+, Світла / Сепія / Темна, закриття), підвантаження зображень із підписами та підтримка вже перекладених сторінок.",
                "Чистий старт і підписи ярликів",
                "Миттєвий запуск із чистої стартової сторінки\n• Як було: після закриття через ✕ браузер усе одно відкривав останню вкладку навіть із увімкненою опцією чистої стартової.\n• Як стало: браузер миттєво відкриває чисту стартову без миготіння попереднього сайту, зберігаючи всі відкриті вкладки у фоні.\n\nПеренесення назв ярликів\n• Довгі назви ярликів на стартовій тепер акуратно переносяться до 2 рядків без накладання на нижній ряд.",
                "Читабельність меню «...» та вікна «Додатки»",
                "Захист від прозорості без розмиття\n• На пристроях без апаратного розмиття вікон (наприклад, Galaxy A або при «Зменшити прозорість») меню «...» та вікно додатків автоматично отримують щільний читабельний фон, а на флагманах зберігається матове скло.\n\nКонтраст вікна «Додатки» і чистий пошук\n• Виправлено контраст іконок у темній темі та заголовків секцій у світлій темі вікна «Додатки», а при тапі по адресному рядку більше не спливають стокові промо-ярлики Samsung.",
                "Від автора проєкту",
                "SBrowserX розробляється і підтримується повністю безкоштовно, власними силами й у вільний час. Буду дуже вдячний за розуміння і терпіння.\n\nЯкщо ви знайшли помилку або маєте пропозицію, найкраще писати в Issues на GitHub. Дякую, що користуєтесь SBrowserX! 😊",
                "Дякую, усе зрозуміло",
                "↓ Прогорніть список до кінця",
            };
            case "es": return new String[] {
                "Novedades en SBrowserX",
                "★ Modo lectura en pestañas integradas (Custom Tabs)",
                "Lectura limpia dentro de Telegram, WhatsApp, Discord, Gmail, X y Reddit\n• Antes: en enlaces abiertos dentro de apps (Custom Tabs) no había Modo lectura.\n• Ahora: se añade Modo lectura completo con botón Aa en la barra de traducción y opción en el menú ... (ver captura). Incluye barra flotante One UI (A-/A+, Claro/Sepia/Oscuro), carga de imágenes y soporte sobre páginas traducidas.",
                "Inicio limpio y etiquetas de accesos",
                "Página de inicio limpia al abrir\n• Al cerrar con ✕ o Recientes, ahora abre al instante una página de inicio limpia sin destello del sitio anterior, conservando tus pestañas en segundo plano.\n\nEtiquetas en 2 líneas\n• Los nombres largos de accesos directos ahora se ajustan en 2 líneas sin superponerse.",
                "Legibilidad del menú ... y Extensiones",
                "Fondo sólido inteligente sin desenfoque por hardware\n• En dispositivos sin desenfoque de ventana por hardware (como Galaxy A o con «Reducir transparencia»), el menú ... y el panel de Extensiones usan un fondo sólido legible; los dispositivos compatibles mantienen el cristal esmerilado.\n• Mejorado el contraste de iconos y encabezados del panel de Extensiones.",
                "Del autor del proyecto",
                "SBrowserX se desarrolla y mantiene de forma totalmente gratuita y en mi tiempo libre. Para errores o sugerencias, abre una issue en GitHub. ¡Gracias por usar SBrowserX! 😊",
                "Gracias, entendido",
                "↓ Desplázate hasta el final",
            };
            case "pt": return new String[] {
                "Novidades no SBrowserX",
                "★ Modo de leitura em abas integradas (Custom Tabs)",
                "Leitura limpa no Telegram, WhatsApp, Discord, Gmail, X e Reddit\n• Antes: links abertos em abas integradas (Custom Tabs) não tinham Modo de leitura.\n• Agora: Modo de leitura completo acessível pelo botão Aa na barra de tradução ou no menu ... (veja a captura). Barra flutuante One UI (A-/A+, Claro/Sépia/Escuro), imagens completas e suporte em páginas traduzidas.",
                "Início limpo e títulos dos atalhos",
                "Página inicial limpa ao abrir\n• Ao fechar com ✕ ou Recentes, abre direto na página inicial limpa sem piscar o último site, mantendo suas abas em segundo plano.\n\nTítulos em 2 linhas\n• Nomes longos nos atalhos quebram em até 2 linhas sem sobrepor a linha de baixo.",
                "Legibilidade do menu ... e Extensões",
                "Fundo sólido automático sem desfoque de hardware\n• Em aparelhos sem desfoque de janela por hardware (como Galaxy A ou com «Reduzir transparência»), o menu ... e o painel de Extensões ficam sólidos e legíveis; aparelhos compatíveis mantêm o vidro fosco.\n• Contraste corrigido nos ícones e títulos do painel de Extensões.",
                "Do autor do projeto",
                "O SBrowserX é desenvolvido gratuitamente no meu tempo livre. Para bugs ou sugestões, abra uma issue no GitHub. Obrigado por usar o SBrowserX! 😊",
                "Obrigado, entendi",
                "↓ Role até o final",
            };
            case "de": return new String[] {
                "Neu in SBrowserX",
                "★ Lesemodus in In-App-Tabs (Custom Tabs)",
                "Sauberes Lesen in Telegram, WhatsApp, Discord, Gmail, X und Reddit\n• Vorher: In Custom Tabs innerhalb anderer Apps gab es keinen Lesemodus.\n• Jetzt: Voller Lesemodus über die Aa-Taste in der Übersetzungsleiste oder «Reader Mode» im ...-Menü (siehe Screenshot). Schwebende One-UI-Leiste (A-/A+, Hell/Sepia/Dunkel), Bilder mit Untertiteln und Support für übersetzte Seiten.",
                "Saubere Startseite & Verknüpfungstitel",
                "Sofortige saubere Startseite nach dem Schließen\n• Nach dem Schließen über ✕ startet der Browser direkt ohne Aufblitzen der letzten Website auf einer sauberen Startseite, während alte Tabs erhalten bleiben.\n\nZweizeilige Titel\n• Lange Namen von Verknüpfungen brechen sauber auf 2 Zeilen um ohne Überlappung.",
                "Lesbarkeit von ...-Menü & Erweiterungen",
                "Automatischer solider Hintergrund ohne Hardware-Blur\n• Auf Geräten ohne Hardware-Fensterunschärfe (z. B. Galaxy A oder bei «Transparenz reduzieren») bleiben ...-Menü und Erweiterungen klar lesbar; Flaggschiffe behalten das Milchglas.\n• Kontrast von Symbolen und Überschriften im Erweiterungs-Popup verbessert.",
                "Vom Entwickler",
                "SBrowserX wird komplett kostenlos in meiner Freizeit entwickelt. Bitte melde Fehler oder Ideen über GitHub Issues. Danke fürs Nutzen von SBrowserX! 😊",
                "Verstanden, danke",
                "↓ Bis nach unten scrollen",
            };
            case "fr": return new String[] {
                "Nouveautés dans SBrowserX",
                "★ Mode lecture dans les onglets intégrés (Custom Tabs)",
                "Lecture épurée dans Telegram, WhatsApp, Discord, Gmail, X et Reddit\n• Avant: le Mode lecture n'était pas disponible dans les liens ouverts en Custom Tabs.\n• Maintenant: Mode lecture complet via le bouton Aa sur la barre de traduction ou dans le menu ... (voir capture). Barre flottante One UI (A-/A+, Clair/Sépia/Sombre), chargement des images et prise en charge des pages traduites.",
                "Page de démarrage propre et titres",
                "Démarrage propre instantané\n• Après fermeture via ✕ ou Récents, le navigateur s'ouvre directement sur une page de démarrage propre sans flash du site précédent, tout en gardant vos onglets en arrière-plan.\n\nTitres sur 2 lignes\n• Les noms longs des raccourcis passent proprement sur 2 lignes sans chevauchement.",
                "Lisibilité du menu ... et des Extensions",
                "Fond opaque automatique sans flou matériel\n• Sur les appareils sans flou matériel de fenêtre (comme Galaxy A ou avec «Réduire la transparence»), le menu ... et les Extensions utilisent un fond opaque lisible; les appareils compatibles gardent le verre dépoli.\n• Contraste corrigé dans le popup Extensions.",
                "Du développeur",
                "SBrowserX est développé gratuitement sur mon temps libre. Pour tout bug ou idée, ouvrez une issue sur GitHub. Merci d'utiliser SBrowserX ! 😊",
                "Merci, c'est compris",
                "↓ Faites défiler jusqu'en bas",
            };
            case "it": return new String[] {
                "Novità in SBrowserX",
                "★ Modalità lettura nelle schede in-app (Custom Tabs)",
                "Lettura pulita in Telegram, WhatsApp, Discord, Gmail, X e Reddit\n• Prima: nei link aperti in Custom Tabs non era disponibile la Modalità lettura.\n• Ora: Modalità lettura completa tramite il pulsante Aa sulla barra di traduzione o nel menu ... (vedi screenshot). Barra mobile One UI (A-/A+, Chiaro/Seppia/Scuro), immagini e supporto per pagine tradotte.",
                "Avvio pulito ed etichette scorciatoie",
                "Pagina iniziale pulita all'avvio\n• Dopo la chiusura con ✕, il browser apre subito una pagina iniziale pulita senza lampo del sito precedente, mantenendo le vecchie schede in background.\n\nEtichette su 2 righe\n• I nomi lunghi delle scorciatoie vanno a capo su 2 righe senza sovrapporsi.",
                "Leggibilità menu ... ed Estensioni",
                "Sfondo opaco automatico senza sfocatura hardware\n• Sui telefoni senza sfocatura finestra hardware (come Galaxy A o con «Riduci trasparenza»), il menu ... e il popup Estensioni usano uno sfondo solido leggibile; i modelli supportati mantengono il vetro satinato.\n• Contrasto migliorato nel popup Estensioni.",
                "Dallo sviluppatore",
                "SBrowserX è sviluppato gratuitamente nel mio tempo libero. Per bug o suggerimenti apri una issue su GitHub. Grazie per usare SBrowserX! 😊",
                "Capito, grazie",
                "↓ Scorri fino in fondo",
            };
            case "pl": return new String[] {
                "Co nowego w SBrowserX",
                "★ Tryb czytania w kartach w aplikacjach (Custom Tabs)",
                "Wygodne czytanie w Telegramie, WhatsApp, Discord, Gmail, X i Reddit\n• Wcześniej: w linkach otwieranych jako Custom Tabs brakowało Trybu czytania.\n• Teraz: pełny Tryb czytania pod przyciskiem Aa na pasku tłumaczenia lub w menu ... (zobacz zrzut). Pływający pasek One UI (A-/A+, Jasny/Sepia/Ciemny), ładowanie obrazków i obsługa przetłumaczonych stron.",
                "Czysty start i podpisy skrótów",
                "Natychmiastowy czysty start\n• Po zamknięciu przez ✕ przeglądarka od razu otwiera czystą stronę startową bez mignięcia poprzedniej witryny, zachowując otwarte karty w tle.\n\nPodpisy w 2 liniach\n• Długie nazwy skrótów zawijają się do 2 linii bez nakładania się na dolny rząd.",
                "Czytelność menu ... i okna Rozszerzeń",
                "Inteligentne tło bez sprzętowego rozmycia\n• Na urządzeniach bez sprzętowego rozmycia okien (np. Galaxy A lub przy «Zmniejsz przezroczystość») menu ... i okno Rozszerzeń używają czytelnego pełnego tła; flagowce zachowują matowe szkło.\n• Poprawiony kontrast ikon i nagłówków w oknie Rozszerzeń.",
                "Od autora projektu",
                "SBrowserX powstaje całkowicie za darmo w wolnym czasie. Błędy i pomysły najlepiej zgłaszać w GitHub Issues. Dzięki za korzystanie z SBrowserX! 😊",
                "Dzięki, wszystko jasne",
                "↓ Przewiń do samego dołu",
            };
            case "tr": return new String[] {
                "SBrowserX Yenilikleri",
                "★ Uygulama İçi Sekmelerde Okuma Modu (Custom Tabs)",
                "Telegram, WhatsApp, Discord, Gmail, X ve Reddit içinde temiz okuma\n• Önce: Uygulama içi sekmelerde (Custom Tabs) Okuma Modu yoktu.\n• Şimdi: Çeviri çubuğundaki Aa düğmesi veya ... menüsünden tam Okuma Modu açılır (aşağıdaki ekran görüntüsüne bakın). One UI buzlu cam alt çubuğu (A-/A+, Açık/Sepya/Koyu), görseller ve çevrilmiş sayfalarda çalışma.",
                "Temiz Başlangıç ve Kısayol Etiketleri",
                "Anında temiz başlangıç sayfası\n• ✕ ile kapattıktan sonra tarayıcı önceki siteyi göstermeden doğrudan temiz başlangıç sayfasıyla açılır ve eski sekmeleri arka planda korur.\n\n2 satırlı kısayol adları\n• Uzun kısayol adları alt satıra taşmadan 2 satıra düzgünce sarılır.",
                "... Menüsü ve Eklentiler Okunabilirliği",
                "Donanım bulanıklığı olmayan cihazlarda net arka plan\n• Donanımsal pencere bulanıklığı olmayan cihazlarda (ör. Galaxy A veya «Saydamlığı azalt» açıkken) ... menüsü ve Eklentiler penceresi otomatik olarak net opak arka plan kullanır.\n• Eklentiler penceresindeki simge/başlık kontrastı düzeltildi.",
                "Geliştiriciden",
                "SBrowserX tamamen ücretsiz olarak boş zamanımda geliştirilmektedir. Hata ve öneriler için GitHub Issues kullanabilirsiniz. SBrowserX kullandığınız için teşekkürler! 😊",
                "Teşekkürler, anladım",
                "↓ En aşağıya kaydırın",
            };
            case "ar": return new String[] {
                "الجديد في SBrowserX",
                "★ وضع القراءة في التبويبات المدمجة (Custom Tabs)",
                "قراءة مريحة داخل Telegram وWhatsApp وDiscord وGmail وX وReddit\n• سابقاً: لم يكن وضع القراءة متاحاً عند فتح الروابط داخل التطبيقات.\n• الآن: وضع قراءة كامل عبر زر Aa في شريط الترجمة أو من قائمة ... (كما في الصورة أدناه)، مع شريط One UI زجاجي (A-/A+، فاتح/سيبيا/داكن) ودعم الصور والصفحات المترجمة.",
                "بداية نظيفة وعناوين الاختصارات",
                "صفحة بداية نظيفة فوراً\n• بعد الإغلاق عبر ✕ يفتح المتصفح مباشرة على صفحة بداية نظيفة دون وميض الموقع السابق، مع الاحتفاظ بكل التبويبات المفتوحة.\n\nالتفاف أسماء الاختصارات\n• الأسماء الطويلة تلتف تلقائياً إلى سطرين دون تداخل.",
                "وضوح قائمة ... ونافذة الإضافات",
                "خلفية واضحة للأجهزة بدون ضبابية عتادية\n• على الهواتف التي لا تدعم ضبابية النوافذ العتادية (مثل سلسلة Galaxy A) تستخدم قائمة ... ونافذة الإضافات خلفية صلبة واضحة تلقائياً.\n• تحسين تباين أيقونات وعناوين نافذة الإضافات.",
                "من مطور المشروع",
                "يتم تطوير SBrowserX مجاناً بالكامل في وقت فراغي. يرجى إرسال البلاغات والاقتراحات عبر GitHub Issues. شكراً لاستخدامك SBrowserX! 😊",
                "شكراً، فهمت",
                "↓ مرر إلى الأسفل",
            };
            case "fa": return new String[] {
                "تازه‌های SBrowserX",
                "★ حالت مطالعه در تب‌های درون‌برنامه‌ای (Custom Tabs)",
                "مطالعه تمیز در Telegram، WhatsApp، Discord، Gmail، X و Reddit\n• قبلاً: حالت مطالعه در لینک‌های بازشده درون برنامه‌ها در دسترس نبود.\n• اکنون: حالت مطالعه کامل از طریق دکمه Aa در نوار ترجمه یا منوی ... (مطابق تصویر زیر) با نوار شیشه‌ای One UI (A-/A+، روشن/سپیا/تاریک) و پشتیبانی از صفحات ترجمه‌شده.",
                "شروع تمیز و عنوان میانبرها",
                "باز شدن فوری با صفحه شروع تمیز\n• پس از بستن با ✕، مرورگر بلافاصله بدون نمایش لحظه‌ای سایت قبلی با صفحه شروع تمیز باز می‌شود و تب‌های قبلی حفظ می‌مانند.\n\nنمایش دوخطی عنوان میانبرها\n• نام‌های طولانی میانبرها بدون همپوشانی در ۲ خط نمایش داده می‌شوند.",
                "خوانایی منوی ... و پنجره افزونه‌ها",
                "پس‌زمینه واضح بدون تارشدگی سخت‌افزاری\n• در گوشی‌های فاقد تارشدگی سخت‌افزاری پنجره (مانند سری Galaxy A)، منوی ... و پنجره افزونه‌ها به‌طور خودکار پس‌زمینه مات و خوانا می‌گیرند.\n• بهبود کنتراست آیکون‌ها و سرصفحه‌های پنجره افزونه‌ها.",
                "از توسعه‌دهنده",
                "SBrowserX کاملاً رایگان و در اوقات فراغت توسعه داده می‌شود. لطفاً گزارش‌ها و پیشنهادها را در GitHub Issues ثبت کنید. ممنون از همراهی شما! 😊",
                "ممنون، متوجه شدم",
                "↓ تا پایین پیمایش کنید",
            };
            case "hi": return new String[] {
                "SBrowserX में नया क्या है",
                "★ इन-ऐप टैब (Custom Tabs) में रीडर मोड",
                "Telegram, WhatsApp, Discord, Gmail, X और Reddit में साफ पढ़ाई\n• पहले: ऐप के अंदर खुले लिंक (Custom Tabs) में रीडर मोड उपलब्ध नहीं था।\n• अब: ट्रांसलेट बार पर Aa बटन या ... मेनू से पूरा रीडर मोड खुलता है (नीचे स्क्रीनशॉट देखें), जिसमें One UI फ्रॉस्टेड ग्लास बार (A-/A+, लाइट/सेपिया/डार्क), इमेज लोडिंग और अनुवादित पेज सपोर्ट शामिल है।",
                "क्लीन स्टार्ट पेज और शॉर्टकट नाम",
                "सीधे क्लीन स्टार्ट पेज पर खुलना\n• ✕ से बंद करने के बाद ब्राउज़र बिना पिछली साइट दिखाए तुरंत क्लीन स्टार्ट पेज पर खुलता है और पुराने टैब सुरक्षित रहते हैं।\n\n2-लाइन शॉर्टकट नाम\n• लंबे शॉर्टकट नाम बिना कटे 2 लाइनों में साफ दिखते हैं।",
                "... मेनू और एक्सटेंशन पॉपअप की स्पष्टता",
                "बिना हार्डवेयर ब्लर वाले फोन के लिए साफ बैकग्राउंड\n• जिन फोन में हार्डवेयर विंडो ब्लर नहीं है (जैसे Galaxy A सीरीज), उनमें ... मेनू और एक्सटेंशन पॉपअप अपने आप साफ सॉलिड बैकग्राउंड दिखाते हैं।\n• एक्सटेंशन पॉपअप के आइकन/हेडर का कंट्रास्ट सुधारा गया।",
                "डेवलपर की ओर से",
                "SBrowserX पूरी तरह मुफ्त और मेरे खाली समय में बनाया जाता है। बग या सुझाव के लिए GitHub Issues पर लिखें। SBrowserX उपयोग करने के लिए धन्यवाद! 😊",
                "धन्यवाद, समझ गया",
                "↓ नीचे तक स्क्रॉल करें",
            };
            case "zh": return new String[] {
                "SBrowserX 更新内容",
                "★ 应用内标签页 (Custom Tabs) 阅读模式",
                "在 Telegram、WhatsApp、Discord、Gmail、X 和 Reddit 中畅享纯净阅读\n• 以前：在应用内标签页（Custom Tabs）打开链接时无法使用阅读模式。\n• 现在：可通过翻译栏的 Aa 按钮或 ... 菜单直接开启完整阅读模式（见下方截图），配备 One UI 磨砂底栏（A-/A+、浅色/护眼/深色）、懒加载图片与字幕，并支持已翻译页面。",
                "纯净启动页与快捷方式标题",
                "冷启动瞬间打开纯净启动页\n• 通过 ✕ 关闭浏览器后重新打开时，直接进入纯净启动页且不再闪现上一个网页，后台标签页完整保留。\n\n快捷方式双行标题\n• 较长的快捷方式名称自动换行显示为 2 行，不遮挡下一行。",
                "... 菜单与扩展弹窗可读性",
                "无硬件模糊设备的智能纯色背景\n• 在不支持硬件窗口模糊的设备上（如 Galaxy A 系列或开启减少透明度时），... 菜单和扩展弹窗自动切换为清晰不透明背景；支持设备保留磨砂效果。\n• 修复扩展弹窗深浅色模式图标与标题对比度。",
                "开发者的话",
                "SBrowserX 完全免费且由个人在业余时间维护。反馈问题或建议请前往 GitHub Issues。感谢使用 SBrowserX！😊",
                "好的，明白了",
                "↓ 请滚动到底部",
            };
            case "ja": return new String[] {
                "SBrowserX の新機能",
                "★ アプリ内タブ (Custom Tabs) のリーダーモード",
                "Telegram・WhatsApp・Discord・Gmail・X・Reddit 内で快適に記事を読む\n• 以前: アプリ内タブ (Custom Tabs) ではリーダーモードが使えませんでした。\n• 現在: 翻訳バーの Aa ボタンまたは ... メニューからリーダーモードを起動できます（下のスクリーンショット参照）。One UI フロストガラスバー (A-/A+、ライト/セピア/ダーク)、画像読み込み、翻訳済みページに対応。",
                "クリーンスタートとショートカット名",
                "起動時に即クリーンスタートページ\n• ✕ で閉じた後の再起動時に前のサイトが一瞬映ることなく、すぐ新しいスタートページが開き、既存タブもそのまま保持されます。\n\nショートカット名の2行表示\n• 長い名前も2行にきれいに折り返され、下の行と重なりません。",
                "... メニューと拡張機能ポップアップの視認性",
                "ハードウェアブラー非対応端末での自動不透明表示\n• ウィンドウブラー非対応端末（Galaxy A シリーズなど）では ... メニューと拡張機能ポップアップが自動で読みやすい不透明背景になります。\n• 拡張機能ポップアップのアイコン・見出しのコントラストを改善しました。",
                "開発者より",
                "SBrowserX は空き時間に完全無料で個人開発しています。不具合報告や要望は GitHub Issues へお願いします。いつもご利用ありがとうございます！😊",
                "了解しました",
                "↓ 一番下までスクロールしてください",
            };
            case "ko": return new String[] {
                "SBrowserX 새 기능",
                "★ 인앱 탭(Custom Tabs) 읽기 모드",
                "Telegram, WhatsApp, Discord, Gmail, X, Reddit 안에서 깔끔한 기사 읽기\n• 이전: 앱 내 탭(Custom Tabs)에서는 읽기 모드를 사용할 수 없었습니다.\n• 현재: 번역 바의 Aa 버튼 또는 ... 메뉴에서 바로 읽기 모드를 열 수 있습니다(아래 스크린샷 참고). One UI 반투명 하단 바(A-/A+, 라이트/세피아/다크), 이미지 로딩 및 번역 페이지 지원.",
                "깔끔한 시작 페이지와 바로가기 이름",
                "종료 후 즉시 새 시작 페이지 열기\n• ✕로 닫은 뒤 다시 실행해도 이전 사이트가 깜빡이지 않고 바로 깨끗한 시작 페이지가 열리며 기존 탭은 그대로 유지됩니다.\n\n바로가기 이름 2줄 표시\n• 긴 이름도 잘리지 않고 2줄로 깔끔하게 줄바꿈됩니다.",
                "... 메뉴 및 확장 프로그램 팝업 가독성",
                "하드웨어 블러 미지원 기기 자동 불투명 배경\n• 하드웨어 창 블러가 없는 기기(Galaxy A 시리즈 등)에서는 ... 메뉴와 확장 팝업이 자동으로 선명한 불투명 배경으로 표시됩니다.\n• 확장 팝업 아이콘과 섹션 제목 대비를 개선했습니다.",
                "개발자의 말",
                "SBrowserX는 여가 시간에 무료로 혼자 개발하고 있습니다. 버그나 제안은 GitHub Issues에 남겨 주세요. 이용해 주셔서 감사합니다! 😊",
                "확인했습니다",
                "↓ 끝까지 스크롤하세요",
            };
            case "id": return new String[] {
                "Yang Baru di SBrowserX",
                "★ Mode Baca di Tab Dalam Aplikasi (Custom Tabs)",
                "Baca artikel bersih di Telegram, WhatsApp, Discord, Gmail, X, dan Reddit\n• Sebelumnya: Mode Baca tidak tersedia di tautan Custom Tabs dalam aplikasi.\n• Sekarang: Mode Baca penuh tersedia lewat tombol Aa di bilah terjemahan atau menu ... (lihat tangkapan layar). Dilengkapi bilah kaca One UI (A-/A+, Terang/Sepia/Gelap) dan mendukung halaman terjemahan.",
                "Halaman Awal Bersih & Label Pintasan",
                "Langsung buka Halaman Awal bersih\n• Setelah ditutup lewat ✕, browser langsung membuka halaman awal bersih tanpa kilasan situs sebelumnya, sementara tab lama tetap aman.\n\nLabel 2 baris\n• Nama pintasan panjang kini terbungkus rapi hingga 2 baris tanpa tumpang tindih.",
                "Keterbacaan Menu ... & Popup Ekstensi",
                "Latar solid otomatis tanpa blur perangkat keras\n• Di ponsel tanpa blur jendela perangkat keras (seperti seri Galaxy A), menu ... dan popup Ekstensi otomatis memakai latar solid yang jelas.\n• Kontras ikon dan judul popup Ekstensi diperbaiki.",
                "Dari pengembang",
                "SBrowserX dibuat dan dirawat sepenuhnya gratis di waktu luang. Untuk laporan bug atau saran, silakan buka GitHub Issues. Terima kasih telah menggunakan SBrowserX! 😊",
                "Mengerti, terima kasih",
                "↓ Gulir ke paling bawah",
            };
            case "vi": return new String[] {
                "Có gì mới trong SBrowserX",
                "★ Chế độ đọc trong tab ứng dụng (Custom Tabs)",
                "Đọc bài gọn gàng trong Telegram, WhatsApp, Discord, Gmail, X và Reddit\n• Trước đây: không có Chế độ đọc khi mở liên kết bằng Custom Tabs.\n• Hiện tại: mở Chế độ đọc trực tiếp qua nút Aa trên thanh dịch hoặc menu ... (xem ảnh bên dưới), có thanh kính mờ One UI (A-/A+, Sáng/Sepia/Tối), tải đầy đủ ảnh và hoạt động trên cả trang đã dịch.",
                "Khởi động sạch và tên lối tắt",
                "Mở ngay trang bắt đầu sạch\n• Sau khi đóng bằng ✕, trình duyệt mở thẳng trang bắt đầu sạch không chớp lại trang cũ, vẫn giữ nguyên các tab nền.\n\nTên lối tắt 2 dòng\n• Tên lối tắt dài tự xuống 2 dòng gọn gàng không đè hàng dưới.",
                "Độ rõ của menu ... và cửa sổ Tiện ích",
                "Nền đặc tự động khi máy không có làm mờ phần cứng\n• Trên thiết bị không hỗ trợ làm mờ cửa sổ phần cứng (như dòng Galaxy A), menu ... và cửa sổ Tiện ích tự chuyển sang nền đặc dễ đọc.\n• Cải thiện độ tương phản biểu tượng và tiêu đề cửa sổ Tiện ích.",
                "Từ tác giả",
                "SBrowserX được phát triển hoàn toàn miễn phí trong thời gian rảnh. Mọi báo lỗi hay góp ý xin gửi lên GitHub Issues. Cảm ơn bạn đã dùng SBrowserX! 😊",
                "Cảm ơn, đã hiểu",
                "↓ Cuộn xuống cuối danh sách",
            };
            case "nl": return new String[] {
                "Nieuw in SBrowserX",
                "★ Leesmodus in in-app tabbladen (Custom Tabs)",
                "Rustig lezen in Telegram, WhatsApp, Discord, Gmail, X en Reddit\n• Eerder: in Custom Tabs binnen apps was geen Leesmodus beschikbaar.\n• Nu: volledige Leesmodus via de Aa-knop op de vertaalbalk of via Reader Mode in het ...-menu (zie screenshot). Met zwevende One UI-balk (A-/A+, Licht/Sepia/Donker), afbeeldingen en ondersteuning voor vertaalde pagina's.",
                "Schone startpagina & snelkoppelingsnamen",
                "Direct een schone startpagina\n• Na sluiten via ✕ opent de browser direct op een schone startpagina zonder flits van de vorige site, terwijl je tabbladen bewaard blijven.\n\nNamen op 2 regels\n• Lange namen op de startpagina lopen netjes door op 2 regels zonder overlap.",
                "Leesbaarheid van ...-menu & Extensies",
                "Automatische egale achtergrond zonder hardware-blur\n• Op toestellen zonder hardware venstervervaging (zoals Galaxy A) krijgen het ...-menu en Extensies automatisch een duidelijke egale achtergrond.\n• Contrast van pictogrammen en koppen in Extensies verbeterd.",
                "Van de ontwikkelaar",
                "SBrowserX wordt volledig gratis in mijn vrije tijd ontwikkeld. Meld bugs of ideeën via GitHub Issues. Bedankt voor het gebruiken van SBrowserX! 😊",
                "Begrepen, bedankt",
                "↓ Scroll helemaal naar beneden",
            };
            case "sw": return new String[] {
                "Vipya katika SBrowserX",
                "★ Hali ya Kusoma kwenye Vichupo vya Programu (Custom Tabs)",
                "Soma makala kwa utulivu ndani ya Telegram, WhatsApp, Discord, Gmail, X na Reddit\n• Awali: Hali ya Kusoma haikupatikana kwenye Custom Tabs.\n• Sasa: fungua Hali ya Kusoma kupitia kitufe cha Aa au menyu ya ... (tazama picha chini), ikiwa na upau wa One UI (A-/A+, Mwanga/Sepia/Giza) na msaada wa kurasa zilizotafsiriwa.",
                "Ukurasa Safi wa Mwanzo na Majina ya Njia za Mkato",
                "Fungua ukurasa safi wa mwanzo papo hapo\n• Ukifunga kwa ✕, kivinjari hufungua ukurasa safi wa mwanzo bila kuonyesha tovuti iliyopita huku vichupo vyako vikibaki salama.\n\nMajina ya mistari 2\n• Majina marefu ya njia za mkato sasa yanajipanga vizuri katika mistari 2.",
                "Usomaji wa Menyu ya ... na Dirisha la Viendelezi",
                "Mandharinyuma safi bila ukungu wa maunzi\n• Kwenye simu zisizo na ukungu wa dirisha (kama Galaxy A), menyu ya ... na Viendelezi huonyesha mandharinyuma thabiti yenye kusomeka wazi.\n• Utofautishaji wa ikoni na vichwa vya Viendelezi umeboreshwa.",
                "Kutoka kwa msanidi",
                "SBrowserX inatengenezwa bure kabisa katika muda wangu wa ziada. Tafadhali ripoti hitilafu au mapendekezo kupitia GitHub Issues. Asante kwa kutumia SBrowserX! 😊",
                "Asante, nimeelewa",
                "↓ Sogeza hadi chini",
            };
            default: return new String[] {
                "What's New in SBrowserX",
                "★ Reader Mode in In-App Tabs (Custom Tabs)",
                "Clean reading inside Telegram, WhatsApp, Discord, Gmail, X, Reddit, and other apps\n• Before: when opening a link inside an app (Custom Tab, without switching to the full browser), built-in Reader Mode was unavailable and articles stayed cluttered with ads and sidebars.\n• Now: full Reader Mode is available directly inside Custom Tabs. Launch it from the Aa button on the floating translate bar or via Reader Mode in the ... menu (shown in the screenshot below).\n\nOne UI frosted-glass reader dock & translation support\n• A compact frosted-glass dock at the bottom (synced to your bottom bar transparency and auto-hiding as you scroll) gives instant font sizing (A- / A+), Light / Sepia / Dark themes, and close.\n• Lazy-loaded images and captions load cleanly, and Reader Mode works even on already translated pages.",
                "Clean Start Page & Wrapping Shortcut Labels",
                "Instant Clean Start Page on cold launch\n• Before: with 'Always open clean start page' enabled, closing the browser via ✕ or Recents still reopened the last visited website.\n• Now: the browser opens straight to a clean Start Page with zero flash of the previous site, while keeping all your background tabs intact and leaving external links, rotation, and Secret Mode untouched.\n\nTwo-line shortcut labels on Start Page\n• Before: long shortcut names were cut off on a single line.\n• Now: labels wrap neatly up to 2 lines without overlapping the row below.",
                "Tools Menu & Extensions Popup Readability",
                "Smart blur fallback for the 3-dot menu & Extensions popup\n• Before: on phones without hardware window blur (such as Galaxy A series or when 'Reduce transparency and blur' is enabled), the 3-dot menu rendered with raw alpha transparency and unreadable bleed-through.\n• Now: SBrowserX checks hardware window blur support. Devices with hardware blur keep frosted glass, while devices without it automatically use a clean solid opaque background for crisp readability.\n\nExtensions popup contrast & clean address bar search\n• Fixed low-contrast action icons (gear, close, pin, 3-dots) in Dark Mode and faint section headers in Light Mode inside the Extensions popup over any wallpaper.\n• Stock Samsung promotional Quick Access shortcuts no longer pop up when tapping the address bar while SBrowserX Start Page is enabled.",
                "From the developer",
                "SBrowserX is built and maintained completely free of charge, solo, and in my spare time. Thank you for your patience and understanding if fixes or new ideas take a little time.\n\nFor bug reports and feature requests, please open an issue on GitHub (social media and chats get too many notifications and messages are easy to miss). Thank you for using SBrowserX and helping make it better! 😊",
                "Got it, thanks",
                "↓ Scroll down to the bottom",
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
