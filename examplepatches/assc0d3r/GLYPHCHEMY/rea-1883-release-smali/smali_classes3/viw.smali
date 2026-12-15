.class public final Lviw;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lacsc;


# instance fields
.field public a:Lviv;

.field public volatile b:Z

.field final synthetic c:Lvix;

.field private final d:Lvin;

.field private volatile e:Ljava/lang/String;


# direct methods
.method public constructor <init>(Lvix;)V
    .locals 1

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lviw;->c:Lvix;

    .line 5
    .line 6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    const-string v0, ""

    .line 10
    .line 11
    iput-object v0, p0, Lviw;->e:Ljava/lang/String;

    .line 12
    .line 13
    iget-object p1, p1, Lvix;->b:Lvin;

    .line 14
    .line 15
    iput-object p1, p0, Lviw;->d:Lvin;

    .line 16
    .line 17
    return-void
.end method

.method static bridge synthetic d(Lviw;)V
    .locals 1

    .line 1
    const/4 v0, 0x1

    .line 2
    iput-boolean v0, p0, Lviw;->b:Z

    .line 3
    .line 4
    return-void
.end method

.method private final e(Labmp;)V
    .locals 8

    .line 1
    sget-object v0, Lvix;->a:Lxhg;

    .line 2
    .line 3
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Lxhd;

    .line 8
    .line 9
    const/16 v1, 0x295

    .line 10
    .line 11
    const-string v2, "S3Handler.java"

    .line 12
    .line 13
    const-string v3, "com/google/android/libraries/signlanguage/S3Handler$S3RequestObserver"

    .line 14
    .line 15
    const-string v4, "showTranscription"

    .line 16
    .line 17
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    check-cast v0, Lxhd;

    .line 22
    .line 23
    iget-object v1, p1, Labmp;->c:Ljava/lang/String;

    .line 24
    .line 25
    iget-object v2, p1, Labmp;->d:Ljava/lang/String;

    .line 26
    .line 27
    const-string v3, "SignLanguageResponse, finalizedText: %s :: pendingText: %s"

    .line 28
    .line 29
    invoke-interface {v0, v3, v1, v2}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 30
    .line 31
    .line 32
    iget v0, p1, Labmp;->b:I

    .line 33
    .line 34
    and-int/lit8 v0, v0, 0x1

    .line 35
    .line 36
    if-eqz v0, :cond_0

    .line 37
    .line 38
    iget-object v0, p0, Lviw;->c:Lvix;

    .line 39
    .line 40
    iget-object v1, p1, Labmp;->c:Ljava/lang/String;

    .line 41
    .line 42
    invoke-virtual {v0, v1, p0}, Lvix;->e(Ljava/lang/String;Lviw;)V

    .line 43
    .line 44
    .line 45
    const-string v0, ""

    .line 46
    .line 47
    iput-object v0, p0, Lviw;->e:Ljava/lang/String;

    .line 48
    .line 49
    :cond_0
    iget v0, p1, Labmp;->b:I

    .line 50
    .line 51
    and-int/lit8 v0, v0, 0x2

    .line 52
    .line 53
    if-eqz v0, :cond_1

    .line 54
    .line 55
    iget-object v0, p1, Labmp;->d:Ljava/lang/String;

    .line 56
    .line 57
    iput-object v0, p0, Lviw;->e:Ljava/lang/String;

    .line 58
    .line 59
    iget-object v0, p0, Lviw;->c:Lvix;

    .line 60
    .line 61
    iget-object v3, p1, Labmp;->d:Ljava/lang/String;

    .line 62
    .line 63
    iget-boolean p1, p0, Lviw;->b:Z

    .line 64
    .line 65
    if-nez p1, :cond_1

    .line 66
    .line 67
    iget-object p1, v0, Lvix;->c:Lviw;

    .line 68
    .line 69
    if-ne p1, p0, :cond_1

    .line 70
    .line 71
    iget-object v2, v0, Lvix;->t:Lvqp;

    .line 72
    .line 73
    if-eqz v2, :cond_1

    .line 74
    .line 75
    :try_start_0
    iget-object p0, v2, Lvqp;->b:Ljava/lang/Object;

    .line 76
    .line 77
    check-cast p0, Lfgp;

    .line 78
    .line 79
    iget-object p0, p0, Lfgp;->M:Ljava/util/concurrent/atomic/AtomicLong;

    .line 80
    .line 81
    invoke-virtual {p0}, Ljava/util/concurrent/atomic/AtomicLong;->get()J

    .line 82
    .line 83
    .line 84
    move-result-wide v4

    .line 85
    sget-object p0, Lnqi;->a:Lnqi;

    .line 86
    .line 87
    iget-object p1, v2, Lvqp;->c:Ljava/lang/Object;

    .line 88
    .line 89
    new-instance v1, Lum;

    .line 90
    .line 91
    move-object v6, p1

    .line 92
    check-cast v6, Lffr;

    .line 93
    .line 94
    const/4 v7, 0x4

    .line 95
    invoke-direct/range {v1 .. v7}, Lum;-><init>(Lvqp;Ljava/lang/String;JLffr;I)V

    .line 96
    .line 97
    .line 98
    invoke-interface {p0, v1}, Lycf;->execute(Ljava/lang/Runnable;)V
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_0

    .line 99
    .line 100
    .line 101
    goto :goto_0

    .line 102
    :catch_0
    move-exception v0

    .line 103
    move-object p0, v0

    .line 104
    move-object v6, p0

    .line 105
    sget-object p0, Lvix;->a:Lxhg;

    .line 106
    .line 107
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 108
    .line 109
    .line 110
    move-result-object v0

    .line 111
    const/16 v4, 0x1da

    .line 112
    .line 113
    const-string v5, "S3Handler.java"

    .line 114
    .line 115
    const-string v1, "Client threw exception in showPartialTranscription"

    .line 116
    .line 117
    const-string v2, "com/google/android/libraries/signlanguage/S3Handler"

    .line 118
    .line 119
    const-string v3, "safeShowPartialTranscription"

    .line 120
    .line 121
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 122
    .line 123
    .line 124
    :cond_1
    :goto_0
    return-void
