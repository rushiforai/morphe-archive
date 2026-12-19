# Patches

> Generated from `patches-list.json` — **v1.55.0** (`main`) · **60 patches** across **10 apps** · back to [README](README.md)

---

## Diaro (com.pixelcrater.Diaro)

**Supported versions:** `4.30.1`

| Patch | Details |
|---|---|
| **Material You colors** | Diaro usa i colori del tuo sfondo (Material You, Android 12+) per l'interfaccia e l'accento, al posto di quelli scelti nelle impostazioni. Funziona anche con l'installazione montata (root).<br><sub>Options: Colora anche sfondi e testi</sub> |

---

## Euthopiar (com.euthopiar)

**Supported versions:** `1.8.1` `1.8.0`

| Patch | Details |
|---|---|
| **Custom branding** | Cambia il nome e l'icona dell'app. Non funziona con le installazioni montate (root): usa l'installazione normale.<br><sub>Options: App name, Icona (immagine), Colore di sfondo icona, +1 more</sub> |
| **Custom intro** | Sostituisce l'animazione di avvio con l'intro animata SF. |

---

## Friend Shoulder (com.twocatsapp.ombroamigo)

**Supported versions:** `2.5.0`

| Patch | Details |
|---|---|
| **Material You colors** | Friend Shoulder (Ombro Amigo) usa i colori del tuo sfondo (Material You, Android 12+) al posto del verde acqua del tema predefinito. Gli altri temi dell'app restano sceglibili. Funziona anche con l'installazione montata (root).<br><sub>Options: Colora tutto (anche bianco e nero)</sub> |

---

## Google (com.google.android.googlequicksearchbox)

**Supported versions:** `17.80.14.sa.arm64`

