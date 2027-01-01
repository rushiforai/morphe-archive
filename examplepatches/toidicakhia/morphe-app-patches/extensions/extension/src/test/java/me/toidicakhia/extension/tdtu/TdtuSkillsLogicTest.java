package me.toidicakhia.extension.tdtu;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eStrings;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuSkillsApiClient;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuSkillsModels;
import me.toidicakhia.extension.shared.reflect.Reflect;
import me.toidicakhia.extension.shared.reflect.ReflectField;

class TdtuSkillsLogicTest {

    private static final String[] EXPECTED_SKILLS_STRING_KEYS = {
            "skills_title",
            "skills_sub",
            "skills_qr_cd",
            "skills_catalog",
            "skills_my_courses",
            "skills_attendance",
            "skills_announcements",
            "skills_announcements_empty",
            "skills_catalog_empty",
            "skills_courses_empty",
            "skills_attendance_empty",
            "skills_search_hint",
            "skills_periods_fmt",
            "skills_enrolled",
            "skills_group_fmt",
            "skills_online_until_fmt",
            "skills_tab_online",
            "skills_tab_results",
            "skills_tab_attendance",
            "skills_tab_reports",
            "skills_tab_group",
            "skills_tab_info",
            "skills_lessons_empty",
            "skills_units_empty",
            "skills_results_online",
            "skills_results_attendance",
            "skills_results_practice",
            "skills_results_overall",
            "skills_results_empty",
            "skills_reports_empty",
            "skills_sample_reports",
            "skills_ref_docs",
            "skills_group_empty",
            "skills_group_leader",
            "skills_rules_title",
            "skills_intro_title",
            "skills_open_web",
            "skills_open_file",
            "skills_watch_video",
            "skills_moodle_academic",
            "skills_course_active",
            "skills_course_upcoming",
            "skills_course_ended",
            "skills_course_starts_fmt",
            "skills_report_not_submitted",
            "skills_report_overdue",
            "skills_report_submitted",
            "skills_report_upcoming",
            "skills_report_due_fmt",
            "skills_report_days_left_fmt",
            "skills_report_due_today",
            "skills_report_late_allowed",
            "skills_report_not_submitted_msg",
            "skills_report_overdue_msg",
            "skills_result_why_title",
            "skills_result_reason_practice_unsubmitted",
            "skills_result_reason_practice_generic",
            "skills_result_reason_online",
            "skills_result_reason_attendance",
            "skills_result_go_reports",
            "skills_result_go_online",
            "skills_portals_section",
            "skills_web_sub",
            "skills_academic_sub"
    };

    private String previousLang;

    @BeforeEach
    void setUp() {
        previousLang = TdtuM3eStrings.getLanguage();
    }

    @AfterEach
    void tearDown() {
        TdtuM3eStrings.setLanguage(previousLang);
    }

    @Test
    void resolveSkillsAssetUrlPreservesUnicodeNextToPercentEscapes() {
        String base = "https://elearning-ability.tdtu.edu.vn/Uploads/";
        assertEquals(base + "B%C3%A1o%20c%C3%A1o%20100%25.pdf",
                TdtuSkillsModels.resolveSkillsAssetUrl("Uploads/Báo cáo 100%.pdf"));
        assertEquals(base + "%F0%9F%93%9D%20nh%C3%B3m.pdf",
                TdtuSkillsModels.resolveSkillsAssetUrl("Uploads/📝%20nhóm.pdf"));
    }

    @Test
    void resolveSkillsAssetUrlNormalizesSlashesStripsWwwrootAndRejectsUnsafePaths() {
        assertEquals(
                "https://elearning-ability.tdtu.edu.vn/images/homepage/L00019.png",
                TdtuSkillsModels.resolveSkillsAssetUrl("images\\homepage\\L00019.png")
        );
        assertEquals(
                "https://elearning-ability.tdtu.edu.vn/Uploads/Sample/a%20b.pptx",
                TdtuSkillsModels.resolveSkillsAssetUrl("wwwroot\\Uploads\\Sample\\a b.pptx")
        );
        assertEquals(
                "https://elearning-ability.tdtu.edu.vn/Uploads/x/y.jpg",
                TdtuSkillsModels.resolveSkillsAssetUrl("\\\\Uploads\\\\x\\\\y.jpg")
        );
        assertEquals(
                "https://elearning-ability.tdtu.edu.vn/Uploads/Sample/hello%20world.pdf",
                TdtuSkillsModels.resolveSkillsAssetUrl("Uploads/Sample/hello%20world.pdf")
        );
        assertEquals(
                "https://elearning-ability.tdtu.edu.vn/Uploads/Course/cover%20img.png?v=1",
                TdtuSkillsModels.resolveSkillsAssetUrl(
                        "https://elearning-ability.tdtu.edu.vn/Uploads/Course/cover%20img.png?v=1"
                )
        );
        assertEquals(
                "https://elearning-ability.tdtu.edu.vn/images/banner.jpg",
                TdtuSkillsModels.resolveSkillsAssetUrl("https://elearning-ability.tdtu.edu.vn/images/banner.jpg")
        );

        // Unsafe or invalid paths must be rejected
        assertEquals("", TdtuSkillsModels.resolveSkillsAssetUrl(null));
        assertEquals("", TdtuSkillsModels.resolveSkillsAssetUrl(""));
        assertEquals("", TdtuSkillsModels.resolveSkillsAssetUrl("   "));
        assertEquals("", TdtuSkillsModels.resolveSkillsAssetUrl("null"));
        assertEquals("", TdtuSkillsModels.resolveSkillsAssetUrl("../etc/passwd"));
        assertEquals("", TdtuSkillsModels.resolveSkillsAssetUrl("Uploads/../../etc/passwd"));
        assertEquals("", TdtuSkillsModels.resolveSkillsAssetUrl("%2e%2e/x"));
        assertEquals("", TdtuSkillsModels.resolveSkillsAssetUrl("%2E%2E\\x"));
        assertEquals("", TdtuSkillsModels.resolveSkillsAssetUrl("javascript:alert(1)"));
        assertEquals("", TdtuSkillsModels.resolveSkillsAssetUrl("http://example.com/a.png"));
        assertEquals("", TdtuSkillsModels.resolveSkillsAssetUrl("file:///etc/passwd"));
        assertEquals("", TdtuSkillsModels.resolveSkillsAssetUrl("data:image/png;base64,AAAA"));
        assertEquals("", TdtuSkillsModels.resolveSkillsAssetUrl("content://media/external/images/1"));
        assertEquals("", TdtuSkillsModels.resolveSkillsAssetUrl("images/bad\nname.png"));
        assertEquals("", TdtuSkillsModels.resolveSkillsAssetUrl("https://user@elearning-ability.tdtu.edu.vn/a.png"));
    }

