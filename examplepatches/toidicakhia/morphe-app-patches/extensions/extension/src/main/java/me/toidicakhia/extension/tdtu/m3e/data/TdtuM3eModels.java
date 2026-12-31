package me.toidicakhia.extension.tdtu.m3e.data;

import static me.toidicakhia.extension.tdtu.m3e.data.TdtuText.isBlank;
import org.json.JSONArray;
import org.json.JSONObject;

import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TimeZone;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import me.toidicakhia.extension.tdtu.TdtuTodayScheduleEngine;

/**
 * Pure-Java immutable models, defensive JSON parsers, and schedule expansion helpers
 * for the TDTU Student Material 3 Expressive UI.
 */
@SuppressWarnings("unused")
public final class TdtuM3eModels {

    private static final TimeZone UTC_TZ = TimeZone.getTimeZone("UTC");
    private static final Pattern TIME_PATTERN =
            Pattern.compile("(\\d{1,2})\\s*[:hHgG]\\s*(\\d{2})");
    private static final Pattern HEX_COLOR_PATTERN =
            Pattern.compile("^#?[0-9a-fA-F]{6}([0-9a-fA-F]{2})?$");
    private static final Pattern TERM_COMPACT_ID_PATTERN =
            Pattern.compile("^(20\\d{2})0?([1-3])$");
    private static final Pattern TERM_YEAR_4_RANGE_PATTERN =
            Pattern.compile("(?:^|[^0-9])(20\\d{2})\\s*[-\\u2013/]\\s*(?:20)?\\d{2}(?=$|[^0-9])");
    private static final Pattern TERM_YEAR_2_RANGE_PATTERN =
            Pattern.compile("(?:^|[^0-9])(\\d{2})\\s*[-\\u2013]\\s*\\d{2}(?=$|[^0-9])");
    private static final Pattern TERM_YEAR_SINGLE_PATTERN =
            Pattern.compile("(?:^|[^0-9])(20\\d{2})(?=$|[^0-9])");
    private static final Pattern TERM_HK_PART_PATTERN =
            Pattern.compile("(?:^|[^a-z0-9])(?:hk|hoc\\s*ky)\\s*(?:du\\s*thinh\\s*)?0?([1-3])(?=$|[^0-9])");
    private static final Pattern TERM_HK_SUMMER_PATTERN =
            Pattern.compile("(?:^|[^a-z0-9])(?:hk|hoc\\s*ky)\\s*(?:du\\s*thinh\\s*)?he(?=$|[^a-z0-9])");
    private static final Pattern TERM_SEMESTER_EN_PATTERN =
            Pattern.compile("(?:^|[^a-z0-9])(?:semester|sem|term)\\s*0?([1-3])(?=$|[^0-9])");
    private static final Pattern TERM_SUMMER_WORD_PATTERN =
            Pattern.compile("(?:^|[^a-z0-9])(?:he|summer)(?=$|[^a-z0-9])");
    private static final Pattern TERM_AUDIT_PATTERN =
            Pattern.compile("du\\s*thinh");
    private static final Pattern TERM_DIGIT_PART_PATTERN =
            Pattern.compile("^0?([1-3])$");
    private static final Pattern NEWS_IMG_SRC_PATTERN =
            Pattern.compile("<img[^>]+src\\s*=\\s*[\"']([^\"']+)[\"']", Pattern.CASE_INSENSITIVE);
    private static final Pattern NEWS_POST_BODY_OPEN_PATTERN =
            Pattern.compile("<div[^>]*class\\s*=\\s*[\"'][^\"']*post-body[^\"']*[\"'][^>]*>", Pattern.CASE_INSENSITIVE);
    private static final Pattern NEWS_DIV_TAG_PATTERN =
            Pattern.compile("<(/?)div\\b[^>]*>", Pattern.CASE_INSENSITIVE);
    private static final Pattern NEWS_STRIP_SCRIPT_STYLE_PATTERN =
            Pattern.compile("<(?:script|style)[^>]*>[\\s\\S]*?</(?:script|style)>", Pattern.CASE_INSENSITIVE);
    private static final Pattern NEWS_HTML_TAG_PATTERN =
            Pattern.compile("<[^>]+>");
    private static final Pattern NEWS_NUMERIC_ENTITY_PATTERN =
            Pattern.compile("&#(x[0-9a-fA-F]+|\\d+);");
    private static final Pattern NEWS_PUB_DATE_PATTERN =
            Pattern.compile("^(?:[A-Za-z]{3,9},\\s*)?(\\d{1,2})/(\\d{1,2})/(\\d{4})(?:\\s*[-\\s].*)?$");
    private static final Pattern NEWS_PUB_DATE_WEEKDAY_PATTERN =
            Pattern.compile("^[A-Za-z]{3,9},\\s*(\\d{1,2})/(\\d{1,2})/(\\d{4})(?:\\s*[-\\s].*)?$");
    private static final Pattern HTML_HREF_PATTERN =
            Pattern.compile("<a\\b[^>]*\\bhref\\s*=\\s*[\"']([^\"']+)[\"']", Pattern.CASE_INSENSITIVE);
    private static final Pattern HTML_BR_SPLIT_PATTERN =
            Pattern.compile("<br\\s*/?>", Pattern.CASE_INSENSITIVE);
    private static final String NEWS_BASE_ORIGIN = "https://tdtu.edu.vn";
    private static final String STUDENT_NEWS_ORIGIN = "https://studentnews.tdtu.edu.vn";
    private static final int NEWS_SUMMARY_MAX_CHARS = 240;

    private TdtuM3eModels() {
    }

    // -------------------------------------------------------------------------
    // Generic API Result wrapper
    // -------------------------------------------------------------------------

    public static final class ApiResult<T> {
        public final boolean ok;
        public final boolean unauthorized401;
        public final T data;
        public final String errorMessage;
        public final boolean fromCache;
        public final String staleError;
        /** Old data shown while the request for fresh data still runs. Only getExams sets this. */
        public final boolean interim;

        public ApiResult(
                boolean ok,
                boolean unauthorized401,
                T data,
                String errorMessage,
                boolean fromCache
        ) {
            this(ok, unauthorized401, data, errorMessage, fromCache, "");
        }

        public ApiResult(
                boolean ok,
                boolean unauthorized401,
                T data,
                String errorMessage,
                boolean fromCache,
                String staleError
        ) {
            this(ok, unauthorized401, data, errorMessage, fromCache, staleError, false);
        }

        private ApiResult(
                boolean ok,
                boolean unauthorized401,
                T data,
                String errorMessage,
                boolean fromCache,
                String staleError,
                boolean interim
        ) {
            this.ok = ok;
            this.unauthorized401 = unauthorized401;
            this.data = data;
            this.errorMessage = errorMessage != null ? errorMessage : "";
            this.fromCache = fromCache;
            this.staleError = staleError != null ? staleError : "";
            this.interim = interim;
        }

        public static <T> ApiResult<T> interim(T data) {
            return new ApiResult<>(true, false, data, "", true, "", true);
        }

        public static <T> ApiResult<T> success(T data, boolean fromCache) {
            return new ApiResult<>(true, false, data, "", fromCache, "");
        }

        public static <T> ApiResult<T> staleFallback(T data, String causeError) {
            return new ApiResult<>(true, false, data, "", true, causeError);
        }

        public static <T> ApiResult<T> wrap(T data, ApiResult<?> source) {
            if (source == null) {
                return success(data, false);
            }
            return new ApiResult<>(true, false, data, "", source.fromCache, source.staleError);
        }

        public boolean isStaleFallback() {
            return ok && fromCache && !staleError.isEmpty();
        }

        public static <T> ApiResult<T> error(String message) {
            return new ApiResult<>(false, false, null, message, false, "");
        }

        public static <T> ApiResult<T> unauthorized() {
            return new ApiResult<>(false, true, null, TdtuM3eStrings.get("error_unauthorized"), false, "");
        }

        public static <T> ApiResult<T> unauthorized(String message) {
            return new ApiResult<>(
                    false,
                    true,
                    null,
                    !isBlank(message) ? message : TdtuM3eStrings.get("error_unauthorized"),
                    false,
                    ""
            );
        }
    }

    // -------------------------------------------------------------------------
    // Authentication & QR
    // -------------------------------------------------------------------------

    public static final class LoginResult {
        public final boolean success;
        public final String token;
        public final String username;
        public final String fullName;
        public final String email;
        public final String message;

        public LoginResult(
                boolean success,
                String token,
                String username,
                String fullName,
                String email,
                String message
        ) {
            this.success = success;
            this.token = safe(token);
            this.username = safe(username);
            this.fullName = safe(fullName);
            this.email = safe(email);
            this.message = safe(message);
        }
    }

    public static final class QrPayload {
        public final String rawPayload;
        public final long updatedAtMs;

        public QrPayload(String rawPayload, long updatedAtMs) {
            this.rawPayload = safe(rawPayload);
            this.updatedAtMs = updatedAtMs;
        }
    }

    // -------------------------------------------------------------------------
    // Student Profile, Family, Decisions
    // -------------------------------------------------------------------------

    public static final class FamilyData {
        public final String name;
        public final String relation;
        public final String birthYear;
        public final String job;
        public final String phone;
        public final String email;

        public FamilyData(
                String name,
                String relation,
                String birthYear,
                String job,
                String phone,
                String email
        ) {
            this.name = safe(name);
            this.relation = safe(relation);
            this.birthYear = safe(birthYear);
            this.job = safe(job);
            this.phone = safe(phone);
            this.email = safe(email);
        }
    }

    public static final class DecisionData {
        public final String id;
        public final String code;
        public final String title;
        public final String term;
        public final String date;
        public final String level;
        public final String reason;
        public final String content;

        public DecisionData(
                String id,
                String code,
                String title,
                String term,
                String date,
                String level,
                String reason,
                String content
        ) {
            this.id = safe(id);
            this.code = safe(code);
            this.title = safe(title);
            this.term = safe(term);
            this.date = safe(date);
            this.level = safe(level);
            this.reason = safe(reason);
            this.content = safe(content);
        }
    }

    public static final class StudentProfileData {
        public final String mssv;
        public final String fullName;
        public final String fullNameEn;
        public final String dob;
        public final String gender;
        public final String className;
        public final String faculty;
        public final String major;
        public final String specialization;
        public final String educationSystem;
        public final String cohortYear;
        public final String email;
        public final String personalEmail;
        public final String phone;
        public final String address;
        public final String dormRoom;
        public final String cccd;
        public final String initials;
        public final String major2Class;
        public final String major2Faculty;
        public final String major2Name;
        public final List<FamilyData> family;
        public final List<DecisionData> decisions;

        public StudentProfileData(
                String mssv,
                String fullName,
                String fullNameEn,
                String dob,
                String gender,
                String className,
                String faculty,
                String major,
                String specialization,
                String educationSystem,
                String cohortYear,
                String email,
                String personalEmail,
                String phone,
                String address,
                String dormRoom,
                String cccd,
                String initials,
                String major2Class,
                String major2Faculty,
                String major2Name,
                List<FamilyData> family,
                List<DecisionData> decisions
        ) {
            this.mssv = safe(mssv);
            this.fullName = safe(fullName);
            this.fullNameEn = safe(fullNameEn);
            this.dob = safe(dob);
            this.gender = safe(gender);
            this.className = safe(className);
            this.faculty = safe(faculty);
            this.major = safe(major);
            this.specialization = safe(specialization);
            this.educationSystem = safe(educationSystem);
            this.cohortYear = safe(cohortYear);
            this.email = safe(email);
            this.personalEmail = safe(personalEmail);
            this.phone = safe(phone);
            this.address = safe(address);
            this.dormRoom = safe(dormRoom);
            this.cccd = safe(cccd);
            this.initials = !isBlank(initials) ? initials.trim() : computeInitials(this.fullName, this.mssv);
            this.major2Class = safe(major2Class);
            this.major2Faculty = safe(major2Faculty);
            this.major2Name = safe(major2Name);
            this.family = immutableList(family);
            this.decisions = immutableList(decisions);
        }

        public boolean hasDualMajor() {
            return !major2Class.isEmpty() || !major2Name.isEmpty() || !major2Faculty.isEmpty();
        }
    }

    // -------------------------------------------------------------------------
    // Terms, Weeks, Timetable
    // -------------------------------------------------------------------------

    public static final class TermData {
        public final String termId;
        public final String year;
        public final String displayName;
        public final boolean isCurrent;

        public TermData(String termId, String year, String displayName, boolean isCurrent) {
            this.termId = safe(termId);
            this.year = safe(year);
            this.displayName = !isBlank(displayName) ? displayName.trim() : this.termId;
            this.isCurrent = isCurrent;
        }
    }

    public static final class WeekData {
        public final int order;
        public final String startIso;
        public final String endIso;
        public final String startStr;
        public final String label;
        public final String hocKy;
        public final String namHoc;

        public WeekData(
                int order,
                String startIso,
                String endIso,
                String startStr,
                String label,
                String hocKy,
                String namHoc
        ) {
            this.order = order;
            this.startIso = safe(startIso);
            this.endIso = safe(endIso);
            this.startStr = safe(startStr);
            this.label = safe(label);
            this.hocKy = safe(hocKy);
            this.namHoc = safe(namHoc);
        }
    }

    public static final class ScheduleClassItem {
        public final String courseCode;
        public final String courseName;
        public final String group;
        public final String subGroup;
        public final String room;
        public final int startPeriod;
        public final int periodCount;
        public final String startTime;
        public final String endTime;
        public final String dateIso;
        public final int thu;
        public final String status;
        public final String colorHex;
        public final String tuanMask;

        public ScheduleClassItem(
                String courseCode,
                String courseName,
                String group,
                String subGroup,
                String room,
                int startPeriod,
                int periodCount,
                String startTime,
                String endTime,
                String dateIso,
                int thu,
                String status,
                String colorHex,
                String tuanMask
        ) {
            this.courseCode = safe(courseCode);
            this.courseName = safe(courseName);
            this.group = safe(group);
            this.subGroup = safe(subGroup);
            this.room = safe(room);
            this.startPeriod = startPeriod;
            this.periodCount = periodCount;
            this.startTime = safe(startTime);
            this.endTime = safe(endTime);
            this.dateIso = safe(dateIso);
            this.thu = thu;
            this.status = !isBlank(status) ? status.trim() : "regular";
            this.colorHex = safe(colorHex);
            this.tuanMask = tuanMask != null ? tuanMask : "";
        }

        public ScheduleClassItem withDateIso(String newDateIso) {
            return new ScheduleClassItem(
                    courseCode, courseName, group, subGroup, room, startPeriod, periodCount,
                    startTime, endTime, newDateIso, thu, status, colorHex, tuanMask
            );
        }

        public int endPeriod() {
            return startPeriod + Math.max(1, periodCount) - 1;
        }
    }

    public static final class NextClassDay {
        public final String dateIso;
        public final List<ScheduleClassItem> classes;

        public NextClassDay(String dateIso, List<ScheduleClassItem> classes) {
            this.dateIso = safe(dateIso);
            this.classes = immutableList(classes);
        }
    }

    public static final class ActiveClassState {
        public final ScheduleClassItem current;
        public final ScheduleClassItem next;
        public final float progress;
        public final int minutesUntilOrRemaining;

        public ActiveClassState(
                ScheduleClassItem current,
                ScheduleClassItem next,
                float progress,
                int minutesUntilOrRemaining
        ) {
            this.current = current;
            this.next = next;
            this.progress = Math.max(0f, Math.min(1f, progress));
            this.minutesUntilOrRemaining = minutesUntilOrRemaining;
        }
    }

    public static final class TimetableBundle {
        public final List<TermData> terms;
        public final List<WeekData> weeks;
        public final List<ScheduleClassItem> classes;
        public final TermData activeTerm;
        public final int activeWeekIndex;

        public TimetableBundle(
                List<TermData> terms,
                List<WeekData> weeks,
                List<ScheduleClassItem> classes,
                TermData activeTerm,
                int activeWeekIndex
        ) {
            this.terms = immutableList(terms);
            this.weeks = immutableList(weeks);
            this.classes = immutableList(classes);
            this.activeTerm = activeTerm;
            this.activeWeekIndex = activeWeekIndex;
        }
    }

    // -------------------------------------------------------------------------
    // Exams
    // -------------------------------------------------------------------------

    public static final class ExamItem {
        public final String stt;
        public final String courseCode;
        public final String courseName;
        public final String group;
        public final String subGroup;
        public final String dateIso;
        public final String dateStr;
        public final int thu;
        public final String startTime;
        public final int durationMin;
        public final String endTime;
        public final String room;
        public final String examType;
        public final String note;
        public final int daysFromToday;

        public ExamItem(
                String stt,
                String courseCode,
                String courseName,
                String group,
                String subGroup,
                String dateIso,
                String dateStr,
                int thu,
                String startTime,
                int durationMin,
                String endTime,
                String room,
                String examType,
                String note,
                int daysFromToday
        ) {
            this.stt = safe(stt);
            this.courseCode = safe(courseCode);
            this.courseName = safe(courseName);
            this.group = safe(group);
            this.subGroup = safe(subGroup);
            this.dateIso = safe(dateIso);
            this.dateStr = safe(dateStr);
            this.thu = thu;
            this.startTime = safe(startTime);
            this.durationMin = durationMin;
            this.endTime = safe(endTime);
            this.room = safe(room);
            this.examType = safe(examType);
            this.note = safe(note);
            this.daysFromToday = daysFromToday;
        }
    }

    // -------------------------------------------------------------------------
    // Tuition & Account Ledger
    // -------------------------------------------------------------------------

    public static final class TuitionSummaryData {
        public final String termId;
        public final boolean hasRecord;
        public final double subTotal;
        public final double totalFee;
        public final double paidAmount;
        public final double remainingAmount;
        public final double discount;
        public final double oldDebt;
        public final double credits;
        public final String status;
        public final String note;
        public final String noteBilling;
        public final boolean isOverdue;
        public final String updatedAtVi;
        public final String updatedAtEn;
        public final String startDate;
        public final String endDate;
        public final String noticeHtml;

        public TuitionSummaryData(
                String termId,
                double totalFee,
                double paidAmount,
                double remainingAmount,
                double discount,
                double oldDebt,
                double credits,
                String status
        ) {
            this(termId, true, totalFee, totalFee, paidAmount, remainingAmount, discount, oldDebt,
                    credits, status, "", "", false, "", "", "", "", "");
        }

        public TuitionSummaryData(
                String termId,
                boolean hasRecord,
                double subTotal,
                double totalFee,
                double paidAmount,
                double remainingAmount,
                double discount,
                double oldDebt,
                double credits,
                String status,
                String note,
                String noteBilling,
                boolean isOverdue,
                String updatedAtVi,
                String updatedAtEn,
                String startDate,
                String endDate,
                String noticeHtml
        ) {
            this.termId = safe(termId);
            this.hasRecord = hasRecord;
            this.subTotal = subTotal;
            this.totalFee = totalFee;
            this.paidAmount = paidAmount;
            this.remainingAmount = remainingAmount;
            this.discount = discount;
            this.oldDebt = oldDebt;
            this.credits = credits;
            this.status = safe(status);
            this.note = safe(note);
            this.noteBilling = safe(noteBilling);
            this.isOverdue = isOverdue;
            this.updatedAtVi = safe(updatedAtVi);
            this.updatedAtEn = safe(updatedAtEn);
            this.startDate = safe(startDate);
            this.endDate = safe(endDate);
            this.noticeHtml = safe(noticeHtml);
        }
    }

    public static final class TuitionDetailItem {
        public final String courseCode;
        public final String courseName;
        public final String group;
        public final double credits;
        public final double amount;
        public final String status;

