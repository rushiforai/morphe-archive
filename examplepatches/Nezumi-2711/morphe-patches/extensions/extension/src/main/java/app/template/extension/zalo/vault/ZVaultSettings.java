package app.template.extension.zalo.vault;

import android.app.Dialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.text.InputType;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.format.DateUtils;
import android.text.style.ForegroundColorSpan;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.ui.ZaloUi;

/**
 * The "Chat File Keeper" section (ZVault in code) of Nezumi's Settings: on/off, server, passphrase, network and size rules,
 * per-conversation settings, a status line, and (developer mode, toggled by tapping the status line 7 times)
 * the testing tools.
 */
public final class ZVaultSettings {
    private ZVaultSettings() { }

    private static final String TAG = "ZVaultSettings";
    private static final int ERROR_COLOR = 0xFFE5484D;

    public static void addRows(LinearLayout list, Context context, boolean dark, boolean vi) {
        try {
            build(list, context, dark, vi);
        } catch (RuntimeException | LinkageError failure) {
            NezumiLog.e(Patch.CHAT_FILE_KEEPER, TAG, "settings section failed", failure);
        }
    }

    private static void build(LinearLayout list, Context context, boolean dark, boolean vi) {
        SharedPreferences prefs = VaultConfig.prefs(context);
        // Rows the intro's "Set up now" opens: server first, then the passphrase.
        View[] setupRows = new View[2];
        ZaloUi.addGroup(list, context, VaultNotifier.FEATURE_NAME, dark, "info_circle",
            (vi ? "Giới thiệu tính năng: " : "About this feature: ") + VaultNotifier.FEATURE_NAME,
            () -> introDialog(context, dark, vi, setupRows));

        LinearLayout group = ZaloUi.linkedRows(list, context, dark);
        View[] children = new View[8];
        String enabledLabel = vi ? "Sao lưu ảnh, video, tệp trong chat" : "Back up chat media";
        View enabled = ZaloUi.toggleRow(group, context, enabledLabel, "cloud_upload",
            prefs.getBoolean(VaultConfig.ENABLED, false), dark, (button, checked) -> {
                prefs.edit().putBoolean(VaultConfig.ENABLED, checked).apply();
                VaultServices.invalidate();
                for (View child : children) {
                    if (child != null) ZaloUi.setChildRowVisible(list, child, checked, true);
                }
                if (checked) VaultWorker.kick(5_000);
            });
        note(enabled, enabledLabel, vi ? "Mã hóa đầu cuối, lưu trên máy chủ S3 của bạn"
            : "End-to-end encrypted, stored on your own S3 server", dark);

        // Server.
        String serverLabel = vi ? "Máy chủ" : "Server";
        View server = ZaloUi.row(context, serverLabel, ZaloUi.zdsIcon(context, "setting", dark), true, dark, null);
        Runnable serverNote = () -> note(server, serverLabel, VaultConfig.hasCredentials(context)
            ? hostOf(VaultConfig.endpoint(context)) + " · " + VaultConfig.bucket(context)
            : (vi ? "Chưa thiết lập" : "Not set up"), dark, !VaultConfig.hasCredentials(context));
        serverNote.run();
        group.addView(server);
        children[0] = server;

        // Passphrase.
        String passLabel = vi ? "Mật khẩu kho" : "Vault passphrase";
        View pass = ZaloUi.row(context, passLabel, ZaloUi.zdsIcon(context, "lock", dark), true, dark, null);
        Runnable passNote = () -> {
            boolean ready = VaultConfig.vaultKey(context) != null;
            note(pass, passLabel, ready ? (vi ? "Đã thiết lập" : "Set up")
                : (vi ? "Chưa thiết lập — cần để bắt đầu sao lưu" : "Not set — needed before backups start"),
                dark, !ready);
        };
        passNote.run();
        group.addView(pass);
        children[1] = pass;

        setupRows[0] = server;
        setupRows[1] = pass;
        server.setOnClickListener(view -> serverDialog(context, dark, vi, () -> {
            serverNote.run();
            passNote.run();
        }));
        pass.setOnClickListener(view -> {
            if (!VaultConfig.hasCredentials(context)) {
                Toast.makeText(context, vi ? "Hãy nhập thông tin máy chủ trước" : "Set up the server first",
                    Toast.LENGTH_SHORT).show();
                return;
            }
            passphraseDialog(context, dark, vi, passNote);
        });

        String wifiLabel = vi ? "Chỉ sao lưu qua Wi-Fi" : "Wi-Fi only";
        children[2] = ZaloUi.toggleRow(group, context, wifiLabel, "wifi", VaultConfig.wifiOnly(context), dark,
            (button, checked) -> prefs.edit().putBoolean(VaultConfig.WIFI_ONLY, checked).apply());
        note(children[2], wifiLabel, vi ? "Dùng 4G nếu chờ quá 3 ngày (2 ngày với tệp ≥ 100 MB)"
            : "Uses mobile data after waiting 3 days (2 days for files of 100 MB or more)", dark);

        children[3] = numberRow(group, context, dark, vi, vi ? "Kích thước tệp tối đa" : "Max file size", "file",
            VaultConfig.MAX_FILE_MB, VaultConfig.DEFAULT_MAX_FILE_MB, " MB", 1, 2048);
        children[4] = numberRow(group, context, dark, vi, vi ? "Giới hạn thành viên nhóm" : "Group size limit", "group",
            VaultConfig.GROUP_LIMIT, VaultConfig.DEFAULT_GROUP_LIMIT, vi ? " thành viên" : " members", 2, 100000);

        String perChatLabel = vi ? "Tuỳ chỉnh theo hội thoại" : "Per-conversation settings";
        View perChat = ZaloUi.row(context, perChatLabel, ZaloUi.zdsIcon(context, "hide", dark), true, dark, null);
        Runnable perChatNote = () -> refreshOverridesNote(context, perChat, perChatLabel, dark, vi);
        perChatNote.run();
        perChat.setOnClickListener(view -> conversationsDialog(context, dark, vi, perChatNote));
        group.addView(perChat);
        children[5] = perChat;

        // Status line; 7 taps toggle developer mode.
        String statusLabel = vi ? "Trạng thái" : "Status";
        View status = ZaloUi.row(context, statusLabel, ZaloUi.zdsIcon(context, "info_circle", dark), false, dark, null);
        Runnable statusNote = () -> refreshStatus(context, status, statusLabel, dark, vi);
        statusNote.run();
        group.addView(status);
        children[6] = status;

        LinearLayout devGroup = new LinearLayout(context);
        devGroup.setOrientation(LinearLayout.VERTICAL);
        devGroup.setTag("dev");
        group.addView(devGroup);
        buildDevRows(devGroup, context, dark, vi);
        devGroup.setVisibility(VaultConfig.devMode(context) && VaultConfig.enabled(context) ? View.VISIBLE : View.GONE);

        int[] taps = { 0 };
        long[] firstTap = { 0 };
        status.setOnClickListener(view -> {
            long now = System.currentTimeMillis();
            if (now - firstTap[0] > 3000) {
                firstTap[0] = now;
                taps[0] = 0;
            }
            statusNote.run();
            if (++taps[0] < 7) return;
            taps[0] = 0;
            boolean dev = !VaultConfig.devMode(context);
            prefs.edit().putBoolean(VaultConfig.DEV_MODE, dev).apply();
            devGroup.setVisibility(dev ? View.VISIBLE : View.GONE);
            ZaloUi.trimGroupDividers(list);
            Toast.makeText(context, dev ? (vi ? "Đã bật chế độ nhà phát triển " + VaultNotifier.FEATURE_NAME : VaultNotifier.FEATURE_NAME + " developer mode on")
                : (vi ? "Đã tắt chế độ nhà phát triển " + VaultNotifier.FEATURE_NAME : VaultNotifier.FEATURE_NAME + " developer mode off"), Toast.LENGTH_SHORT).show();
        });

        boolean on = prefs.getBoolean(VaultConfig.ENABLED, false);
        for (View child : children) {
            if (child != null) child.setVisibility(on ? View.VISIBLE : View.GONE);
        }
    }

