package haodh;
public final class ReaderAnchorTest {
    private static void check(boolean ok) { if (!ok) throw new AssertionError(); }
    public static void main(String[] args) {
        String left = "Đây là đoạn văn mở đầu với nội dung không thay đổi và đủ dài.\n";
        String middle = "Một câu cần được biên tập cho mạch lạc hơn.\n";
        String right = "Đây là đoạn văn kết thúc với nội dung giữ nguyên cho người đọc.\n";
        String source = left + middle + right;
        String edited = left + "Câu đã sửa.\n" + right;
        int point = source.indexOf(right) + 28;
        check(ReaderAnchor.align(source, edited, point, 0) == edited.indexOf(right) + 28);
        check(ReaderAnchor.align(source, source, point, 0) == point);
        check(ReaderAnchor.align("aaaaaaaa", "bbbbbbbb", 4, 3) == 3);
        check(ReaderAnchor.align(source, "", point, 999) == 0);
        Object reader = new Object();
        ReaderAnchor.remember(reader, 1, source);
        check(ReaderAnchor.map(reader, 2, edited, point, source.length(), 7) == 7);
        check(ReaderAnchor.map(new Object(), 1, edited, point, source.length(), 7) == 7);
        check(ReaderAnchor.map(reader, 1, edited, point, 99, 7) == 7);
        for (int i = 2; i <= 9; i++) ReaderAnchor.remember(reader, i, source);
        check(!ReaderAnchor.hasSource(reader, 1));
        System.out.println("ReaderAnchor: 8 checks passed");
    }
}