        public TuitionDetailItem(
                String courseCode,
                String courseName,
                String group,
                double credits,
                double amount,
                String status
        ) {
            this.courseCode = safe(courseCode);
            this.courseName = safe(courseName);
            this.group = safe(group);
            this.credits = credits;
            this.amount = amount;
            this.status = safe(status);
        }
    }

    public static final class PaymentReceiptItem {
        public final String transactionId;
        public final String dateStr;
        public final double amount;
        public final String method;
        public final String methodCode;
        public final String status;
        public final String guide;

        public PaymentReceiptItem(
                String dateStr,
                double amount,
                String method,
                String status,
                String guide
        ) {
            this("", dateStr, amount, method, "", status, guide);
        }

        public PaymentReceiptItem(
                String transactionId,
                String dateStr,
                double amount,
                String method,
                String methodCode,
                String status,
                String guide
        ) {
            this.transactionId = safe(transactionId);
            this.dateStr = safe(dateStr);
            this.amount = amount;
            this.method = safe(method);
            this.methodCode = safe(methodCode);
            this.status = safe(status);
            this.guide = safe(guide);
        }
    }

    public static final class TuitionPaymentsData {
        public final List<PaymentReceiptItem> receipts;
        public final String paymentGuideHtml;

        public TuitionPaymentsData(List<PaymentReceiptItem> receipts, String paymentGuideHtml) {
            this.receipts = receipts != null
                    ? Collections.unmodifiableList(new ArrayList<>(receipts))
                    : Collections.<PaymentReceiptItem>emptyList();
            this.paymentGuideHtml = safe(paymentGuideHtml);
        }
    }

    public static final class UnbilledCourseItem {
        public final String courseCode;
        public final String courseName;
        public final String group;
        public final String registrationDate;
        public final String status;

        public UnbilledCourseItem(
                String courseCode,
                String courseName,
                String group,
                String registrationDate,
                String status
        ) {
            this.courseCode = safe(courseCode);
            this.courseName = safe(courseName);
            this.group = safe(group);
            this.registrationDate = safe(registrationDate);
            this.status = safe(status);
        }
    }

    public static final class PaymentBatchItem {
        public final String invoiceType;
        public final String comment;
        public final String startDate;
        public final String endDate;
        public final double amount;
        public final String status;

        public PaymentBatchItem(
                String invoiceType,
                String comment,
                String startDate,
                String endDate,
                double amount,
                String status
        ) {
            this.invoiceType = safe(invoiceType);
            this.comment = safe(comment);
            this.startDate = safe(startDate);
            this.endDate = safe(endDate);
            this.amount = amount;
            this.status = safe(status);
        }
    }

    public static final class LocalizedHtmlNotice {
        public final String text;
        public final String portalUrl;

        public LocalizedHtmlNotice(String text, String portalUrl) {
            this.text = safe(text);
            this.portalUrl = safe(portalUrl);
        }
    }

    public static final class AccountTxItem {
        public final String id;
        public final String type;
        public final double amount;
        public final double balance;
        public final String timeStr;
        public final String content;

        public AccountTxItem(
                String id,
                String type,
                double amount,
                double balance,
                String timeStr,
                String content
        ) {
            this.id = safe(id);
            this.type = safe(type);
            this.amount = amount;
            this.balance = balance;
            this.timeStr = safe(timeStr);
            this.content = safe(content);
        }
    }

    // -------------------------------------------------------------------------
    // DRL (Training Score)
    // -------------------------------------------------------------------------

    public static final double DRL_CATEGORY_CAP = 20.0d;
    public static final String[] DRL_CANONICAL_ORDER = {"II", "III", "IV", "V", "VI", "VII"};

    public static String normalizeDrlMucKey(String raw) {
        if (isBlank(raw)) {
            return "";
        }
        String s = raw.trim().toUpperCase(Locale.ROOT);
        if (s.startsWith("MỤC ")) {
            s = s.substring(4).trim();
        } else if (s.startsWith("MUC ")) {
            s = s.substring(4).trim();
        } else if (s.startsWith("SECTION ")) {
            s = s.substring(8).trim();
        }
        return s;
    }

    public static String localizeDrlCategoryTitle(String mucCode, String serverVi, String serverEn, boolean vi) {
        String key = normalizeDrlMucKey(mucCode);
        String en = safe(serverEn);
        String viTitle = safe(serverVi);
        if (!vi && !en.isEmpty()) {
            return en;
        }
        String fallbackKey;
        switch (key) {
            case "II":
                fallbackKey = "drl_cat_fallback_ii";
                break;
            case "III":
                fallbackKey = "drl_cat_fallback_iii";
                break;
            case "IV":
                fallbackKey = "drl_cat_fallback_iv";
                break;
            case "V":
                fallbackKey = "drl_cat_fallback_v";
                break;
            case "VI":
                fallbackKey = "drl_cat_fallback_vi";
                break;
            case "VII":
                fallbackKey = "drl_cat_fallback_vii";
                break;
            default:
                fallbackKey = "";
                break;
        }
        if (!vi) {
            if (!fallbackKey.isEmpty()) {
                return TdtuM3eStrings.get(fallbackKey, false);
            }
            return !viTitle.isEmpty() ? viTitle : key;
        }
        if (!viTitle.isEmpty()) {
            return viTitle;
        }
        if (!fallbackKey.isEmpty()) {
            return TdtuM3eStrings.get(fallbackKey, true);
        }
        return key;
    }

    private static int drlCanonicalRank(String mucKey) {
        String key = normalizeDrlMucKey(mucKey);
        for (int i = 0; i < DRL_CANONICAL_ORDER.length; i++) {
            if (DRL_CANONICAL_ORDER[i].equals(key)) {
                return i;
            }
        }
        return DRL_CANONICAL_ORDER.length;
    }

    public static final class DrlTermData {
        public final String nhhk;
        public final String label;
        public final String labelEn;

        public DrlTermData(String nhhk, String label, String labelEn) {
            this.nhhk = safe(nhhk);
            this.label = !isBlank(label) ? label.trim() : this.nhhk;
            this.labelEn = !isBlank(labelEn) ? labelEn.trim() : this.label;
        }

        public String displayLabel(boolean vietnamese) {
            return vietnamese ? label : labelEn;
        }
    }

    public static final class DrlCategoryItem {
        public final String id;
        public final String name;
        public final String shortName;
        public final String nameVi;
        public final String nameEn;
        public final double bonus;
        public final double penalty;
        public final double rawTotal;
        public final double maxScore;
        public final double total;
        public final double overflowPoints;
        public final List<DrlActivityItem> activities;

        public DrlCategoryItem(String id, String name, double bonus, double penalty, double total) {
            this(id, name, name, bonus, penalty, total, DRL_CATEGORY_CAP, Collections.<DrlActivityItem>emptyList());
        }

        public DrlCategoryItem(
                String id,
                String name,
                String shortName,
                double bonus,
                double penalty,
                double rawTotal,
                double maxScore,
                List<DrlActivityItem> activities
        ) {
            this(id, name, shortName, "", "", bonus, penalty, rawTotal, maxScore, activities);
        }

        public DrlCategoryItem(
                String id,
                String name,
                String shortName,
                String nameVi,
                String nameEn,
                double bonus,
                double penalty,
                double rawTotal,
                double maxScore,
                List<DrlActivityItem> activities
        ) {
            this.id = safe(id);
            this.name = safe(name);
            this.shortName = !isBlank(shortName) ? shortName.trim() : this.name;
            this.nameVi = safe(nameVi);
            this.nameEn = safe(nameEn);
            this.bonus = bonus;
            this.penalty = penalty;
            double effectiveMax = maxScore > 0d ? Math.min(DRL_CATEGORY_CAP, maxScore) : DRL_CATEGORY_CAP;
            this.maxScore = effectiveMax;
            this.rawTotal = rawTotal;
            this.total = Math.max(0.0d, Math.min(effectiveMax, rawTotal));
            this.overflowPoints = Math.max(0.0d, rawTotal - effectiveMax);
            this.activities = immutableList(activities);
        }

        public String displayShortName(boolean vi) {
            String localized = localizeDrlCategoryTitle(id, nameVi, nameEn, vi);
            return !isBlank(localized) ? localized : shortName;
        }

        public boolean isCapped() {
            return overflowPoints > 0.001d;
        }
    }

    public static final class DrlActivityItem {
        public final String id;
        public final String code;
        public final String name;
        public final String startStr;
        public final double bonus;
        public final double penalty;
        public final String result;
        public final String categoryId;
        public final boolean isEvaluationEntry;

        public DrlActivityItem(
                String id,
                String code,
                String name,
                String startStr,
                double bonus,
                double penalty,
                String result
        ) {
            this(id, code, name, startStr, bonus, penalty, result, "", false);
        }

        public DrlActivityItem(
                String id,
                String code,
                String name,
                String startStr,
                double bonus,
                double penalty,
                String result,
                String categoryId,
                boolean isEvaluationEntry
        ) {
            this.id = safe(id);
            this.code = safe(code);
            this.name = safe(name);
            this.startStr = safe(startStr);
            this.bonus = bonus;
            this.penalty = penalty;
            this.result = safe(result);
            this.categoryId = safe(categoryId);
            this.isEvaluationEntry = isEvaluationEntry;
        }
    }

    public static final class DrlBundle {
        public final List<DrlTermData> terms;
        public final DrlTermData activeTerm;
        public final double totalScore;
        public final String rating;
        public final List<DrlCategoryItem> categories;
        public final List<DrlActivityItem> activities;
        public final List<DrlActivityItem> uncategorizedActivities;

        public DrlBundle(
                List<DrlTermData> terms,
                DrlTermData activeTerm,
                double totalScore,
                String rating,
                List<DrlCategoryItem> categories,
                List<DrlActivityItem> activities
        ) {
            this(terms, activeTerm, totalScore, rating, categories, activities, Collections.<DrlActivityItem>emptyList());
        }

        public DrlBundle(
                List<DrlTermData> terms,
                DrlTermData activeTerm,
                double totalScore,
                String rating,
                List<DrlCategoryItem> categories,
                List<DrlActivityItem> activities,
                List<DrlActivityItem> uncategorizedActivities
        ) {
            this.terms = immutableList(terms);
            this.activeTerm = activeTerm;
            this.totalScore = totalScore;
            this.rating = safe(rating);
            this.categories = immutableList(categories);
            this.activities = immutableList(activities);
            this.uncategorizedActivities = immutableList(uncategorizedActivities);
        }
    }

    // -------------------------------------------------------------------------
    // Notices, Handbook, Regulations, Moodle
    // -------------------------------------------------------------------------

    public static final class AttachmentItem {
        public final String name;
        public final String url;

        public AttachmentItem(String name, String url) {
            this.name = safe(name);
            this.url = safe(url);
        }
    }

    public static final class NoticeItem {
        public final String id;
        public final String title;
        public final String dateStr;
        public final String summary;
        public final String department;
        public final boolean isImportant;
        public final boolean isUnread;
        public final String htmlContent;
        public final String detailUrl;
        public final List<AttachmentItem> attachments;
        public final boolean isPersonalInbox;

        public NoticeItem(
                String id,
                String title,
                String dateStr,
                String summary,
                String department,
                boolean isImportant,
                boolean isUnread,
                String htmlContent,
                String detailUrl,
                List<AttachmentItem> attachments,
                boolean isPersonalInbox
        ) {
            this.id = safe(id);
            this.title = safe(title);
            this.dateStr = safe(dateStr);
            this.summary = safe(summary);
            this.department = safe(department);
            this.isImportant = isImportant;
            this.isUnread = isUnread;
            this.htmlContent = htmlContent != null ? htmlContent : "";
            this.detailUrl = safe(detailUrl);
            this.attachments = immutableList(attachments);
            this.isPersonalInbox = isPersonalInbox;
        }

        public NoticeItem withRead() {
            return new NoticeItem(
                    id, title, dateStr, summary, department, isImportant,
                    false, htmlContent, detailUrl, attachments, isPersonalInbox
            );
        }

        public NoticeItem withDetail(String newHtml, List<AttachmentItem> newAttachments) {
            return new NoticeItem(
                    id, title, dateStr, summary, department, isImportant,
                    isUnread,
                    !isBlank(newHtml) ? newHtml : htmlContent,
                    detailUrl,
                    (newAttachments != null && !newAttachments.isEmpty()) ? newAttachments : attachments,
                    isPersonalInbox
            );
        }
    }

    public static final class NoticeTopic {
        public final int id;
        public final String nameVi;
        public final String nameEn;
        public final int count;
        public final int unreadCount;

        public NoticeTopic(int id, String nameVi, String nameEn, int count, int unreadCount) {
            this.id = id;
            this.nameVi = safe(nameVi);
            this.nameEn = safe(nameEn);
            this.count = Math.max(0, count);
            this.unreadCount = Math.max(0, unreadCount);
        }

        public String localizedName(boolean vi) {
            if (vi) {
                return !nameVi.isEmpty() ? nameVi : nameEn;
            }
            return !nameEn.isEmpty() ? nameEn : nameVi;
        }
    }

    public static final class NewsItem {
        public final String id;
        public final String title;
        public final String articlePath;
        public final String imageUrl;
        public final String summary;
        public final String dateStr;
        public final String htmlContent;

        public NewsItem(
                String id,
                String title,
                String articlePath,
                String imageUrl,
                String summary,
                String dateStr,
                String htmlContent
        ) {
            this.id = safe(id);
            this.title = safe(title);
            this.articlePath = safe(articlePath);
            this.imageUrl = safe(imageUrl);
            this.summary = safe(summary);
            this.dateStr = safe(dateStr);
            this.htmlContent = htmlContent != null ? htmlContent : "";
        }

        public String detailUrl() {
            if (articlePath.startsWith("/") && !articlePath.startsWith("//")) {
                return NEWS_BASE_ORIGIN + articlePath;
            }
            if (articlePath.toLowerCase(Locale.ROOT).startsWith("https://")) {
                return articlePath;
            }
            return "";
        }

        public NewsItem withHtml(String newHtml) {
            return new NewsItem(
                    id, title, articlePath, imageUrl, summary, dateStr,
                    !isBlank(newHtml) ? newHtml : htmlContent
            );
        }
    }

    public static final class HandbookSection {
        public final String id;
        public final String title;
        public final String htmlContent;
        public final String label;
        public final String anchor;
        public final int level;
        public final int orderNo;
        public final String contentType;
        public final String linkUrl;
        public final List<HandbookSection> children;

        public HandbookSection(
                String id,
                String title,
                String htmlContent,
                List<HandbookSection> children
        ) {
            this(id, title, htmlContent, "", "", 1, 0, "", "", children);
        }

        public HandbookSection(
                String id,
                String title,
                String htmlContent,
                String label,
                String anchor,
                int level,
                int orderNo,
                String contentType,
                String linkUrl,
                List<HandbookSection> children
        ) {
            this.id = safe(id);
            this.title = safe(title);
            this.htmlContent = htmlContent != null ? htmlContent : "";
            this.label = safe(label);
            this.anchor = safe(anchor);
            this.level = level > 0 ? level : 1;
            this.orderNo = orderNo;
            this.contentType = safe(contentType);
            this.linkUrl = safe(linkUrl);
            this.children = immutableList(children);
        }
    }

    public static final class RegulationItem {
        public final String id;
        public final String title;
        public final String dateStr;
        public final String fileUrl;

        public RegulationItem(String id, String title, String dateStr, String fileUrl) {
            this.id = safe(id);
            this.title = safe(title);
            this.dateStr = safe(dateStr);
            this.fileUrl = safe(fileUrl);
        }
    }

    // =========================================================================
    // Pure-Java Timetable Expansion & Live-Status Helpers
    // =========================================================================

    private static final class MatchedWeekInfo {
        final int arrayIndex;
        final int termLocalIndex;
        final int totalWeeks;
        final boolean multiTermList;

        MatchedWeekInfo(int arrayIndex, int termLocalIndex, int totalWeeks, boolean multiTermList) {
            this.arrayIndex = arrayIndex;
            this.termLocalIndex = termLocalIndex;
            this.totalWeeks = totalWeeks;
            this.multiTermList = multiTermList;
        }
    }

    public static int findWeekIndexForDate(List<WeekData> weeks, String isoDate) {
        String normalized = TdtuTodayScheduleEngine.parseTdtuDate(isoDate);
        if (weeks == null || weeks.isEmpty() || normalized == null) {
            return -1;
        }
        for (int i = 0; i < weeks.size(); i++) {
            WeekData w = weeks.get(i);
            if (w == null || isBlank(w.startIso)) {
                continue;
            }
            String end = !isBlank(w.endIso) ? w.endIso : addDaysToIsoDate(w.startIso, 6);
            if (end != null && normalized.compareTo(w.startIso) >= 0 && normalized.compareTo(end) <= 0) {
                return i;
            }
        }
        return -1;
    }

    private static MatchedWeekInfo resolveMatchedWeek(List<WeekData> weeks, String normalizedIsoDate) {
        if (weeks == null || weeks.isEmpty() || normalizedIsoDate == null) {
            return null;
        }
        Set<String> distinctTerms = new HashSet<>();
        for (WeekData w : weeks) {
            if (w == null) {
                continue;
            }
            String key = safe(w.namHoc) + "|" + safe(w.hocKy);
            if (!"|".equals(key)) {
                distinctTerms.add(key);
            }
        }
        boolean multiTerm = distinctTerms.size() > 1;
        int total = weeks.size();

        int idx = findWeekIndexForDate(weeks, normalizedIsoDate);
        if (idx < 0) {
            return null;
        }
        WeekData target = weeks.get(idx);
        int localIdx = 0;
        for (int j = 0; j < idx; j++) {
            WeekData prev = weeks.get(j);
            if (prev == null) {
                continue;
            }
            if ((target.namHoc.isEmpty() || target.namHoc.equals(prev.namHoc))
                    && (target.hocKy.isEmpty() || target.hocKy.equals(prev.hocKy))) {
                localIdx++;
            }
        }
        return new MatchedWeekInfo(idx, localIdx, total, multiTerm);
    }

    private static boolean hasActiveWeekMaskChars(String mask) {
        if (mask == null || mask.isEmpty()) {
            return false;
        }
        for (int i = 0; i < mask.length(); i++) {
            char ch = mask.charAt(i);
            if (ch != '-' && !Character.isWhitespace(ch)) {
                return true;
            }
        }
        return false;
    }

    private static boolean isWeekActiveInMask(String mask, MatchedWeekInfo week) {
        if (mask == null || week == null) {
            return false;
        }
        int idx = (week.multiTermList && mask.length() < week.totalWeeks)
                ? week.termLocalIndex
                : week.arrayIndex;
        if (idx < 0 || idx >= mask.length()) {
            return false;
        }
        char ch = mask.charAt(idx);
        return ch != '-' && !Character.isWhitespace(ch);
    }

