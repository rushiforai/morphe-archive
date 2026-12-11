/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/photos/src/main/java/app/zaxor/extension/photos/PhotosAmbientAndGuestEngine.java
// Java / Android API 26+ / Offline Ambient OLED Photo Frame (#9) & Guest Photo Showcase Lock (#15)

package app.zaxor.extension.photos;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.BatteryManager;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Combines two clean-room display &amp; privacy showcase studios for Google Photos X0R:
 * <ul>
 *   <li><b>#9 Ambient OLED Photo Frame:</b> Turns the phone on a desk/charger into a pure-black
 *       digital photo frame with deterministic anti-burn-in pixel shifting ({@code +-8px}),
 *       minimal clock, configurable interval ({@code 3s/5s/10s/30s}), sleep timer
 *       ({@code Off/15m/30m/60m}), and automatic low-battery unplugged exit ({@code <=15%}).</li>
 *   <li><b>#15 Guest Photo Showcase Lock:</b> Hand your phone to a friend showing ONLY the
 *       chosen 1–20 photos in a locked fullscreen viewer with swipe &amp; double-tap zoom;
 *       {@code Back} and exit are trapped until unlocked by a 4-digit Guest PIN or the user's
 *       Photos App Lock PIN.</li>
 * </ul>
 */
@SuppressWarnings("unused")
public final class PhotosAmbientAndGuestEngine {

    public static final int DEFAULT_MAX_BURN_IN_SHIFT_PX = 8;
    public static final int DEFAULT_LOW_BATTERY_EXIT_PCT = 15;

    /**
     * Pure testable state machine for Guest Photo Showcase Lock (#15).
     */
    public static final class GuestSessionState {
        private final List<String> allowedItems;
        private final String exitPinHash;
        private int currentIndex;
        private boolean locked;
        private int failedAttempts;

        public GuestSessionState(List<String> allowedItems, String rawExitPin) {
            this.allowedItems = allowedItems != null
                    ? Collections.unmodifiableList(new ArrayList<>(allowedItems))
                    : Collections.emptyList();
            this.exitPinHash = (rawExitPin != null && !rawExitPin.isEmpty())
                    ? PhotosAppLock.hashPinPbkdf2(rawExitPin)
                    : null;
            this.currentIndex = 0;
            this.locked = true;
        }

        public int size() {
            return allowedItems.size();
        }

        public int getCurrentIndex() {
            return currentIndex;
        }

        public String currentItem() {
            if (allowedItems.isEmpty()) return null;
            return allowedItems.get(currentIndex);
        }

        public boolean isLocked() {
            return locked;
        }

        public boolean canDismiss() {
            return !locked;
        }

        public int getFailedAttempts() {
            return failedAttempts;
        }

        public boolean next() {
            if (currentIndex + 1 < allowedItems.size()) {
                currentIndex++;
                return true;
            }
            return false;
        }

        public boolean prev() {
            if (currentIndex > 0) {
                currentIndex--;
                return true;
            }
            return false;
        }

        public void jumpTo(int index) {
            if (allowedItems.isEmpty()) {
                currentIndex = 0;
                return;
            }
            currentIndex = Math.max(0, Math.min(allowedItems.size() - 1, index));
        }

        /**
         * Verifies candidate PIN against either the session Guest PIN or (if none set) the
         * configured {@link PhotosAppLock} real PIN.
         */
        public boolean attemptUnlock(String candidatePin) {
            if (!locked) return true;
            if (candidatePin == null || candidatePin.isEmpty()) {
                failedAttempts++;
                return false;
            }
            boolean ok;
            if (exitPinHash != null) {
                ok = PhotosAppLock.verifyPinHash(candidatePin, exitPinHash);
            } else if (PhotosAppLock.hasCustomPin()) {
                ok = PhotosAppLock.verifyPinMode(candidatePin) == PhotosAppLock.PIN_MATCH_REAL;
            } else {
                ok = false;
            }
            if (ok) {
                locked = false;
                return true;
            }
            failedAttempts++;
            return false;
        }
    }

