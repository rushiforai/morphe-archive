#!/usr/bin/env python3
"""Texts for Stay in empty calls, Copy link in the leaving warning, single sounds and avatars on reactions. All 29 i18n files. Idempotent."""
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
I18N = ROOT / "patches/src/main/resources/fifix/i18n"

# One text per line, in the same order for every language.
SOURCE = """Stay in empty calls
Discord normally drops you from a call after you've been alone in it for 3 minutes. With this on, you stay until you leave.
Copy link in the leaving warning
Adds a Copy link button to Discord's question before it opens a link outside the app.
Other sounds
Incoming call
Rings inside Discord. The call's notification keeps its own ringtone.
Calling someone
Mute and unmute
Deafen and undeafen
Push to talk
Camera on and off
Streams starting and ending
Stream viewers coming and going
Activities
Moved to another channel
Disconnecting and reconnecting
Turn off the ones you don't want to hear. Only sounds Discord plays on this phone change.
Reactions in chat
Avatars on reactions
Shows who reacted right on each reaction: up to 5 pictures, then +N.
Asks Discord who reacted, one reaction at a time and only for reactions on your screen. Messages with more than 10 different reactions stay as they are."""

TEXTS = {
    "bg": """Оставане в празни разговори
Discord обикновено ви изключва от разговор, след като сте били сами в него 3 минути. С това включено оставате, докато сами не излезете.
Копиране на връзката в предупреждението при напускане
Добавя бутон „Копиране на връзката“ към въпроса на Discord, преди да отвори връзка извън приложението.
Други звуци
Входящо обаждане
Звъни вътре в Discord. Известието за обаждането запазва собствената си мелодия.
Обаждане до някого
Заглушаване и включване на микрофона
Заглушаване и включване на звука
Натисни и говори
Включване и изключване на камерата
Начало и край на стриймове
Идващи и напускащи зрители на стрийма
Дейности
Преместване в друг канал
Прекъсване и повторно свързване
Изключете тези, които не искате да чувате. Променят се само звуците, които Discord пуска на този телефон.
Реакции в чата
Аватари върху реакциите
Показва кой е реагирал направо върху всяка реакция: до 5 снимки, след това +N.
Пита Discord кой е реагирал, по една реакция наведнъж и само за реакциите на екрана ви. Съобщенията с повече от 10 различни реакции остават каквито са.""",
    "cs": """Zůstat v prázdných hovorech
Discord vás obvykle odpojí z hovoru, když v něm jste 3 minuty sami. Se zapnutou volbou zůstanete, dokud sami neodejdete.
Zkopírovat odkaz ve varování při odchodu
Přidá tlačítko Zkopírovat odkaz do dotazu Discordu, než otevře odkaz mimo aplikaci.
Další zvuky
Příchozí hovor
Zvoní uvnitř Discordu. Oznámení hovoru si ponechá vlastní vyzvánění.
Volání někomu
Ztlumení a zapnutí mikrofonu
Vypnutí a zapnutí zvuku
Mluvení po stisknutí
Zapnutí a vypnutí kamery
Začátek a konec streamů
Příchody a odchody diváků streamu
Aktivity
Přesun do jiného kanálu
Odpojení a opětovné připojení
Vypněte ty, které nechcete slyšet. Mění se jen zvuky, které Discord přehrává v tomto telefonu.
Reakce v chatu
Avatary u reakcí
Ukazuje přímo u každé reakce, kdo reagoval: až 5 obrázků, pak +N.
Ptá se Discordu, kdo reagoval, po jedné reakci a jen u reakcí na obrazovce. Zprávy s více než 10 různými reakcemi zůstávají beze změny.""",
    "da": """Bliv i tomme opkald
Discord fjerner dig normalt fra et opkald, når du har været alene i det i 3 minutter. Med dette slået til bliver du, indtil du selv går.
Kopiér link i advarslen om at forlade Discord
Tilføjer en Kopiér link-knap til Discords spørgsmål, før et link åbnes uden for appen.
Andre lyde
Indgående opkald
Ringer inde i Discord. Opkaldets notifikation beholder sin egen ringetone.
Ringer til nogen
Mikrofon slået fra og til
Lyd slået fra og til
Tryk for at tale
Kamera til og fra
Streams, der starter og slutter
Seere, der kommer og går i en stream
Aktiviteter
Flyttet til en anden kanal
Afbrydelse og genforbindelse
Slå dem fra, du ikke vil høre. Kun lyde, som Discord afspiller på denne telefon, ændres.
Reaktioner i chatten
Avatarer på reaktioner
Viser, hvem der reagerede, direkte på hver reaktion: op til 5 billeder, derefter +N.
Spørger Discord, hvem der reagerede, én reaktion ad gangen og kun for reaktioner på din skærm. Beskeder med mere end 10 forskellige reaktioner forbliver, som de er.""",
    "de": """In leeren Anrufen bleiben
Discord wirft dich normalerweise aus einem Anruf, wenn du 3 Minuten allein darin warst. Ist das an, bleibst du, bis du selbst gehst.
Link kopieren in der Warnung beim Verlassen
Fügt Discords Frage vor dem Öffnen eines Links außerhalb der App eine Schaltfläche „Link kopieren“ hinzu.
Weitere Töne
Eingehender Anruf
Klingelt in Discord. Die Benachrichtigung des Anrufs behält ihren eigenen Klingelton.
Jemanden anrufen
Stummschaltung an und aus
Taubschaltung an und aus
Push-to-Talk
Kamera an und aus
Beginn und Ende von Streams
Kommende und gehende Stream-Zuschauer
Aktivitäten
In einen anderen Kanal verschoben
Trennen und erneut verbinden
Schalte die aus, die du nicht hören willst. Nur Töne, die Discord auf diesem Handy abspielt, ändern sich.
Reaktionen im Chat
Avatare an Reaktionen
Zeigt direkt an jeder Reaktion, wer reagiert hat: bis zu 5 Bilder, danach +N.
Fragt Discord, wer reagiert hat, eine Reaktion nach der anderen und nur für Reaktionen auf deinem Bildschirm. Nachrichten mit mehr als 10 verschiedenen Reaktionen bleiben unverändert.""",
    "el": """Παραμονή σε άδειες κλήσεις
Το Discord κανονικά σε βγάζει από μια κλήση αφού μείνεις μόνος σε αυτήν για 3 λεπτά. Με αυτό ενεργό, μένεις μέχρι να φύγεις εσύ.
Αντιγραφή συνδέσμου στην προειδοποίηση εξόδου
Προσθέτει ένα κουμπί «Αντιγραφή συνδέσμου» στην ερώτηση του Discord πριν ανοίξει σύνδεσμο εκτός εφαρμογής.
Άλλοι ήχοι
Εισερχόμενη κλήση
Χτυπά μέσα στο Discord. Η ειδοποίηση της κλήσης κρατά τον δικό της ήχο.
Κλήση προς κάποιον
Σίγαση και κατάργηση σίγασης
Κώφευση και κατάργηση κώφευσης
Πάτα για ομιλία
Άνοιγμα και κλείσιμο κάμερας
Έναρξη και λήξη μεταδόσεων
Θεατές μετάδοσης που έρχονται και φεύγουν
Δραστηριότητες
Μεταφορά σε άλλο κανάλι
Αποσύνδεση και επανασύνδεση
Απενεργοποίησε όσους δεν θέλεις να ακούς. Αλλάζουν μόνο οι ήχοι που παίζει το Discord σε αυτό το τηλέφωνο.
Αντιδράσεις στη συνομιλία
Άβαταρ στις αντιδράσεις
Δείχνει ποιος αντέδρασε πάνω σε κάθε αντίδραση: έως 5 εικόνες και μετά +N.
Ρωτά το Discord ποιος αντέδρασε, μία αντίδραση τη φορά και μόνο για αντιδράσεις στην οθόνη σου. Μηνύματα με πάνω από 10 διαφορετικές αντιδράσεις μένουν όπως είναι.""",
    "es": """Quedarse en llamadas vacías
Discord normalmente te saca de una llamada cuando llevas 3 minutos solo en ella. Con esto activado, te quedas hasta que salgas tú.
Copiar enlace en el aviso de salida
Añade un botón Copiar enlace a la pregunta de Discord antes de abrir un enlace fuera de la app.
Otros sonidos
Llamada entrante
Suena dentro de Discord. La notificación de la llamada conserva su propio tono.
Llamando a alguien
Silenciar y reactivar el micrófono
Ensordecer y dejar de ensordecer
Pulsar para hablar
Cámara encendida y apagada
Inicio y fin de transmisiones
Espectadores que entran y salen de una transmisión
Actividades
Movido a otro canal
Desconexión y reconexión
Desactiva los que no quieras oír. Solo cambian los sonidos que Discord reproduce en este teléfono.
Reacciones en el chat
Avatares en las reacciones
Muestra quién reaccionó en cada reacción: hasta 5 fotos y luego +N.
Pregunta a Discord quién reaccionó, una reacción cada vez y solo para las reacciones en tu pantalla. Los mensajes con más de 10 reacciones distintas se quedan como están.""",
    "fi": """Pysy tyhjissä puheluissa
Discord poistaa sinut yleensä puhelusta, kun olet ollut siinä yksin 3 minuuttia. Kun tämä on päällä, pysyt, kunnes poistut itse.
Kopioi linkki poistumisvaroituksessa
Lisää Kopioi linkki -painikkeen Discordin kysymykseen ennen kuin linkki avataan sovelluksen ulkopuolella.
Muut äänet
Saapuva puhelu
Soi Discordissa. Puhelun ilmoitus pitää oman soittoäänensä.
Soitto jollekulle
Mikrofonin mykistys ja sen poisto
Kuulokkeiden mykistys ja sen poisto
Paina ja puhu
Kamera päälle ja pois
Striimien alku ja loppu
Striimin katsojien tulot ja lähdöt
Aktiviteetit
Siirto toiselle kanavalle
Yhteyden katkeaminen ja palautuminen
Poista käytöstä ne, joita et halua kuulla. Vain Discordin tässä puhelimessa toistamat äänet muuttuvat.
Reaktiot keskustelussa
Avatarit reaktioissa
Näyttää suoraan jokaisessa reaktiossa, kuka reagoi: enintään 5 kuvaa, sitten +N.
Kysyy Discordilta, kuka reagoi, yksi reaktio kerrallaan ja vain näytölläsi näkyvistä reaktioista. Viestit, joissa on yli 10 eri reaktiota, pysyvät ennallaan.""",
    "fr": """Rester dans les appels vides
Discord te retire normalement d'un appel après 3 minutes passées seul. Avec cette option, tu restes jusqu'à ce que tu partes.
Copier le lien dans l'avertissement de sortie
Ajoute un bouton Copier le lien à la question de Discord avant l'ouverture d'un lien hors de l'appli.
Autres sons
Appel entrant
Sonne dans Discord. La notification de l'appel garde sa propre sonnerie.
Appel de quelqu'un
Micro coupé et réactivé
Mise en sourdine et réactivation du son
Appuyer pour parler
Caméra activée et désactivée
Début et fin des streams
Arrivées et départs des spectateurs d'un stream
Activités
Déplacement vers un autre salon
Déconnexion et reconnexion
Désactive ceux que tu ne veux pas entendre. Seuls les sons que Discord joue sur ce téléphone changent.
Réactions dans la discussion
Avatars sur les réactions
Montre qui a réagi directement sur chaque réaction : jusqu'à 5 images, puis +N.
Demande à Discord qui a réagi, une réaction à la fois et seulement pour celles à l'écran. Les messages avec plus de 10 réactions différentes restent tels quels.""",
    "hi": """खाली कॉल में बने रहें
आम तौर पर कॉल में 3 मिनट अकेले रहने के बाद Discord आपको हटा देता है। इसे चालू करने पर आप खुद निकलने तक बने रहते हैं।
बाहर जाने की चेतावनी में लिंक कॉपी करें
ऐप के बाहर लिंक खोलने से पहले Discord के सवाल में लिंक कॉपी करने का बटन जोड़ता है।
अन्य आवाज़ें
इनकमिंग कॉल
Discord के अंदर बजती है। कॉल की सूचना अपनी रिंगटोन रखती है।
किसी को कॉल करना
म्यूट और अनम्यूट
डीफ़न और अनडीफ़न
दबाकर बात करें
कैमरा चालू और बंद
स्ट्रीम का शुरू और खत्म होना
स्ट्रीम के दर्शकों का आना और जाना
गतिविधियाँ
दूसरे चैनल में ले जाया जाना
डिस्कनेक्ट और फिर से कनेक्ट होना
जो आवाज़ें नहीं सुननी हैं उन्हें बंद करें। सिर्फ़ वे आवाज़ें बदलती हैं जो Discord इस फ़ोन पर चलाता है।
चैट में प्रतिक्रियाएँ
प्रतिक्रियाओं पर अवतार
हर प्रतिक्रिया पर ही दिखाता है कि किसने प्रतिक्रिया दी: 5 तस्वीरों तक, फिर +N.
Discord से पूछता है कि किसने प्रतिक्रिया दी, एक बार में एक और सिर्फ़ आपकी स्क्रीन पर दिख रही प्रतिक्रियाओं के लिए। 10 से ज़्यादा अलग प्रतिक्रियाओं वाले संदेश वैसे ही रहते हैं।""",
    "hr": """Ostani u praznim pozivima
Discord te obično izbaci iz poziva nakon što si 3 minute sam u njemu. Uz ovo uključeno ostaješ dok sam ne izađeš.
Kopiraj vezu u upozorenju pri izlasku
Dodaje gumb Kopiraj vezu u pitanje Discorda prije otvaranja veze izvan aplikacije.
Ostali zvukovi
Dolazni poziv
Zvoni unutar Discorda. Obavijest o pozivu zadržava vlastitu melodiju.
Pozivanje nekoga
Isključivanje i uključivanje mikrofona
Isključivanje i uključivanje zvuka
Pritisni za govor
Kamera uključena i isključena
Početak i kraj streamova
Dolasci i odlasci gledatelja streama
Aktivnosti
Premještanje u drugi kanal
Prekid veze i ponovno povezivanje
Isključi one koje ne želiš čuti. Mijenjaju se samo zvukovi koje Discord reproducira na ovom telefonu.
Reakcije u razgovoru
Avatari na reakcijama
Pokazuje tko je reagirao na samoj reakciji: do 5 slika, zatim +N.
Pita Discord tko je reagirao, jednu po jednu reakciju i samo za reakcije na tvom zaslonu. Poruke s više od 10 različitih reakcija ostaju kakve jesu.""",
    "hu": """Maradás az üres hívásokban
A Discord általában kiléptet egy hívásból, ha 3 percig egyedül vagy benne. Ha ez be van kapcsolva, addig maradsz, amíg ki nem lépsz.
Link másolása a kilépési figyelmeztetésben
Egy Link másolása gombot ad a Discord kérdéséhez, mielőtt az alkalmazáson kívül nyitna meg egy linket.
Egyéb hangok
Bejövő hívás
A Discordon belül cseng. A hívás értesítése megtartja a saját csengőhangját.
Valaki hívása
Némítás és a némítás feloldása
Süketítés és a süketítés feloldása
Beszéd gombnyomásra
Kamera be- és kikapcsolása
Közvetítések kezdete és vége
Közvetítés nézőinek érkezése és távozása
Tevékenységek
Áthelyezés másik csatornába
Kapcsolat bontása és újracsatlakozás
Kapcsold ki azokat, amelyeket nem akarsz hallani. Csak a Discord által ezen a telefonon lejátszott hangok változnak.
Reakciók a csevegésben
Avatárok a reakciókon
Közvetlenül a reakción mutatja, ki reagált: legfeljebb 5 kép, utána +N.
Megkérdezi a Discordtól, ki reagált, egyszerre egy reakciót, és csak a képernyődön lévőket. A 10-nél több különböző reakciót tartalmazó üzenetek változatlanok maradnak.""",
    "id": """Tetap di panggilan kosong
Discord biasanya mengeluarkanmu dari panggilan setelah kamu sendirian selama 3 menit. Dengan ini aktif, kamu tetap di sana sampai kamu sendiri yang keluar.
Salin tautan di peringatan keluar
Menambahkan tombol Salin tautan pada pertanyaan Discord sebelum membuka tautan di luar aplikasi.
Suara lainnya
Panggilan masuk
Berdering di dalam Discord. Notifikasi panggilan tetap memakai nada deringnya sendiri.
Menelepon seseorang
Bisukan dan bunyikan mikrofon
Tulikan dan batal tulikan
Tekan untuk bicara
Kamera nyala dan mati
Stream dimulai dan berakhir
Penonton stream datang dan pergi
Aktivitas
Dipindahkan ke channel lain
Terputus dan tersambung lagi
Matikan yang tidak ingin kamu dengar. Hanya suara yang diputar Discord di ponsel ini yang berubah.
Reaksi di obrolan
Avatar di reaksi
Menampilkan siapa yang bereaksi langsung di tiap reaksi: sampai 5 foto, lalu +N.
Menanyakan ke Discord siapa yang bereaksi, satu reaksi setiap kali dan hanya untuk reaksi di layarmu. Pesan dengan lebih dari 10 reaksi berbeda dibiarkan apa adanya.""",
    "it": """Resta nelle chiamate vuote
Discord di solito ti toglie da una chiamata dopo 3 minuti da solo. Con questa opzione attiva resti finché non esci tu.
Copia collegamento nell'avviso di uscita
Aggiunge un pulsante Copia collegamento alla domanda di Discord prima di aprire un link fuori dall'app.
Altri suoni
Chiamata in arrivo
Squilla dentro Discord. La notifica della chiamata mantiene la sua suoneria.
Chiamata a qualcuno
Microfono disattivato e riattivato
Audio disattivato e riattivato
Premi per parlare
Videocamera accesa e spenta
Inizio e fine degli streaming
Spettatori che entrano ed escono da uno streaming
Attività
Spostamento in un altro canale
Disconnessione e riconnessione
Disattiva quelli che non vuoi sentire. Cambiano solo i suoni che Discord riproduce su questo telefono.
Reazioni in chat
Avatar sulle reazioni
Mostra chi ha reagito direttamente su ogni reazione: fino a 5 immagini, poi +N.
Chiede a Discord chi ha reagito, una reazione alla volta e solo per quelle sullo schermo. I messaggi con più di 10 reazioni diverse restano come sono.""",
    "ja": """誰もいない通話に残る
通常、通話で3分間ひとりになるとDiscordに退出させられます。オンにすると、自分で退出するまで残ります。
外部リンクの警告にリンクのコピーを追加
アプリの外でリンクを開く前のDiscordの確認画面に「リンクをコピー」ボタンを追加します。
その他の音
着信
Discord内で鳴ります。通話の通知は独自の着信音のままです。
発信中
ミュートとミュート解除
スピーカーミュートと解除
プッシュトゥトーク
カメラのオンとオフ
配信の開始と終了
配信の視聴者の参加と退出
アクティビティ
別のチャンネルへの移動
切断と再接続
聞きたくない音をオフにします。変わるのは、このスマホでDiscordが鳴らす音だけです。
チャットのリアクション
リアクションにアバターを表示
誰がリアクションしたかを各リアクションに直接表示します。画像は最大5枚、その後は+N。
誰がリアクションしたかをDiscordに1件ずつ、画面上のリアクションについてだけ問い合わせます。10種類を超えるリアクションがあるメッセージはそのままです。""",
    "ko": """빈 통화에 남아 있기
Discord는 보통 통화에 3분 동안 혼자 있으면 내보냅니다. 켜 두면 직접 나갈 때까지 남아 있습니다.
외부 링크 경고에 링크 복사 추가
앱 밖에서 링크를 열기 전 Discord가 묻는 창에 링크 복사 버튼을 추가합니다.
기타 소리
수신 전화
Discord 안에서 울립니다. 통화 알림은 자체 벨소리를 유지합니다.
전화 거는 중
음소거와 음소거 해제
귀 끔과 귀 켬
눌러서 말하기
카메라 켜기와 끄기
방송 시작과 종료
방송 시청자 입장과 퇴장
활동
다른 채널로 이동됨
연결 끊김과 재연결
듣고 싶지 않은 소리를 끄세요. 이 휴대폰에서 Discord가 재생하는 소리만 바뀝니다.
채팅의 반응
반응에 아바타 표시
누가 반응했는지 각 반응에 바로 표시합니다. 사진은 최대 5장, 그다음은 +N.
누가 반응했는지 화면에 보이는 반응만 한 번에 하나씩 Discord에 물어봅니다. 서로 다른 반응이 10개를 넘는 메시지는 그대로 둡니다.""",
    "lt": """Likti tuščiuose skambučiuose
Discord paprastai atjungia nuo skambučio, kai 3 minutes jame būnate vieni. Įjungus liekate, kol patys išeisite.
Nukopijuoti nuorodą išėjimo įspėjime
Prideda mygtuką „Nukopijuoti nuorodą“ prie Discord klausimo prieš atidarant nuorodą už programos ribų.
Kiti garsai
Gaunamas skambutis
Skamba pačiame Discord. Skambučio pranešimas išlaiko savo melodiją.
Skambinimas kam nors
Mikrofono išjungimas ir įjungimas
Garso išjungimas ir įjungimas
Kalbėti paspaudus
Kameros įjungimas ir išjungimas
Transliacijų pradžia ir pabaiga
Transliacijos žiūrovų atėjimas ir išėjimas
Veiklos
Perkėlimas į kitą kanalą
Atsijungimas ir prisijungimas iš naujo
Išjunkite tuos, kurių nenorite girdėti. Keičiasi tik garsai, kuriuos Discord leidžia šiame telefone.
Reakcijos pokalbyje
Avatarai ant reakcijų
Rodo, kas reagavo, tiesiai ant kiekvienos reakcijos: iki 5 paveikslėlių, tada +N.
Klausia Discord, kas reagavo, po vieną reakciją ir tik dėl reakcijų jūsų ekrane. Žinutės su daugiau nei 10 skirtingų reakcijų lieka tokios, kokios yra.""",
    "nl": """In lege gesprekken blijven
Discord haalt je normaal uit een gesprek als je er 3 minuten alleen in zit. Met dit aan blijf je tot je zelf weggaat.
Link kopiëren in de waarschuwing bij verlaten
Voegt een knop Kopieer link toe aan de vraag van Discord voordat een link buiten de app wordt geopend.
Andere geluiden
Inkomend gesprek
Gaat over in Discord. De melding van het gesprek houdt zijn eigen beltoon.
Iemand bellen
Microfoon uit en aan
Doofzetten aan en uit
Push-to-talk
Camera aan en uit
Begin en einde van streams
Kijkers die een stream in- en uitgaan
Activiteiten
Verplaatst naar een ander kanaal
Verbinding verbreken en herstellen
Zet uit wat je niet wilt horen. Alleen geluiden die Discord op deze telefoon afspeelt veranderen.
Reacties in de chat
Avatars op reacties
Toont op elke reactie wie er reageerde: tot 5 afbeeldingen, daarna +N.
Vraagt Discord wie er reageerde, één reactie tegelijk en alleen voor reacties op je scherm. Berichten met meer dan 10 verschillende reacties blijven zoals ze zijn.""",
    "no": """Bli i tomme samtaler
Discord fjerner deg vanligvis fra en samtale når du har vært alene i den i 3 minutter. Med dette på blir du til du går selv.
Kopier lenken i advarselen om å forlate Discord
Legger til en Kopier lenken-knapp i spørsmålet fra Discord før en lenke åpnes utenfor appen.
Andre lyder
Innkommende anrop
Ringer inne i Discord. Varselet om anropet beholder sin egen ringetone.
Ringer noen
Mikrofon av og på
Lyd av og på
Trykk for å snakke
Kamera på og av
Strømmer som starter og slutter
Seere som kommer og går i en strøm
Aktiviteter
Flyttet til en annen kanal
Frakobling og ny tilkobling
Slå av dem du ikke vil høre. Bare lyder Discord spiller av på denne telefonen endres.
Reaksjoner i chatten
Avatarer på reaksjoner
Viser hvem som reagerte rett på hver reaksjon: opptil 5 bilder, deretter +N.
Spør Discord hvem som reagerte, én reaksjon om gangen og bare for reaksjoner på skjermen din. Meldinger med mer enn 10 forskjellige reaksjoner blir som de er.""",
    "pl": """Zostawaj w pustych rozmowach
Discord zwykle rozłącza cię, gdy przez 3 minuty jesteś w rozmowie samemu. Gdy to jest włączone, zostajesz, dopóki sam nie wyjdziesz.
Kopiowanie linku w ostrzeżeniu o wyjściu
Dodaje przycisk Skopiuj link do pytania Discorda przed otwarciem linku poza aplikacją.
Inne dźwięki
Połączenie przychodzące
Dzwoni wewnątrz Discorda. Powiadomienie o połączeniu zachowuje własny dzwonek.
Dzwonienie do kogoś
Wyciszenie i włączenie mikrofonu
Wyłączenie i włączenie dźwięku
Naciśnij i mów
Włączenie i wyłączenie kamery
Początek i koniec streamów
Widzowie dołączający i opuszczający stream
Aktywności
Przeniesienie na inny kanał
Rozłączenie i ponowne połączenie
Wyłącz te, których nie chcesz słyszeć. Zmieniają się tylko dźwięki odtwarzane przez Discorda na tym telefonie.
Reakcje na czacie
Awatary przy reakcjach
Pokazuje przy każdej reakcji, kto zareagował: do 5 zdjęć, a potem +N.
Pyta Discorda, kto zareagował, po jednej reakcji naraz i tylko dla reakcji na ekranie. Wiadomości z ponad 10 różnymi reakcjami pozostają bez zmian.""",
    "pt-BR": """Ficar em chamadas vazias
O Discord normalmente tira você de uma chamada depois de 3 minutos sozinho nela. Com isto ativado, você fica até sair por conta própria.
Copiar link no aviso de saída
Adiciona um botão Copiar link à pergunta do Discord antes de abrir um link fora do app.
Outros sons
Chamada recebida
Toca dentro do Discord. A notificação da chamada mantém o próprio toque.
Ligando para alguém
Silenciar e reativar o microfone
Ensurdecer e voltar a ouvir
Apertar para falar
Câmera ligada e desligada
Início e fim de transmissões
Espectadores entrando e saindo de uma transmissão
Atividades
Movido para outro canal
Desconexão e reconexão
Desative os que você não quer ouvir. Só mudam os sons que o Discord toca neste celular.
Reações no chat
Avatares nas reações
Mostra quem reagiu direto em cada reação: até 5 fotos, depois +N.
Pergunta ao Discord quem reagiu, uma reação por vez e só para as reações na sua tela. Mensagens com mais de 10 reações diferentes ficam como estão.""",
    "ro": """Rămâi în apelurile goale
Discord te scoate de obicei dintr-un apel după ce ai stat singur în el 3 minute. Cu asta activată, rămâi până pleci tu.
Copiază linkul în avertismentul de ieșire
Adaugă un buton Copiați linkul la întrebarea Discord înainte de a deschide un link în afara aplicației.
Alte sunete
Apel primit
Sună în interiorul Discord. Notificarea apelului își păstrează propriul ton de apel.
Apelarea cuiva
Microfon oprit și pornit
Sunet oprit și pornit
Apasă pentru a vorbi
Cameră pornită și oprită
Începutul și sfârșitul streamurilor
Spectatori care intră și ies dintr-un stream
Activități
Mutat pe alt canal
Deconectare și reconectare
Oprește-le pe cele pe care nu vrei să le auzi. Se schimbă doar sunetele redate de Discord pe acest telefon.
Reacții în chat
Avatare pe reacții
Arată cine a reacționat direct pe fiecare reacție: până la 5 imagini, apoi +N.
Întreabă Discord cine a reacționat, câte o reacție pe rând și doar pentru reacțiile de pe ecran. Mesajele cu peste 10 reacții diferite rămân așa cum sunt.""",
    "ru": """Оставаться в пустых звонках
Обычно Discord отключает вас от звонка, если вы 3 минуты в нём одни. С этой настройкой вы остаётесь, пока не выйдете сами.
Копирование ссылки в предупреждении о выходе
Добавляет кнопку «Копировать ссылку» в вопрос Discord перед открытием ссылки вне приложения.
Другие звуки
Входящий звонок
Звонит внутри Discord. У уведомления о звонке остаётся своя мелодия.
Звонок кому-то
Выключение и включение микрофона
Отключение и включение звука
Режим рации
Включение и выключение камеры
Начало и конец стримов
Приход и уход зрителей стрима
Активности
Перемещение в другой канал
Отключение и повторное подключение
Отключите те, что не хотите слышать. Меняются только звуки, которые Discord воспроизводит на этом телефоне.
Реакции в чате
Аватары на реакциях
Показывает, кто отреагировал, прямо на каждой реакции: до 5 картинок, затем +N.
Спрашивает у Discord, кто отреагировал, по одной реакции за раз и только для реакций на экране. Сообщения с более чем 10 разными реакциями остаются как есть.""",
    "sv": """Stanna i tomma samtal
Discord tar normalt bort dig från ett samtal när du varit ensam i det i 3 minuter. Med detta på stannar du tills du själv lämnar.
Kopiera länk i varningen när du lämnar
Lägger till en Kopiera länk-knapp i Discords fråga innan en länk öppnas utanför appen.
Andra ljud
Inkommande samtal
Ringer inne i Discord. Samtalets avisering behåller sin egen ringsignal.
Ringer någon
Mikrofon av och på
Ljud av och på
Tryck för att prata
Kamera på och av
Streamar som börjar och slutar
Tittare som kommer och går i en stream
Aktiviteter
Flyttad till en annan kanal
Frånkoppling och återanslutning
Stäng av dem du inte vill höra. Bara ljud som Discord spelar på den här telefonen ändras.
Reaktioner i chatten
Avatarer på reaktioner
Visar vem som reagerade direkt på varje reaktion: upp till 5 bilder, sedan +N.
Frågar Discord vem som reagerade, en reaktion i taget och bara för reaktioner på din skärm. Meddelanden med fler än 10 olika reaktioner lämnas som de är.""",
    "th": """อยู่ในสายที่ไม่มีใคร
ปกติ Discord จะตัดคุณออกจากสายเมื่ออยู่คนเดียวครบ 3 นาที เมื่อเปิดตัวเลือกนี้ คุณจะอยู่ในสายจนกว่าจะออกเอง
คัดลอกลิงก์ในคำเตือนก่อนออก
เพิ่มปุ่มคัดลอกลิงก์ในคำถามของ Discord ก่อนเปิดลิงก์นอกแอป
เสียงอื่น ๆ
สายเรียกเข้า
ดังภายใน Discord การแจ้งเตือนสายเรียกเข้ายังใช้เสียงเรียกเข้าของตัวเอง
กำลังโทรหาใครสักคน
ปิดและเปิดไมค์
ปิดและเปิดเสียงฟัง
กดเพื่อพูด
เปิดและปิดกล้อง
สตรีมเริ่มและจบ
ผู้ชมสตรีมเข้าและออก
กิจกรรม
ถูกย้ายไปช่องอื่น
หลุดและเชื่อมต่อใหม่
ปิดเสียงที่คุณไม่อยากได้ยิน จะเปลี่ยนเฉพาะเสียงที่ Discord เล่นในโทรศัพท์เครื่องนี้
การตอบกลับในแชท
รูปโปรไฟล์บนการตอบกลับ
แสดงว่าใครตอบกลับไว้บนแต่ละการตอบกลับ: สูงสุด 5 รูป จากนั้นเป็น +N.
ถาม Discord ว่าใครตอบกลับ ทีละรายการ และเฉพาะรายการที่อยู่บนหน้าจอของคุณ ข้อความที่มีการตอบกลับต่างกันมากกว่า 10 แบบจะคงเดิม""",
    "tr": """Boş aramalarda kal
Discord normalde 3 dakika yalnız kaldığın aramadan seni çıkarır. Bu açıkken kendin ayrılana kadar kalırsın.
Ayrılma uyarısında bağlantıyı kopyala
Uygulama dışında bağlantı açmadan önce Discord'un sorusuna Bağlantıyı kopyala düğmesi ekler.
Diğer sesler
Gelen arama
Discord içinde çalar. Aramanın bildirimi kendi zil sesini korur.
Birini arama
Mikrofonu kapatma ve açma
Sağırlaştırma ve geri alma
Bas konuş
Kamerayı açma ve kapatma
Yayınların başlaması ve bitmesi
Yayın izleyicilerinin gelişi ve gidişi
Etkinlikler
Başka kanala taşınma
Bağlantının kesilmesi ve yeniden kurulması
Duymak istemediklerini kapat. Yalnızca Discord'un bu telefonda çaldığı sesler değişir.
Sohbetteki tepkiler
Tepkilerde avatarlar
Kimin tepki verdiğini doğrudan her tepkinin üstünde gösterir: en fazla 5 resim, sonra +N.
Kimin tepki verdiğini Discord'a tek tek ve yalnızca ekranındaki tepkiler için sorar. 10'dan fazla farklı tepkisi olan mesajlar olduğu gibi kalır.""",
    "uk": """Залишатися в порожніх дзвінках
Зазвичай Discord від'єднує вас від дзвінка, якщо ви 3 хвилини в ньому самі. З цим увімкненим ви залишаєтеся, доки не вийдете самі.
Копіювання посилання в попередженні про вихід
Додає кнопку «Копіювати посилання» до запитання Discord перед відкриттям посилання поза застосунком.
Інші звуки
Вхідний дзвінок
Дзвонить усередині Discord. Сповіщення про дзвінок зберігає власну мелодію.
Дзвінок комусь
Вимкнення й увімкнення мікрофона
Вимкнення й увімкнення звуку
Режим рації
Увімкнення й вимкнення камери
Початок і кінець стримів
Прихід і вихід глядачів стриму
Активності
Переміщення в інший канал
Від'єднання й повторне з'єднання
Вимкніть ті, які не хочете чути. Змінюються лише звуки, які Discord відтворює на цьому телефоні.
Реакції в чаті
Аватари на реакціях
Показує, хто відреагував, просто на кожній реакції: до 5 зображень, далі +N.
Запитує в Discord, хто відреагував, по одній реакції за раз і лише для реакцій на екрані. Повідомлення з понад 10 різними реакціями залишаються як є.""",
    "vi": """Ở lại cuộc gọi trống
Discord thường đưa bạn ra khỏi cuộc gọi sau 3 phút chỉ có một mình. Khi bật mục này, bạn ở lại cho đến khi tự rời đi.
Sao chép liên kết trong cảnh báo rời Discord
Thêm nút Sao chép liên kết vào câu hỏi của Discord trước khi mở liên kết ngoài ứng dụng.
Âm thanh khác
Cuộc gọi đến
Đổ chuông trong Discord. Thông báo cuộc gọi vẫn giữ nhạc chuông riêng.
Đang gọi ai đó
Tắt và bật mic
Tắt và bật tiếng nghe
Nhấn để nói
Bật và tắt camera
Luồng phát bắt đầu và kết thúc
Người xem luồng phát vào và ra
Hoạt động
Bị chuyển sang kênh khác
Ngắt kết nối và kết nối lại
Tắt những âm thanh bạn không muốn nghe. Chỉ âm thanh Discord phát trên điện thoại này thay đổi.
Biểu cảm trong trò chuyện
Ảnh đại diện trên biểu cảm
Hiện ai đã thả biểu cảm ngay trên từng biểu cảm: tối đa 5 ảnh, sau đó là +N.
Hỏi Discord ai đã thả biểu cảm, mỗi lần một biểu cảm và chỉ với những biểu cảm trên màn hình của bạn. Tin nhắn có hơn 10 biểu cảm khác nhau được giữ nguyên.""",
    "zh-CN": """留在无人的通话中
通常在通话中独自待满 3 分钟后，Discord 会让你退出。开启后，你会一直留在通话中，直到自己离开。
在离开警告中复制链接
在 Discord 于应用外打开链接前的提示中添加“复制链接”按钮。
其他声音
来电
在 Discord 内响铃。来电通知仍使用自己的铃声。
呼叫他人
静音和取消静音
关闭和打开听筒
按键说话
开启和关闭摄像头
直播开始和结束
直播观众进入和离开
活动
被移动到其他频道
断开和重新连接
关闭你不想听到的声音。只会影响 Discord 在这部手机上播放的声音。
聊天中的回应
在回应上显示头像
直接在每个回应上显示是谁回应的：最多 5 张头像，之后显示 +N。
向 Discord 查询是谁回应的，每次一个，且只查询屏幕上的回应。超过 10 种不同回应的消息保持原样。""",
    "zh-TW": """留在無人的通話中
通常在通話中獨自待滿 3 分鐘後，Discord 會讓你退出。開啟後，你會一直留在通話中，直到自己離開。
在離開警告中複製連結
在 Discord 於應用程式外開啟連結前的提示中加入「複製連結」按鈕。
其他音效
來電
在 Discord 內響鈴。來電通知仍使用自己的鈴聲。
撥打給他人
靜音和取消靜音
關閉和開啟聽筒
按鍵發話
開啟和關閉攝影機
直播開始和結束
直播觀眾進入和離開
活動
被移到其他頻道
中斷連線和重新連線
關閉你不想聽到的音效。只會影響 Discord 在這支手機上播放的音效。
聊天中的反應
在反應上顯示頭像
直接在每個反應上顯示是誰反應的：最多 5 張頭像，之後顯示 +N。
向 Discord 查詢是誰反應的，每次一個，且只查詢畫面上的反應。超過 10 種不同反應的訊息保持原樣。""",
}


def main():
    source = SOURCE.split("\n")
    codes = [l.strip() for l in (I18N / "index.txt").read_text().splitlines() if l.strip()]
    for code in codes:
        texts = TEXTS[code].split("\n")
        if len(texts) != len(source):
            raise SystemExit(f"{code}: {len(texts)} texts for {len(source)} strings")
        path = I18N / f"{code}.json"
        pack = json.loads(path.read_text(encoding="utf-8"))
        for key, value in zip(source, texts):
            pack["strings"].setdefault(key, value)
        path.write_text(json.dumps(pack, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    print(f"added {len(source)} strings to {len(codes)} files")


if __name__ == "__main__":
    main()