| Patch | Details |
|---|---|
| **Material You colors** | Gemini (e le altre schermate dell'app Google fatte in Compose) usa i colori del tuo sfondo (Material You, Android 12+) al posto del blu. Funziona anche con l'installazione montata (root).<br><sub>Options: Colora tutto (anche bianco e nero)</sub> |

---

## Google Play Store (com.android.vending)

| Patch | Details |
|---|---|
| **Material You colors** | Il Play Store usa i colori del tuo sfondo (Material You, Android 12+) al posto del verde e del blu. Funziona anche con l'installazione montata (root).<br><sub>Options: Colora tutto (anche bianco e nero)</sub> |

---

## MiXplorer (com.mixplorer)

**Supported versions:** `6.71.14`

| Patch | Details |
|---|---|
| **Material You colors** | MiXplorer usa i colori del tuo sfondo (Material You, Android 12+) al posto di quelli del tema, mantenendo chiari e scuri come sono. Funziona anche con l'installazione montata (root).<br><sub>Options: Colora tutto (anche bianco e nero)</sub> |

---

## Pixel Camera (com.google.android.GoogleCamera)

**Supported versions:** `11.3.038.1025013078.20`

| Patch | Details |
|---|---|
| **AI enhance** | Dopo HDR+ passa la foto a una rete neurale (Real-ESRGAN compatta, BSD-3) sulla GPU, che toglie il rumore residuo e rende più netti i bordi (sulla NPU Hexagon, o GPU/CPU se la NPU non va); poi la mescola con l'originale e sovrascrive la foto. Con lo zoom digitale da 3x in su ricostruisce i dettagli del ritaglio (zoom AI). Allunga l'elaborazione di qualche secondo (l'anello di "Processing animation" aspetta anche l'AI). Le foto migliorate perdono Ultra HDR e Motion Photo. Serve l'installazione normale.<br><sub>Options: Forza del miglioramento AI, Acceleratore AI</sub> |
| **AI frame alignment (Almond)** | Attiva Almond, l'allineamento AI dei fotogrammi di HDR+, con il modello per CPU/GPU invece di quello per la TPU dei Pixel. Aiuta a unire più fotogrammi quando c'è movimento (più dettaglio, meno fantasmi). È l'unica fase AI di Google per le foto che non richiede la TPU. Può allungare l'elaborazione. |
| **Allow OpenCL library** | Dichiara nel manifest la libreria OpenCL del telefono (libOpenCL.so, GPU Adreno), così Android la rende visibile alla fotocamera e HDR+ può usare la GPU: elaborazione delle foto più veloce. |
| **Allow unknown devices** | Fa avviare HDR+ anche sui telefoni non Pixel: quando non trova il profilo di tuning del telefono, la libreria usa un profilo generico invece di fermarsi (come nelle build interne ENG di Google). Risolve il crash all'avvio "Gcam.g() on a null object reference" / "Unknown device code". |
| **CPU-only HDR+** | Fa elaborare HDR+ sulla CPU invece che sui chip Google (TPU/GXP), assenti sugli altri telefoni. Con l'opzione "Fasi AI" spenta disattiva anche le fasi AI (foto più semplici ma più stabili).<br><sub>Options: Fasi AI (sperimentale)</sub> |
| **Device white balance** | Usa per le foto HDR+ il bilanciamento del bianco calcolato dal telefono (lo stesso della fotocamera OnePlus) invece di quello del tuning generico, che rende le foto troppo calde/gialle.<br><sub>Options: Correzione verso il neutro</sub> |
| **Exposure diagnostics** | Diagnostica: scrive nel log (tag EuthopiarFrame) i dati di esposizione che HDR+ riceve per ogni fotogramma (tempo di esposizione, guadagni, sensore). Serve a capire perché l'esposizione esce sbagliata. |
| **Fix RAW buffers** | La Pixel Camera chiede i fotogrammi RAW del sensore anche come texture GPU, combinazione che il telefono rifiuta ("Failed to allocate ... format 37"): HDR+ non riceve fotogrammi e la foto non viene salvata. Questa patch toglie l'uso GPU solo dai buffer RAW. |
| **Force CPU frame merge** | Unisce i fotogrammi di HDR+ sulla CPU. Sui telefoni Qualcomm la fusione su GPU fallisce e HDR+ usa un solo fotogramma, con foto impastate e senza dettagli. Modifica libgcastartup.so (solo arm64): serve l'installazione normale, non montata. |
| **Frame quality crash fix** | Evita il crash a 5x (libsmartcapture_native, thread frame-qual): i fotogrammi con il piano colore vuoto non vengono più passati al modulo Google che valuta i fotogrammi. |
| **ISP develop** | Sviluppa il RAW fuso da HDR+ sul chip d'immagine Snapdragon (Spectra ISP, servizio offline Qualcomm) con la taratura OnePlus, invece che con lo sviluppo di HDR+. Si accende da SF patches ("Sviluppo sul chip d'immagine"); serve il root. Per ora solo foto 1x a piena risoluzione. |
| **Interface size** | Rimpicciolisce l'interfaccia della fotocamera (pulsanti, testi, cursori) se sembra troppo grande sul tuo schermo. Cambia solo la fotocamera, non il resto del telefono.<br><sub>Options: Dimensione interfaccia</sub> |
| **OnePlus zoom ratio** | Prepara lo "zoom come OnePlus": tutte le impostazioni delle richieste di scatto passano da un controllo che, se l'opzione è accesa in SF patches, trasforma il ritaglio dello zoom in zoom ratio (come fa l'app OnePlus), così il driver sceglie l'obiettivo e ritaglia la tele correttamente. Spenta di default: senza l'opzione attiva non cambia niente. |
| **OpenCL diagnostics** | Diagnostica: all'avvio prova a caricare OpenCL e scrive nel log (tag EuthopiarOpenCL) il motivo esatto se il telefono lo rifiuta. Se il caricamento riesce, la libreria resta disponibile per HDR+. |
| **OpenCL fallback** | Carica OpenCL (GPU Adreno) quando la fotocamera lo usa prima di averlo inizializzato, così l'elaborazione può usare la GPU. Se OpenCL non è proprio disponibile, la fotocamera continua senza invece di chiudersi (SIGSEGV a indirizzo 0). Modifica libgcastartup.so (solo arm64). Richiede l'installazione normale, non montata. |
| **Physical camera colors** | HDR+ usa i dati di colore veri dell'obiettivo che scatta (principale, grandangolo o tele) invece di quelli generici della camera logica 0: matrice colore, ordine dei filtri, livelli. Toglie la dominante giallo-verde e il rosso/blu invertito della tele. Si spegne da SF patches. |
| **Processing animation** | Toccando l'anteprima mentre la foto è ancora in elaborazione (HDR+ o AI), apre la foto in stile Google Foto con un luccichio e la scritta "Elaborazione…"; quando è pronta compare la versione finale con una dissolvenza. Sostituisce il toast "Elaborazione in corso". Richiede l'APK già patchato con le patch Pixel Camera di Akshayykadam. |
| **SF patches settings** | Aggiunge la schermata "SF patches" (icona nel cassetto delle app) per accendere, spegnere e regolare le patch Euthopiar senza ripatchare: AI, forza, acceleratore, zoom AI, bianco, ritaglio della tele, animazione. Si può comandare anche da shell con am start e degli extra (vedi la descrizione nel codice). |
| **Skip ARM GPU import** | Con OpenCL attivo, HDR+ prova a passare i fotogrammi alla GPU con una funzione che esiste solo sulle GPU dei Pixel (clImportMemoryARM) e si chiude (crash in MergeThread). Questa patch la salta: l'unione dei fotogrammi torna sulla CPU, il resto può usare la GPU. Modifica libgcastartup.so (solo arm64). |
| **Skip Aion check** | Evita la chiusura all'avvio "aion_context ... Check failed: valid_" sui telefoni non Pixel: senza la libreria dei buffer dei Pixel (lib_aion_buffer.so) la fotocamera continua invece di fermarsi. Modifica libgcastartup.so (solo arm64). |
| **Skip missing Pixel request keys** | Le impostazioni fotocamera riservate ai Pixel che la Pixel Camera invia nelle richieste (stabilizzazione, AWB manuale, modalità speciali...) sugli altri telefoni non esistono: invece di chiudersi con "Failed to start OneCamera" (mirino nero) l'app le salta. |
| **Snapdragon session mode** | Permette di aprire la fotocamera nella modalità del driver Snapdragon usata dall'app OnePlus (0x8001, modalità foto), dall'interruttore "Sessione come OnePlus" in SF patches. Spento di default. |
| **Tolerate missing Pixel camera keys** | Le impostazioni fotocamera riservate ai Pixel ("experimental keys", es. bilanciamento del bianco manuale) sugli altri telefoni non esistono e restano vuote: invece di chiudersi con "Failed to start OneCamera" l'app le considera semplicemente non disponibili. |
| **Use logical camera results** | Il OnePlus riporta i risultati degli scatti con l'ID della fotocamera logica (0) invece di quello dell'obiettivo fisico usato. La fotocamera usa i dati dell'obiettivo che sta scattando (o, se non è indicato, quello principale), così HDR+ riceve i dati di calibrazione di un obiettivo vero e può elaborare e salvare le foto. |