    private PhotosAmbientAndGuestEngine() {
    }

    /**
     * Pure deterministic OLED anti-burn-in pixel-shift calculator bounded strictly inside
     * {@code [-maxShiftPx, +maxShiftPx]} along both axes.
     */
    public static int[] computePixelShiftOffset(long tickIndex, int maxShiftPx) {
        int cap = Math.max(1, Math.min(24, maxShiftPx));
        double angleX = (tickIndex * 0.73) % (Math.PI * 2.0);
        double angleY = (tickIndex * 1.19 + 0.5) % (Math.PI * 2.0);
        int dx = Math.max(-cap, Math.min(cap, (int) Math.round(Math.sin(angleX) * cap)));
        int dy = Math.max(-cap, Math.min(cap, (int) Math.round(Math.cos(angleY) * cap)));
        return new int[]{dx, dy};
    }

    /** Pure low-battery protection guard for Ambient OLED Photo Frame (#9). */
    public static boolean shouldAutoStopForLowBattery(int batteryPct, boolean isCharging, int minBatteryPct) {
        if (isCharging) return false;
        if (batteryPct < 0) return false;
        return batteryPct <= Math.max(5, Math.min(50, minBatteryPct));
    }

    // -------------------------------------------------------------------------
    // Aurora Glass Menu & Launchers
    // -------------------------------------------------------------------------

    public static void openStudioMenu(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        String[] actions = {
                PhotosI18n.t("1. Guest Photo Showcase Lock (Pin 1–20 Photos for Friends)",
                        "1. Khóa xem ảnh cho Khách (chỉ xem đúng ảnh đã chọn)"),
                PhotosI18n.t("2. Ambient OLED Photo Frame (Pick Photos -> Desk Slideshow)",
                        "2. Khung ảnh OLED chống lưu ảnh (Chọn ảnh trình chiếu bàn làm việc)"),
                PhotosI18n.t("3. Ambient OLED Photo Frame (Auto-Load Recent Camera Photos)",
                        "3. Khung ảnh OLED nhanh (Tự phát ảnh Camera gần nhất)")
        };
        PhotosAuroraModal.showActions(activity,
                PhotosI18n.t("Guest Showcase & OLED Frame", "Khóa Khách & Khung Ảnh OLED"),
                PhotosI18n.t("Zero-peek friend viewer & AMOLED burn-in-safe desk frame",
                        "Cho mượn máy không sợ lướt trộm & khung ảnh OLED tự dịch pixel"),
                actions, which -> {
                    if (which == 0) {
                        if (activity instanceof PhotosSettingsActivity) {
                            ((PhotosSettingsActivity) activity).launchSafPickGuestShowcasePhotos();
                        }
                    } else if (which == 1) {
                        if (activity instanceof PhotosSettingsActivity) {
                            ((PhotosSettingsActivity) activity).launchSafPickAmbientFramePhotos();
                        }
                    } else {
                        launchAmbientFromRecentCameraAsync(activity);
                    }
                });
    }

    /** Called after user picks 1–20 photos for Guest Photo Showcase Lock (#15). */
    public static void handlePickedGuestUris(Activity activity, List<Uri> uris) {
        if (activity == null || uris == null || uris.isEmpty()) return;
        final List<Uri> bounded = uris.size() > 20 ? new ArrayList<>(uris.subList(0, 20)) : new ArrayList<>(uris);
        PhotosAuroraModal.showInput(activity,
                PhotosI18n.t("Set 4-Digit Guest Exit PIN", "Đặt mã PIN 4 số để thoát chế độ Khách"),
                PhotosI18n.t("Guest can ONLY view these " + bounded.size()
                                + " photo(s). Back button stays locked until this PIN is entered.",
                        "Khách CHỈ xem được đúng " + bounded.size()
                                + " ảnh này. Nút Back bị khóa cho tới khi nhập đúng mã PIN."),
                "1234",
                "",
                InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD,
                8,
                PhotosI18n.t("Start Locked Showcase", "Bắt đầu Khóa Khách"),
                pin -> {
                    String trimmed = pin != null ? pin.trim() : "";
                    if (trimmed.length() < 4) {
                        Toast.makeText(activity,
                                PhotosI18n.t("PIN must be at least 4 digits", "Mã PIN tối thiểu 4 chữ số"),
                                Toast.LENGTH_SHORT).show();
                        return;
                    }
                    openLockedGuestViewer(activity, bounded, trimmed);
                });
    }

