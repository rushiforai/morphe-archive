package dev.vortexnode.sbrowserx.extension;

/**
 * Localized strings for the SBrowserX "What's New" (v1.4.1) and first-launch "Welcome" sheets
 * across all 20 supported languages.
 * Array format (11 items):
 * [0] title, [1] promoHeader, [2] promoBody,
 * [3] addedHeader, [4] addedBody,
 * [5] improvedHeader, [6] improvedBody,
 * [7] removedHeader, [8] removedBody,
 * [9] checkboxText, [10] scrollHint
 */
public final class SBrowserXChangelogLocales {
    private SBrowserXChangelogLocales() {}

    public static String[] get(String lang) {
        if (lang == null) lang = "en";
        switch (lang) {
            case "ru": return new String[] {
                "Что нового в SBrowserX",
                "★ Компактный режим без белых полос",
                "Долгожданная победа после множества итераций:\n• Как было: в компактном макете сверху и снизу на стартовой странице оставались заметные белые полосы, а в компактной адресной строке проскакивал служебный адрес.\n• Как стало: белые полосы полностью побеждены. Обои бесшовно тянутся от самого верха статус-бара до нижней панели навигации, а в строке отображается чистое «Поиск или URL».",
                "Новая нативная стартовая страница и кастомизация",
                "Глубокая переработка архитектуры под капотом\nСерьёзная перестройка всей логики и структуры стартовой страницы с нуля:\n• Как было: стартовая работала как отдельная локальная страница, из-за чего случались мигания при запуске, редкая ошибка «Адрес null недоступен» и лишние записи в истории.\n• Как стало: вся стартовая встроена напрямую в нативный слой браузера. Мгновенный запуск без миганий, ноль ошибок «null», чистая история и корректная кнопка «Назад».\n\nВиджет погоды (3 стиля + обновление по тапу)\nГибкий внешний вид и быстрое обновление прогноза:\n• Как было: один фиксированный виджет без выбора стиля и без ручного обновления по нажатию.\n• Как стало: на выбор 3 стиля: Обычный (по умолчанию), Компактный (в одну строку) и Крупный (Hero) с большой температурой и описанием погоды. Тап по виджету в любом стиле сразу обновляет прогноз.\n\nПолный контроль над сеткой ярлыков\nТонкая настройка сетки под любой экран и обои:\n• Как было: ярлыки шли в фиксированном порядке, с обязательными подписями и жёсткими размерами и отступами.\n• Как стало: перестановка ярлыков местами (← / → при долгом нажатии), скрытие подписей под иконками, а также живые ползунки размера плиток и вертикального отступа всей сетки.\n\nПрозрачность стекла и кнопки + / ⚙\nЧистый вид обоев и удобное расположение элементов управления:\n• Как было: фиксированная плотность подложек, а кнопки + и ⚙ были закреплены в одном месте.\n• Как стало: ползунок прозрачности стекла в реальном времени для погоды, плиток и кнопок. Сами кнопки + и ⚙ можно перенести в любой из 4 углов экрана или полностью скрыть.\n\nВыбор экрана при запуске и чистая «Домашняя страница»\nПредсказуемый старт браузера и порядок в настройках:\n• Как было: браузер всегда стартовал по одному сценарию, а в разделе «Домашняя страница» оставались лишние пункты от Samsung.\n• Как стало: можно выбрать старт с последней открытой вкладки или всегда с чистой стартовой страницы. В «Домашней странице» оставлены только «Стартовая страница SBrowserX» (с синей шестерёнкой быстрого перехода) и «Пользовательская страница».",
                "Тёмная тема, AMOLED и исправления",
                "Ручное переключение темы сайтов из бокового всплывающего меню\nПочинена работа ручного переключателя «Светлый / Тёмный режим»:\n• Как было: переключатель во всплывающем меню часто не реагировал, сбрасывался или конфликтовал с общей темой браузера.\n• Как стало: переключение исправлено и работает мгновенно и стабильно как в светлой, так и в тёмной теме браузера.\n\nAMOLED-режим (Экспериментально)\nЧестный статус функции, которая ещё находится в доработке:\n• Как было: режим выглядел как полностью готовый, хотя на части устройств и страниц ещё встречались шероховатости.\n• Как стало: во всех разделах настроек добавлена пометка «Экспериментально», а при обновлении режим безопасно переведён в стандартную тёмную тему. Функция ещё нуждается в дополнительной отладке и полировке, но при желании её по-прежнему можно включить вручную.\n\nКлавиатура на не-Samsung устройствах\nУлучшена совместимость с OnePlus, Pixel и другими смартфонами:\n• Как было: после ввода адреса и нажатия Enter экранная клавиатура (включая Gboard) могла оставаться открытой поверх страницы.\n• Как стало: клавиатура корректно скрывается сразу после нажатия Enter.",
                "",
                "",
                "Спасибо, всё понятно",
                "↓ Пролистайте список до конца",
            };
            case "uk": return new String[] {
                "Що нового в SBrowserX",
                "★ Компактний режим без білих смуг",
                "Довгоочікувана перемога після безлічі ітерацій:\n• Як було: у компактному макеті зверху та знизу на стартовій залишалися помітні білі смуги, а в компактному рядку з'являлася службова адреса.\n• Як стало: білі смуги повністю прибрано. Шпалери безшовно тягнуться від статус-бара до панелі навігації, а в рядку чисте «Пошук або URL».",
                "Нова нативна стартова сторінка та кастомізація",
                "Глибока переробка архітектури під капотом\nСерйозна перебудова всієї логіки й структури стартової з нуля:\n• Як було: стартова працювала як окрема локальна сторінка, через що траплялися мерехтіння, рідкісна помилка «null» і зайві записи в історії.\n• Як стало: стартова повністю вбудована в нативний шар браузера. Миттєвий запуск без мерехтінь, нуль помилок «null», чиста історія й коректна кнопка «Назад».\n\nВіджет погоди (3 стилі + оновлення по тапу)\nГнучкий вигляд і швидке оновлення прогнозу:\n• Як було: один фіксований віджет без вибору стилю й ручного оновлення.\n• Як стало: на вибір 3 стилі: Звичайний (за замовчуванням), Компактний (в один рядок) і Великий (Hero) з великою температурою та описом погоди. Натискання одразу оновлює прогноз.\n\nПовний контроль над сіткою ярликів\nТочне налаштування під будь-який екран і шпалери:\n• Як було: ярлики мали фіксований порядок, обов'язкові підписи та жорсткі розміри.\n• Як стало: перестановка ярликів (← / → при довгому натисканні), приховування підписів, а також живі повзунки розміру плиток і вертикального відступу.\n\nПрозорість скла та кнопки + / ⚙\nЧистий вигляд шпалер і зручне розміщення кнопок:\n• Як було: фіксована прозорість підкладок, а кнопки + і ⚙ були закріплені в одному місці.\n• Як стало: повзунок прозорості скла в реальному часі; кнопки + і ⚙ можна перенести в будь-який із 4 кутів або повністю приховати.\n\nВибір екрана при запуску й чиста «Домашня сторінка»\nПередбачуваний старт і порядок у налаштуваннях:\n• Як було: один фіксований сценарій запуску та зайві пункти Samsung у «Домашній сторінці».\n• Як стало: старт з останньої вкладки або завжди з чистої стартової; у «Домашній сторінці» лише «Стартова сторінка SBrowserX» (із синьою шестернею) та «Користувацька сторінка».",
                "Темна тема, AMOLED та виправлення",
                "Ручне перемикання теми сайтів із бічного спливаючого меню\nВиправлено роботу ручного перемикача «Світлий / Темний режим»:\n• Як було: перемикач у меню часто не реагував, скидався або конфліктував із темою браузера.\n• Як стало: працює миттєво й стабільно як у світлій, так і в темній темі браузера.\n\nРежим AMOLED (Експериментально)\nЧесний статус функції, яка ще в доопрацюванні:\n• Як було: режим виглядав як повністю готовий, хоча на частині пристроїв ще траплялися шорсткості.\n• Як стало: додано позначку «Експериментально», а при оновленні режим безпечно переведено у стандартну темну тему. Функція ще потребує відлагодження та полірування, але її можна увімкнути вручну.\n\nКлавіатура на не-Samsung пристроях\nПокращено сумісність із OnePlus, Pixel та іншими смартфонами:\n• Як було: після натискання Enter клавіатура могла залишатися відкритою поверх сторінки.\n• Як стало: клавіатура коректно ховається одразу після Enter.",
                "",
                "",
                "Дякую, усе зрозуміло",
                "↓ Прогорніть список до кінця",
            };
            case "es": return new String[] {
                "Novedades en SBrowserX",
                "★ Modo Compacto sin barras blancas",
                "Un logro muy esperado tras muchas iteraciones:\n• Antes: en modo Compacto quedaban barras blancas arriba y abajo en la página de inicio y aparecía una dirección interna.\n• Ahora: las barras blancas desaparecieron por completo. El fondo se extiende sin cortes desde la barra de estado hasta la de navegación con una barra limpia.",
                "Nueva página de inicio nativa y personalización",
                "Profunda reconstrucción de la arquitectura interna\nToda la lógica y estructura de la página de inicio se reconstruyó desde cero:\n• Antes: funcionaba como una página local separada con parpadeos, errores «null» y entradas extra en el historial.\n• Ahora: integrada directamente en la capa nativa del navegador. Inicio instantáneo sin parpadeos, cero errores «null», historial limpio y botón Atrás correcto.\n\nWidget del clima (3 estilos + toque para actualizar)\nDiseño flexible y actualización al instante:\n• Antes: un solo estilo fijo sin actualización manual al tocar.\n• Ahora: 3 estilos disponibles: Estándar (predeterminado), Compacto (una línea) y Grande (Hero) con descripción del clima. Toca el widget para actualizar.\n\nControl total de la cuadrícula de accesos\nAjuste fino para cualquier pantalla y fondo:\n• Antes: orden fijo, etiquetas obligatorias y tamaños rígidos.\n• Ahora: reordena accesos (← / → con pulsación larga), oculta etiquetas y ajusta en vivo el tamaño de los iconos y el margen superior.\n\nOpacidad del cristal y botones + / ⚙\nFondo más limpio y controles donde quieras:\n• Antes: opacidad fija y botones + y ⚙ en una sola posición.\n• Ahora: control en vivo de opacidad del cristal; mueve + y ⚙ a cualquiera de las 4 esquinas o ocúltalos por completo.\n\nPantalla de inicio al abrir y «Página de inicio» limpia\nInicio predecible y ajustes ordenados:\n• Antes: un solo modo de inicio y opciones extra de Samsung en «Página de inicio».\n• Ahora: elige reanudar la última pestaña o abrir siempre una página de inicio limpia; solo quedan «Página de inicio SBrowserX» y «Página personalizada».",
                "Modo oscuro, AMOLED y correcciones",
                "Cambio manual del tema de sitios desde el menú emergente\nSe reparó el interruptor manual Claro / Oscuro:\n• Antes: el interruptor del menú emergente fallaba o chocaba con el tema del navegador.\n• Ahora: funciona al instante y de forma estable en ambos temas del navegador.\n\nModo AMOLED (Experimental)\nEstado transparente para una función aún en desarrollo:\n• Antes: aparecía como función finalizada pese a pequeños fallos en algunos dispositivos.\n• Ahora: marcado como «Experimental» y cambiado al modo oscuro estándar al actualizar. Aún necesita afinación y pulido, pero puede activarse manualmente.\n\nTeclado en dispositivos no Samsung\nMejor compatibilidad en OnePlus, Pixel y otros teléfonos:\n• Antes: el teclado podía quedar abierto tras pulsar Enter.\n• Ahora: el teclado se cierra correctamente al instante tras Enter.",
                "",
                "",
                "Gracias, entendido",
                "↓ Desplázate hasta el final",
            };
            case "pt": return new String[] {
                "Novidades no SBrowserX",
                "★ Modo Compacto sem faixas brancas",
                "Uma conquista muito aguardada após várias iterações:\n• Antes: no modo Compacto sobravam faixas brancas no topo e na base da página inicial, além de um endereço interno na barra.\n• Agora: faixas brancas eliminadas por completo. O papel de parede vai da barra de status até a de navegação sem cortes e a barra fica limpa.",
                "Nova página inicial nativa e personalização",
                "Reconstrução profunda da arquitetura interna\nToda a lógica e estrutura da página inicial foi refeita do zero:\n• Antes: rodava como página local separada com piscadas, erro «null» e histórico poluído.\n• Agora: integrada direto na camada nativa do navegador. Abertura instantânea, zero erros «null», histórico limpo e botão Voltar preciso.\n\nWidget de clima (3 estilos + toque para atualizar)\nVisual flexível e atualização rápida:\n• Antes: um único estilo fixo sem atualização manual por toque.\n• Agora: 3 estilos disponíveis: Padrão, Compacto (uma linha) e Grande (Hero) com descrição do tempo. Toque no widget para atualizar.\n\nControle total da grade de atalhos\nAjuste fino para qualquer tela e papel de parede:\n• Antes: ordem fixa, legendas obrigatórias e tamanhos rígidos.\n• Agora: reordene atalhos (← / → ao segurar), oculte legendas e ajuste ao vivo o tamanho dos blocos e o espaçamento superior.\n\nOpacidade do vidro e botões + / ⚙\nPapel de parede limpo e controles onde preferir:\n• Antes: transparência fixa e botões + e ⚙ presos em um canto.\n• Agora: controle ao vivo da opacidade do vidro; mova + e ⚙ para qualquer um dos 4 cantos ou oculte-os.\n\nTela ao iniciar e «Página inicial» organizada\nInício previsível e ajustes sem poluição:\n• Antes: apenas um modo de abertura e opções extras da Samsung.\n• Agora: retome a última aba ou abra sempre a página inicial limpa; apenas «Página inicial SBrowserX» e «Página personalizada».",
                "Modo escuro, AMOLED e correções",
                "Alternância manual de tema de sites no menu pop-up\nCorrigido o botão manual Claro / Escuro:\n• Antes: falhava ou conflitava com o tema geral do navegador.\n• Agora: alterna sites instantaneamente nos modos claro e escuro.\n\nModo AMOLED (Experimental)\nStatus transparente de um recurso em evolução:\n• Antes: parecia pronto apesar de detalhes pendentes em alguns aparelhos.\n• Agora: marcado como «Experimental» e redefinido para o modo escuro padrão ao atualizar. Ainda precisa de ajustes e polimento, mas pode ser ativado manualmente.\n\nTeclado em aparelhos não Samsung\nMelhor compatibilidade em OnePlus, Pixel e outros:\n• Antes: o teclado podia ficar aberto após pressionar Enter.\n• Agora: fecha corretamente logo após Enter.",
                "",
                "",
                "Obrigado, entendi",
                "↓ Role até o final",
            };
            case "de": return new String[] {
                "Neu in SBrowserX",
                "★ Kompaktmodus ohne weiße Balken",
                "Ein lang ersehnter Durchbruch nach vielen Iterationen:\n• Vorher: im Kompaktmodus blieben oben und unten weiße Balken auf der Startseite sichtbar und eine interne Adresse erschien in der Leiste.\n• Jetzt: vollständig behoben. Das Hintergrundbild reicht nahtlos von der Status- bis zur Navigationsleiste und die Adressleiste bleibt sauber.",
                "Neue native Startseite & tiefgreifende Anpassung",
                "Grundlegende Überarbeitung unter der Haube\nDie gesamte Logik und Struktur der Startseite wurde von Grund auf neu gebaut:\n• Vorher: lief als separate lokale Seite mit gelegentlichem Flackern, «null»-Fehlern und unnötigen Verlaufseinträgen.\n• Jetzt: direkt in die native Browserschicht integriert. Sofortstart ohne Flackern, null «null»-Fehler, sauberer Verlauf und korrekte Zurück-Navigation.\n\nWetter-Widget (3 Stile + Tippen zum Aktualisieren)\nFlexibles Design und schnelles Aktualisieren:\n• Vorher: nur ein fester Stil ohne manuelles Aktualisieren per Tipp.\n• Jetzt: 3 Stile zur Auswahl: Standard, Kompakt (einzeilig) und Groß (Hero) mit Wetterbeschreibung. Tippen aktualisiert sofort.\n\nVolle Kontrolle über das Verknüpfungsraster\nFeinabstimmung für jeden Bildschirm:\n• Vorher: feste Reihenfolge, Pflichtbeschriftungen und starre Größen.\n• Jetzt: Sortieren per langem Druck (← / →), Namen ausblenden sowie Live-Regler für Kachelgröße und oberen Abstand.\n\nGlas-Deckkraft & + / ⚙-Buttons\nFreier Blick auf das Hintergrundbild:\n• Vorher: feste Deckkraft und fest platzierte + / ⚙-Buttons.\n• Jetzt: Live-Regler für die Glas-Deckkraft; + und ⚙ lassen sich in jede der 4 Ecken verschieben oder komplett ausblenden.\n\nStartverhalten & aufgeräumte Startseiten-Einstellungen\nVorhersehbarer Start und klare Optionen:\n• Vorher: festes Startverhalten und überflüssige Samsung-Einträge.\n• Jetzt: letzten Tab fortsetzen oder immer leere Startseite öffnen; nur noch «SBrowserX-Startseite» und «Benutzerdefinierte Seite».",
                "Dunkelmodus, AMOLED & Fehlerbehebungen",
                "Manueller Website-Design-Schalter im Popup-Menü\nDer manuelle Hell/Dunkel-Schalter wurde repariert:\n• Vorher: reagierte oft nicht oder stand im Konflikt mit dem Browser-Theme.\n• Jetzt: schaltet Websites sofort und zuverlässig in beiden Browser-Themes um.\n\nAMOLED-Modus (Experimentell)\nKlarer Status für eine noch reifende Funktion:\n• Vorher: wirkte wie fertiggestellt, trotz kleinerer Fehler auf manchen Geräten.\n• Jetzt: überall als «Experimentell» markiert und beim Update sicher auf den Standard-Dunkelmodus zurückgesetzt. Benötigt noch Feinschliff und Politur, bleibt aber manuell aktivierbar.\n\nTastatur auf Nicht-Samsung-Geräten\nBessere Kompatibilität auf OnePlus, Pixel und weiteren Geräten:\n• Vorher: Tastatur blieb nach Enter teils geöffnet.\n• Jetzt: schließt zuverlässig direkt nach Enter.",
                "",
                "",
                "Verstanden",
                "↓ Bis zum Ende scrollen",
            };
            case "fr": return new String[] {
                "Nouveautés de SBrowserX",
                "★ Mode Compact sans bandes blanches",
                "Une victoire très attendue après de nombreuses itérations :\n• Avant : en mode Compact, des bandes blanches restaient en haut et en bas de la page d'accueil et une adresse interne apparaissait.\n• Maintenant : totalement supprimées. Le fond d'écran s'étend sans coupure de la barre d'état à la barre de navigation et la barre reste propre.",
                "Nouvelle page d'accueil native et personnalisation",
                "Refonte profonde de l'architecture interne\nToute la logique et la structure de l'accueil ont été reconstruites de zéro :\n• Avant : page locale séparée avec scintillements, erreurs « null » et historique encombré.\n• Maintenant : intégrée directement dans la couche native du navigateur. Lancement instantané, zéro erreur « null », historique propre et retour fiable.\n\nWidget météo (3 styles + appui pour actualiser)\nStyle flexible et mise à jour immédiate :\n• Avant : un seul style fixe sans actualisation tactile.\n• Maintenant : 3 styles au choix : Standard, Compact (une ligne) et Grand (Hero) avec description météo. Appuyez pour actualiser.\n\nContrôle total de la grille de raccourcis\nRéglage précis pour chaque écran :\n• Avant : ordre fixe, libellés obligatoires et dimensions figées.\n• Maintenant : réorganisation par appui long (← / →), masquage des titres et curseurs en direct pour la taille et la marge supérieure.\n\nOpacité du verre et boutons + / ⚙\nFond d'écran dégagé et contrôles modulables :\n• Avant : opacité fixe et boutons + / ⚙ bloqués au même endroit.\n• Maintenant : curseur d'opacité en direct ; placez + et ⚙ dans l'un des 4 coins ou masquez-les.\n\nChoix au démarrage et Page d'accueil épurée\nDémarrage prévisible et réglages simplifiés :\n• Avant : un seul comportement au lancement et des options Samsung superflues.\n• Maintenant : reprenez le dernier onglet ou ouvrez une page d'accueil vierge ; uniquement « Page d'accueil SBrowserX » et « Page personnalisée ».",
                "Mode sombre, AMOLED et correctifs",
                "Bascule manuelle du thème des sites dans le menu contextuel\nCorrection du bouton manuel Clair / Sombre :\n• Avant : ne répondait pas ou entrait en conflit avec le thème du navigateur.\n• Maintenant : bascule immédiatement et proprement dans les thèmes clair et sombre.\n\nMode AMOLED (Expérimental)\nStatut transparent pour une option encore en cours de finition :\n• Avant : semblait finalisé malgré quelques imperfections selon les appareils.\n• Maintenant : marqué « Expérimental » et remis en mode sombre standard à la mise à jour. Nécessite encore du peaufinage, mais reste activable manuellement.\n\nClavier sur appareils non-Samsung\nMeilleure compatibilité sur OnePlus, Pixel et autres :\n• Avant : le clavier pouvait rester ouvert après Entrée.\n• Maintenant : se ferme immédiatement après Entrée.",
                "",
                "",
                "Merci, j'ai compris",
                "↓ Faites défiler jusqu'en bas",
            };
            case "it": return new String[] {
                "Novità di SBrowserX",
                "★ Modalità Compatta senza barre bianche",
                "Un traguardo atteso dopo molte iterazioni:\n• Prima: in modalità Compatta restavano barre bianche sopra e sotto nella pagina iniziale con un indirizzo interno visibile.\n• Ora: eliminate completamente. Lo sfondo scorre senza interruzioni dalla barra di stato a quella di navigazione e la barra è pulita.",
                "Nuova pagina iniziale nativa e personalizzazione",
                "Profonda riprogettazione dell'architettura interna\nLogica e struttura della pagina iniziale ricostruite da zero:\n• Prima: pagina locale separata con sfarfallii, errori «null» e cronologia sporca.\n• Ora: integrata nello strato nativo del browser. Avvio istantaneo, zero errori «null», cronologia pulita e tasto Indietro corretto.\n\nWidget meteo (3 stili + tocco per aggiornare)\nAspetto flessibile e aggiornamento rapido:\n• Prima: un solo stile fisso senza aggiornamento al tocco.\n• Ora: 3 stili tra cui scegliere: Standard, Compatto (una riga) e Grande (Hero) con descrizione meteo. Tocca per aggiornare.\n\nControllo completo delle scorciatoie\nRegolazione precisa per ogni schermo:\n• Prima: ordine fisso, etichette obbligatorie e dimensioni rigide.\n• Ora: riordino con pressione lunga (← / →), nascondi etichette e cursori live per dimensione e margine superiore.\n\nOpacità vetro e pulsanti + / ⚙\nSfondo più pulito e comandi dove preferisci:\n• Prima: opacità fissa e pulsanti + / ⚙ bloccati in un solo punto.\n• Ora: cursore live per opacità vetro; sposta + e ⚙ in uno dei 4 angoli o nascondili.\n\nScelta all'avvio e «Pagina iniziale» pulita\nAvvio prevedibile e impostazioni ordinate:\n• Prima: un solo comportamento iniziale e voci Samsung superflue.\n• Ora: riprendi l'ultima scheda o apri sempre la pagina iniziale pulita; solo «Pagina iniziale SBrowserX» e «Pagina personalizzata».",
                "Modalità scura, AMOLED e correzioni",
                "Cambio manuale tema siti dal menu a comparsa\nRiparato il selettore manuale Chiaro / Scuro:\n• Prima: non rispondeva o andava in conflitto con il tema del browser.\n• Ora: cambia i siti all'istante sia in tema chiaro che scuro.\n\nModalità AMOLED (Sperimentale)\nStato chiaro per una funzione ancora in rifinitura:\n• Prima: appariva definitiva nonostante piccole imperfezioni su alcuni dispositivi.\n• Ora: contrassegnata «Sperimentale» e riportata al tema scuro standard all'aggiornamento. Richiede ancora rifiniture e debug, ma è riattivabile manualmente.\n\nTastiera su dispositivi non Samsung\nMigliore compatibilità su OnePlus, Pixel e altri:\n• Prima: la tastiera poteva restare aperta dopo Invio.\n• Ora: si chiude subito dopo Invio.",
                "",
                "",
                "Grazie, ho capito",
                "↓ Scorri fino in fondo",
            };
            case "pl": return new String[] {
                "Co nowego w SBrowserX",
                "★ Tryb kompaktowy bez białych pasków",
                "Długo wyczekiwany przełom po wielu iteracjach:\n• Wcześniej: w trybie kompaktowym u góry i u dołu strony startowej zostawały białe paski, a w pasku pojawiał się adres techniczny.\n• Teraz: całkowicie usunięte. Tapeta rozciąga się płynnie od paska stanu po pasek nawigacji, a pasek adresu jest czysty.",
                "Nowa natywna strona startowa i personalizacja",
                "Gruntowna przebudowa architektury pod maską\nCała logika i struktura strony startowej zbudowana od podstaw:\n• Wcześniej: oddzielna strona lokalna z migotaniem, błędem «null» i zbędnymi wpisami w historii.\n• Teraz: pełna integracja z natywną warstwą przeglądarki. Natychmiastowy start, zero błędów «null», czysta historia i poprawny przycisk Wstecz.\n\nWidżet pogody (3 style + odświeżanie stuknięciem)\nElastyczny wygląd i szybka aktualizacja:\n• Wcześniej: jeden stały styl bez ręcznego odświeżania.\n• Teraz: 3 style do wyboru: Standardowy, Kompaktowy (jedna linia) i Duży (Hero) z opisem pogody. Stuknięcie od razu odświeża prognozę.\n\nPełna kontrola siatki skrótów\nDokładne dopasowanie do ekranu:\n• Wcześniej: stała kolejność, obowiązkowe podpisy i sztywne wymiary.\n• Teraz: zmiana kolejności (← / → po przytrzymaniu), ukrywanie podpisów oraz suwaki rozmiaru i górnego odstępu na żywo.\n\nPrzezroczystość szkła i przyciski + / ⚙\nCzystsza tapeta i wygodne rozmieszczenie przycisków:\n• Wcześniej: stała przezroczystość i nieruchome przyciski + / ⚙.\n• Teraz: suwak przezroczystości na żywo; przenieś + i ⚙ do dowolnego z 4 rogów lub całkowicie ukryj.\n\nWybór ekranu startowego i czysta Strona główna\nPrzewidywalne uruchamianie i porządek w ustawieniach:\n• Wcześniej: jeden tryb startu i zbędne pozycje Samsunga.\n• Teraz: wznów ostatnią kartę lub otwieraj czystą stronę startową; tylko «Strona startowa SBrowserX» i «Strona niestandardowa».",
                "Tryb ciemny, AMOLED i poprawki",
                "Ręczne przełączanie motywu stron w menu podręcznym\nNaprawiono ręczny przełącznik Jasny / Ciemny:\n• Wcześniej: nie reagował lub kolidował z motywem przeglądarki.\n• Teraz: działa natychmiast i stabilnie w jasnym oraz ciemnym motywie.\n\nTryb AMOLED (Eksperymentalne)\nUczciwy status funkcji wymagającej dopracowania:\n• Wcześniej: wyglądał na gotowy mimo drobnych błędów na części urządzeń.\n• Teraz: oznaczony jako «Eksperymentalne» i przełączony na standardowy tryb ciemny przy aktualizacji. Wymaga jeszcze szlifu, ale można go włączyć ręcznie.\n\nKlawiatura na urządzeniach innych niż Samsung\nLepsza zgodność z OnePlus, Pixel i innymi:\n• Wcześniej: klawiatura mogła zostać otwarta po Enter.\n• Teraz: chowa się od razu po naciśnięciu Enter.",
                "",
                "",
                "Dzięki, rozumiem",
                "↓ Przewiń listę do końca",
            };
            case "tr": return new String[] {
                "SBrowserX Yenilikleri",
                "★ Beyaz şeritsiz Kompakt mod",
                "Birçok denemeden sonra beklenen çözüm:\n• Öncesi: Kompakt modda başlangıç sayfasının üstünde ve altında beyaz şeritler kalıyor, çubukta dahili adres görünüyordu.\n• Sonrası: Beyaz şeritler tamamen kaldırıldı. Duvar kağıdı durum çubuğundan gezinme çubuğuna kesintisiz uzanır ve adres çubuğu temiz kalır.",
                "Yeni yerel başlangıç sayfası ve özelleştirme",
                "Altyapının sıfırdan yeniden inşası\nBaşlangıç sayfasının tüm mantığı ve yapısı yeniden kuruldu:\n• Öncesi: ayrı yerel sayfa olarak çalışıyor; titreme, «null» hatası ve fazladan geçmiş kaydı oluşabiliyordu.\n• Sonrası: tarayıcının yerel katmanına doğrudan entegre edildi. Anında açılış, sıfır «null» hatası, temiz geçmiş ve düzgün Geri tuşu.\n\nHava durumu widget'ı (3 stil + dokunarak yenileme)\nEsnek görünüm ve anında güncelleme:\n• Öncesi: tek sabit stil ve dokunarak yenileme yoktu.\n• Sonrası: 3 stil: Standart, Kompakt (tek satır) ve Büyük (Hero) hava açıklamasıyla. Yenilemek için dokunmanız yeterli.\n\nKısayol ızgarasında tam kontrol\nHer ekrana uygun ince ayar:\n• Öncesi: sabit sıralama, zorunlu etiketler ve sabit boyutlar.\n• Sonrası: uzun basarak sıralama (← / →), etiketleri gizleme ve canlı boyut ile üst boşluk kaydırıcıları.\n\nCam opaklığı ve + / ⚙ düğmeleri\nDaha temiz duvar kağıdı ve esnek kontrol:\n• Öncesi: sabit opaklık ve tek konuma sabitlenmiş + / ⚙.\n• Sonrası: canlı cam opaklığı kaydırıcısı; + ve ⚙ düğmelerini 4 köşeden birine taşıyın veya gizleyin.\n\nAçılış ekranı seçimi ve sade «Ana sayfa»\nÖngörülebilir açılış ve düzenli ayarlar:\n• Öncesi: tek açılış davranışı ve gereksiz Samsung seçenekleri.\n• Sonrası: son sekmeyle veya temiz başlangıç sayfasıyla açın; yalnızca «SBrowserX Başlangıç Sayfası» ve «Özel sayfa».",
                "Karanlık mod, AMOLED ve düzeltmeler",
                "Açılır menüden manuel site teması geçişi\nAçık / Koyu anahtarı düzeltildi:\n• Öncesi: yanıt vermiyor veya tarayıcı temasıyla çakışıyordu.\n• Sonrası: hem açık hem koyu tarayıcı temasında anında ve kararlı çalışır.\n\nAMOLED modu (Deneysel)\nGeliştirilmeye devam eden özellik için şeffaf durum:\n• Öncesi: bazı cihazlarda pürüzler varken tamamlanmış gibi görünüyordu.\n• Sonrası: «Deneysel» olarak işaretlendi ve güncellemede standart karanlık moda alındı. Hala ince ayar ve cilalama gerektiriyor, ancak elle açılabilir.\n\nSamsung dışı cihazlarda klavye\nOnePlus, Pixel ve diğer cihazlarda daha iyi uyum:\n• Öncesi: Enter sonrası klavye açık kalabiliyordu.\n• Sonrası: Enter tuşuna basınca hemen kapanır.",
                "",
                "",
                "Teşekkürler, anladım",
                "↓ Sona kadar kaydırın",
            };
            case "ar": return new String[] {
                "الجديد في SBrowserX",
                "★ الوضع المضغوط بلا أشرطة بيضاء",
                "إنجاز طال انتظاره بعد محاولات عديدة:\n• قبل: كانت تبقى أشرطة بيضاء أعلى وأسفل صفحة البداية في الوضع المضغوط مع ظهور عنوان داخلي.\n• بعد: اختفت الأشرطة البيضاء تماماً. تمتد الخلفية بسلاسة من شريط الحالة إلى شريط التنقل مع شريط عنوان نظيف.",
                "صفحة بداية أصلية جديدة وتخصيص شامل",
                "إعادة بناء عميقة للبنية الداخلية\nتمت إعادة بناء منطق وبنية صفحة البداية بالكامل من الصفر:\n• قبل: كانت تعمل كصفحة محلية منفصلة مع وميض أحياناً وخطأ «null» وسجلات زائدة.\n• بعد: مدمجة مباشرة في الطبقة الأصلية للمتصفح. فتح فوري بلا وميض، صفر أخطاء «null»، وسجل نظيف.\n\nأداة الطقس (3 أنماط + تحديث باللمس)\nمظهر مرن وتحديث فوري:\n• قبل: نمط واحد ثابت دون تحديث يدوي باللمس.\n• بعد: 3 أنماط: قياسي، مضغوط (سطر واحد)، وكبير (Hero) مع وصف الطقس. المس الأداة للتحديث فوراً.\n\nتحكم كامل بشبكة الاختصارات\nضبط دقيق يناسب أي شاشة:\n• قبل: ترتيب ثابت وتسميات إلزامية ومقاسات ثابتة.\n• بعد: إعادة الترتيب بالضغط المطول (← / →)، إخفاء التسميات، وشرائط تمرير فورية للحجم والهامش العلوي.\n\nشفافية الزجاج وأزرار + / ⚙\nخلفية أنظف وأزرار في المكان المناسب:\n• قبل: شفافية ثابتة وموضع واحد لأزرار + / ⚙.\n• بعد: شريط تمرير فوري لشفافية الزجاج؛ انقل + و ⚙ لأي من الزوايا الأربع أو أخفهما.\n\nاختيار شاشة البدء وصفحة رئيسية أنظف\nبدء متوقع وإعدادات مرتبة:\n• قبل: سلوك بدء واحد وخيارات سامسونج إضافية.\n• بعد: استئناف آخر تبويب أو فتح صفحة بداية نظيفة دائماً، مع «صفحة بداية SBrowserX» و«صفحة مخصصة» فقط.",
                "الوضع الداكن و AMOLED والإصلاحات",
                "التبديل اليدوي لمظهر المواقع من القائمة المنبثقة\nتم إصلاح مفتاح الفاتح / الداكن اليدوي:\n• قبل: كان يتوقف عن الاستجابة أو يتعارض مع مظهر المتصفح.\n• بعد: يعمل فوراً وبثبات في المظهرين الفاتح والداكن.\n\nوضع AMOLED (تجريبي)\nحالة واضحة لميزة لا تزال قيد الصقل:\n• قبل: كان يبدو مكتملًا رغم بعض الملاحظات على أجهزة معينة.\n• بعد: تم تمييزه بعلامة «تجريبي» وإعادته للوضع الداكن القياسي عند التحديث. لا يزال بحاجة لضبط وصقل، ويمكن تفعيله يدوياً.\n\nلوحة المفاتيح على الأجهزة غير سامسونج\nتوافق أفضل على OnePlus و Pixel وغيرها:\n• قبل: قد تبقى لوحة المفاتيح مفتوحة بعد Enter.\n• بعد: تختفي فوراً بعد الضغط على Enter.",
                "",
                "",
                "شكراً، فهمت",
                "↓ مرّر إلى الأسفل",
            };
            case "fa": return new String[] {
                "تازه‌های SBrowserX",
                "★ حالت فشرده بدون نوارهای سفید",
                "موفقیتی مورد انتظار پس از تلاش‌های فراوان:\n• قبل: در حالت فشرده نوارهای سفید در بالا و پایین صفحه شروع باقی می‌ماند و آدرس داخلی نمایش داده می‌شد.\n• بعد: نوارهای سفید کاملاً حذف شدند. تصویر زمینه یکپارچه از نوار وضعیت تا نوار ناوبری امتداد می‌یابد و نوار آدرس تمیز است.",
                "صفحه شروع بومی جدید و شخصی‌سازی عمیق",
                "بازطراحی اساسی معماری داخلی\nکل منطق و ساختار صفحه شروع از پایه بازسازی شد:\n• قبل: به‌عنوان صفحه محلی جداگانه با چشمک‌زدن، خطای «null» و تاریخچه شلوغ کار می‌کرد.\n• بعد: ادغام مستقیم در لایه بومی مرورگر. اجرای فوری بدون چشمک، صفر خطای «null» و تاریخچه تمیز.\n\nویجت آب‌وهوا (3 سبک + تازه‌سازی با لمس)\nظاهر انعطاف‌پذیر و به‌روزرسانی سریع:\n• قبل: فقط یک سبک ثابت بدون تازه‌سازی دستی.\n• بعد: 3 سبک استاندارد، فشرده (تک‌خطی) و بزرگ (Hero) با شرح وضعیت هوا. با لمس فوراً به‌روز می‌شود.\n\nکنترل کامل شبکه میانبرها\nتنظیم دقیق برای هر نمایشگر:\n• قبل: ترتیب ثابت، برچسب‌های اجباری و اندازه ثابت.\n• بعد: جابه‌جایی با لمس طولانی (← / →)، پنهان‌کردن برچسب‌ها و اسلایدر زنده اندازه و فاصله بالایی.\n\nشفافیت شیشه و دکمه‌های + / ⚙\nنمای تمیزتر تصویر زمینه:\n• قبل: شفافیت ثابت و جایگاه ثابت برای + / ⚙.\n• بعد: اسلایدر زنده شفافیت شیشه؛ انتقال + و ⚙ به هر 4 گوشه یا پنهان‌کردن کامل.\n\nانتخاب صفحه شروع و «صفحه اصلی» تمیز\nشروع قابل پیش‌بینی و تنظیمات مرتب:\n• قبل: یک حالت ثابت شروع و گزینه‌های اضافه سامسونگ.\n• بعد: ادامه آخرین تب یا بازکردن صفحه شروع تمیز؛ فقط «صفحه شروع SBrowserX» و «صفحه سفارشی».",
                "حالت تاریک، AMOLED و رفع اشکالات",
                "تغییر دستی تم سایت‌ها از منوی بازشو\nکلید دستی روشن / تاریک اصلاح شد:\n• قبل: پاسخ نمی‌داد یا با تم مرورگر تداخل داشت.\n• بعد: در هر دو تم روشن و تاریک فوری و پایدار عمل می‌کند.\n\nحالت AMOLED (آزمایشی)\nوضعیت شفاف برای قابلیتی که هنوز در حال صیقل است:\n• قبل: با وجود برخی ایرادها کامل به نظر می‌رسید.\n• بعد: با برچسب «آزمایشی» مشخص شد و هنگام آپدیت به حالت تاریک استاندارد برگشت. هنوز نیاز به بهینه‌سازی و صیقل دارد، اما دستی فعال می‌شود.\n\nصفحه‌کلید در گوشی‌های غیرسامسونگ\nسازگاری بهتر با OnePlus، Pixel و سایر دستگاه‌ها:\n• قبل: ممکن بود پس از Enter باز بماند.\n• بعد: بلافاصله پس از Enter بسته می‌شود.",
                "",
                "",
                "ممنون، متوجه شدم",
                "↓ تا انتها اسکرول کنید",
            };
            case "hi": return new String[] {
                "SBrowserX में नया क्या है",
                "★ बिना सफ़ेद पट्टियों वाला कॉम्पैक्ट मोड",
                "कई प्रयासों के बाद बड़ा सुधार:\n• पहले: कॉम्पैक्ट मोड में स्टार्ट पेज के ऊपर और नीचे सफ़ेद पट्टियां रह जाती थीं और बार में आंतरिक पता दिखता था।\n• अब: सफ़ेद पट्टियां पूरी तरह हट गई हैं। वॉलपेपर स्टेटस बार से नेविगेशन बार तक बिना रुकावट फैलता है और एड्रेस बार साफ़ रहता है।",
                "नया नेटिव स्टार्ट पेज और गहन कस्टमाइज़ेशन",
                "अंदरूनी आर्किटेक्चर का पूरा पुनर्निर्माण\nस्टार्ट पेज का पूरा लॉजिक और ढांचा नए सिरे से बनाया गया:\n• पहले: अलग लोकल पेज की तरह चलता था, जिससे झिलमिलाहट, «null» त्रुटि और अतिरिक्त हिस्ट्री बनती थी।\n• अब: सीधे ब्राउज़र की नेटिव लेयर में एकीकृत। तुरंत खुलना, शून्य «null» त्रुटियां और साफ़ हिस्ट्री।\n\nमौसम विजेट (3 स्टाइल + टैप से रिफ्रेश)\nलचीला डिज़ाइन और तुरंत अपडेट:\n• पहले: केवल एक तय स्टाइल और टैप रिफ्रेश नहीं था।\n• अब: 3 स्टाइल: मानक, कॉम्पैक्ट (एक पंक्ति) और बड़ा (Hero) मौसम विवरण के साथ। किसी भी स्टाइल में टैप करके रिफ्रेश करें।\n\nशॉर्टकट ग्रिड पर पूरा नियंत्रण\nहर स्क्रीन के लिए सटीक सेटिंग:\n• पहले: तय क्रम, अनिवार्य नाम और स्थिर आकार।\n• अब: लंबे प्रेस से क्रम बदलें (← / →), नाम छिपाएं, और टाइल आकार व ऊपरी दूरी के लाइव स्लाइडर उपयोग करें।\n\nग्लास पारदर्शिता और + / ⚙ बटन\nसाफ़ वॉलपेपर और सुविधाजनक नियंत्रण:\n• पहले: तय पारदर्शिता और एक ही जगह तय + / ⚙ बटन।\n• अब: लाइव ग्लास पारदर्शिता स्लाइडर; + और ⚙ को चारों कोनों में रखें या पूरी तरह छिपाएं।\n\nस्टार्टअप विकल्प और साफ़ होमपेज सेटिंग्स\nस्पष्ट स्टार्टअप और व्यवस्थित सेटिंग्स:\n• पहले: एक ही स्टार्ट तरीका और अतिरिक्त सैमसंग विकल्प।\n• अब: पिछला टैब जारी रखें या हमेशा साफ़ स्टार्ट पेज खोलें; केवल «SBrowserX स्टार्ट पेज» और «कस्टम पेज»।",
                "डार्क मोड, AMOLED और सुधार",
                "पॉपअप मेनू से मैन्युअल वेबसाइट थीम स्विच\nलाइट / डार्क स्विच को ठीक किया गया:\n• पहले: अक्सर काम नहीं करता था या ब्राउज़र थीम से टकराता था।\n• अब: लाइट और डार्क दोनों ब्राउज़र थीम में तुरंत और स्थिर काम करता है।\n\nAMOLED मोड (प्रयोगात्मक)\nअभी विकसित हो रही सुविधा की स्पष्ट स्थिति:\n• पहले: कुछ डिवाइस पर कमियों के बावजूद पूरा तैयार दिखता था।\n• अब: «प्रयोगात्मक» चिह्नित किया गया और अपडेट पर मानक डार्क मोड पर रीसेट किया गया। इसमें अभी और सुधार व पॉलिश बाकी है, पर इसे मैन्युअल रूप से चालू किया जा सकता है।\n\nगैर-सैमसंग डिवाइस पर कीबोर्ड\nOnePlus, Pixel आदि के साथ बेहतर संगतता:\n• पहले: Enter के बाद कीबोर्ड खुला रह सकता था।\n• अब: Enter दबाते ही तुरंत बंद हो जाता है।",
                "",
                "",
                "धन्यवाद, समझ गया",
                "↓ अंत तक स्क्रॉल करें",
            };
            case "zh": return new String[] {
                "SBrowserX 更新内容",
                "★ 告别白边的紧凑模式",
                "历经多次迭代后的重要突破：\n• 之前：在紧凑布局下，起始页顶部和底部会残留明显白边，地址栏偶尔显示内部地址。\n• 现在：白边彻底消除。壁纸从状态栏无缝延伸至导航栏，地址栏保持干净整洁。",
                "全新原生起始页与深度自定义",
                "底层架构深度重构\n起始页的全部逻辑与结构从零重建：\n• 之前：作为独立本地页面运行，偶尔闪烁、出现「null」错误并产生多余历史记录。\n• 现在：直接融入浏览器原生层。瞬间打开无闪烁，零「null」错误，历史记录干净，返回键响应准确。\n\n天气小组件（3 种样式 + 点击刷新）\n样式灵活，随时更新：\n• 之前：仅有一种固定样式，无法点击手动刷新。\n• 现在：支持标准、紧凑（单行）和大号（Hero，带天气描述）3 种样式，点击即可刷新。\n\n快捷方式网格完全掌控\n精细适配任意屏幕与壁纸：\n• 之前：顺序固定、必须显示名称，尺寸和间距无法调整。\n• 现在：长按可调整顺序（← / →）、支持隐藏名称，并提供磁贴大小与顶部间距实时滑块。\n\n玻璃透明度与 + / ⚙ 按钮\n壁纸更纯粹，按钮更顺手：\n• 之前：透明度固定，+ 和 ⚙ 按钮位置固定。\n• 现在：实时调节玻璃透明度；+ 和 ⚙ 可移至屏幕任意四角或完全隐藏。\n\n启动画面选择与精简「主页」设置\n启动更可控，设置更清爽：\n• 之前：启动方式单一，主页设置包含多余三星选项。\n• 现在：可选择恢复上次标签页或始终打开空白起始页；主页仅保留「SBrowserX 起始页」和「自定义页面」。",
                "深色模式、AMOLED 与修复",
                "弹出菜单手动切换网页主题\n修复了浅色 / 深色手动开关：\n• 之前：弹出菜单中的开关常无响应或与浏览器主题冲突。\n• 现在：在浅色和深色浏览器主题下均可即时稳定切换。\n\nAMOLED 模式（实验性）\n明确标注仍在打磨的功能状态：\n• 之前：在部分设备上仍有细节问题，却看似正式功能。\n• 现在：所有设置处标注「实验性」，更新时自动安全切回标准深色模式。该模式仍需进一步调试与打磨，但可随时手动重新开启。\n\n非三星设备键盘适配\n改善 OnePlus、Pixel 等机型体验：\n• 之前：按回车后输入法可能仍停留在页面上。\n• 现在：按下回车后立即正常收起。",
                "",
                "",
                "好的，明白了",
                "↓ 请滚动到底部",
            };
            case "ja": return new String[] {
                "SBrowserX の新機能",
                "★ 白帯なしのコンパクトモード",
                "何度も検証を重ねて実現した大きな改善:\n• 以前: コンパクトレイアウトではスタートページの上下に白い帯が残り、バーに内部アドレスが表示されることがありました。\n• 今回: 白い帯を完全に解消しました。壁紙がステータスバーからナビゲーションバーまで途切れなく広がり、アドレスバーもすっきり表示されます。",
                "新しいネイティブスタートページと詳細カスタマイズ",
                "内部アーキテクチャの全面刷新\nスタートページの構造とロジックをゼロから再構築:\n• 以前: 別個のローカルページとして動作し、ちらつきや「null」エラー、不要な履歴が発生することがありました。\n• 今回: ブラウザのネイティブ層に直接統合。ちらつきなしで即座に表示され、「null」エラーゼロ、履歴もクリーンに保たれます。\n\n天気ウィジェット（3スタイル + タップ更新）\n好みの表示と素早い更新:\n• 以前: 固定スタイルのみで手動更新ができませんでした。\n• 今回: 標準・コンパクト（1行）・大（Hero、天気説明付き）の3スタイルから選択可能。タップですぐ更新されます。\n\nショートカットグリッドの完全制御\n画面や壁紙に合わせた細かな調整:\n• 以前: 並び順・ラベル表示・サイズや余白が固定でした。\n• 今回: 長押しで並び替え（← / →）、ラベル非表示、タイルサイズと上部余白のライブスライダーを追加。\n\nガラス透過度と + / ⚙ ボタン\n壁紙を引き立てるレイアウト:\n• 以前: 透過度も + / ⚙ ボタンの位置も固定でした。\n• 今回: ガラス透過度をリアルタイム調整可能。+ と ⚙ は4隅のどこへでも配置でき、完全非表示にも対応。\n\n起動時の動作選択と整理された「ホームページ」\n迷わない起動とすっきりした設定:\n• 以前: 起動動作は固定で、不要なSamsung項目が残っていました。\n• 今回: 前回のタブを再開するか、常にクリーンなスタートページを開くか選択可能。「SBrowserX スタートページ」と「カスタムページ」のみに整理。",
                "ダークモード・AMOLED・修正",
                "ポップアップメニューからの手動サイトテーマ切替\nライト / ダークの手動切替を修正:\n• 以前: 反応しない、またはブラウザテーマと競合することがありました。\n• 今回: ライト・ダーク両方のブラウザテーマで即座に安定動作します。\n\nAMOLEDモード（試験運用）\n調整中であることを明確に表示:\n• 以前: 一部端末で粗が残るまま通常機能のように表示されていました。\n• 今回: 設定全体で「試験運用」と明記し、更新時に標準ダークモードへ安全に切り替えました。さらなる調整と磨き上げが必要ですが、手動で再有効化できます。\n\n非Samsung端末のキーボード動作\nOnePlus・Pixelなどでの互換性を改善:\n• 以前: Enter後もキーボードが開いたままになることがありました。\n• 今回: Enter直後に正しく閉じます。",
                "",
                "",
                "了解しました",
                "↓ 最後までスクロールしてください",
            };
            case "ko": return new String[] {
                "SBrowserX 새로운 기능",
                "★ 흰색 여백 없는 컴팩트 모드",
                "수차례의 시행착오 끝에 이뤄낸 개선:\n• 이전: 컴팩트 레이아웃에서 시작 페이지 상단과 하단에 흰색 띠가 남고 주소창에 내부 주소가 보였습니다.\n• 이후: 흰색 띠를 완전히 제거했습니다. 배경화면이 상태 표시줄부터 내비게이션 바까지 끊김 없이 이어지며 주소창도 깔끔해졌습니다.",
                "새 네이티브 시작 페이지 및 심층 사용자 지정",
                "내부 아키텍처 전면 재설계\n시작 페이지의 모든 로직과 구조를 처음부터 다시 구축:\n• 이전: 별도 로컬 페이지로 동작해 깜빡임, «null» 오류, 불필요한 방문 기록이 생겼습니다.\n• 이후: 브라우저 네이티브 레이어에 직접 통합. 깜빡임 없는 즉시 실행, «null» 오류 제로, 깔끔한 방문 기록과 정확한 뒤로 가기.\n\n날씨 위젯 (3가지 스타일 + 탭하여 새로고침)\n유연한 디자인과 빠른 업데이트:\n• 이전: 단일 고정 스타일만 제공되고 탭 새로고침이 없었습니다.\n• 이후: 기본, 컴팩트(한 줄), 대형(Hero, 날씨 설명 포함) 3가지 스타일 지원. 탭하면 즉시 새로고침됩니다.\n\n바로가기 그리드 완전 제어\n화면과 배경에 맞춘 세밀한 조정:\n• 이전: 순서 고정, 이름 필수 표시, 크기와 여백 고정.\n• 이후: 길게 눌러 순서 변경(← / →), 이름 숨기기, 타일 크기 및 상단 여백 실시간 슬라이더 제공.\n\n유리 투명도 및 + / ⚙ 버튼\n더 깔끔한 배경과 자유로운 배치:\n• 이전: 투명도와 + / ⚙ 위치가 고정되어 있었습니다.\n• 이후: 실시간 유리 투명도 슬라이더 지원. + 와 ⚙ 버튼을 네 모서리 중 원하는 곳으로 옮기거나 완전히 숨길 수 있습니다.\n\n시작 화면 선택 및 깔끔한 «홈페이지» 설정\n예측 가능한 시작과 정돈된 설정:\n• 이전: 시작 방식이 고정되어 있고 불필요한 삼성 항목이 남아 있었습니다.\n• 이후: 마지막 탭 이어서 열기 또는 항상 새 시작 페이지 열기 선택 가능. «SBrowserX 시작 페이지»와 «사용자 지정 페이지»만 남겼습니다.",
                "다크 모드, AMOLED 및 수정 사항",
                "팝업 메뉴의 수동 사이트 테마 전환\n라이트 / 다크 수동 전환 수정:\n• 이전: 반응하지 않거나 브라우저 테마와 충돌하는 경우가 많았습니다.\n• 이후: 라이트와 다크 브라우저 테마 모두에서 즉시 안정적으로 전환됩니다.\n\nAMOLED 모드 (실험적)\n다듬는 중인 기능에 대한 명확한 안내:\n• 이전: 일부 기기에서 미흡한 부분이 있는데도 완성된 기능처럼 보였습니다.\n• 이후: 모든 설정에 «실험적» 표시를 추가하고 업데이트 시 기본 다크 모드로 안전하게 전환했습니다. 추가 디버깅과 다듬기가 필요하지만 수동으로 다시 켤 수 있습니다.\n\n비삼성 기기 키보드 호환성\nOnePlus, Pixel 등에서의 사용성 개선:\n• 이전: Enter 입력 후 키보드가 남아 있는 경우가 있었습니다.\n• 이후: Enter를 누르면 즉시 정상적으로 닫힙니다.",
                "",
                "",
                "감사합니다, 확인했어요",
                "↓ 끝까지 스크롤해 주세요",
            };
            case "id": return new String[] {
                "Yang Baru di SBrowserX",
                "★ Mode Ringkas tanpa garis putih",
                "Pencapaian yang lama dinanti setelah banyak iterasi:\n• Sebelum: pada tata letak Ringkas masih tersisa garis putih di atas dan bawah halaman awal serta muncul alamat internal.\n• Sekarang: garis putih hilang sepenuhnya. Wallpaper mengalir mulus dari bilah status hingga bilah navigasi dan bilah alamat tetap bersih.",
                "Halaman awal native baru & kustomisasi mendalam",
                "Perombakan arsitektur inti dari nol\nSeluruh logika dan struktur halaman awal dibangun ulang:\n• Sebelum: berjalan sebagai halaman lokal terpisah dengan kedipan, error «null», dan riwayat berlebih.\n• Sekarang: menyatu langsung di lapisan native browser. Buka instan tanpa kedip, nol error «null», riwayat bersih, dan tombol Kembali akurat.\n\nWidget cuaca (3 gaya + ketuk untuk segarkan)\nTampilan fleksibel dan pembaruan cepat:\n• Sebelum: hanya satu gaya tetap tanpa penyegaran ketuk.\n• Sekarang: 3 gaya pilihan: Standar, Ringkas (satu baris), dan Besar (Hero) dengan deskripsi cuaca. Ketuk untuk menyegarkan.\n\nKontrol penuh kisi pintasan\nPenyesuaian presisi untuk tiap layar:\n• Sebelum: urutan tetap, label wajib, dan ukuran kaku.\n• Sekarang: ubah urutan (← / → dengan tekan lama), sembunyikan label, serta penggeser langsung untuk ukuran ubin dan jarak atas.\n\nOpasitas kaca & tombol + / ⚙\nWallpaper lebih lega dan kontrol fleksibel:\n• Sebelum: opasitas tetap dan tombol + / ⚙ terkunci di satu tempat.\n• Sekarang: penggeser opasitas kaca langsung; pindahkan + dan ⚙ ke salah satu dari 4 sudut atau sembunyikan.\n\nPilihan layar awal & pengaturan Beranda bersih\nAwal yang teratur dan pengaturan ringkas:\n• Sebelum: satu perilaku awal dan opsi Samsung berlebih.\n• Sekarang: lanjutkan tab terakhir atau selalu buka halaman awal bersih; hanya «Halaman Awal SBrowserX» dan «Halaman kustom».",
                "Mode gelap, AMOLED & perbaikan",
                "Ganti tema situs manual dari menu pop-up\nSakelar Terang / Gelap manual diperbaiki:\n• Sebelum: sering tidak merespons atau bentrok dengan tema browser.\n• Sekarang: berfungsi instan dan stabil di tema terang maupun gelap.\n\nMode AMOLED (Eksperimental)\nStatus jujur untuk fitur yang masih disempurnakan:\n• Sebelum: tampak selesai meski masih ada kekurangan di sebagian perangkat.\n• Sekarang: ditandai «Eksperimental» dan dikembalikan ke mode gelap standar saat pembaruan. Masih butuh penyesuaian dan polesan, namun bisa diaktifkan manual.\n\nKeyboard di perangkat non-Samsung\nKompatibilitas lebih baik di OnePlus, Pixel, dll.:\n• Sebelum: keyboard kadang tetap terbuka setelah Enter.\n• Sekarang: langsung menutup dengan benar setelah Enter.",
                "",
                "",
                "Terima kasih, mengerti",
                "↓ Gulir sampai bawah",
            };
            case "vi": return new String[] {
                "Có gì mới trong SBrowserX",
                "★ Chế độ Gọn không còn dải trắng",
                "Bước tiến được mong chờ sau rất nhiều lần tinh chỉnh:\n• Trước đây: ở bố cục Gọn vẫn còn dải trắng phía trên và dưới trang bắt đầu, đồng thời hiện địa chỉ nội bộ.\n• Hiện tại: dải trắng biến mất hoàn toàn. Hình nền trải liền mạch từ thanh trạng thái tới thanh điều hướng và thanh địa chỉ gọn gàng.",
                "Trang bắt đầu gốc mới & tùy biến sâu",
                "Tái cấu trúc toàn bộ kiến trúc bên dưới\nToàn bộ logic và cấu trúc trang bắt đầu được viết lại từ đầu:\n• Trước đây: chạy như trang cục bộ tách rời, dễ nhấp nháy, lỗi «null» và thừa mục lịch sử.\n• Hiện tại: tích hợp trực tiếp vào lớp gốc của trình duyệt. Mở tức thì không nhấp nháy, không lỗi «null», lịch sử sạch và nút Quay lại chuẩn.\n\nTiện ích thời tiết (3 kiểu + chạm để làm mới)\nHiển thị linh hoạt, cập nhật tức thì:\n• Trước đây: chỉ có một kiểu cố định và không chạm làm mới được.\n• Hiện tại: 3 kiểu: Tiêu chuẩn, Gọn (1 dòng) và Lớn (Hero) kèm mô tả thời tiết. Chạm để làm mới ngay.\n\nKiểm soát toàn diện lưới lối tắt\nTinh chỉnh vừa khít mọi màn hình:\n• Trước đây: thứ tự cố định, bắt buộc hiện tên và kích thước cứng.\n• Hiện tại: sắp xếp lại (← / → khi nhấn giữ), ẩn nhãn, cùng thanh trượt trực tiếp cho kích thước ô và khoảng cách trên.\n\nĐộ mờ kính & nút + / ⚙\nHình nền thoáng hơn, nút bấm đúng chỗ:\n• Trước đây: độ mờ cố định và nút + / ⚙ khóa một chỗ.\n• Hiện tại: thanh trượt độ mờ kính trực tiếp; chuyển + và ⚙ tới bất kỳ góc nào trong 4 góc hoặc ẩn hẳn.\n\nChọn màn hình khởi động & Trang chủ gọn gàng\nKhởi động chủ động, cài đặt ngăn nắp:\n• Trước đây: một kiểu khởi động cố định và nhiều mục thừa từ Samsung.\n• Hiện tại: chọn tiếp tục tab cuối hoặc luôn mở trang bắt đầu sạch; chỉ giữ «Trang bắt đầu SBrowserX» và «Trang tùy chỉnh».",
                "Chế độ tối, AMOLED & sửa lỗi",
                "Chuyển giao diện trang web thủ công từ menu bật lên\nĐã sửa nút chuyển Sáng / Tối thủ công:\n• Trước đây: hay không phản hồi hoặc xung đột với giao diện trình duyệt.\n• Hiện tại: chuyển đổi ngay lập tức và ổn định ở cả giao diện sáng lẫn tối.\n\nChế độ AMOLED (Thử nghiệm)\nTrạng thái rõ ràng cho tính năng đang hoàn thiện:\n• Trước đây: trông như đã hoàn tất dù còn vài lỗi nhỏ trên một số máy.\n• Hiện tại: gắn nhãn «Thử nghiệm» và tự chuyển về chế độ tối tiêu chuẩn khi cập nhật. Tính năng vẫn cần tinh chỉnh và hoàn thiện thêm, nhưng vẫn bật thủ công được.\n\nBàn phím trên thiết bị ngoài Samsung\nTương thích tốt hơn với OnePlus, Pixel và máy khác:\n• Trước đây: bàn phím đôi khi không ẩn sau khi bấm Enter.\n• Hiện tại: ẩn ngay lập tức sau Enter.",
                "",
                "",
                "Cảm ơn, tôi đã hiểu",
                "↓ Cuộn xuống cuối danh sách",
            };
            case "nl": return new String[] {
                "Nieuw in SBrowserX",
                "★ Compacte modus zonder witte balken",
                "Een langverwachte doorbraak na vele iteraties:\n• Eerst: in de compacte weergave bleven boven en onder witte balken zichtbaar en verscheen er een intern adres.\n• Nu: witte balken zijn volledig weg. De achtergrond loopt naadloos van de statusbalk tot de navigatiebalk en de adresbalk blijft schoon.",
                "Nieuwe native startpagina & diepgaande aanpassing",
                "Grondige herbouw onder de motorkap\nDe volledige logica en structuur van de startpagina zijn opnieuw opgebouwd:\n• Eerst: draaide als losse lokale pagina met flikkeringen, «null»-fouten en extra geschiedenisitems.\n• Nu: direct ingebouwd in de native browserlaag. Directe start zonder flikkering, nul «null»-fouten en schone geschiedenis.\n\nWeerwidget (3 stijlen + tik om te vernieuwen)\nFlexibele stijl en snelle verversing:\n• Eerst: een vaste stijl zonder handmatig vernieuwen.\n• Nu: 3 stijlen: Standaard, Compact (een regel) en Groot (Hero) met weerbeschrijving. Tik om direct te vernieuwen.\n\nVolledige controle over snelkoppelingen\nNauwkeurig af te stemmen op elk scherm:\n• Eerst: vaste volgorde, verplichte labels en vaste maten.\n• Nu: herordenen via lang indrukken (← / →), labels verbergen en live schuifregelaars voor tegelgrootte en bovenmarge.\n\nGlasdekking & + / ⚙-knoppen\nRustiger beeld en knoppen waar jij wilt:\n• Eerst: vaste dekking en vaste positie voor + / ⚙.\n• Nu: live schuifregelaar voor glasdekking; verplaats + en ⚙ naar een van de 4 hoeken of verberg ze.\n\nOpstartkeuze & opgeruimde Startpagina-instellingen\nVoorspelbaar starten zonder overbodige opties:\n• Eerst: een vast startgedrag en extra Samsung-opties.\n• Nu: hervat het laatste tabblad of open altijd een schone startpagina; alleen «SBrowserX-startpagina» en «Aangepaste pagina».",
                "Donkere modus, AMOLED & oplossingen",
                "Handmatige website-themaschakelaar in het pop-upmenu\nDe schakelaar Licht / Donker is gerepareerd:\n• Eerst: reageerde vaak niet of botste met het browserthema.\n• Nu: werkt direct en stabiel in zowel licht als donker browserthema.\n\nAMOLED-modus (Experimenteel)\nEerlijke status voor een functie in ontwikkeling:\n• Eerst: leek volledig af ondanks ruwe randjes op sommige toestellen.\n• Nu: gemarkeerd als «Experimenteel» en bij de update veilig teruggezet naar standaard donkere modus. Heeft nog extra afwerking nodig, maar kan handmatig worden ingeschakeld.\n\nToetsenbord op niet-Samsung-toestellen\nBetere werking op OnePlus, Pixel en andere toestellen:\n• Eerst: bleef soms open na Enter.\n• Nu: sluit direct na Enter.",
                "",
                "",
                "Bedankt, begrepen",
                "↓ Scroll helemaal naar beneden",
            };
            case "sw": return new String[] {
                "Mambo Mapya katika SBrowserX",
                "★ Hali Fupi bila mistari meupe",
                "Mafanikio yaliyosubiriwa kwa muda mrefu:\n• Awali: katika Hali Fupi mistari meupe ilibaki juu na chini ya ukurasa wa mwanzo pamoja na anwani ya ndani.\n• Sasa: mistari meupe imeondolewa kabisa. Mandhari huenea bila kukatika kutoka upau wa hali hadi upau wa urambazaji.",
                "Ukurasa mpya asili wa mwanzo na ubinafsishaji",
                "Ujenzi upya wa kina wa muundo wa ndani\nMantiki na muundo wote wa ukurasa wa mwanzo umejengwa upya:\n• Awali: ulifanya kazi kama ukurasa wa ndani wenye kumetameta, hitilafu za «null» na historia isiyohitajika.\n• Sasa: umeunganishwa moja kwa moja kwenye safu asili ya kivinjari. Kufunguka papo hapo, hakuna «null» na historia safi.\n\nWijeti ya hali ya hewa (mitindo 3 + gusa kusasisha)\nMuonekano rahisi na sasisho la haraka:\n• Awali: mtindo mmoja tu usiosahihishwa kwa kugusa.\n• Sasa: mitindo 3: Kawaida, Fupi (mstari mmoja) na Kubwa (Hero) yenye maelezo ya hali ya hewa. Gusa kusasisha.\n\nUdhibiti kamili wa njia za mkato\nMpangilio sahihi kwa skrini yoyote:\n• Awali: mpangilio uliowekwa, majina ya lazima na ukubwa usiobadilika.\n• Sasa: panga upya (← / → kwa kubonyeza kwa muda mrefu), ficha majina, na rekebisha ukubwa na nafasi ya juu moja kwa moja.\n\nUwazi wa kioo na vitufe vya + / ⚙\nMandhari safi zaidi na udhibiti rahisi:\n• Awali: uwazi uliowekwa na nafasi moja ya + / ⚙.\n• Sasa: kitelezi cha uwazi wa kioo moja kwa moja; hamisha + na ⚙ kwenye kona yoyote kati ya 4 au vifishe.\n\nChaguo la kuanza na Ukurasa wa Nyumbani safi\nMwanzo unaotabirika na mipangilio nadhifu:\n• Awali: tabia moja ya kuanza na chaguo za ziada za Samsung.\n• Sasa: endelea na kichupo cha mwisho au fungua ukurasa safi wa mwanzo; «Ukurasa wa Mwanzo SBrowserX» na «Ukurasa maalum» pekee.",
                "Hali ya giza, AMOLED na marekebisho",
                "Kubadili mandhari ya tovuti kwa mkono kwenye menyu ibukizi\nKitufe cha Mwanga / Giza kimerekebishwa:\n• Awali: hakikujibu au kiligongana na mandhari ya kivinjari.\n• Sasa: hufanya kazi mara moja na kwa uthabiti katika mandhari zote mbili.\n\nHali ya AMOLED (Majaribio)\nHali ya wazi kwa kipengele kinachoendelea kuboreshwa:\n• Awali: ilionekana imekamilika licha ya kasoro ndogo kwenye baadhi ya simu.\n• Sasa: imewekewa alama «Majaribio» na kurejeshwa kwenye hali ya giza ya kawaida wakati wa sasisho. Bado inahitaji maboresho zaidi, lakini inaweza kuwashwa kwa mkono.\n\nKibodi kwenye simu zisizo za Samsung\nUlinganifu bora kwenye OnePlus, Pixel na nyingine:\n• Awali: kibodi iliweza kubaki wazi baada ya Enter.\n• Sasa: hufungwa mara moja baada ya Enter.",
                "",
                "",
                "Asante, nimeelewa",
                "↓ Sogeza hadi mwisho",
            };
            default: return new String[] {
                "What's New in SBrowserX",
                "★ Compact Mode Without White Bars",
                "A long-awaited breakthrough after many iterations:\n• Before: in Compact layout, noticeable white bars remained at the top and bottom of the Start Page, and an internal address leaked into the compact bar.\n• Now: white bars are completely gone. Your wallpaper flows seamlessly from the top of the status bar down to the navigation bar, and the address pill stays clean.",
                "New Native Start Page & Deep Customization",
                "Major Under-the-Hood Architecture Overhaul\nThe entire Start Page logic and structure were rebuilt from the ground up:\n• Before: ran as a separate local page, leading to startup flicker, rare 'null' address errors, and extra history entries.\n• Now: built directly into the browser's native layer. Instant zero-flicker launch, zero 'null' errors, clean history, and reliable Back navigation.\n\nWeather Widget (3 Styles + Tap to Refresh)\nFlexible look and instant forecast updates:\n• Before: a single fixed widget style with no tap-to-refresh.\n• Now: choose from 3 styles: Standard (default), Compact (single-line pill), and Large (Hero) with oversized temperature and weather description. Tap the widget in any style to refresh.\n\nFull Control Over the Shortcut Grid\nFine-tune the layout for any screen and wallpaper:\n• Before: fixed shortcut order, mandatory labels, and rigid sizing and spacing.\n• Now: reorder shortcuts (← / → on long press), hide shortcut labels, and adjust tile size and vertical top offset with live sliders.\n\nGlass Opacity & + / ⚙ Buttons\nCleaner wallpapers and controls where you want them:\n• Before: fixed backdrop opacity and + / ⚙ locked to one spot.\n• Now: live glass opacity slider for weather, tiles, and buttons. Move + and ⚙ to any of the 4 screen corners or hide them completely.\n\nStartup Screen Choice & Cleaner Homepage Settings\nPredictable startup and tidy settings:\n• Before: a single startup behavior and extra Samsung items in Homepage Settings.\n• Now: choose to resume your last open tab or always open a clean Start Page. Homepage Settings now show only 'SBrowserX Start Page' (with quick gear shortcut) and 'Custom page'.",
                "Dark Mode, AMOLED & Fixes",
                "Manual Website Theme Toggle in the Side Popup Menu\nFixed the manual Light / Dark switch:\n• Before: the toggle in the popup menu often failed to respond, reset itself, or conflicted with the browser theme.\n• Now: fixed and switches websites instantly and reliably in both Light and Dark browser themes.\n\nAMOLED Mode (Experimental)\nHonest status for a feature still being refined:\n• Before: appeared finished even though rough edges remained on some devices and pages.\n• Now: clearly labeled 'Experimental' across Settings and safely switched back to standard Dark Mode on update. It still needs further debugging and polish, and can still be enabled manually anytime.\n\nKeyboard on Non-Samsung Devices\nBetter compatibility on OnePlus, Pixel, and other phones:\n• Before: the soft keyboard (including Gboard) could stay open over the page after pressing Enter.\n• Now: hides cleanly right after pressing Enter.",
                "",
                "",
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
