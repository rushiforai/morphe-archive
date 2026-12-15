.class public Ljhc;
.super Lizj;
.source "PG"

# interfaces
.implements Lcom/google/android/apps/inputmethod/libs/expression/extension/IEmojiSearchExtension;
.implements Lpns;


# static fields
.field public static final p:Lxhg;


# instance fields
.field public q:Z

.field public r:Lorm;

.field public s:Lwyx;

.field private t:Ljwu;

.field private u:Lgmu;

.field private v:Ljgk;

.field private final w:Ljfa;

.field private x:Ljer;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/search/emoji/standard/EmojiSearchExtension"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Ljhc;->p:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lqhw;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Lizj;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Ljff;

    .line 5
    .line 6
    sget-object v1, Ljfc;->a:Ljfc;

    .line 7
    .line 8
    invoke-direct {v0, p1, v1, p2}, Ljff;-><init>(Landroid/content/Context;Ljfc;Lqhw;)V

    .line 9
    .line 10
    .line 11
    iput-object v0, p0, Ljhc;->w:Ljfa;

    .line 12
    .line 13
    iput-object p2, p0, Ljhc;->j:Lqhw;

    .line 14
    .line 15
    return-void
.end method


# virtual methods
.method public final synthetic G()Lxaf;
    .locals 0

    .line 1
    invoke-static {}, Lgqi;->s()Lxaf;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final synthetic H(Lqge;)Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method

.method protected final I()Lqif;
    .locals 0

    .line 1
    sget-object p0, Lgyr;->m:Lgyr;

    .line 2
    .line 3
    return-object p0
.end method

.method public final J(Landroid/content/Context;Lpnq;Lcom/google/android/libraries/inputmethod/metadata/ImeDef;Lqge;Ljava/lang/String;Lysr;Lpnr;)V
    .locals 3

    .line 1
    iget-object v0, p0, Ljhc;->v:Ljgk;

    .line 2
    .line 3
    new-instance v1, Lgoq;

    .line 4
    .line 5
    const/4 v2, 0x7

    .line 6
    invoke-direct {v1, p0, v2}, Lgoq;-><init>(Ljava/lang/Object;I)V

    .line 7
    .line 8
    .line 9
    iget-object p0, v0, Ljgk;->d:Ljava/util/Set;

    .line 10
    .line 11
    new-instance v2, Lpnx;

    .line 12
    .line 13
    invoke-interface {p0, p4}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 14
    .line 15
    .line 16
    move-result p0

    .line 17
    invoke-direct {v2, p7, p0}, Lpnx;-><init>(Lpnr;Z)V

    .line 18
    .line 19
    .line 20
    invoke-virtual {v0}, Ljgk;->b()Z

    .line 21
    .line 22
    .line 23
    move-result p0

    .line 24
    if-eqz p0, :cond_0

    .line 25
    .line 26
    const/4 p0, 0x0

    .line 27
    invoke-interface {v2, p4, p0, p0}, Lpnr;->a(Lqge;Lpnp;Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;)V

    .line 28
    .line 29
    .line 30
    goto :goto_0

    .line 31
    :cond_0
    iget-object p0, v0, Ljgk;->g:Lpoa;

    .line 32
    .line 33
    new-instance p7, Ljgj;

    .line 34
    .line 35
    invoke-direct {p7, v0, v2, v1, p4}, Ljgj;-><init>(Ljgk;Lpnr;Ljava/util/function/BiConsumer;Lqge;)V

    .line 36
    .line 37
    .line 38
    invoke-virtual/range {p0 .. p7}, Lpoa;->a(Landroid/content/Context;Lpnq;Lcom/google/android/libraries/inputmethod/metadata/ImeDef;Lqge;Ljava/lang/String;Lysr;Lpnr;)V

    .line 39
    .line 40
    .line 41
    :goto_0
    return-void
.end method

.method public final K(Landroid/content/Context;Lpnq;Lcom/google/android/libraries/inputmethod/metadata/ImeDef;Lqge;Ljava/lang/String;Lysr;Lpnr;)V
    .locals 1

    .line 1
    iget-object p0, p0, Ljhc;->v:Ljgk;

    .line 2
    .line 3
    invoke-virtual {p0}, Ljgk;->b()Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-nez v0, :cond_0

    .line 8
    .line 9
    iget-object p0, p0, Ljgk;->g:Lpoa;

    .line 10
    .line 11
    invoke-virtual/range {p0 .. p7}, Lpoa;->a(Landroid/content/Context;Lpnq;Lcom/google/android/libraries/inputmethod/metadata/ImeDef;Lqge;Ljava/lang/String;Lysr;Lpnr;)V

    .line 12
    .line 13
    .line 14
    :cond_0
    return-void
.end method

