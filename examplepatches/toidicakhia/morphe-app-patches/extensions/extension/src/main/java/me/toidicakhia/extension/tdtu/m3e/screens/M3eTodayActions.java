package me.toidicakhia.extension.tdtu.m3e.screens;

import android.app.Activity;
import android.app.Dialog;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.RippleDrawable;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.List;
import me.toidicakhia.extension.tdtu.TdtuPreferences;
import me.toidicakhia.extension.tdtu.TdtuRuntimeConfig;
import me.toidicakhia.extension.tdtu.m3e.M3eColorScheme;
import me.toidicakhia.extension.tdtu.m3e.M3eComponents;
import me.toidicakhia.extension.tdtu.m3e.M3eIcons;
import me.toidicakhia.extension.tdtu.m3e.M3eMotion;
import me.toidicakhia.extension.tdtu.m3e.M3eShapes;
import me.toidicakhia.extension.tdtu.m3e.M3eTypography;
import me.toidicakhia.extension.tdtu.m3e.TdtuM3eHost;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eSession;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eStrings;

/** Horizontal expressive action rail. */
final class M3eTodayActions {
    private final M3eTodayScreen self;

    M3eTodayActions(M3eTodayScreen self) {
        this.self = self;
    }

    // -------------------------------------------------------------------------
    // Sculpted Expressive Action Rail (Horizontal — NO uniform 3x2 box grid!)
    // -------------------------------------------------------------------------

    private static final class QuickAccessSpec {
        final String id;
        final M3eShapes.ShapeType shape;
        final M3eIcons.Icon icon;
        final String label;
        final int fill;
        final int fg;
        final View.OnClickListener onClick;

        QuickAccessSpec(
                String id,
                M3eShapes.ShapeType shape,
                M3eIcons.Icon icon,
                String label,
                int fill,
                int fg,
                View.OnClickListener onClick
        ) {
            this.id = id;
            this.shape = shape;
            this.icon = icon;
            this.label = label;
            this.fill = fill;
            this.fg = fg;
            this.onClick = onClick;
        }
    }

