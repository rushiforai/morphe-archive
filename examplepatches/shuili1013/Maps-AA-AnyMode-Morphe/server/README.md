# 回報與審核

App 和網頁送出的回報都到這裡，管理者在 `/admin/` 審核。Cloudflare Worker 加 D1，沒有其他服務。

- `src/check.ts`：回報可以有哪些內容。`src/index.ts`：網址。`src/access.ts`：檢查 Cloudflare Access 的登入。
- `public/`：回報表單。`public/admin/`：審核頁，沒登入時 Worker 不會給。
- 資料庫不存 IP、裝置或姓名。改速限這類回報不收位置。

## 在自己的電腦試

```sh
npm ci
npm run seed
printf 'LOCAL_ADMIN=yes\nTURNSTILE_SECRET=1x0000000000000000000000000000000AA\n' > .dev.vars
npx wrangler d1 migrations apply DB --local
npx wrangler d1 execute DB --local --file points.sql
npm run dev
```

表單在 http://localhost:8787/ ，審核在 http://localhost:8787/admin/ 。測試：`npm test`。

App 用 `./gradlew :app:assembleDebug -Preports=http://localhost:8787/` 建置，再執行 `adb reverse tcp:8787 tcp:8787`。沒有給 `reports` 時，App 不會出現回報按鈕。

## 上線

在 https://pamogug.shuili.dev/report/ ，2026-12-30 起。資料庫是 Cloudflare D1 的 `pamogug-reports`。

- 改了程式：`npx wrangler login`，再 `npm run deploy`。
- 執法點更新後：`npm run seed`，再 `npx wrangler d1 execute DB --remote --file points.sql`。
- 審核頁：在 Cloudflare Zero Trust 為 `pamogug.shuili.dev/admin` 建一個 Access 應用程式，只允許管理者，把團隊名稱和 AUD 填進 `wrangler.jsonc` 的 `ACCESS_TEAM`、`ACCESS_AUD` 再部署。沒填的話，任何人都進不了審核頁。
