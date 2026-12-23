/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushtumblr.extension.tumblr.ui;

import android.content.Context;
import android.os.Bundle;
import android.view.View;

import androidx.annotation.Nullable;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import app.hushtumblr.extension.shared.L10n;
import app.hushtumblr.extension.shared.Utils;
import app.hushtumblr.extension.shared.diagnostics.HookStatus;
import app.hushtumblr.extension.tumblr.settings.FamilyNames;
import app.hushtumblr.extension.tumblr.settings.PatchFamily;
import app.hushtumblr.extension.tumblr.settings.Settings;
import app.hushtumblr.extension.tumblr.timeline.HushPost;
import app.hushtumblr.extension.tumblr.timeline.HushPostIds;
import app.hushtumblr.extension.tumblr.timeline.HushTrail;

/**
 * Download all photos. Long-pressing a photo in a post opens Tumblr's own menu, which can download
 * that one photo. For a post with more than one, this adds a choice at the end that saves them all
 * through {@link MediaSaves}. The post comes from the card that was pressed, just before the menu
 * is built. What the choice saves travels in the menu's own arguments, so it still works on a menu
 * Android rebuilt after Tumblr was closed in the background.
 */
public final class PhotoPress {
    /** The address of the pressed photo in the menu's arguments, Tumblr's own key. */
    static final String PRESSED = "image_url";
    static final String CHOICE = "hushtumblr_photos_choice", ADDRESSES = "hushtumblr_photos", NAMES = "hushtumblr_photo_names";

    /** The photo pressed last and what its card shows. Main thread only. */
    private static WeakReference<View> pressed = new WeakReference<>(null);
    private static WeakReference<Object> shown = new WeakReference<>(null);

    private PhotoPress() {}

