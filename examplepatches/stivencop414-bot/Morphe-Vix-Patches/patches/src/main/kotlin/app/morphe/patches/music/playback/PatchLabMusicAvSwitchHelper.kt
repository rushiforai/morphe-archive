package app.morphe.patches.music.playback

import app.morphe.util.assembleSmaliClassesToDex
import java.io.InputStream

internal const val PATCHLAB_MUSIC_AVSWITCH_DESCRIPTOR = "Lapp/patchlab/music/PatchLabMusicAvSwitch;"

private val AV_SMALI_CLASS_0 = """
.class Lapp/patchlab/music/PatchLabMusicAvSwitch${'$'}1;
.super Ljava/util/LinkedHashMap;
.source "PatchLabMusicAvSwitch.java"
.annotation system Ldalvik/annotation/EnclosingClass;
    value = Lapp/patchlab/music/PatchLabMusicAvSwitch;
.end annotation
.annotation system Ldalvik/annotation/InnerClass;
    accessFlags = 0x0
    name = null
.end annotation
.annotation system Ldalvik/annotation/Signature;
    value = {
        "Ljava/util/LinkedHashMap<",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        ">;"
    }
.end annotation
.method constructor <init>(IFZ)V
    .locals 0
    invoke-direct {p0, p1, p2, p3}, Ljava/util/LinkedHashMap;-><init>(IFZ)V
    return-void
.end method
.method protected removeEldestEntry(Ljava/util/Map${'$'}Entry;)Z
    .locals 1
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "(",
            "Ljava/util/Map${'$'}Entry<",
            "Ljava/lang/String;",
            "Ljava/lang/String;",
            ">;)Z"
        }
    .end annotation
    invoke-virtual {p0}, Lapp/patchlab/music/PatchLabMusicAvSwitch${'$'}1;->size()I
    move-result p1
    const/16 v0, 0x78
    if-le p1, v0, :cond_0
    const/4 p1, 0x1
    goto :goto_0
    :cond_0
    const/4 p1, 0x0
    :goto_0
    return p1
.end method
""".trimIndent()

