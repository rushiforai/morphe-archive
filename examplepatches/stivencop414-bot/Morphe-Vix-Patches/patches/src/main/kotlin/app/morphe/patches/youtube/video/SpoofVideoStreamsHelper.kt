package app.morphe.patches.youtube.video

import app.morphe.util.assembleSmaliClassesToDex
import java.io.InputStream

internal const val SPOOF_HELPER_DESCRIPTOR = "Lapp/patchlab/video/SpoofVideoStreamsHelper;"

private val FETCH_STREAMS_CALLABLE_SMALI = """
.class public final Lapp/patchlab/video/FetchStreamsCallable;
.super Ljava/lang/Object;
.implements Ljava/util/concurrent/Callable;

.field private static final ENDPOINT:Ljava/lang/String;
.field private final auth:Ljava/lang/String;
.field private final videoId:Ljava/lang/String;
.field private final visitorId:Ljava/lang/String;

.method public constructor <init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V
    .registers 4
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V
    iput-object v1, v0, Lapp/patchlab/video/FetchStreamsCallable;->videoId:Ljava/lang/String;
    iput-object v2, v0, Lapp/patchlab/video/FetchStreamsCallable;->auth:Ljava/lang/String;
    iput-object v3, v0, Lapp/patchlab/video/FetchStreamsCallable;->visitorId:Ljava/lang/String;
    return-void
.end method

.method private static containsAscii([BLjava/lang/String;)Z
    .registers 9
    invoke-virtual {v8}, Ljava/lang/String;->length()I
    move-result v0
    array-length v1, v7
    sub-int/2addr v1, v0
    const/4 v2, 0
    move v3, v2
    :cond_0008
    if-gt v3, v1, :cond_0023
    move v4, v2
    :cond_000b
    if-ge v4, v0, :cond_001c
    add-int v5, v3, v4
    aget-byte v5, v7, v5
    and-int/lit16 v5, v5, 255
    invoke-virtual {v8, v4}, Ljava/lang/String;->charAt(I)C
    move-result v6
    if-ne v5, v6, :cond_001c
    add-int/lit8 v4, v4, 1
    goto :cond_000b
    :cond_001c
    if-ne v4, v0, :cond_0020
    const/4 v7, 1
    return v7
    :cond_0020
    add-int/lit8 v3, v3, 1
    goto :cond_0008
    :cond_0023
    return v2
.end method

.method private static escapeJson(Ljava/lang/String;)Ljava/lang/String;
    .registers 6
    if-nez v5, :cond_0005
    const-string v5, ""
    return-object v5
    :cond_0005
    new-instance v0, Ljava/lang/StringBuilder;
    invoke-virtual {v5}, Ljava/lang/String;->length()I
    move-result v1
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(I)V
    const/4 v1, 0
    :cond_000f
    invoke-virtual {v5}, Ljava/lang/String;->length()I
    move-result v2
    if-ge v1, v2, :cond_002a
    invoke-virtual {v5, v1}, Ljava/lang/String;->charAt(I)C
    move-result v2
    const/16 v3, 92
    if-eq v2, v3, :cond_0021
    const/16 v4, 34
    if-ne v2, v4, :cond_0024
    :cond_0021
    invoke-virtual {v0, v3}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;
    :cond_0024
    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;
    add-int/lit8 v1, v1, 1
    goto :cond_000f
    :cond_002a
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;
    move-result-object v5
    return-object v5
.end method

.method private execute(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)[B
    .registers 12
    const-string v0, "PatchLab-Spoof"
    const/4 v1, 0
    :try_start_0
    new-instance v2, Ljava/net/URL;
    const-string v3, "https://youtubei.googleapis.com/youtubei/v1/player?prettyPrint=false&alt=proto"
    invoke-direct {v2, v3}, Ljava/net/URL;-><init>(Ljava/lang/String;)V
    invoke-virtual {v2}, Ljava/net/URL;->openConnection()Ljava/net/URLConnection;
    move-result-object v2
    check-cast v2, Ljava/net/HttpURLConnection;
    :try_end_0
    :try_start_1
    .catchall {:try_start_0 .. :try_end_0} :catch_0131
    const-string v3, "POST"
    invoke-virtual {v2, v3}, Ljava/net/HttpURLConnection;->setRequestMethod(Ljava/lang/String;)V
    const/16 v3, 5000
    invoke-virtual {v2, v3}, Ljava/net/HttpURLConnection;->setConnectTimeout(I)V
    const/16 v3, 7000
    invoke-virtual {v2, v3}, Ljava/net/HttpURLConnection;->setReadTimeout(I)V
    const/4 v3, 1
    invoke-virtual {v2, v3}, Ljava/net/HttpURLConnection;->setDoOutput(Z)V
    const-string v3, "Content-Type"
    const-string v4, "application/json; charset=UTF-8"
    invoke-virtual {v2, v3, v4}, Ljava/net/HttpURLConnection;->setRequestProperty(Ljava/lang/String;Ljava/lang/String;)V
    const-string v3, "User-Agent"
    invoke-virtual {v2, v3, v9}, Ljava/net/HttpURLConnection;->setRequestProperty(Ljava/lang/String;Ljava/lang/String;)V
    const-string v9, "X-Youtube-Client-Name"
    invoke-virtual {v2, v9, v7}, Ljava/net/HttpURLConnection;->setRequestProperty(Ljava/lang/String;Ljava/lang/String;)V
    const-string v7, "X-Youtube-Client-Version"
    invoke-virtual {v2, v7, v8}, Ljava/net/HttpURLConnection;->setRequestProperty(Ljava/lang/String;Ljava/lang/String;)V
    iget-object v7, v5, Lapp/patchlab/video/FetchStreamsCallable;->visitorId:Ljava/lang/String;
    if-eqz v7, :cond_004a
    invoke-virtual {v7}, Ljava/lang/String;->isEmpty()Z
    move-result v7
    if-nez v7, :cond_004a
    const-string v7, "X-Goog-Visitor-Id"
    iget-object v8, v5, Lapp/patchlab/video/FetchStreamsCallable;->visitorId:Ljava/lang/String;
    invoke-virtual {v2, v7, v8}, Ljava/net/HttpURLConnection;->setRequestProperty(Ljava/lang/String;Ljava/lang/String;)V
    :cond_004a
    if-eqz v10, :cond_0057
    invoke-virtual {v10}, Ljava/lang/String;->isEmpty()Z
    move-result v7
    if-nez v7, :cond_0057
    const-string v7, "Authorization"
    invoke-virtual {v2, v7, v10}, Ljava/net/HttpURLConnection;->setRequestProperty(Ljava/lang/String;Ljava/lang/String;)V
    :cond_0057
    const-string v7, "UTF-8"
    invoke-virtual {v11, v7}, Ljava/lang/String;->getBytes(Ljava/lang/String;)[B
    move-result-object v7
    array-length v8, v7
    invoke-virtual {v2, v8}, Ljava/net/HttpURLConnection;->setFixedLengthStreamingMode(I)V
    invoke-virtual {v2}, Ljava/net/HttpURLConnection;->getOutputStream()Ljava/io/OutputStream;
    move-result-object v8
    invoke-virtual {v8, v7}, Ljava/io/OutputStream;->write([B)V
    invoke-virtual {v8}, Ljava/io/OutputStream;->close()V
    invoke-virtual {v2}, Ljava/net/HttpURLConnection;->getResponseCode()I
    move-result v7
    const/16 v8, 200
    if-eq v7, v8, :cond_00a0
    iget-object v8, v5, Lapp/patchlab/video/FetchStreamsCallable;->videoId:Ljava/lang/String;
    new-instance v9, Ljava/lang/StringBuilder;
    invoke-direct {v9}, Ljava/lang/StringBuilder;-><init>()V
    invoke-virtual {v9, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    move-result-object v9
    const-string v10, " HTTP "
    invoke-virtual {v9, v10}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    move-result-object v9
    invoke-virtual {v9, v7}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;
    move-result-object v7
    const-string v9, " for "
    invoke-virtual {v7, v9}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    move-result-object v7
    invoke-virtual {v7, v8}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    move-result-object v7
    invoke-virtual {v7}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;
    move-result-object v7
    invoke-static {v0, v7}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catch_012f
    nop
    if-eqz v2, :cond_009f
    invoke-virtual {v2}, Ljava/net/HttpURLConnection;->disconnect()V
    :cond_009f
    return-object v1
    :try_start_2
    :cond_00a0
    invoke-virtual {v2}, Ljava/net/HttpURLConnection;->getInputStream()Ljava/io/InputStream;
    move-result-object v7
    new-instance v8, Ljava/io/ByteArrayOutputStream;
    const/16 v9, 16384
    invoke-direct {v8, v9}, Ljava/io/ByteArrayOutputStream;-><init>(I)V
    const/16 v9, 8192
    new-array v9, v9, [B
    :cond_00af
    invoke-virtual {v7, v9}, Ljava/io/InputStream;->read([B)I
    move-result v10
    const/4 v11, -1
    if-eq v10, v11, :cond_00bb
    const/4 v11, 0
    invoke-virtual {v8, v9, v11, v10}, Ljava/io/ByteArrayOutputStream;->write([BII)V
    goto :cond_00af
    :cond_00bb
    invoke-virtual {v7}, Ljava/io/InputStream;->close()V
    invoke-virtual {v8}, Ljava/io/ByteArrayOutputStream;->toByteArray()[B
    move-result-object v7
    const-string v8, "googlevideo.com"
    invoke-static {v7, v8}, Lapp/patchlab/video/FetchStreamsCallable;->containsAscii([BLjava/lang/String;)Z
    move-result v8
    if-nez v8, :cond_0101
    const-string v8, ".m3u8"
    invoke-static {v7, v8}, Lapp/patchlab/video/FetchStreamsCallable;->containsAscii([BLjava/lang/String;)Z
    move-result v8
    if-eqz v8, :cond_00d3
    goto :cond_0101
    :cond_00d3
    array-length v7, v7
    iget-object v8, v5, Lapp/patchlab/video/FetchStreamsCallable;->videoId:Ljava/lang/String;
    new-instance v9, Ljava/lang/StringBuilder;
    invoke-direct {v9}, Ljava/lang/StringBuilder;-><init>()V
    invoke-virtual {v9, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    move-result-object v9
    const-string v10, " no stream URLs ("
    invoke-virtual {v9, v10}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    move-result-object v9
    invoke-virtual {v9, v7}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;
    move-result-object v7
    const-string v9, "B) for "
    invoke-virtual {v7, v9}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    move-result-object v7
    invoke-virtual {v7, v8}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    move-result-object v7
    invoke-virtual {v7}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;
    move-result-object v7
    invoke-static {v0, v7}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catch_012f
    nop
    if-eqz v2, :cond_0100
    invoke-virtual {v2}, Ljava/net/HttpURLConnection;->disconnect()V
    :cond_0100
    return-object v1
    :try_start_3
    :cond_0101
    array-length v8, v7
    iget-object v9, v5, Lapp/patchlab/video/FetchStreamsCallable;->videoId:Ljava/lang/String;
    new-instance v10, Ljava/lang/StringBuilder;
    invoke-direct {v10}, Ljava/lang/StringBuilder;-><init>()V
    invoke-virtual {v10, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    move-result-object v10
    const-string v11, " fetched "
    invoke-virtual {v10, v11}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    move-result-object v10
    invoke-virtual {v10, v8}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;
    move-result-object v8
    const-string v10, " bytes for "
    invoke-virtual {v8, v10}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    move-result-object v8
    invoke-virtual {v8, v9}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    move-result-object v8
    invoke-virtual {v8}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;
    move-result-object v8
    invoke-static {v0, v8}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catch_012f
    nop
    if-eqz v2, :cond_012e
    invoke-virtual {v2}, Ljava/net/HttpURLConnection;->disconnect()V
    :cond_012e
    return-object v7
    :catch_012f
    move-exception v7
    goto :cond_0133
    :catch_0131
    move-exception v7
    move-object v2, v1
    :cond_0133
    iget-object v8, v5, Lapp/patchlab/video/FetchStreamsCallable;->videoId:Ljava/lang/String;
    invoke-static {v7}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;
    move-result-object v7
    new-instance v9, Ljava/lang/StringBuilder;
    invoke-direct {v9}, Ljava/lang/StringBuilder;-><init>()V
    invoke-virtual {v9, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    move-result-object v6
    const-string v9, " err for "
    invoke-virtual {v6, v9}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    move-result-object v6
    invoke-virtual {v6, v8}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    move-result-object v6
    const-string v8, ": "
    invoke-virtual {v6, v8}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    move-result-object v6
    invoke-virtual {v6, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    move-result-object v6
    invoke-virtual {v6}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;
    move-result-object v6
    invoke-static {v0, v6}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I
    nop
    if-eqz v2, :cond_0163
    invoke-virtual {v2}, Ljava/net/HttpURLConnection;->disconnect()V
    :cond_0163
    return-object v1
    move-exception v6
    if-eqz v2, :cond_016a
    invoke-virtual {v2}, Ljava/net/HttpURLConnection;->disconnect()V
    :cond_016a
    throw v6
.end method

.method private requestVisionOs()[B
    .registers 9
    iget-object v0, v8, Lapp/patchlab/video/FetchStreamsCallable;->videoId:Ljava/lang/String;
    invoke-static {v0}, Lapp/patchlab/video/FetchStreamsCallable;->escapeJson(Ljava/lang/String;)Ljava/lang/String;
    move-result-object v0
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
    const-string v2, "VISIONOS"
    const-string v3, "101"
    const-string v4, "0.1"
    const-string v5, "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/18.0 Safari/605.1.15"
    const/4 v6, 0
    move-object v1, v8
    invoke-direct/range {v1 .. v7}, Lapp/patchlab/video/FetchStreamsCallable;->execute(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)[B
    move-result-object v0
    return-object v0
.end method

.method private requestVr(Z)[B
    .registers 10
    iget-object v0, v8, Lapp/patchlab/video/FetchStreamsCallable;->videoId:Ljava/lang/String;
    invoke-static {v0}, Lapp/patchlab/video/FetchStreamsCallable;->escapeJson(Ljava/lang/String;)Ljava/lang/String;
    move-result-object v0
    new-instance v1, Ljava/lang/StringBuilder;
    invoke-direct {v1}, Ljava/lang/StringBuilder;-><init>()V
    const-string v2, "{\"context\":{\"client\":{\"clientName\":\"ANDROID_VR\",\"clientVersion\":\"1.64.34\",\"deviceMake\":\"Oculus\",\"deviceModel\":\"Quest 2\",\"osName\":\"Android\",\"osVersion\":\"12L\",\"androidSdkVersion\":32}},\"videoId\":\""
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    move-result-object v1
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    move-result-object v0
    const-string v1, "\",\"contentCheckOk\":true,\"racyCheckOk\":true}"
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    move-result-object v0
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;
    move-result-object v7
    const-string v2, "ANDROID_VR"
    const-string v3, "28"
    const-string v4, "1.64.34"
    const-string v5, "com.google.android.apps.youtube.vr.oculus/1.64.34 (Linux; U; Android 12L; hollywood-user Build/SQ3A.220605.009.A1) gzip"
    if-eqz v9, :cond_002c
    iget-object v9, v8, Lapp/patchlab/video/FetchStreamsCallable;->auth:Ljava/lang/String;
    goto :cond_002d
    :cond_002c
    const/4 v9, 0
    :cond_002d
    move-object v6, v9
    move-object v1, v8
    invoke-direct/range {v1 .. v7}, Lapp/patchlab/video/FetchStreamsCallable;->execute(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)[B
    move-result-object v9
    return-object v9
.end method

.method public bridge synthetic call()Ljava/lang/Object;
    .registers 2
    invoke-virtual {v1}, Lapp/patchlab/video/FetchStreamsCallable;->call()[B
    move-result-object v0
    return-object v0
.end method

.method public call()[B
    .registers 3
    iget-object v0, v2, Lapp/patchlab/video/FetchStreamsCallable;->auth:Ljava/lang/String;
    const/4 v1, 0
    if-eqz v0, :cond_0007
    const/4 v0, 1
    goto :cond_0008
    :cond_0007
    move v0, v1
    :cond_0008
    invoke-direct {v2, v0}, Lapp/patchlab/video/FetchStreamsCallable;->requestVr(Z)[B
    move-result-object v0
    if-eqz v0, :cond_000f
    return-object v0
    :cond_000f
    iget-object v0, v2, Lapp/patchlab/video/FetchStreamsCallable;->auth:Ljava/lang/String;
    if-eqz v0, :cond_001a
    invoke-direct {v2, v1}, Lapp/patchlab/video/FetchStreamsCallable;->requestVr(Z)[B
    move-result-object v0
    if-eqz v0, :cond_001a
    return-object v0
    :cond_001a
    invoke-direct {v2}, Lapp/patchlab/video/FetchStreamsCallable;->requestVisionOs()[B
    move-result-object v0
    return-object v0
.end method
"""

