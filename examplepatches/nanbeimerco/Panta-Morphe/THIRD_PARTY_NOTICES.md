# Third-Party Notices

Panta-Morphe is an unofficial Morphe patch source for Google Keyboard (Gboard)
that combines PixelBoard patches with the Mozkey Japanese IME engine and Zenz
neural conversion support.

- This project is **not** affiliated with, endorsed by, or supported by Google LLC.
- **No Google/Gboard APK binaries or proprietary assets are distributed in this
  repository or its GitHub Releases.**

This document reproduces the copyright notices, license terms, and required
disclaimers for all third-party software, models, icons, and dictionary data
used or distributed alongside Panta-Morphe.

---

## 1. PixelBoard (Base Morphe Patch Framework & Gboard Patches)

- **Repository**: https://github.com/Akshayykadam/PixelBoard
- **Maintainer**: Akshay Kadam (`@Akshayykadam`)
- **Upstream Gboard Patch Framework**: Jason Wu (`@jasonwu1994`)
- **Additional Upstream Contributors**: Francisco Valentim Castilho (`@franciscovalentim`),
  AnhDuck (`@AnhDuck`), Akash Mahedy (`@akashmahedy`), Paolo Del Casale (`@PaoloDelCasale`),
  Animesh Ahilya (`@animeshahilya`), AbdulAziz Hatem (`@AbdulAziz-Hatem`), Alin Cornel (`@alincornel`)
- **License**: GNU General Public License v3.0 (see `LICENSE`)

---

## 2. Mozkey & Google Mozc (`libmozkey.so` and `mozc.data`)

- **Mozkey**: https://github.com/koyasi777/mozkey (by `koyasi777`)
- **Upstream Mozc**: https://github.com/google/mozc
- **Engine Source License**: BSD 3-Clause License

```text
Copyright 2010-2018, Google Inc.
All rights reserved.

Redistribution and use in source and binary forms, with or without
modification, are permitted provided that the following conditions are
met:

  * Redistributions of source code must retain the above copyright
    notice, this list of conditions and the following disclaimer.
  * Redistributions in binary form must reproduce the above
    copyright notice, this list of conditions and the following disclaimer
    in the documentation and/or other materials provided with the
    distribution.
  * Neither the name of Google Inc. nor the names of its
    contributors may be used to endorse or promote products derived from
    this software without specific prior written permission.

THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS
"AS IS" AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT
LIMITED TO, THE IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR
A PARTICULAR PURPOSE ARE DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT
OWNER OR CONTRIBUTORS BE LIABLE FOR ANY DIRECT, INDIRECT, INCIDENTAL,
SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES (INCLUDING, BUT NOT
LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES; LOSS OF USE,
DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND ON ANY
THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT
(INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE
OF THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
```

### Dictionary Data Notices (`mozc.data` / `src/data/dictionary_oss/`)

#### NAIST / IPAdic & ICOT Free Software Notice

```text
Copyright 2000, 2001, 2002, 2003 Nara Institute of Science
and Technology.  All Rights Reserved.

Use, reproduction, and distribution of this software is permitted.
Any copy of this software, whether in its original form or modified,
must include both the above copyright notice and the following
paragraphs.

Nara Institute of Science and Technology (NAIST),
the copyright holders, disclaims all warranties with regard to this
software, including all implied warranties of merchantability and
fitness, in no event shall NAIST be liable for
any special, indirect or consequential damages or any damages
whatsoever resulting from loss of use, data or profits, whether in an
action of contract, negligence or other tortuous action, arising out
of or in connection with the use or performance of this software.

A large portion of the dictionary entries
originate from ICOT Free Software.  The following conditions for ICOT
Free Software applies to the current dictionary as well.

Each User may also freely distribute the Program, whether in its
original form or modified, to any third party or parties, PROVIDED
that the provisions of Section 3 ("NO WARRANTY") will ALWAYS appear
on, or be attached to, the Program, which is distributed substantially
in the same form as set out herein and that such intended
distribution, if actually made, will neither violate or otherwise
contravene any of the laws and regulations of the countries having
jurisdiction over the User or the intended distribution itself.

NO WARRANTY

The program was produced on an experimental basis in the course of the
research and development conducted during the project and is provided
to users as so produced on an experimental basis.  Accordingly, the
program is provided without any warranty whatsoever, whether express,
implied, statutory or otherwise.  The term "warranty" used herein
includes, but is not limited to, any warranty of the quality,
performance, merchantability and fitness for a particular purpose of
the program and the nonexistence of any infringement or violation of
any right of any third party.

Each user of the program will agree and understand, and be deemed to
have agreed and understood, that there is no warranty whatsoever for
the program and, accordingly, the entire risk arising from or
otherwise connected with the program is assumed by the user.

Therefore, neither ICOT, the copyright holder, or any other
organization that participated in or was otherwise related to the
development of the program and their respective officials, directors,
officers and other employees shall be held liable for any and all
damages, including, without limitation, general, special, incidental
and consequential damages, arising out of or otherwise in connection
with the use or inability to use the program or any product, material
or result produced or otherwise obtained by using the program,
regardless of whether they have been advised of, or otherwise had
knowledge of, the possibility of such damages at any time during the
project or thereafter.  Each user will be deemed to have agreed to the
foregoing by his or her commencement of use of the program.  The term
"use" as used herein includes, but is not limited to, the use,
modification, copying and distribution of the program and the
production of secondary products from the program.

In the case where the program, whether in its original form or
modified, was distributed or delivered to or received by a user from
any person, organization or entity other than ICOT, unless it makes or
grants independently of ICOT any specific warranty to the user in
writing, such person, organization or entity, will also be exempted
from and not be held liable to the user for any such damages as noted
above as far as the program is concerned.
```

