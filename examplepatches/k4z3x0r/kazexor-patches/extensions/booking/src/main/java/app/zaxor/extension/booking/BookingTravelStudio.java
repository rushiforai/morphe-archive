/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/booking/src/main/java/app/zaxor/extension/booking/BookingTravelStudio.java

package app.zaxor.extension.booking;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

import app.zaxor.aurora.AuroraComponents;
import app.zaxor.aurora.AuroraConfig;
import app.zaxor.aurora.AuroraGraphics;
import app.zaxor.aurora.AuroraI18n;
import app.zaxor.aurora.AuroraMotion;
import app.zaxor.aurora.AuroraTokens;

public final class BookingTravelStudio {

    private static final String STUDIO_PREFS = "zaxor_booking_travel_studio_prefs";
    private static final String KEY_HOTEL_NAME = "taxi_hotel_name";
    private static final String KEY_LOCAL_ADDRESS = "taxi_local_address";
    private static final String KEY_CHECKIN_NOTES = "taxi_checkin_notes";
    private static final String KEY_FROM_CURRENCY = "calc_from_currency";
    private static final String KEY_TO_CURRENCY = "calc_to_currency";

    private static final double SQM_TO_SQFT = 10.7639104;
    private static final double KM_TO_MILES = 0.62137119;

    // Offline reference units per 1.00 USD across 35 global travel currencies (editable override supported).
    private static final Map<String, Double> USD_RATES;
    private static volatile boolean receptionBoostActive = false;

    static {
        Map<String, Double> r = new LinkedHashMap<>();
        r.put("USD", 1.00);
        r.put("EUR", 0.92);
        r.put("VND", 25400.0);
        r.put("GBP", 0.79);
        r.put("JPY", 154.5);
        r.put("KRW", 1395.0);
        r.put("THB", 34.6);
        r.put("SGD", 1.34);
        r.put("MYR", 4.45);
        r.put("IDR", 15850.0);
        r.put("PHP", 58.4);
        r.put("TWD", 32.4);
        r.put("HKD", 7.78);
        r.put("CNY", 7.24);
        r.put("AUD", 1.53);
        r.put("NZD", 1.69);
        r.put("CAD", 1.40);
        r.put("CHF", 0.88);
        r.put("SEK", 10.85);
        r.put("NOK", 11.05);
        r.put("DKK", 6.88);
        r.put("PLN", 4.02);
        r.put("CZK", 23.6);
        r.put("HUF", 382.0);
        r.put("TRY", 34.8);
        r.put("AED", 3.6725);
        r.put("SAR", 3.75);
        r.put("QAR", 3.64);
        r.put("INR", 84.4);
        r.put("BRL", 5.80);
        r.put("MXN", 20.2);
        r.put("CLP", 975.0);
        r.put("COP", 4380.0);
        r.put("ZAR", 18.1);
        r.put("EGP", 49.5);
        USD_RATES = Collections.unmodifiableMap(r);
    }

    private BookingTravelStudio() {}

    public static final class StayQuote {
        public final int nights;
        public final double baseRoomTotal;
        public final double percentageTaxTotal;
        public final double flatFeeTotal;
        public final double grandTotal;
        public final double effectiveNightlyRate;
        public final double taxAndFeeDeltaPct;

        StayQuote(int nights, double baseRoomTotal, double percentageTaxTotal,
                double flatFeeTotal, double grandTotal, double effectiveNightlyRate,
                double taxAndFeeDeltaPct) {
            this.nights = nights;
            this.baseRoomTotal = baseRoomTotal;
            this.percentageTaxTotal = percentageTaxTotal;
            this.flatFeeTotal = flatFeeTotal;
            this.grandTotal = grandTotal;
            this.effectiveNightlyRate = effectiveNightlyRate;
            this.taxAndFeeDeltaPct = taxAndFeeDeltaPct;
        }
    }

    public static int getSupportedCurrencyCount() {
        return USD_RATES.size();
    }

    public static String[] getSupportedCurrencies() {
        return USD_RATES.keySet().toArray(new String[0]);
    }

