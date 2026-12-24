package nl.johninnl.soundcloud;

import java.util.Collections;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/** Translates only known UI labels in Discover/Search metadata into Vietnamese, never track/user entities. */
public final class VietnameseLabels {
    private static final Map<String, String> LABELS;
    private static final Map<String, String> SYSTEM_PLAYLIST_LABELS;

    static {
        Map<String, String> labels = new HashMap<>();
        String[][] entries = {
            {"All", "Tất cả"}, {"Tracks", "Bài hát"}, {"Profiles", "Hồ sơ"},
            {"People", "Mọi người"}, {"Playlists", "Danh sách phát"},
            {"Albums", "Album"}, {"Stations", "Đài phát"}, {"Users", "Người dùng"},
            {"Artists", "Nghệ sĩ"}, {"Audio", "Âm thanh"}, {"Music", "Âm nhạc"},
            {"Playlists & albums", "Playlist & album"},
            {"Albums & playlists", "Album & playlist"},
            {"Top Result", "Kết quả hàng đầu"}, {"Top result", "Kết quả hàng đầu"},
            {"More results", "Thêm kết quả"}, {"Top results", "Kết quả hàng đầu"},
            {"See all", "Xem tất cả"}, {"View all", "Xem tất cả"}, {"Show all", "Xem tất cả"},
            {"More of what you like", "Thêm nhạc bạn thích"},
            {"We think you’ll like", "Có thể bạn sẽ thích"},
            {"We think you'll like", "Có thể bạn sẽ thích"},
            {"Trending by genre", "Thịnh hành theo thể loại"},
            {"Discover with Stations", "Khám phá qua Đài phát"},
            {"Your daily mixes", "Bản phối hằng ngày của bạn"},
            {"Selected for you", "Tuyển chọn cho bạn"},
            {"All genres", "Mọi thể loại"}, {"ALL GENRES", "MỌI THỂ LOẠI"},
            {"All music genres", "Mọi thể loại nhạc"},
            {"Artists to watch out for", "Nghệ sĩ đáng chú ý"},
            {"Curated by SoundCloud", "Tuyển chọn bởi SoundCloud"},
            {"New", "Mới"}, {"New!", "Mới!"}, {"Discover", "Khám phá"},
            {"Discover more", "Khám phá thêm"}, {"Made for you", "Dành riêng cho bạn"},
            {"Recommended for you", "Đề xuất cho bạn"}, {"Recommended", "Đề xuất"},
            {"Suggested for you", "Gợi ý cho bạn"}, {"Picked for you", "Chọn lọc cho bạn"},
            {"Hot for you", "Đang hot cho bạn"}, {"Hot For You", "Đang hot cho bạn"},
            {"Hot For You ", "Đang hot cho bạn "},
            {"Recently played", "Phát gần đây"}, {"Your listening history", "Lịch sử nghe của bạn"},
            {"Your likes", "Lượt thích của bạn"}, {"Your playlists", "Playlist của bạn"},
            {"Your stations", "Đài phát của bạn"}, {"Your uploads", "Bản tải lên của bạn"},
            {"Your albums", "Album của bạn"}, {"Your library", "Thư viện của bạn"},
            {"Your Collection", "Bộ sưu tập của bạn"}, {"Collection", "Bộ sưu tập"},
            {"Your mixes", "Bản phối của bạn"}, {"Mixes", "Bản phối"},
            {"New releases", "Phát hành mới"}, {"Latest releases", "Phát hành mới"},
            {"Fresh releases", "Phát hành mới"}, {"New releases for you", "Phát hành mới cho bạn"},
            {"Fresh tracks for you", "Bài hát mới cho bạn"},
            {"New music", "Nhạc mới"}, {"Popular tracks", "Bài hát phổ biến"},
            {"Popular playlists", "Playlist phổ biến"}, {"Charts", "Bảng xếp hạng"},
            {"SoundCloud Charts", "Bảng xếp hạng SoundCloud"},
            {"Charts: Top 50", "Bảng xếp hạng: Top 50"},
            {"Charts: New & hot", "Bảng xếp hạng: Mới & hot"},
            {"Top 50", "Top 50"}, {"Global Top 50", "Top 50 Toàn cầu"},
            {"Top 50: All music genres", "Top 50: Mọi thể loại"},
            {"New & hot: All music genres", "Mới & hot: Mọi thể loại"},
            {"Trending", "Thịnh hành"}, {"Trending today", "Thịnh hành hôm nay"},
            {"Trending this week", "Thịnh hành tuần này"},
            {"Popular in the scenes you love", "Phổ biến ở thể loại bạn thích"},
            {"What's new on SoundCloud", "Có gì mới trên SoundCloud"},
            {"What’s new on SoundCloud", "Có gì mới trên SoundCloud"},
            {"Because you listened to", "Vì bạn đã nghe"},
            {"Related tracks", "Bài hát liên quan"}, {"More like this", "Nhạc tương tự"},
            {"Similar artists", "Nghệ sĩ tương tự"},
            {"Artists you should know", "Nghệ sĩ bạn nên biết"},
            {"Fans also like", "Người hâm mộ cũng thích"},
            {"Fans also listened to", "Người hâm mộ cũng đã nghe"},
            {"From artists you follow", "Từ nghệ sĩ bạn theo dõi"},
            {"From your follows", "Từ người bạn theo dõi"},
            {"New from artists you follow", "Nhạc mới từ nghệ sĩ bạn theo dõi"},
            {"Liked by", "Được thích bởi"},
            {"Liked by you", "Bạn đã thích"},
            {"Liked by your crew", "Bạn bè của bạn đã thích"},
            {"Liked By Your Crew", "Bạn bè của bạn đã thích"},
            {"Liked by your friends", "Bạn bè của bạn đã thích"},
            {"Liked by people you follow", "Người bạn theo dõi đã thích"},
            {"Liked by people I follow", "Người tôi theo dõi đã thích"},
            {"Liked by artists you follow", "Nghệ sĩ bạn theo dõi đã thích"},
            {"Reposted by", "Đăng lại bởi"}, {"Followed by", "Theo dõi bởi"},
            {"Daily Drops", "Đề xuất hằng ngày"}, {"Weekly Wave", "Làn sóng tuần"},
            {"Play", "Phát"}, {"Play all", "Phát tất cả"}, {"Shuffle", "Trộn bài"},
            {"Follow", "Theo dõi"}, {"Following", "Đang theo dõi"},
            {"Like", "Thích"}, {"Liked", "Đã thích"}, {"Likes", "Lượt thích"},
            {"Repost", "Đăng lại"}, {"Reposted", "Đã đăng lại"}, {"Reposts", "Đăng lại"},
            {"Comments", "Bình luận"}, {"Followers", "Người theo dõi"},
            {"Share", "Chia sẻ"}, {"Listen now", "Nghe ngay"},
            {"Listen again", "Nghe lại"}, {"Listen next", "Nghe tiếp"},
            {"Play next", "Phát tiếp theo"}, {"Add to queue", "Thêm vào hàng chờ"},
            {"Add to playlist", "Thêm vào playlist"},
            {"Start station", "Bắt đầu đài phát"}, {"Go to artist", "Đến nghệ sĩ"},
            {"View profile", "Xem hồ sơ"},
            {"Search", "Tìm kiếm"}, {"Search results", "Kết quả tìm kiếm"},
            {"Genres", "Thể loại"}, {"Moods", "Tâm trạng"}, {"Vibes", "Không khí"},
            {"Subscriptions", "Gói đăng ký"}, {"More", "Thêm"},
            {"Featured", "Nổi bật"}, {"For you", "Dành cho bạn"},
            {"Liked tracks", "Bài hát đã thích"}, {"Offline Backup", "Sao lưu ngoại tuyến"},
            {"Listening history", "Lịch sử nghe"}, {"Downloads", "Tải xuống"},
            {"Uploads", "Tải lên"}, {"Library", "Thư viện"}, {"Feed", "Bảng tin"},
            {"Home", "Trang chủ"}, {"Explore", "Khám phá"},
            {"Shortcuts", "Lối tắt"}, {"Artist Shortcuts", "Lối tắt nghệ sĩ"},
            {"Artist stations", "Đài phát nghệ sĩ"}, {"Track stations", "Đài phát bài hát"},
            {"Recent", "Gần đây"}, {"Recently added", "Thêm gần đây"},
            {"Recently updated", "Cập nhật gần đây"}, {"Most played", "Nghe nhiều nhất"},
            {"Uploaded by you", "Do bạn tải lên"}, {"Created by you", "Do bạn tạo"},
            {"Saved", "Đã lưu"}, {"On Repeat", "Nghe lặp lại"}, {"On repeat", "Nghe lặp lại"},
            {"Throwback", "Hoài niệm"}, {"Throwbacks", "Nhạc hoài niệm"},
            {"Your Playback", "Tổng kết Playback"},
            {"First Fans", "Fan đầu tiên"}, {"First fans", "Fan đầu tiên"},
            {"Top Fans", "Fan hàng đầu"}, {"Top fans", "Fan hàng đầu"},
            {"Fan Support", "Ủng hộ nghệ sĩ"}, {"Behind this track", "Thông tin bài hát"},
            {"Top tracks", "Top bài hát"}, {"Top artists", "Top nghệ sĩ"},
            {"Top albums", "Top album"}, {"Top playlists", "Top playlist"},
            {"Learn more", "Tìm hiểu thêm"}, {"More Info", "Thêm thông tin"},
            {"Start listening", "Bắt đầu nghe"}, {"Upgrade", "Nâng cấp"},
            {"Upgrade now", "Nâng cấp ngay"}, {"Try it free", "Dùng thử miễn phí"},
            {"Try Go+ free", "Dùng thử Go+ miễn phí"}, {"Get Go+", "Đăng ký Go+"},
            {"Get Artist Pro", "Đăng ký Artist Pro"}, {"Get Pro", "Đăng ký Pro"},
            {"No ads", "Không quảng cáo"}, {"Dismiss", "Bỏ qua"}, {"Not now", "Để sau"},
            {"Maybe later", "Có thể để sau"}, {"Got it", "Đã hiểu"},
            {"Get started", "Bắt đầu"}, {"Continue", "Tiếp tục"},
            {"Refresh", "Làm mới"}, {"Retry", "Thử lại"}, {"Undo", "Hoàn tác"},
            {"Clear", "Xoá"}, {"Filter", "Lọc"}, {"Sort", "Sắp xếp"},
            {"Cancel", "Huỷ"}, {"Save", "Lưu"}, {"Done", "Xong"}, {"Close", "Đóng"},
            {"Skip", "Bỏ qua"}, {"Next", "Tiếp"}, {"Back", "Quay lại"},
            {"Import your music", "Nhập nhạc của bạn"},
            {"Transfer your library", "Chuyển thư viện của bạn"},
            {"Offline listening", "Nghe ngoại tuyến"},
            {"Ad-free listening", "Nghe không quảng cáo"},
            {"High quality audio", "Âm thanh chất lượng cao"},
            {"Genres & Moods", "Thể loại & Tâm trạng"},
            {"Moods & genres", "Tâm trạng & Thể loại"},
            {"Explore genres", "Khám phá thể loại"}, {"Browse genres", "Duyệt thể loại"},
            {"Top charts", "Bảng xếp hạng hàng đầu"}, {"New & hot", "Mới & hot"},
            {"Trending & Hot", "Thịnh hành & Hot"},
            {"Buzzing", "Đang gây sốt"}, {"Fresh pressed", "Mới ra lò"},
            {"Spotlight", "Tiêu điểm"}, {"The Upload", "Bản phối Upload"},
            {"Mixed for you", "Phối riêng cho bạn"},
            {"Curated playlists", "Playlist tuyển chọn"},
            {"Featured playlists", "Playlist nổi bật"},
            {"Recommended tracks", "Bài hát đề xuất"},
            {"Recommended playlists", "Playlist đề xuất"},
            {"Recommended artists", "Nghệ sĩ đề xuất"},
            {"Recommended albums", "Album đề xuất"},
            {"Playlists for you", "Playlist cho bạn"},
            {"Albums for you", "Album cho bạn"},
            {"Stations for you", "Đài phát cho bạn"},
            {"Tracks for you", "Bài hát cho bạn"},
            {"Artists on the rise", "Nghệ sĩ đang lên"},
            {"Emerging artists", "Nghệ sĩ mới nổi"},
            {"Trending playlists", "Playlist thịnh hành"},
            {"Trending tracks", "Bài hát thịnh hành"},
            {"Trending albums", "Album thịnh hành"},
            {"Tracks & mixes", "Bài hát & bản phối"},
            {"Hip Hop & Rap", "Hip Hop & Rap"},
            {"Healing Era", "Chữa lành"},
            {"Soul", "Soul"}, {"Country", "Đồng quê"}, {"Latin", "Latin"},
            {"Chill", "Thư giãn"}, {"Workout", "Tập luyện"}, {"Party", "Tiệc tùng"},
            {"Focus", "Tập trung"}, {"Study", "Học tập"}, {"Sleep", "Dễ ngủ"},
            {"Gaming", "Chơi game"}, {"Driving", "Lái xe"}, {"Romance", "Lãng mạn"},
            {"Feel Good", "Tích cực"}, {"Happy", "Vui vẻ"}, {"Sad", "Tâm trạng buồn"},
            {"At Home", "Ở nhà"}, {"Cooking", "Nấu ăn"}, {"Meditation", "Thiền"},
            {"Running", "Chạy bộ"}, {"Summer", "Mùa hè"}, {"Classical", "Cổ điển"},
            {"Ambient", "Ambient"}, {"Electronic", "Điện tử"}, {"House", "House"},
            {"Hip Hop", "Hip Hop"}, {"Hardcore", "Hardcore"}, {"Jazz", "Jazz"},
            {"drum & bass", "Drum & Bass"}, {"Folk", "Dân gian"}, {"Indie", "Indie"},
            {"Breakbeat", "Breakbeat"}, {"Brakebeat", "Breakbeat"},
            {"Pop", "Pop"}, {"Trance", "Trance"},
            {"downtempo", "Downtempo"}, {"dubstep", "Dubstep"}, {"synthwave", "Synthwave"},
            {"alternative hip hop", "Alternative Hip Hop"},
            {"alternative rock", "Alternative Rock"},
            {"techno", "Techno"}, {"Rock", "Rock"},
            {"Soundtrack", "Nhạc phim"}, {"Audiobooks", "Sách nói"},
            {"Comedy", "Hài kịch"}, {"Storytelling", "Kể chuyện"},
            {"News & Politics", "Tin tức & Chính trị"}, {"Science", "Khoa học"},
            {"Technology", "Công nghệ"}, {"Business", "Kinh doanh"},
            {"Sports", "Thể thao"}, {"Religion & Spirituality", "Tôn giáo & Tâm linh"},
            {"Entertainment", "Giải trí"}, {"Learning", "Học hỏi"},
            {"Mutual", "Bạn chung"}, {"My tracks for sale", "Bài hát đang bán của tôi"},
            {"View in Collection", "Xem trong Bộ sưu tập"},
            {"Studio", "Studio"},
            {"people just liked this track", "người vừa thích bài hát này"},
            {"Your Discoveries", "Khám phá của bạn"},
            {"Deep cuts", "Những bản nhạc ít biết"},
            {"Forgotten faves", "Bài yêu thích bị lãng quên"},
            {"Hidden gems from the archive", "Báu vật ẩn giấu từ kho lưu trữ"},
            {"The tracks you forgot you love", "Những bài hát bạn quên mất mình từng thích"},
            {"Your Favorites", "Yêu thích của bạn"},
            {"Your current obsessions", "Những bài bạn đang mê mẩn"},
            {"Timeless tracks you never skip", "Những bài bất hủ bạn không bao giờ bỏ qua"},
            {"Latest from artists you follow", "Mới nhất từ nghệ sĩ bạn theo dõi"},
            {"Latest from artists you followed", "Mới nhất từ nghệ sĩ bạn đã theo dõi"},
            {"New track", "BÀI HÁT MỚI"},
            {"Just dropped", "Vừa ra mắt"},
            {"New album", "ALBUM MỚI"},
            {"New crew, suggested for you", "Nghệ sĩ mới gợi ý cho bạn"},
            {"New releases based on your taste. Updated every day", "Bản phát hành mới theo gu của bạn. Cập nhật hằng ngày"},
            {"The best of SoundCloud just for you. Updated every Monday", "Tuyển tập hay nhất của SoundCloud dành cho bạn. Cập nhật mỗi thứ Hai"},
            {"Today's Pick", "Lựa chọn hôm nay"}
        };
        for (String[] entry : entries) {
            labels.put(entry[0], entry[1]);
            labels.putIfAbsent(entry[0].toLowerCase(Locale.ROOT), entry[1]);
        }
        LABELS = Collections.unmodifiableMap(labels);

        Map<String, String> sysPlaylists = new HashMap<>();
        String[][] sysEntries = {
            {"Liked by", "Được thích bởi"}, {"Liked By", "Được thích bởi"},
            {"Liked by your crew", "Bạn bè của bạn đã thích"},
            {"Liked By Your Crew", "Bạn bè của bạn đã thích"},
            {"Liked by your friends", "Bạn bè của bạn đã thích"},
            {"Liked by people you follow", "Người bạn theo dõi đã thích"},
            {"Liked by artists you follow", "Nghệ sĩ bạn theo dõi đã thích"},
            {"Daily Drops", "Đề xuất hằng ngày"}, {"Weekly Wave", "Làn sóng tuần"},
            {"The Upload", "Bản phối Upload"}
        };
        for (String[] entry : sysEntries) {
            sysPlaylists.put(entry[0], entry[1]);
            sysPlaylists.putIfAbsent(entry[0].toLowerCase(Locale.ROOT), entry[1]);
        }
        SYSTEM_PLAYLIST_LABELS = Collections.unmodifiableMap(sysPlaylists);
    }

