# Oto Music Patches

Dodici patch selezionabili singolarmente per Oto Music `com.piyush.music`, versione `5.1.8`, versionCode `280050108`. Le patch sono disattivate per impostazione predefinita. Il bundle è in `build/libs/oto-patches-1.2.9.mpp`.

| Patch | Comportamento |
| --- | --- |
| Coda prioritaria | La scelta di un brano dalla scheda **Brani** avvia una coda con i generi affini per primi in **Riproduzione automatica**. **Coda** mostra lo storico, il brano corrente e le aggiunte manuali in attesa. **Aggiungi alla coda** accoda alla lista manuale, **Riproduci dopo** inserisce in testa. I controlli di Oto permettono di rimuovere brani da entrambe le sezioni e di trascinare ogni riga all’interno della sua sezione. |
| Scrobbling Last.fm | Aggiunge una pagina **Last.fm** accessibile dalla categoria **LAST.FM** sopra **REPLAYGAIN** nelle impostazioni **Audio**. Usa i metadati dei brani locali e registra gli ascolti oltre 30 secondi di durata al minore fra metà durata e quattro minuti di riproduzione effettiva. |
| Brani mancanti negli album | Completa la lista dell’album con righe grigie per le tracce senza un file locale e rende riproducibili i singoli della libreria con lo stesso titolo e artista. |
| Copertine per Collegamento al telefono | Pubblica la copertina già caricata da Oto nella sessione multimediale locale e nella notifica di riproduzione. |
| Barra di navigazione fluttuante | Aggiunge tre layout con anteprima per la barra inferiore e il player ridotto, selezionabili in **Temi e colori**. |
| Personalizzazione tema Glow | Aggiunge due toggle in **In riproduzione** per la barra ondulata di Material You e le icone arrotondate del player Glow. |
| Gesti per la coda | Scorri a sinistra per accodare un brano e a destra per aggiungerlo a una playlist o rimuoverlo da quella aperta. |
| Fonti dei brani e Canvas | Cerca i Canvas di Spotify tramite Aura Music e riproduce clip mute in **In riproduzione**. Supporta anche le clip locali. |
| Ricerca e streaming online | Aggiunge **YouTube Music** in fondo alla ricerca di Oto. Riproduce i risultati nel player di Oto. |
| Fonti dei testi | Aggiunge 14 fonti attivabili e riordinabili per la ricerca dei testi, con sincronizzazione parola per parola quando disponibile. |
| Notifica di riproduzione in pausa | Mantiene il servizio disponibile per il tasto **Riproduci** della notifica quando rimuovi Oto dai recenti con un brano in pausa. |
| Icona app personalizzata | Importa un’icona adattiva creata con l’editor di Morphe Manager e la usa nel launcher. |

## Aggiungi a Morphe Manager

