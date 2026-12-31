package app.voidhack.extension.applemusic.canvas;

import android.content.Context;
import java.util.Locale;

/** Chữ của Canvas theo ngôn ngữ app đang dùng; ngôn ngữ khác dùng tiếng Anh. */
final class CanvasText {
    static String get(Context context, String key) {
        Locale locale = context.getResources().getConfiguration().getLocales().get(0);
        int i;
        switch (locale.getLanguage()) {
            case "vi": i = 0; break;
            case "ja": i = 2; break;
            case "ko": i = 3; break;
            case "zh":
                boolean traditional = "Hant".equals(locale.getScript()) || "TW".equals(locale.getCountry())
                    || "HK".equals(locale.getCountry());
                i = traditional ? 5 : 4;
                break;
            default: i = 1;
        }
        return row(key)[i];
    }

    private static String[] row(String key) {
        switch (key) {
            case "enable": return new String[] {"Bật Canvas", "Enable Canvas", "Canvasを有効にする", "Canvas 사용", "启用 Canvas", "啟用 Canvas"};
            case "enable_d": return new String[] {"Hình ảnh động ngắn, lặp lại khi bài hát đang phát, được lấy bằng token Spotify. Nếu bài hát có cả Spotify Canvas và Animated Art của Apple, ứng dụng sẽ ưu tiên hiển thị Animated Art của Apple.", "Short, looping visuals shown while a song is playing, retrieved using your Spotify token. If the song has both Spotify Canvas and Apple Animated Art, the app will prioritize displaying the Apple Animated Art.", "Spotifyトークンで取得した短いループ映像を、曲の再生中に表示します。曲にSpotify CanvasとAppleのアニメーションアートの両方がある場合は、Appleのアニメーションアートが優先して表示されます。", "Spotify 토큰으로 가져온 짧은 반복 영상을 곡 재생 중에 표시합니다. 곡에 Spotify Canvas와 Apple 애니메이션 아트가 모두 있으면 앱은 Apple 애니메이션 아트를 우선 표시합니다.", "播放歌曲时显示通过 Spotify 令牌获取的循环短视频。如果歌曲同时有 Spotify Canvas 和 Apple 动态封面，应用将优先显示 Apple 动态封面。", "播放歌曲時顯示透過 Spotify 權杖取得的循環短片。如果歌曲同時有 Spotify Canvas 和 Apple 動態封面，App 會優先顯示 Apple 動態封面。"};
            case "hide": return new String[] {"Tự ẩn điều khiển", "Auto-hide controls", "操作ボタンを自動で隠す", "컨트롤 자동 숨기기", "自动隐藏控制按钮", "自動隱藏控制按鈕"};
            case "hide_d": return new String[] {"Ẩn sau 5 giây, chạm màn hình để hiện lại", "Hides after 5 seconds, tap to show again", "5秒後に隠し、タップで再表示", "5초 후 숨기며 탭하면 다시 표시", "5 秒后隐藏，轻触即可显示", "5 秒後隱藏，輕觸即可顯示"};
            case "status": return new String[] {"Ẩn thanh trạng thái", "Hide status bar", "ステータスバーを隠す", "상태 표시줄 숨기기", "隐藏状态栏", "隱藏狀態列"};
            case "status_d": return new String[] {"Khi đang mở trình phát và chạy Canvas", "While the player is open with Canvas playing", "Canvas再生中のプレーヤー画面で", "Canvas를 재생 중인 플레이어에서", "在播放器中播放 Canvas 时", "在播放器中播放 Canvas 時"};
            case "need_login": return new String[] {"Để sử dụng Spotify Canvas, bạn cần đăng nhập tài khoản Spotify trước.", "To use Spotify Canvas, you need to sign in to your Spotify account first.", "Spotify Canvasを使うには、先にSpotifyアカウントにログインする必要があります。", "Spotify Canvas를 사용하려면 먼저 Spotify 계정에 로그인해야 합니다.", "要使用 Spotify Canvas，您需要先登录 Spotify 账号。", "要使用 Spotify Canvas，您需要先登入 Spotify 帳號。"};
            case "saver": return new String[] {"Tắt khi tiết kiệm pin", "Off in Power Saving mode", "省電力モードではオフ", "절전 모드에서 끄기", "省电模式下关闭", "省電模式下關閉"};
            case "saver_d": return new String[] {"Không tải và không phát Canvas khi máy đang tiết kiệm pin", "No Canvas downloads or playback while saving power", "省電力中はCanvasの取得と再生をしません", "절전 중에는 Canvas를 받거나 재생하지 않습니다", "省电时不下载也不播放 Canvas", "省電時不下載也不播放 Canvas"};
            case "wide": return new String[] {"Canvas khi ngang/tablet", "Canvas in landscape/tablet", "横向き/タブレットでCanvas", "가로/태블릿에서 Canvas", "横屏/平板显示 Canvas", "橫向/平板顯示 Canvas"};
            case "wide_d": return new String[] {"Hiện Canvas trong khung ảnh bìa", "Show Canvas inside the artwork frame", "アートワーク枠内に表示", "아트워크 틀 안에 표시", "在封面框内显示", "在封面框內顯示"};
            case "seek": return new String[] {"Giữ mép để tua", "Hold edges to seek", "端を長押しでシーク", "가장자리를 길게 눌러 탐색", "长按边缘快进快退", "長按邊緣快轉倒轉"};
            case "seek_d": return new String[] {"Giữ bên trái để tua lùi, bên phải để tua tới", "Hold left to rewind, right to fast-forward", "左で巻き戻し、右で早送り", "왼쪽은 되감기, 오른쪽은 빨리 감기", "按住左侧后退，右侧前进", "按住左側倒轉，右側快轉"};
            case "swipe_up": return new String[] {"Vuốt lên để mở lời / hàng chờ", "Swipe up for lyrics or queue", "上スワイプで歌詞/キューを開く", "위로 스와이프해 가사/대기열 열기", "上滑打开歌词或待播清单", "上滑打開歌詞或待播清單"};
            case "swipe_up_d": return new String[] {"Nửa trái mở lời bài hát, nửa phải mở hàng chờ", "Left half opens lyrics, right half opens the queue", "左半分で歌詞、右半分でキュー", "왼쪽은 가사, 오른쪽은 대기열", "左半边打开歌词，右半边打开待播清单", "左半邊打開歌詞，右半邊打開待播清單"};
            case "delete_dl": return new String[] {"Xoá Canvas của nhạc đã tải", "Delete downloaded songs Canvas", "ダウンロード曲のCanvasを削除", "다운로드한 곡의 Canvas 삭제", "删除已下载歌曲的 Canvas", "刪除已下載歌曲的 Canvas"};
            case "delete_dl_d": return new String[] {"Sẽ không tự tải lại cho đến khi bạn bấm tải", "Not fetched again until you tap download", "再取得は手動操作のみ", "직접 받기 전에는 다시 받지 않습니다", "手动获取前不会自动重新下载", "手動取得前不會自動重新下載"};
            case "online": return new String[] {"Canvas của nhạc trực tuyến", "Streamed songs Canvas", "ストリーミング曲のCanvas", "스트리밍 곡 Canvas", "在线歌曲 Canvas", "線上歌曲 Canvas"};
            case "limit": return new String[] {"Giới hạn", "Limit", "上限", "한도", "上限", "上限"};
            case "used": return new String[] {"Đang dùng", "In use", "使用中", "사용 중", "已用", "已用"};
            case "swipe": return new String[] {"Vuốt để chuyển bài", "Swipe to change song", "スワイプで曲を切り替え", "스와이프로 곡 넘기기", "滑动切换歌曲", "滑動切換歌曲"};
            case "swipe_d": return new String[] {"Vuốt ngang trên vùng ảnh bìa", "Swipe sideways over the artwork", "アートワーク上を左右にスワイプ", "앨범 아트를 좌우로 스와이프", "在封面上左右滑动", "在封面上左右滑動"};
            case "wifi": return new String[] {"Chỉ tải khi dùng Wi-Fi", "Load on Wi-Fi only", "Wi-Fi接続時のみ読み込む", "Wi-Fi에서만 불러오기", "仅通过 Wi-Fi 加载", "僅透過 Wi-Fi 載入"};
            case "wifi_d": return new String[] {"Tiết kiệm dữ liệu di động", "Saves mobile data", "モバイルデータを節約", "모바일 데이터 절약", "节省移动数据", "節省行動數據"};
            case "toasts": return new String[] {"Hiện thông báo", "Show messages", "通知を表示", "알림 표시", "显示提示", "顯示提示"};
            case "toasts_d": return new String[] {"Báo kết quả và lỗi để dễ kiểm tra", "Show results and errors for troubleshooting", "結果とエラーを表示", "결과와 오류를 표시", "显示结果和错误信息", "顯示結果和錯誤訊息"};
            case "playback": return new String[] {"Phát lại", "Playback", "再生", "재생", "播放", "播放"};
            case "account": return new String[] {"Tài khoản Spotify", "Spotify account", "Spotifyアカウント", "Spotify 계정", "Spotify 账户", "Spotify 帳戶"};
            case "login": return new String[] {"Đăng nhập Spotify", "Log in to Spotify", "Spotifyにログイン", "Spotify 로그인", "登录 Spotify", "登入 Spotify"};
            case "in": return new String[] {"Đã đăng nhập", "Logged in", "ログイン済み", "로그인됨", "已登录", "已登入"};
            case "out": return new String[] {"Chưa đăng nhập", "Not logged in", "未ログイン", "로그인되지 않음", "未登录", "未登入"};
            case "logout": return new String[] {"Đăng xuất Spotify", "Log out of Spotify", "Spotifyからログアウト", "Spotify 로그아웃", "退出 Spotify", "登出 Spotify"};
            case "login_done": return new String[] {"Đăng nhập Spotify xong", "Logged in to Spotify", "Spotifyにログインしました", "Spotify에 로그인했습니다", "已登录 Spotify", "已登入 Spotify"};
            case "logout_done": return new String[] {"Đã đăng xuất Spotify", "Logged out of Spotify", "Spotifyからログアウトしました", "Spotify에서 로그아웃했습니다", "已退出 Spotify", "已登出 Spotify"};
            case "cookie_login": return new String[] {"Đăng nhập bằng token sp_dc", "Log in with sp_dc token", "sp_dcトークンでログイン", "sp_dc 토큰으로 로그인", "使用 sp_dc 令牌登录", "使用 sp_dc 權杖登入"};
            case "cookie_login_d": return new String[] {"Dán cookie sp_dc lấy từ open.spotify.com", "Paste the sp_dc cookie from open.spotify.com", "open.spotify.comのsp_dc Cookieを貼り付け", "open.spotify.com의 sp_dc 쿠키 붙여넣기", "粘贴 open.spotify.com 的 sp_dc Cookie", "貼上 open.spotify.com 的 sp_dc Cookie"};
            case "cookie_hint": return new String[] {"Dán giá trị sp_dc", "Paste the sp_dc value", "sp_dcの値を貼り付け", "sp_dc 값 붙여넣기", "粘贴 sp_dc 的值", "貼上 sp_dc 的值"};
            case "cookie_warn": return new String[] {"Không chia sẻ giá trị này cho ai, vì nó cho phép truy cập tài khoản Spotify của bạn.", "Never share this value; it gives access to your Spotify account.", "この値は他人に共有しないでください。Spotifyアカウントにアクセスできます。", "이 값은 Spotify 계정에 접근할 수 있으므로 절대 공유하지 마세요.", "请勿分享此值，它可用于访问你的 Spotify 账户。", "請勿分享此值，它可用於存取你的 Spotify 帳戶。"};
            case "cookie_ok": return new String[] {"Đăng nhập", "Log in", "ログイン", "로그인", "登录", "登入"};
            case "cookie_cancel": return new String[] {"Huỷ", "Cancel", "キャンセル", "취소", "取消", "取消"};
            case "cookie_checking": return new String[] {"Đang kiểm tra token…", "Checking token…", "トークンを確認中…", "토큰 확인 중…", "正在验证令牌…", "正在驗證權杖…"};
            case "cookie_bad": return new String[] {"Token không hợp lệ hoặc đã hết hạn", "Invalid or expired token", "トークンが無効か期限切れです", "토큰이 잘못되었거나 만료되었습니다", "令牌无效或已过期", "權杖無效或已過期"};
            case "found": return new String[] {"Canvas: đã tìm thấy", "Canvas found", "Canvasが見つかりました", "Canvas를 찾았습니다", "已找到 Canvas", "已找到 Canvas"};
            case "missing": return new String[] {"Canvas: bài này không tìm thấy Canvas", "No Canvas for this song", "この曲のCanvasはありません", "이 곡의 Canvas가 없습니다", "此歌曲没有 Canvas", "此歌曲沒有 Canvas"};
            case "error": return new String[] {"Lỗi Canvas: ", "Canvas error: ", "Canvasエラー: ", "Canvas 오류: ", "Canvas 错误：", "Canvas 錯誤："};
            case "offline": return new String[] {"Lưu để xem offline", "Save for offline", "オフライン用に保存", "오프라인용 저장", "保存以供离线播放", "儲存供離線播放"};
            case "offline_d": return new String[] {"Lưu Canvas của bài đã phát và bài đã tải", "Keep Canvas for played and downloaded songs", "再生・ダウンロードした曲のCanvasを保存", "재생하거나 다운로드한 곡의 Canvas 저장", "保存播放过和已下载歌曲的 Canvas", "儲存播放過和已下載歌曲的 Canvas"};
            case "sync": return new String[] {"Tải Canvas cho nhạc đã tải", "Get Canvas for downloaded songs", "ダウンロード曲のCanvasを取得", "다운로드한 곡의 Canvas 받기", "为已下载歌曲获取 Canvas", "為已下載歌曲取得 Canvas"};
            case "sync_d": return new String[] {"Nên dùng Wi-Fi và giữ app đang mở", "Use Wi-Fi and keep the app open", "Wi-Fiに接続し、アプリを開いたままに", "Wi-Fi를 사용하고 앱을 열어 두세요", "请使用 Wi-Fi 并保持应用打开", "請使用 Wi-Fi 並保持應用程式開啟"};
            case "syncing": return new String[] {"Đang tải Canvas…", "Getting Canvas…", "Canvasを取得中…", "Canvas를 받는 중…", "正在获取 Canvas…", "正在取得 Canvas…"};
            case "synced": return new String[] {"Đã kiểm tra Canvas:", "Canvas checked:", "Canvasを確認しました:", "Canvas 확인 완료:", "Canvas 检查完成：", "Canvas 檢查完成："};
            case "clear": return new String[] {"Xoá Canvas đã lưu", "Delete saved Canvas", "保存したCanvasを削除", "저장된 Canvas 삭제", "删除已保存的 Canvas", "刪除已儲存的 Canvas"};
            case "cleared": return new String[] {"Đã xoá", "Deleted", "削除しました", "삭제했습니다", "已删除", "已刪除"};
            case "lyric": return new String[] {"Dòng lời bài hát", "Lyric line", "歌詞の行", "가사 한 줄", "单行歌词", "單行歌詞"};
            case "lyric_d": return new String[] {"Hiện lời dưới tên nghệ sĩ (Apple Music, dự phòng LRCLIB)", "Show lyrics under the artist (Apple Music, then LRCLIB)", "アーティスト名の下に歌詞を表示（Apple Music、次にLRCLIB）", "아티스트 아래에 가사 표시 (Apple Music, LRCLIB)", "在歌手名下方显示歌词（Apple Music、LRCLIB）", "在歌手名稱下方顯示歌詞（Apple Music、LRCLIB）"};
            case "handle": return new String[] {"Ẩn thanh trắng trên cùng", "Hide the top handle bar", "上部のハンドルバーを隠す", "상단 손잡이 바 숨기기", "隐藏顶部横条", "隱藏頂部橫條"};
            case "handle_d": return new String[] {"Ở màn hình đang phát", "On the Now Playing screen", "再生中画面で", "지금 재생 중 화면에서", "在正在播放页面", "在播放中畫面"};
            default: throw new IllegalArgumentException(key);
        }
    }
}
