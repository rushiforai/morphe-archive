## [5.0.7-dev.1](https://github.com/havaem/Gboard-patches/compare/v5.0.6...v5.0.7-dev.1) (2026-12-30)

### ✨ New Features

* **Gboard / Custom Symbols:** redesigned as a panel you open from the toolbar or the **Second Toolbar Row**, on every keyboard language. (upstream)
  * Create up to 32 symbol groups of your own, and keep up to 512 favorites. Long-press and drag to reorder them.
  * Choose 4 to 10 symbols per row, and pin the panel to insert several symbols in a row.
  * Export and import your groups as a JSON file. Groups, favorites and recent symbols are also part of the Patches settings backup.
  * New settings page: **Patches → Keys, Layout & Symbols → Custom Symbols**.

### ⚠️ Changes

* **Gboard / Custom Symbols:** the **♥** shortcut on the comma key and the symbols tab in the emoji keyboard are removed. Open Custom Symbols from the toolbar instead. The 11 built-in categories and your recent symbols are kept when you update.

## [5.0.6](https://github.com/havaem/Gboard-patches/compare/v5.0.5...v5.0.6) (2026-12-29)

### ✨ New Features

* **Gboard / Custom Stickers:** add **Import from web page**. Paste a link, pick from the images on that page and turn them into a sticker pack. Only import images you have the right to use.
* **Gboard / Custom Stickers:** **Import from web page** and **Import pack** can also add to an existing pack. Each pack has its own **Import from file** and **Import from web page**. Images the pack already has are skipped.
* **Gboard / Custom Stickers:** move selected stickers to another pack or a new one. Edits, tags, added times and use counts are kept.
* **Gboard / Custom Stickers:** sort the stickers in a pack by newest, oldest or most used, or keep your own order.
* **Gboard / Custom Stickers:** a **+** tile in front of your packs, recent stickers and typing suggestions opens the sticker settings.
* **Gboard / Simple Calculator:** understands more expressions and gives more precise answers. (upstream)
  * Percentages and discounts in a row (`350×15%`, `100-10%-10%`), powers, square roots, `π`, implicit multiplication such as `3(2+5)`, thousands separators, scientific notation and full-width characters.
  * Answers show up to 6 decimal places instead of 3.
  * A **×** button closes the current suggestion. A new **Supported range and limits** page lists examples.

### 💄 Improvements

* **Gboard:** patch descriptions and option titles are now in English and Vietnamese instead of Chinese and English.

### 🐛 Bug Fixes

* **Gboard / Simple Calculator:** tapping a long expression quickly now inserts the result. The result is no longer added after the expression when an app refuses to delete text or the text field changes. The calculator no longer reads password fields. (upstream)
* **Gboard / Clipboard Enhancements:** new clips show in **Recent** again, and Gboard no longer crashes, when you have more than 100 pinned clips. **Max count** now applies only to unpinned clips, and automatic cleanup no longer deletes pinned ones. (upstream)
* **Gboard:** fix patching errors (`Helper assembler already supplied exception metadata`) on Morphe Manager 2.14.0-dev.1. (upstream)
* **Gboard / Package Rename:** the patch list now shows the correct default app name, **GboardHavaem**.

### ✨ Tính năng mới

* **Gboard / Custom Stickers:** thêm **Nhập từ trang web**. Dán liên kết, chọn ảnh trên trang đó và tạo thành gói sticker. Chỉ nhập ảnh bạn có quyền sử dụng.
* **Gboard / Custom Stickers:** nhập từ trang web và nhập gói có thể thêm vào gói có sẵn. Mỗi gói cũng có mục nhập từ file và nhập từ trang web riêng. Ảnh đã có trong gói sẽ được bỏ qua.
* **Gboard / Custom Stickers:** chuyển các sticker đã chọn sang gói khác hoặc gói mới. Chỉnh sửa, thẻ, thời gian thêm và số lần dùng được giữ nguyên.
* **Gboard / Custom Stickers:** sắp xếp sticker trong gói theo mới nhất, cũ nhất hoặc dùng nhiều nhất, hoặc giữ thứ tự của bạn.
* **Gboard / Custom Stickers:** ô **+** ở trước các gói, sticker gần đây và gợi ý khi gõ sẽ mở phần cài đặt sticker.
* **Gboard / Simple Calculator:** hiểu nhiều biểu thức hơn và cho kết quả chính xác hơn. (upstream)
  * Phần trăm và giảm giá liên tiếp (`350×15%`, `100-10%-10%`), lũy thừa, căn bậc hai, `π`, phép nhân ẩn như `3(2+5)`, dấu phân cách hàng nghìn, ký hiệu khoa học và ký tự toàn chiều rộng.
  * Kết quả hiện tối đa 6 chữ số thập phân thay vì 3.
  * Nút **×** đóng gợi ý hiện tại. Có trang mới liệt kê phạm vi hỗ trợ, giới hạn và ví dụ.

### 💄 Cải tiến

* **Gboard:** mô tả patch và tiêu đề tùy chọn giờ là tiếng Anh và tiếng Việt thay vì tiếng Trung và tiếng Anh.

### 🐛 Sửa lỗi

* **Gboard / Simple Calculator:** chạm nhanh vào biểu thức dài giờ sẽ chèn kết quả. Kết quả không còn bị thêm vào sau biểu thức khi app từ chối xóa văn bản hoặc ô nhập thay đổi. Máy tính không còn đọc ô mật khẩu. (upstream)
* **Gboard / Clipboard Enhancements:** khi có hơn 100 mục đã ghim, mục mới lại hiện trong **Gần đây** và Gboard không còn bị crash. Giới hạn số mục chỉ áp dụng cho mục chưa ghim, và tự động dọn dẹp không còn xóa mục đã ghim. (upstream)
* **Gboard:** sửa lỗi khi patch (`Helper assembler already supplied exception metadata`) trên Morphe Manager 2.14.0-dev.1. (upstream)
* **Gboard / Package Rename:** danh sách patch giờ hiện đúng tên app mặc định là **GboardHavaem**.

## [5.0.6-dev.4](https://github.com/havaem/Gboard-patches/compare/v5.0.6-dev.3...v5.0.6-dev.4) (2026-12-29)

### 💄 Improvements

* **Gboard:** patch descriptions and option titles are now in English and Vietnamese instead of Chinese and English.

### 🐛 Bug Fixes

* **Gboard / Package Rename:** the patch list now shows the correct default app name, **GboardHavaem**.

## [5.0.6-dev.3](https://github.com/havaem/Gboard-patches/compare/v5.0.6-dev.2...v5.0.6-dev.3) (2026-12-28)

### ✨ New Features

* **Gboard / Custom Stickers:** **Import from web page** and **Import pack** can now add to an existing pack, not only create a new one. Each pack also has its own **Import from file** and **Import from web page**. Images the pack already has are skipped.
* **Gboard / Custom Stickers:** move selected stickers to another pack or a new one. Edits, tags, added times and use counts are kept.

### 🐛 Bug Fixes

* **Gboard / Custom Stickers:** recent stickers and the quick insert panel now show moved and edited stickers correctly, and leave out deleted ones.

## [5.0.6-dev.2](https://github.com/havaem/Gboard-patches/compare/v5.0.6-dev.1...v5.0.6-dev.2) (2026-12-28)

### ✨ New Features

* **Gboard / Custom Stickers:** add **Import from web page**. Paste a link, pick from the images on that page and turn them into a sticker pack. Only import images you have the right to use.
* **Gboard / Custom Stickers:** sort the stickers in a pack by newest, oldest or most used, or keep your own order.
* **Gboard / Custom Stickers:** a **+** tile in front of your packs, recent stickers and typing suggestions opens the sticker settings.

## [5.0.6-dev.1](https://github.com/havaem/Gboard-patches/compare/v5.0.5...v5.0.6-dev.1) (2026-12-28)

### ✨ New Features

* **Gboard / Simple Calculator:** understands more expressions and gives more precise answers. (upstream)
  * Percentages and discounts in a row (`350×15%`, `100-10%-10%`), powers, square roots, `π`, implicit multiplication such as `3(2+5)`, thousands separators, scientific notation and full-width characters.
  * Answers show up to 6 decimal places instead of 3.
  * A **×** button closes the current suggestion. A new **Supported range and limits** page lists examples.

### 🐛 Bug Fixes

* **Gboard / Simple Calculator:** tapping a long expression quickly now inserts the result. The result is no longer added after the expression when an app refuses to delete text or the text field changes. The calculator no longer reads password fields. (upstream)
* **Gboard / Clipboard Enhancements:** new clips show in **Recent** again, and Gboard no longer crashes, when you have more than 100 pinned clips. **Max count** now applies only to unpinned clips, and automatic cleanup no longer deletes pinned ones. (upstream)
* **Gboard:** fix patching errors (`Helper assembler already supplied exception metadata`) on Morphe Manager 2.14.0-dev.1. (upstream)

## [5.0.5](https://github.com/havaem/Gboard-patches/compare/v5.0.4...v5.0.5) (2026-12-27)

### ✨ New Features

* **Gboard:** add **Per-App Correction Off**. Turns off autocorrect in the apps you pick and keeps suggestions. No app is picked at first.
* **Gboard:** add **Show All Emoji**. Gboard hides emoji that your system font can't draw; turn this on to keep them in the emoji panel. Its settings page downloads emoji images from Google Noto Emoji. (upstream)

### 🐛 Bug Fixes

* **Gboard / Select all when nothing is selected:** copy and cut now work on the first try. In some apps the first try only selected the text. This covers toolbar buttons, long-press shortcuts and globe-key drags. (upstream)
  * A waiting copy or cut is canceled if you switch text fields, change the selection or do another edit.

### ✨ Tính năng mới

* **Gboard:** thêm **Per-App Correction Off**. Tắt tự động sửa lỗi trong các app bạn chọn và vẫn giữ gợi ý. Ban đầu chưa chọn app nào.
* **Gboard:** thêm **Show All Emoji**. Gboard ẩn các emoji mà font hệ thống không vẽ được; bật tính năng này để giữ chúng trong bảng emoji. Trang cài đặt tải ảnh emoji từ Google Noto Emoji. (upstream)

### 🐛 Sửa lỗi

* **Gboard / Tự chọn tất cả khi chưa chọn gì:** sao chép và cắt hoạt động ngay lần đầu. Trước đây ở một số app, lần đầu chỉ chọn văn bản. Áp dụng cho nút trên thanh công cụ, phím tắt nhấn giữ và thao tác kéo từ phím địa cầu. (upstream)
  * Lệnh sao chép hoặc cắt đang chờ sẽ bị hủy nếu bạn chuyển ô nhập, đổi vùng chọn hoặc thực hiện thao tác sửa khác.

## [5.0.5-dev.3](https://github.com/havaem/Gboard-patches/compare/v5.0.5-dev.2...v5.0.5-dev.3) (2026-12-27)

### 🐛 Bug Fixes

* **Gboard / Select all when nothing is selected:** copy and cut now work on the first try. In some apps the first try only selected the text. This covers toolbar buttons, long-press shortcuts and globe-key drags. (upstream)
  * A waiting copy or cut is canceled if you switch text fields, change the selection or do another edit.

## [5.0.5-dev.2](https://github.com/havaem/Gboard-patches/compare/v5.0.5-dev.1...v5.0.5-dev.2) (2026-12-24)

### ✨ New Features

* **Gboard:** add **Per-App Correction Off**. Turns off autocorrect in the apps you pick and keeps suggestions. No app is picked at first.
* **Gboard:** add **Show All Emoji**. Gboard hides emoji that your system font can't draw; turn this on to keep them in the emoji panel. Its settings page downloads emoji images from Google Noto Emoji.

## [5.0.5-dev.1](https://github.com/havaem/Gboard-patches/compare/v5.0.4...v5.0.5-dev.1) (2026-12-23)

### ✨ New Features

* **Gboard:** same patches as 5.0.4, for the pre-release channel. A **Preview** button shows what these settings do before you turn them on: sticker suggestions while typing (**Custom Stickers**), **Text Expander**, **Suggestion Strip Slots**, **Swipe Space to Switch Language** and the clipboard **Search** button.

## [5.0.4](https://github.com/havaem/Gboard-patches/compare/v5.0.3...v5.0.4) (2026-12-23)

### ✨ New Features

* **Gboard:** a **Preview** button now shows what these settings do before you turn them on: sticker suggestions while typing (**Custom Stickers**), **Text Expander**, **Suggestion Strip Slots**, **Swipe Space to Switch Language** and the clipboard **Search** button.

### ♻️ Improvements

* **Gboard:** shorter text on the settings pages and in the patch list, in English, Vietnamese and Traditional Chinese.
* **Gboard / Suggestion Strip Slots:** a **Show 5 words** switch replaces the slider. Your current choice is kept.
* **Gboard / Text Expander:** **Remove accents** and **Wrap selected text** have their own **Selected text** section, and **Add shortcut** is the bottom button. Deleting a shortcut asks first, and tapping outside the shortcut dialog no longer discards what you typed.
* **Gboard / Custom Stickers:** while selecting stickers, the actions stay above the grid and **Edit selected** is the bottom button. An empty pack hides options that need stickers.
* **Gboard / Per-App Language:** forgetting one app or all apps asks first.
* **Gboard / Per-App Suggestions Off:** the app list shows package names only when two apps share a name.

### 🐛 Bug Fixes

* **Gboard / Backup & Restore:** the clipboard suggestion shows above the keyboard again after importing **Gboard settings** from a Gboard personal data backup. If it is already missing, import a backup again with **Gboard settings** selected, then tap **Restart Gboard**. (upstream)

### ✨ Tính năng mới

* **Gboard:** nút **Xem trước** cho thấy các cài đặt này làm gì trước khi bật: gợi ý sticker khi gõ (**Custom Stickers**), **Text Expander**, **Suggestion Strip Slots**, **Swipe Space to Switch Language** và nút **Tìm** trong clipboard.

### ♻️ Cải thiện

* **Gboard:** chữ trong trang cài đặt và danh sách patch ngắn gọn hơn, ở tiếng Anh, tiếng Việt và tiếng Trung phồn thể.
* **Gboard / Suggestion Strip Slots:** công tắc hiện 5 từ thay cho thanh kéo. Lựa chọn hiện tại được giữ nguyên.
* **Gboard / Text Expander:** bỏ dấu và bọc đoạn đang chọn nằm trong mục riêng, nút thêm từ viết tắt nằm ở dưới cùng. Xóa từ viết tắt sẽ hỏi trước, và chạm ra ngoài hộp thoại không còn làm mất nội dung đang gõ.
* **Gboard / Custom Stickers:** khi chọn sticker, các thao tác luôn nằm trên lưới và nút sửa nằm ở dưới cùng. Gói trống ẩn các tùy chọn cần có sticker.
* **Gboard / Per-App Language:** hỏi trước khi quên một app hoặc tất cả app.
* **Gboard / Per-App Suggestions Off:** danh sách app chỉ hiện tên package khi hai app trùng tên.

### 🐛 Sửa lỗi

* **Gboard / Backup & Restore:** gợi ý clipboard hiện lại trên bàn phím sau khi nhập **cài đặt Gboard** từ bản sao lưu dữ liệu cá nhân. Nếu gợi ý đang bị mất, hãy nhập lại bản sao lưu có chọn cài đặt Gboard rồi khởi động lại Gboard. (upstream)

## [5.0.4-dev.3](https://github.com/havaem/Gboard-patches/compare/v5.0.4-dev.2...v5.0.4-dev.3) (2026-12-22)

### ♻️ Improvements

* **Gboard / Custom Stickers:** while selecting stickers, the actions stay above the grid and **Edit selected** is the bottom button. An empty pack hides options that need stickers, and deleting a pack closes its page.
* **Gboard / Text Expander:** **Add shortcut** is now the bottom button. Deleting a shortcut asks first, and tapping outside the shortcut dialog no longer discards what you typed. **Export shortcuts** shows once you have a shortcut.
* **Gboard / Per-App Language:** tapping an app asks before forgetting its language.
* **Gboard / Per-App Suggestions Off:** the app list shows package names only when two apps share a name.
* **Gboard / Suggestion Strip Slots:** a **Show 5 words** switch replaces the slider. Your current choice is kept.
* **Gboard:** shorter text on these pages and in **Vietnamese Tone Style**, in English, Vietnamese and Traditional Chinese.

## [5.0.4-dev.2](https://github.com/havaem/Gboard-patches/compare/v5.0.4-dev.1...v5.0.4-dev.2) (2026-12-22)

### ♻️ Improvements

* **Gboard:** shorter descriptions on the settings pages and in the patch list, in English, Vietnamese and Traditional Chinese.
* **Gboard / Text Expander:** **Remove accents** and **Wrap selected text** moved to their own **Selected text** section. In the shortcut dialog the app picker looks like a button, and the variable buttons are easier to tap.
* **Gboard / Per-App Language:** **Forget all apps** asks before it clears the list.
* **Gboard / Custom Stickers:** removed the **How to use** section. Packs that are hidden still say so in the list.

## [5.0.4-dev.1](https://github.com/havaem/Gboard-patches/compare/v5.0.3...v5.0.4-dev.1) (2026-12-22)

### 🐛 Bug Fixes

* **Gboard / Backup & Restore:** the clipboard suggestion shows above the keyboard again after importing **Gboard settings** from a Gboard personal data backup. (upstream)
  * Exported Gboard settings no longer include the time of the last clipboard suggestion you tapped, so a backup can't hide clips you copy later.
  * If clipboard suggestions are already missing, import a backup again with **Gboard settings** selected, then tap **Restart Gboard** on the result page. Older backups that still contain this time work too.

## [5.0.3](https://github.com/havaem/Gboard-patches/compare/v5.0.2...v5.0.3) (2026-12-14)

### ✨ New Features

* **Gboard:** new **Suggestion Strip Slots** patch lets the suggestion strip show 5 words instead of 3. It stays at 3 until you pick 5 under **Patches → Keyboard Tools & Shortcuts → Suggestion Strip Slots**. A new count shows after the keyboard reloads.
* **Gboard:** new **Swipe Space to Switch Language** patch (off by default) turns a swipe on the space bar into a language switch: right for the next language, left for the previous one. With one language the swipe still moves the cursor. Needs Android 9 or later.
* **Gboard / Second Toolbar Row:** new **Icons per row** slider under **Patches → Second Toolbar Row → Layout** sets 3 to 10 icons per row, or **Sync** (far left) to follow the main toolbar.
* **Gboard / Second Toolbar Row:** new **Auto-close after tap** hides the row after you tap one of its buttons. A **Pin second toolbar** button in **Edit toolbar buttons** switches this from the keyboard: a filled pin keeps the row open, an outlined pin hides it after a tap. (upstream)
* **Gboard / Snippets & Scripts:** actions can be pinned to the toolbar and to **Second Toolbar Row**, with an auto badge, a borderless text icon or one of 15 built-in icons, and your own badge text (multi-line).
* **Gboard / Snippets & Scripts:** text replaced by a JavaScript action can be undone and redone. The floating panel shows **Undo last** while there is something to undo, and Gboard's undo/redo and the **Undo**/**Redo** entries in **Long-Press Editing Shortcuts** revert the script text first.
* **Gboard / Frosted Glass:** **Key transparency** now also covers suggestion chips, toolbar menu items and clipboard cards.
* **Gboard / Frosted Glass:** the emoji, GIF and sticker pages get the Frosted Glass effect too. The bottom toolbar follows **Background transparency**; its tabs and the search box and back button in the top-left corner follow **Key transparency**, and the selected tab keeps the theme's accent color. (upstream)
* **Gboard / Text Expander:** with text selected, typing an opening mark such as `(`, `[`, `"`, `*` or `“` wraps the selection instead of replacing it, and keeps it selected so `*` twice makes `**bold**`. Off by default; switch it on under **Wrap selected text in brackets and quotes**.
* **Gboard / Toolbar Editing Buttons:** new **Autocorrect on/off** button flips Gboard's Auto-correction setting with one tap. It is translated into German, Spanish, French, Indonesian, Japanese, Korean, Portuguese (Brazil), Russian and Turkish.
* **Gboard / Web Clipboard:** the pairing code can be your own code of 4 to 20 letters or digits. Generated codes are still 4 digits. (upstream)
* **Gboard / Web Clipboard:** settings list **Blocked IP addresses (last 24 hours)** and mark the ones still blocked. The web portal shows a countdown while blocked. (upstream)
* **Gboard / Dictionaries & Predictions:** newer dictionary and grammar model versions. (upstream)

### 🐛 Bug Fixes

* **Gboard / AI Writing Tools:** every writing tool no longer shows "Can't use this tool right now" when the Gboard server backend is selected. (upstream)
* **Gboard / Inline Suggestions:** the gray inline completion now appears after **Text correction > Smart Compose** is turned on. (upstream)
* **Gboard / Signature Bypass:** the landscape keyboard on Android 15 and later no longer leaves an empty strip beside the camera cutout. (upstream)
* **Gboard / Frosted Glass:** the keyboard keeps the Frosted Glass effect in one-handed mode. The empty area beside it is tinted too, the side buttons follow **Key transparency**, and full-width keyboards keep the theme's rounded corners. (upstream)
* **Gboard / Frosted Glass:** the floating toolbar shows again with a hardware keyboard or a stylus, and the keyboard no longer flickers and disappears when switching from the on-screen keyboard to a stylus. (upstream)
* **Gboard / Frosted Glass:** on Android 12L the restore time follows the system animation speed when the keyboard closes, and window attributes are no longer rewritten each time the keyboard shows. (upstream)
* **Gboard / Clipboard:** a just-copied clip no longer stays in "Recent" after you pin it while "Pinned" stays empty. (upstream)
* **Gboard / Custom Stickers:** tagged stickers are no longer suggested above the keyboard in fields that cannot take images, or in fields that do not take that sticker's image type.

### 🔒 Security

* **Gboard / Web Clipboard:** after 5 different wrong pairing codes an IP address (or IPv6 /64) is blocked for 1 minute, even with the right code, so the 4-digit code can no longer be guessed in minutes. Turning Web Clipboard off and on clears all blocks. Codes are compared in constant time.
* **Gboard / Web Clipboard:** only this phone, private-network addresses and VPN addresses such as Tailscale (100.64.0.0/10) can connect, at most 16 requests are read at once, and a request may have at most 100 header lines, so another device cannot crash the keyboard by opening many connections.
* **Gboard / Web Clipboard:** HTTPS now uses a key made on your phone and kept in Android Keystore instead of one shared by every install. Browsers ask you to accept the new certificate once.
* **Gboard / FTP Server:** anonymous login is now off by default, and anonymous users can only read files, never upload, rename or delete. Your saved setting is kept.
* **Gboard / Snippets & Scripts:** importing a scripts file now asks first, shows how many actions it replaces, and shows the file's Global JavaScript, which runs before every script.
* **Gboard / Snippets & Scripts:** the Gemini, Claude and OpenAI examples read the API key from **Script persistent storage** instead of the script text, and scripts refuse to send `Authorization`, API key or token headers over plain `http://` to internet addresses.
* **Gboard / Snippets & Scripts:** a script that timed out can no longer type into the field when its network reply arrives late.
* **Gboard / Backup & Restore:** backups no longer contain the FTP password, the Web Clipboard pairing code and token, the list of blocked Web Clipboard addresses, or script storage entries whose name looks like a secret (such as `geminiApiKey`), and restoring keeps those values on the phone. The rest of script storage is still backed up. LAN FTP and Web Clipboard are no longer ticked by default when restoring.

### ✨ Tính năng mới

