package me.toidicakhia.extension.tdtu.m3e.data;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Bilingual ("vi" default, "en" secondary) UI copy dictionary for the Material 3 Expressive UI.
 * Pure Java, zero emoji characters, zero untranslated raw keys.
 */
@SuppressWarnings("unused")
public final class TdtuM3eStrings {

    public static final String LANG_VI = "vi";
    public static final String LANG_EN = "en";

    private static final Locale VI_LOCALE = new Locale("vi", "VN");
    private static volatile String currentLang = LANG_VI;

    private static final Map<String, String> VI = new HashMap<>(256);
    private static final Map<String, String> EN = new HashMap<>(256);

    static {
        // Brand & Navigation
        put("nav_today", "Home", "Home");
        put("nav_schedule", "Lịch học", "Schedule");
        put("nav_exams", "Lịch thi", "Exams");
        put("nav_notices", "Thông báo", "Notices");
        put("nav_me", "Cá nhân", "Me");
        put("fab_student_id", "Thẻ sinh viên", "Student ID");
        put("fab_refresh", "Làm mới", "Refresh");
        put("classic_return_pill", "Giao diện cổ điển", "Classic UI");

        // Common states & actions
        put("loading", "Đang tải...", "Loading...");
        put("refreshing", "Đang làm mới...", "Refreshing...");
        put("retry", "Thử lại", "Retry");
        put("cancel", "Hủy", "Cancel");
        put("confirm", "Xác nhận", "Confirm");
        put("close", "Đóng", "Close");
        put("back", "Quay lại", "Back");
        put("copied", "Đã sao chép", "Copied");
        put("open_browser", "Mở trình duyệt", "Open in browser");
        put("search", "Tìm kiếm", "Search");
        put("view_all", "Xem tất cả", "View all");
        put("details", "Chi tiết", "Details");
        put("empty_data", "Không có dữ liệu", "No data available");
        put("error_generic", "Không thể tải dữ liệu. Vui lòng thử lại.", "Could not load data. Please try again.");
        put("error_network", "Lỗi kết nối mạng. Kiểm tra Internet và thử lại.", "Network error. Check your connection and try again.");
        put("error_unauthorized", "Phiên đăng nhập đã hết hạn. Vui lòng đăng nhập lại.", "Session expired. Please sign in again.");
        put("error_title_offline", "Không có kết nối mạng", "No internet connection");
        put("error_title_timeout", "Máy chủ TDTU không phản hồi", "TDTU server timed out");
        put("error_title_server", "Máy chủ TDTU đang gián đoạn", "TDTU server unavailable");
        put("error_title_generic", "Không thể tải dữ liệu", "Couldn't load data");
        put("error_timeout", "Máy chủ TDTU phản hồi quá chậm. Vui lòng thử lại sau.", "TDTU server took too long to respond. Please try again later.");
        put("error_server_down", "Máy chủ TDTU đang bảo trì hoặc quá tải (HTTP %d). Vui lòng thử lại sau.", "TDTU server is down or under maintenance (HTTP %d). Please try again later.");
        put("error_server_unreachable", "Không thể kết nối máy chủ TDTU. Máy chủ có thể đang bảo trì.", "Unable to reach TDTU server. It may be temporarily down.");
        put("error_rate_limited", "Quá nhiều yêu cầu. Vui lòng đợi một lát rồi thử lại.", "Too many requests. Please wait a moment and try again.");
        put("error_ssl", "Lỗi bảo mật kết nối HTTPS. Kiểm tra ngày giờ thiết bị hoặc Wi-Fi.", "Secure HTTPS connection failed. Check device date/time or Wi-Fi.");
        put("error_captive_portal", "Mạng Wi-Fi yêu cầu đăng nhập hoặc máy chủ trả về trang lỗi.", "Wi-Fi sign-in required or server returned an error page.");
        put("error_cached_fallback_fmt", "Đang xem dữ liệu đã lưu · %s", "Showing cached data · %s");
        put("today", "Hôm nay", "Today");
        put("tomorrow", "Ngày mai", "Tomorrow");
        put("unknown", "Chưa cập nhật", "Not available");

        // Today screen
        put("today_greeting_morning", "Chào buổi sáng", "Good morning");
        put("today_greeting_afternoon", "Chào buổi chiều", "Good afternoon");
        put("today_greeting_evening", "Chào buổi tối", "Good evening");
        put("today_greeting_guest", "Khách tham quan", "Guest");
        put("today_hero_ongoing", "Đang diễn ra", "In progress");
        put("today_hero_upcoming", "Sắp tới", "Up next");
        put("today_hero_free", "Hôm nay không có lịch học", "No classes today");
        put("today_hero_free_sub", "Nghỉ ngơi hoặc xem lịch các ngày sắp tới.", "Enjoy your day or check upcoming classes.");
        put("today_hero_done", "Đã hoàn thành lịch học hôm nay", "Done for today");
        put("today_hero_done_sub", "Tất cả các buổi học hôm nay đã kết thúc.", "All classes scheduled for today have ended.");
        put("today_minutes_left", "Còn %d phút", "%d min left");
        put("today_minutes_until", "Bắt đầu sau %d phút", "Starts in %d min");
        put("today_hours_until", "Bắt đầu sau %d giờ %d phút", "Starts in %dh %dm");
        put("today_period_range", "Tiết %d–%d", "P%d–%d");
        put("today_period_single", "Tiết %d", "P%d");
        put("today_next_day_title", "Buổi học tiếp theo", "Next class day");
        put("today_quick_actions", "Truy cập nhanh", "Quick access");
        put("today_quick_edit", "Tùy chỉnh", "Edit");
        put("today_quick_edit_title", "Tùy chỉnh truy cập nhanh", "Customize quick access");
        put("today_quick_edit_hint", "Bật/tắt và sắp xếp lối tắt hiển thị ở màn hình Home", "Toggle and reorder shortcuts shown on Home");
        put("today_quick_reset", "Mặc định", "Reset");
        put("today_quick_min_one", "Cần giữ lại ít nhất 1 lối tắt", "Keep at least 1 shortcut enabled");
        put("today_quick_done", "Xong", "Done");
        put("today_guest_banner_title", "Đang ở chế độ khách", "Browsing as guest");
        put("today_guest_banner_sub", "Đăng nhập để xem lịch học, lịch thi, học phí và thẻ sinh viên.", "Sign in to view your schedule, exams, tuition, and student ID.");
        put("today_guest_sign_in", "Đăng nhập", "Sign in");

        // Schedule & Week Grid
        put("schedule_title", "Thời khóa biểu", "Timetable");
        put("schedule_view_day", "Ngày", "Day");
        put("schedule_view_week", "Tuần", "Week");
        put("schedule_view_agenda", "Lịch trình", "Agenda");
        put("schedule_view_grid", "Lưới ca", "Shift grid");
        put("schedule_view_grid_plain", "Lưới", "Grid");
        put("schedule_scope_day", "Ngày", "Day");
        put("schedule_grid_fullscreen", "Toàn màn hình", "Fullscreen");
        put("schedule_grid_exit_fullscreen", "Thu nhỏ", "Exit fullscreen");
        put("schedule_grid_fit_week", "Vừa tuần", "Fit week");
        put("schedule_grid_scroll_week", "Phóng to", "Scroll");
        put("schedule_all_week", "Cả tuần", "All week");
        put("schedule_shift_label", "Ca %d", "Shift %d");
        put("schedule_shift_range", "Ca %d–%d", "Shift %d–%d");
        put("schedule_shift_header", "Ca", "Shift");
        put("term_auto_resolved", "Tự động · %s", "Auto · %s");
        put("term_auto_option", "Tự động", "Auto");
        put("schedule_search_hint", "Tìm môn, mã môn hoặc phòng...", "Search course, code, or room...");
        put("schedule_filter_hide_absent", "Ẩn báo vắng", "Hide absent");
        put("schedule_filter_room_hints", "Gợi ý phòng", "Room hints");
        put("schedule_filter_conflicts", "Chỉ trùng lịch", "Conflicts only");
        put("schedule_filter_empty", "Không có buổi học nào khớp bộ lọc", "No classes match your filter");
        put("schedule_conflict_badge", "Trùng lịch", "Conflict");
        put("schedule_conflict_banner", "Phát hiện %d cặp trùng giờ học", "%d overlapping class pairs");
        put("schedule_exam_clash_badge", "Trùng lịch thi: %s (%s–%s)", "Exam clash: %s (%s–%s)");
        put("schedule_class_clash_badge", "Trùng lịch học: %s (%s–%s)", "Class clash: %s (%s–%s)");
        put("schedule_live_badge", "Đang học", "Live");
        put("schedule_next_badge", "Sắp tới", "Next");
        put("schedule_detail_time", "Giờ học", "Time");
        put("schedule_detail_shift", "Ca học", "Shift");
        put("schedule_detail_date", "Ngày", "Date");
        put("schedule_detail_color", "Màu môn học", "Subject color");
        put("schedule_detail_color_auto", "Tự động", "Auto");
        put("schedule_detail_online", "Trực tuyến", "Online");
        put("schedule_term_picker", "Chọn học kỳ", "Select semester");
        put("schedule_status_regular", "Chính khóa", "Regular");
        put("schedule_status_makeup", "Học bù", "Makeup");
        put("schedule_status_absent", "Báo vắng", "Absent");
        put("schedule_group_label", "Nhóm %s", "Group %s");
        put("schedule_empty_day", "Không có lịch học trong ngày này", "No classes scheduled for this day");
        put("schedule_empty_week", "Không có lịch học trong tuần này", "No classes scheduled for this week");
        put("schedule_session_morning", "Sáng", "Morning");
        put("schedule_session_afternoon", "Chiều", "Afternoon");
        put("schedule_session_evening", "Tối", "Evening");
        put("day_mon_short", "T2", "Mon");
        put("day_tue_short", "T3", "Tue");
        put("day_wed_short", "T4", "Wed");
        put("day_thu_short", "T5", "Thu");
        put("day_fri_short", "T6", "Fri");
        put("day_sat_short", "T7", "Sat");
        put("day_sun_short", "CN", "Sun");
        put("day_mon_full", "Thứ Hai", "Monday");
        put("day_tue_full", "Thứ Ba", "Tuesday");
        put("day_wed_full", "Thứ Tư", "Wednesday");
        put("day_thu_full", "Thứ Năm", "Thursday");
        put("day_fri_full", "Thứ Sáu", "Friday");
        put("day_sat_full", "Thứ Bảy", "Saturday");
        put("day_sun_full", "Chủ Nhật", "Sunday");

        // Exams
        put("exams_title", "Lịch thi", "Exam Schedule");
        put("exams_term_picker", "Chọn học kỳ thi", "Select exam semester");
        put("exams_countdown_today", "Thi hôm nay", "Today");
        put("exams_countdown_tomorrow", "Ngày mai", "Tomorrow");
        put("exams_countdown_in_days", "Còn %d ngày", "In %d days");
        put("exams_countdown_passed", "Đã thi", "Passed");
        put("exams_duration_min", "%d phút", "%d min");
        put("exams_stt", "STT %s", "No. %s");
        put("exams_empty", "Chưa có lịch thi cho học kỳ này", "No exams scheduled for this semester");
        put("exams_time_header", "Giờ", "Time");
        put("exams_all_term", "Tất cả", "All");
        put("exams_empty_day", "Không có lịch thi trong ngày này", "No exams scheduled for this day");
        put("exams_empty_week", "Không có lịch thi trong tuần này", "No exams scheduled for this week");
        put("exams_jump_next_week", "Tuần thi gần nhất", "Next exam week");
        put("exams_jump_short", "Gần nhất", "Nearest");
        put("exams_date_tbd", "Chưa có ngày thi", "Date TBD");
        put("exams_time_tbd", "Chưa có giờ thi", "Time TBD");
        put("exams_overlap_banner", "Phát hiện %d cặp trùng giờ thi", "%d overlapping exam pairs");
        put("exams_upcoming_count", "%d môn sắp thi", "%d upcoming exams");
        put("exams_filter_all", "Tất cả", "All");
        put("exams_filter_midterm", "Giữa kỳ", "Midterm");
        put("exams_filter_final", "Cuối kỳ", "Final");
        put("exams_filter_second_final", "CK lần 2", "2nd Final");

        // Notices & Article Reader
        put("notices_title", "Thông báo", "Notices");
        put("notices_tab_latest", "Mới nhất", "Latest");
        put("notices_tab_important", "Quan trọng", "Important");
        put("notices_tab_all", "Tất cả", "All");
        put("notices_tab_news", "Tin tức", "News");
        put("notices_topic_all", "Tất cả", "All");
        put("notices_topic_latest", "Mới nhất", "Latest");
        put("notices_topic_picker_title", "Chủ đề thông báo", "Notice topics");
        put("notices_topic_picker_cd", "Chọn chủ đề thông báo", "Choose notice topic");
        put("notices_topic_all_sub", "Tất cả danh mục thông báo", "All notice categories");
        put("notices_topic_latest_sub", "Thông báo mới đăng gần đây", "Most recently posted");
        put("notices_topic_count_fmt", "%d thông báo", "%d notices");
        put("notices_topic_count_unread_fmt", "%1$d thông báo · %2$d chưa đọc", "%1$d notices · %2$d unread");
        put("notices_topic_more_fmt", "Tất cả (%d)", "All (%d)");
        put("notices_load_more", "Tải thêm thông báo cũ", "Load older notices");
        put("notices_badge_important", "Quan trọng", "Important");
        put("notices_mark_all_done", "Đã đánh dấu tất cả là đã đọc", "All notifications marked as read");
        put("notices_empty_latest", "Không có thông báo mới", "No latest notices");
        put("notices_empty_important", "Không có thông báo quan trọng", "No important notices");
        put("notices_empty_all", "Không có thông báo nào", "No notices available");
        put("notices_empty_inbox", "Hộp thư thông báo trống", "Your inbox is empty");
        put("notices_attachments", "Tệp đính kèm", "Attachments");
        put("news_title", "Tin tức", "News");
        put("news_featured_badge", "Nổi bật", "Featured");
        put("news_more_stories", "Tin mới khác", "More stories");
        put("news_read_cta", "Đọc bài", "Read");
        put("news_load_more", "Tải thêm tin tức", "Load more news");
        put("news_empty", "Chưa có tin tức nào", "No news articles available");
        put("news_toggle_title", "Hiển thị Tin tức TDTU", "Show TDTU News");
        put("news_toggle_sub", "Hiện mục Tin tức kèm ảnh trên Home và Thông báo", "Show photo News in Home and Notices");
        put("reader_title", "Nội dung", "Article");
        put("reader_empty", "Bài viết chưa có nội dung hiển thị.", "No content available for this article.");
        put("reader_open_attachment", "Mở tệp", "Open file");

        // Campus Hub
        put("campus_title", "Tiện ích sinh viên", "Campus Hub");
        put("campus_tile_student_id", "Thẻ sinh viên", "Student ID");
        put("campus_tile_student_id_sub", "Mã QR & mã vạch", "QR & barcode pass");
        put("campus_tile_tuition", "Học phí", "Tuition");
        put("campus_tile_tuition_sub", "Công nợ & biên lai", "Balance & receipts");
        put("campus_tile_drl", "Điểm rèn luyện", "Training Score");
        put("campus_tile_drl_sub", "ĐRL & hoạt động", "DRL & activities");
        put("campus_tile_profile", "Hồ sơ sinh viên", "Full Profile");
        put("campus_tile_profile_sub", "Lý lịch & quyết định", "Records & decisions");
        put("campus_tile_handbook", "Sổ tay sinh viên", "Handbook");
        put("campus_tile_handbook_sub", "Quy định & hướng dẫn", "Guides & policies");
        put("campus_tile_regulations", "Quy chế đào tạo", "Regulations");
        put("campus_tile_regulations_sub", "Văn bản PDF", "Official documents");
        put("campus_tile_moodle", "ELearning - Skills", "ELearning - Skills");
        put("campus_tile_moodle_sub", "Khóa học trực tuyến", "Enrolled courses");
        put("handbook_title", "Sổ tay sinh viên", "Student Handbook");
        put("handbook_empty", "Chưa có dữ liệu sổ tay", "No handbook sections available");
        put("handbook_toc", "Mục lục", "Table of contents");
        put("handbook_open_link", "Mở liên kết", "Open link");
        put("regulations_title", "Quy chế - Quy định", "Regulations & Policies");
        put("regulations_empty", "Chưa có văn bản quy chế", "No regulations available");
        put("regulations_download", "Tải / Mở văn bản", "Open document");
        put("moodle_title", "ELearning - Skills", "ELearning - Skills");
        put("moodle_empty", "Không tìm thấy khóa học ELearning nào", "No ELearning courses found");
        put("moodle_open", "Mở trên trình duyệt", "Open in browser");

        // Tuition & Account Ledger
        put("tuition_title", "Học phí", "Tuition");
        put("tuition_term_picker", "Chọn học kỳ học phí", "Select billing semester");
        put("tuition_tab_tuition", "Học phí", "Tuition");
        put("tuition_tab_details", "Chi tiết", "Items");
        put("tuition_tab_payments", "Thanh toán", "Payments");
        put("tuition_tab_ledger", "Biến động TK", "Ledger");
        put("tuition_main_info", "Thông tin chính", "Summary");
        put("tuition_prev_debt", "Nợ kỳ trước", "Previous pending charges");
        put("tuition_semester_fee", "Học phí học kỳ", "Semester tuition");
        put("tuition_total_payable", "Tổng HP phải nộp", "Total tuition payable");
        put("tuition_total_paid", "Tổng học phí đã nộp", "Total tuition paid");
        put("tuition_remaining_payable", "Số tiền còn phải nộp", "Remaining balance");
        put("tuition_overpaid_status", "Nộp dư (tín dụng)", "Overpaid credit");
        put("tuition_overpaid_sub", "Số tiền dư sẽ được giữ cho kỳ tiếp theo hoặc hoàn theo quy định Phòng Tài chính.", "Credit balance is carried over or refunded per Finance Office policy.");
        put("tuition_overdue_badge", "Quá hạn", "Overdue");
        put("tuition_note", "Ghi chú", "Note");
        put("tuition_updated_fmt", "Cập nhật: %s", "Updated: %s");
        put("tuition_deadline_fmt", "Thời hạn: %1$s – %2$s", "Window: %1$s – %2$s");
        put("tuition_billed_courses_title", "Danh sách môn đã tính học phí trong học kỳ", "Courses included in semester tuition");
        put("tuition_unbilled_courses_title", "Môn chưa tính học phí trong học kỳ", "Courses not yet billed this semester");
        put("tuition_course_count_fmt", "%d môn", "%d courses");
        put("tuition_semester_subtotal", "Tổng tiền (HỌC PHÍ HỌC KỲ)", "Total (Semester Tuition)");
        put("tuition_reg_date_fmt", "Đăng ký: %s", "Registered: %s");
        put("tuition_payment_history_title", "Lịch sử thanh toán", "Payment history");
        put("tuition_tx_code_fmt", "Mã GD: %s", "Tx ID: %s");
        put("tuition_payment_batches_title", "Chi phí khác & Đợt thanh toán", "Other charges & payment batches");
        put("tuition_payment_guide_title", "Hướng dẫn thanh toán", "Payment methods");
        put("tuition_notice_title", "Lưu ý", "Notice");
        put("tuition_open_portal", "Mở Cổng thông tin sinh viên", "Open Student Portal");
        put("tuition_empty_courses", "Chưa có môn học nào được tính học phí trong học kỳ này", "No billed courses for this semester yet");
        put("tuition_empty_unbilled", "Không có môn nào chưa tính học phí", "No unbilled courses for this semester");
        put("tuition_empty_payments", "Chưa có giao dịch thanh toán nào trong học kỳ này", "No payment receipts for this semester");
        put("tuition_empty_batches", "Không có khoản chi phí khác hoặc đợt thanh toán nào", "No other charges or payment batches");
        put("tuition_hub_credit_fmt", "Dư %s", "Credit %s");
        put("tuition_total_fee", "Tổng học phí", "Total fee");
        put("tuition_paid", "Đã thanh toán", "Paid");
        put("tuition_remaining", "Còn lại", "Remaining");
        put("tuition_discount", "Miễn giảm", "Discount");
        put("tuition_credits_fmt", "%s tín chỉ", "%s credits");
        put("tuition_status_paid", "Đã hoàn tất", "Paid in full");
        put("tuition_empty_summary", "Không có dữ liệu học phí cho học kỳ này", "No tuition summary for this semester");
        put("ledger_balance", "Số dư", "Balance");
        put("ledger_empty", "Chưa có biến động tài khoản", "No account transactions found");

        // DRL (Training Score)
        put("drl_title", "Điểm rèn luyện", "Training Score");
        put("drl_term_picker", "Chọn học kỳ ĐRL", "Select DRL semester");
        put("drl_categories_title", "Chi tiết theo mục", "Category breakdown");
        put("drl_activities_title", "Hoạt động đã tham gia", "Participated activities");
        put("drl_empty", "Chưa có dữ liệu điểm rèn luyện", "No training score data available");
        put("drl_empty_activities", "Không có hoạt động trong học kỳ này", "No activities recorded for this semester");
        put("drl_out_of_100", "/ 100 điểm", "/ 100 pts");

        // Full Profile
        put("profile_title", "Hồ sơ sinh viên", "Student Profile");
        put("profile_section_dual_major", "Chuyên ngành 2", "Second major");
        put("profile_mssv", "MSSV", "Student ID");
        put("profile_full_name", "Họ và tên", "Full name");
        put("profile_full_name_en", "Tên tiếng Anh", "English name");
        put("profile_dob", "Ngày sinh", "Date of birth");
        put("profile_gender", "Giới tính", "Gender");
        put("profile_cccd", "CCCD / CMND", "National ID");
        put("profile_class", "Lớp", "Class");
        put("profile_faculty", "Khoa", "Faculty");
        put("profile_major", "Ngành", "Major");
        put("profile_specialization", "Chuyên ngành", "Specialization");
        put("profile_system", "Hệ đào tạo", "Education system");
        put("profile_cohort", "Khóa / Năm vào trường", "Cohort year");
        put("profile_email", "Email trường", "University email");
        put("profile_personal_email", "Email cá nhân", "Personal email");
        put("profile_phone", "Điện thoại", "Phone");
        put("profile_address", "Địa chỉ", "Address");
        put("profile_dorm", "Phòng KTX", "Dorm room");
        put("profile_family_birth_year", "Năm sinh: %s", "Born: %s");
        put("profile_decision_reason", "Lý do: %s", "Reason: %s");
        put("profile_empty_family", "Chưa có thông tin gia đình", "No family records");
        put("profile_empty_decisions", "Chưa có quyết định nào", "No decisions on record");

        // Student ID Pass
        put("id_pass_title", "Thẻ sinh viên số", "Digital Student ID");
        put("id_pass_barcode_tab", "Mã vạch", "Barcode");
        put("id_pass_qr_refresh", "Làm mới mã QR", "Refresh QR");
        put("id_pass_qr_error", "Không thể tải mã QR. Chạm để thử lại.", "Could not load QR code. Tap to retry.");
        put("id_pass_brightness_hint", "Đang tăng độ sáng để dễ quét", "Brightness boosted for scanning");
        put("id_pass_offline_hint", "Mã vạch MSSV hoạt động ngoại tuyến", "MSSV barcode works offline");
        put("id_pass_copy_mssv", "Sao chép MSSV", "Copy Student ID");

        // Login & Guest
        put("login_subtitle", "Đăng nhập bằng tài khoản TDTU của bạn", "Sign in with your TDTU account");
        put("login_mssv_label", "Mã số sinh viên (MSSV)", "Student ID (MSSV)");
        put("login_mssv_hint", "Ví dụ: 52100001", "Example: 52100001");
        put("login_password_label", "Mật khẩu", "Password");
        put("login_password_hint", "Nhập mật khẩu cổng sinh viên", "Enter portal password");
        put("login_show_password", "Hiện mật khẩu", "Show password");
        put("login_hide_password", "Ẩn mật khẩu", "Hide password");
        put("login_submit", "Đăng nhập", "Sign in");
        put("login_submitting", "Đang đăng nhập...", "Signing in...");
        put("login_continue_guest", "Tiếp tục với tư cách khách", "Continue as guest");
        put("login_error_empty", "Vui lòng nhập đầy đủ MSSV và mật khẩu.", "Please enter both Student ID and password.");
        put("login_error_failed", "Đăng nhập thất bại. Vui lòng kiểm tra thông tin.", "Sign in failed. Please check your credentials.");
        put("login_required_title", "Yêu cầu đăng nhập", "Sign in required");
        put("login_required_sub", "Đăng nhập bằng tài khoản TDTU để truy cập mục này.", "Sign in with your TDTU account to access this feature.");
        put("logout_action", "Đăng xuất", "Sign out");
        put("logout_confirm_title", "Đăng xuất tài khoản?", "Sign out?");
        put("logout_confirm_msg", "Dữ liệu phiên và bộ nhớ đệm trên thiết bị sẽ được xóa.", "Session tokens and cached account data will be cleared.");

        // Me & Theme Studio
        put("me_theme_light", "Sáng", "Light");
        put("me_theme_dark", "Tối", "Dark");
        put("me_clear_cache_sub", "Làm mới toàn bộ dữ liệu ngoại tuyến", "Clear all cached offline data");
        put("me_switch_classic", "Về giao diện cổ điển", "Return to Classic UI");
        put("me_switch_classic_sub", "Mở lại ứng dụng TDTU Student gốc", "Switch back to the original Flutter app");
        put("me_section_settings", "Cài đặt & Ứng dụng", "Settings & App");
        put("me_patches_sub", "Giao diện M3E, bảng màu, tùy chỉnh & bản vá", "M3E design, themes, customization & patches");
        put("blur_title", "Hiệu ứng làm mờ", "Blur effects");
        put("blur_sub", "Độ mờ nền cho bảng chọn, thanh điều hướng và lớp phủ", "Backdrop blur for sheets, nav bar, and overlays");
        put("blur_off", "Tắt", "Off");
        put("blur_subtle", "Nhẹ", "Subtle");
        put("blur_medium", "Vừa", "Medium");
        put("blur_strong", "Mạnh", "Strong");
        put("blur_off_sub", "Bề mặt đặc, không làm mờ nền", "Solid surfaces, no backdrop blur");
        put("blur_subtle_sub", "Kính mờ nhẹ, giữ độ sắc nét cao", "Light frosted tint with high crispness");
        put("blur_medium_sub", "Cân bằng hiệu ứng kính và độ tương phản", "Balanced frosted glass and contrast");
        put("blur_strong_sub", "Làm mờ sâu phong cách Expressive", "Deep Expressive backdrop blur");
        put("me_refresh_all", "Làm mới toàn bộ dữ liệu", "Refresh All Data");
        put("me_logout_sub", "Xóa phiên hiện tại và về màn đăng nhập", "Clear current session and return to sign in");
        put("me_mask_avatar_title", "Ẩn ảnh đại diện ở tab Cá nhân", "Hide profile photo in Me tab");
        put("me_mask_avatar_sub", "Hiện chữ viết tắt ở tab Cá nhân (Thẻ sinh viên vẫn hiện ảnh)", "Show initials on the Me tab (full Student ID card unchanged)");

        // QR Scanner
        put("qr_scanner_title", "Quét mã QR", "QR Scanner");
        put("qr_scanner_guideline", "Đưa mã QR hoặc mã vạch vào khung để quét", "Align a QR code or barcode inside the frame");
        put("qr_scanner_torch", "Đèn pin", "Flashlight");
        put("qr_scanner_torch_on", "Tắt đèn pin", "Turn off flashlight");
        put("qr_scanner_gallery", "Thư viện", "Gallery");
        put("qr_scanner_enter_code", "Nhập mã", "Enter code");
        put("qr_scanner_my_id", "Thẻ SV", "My ID");
        put("qr_scanner_classic", "Bản cũ", "Classic");
        put("qr_scanner_perm_title", "Cần quyền camera", "Camera access needed");
        put("qr_scanner_perm_sub", "Cho phép dùng camera để quét mã điểm danh và đăng nhập. Bạn vẫn có thể chọn ảnh từ thư viện hoặc nhập mã thủ công.", "Allow camera access to scan attendance and login codes. You can still pick from gallery or enter a code manually.");
        put("qr_scanner_perm_grant", "Cấp quyền camera", "Grant permission");
        put("qr_scanner_no_qr_in_image", "Không tìm thấy mã QR hoặc mã vạch trong ảnh", "No QR code or barcode found in image");
        put("qr_scanner_camera_error", "Không thể mở camera trên thiết bị này", "Could not open camera on this device");
        put("qr_scanner_camera_error_sub", "Bạn vẫn có thể quét từ thư viện ảnh, nhập mã điểm danh, hoặc mở bản cũ.", "You can still scan from gallery, enter an attendance code, or open classic mode.");
        put("qr_scanner_scan_again", "Quét lại", "Scan again");
        put("qr_scanner_processing", "Đang xử lý...", "Processing...");
        put("qr_result_title", "Kết quả quét", "Scan result");
        put("qr_result_open_portal", "Mở cổng TDTU", "Open TDTU Portal");
        put("qr_result_confirm_login", "Xác nhận đăng nhập", "Confirm login");
        put("qr_result_reject_login", "Từ chối", "Reject");
        put("qr_result_check_in", "Điểm danh", "Check in");
        put("qr_result_open_classic", "Mở bản cũ", "Open classic");
        put("qr_result_copy", "Sao chép", "Copy");
        put("qr_result_device", "Thiết bị", "Device");
        put("qr_result_location", "Vị trí", "Location");
        put("qr_result_time", "Thời gian", "Time");
        put("qr_result_code", "Mã", "Code");
        put("qr_result_login_confirmed", "Đã xác nhận đăng nhập", "Login confirmed");
        put("qr_result_login_rejected", "Đã từ chối đăng nhập", "Login rejected");
        put("qr_result_checkin_success", "Điểm danh thành công", "Checked in successfully");
        put("qr_result_kind_portal", "Liên kết TDTU", "TDTU Portal link");
        put("qr_result_kind_login", "Đăng nhập web", "Web login QR");
        put("qr_result_kind_attendance", "Mã điểm danh", "Attendance code");
        put("qr_result_kind_external", "Liên kết ngoài", "External link");
        put("qr_result_kind_text", "Văn bản", "Plain text");
        put("qr_result_external_warning", "Liên kết này nằm ngoài tên miền tdtu.edu.vn và sẽ mở bằng trình duyệt ngoài.", "This link is outside tdtu.edu.vn and will open in your external browser.");
        put("qr_code_input_title", "Nhập mã điểm danh", "Enter attendance code");
        put("qr_code_input_hint", "Nhập mã PIN hoặc nội dung QR", "Enter PIN or QR content");

        // Phase 2 accessibility, localization & status additions
        put("cd_quick_actions", "Thao tác nhanh", "Quick actions");
        put("cd_close_quick_actions", "Đóng thao tác nhanh", "Close quick actions");
        put("cd_clear_search", "Xóa tìm kiếm", "Clear search");
        put("cd_return_m3e", "Quay lại giao diện Material 3 Expressive", "Return to Expressive UI");
        put("cd_notifications", "Thông báo", "Notifications");
        put("cd_prev_week", "Tuần trước", "Previous week");
        put("cd_next_week", "Tuần sau", "Next week");
        put("cd_more_options", "Thêm tùy chọn", "More options");
        put("cd_open_in_browser", "Mở trong trình duyệt", "Open in browser");
        put("cd_unread_count", "%d chưa đọc", "%d unread");
        put("cd_tab_pos", "Tab %1$d trên %2$d", "Tab %1$d of %2$d");
        put("exam_seat", "STT", "Seat");
        put("major_1", "CN1", "M1");
        put("major_2", "CN2", "M2");
        put("floor_prefix", "T", "F");
        put("none_label", "Không có", "None");
        put("cached_offline_hint", "Đang xem dữ liệu bộ nhớ đệm", "Showing cached data");
        put("search_no_results", "Không tìm thấy kết quả phù hợp", "No matching results");
        put("qr_perm_settings_cta", "Mở cài đặt", "Open settings");
        put("qr_perm_permanent_msg", "Quyền camera đã bị từ chối. Mở Cài đặt ứng dụng để cấp lại quyền quét mã QR.", "Camera permission was denied. Open App Settings to enable QR scanning.");
        put("qr_gallery_read_error", "Không đọc được ảnh này", "Could not read this image");
        put("qr_decoder_error", "Không khởi tạo được bộ giải mã QR", "Could not start QR decoder");
        put("schedule_grid_fullscreen_short", "Rộng", "Full");
        put("drl_term_points", "Điểm rèn luyện", "Training score");
        put("credits_short", "TC", "cr");
        put("tuition_none_due", "Không có công nợ", "No balance due");
        put("unread_label", "Chưa đọc", "Unread");
        put("patches_active_summary", "%1$d/%2$d bản vá đang hoạt động", "%1$d of %2$d runtime patches active");

        // Pull-to-refresh & DRL category grouping
        put("pull_to_refresh", "Kéo xuống để làm mới", "Pull down to refresh");
        put("release_to_refresh", "Thả để làm mới", "Release to refresh");
        put("refresh_updated", "Đã cập nhật", "Updated");
        put("drl_cap_badge", "Đạt trần %1$s/%2$s (+%3$s dư)", "Capped %1$s/%2$s (+%3$s extra)");
        put("drl_cap_summary", "Tổng điểm hoạt động: %1$sđ · Tối đa tính %2$sđ (phần vượt không cộng thêm)", "Activity subtotal: %1$s pts · Capped at %2$s pts (excess does not add)");
        put("drl_cat_activities_count", "%d hoạt động", "%d activities");
        put("drl_cat_activity_singular", "1 hoạt động", "1 activity");
        put("drl_cat_empty", "Chưa có hoạt động nào trong mục này", "No activities in this category");
        put("drl_expand_all", "Mở tất cả", "Expand all");
        put("drl_collapse_all", "Thu gọn", "Collapse all");
        put("drl_uncategorized_title", "Hoạt động khác", "Other activities");
        put("drl_cat_fallback_ii", "Học tập & chuyên môn học thuật", "Academic study & scholarly activities");
        put("drl_cat_fallback_iii", "Chấp hành nội quy, quy chế", "Compliance with university regulations");
        put("drl_cat_fallback_iv", "Chính trị, xã hội, văn hóa, thể thao", "Political, cultural, sports & movement");
        put("drl_cat_fallback_v", "Hoạt động cộng đồng & tình nguyện", "Community & volunteer service");
        put("drl_cat_fallback_vi", "Tinh thần tiên phong, gương mẫu", "Leadership & exemplary conduct");
        put("drl_cat_fallback_vii", "Điểm thưởng", "Bonus points");

        // Credits
        put("credits_section", "Ghi công", "Credits");
        put("credits_maintainer_role", "Nhà phát triển chính & người duy trì duy nhất", "Main developer & sole maintainer");
        put("credits_maintainer_badge", "Chính", "Main");
        put("credits_owner_role", "Chủ sở hữu · morphe-app-patches", "Owner · morphe-app-patches");
        put("credits_collaborator_role", "Cộng tác viên · Người duy trì", "Collaborator · Maintainer");
        put("credits_github_title", "GitHub bản vá", "Patch GitHub");
        put("credits_open_failed", "Không thể mở liên kết", "Unable to open link");
        put("credits_discord_copied", "Đã sao chép Discord: %s", "Copied Discord: %s");
        put("credits_copy_badge", "Sao chép", "Copy");

        // ELearning - Skills (Môn Kỹ Năng LMS)
        put("skills_title", "Elearning kỹ năng", "ELearning - Skills");
        put("skills_sub", "Khóa học, học online & điểm danh kỹ năng", "Courses, online lessons & attendance");
        put("skills_qr_cd", "Mã QR điểm danh", "Attendance QR code");
        put("skills_catalog", "Danh sách môn học", "Subject catalog");
        put("skills_my_courses", "Khóa học của tôi", "My courses");
        put("skills_attendance", "Lịch sử điểm danh", "Attendance history");
        put("skills_announcements", "Thông báo", "Announcements");
        put("skills_announcements_empty", "Chưa có thông báo kỹ năng nào", "No skills announcements yet");
        put("skills_catalog_empty", "Không tìm thấy môn kỹ năng nào", "No skills subjects found");
        put("skills_courses_empty", "Bạn chưa đăng ký khóa học kỹ năng nào", "No enrolled skills courses yet");
        put("skills_attendance_empty", "Chưa có dữ liệu điểm danh kỹ năng", "No attendance records yet");
        put("skills_search_hint", "Tìm môn học, mã môn...", "Search subject or code...");
        put("skills_periods_fmt", "%d tiết", "%d periods");
        put("skills_enrolled", "Đã đăng ký", "Enrolled");
        put("skills_group_fmt", "Nhóm %s", "Group %s");
        put("skills_online_until_fmt", "Học online đến %s", "Online until %s");
        put("skills_tab_online", "Học online", "Online");
        put("skills_tab_results", "Kết quả", "Results");
        put("skills_tab_attendance", "Điểm danh", "Attendance");
        put("skills_tab_reports", "Báo cáo", "Reports");
        put("skills_tab_group", "Nhóm", "Group");
        put("skills_tab_info", "Thông tin", "Info");
        put("skills_lessons_empty", "Chưa có bài học trực tuyến", "No online lessons available");
        put("skills_units_empty", "Chưa có nội dung trong bài học này", "No units in this lesson");
        put("skills_results_online", "Học online", "Online study");
        put("skills_results_attendance", "Điểm danh", "Attendance");
        put("skills_results_practice", "Thực hành", "Practice");
        put("skills_results_overall", "Kết quả môn học", "Overall result");
        put("skills_results_empty", "Chưa có kết quả học tập", "No study results available");
        put("skills_reports_empty", "Chưa có yêu cầu nộp báo cáo", "No report submissions yet");
        put("skills_sample_reports", "Báo cáo mẫu", "Sample reports");
        put("skills_ref_docs", "Tài liệu tham khảo", "Reference documents");
        put("skills_group_empty", "Chưa có danh sách nhóm", "No group roster available");
        put("skills_group_leader", "Nhóm trưởng", "Leader");
        put("skills_rules_title", "Quy định môn học", "Course rules");
        put("skills_intro_title", "Giới thiệu khóa học", "Course overview");
        put("skills_open_web", "Mở trên web Elearning kỹ năng", "Open ELearning - Skills web");
        put("skills_open_file", "Mở tệp", "Open file");
        put("skills_watch_video", "Xem video", "Watch video");
        put("skills_moodle_academic", "ELearning học vụ", "Academic ELearning");
        put("skills_course_active", "Đang học", "Active now");
        put("skills_course_upcoming", "Sắp tới", "Upcoming");
        put("skills_course_ended", "Đã kết thúc", "Completed");
        put("skills_course_starts_fmt", "Bắt đầu %s", "Starts %s");
        put("skills_report_not_submitted", "Chưa nộp báo cáo", "Report not submitted");
        put("skills_report_overdue", "Quá hạn nộp báo cáo", "Report overdue");
        put("skills_report_submitted", "Đã nộp báo cáo", "Report submitted");
        put("skills_report_upcoming", "Chưa mở nộp báo cáo", "Submission not open yet");
        put("skills_report_due_fmt", "Hạn nộp: %s", "Due: %s");
        put("skills_report_days_left_fmt", "Còn %d ngày", "%d days left");
        put("skills_report_due_today", "Hạn chót hôm nay", "Due today");
        put("skills_report_late_allowed", "Cho phép nộp trễ", "Late submission allowed");
        put("skills_report_not_submitted_msg", "Bạn chưa tải lên tệp báo cáo thực hành. Hãy mở web Elearning kỹ năng để nộp trước hạn.", "You haven't uploaded your practice report file yet. Open ELearning - Skills web to submit before the deadline.");
        put("skills_report_overdue_msg", "Đã hết hạn nộp báo cáo thực hành. Hãy kiểm tra trạng thái nộp bài trên web Elearning kỹ năng.", "The practice report deadline has passed. Check your submission status on ELearning - Skills web.");
        put("skills_result_why_title", "Lý do chưa đạt", "Why it's not passed yet");
        put("skills_result_reason_practice_unsubmitted", "Thực hành: Bạn chưa nộp tệp báo cáo thực hành.", "Practice: You haven't submitted your practice report file yet.");
        put("skills_result_reason_practice_generic", "Thực hành: Chưa đạt hoặc đang chờ giảng viên chấm báo cáo.", "Practice: Not passed yet or awaiting grading.");
        put("skills_result_reason_online", "Học online: Chưa hoàn thành 100% tiến độ bài học trực tuyến.", "Online study: Online lessons are not 100% completed yet.");
        put("skills_result_reason_attendance", "Điểm danh: Chưa đủ điều kiện điểm danh buổi học tại hội trường.", "Attendance: Hall attendance requirement not met yet.");
        put("skills_result_go_reports", "Xem mục Báo cáo", "Open Reports tab");
        put("skills_result_go_online", "Xem bài học online", "Open Online lessons");
        put("skills_portals_section", "Cổng truy cập web", "Web portals");
        put("skills_web_sub", "Nộp báo cáo, làm bài kiểm tra & khảo sát", "Submit reports, quizzes & surveys");
        put("skills_academic_sub", "Khóa học học vụ E-Learning", "Academic E-Learning courses");

        // Home screen widgets
        put("widget_agenda", "Lịch sắp tới", "Agenda");
        put("widget_month", "Lịch tháng", "Month");
        put("widget_today", "Hôm nay", "Today");
        put("widget_week", "Dải tuần", "Week strip");
        put("widget_countdown", "Đếm ngược", "Countdown");
        put("widget_section", "Widget", "Widgets");
        put("widget_add", "Thêm widget", "Add widget");
        put("widget_add_launcher", "Nhấn giữ màn hình chính, chọn Widget rồi tìm TDTU Student.",
                "Touch and hold the Home screen, choose Widgets, then find TDTU Student.");
        put("field_required", "Không được để trống.", "This field is required.");
        put("widget_save", "Lưu", "Save");
        put("widget_appearance", "Giao diện", "Appearance");
        put("widget_content", "Nội dung", "Content");
        put("widget_bg", "Nền", "Background");
        put("widget_bg_tinted", "Phủ màu", "Tinted");
        put("widget_bg_solid", "Đặc", "Solid");
        put("widget_bg_transparent", "Trong suốt", "None");
        put("widget_opacity", "Độ đậm nền", "Background opacity");
        put("widget_theme", "Chủ đề", "Theme");
        put("widget_theme_app", "Theo app", "Follow app");
        put("widget_theme_light", "Sáng", "Light");
        put("widget_theme_dark", "Tối", "Dark");
        put("widget_show", "Hiển thị", "Show");
        put("widget_show_both", "Tất cả", "All");
        put("widget_show_classes", "Lịch học", "Classes");
        put("widget_show_exams", "Lịch thi", "Exams");
        put("widget_hide_absent", "Ẩn buổi báo vắng", "Hide cancelled classes");
        put("widget_show_month", "Hiện tháng", "Show month");
        put("widget_size", "Cỡ chữ", "Text size");
        put("widget_size_s", "Nhỏ", "Small");
        put("widget_size_m", "Vừa", "Medium");
        put("widget_size_l", "Lớn", "Large");
        put("widget_size_xl", "Rất lớn", "Extra large");
        put("widget_past", "Buổi đã qua", "Past events");
        put("widget_past_dim", "Làm mờ", "Dim");
        put("widget_past_show", "Hiện", "Show");
        put("widget_past_hide", "Ẩn", "Hide");
        put("widget_style", "Kiểu", "Style");
        put("widget_style_cards", "Thẻ", "Cards");
        put("widget_style_classic", "Cổ điển", "Classic");
        put("widget_labels", "Nhãn ngày", "Day labels");
        put("widget_labels_side", "Bên cạnh", "Beside");
        put("widget_labels_inline", "Phía trên", "Above");
        put("widget_density", "Mật độ", "Density");
        put("widget_density_comfortable", "Thoáng", "Comfortable");
        put("widget_density_compact", "Gọn", "Compact");
        put("widget_range", "Khoảng thời gian", "Range");
        put("widget_range_day", "Hôm nay", "Today");
        put("widget_range_week", "7 ngày", "7 days");
        put("widget_range_two_weeks", "14 ngày", "14 days");
        put("widget_range_month", "30 ngày", "30 days");
        put("widget_range_this_week", "Hết tuần này", "Rest of this week");
        put("widget_range_this_month", "Hết tháng này", "Rest of this month");
        put("widget_keep_today", "Luôn hiện hôm nay", "Always show today");
        put("widget_empty_days", "Hiện ngày trống", "Show empty days");
        put("widget_header", "Thanh tiêu đề", "Header");
        put("widget_header_top", "Trên", "Top");
        put("widget_header_bottom", "Dưới", "Bottom");
        put("widget_header_hidden", "Ẩn", "Hidden");
        put("widget_invert_appearance", "Đảo sáng và tối", "Invert light and dark");
        put("widget_target", "Đếm ngược đến", "Count down to");
        put("widget_target_next", "Buổi học hoặc thi kế tiếp", "Next class or exam");
        put("widget_no_targets", "Chưa có môn sắp tới để chọn", "No upcoming courses to choose from");
        put("widget_preview", "Xem trước widget", "Widget preview");
        put("widget_sample_preview", "Xem trước bằng dữ liệu mẫu", "Preview with sample data");
        put("widget_sign_in", "Đăng nhập TDTU Student để xem lịch", "Sign in to TDTU Student to see your schedule");
        put("widget_sign_in_short", "Đăng nhập", "Sign in");
        put("widget_no_data", "Chưa có dữ liệu. Chạm để tải lại.", "No data yet. Tap to refresh.");
        put("widget_no_data_short", "Chạm để tải", "Tap to reload");
        put("widget_empty", "Không có lịch sắp tới", "Nothing coming up");
        put("widget_empty_short", "Không có lịch", "No plans");
        put("widget_empty_day", "Không có lịch", "Nothing scheduled");
        put("widget_nothing_left", "Hôm nay không còn lịch", "Nothing left today");
        put("widget_partial_data", "Lịch chưa tải đầy đủ", "Schedule not fully loaded");
        put("widget_makeup", "Dạy bù", "Makeup");
        put("widget_refresh", "Làm mới", "Refresh");
        put("widget_prev_month", "Tháng trước", "Previous month");
        put("widget_next_month", "Tháng sau", "Next month");
        put("widget_this_month", "Về tháng này", "Back to this month");
        put("widget_in_days", "Còn %d ngày", "In %d days");
        put("widget_in_hours", "Còn %d giờ", "In %d h");
        put("widget_in_minutes", "Còn %d phút", "In %d min");
        put("widget_ends_hours", "Hết sau %d giờ", "Ends in %d h");
        put("widget_ends_soon", "Hết sau", "Ends in");
        put("widget_starts_soon", "Còn", "Starts in");
    }