    public static String translate(String text) {
        return translateForLanguage(text, PatchStrings.getLanguage(null));
    }

    public static String translateChoice(String text) {
        return translateChoiceForLanguage(text, PatchStrings.getLanguage(null));
    }

    public static String translateSystemPlaylist(String text) {
        return translateSystemPlaylistForLanguage(text, PatchStrings.getLanguage(null));
    }

    static String translateChoiceForLanguage(String text, String language) {
        if ("vi".equals(language) && text != null && "playlists".equalsIgnoreCase(text)) {
            return "Playlist";
        }
        return translateForLanguage(text, language);
    }

    static String translateSystemPlaylistForLanguage(String text, String language) {
        if (text == null || !"vi".equals(language)) return text;
        String exact = SYSTEM_PLAYLIST_LABELS.get(text);
        if (exact == null) exact = SYSTEM_PLAYLIST_LABELS.get(text.toLowerCase(Locale.ROOT));
        if (exact != null) return exact;
        String[][] prefixes = {
            {"Liked by: ", "Được thích bởi: "}, {"Liked By: ", "Được thích bởi: "},
            {"Liked by ", "Được thích bởi "}, {"Liked By ", "Được thích bởi "},
            {"Mixed for ", "Phối riêng cho "}
        };
        for (String[] prefix : prefixes) {
            if (text.startsWith(prefix[0])) return prefix[1] + text.substring(prefix[0].length());
        }
        return text;
    }

