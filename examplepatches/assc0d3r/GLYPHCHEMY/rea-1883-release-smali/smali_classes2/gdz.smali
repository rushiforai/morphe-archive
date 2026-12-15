.class public final Lgdz;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/AutoCloseable;
.implements Lomj;


# static fields
.field private static final d:Lxin;

.field private static final e:[Lomh;

.field private static volatile f:Lgdz;


# instance fields
.field public final a:Lfza;

.field public final b:Lqhw;

.field public c:Lycb;

.field private final g:Ljava/util/concurrent/Executor;

.field private h:Lfyv;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    const-string v0, "LangIdModelDownloader"

    .line 2
    .line 3
    invoke-static {v0}, Lxin;->i(Ljava/lang/String;)Lxin;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lgdz;->d:Lxin;

    .line 8
    .line 9
    const/4 v0, 0x2

    .line 10
    new-array v0, v0, [Lomh;

    .line 11
    .line 12
    const/4 v1, 0x0

    .line 13
    sget-object v2, Lgbn;->b:Lomh;

    .line 14
    .line 15
    aput-object v2, v0, v1

    .line 16
    .line 17
    const/4 v1, 0x1

    .line 18
    sget-object v2, Lgbn;->d:Lomh;

    .line 19
    .line 20
    aput-object v2, v0, v1

    .line 21
    .line 22
    sput-object v0, Lgdz;->e:[Lomh;

    .line 23
    .line 24
    return-void
.end method

.method private constructor <init>(Landroid/content/Context;)V
    .locals 4

    .line 1
    invoke-static {p1}, Lfyz;->a(Landroid/content/Context;)Lfza;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    iget-object v1, v1, Lnqa;->d:Lycf;

    .line 10
    .line 11
    invoke-static {}, Lqht;->b()Lqhw;

    .line 12
    .line 13
    .line 14
    move-result-object v2

    .line 15
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 16
    .line 17
    .line 18
    sget-object v3, Lfza;->a:Lfyv;

    .line 19
    .line 20
    iput-object v3, p0, Lgdz;->h:Lfyv;

    .line 21
    .line 22
    invoke-virtual {p1}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 23
    .line 24
    .line 25
    iput-object v0, p0, Lgdz;->a:Lfza;

    .line 26
    .line 27
    iput-object v1, p0, Lgdz;->g:Ljava/util/concurrent/Executor;

    .line 28
    .line 29
    iput-object v2, p0, Lgdz;->b:Lqhw;

    .line 30
    .line 31
    new-instance p0, Lfzs;

    .line 32
    .line 33
    const-string p1, "langid"

    .line 34
    .line 35
    invoke-direct {p0, p1}, Lfzs;-><init>(Ljava/lang/String;)V

    .line 36
    .line 37
    .line 38
    const/16 p1, 0x12c

    .line 39
    .line 40
    iput p1, p0, Lfzs;->e:I

    .line 41
    .line 42
    iput p1, p0, Lfzs;->f:I

    .line 43
    .line 44
    new-instance p1, Lfzt;

    .line 45
    .line 46
    invoke-direct {p1, p0}, Lfzt;-><init>(Lfzs;)V

    .line 47
    .line 48
    .line 49
    invoke-interface {v0, p1}, Lfza;->n(Lfzt;)V

    .line 50
    .line 51
    .line 52
    return-void
.end method

.method public static c()I
    .locals 1

    .line 1
    sget-object v0, Lgbn;->d:Lomh;

    .line 2
    .line 3
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Ljava/lang/Long;

    .line 8
    .line 9
    invoke-virtual {v0}, Ljava/lang/Long;->intValue()I

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    return v0
.end method

.method public static d(Landroid/content/Context;)Lgdz;
    .locals 2

    .line 1
    sget-object v0, Lgdz;->f:Lgdz;

    .line 2
    .line 3
    if-nez v0, :cond_1

    .line 4
    .line 5
    const-class v1, Lgdz;

    .line 6
    .line 7
    monitor-enter v1

    .line 8
    :try_start_0
    sget-object v0, Lgdz;->f:Lgdz;

    .line 9
    .line 10
    if-nez v0, :cond_0

    .line 11
    .line 12
    new-instance v0, Lgdz;

    .line 13
    .line 14
    invoke-direct {v0, p0}, Lgdz;-><init>(Landroid/content/Context;)V

    .line 15
    .line 16
    .line 17
    sget-object p0, Lgdz;->e:[Lomh;

    .line 18
    .line 19
    invoke-static {v0, p0}, Lomk;->k(Lomj;[Lomh;)V

    .line 20
    .line 21
    .line 22
    sput-object v0, Lgdz;->f:Lgdz;

    .line 23
    .line 24
    :cond_0
    monitor-exit v1

    .line 25
    goto :goto_1

    .line 26
    :goto_0
    monitor-exit v1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 27
    throw p0

    .line 28
    :catchall_0
    move-exception p0

    .line 29
    goto :goto_0

    .line 30
    :cond_1
    :goto_1
    return-object v0
.end method


# virtual methods
.method public final b()I
    .locals 1

    .line 1
    iget-object v0, p0, Lgdz;->h:Lfyv;

    .line 2
    .line 3
    invoke-virtual {v0}, Lfyv;->i()Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-nez v0, :cond_0

    .line 8
    .line 9
    iget-object v0, p0, Lgdz;->h:Lfyv;

    .line 10
    .line 11
    invoke-virtual {v0}, Lfyv;->d()Luld;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    if-eqz v0, :cond_0

    .line 16
    .line 17
    iget-object p0, p0, Lgdz;->h:Lfyv;

    .line 18
    .line 19
    invoke-virtual {p0}, Lfyv;->d()Luld;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    invoke-virtual {p0}, Luld;->a()I

    .line 24
    .line 25
    .line 26
    move-result p0

    .line 27
    goto :goto_0

    .line 28
    :cond_0
    const/4 p0, -0x1

    .line 29
    :goto_0
    return p0
.end method

.method public final close()V
    .locals 1

    .line 1
    iget-object v0, p0, Lgdz;->h:Lfyv;

    .line 2
    .line 3
    invoke-virtual {v0}, Lfyv;->close()V

    .line 4
    .line 5
    .line 6
    sget-object v0, Lfza;->a:Lfyv;

    .line 7
    .line 8
    iput-object v0, p0, Lgdz;->h:Lfyv;

    .line 9
    .line 10
    return-void
.end method

.method public final e()Lycb;
    .locals 5

    .line 1
    sget-object v0, Lgbn;->b:Lomh;

    .line 2
    .line 3
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Ljava/lang/String;

    .line 8
    .line 9
    invoke-static {}, Lgdz;->c()I

    .line 10
    .line 11
    .line 12
    move-result v1

    .line 13
    invoke-static {}, Lukh;->j()Lukg;

    .line 14
    .line 15
    .line 16
    move-result-object v2

    .line 17
    iput-object v0, v2, Lukg;->a:Ljava/lang/String;

    .line 18
    .line 19
    const/4 v0, 0x1

    .line 20
    invoke-virtual {v2, v0}, Lukg;->d(I)V

    .line 21
    .line 22
    .line 23
    invoke-virtual {v2}, Lukg;->a()Lukh;

    .line 24
    .line 25
    .line 26
    move-result-object v2

    .line 27
    iget-object v3, p0, Lgdz;->a:Lfza;

    .line 28
    .line 29
    const-string v4, "langid"

    .line 30
    .line 31
    invoke-interface {v3, v4, v1, v2}, Lfza;->i(Ljava/lang/String;ILukh;)Lycb;

    .line 32
    .line 33
    .line 34
    move-result-object v1

    .line 35
    sget-object v2, Lgbi;->l:Lgbi;

    .line 36
    .line 37
    invoke-static {}, Lgdz;->c()I

    .line 38
    .line 39
    .line 40
    move-result v3

    .line 41
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 42
    .line 43
    .line 44
    move-result-object v3

    .line 45
    new-array v0, v0, [Ljava/lang/Object;

    .line 46
    .line 47
    const/4 v4, 0x0

    .line 48
    aput-object v3, v0, v4

    .line 49
    .line 50
    iget-object v3, p0, Lgdz;->b:Lqhw;

    .line 51
    .line 52
    invoke-interface {v3, v2, v0}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 53
    .line 54
    .line 55
    new-instance v0, Lgab;

    .line 56
    .line 57
    const/16 v2, 0xa

    .line 58
    .line 59
    invoke-direct {v0, p0, v2}, Lgab;-><init>(Ljava/lang/Object;I)V

    .line 60
    .line 61
    .line 62
    iget-object v2, p0, Lgdz;->g:Ljava/util/concurrent/Executor;

    .line 63
    .line 64
    invoke-static {v1, v0, v2}, Lyab;->g(Lycb;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    .line 65
    .line 66
    .line 67
    move-result-object v0

    .line 68
    new-instance v1, Lgab;

    .line 69
    .line 70
    const/16 v3, 0x9

    .line 71
    .line 72
    invoke-direct {v1, p0, v3}, Lgab;-><init>(Ljava/lang/Object;I)V

    .line 73
    .line 74
    .line 75
    invoke-static {v0, v1, v2}, Lyab;->g(Lycb;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    .line 76
    .line 77
    .line 78
    move-result-object p0

    .line 79
    return-object p0
.end method

.method public final f(Ljava/lang/String;Z)Ljava/io/File;
    .locals 6

    .line 1
    iget-object v0, p0, Lgdz;->h:Lfyv;

    .line 2
    .line 3
    invoke-virtual {v0}, Lfyv;->i()Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-nez v0, :cond_0

    .line 8
    .line 9
    invoke-virtual {p0}, Lgdz;->b()I

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    invoke-static {}, Lgdz;->c()I

    .line 14
    .line 15
    .line 16
    move-result v1

    .line 17
    if-ne v0, v1, :cond_0

    .line 18
    .line 19
    iget-object p0, p0, Lgdz;->h:Lfyv;

    .line 20
    .line 21
    invoke-static {p1, p0}, Lrfl;->S(Ljava/lang/String;Lfyv;)Ljava/io/File;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    return-object p0

    .line 26
    :cond_0
    const/4 v0, 0x0

    .line 27
    const/4 v1, 0x0

    .line 28
    const/4 v2, 0x1

    .line 29
    :try_start_0
    iget-object v3, p0, Lgdz;->a:Lfza;

    .line 30
    .line 31
    const-string v4, "langid"

    .line 32
    .line 33
    invoke-interface {v3, v4}, Lfza;->f(Ljava/lang/String;)Lycb;

    .line 34
    .line 35
    .line 36
    move-result-object v3

    .line 37
    invoke-interface {v3}, Lycb;->get()Ljava/lang/Object;

    .line 38
    .line 39
    .line 40
    move-result-object v3

    .line 41
    check-cast v3, Lfyv;

    .line 42
    .line 43
    invoke-virtual {v3}, Lfyv;->i()Z

    .line 44
    .line 45
    .line 46
    move-result v4

    .line 47
    if-eqz v4, :cond_4

    .line 48
    .line 49
    invoke-virtual {v3}, Lfyv;->close()V

    .line 50
    .line 51
    .line 52
    sget-object p1, Lxsq;->b:Lxsq;

    .line 53
    .line 54
    if-eqz p2, :cond_3

    .line 55
    .line 56
    iget-object p1, p0, Lgdz;->c:Lycb;

    .line 57
    .line 58
    if-eqz p1, :cond_1

    .line 59
    .line 60
    invoke-interface {p1}, Lycb;->isDone()Z

    .line 61
    .line 62
    .line 63
    move-result p1

    .line 64
    if-nez p1, :cond_1

    .line 65
    .line 66
    sget-object p1, Lxsq;->c:Lxsq;

    .line 67
    .line 68
    goto :goto_1

    .line 69
    :cond_1
    iget-object p1, p0, Lgdz;->c:Lycb;

    .line 70
    .line 71
    if-nez p1, :cond_2

    .line 72
    .line 73
    sget-object p1, Lxsq;->d:Lxsq;

    .line 74
    .line 75
    goto :goto_0

    .line 76
    :cond_2
    sget-object p1, Lxsq;->e:Lxsq;

    .line 77
    .line 78
    :goto_0
    invoke-virtual {p0}, Lgdz;->e()Lycb;

    .line 79
    .line 80
    .line 81
    move-result-object p2

    .line 82
    iput-object p2, p0, Lgdz;->c:Lycb;

    .line 83
    .line 84
    :cond_3
    :goto_1
    iget-object p2, p0, Lgdz;->b:Lqhw;

    .line 85
    .line 86
    sget-object v3, Lgbi;->n:Lgbi;

    .line 87
    .line 88
    new-array v4, v2, [Ljava/lang/Object;

    .line 89
    .line 90
    aput-object p1, v4, v1

    .line 91
    .line 92
    invoke-interface {p2, v3, v4}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 93
    .line 94
    .line 95
    goto :goto_3

    .line 96
    :cond_4
    iput-object v3, p0, Lgdz;->h:Lfyv;

    .line 97
    .line 98
    invoke-static {p1, v3}, Lrfl;->S(Ljava/lang/String;Lfyv;)Ljava/io/File;

    .line 99
    .line 100
    .line 101
    move-result-object p0
    :try_end_0
    .catch Ljava/lang/InterruptedException; {:try_start_0 .. :try_end_0} :catch_1
    .catch Ljava/util/concurrent/ExecutionException; {:try_start_0 .. :try_end_0} :catch_0

    .line 102
    goto :goto_4

    .line 103
    :catch_0
    move-exception p1

    .line 104
    goto :goto_2

    .line 105
    :catch_1
    move-exception p1

    .line 106
    :goto_2
    sget-object p2, Lgdz;->d:Lxin;

    .line 107
    .line 108
    invoke-virtual {p2}, Lxgw;->c()Lxhu;

    .line 109
    .line 110
    .line 111
    move-result-object p2

    .line 112
    check-cast p2, Lxij;

    .line 113
    .line 114
    invoke-interface {p2, p1}, Lxij;->i(Ljava/lang/Throwable;)Lxhu;

    .line 115
    .line 116
    .line 117
    move-result-object p1

    .line 118
    check-cast p1, Lxij;

    .line 119
    .line 120
    const/16 p2, 0xc7

    .line 121
    .line 122
    const-string v3, "LanguageIdentifierSuperpacksManager.java"

    .line 123
    .line 124
    const-string v4, "com/google/android/apps/inputmethod/libs/delight5/langid/LanguageIdentifierSuperpacksManager"

    .line 125
    .line 126
    const-string v5, "getFile"

    .line 127
    .line 128
    invoke-interface {p1, v4, v5, p2, v3}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 129
    .line 130
    .line 131
    move-result-object p1

    .line 132
    check-cast p1, Lxij;

    .line 133
    .line 134
    const-string p2, "getModelPath(): Failed to get lang id model path."

    .line 135
    .line 136
    invoke-interface {p1, p2}, Lxij;->t(Ljava/lang/String;)V

    .line 137
    .line 138
    .line 139
    iget-object p0, p0, Lgdz;->b:Lqhw;

    .line 140
    .line 141
    sget-object p1, Lgbi;->n:Lgbi;

    .line 142
    .line 143
    new-array p2, v2, [Ljava/lang/Object;

    .line 144
    .line 145
    sget-object v2, Lxsq;->f:Lxsq;

    .line 146
    .line 147
    aput-object v2, p2, v1

    .line 148
    .line 149
    invoke-interface {p0, p1, p2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 150
    .line 151
    .line 152
    :goto_3
    move-object p0, v0

    .line 153
    :goto_4
    return-object p0
.end method

.method public final gI(Ljava/util/Set;)V
    .locals 0

    .line 1
    new-instance p1, Lgdy;

    .line 2
    .line 3
    invoke-direct {p1, p0}, Lgdy;-><init>(Lgdz;)V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Lgdz;->g:Ljava/util/concurrent/Executor;

    .line 7
    .line 8
    invoke-interface {p0, p1}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 9
    .line 10
    .line 11
    return-void
.end method
