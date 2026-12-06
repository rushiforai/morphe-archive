# 🔤 Sidepeek Lab Patches

Morphe 修補來源，一個來源同時有：

- **LINE**：自訂字型（`[General] Custom font`）
- **Spotify**：[Spicetify Android patches](https://github.com/spicetify/morphe-patches) 1.3.0 全部的修補，
  加上 Spicetify 擴充功能「**保持單曲循環**」

在 Morphe Manager 加入這個來源：
https://morphe.software/add-source?github=Sidepeekapp/line-font-patches/tree/main

## LINE：自訂字型

`[General] Custom font` 把手機裡的字型檔設成 LINE 主題的字型。選這個修補，在「Font file」選項填
`.ttf`、`.otf` 或 `.ttc` 檔的完整路徑（例如 `/storage/emulated/0/Download/MyFont.ttf`）。
LINE 沒用主題字型畫的文字（例如 Jetpack Compose 畫面）可能還是系統字型。支援 LINE 26.14.0，其他版本是實驗性的。

## Spotify：Spicetify + 保持單曲循環

只支援 Spotify 9.2.4.2644（ARM64）。各個修補的說明、設定方式和注意事項請看
[Spicetify Android patches 的說明](https://github.com/spicetify/morphe-patches#readme)。

**保持單曲循環**：單曲循環開著的時候換歌（下一首、上一首、點別的歌），換過去的歌也自動單曲循環；
自己按掉單曲循環就恢復正常。安裝 Spicetify extensions 修補後，到 Spotify
「設定和隱私 → Spicetify → Spicetify Marketplace → Extensions」打開「保持單曲循環」。
在「根據你有興趣的…」這類自動推薦裡，Spotify 會鎖住循環按鈕（原因 `autoplay`），這時改成歌快播完時自動跳回開頭重播，
循環按鈕看起來還是關的。它在 Spicetify 設定頁會顯示目前狀態和最後遇到的問題。

## 🛠️ 自己編譯

```sh
./gradlew :patches:test buildAndroid
```

修補包在 `patches/build/libs/patches-*.mpp`。Morphe 的函式庫放在 GitHub Packages，需要有 `read:packages`
權限的 `GITHUB_ACTOR` / `GITHUB_TOKEN`，或先從 MorpheApp 的原始碼 `publishToMavenLocal`。

發布方式：`.mpp` 放在 `dist/`，`patches-bundle.json` 的 `download_url` 指向它（這個 repo 沒有自動發布的 workflow）。

## 📜 授權

GNU General Public License v3.0（[LICENSE](LICENSE)）。Spotify 的部分改自
[spicetify/morphe-patches](https://github.com/spicetify/morphe-patches)，保留其 [NOTICE](NOTICE)。