    private static void buildDevRows(LinearLayout group, Context context, boolean dark, boolean vi) {
        SharedPreferences prefs = VaultConfig.prefs(context);
        String simulateLabel = vi ? "Giả lập hết hạn sau N phút" : "Simulate rolled after N minutes";
        View simulate = ZaloUi.row(context, simulateLabel, ZaloUi.zdsIcon(context, "setting", dark), true, dark, null);
        Runnable simulateNote = () -> {
            int minutes = prefs.getInt(VaultConfig.SIMULATE_ROLLED_MINUTES, 0);
            note(simulate, simulateLabel, minutes <= 0 ? (vi ? "Tắt" : "Off")
                : (vi ? "Tệp cũ hơn " + minutes + " phút được coi là đã hết hạn"
                    : "Media older than " + minutes + " min counts as rolled"), dark);
        };
        simulateNote.run();
        simulate.setOnClickListener(view -> formDialog(context, dark, simulateLabel,
            vi ? "0 để tắt. Chỉ ảnh hưởng việc khôi phục, không đổi dữ liệu của Zalo."
                : "0 turns it off. Only affects restores; Zalo's data is not changed.",
            new String[] { vi ? "Phút" : "Minutes" },
            new String[] { Integer.toString(prefs.getInt(VaultConfig.SIMULATE_ROLLED_MINUTES, 0)) },
            new int[] { InputType.TYPE_CLASS_NUMBER }, vi, values -> {
                Integer minutes = parseInt(values[0], 0, 100000);
                if (minutes == null) return vi ? "Số không hợp lệ" : "Invalid number";
                prefs.edit().putInt(VaultConfig.SIMULATE_ROLLED_MINUTES, minutes).apply();
                simulateNote.run();
                return null;
            }));
        group.addView(simulate);

        String deleteLabel = vi ? "Xóa bản cục bộ của tệp đã sao lưu" : "Delete local copy of backed-up media";
        View delete = ZaloUi.row(context, deleteLabel, ZaloUi.zdsIcon(context, "delete", dark), true, dark, null);
        note(delete, deleteLabel, vi ? "Để thử khôi phục từ kho" : "To test restoring from the vault", dark);
        delete.setOnClickListener(view -> deleteLocalDialog(context, dark, vi));
        group.addView(delete);
    }

    // ==================== per-conversation settings ====================

    /** "2 not backed up, 1 always backed up"; read off the main thread (the first read may migrate old settings). */
    private static void refreshOverridesNote(Context context, View row, String label, boolean dark, boolean vi) {
        VaultServices.RESTORES.execute(() -> {
            String text;
            try {
                int excluded = 0;
                int included = 0;
                for (VaultConfig.Override entry : VaultConfig.overrides(context).values()) {
                    if (VaultConfig.EXCLUDE.equals(entry.mode)) excluded++;
                    else included++;
                }
                if (excluded == 0 && included == 0) {
                    text = vi ? "Chưa có · luôn bỏ qua OA" : "None · OA chats are always skipped";
                } else {
                    StringBuilder builder = new StringBuilder();
                    if (excluded > 0) builder.append(excluded).append(vi ? " không sao lưu" : " not backed up");
                    if (included > 0) {
                        if (builder.length() > 0) builder.append(", ");
                        builder.append(included).append(vi ? " luôn sao lưu" : " always backed up");
                    }
                    text = builder.toString();
                }
            } catch (RuntimeException failure) {
                NezumiLog.swallowedOnce(Patch.CHAT_FILE_KEEPER, TAG, "conversation overrides unavailable", failure);
                text = "";
            }
            String shown = text;
            VaultServices.MAIN.post(() -> note(row, label, shown, dark));
        });
    }

    /**
     * The conversations with their own setting: name, "Not backed up" / "Always backed up" and a remove
     * action. Names show what was saved, then are refreshed from Zalo off the main thread.
     */
    private static void conversationsDialog(Context context, boolean dark, boolean vi, Runnable onChanged) {
        VaultServices.RESTORES.execute(() -> {
            List<VaultConfig.Override> entries;
            try {
                entries = new ArrayList<>(VaultConfig.overrides(context).values());
            } catch (RuntimeException failure) {
                NezumiLog.swallowedOnce(Patch.CHAT_FILE_KEEPER, TAG, "conversation overrides unavailable", failure);
                return;
            }
            VaultServices.MAIN.post(() -> showConversations(context, dark, vi, entries, onChanged));
        });
    }

