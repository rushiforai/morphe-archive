/*
 * Derived from quwi26/Quwis-Patches & ImNoammm/Noams-Morphe-Patches (GPL-3.0) and adapted for KazeXor Chess X0R.
 */
package app.zaxor.extension.chess.gamereview;

import android.app.Activity;
import android.app.Dialog;
import android.graphics.Color;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;

import app.zaxor.extension.chess.ChessI18n;
import app.zaxor.extension.chess.Features;
import app.zaxor.extension.chess.Utils;
import app.zaxor.extension.chess.settings.StudioComponents;
import app.zaxor.extension.chess.settings.StudioIcons;
import app.zaxor.extension.chess.settings.StudioThemeEngine;
import app.zaxor.extension.chess.stockfish.BridgeSettings;

/**
 * Game Review chooser rendered as a sleek Royal Atelier StudioBottomSheet.
 * Lets the user pick Chess.com, Local Stockfish 19 (offline), Stockfish on PC (LAN sf-bridge),
 * or Lichess analysis on finished games.
 */
public final class ReviewChooser {
    private static GameReview.Mode[] modes() {
        List<GameReview.Mode> modes = new ArrayList<>();
        modes.add(GameReview.Mode.CHESSCOM);
        if (Features.stockfishPatched()) modes.add(GameReview.Mode.STOCKFISH);
        if (GameReview.computerReview()) modes.add(GameReview.Mode.LAPTOP);
        modes.add(GameReview.Mode.LICHESS);
        return modes.toArray(new GameReview.Mode[0]);
    }

    private static String title(GameReview.Mode mode) {
        switch (mode) {
            case CHESSCOM: return ChessI18n.t("Xem lại trên Chess.com", "Review on Chess.com");
            case STOCKFISH: return ChessI18n.t("Stockfish 19 cục bộ (Ngoại tuyến)", "Local Stockfish 19 (Offline)");
            case LAPTOP: return ChessI18n.t("Stockfish trên Máy tính (Wi-Fi LAN)", "Stockfish on Your Computer (LAN)");
            default: return ChessI18n.t("Phân tích bằng Lichess", "Analyze with Lichess");
        }
    }

    private static String subtitle(GameReview.Mode mode) {
        switch (mode) {
            case CHESSCOM: return ChessI18n.t("Sử dụng máy chủ Game Review mặc định của Chess.com", "Use Chess.com's default cloud review");
            case STOCKFISH: return ChessI18n.t("Chạy Stockfish 19 miễn phí ngay trên điện thoại", "Free offline Stockfish 19 directly on your phone");
            case LAPTOP: return ChessI18n.t("Tận dụng CPU đa nhân trên PC qua sf-bridge", "Offload deep analysis to your desktop via sf-bridge");
            default: return ChessI18n.t("Phân tích qua máy chủ hoặc bàn phân tích Lichess", "Review via Lichess servers or analysis board");
        }
    }

    private static int[] modeColors(GameReview.Mode mode) {
        switch (mode) {
            case CHESSCOM: return new int[] {0xFF81B64C, 0xFF4D7C0F};
            case STOCKFISH: return new int[] {0xFF10B981, 0xFF06B6D4};
            case LAPTOP: return new int[] {0xFF3B82F6, 0xFF8B5CF6};
            default: return new int[] {0xFFF59E0B, 0xFFEC4899};
        }
    }

    private static int modeIcon(GameReview.Mode mode) {
        switch (mode) {
            case CHESSCOM: return StudioIcons.IC_CROWN;
            case STOCKFISH: return StudioIcons.IC_BOLT;
            case LAPTOP: return StudioIcons.IC_SLIDERS;
            default: return StudioIcons.IC_GLOBE;
        }
    }

    private static final long CHOICE_MS = 5_000;

    private static boolean replaying;
    private static long chosenAt;

    private ReviewChooser() {}

