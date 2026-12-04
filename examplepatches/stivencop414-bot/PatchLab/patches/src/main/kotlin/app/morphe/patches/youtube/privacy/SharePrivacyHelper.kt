package app.morphe.patches.youtube.privacy

import app.morphe.util.assembleSmaliClassesToDex
import java.io.InputStream

internal const val SHARE_PRIVACY_HELPER_DESCRIPTOR = "Lapp/patchlab/privacy/SharePrivacyHelper;"

private val SHARE_PRIVACY_HELPER_SMALI = """
.class public final Lapp/patchlab/privacy/SharePrivacyHelper;
.super Ljava/lang/Object;
.source "SharePrivacyHelper.java"


# direct methods
.method private constructor <init>()V
    .locals 0

    .line 4
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public static sanitizeCharSequence(Ljava/lang/CharSequence;)Ljava/lang/CharSequence;
    .locals 2

    .line 7
    if-nez p0, :cond_4

    const/4 p0, 0x0

    return-object p0

    .line 8
    :cond_4
    invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    move-result-object v0

    .line 9
    invoke-static {v0}, Lapp/patchlab/privacy/SharePrivacyHelper;->sanitizeShareText(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v1

    .line 10
    invoke-virtual {v1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v0

    if-eqz v0, :cond_13

    goto :goto_14

    :cond_13
    move-object p0, v1

    :goto_14
    return-object p0
.end method

.method public static sanitizeShareText(Ljava/lang/String;)Ljava/lang/String;
    .locals 14

    invoke-static {}, Lapp/patchlab/settings/PatchLabPrefs;->isCleanShareLinks()Z

    move-result v0

    if-nez v0, :cond_clean_enabled

    return-object p0

    :cond_clean_enabled
    .line 14
    if-eqz p0, :cond_d1

    invoke-virtual {p0}, Ljava/lang/String;->isEmpty()Z

    move-result v0

    if-eqz v0, :cond_a

    goto/16 :goto_d1

    .line 15
    :cond_a
    const-string v0, "youtu.be/"

    invoke-virtual {p0, v0}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    move-result v1

    const-string v2, "youtube.com/"

    if-nez v1, :cond_1b

    invoke-virtual {p0, v2}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    move-result v1

    if-nez v1, :cond_1b

    .line 16
    return-object p0

    .line 18
    :cond_1b
    new-instance v1, Ljava/lang/StringBuilder;

    invoke-virtual {p0}, Ljava/lang/String;->length()I

    move-result v3

    invoke-direct {v1, v3}, Ljava/lang/StringBuilder;-><init>(I)V

    .line 19
    invoke-virtual {p0}, Ljava/lang/String;->length()I

    move-result v3

    .line 20
    const/4 v4, 0x0

    move v5, v4

    .line 21
    :goto_2a
    if-ge v5, v3, :cond_cc

    .line 22
    const/16 v6, 0x3f

    invoke-virtual {p0, v6, v5}, Ljava/lang/String;->indexOf(II)I

    move-result v7

    .line 23
    const-string v8, "http"

    invoke-virtual {p0, v8, v5}, Ljava/lang/String;->indexOf(Ljava/lang/String;I)I

    move-result v8

    .line 24
    if-gez v7, :cond_3f

    .line 25
    invoke-virtual {v1, p0, v5, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/CharSequence;II)Ljava/lang/StringBuilder;

    .line 26
    goto/16 :goto_cc

    .line 29
    :cond_3f
    add-int/lit8 v9, v7, 0x1

    move v10, v9

    .line 30
    :goto_42
    if-ge v10, v3, :cond_51

    invoke-virtual {p0, v10}, Ljava/lang/String;->charAt(I)C

    move-result v11

    invoke-static {v11}, Ljava/lang/Character;->isWhitespace(C)Z

    move-result v11

    if-nez v11, :cond_51

    .line 31
    add-int/lit8 v10, v10, 0x1

    goto :goto_42

    .line 34
    :cond_51
    if-lt v8, v5, :cond_56

    if-ge v8, v7, :cond_56

    goto :goto_57

    :cond_56
    move v8, v5

    .line 35
    :goto_57
    invoke-virtual {p0, v8, v7}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    move-result-object v8

    .line 36
    invoke-virtual {v8, v0}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    move-result v11

    if-nez v11, :cond_6c

    invoke-virtual {v8, v2}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    move-result v8

    if-nez v8, :cond_6c

    .line 37
    invoke-virtual {v1, p0, v5, v10}, Ljava/lang/StringBuilder;->append(Ljava/lang/CharSequence;II)Ljava/lang/StringBuilder;

    .line 38
    nop

    .line 39
    goto :goto_c9

    .line 41
    :cond_6c
    invoke-virtual {v1, p0, v5, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/CharSequence;II)Ljava/lang/StringBuilder;

    .line 42
    invoke-virtual {p0, v9, v10}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    move-result-object v5

    .line 43
    const-string v7, "&"

    invoke-virtual {v5, v7}, Ljava/lang/String;->split(Ljava/lang/String;)[Ljava/lang/String;

    move-result-object v5

    .line 44
    nop

    .line 45
    array-length v7, v5

    const/4 v8, 0x1

    move v9, v4

    :goto_7d
    if-ge v9, v7, :cond_c7

    aget-object v11, v5, v9

    .line 46
    invoke-virtual {v11}, Ljava/lang/String;->isEmpty()Z

    move-result v12

    if-eqz v12, :cond_88

    goto :goto_c4

    .line 47
    :cond_88
    const/16 v12, 0x3d

    invoke-virtual {v11, v12}, Ljava/lang/String;->indexOf(I)I

    move-result v12

    .line 48
    if-ltz v12, :cond_95

    invoke-virtual {v11, v4, v12}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    move-result-object v12

    goto :goto_96

    :cond_95
    move-object v12, v11

    .line 49
    :goto_96
    const-string v13, "si"

    invoke-virtual {v13, v12}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v13

    if-nez v13, :cond_c4

    const-string v13, "pp"

    invoke-virtual {v13, v12}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v13

    if-nez v13, :cond_c4

    const-string v13, "feature"

    invoke-virtual {v13, v12}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v13

    if-nez v13, :cond_c4

    const-string v13, "utm_"

    invoke-virtual {v12, v13}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    move-result v12

    if-eqz v12, :cond_b7

    .line 50
    goto :goto_c4

    .line 52
    :cond_b7
    if-eqz v8, :cond_bb

    move v8, v6

    goto :goto_bd

    :cond_bb
    const/16 v8, 0x26

    :goto_bd
    invoke-virtual {v1, v8}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 53
    invoke-virtual {v1, v11}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 54
    move v8, v4

    .line 45
    :cond_c4
    :goto_c4
    add-int/lit8 v9, v9, 0x1

    goto :goto_7d

    .line 56
    :cond_c7
    nop

    .line 57
    nop

    .line 21
    :goto_c9
    move v5, v10

    goto/16 :goto_2a

    .line 58
    :cond_cc
    :goto_cc
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p0

    return-object p0

    .line 14
    :cond_d1
    :goto_d1
    return-object p0
.end method
""".trimIndent()


