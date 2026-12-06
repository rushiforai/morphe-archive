# Online shared NG — in development

オンライン共有NGは開発中です。アプリの現行仕様と検証範囲は
[実装・検証記録](../../docs/shared-ng-review-implementation.md)を参照してください。

個人NGは同意後に収集し、保存イベントから変更分を送信します。GASはInboxで審査し、
承認済みの条件だけを直接配信します。細かな板名や有効期間は送らず、親掲示板の区分を利用します。
NGワードは空白を除いて5文字以上とし、英字だけの条件は除外します。
アプリ側では必要な報告数・掲示板・種類・個別除外を設定できます。

審査は辞書一致を要求せず、基本形式を満たす文字列・正規表現を自動承認します。
NGワードの5文字以上・英字のみ不可は維持します。Java正規表現の構文は受信アプリで検査し、
コンパイルできない条件だけを無視します。旧アプリへ正規表現は配信しません。
審査済み履歴はNG_ID／NG_Word／NG_Wacchoi／NG_Name／NG_Reporter／NG_Otherへ移動し、
Inboxは未審査の受信キューとして使います。ID・ワッチョイを含め、期限による削除はしません。
移動前の退避ジャーナルから途中失敗を復旧します。配信キャッシュは100KB制限に合わせて分割し、
全片とハッシュが一致する場合だけ読み込みます。

管理用GASソース・配備情報・実データは今回のアプリReleaseへ追加しません。
下記のCode.jsプロトタイプは過去の参照用で、現行の受付・審査・配信方式とは異なります。

### 特定reporterの受付・配信除外

GASのスクリプト プロパティ `IGNORED_REPORTERS` に、除外するreporterの64桁小文字hexを
改行またはカンマ区切りで指定します。端末のdevice値ではなく、シートのreporter値です。
有効な報告には通常形式の成功応答とACKを返し、新しい報告はシートへ保存しません。
既存の履歴は保持し、配信の票数から除外します。他のreporterの同じ条件は配信を継続します。
除外設定ごとに配信キャッシュを分離します。解除後のキャッシュ更新は通常の最大4分です。
このGASコードの導入時は既存Webアプリデプロイを新しいバージョンへ更新します。
以後、除外設定の編集にアプリのパッチ更新やGAS再デプロイは必要ありません。

### GitHubから審査済みルールを配信

スプレッドシートとApps Scriptで報告を受け付け、GitHubへ配信するのは審査済みの条件です。
アプリの標準接続先は `areteruhiro/Haiagaru-Morphe` の `dev` ブランチにある
`rules/shared-ng.json` を優先し、取得できない場合は現在のApps Script配信を使います。
同期結果には受信元が表示されます。

公式配信は、既定ブランチの GitHub Actions「Publish reviewed shared NG」が毎時更新します。
Actions から同じワークフローを手動実行できます。更新にはその実行の短期トークンを使用します。
初回作成時は公開済みの審査済み応答を `rules/shared-ng.json` に配置します。
以後は形式とリビジョンを検証し、内容が変わったときだけ更新します。
未審査の受付データやクラッシュログは配信対象外です。

独自環境で Apps Script 側から配信する場合は `Publish.gs` を使用します。
対象リポジトリの Contents の読み書き権限を持つトークンを `GITHUB_FEED_TOKEN` に設定すると、
「共有NG」メニューから手動配信と毎時配信を設定できます。一つの配信先に定期配信を重複設定しないでください。

---

# Online shared NG — isolated prototype

Not deployed. Android standard NG hooks and UI are NOT connected yet. No automatic
upload occurs. Existing dirty Android changes on this branch predate this feature.

## GAS setup (manual, limited trial only)

Copy Code.js to a new GAS V8 project. Set Script Properties:

- SPREADSHEET_ID: private spreadsheet ID.
- CLIENTS_JSON: `{"trial-001":{"tokenHash":"<SHA256 of a cryptographically random token>","disabled":false,"reviewOnly":true}}`
- RULES_JSON: `[{"term":"死ね","weight":2},{"term":"氏ね","weight":1},{"term":"消えろ","weight":1},{"term":"くたばれ","weight":2},{"term":"殺すぞ","weight":2},{"term":"黙れ","weight":1}]`

Generate tokens with a password manager / secure random generator. Never put actual
tokens in Git, URLs, logs, or the spreadsheet. Provision client IDs manually using
ASCII letters, numbers and hyphens. Keep new clients reviewOnly until reviewed.
Run setupSharedNg once. Deploy as owner only after a private test; sheet remains
private. POST is authenticated, GET intentionally publishes approved aggregate targets.
Android must follow GAS ContentService redirects and inspect JSON `ok`, not HTTP alone.

POST: `{version:1,action:"report",reporterId,token,reports:[{reportId,service,site,board,date,type,value,body?}]}`.
Use UUID report IDs. Persist retries with the same ID. `ack` acknowledges accepted or
duplicate reports. Max 20 reports / 64KiB per batch, 200 new targets per reporter UTC day.
Do not send body without explicit opt-in. Shared imports MUST NOT generate reports.

GET: `?service=edge&site=bbs.eddibb.cc&board=liveedge&revision=<previous>`.
Changed response is a full replacement for that exact scope, not an append delta.
Unchanged response omits entries. Cache locally; suggested polling 6h with jitter.
On error retain last valid snapshot. Expire entries locally even when offline.
MinLevel 1=minimal, 2=weak, 3=standard, 4=strong, 5=hard; apply entries where
minLevel <= chosen level. Keep personal allowlists and type toggles on the client.

## Word research and initial editorial seed (2026-10-22)

There is no verified official universal "5ch inappropriate word list". Above terms
are OUR provisional editorial candidates, not an official/legal classification.
Quoted warnings, fictional dialogue and discussions can match: words only add at
most two points, never promote one reporter beyond hard. This is not context-aware.
No list based on protected identity, political belief or diagnosis is included.

Neutral slang `草`, `w`, `www`, `乙`, `ワロタ`, `kwsk`, `今北産業`, `ROM` has zero
weight. Do not classify Internet slang itself as abuse. Broad ambiguous insults
are excluded from initial seed pending false-positive review.

Research references:
- https://www.saferinternet.or.jp/bullying/ (handling harmful posts / evidence)
- https://www.moj.go.jp/content/001448892.pdf (expression and online defamation)
- https://www.city.otsu.lg.jp/material/files/group/225/nettomanyuarunettoyougosyuu.pdf (Internet terminology; laughter-related slang)

These references guide caution; they do not endorse the chosen terms or weights.
The seed above is public. Actual operational rules may be changed in private GAS
properties and are never returned by API; secrecy cannot prevent inference.

## Limits / unfinished

- Node tests cover pure policy only, not GAS persistence, HTTP, authentication or devices.
- Every request scans sheet history: limited trial, not public-scale production.
- No historical body retention cleanup, token rotation UI, withdrawal, posting proof,
  diff journal, server cache, flood protection before GAS invocation, or admin UI yet.
- Disabling a client excludes past votes on next GET; already downloaded clients
  see the change on their next refresh. Not an instant remote deletion guarantee.
- ID expiry currently UTC date + 48h, all types alike: provisional, must align with
  board-specific identity lifetime/timezone before production. Host moves are not merged.
- Header/row schema should not be changed manually. Reject malformed input; body is
  stored inside JSON, not interpreted as a spreadsheet formula.
- No automatic deployment to the user-provided project or writes to their sheet.

Run local policy tests: `node server/shared-ng/Code.test.cjs`.
