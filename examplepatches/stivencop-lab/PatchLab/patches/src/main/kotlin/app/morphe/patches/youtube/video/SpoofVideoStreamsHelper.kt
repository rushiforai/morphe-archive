package app.morphe.patches.youtube.video

import app.morphe.util.assembleSmaliClassesToDex
import java.io.InputStream

internal const val SPOOF_HELPER_DESCRIPTOR = "Lapp/patchlab/video/SpoofVideoStreamsHelper;"

private val FETCH_STREAMS_CALLABLE_SMALI = """
.class public final Lapp/patchlab/video/FetchStreamsCallable;
.super Ljava/lang/Object;
.source "FetchStreamsCallable.java"

# interfaces
.implements Ljava/util/concurrent/Callable;


# annotations
.annotation system Ldalvik/annotation/Signature;
    value = {
        "Ljava/lang/Object;",
        "Ljava/util/concurrent/Callable<",
        "[B>;"
    }
.end annotation


# static fields
.field private static final PLAYER_ENDPOINT:Ljava/lang/String; = "https://youtubei.googleapis.com/youtubei/v1/player?prettyPrint=false&alt=proto"

.field private static final TAG:Ljava/lang/String; = "PatchLab-Spoof"

.field private static final VISITOR_ENDPOINT:Ljava/lang/String; = "https://youtubei.googleapis.com/youtubei/v1/visitor_id?prettyPrint=false&fields=responseContext.visitorData"

.field private static volatile iosVisitorId:Ljava/lang/String;

.field private static volatile visionOsVisitorId:Ljava/lang/String;

.field private static volatile vrVisitorId:Ljava/lang/String;


# instance fields
.field private final auth:Ljava/lang/String;

.field private final videoId:Ljava/lang/String;

.field private final visitorId:Ljava/lang/String;


# direct methods
.method public constructor <init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V
    .registers 4

    .line 28
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 29
    iput-object p1, p0, Lapp/patchlab/video/FetchStreamsCallable;->videoId:Ljava/lang/String;

    .line 30
    iput-object p2, p0, Lapp/patchlab/video/FetchStreamsCallable;->auth:Ljava/lang/String;

    .line 31
    iput-object p3, p0, Lapp/patchlab/video/FetchStreamsCallable;->visitorId:Ljava/lang/String;

    .line 32
    return-void
.end method

.method private static containsAscii([BLjava/lang/String;)Z
    .registers 9

    .line 35
    invoke-virtual {p1}, Ljava/lang/String;->length()I

    move-result v0

    .line 36
    array-length v1, p0

    sub-int/2addr v1, v0

    .line 37
    const/4 v2, 0x0

    move v3, v2

    :goto_8
    if-gt v3, v1, :cond_23

    .line 38
    move v4, v2

    .line 39
    :goto_b
    if-ge v4, v0, :cond_1c

    add-int v5, v3, v4

    aget-byte v5, p0, v5

    and-int/lit16 v5, v5, 0xff

    invoke-virtual {p1, v4}, Ljava/lang/String;->charAt(I)C

    move-result v6

    if-ne v5, v6, :cond_1c

    .line 40
    add-int/lit8 v4, v4, 0x1

    goto :goto_b

    .line 42
    :cond_1c
    if-ne v4, v0, :cond_20

    const/4 p0, 0x1

    return p0

    .line 37
    :cond_20
    add-int/lit8 v3, v3, 0x1

    goto :goto_8

    .line 44
    :cond_23
    return v2
.end method

.method private static escapeJson(Ljava/lang/String;)Ljava/lang/String;
    .registers 6

    .line 48
    if-nez p0, :cond_5

    const-string p0, ""

    return-object p0

    .line 49
    :cond_5
    new-instance v0, Ljava/lang/StringBuilder;

    invoke-virtual {p0}, Ljava/lang/String;->length()I

    move-result v1

    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(I)V

    .line 50
    const/4 v1, 0x0

    :goto_f
    invoke-virtual {p0}, Ljava/lang/String;->length()I

    move-result v2

    if-ge v1, v2, :cond_2a

    .line 51
    invoke-virtual {p0, v1}, Ljava/lang/String;->charAt(I)C

    move-result v2

    .line 52
    const/16 v3, 0x5c

    if-eq v2, v3, :cond_21

    const/16 v4, 0x22

    if-ne v2, v4, :cond_24

    :cond_21
    invoke-virtual {v0, v3}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 53
    :cond_24
    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 50
    add-int/lit8 v1, v1, 0x1

    goto :goto_f

    .line 55
    :cond_2a
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p0

    return-object p0
.end method

.method private executePlayer(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)[B
    .registers 19

    .line 190
    move-object v0, p0

    move-object v10, p1

    iget-object v2, v0, Lapp/patchlab/video/FetchStreamsCallable;->videoId:Ljava/lang/String;

    const-string v3, "https://youtubei.googleapis.com/youtubei/v1/player?prettyPrint=false&alt=proto"

    move-object v1, p1

    move-object v4, p2

    move-object v5, p3

    move-object v6, p4

    move-object/from16 v7, p5

    move-object/from16 v8, p6

    move-object/from16 v9, p7

    invoke-static/range {v1 .. v9}, Lapp/patchlab/video/FetchStreamsCallable;->postRequest(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)[B

    move-result-object v1

    .line 192
    const/4 v2, 0x0

    if-nez v1, :cond_18

    return-object v2

    .line 193
    :cond_18
    const-string v3, "googlevideo.com"

    invoke-static {v1, v3}, Lapp/patchlab/video/FetchStreamsCallable;->containsAscii([BLjava/lang/String;)Z

    move-result v3

    const-string v4, "PatchLab-Spoof"

    if-nez v3, :cond_52

    const-string v3, ".m3u8"

    invoke-static {v1, v3}, Lapp/patchlab/video/FetchStreamsCallable;->containsAscii([BLjava/lang/String;)Z

    move-result v3

    if-nez v3, :cond_52

    .line 194
    new-instance v3, Ljava/lang/StringBuilder;

    invoke-direct {v3}, Ljava/lang/StringBuilder;-><init>()V

    invoke-virtual {v3, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v3

    const-string v5, " no stream URLs ("

    invoke-virtual {v3, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v3

    array-length v1, v1

    invoke-virtual {v3, v1}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    move-result-object v1

    const-string v3, "B) for "

    invoke-virtual {v1, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    iget-object v3, v0, Lapp/patchlab/video/FetchStreamsCallable;->videoId:Ljava/lang/String;

    invoke-virtual {v1, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v1

    invoke-static {v4, v1}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 195
    return-object v2

    .line 197
    :cond_52
    new-instance v2, Ljava/lang/StringBuilder;

    invoke-direct {v2}, Ljava/lang/StringBuilder;-><init>()V

    invoke-virtual {v2, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v2

    const-string v3, " fetched "

    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v2

    array-length v3, v1

    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    move-result-object v2

    const-string v3, " bytes for "

    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v2

    iget-object v3, v0, Lapp/patchlab/video/FetchStreamsCallable;->videoId:Ljava/lang/String;

    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v2

    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v2

    invoke-static {v4, v2}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    .line 198
    return-object v1
.end method

.method private static fetchVisitorId(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
    .registers 14

    .line 161
    new-instance v0, Ljava/lang/StringBuilder;

    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    const-string v1, "{\"context\":{\"client\":{"

    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    invoke-virtual {v0, p4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p4

    const-string v0, "}}}"

    invoke-virtual {p4, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p4

    invoke-virtual {p4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v8

    .line 162
    new-instance p4, Ljava/lang/StringBuilder;

    invoke-direct {p4}, Ljava/lang/StringBuilder;-><init>()V

    invoke-virtual {p4, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p0

    const-string p4, "-vid"

    invoke-virtual {p0, p4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p0

    invoke-virtual {p0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    const-string v1, "visitor_id"

    const-string v2, "https://youtubei.googleapis.com/youtubei/v1/visitor_id?prettyPrint=false&fields=responseContext.visitorData"

    const/4 v6, 0x0

    const/4 v7, 0x0

    move-object v3, p1

    move-object v4, p2

    move-object v5, p3

    invoke-static/range {v0 .. v8}, Lapp/patchlab/video/FetchStreamsCallable;->postRequest(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)[B

    move-result-object p0

    .line 164
    const/4 p1, 0x0

    if-nez p0, :cond_3d

    return-object p1

    .line 166
    :cond_3d
    :try_start_3d
    new-instance p2, Ljava/lang/String;

    const-string p3, "UTF-8"

    invoke-direct {p2, p0, p3}, Ljava/lang/String;-><init>([BLjava/lang/String;)V

    .line 167
    const-string p0, "\"visitorData\""

    invoke-virtual {p2, p0}, Ljava/lang/String;->indexOf(Ljava/lang/String;)I

    move-result p0

    .line 168
    if-gez p0, :cond_4d

    return-object p1

    .line 169
    :cond_4d
    add-int/lit8 p0, p0, 0xd

    const/16 p3, 0x3a

    invoke-virtual {p2, p3, p0}, Ljava/lang/String;->indexOf(II)I

    move-result p0

    .line 170
    if-gez p0, :cond_58

    return-object p1

    .line 171
    :cond_58
    add-int/lit8 p0, p0, 0x1

    const/16 p3, 0x22

    invoke-virtual {p2, p3, p0}, Ljava/lang/String;->indexOf(II)I

    move-result p0

    .line 172
    if-gez p0, :cond_63

    return-object p1

    .line 173
    :cond_63
    add-int/lit8 p0, p0, 0x1

    invoke-virtual {p2, p3, p0}, Ljava/lang/String;->indexOf(II)I

    move-result p3

    .line 174
    if-gt p3, p0, :cond_6c

    return-object p1

    .line 175
    :cond_6c
    invoke-virtual {p2, p0, p3}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    move-result-object p0
    :try_end_70
    .catchall {:try_start_3d .. :try_end_70} :catchall_71

    return-object p0

    .line 176
    :catchall_71
    move-exception p0

    .line 177
    return-object p1
.end method

.method private static openConn(Ljava/net/URL;Z)Ljava/net/HttpURLConnection;
    .registers 4
    .annotation system Ldalvik/annotation/Throws;
        value = {
            Ljava/io/IOException;
        }
    .end annotation

    .line 59
    if-eqz p1, :cond_31

    .line 61
    :try_start_2
    invoke-static {}, Lapp/patchlab/video/SpoofVideoStreamsHelper;->getCronetEngine()Ljava/lang/Object;

    move-result-object p1

    .line 62
    instance-of v0, p1, Lorg/chromium/net/CronetEngine;

    if-eqz v0, :cond_17

    .line 63
    check-cast p1, Lorg/chromium/net/CronetEngine;

    invoke-virtual {p1, p0}, Lorg/chromium/net/CronetEngine;->openConnection(Ljava/net/URL;)Ljava/net/URLConnection;

    move-result-object p1

    .line 64
    instance-of v0, p1, Ljava/net/HttpURLConnection;

    if-eqz v0, :cond_17

    .line 65
    check-cast p1, Ljava/net/HttpURLConnection;
    :try_end_16
    .catchall {:try_start_2 .. :try_end_16} :catchall_18

    return-object p1

    .line 70
    :cond_17
    goto :goto_31

    .line 68
    :catchall_18
    move-exception p1

    .line 69
    new-instance v0, Ljava/lang/StringBuilder;

    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    const-string v1, "Cronet openConn fallback: "

    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    invoke-virtual {v0, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    move-result-object p1

    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p1

    const-string v0, "PatchLab-Spoof"

    invoke-static {v0, p1}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 72
    :cond_31
    :goto_31
    invoke-virtual {p0}, Ljava/net/URL;->openConnection()Ljava/net/URLConnection;

    move-result-object p0

    check-cast p0, Ljava/net/HttpURLConnection;

    return-object p0
.end method

.method private static postRequest(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)[B
    .registers 25

    .line 138
    move-object/from16 v1, p0

    move-object/from16 v2, p1

    const/4 v10, 0x1

    move-object/from16 v3, p2

    move-object/from16 v4, p3

    move-object/from16 v5, p4

    move-object/from16 v6, p5

    move-object/from16 v7, p6

    move-object/from16 v8, p7

    move-object/from16 v9, p8

    :try_start_13
    invoke-static/range {v3 .. v10}, Lapp/patchlab/video/FetchStreamsCallable;->postRequestOnce(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Z)[B

    move-result-object v0
    :try_end_17
    .catchall {:try_start_13 .. :try_end_17} :catchall_18

    return-object v0

    .line 139
    :catchall_18
    move-exception v0

    move-object v3, v0

    .line 140
    invoke-static {}, Lapp/patchlab/video/SpoofVideoStreamsHelper;->getCronetEngine()Ljava/lang/Object;

    move-result-object v0

    instance-of v0, v0, Lorg/chromium/net/CronetEngine;

    .line 141
    const/4 v4, 0x0

    const-string v5, ": "

    const-string v6, " err for "

    const-string v7, "PatchLab-Spoof"

    if-eqz v0, :cond_60

    .line 143
    const/4 v15, 0x0

    move-object/from16 v8, p2

    move-object/from16 v9, p3

    move-object/from16 v10, p4

    move-object/from16 v11, p5

    move-object/from16 v12, p6

    move-object/from16 v13, p7

    move-object/from16 v14, p8

    :try_start_38
    invoke-static/range {v8 .. v15}, Lapp/patchlab/video/FetchStreamsCallable;->postRequestOnce(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Z)[B

    move-result-object v0
    :try_end_3c
    .catchall {:try_start_38 .. :try_end_3c} :catchall_3d

    return-object v0

    .line 144
    :catchall_3d
    move-exception v0

    move-object v3, v0

    .line 145
    new-instance v0, Ljava/lang/StringBuilder;

    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    invoke-virtual {v0, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    invoke-virtual {v0, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    invoke-virtual {v0, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    move-result-object v0

    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    invoke-static {v7, v0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 146
    return-object v4

    .line 149
    :cond_60
    new-instance v0, Ljava/lang/StringBuilder;

    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    invoke-virtual {v0, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    invoke-virtual {v0, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    invoke-virtual {v0, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    move-result-object v0

    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    invoke-static {v7, v0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 150
    return-object v4
.end method

.method private static postRequestOnce(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Z)[B
    .registers 10
    .annotation system Ldalvik/annotation/Throws;
        value = {
            Ljava/lang/Exception;
        }
    .end annotation

    .line 85
    nop

    .line 87
    const/4 v0, 0x0

    :try_start_2
    new-instance v1, Ljava/net/URL;

    invoke-direct {v1, p0}, Ljava/net/URL;-><init>(Ljava/lang/String;)V

    invoke-static {v1, p7}, Lapp/patchlab/video/FetchStreamsCallable;->openConn(Ljava/net/URL;Z)Ljava/net/HttpURLConnection;

    move-result-object v0

    .line 88
    const-string p0, "POST"

    invoke-virtual {v0, p0}, Ljava/net/HttpURLConnection;->setRequestMethod(Ljava/lang/String;)V

    .line 89
    const/16 p0, 0xbb8

    invoke-virtual {v0, p0}, Ljava/net/HttpURLConnection;->setConnectTimeout(I)V

    .line 90
    const/16 p0, 0x1194

    invoke-virtual {v0, p0}, Ljava/net/HttpURLConnection;->setReadTimeout(I)V

    .line 91
    const/4 p0, 0x1

    invoke-virtual {v0, p0}, Ljava/net/HttpURLConnection;->setDoOutput(Z)V

    .line 92
    const-string p0, "Content-Type"

    const-string p7, "application/json; charset=UTF-8"

    invoke-virtual {v0, p0, p7}, Ljava/net/HttpURLConnection;->setRequestProperty(Ljava/lang/String;Ljava/lang/String;)V

    .line 93
    const-string p0, "User-Agent"

    invoke-virtual {v0, p0, p3}, Ljava/net/HttpURLConnection;->setRequestProperty(Ljava/lang/String;Ljava/lang/String;)V

    .line 94
    const-string p0, "X-Youtube-Client-Name"

    invoke-virtual {v0, p0, p1}, Ljava/net/HttpURLConnection;->setRequestProperty(Ljava/lang/String;Ljava/lang/String;)V

    .line 95
    const-string p0, "X-Youtube-Client-Version"

    invoke-virtual {v0, p0, p2}, Ljava/net/HttpURLConnection;->setRequestProperty(Ljava/lang/String;Ljava/lang/String;)V

    .line 96
    if-eqz p4, :cond_41

    invoke-virtual {p4}, Ljava/lang/String;->isEmpty()Z

    move-result p0

    if-nez p0, :cond_41

    .line 97
    const-string p0, "X-Goog-Visitor-Id"

    invoke-virtual {v0, p0, p4}, Ljava/net/HttpURLConnection;->setRequestProperty(Ljava/lang/String;Ljava/lang/String;)V

    .line 99
    :cond_41
    if-eqz p5, :cond_4e

    invoke-virtual {p5}, Ljava/lang/String;->isEmpty()Z

    move-result p0

    if-nez p0, :cond_4e

    .line 100
    const-string p0, "Authorization"

    invoke-virtual {v0, p0, p5}, Ljava/net/HttpURLConnection;->setRequestProperty(Ljava/lang/String;Ljava/lang/String;)V

    .line 102
    :cond_4e
    const-string p0, "UTF-8"

    invoke-virtual {p6, p0}, Ljava/lang/String;->getBytes(Ljava/lang/String;)[B

    move-result-object p0

    .line 103
    array-length p1, p0

    invoke-virtual {v0, p1}, Ljava/net/HttpURLConnection;->setFixedLengthStreamingMode(I)V

    .line 104
    invoke-virtual {v0}, Ljava/net/HttpURLConnection;->getOutputStream()Ljava/io/OutputStream;

    move-result-object p1

    .line 105
    invoke-virtual {p1, p0}, Ljava/io/OutputStream;->write([B)V

    .line 106
    invoke-virtual {p1}, Ljava/io/OutputStream;->close()V

    .line 108
    invoke-virtual {v0}, Ljava/net/HttpURLConnection;->getResponseCode()I

    move-result p0

    .line 109
    const/16 p1, 0xc8

    if-ne p0, p1, :cond_92

    .line 112
    invoke-virtual {v0}, Ljava/net/HttpURLConnection;->getInputStream()Ljava/io/InputStream;

    move-result-object p0

    .line 113
    new-instance p1, Ljava/io/ByteArrayOutputStream;

    const/16 p2, 0x4000

    invoke-direct {p1, p2}, Ljava/io/ByteArrayOutputStream;-><init>(I)V

    .line 114
    const/16 p2, 0x2000

    new-array p2, p2, [B

    .line 116
    :goto_79
    invoke-virtual {p0, p2}, Ljava/io/InputStream;->read([B)I

    move-result p3

    const/4 p4, -0x1

    if-eq p3, p4, :cond_85

    .line 117
    const/4 p4, 0x0

    invoke-virtual {p1, p2, p4, p3}, Ljava/io/ByteArrayOutputStream;->write([BII)V

    goto :goto_79

    .line 119
    :cond_85
    invoke-virtual {p0}, Ljava/io/InputStream;->close()V

    .line 120
    invoke-virtual {p1}, Ljava/io/ByteArrayOutputStream;->toByteArray()[B

    move-result-object p0
    :try_end_8c
    .catchall {:try_start_2 .. :try_end_8c} :catchall_ab

    .line 122
    if-eqz v0, :cond_91

    invoke-virtual {v0}, Ljava/net/HttpURLConnection;->disconnect()V

    .line 120
    :cond_91
    return-object p0

    .line 110
    :cond_92
    :try_start_92
    new-instance p1, Ljava/io/IOException;

    new-instance p2, Ljava/lang/StringBuilder;

    invoke-direct {p2}, Ljava/lang/StringBuilder;-><init>()V

    const-string p3, "HTTP "

    invoke-virtual {p2, p3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p2

    invoke-virtual {p2, p0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    move-result-object p0

    invoke-virtual {p0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p0

    invoke-direct {p1, p0}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    throw p1
    :try_end_ab
    .catchall {:try_start_92 .. :try_end_ab} :catchall_ab

    .line 122
    :catchall_ab
    move-exception p0

    if-eqz v0, :cond_b1

    invoke-virtual {v0}, Ljava/net/HttpURLConnection;->disconnect()V

    .line 123
    :cond_b1
    throw p0
.end method

.method private requestCreator()[B
    .registers 10

    .line 241
    iget-object v0, p0, Lapp/patchlab/video/FetchStreamsCallable;->auth:Ljava/lang/String;

    if-eqz v0, :cond_3b

    invoke-virtual {v0}, Ljava/lang/String;->isEmpty()Z

    move-result v0

    if-eqz v0, :cond_b

    goto :goto_3b

    .line 242
    :cond_b
    iget-object v0, p0, Lapp/patchlab/video/FetchStreamsCallable;->videoId:Ljava/lang/String;

    invoke-static {v0}, Lapp/patchlab/video/FetchStreamsCallable;->escapeJson(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v0

    .line 243
    const-string v5, "com.google.android.apps.youtube.creator/26.10.000 (Linux; U; Android 16; en_US; Pixel 10 Pro XL Build/BD3A.251005.003.W3) gzip"

    .line 244
    new-instance v1, Ljava/lang/StringBuilder;

    invoke-direct {v1}, Ljava/lang/StringBuilder;-><init>()V

    const-string v2, "{\"context\":{\"client\":{\"clientName\":\"ANDROID_CREATOR\",\"clientVersion\":\"26.10.000\",\"deviceMake\":\"Google\",\"deviceModel\":\"Pixel 10 Pro XL\",\"osName\":\"Android\",\"osVersion\":\"16\",\"androidSdkVersion\":36}},\"videoId\":\""

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    const-string v1, "\",\"contentCheckOk\":true,\"racyCheckOk\":true}"

    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v8

    .line 246
    const-string v2, "ANDROID_CREATOR"

    const-string v3, "14"

    const-string v4, "26.10.000"

    const/4 v6, 0x0

    iget-object v7, p0, Lapp/patchlab/video/FetchStreamsCallable;->auth:Ljava/lang/String;

    move-object v1, p0

    invoke-direct/range {v1 .. v8}, Lapp/patchlab/video/FetchStreamsCallable;->executePlayer(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)[B

    move-result-object v0

    return-object v0

    .line 241
    :cond_3b
    :goto_3b
    const/4 v0, 0x0

    return-object v0
.end method

.method private requestIos()[B
    .registers 10

    .line 271
    iget-object v0, p0, Lapp/patchlab/video/FetchStreamsCallable;->videoId:Ljava/lang/String;

    invoke-static {v0}, Lapp/patchlab/video/FetchStreamsCallable;->escapeJson(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v0

    .line 272
    const-string v5, "com.google.ios.youtube/20.10.4 (iPhone16,2; U; CPU iOS 18_3_2 like Mac OS X; en_US)"

    .line 273
    nop

    .line 274
    sget-object v1, Lapp/patchlab/video/FetchStreamsCallable;->iosVisitorId:Ljava/lang/String;

    .line 275
    const-string v2, "\"clientName\":\"IOS\",\"clientVersion\":\"20.10.4\",\"deviceMake\":\"Apple\",\"deviceModel\":\"iPhone16,2\",\"osName\":\"iPhone\",\"osVersion\":\"18.3.2.22D82\""

    if-eqz v1, :cond_18

    invoke-virtual {v1}, Ljava/lang/String;->isEmpty()Z

    move-result v3

    if-eqz v3, :cond_16

    goto :goto_18

    :cond_16
    move-object v6, v1

    goto :goto_2d

    .line 276
    :cond_18
    :goto_18
    const-string v1, "5"

    const-string v3, "20.10.4"

    const-string v4, "IOS"

    invoke-static {v4, v1, v3, v5, v2}, Lapp/patchlab/video/FetchStreamsCallable;->fetchVisitorId(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    move-result-object v1

    .line 277
    if-eqz v1, :cond_2c

    invoke-virtual {v1}, Ljava/lang/String;->isEmpty()Z

    move-result v3

    if-nez v3, :cond_2c

    sput-object v1, Lapp/patchlab/video/FetchStreamsCallable;->iosVisitorId:Ljava/lang/String;

    .line 279
    :cond_2c
    move-object v6, v1

    :goto_2d
    new-instance v1, Ljava/lang/StringBuilder;

    invoke-direct {v1}, Ljava/lang/StringBuilder;-><init>()V

    .line 280
    const-string v3, "{\"context\":{\"client\":{"

    invoke-virtual {v1, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v3

    invoke-virtual {v3, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 281
    if-eqz v6, :cond_56

    invoke-virtual {v6}, Ljava/lang/String;->isEmpty()Z

    move-result v2

    if-nez v2, :cond_56

    .line 282
    const-string v2, ",\"visitorData\":\""

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v2

    invoke-static {v6}, Lapp/patchlab/video/FetchStreamsCallable;->escapeJson(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v3

    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v2

    const/16 v3, 0x22

    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 284
    :cond_56
    const-string v2, "}},\"videoId\":\""

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v2

    invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    .line 285
    const-string v2, "\",\"contentCheckOk\":true,\"racyCheckOk\":true}"

    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 286
    const-string v2, "IOS"

    const-string v3, "5"

    const-string v4, "20.10.4"

    const/4 v7, 0x0

    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v8

    move-object v1, p0

    invoke-direct/range {v1 .. v8}, Lapp/patchlab/video/FetchStreamsCallable;->executePlayer(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)[B

    move-result-object v0

    .line 287
    if-nez v0, :cond_7a

    const/4 v1, 0x0

    sput-object v1, Lapp/patchlab/video/FetchStreamsCallable;->iosVisitorId:Ljava/lang/String;

    .line 288
    :cond_7a
    return-object v0
.end method

.method private requestVisionOs(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)[B
    .registers 16

    .line 202
    iget-object v0, p0, Lapp/patchlab/video/FetchStreamsCallable;->videoId:Ljava/lang/String;

    invoke-static {v0}, Lapp/patchlab/video/FetchStreamsCallable;->escapeJson(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v0

    .line 203
    new-instance v1, Ljava/lang/StringBuilder;

    invoke-direct {v1}, Ljava/lang/StringBuilder;-><init>()V

    const-string v2, "com.google.visionosyoutube/"

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    invoke-virtual {v1, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    const-string v2, " ("

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    invoke-virtual {v1, p2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    const-string v2, "; U; CPU visionOS "

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    invoke-virtual {v1, p4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p4

    const-string v1, " like Mac OS X; en_US) gzip"

    invoke-virtual {p4, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p4

    invoke-virtual {p4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p4

    .line 205
    new-instance v1, Ljava/lang/StringBuilder;

    invoke-direct {v1}, Ljava/lang/StringBuilder;-><init>()V

    const-string v2, "\"clientName\":\"VISIONOS\",\"clientVersion\":\""

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    invoke-virtual {v1, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    const-string v2, "\",\"deviceMake\":\"Apple\",\"deviceModel\":\""

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    invoke-virtual {v1, p2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p2

    const-string v1, "\",\"osName\":\"visionOS\",\"osVersion\":\""

    invoke-virtual {p2, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p2

    invoke-virtual {p2, p3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p2

    const-string p3, "\""

    invoke-virtual {p2, p3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p2

    invoke-virtual {p2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p2

    .line 209
    const/4 p3, 0x0

    :goto_61
    const/4 v1, 0x3

    const/4 v9, 0x0

    if-ge p3, v1, :cond_115

    .line 210
    sget-object v1, Lapp/patchlab/video/FetchStreamsCallable;->visionOsVisitorId:Ljava/lang/String;

    .line 211
    if-eqz v1, :cond_72

    invoke-virtual {v1}, Ljava/lang/String;->isEmpty()Z

    move-result v2

    if-eqz v2, :cond_70

    goto :goto_72

    :cond_70
    move-object v6, v1

    goto :goto_85

    .line 212
    :cond_72
    :goto_72
    const-string v1, "VISIONOS"

    const-string v2, "101"

    invoke-static {v1, v2, p1, p4, p2}, Lapp/patchlab/video/FetchStreamsCallable;->fetchVisitorId(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    move-result-object v1

    .line 213
    if-eqz v1, :cond_84

    invoke-virtual {v1}, Ljava/lang/String;->isEmpty()Z

    move-result v2

    if-nez v2, :cond_84

    .line 214
    sput-object v1, Lapp/patchlab/video/FetchStreamsCallable;->visionOsVisitorId:Ljava/lang/String;

    .line 217
    :cond_84
    move-object v6, v1

    :goto_85
    new-instance v1, Ljava/lang/StringBuilder;

    invoke-direct {v1}, Ljava/lang/StringBuilder;-><init>()V

    .line 218
    const-string v2, "{\"context\":{\"client\":{"

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v2

    invoke-virtual {v2, p2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 219
    if-eqz v6, :cond_ae

    invoke-virtual {v6}, Ljava/lang/String;->isEmpty()Z

    move-result v2

    if-nez v2, :cond_ae

    .line 220
    const-string v2, ",\"visitorData\":\""

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v2

    invoke-static {v6}, Lapp/patchlab/video/FetchStreamsCallable;->escapeJson(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v3

    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v2

    const/16 v3, 0x22

    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 222
    :cond_ae
    const-string v2, "}},\"videoId\":\""

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v2

    invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v2

    .line 223
    const-string v3, "\",\"contentCheckOk\":true,\"racyCheckOk\":true}"

    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 225
    new-instance v2, Ljava/lang/StringBuilder;

    invoke-direct {v2}, Ljava/lang/StringBuilder;-><init>()V

    const-string v10, "VISIONOS_"

    invoke-virtual {v2, v10}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v2

    invoke-virtual {v2, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v2

    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v2

    const-string v3, "101"

    const/4 v7, 0x0

    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v8

    move-object v1, p0

    move-object v4, p1

    move-object v5, p4

    invoke-direct/range {v1 .. v8}, Lapp/patchlab/video/FetchStreamsCallable;->executePlayer(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)[B

    move-result-object v1

    .line 226
    if-nez v1, :cond_e3

    .line 227
    sput-object v9, Lapp/patchlab/video/FetchStreamsCallable;->visionOsVisitorId:Ljava/lang/String;

    .line 228
    goto :goto_110

    .line 230
    :cond_e3
    const-string v2, "pcm2=yes"

    invoke-static {v1, v2}, Lapp/patchlab/video/FetchStreamsCallable;->containsAscii([BLjava/lang/String;)Z

    move-result v2

    if-eqz v2, :cond_114

    .line 231
    new-instance v1, Ljava/lang/StringBuilder;

    invoke-direct {v1}, Ljava/lang/StringBuilder;-><init>()V

    invoke-virtual {v1, v10}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    invoke-virtual {v1, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    const-string v2, " pcm2=yes A/B visitor, rotating visitorId for "

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    iget-object v2, p0, Lapp/patchlab/video/FetchStreamsCallable;->videoId:Ljava/lang/String;

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v1

    const-string v2, "PatchLab-Spoof"

    invoke-static {v2, v1}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 232
    sput-object v9, Lapp/patchlab/video/FetchStreamsCallable;->visionOsVisitorId:Ljava/lang/String;

    .line 233
    nop

    .line 209
    :goto_110
    add-int/lit8 p3, p3, 0x1

    goto/16 :goto_61

    .line 235
    :cond_114
    return-object v1

    .line 237
    :cond_115
    return-object v9
.end method

.method private requestVr()[B
    .locals 12

    .line 250
    iget-object v0, p0, Lapp/patchlab/video/FetchStreamsCallable;->videoId:Ljava/lang/String;

    invoke-static {v0}, Lapp/patchlab/video/FetchStreamsCallable;->escapeJson(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v0

    .line 251
    const-string v5, "com.google.android.apps.youtube.vr.pico/1.64.34 (Linux; U; Android 10; en_US; A8110 Build/5.13.7) gzip"

    .line 252
    const-string v9, "\"clientName\":\"ANDROID_VR\",\"clientVersion\":\"1.64.34\",\"deviceMake\":\"Pico\",\"deviceModel\":\"A8110\",\"osName\":\"Android\",\"osVersion\":\"10\",\"androidSdkVersion\":29"

    const/4 v10, 0x0

    :goto_vr_loop
    const/4 v1, 0x3

    const/4 v11, 0x0

    if-ge v10, v1, :cond_vr_done

    .line 253
    sget-object v1, Lapp/patchlab/video/FetchStreamsCallable;->vrVisitorId:Ljava/lang/String;

    if-eqz v1, :cond_18

    invoke-virtual {v1}, Ljava/lang/String;->isEmpty()Z

    move-result v3

    if-eqz v3, :cond_16

    goto :goto_18

    :cond_16
    move-object v6, v1

    goto :goto_2d

    .line 255
    :cond_18
    :goto_18
    const-string v1, "28"

    const-string v3, "1.64.34"

    const-string v4, "ANDROID_VR"

    invoke-static {v4, v1, v3, v5, v9}, Lapp/patchlab/video/FetchStreamsCallable;->fetchVisitorId(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    move-result-object v1

    .line 256
    if-eqz v1, :cond_2c

    invoke-virtual {v1}, Ljava/lang/String;->isEmpty()Z

    move-result v3

    if-nez v3, :cond_2c

    sput-object v1, Lapp/patchlab/video/FetchStreamsCallable;->vrVisitorId:Ljava/lang/String;

    .line 258
    :cond_2c
    move-object v6, v1

    :goto_2d
    new-instance v1, Ljava/lang/StringBuilder;

    invoke-direct {v1}, Ljava/lang/StringBuilder;-><init>()V

    .line 259
    const-string v3, "{\"context\":{\"client\":{"

    invoke-virtual {v1, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v3

    invoke-virtual {v3, v9}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 260
    if-eqz v6, :cond_56

    invoke-virtual {v6}, Ljava/lang/String;->isEmpty()Z

    move-result v2

    if-nez v2, :cond_56

    .line 261
    const-string v2, ",\"visitorData\":\""

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v2

    invoke-static {v6}, Lapp/patchlab/video/FetchStreamsCallable;->escapeJson(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v3

    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v2

    const/16 v3, 0x22

    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 263
    :cond_56
    const-string v2, "}},\"videoId\":\""

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v2

    invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v2

    .line 264
    const-string v3, "\",\"contentCheckOk\":true,\"racyCheckOk\":true}"

    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 265
    const-string v2, "ANDROID_VR"

    const-string v3, "28"

    const-string v4, "1.64.34"

    const/4 v7, 0x0

    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v8

    move-object v1, p0

    invoke-direct/range {v1 .. v8}, Lapp/patchlab/video/FetchStreamsCallable;->executePlayer(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)[B

    move-result-object v1

    .line 266
    if-nez v1, :cond_vr_check_pcm

    sput-object v11, Lapp/patchlab/video/FetchStreamsCallable;->vrVisitorId:Ljava/lang/String;

    goto :goto_vr_next

    :cond_vr_check_pcm
    const-string v2, "pcm2=yes"

    invoke-static {v1, v2}, Lapp/patchlab/video/FetchStreamsCallable;->containsAscii([BLjava/lang/String;)Z

    move-result v2

    if-eqz v2, :cond_vr_ok

    new-instance v2, Ljava/lang/StringBuilder;

    invoke-direct {v2}, Ljava/lang/StringBuilder;-><init>()V

    const-string v3, "ANDROID_VR pcm2=yes A/B visitor, rotating visitorId for "

    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v2

    iget-object v3, p0, Lapp/patchlab/video/FetchStreamsCallable;->videoId:Ljava/lang/String;

    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v2

    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v2

    const-string v3, "PatchLab-Spoof"

    invoke-static {v3, v2}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    sput-object v11, Lapp/patchlab/video/FetchStreamsCallable;->vrVisitorId:Ljava/lang/String;

    :goto_vr_next
    add-int/lit8 v10, v10, 0x1

    goto/16 :goto_vr_loop

    :cond_vr_ok
    return-object v1

    :cond_vr_done
    return-object v11
.end method

.method public static resetVisitorIds()V
    .locals 1

    const/4 v0, 0x0

    sput-object v0, Lapp/patchlab/video/FetchStreamsCallable;->visionOsVisitorId:Ljava/lang/String;

    sput-object v0, Lapp/patchlab/video/FetchStreamsCallable;->vrVisitorId:Ljava/lang/String;

    sput-object v0, Lapp/patchlab/video/FetchStreamsCallable;->iosVisitorId:Ljava/lang/String;

    return-void
.end method


# virtual methods
.method public bridge synthetic call()Ljava/lang/Object;
    .registers 2
    .annotation system Ldalvik/annotation/Throws;
        value = {
            Ljava/lang/Exception;
        }
    .end annotation

    .line 15
    invoke-virtual {p0}, Lapp/patchlab/video/FetchStreamsCallable;->call()[B

    move-result-object v0

    return-object v0
.end method

.method private requestVisionOsVersions()[B
    .locals 4

    # Upstream Morphe default: VISIONOS 1.02 on RealityDevice14,1 (stable VP9/H264 DASH, no AV1 403 wall)
    const-string v0, "26.6.1"

    const-string v1, "26_6_1"

    const-string v2, "1.02"

    const-string v3, "RealityDevice14,1"

    invoke-direct {p0, v2, v3, v0, v1}, Lapp/patchlab/video/FetchStreamsCallable;->requestVisionOs(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)[B

    move-result-object v0

    if-eqz v0, :visionos_106

    return-object v0

    :visionos_106
    const-string v0, "27.2"

    const-string v1, "27_2"

    const-string v2, "1.06"

    invoke-direct {p0, v2, v3, v0, v1}, Lapp/patchlab/video/FetchStreamsCallable;->requestVisionOs(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)[B

    move-result-object v0

    if-eqz v0, :older_visionos

    return-object v0

    :older_visionos
    const-string v0, "26.6.1"

    const-string v1, "26_6_1"

    const-string v2, "1.03"

    const-string v3, "RealityDevice17,1"

    invoke-direct {p0, v2, v3, v0, v1}, Lapp/patchlab/video/FetchStreamsCallable;->requestVisionOs(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)[B

    move-result-object v0

    return-object v0
.end method

# The streams from the client chosen in the settings (see PatchLabPrefs.getSpoofClient), or null.
.method private requestClient(I)[B
    .locals 1

    packed-switch p1, :clients

    const/4 v0, 0x0

    return-object v0

    :client_visionos
    invoke-direct {p0}, Lapp/patchlab/video/FetchStreamsCallable;->requestVisionOsVersions()[B

    move-result-object v0

    return-object v0

    :client_creator
    invoke-direct {p0}, Lapp/patchlab/video/FetchStreamsCallable;->requestCreator()[B

    move-result-object v0

    return-object v0

    :client_vr
    invoke-direct {p0}, Lapp/patchlab/video/FetchStreamsCallable;->requestVr()[B

    move-result-object v0

    return-object v0

    :client_ios
    invoke-direct {p0}, Lapp/patchlab/video/FetchStreamsCallable;->requestIos()[B

    move-result-object v0

    return-object v0

    :clients
    .packed-switch 0x1
        :client_visionos
        :client_creator
        :client_vr
        :client_ios
    .end packed-switch
.end method

.method public call()[B
    .locals 3

    # The preferred client first, then the others in reliability order:
    # VISIONOS (1.02/1.06/1.03) -> ANDROID_VR (1.64.34 Pico) -> ANDROID_CREATOR -> IOS.
    invoke-static {}, Lapp/patchlab/settings/PatchLabPrefs;->getSpoofClient()I

    move-result v0

    invoke-direct {p0, v0}, Lapp/patchlab/video/FetchStreamsCallable;->requestClient(I)[B

    move-result-object v1

    if-eqz v1, :try_visionos

    return-object v1

    :try_visionos
    const/4 v2, 0x1

    if-eq v0, v2, :try_vr

    invoke-direct {p0}, Lapp/patchlab/video/FetchStreamsCallable;->requestVisionOsVersions()[B

    move-result-object v1

    if-eqz v1, :try_vr

    return-object v1

    :try_vr
    const/4 v2, 0x3

    if-eq v0, v2, :try_creator

    invoke-direct {p0}, Lapp/patchlab/video/FetchStreamsCallable;->requestVr()[B

    move-result-object v1

    if-eqz v1, :try_creator

    return-object v1

    :try_creator
    const/4 v2, 0x2

    if-eq v0, v2, :try_ios

    invoke-direct {p0}, Lapp/patchlab/video/FetchStreamsCallable;->requestCreator()[B

    move-result-object v1

    if-eqz v1, :try_ios

    return-object v1

    :try_ios
    const/4 v2, 0x4

    if-eq v0, v2, :no_client

    invoke-direct {p0}, Lapp/patchlab/video/FetchStreamsCallable;->requestIos()[B

    move-result-object v1

    return-object v1

    :no_client
    const/4 v1, 0x0

    return-object v1
.end method
""".trimIndent()