    @Test
    void stripEmbeddedCourseBase64RemovesGiantImageFieldsWhilePreservingMetadata() throws Exception {
        String hugePayload = "data:image/png;base64," + repeat('A', 256);

        // Root + nested course object + listCourse[] array
        String rawJson = "{"
                + "\"ImageCourse\":\"" + hugePayload + "\","
                + "\"ImageCourseJson\":\"" + hugePayload + "\","
                + "\"Base64Image\":\"" + hugePayload + "\","
                + "\"course\":{"
                + "  \"CourseID\":\"C-101\","
                + "  \"CourseName\":\"Thai do song 1\","
                + "  \"LinkImage\":\"images\\\\homepage\\\\L00019.png\","
                + "  \"ImageCourse\":\"" + hugePayload + "\","
                + "  \"ImageCourseJson\":\"" + hugePayload + "\","
                + "  \"Base64Image\":\"" + hugePayload + "\""
                + "},"
                + "\"listCourse\":[{"
                + "  \"CourseID\":\"C-102\","
                + "  \"CourseName\":\"Ky nang lam viec nhom\","
                + "  \"LinkImage\":\"wwwroot\\\\Uploads\\\\Courses\\\\team.jpg\","
                + "  \"imageCourse\":\"" + hugePayload + "\","
                + "  \"imageCourseJson\":\"" + hugePayload + "\","
                + "  \"base64image\":\"" + hugePayload + "\""
                + "}]"
                + "}";

        String stripped = TdtuSkillsModels.stripEmbeddedCourseBase64(rawJson);
        assertFalse(stripped.contains(hugePayload));

        JSONObject root = new JSONObject(stripped);
        assertEquals("", root.getString("ImageCourse"));
        assertEquals("", root.getString("ImageCourseJson"));
        assertEquals("", root.getString("Base64Image"));

        JSONObject course = root.getJSONObject("course");
        assertEquals("C-101", course.getString("CourseID"));
        assertEquals("Thai do song 1", course.getString("CourseName"));
        assertEquals("images\\homepage\\L00019.png", course.getString("LinkImage"));
        assertEquals("", course.getString("ImageCourse"));
        assertEquals("", course.getString("ImageCourseJson"));
        assertEquals("", course.getString("Base64Image"));

        JSONArray list = root.getJSONArray("listCourse");
        assertEquals(1, list.length());
        JSONObject item = list.getJSONObject(0);
        assertEquals("C-102", item.getString("CourseID"));
        assertEquals("Ky nang lam viec nhom", item.getString("CourseName"));
        assertEquals("wwwroot\\Uploads\\Courses\\team.jpg", item.getString("LinkImage"));
        assertEquals("", item.getString("imageCourse"));
        assertEquals("", item.getString("imageCourseJson"));
        assertEquals("", item.getString("base64image"));

        // Edge cases: null, empty, malformed JSON handled gracefully without throwing
        assertEquals("", TdtuSkillsModels.stripEmbeddedCourseBase64(null));
        assertEquals("", TdtuSkillsModels.stripEmbeddedCourseBase64(""));
        assertEquals("{not valid json", TdtuSkillsModels.stripEmbeddedCourseBase64("{not valid json"));
        assertEquals("<html>captive</html>", TdtuSkillsModels.stripEmbeddedCourseBase64("<html>captive</html>"));
    }

