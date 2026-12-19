[English](README.md) | [한국어](README.ko.md) | [日本語](README.ja.md) | [简体中文](README.zh-Hans.md) | [繁體中文](README.zh-Hant.md) | [Español](README.es.md) | [Русский](README.ru.md)

<p>
<picture>
  <source srcset="assets/hero@2x.webp" type="image/webp">
  <img src="assets/hero.png" width="100%" alt="Stremio Morphe Patches. A TV player plays an episode, a Skip Intro button slides in, and the playhead jumps over the intro.">
</picture>
</p>

Salta intros, recaps y créditos en Stremio y Vimu, incluso en episodios cuyos tiempos no tiene ninguna base de datos. Los parches añaden detección de saltos en el propio dispositivo, selección automática del stream, memoria de audio y subtítulos por serie, un filtro de subtítulos SDH (SDH: subtítulos para personas sordas y con discapacidad auditiva) y el traspaso a un reproductor externo. Pensados para Android TV, con soporte para teléfono desde la 1.7. Aplícalos a tu propio APK con el Morphe app patcher.

> **Sobre este fork.** Es un fork de [tikkamasalla/stremio-morphe-patches](https://github.com/tikkamasalla/stremio-morphe-patches) que añade compatibilidad con Stremio para teléfono 2.7.1 y tres funciones del reproductor:
> * [Load subtitles from device](#load-subtitles-from-device): elige un archivo `.srt`, `.smi`, `.ass`, `.ssa` o `.vtt` del almacenamiento del teléfono en el panel Subtítulos del reproductor.
> * [Subtitle font folder](#subtitle-font-folder): permite que los subtítulos ASS/SSA usen fuentes de una carpeta de tu teléfono.
> * [ExoPlayer audio with ASS subtitles](#exoplayer-audio-with-ass-subtitles): el audio DTS y TrueHD ya no se queda en silencio cuando la opción experimental "SSA / ASS Subtitles" está activada.
>
> El resto de funciones proviene de upstream sin cambios.

<a id="at-a-glance"></a>
## De un vistazo

| Función | Qué obtienes | Dónde se activa |
|---|---|---|
| [Fingerprint Lookahead](#fingerprint-lookahead) | Tiempos de salto para episodios que ninguna fuente en línea cubre, calculados a partir del audio de la temporada mientras ves el episodio anterior. | Mod settings, `Fingerprint Lookahead` (desactivado por defecto) |
| [Fuentes de salto según los capítulos](#chapter-aware-skip-sources) | Intros, recaps y créditos saltados primero según los capítulos del archivo, luego según los tiempos de este proyecto y cuatro fuentes en línea. | Parche `Intro Skip` |
| [Capítulos prestados](#borrowed-chapters-with-audio-proof-alignment) | Marcas de intro y créditos para una versión que no las tiene, copiadas de otra versión una vez que el audio demuestra que los archivos coinciden. | Mod settings, `Borrow chapters from other releases` (desactivado por defecto) |
| [Coincidencia con canciones temáticas de anime](#anime-theme-song-matching) | Intros y créditos de anime detectados a partir de las canciones temáticas oficiales de la serie, con un solo episodio. | Se ejecuta con `Fingerprint Lookahead` |
| [Protección contra finales anticipados](#early-outro-guard) | Un final anticipado nunca se ofrece como "Skip intro". | Siempre activa |
| [Selección automática del mejor stream](#auto-pick-best-stream) | Pulsa reproducir y arranca el mejor stream, sin lista de selección. | Parche `Auto-pick best stream` (activado por defecto) |
| [Memoria de pistas por serie](#per-show-track-memory) | Elige los idiomas de audio y subtítulos una vez. Cada episodio posterior de la serie empieza con ellos. | Parche `Remember tracks per show` |
| [Traspaso a reproductor externo](#external-player-hand-off) | Tu reproductor externo recibe el episodio, la posición y los subtítulos. El progreso vuelve, y el episodio siguiente arranca ahí. | Parches `External player progress` y `Binge with external players` |
| [Cargar subtítulos desde el dispositivo](#load-subtitles-from-device) | Archivos de subtítulos del almacenamiento del teléfono en el panel Subtítulos del reproductor, en cualquier codificación habitual. | Parche `Load subtitles from device` (activado por defecto) |
| [Carpeta de fuentes para subtítulos](#subtitle-font-folder) | Subtítulos ASS/SSA dibujados con las fuentes que piden, desde una carpeta que elijas. | Parche `Subtitle font folder` (activado por defecto) |
| [Audio de ExoPlayer con subtítulos ASS](#exoplayer-audio-with-ass-subtitles) | DTS y TrueHD se reproducen en ExoPlayer con "SSA / ASS Subtitles" activado. | Parche `Fix ExoPlayer audio with ASS subtitles` (activado por defecto) |
| [Escudo contra spoilers](#spoiler-shield) | Navega por una serie sin ver lo que pasa después. | Parche `Hide spoilers` |

<a id="install"></a>
## Instalación

1. Añade esta fuente de parches en Morphe Manager: https://morphe.software/add-source?github=KW1J/stremio-morphe-patches
2. Selecciona Stremio o Vimu y elige tus parches, como "Intro Skip".
3. Aplica los parches e instala el APK.

**Conserva tu app Stremio original.** El APK parcheado reemplaza tu instalación de Stremio existente de forma predeterminada. Activa el parche `Side-by-side install` (desactivado por defecto) para instalar la compilación como "Stremio Morphe" (`com.stremio.one.morphe`) junto a tu app original.

**Parchea un APK limpio de Vimu 12.00.** No uses APKs premodificados de terceros, que incluyen comprobaciones de manipulación adicionales que estos parches no eliminan. El Vimu de fábrica también se cierra si cambia su certificado de firma. Mantén activado el parche `Re-sign check (Vimu)` para que la compilación refirmada se ejecute.

**Abre Mod settings.** Todas las opciones de los parches están en la pantalla Mod settings:
* **Android TV:** selecciona Mod settings en la fila superior de Stremio Settings, o pulsa la tecla `MENU` en tu mando.
* **Teléfono:** mantén pulsado el icono de Stremio en la pantalla de inicio.

<a id="supported-versions"></a>
## Versiones compatibles

Este fork recomienda Stremio para teléfono 2.7.1. En 2.7.1 la selección predeterminada aplica 15 parches de Stremio; `Side-by-side install` y `Hide spoilers` están desactivados por defecto. Las versiones anteriores a la 2.7.1 se heredan de upstream y todavía pueden parchearse como objetivos experimentales, pero los parches nuevos de este fork se compilaron y probaron solo en 2.7.1.

| App | Versión | Notas |
|---|---|---|
| Stremio TV (`com.stremio.one`, Android TV) | 1.6.12 | La compilación con mejor soporte. Admite todas las funciones, búsquedas exactas y marcas de salto en la barra de progreso. |
| Stremio TV | 1.10.4 | Compilaciones `arm64` y `armeabi-v7a`. |
| Stremio TV | 1.12.0 | `arm64` y `armeabi-v7a` (bundle). |
| Stremio phone (`com.stremio.one`, interfaz táctil) | 2.4.0, 2.5.0 | Botón de salto táctil. Abre Mod settings desde el atajo del launcher. |
| Stremio phone | **2.7.1** | Objetivo recomendado de este fork (`arm64-v8a`, version code 23845729). Añade Load subtitles from device, Subtitle font folder y la corrección de audio ASS de ExoPlayer. |
| Vimu Media Player (`net.gtvbox.videoplayer`) | 12.00 | Siete parches dedicados de Vimu. |

En todas las versiones de Stremio excepto la 1.6.12, los saltos se ajustan a fotogramas clave (llegan 1-2 segundos antes) y la barra de progreso no muestra las marcas de salto. Consulta la [guía de funciones](docs/FEATURES.md) para el desglose completo por versión.

<a id="features"></a>
## Funciones

<a id="fingerprint-lookahead"></a>
### Anticipación por huella de audio (`Fingerprint Lookahead`)

<p>
<picture>
  <source srcset="assets/fingerprint-lookahead@2x.webp" type="image/webp">
  <img src="assets/fingerprint-lookahead.png" width="100%" alt="While episode 4 plays, the audio of episode 5 is fingerprinted. The audio waveforms of episodes 2 and 3 slide into line with it, and the stretch all three share is marked as the intro.">
</picture>
</p>

Un botón Skip en episodios cuyos tiempos no tiene ninguna base de datos: estrenos, series de nicho y archivos que las fuentes en línea nunca indexaron. El episodio siguiente se analiza en segundo plano mientras ves el actual, así su intro y sus créditos están listos cuando empieza.

Fingerprint Lookahead es la única detección de saltos en el dispositivo para Stremio en Android TV que hemos encontrado. <img src="assets/logos/nuvio.png" height="18" alt="Nuvio"> Nuvio lee los capítulos guardados en el archivo de video y tres bases de datos en línea, y no detecta nada por sí mismo. Jellyfin Intro Skipper detecta en un servidor multimedia, no en el reproductor.

Un proceso en segundo plano aislado toma la huella del audio al inicio y al final del episodio siguiente, la compara con otros episodios de la serie y reporta una intro o unos créditos cuando al menos otros 2 episodios coinciden. Los tiempos detectados quedan por debajo de todas las demás fuentes y siguen tu ajuste Auto o Manual.

**Frente a <img src="assets/logos/intro-skipper.png" height="18" alt="Intro Skipper"> Jellyfin Intro Skipper.** El detector v1.8.0 publicado e Intro Skipper v12.0.6.0 con ajustes predeterminados se ejecutaron sobre los mismos 150 episodios (intros y créditos), comparados con los mismos tiempos verificados a mano. Un salto incorrecto significa que cortó más de 1 segundo de la historia.

**Historia saltada por error, en segundos (menos es mejor)**

| Series | <img src="assets/logos/stremio.png" height="18" alt="Stremio"> Fingerprint Lookahead | <img src="assets/logos/intro-skipper.png" height="18" alt="Intro Skipper"> Intro Skipper |
|---|---:|---:|
| Serie occidental, 72 episodios | **45.6** | 2,052.2 |
| Series occidentales no usadas para el ajuste, 18 episodios | **0.0** | 21.4 |
| Drama coreano conjunto 1, 36 episodios | **124.8** | 1,567.0 |
| Drama coreano conjunto 2, 18 episodios | **104.6** | 1,269.3 |
| Drama coreano conjunto 3, 6 episodios | **42.8** | 70.0 |

**Saltos incorrectos (menos es mejor)**

| Series | <img src="assets/logos/stremio.png" height="18" alt="Stremio"> Fingerprint Lookahead | <img src="assets/logos/intro-skipper.png" height="18" alt="Intro Skipper"> Intro Skipper |
|---|---:|---:|
| Serie occidental, 72 episodios | **6** | 46 |
| Series occidentales no usadas para el ajuste, 18 episodios | **0** | 8 |
| Drama coreano conjunto 1, 36 episodios | **18** | 42 |
| Drama coreano conjunto 2, 18 episodios | **8** | 29 |
| Drama coreano conjunto 3, 6 episodios | 5 | 5 |

**Intros y créditos encontrados (más es mejor)**

| Series | <img src="assets/logos/stremio.png" height="18" alt="Stremio"> Fingerprint Lookahead | <img src="assets/logos/intro-skipper.png" height="18" alt="Intro Skipper"> Intro Skipper |
|---|---:|---:|
| Serie occidental, 72 episodios | 50 | **55** |
| Series occidentales no usadas para el ajuste, 18 episodios | **17** | 16 |
| Drama coreano conjunto 1, 36 episodios | **16** | 8 |
| Drama coreano conjunto 2, 18 episodios | **4** | 0 |
| Drama coreano conjunto 3, 6 episodios | 0 | **6** |

Intro Skipper encuentra más intros y créditos en dos conjuntos, a costa de los saltos incorrectos mostrados arriba. En la serie occidental encontró 55 y Fingerprint Lookahead encontró 50. En el tercer conjunto de drama coreano encontró 6 y Fingerprint Lookahead encontró 0.

**Frente a <img src="assets/logos/skiptro.png" height="18" alt="Skiptro"> Skiptro 1.4.0, solo intros.** Esta prueba se ejecutó con el detector v1.8.1, justo antes de su última actualización menor. Ambas herramientas usaron el mismo audio y los mismos tiempos verificados a mano, cubriendo 183 intros en 32 series con 6 episodios por temporada, cada uno comparado con los otros 5.

| Medida | <img src="assets/logos/stremio.png" height="18" alt="Stremio"> Fingerprint Lookahead | <img src="assets/logos/skiptro.png" height="18" alt="Skiptro"> Skiptro 1.4.0 |
|---|---:|---:|
| Historia saltada, en segundos | **0** | 331 |
| Saltos incorrectos | **0** | 37 |
| Intros encontradas | **125** | 113 |
| Saltos en episodios sin intro | **0** | 7 |
| Intros sin marcar | 58 | **33** |

Cuando cada episodio se compara solo con otros 3 episodios (promediado entre ejecuciones), Fingerprint Lookahead encuentra 112.2 intros con 3.8 saltos incorrectos y 64.5 segundos de historia saltada. Skiptro encuentra 111.8 intros con 30.0 saltos incorrectos y 271.8 segundos saltados. Plex no se probó.

| Prueba de hardware con streamer (streams reales) | Tiempo por episodio | Datos de debrid leídos | Resultado |
|---|---:|---:|---|
| 1080p, episodios de comparación en caché local | unos 6 minutos | unos 0.4 GB | Intro saltada automáticamente |
| 1080p, un episodio de comparación por descargar | unos 19 minutos | unos 0.9 GB | Intro y créditos encontrados, con precisión de fotograma |
| 4K remux, nada en caché local | unos 40 minutos | unos 5 GB | Análisis terminado, sin coincidencias en esa serie |

Los resultados se aplican solo al archivo exacto analizado, con un intento por episodio al día. Si el análisis termina mientras estás dentro de la intro o los créditos detectados, el reproductor muestra un botón Skip y nunca salta.

<a id="chapter-aware-skip-sources"></a>
### Fuentes de salto según los capítulos

<p>
<picture>
  <source srcset="assets/skip-sources@2x.webp" type="image/webp">
  <img src="assets/skip-sources.png" width="100%" alt="A TV player with chapter marks on its progress bar. The Skip Intro button slides in and the playhead jumps to the end of the Opening chapter. A list shows the seven skip sources in order, with file chapters used.">
</picture>
</p>

Las intros, los recaps y los créditos se saltan automáticamente, o con una pulsación de botón en modo Manual, desde siete fuentes en un orden de prioridad fijo. No se necesitan claves de API. Los tiempos de la comunidad varían entre versiones, así que cada tiempo en línea se verifica primero contra tu archivo. Las películas y las escenas poscréditos nunca se saltan. Los créditos se saltan hasta el final de los créditos, no hasta el final del archivo.

| Orden | Fuente | Notas |
|---:|---|---|
| 1 | Capítulos integrados del video | Archivos Matroska y WebM transmitidos por `http(s)`. Los tiempos en línea se ajustan a los tiempos de inicio y fin de los capítulos. |
| 2 | [IntroKiller Engine](https://github.com/tikkamasalla/introkiller-engine) | Tiempos publicados por este proyecto |
| 3 | AniSkip | Anime, emparejado primero con la temporada exacta y el bloque de emisión |
| 4 | TheIntroDB | |
| 5 | IntroDB.app | Rellena lo que falte de intro, recap o créditos |
| 6 | SkipDB | Último recurso en línea |
| 7 | Fingerprint Lookahead | Prioridad más baja, solo si está activado |

Los tiempos en línea se aplican solo cuando la duración de tu archivo coincide con la duración de la fuente con una tolerancia de 2 segundos. La reproducción nunca espera a un servidor lento o desconectado. Las fuentes que fallan se reintentan a los 5, 20 y 60 segundos.

<a id="borrowed-chapters-with-audio-proof-alignment"></a>
### Capítulos prestados con alineación comprobada por audio

<p>
<picture>
  <source srcset="assets/borrowed-chapters@2x.webp" type="image/webp">
  <img src="assets/borrowed-chapters.png" width="100%" alt="Two releases of the same episode. Release A has intro and credits chapters, release B has none. Their audio slides into alignment, the shift is checked, and the chapter marks move down onto release B.">
</picture>
</p>

Una versión sin capítulos recibe las marcas de intro y créditos de otra versión del mismo episodio. Las versiones del mismo episodio están cortadas de forma distinta, así que copiar un tiempo solo es seguro cuando el audio demuestra cuánto están desplazados los dos archivos. Ambos archivos se alinean y se comprueba la coincidencia antes de copiar cualquier marca. Si los archivos no se pueden alinear, no se copia nada. `Borrow chapters from other releases` está desactivado por defecto y funciona con independencia de `Fingerprint Lookahead`.

| Prueba sin conexión, 40 pares de archivos | Resultado |
|---|---:|
| Intros y créditos copiados que cayeron a menos de 1 segundo | 44 de 45 |
| Error mediano, en segundos | 0.001 |
| Cortes en la historia | 0 |
| Pares deliberadamente no coincidentes rechazados | 62 de 62 |

<a id="anime-theme-song-matching"></a>
### Coincidencia con canciones temáticas de anime

<p>
<picture>
  <source srcset="assets/theme-matching@2x.webp" type="image/webp">
  <img src="assets/theme-matching.png" width="100%" alt="An official opening song slides across one episode's spectrogram. The match score peaks where it locks, and that stretch is marked as the opening.">
</picture>
</p>

Intros y créditos para episodios de anime cuyos tiempos no tiene ninguna fuente, detectados a partir de las propias canciones temáticas de la serie. Solo necesita un episodio, así que funciona donde comparar episodios no sirve. Compara las canciones de apertura y cierre oficiales de AnimeThemes.moe con el audio del episodio, se ejecuta con `Fingerprint Lookahead`, requiere un id de Kitsu, rellena solo una intro o unos créditos que falten y nunca anula a otra fuente.

| Prueba independiente en PC, 123 episodios | Resultado |
|---|---:|
| Intros encontradas | 82 de 114 |
| Créditos encontrados | 80 de 105 |
| Saltos realmente incorrectos | 0 |
| Intros de Blood+ encontradas | 0 de 5, luego 5 de 5 |
| Episodios en los que el comparador de la app coincidió | 99 de 99 comparados |

<a id="early-outro-guard"></a>
### Protección contra finales anticipados

<p>
<picture>
  <source srcset="assets/early-outro-guard@2x.webp" type="image/webp">
  <img src="assets/early-outro-guard.png" width="100%" alt="An online credits entry at 0:38 with no intro arrives while an episode starts. The early-outro guard blocks it, and no Skip Intro button is offered.">
</picture>
</p>

"Skip intro" nunca aparece en un final. En episodios sin intro, una entrada de créditos en línea cerca del principio se ofrecería como si lo fuera. La protección descarta esa entrada y conserva las aperturas que TheIntroDB etiqueta por error como créditos. Las autopruebas la cubren en el reproductor de Stremio y en Vimu.

<a id="auto-pick-best-stream"></a>
### Selección automática del mejor stream (`Auto-pick best stream`)

<p>
<picture>
  <source srcset="assets/auto-pick@2x.webp" type="image/webp">
  <img src="assets/auto-pick.png" width="100%" alt="A stream list for an episode. The CAM and telesync rows are struck out, the rest re-rank, and the list collapses to the cached 2160p single-episode stream, which starts.">
</picture>
</p>

Pulsa reproducir y arranca el mejor stream. Los resultados de los addons mezclan copias CAM, episodios equivocados y tarjetas de advertencia, así que el filtro elimina las copias CAM, telesync y screener, los números de temporada o episodio incorrectos, las tarjetas de advertencia de los addons y los enlaces web externos antes de clasificar el resto. Si todos los streams fallan, la lista permanece en pantalla.

| Puesto | Regla |
|---:|---|
| 1 | Archivo de un solo episodio antes que un pack de temporada |
| 2 | En caché antes que sin caché |
| 3 | Resolución (requiere una etiqueta explícita de 4K como `2160p` o `4K`; una etiqueta `UHD` sola no cuenta) |
| 4 | HDR o Dolby Vision, luego tamaño de archivo, códec y seeders |

La precarga del episodio siguiente (`Prepare next episode`) resuelve en segundo plano el mejor stream del episodio siguiente, así que pulsar Siguiente, terminar el episodio o usar Binge lo inicia de inmediato.

<a id="per-show-track-memory"></a>
### Memoria de pistas por serie

<p>
<picture>
  <source srcset="assets/track-memory@2x.webp" type="image/webp">
  <img src="assets/track-memory.png" width="100%" alt="A player with an audio and subtitle panel. Japanese audio and English subtitles are picked once, and the show's next episodes switch from default tracks to those choices.">
</picture>
</p>

Elige audio en japonés y subtítulos en inglés una vez, y cada episodio posterior de esa serie empieza con ellos, en el reproductor de Stremio y en Vimu. El filtro de subtítulos SDH (`Avoid SDH subtitles`) elige pistas de diálogo estándar antes que subtítulos para personas con discapacidad auditiva.

<a id="external-player-hand-off"></a>
### Traspaso a reproductor externo

<p>
<picture>
  <source srcset="assets/external-player@2x.webp" type="image/webp">
  <img src="assets/external-player.png" width="100%" alt="Stremio hands the episode, start position and subtitles to an external player window. Positions flow back every 10 seconds, and when the episode finishes the next one starts in the same player.">
</picture>
</p>

Ve en tu propio reproductor y conserva el progreso de Stremio y tu maratón. El título, el episodio, la posición de inicio y los subtítulos pasan al reproductor, el progreso se registra y el episodio siguiente arranca en el mismo reproductor. Vimu escribe su posición cada 10 segundos, así el progreso sobrevive a un cierre inesperado. Pulsar Atrás, Inicio o detener antes de tiempo nunca lanza el episodio siguiente. Vimu, mpv y Just Player están probados.

<a id="load-subtitles-from-device"></a>
### Cargar subtítulos desde el dispositivo (`Load subtitles from device`)

En la lista de idiomas del panel Subtítulos del reproductor aparece una entrada `📂 Load from device` (`📂 기기에서 불러오기` en un teléfono en coreano). Tócala, elige un archivo en el selector de archivos del sistema y el subtítulo se añade al video actual y queda seleccionado. Funciona en los tres reproductores de Stremio: ExoPlayer, mpv y VLC.

| Entrada | Tratamiento |
|---|---|
| `.srt`, `.vtt` | Se usa tal cual |
| `.ass`, `.ssa` | Se usa tal cual, con el estilo del reproductor |
| `.smi` (SAMI) | Se convierte a SRT. Un archivo con varias clases de idioma (por ejemplo `KRCC` y `ENCC`) se convierte en una pista por idioma. Se conservan los saltos de línea, las cursivas, la negrita, el subrayado y los colores de fuente |
| Codificación de texto | Se detecta automáticamente: UTF-8 (con o sin BOM), UTF-16 (con o sin BOM), CP949 / EUC-KR y luego Windows-1252 |

Los archivos cargados aparecen en el mismo grupo `Load from device` con sus nombres de archivo y se copian a la caché de la app, así que el archivo original se puede mover después. Los archivos están limitados a 16 MB. El formato se comprueba primero por el nombre y luego por el contenido cuando el nombre no tiene una extensión conocida.

<a id="subtitle-font-folder"></a>
### Carpeta de fuentes para subtítulos (`Subtitle font folder`)

Los subtítulos ASS/SSA nombran las fuentes que quieren (por ejemplo `맑은 고딕` o `Meiryo`). Android no incluye esas fuentes, así que el reproductor recurre a una fuente predeterminada y los subtítulos con estilo pierden su aspecto. Este parche te deja elegir una carpeta de archivos `.ttf`, `.otf` o `.ttc` (por ejemplo `/sdcard/Fonts`) que los tres reproductores buscan primero.

* **Dónde configurarlo:** la entrada `🔤 Carpeta de fuentes de subtítulos` en el panel Subtítulos del reproductor, en Stremio Settings > Subtitles o en Mod settings. La pantalla muestra cuántos archivos de fuente encontró (incluidas las subcarpetas). Los cambios se aplican desde la siguiente reproducción.
* **Permiso:** el acceso "Todos los archivos" de Android para Stremio, para que los reproductores puedan leer la carpeta en su sitio sin copiarla.
* **Reproductores:** mpv (recomendado), VLC y ExoPlayer con "SSA / ASS Subtitles" activado.
* **Cómo desactivarlo:** `Reset` en la misma pantalla restaura las fuentes originales.

**Usa mpv para los subtítulos ASS cargados desde el dispositivo.** En ExoPlayer, Stremio prerrenderiza todo un archivo `.ass` en cuanto se añade. Los archivos largos tardan en aparecer, las primeras líneas pueden salir vacías si la pista cambia durante ese paso, y el texto renderizado es un poco más ancho que en mpv. mpv y VLC renderizan ASS en vivo y no se ven afectados.

<a id="exoplayer-audio-with-ass-subtitles"></a>
### Audio de ExoPlayer con subtítulos ASS

Con la opción experimental "SSA / ASS Subtitles" de Stremio activada (Ajustes, Reproductor, se muestra solo cuando Exo Player está seleccionado), Stremio compila ExoPlayer sin sus decodificadores FFmpeg. En teléfonos sin decodificación por hardware de DTS o TrueHD, esas pistas de audio quedaban en silencio y el botón de pista de audio desaparecía. El parche entrega a la ruta de subtítulos ASS la misma fábrica de decodificadores con FFmpeg que Stremio usa cuando la opción está desactivada, para que el audio se decodifique por software cuando el teléfono no puede.

<a id="spoiler-shield"></a>
### Escudo contra spoilers

<p>
<picture>
  <source srcset="assets/spoiler-shield@2x.webp" type="image/webp">
  <img src="assets/spoiler-shield.png" width="100%" alt="An episode list. Watched episodes show their picture and title. Unwatched ones are blurred and titled Episode 3 and Episode 4. Once episode 3 is watched, its blur lifts and its title appears.">
</picture>
</p>

`Hide spoilers` oculta las miniaturas y las sinopsis de los episodios no vistos y reemplaza sus títulos por `Episode N`. Cada episodio se revela en cuanto lo ves.

<a id="also-included"></a>
### También incluido

| Función | Qué hace |
|---|---|
| Reproducción más fluida | Ajuste de frecuencia de fotogramas en el reproductor propio de Stremio: `Seamless only`, `Always` u `Off`. |
| Búfer de reproducción más grande | Almacena en búfer 50-120 segundos por delante (hasta 256 MB), activado por defecto, para reducir las pausas en streams de alto bitrate. |
| Mod settings | Una sola pantalla con todas las opciones de los parches. |
| Side-by-side install | Instala la app parcheada como Stremio Morphe junto a la original. Desactivado por defecto. |

<a id="known-limits"></a>
## Limitaciones conocidas

* **Capítulos integrados:** se leen de archivos Matroska y WebM transmitidos por `http(s)`.
* **Escenas sin marcar:** los tiempos de créditos en línea pueden saltarse una escena a mitad o al final de los créditos que no esté marcada.
* **Cargar subtítulos desde el dispositivo:** los archivos cargados duran hasta que se cierra el video. No se admiten subtítulos de mapa de bits (`.sub`/`.idx`, `.sup`). Con ExoPlayer, añadir un archivo vuelve a almacenar el video en búfer brevemente, y los archivos `.ass`/`.ssa` son menos fiables que en mpv (ver [Carpeta de fuentes para subtítulos](#subtitle-font-folder)).
* **Ajustes necesarios:** `Remember tracks` requiere la opción "auto select" integrada de Stremio en compilaciones más nuevas que la 1.6.12. `Auto-pick` requiere que `Always show stream list` esté desactivado.

<a id="network-connections"></a>
## Conexiones de red

Al margen del tráfico estándar de Stremio, tus addons y tu servicio de debrid, los parches se conectan solo a estos hosts:

* **Tiempos de salto:** `api.aniskip.com`, `api.theintrodb.org`, `api.introdb.app`, `api.skipdb.tv` y `raw.githubusercontent.com` (para el archivo de tiempos publicado por este proyecto).
* **Respaldo de canciones temáticas de anime (solo con `Fingerprint Lookahead` activado):** `kitsu.app`, `graphql.anilist.co`, `graphql.animethemes.moe` y el host de audio de AnimeThemes.
* **Coincidencia de series:** `graphql.anilist.co`, `kitsu.app` y `v3-cinemeta.strem.io`.

Las solicitudes envían solo el id o el título de la serie, la temporada, el número de episodio y la duración del archivo (cuando la fuente lo requiere). Los parches nunca envían credenciales de cuenta, URLs de streams ni claves de debrid.

<a id="help"></a>
## Ayuda

Si el parcheo falla o una función se comporta mal, abre un issue (en [este fork](https://github.com/KW1J/stremio-morphe-patches/issues) para Load subtitles from device y la corrección de audio de ExoPlayer, en [upstream](https://github.com/tikkamasalla/stremio-morphe-patches/issues) para todo lo demás) con la versión de tu app, el modelo del dispositivo, el log de Morphe y las líneas de logcat relevantes. Consulta la [guía de funciones](docs/FEATURES.md) para las etiquetas de filtro de logcat. Load subtitles from device registra en `LocalSubs`.

Para compilar los parches desde el código fuente, ejecuta `./gradlew :patches:build` y carga `patches/build/libs/patches-*.mpp` en Morphe Desktop.

La lista completa de parches se genera automáticamente y solo está en inglés: consulta la sección Patches del [README en inglés](README.md).

<a id="credits"></a>
## Créditos

Todas las funciones de upstream son de [tikkamasalla/stremio-morphe-patches](https://github.com/tikkamasalla/stremio-morphe-patches).

Empezó a partir de [aniskip-stremio](https://github.com/AzukiSensei/aniskip-stremio) de AzukiSensei, GPLv3. Reescrito con salto basado en capítulos, soporte de IntroDB y una nueva lógica de salto. Las reglas de anotación SDH están adaptadas de liongalahad-nuviotv-morphe-patches (GPLv3).

<a id="license"></a>
## Licencia

GPLv3, ver [LICENSE](LICENSE).