#### Okinawa Dictionary Notice

```text
Public Domain Dataです。使用・変更・配布に関しては一切の制限をつけません。
商品などに組み込むことも自由に行なってください。すでにいくつかの辞書には沖縄辞書が採用されています。
勝手ながら、沖縄辞書に寄贈された辞書も in the Public Domain 扱いとさせていただきます。
```

---

## 3. Zenz v3.2 small GGUF (`zenz-v3.2-small-Q5_K_M.gguf`)

- **Author / Project**: Keita Miwa (`Miwa-Keita`, azooKey)
- **Source Repository**: https://huggingface.co/Miwa-Keita/zenz-v3.2-small-gguf
- **Original Model File**: `ggml-model-Q5_K_M.gguf` (commit `c67e03e`)
- **License**: Creative Commons Attribution-ShareAlike 4.0 International (CC BY-SA 4.0) — https://creativecommons.org/licenses/by-sa/4.0/
- **Indication of Changes**: Model weights are redistributed unmodified; only the filename was changed from `ggml-model-Q5_K_M.gguf` to `zenz-v3.2-small-Q5_K_M.gguf` for release clarity. Any derivative or modified model must also be distributed under CC BY-SA 4.0.
- **Privacy Note**: Zenz conversion correction runs entirely on-device via `libzenz.so`; user input is not sent to external servers by this feature.

---

## 4. llama.cpp / ggml (`libzenz.so`)

- **Project**: `ggml-org/llama.cpp`
- **Repository**: https://github.com/ggml-org/llama.cpp
- **License**: MIT License

```text
MIT License

Copyright (c) 2023-2025 The ggml authors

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

---

## 5. Lucide Icons

- **Project**: Lucide (https://lucide.dev)
- **License**: ISC License

```text
ISC License

Copyright (c) for portions of Lucide are held by Cole Bemis 2013-2022 as part of Feather (MIT).
All other copyright (c) for Lucide are held by Lucide Contributors 2022.

Permission to use, copy, modify, and/or distribute this software for any
purpose with or without fee is hereby granted, provided that the above
copyright notice and this permission notice appear in all copies.

THE SOFTWARE IS PROVIDED "AS IS" AND THE AUTHOR DISCLAIMS ALL WARRANTIES
WITH REGARD TO THIS SOFTWARE INCLUDING ALL IMPLIED WARRANTIES OF
MERCHANTABILITY AND FITNESS. IN NO EVENT SHALL THE AUTHOR BE LIABLE FOR
ANY SPECIAL, DIRECT, INDIRECT, OR CONSEQUENTIAL DAMAGES OR ANY DAMAGES
WHATSOEVER RESULTING FROM LOSS OF USE, DATA OR PROFITS, WHETHER IN AN
ACTION OF CONTRACT, NEGLIGENCE OR OTHER TORTIOUS ACTION, ARISING OUT OF
OR IN CONNECTION WITH THE USE OR PERFORMANCE OF THIS SOFTWARE.
```

---

## 6. Build & Patching Tooling Dependencies

- **Morphe (`app.morphe.patches` / `morphe-patcher`)**: https://github.com/MorpheApp — GNU General Public License v3.0
- **Google Gson (`com.google.code.gson:gson`)**: https://github.com/google/gson — Apache License 2.0
- **smali / dexlib2 (`com.android.tools.smali`)**: https://github.com/google/smali — BSD 3-Clause License