    public static boolean intercept(Object first, Object second, Object third) {
        if (replaying || !GameReview.enabled()) return false;
        if (!isReview(second) && !isReview(third)) return false;
        if (System.currentTimeMillis() - chosenAt < CHOICE_MS) return false;
        Activity activity = Utils.topActivity();
        StackTraceElement caller = new Throwable().getStackTrace()[1];
        Method method = callerMethod(caller, first, second, third);
        if (activity == null || method == null || activity.isFinishing() || activity.isDestroyed()) return false;

        StudioThemeEngine.Tokens t = StudioThemeEngine.resolve(activity);
        GameReview.Mode[] modes = modes();
        LinearLayout body = new LinearLayout(activity);
        body.setOrientation(LinearLayout.VERTICAL);
        LinearLayout card = StudioComponents.card(activity, t);
        Dialog[] holder = new Dialog[1];

        for (int i = 0; i < modes.length; i++) {
            final GameReview.Mode picked = modes[i];
            if (i > 0) card.addView(StudioComponents.divider(activity, t, 60));
            int[] cols = modeColors(picked);
            LinearLayout row = new LinearLayout(activity);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(StudioComponents.dp(activity, 14), StudioComponents.dp(activity, 12),
                StudioComponents.dp(activity, 14), StudioComponents.dp(activity, 12));
            row.setBackground(StudioComponents.rowRipple(t));

            FrameLayout badge = StudioComponents.iconBadge(activity, t,
                StudioIcons.create(modeIcon(picked), Color.WHITE), cols[0], cols[1], 38);
            LinearLayout.LayoutParams bLp = new LinearLayout.LayoutParams(
                StudioComponents.dp(activity, 38), StudioComponents.dp(activity, 38));
            bLp.setMarginEnd(StudioComponents.dp(activity, 12));
            row.addView(badge, bLp);

            LinearLayout texts = new LinearLayout(activity);
            texts.setOrientation(LinearLayout.VERTICAL);
            texts.addView(StudioComponents.text(activity, title(picked), 15f, t.textPrimary, true));
            TextView sub = StudioComponents.text(activity, subtitle(picked), 12f, t.textSecondary, false);
            sub.setPadding(0, StudioComponents.dp(activity, 2), 0, 0);
            texts.addView(sub);
            row.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            ImageView chev = new ImageView(activity);
            chev.setImageDrawable(StudioIcons.create(StudioIcons.IC_CHEVRON_RIGHT, t.textMuted));
            row.addView(chev, new LinearLayout.LayoutParams(
                StudioComponents.dp(activity, 18), StudioComponents.dp(activity, 18)));

            row.setOnClickListener(v -> {
                StudioComponents.hapticTap(v, t);
                if (holder[0] != null) holder[0].dismiss();
                if (picked == GameReview.Mode.LICHESS) {
                    if (GameReview.lichessMethod() == null) {
                        GameReview.askLichessMethod(activity, () -> lichess(activity, method, first, second, third));
                    } else {
                        lichess(activity, method, first, second, third);
                    }
                } else if (picked == GameReview.Mode.LAPTOP && !BridgeSettings.configured()) {
                    askComputer(activity);
                } else {
                    review(picked, method, first, second, third);
                }
            });
            card.addView(row);
        }
        body.addView(card);
        holder[0] = StudioComponents.createBottomSheet(activity, t,
            ChessI18n.t("Chọn nguồn Phân tích ván đấu", "Choose Game Review Engine"),
            ChessI18n.t("Chỉ dành cho ván đã kết thúc · 100% Fair-Play", "Finished games only · 100% Fair-Play"),
            body);
        if (holder[0] == null) return false;
        holder[0].show();
        return true;
    }

    private static void review(GameReview.Mode mode, Method method, Object first, Object second, Object third) {
        GameReview.setMode(mode);
        chosenAt = System.currentTimeMillis();
        replay(method, first, second, third);
    }

