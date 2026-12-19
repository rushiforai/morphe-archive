# Pixel Camera su OnePlus 15: come lavora la fotocamera OnePlus e il servizio offline Snapdragon

Appunti ricavati da: APK OnePlus Camera 7.006.295, libreria di sistema `com.oplus.camera.unit.sdk`,
`/odm/etc/camera`, librerie Qualcomm in `/vendor` e `/odm`, log CamX della fotocamera OnePlus.

## Come scatta la fotocamera OnePlus

1. L'app non usa Camera2 direttamente: passa dalla Camera Unit (`com.oplus.camera.unit.sdk`, libreria di
   sistema, classe `CameraUnitImpl`), che apre la camera e gestisce l'elaborazione (APS).
2. Sessione: `operation_mode 0x8001` (la Pixel Camera usa 0x0), chiavi di sessione
   `com.oplus.camera.mode = "photo_mode"`, `com.oplus.snapshot.rawformat`, `com.oplus.is.sdk.camera.package`.
3. Scatto: in modalità foto chiede RAW (RAW16/RAW10) e YUV al driver.
4. Elaborazione APS (`libAlgoProcess.so`, `libOPAlgoCamHybridRaw.so` con modello AI da ~540 MB, QNN/NPU),
   che rimanda i fotogrammi al chip d'immagine con il servizio offline:
   - `apsClient_R2R`: fino a 16 RAW in, RAW fuso out
   - `apsClient_Y2Y`: YUV in, YUV P010 out (colori/tuning per obiettivo)
   - `apsClient_Y2J`: YUV in, JPEG out (codificatore hardware)
   - `apsClient_QuickJpeg`: RAW10 in, anteprima 1280x960
   Le sessioni offline sono aperte per camera fisica (FrameworkCameraId 2 = principale, 4 = tele).

## Colori

La camera logica 0 riporta dati di colore segnaposto (matrice 3.24/-1.54/-0.50..., RGGB). Le camere fisiche
hanno quelli veri, uguali a `/odm/etc/camera/dng/ColorMatrix*`:

| Camera | Ruolo | Focale | CFA dichiarata | ColorMatrix1 (riga 1) |
|---|---|---|---|---|
| 0 | logica | 5.59 | RGGB | 3.24 -1.54 -0.50 (segnaposto) |
| 2 | principale | 5.59 | RGGB | 0.85 -0.28 -0.08 |
| 3 | grandangolo | 2.31 | BGGR | 0.94 -0.16 ... |
| 4 | tele | 12.19 | BGGR | 0.86 -0.18 -0.10 |

Tele: il RAW arriva ruotato di 180° rispetto alla foto. I dati sono un normale Bayer (non quad/QCFA).
Le prove con l'ordine dei filtri non hanno risolto: il difetto della tele è una dominante verde-ciano
(bilanciamento/calibrazione), non un R/B scambiato. Da chiudere con un DNG di una scena rossa/blu.

## Servizio offline Qualcomm

- Nome: `vendor.qti.hardware.camera.offlinecamera.IOfflineCameraService/default` (AIDL VINTF, versione 3),
  implementato nel processo del provider fotocamera (`vendor.qti.hardware.camera.offlinecamera-service-impl.so`,
  `/vendor/lib64/hw/com.qti.chi.offline.so`).
- SELinux: tipo `vendor_hal_offlinecamera_service`; `find` consentito solo a `hal_camera_server` e
  `opluscamera_app`. Per la Pixel Camera (untrusted_app) serve una regola aggiunta (KernelSU), per esempio:
  `allow untrusted_app vendor_hal_offlinecamera_service service_manager find` più le chiamate binder verso
  `hal_camera_server` e l'uso dei suoi fd. Da root (app_process) non serve.
- Modalità offline citate in `libAlgoProcess.so`: OFFLINERAW2RAW, OFFLINEBAYER2YUV, OFFLINEHWMF, OFFLINEQLL,
  OFFLINERAW2JPEG, OFFLINEYUV2YUV, OFFLINEYUV2JPEG (i valori numerici arrivano da getSupportedOpModes).

### Codici di transazione (da `vendor.qti.hardware.camera.offlinecamera-V3-ndk.so`)

IOfflineCameraService
| Codice | Metodo | Argomenti | Risposta |
|---|---|---|---|
| 1 | getSupportedOpModes | – | int[] |
| 2 | registerClient | int, IOfflineCameraCallback | – |
| 3 | unRegisterClient | int | – |
| 4 | openOfflineSeesion | String nome, IOfflineCameraCallback | IOfflineCameraSession |
| 5 | GetOfflineStaticCaps | – | int, CameraMetadata |

IOfflineCameraSession: 1 configureOfflineSession(OfflineSessionConfigureInfo), 2 processOfflineRequest(OfflineRequestInfo[]) -> int, 3 closeOfflineSession(), 4 OfflineSessionFlush(OfflineFlushInfo), 5 OfflineSessionDump(). Ogni parcelable passato come argomento è preceduto da un int 1 (non nullo).

IOfflineCameraCallback (chiamate dal servizio): 1 notify([]), 2 processCaptureResult(OfflineCaptureResult[]),
3 requestStreamBuffers(OfflineBufferRequest[], int) -> int, []; 4 returnStreamBuffers([]).

Il callback passato al servizio deve essere un binder con stabilità VINTF (`Binder.markVintfStability`).

### Ordine dei campi (readFromParcel; ogni parcelable inizia con un int dimensione)

- OfflineSessionConfigureInfo: String cameraId (atoi -> frameworkCameraId), Stream[] streams, int mode (0->0x8001, 1->0x8002, 2->0x8003, 3->0x8005, 4->0x8004, 5->0x8006, 6->0x8007, altri->0x8000), CameraMetadata configureSetting, int opModeOverride (se diverso da 0 è l'OpMode usato)
- OfflineRequestInfo: int, OfflineFrameInfo[] (input/output), …
- OfflineFrameInfo: StreamBuffer[], int, …, int, CameraMetadata
- OfflineCaptureResult: int, int, …, OfflineFrameInfo
- OfflineBufferRequest: int, Stream, int
- OfflineStreamBufferRet: int, Stream, …, StreamBuffersVal
- OfflineFlushInfo: int, int

Da completare leggendo i rami interni (vettori/nullable) prima di costruire configure e request.

## Stato del lavoro

1. Fatto: `SfOfflineProbe` (v1.50.0): servizio v3, opModes 0-5, AvailableModes 0x8001-0x8009 (tag 0x810f0000).
   `SfOfflineSession` (v1.51.x): le sessioni si aprono e chiudono da root.
2. Da fare dopo l'esito della sonda: completare i layout, aprire una sessione `OFFLINEBAYER2YUV` con un
   callback VINTF, configurare un flusso RAW16 in e YUV out sulla camera 2.
3. Buffer: i StreamBuffer richiedono gli handle gralloc (NativeHandle con fd). Da Java non si leggono
   dagli HardwareBuffer: serve un piccolo modulo nativo (AHardwareBuffer_getNativeHandle).
4. Integrazione con HDR+: consegnare il RAW fuso al chip (BAYER2YUV) invece della conversione di HDR+.
