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
.field private static final ENDPOINT:Ljava/lang/String; = "https://youtubei.googleapis.com/youtubei/v1/player?prettyPrint=false&alt=proto"


# instance fields
.field private final auth:Ljava/lang/String;

.field private final videoId:Ljava/lang/String;

.field private final visitorId:Ljava/lang/String;


# direct methods
.method public constructor <init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V
    .locals 0

    .line 20
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 21
    iput-object p1, p0, Lapp/patchlab/video/FetchStreamsCallable;->videoId:Ljava/lang/String;

    .line 22
    iput-object p2, p0, Lapp/patchlab/video/FetchStreamsCallable;->auth:Ljava/lang/String;

    .line 23
    iput-object p3, p0, Lapp/patchlab/video/FetchStreamsCallable;->visitorId:Ljava/lang/String;

    .line 24
    return-void
.end method

.method private static containsAscii([BLjava/lang/String;)Z
    .locals 7

    .line 27
    invoke-virtual {p1}, Ljava/lang/String;->length()I

    move-result v0

    .line 28
    array-length v1, p0

    sub-int/2addr v1, v0

    .line 29
    const/4 v2, 0x0

    move v3, v2

    :goto_8
    if-gt v3, v1, :cond_23

    .line 30
    move v4, v2

    .line 31
    :goto_b
    if-ge v4, v0, :cond_1c

    add-int v5, v3, v4

    aget-byte v5, p0, v5

    and-int/lit16 v5, v5, 0xff

    invoke-virtual {p1, v4}, Ljava/lang/String;->charAt(I)C

    move-result v6

    if-ne v5, v6, :cond_1c

    .line 32
    add-int/lit8 v4, v4, 0x1

    goto :goto_b

    .line 34
    :cond_1c
    if-ne v4, v0, :cond_20

    const/4 p0, 0x1

    return p0

    .line 29
    :cond_20
    add-int/lit8 v3, v3, 0x1

    goto :goto_8

    .line 36
    :cond_23
    return v2
.end method

.method private static escapeJson(Ljava/lang/String;)Ljava/lang/String;
    .locals 5

    .line 40
    if-nez p0, :cond_5

    const-string p0, ""

    return-object p0

    .line 41
    :cond_5
    new-instance v0, Ljava/lang/StringBuilder;

    invoke-virtual {p0}, Ljava/lang/String;->length()I

    move-result v1

    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(I)V

    .line 42
    const/4 v1, 0x0

    :goto_f
    invoke-virtual {p0}, Ljava/lang/String;->length()I

    move-result v2

    if-ge v1, v2, :cond_2a

    .line 43
    invoke-virtual {p0, v1}, Ljava/lang/String;->charAt(I)C

    move-result v2

    .line 44
    const/16 v3, 0x5c

    if-eq v2, v3, :cond_21

    const/16 v4, 0x22

    if-ne v2, v4, :cond_24

    .line 45
    :cond_21
    invoke-virtual {v0, v3}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 47
    :cond_24
    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 42
    add-int/lit8 v1, v1, 0x1

    goto :goto_f

    .line 49
    :cond_2a
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p0

    return-object p0
.end method

.method private execute(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)[B
    .locals 5

    .line 63
    const-string v0, "PatchLab-Spoof"

    .line 65
    const/4 v1, 0x0

    :try_start_3
    new-instance v2, Ljava/net/URL;

    const-string v3, "https://youtubei.googleapis.com/youtubei/v1/player?prettyPrint=false&alt=proto"

    invoke-direct {v2, v3}, Ljava/net/URL;-><init>(Ljava/lang/String;)V

    invoke-static {v2}, Lapp/patchlab/video/FetchStreamsCallable;->openConn(Ljava/net/URL;)Ljava/net/HttpURLConnection;

    move-result-object v2

    .line 66
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_12e

    :try_start_e
    const-string v3, "POST"

    invoke-virtual {v2, v3}, Ljava/net/HttpURLConnection;->setRequestMethod(Ljava/lang/String;)V

    .line 67
    const/16 v3, 0x9c4

    invoke-virtual {v2, v3}, Ljava/net/HttpURLConnection;->setConnectTimeout(I)V

    .line 68
    const/16 v3, 0xdac

    invoke-virtual {v2, v3}, Ljava/net/HttpURLConnection;->setReadTimeout(I)V

    .line 69
    const/4 v3, 0x1

    invoke-virtual {v2, v3}, Ljava/net/HttpURLConnection;->setDoOutput(Z)V

    .line 70
    const-string v3, "Content-Type"

    const-string v4, "application/json; charset=UTF-8"

    invoke-virtual {v2, v3, v4}, Ljava/net/HttpURLConnection;->setRequestProperty(Ljava/lang/String;Ljava/lang/String;)V

    .line 71
    const-string v3, "User-Agent"

    invoke-virtual {v2, v3, p4}, Ljava/net/HttpURLConnection;->setRequestProperty(Ljava/lang/String;Ljava/lang/String;)V

    .line 72
    const-string p4, "X-Youtube-Client-Name"

    invoke-virtual {v2, p4, p2}, Ljava/net/HttpURLConnection;->setRequestProperty(Ljava/lang/String;Ljava/lang/String;)V

    .line 73
    const-string p2, "X-Youtube-Client-Version"

    invoke-virtual {v2, p2, p3}, Ljava/net/HttpURLConnection;->setRequestProperty(Ljava/lang/String;Ljava/lang/String;)V

    .line 74
    iget-object p2, p0, Lapp/patchlab/video/FetchStreamsCallable;->visitorId:Ljava/lang/String;

    if-eqz p2, :cond_48

    invoke-virtual {p2}, Ljava/lang/String;->isEmpty()Z

    move-result p2

    if-nez p2, :cond_48

    .line 75
    const-string p2, "X-Goog-Visitor-Id"

    iget-object p3, p0, Lapp/patchlab/video/FetchStreamsCallable;->visitorId:Ljava/lang/String;

    invoke-virtual {v2, p2, p3}, Ljava/net/HttpURLConnection;->setRequestProperty(Ljava/lang/String;Ljava/lang/String;)V

    .line 77
    :cond_48
    if-eqz p5, :cond_55

    invoke-virtual {p5}, Ljava/lang/String;->isEmpty()Z

    move-result p2

    if-nez p2, :cond_55

    .line 78
    const-string p2, "Authorization"

    invoke-virtual {v2, p2, p5}, Ljava/net/HttpURLConnection;->setRequestProperty(Ljava/lang/String;Ljava/lang/String;)V

    .line 80
    :cond_55
    const-string p2, "UTF-8"

    invoke-virtual {p6, p2}, Ljava/lang/String;->getBytes(Ljava/lang/String;)[B

    move-result-object p2

    .line 81
    array-length p3, p2

    invoke-virtual {v2, p3}, Ljava/net/HttpURLConnection;->setFixedLengthStreamingMode(I)V

    .line 82
    invoke-virtual {v2}, Ljava/net/HttpURLConnection;->getOutputStream()Ljava/io/OutputStream;

    move-result-object p3

    .line 83
    invoke-virtual {p3, p2}, Ljava/io/OutputStream;->write([B)V

    .line 84
    invoke-virtual {p3}, Ljava/io/OutputStream;->close()V

    .line 86
    invoke-virtual {v2}, Ljava/net/HttpURLConnection;->getResponseCode()I

    move-result p2

    .line 87
    const/16 p3, 0xc8

    if-eq p2, p3, :cond_9e

    .line 88
    iget-object p3, p0, Lapp/patchlab/video/FetchStreamsCallable;->videoId:Ljava/lang/String;

    new-instance p4, Ljava/lang/StringBuilder;

    invoke-direct {p4}, Ljava/lang/StringBuilder;-><init>()V

    invoke-virtual {p4, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p4

    const-string p5, " HTTP "

    invoke-virtual {p4, p5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p4

    invoke-virtual {p4, p2}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    move-result-object p2

    const-string p4, " for "

    invoke-virtual {p2, p4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p2

    invoke-virtual {p2, p3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p2

    invoke-virtual {p2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p2

    invoke-static {v0, p2}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 89
    :try_end_e
    .catchall {:try_start_e .. :try_end_e} :catchall_12c

    nop

    .line 110
    if-eqz v2, :cond_9d

    .line 111
    invoke-virtual {v2}, Ljava/net/HttpURLConnection;->disconnect()V

    .line 89
    :cond_9d
    return-object v1

    .line 91
    :cond_9e
    :try_start_9e
    invoke-virtual {v2}, Ljava/net/HttpURLConnection;->getInputStream()Ljava/io/InputStream;

    move-result-object p2

    .line 92
    new-instance p3, Ljava/io/ByteArrayOutputStream;

    const/16 p4, 0x4000

    invoke-direct {p3, p4}, Ljava/io/ByteArrayOutputStream;-><init>(I)V

    .line 93
    const/16 p4, 0x2000

    new-array p4, p4, [B

    .line 95
    :goto_ad
    invoke-virtual {p2, p4}, Ljava/io/InputStream;->read([B)I

    move-result p5

    const/4 p6, -0x1

    if-eq p5, p6, :cond_b9

    .line 96
    const/4 p6, 0x0

    invoke-virtual {p3, p4, p6, p5}, Ljava/io/ByteArrayOutputStream;->write([BII)V

    goto :goto_ad

    .line 98
    :cond_b9
    invoke-virtual {p2}, Ljava/io/InputStream;->close()V

    .line 99
    invoke-virtual {p3}, Ljava/io/ByteArrayOutputStream;->toByteArray()[B

    move-result-object p2

    .line 100
    const-string p3, "googlevideo.com"

    invoke-static {p2, p3}, Lapp/patchlab/video/FetchStreamsCallable;->containsAscii([BLjava/lang/String;)Z

    move-result p3

    if-nez p3, :cond_fe

    const-string p3, ".m3u8"

    invoke-static {p2, p3}, Lapp/patchlab/video/FetchStreamsCallable;->containsAscii([BLjava/lang/String;)Z

    move-result p3

    if-nez p3, :cond_fe

    .line 101
    array-length p2, p2

    iget-object p3, p0, Lapp/patchlab/video/FetchStreamsCallable;->videoId:Ljava/lang/String;

    new-instance p4, Ljava/lang/StringBuilder;

    invoke-direct {p4}, Ljava/lang/StringBuilder;-><init>()V

    invoke-virtual {p4, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p4

    const-string p5, " no stream URLs ("

    invoke-virtual {p4, p5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p4

    invoke-virtual {p4, p2}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    move-result-object p2

    const-string p4, "B) for "

    invoke-virtual {p2, p4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p2

    invoke-virtual {p2, p3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p2

    invoke-virtual {p2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p2

    invoke-static {v0, p2}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 102
    :try_end_9e
    .catchall {:try_start_9e .. :try_end_9e} :catchall_12c

    nop

    .line 110
    if-eqz v2, :cond_fd

    .line 111
    invoke-virtual {v2}, Ljava/net/HttpURLConnection;->disconnect()V

    .line 102
    :cond_fd
    return-object v1

    .line 104
    :cond_fe
    :try_start_fe
    array-length p3, p2

    iget-object p4, p0, Lapp/patchlab/video/FetchStreamsCallable;->videoId:Ljava/lang/String;

    new-instance p5, Ljava/lang/StringBuilder;

    invoke-direct {p5}, Ljava/lang/StringBuilder;-><init>()V

    invoke-virtual {p5, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p5

    const-string p6, " fetched "

    invoke-virtual {p5, p6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p5

    invoke-virtual {p5, p3}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    move-result-object p3

    const-string p5, " bytes for "

    invoke-virtual {p3, p5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p3

    invoke-virtual {p3, p4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p3

    invoke-virtual {p3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p3

    invoke-static {v0, p3}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    .line 105
    :try_end_fe
    .catchall {:try_start_fe .. :try_end_fe} :catchall_12c

    nop

    .line 110
    if-eqz v2, :cond_12b

    .line 111
    invoke-virtual {v2}, Ljava/net/HttpURLConnection;->disconnect()V

    .line 105
    :cond_12b
    return-object p2

    .line 106
    :catchall_12c
    move-exception p2

    goto :goto_130

    :catchall_12e
    move-exception p2

    move-object v2, v1

    .line 107
    :goto_130
    :try_start_130
    iget-object p3, p0, Lapp/patchlab/video/FetchStreamsCallable;->videoId:Ljava/lang/String;

    invoke-static {p2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    move-result-object p2

    new-instance p4, Ljava/lang/StringBuilder;

    invoke-direct {p4}, Ljava/lang/StringBuilder;-><init>()V

    invoke-virtual {p4, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p1

    const-string p4, " err for "

    invoke-virtual {p1, p4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p1

    invoke-virtual {p1, p3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p1

    const-string p3, ": "

    invoke-virtual {p1, p3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p1

    invoke-virtual {p1, p2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p1

    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p1

    invoke-static {v0, p1}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 108
    :try_end_130
    .catchall {:try_start_130 .. :try_end_130} :catchall_161

    nop

    .line 110
    if-eqz v2, :cond_160

    .line 111
    invoke-virtual {v2}, Ljava/net/HttpURLConnection;->disconnect()V

    .line 108
    :cond_160
    return-object v1

    .line 110
    :catchall_161
    move-exception p1

    if-eqz v2, :cond_167

    .line 111
    invoke-virtual {v2}, Ljava/net/HttpURLConnection;->disconnect()V

    .line 113
    :cond_167
    throw p1
.end method

.method private static openConn(Ljava/net/URL;)Ljava/net/HttpURLConnection;
    .locals 0
    .annotation system Ldalvik/annotation/Throws;
        value = {
            Ljava/io/IOException;
        }
    .end annotation

    .line 53
    invoke-virtual {p0}, Ljava/net/URL;->openConnection()Ljava/net/URLConnection;

    move-result-object p0

    check-cast p0, Ljava/net/HttpURLConnection;

    return-object p0
.end method

.method private requestIos()[B
    .locals 8

    .line 130
    iget-object v0, p0, Lapp/patchlab/video/FetchStreamsCallable;->videoId:Ljava/lang/String;

    invoke-static {v0}, Lapp/patchlab/video/FetchStreamsCallable;->escapeJson(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v0

    .line 131
    new-instance v1, Ljava/lang/StringBuilder;

    invoke-direct {v1}, Ljava/lang/StringBuilder;-><init>()V

    const-string v2, "{\"context\":{\"client\":{\"clientName\":\"IOS\",\"clientVersion\":\"20.10.4\",\"deviceMake\":\"Apple\",\"deviceModel\":\"iPhone16,2\",\"osName\":\"iPhone\",\"osVersion\":\"18.3.2.22D82\"}},\"videoId\":\""

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    const-string v1, "\",\"contentCheckOk\":true,\"racyCheckOk\":true}"

    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v7

    .line 133
    const-string v2, "IOS"

    const-string v3, "5"

    const-string v4, "20.10.4"

    const-string v5, "com.google.ios.youtube/20.10.4 (iPhone16,2; U; CPU iOS 18_3_2 like Mac OS X;)"

    const/4 v6, 0x0

    move-object v1, p0

    invoke-direct/range {v1 .. v7}, Lapp/patchlab/video/FetchStreamsCallable;->execute(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)[B

    move-result-object v0

    return-object v0
.end method

.method private requestVisionOs()[B
    .locals 8

    .line 143
    iget-object v0, p0, Lapp/patchlab/video/FetchStreamsCallable;->videoId:Ljava/lang/String;

    invoke-static {v0}, Lapp/patchlab/video/FetchStreamsCallable;->escapeJson(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v0

    .line 144
    new-instance v1, Ljava/lang/StringBuilder;

    invoke-direct {v1}, Ljava/lang/StringBuilder;-><init>()V

    const-string v2, "{\"context\":{\"client\":{\"clientName\":\"VISIONOS\",\"clientVersion\":\"0.1\",\"deviceMake\":\"Apple\",\"deviceModel\":\"RealityDevice14,1\",\"osName\":\"visionOS\",\"osVersion\":\"1.3.21O771\"}},\"videoId\":\""

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    const-string v1, "\",\"contentCheckOk\":true,\"racyCheckOk\":true}"

    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v7

    .line 146
    const-string v2, "VISIONOS"

    const-string v3, "101"

    const-string v4, "0.1"

    const-string v5, "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/18.0 Safari/605.1.15"

    const/4 v6, 0x0

    move-object v1, p0

    invoke-direct/range {v1 .. v7}, Lapp/patchlab/video/FetchStreamsCallable;->execute(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)[B

    move-result-object v0

    return-object v0
.end method

.method private requestVr(Z)[B
    .locals 8

    .line 117
    iget-object v0, p0, Lapp/patchlab/video/FetchStreamsCallable;->videoId:Ljava/lang/String;

    invoke-static {v0}, Lapp/patchlab/video/FetchStreamsCallable;->escapeJson(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v0

    .line 118
    new-instance v1, Ljava/lang/StringBuilder;

    invoke-direct {v1}, Ljava/lang/StringBuilder;-><init>()V

    const-string v2, "{\"context\":{\"client\":{\"clientName\":\"ANDROID_VR\",\"clientVersion\":\"1.60.19\",\"deviceMake\":\"Oculus\",\"deviceModel\":\"Quest 3\",\"osName\":\"Android\",\"osVersion\":\"12L\",\"androidSdkVersion\":32}},\"videoId\":\""

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    const-string v1, "\",\"contentCheckOk\":true,\"racyCheckOk\":true}"

    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v7

    .line 120
    const-string v2, "ANDROID_VR"

    const-string v3, "28"

    const-string v4, "1.60.19"

    const-string v5, "com.google.android.apps.youtube.vr.oculus/1.60.19 (Linux; U; Android 12L; eureka-user Build/SQ3A.220605.009.A1) gzip"

    .line 125
    if-eqz p1, :cond_2c

    iget-object p1, p0, Lapp/patchlab/video/FetchStreamsCallable;->auth:Ljava/lang/String;

    goto :goto_2d

    :cond_2c
    const/4 p1, 0x0

    :goto_2d
    move-object v6, p1

    .line 120
    move-object v1, p0

    invoke-direct/range {v1 .. v7}, Lapp/patchlab/video/FetchStreamsCallable;->execute(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)[B

    move-result-object p1

    return-object p1
.end method


# virtual methods
.method public bridge synthetic call()Ljava/lang/Object;
    .locals 1
    .annotation system Ldalvik/annotation/Throws;
        value = {
            Ljava/lang/Exception;
        }
    .end annotation

    .line 13
    invoke-virtual {p0}, Lapp/patchlab/video/FetchStreamsCallable;->call()[B

    move-result-object v0

    return-object v0
.end method

.method public call()[B
    .locals 1

    .line 157
    const/4 v0, 0x0

    invoke-direct {p0, v0}, Lapp/patchlab/video/FetchStreamsCallable;->requestVr(Z)[B

    move-result-object v0

    .line 158
    if-eqz v0, :cond_8

    return-object v0

    .line 159
    :cond_8
    iget-object v0, p0, Lapp/patchlab/video/FetchStreamsCallable;->auth:Ljava/lang/String;

    if-eqz v0, :cond_14

    .line 160
    const/4 v0, 0x1

    invoke-direct {p0, v0}, Lapp/patchlab/video/FetchStreamsCallable;->requestVr(Z)[B

    move-result-object v0

    .line 161
    if-eqz v0, :cond_14

    return-object v0

    .line 163
    :cond_14
    invoke-direct {p0}, Lapp/patchlab/video/FetchStreamsCallable;->requestIos()[B

    move-result-object v0

    .line 164
    if-eqz v0, :cond_1b

    return-object v0

    .line 165
    :cond_1b
    invoke-direct {p0}, Lapp/patchlab/video/FetchStreamsCallable;->requestVisionOs()[B

    move-result-object v0

    return-object v0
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

    check-cast v0, Ljava/util/Map${"$"}Entry;

    .line 28
    invoke-interface {v0}, Ljava/util/Map${"$"}Entry;->getKey()Ljava/lang/Object;

    move-result-object v1

    check-cast v1, Ljava/lang/String;

    .line 29
    invoke-interface {v0}, Ljava/util/Map${"$"}Entry;->getValue()Ljava/lang/Object;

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
    .locals 3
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
    sget-object p1, Lapp/patchlab/video/SpoofVideoStreamsHelper;->CACHE:Ljava/util/concurrent/ConcurrentHashMap;

    invoke-virtual {p1}, Ljava/util/concurrent/ConcurrentHashMap;->size()I

    move-result p2

    const/16 v0, 0x20

    if-le p2, v0, :cond_39

    .line 114
    invoke-virtual {p1}, Ljava/util/concurrent/ConcurrentHashMap;->clear()V

    .line 116
    :cond_39
    invoke-virtual {p1, p0}, Ljava/util/concurrent/ConcurrentHashMap;->containsKey(Ljava/lang/Object;)Z

    move-result p2

    if-nez p2, :cond_5a

    .line 117
    new-instance p2, Ljava/util/concurrent/FutureTask;

    new-instance v0, Lapp/patchlab/video/FetchStreamsCallable;

    sget-object v1, Lapp/patchlab/video/SpoofVideoStreamsHelper;->lastAuth:Ljava/lang/String;

    sget-object v2, Lapp/patchlab/video/SpoofVideoStreamsHelper;->lastVisitorId:Ljava/lang/String;

    invoke-direct {v0, p0, v1, v2}, Lapp/patchlab/video/FetchStreamsCallable;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V

    invoke-direct {p2, v0}, Ljava/util/concurrent/FutureTask;-><init>(Ljava/util/concurrent/Callable;)V

    .line 118
    invoke-virtual {p1, p0, p2}, Ljava/util/concurrent/ConcurrentHashMap;->putIfAbsent(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object p0

    check-cast p0, Ljava/util/concurrent/FutureTask;

    .line 119
    if-nez p0, :cond_5a

    .line 120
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

    .line 134
    if-nez v3, :cond_48

    .line 135
    invoke-virtual {v0}, Ljava/util/concurrent/ConcurrentHashMap;->size()I

    move-result v3

    const/16 v4, 0x20

    if-le v3, v4, :cond_2a

    .line 136
    invoke-virtual {v0}, Ljava/util/concurrent/ConcurrentHashMap;->clear()V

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
    nop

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

    .line 158
    :try_end_5d
    .catchall {:try_start_5d .. :try_end_5d} :catchall_81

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
    if-eqz p1, :cond_48

    .line 176
    const/4 p1, 0x1

    sput-boolean p1, Lapp/patchlab/video/SpoofVideoStreamsHelper;->lastSpoofSucceeded:Z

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

    move-result p0

    if-eqz p0, :cond_2d

    :cond_2c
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
 * Generates the pure-JVM-assembled helper DEX implementing `ANDROID_VR` / `IOS` / `VISIONOS`
 * InnerTube `/youtubei/v1/player` stream fetching and per-video SABR state tracking.
 */
internal fun spoofVideoStreamsDex(): InputStream =
    assembleSmaliClassesToDex(FETCH_STREAMS_CALLABLE_SMALI, SPOOF_VIDEO_STREAMS_HELPER_SMALI)