    private QuickAccessSpec resolveQuickAccessSpec(String id) {
        boolean vi = TdtuM3eStrings.isVietnamese();
        if ("id_pass".equals(id)) {
            return new QuickAccessSpec(id, M3eShapes.ShapeType.COOKIE_4, M3eIcons.Icon.BARCODE,
                    vi ? "Thẻ SV" : "ID Pass",
                    self.scheme.primaryContainer, self.scheme.onPrimaryContainer,
                    v -> { if (self.host != null) self.host.openStudentIdPass(); });
        } else if ("scan_qr".equals(id)) {
            return new QuickAccessSpec(id, M3eShapes.ShapeType.COOKIE_7, M3eIcons.Icon.QR,
                    vi ? "Quét QR" : "Scan QR",
                    self.scheme.tertiaryContainer, self.scheme.onTertiaryContainer,
                    v -> { if (self.host != null) self.host.openQrScanner(); });
        } else if ("tuition".equals(id)) {
            return new QuickAccessSpec(id, M3eShapes.ShapeType.ARCH, M3eIcons.Icon.WALLET,
                    TdtuM3eStrings.get("tuition_title"),
                    self.scheme.secondaryContainer, self.scheme.onSecondaryContainer,
                    v -> { if (self.host != null) self.host.openTuition(); });
        } else if ("drl".equals(id)) {
            return new QuickAccessSpec(id, M3eShapes.ShapeType.GEM, M3eIcons.Icon.TROPHY,
                    vi ? "Điểm RL" : "DRL",
                    self.scheme.tertiaryContainer, self.scheme.onTertiaryContainer,
                    v -> { if (self.host != null) self.host.openDrl(); });
        } else if ("exams".equals(id)) {
            return new QuickAccessSpec(id, M3eShapes.ShapeType.SUNNY, M3eIcons.Icon.EXAM,
                    TdtuM3eStrings.get("nav_exams"),
                    self.scheme.primaryContainer, self.scheme.onPrimaryContainer,
                    v -> { if (self.host != null) self.host.scheduleSubView(2); });
        } else if ("schedule_grid".equals(id)) {
            return new QuickAccessSpec(id, M3eShapes.ShapeType.COOKIE_9, M3eIcons.Icon.GRID,
                    TdtuM3eStrings.get("schedule_view_grid_plain"),
                    self.scheme.secondaryContainer, self.scheme.onSecondaryContainer,
                    v -> { if (self.host != null) self.host.scheduleSubView(1); });
        } else if ("elearning".equals(id)) {
            String title = TdtuM3eStrings.get("campus_tile_moodle");
            return new QuickAccessSpec(id, M3eShapes.ShapeType.SLANTED, M3eIcons.Icon.BOOK,
                    title,
                    self.scheme.secondaryContainer, self.scheme.onSecondaryContainer,
                    v -> { if (self.host != null) self.host.openSkillsLms(); });
        } else if ("profile".equals(id)) {
            return new QuickAccessSpec(id, M3eShapes.ShapeType.OVAL, M3eIcons.Icon.PERSON,
                    vi ? "Hồ sơ" : "Profile",
                    self.scheme.tertiaryContainer, self.scheme.onTertiaryContainer,
                    v -> { if (self.host != null) self.host.openFullProfile(); });
        } else if ("handbook".equals(id)) {
            return new QuickAccessSpec(id, M3eShapes.ShapeType.COOKIE_7, M3eIcons.Icon.DOCUMENT,
                    vi ? "Sổ tay" : "Handbook",
                    self.scheme.tertiaryContainer, self.scheme.onTertiaryContainer,
                    v -> { if (self.host != null) self.host.openHandbook(); });
        } else if ("notices".equals(id)) {
            return new QuickAccessSpec(id, M3eShapes.ShapeType.SOFT_BURST, M3eIcons.Icon.BELL,
                    TdtuM3eStrings.get("nav_notices"),
                    self.scheme.primaryContainer, self.scheme.onPrimaryContainer,
                    v -> { if (self.host != null) self.host.openNoticesTab(0); });
        } else if ("patches".equals(id)) {
            return new QuickAccessSpec(id, M3eShapes.ShapeType.SQUIRCLE, M3eIcons.Icon.TUNE,
                    vi ? "Tùy biến" : "Patches",
                    self.scheme.surfaceContainerHigh, self.scheme.onSurface,
                    v -> { if (self.host != null) self.host.openPatchesSheet(); });
        } else if ("classic".equals(id)) {
            return new QuickAccessSpec(id, M3eShapes.ShapeType.CLOVER_4, M3eIcons.Icon.CLASSIC_APP,
                    vi ? "Bản cũ" : "Classic",
                    self.scheme.surfaceContainerHigh, self.scheme.onSurface,
                    v -> { if (self.host != null) self.host.openClassicFlutter(); });
        }
        return null;
    }