.method public final aa(I)Lqif;
    .locals 0

    .line 1
    add-int/lit8 p1, p1, -0x1

    .line 2
    .line 3
    if-eqz p1, :cond_3

    .line 4
    .line 5
    const/4 p0, 0x1

    .line 6
    if-eq p1, p0, :cond_2

    .line 7
    .line 8
    const/4 p0, 0x2

    .line 9
    if-eq p1, p0, :cond_1

    .line 10
    .line 11
    const/4 p0, 0x3

    .line 12
    if-eq p1, p0, :cond_0

    .line 13
    .line 14
    sget-object p0, Lgyr;->k:Lgyr;

    .line 15
    .line 16
    goto :goto_0

    .line 17
    :cond_0
    sget-object p0, Lgyr;->j:Lgyr;

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_1
    sget-object p0, Lgyr;->h:Lgyr;

    .line 21
    .line 22
    goto :goto_0

    .line 23
    :cond_2
    sget-object p0, Lgyr;->i:Lgyr;

    .line 24
    .line 25
    goto :goto_0

    .line 26
    :cond_3
    sget-object p0, Lgyr;->g:Lgyr;

    .line 27
    .line 28
    :goto_0
    return-object p0
.end method

.method protected final ag()Ljwu;
    .locals 5

    .line 1
    iget-object v0, p0, Ljhc;->t:Ljwu;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    new-instance v0, Ljwu;

    .line 6
    .line 7
    iget-object v1, p0, Ljhc;->c:Landroid/content/Context;

    .line 8
    .line 9
    invoke-static {}, Lphf;->g()Ljava/util/Locale;

    .line 10
    .line 11
    .line 12
    move-result-object v2

    .line 13
    const/4 v3, 0x0

    .line 14
    const-string v4, ""

    .line 15
    .line 16
    invoke-direct {v0, v1, v4, v2, v3}, Ljwu;-><init>(Landroid/content/Context;Ljava/lang/String;Ljava/util/Locale;I)V

    .line 17
    .line 18
    .line 19
    iput-object v0, p0, Ljhc;->t:Ljwu;

    .line 20
    .line 21
    :cond_0
    return-object v0
.end method

.method protected final ah()Lqge;
    .locals 0

    .line 1
    sget-object p0, Lqge;->e:Lqge;

    .line 2
    .line 3
    return-object p0
.end method

.method protected final ai()Lqge;
    .locals 0

    .line 1
    sget-object p0, Lhab;->b:Lqge;

    .line 2
    .line 3
    return-object p0
.end method

.method protected final aq()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method protected final ar()Z
    .locals 0

    .line 1
    iget-boolean p0, p0, Ljhc;->q:Z

    .line 2
    .line 3
    return p0
.end method

.method protected final b()I
    .locals 0

    .line 1
    const p0, 0x7f17004b

    .line 2
    .line 3
    .line 4
    return p0
.end method

