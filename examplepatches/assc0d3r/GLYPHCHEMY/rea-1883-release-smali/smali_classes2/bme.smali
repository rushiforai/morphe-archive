.class public final Lbme;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lbaj;

.field public static final b:Ljava/util/concurrent/ExecutorService;

.field static final c:Ljava/lang/Object;

.field static final d:Lbar;


# direct methods
.method static constructor <clinit>()V
    .locals 9

    .line 1
    new-instance v0, Lbaj;

    .line 2
    .line 3
    const/16 v1, 0x10

    .line 4
    .line 5
    invoke-direct {v0, v1}, Lbaj;-><init>(I)V

    .line 6
    .line 7
    .line 8
    sput-object v0, Lbme;->a:Lbaj;

    .line 9
    .line 10
    new-instance v7, Lbmi;

    .line 11
    .line 12
    const/4 v8, 0x0

    .line 13
    invoke-direct {v7, v8}, Lbmi;-><init>(I)V

    .line 14
    .line 15
    .line 16
    new-instance v0, Ljava/util/concurrent/ThreadPoolExecutor;

    .line 17
    .line 18
    sget-object v5, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 19
    .line 20
    new-instance v6, Ljava/util/concurrent/LinkedBlockingDeque;

    .line 21
    .line 22
    invoke-direct {v6}, Ljava/util/concurrent/LinkedBlockingDeque;-><init>()V

    .line 23
    .line 24
    .line 25
    const/4 v1, 0x0

    .line 26
    const/4 v2, 0x1

    .line 27
    const-wide/16 v3, 0x2710

    .line 28
    .line 29
    invoke-direct/range {v0 .. v7}, Ljava/util/concurrent/ThreadPoolExecutor;-><init>(IIJLjava/util/concurrent/TimeUnit;Ljava/util/concurrent/BlockingQueue;Ljava/util/concurrent/ThreadFactory;)V

    .line 30
    .line 31
    .line 32
    const/4 v1, 0x1

    .line 33
    invoke-virtual {v0, v1}, Ljava/util/concurrent/ThreadPoolExecutor;->allowCoreThreadTimeOut(Z)V

    .line 34
    .line 35
    .line 36
    sput-object v0, Lbme;->b:Ljava/util/concurrent/ExecutorService;

    .line 37
    .line 38
    new-instance v0, Ljava/lang/Object;

    .line 39
    .line 40
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 41
    .line 42
    .line 43
    sput-object v0, Lbme;->c:Ljava/lang/Object;

    .line 44
    .line 45
    new-instance v0, Lbar;

    .line 46
    .line 47
    invoke-direct {v0, v8}, Lbar;-><init>(I)V

    .line 48
    .line 49
    .line 50
    sput-object v0, Lbme;->d:Lbar;

    .line 51
    .line 52
    return-void
.end method