    private static void openLockedGuestViewer(Activity activity, List<Uri> uris, String exitPin) {
        List<String> keys = new ArrayList<>(uris.size());
        for (Uri u : uris) keys.add(u.toString());
        final GuestSessionState state = new GuestSessionState(keys, exitPin);
        final Context appCtx = activity.getApplicationContext() != null ? activity.getApplicationContext() : activity;

        Dialog dlg = new Dialog(activity, android.R.style.Theme_Black_NoTitleBar_Fullscreen);
        dlg.setCancelable(false);
        dlg.setCanceledOnTouchOutside(false);

        FrameLayout root = new FrameLayout(activity);
        root.setBackgroundColor(Color.BLACK);

        final ImageView imgView = new ImageView(activity);
        imgView.setScaleType(ImageView.ScaleType.FIT_CENTER);
        root.addView(imgView, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        // Top HUD bar
        LinearLayout topBar = new LinearLayout(activity);
        topBar.setOrientation(LinearLayout.HORIZONTAL);
        topBar.setGravity(Gravity.CENTER_VERTICAL);
        topBar.setBackgroundColor(0xAA000000);
        int p = dp(activity, 12);
        topBar.setPadding(p, dp(activity, 32), p, p);

        final TextView badge = new TextView(activity);
        badge.setTextColor(0xFFF8FAFC);
        badge.setTypeface(Typeface.DEFAULT_BOLD);
        badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        topBar.addView(badge, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView unlockBtn = new TextView(activity);
        unlockBtn.setText(PhotosI18n.t("🔒 Unlock", "🔒 Mở khóa"));
        unlockBtn.setTextColor(0xFF38BDF8);
        unlockBtn.setTypeface(Typeface.DEFAULT_BOLD);
        unlockBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        unlockBtn.setPadding(dp(activity, 10), dp(activity, 6), dp(activity, 10), dp(activity, 6));
        topBar.addView(unlockBtn);
        root.addView(topBar, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP));

        // Bottom Prev / Zoom / Next controls
        LinearLayout nav = new LinearLayout(activity);
        nav.setOrientation(LinearLayout.HORIZONTAL);
        nav.setGravity(Gravity.CENTER);
        nav.setBackgroundColor(0xAA000000);
        nav.setPadding(p, p, p, dp(activity, 24));

        TextView prevBtn = makeNavBtn(activity, "◀ " + PhotosI18n.t("Prev", "Trước"));
        TextView zoomBtn = makeNavBtn(activity, "🔍 1x / 2x");
        TextView nextBtn = makeNavBtn(activity, PhotosI18n.t("Next", "Sau") + " ▶");
        nav.addView(prevBtn, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        nav.addView(zoomBtn, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        nav.addView(nextBtn, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        root.addView(nav, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM));

        final Bitmap[] currentBmp = new Bitmap[1];
        final boolean[] zoomed = {false};

        final Runnable loadCurrent = () -> {
            zoomed[0] = false;
            imgView.setScaleX(1f);
            imgView.setScaleY(1f);
            badge.setText(String.format(Locale.US, "🔒 %s (%d/%d)",
                    PhotosI18n.t("Guest Lock", "Chế độ Khách"),
                    state.getCurrentIndex() + 1, state.size()));
            final Uri target = uris.get(state.getCurrentIndex());
            new Thread(() -> {
                Bitmap b = PhotosPrivacyStudioEngine.decodeBoundedBitmap(appCtx, target, 1920);
                activity.runOnUiThread(() -> {
                    if (!dlg.isShowing()) {
                        if (b != null) b.recycle();
                        return;
                    }
                    Bitmap old = currentBmp[0];
                    currentBmp[0] = b;
                    imgView.setImageBitmap(b);
                    if (old != null && !old.isRecycled()) old.recycle();
                });
            }, "PhotosX0R-GuestLoad").start();
        };

        prevBtn.setOnClickListener(v -> {
            if (state.prev()) loadCurrent.run();
        });
        nextBtn.setOnClickListener(v -> {
            if (state.next()) loadCurrent.run();
        });
        zoomBtn.setOnClickListener(v -> {
            zoomed[0] = !zoomed[0];
            float s = zoomed[0] ? 2.0f : 1.0f;
            imgView.animate().scaleX(s).scaleY(s).setDuration(180).start();
        });

        // Horizontal swipe gesture
        final float[] downX = {0f};
        imgView.setOnTouchListener((v, ev) -> {
            if (ev.getActionMasked() == MotionEvent.ACTION_DOWN) {
                downX[0] = ev.getX();
                return true;
            } else if (ev.getActionMasked() == MotionEvent.ACTION_UP) {
                float dx = ev.getX() - downX[0];
                if (dx < -90f && state.next()) loadCurrent.run();
                else if (dx > 90f && state.prev()) loadCurrent.run();
                return true;
            }
            return false;
        });

        final Runnable promptUnlock = () -> PhotosAuroraModal.showInput(activity,
                PhotosI18n.t("Unlock Guest Showcase", "Mở khóa chế độ Khách"),
                PhotosI18n.t("Enter Guest Exit PIN to return to your library",
                        "Nhập mã PIN Khách để quay lại thư viện ảnh"),
                "PIN",
                "",
                InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD,
                8,
                PhotosI18n.t("Unlock", "Mở khóa"),
                entered -> {
                    if (state.attemptUnlock(entered != null ? entered.trim() : "")) {
                        dlg.dismiss();
                    } else {
                        Toast.makeText(activity,
                                PhotosI18n.t("Wrong PIN (" + state.getFailedAttempts() + ")",
                                        "Sai mã PIN (" + state.getFailedAttempts() + ")"),
                                Toast.LENGTH_SHORT).show();
                    }
                });

        unlockBtn.setOnClickListener(v -> promptUnlock.run());
        dlg.setOnKeyListener((d, keyCode, event) -> {
            if ((keyCode == KeyEvent.KEYCODE_BACK || keyCode == KeyEvent.KEYCODE_ESCAPE)
                    && event.getAction() == KeyEvent.ACTION_UP) {
                if (state.canDismiss()) {
                    dlg.dismiss();
                } else {
                    promptUnlock.run();
                }
                return true;
            }
            return false;
        });
        dlg.setOnDismissListener(d -> {
            if (currentBmp[0] != null && !currentBmp[0].isRecycled()) {
                currentBmp[0].recycle();
                currentBmp[0] = null;
            }
        });

        dlg.setContentView(root);
        Window w = dlg.getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new ColorDrawable(Color.BLACK));
        }
        PhotosAppLock.secureDialog(dlg);
        PhotosAppLock.trackOwnedDialog(dlg);
        PhotosHooks.recordHit("guest_showcase_lock_started");
        dlg.show();
        loadCurrent.run();
    }

    // -------------------------------------------------------------------------
    // #9 Ambient OLED Photo Frame
    // -------------------------------------------------------------------------

    private static void launchAmbientFromRecentCameraAsync(Activity activity) {
        final Context appCtx = activity.getApplicationContext() != null ? activity.getApplicationContext() : activity;
        Toast.makeText(activity,
                PhotosI18n.t("Loading recent photos for OLED Frame…", "Đang nạp ảnh gần đây cho Khung OLED…"),
                Toast.LENGTH_SHORT).show();
        new Thread(() -> {
            List<PhotosSearchAndFilterEngine.IndexedMedia> all =
                    PhotosSearchAndFilterEngine.scanDeviceMedia(appCtx, false);
            List<Uri> uris = new ArrayList<>();
            for (PhotosSearchAndFilterEngine.IndexedMedia m : all) {
                if (!m.isVideo && m.uri != null && m.width >= 600) {
                    uris.add(m.uri);
                    if (uris.size() >= 40) break;
                }
            }
            activity.runOnUiThread(() -> {
                if (uris.isEmpty()) {
                    Toast.makeText(activity,
                            PhotosI18n.t("No photos found for OLED Frame", "Không tìm thấy ảnh cho Khung OLED"),
                            Toast.LENGTH_SHORT).show();
                    return;
                }
                handlePickedAmbientUris(activity, uris);
            });
        }, "PhotosX0R-AmbientLoad").start();
    }

    public static void handlePickedAmbientUris(Activity activity, List<Uri> uris) {
        if (activity == null || uris == null || uris.isEmpty()) return;
        String[] presets = {
                PhotosI18n.t("Fast • 5s interval • 15 min sleep timer", "Nhanh • 5 giây/ảnh • Hẹn tắt 15 phút"),
                PhotosI18n.t("Desk • 10s interval • 30 min sleep timer", "Bàn làm việc • 10 giây/ảnh • Hẹn tắt 30 phút"),
                PhotosI18n.t("Calm • 30s interval • 60 min sleep timer", "Êm dịu • 30 giây/ảnh • Hẹn tắt 60 phút"),
                PhotosI18n.t("Always On • 10s interval • Battery Guard <=15%",
                        "Liên tục • 10 giây/ảnh • Tự tắt khi pin <=15%")
        };
        int[] intervalsSec = {5, 10, 30, 10};
        int[] sleepMins = {15, 30, 60, 0};
        PhotosAuroraModal.showActions(activity,
                PhotosI18n.t("Ambient OLED Frame Settings", "Cài đặt Khung ảnh OLED"),
                PhotosI18n.t(uris.size() + " photo(s) ready • Auto ±8px burn-in shift",
                        "Sẵn sàng " + uris.size() + " ảnh • Tự dịch ±8px chống burn-in"),
                presets, which -> startAmbientSlideshow(activity, uris, intervalsSec[which], sleepMins[which]));
    }

    private static void startAmbientSlideshow(Activity activity, List<Uri> uris,
            int intervalSec, int sleepMinutes) {
        final Context appCtx = activity.getApplicationContext() != null ? activity.getApplicationContext() : activity;
        Dialog dlg = new Dialog(activity, android.R.style.Theme_Black_NoTitleBar_Fullscreen);

        FrameLayout root = new FrameLayout(activity);
        root.setBackgroundColor(Color.BLACK);

        final ImageView photo = new ImageView(activity);
        photo.setScaleType(ImageView.ScaleType.FIT_CENTER);
        root.addView(photo, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        final LinearLayout clockBox = new LinearLayout(activity);
        clockBox.setOrientation(LinearLayout.VERTICAL);
        clockBox.setPadding(dp(activity, 20), dp(activity, 14), dp(activity, 20), dp(activity, 24));
        clockBox.setBackgroundColor(0x66000000);

        final TextView clockTv = new TextView(activity);
        clockTv.setTextColor(0xFFF8FAFC);
        clockTv.setTypeface(Typeface.create("sans-serif-light", Typeface.NORMAL));
        clockTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 40f);
        clockBox.addView(clockTv);

        final TextView subTv = new TextView(activity);
        subTv.setTextColor(0xCC94A3B8);
        subTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        clockBox.addView(subTv);

        root.addView(clockBox, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM));

        final Handler handler = new Handler(Looper.getMainLooper());
        final int[] idx = {0};
        final long[] tick = {0L};
        final long startMs = System.currentTimeMillis();
        final Bitmap[] activeBmp = new Bitmap[1];
        final SimpleDateFormat timeFmt = new SimpleDateFormat("HH:mm", Locale.US);
        final SimpleDateFormat dateFmt = new SimpleDateFormat("EEE, dd MMM yyyy", Locale.US);

        final Runnable[] stepRef = new Runnable[1];
        stepRef[0] = () -> {
            if (!dlg.isShowing() || activity.isFinishing() || activity.isDestroyed()) return;

            if (sleepMinutes > 0 && (System.currentTimeMillis() - startMs) >= sleepMinutes * 60_000L) {
                dlg.dismiss();
                return;
            }
            if (isLowBatteryUnplugged(appCtx)) {
                Toast.makeText(activity,
                        PhotosI18n.t("Ambient OLED Frame paused (battery <=15%)",
                                "Tự tắt Khung OLED để bảo vệ pin (<=15%)"),
                        Toast.LENGTH_LONG).show();
                dlg.dismiss();
                return;
            }

            // Anti-burn-in pixel shift
            int[] shift = computePixelShiftOffset(tick[0]++, DEFAULT_MAX_BURN_IN_SHIFT_PX);
            clockBox.setTranslationX(shift[0]);
            clockBox.setTranslationY(shift[1]);
            Date now = new Date();
            clockTv.setText(timeFmt.format(now));
            subTv.setText(dateFmt.format(now) + "  •  " + ((idx[0] % uris.size()) + 1) + "/" + uris.size()
                    + "  •  " + PhotosI18n.t("Tap anywhere to exit", "Chạm màn hình để thoát"));

            final Uri u = uris.get(idx[0] % uris.size());
            idx[0]++;
            new Thread(() -> {
                Bitmap b = PhotosPrivacyStudioEngine.decodeBoundedBitmap(appCtx, u, 1600);
                activity.runOnUiThread(() -> {
                    if (!dlg.isShowing()) {
                        if (b != null) b.recycle();
                        return;
                    }
                    Bitmap old = activeBmp[0];
                    activeBmp[0] = b;
                    photo.setAlpha(0.15f);
                    photo.setImageBitmap(b);
                    photo.animate().alpha(1f).setDuration(420).start();
                    if (old != null && !old.isRecycled()) old.recycle();
                });
            }, "PhotosX0R-AmbientFrame").start();

            handler.postDelayed(stepRef[0], Math.max(3, intervalSec) * 1000L);
        };

        root.setOnClickListener(v -> dlg.dismiss());
        dlg.setOnDismissListener(d -> {
            handler.removeCallbacksAndMessages(null);
            if (activeBmp[0] != null && !activeBmp[0].isRecycled()) {
                activeBmp[0].recycle();
                activeBmp[0] = null;
            }
        });

        dlg.setContentView(root);
        Window w = dlg.getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new ColorDrawable(Color.BLACK));
            w.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        }
        PhotosAppLock.trackOwnedDialog(dlg);
        PhotosHooks.recordHit("ambient_oled_frame_started");
        dlg.show();
        handler.post(stepRef[0]);
    }

    private static boolean isLowBatteryUnplugged(Context ctx) {
        try {
            Intent intent = ctx.registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
            if (intent == null) return false;
            int level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
            int scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1);
            int plugged = intent.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0);
            int pct = (level >= 0 && scale > 0) ? (level * 100 / scale) : -1;
            return shouldAutoStopForLowBattery(pct, plugged != 0, DEFAULT_LOW_BATTERY_EXIT_PCT);
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static TextView makeNavBtn(Context ctx, String label) {
        TextView tv = new TextView(ctx);
        tv.setText(label);
        tv.setGravity(Gravity.CENTER);
        tv.setTextColor(0xFFE2E8F0);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        tv.setPadding(dp(ctx, 8), dp(ctx, 10), dp(ctx, 8), dp(ctx, 10));
        return tv;
    }

    private static int dp(Context ctx, int v) {
        return Math.round(v * ctx.getResources().getDisplayMetrics().density);
    }
}