    public static double convertCurrency(double amount, String fromIso, String toIso, double customDirectRate) {
        if (!Double.isFinite(amount) || amount < 0.0) return 0.0;
        if (Double.isFinite(customDirectRate) && customDirectRate > 0.0) {
            return amount * customDirectRate;
        }
        String f = fromIso != null ? fromIso.trim().toUpperCase(Locale.US) : "USD";
        String t = toIso != null ? toIso.trim().toUpperCase(Locale.US) : "USD";
        Double fromPerUsd = USD_RATES.get(f);
        Double toPerUsd = USD_RATES.get(t);
        if (fromPerUsd == null || toPerUsd == null || fromPerUsd <= 0.0) return amount;
        return (amount / fromPerUsd) * toPerUsd;
    }

    public static StayQuote computeTotalStay(int nights, double nightlyRate,
            double vatPercent, double servicePercent,
            double cityTaxPerNight, double resortFeePerNight) {
        int safeNights = Math.max(1, Math.min(365, nights));
        double safeRate = Math.max(0.0, Double.isFinite(nightlyRate) ? nightlyRate : 0.0);
        double safeVat = Math.max(0.0, Double.isFinite(vatPercent) ? vatPercent : 0.0);
        double safeSvc = Math.max(0.0, Double.isFinite(servicePercent) ? servicePercent : 0.0);
        double safeCity = Math.max(0.0, Double.isFinite(cityTaxPerNight) ? cityTaxPerNight : 0.0);
        double safeResort = Math.max(0.0, Double.isFinite(resortFeePerNight) ? resortFeePerNight : 0.0);

        double base = safeNights * safeRate;
        double pctTax = base * ((safeVat + safeSvc) / 100.0);
        double flatFees = safeNights * (safeCity + safeResort);
        double grand = base + pctTax + flatFees;
        double effectiveNightly = grand / safeNights;
        double deltaPct = base > 0.0 ? (((grand - base) / base) * 100.0) : 0.0;
        return new StayQuote(safeNights, base, pctTax, flatFees, grand, effectiveNightly, deltaPct);
    }

    public static double sqmToSqft(double sqm) {
        if (!Double.isFinite(sqm) || sqm < 0.0) return 0.0;
        return sqm * SQM_TO_SQFT;
    }

    public static double sqftToSqm(double sqft) {
        if (!Double.isFinite(sqft) || sqft < 0.0) return 0.0;
        return sqft / SQM_TO_SQFT;
    }

    public static double kmToMiles(double km) {
        if (!Double.isFinite(km) || km < 0.0) return 0.0;
        return km * KM_TO_MILES;
    }

    public static double milesToKm(double miles) {
        if (!Double.isFinite(miles) || miles < 0.0) return 0.0;
        return miles / KM_TO_MILES;
    }

    public static String buildGeoSearchUri(String hotelName, String address) {
        String combined = ((hotelName != null ? hotelName.trim() : "") + " "
                + (address != null ? address.trim() : "")).trim();
        if (combined.isEmpty()) return "";
        return "geo:0,0?q=" + Uri.encode(combined);
    }

    public static boolean isReceptionBoostActive() {
        return receptionBoostActive;
    }

    public static boolean toggleReceptionCheckInBoost(Activity activity) {
        if (activity == null || activity.getWindow() == null) return false;
        receptionBoostActive = !receptionBoostActive;
        applyReceptionBoostToWindow(activity, receptionBoostActive);
        return receptionBoostActive;
    }

    public static void applyReceptionBoostToWindow(Activity activity, boolean enabled) {
        if (activity == null || activity.getWindow() == null) return;
        try {
            Window w = activity.getWindow();
            WindowManager.LayoutParams lp = w.getAttributes();
            if (enabled) {
                w.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                lp.screenBrightness = 1.0f;
            } else {
                lp.screenBrightness = WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE;
                if (!BookingSettings.isActive(BookingPatchFeature.KEEP_SCREEN_AWAKE)) {
                    w.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                }
            }
            w.setAttributes(lp);
        } catch (Throwable ignored) {}
    }

