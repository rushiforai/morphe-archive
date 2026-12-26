package app.morphe.patches.music.settings

import app.morphe.util.assembleSmaliClassesToDex
import java.io.InputStream

internal const val PATCHLAB_MUSIC_PREFS_DESCRIPTOR = "Lapp/patchlab/music/PatchLabMusicPrefs;"
internal const val PATCHLAB_MUSIC_MENU_DESCRIPTOR = "Lapp/patchlab/music/PatchLabMusicMenu;"
internal const val PATCHLAB_MUSIC_AIDJ_DESCRIPTOR = "Lapp/patchlab/music/PatchLabMusicAiDjBridge;"

private val SMALI_CLASS_0 = """
.class public final Lapp/patchlab/music/PatchLabMusicAiDjBridge;
.super Ljava/lang/Object;
.source "PatchLabMusicAiDjBridge.java"


# static fields
.field public static final ACTION_AI_DJ_STATE:Ljava/lang/String; = "app.patchlab.music.action.AI_DJ_STATE"

.field private static final TAG:Ljava/lang/String; = "PatchLabAiDj"

.field private static volatile sDuckingRequest:Landroid/media/AudioFocusRequest;

.field private static volatile sLastAlbum:Ljava/lang/String;

.field private static volatile sLastArtist:Ljava/lang/String;

.field private static volatile sLastAvSwitchElapsedMs:J

.field private static volatile sLastDurationMs:J

.field private static volatile sLastMediaId:Ljava/lang/String;

.field private static volatile sLastPlaybackState:I

.field private static volatile sLastPositionMs:J

.field private static volatile sLastSpeed:F

.field private static volatile sLastStateUpdateElapsedMs:J

.field private static volatile sLastTitle:Ljava/lang/String;

.field private static volatile sMediaController:Landroid/media/session/MediaController;

.field private static volatile sPendingArmedElapsedMs:J

.field private static volatile sPendingExpiresElapsedMs:J

.field private static volatile sPendingFromDurationMs:J

.field private static volatile sPendingFromMediaId:Ljava/lang/String;

.field private static volatile sPendingLastSeekElapsedMs:J

.field private static volatile sPendingNewTrackSeen:Z

.field private static volatile sPendingSeekAttempts:I

.field private static volatile sPendingTargetId:Ljava/lang/String;

.field private static volatile sPendingTargetPosMs:J

.field private static volatile sPendingWasPlaying:Z

.field private static volatile sSessionRef:Ljava/lang/ref/WeakReference;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Ljava/lang/ref/WeakReference<",
            "Landroid/media/session/MediaSession;",
            ">;"
        }
    .end annotation
.end field

.field private static final sSwitchLock:Ljava/lang/Object;


# direct methods
.method static bridge synthetic -${'$'}${'$'}Nest${'$'}smmaybeApplyPendingSwitchSeek(Z)V
    .locals 0

    invoke-static {p0}, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->maybeApplyPendingSwitchSeek(Z)V

    return-void
.end method

.method static constructor <clinit>()V
    .locals 6

    const-string v0, ""

    sput-object v0, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sLastMediaId:Ljava/lang/String;

    sput-object v0, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sLastTitle:Ljava/lang/String;

    sput-object v0, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sLastArtist:Ljava/lang/String;

    sput-object v0, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sLastAlbum:Ljava/lang/String;

    const-wide/16 v1, 0x0

    sput-wide v1, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sLastDurationMs:J

    const/4 v3, 0x0

    sput v3, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sLastPlaybackState:I

    sput-wide v1, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sLastPositionMs:J

    const/high16 v4, 0x3f800000    # 1.0f

    sput v4, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sLastSpeed:F

    sput-wide v1, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sLastStateUpdateElapsedMs:J

    const/4 v4, 0x0

    sput-object v4, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sDuckingRequest:Landroid/media/AudioFocusRequest;

    new-instance v5, Ljava/lang/ref/WeakReference;

    invoke-direct {v5, v4}, Ljava/lang/ref/WeakReference;-><init>(Ljava/lang/Object;)V

    sput-object v5, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sSessionRef:Ljava/lang/ref/WeakReference;

    sput-object v4, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sMediaController:Landroid/media/session/MediaController;

    new-instance v4, Ljava/lang/Object;

    invoke-direct {v4}, Ljava/lang/Object;-><init>()V

    sput-object v4, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sSwitchLock:Ljava/lang/Object;

    sput-object v0, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sPendingTargetId:Ljava/lang/String;

    sput-object v0, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sPendingFromMediaId:Ljava/lang/String;

    sput-wide v1, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sPendingFromDurationMs:J

    const-wide/16 v4, -0x1

    sput-wide v4, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sPendingTargetPosMs:J

    sput-wide v1, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sPendingArmedElapsedMs:J

    sput-wide v1, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sPendingExpiresElapsedMs:J

    const/4 v0, 0x1

    sput-boolean v0, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sPendingWasPlaying:Z

    sput-boolean v3, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sPendingNewTrackSeen:Z

    sput v3, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sPendingSeekAttempts:I

    sput-wide v1, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sPendingLastSeekElapsedMs:J

    sput-wide v1, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sLastAvSwitchElapsedMs:J

    return-void
.end method

.method private constructor <init>()V
    .locals 0

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public static abandonDucking(Landroid/content/Context;)V
    .locals 2

    if-nez p0, :cond_3

    return-void

    :cond_3
    :try_start_3
    sget-object v0, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sDuckingRequest:Landroid/media/AudioFocusRequest;

    const/4 v1, 0x0

    sput-object v1, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sDuckingRequest:Landroid/media/AudioFocusRequest;

    if-nez v0, :cond_b

    return-void

    :cond_b
    const-string v1, "audio"

    invoke-virtual {p0, v1}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    move-result-object p0

    check-cast p0, Landroid/media/AudioManager;

    if-eqz p0, :cond_1a

    invoke-virtual {p0, v0}, Landroid/media/AudioManager;->abandonAudioFocusRequest(Landroid/media/AudioFocusRequest;)I
    :try_end_18
    .catchall {:try_start_3 .. :try_end_18} :catchall_19

    goto :goto_1a

    :catchall_19
    move-exception p0

    :cond_1a
    :goto_1a
    nop

    return-void
.end method

.method public static armPendingSwitchSeek(Ljava/lang/String;JJZ)V
    .locals 7

    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    move-result-wide v0

    sput-wide v0, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sLastAvSwitchElapsedMs:J

    sget-object v2, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sSwitchLock:Ljava/lang/Object;

    monitor-enter v2

    :try_start_9
    invoke-static {p0}, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->safeStr(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v3

    sput-object v3, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sPendingTargetId:Ljava/lang/String;

    sget-object v3, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sLastMediaId:Ljava/lang/String;

    invoke-static {v3}, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->safeStr(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v3

    sput-object v3, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sPendingFromMediaId:Ljava/lang/String;

    sget-wide v3, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sLastDurationMs:J

    sput-wide v3, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sPendingFromDurationMs:J

    const-wide/16 v3, 0x0

    invoke-static {v3, v4, p1, p2}, Ljava/lang/Math;->max(JJ)J

    move-result-wide v5

    sput-wide v5, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sPendingTargetPosMs:J

    cmp-long v5, p3, v3

    if-lez v5, :cond_28

    goto :goto_29

    :cond_28
    move-wide p3, v0

    :goto_29
    sput-wide p3, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sPendingArmedElapsedMs:J

    const-wide/16 p3, 0x3a98

    add-long/2addr v0, p3

    sput-wide v0, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sPendingExpiresElapsedMs:J

    sput-boolean p5, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sPendingWasPlaying:Z

    const/4 p3, 0x0

    sput-boolean p3, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sPendingNewTrackSeen:Z

    sput p3, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sPendingSeekAttempts:I

    sput-wide v3, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sPendingLastSeekElapsedMs:J

    monitor-exit v2
    :try_end_3a
    .catchall {:try_start_9 .. :try_end_3a} :catchall_70

    const-string p3, "PatchLabAiDj"

    new-instance p4, Ljava/lang/StringBuilder;

    invoke-direct {p4}, Ljava/lang/StringBuilder;-><init>()V

    const-string v0, "AvSwitch armed seek: target="

    invoke-virtual {p4, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p4

    invoke-virtual {p4, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p0

    const-string p4, ", posMs="

    invoke-virtual {p0, p4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p0

    invoke-virtual {p0, p1, p2}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    move-result-object p0

    const-string p4, ", playing="

    invoke-virtual {p0, p4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p0

    invoke-virtual {p0, p5}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    move-result-object p0

    invoke-virtual {p0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p0

    invoke-static {p3, p0}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    const-wide/16 p3, 0x5dc

    cmp-long p0, p1, p3

    if-ltz p0, :cond_6f

    invoke-static {}, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->schedulePendingSeekChecks()V

    :cond_6f
    return-void

    :catchall_70
    move-exception p0

    :try_start_71
    monitor-exit v2
    :try_end_72
    .catchall {:try_start_71 .. :try_end_72} :catchall_70

    throw p0
.end method

.method public static capturePositionForAvSwitch()J
    .locals 9

    invoke-static {}, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->getEstimatedPositionMs()J

    move-result-wide v0

    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    move-result-wide v2

    sget-object v4, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sSwitchLock:Ljava/lang/Object;

    monitor-enter v4

    :try_start_b
    sget-wide v5, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sPendingTargetPosMs:J

    const-wide/16 v7, 0x9c4

    cmp-long v5, v5, v7

    if-ltz v5, :cond_35

    sget-wide v5, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sPendingExpiresElapsedMs:J

    cmp-long v5, v2, v5

    if-gez v5, :cond_35

    const-wide/16 v5, 0xbb8

    cmp-long v7, v0, v5

    if-gez v7, :cond_35

    sget-boolean v0, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sPendingWasPlaying:Z

    const-wide/16 v7, 0x0

    if-eqz v0, :cond_30

    sget-wide v0, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sPendingArmedElapsedMs:J

    sub-long/2addr v2, v0

    invoke-static {v7, v8, v2, v3}, Ljava/lang/Math;->max(JJ)J

    move-result-wide v0

    invoke-static {v5, v6, v0, v1}, Ljava/lang/Math;->min(JJ)J

    move-result-wide v7

    :cond_30
    sget-wide v0, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sPendingTargetPosMs:J

    add-long/2addr v0, v7

    monitor-exit v4

    return-wide v0

    :cond_35
    monitor-exit v4

    return-wide v0

    :catchall_37
    move-exception v0

    monitor-exit v4
    :try_end_39
    .catchall {:try_start_b .. :try_end_39} :catchall_37

    throw v0
.end method

.method private static emitLocalState(Ljava/lang/String;)V
    .locals 4

    invoke-static {}, Lapp/patchlab/music/PatchLabMusicPrefs;->getAppContext()Landroid/content/Context;

    move-result-object v0

    if-nez v0, :cond_7

    return-void

    :cond_7
    :try_start_7
    new-instance v1, Landroid/content/Intent;

    const-string v2, "app.patchlab.music.action.AI_DJ_STATE"

    invoke-direct {v1, v2}, Landroid/content/Intent;-><init>(Ljava/lang/String;)V

    invoke-virtual {v0}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    move-result-object v2

    invoke-virtual {v1, v2}, Landroid/content/Intent;->setPackage(Ljava/lang/String;)Landroid/content/Intent;

    const-string v2, "event"

    invoke-virtual {v1, v2, p0}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Ljava/lang/String;)Landroid/content/Intent;

    const-string p0, "media_id"

    sget-object v2, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sLastMediaId:Ljava/lang/String;

    invoke-virtual {v1, p0, v2}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Ljava/lang/String;)Landroid/content/Intent;

    const-string p0, "title"

    sget-object v2, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sLastTitle:Ljava/lang/String;

    invoke-virtual {v1, p0, v2}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Ljava/lang/String;)Landroid/content/Intent;

    const-string p0, "artist"

    sget-object v2, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sLastArtist:Ljava/lang/String;

    invoke-virtual {v1, p0, v2}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Ljava/lang/String;)Landroid/content/Intent;

    const-string p0, "album"

    sget-object v2, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sLastAlbum:Ljava/lang/String;

    invoke-virtual {v1, p0, v2}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Ljava/lang/String;)Landroid/content/Intent;

    const-string p0, "duration_ms"

    sget-wide v2, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sLastDurationMs:J

    invoke-virtual {v1, p0, v2, v3}, Landroid/content/Intent;->putExtra(Ljava/lang/String;J)Landroid/content/Intent;

    const-string p0, "playback_state"

    sget v2, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sLastPlaybackState:I

    invoke-virtual {v1, p0, v2}, Landroid/content/Intent;->putExtra(Ljava/lang/String;I)Landroid/content/Intent;

    const-string p0, "position_ms"

    sget-wide v2, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sLastPositionMs:J

    invoke-virtual {v1, p0, v2, v3}, Landroid/content/Intent;->putExtra(Ljava/lang/String;J)Landroid/content/Intent;

    const-string p0, "speed"

    sget v2, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sLastSpeed:F

    invoke-virtual {v1, p0, v2}, Landroid/content/Intent;->putExtra(Ljava/lang/String;F)Landroid/content/Intent;

    invoke-virtual {v0, v1}, Landroid/content/Context;->sendBroadcast(Landroid/content/Intent;)V
    :try_end_55
    .catchall {:try_start_7 .. :try_end_55} :catchall_56

    goto :goto_57

    :catchall_56
    move-exception p0

    :goto_57
    nop

    return-void
.end method

.method public static getCurrentArtist()Ljava/lang/String;
    .locals 1

    sget-object v0, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sLastArtist:Ljava/lang/String;

    return-object v0
.end method

.method public static getCurrentMediaId()Ljava/lang/String;
    .locals 1

    sget-object v0, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sLastMediaId:Ljava/lang/String;

    return-object v0
.end method

.method public static getCurrentTitle()Ljava/lang/String;
    .locals 1

    sget-object v0, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sLastTitle:Ljava/lang/String;

    return-object v0
.end method

.method public static getEstimatedPositionMs()J
    .locals 13

    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    move-result-wide v0

    sget-object v2, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sMediaController:Landroid/media/session/MediaController;

    const/high16 v3, 0x3f800000    # 1.0f

    const/4 v4, 0x0

    const/4 v5, 0x3

    const-wide/16 v6, 0x0

    if-eqz v2, :cond_51

    :try_start_e
    invoke-virtual {v2}, Landroid/media/session/MediaController;->getPlaybackState()Landroid/media/session/PlaybackState;

    move-result-object v2

    if-eqz v2, :cond_50

    invoke-virtual {v2}, Landroid/media/session/PlaybackState;->getPosition()J

    move-result-wide v8

    invoke-static {v6, v7, v8, v9}, Ljava/lang/Math;->max(JJ)J

    move-result-wide v8

    invoke-virtual {v2}, Landroid/media/session/PlaybackState;->getState()I

    move-result v10

    if-ne v10, v5, :cond_42

    invoke-virtual {v2}, Landroid/media/session/PlaybackState;->getLastPositionUpdateTime()J

    move-result-wide v10

    cmp-long v12, v10, v6

    if-lez v12, :cond_42

    cmp-long v12, v0, v10

    if-ltz v12, :cond_42

    invoke-virtual {v2}, Landroid/media/session/PlaybackState;->getPlaybackSpeed()F

    move-result v12

    cmpl-float v12, v12, v4

    if-lez v12, :cond_3b

    invoke-virtual {v2}, Landroid/media/session/PlaybackState;->getPlaybackSpeed()F

    move-result v2

    goto :goto_3c

    :cond_3b
    move v2, v3

    :goto_3c
    sub-long v10, v0, v10

    long-to-float v10, v10

    mul-float/2addr v10, v2

    float-to-long v10, v10

    add-long/2addr v8, v10

    :cond_42
    sget-wide v10, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sLastDurationMs:J

    cmp-long v2, v10, v6

    if-lez v2, :cond_4e

    sget-wide v10, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sLastDurationMs:J

    invoke-static {v8, v9, v10, v11}, Ljava/lang/Math;->min(JJ)J

    move-result-wide v8
    :try_end_4e
    .catchall {:try_start_e .. :try_end_4e} :catchall_4f

    :cond_4e
    return-wide v8

    :catchall_4f
    move-exception v2

    :cond_50
    nop

    :cond_51
    sget-wide v8, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sLastPositionMs:J

    invoke-static {v6, v7, v8, v9}, Ljava/lang/Math;->max(JJ)J

    move-result-wide v8

    sget v2, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sLastPlaybackState:I

    if-ne v2, v5, :cond_76

    sget-wide v10, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sLastStateUpdateElapsedMs:J

    cmp-long v2, v10, v6

    if-lez v2, :cond_76

    sget-wide v10, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sLastStateUpdateElapsedMs:J

    cmp-long v2, v0, v10

    if-ltz v2, :cond_76

    sget v2, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sLastSpeed:F

    cmpl-float v2, v2, v4

    if-lez v2, :cond_6f

    sget v3, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sLastSpeed:F

    :cond_6f
    sget-wide v4, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sLastStateUpdateElapsedMs:J

    sub-long/2addr v0, v4

    long-to-float v0, v0

    mul-float/2addr v0, v3

    float-to-long v0, v0

    add-long/2addr v8, v0

    :cond_76
    sget-wide v0, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sLastDurationMs:J

    cmp-long v0, v0, v6

    if-lez v0, :cond_82

    sget-wide v0, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sLastDurationMs:J

    invoke-static {v8, v9, v0, v1}, Ljava/lang/Math;->min(JJ)J

    move-result-wide v8

    :cond_82
    return-wide v8
.end method

.method public static getLastTrackSummary()Ljava/lang/String;
    .locals 8

    sget-object v0, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sLastArtist:Ljava/lang/String;

    sget-object v1, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sLastTitle:Ljava/lang/String;

    sget v2, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sLastPlaybackState:I

    sget-wide v3, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sLastPositionMs:J

    sget-wide v5, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sLastDurationMs:J

    new-instance v7, Ljava/lang/StringBuilder;

    invoke-direct {v7}, Ljava/lang/StringBuilder;-><init>()V

    invoke-virtual {v7, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    const-string v7, " - "

    invoke-virtual {v0, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    const-string v1, " ["

    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    move-result-object v0

    const-string v1, "@"

    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    invoke-virtual {v0, v3, v4}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    move-result-object v0

    const-string v1, "/"

    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    invoke-virtual {v0, v5, v6}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    move-result-object v0

    const-string v1, "]"

    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    return-object v0
.end method

.method public static isCurrentlyPlaying()Z
    .locals 4

    sget-object v0, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sMediaController:Landroid/media/session/MediaController;

    const/4 v1, 0x1

    const/4 v2, 0x0

    const/4 v3, 0x3

    if-eqz v0, :cond_18

    :try_start_7
    invoke-virtual {v0}, Landroid/media/session/MediaController;->getPlaybackState()Landroid/media/session/PlaybackState;

    move-result-object v0

    if-eqz v0, :cond_17

    invoke-virtual {v0}, Landroid/media/session/PlaybackState;->getState()I

    move-result v0
    :try_end_11
    .catchall {:try_start_7 .. :try_end_11} :catchall_16

    if-ne v0, v3, :cond_14

    goto :goto_15

    :cond_14
    move v1, v2

    :goto_15
    return v1

    :catchall_16
    move-exception v0

    :cond_17
    nop

    :cond_18
    sget v0, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sLastPlaybackState:I

    if-ne v0, v3, :cond_1d

    goto :goto_1e

    :cond_1d
    move v1, v2

    :goto_1e
    return v1
.end method

.method public static isRecentAvSwitch()Z
    .locals 4

    sget-wide v0, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sLastAvSwitchElapsedMs:J

    const-wide/16 v2, 0x0

    cmp-long v2, v0, v2

    if-lez v2, :cond_15

    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    move-result-wide v2

    sub-long/2addr v2, v0

    const-wide/16 v0, 0x1964

    cmp-long v0, v2, v0

    if-gez v0, :cond_15

    const/4 v0, 0x1

    goto :goto_16

    :cond_15
    const/4 v0, 0x0

    :goto_16
    return v0
.end method

.method private static maybeApplyPendingSwitchSeek(Z)V
    .locals 23

    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    move-result-wide v1

    nop

    nop

    sget-object v3, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sMediaController:Landroid/media/session/MediaController;

    if-nez v3, :cond_b

    return-void

    :cond_b
    sget-object v4, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sSwitchLock:Ljava/lang/Object;

    monitor-enter v4

    :try_start_e
    sget-wide v5, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sPendingTargetPosMs:J

    const-wide/16 v7, 0x5dc

    cmp-long v0, v5, v7

    const-wide/16 v5, -0x1

    if-ltz v0, :cond_1c9

    sget-wide v7, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sPendingExpiresElapsedMs:J

    cmp-long v0, v1, v7

    if-ltz v0, :cond_20

    goto/16 :goto_1c9

    :cond_20
    sget v0, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sPendingSeekAttempts:I

    const/4 v7, 0x5

    if-lt v0, v7, :cond_29

    sput-wide v5, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sPendingTargetPosMs:J

    monitor-exit v4

    return-void

    :cond_29
    sget-wide v7, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sPendingArmedElapsedMs:J

    sub-long v7, v1, v7

    sget-object v0, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sPendingTargetId:Ljava/lang/String;

    invoke-virtual {v0}, Ljava/lang/String;->isEmpty()Z

    move-result v0

    const/4 v10, 0x1

    if-nez v0, :cond_42

    sget-object v0, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sPendingTargetId:Ljava/lang/String;

    sget-object v11, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sLastMediaId:Ljava/lang/String;

    invoke-virtual {v0, v11}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v0

    if-eqz v0, :cond_42

    move v11, v10

    goto :goto_43

    :cond_42
    const/4 v11, 0x0

    :goto_43
    sget-object v0, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sPendingFromMediaId:Ljava/lang/String;

    invoke-virtual {v0}, Ljava/lang/String;->isEmpty()Z

    move-result v0

    if-nez v0, :cond_5f

    sget-object v0, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sLastMediaId:Ljava/lang/String;

    invoke-virtual {v0}, Ljava/lang/String;->isEmpty()Z

    move-result v0

    if-nez v0, :cond_5f

    sget-object v0, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sPendingFromMediaId:Ljava/lang/String;

    sget-object v12, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sLastMediaId:Ljava/lang/String;

    invoke-virtual {v0, v12}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v0

    if-nez v0, :cond_5f

    move v12, v10

    goto :goto_60

    :cond_5f
    const/4 v12, 0x0

    :goto_60
    sget-wide v13, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sPendingFromDurationMs:J

    const-wide/16 v5, 0x0

    cmp-long v0, v13, v5

    const-wide/16 v13, 0x3e8

    if-lez v0, :cond_80

    sget-wide v15, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sLastDurationMs:J

    cmp-long v0, v15, v5

    if-lez v0, :cond_80

    sget-wide v15, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sLastDurationMs:J

    sget-wide v17, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sPendingFromDurationMs:J

    sub-long v15, v15, v17

    invoke-static/range {v15 .. v16}, Ljava/lang/Math;->abs(J)J

    move-result-wide v15
    :try_end_7a
    .catchall {:try_start_e .. :try_end_7a} :catchall_1cf

    cmp-long v0, v15, v13

    if-ltz v0, :cond_80

    move v15, v10

    goto :goto_81

    :cond_80
    const/4 v15, 0x0

    :goto_81
    nop

    :try_start_82
    invoke-virtual {v3}, Landroid/media/session/MediaController;->getPlaybackState()Landroid/media/session/PlaybackState;

    move-result-object v0
    :try_end_86
    .catchall {:try_start_82 .. :try_end_86} :catchall_87

    goto :goto_89

    :catchall_87
    move-exception v0

    const/4 v0, 0x0

    :goto_89
    if-eqz v0, :cond_90

    :try_start_8b
    invoke-virtual {v0}, Landroid/media/session/PlaybackState;->getState()I

    move-result v0

    goto :goto_92

    :cond_90
    sget v0, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sLastPlaybackState:I

    :goto_92
    invoke-static {}, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->getEstimatedPositionMs()J

    move-result-wide v13

    const-wide/16 v5, 0xdac

    cmp-long v19, v13, v5

    if-gez v19, :cond_ad

    sget-wide v19, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sPendingTargetPosMs:J

    const-wide/16 v21, 0x1194

    cmp-long v19, v19, v21

    if-ltz v19, :cond_ad

    const-wide/16 v19, 0x12c

    cmp-long v19, v7, v19

    if-ltz v19, :cond_ad

    move/from16 v19, v10

    goto :goto_af

    :cond_ad
    const/16 v19, 0x0

    :goto_af
    if-nez p0, :cond_bf

    if-nez v11, :cond_bf

    if-nez v12, :cond_bf

    if-nez v15, :cond_bf

    if-nez v19, :cond_bf

    const-wide/16 v11, 0x44c

    cmp-long v11, v7, v11

    if-ltz v11, :cond_c1

    :cond_bf
    sput-boolean v10, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sPendingNewTrackSeen:Z

    :cond_c1
    sget-boolean v11, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sPendingNewTrackSeen:Z

    if-nez v11, :cond_c7

    monitor-exit v4

    return-void

    :cond_c7
    const/4 v11, 0x2

    const/4 v12, 0x3

    if-eq v0, v12, :cond_d2

    if-eq v0, v11, :cond_d2

    const/4 v9, 0x6

    if-eq v0, v9, :cond_d2

    monitor-exit v4

    return-void

    :cond_d2
    sget-boolean v9, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sPendingWasPlaying:Z

    if-eqz v9, :cond_e3

    move-wide/from16 v19, v13

    const-wide/16 v10, 0x0

    invoke-static {v10, v11, v7, v8}, Ljava/lang/Math;->max(JJ)J

    move-result-wide v12

    invoke-static {v5, v6, v12, v13}, Ljava/lang/Math;->min(JJ)J

    move-result-wide v10

    goto :goto_e7

    :cond_e3
    move-wide/from16 v19, v13

    const-wide/16 v10, 0x0

    :goto_e7
    sget-wide v5, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sPendingTargetPosMs:J

    add-long/2addr v5, v10

    sget-wide v10, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sLastDurationMs:J

    const-wide/16 v12, 0x1388

    cmp-long v10, v10, v12

    if-lez v10, :cond_fb

    sget-wide v10, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sLastDurationMs:J

    const-wide/16 v12, 0x7d0

    sub-long/2addr v10, v12

    invoke-static {v5, v6, v10, v11}, Ljava/lang/Math;->min(JJ)J

    move-result-wide v5

    :cond_fb
    const-wide/16 v10, 0x3e8

    cmp-long v10, v5, v10

    if-gez v10, :cond_107

    const-wide/16 v1, -0x1

    sput-wide v1, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sPendingTargetPosMs:J

    monitor-exit v4

    return-void

    :cond_107
    const/4 v11, 0x3

    if-ne v0, v11, :cond_146

    sub-long v13, v19, v5

    invoke-static {v13, v14}, Ljava/lang/Math;->abs(J)J

    move-result-wide v11

    const-wide/16 v13, 0xc80

    cmp-long v11, v11, v13

    if-gtz v11, :cond_146

    const-string v0, "PatchLabAiDj"

    new-instance v1, Ljava/lang/StringBuilder;

    invoke-direct {v1}, Ljava/lang/StringBuilder;-><init>()V

    const-string v2, "AvSwitch seek confirmed at "

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    move-wide/from16 v2, v19

    invoke-virtual {v1, v2, v3}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    move-result-object v1

    const-string v2, "ms (target="

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    invoke-virtual {v1, v5, v6}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    move-result-object v1

    const-string v2, "ms)"

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v1

    invoke-static {v0, v1}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    const-wide/16 v1, -0x1

    sput-wide v1, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sPendingTargetPosMs:J

    monitor-exit v4

    return-void

    :cond_146
    sget-wide v11, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sPendingLastSeekElapsedMs:J

    const-wide/16 v13, 0x0

    cmp-long v11, v11, v13

    if-lez v11, :cond_15a

    sget-wide v11, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sPendingLastSeekElapsedMs:J

    sub-long v11, v1, v11

    const-wide/16 v13, 0x1c2

    cmp-long v11, v11, v13

    if-gez v11, :cond_15a

    monitor-exit v4

    return-void

    :cond_15a
    sput-wide v1, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sPendingLastSeekElapsedMs:J

    sget v1, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sPendingSeekAttempts:I

    const/4 v2, 0x1

    add-int/2addr v1, v2

    sput v1, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sPendingSeekAttempts:I

    nop

    sget-boolean v1, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sPendingWasPlaying:Z

    if-eqz v1, :cond_172

    const/4 v1, 0x2

    if-ne v0, v1, :cond_172

    const-wide/16 v0, 0x320

    cmp-long v0, v7, v0

    if-ltz v0, :cond_172

    move v9, v2

    goto :goto_173

    :cond_172
    const/4 v9, 0x0

    :goto_173
    monitor-exit v4
    :try_end_174
    .catchall {:try_start_8b .. :try_end_174} :catchall_1cf

    if-ltz v10, :cond_1c8

    :try_start_176
    invoke-virtual {v3}, Landroid/media/session/MediaController;->getTransportControls()Landroid/media/session/MediaController${'$'}TransportControls;

    move-result-object v0

    invoke-virtual {v0, v5, v6}, Landroid/media/session/MediaController${'$'}TransportControls;->seekTo(J)V

    if-eqz v9, :cond_182

    invoke-virtual {v0}, Landroid/media/session/MediaController${'$'}TransportControls;->play()V

    :cond_182
    const-string v0, "PatchLabAiDj"

    sget v1, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sPendingSeekAttempts:I

    new-instance v2, Ljava/lang/StringBuilder;

    invoke-direct {v2}, Ljava/lang/StringBuilder;-><init>()V

    const-string v3, "AvSwitch seekTo("

    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v2

    invoke-virtual {v2, v5, v6}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    move-result-object v2

    const-string v3, "ms) attempt="

    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v2

    invoke-virtual {v2, v1}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    move-result-object v1

    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v1

    invoke-static {v0, v1}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I
    :try_end_1a6
    .catchall {:try_start_176 .. :try_end_1a6} :catchall_1a7

    goto :goto_1c8

    :catchall_1a7
    move-exception v0

    const-string v1, "PatchLabAiDj"

    invoke-virtual {v0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    move-result-object v0

    invoke-virtual {v0}, Ljava/lang/Class;->getSimpleName()Ljava/lang/String;

    move-result-object v0

    new-instance v2, Ljava/lang/StringBuilder;

    invoke-direct {v2}, Ljava/lang/StringBuilder;-><init>()V

    const-string v3, "AvSwitch seekTo failed: "

    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v2

    invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    invoke-static {v1, v0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    :cond_1c8
    :goto_1c8
    return-void

    :cond_1c9
    :goto_1c9
    const-wide/16 v1, -0x1

    :try_start_1cb
    sput-wide v1, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sPendingTargetPosMs:J

    monitor-exit v4

    return-void

    :catchall_1cf
    move-exception v0

    monitor-exit v4
    :try_end_1d1
    .catchall {:try_start_1cb .. :try_end_1d1} :catchall_1cf

    throw v0
.end method

.method public static onMediaSessionBound(Landroid/media/session/MediaSession;)V
    .locals 3

    if-nez p0, :cond_3

    return-void

    :cond_3
    :try_start_3
    sget-object v0, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sSessionRef:Ljava/lang/ref/WeakReference;

    invoke-virtual {v0}, Ljava/lang/ref/WeakReference;->get()Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Landroid/media/session/MediaSession;

    if-ne v0, p0, :cond_12

    sget-object v0, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sMediaController:Landroid/media/session/MediaController;

    if-eqz v0, :cond_12

    return-void

    :cond_12
    invoke-static {}, Lapp/patchlab/music/PatchLabMusicPrefs;->getAppContext()Landroid/content/Context;

    move-result-object v0

    if-nez v0, :cond_19

    return-void

    :cond_19
    invoke-virtual {p0}, Landroid/media/session/MediaSession;->getSessionToken()Landroid/media/session/MediaSession${'$'}Token;

    move-result-object v1

    if-eqz v1, :cond_2f

    new-instance v2, Ljava/lang/ref/WeakReference;

    invoke-direct {v2, p0}, Ljava/lang/ref/WeakReference;-><init>(Ljava/lang/Object;)V

    sput-object v2, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sSessionRef:Ljava/lang/ref/WeakReference;

    new-instance p0, Landroid/media/session/MediaController;

    invoke-direct {p0, v0, v1}, Landroid/media/session/MediaController;-><init>(Landroid/content/Context;Landroid/media/session/MediaSession${'$'}Token;)V

    sput-object p0, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sMediaController:Landroid/media/session/MediaController;
    :try_end_2d
    .catchall {:try_start_3 .. :try_end_2d} :catchall_2e

    goto :goto_2f

    :catchall_2e
    move-exception p0

    :cond_2f
    :goto_2f
    nop

    return-void
.end method

.method public static onMetadataChanged(Landroid/media/MediaMetadata;)V
    .locals 9

    if-nez p0, :cond_3

    return-void

    :cond_3
    :try_start_3
    const-string v0, "android.media.metadata.TITLE"

    invoke-virtual {p0, v0}, Landroid/media/MediaMetadata;->getString(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v0

    invoke-static {v0}, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->safeStr(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v0

    const-string v1, "android.media.metadata.ARTIST"

    invoke-virtual {p0, v1}, Landroid/media/MediaMetadata;->getString(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v1

    invoke-static {v1}, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->safeStr(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v1

    const-string v2, "android.media.metadata.ALBUM"

    invoke-virtual {p0, v2}, Landroid/media/MediaMetadata;->getString(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v2

    invoke-static {v2}, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->safeStr(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v2

    const-string v3, "android.media.metadata.MEDIA_ID"

    invoke-virtual {p0, v3}, Landroid/media/MediaMetadata;->getString(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v3

    invoke-static {v3}, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->safeStr(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v3

    const-string v4, "android.media.metadata.DURATION"

    invoke-virtual {p0, v4}, Landroid/media/MediaMetadata;->getLong(Ljava/lang/String;)J

    move-result-wide v4

    sget-object p0, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sLastTitle:Ljava/lang/String;

    invoke-virtual {v0, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result p0

    const/4 v6, 0x1

    if-eqz p0, :cond_59

    sget-object p0, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sLastArtist:Ljava/lang/String;

    invoke-virtual {v1, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result p0

    if-eqz p0, :cond_59

    sget-wide v7, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sLastDurationMs:J

    cmp-long p0, v4, v7

    if-nez p0, :cond_59

    invoke-virtual {v3}, Ljava/lang/String;->isEmpty()Z

    move-result p0

    if-nez p0, :cond_57

    sget-object p0, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sLastMediaId:Ljava/lang/String;

    invoke-virtual {v3, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result p0

    if-nez p0, :cond_57

    goto :goto_59

    :cond_57
    const/4 p0, 0x0

    goto :goto_5a

    :cond_59
    :goto_59
    move p0, v6

    :goto_5a
    invoke-virtual {v0}, Ljava/lang/String;->isEmpty()Z

    move-result v7

    if-nez v7, :cond_62

    sput-object v0, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sLastTitle:Ljava/lang/String;

    :cond_62
    invoke-virtual {v1}, Ljava/lang/String;->isEmpty()Z

    move-result v7

    if-nez v7, :cond_6a

    sput-object v1, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sLastArtist:Ljava/lang/String;

    :cond_6a
    invoke-virtual {v2}, Ljava/lang/String;->isEmpty()Z

    move-result v7

    if-nez v7, :cond_72

    sput-object v2, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sLastAlbum:Ljava/lang/String;

    :cond_72
    invoke-virtual {v3}, Ljava/lang/String;->isEmpty()Z

    move-result v2

    if-nez v2, :cond_7a

    sput-object v3, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sLastMediaId:Ljava/lang/String;

    :cond_7a
    const-wide/16 v2, 0x0

    cmp-long v2, v4, v2

    if-lez v2, :cond_82

    sput-wide v4, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sLastDurationMs:J

    :cond_82
    sget-wide v2, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sPendingTargetPosMs:J

    const-wide/16 v7, 0x5dc

    cmp-long v2, v2, v7

    if-ltz v2, :cond_8f

    if-eqz p0, :cond_8f

    invoke-static {v6}, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->maybeApplyPendingSwitchSeek(Z)V

    :cond_8f
    if-eqz p0, :cond_ca

    invoke-static {}, Lapp/patchlab/music/PatchLabMusicPrefs;->isAiDjBridge()Z

    move-result p0

    if-eqz p0, :cond_ca

    const-string p0, "PatchLabAiDj"

    new-instance v2, Ljava/lang/StringBuilder;

    invoke-direct {v2}, Ljava/lang/StringBuilder;-><init>()V

    const-string v3, "Track metadata: title=\""

    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v2

    invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    const-string v2, "\", artist=\""

    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    const-string v1, "\", durationMs="

    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    invoke-virtual {v0, v4, v5}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    move-result-object v0

    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    invoke-static {p0, v0}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    const-string p0, "metadata"

    invoke-static {p0}, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->emitLocalState(Ljava/lang/String;)V
    :try_end_c8
    .catchall {:try_start_3 .. :try_end_c8} :catchall_c9

    goto :goto_ca

    :catchall_c9
    move-exception p0

    :cond_ca
    :goto_ca
    nop

    return-void
.end method

.method public static onPlaybackStateChanged(Landroid/media/session/PlaybackState;)V
    .locals 9

    if-nez p0, :cond_3

    return-void

    :cond_3
    :try_start_3
    invoke-virtual {p0}, Landroid/media/session/PlaybackState;->getState()I

    move-result v0

    invoke-virtual {p0}, Landroid/media/session/PlaybackState;->getPosition()J

    move-result-wide v1

    invoke-virtual {p0}, Landroid/media/session/PlaybackState;->getPlaybackSpeed()F

    move-result p0

    sget v3, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sLastPlaybackState:I

    const/4 v4, 0x0

    if-eq v0, v3, :cond_16

    const/4 v3, 0x1

    goto :goto_17

    :cond_16
    move v3, v4

    :goto_17
    sput v0, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sLastPlaybackState:I

    sput-wide v1, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sLastPositionMs:J

    sput p0, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sLastSpeed:F

    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    move-result-wide v5

    sput-wide v5, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sLastStateUpdateElapsedMs:J

    sget-wide v5, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sPendingTargetPosMs:J

    const-wide/16 v7, 0x5dc

    cmp-long v5, v5, v7

    if-ltz v5, :cond_2e

    invoke-static {v4}, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->maybeApplyPendingSwitchSeek(Z)V

    :cond_2e
    if-eqz v3, :cond_69

    invoke-static {}, Lapp/patchlab/music/PatchLabMusicPrefs;->isAiDjBridge()Z

    move-result v3

    if-eqz v3, :cond_69

    const-string v3, "PatchLabAiDj"

    new-instance v4, Ljava/lang/StringBuilder;

    invoke-direct {v4}, Ljava/lang/StringBuilder;-><init>()V

    const-string v5, "Playback state="

    invoke-virtual {v4, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v4

    invoke-virtual {v4, v0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    move-result-object v0

    const-string v4, ", posMs="

    invoke-virtual {v0, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    invoke-virtual {v0, v1, v2}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    move-result-object v0

    const-string v1, ", speed="

    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(F)Ljava/lang/StringBuilder;

    move-result-object p0

    invoke-virtual {p0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p0

    invoke-static {v3, p0}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    const-string p0, "playback"

    invoke-static {p0}, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->emitLocalState(Ljava/lang/String;)V
    :try_end_67
    .catchall {:try_start_3 .. :try_end_67} :catchall_68

    goto :goto_69

    :catchall_68
    move-exception p0

    :cond_69
    :goto_69
    nop

    return-void
.end method

.method public static requestTransientDucking(Landroid/content/Context;)Z
    .locals 5

    const/4 v0, 0x0

    if-nez p0, :cond_4

    return v0

    :cond_4
    :try_start_4
    const-string v1, "audio"

    invoke-virtual {p0, v1}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    move-result-object p0

    check-cast p0, Landroid/media/AudioManager;

    if-nez p0, :cond_f

    return v0

    :cond_f
    new-instance v1, Landroid/media/AudioAttributes${'$'}Builder;

    invoke-direct {v1}, Landroid/media/AudioAttributes${'$'}Builder;-><init>()V

    const/16 v2, 0x10

    invoke-virtual {v1, v2}, Landroid/media/AudioAttributes${'$'}Builder;->setUsage(I)Landroid/media/AudioAttributes${'$'}Builder;

    move-result-object v1

    const/4 v2, 0x1

    invoke-virtual {v1, v2}, Landroid/media/AudioAttributes${'$'}Builder;->setContentType(I)Landroid/media/AudioAttributes${'$'}Builder;

    move-result-object v1

    invoke-virtual {v1}, Landroid/media/AudioAttributes${'$'}Builder;->build()Landroid/media/AudioAttributes;

    move-result-object v1

    new-instance v3, Landroid/media/AudioFocusRequest${'$'}Builder;

    const/4 v4, 0x3

    invoke-direct {v3, v4}, Landroid/media/AudioFocusRequest${'$'}Builder;-><init>(I)V

    invoke-virtual {v3, v1}, Landroid/media/AudioFocusRequest${'$'}Builder;->setAudioAttributes(Landroid/media/AudioAttributes;)Landroid/media/AudioFocusRequest${'$'}Builder;

    move-result-object v1

    invoke-virtual {v1, v0}, Landroid/media/AudioFocusRequest${'$'}Builder;->setWillPauseWhenDucked(Z)Landroid/media/AudioFocusRequest${'$'}Builder;

    move-result-object v1

    invoke-virtual {v1}, Landroid/media/AudioFocusRequest${'$'}Builder;->build()Landroid/media/AudioFocusRequest;

    move-result-object v1

    sput-object v1, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->sDuckingRequest:Landroid/media/AudioFocusRequest;

    invoke-virtual {p0, v1}, Landroid/media/AudioManager;->requestAudioFocus(Landroid/media/AudioFocusRequest;)I

    move-result p0
    :try_end_3b
    .catchall {:try_start_4 .. :try_end_3b} :catchall_3f

    if-ne p0, v2, :cond_3e

    move v0, v2

    :cond_3e
    return v0

    :catchall_3f
    move-exception p0

    return v0
.end method

.method private static safeStr(Ljava/lang/String;)Ljava/lang/String;
    .locals 0

    if-eqz p0, :cond_3

    goto :goto_5

    :cond_3
    const-string p0, ""

    :goto_5
    return-object p0
.end method

.method private static schedulePendingSeekChecks()V
    .locals 4

    :try_start_0
    new-instance v0, Landroid/os/Handler;

    invoke-static {}, Landroid/os/Looper;->getMainLooper()Landroid/os/Looper;

    move-result-object v1

    invoke-direct {v0, v1}, Landroid/os/Handler;-><init>(Landroid/os/Looper;)V

    new-instance v1, Lapp/patchlab/music/PatchLabMusicAiDjBridge${'$'}1;

    invoke-direct {v1}, Lapp/patchlab/music/PatchLabMusicAiDjBridge${'$'}1;-><init>()V

    const-wide/16 v2, 0x28a

    invoke-virtual {v0, v1, v2, v3}, Landroid/os/Handler;->postDelayed(Ljava/lang/Runnable;J)Z

    const-wide/16 v2, 0x5aa

    invoke-virtual {v0, v1, v2, v3}, Landroid/os/Handler;->postDelayed(Ljava/lang/Runnable;J)Z

    const-wide/16 v2, 0xa28

    invoke-virtual {v0, v1, v2, v3}, Landroid/os/Handler;->postDelayed(Ljava/lang/Runnable;J)Z

    const-wide/16 v2, 0x1068

    invoke-virtual {v0, v1, v2, v3}, Landroid/os/Handler;->postDelayed(Ljava/lang/Runnable;J)Z
    :try_end_22
    .catchall {:try_start_0 .. :try_end_22} :catchall_23

    goto :goto_24

    :catchall_23
    move-exception v0

    :goto_24
    nop

    return-void
.end method
""".trimIndent()