    private static void showConversations(Context context, boolean dark, boolean vi, List<VaultConfig.Override> entries,
            Runnable onChanged) {
        Dialog dialog = new Dialog(context);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout box = box(context, dark);
        box.addView(heading(context, dark, vi ? "Tuỳ chỉnh theo hội thoại" : "Per-conversation settings"));
        LinearLayout items = new LinearLayout(context);
        items.setOrientation(LinearLayout.VERTICAL);
        Map<String, TextView> nameViews = new HashMap<>();
        String howTo = vi ? "Mở thông tin hội thoại → Sao lưu file bằng Chat File Keeper"
            : "Open a conversation's options → Back up media with Chat File Keeper";
        TextView empty = ZaloUi.text(context, (vi ? "Chưa có hội thoại nào có cài đặt riêng. Để bật hoặc tắt sao lưu cho "
            + "một hội thoại: " : "No conversation has its own setting yet. To turn backups on or off for one "
            + "conversation: ") + howTo + (vi ? ". OA luôn được bỏ qua." : ". OA chats are always skipped."), dark);
        empty.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        empty.setPadding(0, px(context, 10), 0, px(context, 10));
        empty.setVisibility(entries.isEmpty() ? View.VISIBLE : View.GONE);
        items.addView(empty);
        int[] remaining = { entries.size() };
        for (VaultConfig.Override entry : entries) {
            LinearLayout item = new LinearLayout(context);
            item.setOrientation(LinearLayout.HORIZONTAL);
            item.setGravity(Gravity.CENTER_VERTICAL);
            item.setPadding(0, px(context, 8), 0, px(context, 8));
            LinearLayout texts = new LinearLayout(context);
            texts.setOrientation(LinearLayout.VERTICAL);
            TextView name = ZaloUi.text(context, displayName(entry.owner, entry.name, vi), dark);
            name.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
            name.setSingleLine(true);
            name.setEllipsize(android.text.TextUtils.TruncateAt.END);
            texts.addView(name);
            TextView mode = ZaloUi.text(context, VaultConfig.EXCLUDE.equals(entry.mode)
                ? (vi ? "Không sao lưu" : "Not backed up") : (vi ? "Luôn sao lưu" : "Always backed up"), dark);
            mode.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            mode.setTextColor(ZaloUi.secondaryText(dark));
            texts.addView(mode);
            item.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
            View remove = removeButton(context, dark, vi);
            remove.setOnClickListener(view -> {
                remove.setEnabled(false);
                VaultServices.RESTORES.execute(() -> {
                    try {
                        VaultConfig.setOverride(context, entry.owner, null, null);
                        VaultWorker.purgeIfIneligible(entry.owner);
                    } catch (RuntimeException failure) {
                        NezumiLog.w(Patch.CHAT_FILE_KEEPER, TAG, "conversation setting not removed", failure);
                    }
                    VaultServices.MAIN.post(() -> {
                        items.removeView(item);
                        if (--remaining[0] == 0) empty.setVisibility(View.VISIBLE);
                        onChanged.run();
                    });
                });
            });
            item.addView(remove);
            items.addView(item);
            nameViews.put(entry.owner, name);
        }
        ScrollView scroll = new ScrollView(context);
        scroll.addView(items);
        box.addView(scroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
        TextView close = ZaloUi.button(context, vi ? "Đóng" : "Close", false, dark);
        close.setOnClickListener(view -> dialog.dismiss());
        LinearLayout actions = new LinearLayout(context);
        actions.setGravity(Gravity.END);
        actions.addView(close);
        box.addView(actions);
        show(dialog, box, context);
        capHeight(dialog, box, context);
        if (!entries.isEmpty()) refreshNames(context, vi, entries, nameViews);
    }

    /** Red trash icon button (20dp icon, 36dp touch area) for one list entry, with a ripple and a spoken label. */
    private static View removeButton(Context context, boolean dark, boolean vi) {
        ImageView icon = new ImageView(context);
        android.graphics.drawable.Drawable trash = ZaloUi.zdsIcon(context, "delete", dark);
        if (trash != null) trash.setTint(ERROR_COLOR);
        icon.setImageDrawable(trash);
        icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
        int inset = px(context, 8);
        icon.setPadding(inset, inset, inset, inset);
        icon.setContentDescription(vi ? "Xoá" : "Remove");
        TypedValue ripple = new TypedValue();
        if (context.getTheme().resolveAttribute(android.R.attr.selectableItemBackgroundBorderless, ripple, true)) {
            icon.setBackgroundResource(ripple.resourceId);
        }
        int size = px(context, 36);
        icon.setLayoutParams(new LinearLayout.LayoutParams(size, size));
        return icon;
    }

    /** Keeps a dialog inside 85% of the screen height so its body scrolls instead of pushing the buttons off. */
    private static void capHeight(Dialog dialog, View box, Context context) {
        Window window = dialog.getWindow();
        if (window == null) return;
        int maxHeight = (int) (context.getResources().getDisplayMetrics().heightPixels * 0.85f);
        box.measure(View.MeasureSpec.makeMeasureSpec(window.getAttributes().width, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        if (box.getMeasuredHeight() > maxHeight) window.setLayout(window.getAttributes().width, maxHeight);
    }

    /** Looks the names up again (group cache, profile cache), saves the new ones and updates the open list. */
    private static void refreshNames(Context context, boolean vi, List<VaultConfig.Override> entries,
            Map<String, TextView> nameViews) {
        VaultServices.RESTORES.execute(() -> {
            Map<String, String> names = new HashMap<>();
            for (VaultConfig.Override entry : entries) {
                String name = VaultChatRow.lookupName(entry.owner);
                if (name != null) names.put(entry.owner, name);
            }
            if (names.isEmpty()) return;
            try {
                VaultConfig.updateNames(context, names);
            } catch (RuntimeException failure) {
                NezumiLog.swallowedOnce(Patch.CHAT_FILE_KEEPER, TAG, "conversation names not saved", failure);
            }
            VaultServices.MAIN.post(() -> {
                for (Map.Entry<String, String> name : names.entrySet()) {
                    TextView view = nameViews.get(name.getKey());
                    if (view != null) view.setText(name.getValue());
                }
            });
        });
    }

    /** Saved name, else the id ("Group 123…" for groups). */
    private static String displayName(String owner, String name, boolean vi) {
        if (name != null && !name.isEmpty()) return name;
        return owner.startsWith("group_") ? (vi ? "Nhóm " : "Group ") + owner.substring("group_".length()) : owner;
    }

    // ==================== dialogs ====================

    private static void serverDialog(Context context, boolean dark, boolean vi, Runnable onSaved) {
        SharedPreferences prefs = VaultConfig.prefs(context);
        int text = InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS;
        formDialog(context, dark, vi ? "Máy chủ S3" : "S3 server",
            vi ? "Dùng endpoint dạng path-style. Khóa chỉ lưu trên máy này."
                : "Path-style endpoint. Keys are stored on this device only.",
            new String[] { "Endpoint", vi ? "Vùng (region)" : "Region", "Bucket", "Access key", "Secret key" },
            new String[] { VaultConfig.endpoint(context), VaultConfig.region(context), VaultConfig.bucket(context),
                VaultConfig.accessKey(context), "" },
            new String[] { "https://<account>.r2.cloudflarestorage.com", "auto · garage", "chat-files", "Access key ID",
                VaultConfig.secretKey(context).isEmpty() ? (vi ? "Nhập secret key" : "Enter the secret key")
                    : (vi ? "Đã lưu · để trống để giữ nguyên" : "Saved · leave empty to keep") },
            new int[] { text | InputType.TYPE_TEXT_VARIATION_URI, text, text, text,
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD },
            vi, values -> {
                String endpoint = values[0].trim();
                if (!endpoint.startsWith("https://") && !endpoint.startsWith("http://")) {
                    return vi ? "Endpoint phải bắt đầu bằng https://" : "The endpoint must start with https://";
                }
                SharedPreferences.Editor editor = prefs.edit()
                    .putString(VaultConfig.ENDPOINT, endpoint)
                    .putString(VaultConfig.REGION, values[1].trim())
                    .putString(VaultConfig.BUCKET, values[2].trim())
                    .putString(VaultConfig.ACCESS_KEY, values[3].trim());
                if (!values[4].trim().isEmpty()) editor.putString(VaultConfig.SECRET_KEY, values[4].trim());
                editor.apply();
                VaultServices.invalidate();
                onSaved.run();
                return null;
            });
    }

    private static void passphraseDialog(Context context, boolean dark, boolean vi, Runnable onSaved) {
        int password = InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD;
        formDialog(context, dark, vi ? "Mật khẩu kho" : "Vault passphrase",
            vi ? "Mọi tệp được mã hóa bằng khóa tạo từ mật khẩu này. Mất mật khẩu là mất toàn bộ bản sao lưu; "
                + "không ai khôi phục được. Trên máy mới, nhập đúng mật khẩu cũ."
                : "Every file is encrypted with a key made from this passphrase. Losing it means losing every "
                + "backup; nobody can recover it. On a new device, enter the same passphrase again.",
            new String[] { vi ? "Mật khẩu" : "Passphrase", vi ? "Nhập lại" : "Repeat" },
            new String[] { "", "" },
            new String[] { vi ? "Ít nhất 10 ký tự" : "At least 10 characters",
                vi ? "Nhập lại mật khẩu" : "Enter it again" },
            new int[] { password, password }, vi, values -> {
                if (values[0].length() < 10) return vi ? "Ít nhất 10 ký tự" : "At least 10 characters";
                if (!values[0].equals(values[1])) return vi ? "Hai lần nhập không khớp" : "The two entries differ";
                char[] passphrase = values[0].toCharArray();
                Toast.makeText(context, vi ? "Đang thiết lập kho…" : "Setting up the vault…", Toast.LENGTH_SHORT).show();
                VaultServices.RESTORES.execute(() -> {
                    String message;
                    try {
                        boolean created = VaultKeys.setUp(context, passphrase);
                        VaultServices.invalidate();
                        VaultWorker.recordSuccess(context);
                        VaultWorker.kick(5_000);
                        message = created ? (vi ? "Đã tạo kho mới" : "New vault created")
                            : (vi ? "Đã mở kho hiện có" : "Existing vault unlocked");
                    } catch (Exception failure) {
                        NezumiLog.w(Patch.CHAT_FILE_KEEPER, TAG, "vault setup failed: " + VaultWorker.describe(failure));
                        message = (vi ? "Không thiết lập được: " : "Setup failed: ") + VaultWorker.describe(failure);
                    } finally {
                        Arrays.fill(passphrase, '\0');
                    }
                    String shown = message;
                    VaultServices.MAIN.post(() -> {
                        onSaved.run();
                        Toast.makeText(context, shown, Toast.LENGTH_LONG).show();
                    });
                });
                return null;
            });
    }

    private static void deleteLocalDialog(Context context, boolean dark, boolean vi) {
        VaultServices.RESTORES.execute(() -> {
            List<VaultStore.Uploaded> rows;
            try {
                rows = VaultWorker.recentUploads(30);
            } catch (RuntimeException failure) {
                NezumiLog.swallowedOnce(Patch.CHAT_FILE_KEEPER, TAG, "recent uploads unavailable", failure);
                return;
            }
            VaultServices.MAIN.post(() -> showDeleteList(context, dark, vi, rows));
        });
    }

    private static void showDeleteList(Context context, boolean dark, boolean vi, List<VaultStore.Uploaded> rows) {
        Dialog dialog = new Dialog(context);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout box = box(context, dark);
        box.addView(heading(context, dark, vi ? "Xóa bản cục bộ" : "Delete local copy"));
        LinearLayout items = new LinearLayout(context);
        items.setOrientation(LinearLayout.VERTICAL);
        int shown = 0;
        for (VaultStore.Uploaded row : rows) {
            if (row.path == null || !new File(row.path).isFile()) continue;
            shown++;
            TextView item = ZaloUi.text(context, typeName(row.type, vi) + " · " + formatSize(row.size) + " · "
                + DateUtils.getRelativeTimeSpanString(row.uploadedAt), dark);
            item.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            item.setPadding(0, px(context, 10), 0, px(context, 10));
            item.setOnClickListener(view -> {
                boolean deleted = new File(row.path).delete();
                Toast.makeText(context, deleted ? (vi ? "Đã xóa bản cục bộ" : "Local copy deleted")
                    : (vi ? "Không xóa được" : "Could not delete"), Toast.LENGTH_SHORT).show();
                item.setEnabled(false);
                item.setAlpha(0.4f);
            });
            items.addView(item);
        }
        if (shown == 0) {
            TextView empty = ZaloUi.text(context, vi ? "Không có tệp cục bộ nào đã sao lưu" : "No backed-up media on this device", dark);
            empty.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            items.addView(empty);
        }
        ScrollView scroll = new ScrollView(context);
        scroll.addView(items);
        box.addView(scroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
        TextView close = ZaloUi.button(context, vi ? "Đóng" : "Close", false, dark);
        close.setOnClickListener(view -> dialog.dismiss());
        LinearLayout actions = new LinearLayout(context);
        actions.setGravity(Gravity.END);
        actions.addView(close);
        box.addView(actions);
        show(dialog, box, context);
    }

    /**
     * What the feature does, how a file flows through it, and what the user needs. The primary
     * button opens the first missing setup step (server, then passphrase), or just closes.
     */
    private static void introDialog(Context context, boolean dark, boolean vi, View[] setupRows) {
        Dialog dialog = new Dialog(context);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout box = box(context, dark);
        box.setPadding(0, 0, 0, px(context, 14));
        // Clip the scrolling body to the rounded corners so it does not paint over the top edge.
        box.setClipToOutline(true);
        int accent = ZaloUi.accentColor(dark);

        LinearLayout content = new LinearLayout(context);
        content.setOrientation(LinearLayout.VERTICAL);

        // Hero: badge, name, tagline on a faint accent wash.
        LinearLayout hero = new LinearLayout(context);
        hero.setOrientation(LinearLayout.VERTICAL);
        hero.setPadding(px(context, 20), px(context, 22), px(context, 20), px(context, 16));
        GradientDrawable wash = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
            new int[] { blend(accent, ZaloUi.dialogColor(context, dark), 0.16f), ZaloUi.dialogColor(context, dark) });
        float r = px(context, 12);
        wash.setCornerRadii(new float[] { r, r, r, r, 0, 0, 0, 0 });
        hero.setBackground(wash);
        View badge = iconTile(context, "cloud_download", dark, 48, 14, accent, 0xFFFFFFFF, 28);
        LinearLayout.LayoutParams badgeParams = new LinearLayout.LayoutParams(px(context, 48), px(context, 48));
        badgeParams.bottomMargin = px(context, 12);
        hero.addView(badge, badgeParams);
        TextView name = heading(context, dark, VaultNotifier.FEATURE_NAME);
        name.setTextSize(TypedValue.COMPLEX_UNIT_SP, 19);
        hero.addView(name);
        TextView tagline = small(context, dark, vi ? "Ảnh, video, tài liệu, nhạc không mất khi Zalo xoá"
            : "Photos, videos, documents and music survive Zalo's cleanup", 14);
        tagline.setPadding(0, px(context, 4), 0, 0);
        hero.addView(tagline);
        content.addView(hero);

        LinearLayout body = new LinearLayout(context);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(px(context, 20), px(context, 4), px(context, 20), 0);
        content.addView(body);

        body.addView(experimentalNotice(context, dark, vi));
        body.addView(section(context, dark, vi ? "Tính năng này làm gì" : "What it does"));
        point(body, context, dark, "file", vi ? "Không mất tệp trong chat" : "Never lose chat files", vi
            ? "Ảnh, video, tài liệu (docx, pdf, zip…), nhạc gửi dạng tệp và tin nhắn thoại. Zalo xoá chúng trên server sau khoảng 14 ngày (7 ngày với tệp từ 100 MB); bản sao của bạn vẫn mở được ngay trong khung chat."
            : "Photos, videos, documents (docx, pdf, zip…), music sent as files and voice messages. Zalo deletes them from its servers after about 14 days (7 for files of 100 MB or more); your copy still opens right in the chat.");
        point(body, context, dark, "lock", vi ? "Mã hoá trên điện thoại" : "Encrypted on your phone", vi
            ? "Tệp được mã hoá bằng mật khẩu kho trước khi gửi đi. Máy chủ chỉ thấy dữ liệu không đọc được."
            : "Files are encrypted with your vault passphrase before they leave. The server only sees unreadable data.");
        point(body, context, dark, "storage", vi ? "Máy chủ của riêng bạn" : "Your own server", vi
            ? "Lưu vào máy chủ S3 bạn tự quản lý. Không gửi gì cho Zalo hay bên thứ ba."
            : "Stored on an S3 server you run. Nothing is sent to Zalo or anyone else.");
        point(body, context, dark, "cloud_upload", vi ? "Tự chạy nền" : "Works in the background", vi
            ? "Ưu tiên Wi‑Fi, vẫn sao lưu kịp kể cả khi bạn ít mở Zalo."
            : "Prefers Wi‑Fi and still backs up in time even if you rarely open Zalo.");

        body.addView(section(context, dark, vi ? "Cách hoạt động" : "How it works"));
        LinearLayout flow = new LinearLayout(context);
        flow.setOrientation(LinearLayout.VERTICAL);
        flow.setPadding(px(context, 10), px(context, 12), px(context, 12), px(context, 12));
        flow.setBackground(rounded(ZaloUi.section(context, dark), 10, context));
        String[][] steps = vi ? new String[][] {
            { "download", "Nhận tệp", "Ảnh, video, tài liệu, nhạc, tin nhắn thoại" },
            { "lock", "Mã hoá ngay trên máy", "Bằng mật khẩu kho, trước khi gửi đi" },
            { "cloud_upload", "Lưu vào kho của bạn", "Máy chủ S3 riêng, ưu tiên Wi‑Fi" },
            { "clock_1", "Zalo xoá trên server", "Sau khoảng 14 ngày (7 ngày với tệp lớn)" },
            { "cloud_download", "Mở lại như bình thường", "Tự tải từ kho, giải mã và hiện trong chat" } }
            : new String[][] {
            { "download", "A file arrives", "Photo, video, document, music, voice message" },
            { "lock", "Encrypted on the phone", "With your vault passphrase, before it leaves" },
            { "cloud_upload", "Stored in your vault", "Your own S3 server, Wi‑Fi first" },
            { "clock_1", "Zalo deletes it", "After about 14 days (7 for large files)" },
            { "cloud_download", "Opens as usual", "Fetched from the vault, decrypted, shown in the chat" } };
        for (int index = 0; index < steps.length; index++) {
            step(flow, context, dark, index + 1, steps[index], index == steps.length - 1);
        }
        body.addView(flow);

        body.addView(section(context, dark, vi ? "Bạn cần" : "You need"));
        TextView need = small(context, dark, "", 13);
        need.setText(bolded(vi
            ? "Một *máy chủ S3* (ví dụ Cloudflare R2, Garage, MinIO) và một *mật khẩu kho*. Mất mật khẩu là mất toàn bộ bản sao lưu. Chỉ bảo vệ tệp nhận *sau khi bật*; tệp lớn hơn giới hạn kích thước (mặc định 100 MB) được bỏ qua."
            : "An *S3 server* (e.g. Cloudflare R2, Garage, MinIO) and a *vault passphrase*. Losing the passphrase loses every backup. Only files received *after you turn it on* are protected; files above the size limit (100 MB by default) are skipped.",
            ZaloUi.primaryText(context, dark)));
        need.setPadding(px(context, 12), px(context, 10), px(context, 12), px(context, 10));
        GradientDrawable dashed = new GradientDrawable();
        dashed.setCornerRadius(px(context, 10));
        dashed.setStroke(Math.max(1, px(context, 1)), ZaloUi.divider(context, dark), px(context, 4), px(context, 3));
        need.setBackground(dashed);
        body.addView(need);

        ScrollView scroll = new ScrollView(context);
        scroll.setVerticalScrollBarEnabled(false);
        // Fade text out at the edges instead of cutting it off at the rounded top and the buttons.
        scroll.setVerticalFadingEdgeEnabled(true);
        scroll.setFadingEdgeLength(px(context, 24));
        scroll.addView(content);
        box.addView(scroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));

        boolean needServer = !VaultConfig.hasCredentials(context);
        boolean needPass = !needServer && VaultConfig.vaultKey(context) == null;
        LinearLayout actions = new LinearLayout(context);
        actions.setGravity(Gravity.END);
        actions.setPadding(px(context, 20), px(context, 16), px(context, 20), 0);
        if (needServer || needPass) {
            TextView close = ZaloUi.button(context, vi ? "Đóng" : "Close", false, dark);
            close.setOnClickListener(view -> dialog.dismiss());
            actions.addView(close);
            TextView setup = ZaloUi.button(context, vi ? "Thiết lập ngay" : "Set up now", true, dark);
            setup.setOnClickListener(view -> {
                dialog.dismiss();
                View target = setupRows[needServer ? 0 : 1];
                if (target != null) target.performClick();
            });
            LinearLayout.LayoutParams setupParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            setupParams.leftMargin = px(context, 8);
            actions.addView(setup, setupParams);
        } else {
            TextView gotIt = ZaloUi.button(context, vi ? "Đã hiểu" : "Got it", true, dark);
            gotIt.setOnClickListener(view -> dialog.dismiss());
            actions.addView(gotIt);
        }
        box.addView(actions);
        show(dialog, box, context);
        // Keep the dialog inside the screen; the body scrolls.
        Window window = dialog.getWindow();
        if (window != null) {
            int maxHeight = (int) (context.getResources().getDisplayMetrics().heightPixels * 0.85f);
            box.measure(View.MeasureSpec.makeMeasureSpec(window.getAttributes().width, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
            if (box.getMeasuredHeight() > maxHeight) window.setLayout(window.getAttributes().width, maxHeight);
        }
    }

    /** Amber "experimental" strip at the top of the intro. */
    private static View experimentalNotice(Context context, boolean dark, boolean vi) {
        int amber = dark ? 0xFFF0A24A : 0xFFB25E00;
        LinearLayout notice = new LinearLayout(context);
        notice.setPadding(px(context, 12), px(context, 10), px(context, 12), px(context, 10));
        notice.setBackground(rounded(dark ? 0xFF3A2A14 : 0xFFFFF1DC, 10, context));
        android.graphics.drawable.Drawable icon = ZaloUi.zdsIcon(context, "warning", dark);
        if (icon != null) {
            icon.setTint(amber);
            android.widget.ImageView image = new android.widget.ImageView(context);
            image.setImageDrawable(icon);
            LinearLayout.LayoutParams iconParams = new LinearLayout.LayoutParams(px(context, 20), px(context, 20));
            iconParams.rightMargin = px(context, 10);
            iconParams.topMargin = px(context, 1);
            notice.addView(image, iconParams);
        }
        LinearLayout column = titled(context, dark, vi ? "Đang thử nghiệm" : "Experimental", vi
            ? "Tính năng này vẫn đang được thử nghiệm và có thể hoạt động chưa đúng. Đừng dùng nó làm nơi lưu trữ duy nhất cho những tệp quan trọng."
            : "This feature is still being tested and may not work correctly yet. Don't rely on it as the only copy of important files.",
            14);
        ((TextView) column.getChildAt(0)).setTextColor(amber);
        ((TextView) column.getChildAt(1)).setTextColor(dark ? 0xFFE8D3B5 : 0xFF6B4A1F);
        notice.addView(column, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT);
        params.topMargin = px(context, 14);
        notice.setLayoutParams(params);
        return notice;
    }

    private static TextView section(Context context, boolean dark, String title) {
        TextView label = ZaloUi.text(context, title, dark);
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        label.setTextColor(ZaloUi.groupColor(dark));
        label.setTypeface(Typeface.create(label.getTypeface(), Typeface.BOLD));
        label.setPadding(0, px(context, 14), 0, px(context, 8));
        return label;
    }

    private static TextView small(Context context, boolean dark, String value, float sp) {
        TextView text = ZaloUi.text(context, value, dark);
        text.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        text.setTextColor(ZaloUi.secondaryText(dark));
        text.setLineSpacing(0, 1.1f);
        return text;
    }

    /** A rounded tile with a centred Zalo icon. */
    private static View iconTile(Context context, String icon, boolean dark, int sizeDp, int radiusDp, int fill,
            int tint, int iconDp) {
        android.widget.FrameLayout tile = new android.widget.FrameLayout(context);
        tile.setBackground(rounded(fill, radiusDp, context));
        android.graphics.drawable.Drawable drawable = ZaloUi.zdsIcon(context, icon, dark);
        if (drawable != null) {
            drawable.setTint(tint);
            android.widget.ImageView image = new android.widget.ImageView(context);
            image.setImageDrawable(drawable);
            tile.addView(image, new android.widget.FrameLayout.LayoutParams(px(context, iconDp), px(context, iconDp),
                Gravity.CENTER));
        }
        return tile;
    }

    private static void point(LinearLayout body, Context context, boolean dark, String icon, String title, String text) {
        int accent = ZaloUi.accentColor(dark);
        LinearLayout item = new LinearLayout(context);
        item.setPadding(0, 0, 0, px(context, 10));
        View tile = iconTile(context, icon, dark, 32, 10, blend(accent, ZaloUi.dialogColor(context, dark), 0.12f),
            accent, 18);
        LinearLayout.LayoutParams tileParams = new LinearLayout.LayoutParams(px(context, 32), px(context, 32));
        tileParams.rightMargin = px(context, 10);
        item.addView(tile, tileParams);
        item.addView(titled(context, dark, title, text, 14),
            new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        body.addView(item);
    }

    private static void step(LinearLayout flow, Context context, boolean dark, int number, String[] step, boolean last) {
        int accent = ZaloUi.accentColor(dark);
        LinearLayout item = new LinearLayout(context);
        item.setPadding(0, 0, 0, last ? 0 : px(context, 12));
        GradientDrawable circle = new GradientDrawable();
        circle.setShape(GradientDrawable.OVAL);
        circle.setColor(last ? accent : ZaloUi.dialogColor(context, dark));
        if (!last) circle.setStroke(Math.max(1, px(context, 1.5f)), blend(accent, ZaloUi.dialogColor(context, dark), 0.45f));
        android.widget.FrameLayout badge = new android.widget.FrameLayout(context);
        badge.setBackground(circle);
        android.graphics.drawable.Drawable drawable = ZaloUi.zdsIcon(context, step[0], dark);
        if (drawable != null) {
            drawable.setTint(last ? 0xFFFFFFFF : accent);
            android.widget.ImageView image = new android.widget.ImageView(context);
            image.setImageDrawable(drawable);
            badge.addView(image, new android.widget.FrameLayout.LayoutParams(px(context, 16), px(context, 16),
                Gravity.CENTER));
        }
        LinearLayout.LayoutParams badgeParams = new LinearLayout.LayoutParams(px(context, 30), px(context, 30));
        badgeParams.rightMargin = px(context, 10);
        item.addView(badge, badgeParams);
        SpannableString title = new SpannableString(number + ". " + step[1]);
        title.setSpan(new ForegroundColorSpan(accent), 0, String.valueOf(number).length() + 1,
            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        item.addView(titled(context, dark, title, step[2], 14),
            new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        flow.addView(item);
    }

    private static LinearLayout titled(Context context, boolean dark, CharSequence title, String text, float sp) {
        LinearLayout column = new LinearLayout(context);
        column.setOrientation(LinearLayout.VERTICAL);
        TextView head = ZaloUi.text(context, "", dark);
        head.setText(title);
        head.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        head.setTypeface(Typeface.create(head.getTypeface(), Typeface.BOLD));
        column.addView(head);
        TextView sub = small(context, dark, text, 12.5f);
        sub.setPadding(0, px(context, 2), 0, 0);
        column.addView(sub);
        return column;
    }

    /** {@code *text*} becomes bold text in {@code color}. */
    private static CharSequence bolded(String marked, int color) {
        android.text.SpannableStringBuilder out = new android.text.SpannableStringBuilder();
        String[] parts = marked.split("\\*", -1);
        for (int index = 0; index < parts.length; index++) {
            int start = out.length();
            out.append(parts[index]);
            if (index % 2 == 1) {
                out.setSpan(new android.text.style.StyleSpan(Typeface.BOLD), start, out.length(),
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                out.setSpan(new ForegroundColorSpan(color), start, out.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            }
        }
        return out;
    }

    private static GradientDrawable rounded(int color, float radiusDp, Context context) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(color);
        shape.setCornerRadius(px(context, radiusDp));
        return shape;
    }

    /** {@code amount} of {@code top} over {@code base}, opaque. */
    private static int blend(int top, int base, float amount) {
        int r = Math.round(((top >> 16) & 0xFF) * amount + ((base >> 16) & 0xFF) * (1 - amount));
        int g = Math.round(((top >> 8) & 0xFF) * amount + ((base >> 8) & 0xFF) * (1 - amount));
        int b = Math.round((top & 0xFF) * amount + (base & 0xFF) * (1 - amount));
        return 0xFF000000 | (r << 16) | (g << 8) | b;
    }

    private static String typeName(int type, boolean vi) {
        switch (type) {
            case 3:
            case 4:
                return vi ? "Ảnh" : "Photo";
            case 6:
                return vi ? "Ghi âm" : "Voice";
            case 19:
                return "Video";
            case 22:
                return vi ? "Tệp" : "File";
            default:
                return "#" + type;
        }
    }

    /** Validates and saves the field values; returns an error message, or null to close the dialog. */
    private interface FormHandler {
        String save(String[] values);
    }

    private static void formDialog(Context context, boolean dark, String title, String message, String[] labels,
            String[] values, int[] inputTypes, boolean vi, FormHandler handler) {
        formDialog(context, dark, title, message, labels, values, null, inputTypes, vi, handler);
    }

    private static void formDialog(Context context, boolean dark, String title, String message, String[] labels,
            String[] values, String[] hints, int[] inputTypes, boolean vi, FormHandler handler) {
        Dialog dialog = new Dialog(context);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout box = box(context, dark);
        box.addView(heading(context, dark, title));
        if (message != null) {
            TextView body = ZaloUi.text(context, message, dark);
            body.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            body.setTextColor(ZaloUi.secondaryText(dark));
            body.setLineSpacing(0, 1.15f);
            body.setPadding(0, px(context, 6), 0, px(context, 2));
            box.addView(body);
        }
        LinearLayout fields = new LinearLayout(context);
        fields.setOrientation(LinearLayout.VERTICAL);
        fields.setPadding(0, 0, 0, px(context, 4));
        EditText[] inputs = new EditText[labels.length];
        for (int index = 0; index < labels.length; index++) {
            TextView label = ZaloUi.text(context, labels[index], dark);
            label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            label.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            label.setTextColor(ZaloUi.secondaryText(dark));
            label.setPadding(px(context, 2), px(context, 14), 0, px(context, 6));
            fields.addView(label);
            boolean last = index == labels.length - 1;
            String hint = hints == null ? null : hints[index];
            EditText input = field(context, dark, fields, inputTypes[index], values[index], hint, last, vi);
            inputs[index] = input;
        }
        ScrollView scroll = new ScrollView(context);
        scroll.addView(fields);
        box.addView(scroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        TextView error = ZaloUi.text(context, "", dark);
        error.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        error.setTextColor(ERROR_COLOR);
        error.setPadding(px(context, 2), px(context, 10), 0, 0);
        error.setVisibility(View.GONE);
        box.addView(error);
        LinearLayout actions = new LinearLayout(context);
        actions.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        actions.setPadding(0, px(context, 12), 0, 0);
        TextView cancel = ZaloUi.button(context, vi ? "Hủy" : "Cancel", false, dark);
        TextView save = ZaloUi.button(context, vi ? "Lưu" : "Save", true, dark);
        actions.addView(cancel);
        LinearLayout.LayoutParams saveParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        saveParams.leftMargin = px(context, 8);
        actions.addView(save, saveParams);
        box.addView(actions);
        cancel.setOnClickListener(view -> dialog.dismiss());
        save.setOnClickListener(view -> {
            String[] entered = new String[inputs.length];
            for (int index = 0; index < inputs.length; index++) entered[index] = inputs[index].getText().toString();
            String problem;
            try {
                problem = handler.save(entered);
            } catch (RuntimeException failure) {
                NezumiLog.e(Patch.CHAT_FILE_KEEPER, TAG, "saving " + title + " failed", failure);
                problem = vi ? "Không lưu được" : "Could not save";
            }
            if (problem == null) {
                for (EditText input : inputs) input.setText("");
                dialog.dismiss();
            } else {
                error.setText(problem);
                error.setVisibility(View.VISIBLE);
            }
        });
        show(dialog, box, context);
    }

    /**
     * One form input: a rounded, filled box with a 1 dp outline that turns Zalo blue (2 dp) while
     * focused, 48 dp tall, and a "Show"/"Hide" toggle for password fields. Returns the EditText.
     */
    private static EditText field(Context context, boolean dark, LinearLayout parent, int inputType, String value,
            String hint, boolean last, boolean vi) {
        boolean password = (inputType & InputType.TYPE_MASK_VARIATION) == InputType.TYPE_TEXT_VARIATION_PASSWORD;
        boolean multiLine = (inputType & InputType.TYPE_TEXT_FLAG_MULTI_LINE) != 0;
        int fill = dark ? ZaloUi.surface(context, true) : 0xFFF4F5F7;
        int outline = dark ? 0xFF3A3D42 : 0xFFD6DAE0;
        int accent = ZaloUi.accentColor(dark);

        LinearLayout frame = new LinearLayout(context);
        frame.setOrientation(LinearLayout.HORIZONTAL);
        frame.setGravity(multiLine ? Gravity.TOP : Gravity.CENTER_VERTICAL);
        frame.setMinimumHeight(px(context, 48));
        GradientDrawable background = new GradientDrawable();
        background.setColor(fill);
        background.setCornerRadius(px(context, 10));
        background.setStroke(px(context, 1), outline);
        frame.setBackground(background);

        EditText input = new EditText(context);
        input.setInputType(inputType);
        input.setText(value);
        input.setHint(hint);
        input.setHintTextColor(ZaloUi.secondaryText(dark) & 0xB3FFFFFF);
        input.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        input.setTextColor(ZaloUi.primaryText(context, dark));
        input.setHighlightColor((accent & 0x00FFFFFF) | 0x40000000);
        input.setBackground(null);
        input.setPadding(px(context, 14), px(context, 12), password ? px(context, 4) : px(context, 14), px(context, 12));
        input.setSingleLine(!multiLine);
        if (multiLine) {
            input.setMinLines(3);
            input.setGravity(Gravity.TOP | Gravity.START);
        }
        if (password) input.setTypeface(Typeface.DEFAULT);
        input.setImeOptions(last ? android.view.inputmethod.EditorInfo.IME_ACTION_DONE
            : android.view.inputmethod.EditorInfo.IME_ACTION_NEXT);
        if (android.os.Build.VERSION.SDK_INT >= 29) {
            GradientDrawable cursor = new GradientDrawable();
            cursor.setColor(accent);
            cursor.setSize(px(context, 2), px(context, 20));
            input.setTextCursorDrawable(cursor);
        }
        input.setOnFocusChangeListener((view, focused) ->
            background.setStroke(px(context, focused ? 2 : 1), focused ? accent : outline));
        frame.addView(input, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));

        if (password) {
            TextView toggle = ZaloUi.text(context, vi ? "Hiện" : "Show", dark);
            toggle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            toggle.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            toggle.setTextColor(accent);
            toggle.setPadding(px(context, 12), px(context, 12), px(context, 14), px(context, 12));
            toggle.setOnClickListener(view -> {
                boolean hidden = (input.getInputType() & InputType.TYPE_MASK_VARIATION)
                    == InputType.TYPE_TEXT_VARIATION_PASSWORD;
                int selection = input.getSelectionEnd();
                input.setInputType(InputType.TYPE_CLASS_TEXT | (hidden
                    ? InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD : InputType.TYPE_TEXT_VARIATION_PASSWORD));
                input.setTypeface(Typeface.DEFAULT);
                input.setSelection(Math.max(0, Math.min(selection, input.length())));
                toggle.setText(hidden ? (vi ? "Ẩn" : "Hide") : (vi ? "Hiện" : "Show"));
            });
            frame.addView(toggle, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        }
        parent.addView(frame, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT));
        return input;
    }

    private static View numberRow(LinearLayout group, Context context, boolean dark, boolean vi, String label, String icon,
            String key, int fallback, String unit, int min, int max) {
        SharedPreferences prefs = VaultConfig.prefs(context);
        View row = ZaloUi.row(context, label, ZaloUi.zdsIcon(context, icon, dark), true, dark, null);
        Runnable update = () -> note(row, label, prefs.getInt(key, fallback) + unit, dark);
        update.run();
        row.setOnClickListener(view -> formDialog(context, dark, label,
            (vi ? "Từ " : "From ") + min + (vi ? " đến " : " to ") + max + unit + ".",
            new String[] { (vi ? "Giá trị" : "Value") + " (" + unit.trim() + ")" },
            new String[] { Integer.toString(prefs.getInt(key, fallback)) },
            new String[] { Integer.toString(fallback) }, new int[] { InputType.TYPE_CLASS_NUMBER },
            vi, values -> {
                Integer value = parseInt(values[0], min, max);
                if (value == null) return (vi ? "Nhập số từ " : "Enter a number from ") + min + " – " + max;
                prefs.edit().putInt(key, value).apply();
                update.run();
                return null;
            }));
        group.addView(row);
        return row;
    }

    private static Integer parseInt(String raw, int min, int max) {
        try {
            int value = Integer.parseInt(raw.trim());
            return value < min || value > max ? null : value;
        } catch (NumberFormatException invalid) {
            return null;
        }
    }

    private static void refreshStatus(Context context, View row, String label, boolean dark, boolean vi) {
        VaultServices.RESTORES.execute(() -> {
            String text;
            boolean error = false;
            try {
                VaultStore store = VaultServices.store();
                long uploaded = store.uploadedCount();
                long pending = store.pendingCount();
                long lost = store.lostCount();
                SharedPreferences prefs = VaultConfig.prefs(context);
                long lastUpload = prefs.getLong(VaultConfig.LAST_UPLOAD, 0);
                String lastError = prefs.getString(VaultConfig.LAST_ERROR, null);
                long lastErrorAt = prefs.getLong(VaultConfig.LAST_ERROR_AT, 0);
                StringBuilder builder = new StringBuilder()
                    .append(vi ? "Đã sao lưu " : "Backed up ").append(uploaded)
                    .append(vi ? " · Đang chờ " : " · Pending ").append(pending);
                if (lost > 0) builder.append(vi ? " · Đã mất " : " · Missed ").append(lost);
                builder.append('\n').append(vi ? "Lần tải lên cuối: " : "Last upload: ")
                    .append(lastUpload > 0 ? DateUtils.getRelativeTimeSpanString(lastUpload) : (vi ? "chưa có" : "never"));
                if (lastError != null && lastErrorAt > lastUpload) {
                    builder.append('\n').append(vi ? "Lỗi gần nhất: " : "Last error: ").append(lastError)
                        .append(" (").append(DateUtils.getRelativeTimeSpanString(lastErrorAt)).append(')');
                    error = true;
                }
                text = builder.toString();
            } catch (RuntimeException failure) {
                NezumiLog.swallowedOnce(Patch.CHAT_FILE_KEEPER, TAG, "status unavailable", failure);
                text = vi ? "Không đọc được trạng thái" : "Status unavailable";
            }
            String shown = text;
            boolean warn = error;
            VaultServices.MAIN.post(() -> {
                note(row, label, shown, dark, warn);
            });
        });
    }

    // ==================== small helpers ====================

    private static void note(View row, String label, String note, boolean dark) {
        note(row, label, note, dark, false);
    }

    private static void note(View row, String label, String note, boolean dark, boolean warn) {
        ZaloUi.setRowNote(ZaloUi.rowTitle(row), label, note, warn ? ERROR_COLOR : ZaloUi.secondaryText(dark));
    }

    private static String hostOf(String endpoint) {
        int start = endpoint.indexOf("://");
        String rest = start >= 0 ? endpoint.substring(start + 3) : endpoint;
        int slash = rest.indexOf('/');
        return slash >= 0 ? rest.substring(0, slash) : rest;
    }

    private static String formatSize(long bytes) {
        if (bytes < 0) return "?";
        if (bytes < 1024 * 1024) return Math.max(1, bytes / 1024) + " KB";
        return String.format(java.util.Locale.US, "%.1f MB", bytes / (1024.0 * 1024.0));
    }

    private static LinearLayout box(Context context, boolean dark) {
        LinearLayout box = new LinearLayout(context);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(px(context, 20), px(context, 20), px(context, 20), px(context, 14));
        GradientDrawable background = new GradientDrawable();
        background.setColor(ZaloUi.dialogColor(context, dark));
        background.setCornerRadius(px(context, 12));
        box.setBackground(background);
        return box;
    }

    private static TextView heading(Context context, boolean dark, String title) {
        TextView heading = ZaloUi.text(context, title, dark);
        heading.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        heading.setTypeface(Typeface.create(heading.getTypeface(), Typeface.BOLD));
        return heading;
    }

    private static void show(Dialog dialog, View content, Context context) {
        dialog.setContentView(content);
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(0x00000000));
            window.setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        }
        dialog.show();
        if (window != null) {
            int width = Math.min(context.getResources().getDisplayMetrics().widthPixels - px(context, 48), px(context, 360));
            window.setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
    }

    private static int px(Context context, float dp) {
        return ZaloUi.px(context, dp);
    }
}
