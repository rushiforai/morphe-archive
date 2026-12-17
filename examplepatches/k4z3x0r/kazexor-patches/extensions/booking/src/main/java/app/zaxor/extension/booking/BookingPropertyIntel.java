/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/booking/src/main/java/app/zaxor/extension/booking/BookingPropertyIntel.java
// Java / Android API 26+ / Clean-room Property Deal Audit, Price Watch, Review Trust & Direct Contact Engine

package app.zaxor.extension.booking;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import app.zaxor.aurora.AuroraComponents;
import app.zaxor.aurora.AuroraConfig;
import app.zaxor.aurora.AuroraGraphics;
import app.zaxor.aurora.AuroraI18n;
import app.zaxor.aurora.AuroraMotion;
import app.zaxor.aurora.AuroraReflectCache;
import app.zaxor.aurora.AuroraTokens;

public final class BookingPropertyIntel {

    private static final String WATCH_PREFS = "zaxor_booking_price_watch_v1";
    private static final int MAX_WATCHED_HOTELS = 40;

    private static volatile PropertySnapshot lastSnapshot;

    private BookingPropertyIntel() {}

    public static final class PropertySnapshot {
        public final int hotelId;
        public final String hotelName;
        public final String city;
        public final String fullAddress;
        public final String url;
        public final double latitude;
        public final double longitude;
        public final String currency;
        public final double basePrice;
        public final double allInclusivePrice;
        public final double excludedCharges;
        public final double strikethroughPrice;
        public final double reviewScore;
        public final int reviewsNumber;
        public final String reviewScoreWord;
        public final int preferredTier; // 0 = normal, 1 = Preferred, 2 = Preferred Plus
        public final boolean sponsored;
        public final long capturedAtMs;

        public PropertySnapshot(
                int hotelId, String hotelName, String city, String fullAddress, String url,
                double latitude, double longitude, String currency,
                double basePrice, double allInclusivePrice, double excludedCharges, double strikethroughPrice,
                double reviewScore, int reviewsNumber, String reviewScoreWord,
                int preferredTier, boolean sponsored, long capturedAtMs) {
            this.hotelId = hotelId;
            this.hotelName = hotelName != null ? hotelName : "";
            this.city = city != null ? city : "";
            this.fullAddress = fullAddress != null ? fullAddress : "";
            this.url = url != null ? url : "";
            this.latitude = latitude;
            this.longitude = longitude;
            this.currency = currency != null && !currency.isEmpty() ? currency : "USD";
            this.basePrice = Math.max(0.0, basePrice);
            this.allInclusivePrice = Math.max(0.0, allInclusivePrice > 0.0 ? allInclusivePrice : basePrice);
            this.excludedCharges = Math.max(0.0, excludedCharges);
            this.strikethroughPrice = Math.max(0.0, strikethroughPrice);
            this.reviewScore = Math.max(0.0, Math.min(10.0, reviewScore));
            this.reviewsNumber = Math.max(0, reviewsNumber);
            this.reviewScoreWord = reviewScoreWord != null ? reviewScoreWord : "";
            this.preferredTier = preferredTier;
            this.sponsored = sponsored;
            this.capturedAtMs = capturedAtMs;
        }
    }

    public static final class CrossedOutAudit {
        public final boolean hasStrikethrough;
        public final double claimedDiscountPct;
        public final double effectiveDiscountPct;
        public final double hiddenTaxPct;
        public final String verdict; // GENUINE, INFLATED_ANCHOR, TAX_WIPES_DISCOUNT, NO_STRIKETHROUGH

        public CrossedOutAudit(boolean hasStrikethrough, double claimedDiscountPct,
                double effectiveDiscountPct, double hiddenTaxPct, String verdict) {
            this.hasStrikethrough = hasStrikethrough;
            this.claimedDiscountPct = claimedDiscountPct;
            this.effectiveDiscountPct = effectiveDiscountPct;
            this.hiddenTaxPct = hiddenTaxPct;
            this.verdict = verdict;
        }
    }

    public static final class ReviewTrustAudit {
        public final String tier; // HIGH_CONFIDENCE, MODERATE, LOW_SAMPLE_CAUTION, UNVERIFIED
        public final double adjustedScore;
        public final String summaryEn;
        public final String summaryVi;

        public ReviewTrustAudit(String tier, double adjustedScore, String summaryEn, String summaryVi) {
            this.tier = tier;
            this.adjustedScore = adjustedScore;
            this.summaryEn = summaryEn;
            this.summaryVi = summaryVi;
        }
    }

