.class public final Lgey;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lomh;

.field public static final b:Lomh;

.field public static final c:Lomh;

.field public static final d:Lomh;

.field public static final e:Lomh;

.field public static final f:Lomh;

.field public static final g:Lomh;

.field public static final h:Lomh;

.field public static final i:Lomh;

.field public static final j:Lxin;

.field private static final t:Lxaf;

.field private static volatile u:Lgey;


# instance fields
.field public final k:Landroid/content/Context;

.field public final l:Lfza;

.field public final m:Lqhw;

.field public final n:Lgep;

.field public final o:Ljava/lang/Object;

.field public final p:Lyce;

.field public q:Lfyv;

.field public final r:Ljava/util/concurrent/atomic/AtomicBoolean;

.field public final s:Lomj;

.field private final v:Lphq;


# direct methods
.method static constructor <clinit>()V
    .locals 9

    .line 1
    const-string v0, "delight_metadata_uri"

    .line 2
    .line 3
    const-string v1, "https://www.gstatic.com/android/keyboard/dictionarypack/2026092222/metadata.json"

    .line 4
    .line 5
    invoke-static {v0, v1}, Lomk;->e(Ljava/lang/String;Ljava/lang/String;)Lomh;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    sput-object v0, Lgey;->a:Lomh;

    .line 10
    .line 11
    const-string v0, "delight_latest_metadata_version"

    .line 12
    .line 13
    const-wide/32 v1, 0x78c3fcf8

    .line 14
    .line 15
    .line 16
    invoke-static {v0, v1, v2}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 17
    .line 18
    .line 19
    move-result-object v0

    .line 20
    sput-object v0, Lgey;->b:Lomh;

    .line 21
    .line 22
    const-string v0, "delight_overrides_metadata_uri"

    .line 23
    .line 24
    const-string v1, ""

    .line 25
    .line 26
    invoke-static {v0, v1}, Lomk;->e(Ljava/lang/String;Ljava/lang/String;)Lomh;

    .line 27
    .line 28
    .line 29
    move-result-object v4

    .line 30
    sput-object v4, Lgey;->c:Lomh;

    .line 31
    .line 32
    const-string v0, "delight_latest_overrides_metadata_version"

    .line 33
    .line 34
    const-wide/16 v2, -0x1

    .line 35
    .line 36
    invoke-static {v0, v2, v3}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 37
    .line 38
    .line 39
    move-result-object v5

    .line 40
    sput-object v5, Lgey;->d:Lomh;

    .line 41
    .line 42
    const-string v0, "pk_delight_overrides_metadata_uri"

    .line 43
    .line 44
    invoke-static {v0, v1}, Lomk;->e(Ljava/lang/String;Ljava/lang/String;)Lomh;

    .line 45
    .line 46
    .line 47
    move-result-object v6

    .line 48
    sput-object v6, Lgey;->e:Lomh;

    .line 49
    .line 50
    const-string v0, "pk_delight_latest_overrides_metadata_version"

    .line 51
    .line 52
    invoke-static {v0, v2, v3}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 53
    .line 54
    .line 55
    move-result-object v7

    .line 56
    sput-object v7, Lgey;->f:Lomh;

    .line 57
    .line 58
    const-string v0, "delight_overrides_metadata_restricted_multilingual"

    .line 59
    .line 60
    invoke-static {v0, v1}, Lomk;->e(Ljava/lang/String;Ljava/lang/String;)Lomh;

    .line 61
    .line 62
    .line 63
    move-result-object v0

    .line 64
    sput-object v0, Lgey;->g:Lomh;

    .line 65
    .line 66
    const-string v8, "delight_apps_metadata_uri"

    .line 67
    .line 68
    invoke-static {v8, v1}, Lomk;->e(Ljava/lang/String;Ljava/lang/String;)Lomh;

    .line 69
    .line 70
    .line 71
    move-result-object v1

    .line 72
    sput-object v1, Lgey;->h:Lomh;

    .line 73
    .line 74
    const-string v8, "delight_apps_metadata_version"

    .line 75
    .line 76
    invoke-static {v8, v2, v3}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 77
    .line 78
    .line 79
    move-result-object v3

    .line 80
    sput-object v3, Lgey;->i:Lomh;

    .line 81
    .line 82
    const/4 v2, 0x1

    .line 83
    new-array v8, v2, [Lomh;

    .line 84
    .line 85
    const/4 v2, 0x0

    .line 86
    aput-object v0, v8, v2

    .line 87
    .line 88
    move-object v2, v1

    .line 89
    invoke-static/range {v2 .. v8}, Lxaf;->u(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;[Ljava/lang/Object;)Lxaf;

    .line 90
    .line 91
    .line 92
    move-result-object v0

    .line 93
    sput-object v0, Lgey;->t:Lxaf;

    .line 94
    .line 95
    const-string v0, "SuperDelight"

    .line 96
    .line 97
    invoke-static {v0}, Lxin;->i(Ljava/lang/String;)Lxin;

    .line 98
    .line 99
    .line 100
    move-result-object v0

    .line 101
    sput-object v0, Lgey;->j:Lxin;

    .line 102
    .line 103
    return-void
.end method

.method private constructor <init>(Landroid/content/Context;)V
    .locals 9

    .line 1
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    iget-object v0, v0, Lnqa;->b:Lycf;

    .line 6
    .line 7
    sget v1, Lfyz;->a:I

    .line 8
    .line 9
    sget-object v1, Lfza;->b:Lnik;

    .line 10
    .line 11
    new-instance v2, Lfdr;

    .line 12
    .line 13
    const/16 v3, 0x9

    .line 14
    .line 15
    invoke-direct {v2, p1, v3}, Lfdr;-><init>(Ljava/lang/Object;I)V

    .line 16
    .line 17
    .line 18
    invoke-virtual {v1, v2}, Lnik;->a(Lwsj;)Ljava/lang/Object;

    .line 19
    .line 20
    .line 21
    move-result-object v1

    .line 22
    check-cast v1, Lfza;

    .line 23
    .line 24
    invoke-static {p1}, Lpiq;->F(Landroid/content/Context;)Lpiq;

    .line 25
    .line 26
    .line 27
    move-result-object v2

    .line 28
    sget v3, Lqht;->a:I

    .line 29
    .line 30
    sget-object v3, Lqhw;->e:Ljava/util/concurrent/atomic/AtomicReference;

    .line 31
    .line 32
    invoke-virtual {v3}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 33
    .line 34
    .line 35
    move-result-object v3

    .line 36
    check-cast v3, Lqhw;

    .line 37
    .line 38
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 39
    .line 40
    .line 41
    new-instance v4, Ljava/lang/Object;

    .line 42
    .line 43
    invoke-direct {v4}, Ljava/lang/Object;-><init>()V

    .line 44
    .line 45
    .line 46
    iput-object v4, p0, Lgey;->o:Ljava/lang/Object;

    .line 47
    .line 48
    new-instance v4, Levm;

    .line 49
    .line 50
    const/4 v5, 0x5

    .line 51
    invoke-direct {v4, p0, v5}, Levm;-><init>(Lgey;I)V

    .line 52
    .line 53
    .line 54
    iput-object v4, p0, Lgey;->s:Lomj;

    .line 55
    .line 56
    iput-object p1, p0, Lgey;->k:Landroid/content/Context;

    .line 57
    .line 58
    iput-object v0, p0, Lgey;->p:Lyce;

    .line 59
    .line 60
    iput-object v1, p0, Lgey;->l:Lfza;

    .line 61
    .line 62
    iput-object v3, p0, Lgey;->m:Lqhw;

    .line 63
    .line 64
    iput-object v2, p0, Lgey;->v:Lphq;

    .line 65
    .line 66
    sget-object v2, Lgey;->t:Lxaf;

    .line 67
    .line 68
    sget-object v5, Lomk;->a:Lomh;

    .line 69
    .line 70
    sget-object v5, Lomq;->a:Lomq;

    .line 71
    .line 72
    invoke-virtual {v5, v4, v2}, Lomq;->n(Lomj;Ljava/util/Collection;)V

    .line 73
    .line 74
    .line 75
    sget-object v2, Lfza;->a:Lfyv;

    .line 76
    .line 77
    iput-object v2, p0, Lgey;->q:Lfyv;

    .line 78
    .line 79
    new-instance v2, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 80
    .line 81
    const/4 v4, 0x0

    .line 82
    invoke-direct {v2, v4}, Ljava/util/concurrent/atomic/AtomicBoolean;-><init>(Z)V

    .line 83
    .line 84
    .line 85
    iput-object v2, p0, Lgey;->r:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 86
    .line 87
    new-instance v2, Lgep;

    .line 88
    .line 89
    invoke-direct {v2, p1, v3, v1, v0}, Lgep;-><init>(Landroid/content/Context;Lqhw;Lfza;Ljava/util/concurrent/Executor;)V

    .line 90
    .line 91
    .line 92
    iput-object v2, p0, Lgey;->n:Lgep;

    .line 93
    .line 94
    new-instance p0, Lgff;

    .line 95
    .line 96
    sget-object v4, Lskp;->b:Lskp;

    .line 97
    .line 98
    invoke-direct {p0, p1, v4, v0, v3}, Lgff;-><init>(Landroid/content/Context;Lskp;Lyce;Lqhw;)V

    .line 99
    .line 100
    .line 101
    new-instance v5, Lgfd;

    .line 102
    .line 103
    invoke-direct {v5, p1, v4, v0, v3}, Lgfd;-><init>(Landroid/content/Context;Lskp;Lyce;Lqhw;)V

    .line 104
    .line 105
    .line 106
    new-instance v6, Lfzs;

    .line 107
    .line 108
    const-string v7, "delight_overrides"

    .line 109
    .line 110
    invoke-direct {v6, v7}, Lfzs;-><init>(Ljava/lang/String;)V

    .line 111
    .line 112
    .line 113
    new-instance v7, Lget;

    .line 114
    .line 115
    invoke-direct {v7, v3}, Lget;-><init>(Lqhw;)V

    .line 116
    .line 117
    .line 118
    iput-object v7, v6, Lfzs;->b:Luho;

    .line 119
    .line 120
    iput-object p0, v6, Lfzs;->d:Lult;

    .line 121
    .line 122
    const/16 v7, 0x12c

    .line 123
    .line 124
    iput v7, v6, Lfzs;->e:I

    .line 125
    .line 126
    iput v7, v6, Lfzs;->f:I

    .line 127
    .line 128
    new-instance v8, Lfzt;

    .line 129
    .line 130
    invoke-direct {v8, v6}, Lfzt;-><init>(Lfzs;)V

    .line 131
    .line 132
    .line 133
    invoke-interface {v1, v8}, Lfza;->n(Lfzt;)V

    .line 134
    .line 135
    .line 136
    new-instance v6, Lfzs;

    .line 137
    .line 138
    const-string v8, "bundled_delight"

    .line 139
    .line 140
    invoke-direct {v6, v8}, Lfzs;-><init>(Ljava/lang/String;)V

    .line 141
    .line 142
    .line 143
    new-instance v8, Lger;

    .line 144
    .line 145
    invoke-direct {v8, p1, v3}, Lger;-><init>(Landroid/content/Context;Lqhw;)V

    .line 146
    .line 147
    .line 148
    iput-object v8, v6, Lfzs;->b:Luho;

    .line 149
    .line 150
    iput-object p0, v6, Lfzs;->d:Lult;

    .line 151
    .line 152
    invoke-virtual {v6, v5}, Lfzs;->a(Lulk;)V

    .line 153
    .line 154
    .line 155
    new-instance v5, Lgfb;

    .line 156
    .line 157
    invoke-direct {v5, p1, v4, v0, v3}, Lgfb;-><init>(Landroid/content/Context;Lskp;Lyce;Lqhw;)V

    .line 158
    .line 159
    .line 160
    invoke-virtual {v6, v5}, Lfzs;->a(Lulk;)V

    .line 161
    .line 162
    .line 163
    const/16 p1, 0x1f4

    .line 164
    .line 165
    iput p1, v6, Lfzs;->e:I

    .line 166
    .line 167
    iput p1, v6, Lfzs;->f:I

    .line 168
    .line 169
    new-instance p1, Lfzt;

    .line 170
    .line 171
    invoke-direct {p1, v6}, Lfzt;-><init>(Lfzs;)V

    .line 172
    .line 173
    .line 174
    invoke-interface {v1, p1}, Lfza;->n(Lfzt;)V

    .line 175
    .line 176
    .line 177
    iget-object p1, v2, Lgep;->b:Lfza;

    .line 178
    .line 179
    new-instance v0, Lfzs;

    .line 180
    .line 181
    const-string v1, "delight_apps"

    .line 182
    .line 183
    invoke-direct {v0, v1}, Lfzs;-><init>(Ljava/lang/String;)V

    .line 184
    .line 185
    .line 186
    new-instance v1, Lgen;

    .line 187
    .line 188
    iget-object v2, v2, Lgep;->c:Lqhw;

    .line 189
    .line 190
    invoke-direct {v1, v2}, Lget;-><init>(Lqhw;)V

    .line 191
    .line 192
    .line 193
    iput-object v1, v0, Lfzs;->b:Luho;

    .line 194
    .line 195
    iput-object p0, v0, Lfzs;->d:Lult;

    .line 196
    .line 197
    iput v7, v0, Lfzs;->e:I

    .line 198
    .line 199
    iput v7, v0, Lfzs;->f:I

    .line 200
    .line 201
    new-instance p0, Lfzt;

    .line 202
    .line 203
    invoke-direct {p0, v0}, Lfzt;-><init>(Lfzs;)V

    .line 204
    .line 205
    .line 206
    invoke-interface {p1, p0}, Lfza;->n(Lfzt;)V

    .line 207
    .line 208
    .line 209
    return-void
.end method

.method public static b(Landroid/content/Context;)Lgey;
    .locals 2

    .line 1
    sget-object v0, Lgey;->u:Lgey;

    .line 2
    .line 3
    if-nez v0, :cond_1

    .line 4
    .line 5
    const-class v1, Lgey;

    .line 6
    .line 7
    monitor-enter v1

    .line 8
    :try_start_0
    sget-object v0, Lgey;->u:Lgey;

    .line 9
    .line 10
    if-nez v0, :cond_0

    .line 11
    .line 12
    new-instance v0, Lgey;

    .line 13
    .line 14
    invoke-virtual {p0}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    invoke-direct {v0, p0}, Lgey;-><init>(Landroid/content/Context;)V

    .line 19
    .line 20
    .line 21
    sput-object v0, Lgey;->u:Lgey;

    .line 22
    .line 23
    :cond_0
    monitor-exit v1

    .line 24
    goto :goto_1

    .line 25
    :goto_0
    monitor-exit v1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 26
    throw p0

    .line 27
    :catchall_0
    move-exception p0

    .line 28
    goto :goto_0

    .line 29
    :cond_1
    :goto_1
    return-object v0
.end method


# virtual methods
.method public final a()Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;
    .locals 0

    .line 1
    iget-object p0, p0, Lgey;->k:Landroid/content/Context;

    .line 2
    .line 3
    invoke-static {p0}, Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;->g(Landroid/content/Context;)Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method protected final c(Ljava/lang/String;ILukh;)Lycb;
    .locals 0

    .line 1
    iget-object p0, p0, Lgey;->l:Lfza;

    .line 2
    .line 3
    invoke-interface {p0, p1, p2, p3}, Lfza;->i(Ljava/lang/String;ILukh;)Lycb;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final d(Lycb;Ljava/lang/String;)V
    .locals 4

    .line 1
    invoke-static {p1}, Lybv;->v(Lycb;)Lybv;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    new-instance v0, Lgev;

    .line 6
    .line 7
    const/4 v1, 0x0

    .line 8
    invoke-direct {v0, v1}, Lgev;-><init>(I)V

    .line 9
    .line 10
    .line 11
    iget-object v2, p0, Lgey;->p:Lyce;

    .line 12
    .line 13
    const-class v3, Ljava/lang/Exception;

    .line 14
    .line 15
    invoke-virtual {p1, v3, v0, v2}, Lybv;->t(Ljava/lang/Class;Lwqz;Ljava/util/concurrent/Executor;)Lybv;

    .line 16
    .line 17
    .line 18
    move-result-object p1

    .line 19
    new-instance v0, Lfyd;

    .line 20
    .line 21
    const/4 v3, 0x4

    .line 22
    invoke-direct {v0, p0, p2, v3}, Lfyd;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 23
    .line 24
    .line 25
    invoke-virtual {p1, v0, v2}, Lybv;->x(Lyah;Ljava/util/concurrent/Executor;)Lybv;

    .line 26
    .line 27
    .line 28
    move-result-object p1

    .line 29
    new-instance v0, Lgex;

    .line 30
    .line 31
    invoke-direct {v0, p0, p2, v1}, Lgex;-><init>(Lgey;Ljava/lang/String;I)V

    .line 32
    .line 33
    .line 34
    new-instance p0, Lybp;

    .line 35
    .line 36
    invoke-direct {p0, p1, v0}, Lybp;-><init>(Lycb;Lybn;)V

    .line 37
    .line 38
    .line 39
    invoke-interface {p1, p0, v2}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 40
    .line 41
    .line 42
    return-void
.end method

.method public final e()V
    .locals 18

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    sget-object v0, Lgey;->j:Lxin;

    .line 4
    .line 5
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 6
    .line 7
    .line 8
    move-result-object v2

    .line 9
    check-cast v2, Lxij;

    .line 10
    .line 11
    const/16 v3, 0x15e

    .line 12
    .line 13
    const-string v4, "com/google/android/apps/inputmethod/libs/delight5/superpacks/SuperDelightManager"

    .line 14
    .line 15
    const-string v5, "initializeOverridesSuperpacks"

    .line 16
    .line 17
    const-string v6, "SuperDelightManager.java"

    .line 18
    .line 19
    invoke-interface {v2, v4, v5, v3, v6}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 20
    .line 21
    .line 22
    move-result-object v2

    .line 23
    check-cast v2, Lxij;

    .line 24
    .line 25
    const-string v3, "initializeOverridesSuperpacks()"

    .line 26
    .line 27
    invoke-interface {v2, v3}, Lxij;->t(Ljava/lang/String;)V

    .line 28
    .line 29
    .line 30
    sget-object v2, Lgey;->e:Lomh;

    .line 31
    .line 32
    invoke-interface {v2}, Lomh;->g()Ljava/lang/Object;

    .line 33
    .line 34
    .line 35
    move-result-object v3

    .line 36
    check-cast v3, Ljava/lang/String;

    .line 37
    .line 38
    invoke-virtual {v3}, Ljava/lang/String;->isEmpty()Z

    .line 39
    .line 40
    .line 41
    move-result v3

    .line 42
    const/4 v7, 0x0

    .line 43
    const/4 v8, 0x1

    .line 44
    if-nez v3, :cond_0

    .line 45
    .line 46
    iget-object v3, v1, Lgey;->k:Landroid/content/Context;

    .line 47
    .line 48
    invoke-static {v3}, Lrfl;->p(Landroid/content/Context;)Z

    .line 49
    .line 50
    .line 51
    move-result v3

    .line 52
    if-eqz v3, :cond_0

    .line 53
    .line 54
    move v3, v8

    .line 55
    goto :goto_0

    .line 56
    :cond_0
    move v3, v7

    .line 57
    :goto_0
    if-eqz v3, :cond_1

    .line 58
    .line 59
    invoke-interface {v2}, Lomh;->g()Ljava/lang/Object;

    .line 60
    .line 61
    .line 62
    move-result-object v2

    .line 63
    check-cast v2, Ljava/lang/String;

    .line 64
    .line 65
    sget-object v3, Lgey;->f:Lomh;

    .line 66
    .line 67
    invoke-interface {v3}, Lomh;->g()Ljava/lang/Object;

    .line 68
    .line 69
    .line 70
    move-result-object v3

    .line 71
    check-cast v3, Ljava/lang/Long;

    .line 72
    .line 73
    invoke-virtual {v3}, Ljava/lang/Long;->intValue()I

    .line 74
    .line 75
    .line 76
    move-result v3

    .line 77
    goto :goto_1

    .line 78
    :cond_1
    sget-object v2, Lgey;->c:Lomh;

    .line 79
    .line 80
    invoke-interface {v2}, Lomh;->g()Ljava/lang/Object;

    .line 81
    .line 82
    .line 83
    move-result-object v2

    .line 84
    check-cast v2, Ljava/lang/String;

    .line 85
    .line 86
    sget-object v3, Lgey;->d:Lomh;

    .line 87
    .line 88
    invoke-interface {v3}, Lomh;->g()Ljava/lang/Object;

    .line 89
    .line 90
    .line 91
    move-result-object v3

    .line 92
    check-cast v3, Ljava/lang/Long;

    .line 93
    .line 94
    invoke-virtual {v3}, Ljava/lang/Long;->intValue()I

    .line 95
    .line 96
    .line 97
    move-result v3

    .line 98
    :goto_1
    ushr-int/lit8 v9, v3, 0x1f

    .line 99
    .line 100
    invoke-static {v2}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 101
    .line 102
    .line 103
    move-result v10

    .line 104
    const-string v11, "delight_overrides"

    .line 105
    .line 106
    if-eq v9, v10, :cond_2

    .line 107
    .line 108
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 109
    .line 110
    .line 111
    move-result-object v9

    .line 112
    check-cast v9, Lxij;

    .line 113
    .line 114
    const/16 v10, 0x16d

    .line 115
    .line 116
    invoke-interface {v9, v4, v5, v10, v6}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 117
    .line 118
    .line 119
    move-result-object v5

    .line 120
    check-cast v5, Lxij;

    .line 121
    .line 122
    const-string v9, "SuperDelightManager#initializeOverridesSuperpacks(): version %d may be negative if and only if URI \"%s\" is empty, ignoring"

    .line 123
    .line 124
    invoke-interface {v5, v9, v3, v2}, Lxij;->B(Ljava/lang/String;ILjava/lang/Object;)V

    .line 125
    .line 126
    .line 127
    const/4 v2, -0x1

    .line 128
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 129
    .line 130
    .line 131
    move-result-object v2

    .line 132
    new-instance v3, Lybx;

    .line 133
    .line 134
    invoke-direct {v3, v2}, Lybx;-><init>(Ljava/lang/Object;)V

    .line 135
    .line 136
    .line 137
    goto :goto_3

    .line 138
    :cond_2
    if-gez v3, :cond_3

    .line 139
    .line 140
    iget-object v2, v1, Lgey;->l:Lfza;

    .line 141
    .line 142
    invoke-interface {v2, v11}, Lfza;->g(Ljava/lang/String;)Lycb;

    .line 143
    .line 144
    .line 145
    move-result-object v2

    .line 146
    new-instance v3, Lfxv;

    .line 147
    .line 148
    const/16 v5, 0x8

    .line 149
    .line 150
    invoke-direct {v3, v1, v5}, Lfxv;-><init>(Ljava/lang/Object;I)V

    .line 151
    .line 152
    .line 153
    iget-object v5, v1, Lgey;->p:Lyce;

    .line 154
    .line 155
    sget v9, Lyab;->c:I

    .line 156
    .line 157
    new-instance v9, Lxzz;

    .line 158
    .line 159
    invoke-direct {v9, v2, v3}, Lxzz;-><init>(Lycb;Lyah;)V

    .line 160
    .line 161
    .line 162
    invoke-static {v5, v9}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 163
    .line 164
    .line 165
    move-result-object v3

    .line 166
    invoke-interface {v2, v9, v3}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 167
    .line 168
    .line 169
    goto :goto_2

    .line 170
    :cond_3
    invoke-static {v2}, Lukh;->k(Ljava/lang/String;)Lukh;

    .line 171
    .line 172
    .line 173
    move-result-object v2

    .line 174
    invoke-virtual {v1, v11, v3, v2}, Lgey;->c(Ljava/lang/String;ILukh;)Lycb;

    .line 175
    .line 176
    .line 177
    move-result-object v2

    .line 178
    new-instance v3, Lgab;

    .line 179
    .line 180
    const/16 v5, 0xe

    .line 181
    .line 182
    invoke-direct {v3, v1, v5}, Lgab;-><init>(Ljava/lang/Object;I)V

    .line 183
    .line 184
    .line 185
    iget-object v5, v1, Lgey;->p:Lyce;

    .line 186
    .line 187
    sget v9, Lyab;->c:I

    .line 188
    .line 189
    new-instance v9, Lxzz;

    .line 190
    .line 191
    invoke-direct {v9, v2, v3}, Lxzz;-><init>(Lycb;Lyah;)V

    .line 192
    .line 193
    .line 194
    invoke-static {v5, v9}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 195
    .line 196
    .line 197
    move-result-object v3

    .line 198
    invoke-interface {v2, v9, v3}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 199
    .line 200
    .line 201
    :goto_2
    move-object v3, v9

    .line 202
    :goto_3
    :try_start_0
    invoke-static {}, Lphn;->a()Lwyx;

    .line 203
    .line 204
    .line 205
    move-result-object v2

    .line 206
    invoke-static {v2}, Lgbo;->b(Ljava/util/List;)Ljava/util/List;

    .line 207
    .line 208
    .line 209
    move-result-object v2

    .line 210
    sget-object v5, Lgey;->g:Lomh;

    .line 211
    .line 212
    invoke-interface {v5}, Lomh;->g()Ljava/lang/Object;

    .line 213
    .line 214
    .line 215
    move-result-object v5

    .line 216
    check-cast v5, Ljava/lang/String;

    .line 217
    .line 218
    invoke-static {v5}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 219
    .line 220
    .line 221
    move-result v9

    .line 222
    if-eqz v9, :cond_4

    .line 223
    .line 224
    sget-object v0, Lxei;->b:Lwze;

    .line 225
    .line 226
    goto/16 :goto_6

    .line 227
    .line 228
    :cond_4
    new-instance v9, Lazo;

    .line 229
    .line 230
    invoke-direct {v9}, Lazo;-><init>()V

    .line 231
    .line 232
    .line 233
    new-instance v10, Lwqb;

    .line 234
    .line 235
    const/16 v12, 0x2c

    .line 236
    .line 237
    invoke-direct {v10, v12}, Lwqb;-><init>(C)V

    .line 238
    .line 239
    .line 240
    new-instance v12, Lwsg;

    .line 241
    .line 242
    new-instance v13, Lwsa;

    .line 243
    .line 244
    invoke-direct {v13, v10, v8}, Lwsa;-><init>(Ljava/lang/Object;I)V

    .line 245
    .line 246
    .line 247
    invoke-direct {v12, v13}, Lwsg;-><init>(Lwsf;)V

    .line 248
    .line 249
    .line 250
    invoke-virtual {v12}, Lwsg;->h()Lwsg;

    .line 251
    .line 252
    .line 253
    move-result-object v10

    .line 254
    invoke-virtual {v10}, Lwsg;->a()Lwsg;

    .line 255
    .line 256
    .line 257
    move-result-object v10

    .line 258
    new-instance v12, Lwqb;

    .line 259
    .line 260
    const/16 v13, 0x7c

    .line 261
    .line 262
    invoke-direct {v12, v13}, Lwqb;-><init>(C)V

    .line 263
    .line 264
    .line 265
    new-instance v13, Lwsg;

    .line 266
    .line 267
    new-instance v14, Lwsa;

    .line 268
    .line 269
    invoke-direct {v14, v12, v8}, Lwsa;-><init>(Ljava/lang/Object;I)V

    .line 270
    .line 271
    .line 272
    invoke-direct {v13, v14}, Lwsg;-><init>(Lwsf;)V

    .line 273
    .line 274
    .line 275
    invoke-virtual {v13}, Lwsg;->h()Lwsg;

    .line 276
    .line 277
    .line 278
    move-result-object v12

    .line 279
    invoke-virtual {v12}, Lwsg;->a()Lwsg;

    .line 280
    .line 281
    .line 282
    move-result-object v12

    .line 283
    invoke-virtual {v10, v5}, Lwsg;->j(Ljava/lang/CharSequence;)Ljava/lang/Iterable;

    .line 284
    .line 285
    .line 286
    move-result-object v5

    .line 287
    invoke-interface {v5}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 288
    .line 289
    .line 290
    move-result-object v5

    .line 291
    :goto_4
    invoke-interface {v5}, Ljava/util/Iterator;->hasNext()Z

    .line 292
    .line 293
    .line 294
    move-result v10

    .line 295
    if-eqz v10, :cond_6

    .line 296
    .line 297
    invoke-interface {v5}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 298
    .line 299
    .line 300
    move-result-object v10

    .line 301
    check-cast v10, Ljava/lang/String;

    .line 302
    .line 303
    invoke-virtual {v12, v10}, Lwsg;->j(Ljava/lang/CharSequence;)Ljava/lang/Iterable;

    .line 304
    .line 305
    .line 306
    move-result-object v13

    .line 307
    invoke-static {v13}, Lwcs;->Y(Ljava/lang/Iterable;)Ljava/util/ArrayList;

    .line 308
    .line 309
    .line 310
    move-result-object v13

    .line 311
    invoke-virtual {v13}, Ljava/util/ArrayList;->size()I

    .line 312
    .line 313
    .line 314
    move-result v14

    .line 315
    const/4 v15, 0x2

    .line 316
    if-ge v14, v15, :cond_5

    .line 317
    .line 318
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 319
    .line 320
    .line 321
    move-result-object v13

    .line 322
    check-cast v13, Lxij;

    .line 323
    .line 324
    const-string v14, "parseRestrictedMultilingualOverrideLocales"

    .line 325
    .line 326
    const/16 v15, 0x1d5

    .line 327
    .line 328
    invoke-interface {v13, v4, v14, v15, v6}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 329
    .line 330
    .line 331
    move-result-object v13

    .line 332
    check-cast v13, Lxij;

    .line 333
    .line 334
    const-string v14, "Invalid entry in restricted multilingual override locales: %s"

    .line 335
    .line 336
    invoke-interface {v13, v14, v10}, Lxij;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 337
    .line 338
    .line 339
    goto :goto_5

    .line 340
    :cond_5
    invoke-virtual {v13, v7}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 341
    .line 342
    .line 343
    move-result-object v10

    .line 344
    check-cast v10, Ljava/lang/String;

    .line 345
    .line 346
    invoke-static {v10}, Ljava/util/Locale;->forLanguageTag(Ljava/lang/String;)Ljava/util/Locale;

    .line 347
    .line 348
    .line 349
    move-result-object v10

    .line 350
    invoke-virtual {v13}, Ljava/util/ArrayList;->size()I

    .line 351
    .line 352
    .line 353
    move-result v14

    .line 354
    invoke-virtual {v13, v8, v14}, Ljava/util/ArrayList;->subList(II)Ljava/util/List;

    .line 355
    .line 356
    .line 357
    move-result-object v13

    .line 358
    invoke-static {v13}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 359
    .line 360
    .line 361
    move-result-object v13

    .line 362
    new-instance v14, Lfoh;

    .line 363
    .line 364
    const/16 v15, 0x12

    .line 365
    .line 366
    invoke-direct {v14, v15}, Lfoh;-><init>(I)V

    .line 367
    .line 368
    .line 369
    invoke-interface {v13, v14}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 370
    .line 371
    .line 372
    move-result-object v13

    .line 373
    sget-object v14, Lwwd;->b:Lj$/util/stream/Collector;

    .line 374
    .line 375
    invoke-interface {v13, v14}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 376
    .line 377
    .line 378
    move-result-object v13

    .line 379
    check-cast v13, Lxaf;

    .line 380
    .line 381
    invoke-virtual {v9, v10, v13}, Lbar;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 382
    .line 383
    .line 384
    :goto_5
    goto :goto_4

    .line 385
    :cond_6
    invoke-virtual {v9}, Lbar;->isEmpty()Z

    .line 386
    .line 387
    .line 388
    move-result v0

    .line 389
    if-eqz v0, :cond_7

    .line 390
    .line 391
    sget-object v0, Lxei;->b:Lwze;

    .line 392
    .line 393
    goto :goto_6

    .line 394
    :cond_7
    invoke-static {v9}, Lwze;->i(Ljava/util/Map;)Lwze;

    .line 395
    .line 396
    .line 397
    move-result-object v0

    .line 398
    :goto_6
    move-object v5, v0

    .line 399
    invoke-virtual {v5}, Lwze;->isEmpty()Z

    .line 400
    .line 401
    .line 402
    move-result v0

    .line 403
    if-nez v0, :cond_11

    .line 404
    .line 405
    invoke-static {}, Lphn;->a()Lwyx;

    .line 406
    .line 407
    .line 408
    move-result-object v0

    .line 409
    const-string v16, "DelightKlpUtils.java"
    :try_end_0
    .catch Lgem; {:try_start_0 .. :try_end_0} :catch_1

    .line 410
    .line 411
    :try_start_1
    new-instance v7, Lazo;

    .line 412
    .line 413
    invoke-direct {v7}, Lazo;-><init>()V

    .line 414
    .line 415
    .line 416
    invoke-interface {v0}, Ljava/util/List;->isEmpty()Z

    .line 417
    .line 418
    .line 419
    move-result v8

    .line 420
    if-nez v8, :cond_b

    .line 421
    .line 422
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 423
    .line 424
    .line 425
    move-result-object v0

    .line 426
    :goto_7
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 427
    .line 428
    .line 429
    move-result v8

    .line 430
    if-eqz v8, :cond_9

    .line 431
    .line 432
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 433
    .line 434
    .line 435
    move-result-object v8

    .line 436
    check-cast v8, Lpho;

    .line 437
    .line 438
    invoke-interface {v8}, Lpho;->q()Ljava/lang/String;

    .line 439
    .line 440
    .line 441
    move-result-object v9

    .line 442
    const-string v10, "handwriting"

    .line 443
    .line 444
    invoke-static {v9, v10}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 445
    .line 446
    .line 447
    move-result v9

    .line 448
    if-nez v9, :cond_8

    .line 449
    .line 450
    invoke-interface {v8}, Lpho;->h()Lskw;

    .line 451
    .line 452
    .line 453
    move-result-object v9

    .line 454
    if-eqz v9, :cond_8

    .line 455
    .line 456
    invoke-interface {v8}, Lpho;->j()Lxaf;

    .line 457
    .line 458
    .line 459
    move-result-object v9

    .line 460
    invoke-virtual {v9}, Lxaf;->isEmpty()Z

    .line 461
    .line 462
    .line 463
    move-result v9

    .line 464
    if-nez v9, :cond_8

    .line 465
    .line 466
    invoke-interface {v8}, Lpho;->h()Lskw;

    .line 467
    .line 468
    .line 469
    move-result-object v9

    .line 470
    invoke-virtual {v9}, Lskw;->t()Ljava/util/Locale;

    .line 471
    .line 472
    .line 473
    move-result-object v9

    .line 474
    invoke-interface {v8}, Lpho;->j()Lxaf;

    .line 475
    .line 476
    .line 477
    move-result-object v8

    .line 478
    invoke-static {v8}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 479
    .line 480
    .line 481
    move-result-object v8

    .line 482
    new-instance v10, Lfoh;

    .line 483
    .line 484
    const/16 v12, 0x10

    .line 485
    .line 486
    invoke-direct {v10, v12}, Lfoh;-><init>(I)V

    .line 487
    .line 488
    .line 489
    invoke-interface {v8, v10}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 490
    .line 491
    .line 492
    move-result-object v8

    .line 493
    sget-object v10, Lwwd;->b:Lj$/util/stream/Collector;

    .line 494
    .line 495
    invoke-interface {v8, v10}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 496
    .line 497
    .line 498
    move-result-object v8

    .line 499
    check-cast v8, Lxaf;

    .line 500
    .line 501
    invoke-virtual {v7, v9, v8}, Lbar;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 502
    .line 503
    .line 504
    :cond_8
    goto :goto_7

    .line 505
    :cond_9
    invoke-virtual {v7}, Lbar;->isEmpty()Z

    .line 506
    .line 507
    .line 508
    move-result v0

    .line 509
    if-eqz v0, :cond_a

    .line 510
    .line 511
    sget-object v0, Lxei;->b:Lwze;

    .line 512
    .line 513
    goto :goto_8

    .line 514
    :cond_a
    invoke-static {v7}, Lwze;->i(Ljava/util/Map;)Lwze;

    .line 515
    .line 516
    .line 517
    move-result-object v0

    .line 518
    goto :goto_8

    .line 519
    :cond_b
    new-instance v0, Lgem;

    .line 520
    .line 521
    invoke-direct {v0}, Lgem;-><init>()V

    .line 522
    .line 523
    .line 524
    throw v0
    :try_end_1
    .catch Lgem; {:try_start_1 .. :try_end_1} :catch_0

    .line 525
    :catch_0
    move-exception v0

    .line 526
    move-object/from16 v17, v0

    .line 527
    .line 528
    :try_start_2
    sget-object v0, Lgbo;->a:Lxhg;

    .line 529
    .line 530
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 531
    .line 532
    .line 533
    move-result-object v12

    .line 534
    const-string v13, "com/google/android/apps/inputmethod/libs/delight5/DelightKlpUtils"

    .line 535
    .line 536
    const-string v14, "getEnabledMultilingualLocalesSafely"

    .line 537
    .line 538
    const/16 v15, 0x6e

    .line 539
    .line 540
    invoke-static/range {v12 .. v17}, Ldkc;->g(Lxhu;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 541
    .line 542
    .line 543
    sget-object v0, Lxei;->b:Lwze;

    .line 544
    .line 545
    :goto_8
    new-instance v7, Ljava/util/ArrayList;

    .line 546
    .line 547
    invoke-direct {v7}, Ljava/util/ArrayList;-><init>()V

    .line 548
    .line 549
    .line 550
    invoke-interface {v2}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 551
    .line 552
    .line 553
    move-result-object v2

    .line 554
    :goto_9
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 555
    .line 556
    .line 557
    move-result v8

    .line 558
    if-eqz v8, :cond_10

    .line 559
    .line 560
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 561
    .line 562
    .line 563
    move-result-object v8

    .line 564
    check-cast v8, Ljava/util/Locale;

    .line 565
    .line 566
    invoke-virtual {v5, v8}, Lwze;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 567
    .line 568
    .line 569
    move-result-object v9

    .line 570
    check-cast v9, Lxaf;

    .line 571
    .line 572
    if-nez v9, :cond_c

    .line 573
    .line 574
    sget-object v10, Lgej;->a:Lwze;

    .line 575
    .line 576
    invoke-virtual {v10, v8}, Lwze;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 577
    .line 578
    .line 579
    move-result-object v10

    .line 580
    check-cast v10, Ljava/util/Locale;

    .line 581
    .line 582
    if-eqz v10, :cond_c

    .line 583
    .line 584
    invoke-virtual {v5, v10}, Lwze;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 585
    .line 586
    .line 587
    move-result-object v9

    .line 588
    check-cast v9, Lxaf;

    .line 589
    .line 590
    :cond_c
    if-eqz v9, :cond_f

    .line 591
    .line 592
    invoke-virtual {v0, v8}, Lwze;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 593
    .line 594
    .line 595
    move-result-object v10

    .line 596
    check-cast v10, Lxaf;

    .line 597
    .line 598
    if-eqz v10, :cond_f

    .line 599
    .line 600
    invoke-virtual {v10}, Lxaf;->k()Lxfo;

    .line 601
    .line 602
    .line 603
    move-result-object v10

    .line 604
    :goto_a
    invoke-interface {v10}, Ljava/util/Iterator;->hasNext()Z

    .line 605
    .line 606
    .line 607
    move-result v12

    .line 608
    if-eqz v12, :cond_e

    .line 609
    .line 610
    invoke-interface {v10}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 611
    .line 612
    .line 613
    move-result-object v12

    .line 614
    check-cast v12, Ljava/util/Locale;

    .line 615
    .line 616
    invoke-virtual {v9, v12}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 617
    .line 618
    .line 619
    move-result v13

    .line 620
    if-nez v13, :cond_d

    .line 621
    .line 622
    sget-object v13, Lgej;->a:Lwze;

    .line 623
    .line 624
    invoke-virtual {v13, v12}, Lwze;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 625
    .line 626
    .line 627
    move-result-object v12

    .line 628
    check-cast v12, Ljava/util/Locale;

    .line 629
    .line 630
    if-eqz v12, :cond_f

    .line 631
    .line 632
    invoke-virtual {v9, v12}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 633
    .line 634
    .line 635
    move-result v12

    .line 636
    if-eqz v12, :cond_f

    .line 637
    .line 638
    :cond_d
    goto :goto_a

    .line 639
    :cond_e
    invoke-virtual {v7, v8}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z
    :try_end_2
    .catch Lgem; {:try_start_2 .. :try_end_2} :catch_1

    .line 640
    .line 641
    .line 642
    :cond_f
    goto :goto_9

    .line 643
    :cond_10
    move-object v2, v7

    .line 644
    :cond_11
    invoke-interface {v2}, Ljava/util/List;->isEmpty()Z

    .line 645
    .line 646
    .line 647
    move-result v0

    .line 648
    if-eqz v0, :cond_12

    .line 649
    .line 650
    sget-object v0, Lgey;->j:Lxin;

    .line 651
    .line 652
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 653
    .line 654
    .line 655
    move-result-object v0

    .line 656
    check-cast v0, Lxij;

    .line 657
    .line 658
    const-string v1, "syncOverridesLanguageModels"

    .line 659
    .line 660
    const/16 v2, 0x228

    .line 661
    .line 662
    invoke-interface {v0, v4, v1, v2, v6}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 663
    .line 664
    .line 665
    move-result-object v0

    .line 666
    check-cast v0, Lxij;

    .line 667
    .line 668
    const-string v1, "SuperDelightManager#syncOverridesLanguageModels(): No enabled locales"

    .line 669
    .line 670
    invoke-interface {v0, v1}, Lxij;->t(Ljava/lang/String;)V

    .line 671
    .line 672
    .line 673
    goto :goto_b

    .line 674
    :cond_12
    sget-object v0, Lukc;->a:Lukc;

    .line 675
    .line 676
    new-instance v0, Labyt;

    .line 677
    .line 678
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 679
    .line 680
    .line 681
    const-string v4, "enabledLocales"

    .line 682
    .line 683
    invoke-virtual {v0, v4, v2}, Labyt;->h(Ljava/lang/String;Ljava/lang/Object;)V

    .line 684
    .line 685
    .line 686
    invoke-virtual {v0}, Labyt;->e()Lukc;

    .line 687
    .line 688
    .line 689
    move-result-object v0

    .line 690
    new-instance v2, Lfyd;

    .line 691
    .line 692
    const/4 v4, 0x5

    .line 693
    invoke-direct {v2, v1, v0, v4}, Lfyd;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 694
    .line 695
    .line 696
    iget-object v0, v1, Lgey;->p:Lyce;

    .line 697
    .line 698
    sget v4, Lyab;->c:I

    .line 699
    .line 700
    new-instance v4, Lxzz;

    .line 701
    .line 702
    invoke-direct {v4, v3, v2}, Lxzz;-><init>(Lycb;Lyah;)V

    .line 703
    .line 704
    .line 705
    invoke-static {v0, v4}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 706
    .line 707
    .line 708
    move-result-object v2

    .line 709
    invoke-interface {v3, v4, v2}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 710
    .line 711
    .line 712
    new-instance v2, Lfyx;

    .line 713
    .line 714
    const/4 v3, 0x4

    .line 715
    invoke-direct {v2, v3}, Lfyx;-><init>(I)V

    .line 716
    .line 717
    .line 718
    sget v3, Lxzi;->d:I

    .line 719
    .line 720
    new-instance v3, Lxzg;

    .line 721
    .line 722
    const-class v5, Lgel;

    .line 723
    .line 724
    invoke-direct {v3, v4, v5, v2}, Lxzg;-><init>(Lycb;Ljava/lang/Class;Lyah;)V

    .line 725
    .line 726
    .line 727
    invoke-static {v0, v3}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 728
    .line 729
    .line 730
    move-result-object v2

    .line 731
    invoke-interface {v4, v3, v2}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 732
    .line 733
    .line 734
    new-instance v2, Lgek;

    .line 735
    .line 736
    invoke-virtual {v1}, Lgey;->a()Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;

    .line 737
    .line 738
    .line 739
    move-result-object v5

    .line 740
    iget-object v6, v1, Lgey;->m:Lqhw;

    .line 741
    .line 742
    invoke-direct {v2, v5, v1, v6}, Lgek;-><init>(Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;Lgey;Lqhw;)V

    .line 743
    .line 744
    .line 745
    new-instance v5, Lybp;

    .line 746
    .line 747
    invoke-direct {v5, v3, v2}, Lybp;-><init>(Lycb;Lybn;)V

    .line 748
    .line 749
    .line 750
    invoke-interface {v3, v5, v0}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 751
    .line 752
    .line 753
    invoke-virtual {v1, v4, v11}, Lgey;->d(Lycb;Ljava/lang/String;)V

    .line 754
    .line 755
    .line 756
    :catch_1
    :goto_b
    return-void
.end method