.end method


# virtual methods
.method public final a()V
    .locals 7

    .line 1
    iget-boolean v0, p0, Lviw;->b:Z

    .line 2
    .line 3
    if-nez v0, :cond_3

    .line 4
    .line 5
    iget-object v1, p0, Lviw;->c:Lvix;

    .line 6
    .line 7
    iget-object v0, v1, Lvix;->c:Lviw;

    .line 8
    .line 9
    if-ne v0, p0, :cond_3

    .line 10
    .line 11
    monitor-enter v1

    .line 12
    :try_start_0
    iget-object v0, v1, Lvix;->p:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 13
    .line 14
    const/4 v2, 0x0

    .line 15
    invoke-virtual {v0, v2}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 16
    .line 17
    .line 18
    iget-object v0, p0, Lviw;->a:Lviv;

    .line 19
    .line 20
    iget-object v2, v1, Lvix;->f:Lviv;

    .line 21
    .line 22
    if-ne v0, v2, :cond_0

    .line 23
    .line 24
    invoke-static {v1}, Lvix;->h(Lvix;)V

    .line 25
    .line 26
    .line 27
    iget-object v0, v1, Lvix;->q:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 28
    .line 29
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicInteger;->incrementAndGet()I

    .line 30
    .line 31
    .line 32
    invoke-static {v1}, Lvix;->i(Lvix;)V

    .line 33
    .line 34
    .line 35
    :cond_0
    monitor-exit v1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 36
    iget-object v0, p0, Lviw;->e:Ljava/lang/String;

    .line 37
    .line 38
    invoke-virtual {v0}, Ljava/lang/String;->isEmpty()Z

    .line 39
    .line 40
    .line 41
    move-result v0

    .line 42
    if-nez v0, :cond_1

    .line 43
    .line 44
    iget-object v0, p0, Lviw;->c:Lvix;

    .line 45
    .line 46
    iget-object v1, p0, Lviw;->e:Ljava/lang/String;

    .line 47
    .line 48
    invoke-virtual {v0, v1, p0}, Lvix;->e(Ljava/lang/String;Lviw;)V

    .line 49
    .line 50
    .line 51
    :cond_1
    iget-object v0, p0, Lviw;->c:Lvix;

    .line 52
    .line 53
    iget-boolean v1, p0, Lviw;->b:Z

    .line 54
    .line 55
    if-nez v1, :cond_2

    .line 56
    .line 57
    iget-object v1, v0, Lvix;->c:Lviw;

    .line 58
    .line 59
    if-ne v1, p0, :cond_2

    .line 60
    .line 61
    iget-object v0, v0, Lvix;->t:Lvqp;

    .line 62
    .line 63
    if-eqz v0, :cond_2

    .line 64
    .line 65
    :try_start_1
    invoke-virtual {v0}, Lvqp;->c()V
    :try_end_1
    .catch Ljava/lang/RuntimeException; {:try_start_1 .. :try_end_1} :catch_0

    .line 66
    .line 67
    .line 68
    goto :goto_0

    .line 69
    :catch_0
    move-exception v0

    .line 70
    move-object v6, v0

    .line 71
    sget-object v0, Lvix;->a:Lxhg;

    .line 72
    .line 73
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 74
    .line 75
    .line 76
    move-result-object v0

    .line 77
    const-string v1, "Client threw exception in finishTranscription"

    .line 78
    .line 79
    const-string v2, "com/google/android/libraries/signlanguage/S3Handler"

    .line 80
    .line 81
    const-string v3, "safeFinishTranscription"

    .line 82
    .line 83
    const/16 v4, 0x1e9

    .line 84
    .line 85
    const-string v5, "S3Handler.java"

    .line 86
    .line 87
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 88
    .line 89
    .line 90
    :cond_2
    :goto_0
    iget-object p0, p0, Lviw;->c:Lvix;

    .line 91
    .line 92
    iget-object v0, p0, Lvix;->o:Ljava/lang/Runnable;

    .line 93
    .line 94
    if-eqz v0, :cond_3

    .line 95
    .line 96
    iget-object p0, p0, Lvix;->o:Ljava/lang/Runnable;

    .line 97
    .line 98
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 99
    .line 100
    .line 101
    goto :goto_2

    .line 102
    :goto_1
    :try_start_2
    monitor-exit v1
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 103
    throw p0

    .line 104
    :catchall_0
    move-exception v0

    .line 105
    move-object p0, v0

    .line 106
    goto :goto_1

    .line 107
    :cond_3
    :goto_2
    return-void
