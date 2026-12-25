# nicoid Re v2.6.3-dev.9 / 最終品質監査（非公開検証）

基準は SHA-256 `046cba1119e05232b5b8cc5f01dacab36a1e6d46f3a36bdfc84aa0b8d7f185bf` の dev.8 である。通常 Gradle 成果物と監査候補の配布形式は異なる。正式版・dev 配信はこの変更では行わない。

## 実装範囲

| 修正 | 実 DEX に基づく以前の問題と処置 |
|---|---|
| BulkSelection | WeakHashMap の値から弱キーに戻る保持経路を弱参照化。明示終了と通常の選択更新を維持 |
| LocalPlaylistData | 重複動画を含む移動先で長さ/投稿日を失う場合、欠損値に限り同一動画の矛盾しない既知値を引き継ぐ。既存順序・登録日時・トランザクションを維持 |
| CommentClock / Media3VideoPlayer | 再生意思と実際の再生中状態を分離し、バッファ・抑制・停止中のコメント位置補間を止める。既存 transport ABI、native fallback、タブ/ミニ引継ぎは変更しない |
| HistoryRules | 正規 watch URL の不正 suffix を拒否して既存の正規動画 ID fallback を可能にする |
| VideoInfoCounts / VideoCountRules | 3桁以外の不正 comma 区切りを値に変換しない線形検査。未知/64bit/通常数字の既存処理を維持 |
| LegacyRelay9 | 非 Cast の旧リレーを loopback/個別 ephemeral port/セッション固有経路へ分離し、転送を解決済み media URI に限る。停止状態を所有者ごとに管理する。TLS は platform trust と hostname verification、Cookie は元の structured CookieStore の scope/期限/安全なヘッダー値と HTTPS に従う。Cast LAN port と capability-based HLS dispatch を維持。詳細は別途監査・端末試験の対象 |
| 旧 WebView / VideoDetails | 既存共通 WebView security 設定を従来未適用の stock 子タブにも適用。初期安全 HTTP(S) URI とユーザー操作のブラウザー遷移を維持し、unsafe scheme を実行しない |
| Android 8/8.1 | Download/Cast 見出しと MP4/MP3 MediaExtractor の API28 専用呼び出しを実 SDK 判定で保護。旧 API の sample buffer capacity と途中終了の失敗処理を検査し、API28 以上の経路を維持 |

アプリの新規型は `LegacyRelay9` とその内部 State だけである。既存 stock h は method-delta の所有者として追加するが型自体は既存 APK にある。Manager/JVM の既存 required-class inventory に同じ2型を追加し、歴史的な証明リストを緩めない。既存の Cast SDK 1 shard 中のアプリ専用 Picker 1 型のみを変更する。MPE Material、Media3、第三者ライブラリ、資源、ゲームは変更しない。

## 再現

```sh
python3 porting/revisions/v2.6.3-dev.9/reproduce.py --cache /path/to/verified-inputs --output /path/to/dev9.mpp
```

CI は公開 v2.6.2 MPP の固定 SHA から dev.8 までを段階再現し、dev.9 の exact class overlay と `candidate.sha256` を検査する。`--base-dev8` は同一 SHA の既存ローカル候補を用いる省資源検証用である。全9 DEX の Adler32/SHA-1、型 ID 範囲、outer DEX038、クラス集合、inner ZIP entries と意図した変更範囲を検査する。SDK37.2 optional Apache jar は既存固定公式 archive/Pub SHA1 と抽出 SHA-256 を照合する。stock APK は候補の生成に不要で、実 Patcher 適用・独立回帰のみに用いる。

回帰 source は `ui/`、`playback/`、`qa/`、`security/`、`api/` と `audit/`。ホスト JVM、実 DEX の instruction-slice/呼出グラフ、ネットワーク合成 fixture、実 Patcher 適用を区別する。実端末 ART/描画、実会員サービス、Cast機材、音声・動画同期/測定値、長時間電池/ANR はクラウドホスト試験の範囲外であり、実機確認とは扱わない。利用者による dev.8 の動作確認は dev.9 の確認を意味しない。
