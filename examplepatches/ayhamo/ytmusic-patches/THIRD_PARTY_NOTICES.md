# Third-party notices

This project is licensed under the GPL-3.0 (`LICENSE`). It contains or is based on the work below.

| Component | Where | License | Source |
|---|---|---|---|
| Morphe patches and patches template | build setup; the patches call Morphe's code in the app | GPL-3.0, with the terms in `NOTICE` | https://github.com/MorpheApp/morphe-patches |
| AutoMix (heydavidf), the base of Automix, through the YT Music Extension | `extension/music/automix/` (ported and changed) | AGPL-3.0 | https://github.com/heydavidf/automix |
| Metrolist | in `extension/music/features/` (ported and changed): the Spotify canvas lookup (`SpotifyCanvas`), the artist picture and video lookup (`ArtistHeader`), the full-screen art's zoom and fade bounds (`ArtBleed`, `FullArt`), black bar removal (`AnimatedCover`), how the canvas sources that are on are saved (`CanvasSettings`) | GPL-3.0 | https://github.com/MetrolistGroup/Metrolist |
| Prism | in `extension/music/features/` (ported and changed): choosing the music video and its loop (`VideoCanvas`, `ClipGate`, `ClipJudge`), the best part (`BestPart`), the Apple album page lookup (`AppleCanvas`) | GPL-3.0 | https://github.com/Yigder/Prism |
| Essentia | `EssentiaKey.java`, a Java port of its key finder | AGPL-3.0 | https://github.com/MTG/essentia |
| Beat This! (`final0`, int8 ONNX) | `beat_this_final0_q8.onnx` | MIT | https://github.com/CPJKU/beat_this |
| FireRedVAD (speech, singing and music model), by FireRedTeam | `fireredvad_aed.onnx`; its mean and scale in `SingingModel.java` | Apache-2.0 (`LICENSES/Apache-2.0.txt`) | https://github.com/FireRedTeam/FireRedVAD |
| ONNX Runtime 1.32.0 | `libonnxruntime.so`, `libonnxruntime4j_jni.so` | MIT; the libraries inside it: `LICENSES/ONNX-Runtime-ThirdPartyNotices.txt` | https://github.com/microsoft/onnxruntime |
| Microsoft 1DS telemetry client, part of ONNX Runtime's official build and switched off here (`Models.java`) | inside `libonnxruntime.so` | Apache-2.0 (`LICENSES/Apache-2.0.txt`) | https://github.com/microsoft/cpp_client_telemetry |
| Signalsmith Stretch 1.4.0 and Signalsmith Linear 0.6.6 | inside `libautomix_loopmix.so` | MIT | https://github.com/Signalsmith-Audio/signalsmith-stretch, https://github.com/Signalsmith-Audio/linear |

The AGPL-3.0 text is in `LICENSES/AGPL-3.0.txt`. Section 13 of both licenses allows combining the two; the AGPL parts stay under the AGPL.

## CPJKU/beat_this

```
MIT License

Copyright (c) 2024 Institute of Computational Perception, JKU Linz, Austria

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.

```

## microsoft/onnxruntime

```
MIT License

Copyright (c) Microsoft Corporation

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.

```

## Signalsmith-Audio/signalsmith-stretch

```
MIT License

Copyright (c) 2022 Geraint Luff / Signalsmith Audio Ltd.

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.
```

## Signalsmith-Audio/linear

```
MIT License

Copyright (c) 2025 Signalsmith Audio

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.

```

