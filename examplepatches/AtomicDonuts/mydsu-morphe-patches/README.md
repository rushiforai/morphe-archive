# MyDSU Offline QR Patch (for Morphe)

[![Latest Release](https://img.shields.io/github/v/release/AtomicDonuts/mydsu-morphe-patches?style=flat-square&color=E30613)](https://github.com/AtomicDonuts/mydsu-morphe-patches/releases)
[![License: GPLv3](https://img.shields.io/badge/License-GPLv3-blue.svg?style=flat-square)](LICENSE)
[![Android](https://img.shields.io/badge/Android-12L%2B%20(API%2032%2B)-3DDC84?style=flat-square&logo=android&logoColor=white)](https://play.google.com/store/apps/details?id=com.ristocloudgroup.mydsu)

Modulo patch indipendente compatibile con **Morphe Manager** / **Morphe Desktop** per l'app Android **MyDSU** (`com.ristocloudgroup.mydsu`).

Abilita istantaneamente (**0 ms offline**) la schermata `OfflinePage` con il QR code crittografico dinamico tramite la scorciatoia **"QR Mensa"** (e, opzionalmente, un'icona dedicata nel drawer), lasciando invariato l'avvio normale dell'app e intatti i binari nativi Flutter.

---

## 💡 Perché questa patch?

All'ingresso della mensa universitaria la copertura di rete è spesso assente o instabile. All'avvio, l'app MyDSU originale effettua una chiamata HTTP obbligatoria prima di mostrare l'interfaccia: se la rete è lenta o bloccata, l'app resta in caricamento indefinito impedendo di accedere al QR code, anche se quest'ultimo viene generato in locale senza bisogno di connessione.

Con questa patch:
- **Avvio normale (`MyDSU`)**: comportamento identico all'app originale.
- **Avvio rapido (`QR Mensa`)**: forza il fallback offline in **0 ms** e seleziona automaticamente l'accesso offline per aprire subito la schermata del QR code.

---

## 📱 Come applicare la patch da smartphone (Morphe Manager)

<a href="https://morphe.software/add-source?github=AtomicDonuts/mydsu-morphe-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

1. **Aggiungi la sorgente**: tocca il pulsante **Add to Morphe** qui sopra (oppure in **Morphe Manager → Sources → `+` → Remote** inserisci `github.com/AtomicDonuts/mydsu-morphe-patches`).
2. **Seleziona MyDSU**: in **Patcher → Select an app**, scegli **MyDSU** tra le app installate sul dispositivo (oppure seleziona manualmente l'APK).
3. **Configura e applica**: verifica che **"QR Mensa Offline Shortcut"** sia attiva. Nelle opzioni puoi abilitare *"Mostra anche icona nel Drawer"* per aggiungere un'icona separata nel launcher oltre alla scorciatoia statica. Tocca **Patch** e poi **Install**.
4. **Primo avvio**: apri normalmente **MyDSU** con connessione attiva e completa il login una sola volta per salvare in locale i dati di sessione.
5. **Uso quotidiano**: tieni premuta l'icona di **MyDSU** e tocca **"QR Mensa"** (puoi anche trascinarla sulla schermata Home come collegamento diretto).

> [!NOTE]
> Puoi scaricare il pacchetto `.mpp` anche dalla pagina [Releases](https://github.com/AtomicDonuts/mydsu-morphe-patches/releases) per usarlo con **Morphe Desktop**.

---

## 🩹 Patches list

<!-- PATCHES_START -->
> **[v1.0.0](https://github.com/AtomicDonuts/mydsu-morphe-patches/releases/tag/v1.0.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**1 patch** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**MyDSU**](PATCHES.md#mydsu-comristocloudgroupmydsu) | 1 | `2026.3.10` | [`com.ristocloudgroup.mydsu`](https://play.google.com/store/apps/details?id=com.ristocloudgroup.mydsu) |
<!-- PATCHES_END -->

---

## ⚙️ Come funziona tecnicamente

- **Nessuna modifica a `libapp.so` / `libflutter.so`**: lo snapshot Dart AOT e i binari nativi restano intatti.
- **Intercettazione POSIX/JVM prima di Flutter**: all'avvio tramite la scorciatoia `QR Mensa` (o l'icona dedicata nel drawer), [`MyDSUOfflineHelper`](extensions/extension/src/main/java/app/mydsu/extension/MyDSUOfflineHelper.java) imposta le variabili d'ambiente POSIX (`http_proxy`, `https_proxy`, `all_proxy`) e le proprietà JVM su `127.0.0.1:9999` prima dell'inizializzazione di Flutter, ripulendole invece all'avvio normale.
- **Transizione automatica in `OfflineState`**: la rete fallisce istantaneamente (`ECONNREFUSED` in `0 ms`) e [`AutoClickRunnable`](extensions/extension/src/main/java/app/mydsu/extension/AutoClickRunnable.java) conferma automaticamente la modalità offline, portando direttamente alla schermata del QR code.

---

## 🛠️ Compilazione locale

Requisiti: **Java 21** e **Android SDK** configurato (`ANDROID_HOME`).

```bash
./gradlew :patches:buildAndroid
```

Il file `.mpp` compilato verrà generato in `patches/build/libs/`.

---

## 🤖 Sviluppo

Questa repository e le relative patch sono state sviluppate interamente con **Gemini 4 Carbon**.

---

## ⚖️ Note Legali, Licenza ed Esonero di Responsabilità

- **Nessuna affiliazione:** progetto indipendente e non ufficiale, non affiliato né approvato da **RistoCloud S.r.l. / RistoCloud Group** (`com.ristocloudgroup.mydsu`), **DSU Toscana** o **Morphe**. Tutti i marchi citati appartengono ai rispettivi proprietari e sono usati a solo scopo descrittivo e di compatibilità.
- **Nessun binario proprietario:** questa repository contiene solo codice sorgente delle patch e non distribuisce APK o file proprietari dell'app originale.
- **Finalità e sicurezza:** realizzata a scopo educativo e di accessibilità/interoperabilità personale; non aggira l'autenticazione, non altera i meccanismi crittografici del QR code e richiede un account legittimamente autenticato.
- **Esclusione di garanzia ("AS IS"):** il software è fornito così com'è, senza alcuna garanzia; l'utente si assume ogni responsabilità derivante dall'uso dell'app modificata.
- **Licenza:** codice rilasciato sotto **GNU GPLv3** ([`LICENSE`](LICENSE)). I riferimenti a Morphe rispettano il file [`NOTICE`](NOTICE).
