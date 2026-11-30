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
                "★ Полная перестройка автопереводчика и Gemini AI",
                "Оптимальная модель Gemini 3.5 Flash-Lite (до 500 запросов в день)\n• Как было: автоперевод мог обращаться к старшим моделям Gemini с небольшим дневным лимитом, из-за чего у пользователей быстро заканчивалась квота, возникали ошибки или перевод начинал тормозить.\n• Как стало: после серии тестов логика полностью перестроена на быструю модель Gemini 3.5 Flash-Lite (до 500 бесплатных запросов в день). Она даёт лучший баланс скорости и качества: точно держит контекст, падежи, склонения, имена и технические термины.\n\nРанжирование движков и автоматический резерв на Bing\n• Как было: движки перевода шли в произвольном порядке, а при исчерпании бесплатного ключа Gemini переводчик тратил время на лишние попытки.\n• Как стало: все движки выстроены по реальному удобству и качеству (Gemini -> Bing -> Yandex -> Google -> DeepL). Если нет желания создавать бесплатный ключ Gemini, можно сразу выбрать Bing: из открытых переводчиков без ключа он самый удачный. А если у пользователя закончатся дневные лимиты всех бесплатных моделей Gemini, автопереводчик автоматически и без задержек переключится на Bing, чтобы перевод страниц не прерывался. Google, к сожалению, не открывает сторонним браузерам доступ к своему закрытому движку из штатного Chrome, а его открытый переводчик сейчас уступает по качеству и контексту, поэтому он идёт ниже Bing и Yandex. DeepL тоже даёт хороший перевод, но требует свой отдельный API-ключ и не поддерживает ИИ-сводки, поэтому вынесен в конец списка.\n\nМгновенный запуск, доперевод при прокрутке и возврат «Назад»\n• Как было: на тяжёлых новостных сайтах и лентах (Reddit, GSMArena, CNN, Google News) автоперевод мог ждать полной загрузки рекламы, пропускать посты ниже по ленте или переводить страницу заново при нажатии «Назад», а на сложных сайтах вроде 69shuba часть строк оставалась без перевода.\n• Как стало: перевод стартует сразу при появлении текста, автоматически допереводит новые посты при прокрутке, бережно сохраняет перевод при возврате «Назад» без мигания и корректно обрабатывает сложные страницы без пропусков.\nПримечание: на особенно тяжёлых динамичных сайтах с большим количеством скриптов (например, Reuters) автоперевод может срабатывать с небольшой задержкой или пропускать отдельные блоки. В таком случае достаточно обновить страницу или запустить перевод вручную.",
                "Сводка ИИ в один тап и в Telegram",
                "Кнопка ✦ на панели перевода и Сводка в Telegram (Custom Tabs)\n• Как было: запустить ИИ-сводку можно было только через основное меню браузера, а в ссылках, открытых из Telegram, сводка была недоступна.\n• Как стало: на всплывающую панель перевода добавлена аккуратная кнопка ✦ (показывается, когда задан ключ Gemini), а в меню ... вкладок из Telegram появился пункт «Сводка (Gemini AI)».\n\nТочное чтение статей, контраст и понятные уведомления\n• Как было: после переходов из Google News сводка могла читать не ту страницу, в светлой теме текст сводки выглядел слишком бледным, а при лимите API показывалась длинная техническая ошибка на английском.\n• Как стало: сводка всегда читает актуальную открытую статью, текст в светлой теме стал чётким и контрастным, а при исчерпании дневного лимита ключа выводится короткое понятное сообщение на языке браузера.",
                "Поисковые системы и полировка интерфейса",
                "Новые поисковики и добавление своего поиска (+ Добавить)\n• Как было: выбор поисковых систем ограничивался стандартным списком Samsung без возможности добавить свой поиск.\n• Как стало: добавлены Brave Search, Ecosia, Kagi, Perplexity, Mojeek, MetaGer и Wikipedia, а прямо в настройках «Поиск в адресной строке» появилась кнопка «+ Добавить» для любого своего поисковика (%s).\n\nСветлая тема в хабе SBrowserX и кнопка перезапуска\n• Как было: в светлой теме значки статус-бара в хабе SBrowserX сливались с фоном, в главных настройках дублировался заголовок «Настройки SBrowserX», а кнопка перезапуска иногда скрывалась.\n• Как стало: статус-бар в хабе чётко читается в обеих темах (без влияния на размытие браузера), заголовок в настройках исправлен, а кнопка перезапуска всегда видна и свободно перемещается по экрану.",
                "От автора проекта",
                "SBrowserX разрабатывается и поддерживается полностью бесплатно, своими силами и в свободное время. Буду очень благодарен за понимание и терпение, если на исправления или новые идеи уходит чуть больше времени.\n\nЕсли вы нашли ошибку или хотите предложить новую функцию, лучше всего писать в Issues на GitHub: в соцсетях и чатах приходит слишком много уведомлений, поэтому там легко что-то упустить. Спасибо, что пользуетесь SBrowserX и помогаете делать его лучше! 😊",
                "Спасибо, всё понятно",
                "↓ Пролистайте список до конца",
            };
            case "uk": return new String[] {
                "Що нового в SBrowserX",
                "★ Повна перебудова автоперекладача та Gemini AI",
                "Оптимальна модель Gemini 3.5 Flash-Lite (до 500 запитів на день)\n• Як було: автопереклад міг звертатися до старших моделей Gemini з малим денним лімітом, через що квота швидко закінчувалася або переклад гальмував.\n• Як стало: логіку повністю перебудовано на швидку модель Gemini 3.5 Flash-Lite (до 500 безкоштовних запитів на день). Вона дає найкращий баланс швидкості, контексту, відмінків і точності імен.\n\nРанжування рушіїв і автоматичний резерв на Bing\n• Як було: рушії йшли у довільному порядку, а при вичерпанні ключа Gemini перекладач витрачав час на зайві спроби.\n• Як стало: рушії вибудувані за якістю та зручністю (Gemini -> Bing -> Yandex -> Google -> DeepL). Без ключа Gemini найкращим відкритим варіантом є Bing, і саме на нього перекладач автоматично й без затримок перемикається, якщо денні ліміти безкоштовних моделей Gemini вичерпано. Google не відкриває стороннім браузерам свій закритий рушій із Chrome, а його відкритий переклад поступається Bing та Yandex. DeepL теж якісний, але потребує окремого API-ключа й не підтримує ШІ-зведення, тому він у кінці списку.\n\nМиттєвий старт, допереклад при прокрутці та повернення «Назад»\n• Як було: на важких сайтах і стрічках (Reddit, GSMArena, CNN, Google News) переклад чекав завантаження реклами, пропускав пости нижче або перекладав заново після «Назад», а на 69shuba частина рядків лишалася без перекладу.\n• Як стало: переклад стартує одразу при появі тексту, автоматично доперекладає нові пости під час прокрутки, зберігає переклад при поверненні «Назад» без мерехтіння та не пропускає блоки.\nПримітка: на дуже важких динамічних сайтах (наприклад, Reuters) переклад може спрацьовувати із затримкою; у такому разі достатньо оновити сторінку або запустити переклад вручну.",
                "ШІ-зведення в один тап і в Telegram",
                "Кнопка ✦ на панелі перекладу та зведення в Telegram (Custom Tabs)\n• Як було: ШІ-зведення запускалося лише через головне меню, а у вкладках із Telegram було недоступне.\n• Як стало: на спливаючу панель перекладу додано кнопку ✦ (коли заданий ключ Gemini), а в меню ... вкладок Telegram з'явився пункт «Сводка (Gemini AI)».\n\nТочне читання статей, контраст і зрозумілі повідомлення\n• Як було: після Google News зведення могло читати не ту сторінку, у світлій темі текст був блідим, а при ліміті API показувалася довга англійська помилка.\n• Як стало: зведення завжди читає актуальну статтю, текст у світлій темі чіткий і контрастний, а при вичерпанні ліміту ключа показується коротке повідомлення мовою браузера.",
                "Пошукові системи та полірування інтерфейсу",
                "Нові пошуковики та власний пошук (+ Додати)\n• Як було: вибір обмежувався стандартним списком Samsung.\n• Як стало: додано Brave Search, Ecosia, Kagi, Perplexity, Mojeek, MetaGer і Wikipedia, а в налаштуваннях пошуку з'явилася кнопка «+ Додати» для будь-якого свого пошуку (%s).\n\nСвітла тема в хабі SBrowserX і кнопка перезапуску\n• Як було: у світлій темі значки статус-бара в хабі зливалися з фоном, дублювався заголовок налаштувань, а кнопка перезапуску інколи ховалася.\n• Як стало: статус-бар у хабі чітко читається в обох темах, заголовок виправлено, а кнопка перезапуску завжди видима й вільно переміщується.",
                "Від автора проєкту",
                "SBrowserX розробляється і підтримується повністю безкоштовно, власними силами й у вільний час. Буду дуже вдячний за розуміння і терпіння, якщо на виправлення або нові ідеї потрібно трохи більше часу.\n\nЯкщо ви знайшли помилку або маєте пропозицію, найкраще писати в Issues на GitHub: у соцмережах і чатах занадто багато сповіщень, тож там легко щось пропустити. Дякую, що користуєтесь SBrowserX і допомагаєте робити його кращим! 😊",
                "Дякую, усе зрозуміло",
                "↓ Прогорніть список до кінця",
            };
            case "es": return new String[] {
                "Novedades en SBrowserX",
                "★ Traducción automática y Gemini AI renovados",
                "Modelo óptimo Gemini 3.5 Flash-Lite (hasta 500 solicitudes/día)\n• Antes: la traducción podía pasar a modelos Gemini con límites diarios muy bajos, causando errores o lentitud.\n• Ahora: toda la lógica usa el rápido Gemini 3.5 Flash-Lite (hasta 500 solicitudes gratis al día), con el mejor equilibrio entre velocidad, contexto y gramática.\n\nOrden de motores y respaldo automático con Bing\n• Antes: los motores iban sin orden de calidad y una cuota agotada de Gemini generaba esperas largas.\n• Ahora: los motores se ordenan por eficacia real (Gemini -> Bing -> Yandex -> Google -> DeepL). Sin clave Gemini, Bing es la mejor opción abierta; además, si se agotan las cuotas diarias de Gemini, la traducción cambia automáticamente a Bing sin demoras. Google no abre su motor privado de Chrome a terceros y su traductor abierto rinde peor que Bing y Yandex; DeepL traduce bien pero requiere clave propia y no ofrece resúmenes IA, por eso va al final.\n\nInicio rápido, traducción al desplazarse y botón Atrás\n• Antes: sitios pesados (Reddit, GSMArena, CNN, Google News) esperaban anuncios, omitían publicaciones al bajar o retraducían al volver atrás.\n• Ahora: traduce en cuanto aparece el texto, traduce nuevas publicaciones al desplazarte y conserva la traducción al volver atrás. Nota: en sitios muy dinámicos como Reuters puede haber una ligera demora; basta recargar o traducir manualmente.",
                "Resumen IA en un toque y en Telegram",
                "Botón ✦ en la barra de traducción y Resumen en Telegram\n• Antes: el Resumen IA solo estaba en el menú principal y no funcionaba en enlaces abiertos desde Telegram.\n• Ahora: se añadió un botón ✦ en la barra flotante de traducción (con clave Gemini) y la opción de Resumen IA en el menú ... de Telegram.\n\nLectura precisa, contraste y avisos claros\n• Antes: tras abrir artículos desde Google News podía leer otra página, el texto en modo claro se veía tenue y el límite API mostraba un error técnico largo.\n• Ahora: siempre lee el artículo activo, el contraste en modo claro es nítido y el aviso de cuota aparece claro en tu idioma.",
                "Buscadores y pulido visual",
                "Nuevos buscadores y búsqueda personalizada (+ Añadir)\n• Antes: solo aparecía la lista estándar de Samsung.\n• Ahora: se añadieron Brave Search, Ecosia, Kagi, Perplexity, Mojeek, MetaGer y Wikipedia, junto al botón + Añadir para cualquier buscador %s.\n\nBarra de estado en modo claro y botón de reinicio\n• Antes: los iconos de la barra de estado se perdían en el hub de SBrowserX en modo claro, se duplicaba el título y el botón de reinicio podía ocultarse.\n• Ahora: barra de estado clara en ambos temas, título corregido y botón de reinicio siempre visible.",
                "Del autor del proyecto",
                "SBrowserX se desarrolla y mantiene de forma totalmente gratuita, en solitario y en mi tiempo libre. Agradezco mucho tu paciencia y comprensión si las correcciones o nuevas ideas tardan un poco.\n\nSi encuentras un error o tienes una sugerencia, por favor escríbela en GitHub Issues: en redes sociales y chats llegan demasiadas notificaciones y es fácil pasar algo por alto. ¡Gracias por usar SBrowserX y ayudarlo a mejorar! 😊",
                "Gracias, entendido",
                "↓ Desplázate hasta el final",
            };
            case "pt": return new String[] {
                "Novidades no SBrowserX",
                "★ Tradução automática e Gemini AI reconstruídos",
                "Modelo ideal Gemini 3.5 Flash-Lite (até 500 pedidos/dia)\n• Antes: a tradução podia cair em modelos Gemini com limite diário baixo, gerando erros ou lentidão.\n• Agora: tudo usa o rápido Gemini 3.5 Flash-Lite (até 500 pedidos gratuitos por dia), com ótimo equilíbrio entre velocidade, contexto e gramática.\n\nRanking de motores e backup automático no Bing\n• Antes: os motores ficavam fora de ordem e uma cota esgotada do Gemini travava a tradução.\n• Agora: ordenados por eficiência real (Gemini -> Bing -> Yandex -> Google -> DeepL). Sem chave Gemini, o Bing é a melhor opção aberta, e quando a cota diária do Gemini acaba, a tradução muda automaticamente para o Bing sem atraso. O Google não libera o motor fechado do Chrome para terceiros e seu tradutor público é inferior ao Bing e Yandex; o DeepL traduz bem, mas exige chave própria e não faz resumos IA, ficando por último.\n\nInício rápido, tradução ao rolar e botão Voltar\n• Antes: sites pesados (Reddit, GSMArena, CNN, Google News) esperavam anúncios, pulavam posts ao rolar ou retraduziam ao voltar.\n• Agora: traduz assim que o texto aparece, traduz novos posts ao rolar e preserva a tradução ao voltar. Nota: em sites muito dinâmicos como Reuters pode haver leve atraso; basta recarregar ou traduzir manualmente.",
                "Resumo IA em um toque e no Telegram",
                "Botão ✦ na barra de tradução e Resumo no Telegram\n• Antes: o Resumo IA só abria pelo menu principal e não existia em links do Telegram.\n• Agora: botão ✦ discreto na barra flutuante de tradução (com chave Gemini) e opção de Resumo IA no menu ... do Telegram.\n\nLeitura exata, contraste e avisos claros\n• Antes: links do Google News podiam resumir a página errada, o texto claro ficava apagado e o limite API mostrava um erro técnico longo.\n• Agora: lê sempre o artigo aberto, contraste nítido no modo claro e aviso curto no idioma do navegador.",
                "Buscadores e polimento visual",
                "Novos buscadores e busca personalizada (+ Adicionar)\n• Antes: apenas a lista padrão da Samsung.\n• Agora: adicionados Brave Search, Ecosia, Kagi, Perplexity, Mojeek, MetaGer e Wikipedia, além do botão + Adicionar para qualquer busca %s.\n\nBarra de status no modo claro e botão de reiniciar\n• Antes: os ícones da barra de status sumiam no hub SBrowserX no modo claro, o título duplicava e o botão de reiniciar podia sumir.\n• Agora: barra de status legível nos dois temas, título corrigido e botão de reiniciar sempre visível.",
                "Do autor do projeto",
                "O SBrowserX é desenvolvido e mantido de forma totalmente gratuita, sozinho e no meu tempo livre. Agradeço muito pela paciência e compreensão se correções ou novidades levarem um pouco mais de tempo.\n\nSe encontrar um bug ou quiser sugerir algo, prefira abrir uma issue no GitHub: nas redes sociais e chats há notificações demais e é fácil perder mensagens. Obrigado por usar o SBrowserX e ajudar a melhorá-lo! 😊",
                "Obrigado, entendi",
                "↓ Role até o final",
            };
            case "de": return new String[] {
                "Neu in SBrowserX",
                "★ Auto-Übersetzer & Gemini AI neu aufgebaut",
                "Optimales Modell Gemini 3.5 Flash-Lite (bis zu 500 Anfragen/Tag)\n• Vorher: Der Übersetzer wechselte teils auf ältere/größere Gemini-Modelle mit kleinem Tageslimit, was Fehler und Verzögerungen auslöste.\n• Jetzt: Die gesamte Logik nutzt das schnelle Gemini 3.5 Flash-Lite (bis zu 500 kostenlose Anfragen/Tag) mit bester Balance aus Tempo, Kontext und Grammatik.\n\nEngine-Reihenfolge & automatischer Bing-Fallback\n• Vorher: Die Reihenfolge war beliebig und ein erschöpfter Gemini-Schlüssel führte zu langen Wartezeiten.\n• Jetzt: Sortiert nach Qualität (Gemini -> Bing -> Yandex -> Google -> DeepL). Ohne Gemini-Schlüssel ist Bing die beste offene Wahl; bei erschöpftem Gemini-Tageslimit wechselt der Übersetzer automatisch und verzögerungsfrei auf Bing. Google öffnet seine interne Chrome-Engine leider nicht für Drittbrowser und der offene Google-Übersetzer fällt hinter Bing und Yandex zurück. DeepL übersetzt gut, benötigt aber einen eigenen API-Schlüssel ohne KI-Zusammenfassung und steht daher am Ende.\n\nSofortstart, Scroll-Übersetzung & Zurück-Navigation\n• Vorher: Schwere Seiten (Reddit, GSMArena, CNN, Google News) warteten auf Werbung, übersprangen neue Beiträge beim Scrollen oder übersetzten beim Zurückgehen neu.\n• Jetzt: Startet sofort beim Textaufbau, übersetzt nachgeladene Beiträge beim Scrollen und behält Übersetzungen beim Zurückgehen bei. Hinweis: Auf sehr skriptlastigen Seiten wie Reuters kann es leicht verzögern; ein Neuladen oder manueller Start hilft sofort.",
                "KI-Zusammenfassung mit einem Tipp & in Telegram",
                "✦-Taste in der Übersetzungsleiste & Telegram Custom Tabs\n• Vorher: Nur über das Hauptmenü erreichbar und nicht in Telegram-Links verfügbar.\n• Jetzt: Kompakte ✦-Taste direkt auf der schwebenden Übersetzungsleiste (mit Gemini-Schlüssel) sowie KI-Zusammenfassung im ...-Menü von Telegram.\n\nPräzises Lesen, Kontrast & klare Hinweise\n• Vorher: Nach Google News konnte der falsche Tab gelesen werden, im hellen Modus war der Text zu blass und Limit-Fehler zeigten lange englische Meldungen.\n• Jetzt: Liest stets den aktuellen Artikel, klarer Kontrast im hellen Modus und kurzer Hinweis in deiner Browsersprache.",
                "Suchmaschinen & Feinschliff",
                "Neue Suchmaschinen & eigene Suche (+ Hinzufügen)\n• Vorher: Nur die Standardliste von Samsung.\n• Jetzt: Brave Search, Ecosia, Kagi, Perplexity, Mojeek, MetaGer und Wikipedia hinzugefügt plus + Hinzufügen für jede eigene %s-Suche.\n\nStatusleiste im hellen Modus & Neustart-Taste\n• Vorher: Statusleisten-Symbole verschmolzen im hellen SBrowserX-Hub mit dem Hintergrund, der Titel war doppelt und die Neustart-Taste konnte verschwinden.\n• Jetzt: Klare Statusleiste in beiden Themen, Titel korrigiert und Neustart-Taste immer sichtbar.",
                "Vom Entwickler",
                "SBrowserX wird komplett kostenlos, allein und in meiner Freizeit entwickelt und gepflegt. Vielen Dank für dein Verständnis und deine Geduld, wenn Korrekturen oder neue Ideen etwas Zeit brauchen.\n\nFehlerberichte und Wünsche bitte am besten über GitHub Issues melden: In sozialen Netzwerken und Chats gehen wichtige Nachrichten in den Benachrichtigungen leicht unter. Danke, dass du SBrowserX nutzt und besser machst! 😊",
                "Danke, verstanden",
                "↓ Bis ganz nach unten scrollen",
            };
            case "fr": return new String[] {
                "Nouveautés dans SBrowserX",
                "★ Traduction auto et Gemini AI repensés",
                "Modèle optimal Gemini 3.5 Flash-Lite (jusqu'à 500 requêtes/jour)\n• Avant: la traduction basculait parfois sur des modèles Gemini à faible quota quotidien, causant erreurs ou lenteurs.\n• Maintenant: la logique repose sur le rapide Gemini 3.5 Flash-Lite (jusqu'à 500 requêtes gratuites/jour) avec le meilleur équilibre vitesse, contexte et grammaire.\n\nClassement des moteurs et relais automatique Bing\n• Avant: les moteurs étaient dans un ordre quelconque et une clé Gemini épuisée ralentissait tout.\n• Maintenant: classés par efficacité réelle (Gemini -> Bing -> Yandex -> Google -> DeepL). Sans clé Gemini, Bing est le meilleur choix ouvert et prend automatiquement le relais sans délai si les quotas Gemini sont épuisés. Google n'ouvre pas le moteur privé de Chrome aux tiers et son traducteur public reste en dessous de Bing et Yandex; DeepL est bon mais exige une clé séparée sans résumé IA, d'où sa place en fin de liste.\n\nDémarrage rapide, défilement et retour arrière\n• Avant: les sites lourds (Reddit, GSMArena, CNN, Google News) attendaient les pubs, oubliaient les posts en bas ou retraduisaient au retour.\n• Maintenant: démarre dès l'affichage du texte, traduit au défilement et garde la traduction au retour. Remarque: sur des sites très dynamiques comme Reuters, un léger délai peut arriver; actualiser ou lancer manuellement suffit.",
                "Résumé IA en un geste et dans Telegram",
                "Bouton ✦ sur la barre de traduction et Résumé Telegram\n• Avant: accessible uniquement via le menu principal et absent des liens Telegram.\n• Maintenant: bouton ✦ discret sur la barre flottante de traduction (avec clé Gemini) et option Résumé IA dans le menu ... de Telegram.\n\nLecture fiable, contraste et avis clairs\n• Avant: après Google News le mauvais onglet pouvait être lu, le texte clair était pâle et les erreurs de quota s'affichaient en anglais technique.\n• Maintenant: lit toujours l'article actif, contraste net en mode clair et message court dans la langue du navigateur.",
                "Moteurs de recherche et finitions",
                "Nouveaux moteurs et recherche personnalisée (+ Ajouter)\n• Avant: limité à la liste standard de Samsung.\n• Maintenant: ajout de Brave Search, Ecosia, Kagi, Perplexity, Mojeek, MetaGer et Wikipedia, plus un bouton + Ajouter pour tout moteur %s.\n\nBarre d'état claire et bouton Redémarrer\n• Avant: les icônes de la barre d'état se fondaient dans le hub SBrowserX clair, le titre était en double et le bouton Redémarrer pouvait se cacher.\n• Maintenant: barre d'état lisible dans les deux thèmes, titre corrigé et bouton Redémarrer toujours visible.",
                "Un mot de l'auteur",
                "SBrowserX est développé et maintenu entièrement gratuitement, en solo et sur mon temps libre. Merci pour votre compréhension et votre patience si certaines corrections ou nouveautés prennent un peu de temps.\n\nPour les bugs et suggestions, privilégiez GitHub Issues: sur les réseaux sociaux et chats, les notifications sont trop nombreuses et il est facile de manquer un message. Merci d'utiliser SBrowserX et d'aider à l'améliorer ! 😊",
                "Merci, compris",
                "↓ Faites défiler jusqu'en bas",
            };
            case "it": return new String[] {
                "Novità in SBrowserX",
                "★ Traduzione automatica e Gemini AI rinnovati",
                "Modello ottimale Gemini 3.5 Flash-Lite (fino a 500 richieste/giorno)\n• Prima: la traduzione poteva usare modelli Gemini con limiti giornalieri bassi, causando errori o rallentamenti.\n• Ora: basata sul veloce Gemini 3.5 Flash-Lite (fino a 500 richieste gratuite al giorno), con il miglior equilibrio tra velocità, contesto e grammatica.\n\nOrdine motori e passaggio automatico a Bing\n• Prima: i motori non erano ordinati per qualità e una quota Gemini esaurita causava lunghe attese.\n• Ora: ordinati per resa reale (Gemini -> Bing -> Yandex -> Google -> DeepL). Senza chiave Gemini, Bing è la migliore scelta aperta e subentra automaticamente senza ritardi se le quote Gemini finiscono. Google non apre il motore privato di Chrome a terzi e il suo traduttore aperto è inferiore a Bing e Yandex; DeepL è valido ma richiede una chiave separata e non supporta i riassunti IA, quindi è in fondo.\n\nAvvio rapido, scorrimento e tasto Indietro\n• Prima: siti pesanti (Reddit, GSMArena, CNN, Google News) attendevano gli annunci, saltavano post in basso o ritraducevano tornando indietro.\n• Ora: parte appena appare il testo, traduce i nuovi post scorrendo e mantiene la traduzione tornando indietro. Nota: su siti molto dinamici come Reuters può esserci un lieve ritardo; basta ricaricare o tradurre manualmente.",
                "Riassunto IA in un tocco e su Telegram",
                "Pulsante ✦ sulla barra di traduzione e Telegram Custom Tabs\n• Prima: disponibile solo dal menu principale e assente nei link da Telegram.\n• Ora: pulsante ✦ sulla barra mobile di traduzione (con chiave Gemini) e Riassunto IA nel menu ... di Telegram.\n\nLettura precisa, contrasto e avvisi chiari\n• Prima: da Google News poteva leggere la pagina sbagliata, il testo in tema chiaro era sbiadito e gli errori di quota erano lunghi e tecnici.\n• Ora: legge sempre l'articolo aperto, contrasto nitido in tema chiaro e avviso breve nella lingua del browser.",
                "Motori di ricerca e rifiniture",
                "Nuovi motori e ricerca personalizzata (+ Aggiungi)\n• Prima: solo l'elenco predefinito Samsung.\n• Ora: aggiunti Brave Search, Ecosia, Kagi, Perplexity, Mojeek, MetaGer e Wikipedia, più il pulsante + Aggiungi per qualsiasi motore %s.\n\nBarra di stato chiara e pulsante Riavvia\n• Prima: nel tema chiaro le icone della barra di stato sparivano nell'hub SBrowserX, il titolo era doppio e il pulsante Riavvia poteva nascondersi.\n• Ora: barra di stato leggibile in entrambi i temi, titolo corretto e pulsante Riavvia sempre visibile.",
                "Dall'autore del progetto",
                "SBrowserX è sviluppato e mantenuto in modo completamente gratuito, da solo e nel mio tempo libero. Grazie per la comprensione e la pazienza se correzioni o nuove idee richiedono un po' di tempo.\n\nPer bug e richieste usa preferibilmente GitHub Issues: sui social e nelle chat arrivano troppe notifiche ed è facile perdere qualcosa. Grazie per usare SBrowserX e aiutarlo a crescere! 😊",
                "Grazie, tutto chiaro",
                "↓ Scorri fino in fondo",
            };
            case "pl": return new String[] {
                "Co nowego w SBrowserX",
                "★ Przebudowany autotłumacz i Gemini AI",
                "Optymalny model Gemini 3.5 Flash-Lite (do 500 zapytań/dzień)\n• Wcześniej: tłumacz mógł przechodzić na starsze modele Gemini z niskim limitem dziennym, powodując błędy lub spowolnienia.\n• Teraz: całość działa na szybkim Gemini 3.5 Flash-Lite (do 500 darmowych zapytań dziennie) z najlepszym balansem szybkości, kontekstu i odmiany.\n\nRanking silników i automatyczny zapas w Bing\n• Wcześniej: silniki miały przypadkową kolejność, a wyczerpany klucz Gemini wydłużał oczekiwanie.\n• Teraz: ułożone według jakości (Gemini -> Bing -> Yandex -> Google -> DeepL). Bez klucza Gemini najlepszy jest Bing i to na niego tłumacz przełącza się automatycznie bez opóźnień po wyczerpaniu limitu Gemini. Google nie udostępnia zamkniętego silnika z Chrome, a otwarty tłumacz wypada słabiej niż Bing i Yandex; DeepL wymaga osobnego klucza i nie ma podsumowań AI, więc jest na końcu.\n\nSzybki start, tłumaczenie przy przewijaniu i powrót Wstecz\n• Wcześniej: ciężkie strony (Reddit, GSMArena, CNN, Google News) czekały na reklamy, pomijały posty niżej lub tłumaczyły od nowa po powrocie.\n• Teraz: startuje od razu po pojawieniu się tekstu, dotłumacza nowe posty przy przewijaniu i zachowuje tłumaczenie po powrocie. Uwaga: na bardzo ciężkich stronach jak Reuters może wystąpić lekkie opóźnienie; wystarczy odświeżyć lub uruchomić tłumaczenie ręcznie.",
                "Podsumowanie AI jednym stuknięciem i w Telegramie",
                "Przycisk ✦ na pasku tłumaczenia i Telegram Custom Tabs\n• Wcześniej: dostępne tylko z głównego menu i niedostępne w linkach z Telegrama.\n• Teraz: przycisk ✦ na wysuwanym pasku tłumaczenia (z kluczem Gemini) oraz opcja Podsumowanie AI w menu ... w Telegramie.\n\nDokładny odczyt artykułów, kontrast i jasne komunikaty\n• Wcześniej: po Google News mogło czytać złą stronę, jasny motyw był zbyt blady, a błąd limitu był długi i techniczny.\n• Teraz: zawsze czyta otwarty artykuł, wyraźny kontrast w jasnym motywie i krótki komunikat w języku przeglądarki.",
                "Wyszukiwarki i szlify interfejsu",
                "Nowe wyszukiwarki i własne wyszukiwanie (+ Dodaj)\n• Wcześniej: tylko domyślna lista Samsunga.\n• Teraz: dodano Brave Search, Ecosia, Kagi, Perplexity, Mojeek, MetaGer i Wikipedia oraz przycisk + Dodaj dla dowolnej wyszukiwarki %s.\n\nPasek stanu w jasnym motywie i przycisk restartu\n• Wcześniej: ikony paska stanu zlewały się w jasnym hubie SBrowserX, tytuł się dublował, a przycisk restartu potrafił znikać.\n• Teraz: czytelny pasek stanu w obu motywach, poprawiony tytuł i zawsze widoczny przycisk restartu.",
                "Od autora projektu",
                "SBrowserX jest rozwijany i utrzymywany całkowicie za darmo, samodzielnie i w wolnym czasie. Bardzo dziękuję za wyrozumiałość i cierpliwość, gdy poprawki lub nowe funkcje wymagają chwili.\n\nBłędy i pomysły najlepiej zgłaszać w GitHub Issues: w mediach społecznościowych i na czatach przychodzi zbyt wiele powiadomień i łatwo coś przeoczyć. Dziękuję za korzystanie z SBrowserX! 😊",
                "Dzięki, rozumiem",
                "↓ Przewiń do końca",
            };
            case "tr": return new String[] {
                "SBrowserX Yenilikleri",
                "★ Yenilenen Otomatik Çeviri ve Gemini AI",
                "En verimli model: Gemini 3.5 Flash-Lite (günde 500 istek)\n• Önce: çevirmen düşük günlük limitli üst Gemini modellerine düşüp hata veya yavaşlama yaşatabiliyordu.\n• Şimdi: hızlı Gemini 3.5 Flash-Lite (günde 500 ücretsiz istek) üzerine yeniden kuruldu; hız, bağlam ve dilbilgisi dengesi çok daha iyi.\n\nMotor sıralaması ve otomatik Bing yedeği\n• Önce: motorlar rastgele sıralıydı ve Gemini kotası dolunca gereksiz beklemeler oluyordu.\n• Şimdi: kaliteye göre sıralandı (Gemini -> Bing -> Yandex -> Google -> DeepL). Gemini anahtarı olmadan en iyi açık seçenek Bing; ücretsiz Gemini limitleri dolduğunda çeviri gecikmesiz otomatik olarak Bing'e geçer. Google, Chrome'un kapalı çeviri motorunu paylaşmıyor ve açık çevirisi Bing ile Yandex'in gerisinde kalıyor; DeepL ise ayrı API anahtarı gerektirdiği ve yapay zeka özeti sunmadığı için sonda yer alır.\n\nHızlı başlangıç, kaydırırken çeviri ve Geri tuşu\n• Önce: ağır haber siteleri ve akışlar (Reddit, GSMArena, CNN, Google News) reklamları bekliyor, alttaki gönderileri atlıyor veya Geri basınca yeniden çeviriyordu.\n• Şimdi: metin göründüğü anda başlar, kaydırırken yeni gönderileri çevirir ve Geri dönüşte çeviriyi korur. Not: Reuters gibi çok ağır sitelerde ufak gecikme olabilir; sayfayı yenilemek veya manuel çevirmek yeterlidir.",
                "Tek dokunuşla AI Özet ve Telegram desteği",
                "Çeviri çubuğunda ✦ düğmesi ve Telegram Custom Tabs\n• Önce: AI Özet yalnızca ana menüdeydi ve Telegram bağlantılarında yoktu.\n• Şimdi: yüzen çeviri çubuğuna ✦ düğmesi eklendi (Gemini anahtarıyla) ve Telegram ... menüsüne AI Özet geldi.\n\nDoğru makale okuma, kontrast ve anlaşılır uyarılar\n• Önce: Google News sonrası yanlış sayfa okunabiliyor, açık temada metin soluk kalıyor ve kota hatası uzun İngilizce teknik metin gösteriyordu.\n• Şimdi: her zaman aktif makaleyi okur, açık temada net kontrast sunar ve tarayıcı dilinde kısa uyarı verir.",
                "Arama motorları ve arayüz iyileştirmeleri",
                "Yeni arama motorları ve özel arama (+ Ekle)\n• Önce: yalnızca Samsung'un standart listesi vardı.\n• Şimdi: Brave Search, Ecosia, Kagi, Perplexity, Mojeek, MetaGer ve Wikipedia eklendi; ayrıca özel %s arama motoru için + Ekle düğmesi geldi.\n\nAçık tema durum çubuğu ve yeniden başlatma düğmesi\n• Önce: SBrowserX merkezinde açık temada durum çubuğu simgeleri kayboluyor, başlık çift görünüyor ve yeniden başlatma düğmesi gizlenebiliyordu.\n• Şimdi: her iki temada net durum çubuğu, düzeltilmiş başlık ve her zaman görünür yeniden başlatma düğmesi.",
                "Geliştiriciden not",
                "SBrowserX tamamen ücretsiz olarak, tek başıma ve boş zamanlarımda geliştirilip destekleniyor. Düzeltmeler veya yeni fikirler biraz zaman alırsa anlayışınız ve sabrınız için çok teşekkür ederim.\n\nHata bildirimleri ve öneriler için lütfen GitHub Issues kullanın: sosyal medya ve sohbetlerde çok fazla bildirim geldiği için önemli mesajlar gözden kaçabiliyor. SBrowserX kullandığınız ve desteklediğiniz için teşekkürler! 😊",
                "Teşekkürler, anladım",
                "↓ En alta kaydırın",
            };
            case "ar": return new String[] {
                "ما الجديد في SBrowserX",
                "★ إعادة بناء الترجمة التلقائية وGemini AI",
                "نموذج Gemini 3.5 Flash-Lite الأمثل (حتى 500 طلب يومياً)\n• سابقاً: كانت الترجمة تنتقل أحياناً إلى نماذج Gemini ذات حد يومي منخفض مما يسبب أخطاء أو بطئاً.\n• الآن: تم بناء المنطق حول Gemini 3.5 Flash-Lite السريع (حتى 500 طلب مجاني يومياً) لأفضل توازن بين السرعة والسياق ودقة الصياغة.\n\nترتيب المحركات والانتقال التلقائي إلى Bing\n• سابقاً: كانت المحركات بترتيب عشوائي وكان نفاد حصة Gemini يسبب تأخيراً.\n• الآن: مرتبة حسب الكفاءة (Gemini -> Bing -> Yandex -> Google -> DeepL). بدون مفتاح Gemini يعد Bing أفضل خيار مفتوح، وعند نفاد الحصة اليومية لجميع نماذج Gemini المجانية يتحول المترجم تلقائياً إلى Bing بدون أي تأخير. لا تتيح Google محرك Chrome المغلق للمتصفحات الأخرى، بينما يتطلب DeepL مفتاحاً منفصلاً ولا يدعم ملخص الذكاء الاصطناعي لذا وضع في النهاية.\n\nبدء فوري وترجمة أثناء التمرير والعودة للخلف\n• سابقاً: المواقع الثقيلة (Reddit وGSMArena وCNN وGoogle News) كانت تنتظر الإعلانات أو تتجاهل المنشورات السفلية أو تعيد الترجمة عند الرجوع.\n• الآن: تبدأ الترجمة فور ظهور النص وتترجم المنشورات الجديدة أثناء التمرير وتحفظ الترجمة عند الرجوع. ملاحظة: في المواقع الثقيلة جداً مثل Reuters قد يحدث تأخير بسيط؛ يكفي التحديث أو الترجمة اليدوية.",
                "ملخص الذكاء الاصطناعي بلمسة واحدة وفي Telegram",
                "زر ✦ في شريط الترجمة والملخص في Telegram\n• سابقاً: كان الملخص متاحاً فقط من القائمة الرئيسية وغير موجود في روابط Telegram.\n• الآن: تمت إضافة زر ✦ أنيق في شريط الترجمة العائم (عند وجود مفتاح Gemini) وخيار الملخص في قائمة ... داخل Telegram.\n\nقراءة دقيقة وتباين واضح وتنبيهات مفهومة\n• سابقاً: قد يقرأ صفحة خاطئة بعد Google News وكان النص باهتاً في الوضع الفاتح.\n• الآن: يقرأ المقال المفتوح دائماً بنص واضح في الوضع الفاتح وتنبيه مختصر بلغة المتصفح عند نفاد الحصة.",
                "محركات البحث وتحسينات الواجهة",
                "محركات بحث جديدة وبحث مخصص (+ إضافة)\n• سابقاً: قائمة Samsung الافتراضية فقط.\n• الآن: إضافة Brave Search وEcosia وKagi وPerplexity وMojeek وMetaGer وWikipedia مع زر + إضافة لأي محرك %s.\n\nشريط الحالة في الوضع الفاتح وزر إعادة التشغيل\n• سابقاً: كانت أيقونات شريط الحالة تختفي في الوضع الفاتح داخل مركز SBrowserX مع تكرار العنوان.\n• الآن: شريط حالة واضح في الوضعين، وعنوان سليم، وزر إعادة تشغيل ظاهر دائماً.",
                "كلمة من المطور",
                "يتم تطوير وصيانة SBrowserX مجاناً بالكامل، بمجهود فردي وفي وقت الفراغ. أقدّر كثيراً تفهمكم وصبركم إذا استغرقت الإصلاحات أو الميزات الجديدة بعض الوقت.\n\nللإبلاغ عن الأخطاء أو اقتراح ميزات جديدة يُفضل استخدام GitHub Issues، لأن إشعارات الشبكات الاجتماعية والدردشات كثيرة جداً وقد تفوتني بعض الرسائل. شكراً لاستخدامكم SBrowserX ودعمكم! 😊",
                "شكراً، مفهوم",
                "↓ مرّر إلى الأسفل",
            };
            case "fa": return new String[] {
                "تغییرات جدید SBrowserX",
                "★ بازسازی کامل ترجمه خودکار و Gemini AI",
                "مدل بهینه Gemini 3.5 Flash-Lite (تا 500 درخواست در روز)\n• قبل: ترجمه گاهی به مدل‌های با سهمیه روزانه کم می‌رفت و باعث خطا یا کندی می‌شد.\n• اکنون: بر پایه Gemini 3.5 Flash-Lite سریع (تا 500 درخواست رایگان روزانه) با بهترین تعادل سرعت و کیفیت.\n\nرتبه‌بندی موتورها و انتقال خودکار به Bing\n• قبل: ترتیب موتورها مشخص نبود و اتمام سهمیه Gemini باعث تاخیر می‌شد.\n• اکنون: به ترتیب کیفیت (Gemini -> Bing -> Yandex -> Google -> DeepL). بدون کلید Gemini، بهترین گزینه باز Bing است و با اتمام سهمیه روزانه Gemini ترجمه خودکار و بی‌درنگ به Bing منتقل می‌شود. گوگل موتور بسته کروم را در اختیار دیگران نمی‌گذارد و DeepL نیز کلید جداگانه می‌خواهد و خلاصه‌ساز ندارد.\n\nشروع سریع، ترجمه هنگام اسکرول و بازگشت\n• قبل: سایت‌های سنگین (Reddit، GSMArena، CNN، Google News) منتظر تبلیغات می‌ماندند یا پست‌های پایین‌تر را جا می‌انداختند.\n• اکنون: بلافاصله شروع می‌شود، پست‌های جدید را هنگام اسکرول ترجمه می‌کند و هنگام بازگشت ترجمه را حفظ می‌کند. نکته: در سایت‌های خیلی سنگین مانند Reuters ممکن است کمی تاخیر باشد؛ با بارگذاری مجدد یا ترجمه دستی برطرف می‌شود.",
                "خلاصه هوش مصنوعی با یک لمس و در تلگرام",
                "دکمه ✦ روی نوار ترجمه و خلاصه در تلگرام\n• قبل: فقط از منوی اصلی در دسترس بود و در لینک‌های تلگرام وجود نداشت.\n• اکنون: دکمه ✦ روی نوار شناور ترجمه (با کلید Gemini) و گزینه خلاصه در منوی ... تلگرام اضافه شد.\n\nخواندن دقیق مقاله و کنتراست بهتر\n• قبل: در حالت روشن متن کم‌رنگ بود و خطای سهمیه طولانی و انگلیسی نمایش داده می‌شد.\n• اکنون: همیشه مقاله فعال را می‌خواند، در حالت روشن خواناست و پیام سهمیه کوتاه و به زبان مرورگر است.",
                "موتورهای جستجو و بهبود رابط کاربری",
                "موتورهای جستجوی جدید و جستجوی دلخواه (+ افزودن)\n• قبل: محدود به فهرست پیش‌فرض سامسونگ.\n• اکنون: Brave Search، Ecosia، Kagi، Perplexity، Mojeek، MetaGer و Wikipedia همراه با دکمه + افزودن (%s).\n\nنوار وضعیت حالت روشن و دکمه راه‌اندازی مجدد\n• قبل: در حالت روشن آیکون‌های نوار وضعیت در هاب SBrowserX محو می‌شدند.\n• اکنون: نوار وضعیت در هر دو تم خوانا است، عنوان تکراری برطرف شد و دکمه راه‌اندازی مجدد همیشه قابل مشاهده است.",
                "پیام توسعه‌دهنده",
                "SBrowserX کاملاً رایگان، به صورت فردی و در اوقات فراغت توسعه و نگهداری می‌شود. از درک و شکیبایی شما در زمان رفع اشکالات یا افزودن قابلیت‌های جدید سپاسگزارم.\n\nبرای گزارش باگ یا پیشنهاد ویژگی جدید لطفاً در GitHub Issues پیام بگذارید، چون در شبکه‌های اجتماعی اعلان‌ها زیاد است و ممکن است پیامی جا بماند. ممنون که از SBrowserX استفاده می‌کنید! 😊",
                "ممنون، متوجه شدم",
                "↓ تا پایان پیمایش کنید",
            };
            case "hi": return new String[] {
                "SBrowserX में नया क्या है",
                "★ नया ऑटो-ट्रांसलेट और Gemini AI",
                "बेहतरीन Gemini 3.5 Flash-Lite मॉडल (500 अनुरोध/दिन तक)\n• पहले: कम दैनिक सीमा वाले मॉडल पर जाने से त्रुटियां या धीमापन आता था।\n• अब: तेज़ Gemini 3.5 Flash-Lite (500 मुफ्त अनुरोध/दिन) पर पूरी तरह नया सिस्टम, बेहतर गति और सटीक संदर्भ के साथ।\n\nइंजन क्रम और Bing पर ऑटो-स्विच\n• पहले: इंजन बिना क्रम के थे और Gemini सीमा खत्म होने पर देरी होती थी।\n• अब: गुणवत्ता के अनुसार क्रम (Gemini -> Bing -> Yandex -> Google -> DeepL)। बिना Gemini कुंजी के Bing सबसे अच्छा विकल्प है, और Gemini की दैनिक सीमा खत्म होते ही अनुवाद बिना देरी अपने आप Bing पर स्विच हो जाता है। Google अपने Chrome इंजन की कुंजी नहीं देता, और DeepL को अलग API कुंजी चाहिए व इसमें AI सारांश नहीं है।\n\nतुरंत शुरुआत, स्क्रॉल अनुवाद और बैक नेविगेशन\n• पहले: Reddit, GSMArena, CNN, Google News जैसी भारी साइटों पर विज्ञापन का इंतज़ार या नीचे के पोस्ट छूट जाते थे।\n• अब: टेक्स्ट दिखते ही अनुवाद शुरू होता है, स्क्रॉल पर नए पोस्ट अनुवाद होते हैं और बैक जाने पर अनुवाद बना रहता है। नोट: Reuters जैसी भारी साइटों पर हल्की देरी हो तो पेज रीलोड या मैन्युअल अनुवाद करें।",
                "एक टैप में AI सारांश और Telegram सपोर्ट",
                "अनुवाद बार पर ✦ बटन और Telegram में सारांश\n• पहले: केवल मुख्य मेनू में था और Telegram लिंक में नहीं था।\n• अब: फ्लोटिंग अनुवाद बार पर ✦ बटन (Gemini कुंजी होने पर) और Telegram के ... मेनू में AI सारांश जोड़ा गया।\n\nसटीक लेख पठन और साफ टेक्स्ट\n• पहले: लाइट मोड में टेक्स्ट हल्का था और सीमा त्रुटि लंबी अंग्रेजी में आती थी।\n• अब: हमेशा सक्रिय लेख पढ़ता है, लाइट मोड में स्पष्ट दिखता है और ब्राउज़र भाषा में संक्षिप्त सूचना देता है।",
                "सर्च इंजन और UI सुधार",
                "नए सर्च इंजन और कस्टम सर्च (+ जोड़ें)\n• पहले: केवल Samsung की डिफ़ॉल्ट सूची थी।\n• अब: Brave Search, Ecosia, Kagi, Perplexity, Mojeek, MetaGer और Wikipedia के साथ कस्टम %s के लिए + जोड़ें बटन।\n\nलाइट मोड स्टेटस बार और रीस्टार्ट बटन\n• पहले: लाइट मोड में SBrowserX हब का स्टेटस बार फीका था और शीर्षक दो बार दिखता था।\n• अब: दोनों थीम में स्पष्ट स्टेटस बार, सही शीर्षक और हमेशा दिखने वाला रीस्टार्ट बटन।",
                "डेवलपर की ओर से",
                "SBrowserX पूरी तरह मुफ्त, अकेले और खाली समय में बनाया व संभाला जाता है। सुधार या नए फीचर्स में थोड़ा समय लगे तो आपके धैर्य और समझ के लिए धन्यवाद।\n\nबग रिपोर्ट या सुझाव के लिए कृपया GitHub Issues का उपयोग करें: सोशल मीडिया और चैट में बहुत अधिक नोटिफिकेशन होने से संदेश छूट सकते हैं। SBrowserX उपयोग करने के लिए धन्यवाद! 😊",
                "धन्यवाद, समझ गया",
                "↓ नीचे तक स्क्रॉल करें",
            };
            case "zh": return new String[] {
                "SBrowserX 更新内容",
                "★ 全面重构自动翻译与 Gemini AI",
                "首选 Gemini 3.5 Flash-Lite 模型（每日最高 500 次）\n• 之前：自动翻译可能切到每日限额很低的旧/高阶模型，导致额度很快耗尽、报错或变慢。\n• 现在：全面重构为高速 Gemini 3.5 Flash-Lite（每日最高 500 次免费请求），在速度、语境与专有名词准确度上达到最佳平衡。\n\n引擎排序与自动切换 Bing\n• 之前：引擎顺序杂乱，Gemini 额度耗尽后会反复重试导致卡顿。\n• 现在：按实际效果排序（Gemini -> Bing -> Yandex -> Google -> DeepL）。不想申请 Gemini 密钥时，Bing 是最实用的免密钥选项；当免费 Gemini 额度用尽时，会自动无延迟切换到 Bing。Google 未开放 Chrome 内置闭源翻译通道，公开接口效果弱于 Bing 和 Yandex；DeepL 需独立密钥且无 AI 摘要，故排在最后。\n\n即时启动、滚动续译与返回保留\n• 之前：Reddit、GSMArena、CNN、Google News 等重脚本站点需等待广告或漏译下方帖子，返回后会重新翻译。\n• 现在：文字出现即翻译，滚动时自动补译新内容，返回保留译文不闪烁，并完整覆盖 69shuba 等复杂页面。提示：如 Reuters 等极重动态站点偶有延迟，刷新或手动点翻译即可。",
                "一键 AI 摘要与 Telegram 支持",
                "翻译栏 ✦ 按钮与 Telegram 内置页摘要\n• 之前：仅主菜单可用，Telegram 打开的链接不支持摘要。\n• 现在：浮动翻译栏新增 ✦ 按钮（配置 Gemini 密钥后显示），Telegram 右上角 ... 菜单新增 AI 摘要。\n\n精准提取正文、对比度与清晰提示\n• 之前：从 Google News 跳转后可能读错页面，浅色模式文字过淡，限额提示冗长。\n• 现在：始终读取当前正文，浅色模式清晰可读，额度用尽时以浏览器语言显示简短提示。",
                "搜索引擎与界面打磨",
                "新增搜索引擎与自定义搜索（+ 添加）\n• 之前：仅限三星默认列表。\n• 现在：新增 Brave Search、Ecosia、Kagi、Perplexity、Mojeek、MetaGer 和 Wikipedia，并在搜索设置中加入 + 添加（支持 %s）。\n\n浅色模式状态栏与重启按钮\n• 之前：浅色模式下 SBrowserX 中心状态栏图标融于背景、设置标题重复、重启按钮偶发隐藏。\n• 现在：双主题状态栏清晰可见（不影响浏览器模糊），标题与重启按钮均已修复。",
                "来自开发者",
                "SBrowserX 完全免费，由我个人利用业余时间独立开发与维护。如果修复或新功能需要一些时间，非常感谢您的理解与耐心。\n\n如发现问题或有功能建议，欢迎前往 GitHub Issues 提交：社交媒体和群聊通知太多，容易遗漏重要反馈。感谢使用 SBrowserX 并帮助它变得更好！😊",
                "好的，明白了",
                "↓ 向下滚动到底部",
            };
            case "ja": return new String[] {
                "SBrowserX の新機能",
                "★ 自動翻訳と Gemini AI を全面刷新",
                "最適な Gemini 3.5 Flash-Lite（1日最大500回）\n• 以前：上限の少ない上位モデルに切り替わり、制限到達や遅延が起きることがありました。\n• 現在：高速な Gemini 3.5 Flash-Lite（無料枠1日最大500回）に全面刷新し、速度と文脈精度を両立しました。\n\nエンジン順位と Bing 自動フォールバック\n• 以前：並び順が任意で、Gemini 上限時に待ち時間が発生していました。\n• 現在：実用性順に整理（Gemini -> Bing -> Yandex -> Google -> DeepL）。キーなしなら Bing が最適で、Gemini の無料上限に達しても遅延なく自動で Bing に切り替わります。Google は Chrome 専用エンジンを公開しておらず、DeepL は別キー必須で AI 要約非対応のため最後尾です。\n\n即時開始・スクロール翻訳・戻る時の保持\n• 以前：Reddit、GSMArena、CNN、Google News で広告待ちや下部未翻訳、戻る時の再翻訳が起きました。\n• 現在：表示と同時に翻訳を開始し、スクロールで新着を追加翻訳、戻る操作でも翻訳を保持します。注：Reuters など非常に重い動的サイトで遅延する場合は再読み込みか手動翻訳をご利用ください。",
                "ワンタップ AI 要約と Telegram 対応",
                "翻訳バーの ✦ ボタンと Telegram での要約\n• 以前：メインメニューからのみ起動でき、Telegram リンクでは使えませんでした。\n• 現在：フローティング翻訳バーに ✦ ボタンを追加（Gemini キー設定時）、Telegram の ... メニューにも AI 要約を追加しました。\n\n正確な本文取得と読みやすい表示\n• 以前：Google News 経由で別ページを読むことがあり、ライトテーマの文字が薄く、エラーも長文でした。\n• 現在：常に表示中の記事を取得し、ライトテーマの視認性を改善、制限時はブラウザ言語で簡潔に表示します。",
                "検索エンジンと UI の改善",
                "新検索エンジンとカスタム追加（+ 追加）\n• 以前：Samsung 標準リストのみでした。\n• 現在：Brave Search、Ecosia、Kagi、Perplexity、Mojeek、MetaGer、Wikipedia とカスタム検索（%s）の + 追加ボタンを実装しました。\n\nライトテーマのステータスバーと再起動ボタン\n• 以前：SBrowserX ハブのライトテーマでステータスバーが見えにくく、タイトル重複もありました。\n• 現在：両テーマで鮮明に表示され、タイトルと再起動ボタンも修正しました。",
                "開発者より",
                "SBrowserX は完全に無料で、個人の空き時間に開発・保守しています。修正や新機能にお時間をいただく場合がありますが、温かく見守っていただけると嬉しいです。\n\n不具合報告やご要望は GitHub Issues へお願いします。SNS やチャットは通知が多く見落としやすいためです。SBrowserX をご利用いただきありがとうございます！😊",
                "了解しました",
                "↓ 一番下までスクロールしてください",
            };
            case "ko": return new String[] {
                "SBrowserX 새 소식",
                "★ 자동 번역 및 Gemini AI 전면 개편",
                "최적의 Gemini 3.5 Flash-Lite 모델 (하루 최대 500회)\n• 이전: 일일 한도가 적은 상위 모델로 넘어가 오류가 나거나 느려지는 경우가 있었습니다.\n• 현재: 빠른 Gemini 3.5 Flash-Lite(무료 하루 최대 500회) 중심으로 전면 개편해 속도와 문맥 품질의 균형을 맞췄습니다.\n\n엔진 순위 정리 및 Bing 자동 전환\n• 이전: 엔진 순서가 임의적이었고 Gemini 한도 소진 시 대기 시간이 길었습니다.\n• 현재: 실제 효율 순으로 정렬했습니다 (Gemini -> Bing -> Yandex -> Google -> DeepL). 키 없이 쓸 때는 Bing이 가장 적합하며, 무료 Gemini 한도가 소진되면 지연 없이 자동으로 Bing으로 전환됩니다. Google은 Chrome 전용 엔진을 외부에 열지 않아 공개 번역 품질이 떨어지며, DeepL은 별도 키가 필요하고 AI 요약이 없어 마지막에 배치했습니다.\n\n즉시 시작, 스크롤 번역 및 뒤로가기 유지\n• 이전: Reddit, GSMArena, CNN, Google News 등에서 광고를 기다리거나 아래 게시물이 누락되고 뒤로가기 시 다시 번역됐습니다.\n• 현재: 텍스트가 뜨자마자 번역하고 스크롤 시 새 글을 자동 번역하며 뒤로가기 시 번역을 유지합니다. 참고: Reuters처럼 스크립트가 많은 사이트는 간혹 지연될 수 있으며 새로고침이나 수동 번역으로 해결됩니다.",
                "원탭 AI 요약 및 Telegram 지원",
                "번역 바 ✦ 버튼 및 Telegram Custom Tabs 요약\n• 이전: 메인 메뉴에서만 실행 가능했고 Telegram 링크에서는 쓸 수 없었습니다.\n• 현재: 플로팅 번역 바에 ✦ 버튼을 추가했고(Gemini 키 설정 시), Telegram ... 메뉴에도 AI 요약을 넣었습니다.\n\n정확한 기사 읽기, 대비 및 안내 개선\n• 이전: Google News 이동 후 엉뚱한 페이지를 읽거나 라이트 모드 글씨가 흐렸습니다.\n• 현재: 항상 현재 기사를 읽고 라이트 모드 가독성을 높였으며, 한도 초과 시 브라우저 언어로 간결히 안내합니다.",
                "검색 엔진 및 UI 다듬기",
                "새 검색 엔진 및 사용자 정의 추가 (+ 추가)\n• 이전: 삼성 기본 목록만 지원했습니다.\n• 현재: Brave Search, Ecosia, Kagi, Perplexity, Mojeek, MetaGer, Wikipedia와 사용자 정의 %s 추가 버튼을 넣었습니다.\n\n라이트 모드 상태바 및 재시작 버튼\n• 이전: 라이트 모드 SBrowserX 허브에서 상태바 아이콘이 묻히고 제목이 중복됐습니다.\n• 현재: 두 테마 모두 상태바가 선명하며 중복 제목과 재시작 버튼을 수정했습니다.",
                "개발자의 한마디",
                "SBrowserX는 완전히 무료로, 혼자 여가 시간에 개발하고 유지하고 있습니다. 수정이나 새 기능에 시간이 조금 걸리더라도 너그러이 이해해 주시면 감사하겠습니다.\n\n버그 제보나 기능 제안은 GitHub Issues에 남겨 주세요. SNS와 채팅은 알림이 너무 많아 중요한 내용을 놓치기 쉽습니다. SBrowserX를 사용해 주셔서 감사합니다! 😊",
                "확인했습니다",
                "↓ 끝까지 스크롤하세요",
            };
            case "id": return new String[] {
                "Yang baru di SBrowserX",
                "★ Terjemahan Otomatis & Gemini AI Diperbarui",
                "Model optimal Gemini 3.5 Flash-Lite (hingga 500 permintaan/hari)\n• Sebelumnya: terjemahan bisa berpindah ke model Gemini berkuota harian kecil sehingga cepat habis atau lambat.\n• Sekarang: dibangun ulang pada Gemini 3.5 Flash-Lite yang cepat (hingga 500 permintaan gratis/hari) dengan keseimbangan kecepatan dan konteks terbaik.\n\nUrutan mesin & cadangan otomatis Bing\n• Sebelumnya: urutan mesin acak dan kuota Gemini habis menimbulkan jeda lama.\n• Sekarang: diurutkan berdasarkan kualitas (Gemini -> Bing -> Yandex -> Google -> DeepL). Tanpa kunci Gemini, Bing adalah opsi terbuka terbaik dan otomatis mengambil alih tanpa jeda saat kuota gratis Gemini habis. Google tidak membuka mesin tertutup Chrome untuk pihak ketiga, dan DeepL butuh kunci terpisah tanpa ringkasan AI sehingga diletakkan terakhir.\n\nMulai instan, terjemahan saat gulir & tombol Kembali\n• Sebelumnya: situs berat (Reddit, GSMArena, CNN, Google News) menunggu iklan, melewatkan postingan bawah, atau menerjemahkan ulang saat Kembali.\n• Sekarang: mulai segera saat teks tampil, menerjemahkan postingan baru saat digulir, dan menjaga terjemahan saat Kembali. Catatan: di situs sangat dinamis seperti Reuters mungkin ada sedikit jeda; cukup muat ulang atau terjemahkan manual.",
                "Ringkasan AI sekali ketuk & dukungan Telegram",
                "Tombol ✦ di bilah terjemahan & Ringkasan di Telegram\n• Sebelumnya: hanya lewat menu utama dan tidak tersedia di tautan Telegram.\n• Sekarang: tombol ✦ ditambahkan di bilah terjemahan mengambang (dengan kunci Gemini) serta Ringkasan AI di menu ... Telegram.\n\nBacaan akurat, kontras & pesan jelas\n• Sebelumnya: setelah Google News bisa membaca halaman salah dan teks mode terang terlalu pudar.\n• Sekarang: selalu membaca artikel aktif, kontras tajam di mode terang, dan pesan kuota singkat dalam bahasa browser.",
                "Mesin pencari & polesan antarmuka",
                "Mesin pencari baru & pencarian kustom (+ Tambah)\n• Sebelumnya: terbatas pada daftar bawaan Samsung.\n• Sekarang: ditambahkan Brave Search, Ecosia, Kagi, Perplexity, Mojeek, MetaGer, dan Wikipedia plus tombol + Tambah untuk pencarian %s.\n\nBilah status mode terang & tombol mulai ulang\n• Sebelumnya: ikon bilah status menyatu dengan latar hub SBrowserX di mode terang dan judul sempat ganda.\n• Sekarang: bilah status jelas di kedua tema, judul diperbaiki, dan tombol mulai ulang selalu terlihat.",
                "Dari pengembang",
                "SBrowserX dikembangkan dan dirawat sepenuhnya gratis, sendiri, dan di waktu luang. Terima kasih banyak atas pengertian dan kesabaran jika perbaikan atau fitur baru butuh sedikit waktu.\n\nUntuk laporan bug atau saran, silakan tulis di GitHub Issues: notifikasi media sosial dan chat terlalu banyak sehingga mudah terlewat. Terima kasih telah menggunakan SBrowserX! 😊",
                "Terima kasih, paham",
                "↓ Gulir sampai bawah",
            };
            case "vi": return new String[] {
                "Có gì mới trong SBrowserX",
                "★ Xây dựng lại Dịch tự động & Gemini AI",
                "Mô hình tối ưu Gemini 3.5 Flash-Lite (tối đa 500 lượt/ngày)\n• Trước đây: dịch tự động có thể rơi vào các mô hình Gemini có hạn mức ngày thấp, dễ hết hạn mức hoặc chậm.\n• Hiện tại: tối ưu xoay quanh Gemini 3.5 Flash-Lite nhanh (tối đa 500 lượt miễn phí/ngày) với cân bằng tốc độ và ngữ cảnh tốt nhất.\n\nXếp hạng công cụ & tự động chuyển sang Bing\n• Trước đây: thứ tự công cụ ngẫu nhiên và khi hết hạn mức Gemini bị chờ lâu.\n• Hiện tại: sắp xếp theo chất lượng thực tế (Gemini -> Bing -> Yandex -> Google -> DeepL). Nếu không tạo khóa Gemini, Bing là lựa chọn mở tốt nhất và tự động tiếp quản ngay lập tức khi hết hạn mức miễn phí Gemini. Google không mở động cơ dịch đóng của Chrome cho bên thứ ba, còn DeepL cần khóa riêng và không có tóm tắt AI nên đặt cuối.\n\nKhởi chạy tức thì, dịch khi cuộn & nút Quay lại\n• Trước đây: trang nặng (Reddit, GSMArena, CNN, Google News) chờ quảng cáo, bỏ sót bài dưới hoặc dịch lại khi bấm Quay lại.\n• Hiện tại: dịch ngay khi văn bản hiển thị, tự dịch bài mới khi cuộn và giữ nguyên bản dịch khi Quay lại. Lưu ý: trên trang rất nặng như Reuters có thể trễ nhẹ; chỉ cần tải lại hoặc dịch thủ công.",
                "Tóm tắt AI một chạm & hỗ trợ Telegram",
                "Nút ✦ trên thanh dịch & Tóm tắt trong Telegram\n• Trước đây: chỉ có ở menu chính và không có khi mở link từ Telegram.\n• Hiện tại: thêm nút ✦ trên thanh dịch nổi (khi có khóa Gemini) và mục Tóm tắt AI trong menu ... của Telegram.\n\nĐọc đúng bài viết, độ tương phản & thông báo rõ\n• Trước đây: sau Google News có thể đọc nhầm trang và chữ nền sáng bị mờ.\n• Hiện tại: luôn đọc đúng bài đang mở, chữ rõ nét ở nền sáng và thông báo hạn mức ngắn gọn theo ngôn ngữ trình duyệt.",
                "Công cụ tìm kiếm & tinh chỉnh giao diện",
                "Công cụ tìm kiếm mới & tìm kiếm tùy chỉnh (+ Thêm)\n• Trước đây: chỉ có danh sách mặc định của Samsung.\n• Hiện tại: thêm Brave Search, Ecosia, Kagi, Perplexity, Mojeek, MetaGer và Wikipedia cùng nút + Thêm cho mọi công cụ %s.\n\nThanh trạng thái nền sáng & nút khởi động lại\n• Trước đây: biểu tượng thanh trạng thái bị chìm trong trung tâm SBrowserX nền sáng và tiêu đề bị lặp.\n• Hiện tại: thanh trạng thái rõ ràng ở cả hai giao diện, sửa tiêu đề lặp và nút khởi động lại luôn hiển thị.",
                "Lời nhắn từ tác giả",
                "SBrowserX được phát triển và duy trì hoàn toàn miễn phí, một mình và vào thời gian rảnh. Rất mong bạn thông cảm và kiên nhẫn nếu các bản sửa lỗi hoặc tính năng mới cần thêm chút thời gian.\n\nNếu gặp lỗi hoặc muốn góp ý, hãy gửi tại GitHub Issues vì mạng xã hội và nhóm chat có quá nhiều thông báo nên rất dễ bị trôi. Cảm ơn bạn đã dùng SBrowserX! 😊",
                "Cảm ơn, đã hiểu",
                "↓ Cuộn xuống cuối danh sách",
            };
            case "nl": return new String[] {
                "Nieuw in SBrowserX",
                "★ Vernieuwde autovertaler & Gemini AI",
                "Optimaal model Gemini 3.5 Flash-Lite (tot 500 verzoeken/dag)\n• Eerder: de vertaler kon terugvallen op Gemini-modellen met lage daglimieten, wat fouten of vertraging gaf.\n• Nu: volledig opgebouwd rond het snelle Gemini 3.5 Flash-Lite (tot 500 gratis verzoeken/dag) met de beste balans tussen snelheid en context.\n\nRangschikking & automatische Bing-reserve\n• Eerder: willekeurige volgorde en lange wachttijden bij een lege Gemini-sleutel.\n• Nu: gerangschikt op kwaliteit (Gemini -> Bing -> Yandex -> Google -> DeepL). Zonder Gemini-sleutel is Bing de beste open optie en neemt bij een lege Gemini-daglimiet automatisch en direct over. Google stelt de gesloten Chrome-vertaler niet open voor derden, en DeepL vereist een eigen sleutel zonder AI-samenvatting en staat daarom onderaan.\n\nDirecte start, scroll-vertaling & Terug-knop\n• Eerder: zware sites (Reddit, GSMArena, CNN, Google News) wachtten op advertenties, sloegen posts over of vertaalden opnieuw bij Terug.\n• Nu: start zodra tekst verschijnt, vertaalt nieuwe posts bij het scrollen en behoudt de vertaling bij Terug. Let op: op zeer dynamische sites zoals Reuters kan een lichte vertraging optreden; verversen of handmatig vertalen lost dit direct op.",
                "AI-samenvatting met één tik & in Telegram",
                "✦-knop op de vertaalbalk & Telegram Custom Tabs\n• Eerder: alleen via het hoofdmenu en niet beschikbaar in Telegram-links.\n• Nu: subtiele ✦-knop op de zwevende vertaalbalk (met Gemini-sleutel) en AI-samenvatting in het ...-menu van Telegram.\n\nNauwkeurig lezen, contrast & duidelijke meldingen\n• Eerder: na Google News werd soms de verkeerde pagina gelezen en was tekst in lichte modus te flets.\n• Nu: leest altijd het huidige artikel, scherp contrast in lichte modus en korte melding in je browsertaal bij limiet.",
                "Zoekmachines & UI-afwerking",
                "Nieuwe zoekmachines & eigen zoekmachine (+ Toevoegen)\n• Eerder: alleen de standaardlijst van Samsung.\n• Nu: Brave Search, Ecosia, Kagi, Perplexity, Mojeek, MetaGer en Wikipedia toegevoegd plus + Toevoegen voor elke %s-zoekmachine.\n\nLichte statusbalk & herstartknop\n• Eerder: statusbalkiconen vielen weg in de lichte SBrowserX-hub en de titel stond dubbel.\n• Nu: duidelijke statusbalk in beide thema's, dubbele titel opgelost en herstartknop altijd zichtbaar.",
                "Van de ontwikkelaar",
                "SBrowserX wordt volledig gratis, zelfstandig en in mijn vrije tijd ontwikkeld en onderhouden. Alvast bedankt voor je begrip en geduld als fixes of nieuwe ideeën iets meer tijd kosten.\n\nMeld bugs en voorstellen het liefst via GitHub Issues: op sociale media en in chats komen te veel meldingen binnen waardoor iets makkelijk wordt gemist. Bedankt voor het gebruiken van SBrowserX! 😊",
                "Bedankt, begrepen",
                "↓ Scroll naar beneden",
            };
            case "sw": return new String[] {
                "Mambo mapya katika SBrowserX",
                "★ Tafsiri ya Kiotomatiki & Gemini AI Zimeboreshwa",
                "Mfano bora Gemini 3.5 Flash-Lite (hadi maombi 500/siku)\n• Awali: tafsiri ilikuwa inahamia mifano yenye kikomo kidogo cha kila siku na kusababisha makosa au ucheleweshaji.\n• Sasa: imejengwa upya kwenye Gemini 3.5 Flash-Lite ya haraka (hadi maombi 500 ya bure/siku) yenye uwiano bora wa kasi na muktadha.\n\nMpangilio wa injini & ubadilishaji otomatiki kwenda Bing\n• Awali: mpangilio haukuwa wa ubora na kikomo cha Gemini kilichelewesha tafsiri.\n• Sasa: zimepangwa kwa ubora (Gemini -> Bing -> Yandex -> Google -> DeepL). Bila ufunguo wa Gemini, Bing ndiyo chaguo bora zaidi la wazi, na kikomo cha Gemini kikiisha, tafsiri huhamia Bing moja kwa moja bila kuchelewa. Google haifungui injini yake ya Chrome kwa vivinjari vingine, na DeepL inahitaji ufunguo tofauti bila muhtasari wa AI.\n\nKuanza haraka, tafsiri ukishuka & kurudi Nyuma\n• Awali: tovuti nzito (Reddit, GSMArena, CNN, Google News) zilisubiri matangazo au kuruka machapisho.\n• Sasa: huanza mara maandishi yanapoonekana, hutafsiri machapisho mapya ukishuka na huhifadhi tafsiri ukirudi Nyuma. Kumbuka: kwenye tovuti nzito sana kama Reuters unaweza kupakia upya au kutafsiri kwa mkono.",
                "Muhtasari wa AI kwa mguso mmoja & Telegram",
                "Kitufe cha ✦ kwenye upau wa tafsiri & Telegram\n• Awali: kilipatikana tu kwenye menyu kuu na si kwenye viungo vya Telegram.\n• Sasa: kitufe cha ✦ kimeongezwa kwenye upau wa tafsiri (kukiwa na ufunguo wa Gemini) na chaguo la muhtasari kwenye menyu ya ... ya Telegram.\n\nUsomaji sahihi & ujumbe ulio wazi\n• Awali: maandishi ya hali ya mwanga yalikuwa hafifu na makosa ya kikomo yalikuwa marefu.\n• Sasa: husoma makala ya sasa, maandishi yako wazi katika hali ya mwanga na taarifa fupi kwa lugha ya kivinjari.",
                "Injini za utafutaji & uboreshaji wa muonekano",
                "Injini mpya za utafutaji & ongeza yako (+ Ongeza)\n• Awali: orodha ya kawaida ya Samsung pekee.\n• Sasa: Brave Search, Ecosia, Kagi, Perplexity, Mojeek, MetaGer na Wikipedia zimeongezwa pamoja na kitufe cha + Ongeza (%s).\n\nUpau wa hali na kitufe cha kuanzisha upya\n• Awali: aikoni za upau wa hali zilififia kwenye hali ya mwanga ya SBrowserX.\n• Sasa: zinaonekana wazi katika mandhari zote mbili na kitufe cha kuanzisha upya kinaonekana daima.",
                "Kutoka kwa mtengenezaji",
                "SBrowserX inatengenezwa na kudumishwa bure kabisa, peke yangu na katika muda wangu wa ziada. Asante sana kwa uelewa na subira yako endapo marekebisho au mawazo mapya yatachukua muda kidogo.\n\nUkikuta hitilafu au una pendekezo, tafadhali andika kwenye GitHub Issues: mitandao ya kijamii ina arifa nyingi sana na ni rahisi kukosa ujumbe muhimu. Asante kwa kutumia SBrowserX! 😊",
                "Asante, nimeelewa",
                "↓ Sogeza hadi mwisho",
            };
            default: return new String[] {
                "What's new in SBrowserX",
                "★ Rebuilt Auto-Translate & Gemini AI",
                "Optimal Gemini 3.5 Flash-Lite model (up to 500 requests/day)\n• Before: auto-translate could fall through to larger Gemini models with tight daily quotas, causing quick rate limits, errors, or slowdowns.\n• Now: after extensive testing, the pipeline is rebuilt around fast Gemini 3.5 Flash-Lite (up to 500 free requests/day), delivering the best balance of speed, context, grammar, names, and technical terms.\n\nEngine ranking & automatic Bing fallback\n• Before: translation engines were listed in arbitrary order, and an exhausted free Gemini key caused long retry delays.\n• Now: engines are ranked by real-world quality and practicality (Gemini -> Bing -> Yandex -> Google -> DeepL). If you prefer not to create a free Gemini key, Bing is the best open keyless option. Even if your free Gemini models hit their daily quota, auto-translate automatically and seamlessly switches to Bing with zero delay. Google unfortunately does not expose Chrome's closed translation backend to third-party browsers, and its public endpoint currently lags behind Bing and Yandex in context quality. DeepL also translates well, but requires its own separate API key and does not support AI summaries, so it is placed last.\n\nInstant start, scroll translation & Back navigation\n• Before: heavy news sites and feeds (Reddit, GSMArena, CNN, Google News) waited for ads to finish, skipped posts further down, or re-translated on Back, while complex CJK pages like 69shuba missed lines.\n• Now: translation starts as soon as text paints, incrementally translates new posts as you scroll, preserves your translation on Back without flicker, and handles complex pages cleanly.\nNote: on especially heavy script-driven sites (such as Reuters), auto-translate may slightly delay or skip isolated blocks. Refreshing the page or tapping manual translate resolves it immediately.",
                "One-tap AI Summary & Telegram support",
                "✦ button on the translate bar & Telegram Custom Tabs summary\n• Before: AI Summary was only reachable from the main browser menu and unavailable in links opened from Telegram.\n• Now: a clean ✦ button was added to the floating translate bar (shown when a Gemini key is configured), and Telegram Custom Tabs now include Summarize (Gemini AI) in the ... menu.\n\nAccurate article reading, contrast & clear notices\n• Before: after Google News redirects, summaries could read the wrong page, Light Mode summary text looked too faint, and quota errors dumped raw English stack messages.\n• Now: summaries always read the active article, Light Mode text is crisp and legible, and quota limits show a short localized notice in your browser language.",
                "Search engines & UI polish",
                "New search engines & custom search (+ Add)\n• Before: search choices were limited to Samsung's stock list with no custom search option.\n• Now: added Brave Search, Ecosia, Kagi, Perplexity, Mojeek, MetaGer, and Wikipedia, plus a native + Add button right inside Address Bar Search settings for any custom %s engine.\n\nLight Mode Hub status bar & Restart button\n• Before: Light Mode status bar icons blended into the SBrowserX Hub background, the main Settings title appeared twice, and the Restart button could hide.\n• Now: Hub status bar icons are crisp in both Light and Dark Mode (without affecting browser blur), the duplicate title is fixed, and the Restart button stays visible and draggable.",
                "From the developer",
                "SBrowserX is built and maintained completely free of charge, solo, and in my spare time. Thank you for your patience and understanding if fixes or new ideas take a little time.\n\nIf you spot a bug or want to suggest a feature, please open an issue on GitHub: social media and chats get too many notifications and important messages are easy to miss. Thank you for using SBrowserX and helping make it better! 😊",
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