    private TdtuM3eStrings() {
    }

    private static void put(String key, String vi, String en) {
        VI.put(key, vi);
        EN.put(key, en);
    }

    public static String getLanguage() {
        return currentLang;
    }

    public static boolean isVietnamese() {
        return !LANG_EN.equals(currentLang);
    }

    public static void setLanguage(String lang) {
        if (lang == null) {
            currentLang = LANG_VI;
            return;
        }
        String norm = lang.trim().toLowerCase(Locale.US);
        if (norm.startsWith(LANG_EN)) {
            currentLang = LANG_EN;
        } else {
            currentLang = LANG_VI;
        }
    }

    public static String get(String key) {
        return get(key, isVietnamese());
    }

    public static String get(String key, boolean vi) {
        if (key == null) {
            return "";
        }
        Map<String, String> active = vi ? VI : EN;
        String value = active.get(key);
        if (value != null) {
            return value;
        }
        String fallback = vi ? EN.get(key) : VI.get(key);
        return fallback != null ? fallback : "";
    }

    public static String format(String key, Object... args) {
        String pattern = get(key);
        if (pattern.isEmpty() || args == null || args.length == 0) {
            return pattern;
        }
        try {
            return String.format(isVietnamese() ? VI_LOCALE : Locale.US, pattern, args);
        } catch (Throwable ignored) {
            return pattern;
        }
    }

    public static String dayShort(int tdtuThu) {
        switch (tdtuThu) {
            case 2:
                return get("day_mon_short");
            case 3:
                return get("day_tue_short");
            case 4:
                return get("day_wed_short");
            case 5:
                return get("day_thu_short");
            case 6:
                return get("day_fri_short");
            case 7:
                return get("day_sat_short");
            case 8:
                return get("day_sun_short");
            default:
                return "";
        }
    }

    public static String dayFull(int tdtuThu) {
        switch (tdtuThu) {
            case 2:
                return get("day_mon_full");
            case 3:
                return get("day_tue_full");
            case 4:
                return get("day_wed_full");
            case 5:
                return get("day_thu_full");
            case 6:
                return get("day_fri_full");
            case 7:
                return get("day_sat_full");
            case 8:
                return get("day_sun_full");
            default:
                return "";
        }
    }
}