private val SPOOF_VIDEO_STREAMS_HELPER_SMALI = """
.class public final Lapp/patchlab/video/SpoofVideoStreamsHelper;
.super Ljava/lang/Object;
.source "SpoofVideoStreamsHelper.java"


# static fields
.field private static final CACHE:Ljava/util/concurrent/ConcurrentHashMap;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Ljava/util/concurrent/ConcurrentHashMap<",
            "Ljava/lang/String;",
            "Ljava/util/concurrent/FutureTask<",
            "[B>;>;"
        }
    .end annotation
.end field

.field private static final EXECUTOR:Ljava/util/concurrent/ExecutorService;

# videoId -> SystemClock.elapsedRealtime() when its fetch in CACHE was started.
.field private static final FETCH_TIMES:Ljava/util/concurrent/ConcurrentHashMap;

.field private static final SPOOFED_VIDEOS:Ljava/util/concurrent/ConcurrentHashMap;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Ljava/util/concurrent/ConcurrentHashMap<",
            "Ljava/lang/String;",
            "Ljava/lang/Boolean;",
            ">;"
        }
    .end annotation
.end field

.field private static volatile cronetEngine:Ljava/lang/Object;

.field private static volatile lastAuth:Ljava/lang/String;

.field private static volatile lastSpoofSucceeded:Z

.field private static volatile lastVisitorId:Ljava/lang/String;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 15
    invoke-static {}, Ljava/util/concurrent/Executors;->newCachedThreadPool()Ljava/util/concurrent/ExecutorService;

    move-result-object v0

    sput-object v0, Lapp/patchlab/video/SpoofVideoStreamsHelper;->EXECUTOR:Ljava/util/concurrent/ExecutorService;

    .line 16
    new-instance v0, Ljava/util/concurrent/ConcurrentHashMap;

    invoke-direct {v0}, Ljava/util/concurrent/ConcurrentHashMap;-><init>()V

    sput-object v0, Lapp/patchlab/video/SpoofVideoStreamsHelper;->CACHE:Ljava/util/concurrent/ConcurrentHashMap;

    .line 17
    new-instance v0, Ljava/util/concurrent/ConcurrentHashMap;

    invoke-direct {v0}, Ljava/util/concurrent/ConcurrentHashMap;-><init>()V

    sput-object v0, Lapp/patchlab/video/SpoofVideoStreamsHelper;->SPOOFED_VIDEOS:Ljava/util/concurrent/ConcurrentHashMap;

    new-instance v0, Ljava/util/concurrent/ConcurrentHashMap;

    invoke-direct {v0}, Ljava/util/concurrent/ConcurrentHashMap;-><init>()V

    sput-object v0, Lapp/patchlab/video/SpoofVideoStreamsHelper;->FETCH_TIMES:Ljava/util/concurrent/ConcurrentHashMap;

    .line 18
    const/4 v0, 0x0

    sput-boolean v0, Lapp/patchlab/video/SpoofVideoStreamsHelper;->lastSpoofSucceeded:Z

    return-void
.end method

.method public constructor <init>()V
    .locals 0

    .line 23
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method private static clearAuthIfMissing(Ljava/util/Map;)V
    .locals 4

    :try_start_auth
    if-eqz p0, :clear_auth

    invoke-interface {p0}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    move-result-object v0

    invoke-interface {v0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    move-result-object v0

    :loop_auth
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    move-result v1

    if-eqz v1, :clear_auth

    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v1

    check-cast v1, Ljava/util/Map${'$'}Entry;

    invoke-interface {v1}, Ljava/util/Map${'$'}Entry;->getKey()Ljava/lang/Object;

    move-result-object v2

    instance-of v3, v2, Ljava/lang/String;

    if-eqz v3, :loop_auth

    check-cast v2, Ljava/lang/String;

    const-string v3, "Authorization"

    invoke-virtual {v3, v2}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z

    move-result v3

    if-eqz v3, :loop_auth

    invoke-interface {v1}, Ljava/util/Map${'$'}Entry;->getValue()Ljava/lang/Object;

    move-result-object v2

    instance-of v3, v2, Ljava/lang/String;

    if-eqz v3, :loop_auth

    check-cast v2, Ljava/lang/String;

    invoke-virtual {v2}, Ljava/lang/String;->isEmpty()Z

    move-result v3

    if-nez v3, :loop_auth

    # The request is signed in: captureHeaders() already keeps its token.
    return-void

    :clear_auth
    const/4 v0, 0x0

    sput-object v0, Lapp/patchlab/video/SpoofVideoStreamsHelper;->lastAuth:Ljava/lang/String;
    :try_end_auth
    .catchall {:try_start_auth .. :try_end_auth} :catchall_auth

    return-void

    :catchall_auth
    move-exception v0

    return-void
.end method

.method private static recordFetch(Ljava/lang/String;)V
    .locals 3

    sget-object v0, Lapp/patchlab/video/SpoofVideoStreamsHelper;->FETCH_TIMES:Ljava/util/concurrent/ConcurrentHashMap;

    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    move-result-wide v1

    invoke-static {v1, v2}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    move-result-object v1

    invoke-virtual {v0, p0, v1}, Ljava/util/concurrent/ConcurrentHashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    return-void
.end method

# Returns null (and removes it from CACHE) if the fetch is finished and was started more than an hour ago,
# otherwise returns the fetch. Stream URLs expire some hours after they are fetched.
.method private static dropIfStale(Ljava/lang/String;Ljava/util/concurrent/FutureTask;)Ljava/util/concurrent/FutureTask;
    .locals 5

    if-eqz p1, :keep_fetch

    invoke-virtual {p1}, Ljava/util/concurrent/FutureTask;->isDone()Z

    move-result v0

    if-eqz v0, :keep_fetch

    sget-object v0, Lapp/patchlab/video/SpoofVideoStreamsHelper;->FETCH_TIMES:Ljava/util/concurrent/ConcurrentHashMap;

    invoke-virtual {v0, p0}, Ljava/util/concurrent/ConcurrentHashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Ljava/lang/Long;

    if-eqz v0, :keep_fetch

    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    move-result-wide v1

    invoke-virtual {v0}, Ljava/lang/Long;->longValue()J

    move-result-wide v3

    sub-long/2addr v1, v3

    const-wide/32 v3, 0x36ee80

    cmp-long v0, v1, v3

    if-ltz v0, :keep_fetch

    sget-object v0, Lapp/patchlab/video/SpoofVideoStreamsHelper;->CACHE:Ljava/util/concurrent/ConcurrentHashMap;

    invoke-virtual {v0, p0, p1}, Ljava/util/concurrent/ConcurrentHashMap;->remove(Ljava/lang/Object;Ljava/lang/Object;)Z

    const/4 v0, 0x0

    return-object v0

    :keep_fetch
    return-object p1
.end method

# Bounds CACHE by removing finished fetches first, so fetches that are still running (such as Shorts
# that are loaded ahead) are not dropped and started again.
.method private static trimCache()V
    .locals 5

    sget-object v0, Lapp/patchlab/video/SpoofVideoStreamsHelper;->FETCH_TIMES:Ljava/util/concurrent/ConcurrentHashMap;

    invoke-virtual {v0}, Ljava/util/concurrent/ConcurrentHashMap;->size()I

    move-result v1

    const/16 v2, 0x80

    if-le v1, v2, :check_cache_size

    invoke-virtual {v0}, Ljava/util/concurrent/ConcurrentHashMap;->clear()V

    :check_cache_size
    sget-object v0, Lapp/patchlab/video/SpoofVideoStreamsHelper;->CACHE:Ljava/util/concurrent/ConcurrentHashMap;

    invoke-virtual {v0}, Ljava/util/concurrent/ConcurrentHashMap;->size()I

    move-result v1

    const/16 v2, 0x20

    if-le v1, v2, :trim_done

    invoke-virtual {v0}, Ljava/util/concurrent/ConcurrentHashMap;->entrySet()Ljava/util/Set;

    move-result-object v1

    invoke-interface {v1}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    move-result-object v1

    :trim_loop
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    move-result v2

    if-eqz v2, :trim_check_again

    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v2

    check-cast v2, Ljava/util/Map${'$'}Entry;

    invoke-interface {v2}, Ljava/util/Map${'$'}Entry;->getValue()Ljava/lang/Object;

    move-result-object v3

    check-cast v3, Ljava/util/concurrent/FutureTask;

    if-eqz v3, :trim_loop

    invoke-virtual {v3}, Ljava/util/concurrent/FutureTask;->isDone()Z

    move-result v3

    if-eqz v3, :trim_loop

    invoke-interface {v1}, Ljava/util/Iterator;->remove()V

    sget-object v3, Lapp/patchlab/video/SpoofVideoStreamsHelper;->FETCH_TIMES:Ljava/util/concurrent/ConcurrentHashMap;

    invoke-interface {v2}, Ljava/util/Map${'$'}Entry;->getKey()Ljava/lang/Object;

    move-result-object v4

    invoke-virtual {v3, v4}, Ljava/util/concurrent/ConcurrentHashMap;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    goto :trim_loop

    :trim_check_again
    # Only fetches that are running are left: clear them all if there are still too many.
    invoke-virtual {v0}, Ljava/util/concurrent/ConcurrentHashMap;->size()I

    move-result v1

    const/16 v2, 0x40

    if-le v1, v2, :trim_done

    invoke-virtual {v0}, Ljava/util/concurrent/ConcurrentHashMap;->clear()V

    sget-object v0, Lapp/patchlab/video/SpoofVideoStreamsHelper;->FETCH_TIMES:Ljava/util/concurrent/ConcurrentHashMap;

    invoke-virtual {v0}, Ljava/util/concurrent/ConcurrentHashMap;->clear()V

    :trim_done
    return-void
.end method

.method public static captureHeaders(Ljava/util/Map;)V
    .locals 3
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "(",
            "Ljava/util/Map<",
            "Ljava/lang/String;",
            "Ljava/lang/String;",
            ">;)V"
        }
    .end annotation

    .line 26
    if-eqz p0, :cond_4b

    invoke-interface {p0}, Ljava/util/Map;->isEmpty()Z

    move-result v0

    if-eqz v0, :cond_9

    goto :goto_4b

    .line 27
    :cond_9
    invoke-interface {p0}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    move-result-object p0

    invoke-interface {p0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    move-result-object p0

    :cond_11
    :goto_11
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    move-result v0

    if-eqz v0, :cond_4a

    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Ljava/util/Map${'$'}Entry;

    .line 28
    invoke-interface {v0}, Ljava/util/Map${'$'}Entry;->getKey()Ljava/lang/Object;

    move-result-object v1

    check-cast v1, Ljava/lang/String;

    .line 29
    invoke-interface {v0}, Ljava/util/Map${'$'}Entry;->getValue()Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Ljava/lang/String;

    .line 30
    if-eqz v1, :cond_11

    if-eqz v0, :cond_11

    invoke-virtual {v0}, Ljava/lang/String;->isEmpty()Z

    move-result v2

    if-eqz v2, :cond_34

    goto :goto_11

    .line 31
    :cond_34
    const-string v2, "Authorization"

    invoke-virtual {v2, v1}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z

    move-result v2

    if-eqz v2, :cond_3f

    .line 32
    sput-object v0, Lapp/patchlab/video/SpoofVideoStreamsHelper;->lastAuth:Ljava/lang/String;

    goto :goto_49

    .line 33
    :cond_3f
    const-string v2, "X-Goog-Visitor-Id"

    invoke-virtual {v2, v1}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z

    move-result v1

    if-eqz v1, :cond_49

    .line 34
    sput-object v0, Lapp/patchlab/video/SpoofVideoStreamsHelper;->lastVisitorId:Ljava/lang/String;

    .line 36
    :cond_49
    :goto_49
    goto :goto_11

    .line 37
    :cond_4a
    return-void

    .line 26
    :cond_4b
    :goto_4b
    return-void
.end method

.method private static extractVideoIdFromProto([BIII)Ljava/lang/String;
    .locals 10

    .line 53
    const/4 v0, 0x0

    if-eqz p0, :cond_a9

    const/4 v1, 0x2

    if-le p3, v1, :cond_8

    goto/16 :goto_a9

    .line 54
    :cond_8
    :goto_8
    if-ge p1, p2, :cond_a8

    .line 55
    nop

    .line 56
    const/4 v2, 0x0

    const-wide/16 v3, 0x0

    move v5, v2

    .line 57
    :goto_f
    const/16 v6, 0x23

    if-ge p1, p2, :cond_2b

    .line 58
    add-int/lit8 v7, p1, 0x1

    aget-byte p1, p0, p1

    and-int/lit16 p1, p1, 0xff

    .line 59
    and-int/lit8 v8, p1, 0x7f

    int-to-long v8, v8

    shl-long/2addr v8, v5

    or-long/2addr v3, v8

    .line 60
    and-int/lit16 p1, p1, 0x80

    if-nez p1, :cond_24

    move p1, v7

    goto :goto_2b

    .line 61
    :cond_24
    add-int/lit8 v5, v5, 0x7

    .line 62
    if-le v5, v6, :cond_29

    return-object v0

    .line 63
    :cond_29
    move p1, v7

    goto :goto_f

    .line 64
    :cond_2b
    :goto_2b
    const/4 v5, 0x3

    ushr-long v7, v3, v5

    long-to-int v5, v7

    .line 65
    const-wide/16 v7, 0x7

    and-long/2addr v3, v7

    long-to-int v3, v3

    .line 66
    if-gtz v5, :cond_36

    return-object v0

    .line 67
    :cond_36
    if-nez v3, :cond_51

    .line 68
    nop

    .line 69
    :goto_39
    if-ge p1, p2, :cond_50

    .line 70
    add-int/lit8 v3, p1, 0x1

    aget-byte p1, p0, p1

    and-int/lit16 p1, p1, 0xff

    .line 71
    and-int/lit16 p1, p1, 0x80

    if-nez p1, :cond_47

    move p1, v3

    goto :goto_50

    .line 72
    :cond_47
    add-int/lit8 v2, v2, 0x7

    .line 73
    const/16 p1, 0x46

    if-le v2, p1, :cond_4e

    return-object v0

    .line 74
    :cond_4e
    move p1, v3

    goto :goto_39

    .line 75
    :cond_50
    :goto_50
    goto :goto_a4

    :cond_51
    const/4 v4, 0x1

    if-ne v3, v4, :cond_57

    .line 76
    add-int/lit8 p1, p1, 0x8

    goto :goto_a4

    .line 77
    :cond_57
    const/4 v4, 0x5

    if-ne v3, v4, :cond_5d

    .line 78
    add-int/lit8 p1, p1, 0x4

    goto :goto_a4

    .line 79
    :cond_5d
    if-ne v3, v1, :cond_a7

    .line 80
    nop

    .line 81
    move v3, v2

    .line 82
    :goto_61
    if-ge p1, p2, :cond_7a

    .line 83
    add-int/lit8 v4, p1, 0x1

    aget-byte p1, p0, p1

    and-int/lit16 p1, p1, 0xff

    .line 84
    and-int/lit8 v7, p1, 0x7f

    shl-int/2addr v7, v3

    or-int/2addr v2, v7

    .line 85
    and-int/lit16 p1, p1, 0x80

    if-nez p1, :cond_73

    move p1, v4

    goto :goto_7a

    .line 86
    :cond_73
    add-int/lit8 v3, v3, 0x7

    .line 87
    if-le v3, v6, :cond_78

    return-object v0

    .line 88
    :cond_78
    move p1, v4

    goto :goto_61

    .line 89
    :cond_7a
    :goto_7a
    if-ltz v2, :cond_a6

    add-int v3, p1, v2

    if-le v3, p2, :cond_81

    goto :goto_a6

    .line 90
    :cond_81
    if-ne v5, v1, :cond_93

    const/16 v4, 0xb

    if-ne v2, v4, :cond_93

    invoke-static {p0, p1, v4}, Lapp/patchlab/video/SpoofVideoStreamsHelper;->isVideoIdBytes([BII)Z

    move-result v5

    if-eqz v5, :cond_93

    .line 91
    new-instance p2, Ljava/lang/String;

    invoke-direct {p2, p0, p1, v4}, Ljava/lang/String;-><init>([BII)V

    return-object p2

    .line 93
    :cond_93
    const/16 v4, 0xd

    if-le v2, v4, :cond_a2

    if-ge p3, v1, :cond_a2

    .line 94
    add-int/lit8 v2, p3, 0x1

    invoke-static {p0, p1, v3, v2}, Lapp/patchlab/video/SpoofVideoStreamsHelper;->extractVideoIdFromProto([BIII)Ljava/lang/String;

    move-result-object p1

    .line 95
    if-eqz p1, :cond_a2

    return-object p1

    .line 97
    :cond_a2
    nop

    .line 98
    move p1, v3

    .line 101
    :goto_a4
    goto/16 :goto_8

    .line 89
    :cond_a6
    :goto_a6
    return-object v0

    .line 99
    :cond_a7
    return-object v0

    .line 102
    :cond_a8
    return-object v0

    .line 53
    :cond_a9
    :goto_a9
    return-object v0
.end method

.method public static fetchFromRequest(Ljava/lang/String;Ljava/util/Map;[B)V
    .locals 5
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "(",
            "Ljava/lang/String;",
            "Ljava/util/Map<",
            "Ljava/lang/String;",
            "Ljava/lang/String;",
            ">;[B)V"
        }
    .end annotation

    .line 106
    invoke-static {}, Lapp/patchlab/settings/PatchLabPrefs;->isSpoofStreams()Z

    move-result v0

    if-nez v0, :cond_7

    return-void

    .line 107
    :cond_7
    if-eqz p0, :cond_14

    const-string v0, "/youtubei/v1/"

    invoke-virtual {p0, v0}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    move-result v0

    if-eqz v0, :cond_14

    .line 108
    invoke-static {p1}, Lapp/patchlab/video/SpoofVideoStreamsHelper;->captureHeaders(Ljava/util/Map;)V

    .line 110
    :cond_14
    if-eqz p2, :cond_5c

    invoke-static {p0}, Lapp/patchlab/video/SpoofVideoStreamsHelper;->isTargetEndpoint(Ljava/lang/String;)Z

    move-result p0

    if-nez p0, :cond_1d

    goto :goto_5c

    .line 111
    :cond_1d
    # A player request without an Authorization header is signed out (incognito, signed out, or another
    # account is being set up), so spoofed requests must not keep sending the previous account's token.
    invoke-static {p1}, Lapp/patchlab/video/SpoofVideoStreamsHelper;->clearAuthIfMissing(Ljava/util/Map;)V

    array-length p0, p2

    const/4 p1, 0x0

    invoke-static {p2, p1, p0, p1}, Lapp/patchlab/video/SpoofVideoStreamsHelper;->extractVideoIdFromProto([BIII)Ljava/lang/String;

    move-result-object p0

    .line 112
    if-eqz p0, :cond_5b

    invoke-virtual {p0}, Ljava/lang/String;->isEmpty()Z

    move-result p1

    if-eqz p1, :cond_2c

    goto :goto_5b

    .line 113
    :cond_2c
    invoke-static {}, Lapp/patchlab/video/SpoofVideoStreamsHelper;->trimCache()V

    sget-object p1, Lapp/patchlab/video/SpoofVideoStreamsHelper;->CACHE:Ljava/util/concurrent/ConcurrentHashMap;

    .line 116
    # Reuse only a fetch that is still running. A finished fetch is replaced: its stream URLs can be
    # expired (they last a few hours) or belong to another account, which makes playback fail with 403.
    invoke-virtual {p1, p0}, Ljava/util/concurrent/ConcurrentHashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v3

    check-cast v3, Ljava/util/concurrent/FutureTask;

    if-eqz v3, :cond_new_fetch

    invoke-virtual {v3}, Ljava/util/concurrent/FutureTask;->isDone()Z

    move-result v4

    if-eqz v4, :cond_5a

    .line 117
    :cond_new_fetch
    new-instance p2, Ljava/util/concurrent/FutureTask;

    new-instance v0, Lapp/patchlab/video/FetchStreamsCallable;

    sget-object v1, Lapp/patchlab/video/SpoofVideoStreamsHelper;->lastAuth:Ljava/lang/String;

    sget-object v2, Lapp/patchlab/video/SpoofVideoStreamsHelper;->lastVisitorId:Ljava/lang/String;

    invoke-direct {v0, p0, v1, v2}, Lapp/patchlab/video/FetchStreamsCallable;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V

    invoke-direct {p2, v0}, Ljava/util/concurrent/FutureTask;-><init>(Ljava/util/concurrent/Callable;)V

    .line 118
    if-nez v3, :cond_replace_fetch

    invoke-virtual {p1, p0, p2}, Ljava/util/concurrent/ConcurrentHashMap;->putIfAbsent(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v0

    .line 119
    if-nez v0, :cond_5a

    goto :cond_start_fetch

    :cond_replace_fetch
    # Replacing a finished fetch for the same videoId (e.g. YouTube reloaded after 403/stall):
    # rotate cached visitorIds so we escape any attestation/403 A/B visitor bucket.
    invoke-static {}, Lapp/patchlab/video/FetchStreamsCallable;->resetVisitorIds()V

    invoke-virtual {p1, p0, v3, p2}, Ljava/util/concurrent/ConcurrentHashMap;->replace(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Z

    move-result v0

    if-eqz v0, :cond_5a

    .line 120
    :cond_start_fetch
    invoke-static {p0}, Lapp/patchlab/video/SpoofVideoStreamsHelper;->recordFetch(Ljava/lang/String;)V

    sget-object p0, Lapp/patchlab/video/SpoofVideoStreamsHelper;->EXECUTOR:Ljava/util/concurrent/ExecutorService;

    invoke-interface {p0, p2}, Ljava/util/concurrent/ExecutorService;->execute(Ljava/lang/Runnable;)V

    .line 123
    :cond_5a
    return-void

    .line 112
    :cond_5b
    :goto_5b
    return-void

    .line 110
    :cond_5c
    :goto_5c
    return-void
.end method

.method public static clearCache()V
    .locals 1

    invoke-static {}, Lapp/patchlab/video/FetchStreamsCallable;->resetVisitorIds()V

    sget-object v0, Lapp/patchlab/video/SpoofVideoStreamsHelper;->CACHE:Ljava/util/concurrent/ConcurrentHashMap;

    invoke-virtual {v0}, Ljava/util/concurrent/ConcurrentHashMap;->clear()V

    sget-object v0, Lapp/patchlab/video/SpoofVideoStreamsHelper;->FETCH_TIMES:Ljava/util/concurrent/ConcurrentHashMap;

    invoke-virtual {v0}, Ljava/util/concurrent/ConcurrentHashMap;->clear()V

    sget-object v0, Lapp/patchlab/video/SpoofVideoStreamsHelper;->SPOOFED_VIDEOS:Ljava/util/concurrent/ConcurrentHashMap;

    invoke-virtual {v0}, Ljava/util/concurrent/ConcurrentHashMap;->clear()V

    const/4 v0, 0x0

    sput-boolean v0, Lapp/patchlab/video/SpoofVideoStreamsHelper;->lastSpoofSucceeded:Z

    return-void
.end method

.method public static getCronetEngine()Ljava/lang/Object;
    .locals 1

    .line 198
    sget-object v0, Lapp/patchlab/video/SpoofVideoStreamsHelper;->cronetEngine:Ljava/lang/Object;

    return-object v0
.end method

.method public static getStreamingData(Ljava/lang/String;)[B
    .locals 7

    .line 126
    invoke-static {}, Lapp/patchlab/settings/PatchLabPrefs;->isSpoofStreams()Z

    move-result v0

    const/4 v1, 0x0

    const/4 v2, 0x0

    if-nez v0, :cond_b

    .line 127
    sput-boolean v1, Lapp/patchlab/video/SpoofVideoStreamsHelper;->lastSpoofSucceeded:Z

    .line 128
    return-object v2

    .line 130
    :cond_b
    if-eqz p0, :cond_c6

    invoke-virtual {p0}, Ljava/lang/String;->isEmpty()Z

    move-result v0

    if-eqz v0, :cond_15

    goto/16 :goto_c6

    .line 133
    :cond_15
    sget-object v0, Lapp/patchlab/video/SpoofVideoStreamsHelper;->CACHE:Ljava/util/concurrent/ConcurrentHashMap;

    invoke-virtual {v0, p0}, Ljava/util/concurrent/ConcurrentHashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v3

    check-cast v3, Ljava/util/concurrent/FutureTask;

    # A finished fetch older than the reuse window is dropped, so its expired stream URLs are not used.
    invoke-static {p0, v3}, Lapp/patchlab/video/SpoofVideoStreamsHelper;->dropIfStale(Ljava/lang/String;Ljava/util/concurrent/FutureTask;)Ljava/util/concurrent/FutureTask;

    move-result-object v3

    .line 134
    if-nez v3, :cond_48

    .line 135
    invoke-static {}, Lapp/patchlab/video/SpoofVideoStreamsHelper;->trimCache()V

    .line 138
    :cond_2a
    new-instance v3, Ljava/util/concurrent/FutureTask;

    new-instance v4, Lapp/patchlab/video/FetchStreamsCallable;

    sget-object v5, Lapp/patchlab/video/SpoofVideoStreamsHelper;->lastAuth:Ljava/lang/String;

    sget-object v6, Lapp/patchlab/video/SpoofVideoStreamsHelper;->lastVisitorId:Ljava/lang/String;

    invoke-direct {v4, p0, v5, v6}, Lapp/patchlab/video/FetchStreamsCallable;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V

    invoke-direct {v3, v4}, Ljava/util/concurrent/FutureTask;-><init>(Ljava/util/concurrent/Callable;)V

    .line 139
    invoke-virtual {v0, p0, v3}, Ljava/util/concurrent/ConcurrentHashMap;->putIfAbsent(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v4

    check-cast v4, Ljava/util/concurrent/FutureTask;

    .line 140
    if-nez v4, :cond_47

    .line 141
    invoke-static {p0}, Lapp/patchlab/video/SpoofVideoStreamsHelper;->recordFetch(Ljava/lang/String;)V

    .line 142
    sget-object v4, Lapp/patchlab/video/SpoofVideoStreamsHelper;->EXECUTOR:Ljava/util/concurrent/ExecutorService;

    invoke-interface {v4, v3}, Ljava/util/concurrent/ExecutorService;->execute(Ljava/lang/Runnable;)V

    goto :goto_48

    .line 144
    :cond_47
    move-object v3, v4

    .line 147
    :cond_48
    :goto_48
    invoke-static {}, Landroid/os/Looper;->myLooper()Landroid/os/Looper;

    move-result-object v4

    invoke-static {}, Landroid/os/Looper;->getMainLooper()Landroid/os/Looper;

    move-result-object v5

    if-ne v4, v5, :cond_5b

    invoke-virtual {v3}, Ljava/util/concurrent/FutureTask;->isDone()Z

    move-result v4

    if-nez v4, :cond_5b

    const-wide/16 v4, 0x1388

    goto :goto_5d

    :cond_5b
    const-wide/16 v4, 0x2ee0

    .line 149
    :goto_5d
    :try_start_5d
    sget-object v6, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    invoke-virtual {v3, v4, v5, v6}, Ljava/util/concurrent/FutureTask;->get(JLjava/util/concurrent/TimeUnit;)Ljava/lang/Object;

    move-result-object v6

    check-cast v6, [B

    .line 150
    if-nez v6, :cond_7c

    .line 151
    invoke-virtual {v0, p0, v3}, Ljava/util/concurrent/ConcurrentHashMap;->remove(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 152
    sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    sget-object v3, Lapp/patchlab/video/SpoofVideoStreamsHelper;->SPOOFED_VIDEOS:Ljava/util/concurrent/ConcurrentHashMap;

    invoke-virtual {v3, p0}, Ljava/util/concurrent/ConcurrentHashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v3

    invoke-virtual {v0, v3}, Ljava/lang/Boolean;->equals(Ljava/lang/Object;)Z

    move-result v0

    if-nez v0, :cond_7b

    .line 153
    invoke-static {p0, v1}, Lapp/patchlab/video/SpoofVideoStreamsHelper;->markVideoSpoofed(Ljava/lang/String;Z)V

    .line 155
    :cond_7b
    return-object v2

    .line 157
    :cond_7c
    const/4 v0, 0x1

    invoke-static {p0, v0}, Lapp/patchlab/video/SpoofVideoStreamsHelper;->markVideoSpoofed(Ljava/lang/String;Z)V
    :try_end_80
    .catchall {:try_start_5d .. :try_end_80} :catchall_81

    .line 158
    return-object v6

    .line 159
    :catchall_81
    move-exception v0

    .line 160
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    move-result-object v0

    new-instance v1, Ljava/lang/StringBuilder;

    invoke-direct {v1}, Ljava/lang/StringBuilder;-><init>()V

    const-string v3, "getStreamingData err ("

    invoke-virtual {v1, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    invoke-virtual {v1, v4, v5}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    move-result-object v1

    const-string v3, "ms) for "

    invoke-virtual {v1, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    invoke-virtual {v1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    const-string v3, ": "

    invoke-virtual {v1, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    const-string v1, "PatchLab-Spoof"

    invoke-static {v1, v0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 161
    sget-object v0, Lapp/patchlab/video/SpoofVideoStreamsHelper;->CACHE:Ljava/util/concurrent/ConcurrentHashMap;

    invoke-virtual {v0, p0}, Ljava/util/concurrent/ConcurrentHashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v1

    check-cast v1, Ljava/util/concurrent/FutureTask;

    .line 162
    if-eqz v1, :cond_c5

    invoke-virtual {v1}, Ljava/util/concurrent/FutureTask;->isDone()Z

    move-result v3

    if-eqz v3, :cond_c5

    .line 163
    invoke-virtual {v0, p0, v1}, Ljava/util/concurrent/ConcurrentHashMap;->remove(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 165
    :cond_c5
    return-object v2

    .line 131
    :cond_c6
    :goto_c6
    return-object v2
.end method

.method public static isSabrDisabled()Z
    .locals 1

    .line 184
    invoke-static {}, Lapp/patchlab/settings/PatchLabPrefs;->isSpoofStreams()Z

    move-result v0

    if-nez v0, :cond_8

    .line 185
    const/4 v0, 0x0

    return v0

    .line 187
    :cond_8
    sget-boolean v0, Lapp/patchlab/video/SpoofVideoStreamsHelper;->lastSpoofSucceeded:Z

    return v0
.end method

.method public static isSabrDisabledForVideo(Ljava/lang/String;)Z
    .locals 2

    .line 191
    invoke-static {}, Lapp/patchlab/settings/PatchLabPrefs;->isSpoofStreams()Z

    move-result v0

    if-eqz v0, :cond_1c

    if-eqz p0, :cond_1c

    invoke-virtual {p0}, Ljava/lang/String;->isEmpty()Z

    move-result v0

    if-eqz v0, :cond_f

    goto :goto_1c

    .line 194
    :cond_f
    sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    sget-object v1, Lapp/patchlab/video/SpoofVideoStreamsHelper;->SPOOFED_VIDEOS:Ljava/util/concurrent/ConcurrentHashMap;

    invoke-virtual {v1, p0}, Ljava/util/concurrent/ConcurrentHashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object p0

    invoke-virtual {v0, p0}, Ljava/lang/Boolean;->equals(Ljava/lang/Object;)Z

    move-result p0

    return p0

    .line 192
    :cond_1c
    :goto_1c
    const/4 p0, 0x0

    return p0
.end method

.method public static isTargetEndpoint(Ljava/lang/String;)Z
    .locals 2

    .line 213
    const/4 v0, 0x0

    if-nez p0, :cond_4

    return v0

    .line 214
    :cond_4
    const-string v1, "/youtubei/v1/player"

    invoke-virtual {p0, v1}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    move-result v1

    if-nez v1, :cond_1c

    .line 215
    const-string v1, "/youtubei/v1/get_watch"

    invoke-virtual {p0, v1}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    move-result v1

    if-nez v1, :cond_1c

    .line 216
    const-string v1, "/youtubei/v1/reel/reel_item_watch"

    invoke-virtual {p0, v1}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    move-result p0

    if-eqz p0, :cond_1d

    :cond_1c
    const/4 v0, 0x1

    .line 214
    :cond_1d
    return v0
.end method

.method private static isVideoIdBytes([BII)Z
    .locals 5

    .line 40
    const/4 v0, 0x0

    move v1, v0

    :goto_2
    const/4 v2, 0x1

    if-ge v1, p2, :cond_33

    .line 41
    add-int v3, p1, v1

    aget-byte v3, p0, v3

    and-int/lit16 v3, v3, 0xff

    .line 42
    const/16 v4, 0x41

    if-lt v3, v4, :cond_13

    const/16 v4, 0x5a

    if-le v3, v4, :cond_2d

    :cond_13
    const/16 v4, 0x61

    if-lt v3, v4, :cond_1b

    const/16 v4, 0x7a

    if-le v3, v4, :cond_2d

    :cond_1b
    const/16 v4, 0x30

    if-lt v3, v4, :cond_23

    const/16 v4, 0x39

    if-le v3, v4, :cond_2d

    :cond_23
    const/16 v4, 0x2d

    if-eq v3, v4, :cond_2d

    const/16 v4, 0x5f

    if-ne v3, v4, :cond_2c

    goto :goto_2d

    :cond_2c
    move v2, v0

    .line 47
    :cond_2d
    :goto_2d
    if-nez v2, :cond_30

    return v0

    .line 40
    :cond_30
    add-int/lit8 v1, v1, 0x1

    goto :goto_2

    .line 49
    :cond_33
    return v2
.end method

.method public static markVideoSpoofed(Ljava/lang/String;Z)V
    .locals 3

    .line 170
    if-eqz p0, :cond_49

    invoke-virtual {p0}, Ljava/lang/String;->isEmpty()Z

    move-result v0

    if-eqz v0, :cond_9

    goto :goto_49

    .line 171
    :cond_9
    sget-object v0, Lapp/patchlab/video/SpoofVideoStreamsHelper;->SPOOFED_VIDEOS:Ljava/util/concurrent/ConcurrentHashMap;

    invoke-virtual {v0}, Ljava/util/concurrent/ConcurrentHashMap;->size()I

    move-result v1

    const/16 v2, 0x80

    if-le v1, v2, :cond_16

    .line 172
    invoke-virtual {v0}, Ljava/util/concurrent/ConcurrentHashMap;->clear()V

    .line 174
    :cond_16
    if-eqz p1, :cond_1b

    sget-object v1, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    goto :goto_1d

    :cond_1b
    sget-object v1, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    :goto_1d
    invoke-virtual {v0, p0, v1}, Ljava/util/concurrent/ConcurrentHashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Ljava/lang/Boolean;

    .line 175
    sput-boolean p1, Lapp/patchlab/video/SpoofVideoStreamsHelper;->lastSpoofSucceeded:Z

    if-eqz p1, :cond_48

    .line 177
    sget-object p1, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    invoke-virtual {p1, v0}, Ljava/lang/Boolean;->equals(Ljava/lang/Object;)Z

    move-result p1

    if-nez p1, :cond_48

    .line 178
    new-instance p1, Ljava/lang/StringBuilder;

    invoke-direct {p1}, Ljava/lang/StringBuilder;-><init>()V

    const-string v0, "spoof active for "

    invoke-virtual {p1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p1

    invoke-virtual {p1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p0

    invoke-virtual {p0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p0

    const-string p1, "PatchLab-Spoof"

    invoke-static {p1, p0}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    .line 181
    :cond_48
    return-void

    .line 170
    :cond_49
    :goto_49
    return-void
.end method

.method public static setCronetEngine(Ljava/lang/Object;)V
    .locals 0

    .line 202
    if-eqz p0, :cond_4

    .line 203
    sput-object p0, Lapp/patchlab/video/SpoofVideoStreamsHelper;->cronetEngine:Ljava/lang/Object;

    .line 205
    :cond_4
    return-void
.end method

.method public static shouldBypassUmp(Ljava/lang/String;)Z
    .locals 2

    .line 208
    invoke-static {}, Lapp/patchlab/settings/PatchLabPrefs;->isSpoofStreams()Z

    move-result v0

    const/4 v1, 0x0

    if-eqz v0, :cond_24

    if-nez p0, :cond_a

    goto :goto_24

    .line 209
    :cond_a
    const-string v0, "c=ANDROID_VR"

    invoke-virtual {p0, v0}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    move-result v0

    if-nez v0, :cond_22

    const-string v0, "c=IOS"

    invoke-virtual {p0, v0}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    move-result v0

    if-nez v0, :cond_22

    const-string v0, "c=VISIONOS"

    invoke-virtual {p0, v0}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    move-result v0

    if-nez v0, :cond_22

    const-string v0, "c=ANDROID_CREATOR"

    invoke-virtual {p0, v0}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    move-result p0

    if-eqz p0, :cond_23

    :cond_22
    const/4 v1, 0x1

    :cond_23
    return v1

    .line 208
    :cond_24
    :goto_24
    return v1
.end method

.method public static shouldRemovePostBody(Ljava/lang/String;)Z
    .locals 2

    .line 220
    const/4 v0, 0x0

    if-eqz p0, :cond_2e

    const-string v1, "videoplayback"

    invoke-virtual {p0, v1}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    move-result v1

    if-eqz v1, :cond_2e

    const-string v1, "ump=1"

    invoke-virtual {p0, v1}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    move-result v1

    if-eqz v1, :cond_14

    goto :goto_2e

    .line 221
    :cond_14
    const-string v1, "c=ANDROID_VR"

    invoke-virtual {p0, v1}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    move-result v1

    if-nez v1, :cond_2c

    const-string v1, "c=IOS"

    invoke-virtual {p0, v1}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    move-result v1

    if-nez v1, :cond_2c

    const-string v1, "c=VISIONOS"

    invoke-virtual {p0, v1}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    move-result v1

    if-nez v1, :cond_2c

    const-string v1, "c=ANDROID_CREATOR"

    invoke-virtual {p0, v1}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    move-result v1

    if-eqz v1, :cond_2d

    :cond_2c
    invoke-static {p0}, Lapp/patchlab/youtube/diag/PatchLabDiagnostics;->logVideoPlaybackIfDebug(Ljava/lang/String;)V

    const/4 v0, 0x1

    :cond_2d
    return v0

    .line 220
    :cond_2e
    :goto_2e
    return v0
.end method
""".trimIndent()

/**
 * Generates the pure-JVM-assembled helper DEX implementing `VISIONOS` (`1.06`/`1.03`),
 * `ANDROID_CREATOR`, `ANDROID_VR`, and `IOS` InnerTube `/youtubei/v1/player` stream fetching
 * and per-video SABR state tracking.
 */
internal fun spoofVideoStreamsDex(): InputStream =
    assembleSmaliClassesToDex(FETCH_STREAMS_CALLABLE_SMALI, SPOOF_VIDEO_STREAMS_HELPER_SMALI)
