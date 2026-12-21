package cv.nguoiquanli.nqlpatches.extension.soundcloud;

public class SoundCloudLabelsTest {
    private static void translatesOnlyVietnameseUiLabels() {
        assertEquals("Thịnh hành theo thể loại", VietnameseLabels.translateForLanguage("Trending by genre", "vi"));
        assertEquals("Trending by genre", VietnameseLabels.translateForLanguage("Trending by genre", "en"));
        assertEquals("Trending by genre", VietnameseLabels.translateForLanguage("Trending by genre", "de"));
        assertNull(VietnameseLabels.translateForLanguage(null, "vi"));
    }

    private static void preservesUnrecognizedContentAndSuffixes() {
        assertEquals("Hell of a Night", VietnameseLabels.translateForLanguage("Hell of a Night", "vi"));
        assertEquals("Dựa trên Travis Scott", VietnameseLabels.translateForLanguage("Based on Travis Scott", "vi"));
        assertEquals("Dựa trên Travis Scott", VietnameseLabels.translateForLanguage("BASED ON Travis Scott", "vi"));
        assertEquals("Bài hát tương tự: My TRACK", VietnameseLabels.translateForLanguage("Related tracks: My TRACK", "vi"));
        assertEquals("Dựa trên Based on Me", VietnameseLabels.translateForLanguage("Based on Based on Me", "vi"));
        assertEquals("Bản phối dành cho Tên Người Nghe", VietnameseLabels.translateForLanguage("Mixed for Tên Người Nghe", "vi"));
        assertEquals("Vì bạn đang theo dõi Travis Scott", VietnameseLabels.translateForLanguage("Because you follow Travis Scott", "vi"));
        assertEquals("Được thích bởi Travis Scott", VietnameseLabels.translateForLanguage("Liked by Travis Scott", "vi"));
        assertEquals("Được thích bởi Travis Scott", VietnameseLabels.translateForLanguage("Liked By Travis Scott", "vi"));
        assertEquals("Được thích bởi", VietnameseLabels.translateForLanguage("Liked By", "vi"));
        assertEquals("Phổ biến với người nghe Billie Eilish", VietnameseLabels.translateForLanguage("Popular with listeners of Billie Eilish", "vi"));
        // Preserves music genres, artist names, and curly apostrophe inside entity suffixes
        assertEquals("Pop", VietnameseLabels.translateForLanguage("Pop", "vi"));
        assertEquals("Hip Hop & Rap", VietnameseLabels.translateForLanguage("Hip Hop & Rap", "vi"));
        assertEquals("Indie", VietnameseLabels.translateForLanguage("Indie", "vi"));
        assertEquals("Electronic", VietnameseLabels.translateForLanguage("Electronic", "vi"));
        assertEquals("Dựa trên Don’t Stop", VietnameseLabels.translateForLanguage("Based on Don’t Stop", "vi"));
    }

    private static void normalizesCurlyApostrophesAndSduiHeaders() {
        assertEquals("Có gì mới trên SoundCloud", VietnameseLabels.translateForLanguage("What's new on SoundCloud", "vi"));
        assertEquals("Có gì mới trên SoundCloud", VietnameseLabels.translateForLanguage("What’s new on SoundCloud", "vi"));
        assertEquals("Đang bùng nổ trên SoundCloud", VietnameseLabels.translateForLanguage("Poppin' off on SoundCloud", "vi"));
        assertEquals("Đang bùng nổ trên SoundCloud", VietnameseLabels.translateForLanguage("Poppin’ off on SoundCloud", "vi"));
        assertEquals("Gợi ý hôm nay", VietnameseLabels.translateForLanguage("Today's pick", "vi"));
        assertEquals("Gợi ý hôm nay", VietnameseLabels.translateForLanguage("Today’s pick", "vi"));
        assertEquals("GỢI Ý HÔM NAY", VietnameseLabels.translateForLanguage("TODAY'S PICK", "vi"));
        assertEquals("Thịnh hành cho bạn 🔥", VietnameseLabels.translateForLanguage("Hot For You 🔥", "vi"));
        assertEquals("Đang sốt ngay lúc này 🔥", VietnameseLabels.translateForLanguage("Hot right now 🔥", "vi"));
        assertEquals("Đúng gu của bạn, không thuật toán", VietnameseLabels.translateForLanguage("All you, no algorithm", "vi"));
        assertEquals("Bạn mới gợi ý cho bạn", VietnameseLabels.translateForLanguage("New crew, suggested for you", "vi"));
        assertEquals("Bài đăng lại từ người bạn theo dõi", VietnameseLabels.translateForLanguage("Reposts by people you follow", "vi"));
        assertEquals("Chỉ dành cho SoundClouder", VietnameseLabels.translateForLanguage("Only For Soundclouders", "vi"));
        assertEquals("Nghệ sĩ bạn nên theo dõi", VietnameseLabels.translateForLanguage("Artists You Should Follow", "vi"));
        assertEquals("Nhạc mới hợp gu bạn. Cập nhật mỗi ngày",
            VietnameseLabels.translateForLanguage("New releases based on your taste. Updated every day", "vi"));
        assertEquals("Nhạc hay nhất SoundCloud dành cho bạn. Cập nhật mỗi thứ Hai",
            VietnameseLabels.translateForLanguage("The best of SoundCloud just for you. Updated every Monday", "vi"));
        assertEquals("Bạn nghe nhiều nhất gần đây...",
            VietnameseLabels.translateForLanguage("Your most played recently...", "vi"));
        assertEquals("Hồ sơ này không khả dụng", VietnameseLabels.translateForLanguage("This profile is unavailable", "vi"));
        assertEquals("Hồ sơ này không khả dụng tại quốc gia của bạn",
            VietnameseLabels.translateForLanguage("The profile is not available in your country", "vi"));
        assertEquals("Năm 2026 của bạn", VietnameseLabels.translateForLanguage("Your 2026", "vi"));
        assertEquals("Tổng kết SC26 của bạn", VietnameseLabels.translateForLanguage("Your SC26 Fan Recap", "vi"));
        assertEquals("Tổng kết nghệ sĩ SC26", VietnameseLabels.translateForLanguage("Your SC26 Creator Recap", "vi"));
        assertEquals("Danh sách phát Folk nổi bật", VietnameseLabels.translateForLanguage("Featured Folk Playlists", "vi"));
        assertEquals("Nghệ sĩ Folk thịnh hành", VietnameseLabels.translateForLanguage("Trending Folk Artists", "vi"));
        assertEquals("Bài hát Folk thịnh hành", VietnameseLabels.translateForLanguage("Trending Folk Tracks", "vi"));
    }