    /** A photo in a post is long-pressed: [card] is what the post's card shows. */
    public static void pressed(View photo, Object card) {
        try {
            pressed = new WeakReference<>(photo);
            shown = new WeakReference<>(on() ? card : null);
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.SAVE_ALL_PHOTOS, "photo press", failure);
        }
    }

    /** The photo menu's choices, with ours last when the pressed photo's post has more than one. */
    public static String[] choices(String[] tumblrs, Bundle asked) {
        try {
            if (tumblrs == null || asked == null || !on()) return tumblrs;
            Object card = shown.get();
            Object post = card instanceof HushBlockPost ? ((HushBlockPost) card).hushBlockPost() : null;
            if (!(post instanceof HushPost)) return tumblrs;
            List<String> photos = photos((HushPost) post);
            // The full-screen viewer opens the same menu with no card, so an earlier press doesn't speak for it.
            if (photos.size() < 2 || !photos.contains(asked.getString(PRESSED))) return tumblrs;
            ArrayList<String> addresses = new ArrayList<>(), names = new ArrayList<>();
            for (String photo : photos) {
                String address = fullAddress(photo);
                addresses.add(address);
                names.add(Settings.SAVE_NAMES_BY_POST.get() ? postName((HushPost) post, address, addresses.size()) : ownName(address));
            }
            String[] choices = Arrays.copyOf(tumblrs, tumblrs.length + 1);
            choices[tumblrs.length] = L10n.f("Download all %1$d photos", photos.size());
            asked.putStringArrayList(ADDRESSES, addresses);
            asked.putStringArrayList(NAMES, names);
            asked.putInt(CHOICE, tumblrs.length);
            HookStatus.counted(FamilyNames.SAVE_ALL_PHOTOS, "choice added");
            return choices;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.SAVE_ALL_PHOTOS, "photo menu", failure);
            return tumblrs;
        }
    }

    /** Whether the choice tapped in the photo menu is ours, and then its photos are being saved. */
    public static boolean picked(int choice, Bundle asked) {
        try {
            if (asked == null || choice < 0 || asked.getInt(CHOICE, -1) != choice) return false;
            HookStatus.invoked(FamilyNames.SAVE_ALL_PHOTOS);
            List<String> addresses = asked.getStringArrayList(ADDRESSES), names = asked.getStringArrayList(NAMES);
            if (addresses == null || names == null || addresses.size() != names.size()) return true;
            List<MediaSaves.Item> items = new ArrayList<>();
            for (int i = 0; i < addresses.size(); i++) {
                items.add(new MediaSaves.Item(addresses.get(i), names.get(i), mimeType(names.get(i))));
            }
            View photo = pressed.get();
            Context context = photo == null ? Utils.getContext() : photo.getContext();
            MediaSaves.save(context, MediaSaves.Kind.PHOTOS, items);
            return true;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.SAVE_ALL_PHOTOS, "photo menu choice", failure);
            return false;
        }
    }

    /** Every photo in the post at its largest, the posts it reblogs first, as the card shows them. */
    static List<String> photos(HushPost post) {
        Set<String> photos = new LinkedHashSet<>();
        List<?> trail = post.hushTrail();
        for (Object entry : trail == null ? Collections.emptyList() : trail) {
            if (entry instanceof HushTrail) addPhotos(((HushTrail) entry).hushContent(), photos);
        }
        addPhotos(post.hushContent(), photos);
        return new ArrayList<>(photos);
    }

    private static void addPhotos(@Nullable List<?> blocks, Set<String> photos) {
        if (blocks == null) return;
        for (Object block : blocks) {
            List<?> sizes = block instanceof HushPhotoBlock ? ((HushPhotoBlock) block).hushPhotoSizes() : null;
            if (sizes == null) continue;
            // The first size with an address, which is the one Tumblr's own Download photo takes.
            for (Object size : sizes) {
                String address = size instanceof HushPhotoFile ? ((HushPhotoFile) size).hushPhotoUrl() : null;
                if (!MediaSaves.savable(address)) continue;
                photos.add(address);
                break;
            }
        }
    }

    /** Tumblr serves some photos under .pnj and .gifv, which few apps open. Its own download asks for these instead. */
    static String fullAddress(String address) {
        return address.replace(".pnj", ".png").replace(".gifv", ".gif");
    }

    /** The photo's own file name, with .jpg added when it doesn't end like a photo. */
    static String ownName(String address) {
        String name = MediaSaves.ownName(address, "tumblr_photo");
        return ending(name).isEmpty() ? name + ".jpg" : name;
    }

    /** The blog, the post and the photo's place in it, such as staff_7654321_2.png, or its own name without those. */
    static String postName(HushPost post, String address, int place) {
        String own = ownName(address), blog = post.hushBlogName();
        String id = post instanceof HushPostIds ? ((HushPostIds) post).hushPostId() : null;
        if (blog == null || id == null || !blog.matches("[A-Za-z0-9-]{1,64}") || !id.matches("[0-9]{1,20}")) return own;
        return blog + "_" + id + "_" + place + ending(own);
    }

    /** A photo's file ending with its dot, or empty for anything else. */
    private static String ending(String name) {
        String lower = name.toLowerCase(Locale.ROOT);
        for (String ending : new String[] {".jpg", ".jpeg", ".png", ".gif", ".webp"}) {
            if (lower.endsWith(ending)) return ending;
        }
        return "";
    }

    static String mimeType(String name) {
        String ending = ending(name);
        return ending.equals(".png") ? "image/png" : ending.equals(".gif") ? "image/gif"
                : ending.equals(".webp") ? "image/webp" : "image/jpeg";
    }

    private static boolean on() {
        if (!Utils.settingsReady() || !PatchFamily.Capability.PHOTO_MENU.installed()) return false;
        HookStatus.invoked(FamilyNames.SAVE_ALL_PHOTOS);
        return Settings.SAVE_ALL_PHOTOS.get();
    }

    static void forgetForTests() {
        pressed = new WeakReference<>(null);
        shown = new WeakReference<>(null);
    }
}
