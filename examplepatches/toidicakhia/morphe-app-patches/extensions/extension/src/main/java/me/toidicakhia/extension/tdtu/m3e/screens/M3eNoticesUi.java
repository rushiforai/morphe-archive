package me.toidicakhia.extension.tdtu.m3e.screens;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.RippleDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import me.toidicakhia.extension.tdtu.TdtuTodayScheduleEngine;
import me.toidicakhia.extension.tdtu.m3e.M3eColorScheme;
import me.toidicakhia.extension.tdtu.m3e.M3eComponents;
import me.toidicakhia.extension.tdtu.m3e.M3eIcons;
import me.toidicakhia.extension.tdtu.m3e.M3eMotion;
import me.toidicakhia.extension.tdtu.m3e.M3eShapes;
import me.toidicakhia.extension.tdtu.m3e.M3eTypography;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eStrings;

/** View and text helpers for the notices screen. */
final class M3eNoticesUi {
    private final M3eNoticesScreen self;

    M3eNoticesUi(M3eNoticesScreen self) {
        this.self = self;
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    FrameLayout buildIconButton(M3eIcons.Icon icon, String contentDesc, View.OnClickListener onClick) {
        return M3eScreenKit.buildIconButton(self.ctx, self.scheme, icon, contentDesc, onClick);
    }

    View buildSearchEmptyCard() {
        boolean land = M3eComponents.isCompactLandscape(self.ctx);
        LinearLayout card = M3eComponents.col(self.ctx);
        card.setGravity(Gravity.CENTER_HORIZONTAL);
        card.setPadding(
                M3eComponents.dp(self.ctx, land ? 18 : 24), M3eComponents.dp(self.ctx, land ? 14 : 32),
                M3eComponents.dp(self.ctx, land ? 18 : 24), M3eComponents.dp(self.ctx, land ? 14 : 32)
        );
        card.setBackground(M3eShapes.roundedRect(self.ctx, self.scheme.surfaceContainerLow, land ? 20f : 24f));
        TextView msg = M3eTypography.text(self.ctx, TdtuM3eStrings.get("search_no_results"),
                M3eTypography.Role.BODY_MEDIUM, self.scheme.onSurfaceVariant);
        msg.setGravity(Gravity.CENTER);
        card.addView(msg, M3eComponents.matchWrap());
        TextView clearBtn = M3eTypography.text(self.ctx, TdtuM3eStrings.get("cd_clear_search"),
                M3eTypography.Role.LABEL_LARGE, self.scheme.onSecondaryContainer);
        clearBtn.setGravity(Gravity.CENTER);
        clearBtn.setMinimumHeight(M3eComponents.dp(self.ctx, 48));
        clearBtn.setPadding(
                M3eComponents.dp(self.ctx, 20), M3eComponents.dp(self.ctx, 10),
                M3eComponents.dp(self.ctx, 20), M3eComponents.dp(self.ctx, 10)
        );
        clearBtn.setBackground(new RippleDrawable(
                ColorStateList.valueOf(M3eColorScheme.withAlpha(self.scheme.onSecondaryContainer, 30)),
                M3eShapes.pill(self.scheme.secondaryContainer),
                M3eShapes.pill(Color.WHITE)
        ));
        clearBtn.setClickable(true);
        clearBtn.setFocusable(true);
        M3eMotion.attachSpringPress(clearBtn, 0.94f);
        clearBtn.setOnClickListener(v -> {
            self.searchQuery = "";
            if (self.searchBar != null) {
                self.searchBar.setQuery("");
            }
            self.listView.renderList();
        });
        card.addView(clearBtn, M3eComponents.marginLp(M3eNoticesScreen.WRAP, M3eNoticesScreen.WRAP, 0, M3eComponents.dp(self.ctx, land ? 10 : 16), 0, 0));
        return card;
    }

    View buildSmallPill(String text, int fill, int fg, boolean tabular) {
        return M3eScreenKit.buildSmallPill(self.ctx, null, text, fill, fg, tabular);
    }

    View buildLoadingCard() {
        return M3eScreenKit.buildLoadingCard(self.ctx, self.scheme);
    }

    View buildEmptyCard(String message) {
        if (M3eComponents.isCompactLandscape(self.ctx)) {
            LinearLayout card = M3eComponents.hRow(self.ctx);
            card.setGravity(Gravity.CENTER_VERTICAL);
            int padV = M3eComponents.dp(self.ctx, 12);
            int padH = M3eComponents.dp(self.ctx, 16);
            card.setPadding(padH, padV, padH, padV);
            card.setBackground(M3eShapes.roundedRect(self.ctx, self.scheme.surfaceContainerLow, 20f));
            M3eShapes.ExpressiveShapeView badge = new M3eShapes.ExpressiveShapeView(
                    self.ctx, M3eShapes.ShapeType.ARCH, self.scheme.secondaryContainer);
            badge.setIcon(M3eIcons.get(self.ctx, M3eIcons.Icon.EMPTY, 20f, self.scheme.onSecondaryContainer), 0.48f);
            int sz = M3eComponents.dp(self.ctx, 44);
            card.addView(badge, M3eComponents.marginLp(sz, sz, 0, 0, M3eComponents.dp(self.ctx, 12), 0));
            TextView tv = M3eTypography.text(self.ctx, message, M3eTypography.Role.TITLE_SMALL, self.scheme.onSurfaceVariant);
            card.addView(tv, new LinearLayout.LayoutParams(0, M3eNoticesScreen.WRAP, 1f));
            return card;
        }
        return M3eScreenKit.buildEmptyCard(self.ctx, self.scheme, message);
    }

    View buildErrorCard(String errMsg, View.OnClickListener onRetry) {
        return M3eScreenKit.buildErrorCard(self.ctx, self.scheme, errMsg, onRetry);
    }

    View buildGuestCard() {
        return M3eScreenKit.buildGuestCard(self.ctx, self.scheme, M3eIcons.Icon.BELL, v -> {
            if (self.host != null) {
                self.host.openLogin();
            }
        });
    }

    static boolean matches(String text, String normalizedQuery) {
        return TdtuTodayScheduleEngine.normalizeVietnamese(text).contains(normalizedQuery);
    }
}