    private static void translatesSduiReasonBadges() {
        assertEquals("Vừa phát hành", VietnameseLabels.translateForLanguage("Just dropped", "vi"));
        assertEquals("Phù hợp 72%", VietnameseLabels.translateForLanguage("72% Match", "vi"));
        assertEquals("Phù hợp 100%", VietnameseLabels.translateForLanguage("100% Match", "vi"));
        assertEquals("Bạn chung với **drake**, **fred_again** +3",
            VietnameseLabels.translateForLanguage("Friends with **drake**, **fred_again** +3", "vi"));
        assertEquals("Bạn chung với lil_deejay, gabriellinslira +3",
            VietnameseLabels.translateForLanguage("friends with lil_deejay, gabriellinslira +3", "vi"));
        assertEquals("201 người đã thích bài hát này",
            VietnameseLabels.translateForLanguage("201 people liked this track", "vi"));
        assertEquals("1 người đã thích bài hát này",
            VietnameseLabels.translateForLanguage("1 person liked this track", "vi"));
        assertEquals("1.2K người đã thích bài hát này",
            VietnameseLabels.translateForLanguage("1.2K people liked this track", "vi"));
        assertEquals("201 bình luận về bài hát này",
            VietnameseLabels.translateForLanguage("201 comments on this track", "vi"));
        assertEquals("12 lượt đăng lại bài hát này",
            VietnameseLabels.translateForLanguage("12 reposts on this track", "vi"));
    }

    private static void translatesSystemPlaylistTitlesSafely() {
        assertEquals("Được thích bởi Travis Scott", VietnameseLabels.translateSystemPlaylistForLanguage("Liked by Travis Scott", "vi"));
        assertEquals("Được thích bởi: Travis Scott", VietnameseLabels.translateSystemPlaylistForLanguage("Liked By: Travis Scott", "vi"));
        assertEquals("Được thích bởi", VietnameseLabels.translateSystemPlaylistForLanguage("Liked By", "vi"));
        assertEquals("Gợi ý mỗi ngày", VietnameseLabels.translateSystemPlaylistForLanguage("Daily Drops", "vi"));
        assertEquals("Làn sóng tuần này", VietnameseLabels.translateSystemPlaylistForLanguage("Weekly Wave", "vi"));
        assertEquals("Nghe nhiều gần đây", VietnameseLabels.translateSystemPlaylistForLanguage("Heavy Rotation", "vi"));
        assertEquals("Để quên trong Đã thích", VietnameseLabels.translateSystemPlaylistForLanguage("Left on Liked", "vi"));
        assertEquals("Bài ruột của bạn", VietnameseLabels.translateSystemPlaylistForLanguage("Your Ride Or Dies", "vi"));
        assertEquals("Bản phối của bạn 1", VietnameseLabels.translateSystemPlaylistForLanguage("Your Mix 1", "vi"));
        assertEquals("Bản phối của bạn 10", VietnameseLabels.translateSystemPlaylistForLanguage("Your Mix 10", "vi"));
        assertEquals("Bài hát tương tự: After Hours", VietnameseLabels.translateSystemPlaylistForLanguage("Related tracks: After Hours", "vi"));
        assertEquals("Bài hát tương tự: Don’t Stop", VietnameseLabels.translateSystemPlaylistForLanguage("Related Tracks: Don’t Stop", "vi"));
        // Normal user/artist playlist titles must never be altered
        assertEquals("Home", VietnameseLabels.translateSystemPlaylistForLanguage("Home", "vi"));
        assertEquals("All", VietnameseLabels.translateSystemPlaylistForLanguage("All", "vi"));
        assertEquals("Road trip", VietnameseLabels.translateSystemPlaylistForLanguage("Road trip", "vi"));
        assertEquals("Minh's Picks", VietnameseLabels.translateSystemPlaylistForLanguage("Minh's Picks", "vi"));
        assertEquals("Minh’s Picks", VietnameseLabels.translateSystemPlaylistForLanguage("Minh’s Picks", "vi"));
        assertEquals("Your Mixtape", VietnameseLabels.translateSystemPlaylistForLanguage("Your Mixtape", "vi"));
    }