    public static final class PriceWatchEntry {
        public final int hotelId;
        public final String hotelName;
        public final String currency;
        public final double firstPrice;
        public final double lastPrice;
        public final double minPrice;
        public final double maxPrice;
        public final long updatedAtMs;

        public PriceWatchEntry(int hotelId, String hotelName, String currency,
                double firstPrice, double lastPrice, double minPrice, double maxPrice, long updatedAtMs) {
            this.hotelId = hotelId;
            this.hotelName = hotelName;
            this.currency = currency;
            this.firstPrice = firstPrice;
            this.lastPrice = lastPrice;
            this.minPrice = minPrice;
            this.maxPrice = maxPrice;
            this.updatedAtMs = updatedAtMs;
        }

        public double deltaPctFromFirst() {
            if (firstPrice <= 0.0) return 0.0;
            return ((lastPrice - firstPrice) / firstPrice) * 100.0;
        }
    }

    /** Captures a live Booking Hotel object via AuroraReflectCache (zero raw reflection). */
    public static void observeHotelModel(Object hotelObj) {
        if (hotelObj == null) return;
        try {
            int id = asInt(AuroraReflectCache.invoke(hotelObj, "getHotelId"), 0);
            String name = asString(AuroraReflectCache.invoke(hotelObj, "getHotelName"));
            if (name.isEmpty()) name = asString(AuroraReflectCache.invoke(hotelObj, "getHotelNameTrans"));
            if (name.isEmpty()) return;

            String city = asString(AuroraReflectCache.invoke(hotelObj, "getCity"));
            if (city.isEmpty()) city = asString(AuroraReflectCache.invoke(hotelObj, "getCityNameInEnglish"));
            String addr = asString(AuroraReflectCache.invoke(hotelObj, "getFullAddress"));
            if (addr.isEmpty()) addr = asString(AuroraReflectCache.invoke(hotelObj, "getAddress"));
            String url = asString(AuroraReflectCache.invoke(hotelObj, "getURL"));
            double lat = asDouble(AuroraReflectCache.invoke(hotelObj, "getLatitude"), 0.0);
            double lng = asDouble(AuroraReflectCache.invoke(hotelObj, "getLongitude"), 0.0);
            String currency = asString(AuroraReflectCache.invoke(hotelObj, "getCurrencyCode"));
            double reviewScore = asDouble(AuroraReflectCache.invoke(hotelObj, "getReviewScore"), 0.0);
            int reviewsNumber = asInt(AuroraReflectCache.invoke(hotelObj, "getReviewsNumber"), 0);
            String scoreWord = asString(AuroraReflectCache.invoke(hotelObj, "getReviewScoreWord"));
            int pref = asInt(AuroraReflectCache.invoke(hotelObj, "getPreferred"), 0);
            int prefPlus = asInt(AuroraReflectCache.invoke(hotelObj, "getPreferredPlus"), 0);
            int prefTier = prefPlus > 0 ? 2 : (pref > 0 ? 1 : 0);
            boolean sponsored = AuroraReflectCache.invoke(hotelObj, "getSponsoredListing") != null;

            double basePrice = 0.0;
            double allIncPrice = 0.0;
            double excluded = 0.0;
            Object priceDetails = AuroraReflectCache.invoke(hotelObj, "getHotelPriceDetails");
            if (priceDetails != null) {
                basePrice = asDouble(AuroraReflectCache.invoke(priceDetails, "getPriceWithoutExcludedCharges"), 0.0);
                allIncPrice = asDouble(AuroraReflectCache.invoke(priceDetails, "getPriceIncludedExcludedCharges"), 0.0);
                excluded = asDouble(AuroraReflectCache.invoke(priceDetails, "getTotalExcludedCharges"), 0.0);
                String dCur = asString(AuroraReflectCache.invoke(priceDetails, "getCurrencyCode"));
                if (!dCur.isEmpty()) currency = dCur;
            }
            if (basePrice <= 0.0) {
                Object cheapest = AuroraReflectCache.invoke(hotelObj, "getCheapestBlockPrice");
                if (cheapest != null) {
                    basePrice = asDouble(AuroraReflectCache.invoke(cheapest, "toAmount"), 0.0);
                    String cCur = asString(AuroraReflectCache.invoke(cheapest, "getCurrencyCode"));
                    if (!cCur.isEmpty()) currency = cCur;
                }
            }

            double strikethrough = 0.0;
            Object composite = AuroraReflectCache.invoke(hotelObj, "getCompositePriceBreakdown");
            if (composite != null) {
                Object strikeMoney = AuroraReflectCache.invoke(composite, "getStrikethroughPriceValue");
                if (strikeMoney == null) {
                    strikeMoney = AuroraReflectCache.invoke(composite, "getStrikethroughPrice");
                }
                if (strikeMoney != null) {
                    strikethrough = asDouble(AuroraReflectCache.invoke(strikeMoney, "getValue"), 0.0);
                    if (strikethrough <= 0.0) {
                        strikethrough = asDouble(AuroraReflectCache.invoke(strikeMoney, "toAmount"), 0.0);
                    }
                }
            }

            PropertySnapshot snap = new PropertySnapshot(
                    id, name, city, addr, url, lat, lng, currency,
                    basePrice, allIncPrice, excluded, strikethrough,
                    reviewScore, reviewsNumber, scoreWord, prefTier, sponsored,
                    System.currentTimeMillis());
            lastSnapshot = snap;
        } catch (Throwable ignored) {}
    }