    public static void show(final Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        BookingSettings.init(activity);

        final SharedPreferences sp = activity.getSharedPreferences(STUDIO_PREFS, Context.MODE_PRIVATE);
        final AuroraTokens.BrandSpec brand = BookingSettingsDialog.brandSpec(activity);
        final AuroraConfig cfg = AuroraConfig.load(activity);
        final AuroraTokens.AuroraPalette p = AuroraTokens.resolve(activity, cfg, brand);
        final boolean vi = BookingSettings.isVietnamese();
        final String langMode = vi ? AuroraI18n.LANG_VI : AuroraI18n.getActiveLanguageMode();

        final Dialog dialog = AuroraComponents.createFullscreenDialog(activity, p, cfg);
        final FrameLayout host = new FrameLayout(activity);
        host.setBackground(AuroraGraphics.makeCanvasBackground(p));
        AuroraI18n.applyLayoutDirection(host, langMode);
        dialog.setContentView(host);

        ScrollView scroll = new ScrollView(activity);
        scroll.setFillViewport(true);
        LinearLayout content = new LinearLayout(activity);
        content.setOrientation(LinearLayout.VERTICAL);
        int pad = AuroraMotion.dp(activity, 16);
        content.setPadding(pad, pad, pad, pad * 2);
        scroll.addView(content, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        host.addView(scroll, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        // 1. Check-In Reception Screen-Awake & Max Brightness Boost
        content.addView(AuroraComponents.makeSectionHeading(activity, p,
                AuroraI18n.localize(langMode,
                        "Reception Check-In Awake & Brightness Boost",
                        "Chế Độ Quầy Lễ Tân: Giữ Sáng & Tăng Độ Sáng Tối Đa")));

        content.addView(AuroraComponents.makeSwitchRow(activity, p,
                AuroraI18n.localize(langMode, "Hotel Reception Desk QR / PIN Boost", "Tăng sáng 100% & giữ màn hình quầy lễ tân"),
                AuroraI18n.localize(langMode, "Forces maximum screen brightness and prevents sleep while showing booking confirmations.", "Đẩy độ sáng lên 100% và không tắt màn hình khi đưa mã đặt phòng cho lễ tân."),
                receptionBoostActive,
                (sw, checked) -> {
                    receptionBoostActive = checked;
                    applyReceptionBoostToWindow(activity, checked);
                }));

        // 2. Offline 35-Currency & VAT/City-Tax/Resort-Fee Total-Stay Calculator
        content.addView(AuroraComponents.makeSectionHeading(activity, p,
                AuroraI18n.localize(langMode,
                        "Offline 35-Currency & Total-Stay Tax Calculator",
                        "Tính Tổng Giá Phòng Sau Thuế/Phí & Đổi 35 Ngoại Tệ")));

        final String[] fromCur = new String[]{sp.getString(KEY_FROM_CURRENCY, "EUR")};
        final String[] toCur = new String[]{sp.getString(KEY_TO_CURRENCY, "VND")};

        final EditText nightsInput = makeNumericField(activity, p,
                AuroraI18n.localize(langMode, "Nights (e.g. 3)", "Số đêm ở (VD: 3)"), "3", false);
        final EditText rateInput = makeNumericField(activity, p,
                AuroraI18n.localize(langMode, "Nightly room rate", "Giá phòng mỗi đêm"), "120", true);
        final EditText vatInput = makeNumericField(activity, p,
                AuroraI18n.localize(langMode, "VAT + Service % (e.g. 15.5)", "% Thuế VAT + Phí dịch vụ (VD: 15.5)"), "10", true);
        final EditText flatFeeInput = makeNumericField(activity, p,
                AuroraI18n.localize(langMode, "City tax + Resort fee / night", "Thuế thành phố + Resort / đêm"), "4.5", true);

        content.addView(nightsInput);
        content.addView(rateInput);
        content.addView(vatInput);
        content.addView(flatFeeInput);

        final TextView quoteOutput = makeResultCard(activity, p);
        content.addView(quoteOutput);

        final Runnable recomputeQuote = () -> {
            int nights = (int) Math.round(parseDoubleSafe(nightsInput.getText().toString(), 1.0));
            double rate = parseDoubleSafe(rateInput.getText().toString(), 0.0);
            double vat = parseDoubleSafe(vatInput.getText().toString(), 0.0);
            double flat = parseDoubleSafe(flatFeeInput.getText().toString(), 0.0);
            StayQuote q = computeTotalStay(nights, rate, vat, 0.0, flat, 0.0);
            double convertedGrand = convertCurrency(q.grandTotal, fromCur[0], toCur[0], 0.0);
            double convertedNightly = convertCurrency(q.effectiveNightlyRate, fromCur[0], toCur[0], 0.0);
            String summary = String.format(Locale.US,
                    "%s: %d × %.2f %s = %.2f %s\n%s: +%.2f %s (+%.1f%%)\n%s: %.2f %s (≈ %,.0f %s)\n%s: %.2f %s / night (≈ %,.0f %s)",
                    vi ? "Giá gốc" : "Base Stay", q.nights, rate, fromCur[0], q.baseRoomTotal, fromCur[0],
                    vi ? "Thuế VAT & Phí TP" : "Taxes & City/Resort Fees", (q.percentageTaxTotal + q.flatFeeTotal), fromCur[0], q.taxAndFeeDeltaPct,
                    vi ? "TỔNG THANH TOÁN" : "TOTAL STAY", q.grandTotal, fromCur[0], convertedGrand, toCur[0],
                    vi ? "Thực trả mỗi đêm" : "True Nightly Cost", q.effectiveNightlyRate, fromCur[0], convertedNightly, toCur[0]);
            quoteOutput.setText(summary);
        };

        content.addView(AuroraComponents.makeButton(activity, p,
                AuroraI18n.localize(langMode,
                        "💱 Hotel Currency: " + fromCur[0] + " → Home: " + toCur[0] + " (Tap to Change)",
                        "💱 Tiền Khách Sạn: " + fromCur[0] + " → Tiền Quy Đổi: " + toCur[0] + " (Chạm Đổi)"),
                1, v -> showCurrencyPairPicker(activity, sp, fromCur, toCur, vi, () -> {
                    dialog.dismiss();
                    show(activity);
                })));

        content.addView(AuroraComponents.makeButton(activity, p,
                AuroraI18n.localize(langMode, "🧮 Calculate True Total Stay & Convert", "🧮 Tính Tổng Giá Thực Trả & Quy Đổi"),
                1, v -> recomputeQuote.run()));
        recomputeQuote.run();

        // 3. Room Size (m² <-> sq ft) & Distance (km <-> mi) Converter
        content.addView(AuroraComponents.makeSectionHeading(activity, p,
                AuroraI18n.localize(langMode,
                        "Room Size (m² ↔ sq ft) & Distance (km ↔ mi)",
                        "Quy Đổi Diện Tích Phòng (m² ↔ sq ft) & Khoảng Cách (km ↔ mi)")));

        final EditText unitInput = makeNumericField(activity, p,
                AuroraI18n.localize(langMode, "Enter value (e.g. 28)", "Nhập con số cần đổi (VD: 28)"), "28", true);
        content.addView(unitInput);
        final TextView unitOutput = makeResultCard(activity, p);
        content.addView(unitOutput);

        final Runnable recomputeUnits = () -> {
            double val = parseDoubleSafe(unitInput.getText().toString(), 28.0);
            unitOutput.setText(String.format(Locale.US,
                    "%.1f m² = %.1f sq ft   |   %.1f sq ft = %.1f m²\n%.2f km = %.2f mi   |   %.2f mi = %.2f km",
                    val, sqmToSqft(val), val, sqftToSqm(val),
                    val, kmToMiles(val), val, milesToKm(val)));
        };
        content.addView(AuroraComponents.makeButton(activity, p,
                AuroraI18n.localize(langMode, "📐 Convert Room Area & Transit Distance", "📐 Quy Đổi Diện Tích & Quãng Đường"),
                1, v -> recomputeUnits.run()));
        recomputeUnits.run();

        // 4. Full-Screen Local-Script "Show Taxi Driver" Address Card
        content.addView(AuroraComponents.makeSectionHeading(activity, p,
                AuroraI18n.localize(langMode,
                        "Local-Script 'Show Taxi Driver' Card & Check-In Vault",
                        "Thẻ Chữ Lớn Đưa Tài Xế Taxi & Ghi Chú Nhận Phòng")));

        final EditText hotelInput = makeTextField(activity, p,
                AuroraI18n.localize(langMode, "Hotel / Property Name", "Tên khách sạn / chỗ nghỉ"),
                sp.getString(KEY_HOTEL_NAME, ""));
        final EditText addrInput = makeTextField(activity, p,
                AuroraI18n.localize(langMode, "Local-script address (Kanji / Thai / Korean / Street)", "Địa chỉ bản ngữ (chữ Nhật / Thái / Hàn / Số nhà)"),
                sp.getString(KEY_LOCAL_ADDRESS, ""));
        final EditText noteInput = makeTextField(activity, p,
                AuroraI18n.localize(langMode, "Private offline note (Booking PIN / Door Lockbox / Wi-Fi)", "Ghi chú riêng ngoại tuyến (Mã PIN đặt phòng / Khóa cửa)"),
                sp.getString(KEY_CHECKIN_NOTES, ""));
        content.addView(hotelInput);
        content.addView(addrInput);
        content.addView(noteInput);

        content.addView(AuroraComponents.makeButton(activity, p,
                AuroraI18n.localize(langMode, "🚕 Open Full-Screen 'SHOW TAXI DRIVER' Card", "🚕 Mở Thẻ Toàn Màn Hình ĐƯA TÀI XẾ TAXI XEM"),
                1, v -> {
                    String hName = hotelInput.getText().toString().trim();
                    String lAddr = addrInput.getText().toString().trim();
                    String notes = noteInput.getText().toString().trim();
                    sp.edit()
                            .putString(KEY_HOTEL_NAME, hName)
                            .putString(KEY_LOCAL_ADDRESS, lAddr)
                            .putString(KEY_CHECKIN_NOTES, notes)
                            .apply();
                    showFullscreenTaxiCard(activity, hName, lAddr, vi);
                }));

        content.addView(AuroraComponents.makeButton(activity, p,
                AuroraI18n.localize(langMode, "🗺️ Open Hotel Address in Maps / Waze / OsmAnd (geo:)", "🗺️ Dẫn Đường Địa Chỉ Khách Sạn Qua Maps / Waze (geo:)"),
                1, v -> {
                    String hName = hotelInput.getText().toString().trim();
                    String lAddr = addrInput.getText().toString().trim();
                    sp.edit()
                            .putString(KEY_HOTEL_NAME, hName)
                            .putString(KEY_LOCAL_ADDRESS, lAddr)
                            .putString(KEY_CHECKIN_NOTES, noteInput.getText().toString().trim())
                            .apply();
                    String geo = buildGeoSearchUri(hName, lAddr);
                    if (geo.isEmpty()) {
                        Toast.makeText(activity,
                                AuroraI18n.localize(langMode, "Enter a hotel name or address first", "Hãy nhập tên hoặc địa chỉ khách sạn trước"),
                                Toast.LENGTH_SHORT).show();
                        return;
                    }
                    try {
                        Intent mapIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(geo));
                        activity.startActivity(Intent.createChooser(mapIntent,
                                AuroraI18n.localize(langMode, "Navigate to Hotel", "Dẫn đường tới khách sạn")));
                    } catch (Throwable ignored) {
                        Toast.makeText(activity,
                                AuroraI18n.localize(langMode, "No compatible map app installed", "Không tìm thấy ứng dụng bản đồ"),
                                Toast.LENGTH_SHORT).show();
                    }
                }));

        content.addView(AuroraComponents.makeButton(activity, p,
                AuroraI18n.localize(langMode, "Close Travel Studio", "Đóng Trạm Du Lịch"),
                1, v -> dialog.dismiss()));

        dialog.show();
    }

    private static void showCurrencyPairPicker(final Activity activity, final SharedPreferences sp,
            final String[] fromCur, final String[] toCur, boolean vi, final Runnable onUpdated) {
        final String[] codes = getSupportedCurrencies();
        final String langMode = vi ? AuroraI18n.LANG_VI : AuroraI18n.getActiveLanguageMode();
        new AlertDialog.Builder(activity)
                .setTitle(AuroraI18n.localize(langMode, "1/2 · Select Hotel Listing Currency", "1/2 · Chọn Đồng Tiền Niêm Yết Khách Sạn"))
                .setItems(codes, (d1, idx1) -> {
                    fromCur[0] = codes[idx1];
                    new AlertDialog.Builder(activity)
                            .setTitle(AuroraI18n.localize(langMode, "2/2 · Select Your Home Currency", "2/2 · Chọn Đồng Tiền Quy Đổi Của Bạn"))
                            .setItems(codes, (d2, idx2) -> {
                                toCur[0] = codes[idx2];
                                sp.edit()
                                        .putString(KEY_FROM_CURRENCY, fromCur[0])
                                        .putString(KEY_TO_CURRENCY, toCur[0])
                                        .apply();
                                if (onUpdated != null) onUpdated.run();
                            })
                            .show();
                })
                .show();
    }

    public static void showFullscreenTaxiCard(final Activity activity, String hotelName, String localAddress, boolean vi) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        final String langMode = vi ? AuroraI18n.LANG_VI : AuroraI18n.getActiveLanguageMode();
        String displayHotel = (hotelName == null || hotelName.isEmpty())
                ? AuroraI18n.localize(langMode, "DESTINATION HOTEL", "KHÁCH SẠN ĐIỂM ĐẾN")
                : hotelName;
        String displayAddr = (localAddress == null || localAddress.isEmpty())
                ? AuroraI18n.localize(langMode, "(Please enter local hotel address in Travel Studio)", "(Vui lòng nhập địa chỉ khách sạn trong Trạm Du Lịch)")
                : localAddress;

        final Dialog cardDialog = new Dialog(activity, android.R.style.Theme_Black_NoTitleBar_Fullscreen);
        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setBackgroundColor(Color.BLACK);
        int pad = AuroraMotion.dp(activity, 24);
        root.setPadding(pad, pad, pad, pad);

        TextView badge = new TextView(activity);
        badge.setText("🚕 " + AuroraI18n.localize(langMode, "PLEASE TAKE ME TO THIS ADDRESS", "XIN ĐƯA TÔI TỚI ĐỊA CHỈ NÀY"));
        badge.setTextColor(Color.BLACK);
        badge.setBackgroundColor(0xFFFFBA02);
        badge.setTypeface(Typeface.DEFAULT_BOLD);
        badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        badge.setGravity(Gravity.CENTER);
        int bPadH = AuroraMotion.dp(activity, 14);
        int bPadV = AuroraMotion.dp(activity, 8);
        badge.setPadding(bPadH, bPadV, bPadH, bPadV);
        root.addView(badge, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView hotelTv = new TextView(activity);
        hotelTv.setText(displayHotel);
        hotelTv.setTextColor(0xFFFFBA02);
        hotelTv.setTypeface(Typeface.DEFAULT_BOLD);
        hotelTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 26f);
        hotelTv.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams hLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hLp.topMargin = AuroraMotion.dp(activity, 24);
        root.addView(hotelTv, hLp);

        TextView addrTv = new TextView(activity);
        addrTv.setText(displayAddr);
        addrTv.setTextColor(Color.WHITE);
        addrTv.setTypeface(Typeface.DEFAULT_BOLD);
        addrTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 30f);
        addrTv.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams aLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        aLp.topMargin = AuroraMotion.dp(activity, 18);
        aLp.bottomMargin = AuroraMotion.dp(activity, 28);
        root.addView(addrTv, aLp);