.method public final declared-synchronized fH(Lpho;Landroid/view/inputmethod/EditorInfo;ZLjava/util/Map;Lojw;)Z
    .locals 8

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    sget-object v0, Ljhc;->p:Lxhg;

    .line 3
    .line 4
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 5
    .line 6
    .line 7
    move-result-object v1

    .line 8
    check-cast v1, Lxhd;

    .line 9
    .line 10
    const-string v2, "com/google/android/apps/inputmethod/libs/search/emoji/standard/EmojiSearchExtension"

    .line 11
    .line 12
    const-string v3, "onActivate"

    .line 13
    .line 14
    const-string v4, "EmojiSearchExtension.java"

    .line 15
    .line 16
    const/16 v5, 0xa0

    .line 17
    .line 18
    invoke-interface {v1, v2, v3, v5, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 19
    .line 20
    .line 21
    move-result-object v1

    .line 22
    check-cast v1, Lxhd;

    .line 23
    .line 24
    const/4 v2, 0x0

    .line 25
    if-nez p4, :cond_0

    .line 26
    .line 27
    move v3, v2

    .line 28
    goto :goto_0

    .line 29
    :cond_0
    invoke-interface {p4}, Ljava/util/Map;->size()I

    .line 30
    .line 31
    .line 32
    move-result v3

    .line 33
    :goto_0
    const-string v4, "onActivate(): params.size() = %d"

    .line 34
    .line 35
    invoke-interface {v1, v4, v3}, Lxhd;->u(Ljava/lang/String;I)V

    .line 36
    .line 37
    .line 38
    invoke-interface {p1}, Lpho;->a()Landroid/content/Context;

    .line 39
    .line 40
    .line 41
    move-result-object v1

    .line 42
    iget-object v3, p0, Ljhc;->w:Ljfa;

    .line 43
    .line 44
    invoke-interface {v3}, Ljfa;->f()Z

    .line 45
    .line 46
    .line 47
    move-result v4

    .line 48
    const/4 v5, 0x1

    .line 49
    if-nez v4, :cond_2

    .line 50
    .line 51
    invoke-interface {v3}, Ljfa;->a()Lgmj;

    .line 52
    .line 53
    .line 54
    move-result-object v4

    .line 55
    invoke-virtual {v4}, Lgmj;->ordinal()I

    .line 56
    .line 57
    .line 58
    move-result v6

    .line 59
    const/4 v7, 0x2

    .line 60
    if-eqz v6, :cond_3

    .line 61
    .line 62
    if-eq v6, v5, :cond_2

    .line 63
    .line 64
    if-eq v6, v7, :cond_1

    .line 65
    .line 66
    const/4 p1, 0x3

    .line 67
    if-eq v6, p1, :cond_1

    .line 68
    .line 69
    const/4 p1, 0x4

    .line 70
    if-eq v6, p1, :cond_3

    .line 71
    .line 72
    const/4 p1, 0x5

    .line 73
    if-eq v6, p1, :cond_3

    .line 74
    .line 75
    move p1, v2

    .line 76
    goto :goto_1

    .line 77
    :cond_1
    const p1, 0x7f1411f0

    .line 78
    .line 79
    .line 80
    goto :goto_1

    .line 81
    :cond_2
    invoke-interface {v3, v1}, Ljfa;->d(Landroid/content/Context;)V

    .line 82
    .line 83
    .line 84
    invoke-super/range {p0 .. p5}, Lizj;->fH(Lpho;Landroid/view/inputmethod/EditorInfo;ZLjava/util/Map;Lojw;)Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 85
    .line 86
    .line 87
    monitor-exit p0

    .line 88
    move v2, v5

    .line 89
    goto :goto_2

    .line 90
    :cond_3
    const p1, 0x7f1411f1

    .line 91
    .line 92
    .line 93
    :goto_1
    :try_start_1
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 94
    .line 95
    .line 96
    move-result-object p2

    .line 97
    check-cast p2, Lxhd;

    .line 98
    .line 99
    const-string p3, "com/google/android/apps/inputmethod/libs/search/emoji/standard/EmojiSearchExtension"

    .line 100
    .line 101
    const-string p4, "isSearchEngineReady"

    .line 102
    .line 103
    const-string p5, "EmojiSearchExtension.java"

    .line 104
    .line 105
    const/16 v0, 0xd2

    .line 106
    .line 107
    invoke-interface {p2, p3, p4, v0, p5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 108
    .line 109
    .line 110
    move-result-object p2

    .line 111
    check-cast p2, Lxhd;

    .line 112
    .line 113
    const-string p3, "Failed with error %s"

    .line 114
    .line 115
    invoke-interface {p2, p3, v4}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 116
    .line 117
    .line 118
    sget-object p2, Lnqi;->b:Lnqi;

    .line 119
    .line 120
    new-instance p3, Lagi;

    .line 121
    .line 122
    const/16 p4, 0xb

    .line 123
    .line 124
    invoke-direct {p3, v1, p1, p4}, Lagi;-><init>(Ljava/lang/Object;II)V

    .line 125
    .line 126
    .line 127
    sget-object p1, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 128
    .line 129
    const-wide/16 p4, 0xc8

    .line 130
    .line 131
    invoke-interface {p2, p3, p4, p5, p1}, Lycf;->a(Ljava/lang/Runnable;JLjava/util/concurrent/TimeUnit;)Lycd;

    .line 132
    .line 133
    .line 134
    iget-object p1, p0, Ljhc;->u:Lgmu;

    .line 135
    .line 136
    iget-object p1, p1, Lgmu;->d:Lfza;

    .line 137
    .line 138
    const-string p2, "emoji"

    .line 139
    .line 140
    invoke-interface {p1, p2}, Lfza;->g(Ljava/lang/String;)Lycb;

    .line 141
    .line 142
    .line 143
    move-result-object p1

    .line 144
    new-instance p2, Liwe;

    .line 145
    .line 146
    invoke-direct {p2, p0, v4, v7}, Liwe;-><init>(Ljhc;Lgmj;I)V

    .line 147
    .line 148
    .line 149
    sget-object p3, Lyav;->a:Lyav;

    .line 150
    .line 151
    invoke-static {p1, p2, p3}, Lxku;->au(Lycb;Lybn;Ljava/util/concurrent/Executor;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 152
    .line 153
    .line 154
    monitor-exit p0

    .line 155
    :goto_2
    return v2

    .line 156
    :goto_3
    :try_start_2
    monitor-exit p0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 157
    throw p1

    .line 158
    :catchall_0
    move-exception v0

    .line 159
    move-object p1, v0

    .line 160
    goto :goto_3
.end method

.method public final gb(Landroid/content/Context;Lqkv;)V
    .locals 3

    .line 1
    const-string v0, "EmojiSearchExtension.onCreate"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    invoke-super {p0, p1, p2}, Lizj;->gb(Landroid/content/Context;Lqkv;)V

    .line 7
    .line 8
    .line 9
    new-instance p2, Ljer;

    .line 10
    .line 11
    invoke-direct {p2, p1}, Ljer;-><init>(Landroid/content/Context;)V

    .line 12
    .line 13
    .line 14
    iput-object p2, p0, Ljhc;->x:Ljer;

    .line 15
    .line 16
    invoke-static {p1}, Lgmu;->b(Landroid/content/Context;)Lgmu;

    .line 17
    .line 18
    .line 19
    move-result-object p2

    .line 20
    iput-object p2, p0, Ljhc;->u:Lgmu;

    .line 21
    .line 22
    sget-object p2, Lqge;->e:Lqge;

    .line 23
    .line 24
    sget-object v0, Lhab;->b:Lqge;

    .line 25
    .line 26
    invoke-static {p2, v0}, Lwyx;->r(Ljava/lang/Object;Ljava/lang/Object;)Lwyx;

    .line 27
    .line 28
    .line 29
    move-result-object p2

    .line 30
    new-instance v0, Lgjt;

    .line 31
    .line 32
    const/16 v1, 0x8

    .line 33
    .line 34
    invoke-direct {v0, p0, v1}, Lgjt;-><init>(Ljava/lang/Object;I)V

    .line 35
    .line 36
    .line 37
    new-instance v1, Ljgk;

    .line 38
    .line 39
    invoke-direct {v1, p1, p2}, Ljgk;-><init>(Landroid/content/Context;Lwyx;)V

    .line 40
    .line 41
    .line 42
    new-instance p2, Lpoa;

    .line 43
    .line 44
    const v2, 0x7f17004c

    .line 45
    .line 46
    .line 47
    invoke-direct {p2, v1, p1, v2}, Lpoa;-><init>(Ljava/lang/Object;Landroid/content/Context;I)V

    .line 48
    .line 49
    .line 50
    iput-object p2, v1, Ljgk;->g:Lpoa;

    .line 51
    .line 52
    new-instance p2, Lbwq;

    .line 53
    .line 54
    const/16 v2, 0xc

    .line 55
    .line 56
    invoke-direct {p2, v1, v0, v2}, Lbwq;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 57
    .line 58
    .line 59
    iput-object p2, v1, Ljgk;->f:Ljava/lang/Runnable;

    .line 60
    .line 61
    iget-object p2, v1, Ljgk;->e:Lwyx;

    .line 62
    .line 63
    sget-object v0, Lomk;->a:Lomh;

    .line 64
    .line 65
    sget-object v0, Lomq;->a:Lomq;

    .line 66
    .line 67
    invoke-virtual {v0, v1, p2}, Lomq;->n(Lomj;Ljava/util/Collection;)V

    .line 68
    .line 69
    .line 70
    invoke-static {p1}, Lnql;->a(Landroid/content/Context;)Llut;

    .line 71
    .line 72
    .line 73
    move-result-object p2

    .line 74
    invoke-virtual {p2}, Llut;->p()Lycf;

    .line 75
    .line 76
    .line 77
    move-result-object p2

    .line 78
    invoke-static {p1}, Lodt;->b(Landroid/content/Context;)Lodt;

    .line 79
    .line 80
    .line 81
    move-result-object v0

    .line 82
    sget-object v2, Lohu;->instance:Lohu;

    .line 83
    .line 84
    iget-object v2, v2, Lohu;->i:Lohs;

    .line 85
    .line 86
    invoke-virtual {v0, p2, v2}, Lodt;->d(Lyce;Lohs;)Lycb;

    .line 87
    .line 88
    .line 89
    invoke-static {p1}, Loes;->b(Landroid/content/Context;)Loes;

    .line 90
    .line 91
    .line 92
    invoke-static {p1}, Loek;->a(Landroid/content/Context;)Loek;

    .line 93
    .line 94
    .line 95
    new-instance v0, Leux;

    .line 96
    .line 97
    const/4 v2, 0x5

    .line 98
    invoke-direct {v0, v2}, Leux;-><init>(I)V

    .line 99
    .line 100
    .line 101
    invoke-interface {p2, v0}, Lyce;->execute(Ljava/lang/Runnable;)V

    .line 102
    .line 103
    .line 104
    sget-boolean p2, Ljgk;->b:Z

    .line 105
    .line 106
    if-nez p2, :cond_0

    .line 107
    .line 108
    const/4 p2, 0x1

    .line 109
    sput-boolean p2, Ljgk;->b:Z

    .line 110
    .line 111
    invoke-static {p1}, Lskm;->m(Landroid/content/Context;)Z

    .line 112
    .line 113
    .line 114
    move-result p1

    .line 115
    if-nez p1, :cond_0

    .line 116
    .line 117
    sget-object p1, Ljgk;->a:Lomh;

    .line 118
    .line 119
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 120
    .line 121
    .line 122
    move-result-object p1

    .line 123
    check-cast p1, Ljava/lang/Boolean;

    .line 124
    .line 125
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 126
    .line 127
    .line 128
    move-result p1

    .line 129
    if-eqz p1, :cond_0

    .line 130
    .line 131
    const-string p1, "EmojiExtensionHelper.prewarm"

    .line 132
    .line 133
    invoke-static {p1}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 134
    .line 135
    .line 136
    :try_start_1
    new-instance p1, Ljgi;

    .line 137
    .line 138
    invoke-direct {p1, v1}, Ljgi;-><init>(Ljgk;)V

    .line 139
    .line 140
    .line 141
    sget-object p2, Lnqi;->b:Lnqi;

    .line 142
    .line 143
    new-instance v0, Liwx;

    .line 144
    .line 145
    const/4 v2, 0x7

    .line 146
    invoke-direct {v0, v1, p1, v2}, Liwx;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 147
    .line 148
    .line 149
    invoke-interface {p2, v0}, Lycf;->execute(Ljava/lang/Runnable;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 150
    .line 151
    .line 152
    :try_start_2
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 153
    .line 154
    .line 155
    goto :goto_0

    .line 156
    :catchall_0
    move-exception p0

    .line 157
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 158
    .line 159
    .line 160
    throw p0

    .line 161
    :cond_0
    :goto_0
    iput-object v1, p0, Ljhc;->v:Ljgk;

    .line 162
    .line 163
    iget-object p0, p0, Ljhc;->x:Ljer;

    .line 164
    .line 165
    iget-object p0, p0, Ljer;->b:Lpmi;

    .line 166
    .line 167
    sget-object p1, Lnqi;->a:Lnqi;

    .line 168
    .line 169
    invoke-virtual {p0, p1}, Lpmi;->f(Ljava/util/concurrent/Executor;)V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 170
    .line 171
    .line 172
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 173
    .line 174
    .line 175
    return-void

    .line 176
    :catchall_1
    move-exception p0

    .line 177
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 178
    .line 179
    .line 180
    throw p0
.end method

.method public final gc()V
    .locals 2

    .line 1
    const-string v0, "EmojiSearchExtension.onDestroy"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    iget-object v0, p0, Ljhc;->v:Ljgk;

    .line 7
    .line 8
    invoke-static {v0}, Lomk;->l(Lomj;)V

    .line 9
    .line 10
    .line 11
    const/4 v1, 0x0

    .line 12
    iput-object v1, v0, Ljgk;->g:Lpoa;

    .line 13
    .line 14
    iput-object v1, v0, Ljgk;->f:Ljava/lang/Runnable;

    .line 15
    .line 16
    iget-object v0, p0, Ljhc;->x:Ljer;

    .line 17
    .line 18
    iget-object v1, v0, Ljer;->b:Lpmi;

    .line 19
    .line 20
    invoke-virtual {v1}, Lpmi;->g()V

    .line 21
    .line 22
    .line 23
    invoke-virtual {v0}, Ljer;->a()V

    .line 24
    .line 25
    .line 26
    invoke-super {p0}, Lizj;->gc()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 27
    .line 28
    .line 29
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 30
    .line 31
    .line 32
    return-void

    .line 33
    :catchall_0
    move-exception p0

    .line 34
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 35
    .line 36
    .line 37
    throw p0
.end method

.method public final getDumpableTag()Ljava/lang/String;
    .locals 0

    .line 1
    const-string p0, "EmojiSearchExtension"

    .line 2
    .line 3
    return-object p0
.end method

.method public final hG(Loki;)V
    .locals 0

    .line 1
    iget-object p0, p0, Ljhc;->v:Ljgk;

    .line 2
    .line 3
    iput-object p1, p0, Ljgk;->h:Loki;

    .line 4
    .line 5
    return-void
.end method

.method public final synthetic hi(Lqge;)Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public final m(Lojj;)Z
    .locals 11

    .line 1
    iget-boolean v0, p0, Lhec;->k:Z

    .line 2
    .line 3
    const/4 v2, 0x0

    .line 4
    if-eqz v0, :cond_a

    .line 5
    .line 6
    invoke-virtual {p1}, Lojj;->g()Lqey;

    .line 7
    .line 8
    .line 9
    move-result-object v0

    .line 10
    if-eqz v0, :cond_9

    .line 11
    .line 12
    iget v3, v0, Lqey;->c:I

    .line 13
    .line 14
    const/16 v4, -0x2757

    .line 15
    .line 16
    const-string v5, "consumeEvent"

    .line 17
    .line 18
    const-string v6, "EmojiSearchExtension.java"

    .line 19
    .line 20
    const-string v7, "com/google/android/apps/inputmethod/libs/search/emoji/standard/EmojiSearchExtension"

    .line 21
    .line 22
    if-ne v3, v4, :cond_1

    .line 23
    .line 24
    iget-object v2, p0, Ljhc;->f:Lqge;

    .line 25
    .line 26
    sget-object v3, Lqge;->b:Lqge;

    .line 27
    .line 28
    if-ne v2, v3, :cond_9

    .line 29
    .line 30
    iget-object v0, v0, Lqey;->e:Ljava/lang/Object;

    .line 31
    .line 32
    check-cast v0, Ljava/lang/String;

    .line 33
    .line 34
    if-nez v0, :cond_0

    .line 35
    .line 36
    sget-object v0, Ljhc;->p:Lxhg;

    .line 37
    .line 38
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 39
    .line 40
    .line 41
    move-result-object v0

    .line 42
    check-cast v0, Lxhd;

    .line 43
    .line 44
    const/16 v2, 0x110

    .line 45
    .line 46
    invoke-interface {v0, v7, v5, v2, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 47
    .line 48
    .line 49
    move-result-object v0

    .line 50
    check-cast v0, Lxhd;

    .line 51
    .line 52
    const-string v2, "COMMIT_TEXT_TO_APP received with null text; replaced with \"\""

    .line 53
    .line 54
    invoke-interface {v0, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 55
    .line 56
    .line 57
    const-string v0, ""

    .line 58
    .line 59
    :cond_0
    invoke-virtual {p0}, Lhec;->ab()Loki;

    .line 60
    .line 61
    .line 62
    move-result-object v2

    .line 63
    invoke-static {v2}, Lpjh;->G(Loki;)Lpfg;

    .line 64
    .line 65
    .line 66
    move-result-object v2

    .line 67
    invoke-interface {v2, v0}, Lpfg;->a(Ljava/lang/CharSequence;)V

    .line 68
    .line 69
    .line 70
    goto/16 :goto_2

    .line 71
    .line 72
    :cond_1
    const/16 v4, -0x7530

    .line 73
    .line 74
    const/4 v8, 0x2

    .line 75
    const/4 v9, 0x1

    .line 76
    if-eq v3, v4, :cond_7

    .line 77
    .line 78
    const/16 v4, -0x2759

    .line 79
    .line 80
    if-ne v3, v4, :cond_9

    .line 81
    .line 82
    iget-object v0, v0, Lqey;->e:Ljava/lang/Object;

    .line 83
    .line 84
    instance-of v3, v0, Ljava/util/Collection;

    .line 85
    .line 86
    if-nez v3, :cond_2

    .line 87
    .line 88
    sget-object v1, Ljhc;->p:Lxhg;

    .line 89
    .line 90
    sget-object v2, Lood;->a:Lood;

    .line 91
    .line 92
    invoke-virtual {v1, v2}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 93
    .line 94
    .line 95
    move-result-object v1

    .line 96
    const/16 v2, 0x124

    .line 97
    .line 98
    invoke-interface {v1, v7, v5, v2, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 99
    .line 100
    .line 101
    move-result-object v1

    .line 102
    check-cast v1, Lxhd;

    .line 103
    .line 104
    const-string v2, "REQUEST_EMOJI_SEARCH_SUGGESTIONS received with invalid payload: %s"

    .line 105
    .line 106
    invoke-interface {v1, v2, v0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 107
    .line 108
    .line 109
    goto/16 :goto_1

    .line 110
    .line 111
    :cond_2
    check-cast v0, Ljava/util/List;

    .line 112
    .line 113
    invoke-static {v0}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 114
    .line 115
    .line 116
    move-result-object v0

    .line 117
    iget-object v3, p0, Ljhc;->e:Lpnp;

    .line 118
    .line 119
    instance-of v4, v3, Ljfu;

    .line 120
    .line 121
    if-nez v4, :cond_3

    .line 122
    .line 123
    sget-object v0, Ljhc;->p:Lxhg;

    .line 124
    .line 125
    sget-object v1, Lood;->a:Lood;

    .line 126
    .line 127
    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 128
    .line 129
    .line 130
    move-result-object v0

    .line 131
    const-string v1, "requestEmojiSearchSuggestions"

    .line 132
    .line 133
    const/16 v2, 0x143

    .line 134
    .line 135
    invoke-interface {v0, v7, v1, v2, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 136
    .line 137
    .line 138
    move-result-object v0

    .line 139
    check-cast v0, Lxhd;

    .line 140
    .line 141
    const-string v1, "REQUEST_EMOJI_SEARCH_SUGGESTIONS received in non-EmojiDisplay keyboard: %s"

    .line 142
    .line 143
    invoke-interface {v0, v1, v3}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 144
    .line 145
    .line 146
    goto/16 :goto_1

    .line 147
    .line 148
    :cond_3
    invoke-static {v0}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 149
    .line 150
    .line 151
    move-result-object v4

    .line 152
    new-instance v5, Ljhb;

    .line 153
    .line 154
    invoke-direct {v5, v2}, Ljhb;-><init>(I)V

    .line 155
    .line 156
    .line 157
    invoke-interface {v4, v5}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 158
    .line 159
    .line 160
    move-result-object v4

    .line 161
    sget-object v5, Lwwd;->a:Lj$/util/stream/Collector;

    .line 162
    .line 163
    invoke-interface {v4, v5}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 164
    .line 165
    .line 166
    move-result-object v4

    .line 167
    check-cast v4, Lwyx;

    .line 168
    .line 169
    iget-object v6, p0, Ljhc;->s:Lwyx;

    .line 170
    .line 171
    const/4 v7, 0x0

    .line 172
    if-nez v6, :cond_4

    .line 173
    .line 174
    move-object v5, v7

    .line 175
    goto :goto_0

    .line 176
    :cond_4
    invoke-static {v6}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 177
    .line 178
    .line 179
    move-result-object v6

    .line 180
    new-instance v10, Ljhb;

    .line 181
    .line 182
    invoke-direct {v10, v8}, Ljhb;-><init>(I)V

    .line 183
    .line 184
    .line 185
    invoke-interface {v6, v10}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 186
    .line 187
    .line 188
    move-result-object v6

    .line 189
    invoke-interface {v6, v5}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 190
    .line 191
    .line 192
    move-result-object v5

    .line 193
    check-cast v5, Lwyx;

    .line 194
    .line 195
    :goto_0
    invoke-static {v4, v5}, Lwcs;->ae(Ljava/util/List;Ljava/lang/Object;)Z

    .line 196
    .line 197
    .line 198
    move-result v4

    .line 199
    if-eqz v4, :cond_5

    .line 200
    .line 201
    iget-object v4, p0, Ljhc;->r:Lorm;

    .line 202
    .line 203
    if-eqz v4, :cond_5

    .line 204
    .line 205
    invoke-virtual {v4}, Lorm;->B()Z

    .line 206
    .line 207
    .line 208
    move-result v4

    .line 209
    if-eqz v4, :cond_8

    .line 210
    .line 211
    :cond_5
    new-instance v4, Ljex;

    .line 212
    .line 213
    invoke-direct {v4, v2, v9, v2, v9}, Ljex;-><init>(ZZZI)V

    .line 214
    .line 215
    .line 216
    check-cast v3, Ljfu;

    .line 217
    .line 218
    iget-object v2, p0, Ljhc;->w:Ljfa;

    .line 219
    .line 220
    invoke-interface {v2}, Ljfa;->g()Z

    .line 221
    .line 222
    .line 223
    move-result v5

    .line 224
    if-eqz v5, :cond_6

    .line 225
    .line 226
    invoke-interface {v2}, Ljfa;->c()Lj$/time/Duration;

    .line 227
    .line 228
    .line 229
    move-result-object v5

    .line 230
    invoke-interface {v3, v5}, Ljfu;->o(Lj$/time/Duration;)V

    .line 231
    .line 232
    .line 233
    :cond_6
    iget-object v5, p0, Ljhc;->r:Lorm;

    .line 234
    .line 235
    invoke-static {v5}, Lory;->f(Ljava/util/concurrent/Future;)V

    .line 236
    .line 237
    .line 238
    iput-object v7, p0, Ljhc;->r:Lorm;

    .line 239
    .line 240
    iput-object v0, p0, Ljhc;->s:Lwyx;

    .line 241
    .line 242
    invoke-virtual {p0}, Lhec;->B()Landroid/content/Context;

    .line 243
    .line 244
    .line 245
    move-result-object v5

    .line 246
    invoke-interface {v2, v5, v0, v4}, Ljfa;->b(Landroid/content/Context;Ljava/util/List;Ljex;)Lorm;

    .line 247
    .line 248
    .line 249
    move-result-object v6

    .line 250
    new-instance v7, Lorv;

    .line 251
    .line 252
    invoke-direct {v7}, Lorv;-><init>()V

    .line 253
    .line 254
    .line 255
    move-object v2, v0

    .line 256
    new-instance v0, Lgnr;

    .line 257
    .line 258
    const/4 v4, 0x5

    .line 259
    const/4 v5, 0x0

    .line 260
    move-object v1, p0

    .line 261
    invoke-direct/range {v0 .. v5}, Lgnr;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[C)V

    .line 262
    .line 263
    .line 264
    invoke-virtual {v7, v0}, Lorv;->d(Ljava/util/function/Consumer;)V

    .line 265
    .line 266
    .line 267
    new-instance v0, Lgnr;

    .line 268
    .line 269
    const/4 v4, 0x6

    .line 270
    invoke-direct/range {v0 .. v5}, Lgnr;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[C)V

    .line 271
    .line 272
    .line 273
    invoke-virtual {v7, v0}, Lorv;->c(Ljava/util/function/Consumer;)V

    .line 274
    .line 275
    .line 276
    sget-object v0, Lnqi;->b:Lnqi;

    .line 277
    .line 278
    iput-object v0, v7, Lorv;->a:Ljava/util/concurrent/Executor;

    .line 279
    .line 280
    invoke-virtual {v7}, Lorv;->a()Lorh;

    .line 281
    .line 282
    .line 283
    move-result-object v0

    .line 284
    invoke-virtual {v6, v0}, Lorm;->E(Lorh;)V

    .line 285
    .line 286
    .line 287
    iput-object v6, p0, Ljhc;->r:Lorm;

    .line 288
    .line 289
    goto :goto_1

    .line 290
    :cond_7
    invoke-super/range {p0 .. p1}, Lizj;->m(Lojj;)Z

    .line 291
    .line 292
    .line 293
    invoke-static {v0}, Ljnj;->a(Lqey;)Ljnj;

    .line 294
    .line 295
    .line 296
    move-result-object v0

    .line 297
    iget-object v0, v0, Ljnj;->b:Ljava/lang/String;

    .line 298
    .line 299
    iget-object v1, p0, Ljhc;->j:Lqhw;

    .line 300
    .line 301
    sget-object v3, Lgyn;->w:Lgyn;

    .line 302
    .line 303
    sget-object v4, Lxqp;->a:Lxqp;

    .line 304
    .line 305
    invoke-virtual {v4}, Laaxe;->n()Laawz;

    .line 306
    .line 307
    .line 308
    move-result-object v4

    .line 309
    invoke-virtual {v4}, Laawz;->O()V

    .line 310
    .line 311
    .line 312
    iget-object v5, v4, Laawz;->b:Laaxe;

    .line 313
    .line 314
    check-cast v5, Lxqp;

    .line 315
    .line 316
    iput v9, v5, Lxqp;->c:I

    .line 317
    .line 318
    iget v6, v5, Lxqp;->b:I

    .line 319
    .line 320
    or-int/2addr v6, v9

    .line 321
    iput v6, v5, Lxqp;->b:I

    .line 322
    .line 323
    sget-object v5, Lxqo;->c:Lxqo;

    .line 324
    .line 325
    invoke-virtual {v4}, Laawz;->O()V

    .line 326
    .line 327
    .line 328
    iget-object v6, v4, Laawz;->b:Laaxe;

    .line 329
    .line 330
    check-cast v6, Lxqp;

    .line 331
    .line 332
    iget v5, v5, Lxqo;->w:I

    .line 333
    .line 334
    iput v5, v6, Lxqp;->d:I

    .line 335
    .line 336
    iget v5, v6, Lxqp;->b:I

    .line 337
    .line 338
    or-int/2addr v5, v8

    .line 339
    iput v5, v6, Lxqp;->b:I

    .line 340
    .line 341
    invoke-virtual {v4}, Laawz;->O()V

    .line 342
    .line 343
    .line 344
    iget-object v5, v4, Laawz;->b:Laaxe;

    .line 345
    .line 346
    check-cast v5, Lxqp;

    .line 347
    .line 348
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 349
    .line 350
    .line 351
    iget v6, v5, Lxqp;->b:I

    .line 352
    .line 353
    or-int/lit16 v6, v6, 0x400

    .line 354
    .line 355
    iput v6, v5, Lxqp;->b:I

    .line 356
    .line 357
    iput-object v0, v5, Lxqp;->l:Ljava/lang/String;

    .line 358
    .line 359
    invoke-virtual {v4}, Laawz;->J()Laaxe;

    .line 360
    .line 361
    .line 362
    move-result-object v0

    .line 363
    new-array v4, v9, [Ljava/lang/Object;

    .line 364
    .line 365
    aput-object v0, v4, v2

    .line 366
    .line 367
    invoke-interface {v1, v3, v4}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 368
    .line 369
    .line 370
    :cond_8
    :goto_1
    move v2, v9

    .line 371
    goto :goto_3

    .line 372
    :cond_9
    :goto_2
    invoke-super/range {p0 .. p1}, Lizj;->m(Lojj;)Z

    .line 373
    .line 374
    .line 375
    move-result v2

    .line 376
    :cond_a
    :goto_3
    return v2
.end method

.method protected final t()Ljava/lang/CharSequence;
    .locals 1

    .line 1
    invoke-virtual {p0}, Lhec;->B()Landroid/content/Context;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    const v0, 0x7f14031c

    .line 6
    .line 7
    .line 8
    invoke-virtual {p0, v0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    return-object p0
.end method

.method protected final u(Ljava/util/Map;Lojw;)V
    .locals 0

    .line 1
    invoke-super {p0, p1, p2}, Lizj;->u(Ljava/util/Map;Lojw;)V

    .line 2
    .line 3
    .line 4
    iget-object p1, p0, Ljhc;->e:Lpnp;

    .line 5
    .line 6
    instance-of p2, p1, Ljfu;

    .line 7
    .line 8
    if-eqz p2, :cond_0

    .line 9
    .line 10
    check-cast p1, Ljfu;

    .line 11
    .line 12
    new-instance p2, Lacjv;

    .line 13
    .line 14
    invoke-direct {p2, p0}, Lacjv;-><init>(Ljhc;)V

    .line 15
    .line 16
    .line 17
    invoke-interface {p1, p2}, Ljfu;->K(Lacjv;)V

    .line 18
    .line 19
    .line 20
    :cond_0
    return-void
.end method

.method protected final v()V
    .locals 2

    .line 1
    iget-object v0, p0, Ljhc;->r:Lorm;

    .line 2
    .line 3
    invoke-static {v0}, Lory;->f(Ljava/util/concurrent/Future;)V

    .line 4
    .line 5
    .line 6
    const/4 v0, 0x0

    .line 7
    iput-object v0, p0, Ljhc;->r:Lorm;

    .line 8
    .line 9
    iput-object v0, p0, Ljhc;->s:Lwyx;

    .line 10
    .line 11
    iget-object v1, p0, Ljhc;->w:Ljfa;

    .line 12
    .line 13
    invoke-interface {v1}, Ljfa;->e()V

    .line 14
    .line 15
    .line 16
    invoke-super {p0}, Lizj;->v()V

    .line 17
    .line 18
    .line 19
    iput-object v0, p0, Ljhc;->t:Ljwu;

    .line 20
    .line 21
    return-void
.end method

.method protected final w()Z
    .locals 1

    .line 1
    iget-object p0, p0, Ljhc;->f:Lqge;

    .line 2
    .line 3
    sget-object v0, Lqge;->b:Lqge;

    .line 4
    .line 5
    if-ne p0, v0, :cond_0

    .line 6
    .line 7
    const/4 p0, 0x1

    .line 8
    goto :goto_0

    .line 9
    :cond_0
    const/4 p0, 0x0

    .line 10
    :goto_0
    return p0
.end method