private val AV_SMALI_CLASS_1 = """
.class Lapp/patchlab/music/PatchLabMusicAvSwitch${'$'}2;
.super Ljava/lang/Object;
.source "PatchLabMusicAvSwitch.java"
.implements Ljava/lang/Runnable;
.annotation system Ldalvik/annotation/EnclosingMethod;
    value = Lapp/patchlab/music/PatchLabMusicAvSwitch;->handleSwitchTap(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Z)Z
.end annotation
.annotation system Ldalvik/annotation/InnerClass;
    accessFlags = 0x0
    name = null
.end annotation
.field final synthetic val${'$'}appCtx:Landroid/content/Context;
.field final synthetic val${'$'}curId:Ljava/lang/String;
.field final synthetic val${'$'}toVideo:Z
.field final synthetic val${'$'}useArtist:Ljava/lang/String;
.field final synthetic val${'$'}useTitle:Ljava/lang/String;
.method constructor <init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;ZLandroid/content/Context;)V
    .locals 0
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "()V"
        }
    .end annotation
    iput-object p1, p0, Lapp/patchlab/music/PatchLabMusicAvSwitch${'$'}2;->val${'$'}curId:Ljava/lang/String;
    iput-object p2, p0, Lapp/patchlab/music/PatchLabMusicAvSwitch${'$'}2;->val${'$'}useTitle:Ljava/lang/String;
    iput-object p3, p0, Lapp/patchlab/music/PatchLabMusicAvSwitch${'$'}2;->val${'$'}useArtist:Ljava/lang/String;
    iput-boolean p4, p0, Lapp/patchlab/music/PatchLabMusicAvSwitch${'$'}2;->val${'$'}toVideo:Z
    iput-object p5, p0, Lapp/patchlab/music/PatchLabMusicAvSwitch${'$'}2;->val${'$'}appCtx:Landroid/content/Context;
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V
    return-void
.end method
.method public run()V
    .locals 11
    const-string v0, "|"
    const-string v1, "PatchLabAvSwitch"
    :try_start_0
    iget-object v2, p0, Lapp/patchlab/music/PatchLabMusicAvSwitch${'$'}2;->val${'$'}curId:Ljava/lang/String;
    iget-object v3, p0, Lapp/patchlab/music/PatchLabMusicAvSwitch${'$'}2;->val${'$'}useTitle:Ljava/lang/String;
    iget-object v4, p0, Lapp/patchlab/music/PatchLabMusicAvSwitch${'$'}2;->val${'$'}useArtist:Ljava/lang/String;
    iget-boolean v5, p0, Lapp/patchlab/music/PatchLabMusicAvSwitch${'$'}2;->val${'$'}toVideo:Z
    invoke-static {v2, v3, v4, v5}, Lapp/patchlab/music/PatchLabMusicAvSwitch;->-${'$'}${'$'}Nest${'$'}smfindCounterpart(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Z)Ljava/lang/String;
    move-result-object v2
    invoke-static {v2}, Lapp/patchlab/music/PatchLabMusicAvSwitch;->-${'$'}${'$'}Nest${'$'}smisValidVideoId(Ljava/lang/String;)Z
    move-result v3
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0
    const-string v4, ")"
    const-string v5, " - "
    if-eqz v3, :cond_4
    :try_start_1
    iget-object v3, p0, Lapp/patchlab/music/PatchLabMusicAvSwitch${'$'}2;->val${'$'}curId:Ljava/lang/String;
    invoke-static {v3}, Lapp/patchlab/music/PatchLabMusicAvSwitch;->-${'$'}${'$'}Nest${'$'}smisValidVideoId(Ljava/lang/String;)Z
    move-result v3
    if-eqz v3, :cond_2
    invoke-static {}, Lapp/patchlab/music/PatchLabMusicAvSwitch;->-${'$'}${'$'}Nest${'$'}sfgetsCache()Ljava/util/Map;
    move-result-object v3
    iget-object v6, p0, Lapp/patchlab/music/PatchLabMusicAvSwitch${'$'}2;->val${'$'}curId:Ljava/lang/String;
    iget-boolean v7, p0, Lapp/patchlab/music/PatchLabMusicAvSwitch${'$'}2;->val${'$'}toVideo:Z
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0
    const-string v8, "V"
    const-string v9, "A"
    if-eqz v7, :cond_0
    move-object v7, v8
    goto :goto_0
    :cond_0
    move-object v7, v9
    :goto_0
    :try_start_2
    new-instance v10, Ljava/lang/StringBuilder;
    invoke-direct {v10}, Ljava/lang/StringBuilder;-><init>()V
    invoke-virtual {v10, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    move-result-object v6
    invoke-virtual {v6, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    move-result-object v6
    invoke-virtual {v6, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    move-result-object v6
    invoke-virtual {v6}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;
    move-result-object v6
    invoke-interface {v3, v6, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    invoke-static {}, Lapp/patchlab/music/PatchLabMusicAvSwitch;->-${'$'}${'$'}Nest${'$'}sfgetsCache()Ljava/util/Map;
    move-result-object v3
    iget-boolean v6, p0, Lapp/patchlab/music/PatchLabMusicAvSwitch${'$'}2;->val${'$'}toVideo:Z
    if-eqz v6, :cond_1
    move-object v8, v9
    :cond_1
    new-instance v6, Ljava/lang/StringBuilder;
    invoke-direct {v6}, Ljava/lang/StringBuilder;-><init>()V
    invoke-virtual {v6, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    move-result-object v6
    invoke-virtual {v6, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    move-result-object v0
    invoke-virtual {v0, v8}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    move-result-object v0
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;
    move-result-object v0
    iget-object v6, p0, Lapp/patchlab/music/PatchLabMusicAvSwitch${'$'}2;->val${'$'}curId:Ljava/lang/String;
    invoke-interface {v3, v0, v6}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    :cond_2
    iget-boolean v0, p0, Lapp/patchlab/music/PatchLabMusicAvSwitch${'$'}2;->val${'$'}toVideo:Z
    if-eqz v0, :cond_3
    const-string v0, "Song->Video"
    goto :goto_1
    :cond_3
    const-string v0, "Video->Song"
    :goto_1
    iget-object v3, p0, Lapp/patchlab/music/PatchLabMusicAvSwitch${'$'}2;->val${'$'}curId:Ljava/lang/String;
    iget-object v6, p0, Lapp/patchlab/music/PatchLabMusicAvSwitch${'$'}2;->val${'$'}useTitle:Ljava/lang/String;
    iget-object v7, p0, Lapp/patchlab/music/PatchLabMusicAvSwitch${'$'}2;->val${'$'}useArtist:Ljava/lang/String;
    new-instance v8, Ljava/lang/StringBuilder;
    invoke-direct {v8}, Ljava/lang/StringBuilder;-><init>()V
    const-string v9, "Switching "
    invoke-virtual {v8, v9}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    move-result-object v8
    invoke-virtual {v8, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    move-result-object v0
    const-string v8, ": "
    invoke-virtual {v0, v8}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    move-result-object v0
    invoke-virtual {v0, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    move-result-object v0
    const-string v3, " -> "
    invoke-virtual {v0, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    move-result-object v0
    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    move-result-object v0
    const-string v3, " ("
    invoke-virtual {v0, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    move-result-object v0
    invoke-virtual {v0, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    move-result-object v0
    invoke-virtual {v0, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    move-result-object v0
    invoke-virtual {v0, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    move-result-object v0
    invoke-virtual {v0, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    move-result-object v0
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;
    move-result-object v0
    invoke-static {v1, v0}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I
    iget-object v0, p0, Lapp/patchlab/music/PatchLabMusicAvSwitch${'$'}2;->val${'$'}appCtx:Landroid/content/Context;
    invoke-static {v0, v2}, Lapp/patchlab/music/PatchLabMusicAvSwitch;->-${'$'}${'$'}Nest${'$'}smopenTrack(Landroid/content/Context;Ljava/lang/String;)V
    goto :goto_3
    :cond_4
    iget-object v0, p0, Lapp/patchlab/music/PatchLabMusicAvSwitch${'$'}2;->val${'$'}useTitle:Ljava/lang/String;
    iget-object v2, p0, Lapp/patchlab/music/PatchLabMusicAvSwitch${'$'}2;->val${'$'}useArtist:Ljava/lang/String;
    iget-boolean v3, p0, Lapp/patchlab/music/PatchLabMusicAvSwitch${'$'}2;->val${'$'}toVideo:Z
    new-instance v6, Ljava/lang/StringBuilder;
    invoke-direct {v6}, Ljava/lang/StringBuilder;-><init>()V
    const-string v7, "No counterpart found for: "
    invoke-virtual {v6, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    move-result-object v6
    invoke-virtual {v6, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    move-result-object v0
    invoke-virtual {v0, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    move-result-object v0
    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    move-result-object v0
    const-string v2, " (toVideo="
    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    move-result-object v0
    invoke-virtual {v0, v3}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;
    move-result-object v0
    invoke-virtual {v0, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    move-result-object v0
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;
    move-result-object v0
    invoke-static {v1, v0}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I
    iget-object v0, p0, Lapp/patchlab/music/PatchLabMusicAvSwitch${'$'}2;->val${'$'}appCtx:Landroid/content/Context;
    iget-boolean v2, p0, Lapp/patchlab/music/PatchLabMusicAvSwitch${'$'}2;->val${'$'}toVideo:Z
    if-eqz v2, :cond_5
    const-string v2, "PatchLab: no se encontr\u00f3 video para esta canci\u00f3n"
    goto :goto_2
    :cond_5
    const-string v2, "PatchLab: no se encontr\u00f3 versi\u00f3n de audio para este video"
    :goto_2
    invoke-static {v0, v2}, Lapp/patchlab/music/PatchLabMusicAvSwitch;->-${'$'}${'$'}Nest${'$'}smshowToast(Landroid/content/Context;Ljava/lang/String;)V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0
    :goto_3
    goto :goto_4
    :catchall_0
    move-exception v0
    invoke-virtual {v0}, Ljava/lang/Throwable;->getMessage()Ljava/lang/String;
    move-result-object v0
    new-instance v2, Ljava/lang/StringBuilder;
    invoke-direct {v2}, Ljava/lang/StringBuilder;-><init>()V
    const-string v3, "Switch lookup failed: "
    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    move-result-object v2
    invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    move-result-object v0
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;
    move-result-object v0
    invoke-static {v1, v0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I
    :goto_4
    return-void
.end method
""".trimIndent()

