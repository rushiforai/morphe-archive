// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

package io.github.joancomasfdz.patches.baconreader.layout.quotes

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.Opcode

/** A <blockquote> of a comment's or post's HTML gets a new QuoteSpan, which the method then sets over its text. */
internal object RedditSpannerBaseAppendElementInternalFingerprint : Fingerprint(
    definingClass = "Lcom/onelouder/baconreader/parser/RedditSpannerBase;",
    name = "appendElementInternal",
    returnType = "I",
    parameters = listOf(
        "Landroid/text/SpannableStringBuilder;",
        "Lcom/onelouder/baconreader/parser/RedditParser\$Element;",
    ),
    filters = listOf(
        methodCall(definingClass = "Landroid/text/style/QuoteSpan;", name = "<init>", opcode = Opcode.INVOKE_DIRECT),
    ),
)
