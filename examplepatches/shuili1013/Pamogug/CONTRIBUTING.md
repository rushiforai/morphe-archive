# 參與方式 / Contributing

[English below](#english)

## 回報問題

- 請用 issue 範本：「問題回報」或「相機有誤或缺少」。先搜尋有沒有人回報過。
- **不要貼出**登入權杖、密碼、電子郵件、金鑰檔、你的位置或行車路線，也不要貼整份系統紀錄（logcat）。截圖請遮住這些內容。貼錯了請立刻刪除，並到 Google 帳號登出那支手機；編輯過的 issue 仍看得到舊內容。
- **不要附上** Google 地圖的 APK、APKM 或修補後的 APK。

## 相機資料

- 只收有出處的資料：政府公告、開放資料，或你自己在現場看到的情形。
- 不要從其他 App 或網站複製資料。
- 回報後不會立刻改變 App。資料要等新版本，官方名單只有原提供機關能更正。

## 送出程式碼

1. 較大的修改請先開 issue 討論。
2. 一個 pull request 只做一件事，並寫明怎麼測試、在什麼手機與車機上測過。沒有測過就寫沒有測過。
3. 送出前先執行 `patch` 的建置，以及 `manager` 的 `:app:testDebugUnitTest`。建置方式見 [README](README.zh-TW.md#從原始碼建置)。改到資料工具時，也執行 `python -X utf8 patch/tools/camera_points/test_camera_points.py`。
4. 使用別人的程式時，要寫出來源、作者與授權，並更新 [NOTICE](NOTICE)。授權必須與 GPLv3 相容。
5. 不要加入 Google、Morphe 或其他專案的標誌與圖示。
6. 你送出的程式碼會以 GPLv3 或更新版本釋出。
7. 不要提交金鑰、權杖、`local.properties`、任何 APK，或含有個人位置的測試資料。

文字請用繁體中文與英文各寫一份，意思要相同。中文的長度單位用「公尺」。

---

## English

### Reporting problems

- Please use an issue template: "Problem report" or "Wrong or missing camera". Search first whether someone has reported it.
- **Do not post** sign-in tokens, passwords, e-mail addresses, key files, your location or routes you drove, nor a full system log (logcat). Cover such things in screenshots. If you posted one by mistake, delete it at once and sign that phone out in your Google account; the old text of an edited issue can still be seen.
- **Do not attach** an APK or APKM of Google Maps, or a patched APK.

### Camera data

- Only data with a source is taken: government notices, open data, or what you saw at the place yourself.
- Do not copy data from other apps or websites.
- A report does not change the app at once. Data comes with new versions, and only the agency that provides an official list can correct it.

### Sending code

1. Please open an issue first for larger changes.
2. One pull request does one thing. Say how you tested it, and on which phone and car screen. If you did not test it, say so.
3. Before sending it, run the build of `patch` and `:app:testDebugUnitTest` of `manager`. See the [README](README.md#building-from-source) for how to build. If you change the data tools, also run `python -X utf8 patch/tools/camera_points/test_camera_points.py`.
4. When you use someone else's code, name the source, author and licence, and update [NOTICE](NOTICE). The licence must be compatible with GPLv3.
5. Do not add logos or icons of Google, Morphe or other projects.
6. The code you send is released under GPLv3 or later.
7. Do not commit keys, tokens, `local.properties`, any APK, or test data with personal locations.

Please write texts in both Traditional Chinese and English with the same meaning.
