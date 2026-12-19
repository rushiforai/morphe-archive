# Maps EV — Morphe patches for Google Maps

Morphe patch bundle that adds EV-aware navigation to Google Maps for drivers whose car is not natively connected to Maps (developed and tested with a Jeep Avenger EV).

> **Unofficial project.** Not affiliated with, endorsed by or sponsored by Google, Stellantis or Jeep. "Google Maps" and "Android Auto" are trademarks of Google LLC. This repository contains **only patch source code**: no Google APKs, no Google code, no personal data.

[Italiano più sotto ↓](#italiano)

## What it does

- **Battery on arrival** — shows the estimated state of charge at the destination, using the Google Maps EV routing engine.
- **Charging stops** — lets Maps plan charging stops along the route when the battery is not enough.
- **Preferred charging network** — choose your preferred network(s); Maps favours them when planning stops.
- **Manual battery level** — type the current battery percentage on the phone (directions menu "Auto elettrica" or the app shortcut) or on the Android Auto screen, because the car does not send it to the phone.
- **Android Auto** — the same EV data is used when Maps runs on the car display through Android Auto.

## Requirements

| Item | Value |
|---|---|
| Google Maps | **26.44.06.1006895251**, *universal* (not split/bundle) APK, **original Google signature** |
| MicroG | **MicroG-RE** installed (the patched app is re-signed, so Google Play Services login goes through MicroG) |
| Patcher | [Morphe](https://github.com/MorpheApp) manager |
| Android | a version supported by that Maps release |

Other Maps versions are **not** supported: the fingerprints target 26.44.06 only.

## Installation (Morphe)

1. Install **MicroG-RE** and open it once.
2. Download the original **Google Maps 26.44.06.1006895251 universal** APK from a trusted mirror and check that it is signed by Google.
3. In Morphe: **Settings → Sources → Add source**, then paste:
   `https://raw.githubusercontent.com/BatteryPlug/maps-ev-patches/main/patches-bundle.json`
4. Select the Maps APK and enable the **Maps EV** patches. Required:
   - **Avenger EV battery bridge** — fill the **mandatory `token` option**: a random string of **at least 16 characters** (letters, digits, `-` `_` `.`). There is no default by design; keep it private.
   - **Change package name**
   - **Add microG-RE support**
   - **Bypass Play Services checks**

   For use in a car, **"Always two-wheeler on Android Auto" must stay OFF** (it is off by default): when on, Android Auto routes as a two-wheeler.
5. Patch, install, log in through MicroG.
6. Open Maps. Set the battery from the directions screen: three-dot menu → **Auto elettrica**, or long-press the Maps EV icon → **Batteria e ricariche**. There you also pick the charging network and the trip planner. On Android Auto, tap the battery row of the route card. The dialog is in Italian ("Auto elettrica", "Batteria attuale").

## Limitations

- Battery level is **manual**: the car does not send it to the phone. Update it before every trip.
- Estimates come from Google's EV model, which is not tuned for your exact car, weather or load. Always keep a safety margin.
- Works only with the Maps version listed above; Google updates may break it at any time.
- Some Google services that require the original signature may not work through MicroG.
- Provided **as is**, without warranty. Do not interact with the phone while driving.

## Companion apps

An optional companion app can send the battery level with an **explicit** broadcast `it.jeep.avenger.EV_STATE`
to the patched package, with extras `token` (the value set at patch time), `soc_pct` or `battery_wh`,
`timestamp_ms` and `source` (`obd`, `server` or `manual`). Broadcasts without the right package and token are ignored.

Manual test from a computer (20 % of 51 kWh):

```bash
adb shell am broadcast -a it.jeep.avenger.EV_STATE -p <package> \
  --es token <token> --ei battery_wh 10200 --ef soc_pct 20 --es source manual
```

## Tested

Tested on 13/12/2026 on a Honor phone, Android 17, microG-RE 7.6.0: stock Google Maps 26.44.06.1006895251
universal `nodpi` (Google-signed) patched with Maps EV v1.0 (9 patches, mandatory token, test package
`org.ungoogled.android.apps.maps.testev`, installed with Shizuku).

- App starts and finds the location; the "Auto elettrica v1.0" dialog works.
- Battery 20 %, route Colico → Milano (93 km): **"-12% all'arrivo · Ricarica necessaria"**, "Parti con il 20%".
- "Aggiungi ricarica": stop at *Plenitude On The Road Charging Station*, **1 h 37 min**, **30 % on arrival**.
- The 15 warnings in the patch report are only log lines about the car projection filters.

Android Auto in a real car is not yet tested with this build. Full procedure and numbers: [TEST_RESULTS.md](TEST_RESULTS.md).

## Build

```bash
./gradlew :patches:buildAndroid
# output: patches/build/libs/patches-<version>.mpp
```

Requires JDK 21 and the Android SDK. Releases are built by GitHub Actions (`.github/workflows/build.yml`).

## License and credits

GPL-3.0 — see [LICENSE](LICENSE) and [NOTICE](NOTICE).

This work builds on, and is a modified version of, code and research by:

- **shuili1013** — original Google Maps EV patch work
- **DutchPharaoh** — patching tooling and Maps patches
- **JohninNL** — *Dutch App Patches*
- **bearinmind**
- **fangkampanat**

Thank you all. Modifications: https://github.com/BatteryPlug/maps-ev-patches

---

## Italiano

Patch Morphe per Google Maps che aggiunge la navigazione «da auto elettrica» per chi ha un'auto non collegata nativamente a Maps (sviluppata e provata su Jeep Avenger elettrica).

> **Progetto non ufficiale**, senza legami con Google, Stellantis o Jeep. Il repository contiene **solo il codice delle patch**: nessun APK Google, nessun dato personale.

### Cosa fa

- **Batteria all'arrivo**: stima della carica residua a destinazione.
- **Soste di ricarica**: Maps pianifica le soste lungo il percorso se la batteria non basta.
- **Rete preferita**: scegli la rete o le reti di ricarica che Maps privilegia.
- **Batteria a mano**: la percentuale attuale si scrive sul telefono (menu del percorso «Auto elettrica» o scorciatoia dell'app) o sullo schermo Android Auto, perché l'auto non la manda al telefono.
- **Android Auto**: gli stessi dati valgono anche sullo schermo dell'auto.

### Requisiti

- Google Maps **26.44.06.1006895251**, APK **universale** (non split), **firma originale Google**.
- **MicroG-RE** installato (l'app modificata è rifirmata, l'accesso Google passa da MicroG).
- App **Morphe**.

### Installazione in Morphe

1. Installa **MicroG-RE** e aprilo una volta.
2. Scarica l'APK originale di Maps 26.44.06.1006895251 universale e verifica la firma Google.
3. In Morphe: **Impostazioni → Sorgenti → Aggiungi** e incolla
   `https://raw.githubusercontent.com/BatteryPlug/maps-ev-patches/main/patches-bundle.json`
4. Scegli l'APK e attiva le patch **Maps EV**. Servono: **Avenger EV battery bridge** (con l'opzione obbligatoria **token**: stringa casuale di **almeno 16 caratteri**, lettere, numeri, `-` `_` `.`; volutamente senza valore predefinito, tienila privata), **Change package name**, **Add microG-RE support**, **Bypass Play Services checks**. Per l'uso in auto **"Always two-wheeler on Android Auto" deve restare SPENTA** (è spenta di default).
5. Applica, installa, accedi con MicroG.
6. Apri Maps. La batteria si scrive dalla schermata del percorso (menu ⋮ → **Auto elettrica**) o con pressione lunga sull'icona di Maps EV → **Batteria e ricariche**; lì scegli anche rete e trip planner. Su Android Auto tocca la riga della batteria nella scheda del percorso.

### Provato

13/12/2026, telefono Honor con Android 17 e microG-RE 7.6.0, Maps 26.44.06.1006895251 universale `nodpi` originale + Maps EV v1.0:
batteria 20 %, Colico → Milano (93 km) "-12% all'arrivo · Ricarica necessaria"; con "Aggiungi ricarica" sosta alla
Plenitude On The Road Charging Station, 1 h 37 min, 30 % all'arrivo. Dettagli: [TEST_RESULTS.md](TEST_RESULTS.md).
Prova manuale da computer: `adb shell am broadcast -a it.jeep.avenger.EV_STATE -p <package> --es token <token> --ei battery_wh 10200 --ef soc_pct 20 --es source manual`.

### Limiti

- La batteria va inserita **a mano** prima di ogni viaggio.
- Le stime sono quelle del modello EV di Google, non tarato sulla tua auto: tieni sempre un margine.
- Funziona solo con la versione di Maps indicata; un aggiornamento Google può romperla.
- Alcuni servizi Google che richiedono la firma originale possono non funzionare con MicroG.
- Fornito **così com'è**, senza garanzia. Non usare il telefono mentre guidi.

### Licenza e crediti

GPL-3.0. Basato su lavoro di **shuili1013**, **DutchPharaoh**, **JohninNL** (*Dutch App Patches*), **bearinmind** e **fangkampanat**. Vedi [NOTICE](NOTICE).