    @Test
    void parsersDecodeVerifiedLiveSchemasGracefully() {
        // 1. parseAnnouncements (lstNew)
        List<TdtuSkillsModels.SkillsAnnouncement> news = TdtuSkillsModels.parseAnnouncements(
                "{\"lstNew\":[{\"ID\":101,\"Title\":\"Thong bao khai giang\",\"ContentPost\":\"<p>Xin chao</p>\","
                        + "\"strPostDateTime\":\"20/12/2026 08:30\",\"CourseIDs\":\"C-101,C-102\","
                        + "\"Semester\":\"20261\",\"AcademicYear\":\"2026-2027\",\"Term\":\"HK1\"}]}"
        );
        assertEquals(1, news.size());
        assertEquals(101L, news.get(0).id);
        assertEquals("Thong bao khai giang", news.get(0).title);
        assertEquals("<p>Xin chao</p>", news.get(0).contentHtml);
        assertEquals("20/12/2026 08:30", news.get(0).postDateStr);
        assertEquals("C-101,C-102", news.get(0).courseIds);
        assertEquals("20261", news.get(0).semester);
        assertEquals("2026-2027", news.get(0).academicYear);
        assertEquals("HK1", news.get(0).term);

        // 2. parseSubjects (lstSubject)
        List<TdtuSkillsModels.SkillsSubject> subjects = TdtuSkillsModels.parseSubjects(
                "{\"lstSubject\":[{\"SubjectID\":\"SK001\",\"SubjectName\":\"Thai do song 1\","
                        + "\"SubjectNameEN\":\"Attitude for Life 1\",\"PeriodCount\":15,"
                        + "\"Target\":\"<p>Muc tieu</p>\",\"LinkImageUrl\":\"images\\\\homepage\\\\L00019.png\","
                        + "\"IsEnroll\":true}]}"
        );
        assertEquals(1, subjects.size());
        TdtuSkillsModels.SkillsSubject subj = subjects.get(0);
        assertEquals("SK001", subj.subjectId);
        assertEquals("Thai do song 1", subj.displayName(true));
        assertEquals("Attitude for Life 1", subj.displayName(false));
        assertEquals(15, subj.periodCount);
        assertEquals("<p>Muc tieu</p>", subj.targetHtml);
        assertEquals("https://elearning-ability.tdtu.edu.vn/images/homepage/L00019.png", subj.imageUrl);
        assertTrue(subj.enrolled);

        // 3. parseMyCourses (listCourse)
        List<TdtuSkillsModels.SkillsCourse> courses = TdtuSkillsModels.parseMyCourses(
                "{\"listCourse\":[{\"CourseID\":\"C-101\",\"CourseName\":\"Thai do song 1\","
                        + "\"SubjectID\":\"SK001\",\"SubjectName\":\"Thai do song 1\",\"GroupID\":\"G01\","
                        + "\"Semester\":\"20261\",\"NamHoc\":\"2026-2027\",\"HocKy\":\"HK1\","
                        + "\"StartDate\":\"01/09/2026\",\"EndDate\":\"30/12/2026\",\"EndOnlineTime\":\"25/12/2026\","
                        + "\"Description\":\"<p>Mo ta</p>\",\"LinkImage\":\"wwwroot\\\\Uploads\\\\c101.png\"}]}"
        );
        assertEquals(1, courses.size());
        assertEquals("C-101", courses.get(0).courseId);
        assertEquals("G01", courses.get(0).groupId);
        assertEquals("2026-2027", courses.get(0).academicYear);
        assertEquals("HK1", courses.get(0).term);
        assertEquals("25/12/2026", courses.get(0).endOnlineTime);
        assertEquals("https://elearning-ability.tdtu.edu.vn/Uploads/c101.png", courses.get(0).imageUrl);

        // 4. parseCourseDetail (course)
        TdtuSkillsModels.SkillsCourse detail = TdtuSkillsModels.parseCourseDetail(
                "{\"course\":{\"CourseID\":\"C-101\",\"CourseName\":\"Thai do song 1\",\"SubjectID\":\"SK001\","
                        + "\"GroupID\":\"G01\",\"LinkImage\":\"images\\\\detail.jpg\"}}"
        );
        assertNotNull(detail);
        assertEquals("C-101", detail.courseId);
        assertEquals("https://elearning-ability.tdtu.edu.vn/images/detail.jpg", detail.imageUrl);
        assertNull(TdtuSkillsModels.parseCourseDetail("{\"course\":{}}"));

        // 5. parseCourseRulesHtml (quyDinh)
        assertEquals("<p>Quy dinh</p>", TdtuSkillsModels.parseCourseRulesHtml("{\"quyDinh\":\"<p>Quy dinh</p>\"}"));

        // 6. parseResults (listKetQuaHocTap)
        List<TdtuSkillsModels.SkillsResult> results = TdtuSkillsModels.parseResults(
                "{\"listKetQuaHocTap\":[{\"KetQuaThucHanh\":\"Dat\",\"KetQuaHocOnline\":\"Dat\","
                        + "\"KetQuaDiemDanh\":\"Dat\",\"KetQuaMonHoc\":\"Dat\",\"GhiChu\":\"Hoan thanh\"}]}"
        );
        assertEquals(1, results.size());
        assertEquals("Dat", results.get(0).practiceResult);
        assertEquals("Dat", results.get(0).onlineResult);
        assertEquals("Dat", results.get(0).attendanceResult);
        assertEquals("Dat", results.get(0).overallResult);
        assertEquals("Hoan thanh", results.get(0).note);

        // 7. parseAttendance (lstAttendance) including strAttendentDate fallback
        List<TdtuSkillsModels.SkillsAttendance> attendance = TdtuSkillsModels.parseAttendance(
                "{\"lstAttendance\":["
                        + "{\"ID\":1,\"CourseID\":\"C-101\",\"CourseName\":\"Thai do song 1\",\"GroupID\":\"G01\","
                        + "\"Semester\":\"20261\",\"AttendentDateStr\":\"15/12/2026 07:30\",\"LearningStatus\":\"Co mat\"},"
                        + "{\"ID\":2,\"CourseID\":\"C-101\",\"strAttendentDate\":\"18/12/2026 09:00\",\"LearningStatus\":\"Co mat\"}"
                        + "]}"
        );
        assertEquals(2, attendance.size());
        assertEquals("15/12/2026 07:30", attendance.get(0).dateStr);
        assertEquals("18/12/2026 09:00", attendance.get(1).dateStr);
        assertEquals("Co mat", attendance.get(1).status);

        // 8. parseSubmissions (courseSubmission)
        List<TdtuSkillsModels.SkillsSubmission> submissions = TdtuSkillsModels.parseSubmissions(
                "{\"courseSubmission\":[{\"ID\":55,\"CourseID\":\"C-101\",\"SubmissionName\":\"Bao cao 1\","
                        + "\"Description\":\"<p>Nop PDF</p>\",\"StartTimeSubmission\":\"01/12/2026\","
                        + "\"EndTimeSubmission\":\"28/12/2026\",\"IsShow\":true,\"IsAllowSubmitLate\":false,"
                        + "\"SubmissionType\":\"Group\",\"ListFileUpload\":[{\"FileName\":\"report_team1.pdf\"},\"notes.txt\"]}]}"
        );
        assertEquals(1, submissions.size());
        assertEquals(55L, submissions.get(0).id);
        assertTrue(submissions.get(0).visible);
        assertFalse(submissions.get(0).allowLate);
        assertEquals("Group", submissions.get(0).submissionType);
        assertEquals("report_team1.pdf, notes.txt", submissions.get(0).uploadedFiles);

        // 9. parseSampleReports (lstSampleReportDocument)
        List<TdtuSkillsModels.SkillsDocument> samples = TdtuSkillsModels.parseSampleReports(
                "{\"lstSampleReportDocument\":[{\"ID\":7,\"DocumentName\":\"Mau bao cao\","
                        + "\"FileName\":\"mau.pptx\",\"FilePath\":\"wwwroot\\\\Uploads\\\\Sample\\\\a b.pptx\"}]}"
        );
        assertEquals(1, samples.size());
        assertEquals("sample", samples.get(0).category);
        assertEquals("https://elearning-ability.tdtu.edu.vn/Uploads/Sample/a%20b.pptx", samples.get(0).fileUrl);

        // 10. parseReferenceDocs (lstReferenceDocument)
        List<TdtuSkillsModels.SkillsDocument> refs = TdtuSkillsModels.parseReferenceDocs(
                "{\"lstReferenceDocument\":[{\"ID\":8,\"Title\":\"Tai lieu tham khao\","
                        + "\"FileName\":\"ref.pdf\",\"FileUrl\":\"Uploads/Ref/ref.pdf\"}]}"
        );
        assertEquals(1, refs.size());
        assertEquals("ref", refs.get(0).category);
        assertEquals("https://elearning-ability.tdtu.edu.vn/Uploads/Ref/ref.pdf", refs.get(0).fileUrl);

        // 11. parseGroupRoster (lstCourseStudentGroupDetail) with synthetic zero-PII fixtures
        List<TdtuSkillsModels.SkillsGroupMember> roster = TdtuSkillsModels.parseGroupRoster(
                "{\"lstCourseStudentGroupDetail\":["
                        + "{\"ID\":1,\"StudentID\":\"520H0001\",\"StudentName\":\"Nguyen Van An\","
                        + "\"GroupName\":\"Nhom 01\",\"GroupLeader\":true},"
                        + "{\"ID\":2,\"StudentID\":\"520H0002\",\"StudentName\":\"Tran Thi Binh\","
                        + "\"GroupName\":\"Nhom 01\",\"GroupLeader\":false}"
                        + "]}"
        );
        assertEquals(2, roster.size());
        assertEquals("520H0001", roster.get(0).studentId);
        assertEquals("Nguyen Van An", roster.get(0).studentName);
        assertTrue(roster.get(0).leader);
        assertFalse(roster.get(1).leader);

        // 12. parseLessons (lstLesson)
        List<TdtuSkillsModels.SkillsLesson> lessons = TdtuSkillsModels.parseLessons(
                "{\"lstLesson\":[{\"ID\":201,\"CourseID\":\"C-101\",\"LessonName\":\"Bai 1: Gioi thieu\","
                        + "\"Description\":\"<p>Mo dau</p>\",\"StartDate\":\"01/09/2026\",\"EndDate\":\"30/09/2026\"}]}"
        );
        assertEquals(1, lessons.size());
        assertEquals(201L, lessons.get(0).id);
        assertEquals("Bai 1: Gioi thieu", lessons.get(0).lessonName);

        // 13. parseUnits (lstUnit)
        List<TdtuSkillsModels.SkillsUnit> units = TdtuSkillsModels.parseUnits(
                "{\"lstUnit\":[{\"ID\":301,\"LessonID\":201,\"UnitName\":\"Slide 1\","
                        + "\"Content\":\"<p>Noi dung</p>\",\"URLImage\":\"images\\\\slide1.png\","
                        + "\"FileType\":\"image\",\"FilePath\":\"Uploads/Unit/slide1.png\",\"FileName\":\"slide1.png\","
                        + "\"FileUrl\":\"\",\"LinkVideo\":\"https://youtu.be/example123\","
                        + "\"Link\":\"http://insecure.example.com/bad\",\"TimeOut\":15,"
                        + "\"StudyStatus\":\"Da hoc\",\"SurveyID\":9}]}"
        );
        assertEquals(1, units.size());
        TdtuSkillsModels.SkillsUnit unit = units.get(0);
        assertEquals(301L, unit.id);
        assertEquals(201L, unit.lessonId);
        assertEquals("https://elearning-ability.tdtu.edu.vn/images/slide1.png", unit.imageUrl);
        assertEquals("https://elearning-ability.tdtu.edu.vn/Uploads/Unit/slide1.png", unit.fileUrl);
        assertEquals("https://youtu.be/example123", unit.linkVideo);
        assertEquals("", unit.externalLink); // http:// rejected
        assertEquals(15, unit.timeOut);
        assertEquals("Da hoc", unit.studyStatus);
        assertEquals(9L, unit.surveyId);

        // 14. parseLessonFiles (lstFileHocLieu + lstFileTaiLieuThamKhao)
        List<TdtuSkillsModels.SkillsDocument> lessonFiles = TdtuSkillsModels.parseLessonFiles(
                "{\"lstFileHocLieu\":[{\"ID\":11,\"Name\":\"Slide bai 1\",\"FileName\":\"b1.pdf\",\"FilePath\":\"Uploads/b1.pdf\"}],"
                        + "\"lstFileTaiLieuThamKhao\":[{\"ID\":12,\"Name\":\"Doc them\",\"FileName\":\"doc.pdf\",\"Link\":\"Uploads/doc.pdf\"}]}"
        );
        assertEquals(2, lessonFiles.size());
        assertEquals("hoclieu", lessonFiles.get(0).category);
        assertEquals("ref", lessonFiles.get(1).category);

        // 15. parseOpenCourseId (courseID)
        assertEquals("C-OPEN-99", TdtuSkillsModels.parseOpenCourseId("{\"courseID\":\"C-OPEN-99\"}"));

        // Empty / null / malformed JSON must never throw
        String[] badInputs = {null, "", "   ", "{bad", "[]", "{}"};
        for (String bad : badInputs) {
            assertTrue(TdtuSkillsModels.parseAnnouncements(bad).isEmpty());
            assertTrue(TdtuSkillsModels.parseSubjects(bad).isEmpty());
            assertTrue(TdtuSkillsModels.parseMyCourses(bad).isEmpty());
            assertNull(TdtuSkillsModels.parseCourseDetail(bad));
            assertEquals("", TdtuSkillsModels.parseCourseRulesHtml(bad));
            assertTrue(TdtuSkillsModels.parseResults(bad).isEmpty());
            assertTrue(TdtuSkillsModels.parseAttendance(bad).isEmpty());
            assertTrue(TdtuSkillsModels.parseSubmissions(bad).isEmpty());
            assertTrue(TdtuSkillsModels.parseSampleReports(bad).isEmpty());
            assertTrue(TdtuSkillsModels.parseReferenceDocs(bad).isEmpty());
            assertTrue(TdtuSkillsModels.parseGroupRoster(bad).isEmpty());
            assertTrue(TdtuSkillsModels.parseLessons(bad).isEmpty());
            assertTrue(TdtuSkillsModels.parseUnits(bad).isEmpty());
            assertTrue(TdtuSkillsModels.parseLessonFiles(bad).isEmpty());
            assertEquals("", TdtuSkillsModels.parseOpenCourseId(bad));
        }
    }