private val SMALI_CLASS_BRIDGE_INNER_0 = """
.class Lapp/patchlab/music/PatchLabMusicAiDjBridge${'$'}1;
.super Ljava/lang/Object;
.source "PatchLabMusicAiDjBridge.java"

# interfaces
.implements Ljava/lang/Runnable;


# annotations
.annotation system Ldalvik/annotation/EnclosingMethod;
    value = Lapp/patchlab/music/PatchLabMusicAiDjBridge;->schedulePendingSeekChecks()V
.end annotation

.annotation system Ldalvik/annotation/InnerClass;
    accessFlags = 0x0
    name = null
.end annotation


# direct methods
.method constructor <init>()V
    .locals 0

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method


# virtual methods
.method public run()V
    .locals 1

    const/4 v0, 0x0

    invoke-static {v0}, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->-${'$'}${'$'}Nest${'$'}smmaybeApplyPendingSwitchSeek(Z)V

    return-void
.end method
""".trimIndent()

private val SMALI_CLASS_1 = """
.class Lapp/patchlab/music/PatchLabMusicMenu${'$'}1;
.super Ljava/lang/Object;
.source "PatchLabMusicMenu.java"
.implements Landroid/content/DialogInterface${'$'}OnClickListener;
.annotation system Ldalvik/annotation/EnclosingMethod;
    value = Lapp/patchlab/music/PatchLabMusicMenu;->show(Landroid/content/Context;)V
.end annotation
.annotation system Ldalvik/annotation/InnerClass;
    accessFlags = 0x0
    name = null
.end annotation
.field final synthetic val${'$'}context:Landroid/content/Context;
.method constructor <init>(Landroid/content/Context;)V
    .locals 0
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "()V"
        }
    .end annotation
    iput-object p1, p0, Lapp/patchlab/music/PatchLabMusicMenu${'$'}1;->val${'$'}context:Landroid/content/Context;
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V
    return-void
.end method
.method public onClick(Landroid/content/DialogInterface;I)V
    .locals 1
    iget-object p1, p0, Lapp/patchlab/music/PatchLabMusicMenu${'$'}1;->val${'$'}context:Landroid/content/Context;
    invoke-static {}, Lapp/patchlab/music/PatchLabMusicPrefs;->isSpanishUi()Z
    move-result v0
    if-eqz v0, :cond_pl_en_save_toast
    const-string p2, "PatchLab: reinicia la app para aplicar cambios de inicio/cach\u00e9"
    goto :goto_pl_save_toast
    :cond_pl_en_save_toast
    const-string p2, "PatchLab: restart the app to apply startup/cache changes"
    :goto_pl_save_toast
    const/4 v0, 0x0
    invoke-static {p1, p2, v0}, Landroid/widget/Toast;->makeText(Landroid/content/Context;Ljava/lang/CharSequence;I)Landroid/widget/Toast;
    move-result-object p1
    invoke-virtual {p1}, Landroid/widget/Toast;->show()V
    return-void
.end method
""".trimIndent()

