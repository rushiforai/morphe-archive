/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.locket;

import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.List;

/** Friend list for setting nicknames and opening the original avatar file. */
final class LocketFriendBookDialog {
    private static final int MAX_AVATAR_BYTES = 10 * 1024 * 1024;

    private LocketFriendBookDialog() {}

    static void show(Activity activity) {
        if (activity == null || activity.isFinishing()) return;
        boolean vi = LocketSettings.isVietnamese();
        List<LocketFriendBook.Person> people = LocketFriendBook.people();
        if (people.isEmpty()) {
            toast(activity, vi ? "Hãy mở danh sách bạn bè trong Locket trước" : "Open your friend list in Locket first");
            return;
        }
        String[] rows = new String[people.size()];
        for (int i = 0; i < rows.length; i++) {
            LocketFriendBook.Person person = people.get(i);
            String nickname = LocketFriendBook.nickname(person.uid);
            rows[i] = (nickname == null ? String.valueOf(person.name) : nickname + " · " + person.name)
                    + (person.username == null ? "" : "\n@" + person.username);
        }
        new AlertDialog.Builder(activity)
                .setTitle(vi ? "Biệt danh & avatar" : "Nicknames & avatars")
                .setItems(rows, (dialog, which) -> actions(activity, people.get(which), vi))
                .setNegativeButton(vi ? "Đóng" : "Close", null)
                .show();
    }

    private static void actions(Activity activity, LocketFriendBook.Person person, boolean vi) {
        String[] items = {vi ? "Đặt biệt danh" : "Set nickname", vi ? "Xem avatar gốc" : "View original avatar"};
        new AlertDialog.Builder(activity)
                .setTitle(String.valueOf(person.name))
                .setItems(items, (dialog, which) -> {
                    if (which == 0) rename(activity, person, vi);
                    else avatar(activity, person, vi);
                })
                .show();
    }

    private static void rename(Activity activity, LocketFriendBook.Person person, boolean vi) {
        EditText input = new EditText(activity);
        input.setSingleLine(true);
        input.setText(LocketFriendBook.nickname(person.uid));
        input.setHint(vi ? "Để trống để dùng tên thật" : "Leave empty to use the real name");
        new AlertDialog.Builder(activity)
                .setTitle(String.valueOf(person.name))
                .setView(input)
                .setPositiveButton("OK", (dialog, which) -> {
                    LocketFriendBook.setNickname(person.uid, input.getText().toString());
                    toast(activity, vi ? "Mở lại Locket để cập nhật tên" : "Reopen Locket to refresh names");
                })
                .setNegativeButton(vi ? "Hủy" : "Cancel", null)
                .show();
    }

    private static void avatar(Activity activity, LocketFriendBook.Person person, boolean vi) {
        String failed = vi ? "Không tải được avatar" : "Could not load the avatar";
        if (person.avatar == null) {
            toast(activity, failed);
            return;
        }
        new Thread(() -> {
            byte[] bytes = download(person.avatar);
            Bitmap bitmap = bytes == null ? null : BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
            activity.runOnUiThread(() -> {
                if (activity.isFinishing() || activity.isDestroyed()) return;
                if (bitmap == null) {
                    toast(activity, failed);
                    return;
                }
                ImageView view = new ImageView(activity);
                view.setImageBitmap(bitmap);
                view.setAdjustViewBounds(true);
                AlertDialog.Builder dialog = new AlertDialog.Builder(activity)
                        .setTitle(bitmap.getWidth() + " × " + bitmap.getHeight())
                        .setView(view)
                        .setNegativeButton(vi ? "Đóng" : "Close", null);
                if (LocketSentPhoto.canSave(bytes)) {
                    dialog.setPositiveButton(vi ? "Lưu" : "Save", (d, which) -> {
                        LocketSentPhoto.save(activity.getApplicationContext(), bytes);
                        toast(activity, "Pictures/Locket");
                    });
                }
                dialog.show();
            });
        }, "kx-avatar").start();
    }

    private static byte[] download(String address) {
        HttpURLConnection connection = null;
        try {
            connection = (HttpURLConnection) new URL(address).openConnection();
            connection.setConnectTimeout(10_000);
            connection.setReadTimeout(10_000);
            if (connection.getResponseCode() != 200) return null;
            try (InputStream in = connection.getInputStream()) {
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                byte[] chunk = new byte[16 * 1024];
                for (int count; (count = in.read(chunk)) >= 0; ) {
                    if (out.size() + count > MAX_AVATAR_BYTES) return null;
                    out.write(chunk, 0, count);
                }
                return out.toByteArray();
            }
        } catch (IOException | RuntimeException unavailable) {
            return null;
        } finally {
            if (connection != null) connection.disconnect();
        }
    }

    private static void toast(Activity activity, String message) {
        Toast.makeText(activity, message, Toast.LENGTH_SHORT).show();
    }
}