    private static void translatesSearchTabsAndActions() {
        assertEquals("Tất cả", VietnameseLabels.translateForLanguage("All", "vi"));
        assertEquals("Bài hát", VietnameseLabels.translateForLanguage("Tracks", "vi"));
        assertEquals("Hồ sơ", VietnameseLabels.translateForLanguage("Profiles", "vi"));
        assertEquals("Xem tất cả", VietnameseLabels.translateForLanguage("See all", "vi"));
        assertEquals("Tất cả thể loại", VietnameseLabels.translateForLanguage("All Genres", "vi"));
        assertEquals("TẤT CẢ THỂ LOẠI", VietnameseLabels.translateForLanguage("ALL GENRE", "vi"));
        assertEquals("DS phát", VietnameseLabels.translateChoiceForLanguage("Playlists", "vi"));
        assertEquals("DS phát", VietnameseLabels.translateChoiceForLanguage("PLAYLISTS", "vi"));
        assertEquals("Danh sách phát", VietnameseLabels.translateForLanguage("Playlists", "vi"));
        assertEquals("Playlists", VietnameseLabels.translateChoiceForLanguage("Playlists", "en"));
        assertEquals("Tìm hiểu thêm", VietnameseLabels.translateForLanguage("Learn more", "vi"));
        assertEquals("Chi tiết", VietnameseLabels.translateForLanguage("Details", "vi"));
        assertEquals("Bắt đầu nghe", VietnameseLabels.translateForLanguage("Start listening", "vi"));
        assertEquals("Bài hát đã thích", VietnameseLabels.translateForLanguage("Liked tracks", "vi"));
        assertEquals("Thể loại & Tâm trạng", VietnameseLabels.translateForLanguage("Genres & Moods", "vi"));
        assertEquals("Bạn chung", VietnameseLabels.translateForLanguage("Mutual", "vi"));
        assertEquals("Bài hát đang bán của tôi", VietnameseLabels.translateForLanguage("My tracks for sale", "vi"));
        assertEquals("Xem trong Bộ sưu tập", VietnameseLabels.translateForLanguage("View in Collection", "vi"));
        assertEquals("Trạm nghệ sĩ", VietnameseLabels.translateForLanguage("Artist Station", "vi"));
        assertEquals("Trạm bài hát", VietnameseLabels.translateForLanguage("Track Station", "vi"));
        assertEquals("Sắp xếp theo", VietnameseLabels.translateForLanguage("Sort by", "vi"));
        assertEquals("Tiêu chuẩn", VietnameseLabels.translateForLanguage("Standard", "vi"));
        assertEquals("Cao cấp", VietnameseLabels.translateForLanguage("Premium", "vi"));
    }

    private static void assertEquals(String expected, String value) {
        if (!java.util.Objects.equals(expected, value)) throw new AssertionError(expected + " != " + value);
    }
    private static void assertNull(String value) { assertEquals(null, value); }
    private static void translatesRussianOnlyInRussian() {
        assertEquals("В тренде", RussianLabels.translateForLanguage("Trending", "ru"));
        assertEquals("Trending", RussianLabels.translateForLanguage("Trending", "vi"));
        assertEquals("Плейлисты", RussianLabels.translateChoiceForLanguage("Playlists", "ru"));
        assertEquals("Микс для Tên", RussianLabels.translateSystemPlaylistForLanguage("Mixed for Tên", "ru"));
        assertEquals("My Track", RussianLabels.translateForLanguage("My Track", "ru"));
        assertNull(RussianLabels.translateForLanguage(null, "ru"));
    }

    public static void main(String[] args) {
        translatesRussianOnlyInRussian();
        translatesOnlyVietnameseUiLabels();
        preservesUnrecognizedContentAndSuffixes();
        normalizesCurlyApostrophesAndSduiHeaders();
        translatesSduiReasonBadges();
        translatesSystemPlaylistTitlesSafely();
        translatesSearchTabsAndActions();
    }
}