* **Gboard:** patch mới **Số ô gợi ý** (Suggestion Strip Slots) cho thanh gợi ý hiện được 5 từ thay vì 3. Mặc định vẫn là 3, chọn 5 trong **Patches → Công cụ & Phím tắt bàn phím → Số ô gợi ý**. Số mới có hiệu lực sau khi bàn phím tải lại.
* **Gboard:** patch mới **Vuốt phím cách để đổi ngôn ngữ** (Swipe Space to Switch Language, mặc định tắt): vuốt phải sang ngôn ngữ kế tiếp, vuốt trái về ngôn ngữ trước. Nếu chỉ có một ngôn ngữ, vuốt vẫn di chuyển con trỏ. Cần Android 9 trở lên.
* **Gboard / Hàng thanh công cụ thứ hai:** thanh trượt **Biểu tượng mỗi hàng** mới trong **Patches → Hàng thanh công cụ thứ hai → Bố cục** chọn 3 đến 10 biểu tượng mỗi hàng, hoặc **Đồng bộ** (kéo hết sang trái) để theo thanh công cụ chính.
* **Gboard / Hàng thanh công cụ thứ hai:** thêm **Tự đóng sau khi chạm**, ẩn hàng sau khi bạn chạm một nút trong hàng. Nút **Ghim hàng công cụ thứ hai** trong **Sửa nút thanh công cụ** đổi chế độ này ngay trên bàn phím: ghim đặc giữ hàng mở, ghim rỗng ẩn hàng sau khi chạm. (upstream)
* **Gboard / Đoạn văn & Kịch bản:** ghim được hành động lên thanh công cụ và **Hàng thanh công cụ thứ hai**, với huy hiệu tự tạo, biểu tượng chữ không viền hoặc một trong 15 biểu tượng có sẵn, và chữ huy hiệu tự đặt (nhiều dòng).
* **Gboard / Đoạn văn & Kịch bản:** hoàn tác và làm lại được đoạn chữ mà hành động JavaScript đã thay. Bảng nổi hiện nút hoàn tác khi còn thứ để hoàn tác, và hoàn tác/làm lại của Gboard cùng mục **Hoàn tác**/**Làm lại** trong **Phím tắt chỉnh sửa khi nhấn giữ** sẽ trả lại chữ của script trước.
* **Gboard / Kính mờ:** **Độ trong suốt phím** giờ áp dụng cả cho chip gợi ý, mục menu thanh công cụ và thẻ bộ nhớ tạm.
* **Gboard / Kính mờ:** trang emoji, GIF và sticker cũng có hiệu ứng Kính mờ. Thanh công cụ dưới cùng theo **Độ trong suốt nền**; các tab trên đó cùng ô tìm kiếm và nút quay lại ở góc trên bên trái theo **Độ trong suốt phím**, tab đang chọn giữ màu nhấn của giao diện. (upstream)
* **Gboard / Text Expander:** khi đang chọn chữ, gõ dấu mở như `(`, `[`, `"`, `*` hoặc `“` sẽ bao đoạn đã chọn thay vì xoá nó, và đoạn vẫn được chọn nên gõ `*` hai lần thành `**đậm**`. Mặc định tắt; bật trong **Bao đoạn đã chọn bằng ngoặc và dấu nháy**.
* **Gboard / Nút chỉnh sửa trên thanh công cụ:** nút mới **Bật/tắt tự động sửa** đổi cài đặt Tự động sửa của Gboard chỉ bằng một chạm. Nút có bản dịch tiếng Đức, Tây Ban Nha, Pháp, Indonesia, Nhật, Hàn, Bồ Đào Nha (Brazil), Nga và Thổ Nhĩ Kỳ.
* **Gboard / Web Clipboard:** mã ghép đôi có thể tự đặt, 4 đến 20 chữ cái hoặc chữ số. Mã tự tạo vẫn là 4 chữ số. (upstream)
* **Gboard / Web Clipboard:** cài đặt có thêm **Địa chỉ IP bị chặn (24 giờ qua)** và đánh dấu các địa chỉ còn đang bị chặn. Trang web hiện đếm ngược trong lúc bị chặn. (upstream)
* **Gboard / Từ điển & Dự đoán:** cập nhật phiên bản mô hình từ điển và ngữ pháp. (upstream)

### 🐛 Sửa lỗi

* **Gboard / AI Writing Tools:** các công cụ viết không còn báo "Can't use this tool right now" khi chọn backend máy chủ của Gboard. (upstream)
* **Gboard / Inline Suggestions:** chữ gợi ý màu xám trong ô nhập đã hiện sau khi bật **Sửa văn bản > Smart Compose**. (upstream)
* **Gboard / Signature Bypass:** bàn phím xoay ngang trên Android 15 trở lên không còn chừa dải trống cạnh camera. (upstream)
* **Gboard / Kính mờ:** bàn phím giữ hiệu ứng Kính mờ ở chế độ một tay. Phần trống bên cạnh cũng được phủ màu, các nút bên cạnh theo **Độ trong suốt phím**, và bàn phím toàn chiều rộng giữ góc bo của giao diện. (upstream)
* **Gboard / Kính mờ:** thanh công cụ nổi hiện lại khi dùng bàn phím rời hoặc bút cảm ứng, và bàn phím không còn nháy rồi biến mất khi chuyển từ bàn phím ảo sang bút. (upstream)
* **Gboard / Kính mờ:** trên Android 12L thời gian khôi phục theo tốc độ hoạt ảnh của hệ thống khi bàn phím đóng, và thuộc tính cửa sổ không còn bị ghi lại mỗi lần bàn phím hiện. (upstream)
* **Gboard / Bộ nhớ đệm:** mục vừa sao chép không còn nằm lại ở "Gần đây" sau khi ghim trong khi mục "Đã ghim" vẫn trống. (upstream)
* **Gboard / Sticker tùy chỉnh:** không còn gợi ý sticker đã gắn thẻ phía trên bàn phím ở ô nhập không nhận ảnh, hoặc không nhận định dạng ảnh của sticker đó.

### 🔒 Bảo mật

* **Gboard / Web Clipboard:** sau 5 mã ghép đôi sai khác nhau, địa chỉ IP (hoặc mạng IPv6 /64) bị chặn 1 phút, kể cả khi nhập đúng mã, nên không còn đoán được mã 4 chữ số trong vài phút. Tắt rồi bật lại Web Clipboard sẽ xóa mọi lệnh chặn. Mã được so sánh trong thời gian không đổi.
* **Gboard / Web Clipboard:** chỉ điện thoại này, địa chỉ mạng nội bộ và địa chỉ VPN như Tailscale (100.64.0.0/10) được kết nối, đọc tối đa 16 yêu cầu cùng lúc và tối đa 100 dòng header mỗi yêu cầu, nên máy khác không thể làm sập bàn phím bằng cách mở thật nhiều kết nối.
* **Gboard / Web Clipboard:** HTTPS giờ dùng khoá tạo trên chính điện thoại, lưu trong Android Keystore, thay cho khoá dùng chung cho mọi bản cài. Trình duyệt sẽ hỏi chấp nhận chứng chỉ mới một lần.
* **Gboard / FTP Server:** đăng nhập ẩn danh giờ mặc định tắt, và người dùng ẩn danh chỉ được đọc, không tải lên, đổi tên hay xoá. Cài đặt bạn đã lưu được giữ nguyên.
* **Gboard / Đoạn văn & Kịch bản:** nhập file scripts giờ hỏi trước, cho biết số hành động bị thay và hiện Global JavaScript trong file, đoạn sẽ chạy trước mọi script.
* **Gboard / Đoạn văn & Kịch bản:** ví dụ Gemini, Claude và OpenAI đọc API key từ **Bộ nhớ lâu dài của script** thay vì ghi trong script, và script từ chối gửi header `Authorization`, API key hay token qua `http://` thường tới địa chỉ Internet.
* **Gboard / Đoạn văn & Kịch bản:** script đã hết giờ không còn gõ chữ vào ô nhập khi phản hồi mạng về muộn.
* **Gboard / Sao lưu & Khôi phục:** bản sao lưu không còn chứa mật khẩu FTP, mã ghép đôi và token của Web Clipboard, danh sách địa chỉ bị Web Clipboard chặn, hay các mục trong bộ nhớ script có tên giống thông tin bí mật (như `geminiApiKey`), và khôi phục giữ nguyên các giá trị đó trên điện thoại. Phần còn lại của bộ nhớ script vẫn được sao lưu. LAN FTP và Web Clipboard không còn được chọn sẵn khi khôi phục.

## [5.0.3-dev.5](https://github.com/havaem/Gboard-patches/compare/v5.0.3-dev.4...v5.0.3-dev.5) (2026-12-14)

### ✨ New Features

* **Gboard / Frosted Glass:** the emoji, GIF and sticker pages get the Frosted Glass effect too. The bottom toolbar follows **Background transparency**; its tabs and the search box and back button in the top-left corner follow **Key transparency**, and the selected tab keeps the theme's accent color. (upstream)
* **Gboard / Second Toolbar Row:** new **Auto-close after tap** hides the row after you tap one of its buttons. A **Pin second toolbar** button in **Edit toolbar buttons** switches this from the keyboard: a filled pin keeps the row open, an outlined pin hides it after a tap. (upstream)

### 🐛 Bug Fixes

* **Gboard / Clipboard:** a just-copied clip no longer stays in "Recent" after you pin it while "Pinned" stays empty. (upstream)

### ✨ Tính năng mới

* **Gboard / Kính mờ:** trang emoji, GIF và sticker cũng có hiệu ứng Kính mờ. Thanh công cụ dưới cùng theo **Độ trong suốt nền**; các tab trên đó cùng ô tìm kiếm và nút quay lại ở góc trên bên trái theo **Độ trong suốt phím**, tab đang chọn giữ màu nhấn của giao diện. (upstream)
* **Gboard / Hàng công cụ thứ hai:** thêm **Tự đóng sau khi chạm**, ẩn hàng sau khi bạn chạm một nút trong hàng. Nút **Ghim hàng công cụ thứ hai** trong **Sửa nút thanh công cụ** đổi chế độ này ngay trên bàn phím: ghim đặc giữ hàng mở, ghim rỗng ẩn hàng sau khi chạm. (upstream)

### 🐛 Sửa lỗi

* **Gboard / Bộ nhớ đệm:** mục vừa sao chép không còn nằm lại ở "Gần đây" sau khi ghim trong khi mục "Đã ghim" vẫn trống. (upstream)

## [5.0.3-dev.4](https://github.com/havaem/Gboard-patches/compare/v5.0.3-dev.3...v5.0.3-dev.4) (2026-12-11)

### 🐛 Bug Fixes

* **Gboard / AI Writing Tools:** every writing tool no longer shows "Can't use this tool right now" when the Gboard server backend is selected. (upstream)
* **Gboard / Inline Suggestions:** the gray inline completion now appears after **Text correction > Smart Compose** is turned on. (upstream)
* **Gboard / Signature Bypass:** the landscape keyboard on Android 15 and later no longer leaves an empty strip beside the camera cutout. (upstream)
* **Gboard / Frosted Glass:** the keyboard keeps the Frosted Glass effect in one-handed mode. The empty area beside it is tinted too, the side buttons follow **Key transparency**, and full-width keyboards keep the theme's rounded corners. (upstream)

### 🐛 Sửa lỗi

* **Gboard / AI Writing Tools:** các công cụ viết không còn báo "Can't use this tool right now" khi chọn backend máy chủ của Gboard. (upstream)
* **Gboard / Inline Suggestions:** chữ gợi ý màu xám trong ô nhập đã hiện sau khi bật **Sửa văn bản > Smart Compose**. (upstream)
* **Gboard / Signature Bypass:** bàn phím xoay ngang trên Android 15 trở lên không còn chừa dải trống cạnh camera. (upstream)
* **Gboard / Kính mờ:** bàn phím giữ hiệu ứng Kính mờ ở chế độ một tay. Phần trống bên cạnh cũng được phủ màu, các nút bên cạnh theo **Độ trong suốt phím**, và bàn phím toàn chiều rộng giữ góc bo của giao diện. (upstream)

## [5.0.3-dev.3](https://github.com/havaem/Gboard-patches/compare/v5.0.3-dev.1...v5.0.3-dev.3) (2026-12-09)

### ✨ New Features

* **Gboard / Web Clipboard:** the pairing code can be your own code of 4 to 20 letters or digits. Generated codes are still 4 digits. (upstream)
* **Gboard / Web Clipboard:** settings list **Blocked IP addresses (last 24 hours)** and mark the ones still blocked. The web portal shows a countdown while blocked. (upstream)
* **Gboard / Dictionaries & Predictions:** newer dictionary and grammar model versions. (upstream)

### 🐛 Bug Fixes

* **Gboard / Frosted Glass:** the floating toolbar shows again with a hardware keyboard or a stylus, and the keyboard no longer flickers and disappears when switching from the on-screen keyboard to a stylus. (upstream)
* **Gboard / Frosted Glass:** on Android 12L the restore time follows the system animation speed when the keyboard closes, and window attributes are no longer rewritten each time the keyboard shows. (upstream)
* **Build:** 5.0.3-dev.2 was never built (its release run did not start, then its tests failed), so its changes ship in this version. Fixed the tests that broke with the **Autocorrect on/off** toolbar button from 5.0.3-dev.1.
* **Gboard / Toolbar Editing Buttons:** the **Autocorrect on/off** button and its messages are now translated into German, Spanish, French, Indonesian, Japanese, Korean, Portuguese (Brazil), Russian and Turkish.

### 🔒 Security

* **Gboard / Web Clipboard:** the wrong code limit now follows upstream: after 5 different wrong codes an IP address (or IPv6 /64) is blocked for 1 minute, even with the right code. Already-paired browsers on the same address are no longer exempt, so a device guessing behind the same address cannot bypass the limit. Turning Web Clipboard off and on clears all blocks. The fork's limits stay: only this phone, private networks and VPN addresses such as Tailscale can connect, with at most 16 requests at once.
* **Gboard / Backup & Restore:** the new list of blocked Web Clipboard addresses stays on the phone: it is not backed up, and restoring keeps the phone's own list.

### ✨ Tính năng mới

* **Gboard / Web Clipboard:** mã ghép đôi có thể tự đặt, 4 đến 20 chữ cái hoặc chữ số. Mã tự tạo vẫn là 4 chữ số. (upstream)
* **Gboard / Web Clipboard:** cài đặt có thêm **Địa chỉ IP bị chặn (24 giờ qua)** và đánh dấu các địa chỉ còn đang bị chặn. Trang web hiện đếm ngược trong lúc bị chặn. (upstream)
* **Gboard / Từ điển & Dự đoán:** cập nhật phiên bản mô hình từ điển và ngữ pháp. (upstream)

### 🐛 Sửa lỗi

* **Gboard / Kính mờ:** thanh công cụ nổi hiện lại khi dùng bàn phím rời hoặc bút cảm ứng, và bàn phím không còn nháy rồi biến mất khi chuyển từ bàn phím ảo sang bút. (upstream)
* **Gboard / Kính mờ:** trên Android 12L thời gian khôi phục theo tốc độ hoạt ảnh của hệ thống khi bàn phím đóng, và thuộc tính cửa sổ không còn bị ghi lại mỗi lần bàn phím hiện. (upstream)
* **Build:** bản 5.0.3-dev.2 chưa từng được build (workflow không chạy, sau đó test lỗi), nên các thay đổi của nó có mặt ở bản này. Sửa các test bị hỏng bởi nút **Bật/tắt tự động sửa** trên thanh công cụ từ 5.0.3-dev.1.
* **Gboard / Nút sửa văn bản trên thanh công cụ:** nút **Bật/tắt tự động sửa** và thông báo của nó nay có bản dịch tiếng Đức, Tây Ban Nha, Pháp, Indonesia, Nhật, Hàn, Bồ Đào Nha (Brazil), Nga và Thổ Nhĩ Kỳ.

### 🔒 Bảo mật

* **Gboard / Web Clipboard:** giới hạn nhập sai mã nay theo upstream: sau 5 mã sai khác nhau, địa chỉ IP (hoặc mạng IPv6 /64) bị chặn 1 phút, kể cả khi nhập đúng mã. Trình duyệt đã ghép đôi cùng địa chỉ không còn được miễn, để thiết bị dò mã chung địa chỉ không lách được giới hạn. Tắt rồi bật lại Web Clipboard sẽ xóa mọi lệnh chặn. Các giới hạn riêng của fork vẫn giữ: chỉ điện thoại này, mạng nội bộ và địa chỉ VPN như Tailscale được kết nối, tối đa 16 yêu cầu cùng lúc.
* **Gboard / Sao lưu & Khôi phục:** danh sách địa chỉ bị Web Clipboard chặn chỉ nằm trên điện thoại: không được sao lưu, và khi khôi phục vẫn giữ danh sách của máy.

## [5.0.3-dev.2](https://github.com/havaem/Gboard-patches/compare/v5.0.3-dev.1...v5.0.3-dev.2) (2026-12-09)

### ✨ New Features

* **Gboard / Web Clipboard:** the pairing code can be your own code of 4 to 20 letters or digits. Generated codes are still 4 digits. (upstream)
* **Gboard / Web Clipboard:** settings list **Blocked IP addresses (last 24 hours)** and mark the ones still blocked. The web portal shows a countdown while blocked. (upstream)
* **Gboard / Dictionaries & Predictions:** newer dictionary and grammar model versions. (upstream)

### 🐛 Bug Fixes

* **Gboard / Frosted Glass:** the floating toolbar shows again with a hardware keyboard or a stylus, and the keyboard no longer flickers and disappears when switching from the on-screen keyboard to a stylus. (upstream)
* **Gboard / Frosted Glass:** on Android 12L the restore time follows the system animation speed when the keyboard closes, and window attributes are no longer rewritten each time the keyboard shows. (upstream)

### 🔒 Security

* **Gboard / Web Clipboard:** the wrong code limit now follows upstream: after 5 different wrong codes an IP address (or IPv6 /64) is blocked for 1 minute, even with the right code. Already-paired browsers on the same address are no longer exempt, so a device guessing behind the same address cannot bypass the limit. Turning Web Clipboard off and on clears all blocks. The fork's limits stay: only this phone, private networks and VPN addresses such as Tailscale can connect, with at most 16 requests at once.
* **Gboard / Backup & Restore:** the new list of blocked Web Clipboard addresses stays on the phone: it is not backed up, and restoring keeps the phone's own list.

### ✨ Tính năng mới

* **Gboard / Web Clipboard:** mã ghép đôi có thể tự đặt, 4 đến 20 chữ cái hoặc chữ số. Mã tự tạo vẫn là 4 chữ số. (upstream)
* **Gboard / Web Clipboard:** cài đặt có thêm **Địa chỉ IP bị chặn (24 giờ qua)** và đánh dấu các địa chỉ còn đang bị chặn. Trang web hiện đếm ngược trong lúc bị chặn. (upstream)
* **Gboard / Từ điển & Dự đoán:** cập nhật phiên bản mô hình từ điển và ngữ pháp. (upstream)

### 🐛 Sửa lỗi

* **Gboard / Kính mờ:** thanh công cụ nổi hiện lại khi dùng bàn phím rời hoặc bút cảm ứng, và bàn phím không còn nháy rồi biến mất khi chuyển từ bàn phím ảo sang bút. (upstream)
* **Gboard / Kính mờ:** trên Android 12L thời gian khôi phục theo tốc độ hoạt ảnh của hệ thống khi bàn phím đóng, và thuộc tính cửa sổ không còn bị ghi lại mỗi lần bàn phím hiện. (upstream)

### 🔒 Bảo mật

* **Gboard / Web Clipboard:** giới hạn nhập sai mã nay theo upstream: sau 5 mã sai khác nhau, địa chỉ IP (hoặc mạng IPv6 /64) bị chặn 1 phút, kể cả khi nhập đúng mã. Trình duyệt đã ghép đôi cùng địa chỉ không còn được miễn, để thiết bị dò mã chung địa chỉ không lách được giới hạn. Tắt rồi bật lại Web Clipboard sẽ xóa mọi lệnh chặn. Các giới hạn riêng của fork vẫn giữ: chỉ điện thoại này, mạng nội bộ và địa chỉ VPN như Tailscale được kết nối, tối đa 16 yêu cầu cùng lúc.
* **Gboard / Sao lưu & Khôi phục:** danh sách địa chỉ bị Web Clipboard chặn chỉ nằm trên điện thoại: không được sao lưu, và khi khôi phục vẫn giữ danh sách của máy.

## [5.0.3-dev.1](https://github.com/havaem/Gboard-patches/compare/v5.0.2...v5.0.3-dev.1) (2026-12-08)

### ✨ New Features

* **Gboard / Second Toolbar Row:** new **Icons per row** slider under **Patches → Second Toolbar Row → Layout** sets 3 to 10 icons per row, or **Sync** (far left) to follow the main toolbar.
* **Gboard / Snippets & Scripts:** actions can be pinned to the toolbar and to **Second Toolbar Row**, with an auto badge, a borderless text icon or one of 15 built-in icons, and your own badge text (multi-line).
* **Gboard / Snippets & Scripts:** text replaced by a JavaScript action can be undone and redone. The floating panel shows **Undo last** while there is something to undo, and Gboard's undo/redo and the **Undo**/**Redo** entries in **Long-Press Editing Shortcuts** revert the script text first.
* **Gboard / Frosted Glass:** **Key transparency** now also covers suggestion chips, toolbar menu items and clipboard cards.
* **Gboard:** new **Suggestion Strip Slots** patch lets the suggestion strip show 5 words instead of 3. It stays at 3 until you pick 5 under **Patches → Keyboard Tools & Shortcuts → Suggestion Strip Slots**. A new count shows after the keyboard reloads.
* **Gboard:** new **Swipe Space to Switch Language** patch (off by default) turns a swipe on the space bar into a language switch: right for the next language, left for the previous one. With one language the swipe still moves the cursor. Needs Android 9 or later.
* **Gboard / Text Expander:** with text selected, typing an opening mark such as `(`, `[`, `"`, `*` or `“` wraps the selection instead of replacing it, and keeps it selected so `*` twice makes `**bold**`. Off by default; switch it on under **Wrap selected text in brackets and quotes**.
* **Gboard / Toolbar Editing Buttons:** new **Autocorrect on/off** button flips Gboard's Auto-correction setting with one tap.

### 🐛 Bug Fixes

* **Gboard / Custom Stickers:** tagged stickers are no longer suggested above the keyboard in fields that cannot take images, or in fields that do not take that sticker's image type.

### 🔒 Security

* **Gboard / Web Clipboard:** wrong pairing codes are limited to 10 every 5 minutes (5 per device), so the 4-digit code can no longer be guessed in minutes. Browsers that already paired are never locked out. Codes are compared in constant time.
* **Gboard / Web Clipboard:** only this phone, private-network addresses and VPN addresses such as Tailscale (100.64.0.0/10) can connect, at most 16 requests are read at once, and a request may have at most 100 header lines, so another device cannot crash the keyboard by opening many connections.
* **Gboard / Web Clipboard:** HTTPS now uses a key made on your phone and kept in Android Keystore instead of one shared by every install. Browsers ask you to accept the new certificate once.
* **Gboard / FTP Server:** anonymous login is now off by default, and anonymous users can only read files, never upload, rename or delete. Your saved setting is kept.
* **Gboard / Snippets & Scripts:** importing a scripts file now asks first, shows how many actions it replaces, and shows the file's Global JavaScript, which runs before every script.
* **Gboard / Snippets & Scripts:** the Gemini, Claude and OpenAI examples read the API key from **Script persistent storage** instead of the script text, and scripts refuse to send `Authorization`, API key or token headers over plain `http://` to internet addresses.
* **Gboard / Snippets & Scripts:** a script that timed out can no longer type into the field when its network reply arrives late.
* **Gboard / Backup & Restore:** backups no longer contain the FTP password, the Web Clipboard pairing code and token, or script storage entries whose name looks like a secret (such as `geminiApiKey`), and restoring keeps those values on the phone. The rest of script storage is still backed up. LAN FTP and Web Clipboard are no longer ticked by default when restoring.

### ✨ Tính năng mới