private val SMALI_CLASS_2 = """
.class Lapp/patchlab/music/PatchLabMusicMenu${'$'}2;
.super Ljava/lang/Object;
.source "PatchLabMusicMenu.java"
.implements Landroid/content/DialogInterface${'$'}OnMultiChoiceClickListener;
.annotation system Ldalvik/annotation/EnclosingMethod;
    value = Lapp/patchlab/music/PatchLabMusicMenu;->show(Landroid/content/Context;)V
.end annotation
.annotation system Ldalvik/annotation/InnerClass;
    accessFlags = 0x0
    name = null
.end annotation
.method constructor <init>()V
    .locals 0
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V
    return-void
.end method
.method public onClick(Landroid/content/DialogInterface;IZ)V
    .locals 0
    if-ltz p2, :cond_0
    invoke-static {}, Lapp/patchlab/music/PatchLabMusicMenu;->-${'$'}${'$'}Nest${'$'}sfgetKEYS()[Ljava/lang/String;
    move-result-object p1
    array-length p1, p1
    if-ge p2, p1, :cond_0
    invoke-static {}, Lapp/patchlab/music/PatchLabMusicMenu;->-${'$'}${'$'}Nest${'$'}sfgetKEYS()[Ljava/lang/String;
    move-result-object p1
    aget-object p1, p1, p2
    invoke-static {p1, p3}, Lapp/patchlab/music/PatchLabMusicPrefs;->setBool(Ljava/lang/String;Z)V
    :cond_0
    return-void
.end method
""".trimIndent()