.method public static a(Ljava/util/List;I)Ljava/lang/String;
    .locals 3

    .line 1
    new-instance v0, Ljava/lang/StringBuilder;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    .line 4
    .line 5
    .line 6
    const/4 v1, 0x0

    .line 7
    :goto_0
    invoke-interface {p0}, Ljava/util/List;->size()I

    .line 8
    .line 9
    .line 10
    move-result v2

    .line 11
    if-ge v1, v2, :cond_1

    .line 12
    .line 13
    invoke-interface {p0, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object v2

    .line 17
    check-cast v2, Lbma;

    .line 18
    .line 19
    iget-object v2, v2, Lbma;->i:Ljava/lang/String;

    .line 20
    .line 21
    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 22
    .line 23
    .line 24
    const/16 v2, 0x2d

    .line 25
    .line 26
    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 27
    .line 28
    .line 29
    invoke-virtual {v0, p1}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 30
    .line 31
    .line 32
    invoke-interface {p0}, Ljava/util/List;->size()I

    .line 33
    .line 34
    .line 35
    move-result v2

    .line 36
    add-int/lit8 v2, v2, -0x1

    .line 37
    .line 38
    if-ge v1, v2, :cond_0

    .line 39
    .line 40
    const/16 v2, 0x3b

    .line 41
    .line 42
    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 43
    .line 44
    .line 45
    :cond_0
    add-int/lit8 v1, v1, 0x1

    .line 46
    .line 47
    goto :goto_0

    .line 48
    :cond_1
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 49
    .line 50
    .line 51
    move-result-object p0

    .line 52
    return-object p0
.end method

.method public static b(Landroid/content/Context;Ljava/util/List;ILjava/util/concurrent/Executor;Lbxi;)Landroid/graphics/Typeface;
    .locals 5

    .line 1
    invoke-static {p1, p2}, Lbme;->a(Ljava/util/List;I)Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    sget-object v1, Lbme;->a:Lbaj;

    .line 6
    .line 7
    invoke-virtual {v1, v0}, Lbaj;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    move-result-object v1

    .line 11
    check-cast v1, Landroid/graphics/Typeface;

    .line 12
    .line 13
    if-eqz v1, :cond_0

    .line 14
    .line 15
    new-instance p0, Laekn;

    .line 16
    .line 17
    invoke-direct {p0, v1}, Laekn;-><init>(Landroid/graphics/Typeface;)V

    .line 18
    .line 19
    .line 20
    invoke-virtual {p4, p0}, Lbxi;->i(Laekn;)V

    .line 21
    .line 22
    .line 23
    goto :goto_2

    .line 24
    :cond_0
    new-instance v1, Lbmd;

    .line 25
    .line 26
    const/4 v2, 0x1

    .line 27
    invoke-direct {v1, p4, v2}, Lbmd;-><init>(Ljava/lang/Object;I)V

    .line 28
    .line 29
    .line 30
    sget-object p4, Lbme;->c:Ljava/lang/Object;

    .line 31
    .line 32
    monitor-enter p4

    .line 33
    :try_start_0
    sget-object v2, Lbme;->d:Lbar;

    .line 34
    .line 35
    invoke-virtual {v2, v0}, Lbar;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 36
    .line 37
    .line 38
    move-result-object v3

    .line 39
    check-cast v3, Ljava/util/ArrayList;

    .line 40
    .line 41
    const/4 v4, 0x0

    .line 42
    if-eqz v3, :cond_1

    .line 43
    .line 44
    invoke-virtual {v3, v1}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 45
    .line 46
    .line 47
    monitor-exit p4

    .line 48
    goto :goto_1

    .line 49
    :cond_1
    new-instance v3, Ljava/util/ArrayList;

    .line 50
    .line 51
    invoke-direct {v3}, Ljava/util/ArrayList;-><init>()V

    .line 52
    .line 53
    .line 54
    invoke-virtual {v3, v1}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 55
    .line 56
    .line 57
    invoke-virtual {v2, v0, v3}, Lbar;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 58
    .line 59
    .line 60
    monitor-exit p4
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 61
    new-instance p4, Lbmc;

    .line 62
    .line 63
    invoke-direct {p4, v0, p0, p1, p2}, Lbmc;-><init>(Ljava/lang/String;Landroid/content/Context;Ljava/util/List;I)V

    .line 64
    .line 65
    .line 66
    if-nez p3, :cond_2

    .line 67
    .line 68
    sget-object p3, Lbme;->b:Ljava/util/concurrent/ExecutorService;

    .line 69
    .line 70
    :cond_2
    new-instance p0, Lbmd;

    .line 71
    .line 72
    const/4 p1, 0x0

    .line 73
    invoke-direct {p0, v0, p1}, Lbmd;-><init>(Ljava/lang/Object;I)V

    .line 74
    .line 75
    .line 76
    invoke-static {}, Landroid/os/Looper;->myLooper()Landroid/os/Looper;

    .line 77
    .line 78
    .line 79
    move-result-object p1

    .line 80
    if-nez p1, :cond_3

    .line 81
    .line 82
    new-instance p1, Landroid/os/Handler;

    .line 83
    .line 84
    invoke-static {}, Landroid/os/Looper;->getMainLooper()Landroid/os/Looper;

    .line 85
    .line 86
    .line 87
    move-result-object p2

    .line 88
    invoke-direct {p1, p2}, Landroid/os/Handler;-><init>(Landroid/os/Looper;)V

    .line 89
    .line 90
    .line 91
    goto :goto_0

    .line 92
    :cond_3
    new-instance p1, Landroid/os/Handler;

    .line 93
    .line 94
    invoke-direct {p1}, Landroid/os/Handler;-><init>()V

    .line 95
    .line 96
    .line 97
    :goto_0
    new-instance p2, Lbmj;

    .line 98
    .line 99
    invoke-direct {p2, p1, p4, p0}, Lbmj;-><init>(Landroid/os/Handler;Ljava/util/concurrent/Callable;Lbmr;)V

    .line 100
    .line 101
    .line 102
    invoke-interface {p3, p2}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 103
    .line 104
    .line 105
    :goto_1
    move-object v1, v4

    .line 106
    :goto_2
    return-object v1

    .line 107
    :goto_3
    :try_start_1
    monitor-exit p4
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 108
    throw p0

    .line 109
    :catchall_0
    move-exception p0

    .line 110
    goto :goto_3
.end method

.method public static c(Ljava/lang/String;Landroid/content/Context;Ljava/util/List;I)Laekn;
    .locals 8

    .line 1
    const-string v0, "getFontSync"

    .line 2
    .line 3
    invoke-static {v0}, Lcii;->v(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    sget-object v0, Lbme;->a:Lbaj;

    .line 7
    .line 8
    invoke-virtual {v0, p0}, Lbaj;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    check-cast v0, Landroid/graphics/Typeface;

    .line 13
    .line 14
    if-eqz v0, :cond_0

    .line 15
    .line 16
    new-instance p0, Laekn;

    .line 17
    .line 18
    invoke-direct {p0, v0}, Laekn;-><init>(Landroid/graphics/Typeface;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 19
    .line 20
    .line 21
    goto/16 :goto_3

    .line 22
    .line 23
    :cond_0
    const/4 v0, 0x0

    .line 24
    :try_start_1
    invoke-static {p1, p2}, Lblz;->c(Landroid/content/Context;Ljava/util/List;)Lbmf;

    .line 25
    .line 26
    .line 27
    move-result-object p2
    :try_end_1
    .catch Landroid/content/pm/PackageManager$NameNotFoundException; {:try_start_1 .. :try_end_1} :catch_0
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 28
    :try_start_2
    iget v1, p2, Lbmf;->a:I

    .line 29
    .line 30
    const/4 v2, -0x3

    .line 31
    const/4 v3, 0x1

    .line 32
    if-eqz v1, :cond_1

    .line 33
    .line 34
    const/4 v1, -0x2

    .line 35
    goto :goto_1

    .line 36
    :cond_1
    invoke-virtual {p2}, Lbmf;->a()[Lbmg;

    .line 37
    .line 38
    .line 39
    move-result-object v1

    .line 40
    if-eqz v1, :cond_5

    .line 41
    .line 42
    array-length v4, v1

    .line 43
    if-eqz v4, :cond_5

    .line 44
    .line 45
    const/4 v5, 0x0

    .line 46
    move v6, v5

    .line 47
    :goto_0
    if-ge v6, v4, :cond_4

    .line 48
    .line 49
    aget-object v7, v1, v6

    .line 50
    .line 51
    iget v7, v7, Lbmg;->f:I

    .line 52
    .line 53
    if-eqz v7, :cond_3

    .line 54
    .line 55
    if-gez v7, :cond_2

    .line 56
    .line 57
    move v1, v2

    .line 58
    goto :goto_1

    .line 59
    :cond_2
    move v1, v7

    .line 60
    goto :goto_1

    .line 61
    :cond_3
    add-int/lit8 v6, v6, 0x1

    .line 62
    .line 63
    goto :goto_0

    .line 64
    :cond_4
    move v1, v5

    .line 65
    goto :goto_1

    .line 66
    :cond_5
    move v1, v3

    .line 67
    :goto_1
    if-eqz v1, :cond_6

    .line 68
    .line 69
    new-instance p0, Laekn;

    .line 70
    .line 71
    invoke-direct {p0, v1, v0, v0}, Laekn;-><init>(I[B[B)V

    .line 72
    .line 73
    .line 74
    goto :goto_3

    .line 75
    :cond_6
    iget-object v1, p2, Lbmf;->b:Ljava/util/List;

    .line 76
    .line 77
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 78
    .line 79
    .line 80
    move-result v4

    .line 81
    if-le v4, v3, :cond_7

    .line 82
    .line 83
    sget v3, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 84
    .line 85
    const/16 v4, 0x1d

    .line 86
    .line 87
    if-lt v3, v4, :cond_7

    .line 88
    .line 89
    sget-object p2, Lblc;->a:Lblk;

    .line 90
    .line 91
    const-string p2, "TypefaceCompat.createFromFontInfoWithFallback"

    .line 92
    .line 93
    invoke-static {p2}, Lcii;->v(Ljava/lang/String;)V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 94
    .line 95
    .line 96
    :try_start_3
    sget-object p2, Lblc;->a:Lblk;

    .line 97
    .line 98
    invoke-virtual {p2, p1, v1, p3}, Lblk;->g(Landroid/content/Context;Ljava/util/List;I)Landroid/graphics/Typeface;

    .line 99
    .line 100
    .line 101
    move-result-object p1
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 102
    :try_start_4
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 103
    .line 104
    .line 105
    goto :goto_2

    .line 106
    :catchall_0
    move-exception p0

    .line 107
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 108
    .line 109
    .line 110
    throw p0

    .line 111
    :cond_7
    invoke-virtual {p2}, Lbmf;->a()[Lbmg;

    .line 112
    .line 113
    .line 114
    move-result-object p2

    .line 115
    invoke-static {p1, p2, p3}, Lblc;->e(Landroid/content/Context;[Lbmg;I)Landroid/graphics/Typeface;

    .line 116
    .line 117
    .line 118
    move-result-object p1

    .line 119
    :goto_2
    if-eqz p1, :cond_8

    .line 120
    .line 121
    sget-object p2, Lbme;->a:Lbaj;

    .line 122
    .line 123
    invoke-virtual {p2, p0, p1}, Lbaj;->c(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 124
    .line 125
    .line 126
    new-instance p0, Laekn;

    .line 127
    .line 128
    invoke-direct {p0, p1}, Laekn;-><init>(Landroid/graphics/Typeface;)V

    .line 129
    .line 130
    .line 131
    goto :goto_3

    .line 132
    :cond_8
    new-instance p0, Laekn;

    .line 133
    .line 134
    invoke-direct {p0, v2, v0, v0}, Laekn;-><init>(I[B[B)V

    .line 135
    .line 136
    .line 137
    goto :goto_3

    .line 138
    :catch_0
    new-instance p0, Laekn;

    .line 139
    .line 140
    const/4 p1, -0x1

    .line 141
    invoke-direct {p0, p1, v0, v0}, Laekn;-><init>(I[B[B)V
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_1

    .line 142
    .line 143
    .line 144
    :goto_3
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 145
    .line 146
    .line 147
    return-object p0

    .line 148
    :catchall_1
    move-exception p0

    .line 149
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 150
    .line 151
    .line 152
    throw p0
.end method