* **Gboard / Hàng thanh công cụ thứ hai:** thanh trượt **Biểu tượng mỗi hàng** mới trong **Patches → Hàng thanh công cụ thứ hai → Bố cục** chọn 3 đến 10 biểu tượng mỗi hàng, hoặc **Đồng bộ** (kéo hết sang trái) để theo thanh công cụ chính.
* **Gboard / Đoạn văn & Kịch bản:** ghim được hành động lên thanh công cụ và **Hàng thanh công cụ thứ hai**, với huy hiệu tự tạo, biểu tượng chữ không viền hoặc một trong 15 biểu tượng có sẵn, và chữ huy hiệu tự đặt (nhiều dòng).
* **Gboard / Đoạn văn & Kịch bản:** hoàn tác và làm lại được đoạn chữ mà hành động JavaScript đã thay. Bảng nổi hiện nút hoàn tác khi còn thứ để hoàn tác, và hoàn tác/làm lại của Gboard cùng mục **Hoàn tác**/**Làm lại** trong **Phím tắt chỉnh sửa khi nhấn giữ** sẽ trả lại chữ của script trước.
* **Gboard / Kính mờ:** **Độ trong suốt phím** giờ áp dụng cả cho chip gợi ý, mục menu thanh công cụ và thẻ bộ nhớ tạm.
* **Gboard:** patch mới **Số ô gợi ý** (Suggestion Strip Slots) cho thanh gợi ý hiện được 5 từ thay vì 3. Mặc định vẫn là 3, chọn 5 trong **Patches → Công cụ & Phím tắt bàn phím → Số ô gợi ý**. Số mới có hiệu lực sau khi bàn phím tải lại.
* **Gboard:** patch mới **Vuốt phím cách để đổi ngôn ngữ** (Swipe Space to Switch Language, mặc định tắt): vuốt phải sang ngôn ngữ kế tiếp, vuốt trái về ngôn ngữ trước. Nếu chỉ có một ngôn ngữ, vuốt vẫn di chuyển con trỏ. Cần Android 9 trở lên.
* **Gboard / Text Expander:** khi đang chọn chữ, gõ dấu mở như `(`, `[`, `"`, `*` hoặc `“` sẽ bao đoạn đã chọn thay vì xoá nó, và đoạn vẫn được chọn nên gõ `*` hai lần thành `**đậm**`. Mặc định tắt; bật trong **Bao đoạn đã chọn bằng ngoặc và dấu nháy**.
* **Gboard / Nút chỉnh sửa trên thanh công cụ:** nút mới **Bật/tắt tự động sửa** đổi cài đặt Tự động sửa của Gboard chỉ bằng một chạm.

### 🐛 Sửa lỗi

* **Gboard / Sticker tùy chỉnh:** không còn gợi ý sticker đã gắn thẻ phía trên bàn phím ở ô nhập không nhận ảnh, hoặc không nhận định dạng ảnh của sticker đó.

### 🔒 Bảo mật

* **Gboard / Web Clipboard:** nhập sai mã ghép đôi bị giới hạn 10 lần mỗi 5 phút (5 lần mỗi thiết bị), nên không còn đoán được mã 4 chữ số trong vài phút. Trình duyệt đã ghép đôi không bao giờ bị chặn. Mã được so sánh trong thời gian không đổi.
* **Gboard / Web Clipboard:** chỉ điện thoại này, địa chỉ mạng nội bộ và địa chỉ VPN như Tailscale (100.64.0.0/10) được kết nối, đọc tối đa 16 yêu cầu cùng lúc và tối đa 100 dòng header mỗi yêu cầu, nên máy khác không thể làm sập bàn phím bằng cách mở thật nhiều kết nối.
* **Gboard / Web Clipboard:** HTTPS giờ dùng khoá tạo trên chính điện thoại, lưu trong Android Keystore, thay cho khoá dùng chung cho mọi bản cài. Trình duyệt sẽ hỏi chấp nhận chứng chỉ mới một lần.
* **Gboard / FTP Server:** đăng nhập ẩn danh giờ mặc định tắt, và người dùng ẩn danh chỉ được đọc, không tải lên, đổi tên hay xoá. Cài đặt bạn đã lưu được giữ nguyên.
* **Gboard / Đoạn văn & Kịch bản:** nhập file scripts giờ hỏi trước, cho biết số hành động bị thay và hiện Global JavaScript trong file, đoạn sẽ chạy trước mọi script.
* **Gboard / Đoạn văn & Kịch bản:** ví dụ Gemini, Claude và OpenAI đọc API key từ **Bộ nhớ lâu dài của script** thay vì ghi trong script, và script từ chối gửi header `Authorization`, API key hay token qua `http://` thường tới địa chỉ Internet.
* **Gboard / Đoạn văn & Kịch bản:** script đã hết giờ không còn gõ chữ vào ô nhập khi phản hồi mạng về muộn.
* **Gboard / Sao lưu & Khôi phục:** bản sao lưu không còn chứa mật khẩu FTP, mã ghép đôi và token của Web Clipboard, hay các mục trong bộ nhớ script có tên giống thông tin bí mật (như `geminiApiKey`), và khôi phục giữ nguyên các giá trị đó trên điện thoại. Phần còn lại của bộ nhớ script vẫn được sao lưu. LAN FTP và Web Clipboard không còn được chọn sẵn khi khôi phục.

## [5.0.2](https://github.com/havaem/Gboard-patches/compare/v5.0.1...v5.0.2) (2026-12-08)

### ✨ New Features

* **Gboard:** new **Per-App Language** patch remembers the keyboard language you last used in each app and switches back to it when the keyboard opens there, so Zalo stays in Vietnamese and a terminal in English. Remembered apps are listed under **Patches → Keyboard Tools & Shortcuts → Per-App Language**, where each can be forgotten. On Android 8 it remembers languages but does not switch.
* **Gboard:** new **Per-App Suggestions Off** patch turns off the suggestion strip and autocorrect in the apps you pick, such as a terminal or a flashcard app. Gboard itself only honors an app's request to hide suggestions in Google's own apps.
* **Gboard / Text Expander:** select text with accents and a **Remove accents** chip shows above the keyboard: `Nguyễn Văn Á` becomes `Nguyen Van A`. Turn it off with **Remove accents from selected text**.
* **Gboard / Text Expander:** dates and times can be shifted and formatted: `{date+7d}`, `{date-1m}`, `{time+2h}`, `{date:dd/MM/yyyy}`, `{time:HH:mm}`, or both, like `{date+1d:EEEE dd/MM}`.
* **Gboard / Text Expander:** a shortcut can be limited to some apps (**Every app / Only in** in its dialog). In those apps it wins over a shortcut with the same name for every app, so `;hi` can be formal in Gmail and casual elsewhere.
* **Settings:** new **About → Support me** row opens my Ko-fi page.

### 🐛 Bug Fixes

* **Gboard:** fix the `invalid register v21, must be between v0 and v15` warning while patching. Suggestions while typing (Text Expander shortcuts and tagged stickers above the keyboard) could not hook Gboard's keyboard start and did not show.

### ✨ Tính năng mới

* **Gboard:** patch mới **Ngôn ngữ theo app** nhớ ngôn ngữ bàn phím bạn dùng lần cuối trong từng app và tự chuyển về khi mở bàn phím ở app đó, nên Zalo luôn là tiếng Việt còn terminal là tiếng Anh. Danh sách app đã nhớ nằm ở **Patches → Công cụ & Phím tắt bàn phím → Ngôn ngữ theo app**, chạm vào để quên từng app. Trên Android 8 patch vẫn nhớ ngôn ngữ nhưng không tự chuyển.
* **Gboard:** patch mới **Tắt gợi ý theo app** tắt dải gợi ý và tự sửa trong các app bạn chọn, ví dụ terminal hay app học từ vựng. Bản thân Gboard chỉ nghe yêu cầu ẩn gợi ý từ các app của Google.
* **Gboard / Gõ tắt:** chọn một đoạn có dấu, phía trên bàn phím hiện nút **Bỏ dấu**: `Nguyễn Văn Á` thành `Nguyen Van A`. Tắt bằng **Bỏ dấu đoạn đã chọn**.
* **Gboard / Gõ tắt:** ngày giờ có thể cộng trừ và chọn định dạng: `{date+7d}`, `{date-1m}`, `{time+2h}`, `{date:dd/MM/yyyy}`, `{time:HH:mm}`, hoặc kết hợp như `{date+1d:EEEE dd/MM}`.
* **Gboard / Gõ tắt:** giới hạn phím tắt trong một số app (**Mọi app / Chỉ trong** trong hộp thoại). Trong các app đó nó được ưu tiên hơn phím tắt cùng tên dùng cho mọi app, nên `;chao` có thể trang trọng trong Gmail và thân mật ở chỗ khác.
* **Cài đặt:** thêm dòng **Giới thiệu → Hỗ trợ tôi** mở trang Ko-fi của tôi.

### 🐛 Sửa lỗi

* **Gboard:** sửa cảnh báo `invalid register v21, must be between v0 and v15` khi patch. Gợi ý khi gõ (phím tắt Gõ tắt và sticker có thẻ phía trên bàn phím) không gắn được vào lúc bàn phím mở nên không hiện.

## [5.0.2-dev.6](https://github.com/havaem/Gboard-patches/compare/v5.0.2-dev.5...v5.0.2-dev.6) (2026-12-07)

### ✨ New Features

* **Gboard:** new **Per-App Language** patch remembers the keyboard language you last used in each app and switches back to it when the keyboard opens there, so Zalo stays in Vietnamese and a terminal in English. Remembered apps are listed under **Patches → Keyboard Tools & Shortcuts → Per-App Language**, where each can be forgotten.
* **Gboard:** new **Per-App Suggestions Off** patch turns off the suggestion strip and autocorrect in the apps you pick, such as a terminal or a flashcard app. Gboard itself only honors an app's request to hide suggestions in Google's own apps.

### 🐛 Bug Fixes

* **Build:** 5.0.2-dev.5 failed to build (an Android 9 call without a version check), so **Per-App Language** ships in this version. On Android 8 the patch remembers languages but does not switch.

### ✨ Tính năng mới

* **Gboard:** patch mới **Ngôn ngữ theo app** nhớ ngôn ngữ bàn phím bạn dùng lần cuối trong từng app và tự chuyển về khi mở bàn phím ở app đó, nên Zalo luôn là tiếng Việt còn terminal là tiếng Anh. Danh sách app đã nhớ nằm ở **Patches → Công cụ & Phím tắt bàn phím → Ngôn ngữ theo app**, chạm vào để quên từng app.
* **Gboard:** patch mới **Tắt gợi ý theo app** tắt dải gợi ý và tự sửa trong các app bạn chọn, ví dụ terminal hay app học từ vựng. Bản thân Gboard chỉ nghe yêu cầu ẩn gợi ý từ các app của Google.

### 🐛 Sửa lỗi

* **Build:** bản 5.0.2-dev.5 build lỗi (gọi API của Android 9 mà không kiểm tra phiên bản), nên **Ngôn ngữ theo app** có mặt ở bản này. Trên Android 8 patch vẫn nhớ ngôn ngữ nhưng không tự chuyển.

## [5.0.2-dev.5](https://github.com/havaem/Gboard-patches/compare/v5.0.2-dev.4...v5.0.2-dev.5) (2026-12-07)

### ✨ New Features

* **Gboard:** new **Per-App Language** patch remembers the keyboard language you last used in each app and switches back to it when the keyboard opens there, so Zalo stays in Vietnamese and a terminal in English. Remembered apps are listed under **Patches → Keyboard Tools & Shortcuts → Per-App Language**, where each can be forgotten.

### ✨ Tính năng mới

* **Gboard:** patch mới **Ngôn ngữ theo app** nhớ ngôn ngữ bàn phím bạn dùng lần cuối trong từng app và tự chuyển về khi mở bàn phím ở app đó, nên Zalo luôn là tiếng Việt còn terminal là tiếng Anh. Danh sách app đã nhớ nằm ở **Patches → Công cụ & Phím tắt bàn phím → Ngôn ngữ theo app**, chạm vào để quên từng app.

## [5.0.2-dev.4](https://github.com/havaem/Gboard-patches/compare/v5.0.2-dev.3...v5.0.2-dev.4) (2026-12-07)

### ✨ New Features

* **Gboard / Text Expander:** select text with accents and a **Remove accents** chip shows above the keyboard: `Nguyễn Văn Á` becomes `Nguyen Van A`. Turn it off with **Remove accents from selected text**.
* **Gboard / Text Expander:** dates and times can be shifted and formatted: `{date+7d}`, `{date-1m}`, `{time+2h}`, `{date:dd/MM/yyyy}`, `{time:HH:mm}`, or both, like `{date+1d:EEEE dd/MM}`.
* **Gboard / Text Expander:** a shortcut can be limited to some apps (**Every app / Only in** in its dialog). In those apps it wins over a shortcut with the same name for every app, so `;hi` can be formal in Gmail and casual elsewhere.

### ↩️ Reverts

* **Settings:** removed the separate **havaem's features** group. Custom Stickers is back in Keys, Layout & Symbols; Text Expander and Vietnamese Tone Style in Keyboard Tools & Shortcuts; Bug report in More settings. The **About → Support me** row stays.

### ✨ Tính năng mới

* **Gboard / Gõ tắt:** chọn một đoạn có dấu, phía trên bàn phím hiện nút **Bỏ dấu**: `Nguyễn Văn Á` thành `Nguyen Van A`. Tắt bằng **Bỏ dấu đoạn đã chọn**.
* **Gboard / Gõ tắt:** ngày giờ có thể cộng trừ và chọn định dạng: `{date+7d}`, `{date-1m}`, `{time+2h}`, `{date:dd/MM/yyyy}`, `{time:HH:mm}`, hoặc kết hợp như `{date+1d:EEEE dd/MM}`.
* **Gboard / Gõ tắt:** giới hạn phím tắt trong một số app (**Mọi app / Chỉ trong** trong hộp thoại). Trong các app đó nó được ưu tiên hơn phím tắt cùng tên dùng cho mọi app, nên `;chao` có thể trang trọng trong Gmail và thân mật ở chỗ khác.

### ↩️ Hoàn tác

* **Cài đặt:** bỏ nhóm riêng **Tính năng của havaem**. Sticker tùy chỉnh về lại Phím, Bố cục & Biểu tượng; Gõ tắt và Kiểu bỏ dấu tiếng Việt về lại Công cụ & Phím tắt bàn phím; Báo cáo lỗi về lại Cài đặt khác. Dòng **Giới thiệu → Hỗ trợ tôi** vẫn giữ.

## [5.0.2-dev.3](https://github.com/havaem/Gboard-patches/compare/v5.0.2-dev.2...v5.0.2-dev.3) (2026-12-07)

### ✨ New Features

* **Settings:** my features now have their own group at the top of the Patches settings, **havaem's features**: Custom Stickers, Text Expander, Vietnamese Tone Style and Bug report. They are no longer mixed into Keyboard Tools & Shortcuts, Keys, Layout & Symbols and More settings.
* **Settings:** new **About → Support me** row opens my Ko-fi page.

### ✨ Tính năng mới

* **Cài đặt:** các tính năng của tôi giờ có nhóm riêng ở đầu cài đặt Patches, **Tính năng của havaem**: Sticker tùy chỉnh, Gõ tắt, Kiểu bỏ dấu tiếng Việt và Báo cáo lỗi. Chúng không còn nằm lẫn trong Công cụ & Phím tắt bàn phím, Phím, Bố cục & Biểu tượng và Cài đặt khác.
* **Cài đặt:** thêm dòng **Giới thiệu → Hỗ trợ tôi** mở trang Ko-fi của tôi.

## [5.0.2-dev.2](https://github.com/havaem/Gboard-patches/compare/v5.0.2-dev.1...v5.0.2-dev.2) (2026-12-07)

### 🐛 Bug Fixes

* **Gboard:** fix the `invalid register v21, must be between v0 and v15` warning while patching. Suggestions while typing (Text Expander shortcuts and tagged stickers above the keyboard) could not hook Gboard's keyboard start and did not show.

### 🐛 Sửa lỗi

* **Gboard:** sửa cảnh báo `invalid register v21, must be between v0 and v15` khi patch. Gợi ý khi gõ (phím tắt Gõ tắt và sticker có thẻ phía trên bàn phím) không gắn được vào lúc bàn phím mở nên không hiện.

## [5.0.2-dev.1](https://github.com/havaem/Gboard-patches/compare/v5.0.1...v5.0.2-dev.1) (2026-12-07)

### 🔧 Maintenance

* Same patches as 5.0.1. This pre-release tests Morphe's **Pre-release patches** channel for this source.

### 🔧 Bảo trì

* Giống hệt 5.0.1. Bản pre-release này để thử kênh **Pre-release patches** của Morphe cho nguồn này.

## [5.0.1](https://github.com/havaem/Gboard-patches/compare/v4.7.1...v5.0.1) (2026-12-07)

### ✨ New Features

* **Gboard:** new **Emoji Kitchen Browse** patch restores the Emoji Kitchen expand browse button, mix animation and share confirmation preview popup, and turns on search language support.
* **Gboard / Advanced Voice Typing:** turns on Rambler's **Voice corrections** settings so new voice corrections are saved.
* **Gboard / Text Expander:** new **Replace personal dictionary shortcuts** switch, off by default. Gboard only suggests the word for a personal dictionary shortcut; with this on, Space replaces the shortcut with its word. Text Expander's own shortcuts win when both use the same name. Reads both Gboard's own personal dictionary and Android's.

### 🐛 Bug Fixes

* **Gboard:** removed three patches Gboard 18.8.3 no longer needs: **Change emoji size** (built in now), **Access Points menu style** and **Quick Insert** (both removed from Gboard).
* **Gboard / Advanced Voice Typing:** Gboard restarts by itself when switching between **Rambler** and **Standard** voice typing.
* **Gboard / Enable split keyboard:** **Auto** no longer switches phones in portrait to the split layout.

### 🚀 Updated App Support

* **Gboard:** supported Gboard version is now `18.8.3.1022711984-release-arm64-v8a`.
* **Gboard:** **Custom Stickers**, **Text Expander**, suggestions while typing, **Vietnamese Tone Style**, clipboard **Search** and adding clipboard images as stickers now work on Gboard 18.8.3.

### ✨ Tính năng mới

* **Gboard:** patch mới **Emoji Kitchen Browse** khôi phục nút mở rộng duyệt Emoji Kitchen, hiệu ứng trộn và cửa sổ xem trước khi chia sẻ, đồng thời bật hỗ trợ ngôn ngữ tìm kiếm.
* **Gboard / Nhập bằng giọng nói nâng cao:** bật cài đặt **Sửa lỗi giọng nói** của Rambler để các từ sửa mới được lưu.
* **Gboard / Gõ tắt:** thêm công tắc **Thay phím tắt trong từ điển cá nhân**, mặc định tắt. Gboard chỉ gợi ý từ của phím tắt trong từ điển cá nhân; bật công tắc này thì bấm Space sẽ thay luôn phím tắt bằng từ đó. Nếu trùng tên, phím tắt của Gõ tắt được ưu tiên. Đọc cả từ điển cá nhân riêng của Gboard lần từ điển của Android.

### 🐛 Sửa lỗi

* **Gboard:** bỏ ba patch không còn cần trên Gboard 18.8.3: **Change emoji size** (đã có sẵn), **Access Points menu style** và **Quick Insert** (Gboard đã bỏ).
* **Gboard / Nhập bằng giọng nói nâng cao:** Gboard tự khởi động lại khi chuyển giữa **Rambler** và **Tiêu chuẩn**.
* **Gboard / Bật bàn phím tách đôi:** chế độ **Tự động** không còn tách bàn phím trên điện thoại dựng đứng.

### 🚀 Cập nhật phiên bản hỗ trợ

* **Gboard:** phiên bản Gboard được hỗ trợ là `18.8.3.1022711984-release-arm64-v8a`.
* **Gboard:** **Sticker tùy chỉnh**, **Gõ tắt**, gợi ý khi gõ, **Kiểu bỏ dấu tiếng Việt**, **Tìm kiếm** trong bộ nhớ đệm và thêm ảnh từ bộ nhớ đệm làm sticker nay chạy trên Gboard 18.8.3.

## [5.0.0-dev.2](https://github.com/havaem/Gboard-patches/compare/v5.0.0-dev.1...v5.0.0-dev.2) (2026-12-07)

### 🐛 Bug Fixes

* **Gboard / Text Expander:** **Replace personal dictionary shortcuts** did nothing for words added in Gboard's settings. Gboard 18.8.3 keeps its personal dictionary in its own database, not only in Android's; both are now read, and changes are picked up within a second while you type.

### 🐛 Sửa lỗi

* **Gboard / Gõ tắt:** **Thay phím tắt trong từ điển cá nhân** không có tác dụng với các từ thêm trong cài đặt Gboard. Gboard 18.8.3 lưu từ điển cá nhân trong cơ sở dữ liệu riêng, không chỉ trong từ điển của Android; nay đọc cả hai, và thay đổi được cập nhật trong vòng một giây khi đang gõ.

## [5.0.0-dev.1](https://github.com/havaem/Gboard-patches/compare/v4.7.1...v5.0.0-dev.1) (2026-12-07)

### ✨ New Features

* **Gboard:** new **Emoji Kitchen Browse** patch restores the Emoji Kitchen expand browse button, mix animation and share confirmation preview popup, and turns on search language support.
* **Gboard / Advanced Voice Typing:** turns on Rambler's **Voice corrections** settings so new voice corrections are saved.
* **Gboard / Text Expander:** new **Replace personal dictionary shortcuts** switch, off by default. Gboard only suggests the word for a personal dictionary shortcut; with this on, Space replaces the shortcut with its word. Text Expander's own shortcuts win when both use the same name.

### 🐛 Bug Fixes

* **Gboard:** removed three patches Gboard 18.8.3 no longer needs: **Change emoji size** (built in now), **Access Points menu style** and **Quick Insert** (both removed from Gboard).
* **Gboard / Advanced Voice Typing:** Gboard restarts by itself when switching between **Rambler** and **Standard** voice typing.
* **Gboard / Enable split keyboard:** **Auto** no longer switches phones in portrait to the split layout.

### 🚀 Updated App Support

* **Gboard:** supported Gboard version is now `18.8.3.1022711984-release-arm64-v8a`.
* **Gboard:** **Custom Stickers**, **Text Expander**, suggestions while typing, **Vietnamese Tone Style**, clipboard **Search** and adding clipboard images as stickers now work on Gboard 18.8.3.

### ✨ Tính năng mới

* **Gboard:** patch mới **Emoji Kitchen Browse** khôi phục nút mở rộng duyệt Emoji Kitchen, hiệu ứng trộn và cửa sổ xem trước khi chia sẻ, đồng thời bật hỗ trợ ngôn ngữ tìm kiếm.
* **Gboard / Nhập bằng giọng nói nâng cao:** bật cài đặt **Sửa lỗi giọng nói** của Rambler để các từ sửa mới được lưu.
* **Gboard / Gõ tắt:** thêm công tắc **Thay phím tắt trong từ điển cá nhân**, mặc định tắt. Gboard chỉ gợi ý từ của phím tắt trong từ điển cá nhân; bật công tắc này thì bấm Space sẽ thay luôn phím tắt bằng từ đó. Nếu trùng tên, phím tắt của Gõ tắt được ưu tiên.

### 🐛 Sửa lỗi

* **Gboard:** bỏ ba patch không còn cần trên Gboard 18.8.3: **Change emoji size** (đã có sẵn), **Access Points menu style** và **Quick Insert** (Gboard đã bỏ).
* **Gboard / Nhập bằng giọng nói nâng cao:** Gboard tự khởi động lại khi chuyển giữa **Rambler** và **Tiêu chuẩn**.
* **Gboard / Bật bàn phím tách đôi:** chế độ **Tự động** không còn tách bàn phím trên điện thoại dựng đứng.

### 🚀 Cập nhật phiên bản hỗ trợ

* **Gboard:** phiên bản Gboard được hỗ trợ là `18.8.3.1022711984-release-arm64-v8a`.
* **Gboard:** **Sticker tùy chỉnh**, **Gõ tắt**, gợi ý khi gõ, **Kiểu bỏ dấu tiếng Việt**, **Tìm kiếm** trong bộ nhớ đệm và thêm ảnh từ bộ nhớ đệm làm sticker nay chạy trên Gboard 18.8.3.

## [4.7.1](https://github.com/havaem/Gboard-patches/compare/v4.7.0...v4.7.1) (2026-12-03)

### ✨ New Features

* **Gboard:** new **Vietnamese Tone Style** patch: choose where the tone mark goes in words ending in oa, oe and uy, old style (hòa, thủy) or new style (hoà, thuỷ). Off by default; set it under **Patches → Keyboard Tools & Shortcuts → Vietnamese Tone Style**. Words with a final consonant, like hoàn, are the same in both styles and are left alone.
* **Gboard / Text Expander:** shortcuts that start with the word you are typing show above the keyboard, with the start of their text. Tap one to expand it. Turn it off with **Suggest shortcuts while typing**.
* **Gboard / Text Expander:** new **Export shortcuts** and **Import shortcuts** to back up shortcuts or move them to another phone. Imported shortcuts with the same name replace existing ones.
* **Gboard / Custom Stickers:** give stickers **Tags**. When the word you type matches a tag, the sticker shows above the keyboard; tap it to send. Case and accents don't matter, so `cuoi` finds a sticker tagged `Cười`. Turn it off with **Suggest stickers while typing**.
* **Gboard / Incognito mode:** new **Always incognito in these apps**: pick apps where incognito turns on by itself.
* **Gboard:** new **More settings → Bug report** page saves one text file with the patch and Gboard versions, device, patched features, settings and recent Gboard logs. Text settings (shortcuts, scripts, addresses) are saved as their length only.
* **Gboard / Snippets & Scripts:** two new script examples, **Gemini via HTTP** and **Claude via HTTP**, that rewrite text with your own API key.

### 💄 Improvements

* **Gboard / Text Expander:** adding or editing a shortcut happens in one dialog with both the shortcut and its text, buttons that insert `{date}`, `{time}`, `{clipboard}` and `{cursor}`, and **Delete**. Tap a shortcut to edit it right away, including renaming it.
* **Gboard / Custom Stickers:** **Tags** is the first row when you tap a sticker, and opens a tag editor: each tag is a chip you tap to remove, type a tag and press Enter or a comma to add more, and tags you used before are one tap away under **Used before**.
* **Gboard / Custom Stickers:** new **Tag stickers** page in each pack lists every sticker with its tags; tap one to edit them. Stickers with tags show a **#** on the grid.
* Suggestions while typing cover Gboard's word suggestion strip in the strip's own color, show only while the word matches, and the **×** at the end hides them for that word so Gboard's suggestions come back.

### ✨ Tính năng mới

* **Gboard:** patch mới **Kiểu bỏ dấu tiếng Việt**: chọn vị trí dấu thanh trong các từ kết thúc bằng oa, oe, uy, kiểu cũ (hòa, thủy) hay kiểu mới (hoà, thuỷ). Mặc định tắt; chỉnh trong **Patches → Công cụ & Phím tắt bàn phím → Kiểu bỏ dấu tiếng Việt**. Từ có phụ âm cuối như hoàn thì hai kiểu giống nhau, nên không bị đổi.
* **Gboard / Gõ tắt:** các phím tắt bắt đầu bằng từ đang gõ hiện phía trên bàn phím, kèm đoạn đầu nội dung. Chạm để mở rộng. Tắt bằng **Gợi ý phím tắt khi gõ**.
* **Gboard / Gõ tắt:** thêm **Xuất phím tắt** và **Nhập phím tắt** để sao lưu hoặc chuyển sang máy khác. Phím tắt nhập vào trùng tên sẽ thay phím tắt cũ.
* **Gboard / Sticker tùy chỉnh:** gắn **Thẻ** cho sticker. Khi từ bạn gõ khớp với thẻ, sticker hiện phía trên bàn phím; chạm để gửi. Không phân biệt hoa thường và dấu, nên gõ `cuoi` sẽ ra sticker có thẻ `Cười`. Tắt bằng **Gợi ý sticker khi gõ**.
* **Gboard / Chế độ ẩn danh:** thêm **Luôn ẩn danh trong các app này**: chọn các app tự bật ẩn danh.
* **Gboard:** trang mới **Cài đặt khác → Báo cáo lỗi** lưu một file văn bản gồm phiên bản patch và Gboard, thiết bị, các tính năng đã patch, cài đặt và log Gboard gần đây. Cài đặt dạng chữ (gõ tắt, script, địa chỉ) chỉ ghi độ dài.
* **Gboard / Snippets & Scripts:** thêm hai ví dụ script **Gemini via HTTP** và **Claude via HTTP** để viết lại văn bản bằng API key của bạn.

### 💄 Cải tiến

* **Gboard / Gõ tắt:** thêm hoặc sửa phím tắt nằm trong một hộp thoại, có cả phím tắt lẫn nội dung, nút chèn `{date}`, `{time}`, `{clipboard}`, `{cursor}` và nút **Xoá**. Chạm vào phím tắt là sửa ngay, đổi tên được.
* **Gboard / Sticker tùy chỉnh:** **Thẻ** là dòng đầu tiên khi chạm vào sticker, mở trình sửa thẻ: mỗi thẻ là một chip, chạm để xoá; gõ thẻ rồi nhấn Enter hoặc dấu phẩy để thêm; thẻ đã dùng trước đây nằm ở mục **Đã dùng trước đây**.
* **Gboard / Sticker tùy chỉnh:** trang mới **Gắn thẻ sticker** trong mỗi gói liệt kê mọi sticker kèm thẻ; chạm để sửa. Sticker đã có thẻ có dấu **#** trên lưới.
* Gợi ý khi gõ phủ kín dải gợi ý chữ của Gboard, cùng màu với dải đó, chỉ hiện khi từ đang gõ khớp, và nút **×** ở cuối ẩn gợi ý cho từ đó để gợi ý chữ của Gboard hiện lại.

## [4.7.1-dev.4](https://github.com/havaem/Gboard-patches/compare/v4.7.1-dev.3...v4.7.1-dev.4) (2026-12-03)

### 💄 Improvements

* **Gboard / Text Expander:** adding or editing a shortcut now happens in one dialog with both the shortcut and its text, buttons that insert `{date}`, `{time}`, `{clipboard}` and `{cursor}`, and **Delete**. Tap a shortcut to edit it right away, including renaming it.
* **Gboard / Text Expander:** new **Export shortcuts** and **Import shortcuts** to back up shortcuts or move them to another phone. Imported shortcuts with the same name replace existing ones.
* **Gboard / Text Expander:** suggestion chips above the keyboard show the start of the text next to the shortcut, so you can see what a chip inserts before tapping it.
* **Gboard / Custom Stickers:** new **Tag stickers** page in each pack lists every sticker with its tags; tap one to edit them. Stickers with tags show a **#** on the grid.

### 💄 Cải tiến

* **Gboard / Gõ tắt:** thêm hoặc sửa phím tắt giờ nằm trong một hộp thoại, có cả phím tắt lẫn nội dung, nút chèn `{date}`, `{time}`, `{clipboard}`, `{cursor}` và nút **Xoá**. Chạm vào phím tắt là sửa ngay, đổi tên được.
* **Gboard / Gõ tắt:** thêm **Xuất phím tắt** và **Nhập phím tắt** để sao lưu hoặc chuyển sang máy khác. Phím tắt nhập vào trùng tên sẽ thay phím tắt cũ.
* **Gboard / Gõ tắt:** chip gợi ý phía trên bàn phím hiện thêm đoạn đầu nội dung bên cạnh phím tắt, để biết chip sẽ chèn gì trước khi chạm.
* **Gboard / Sticker tùy chỉnh:** trang mới **Gắn thẻ sticker** trong mỗi gói liệt kê mọi sticker kèm thẻ; chạm để sửa. Sticker đã có thẻ có dấu **#** trên lưới.

## [4.7.1-dev.3](https://github.com/havaem/Gboard-patches/compare/v4.7.1-dev.2...v4.7.1-dev.3) (2026-12-03)

### 💄 Improvements

* **Gboard / Custom Stickers:** **Tags** opens a tag editor: each tag is a chip you tap to remove, type a tag and press Enter or a comma to add more, and tags you used before (in any pack, most used first) are one tap away under **Used before**.

### 💄 Cải tiến

* **Gboard / Sticker tùy chỉnh:** **Thẻ** mở trình sửa thẻ mới: mỗi thẻ là một chip, chạm để xoá; gõ thẻ rồi nhấn Enter hoặc dấu phẩy để thêm nhiều thẻ; các thẻ đã dùng trước đây (ở mọi gói, dùng nhiều nhất xếp trước) nằm ở mục **Đã dùng trước đây**, chạm một lần là thêm.

## [4.7.1-dev.2](https://github.com/havaem/Gboard-patches/compare/v4.7.1-dev.1...v4.7.1-dev.2) (2026-12-03)

### 🐛 Bug Fixes

* **Gboard / Text Expander** and **Custom Stickers:** suggestions while typing now cover Gboard's word suggestion strip completely, in the strip's own color, instead of floating over the words. They show only while the word you type matches, and the **×** at the end hides them for that word so Gboard's suggestions come back.
* **Gboard / Custom Stickers:** **Tags** is now the first row when you tap a sticker, so you no longer need to select it and scroll down. To tag several stickers at once, select them and tap **Edit selected**.

### 🐛 Sửa lỗi

* **Gboard / Gõ tắt** và **Sticker tùy chỉnh:** gợi ý khi gõ giờ phủ kín dải gợi ý chữ của Gboard, cùng màu với dải đó, không còn nằm đè lên các chữ gợi ý. Gợi ý chỉ hiện khi từ đang gõ khớp, và nút **×** ở cuối ẩn gợi ý cho từ đó để gợi ý chữ của Gboard hiện lại.
* **Gboard / Sticker tùy chỉnh:** **Thẻ** giờ là dòng đầu tiên khi chạm vào một sticker, không cần chọn rồi cuộn xuống nữa. Muốn gắn thẻ cho nhiều sticker cùng lúc, chọn chúng rồi bấm **Sửa các sticker đã chọn**.

## [4.7.1-dev.1](https://github.com/havaem/Gboard-patches/compare/v4.7.0-dev.7...v4.7.1-dev.1) (2026-12-03)

### 💄 Improvements

* Dev builds now use **4.7.1-dev.N**, so Morphe offers them as updates to anyone on 4.7.0.

### 💄 Cải tiến

* Bản dev giờ dùng **4.7.1-dev.N**, nên Morphe báo cập nhật cho người đang dùng 4.7.0.

## [4.7.0](https://github.com/havaem/Gboard-patches/compare/v4.6.0...v4.7.0) (2026-12-03)

### ✨ New Features

* **Gboard / Custom Stickers:** GIF and WebP stickers up to 512 px and 1 MB now keep their animation in the keyboard and when sent, instead of becoming still images. Larger ones are still saved as still images. Animated stickers are never edited: default edits skip them, and the editor shows them as not editable. Animated stickers edited in an earlier version get a **Restore animation** button.

### 💄 Improvements

* **Gboard / Custom Stickers:** shorter, clearer descriptions and hints in the sticker settings; the redundant summary under **Show in keyboard** is gone.
* **Gboard / Custom Stickers:** shorter Vietnamese hint above the sticker grid.

### ✨ Tính năng mới

* **Gboard / Custom Stickers:** sticker GIF và WebP tối đa 512 px và 1 MB giờ giữ nguyên chuyển động trên bàn phím và khi gửi, không còn bị thành ảnh tĩnh. Ảnh lớn hơn vẫn được lưu thành ảnh tĩnh. Sticker động không bao giờ bị chỉnh sửa: chỉnh sửa mặc định bỏ qua chúng, và trình chỉnh sửa báo là không sửa được. Sticker động đã bị sửa ở bản trước có nút **Khôi phục chuyển động**.

### 💄 Cải tiến

* **Gboard / Custom Stickers:** mô tả và gợi ý trong phần cài đặt sticker ngắn gọn, rõ ràng hơn; bỏ dòng mô tả thừa dưới **Hiện trên bàn phím**.
* **Gboard / Custom Stickers:** gợi ý tiếng Việt phía trên lưới sticker ngắn gọn hơn.

## [4.7.0-dev.7](https://github.com/havaem/Gboard-patches/compare/v4.7.0-dev.6...v4.7.0-dev.7) (2026-12-03)

### 📝 Documentation

* README now lists **Text Expander** and **Vietnamese Tone Style** under Included Patches, and the **Custom Stickers**, **Incognito Mode Toggle** and **Snippets & Scripts** entries describe sticker tags, auto-incognito apps and the Gemini/Claude examples.

### 📝 Tài liệu

* README giờ có **Text Expander** và **Vietnamese Tone Style** trong danh sách patch, và mục **Custom Stickers**, **Incognito Mode Toggle**, **Snippets & Scripts** có mô tả thẻ sticker, tự bật ẩn danh theo app và ví dụ Gemini/Claude.

## [4.7.0-dev.6](https://github.com/havaem/Gboard-patches/compare/v4.7.0-dev.5...v4.7.0-dev.6) (2026-12-03)

### ✨ New Features

* **Gboard:** new **Vietnamese Tone Style** patch: choose where the tone mark goes in words ending in oa, oe and uy, old style (hòa, thủy) or new style (hoà, thuỷ). Off by default; set it under **Patches → Keyboard Tools & Shortcuts → Vietnamese Tone Style**. Words with a final consonant, like hoàn, are the same in both styles and are left alone.
* **Gboard / Text Expander:** shortcuts that start with the word you are typing now show above the keyboard. Tap one to expand it. Turn it off with **Suggest shortcuts while typing**.
* **Gboard / Custom Stickers:** give stickers **Tags** (select stickers, then **Tags**). When the word you type matches a tag, the sticker shows above the keyboard; tap it to send. Case and accents don't matter, so `cuoi` finds a sticker tagged `Cười`. Turn it off with **Suggest stickers while typing**.
* **Gboard / Incognito mode:** new **Always incognito in these apps**: pick apps where incognito turns on by itself.
* **Gboard:** new **More settings → Bug report** page saves one text file with the patch and Gboard versions, device, patched features, settings and recent Gboard logs. Text settings (shortcuts, scripts, addresses) are saved as their length only.
* **Gboard / Snippets & Scripts:** two new script examples, **Gemini via HTTP** and **Claude via HTTP**, that rewrite text with your own API key.

### ✨ Tính năng mới

* **Gboard:** patch mới **Kiểu bỏ dấu tiếng Việt**: chọn vị trí dấu thanh trong các từ kết thúc bằng oa, oe, uy, kiểu cũ (hòa, thủy) hay kiểu mới (hoà, thuỷ). Mặc định tắt; chỉnh trong **Patches → Công cụ & Phím tắt bàn phím → Kiểu bỏ dấu tiếng Việt**. Từ có phụ âm cuối như hoàn thì hai kiểu giống nhau, nên không bị đổi.
* **Gboard / Gõ tắt:** các phím tắt bắt đầu bằng từ đang gõ giờ hiện phía trên bàn phím. Chạm để mở rộng. Tắt bằng **Gợi ý phím tắt khi gõ**.
* **Gboard / Sticker tùy chỉnh:** gắn **Thẻ** cho sticker (chọn sticker rồi bấm **Thẻ**). Khi từ bạn gõ khớp với thẻ, sticker hiện phía trên bàn phím; chạm để gửi. Không phân biệt hoa thường và dấu, nên gõ `cuoi` sẽ ra sticker có thẻ `Cười`. Tắt bằng **Gợi ý sticker khi gõ**.
* **Gboard / Chế độ ẩn danh:** thêm **Luôn ẩn danh trong các app này**: chọn các app tự bật ẩn danh.
* **Gboard:** trang mới **Cài đặt khác → Báo cáo lỗi** lưu một file văn bản gồm phiên bản patch và Gboard, thiết bị, các tính năng đã patch, cài đặt và log Gboard gần đây. Cài đặt dạng chữ (gõ tắt, script, địa chỉ) chỉ ghi độ dài.
* **Gboard / Snippets & Scripts:** thêm hai ví dụ script **Gemini via HTTP** và **Claude via HTTP** để viết lại văn bản bằng API key của bạn.

## [4.7.0-dev.5](https://github.com/havaem/Gboard-patches/compare/v4.6.0-dev.7...v4.7.0-dev.5) (2026-12-03)

### 💄 Improvements

* **Gboard / Custom Stickers:** shorter Vietnamese hint above the sticker grid.
* Dev builds now continue from **4.7.0**, so Morphe offers them as updates again to anyone on 4.6.0.

### 💄 Cải tiến

* **Gboard / Custom Stickers:** gợi ý tiếng Việt phía trên lưới sticker ngắn gọn hơn.
* Bản dev giờ tiếp tục từ **4.7.0**, nên Morphe lại báo cập nhật cho người đang dùng 4.6.0.

## [4.6.0](https://github.com/havaem/Gboard-patches/compare/v4.5.0...v4.6.0) (2026-12-03)

### ✨ New Features

* **Gboard / Clipboard Enhancements:** new **Remove tracking parameters from copied links** switch, off by default. Links lose tracking-only parameters such as `utm_*`, `fbclid`, `gclid` and YouTube/Spotify `si` before they are saved to the clipboard history. Other parameters stay.
* **Gboard:** new **Hide Long-Press Accents** patch: hides accented Latin letter variants in letter long-press popups while keeping long-press symbols (such as `@`, `#` and digits), editing shortcuts and non-Latin keyboards untouched. Off by default; enable it under **Patches → Keys, Layout & Symbols → Hide Long-Press Accents**. **Kept accented letters** and multi-select **Language presets** (FR, DE, ES, PT, IT, TR, PL, Nordic, CS/SK, VI) keep chosen letters in both cases; an empty list hides all accents.
* **Gboard / Second Toolbar Row:** new **Layout** section with **Button alignment** (left, center, distribute evenly), **Icon size** (50–150%) and **Row height** (0–150%) sliders.
* **Gboard / Clipboard Enhancements:** **Columns** adds a **Custom** option for 1–10 columns.
* **Gboard:** settings text input dialogs and the keyboard preview test box wrap to up to 6 lines instead of scrolling on one line.
* **Gboard / Custom Stickers:** **Export all packs** saves every sticker pack in one .zip file. Import that file to restore them all, for example after reinstalling or on a new phone.
* **Gboard / Custom Stickers:** **Import pack** now also accepts WhatsApp **.wastickers** files and plain .zip files of images. Each folder becomes one pack, named by its `title.txt` when it has one. Animated WebP stickers up to 1 MB keep their animation.
* **Gboard / Clipboard Enhancements:** add `#link`, `#image` or `#text` to a clipboard search to show only that kind of clip. They combine with words, so `#link github` finds GitHub links.
* **Gboard:** update morphe-patcher to **v2.6.0**.
* **Gboard:** **Swipeable Custom Top Row** is renamed to `Snippets & Scripts`. The top-row left/right swipe is gone; instead, a new **Snippets & Scripts** button in the Gboard toolbar opens a more powerful floating panel that works on any keyboard.
* **Gboard:** **Snippets & Scripts**: organize your actions into groups. The settings page now includes a searchable reference for all 32 built-in Host APIs and 14 example scripts.
* **Gboard:** **Snippets & Scripts**: the QuickJS engine is upgraded to v0.18.0.
* **Gboard:** **Snippets & Scripts**: new **Script persistent storage** Host API that keeps values saved across script runs and is shared by all your scripts.
* **Gboard:** **Snippets & Scripts**: new **Auto-use all input when nothing is selected** option. JavaScript scripts can use the whole input field as input, so you no longer have to select text first.
* **Gboard:** new **Second Toolbar Row** patch: adds an always-visible second row of Gboard toolbar buttons. Pick its buttons from Gboard's own toolbar buttons and place the row above or below the main toolbar. You can also add a **Second toolbar** button to the main toolbar to show or hide the row instantly without closing the keyboard.
* **Gboard:** the language model page adds a searchable **About** list that explains what each of the 9 model families does. The dictionary language list and the backup and Flag diff views now support search, filters, and copying.
* **Gboard / Text Expander:** new patch. Type a shortcut such as `;addr` and press Space to replace it with longer text. Expansions can use `{date}`, `{time}`, `{clipboard}` and `{cursor}`. Password fields are skipped. Manage shortcuts under **Patches → Keyboard tools → Text Expander**.
* **Gboard / Clipboard Enhancements:** a **Search** button in the clipboard header. Type a word and tap Done to show only matching clips; letter case and accents are ignored. Tap the button again, or close the clipboard, to clear the search.
* **Gboard / Clipboard Enhancements:** in edit mode, select image clips and tap the image button to save them to a **Custom Stickers** pack or a new pack. Requires the Custom Stickers patch.

### 💄 Improvements

* **Gboard / Clipboard Enhancements:** the **Search** button now sits at the far right of the clipboard header. It opens a real search form, titled **Search clipboard**, with a hint and a **Search** button instead of Gboard's **Add item** form and **Save** button. Searching can no longer save the query as a new clip.

### 🐛 Bug Fixes

* **Gboard / Second Toolbar Row:** icons now match the main toolbar icon size instead of looking larger on some devices.
* **Gboard / Second Toolbar Row:** fix buttons appearing disabled or missing on the first keyboard open after switching to Gboard or restarting it.
* **Gboard / Clipboard Enhancements** and **Custom Symbols:** fix patching failure (`IndexOutOfBoundsException: Index 0 out of bounds for length 0`) on **Morphe Manager 2.10.0** (Morphe Patcher 2.8.0), while staying compatible with earlier versions.
* **Gboard:** **Advanced Voice Typing**: fix battery drain when **Rambler** is selected as the voice input.
* **Gboard:** **Advanced Voice Typing**: fix Rambler voice typing stopping when the screen is rotated.
* **Gboard:** **Advanced Voice Typing**: with **Standard** voice typing, Gboard now remembers the on-device recognizer check result instead of repeating it every time the keyboard opens, which reduces background work in **Speech Recognition & Synthesis**.
* **Gboard / Text Expander:** shortcuts never expanded, because Gboard's Space key carries a space as its data and every Space press was skipped.
* **Gboard / Clipboard Enhancements:** the **Search** button now shows outside edit mode, and works with the popup add-clip field that most keyboard layouts use.

### ✨ Tính năng mới

* **Gboard / Clipboard Enhancements:** công tắc mới **Xóa tham số theo dõi khỏi liên kết đã sao chép**, tắt mặc định. Liên kết được gỡ các tham số chỉ để theo dõi như `utm_*`, `fbclid`, `gclid` và `si` của YouTube/Spotify trước khi lưu vào lịch sử bảng nhớ tạm. Các tham số khác giữ nguyên.
* **Gboard:** patch mới **Hide Long-Press Accents**: ẩn các biến thể chữ Latin có dấu trong popup nhấn giữ, vẫn giữ ký hiệu nhấn giữ (như `@`, `#`, chữ số), phím tắt chỉnh sửa và bàn phím không phải Latin. Tắt mặc định; bật trong **Patches → Keys, Layout & Symbols → Hide Long-Press Accents**. **Chữ có dấu được giữ lại** và **Mẫu ngôn ngữ** chọn nhiều (FR, DE, ES, PT, IT, TR, PL, Bắc Âu, CS/SK, VI) giữ các chữ đã chọn ở cả chữ hoa và thường; để trống danh sách thì ẩn mọi chữ có dấu.
* **Gboard / Second Toolbar Row:** mục **Bố cục** mới với **Căn nút** (trái, giữa, dàn đều), thanh trượt **Cỡ biểu tượng** (50–150%) và **Chiều cao hàng** (0–150%).
* **Gboard / Clipboard Enhancements:** **Số cột** có thêm tùy chọn **Tùy chỉnh** từ 1–10 cột.
* **Gboard:** ô nhập văn bản trong cài đặt và ô thử bàn phím xuống dòng tối đa 6 dòng thay vì cuộn trên một dòng.
* **Gboard / Custom Stickers:** **Xuất tất cả gói** lưu mọi gói sticker vào một file .zip. Nhập lại file đó để khôi phục tất cả, ví dụ sau khi cài lại hoặc khi đổi máy.
* **Gboard / Custom Stickers:** **Nhập gói** giờ nhận cả file **.wastickers** của WhatsApp và file .zip chứa ảnh. Mỗi thư mục thành một gói, đặt tên theo `title.txt` nếu có. Sticker WebP động tối đa 1 MB giữ nguyên chuyển động.
* **Gboard / Clipboard Enhancements:** thêm `#link`, `#image` hoặc `#text` khi tìm trong bảng nhớ tạm để chỉ hiện loại đó. Dùng chung được với từ khóa, ví dụ `#link github` tìm các link GitHub.
* **Gboard:** cập nhật morphe-patcher lên **v2.6.0**.
* **Gboard:** **Swipeable Custom Top Row** đổi tên thành `Snippets & Scripts` và bỏ thao tác vuốt trái/phải trên hàng đầu. Thay vào đó, nút **Snippets & Scripts** mới trên thanh công cụ Gboard mở một bảng nổi mạnh hơn, dùng được với mọi bàn phím.
* **Gboard:** **Snippets & Scripts**: sắp xếp hành động theo nhóm. Trang cài đặt có thêm tài liệu tra cứu được cho 32 Host API có sẵn và 14 script mẫu.
* **Gboard:** **Snippets & Scripts**: nâng cấp engine QuickJS lên v0.18.0.
* **Gboard:** **Snippets & Scripts**: Host API **Lưu trữ lâu dài cho script** mới, giữ giá trị giữa các lần chạy và dùng chung cho mọi script.
* **Gboard:** **Snippets & Scripts**: tùy chọn mới **Tự dùng toàn bộ nội dung khi không chọn gì**. Script JavaScript có thể lấy cả ô nhập làm đầu vào, không cần chọn văn bản trước.
* **Gboard:** patch mới **Second Toolbar Row**: thêm hàng thứ hai luôn hiện các nút thanh công cụ Gboard. Chọn nút từ các nút có sẵn của Gboard và đặt hàng này trên hoặc dưới thanh công cụ chính. Có thể thêm nút **Second toolbar** vào thanh chính để ẩn/hiện hàng này ngay mà không cần đóng bàn phím.
* **Gboard:** trang mô hình ngôn ngữ có thêm danh sách **Giới thiệu** tìm kiếm được, giải thích công dụng của 9 nhóm mô hình. Danh sách ngôn ngữ từ điển cùng các màn so sánh sao lưu và Flag giờ hỗ trợ tìm kiếm, lọc và sao chép.
* **Gboard / Text Expander:** patch mới. Gõ từ tắt như `;dc` rồi nhấn Cách để thay bằng đoạn văn dài. Nội dung có thể dùng `{date}`, `{time}`, `{clipboard}` và `{cursor}`. Bỏ qua ô mật khẩu. Quản lý từ tắt trong **Patches → Keyboard tools → Text Expander**.
* **Gboard / Clipboard Enhancements:** nút **Tìm kiếm** trên đầu bảng nhớ tạm. Gõ từ khóa rồi nhấn Xong để chỉ hiện các đoạn khớp, không phân biệt hoa thường và dấu. Nhấn lại nút hoặc đóng bảng nhớ tạm để xóa tìm kiếm.
* **Gboard / Clipboard Enhancements:** trong chế độ chỉnh sửa, chọn các đoạn là ảnh rồi nhấn nút ảnh để lưu vào một gói **Custom Stickers** hoặc gói mới. Cần patch Custom Stickers.

### 💄 Cải tiến

* **Gboard / Clipboard Enhancements:** nút **Tìm kiếm** giờ nằm sát bên phải đầu bảng nhớ tạm, mở form tìm kiếm riêng có tiêu đề **Tìm trong bảng nhớ tạm**, gợi ý nhập và nút **Tìm** thay cho form **Thêm mục** và nút **Lưu** của Gboard. Tìm kiếm không còn có thể lưu từ khóa thành clip mới.

### 🐛 Sửa lỗi

* **Gboard / Second Toolbar Row:** biểu tượng giờ cùng cỡ với thanh công cụ chính, không còn to hơn trên một số máy.
* **Gboard / Second Toolbar Row:** sửa lỗi nút bị mờ hoặc thiếu ở lần mở bàn phím đầu tiên sau khi chuyển sang Gboard hoặc khởi động lại.
* **Gboard / Clipboard Enhancements** và **Custom Symbols:** sửa lỗi vá thất bại (`IndexOutOfBoundsException: Index 0 out of bounds for length 0`) trên **Morphe Manager 2.10.0** (Morphe Patcher 2.8.0), vẫn tương thích với các bản cũ.
* **Gboard:** **Advanced Voice Typing**: sửa lỗi hao pin khi chọn **Rambler** làm phương thức nhập giọng nói.
* **Gboard:** **Advanced Voice Typing**: sửa lỗi nhập giọng nói Rambler bị dừng khi xoay màn hình.
* **Gboard:** **Advanced Voice Typing**: với nhập giọng nói **Tiêu chuẩn**, Gboard giờ nhớ kết quả kiểm tra trình nhận dạng trên thiết bị thay vì kiểm tra lại mỗi lần mở bàn phím, giảm tác vụ nền của **Speech Recognition & Synthesis**.
* **Gboard / Text Expander:** từ tắt không bao giờ được thay, vì phím Cách của Gboard mang theo dấu cách làm dữ liệu nên mọi lần nhấn Cách đều bị bỏ qua.
* **Gboard / Clipboard Enhancements:** nút **Tìm kiếm** giờ hiện cả khi không ở chế độ chỉnh sửa, và hoạt động với ô thêm clip dạng popup mà hầu hết bố cục bàn phím dùng.

## [4.6.0-dev.7](https://github.com/havaem/Gboard-patches/compare/v4.6.0-dev.6...v4.6.0-dev.7) (2026-12-03)

### 💄 Improvements

* **Gboard / Custom Stickers:** shorter, clearer descriptions and hints in the sticker settings; the redundant summary under **Show in keyboard** is gone.

### 💄 Cải tiến

* **Gboard / Custom Stickers:** mô tả và gợi ý trong phần cài đặt sticker ngắn gọn, rõ ràng hơn; bỏ dòng mô tả thừa dưới **Hiện trên bàn phím**.

## [4.6.0-dev.6](https://github.com/havaem/Gboard-patches/compare/v4.6.0-dev.5...v4.6.0-dev.6) (2026-12-03)

### ✨ New Features

* **Gboard / Clipboard Enhancements:** new **Remove tracking parameters from copied links** switch, off by default. Links lose tracking-only parameters such as `utm_*`, `fbclid`, `gclid` and YouTube/Spotify `si` before they are saved to the clipboard history. Other parameters stay.
* **Gboard:** new **Hide Long-Press Accents** patch: hides accented Latin letter variants in letter long-press popups while keeping long-press symbols (such as `@`, `#` and digits), editing shortcuts and non-Latin keyboards untouched. Off by default; enable it under **Patches → Keys, Layout & Symbols → Hide Long-Press Accents**. **Kept accented letters** and multi-select **Language presets** (FR, DE, ES, PT, IT, TR, PL, Nordic, CS/SK, VI) keep chosen letters in both cases; an empty list hides all accents.
* **Gboard / Second Toolbar Row:** new **Layout** section with **Button alignment** (left, center, distribute evenly), **Icon size** (50–150%) and **Row height** (0–150%) sliders.
* **Gboard / Clipboard Enhancements:** **Columns** adds a **Custom** option for 1–10 columns.
* **Gboard:** settings text input dialogs and the keyboard preview test box wrap to up to 6 lines instead of scrolling on one line.
* **Gboard / Custom Stickers:** GIF and WebP stickers up to 512 px and 1 MB now keep their animation in the keyboard and when sent, instead of becoming still images. Larger ones are still saved as still images. Animated stickers are never edited: default edits skip them, and the editor shows them as not editable. Animated stickers edited in an earlier version get a **Restore animation** button.

### 🐛 Bug Fixes

* **Gboard / Second Toolbar Row:** icons now match the main toolbar icon size instead of looking larger on some devices.
* **Gboard / Second Toolbar Row:** fix buttons appearing disabled or missing on the first keyboard open after switching to Gboard or restarting it.
* **Gboard / Clipboard Enhancements** and **Custom Symbols:** fix patching failure (`IndexOutOfBoundsException: Index 0 out of bounds for length 0`) on **Morphe Manager 2.10.0** (Morphe Patcher 2.8.0), while staying compatible with earlier versions.

### ✨ Tính năng mới

* **Gboard / Clipboard Enhancements:** công tắc mới **Xóa tham số theo dõi khỏi liên kết đã sao chép**, tắt mặc định. Liên kết được gỡ các tham số chỉ để theo dõi như `utm_*`, `fbclid`, `gclid` và `si` của YouTube/Spotify trước khi lưu vào lịch sử bảng nhớ tạm. Các tham số khác giữ nguyên.
* **Gboard:** patch mới **Hide Long-Press Accents**: ẩn các biến thể chữ Latin có dấu trong popup nhấn giữ, vẫn giữ ký hiệu nhấn giữ (như `@`, `#`, chữ số), phím tắt chỉnh sửa và bàn phím không phải Latin. Tắt mặc định; bật trong **Patches → Keys, Layout & Symbols → Hide Long-Press Accents**. **Chữ có dấu được giữ lại** và **Mẫu ngôn ngữ** chọn nhiều (FR, DE, ES, PT, IT, TR, PL, Bắc Âu, CS/SK, VI) giữ các chữ đã chọn ở cả chữ hoa và thường; để trống danh sách thì ẩn mọi chữ có dấu.
* **Gboard / Second Toolbar Row:** mục **Bố cục** mới với **Căn nút** (trái, giữa, dàn đều), thanh trượt **Cỡ biểu tượng** (50–150%) và **Chiều cao hàng** (0–150%).
* **Gboard / Clipboard Enhancements:** **Số cột** có thêm tùy chọn **Tùy chỉnh** từ 1–10 cột.
* **Gboard:** ô nhập văn bản trong cài đặt và ô thử bàn phím xuống dòng tối đa 6 dòng thay vì cuộn trên một dòng.
* **Gboard / Custom Stickers:** sticker GIF và WebP tối đa 512 px và 1 MB giờ giữ nguyên chuyển động trên bàn phím và khi gửi, không còn bị thành ảnh tĩnh. Ảnh lớn hơn vẫn được lưu thành ảnh tĩnh. Sticker động không bao giờ bị chỉnh sửa: chỉnh sửa mặc định bỏ qua chúng, và trình chỉnh sửa báo là không sửa được. Sticker động đã bị sửa ở bản trước có nút **Khôi phục chuyển động**.

### 🐛 Sửa lỗi

* **Gboard / Second Toolbar Row:** biểu tượng giờ cùng cỡ với thanh công cụ chính, không còn to hơn trên một số máy.
* **Gboard / Second Toolbar Row:** sửa lỗi nút bị mờ hoặc thiếu ở lần mở bàn phím đầu tiên sau khi chuyển sang Gboard hoặc khởi động lại.
* **Gboard / Clipboard Enhancements** và **Custom Symbols:** sửa lỗi vá thất bại (`IndexOutOfBoundsException: Index 0 out of bounds for length 0`) trên **Morphe Manager 2.10.0** (Morphe Patcher 2.8.0), vẫn tương thích với các bản cũ.

## [4.6.0-dev.5](https://github.com/havaem/Gboard-patches/compare/v4.6.0-dev.4...v4.6.0-dev.5) (2026-12-02)

### ✨ New Features

* **Gboard / Custom Stickers:** **Export all packs** saves every sticker pack in one .zip file. Import that file to restore them all, for example after reinstalling or on a new phone.
* **Gboard / Custom Stickers:** **Import pack** now also accepts WhatsApp **.wastickers** files and plain .zip files of images. Each folder becomes one pack, named by its `title.txt` when it has one. Animated WebP stickers up to 1 MB keep their animation.
* **Gboard / Clipboard Enhancements:** add `#link`, `#image` or `#text` to a clipboard search to show only that kind of clip. They combine with words, so `#link github` finds GitHub links.

### ✨ Tính năng mới

* **Gboard / Custom Stickers:** **Xuất tất cả gói** lưu mọi gói sticker vào một file .zip. Nhập lại file đó để khôi phục tất cả, ví dụ sau khi cài lại hoặc khi đổi máy.
* **Gboard / Custom Stickers:** **Nhập gói** giờ nhận cả file **.wastickers** của WhatsApp và file .zip chứa ảnh. Mỗi thư mục thành một gói, đặt tên theo `title.txt` nếu có. Sticker WebP động tối đa 1 MB giữ nguyên chuyển động.
* **Gboard / Clipboard Enhancements:** thêm `#link`, `#image` hoặc `#text` khi tìm trong bảng nhớ tạm để chỉ hiện loại đó. Dùng chung được với từ khóa, ví dụ `#link github` tìm các link GitHub.

## [4.6.0-dev.4](https://github.com/havaem/Gboard-patches/compare/v4.6.0-dev.3...v4.6.0-dev.4) (2026-12-01)

### ✨ New Features

* **Gboard:** update morphe-patcher to **v2.6.0**.
* **Gboard:** **Swipeable Custom Top Row** is renamed to `Snippets & Scripts`. The top-row left/right swipe is gone; instead, a new **Snippets & Scripts** button in the Gboard toolbar opens a more powerful floating panel that works on any keyboard.
* **Gboard:** **Snippets & Scripts**: organize your actions into groups. The settings page now includes a searchable reference for all 32 built-in Host APIs and 14 example scripts.
* **Gboard:** **Snippets & Scripts**: the QuickJS engine is upgraded to v0.18.0.
* **Gboard:** **Snippets & Scripts**: new **Script persistent storage** Host API that keeps values saved across script runs and is shared by all your scripts.
* **Gboard:** **Snippets & Scripts**: new **Auto-use all input when nothing is selected** option. JavaScript scripts can use the whole input field as input, so you no longer have to select text first.
* **Gboard:** new **Second Toolbar Row** patch: adds an always-visible second row of Gboard toolbar buttons. Pick its buttons from Gboard's own toolbar buttons and place the row above or below the main toolbar. You can also add a **Second toolbar** button to the main toolbar to show or hide the row instantly without closing the keyboard.
* **Gboard:** the language model page adds a searchable **About** list that explains what each of the 9 model families does. The dictionary language list and the backup and Flag diff views now support search, filters, and copying.

### 🐛 Bug Fixes

* **Gboard:** **Advanced Voice Typing**: fix battery drain when **Rambler** is selected as the voice input.
* **Gboard:** **Advanced Voice Typing**: fix Rambler voice typing stopping when the screen is rotated.
* **Gboard:** **Advanced Voice Typing**: with **Standard** voice typing, Gboard now remembers the on-device recognizer check result instead of repeating it every time the keyboard opens, which reduces background work in **Speech Recognition & Synthesis**.

### ✨ Tính năng mới

* **Gboard:** cập nhật morphe-patcher lên **v2.6.0**.
* **Gboard:** **Swipeable Custom Top Row** đổi tên thành `Snippets & Scripts` và bỏ thao tác vuốt trái/phải trên hàng đầu. Thay vào đó, nút **Snippets & Scripts** mới trên thanh công cụ Gboard mở một bảng nổi mạnh hơn, dùng được với mọi bàn phím.
* **Gboard:** **Snippets & Scripts**: sắp xếp hành động theo nhóm. Trang cài đặt có thêm tài liệu tra cứu được cho 32 Host API có sẵn và 14 script mẫu.
* **Gboard:** **Snippets & Scripts**: nâng cấp engine QuickJS lên v0.18.0.
* **Gboard:** **Snippets & Scripts**: Host API **Lưu trữ lâu dài cho script** mới, giữ giá trị giữa các lần chạy và dùng chung cho mọi script.
* **Gboard:** **Snippets & Scripts**: tùy chọn mới **Tự dùng toàn bộ nội dung khi không chọn gì**. Script JavaScript có thể lấy cả ô nhập làm đầu vào, không cần chọn văn bản trước.
* **Gboard:** patch mới **Second Toolbar Row**: thêm hàng thứ hai luôn hiện các nút thanh công cụ Gboard. Chọn nút từ các nút có sẵn của Gboard và đặt hàng này trên hoặc dưới thanh công cụ chính. Có thể thêm nút **Second toolbar** vào thanh chính để ẩn/hiện hàng này ngay mà không cần đóng bàn phím.
* **Gboard:** trang mô hình ngôn ngữ có thêm danh sách **Giới thiệu** tìm kiếm được, giải thích công dụng của 9 nhóm mô hình. Danh sách ngôn ngữ từ điển cùng các màn so sánh sao lưu và Flag giờ hỗ trợ tìm kiếm, lọc và sao chép.

### 🐛 Sửa lỗi

* **Gboard:** **Advanced Voice Typing**: sửa lỗi hao pin khi chọn **Rambler** làm phương thức nhập giọng nói.
* **Gboard:** **Advanced Voice Typing**: sửa lỗi nhập giọng nói Rambler bị dừng khi xoay màn hình.
* **Gboard:** **Advanced Voice Typing**: với nhập giọng nói **Tiêu chuẩn**, Gboard giờ nhớ kết quả kiểm tra trình nhận dạng trên thiết bị thay vì kiểm tra lại mỗi lần mở bàn phím, giảm tác vụ nền của **Speech Recognition & Synthesis**.

## [4.6.0-dev.3](https://github.com/havaem/Gboard-patches/compare/v4.6.0-dev.2...v4.6.0-dev.3) (2026-11-27)

### 💄 Improvements

* **Gboard / Clipboard Enhancements:** the **Search** button now sits at the far right of the clipboard header. It opens a real search form, titled **Search clipboard**, with a hint and a **Search** button instead of Gboard's **Add item** form and **Save** button. Searching can no longer save the query as a new clip.

### 💄 Cải tiến

* **Gboard / Clipboard Enhancements:** nút **Tìm kiếm** giờ nằm sát bên phải đầu bảng nhớ tạm, mở form tìm kiếm riêng có tiêu đề **Tìm trong bảng nhớ tạm**, gợi ý nhập và nút **Tìm** thay cho form **Thêm mục** và nút **Lưu** của Gboard. Tìm kiếm không còn có thể lưu từ khóa thành clip mới.

## [4.6.0-dev.2](https://github.com/havaem/Gboard-patches/compare/v4.6.0-dev.1...v4.6.0-dev.2) (2026-11-27)

### 🐛 Bug Fixes

* **Gboard / Text Expander:** shortcuts never expanded, because Gboard's Space key carries a space as its data and every Space press was skipped.
* **Gboard / Clipboard Enhancements:** the **Search** button now shows outside edit mode, and works with the popup add-clip field that most keyboard layouts use.

### 🐛 Sửa lỗi

* **Gboard / Text Expander:** từ tắt không bao giờ được thay, vì phím Cách của Gboard mang theo dấu cách làm dữ liệu nên mọi lần nhấn Cách đều bị bỏ qua.
* **Gboard / Clipboard Enhancements:** nút **Tìm kiếm** giờ hiện cả khi không ở chế độ chỉnh sửa, và hoạt động với ô thêm clip dạng popup mà hầu hết bố cục bàn phím dùng.

## [4.6.0-dev.1](https://github.com/havaem/Gboard-patches/compare/v4.5.0...v4.6.0-dev.1) (2026-11-27)

### ✨ New Features

* **Gboard / Text Expander:** new patch. Type a shortcut such as `;addr` and press Space to replace it with longer text. Expansions can use `{date}`, `{time}`, `{clipboard}` and `{cursor}`. Password fields are skipped. Manage shortcuts under **Patches → Keyboard tools → Text Expander**.
* **Gboard / Clipboard Enhancements:** a **Search** button in the clipboard header. Type a word and tap Done to show only matching clips; letter case and accents are ignored. Tap the button again, or close the clipboard, to clear the search.
* **Gboard / Clipboard Enhancements:** in edit mode, select image clips and tap the image button to save them to a **Custom Stickers** pack or a new pack. Requires the Custom Stickers patch.

### ✨ Tính năng mới

* **Gboard / Text Expander:** patch mới. Gõ từ tắt như `;dc` rồi nhấn Cách để thay bằng đoạn văn dài. Nội dung có thể dùng `{date}`, `{time}`, `{clipboard}` và `{cursor}`. Bỏ qua ô mật khẩu. Quản lý từ tắt trong **Patches → Keyboard tools → Text Expander**.
* **Gboard / Clipboard Enhancements:** nút **Tìm kiếm** trên đầu bảng nhớ tạm. Gõ từ khóa rồi nhấn Xong để chỉ hiện các đoạn khớp, không phân biệt hoa thường và dấu. Nhấn lại nút hoặc đóng bảng nhớ tạm để xóa tìm kiếm.
* **Gboard / Clipboard Enhancements:** trong chế độ chỉnh sửa, chọn các đoạn là ảnh rồi nhấn nút ảnh để lưu vào một gói **Custom Stickers** hoặc gói mới. Cần patch Custom Stickers.

## [4.5.0](https://github.com/jasonwu1994/Gboard-patches/compare/v4.4.0...v4.5.0) (2026-11-27)

### ✨ New Features

* **Gboard / Custom Stickers:** new patch. Create your own sticker packs that appear first in Gboard's Stickers tab, with a pack cover, a sticker preview grid, multi-select import (including from other apps such as Google Photos), drag-and-drop reordering, batch edits and zip export/import.
* **Gboard / Custom Stickers:** a sticker editor with plain-background removal, round corners and an outline with adjustable width and color. Edits are kept non-destructively, so you can always re-edit from the original, and each pack can apply default edits to newly added stickers.
* **Gboard / Custom Stickers:** the default app name is now GboardHavaem.
* **Gboard:** **Backup & Restore** can now export Gboard's own personal data to a ZIP file. You choose what to include: learned words, personal dictionary, blocked suggestions, emoji and GIF history, custom themes, pinned clipboard items, and Gboard settings.
* **Gboard:** **Import Gboard data** restores the items you choose. Before importing, it lists everything that will be replaced. Afterwards, it shows the result for each item and offers **Restart Gboard**. Backups from a newer Gboard are rejected. Only pinned clipboard items are included, and Gboard may ask for contacts access after you restore settings.

### ⚡ Performance

* **Gboard / Custom Stickers:** thumbnails, the pack index and editor render stages are cached, and pack export streams images instead of holding the whole pack in memory.

### 🐛 Bug Fixes

* **Gboard:** **Frosted Glass**: fix an issue where invoking the keyboard could leave the background transparent without blur until you tap a key, by scheduling a single next-frame redraw after a new blur surface is created.

### ✨ Tính năng mới

* **Gboard / Custom Stickers:** patch mới. Tạo gói sticker riêng, hiện đầu tiên trong tab Sticker của Gboard, có ảnh bìa, lưới xem trước, nhập nhiều ảnh cùng lúc (kể cả từ app khác như Google Photos), kéo thả sắp xếp, chỉnh sửa hàng loạt và xuất/nhập zip.
* **Gboard / Custom Stickers:** trình chỉnh sửa sticker với xóa nền đơn sắc, bo góc và viền có thanh kéo độ dày, đổi màu. Chỉnh sửa không phá hủy ảnh gốc nên luôn sửa lại được, và mỗi gói có thể tự áp dụng chỉnh sửa mặc định cho sticker mới.
* **Gboard / Custom Stickers:** tên app mặc định đổi thành GboardHavaem.
* **Gboard:** **Sao lưu & Khôi phục** giờ có thể xuất dữ liệu cá nhân của Gboard ra file ZIP, tùy chọn các mục: từ đã học, từ điển cá nhân, gợi ý bị chặn, lịch sử emoji và GIF, giao diện tùy chỉnh, mục clipboard đã ghim và cài đặt Gboard.
* **Gboard:** **Nhập dữ liệu Gboard** khôi phục các mục bạn chọn, liệt kê những gì sẽ bị thay thế trước khi nhập, hiển thị kết quả từng mục và cho phép **Khởi động lại Gboard**. Bản sao lưu từ Gboard mới hơn sẽ bị từ chối.

### ⚡ Hiệu năng

* **Gboard / Custom Stickers:** ảnh thu nhỏ, danh sách gói và các bước dựng ảnh của editor được lưu đệm; xuất gói xử lý từng ảnh thay vì giữ cả gói trong bộ nhớ.

### 🐛 Sửa lỗi

* **Gboard:** **Frosted Glass**: sửa lỗi khi mở bàn phím nền có thể trong suốt và không có hiệu ứng mờ cho đến khi chạm một phím.

## [4.5.0-dev.7](https://github.com/jasonwu1994/Gboard-patches/compare/v4.5.0-dev.4...v4.5.0-dev.7) (2026-11-25)

### ✨ New Features

* **Gboard:** **Backup & Restore** can now export Gboard's own personal data to a ZIP file. You choose what to include: learned words, personal dictionary, blocked suggestions, emoji and GIF history, custom themes, pinned clipboard items, and Gboard settings.
* **Gboard:** **Import Gboard data** restores the items you choose. Before importing, it lists everything that will be replaced. Afterwards, it shows the result for each item and offers **Restart Gboard**. Backups from a newer Gboard are rejected. Only pinned clipboard items are included, and Gboard may ask for contacts access after you restore settings.

### 🐛 Bug Fixes

* **Gboard:** **Frosted Glass**: fix an issue where invoking the keyboard could leave the background transparent without blur until you tap a key, by scheduling a single next-frame redraw after a new blur surface is created.

### ✨ 新功能

* **Gboard:** **備份與還原**新增 Gboard 個人化資料匯出，可以自選要存進 ZIP 檔的項目：記憶字詞、個人字典、封鎖的建議字詞、表情符號與 GIF 紀錄、自訂主題、已固定的剪貼簿項目和 Gboard 設定。
* **Gboard:** 「匯入 Gboard 資料」可以自選要還原的項目。匯入前會列出所有會被覆蓋的內容，完成後逐項顯示結果，並提供「重新啟動 Gboard」。較新版本 Gboard 的備份無法匯入。剪貼簿只包含已固定的項目；還原 Gboard 設定後，Gboard 可能會要求聯絡人權限。

### 🐛 修復

* **Gboard:** **磨砂玻璃**：修復開啟鍵盤時背景可能只剩透明、沒有顯示模糊效果，必須按下任意按鍵後才恢復的問題；現在建立新的模糊表面後會自動補排一次下一幀重繪。

## [4.5.0-dev.4](https://github.com/jasonwu1994/Gboard-patches/compare/v4.5.0-dev.3...v4.5.0-dev.4) (2026-11-24)

### ✨ New Features

* **Gboard:** **Clipboard Enhancements** adds an optional **Select All** button at the far left of the clipboard edit toolbar. Enable it under **Patches → Clipboard → General**, where the setting includes a description and preview. **Select All** includes pinned clips by default. Turn on **Exclude pinned clips** to select only unpinned clips, then use Gboard’s built-in **Delete** button to remove the selection.

### ✨ 新功能

* **Gboard:** **剪貼簿增強**新增「編輯時新增全選按鈕」，預設關閉。可在 **Patches → 剪貼簿 → 一般**查看說明、預覽並開啟。啟用後，「全選」會出現在編輯工具列最左側，預設包含釘選項目。開啟「排除釘選」後，全選只勾選未釘選項目，再按 Gboard 原生刪除鍵即可批次刪除。

## [4.5.0-dev.3](https://github.com/jasonwu1994/Gboard-patches/compare/v4.5.0-dev.2...v4.5.0-dev.3) (2026-11-23)

### ✨ New Features

* **Gboard:** add 9 more buttons to the `Toolbar Editing Buttons` patch: Forward Delete, Paste as plain text, Home, End, Tab, and the Left, Right, Up, and Down arrow keys.
* **Gboard:** toolbar button labels for `Toolbar Editing Buttons`, `Floating Web Search`, and `Incognito Mode Toggle` now follow the **Language** setting on the `Patches` settings page instead of always showing English.

### 🐛 Bug Fixes

* **Gboard:** **Toolbar Editing Buttons**: redraw the Select All icon so it no longer looks identical to Gboard's built-in Resize button.

### ✨ 新功能

* **Gboard:** `Toolbar Editing Buttons` Patch 新增 9 個按鈕：向前刪除、純文字貼上、行首、行尾、Tab，以及上、下、左、右方向鍵。
* **Gboard:** `Toolbar Editing Buttons`、`Floating Web Search` 與 `Incognito Mode Toggle` 的工具列按鈕文字改為跟隨 `Patches` 設定頁的「語言」設定，不再固定顯示英文。

### 🐛 修復

* **Gboard:** **Toolbar Editing Buttons**：重新繪製「全選」圖示，不再與 Gboard 內建的「調整大小」按鈕完全相同。

## [4.5.0-dev.2](https://github.com/jasonwu1994/Gboard-patches/compare/v4.5.0-dev.1...v4.5.0-dev.2) (2026-11-23)

### ✨ New Features

* **Gboard:** add 11 more languages to the `Patches` settings page: Simplified Chinese, Japanese, Korean, Spanish, Brazilian Portuguese, Russian, German, French, Vietnamese, Indonesian, and Turkish. When **Language** is set to **System default**, the settings page follows your system language if it is supported; you can also pick any of the 13 bundled languages manually. Any text that is not translated yet is shown in English.

### ✨ 新功能

* **Gboard:** `Patches` 設定頁新增 11 種語言：簡體中文、日文、韓文、西班牙文、巴西葡萄牙文、俄文、德文、法文、越南文、印尼文與土耳其文。「語言」設為「跟隨系統」時，若系統語言在支援範圍內，設定頁會自動切換；也可以手動選擇任一種內建語言（共 13 種）。尚未翻譯的文字會以英文顯示。

## [4.5.0-dev.1](https://github.com/jasonwu1994/Gboard-patches/compare/v4.4.0...v4.5.0-dev.1) (2026-11-22)

### ✨ New Features

* **Gboard:** **Web Clipboard**: add bidirectional image and screenshot sync. Copy an image or take a screenshot on your phone to see it in the web portal right away, or upload, paste, or drag-and-drop one or multiple images from your browser directly into your phone's clipboard and Gboard clipboard history.
* **Gboard:** **Web Clipboard**: upgrade the image viewer and workspace UI with a fullscreen lightbox featuring fixed full-height left/right navigation edges, a bottom thumbnail filmstrip for quick switching, top-right copy/download/close actions, compact upload previews, a checkerboard backdrop for transparent images, and refined empty states and same-day timestamps.

### 🐛 Bug Fixes

* **Gboard:** **Web Clipboard**: fix cleared messages reappearing after reloading the page by clearing the phone-hosted latest clipboard snapshot along with the browser thread.
* **Gboard:** **Web Clipboard**: fix message ordering when phone and computer clocks differ by ordering thread items using the browser's local receive time.
* **Gboard:** **Web Clipboard**: fix top action button clipping in the image lightbox, corner border clipping on the drag-and-drop overlay, and potential history entry collisions when uploading multiple images at once.

### ✨ 新功能

* **Gboard:** **Web Clipboard**：新增雙向圖片與截圖同步。在手機複製圖片或截圖後會即時顯示在網頁端；在電腦網頁點選、貼上或拖曳單張／多張圖片，也會直接同步到手機系統剪貼簿與 Gboard 剪貼簿歷史中。
* **Gboard:** **Web Clipboard**：優化圖片檢視與介面體驗，包含全新全螢幕圖片預覽燈箱（固定左右全高切換區域、底部所有圖片縮圖預覽列、右上角複製／下載／關閉按鈕）、精簡的待傳圖片列、透明圖片棋盤格底紋，以及更俐落的空狀態與同日時間戳顯示。

### 🐛 修復

* **Gboard:** **Web Clipboard**：修復清空對話後重新整理網頁時舊訊息會再次出現的問題，現在清空時會一併重置手機端快取的最新剪貼簿狀態。
* **Gboard:** **Web Clipboard**：修復手機與電腦系統時間存在誤差時訊息排序錯亂的問題，改以電腦端實際收到訊息的時間排序。
* **Gboard:** **Web Clipboard**：修復圖片預覽燈箱頂部按鈕裁切、拖曳上傳外框四角邊線被遮擋，以及連續上傳多張圖片時 Gboard 剪貼簿歷史項目可能互相覆蓋的問題。

## [4.4.0](https://github.com/jasonwu1994/Gboard-patches/compare/v4.3.0...v4.4.0) (2026-11-21)

### ✨ New Features

* **Gboard:** switch icon sizing in the G logo patch from dp to percentages. Your icons can now get biiiiiig!
* **Gboard:** add support for custom package names in Package Rename.
* **Gboard:** add the Shift + Backspace Forward Delete patch. Hold Shift and press Backspace to delete the character after the cursor, like the Delete key on a computer keyboard.
* **Gboard:** add a **Rambler Auto Stop** option (Off, 3 seconds, 5 seconds, or custom 1–59 seconds) to **Advanced Voice Typing** to automatically stop Rambler voice typing and keep the text after the chosen period of silence.
* **Gboard:** add a **Shortcut position** option (**First** or **Last**) to **Long-Press Editing Shortcuts** to choose where the editing shortcut appears in a key's long-press popup.

### 🐛 Bug Fixes

* **Gboard:** fix **Key transparency** in **Frosted Glass** not applying to the circular background behind the microphone or other shortcut in the top-right toolbar slot, while keeping the icon clear and preserving transparent idle states.
* **Gboard:** keep standard voice typing in Traditional Chinese (zh-TW) on Gboard's built-in S3 recognizer with **Advanced Voice Typing**, and allow S3 voice typing in airplane mode when a usable network (such as Wi-Fi) is connected.

### ✨ 新功能

* **Gboard:** G logo patch：圖示大小從 dp 改為百分比調整，現在你的圖示可以變得超級大！
* **Gboard:** Package Rename 新增自訂套件名稱功能。
* **Gboard:** 新增「Shift + Backspace Forward Delete」Patch。按住 Shift 再按退格鍵，就能刪除游標右邊的字，就像電腦鍵盤上的 Delete 鍵。
* **Gboard:** 在「進階語音輸入」新增「Rambler 自動停止」選項（關閉、3 秒、5 秒或自訂 1–59 秒），停止說話達設定時間後自動結束 Rambler 語音輸入並保留文字。
* **Gboard:** 在「長按編輯快捷鍵」新增「快捷鍵位置」選項（第一個／最後一個），可自訂快捷鍵在長按選單中的位置。

### 🐛 修復

* **Gboard:** 修復「磨砂玻璃」的「按鍵透明度」未套用到工具列最右側麥克風或其他快捷按鈕圓底的問題，同時保持前景圖示清晰並保留自訂主題的待機透明狀態。
* **Gboard:** 搭配「進階語音輸入」時，讓繁體中文（zh-TW）標準語音輸入維持使用 Gboard 內建 S3 辨識器，並修復飛航模式下已連上可用網路（如 Wi-Fi）時 S3 語音輸入被拒絕的問題。

## [4.4.0-dev.5](https://github.com/jasonwu1994/Gboard-patches/compare/v4.4.0-dev.3...v4.4.0-dev.5) (2026-11-21)

### ✨ New Features

* **Gboard:** add a **Rambler Auto Stop** option (Off, 3 seconds, 5 seconds, or custom 1–59 seconds) to **Advanced Voice Typing** to automatically stop Rambler voice typing and keep the text after the chosen period of silence.
* **Gboard:** add a **Shortcut position** option (**First** or **Last**) to **Long-Press Editing Shortcuts** to choose where the editing shortcut appears in a key's long-press popup.

### 🐛 Bug Fixes

* **Gboard:** fix **Key transparency** in **Frosted Glass** not applying to the circular background behind the microphone or other shortcut in the top-right toolbar slot, while keeping the icon clear and preserving transparent idle states.
* **Gboard:** keep standard voice typing in Traditional Chinese (zh-TW) on Gboard's built-in S3 recognizer with **Advanced Voice Typing**, and allow S3 voice typing in airplane mode when a usable network (such as Wi-Fi) is connected.

### ✨ 新功能

* **Gboard:** 在「進階語音輸入」新增「Rambler 自動停止」選項（關閉、3 秒、5 秒或自訂 1–59 秒），停止說話達設定時間後自動結束 Rambler 語音輸入並保留文字。
* **Gboard:** 在「長按編輯快捷鍵」新增「快捷鍵位置」選項（第一個／最後一個），可自訂快捷鍵在長按選單中的位置。

### 🐛 修復

* **Gboard:** 修復「磨砂玻璃」的「按鍵透明度」未套用到工具列最右側麥克風或其他快捷按鈕圓底的問題，同時保持前景圖示清晰並保留自訂主題的待機透明狀態。
* **Gboard:** 搭配「進階語音輸入」時，讓繁體中文（zh-TW）標準語音輸入維持使用 Gboard 內建 S3 辨識器，並修復飛航模式下已連上可用網路（如 Wi-Fi）時 S3 語音輸入被拒絕的問題。

## [4.4.0-dev.3](https://github.com/jasonwu1994/Gboard-patches/compare/v4.4.0-dev.2...v4.4.0-dev.3) (2026-11-18)

### ✨ New Features

* **Gboard:** add the Shift + Backspace Forward Delete patch. Hold Shift and press Backspace to delete the character after the cursor, like the Delete key on a computer keyboard.

### ✨ 新功能

* **Gboard:** 新增「Shift + Backspace Forward Delete」Patch。按住 Shift 再按退格鍵，就能刪除游標右邊的字，就像電腦鍵盤上的 Delete 鍵。

## [4.4.0-dev.2](https://github.com/jasonwu1994/Gboard-patches/compare/v4.4.0-dev.1...v4.4.0-dev.2) (2026-11-14)

### ✨ New Features

* **Gboard:** add support for custom package names in Package Rename.

### ✨ 新功能

* **Gboard:** Package Rename 新增自訂套件名稱功能。

## [4.4.0-dev.1](https://github.com/jasonwu1994/Gboard-patches/compare/v4.3.0...v4.4.0-dev.1) (2026-11-12)

### ✨ New Features

* **Gboard:** switch icon sizing in the G logo patch from dp to percentages. Your icons can now get biiiiiig!

### ✨ 新功能

* **Gboard:** G logo patch：圖示大小從 dp 改為百分比調整，現在你的圖示可以變得超級大！

## [4.3.0](https://github.com/jasonwu1994/Gboard-patches/compare/v4.2.0...v4.3.0) (2026-11-12)

### ✨ New Features

* **Gboard:** add an FAQ section to the Frosted Glass page, with links for when the effect isn't working and for flickering on Pixel phones.
* **Gboard:** change the defaults of two settings: English Up-Flick Uppercase is now off and the Access Points menu style is now on. Settings you have already saved are kept.

### 🐛 Bug Fixes

* **Gboard:** fix the keyboard closing by itself with Frosted Glass enabled ("Software rendering doesn't support drawRenderNode"). If blur fails to draw, the keyboard now falls back to its theme.
* **Gboard:** make "Extend to navigation bar" work on Android 15 and below. The navigation bar follows the keyboard's transparency, without blur.
* **Gboard:** make "Extend to navigation bar" work with narrower docked keyboards, such as one-handed mode.

### ✨ 新功能

* **Gboard:** 在「磨砂玻璃」頁面新增 FAQ 區塊，提供「為什麼磨砂玻璃沒有效果？」和「為什麼 Pixel 手機輸入文字時會閃爍？」的說明連結。
* **Gboard:** 調整兩項設定的預設值：「英文鍵盤上滑大小寫」改為關閉，「Access Points 選單樣式」改為開啟。已儲存的設定不受影響。

### 🐛 修復

* **Gboard:** 修復啟用磨砂玻璃後鍵盤自行關閉的問題（`Software rendering doesn't support drawRenderNode`）。模糊效果繪製失敗時，鍵盤會改回使用主題背景。
* **Gboard:** 修復「延伸到導覽列」在 Android 15 以下沒有效果的問題。導覽列會跟隨鍵盤的透明度，但沒有模糊效果。
* **Gboard:** 修復「延伸到導覽列」在單手模式等較窄的固定式鍵盤上沒有效果的問題。

## [4.3.0-dev.1](https://github.com/jasonwu1994/Gboard-patches/compare/v4.2.0...v4.3.0-dev.1) (2026-11-06)

### ✨ New Features

* **Gboard:** add an FAQ section to the Frosted Glass page, with links for when the effect isn't working and for flickering on Pixel phones.
* **Gboard:** change the defaults of two settings: English Up-Flick Uppercase is now off and the Access Points menu style is now on. Settings you have already saved are kept.

### 🐛 Bug Fixes

* **Gboard:** fix the keyboard closing by itself with Frosted Glass enabled ("Software rendering doesn't support drawRenderNode"). If blur fails to draw, the keyboard now falls back to its theme.
* **Gboard:** make "Extend to navigation bar" work on Android 15 and below. The navigation bar follows the keyboard's transparency, without blur.
* **Gboard:** make "Extend to navigation bar" work with narrower docked keyboards, such as one-handed mode.

### ✨ 新功能

* **Gboard:** 在「磨砂玻璃」頁面新增 FAQ 區塊，提供「為什麼磨砂玻璃沒有效果？」和「為什麼 Pixel 手機輸入文字時會閃爍？」的說明連結。
* **Gboard:** 調整兩項設定的預設值：「英文鍵盤上滑大小寫」改為關閉，「Access Points 選單樣式」改為開啟。已儲存的設定不受影響。

### 🐛 修復

* **Gboard:** 修復啟用磨砂玻璃後鍵盤自行關閉的問題（`Software rendering doesn't support drawRenderNode`）。模糊效果繪製失敗時，鍵盤會改回使用主題背景。
* **Gboard:** 修復「延伸到導覽列」在 Android 15 以下沒有效果的問題。導覽列會跟隨鍵盤的透明度，但沒有模糊效果。
* **Gboard:** 修復「延伸到導覽列」在單手模式等較窄的固定式鍵盤上沒有效果的問題。

## [4.2.0](https://github.com/jasonwu1994/Gboard-patches/compare/v4.1.1...v4.2.0) (2026-11-03)

### ✨ New Features

* **Gboard:** add an option to automatically select all text before copying or cutting when nothing is selected, available through the toolbar, long-press shortcuts, and globe-key drag gestures.
* **Gboard:** update morphe-patcher to **v2.1.0**.
* **Gboard:** add a search button to the Patches settings page to quickly find settings.
* **Gboard:** extend the G Logo on Spacebar patch with custom image support, a full-color Google G icon, and adjustable icon sizes.

### 🐛 Bug Fixes

* **Gboard:** fix paste shortcuts from the toolbar, long-press actions, and globe-key drag gestures in terminal input fields such as Termux.

### ✨ 新功能

* **Gboard:** 新增「未選取文字時自動全選」選項，支援透過工具列、長按及地球鍵拖曳快捷操作，全選並複製或剪下文字。
* **Gboard:** 將 morphe-patcher 更新至 **v2.1.0**。
* **Gboard:** 在 Patches 設定頁面新增搜尋按鈕，方便快速尋找設定項目。
* **Gboard:** 「G Logo on Spacebar」Patch 新增自訂圖片與「Google G（全彩）」圖示，並支援自訂圖示大小。

### 🐛 修復

* **Gboard:** 修復工具列、長按及地球鍵拖曳快捷貼上在 Termux 等終端機輸入介面中無法正常運作的問題。

## [4.2.0-dev.5](https://github.com/jasonwu1994/Gboard-patches/compare/v4.2.0-dev.4...v4.2.0-dev.5) (2026-11-03)

### ✨ New Features

* **Gboard:** extend the G Logo on Spacebar patch with custom image support, a full-color Google G icon, and adjustable icon sizes.

### ✨ 新功能

* **Gboard:** 「G Logo on Spacebar」Patch 新增自訂圖片與「Google G（全彩）」圖示，並支援自訂圖示大小。

## [4.2.0-dev.4](https://github.com/jasonwu1994/Gboard-patches/compare/v4.2.0-dev.2...v4.2.0-dev.4) (2026-11-02)

### ✨ New Features

* **Gboard:** update morphe-patcher to **v2.1.0**.
* **Gboard:** add a search button to the Patches settings page to quickly find settings.

### ✨ 新功能

* **Gboard:** 將 morphe-patcher 更新至 **v2.1.0**。
* **Gboard:** 在 Patches 設定頁面新增搜尋按鈕，方便快速尋找設定項目。

## [4.2.0-dev.2](https://github.com/jasonwu1994/Gboard-patches/compare/v4.1.1...v4.2.0-dev.2) (2026-10-31)

### ✨ New Features

* **Gboard:** add an option to automatically select all text before copying or cutting when nothing is selected, available through the toolbar, long-press shortcuts, and globe-key drag gestures.

### 🐛 Bug Fixes

* **Gboard:** fix paste shortcuts from the toolbar, long-press actions, and globe-key drag gestures in terminal input fields such as Termux.

### ✨ 新功能

* **Gboard:** 新增「未選取文字時自動全選」選項，支援透過工具列、長按及地球鍵拖曳快捷操作，全選並複製或剪下文字。

### 🐛 修復

* **Gboard:** 修復工具列、長按及地球鍵拖曳快捷貼上在 Termux 等終端機輸入介面中無法正常運作的問題。

## [4.1.1](https://github.com/jasonwu1994/Gboard-patches/compare/v4.1.0...v4.1.1) (2026-10-31)

### 🐛 Bug Fixes

* **Gboard:** fix a crash when opening the keyboard on Android 13 and earlier.
* **Gboard:** fix Android stopping Web Clipboard after 6 hours and a crash when restarting the service.

### 🐛 修復

* **Gboard:** 修復在 Android 13 及更早版本上開啟鍵盤時閃退的問題。
* **Gboard:** 修復 Web Clipboard 執行 6 小時後被 Android 停止，以及重新啟動服務時閃退的問題。

## [4.1.1-dev.1](https://github.com/jasonwu1994/Gboard-patches/compare/v4.1.0...v4.1.1-dev.1) (2026-10-31)

### 🐛 Bug Fixes

* **Gboard:** fix a crash when opening the keyboard on Android 13 and earlier.
* **Gboard:** fix Android stopping Web Clipboard after 6 hours and a crash when restarting the service.

### 🐛 修復

* **Gboard:** 修復在 Android 13 及更早版本上開啟鍵盤時閃退的問題。
* **Gboard:** 修復 Web Clipboard 執行 6 小時後被 Android 停止，以及重新啟動服務時閃退的問題。

## [4.1.0](https://github.com/jasonwu1994/Gboard-patches/compare/v4.0.0...v4.1.0) (2026-10-30)

### ✨ New Features

* **Gboard:** add the Dictionaries & Predictions patch to customize resource versions for dictionaries, text predictions, and input correction models, greatly improving the typing experience.
* **Gboard:** add Key Opacity to Frosted Glass, allowing keys to follow the theme or use a custom percentage independently of background opacity.
* **Gboard:** add Extend to Navigation Bar to Frosted Glass, extending the blur effect into the bottom navigation area for a seamless appearance and automatically adjusting navigation button colors.
* **Gboard:** add the Keypress Vibration Intensity Control patch to control keypress vibration strength instead of duration.

### 🐛 Bug Fixes

* **Gboard:** fix the lingering colored light bar and missing word suggestions after official Rambler voice input ends.
* **Gboard:** fix duplicate countdown updates and card recycling issues when clipboard items are hidden or kept permanently, and reduce unnecessary settings reads to lower resource usage.
* **Gboard:** fix the Split Keyboard patch so the split state is preserved after closing and reopening the keyboard.
* **Gboard:** fix an issue that prevented the Developer options page from opening.
* **Gboard:** reduce excessive power consumption in Frosted Glass by eliminating redundant calculations during drawing and layout updates.
* **Gboard:** fix background color blocks remaining after tapping suggestions when custom key opacity is enabled.

### ✨ 新功能

* **Gboard:** 新增Dictionaries & Predictions Patch，可自訂字典、文字預測與輸入修正的模型資源版本，將大幅提升輸入體驗。
* **Gboard:** 磨砂玻璃新增「按鍵透明度」設定，可跟隨主題或自訂百分比，並與背景透明度分開調整。
* **Gboard:** 磨砂玻璃新增「延伸到導覽列」設定，將模糊效果延伸至底部導覽區，讓鍵盤與導覽列融為一體，並自動調整導覽按鈕的顏色。
* **Gboard:** 新增 Keypress Vibration Intensity Control Patch，將按鍵震動從持續時間控制改為力度控制。

### 🐛 修復

* **Gboard:** 修復官方 Rambler 語音輸入結束後，彩色光帶殘留及候選字詞消失的問題。
* **Gboard:** 修復剪貼簿隱藏與永久保留時的重複倒數更新及卡片回收問題，並減少不必要的設定讀取，降低額外資源消耗。
* **Gboard:** 修復「分離式鍵盤」(split keyboard) Patch 在關閉並重新開啟鍵盤後，無法保留分離狀態的問題。
* **Gboard:** 修復無法開啟「開發人員選項」（Developer options）頁面的問題。
* **Gboard:** 修復磨砂玻璃耗電偏高的問題，移除繪製與重新排版時的重複運算，降低資源消耗。
* **Gboard:** 修復啟用自訂按鍵透明度時，點選候選詞後背景色塊仍然殘留的問題。

## [4.1.0-dev.4](https://github.com/jasonwu1994/Gboard-patches/compare/v4.1.0-dev.3...v4.1.0-dev.4) (2026-10-30)

### ✨ New Features

* **Gboard:** add the Keypress Vibration Intensity Control patch to control keypress vibration strength instead of duration.

### 🐛 Bug Fixes

* **Gboard:** fix background color blocks remaining after tapping suggestions when custom key opacity is enabled.

### ✨ 新功能

* **Gboard:** 新增 Keypress Vibration Intensity Control Patch，將按鍵震動從持續時間控制改為力度控制。

### 🐛 修復

* **Gboard:** 修復啟用自訂按鍵透明度時，點選候選詞後背景色塊仍然殘留的問題。

## [4.1.0-dev.3](https://github.com/jasonwu1994/Gboard-patches/compare/v4.1.0-dev.2...v4.1.0-dev.3) (2026-10-30)

### ✨ New Features

* **Gboard:** add Key Opacity to Frosted Glass, allowing keys to follow the theme or use a custom percentage independently of background opacity.
* **Gboard:** add Extend to Navigation Bar to Frosted Glass, extending the blur effect into the bottom navigation area for a seamless appearance and automatically adjusting navigation button colors.

### 🐛 Bug Fixes

* **Gboard:** reduce excessive power consumption in Frosted Glass by eliminating redundant calculations during drawing and layout updates.

### ✨ 新功能

* **Gboard:** 磨砂玻璃新增「按鍵透明度」設定，可跟隨主題或自訂百分比，並與背景透明度分開調整。
* **Gboard:** 磨砂玻璃新增「延伸到導覽列」設定，將模糊效果延伸至底部導覽區，讓鍵盤與導覽列融為一體，並自動調整導覽按鈕的顏色。

### 🐛 修復

* **Gboard:** 修復磨砂玻璃耗電偏高的問題，移除繪製與重新排版時的重複運算，降低資源消耗。

## [4.1.0-dev.2](https://github.com/jasonwu1994/Gboard-patches/compare/v4.1.0-dev.1...v4.1.0-dev.2) (2026-10-28)

### 🐛 Bug Fixes

* **Gboard:** fix an issue that prevented the Developer options page from opening.

### 🐛 修復

* **Gboard:** 修復無法開啟「開發人員選項」（Developer options）頁面的問題。

## [4.1.0-dev.1](https://github.com/jasonwu1994/Gboard-patches/compare/v4.0.0...v4.1.0-dev.1) (2026-10-28)

### ✨ New Features

* **Gboard:** add the Dictionaries & Predictions patch to customize resource versions for dictionaries, text predictions, and input correction models, greatly improving the typing experience.

### 🐛 Bug Fixes

* **Gboard:** fix the lingering colored light bar and missing word suggestions after official Rambler voice input ends.
* **Gboard:** fix duplicate countdown updates and card recycling issues when clipboard items are hidden or kept permanently, and reduce unnecessary settings reads to lower resource usage.
* **Gboard:** fix the Split Keyboard patch so the split state is preserved after closing and reopening the keyboard.

### ✨ 新功能

* **Gboard:** 新增Dictionaries & Predictions Patch，可自訂字典、文字預測與輸入修正的模型資源版本，將大幅提升輸入體驗。

### 🐛 修復

* **Gboard:** 修復官方 Rambler 語音輸入結束後，彩色光帶殘留及候選字詞消失的問題。
* **Gboard:** 修復剪貼簿隱藏與永久保留時的重複倒數更新及卡片回收問題，並減少不必要的設定讀取，降低額外資源消耗。
* **Gboard:** 修復「分離式鍵盤」(split keyboard) Patch 在關閉並重新開啟鍵盤後，無法保留分離狀態的問題。

## [4.0.0](https://github.com/jasonwu1994/Gboard-patches/compare/v3.13.0...v4.0.0) (2026-10-26)

### 🐛 Bug Fixes

* **Gboard:** fix the occasionally blank shortcut toolbar when opening the keyboard with Rambler enabled.
* **Gboard:** remove the `Hyperspeed Typing Animation` patch because Gboard 18.5.3 no longer includes its core implementation.
* **Gboard:** fix runtime settings access before the first unlock after boot to prevent errors when swiping down to dismiss the keyboard.
* **Gboard:** fix the `Zhuyin Bottom Row Key Sizes` patch so bottom-row keys retain their configured sizes while typing on the Zhuyin keyboard.
* **Gboard:** eliminate brief white or dark background flashes when opening or switching keyboards with custom opacity enabled.
* **Gboard:** fix black borders around keyboard corners when adjusting custom opacity.

### 🚀 Updated App Support

* **Gboard:** update the supported Gboard version to `18.5.4.993608717-release-arm64-v8a`.

### 🐛 修復

* **Gboard:** 修復啟用 Rambler 時，開啟鍵盤後快捷工具列偶爾空白的問題。
* **Gboard:** 移除 `Hyperspeed Typing Animation` Patch，因 Gboard 18.5.3 已移除所需的核心實作。
* **Gboard:** 修復開機後首次解鎖前，向下滑動關閉鍵盤功能存取設定時可能發生的錯誤。
* **Gboard:** 修復「注音底排按鍵大小」Patch 在注音輸入時無法維持自訂按鍵大小的問題。
* **Gboard:** 修復啟用自訂透明度後，開啟或切換鍵盤時背景短暫閃白或閃黑的問題。
* **Gboard:** 修復調整自訂透明度時，鍵盤邊角出現黑邊的問題。

### 🚀 支援版本更新

* **Gboard:** 更新支援的 Gboard 版本至 `18.5.4.993608717-release-arm64-v8a`。

## [4.0.0-dev.5](https://github.com/jasonwu1994/Gboard-patches/compare/v4.0.0-dev.4...v4.0.0-dev.5) (2026-10-25)

### 🚀 Updated App Support

* **Gboard:** update the supported Gboard version to `18.5.4.993608717-release-arm64-v8a`.

### 🚀 支援版本更新

* **Gboard:** 更新支援的 Gboard 版本至 `18.5.4.993608717-release-arm64-v8a`。

## [4.0.0-dev.4](https://github.com/jasonwu1994/Gboard-patches/compare/v4.0.0-dev.3...v4.0.0-dev.4) (2026-10-24)

### 🐛 Bug Fixes

* **Gboard:** fix the occasionally blank shortcut toolbar when opening the keyboard with Rambler enabled.
* **Gboard:** remove the `Hyperspeed Typing Animation` patch because Gboard 18.5.3 no longer includes its core implementation.

### 🐛 修復

* **Gboard:** 修復啟用 Rambler 時，開啟鍵盤後快捷工具列偶爾空白的問題。
* **Gboard:** 移除 `Hyperspeed Typing Animation` Patch，因 Gboard 18.5.3 已移除所需的核心實作。

## [4.0.0-dev.3](https://github.com/jasonwu1994/Gboard-patches/compare/v4.0.0-dev.2...v4.0.0-dev.3) (2026-10-23)

### 🐛 Bug Fixes

* **Gboard:** fix runtime settings access before the first unlock after boot to prevent errors when swiping down to dismiss the keyboard.

### 🐛 修復

* **Gboard:** 修復開機後首次解鎖前，向下滑動關閉鍵盤功能存取設定時可能發生的錯誤。

## [4.0.0-dev.2](https://github.com/jasonwu1994/Gboard-patches/compare/v4.0.0-dev.1...v4.0.0-dev.2) (2026-10-23)

### 🐛 Bug Fixes

* **Gboard:** fix the `Zhuyin Bottom Row Key Sizes` patch so bottom-row keys retain their configured sizes while typing on the Zhuyin keyboard.

### 🐛 修復

* **Gboard:** 修復「注音底排按鍵大小」Patch 在注音輸入時無法維持自訂按鍵大小的問題。

## [4.0.0-dev.1](https://github.com/jasonwu1994/Gboard-patches/compare/v3.13.0...v4.0.0-dev.1) (2026-10-22)

### 🐛 Bug Fixes

* **Gboard:** eliminate brief white or dark background flashes when opening or switching keyboards with custom opacity enabled.
* **Gboard:** fix black borders around keyboard corners when adjusting custom opacity.

### 🚀 Updated App Support

* **Gboard:** update the supported Gboard version to `18.5.3.993608717-release-arm64-v8a`.

### 🐛 修復

* **Gboard:** 修復啟用自訂透明度後，開啟或切換鍵盤時背景短暫閃白或閃黑的問題。
* **Gboard:** 修復調整自訂透明度時，鍵盤邊角出現黑邊的問題。

### 🚀 支援版本更新

* **Gboard:** 更新支援的 Gboard 版本至 `18.5.3.993608717-release-arm64-v8a`。

## [3.13.0](https://github.com/jasonwu1994/Gboard-patches/compare/v3.12.0...v3.13.0) (2026-10-15)

### ✨ New Features

* **Gboard:** add the `Swipe Down to Dismiss Keyboard` patch, allowing you to dismiss the keyboard by swiping down from the suggestion strip or toolbar.

### 🐛 Bug Fixes

* **Gboard:** fix an issue where the `Frosted Glass` patch could cause the keyboard to crash when entering the password upon device startup (Direct Boot).
* **Gboard:** fix the `Swipe Down to Dismiss Keyboard` patch to prevent accidental dismissal during toolbar icon sorting and candidate drag-to-delete.

### ✨ 新功能

* **Gboard:** 新增 `Swipe Down to Dismiss Keyboard` Patch，支援從建議列或工具列向下滑動以關閉鍵盤。

### 🐛 修復

* **Gboard:** 修復 `Frosted Glass` Patch 在裝置開機輸入密碼時（Direct Boot）可能導致鍵盤崩潰的問題。
* **Gboard:** 修復 `Swipe Down to Dismiss Keyboard` Patch，避免在排序工具列圖示及拖曳候選字刪除時誤觸關閉鍵盤。

## [3.13.0-dev.2](https://github.com/jasonwu1994/Gboard-patches/compare/v3.13.0-dev.1...v3.13.0-dev.2) (2026-10-14)

### 🐛 Bug Fixes

* **Gboard:** fix the `Swipe Down to Dismiss Keyboard` patch to prevent accidental dismissal during toolbar icon sorting and candidate drag-to-delete.

### 🐛 修復

* **Gboard:** 修復 `Swipe Down to Dismiss Keyboard` Patch，避免在排序工具列圖示及拖曳候選字刪除時誤觸關閉鍵盤。

## [3.13.0-dev.1](https://github.com/jasonwu1994/Gboard-patches/compare/v3.12.1-dev.1...v3.13.0-dev.1) (2026-10-14)

### ✨ New Features

* **Gboard:** add the `Swipe Down to Dismiss Keyboard` patch, allowing you to dismiss the keyboard by swiping down from the suggestion strip or toolbar.

### ✨ 新功能

* **Gboard:** 新增 `Swipe Down to Dismiss Keyboard` Patch，支援從建議列或工具列向下滑動以關閉鍵盤。

## [3.12.1-dev.1](https://github.com/jasonwu1994/Gboard-patches/compare/v3.12.0...v3.12.1-dev.1) (2026-10-13)

### 🐛 Bug Fixes

* **Gboard:** fix an issue where the `Frosted Glass` patch could cause the keyboard to crash when entering the password upon device startup (Direct Boot).

### 🐛 修復

* **Gboard:** 修復 `Frosted Glass` Patch 在裝置開機輸入密碼時（Direct Boot）可能導致鍵盤崩潰的問題。

## [3.12.0](https://github.com/jasonwu1994/Gboard-patches/compare/v3.11.0...v3.12.0) (2026-10-04)

### ✨ New Features

* **Gboard:** add the `Frosted Glass` patch, bringing real-time background blur and customizable theme transparency to the keyboard. 👀

### ✨ 新功能

* **Gboard:** 新增 `Frosted Glass` Patch，為鍵盤加入即時背景模糊效果，並支援自訂主題透明度。👀

## [3.12.0-dev.5](https://github.com/jasonwu1994/Gboard-patches/compare/v3.11.0...v3.12.0-dev.5) (2026-09-26)

### ✨ New Features

* **Gboard:** add the `Frosted Glass` patch, bringing real-time background blur and customizable theme transparency to the keyboard. 👀

### ✨ 新功能

* **Gboard:** 新增 `Frosted Glass` Patch，為鍵盤加入即時背景模糊效果，並支援自訂主題透明度。👀

## [3.11.0](https://github.com/jasonwu1994/Gboard-patches/compare/v3.10.0...v3.11.0) (2026-09-22)

### ✨ New Features

* **Gboard:** add the `Toolbar Editing Buttons` patch, which adds Select all, Copy, Cut, and Paste actions to the toolbar menu.
* **Gboard:** add the `Custom Theme` patch, supporting custom ZIP theme imports and a selection of beautiful themes from Rboard's official repository.

### 🐛 Bug Fixes

* **Gboard:** fix an issue where `Custom Symbols` history entries were incorrectly saved to `Emoticon` history.

### ✨ 新功能

* **Gboard:** 新增 `Toolbar Editing Buttons` Patch，將「全選」、「複製」、「剪下」與「貼上」操作加入工具列選單。
* **Gboard:** 新增 `Custom Theme` Patch，支援匯入自訂 ZIP 主題，也能從 Rboard 官方儲存庫匯入精美主題。

### 🐛 修復

* **Gboard:** 修復 `Custom Symbols` 歷史記錄誤寫入 `Emoticon` 歷史記錄的問題。

## [3.11.0-dev.3](https://github.com/jasonwu1994/Gboard-patches/compare/v3.11.0-dev.2...v3.11.0-dev.3) (2026-09-20)

### ✨ New Features

* **Gboard:** add the `Toolbar Editing Buttons` patch, which adds Select all, Copy, Cut, and Paste actions to the toolbar menu.

### ✨ 新功能

* **Gboard:** 新增 `Toolbar Editing Buttons` Patch，將「全選」、「複製」、「剪下」與「貼上」操作加入工具列選單。

## [3.11.0-dev.2](https://github.com/jasonwu1994/Gboard-patches/compare/v3.10.0...v3.11.0-dev.2) (2026-09-18)

### ✨ New Features

* **Gboard:** add the `Custom Theme` patch, supporting custom ZIP theme imports and a selection of beautiful themes from Rboard's official repository.

### 🐛 Bug Fixes

* **Gboard:** fix an issue where `Custom Symbols` history entries were incorrectly saved to `Emoticon` history.

### ✨ 新功能

* **Gboard:** 新增 `Custom Theme` Patch，支援匯入自訂 ZIP 主題，也能從 Rboard 官方儲存庫匯入精美主題。

### 🐛 修復

* **Gboard:** 修復 `Custom Symbols` 歷史記錄誤寫入 `Emoticon` 歷史記錄的問題。

## [3.10.0](https://github.com/jasonwu1994/Gboard-patches/compare/v3.9.0...v3.10.0) (2026-09-02)

### ✨ New Features

* **Gboard:** add the `Backup & Restore` patch for exporting and restoring all patch settings, and for backing up, comparing, and restoring Gboard's PB/XML flag stores.

### ✨ 新功能

* **Gboard:** 新增 `Backup & Restore` Patch，可匯出與還原所有 Patch 設定，並支援備份、比較及還原 Gboard 的 PB/XML flag store。

## [3.10.0-dev.3](https://github.com/jasonwu1994/Gboard-patches/compare/v3.9.0...v3.10.0-dev.3) (2026-09-01)

### ✨ New Features

* **Gboard:** add the `Backup & Restore` patch for exporting and restoring all patch settings, and for backing up, comparing, and restoring Gboard's PB/XML flag stores.

### ✨ 新功能

* **Gboard:** 新增 `Backup & Restore` Patch，可匯出與還原所有 Patch 設定，並支援備份、比較及還原 Gboard 的 PB/XML flag store。

## [3.9.0](https://github.com/jasonwu1994/Gboard-patches/compare/v3.8.0...v3.9.0) (2026-09-01)

### ✨ New Features

* **Gboard:** add the `Simple Calculator` patch. Enter an expression directly to display both the expression and its result in Gboard's suggestion strip.

### ✨ 新功能

* **Gboard:** 新增 `Simple Calculator` Patch；直接輸入算式，即可在 Gboard 推薦列顯示算式與計算結果。

## [3.9.0-dev.1](https://github.com/jasonwu1994/Gboard-patches/compare/v3.8.0...v3.9.0-dev.1) (2026-09-01)

### ✨ New Features

* **Gboard:** add the `Simple Calculator` patch. Enter an expression directly to display both the expression and its result in Gboard's suggestion strip.

### ✨ 新功能

* **Gboard:** 新增 `Simple Calculator` Patch；直接輸入算式，即可在 Gboard 推薦列顯示算式與計算結果。

## [3.8.0](https://github.com/jasonwu1994/Gboard-patches/compare/v3.7.0...v3.8.0) (2026-08-31)

### ✨ New Features

* **Gboard:** add the `FTP Server` patch, providing a LAN FTP server for browsing and transferring files with resume support. Why would a keyboard app need an FTP server? You're right—it doesn't, but I do 😂

### 🐛 Bug Fixes

* **Gboard:** fix an issue in the `Long-Press Editing Shortcuts` patch that could occasionally enter unintended text when switching languages.

### ✨ 新功能

* **Gboard:** 新增 `FTP Server` Patch，提供區域網路 FTP 伺服器，支援檔案瀏覽、傳輸與續傳。為什麼鍵盤 App 會需要 FTP 伺服器？沒錯，鍵盤不需要，但我需要 😂

### 🐛 修復

* **Gboard:** 修復 `Long-Press Editing Shortcuts` Patch 在某些情況下切換語言時會意外輸入文字的問題。

## [3.8.0-dev.3](https://github.com/jasonwu1994/Gboard-patches/compare/v3.7.0...v3.8.0-dev.3) (2026-08-31)

### ✨ New Features

* **Gboard:** add the `FTP Server` patch, providing a LAN FTP server for browsing and transferring files with resume support. Why would a keyboard app need an FTP server? You're right—it doesn't, but I do 😂

### 🐛 Bug Fixes

* **Gboard:** fix an issue in the `Long-Press Editing Shortcuts` patch that could occasionally enter unintended text when switching languages.

### ✨ 新功能

* **Gboard:** 新增 `FTP Server` Patch，提供區域網路 FTP 伺服器，支援檔案瀏覽、傳輸與續傳。為什麼鍵盤 App 會需要 FTP 伺服器？沒錯，鍵盤不需要，但我需要 😂

### 🐛 修復

* **Gboard:** 修復 `Long-Press Editing Shortcuts` Patch 在某些情況下切換語言時會意外輸入文字的問題。

## [3.7.0](https://github.com/jasonwu1994/Gboard-patches/compare/v3.6.0...v3.7.0) (2026-08-30)

### ✨ New Features

* **Gboard:** expand the `Long-Press Editing Shortcuts` patch to support additional keyboard layouts.

* **Gboard:** expand the `Long-Press Editing Shortcuts` patch with globe-key drag shortcuts. Press and hold the globe key, then drag to the corresponding letter to trigger an editing action—for example, drag to `C` to copy.

### 🐛 Bug Fixes

* **Gboard:** fix the `Long-Press Editing Shortcuts` patch so `Copy` and `Cut` do nothing when the target text is empty, preventing empty copy or cut operations.

### ✨ 新功能

* **Gboard:** 擴充 `Long-Press Editing Shortcuts` Patch，現在支援更多鍵盤配置。

* **Gboard:** 擴充 `Long-Press Editing Shortcuts` Patch，新增地球鍵拖曳快捷操作；按住地球鍵後拖曳至對應字母，即可執行編輯操作，例如拖曳至 `C` 即可複製。

### 🐛 修復

* **Gboard:** 修復 `Long-Press Editing Shortcuts` Patch：當要複製或剪下的文字為空字串時，不再執行 `Copy` 或 `Cut`，避免空內容的複製／剪下操作。

## [3.7.0-dev.2](https://github.com/jasonwu1994/Gboard-patches/compare/v3.7.0-dev.1...v3.7.0-dev.2) (2026-08-30)

### ✨ New Features

* **Gboard:** expand the `Long-Press Editing Shortcuts` patch to support additional keyboard layouts.

### ✨ 新功能

* **Gboard:** 擴充 `Long-Press Editing Shortcuts` Patch，現在支援更多鍵盤配置。

## [3.7.0-dev.1](https://github.com/jasonwu1994/Gboard-patches/compare/v3.6.0...v3.7.0-dev.1) (2026-08-28)

### ✨ New Features

* **Gboard:** expand the `Long-Press Editing Shortcuts` patch with globe-key drag shortcuts. Press and hold the globe key, then drag to the corresponding letter to trigger an editing action—for example, drag to `C` to copy.

### 🐛 Bug Fixes

* **Gboard:** fix the `Long-Press Editing Shortcuts` patch so `Copy` and `Cut` do nothing when the target text is empty, preventing empty copy or cut operations.

### ✨ 新功能

* **Gboard:** 擴充 `Long-Press Editing Shortcuts` Patch，新增地球鍵拖曳快捷操作；按住地球鍵後拖曳至對應字母，即可執行編輯操作，例如拖曳至 `C` 即可複製。

### 🐛 修復

* **Gboard:** 修復 `Long-Press Editing Shortcuts` Patch：當要複製或剪下的文字為空字串時，不再執行 `Copy` 或 `Cut`，避免空內容的複製／剪下操作。

## [3.6.0](https://github.com/jasonwu1994/Gboard-patches/compare/v3.5.0...v3.6.0) (2026-08-27)

### ✨ New Features

* **Gboard:** add the `Floating Web Search` patch, which opens a floating web page directly from Gboard so you can quickly search for the information you need.

### ✨ 新功能

* **Gboard:** 新增 `Floating Web Search` Patch，可直接從 Gboard 開啟懸浮網頁，快速搜尋需要的資訊。

## [3.6.0-dev.1](https://github.com/jasonwu1994/Gboard-patches/compare/v3.5.0...v3.6.0-dev.1) (2026-08-26)

### ✨ New Features

* **Gboard:** add the `Floating Web Search` patch, which opens a floating web page directly from Gboard so you can quickly search for the information you need.

### ✨ 新功能

* **Gboard:** 新增 `Floating Web Search` Patch，可直接從 Gboard 開啟懸浮網頁，快速搜尋需要的資訊。

## [3.5.0](https://github.com/jasonwu1994/Gboard-patches/compare/v3.4.0...v3.5.0) (2026-08-26)

### ✨ New Features

* **Gboard:** add the `Top Toolbar Item Count` patch, which lets you customize how many items appear in the Gboard top toolbar.

### ✨ 新功能

* **Gboard:** 新增 `Top Toolbar Item Count` Patch，可自訂 Gboard 頂端工具列項目數量。

## [3.5.0-dev.1](https://github.com/jasonwu1994/Gboard-patches/compare/v3.4.0...v3.5.0-dev.1) (2026-08-25)

### ✨ New Features

* **Gboard:** add the `Top Toolbar Item Count` patch, which lets you customize how many items appear in the Gboard top toolbar.

### ✨ 新功能

* **Gboard:** 新增 `Top Toolbar Item Count` Patch，可自訂 Gboard 頂端工具列項目數量。

## [3.4.0](https://github.com/jasonwu1994/Gboard-patches/compare/v3.3.0...v3.4.0) (2026-08-25)

### ✨ New Features

* **Gboard:** add the `Rounded Keyboard Panel` patch, which lets you choose which corners of the keyboard panel are rounded and configure the top and bottom corner radii independently.

### ✨ 新功能

* **Gboard:** 新增 `Rounded Keyboard Panel` Patch，可自訂鍵盤面板哪些角落呈現圓角，並可分別設定上方與下方半徑。

## [3.4.0-dev.1](https://github.com/jasonwu1994/Gboard-patches/compare/v3.3.0...v3.4.0-dev.1) (2026-08-25)

### ✨ New Features

* **Gboard:** add the `Rounded Keyboard Panel` patch, which lets you choose which corners of the keyboard panel are rounded and configure the top and bottom corner radii independently.

### ✨ 新功能

* **Gboard:** 新增 `Rounded Keyboard Panel` Patch，可自訂鍵盤面板哪些角落呈現圓角，並可分別設定上方與下方半徑。

## [3.3.0](https://github.com/jasonwu1994/Gboard-patches/compare/v3.2.0...v3.3.0) (2026-08-25)

### ✨ New Features

* **Gboard:** add a restart button to the top-right corner of the `Patches` page.<br>
  🤡 Previously, applying changes required long-pressing the app icon → opening App info → tapping Force stop → returning to the Home screen → opening Gboard → selecting Gboard as the keyboard.<br>
  😎 Now, one tap quickly restarts Gboard, applies your changes, and automatically returns you to the `Patches` page—greatly improving the experience.

### ✨ 新功能

* **Gboard:** 在 `Patches` 頁面右上角新增重新啟動按鈕。<br>
  🤡 過去要讓修改生效，必須長按 App 圖示 → 進入系統 App 資訊 → 點選強制停止 → 回到桌面開啟 Gboard → 選擇 Gboard 為鍵盤，才能看到修改效果。<br>
  😎 現在只需點一下，就能快速重新啟動 Gboard、讓修改生效，並在重啟後自動回到 `Patches` 頁面，大幅提升使用體驗。

## [3.3.0-dev.1](https://github.com/jasonwu1994/Gboard-patches/compare/v3.2.0...v3.3.0-dev.1) (2026-08-24)

### ✨ New Features

* **Gboard:** add a restart button to the top-right corner of the `Patches` page.<br>
  🤡 Previously, applying changes required long-pressing the app icon → opening App info → tapping Force stop → returning to the Home screen → opening Gboard → selecting Gboard as the keyboard.<br>
  😎 Now, one tap quickly restarts Gboard, applies your changes, and automatically returns you to the `Patches` page—greatly improving the experience.

### ✨ 新功能

* **Gboard:** 在 `Patches` 頁面右上角新增重新啟動按鈕。<br>
  🤡 過去要讓修改生效，必須長按 App 圖示 → 進入系統 App 資訊 → 點選強制停止 → 回到桌面開啟 Gboard → 選擇 Gboard 為鍵盤，才能看到修改效果。<br>
  😎 現在只需點一下，就能快速重新啟動 Gboard、讓修改生效，並在重啟後自動回到 `Patches` 頁面，大幅提升使用體驗。

## [3.2.0](https://github.com/jasonwu1994/Gboard-patches/compare/v3.1.0...v3.2.0) (2026-08-24)

### ✨ New Features

* **Gboard:** add the `Package Rename` patch, which lets you customize the app name. It defaults to `GboardWu` 😂 so you can distinguish it from the official `Gboard` when switching keyboards, and you can change it to any name you prefer.

### ✨ 新功能

* **Gboard:** 新增 `Package Rename` Patch，可自訂 App 名稱；預設為 `GboardWu` 😂，方便在切換鍵盤時與官方 `Gboard` 名稱區分，也可自行改成任何想要的名稱。

## [3.2.0-dev.1](https://github.com/jasonwu1994/Gboard-patches/compare/v3.1.0...v3.2.0-dev.1) (2026-08-23)

### ✨ New Features

* **Gboard:** add the `Package Rename` patch, which lets you customize the app name. It defaults to `GboardWu` 😂 so you can distinguish it from the official `Gboard` when switching keyboards, and you can change it to any name you prefer.

### ✨ 新功能

* **Gboard:** 新增 `Package Rename` Patch，可自訂 App 名稱；預設為 `GboardWu` 😂，方便在切換鍵盤時與官方 `Gboard` 名稱區分，也可自行改成任何想要的名稱。

## [3.1.0](https://github.com/jasonwu1994/Gboard-patches/compare/v3.0.0...v3.1.0) (2026-08-23)

### ✨ New Features

* **Gboard:** add the `Quick Insert` patch, which enables the Quick Insert panel and toolbar access point.
* **Gboard:** add the `Hyperspeed Typing Animation` patch, which shows an animation during sustained fast typing on all keyboards.
* **Gboard:** add the `Close Proactive Suggestions` patch, which adds a dismiss button to the proactive suggestions bar.

### 🐛 Bug Fixes

* **Gboard:** harden QuickJS native library loading for Android 17.

### ✨ 新功能

* **Gboard:** 新增 `Quick Insert` Patch，啟用 Quick Insert 面板與工具列入口。
* **Gboard:** 新增 `Hyperspeed Typing Animation` Patch，在所有鍵盤持續快速輸入時顯示動畫。
* **Gboard:** 新增 `Close Proactive Suggestions` Patch，在主動建議列顯示關閉按鈕。

### 🐛 修復

* **Gboard:** 強化 Android 17 的 QuickJS 原生程式庫載入相容性。

## [3.1.0-dev.1](https://github.com/jasonwu1994/Gboard-patches/compare/v3.0.0...v3.1.0-dev.1) (2026-08-23)

### ✨ New Features

* **Gboard:** add the `Quick Insert` patch, which enables the Quick Insert panel and toolbar access point.
* **Gboard:** add the `Hyperspeed Typing Animation` patch, which shows an animation during sustained fast typing on all keyboards.
* **Gboard:** add the `Close Proactive Suggestions` patch, which adds a dismiss button to the proactive suggestions bar.

### 🐛 Bug Fixes

* **Gboard:** harden QuickJS native library loading for Android 17.

### ✨ 新功能

* **Gboard:** 新增 `Quick Insert` Patch，啟用 Quick Insert 面板與工具列入口。
* **Gboard:** 新增 `Hyperspeed Typing Animation` Patch，在所有鍵盤持續快速輸入時顯示動畫。
* **Gboard:** 新增 `Close Proactive Suggestions` Patch，在主動建議列顯示關閉按鈕。

### 🐛 修復

* **Gboard:** 強化 Android 17 的 QuickJS 原生程式庫載入相容性。

## [3.0.0](https://github.com/jasonwu1994/Gboard-patches/compare/v2.11.0...v3.0.0) (2026-08-22)

### ✨ New Features

* **Gboard:** update the supported Gboard version to `18.0.3.954559732-release-arm64-v8a`.

### ✨ 新功能

* **Gboard:** 更新支援的 Gboard 版本至 `18.0.3.954559732-release-arm64-v8a`。

## [3.0.0-dev.1](https://github.com/jasonwu1994/Gboard-patches/compare/v2.11.0...v3.0.0-dev.1) (2026-08-22)

### ✨ New Features

* **Gboard:** update the supported Gboard version to `18.0.3.954559732-release-arm64-v8a`.

### ✨ 新功能

* **Gboard:** 更新支援的 Gboard 版本至 `18.0.3.954559732-release-arm64-v8a`。

## [2.11.0](https://github.com/jasonwu1994/Gboard-patches/compare/v2.10.0...v2.11.0) (2026-08-15)

### ✨ New Features

* **Gboard:** nothing was added.

### ✨ 新功能

* **Gboard:** 什麼都沒有添加。

## [2.11.0-dev.1](https://github.com/jasonwu1994/Gboard-patches/compare/v2.10.0...v2.11.0-dev.1) (2026-08-14)

### ✨ New Features

* **Gboard:** nothing was added.

### ✨ 新功能

* **Gboard:** 什麼都沒有添加。

## [2.10.0](https://github.com/jasonwu1994/Gboard-patches/compare/v2.9.0...v2.10.0) (2026-08-14)

### ✨ New Features

* **Gboard:** add the `G Logo on Spacebar` patch.

### ✨ 新功能

* **Gboard:** 新增 `G Logo on Spacebar` Patch。

## [2.10.0-dev.1](https://github.com/jasonwu1994/Gboard-patches/compare/v2.9.0...v2.10.0-dev.1) (2026-08-14)

### ✨ New Features

* **Gboard:** add the `G Logo on Spacebar` patch.

### ✨ 新功能

* **Gboard:** 新增 `G Logo on Spacebar` Patch。

## [2.9.0](https://github.com/jasonwu1994/Gboard-patches/compare/v2.8.0...v2.9.0) (2026-08-13)

### ✨ New Features

* **Gboard:** add the `Change emoji size` patch, which enables Gboard's emoji size setting.
* **Gboard:** add the `Enable cursor trackpad mode` patch, which enables long-press-spacebar trackpad and cursor lock modes.
* **Gboard:** add the `Access Points menu style` patch, which lets you switch between the new and legacy Access Points menu styles.
* **Gboard:** add the `Enable split keyboard` patch, with Access Point controls and an optional Auto split setting.
* **Gboard:** add the `Enable accessibility layout` patch, which exposes Gboard's accessibility layout setting.

### ✨ 新功能

* **Gboard:** 新增 `Change emoji size` Patch，啟用 Gboard 的表情符號大小設定。
* **Gboard:** 新增 `Enable cursor trackpad mode` Patch，啟用長按空白鍵觸控板與游標鎖定模式。
* **Gboard:** 新增 `Access Points menu style` Patch，可切換新版與舊版 Access Points 選單樣式。
* **Gboard:** 新增 `Enable split keyboard` Patch，提供 Access Point 控制與可選的自動分離設定。
* **Gboard:** 新增 `Enable accessibility layout` Patch，顯示 Gboard 的無障礙鍵盤配置設定。

## [2.9.0-dev.2](https://github.com/jasonwu1994/Gboard-patches/compare/v2.8.0...v2.9.0-dev.2) (2026-08-13)

### ✨ New Features

* **Gboard:** add the `Change emoji size` patch, which enables Gboard's emoji size setting.
* **Gboard:** add the `Enable cursor trackpad mode` patch, which enables long-press-spacebar trackpad and cursor lock modes.
* **Gboard:** add the `Access Points menu style` patch, which lets you switch between the new and legacy Access Points menu styles.
* **Gboard:** add the `Enable split keyboard` patch, with Access Point controls and an optional Auto split setting.
* **Gboard:** add the `Enable accessibility layout` patch, which exposes Gboard's accessibility layout setting.

### ✨ 新功能

* **Gboard:** 新增 `Change emoji size` Patch，啟用 Gboard 的表情符號大小設定。
* **Gboard:** 新增 `Enable cursor trackpad mode` Patch，啟用長按空白鍵觸控板與游標鎖定模式。
* **Gboard:** 新增 `Access Points menu style` Patch，可切換新版與舊版 Access Points 選單樣式。
* **Gboard:** 新增 `Enable split keyboard` Patch，提供 Access Point 控制與可選的自動分離設定。
* **Gboard:** 新增 `Enable accessibility layout` Patch，顯示 Gboard 的無障礙鍵盤配置設定。

## [2.8.0](https://github.com/jasonwu1994/Gboard-patches/compare/v2.7.0...v2.8.0) (2026-08-12)

### ✨ New Features

* **Gboard:** add the `Incognito Mode Toggle` patch, which adds an Incognito toggle to the Access Point toolbar and lets you configure clipboard and voice typing availability while Incognito mode is active.
* **Gboard:** refactor the `Patches` settings page with clearer feature categories and improved navigation and scroll-position handling.

### 🐛 Bug Fixes

* **Gboard:** disable the custom top row by default to reduce confusion after users repeatedly mistook the feature for a bug and reported it on Reddit.

### ✨ 新功能

* **Gboard:** 新增 `Incognito Mode Toggle` Patch，在 Access Point 工具列加入無痕模式切換按鈕，並可設定無痕模式啟用時是否允許使用剪貼簿與語音輸入。
* **Gboard:** 重構 `Patches` 設定頁，重新整理功能分類，並改善頁面導覽與捲動位置保留體驗。

### 🐛 修復

* **Gboard:** 因多位使用者誤將自訂頂部列視為 Bug 並在 Reddit 回報，現將此功能改為預設停用，以減少使用上的困惑。

## [2.8.0-dev.2](https://github.com/jasonwu1994/Gboard-patches/compare/v2.7.0...v2.8.0-dev.2) (2026-08-11)

### ✨ New Features

* **Gboard:** add the `Incognito Mode Toggle` patch, which adds an Incognito toggle to the Access Point toolbar and lets you configure clipboard and voice typing availability while Incognito mode is active.
* **Gboard:** refactor the `Patches` settings page with clearer feature categories and improved navigation and scroll-position handling.

### 🐛 Bug Fixes

* **Gboard:** disable the custom top row by default to reduce confusion after users repeatedly mistook the feature for a bug and reported it on Reddit.

### ✨ 新功能

* **Gboard:** 新增 `Incognito Mode Toggle` Patch，在 Access Point 工具列加入無痕模式切換按鈕，並可設定無痕模式啟用時是否允許使用剪貼簿與語音輸入。
* **Gboard:** 重構 `Patches` 設定頁，重新整理功能分類，並改善頁面導覽與捲動位置保留體驗。

### 🐛 修復

* **Gboard:** 因多位使用者誤將自訂頂部列視為 Bug 並在 Reddit 回報，現將此功能改為預設停用，以減少使用上的困惑。

## [2.7.0](https://github.com/jasonwu1994/Gboard-patches/compare/v2.6.0...v2.7.0) (2026-08-08)

### ✨ New Features

* **Gboard:** add the `OCR / Scan Text` patch with support for Latin, Chinese, Japanese, Korean, and Devanagari recognition backends.
* **Gboard:** add OCR model downloads through Google Play services for the official recognition models.

### 🐛 Bug Fixes

* **Gboard:** harden Web Clipboard loopback authentication.

### ✨ 新功能

* **Gboard:** 新增 `OCR / Scan Text` Patch，支援拉丁文、中文、日文、韓文與天城文辨識後端。
* **Gboard:** OCR 功能新增模型下載，透過 Google Play services 下載官方辨識模型。

### 🐛 修復

* **Gboard:** 強化 Web Clipboard 的 loopback 驗證機制。

## [2.7.0-dev.3](https://github.com/jasonwu1994/Gboard-patches/compare/v2.7.0-dev.2...v2.7.0-dev.3) (2026-08-08)

### 🐛 Bug Fixes

* **Gboard:** harden Web Clipboard loopback authentication.

### 🐛 修復

* **Gboard:** 強化 Web Clipboard 的 loopback 驗證機制。

## [2.7.0-dev.2](https://github.com/jasonwu1994/Gboard-patches/compare/v2.7.0-dev.1...v2.7.0-dev.2) (2026-08-08)

### ✨ New Features

* **Gboard:** add OCR model downloads through Google Play services for the official recognition models.

### ✨ 新功能

* **Gboard:** OCR 功能新增模型下載，透過 Google Play services 下載官方辨識模型。

## [2.7.0-dev.1](https://github.com/jasonwu1994/Gboard-patches/compare/v2.6.0...v2.7.0-dev.1) (2026-08-07)

### ✨ New Features

* **Gboard:** add the `OCR / Scan Text` patch with support for Latin, Chinese, Japanese, Korean, and Devanagari recognition backends.

### ✨ 新功能

* **Gboard:** 新增 `OCR / Scan Text` Patch，支援拉丁文、中文、日文、韓文與天城文辨識後端。

## [2.6.0](https://github.com/jasonwu1994/Gboard-patches/compare/v2.5.0...v2.6.0) (2026-08-06)

### ✨ New Features

* **Gboard:** add a `Show sensitive clipboard contents` option to reveal the original text of clipboard items marked as sensitive.

### ✨ 新功能

* **Gboard:** 新增「顯示敏感剪貼簿內容」選項，可顯示被標記為敏感的剪貼簿項目原文。

## [2.6.0-dev.1](https://github.com/jasonwu1994/Gboard-patches/compare/v2.5.0...v2.6.0-dev.1) (2026-08-06)

### ✨ New Features

* **Gboard:** add a `Show sensitive clipboard contents` option to reveal the original text of clipboard items marked as sensitive.

### ✨ 新功能

* **Gboard:** 新增「顯示敏感剪貼簿內容」選項，可顯示被標記為敏感的剪貼簿項目原文。

## [2.5.0](https://github.com/jasonwu1994/Gboard-patches/compare/v2.4.0...v2.5.0) (2026-08-03)

### ✨ New Features

* **Gboard:** add the `Clipboard Custom Character Limit` patch, allowing you to customize the maximum character count for each text clipboard item.
* **Gboard:** add an option to render only the first `1,000` characters on each clipboard card.

### ✨ 新功能

* **Gboard:** 新增 `Clipboard Custom Character Limit` Patch，可自訂每個文字剪貼簿項目的最大字元數。
* **Gboard:** 新增選項，可讓每張剪貼簿卡片僅渲染前 `1,000` 個字元。

## [2.5.0-dev.1](https://github.com/jasonwu1994/Gboard-patches/compare/v2.4.0...v2.5.0-dev.1) (2026-08-02)

### ✨ New Features

* **Gboard:** add the `Clipboard Custom Character Limit` patch, allowing you to customize the maximum character count for each text clipboard item.
* **Gboard:** add an option to render only the first `1,000` characters on each clipboard card.

### ✨ 新功能

* **Gboard:** 新增 `Clipboard Custom Character Limit` Patch，可自訂每個文字剪貼簿項目的最大字元數。
* **Gboard:** 新增選項，可讓每張剪貼簿卡片僅渲染前 `1,000` 個字元。

## [2.4.0](https://github.com/jasonwu1994/Gboard-patches/compare/v2.3.0...v2.4.0) (2026-07-31)

### ✨ New Features

* **Gboard:** add the `Advanced Voice Typing` patch. See `Patches > Keyboard > Advanced Voice Typing` for the requirements to enable it.

### ✨ 新功能

* **Gboard:** 新增 `Advanced Voice Typing` Patch；請前往 `Patches > Keyboard > Advanced Voice Typing` 查看啟用所需條件。

## [2.4.0-dev.2](https://github.com/jasonwu1994/Gboard-patches/compare/v2.3.0...v2.4.0-dev.2) (2026-07-31)

### ✨ New Features

* **Gboard:** add the `Advanced Voice Typing` patch. See `Patches > Keyboard > Advanced Voice Typing` for the requirements to enable it.

### ✨ 新功能

* **Gboard:** 新增 `Advanced Voice Typing` Patch；請前往 `Patches > Keyboard > Advanced Voice Typing` 查看啟用所需條件。

## [2.3.0](https://github.com/jasonwu1994/Gboard-patches/compare/v2.2.0...v2.3.0) (2026-07-30)

### ✨ New Features

* **Gboard:** add the `Long-Press Editing Shortcuts` patch.

### ✨ 新功能

* **Gboard:** 新增 `Long-Press Editing Shortcuts` Patch。

## [2.3.0-dev.1](https://github.com/jasonwu1994/Gboard-patches/compare/v2.2.0...v2.3.0-dev.1) (2026-07-30)

### ✨ New Features

* **Gboard:** add the `Long-Press Editing Shortcuts` patch.

### ✨ 新功能

* **Gboard:** 新增 `Long-Press Editing Shortcuts` Patch。

## [2.2.0](https://github.com/jasonwu1994/Gboard-patches/compare/v2.1.0...v2.2.0) (2026-07-29)

### ✨ New Features

* **Gboard:** add the `Use Bluetooth Microphone` patch.

### ✨ 新功能

* **Gboard:** 新增 `Use Bluetooth Microphone` Patch。

## [2.2.0-dev.1](https://github.com/jasonwu1994/Gboard-patches/compare/v2.1.0...v2.2.0-dev.1) (2026-07-28)

### ✨ New Features

* **Gboard:** add the `Use Bluetooth Microphone` patch.

### ✨ 新功能

* **Gboard:** 新增 `Use Bluetooth Microphone` Patch。

## [2.1.0](https://github.com/jasonwu1994/Gboard-patches/compare/v2.0.0...v2.1.0) (2026-07-26)

### ✨ New Features

* **Gboard:** add `Developer options`, allowing you to modify flag values at any time.

### ✨ 新功能

* **Gboard:** 新增 `Developer options`，可隨時修改 Flag 值。

## [2.1.0-dev.1](https://github.com/jasonwu1994/Gboard-patches/compare/v2.0.0...v2.1.0-dev.1) (2026-07-25)

### ✨ New Features

* **Gboard:** add `Developer options`, allowing you to modify flag values at any time.

### ✨ 新功能

* **Gboard:** 新增 `Developer options`，可隨時修改 Flag 值。

## [2.0.0](https://github.com/jasonwu1994/Gboard-patches/compare/v1.14.0...v2.0.0) (2026-07-24)

### ✨ New Features

* **Gboard:** update the supported Gboard version to `17.7.7.932364120-release-arm64-v8a`.
* **Gboard:** remove the `Chinese Online Voice Input`, `Clipboard Entity Extraction`, `Clipboard Item Edit`, and `Enable Undo/Redo` feature patches because these features are built into the new Gboard version.

### ✨ 新功能

* **Gboard:** 更新支援的 Gboard 版本至 `17.7.7.932364120-release-arm64-v8a`。
* **Gboard:** 移除 `Chinese Online Voice Input`、`Clipboard Entity Extraction`、`Clipboard Item Edit` 與 `Enable Undo/Redo` 功能 Patch，因為新版 Gboard 已內建這些功能。

## [2.0.0-dev.4](https://github.com/jasonwu1994/Gboard-patches/compare/v2.0.0-dev.3...v2.0.0-dev.4) (2026-07-24)

### ✨ New Features

* **Gboard:** update the supported Gboard version to `17.7.7.932364120-release-arm64-v8a`.
* **Gboard:** remove the `Chinese Online Voice Input`, `Clipboard Entity Extraction`, `Clipboard Item Edit`, and `Enable Undo/Redo` feature patches because these features are built into the new Gboard version.

### ✨ 新功能

* **Gboard:** 更新支援的 Gboard 版本至 `17.7.7.932364120-release-arm64-v8a`。
* **Gboard:** 移除 `Chinese Online Voice Input`、`Clipboard Entity Extraction`、`Clipboard Item Edit` 與 `Enable Undo/Redo` 功能 Patch，因為新版 Gboard 已內建這些功能。

## [1.14.0](https://github.com/jasonwu1994/Gboard-patches/compare/v1.13.0...v1.14.0) (2026-06-30)

### ✨ New Features

* **Gboard:** add `Zhuyin Bottom Row Key Sizes` so you can adjust the seven bottom-row slot sizes on the Zhuyin keyboard, including `?123`, `，`, the globe key, space, `ㄦ`, backspace, and the IME action key.

### ✨ 新功能

* **Gboard:** 新增 `Zhuyin Bottom Row Key Sizes`，可調整注音鍵盤底排 7 個欄位的按鍵大小，包含 `?123`、`，`、地球鍵、空白鍵、`ㄦ`、刪除鍵，以及搜尋 / 送出 / Enter 鍵。

## [1.14.0-dev.1](https://github.com/jasonwu1994/Gboard-patches/compare/v1.13.0...v1.14.0-dev.1) (2026-06-30)

### ✨ New Features

* **Gboard:** add `Zhuyin Bottom Row Key Sizes` so you can adjust the seven bottom-row slot sizes on the Zhuyin keyboard, including `?123`, `，`, the globe key, space, `ㄦ`, backspace, and the IME action key.

### ✨ 新功能

* **Gboard:** 新增 `Zhuyin Bottom Row Key Sizes`，可調整注音鍵盤底排 7 個欄位的按鍵大小，包含 `?123`、`，`、地球鍵、空白鍵、`ㄦ`、刪除鍵，以及搜尋 / 送出 / Enter 鍵。

## [1.13.0](https://github.com/jasonwu1994/Gboard-patches/compare/v1.12.0...v1.13.0) (2026-06-26)

### ✨ New Features

* **Gboard:** add `Swipeable Custom Top Row` so you can swipe left or right to switch between the stock top row and custom input keys, and run JavaScript scripts.

### ✨ 新功能

* **Gboard:** 新增 `Swipeable Custom Top Row`，可透過左右滑動在原生頂排與自訂輸入按鍵之間切換，並執行 JavaScript 腳本。

## [1.13.0-dev.3](https://github.com/jasonwu1994/Gboard-patches/compare/v1.12.0-dev.1...v1.13.0-dev.3) (2026-06-22)

### ✨ New Features

* **Gboard:** add `Swipeable Custom Top Row` so you can swipe left or right to switch between the stock top row and custom input keys, and run JavaScript scripts.

### ✨ 新功能

* **Gboard:** 新增 `Swipeable Custom Top Row`，可透過左右滑動在原生頂排與自訂輸入按鍵之間切換，並執行 JavaScript 腳本。

## [1.12.0](https://github.com/jasonwu1994/Gboard-patches/compare/v1.11.0...v1.12.0) (2026-06-22)

### ✨ New Features

* **Gboard:** add `Enable Inline Autofill Suggestions` to restore inline autofill suggestions from password managers and other supported autofill providers.

### ✨ 新功能

* **Gboard:** 新增 `Enable Inline Autofill Suggestions`，恢復密碼管理員與其他支援的自動填入提供者所提供的內嵌自動填入建議。

## [1.12.0-dev.1](https://github.com/jasonwu1994/Gboard-patches/compare/v1.11.0...v1.12.0-dev.1) (2026-06-22)

### ✨ New Features

* **Gboard:** add `Enable Inline Autofill Suggestions` to restore inline autofill suggestions from password managers and other supported autofill providers.

### ✨ 新功能

* **Gboard:** 新增 `Enable Inline Autofill Suggestions`，恢復密碼管理員與其他支援的自動填入提供者所提供的內嵌自動填入建議。

## [1.11.0](https://github.com/jasonwu1994/Gboard-patches/compare/v1.10.0...v1.11.0) (2026-06-19)

### ✨ New Features

* **Gboard:** replace `English QWERTY Slide Symbols` with `English QWERTY Up-Flick Uppercase`, remove the patch's down-flick symbol input on the English keyboard, keep the up-flick uppercase/lowercase toggle, and add a matching settings entry under `Patches > Keyboard`.

### ✨ 新功能

* **Gboard:** 將原本的 `English QWERTY Slide Symbols` 調整為 `English QWERTY Up-Flick Uppercase`，取消英文鍵盤的下滑符號輸入，保留上滑切換大小寫，並在 `Patches > Keyboard` 新增對應設定入口。

## [1.11.0-dev.1](https://github.com/jasonwu1994/Gboard-patches/compare/v1.10.0...v1.11.0-dev.1) (2026-06-19)

### ✨ New Features

* **Gboard:** replace `English QWERTY Slide Symbols` with `English QWERTY Up-Flick Uppercase`, remove the patch's down-flick symbol input on the English keyboard, keep the up-flick uppercase/lowercase toggle, and add a matching settings entry under `Patches > Keyboard`.

### ✨ 新功能

* **Gboard:** 將原本的 `English QWERTY Slide Symbols` 調整為 `English QWERTY Up-Flick Uppercase`，取消英文鍵盤的下滑符號輸入，保留上滑切換大小寫，並在 `Patches > Keyboard` 新增對應設定入口。

## [1.10.0](https://github.com/jasonwu1994/Gboard-patches/compare/v1.9.1...v1.10.0) (2026-06-19)

### ✨ New Features

* **Gboard:** add AI Writing Tools

### ✨ 新功能

* **Gboard:** 新增 AI 撰寫工具

## [1.10.0-dev.2](https://github.com/jasonwu1994/Gboard-patches/compare/v1.9.1-dev.1...v1.10.0-dev.2) (2026-06-18)

### ✨ New Features

* **Gboard:** add AI Writing Tools

### ✨ 新功能

* **Gboard:** 新增 AI 撰寫工具

## [1.9.1](https://github.com/jasonwu1994/Gboard-patches/compare/v1.9.0...v1.9.1) (2026-06-16)

### ✨ New Features

* **Gboard:** add English category labels to `Custom Symbols`, so category headers now show Chinese for Chinese locales and English everywhere else.

### ✨ 新功能

* **Gboard:** 為 `Custom Symbols` 新增英文分類標籤，讓分類 header 現在在中文語系顯示中文，其餘語系顯示英文。

## [1.9.1-dev.1](https://github.com/jasonwu1994/Gboard-patches/compare/v1.9.0...v1.9.1-dev.1) (2026-06-16)

### ✨ New Features

* **Gboard:** add English category labels to `Custom Symbols`, so category headers now show Chinese for Chinese locales and English everywhere else.

### ✨ 新功能

* **Gboard:** 為 `Custom Symbols` 新增英文分類標籤，讓分類 header 現在在中文語系顯示中文，其餘語系顯示英文。

## [1.9.0](https://github.com/jasonwu1994/Gboard-patches/compare/v1.8.0...v1.9.0) (2026-06-13)

### ✨ New Features

* **Gboard:** add the `English Globe Key Ignore Delay` setting so you can override the post-typing language-switch delay on the English keyboard, keep the stock default at `500ms`, and adjust it anywhere between `0-1000ms`, including `0ms` to remove the wait entirely.
* **Gboard:** refactor the `Patches` settings page to make feature grouping clearer and improve multilingual copy and page details for a more complete settings experience.

### ✨ 新功能

* **Gboard:** 新增 `English Globe Key Ignore Delay` 設定，讓你可以覆寫英文鍵盤在輸入字母後切換語言前的等待時間；保留 stock 預設值 `500ms`，並可在 `0-1000ms` 間調整，包含設成 `0ms` 來完全取消等待。
* **Gboard:** 重構 `Patches` 設定頁，讓功能分組更清楚，並改善多語系文案與頁面細節，提供更完整的設定體驗。

## [1.9.0-dev.1](https://github.com/jasonwu1994/Gboard-patches/compare/v1.8.0...v1.9.0-dev.1) (2026-06-13)

### ✨ New Features

* **Gboard:** add the `English Globe Key Ignore Delay` setting so you can override the post-typing language-switch delay on the English keyboard, keep the stock default at `500ms`, and adjust it anywhere between `0-1000ms`, including `0ms` to remove the wait entirely.
* **Gboard:** refactor the `Patches` settings page to make feature grouping clearer and improve multilingual copy and page details for a more complete settings experience.

### ✨ 新功能

* **Gboard:** 新增 `English Globe Key Ignore Delay` 設定，讓你可以覆寫英文鍵盤在輸入字母後切換語言前的等待時間；保留 stock 預設值 `500ms`，並可在 `0-1000ms` 間調整，包含設成 `0ms` 來完全取消等待。
* **Gboard:** 重構 `Patches` 設定頁，讓功能分組更清楚，並改善多語系文案與頁面細節，提供更完整的設定體驗。

## [1.8.0](https://github.com/jasonwu1994/Gboard-patches/compare/v1.7.0...v1.8.0) (2026-06-09)

### ✨ New Features

* **Gboard:** add `Web Clipboard` to sync clipboard content between desktop browsers on the same local network and a patched Gboard instance, with support for browser-to-phone text sending, phone-to-browser clipboard sync, 4-digit pairing-code verification, a Quick Settings toggle, and a bundled Web UI.

### ✨ 新功能

* **Gboard:** 新增 `Web Clipboard` 功能，讓同一個區域網路中的桌面瀏覽器與已套用 patch 的 Gboard 之間同步剪貼簿內容，支援瀏覽器傳送文字到手機、手機剪貼簿同步到瀏覽器、4 碼配對碼驗證、快速設定開關，以及隨 patch 提供的內建 Web UI。

## [1.8.0-dev.1](https://github.com/jasonwu1994/Gboard-patches/compare/v1.7.0...v1.8.0-dev.1) (2026-06-09)

### ✨ New Features

* **Gboard:** add `Web Clipboard` to sync clipboard content between desktop browsers on the same local network and a patched Gboard instance, with support for browser-to-phone text sending, phone-to-browser clipboard sync, 4-digit pairing-code verification, a Quick Settings toggle, and a bundled Web UI.

### ✨ 新功能

* **Gboard:** 新增 `Web Clipboard` 功能，讓同一個區域網路中的桌面瀏覽器與已套用 patch 的 Gboard 之間同步剪貼簿內容，支援瀏覽器傳送文字到手機、手機剪貼簿同步到瀏覽器、4 碼配對碼驗證、快速設定開關，以及隨 patch 提供的內建 Web UI。

## [1.7.0](https://github.com/jasonwu1994/Gboard-patches/compare/v1.6.2...v1.7.0) (2026-05-21)

### ✨ New Features

* **Gboard:** add the `Emojis, Stickers & GIFs Tab Order` patch to reorder the emoji, sticker, and GIF tabs.

### 🚀 Updated App Support

* **Gboard:** support the official Gboard `17.0.10.880768217-release-arm64-v8a`.

### ✨ 新功能

* **Gboard:** 新增 `Emojis, Stickers & GIFs Tab Order` patch，可調整 emoji、sticker 與 GIF 分頁的排序。

### 🚀 支援版本更新

* **Gboard:** 支援官方 Gboard `17.0.10.880768217-release-arm64-v8a`。

## [1.6.2](https://github.com/jasonwu1994/Gboard-patches/compare/v1.6.1...v1.6.2) (2026-05-20)

### 🐛 Bug Fixes

* **Gboard:** harden the `Settings Homepage Override` flow with retry, timeout, recovery, and UI fail-safe protections so crashes do not lock you out of settings.

### 🚀 Updated App Support

* **Gboard:** support the official Gboard `17.0.10.880768217-release-arm64-v8a`.

### 🐛 修復

* **Gboard:** 強化 `Settings Homepage Override` 流程，加入重試、timeout、復原與 UI 保底保護，避免異常閃退導致你無法再進入設定頁。

### 🚀 支援版本更新

* **Gboard:** 支援官方 Gboard `17.0.10.880768217-release-arm64-v8a`。

## [1.6.1](https://github.com/jasonwu1994/Gboard-patches/compare/v1.6.0...v1.6.1) (2026-05-20)

### 🐛 Bug Fixes

* **Gboard:** improve clipboard live refresh by restoring items that were temporarily hidden when the stock live-update path kept only the latest `5` timestamp groups, and reapply the full overridden list after stock live trim runs.
* **Gboard:** fix `Show order index` causing clipboard item content to mismatch or appear to reorder while scrolling because `RecyclerView` view holders were being reused during live updates.
* **Gboard:** fix `Show order index` labels not refreshing consistently for already visible clipboard items after new clipboard entries were added.

### 🚀 Updated App Support

* **Gboard:** support the official Gboard `17.0.10.880768217-release-arm64-v8a`.

### 🐛 修復

* **Gboard:** 改善剪貼簿即時刷新，在官方 live update 只保留最近 `5` 個 timestamp group 時補回暫時被隱藏的項目，並在官方 live trim 執行後重新套回完整覆寫清單。
* **Gboard:** 修正 `Show order index` 在即時更新期間因 `RecyclerView` 的 `ViewHolder` 重用，導致剪貼簿內容錯位、看起來像重新排序，或滑動時顯示異常的問題。
* **Gboard:** 修正 `Show order index` 在新增剪貼內容後，已顯示中的剪貼簿項目編號不會穩定同步更新的問題。

### 🚀 支援版本更新

* **Gboard:** 支援官方 Gboard `17.0.10.880768217-release-arm64-v8a`。

## [1.6.0](https://github.com/jasonwu1994/Gboard-patches/compare/v1.5.0...v1.6.0) (2026-05-20)

### ✨ New Features

* **Gboard:** add a `Clipboard columns` setting so the clipboard grid can switch between `1 / 2 (default) / 3` columns.
* **Gboard:** add `Show order index` to display labels such as `[1]`, `[2]`, and more above each clipboard item.
* **Gboard:** add `Order index direction` so the clipboard numbering can switch between ascending and descending order.

### 🚀 Updated App Support

* **Gboard:** support the official Gboard `17.0.10.880768217-release-arm64-v8a`.

### ✨ 新功能

* **Gboard:** 新增 `Clipboard columns` 設定，讓剪貼簿格線可在 `1 / 2（預設）/ 3` 欄之間切換。
* **Gboard:** 新增 `Show order index`，可在每個剪貼簿項目上方顯示 `[1]`、`[2]` 等順序編號。
* **Gboard:** 新增 `Order index direction`，可切換剪貼簿編號要使用正序還是倒序。

### 🚀 支援版本更新

* **Gboard:** 支援官方 Gboard `17.0.10.880768217-release-arm64-v8a`。

## [1.5.0](https://github.com/jasonwu1994/Gboard-patches/compare/v1.4.0...v1.5.0) (2026-05-19)

### ✨ New Features

* **Gboard:** add a `Patches` settings entry at the bottom of the Gboard settings page, and add preview images that can be opened by long-pressing supported settings items.
* **Gboard:** add the `Clipboard Retention` patch so you can adjust clipboard retention time, item-count limits, and preview-line counts, with support for showing creation time and expiry countdowns.
* **Gboard:** add the `Settings Homepage Override` patch so you can switch between the new and legacy Gboard settings styles.
* **Gboard:** add `Clipboard Entity Extraction` to enable `Clipboard > Show information extracted from recently copied text, such as addresses, phone numbers, and other items`.
* **Gboard:** add `Clipboard Item Edit` so long-pressing a clipboard item shows the `Edit` action.
* **Gboard:** add `Grammar Checker` and `Inline Suggestions` to enable `Text correction > Grammar check` and `Text correction > Smart Compose`.
* **Gboard:** add `Key Shape Selection` to enable rounded keys in `Theme details > Key shape`.

### 🚀 Updated App Support

* **Gboard:** support the official Gboard `17.0.10.880768217-release-arm64-v8a`.

### ✨ 新功能

* **Gboard:** 新增位於 Gboard 設定頁底部的 `Patches` 設定入口，並加入設定預覽圖機制，支援長按特定設定項目直接查看實際預覽畫面。
* **Gboard:** 新增 `Clipboard Retention` patch，可調整剪貼簿保留時間、項目數量上限與預覽行數，並支援顯示建立時間與到期倒數。
* **Gboard:** 新增 `Settings Homepage Override` patch，可在新版與舊版 Gboard 設定頁樣式之間切換。
* **Gboard:** 新增 `Clipboard Entity Extraction`，可啟用 `剪貼簿 > 顯示從最近複製文字中攝取的資訊，例如地址、電話號碼和其他項目`。
* **Gboard:** 新增 `Clipboard Item Edit`，讓長按剪貼簿項目時會顯示 `Edit` 功能。
* **Gboard:** 新增 `Grammar Checker` 與 `Inline Suggestions`，可啟用 `修正和建議 > 文法檢查` 與 `修正和建議 > 智慧撰寫`。
* **Gboard:** 新增 `Key Shape Selection`，可在 `主題詳情 > 按鍵形狀` 啟用圓角按鍵。

### 🚀 支援版本更新

* **Gboard:** 支援官方 Gboard `17.0.10.880768217-release-arm64-v8a`。

## [1.5.0-dev.3](https://github.com/jasonwu1994/Gboard-patches/compare/v1.4.0...v1.5.0-dev.3) (2026-05-19)

### ✨ New Features

* **Gboard:** add a `Patches` settings entry at the bottom of the Gboard settings page, and add preview images that can be opened by long-pressing supported settings items.
* **Gboard:** add the `Clipboard Retention` patch so you can adjust clipboard retention time, item-count limits, and preview-line counts, with support for showing creation time and expiry countdowns.
* **Gboard:** add the `Settings Homepage Override` patch so you can switch between the new and legacy Gboard settings styles.
* **Gboard:** add `Clipboard Entity Extraction` to enable `Clipboard > Show information extracted from recently copied text, such as addresses, phone numbers, and other items`.
* **Gboard:** add `Clipboard Item Edit` so long-pressing a clipboard item shows the `Edit` action.
* **Gboard:** add `Grammar Checker` and `Inline Suggestions` to enable `Text correction > Grammar check` and `Text correction > Smart Compose`.
* **Gboard:** add `Key Shape Selection` to enable rounded keys in `Theme details > Key shape`.

### ✨ 新功能

* **Gboard:** 新增位於 Gboard 設定頁底部的 `Patches` 設定入口，並加入設定預覽圖機制，支援長按特定設定項目直接查看實際預覽畫面。
* **Gboard:** 新增 `Clipboard Retention` patch，可調整剪貼簿保留時間、項目數量上限與預覽行數，並支援顯示建立時間與到期倒數。
* **Gboard:** 新增 `Settings Homepage Override` patch，可在新版與舊版 Gboard 設定頁樣式之間切換。
* **Gboard:** 新增 `Clipboard Entity Extraction`，可啟用 `剪貼簿 > 顯示從最近複製文字中攝取的資訊，例如地址、電話號碼和其他項目`。
* **Gboard:** 新增 `Clipboard Item Edit`，讓長按剪貼簿項目時會顯示 `Edit` 功能。
* **Gboard:** 新增 `Grammar Checker` 與 `Inline Suggestions`，可啟用 `修正和建議 > 文法檢查` 與 `修正和建議 > 智慧撰寫`。
* **Gboard:** 新增 `Key Shape Selection`，可在 `主題詳情 > 按鍵形狀` 啟用圓角按鍵。

## [1.4.0](https://github.com/jasonwu1994/Gboard-patches/compare/v1.3.1...v1.4.0) (2026-04-13)

### ✨ New Features

* **Gboard:** add `Signature Bypass`.
* **Gboard:** add `Enable Undo/Redo`.

### 🚀 Updated App Support

* **Gboard:** support the official Gboard `17.0.10.880768217-release-arm64-v8a`.

### ✨ 新功能

* **Gboard:** 新增 `Signature Bypass`。
* **Gboard:** 新增 `Enable Undo/Redo` 功能。

### 🚀 支援版本更新

* **Gboard:** 支援官方 Gboard `17.0.10.880768217-release-arm64-v8a`。

## [1.3.1](https://github.com/jasonwu1994/Gboard-patches/compare/v1.3.0...v1.3.1) (2026-04-10)

### 🐛 Bug Fixes

* **Gboard:** fix the `Custom Symbols` tab font colors so they now follow the Gboard theme's black-and-white styling.
* **Gboard:** fix inconsistent previews for some special symbols and keep the original symbol content consistently.
* **Gboard:** improve the internal vertical scrolling experience inside `Custom Symbols` for smoother navigation.

### 🚀 Updated App Support

* **Gboard:** support the official Gboard `17.0.10.880768217-release-arm64-v8a`.

### 🐛 修復

* **Gboard:** 修正 `Custom Symbols` 特殊符號分頁的字體顏色，現在會同步 Gboard 主題的黑白顯示。
* **Gboard:** 修正部分特殊符號預覽顯示不一致的問題，並統一保留原始符號內容。
* **Gboard:** 改善 `Custom Symbols` 內部上下滑動體驗，讓捲動更順暢。

### 🚀 支援版本更新

* **Gboard:** 支援官方 Gboard `17.0.10.880768217-release-arm64-v8a`。

## [1.3.0](https://github.com/jasonwu1994/Gboard-patches/compare/v1.2.0...v1.3.0) (2026-04-10)

### ✨ New Features

* **Gboard:** add `Custom Symbols` with a dedicated special-symbol tab that contains `4000` symbols.
* **Gboard:** let you open the special-symbol tab quickly by long-pressing the comma key.

### 🚀 Updated App Support

* **Gboard:** support the official Gboard `17.0.10.880768217-release-arm64-v8a`.

### ✨ 新功能

* **Gboard:** 新增 `Custom Symbols`，提供獨立的特殊符號分頁，內含 `4000` 個特殊符號。
* **Gboard:** 支援長按逗號鍵，快速進入特殊符號分頁。

### 🚀 支援版本更新

* **Gboard:** 支援官方 Gboard `17.0.10.880768217-release-arm64-v8a`。

## [1.2.0](https://github.com/jasonwu1994/Gboard-patches/compare/v1.1.0...v1.2.0) (2026-04-08)

### ✨ New Features

* **Gboard:** add `Chinese Online Voice Input` to force-enable Chinese voice input.
* **Gboard:** update `Package Rename` to use the new coexistence package name `dev.jason.com.google.android.inputmethod.latin`; if you were using the old `com.google.android.inputmethod.latin.jason.dev` package, this release installs under the new package name instead of overwriting the old install.

### 🚀 Updated App Support

* **Gboard:** support the official Gboard `17.0.10.880768217-release-arm64-v8a`.

### ✨ 新功能

* **Gboard:** 新增 `Chinese Online Voice Input`，可強制啟用中文語音輸入。
* **Gboard:** 更新 `Package Rename`，改用新的共存套件名稱 `dev.jason.com.google.android.inputmethod.latin`；若你先前使用的是舊套件名稱 `com.google.android.inputmethod.latin.jason.dev`，這次會以新套件名稱安裝，不會直接覆蓋舊安裝。

### 🚀 支援版本更新

* **Gboard:** 支援官方 Gboard `17.0.10.880768217-release-arm64-v8a`。

## [1.1.0](https://github.com/jasonwu1994/Gboard-patches/compare/v1.0.0...v1.1.0) (2026-04-07)

### ✨ New Features

* **Gboard:** let the `Author` and `Patch Version` items on the About page open their linked destinations directly.

### 🚀 Updated App Support

* **Gboard:** support the official Gboard `17.0.10.880768217-release-arm64-v8a`.

### ✨ 新功能

* **Gboard:** 讓 About 頁的 `Author` 與 `Patch Version` 項目可以直接點擊並開啟對應連結。

### 🚀 支援版本更新

* **Gboard:** 支援官方 Gboard `17.0.10.880768217-release-arm64-v8a`。