private val SMALI_CLASS_MENU_LANG = """
.class Lapp/patchlab/music/PatchLabMusicMenu${'$'}3;
.super Ljava/lang/Object;
.source "PatchLabMusicMenu.java"
.implements Landroid/content/DialogInterface${'$'}OnClickListener;
.annotation system Ldalvik/annotation/EnclosingMethod;
    value = Lapp/patchlab/music/PatchLabMusicMenu;->show(Landroid/content/Context;)V
.end annotation
.annotation system Ldalvik/annotation/InnerClass;
    accessFlags = 0x0
    name = null
.end annotation
.field final synthetic val${'$'}context:Landroid/content/Context;
.method constructor <init>(Landroid/content/Context;)V
    .locals 0
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "()V"
        }
    .end annotation
    iput-object p1, p0, Lapp/patchlab/music/PatchLabMusicMenu${'$'}3;->val${'$'}context:Landroid/content/Context;
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V
    return-void
.end method
.method public onClick(Landroid/content/DialogInterface;I)V
    .locals 0
    invoke-static {}, Lapp/patchlab/music/PatchLabMusicPrefs;->cycleUiLanguage()Ljava/lang/String;
    iget-object p1, p0, Lapp/patchlab/music/PatchLabMusicMenu${'$'}3;->val${'$'}context:Landroid/content/Context;
    invoke-static {p1}, Lapp/patchlab/music/PatchLabMusicMenu;->show(Landroid/content/Context;)V
    return-void
.end method
""".trimIndent()

private val SMALI_CLASS_3 = """
.class public final Lapp/patchlab/music/PatchLabMusicMenu;
.super Ljava/lang/Object;
.source "PatchLabMusicMenu.java"
.field private static final DEFAULTS:[Z
.field private static final KEYS:[Ljava/lang/String;
.field private static final LABELS:[Ljava/lang/String;
.field private static final LABELS_EN:[Ljava/lang/String;
.method static bridge synthetic -${'$'}${'$'}Nest${'$'}sfgetKEYS()[Ljava/lang/String;
    .locals 1
    sget-object v0, Lapp/patchlab/music/PatchLabMusicMenu;->KEYS:[Ljava/lang/String;
    return-object v0
.end method
.method static constructor <clinit>()V
    .locals 18
    const/16 v0, 0xf
    new-array v1, v0, [Ljava/lang/String;
    const-string v2, "block_music_ads"
    const/4 v3, 0x0
    aput-object v2, v1, v3
    const-string v2, "background_playback"
    const/4 v4, 0x1
    aput-object v2, v1, v4
    const-string v2, "audio_video_switch"
    const/4 v5, 0x2
    aput-object v2, v1, v5
    const-string v2, "hide_ad_ui"
    const/4 v6, 0x3
    aput-object v2, v1, v6
    const-string v2, "hide_mealbar_promos"
    const/4 v7, 0x4
    aput-object v2, v1, v7
    const-string v2, "opt_ram_cache"
    const/4 v8, 0x5
    aput-object v2, v1, v8
    const-string v2, "opt_startup_battery"
    const/4 v9, 0x6
    aput-object v2, v1, v9
    const-string v2, "disable_telemetry"
    const/4 v10, 0x7
    aput-object v2, v1, v10
    const-string v2, "sanitize_shares"
    const/16 v11, 0x8
    aput-object v2, v1, v11
    const-string v2, "opt_network_quic"
    const/16 v12, 0x9
    aput-object v2, v1, v12
    const-string v2, "disable_quic"
    const/16 v13, 0xa
    aput-object v2, v1, v13
    const-string v2, "disable_drc"
    const/16 v14, 0xb
    aput-object v2, v1, v14
    const-string v2, "disable_audio_ducking"
    const/16 v15, 0xc
    aput-object v2, v1, v15
    const-string v2, "allow_screenshots"
    const/16 v16, 0xd
    aput-object v2, v1, v16
    const-string v2, "ai_dj_bridge"
    const/16 v17, 0xe
    aput-object v2, v1, v17
    sput-object v1, Lapp/patchlab/music/PatchLabMusicMenu;->KEYS:[Ljava/lang/String;
    new-array v1, v0, [Z
    fill-array-data v1, :array_0
    sput-object v1, Lapp/patchlab/music/PatchLabMusicMenu;->DEFAULTS:[Z
    new-array v0, v0, [Ljava/lang/String;
    const-string v1, "Bloquear anuncios de audio y video"
    aput-object v1, v0, v3
    const-string v1, "Reproducci\u00f3n en segundo plano"
    aput-object v1, v0, v4
    const-string v1, "Cambio Canci\u00f3n / Video y solo audio"
    aput-object v1, v0, v5
    const-string v1, "Ocultar UI de anuncios en reproductor"
    aput-object v1, v0, v6
    const-string v1, "Ocultar banners promocionales (Mealbar)"
    aput-object v1, v0, v7
    const-string v1, "Optimizar RAM y cach\u00e9 Glide (0.5x)"
    aput-object v1, v0, v8
    const-string v1, "Optimizar inicio, CPU y bater\u00eda"
    aput-object v1, v0, v9
    const-string v1, "Desactivar anal\u00edtica y telemetr\u00eda"
    aput-object v1, v0, v10
    const-string v1, "Limpiar enlaces compartidos (si/utm)"
    aput-object v1, v0, v11
    const-string v1, "Optimizar red (sin hints ads / NQE)"
    aput-object v1, v0, v12
    const-string v1, "Desactivar protocolo QUIC (UDP)"
    aput-object v1, v0, v13
    const-string v1, "Desactivar compresi\u00f3n de audio DRC"
    aput-object v1, v0, v14
    const-string v1, "Desactivar pausa/ducking por alertas"
    aput-object v1, v0, v15
    const-string v1, "Permitir capturas de pantalla"
    aput-object v1, v0, v16
    const-string v1, "Puente AI DJ (MediaSession / AudioFocus)"
    aput-object v1, v0, v17
    sput-object v0, Lapp/patchlab/music/PatchLabMusicMenu;->LABELS:[Ljava/lang/String;
    const/16 v0, 0xf
    new-array v0, v0, [Ljava/lang/String;
    const-string v1, "Block audio and video ads"
    aput-object v1, v0, v3
    const-string v1, "Background playback"
    aput-object v1, v0, v4
    const-string v1, "Song / Video switch & audio-only"
    aput-object v1, v0, v5
    const-string v1, "Hide ad UI in player"
    aput-object v1, v0, v6
    const-string v1, "Hide promotional banners (Mealbar)"
    aput-object v1, v0, v7
    const-string v1, "Optimize RAM & Glide cache (0.5x)"
    aput-object v1, v0, v8
    const-string v1, "Optimize startup, CPU & battery"
    aput-object v1, v0, v9
    const-string v1, "Disable analytics & telemetry"
    aput-object v1, v0, v10
    const-string v1, "Clean shared links (si/utm)"
    aput-object v1, v0, v11
    const-string v1, "Optimize network (no ad hints / NQE)"
    aput-object v1, v0, v12
    const-string v1, "Disable QUIC protocol (UDP)"
    aput-object v1, v0, v13
    const-string v1, "Disable DRC audio compression"
    aput-object v1, v0, v14
    const-string v1, "Disable pause/ducking on alerts"
    aput-object v1, v0, v15
    const-string v1, "Allow screenshots"
    aput-object v1, v0, v16
    const-string v1, "AI DJ bridge (MediaSession / AudioFocus)"
    aput-object v1, v0, v17
    sput-object v0, Lapp/patchlab/music/PatchLabMusicMenu;->LABELS_EN:[Ljava/lang/String;
    return-void
    :array_0
    .array-data 1
        0x1t
        0x1t
        0x1t
        0x1t
        0x1t
        0x1t
        0x1t
        0x1t
        0x1t
        0x1t
        0x0t
        0x1t
        0x0t
        0x1t
        0x0t
    .end array-data
.end method
.method private constructor <init>()V
    .locals 0
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V
    return-void
.end method
.method public static show(Landroid/content/Context;)V
    .locals 5
    if-nez p0, :cond_0
    return-void
    :cond_0
    invoke-static {p0}, Lapp/patchlab/music/PatchLabMusicPrefs;->init(Landroid/content/Context;)V
    :try_start_aidj
    const-string v0, "app.patchlab.music.aidj.DjSettingsDialog"
    invoke-static {v0}, Ljava/lang/Class;->forName(Ljava/lang/String;)Ljava/lang/Class;
    move-result-object v0
    const/4 v1, 0x1
    new-array v2, v1, [Ljava/lang/Class;
    const-class v3, Landroid/content/Context;
    const/4 v1, 0x0
    aput-object v3, v2, v1
    const-string v3, "show"
    invoke-virtual {v0, v3, v2}, Ljava/lang/Class;->getMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;
    move-result-object v0
    const/4 v2, 0x1
    new-array v2, v2, [Ljava/lang/Object;
    aput-object p0, v2, v1
    const/4 v1, 0x0
    invoke-virtual {v0, v1, v2}, Ljava/lang/reflect/Method;->invoke(Ljava/lang/Object;[Ljava/lang/Object;)Ljava/lang/Object;
    return-void
    :try_end_aidj
    .catchall {:try_start_aidj .. :try_end_aidj} :catch_aidj
    :catch_aidj
    move-exception v0
    sget-object v0, Lapp/patchlab/music/PatchLabMusicMenu;->KEYS:[Ljava/lang/String;
    array-length v0, v0
    new-array v0, v0, [Z
    const/4 v1, 0x0
    :goto_0
    sget-object v2, Lapp/patchlab/music/PatchLabMusicMenu;->KEYS:[Ljava/lang/String;
    array-length v2, v2
    if-ge v1, v2, :cond_1
    sget-object v2, Lapp/patchlab/music/PatchLabMusicMenu;->KEYS:[Ljava/lang/String;
    aget-object v2, v2, v1
    sget-object v3, Lapp/patchlab/music/PatchLabMusicMenu;->DEFAULTS:[Z
    aget-boolean v3, v3, v1
    invoke-static {v2, v3}, Lapp/patchlab/music/PatchLabMusicPrefs;->getBool(Ljava/lang/String;Z)Z
    move-result v2
    aput-boolean v2, v0, v1
    add-int/lit8 v1, v1, 0x1
    goto :goto_0
    :cond_1
    :try_start_0
    invoke-static {}, Lapp/patchlab/music/PatchLabMusicPrefs;->isSpanishUi()Z
    move-result v4
    new-instance v1, Landroid/app/AlertDialog${'$'}Builder;
    invoke-direct {v1, p0}, Landroid/app/AlertDialog${'$'}Builder;-><init>(Landroid/content/Context;)V
    const-string v2, "PatchLab Music"
    invoke-virtual {v1, v2}, Landroid/app/AlertDialog${'$'}Builder;->setTitle(Ljava/lang/CharSequence;)Landroid/app/AlertDialog${'$'}Builder;
    move-result-object v1
    if-eqz v4, :cond_pl_en_labels
    sget-object v2, Lapp/patchlab/music/PatchLabMusicMenu;->LABELS:[Ljava/lang/String;
    goto :goto_pl_labels_ready
    :cond_pl_en_labels
    sget-object v2, Lapp/patchlab/music/PatchLabMusicMenu;->LABELS_EN:[Ljava/lang/String;
    :goto_pl_labels_ready
    new-instance v3, Lapp/patchlab/music/PatchLabMusicMenu${'$'}2;
    invoke-direct {v3}, Lapp/patchlab/music/PatchLabMusicMenu${'$'}2;-><init>()V
    invoke-virtual {v1, v2, v0, v3}, Landroid/app/AlertDialog${'$'}Builder;->setMultiChoiceItems([Ljava/lang/CharSequence;[ZLandroid/content/DialogInterface${'$'}OnMultiChoiceClickListener;)Landroid/app/AlertDialog${'$'}Builder;
    move-result-object v0
    if-eqz v4, :cond_pl_en_save
    const-string v1, "Guardar"
    goto :goto_pl_save_ready
    :cond_pl_en_save
    const-string v1, "Save"
    :goto_pl_save_ready
    new-instance v2, Lapp/patchlab/music/PatchLabMusicMenu${'$'}1;
    invoke-direct {v2, p0}, Lapp/patchlab/music/PatchLabMusicMenu${'$'}1;-><init>(Landroid/content/Context;)V
    invoke-virtual {v0, v1, v2}, Landroid/app/AlertDialog${'$'}Builder;->setPositiveButton(Ljava/lang/CharSequence;Landroid/content/DialogInterface${'$'}OnClickListener;)Landroid/app/AlertDialog${'$'}Builder;
    move-result-object v0
    invoke-static {}, Lapp/patchlab/music/PatchLabMusicPrefs;->uiLanguageButtonLabel()Ljava/lang/String;
    move-result-object v1
    new-instance v2, Lapp/patchlab/music/PatchLabMusicMenu${'$'}3;
    invoke-direct {v2, p0}, Lapp/patchlab/music/PatchLabMusicMenu${'$'}3;-><init>(Landroid/content/Context;)V
    invoke-virtual {v0, v1, v2}, Landroid/app/AlertDialog${'$'}Builder;->setNeutralButton(Ljava/lang/CharSequence;Landroid/content/DialogInterface${'$'}OnClickListener;)Landroid/app/AlertDialog${'$'}Builder;
    move-result-object p0
    invoke-virtual {p0}, Landroid/app/AlertDialog${'$'}Builder;->show()Landroid/app/AlertDialog;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0
    goto :goto_1
    :catchall_0
    move-exception p0
    :goto_1
    nop
    return-void
.end method
""".trimIndent()