    @Test
    @SuppressWarnings("unchecked")
    void skillsStringsAreSymmetricAndNonEmptyInViAndEn() throws Exception {
        assertEquals(64, EXPECTED_SKILLS_STRING_KEYS.length);

        TdtuM3eStrings.setLanguage("en");
        assertEquals("Showing cached data", TdtuM3eStrings.get("cached_offline_hint"));
        TdtuM3eStrings.setLanguage("vi");
        assertEquals("Đang xem dữ liệu bộ nhớ đệm", TdtuM3eStrings.get("cached_offline_hint"));

        ReflectField viField = Reflect.declaredField(TdtuM3eStrings.class, "VI");
        ReflectField enField = Reflect.declaredField(TdtuM3eStrings.class, "EN");
        Map<String, String> viMap = (Map<String, String>) viField.get(null);
        Map<String, String> enMap = (Map<String, String>) enField.get(null);

        for (String key : EXPECTED_SKILLS_STRING_KEYS) {
            assertTrue(viMap.containsKey(key), "Missing VI key: " + key);
            assertTrue(enMap.containsKey(key), "Missing EN key: " + key);
            String vi = viMap.get(key);
            String en = enMap.get(key);
            assertNotNull(vi, "Null VI value: " + key);
            assertNotNull(en, "Null EN value: " + key);
            assertFalse(vi.trim().isEmpty(), "Empty VI value: " + key);
            assertFalse(en.trim().isEmpty(), "Empty EN value: " + key);
            assertNoEmoji(vi, "VI/" + key);
            assertNoEmoji(en, "EN/" + key);
        }

        // Verify no extra asymmetric skills_* keys exist in either map
        for (String key : viMap.keySet()) {
            if (key.startsWith("skills_")) {
                assertTrue(enMap.containsKey(key), "VI skills_* key missing from EN: " + key);
            }
        }
        for (String key : enMap.keySet()) {
            if (key.startsWith("skills_")) {
                assertTrue(viMap.containsKey(key), "EN skills_* key missing from VI: " + key);
            }
        }
    }

