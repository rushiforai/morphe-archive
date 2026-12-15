.class public final Lvkh;
.super Lacrp;
.source "PG"


# direct methods
.method public constructor <init>(Labza;Labyz;)V
    .locals 0

    .line 1
    invoke-direct {p0, p1, p2}, Lacrp;-><init>(Labza;Labyz;)V

    .line 2
    .line 3
    .line 4
    return-void
.end method


# virtual methods
.method protected final synthetic a(Labza;Labyz;)Lacrs;
    .locals 0

    .line 1
    new-instance p0, Lvkh;

    .line 2
    .line 3
    invoke-direct {p0, p1, p2}, Lacrs;-><init>(Labza;Labyz;)V

    .line 4
    .line 5
    .line 6
    return-object p0
.end method

.method public final b(Lacsc;)Lacsc;
    .locals 4

    .line 1
    sget-object v0, Lvki;->m:Lacce;

    .line 2
    .line 3
    if-nez v0, :cond_1

    .line 4
    .line 5
    const-class v1, Lvki;

    .line 6
    .line 7
    monitor-enter v1

    .line 8
    :try_start_0
    sget-object v0, Lvki;->m:Lacce;

    .line 9
    .line 10
    if-nez v0, :cond_0

    .line 11
    .line 12
    invoke-static {}, Lacce;->c()Laccb;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    sget-object v2, Laccd;->d:Laccd;

    .line 17
    .line 18
    iput-object v2, v0, Laccb;->c:Laccd;

    .line 19
    .line 20
    const-string v2, "com.google.android.libraries.speech.transcription.recognition.grpc.GoogleAsrService"

    .line 21
    .line 22
    const-string v3, "RecognitionSession"

    .line 23
    .line 24
    invoke-static {v2, v3}, Lacce;->b(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 25
    .line 26
    .line 27
    move-result-object v2

    .line 28
    iput-object v2, v0, Laccb;->d:Ljava/lang/String;

    .line 29
    .line 30
    invoke-virtual {v0}, Laccb;->b()V

    .line 31
    .line 32
    .line 33
    sget-object v2, Lvlc;->a:Lvlc;

    .line 34
    .line 35
    sget-object v3, Lacro;->a:Laawt;

    .line 36
    .line 37
    new-instance v3, Lacrm;

    .line 38
    .line 39
    invoke-direct {v3, v2}, Lacrm;-><init>(Laayi;)V

    .line 40
    .line 41
    .line 42
    iput-object v3, v0, Laccb;->a:Laccc;

    .line 43
    .line 44
    sget-object v2, Lvlk;->a:Lvlk;

    .line 45
    .line 46
    new-instance v3, Lacrm;

    .line 47
    .line 48
    invoke-direct {v3, v2}, Lacrm;-><init>(Laayi;)V

    .line 49
    .line 50
    .line 51
    iput-object v3, v0, Laccb;->b:Laccc;

    .line 52
    .line 53
    invoke-virtual {v0}, Laccb;->a()Lacce;

    .line 54
    .line 55
    .line 56
    move-result-object v0

    .line 57
    sput-object v0, Lvki;->m:Lacce;

    .line 58
    .line 59
    :cond_0
    monitor-exit v1

    .line 60
    goto :goto_1

    .line 61
    :goto_0
    monitor-exit v1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 62
    throw p0

    .line 63
    :catchall_0
    move-exception p0

    .line 64
    goto :goto_0

    .line 65
    :cond_1
    :goto_1
    iget-object v1, p0, Lacrs;->a:Labza;

    .line 66
    .line 67
    iget-object p0, p0, Lacrs;->b:Labyz;

    .line 68
    .line 69
    invoke-virtual {v1, v0, p0}, Labza;->b(Lacce;Labyz;)Lzwz;

    .line 70
    .line 71
    .line 72
    move-result-object p0

    .line 73
    invoke-static {p0, p1}, Lacrz;->b(Lzwz;Lacsc;)Lacsc;

    .line 74
    .line 75
    .line 76
    move-result-object p0

    .line 77
    return-object p0
.end method

.method public final c(Lvkr;Lacsc;)V
    .locals 4

    .line 1
    sget-object v0, Lvki;->l:Lacce;

    .line 2
    .line 3
    if-nez v0, :cond_1

    .line 4
    .line 5
    const-class v1, Lvki;

    .line 6
    .line 7
    monitor-enter v1

    .line 8
    :try_start_0
    sget-object v0, Lvki;->l:Lacce;

    .line 9
    .line 10
    if-nez v0, :cond_0

    .line 11
    .line 12
    invoke-static {}, Lacce;->c()Laccb;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    sget-object v2, Laccd;->c:Laccd;

    .line 17
    .line 18
    iput-object v2, v0, Laccb;->c:Laccd;

    .line 19
    .line 20
    const-string v2, "com.google.android.libraries.speech.transcription.recognition.grpc.GoogleAsrService"

    .line 21
    .line 22
    const-string v3, "DownloadModel"

    .line 23
    .line 24
    invoke-static {v2, v3}, Lacce;->b(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 25
    .line 26
    .line 27
    move-result-object v2

    .line 28
    iput-object v2, v0, Laccb;->d:Ljava/lang/String;

    .line 29
    .line 30
    invoke-virtual {v0}, Laccb;->b()V

    .line 31
    .line 32
    .line 33
    sget-object v2, Lvkr;->a:Lvkr;

    .line 34
    .line 35
    sget-object v3, Lacro;->a:Laawt;

    .line 36
    .line 37
    new-instance v3, Lacrm;

    .line 38
    .line 39
    invoke-direct {v3, v2}, Lacrm;-><init>(Laayi;)V

    .line 40
    .line 41
    .line 42
    iput-object v3, v0, Laccb;->a:Laccc;

    .line 43
    .line 44
    sget-object v2, Lvkv;->a:Lvkv;

    .line 45
    .line 46
    new-instance v3, Lacrm;

    .line 47
    .line 48
    invoke-direct {v3, v2}, Lacrm;-><init>(Laayi;)V

    .line 49
    .line 50
    .line 51
    iput-object v3, v0, Laccb;->b:Laccc;

    .line 52
    .line 53
    invoke-virtual {v0}, Laccb;->a()Lacce;

    .line 54
    .line 55
    .line 56
    move-result-object v0

    .line 57
    sput-object v0, Lvki;->l:Lacce;

    .line 58
    .line 59
    :cond_0
    monitor-exit v1

    .line 60
    goto :goto_1

    .line 61
    :goto_0
    monitor-exit v1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 62
    throw p0

    .line 63
    :catchall_0
    move-exception p0

    .line 64
    goto :goto_0

    .line 65
    :cond_1
    :goto_1
    iget-object v1, p0, Lacrs;->a:Labza;

    .line 66
    .line 67
    iget-object p0, p0, Lacrs;->b:Labyz;

    .line 68
    .line 69
    invoke-virtual {v1, v0, p0}, Labza;->b(Lacce;Labyz;)Lzwz;

    .line 70
    .line 71
    .line 72
    move-result-object p0

    .line 73
    const/4 v0, 0x1

    .line 74
    invoke-static {p0, p1, p2, v0}, Lacrz;->d(Lzwz;Ljava/lang/Object;Lacsc;Z)V

    .line 75
    .line 76
    .line 77
    return-void
.end method
