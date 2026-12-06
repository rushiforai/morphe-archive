/*
 * Copyright 2026 wchill, IMXEren.
 * https://github.com/wchill/patcheddit
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */

package app.mix.patches.reddit.sync.upstream.wchill.fix.user

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

internal val userEndpointFingerprints = listOf(
    Fingerprint(
        strings = listOf("https://oauth.reddit.com/u/"),
        custom = { _, classDef ->
            classDef.sourceFile in setOf(
                "OAuthFriendRequest.java",
                "OAuthUnfriendRequest.java",
            )
        }
    ),
    Fingerprint(
        strings = listOf("u/"),
        custom = { _, classDef ->
            classDef.sourceFile in setOf(
                "OAuthUserInfoRequest.java",
                "OAuthUserIdRequest.java",
                "OAuthSubredditInfoRequest.java",
            )
        }
    )
)
