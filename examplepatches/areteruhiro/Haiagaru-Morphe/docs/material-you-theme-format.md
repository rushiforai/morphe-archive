# Haiagaru Material You 自作テーマ仕様（Version 1）

Haiagaru 1.89.0以降の ChMate 0.8.10.191 dev／0.8.10.242 dev で、Version 1の自作テーマを読み込み・書き出しできます。

パッチ適用後、Haiagaru設定で「Material」を検索し、「この機能を利用する（ダウンロード）」から配色データ（617 B）を取得します。「基本設定 → 追加ライブラリ」からも取得できます。取得後に「Material Youを使う」をオンにします。[導入ガイド](material-you-guide.md)

## 自作テーマを取り込む

1. 下の JSON を UTF-8 で `theme.json` として保存します。
2. 任意の画像を `icons/` フォルダに入れます。
3. `theme.json` と `icons/` を ZIP にします。ZIP の直下に `theme.json` が必要です。
4. Haiagaru 設定の検索で「Material」を開き、「テーマの保存・読み込み・共有」から「画像付きテーマZIPを読み込む」を選択します。

例のファイル構成:

```text
my-theme.zip
  theme.json
  icons/
    cat.png
    moon.webp
    flower.jpg
```

```json
{
  "version": 1,
  "values": {
    "materialYouPalette": "#EDF1F7,#182230,#3976B4",
    "materialYouResponseStyle": 3,
    "materialYouReplyIconStyle": 5,
    "materialYouResponseDetails": 0,
    "materialYouComposerStyle": 2
  }
}
```

JSON だけのテーマは、設定の「テーマのJSONを読み込む」から貼り付けて使用できます。未指定の設定項目は現在値を維持します。

## 設定項目

| キー | 型 | 値 |
| --- | --- | --- |
| materialYouPalette | 文字列 | 空文字（現在の ChMate 配色）、wallpaper、または背景色・文字色・アクセント色をカンマ区切りの #RRGGBB で指定 |
| materialYouResponseStyle | 整数 | 0: 標準、1: カード、2: コンパクトチャット、3: 吹き出しチャット |
| materialYouReplyIconStyle | 整数 | 0: なし、1: 番号、2: 人物、3: 吹き出し、4: 星、5: 投稿者ごとに自動 |
| materialYouComposerStyle | 整数 | 0: 従来の詳細入力、1: Material You ダイアログ、2: 簡易入力 |
| materialYouResponseDetails | 整数 | 下の表の数値を足す |
| materialYouResponseLineChars | 整数 | 0: 自動、10〜100: 1行の全角文字数の目安（1.89.1以降） |
| materialYouScreen_home | 文字列 | HOME の配色 |
| materialYouScreen_threads | 文字列 | スレ一覧の配色 |
| materialYouScreen_responses | 文字列 | レス一覧の配色 |
| materialYouScreen_settings | 文字列 | 設定画面の配色 |
| materialYouScreen_posting | 文字列 | 書き込み画面の配色 |
| materialYouScreen_viewer | 文字列 | ビューアの配色 |

画面別の配色は共通配色と同じ形式です。空文字は共通配色を継承します。

### 詳細表示の値

| 値 | 効果 |
| --- | --- |
| 1 | 余白を広くする |
| 2 | 引用を強調 |
| 4 | リンクを強調 |
| 8 | 投稿者情報を強調 |
| 16 | 名前を非表示 |
| 32 | IDを非表示 |
| 64 | ﾜｯﾁｮｲ・トリップを非表示 |
| 128 | 日時を非表示 |
| 256 | 投稿一覧ポップアップを広くする（1.89.1以降は幅と最小の高さを拡大） |

例: ID と日時を非表示にしてポップアップを広くするには `32 + 128 + 256 = 416` を指定します。0 は全項目オフです。

## 画像アイコン

- PNG、JPEG、WebP の静止画像を利用できます。128×128px 程度の正方形を推奨します。画像は正方形に中央から切り抜きます。
- 最大64枚、1枚1MiB、ZIP全体16MiB以下、画像の縦横は最大4096pxです。
- ファイル名は英数字、アンダースコア、ハイフンが使用できます。拡張子以外は最大64文字です。
- 自動アイコン（`materialYouReplyIconStyle: 5`）では、投稿者の識別情報をハッシュ化してファイル名順の画像一覧から選択します。同じ投稿者は画像が変わらず、別の投稿者が同じ画像になる場合もあります。
- レスの長押しで設定した個別アイコンは優先されます。人物アイコンの20色から個別に指定することもできます。「共通設定に戻す」で再び自動選択を適用します。
- アイコンを登録していない場合は、20色の内蔵人物アイコンから投稿者ごとに自動で割り当てられます。
- 別のZIPを取り込むと画像一覧が置き換わります。「画像アイコンを解除」で内蔵アイコンに戻せます。

## 配布

編集可能な `theme.json` と使用許諾を確認した画像をZIPにまとめて共有できます。個人の投稿者IDごとの設定や認証情報はテーマZIPに含めません。

アプリの「画像付きテーマZIPを書き出す」では、現在の配色・配置設定と登録中の画像をまとめたZIPを作成できます。