internal const val REDIRECT_UNWRAP_HELPER_DESCRIPTOR = "Lapp/patchlab/privacy/RedirectUnwrapHelper;"

private val REDIRECT_UNWRAP_HELPER_SMALI = """
.class public final Lapp/patchlab/privacy/RedirectUnwrapHelper;
.super Ljava/lang/Object;
.source "RedirectUnwrapHelper.java"


# direct methods
.method private constructor <init>()V
    .locals 0

    .line 9
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public static unwrapRedirectUri(Landroid/net/Uri;)Landroid/net/Uri;
    .locals 3

    .line 12
    if-eqz p0, :cond_63

    invoke-static {}, Lapp/patchlab/settings/PatchLabPrefs;->isBypassRedirect()Z

    move-result v0

    if-nez v0, :cond_9

    goto :goto_63

    .line 14
    :cond_9
    :try_start_9
    invoke-virtual {p0}, Landroid/net/Uri;->getHost()Ljava/lang/String;

    move-result-object v0

    .line 15
    invoke-virtual {p0}, Landroid/net/Uri;->getPath()Ljava/lang/String;

    move-result-object v1

    .line 16
    if-eqz v0, :cond_61

    if-eqz v1, :cond_61

    const-string v2, "/redirect"

    invoke-virtual {v2, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v1

    if-eqz v1, :cond_61

    .line 17
    sget-object v1, Ljava/util/Locale;->US:Ljava/util/Locale;

    invoke-virtual {v0, v1}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;

    move-result-object v0

    .line 18
    const-string v1, "youtube.com"

    invoke-virtual {v1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v1

    if-nez v1, :cond_43

    const-string v1, ".youtube.com"

    .line 19
    invoke-virtual {v0, v1}, Ljava/lang/String;->endsWith(Ljava/lang/String;)Z

    move-result v1

    if-nez v1, :cond_43

    const-string v1, "youtu.be"

    .line 20
    invoke-virtual {v1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v1

    if-nez v1, :cond_43

    const-string v1, ".youtu.be"

    .line 21
    invoke-virtual {v0, v1}, Ljava/lang/String;->endsWith(Ljava/lang/String;)Z

    move-result v0

    if-eqz v0, :cond_61

    .line 22
    :cond_43
    const-string v0, "q"

    invoke-virtual {p0, v0}, Landroid/net/Uri;->getQueryParameter(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v0

    .line 23
    if-eqz v0, :cond_61

    const-string v1, "http://"

    invoke-virtual {v0, v1}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    move-result v1

    if-nez v1, :cond_5b

    const-string v1, "https://"

    invoke-virtual {v0, v1}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    move-result v1

    if-eqz v1, :cond_61

    .line 24
    :cond_5b
    invoke-static {v0}, Landroid/net/Uri;->parse(Ljava/lang/String;)Landroid/net/Uri;

    move-result-object p0

    :try_end_9
    .catchall {:try_start_9 .. :try_end_9} :catchall_60

    return-object p0

    .line 28
    :catchall_60
    move-exception v0

    :cond_61
    nop

    .line 29
    return-object p0

    .line 12
    :cond_63
    :goto_63
    return-object p0
.end method
""".trimIndent()

internal fun sharePrivacyHelperDex(): InputStream =
    assembleSmaliClassesToDex(SHARE_PRIVACY_HELPER_SMALI, REDIRECT_UNWRAP_HELPER_SMALI)