[**Apri in Morphe Manager**](https://morphe.software/add-source?github=SimpleDevPerson/oto-patches&name=Oto%20Music%20Patches&app=com.piyush.music) · [Scarica il bundle `.mpp`](https://github.com/SimpleDevPerson/oto-patches/releases/latest)

Apri il link su Android e conferma l’aggiunta della sorgente. La repository è pubblica e l’importazione funziona senza token GitHub. Puoi anche inserire `https://github.com/SimpleDevPerson/oto-patches` in **Sorgenti → + → Remota**. [Guida alle sorgenti Morphe](https://github.com/MorpheApp/morphe-manager/blob/main/docs/patch-sources.md)

Per l’importazione locale, scarica il file `.mpp` dalla release e selezionalo in **Sorgenti → + → Locale**.

## Icona app personalizzata

1. In Morphe Manager, apri le opzioni **Custom branding** di YouTube Music e avvia **Crea icona adattiva**. Scegli l’immagine, regola sfondo e posizione e salva. Puoi usare l’editor senza applicare patch a YouTube Music.
2. Seleziona l’APKM di Oto e, in modalità esperta, abilita **Icona app personalizzata**. Imposta **Cartella dell’icona** sulla cartella esportata dall’editor, quella che contiene le sottocartelle `mipmap-*`.
3. Applica la patch e installa Oto. Il launcher usa la maschera adattiva di Android e, se presente nell’esportazione, la variante monocromatica per le icone a tema.

Su desktop usa lo stesso bundle con `-e 'Icona app personalizzata' -O "customIcon=$iconDir"`, dove `$iconDir` è il percorso della cartella esportata. [Guida all’editor di Morphe](https://github.com/MorpheApp/morphe-manager/blob/main/docs/custom-app-icon.md)

## Build

Il progetto deriva dal template ufficiale al commit `4373175558b018152dc68025bfde0f9fa3f63da5`, con il wrapper e la struttura dei sorgenti e delle estensioni del template. La build usa direttamente le API pubbliche del Patcher incluse nel JAR ufficiale di Morphe Desktop. Questo permette di compilare anche senza un token GitHub Packages. [Template Morphe](https://github.com/MorpheApp/morphe-patches-template/tree/4373175558b018152dc68025bfde0f9fa3f63da5)

| Strumento | Versione usata |
| --- | --- |
| JDK | OpenJDK 25.0.1 |
| Gradle Wrapper | 9.7.1, con SHA-256 nel wrapper |
| Compilatore Kotlin | 2.4.0, incluso in Gradle 9.7.1 |
| Android SDK | Platform 36 e Build Tools 36.0.0 |
| Morphe Desktop / Patcher | 2.6.3 / 2.8.2 |
| Analisi | JADX e baksmali inclusi in JADX 1.5.7, `aapt2` dei Build Tools 36.0.0 |

Da PowerShell, nella radice del progetto, con Android Platform 36 e Build Tools 36.0.0 installati. Imposta `ANDROID_HOME` sul percorso del tuo Android SDK.

```powershell
$sdk = $env:ANDROID_SDK_ROOT
if (-not $sdk) { $sdk = $env:ANDROID_HOME }
if (-not $sdk) { throw 'Imposta ANDROID_HOME sul percorso di Android SDK.' }
$work = Join-Path $env:TEMP 'oto-morphe-build'
New-Item -ItemType Directory -Force $work | Out-Null
$cli = Join-Path $work 'morphe.jar'
Invoke-WebRequest 'https://github.com/MorpheApp/morphe-desktop/releases/download/v2.6.3/morphe-desktop-2.6.3-all.jar' -OutFile $cli
.\gradlew.bat "-PandroidSdk=$sdk" "-PmorpheDesktop=$cli" clean build
```

Il task `build` esegue i test e crea il MPP con le classi JVM, il DEX delle patch e le estensioni MPE. Per eseguire solo i test usa `.\gradlew.bat "-PandroidSdk=$sdk" test`. La build verifica lo SHA-256 del JAR di Morphe Desktop. Se ometti `-PmorpheDesktop`, il task `morpheTools` scarica e verifica lo stesso JAR in `build/tools`. [Morphe Desktop v2.6.3](https://github.com/MorpheApp/morphe-desktop/releases/tag/v2.6.3)

Se la cache Gradle del profilo è di sola lettura, imposta `$env:GRADLE_USER_HOME = Join-Path $work 'gradle-home'` prima di invocare il wrapper.

## Applicazione

Morphe Desktop 2.6.3 accetta l’APKM fornito, fonde i 36 moduli e produce un APK firmato che include le librerie dei quattro ABI. `base.apk` serve per l’analisi. I comandi qui sotto usano l’archivio completo per ciascuna prova. [Morphe Desktop](https://github.com/MorpheApp/morphe-desktop/tree/v2.6.3)

```powershell
$apkm = (Resolve-Path -LiteralPath (Read-Host 'Percorso del file APKM di Oto Music 5.1.8')).Path
$mpp = (Resolve-Path .\build\libs\oto-patches-1.2.9.mpp).Path
java -jar $cli list-patches --patches $mpp --with-versions --with-packages
$verify = @('--exclusive', '--validate', "--verify-with-sdk=$sdk", '-p', $mpp)
java -jar $cli patch @verify -e 'Coda prioritaria' -o "$work\queue.apk" -r "$work\queue.json" $apkm
java -jar $cli patch @verify -e 'Scrobbling Last.fm' -o "$work\lastfm.apk" -r "$work\lastfm.json" $apkm
java -jar $cli patch @verify -e 'Brani mancanti negli album' -o "$work\album.apk" -r "$work\album.json" $apkm
java -jar $cli patch @verify -e 'Copertine per Collegamento al telefono' -o "$work\artwork.apk" -r "$work\artwork.json" $apkm
java -jar $cli patch @verify -e 'Barra di navigazione fluttuante' -o "$work\navigation.apk" -r "$work\navigation.json" $apkm
java -jar $cli patch @verify -e 'Personalizzazione tema Glow' -o "$work\glow.apk" -r "$work\glow.json" $apkm
java -jar $cli patch @verify -e 'Gesti per la coda' -o "$work\swipe.apk" -r "$work\swipe.json" $apkm
java -jar $cli patch @verify -e 'Fonti dei brani e Canvas' -o "$work\sources.apk" -r "$work\sources.json" $apkm
java -jar $cli patch @verify -e 'Ricerca e streaming online' -o "$work\online.apk" -r "$work\online.json" $apkm
java -jar $cli patch @verify -e 'Fonti dei testi' -o "$work\lyrics.apk" -r "$work\lyrics.json" $apkm
java -jar $cli patch @verify -e 'Notifica di riproduzione in pausa' -o "$work\notification.apk" -r "$work\notification.json" $apkm
java -jar $cli patch @verify -e 'Coda prioritaria' -e 'Scrobbling Last.fm' -e 'Brani mancanti negli album' -e 'Copertine per Collegamento al telefono' -e 'Barra di navigazione fluttuante' -e 'Personalizzazione tema Glow' -e 'Gesti per la coda' -e 'Fonti dei brani e Canvas' -e 'Ricerca e streaming online' -e 'Fonti dei testi' -e 'Notifica di riproduzione in pausa' -o "$work\all.apk" -r "$work\all.json" $apkm
```

L'output e la firma di test si trovano nella cartella temporanea. Usa un emulatore o un dispositivo separato dal profilo con i dati Oto dell’utente. Per installare sulla copia di test, esegui `adb -s SERIAL_TEST install "$work\all.apk"` dopo aver verificato il seriale con `adb devices -l`. Il package rimane `com.piyush.music`.

## Fonti dei testi

Apri **Impostazioni → In riproduzione → Fonti dei testi**. Attiva le fonti che vuoi usare e trascina le maniglie per cambiare la priorità. L’ordine viene salvato al rilascio. Il badge **Parola per parola** identifica le fonti compatibili. L’ordine iniziale è Apple Music, lrc.red, Zarz-LRC, LyricsPlus e LRCLIB. Puoi attivare anche NetEase, Musixmatch, QQ Music, Spotify, Deezer, YouTube, KuGou, Genius e BetterLyrics. [Impostazioni dei testi in Mornye](https://github.com/mornyeapp/Mornye/blob/a5ee06b/lib/screens/settings/lyrics_provider_priority_page.dart)

Apri l’editor dei testi di un brano e usa **Cerca testo**. Oto prova le fonti attive nell’ordine scelto, usa il primo risultato disponibile e mostra il nome della fonte. Puoi controllare il testo prima di salvarlo. Quando la fonte fornisce tempi per parola, la patch mantiene i tempi in TTML per il player di Oto. Per provare l’ordine, lascia attivo un solo provider, importa un testo, quindi ripeti con un altro provider e riapri le impostazioni per controllare che le modifiche siano state salvate.

La ricerca invia titolo, artista e, quando supportati, album e durata ai servizi interrogati. Spotify, Deezer e Musixmatch dipendono dalla disponibilità della rispettiva fonte sui server LyricsPlus. BetterLyrics restituisce i brani disponibili nella sua cache pubblica. YouTube Music può limitare i testi in base a brano, area geografica e accesso. [API LyricsPlus](https://github.com/ibratabian17/LyricsPlus/) · [BetterLyrics](https://betterlyrics.org/)

## Ricerca e streaming online

Apri **Cerca nella raccolta** e cerca un titolo o un artista. Nei filtri **Tutti** e **Brani**, i risultati di **YouTube Music** compaiono sotto quelli locali. Usa **Aggiungi alla coda** o **Riproduci dopo** per inserirli insieme ai brani locali. Nel pannello della coda queste tracce hanno il tag **YouTube Music**. Oto ritrova i brani online quando ripristina la coda e riproduce l’audio tramite letture parziali HTTPS.

Con **Coda prioritaria** attiva, toccare un risultato YouTube Music lo riproduce nella coda esistente e conserva la riproduzione automatica. Se parti da una coda senza sezioni, il brano scelto va in **Coda** e gli altri risultati in **Riproduzione automatica**.

La sezione mostra soltanto le tracce catalogate da YouTube Music come brani audio. Oto richiede copertine quadrate da 768 × 768 pixel quando la sorgente le supporta e mantiene la miniatura originale come alternativa. Lo streaming usa un buffer con prelettura e prepara in anticipo l’indirizzo del brano successivo. La riga delle informazioni nel player mostra formato, bitrate e frequenza di campionamento dello stream quando disponibili. La sezione **Testo** usa LRCLIB per i brani online. Cerca la registrazione per titolo, artista e durata e mostra il testo sincronizzato quando disponibile. [LRCLIB API](https://lrclib.net/docs)

La build include NewPipe Extractor v0.26.5 e le sue dipendenze con versioni e checksum fissati. Il resolver JavaScript usa l’interprete Rhino 1.7.15 su Android. Al primo build Gradle scarica gli artefatti con il task `onlineTools`. Le build successive possono usare `--offline`. [NewPipe Extractor v0.26.5](https://github.com/TeamNewPipe/NewPipeExtractor/releases/tag/v0.26.5)

## Fonti dei brani e Canvas

In **Impostazioni → In riproduzione → Configura Canvas** trovi la fonte selezionata e le opzioni per il brano corrente. Usa **Link Spotify del brano** se vuoi scegliere la versione esatta per la ricerca del Canvas. [Obsidian Music](https://github.com/Varun7009/Obsidian-Music)

Canvas è spento all’avvio. L’icona della pellicola compare nell’angolo inferiore destro della copertina quando Oto trova una clip. Toccala per mostrare il video o tornare alla copertina. La scelta vale durante la sessione anche per i brani successivi. Se un brano è senza clip, Oto mostra la copertina e riprende a mostrare i Canvas quando ne trova un altro. [Icona Film di Font Awesome Free 6.7.2](https://github.com/FortAwesome/Font-Awesome/blob/6.7.2/svgs/solid/film.svg)

**Impostazioni → In riproduzione → Canvas come sfondo** è attivo per impostazione predefinita. Il video riempie la schermata dietro la copertina e i controlli. Al cambio brano, il video uscente sfuma verso lo sfondo di Oto e quello successivo appare in dissolvenza quando è pronto. Il pulsante sulla copertina continua a controllare la visualizzazione del video.

**Gradiente scuro sotto i comandi**, nella stessa sezione, aggiunge una sfumatura dietro i pulsanti e la barra di avanzamento quando il video Canvas è visibile. L’opzione è disattivata per impostazione predefinita e funziona sia con il video a schermo intero sia nella copertina.

Funziona anche con i brani locali. In **Impostazioni → In riproduzione → Configura Canvas → Scegli clip** puoi associare un MP4 al brano tramite il selettore file di Android. La patch cerca anche un file `nome-del-brano.canvas.mp4` accanto al file audio quando Android concede accesso al percorso. Il video è muto, va in loop e segue lo stato di riproduzione e lo scorrimento della copertina.

Aura Music è selezionato per impostazione predefinita. Il servizio cerca il video usando titolo, artista, album e durata, oppure l’ID Spotify se hai associato un link. Oto dà precedenza alle clip locali e usa una cache temporanea per i Canvas scaricati. In **Configura Canvas** puoi scegliere **Solo clip locali** o impostare un provider HTTPS personalizzato. [Aura Music Canvas Server](https://github.com/TeamAuraMusic/AuraMusicCanvasServer)

Per interrogare Spotify direttamente, scegli **Configura Canvas → Fonte dei Canvas → Spotify**. Inserisci l’access token e il client token del Web Player nei campi dedicati. Oto li cifra sul dispositivo con Android Keystore e li invia solo a Spotify. Quando scadono, sostituiscili in **Configura token Spotify**. L’associazione manuale usa la traccia esatta, altrimenti Oto cerca il brano per titolo, artista e durata. [Implementazione di riferimento](https://github.com/MorpheApp/morphe-patches/tree/v2.6.0/extensions/music/src/main/java/app/morphe/extension/music/patches/animatedartwork)

In **Fonte dei Canvas** puoi scegliere anche **Solo clip locali** o **Provider HTTPS personalizzato**. Se selezioni il provider personalizzato, usa **Indirizzo del provider** per configurarlo. Il provider riceve `trackId`, risolto tramite il link Spotify del brano o MusicBrainz, e deve restituire `data.canvasesList` con un `trackUri` corrispondente e un `canvasUrl` HTTPS su `canvaz.scdn.co` o `canvaz-ak.scdn.co`. [Riferimento dello schema Canvas](https://github.com/Paxsenix0/Spotify-Canvas-API/blob/main/README.md)

Per la prova, apri **In riproduzione** su un brano con Canvas, ad esempio *Kill Bill* di SZA, e tocca l’icona della pellicola. Controlla pausa, ripresa, passaggio a un brano senza Canvas e ritorno a uno che ce l’ha. Associa un MP4 a un brano per verificare la precedenza della clip locale.

## Personalizzazione tema Glow

In **Impostazioni → In riproduzione → Personalizzazione tema Glow**, **Barra di avanzamento ondulata** anima solo il tratto a sinistra dell’indicatore durante la riproduzione. Le onde crescono gradualmente quando il brano parte e si appiattiscono quando lo metti in pausa. Il tratto a destra resta dritto. L’opzione è attiva dopo il primo avvio della versione 1.1.1 e puoi disattivarla in qualsiasi momento. **Icone arrotondate** aggiorna Precedente, Successivo, Shuffle, Ripeti e Preferiti. Entrambe le opzioni si applicano al tema Glow.

Lo scorrimento delle copertine segue il brano selezionato anche durante salti ravvicinati con **Precedente** e **Successivo**.

Le icone Shuffle, Repeat e Heart usano i tracciati SVG originali di Font Awesome Free 6.7.2. Precedente e Successivo usano i tracciati originali Font Awesome Free del simbolo Step Backward, con riflessione orizzontale per Successivo. Le icone sono distribuite secondo CC BY 4.0. Fonte e attribuzione sono indicate qui: [Font Awesome Free](https://github.com/FortAwesome/Font-Awesome).

## Barra di navigazione fluttuante

Apri **Impostazioni → Temi e colori → Barra di navigazione e player**, sotto **Palette personalizzata**. Il selettore **Layout** salva la scelta sul dispositivo.

- **Barra fluttuante** è il layout predefinito della patch, con le icone racchiuse nella pillola e il player ridotto di Oto.
- **Material 3 Expressive** ripristina la barra e il player ridotto originali di Oto.
- **Barra e player fluttuanti** aggiunge una seconda pillola sopra la barra per i controlli del player ridotto, con la copertina circolare.

**Glow del mini player** anima due sfumature ricavate dalla copertina del brano attivo. I colori cambiano con una dissolvenza tra un brano e l’altro. Nel layout **Barra fluttuante**, il glow si estende dietro la barra di navigazione. Il mini player torna al suo sfondo quando il brano è senza copertina.

**Vetro satinato della barra**, subito sotto il glow, aggiunge una grana fine alla barra fluttuante. Su Android 12 e successivi sfoca il contenuto dietro la pillola. Nel layout **Barra fluttuante**, la sfocatura include anche il mini player di Oto, fin dall’apertura dell’app. Sulle versioni precedenti la barra usa la grana e la trasparenza.

Apri la schermata principale e passa fra le schede inferiori. La pillola usa le icone del menu nativo e mette in risalto la scheda attiva con una capsula neutra. Il tocco e la pressione prolungata illuminano una capsula delle stesse dimensioni e forma dell’indicatore della scheda attiva. TalkBack continua a leggere i nomi delle schede. Prova il tema chiaro e scuro, la navigazione a gesti e a tre pulsanti, quindi espandi e richiudi il player per verificare la transizione.

## Copertine per Collegamento al telefono

Avvia su Android un brano locale con copertina e apri il lettore di **Collegamento al telefono** su Windows. Passa a un brano di un altro album e a uno senza copertina per verificare aggiornamento e cancellazione dell’immagine. La patch usa in `ART` e `DISPLAY_ICON` la stessa copertina che Oto pubblica in `ALBUM_ART`, alla risoluzione scelta dall’app. La copertina completa anche l’icona grande della notifica quando è vuota e corrisponde al brano attivo. [Android MediaMetadata](https://developer.android.com/reference/android/media/MediaMetadata)

## Brani mancanti negli album

Apri **Album** e seleziona un album locale con alcuni brani già indicizzati. La patch legge la tracklist dalla risposta `album.getInfo` che Oto richiede già per le informazioni dell’album. Se la risposta non fornisce la tracklist, cerca la pubblicazione su MusicBrainz, che Oto usa per i tag. In **Impostazioni → Immagini** tieni attivo **Scarica automaticamente i metadati**. La patch funziona indipendentemente da **Scrobbling Last.fm**. [API Last.fm](https://www.last.fm/it/api/show/album.getInfo) · [API MusicBrainz](https://musicbrainz.org/doc/MusicBrainz_API)

Per provare, tieni il primo e l’ultimo brano sotto il nome dell’album. Tieni un brano intermedio sotto il nome della pubblicazione come singolo, con titolo e artista corrispondenti. Lascia un altro brano intermedio assente. Nella scheda dell’album il singolo deve essere riproducibile nella sua posizione e la traccia assente deve apparire in grigio con **Non disponibile**. **Riproduci** e **Casuale** includono il singolo e saltano le righe grigie. Il matching normalizza maiuscole, spazi e Unicode. In caso di più file con gli stessi crediti, preferisce la durata più vicina a quella di catalogo.

Le righe grigie usano il layout nativo dei brani. La prima ricerca parte appena si apre l’album. La patch riconosce le variazioni nel separatore dei crediti, per esempio una virgola al posto di «feat.». Per i brani già dentro l’album può usare anche titolo, disco e posizione quando il file omette un ospite. Dopo il primo caricamento, Oto Music Patch può riaprire la tracklist anche offline e dopo il riavvio. La cache conserva fino a 64 album per 30 giorni.

In **Impostazioni → Immagini → Apri brani non disponibili** scegli **Chiedi ogni volta**, **Spotify**, **Deezer**, **Qobuz**, **TIDAL** o **SpotiFLAC**. Un tocco su una riga grigia cerca titolo e artista nel servizio scelto. Oto prova ad aprire l’app del servizio e usa il link web se l’app non gestisce la ricerca. Per SpotiFLAC o Mornye, apre l’app installata e copia il testo da incollare nella barra di ricerca.

## Coda prioritaria

Tocca un brano nella scheda **Brani** della raccolta locale. Il brano scelto parte in **Coda** e gli altri appaiono in **Riproduzione automatica**. I brani con almeno un tag di genere in comune precedono gli altri. I due gruppi sono mescolati e un brano senza genere avvia una sequenza interamente casuale. Quando il brano finisce, Oto riproduce prima le aggiunte manuali eventualmente in attesa. Quando queste si esauriscono, il primo brano automatico passa in **Coda** appena inizia a suonare.

Il punto di inserimento usa le occorrenze di `QueueSong`. L’ordine effettivo è rappresentato nella timeline nativa di Oto, condivisa da schermata coda, servizio e comandi di sistema. La timeline contiene lo storico, la coda manuale e il seguito mescolato. Il cursore nativo e le occorrenze consumate determinano cosa è ancora in attesa. Il servizio identifica il brano precaricato e ricontrolla la scelta al passaggio, compresi MediaPlayer, gapless FFmpeg e crossfade. Le aggiunte non consumano il brano casuale precaricato.

Aprendo il pannello durante la sessione prioritaria, la lista parte dalla sezione **Coda**. I brani già riprodotti restano nella stessa sezione anche quando si torna a un brano precedente. Il confine viene salvato con la coda e si azzera quando riparte la sequenza casuale. Il pulsante di Oto per raggiungere il brano corrente continua a portare alla riga attiva. Le intestazioni **Coda** e **Riproduzione automatica** usano entrambe Roboto Flex a 26 sp, con un separatore di 1 dp sotto ciascuna. Il layout nasconde il titolo centrato **In coda** e conserva la maniglia.

Toccare un brano in **Riproduzione automatica** lo fa partire subito e sposta in **Coda** il brano scelto e tutti quelli che lo precedevano nella stessa sezione, nell’ordine della lista. Le aggiunte manuali in attesa mantengono la precedenza per il prossimo passaggio. Per spostare soltanto il brano scelto, disattiva **Accoda anche i brani precedenti** in **Impostazioni → Riproduzione → Audio → Riproduzione automatica**.

Le maniglie di Oto riordinano tutti i brani di **Coda**, compreso quello in riproduzione. Nel seguito automatico si possono riordinare i brani all’interno di **Riproduzione automatica**. Se il brano corrente viene trascinato, la riproduzione continua sulla stessa occorrenza. I brani manuali ancora in attesa mantengono la precedenza anche se il riordino li colloca sopra la riga attiva.

Il percorso **Precedente** usa lo storico di Oto. **Ripeti tutto** torna all’inizio della sequenza mescolata senza rimettere in attesa le aggiunte già riprodotte. La ripetizione del singolo brano conserva il percorso automatico di Oto. Le due liste usate dalla persistenza nativa conservano il tipo di occorrenza. Le code già salvate nella forma originale sono leggibili dalla patch. Disattivare la modalità casuale in Oto chiude la sessione prioritaria corrente.

## Gesti per la coda

Scorri un brano **verso sinistra** per accodarlo. Dalla raccolta o dalla ricerca, scorri **verso destra** per aprire il selettore delle playlist. All’interno di una playlist modificabile, lo swipe verso destra rimuove la riga da quella playlist. Se un brano compare più volte, viene rimossa solo l’occorrenza su cui hai fatto il gesto.

Mentre trascini, il feedback usa icone native di Oto su uno sfondo blu per la coda, verde per aggiungere a una playlist e rosso per rimuovere. Puoi annullare tornando verso il punto di partenza prima di rilasciare. I gesti sono selezionabili indipendentemente da **Coda prioritaria**.

## Last.fm

Apri **Impostazioni → Riproduzione → Audio → Last.fm**. La chiave API e il segreto integrati provengono dalla patch Last.fm di Morphe v2.6.0. **Configura API Last.fm** permette di usare credenziali personali. Seleziona **Collega account**, inserisci e-mail o nome utente e password e tocca **Accedi**. Lo **Scrobbling** si attiva al primo collegamento dell’account. L’accesso diretto usa `auth.getMobileSession` via HTTPS e salva il nome utente restituito da Last.fm. La password resta in memoria durante la richiesta. La chiave, il segreto e la sessione locale sono cifrati con Android Keystore. Se scolleghi l’account, le credenziali API restano disponibili per il prossimo accesso. [Accesso mobile Last.fm](https://www.last.fm/api/show/auth.getMobileSession) · [Creazione account API](https://www.last.fm/api/account/create)

Il pulsante **Browser** offre il collegamento con `auth.getToken`, autorizzazione nel browser e `auth.getSession`. Il token di autorizzazione resta in memoria durante il collegamento. [Autenticazione Last.fm](https://www.last.fm/pt/api/authspec)

Con una chiave API abilitata a leggere le classifiche, **Statistiche** mostra il badge **Dati da Last.fm**, il totale degli scrobble e i cinque brani, artisti e album più ascoltati negli ultimi 7 giorni, nell’ultimo mese o dall’inizio. Il totale si riferisce a tutto il profilo. Se Last.fm risponde che la chiave richiede Pro, puoi aprire la libreria del profilo nel browser o mostrare le statistiche locali di Oto senza scollegare l’account. Per gli errori temporanei puoi riprovare dalla schermata. [Totale profilo](https://www.last.fm/api/show/user.getInfo) · [Brani](https://www.last.fm/api/show/user.getTopTracks) · [Artisti](https://www.last.fm/api/show/user.getTopArtists) · [Album](https://www.last.fm/api/show/user.getTopAlbums)

**Aggiorna lo stato «In ascolto»** è attivo per impostazione predefinita e mostra subito il brano sul profilo Last.fm. Lo **Scrobbling** registra l’ascolto nella cronologia dopo la soglia prevista. Le soglie rispettano il minimo richiesto da Last.fm. Puoi sincronizzare i preferiti, attivare la pulizia dei metadati, applicare una regex, estrarre artista e titolo dal titolo del brano e cercare l’album mancante su Last.fm. [Specifiche di scrobbling](https://www.last.fm/es/api/scrobbling) · [Brano in riproduzione](https://www.last.fm/pt/api/show/track.updateNowPlaying) · [Informazioni sul brano](https://www.last.fm/it/api/show/track.getInfo)

La coda persistente conserva i brani qualificati nell’ordine di arrivo e li associa all’account e alla sua chiave API. Gli errori temporanei sono ritentati in background. Scollegare o sospendere lo scrobbling sospende gli invii. Gli elementi in attesa riprendono con lo stesso account, la stessa chiave API e lo scrobbling attivo. [Specifiche di scrobbling](https://www.last.fm/es/api/scrobbling) · [track.scrobble](https://www.last.fm/ja/api/show/track.scrobble)

Le opzioni di Last.fm sono state confrontate con la patch Scrobbling per YouTube Music nel bundle ufficiale Morphe Patches 2.5.0. L’implementazione usa codice proprio e credenziali configurate dall’utente. La licenza e l’attribuzione del template sono in [LICENSE](LICENSE) e [NOTICE](NOTICE). [Patch Scrobbling di Morphe per YouTube Music](https://github.com/MorpheApp/morphe-patches/pull/1856/files)

## Verifica

| Controllo | Risultato |
| --- | --- |
| Identità input | SHA-256 APKM `bb01ef8ee44ed3ff77036a1c819c23315331c25f8827076f2f27b8ac8ef6e25e`. SHA-256 del base APK `0afb5611ab5fcb10513f34d0691b6f636d57110b998d59e38f7dc32f7fb82cd1`. |
| Analisi input | Manifest, tabella risorse, `classes.dex` e `classes2.dex` ispezionati fuori dal progetto. I fingerprint verificano descrittori, riferimenti e cardinalità dei punti di inserimento. |
| Test automatizzati | 280 controlli JVM. Coprono l’ordine della coda, gli identificatori delle pagine del player e dei brani YouTube Music, la selezione dei brani mancanti, i link Spotify, le fonti dei testi, le copertine, il riuso e le informazioni delle sorgenti audio e i valori predefiniti Last.fm. Un server finto verifica accesso, scrobbling, classifiche per periodo e risposte Last.fm, incluso il codice 33. |
| Applicazione APKM | Morphe e Android SDK hanno verificato il bundle con tutte e dodici le patch sulla copia con package separato. Rapporti JSON e log in `$work`. |
| Dispositivo | La copia con package separato è stata installata e avviata su Android. Sul Galaxy sono stati verificati i gesti per la coda e per le playlist, la copertina nel player YouTube Music, oltre un minuto di streaming a velocità normale e la ripresa dopo un salto di posizione. |
| Account Last.fm reale | Il collegamento e la visualizzazione delle statistiche con un account reale restano da verificare su Android. |

Sulla copia Android verifica l’avvio e ripeti questi scenari con file locali.

1. Inizia con A in riproduzione e B, C, D fra le canzoni successive. Aggiungi X e Y. Verifica A → X → Y → B → C → D. Aggiungi Z mentre suona Y e verifica che preceda B.
2. Ripeti dopo il precaricamento di B, con gapless e crossfade disattivati e poi nelle rispettive configurazioni attive. Prova il riordino, la rimozione, «Riproduci dopo», due pressioni di «Successivo», «Precedente», le modalità di ripetizione, i duplicati, la fine della sequenza e il ripristino dopo riavvio.
3. Collega l’account Last.fm su Android. Prova una traccia breve, una traccia con pause e seek e due ascolti della stessa traccia. Riproduci oltre soglia senza rete, riavvia Oto e riconnetti la rete. Verifica attività e timestamp nell’account configurato.
4. Apri **Statistiche** con Last.fm collegato. Verifica il badge e confronta le tre classifiche con il profilo nei periodi selezionati. Scollega l’account e riapri **Statistiche** per verificare il ritorno ai dati locali. Ricollega l’account usando le credenziali API già salvate.
5. Nella scheda **Brani**, seleziona un brano con genere noto. Verifica che occupi da solo **Coda** e che i brani con un genere in comune vengano prima del resto in **Riproduzione automatica**. Lascia terminare il brano e verifica che solo il primo brano automatico passi in **Coda** e inizi a suonare.