private val AV_SMALI_CLASS_2 = """
.class Lapp/patchlab/music/PatchLabMusicAvSwitch${'$'}3;
.super Ljava/lang/Object;
.source "PatchLabMusicAvSwitch.java"
.implements Ljava/lang/Runnable;
.annotation system Ldalvik/annotation/EnclosingMethod;
    value = Lapp/patchlab/music/PatchLabMusicAvSwitch;->openTrack(Landroid/content/Context;Ljava/lang/String;)V
.end annotation
.annotation system Ldalvik/annotation/InnerClass;
    accessFlags = 0x0
    name = null
.end annotation
.field final synthetic val${'$'}ctx:Landroid/content/Context;
.field final synthetic val${'$'}targetId:Ljava/lang/String;
.method constructor <init>(Ljava/lang/String;Landroid/content/Context;)V
    .locals 0
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "()V"
        }
    .end annotation
    iput-object p1, p0, Lapp/patchlab/music/PatchLabMusicAvSwitch${'$'}3;->val${'$'}targetId:Ljava/lang/String;
    iput-object p2, p0, Lapp/patchlab/music/PatchLabMusicAvSwitch${'$'}3;->val${'$'}ctx:Landroid/content/Context;
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V
    return-void
.end method
.method public run()V
    .locals 5
    :try_start_0
    new-instance v0, Landroid/content/Intent;
    const-string v1, "android.intent.action.VIEW"
    iget-object v2, p0, Lapp/patchlab/music/PatchLabMusicAvSwitch${'$'}3;->val${'$'}targetId:Ljava/lang/String;
    new-instance v3, Ljava/lang/StringBuilder;
    invoke-direct {v3}, Ljava/lang/StringBuilder;-><init>()V
    const-string v4, "https://music.youtube.com/watch?v="
    invoke-virtual {v3, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    move-result-object v3
    invoke-virtual {v3, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    move-result-object v2
    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;
    move-result-object v2
    invoke-static {v2}, Landroid/net/Uri;->parse(Ljava/lang/String;)Landroid/net/Uri;
    move-result-object v2
    invoke-direct {v0, v1, v2}, Landroid/content/Intent;-><init>(Ljava/lang/String;Landroid/net/Uri;)V
    iget-object v1, p0, Lapp/patchlab/music/PatchLabMusicAvSwitch${'$'}3;->val${'$'}ctx:Landroid/content/Context;
    invoke-virtual {v1}, Landroid/content/Context;->getPackageName()Ljava/lang/String;
    move-result-object v1
    invoke-virtual {v0, v1}, Landroid/content/Intent;->setPackage(Ljava/lang/String;)Landroid/content/Intent;
    const/high16 v1, 0x30000000
    invoke-virtual {v0, v1}, Landroid/content/Intent;->addFlags(I)Landroid/content/Intent;
    iget-object v1, p0, Lapp/patchlab/music/PatchLabMusicAvSwitch${'$'}3;->val${'$'}ctx:Landroid/content/Context;
    invoke-virtual {v1, v0}, Landroid/content/Context;->startActivity(Landroid/content/Intent;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0
    goto :goto_0
    :catchall_0
    move-exception v0
    invoke-virtual {v0}, Ljava/lang/Throwable;->getMessage()Ljava/lang/String;
    move-result-object v0
    new-instance v1, Ljava/lang/StringBuilder;
    invoke-direct {v1}, Ljava/lang/StringBuilder;-><init>()V
    const-string v2, "openTrack failed: "
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    move-result-object v1
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    move-result-object v0
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;
    move-result-object v0
    const-string v1, "PatchLabAvSwitch"
    invoke-static {v1, v0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I
    :goto_0
    return-void
.end method
""".trimIndent()

private val AV_SMALI_CLASS_3 = """
.class Lapp/patchlab/music/PatchLabMusicAvSwitch${'$'}4;
.super Ljava/lang/Object;
.source "PatchLabMusicAvSwitch.java"
.implements Ljava/lang/Runnable;
.annotation system Ldalvik/annotation/EnclosingMethod;
    value = Lapp/patchlab/music/PatchLabMusicAvSwitch;->showToast(Landroid/content/Context;Ljava/lang/String;)V
.end annotation
.annotation system Ldalvik/annotation/InnerClass;
    accessFlags = 0x0
    name = null
.end annotation
.field final synthetic val${'$'}ctx:Landroid/content/Context;
.field final synthetic val${'$'}msg:Ljava/lang/String;
.method constructor <init>(Landroid/content/Context;Ljava/lang/String;)V
    .locals 0
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "()V"
        }
    .end annotation
    iput-object p1, p0, Lapp/patchlab/music/PatchLabMusicAvSwitch${'$'}4;->val${'$'}ctx:Landroid/content/Context;
    iput-object p2, p0, Lapp/patchlab/music/PatchLabMusicAvSwitch${'$'}4;->val${'$'}msg:Ljava/lang/String;
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V
    return-void
.end method
.method public run()V
    .locals 3
    :try_start_0
    iget-object v0, p0, Lapp/patchlab/music/PatchLabMusicAvSwitch${'$'}4;->val${'$'}ctx:Landroid/content/Context;
    iget-object v1, p0, Lapp/patchlab/music/PatchLabMusicAvSwitch${'$'}4;->val${'$'}msg:Ljava/lang/String;
    const/4 v2, 0x0
    invoke-static {v0, v1, v2}, Landroid/widget/Toast;->makeText(Landroid/content/Context;Ljava/lang/CharSequence;I)Landroid/widget/Toast;
    move-result-object v0
    invoke-virtual {v0}, Landroid/widget/Toast;->show()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0
    goto :goto_0
    :catchall_0
    move-exception v0
    :goto_0
    nop
    return-void
.end method
""".trimIndent()