        TextView copyBtn = new TextView(activity);
        copyBtn.setText(AuroraI18n.localize(langMode, "📋 Copy Address   |   ✕ Tap Anywhere Below to Close", "📋 Chép Địa Chỉ   |   ✕ Chạm Để Đóng"));
        copyBtn.setTextColor(0xFF93C5FD);
        copyBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
        copyBtn.setGravity(Gravity.CENTER);
        copyBtn.setPadding(bPadH, bPadV * 2, bPadH, bPadV * 2);
        copyBtn.setOnClickListener(v -> {
            ClipboardManager cm = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) {
                cm.setPrimaryClip(ClipData.newPlainText("Hotel Address", displayHotel + "\n" + displayAddr));
                Toast.makeText(activity,
                        AuroraI18n.localize(langMode, "Hotel address copied", "Đã sao chép địa chỉ khách sạn"),
                        Toast.LENGTH_SHORT).show();
            }
            cardDialog.dismiss();
        });
        root.addView(copyBtn);
        root.setOnClickListener(v -> cardDialog.dismiss());

        cardDialog.setContentView(root);
        if (cardDialog.getWindow() != null) {
            cardDialog.getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            WindowManager.LayoutParams lp = cardDialog.getWindow().getAttributes();
            lp.screenBrightness = 1.0f;
            cardDialog.getWindow().setAttributes(lp);
        }
        cardDialog.show();
    }

    /** Instant 1-tap handoff from BookingPropertyIntel directly to Full-Screen Show-Taxi-Driver Card. */
    public static void showTaxiCardFor(Activity activity, String hotelName, String address) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        try {
            SharedPreferences sp = activity.getApplicationContext().getSharedPreferences(STUDIO_PREFS, Context.MODE_PRIVATE);
            sp.edit()
                    .putString(KEY_HOTEL_NAME, hotelName != null ? hotelName : "")
                    .putString(KEY_LOCAL_ADDRESS, address != null ? address : "")
                    .apply();
        } catch (Throwable ignored) {}
        showFullscreenTaxiCard(activity, hotelName, address, BookingSettings.isVietnamese());
    }

    private static EditText makeNumericField(Context ctx, AuroraTokens.AuroraPalette p,
            String hint, String initial, boolean decimal) {
        EditText et = makeTextField(ctx, p, hint, initial);
        et.setInputType(decimal
                ? (InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL)
                : InputType.TYPE_CLASS_NUMBER);
        return et;
    }

    private static EditText makeTextField(Context ctx, AuroraTokens.AuroraPalette p,
            String hint, String initial) {
        EditText et = new EditText(ctx);
        et.setHint(hint);
        et.setHintTextColor(p.textSecondary);
        et.setTextColor(p.textPrimary);
        et.setText(initial != null ? initial : "");
        et.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        int pad = AuroraMotion.dp(ctx, 12);
        et.setPadding(pad, pad, pad, pad);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0x22000000);
        bg.setCornerRadius(AuroraMotion.dp(ctx, 10));
        bg.setStroke(Math.max(1, AuroraMotion.dp(ctx, 1)), AuroraTokens.withAlpha(p.accentInk, 96));
        et.setBackground(bg);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = AuroraMotion.dp(ctx, 6);
        et.setLayoutParams(lp);
        return et;
    }

    private static TextView makeResultCard(Context ctx, AuroraTokens.AuroraPalette p) {
        TextView tv = new TextView(ctx);
        tv.setTextColor(p.textPrimary);
        tv.setTypeface(Typeface.MONOSPACE);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        int pad = AuroraMotion.dp(ctx, 12);
        tv.setPadding(pad, pad, pad, pad);
        tv.setBackground(AuroraGraphics.makeGlassCard(ctx, p, false, true, 0));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = AuroraMotion.dp(ctx, 8);
        lp.bottomMargin = AuroraMotion.dp(ctx, 8);
        tv.setLayoutParams(lp);
        return tv;
    }

    private static double parseDoubleSafe(String raw, double fallback) {
        if (raw == null || raw.trim().isEmpty()) return fallback;
        try {
            double v = Double.parseDouble(raw.trim().replace(',', '.'));
            return Double.isFinite(v) ? v : fallback;
        } catch (Throwable ignored) {
            return fallback;
        }
    }
}