.end method

.method public final b(Ljava/lang/Throwable;)V
    .locals 9

    .line 1
    iget-boolean v0, p0, Lviw;->b:Z

    .line 2
    .line 3
    if-nez v0, :cond_3

    .line 4
    .line 5
    iget-object v1, p0, Lviw;->c:Lvix;

    .line 6
    .line 7
    iget-object v0, v1, Lvix;->c:Lviw;

    .line 8
    .line 9
    if-ne v0, p0, :cond_3

    .line 10
    .line 11
    sget-object v0, Lvix;->a:Lxhg;

    .line 12
    .line 13
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 14
    .line 15
    .line 16
    move-result-object v2

    .line 17
    const-string v3, "onError"

    .line 18
    .line 19
    const-string v4, "com/google/android/libraries/signlanguage/S3Handler$S3RequestObserver"

    .line 20
    .line 21
    const-string v5, "onError"

    .line 22
    .line 23
    const/16 v6, 0x265

    .line 24
    .line 25
    const-string v7, "S3Handler.java"

    .line 26
    .line 27
    move-object v8, p1

    .line 28
    invoke-static/range {v2 .. v8}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 29
    .line 30
    .line 31
    iget-object p1, v1, Lvix;->n:Ljava/lang/Runnable;

    .line 32
    .line 33
    if-eqz p1, :cond_0

    .line 34
    .line 35
    iget-object p1, v1, Lvix;->n:Ljava/lang/Runnable;

    .line 36
    .line 37
    invoke-interface {p1}, Ljava/lang/Runnable;->run()V

    .line 38
    .line 39
    .line 40
    :cond_0
    invoke-virtual {v1, v8}, Lvix;->d(Ljava/lang/Throwable;)V

    .line 41
    .line 42
    .line 43
    instance-of p1, v8, Lacdj;

    .line 44
    .line 45
    if-eqz p1, :cond_1

    .line 46
    .line 47
    move-object p1, v8

    .line 48
    check-cast p1, Lacdj;

    .line 49
    .line 50
    iget-object v0, p1, Lacdj;->a:Lacdg;

    .line 51
    .line 52
    iget-object p1, p1, Lacdj;->b:Lacca;

    .line 53
    .line 54
    :cond_1
    monitor-enter v1

    .line 55
    :try_start_0
    iget-object p1, v1, Lvix;->p:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 56
    .line 57
    const/4 v0, 0x0

    .line 58
    invoke-virtual {p1, v0}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 59
    .line 60
    .line 61
    iget-object p1, p0, Lviw;->a:Lviv;

    .line 62
    .line 63
    iget-object v0, v1, Lvix;->f:Lviv;

    .line 64
    .line 65
    if-ne p1, v0, :cond_2

    .line 66
    .line 67
    invoke-static {v1}, Lvix;->h(Lvix;)V

    .line 68
    .line 69
    .line 70
    iget-object p1, v1, Lvix;->q:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 71
    .line 72
    invoke-virtual {p1}, Ljava/util/concurrent/atomic/AtomicInteger;->incrementAndGet()I

    .line 73
    .line 74
    .line 75
    invoke-static {v1}, Lvix;->i(Lvix;)V

    .line 76
    .line 77
    .line 78
    :cond_2
    monitor-exit v1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 79
    iget-object p0, p0, Lviw;->d:Lvin;

    .line 80
    .line 81
    if-eqz p0, :cond_3

    .line 82
    .line 83
    sget-object p1, Labjg;->a:Labjg;

    .line 84
    .line 85
    invoke-virtual {p1}, Laaxe;->n()Laawz;

    .line 86
    .line 87
    .line 88
    move-result-object p1

    .line 89
    check-cast p1, Laaxb;

    .line 90
    .line 91
    invoke-virtual {p1}, Laawz;->O()V

    .line 92
    .line 93
    .line 94
    iget-object v0, p1, Laaxb;->b:Laaxe;

    .line 95
    .line 96
    check-cast v0, Labjg;

    .line 97
    .line 98
    const/4 v1, 0x2

    .line 99
    iput v1, v0, Labjg;->c:I

    .line 100
    .line 101
    iget v1, v0, Labjg;->b:I

    .line 102
    .line 103
    or-int/lit8 v1, v1, 0x1

    .line 104
    .line 105
    iput v1, v0, Labjg;->b:I

    .line 106
    .line 107
    invoke-virtual {p1}, Laawz;->J()Laaxe;

    .line 108
    .line 109
    .line 110
    move-result-object p1

    .line 111
    check-cast p1, Labjg;

    .line 112
    .line 113
    const/4 v0, 0x0

    .line 114
    invoke-interface {p0, p1, v0}, Lvin;->b(Labjg;Lj$/time/Duration;)V

    .line 115
    .line 116
    .line 117
    goto :goto_1

    .line 118
    :goto_0
    :try_start_1
    monitor-exit v1
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 119
    throw p0

    .line 120
    :catchall_0
    move-exception v0

    .line 121
    move-object p0, v0

    .line 122
    goto :goto_0

    .line 123
    :cond_3
    :goto_1
    return-void