    static String translateForLanguage(String text, String language) {
        if (text == null || !"vi".equals(language)) return text;
        String translated = LABELS.get(text);
        if (translated == null) translated = LABELS.get(text.toLowerCase(Locale.ROOT));
        if (translated != null) return translated;
        String[][] prefixes = {
            {"Based on ", "Dựa trên "},
            {"Because you listened to ", "Vì bạn đã nghe "},
            {"Because you follow ", "Vì bạn đang theo dõi "},
            {"Because you followed ", "Vì bạn đã theo dõi "},
            {"Mixed for ", "Phối riêng cho "},
            {"Because you liked ", "Vì bạn đã thích "},
            {"Liked by: ", "Được thích bởi: "}, {"Liked By: ", "Được thích bởi: "},
            {"Liked by ", "Được thích bởi "}, {"Liked By ", "Được thích bởi "},
            {"Reposted by ", "Đăng lại bởi "},
            {"Followed by ", "Theo dõi bởi "},
            {"Popular with listeners of ", "Phổ biến với người nghe "},
            {"Popular with fans of ", "Phổ biến với fan của "},
            {"For fans of ", "Dành cho fan của "},
            {"Similar to ", "Tương tự như "},
            {"Inspired by ", "Lấy cảm hứng từ "},
            {"Featuring ", "Với sự góp mặt của "},
            {"Feat. ", "Hợp tác: "},
            {"Curated by ", "Tuyển chọn bởi "},
            {"Created by ", "Tạo bởi "},
            {"Playlist by ", "Playlist của "},
            {"Station based on ", "Đài phát dựa trên "},
            {"Trending in ", "Thịnh hành ở "},
            {"Top tracks in ", "Top bài hát ở "},
            {"New in ", "Mới ở "},
            {"Best of ", "Tuyển tập hay nhất của "},
            {"Related tracks: ", "Bài hát liên quan: "},
            {"Recommended from ", "Đề xuất từ "},
            {"Artists like ", "Nghệ sĩ giống "},
            {"More from ", "Thêm từ "},
            {"New from ", "Mới từ "},
            {"Latest tracks: ", "Bài hát mới nhất: "},
            {"Made for ", "Dành cho "}
        };
        for (String[] prefix : prefixes) {
            if (text.startsWith(prefix[0])) return prefix[1] + text.substring(prefix[0].length());
        }
        return text;
    }

    private VietnameseLabels() {}
}