---

## Pixel Camera (clone) (com.google.android.GoogleCameraEng)

**Supported versions:** `11.3.038.1025013078.20`

| Patch | Details |
|---|---|
| **AI enhance** | Dopo HDR+ passa la foto a una rete neurale (Real-ESRGAN compatta, BSD-3) sulla GPU, che toglie il rumore residuo e rende più netti i bordi (sulla NPU Hexagon, o GPU/CPU se la NPU non va); poi la mescola con l'originale e sovrascrive la foto. Con lo zoom digitale da 3x in su ricostruisce i dettagli del ritaglio (zoom AI). Allunga l'elaborazione di qualche secondo (l'anello di "Processing animation" aspetta anche l'AI). Le foto migliorate perdono Ultra HDR e Motion Photo. Serve l'installazione normale.<br><sub>Options: Forza del miglioramento AI, Acceleratore AI</sub> |
| **AI frame alignment (Almond)** | Attiva Almond, l'allineamento AI dei fotogrammi di HDR+, con il modello per CPU/GPU invece di quello per la TPU dei Pixel. Aiuta a unire più fotogrammi quando c'è movimento (più dettaglio, meno fantasmi). È l'unica fase AI di Google per le foto che non richiede la TPU. Può allungare l'elaborazione. |
| **Allow OpenCL library** | Dichiara nel manifest la libreria OpenCL del telefono (libOpenCL.so, GPU Adreno), così Android la rende visibile alla fotocamera e HDR+ può usare la GPU: elaborazione delle foto più veloce. |
| **Allow unknown devices** | Fa avviare HDR+ anche sui telefoni non Pixel: quando non trova il profilo di tuning del telefono, la libreria usa un profilo generico invece di fermarsi (come nelle build interne ENG di Google). Risolve il crash all'avvio "Gcam.g() on a null object reference" / "Unknown device code". |
| **CPU-only HDR+** | Fa elaborare HDR+ sulla CPU invece che sui chip Google (TPU/GXP), assenti sugli altri telefoni. Con l'opzione "Fasi AI" spenta disattiva anche le fasi AI (foto più semplici ma più stabili).<br><sub>Options: Fasi AI (sperimentale)</sub> |
| **Device white balance** | Usa per le foto HDR+ il bilanciamento del bianco calcolato dal telefono (lo stesso della fotocamera OnePlus) invece di quello del tuning generico, che rende le foto troppo calde/gialle.<br><sub>Options: Correzione verso il neutro</sub> |
| **Exposure diagnostics** | Diagnostica: scrive nel log (tag EuthopiarFrame) i dati di esposizione che HDR+ riceve per ogni fotogramma (tempo di esposizione, guadagni, sensore). Serve a capire perché l'esposizione esce sbagliata. |
| **Fix RAW buffers** | La Pixel Camera chiede i fotogrammi RAW del sensore anche come texture GPU, combinazione che il telefono rifiuta ("Failed to allocate ... format 37"): HDR+ non riceve fotogrammi e la foto non viene salvata. Questa patch toglie l'uso GPU solo dai buffer RAW. |
| **Force CPU frame merge** | Unisce i fotogrammi di HDR+ sulla CPU. Sui telefoni Qualcomm la fusione su GPU fallisce e HDR+ usa un solo fotogramma, con foto impastate e senza dettagli. Modifica libgcastartup.so (solo arm64): serve l'installazione normale, non montata. |
| **Frame quality crash fix** | Evita il crash a 5x (libsmartcapture_native, thread frame-qual): i fotogrammi con il piano colore vuoto non vengono più passati al modulo Google che valuta i fotogrammi. |
| **ISP develop** | Sviluppa il RAW fuso da HDR+ sul chip d'immagine Snapdragon (Spectra ISP, servizio offline Qualcomm) con la taratura OnePlus, invece che con lo sviluppo di HDR+. Si accende da SF patches ("Sviluppo sul chip d'immagine"); serve il root. Per ora solo foto 1x a piena risoluzione. |
| **Interface size** | Rimpicciolisce l'interfaccia della fotocamera (pulsanti, testi, cursori) se sembra troppo grande sul tuo schermo. Cambia solo la fotocamera, non il resto del telefono.<br><sub>Options: Dimensione interfaccia</sub> |
| **OnePlus zoom ratio** | Prepara lo "zoom come OnePlus": tutte le impostazioni delle richieste di scatto passano da un controllo che, se l'opzione è accesa in SF patches, trasforma il ritaglio dello zoom in zoom ratio (come fa l'app OnePlus), così il driver sceglie l'obiettivo e ritaglia la tele correttamente. Spenta di default: senza l'opzione attiva non cambia niente. |
| **OpenCL diagnostics** | Diagnostica: all'avvio prova a caricare OpenCL e scrive nel log (tag EuthopiarOpenCL) il motivo esatto se il telefono lo rifiuta. Se il caricamento riesce, la libreria resta disponibile per HDR+. |
| **OpenCL fallback** | Carica OpenCL (GPU Adreno) quando la fotocamera lo usa prima di averlo inizializzato, così l'elaborazione può usare la GPU. Se OpenCL non è proprio disponibile, la fotocamera continua senza invece di chiudersi (SIGSEGV a indirizzo 0). Modifica libgcastartup.so (solo arm64). Richiede l'installazione normale, non montata. |
| **Physical camera colors** | HDR+ usa i dati di colore veri dell'obiettivo che scatta (principale, grandangolo o tele) invece di quelli generici della camera logica 0: matrice colore, ordine dei filtri, livelli. Toglie la dominante giallo-verde e il rosso/blu invertito della tele. Si spegne da SF patches. |
| **Processing animation** | Toccando l'anteprima mentre la foto è ancora in elaborazione (HDR+ o AI), apre la foto in stile Google Foto con un luccichio e la scritta "Elaborazione…"; quando è pronta compare la versione finale con una dissolvenza. Sostituisce il toast "Elaborazione in corso". Richiede l'APK già patchato con le patch Pixel Camera di Akshayykadam. |
| **SF patches settings** | Aggiunge la schermata "SF patches" (icona nel cassetto delle app) per accendere, spegnere e regolare le patch Euthopiar senza ripatchare: AI, forza, acceleratore, zoom AI, bianco, ritaglio della tele, animazione. Si può comandare anche da shell con am start e degli extra (vedi la descrizione nel codice). |
| **Skip ARM GPU import** | Con OpenCL attivo, HDR+ prova a passare i fotogrammi alla GPU con una funzione che esiste solo sulle GPU dei Pixel (clImportMemoryARM) e si chiude (crash in MergeThread). Questa patch la salta: l'unione dei fotogrammi torna sulla CPU, il resto può usare la GPU. Modifica libgcastartup.so (solo arm64). |
| **Skip Aion check** | Evita la chiusura all'avvio "aion_context ... Check failed: valid_" sui telefoni non Pixel: senza la libreria dei buffer dei Pixel (lib_aion_buffer.so) la fotocamera continua invece di fermarsi. Modifica libgcastartup.so (solo arm64). |
| **Skip missing Pixel request keys** | Le impostazioni fotocamera riservate ai Pixel che la Pixel Camera invia nelle richieste (stabilizzazione, AWB manuale, modalità speciali...) sugli altri telefoni non esistono: invece di chiudersi con "Failed to start OneCamera" (mirino nero) l'app le salta. |
| **Snapdragon session mode** | Permette di aprire la fotocamera nella modalità del driver Snapdragon usata dall'app OnePlus (0x8001, modalità foto), dall'interruttore "Sessione come OnePlus" in SF patches. Spento di default. |
| **Tolerate missing Pixel camera keys** | Le impostazioni fotocamera riservate ai Pixel ("experimental keys", es. bilanciamento del bianco manuale) sugli altri telefoni non esistono e restano vuote: invece di chiudersi con "Failed to start OneCamera" l'app le considera semplicemente non disponibili. |
| **Use logical camera results** | Il OnePlus riporta i risultati degli scatti con l'ID della fotocamera logica (0) invece di quello dell'obiettivo fisico usato. La fotocamera usa i dati dell'obiettivo che sta scattando (o, se non è indicato, quello principale), così HDR+ riceve i dati di calibrazione di un obiettivo vero e può elaborare e salvare le foto. |

