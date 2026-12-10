/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.chat;

/**
 * Typed access to Zalo's obfuscated ChatInfo ("Options" / right menu) classes. Every body here is a
 * placeholder: the shared ChatInfo rows patch replaces each one with smali that uses the members it
 * resolved from fingerprints (the option list builder {@code fc1}, the option row model {@code e04},
 * the action strip {@code f04}, the conversation), so no reflection on obfuscated names is needed at
 * runtime. A placeholder that survives means the patch did not run; callers treat the defaults as
 * "unknown" and add nothing.
 *
 * <p>All methods may throw (ClassCastException, NullPointerException); callers wrap them.
 */
public final class ChatInfoBridge {
    private ChatInfoBridge() { }

    /** The conversation the option list builder shows ({@code fc1.f.h}), or null. */
    public static Object conversation(Object builder) {
        return null;
    }

    /** The conversation uid ({@code Conversation.b}): a user id or {@code group_<id>}. */
    public static String conversationId(Object conversation) {
        return null;
    }

    /** Display name of a conversation ({@code Conversation.c()}): the alias for users, the name for groups. */
    public static String conversationName(Object conversation) {
        return null;
    }

    /**
     * The ChatInfo type the builder was chosen for ({@code ChatInfoView.N1}): 1 user, 2 group, 3 OA,
     * 4 My Documents, 6 disbanded group; -1 when unknown.
     */
    public static int chatType(Object builder) {
        return -1;
    }

    /** Option id ({@code e04.b}) of a list item, or -1 when it is not an option row. */
    public static int optionId(Object item) {
        return -1;
    }

    /** True for the horizontal action strip ({@code f04}). */
    public static boolean isStrip(Object item) {
        return false;
    }

    /**
     * New option row ({@code e04(id, icon, divider, title)}), with a subtitle (empty for none), an icon tint
     * attribute (0 keeps the drawable's colours) and, when {@code switchShown}, a switch set to {@code checked}.
     */
    public static Object newRow(int id, int icon, int tintAttr, String title, String subtitle, boolean switchShown,
            boolean checked) {
        return null;
    }

    /** The builder's scroll-to row index ({@code fc1.k}); -1 when none. */
    public static int scrollIndex(Object builder) {
        return -1;
    }

    public static void setScrollIndex(Object builder, int index) {
    }

    /** Rebuilds the option list ({@code ChatInfoView.F1()}, posted to the main thread). */
    public static void refresh(Object builder) {
    }
}