.end method

.method public final synthetic c(Ljava/lang/Object;)V
    .locals 11

    .line 1
    const-string v0, "S3Handler.java"

    .line 2
    .line 3
    check-cast p1, Labjg;

    .line 4
    .line 5
    const/4 v1, 0x0

    .line 6
    :try_start_0
    iget-boolean v2, p0, Lviw;->b:Z

    .line 7
    .line 8
    if-nez v2, :cond_e

    .line 9
    .line 10
    iget-object v2, p0, Lviw;->c:Lvix;

    .line 11
    .line 12
    iget-object v3, v2, Lvix;->c:Lviw;

    .line 13
    .line 14
    if-ne v3, p0, :cond_e

    .line 15
    .line 16
    sget-object v3, Labjg;->a:Labjg;

    .line 17
    .line 18
    invoke-virtual {v3}, Laaxe;->n()Laawz;

    .line 19
    .line 20
    .line 21
    move-result-object v3

    .line 22
    check-cast v3, Laaxb;

    .line 23
    .line 24
    invoke-virtual {p1}, Laavp;->j()[B

    .line 25
    .line 26
    .line 27
    move-result-object v4

    .line 28
    invoke-static {}, Laawt;->a()Laawt;

    .line 29
    .line 30
    .line 31
    move-result-object v5

    .line 32
    invoke-virtual {v3, v4, v5}, Laavo;->z([BLaawt;)Laavo;

    .line 33
    .line 34
    .line 35
    move-result-object v3

    .line 36
    check-cast v3, Laaxb;

    .line 37
    .line 38
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 39
    .line 40
    .line 41
    move-result-object v3

    .line 42
    check-cast v3, Labjg;

    .line 43
    .line 44
    sget-object v4, Lvix;->a:Lxhg;

    .line 45
    .line 46
    invoke-virtual {v4}, Lxgw;->b()Lxhu;

    .line 47
    .line 48
    .line 49
    move-result-object v4

    .line 50
    check-cast v4, Lxhd;

    .line 51
    .line 52
    const-string v5, "com/google/android/libraries/signlanguage/S3Handler$S3RequestObserver"

    .line 53
    .line 54
    const-string v6, "onNext"

    .line 55
    .line 56
    const/16 v7, 0x22c

    .line 57
    .line 58
    invoke-interface {v4, v5, v6, v7, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 59
    .line 60
    .line 61
    move-result-object v4

    .line 62
    check-cast v4, Lxhd;

    .line 63
    .line 64
    const-string v5, "S3Response, status: %s, error code: %s"

    .line 65
    .line 66
    iget v6, v3, Labjg;->c:I

    .line 67
    .line 68
    invoke-static {v6}, La;->av(I)I

    .line 69
    .line 70
    .line 71
    move-result v6

    .line 72
    const/4 v7, 0x2

    .line 73
    const/4 v8, 0x1

    .line 74
    const/4 v9, 0x3

    .line 75
    if-eqz v6, :cond_2

    .line 76
    .line 77
    if-eq v6, v8, :cond_2

    .line 78
    .line 79
    if-eq v6, v7, :cond_1

    .line 80
    .line 81
    if-eq v6, v9, :cond_0

    .line 82
    .line 83
    const-string v6, "NOT_STARTED"

    .line 84
    .line 85
    goto :goto_0

    .line 86
    :cond_0
    const-string v6, "DONE_ERROR"

    .line 87
    .line 88
    goto :goto_0

    .line 89
    :cond_1
    const-string v6, "DONE_SUCCESS"

    .line 90
    .line 91
    goto :goto_0

    .line 92
    :cond_2
    const-string v6, "IN_PROGRESS"

    .line 93
    .line 94
    :goto_0
    iget v10, v3, Labjg;->d:I

    .line 95
    .line 96
    invoke-interface {v4, v5, v6, v10}, Lxhd;->G(Ljava/lang/String;Ljava/lang/Object;I)V

    .line 97
    .line 98
    .line 99
    iget v4, v3, Labjg;->c:I

    .line 100
    .line 101
    invoke-static {v4}, La;->av(I)I

    .line 102
    .line 103
    .line 104
    move-result v4

    .line 105
    if-eqz v4, :cond_5

    .line 106
    .line 107
    if-ne v4, v9, :cond_5

    .line 108
    .line 109
    new-instance v3, Ljava/lang/Exception;

    .line 110
    .line 111
    const-string v4, "S3 recognition failed"

    .line 112
    .line 113
    invoke-direct {v3, v4}, Ljava/lang/Exception;-><init>(Ljava/lang/String;)V

    .line 114
    .line 115
    .line 116
    invoke-virtual {v2, v3}, Lvix;->d(Ljava/lang/Throwable;)V

    .line 117
    .line 118
    .line 119
    iget-object v3, v2, Lvix;->n:Ljava/lang/Runnable;

    .line 120
    .line 121
    if-eqz v3, :cond_3

    .line 122
    .line 123
    iget-object v3, v2, Lvix;->n:Ljava/lang/Runnable;

    .line 124
    .line 125
    invoke-interface {v3}, Ljava/lang/Runnable;->run()V

    .line 126
    .line 127
    .line 128
    :cond_3
    monitor-enter v2
    :try_end_0
    .catch Laaya; {:try_start_0 .. :try_end_0} :catch_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 129
    :try_start_1
    iget-object v3, v2, Lvix;->p:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 130
    .line 131
    const/4 v4, 0x0

    .line 132
    invoke-virtual {v3, v4}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 133
    .line 134
    .line 135
    iget-object v3, p0, Lviw;->a:Lviv;

    .line 136
    .line 137
    iget-object v4, v2, Lvix;->f:Lviv;

    .line 138
    .line 139
    if-ne v3, v4, :cond_4

    .line 140
    .line 141
    invoke-static {v2}, Lvix;->h(Lvix;)V

    .line 142
    .line 143
    .line 144
    invoke-static {v2}, Lvix;->i(Lvix;)V

    .line 145
    .line 146
    .line 147
    :cond_4
    monitor-exit v2
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 148
    iget-object p0, p0, Lviw;->d:Lvin;

    .line 149
    .line 150
    if-eqz p0, :cond_f

    .line 151
    .line 152
    goto/16 :goto_4

    .line 153
    .line 154
    :goto_1
    :try_start_2
    monitor-exit v2
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 155
    :try_start_3
    throw v3

    .line 156
    :catchall_0
    move-exception v3

    .line 157
    goto :goto_1

    .line 158
    :cond_5
    sget-object v2, Labmo;->a:Laegx;

    .line 159
    .line 160
    invoke-virtual {v3, v2}, Laaxc;->d(Laegx;)V

    .line 161
    .line 162
    .line 163
    iget-object v4, v3, Laaxc;->w:Laawv;

    .line 164
    .line 165
    iget-object v5, v2, Laegx;->a:Ljava/lang/Object;

    .line 166
    .line 167
    move-object v6, v5

    .line 168
    check-cast v6, Laaxd;

    .line 169
    .line 170
    invoke-virtual {v4, v6}, Laawv;->l(Laaxd;)Z

    .line 171
    .line 172
    .line 173
    move-result v4

    .line 174
    if-nez v4, :cond_6

    .line 175
    .line 176
    sget-object v2, Lvix;->a:Lxhg;

    .line 177
    .line 178
    invoke-virtual {v2}, Lxgw;->b()Lxhu;

    .line 179
    .line 180
    .line 181
    move-result-object v2

    .line 182
    check-cast v2, Lxhd;

    .line 183
    .line 184
    const-string v3, "com/google/android/libraries/signlanguage/S3Handler$S3RequestObserver"

    .line 185
    .line 186
    const-string v4, "onNext"

    .line 187
    .line 188
    const/16 v5, 0x23d

    .line 189
    .line 190
    invoke-interface {v2, v3, v4, v5, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 191
    .line 192
    .line 193
    move-result-object v2

    .line 194
    check-cast v2, Lxhd;

    .line 195
    .line 196
    const-string v3, "S3Response does not have a SignLanguageResponse."

    .line 197
    .line 198
    invoke-interface {v2, v3}, Lxhd;->t(Ljava/lang/String;)V
    :try_end_3
    .catch Laaya; {:try_start_3 .. :try_end_3} :catch_0
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 199
    .line 200
    .line 201
    iget-object p0, p0, Lviw;->d:Lvin;

    .line 202
    .line 203
    if-eqz p0, :cond_f

    .line 204
    .line 205
    goto/16 :goto_4

    .line 206
    .line 207
    :cond_6
    :try_start_4
    invoke-virtual {v3, v2}, Laaxc;->d(Laegx;)V

    .line 208
    .line 209
    .line 210
    iget-object v3, v3, Laaxc;->w:Laawv;

    .line 211
    .line 212
    check-cast v5, Laaxd;

    .line 213
    .line 214
    invoke-virtual {v3, v5}, Laawv;->j(Laaxd;)Ljava/lang/Object;

    .line 215
    .line 216
    .line 217
    move-result-object v3

    .line 218
    if-nez v3, :cond_7

    .line 219
    .line 220
    iget-object v3, v2, Laegx;->d:Ljava/lang/Object;

    .line 221
    .line 222
    goto :goto_2

    .line 223
    :cond_7
    invoke-virtual {v2, v3}, Laegx;->b(Ljava/lang/Object;)V

    .line 224
    .line 225
    .line 226
    :goto_2
    check-cast v3, Labmr;

    .line 227
    .line 228
    iget v2, v3, Labmr;->e:I

    .line 229
    .line 230
    invoke-static {v2}, La;->au(I)I

    .line 231
    .line 232
    .line 233
    move-result v2

    .line 234
    if-eqz v2, :cond_8

    .line 235
    .line 236
    if-ne v2, v9, :cond_8

    .line 237
    .line 238
    sget-object v2, Lvix;->a:Lxhg;

    .line 239
    .line 240
    invoke-virtual {v2}, Lxgw;->b()Lxhu;

    .line 241
    .line 242
    .line 243
    move-result-object v2

    .line 244
    check-cast v2, Lxhd;

    .line 245
    .line 246
    const-string v3, "com/google/android/libraries/signlanguage/S3Handler$S3RequestObserver"

    .line 247
    .line 248
    const-string v4, "onNext"

    .line 249
    .line 250
    const/16 v5, 0x245

    .line 251
    .line 252
    invoke-interface {v2, v3, v4, v5, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 253
    .line 254
    .line 255
    move-result-object v2

    .line 256
    check-cast v2, Lxhd;

    .line 257
    .line 258
    const-string v3, "S3Response has reached max frames."

    .line 259
    .line 260
    invoke-interface {v2, v3}, Lxhd;->t(Ljava/lang/String;)V

    .line 261
    .line 262
    .line 263
    iget-object v2, p0, Lviw;->c:Lvix;

    .line 264
    .line 265
    sget-object v3, Labmd;->f:Labmd;

    .line 266
    .line 267
    invoke-virtual {v2, v3}, Lvix;->b(Labmd;)V
    :try_end_4
    .catch Laaya; {:try_start_4 .. :try_end_4} :catch_0
    .catchall {:try_start_4 .. :try_end_4} :catchall_1

    .line 268
    .line 269
    .line 270
    iget-object p0, p0, Lviw;->d:Lvin;

    .line 271
    .line 272
    if-eqz p0, :cond_f

    .line 273
    .line 274
    goto :goto_4

    .line 275
    :cond_8
    :try_start_5
    iget-object v2, p0, Lviw;->c:Lvix;

    .line 276
    .line 277
    iget-boolean v2, v2, Lvix;->m:Z

    .line 278
    .line 279
    if-eqz v2, :cond_a

    .line 280
    .line 281
    iget v2, v3, Labmr;->b:I

    .line 282
    .line 283
    and-int/2addr v2, v7

    .line 284
    if-eqz v2, :cond_c

    .line 285
    .line 286
    iget-object v2, v3, Labmr;->d:Labmp;

    .line 287
    .line 288
    if-nez v2, :cond_9

    .line 289
    .line 290
    sget-object v2, Labmp;->a:Labmp;

    .line 291
    .line 292
    :cond_9
    invoke-direct {p0, v2}, Lviw;->e(Labmp;)V

    .line 293
    .line 294
    .line 295
    goto :goto_3

    .line 296
    :cond_a
    iget v2, v3, Labmr;->b:I

    .line 297
    .line 298
    and-int/2addr v2, v8

    .line 299
    if-eqz v2, :cond_c

    .line 300
    .line 301
    iget-object v2, v3, Labmr;->c:Labmp;

    .line 302
    .line 303
    if-nez v2, :cond_b

    .line 304
    .line 305
    sget-object v2, Labmp;->a:Labmp;

    .line 306
    .line 307
    :cond_b
    invoke-direct {p0, v2}, Lviw;->e(Labmp;)V

    .line 308
    .line 309
    .line 310
    :cond_c
    :goto_3
    iget v2, v3, Labmr;->b:I

    .line 311
    .line 312
    and-int/lit8 v2, v2, 0x8

    .line 313
    .line 314
    if-eqz v2, :cond_d

    .line 315
    .line 316
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 317
    .line 318
    .line 319
    move-result-wide v4

    .line 320
    const-wide/16 v6, 0x3e8

    .line 321
    .line 322
    mul-long/2addr v4, v6

    .line 323
    iget-wide v2, v3, Labmr;->f:J

    .line 324
    .line 325
    sub-long/2addr v4, v2

    .line 326
    invoke-static {v4, v5}, Lxzb;->c(J)Lj$/time/Duration;

    .line 327
    .line 328
    .line 329
    move-result-object v1
    :try_end_5
    .catch Laaya; {:try_start_5 .. :try_end_5} :catch_0
    .catchall {:try_start_5 .. :try_end_5} :catchall_1

    .line 330
    :cond_d
    iget-object p0, p0, Lviw;->d:Lvin;

    .line 331
    .line 332
    if-eqz p0, :cond_f

    .line 333
    .line 334
    goto :goto_4

    .line 335
    :cond_e
    iget-object p0, p0, Lviw;->d:Lvin;

    .line 336
    .line 337
    if-eqz p0, :cond_f

    .line 338
    .line 339
    goto :goto_4

    .line 340
    :catch_0
    move-exception v2

    .line 341
    :try_start_6
    sget-object v3, Lvix;->a:Lxhg;

    .line 342
    .line 343
    invoke-virtual {v3}, Lxgw;->c()Lxhu;

    .line 344
    .line 345
    .line 346
    move-result-object v3

    .line 347
    check-cast v3, Lxhd;

    .line 348
    .line 349
    invoke-interface {v3, v2}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 350
    .line 351
    .line 352
    move-result-object v3

    .line 353
    check-cast v3, Lxhd;

    .line 354
    .line 355
    const-string v4, "com/google/android/libraries/signlanguage/S3Handler$S3RequestObserver"

    .line 356
    .line 357
    const-string v5, "onNext"

    .line 358
    .line 359
    const/16 v6, 0x257

    .line 360
    .line 361
    invoke-interface {v3, v4, v5, v6, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 362
    .line 363
    .line 364
    move-result-object v0

    .line 365
    check-cast v0, Lxhd;

    .line 366
    .line 367
    const-string v3, "Failed to parse S3Response proto"

    .line 368
    .line 369
    invoke-interface {v0, v3}, Lxhd;->t(Ljava/lang/String;)V

    .line 370
    .line 371
    .line 372
    iget-object v0, p0, Lviw;->c:Lvix;

    .line 373
    .line 374
    invoke-virtual {v0, v2}, Lvix;->d(Ljava/lang/Throwable;)V
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_1

    .line 375
    .line 376
    .line 377
    iget-object p0, p0, Lviw;->d:Lvin;

    .line 378
    .line 379
    if-eqz p0, :cond_f

    .line 380
    .line 381
    :goto_4
    invoke-interface {p0, p1, v1}, Lvin;->b(Labjg;Lj$/time/Duration;)V

    .line 382
    .line 383
    .line 384
    :cond_f
    return-void

    .line 385
    :catchall_1
    move-exception v0

    .line 386
    iget-object p0, p0, Lviw;->d:Lvin;

    .line 387
    .line 388
    if-eqz p0, :cond_10

    .line 389
    .line 390
    invoke-interface {p0, p1, v1}, Lvin;->b(Labjg;Lj$/time/Duration;)V

    .line 391
    .line 392
    .line 393
    :cond_10
    throw v0
.end method