private val SPOOF_VIDEO_STREAMS_HELPER_SMALI = """
.class public final Lapp/patchlab/video/SpoofVideoStreamsHelper;
.super Ljava/lang/Object;

.field private static final CACHE:Ljava/util/concurrent/ConcurrentHashMap;
.field private static final EXECUTOR:Ljava/util/concurrent/ExecutorService;
.field private static volatile lastAuth:Ljava/lang/String;
.field private static volatile lastSpoofSucceeded:Z
.field private static volatile lastVisitorId:Ljava/lang/String;

.method static constructor <clinit>()V
    .registers 1
    invoke-static {}, Ljava/util/concurrent/Executors;->newCachedThreadPool()Ljava/util/concurrent/ExecutorService;
    move-result-object v0
    sput-object v0, Lapp/patchlab/video/SpoofVideoStreamsHelper;->EXECUTOR:Ljava/util/concurrent/ExecutorService;
    new-instance v0, Ljava/util/concurrent/ConcurrentHashMap;
    invoke-direct {v0}, Ljava/util/concurrent/ConcurrentHashMap;-><init>()V
    sput-object v0, Lapp/patchlab/video/SpoofVideoStreamsHelper;->CACHE:Ljava/util/concurrent/ConcurrentHashMap;
    const/4 v0, 1
    sput-boolean v0, Lapp/patchlab/video/SpoofVideoStreamsHelper;->lastSpoofSucceeded:Z
    return-void
.end method

.method public constructor <init>()V
    .registers 1
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V
    return-void
.end method

.method public static captureHeaders(Ljava/util/Map;)V
    .registers 4
    if-eqz v3, :cond_004b
    invoke-interface {v3}, Ljava/util/Map;->isEmpty()Z
    move-result v0
    if-eqz v0, :cond_0009
    goto :cond_004b
    :cond_0009
    invoke-interface {v3}, Ljava/util/Map;->entrySet()Ljava/util/Set;
    move-result-object v3
    invoke-interface {v3}, Ljava/util/Set;->iterator()Ljava/util/Iterator;
    move-result-object v3
    :cond_0011
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z
    move-result v0
    if-eqz v0, :cond_004a
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;
    move-result-object v0
    check-cast v0, Ljava/util/Map${"$"}Entry;
    invoke-interface {v0}, Ljava/util/Map${"$"}Entry;->getKey()Ljava/lang/Object;
    move-result-object v1
    check-cast v1, Ljava/lang/String;
    invoke-interface {v0}, Ljava/util/Map${"$"}Entry;->getValue()Ljava/lang/Object;
    move-result-object v0
    check-cast v0, Ljava/lang/String;
    if-eqz v1, :cond_0011
    if-eqz v0, :cond_0011
    invoke-virtual {v0}, Ljava/lang/String;->isEmpty()Z
    move-result v2
    if-eqz v2, :cond_0034
    goto :cond_0011
    :cond_0034
    const-string v2, "Authorization"
    invoke-virtual {v2, v1}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z
    move-result v2
    if-eqz v2, :cond_003f
    sput-object v0, Lapp/patchlab/video/SpoofVideoStreamsHelper;->lastAuth:Ljava/lang/String;
    goto :cond_0049
    :cond_003f
    const-string v2, "X-Goog-Visitor-Id"
    invoke-virtual {v2, v1}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z
    move-result v1
    if-eqz v1, :cond_0049
    sput-object v0, Lapp/patchlab/video/SpoofVideoStreamsHelper;->lastVisitorId:Ljava/lang/String;
    :cond_0049
    goto :cond_0011
    :cond_004a
    return-void
    :cond_004b
    return-void
.end method

.method private static extractVideoIdFromProto([BIII)Ljava/lang/String;
    .registers 13
    const/4 v0, 0
    if-eqz v9, :cond_009e
    const/4 v1, 2
    if-le v12, v1, :cond_0008
    goto/16 :cond_009e
    :cond_0008
    nop
    :cond_0009
    if-ge v10, v11, :cond_009d
    nop
    const/4 v2, 0
    const-wide/16 v3, 0
    move v5, v2
    :cond_0010
    if-ge v10, v11, :cond_002c
    add-int/lit8 v6, v10, 1
    aget-byte v10, v9, v10
    and-int/lit16 v10, v10, 255
    and-int/lit8 v7, v10, 127
    int-to-long v7, v7
    shl-long/2addr v7, v5
    or-long/2addr v3, v7
    and-int/lit16 v10, v10, 128
    if-nez v10, :cond_0023
    move v10, v6
    goto :cond_002c
    :cond_0023
    add-int/lit8 v5, v5, 7
    const/16 v10, 35
    if-le v5, v10, :cond_002a
    return-object v0
    :cond_002a
    move v10, v6
    goto :cond_0010
    :cond_002c
    const/4 v5, 3
    ushr-long v5, v3, v5
    long-to-int v5, v5
    const-wide/16 v6, 7
    and-long/2addr v3, v6
    long-to-int v3, v3
    if-nez v3, :cond_0044
    :cond_0036
    if-ge v10, v11, :cond_0099
    add-int/lit8 v2, v10, 1
    aget-byte v10, v9, v10
    and-int/lit16 v10, v10, 128
    if-eqz v10, :cond_0042
    move v10, v2
    goto :cond_0036
    :cond_0042
    move v10, v2
    goto :cond_0099
    :cond_0044
    const/4 v4, 1
    if-ne v3, v4, :cond_004a
    add-int/lit8 v10, v10, 8
    goto :cond_0099
    :cond_004a
    const/4 v4, 5
    if-ne v3, v4, :cond_0050
    add-int/lit8 v10, v10, 4
    goto :cond_0099
    :cond_0050
    if-ne v3, v1, :cond_009c
    nop
    move v3, v2
    :cond_0054
    if-ge v10, v11, :cond_006f
    add-int/lit8 v4, v10, 1
    aget-byte v10, v9, v10
    and-int/lit16 v10, v10, 255
    and-int/lit8 v6, v10, 127
    shl-int/2addr v6, v3
    or-int/2addr v2, v6
    and-int/lit16 v10, v10, 128
    if-nez v10, :cond_0066
    move v10, v4
    goto :cond_006f
    :cond_0066
    add-int/lit8 v3, v3, 7
    const/16 v10, 28
    if-le v3, v10, :cond_006d
    return-object v0
    :cond_006d
    move v10, v4
    goto :cond_0054
    :cond_006f
    if-ltz v2, :cond_009b
    add-int v3, v10, v2
    if-le v3, v11, :cond_0076
    goto :cond_009b
    :cond_0076
    if-ne v5, v1, :cond_0088
    const/16 v4, 11
    if-ne v2, v4, :cond_0088
    invoke-static {v9, v10, v4}, Lapp/patchlab/video/SpoofVideoStreamsHelper;->isVideoIdBytes([BII)Z
    move-result v5
    if-eqz v5, :cond_0088
    new-instance v11, Ljava/lang/String;
    invoke-direct {v11, v9, v10, v4}, Ljava/lang/String;-><init>([BII)V
    return-object v11
    :cond_0088
    const/16 v4, 13
    if-le v2, v4, :cond_0097
    if-ge v12, v1, :cond_0097
    add-int/lit8 v2, v12, 1
    invoke-static {v9, v10, v3, v2}, Lapp/patchlab/video/SpoofVideoStreamsHelper;->extractVideoIdFromProto([BIII)Ljava/lang/String;
    move-result-object v10
    if-eqz v10, :cond_0097
    return-object v10
    :cond_0097
    nop
    move v10, v3
    :cond_0099
    goto/16 :cond_0009
    :cond_009b
    return-object v0
    :cond_009c
    return-object v0
    :cond_009d
    return-object v0
    :cond_009e
    return-object v0
.end method

.method public static fetchFromRequest(Ljava/lang/String;Ljava/util/Map;[B)V
    .registers 6
    if-eqz v3, :cond_000d
    const-string v0, "/youtubei/v1/"
    invoke-virtual {v3, v0}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
    move-result v0
    if-eqz v0, :cond_000d
    invoke-static {v4}, Lapp/patchlab/video/SpoofVideoStreamsHelper;->captureHeaders(Ljava/util/Map;)V
    :cond_000d
    if-eqz v5, :cond_0055
    invoke-static {v3}, Lapp/patchlab/video/SpoofVideoStreamsHelper;->isTargetEndpoint(Ljava/lang/String;)Z
    move-result v3
    if-nez v3, :cond_0016
    goto :cond_0055
    :cond_0016
    array-length v3, v5
    const/4 v4, 0
    invoke-static {v5, v4, v3, v4}, Lapp/patchlab/video/SpoofVideoStreamsHelper;->extractVideoIdFromProto([BIII)Ljava/lang/String;
    move-result-object v3
    if-eqz v3, :cond_0054
    invoke-virtual {v3}, Ljava/lang/String;->isEmpty()Z
    move-result v4
    if-eqz v4, :cond_0025
    goto :cond_0054
    :cond_0025
    sget-object v4, Lapp/patchlab/video/SpoofVideoStreamsHelper;->CACHE:Ljava/util/concurrent/ConcurrentHashMap;
    invoke-virtual {v4}, Ljava/util/concurrent/ConcurrentHashMap;->size()I
    move-result v5
    const/16 v0, 32
    if-le v5, v0, :cond_0032
    invoke-virtual {v4}, Ljava/util/concurrent/ConcurrentHashMap;->clear()V
    :cond_0032
    invoke-virtual {v4, v3}, Ljava/util/concurrent/ConcurrentHashMap;->containsKey(Ljava/lang/Object;)Z
    move-result v5
    if-nez v5, :cond_0053
    new-instance v5, Ljava/util/concurrent/FutureTask;
    new-instance v0, Lapp/patchlab/video/FetchStreamsCallable;
    sget-object v1, Lapp/patchlab/video/SpoofVideoStreamsHelper;->lastAuth:Ljava/lang/String;
    sget-object v2, Lapp/patchlab/video/SpoofVideoStreamsHelper;->lastVisitorId:Ljava/lang/String;
    invoke-direct {v0, v3, v1, v2}, Lapp/patchlab/video/FetchStreamsCallable;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V
    invoke-direct {v5, v0}, Ljava/util/concurrent/FutureTask;-><init>(Ljava/util/concurrent/Callable;)V
    invoke-virtual {v4, v3, v5}, Ljava/util/concurrent/ConcurrentHashMap;->putIfAbsent(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    move-result-object v3
    check-cast v3, Ljava/util/concurrent/FutureTask;
    if-nez v3, :cond_0053
    sget-object v3, Lapp/patchlab/video/SpoofVideoStreamsHelper;->EXECUTOR:Ljava/util/concurrent/ExecutorService;
    invoke-interface {v3, v5}, Ljava/util/concurrent/ExecutorService;->execute(Ljava/lang/Runnable;)V
    :cond_0053
    return-void
    :cond_0054
    return-void
    :cond_0055
    return-void
.end method

.method public static getStreamingData(Ljava/lang/String;)[B
    .registers 8
    const/4 v0, 0
    if-eqz v7, :cond_0079
    invoke-virtual {v7}, Ljava/lang/String;->isEmpty()Z
    move-result v1
    if-eqz v1, :cond_000a
    goto :cond_0079
    :cond_000a
    const/4 v1, 0
    sget-object v2, Lapp/patchlab/video/SpoofVideoStreamsHelper;->CACHE:Ljava/util/concurrent/ConcurrentHashMap;
    invoke-virtual {v2, v7}, Ljava/util/concurrent/ConcurrentHashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;
    move-result-object v3
    check-cast v3, Ljava/util/concurrent/FutureTask;
    if-nez v3, :cond_003e
    invoke-virtual {v2}, Ljava/util/concurrent/ConcurrentHashMap;->size()I
    move-result v3
    const/16 v4, 32
    if-le v3, v4, :cond_0020
    invoke-virtual {v2}, Ljava/util/concurrent/ConcurrentHashMap;->clear()V
    :cond_0020
    new-instance v3, Ljava/util/concurrent/FutureTask;
    new-instance v4, Lapp/patchlab/video/FetchStreamsCallable;
    sget-object v5, Lapp/patchlab/video/SpoofVideoStreamsHelper;->lastAuth:Ljava/lang/String;
    sget-object v6, Lapp/patchlab/video/SpoofVideoStreamsHelper;->lastVisitorId:Ljava/lang/String;
    invoke-direct {v4, v7, v5, v6}, Lapp/patchlab/video/FetchStreamsCallable;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V
    invoke-direct {v3, v4}, Ljava/util/concurrent/FutureTask;-><init>(Ljava/util/concurrent/Callable;)V
    invoke-virtual {v2, v7, v3}, Ljava/util/concurrent/ConcurrentHashMap;->putIfAbsent(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    move-result-object v4
    check-cast v4, Ljava/util/concurrent/FutureTask;
    if-nez v4, :cond_003d
    nop
    sget-object v4, Lapp/patchlab/video/SpoofVideoStreamsHelper;->EXECUTOR:Ljava/util/concurrent/ExecutorService;
    invoke-interface {v4, v3}, Ljava/util/concurrent/ExecutorService;->execute(Ljava/lang/Runnable;)V
    goto :cond_003e
    :cond_003d
    move-object v3, v4
    :cond_003e
    invoke-virtual {v3}, Ljava/util/concurrent/FutureTask;->isDone()Z
    move-result v4
    if-nez v4, :cond_wait_ready
    invoke-static {}, Landroid/os/Looper;->myLooper()Landroid/os/Looper;
    move-result-object v4
    invoke-static {}, Landroid/os/Looper;->getMainLooper()Landroid/os/Looper;
    move-result-object v5
    if-ne v4, v5, :cond_wait_ready
    const-wide/16 v5, 2200
    goto :cond_do_wait
    :cond_wait_ready
    const-wide/16 v5, 8000
    :cond_do_wait
    sget-object v4, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;
    invoke-virtual {v3, v5, v6, v4}, Ljava/util/concurrent/FutureTask;->get(JLjava/util/concurrent/TimeUnit;)Ljava/lang/Object;
    move-result-object v4
    check-cast v4, [B
    if-nez v4, :cond_0050
    invoke-virtual {v2, v7, v3}, Ljava/util/concurrent/ConcurrentHashMap;->remove(Ljava/lang/Object;Ljava/lang/Object;)Z
    sput-boolean v1, Lapp/patchlab/video/SpoofVideoStreamsHelper;->lastSpoofSucceeded:Z
    return-object v0
    :cond_0050
    const/4 v2, 1
    sput-boolean v2, Lapp/patchlab/video/SpoofVideoStreamsHelper;->lastSpoofSucceeded:Z
    return-object v4
    move-exception v2
    invoke-static {v2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;
    move-result-object v2
    new-instance v3, Ljava/lang/StringBuilder;
    invoke-direct {v3}, Ljava/lang/StringBuilder;-><init>()V
    const-string v4, "getStreamingData err: "
    invoke-virtual {v3, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    move-result-object v3
    invoke-virtual {v3, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    move-result-object v2
    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;
    move-result-object v2
    const-string v3, "PatchLab-Spoof"
    invoke-static {v3, v2}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I
    sget-object v2, Lapp/patchlab/video/SpoofVideoStreamsHelper;->CACHE:Ljava/util/concurrent/ConcurrentHashMap;
    invoke-virtual {v2, v7}, Ljava/util/concurrent/ConcurrentHashMap;->remove(Ljava/lang/Object;)Ljava/lang/Object;
    sput-boolean v1, Lapp/patchlab/video/SpoofVideoStreamsHelper;->lastSpoofSucceeded:Z
    return-object v0
    :cond_0079
    return-object v0
.end method

.method public static isSabrDisabled()Z
    .registers 1
    sget-boolean v0, Lapp/patchlab/video/SpoofVideoStreamsHelper;->lastSpoofSucceeded:Z
    return v0
.end method

.method public static isTargetEndpoint(Ljava/lang/String;)Z
    .registers 3
    const/4 v0, 0
    if-nez v2, :cond_0004
    return v0
    :cond_0004
    const-string v1, "/youtubei/v1/player"
    invoke-virtual {v2, v1}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
    move-result v1
    if-nez v1, :cond_001c
    const-string v1, "/youtubei/v1/get_watch"
    invoke-virtual {v2, v1}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
    move-result v1
    if-nez v1, :cond_001c
    const-string v1, "/youtubei/v1/reel/reel_item_watch"
    invoke-virtual {v2, v1}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
    move-result v2
    if-eqz v2, :cond_001d
    :cond_001c
    const/4 v0, 1
    :cond_001d
    return v0
.end method

.method private static isVideoIdBytes([BII)Z
    .registers 8
    const/4 v0, 0
    move v1, v0
    :cond_0002
    const/4 v2, 1
    if-ge v1, v7, :cond_0033
    add-int v3, v6, v1
    aget-byte v3, v5, v3
    and-int/lit16 v3, v3, 255
    const/16 v4, 65
    if-lt v3, v4, :cond_0013
    const/16 v4, 90
    if-le v3, v4, :cond_002d
    :cond_0013
    const/16 v4, 97
    if-lt v3, v4, :cond_001b
    const/16 v4, 122
    if-le v3, v4, :cond_002d
    :cond_001b
    const/16 v4, 48
    if-lt v3, v4, :cond_0023
    const/16 v4, 57
    if-le v3, v4, :cond_002d
    :cond_0023
    const/16 v4, 45
    if-eq v3, v4, :cond_002d
    const/16 v4, 95
    if-ne v3, v4, :cond_002c
    goto :cond_002d
    :cond_002c
    move v2, v0
    :cond_002d
    if-nez v2, :cond_0030
    return v0
    :cond_0030
    add-int/lit8 v1, v1, 1
    goto :cond_0002
    :cond_0033
    return v2
.end method

.method public static shouldRemovePostBody(Ljava/lang/String;)Z
    .registers 2
    if-eqz v1, :cond_0014
    const-string v0, "videoplayback"
    invoke-virtual {v1, v0}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
    move-result v0
    if-eqz v0, :cond_0014
    const-string v0, "ump=1"
    invoke-virtual {v1, v0}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
    move-result v1
    if-nez v1, :cond_0014
    const/4 v1, 1
    goto :cond_0015
    :cond_0014
    const/4 v1, 0
    :cond_0015
    return v1
.end method
"""

/**
 * Generates the pure-JVM-assembled helper DEX implementing `ANDROID_VR` / `VISIONOS`
 * InnerTube `/youtubei/v1/player` stream fetching and caching.
 */
internal fun spoofVideoStreamsDex(): InputStream =
    assembleSmaliClassesToDex(FETCH_STREAMS_CALLABLE_SMALI, SPOOF_VIDEO_STREAMS_HELPER_SMALI)