private val AV_SMALI_CLASS_4 = """
.class public final Lapp/patchlab/music/PatchLabMusicAvSwitch;
.super Ljava/lang/Object;
.source "PatchLabMusicAvSwitch.java"
.field private static final SEARCH_URL:Ljava/lang/String; = "https://music.youtube.com/youtubei/v1/search?key=AIzaSyAOghZGza2MQSZkY_zfZ370N-PUdXEo8AI"
.field private static final TAG:Ljava/lang/String; = "PatchLabAvSwitch"
.field private static final TYPE_ATV:Ljava/lang/String; = "MUSIC_VIDEO_TYPE_ATV"
.field private static final TYPE_OMV:Ljava/lang/String; = "MUSIC_VIDEO_TYPE_OMV"
.field private static final TYPE_UGC:Ljava/lang/String; = "MUSIC_VIDEO_TYPE_UGC"
.field private static final USER_AGENT:Ljava/lang/String; = "com.google.android.apps.youtube.music/7.27.52 (Linux; U; Android 14)"
.field private static final sCache:Ljava/util/Map;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Ljava/util/Map<",
            "Ljava/lang/String;",
            "Ljava/lang/String;",
            ">;"
        }
    .end annotation
.end field
.field private static volatile sLastTapMs:J
.method static bridge synthetic -${'$'}${'$'}Nest${'$'}sfgetsCache()Ljava/util/Map;
    .locals 1
    sget-object v0, Lapp/patchlab/music/PatchLabMusicAvSwitch;->sCache:Ljava/util/Map;
    return-object v0
.end method
.method static bridge synthetic -${'$'}${'$'}Nest${'$'}smfindCounterpart(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Z)Ljava/lang/String;
    .locals 0
    invoke-static {p0, p1, p2, p3}, Lapp/patchlab/music/PatchLabMusicAvSwitch;->findCounterpart(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Z)Ljava/lang/String;
    move-result-object p0
    return-object p0
.end method
.method static bridge synthetic -${'$'}${'$'}Nest${'$'}smisValidVideoId(Ljava/lang/String;)Z
    .locals 0
    invoke-static {p0}, Lapp/patchlab/music/PatchLabMusicAvSwitch;->isValidVideoId(Ljava/lang/String;)Z
    move-result p0
    return p0
.end method
.method static bridge synthetic -${'$'}${'$'}Nest${'$'}smopenTrack(Landroid/content/Context;Ljava/lang/String;)V
    .locals 0
    invoke-static {p0, p1}, Lapp/patchlab/music/PatchLabMusicAvSwitch;->openTrack(Landroid/content/Context;Ljava/lang/String;)V
    return-void
.end method
.method static bridge synthetic -${'$'}${'$'}Nest${'$'}smshowToast(Landroid/content/Context;Ljava/lang/String;)V
    .locals 0
    invoke-static {p0, p1}, Lapp/patchlab/music/PatchLabMusicAvSwitch;->showToast(Landroid/content/Context;Ljava/lang/String;)V
    return-void
.end method
.method static constructor <clinit>()V
    .locals 4
    new-instance v0, Lapp/patchlab/music/PatchLabMusicAvSwitch${'$'}1;
    const/high16 v1, 0x3f400000    # 0.75f
    const/4 v2, 0x1
    const/16 v3, 0x40
    invoke-direct {v0, v3, v1, v2}, Lapp/patchlab/music/PatchLabMusicAvSwitch${'$'}1;-><init>(IFZ)V
    invoke-static {v0}, Ljava/util/Collections;->synchronizedMap(Ljava/util/Map;)Ljava/util/Map;
    move-result-object v0
    sput-object v0, Lapp/patchlab/music/PatchLabMusicAvSwitch;->sCache:Ljava/util/Map;
    const-wide/16 v0, 0x0
    sput-wide v0, Lapp/patchlab/music/PatchLabMusicAvSwitch;->sLastTapMs:J
    return-void
.end method
.method private constructor <init>()V
    .locals 0
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V
    return-void
.end method
.method private static cleanQueryPart(Ljava/lang/String;)Ljava/lang/String;
    .locals 3
    const-string v0, ""
    if-nez p0, :cond_0
    return-object v0
    :cond_0
    const-string v1, "\\s*[(\\[].*?[)\\]]"
    const-string v2, " "
    invoke-virtual {p0, v1, v2}, Ljava/lang/String;->replaceAll(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
    move-result-object p0
    const-string v1, "(?i)\\s*-\\s*Topic\\s*${'$'}"
    invoke-virtual {p0, v1, v0}, Ljava/lang/String;->replaceAll(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
    move-result-object p0
    const-string v1, "(?i)\\s*VEVO\\s*${'$'}"
    invoke-virtual {p0, v1, v0}, Ljava/lang/String;->replaceAll(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
    move-result-object p0
    const-string v0, "\\s+"
    invoke-virtual {p0, v0, v2}, Ljava/lang/String;->replaceAll(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
    move-result-object p0
    invoke-virtual {p0}, Ljava/lang/String;->trim()Ljava/lang/String;
    move-result-object p0
    return-object p0
.end method
.method private static collectCandidates(Ljava/lang/Object;Ljava/lang/String;Ljava/util/List;)V
    .locals 6
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "(",
            "Ljava/lang/Object;",
            "Ljava/lang/String;",
            "Ljava/util/List<",
            "[",
            "Ljava/lang/String;",
            ">;)V"
        }
    .end annotation
    instance-of v0, p0, Lorg/json/JSONObject;
    const/4 v1, 0x0
    if-eqz v0, :cond_4
    check-cast p0, Lorg/json/JSONObject;
    invoke-static {p0}, Lapp/patchlab/music/PatchLabMusicAvSwitch;->extractTitle(Lorg/json/JSONObject;)Ljava/lang/String;
    move-result-object v0
    invoke-virtual {v0}, Ljava/lang/String;->isEmpty()Z
    move-result v2
    if-nez v2, :cond_0
    move-object p1, v0
    :cond_0
    invoke-virtual {p0}, Lorg/json/JSONObject;->keys()Ljava/util/Iterator;
    move-result-object v0
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z
    move-result v2
    if-eqz v2, :cond_5
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;
    move-result-object v2
    check-cast v2, Ljava/lang/String;
    invoke-virtual {p0, v2}, Lorg/json/JSONObject;->opt(Ljava/lang/String;)Ljava/lang/Object;
    move-result-object v3
    const-string v4, "watchEndpoint"
    invoke-virtual {v4, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
    move-result v2
    if-eqz v2, :cond_3
    instance-of v2, v3, Lorg/json/JSONObject;
    if-eqz v2, :cond_3
    check-cast v3, Lorg/json/JSONObject;
    const-string v2, "videoId"
    const-string v4, ""
    invoke-virtual {v3, v2, v4}, Lorg/json/JSONObject;->optString(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
    move-result-object v2
    nop
    const-string v5, "watchEndpointMusicSupportedConfigs"
    invoke-virtual {v3, v5}, Lorg/json/JSONObject;->optJSONObject(Ljava/lang/String;)Lorg/json/JSONObject;
    move-result-object v3
    if-eqz v3, :cond_1
    const-string v5, "watchEndpointMusicConfig"
    invoke-virtual {v3, v5}, Lorg/json/JSONObject;->optJSONObject(Ljava/lang/String;)Lorg/json/JSONObject;
    move-result-object v3
    if-eqz v3, :cond_1
    const-string v5, "musicVideoType"
    invoke-virtual {v3, v5, v4}, Lorg/json/JSONObject;->optString(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
    move-result-object v4
    :cond_1
    invoke-static {v2}, Lapp/patchlab/music/PatchLabMusicAvSwitch;->isValidVideoId(Ljava/lang/String;)Z
    move-result v3
    if-eqz v3, :cond_2
    invoke-virtual {v4}, Ljava/lang/String;->isEmpty()Z
    move-result v3
    if-nez v3, :cond_2
    const/4 v3, 0x3
    new-array v3, v3, [Ljava/lang/String;
    aput-object v2, v3, v1
    const/4 v2, 0x1
    aput-object v4, v3, v2
    const/4 v2, 0x2
    aput-object p1, v3, v2
    invoke-interface {p2, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z
    :cond_2
    goto :goto_1
    :cond_3
    invoke-static {v3, p1, p2}, Lapp/patchlab/music/PatchLabMusicAvSwitch;->collectCandidates(Ljava/lang/Object;Ljava/lang/String;Ljava/util/List;)V
    :goto_1
    goto :goto_0
    :cond_4
    instance-of v0, p0, Lorg/json/JSONArray;
    if-eqz v0, :cond_5
    check-cast p0, Lorg/json/JSONArray;
    nop
    :goto_2
    invoke-virtual {p0}, Lorg/json/JSONArray;->length()I
    move-result v0
    if-ge v1, v0, :cond_6
    invoke-virtual {p0, v1}, Lorg/json/JSONArray;->opt(I)Ljava/lang/Object;
    move-result-object v0
    invoke-static {v0, p1, p2}, Lapp/patchlab/music/PatchLabMusicAvSwitch;->collectCandidates(Ljava/lang/Object;Ljava/lang/String;Ljava/util/List;)V
    add-int/lit8 v1, v1, 0x1
    goto :goto_2
    :cond_5
    nop
    :cond_6
    return-void
.end method
.method private static extractTitle(Lorg/json/JSONObject;)Ljava/lang/String;
    .locals 2
    const-string v0, "flexColumns"
    invoke-virtual {p0, v0}, Lorg/json/JSONObject;->optJSONArray(Ljava/lang/String;)Lorg/json/JSONArray;
    move-result-object v0
    if-eqz v0, :cond_0
    invoke-virtual {v0}, Lorg/json/JSONArray;->length()I
    move-result v1
    if-lez v1, :cond_0
    const/4 v1, 0x0
    invoke-virtual {v0, v1}, Lorg/json/JSONArray;->optJSONObject(I)Lorg/json/JSONObject;
    move-result-object v0
    if-eqz v0, :cond_0
    const-string v1, "musicResponsiveListItemFlexColumnRenderer"
    invoke-virtual {v0, v1}, Lorg/json/JSONObject;->optJSONObject(Ljava/lang/String;)Lorg/json/JSONObject;
    move-result-object v0
    if-eqz v0, :cond_0
    const-string v1, "text"
    invoke-virtual {v0, v1}, Lorg/json/JSONObject;->opt(Ljava/lang/String;)Ljava/lang/Object;
    move-result-object v0
    invoke-static {v0}, Lapp/patchlab/music/PatchLabMusicAvSwitch;->flattenText(Ljava/lang/Object;)Ljava/lang/String;
    move-result-object v0
    invoke-virtual {v0}, Ljava/lang/String;->isEmpty()Z
    move-result v1
    if-nez v1, :cond_0
    return-object v0
    :cond_0
    const-string v0, "title"
    invoke-virtual {p0, v0}, Lorg/json/JSONObject;->has(Ljava/lang/String;)Z
    move-result v1
    if-eqz v1, :cond_1
    invoke-virtual {p0, v0}, Lorg/json/JSONObject;->opt(Ljava/lang/String;)Ljava/lang/Object;
    move-result-object p0
    invoke-static {p0}, Lapp/patchlab/music/PatchLabMusicAvSwitch;->flattenText(Ljava/lang/Object;)Ljava/lang/String;
    move-result-object p0
    invoke-virtual {p0}, Ljava/lang/String;->isEmpty()Z
    move-result v0
    if-nez v0, :cond_1
    return-object p0
    :cond_1
    const-string p0, ""
    return-object p0
.end method
.method private static findCounterpart(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Z)Ljava/lang/String;
    .locals 12
    .annotation system Ldalvik/annotation/Throws;
        value = {
            Ljava/lang/Exception;
        }
    .end annotation
    invoke-static {p1}, Lapp/patchlab/music/PatchLabMusicAvSwitch;->cleanQueryPart(Ljava/lang/String;)Ljava/lang/String;
    move-result-object p1
    invoke-static {p2}, Lapp/patchlab/music/PatchLabMusicAvSwitch;->cleanQueryPart(Ljava/lang/String;)Ljava/lang/String;
    move-result-object p2
    nop
    invoke-virtual {p2}, Ljava/lang/String;->isEmpty()Z
    move-result v0
    if-nez v0, :cond_1
    sget-object v0, Ljava/util/Locale;->US:Ljava/util/Locale;
    invoke-virtual {p1, v0}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;
    move-result-object v0
    sget-object v1, Ljava/util/Locale;->US:Ljava/util/Locale;
    invoke-virtual {p2, v1}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;
    move-result-object v1
    invoke-virtual {v0, v1}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
    move-result v0
    if-nez v0, :cond_1
    invoke-virtual {p1}, Ljava/lang/String;->isEmpty()Z
    move-result v0
    if-eqz v0, :cond_0
    goto :goto_0
    :cond_0
    new-instance v0, Ljava/lang/StringBuilder;
    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V
    invoke-virtual {v0, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    move-result-object v0
    const-string v1, " "
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    move-result-object v0
    invoke-virtual {v0, p2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    move-result-object p2
    invoke-virtual {p2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;
    move-result-object p2
    goto :goto_0
    :cond_1
    move-object p2, p1
    :goto_0
    invoke-virtual {p2}, Ljava/lang/String;->isEmpty()Z
    move-result v0
    const/4 v1, 0x0
    if-eqz v0, :cond_2
    return-object v1
    :cond_2
    new-instance v0, Lorg/json/JSONObject;
    invoke-direct {v0}, Lorg/json/JSONObject;-><init>()V
    const-string v2, "clientName"
    const-string v3, "ANDROID_MUSIC"
    invoke-virtual {v0, v2, v3}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;
    const-string v2, "clientVersion"
    const-string v3, "7.27.52"
    invoke-virtual {v0, v2, v3}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;
    const-string v2, "hl"
    const-string v3, "en"
    invoke-virtual {v0, v2, v3}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;
    const-string v2, "gl"
    const-string v3, "US"
    invoke-virtual {v0, v2, v3}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;
    const-string v2, "androidSdkVersion"
    const/16 v3, 0x22
    invoke-virtual {v0, v2, v3}, Lorg/json/JSONObject;->put(Ljava/lang/String;I)Lorg/json/JSONObject;
    new-instance v2, Lorg/json/JSONObject;
    invoke-direct {v2}, Lorg/json/JSONObject;-><init>()V
    const-string v3, "client"
    invoke-virtual {v2, v3, v0}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;
    new-instance v0, Lorg/json/JSONObject;
    invoke-direct {v0}, Lorg/json/JSONObject;-><init>()V
    const-string v3, "context"
    invoke-virtual {v0, v3, v2}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;
    const-string v2, "query"
    invoke-virtual {v0, v2, p2}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;
    new-instance p2, Ljava/net/URL;
    const-string v2, "https://music.youtube.com/youtubei/v1/search?key=AIzaSyAOghZGza2MQSZkY_zfZ370N-PUdXEo8AI"
    invoke-direct {p2, v2}, Ljava/net/URL;-><init>(Ljava/lang/String;)V
    invoke-virtual {p2}, Ljava/net/URL;->openConnection()Ljava/net/URLConnection;
    move-result-object p2
    check-cast p2, Ljava/net/HttpURLConnection;
    const/16 v2, 0x1f40
    invoke-virtual {p2, v2}, Ljava/net/HttpURLConnection;->setConnectTimeout(I)V
    const/16 v2, 0x2710
    invoke-virtual {p2, v2}, Ljava/net/HttpURLConnection;->setReadTimeout(I)V
    const-string v2, "POST"
    invoke-virtual {p2, v2}, Ljava/net/HttpURLConnection;->setRequestMethod(Ljava/lang/String;)V
    const/4 v2, 0x1
    invoke-virtual {p2, v2}, Ljava/net/HttpURLConnection;->setDoOutput(Z)V
    const-string v3, "Content-Type"
    const-string v4, "application/json; charset=utf-8"
    invoke-virtual {p2, v3, v4}, Ljava/net/HttpURLConnection;->setRequestProperty(Ljava/lang/String;Ljava/lang/String;)V
    const-string v3, "User-Agent"
    const-string v4, "com.google.android.apps.youtube.music/7.27.52 (Linux; U; Android 14)"
    invoke-virtual {p2, v3, v4}, Ljava/net/HttpURLConnection;->setRequestProperty(Ljava/lang/String;Ljava/lang/String;)V
    invoke-virtual {p2}, Ljava/net/HttpURLConnection;->getOutputStream()Ljava/io/OutputStream;
    move-result-object v3
    :try_start_0
    invoke-virtual {v0}, Lorg/json/JSONObject;->toString()Ljava/lang/String;
    move-result-object v0
    sget-object v4, Ljava/nio/charset/StandardCharsets;->UTF_8:Ljava/nio/charset/Charset;
    invoke-virtual {v0, v4}, Ljava/lang/String;->getBytes(Ljava/nio/charset/Charset;)[B
    move-result-object v0
    invoke-virtual {v3, v0}, Ljava/io/OutputStream;->write([B)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_2
    if-eqz v3, :cond_3
    invoke-virtual {v3}, Ljava/io/OutputStream;->close()V
    :cond_3
    invoke-virtual {p2}, Ljava/net/HttpURLConnection;->getResponseCode()I
    move-result v0
    const/16 v3, 0x190
    if-ge v0, v3, :cond_4
    invoke-virtual {p2}, Ljava/net/HttpURLConnection;->getInputStream()Ljava/io/InputStream;
    move-result-object v4
    goto :goto_1
    :cond_4
    invoke-virtual {p2}, Ljava/net/HttpURLConnection;->getErrorStream()Ljava/io/InputStream;
    move-result-object v4
    :goto_1
    if-eqz v4, :cond_13
    if-lt v0, v3, :cond_5
    goto/16 :goto_9
    :cond_5
    new-instance v0, Ljava/lang/StringBuilder;
    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V
    new-instance v3, Ljava/io/BufferedReader;
    new-instance v5, Ljava/io/InputStreamReader;
    sget-object v6, Ljava/nio/charset/StandardCharsets;->UTF_8:Ljava/nio/charset/Charset;
    invoke-direct {v5, v4, v6}, Ljava/io/InputStreamReader;-><init>(Ljava/io/InputStream;Ljava/nio/charset/Charset;)V
    invoke-direct {v3, v5}, Ljava/io/BufferedReader;-><init>(Ljava/io/Reader;)V
    :goto_2
    :try_start_1
    invoke-virtual {v3}, Ljava/io/BufferedReader;->readLine()Ljava/lang/String;
    move-result-object v4
    if-eqz v4, :cond_6
    invoke-virtual {v0, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0
    goto :goto_2
    :cond_6
    invoke-virtual {v3}, Ljava/io/BufferedReader;->close()V
    invoke-virtual {p2}, Ljava/net/HttpURLConnection;->disconnect()V
    new-instance p2, Lorg/json/JSONObject;
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;
    move-result-object v0
    invoke-direct {p2, v0}, Lorg/json/JSONObject;-><init>(Ljava/lang/String;)V
    new-instance v0, Ljava/util/ArrayList;
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V
    const-string v3, ""
    invoke-static {p2, v3, v0}, Lapp/patchlab/music/PatchLabMusicAvSwitch;->collectCandidates(Ljava/lang/Object;Ljava/lang/String;Ljava/util/List;)V
    sget-object p2, Ljava/util/Locale;->US:Ljava/util/Locale;
    invoke-virtual {p1, p2}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;
    move-result-object p1
    nop
    nop
    const/4 p2, 0x0
    const/16 v4, -0x3e8
    move v5, p2
    :goto_3
    invoke-interface {v0}, Ljava/util/List;->size()I
    move-result v6
    if-ge v5, v6, :cond_12
    invoke-interface {v0, v5}, Ljava/util/List;->get(I)Ljava/lang/Object;
    move-result-object v6
    check-cast v6, [Ljava/lang/String;
    aget-object v7, v6, p2
    aget-object v8, v6, v2
    const/4 v9, 0x2
    aget-object v10, v6, v9
    if-eqz v10, :cond_7
    aget-object v6, v6, v9
    sget-object v9, Ljava/util/Locale;->US:Ljava/util/Locale;
    invoke-virtual {v6, v9}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;
    move-result-object v6
    goto :goto_4
    :cond_7
    move-object v6, v3
    :goto_4
    invoke-static {v7}, Lapp/patchlab/music/PatchLabMusicAvSwitch;->isValidVideoId(Ljava/lang/String;)Z
    move-result v9
    if-eqz v9, :cond_11
    invoke-virtual {v7, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
    move-result v9
    if-eqz v9, :cond_8
    goto/16 :goto_7
    :cond_8
    nop
    const/16 v9, 0x1e
    const/16 v10, 0xa
    if-eqz p3, :cond_e
    const-string v11, "MUSIC_VIDEO_TYPE_OMV"
    invoke-virtual {v11, v8}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
    move-result v11
    if-eqz v11, :cond_9
    goto :goto_5
    :cond_9
    const-string v9, "MUSIC_VIDEO_TYPE_UGC"
    invoke-virtual {v9, v8}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
    move-result v8
    if-eqz v8, :cond_11
    move v9, v10
    :goto_5
    const-string v8, "official audio"
    invoke-virtual {v6, v8}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
    move-result v8
    if-nez v8, :cond_a
    const-string v8, "(audio)"
    invoke-virtual {v6, v8}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
    move-result v8
    if-eqz v8, :cond_b
    :cond_a
    add-int/lit8 v9, v9, -0x19
    :cond_b
    const-string v8, "official video"
    invoke-virtual {v6, v8}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
    move-result v8
    if-nez v8, :cond_c
    const-string v8, "official music video"
    invoke-virtual {v6, v8}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
    move-result v8
    if-eqz v8, :cond_d
    :cond_c
    add-int/lit8 v9, v9, 0xf
    :cond_d
    invoke-virtual {p1}, Ljava/lang/String;->isEmpty()Z
    move-result v8
    if-nez v8, :cond_10
    invoke-virtual {v6, p1}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
    move-result v6
    if-eqz v6, :cond_10
    add-int/lit8 v9, v9, 0xa
    goto :goto_6
    :cond_e
    const-string v11, "MUSIC_VIDEO_TYPE_ATV"
    invoke-virtual {v11, v8}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
    move-result v8
    if-eqz v8, :cond_11
    invoke-virtual {p1}, Ljava/lang/String;->isEmpty()Z
    move-result v8
    if-nez v8, :cond_f
    invoke-virtual {v6, p1}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
    move-result v8
    if-eqz v8, :cond_f
    const/16 v9, 0x2d
    :cond_f
    invoke-virtual {v6, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
    move-result v6
    if-eqz v6, :cond_10
    add-int/lit8 v9, v9, 0xa
    :cond_10
    :goto_6
    invoke-static {v5, v10}, Ljava/lang/Math;->min(II)I
    move-result v6
    sub-int/2addr v9, v6
    if-le v9, v4, :cond_11
    nop
    move-object v1, v7
    move v4, v9
    :cond_11
    :goto_7
    add-int/lit8 v5, v5, 0x1
    goto/16 :goto_3
    :cond_12
    return-object v1
    :catchall_0
    move-exception p0
    :try_start_2
    invoke-virtual {v3}, Ljava/io/BufferedReader;->close()V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1
    goto :goto_8
    :catchall_1
    move-exception p1
    invoke-virtual {p0, p1}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V
    :goto_8
    throw p0
    :cond_13
    :goto_9
    return-object v1
    :catchall_2
    move-exception p0
    if-eqz v3, :cond_14
    :try_start_3
    invoke-virtual {v3}, Ljava/io/OutputStream;->close()V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_3
    goto :goto_a
    :catchall_3
    move-exception p1
    invoke-virtual {p0, p1}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V
    :cond_14
    :goto_a
    throw p0
.end method
.method private static flattenText(Ljava/lang/Object;)Ljava/lang/String;
    .locals 5
    instance-of v0, p0, Ljava/lang/String;
    if-eqz v0, :cond_0
    check-cast p0, Ljava/lang/String;
    return-object p0
    :cond_0
    instance-of v0, p0, Lorg/json/JSONObject;
    const-string v1, ""
    if-eqz v0, :cond_4
    check-cast p0, Lorg/json/JSONObject;
    const-string v0, "simpleText"
    invoke-virtual {p0, v0}, Lorg/json/JSONObject;->has(Ljava/lang/String;)Z
    move-result v2
    if-eqz v2, :cond_1
    invoke-virtual {p0, v0, v1}, Lorg/json/JSONObject;->optString(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
    move-result-object p0
    return-object p0
    :cond_1
    const-string v0, "runs"
    invoke-virtual {p0, v0}, Lorg/json/JSONObject;->optJSONArray(Ljava/lang/String;)Lorg/json/JSONArray;
    move-result-object p0
    if-eqz p0, :cond_4
    new-instance v0, Ljava/lang/StringBuilder;
    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V
    const/4 v2, 0x0
    :goto_0
    invoke-virtual {p0}, Lorg/json/JSONArray;->length()I
    move-result v3
    if-ge v2, v3, :cond_3
    invoke-virtual {p0, v2}, Lorg/json/JSONArray;->optJSONObject(I)Lorg/json/JSONObject;
    move-result-object v3
    if-eqz v3, :cond_2
    const-string v4, "text"
    invoke-virtual {v3, v4, v1}, Lorg/json/JSONObject;->optString(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
    move-result-object v3
    invoke-virtual {v0, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    :cond_2
    add-int/lit8 v2, v2, 0x1
    goto :goto_0
    :cond_3
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;
    move-result-object p0
    invoke-virtual {p0}, Ljava/lang/String;->trim()Ljava/lang/String;
    move-result-object p0
    return-object p0
    :cond_4
    return-object v1
.end method
.method public static handleSwitchTap(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Z)Z
    .locals 10
    invoke-static {}, Lapp/patchlab/music/PatchLabMusicPrefs;->isAudioVideoSwitch()Z
    move-result v0
    const/4 v1, 0x0
    if-nez v0, :cond_0
    return v1
    :cond_0
    if-eqz p0, :cond_1
    goto :goto_0
    :cond_1
    invoke-static {}, Lapp/patchlab/music/PatchLabMusicPrefs;->getAppContext()Landroid/content/Context;
    move-result-object p0
    :goto_0
    move-object v7, p0
    if-nez v7, :cond_2
    return v1
    :cond_2
    invoke-static {}, Landroid/os/SystemClock;->uptimeMillis()J
    move-result-wide v2
    sget-wide v4, Lapp/patchlab/music/PatchLabMusicAvSwitch;->sLastTapMs:J
    sub-long v4, v2, v4
    const-wide/16 v8, 0x5dc
    cmp-long p0, v4, v8
    const/4 v0, 0x1
    if-gez p0, :cond_3
    return v0
    :cond_3
    sput-wide v2, Lapp/patchlab/music/PatchLabMusicAvSwitch;->sLastTapMs:J
    nop
    invoke-static {p1}, Lapp/patchlab/music/PatchLabMusicAvSwitch;->isValidVideoId(Ljava/lang/String;)Z
    move-result p0
    if-eqz p0, :cond_4
    goto :goto_1
    :cond_4
    invoke-static {}, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->getCurrentMediaId()Ljava/lang/String;
    move-result-object p1
    :goto_1
    move-object v3, p1
    if-eqz p2, :cond_5
    invoke-virtual {p2}, Ljava/lang/String;->isEmpty()Z
    move-result p0
    if-nez p0, :cond_5
    goto :goto_2
    :cond_5
    invoke-static {}, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->getCurrentTitle()Ljava/lang/String;
    move-result-object p2
    :goto_2
    move-object v4, p2
    if-eqz p3, :cond_6
    invoke-virtual {p3}, Ljava/lang/String;->isEmpty()Z
    move-result p0
    if-nez p0, :cond_6
    goto :goto_3
    :cond_6
    invoke-static {}, Lapp/patchlab/music/PatchLabMusicAiDjBridge;->getCurrentArtist()Ljava/lang/String;
    move-result-object p3
    :goto_3
    move-object v5, p3
    if-eqz v3, :cond_7
    invoke-virtual {v3}, Ljava/lang/String;->isEmpty()Z
    move-result p0
    if-eqz p0, :cond_8
    :cond_7
    if-eqz v4, :cond_e
    invoke-virtual {v4}, Ljava/lang/String;->isEmpty()Z
    move-result p0
    if-eqz p0, :cond_8
    goto/16 :goto_8
    :cond_8
    if-eqz v3, :cond_9
    move-object p0, v3
    goto :goto_4
    :cond_9
    const-string p0, ""
    :goto_4
    if-eqz p4, :cond_a
    const-string p1, "V"
    goto :goto_5
    :cond_a
    const-string p1, "A"
    :goto_5
    new-instance p2, Ljava/lang/StringBuilder;
    invoke-direct {p2}, Ljava/lang/StringBuilder;-><init>()V
    invoke-virtual {p2, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    move-result-object p0
    const-string p2, "|"
    invoke-virtual {p0, p2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    move-result-object p0
    invoke-virtual {p0, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    move-result-object p0
    invoke-virtual {p0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;
    move-result-object p0
    if-eqz v3, :cond_b
    invoke-virtual {v3}, Ljava/lang/String;->isEmpty()Z
    move-result p1
    if-nez p1, :cond_b
    sget-object p1, Lapp/patchlab/music/PatchLabMusicAvSwitch;->sCache:Ljava/util/Map;
    invoke-interface {p1, p0}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;
    move-result-object p0
    check-cast p0, Ljava/lang/String;
    goto :goto_6
    :cond_b
    const/4 p0, 0x0
    :goto_6
    invoke-static {p0}, Lapp/patchlab/music/PatchLabMusicAvSwitch;->isValidVideoId(Ljava/lang/String;)Z
    move-result p1
    if-eqz p1, :cond_d
    if-eqz p4, :cond_c
    const-string p1, "Song->Video"
    goto :goto_7
    :cond_c
    const-string p1, "Video->Song"
    :goto_7
    new-instance p2, Ljava/lang/StringBuilder;
    invoke-direct {p2}, Ljava/lang/StringBuilder;-><init>()V
    const-string p3, "Cache hit "
    invoke-virtual {p2, p3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    move-result-object p2
    invoke-virtual {p2, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    move-result-object p1
    const-string p2, ": "
    invoke-virtual {p1, p2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    move-result-object p1
    invoke-virtual {p1, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    move-result-object p1
    const-string p2, " -> "
    invoke-virtual {p1, p2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    move-result-object p1
    invoke-virtual {p1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    move-result-object p1
    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;
    move-result-object p1
    const-string p2, "PatchLabAvSwitch"
    invoke-static {p2, p1}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I
    invoke-static {v7, p0}, Lapp/patchlab/music/PatchLabMusicAvSwitch;->openTrack(Landroid/content/Context;Ljava/lang/String;)V
    return v0
    :cond_d
    new-instance p0, Ljava/lang/Thread;
    new-instance p1, Lapp/patchlab/music/PatchLabMusicAvSwitch${'$'}2;
    move-object v2, p1
    move v6, p4
    invoke-direct/range {v2 .. v7}, Lapp/patchlab/music/PatchLabMusicAvSwitch${'$'}2;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;ZLandroid/content/Context;)V
    const-string p2, "PatchLab-AvSwitch"
    invoke-direct {p0, p1, p2}, Ljava/lang/Thread;-><init>(Ljava/lang/Runnable;Ljava/lang/String;)V
    invoke-virtual {p0}, Ljava/lang/Thread;->start()V
    return v0
    :cond_e
    :goto_8
    return v1
.end method
.method private static isValidVideoId(Ljava/lang/String;)Z
    .locals 1
    if-eqz p0, :cond_0
    invoke-virtual {p0}, Ljava/lang/String;->length()I
    move-result p0
    const/16 v0, 0xb
    if-ne p0, v0, :cond_0
    const/4 p0, 0x1
    goto :goto_0
    :cond_0
    const/4 p0, 0x0
    :goto_0
    return p0
.end method
.method private static openTrack(Landroid/content/Context;Ljava/lang/String;)V
    .locals 2
    new-instance v0, Landroid/os/Handler;
    invoke-static {}, Landroid/os/Looper;->getMainLooper()Landroid/os/Looper;
    move-result-object v1
    invoke-direct {v0, v1}, Landroid/os/Handler;-><init>(Landroid/os/Looper;)V
    new-instance v1, Lapp/patchlab/music/PatchLabMusicAvSwitch${'$'}3;
    invoke-direct {v1, p1, p0}, Lapp/patchlab/music/PatchLabMusicAvSwitch${'$'}3;-><init>(Ljava/lang/String;Landroid/content/Context;)V
    invoke-virtual {v0, v1}, Landroid/os/Handler;->post(Ljava/lang/Runnable;)Z
    return-void
.end method
.method private static showToast(Landroid/content/Context;Ljava/lang/String;)V
    .locals 2
    new-instance v0, Landroid/os/Handler;
    invoke-static {}, Landroid/os/Looper;->getMainLooper()Landroid/os/Looper;
    move-result-object v1
    invoke-direct {v0, v1}, Landroid/os/Handler;-><init>(Landroid/os/Looper;)V
    new-instance v1, Lapp/patchlab/music/PatchLabMusicAvSwitch${'$'}4;
    invoke-direct {v1, p0, p1}, Lapp/patchlab/music/PatchLabMusicAvSwitch${'$'}4;-><init>(Landroid/content/Context;Ljava/lang/String;)V
    invoke-virtual {v0, v1}, Landroid/os/Handler;->post(Ljava/lang/Runnable;)Z
    return-void
.end method
""".trimIndent()

internal fun patchLabMusicAvSwitchDex(): InputStream =
    assembleSmaliClassesToDex(AV_SMALI_CLASS_0, AV_SMALI_CLASS_1, AV_SMALI_CLASS_2, AV_SMALI_CLASS_3, AV_SMALI_CLASS_4)