private val SMALI_CLASS_4 = """
.class Lapp/patchlab/music/PatchLabMusicPrefs${'$'}1;
.super Ljava/lang/Object;
.source "PatchLabMusicPrefs.java"
.implements Landroid/view/ViewTreeObserver${'$'}OnGlobalLayoutListener;
.annotation system Ldalvik/annotation/EnclosingMethod;
    value = Lapp/patchlab/music/PatchLabMusicPrefs;->hidePremiumBottomSheet(Landroid/view/View;)V
.end annotation
.annotation system Ldalvik/annotation/InnerClass;
    accessFlags = 0x0
    name = null
.end annotation
.field final synthetic val${'$'}view:Landroid/view/View;
.method constructor <init>(Landroid/view/View;)V
    .locals 0
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "()V"
        }
    .end annotation
    iput-object p1, p0, Lapp/patchlab/music/PatchLabMusicPrefs${'$'}1;->val${'$'}view:Landroid/view/View;
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V
    return-void
.end method
.method public onGlobalLayout()V
    .locals 3
    :try_start_0
    invoke-static {}, Lapp/patchlab/music/PatchLabMusicPrefs;->isHideMealbarPromos()Z
    move-result v0
    if-nez v0, :cond_0
    return-void
    :cond_0
    iget-object v0, p0, Lapp/patchlab/music/PatchLabMusicPrefs${'$'}1;->val${'$'}view:Landroid/view/View;
    instance-of v0, v0, Landroid/view/ViewGroup;
    if-nez v0, :cond_1
    return-void
    :cond_1
    iget-object v0, p0, Lapp/patchlab/music/PatchLabMusicPrefs${'$'}1;->val${'$'}view:Landroid/view/View;
    check-cast v0, Landroid/view/ViewGroup;
    const/4 v1, 0x0
    invoke-virtual {v0, v1}, Landroid/view/ViewGroup;->getChildAt(I)Landroid/view/View;
    move-result-object v0
    instance-of v2, v0, Landroid/view/ViewGroup;
    if-nez v2, :cond_2
    return-void
    :cond_2
    check-cast v0, Landroid/view/ViewGroup;
    invoke-virtual {v0, v1}, Landroid/view/ViewGroup;->getChildAt(I)Landroid/view/View;
    move-result-object v0
    instance-of v2, v0, Landroid/widget/LinearLayout;
    if-nez v2, :cond_3
    return-void
    :cond_3
    check-cast v0, Landroid/widget/LinearLayout;
    invoke-virtual {v0, v1}, Landroid/widget/LinearLayout;->getChildAt(I)Landroid/view/View;
    move-result-object v0
    instance-of v1, v0, Landroid/widget/ImageView;
    if-eqz v1, :cond_4
    invoke-virtual {v0}, Landroid/view/View;->getVisibility()I
    move-result v0
    if-nez v0, :cond_4
    iget-object v0, p0, Lapp/patchlab/music/PatchLabMusicPrefs${'$'}1;->val${'$'}view:Landroid/view/View;
    const/16 v1, 0x8
    invoke-virtual {v0, v1}, Landroid/view/View;->setVisibility(I)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0
    goto :goto_0
    :catchall_0
    move-exception v0
    :cond_4
    :goto_0
    nop
    return-void
.end method
""".trimIndent()

