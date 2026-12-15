.class public final Lovp;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lovj;
.implements Lomj;


# static fields
.field public static final b:Lxhg;


# instance fields
.field public final c:Lqbo;

.field public final d:Ljava/util/concurrent/ExecutorService;

.field final e:Lj$/util/Optional;

.field public final f:Ljava/lang/Object;

.field public final g:Ljava/util/Map;

.field public h:Lj$/time/Instant;

.field public final i:Lqhw;

.field public j:Lybv;

.field private final k:Z


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/genai/prompts/PromptDownloadManagerImpl"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lovp;->b:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Lqhw;Landroid/content/Context;Lj$/util/Optional;Ljava/util/concurrent/ExecutorService;)V
    .locals 2

    .line 1
    invoke-static {p2}, Lslh;->b(Landroid/content/Context;)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 6
    .line 7
    .line 8
    new-instance v1, Ljava/lang/Object;

    .line 9
    .line 10
    invoke-direct {v1}, Ljava/lang/Object;-><init>()V

    .line 11
    .line 12
    .line 13
    iput-object v1, p0, Lovp;->f:Ljava/lang/Object;

    .line 14
    .line 15
    new-instance v1, Ljava/util/WeakHashMap;

    .line 16
    .line 17
    invoke-direct {v1}, Ljava/util/WeakHashMap;-><init>()V

    .line 18
    .line 19
    .line 20
    iput-object v1, p0, Lovp;->g:Ljava/util/Map;

    .line 21
    .line 22
    sget-object v1, Lybx;->a:Lycb;

    .line 23
    .line 24
    invoke-static {v1}, Lybv;->v(Lycb;)Lybv;

    .line 25
    .line 26
    .line 27
    move-result-object v1

    .line 28
    iput-object v1, p0, Lovp;->j:Lybv;

    .line 29
    .line 30
    const/4 v1, 0x0

    .line 31
    iput-object v1, p0, Lovp;->h:Lj$/time/Instant;

    .line 32
    .line 33
    invoke-static {p2}, Lqbo;->a(Landroid/content/Context;)Lqbo;

    .line 34
    .line 35
    .line 36
    move-result-object p2

    .line 37
    iput-object p2, p0, Lovp;->c:Lqbo;

    .line 38
    .line 39
    iput-object p4, p0, Lovp;->d:Ljava/util/concurrent/ExecutorService;

    .line 40
    .line 41
    iput-object p3, p0, Lovp;->e:Lj$/util/Optional;

    .line 42
    .line 43
    iput-object p1, p0, Lovp;->i:Lqhw;

    .line 44
    .line 45
    iput-boolean v0, p0, Lovp;->k:Z

    .line 46
    .line 47
    if-eqz v0, :cond_0

    .line 48
    .line 49
    const/16 p1, 0xc

    .line 50
    .line 51
    new-array p1, p1, [Lomh;

    .line 52
    .line 53
    const/4 p2, 0x0

    .line 54
    sget-object p3, Loum;->X:Lomh;

    .line 55
    .line 56
    aput-object p3, p1, p2

    .line 57
    .line 58
    const/4 p2, 0x1

    .line 59
    sget-object p3, Loum;->Y:Lomh;

    .line 60
    .line 61
    aput-object p3, p1, p2

    .line 62
    .line 63
    const/4 p2, 0x2

    .line 64
    sget-object p3, Loum;->ab:Lomh;

    .line 65
    .line 66
    aput-object p3, p1, p2

    .line 67
    .line 68
    const/4 p2, 0x3

    .line 69
    sget-object p3, Loum;->k:Lomh;

    .line 70
    .line 71
    aput-object p3, p1, p2

    .line 72
    .line 73
    const/4 p2, 0x4

    .line 74
    sget-object p3, Loum;->J:Lomh;

    .line 75
    .line 76
    aput-object p3, p1, p2

    .line 77
    .line 78
    const/4 p2, 0x5

    .line 79
    sget-object p3, Loum;->ac:Lomh;

    .line 80
    .line 81
    aput-object p3, p1, p2

    .line 82
    .line 83
    const/4 p2, 0x6

    .line 84
    sget-object p3, Loum;->Z:Lomh;

    .line 85
    .line 86
    aput-object p3, p1, p2

    .line 87
    .line 88
    const/4 p2, 0x7

    .line 89
    sget-object p3, Loum;->aa:Lomh;

    .line 90
    .line 91
    aput-object p3, p1, p2

    .line 92
    .line 93
    const/16 p2, 0x8

    .line 94
    .line 95
    sget-object p3, Loum;->l:Lomh;

    .line 96
    .line 97
    aput-object p3, p1, p2

    .line 98
    .line 99
    const/16 p2, 0x9

    .line 100
    .line 101
    sget-object p3, Loum;->m:Lomh;

    .line 102
    .line 103
    aput-object p3, p1, p2

    .line 104
    .line 105
    const/16 p2, 0xa

    .line 106
    .line 107
    sget-object p3, Loum;->n:Lomh;

    .line 108
    .line 109
    aput-object p3, p1, p2

    .line 110
    .line 111
    const/16 p2, 0xb

    .line 112
    .line 113
    sget-object p3, Loum;->ad:Lomh;

    .line 114
    .line 115
    aput-object p3, p1, p2

    .line 116
    .line 117
    invoke-static {p0, p1}, Lomk;->k(Lomj;[Lomh;)V

    .line 118
    .line 119
    .line 120
    :cond_0
    return-void
.end method

.method public static g(Lqib;)Ljava/lang/String;
    .locals 2

    .line 1
    invoke-interface {p0}, Lqib;->a()Lj$/time/Duration;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    if-eqz p0, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0}, Lj$/time/Duration;->toMillis()J

    .line 8
    .line 9
    .line 10
    move-result-wide v0

    .line 11
    new-instance p0, Ljava/lang/StringBuilder;

    .line 12
    .line 13
    invoke-direct {p0}, Ljava/lang/StringBuilder;-><init>()V

    .line 14
    .line 15
    .line 16
    invoke-virtual {p0, v0, v1}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    .line 17
    .line 18
    .line 19
    const-string v0, " ms"

    .line 20
    .line 21
    invoke-virtual {p0, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 22
    .line 23
    .line 24
    invoke-virtual {p0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 25
    .line 26
    .line 27
    move-result-object p0

    .line 28
    goto :goto_0

    .line 29
    :cond_0
    const-string p0, "[not-sampled]"

    .line 30
    .line 31
    :goto_0
    return-object p0
.end method

.method public static h(Louq;Ljava/lang/String;)Ljava/lang/String;
    .locals 2

    .line 1
    sget-object v0, Lovp;->a:Lwze;

    .line 2
    .line 3
    invoke-virtual {v0, p0}, Lwze;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Ljava/lang/String;

    .line 8
    .line 9
    const/4 v0, 0x2

    .line 10
    new-array v0, v0, [Ljava/lang/Object;

    .line 11
    .line 12
    const/4 v1, 0x0

    .line 13
    aput-object p0, v0, v1

    .line 14
    .line 15
    const/4 p0, 0x1

    .line 16
    aput-object p1, v0, p0

    .line 17
    .line 18
    const-string p0, "writing_tools.prompt.%s.%s.en.txt"

    .line 19
    .line 20
    invoke-static {p0, v0}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    return-object p0
.end method

.method private final i(Ltwi;Ljava/lang/String;)Lovo;
    .locals 9

    .line 1
    iget-object v0, p1, Ltwi;->h:Laaxu;

    .line 2
    .line 3
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    const-string v7, "PromptDownloadManagerImpl.java"

    .line 8
    .line 9
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 10
    .line 11
    .line 12
    move-result v1

    .line 13
    if-eqz v1, :cond_2

    .line 14
    .line 15
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 16
    .line 17
    .line 18
    move-result-object v1

    .line 19
    check-cast v1, Ltwh;

    .line 20
    .line 21
    iget-object v2, v1, Ltwh;->c:Ljava/lang/String;

    .line 22
    .line 23
    invoke-virtual {p2, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 24
    .line 25
    .line 26
    move-result v2

    .line 27
    if-nez v2, :cond_0

    .line 28
    .line 29
    iget-object v1, v1, Ltwh;->c:Ljava/lang/String;

    .line 30
    .line 31
    goto :goto_0

    .line 32
    :cond_0
    iget-object p1, p0, Lovp;->c:Lqbo;

    .line 33
    .line 34
    invoke-virtual {p1, v1}, Lqbo;->k(Ltwh;)Ljava/io/File;

    .line 35
    .line 36
    .line 37
    move-result-object v3

    .line 38
    if-eqz v3, :cond_1

    .line 39
    .line 40
    invoke-virtual {v3}, Ljava/io/File;->exists()Z

    .line 41
    .line 42
    .line 43
    move-result p1

    .line 44
    if-eqz p1, :cond_1

    .line 45
    .line 46
    iget-object p0, p0, Lovp;->i:Lqhw;

    .line 47
    .line 48
    sget-object p1, Lota;->W:Lota;

    .line 49
    .line 50
    invoke-interface {p0, p1}, Lqhw;->e(Lqif;)Lqib;

    .line 51
    .line 52
    .line 53
    move-result-object p0

    .line 54
    :try_start_0
    invoke-static {v3}, Lxku;->L(Ljava/io/File;)[B

    .line 55
    .line 56
    .line 57
    move-result-object p1

    .line 58
    invoke-interface {p0}, Lqib;->b()V

    .line 59
    .line 60
    .line 61
    sget-object p2, Lovp;->b:Lxhg;

    .line 62
    .line 63
    invoke-virtual {p2}, Lxgw;->b()Lxhu;

    .line 64
    .line 65
    .line 66
    move-result-object p2

    .line 67
    check-cast p2, Lxhd;

    .line 68
    .line 69
    const-string v0, "com/google/android/libraries/inputmethod/genai/prompts/PromptDownloadManagerImpl"

    .line 70
    .line 71
    const-string v1, "readFileContent"

    .line 72
    .line 73
    const/16 v2, 0x1f7

    .line 74
    .line 75
    invoke-interface {p2, v0, v1, v2, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 76
    .line 77
    .line 78
    move-result-object p2

    .line 79
    check-cast p2, Lxhd;

    .line 80
    .line 81
    const-string v0, "WTv2: prompt downloads: readFileContent took %s"

    .line 82
    .line 83
    invoke-static {p0}, Lovp;->g(Lqib;)Ljava/lang/String;

    .line 84
    .line 85
    .line 86
    move-result-object v1

    .line 87
    invoke-interface {p2, v0, v1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 88
    .line 89
    .line 90
    new-instance p2, Lovo;

    .line 91
    .line 92
    invoke-static {p1}, Lj$/util/Optional;->of(Ljava/lang/Object;)Lj$/util/Optional;

    .line 93
    .line 94
    .line 95
    move-result-object p1

    .line 96
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 97
    .line 98
    .line 99
    move-result-object v0

    .line 100
    invoke-direct {p2, p1, v0}, Lovo;-><init>(Lj$/util/Optional;Lj$/util/Optional;)V
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0

    .line 101
    .line 102
    .line 103
    goto :goto_1

    .line 104
    :catch_0
    move-exception v0

    .line 105
    move-object p1, v0

    .line 106
    move-object v8, p1

    .line 107
    invoke-interface {p0}, Lqib;->b()V

    .line 108
    .line 109
    .line 110
    sget-object p0, Lovp;->b:Lxhg;

    .line 111
    .line 112
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 113
    .line 114
    .line 115
    move-result-object v1

    .line 116
    const-string v2, "WTv2: prompt downloads: Failed to read prompt file: %s"

    .line 117
    .line 118
    const/16 v6, 0x1fc

    .line 119
    .line 120
    const-string v4, "com/google/android/libraries/inputmethod/genai/prompts/PromptDownloadManagerImpl"

    .line 121
    .line 122
    const-string v5, "readFileContent"

    .line 123
    .line 124
    invoke-static/range {v1 .. v8}, La;->cl(Lxhu;Ljava/lang/String;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 125
    .line 126
    .line 127
    sget-object p0, Lxrw;->c:Lxrw;

    .line 128
    .line 129
    invoke-static {p0}, Lovo;->a(Lxrw;)Lovo;

    .line 130
    .line 131
    .line 132
    move-result-object p2

    .line 133
    goto :goto_1

    .line 134
    :cond_1
    iget-object p0, v1, Ltwh;->c:Ljava/lang/String;

    .line 135
    .line 136
    sget-object p0, Lxrw;->b:Lxrw;

    .line 137
    .line 138
    invoke-static {p0}, Lovo;->a(Lxrw;)Lovo;

    .line 139
    .line 140
    .line 141
    move-result-object p2

    .line 142
    goto :goto_1

    .line 143
    :cond_2
    iget-object p0, p1, Ltwi;->h:Laaxu;

    .line 144
    .line 145
    invoke-static {p0}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 146
    .line 147
    .line 148
    move-result-object p0

    .line 149
    new-instance p1, Lovl;

    .line 150
    .line 151
    const/4 p2, 0x0

    .line 152
    invoke-direct {p1, p2}, Lovl;-><init>(I)V

    .line 153
    .line 154
    .line 155
    invoke-interface {p0, p1}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 156
    .line 157
    .line 158
    move-result-object p0

    .line 159
    sget-object p1, Lwwd;->a:Lj$/util/stream/Collector;

    .line 160
    .line 161
    invoke-interface {p0, p1}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 162
    .line 163
    .line 164
    sget-object p0, Lxrw;->d:Lxrw;

    .line 165
    .line 166
    invoke-static {p0}, Lovo;->a(Lxrw;)Lovo;

    .line 167
    .line 168
    .line 169
    move-result-object p2

    .line 170
    :goto_1
    return-object p2
.end method

.method private final j(Louq;Ljava/lang/String;)Lycb;
    .locals 9

    .line 1
    sget-object v0, Loum;->X:Lomh;

    .line 2
    .line 3
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Ljava/lang/Boolean;

    .line 8
    .line 9
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    if-nez v0, :cond_0

    .line 14
    .line 15
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    invoke-static {p0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    goto :goto_0

    .line 24
    :cond_0
    sget-object v0, Loum;->ab:Lomh;

    .line 25
    .line 26
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 27
    .line 28
    .line 29
    move-result-object v0

    .line 30
    move-object v5, v0

    .line 31
    check-cast v5, Ljava/lang/String;

    .line 32
    .line 33
    invoke-static {p1, p2}, Lovp;->h(Louq;Ljava/lang/String;)Ljava/lang/String;

    .line 34
    .line 35
    .line 36
    move-result-object v4

    .line 37
    iget-object v0, p0, Lovp;->i:Lqhw;

    .line 38
    .line 39
    sget-object v1, Lota;->U:Lota;

    .line 40
    .line 41
    invoke-interface {v0, v1}, Lqhw;->e(Lqif;)Lqib;

    .line 42
    .line 43
    .line 44
    move-result-object v7

    .line 45
    iget-object v0, p0, Lovp;->c:Lqbo;

    .line 46
    .line 47
    invoke-virtual {v0, v5}, Lqbo;->g(Ljava/lang/String;)Lycb;

    .line 48
    .line 49
    .line 50
    move-result-object v0

    .line 51
    invoke-static {v0}, Lybv;->v(Lycb;)Lybv;

    .line 52
    .line 53
    .line 54
    move-result-object v8

    .line 55
    new-instance v0, Lhzd;

    .line 56
    .line 57
    const/16 v6, 0xb

    .line 58
    .line 59
    move-object v1, p0

    .line 60
    move-object v2, p1

    .line 61
    move-object v3, p2

    .line 62
    invoke-direct/range {v0 .. v6}, Lhzd;-><init>(Lovp;Louq;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;I)V

    .line 63
    .line 64
    .line 65
    iget-object p0, v1, Lovp;->d:Ljava/util/concurrent/ExecutorService;

    .line 66
    .line 67
    invoke-virtual {v8, v0, p0}, Lybv;->x(Lyah;Ljava/util/concurrent/Executor;)Lybv;

    .line 68
    .line 69
    .line 70
    move-result-object p1

    .line 71
    new-instance p2, Lnme;

    .line 72
    .line 73
    const/16 v0, 0x13

    .line 74
    .line 75
    invoke-direct {p2, v7, v0}, Lnme;-><init>(Ljava/lang/Object;I)V

    .line 76
    .line 77
    .line 78
    invoke-virtual {p1, p2, p0}, Lxzq;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 79
    .line 80
    .line 81
    move-object p0, p1

    .line 82
    :goto_0
    return-object p0
.end method


# virtual methods
.method public final b(Louq;Ljava/lang/String;)Lycb;
    .locals 1

    .line 1
    invoke-virtual {p1}, Louq;->name()Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    invoke-direct {p0, p1, p2}, Lovp;->j(Louq;Ljava/lang/String;)Lycb;

    .line 5
    .line 6
    .line 7
    move-result-object p1

    .line 8
    invoke-static {p1}, Lybv;->v(Lycb;)Lybv;

    .line 9
    .line 10
    .line 11
    move-result-object p1

    .line 12
    new-instance p2, Losu;

    .line 13
    .line 14
    const/16 v0, 0xa

    .line 15
    .line 16
    invoke-direct {p2, v0}, Losu;-><init>(I)V

    .line 17
    .line 18
    .line 19
    iget-object p0, p0, Lovp;->d:Ljava/util/concurrent/ExecutorService;

    .line 20
    .line 21
    invoke-virtual {p1, p2, p0}, Lybv;->w(Lwqz;Ljava/util/concurrent/Executor;)Lybv;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    return-object p0
.end method

.method public final c(Louq;Ljava/lang/String;Laayo;)Lycb;
    .locals 7

    .line 1
    invoke-virtual {p1}, Louq;->name()Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    invoke-direct {p0, p1, p2}, Lovp;->j(Louq;Ljava/lang/String;)Lycb;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    invoke-static {v0}, Lybv;->v(Lycb;)Lybv;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    new-instance v1, Ljan;

    .line 13
    .line 14
    const/4 v6, 0x4

    .line 15
    move-object v2, p0

    .line 16
    move-object v4, p1

    .line 17
    move-object v5, p2

    .line 18
    move-object v3, p3

    .line 19
    invoke-direct/range {v1 .. v6}, Ljan;-><init>(Lovp;Laayo;Louq;Ljava/lang/String;I)V

    .line 20
    .line 21
    .line 22
    iget-object p0, v2, Lovp;->d:Ljava/util/concurrent/ExecutorService;

    .line 23
    .line 24
    invoke-virtual {v0, v1, p0}, Lybv;->w(Lwqz;Ljava/util/concurrent/Executor;)Lybv;

    .line 25
    .line 26
    .line 27
    move-result-object p0

    .line 28
    return-object p0
.end method

.method public final d(Lovi;Ljava/util/concurrent/Executor;)V
    .locals 1

    .line 1
    iget-object v0, p0, Lovp;->f:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    iget-object p0, p0, Lovp;->g:Ljava/util/Map;

    .line 5
    .line 6
    invoke-interface {p0, p1, p2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 7
    .line 8
    .line 9
    monitor-exit v0

    .line 10
    return-void

    .line 11
    :goto_0
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 12
    throw p0

    .line 13
    :catchall_0
    move-exception p0

    .line 14
    goto :goto_0
.end method

.method public final e()Lybv;
    .locals 8

    .line 1
    sget-object v0, Loum;->X:Lomh;

    .line 2
    .line 3
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Ljava/lang/Boolean;

    .line 8
    .line 9
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    iget-boolean v1, p0, Lovp;->k:Z

    .line 14
    .line 15
    const-string v2, "PromptDownloadManagerImpl.java"

    .line 16
    .line 17
    if-eqz v1, :cond_3

    .line 18
    .line 19
    if-eqz v0, :cond_3

    .line 20
    .line 21
    iget-object v0, p0, Lovp;->f:Ljava/lang/Object;

    .line 22
    .line 23
    monitor-enter v0

    .line 24
    :try_start_0
    iget-object v1, p0, Lovp;->j:Lybv;

    .line 25
    .line 26
    invoke-virtual {v1}, Lxzq;->isDone()Z

    .line 27
    .line 28
    .line 29
    move-result v3

    .line 30
    if-nez v3, :cond_0

    .line 31
    .line 32
    invoke-static {v1}, Lxku;->aj(Lycb;)Lycb;

    .line 33
    .line 34
    .line 35
    move-result-object p0

    .line 36
    invoke-static {p0}, Lybv;->v(Lycb;)Lybv;

    .line 37
    .line 38
    .line 39
    move-result-object p0

    .line 40
    monitor-exit v0

    .line 41
    return-object p0

    .line 42
    :cond_0
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 43
    .line 44
    .line 45
    move-result-object v1

    .line 46
    iget-object v3, p0, Lovp;->h:Lj$/time/Instant;

    .line 47
    .line 48
    const/4 v4, 0x0

    .line 49
    if-eqz v3, :cond_1

    .line 50
    .line 51
    invoke-virtual {v1, v3}, Lj$/time/Instant;->isBefore(Lj$/time/Instant;)Z

    .line 52
    .line 53
    .line 54
    move-result v5

    .line 55
    if-eqz v5, :cond_1

    .line 56
    .line 57
    sget-object v3, Lovp;->b:Lxhg;

    .line 58
    .line 59
    invoke-virtual {v3}, Lxgw;->d()Lxhu;

    .line 60
    .line 61
    .line 62
    move-result-object v3

    .line 63
    check-cast v3, Lxhd;

    .line 64
    .line 65
    const-string v5, "com/google/android/libraries/inputmethod/genai/prompts/PromptDownloadManagerImpl"

    .line 66
    .line 67
    const-string v6, "refreshPromptTemplates"

    .line 68
    .line 69
    const/16 v7, 0xe1

    .line 70
    .line 71
    invoke-interface {v3, v5, v6, v7, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 72
    .line 73
    .line 74
    move-result-object v2

    .line 75
    check-cast v2, Lxhd;

    .line 76
    .line 77
    const-string v3, "WTv2: clock moved backwards, resetting lastRefreshTime."

    .line 78
    .line 79
    invoke-interface {v2, v3}, Lxhd;->t(Ljava/lang/String;)V

    .line 80
    .line 81
    .line 82
    iput-object v4, p0, Lovp;->h:Lj$/time/Instant;

    .line 83
    .line 84
    move-object v3, v4

    .line 85
    :cond_1
    sget-object v2, Loum;->ad:Lomh;

    .line 86
    .line 87
    invoke-interface {v2}, Lomh;->g()Ljava/lang/Object;

    .line 88
    .line 89
    .line 90
    move-result-object v2

    .line 91
    check-cast v2, Ljava/lang/Long;

    .line 92
    .line 93
    invoke-virtual {v2}, Ljava/lang/Long;->longValue()J

    .line 94
    .line 95
    .line 96
    move-result-wide v5

    .line 97
    invoke-static {v5, v6}, Lj$/time/Duration;->ofMinutes(J)Lj$/time/Duration;

    .line 98
    .line 99
    .line 100
    move-result-object v2

    .line 101
    if-eqz v3, :cond_2

    .line 102
    .line 103
    invoke-static {v3, v1}, Lj$/time/Duration;->between(Lj$/time/temporal/Temporal;Lj$/time/temporal/Temporal;)Lj$/time/Duration;

    .line 104
    .line 105
    .line 106
    move-result-object v5

    .line 107
    invoke-virtual {v5, v2}, Lj$/time/Duration;->compareTo(Lj$/time/Duration;)I

    .line 108
    .line 109
    .line 110
    move-result v2

    .line 111
    if-gez v2, :cond_2

    .line 112
    .line 113
    invoke-static {v3, v1}, Lj$/time/Duration;->between(Lj$/time/temporal/Temporal;Lj$/time/temporal/Temporal;)Lj$/time/Duration;

    .line 114
    .line 115
    .line 116
    sget-object p0, Lybx;->a:Lycb;

    .line 117
    .line 118
    invoke-static {p0}, Lybv;->v(Lycb;)Lybv;

    .line 119
    .line 120
    .line 121
    move-result-object p0

    .line 122
    monitor-exit v0

    .line 123
    goto :goto_1

    .line 124
    :cond_2
    iget-object v1, p0, Lovp;->e:Lj$/util/Optional;

    .line 125
    .line 126
    invoke-virtual {v1}, Lj$/util/Optional;->isPresent()Z

    .line 127
    .line 128
    .line 129
    iget-object v2, p0, Lovp;->i:Lqhw;

    .line 130
    .line 131
    sget-object v3, Lota;->V:Lota;

    .line 132
    .line 133
    invoke-interface {v2, v3}, Lqhw;->e(Lqif;)Lqib;

    .line 134
    .line 135
    .line 136
    move-result-object v2

    .line 137
    sget-object v3, Loum;->ab:Lomh;

    .line 138
    .line 139
    invoke-interface {v3}, Lomh;->g()Ljava/lang/Object;

    .line 140
    .line 141
    .line 142
    move-result-object v3

    .line 143
    check-cast v3, Ljava/lang/String;

    .line 144
    .line 145
    iget-object v5, p0, Lovp;->c:Lqbo;

    .line 146
    .line 147
    invoke-virtual {v1}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 148
    .line 149
    .line 150
    move-result-object v1

    .line 151
    check-cast v1, Lmmo;

    .line 152
    .line 153
    iget-object v5, v5, Lqbo;->i:Ltyt;

    .line 154
    .line 155
    invoke-virtual {v1, v5}, Lmmo;->a(Ltyt;)Lycb;

    .line 156
    .line 157
    .line 158
    move-result-object v1

    .line 159
    invoke-static {v1}, Lybv;->v(Lycb;)Lybv;

    .line 160
    .line 161
    .line 162
    move-result-object v1

    .line 163
    new-instance v5, Llbd;

    .line 164
    .line 165
    const/4 v6, 0x6

    .line 166
    invoke-direct {v5, p0, v3, v6, v4}, Llbd;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 167
    .line 168
    .line 169
    iget-object v4, p0, Lovp;->d:Ljava/util/concurrent/ExecutorService;

    .line 170
    .line 171
    invoke-virtual {v1, v5, v4}, Lybv;->x(Lyah;Ljava/util/concurrent/Executor;)Lybv;

    .line 172
    .line 173
    .line 174
    move-result-object v1

    .line 175
    new-instance v5, Losu;

    .line 176
    .line 177
    const/16 v6, 0x9

    .line 178
    .line 179
    invoke-direct {v5, v6}, Losu;-><init>(I)V

    .line 180
    .line 181
    .line 182
    invoke-virtual {v1, v5, v4}, Lybv;->w(Lwqz;Ljava/util/concurrent/Executor;)Lybv;

    .line 183
    .line 184
    .line 185
    move-result-object v1

    .line 186
    iput-object v1, p0, Lovp;->j:Lybv;

    .line 187
    .line 188
    new-instance v5, Lovn;

    .line 189
    .line 190
    const/4 v6, 0x0

    .line 191
    invoke-direct {v5, p0, v2, v3, v6}, Lovn;-><init>(Lovp;Lqib;Ljava/lang/String;I)V

    .line 192
    .line 193
    .line 194
    invoke-static {v1, v5, v4}, Lxku;->au(Lycb;Lybn;Ljava/util/concurrent/Executor;)V

    .line 195
    .line 196
    .line 197
    iget-object p0, p0, Lovp;->j:Lybv;

    .line 198
    .line 199
    invoke-static {p0}, Lxku;->aj(Lycb;)Lycb;

    .line 200
    .line 201
    .line 202
    move-result-object p0

    .line 203
    invoke-static {p0}, Lybv;->v(Lycb;)Lybv;

    .line 204
    .line 205
    .line 206
    move-result-object p0

    .line 207
    monitor-exit v0

    .line 208
    goto :goto_1

    .line 209
    :goto_0
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 210
    throw p0

    .line 211
    :catchall_0
    move-exception p0

    .line 212
    goto :goto_0

    .line 213
    :cond_3
    sget-object p0, Lybx;->a:Lycb;

    .line 214
    .line 215
    invoke-static {p0}, Lybv;->v(Lycb;)Lybv;

    .line 216
    .line 217
    .line 218
    move-result-object p0

    .line 219
    :goto_1
    return-object p0
.end method

.method public final f(Ltwi;Louq;Ljava/lang/String;Ljava/lang/String;Z)Lj$/util/Optional;
    .locals 8

    .line 1
    const-string v0, "readPromptFileFromGroup"

    .line 2
    .line 3
    const-string v1, "com/google/android/libraries/inputmethod/genai/prompts/PromptDownloadManagerImpl"

    .line 4
    .line 5
    const-string v2, "PromptDownloadManagerImpl.java"

    .line 6
    .line 7
    if-nez p1, :cond_0

    .line 8
    .line 9
    sget-object p0, Lovp;->b:Lxhg;

    .line 10
    .line 11
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    check-cast p0, Lxhd;

    .line 16
    .line 17
    const/16 p1, 0x1c6

    .line 18
    .line 19
    invoke-interface {p0, v1, v0, p1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    check-cast p0, Lxhd;

    .line 24
    .line 25
    const-string p1, "WTv2: prompt downloads: group is not available."

    .line 26
    .line 27
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 28
    .line 29
    .line 30
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 31
    .line 32
    .line 33
    move-result-object p0

    .line 34
    return-object p0

    .line 35
    :cond_0
    invoke-direct {p0, p1, p4}, Lovp;->i(Ltwi;Ljava/lang/String;)Lovo;

    .line 36
    .line 37
    .line 38
    move-result-object v3

    .line 39
    iget-object v4, v3, Lovo;->a:Lj$/util/Optional;

    .line 40
    .line 41
    invoke-virtual {v4}, Lj$/util/Optional;->isPresent()Z

    .line 42
    .line 43
    .line 44
    move-result v5

    .line 45
    if-eqz v5, :cond_1

    .line 46
    .line 47
    move-object p0, v4

    .line 48
    return-object p0

    .line 49
    :cond_1
    sget-object v4, Lovp;->b:Lxhg;

    .line 50
    .line 51
    invoke-virtual {v4}, Lxgw;->d()Lxhu;

    .line 52
    .line 53
    .line 54
    move-result-object v5

    .line 55
    check-cast v5, Lxhd;

    .line 56
    .line 57
    const/16 v6, 0x1ce

    .line 58
    .line 59
    invoke-interface {v5, v1, v0, v6, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 60
    .line 61
    .line 62
    move-result-object v5

    .line 63
    check-cast v5, Lxhd;

    .line 64
    .line 65
    const-string v6, "WTv2: prompt downloads: could not read file %s, attempting fallback."

    .line 66
    .line 67
    invoke-interface {v5, v6, p4}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 68
    .line 69
    .line 70
    invoke-virtual {p2}, Louq;->ordinal()I

    .line 71
    .line 72
    .line 73
    move-result p2

    .line 74
    packed-switch p2, :pswitch_data_0

    .line 75
    .line 76
    .line 77
    new-instance p0, Ljava/lang/RuntimeException;

    .line 78
    .line 79
    const/4 p1, 0x0

    .line 80
    invoke-direct {p0, p1, p1}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 81
    .line 82
    .line 83
    throw p0

    .line 84
    :pswitch_0
    sget-object p2, Lovh;->d:Lovh;

    .line 85
    .line 86
    invoke-static {p2}, Lj$/util/Optional;->of(Ljava/lang/Object;)Lj$/util/Optional;

    .line 87
    .line 88
    .line 89
    move-result-object p2

    .line 90
    goto :goto_0

    .line 91
    :pswitch_1
    sget-object p2, Lovh;->c:Lovh;

    .line 92
    .line 93
    invoke-static {p2}, Lj$/util/Optional;->of(Ljava/lang/Object;)Lj$/util/Optional;

    .line 94
    .line 95
    .line 96
    move-result-object p2

    .line 97
    goto :goto_0

    .line 98
    :pswitch_2
    sget-object p2, Lovh;->b:Lovh;

    .line 99
    .line 100
    invoke-static {p2}, Lj$/util/Optional;->of(Ljava/lang/Object;)Lj$/util/Optional;

    .line 101
    .line 102
    .line 103
    move-result-object p2

    .line 104
    goto :goto_0

    .line 105
    :pswitch_3
    sget-object p2, Lovh;->a:Lovh;

    .line 106
    .line 107
    invoke-static {p2}, Lj$/util/Optional;->of(Ljava/lang/Object;)Lj$/util/Optional;

    .line 108
    .line 109
    .line 110
    move-result-object p2

    .line 111
    goto :goto_0

    .line 112
    :pswitch_4
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 113
    .line 114
    .line 115
    move-result-object p2

    .line 116
    :goto_0
    new-instance v5, Lici;

    .line 117
    .line 118
    const/4 v6, 0x6

    .line 119
    invoke-direct {v5, p3, v6}, Lici;-><init>(Ljava/lang/Object;I)V

    .line 120
    .line 121
    .line 122
    invoke-virtual {p2}, Lj$/util/Optional;->isPresent()Z

    .line 123
    .line 124
    .line 125
    move-result p3

    .line 126
    const/4 v6, 0x0

    .line 127
    const/4 v7, 0x1

    .line 128
    if-ne v7, p3, :cond_2

    .line 129
    .line 130
    invoke-virtual {p2}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 131
    .line 132
    .line 133
    move-result-object p2

    .line 134
    iget-object p3, v5, Lici;->a:Ljava/lang/Object;

    .line 135
    .line 136
    check-cast p2, Lovh;

    .line 137
    .line 138
    iget-object p2, p2, Lovh;->e:Ljava/lang/String;

    .line 139
    .line 140
    new-array v5, v7, [Ljava/lang/Object;

    .line 141
    .line 142
    aput-object p3, v5, v6

    .line 143
    .line 144
    invoke-static {p2, v5}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 145
    .line 146
    .line 147
    move-result-object p2

    .line 148
    invoke-static {p2}, Lj$/util/Optional;->ofNullable(Ljava/lang/Object;)Lj$/util/Optional;

    .line 149
    .line 150
    .line 151
    move-result-object p2

    .line 152
    :cond_2
    invoke-virtual {p2}, Lj$/util/Optional;->isPresent()Z

    .line 153
    .line 154
    .line 155
    move-result p3

    .line 156
    if-eqz p3, :cond_4

    .line 157
    .line 158
    invoke-virtual {p2}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 159
    .line 160
    .line 161
    move-result-object p3

    .line 162
    check-cast p3, Ljava/lang/String;

    .line 163
    .line 164
    invoke-direct {p0, p1, p3}, Lovp;->i(Ltwi;Ljava/lang/String;)Lovo;

    .line 165
    .line 166
    .line 167
    move-result-object p3

    .line 168
    iget-object p3, p3, Lovo;->a:Lj$/util/Optional;

    .line 169
    .line 170
    invoke-virtual {p3}, Lj$/util/Optional;->isPresent()Z

    .line 171
    .line 172
    .line 173
    move-result v5

    .line 174
    if-eqz v5, :cond_3

    .line 175
    .line 176
    move-object p0, p3

    .line 177
    goto :goto_1

    .line 178
    :cond_3
    invoke-virtual {v4}, Lxgw;->d()Lxhu;

    .line 179
    .line 180
    .line 181
    move-result-object p3

    .line 182
    check-cast p3, Lxhd;

    .line 183
    .line 184
    const/16 v4, 0x1d6

    .line 185
    .line 186
    invoke-interface {p3, v1, v0, v4, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 187
    .line 188
    .line 189
    move-result-object p3

    .line 190
    check-cast p3, Lxhd;

    .line 191
    .line 192
    invoke-virtual {p2}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 193
    .line 194
    .line 195
    move-result-object p2

    .line 196
    const-string v0, "WTv2: prompt downloads: could not read legacy file %s."

    .line 197
    .line 198
    invoke-interface {p3, v0, p2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 199
    .line 200
    .line 201
    :cond_4
    if-eqz p5, :cond_5

    .line 202
    .line 203
    iget-object p2, v3, Lovo;->b:Lj$/util/Optional;

    .line 204
    .line 205
    invoke-virtual {p2}, Lj$/util/Optional;->isPresent()Z

    .line 206
    .line 207
    .line 208
    move-result p3

    .line 209
    if-eqz p3, :cond_5

    .line 210
    .line 211
    iget-object p0, p0, Lovp;->i:Lqhw;

    .line 212
    .line 213
    sget-object p3, Louz;->o:Louz;

    .line 214
    .line 215
    invoke-virtual {p2}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 216
    .line 217
    .line 218
    move-result-object p2

    .line 219
    const/4 p5, 0x3

    .line 220
    new-array p5, p5, [Ljava/lang/Object;

    .line 221
    .line 222
    aput-object p2, p5, v6

    .line 223
    .line 224
    iget-object p1, p1, Ltwi;->c:Ljava/lang/String;

    .line 225
    .line 226
    aput-object p1, p5, v7

    .line 227
    .line 228
    const/4 p1, 0x2

    .line 229
    aput-object p4, p5, p1

    .line 230
    .line 231
    invoke-interface {p0, p3, p5}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 232
    .line 233
    .line 234
    :cond_5
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 235
    .line 236
    .line 237
    move-result-object p0

    .line 238
    :goto_1
    return-object p0

    .line 239
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
        :pswitch_4
        :pswitch_4
    .end packed-switch
.end method

.method public final gI(Ljava/util/Set;)V
    .locals 2

    .line 1
    iget-object p1, p0, Lovp;->f:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter p1

    .line 4
    const/4 v0, 0x0

    .line 5
    :try_start_0
    iput-object v0, p0, Lovp;->h:Lj$/time/Instant;

    .line 6
    .line 7
    monitor-exit p1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 8
    invoke-virtual {p0}, Lovp;->e()Lybv;

    .line 9
    .line 10
    .line 11
    move-result-object p1

    .line 12
    new-instance v0, Lfli;

    .line 13
    .line 14
    const/16 v1, 0x10

    .line 15
    .line 16
    invoke-direct {v0, p0, v1}, Lfli;-><init>(Lovp;I)V

    .line 17
    .line 18
    .line 19
    iget-object p0, p0, Lovp;->d:Ljava/util/concurrent/ExecutorService;

    .line 20
    .line 21
    invoke-static {p1, v0, p0}, Lxku;->au(Lycb;Lybn;Ljava/util/concurrent/Executor;)V

    .line 22
    .line 23
    .line 24
    return-void

    .line 25
    :goto_0
    :try_start_1
    monitor-exit p1
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 26
    throw p0

    .line 27
    :catchall_0
    move-exception p0

    .line 28
    goto :goto_0
.end method
