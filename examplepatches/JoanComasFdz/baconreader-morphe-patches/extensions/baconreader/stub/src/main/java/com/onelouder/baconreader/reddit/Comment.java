// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

package com.onelouder.baconreader.reddit;

public class Comment extends Message {
    public int depth;
    /** Whether the logged-in user blocked its author, as Reddit says (author_is_blocked). */
    public boolean author_is_blocked;
}
