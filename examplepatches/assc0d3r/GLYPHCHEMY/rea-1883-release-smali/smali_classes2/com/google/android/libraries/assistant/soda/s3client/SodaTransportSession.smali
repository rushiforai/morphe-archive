.class public Lcom/google/android/libraries/assistant/soda/s3client/SodaTransportSession;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field private static final a:Lxhg;


# instance fields
.field private final b:Lcom/google/android/libraries/assistant/soda/s3client/SodaTransportFactory;

.field private c:Lmpd;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/assistant/soda/s3client/SodaTransportSession"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lcom/google/android/libraries/assistant/soda/s3client/SodaTransportSession;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Lcom/google/android/libraries/assistant/soda/s3client/SodaTransportFactory;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lcom/google/android/libraries/assistant/soda/s3client/SodaTransportSession;->b:Lcom/google/android/libraries/assistant/soda/s3client/SodaTransportFactory;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method protected native nativeHandleError(JLjava/lang/String;)V
.end method

.method protected native nativeHandleResponse(J[B)V
.end method

.method protected native nativeHandleState(JI)V
.end method

.method public final sendRequest([B)V
    .locals 7

    .line 1
    iget-object v0, p0, Lcom/google/android/libraries/assistant/soda/s3client/SodaTransportSession;->c:Lmpd;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    :try_start_0
    invoke-static {}, Laawt;->a()Laawt;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    sget-object v1, Labjf;->a:Labjf;

    .line 10
    .line 11
    invoke-static {v1, p1, v0}, Laaxe;->x(Laaxe;[BLaawt;)Laaxe;

    .line 12
    .line 13
    .line 14
    move-result-object p1

    .line 15
    check-cast p1, Labjf;

    .line 16
    .line 17
    iget-object p0, p0, Lcom/google/android/libraries/assistant/soda/s3client/SodaTransportSession;->c:Lmpd;

    .line 18
    .line 19
    invoke-interface {p0}, Lmpd;->b()V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 20
    .line 21
    .line 22
    goto :goto_0

    .line 23
    :catch_0
    move-exception v0

    .line 24
    move-object p0, v0

    .line 25
    move-object v6, p0

    .line 26
    sget-object p0, Lcom/google/android/libraries/assistant/soda/s3client/SodaTransportSession;->a:Lxhg;

    .line 27
    .line 28
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 29
    .line 30
    .line 31
    move-result-object v0

    .line 32
    const/16 v4, 0x5c

    .line 33
    .line 34
    const-string v5, "SodaTransportSession.java"

    .line 35
    .line 36
    const-string v1, "S3Request parsing failed."

    .line 37
    .line 38
    const-string v2, "com/google/android/libraries/assistant/soda/s3client/SodaTransportSession"

    .line 39
    .line 40
    const-string v3, "sendRequest"

    .line 41
    .line 42
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 43
    .line 44
    .line 45
    :cond_0
    :goto_0
    return-void
.end method

.method public final start(J[B)Z
    .locals 7

    .line 1
    const-wide/16 v0, 0x0

    .line 2
    .line 3
    cmp-long p1, p1, v0

    .line 4
    .line 5
    const/4 p2, 0x0

    .line 6
    if-eqz p1, :cond_0

    .line 7
    .line 8
    :try_start_0
    invoke-static {}, Laawt;->a()Laawt;

    .line 9
    .line 10
    .line 11
    move-result-object p1

    .line 12
    sget-object v0, Lablf;->a:Lablf;

    .line 13
    .line 14
    invoke-static {v0, p3, p1}, Laaxe;->x(Laaxe;[BLaawt;)Laaxe;

    .line 15
    .line 16
    .line 17
    move-result-object p1

    .line 18
    check-cast p1, Lablf;

    .line 19
    .line 20
    iget-object p1, p0, Lcom/google/android/libraries/assistant/soda/s3client/SodaTransportSession;->b:Lcom/google/android/libraries/assistant/soda/s3client/SodaTransportFactory;

    .line 21
    .line 22
    invoke-interface {p1}, Lcom/google/android/libraries/assistant/soda/s3client/SodaTransportFactory;->a()Lmpd;

    .line 23
    .line 24
    .line 25
    move-result-object p1

    .line 26
    iput-object p1, p0, Lcom/google/android/libraries/assistant/soda/s3client/SodaTransportSession;->c:Lmpd;

    .line 27
    .line 28
    if-eqz p1, :cond_0

    .line 29
    .line 30
    invoke-interface {p1}, Lmpd;->c()Z

    .line 31
    .line 32
    .line 33
    move-result p2
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 34
    goto :goto_0

    .line 35
    :catch_0
    move-exception v0

    .line 36
    move-object p0, v0

    .line 37
    move-object v6, p0

    .line 38
    sget-object p0, Lcom/google/android/libraries/assistant/soda/s3client/SodaTransportSession;->a:Lxhg;

    .line 39
    .line 40
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 41
    .line 42
    .line 43
    move-result-object v0

    .line 44
    const/16 v4, 0x4d

    .line 45
    .line 46
    const-string v5, "SodaTransportSession.java"

    .line 47
    .line 48
    const-string v1, "SodaS3TransportConfig parsing failed."

    .line 49
    .line 50
    const-string v2, "com/google/android/libraries/assistant/soda/s3client/SodaTransportSession"

    .line 51
    .line 52
    const-string v3, "start"

    .line 53
    .line 54
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 55
    .line 56
    .line 57
    :cond_0
    :goto_0
    return p2
.end method

.method public final stop()V
    .locals 1

    .line 1
    iget-object v0, p0, Lcom/google/android/libraries/assistant/soda/s3client/SodaTransportSession;->c:Lmpd;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-interface {v0}, Lmpd;->a()V

    .line 6
    .line 7
    .line 8
    const/4 v0, 0x0

    .line 9
    iput-object v0, p0, Lcom/google/android/libraries/assistant/soda/s3client/SodaTransportSession;->c:Lmpd;

    .line 10
    .line 11
    :cond_0
    return-void
.end method