    @Test
    void formatDisplayDateConvertsIsoDatesToDdMmYyyyAndPreservesNonMidnightTime() {
        assertEquals("08/12/2026", TdtuSkillsModels.formatDisplayDate("2026-12-08 00:00"));
        assertEquals("08/01/2027 23:59", TdtuSkillsModels.formatDisplayDate("2027-01-08 23:59"));
        assertEquals("17/11/2026", TdtuSkillsModels.formatDisplayDate("2026-11-17T00:00:00"));
        assertEquals("08/12/2026 07:36", TdtuSkillsModels.formatDisplayDate("2026-12-08T07:36:12"));
        assertEquals("08/12/2026", TdtuSkillsModels.formatDisplayDate("2026-12-08"));
        assertEquals("08/12/2026", TdtuSkillsModels.formatDisplayDate("08/12/2026"));
        assertEquals("08/12/2026 09:15", TdtuSkillsModels.formatDisplayDate("08/12/2026 09:15"));
        assertEquals("", TdtuSkillsModels.formatDisplayDate(""));
        assertEquals("", TdtuSkillsModels.formatDisplayDate(null));
    }

    @Test
    void classifyCoursePhaseSeparatesActiveAndUpcomingWithSentinelEndDate() {
        long nowMs = TdtuSkillsModels.parseDateMillis("2026-12-21 12:00");
        assertTrue(nowMs > 0L);

        TdtuSkillsModels.SkillsCourse active = new TdtuSkillsModels.SkillsCourse(
                "L00019370001", "Thai do song 1", "L00019", "Thai do song 1",
                "37", "261", "26", "1",
                "2026-11-17 00:00", "2030-12-31 23:59", "2026-11-30 23:59", "", "");
        TdtuSkillsModels.SkillsCourse upcoming = new TdtuSkillsModels.SkillsCourse(
                "L00052130002", "Ky nang Tu hoc", "L00052", "Ky nang Tu hoc",
                "13", "262", "26", "2",
                "2027-03-16 00:00", "2030-12-31 23:59", "2027-03-22 23:59", "", "");
        TdtuSkillsModels.SkillsCourse ended = new TdtuSkillsModels.SkillsCourse(
                "L00001010001", "Past course", "L00001", "Past course",
                "01", "251", "25", "1",
                "2025-09-01 00:00", "2025-12-01 23:59", "2025-09-15 23:59", "", "");
        TdtuSkillsModels.SkillsCourse empty = new TdtuSkillsModels.SkillsCourse(
                "", "", "", "", "", "", "", "", "", "", "", "", "");

        assertEquals(TdtuSkillsModels.COURSE_PHASE_ACTIVE, TdtuSkillsModels.classifyCoursePhase(active, nowMs));
        assertEquals(TdtuSkillsModels.COURSE_PHASE_UPCOMING, TdtuSkillsModels.classifyCoursePhase(upcoming, nowMs));
        assertEquals(TdtuSkillsModels.COURSE_PHASE_ENDED, TdtuSkillsModels.classifyCoursePhase(ended, nowMs));
        assertEquals(TdtuSkillsModels.COURSE_PHASE_UNKNOWN, TdtuSkillsModels.classifyCoursePhase(empty, nowMs));
    }

