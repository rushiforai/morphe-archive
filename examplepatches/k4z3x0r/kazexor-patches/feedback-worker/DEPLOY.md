# Hướng dẫn Deploy Trạm Nhận Báo Lỗi & Phản Hồi Zaxor (Miễn phí 100% — 2 phút)

Trạm trung gian Cloudflare Worker nhận báo cáo 1 chạm từ **Cài đặt Zaxor → Gỡ lỗi → Gửi phản hồi & báo lỗi**, lọc spam 5 lớp, **tự mở GitHub Issue** (gộp trùng nếu nhiều máy cùng lỗi) và **bắn ting-ting + file `zaxor-log.txt` thẳng về Telegram** của bạn.

> **An toàn tuyệt đối:** Toàn bộ token (`GITHUB_TOKEN`, `TELEGRAM_BOT_TOKEN`, `TELEGRAM_CHAT_ID`) nằm trong **Cloudflare Secret**, hoàn toàn **KHÔNG có trong file APK**.

---

## Bước 1 — Tạo Telegram Bot (30 giây)
1. Nhắn `/newbot` cho `@BotFather` trên Telegram để lấy **`TELEGRAM_BOT_TOKEN`**.
2. Tạo 1 Group riêng (ví dụ `Zaxor Bug Alerts`), thêm Bot vừa tạo vào Group đó.
3. Nhắn 1 tin bất kỳ vào Group, mở trình duyệt vào:
   `https://api.telegram.org/bot<TOKEN>/getUpdates`
   để lấy số **`chat.id`** (dạng `-100xxxxxxxxxx`, đó là `TELEGRAM_CHAT_ID`).

## Bước 2 — Tạo GitHub Fine-Grained Token (30 giây)
1. Vào GitHub → **Settings → Developer settings → Personal access tokens → Fine-grained tokens → Generate new token**.
2. Chọn **Only select repositories** → `K4Z3X0R/kazexor-patches`.
3. Ở mục **Repository permissions**, CHỈ bật duy nhất: **`Issues: Read and write`** (tất cả quyền khác giữ `No access`).
4. Copy token đó làm **`GITHUB_TOKEN`**.

## Bước 3 — Deploy lên Cloudflare Workers (1 phút — Free 100.000 lượt/ngày)
Mở terminal ngay trong thư mục `feedback-worker/`:

```bash
npx wrangler login
npx wrangler kv namespace create FEEDBACK_KV
```
Copy `id` của KV vừa tạo dán vào `wrangler.toml` (bỏ dấu `#` ở 3 dòng `[[kv_namespaces]]`), rồi chạy:

```bash
npx wrangler secret put GITHUB_TOKEN
npx wrangler secret put TELEGRAM_BOT_TOKEN
npx wrangler secret put TELEGRAM_CHAT_ID
npx wrangler deploy
```

Wrangler sẽ trả về URL dạng:
`https://zaxor-feedback.<subdomain>.workers.dev`

Kiểm tra nhanh bằng trình duyệt:
`https://zaxor-feedback.<subdomain>.workers.dev/health` → thấy `"ok": true` là xong!

## Bước 4 — Gắn URL vào bản patch (nếu subdomain khác mặc định)
- Mặc định patch dùng `https://zaxor-feedback.k4z3x0r.workers.dev/v1/report`.
- Nếu Cloudflare cấp subdomain khác, khi patch bằng Morphe chỉ cần truyền option cho patch **Bug log**:
  `-e "Bug log" -O "feedbackEndpoint=https://zaxor-feedback.<subdomain>.workers.dev/v1/report"`

## Công tắc ngắt khẩn cấp (Kill Switch)
Nếu bị spam nặng bất thường, vào **Cloudflare Dashboard → Workers → zaxor-feedback → Settings → Variables** đổi `ACCEPT_REPORTS` thành `false` — trạm đóng cổng ngay lập tức trong 1 giây, không cần cập nhật lại APK.