    public static List<ScheduleClassItem> expandClassesForDate(TimetableBundle bundle, String isoDate) {
        if (bundle == null || bundle.classes.isEmpty()) {
            return Collections.emptyList();
        }
        String normalized = TdtuTodayScheduleEngine.parseTdtuDate(isoDate);
        if (normalized == null) {
            return Collections.emptyList();
        }
        int targetThu = TdtuTodayScheduleEngine.isoDateToTdtuThu(normalized);
        if (targetThu < 2 || targetThu > 8) {
            return Collections.emptyList();
        }

        MatchedWeekInfo matchedWeek = resolveMatchedWeek(bundle.weeks, normalized);
        List<ScheduleClassItem> result = new ArrayList<>();
        Set<String> seen = new HashSet<>();

        for (ScheduleClassItem item : bundle.classes) {
            if (item == null) {
                continue;
            }
            String explicitDate = TdtuTodayScheduleEngine.parseTdtuDate(item.dateIso);
            boolean matches;
            if (hasActiveWeekMaskChars(item.tuanMask)) {
                // Recurring entry: TDTU populates BeginDate with the first class date even for multi-week masks.
                matches = (item.thu == targetThu) && isWeekActiveInMask(item.tuanMask, matchedWeek);
            } else if (explicitDate != null) {
                matches = normalized.equals(explicitDate);
            } else {
                continue;
            }
            if (!matches) {
                continue;
            }
            String dedupKey = item.courseCode + "|" + item.startPeriod + "|" + item.periodCount + "|" + item.room;
            if (!seen.add(dedupKey)) {
                continue;
            }
            result.add(item.withDateIso(normalized));
        }

        Collections.sort(result, new Comparator<ScheduleClassItem>() {
            @Override
            public int compare(ScheduleClassItem a, ScheduleClassItem b) {
                int cmp = Integer.compare(a.startPeriod, b.startPeriod);
                if (cmp != 0) {
                    return cmp;
                }
                cmp = a.courseCode.compareTo(b.courseCode);
                if (cmp != 0) {
                    return cmp;
                }
                return a.room.compareTo(b.room);
            }
        });
        return Collections.unmodifiableList(result);
    }

    public static Map<Integer, List<ScheduleClassItem>> expandClassesForWeek(
            TimetableBundle bundle,
            WeekData week
    ) {
        Map<Integer, List<ScheduleClassItem>> map = new LinkedHashMap<>();
        for (int thu = 2; thu <= 8; thu++) {
            map.put(thu, Collections.<ScheduleClassItem>emptyList());
        }
        if (bundle == null || week == null || isBlank(week.startIso)) {
            return Collections.unmodifiableMap(map);
        }
        String mondayIso = TdtuTodayScheduleEngine.parseTdtuDate(week.startIso);
        if (mondayIso == null) {
            return Collections.unmodifiableMap(map);
        }
        for (int offset = 0; offset < 7; offset++) {
            int thu = 2 + offset;
            String dateIso = addDaysToIsoDate(mondayIso, offset);
            if (dateIso != null) {
                map.put(thu, expandClassesForDate(bundle, dateIso));
            }
        }
        return Collections.unmodifiableMap(map);
    }

    public static NextClassDay findNextScheduledClassDay(
            TimetableBundle bundle,
            String fromIsoDate,
            int maxDaysAhead
    ) {
        if (bundle == null || bundle.classes.isEmpty()) {
            return null;
        }
        String start = TdtuTodayScheduleEngine.parseTdtuDate(fromIsoDate);
        if (start == null) {
            return null;
        }
        int limit = Math.max(0, Math.min(365, maxDaysAhead));
        for (int d = 1; d <= limit; d++) {
            String candidate = addDaysToIsoDate(start, d);
            if (candidate == null) {
                break;
            }
            List<ScheduleClassItem> all = expandClassesForDate(bundle, candidate);
            List<ScheduleClassItem> active = filterNonAbsent(all);
            if (!active.isEmpty()) {
                return new NextClassDay(candidate, active);
            }
        }
        return null;
    }

    public static ActiveClassState findCurrentOrNextClass(
            List<ScheduleClassItem> todayClasses,
            int nowMinutesOfDay
    ) {
        List<ScheduleClassItem> active = filterNonAbsent(todayClasses);
        if (active.isEmpty()) {
            return new ActiveClassState(null, null, 0f, 0);
        }

        ScheduleClassItem current = null;
        int currentStart = 0;
        int currentEnd = 0;
        ScheduleClassItem next = null;
        int nextStart = Integer.MAX_VALUE;

        for (ScheduleClassItem item : active) {
            int startMin = parseMinutesOfDay(item.startTime);
            int endMin = parseMinutesOfDay(item.endTime);
            if (startMin < 0 || endMin <= startMin) {
                continue;
            }
            if (nowMinutesOfDay >= startMin && nowMinutesOfDay < endMin) {
                if (current == null || startMin < currentStart) {
                    current = item;
                    currentStart = startMin;
                    currentEnd = endMin;
                }
            } else if (startMin > nowMinutesOfDay && startMin < nextStart) {
                next = item;
                nextStart = startMin;
            }
        }

        if (current != null) {
            float span = Math.max(1, currentEnd - currentStart);
            float progress = (nowMinutesOfDay - currentStart) / span;
            int remaining = Math.max(0, currentEnd - nowMinutesOfDay);
            return new ActiveClassState(current, next, progress, remaining);
        }
        if (next != null) {
            int until = Math.max(0, nextStart - nowMinutesOfDay);
            return new ActiveClassState(null, next, 0f, until);
        }
        return new ActiveClassState(null, null, 1f, 0);
    }

    private static List<ScheduleClassItem> filterNonAbsent(List<ScheduleClassItem> items) {
        if (items == null || items.isEmpty()) {
            return Collections.emptyList();
        }
        List<ScheduleClassItem> filtered = new ArrayList<>(items.size());
        for (ScheduleClassItem item : items) {
            if (item != null && !"absent".equalsIgnoreCase(item.status)) {
                filtered.add(item);
            }
        }
        return filtered;
    }