    @Test
    void parseSubmissionsMergesRootStudentUploadsAndClassifiesDeadlineStates() {
        long nowMs = TdtuSkillsModels.parseDateMillis("2026-12-21 12:00");

        String emptyUploadsJson = "{\"courseSubmission\":[{\"ID\":100126,\"CourseID\":\"L00019370001\","
                + "\"SubmissionName\":\"Bao cao\",\"Description\":\"<p>Info</p>\","
                + "\"StartTimeSubmission\":\"2026-12-08 00:00\",\"EndTimeSubmission\":\"2027-01-08 23:59\","
                + "\"IsShow\":true,\"IsAllowSubmitLate\":false,\"ListFileUpload\":null,\"SubmissionType\":\"Result\"}],"
                + "\"lstCourseStudentFileUpload\":[]}";
        List<TdtuSkillsModels.SkillsSubmission> pending = TdtuSkillsModels.parseSubmissions(emptyUploadsJson);
        assertEquals(1, pending.size());
        assertFalse(pending.get(0).isSubmitted());
        assertEquals(TdtuSkillsModels.SUBMISSION_STATE_OPEN_PENDING,
                TdtuSkillsModels.classifySubmissionState(pending.get(0), nowMs));
        assertEquals(18, TdtuSkillsModels.daysRemaining(pending.get(0).endTime, nowMs));

        String rootUploadedJson = "{\"courseSubmission\":[{\"ID\":100126,\"CourseID\":\"L00019370001\","
                + "\"SubmissionName\":\"Bao cao\",\"StartTimeSubmission\":\"2026-12-08 00:00\","
                + "\"EndTimeSubmission\":\"2027-01-08 23:59\",\"IsShow\":true,\"ListFileUpload\":null}],"
                + "\"lstCourseStudentFileUpload\":[{\"FileName\":\"report_520H0001.pdf\"}]}";
        List<TdtuSkillsModels.SkillsSubmission> submitted = TdtuSkillsModels.parseSubmissions(rootUploadedJson);
        assertEquals(1, submitted.size());
        assertTrue(submitted.get(0).isSubmitted());
        assertTrue(submitted.get(0).uploadedFiles.contains("report_520H0001.pdf"));
        assertEquals(TdtuSkillsModels.SUBMISSION_STATE_SUBMITTED,
                TdtuSkillsModels.classifySubmissionState(submitted.get(0), nowMs));

        String multiMatchedJson = "{\"courseSubmission\":["
                + "{\"ID\":1,\"SubmissionName\":\"A\",\"StartTimeSubmission\":\"2026-12-01 00:00\",\"EndTimeSubmission\":\"2026-12-10 23:59\"},"
                + "{\"ID\":2,\"SubmissionName\":\"B\",\"StartTimeSubmission\":\"2027-01-01 00:00\",\"EndTimeSubmission\":\"2027-01-10 23:59\"}"
                + "],\"lstCourseStudentFileUpload\":[{\"CourseSubmissionID\":2,\"FileName\":\"b_file.pptx\"}]}";
        List<TdtuSkillsModels.SkillsSubmission> multi = TdtuSkillsModels.parseSubmissions(multiMatchedJson);
        assertEquals(2, multi.size());
        assertFalse(multi.get(0).isSubmitted());
        assertEquals(TdtuSkillsModels.SUBMISSION_STATE_OVERDUE,
                TdtuSkillsModels.classifySubmissionState(multi.get(0), nowMs));
        assertTrue(multi.get(1).isSubmitted());

        TdtuSkillsModels.SkillsSubmission upcomingSub = new TdtuSkillsModels.SkillsSubmission(
                3L, "L00019370001", "Future", "", "2027-01-01 00:00", "2027-01-10 23:59",
                true, false, "", "");
        assertEquals(TdtuSkillsModels.SUBMISSION_STATE_UPCOMING,
                TdtuSkillsModels.classifySubmissionState(upcomingSub, nowMs));
        assertEquals(0, TdtuSkillsModels.daysRemaining("2026-12-21 23:59", nowMs));
    }