    View buildQuickEditPillButton() {
        int minTouch = M3eComponents.dp(self.ctx, 48);
        FrameLayout wrap = new FrameLayout(self.ctx);
        wrap.setMinimumWidth(minTouch);
        wrap.setMinimumHeight(minTouch);
        wrap.setClickable(true);
        wrap.setFocusable(true);
        wrap.setContentDescription(TdtuM3eStrings.get("today_quick_edit_title"));

        LinearLayout pill = M3eComponents.hRow(self.ctx);
        pill.setGravity(Gravity.CENTER_VERTICAL);
        pill.setPadding(
                M3eComponents.dp(self.ctx, 12), M3eComponents.dp(self.ctx, 7),
                M3eComponents.dp(self.ctx, 14), M3eComponents.dp(self.ctx, 7)
        );
        pill.setDuplicateParentStateEnabled(true);
        pill.setBackground(new RippleDrawable(
                ColorStateList.valueOf(M3eColorScheme.withAlpha(self.scheme.onSecondaryContainer, 34)),
                M3eShapes.pill(self.scheme.secondaryContainer),
                M3eShapes.pill(Color.WHITE)
        ));

        ImageView icon = new ImageView(self.ctx);
        icon.setImageDrawable(M3eIcons.get(self.ctx, M3eIcons.Icon.TUNE, 15f, self.scheme.onSecondaryContainer));
        pill.addView(icon, M3eComponents.marginLp(
                M3eComponents.dp(self.ctx, 15), M3eComponents.dp(self.ctx, 15), 0, 0, M3eComponents.dp(self.ctx, 6), 0));

        TextView tv = M3eTypography.text(
                self.ctx, TdtuM3eStrings.get("today_quick_edit"),
                M3eTypography.Role.LABEL_MEDIUM, self.scheme.onSecondaryContainer
        );
        tv.setSingleLine(true);
        pill.addView(tv, M3eComponents.wrapWrap());

        FrameLayout.LayoutParams pillLp = new FrameLayout.LayoutParams(M3eTodayScreen.WRAP, M3eTodayScreen.WRAP);
        pillLp.gravity = Gravity.CENTER_VERTICAL | Gravity.END;
        wrap.addView(pill, pillLp);

        M3eMotion.attachSpringPress(wrap, 0.93f);
        wrap.setOnClickListener(v -> showQuickAccessEditorSheet());
        return wrap;
    }

    private void rebuildQuickAccessRail() {
        if (self.quickAccessRailContainer == null) {
            return;
        }
        self.quickAccessRailContainer.removeAllViews();
        self.quickAccessRailContainer.addView(
                buildExpressiveActionRail(TdtuM3eSession.isLoggedIn()),
                new FrameLayout.LayoutParams(M3eTodayScreen.MATCH, M3eTodayScreen.WRAP)
        );
    }

    private void persistQuickAccess(List<String> enabledIds) {
        String serialized = TdtuPreferences.serializeQuickAccessIds(enabledIds);
        TdtuPreferences.M3E_QUICK_ACCESS.set(self.ctx, serialized);
        TdtuPreferences.syncToRuntimeConfig();
        rebuildQuickAccessRail();
    }