    public static int currentMinutesOfDayVietnam() {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Ho_Chi_Minh"));
        return cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE);
    }

    // =========================================================================
    // JSON Parsers (defensive array coercion, sentinel date rejection)
    // =========================================================================

    public static LoginResult parseLoginResult(String rawJson, String fallbackUsername) {
        JSONObject obj = parseObjectSafe(rawJson);
        if (obj == null) {
            return new LoginResult(false, "", fallbackUsername, "", "",
                    TdtuM3eStrings.get("login_error_failed"));
        }
        String token = firstStr(obj, "id_token", "token", "Token", "access_token");
        boolean explicitFalse = obj.has("login") && !obj.optBoolean("login", true);
        boolean success = !explicitFalse && !token.isEmpty();
        String username = firstStr(obj, "username", "MSSV", "UserName");
        if (username.isEmpty()) {
            username = safe(fallbackUsername);
        }
        String fullName = firstStr(obj, "fullName", "FullName", "HoTen", "userFullName");
        String email = firstStr(obj, "email", "Email");
        String message = firstStr(obj, "message", "Message", "error", "ErrorMessage");
        if (!success && message.isEmpty()) {
            message = TdtuM3eStrings.get("login_error_failed");
        }
        return new LoginResult(success, token, username, fullName, email, message);
    }

    public static QrPayload parseQrPayload(String rawJson) {
        long now = System.currentTimeMillis();
        if (isBlank(rawJson)) {
            return new QrPayload("", now);
        }
        String trimmed = rawJson.trim();
        if (trimmed.startsWith("{")) {
            JSONObject obj = parseObjectSafe(trimmed);
            if (obj != null) {
                String payload = firstStr(obj, "data", "Data", "qr", "QR", "qrCode", "QRCode",
                        "code", "Code", "content", "Content", "value", "Value", "result", "Result");
                if (!payload.isEmpty()) {
                    return new QrPayload(payload, now);
                }
            }
        }
        String unquoted = trimmed;
        if (unquoted.length() >= 2 && unquoted.startsWith("\"") && unquoted.endsWith("\"")) {
            unquoted = unquoted.substring(1, unquoted.length() - 1);
        }
        return new QrPayload(unquoted, now);
    }

    public static StudentProfileData parseStudentProfile(String rawJson) {
        JSONObject root = parseObjectSafe(rawJson);
        if (root == null) {
            return null;
        }
        JSONObject sv = root.optJSONObject("sinhVien");
        if (sv == null) {
            sv = root.optJSONObject("data");
        }
        if (sv == null) {
            sv = root.optJSONObject("student");
        }
        if (sv == null) {
            sv = root;
        }

        String mssv = firstStr(sv, "MSSV", "mssv", "MaSV", "TruongDaiHoc_MSSV");
        String fullName = firstStr(sv, "HoTen", "FullName", "fullName");
        if (fullName.isEmpty()) {
            String hoLot = firstStr(sv, "HoLot");
            String ten = firstStr(sv, "Ten");
            fullName = (hoLot + " " + ten).trim();
        }
        String fullNameEn = firstStr(sv, "HoTen_En", "FullNameEn", "fullNameEn");
        String dob = cleanDateDisplay(firstStr(sv, "NgaySinhStr", "NgaySinh"));
        String gender = firstStr(sv, "GioiTinh", "Gender");
        String className = firstStr(sv, "Lop", "Class");
        String faculty = firstStr(sv, "Khoa", "TenKhoa", "Faculty");
        String major = firstStr(sv, "Nganh", "TenNganh", "Major");
        String specialization = firstStr(sv, "ChuyenNganh", "Specialization");
        String educationSystem = firstStr(sv, "HeDaoTao", "EducationSystem");
        String cohortYear = firstStr(sv, "NamVaoTruong", "KhoaHoc", "Cohort");
        String email = firstStr(sv, "Email", "EmailTruong");
        String personalEmail = firstStr(sv, "EmailCaNhan", "EmailKhac");
        String phone = firstStr(sv, "DienThoaiDiDong", "DienThoaiNha", "Phone");
        String address = firstStr(sv, "DiaChiLienLac", "DiaChiNoiO", "HoKhau");
        String dormRoom = firstStr(sv, "PhongKTX");
        String cccd = firstStr(sv, "CCCD", "CMND");
        String major2Class = firstStr(sv, "LopCN2");
        String major2Faculty = firstStr(sv, "LopCN2_Khoa");
        String major2Name = firstStr(sv, "LopCN2_Nganh");

        return new StudentProfileData(
                mssv, fullName, fullNameEn, dob, gender, className, faculty, major,
                specialization, educationSystem, cohortYear, email, personalEmail,
                phone, address, dormRoom, cccd,
                computeInitials(fullName, mssv),
                major2Class, major2Faculty, major2Name,
                Collections.<FamilyData>emptyList(),
                Collections.<DecisionData>emptyList()
        );
    }

    public static List<FamilyData> parseFamilyList(String rawJson) {
        JSONArray arr = extractArray(rawJson, "lstFamily", "family", "data", "items", "result");
        List<FamilyData> list = new ArrayList<>();
        for (int i = 0; i < arr.length(); i++) {
            JSONObject obj = arr.optJSONObject(i);
            if (obj == null) {
                continue;
            }
            String name = firstStr(obj, "HoTen", "TenNguoiThan", "Name");
            if (name.isEmpty()) {
                continue;
            }
            list.add(new FamilyData(
                    name,
                    firstStr(obj, "QuanHe", "ChucVu", "MoiQuanHe", "Relation"),
                    firstStr(obj, "NamSinh", "BirthYear"),
                    firstStr(obj, "NgheNghiepBanThan", "NgheNghiep", "Job"),
                    firstStr(obj, "DienThoaiDiDong", "DienThoai", "Phone"),
                    firstStr(obj, "Email", "email")
            ));
        }
        return Collections.unmodifiableList(list);
    }

    public static List<DecisionData> parseDecisionList(String rawJson) {
        JSONArray arr = extractArray(rawJson, "lstQuyetDinh", "decisions", "data", "items", "result");
        List<DecisionData> list = new ArrayList<>();
        for (int i = 0; i < arr.length(); i++) {
            JSONObject obj = arr.optJSONObject(i);
            if (obj == null) {
                continue;
            }
            list.add(new DecisionData(
                    firstStr(obj, "QuyetDinhID", "ID", "Id"),
                    firstStr(obj, "SoQuyetDinh", "MaDotQuyetDinh", "Code"),
                    firstStr(obj, "TenQuyetDinh", "Title", "NoiDung"),
                    firstStr(obj, "HocKyKyQD", "HocKyHanQD", "HocKy", "Term"),
                    cleanDateDisplay(firstStr(obj, "ngaykyQD", "NgayKy", "Date")),
                    firstStr(obj, "MucDoQuyetDinh", "MucDoQuyetDinhID", "Level"),
                    firstStr(obj, "LyDo", "Reason"),
                    firstStr(obj, "NoiDung", "Content")
            ));
        }
        return Collections.unmodifiableList(list);
    }

    private static final String[] SCHEDULE_TERM_ID_KEYS = {
            "intTermID", "TermID", "termID", "TermId", "Semester", "NHHK", "ID", "Id"
    };
    private static final String[] TUITION_TERM_ID_KEYS = {
            "ID", "Id", "intTermID", "TermID", "termID", "TermId", "Semester", "NHHK"
    };

    public static List<TermData> parseTerms(String rawJson) {
        return parseTermsWithKeyOrder(rawJson, SCHEDULE_TERM_ID_KEYS);
    }

    public static List<TermData> parseTuitionTerms(String rawJson) {
        return parseTermsWithKeyOrder(rawJson, TUITION_TERM_ID_KEYS);
    }

    private static List<TermData> parseTermsWithKeyOrder(String rawJson, String[] termIdKeys) {
        JSONArray arr = extractArray(rawJson, "terms", "lstTerm", "lstTerms", "listTerm", "data", "items", "result");
        List<TermData> list = new ArrayList<>();
        for (int i = 0; i < arr.length(); i++) {
            JSONObject obj = arr.optJSONObject(i);
            if (obj == null) {
                continue;
            }
            String termId = firstNonZeroStr(obj, termIdKeys);
            if (termId.isEmpty()) {
                continue;
            }
            String year = firstNonZeroStr(obj, "strYear", "Year", "NamHoc", "year");
            String displayName = firstStr(obj, "DisplayName", "TermName", "TenHocKy", "TenDayDu");
            if (displayName.isEmpty()) {
                displayName = !year.isEmpty() ? (termId + " (" + year + ")") : termId;
            }
            boolean isCurrent = obj.optBoolean("IsCurrent", false)
                    || obj.optBoolean("isCurrent", false)
                    || obj.optBoolean("Default", false);
            list.add(new TermData(termId, year, displayName, isCurrent));
        }
        return Collections.unmodifiableList(list);
    }

    public static List<WeekData> parseWeeks(String rawJson) {
        JSONArray arr = extractArray(rawJson, "lstTuanHoc", "weeks", "tuanHoc", "data");
        List<WeekData> list = new ArrayList<>();
        for (int i = 0; i < arr.length(); i++) {
            JSONObject obj = arr.optJSONObject(i);
            if (obj == null) {
                continue;
            }
            int order = firstInt(obj, i + 1, "ThuTuTheoNamHoc", "Tuan", "WeekOrder");
            String startIso = firstValidIsoDate(obj, "NgayBatDau", "NgayBatDauStr");
            String endIso = firstValidIsoDate(obj, "NgayKetThuc", "NgayKetThucStr");
            if (startIso != null && endIso == null) {
                endIso = addDaysToIsoDate(startIso, 6);
            }
            String startStr = firstStr(obj, "NgayBatDauStr");
            if (startStr.isEmpty() && startIso != null) {
                startStr = isoToDmy(startIso);
            }
            String endStr = firstStr(obj, "NgayKetThucStr");
            if (endStr.isEmpty() && endIso != null) {
                endStr = isoToDmy(endIso);
            }
            String label = firstStr(obj, "TuanStr", "Label");
            if (label.isEmpty()) {
                label = "T" + order + (startStr.isEmpty() ? "" : " (" + startStr + " - " + endStr + ")");
            }
            String hocKy = firstStr(obj, "HocKy");
            String namHoc = firstStr(obj, "NamHoc");
            list.add(new WeekData(order, startIso, endIso, startStr, label, hocKy, namHoc));
        }
        return Collections.unmodifiableList(list);
    }

    public static List<ScheduleClassItem> parseTimetableClasses(String rawJson) {
        JSONObject root = parseObjectSafe(rawJson);
        Map<String, String> colorLegend = new LinkedHashMap<>();
        if (root != null) {
            JSONArray colors = root.optJSONArray("lstThoiKhoaBieuColor");
            if (colors != null) {
                for (int i = 0; i < colors.length(); i++) {
                    JSONObject c = colors.optJSONObject(i);
                    if (c == null) {
                        continue;
                    }
                    // Literal server typo: "ScheduldeType"
                    String type = firstStr(c, "ScheduldeType", "ScheduleType");
                    String hex = normalizeHexColor(firstStr(c, "ColorCode", "Color"));
                    if (!type.isEmpty() && !hex.isEmpty()) {
                        colorLegend.put(type.toLowerCase(Locale.ROOT), hex);
                    }
                }
            }
        }

        JSONArray arr = extractArray(rawJson, "lstThoiKhoaBieu", "classes", "data", "items", "result");
        List<ScheduleClassItem> list = new ArrayList<>();
        for (int i = 0; i < arr.length(); i++) {
            JSONObject obj = arr.optJSONObject(i);
            if (obj == null) {
                continue;
            }
            int startPeriod = firstInt(obj, -1, "TietBatDau", "TietBD");
            int periodCount = firstInt(obj, -1, "SoTiet");
            String[] times = TdtuTodayScheduleEngine.periodRangeToTimes(startPeriod, periodCount);
            if (times == null) {
                continue;
            }
            String courseCode = firstStr(obj, "MaMH", "MaMon", "CourseCode");
            if (courseCode.isEmpty()) {
                courseCode = "UNKNOWN";
            }
            String courseName = firstStr(obj, "TenMonHoc", "TenMH", "TenMon", "TenMonEn");
            if (courseName.isEmpty()) {
                courseName = courseCode;
            }
            String group = firstStr(obj, "Nhom", "Group");
            String subGroup = firstStr(obj, "ToTH", "SubGroup");
            String room = firstStr(obj, "Phong", "Room");
            String scheduldeType = firstStr(obj, "ScheduldeType", "ScheduleType");
            String status = TdtuTodayScheduleEngine.classifyStatus(
                    firstStr(obj, "BaoVang"),
                    scheduldeType,
                    firstStr(obj, "TrangThai"),
                    firstStr(obj, "GhiChu"),
                    firstStr(obj, "GhiChuMon"),
                    courseName
            );
            String explicitDate = firstValidIsoDate(obj, "BeginDate", "BeginDateStr", "NgayHoc");
            int thu = parseThu(obj.opt("Thu"));
            if (thu < 2 && explicitDate != null) {
                thu = TdtuTodayScheduleEngine.isoDateToTdtuThu(explicitDate);
            }
            String tuanMask = rawStr(obj, "Tuan", "TuanStr");
            String colorHex = normalizeHexColor(firstStr(obj, "ColorCode", "Color"));
            if (colorHex.isEmpty() && !scheduldeType.isEmpty()) {
                String legendColor = colorLegend.get(scheduldeType.toLowerCase(Locale.ROOT));
                if (legendColor != null) {
                    colorHex = legendColor;
                }
            }
            list.add(new ScheduleClassItem(
                    courseCode,
                    courseName,
                    group,
                    subGroup,
                    room,
                    startPeriod,
                    periodCount,
                    times[0],
                    times[1],
                    explicitDate,
                    thu,
                    status,
                    colorHex,
                    tuanMask
            ));
        }
        return Collections.unmodifiableList(list);
    }

    public static TimetableBundle buildTimetableBundle(
            List<TermData> terms,
            List<WeekData> weeks,
            List<ScheduleClassItem> classes,
            TermData activeTerm
    ) {
        List<WeekData> filteredWeeks = filterWeeksForTerm(weeks, activeTerm);
        String today = TdtuTodayScheduleEngine.todayIsoDateVietnam();
        int activeWeekIdx = findWeekIndexForDate(filteredWeeks, today);
        if (activeWeekIdx < 0 && !filteredWeeks.isEmpty()) {
            activeWeekIdx = findNearestWeekIndex(filteredWeeks, today);
        }
        return new TimetableBundle(terms, filteredWeeks, classes, activeTerm, activeWeekIdx);
    }

    public static List<WeekData> filterWeeksForTerm(List<WeekData> weeks, TermData term) {
        if (weeks == null || weeks.isEmpty() || term == null) {
            return weeks != null ? weeks : Collections.<WeekData>emptyList();
        }
        int targetPart = parseTermPeriod(term).part;
        String targetHk = normalizeHocKyToken(term.termId);
        if (targetHk.isEmpty()) {
            targetHk = extractHocKyFromDisplayName(term.displayName);
        }
        String targetYear = safe(term.year);
        List<WeekData> matched = new ArrayList<>();
        for (WeekData w : weeks) {
            if (w == null) {
                continue;
            }
            int wPart = extractTermPartFromText(w.hocKy);
            boolean hkOk;
            if (targetPart >= 1 && targetPart <= 3 && wPart >= 1 && wPart <= 3) {
                hkOk = (targetPart == wPart);
            } else {
                String wHk = normalizeHocKyToken(w.hocKy);
                hkOk = targetHk.isEmpty() || wHk.isEmpty() || targetHk.equals(wHk);
            }
            String wYear = safe(w.namHoc);
            boolean yearOk = targetYear.isEmpty() || "0".equals(targetYear)
                    || wYear.isEmpty() || targetYear.equals(wYear);
            if (hkOk && yearOk) {
                matched.add(w);
            }
        }
        return matched.isEmpty() ? weeks : Collections.unmodifiableList(matched);
    }

    public static final class TermPeriodInfo {
        public final int startYear;
        public final int part;
        public final boolean audit;

        public TermPeriodInfo(int startYear, int part, boolean audit) {
            this.startYear = startYear;
            this.part = part;
            this.audit = audit;
        }

        public int order() {
            return (startYear >= 0 && part >= 1 && part <= 3 && !audit)
                    ? (startYear * 3 + part)
                    : -1;
        }
    }

    public static TermPeriodInfo parseTermPeriod(TermData term) {
        if (term == null) {
            return new TermPeriodInfo(-1, 0, false);
        }
        String normDisplay = TdtuTodayScheduleEngine.normalizeVietnamese(term.displayName);
        String normYear = TdtuTodayScheduleEngine.normalizeVietnamese(term.year);
        String normId = TdtuTodayScheduleEngine.normalizeVietnamese(term.termId);

        boolean audit = TERM_AUDIT_PATTERN.matcher(normDisplay).find()
                || TERM_AUDIT_PATTERN.matcher(normId).find()
                || TERM_AUDIT_PATTERN.matcher(normYear).find();

        int startYear = extractStartYear(term.displayName);
        if (startYear < 0) {
            startYear = extractStartYear(term.year);
        }
        if (startYear < 0) {
            startYear = extractStartYear(term.termId);
        }

        int part = extractTermPartFromText(term.displayName);
        if (part == 0) {
            part = extractTermPartFromText(term.termId);
        }
        if (part == 0) {
            part = extractTermPartFromText(term.year);
        }

        return new TermPeriodInfo(startYear, part, audit);
    }

    public static int inferAcademicStartYear(String isoDate) {
        String normalized = TdtuTodayScheduleEngine.parseTdtuDate(isoDate);
        if (normalized == null) {
            return -1;
        }
        int year = Integer.parseInt(normalized.substring(0, 4));
        int month = Integer.parseInt(normalized.substring(5, 7));
        return month >= 8 ? year : (year - 1);
    }

    private static int inferExpectedAcademicPart(String isoDate) {
        String normalized = TdtuTodayScheduleEngine.parseTdtuDate(isoDate);
        if (normalized == null) {
            return 0;
        }
        int month = Integer.parseInt(normalized.substring(5, 7));
        if (month >= 8) {
            return 1; // Aug-Dec -> HK1
        }
        if (month <= 5) {
            return 2; // Jan-May -> HK2
        }
        return 3; // Jun-Jul -> HK3 / Summer
    }

    public static int parseSemesterPartPreference(String raw) {
        if (isBlank(raw)) {
            return 0;
        }
        String norm = TdtuTodayScheduleEngine.normalizeVietnamese(raw);
        if ("hk1".equals(norm) || "1".equals(norm)) {
            return 1;
        }
        if ("hk2".equals(norm) || "2".equals(norm)) {
            return 2;
        }
        if ("hk3".equals(norm) || "3".equals(norm) || "he".equals(norm)
                || "hk_he".equals(norm) || "summer".equals(norm)) {
            return 3;
        }
        return 0;
    }

    public static TermData selectActiveTerm(
            List<TermData> terms,
            List<WeekData> allWeeks,
            String todayIsoDate
    ) {
        return selectActiveTerm(terms, allWeeks, todayIsoDate, "auto");
    }

    public static TermData selectActiveTerm(
            List<TermData> terms,
            List<WeekData> allWeeks,
            String todayIsoDate,
            String defaultSemesterPref
    ) {
        if (terms == null || terms.isEmpty()) {
            return null;
        }
        List<TermData> allNonNull = new ArrayList<>();
        List<TermData> regularTerms = new ArrayList<>();
        for (TermData t : terms) {
            if (t == null) {
                continue;
            }
            allNonNull.add(t);
            if (!parseTermPeriod(t).audit) {
                regularTerms.add(t);
            }
        }
        if (allNonNull.isEmpty()) {
            return null;
        }
        List<TermData> candidates = regularTerms.isEmpty() ? allNonNull : regularTerms;
        String today = TdtuTodayScheduleEngine.parseTdtuDate(todayIsoDate);
        TermData activeWeekTerm = findActiveWeekTerm(candidates, allWeeks, today);

        int preferredPart = parseSemesterPartPreference(defaultSemesterPref);
        if (preferredPart >= 1 && preferredPart <= 3) {
            List<TermData> prefPool = new ArrayList<>();
            for (TermData t : regularTerms) {
                if (parseTermPeriod(t).part == preferredPart) {
                    prefPool.add(t);
                }
            }
            if (prefPool.isEmpty()) {
                for (TermData t : allNonNull) {
                    if (parseTermPeriod(t).part == preferredPart) {
                        prefPool.add(t);
                    }
                }
            }
            if (!prefPool.isEmpty()) {
                // 1. Active week match within preferred semester
                if (activeWeekTerm != null && prefPool.contains(activeWeekTerm)) {
                    return activeWeekTerm;
                }
                TermData prefActiveWeek = findActiveWeekTerm(prefPool, allWeeks, today);
                if (prefActiveWeek != null) {
                    return prefActiveWeek;
                }

                // 2. Anchor year (active-week term's startYear if known, else date-inferred academic year)
                int anchorYear = -1;
                if (activeWeekTerm != null) {
                    anchorYear = parseTermPeriod(activeWeekTerm).startYear;
                }
                if (anchorYear < 0 && today != null) {
                    anchorYear = inferAcademicStartYear(today);
                }

                if (anchorYear >= 0) {
                    TermData exactYearMatch = null;
                    TermData closest = null;
                    int closestDist = Integer.MAX_VALUE;
                    int closestYear = -1;
                    for (TermData t : prefPool) {
                        int sy = parseTermPeriod(t).startYear;
                        if (sy < 0) {
                            continue;
                        }
                        if (sy == anchorYear) {
                            if (exactYearMatch == null || (t.isCurrent && !exactYearMatch.isCurrent)) {
                                exactYearMatch = t;
                            }
                            continue;
                        }
                        int dist = Math.abs(sy - anchorYear);
                        boolean better = false;
                        if (closest == null || dist < closestDist) {
                            better = true;
                        } else if (dist == closestDist) {
                            boolean tGte = sy >= anchorYear;
                            boolean cGte = closestYear >= anchorYear;
                            if (tGte != cGte) {
                                better = tGte;
                            } else if (t.isCurrent != closest.isCurrent) {
                                better = t.isCurrent;
                            } else if (sy > closestYear) {
                                better = true;
                            }
                        }
                        if (better) {
                            closest = t;
                            closestDist = dist;
                            closestYear = sy;
                        }
                    }
                    if (exactYearMatch != null) {
                        return exactYearMatch;
                    }
                    if (closest != null) {
                        return closest;
                    }
                }

                for (TermData t : prefPool) {
                    if (t.isCurrent) {
                        return t;
                    }
                }
                TermData highestPref = findHighestOrderTerm(prefPool);
                return highestPref != null ? highestPref : prefPool.get(0);
            }
            // No term matches preferred semester -> fall back to Auto resolution below.
        }

        // Auto resolution on candidates (regular terms beat audit unless only audit terms exist)
        // 1. Active week covering todayIsoDate
        if (activeWeekTerm != null) {
            return activeWeekTerm;
        }

        // 2. Nearest upcoming week
        if (today != null && allWeeks != null && !allWeeks.isEmpty()) {
            TermData bestUpcoming = null;
            int bestUpcomingDiff = Integer.MAX_VALUE;
            for (TermData t : candidates) {
                String earliestUpcoming = null;
                for (WeekData w : allWeeks) {
                    if (!weekMatchesTermStrict(w, t)) {
                        continue;
                    }
                    String start = TdtuTodayScheduleEngine.parseTdtuDate(w.startIso);
                    if (start != null && start.compareTo(today) > 0) {
                        if (earliestUpcoming == null || start.compareTo(earliestUpcoming) < 0) {
                            earliestUpcoming = start;
                        }
                    }
                }
                if (earliestUpcoming != null) {
                    int diff = diffDaysIso(today, earliestUpcoming);
                    if (diff >= 0 && diff < bestUpcomingDiff) {
                        bestUpcomingDiff = diff;
                        bestUpcoming = t;
                    }
                }
            }
            if (bestUpcoming != null) {
                return bestUpcoming;
            }
        }

        // 3. isCurrent flag
        TermData currentTerm = null;
        int currentOrder = -2;
        for (TermData t : candidates) {
            if (t.isCurrent) {
                int ord = parseTermPeriod(t).order();
                if (currentTerm == null || ord > currentOrder) {
                    currentTerm = t;
                    currentOrder = ord;
                }
            }
        }
        if (currentTerm != null) {
            return currentTerm;
        }

        // 4. Expected (academicYear, expectedPart) from date
        if (today != null) {
            int expectedYear = inferAcademicStartYear(today);
            int expectedPart = inferExpectedAcademicPart(today);
            if (expectedYear >= 0 && expectedPart >= 1 && expectedPart <= 3) {
                for (TermData t : candidates) {
                    TermPeriodInfo p = parseTermPeriod(t);
                    if (p.startYear == expectedYear && p.part == expectedPart) {
                        return t;
                    }
                }
            }
        }

        // 5. Highest monotonic semester order()
        TermData highest = findHighestOrderTerm(candidates);
        if (highest != null) {
            return highest;
        }

        // 6. First regular term (or first audit term if only audit terms exist)
        return candidates.get(0);
    }

    public static TermData matchCorrespondingTerm(List<TermData> targetTerms, TermData sourceTerm) {
        if (targetTerms == null || targetTerms.isEmpty() || sourceTerm == null) {
            return null;
        }
        String srcId = safe(sourceTerm.termId);
        String srcYear = safe(sourceTerm.year);

        // 1. Exact termId + year match
        if (!srcId.isEmpty()) {
            for (TermData t : targetTerms) {
                if (t == null) {
                    continue;
                }
                if (srcId.equalsIgnoreCase(safe(t.termId))
                        && srcYear.equalsIgnoreCase(safe(t.year))) {
                    return t;
                }
            }
        }

        // 2. Parsed (startYear, part) with same audit flag
        TermPeriodInfo srcPeriod = parseTermPeriod(sourceTerm);
        if (srcPeriod.startYear >= 0 && srcPeriod.part >= 1 && srcPeriod.part <= 3) {
            for (TermData t : targetTerms) {
                if (t == null) {
                    continue;
                }
                TermPeriodInfo tp = parseTermPeriod(t);
                if (tp.audit == srcPeriod.audit
                        && tp.startYear == srcPeriod.startYear
                        && tp.part == srcPeriod.part) {
                    return t;
                }
            }
        }

        // 3. Normalized displayName match
        String srcNameNorm = normalizeTermDisplayName(sourceTerm.displayName);
        if (!srcNameNorm.isEmpty()) {
            for (TermData t : targetTerms) {
                if (t == null) {
                    continue;
                }
                if (srcNameNorm.equals(normalizeTermDisplayName(t.displayName))) {
                    return t;
                }
            }
        }

        return null;
    }

    private static TermData findActiveWeekTerm(
            List<TermData> candidates,
            List<WeekData> allWeeks,
            String today
    ) {
        if (candidates == null || candidates.isEmpty()
                || today == null || allWeeks == null || allWeeks.isEmpty()) {
            return null;
        }
        WeekData bestWeek = null;
        for (WeekData w : allWeeks) {
            if (w == null || isBlank(w.startIso)) {
                continue;
            }
            String end = !isBlank(w.endIso) ? w.endIso : addDaysToIsoDate(w.startIso, 6);
            if (end != null && today.compareTo(w.startIso) >= 0 && today.compareTo(end) <= 0) {
                if (bestWeek == null || w.order < bestWeek.order
                        || (w.order == bestWeek.order
                        && normalizeHocKyToken(w.hocKy).compareTo(normalizeHocKyToken(bestWeek.hocKy)) < 0)) {
                    bestWeek = w;
                }
            }
        }
        if (bestWeek == null) {
            return null;
        }
        String targetHk = normalizeHocKyToken(bestWeek.hocKy);
        int targetPart = extractTermPartFromText(bestWeek.hocKy);
        String targetYear = safe(bestWeek.namHoc);
        int targetStartYear = extractStartYear(targetYear);
        TermData exact = null;
        TermData hkOnly = null;
        for (TermData t : candidates) {
            if (t == null) {
                continue;
            }
            TermPeriodInfo tp = parseTermPeriod(t);
            String tHk = normalizeHocKyToken(t.termId);
            if (tHk.isEmpty()) {
                tHk = extractHocKyFromDisplayName(t.displayName);
            }
            boolean hkMatch = (targetPart >= 1 && targetPart <= 3 && tp.part == targetPart)
                    || (!targetHk.isEmpty() && targetHk.equals(tHk));
            boolean yearMatch;
            if (targetYear.isEmpty() || "0".equals(targetYear)) {
                yearMatch = true;
            } else if (targetStartYear >= 0 && tp.startYear >= 0) {
                yearMatch = (targetStartYear == tp.startYear);
            } else {
                yearMatch = t.year.isEmpty() || targetYear.equals(t.year);
            }
            if (hkMatch && yearMatch) {
                exact = t;
                break;
            }
            if (hkMatch && hkOnly == null) {
                hkOnly = t;
            }
        }
        boolean allowHkOnly = targetYear.isEmpty() || "0".equals(targetYear);
        return exact != null ? exact : (allowHkOnly ? hkOnly : null);
    }

    private static boolean weekMatchesTermStrict(WeekData w, TermData t) {
        if (w == null || t == null || isBlank(w.startIso)) {
            return false;
        }
        String wHkRaw = safe(w.hocKy);
        String wYearRaw = safe(w.namHoc);
        if (wHkRaw.isEmpty() && wYearRaw.isEmpty()) {
            return false;
        }
        TermPeriodInfo tp = parseTermPeriod(t);
        int wPart = extractTermPartFromText(wHkRaw);
        String wHkNorm = normalizeHocKyToken(wHkRaw);
        String tHkNorm = normalizeHocKyToken(t.termId);
        if (tHkNorm.isEmpty()) {
            tHkNorm = extractHocKyFromDisplayName(t.displayName);
        }
        boolean hkMatch;
        if (wPart >= 1 && wPart <= 3 && tp.part >= 1 && tp.part <= 3) {
            hkMatch = (wPart == tp.part);
        } else if (!wHkNorm.isEmpty() && !tHkNorm.isEmpty()) {
            hkMatch = wHkNorm.equals(tHkNorm);
        } else {
            hkMatch = wHkNorm.isEmpty() || tHkNorm.isEmpty();
        }
        if (!hkMatch) {
            return false;
        }
        if (wYearRaw.isEmpty() || "0".equals(wYearRaw)) {
            return true;
        }
        int wStartYear = extractStartYear(wYearRaw);
        if (wStartYear >= 0 && tp.startYear >= 0) {
            return wStartYear == tp.startYear;
        }
        String tYear = safe(t.year);
        return tYear.isEmpty() || "0".equals(tYear) || wYearRaw.equals(tYear);
    }

    private static TermData findHighestOrderTerm(List<TermData> terms) {
        TermData best = null;
        int bestOrder = -1;
        for (TermData t : terms) {
            if (t == null) {
                continue;
            }
            int order = parseTermPeriod(t).order();
            if (order >= 0 && (best == null || order > bestOrder)) {
                best = t;
                bestOrder = order;
            }
        }
        return best;
    }

    private static int extractStartYear(String raw) {
        if (isBlank(raw)) {
            return -1;
        }
        String trimmed = raw.trim();
        Matcher compact = TERM_COMPACT_ID_PATTERN.matcher(trimmed);
        if (compact.matches()) {
            return Integer.parseInt(compact.group(1));
        }
        Matcher range4 = TERM_YEAR_4_RANGE_PATTERN.matcher(trimmed);
        if (range4.find()) {
            return Integer.parseInt(range4.group(1));
        }
        Matcher range2 = TERM_YEAR_2_RANGE_PATTERN.matcher(trimmed);
        if (range2.find()) {
            return 2000 + Integer.parseInt(range2.group(1));
        }
        Matcher single = TERM_YEAR_SINGLE_PATTERN.matcher(trimmed);
        if (single.find()) {
            return Integer.parseInt(single.group(1));
        }
        return -1;
    }

    private static int extractTermPartFromText(String raw) {
        String norm = TdtuTodayScheduleEngine.normalizeVietnamese(raw);
        if (norm.isEmpty()) {
            return 0;
        }
        Matcher compact = TERM_COMPACT_ID_PATTERN.matcher(norm);
        if (compact.matches()) {
            return Integer.parseInt(compact.group(2));
        }
        Matcher hk = TERM_HK_PART_PATTERN.matcher(norm);
        if (hk.find()) {
            return Integer.parseInt(hk.group(1));
        }
        if (TERM_HK_SUMMER_PATTERN.matcher(norm).find()) {
            return 3;
        }
        Matcher en = TERM_SEMESTER_EN_PATTERN.matcher(norm);
        if (en.find()) {
            return Integer.parseInt(en.group(1));
        }
        if (TERM_SUMMER_WORD_PATTERN.matcher(norm).find()) {
            return 3;
        }
        Matcher digit = TERM_DIGIT_PART_PATTERN.matcher(norm);
        if (digit.matches()) {
            return Integer.parseInt(digit.group(1));
        }
        return 0;
    }

    private static String normalizeTermDisplayName(String displayName) {
        String norm = TdtuTodayScheduleEngine.normalizeVietnamese(displayName);
        if (norm.isEmpty()) {
            return "";
        }
        return norm.replaceAll("\\s+", " ").trim();
    }

    private static int findNearestWeekIndex(List<WeekData> weeks, String todayIso) {
        if (weeks == null || weeks.isEmpty()) {
            return -1;
        }
        if (todayIso == null) {
            return 0;
        }
        int bestIdx = 0;
        int bestDist = Integer.MAX_VALUE;
        for (int i = 0; i < weeks.size(); i++) {
            WeekData w = weeks.get(i);
            if (w == null || isBlank(w.startIso)) {
                continue;
            }
            int dist = Math.abs(diffDaysIso(w.startIso, todayIso));
            if (dist < bestDist) {
                bestDist = dist;
                bestIdx = i;
            }
        }
        return bestIdx;
    }

    private static String normalizeHocKyToken(String raw) {
        if (isBlank(raw)) {
            return "";
        }
        String s = raw.trim().toUpperCase(Locale.US);
        if (s.startsWith("HK")) {
            s = s.substring(2).trim();
        }
        return s;
    }

    private static String extractHocKyFromDisplayName(String displayName) {
        if (isBlank(displayName)) {
            return "";
        }
        String upper = displayName.toUpperCase(Locale.US);
        Matcher m = Pattern.compile("\\bHK\\s*([1-9])\\b").matcher(upper);
        if (m.find()) {
            return m.group(1);
        }
        return "";
    }

    public static List<ExamItem> parseExams(String rawJson) {
        return parseExams(rawJson, TdtuTodayScheduleEngine.todayIsoDateVietnam());
    }

    public static List<ExamItem> parseExams(String rawJson, String todayIsoDate) {
        JSONArray arr = extractArray(rawJson, "lstLichThi", "exams", "data", "items", "result");
        String normalizedToday = TdtuTodayScheduleEngine.parseTdtuDate(todayIsoDate);
        List<ExamItem> list = new ArrayList<>();

        for (int i = 0; i < arr.length(); i++) {
            JSONObject obj = arr.optJSONObject(i);
            if (obj == null) {
                continue;
            }
            String stt = firstStr(obj, "STT", "Stt");
            String courseCode = firstStr(obj, "MonHocID", "MaMH", "MaMon");
            String courseName = firstStr(obj, "TenMonHoc", "TenMH", "TenMon");
            if (courseName.isEmpty()) {
                courseName = courseCode;
            }
            String group = firstStr(obj, "NhomThi", "Nhom");
            String subGroup = firstStr(obj, "ToThi", "To");
            String dateIso = firstValidIsoDate(obj, "NgayThi", "NgayThiStr");
            String dateStr = cleanDateDisplay(firstStr(obj, "NgayThiStr"));
            if (dateStr.isEmpty() && dateIso != null) {
                dateStr = isoToDmy(dateIso);
            }
            int thu = parseThu(obj.opt("Thu"));
            if (thu < 2 && dateIso != null) {
                thu = TdtuTodayScheduleEngine.isoDateToTdtuThu(dateIso);
            }
            String startTimeRaw = firstStr(obj, "GioThi", "GioBatDau");
            String startTime = normalizeTimeStr(startTimeRaw);
            int durationMin = firstInt(obj, 60, "ThoiLuong", "Duration");
            if (durationMin <= 0) {
                durationMin = 60;
            }
            String endTime = computeEndTime(startTime, durationMin);
            String room = firstStr(obj, "Phong", "PhongThi");
            String examType = firstStr(obj, "LoaiKyThiStr", "LoaiKyThi", "ExamType");
            String note = firstStr(obj, "GhiChu", "Note");
            int daysFromToday = (normalizedToday != null && dateIso != null)
                    ? diffDaysIso(normalizedToday, dateIso)
                    : Integer.MIN_VALUE;

            list.add(new ExamItem(
                    stt, courseCode, courseName, group, subGroup,
                    dateIso, dateStr, thu, startTime, durationMin, endTime,
                    room, examType, note, daysFromToday
            ));
        }

        Collections.sort(list, new Comparator<ExamItem>() {
            @Override
            public int compare(ExamItem a, ExamItem b) {
                boolean aEmpty = isBlank(a.dateIso);
                boolean bEmpty = isBlank(b.dateIso);
                if (aEmpty != bEmpty) {
                    return aEmpty ? 1 : -1;
                }
                int cmp = safe(a.dateIso).compareTo(safe(b.dateIso));
                if (cmp != 0) {
                    return cmp;
                }
                return safe(a.startTime).compareTo(safe(b.startTime));
            }
        });
        return Collections.unmodifiableList(list);
    }

    public static TuitionSummaryData parseTuitionSummary(String termId, String rawJson) {
        JSONObject root = parseObjectSafe(rawJson);
        String noticeHtml = root != null ? firstStr(root, "LuuY") : "";
        // Explicit null or empty lstStudentTuition[] means no billing record yet; preserve LuuY without fabricating zeros.
        if (root != null && root.has("lstStudentTuition")) {
            JSONArray explicit = root.optJSONArray("lstStudentTuition");
            if (root.isNull("lstStudentTuition") || (explicit != null && explicit.length() == 0)) {
                return new TuitionSummaryData(
                        termId, false, 0d, 0d, 0d, 0d, 0d, 0d, 0d,
                        "", "", "", false, "", "", "", "", noticeHtml
                );
            }
        }
        JSONArray arr = extractArray(rawJson, "lstStudentTuition", "data", "items", "result");
        JSONObject obj = arr.length() > 0 ? arr.optJSONObject(0) : root;
        if (obj == null) {
            return null;
        }
        double totalFee = firstDouble(obj, "Total", "StrTotal", "TongTien", "HocPhi", "StrTongTien", "TotalFee");
        double subTotal = firstDouble(obj, "SubTotal", "StrSubTotal");
        if (subTotal == 0d && totalFee > 0d && !hasAnyKey(obj, "SubTotal", "StrSubTotal")) {
            subTotal = totalFee;
        }
        double paid = firstDouble(obj, "Paid", "StrPaid", "DaThanhToan", "SoTienDaDong", "StrDaThanhToan");
        String[] remainKeys = {"Remain", "StrRemain", "ConLai", "SoTienConLai", "Remaining", "StrConLai"};
        double remaining = firstDouble(obj, remainKeys);
        double discount = firstDouble(obj, "Decrease", "StrDecrease", "MienGiam", "Discount", "StrMienGiam");
        double oldDebt = firstDouble(obj, "DebtBefore", "StrDebtBefore", "NoCu", "OldDebt", "ConNoKyTruoc");
        double credits = firstDouble(obj, "TongTinChi", "SoTinChi", "Credits");
        String status = firstStr(obj, "TrangThaiThanhToan", "TrangThai", "Status");
        String note = firstStr(obj, "Note", "GhiChu");
        String noteBilling = firstStr(obj, "NoteBilling");
        boolean isOverdue = obj.optBoolean("IsBillingQuaHan", false);
        String updatedAtVi = firstStr(obj, "StrThoiGianCapNhatSauCung", "TimeUpdateStr");
        String updatedAtEn = firstStr(obj, "StrThoiGianCapNhatSauCung_EN");
        String startDate = cleanDateDisplay(firstStr(obj, "StrNgayBatDau", "NgayBatDau"));
        String endDate = cleanDateDisplay(firstStr(obj, "StrNgayKetThuc", "NgayKetThuc"));

        if (!hasAnyKey(obj, remainKeys) && totalFee > 0 && paid == 0 && status.isEmpty()) {
            remaining = Math.max(0, totalFee - discount);
        }
        return new TuitionSummaryData(
                termId, true, subTotal, totalFee, paid, remaining, discount, oldDebt, credits, status,
                note, noteBilling, isOverdue, updatedAtVi, updatedAtEn, startDate, endDate, noticeHtml
        );
    }

    public static List<TuitionDetailItem> parseTuitionDetails(String rawJson) {
        JSONArray arr = extractArray(rawJson, "lstChiTietHocPhi", "details", "data", "items", "result");
        List<TuitionDetailItem> list = new ArrayList<>();
        for (int i = 0; i < arr.length(); i++) {
            JSONObject obj = arr.optJSONObject(i);
            if (obj == null) {
                continue;
            }
            String code = firstStr(obj, "MaMH", "SubjectID", "MonHocID");
            String name = firstStr(obj, "TenMH", "TenMonHoc", "SubjectName");
            if (name.isEmpty()) {
                name = code;
            }
            list.add(new TuitionDetailItem(
                    code,
                    name,
                    firstStr(obj, "Nhom", "Group"),
                    firstDouble(obj, "SoTinChi", "Credits"),
                    firstDouble(obj, "StrThanhTien", "ThanhTien", "HocPhi", "Amount"),
                    firstStr(obj, "TrangThaiThanhToan", "TrangThai", "Status")
            ));
        }
        return Collections.unmodifiableList(list);
    }

    public static List<PaymentReceiptItem> parsePaymentReceipts(String rawJson) {
        return parsePaymentReceiptsBundle(rawJson).receipts;
    }

    public static TuitionPaymentsData parsePaymentReceiptsBundle(String rawJson) {
        JSONObject root = parseObjectSafe(rawJson);
        String guideHtml = root != null ? firstStr(root, "HuongDanThanhToan") : "";
        JSONArray arr = extractArray(rawJson, "lstChiTietThanhToan", "payments", "data", "items", "result");
        List<PaymentReceiptItem> list = new ArrayList<>();
        for (int i = 0; i < arr.length(); i++) {
            JSONObject obj = arr.optJSONObject(i);
            if (obj == null) {
                continue;
            }
            list.add(new PaymentReceiptItem(
                    firstStr(obj, "ID", "MaGiaoDich", "TransactionID"),
                    cleanDateDisplay(firstStr(obj, "StrPaidDate", "PaidDate", "NgayThanhToan")),
                    firstDouble(obj, "TotalCost", "StrTotalCost", "SoTien", "Amount"),
                    firstStr(obj, "HinhThucThanhToan", "Method"),
                    firstStr(obj, "HinhThucThanhToanID", "MethodCode"),
                    firstStr(obj, "TrangThaiThanhToan", "TrangThai", "Status"),
                    firstStr(obj, "HuongDanThanhToan", "Guide", "GhiChu")
            ));
        }
        return new TuitionPaymentsData(list, guideHtml);
    }

    public static List<UnbilledCourseItem> parseUnbilledCourses(String rawJson) {
        JSONArray arr = extractArray(rawJson, "lstMonDangKys", "lstMonChuaTinhHocPhi", "data", "items", "result");
        List<UnbilledCourseItem> list = new ArrayList<>();
        for (int i = 0; i < arr.length(); i++) {
            JSONObject obj = arr.optJSONObject(i);
            if (obj == null) {
                continue;
            }
            String code = firstStr(obj, "MonHocID", "MaMH", "SubjectID");
            String name = firstStr(obj, "TenMonHoc", "TenMH", "SubjectName");
            if (name.isEmpty()) {
                name = code;
            }
            list.add(new UnbilledCourseItem(
                    code,
                    name,
                    firstStr(obj, "Nhom", "Group"),
                    cleanDateDisplay(firstStr(obj, "StrNgayDangKy", "NgayDangKy")),
                    firstStr(obj, "TrangThai", "Status")
            ));
        }
        return Collections.unmodifiableList(list);
    }

    public static List<PaymentBatchItem> parsePaymentBatches(String rawJson) {
        JSONArray arr = extractArray(rawJson, "lstChiTietMaDotThanhToan", "data", "items", "result");
        List<PaymentBatchItem> list = new ArrayList<>();
        for (int i = 0; i < arr.length(); i++) {
            JSONObject obj = arr.optJSONObject(i);
            if (obj == null) {
                continue;
            }
            list.add(new PaymentBatchItem(
                    firstStr(obj, "LoaiHoaDonID", "LoaiHoaDon", "InvoiceType"),
                    firstStr(obj, "Comment", "NoiDung", "GhiChu"),
                    cleanDateDisplay(firstStr(obj, "NgayBatDauStr", "NgayBatDau")),
                    cleanDateDisplay(firstStr(obj, "NgayKetThucStr", "NgayKetThuc")),
                    firstDouble(obj, "Total", "StrTotal", "TongTien", "Amount"),
                    firstStr(obj, "TrangThaiThanhToan", "TrangThai", "Status")
            ));
        }
        return Collections.unmodifiableList(list);
    }

    public static String formatPaymentMethod(String method, String methodCode, boolean vi) {
        String cleanMethod = safe(method).trim();
        String code = safe(methodCode).trim().toUpperCase(Locale.US);
        if (!cleanMethod.isEmpty()) {
            return cleanMethod;
        }
        if ("CK".equals(code)) {
            return vi ? "Chuy\u1ec3n kho\u1ea3n (CK)" : "Bank transfer (CK)";
        }
        if ("TM".equals(code)) {
            return vi ? "Ti\u1ec1n m\u1eb7t (TM)" : "Cash (TM)";
        }
        return code;
    }

    public static LocalizedHtmlNotice extractLocalizedHtmlNotice(String html, boolean vi) {
        if (isBlank(html)) {
            return new LocalizedHtmlNotice("", "");
        }
        String segment = html;
        String[] brParts = HTML_BR_SPLIT_PATTERN.split(html);
        if (brParts.length >= 2) {
            segment = vi ? brParts[0] : brParts[1];
        } else {
            String strippedFull = stripHtmlToSummaryText(html);
            int pipe = strippedFull.indexOf('|');
            if (pipe >= 0) {
                String first = strippedFull.substring(0, pipe).trim();
                String second = strippedFull.substring(pipe + 1).trim();
                segment = (!vi && !second.isEmpty()) ? second : first;
            }
        }
        String portalUrl = extractSafeTdtuHttpsUrl(segment);
        if (portalUrl.isEmpty()) {
            portalUrl = extractSafeTdtuHttpsUrl(html);
        }
        String text = stripHtmlToSummaryText(segment).replaceAll("\\s+([.,;:!?])", "$1");
        return new LocalizedHtmlNotice(text, portalUrl);
    }

    private static String extractSafeTdtuHttpsUrl(String html) {
        if (isBlank(html)) {
            return "";
        }
        Matcher m = HTML_HREF_PATTERN.matcher(html);
        while (m.find()) {
            String rawHref = m.group(1);
            String candidate = unescapeHtmlEntities(rawHref != null ? rawHref : "");
            if (isSafeTdtuHttpsUrl(candidate)) {
                return candidate;
            }
        }
        return "";
    }

    private static boolean isSafeTdtuHttpsUrl(String rawUrl) {
        if (isBlank(rawUrl)) {
            return false;
        }
        for (int i = 0; i < rawUrl.length(); i++) {
            char c = rawUrl.charAt(i);
            if (c <= 0x20 || c == 0x7F || c == '\\') {
                return false;
            }
        }
        try {
            java.net.URI uri = new java.net.URI(rawUrl);
            if (!"https".equalsIgnoreCase(uri.getScheme())) {
                return false;
            }
            if (uri.getRawUserInfo() != null) {
                return false;
            }
            int port = uri.getPort();
            if (port != -1 && (port < 1 || port > 65535)) {
                return false;
            }
            String host = uri.getHost();
            if (host == null || host.isEmpty()) {
                return false;
            }
            String lowerHost = host.toLowerCase(Locale.US);
            return lowerHost.equals("tdtu.edu.vn") || lowerHost.endsWith(".tdtu.edu.vn");
        } catch (Exception ignored) {
            return false;
        }
    }

    private static boolean hasAnyKey(JSONObject obj, String... keys) {
        if (obj == null || keys == null) {
            return false;
        }
        for (String key : keys) {
            if (obj.has(key) && !obj.isNull(key)) {
                return true;
            }
        }
        return false;
    }

    public static List<AccountTxItem> parseAccountLedger(String rawJson) {
        JSONArray arr = extractArray(rawJson, "lstTPBienDongTaiKhoan", "data", "items", "result");
        List<AccountTxItem> list = new ArrayList<>();
        for (int i = 0; i < arr.length(); i++) {
            JSONObject obj = arr.optJSONObject(i);
            if (obj == null) {
                continue;
            }
            list.add(new AccountTxItem(
                    firstStr(obj, "ID", "TaiKhoanID", "GiaoDichID"),
                    firstStr(obj, "LoaiGiaoDich", "Type"),
                    firstDouble(obj, "SoTien", "Amount"),
                    firstDouble(obj, "SoDuTK", "SoDu", "Balance"),
                    cleanDateDisplay(firstStr(obj, "ThoiGianThucHienGiaoDich", "ThoiGian", "Time")),
                    firstStr(obj, "NoiDung", "Content", "MoTa")
            ));
        }
        return Collections.unmodifiableList(list);
    }

    public static DrlTermData selectPreferredDrlTerm(List<DrlTermData> terms, String defaultSemesterPref) {
        if (terms == null || terms.isEmpty()) {
            return null;
        }
        DrlTermData firstNonNull = null;
        for (DrlTermData t : terms) {
            if (t != null) {
                firstNonNull = t;
                break;
            }
        }
        if (firstNonNull == null) {
            return null;
        }
        int preferredPart = parseSemesterPartPreference(defaultSemesterPref);
        if (preferredPart >= 1 && preferredPart <= 3) {
            DrlTermData best = null;
            int bestNhhk = Integer.MIN_VALUE;
            for (DrlTermData t : terms) {
                if (t == null || drlTermPart(t) != preferredPart) {
                    continue;
                }
                int nhhk = parseNhhkNumeric(t.nhhk);
                if (best == null || nhhk > bestNhhk) {
                    best = t;
                    bestNhhk = nhhk;
                }
            }
            if (best != null) {
                return best;
            }
        }
        return firstNonNull;
    }

    private static int drlTermPart(DrlTermData t) {
        if (t == null) {
            return 0;
        }
        String nhhk = safe(t.nhhk);
        if (!nhhk.isEmpty()) {
            char last = nhhk.charAt(nhhk.length() - 1);
            if (last == '1') {
                return 1;
            }
            if (last == '2') {
                return 2;
            }
            if (last == '3') {
                return 3;
            }
        }
        String vi = safe(t.label).toLowerCase(Locale.ROOT);
        String en = safe(t.labelEn).toLowerCase(Locale.ROOT);
        if (vi.contains("h\u00e8") || en.contains("summer")) {
            return 3;
        }
        if (vi.contains("h\u1ecdc k\u1ef3 2") || en.contains("2nd") || en.contains("semester 2")) {
            return 2;
        }
        if (vi.contains("h\u1ecdc k\u1ef3 1") || en.contains("1st") || en.contains("semester 1")) {
            return 1;
        }
        return 0;
    }

    private static int parseNhhkNumeric(String nhhk) {
        String s = safe(nhhk);
        if (s.isEmpty()) {
            return -1;
        }
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c < '0' || c > '9') {
                return -1;
            }
        }
        try {
            return Integer.parseInt(s);
        } catch (NumberFormatException ignored) {
            return -1;
        }
    }

    public static List<DrlTermData> parseDrlTerms(String rawJson) {
        JSONArray arr = extractArray(rawJson, "listHocKy", "terms", "lstHocKy", "data", "items", "result");
        List<DrlTermData> list = new ArrayList<>();
        for (int i = 0; i < arr.length(); i++) {
            JSONObject obj = arr.optJSONObject(i);
            if (obj == null) {
                continue;
            }
            String nhhk = firstStr(obj, "NHHK", "nhhk", "TermID", "Id");
            if (nhhk.isEmpty()) {
                continue;
            }
            String vi = firstStr(obj, "TenDayDu", "DisplayName", "Label");
            String en = firstStr(obj, "TenDayDuEn", "DisplayNameEn", "LabelEn");
            list.add(new DrlTermData(nhhk, vi, en));
        }
        return Collections.unmodifiableList(list);
    }

    private static final class KetQuaEventInfo {
        final String eventId;
        final String mucKey;
        final String name;
        final String reason;
        final String dateStr;
        final double bonus;
        final double penalty;

        KetQuaEventInfo(
                String eventId,
                String mucKey,
                String name,
                String reason,
                String dateStr,
                double bonus,
                double penalty
        ) {
            this.eventId = safe(eventId);
            this.mucKey = safe(mucKey);
            this.name = safe(name);
            this.reason = safe(reason);
            this.dateStr = safe(dateStr);
            this.bonus = bonus;
            this.penalty = penalty;
        }
    }

    public static DrlBundle parseDrlBundle(
            List<DrlTermData> terms,
            DrlTermData activeTerm,
            String scoresJson,
            String activitiesJson
    ) {
        return parseDrlBundle(terms, activeTerm, scoresJson, activitiesJson, TdtuM3eStrings.isVietnamese());
    }

    public static DrlBundle parseDrlBundle(
            List<DrlTermData> terms,
            DrlTermData activeTerm,
            String scoresJson,
            String activitiesJson,
            boolean vi
    ) {
        double totalScore = 0d;
        String rating = "";
        List<DrlCategoryItem> categories = new ArrayList<>();
        Map<String, double[]> scoreByMuc = new LinkedHashMap<>();
        Map<String, KetQuaEventInfo> ketQuaByEventId = new LinkedHashMap<>();
        List<DrlActivityItem> evaluationRows = new ArrayList<>();

        JSONObject scoresRoot = parseObjectSafe(scoresJson);
        if (scoresRoot != null) {
            JSONArray ketQua = scoresRoot.optJSONArray("listKetQua");
            if (ketQua != null && ketQua.length() > 0) {
                for (int i = 0; i < ketQua.length(); i++) {
                    JSONObject kq = ketQua.optJSONObject(i);
                    if (kq == null) {
                        continue;
                    }
                    double rowTotal = firstDouble(kq, "DiemTong", "DiemRenLuyen", "TotalScore");
                    if (rowTotal > 0d && totalScore == 0d) {
                        totalScore = rowTotal;
                    }
                    String rowRating = firstStr(kq, "XepLoai", "KetQua", "Rating");
                    if (!rowRating.isEmpty() && rating.isEmpty()) {
                        rating = rowRating;
                    }
                    String mucKey = normalizeDrlMucKey(firstStr(kq, "MucID", "Muc", "CategoryID"));
                    double rowBonus = 0d;
                    double rowPenalty = 0d;
                    double d = firstDouble(kq, "Diem", "TongDiem");
                    double dc = firstDouble(kq, "DiemCong", "Bonus");
                    double dt = firstDouble(kq, "DiemTru", "Penalty");
                    if (dc != 0d || dt != 0d) {
                        rowBonus = Math.abs(dc);
                        rowPenalty = Math.abs(dt);
                    } else if (d > 0d) {
                        rowBonus = d;
                    } else if (d < 0d) {
                        rowPenalty = Math.abs(d);
                    }
                    if (!mucKey.isEmpty()) {
                        double[] acc = scoreByMuc.get(mucKey);
                        if (acc == null) {
                            acc = new double[2]; // [0]=bonus, [1]=penalty
                            scoreByMuc.put(mucKey, acc);
                        }
                        acc[0] += rowBonus;
                        acc[1] += rowPenalty;
                    }

                    int maSuKien = firstInt(kq, -1, "MaSuKien", "SuKienID", "EventID");
                    String noiDung = firstStr(kq, "NoiDungDanhGia", "TenSuKien", "NoiDung", "Name");
                    String lyDo = firstStr(kq, "LyDo", "KetQua", "GhiChu", "Reason");
                    if (isNumericOnly(lyDo)) {
                        lyDo = "";
                    }
                    String dateStr = cleanDateDisplay(firstStr(kq,
                            "ThoiGianToChucStr", "NgayDanhGia", "NgayTaoStr", "ThoiGian"));

                    if (maSuKien > 0) {
                        String eventId = String.valueOf(maSuKien);
                        KetQuaEventInfo prev = ketQuaByEventId.get(eventId);
                        if (prev == null) {
                            ketQuaByEventId.put(eventId, new KetQuaEventInfo(
                                    eventId, mucKey, noiDung, lyDo, dateStr, rowBonus, rowPenalty));
                        } else {
                            ketQuaByEventId.put(eventId, new KetQuaEventInfo(
                                    eventId,
                                    !prev.mucKey.isEmpty() ? prev.mucKey : mucKey,
                                    !prev.name.isEmpty() ? prev.name : noiDung,
                                    !prev.reason.isEmpty() ? prev.reason : lyDo,
                                    !prev.dateStr.isEmpty() ? prev.dateStr : dateStr,
                                    prev.bonus + rowBonus,
                                    prev.penalty + rowPenalty
                            ));
                        }
                    } else if (maSuKien == 0 && (!noiDung.isEmpty() || !lyDo.isEmpty()
                            || rowBonus != 0d || rowPenalty != 0d)) {
                        evaluationRows.add(new DrlActivityItem(
                                "eval-" + (mucKey.isEmpty() ? "x" : mucKey) + "-" + i,
                                "",
                                !noiDung.isEmpty() ? noiDung : lyDo,
                                dateStr,
                                rowBonus,
                                rowPenalty,
                                lyDo,
                                mucKey,
                                true
                        ));
                    }
                }
            } else {
                totalScore = firstDouble(scoresRoot, "DiemTong", "DiemRenLuyen", "TongDiem", "diemRenLuyen");
                rating = firstStr(scoresRoot, "XepLoai", "KetQua");
            }
        }

        // Parse listSuKien, enrich from ketQuaByEventId, and dedup positive SuKienIDs
        List<DrlActivityItem> suKienItems = new ArrayList<>();
        Set<String> seenPositiveEventIds = new HashSet<>();
        JSONArray acts = extractArray(activitiesJson, "listSuKien", "activities", "data", "items", "result");
        for (int i = 0; i < acts.length(); i++) {
            JSONObject a = acts.optJSONObject(i);
            if (a == null) {
                continue;
            }
            String suKienId = firstStr(a, "SuKienID", "ID", "Id");
            int parsedSuKienId = firstInt(a, -1, "SuKienID", "ID", "Id");
            String eventKey = parsedSuKienId > 0 ? String.valueOf(parsedSuKienId) : "";
            if (!eventKey.isEmpty() && !seenPositiveEventIds.add(eventKey)) {
                continue;
            }

            double bonus = firstDouble(a, "DiemCong", "Bonus");
            double penalty = firstDouble(a, "DiemTru", "Penalty");
            if (bonus == 0d && penalty == 0d) {
                double diem = firstDouble(a, "Diem");
                if (diem > 0d) {
                    bonus = diem;
                } else if (diem < 0d) {
                    penalty = Math.abs(diem);
                }
            }
            String mucKey = normalizeDrlMucKey(firstStr(a, "Muc", "MucID", "CategoryID"));
            String result = firstStr(a, "KetQua", "TrangThai", "Result");
            if (isNumericOnly(result)) {
                result = "";
            }
            KetQuaEventInfo kqInfo = !eventKey.isEmpty() ? ketQuaByEventId.get(eventKey) : null;
            if (kqInfo != null) {
                if (mucKey.isEmpty() && !kqInfo.mucKey.isEmpty()) {
                    mucKey = kqInfo.mucKey;
                }
                if (result.isEmpty() && !kqInfo.reason.isEmpty()) {
                    result = kqInfo.reason;
                }
                if (bonus == 0d && penalty == 0d && (kqInfo.bonus != 0d || kqInfo.penalty != 0d)) {
                    bonus = kqInfo.bonus;
                    penalty = kqInfo.penalty;
                }
            }
            if (result.isEmpty() && a.has("IsThamGia") && !a.isNull("IsThamGia")) {
                result = a.optBoolean("IsThamGia", false)
                        ? (vi ? "Đã tham gia" : "Attended")
                        : "";
            }
            String code = firstStr(a, "MaSuKien", "Code");
            String name = firstStr(a, "TenSuKien", "Name");
            String startStr = cleanDateDisplay(firstStr(a,
                    "ThoiGianToChucStr", "ThoiGianBatDauStr", "ThoiGianToChuc", "ThoiGianBatDau"));
            suKienItems.add(new DrlActivityItem(
                    suKienId,
                    code,
                    name,
                    startStr,
                    bonus,
                    penalty,
                    result,
                    mucKey,
                    false
            ));
        }

        // Merge order: evaluationRows (head) -> listSuKien -> remaining unseen listKetQua positive event rows
        List<DrlActivityItem> activities = new ArrayList<>(
                evaluationRows.size() + suKienItems.size() + ketQuaByEventId.size());
        activities.addAll(evaluationRows);
        activities.addAll(suKienItems);
        for (KetQuaEventInfo kqInfo : ketQuaByEventId.values()) {
            if (!seenPositiveEventIds.contains(kqInfo.eventId)) {
                activities.add(new DrlActivityItem(
                        kqInfo.eventId,
                        kqInfo.eventId,
                        !kqInfo.name.isEmpty() ? kqInfo.name : kqInfo.reason,
                        kqInfo.dateStr,
                        kqInfo.bonus,
                        kqInfo.penalty,
                        kqInfo.reason,
                        kqInfo.mucKey,
                        false
                ));
            }
        }

        boolean[] assigned = new boolean[activities.size()];
        if (scoresRoot != null) {
            JSONArray cats = scoresRoot.optJSONArray("listMucSuKien");
            if (cats != null) {
                for (int i = 0; i < cats.length(); i++) {
                    JSONObject c = cats.optJSONObject(i);
                    if (c == null) {
                        continue;
                    }
                    String mucCode = firstStr(c, "Muc");
                    String rawId = firstStr(c, "MucID", "ID", "Id");
                    String catId = !mucCode.isEmpty() ? mucCode : rawId;
                    String catKey = normalizeDrlMucKey(catId);
                    String rawIdKey = normalizeDrlMucKey(rawId);

                    String tenVi = firstStr(c, "Ten", "TenMuc", "NoiDung", "MoTa", "Name");
                    String tenEn = firstStr(c, "Ten_En", "TenEn", "NameEn");
                    String shortName = localizeDrlCategoryTitle(catKey, tenVi, tenEn, vi);
                    String displayName;
                    if (!mucCode.isEmpty() && !shortName.isEmpty() && !shortName.equalsIgnoreCase(mucCode)) {
                        displayName = mucCode + " - " + shortName;
                    } else if (!shortName.isEmpty()) {
                        displayName = shortName;
                    } else {
                        displayName = mucCode;
                    }

                    List<DrlActivityItem> catActivities = new ArrayList<>();
                    for (int j = 0; j < activities.size(); j++) {
                        if (assigned[j]) {
                            continue;
                        }
                        DrlActivityItem act = activities.get(j);
                        String actKey = normalizeDrlMucKey(act.categoryId);
                        if (actKey.isEmpty()) {
                            continue;
                        }
                        if (actKey.equals(catKey) || (!rawIdKey.isEmpty() && actKey.equals(rawIdKey))) {
                            catActivities.add(act);
                            assigned[j] = true;
                        }
                    }

                    double rawMax = firstDouble(c, "MaxDiem", "DiemToiDa", "MaxScore");
                    double maxScore = rawMax > 0d ? Math.min(DRL_CATEGORY_CAP, rawMax) : DRL_CATEGORY_CAP;

                    double bonus = firstDouble(c, "DiemCong", "Bonus");
                    double penalty = firstDouble(c, "DiemTru", "Penalty");
                    double rawTotal = firstDouble(c, "TongDiem", "Total");
                    if (rawTotal == 0d && (bonus != 0d || penalty != 0d)) {
                        rawTotal = bonus - penalty;
                    }

                    double[] agg = scoreByMuc.get(catKey);
                    if (agg == null && !rawIdKey.isEmpty()) {
                        agg = scoreByMuc.get(rawIdKey);
                    }
                    if (agg != null && bonus == 0d && penalty == 0d && rawTotal == 0d) {
                        bonus = agg[0];
                        penalty = agg[1];
                        rawTotal = bonus - penalty;
                    } else if (scoreByMuc.isEmpty() && agg == null && bonus == 0d && penalty == 0d && rawTotal == 0d
                            && !catActivities.isEmpty()) {
                        for (DrlActivityItem act : catActivities) {
                            bonus += act.bonus;
                            penalty += act.penalty;
                        }
                        rawTotal = bonus - penalty;
                    }

                    categories.add(new DrlCategoryItem(
                            catId, displayName, shortName, tenVi, tenEn, bonus, penalty, rawTotal, maxScore, catActivities));
                }
            }
        }

        Collections.sort(categories, new Comparator<DrlCategoryItem>() {
            @Override
            public int compare(DrlCategoryItem a, DrlCategoryItem b) {
                return Integer.compare(drlCanonicalRank(a.id), drlCanonicalRank(b.id));
            }
        });

        double sumCappedCats = 0d;
        for (DrlCategoryItem item : categories) {
            sumCappedCats += item.total;
        }
        if (totalScore == 0d && sumCappedCats > 0d) {
            totalScore = Math.min(100.0d, sumCappedCats);
        }
        if (rating.isEmpty() && totalScore > 0d) {
            rating = deriveDrlRating(totalScore, vi);
        }

        List<DrlActivityItem> uncategorized = new ArrayList<>();
        for (int j = 0; j < activities.size(); j++) {
            if (!assigned[j]) {
                uncategorized.add(activities.get(j));
            }
        }

        return new DrlBundle(terms, activeTerm, totalScore, rating, categories, activities, uncategorized);
    }

    public static List<NoticeItem> parseNotices(
            String rawJson,
            boolean isImportantDefault,
            boolean isPersonalInbox
    ) {
        return parseNotices(rawJson, isImportantDefault, isPersonalInbox, TdtuM3eStrings.isVietnamese());
    }

    public static List<NoticeItem> parseNotices(
            String rawJson,
            boolean isImportantDefault,
            boolean isPersonalInbox,
            boolean vi
    ) {
        if (isPersonalInbox) {
            JSONObject root = parseObjectSafe(rawJson);
            if (root != null) {
                JSONArray activeArr = findArrayByKey(root, "lstNotification");
                JSONArray allArr = findArrayByKey(root, "lstNotificationAll");
                if (activeArr != null || allArr != null) {
                    List<NoticeItem> primary = parseNoticeArray(activeArr, isImportantDefault, true, vi);
                    List<NoticeItem> secondary = parseNoticeArray(allArr, isImportantDefault, true, vi);
                    return mergeNoticeLists(primary, secondary);
                }
            }
        }
        JSONArray arr = extractArray(rawJson,
                "lstThongBaoSinhVien", "lstNotification", "lstNotificationAll",
                "data", "lstThongBao", "listThongBao", "listNoti", "notifications",
                "items", "result", "lstData");
        return parseNoticeArray(arr, isImportantDefault, isPersonalInbox, vi);
    }

    private static JSONArray findArrayByKey(JSONObject root, String targetKey) {
        if (root == null || targetKey == null) {
            return null;
        }
        JSONArray direct = root.optJSONArray(targetKey);
        if (direct != null) {
            return direct;
        }
        String[] wrappers = {"data", "result"};
        for (String w : wrappers) {
            JSONObject nested = root.optJSONObject(w);
            if (nested != null) {
                JSONArray arr = nested.optJSONArray(targetKey);
                if (arr != null) {
                    return arr;
                }
            }
        }
        return null;
    }

    private static List<NoticeItem> parseNoticeArray(
            JSONArray arr,
            boolean isImportantDefault,
            boolean isPersonalInbox,
            boolean vi
    ) {
        if (arr == null || arr.length() == 0) {
            return Collections.emptyList();
        }
        List<NoticeItem> list = new ArrayList<>();
        for (int i = 0; i < arr.length(); i++) {
            JSONObject obj = arr.optJSONObject(i);
            if (obj == null) {
                continue;
            }
            String id = firstStr(obj,
                    "notificationId", "NotificationID", "id", "tinTucID",
                    "ThongBaoID", "thongBaoID", "ID", "Id", "TinTucID");
            String title = vi
                    ? firstStr(obj, "tieuDe", "TieuDe", "TieuDe_VI", "Title", "title", "tieuDeEn", "TieuDe_EN")
                    : firstStr(obj, "tieuDeEn", "TieuDe_EN", "tieuDe", "TieuDe", "TieuDe_VI", "Title", "title");
            if (title.isEmpty() && !isPersonalInbox) {
                continue;
            }
            String dateStr = cleanDateDisplay(firstStr(obj,
                    "ngayDangStr", "NgayDangStr", "ngayDang", "NgayDang",
                    "ngayTao", "NgayTaoStr", "NgayTao", "CreatedDate", "Date"));
            String summary = vi
                    ? firstStr(obj, "tomTatNoiDung", "TomTat", "Summary", "Description", "tomTatNoiDungEn")
                    : firstStr(obj, "tomTatNoiDungEn", "tomTatNoiDung", "TomTat", "Summary", "Description");
            String department = firstStr(obj,
                    "tenDonViQuanLy", "tenTheLoai", "TenChuDe", "PhongBan", "TenPhongBan", "Department");
            boolean isImportant = isImportantDefault
                    || obj.optBoolean("quanTrong", false)
                    || obj.optBoolean("isPinned", false)
                    || obj.optBoolean("IsQuanTrong", false)
                    || obj.optBoolean("isImportant", false);
            boolean isUnread = parseUnreadFlag(obj);
            String html = vi
                    ? firstStr(obj, "noiDung", "NoiDung", "Content", "Body", "noiDungEn")
                    : firstStr(obj, "noiDungEn", "noiDung", "NoiDung", "Content", "Body");
            String detailUrl = sanitizeNoticeDetailUrl(
                    firstStr(obj, "Url", "Link", "link", "DetailUrl", "LinkUrl"));
            List<AttachmentItem> attachments = parseAttachments(obj, vi);

            list.add(new NoticeItem(
                    id, title, dateStr, summary, department, isImportant,
                    isUnread, html, detailUrl, attachments, isPersonalInbox
            ));
        }
        return Collections.unmodifiableList(list);
    }

    private static boolean parseUnreadFlag(JSONObject obj) {
        if (obj == null) {
            return false;
        }
        String[] keys = {"IsDaXem", "isRead", "daXem", "DaXem"};
        for (String key : keys) {
            if (!obj.has(key) || obj.isNull(key)) {
                continue;
            }
            Object val = obj.opt(key);
            if (val instanceof Boolean) {
                return !((Boolean) val);
            }
            if (val instanceof Number) {
                return ((Number) val).intValue() == 0;
            }
            if (val instanceof String) {
                String norm = ((String) val).trim().toLowerCase(Locale.ROOT);
                if ("true".equals(norm) || "1".equals(norm)) {
                    return false;
                }
                if ("false".equals(norm) || "0".equals(norm)) {
                    return true;
                }
            }
        }
        return false;
    }

    public static List<NoticeTopic> parseNoticeTopics(String rawJson) {
        JSONArray arr = extractArray(rawJson, "lstChuDe", "chuDe", "topics", "data", "items", "result");
        List<NoticeTopic> list = new ArrayList<>();
        Set<Integer> seenIds = new HashSet<>();
        for (int i = 0; i < arr.length(); i++) {
            JSONObject obj = arr.optJSONObject(i);
            if (obj == null) {
                continue;
            }
            int id = firstInt(obj, -1, "id", "ID", "chuDeID", "ChuDeID");
            if (id <= 0 || !seenIds.add(id)) {
                continue;
            }
            String nameVi = firstStr(obj, "ten", "Ten", "tenChuDe", "TenChuDe", "name", "Name");
            String nameEn = firstStr(obj, "ten_en", "tenEn", "Ten_EN", "TenEn", "nameEn", "NameEn");
            if (nameVi.isEmpty() && nameEn.isEmpty()) {
                continue;
            }
            int count = firstInt(obj, 0, "tongSo", "TongSo", "soLuong", "SoLuong", "count", "Count");
            int unreadCount = firstInt(obj, 0, "soLuongTinChuaXem", "SoLuongTinChuaXem", "unreadCount", "UnreadCount");
            list.add(new NoticeTopic(id, nameVi, nameEn, count, unreadCount));
        }
        return Collections.unmodifiableList(list);
    }

    public static List<NoticeTopic> sortTopicsByActivity(List<NoticeTopic> topics, final boolean vi) {
        if (topics == null || topics.isEmpty()) {
            return Collections.emptyList();
        }
        List<NoticeTopic> filtered = new ArrayList<>();
        Set<Integer> seenIds = new HashSet<>();
        for (NoticeTopic t : topics) {
            if (t == null || t.id <= 0 || !seenIds.add(t.id)) {
                continue;
            }
            if (t.localizedName(vi).trim().isEmpty()) {
                continue;
            }
            filtered.add(t);
        }
        Collections.sort(filtered, new Comparator<NoticeTopic>() {
            @Override
            public int compare(NoticeTopic a, NoticeTopic b) {
                int c = Integer.compare(b.count, a.count);
                if (c != 0) {
                    return c;
                }
                int u = Integer.compare(b.unreadCount, a.unreadCount);
                if (u != 0) {
                    return u;
                }
                String na = a.localizedName(vi).toLowerCase(Locale.ROOT);
                String nb = b.localizedName(vi).toLowerCase(Locale.ROOT);
                return na.compareTo(nb);
            }
        });
        return Collections.unmodifiableList(filtered);
    }

    public static List<NoticeTopic> selectQuickTopics(List<NoticeTopic> sortedTopics, int selectedTopicId, int maxVisible) {
        if (sortedTopics == null || sortedTopics.isEmpty() || maxVisible <= 0) {
            return Collections.emptyList();
        }
        int prefixLen = Math.min(maxVisible, sortedTopics.size());
        List<NoticeTopic> prefix = new ArrayList<>(sortedTopics.subList(0, prefixLen));
        if (selectedTopicId > 0) {
            for (NoticeTopic t : prefix) {
                if (t != null && t.id == selectedTopicId) {
                    return Collections.unmodifiableList(prefix);
                }
            }
            for (int i = prefixLen; i < sortedTopics.size(); i++) {
                NoticeTopic t = sortedTopics.get(i);
                if (t != null && t.id == selectedTopicId) {
                    List<NoticeTopic> promoted = new ArrayList<>(prefixLen);
                    promoted.add(t);
                    for (int j = 0; j < maxVisible - 1 && j < prefix.size(); j++) {
                        promoted.add(prefix.get(j));
                    }
                    return Collections.unmodifiableList(promoted);
                }
            }
        }
        return Collections.unmodifiableList(prefix);
    }

    public static List<NoticeItem> mergeNoticeLists(List<NoticeItem> primary, List<NoticeItem> secondary) {
        Map<String, NoticeItem> merged = new LinkedHashMap<>();
        addNoticesToMergeMap(merged, primary);
        addNoticesToMergeMap(merged, secondary);
        if (merged.isEmpty()) {
            return Collections.emptyList();
        }
        List<NoticeItem> list = new ArrayList<>(merged.values());
        Collections.sort(list, new Comparator<NoticeItem>() {
            @Override
            public int compare(NoticeItem a, NoticeItem b) {
                String isoA = TdtuTodayScheduleEngine.parseTdtuDate(a.dateStr);
                String isoB = TdtuTodayScheduleEngine.parseTdtuDate(b.dateStr);
                if (isoA == null && isoB == null) {
                    return 0;
                }
                if (isoA == null) {
                    return 1;
                }
                if (isoB == null) {
                    return -1;
                }
                return isoB.compareTo(isoA);
            }
        });
        return Collections.unmodifiableList(list);
    }

    private static void addNoticesToMergeMap(Map<String, NoticeItem> map, List<NoticeItem> items) {
        if (items == null || items.isEmpty()) {
            return;
        }
        for (NoticeItem item : items) {
            if (item == null) {
                continue;
            }
            String key = !item.id.isEmpty() ? ("id:" + item.id) : ("td:" + item.title + "|" + item.dateStr);
            NoticeItem existing = map.get(key);
            if (existing == null) {
                map.put(key, item);
            } else {
                map.put(key, combineNoticeItems(existing, item));
            }
        }
    }

    private static NoticeItem combineNoticeItems(NoticeItem a, NoticeItem b) {
        String id = !a.id.isEmpty() ? a.id : b.id;
        String title = !a.title.isEmpty() ? a.title : b.title;
        String dateStr = !a.dateStr.isEmpty() ? a.dateStr : b.dateStr;
        String summary = b.summary.length() > a.summary.length() ? b.summary : a.summary;
        String department = !a.department.isEmpty() ? a.department : b.department;
        boolean isImportant = a.isImportant || b.isImportant;
        boolean isUnread = a.isUnread || b.isUnread;
        String html = b.htmlContent.length() > a.htmlContent.length() ? b.htmlContent : a.htmlContent;
        String detailUrl = !a.detailUrl.isEmpty() ? a.detailUrl : b.detailUrl;
        List<AttachmentItem> attachments = a.attachments.size() >= b.attachments.size()
                ? a.attachments : b.attachments;
        boolean isPersonal = a.isPersonalInbox || b.isPersonalInbox;
        return new NoticeItem(
                id, title, dateStr, summary, department, isImportant,
                isUnread, html, detailUrl, attachments, isPersonal
        );
    }

    public static NoticeItem parseNoticeDetail(NoticeItem base, String rawJson) {
        JSONObject root = parseObjectSafe(rawJson);
        if (root == null) {
            return base;
        }
        JSONObject detail = null;
        JSONObject wrapper = root.optJSONObject("thongBaoSinhVienChiTiet");
        if (wrapper != null) {
            JSONObject innerResult = wrapper.optJSONObject("result");
            detail = innerResult != null ? innerResult : wrapper;
        }
        if (detail == null) {
            detail = root.optJSONObject("data");
        }
        if (detail == null) {
            detail = root.optJSONObject("thongBao");
        }
        if (detail == null) {
            detail = root;
        }
        boolean vi = TdtuM3eStrings.isVietnamese();
        String html = vi
                ? firstStr(detail, "noiDung", "NoiDung", "Content", "Body", "HtmlContent", "noiDungEn")
                : firstStr(detail, "noiDungEn", "noiDung", "NoiDung", "Content", "Body", "HtmlContent");
        List<AttachmentItem> attachments = parseAttachments(detail, vi);
        if (attachments.isEmpty() && wrapper != null && detail != wrapper) {
            attachments = parseAttachments(wrapper, vi);
        }
        if (attachments.isEmpty() && detail != root) {
            attachments = parseAttachments(root, vi);
        }
        if (base == null) {
            String title = vi
                    ? firstStr(detail, "tieuDe", "TieuDe", "TieuDe_VI", "Title", "title", "tieuDeEn", "TieuDe_EN")
                    : firstStr(detail, "tieuDeEn", "TieuDe_EN", "tieuDe", "TieuDe", "TieuDe_VI", "Title", "title");
            String summary = vi
                    ? firstStr(detail, "tomTatNoiDung", "TomTat", "Summary", "Description", "tomTatNoiDungEn")
                    : firstStr(detail, "tomTatNoiDungEn", "tomTatNoiDung", "TomTat", "Summary", "Description");
            return new NoticeItem(
                    firstStr(detail,
                            "notificationId", "NotificationID", "id", "tinTucID",
                            "ThongBaoID", "thongBaoID", "ID", "Id", "TinTucID"),
                    title,
                    cleanDateDisplay(firstStr(detail,
                            "ngayDangStr", "NgayDangStr", "ngayDang", "NgayDang",
                            "ngayTao", "NgayTaoStr", "NgayTao", "CreatedDate", "Date")),
                    summary,
                    firstStr(detail,
                            "tenDonViQuanLy", "tenTheLoai", "TenChuDe", "PhongBan", "TenPhongBan", "Department"),
                    detail.optBoolean("quanTrong", false)
                            || detail.optBoolean("isPinned", false)
                            || detail.optBoolean("IsQuanTrong", false)
                            || detail.optBoolean("isImportant", false),
                    parseUnreadFlag(detail),
                    html,
                    sanitizeNoticeDetailUrl(firstStr(detail, "Url", "Link", "link", "DetailUrl", "LinkUrl")),
                    attachments,
                    false
            );
        }
        return base.withDetail(html, attachments);
    }

    private static List<AttachmentItem> parseAttachments(JSONObject obj, boolean vi) {
        if (obj == null) {
            return Collections.emptyList();
        }
        JSONArray arr = null;
        String[] keys = {"listFileDinhKem", "lstFileDinhKem", "files", "attachments", "FileDinhKem"};
        for (String key : keys) {
            JSONArray candidate = obj.optJSONArray(key);
            if (candidate != null && candidate.length() > 0) {
                arr = candidate;
                break;
            }
        }
        if (arr == null) {
            return Collections.emptyList();
        }
        List<AttachmentItem> list = new ArrayList<>();
        for (int i = 0; i < arr.length(); i++) {
            JSONObject f = arr.optJSONObject(i);
            if (f == null) {
                continue;
            }
            String url = firstStr(f, "duongDanFile", "urlFile", "link", "path", "Url", "URL", "Link", "FileUrl", "Path");
            url = resolveAttachmentUrl(url);
            if (url.isEmpty()) {
                continue;
            }
            String name = vi
                    ? firstStr(f, "tenFile", "TenFile", "tenFileEn", "TenFile_En", "FileName", "Name")
                    : firstStr(f, "tenFileEn", "TenFile_En", "tenFile", "TenFile", "FileName", "Name");
            if (name.isEmpty()) {
                name = url;
            }
            list.add(new AttachmentItem(name, url));
        }
        return Collections.unmodifiableList(list);
    }

    public static List<NewsItem> parseNews(String rawJson) {
        JSONArray arr = extractArray(rawJson, "data", "lstTinTuc", "items", "result");
        List<NewsItem> list = new ArrayList<>();
        for (int i = 0; i < arr.length(); i++) {
            JSONObject obj = arr.optJSONObject(i);
            if (obj == null) {
                continue;
            }
            String id = firstStr(obj, "ID", "id");
            String title = "";
            String articlePath = "";

            JSONObject titleObj = obj.optJSONObject("Title");
            if (titleObj != null) {
                JSONObject aObj = titleObj.optJSONObject("A");
                if (aObj != null) {
                    title = unescapeHtmlEntities(firstStr(aObj, "Text", "text"));
                    articlePath = sanitizeNewsArticlePath(firstStr(aObj, "Href", "href"));
                }
            }
            if (title.isEmpty()) {
                Object rawTitle = obj.opt("Title");
                if (rawTitle instanceof String && !isBlank((String) rawTitle)) {
                    title = unescapeHtmlEntities(((String) rawTitle).trim());
                } else {
                    title = unescapeHtmlEntities(firstStr(obj, "TieuDe", "tieuDe", "title"));
                }
            }
            if (title.isEmpty()) {
                continue;
            }

            String description = rawStr(obj, "Description", "description");
            String imageUrl = validateHttpsImageUrl(firstStr(obj, "ImageUrl", "imageUrl"));
            if (imageUrl.isEmpty() && !description.isEmpty()) {
                Matcher imgMatcher = NEWS_IMG_SRC_PATTERN.matcher(description);
                if (imgMatcher.find()) {
                    imageUrl = validateHttpsImageUrl(unescapeHtmlEntities(imgMatcher.group(1)));
                }
            }

            String summary = extractNewsSummary(description);
            String dateStr = normalizeNewsDate(firstStr(obj,
                    "PubDate", "pubDate", "ngayDangStr", "NgayDangStr", "ngayDang", "NgayDang"));

            list.add(new NewsItem(id, title, articlePath, imageUrl, summary, dateStr, ""));
        }
        return Collections.unmodifiableList(list);
    }

    public static String parseNewsDetailHtml(String rawHtml) {
        if (isBlank(rawHtml)) {
            return "";
        }
        String trimmed = rawHtml.startsWith("\uFEFF") ? rawHtml.substring(1).trim() : rawHtml.trim();
        if (trimmed.isEmpty()) {
            return "";
        }
        String lower = trimmed.toLowerCase(Locale.ROOT);
        if ("not found".equals(lower)
                || (lower.contains("content=\"not found\"") && trimmed.length() < 512)
                || (lower.contains("content='not found'") && trimmed.length() < 512)) {
            return "";
        }
        return trimmed;
    }

    private static String sanitizeNewsArticlePath(String rawHref) {
        if (isBlank(rawHref)) {
            return "";
        }
        String trimmed = unescapeHtmlEntities(rawHref.trim());
        for (int i = 0; i < trimmed.length(); i++) {
            char c = trimmed.charAt(i);
            if (c <= ' ' || c == 0x7F) {
                return "";
            }
        }
        if (trimmed.startsWith("/") && !trimmed.startsWith("//")) {
            return trimmed;
        }
        String lower = trimmed.toLowerCase(Locale.ROOT);
        String originPrefix = NEWS_BASE_ORIGIN + "/";
        if (lower.startsWith(originPrefix)) {
            return trimmed.substring(NEWS_BASE_ORIGIN.length());
        }
        return "";
    }

    private static String validateHttpsImageUrl(String rawUrl) {
        if (isBlank(rawUrl)) {
            return "";
        }
        String trimmed = rawUrl.trim();
        String lower = trimmed.toLowerCase(Locale.ROOT);
        String candidate;
        if (lower.startsWith("https://")) {
            candidate = trimmed;
        } else if (trimmed.startsWith("//") && !trimmed.startsWith("///")) {
            candidate = "https:" + trimmed;
        } else if (lower.startsWith("/sites/")) {
            candidate = NEWS_BASE_ORIGIN + trimmed;
        } else {
            return "";
        }
        return M3eImageLoader.isSafeImageUrl(candidate) ? candidate : "";
    }

    private static String extractNewsSummary(String descriptionHtml) {
        if (isBlank(descriptionHtml)) {
            return "";
        }
        String postBody = extractPostBodyHtml(descriptionHtml);
        String collapsed = stripHtmlToSummaryText(postBody);
        if (collapsed.isEmpty() && postBody != descriptionHtml) {
            collapsed = stripHtmlToSummaryText(descriptionHtml);
        }
        if (collapsed.length() <= NEWS_SUMMARY_MAX_CHARS) {
            return collapsed;
        }
        int cut = collapsed.lastIndexOf(' ', NEWS_SUMMARY_MAX_CHARS - 3);
        if (cut < NEWS_SUMMARY_MAX_CHARS / 2) {
            cut = NEWS_SUMMARY_MAX_CHARS - 3;
        }
        return collapsed.substring(0, cut).trim() + "...";
    }

    private static String extractPostBodyHtml(String html) {
        Matcher openMatcher = NEWS_POST_BODY_OPEN_PATTERN.matcher(html);
        if (!openMatcher.find()) {
            return html;
        }
        int contentStart = openMatcher.end();
        Matcher divMatcher = NEWS_DIV_TAG_PATTERN.matcher(html);
        divMatcher.region(contentStart, html.length());
        int depth = 1;
        while (divMatcher.find()) {
            boolean isClosing = "/".equals(divMatcher.group(1));
            if (isClosing) {
                depth--;
                if (depth == 0) {
                    return html.substring(contentStart, divMatcher.start());
                }
            } else if (!divMatcher.group(0).endsWith("/>")) {
                depth++;
            }
        }
        return html.substring(contentStart);
    }

    private static String stripHtmlToSummaryText(String source) {
        if (isBlank(source)) {
            return "";
        }
        String noScripts = NEWS_STRIP_SCRIPT_STYLE_PATTERN.matcher(source).replaceAll(" ");
        String noTags = NEWS_HTML_TAG_PATTERN.matcher(noScripts).replaceAll(" ");
        String unescaped = unescapeHtmlEntities(noTags);
        return unescaped.replaceAll("\\s+", " ").trim();
    }

    private static String normalizeNewsDate(String rawDate) {
        if (isBlank(rawDate)) {
            return "";
        }
        String trimmed = rawDate.trim();
        Matcher weekdayMatch = NEWS_PUB_DATE_WEEKDAY_PATTERN.matcher(trimmed);
        if (weekdayMatch.matches()) {
            String formatted = formatDmyFromNumbers(
                    weekdayMatch.group(2), weekdayMatch.group(1), weekdayMatch.group(3));
            if (!formatted.isEmpty()) {
                return formatted;
            }
        }
        String iso = TdtuTodayScheduleEngine.parseTdtuDate(trimmed);
        if (iso != null) {
            return isoToDmy(iso);
        }
        Matcher genericSlash = NEWS_PUB_DATE_PATTERN.matcher(trimmed);
        if (genericSlash.matches()) {
            try {
                int first = Integer.parseInt(genericSlash.group(1));
                int second = Integer.parseInt(genericSlash.group(2));
                int year = Integer.parseInt(genericSlash.group(3));
                if (first > 12 && second >= 1 && second <= 12) {
                    return String.format(Locale.US, "%02d/%02d/%04d", first, second, year);
                }
                if (second > 12 && first >= 1 && first <= 12) {
                    return String.format(Locale.US, "%02d/%02d/%04d", second, first, year);
                }
                if (first >= 1 && first <= 12 && second >= 1 && second <= 31) {
                    return String.format(Locale.US, "%02d/%02d/%04d", second, first, year);
                }
            } catch (NumberFormatException ignored) {
            }
        }
        return cleanDateDisplay(trimmed);
    }

    private static String formatDmyFromNumbers(String dayStr, String monthStr, String yearStr) {
        try {
            int day = Integer.parseInt(dayStr);
            int month = Integer.parseInt(monthStr);
            int year = Integer.parseInt(yearStr);
            if (year >= 1900 && year <= 2100 && month >= 1 && month <= 12 && day >= 1 && day <= 31) {
                return String.format(Locale.US, "%02d/%02d/%04d", day, month, year);
            }
        } catch (NumberFormatException ignored) {
        }
        return "";
    }

    private static String unescapeHtmlEntities(String input) {
        if (input == null || input.indexOf('&') < 0) {
            return input != null ? input : "";
        }
        String s = input
                .replace("&nbsp;", " ")
                .replace("&quot;", "\"")
                .replace("&apos;", "'")
                .replace("&#039;", "'")
                .replace("&#39;", "'")
                .replace("&lt;", "<")
                .replace("&gt;", ">");
        Matcher numMatcher = NEWS_NUMERIC_ENTITY_PATTERN.matcher(s);
        StringBuffer sb = new StringBuffer();
        while (numMatcher.find()) {
            String code = numMatcher.group(1);
            String replacement = numMatcher.group(0);
            try {
                int cp = (code.startsWith("x") || code.startsWith("X"))
                        ? Integer.parseInt(code.substring(1), 16)
                        : Integer.parseInt(code, 10);
                if (cp > 0 && cp <= 0x10FFFF) {
                    replacement = new String(Character.toChars(cp));
                }
            } catch (Throwable ignored) {
            }
            numMatcher.appendReplacement(sb, Matcher.quoteReplacement(replacement));
        }
        numMatcher.appendTail(sb);
        return sb.toString().replace("&amp;", "&");
    }

    public static int parseUnreadCount(String rawJson) {
        if (isBlank(rawJson)) {
            return 0;
        }
        String trimmed = rawJson.trim();
        try {
            return Math.max(0, Integer.parseInt(trimmed));
        } catch (NumberFormatException ignored) {
        }
        JSONObject obj = parseObjectSafe(trimmed);
        if (obj != null) {
            int val = firstInt(obj, 0, "soLuongChuaXem", "SoLuongChuaXem", "count", "Count", "data", "result");
            return Math.max(0, val);
        }
        return 0;
    }

    public static String deriveDrlRating(double score, boolean vietnamese) {
        if (score >= 90d) {
            return vietnamese ? "Xuất sắc" : "Excellent";
        }
        if (score >= 80d) {
            return vietnamese ? "Tốt" : "Good";
        }
        if (score >= 65d) {
            return vietnamese ? "Khá" : "Fair";
        }
        if (score >= 50d) {
            return vietnamese ? "Trung bình" : "Average";
        }
        if (score >= 35d) {
            return vietnamese ? "Yếu" : "Below average";
        }
        return vietnamese ? "Kém" : "Poor";
    }

    public static String localizeDrlRating(String rawRating, double totalScore, boolean vietnamese) {
        if (!isBlank(rawRating)) {
            String trimmed = rawRating.trim();
            String norm = TdtuTodayScheduleEngine.normalizeVietnamese(trimmed)
                    .toLowerCase(Locale.ROOT)
                    .replaceAll("\\s+", " ")
                    .trim();
            if ("xuat sac".equals(norm) || "excellent".equals(norm)) {
                return vietnamese ? "Xuất sắc" : "Excellent";
            }
            if ("tot".equals(norm) || "good".equals(norm)) {
                return vietnamese ? "Tốt" : "Good";
            }
            if ("kha".equals(norm) || "fair".equals(norm)) {
                return vietnamese ? "Khá" : "Fair";
            }
            if ("trung binh".equals(norm) || "average".equals(norm)) {
                return vietnamese ? "Trung bình" : "Average";
            }
            if ("yeu".equals(norm) || "below average".equals(norm) || "weak".equals(norm)) {
                return vietnamese ? "Yếu" : "Below average";
            }
            if ("kem".equals(norm) || "poor".equals(norm)) {
                return vietnamese ? "Kém" : "Poor";
            }
            return trimmed;
        }
        return totalScore > 0d ? deriveDrlRating(totalScore, vietnamese) : "";
    }

    private static String sanitizeNoticeDetailUrl(String rawUrl) {
        if (isBlank(rawUrl)) {
            return "";
        }
        String trimmed = rawUrl.trim();
        for (int i = 0; i < trimmed.length(); i++) {
            char c = trimmed.charAt(i);
            if (c <= 0x20 || c == 0x7F) {
                return "";
            }
        }
        if (trimmed.startsWith("///")) {
            return "";
        }
        String lower = trimmed.toLowerCase(Locale.ROOT);
        if (lower.startsWith("javascript:") || lower.startsWith("file:")
                || lower.startsWith("intent:") || lower.startsWith("content:")
                || lower.startsWith("data:") || lower.startsWith("vbscript:")) {
            return "";
        }
        return resolveAttachmentUrl(trimmed);
    }

    private static String resolveAttachmentUrl(String rawUrl) {
        if (isBlank(rawUrl)) {
            return "";
        }
        String trimmed = rawUrl.trim();
        for (int i = 0; i < trimmed.length(); i++) {
            char c = trimmed.charAt(i);
            if (c <= 0x20 || c == 0x7F) {
                return "";
            }
        }
        if (trimmed.startsWith("///")) {
            return "";
        }
        String lower = trimmed.toLowerCase(Locale.ROOT);
        if (lower.startsWith("javascript:") || lower.startsWith("file:")
                || lower.startsWith("intent:") || lower.startsWith("content:")
                || lower.startsWith("data:") || lower.startsWith("vbscript:")) {
            return "";
        }
        if (lower.startsWith("http://") || lower.startsWith("https://")) {
            return trimmed;
        }
        if (trimmed.startsWith("//")) {
            return "https:" + trimmed;
        }
        if (trimmed.startsWith("/")) {
            if (trimmed.toLowerCase(Locale.ROOT).startsWith("/sites/")) {
                return NEWS_BASE_ORIGIN + trimmed;
            }
            return STUDENT_NEWS_ORIGIN + trimmed;
        }
        if (!trimmed.contains("://")) {
            if (trimmed.toLowerCase(Locale.ROOT).startsWith("sites/")) {
                return NEWS_BASE_ORIGIN + "/" + trimmed;
            }
            return STUDENT_NEWS_ORIGIN + "/" + trimmed;
        }
        return "";
    }

    private static String encodeUrlParam(String value) {
        try {
            return URLEncoder.encode(value != null ? value : "", "UTF-8");
        } catch (Throwable ignored) {
            return "";
        }
    }

    private static boolean isNumericOnly(String value) {
        if (isBlank(value)) {
            return false;
        }
        String trimmed = value.trim();
        for (int i = 0; i < trimmed.length(); i++) {
            char c = trimmed.charAt(i);
            if (c < '0' || c > '9') {
                return false;
            }
        }
        return true;
    }

    public static List<HandbookSection> parseHandbook(String rawJson) {
        JSONArray arr = extractArray(rawJson, "lstSoTaySinhVien", "data", "lstMenu", "menu", "items", "result");
        return parseHandbookNodes(arr, 1);
    }

    private static List<HandbookSection> parseHandbookNodes(JSONArray arr, int depth) {
        if (arr == null || arr.length() == 0) {
            return Collections.emptyList();
        }
        List<HandbookSection> list = new ArrayList<>();
        for (int i = 0; i < arr.length(); i++) {
            JSONObject obj = arr.optJSONObject(i);
            if (obj == null) {
                continue;
            }
            if (obj.has("is_visible") && !obj.isNull("is_visible") && !obj.optBoolean("is_visible", true)) {
                continue;
            }
            String id = firstStr(obj, "ID", "Id", "MenuID", "id");
            String title = firstStr(obj, "title", "TieuDe", "TenMenu", "Title", "Name", "Ten");
            String html = firstStr(obj, "content", "NoiDung", "Content", "Body", "Html");
            String label = firstStr(obj, "label", "Label");
            String anchor = firstStr(obj, "anchor", "Anchor");
            int level = obj.optInt("level", depth);
            int orderNo = obj.optInt("order_no", i);
            String contentType = firstStr(obj, "content_type", "ContentType");
            String linkUrl = firstStr(obj, "link_url", "LinkUrl");
            JSONArray childArr = null;
            String[] childKeys = {"Children", "children", "lstChild", "SubMenu", "subMenu", "items", "listChild"};
            for (String k : childKeys) {
                JSONArray c = obj.optJSONArray(k);
                if (c != null && c.length() > 0) {
                    childArr = c;
                    break;
                }
            }
            List<HandbookSection> children = parseHandbookNodes(childArr, depth + 1);
            if (!title.isEmpty() || !html.isEmpty() || !linkUrl.isEmpty() || !children.isEmpty()) {
                list.add(new HandbookSection(
                        id, title, html, label, anchor, level, orderNo, contentType, linkUrl, children));
            }
        }
        Collections.sort(list, new Comparator<HandbookSection>() {
            @Override
            public int compare(HandbookSection a, HandbookSection b) {
                return Integer.compare(a.orderNo, b.orderNo);
            }
        });
        return Collections.unmodifiableList(list);
    }

    public static List<RegulationItem> parseRegulations(String rawJson) {
        JSONArray arr = extractArray(rawJson, "lstQuyChe", "data", "items", "result");
        List<RegulationItem> list = new ArrayList<>();
        for (int i = 0; i < arr.length(); i++) {
            JSONObject obj = arr.optJSONObject(i);
            if (obj == null) {
                continue;
            }
            String id = firstStr(obj, "QuyCheID", "ID", "Id");
            String title = firstStr(obj, "TenQuyChe", "TieuDe", "Title", "Name");
            String dateStr = cleanDateDisplay(firstStr(obj, "NgayBanHanhStr", "NgayBanHanh", "NgayTao", "Date"));
            String fileUrl = firstStr(obj, "DuongDan", "FileUrl", "Url", "Link");
            if (fileUrl.isEmpty() && !id.isEmpty()) {
                String encodedId = encodeUrlParam(id);
                if (!encodedId.isEmpty()) {
                    fileUrl = "https://mobile-api.tdtu.edu.vn/TDT/QuyChe/ProxyDownloadFile?id=" + encodedId;
                }
            }
            if (!title.isEmpty()) {
                list.add(new RegulationItem(id, title, dateStr, fileUrl));
            }
        }
        return Collections.unmodifiableList(list);
    }

    // =========================================================================
    // Low-level Safe Helpers
    // =========================================================================

    static JSONObject parseObjectSafe(String rawJson) {
        if (isBlank(rawJson)) {
            return null;
        }
        String cleaned = rawJson.startsWith("\uFEFF") ? rawJson.substring(1).trim() : rawJson.trim();
        if (!cleaned.startsWith("{")) {
            return null;
        }
        try {
            return new JSONObject(cleaned);
        } catch (Throwable ignored) {
            return null;
        }
    }

    static JSONArray extractArray(String rawJson, String... candidateKeys) {
        if (isBlank(rawJson)) {
            return new JSONArray();
        }
        String cleaned = rawJson.startsWith("\uFEFF") ? rawJson.substring(1).trim() : rawJson.trim();
        try {
            if (cleaned.startsWith("[")) {
                return new JSONArray(cleaned);
            }
            if (cleaned.startsWith("{")) {
                JSONObject root = new JSONObject(cleaned);
                JSONArray emptyFallback = null;
                if (candidateKeys != null) {
                    for (String key : candidateKeys) {
                        if (root.has(key) && !root.isNull(key)) {
                            Object val = root.opt(key);
                            if (val instanceof JSONArray) {
                                JSONArray candidate = (JSONArray) val;
                                if (candidate.length() > 0) {
                                    return candidate;
                                }
                                if (emptyFallback == null) {
                                    emptyFallback = candidate;
                                }
                            } else if (val instanceof JSONObject) {
                                JSONObject nested = (JSONObject) val;
                                for (String nestedKey : candidateKeys) {
                                    JSONArray nestedArr = nested.optJSONArray(nestedKey);
                                    if (nestedArr != null) {
                                        if (nestedArr.length() > 0) {
                                            return nestedArr;
                                        }
                                        if (emptyFallback == null) {
                                            emptyFallback = nestedArr;
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                if (emptyFallback != null) {
                    return emptyFallback;
                }
            }
        } catch (Throwable ignored) {
        }
        return new JSONArray();
    }

    private static String firstStr(JSONObject obj, String... keys) {
        return rawStr(obj, keys).trim();
    }

    private static String firstNonZeroStr(JSONObject obj, String... keys) {
        String zeroFallback = "";
        if (obj == null || keys == null) {
            return "";
        }
        for (String key : keys) {
            if (!obj.has(key) || obj.isNull(key)) {
                continue;
            }
            Object val = obj.opt(key);
            if (val == null || val == JSONObject.NULL) {
                continue;
            }
            String s = String.valueOf(val).trim();
            if (s.isEmpty() || "null".equalsIgnoreCase(s)) {
                continue;
            }
            if ("0".equals(s)) {
                if (zeroFallback.isEmpty()) {
                    zeroFallback = s;
                }
                continue;
            }
            return s;
        }
        return zeroFallback;
    }

    private static String rawStr(JSONObject obj, String... keys) {
        if (obj == null || keys == null) {
            return "";
        }
        for (String key : keys) {
            if (!obj.has(key) || obj.isNull(key)) {
                continue;
            }
            Object val = obj.opt(key);
            if (val == null || val == JSONObject.NULL) {
                continue;
            }
            String s = String.valueOf(val);
            if (!s.trim().isEmpty() && !"null".equalsIgnoreCase(s.trim())) {
                return s;
            }
        }
        return "";
    }

    private static int firstInt(JSONObject obj, int fallback, String... keys) {
        if (obj == null || keys == null) {
            return fallback;
        }
        for (String key : keys) {
            if (!obj.has(key) || obj.isNull(key)) {
                continue;
            }
            Object val = obj.opt(key);
            if (val instanceof Number) {
                return ((Number) val).intValue();
            }
            if (val != null && val != JSONObject.NULL) {
                try {
                    return (int) Math.round(Double.parseDouble(String.valueOf(val).trim()));
                } catch (NumberFormatException ignored) {
                }
            }
        }
        return fallback;
    }

    private static double firstDouble(JSONObject obj, String... keys) {
        if (obj == null || keys == null) {
            return 0d;
        }
        for (String key : keys) {
            if (!obj.has(key) || obj.isNull(key)) {
                continue;
            }
            Object val = obj.opt(key);
            if (val instanceof Number) {
                return ((Number) val).doubleValue();
            }
            if (val != null && val != JSONObject.NULL) {
                Double parsed = parseFlexibleNumber(String.valueOf(val));
                if (parsed != null) {
                    return parsed;
                }
            }
        }
        return 0d;
    }

    private static Double parseFlexibleNumber(String raw) {
        if (isBlank(raw)) {
            return null;
        }
        String cleaned = raw.trim()
                .replace("VNĐ", "")
                .replace("VND", "")
                .replace("vnđ", "")
                .replace("vnd", "")
                .replace("đ", "")
                .replace(" ", "")
                .trim();
        if (cleaned.isEmpty()) {
            return null;
        }
        // Handle Vietnamese thousands separators like "12.500.000" or US "12,500,000"
        if (cleaned.indexOf('.') >= 0 && cleaned.indexOf(',') < 0) {
            String[] parts = cleaned.split("\\.");
            if (parts.length > 2 || (parts.length == 2 && parts[1].length() == 3)) {
                cleaned = cleaned.replace(".", "");
            }
        } else if (cleaned.indexOf(',') >= 0 && cleaned.indexOf('.') < 0) {
            String[] parts = cleaned.split(",");
            if (parts.length > 2 || (parts.length == 2 && parts[1].length() == 3)) {
                cleaned = cleaned.replace(",", "");
            } else {
                cleaned = cleaned.replace(",", ".");
            }
        } else if (cleaned.indexOf('.') >= 0 && cleaned.indexOf(',') >= 0) {
            if (cleaned.lastIndexOf(',') > cleaned.lastIndexOf('.')) {
                cleaned = cleaned.replace(".", "").replace(",", ".");
            } else {
                cleaned = cleaned.replace(",", "");
            }
        }
        try {
            return Double.parseDouble(cleaned);
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    private static String firstValidIsoDate(JSONObject obj, String... keys) {
        if (obj == null || keys == null) {
            return null;
        }
        for (String key : keys) {
            if (!obj.has(key) || obj.isNull(key)) {
                continue;
            }
            Object val = obj.opt(key);
            if (val == null || val == JSONObject.NULL) {
                continue;
            }
            String parsed = TdtuTodayScheduleEngine.parseTdtuDate(String.valueOf(val));
            if (parsed != null) {
                return parsed;
            }
        }
        return null;
    }

    private static String cleanDateDisplay(String raw) {
        if (isBlank(raw)) {
            return "";
        }
        String trimmed = raw.trim();
        if (trimmed.startsWith("0001-01-01")) {
            return "";
        }
        String iso = TdtuTodayScheduleEngine.parseTdtuDate(trimmed);
        if (iso != null && (trimmed.contains("T") || trimmed.endsWith("00:00:00") || trimmed.endsWith("00:00"))) {
            return isoToDmy(iso);
        }
        return trimmed.replaceFirst("\\s+00:00(?::00)?$", "").trim();
    }

    private static int parseThu(Object raw) {
        if (raw == null || raw == JSONObject.NULL) {
            return -1;
        }
        if (raw instanceof Number) {
            int n = ((Number) raw).intValue();
            return (n >= 2 && n <= 8) ? n : -1;
        }
        String s = String.valueOf(raw).trim();
        String norm = TdtuTodayScheduleEngine.normalizeVietnamese(s);
        if ("cn".equals(norm) || "chu nhat".equals(norm) || "sun".equals(norm) || "sunday".equals(norm)) {
            return 8;
        }
        try {
            int n = Integer.parseInt(s);
            return (n >= 2 && n <= 8) ? n : -1;
        } catch (NumberFormatException ignored) {
            return -1;
        }
    }

    private static String normalizeHexColor(String raw) {
        if (isBlank(raw)) {
            return "";
        }
        String trimmed = raw.trim();
        if (!HEX_COLOR_PATTERN.matcher(trimmed).matches()) {
            return "";
        }
        return trimmed.startsWith("#") ? trimmed : "#" + trimmed;
    }

    public static String computeInitials(String fullName, String fallback) {
        if (!isBlank(fullName)) {
            String[] parts = fullName.trim().split("\\s+");
            if (parts.length >= 2) {
                return (firstCharUpper(parts[parts.length - 2]) + firstCharUpper(parts[parts.length - 1]));
            }
            if (parts.length == 1 && !parts[0].isEmpty()) {
                return firstCharUpper(parts[0]);
            }
        }
        if (!isBlank(fallback)) {
            String trimmed = fallback.trim();
            return trimmed.length() >= 2
                    ? trimmed.substring(trimmed.length() - 2).toUpperCase(Locale.US)
                    : trimmed.toUpperCase(Locale.US);
        }
        return "SV";
    }

    private static String firstCharUpper(String word) {
        if (word == null || word.isEmpty()) {
            return "";
        }
        return word.substring(0, 1).toUpperCase(Locale.ROOT);
    }

    public static String addDaysToIsoDate(String isoDate, int days) {
        String normalized = TdtuTodayScheduleEngine.parseTdtuDate(isoDate);
        if (normalized == null) {
            return null;
        }
        Calendar cal = isoToCalendar(normalized);
        cal.add(Calendar.DAY_OF_MONTH, days);
        return String.format(
                Locale.US,
                "%04d-%02d-%02d",
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH) + 1,
                cal.get(Calendar.DAY_OF_MONTH)
        );
    }

    public static int diffDaysIso(String fromIso, String toIso) {
        String a = TdtuTodayScheduleEngine.parseTdtuDate(fromIso);
        String b = TdtuTodayScheduleEngine.parseTdtuDate(toIso);
        if (a == null || b == null) {
            return 0;
        }
        long diffMs = isoToCalendar(b).getTimeInMillis() - isoToCalendar(a).getTimeInMillis();
        return (int) Math.round(diffMs / 86_400_000d);
    }

    public static String isoToDmy(String isoDate) {
        String normalized = TdtuTodayScheduleEngine.parseTdtuDate(isoDate);
        if (normalized == null) {
            return "";
        }
        return normalized.substring(8, 10) + "/"
                + normalized.substring(5, 7) + "/"
                + normalized.substring(0, 4);
    }

    private static Calendar isoToCalendar(String normalizedIso) {
        int y = Integer.parseInt(normalizedIso.substring(0, 4));
        int m = Integer.parseInt(normalizedIso.substring(5, 7));
        int d = Integer.parseInt(normalizedIso.substring(8, 10));
        Calendar cal = Calendar.getInstance(UTC_TZ, Locale.US);
        cal.clear();
        cal.set(y, m - 1, d);
        return cal;
    }

    public static int parseMinutesOfDay(String timeStr) {
        if (isBlank(timeStr)) {
            return -1;
        }
        Matcher m = TIME_PATTERN.matcher(timeStr.trim());
        if (!m.find()) {
            return -1;
        }
        try {
            int hour = Integer.parseInt(m.group(1));
            int minute = Integer.parseInt(m.group(2));
            if (hour < 0 || hour > 23 || minute < 0 || minute > 59) {
                return -1;
            }
            return hour * 60 + minute;
        } catch (NumberFormatException ignored) {
            return -1;
        }
    }

    private static String normalizeTimeStr(String raw) {
        int mins = parseMinutesOfDay(raw);
        if (mins < 0) {
            return safe(raw);
        }
        return String.format(Locale.US, "%02d:%02d", mins / 60, mins % 60);
    }

    private static String computeEndTime(String startTime, int durationMin) {
        int startMin = parseMinutesOfDay(startTime);
        if (startMin < 0 || durationMin <= 0) {
            return "";
        }
        int endMin = (startMin + durationMin) % (24 * 60);
        return String.format(Locale.US, "%02d:%02d", endMin / 60, endMin % 60);
    }

    private static <T> List<T> immutableList(List<T> input) {
        if (input == null || input.isEmpty()) {
            return Collections.emptyList();
        }
        return Collections.unmodifiableList(new ArrayList<>(input));
    }

    private static String safe(String s) {
        return s != null ? s.trim() : "";
    }

}