    @Test
    void formatCourseTermLabelFormatsHocKyAndSemesterCleanly() {
        TdtuSkillsModels.SkillsCourse hk1 = new TdtuSkillsModels.SkillsCourse(
                "C1", "Course 1", "S1", "Course 1", "01", "261", "26", "1", "", "", "", "", "");
        TdtuSkillsModels.SkillsCourse semOnly = new TdtuSkillsModels.SkillsCourse(
                "C2", "Course 2", "S2", "Course 2", "02", "262", "", "", "", "", "", "", "");
        TdtuSkillsModels.SkillsCourse summer = new TdtuSkillsModels.SkillsCourse(
                "C3", "Course 3", "S3", "Course 3", "03", "263", "26", "3", "", "", "", "", "");

        assertEquals("HK1/2026-2027", TdtuSkillsModels.formatCourseTermLabel(hk1, true));
        assertEquals("HK1/2026-2027", TdtuSkillsModels.formatCourseTermLabel(hk1, false));
        assertEquals("HK2/2026-2027", TdtuSkillsModels.formatCourseTermLabel(semOnly, true));
        assertEquals("HK Hè/2026-2027", TdtuSkillsModels.formatCourseTermLabel(summer, true));
        assertEquals("Summer/2026-2027", TdtuSkillsModels.formatCourseTermLabel(summer, false));
    }

    @Test
    void remapHtmlColorForSurfaceFixesBlackRedAndBlueForDarkAndLightModes() {
        int darkBg = 0xFF1A1C20;
        int lightBg = 0xFFF3F4F9;
        int primaryDark = 0xFF8AB4F8;
        int positiveDark = 0xFF9DE6C0;
        int errorDark = 0xFFFF8A80;

        assertEquals(0, TdtuSkillsModels.remapHtmlColorForSurface(0x000000, darkBg, true, primaryDark, positiveDark, errorDark));
        assertEquals(0, TdtuSkillsModels.remapHtmlColorForSurface(0xFF333333, darkBg, true, primaryDark, positiveDark, errorDark));
        assertEquals(0, TdtuSkillsModels.remapHtmlColorForSurface(0xFFFFFFFF, lightBg, false, 0xFF005BB5, 0xFF0A3D28, 0xFFB3261E));
        assertEquals(errorDark, TdtuSkillsModels.remapHtmlColorForSurface(0xFFEE0000, darkBg, true, primaryDark, positiveDark, errorDark));
        assertEquals(primaryDark, TdtuSkillsModels.remapHtmlColorForSurface(0xFF0000FF, darkBg, true, primaryDark, positiveDark, errorDark));
        assertEquals(positiveDark, TdtuSkillsModels.remapHtmlColorForSurface(0xFF008000, darkBg, true, primaryDark, positiveDark, errorDark));
        // Contrast gate: when mapped semantic color is below 4.5:1 on dark primaryContainer, fall back to 0.
        assertEquals(0, TdtuSkillsModels.remapHtmlColorForSurface(0xFFEE0000, 0xFF0E4499, true, primaryDark, positiveDark, errorDark));
    }