    private void showQuickAccessEditorSheet() {
        if (self.ctx == null || (self.activeSheetDialog != null && self.activeSheetDialog.isShowing())) {
            return;
        }
        if (self.ctx instanceof Activity) {
            Activity act = (Activity) self.ctx;
            if (act.isFinishing() || act.isDestroyed()) {
                return;
            }
        }

        final Dialog dialog = new Dialog(self.ctx, android.R.style.Theme_DeviceDefault_NoActionBar);
        self.activeSheetDialog = dialog;
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCanceledOnTouchOutside(true);

        LinearLayout root = M3eComponents.col(self.ctx);
        root.setBackground(M3eShapes.asymmetricRect(self.ctx, self.scheme.surfaceContainerLow, 28f, 28f, 0f, 0f));
        int hPad = M3eComponents.dp(self.ctx, 14);
        root.setPadding(hPad, M3eComponents.dp(self.ctx, 10), hPad, M3eComponents.dp(self.ctx, 18));
        root.addView(M3eComponents.createDragHandle(self.ctx, self.scheme));

        TextView titleView = M3eTypography.text(
                self.ctx, TdtuM3eStrings.get("today_quick_edit_title"),
                M3eTypography.Role.TITLE_LARGE, self.scheme.onSurface
        );
        titleView.setPadding(M3eComponents.dp(self.ctx, 6), M3eComponents.dp(self.ctx, 10), M3eComponents.dp(self.ctx, 6), 0);
        root.addView(titleView, M3eComponents.matchWrap());

        TextView hintView = M3eTypography.text(
                self.ctx, TdtuM3eStrings.get("today_quick_edit_hint"),
                M3eTypography.Role.BODY_SMALL, self.scheme.onSurfaceVariant
        );
        hintView.setPadding(M3eComponents.dp(self.ctx, 6), M3eComponents.dp(self.ctx, 4), M3eComponents.dp(self.ctx, 6), M3eComponents.dp(self.ctx, 12));
        root.addView(hintView, M3eComponents.matchWrap());

        final float scrollFraction = M3eComponents.isCompactLandscape(self.ctx) ? 0.42f : 0.52f;
        final M3eComponents.MaxHeightScrollView scroll = new M3eComponents.MaxHeightScrollView(self.ctx, scrollFraction);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setVerticalFadingEdgeEnabled(true);
        scroll.setFadingEdgeLength(M3eComponents.dp(self.ctx, 24));
        final LinearLayout listHost = M3eComponents.col(self.ctx);
        scroll.addView(listHost, M3eComponents.matchWrap());
        root.addView(scroll, new LinearLayout.LayoutParams(M3eTodayScreen.MATCH, 0, 1f));

        final List<String> enabledIds = new ArrayList<>(
                TdtuPreferences.parseQuickAccessIds(TdtuRuntimeConfig.m3eQuickAccess));
        final Runnable[] rebuildRef = new Runnable[1];
        final Runnable[] pendingRebuildRef = new Runnable[1];
        final Runnable scheduleSheetRebuild = () -> {
            if (pendingRebuildRef[0] != null) {
                listHost.removeCallbacks(pendingRebuildRef[0]);
            }
            if (!M3eMotion.areAnimationsEnabled()) {
                if (rebuildRef[0] != null) {
                    rebuildRef[0].run();
                }
                return;
            }
            pendingRebuildRef[0] = () -> {
                pendingRebuildRef[0] = null;
                if (dialog.isShowing() && rebuildRef[0] != null) {
                    rebuildRef[0].run();
                }
            };
            listHost.postDelayed(pendingRebuildRef[0], 190L);
        };

        rebuildRef[0] = () -> {
            if (pendingRebuildRef[0] != null) {
                listHost.removeCallbacks(pendingRebuildRef[0]);
                pendingRebuildRef[0] = null;
            }
            final int savedScrollY = scroll.getScrollY();
            listHost.removeAllViews();

            List<String> orderedIds = new ArrayList<>(enabledIds);
            for (String catalogId : TdtuPreferences.QUICK_ACCESS_CATALOG) {
                if (!orderedIds.contains(catalogId)) {
                    orderedIds.add(catalogId);
                }
            }

            M3eComponents.SegmentedListContainer list = new M3eComponents.SegmentedListContainer(self.ctx, self.scheme);
            final int touchSz = M3eComponents.dp(self.ctx, 48);
            final int shapeSz = M3eComponents.dp(self.ctx, 36);

            for (int i = 0; i < orderedIds.size(); i++) {
                final String id = orderedIds.get(i);
                final QuickAccessSpec spec = resolveQuickAccessSpec(id);
                if (spec == null) {
                    continue;
                }
                final int enabledIdx = enabledIds.indexOf(id);
                final boolean isEnabled = enabledIdx >= 0;

                LinearLayout row = M3eComponents.hRow(self.ctx);
                row.setGravity(Gravity.CENTER_VERTICAL);
                row.setMinimumHeight(M3eComponents.dp(self.ctx, 56));
                row.setPadding(
                        M3eComponents.dp(self.ctx, 12), M3eComponents.dp(self.ctx, 6),
                        M3eComponents.dp(self.ctx, 8), M3eComponents.dp(self.ctx, 6)
                );

                M3eShapes.ExpressiveShapeView shapeIcon = new M3eShapes.ExpressiveShapeView(
                        self.ctx, spec.shape, isEnabled ? spec.fill : self.scheme.surfaceContainerHighest);
                shapeIcon.setIcon(M3eIcons.get(
                        self.ctx, spec.icon, 16f, isEnabled ? spec.fg : self.scheme.onSurfaceVariant), 0.46f);
                shapeIcon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
                row.addView(shapeIcon, M3eComponents.marginLp(
                        shapeSz, shapeSz, 0, 0, M3eComponents.dp(self.ctx, 10), 0));

                TextView labelTv = M3eTypography.text(
                        self.ctx, spec.label, M3eTypography.Role.TITLE_SMALL,
                        isEnabled ? self.scheme.onSurface : self.scheme.onSurfaceVariant
                );
                labelTv.setMaxLines(2);
                labelTv.setEllipsize(TextUtils.TruncateAt.END);
                row.addView(labelTv, new LinearLayout.LayoutParams(0, M3eTodayScreen.WRAP, 1f));

                if (isEnabled) {
                    boolean canMoveUp = enabledIdx > 0;
                    boolean canMoveDown = enabledIdx < enabledIds.size() - 1;

                    FrameLayout upBtn = buildReorderButton(
                            touchSz, true, canMoveUp,
                            v -> {
                                int cur = enabledIds.indexOf(id);
                                if (cur > 0) {
                                    String prev = enabledIds.get(cur - 1);
                                    enabledIds.set(cur - 1, id);
                                    enabledIds.set(cur, prev);
                                    persistQuickAccess(enabledIds);
                                    rebuildRef[0].run();
                                }
                            }
                    );
                    row.addView(upBtn, new LinearLayout.LayoutParams(touchSz, touchSz));

                    FrameLayout downBtn = buildReorderButton(
                            touchSz, false, canMoveDown,
                            v -> {
                                int cur = enabledIds.indexOf(id);
                                if (cur >= 0 && cur < enabledIds.size() - 1) {
                                    String next = enabledIds.get(cur + 1);
                                    enabledIds.set(cur + 1, id);
                                    enabledIds.set(cur, next);
                                    persistQuickAccess(enabledIds);
                                    rebuildRef[0].run();
                                }
                            }
                    );
                    row.addView(downBtn, new LinearLayout.LayoutParams(touchSz, touchSz));
                }

                M3eComponents.ExpressiveSwitch sw = new M3eComponents.ExpressiveSwitch(self.ctx, self.scheme);
                sw.setChecked(isEnabled, false);
                sw.setContentDescription(spec.label);
                sw.setOnCheckedChangeListener((toggle, checked) -> {
                    if (!checked) {
                        if (enabledIds.size() <= 1 && enabledIds.contains(id)) {
                            toggle.setChecked(true, true);
                            if (self.host != null) {
                                self.host.showToast(TdtuM3eStrings.get("today_quick_min_one"));
                            }
                            return;
                        }
                        enabledIds.remove(id);
                    } else if (!enabledIds.contains(id)) {
                        enabledIds.add(id);
                    }
                    persistQuickAccess(enabledIds);
                    scheduleSheetRebuild.run();
                });
                row.addView(sw, M3eComponents.marginLp(M3eTodayScreen.WRAP, M3eTodayScreen.WRAP, M3eComponents.dp(self.ctx, 2), 0, 0, 0));

                list.addRow(row, null);
            }
            listHost.addView(list, M3eComponents.matchWrap());
            if (savedScrollY > 0) {
                scroll.post(() -> scroll.scrollTo(0, savedScrollY));
            }
        };

        rebuildRef[0].run();

        int footerBtnH = M3eComponents.dp(self.ctx, 48);
        int footerPadH = M3eComponents.dp(self.ctx, 16);
        LinearLayout footer = M3eComponents.hRow(self.ctx);
        footer.setGravity(Gravity.CENTER_VERTICAL);
        TextView resetBtn = M3eScreenKit.createPillButton(
                self.ctx, TdtuM3eStrings.get("today_quick_reset"),
                self.scheme.secondaryContainer, self.scheme.onSecondaryContainer,
                v -> {
                    enabledIds.clear();
                    enabledIds.addAll(TdtuPreferences.DEFAULT_QUICK_ACCESS_IDS);
                    persistQuickAccess(enabledIds);
                    rebuildRef[0].run();
                }
        );
        resetBtn.setSingleLine(true);
        resetBtn.setPadding(footerPadH, 0, footerPadH, 0);
        resetBtn.setGravity(Gravity.CENTER);
        footer.addView(resetBtn, new LinearLayout.LayoutParams(0, footerBtnH, 1f));
        footer.addView(M3eComponents.hSpacer(self.ctx, 10));
        TextView doneBtn = M3eScreenKit.createPillButton(
                self.ctx, TdtuM3eStrings.get("today_quick_done"),
                self.scheme.primary, self.scheme.onPrimary,
                v -> dialog.dismiss()
        );
        doneBtn.setSingleLine(true);
        doneBtn.setPadding(footerPadH, 0, footerPadH, 0);
        doneBtn.setGravity(Gravity.CENTER);
        footer.addView(doneBtn, new LinearLayout.LayoutParams(0, footerBtnH, 1f));
        root.addView(footer, M3eComponents.marginLp(M3eTodayScreen.MATCH, footerBtnH, 0, M3eComponents.dp(self.ctx, 14), 0, 0));

        dialog.setOnDismissListener(d -> {
            if (self.activeSheetDialog == dialog) {
                self.activeSheetDialog = null;
            }
            if (pendingRebuildRef[0] != null) {
                listHost.removeCallbacks(pendingRebuildRef[0]);
                pendingRebuildRef[0] = null;
            }
        });

        dialog.setContentView(root);
        M3eComponents.configureSheetWindow(
                dialog, self.ctx, root, M3eComponents.dp(self.ctx, 18), self.scheme.scrim, !self.scheme.isDark);
        if (self.ctx instanceof Activity) {
            TdtuM3eHost.trackDialog((Activity) self.ctx, dialog);
        }
        dialog.show();
    }