private val SMALI_CLASS_5 = """
.class public final Lapp/patchlab/music/PatchLabMusicPrefs;
.super Ljava/lang/Object;
.source "PatchLabMusicPrefs.java"
.field private static final AD_LITHO_PATTERNS:[Ljava/lang/String;
.field private static final FULLSCREEN_PROMO_TOKENS:[Ljava/lang/String;
.field public static final KEY_AI_DJ_BRIDGE:Ljava/lang/String; = "ai_dj_bridge"
.field public static final KEY_ALLOW_SCREENSHOTS:Ljava/lang/String; = "allow_screenshots"
.field public static final KEY_AUDIO_VIDEO_SWITCH:Ljava/lang/String; = "audio_video_switch"
.field public static final KEY_BACKGROUND_PLAYBACK:Ljava/lang/String; = "background_playback"
.field public static final KEY_BLOCK_MUSIC_ADS:Ljava/lang/String; = "block_music_ads"
.field public static final KEY_DISABLE_AUDIO_DUCKING:Ljava/lang/String; = "disable_audio_ducking"
.field public static final KEY_DISABLE_DRC:Ljava/lang/String; = "disable_drc"
.field public static final KEY_DISABLE_QUIC:Ljava/lang/String; = "disable_quic"
.field public static final KEY_DISABLE_TELEMETRY:Ljava/lang/String; = "disable_telemetry"
.field public static final KEY_HIDE_AD_UI:Ljava/lang/String; = "hide_ad_ui"
.field public static final KEY_HIDE_MEALBAR_PROMOS:Ljava/lang/String; = "hide_mealbar_promos"
.field public static final KEY_OPT_NETWORK_QUIC:Ljava/lang/String; = "opt_network_quic"
.field public static final KEY_OPT_RAM_CACHE:Ljava/lang/String; = "opt_ram_cache"
.field public static final KEY_OPT_STARTUP_BATTERY:Ljava/lang/String; = "opt_startup_battery"
.field public static final KEY_SANITIZE_SHARES:Ljava/lang/String; = "sanitize_shares"
.field private static final PREFS_NAME:Ljava/lang/String; = "patchlab_music_prefs"
.field private static final TAG:Ljava/lang/String; = "PatchLabMusic"
.field private static volatile sAppContext:Landroid/content/Context;
.field private static volatile sLoggedInit:Z
.field private static volatile sPrefs:Landroid/content/SharedPreferences;
.field private static volatile sLastPivotTabId:Ljava/lang/String;
.method static constructor <clinit>()V
    .locals 3
    const/16 v0, 0x2d
    new-array v0, v0, [Ljava/lang/String;
    const-string v1, "alert_banner_promo.e"
    const/16 v2, 0x0
    aput-object v1, v0, v2
    const-string v1, "music_paid_content_overlay.e"
    const/16 v2, 0x1
    aput-object v1, v0, v2
    const-string v1, "statement_banner"
    const/16 v2, 0x2
    aput-object v1, v0, v2
    const-string v1, "premium_upsell"
    const/16 v2, 0x3
    aput-object v1, v0, v2
    const-string v1, "mealbar_promo"
    const/16 v2, 0x4
    aput-object v1, v0, v2
    const-string v1, "ads_video_with_context"
    const/16 v2, 0x5
    aput-object v1, v0, v2
    const-string v1, "ads_with_context"
    const/16 v2, 0x6
    aput-object v1, v0, v2
    const-string v1, "carousel_ad"
    const/16 v2, 0x7
    aput-object v1, v0, v2
    const-string v1, "in_feed_ad"
    const/16 v2, 0x8
    aput-object v1, v0, v2
    const-string v1, "feed_ad"
    const/16 v2, 0x9
    aput-object v1, v0, v2
    const-string v1, "_ad_slot"
    const/16 v2, 0xa
    aput-object v1, v0, v2
    const-string v1, "ad_card"
    const/16 v2, 0xb
    aput-object v1, v0, v2
    const-string v1, "ad_lockup"
    const/16 v2, 0xc
    aput-object v1, v0, v2
    const-string v1, "promoted_"
    const/16 v2, 0xd
    aput-object v1, v0, v2
    const-string v1, "compact_promoted_"
    const/16 v2, 0xe
    aput-object v1, v0, v2
    const-string v1, "compact_ypc_offer"
    const/16 v2, 0xf
    aput-object v1, v0, v2
    const-string v1, "offer_module_root"
    const/16 v2, 0x10
    aput-object v1, v0, v2
    const-string v1, "paid_content_overlay"
    const/16 v2, 0x11
    aput-object v1, v0, v2
    const-string v1, "banner_text_icon"
    const/16 v2, 0x12
    aput-object v1, v0, v2
    const-string v1, "sponsored_badge"
    const/16 v2, 0x13
    aput-object v1, v0, v2
    const-string v1, "_ad_badge"
    const/16 v2, 0x14
    aput-object v1, v0, v2
    const-string v1, "sparkles_ad"
    const/16 v2, 0x15
    aput-object v1, v0, v2
    const-string v1, "masthead"
    const/16 v2, 0x16
    aput-object v1, v0, v2
    const-string v1, "inline_injection_entrypoint_layout"
    const/16 v2, 0x17
    aput-object v1, v0, v2
    const-string v1, "active_view_display_container"
    const/16 v2, 0x18
    aput-object v1, v0, v2
    const-string v1, "ad_companion"
    const/16 v2, 0x19
    aput-object v1, v0, v2
    const-string v1, "companion_ad"
    const/16 v2, 0x1a
    aput-object v1, v0, v2
    const-string v1, "music_compact_banner.e"
    const/16 v2, 0x1b
    aput-object v1, v0, v2
    const-string v1, "music_premium"
    const/16 v2, 0x1c
    aput-object v1, v0, v2
    const-string v1, "get_premium"
    const/16 v2, 0x1d
    aput-object v1, v0, v2
    const-string v1, "upgrade_button"
    const/16 v2, 0x1e
    aput-object v1, v0, v2
    const-string v1, "unlimited_page"
    const/16 v2, 0x1f
    aput-object v1, v0, v2
    const-string v1, "unlimited_offer"
    const/16 v2, 0x20
    aput-object v1, v0, v2
    const-string v1, "promo_banner"
    const/16 v2, 0x21
    aput-object v1, v0, v2
    const-string v1, "upsell_card"
    const/16 v2, 0x22
    aput-object v1, v0, v2
    const-string v1, "upsell_banner"
    const/16 v2, 0x23
    aput-object v1, v0, v2
    const-string v1, "free_trial"
    const/16 v2, 0x24
    aput-object v1, v0, v2
    const-string v1, "paid_membership"
    const/16 v2, 0x25
    aput-object v1, v0, v2
    const-string v1, "music_pass"
    const/16 v2, 0x26
    aput-object v1, v0, v2
    const-string v1, "offer_banner"
    const/16 v2, 0x27
    aput-object v1, v0, v2
    const-string v1, "ypc_offer"
    const/16 v2, 0x28
    aput-object v1, v0, v2
    const-string v1, "background_promo"
    const/16 v2, 0x29
    aput-object v1, v0, v2
    const-string v1, "offline_promo"
    const/16 v2, 0x2a
    aput-object v1, v0, v2
    const-string v1, "taste_builder_promo"
    const/16 v2, 0x2b
    aput-object v1, v0, v2
    const-string v1, "membership_offer"
    const/16 v2, 0x2c
    aput-object v1, v0, v2
    sput-object v0, Lapp/patchlab/music/PatchLabMusicPrefs;->AD_LITHO_PATTERNS:[Ljava/lang/String;
    const/16 v0, 0xc
    new-array v0, v0, [Ljava/lang/String;
    const-string v1, "_interstitial"
    const/16 v2, 0x0
    aput-object v1, v0, v2
    const-string v1, "music_premium"
    const/16 v2, 0x1
    aput-object v1, v0, v2
    const-string v1, "premium_upsell"
    const/16 v2, 0x2
    aput-object v1, v0, v2
    const-string v1, "premium_promo"
    const/16 v2, 0x3
    aput-object v1, v0, v2
    const-string v1, "mealbar_promo"
    const/16 v2, 0x4
    aput-object v1, v0, v2
    const-string v1, "upsell_dialog"
    const/16 v2, 0x5
    aput-object v1, v0, v2
    const-string v1, "get_music_premium"
    const/16 v2, 0x6
    aput-object v1, v0, v2
    const-string v1, "unlimited_offer"
    const/16 v2, 0x7
    aput-object v1, v0, v2
    const-string v1, "free_trial"
    const/16 v2, 0x8
    aput-object v1, v0, v2
    const-string v1, "paid_membership"
    const/16 v2, 0x9
    aput-object v1, v0, v2
    const-string v1, "music_pass"
    const/16 v2, 0xa
    aput-object v1, v0, v2
    const-string v1, "ypc_get_offers"
    const/16 v2, 0xb
    aput-object v1, v0, v2
    sput-object v0, Lapp/patchlab/music/PatchLabMusicPrefs;->FULLSCREEN_PROMO_TOKENS:[Ljava/lang/String;
    return-void
.end method
.method private constructor <init>()V
    .locals 0
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V
    return-void
.end method
.method public static allowVideoAds(Z)Z
    .locals 1
    invoke-static {}, Lapp/patchlab/music/PatchLabMusicPrefs;->isBlockMusicAds()Z
    move-result v0
    if-eqz v0, :cond_0
    const/4 p0, 0x0
    :cond_0
    return p0
.end method
.method private static containsAscii([BLjava/lang/String;)Z
    .locals 7
    invoke-virtual {p1}, Ljava/lang/String;->length()I
    move-result v0
    array-length v1, p0
    sub-int/2addr v1, v0
    const/4 v2, 0x0
    move v3, v2
    :goto_0
    if-gt v3, v1, :cond_2
    move v4, v2
    :goto_1
    if-ge v4, v0, :cond_0
    add-int v5, v3, v4
    aget-byte v5, p0, v5
    and-int/lit16 v5, v5, 0xff
    invoke-virtual {p1, v4}, Ljava/lang/String;->charAt(I)C
    move-result v6
    if-ne v5, v6, :cond_0
    add-int/lit8 v4, v4, 0x1
    goto :goto_1
    :cond_0
    if-ne v4, v0, :cond_1
    const/4 p0, 0x1
    return p0
    :cond_1
    add-int/lit8 v3, v3, 0x1
    goto :goto_0
    :cond_2
    return v2
.end method
.method public static effectiveDrcEnabled(Z)Z
    .locals 1
    invoke-static {}, Lapp/patchlab/music/PatchLabMusicPrefs;->isDisableDrc()Z
    move-result v0
    if-eqz v0, :cond_0
    const/4 p0, 0x0
    :cond_0
    return p0
.end method
.method public static effectiveEnableQuic(Z)Z
    .locals 1
    invoke-static {}, Lapp/patchlab/music/PatchLabMusicPrefs;->isDisableQuic()Z
    move-result v0
    if-eqz v0, :cond_0
    const/4 p0, 0x0
    :cond_0
    return p0
.end method
.method public static effectiveNetworkQualityEstimator(Z)Z
    .locals 1
    invoke-static {}, Lapp/patchlab/music/PatchLabMusicPrefs;->isOptNetworkQuic()Z
    move-result v0
    if-eqz v0, :cond_0
    const/4 p0, 0x0
    :cond_0
    return p0
.end method
.method public static effectiveSurfaceSecure(Z)Z
    .locals 1
    invoke-static {}, Lapp/patchlab/music/PatchLabMusicPrefs;->isAllowScreenshots()Z
    move-result v0
    if-eqz v0, :cond_0
    const/4 p0, 0x0
    :cond_0
    return p0
.end method
.method public static effectiveSwitchAlpha(F)F
    .locals 1
    invoke-static {}, Lapp/patchlab/music/PatchLabMusicPrefs;->isAudioVideoSwitch()Z
    move-result v0
    if-eqz v0, :cond_0
    const/high16 p0, 0x3f800000    # 1.0f
    :cond_0
    return p0
.end method
.method public static effectiveSwitchAvailable(Z)Z
    .locals 1
    invoke-static {}, Lapp/patchlab/music/PatchLabMusicPrefs;->isAudioVideoSwitch()Z
    move-result v0
    if-eqz v0, :cond_0
    const/4 p0, 0x1
    :cond_0
    return p0
.end method
.method public static effectiveWillPauseWhenDucked(Z)Z
    .locals 1
    invoke-static {}, Lapp/patchlab/music/PatchLabMusicPrefs;->isDisableAudioDucking()Z
    move-result v0
    if-eqz v0, :cond_0
    const/4 p0, 0x0
    :cond_0
    return p0
.end method
.method public static filterAdSlotCount(I)I
    .locals 1
    invoke-static {}, Lapp/patchlab/music/PatchLabMusicPrefs;->isBlockMusicAds()Z
    move-result v0
    if-eqz v0, :cond_0
    const/4 p0, 0x0
    :cond_0
    return p0
.end method
.method public static filterExternalAudioRestriction(Z)Z
    .locals 1
    invoke-static {}, Lapp/patchlab/music/PatchLabMusicPrefs;->isAudioVideoSwitch()Z
    move-result v0
    if-eqz v0, :cond_0
    const/4 p0, 0x0
    :cond_0
    return p0
.end method
.method public static getAppContext()Landroid/content/Context;
    .locals 1
    sget-object v0, Lapp/patchlab/music/PatchLabMusicPrefs;->sAppContext:Landroid/content/Context;
    return-object v0
.end method
.method public static getBool(Ljava/lang/String;Z)Z
    .locals 1
    sget-object v0, Lapp/patchlab/music/PatchLabMusicPrefs;->sPrefs:Landroid/content/SharedPreferences;
    if-nez v0, :cond_0
    return p1
    :cond_0
    :try_start_0
    invoke-interface {v0, p0, p1}, Landroid/content/SharedPreferences;->getBoolean(Ljava/lang/String;Z)Z
    move-result p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0
    return p0
    :catchall_0
    move-exception p0
    return p1
.end method
.method public static hideAdOverlayGroup(Landroid/view/ViewGroup;)V
    .locals 4
    if-eqz p0, :cond_3
    :try_start_0
    invoke-static {}, Lapp/patchlab/music/PatchLabMusicPrefs;->isHideAdUi()Z
    move-result v0
    if-nez v0, :cond_0
    invoke-static {}, Lapp/patchlab/music/PatchLabMusicPrefs;->isBlockMusicAds()Z
    move-result v0
    if-eqz v0, :cond_2
    :cond_0
    invoke-virtual {p0}, Landroid/view/ViewGroup;->getChildCount()I
    move-result v0
    const/4 v1, 0x0
    :goto_0
    if-ge v1, v0, :cond_2
    invoke-virtual {p0, v1}, Landroid/view/ViewGroup;->getChildAt(I)Landroid/view/View;
    move-result-object v2
    if-eqz v2, :cond_1
    const/16 v3, 0x8
    invoke-virtual {v2, v3}, Landroid/view/View;->setVisibility(I)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0
    :cond_1
    add-int/lit8 v1, v1, 0x1
    goto :goto_0
    :catchall_0
    move-exception p0
    :cond_2
    nop
    :cond_3
    return-void
.end method
.method public static hideAdView(Landroid/view/View;)V
    .locals 1
    if-eqz p0, :cond_1
    :try_start_0
    invoke-static {}, Lapp/patchlab/music/PatchLabMusicPrefs;->isHideAdUi()Z
    move-result v0
    if-eqz v0, :cond_0
    const/16 v0, 0x8
    invoke-virtual {p0, v0}, Landroid/view/View;->setVisibility(I)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0
    goto :goto_0
    :catchall_0
    move-exception p0
    :cond_0
    :goto_0
    nop
    :cond_1
    return-void
.end method
.method public static hideMealbarView(Landroid/view/View;)V
    .locals 1
    if-eqz p0, :cond_1
    :try_start_0
    invoke-static {}, Lapp/patchlab/music/PatchLabMusicPrefs;->isHideMealbarPromos()Z
    move-result v0
    if-eqz v0, :cond_0
    const/16 v0, 0x8
    invoke-virtual {p0, v0}, Landroid/view/View;->setVisibility(I)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0
    goto :goto_0
    :catchall_0
    move-exception p0
    :cond_0
    :goto_0
    nop
    :cond_1
    return-void
.end method
.method public static hidePremiumBottomSheet(Landroid/view/View;)V
    .locals 2
    if-eqz p0, :cond_1
    invoke-static {}, Lapp/patchlab/music/PatchLabMusicPrefs;->isHideMealbarPromos()Z
    move-result v0
    if-nez v0, :cond_0
    goto :goto_1
    :cond_0
    :try_start_0
    invoke-virtual {p0}, Landroid/view/View;->getViewTreeObserver()Landroid/view/ViewTreeObserver;
    move-result-object v0
    new-instance v1, Lapp/patchlab/music/PatchLabMusicPrefs${'$'}1;
    invoke-direct {v1, p0}, Lapp/patchlab/music/PatchLabMusicPrefs${'$'}1;-><init>(Landroid/view/View;)V
    invoke-virtual {v0, v1}, Landroid/view/ViewTreeObserver;->addOnGlobalLayoutListener(Landroid/view/ViewTreeObserver${'$'}OnGlobalLayoutListener;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0
    goto :goto_0
    :catchall_0
    move-exception p0
    :goto_0
    nop
    return-void
    :cond_1
    :goto_1
    return-void
.end method
.method public static init(Landroid/content/Context;)V
    .locals 12
    if-nez p0, :cond_0
    return-void
    :cond_0
    :try_start_0
    sget-object v0, Lapp/patchlab/music/PatchLabMusicPrefs;->sAppContext:Landroid/content/Context;
    if-nez v0, :cond_2
    invoke-virtual {p0}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;
    move-result-object v0
    if-eqz v0, :cond_1
    move-object p0, v0
    :cond_1
    sput-object p0, Lapp/patchlab/music/PatchLabMusicPrefs;->sAppContext:Landroid/content/Context;
    :cond_2
    sget-object p0, Lapp/patchlab/music/PatchLabMusicPrefs;->sPrefs:Landroid/content/SharedPreferences;
    if-nez p0, :cond_4
    const-class p0, Lapp/patchlab/music/PatchLabMusicPrefs;
    monitor-enter p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1
    :try_start_1
    sget-object v0, Lapp/patchlab/music/PatchLabMusicPrefs;->sPrefs:Landroid/content/SharedPreferences;
    if-nez v0, :cond_3
    sget-object v0, Lapp/patchlab/music/PatchLabMusicPrefs;->sAppContext:Landroid/content/Context;
    if-eqz v0, :cond_3
    sget-object v0, Lapp/patchlab/music/PatchLabMusicPrefs;->sAppContext:Landroid/content/Context;
    const-string v1, "patchlab_music_prefs"
    const/4 v2, 0x0
    invoke-virtual {v0, v1, v2}, Landroid/content/Context;->getSharedPreferences(Ljava/lang/String;I)Landroid/content/SharedPreferences;
    move-result-object v0
    sput-object v0, Lapp/patchlab/music/PatchLabMusicPrefs;->sPrefs:Landroid/content/SharedPreferences;
    :cond_3
    monitor-exit p0
    goto :goto_0
    :catchall_0
    move-exception v0
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0
    :try_start_2
    throw v0
    :cond_4
    :goto_0
    sget-boolean p0, Lapp/patchlab/music/PatchLabMusicPrefs;->sLoggedInit:Z
    if-nez p0, :cond_5
    const/4 p0, 0x1
    sput-boolean p0, Lapp/patchlab/music/PatchLabMusicPrefs;->sLoggedInit:Z
    const-string p0, "PatchLabMusic"
    invoke-static {}, Lapp/patchlab/music/PatchLabMusicPrefs;->isBlockMusicAds()Z
    move-result v0
    invoke-static {}, Lapp/patchlab/music/PatchLabMusicPrefs;->isBackgroundPlayback()Z
    move-result v1
    invoke-static {}, Lapp/patchlab/music/PatchLabMusicPrefs;->isAudioVideoSwitch()Z
    move-result v2
    invoke-static {}, Lapp/patchlab/music/PatchLabMusicPrefs;->isOptRamCache()Z
    move-result v3
    invoke-static {}, Lapp/patchlab/music/PatchLabMusicPrefs;->isOptStartupBattery()Z
    move-result v4
    invoke-static {}, Lapp/patchlab/music/PatchLabMusicPrefs;->isDisableTelemetry()Z
    move-result v5
    invoke-static {}, Lapp/patchlab/music/PatchLabMusicPrefs;->isOptNetworkQuic()Z
    move-result v6
    invoke-static {}, Lapp/patchlab/music/PatchLabMusicPrefs;->isHideAdUi()Z
    move-result v7
    invoke-static {}, Lapp/patchlab/music/PatchLabMusicPrefs;->isDisableDrc()Z
    move-result v8
    invoke-static {}, Lapp/patchlab/music/PatchLabMusicPrefs;->isAiDjBridge()Z
    move-result v9
    new-instance v10, Ljava/lang/StringBuilder;
    invoke-direct {v10}, Ljava/lang/StringBuilder;-><init>()V
    const-string v11, "PatchLab Music runtime initialized (blockAds="
    invoke-virtual {v10, v11}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    move-result-object v10
    invoke-virtual {v10, v0}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;
    move-result-object v0
    const-string v10, ", bgPlay="
    invoke-virtual {v0, v10}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    move-result-object v0
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;
    move-result-object v0
    const-string v1, ", avSwitch="
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    move-result-object v0
    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;
    move-result-object v0
    const-string v1, ", ramOpt="
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    move-result-object v0
    invoke-virtual {v0, v3}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;
    move-result-object v0
    const-string v1, ", startupOpt="
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    move-result-object v0
    invoke-virtual {v0, v4}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;
    move-result-object v0
    const-string v1, ", noTelemetry="
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    move-result-object v0
    invoke-virtual {v0, v5}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;
    move-result-object v0
    const-string v1, ", netOpt="
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    move-result-object v0
    invoke-virtual {v0, v6}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;
    move-result-object v0
    const-string v1, ", hideAdUi="
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    move-result-object v0
    invoke-virtual {v0, v7}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;
    move-result-object v0
    const-string v1, ", noDrc="
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    move-result-object v0
    invoke-virtual {v0, v8}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;
    move-result-object v0
    const-string v1, ", aiDjBridge="
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    move-result-object v0
    invoke-virtual {v0, v9}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;
    move-result-object v0
    const-string v1, ")"
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    move-result-object v0
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;
    move-result-object v0
    invoke-static {p0, v0}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1
    goto :goto_1
    :catchall_1
    move-exception p0
    :cond_5
    :goto_1
    nop
    return-void
.end method
.method public static isAiDjBridge()Z
    .locals 2
    const-string v0, "ai_dj_bridge"
    const/4 v1, 0x0
    invoke-static {v0, v1}, Lapp/patchlab/music/PatchLabMusicPrefs;->getBool(Ljava/lang/String;Z)Z
    move-result v0
    return v0
.end method
.method public static isAllowScreenshots()Z
    .locals 2
    const-string v0, "allow_screenshots"
    const/4 v1, 0x1
    invoke-static {v0, v1}, Lapp/patchlab/music/PatchLabMusicPrefs;->getBool(Ljava/lang/String;Z)Z
    move-result v0
    return v0
.end method
.method public static isAudioVideoSwitch()Z
    .locals 2
    const-string v0, "audio_video_switch"
    const/4 v1, 0x1
    invoke-static {v0, v1}, Lapp/patchlab/music/PatchLabMusicPrefs;->getBool(Ljava/lang/String;Z)Z
    move-result v0
    return v0
.end method
.method public static isBackgroundPlayback()Z
    .locals 2
    const-string v0, "background_playback"
    const/4 v1, 0x1
    invoke-static {v0, v1}, Lapp/patchlab/music/PatchLabMusicPrefs;->getBool(Ljava/lang/String;Z)Z
    move-result v0
    return v0
.end method
.method public static isBlockMusicAds()Z
    .locals 2
    const-string v0, "block_music_ads"
    const/4 v1, 0x1
    invoke-static {v0, v1}, Lapp/patchlab/music/PatchLabMusicPrefs;->getBool(Ljava/lang/String;Z)Z
    move-result v0
    return v0
.end method
.method public static isDisableAudioDucking()Z
    .locals 2
    const-string v0, "disable_audio_ducking"
    const/4 v1, 0x0
    invoke-static {v0, v1}, Lapp/patchlab/music/PatchLabMusicPrefs;->getBool(Ljava/lang/String;Z)Z
    move-result v0
    return v0
.end method
.method public static isDisableDrc()Z
    .locals 2
    const-string v0, "disable_drc"
    const/4 v1, 0x1
    invoke-static {v0, v1}, Lapp/patchlab/music/PatchLabMusicPrefs;->getBool(Ljava/lang/String;Z)Z
    move-result v0
    return v0
.end method
.method public static isDisableQuic()Z
    .locals 2
    const-string v0, "disable_quic"
    const/4 v1, 0x0
    invoke-static {v0, v1}, Lapp/patchlab/music/PatchLabMusicPrefs;->getBool(Ljava/lang/String;Z)Z
    move-result v0
    return v0
.end method
.method public static isDisableTelemetry()Z
    .locals 2
    const-string v0, "disable_telemetry"
    const/4 v1, 0x1
    invoke-static {v0, v1}, Lapp/patchlab/music/PatchLabMusicPrefs;->getBool(Ljava/lang/String;Z)Z
    move-result v0
    return v0
.end method
.method public static isFullscreenPromoDialog([B)Z
    .locals 5
    invoke-static {}, Lapp/patchlab/music/PatchLabMusicPrefs;->isBlockMusicAds()Z
    move-result v0
    const/4 v1, 0x0
    if-nez v0, :cond_0
    invoke-static {}, Lapp/patchlab/music/PatchLabMusicPrefs;->isHideMealbarPromos()Z
    move-result v0
    if-nez v0, :cond_0
    return v1
    :cond_0
    if-eqz p0, :cond_4
    array-length v0, p0
    const/4 v2, 0x6
    if-ge v0, v2, :cond_1
    goto :goto_1
    :cond_1
    :try_start_0
    sget-object v0, Lapp/patchlab/music/PatchLabMusicPrefs;->FULLSCREEN_PROMO_TOKENS:[Ljava/lang/String;
    array-length v2, v0
    move v3, v1
    :goto_0
    if-ge v3, v2, :cond_3
    aget-object v4, v0, v3
    invoke-static {p0, v4}, Lapp/patchlab/music/PatchLabMusicPrefs;->containsAscii([BLjava/lang/String;)Z
    move-result v4
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0
    if-eqz v4, :cond_2
    const/4 p0, 0x1
    return p0
    :cond_2
    add-int/lit8 v3, v3, 0x1
    goto :goto_0
    :catchall_0
    move-exception p0
    :cond_3
    nop
    return v1
    :cond_4
    :goto_1
    return v1
.end method
.method public static isHideAdUi()Z
    .locals 2
    const-string v0, "hide_ad_ui"
    const/4 v1, 0x1
    invoke-static {v0, v1}, Lapp/patchlab/music/PatchLabMusicPrefs;->getBool(Ljava/lang/String;Z)Z
    move-result v0
    return v0
.end method
.method public static isHideMealbarPromos()Z
    .locals 2
    const-string v0, "hide_mealbar_promos"
    const/4 v1, 0x1
    invoke-static {v0, v1}, Lapp/patchlab/music/PatchLabMusicPrefs;->getBool(Ljava/lang/String;Z)Z
    move-result v0
    return v0
.end method
.method public static isOptNetworkQuic()Z
    .locals 2
    const-string v0, "opt_network_quic"
    const/4 v1, 0x1
    invoke-static {v0, v1}, Lapp/patchlab/music/PatchLabMusicPrefs;->getBool(Ljava/lang/String;Z)Z
    move-result v0
    return v0
.end method
.method public static isOptRamCache()Z
    .locals 2
    const-string v0, "opt_ram_cache"
    const/4 v1, 0x1
    invoke-static {v0, v1}, Lapp/patchlab/music/PatchLabMusicPrefs;->getBool(Ljava/lang/String;Z)Z
    move-result v0
    return v0
.end method
.method public static isOptStartupBattery()Z
    .locals 2
    const-string v0, "opt_startup_battery"
    const/4 v1, 0x1
    invoke-static {v0, v1}, Lapp/patchlab/music/PatchLabMusicPrefs;->getBool(Ljava/lang/String;Z)Z
    move-result v0
    return v0
.end method
.method public static isSanitizeShares()Z
    .locals 2
    const-string v0, "sanitize_shares"
    const/4 v1, 0x1
    invoke-static {v0, v1}, Lapp/patchlab/music/PatchLabMusicPrefs;->getBool(Ljava/lang/String;Z)Z
    move-result v0
    return v0
.end method
.method public static isSponsoredOrPromoLitho(Ljava/lang/String;Ljava/lang/StringBuilder;Ljava/lang/String;)Z
    .locals 6
    invoke-static {}, Lapp/patchlab/music/PatchLabMusicPrefs;->isBlockMusicAds()Z
    move-result v0
    const/4 v1, 0x0
    if-nez v0, :cond_0
    invoke-static {}, Lapp/patchlab/music/PatchLabMusicPrefs;->isHideMealbarPromos()Z
    move-result v0
    if-nez v0, :cond_0
    return v1
    :cond_0
    :try_start_0
    sget-object v0, Lapp/patchlab/music/PatchLabMusicPrefs;->AD_LITHO_PATTERNS:[Ljava/lang/String;
    const/4 v2, 0x7
    const/4 v3, 0x1
    if-eqz p0, :cond_2
    invoke-virtual {p0}, Ljava/lang/String;->length()I
    move-result v4
    if-lt v4, v2, :cond_2
    move v4, v1
    :goto_0
    array-length v5, v0
    if-ge v4, v5, :cond_2
    aget-object v5, v0, v4
    invoke-virtual {p0, v5}, Ljava/lang/String;->indexOf(Ljava/lang/String;)I
    move-result v5
    if-ltz v5, :cond_1
    return v3
    :cond_1
    add-int/lit8 v4, v4, 0x1
    goto :goto_0
    :cond_2
    if-eqz p1, :cond_4
    invoke-virtual {p1}, Ljava/lang/StringBuilder;->length()I
    move-result p0
    if-lt p0, v2, :cond_4
    move p0, v1
    :goto_1
    array-length v4, v0
    if-ge p0, v4, :cond_4
    aget-object v4, v0, p0
    invoke-virtual {p1, v4}, Ljava/lang/StringBuilder;->indexOf(Ljava/lang/String;)I
    move-result v4
    if-ltz v4, :cond_3
    return v3
    :cond_3
    add-int/lit8 p0, p0, 0x1
    goto :goto_1
    :cond_4
    if-eqz p2, :cond_6
    invoke-virtual {p2}, Ljava/lang/String;->length()I
    move-result p0
    if-lt p0, v2, :cond_6
    move p0, v1
    :goto_2
    array-length p1, v0
    if-ge p0, p1, :cond_6
    aget-object p1, v0, p0
    invoke-virtual {p2, p1}, Ljava/lang/String;->indexOf(Ljava/lang/String;)I
    move-result p1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0
    if-ltz p1, :cond_5
    return v3
    :cond_5
    add-int/lit8 p0, p0, 0x1
    goto :goto_2
    :catchall_0
    move-exception p0
    :cond_6
    nop
    return v1
.end method
.method public static sanitizeCharSequence(Ljava/lang/CharSequence;)Ljava/lang/CharSequence;
    .locals 2
    if-nez p0, :cond_0
    const/4 p0, 0x0
    return-object p0
    :cond_0
    invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;
    move-result-object v0
    invoke-static {v0}, Lapp/patchlab/music/PatchLabMusicPrefs;->sanitizeShareText(Ljava/lang/String;)Ljava/lang/String;
    move-result-object v1
    invoke-virtual {v1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
    move-result v0
    if-eqz v0, :cond_1
    goto :goto_0
    :cond_1
    move-object p0, v1
    :goto_0
    return-object p0
.end method
.method public static sanitizeShareText(Ljava/lang/String;)Ljava/lang/String;
    .locals 14
    invoke-static {}, Lapp/patchlab/music/PatchLabMusicPrefs;->isSanitizeShares()Z
    move-result v0
    if-eqz v0, :cond_d
    if-eqz p0, :cond_d
    invoke-virtual {p0}, Ljava/lang/String;->isEmpty()Z
    move-result v0
    if-eqz v0, :cond_0
    goto/16 :goto_9
    :cond_0
    const-string v0, "youtube.com/"
    invoke-virtual {p0, v0}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
    move-result v1
    const-string v2, "youtu.be/"
    if-nez v1, :cond_1
    invoke-virtual {p0, v2}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
    move-result v1
    if-nez v1, :cond_1
    return-object p0
    :cond_1
    :try_start_0
    invoke-virtual {p0}, Ljava/lang/String;->length()I
    move-result v1
    new-instance v3, Ljava/lang/StringBuilder;
    invoke-direct {v3, v1}, Ljava/lang/StringBuilder;-><init>(I)V
    const/4 v4, 0x0
    move v5, v4
    :goto_0
    if-ge v5, v1, :cond_c
    const/16 v6, 0x3f
    invoke-virtual {p0, v6, v5}, Ljava/lang/String;->indexOf(II)I
    move-result v7
    if-gez v7, :cond_2
    invoke-virtual {v3, p0, v5, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/CharSequence;II)Ljava/lang/StringBuilder;
    goto/16 :goto_8
    :cond_2
    add-int/lit8 v8, v7, 0x1
    move v9, v8
    :goto_1
    if-ge v9, v1, :cond_3
    invoke-virtual {p0, v9}, Ljava/lang/String;->charAt(I)C
    move-result v10
    invoke-static {v10}, Ljava/lang/Character;->isWhitespace(C)Z
    move-result v10
    if-nez v10, :cond_3
    add-int/lit8 v9, v9, 0x1
    goto :goto_1
    :cond_3
    const-string v10, "http"
    invoke-virtual {p0, v10, v5}, Ljava/lang/String;->indexOf(Ljava/lang/String;I)I
    move-result v10
    if-lt v10, v5, :cond_4
    if-ge v10, v7, :cond_4
    goto :goto_2
    :cond_4
    move v10, v5
    :goto_2
    invoke-virtual {p0, v10, v7}, Ljava/lang/String;->substring(II)Ljava/lang/String;
    move-result-object v10
    invoke-virtual {v10, v0}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
    move-result v11
    if-nez v11, :cond_5
    invoke-virtual {v10, v2}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
    move-result v10
    if-nez v10, :cond_5
    invoke-virtual {v3, p0, v5, v9}, Ljava/lang/StringBuilder;->append(Ljava/lang/CharSequence;II)Ljava/lang/StringBuilder;
    nop
    goto :goto_7
    :cond_5
    invoke-virtual {v3, p0, v5, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/CharSequence;II)Ljava/lang/StringBuilder;
    invoke-virtual {p0, v8, v9}, Ljava/lang/String;->substring(II)Ljava/lang/String;
    move-result-object v5
    const-string v7, "&"
    invoke-virtual {v5, v7}, Ljava/lang/String;->split(Ljava/lang/String;)[Ljava/lang/String;
    move-result-object v5
    nop
    array-length v7, v5
    const/4 v8, 0x1
    move v10, v4
    :goto_3
    if-ge v10, v7, :cond_b
    aget-object v11, v5, v10
    invoke-virtual {v11}, Ljava/lang/String;->isEmpty()Z
    move-result v12
    if-eqz v12, :cond_6
    goto :goto_6
    :cond_6
    const/16 v12, 0x3d
    invoke-virtual {v11, v12}, Ljava/lang/String;->indexOf(I)I
    move-result v12
    if-ltz v12, :cond_7
    invoke-virtual {v11, v4, v12}, Ljava/lang/String;->substring(II)Ljava/lang/String;
    move-result-object v12
    goto :goto_4
    :cond_7
    move-object v12, v11
    :goto_4
    const-string v13, "si"
    invoke-virtual {v13, v12}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
    move-result v13
    if-nez v13, :cond_a
    const-string v13, "pp"
    invoke-virtual {v13, v12}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
    move-result v13
    if-nez v13, :cond_a
    const-string v13, "feature"
    invoke-virtual {v13, v12}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
    move-result v13
    if-nez v13, :cond_a
    const-string v13, "utm_"
    invoke-virtual {v12, v13}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z
    move-result v12
    if-eqz v12, :cond_8
    goto :goto_6
    :cond_8
    if-eqz v8, :cond_9
    move v8, v6
    goto :goto_5
    :cond_9
    const/16 v8, 0x26
    :goto_5
    invoke-virtual {v3, v8}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;
    move-result-object v8
    invoke-virtual {v8, v11}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    move v8, v4
    :cond_a
    :goto_6
    add-int/lit8 v10, v10, 0x1
    goto :goto_3
    :cond_b
    nop
    nop
    :goto_7
    move v5, v9
    goto/16 :goto_0
    :cond_c
    :goto_8
    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;
    move-result-object p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0
    return-object p0
    :catchall_0
    move-exception v0
    return-object p0
    :cond_d
    :goto_9
    return-object p0
.end method
.method public static scaleGlideScreens(F)F
    .locals 2
    invoke-static {}, Lapp/patchlab/music/PatchLabMusicPrefs;->isOptRamCache()Z
    move-result v0
    if-nez v0, :cond_0
    return p0
    :cond_0
    const/high16 v0, 0x3f000000    # 0.5f
    mul-float/2addr p0, v0
    const/high16 v0, 0x3e800000    # 0.25f
    cmpg-float v1, p0, v0
    if-gez v1, :cond_1
    move p0, v0
    :cond_1
    return p0
.end method
.method public static setBool(Ljava/lang/String;Z)V
    .locals 1
    sget-object v0, Lapp/patchlab/music/PatchLabMusicPrefs;->sPrefs:Landroid/content/SharedPreferences;
    if-eqz v0, :cond_0
    :try_start_0
    invoke-interface {v0}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences${'$'}Editor;
    move-result-object v0
    invoke-interface {v0, p0, p1}, Landroid/content/SharedPreferences${'$'}Editor;->putBoolean(Ljava/lang/String;Z)Landroid/content/SharedPreferences${'$'}Editor;
    move-result-object p0
    invoke-interface {p0}, Landroid/content/SharedPreferences${'$'}Editor;->apply()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0
    goto :goto_0
    :catchall_0
    move-exception p0
    :goto_0
    nop
    :cond_0
    return-void
.end method
.method public static recordPivotTabId(Ljava/lang/String;)V
    .locals 0
    sput-object p0, Lapp/patchlab/music/PatchLabMusicPrefs;->sLastPivotTabId:Ljava/lang/String;
    return-void
.end method
.method private static isUpgradeToken(Ljava/lang/String;)Z
    .locals 2
    const/4 v0, 0x0
    if-nez p0, :cond_0
    return v0
    :cond_0
    sget-object v1, Ljava/util/Locale;->US:Ljava/util/Locale;
    invoke-virtual {p0, v1}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;
    move-result-object p0
    const-string v1, "unlimited"
    invoke-virtual {p0, v1}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
    move-result v1
    if-nez v1, :cond_1
    const-string v1, "upgrade"
    invoke-virtual {p0, v1}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
    move-result v1
    if-nez v1, :cond_1
    const-string v1, "actualizar"
    invoke-virtual {p0, v1}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
    move-result v1
    if-nez v1, :cond_1
    const-string v1, "premium"
    invoke-virtual {p0, v1}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
    move-result v1
    if-nez v1, :cond_1
    const-string v1, "mejorar"
    invoke-virtual {p0, v1}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
    move-result v1
    if-eqz v1, :cond_2
    :cond_1
    const/4 v0, 0x1
    :cond_2
    return v0
.end method
.method private static viewContainsUpgradeLabel(Landroid/view/View;)Z
    .locals 4
    const/4 v0, 0x0
    if-nez p0, :cond_0
    return v0
    :cond_0
    instance-of v1, p0, Landroid/widget/TextView;
    if-eqz v1, :cond_1
    move-object v1, p0
    check-cast v1, Landroid/widget/TextView;
    invoke-virtual {v1}, Landroid/widget/TextView;->getText()Ljava/lang/CharSequence;
    move-result-object v1
    if-eqz v1, :cond_1
    invoke-interface {v1}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;
    move-result-object v1
    invoke-static {v1}, Lapp/patchlab/music/PatchLabMusicPrefs;->isUpgradeToken(Ljava/lang/String;)Z
    move-result v1
    if-eqz v1, :cond_1
    const/4 v0, 0x1
    return v0
    :cond_1
    instance-of v1, p0, Landroid/view/ViewGroup;
    if-eqz v1, :cond_3
    check-cast p0, Landroid/view/ViewGroup;
    invoke-virtual {p0}, Landroid/view/ViewGroup;->getChildCount()I
    move-result v1
    const/4 v2, 0x0
    :goto_0
    if-ge v2, v1, :cond_3
    invoke-virtual {p0, v2}, Landroid/view/ViewGroup;->getChildAt(I)Landroid/view/View;
    move-result-object v3
    invoke-static {v3}, Lapp/patchlab/music/PatchLabMusicPrefs;->viewContainsUpgradeLabel(Landroid/view/View;)Z
    move-result v3
    if-eqz v3, :cond_2
    const/4 v0, 0x1
    return v0
    :cond_2
    add-int/lit8 v2, v2, 0x1
    goto :goto_0
    :cond_3
    return v0
.end method
.method public static hideUpgradePivotTab(Landroid/view/View;)V
    .locals 2
    sget-object v0, Lapp/patchlab/music/PatchLabMusicPrefs;->sLastPivotTabId:Ljava/lang/String;
    const/4 v1, 0x0
    sput-object v1, Lapp/patchlab/music/PatchLabMusicPrefs;->sLastPivotTabId:Ljava/lang/String;
    if-nez p0, :cond_0
    return-void
    :cond_0
    :try_start_0
    invoke-static {}, Lapp/patchlab/music/PatchLabMusicPrefs;->isHideMealbarPromos()Z
    move-result v1
    if-nez v1, :cond_1
    return-void
    :cond_1
    invoke-static {v0}, Lapp/patchlab/music/PatchLabMusicPrefs;->isUpgradeToken(Ljava/lang/String;)Z
    move-result v0
    if-nez v0, :cond_2
    invoke-static {p0}, Lapp/patchlab/music/PatchLabMusicPrefs;->viewContainsUpgradeLabel(Landroid/view/View;)Z
    move-result v0
    if-eqz v0, :cond_3
    :cond_2
    const/16 v0, 0x8
    invoke-virtual {p0, v0}, Landroid/view/View;->setVisibility(I)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0
    :catchall_0
    :cond_3
    return-void
.end method
.method public static unwrapRedirectUri(Landroid/net/Uri;)Landroid/net/Uri;
    .locals 3
    if-eqz p0, :cond_4
    invoke-static {}, Lapp/patchlab/music/PatchLabMusicPrefs;->isSanitizeShares()Z
    move-result v0
    if-nez v0, :cond_0
    goto :goto_0
    :cond_0
    :try_start_0
    invoke-virtual {p0}, Landroid/net/Uri;->getHost()Ljava/lang/String;
    move-result-object v0
    invoke-virtual {p0}, Landroid/net/Uri;->getPath()Ljava/lang/String;
    move-result-object v1
    if-eqz v0, :cond_3
    const-string v2, "/redirect"
    invoke-virtual {v2, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
    move-result v1
    if-eqz v1, :cond_3
    sget-object v1, Ljava/util/Locale;->US:Ljava/util/Locale;
    invoke-virtual {v0, v1}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;
    move-result-object v0
    const-string v1, "youtube.com"
    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
    move-result v1
    if-nez v1, :cond_1
    const-string v1, ".youtube.com"
    invoke-virtual {v0, v1}, Ljava/lang/String;->endsWith(Ljava/lang/String;)Z
    move-result v1
    if-nez v1, :cond_1
    const-string v1, "youtu.be"
    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
    move-result v1
    if-nez v1, :cond_1
    const-string v1, ".youtu.be"
    invoke-virtual {v0, v1}, Ljava/lang/String;->endsWith(Ljava/lang/String;)Z
    move-result v0
    if-eqz v0, :cond_3
    :cond_1
    const-string v0, "q"
    invoke-virtual {p0, v0}, Landroid/net/Uri;->getQueryParameter(Ljava/lang/String;)Ljava/lang/String;
    move-result-object v0
    if-eqz v0, :cond_3
    const-string v1, "http://"
    invoke-virtual {v0, v1}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z
    move-result v1
    if-nez v1, :cond_2
    const-string v1, "https://"
    invoke-virtual {v0, v1}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z
    move-result v1
    if-eqz v1, :cond_3
    :cond_2
    invoke-static {v0}, Landroid/net/Uri;->parse(Ljava/lang/String;)Landroid/net/Uri;
    move-result-object p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0
    return-object p0
    :catchall_0
    move-exception v0
    :cond_3
    nop
    return-object p0
    :cond_4
    :goto_0
    return-object p0
.end method
.method public static getUiLanguage()Ljava/lang/String;
    .locals 3
    const-string v0, "auto"
    sget-object v1, Lapp/patchlab/music/PatchLabMusicPrefs;->sPrefs:Landroid/content/SharedPreferences;
    if-nez v1, :cond_pl_has_prefs
    return-object v0
    :cond_pl_has_prefs
    :try_start_pl_lang
    const-string v2, "ui_language"
    invoke-interface {v1, v2, v0}, Landroid/content/SharedPreferences;->getString(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
    move-result-object v1
    if-eqz v1, :cond_pl_ret_auto
    const-string v2, "en"
    invoke-virtual {v2, v1}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z
    move-result v2
    if-eqz v2, :cond_pl_chk_es
    const-string v1, "en"
    return-object v1
    :cond_pl_chk_es
    const-string v2, "es"
    invoke-virtual {v2, v1}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z
    move-result v2
    if-eqz v2, :cond_pl_ret_auto
    const-string v1, "es"
    return-object v1
    :try_end_pl_lang
    .catchall {:try_start_pl_lang .. :try_end_pl_lang} :catchall_pl_lang
    :catchall_pl_lang
    :cond_pl_ret_auto
    return-object v0
.end method
.method public static isSpanishUi()Z
    .locals 3
    invoke-static {}, Lapp/patchlab/music/PatchLabMusicPrefs;->getUiLanguage()Ljava/lang/String;
    move-result-object v0
    const-string v1, "es"
    invoke-virtual {v1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
    move-result v2
    if-eqz v2, :cond_pl_chk_en
    const/4 v0, 0x1
    return v0
    :cond_pl_chk_en
    const-string v2, "en"
    invoke-virtual {v2, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
    move-result v2
    if-eqz v2, :cond_pl_auto
    const/4 v0, 0x0
    return v0
    :cond_pl_auto
    :try_start_pl_loc
    invoke-static {}, Ljava/util/Locale;->getDefault()Ljava/util/Locale;
    move-result-object v0
    if-eqz v0, :cond_pl_not_es
    invoke-virtual {v0}, Ljava/util/Locale;->getLanguage()Ljava/lang/String;
    move-result-object v0
    invoke-virtual {v1, v0}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z
    move-result v0
    return v0
    :try_end_pl_loc
    .catchall {:try_start_pl_loc .. :try_end_pl_loc} :catchall_pl_loc
    :catchall_pl_loc
    :cond_pl_not_es
    const/4 v0, 0x0
    return v0
.end method
.method public static cycleUiLanguage()Ljava/lang/String;
    .locals 3
    invoke-static {}, Lapp/patchlab/music/PatchLabMusicPrefs;->getUiLanguage()Ljava/lang/String;
    move-result-object v0
    const-string v1, "auto"
    invoke-virtual {v1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
    move-result v2
    if-eqz v2, :cond_pl_was_en
    const-string v0, "en"
    goto :goto_pl_save
    :cond_pl_was_en
    const-string v2, "en"
    invoke-virtual {v2, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
    move-result v2
    if-eqz v2, :cond_pl_to_auto
    const-string v0, "es"
    goto :goto_pl_save
    :cond_pl_to_auto
    move-object v0, v1
    :goto_pl_save
    sget-object v1, Lapp/patchlab/music/PatchLabMusicPrefs;->sPrefs:Landroid/content/SharedPreferences;
    if-eqz v1, :cond_pl_done
    :try_start_pl_save
    invoke-interface {v1}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences${'$'}Editor;
    move-result-object v1
    const-string v2, "ui_language"
    invoke-interface {v1, v2, v0}, Landroid/content/SharedPreferences${'$'}Editor;->putString(Ljava/lang/String;Ljava/lang/String;)Landroid/content/SharedPreferences${'$'}Editor;
    move-result-object v1
    invoke-interface {v1}, Landroid/content/SharedPreferences${'$'}Editor;->apply()V
    :try_end_pl_save
    .catchall {:try_start_pl_save .. :try_end_pl_save} :catchall_pl_save
    :catchall_pl_save
    :cond_pl_done
    return-object v0
.end method
.method public static uiLanguageButtonLabel()Ljava/lang/String;
    .locals 2
    invoke-static {}, Lapp/patchlab/music/PatchLabMusicPrefs;->getUiLanguage()Ljava/lang/String;
    move-result-object v0
    const-string v1, "en"
    invoke-virtual {v1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
    move-result v1
    if-eqz v1, :cond_pl_lbl_es
    const-string v0, "Language: English"
    return-object v0
    :cond_pl_lbl_es
    const-string v1, "es"
    invoke-virtual {v1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
    move-result v1
    if-eqz v1, :cond_pl_lbl_auto
    const-string v0, "Idioma: Espa\u00f1ol"
    return-object v0
    :cond_pl_lbl_auto
    invoke-static {}, Lapp/patchlab/music/PatchLabMusicPrefs;->isSpanishUi()Z
    move-result v0
    if-eqz v0, :cond_pl_lbl_auto_en
    const-string v0, "Idioma: Auto"
    return-object v0
    :cond_pl_lbl_auto_en
    const-string v0, "Language: Auto"
    return-object v0
.end method
""".trimIndent()

internal fun patchLabMusicSettingsDex(): InputStream =
    assembleSmaliClassesToDex(SMALI_CLASS_0, SMALI_CLASS_1, SMALI_CLASS_2, SMALI_CLASS_MENU_LANG, SMALI_CLASS_3, SMALI_CLASS_4, SMALI_CLASS_5, SMALI_CLASS_BRIDGE_INNER_0)