    @Test
    void sentinelEndDateAndUtcTimezoneOffsetsAreHandledCorrectly() {
        assertTrue(TdtuSkillsModels.isSentinelEndDate("2030-12-31 23:59"));
        assertTrue(TdtuSkillsModels.isSentinelEndDate("31/12/2030"));
        assertFalse(TdtuSkillsModels.isSentinelEndDate("2027-01-08 23:59"));
        assertFalse(TdtuSkillsModels.isSentinelEndDate(""));

        long utcMs = TdtuSkillsModels.parseDateMillis("2026-12-21T00:00:00Z");
        long plus7Ms = TdtuSkillsModels.parseDateMillis("2026-12-21T07:00:00+07:00");
        assertTrue(utcMs > 0L);
        assertEquals(utcMs, plus7Ms);
        assertEquals(-1L, TdtuSkillsModels.parseDateMillis("2026-12-21T07:00:00+07:60"));
        assertEquals(-1L, TdtuSkillsModels.parseDateMillis("2026-12-21T07:00:00-18:01"));
        assertEquals(-1L, TdtuSkillsModels.parseDateMillis("2026-02-31 10:00"));
        assertEquals("2026-02-31 10:00", TdtuSkillsModels.formatDisplayDate("2026-02-31 10:00"));
    }

    @Test
    void dateOnlyEndBoundsStayActiveAndOpenUntilEndOfDay() {
        long sameDayMorning = TdtuSkillsModels.parseDateMillis("2027-01-08 10:00");
        long nextDayNight = TdtuSkillsModels.parseDateMillis("2027-01-09 00:01");

        TdtuSkillsModels.SkillsSubmission sub = new TdtuSkillsModels.SkillsSubmission(
                10L, "C1", "Report", "", "2026-12-08", "2027-01-08", true, false, "", "");
        assertEquals(TdtuSkillsModels.SUBMISSION_STATE_OPEN_PENDING,
                TdtuSkillsModels.classifySubmissionState(sub, sameDayMorning));
        assertEquals(TdtuSkillsModels.SUBMISSION_STATE_OVERDUE,
                TdtuSkillsModels.classifySubmissionState(sub, nextDayNight));

        TdtuSkillsModels.SkillsCourse course = new TdtuSkillsModels.SkillsCourse(
                "C1", "Course", "S1", "Course", "01", "261", "26", "1",
                "2026-12-01", "2027-01-08", "", "", "");
        assertEquals(TdtuSkillsModels.COURSE_PHASE_ACTIVE,
                TdtuSkillsModels.classifyCoursePhase(course, sameDayMorning));
        assertEquals(TdtuSkillsModels.COURSE_PHASE_ENDED,
                TdtuSkillsModels.classifyCoursePhase(course, nextDayNight));
    }

    @Test
    void skillsApiClientRejectsNonJson200AndMergesAttendanceNewestFirst() {
        assertTrue(TdtuSkillsApiClient.isAcceptableJsonResponse("{\"ok\":true}"));
        assertTrue(TdtuSkillsApiClient.isAcceptableJsonResponse("  [] "));
        assertFalse(TdtuSkillsApiClient.isAcceptableJsonResponse(""));
        assertFalse(TdtuSkillsApiClient.isAcceptableJsonResponse("Session expired"));
        assertFalse(TdtuSkillsApiClient.isAcceptableJsonResponse("<html>Login</html>"));

        TdtuSkillsModels.SkillsAttendance oldDmy = new TdtuSkillsModels.SkillsAttendance(
                1L, "C1", "Course 1", "01", "261", "01/12/2026 07:30", "");
        TdtuSkillsModels.SkillsAttendance dupId = new TdtuSkillsModels.SkillsAttendance(
                1L, "C1", "Duplicate", "01", "261", "01/12/2026 07:30", "");
        TdtuSkillsModels.SkillsAttendance utcMid = new TdtuSkillsModels.SkillsAttendance(
                2L, "C1", "Course 1", "01", "261", "2026-12-08T01:00:00Z", "");
        TdtuSkillsModels.SkillsAttendance newest = new TdtuSkillsModels.SkillsAttendance(
                0L, "C1", "Course 1", "01", "261", "2026-12-10 09:00", "");
        TdtuSkillsModels.SkillsAttendance dupKey = new TdtuSkillsModels.SkillsAttendance(
                0L, "C1", "Course 1", "01", "261", "2026-12-10 09:00", "");

        List<TdtuSkillsModels.SkillsAttendance> merged = TdtuSkillsApiClient.mergeAndSortAttendance(
                java.util.Arrays.asList(oldDmy, dupId, utcMid, newest, dupKey));
        assertEquals(3, merged.size());
        assertEquals("2026-12-10 09:00", merged.get(0).dateStr);
        assertEquals("2026-12-08T01:00:00Z", merged.get(1).dateStr);
        assertEquals("01/12/2026 07:30", merged.get(2).dateStr);
    }

    private static void assertNoEmoji(String value, String label) {
        int i = 0;
        while (i < value.length()) {
            int cp = value.codePointAt(i);
            i += Character.charCount(cp);
            boolean isEmoji = (cp >= 0x1F300 && cp <= 0x1FAFF)
                    || (cp >= 0x2600 && cp <= 0x27BF)
                    || cp == 0xFE0F
                    || cp == 0x200D;
            assertFalse(isEmoji, "Unexpected emoji code point U+" + Integer.toHexString(cp) + " in " + label);
        }
    }

    private static String repeat(char c, int count) {
        StringBuilder sb = new StringBuilder(count);
        for (int i = 0; i < count; i++) {
            sb.append(c);
        }
        return sb.toString();
    }
}