---

## Telegram (org.telegram.messenger)

**Supported versions:** `13.4.4`

| Patch | Details |
|---|---|
| **Material You colors** | Telegram usa i colori del tuo sfondo (Material You, Android 12+) al posto del blu e dei colori del tema, mantenendo chiari e scuri come sono, anche nelle chat con un tema. Funziona anche con l'installazione montata (root).<br><sub>Options: Colora tutto (anche bianco e nero)</sub> |

---

## WhatsApp (com.whatsapp)

| Patch | Details |
|---|---|
| **Large title** | Titolo grande in alto nella schermata Chat, come su iPhone ("Chats" al posto di "WhatsApp"). Funziona anche con l'installazione montata (root).<br><sub>Options: Dimensione titolo, Testo del titolo</sub> |
| **Material You colors** | Sostituisce il verde di WhatsApp con i colori del tuo sfondo (Material You, Android 12+) oppure con un colore a scelta. Funziona anche con l'installazione montata (root).<br><sub>Options: Material You, Colora tutto (anche bianco e nero), Colore personalizzato</sub> |
| **iOS header** | Barra in alto della schermata Chat come su iPhone: icone in alto, titolo grande sotto su una riga tutta sua, e il tasto "Nuova chat" diventa un "+" in alto. Funziona anche con l'installazione montata (root). |
| **iOS icons** | Icone della barra in alto in stile iPhone: fotocamera a linee sottili e tre puntini dentro un cerchio. Le icone prendono il colore del tema. Funziona anche con l'installazione montata (root). |

---
