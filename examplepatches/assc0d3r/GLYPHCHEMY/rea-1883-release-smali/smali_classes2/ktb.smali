.class public final Lktb;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lkth;


# static fields
.field public static final a:Lxhg;


# instance fields
.field public final b:Lksy;

.field private final c:Landroid/content/Context;

.field private final d:Lqzm;

.field private final e:Ljava/util/concurrent/ExecutorService;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/voiceime/backend/ondevice/SodaRecognizerWrapper"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lktb;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lqhw;Ljava/io/File;Lktg;)V
    .locals 8

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lktb;->c:Landroid/content/Context;

    .line 5
    .line 6
    invoke-static {p1}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 7
    .line 8
    .line 9
    move-result-object v0

    .line 10
    iput-object v0, p0, Lktb;->d:Lqzm;

    .line 11
    .line 12
    sget-object v0, Lkre;->d:Ljava/util/concurrent/ExecutorService;

    .line 13
    .line 14
    if-nez v0, :cond_1

    .line 15
    .line 16
    sget-object v1, Lkre;->c:Ljava/lang/Object;

    .line 17
    .line 18
    monitor-enter v1

    .line 19
    :try_start_0
    sget-object v0, Lkre;->d:Ljava/util/concurrent/ExecutorService;

    .line 20
    .line 21
    if-nez v0, :cond_0

    .line 22
    .line 23
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 24
    .line 25
    .line 26
    const-string v0, "voice-recog"

    .line 27
    .line 28
    const/16 v2, 0xb

    .line 29
    .line 30
    invoke-static {v0, v2}, Lnqa;->i(Ljava/lang/String;I)Lycf;

    .line 31
    .line 32
    .line 33
    move-result-object v0

    .line 34
    sput-object v0, Lkre;->d:Ljava/util/concurrent/ExecutorService;

    .line 35
    .line 36
    :cond_0
    monitor-exit v1

    .line 37
    goto :goto_1

    .line 38
    :goto_0
    monitor-exit v1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 39
    throw p0

    .line 40
    :catchall_0
    move-exception v0

    .line 41
    move-object p0, v0

    .line 42
    goto :goto_0

    .line 43
    :cond_1
    :goto_1
    iput-object v0, p0, Lktb;->e:Ljava/util/concurrent/ExecutorService;

    .line 44
    .line 45
    new-instance v0, Lksy;

    .line 46
    .line 47
    invoke-virtual {p1}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 48
    .line 49
    .line 50
    move-result-object v1

    .line 51
    new-instance v4, Lksu;

    .line 52
    .line 53
    sget-object v2, Lkrs;->a:Lkrs;

    .line 54
    .line 55
    invoke-direct {v4, p2, v2, p4}, Lksu;-><init>(Lqhw;Lkrs;Lktg;)V

    .line 56
    .line 57
    .line 58
    sget-object p4, Lkst;->b:Lkst;

    .line 59
    .line 60
    if-nez p4, :cond_3

    .line 61
    .line 62
    const-class v2, Lkst;

    .line 63
    .line 64
    monitor-enter v2

    .line 65
    :try_start_1
    sget-object p4, Lkst;->b:Lkst;

    .line 66
    .line 67
    if-nez p4, :cond_2

    .line 68
    .line 69
    new-instance p4, Lkst;

    .line 70
    .line 71
    invoke-direct {p4}, Lkst;-><init>()V

    .line 72
    .line 73
    .line 74
    sput-object p4, Lkst;->b:Lkst;

    .line 75
    .line 76
    :cond_2
    monitor-exit v2

    .line 77
    goto :goto_3

    .line 78
    :goto_2
    monitor-exit v2
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 79
    throw p0

    .line 80
    :catchall_1
    move-exception v0

    .line 81
    move-object p0, v0

    .line 82
    goto :goto_2

    .line 83
    :cond_3
    :goto_3
    move-object v5, p4

    .line 84
    new-instance v6, Lsmz;

    .line 85
    .line 86
    invoke-direct {v6, p1}, Lsmz;-><init>(Landroid/content/Context;)V

    .line 87
    .line 88
    .line 89
    invoke-virtual {p1}, Landroid/content/Context;->getCacheDir()Ljava/io/File;

    .line 90
    .line 91
    .line 92
    move-result-object p1

    .line 93
    invoke-virtual {p1}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 94
    .line 95
    .line 96
    move-result-object p1

    .line 97
    sget-object p4, Ljava/io/File;->separator:Ljava/lang/String;

    .line 98
    .line 99
    sget-object v2, Ljava/io/File;->separator:Ljava/lang/String;

    .line 100
    .line 101
    new-instance v3, Ljava/lang/StringBuilder;

    .line 102
    .line 103
    invoke-direct {v3}, Ljava/lang/StringBuilder;-><init>()V

    .line 104
    .line 105
    .line 106
    invoke-virtual {v3, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 107
    .line 108
    .line 109
    invoke-virtual {v3, p4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 110
    .line 111
    .line 112
    const-string p1, "soda"

    .line 113
    .line 114
    invoke-virtual {v3, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 115
    .line 116
    .line 117
    invoke-virtual {v3, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 118
    .line 119
    .line 120
    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 121
    .line 122
    .line 123
    move-result-object v7

    .line 124
    move-object v2, p2

    .line 125
    move-object v3, p3

    .line 126
    invoke-direct/range {v0 .. v7}, Lksy;-><init>(Landroid/content/Context;Lqhw;Ljava/io/File;Lksu;Lkst;Lsmz;Ljava/lang/String;)V

    .line 127
    .line 128
    .line 129
    iput-object v0, p0, Lktb;->b:Lksy;

    .line 130
    .line 131
    return-void
.end method

.method private final b(I)V
    .locals 2

    .line 1
    iget-object p0, p0, Lktb;->c:Landroid/content/Context;

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    new-array v1, v0, [Ljava/lang/Object;

    .line 5
    .line 6
    invoke-static {p0, v0, p1, v1}, Lnrp;->ai(Landroid/content/Context;II[Ljava/lang/Object;)V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final a()Lktg;
    .locals 0

    .line 1
    sget-object p0, Lktg;->f:Lktg;

    .line 2
    .line 3
    return-object p0
.end method

.method public final g()V
    .locals 5

    .line 1
    sget-object v0, Lktb;->a:Lxhg;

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
    const-string v1, "com/google/android/apps/inputmethod/libs/voiceime/backend/ondevice/SodaRecognizerWrapper"

    .line 10
    .line 11
    const-string v2, "shutdown"

    .line 12
    .line 13
    const/16 v3, 0x43

    .line 14
    .line 15
    const-string v4, "SodaRecognizerWrapper.java"

    .line 16
    .line 17
    invoke-interface {v0, v1, v2, v3, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    check-cast v0, Lxhd;

    .line 22
    .line 23
    const-string v1, "shutdown()"

    .line 24
    .line 25
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 26
    .line 27
    .line 28
    iget-object p0, p0, Lktb;->b:Lksy;

    .line 29
    .line 30
    monitor-enter p0

    .line 31
    :try_start_0
    iget-object v0, p0, Lksy;->i:Lkst;

    .line 32
    .line 33
    invoke-virtual {v0}, Lkst;->a()V

    .line 34
    .line 35
    .line 36
    monitor-exit p0

    .line 37
    return-void

    .line 38
    :goto_0
    monitor-exit p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 39
    throw v0

    .line 40
    :catchall_0
    move-exception v0

    .line 41
    goto :goto_0
.end method

.method public final i(Lsna;)V
    .locals 6

    .line 1
    sget-object v0, Lktb;->a:Lxhg;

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
    const-string v1, "com/google/android/apps/inputmethod/libs/voiceime/backend/ondevice/SodaRecognizerWrapper"

    .line 10
    .line 11
    const-string v2, "stopListening"

    .line 12
    .line 13
    const/16 v3, 0x94

    .line 14
    .line 15
    const-string v4, "SodaRecognizerWrapper.java"

    .line 16
    .line 17
    invoke-interface {v0, v1, v2, v3, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    check-cast v0, Lxhd;

    .line 22
    .line 23
    const-string v1, "stopListening()"

    .line 24
    .line 25
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 26
    .line 27
    .line 28
    sget-object v0, Lsna;->h:Lsna;

    .line 29
    .line 30
    const/4 v1, 0x1

    .line 31
    if-ne p1, v0, :cond_0

    .line 32
    .line 33
    iget-object p1, p0, Lktb;->c:Landroid/content/Context;

    .line 34
    .line 35
    const/4 v0, 0x0

    .line 36
    new-array v0, v0, [Ljava/lang/Object;

    .line 37
    .line 38
    const v2, 0x7f141694

    .line 39
    .line 40
    .line 41
    invoke-static {p1, v1, v2, v0}, Lnrp;->ai(Landroid/content/Context;II[Ljava/lang/Object;)V

    .line 42
    .line 43
    .line 44
    :cond_0
    iget-object p0, p0, Lktb;->b:Lksy;

    .line 45
    .line 46
    iget-object p1, p0, Lksy;->k:Lktt;

    .line 47
    .line 48
    if-eqz p1, :cond_1

    .line 49
    .line 50
    iget-boolean p1, p1, Lktt;->l:Z

    .line 51
    .line 52
    if-nez p1, :cond_1

    .line 53
    .line 54
    sget-object p1, Lktp;->h:Lomh;

    .line 55
    .line 56
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 57
    .line 58
    .line 59
    move-result-object p1

    .line 60
    check-cast p1, Ljava/lang/Boolean;

    .line 61
    .line 62
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 63
    .line 64
    .line 65
    move-result p1

    .line 66
    if-eqz p1, :cond_1

    .line 67
    .line 68
    iget-object p1, p0, Lksy;->g:Lsmz;

    .line 69
    .line 70
    invoke-virtual {p1}, Lsmz;->a()V

    .line 71
    .line 72
    .line 73
    :cond_1
    monitor-enter p0

    .line 74
    :try_start_0
    iget p1, p0, Lksy;->l:I

    .line 75
    .line 76
    if-nez p1, :cond_2

    .line 77
    .line 78
    const/4 p1, 0x3

    .line 79
    iput p1, p0, Lksy;->l:I

    .line 80
    .line 81
    goto :goto_0

    .line 82
    :cond_2
    if-ne p1, v1, :cond_5

    .line 83
    .line 84
    iget-object p1, p0, Lksy;->i:Lkst;

    .line 85
    .line 86
    invoke-virtual {p1}, Lkst;->b()V

    .line 87
    .line 88
    .line 89
    iget-object p1, p0, Lksy;->m:Lmmr;

    .line 90
    .line 91
    if-eqz p1, :cond_3

    .line 92
    .line 93
    invoke-virtual {p1}, Lmmr;->d()V

    .line 94
    .line 95
    .line 96
    :cond_3
    iget-object p1, p0, Lksy;->f:Lksu;

    .line 97
    .line 98
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 99
    .line 100
    .line 101
    move-result-wide v0

    .line 102
    iget-wide v2, p1, Lksu;->a:J

    .line 103
    .line 104
    const-wide/16 v4, 0x0

    .line 105
    .line 106
    cmp-long v2, v2, v4

    .line 107
    .line 108
    if-lez v2, :cond_4

    .line 109
    .line 110
    iget-wide v2, p1, Lksu;->h:J

    .line 111
    .line 112
    cmp-long v2, v2, v4

    .line 113
    .line 114
    if-gez v2, :cond_4

    .line 115
    .line 116
    iget-wide v2, p1, Lksu;->a:J

    .line 117
    .line 118
    sub-long/2addr v0, v2

    .line 119
    iput-wide v0, p1, Lksu;->h:J

    .line 120
    .line 121
    sget-object v0, Lkrh;->r:Lkrh;

    .line 122
    .line 123
    sget-object v1, Lkrh;->h:Lkrh;

    .line 124
    .line 125
    iget-wide v2, p1, Lksu;->h:J

    .line 126
    .line 127
    invoke-virtual {p1, v0, v1, v2, v3}, Lksu;->a(Lkrh;Lkrh;J)V

    .line 128
    .line 129
    .line 130
    :cond_4
    const/4 p1, 0x2

    .line 131
    iput p1, p0, Lksy;->l:I

    .line 132
    .line 133
    :cond_5
    :goto_0
    monitor-exit p0

    .line 134
    return-void

    .line 135
    :goto_1
    monitor-exit p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 136
    throw p1

    .line 137
    :catchall_0
    move-exception p1

    .line 138
    goto :goto_1
.end method

.method public final j()V
    .locals 7

    .line 1
    sget-object v0, Lktb;->a:Lxhg;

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
    const-string v1, "com/google/android/apps/inputmethod/libs/voiceime/backend/ondevice/SodaRecognizerWrapper"

    .line 10
    .line 11
    const-string v2, "stopRecognition"

    .line 12
    .line 13
    const/16 v3, 0x9d

    .line 14
    .line 15
    const-string v4, "SodaRecognizerWrapper.java"

    .line 16
    .line 17
    invoke-interface {v0, v1, v2, v3, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    check-cast v0, Lxhd;

    .line 22
    .line 23
    const-string v1, "stopRecognition()"

    .line 24
    .line 25
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 26
    .line 27
    .line 28
    iget-object p0, p0, Lktb;->b:Lksy;

    .line 29
    .line 30
    monitor-enter p0

    .line 31
    :try_start_0
    iget-object v0, p0, Lksy;->m:Lmmr;

    .line 32
    .line 33
    if-eqz v0, :cond_0

    .line 34
    .line 35
    invoke-virtual {v0}, Lmmr;->d()V

    .line 36
    .line 37
    .line 38
    :cond_0
    invoke-virtual {p0}, Lksy;->a()V

    .line 39
    .line 40
    .line 41
    iget-object v0, p0, Lksy;->f:Lksu;

    .line 42
    .line 43
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 44
    .line 45
    .line 46
    move-result-wide v1

    .line 47
    iget-wide v3, v0, Lksu;->a:J

    .line 48
    .line 49
    const-wide/16 v5, 0x0

    .line 50
    .line 51
    cmp-long v3, v3, v5

    .line 52
    .line 53
    if-lez v3, :cond_1

    .line 54
    .line 55
    iget-wide v3, v0, Lksu;->i:J

    .line 56
    .line 57
    cmp-long v3, v3, v5

    .line 58
    .line 59
    if-gez v3, :cond_1

    .line 60
    .line 61
    iget-wide v3, v0, Lksu;->a:J

    .line 62
    .line 63
    sub-long/2addr v1, v3

    .line 64
    iput-wide v1, v0, Lksu;->i:J

    .line 65
    .line 66
    sget-object v1, Lkrh;->s:Lkrh;

    .line 67
    .line 68
    sget-object v2, Lkrh;->i:Lkrh;

    .line 69
    .line 70
    iget-wide v3, v0, Lksu;->i:J

    .line 71
    .line 72
    invoke-virtual {v0, v1, v2, v3, v4}, Lksu;->a(Lkrh;Lkrh;J)V

    .line 73
    .line 74
    .line 75
    :cond_1
    monitor-exit p0

    .line 76
    return-void

    .line 77
    :goto_0
    monitor-exit p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 78
    throw v0

    .line 79
    :catchall_0
    move-exception v0

    .line 80
    goto :goto_0
.end method

.method public final l()[B
    .locals 6

    .line 1
    const-string v0, "SodaRecognizer.java"

    .line 2
    .line 3
    iget-object p0, p0, Lktb;->b:Lksy;

    .line 4
    .line 5
    monitor-enter p0

    .line 6
    :try_start_0
    sget-object v1, Lzpa;->a:Lzpa;

    .line 7
    .line 8
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 9
    .line 10
    .line 11
    move-result-object v1

    .line 12
    iget-object v2, p0, Lksy;->i:Lkst;

    .line 13
    .line 14
    invoke-virtual {v2}, Lkst;->c()[B

    .line 15
    .line 16
    .line 17
    invoke-virtual {v2}, Lkst;->c()[B

    .line 18
    .line 19
    .line 20
    move-result-object v2

    .line 21
    invoke-static {v2}, Laawg;->s([B)Laawg;

    .line 22
    .line 23
    .line 24
    move-result-object v2

    .line 25
    invoke-virtual {v1}, Laawz;->O()V

    .line 26
    .line 27
    .line 28
    iget-object v3, v1, Laawz;->b:Laaxe;

    .line 29
    .line 30
    check-cast v3, Lzpa;

    .line 31
    .line 32
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 33
    .line 34
    .line 35
    iget v4, v3, Lzpa;->b:I

    .line 36
    .line 37
    or-int/lit8 v4, v4, 0x1

    .line 38
    .line 39
    iput v4, v3, Lzpa;->b:I

    .line 40
    .line 41
    iput-object v2, v3, Lzpa;->c:Laawg;

    .line 42
    .line 43
    iget-object v2, p0, Lksy;->j:Lksz;

    .line 44
    .line 45
    if-eqz v2, :cond_1

    .line 46
    .line 47
    iget-object v2, p0, Lksy;->j:Lksz;

    .line 48
    .line 49
    iget-object v2, v2, Lksz;->a:Ljava/util/ArrayList;

    .line 50
    .line 51
    invoke-virtual {v1}, Laawz;->O()V

    .line 52
    .line 53
    .line 54
    iget-object v3, v1, Laawz;->b:Laaxe;

    .line 55
    .line 56
    check-cast v3, Lzpa;

    .line 57
    .line 58
    iget-object v4, v3, Lzpa;->d:Laaxu;

    .line 59
    .line 60
    invoke-interface {v4}, Laaxu;->c()Z

    .line 61
    .line 62
    .line 63
    move-result v5

    .line 64
    if-nez v5, :cond_0

    .line 65
    .line 66
    invoke-static {v4}, Laaxe;->E(Laaxu;)Laaxu;

    .line 67
    .line 68
    .line 69
    move-result-object v4

    .line 70
    iput-object v4, v3, Lzpa;->d:Laaxu;

    .line 71
    .line 72
    :cond_0
    iget-object v3, v3, Lzpa;->d:Laaxu;

    .line 73
    .line 74
    invoke-static {v2, v3}, Laavo;->C(Ljava/lang/Iterable;Ljava/util/List;)V

    .line 75
    .line 76
    .line 77
    :cond_1
    new-instance v2, Ljava/io/ByteArrayOutputStream;

    .line 78
    .line 79
    invoke-direct {v2}, Ljava/io/ByteArrayOutputStream;-><init>()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 80
    .line 81
    .line 82
    :try_start_1
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 83
    .line 84
    .line 85
    move-result-object v1

    .line 86
    check-cast v1, Lzpa;

    .line 87
    .line 88
    const/4 v3, 0x0

    .line 89
    invoke-virtual {v1, v3}, Laavp;->g(Laayx;)I

    .line 90
    .line 91
    .line 92
    move-result v3

    .line 93
    invoke-static {v3}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 94
    .line 95
    .line 96
    move-result v4

    .line 97
    mul-int/lit8 v4, v4, 0x9

    .line 98
    .line 99
    rsub-int v4, v4, 0x160

    .line 100
    .line 101
    ushr-int/lit8 v4, v4, 0x6

    .line 102
    .line 103
    add-int/2addr v4, v3

    .line 104
    const/16 v5, 0x1000

    .line 105
    .line 106
    if-le v4, v5, :cond_2

    .line 107
    .line 108
    move v4, v5

    .line 109
    :cond_2
    new-instance v5, Laawn;

    .line 110
    .line 111
    invoke-direct {v5, v2, v4}, Laawn;-><init>(Ljava/io/OutputStream;I)V

    .line 112
    .line 113
    .line 114
    invoke-virtual {v5, v3}, Laawo;->v(I)V

    .line 115
    .line 116
    .line 117
    invoke-virtual {v1, v5}, Laavp;->O(Laawo;)V

    .line 118
    .line 119
    .line 120
    invoke-virtual {v5}, Laawo;->c()V
    :try_end_1
    .catch Ljava/io/IOException; {:try_start_1 .. :try_end_1} :catch_0
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 121
    .line 122
    .line 123
    goto :goto_0

    .line 124
    :catch_0
    move-exception v1

    .line 125
    :try_start_2
    sget-object v3, Lksy;->a:Lxhg;

    .line 126
    .line 127
    invoke-virtual {v3}, Lxgw;->c()Lxhu;

    .line 128
    .line 129
    .line 130
    move-result-object v3

    .line 131
    check-cast v3, Lxhd;

    .line 132
    .line 133
    invoke-interface {v3, v1}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 134
    .line 135
    .line 136
    move-result-object v1

    .line 137
    check-cast v1, Lxhd;

    .line 138
    .line 139
    const-string v3, "com/google/android/apps/inputmethod/libs/voiceime/backend/ondevice/SodaRecognizer"

    .line 140
    .line 141
    const-string v4, "getCachedData"

    .line 142
    .line 143
    const/16 v5, 0x107

    .line 144
    .line 145
    invoke-interface {v1, v3, v4, v5, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 146
    .line 147
    .line 148
    move-result-object v0

    .line 149
    check-cast v0, Lxhd;

    .line 150
    .line 151
    const-string v1, "Error writing proto to ByteArrayOutputStream"

    .line 152
    .line 153
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 154
    .line 155
    .line 156
    :goto_0
    invoke-virtual {v2}, Ljava/io/ByteArrayOutputStream;->toByteArray()[B

    .line 157
    .line 158
    .line 159
    move-result-object v0

    .line 160
    monitor-exit p0

    .line 161
    return-object v0

    .line 162
    :goto_1
    monitor-exit p0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 163
    throw v0

    .line 164
    :catchall_0
    move-exception v0

    .line 165
    goto :goto_1
.end method

.method public final synthetic m(Lsme;)[B
    .locals 0

    .line 1
    invoke-static {p0, p1}, Lswa;->l(Lsmf;Lsme;)[B

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final synthetic n([BLktt;Lksl;Lktf;)V
    .locals 0

    .line 1
    invoke-static {p4}, Lkvl;->l(Lktf;)V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public final o(Lktt;Lksl;Lktf;)V
    .locals 6

    .line 1
    sget-object v0, Lktb;->a:Lxhg;

    .line 2
    .line 3
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    check-cast v1, Lxhd;

    .line 8
    .line 9
    const-string v2, "com/google/android/apps/inputmethod/libs/voiceime/backend/ondevice/SodaRecognizerWrapper"

    .line 10
    .line 11
    const-string v3, "startRecognition"

    .line 12
    .line 13
    const/16 v4, 0x4d

    .line 14
    .line 15
    const-string v5, "SodaRecognizerWrapper.java"

    .line 16
    .line 17
    invoke-interface {v1, v2, v3, v4, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    check-cast v1, Lxhd;

    .line 22
    .line 23
    const-string v3, "startRecognition()"

    .line 24
    .line 25
    invoke-interface {v1, v3}, Lxhd;->t(Ljava/lang/String;)V

    .line 26
    .line 27
    .line 28
    new-instance v1, Lkta;

    .line 29
    .line 30
    invoke-direct {v1, p0, p1, p2, p3}, Lkta;-><init>(Lktb;Lktt;Lksl;Lktf;)V

    .line 31
    .line 32
    .line 33
    iget-object p1, p0, Lktb;->e:Ljava/util/concurrent/ExecutorService;

    .line 34
    .line 35
    invoke-static {v1, p1}, Lxku;->an(Lyag;Ljava/util/concurrent/Executor;)Lycb;

    .line 36
    .line 37
    .line 38
    move-result-object p2

    .line 39
    new-instance v1, Ljap;

    .line 40
    .line 41
    const/16 v3, 0x10

    .line 42
    .line 43
    invoke-direct {v1, p0, p3, v3}, Ljap;-><init>(Lktb;Lktf;I)V

    .line 44
    .line 45
    .line 46
    invoke-static {p2, v1, p1}, Lxku;->au(Lycb;Lybn;Ljava/util/concurrent/Executor;)V

    .line 47
    .line 48
    .line 49
    iget-object p1, p0, Lktb;->d:Lqzm;

    .line 50
    .line 51
    const p2, 0x7f140a3b

    .line 52
    .line 53
    .line 54
    const/4 p3, 0x0

    .line 55
    invoke-virtual {p1, p2, p3}, Lcgm;->x(IZ)Z

    .line 56
    .line 57
    .line 58
    move-result v1

    .line 59
    if-eqz v1, :cond_3

    .line 60
    .line 61
    sget-object p1, Lktp;->b:Lomh;

    .line 62
    .line 63
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 64
    .line 65
    .line 66
    move-result-object p1

    .line 67
    check-cast p1, Ljava/lang/Boolean;

    .line 68
    .line 69
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 70
    .line 71
    .line 72
    move-result p1

    .line 73
    if-eqz p1, :cond_4

    .line 74
    .line 75
    iget-object p1, p0, Lktb;->c:Landroid/content/Context;

    .line 76
    .line 77
    const-string p2, "speech-packs"

    .line 78
    .line 79
    invoke-static {p1, p2}, Lksp;->b(Landroid/content/Context;Ljava/lang/String;)Lksp;

    .line 80
    .line 81
    .line 82
    move-result-object p1

    .line 83
    invoke-virtual {p1}, Lksp;->j()Z

    .line 84
    .line 85
    .line 86
    move-result p1

    .line 87
    if-nez p1, :cond_4

    .line 88
    .line 89
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 90
    .line 91
    .line 92
    move-result-object p1

    .line 93
    check-cast p1, Lxhd;

    .line 94
    .line 95
    const-string p2, "maybeForceLanguagePackUpdate"

    .line 96
    .line 97
    const/16 v0, 0x80

    .line 98
    .line 99
    invoke-interface {p1, v2, p2, v0, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 100
    .line 101
    .line 102
    move-result-object p1

    .line 103
    check-cast p1, Lxhd;

    .line 104
    .line 105
    const-string p2, "maybeForceLanguagePackUpdate() : Forcing update in the foreground"

    .line 106
    .line 107
    invoke-interface {p1, p2}, Lxhd;->t(Ljava/lang/String;)V

    .line 108
    .line 109
    .line 110
    sget-object p1, Lkqu;->b:Lktc;

    .line 111
    .line 112
    if-eqz p1, :cond_1

    .line 113
    .line 114
    invoke-static {}, Laakf;->l()Lpho;

    .line 115
    .line 116
    .line 117
    move-result-object p2

    .line 118
    if-eqz p2, :cond_0

    .line 119
    .line 120
    check-cast p1, Lksv;

    .line 121
    .line 122
    iget-object p1, p1, Lksv;->a:Lksp;

    .line 123
    .line 124
    invoke-interface {p2}, Lpho;->i()Lskw;

    .line 125
    .line 126
    .line 127
    move-result-object p2

    .line 128
    invoke-virtual {p1, p2}, Lksp;->h(Lskw;)V

    .line 129
    .line 130
    .line 131
    goto :goto_1

    .line 132
    :cond_0
    invoke-static {}, Lphn;->a()Lwyx;

    .line 133
    .line 134
    .line 135
    move-result-object p2

    .line 136
    invoke-interface {p2}, Ljava/util/List;->size()I

    .line 137
    .line 138
    .line 139
    move-result v0

    .line 140
    :goto_0
    if-ge p3, v0, :cond_2

    .line 141
    .line 142
    invoke-interface {p2, p3}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 143
    .line 144
    .line 145
    move-result-object v1

    .line 146
    check-cast v1, Lpho;

    .line 147
    .line 148
    move-object v2, p1

    .line 149
    check-cast v2, Lksv;

    .line 150
    .line 151
    iget-object v2, v2, Lksv;->a:Lksp;

    .line 152
    .line 153
    invoke-interface {v1}, Lpho;->i()Lskw;

    .line 154
    .line 155
    .line 156
    move-result-object v1

    .line 157
    invoke-virtual {v2, v1}, Lksp;->h(Lskw;)V

    .line 158
    .line 159
    .line 160
    add-int/lit8 p3, p3, 0x1

    .line 161
    .line 162
    goto :goto_0

    .line 163
    :cond_1
    sget-object p1, Lkqu;->a:Lxin;

    .line 164
    .line 165
    invoke-virtual {p1}, Lxgw;->c()Lxhu;

    .line 166
    .line 167
    .line 168
    move-result-object p1

    .line 169
    check-cast p1, Lxij;

    .line 170
    .line 171
    const/16 p2, 0x169

    .line 172
    .line 173
    const-string p3, "SpeechRecognitionFactory.java"

    .line 174
    .line 175
    const-string v0, "com/google/android/apps/inputmethod/libs/voiceime/SpeechRecognitionFactory"

    .line 176
    .line 177
    const-string v1, "downloadPacksNow"

    .line 178
    .line 179
    invoke-interface {p1, v0, v1, p2, p3}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 180
    .line 181
    .line 182
    move-result-object p1

    .line 183
    check-cast p1, Lxij;

    .line 184
    .line 185
    const-string p2, "downloadPacksNow() triggered without a provider."

    .line 186
    .line 187
    invoke-interface {p1, p2}, Lxij;->t(Ljava/lang/String;)V

    .line 188
    .line 189
    .line 190
    :cond_2
    :goto_1
    const p1, 0x7f1403fd

    .line 191
    .line 192
    .line 193
    invoke-direct {p0, p1}, Lktb;->b(I)V

    .line 194
    .line 195
    .line 196
    goto :goto_2

    .line 197
    :cond_3
    const p3, 0x7f1403c0

    .line 198
    .line 199
    .line 200
    invoke-direct {p0, p3}, Lktb;->b(I)V

    .line 201
    .line 202
    .line 203
    const/4 p0, 0x1

    .line 204
    invoke-virtual {p1, p2, p0}, Lcgm;->q(IZ)V

    .line 205
    .line 206
    .line 207
    :cond_4
    :goto_2
    return-void
.end method