    private FrameLayout buildReorderButton(
            int touchSz,
            boolean moveUp,
            boolean enabled,
            View.OnClickListener onClick
    ) {
        FrameLayout btn = new FrameLayout(self.ctx);
        btn.setMinimumWidth(touchSz);
        btn.setMinimumHeight(touchSz);
        btn.setEnabled(enabled);
        btn.setClickable(enabled);
        btn.setFocusable(enabled);
        btn.setAlpha(enabled ? 1f : 0.32f);
        if (enabled) {
            btn.setBackground(new RippleDrawable(
                    ColorStateList.valueOf(M3eColorScheme.withAlpha(self.scheme.onSurface, 28)),
                    null,
                    M3eShapes.pill(Color.WHITE)
            ));
            btn.setOnClickListener(onClick);
            M3eMotion.attachSpringPress(btn, 0.88f);
        }
        btn.setContentDescription(TdtuM3eStrings.isVietnamese()
                ? (moveUp ? "Di chuyển lên" : "Di chuyển xuống")
                : (moveUp ? "Move up" : "Move down"));
        ImageView iv = new ImageView(self.ctx);
        iv.setImageDrawable(M3eIcons.get(self.ctx, M3eIcons.Icon.CHEVRON_DOWN, 18f, self.scheme.onSurface));
        if (moveUp) {
            iv.setRotation(180f);
        }
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                M3eComponents.dp(self.ctx, 18), M3eComponents.dp(self.ctx, 18));
        lp.gravity = Gravity.CENTER;
        btn.addView(iv, lp);
        return btn;
    }

    View buildExpressiveActionRail(boolean loggedIn) {
        HorizontalScrollView hsv = new HorizontalScrollView(self.ctx);
        hsv.setHorizontalScrollBarEnabled(false);
        hsv.setClipToPadding(false);

        LinearLayout row = M3eComponents.hRow(self.ctx);
        row.setGravity(Gravity.TOP);
        row.setPadding(M3eComponents.dp(self.ctx, 2), M3eComponents.dp(self.ctx, 2), M3eComponents.dp(self.ctx, 2), M3eComponents.dp(self.ctx, 4));

        if (loggedIn) {
            List<String> enabledIds = TdtuPreferences.parseQuickAccessIds(TdtuRuntimeConfig.m3eQuickAccess);
            View.OnLongClickListener openEditor = v -> {
                showQuickAccessEditorSheet();
                return true;
            };
            for (String id : enabledIds) {
                QuickAccessSpec spec = resolveQuickAccessSpec(id);
                if (spec != null) {
                    addRailItem(row, spec.shape, spec.icon, spec.label,
                            spec.fill, spec.fg, spec.onClick, openEditor);
                }
            }
        } else {
            addRailItem(row, M3eShapes.ShapeType.SUNNY, M3eIcons.Icon.DOCUMENT,
                    TdtuM3eStrings.isVietnamese() ? "Sổ tay" : "Handbook",
                    self.scheme.secondaryContainer, self.scheme.onSecondaryContainer,
                    v -> { if (self.host != null) self.host.openHandbook(); },
                    null);
            addRailItem(row, M3eShapes.ShapeType.CLOVER_4, M3eIcons.Icon.CLASSIC_APP,
                    TdtuM3eStrings.isVietnamese() ? "Bản cũ" : "Classic",
                    self.scheme.tertiaryContainer, self.scheme.onTertiaryContainer,
                    v -> { if (self.host != null) self.host.openClassicFlutter(); },
                    null);
        }

        hsv.addView(row, new ViewGroup.LayoutParams(M3eTodayScreen.WRAP, M3eTodayScreen.WRAP));
        return hsv;
    }

    private void addRailItem(
            LinearLayout parent,
            M3eShapes.ShapeType shape,
            M3eIcons.Icon icon,
            String label,
            int fill,
            int fg,
            View.OnClickListener onClick,
            View.OnLongClickListener onLongClick
    ) {
        int tileWidth = M3eComponents.dp(self.ctx, 82);
        LinearLayout item = M3eComponents.col(self.ctx);
        item.setGravity(Gravity.CENTER_HORIZONTAL);
        item.setMinimumWidth(M3eComponents.dp(self.ctx, 74));
        item.setPadding(M3eComponents.dp(self.ctx, 4), M3eComponents.dp(self.ctx, 4), M3eComponents.dp(self.ctx, 4), M3eComponents.dp(self.ctx, 4));
        item.setClickable(true);
        item.setFocusable(true);
        M3eMotion.attachSpringPress(item, 0.90f);
        item.setOnClickListener(onClick);
        if (onLongClick != null) {
            item.setOnLongClickListener(onLongClick);
        }

        int size = M3eComponents.dp(self.ctx, 60);
        M3eShapes.ExpressiveShapeView sv = new M3eShapes.ExpressiveShapeView(self.ctx, shape, fill);
        sv.setIcon(M3eIcons.get(self.ctx, icon, 24f, fg), 0.44f);
        item.addView(sv, new LinearLayout.LayoutParams(size, size));

        TextView tv = M3eTypography.text(self.ctx, label, M3eTypography.Role.LABEL_MEDIUM, self.scheme.onSurface);
        tv.setGravity(Gravity.CENTER);
        tv.setMaxLines(2);
        tv.setEllipsize(TextUtils.TruncateAt.END);
        item.addView(tv, M3eComponents.marginLp(
                M3eComponents.dp(self.ctx, 74), M3eTodayScreen.WRAP, 0, M3eComponents.dp(self.ctx, 7), 0, 0));

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(tileWidth, M3eTodayScreen.WRAP);
        lp.rightMargin = M3eComponents.dp(self.ctx, 8);
        parent.addView(item, lp);
    }
}