    public static void captureFromPropertyActivity(Activity activity) {
        if (activity == null) return;
        try {
            Object hotel = AuroraReflectCache.invoke(activity, "getHotel");
            if (hotel != null) {
                observeHotelModel(hotel);
                PropertySnapshot snap = lastSnapshot;
                if (snap != null && snap.allInclusivePrice > 0.0
                        && BookingSettings.isActive(BookingPatchFeature.LOCAL_PRICE_WATCH)) {
                    recordPriceSnapshot(activity, snap);
                }
            }
        } catch (Throwable ignored) {}
    }

    public static PropertySnapshot getLastSnapshot() {
        return lastSnapshot;
    }

    /** Clean-room crossed-out / strikethrough price authenticity audit. */
    public static CrossedOutAudit auditCrossedOutPrice(double basePrice, double allInclusivePrice, double strikethroughPrice) {
        double safeBase = Math.max(0.0, basePrice);
        double safeAllInc = allInclusivePrice > 0.0 ? allInclusivePrice : safeBase;
        double hiddenTaxPct = safeBase > 0.0 ? Math.max(0.0, ((safeAllInc - safeBase) / safeBase) * 100.0) : 0.0;
        if (strikethroughPrice <= 0.0 || strikethroughPrice <= safeBase) {
            return new CrossedOutAudit(false, 0.0, 0.0, hiddenTaxPct, "NO_STRIKETHROUGH");
        }
        double claimedPct = ((strikethroughPrice - safeBase) / strikethroughPrice) * 100.0;
        double effectivePct = ((strikethroughPrice - safeAllInc) / strikethroughPrice) * 100.0;
        String verdict;
        if (effectivePct <= 2.0) {
            verdict = "TAX_WIPES_DISCOUNT";
        } else if (claimedPct >= 55.0) {
            verdict = "INFLATED_ANCHOR";
        } else {
            verdict = "GENUINE";
        }
        return new CrossedOutAudit(true, claimedPct, effectivePct, hiddenTaxPct, verdict);
    }

    /** Clean-room Bayesian shrinkage & sample-size review reliability audit. */
    public static ReviewTrustAudit auditReviewTrust(double score, int reviewsCount) {
        double clamped = Math.max(0.0, Math.min(10.0, score));
        int n = Math.max(0, reviewsCount);
        // Bayesian shrinkage toward global prior 7.6 with weight m = 25 reviews
        double adjusted = ((n * clamped) + (25.0 * 7.6)) / (n + 25.0);
        if (n == 0 || clamped <= 0.0) {
            return new ReviewTrustAudit("UNVERIFIED", 0.0,
                    "No verified review sample available yet.",
                    "Chưa có dữ liệu đánh giá xác thực.");
        }
        if (n < 15) {
            return new ReviewTrustAudit("LOW_SAMPLE_CAUTION", adjusted,
                    String.format(Locale.US, "Caution: Only %d reviews (Bayesian adjusted: %.2f/10). Sort newest reviews first before booking.", n, adjusted),
                    String.format(Locale.US, "Cẩn trọng: Chỉ có %d đánh giá (điểm hiệu chỉnh Bayesian: %.2f/10). Nên xem đánh giá mới nhất trước khi đặt.", n, adjusted));
        }
        if (n < 80) {
            return new ReviewTrustAudit("MODERATE", adjusted,
                    String.format(Locale.US, "Moderate sample (%d reviews, Bayesian adjusted: %.2f/10). Check recent 3-month trend.", n, adjusted),
                    String.format(Locale.US, "Độ tin cậy trung bình (%d đánh giá, hiệu chỉnh: %.2f/10). Nên soi xu hướng 3 tháng gần nhất.", n, adjusted));
        }
        return new ReviewTrustAudit("HIGH_CONFIDENCE", adjusted,
                String.format(Locale.US, "High sample confidence (%d reviews, Bayesian adjusted: %.2f/10).", n, adjusted),
                String.format(Locale.US, "Độ tin cậy cao (%d đánh giá, hiệu chỉnh Bayesian: %.2f/10).", n, adjusted));
    }