    private static void askComputer(Activity activity) {
        StudioThemeEngine.Tokens t = StudioThemeEngine.resolve(activity);
        LinearLayout body = new LinearLayout(activity);
        body.setOrientation(LinearLayout.VERTICAL);
        TextView msg = StudioComponents.text(activity, ChessI18n.t(
            "Hãy nhập địa chỉ IP và mã Token của sf-bridge tại Thêm nữa → Chess X0R → Phân tích ván đấu trên máy tính (LAN), rồi chọn lại.",
            "Set your computer's address and the token sf-bridge shows in More → Chess X0R → Game Review on Your Computer, then pick it again."
        ), 14f, t.textSecondary, false);
        msg.setPadding(0, 0, 0, StudioComponents.dp(activity, 14));
        body.addView(msg);
        Dialog[] holder = new Dialog[1];
        body.addView(StudioComponents.primaryButton(activity, t, ChessI18n.t("Đã hiểu", "OK"), v -> {
            if (holder[0] != null) holder[0].dismiss();
        }));
        holder[0] = StudioComponents.createBottomSheet(activity, t,
            ChessI18n.t("Stockfish trên Máy tính (LAN)", "Stockfish on Your Computer"), null, body);
        if (holder[0] != null) holder[0].show();
    }

    private static void lichess(Activity activity, Method method, Object first, Object second, Object third) {
        if (GameReview.LICHESS_SERVERS.equals(GameReview.lichessMethod())) {
            review(GameReview.Mode.LICHESS, method, first, second, third);
            return;
        }
        String pgn = pgn(isReview(second) ? second : third);
        if (pgn == null) {
            Utils.toast(ChessI18n.t("Không đọc được biên bản ván này", "Couldn't read this game"));
            return;
        }
        LichessActivity.open(activity, pgn);
    }

    private static String pgn(Object direction) {
        Object config = fieldOfType(direction, "com.chess.entities.ComputerAnalysisConfiguration");
        if (config == null) return null;
        Object withClock = field(config, "pgnWithClock");
        if (withClock instanceof String && !((String) withClock).trim().isEmpty()) return (String) withClock;
        Object plain = field(config, "pgn");
        return plain instanceof String && !((String) plain).trim().isEmpty() ? (String) plain : null;
    }

    private static Object fieldOfType(Object owner, String typeName) {
        if (owner == null) return null;
        for (Class<?> type = owner.getClass(); type != null; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (!field.getType().getName().equals(typeName)) continue;
                try {
                    field.setAccessible(true);
                    return field.get(owner);
                } catch (Throwable ignored) {
                    return null;
                }
            }
        }
        return null;
    }

    private static Object field(Object owner, String name) {
        if (owner == null) return null;
        for (Class<?> type = owner.getClass(); type != null; type = type.getSuperclass()) {
            try {
                Field field = type.getDeclaredField(name);
                field.setAccessible(true);
                return field.get(owner);
            } catch (NoSuchFieldException ignored) {
            } catch (Throwable ignored) {
                return null;
            }
        }
        return null;
    }

    private static boolean isReview(Object value) {
        return value != null && value.getClass().getName().toLowerCase(java.util.Locale.ROOT).contains("gamereview");
    }

    private static Method callerMethod(StackTraceElement caller, Object first, Object second, Object third) {
        try {
            Class<?> owner = Class.forName(caller.getClassName());
            for (Method method : owner.getDeclaredMethods()) {
                if (!method.getName().equals(caller.getMethodName())) continue;
                int expected = Modifier.isStatic(method.getModifiers()) ? 2 : 2;
                if (method.getParameterTypes().length == expected) {
                    method.setAccessible(true);
                    return method;
                }
            }
        } catch (Throwable ignored) {}
        return null;
    }

    private static void replay(Method method, Object first, Object second, Object third) {
        replaying = true;
        try {
            if (Modifier.isStatic(method.getModifiers())) {
                method.invoke(null, first, second);
            } else {
                method.invoke(first, second, third);
            }
        } catch (Throwable t) {
            Utils.logError("Replay review navigation failed", t);
        } finally {
            replaying = false;
        }
    }
}
