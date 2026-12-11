package app.morphe.patches.youtube.sponsorblock

import app.morphe.util.assembleSmaliClassesToDex
import java.io.InputStream

internal const val SPONSORBLOCK_HELPER_DESCRIPTOR = "Lapp/patchlab/sponsorblock/SponsorBlockHelper;"

private val SPONSORBLOCK_HELPER_SMALI = """
.class public final Lapp/patchlab/sponsorblock/SponsorBlockHelper;
.super Ljava/lang/Object;
.source "SponsorBlockHelper.java"

# interfaces
.implements Ljava/lang/Runnable;


# static fields
.field private static final CACHE:Ljava/util/concurrent/ConcurrentHashMap;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Ljava/util/concurrent/ConcurrentHashMap<",
            "Ljava/lang/String;",
            "[J>;"
        }
    .end annotation
.end field

.field private static final EXECUTOR:Ljava/util/concurrent/ExecutorService;

.field private static final IN_FLIGHT:Ljava/util/concurrent/ConcurrentHashMap;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Ljava/util/concurrent/ConcurrentHashMap<",
            "Ljava/lang/String;",
            "Ljava/lang/Boolean;",
            ">;"
        }
    .end annotation
.end field

# videoId -> SystemClock.elapsedRealtime() of the last fetch attempt.
.field private static final LAST_ATTEMPT:Ljava/util/concurrent/ConcurrentHashMap;

.field private static final TAG:Ljava/lang/String; = "PatchLab-SB"

.field private static volatile lastLoopElapsed:J

.field private static volatile lastLoopVideoId:Ljava/lang/String;

.field private static volatile lastSkipElapsed:J

.field private static volatile lastSkipEndMs:J

.field private static volatile lastToastMessage:Ljava/lang/String;

.field private static volatile lastVideoId:Ljava/lang/String;


# instance fields
.field private final arg:Ljava/lang/String;

.field private final mode:I


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 25
    new-instance v0, Ljava/util/concurrent/ConcurrentHashMap;

    invoke-direct {v0}, Ljava/util/concurrent/ConcurrentHashMap;-><init>()V

    sput-object v0, Lapp/patchlab/sponsorblock/SponsorBlockHelper;->CACHE:Ljava/util/concurrent/ConcurrentHashMap;

    .line 26
    new-instance v0, Ljava/util/concurrent/ConcurrentHashMap;

    invoke-direct {v0}, Ljava/util/concurrent/ConcurrentHashMap;-><init>()V

    sput-object v0, Lapp/patchlab/sponsorblock/SponsorBlockHelper;->IN_FLIGHT:Ljava/util/concurrent/ConcurrentHashMap;

    new-instance v0, Ljava/util/concurrent/ConcurrentHashMap;

    invoke-direct {v0}, Ljava/util/concurrent/ConcurrentHashMap;-><init>()V

    sput-object v0, Lapp/patchlab/sponsorblock/SponsorBlockHelper;->LAST_ATTEMPT:Ljava/util/concurrent/ConcurrentHashMap;

    .line 27
    invoke-static {}, Ljava/util/concurrent/Executors;->newCachedThreadPool()Ljava/util/concurrent/ExecutorService;

    move-result-object v0

    sput-object v0, Lapp/patchlab/sponsorblock/SponsorBlockHelper;->EXECUTOR:Ljava/util/concurrent/ExecutorService;

    .line 30
    const-wide/16 v0, -0x1

    sput-wide v0, Lapp/patchlab/sponsorblock/SponsorBlockHelper;->lastSkipEndMs:J

    .line 31
    const-wide/16 v0, 0x0

    sput-wide v0, Lapp/patchlab/sponsorblock/SponsorBlockHelper;->lastSkipElapsed:J

    .line 32
    const-string v2, "SponsorBlock: segmento omitido"

    sput-object v2, Lapp/patchlab/sponsorblock/SponsorBlockHelper;->lastToastMessage:Ljava/lang/String;

    .line 35
    sput-wide v0, Lapp/patchlab/sponsorblock/SponsorBlockHelper;->lastLoopElapsed:J

    return-void
.end method

.method private constructor <init>(ILjava/lang/String;)V
    .locals 0

    .line 40
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 41
    iput p1, p0, Lapp/patchlab/sponsorblock/SponsorBlockHelper;->mode:I

    .line 42
    iput-object p2, p0, Lapp/patchlab/sponsorblock/SponsorBlockHelper;->arg:Ljava/lang/String;

    .line 43
    return-void
.end method

.method private static categoryCode(Ljava/lang/String;)I
    .locals 2

    .line 55
    const-string v0, "sponsor"

    invoke-virtual {v0, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v0

    const/4 v1, 0x0

    if-eqz v0, :cond_a

    return v1

    .line 56
    :cond_a
    const-string v0, "selfpromo"

    invoke-virtual {v0, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v0

    if-eqz v0, :cond_14

    const/4 p0, 0x1

    return p0

    .line 57
    :cond_14
    const-string v0, "interaction"

    invoke-virtual {v0, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v0

    if-eqz v0, :cond_1e

    const/4 p0, 0x2

    return p0

    .line 58
    :cond_1e
    const-string v0, "intro"

    invoke-virtual {v0, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v0

    if-eqz v0, :cond_28

    const/4 p0, 0x3

    return p0

    .line 59
    :cond_28
    const-string v0, "outro"

    invoke-virtual {v0, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v0

    if-eqz v0, :cond_32

    const/4 p0, 0x4

    return p0

    .line 60
    :cond_32
    const-string v0, "preview"

    invoke-virtual {v0, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v0

    if-eqz v0, :cond_3c

    const/4 p0, 0x5

    return p0

    .line 61
    :cond_3c
    const-string v0, "music_offtopic"

    invoke-virtual {v0, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v0

    if-eqz v0, :cond_46

    const/4 p0, 0x6

    return p0

    .line 62
    :cond_46
    const-string v0, "filler"

    invoke-virtual {v0, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result p0

    if-eqz p0, :cond_50

    const/4 p0, 0x7

    return p0

    .line 63
    :cond_50
    return v1
.end method

.method public static checkLoopMs(Ljava/lang/String;JJ)J
    .locals 7

    .line 197
    invoke-static {}, Lapp/patchlab/settings/PatchLabPrefs;->isLoopVideo()Z

    move-result v0

    const-wide/16 v1, -0x1

    if-eqz v0, :cond_3a

    if-eqz p0, :cond_3a

    .line 198
    invoke-virtual {p0}, Ljava/lang/String;->isEmpty()Z

    move-result v0

    if-nez v0, :cond_3a

    const-wide/16 v3, 0x5dc

    cmp-long v0, p3, v3

    if-lez v0, :cond_3a

    const-wide/16 v5, 0x1c2

    sub-long/2addr p3, v5

    cmp-long p1, p1, p3

    if-gez p1, :cond_1e

    goto :goto_3a

    .line 203
    :cond_1e
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    move-result-wide p1

    .line 204
    sget-object p3, Lapp/patchlab/sponsorblock/SponsorBlockHelper;->lastLoopVideoId:Ljava/lang/String;

    invoke-virtual {p0, p3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result p3

    if-eqz p3, :cond_33

    sget-wide p3, Lapp/patchlab/sponsorblock/SponsorBlockHelper;->lastLoopElapsed:J

    sub-long p3, p1, p3

    cmp-long p3, p3, v3

    if-gez p3, :cond_33

    .line 205
    return-wide v1

    .line 207
    :cond_33
    sput-object p0, Lapp/patchlab/sponsorblock/SponsorBlockHelper;->lastLoopVideoId:Ljava/lang/String;

    .line 208
    sput-wide p1, Lapp/patchlab/sponsorblock/SponsorBlockHelper;->lastLoopElapsed:J

    .line 209
    const-wide/16 p0, 0x0

    return-wide p0

    .line 201
    :cond_3a
    :goto_3a
    return-wide v1
.end method

.method public static checkProgressMs(Ljava/lang/String;JJ)J
    .locals 4

    .line 213
    invoke-static {p0, p1, p2}, Lapp/patchlab/sponsorblock/SponsorBlockHelper;->checkSkipMs(Ljava/lang/String;J)J

    move-result-wide v0

    .line 214
    const-wide/16 v2, 0x0

    cmp-long v2, v0, v2

    if-ltz v2, :cond_b

    return-wide v0

    .line 215
    :cond_b
    invoke-static {p0, p1, p2, p3, p4}, Lapp/patchlab/sponsorblock/SponsorBlockHelper;->checkLoopMs(Ljava/lang/String;JJ)J

    move-result-wide p0

    return-wide p0
.end method

.method public static checkSkipMs(Ljava/lang/String;J)J
    .locals 12

    .line 161
    const-string v0, "sb_enabled"

    const/4 v1, 0x1

    invoke-static {v0, v1}, Lapp/patchlab/settings/PatchLabPrefs;->isEnabled(Ljava/lang/String;Z)Z

    move-result v0

    const-wide/16 v2, -0x1

    if-eqz v0, :cond_9a

    if-eqz p0, :cond_9a

    .line 162
    invoke-virtual {p0}, Ljava/lang/String;->isEmpty()Z

    move-result v0

    if-nez v0, :cond_9a

    const-wide/16 v4, 0x0

    cmp-long v0, p1, v4

    if-gez v0, :cond_1b

    goto/16 :goto_9a

    .line 165
    :cond_1b
    sget-object v0, Lapp/patchlab/sponsorblock/SponsorBlockHelper;->CACHE:Ljava/util/concurrent/ConcurrentHashMap;

    invoke-virtual {v0, p0}, Ljava/util/concurrent/ConcurrentHashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v0

    check-cast v0, [J

    .line 166
    if-nez v0, :cond_29

    .line 167
    invoke-static {p0}, Lapp/patchlab/sponsorblock/SponsorBlockHelper;->prefetch(Ljava/lang/String;)V

    .line 168
    return-wide v2

    .line 170
    :cond_29
    const/4 v4, 0x0

    :goto_2a
    add-int/lit8 v5, v4, 0x2

    array-length v6, v0

    if-ge v5, v6, :cond_99

    .line 171
    aget-wide v6, v0, v4

    .line 172
    add-int/lit8 v8, v4, 0x1

    aget-wide v8, v0, v8

    .line 173
    aget-wide v10, v0, v5

    long-to-int v5, v10

    .line 174
    invoke-static {v5}, Lapp/patchlab/sponsorblock/SponsorBlockHelper;->isCategoryEnabled(I)Z

    move-result v10

    if-nez v10, :cond_3f

    goto :goto_96

    .line 175
    :cond_3f
    cmp-long v6, p1, v6

    if-ltz v6, :cond_96

    const-wide/16 v6, 0x190

    sub-long v6, v8, v6

    cmp-long v6, p1, v6

    if-gez v6, :cond_96

    .line 176
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    move-result-wide p1

    .line 177
    sget-object v0, Lapp/patchlab/sponsorblock/SponsorBlockHelper;->lastVideoId:Ljava/lang/String;

    invoke-virtual {p0, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v0

    if-eqz v0, :cond_70

    sget-wide v6, Lapp/patchlab/sponsorblock/SponsorBlockHelper;->lastSkipEndMs:J

    sub-long v6, v8, v6

    .line 178
    invoke-static {v6, v7}, Ljava/lang/Math;->abs(J)J

    move-result-wide v6

    const-wide/16 v10, 0x1f4

    cmp-long v0, v6, v10

    if-gez v0, :cond_70

    sget-wide v6, Lapp/patchlab/sponsorblock/SponsorBlockHelper;->lastSkipElapsed:J

    sub-long v6, p1, v6

    const-wide/16 v10, 0x5dc

    cmp-long v0, v6, v10

    if-gez v0, :cond_70

    .line 180
    return-wide v2

    .line 182
    :cond_70
    sput-object p0, Lapp/patchlab/sponsorblock/SponsorBlockHelper;->lastVideoId:Ljava/lang/String;

    .line 183
    sput-wide v8, Lapp/patchlab/sponsorblock/SponsorBlockHelper;->lastSkipEndMs:J

    .line 184
    sput-wide p1, Lapp/patchlab/sponsorblock/SponsorBlockHelper;->lastSkipElapsed:J

    .line 185
    const-string p0, "sb_toast"

    invoke-static {p0, v1}, Lapp/patchlab/settings/PatchLabPrefs;->isEnabled(Ljava/lang/String;Z)Z

    move-result p0

    if-eqz p0, :cond_95

    .line 186
    invoke-static {v5}, Lapp/patchlab/sponsorblock/SponsorBlockHelper;->toastTextForCategory(I)Ljava/lang/String;

    move-result-object p0

    .line 187
    sput-object p0, Lapp/patchlab/sponsorblock/SponsorBlockHelper;->lastToastMessage:Ljava/lang/String;

    .line 188
    new-instance p1, Landroid/os/Handler;

    invoke-static {}, Landroid/os/Looper;->getMainLooper()Landroid/os/Looper;

    move-result-object p2

    invoke-direct {p1, p2}, Landroid/os/Handler;-><init>(Landroid/os/Looper;)V

    new-instance p2, Lapp/patchlab/sponsorblock/SponsorBlockHelper;

    invoke-direct {p2, v1, p0}, Lapp/patchlab/sponsorblock/SponsorBlockHelper;-><init>(ILjava/lang/String;)V

    invoke-virtual {p1, p2}, Landroid/os/Handler;->post(Ljava/lang/Runnable;)Z

    .line 190
    :cond_95
    return-wide v8

    .line 170
    :cond_96
    :goto_96
    add-int/lit8 v4, v4, 0x3

    goto :goto_2a

    .line 193
    :cond_99
    return-wide v2

    .line 163
    :cond_9a
    :goto_9a
    return-wide v2
.end method

.method private static isCategoryEnabled(I)Z
    .locals 2

    .line 81
    const/4 v0, 0x1

    const/4 v1, 0x0

    if-nez p0, :cond_a

    const-string p0, "sb_sponsor"

    invoke-static {p0, v0}, Lapp/patchlab/settings/PatchLabPrefs;->isEnabled(Ljava/lang/String;Z)Z

    move-result p0

    return p0

    .line 82
    :cond_a
    if-ne p0, v0, :cond_13

    const-string p0, "sb_selfpromo"

    invoke-static {p0, v0}, Lapp/patchlab/settings/PatchLabPrefs;->isEnabled(Ljava/lang/String;Z)Z

    move-result p0

    return p0

    .line 83
    :cond_13
    const/4 v0, 0x2

    if-ne p0, v0, :cond_1d

    const-string p0, "sb_interaction"

    invoke-static {p0, v1}, Lapp/patchlab/settings/PatchLabPrefs;->isEnabled(Ljava/lang/String;Z)Z

    move-result p0

    return p0

    .line 84
    :cond_1d
    const/4 v0, 0x4

    if-ne p0, v0, :cond_24

    const-string p0, "sb_outro"

    invoke-static {p0, v1}, Lapp/patchlab/settings/PatchLabPrefs;->isEnabled(Ljava/lang/String;Z)Z

    move-result p0

    return p0

    .line 85
    :cond_24
    const/4 v0, 0x6

    if-ne p0, v0, :cond_2b

    const-string p0, "sb_music_offtopic"

    invoke-static {p0, v1}, Lapp/patchlab/settings/PatchLabPrefs;->isEnabled(Ljava/lang/String;Z)Z

    move-result p0

    return p0

    .line 86
    :cond_2b
    const-string p0, "sb_intro"

    invoke-static {p0, v1}, Lapp/patchlab/settings/PatchLabPrefs;->isEnabled(Ljava/lang/String;Z)Z

    move-result p0

    return p0
.end method

.method public static prefetch(Ljava/lang/String;)V
    .locals 3

    .line 153
    if-eqz p0, :cond_32

    invoke-virtual {p0}, Ljava/lang/String;->isEmpty()Z

    move-result v0

    if-nez v0, :cond_32

    sget-object v0, Lapp/patchlab/sponsorblock/SponsorBlockHelper;->CACHE:Ljava/util/concurrent/ConcurrentHashMap;

    invoke-virtual {v0, p0}, Ljava/util/concurrent/ConcurrentHashMap;->containsKey(Ljava/lang/Object;)Z

    move-result v1

    if-eqz v1, :cond_11

    goto :goto_32

    .line 154
    :cond_11
    invoke-virtual {v0}, Ljava/util/concurrent/ConcurrentHashMap;->size()I

    move-result v1

    const/16 v2, 0x40

    if-le v1, v2, :cond_1c

    invoke-virtual {v0}, Ljava/util/concurrent/ConcurrentHashMap;->clear()V

    .line 155
    :cond_1c
    # Failed fetches (other than 404) are not cached, and this is called on every progress update,
    # so wait between attempts for the same video instead of sending a request each time.
    invoke-static {p0}, Lapp/patchlab/sponsorblock/SponsorBlockHelper;->shouldThrottleFetch(Ljava/lang/String;)Z

    move-result v0

    if-nez v0, :cond_31

    sget-object v0, Lapp/patchlab/sponsorblock/SponsorBlockHelper;->IN_FLIGHT:Ljava/util/concurrent/ConcurrentHashMap;

    sget-object v1, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    invoke-virtual {v0, p0, v1}, Ljava/util/concurrent/ConcurrentHashMap;->putIfAbsent(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v0

    if-nez v0, :cond_31

    .line 156
    sget-object v0, Lapp/patchlab/sponsorblock/SponsorBlockHelper;->EXECUTOR:Ljava/util/concurrent/ExecutorService;

    new-instance v1, Lapp/patchlab/sponsorblock/SponsorBlockHelper;

    const/4 v2, 0x0

    invoke-direct {v1, v2, p0}, Lapp/patchlab/sponsorblock/SponsorBlockHelper;-><init>(ILjava/lang/String;)V

    invoke-interface {v0, v1}, Ljava/util/concurrent/ExecutorService;->execute(Ljava/lang/Runnable;)V

    .line 158
    :cond_31
    return-void

    .line 153
    :cond_32
    :goto_32
    return-void
.end method

# Returns true if a fetch for this video was started less than 30 seconds ago, otherwise records
# this attempt and returns false.
.method private static shouldThrottleFetch(Ljava/lang/String;)Z
    .locals 6

    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    move-result-wide v0

    sget-object v2, Lapp/patchlab/sponsorblock/SponsorBlockHelper;->LAST_ATTEMPT:Ljava/util/concurrent/ConcurrentHashMap;

    invoke-virtual {v2, p0}, Ljava/util/concurrent/ConcurrentHashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v3

    check-cast v3, Ljava/lang/Long;

    if-eqz v3, :allow_fetch

    invoke-virtual {v3}, Ljava/lang/Long;->longValue()J

    move-result-wide v4

    sub-long v4, v0, v4

    const-wide/16 v2, 0x7530

    cmp-long v2, v4, v2

    if-gez v2, :allow_fetch

    const/4 v2, 0x1

    return v2

    :allow_fetch
    sget-object v2, Lapp/patchlab/sponsorblock/SponsorBlockHelper;->LAST_ATTEMPT:Ljava/util/concurrent/ConcurrentHashMap;

    invoke-virtual {v2}, Ljava/util/concurrent/ConcurrentHashMap;->size()I

    move-result v3

    const/16 v4, 0x80

    if-le v3, v4, :record_attempt

    invoke-virtual {v2}, Ljava/util/concurrent/ConcurrentHashMap;->clear()V

    :record_attempt
    invoke-static {v0, v1}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    move-result-object v3

    invoke-virtual {v2, p0, v3}, Ljava/util/concurrent/ConcurrentHashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    const/4 v2, 0x0

    return v2
.end method

# The first four hex digits of the SHA-256 hash of the video id.
.method private static hashPrefix(Ljava/lang/String;)Ljava/lang/String;
    .locals 3

    const-string v0, "SHA-256"

    invoke-static {v0}, Ljava/security/MessageDigest;->getInstance(Ljava/lang/String;)Ljava/security/MessageDigest;

    move-result-object v0

    const-string v1, "UTF-8"

    invoke-virtual {p0, v1}, Ljava/lang/String;->getBytes(Ljava/lang/String;)[B

    move-result-object v1

    invoke-virtual {v0, v1}, Ljava/security/MessageDigest;->digest([B)[B

    move-result-object v0

    const/4 v1, 0x0

    aget-byte v1, v0, v1

    and-int/lit16 v1, v1, 0xff

    shl-int/lit8 v1, v1, 0x8

    const/4 v2, 0x1

    aget-byte v2, v0, v2

    and-int/lit16 v2, v2, 0xff

    or-int/2addr v1, v2

    # A leading 1 keeps the zeros of the four digits, and is then cut off.
    const/high16 v2, 0x10000

    or-int/2addr v1, v2

    invoke-static {v1}, Ljava/lang/Integer;->toHexString(I)Ljava/lang/String;

    move-result-object v1

    const/4 v2, 0x1

    invoke-virtual {v1, v2}, Ljava/lang/String;->substring(I)Ljava/lang/String;

    move-result-object v1

    return-object v1
.end method

# From the answer for a hash prefix, the segments of the video, or an empty array if it has none.
.method private static selectVideoSegments(Lorg/json/JSONArray;Ljava/lang/String;)Lorg/json/JSONArray;
    .locals 3

    const/4 v0, 0x0

    :loop_videos
    invoke-virtual {p0}, Lorg/json/JSONArray;->length()I

    move-result v1

    if-ge v0, v1, :no_segments

    invoke-virtual {p0, v0}, Lorg/json/JSONArray;->optJSONObject(I)Lorg/json/JSONObject;

    move-result-object v1

    if-eqz v1, :next_video

    const-string v2, "videoID"

    invoke-virtual {v1, v2}, Lorg/json/JSONObject;->optString(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v2

    invoke-virtual {p1, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v2

    if-eqz v2, :next_video

    const-string v2, "segments"

    invoke-virtual {v1, v2}, Lorg/json/JSONObject;->optJSONArray(Ljava/lang/String;)Lorg/json/JSONArray;

    move-result-object v1

    if-eqz v1, :no_segments

    return-object v1

    :next_video
    add-int/lit8 v0, v0, 0x1

    goto :loop_videos

    :no_segments
    new-instance v0, Lorg/json/JSONArray;

    invoke-direct {v0}, Lorg/json/JSONArray;-><init>()V

    return-object v0
.end method

.method private static resolveAppContext()Landroid/content/Context;
    .locals 5

    .line 47
    const/4 v0, 0x0

    :try_start_1
    const-string v1, "android.app.ActivityThread"

    invoke-static {v1}, Ljava/lang/Class;->forName(Ljava/lang/String;)Ljava/lang/Class;

    move-result-object v1

    .line 48
    const-string v2, "currentApplication"

    const/4 v3, 0x0

    new-array v4, v3, [Ljava/lang/Class;

    invoke-virtual {v1, v2, v4}, Ljava/lang/Class;->getMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;

    move-result-object v1

    new-array v2, v3, [Ljava/lang/Object;

    invoke-virtual {v1, v0, v2}, Ljava/lang/reflect/Method;->invoke(Ljava/lang/Object;[Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v1

    check-cast v1, Landroid/app/Application;

    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_19

    return-object v1

    .line 49
    :catchall_19
    move-exception v1

    .line 50
    return-object v0
.end method

.method private static toastTextForCategory(I)Ljava/lang/String;
    .locals 0

    .line 67
    packed-switch p0, :pswitch_data_1e

    .line 76
    const-string p0, "SponsorBlock: segmento omitido"

    return-object p0

    .line 75
    :pswitch_6    # 0x7
    const-string p0, "SponsorBlock: relleno omitido"

    return-object p0

    .line 74
    :pswitch_9    # 0x6
    const-string p0, "SponsorBlock: secci\u00f3n no musical omitida"

    return-object p0

    .line 73
    :pswitch_c    # 0x5
    const-string p0, "SponsorBlock: avance omitido"

    return-object p0

    .line 72
    :pswitch_f    # 0x4
    const-string p0, "SponsorBlock: outro omitida"

    return-object p0

    .line 71
    :pswitch_12    # 0x3
    const-string p0, "SponsorBlock: intro omitida"

    return-object p0

    .line 70
    :pswitch_15    # 0x2
    const-string p0, "SponsorBlock: recordatorio omitido"

    return-object p0

    .line 69
    :pswitch_18    # 0x1
    const-string p0, "SponsorBlock: autopromoci\u00f3n omitida"

    return-object p0

    .line 68
    :pswitch_1b    # 0x0
    const-string p0, "SponsorBlock: patrocinador omitido"

    return-object p0

    :pswitch_data_1e
    .packed-switch 0x0
        :pswitch_1b    # 0x0
        :pswitch_18    # 0x1
        :pswitch_15    # 0x2
        :pswitch_12    # 0x3
        :pswitch_f    # 0x4
        :pswitch_c    # 0x5
        :pswitch_9    # 0x6
        :pswitch_6    # 0x7
    .end packed-switch
.end method


# virtual methods
.method public run()V
    .locals 15

    .line 90
    const-string v0, "PatchLab-SB"

    iget v1, p0, Lapp/patchlab/sponsorblock/SponsorBlockHelper;->mode:I

    const/4 v2, 0x0

    const/4 v3, 0x1

    if-ne v1, v3, :cond_20

    .line 92
    :try_start_8
    invoke-static {}, Lapp/patchlab/sponsorblock/SponsorBlockHelper;->resolveAppContext()Landroid/content/Context;

    move-result-object v0

    .line 93
    if-eqz v0, :cond_1e

    .line 94
    iget-object v1, p0, Lapp/patchlab/sponsorblock/SponsorBlockHelper;->arg:Ljava/lang/String;

    if-eqz v1, :cond_13

    goto :goto_15

    :cond_13
    sget-object v1, Lapp/patchlab/sponsorblock/SponsorBlockHelper;->lastToastMessage:Ljava/lang/String;

    :goto_15
    invoke-static {v1}, Lapp/patchlab/settings/PatchLabPrefs;->tr(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v1

    invoke-static {v0, v1, v2}, Landroid/widget/Toast;->makeText(Landroid/content/Context;Ljava/lang/CharSequence;I)Landroid/widget/Toast;

    move-result-object v0

    invoke-virtual {v0}, Landroid/widget/Toast;->show()V

    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_1d

    goto :goto_1e

    .line 96
    :catchall_1d
    move-exception v0

    :cond_1e
    :goto_1e
    nop

    .line 97
    return-void

    .line 99
    :cond_20
    nop

    .line 101
    const/4 v1, 0x0

    :try_start_22
    iget-object v4, p0, Lapp/patchlab/sponsorblock/SponsorBlockHelper;->arg:Ljava/lang/String;

    new-instance v5, Ljava/lang/StringBuilder;

    invoke-direct {v5}, Ljava/lang/StringBuilder;-><init>()V

    # Asks for the segments of every video whose SHA-256 hash starts like this one's,
    # so the server does not learn which video is watched.
    const-string v6, "https://sponsor.ajay.app/api/skipSegments/"

    invoke-virtual {v5, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v5

    invoke-static {v4}, Lapp/patchlab/sponsorblock/SponsorBlockHelper;->hashPrefix(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v4

    invoke-virtual {v5, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v4

    const-string v5, "?categories=%5B%22sponsor%22%2C%22selfpromo%22%2C%22interaction%22%2C%22intro%22%2C%22outro%22%2C%22preview%22%2C%22music_offtopic%22%2C%22filler%22%5D"

    invoke-virtual {v4, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v4

    invoke-virtual {v4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v4

    .line 104
    new-instance v5, Ljava/net/URL;

    invoke-direct {v5, v4}, Ljava/net/URL;-><init>(Ljava/lang/String;)V

    invoke-static {v5}, Lapp/patchlab/youtube/net/PatchLabHttp;->openConnection(Ljava/net/URL;)Ljava/net/HttpURLConnection;

    move-result-object v4

    .line 105
    :try_end_22
    .catchall {:try_start_22 .. :try_end_22} :catchall_195

    :try_start_48
    const-string v1, "GET"

    invoke-virtual {v4, v1}, Ljava/net/HttpURLConnection;->setRequestMethod(Ljava/lang/String;)V

    .line 106
    const/16 v1, 0xfa0

    invoke-virtual {v4, v1}, Ljava/net/HttpURLConnection;->setConnectTimeout(I)V

    .line 107
    const/16 v1, 0x1388

    invoke-virtual {v4, v1}, Ljava/net/HttpURLConnection;->setReadTimeout(I)V

    .line 108
    const-string v1, "User-Agent"

    const-string v5, "PatchLab-YouTube/1.0"

    invoke-virtual {v4, v1, v5}, Ljava/net/HttpURLConnection;->setRequestProperty(Ljava/lang/String;Ljava/lang/String;)V

    .line 109
    invoke-virtual {v4}, Ljava/net/HttpURLConnection;->getResponseCode()I

    move-result v1

    .line 110
    const/16 v5, 0x194

    if-ne v1, v5, :cond_7c

    .line 111
    sget-object v1, Lapp/patchlab/sponsorblock/SponsorBlockHelper;->CACHE:Ljava/util/concurrent/ConcurrentHashMap;

    iget-object v3, p0, Lapp/patchlab/sponsorblock/SponsorBlockHelper;->arg:Ljava/lang/String;

    new-array v2, v2, [J

    invoke-virtual {v1, v3, v2}, Ljava/util/concurrent/ConcurrentHashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 147
    :try_end_48
    .catchall {:try_start_48 .. :try_end_48} :catchall_193

    sget-object v0, Lapp/patchlab/sponsorblock/SponsorBlockHelper;->IN_FLIGHT:Ljava/util/concurrent/ConcurrentHashMap;

    iget-object v1, p0, Lapp/patchlab/sponsorblock/SponsorBlockHelper;->arg:Ljava/lang/String;

    invoke-virtual {v0, v1}, Ljava/util/concurrent/ConcurrentHashMap;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 148
    if-eqz v4, :cond_7b

    invoke-virtual {v4}, Ljava/net/HttpURLConnection;->disconnect()V

    .line 112
    :cond_7b
    return-void

    .line 114
    :cond_7c
    const/16 v5, 0xc8

    if-eq v1, v5, :cond_af

    .line 115
    :try_start_80
    iget-object v2, p0, Lapp/patchlab/sponsorblock/SponsorBlockHelper;->arg:Ljava/lang/String;

    new-instance v3, Ljava/lang/StringBuilder;

    invoke-direct {v3}, Ljava/lang/StringBuilder;-><init>()V

    const-string v5, "HTTP "

    invoke-virtual {v3, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v3

    invoke-virtual {v3, v1}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    move-result-object v1

    const-string v3, " for "

    invoke-virtual {v1, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v1

    invoke-static {v0, v1}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 147
    :try_end_80
    .catchall {:try_start_80 .. :try_end_80} :catchall_193

    sget-object v0, Lapp/patchlab/sponsorblock/SponsorBlockHelper;->IN_FLIGHT:Ljava/util/concurrent/ConcurrentHashMap;

    iget-object v1, p0, Lapp/patchlab/sponsorblock/SponsorBlockHelper;->arg:Ljava/lang/String;

    invoke-virtual {v0, v1}, Ljava/util/concurrent/ConcurrentHashMap;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 148
    if-eqz v4, :cond_ae

    invoke-virtual {v4}, Ljava/net/HttpURLConnection;->disconnect()V

    .line 116
    :cond_ae
    return-void

    .line 118
    :cond_af
    :try_start_af
    new-instance v1, Ljava/io/BufferedReader;

    new-instance v5, Ljava/io/InputStreamReader;

    invoke-virtual {v4}, Ljava/net/HttpURLConnection;->getInputStream()Ljava/io/InputStream;

    move-result-object v6

    const-string v7, "UTF-8"

    invoke-direct {v5, v6, v7}, Ljava/io/InputStreamReader;-><init>(Ljava/io/InputStream;Ljava/lang/String;)V

    invoke-direct {v1, v5}, Ljava/io/BufferedReader;-><init>(Ljava/io/Reader;)V

    .line 119
    new-instance v5, Ljava/lang/StringBuilder;

    invoke-direct {v5}, Ljava/lang/StringBuilder;-><init>()V

    .line 121
    :goto_c4
    invoke-virtual {v1}, Ljava/io/BufferedReader;->readLine()Ljava/lang/String;

    move-result-object v6

    if-eqz v6, :cond_ce

    .line 122
    invoke-virtual {v5, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    goto :goto_c4

    .line 124
    :cond_ce
    invoke-virtual {v1}, Ljava/io/BufferedReader;->close()V

    .line 125
    new-instance v1, Lorg/json/JSONArray;

    invoke-virtual {v5}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v5

    invoke-direct {v1, v5}, Lorg/json/JSONArray;-><init>(Ljava/lang/String;)V

    iget-object v5, p0, Lapp/patchlab/sponsorblock/SponsorBlockHelper;->arg:Ljava/lang/String;

    invoke-static {v1, v5}, Lapp/patchlab/sponsorblock/SponsorBlockHelper;->selectVideoSegments(Lorg/json/JSONArray;Ljava/lang/String;)Lorg/json/JSONArray;

    move-result-object v1

    .line 126
    new-instance v5, Ljava/util/ArrayList;

    invoke-direct {v5}, Ljava/util/ArrayList;-><init>()V

    .line 127
    move v6, v2

    :goto_e0
    invoke-virtual {v1}, Lorg/json/JSONArray;->length()I

    move-result v7

    if-ge v6, v7, :cond_142

    .line 128
    invoke-virtual {v1, v6}, Lorg/json/JSONArray;->optJSONObject(I)Lorg/json/JSONObject;

    move-result-object v7

    .line 129
    if-nez v7, :cond_ed

    goto :goto_13f

    .line 130
    :cond_ed
    const-string v8, "segment"

    invoke-virtual {v7, v8}, Lorg/json/JSONObject;->optJSONArray(Ljava/lang/String;)Lorg/json/JSONArray;

    move-result-object v8

    .line 131
    if-eqz v8, :cond_13f

    invoke-virtual {v8}, Lorg/json/JSONArray;->length()I

    move-result v9

    const/4 v10, 0x2

    if-ge v9, v10, :cond_fd

    goto :goto_13f

    .line 132
    :cond_fd
    const-wide/high16 v9, -0x4010000000000000L

    invoke-virtual {v8, v2, v9, v10}, Lorg/json/JSONArray;->optDouble(ID)D

    move-result-wide v11

    const-wide v13, 0x408f400000000000L    # 1000.0

    mul-double/2addr v11, v13

    double-to-long v11, v11

    .line 133
    invoke-virtual {v8, v3, v9, v10}, Lorg/json/JSONArray;->optDouble(ID)D

    move-result-wide v8

    mul-double/2addr v8, v13

    double-to-long v8, v8

    .line 134
    const-wide/16 v13, 0x0

    cmp-long v10, v11, v13

    if-ltz v10, :cond_13f

    const-wide/16 v13, 0x12c

    add-long/2addr v13, v11

    cmp-long v10, v8, v13

    if-lez v10, :cond_13f

    .line 135
    invoke-static {v11, v12}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    move-result-object v10

    invoke-virtual {v5, v10}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 136
    invoke-static {v8, v9}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    move-result-object v8

    invoke-virtual {v5, v8}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 137
    const-string v8, "category"

    const-string v9, "sponsor"

    invoke-virtual {v7, v8, v9}, Lorg/json/JSONObject;->optString(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    move-result-object v7

    invoke-static {v7}, Lapp/patchlab/sponsorblock/SponsorBlockHelper;->categoryCode(Ljava/lang/String;)I

    move-result v7

    int-to-long v7, v7

    invoke-static {v7, v8}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    move-result-object v7

    invoke-virtual {v5, v7}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 127
    :cond_13f
    :goto_13f
    add-int/lit8 v6, v6, 0x1

    goto :goto_e0

    .line 140
    :cond_142
    invoke-virtual {v5}, Ljava/util/ArrayList;->size()I

    move-result v1

    new-array v3, v1, [J

    .line 141
    nop

    :goto_149
    invoke-virtual {v5}, Ljava/util/ArrayList;->size()I

    move-result v6

    if-ge v2, v6, :cond_15e

    invoke-virtual {v5, v2}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    move-result-object v6

    check-cast v6, Ljava/lang/Long;

    invoke-virtual {v6}, Ljava/lang/Long;->longValue()J

    move-result-wide v6

    aput-wide v6, v3, v2

    add-int/lit8 v2, v2, 0x1

    goto :goto_149

    .line 142
    :cond_15e
    sget-object v2, Lapp/patchlab/sponsorblock/SponsorBlockHelper;->CACHE:Ljava/util/concurrent/ConcurrentHashMap;

    iget-object v5, p0, Lapp/patchlab/sponsorblock/SponsorBlockHelper;->arg:Ljava/lang/String;

    invoke-virtual {v2, v5, v3}, Ljava/util/concurrent/ConcurrentHashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 143
    div-int/lit8 v1, v1, 0x3

    iget-object v2, p0, Lapp/patchlab/sponsorblock/SponsorBlockHelper;->arg:Ljava/lang/String;

    new-instance v3, Ljava/lang/StringBuilder;

    invoke-direct {v3}, Ljava/lang/StringBuilder;-><init>()V

    const-string v5, "Loaded "

    invoke-virtual {v3, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v3

    invoke-virtual {v3, v1}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    move-result-object v1

    const-string v3, " segments for "

    invoke-virtual {v1, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v1

    invoke-static {v0, v1}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    .line 147
    :try_end_af
    .catchall {:try_start_af .. :try_end_af} :catchall_193

    sget-object v0, Lapp/patchlab/sponsorblock/SponsorBlockHelper;->IN_FLIGHT:Ljava/util/concurrent/ConcurrentHashMap;

    iget-object v1, p0, Lapp/patchlab/sponsorblock/SponsorBlockHelper;->arg:Ljava/lang/String;

    invoke-virtual {v0, v1}, Ljava/util/concurrent/ConcurrentHashMap;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 148
    if-eqz v4, :cond_1ca

    goto :goto_1c7

    .line 144
    :catchall_193
    move-exception v1

    goto :goto_198

    :catchall_195
    move-exception v2

    move-object v4, v1

    move-object v1, v2

    .line 145
    :goto_198
    :try_start_198
    iget-object v2, p0, Lapp/patchlab/sponsorblock/SponsorBlockHelper;->arg:Ljava/lang/String;

    invoke-static {v1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    move-result-object v1

    new-instance v3, Ljava/lang/StringBuilder;

    invoke-direct {v3}, Ljava/lang/StringBuilder;-><init>()V

    const-string v5, "Fetch failed for "

    invoke-virtual {v3, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v3

    invoke-virtual {v3, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v2

    const-string v3, ": "

    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v2

    invoke-virtual {v2, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v1

    invoke-static {v0, v1}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 147
    :try_end_198
    .catchall {:try_start_198 .. :try_end_198} :catchall_1cb

    sget-object v0, Lapp/patchlab/sponsorblock/SponsorBlockHelper;->IN_FLIGHT:Ljava/util/concurrent/ConcurrentHashMap;

    iget-object v1, p0, Lapp/patchlab/sponsorblock/SponsorBlockHelper;->arg:Ljava/lang/String;

    invoke-virtual {v0, v1}, Ljava/util/concurrent/ConcurrentHashMap;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 148
    if-eqz v4, :cond_1ca

    :goto_1c7
    invoke-virtual {v4}, Ljava/net/HttpURLConnection;->disconnect()V

    .line 150
    :cond_1ca
    return-void

    .line 147
    :catchall_1cb
    move-exception v0

    sget-object v1, Lapp/patchlab/sponsorblock/SponsorBlockHelper;->IN_FLIGHT:Ljava/util/concurrent/ConcurrentHashMap;

    iget-object v2, p0, Lapp/patchlab/sponsorblock/SponsorBlockHelper;->arg:Ljava/lang/String;

    invoke-virtual {v1, v2}, Ljava/util/concurrent/ConcurrentHashMap;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 148
    if-eqz v4, :cond_1d8

    invoke-virtual {v4}, Ljava/net/HttpURLConnection;->disconnect()V

    .line 149
    :cond_1d8
    throw v0
.end method
""".trimIndent()

internal fun sponsorBlockHelperDex(): InputStream =
    assembleSmaliClassesToDex(SPONSORBLOCK_HELPER_SMALI)