    public static PriceWatchEntry recordPriceSnapshot(Context context, PropertySnapshot snap) {
        if (context == null || snap == null || snap.hotelId <= 0 || snap.allInclusivePrice <= 0.0) return null;
        try {
            SharedPreferences sp = context.getApplicationContext().getSharedPreferences(WATCH_PREFS, Context.MODE_PRIVATE);
            String key = "h_" + snap.hotelId;
            String existing = sp.getString(key, null);
            double first = snap.allInclusivePrice;
            double minP = snap.allInclusivePrice;
            double maxP = snap.allInclusivePrice;
            if (existing != null) {
                PriceWatchEntry prev = parseWatchEntry(snap.hotelId, existing);
                if (prev != null && prev.currency.equalsIgnoreCase(snap.currency)) {
                    first = prev.firstPrice;
                    minP = Math.min(prev.minPrice, snap.allInclusivePrice);
                    maxP = Math.max(prev.maxPrice, snap.allInclusivePrice);
                }
            }
            long now = System.currentTimeMillis();
            String safeName = snap.hotelName.replace('|', ' ').trim();
            String encoded = safeName + "|" + snap.currency + "|" + first + "|" + snap.allInclusivePrice
                    + "|" + minP + "|" + maxP + "|" + now;
            SharedPreferences.Editor ed = sp.edit().putString(key, encoded);
            // Evict oldest entry if cap exceeded
            Map<String, ?> all = sp.getAll();
            if (all.size() >= MAX_WATCHED_HOTELS && !all.containsKey(key)) {
                String oldestKey = null;
                long oldestTs = Long.MAX_VALUE;
                for (Map.Entry<String, ?> e : all.entrySet()) {
                    if (e.getValue() instanceof String) {
                        PriceWatchEntry pe = parseWatchEntry(0, (String) e.getValue());
                        if (pe != null && pe.updatedAtMs < oldestTs) {
                            oldestTs = pe.updatedAtMs;
                            oldestKey = e.getKey();
                        }
                    }
                }
                if (oldestKey != null) ed.remove(oldestKey);
            }
            ed.apply();
            return new PriceWatchEntry(snap.hotelId, safeName, snap.currency, first, snap.allInclusivePrice, minP, maxP, now);
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static List<PriceWatchEntry> loadWatchedEntries(Context context) {
        List<PriceWatchEntry> out = new ArrayList<>();
        if (context == null) return out;
        try {
            SharedPreferences sp = context.getApplicationContext().getSharedPreferences(WATCH_PREFS, Context.MODE_PRIVATE);
            for (Map.Entry<String, ?> e : sp.getAll().entrySet()) {
                if (!e.getKey().startsWith("h_") || !(e.getValue() instanceof String)) continue;
                int id = 0;
                try {
                    id = Integer.parseInt(e.getKey().substring(2));
                } catch (Throwable ignored) {}
                PriceWatchEntry entry = parseWatchEntry(id, (String) e.getValue());
                if (entry != null) out.add(entry);
            }
        } catch (Throwable ignored) {}
        return out;
    }

    static PriceWatchEntry parseWatchEntry(int id, String raw) {
        if (raw == null || raw.isEmpty()) return null;
        String[] parts = raw.split("\\|");
        if (parts.length < 7) return null;
        try {
            return new PriceWatchEntry(
                    id, parts[0], parts[1],
                    Double.parseDouble(parts[2]),
                    Double.parseDouble(parts[3]),
                    Double.parseDouble(parts[4]),
                    Double.parseDouble(parts[5]),
                    Long.parseLong(parts[6]));
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static String buildCompareUrl(String platform, String hotelName, String city) {
        String query = ((hotelName != null ? hotelName : "") + " " + (city != null ? city : "")).trim();
        String enc;
        try {
            enc = URLEncoder.encode(query, "UTF-8");
        } catch (Throwable t) {
            enc = query.replace(" ", "+");
        }
        String p = platform != null ? platform.toLowerCase(Locale.US) : "google";
        switch (p) {
            case "agoda":
                return "https://www.agoda.com/search?text=" + enc;
            case "trivago":
                return "https://www.trivago.com/en-US/srl?search=" + enc;
            case "direct":
                return "https://www.google.com/search?q=" + enc + "+official+website+phone";
            case "maps":
                return "https://www.google.com/maps/search/?api=1&query=" + enc;
            case "reviews":
                return "https://www.google.com/search?q=" + enc + "+recent+reviews";
            default:
                return "https://www.google.com/travel/hotels?q=" + enc;
        }
    }

    public static boolean openExternalUrl(Context context, String url) {
        if (context == null || url == null || url.isEmpty()) return false;
        try {
            Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(i);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** Interactive Aurora Property Deal Audit, Price Watch, Review Trust & Direct Contact Dialog. */
    public static void showPropertyInspector(final Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        final boolean vi = BookingSettings.isVietnamese();
        final String langMode = vi ? AuroraI18n.LANG_VI : AuroraI18n.getActiveLanguageMode();
        final AuroraTokens.BrandSpec brand = BookingSettingsDialog.brandSpec(activity);
        final AuroraConfig cfg = AuroraConfig.load(activity);
        final AuroraTokens.AuroraPalette p = AuroraTokens.resolve(activity, cfg, brand);

        final Dialog dialog = AuroraComponents.createFullscreenDialog(activity, p, cfg);
        final FrameLayout host = new FrameLayout(activity);
        host.setBackground(AuroraGraphics.makeCanvasBackground(p));
        AuroraI18n.applyLayoutDirection(host, AuroraI18n.getActiveLanguageMode());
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

        content.addView(AuroraComponents.makeSectionHeading(activity, p,
                AuroraI18n.localize(langMode,
                        "Booking Deal Audit, Price Watch & Contact Inspector",
                        "Soi Giá Thật, Theo Dõi Giá, Đánh Giá & Liên Hệ Trực Tiếp")));

        final PropertySnapshot snap = lastSnapshot;
        if (snap == null) {
            TextView empty = new TextView(activity);
            empty.setTextColor(p.textSecondary);
            empty.setText(AuroraI18n.localize(langMode,
                    "Open any hotel listing in Booking.com first to inspect crossed-out prices, compare rates across sites, check review trust, and find direct hotel contacts.",
                    "Hãy mở bất kỳ khách sạn nào trên Booking.com trước để soi giá gạch ngang, so sánh giá đa nền tảng, kiểm tra độ tin cậy đánh giá và tìm liên hệ trực tiếp."));
            content.addView(empty);
        } else {
            StringBuilder info = new StringBuilder();
            info.append(snap.hotelName);
            if (!snap.city.isEmpty()) info.append(" · ").append(snap.city);
            if (snap.preferredTier == 2) {
                info.append(vi ? "\n🏷️ NHÃN MINH BẠCH: Đối tác Preferred Plus (trả thêm hoa hồng đẩy top)"
                        : "\n🏷️ TRANSPARENCY TAG: Preferred Plus Partner (paid commission boost)");
            } else if (snap.preferredTier == 1) {
                info.append(vi ? "\n🏷️ NHÃN MINH BẠCH: Đối tác Preferred (trả thêm hoa hồng đẩy top)"
                        : "\n🏷️ TRANSPARENCY TAG: Preferred Partner (paid commission boost)");
            }
            if (snap.allInclusivePrice > 0.0) {
                info.append(String.format(Locale.US, "\n💰 %s: %.2f %s",
                        vi ? "Tổng giá gồm thuế/phí" : "All-inclusive total",
                        snap.allInclusivePrice, snap.currency));
                if (snap.excludedCharges > 0.0) {
                    info.append(String.format(Locale.US, " (+%.2f %s %s)",
                            snap.excludedCharges, snap.currency, vi ? "thuế/phí ẩn" : "excluded fees"));
                }
            }

            CrossedOutAudit priceAudit = auditCrossedOutPrice(snap.basePrice, snap.allInclusivePrice, snap.strikethroughPrice);
            if (priceAudit.hasStrikethrough) {
                info.append(String.format(Locale.US, "\n🔍 %s: %s (%.1f%% -> %.1f%% %s)",
                        vi ? "Kiểm tra giá gạch ngang" : "Crossed-out price audit",
                        priceAudit.verdict, priceAudit.claimedDiscountPct, priceAudit.effectiveDiscountPct,
                        vi ? "giảm thực sau thuế" : "net after tax"));
            }

            ReviewTrustAudit revAudit = auditReviewTrust(snap.reviewScore, snap.reviewsNumber);
            info.append("\n⭐ ").append(vi ? revAudit.summaryVi : revAudit.summaryEn);

            TextView card = new TextView(activity);
            card.setTextColor(p.textPrimary);
            card.setText(info.toString());
            card.setPadding(pad, pad, pad, pad);
            content.addView(card);

            if (BookingSettings.isApplied(BookingPatchFeature.MULTI_SITE_PRICE_COMPARE)) {
                content.addView(AuroraComponents.makeButton(activity, p,
                        AuroraI18n.localize(langMode, "🔎 Compare on Google Hotels", "🔎 So sánh giá trên Google Hotels"),
                        1, v -> openExternalUrl(activity, buildCompareUrl("google", snap.hotelName, snap.city))));
                content.addView(AuroraComponents.makeButton(activity, p,
                        AuroraI18n.localize(langMode, "🏨 Compare on Agoda / Trivago", "🏨 So sánh giá trên Agoda / Trivago"),
                        1, v -> openExternalUrl(activity, buildCompareUrl("agoda", snap.hotelName, snap.city))));
            }
            if (BookingSettings.isApplied(BookingPatchFeature.HOTEL_DIRECT_CONTACT)) {
                content.addView(AuroraComponents.makeButton(activity, p,
                        AuroraI18n.localize(langMode, "📞 Find Direct Hotel Website & Phone", "📞 Tìm Website & SĐT trực tiếp khách sạn"),
                        1, v -> openExternalUrl(activity, buildCompareUrl("direct", snap.hotelName, snap.city))));
                content.addView(AuroraComponents.makeButton(activity, p,
                        AuroraI18n.localize(langMode, "📍 Open Hotel on Google Maps", "📍 Mở vị trí khách sạn trên Google Maps"),
                        1, v -> {
                            String mapUrl = (snap.latitude != 0.0 || snap.longitude != 0.0)
                                    ? String.format(Locale.US, "https://www.google.com/maps/search/?api=1&query=%.6f,%.6f", snap.latitude, snap.longitude)
                                    : buildCompareUrl("maps", snap.hotelName, snap.city);
                            openExternalUrl(activity, mapUrl);
                        }));
            }
            if (BookingSettings.isApplied(BookingPatchFeature.REVIEW_TRUST_AUDIT)) {
                content.addView(AuroraComponents.makeButton(activity, p,
                        AuroraI18n.localize(langMode, "📝 Cross-Check Recent External Reviews", "📝 Đối chiếu đánh giá gần đây ngoài Booking"),
                        1, v -> openExternalUrl(activity, buildCompareUrl("reviews", snap.hotelName, snap.city))));
            }
        }

        List<PriceWatchEntry> watched = loadWatchedEntries(activity);
        if (!watched.isEmpty() && BookingSettings.isApplied(BookingPatchFeature.LOCAL_PRICE_WATCH)) {
            content.addView(AuroraComponents.makeSectionHeading(activity, p,
                    AuroraI18n.localize(langMode, "📉 Local Price Watch History", "📉 Lịch Sử Theo Dõi Giá Phòng")));
            StringBuilder wb = new StringBuilder();
            for (PriceWatchEntry e : watched) {
                double d = e.deltaPctFromFirst();
                String sign = d > 0.05 ? "+" : "";
                wb.append(String.format(Locale.US, "• %s: %.2f %s (%s%.1f%% | min %.2f)\n",
                        e.hotelName, e.lastPrice, e.currency, sign, d, e.minPrice));
            }
            TextView wView = new TextView(activity);
            wView.setTextColor(p.textSecondary);
            wView.setText(wb.toString().trim());
            content.addView(wView);
        }

        content.addView(AuroraComponents.makeButton(activity, p,
                AuroraI18n.localize(langMode, "Close", "Đóng"),
                0, v -> dialog.dismiss()));
        dialog.show();
    }

    static void clearTestState() {
        lastSnapshot = null;
    }

    private static String asString(Object o) {
        return o instanceof CharSequence ? o.toString().trim() : "";
    }

    private static int asInt(Object o, int fallback) {
        return o instanceof Number ? ((Number) o).intValue() : fallback;
    }

    private static double asDouble(Object o, double fallback) {
        return o instanceof Number ? ((Number) o).doubleValue() : fallback;
    }
}
