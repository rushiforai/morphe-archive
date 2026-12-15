.class public final Lhtb;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final f:Lfhf;

.field private static final g:Lxhg;

.field private static final h:Lrmc;

.field private static final i:Lxaf;


# instance fields
.field public final a:Lqhw;

.field public b:Ladds;

.field public c:Lrco;

.field public d:Lwyx;

.field public e:Lhsv;

.field private final j:Ladci;

.field private final k:Lacjv;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    new-instance v0, Lfhf;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lhtb;->f:Lfhf;

    .line 7
    .line 8
    const-string v0, "com/google/android/apps/inputmethod/libs/jarvis/WritingToolsSmartReplyController"

    .line 9
    .line 10
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    sput-object v0, Lhtb;->g:Lxhg;

    .line 15
    .line 16
    new-instance v0, Lrmc;

    .line 17
    .line 18
    sget-object v1, Lxed;->a:Lwyx;

    .line 19
    .line 20
    const-string v2, "of(...)"

    .line 21
    .line 22
    invoke-static {v1, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 23
    .line 24
    .line 25
    const-string v2, ""

    .line 26
    .line 27
    invoke-direct {v0, v1, v2}, Lrmc;-><init>(Ljava/util/List;Ljava/lang/String;)V

    .line 28
    .line 29
    .line 30
    sput-object v0, Lhtb;->h:Lrmc;

    .line 31
    .line 32
    sget-object v0, Lova;->b:Lova;

    .line 33
    .line 34
    new-instance v1, Lxev;

    .line 35
    .line 36
    invoke-direct {v1, v0}, Lxev;-><init>(Ljava/lang/Object;)V

    .line 37
    .line 38
    .line 39
    sput-object v1, Lhtb;->i:Lxaf;

    .line 40
    .line 41
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lqhw;Lacjv;)V
    .locals 2

    .line 1
    const-string v0, "context"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "metrics"

    .line 7
    .line 8
    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    invoke-virtual {p1}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 12
    .line 13
    .line 14
    move-result-object v1

    .line 15
    if-eqz v1, :cond_0

    .line 16
    .line 17
    move-object p1, v1

    .line 18
    :cond_0
    :try_start_0
    invoke-static {p1}, Lnyw;->b(Landroid/content/Context;)Lacwc;

    .line 19
    .line 20
    .line 21
    move-result-object p1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 22
    goto :goto_0

    .line 23
    :catchall_0
    move-exception p1

    .line 24
    invoke-static {p1}, Lacsp;->O(Ljava/lang/Throwable;)Ljava/lang/Object;

    .line 25
    .line 26
    .line 27
    move-result-object p1

    .line 28
    :goto_0
    invoke-static {p1}, Lactm;->a(Ljava/lang/Object;)Ljava/lang/Throwable;

    .line 29
    .line 30
    .line 31
    move-result-object v1

    .line 32
    if-eqz v1, :cond_1

    .line 33
    .line 34
    sget-object p1, Lnqi;->a:Lnqi;

    .line 35
    .line 36
    const-string v1, "getUiExecutor(...)"

    .line 37
    .line 38
    invoke-static {p1, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 39
    .line 40
    .line 41
    new-instance v1, Laddl;

    .line 42
    .line 43
    invoke-direct {v1, p1}, Laddl;-><init>(Ljava/util/concurrent/Executor;)V

    .line 44
    .line 45
    .line 46
    move-object p1, v1

    .line 47
    :cond_1
    check-cast p1, Lacwc;

    .line 48
    .line 49
    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 50
    .line 51
    .line 52
    const-string v0, "uiContext"

    .line 53
    .line 54
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 55
    .line 56
    .line 57
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 58
    .line 59
    .line 60
    iput-object p2, p0, Lhtb;->a:Lqhw;

    .line 61
    .line 62
    iput-object p3, p0, Lhtb;->k:Lacjv;

    .line 63
    .line 64
    new-instance p2, Ladfb;

    .line 65
    .line 66
    const/4 p3, 0x0

    .line 67
    invoke-direct {p2, p3}, Laddu;-><init>(Ladds;)V

    .line 68
    .line 69
    .line 70
    invoke-static {p2, p1}, Lzws;->G(Lacwa;Lacwc;)Lacwc;

    .line 71
    .line 72
    .line 73
    move-result-object p1

    .line 74
    invoke-static {p1}, Ladcl;->g(Lacwc;)Ladci;

    .line 75
    .line 76
    .line 77
    move-result-object p1

    .line 78
    iput-object p1, p0, Lhtb;->j:Ladci;

    .line 79
    .line 80
    sget-object p1, Lxtw;->n:Lxtw;

    .line 81
    .line 82
    invoke-static {p1}, Lrco;->t(Lxtw;)Lrco;

    .line 83
    .line 84
    .line 85
    move-result-object p1

    .line 86
    iput-object p1, p0, Lhtb;->c:Lrco;

    .line 87
    .line 88
    sget-object p1, Lxed;->a:Lwyx;

    .line 89
    .line 90
    const-string p2, "of(...)"

    .line 91
    .line 92
    invoke-static {p1, p2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 93
    .line 94
    .line 95
    iput-object p1, p0, Lhtb;->d:Lwyx;

    .line 96
    .line 97
    return-void
.end method

.method private final k(Lrco;Lacvx;)Ljava/lang/Object;
    .locals 0

    .line 1
    iput-object p1, p0, Lhtb;->c:Lrco;

    .line 2
    .line 3
    iget-object p0, p0, Lhtb;->k:Lacjv;

    .line 4
    .line 5
    iget-object p0, p0, Lacjv;->a:Ljava/lang/Object;

    .line 6
    .line 7
    check-cast p0, Lhsn;

    .line 8
    .line 9
    iput-object p1, p0, Lhsn;->n:Lrco;

    .line 10
    .line 11
    invoke-interface {p2}, Lacvx;->dm()Lacwc;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    invoke-static {p0}, Lacyz;->D(Lacwc;)V

    .line 16
    .line 17
    .line 18
    sget-object p0, Lactx;->a:Lactx;

    .line 19
    .line 20
    return-object p0
.end method

.method private final l()V
    .locals 2

    .line 1
    iget-object v0, p0, Lhtb;->b:Ladds;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    invoke-interface {v0, v1}, Ladds;->t(Ljava/util/concurrent/CancellationException;)V

    .line 7
    .line 8
    .line 9
    :cond_0
    iput-object v1, p0, Lhtb;->b:Ladds;

    .line 10
    .line 11
    iget-object p0, p0, Lhtb;->j:Ladci;

    .line 12
    .line 13
    check-cast p0, Ladlb;

    .line 14
    .line 15
    iget-object p0, p0, Ladlb;->a:Lacwc;

    .line 16
    .line 17
    sget-object v0, Ladds;->d:Lcin;

    .line 18
    .line 19
    invoke-interface {p0, v0}, Lacwc;->get(Lacwb;)Lacwa;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    check-cast p0, Ladds;

    .line 24
    .line 25
    if-eqz p0, :cond_1

    .line 26
    .line 27
    invoke-interface {p0}, Ladds;->q()Ladah;

    .line 28
    .line 29
    .line 30
    move-result-object p0

    .line 31
    invoke-interface {p0}, Ladah;->a()Ljava/util/Iterator;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 36
    .line 37
    .line 38
    move-result v0

    .line 39
    if-eqz v0, :cond_1

    .line 40
    .line 41
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 42
    .line 43
    .line 44
    move-result-object v0

    .line 45
    check-cast v0, Ladds;

    .line 46
    .line 47
    invoke-interface {v0, v1}, Ladds;->t(Ljava/util/concurrent/CancellationException;)V

    .line 48
    .line 49
    .line 50
    goto :goto_0

    .line 51
    :cond_1
    return-void
.end method


# virtual methods
.method public final a(Lacxw;)V
    .locals 4

    .line 1
    invoke-direct {p0}, Lhtb;->l()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Lhtb;->j:Ladci;

    .line 5
    .line 6
    const/4 v1, 0x2

    .line 7
    const/4 v2, 0x1

    .line 8
    const/4 v3, 0x0

    .line 9
    invoke-static {v0, v3, v1, p1, v2}, Lacyz;->n(Ladci;Lacwc;ILacxw;I)Ladds;

    .line 10
    .line 11
    .line 12
    move-result-object p1

    .line 13
    iput-object p1, p0, Lhtb;->b:Ladds;

    .line 14
    .line 15
    new-instance v0, Ldnh;

    .line 16
    .line 17
    const/16 v1, 0x10

    .line 18
    .line 19
    invoke-direct {v0, p0, p1, v1}, Ldnh;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 20
    .line 21
    .line 22
    invoke-interface {p1, v0}, Ladds;->z(Lacxs;)V

    .line 23
    .line 24
    .line 25
    invoke-interface {p1}, Ladds;->jP()V

    .line 26
    .line 27
    .line 28
    return-void
.end method

.method public final b()V
    .locals 2

    .line 1
    invoke-direct {p0}, Lhtb;->l()V

    .line 2
    .line 3
    .line 4
    sget-object v0, Lxtw;->n:Lxtw;

    .line 5
    .line 6
    invoke-static {v0}, Lrco;->t(Lxtw;)Lrco;

    .line 7
    .line 8
    .line 9
    move-result-object v0

    .line 10
    iput-object v0, p0, Lhtb;->c:Lrco;

    .line 11
    .line 12
    sget-object v0, Lxed;->a:Lwyx;

    .line 13
    .line 14
    const-string v1, "of(...)"

    .line 15
    .line 16
    invoke-static {v0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 17
    .line 18
    .line 19
    iput-object v0, p0, Lhtb;->d:Lwyx;

    .line 20
    .line 21
    const/4 v0, 0x0

    .line 22
    iput-object v0, p0, Lhtb;->e:Lhsv;

    .line 23
    .line 24
    return-void
.end method

.method public final c(Lhzh;)Lrmc;
    .locals 1

    .line 1
    iget-object p0, p0, Lhtb;->c:Lrco;

    .line 2
    .line 3
    iget-object p0, p0, Lrco;->g:Lj$/util/Optional;

    .line 4
    .line 5
    const-string v0, "conversationData(...)"

    .line 6
    .line 7
    invoke-static {p0, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 8
    .line 9
    .line 10
    invoke-static {p0}, Lacyo;->E(Lj$/util/Optional;)Ljava/lang/Object;

    .line 11
    .line 12
    .line 13
    move-result-object p0

    .line 14
    check-cast p0, Lrmc;

    .line 15
    .line 16
    if-nez p0, :cond_0

    .line 17
    .line 18
    invoke-virtual {p1}, Lhzh;->c()Lrco;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    invoke-static {p0}, Lrco;->u(Lrco;)Lrmc;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    if-nez p0, :cond_0

    .line 27
    .line 28
    sget-object p0, Lhtb;->h:Lrmc;

    .line 29
    .line 30
    :cond_0
    return-object p0
.end method

.method public final d(Lhzh;ILovd;Lacvx;)Ljava/lang/Object;
    .locals 4

    .line 1
    instance-of v0, p4, Lhsw;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    move-object v0, p4

    .line 6
    check-cast v0, Lhsw;

    .line 7
    .line 8
    iget v1, v0, Lhsw;->d:I

    .line 9
    .line 10
    const/high16 v2, -0x80000000

    .line 11
    .line 12
    and-int v3, v1, v2

    .line 13
    .line 14
    if-eqz v3, :cond_0

    .line 15
    .line 16
    sub-int/2addr v1, v2

    .line 17
    iput v1, v0, Lhsw;->d:I

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    new-instance v0, Lhsw;

    .line 21
    .line 22
    invoke-direct {v0, p0, p4}, Lhsw;-><init>(Lhtb;Lacvx;)V

    .line 23
    .line 24
    .line 25
    :goto_0
    iget-object p4, v0, Lhsw;->b:Ljava/lang/Object;

    .line 26
    .line 27
    sget-object v1, Lacwf;->a:Lacwf;

    .line 28
    .line 29
    iget v2, v0, Lhsw;->d:I

    .line 30
    .line 31
    const/4 v3, 0x1

    .line 32
    if-eqz v2, :cond_2

    .line 33
    .line 34
    if-ne v2, v3, :cond_1

    .line 35
    .line 36
    iget-boolean p1, v0, Lhsw;->a:Z

    .line 37
    .line 38
    :try_start_0
    invoke-static {p4}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_0
    .catch Ljava/util/concurrent/CancellationException; {:try_start_0 .. :try_end_0} :catch_1
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 39
    .line 40
    .line 41
    goto/16 :goto_1

    .line 42
    .line 43
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 44
    .line 45
    const-string p1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 46
    .line 47
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 48
    .line 49
    .line 50
    throw p0

    .line 51
    :cond_2
    invoke-static {p4}, Lacsp;->P(Ljava/lang/Object;)V

    .line 52
    .line 53
    .line 54
    invoke-interface {v0}, Lacvx;->dm()Lacwc;

    .line 55
    .line 56
    .line 57
    move-result-object p4

    .line 58
    invoke-static {p4}, Lacyz;->D(Lacwc;)V

    .line 59
    .line 60
    .line 61
    new-instance p4, Lhsv;

    .line 62
    .line 63
    invoke-direct {p4, p2, p3}, Lhsv;-><init>(ILovd;)V

    .line 64
    .line 65
    .line 66
    iput-object p4, p0, Lhtb;->e:Lhsv;

    .line 67
    .line 68
    iget-boolean p2, p3, Lovd;->d:Z

    .line 69
    .line 70
    iget-object p4, p3, Lovd;->c:Lj$/util/Optional;

    .line 71
    .line 72
    const-string v2, "suggestionDraft(...)"

    .line 73
    .line 74
    invoke-static {p4, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 75
    .line 76
    .line 77
    invoke-static {p4}, Lacyo;->E(Lj$/util/Optional;)Ljava/lang/Object;

    .line 78
    .line 79
    .line 80
    move-result-object p4

    .line 81
    check-cast p4, Ljava/lang/String;

    .line 82
    .line 83
    if-eqz p4, :cond_4

    .line 84
    .line 85
    invoke-virtual {p1, p3}, Lhzh;->r(Lovd;)V

    .line 86
    .line 87
    .line 88
    iget-object p0, p0, Lhtb;->k:Lacjv;

    .line 89
    .line 90
    invoke-static {}, Lovv;->a()Lovt;

    .line 91
    .line 92
    .line 93
    move-result-object p3

    .line 94
    invoke-virtual {p3, p4}, Lovt;->i(Ljava/lang/String;)V

    .line 95
    .line 96
    .line 97
    const/4 p4, 0x0

    .line 98
    invoke-virtual {p3, p4}, Lovt;->d(I)V

    .line 99
    .line 100
    .line 101
    const-wide/16 v0, 0x0

    .line 102
    .line 103
    invoke-virtual {p3, v0, v1}, Lovt;->g(D)V

    .line 104
    .line 105
    .line 106
    sget-object p4, Lovu;->b:Lovu;

    .line 107
    .line 108
    invoke-static {p4}, Lj$/util/Optional;->of(Ljava/lang/Object;)Lj$/util/Optional;

    .line 109
    .line 110
    .line 111
    move-result-object p4

    .line 112
    invoke-virtual {p3, p4}, Lovt;->k(Lj$/util/Optional;)V

    .line 113
    .line 114
    .line 115
    invoke-virtual {p1}, Lhzh;->l()Ljava/lang/String;

    .line 116
    .line 117
    .line 118
    move-result-object p1

    .line 119
    if-nez p1, :cond_3

    .line 120
    .line 121
    const-string p1, ""

    .line 122
    .line 123
    :cond_3
    invoke-virtual {p3, p1}, Lovt;->h(Ljava/lang/String;)V

    .line 124
    .line 125
    .line 126
    sget-object p1, Lovr;->d:Lovr;

    .line 127
    .line 128
    invoke-virtual {p3, p1}, Lovt;->b(Lovr;)V

    .line 129
    .line 130
    .line 131
    invoke-virtual {p3, p2}, Lovt;->e(Z)V

    .line 132
    .line 133
    .line 134
    invoke-virtual {p3}, Lovt;->a()Lovv;

    .line 135
    .line 136
    .line 137
    move-result-object p1

    .line 138
    invoke-static {p1}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 139
    .line 140
    .line 141
    move-result-object p1

    .line 142
    invoke-virtual {p0, p1}, Lacjv;->ah(Lwyx;)V

    .line 143
    .line 144
    .line 145
    sget-object v1, Lactx;->a:Lactx;

    .line 146
    .line 147
    return-object v1

    .line 148
    :cond_4
    iget-object p4, p0, Lhtb;->k:Lacjv;

    .line 149
    .line 150
    invoke-virtual {p4}, Lacjv;->aj()V

    .line 151
    .line 152
    .line 153
    invoke-interface {v0}, Lacvx;->dm()Lacwc;

    .line 154
    .line 155
    .line 156
    move-result-object p4

    .line 157
    invoke-static {p4}, Lacyz;->D(Lacwc;)V

    .line 158
    .line 159
    .line 160
    iget-object p4, p3, Lovd;->b:Lj$/util/Optional;

    .line 161
    .line 162
    const-string v2, "actualInstruction(...)"

    .line 163
    .line 164
    invoke-static {p4, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 165
    .line 166
    .line 167
    invoke-static {p4}, Lacyo;->E(Lj$/util/Optional;)Ljava/lang/Object;

    .line 168
    .line 169
    .line 170
    move-result-object p4

    .line 171
    check-cast p4, Ljava/lang/String;

    .line 172
    .line 173
    if-nez p4, :cond_5

    .line 174
    .line 175
    iget-object p4, p3, Lovd;->a:Ljava/lang/String;

    .line 176
    .line 177
    :cond_5
    iget-object p3, p0, Lhtb;->c:Lrco;

    .line 178
    .line 179
    invoke-static {p3}, Lrco;->r(Lrco;)Lrcm;

    .line 180
    .line 181
    .line 182
    move-result-object p3

    .line 183
    invoke-static {p4}, Lj$/util/Optional;->of(Ljava/lang/Object;)Lj$/util/Optional;

    .line 184
    .line 185
    .line 186
    move-result-object p4

    .line 187
    invoke-virtual {p3, p4}, Lrcm;->i(Lj$/util/Optional;)V

    .line 188
    .line 189
    .line 190
    invoke-virtual {p3}, Lrcm;->a()Lrco;

    .line 191
    .line 192
    .line 193
    move-result-object p3

    .line 194
    :try_start_1
    invoke-virtual {p1, p3}, Lhzh;->h(Lrco;)Lycb;

    .line 195
    .line 196
    .line 197
    move-result-object p1

    .line 198
    const-string p3, "getGenAiResponseForPrompt(...)"

    .line 199
    .line 200
    invoke-static {p1, p3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 201
    .line 202
    .line 203
    iput-boolean p2, v0, Lhsw;->a:Z

    .line 204
    .line 205
    iput v3, v0, Lhsw;->d:I

    .line 206
    .line 207
    invoke-static {p1, v0}, Lacyz;->q(Lycb;Lacvx;)Ljava/lang/Object;

    .line 208
    .line 209
    .line 210
    move-result-object p4

    .line 211
    if-eq p4, v1, :cond_8

    .line 212
    .line 213
    move p1, p2

    .line 214
    :goto_1
    check-cast p4, Lwyx;
    :try_end_1
    .catch Ljava/util/concurrent/CancellationException; {:try_start_1 .. :try_end_1} :catch_1
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_0

    .line 215
    .line 216
    invoke-static {p4}, Lacyo;->c(Ljava/lang/Object;)V

    .line 217
    .line 218
    .line 219
    invoke-virtual {p4}, Lwyx;->isEmpty()Z

    .line 220
    .line 221
    .line 222
    move-result p2

    .line 223
    if-eqz p2, :cond_6

    .line 224
    .line 225
    new-instance p1, Lhro;

    .line 226
    .line 227
    const/16 p2, 0xf

    .line 228
    .line 229
    invoke-direct {p1, p2}, Lhro;-><init>(I)V

    .line 230
    .line 231
    .line 232
    invoke-static {p1}, Lipw;->c(Ljava/util/function/Function;)V

    .line 233
    .line 234
    .line 235
    iget-object p0, p0, Lhtb;->k:Lacjv;

    .line 236
    .line 237
    sget-object p1, Lovw;->b:Lovw;

    .line 238
    .line 239
    invoke-virtual {p0, p1}, Lacjv;->ai(Lovw;)V

    .line 240
    .line 241
    .line 242
    sget-object v1, Lactx;->a:Lactx;

    .line 243
    .line 244
    goto :goto_3

    .line 245
    :cond_6
    iget-object p0, p0, Lhtb;->k:Lacjv;

    .line 246
    .line 247
    new-instance p2, Ljava/util/ArrayList;

    .line 248
    .line 249
    const/16 p3, 0xa

    .line 250
    .line 251
    invoke-static {p4, p3}, Lzws;->aw(Ljava/lang/Iterable;I)I

    .line 252
    .line 253
    .line 254
    move-result p3

    .line 255
    invoke-direct {p2, p3}, Ljava/util/ArrayList;-><init>(I)V

    .line 256
    .line 257
    .line 258
    invoke-interface {p4}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 259
    .line 260
    .line 261
    move-result-object p3

    .line 262
    :goto_2
    invoke-interface {p3}, Ljava/util/Iterator;->hasNext()Z

    .line 263
    .line 264
    .line 265
    move-result p4

    .line 266
    if-eqz p4, :cond_7

    .line 267
    .line 268
    invoke-interface {p3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 269
    .line 270
    .line 271
    move-result-object p4

    .line 272
    check-cast p4, Lhzc;

    .line 273
    .line 274
    iget-object p4, p4, Lhzc;->a:Lovv;

    .line 275
    .line 276
    new-instance v0, Lovt;

    .line 277
    .line 278
    invoke-direct {v0, p4}, Lovt;-><init>(Lovv;)V

    .line 279
    .line 280
    .line 281
    sget-object p4, Lovu;->b:Lovu;

    .line 282
    .line 283
    invoke-static {p4}, Lj$/util/Optional;->of(Ljava/lang/Object;)Lj$/util/Optional;

    .line 284
    .line 285
    .line 286
    move-result-object p4

    .line 287
    invoke-virtual {v0, p4}, Lovt;->k(Lj$/util/Optional;)V

    .line 288
    .line 289
    .line 290
    invoke-virtual {v0, p1}, Lovt;->e(Z)V

    .line 291
    .line 292
    .line 293
    invoke-virtual {v0}, Lovt;->a()Lovv;

    .line 294
    .line 295
    .line 296
    move-result-object p4

    .line 297
    invoke-interface {p2, p4}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 298
    .line 299
    .line 300
    goto :goto_2

    .line 301
    :cond_7
    invoke-static {p2}, Lwcs;->aL(Ljava/util/Collection;)Lwyx;

    .line 302
    .line 303
    .line 304
    move-result-object p1

    .line 305
    invoke-virtual {p0, p1}, Lacjv;->ah(Lwyx;)V

    .line 306
    .line 307
    .line 308
    sget-object v1, Lactx;->a:Lactx;

    .line 309
    .line 310
    goto :goto_3

    .line 311
    :catch_0
    move-exception p1

    .line 312
    sget-object p2, Lhtb;->g:Lxhg;

    .line 313
    .line 314
    invoke-virtual {p2}, Lxgw;->d()Lxhu;

    .line 315
    .line 316
    .line 317
    move-result-object p2

    .line 318
    check-cast p2, Lxhd;

    .line 319
    .line 320
    invoke-interface {p2, p1}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 321
    .line 322
    .line 323
    move-result-object p1

    .line 324
    const/16 p2, 0x132

    .line 325
    .line 326
    const-string p3, "WritingToolsSmartReplyController.kt"

    .line 327
    .line 328
    const-string p4, "com/google/android/apps/inputmethod/libs/jarvis/WritingToolsSmartReplyController"

    .line 329
    .line 330
    const-string v0, "applyChipSelection"

    .line 331
    .line 332
    invoke-interface {p1, p4, v0, p2, p3}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 333
    .line 334
    .line 335
    move-result-object p1

    .line 336
    check-cast p1, Lxhd;

    .line 337
    .line 338
    const-string p2, "Failed to generate Smart Reply draft."

    .line 339
    .line 340
    invoke-interface {p1, p2}, Lxhd;->t(Ljava/lang/String;)V

    .line 341
    .line 342
    .line 343
    new-instance p1, Lhro;

    .line 344
    .line 345
    const/16 p2, 0xe

    .line 346
    .line 347
    invoke-direct {p1, p2}, Lhro;-><init>(I)V

    .line 348
    .line 349
    .line 350
    invoke-static {p1}, Lipw;->c(Ljava/util/function/Function;)V

    .line 351
    .line 352
    .line 353
    iget-object p0, p0, Lhtb;->k:Lacjv;

    .line 354
    .line 355
    sget-object p1, Lovw;->f:Lovw;

    .line 356
    .line 357
    invoke-virtual {p0, p1}, Lacjv;->ai(Lovw;)V

    .line 358
    .line 359
    .line 360
    sget-object v1, Lactx;->a:Lactx;

    .line 361
    .line 362
    :cond_8
    :goto_3
    return-object v1

    .line 363
    :catch_1
    move-exception p0

    .line 364
    throw p0
.end method

.method public final e(Lhzh;Lacvx;)Ljava/lang/Object;
    .locals 4

    .line 1
    instance-of v0, p2, Lhsx;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    move-object v0, p2

    .line 6
    check-cast v0, Lhsx;

    .line 7
    .line 8
    iget v1, v0, Lhsx;->c:I

    .line 9
    .line 10
    const/high16 v2, -0x80000000

    .line 11
    .line 12
    and-int v3, v1, v2

    .line 13
    .line 14
    if-eqz v3, :cond_0

    .line 15
    .line 16
    sub-int/2addr v1, v2

    .line 17
    iput v1, v0, Lhsx;->c:I

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    new-instance v0, Lhsx;

    .line 21
    .line 22
    invoke-direct {v0, p0, p2}, Lhsx;-><init>(Lhtb;Lacvx;)V

    .line 23
    .line 24
    .line 25
    :goto_0
    iget-object p0, v0, Lhsx;->a:Ljava/lang/Object;

    .line 26
    .line 27
    sget-object p2, Lacwf;->a:Lacwf;

    .line 28
    .line 29
    iget v1, v0, Lhsx;->c:I

    .line 30
    .line 31
    const/4 v2, 0x1

    .line 32
    if-eqz v1, :cond_2

    .line 33
    .line 34
    if-ne v1, v2, :cond_1

    .line 35
    .line 36
    :try_start_0
    invoke-static {p0}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_0
    .catch Ljava/util/concurrent/CancellationException; {:try_start_0 .. :try_end_0} :catch_1
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 37
    .line 38
    .line 39
    goto :goto_1

    .line 40
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 41
    .line 42
    const-string p1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 43
    .line 44
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 45
    .line 46
    .line 47
    throw p0

    .line 48
    :cond_2
    invoke-static {p0}, Lacsp;->P(Ljava/lang/Object;)V

    .line 49
    .line 50
    .line 51
    :try_start_1
    invoke-virtual {p1}, Lhzh;->k()Lycb;

    .line 52
    .line 53
    .line 54
    move-result-object p0

    .line 55
    iput v2, v0, Lhsx;->c:I

    .line 56
    .line 57
    invoke-static {p0, v0}, Lacyz;->q(Lycb;Lacvx;)Ljava/lang/Object;

    .line 58
    .line 59
    .line 60
    move-result-object p0

    .line 61
    if-eq p0, p2, :cond_3

    .line 62
    .line 63
    :goto_1
    invoke-static {p0}, Lacyo;->c(Ljava/lang/Object;)V

    .line 64
    .line 65
    .line 66
    move-object p2, p0

    .line 67
    check-cast p2, Louo;
    :try_end_1
    .catch Ljava/util/concurrent/CancellationException; {:try_start_1 .. :try_end_1} :catch_1
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_0

    .line 68
    .line 69
    goto :goto_2

    .line 70
    :catch_0
    move-exception p0

    .line 71
    sget-object p1, Lhtb;->g:Lxhg;

    .line 72
    .line 73
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 74
    .line 75
    .line 76
    move-result-object p1

    .line 77
    check-cast p1, Lxhd;

    .line 78
    .line 79
    invoke-interface {p1, p0}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 80
    .line 81
    .line 82
    move-result-object p0

    .line 83
    const/16 p1, 0x156

    .line 84
    .line 85
    const-string p2, "WritingToolsSmartReplyController.kt"

    .line 86
    .line 87
    const-string v0, "com/google/android/apps/inputmethod/libs/jarvis/WritingToolsSmartReplyController"

    .line 88
    .line 89
    const-string v1, "loadSessionStateOrDefault"

    .line 90
    .line 91
    invoke-interface {p0, v0, v1, p1, p2}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 92
    .line 93
    .line 94
    move-result-object p0

    .line 95
    check-cast p0, Lxhd;

    .line 96
    .line 97
    const-string p1, "Failed to load Jarvis Prompt session state."

    .line 98
    .line 99
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 100
    .line 101
    .line 102
    sget-object p2, Louo;->a:Louo;

    .line 103
    .line 104
    invoke-static {p2}, Lacyo;->c(Ljava/lang/Object;)V

    .line 105
    .line 106
    .line 107
    :cond_3
    :goto_2
    return-object p2

    .line 108
    :catch_1
    move-exception p0

    .line 109
    throw p0
.end method

.method public final f(Lhzh;Lrco;Lacvx;)Ljava/lang/Object;
    .locals 4

    .line 1
    instance-of v0, p3, Lhsy;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    move-object v0, p3

    .line 6
    check-cast v0, Lhsy;

    .line 7
    .line 8
    iget v1, v0, Lhsy;->c:I

    .line 9
    .line 10
    const/high16 v2, -0x80000000

    .line 11
    .line 12
    and-int v3, v1, v2

    .line 13
    .line 14
    if-eqz v3, :cond_0

    .line 15
    .line 16
    sub-int/2addr v1, v2

    .line 17
    iput v1, v0, Lhsy;->c:I

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    new-instance v0, Lhsy;

    .line 21
    .line 22
    invoke-direct {v0, p0, p3}, Lhsy;-><init>(Lhtb;Lacvx;)V

    .line 23
    .line 24
    .line 25
    :goto_0
    iget-object p0, v0, Lhsy;->a:Ljava/lang/Object;

    .line 26
    .line 27
    sget-object p3, Lacwf;->a:Lacwf;

    .line 28
    .line 29
    iget v1, v0, Lhsy;->c:I

    .line 30
    .line 31
    const/4 v2, 0x1

    .line 32
    if-eqz v1, :cond_2

    .line 33
    .line 34
    if-ne v1, v2, :cond_1

    .line 35
    .line 36
    iget-object p2, v0, Lhsy;->d:Lrco;

    .line 37
    .line 38
    :try_start_0
    invoke-static {p0}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_0
    .catch Ljava/util/concurrent/CancellationException; {:try_start_0 .. :try_end_0} :catch_1
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 39
    .line 40
    .line 41
    goto :goto_1

    .line 42
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 43
    .line 44
    const-string p1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 45
    .line 46
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 47
    .line 48
    .line 49
    throw p0

    .line 50
    :cond_2
    invoke-static {p0}, Lacsp;->P(Ljava/lang/Object;)V

    .line 51
    .line 52
    .line 53
    :try_start_1
    sget-object p0, Lhtb;->i:Lxaf;

    .line 54
    .line 55
    invoke-virtual {p1, p2, p0}, Lhzh;->f(Lrco;Lxaf;)Lycb;

    .line 56
    .line 57
    .line 58
    move-result-object p0

    .line 59
    iput-object p2, v0, Lhsy;->d:Lrco;

    .line 60
    .line 61
    iput v2, v0, Lhsy;->c:I

    .line 62
    .line 63
    invoke-static {p0, v0}, Lacyz;->q(Lycb;Lacvx;)Ljava/lang/Object;

    .line 64
    .line 65
    .line 66
    move-result-object p0

    .line 67
    if-eq p0, p3, :cond_3

    .line 68
    .line 69
    :goto_1
    invoke-static {p0}, Lacyo;->c(Ljava/lang/Object;)V

    .line 70
    .line 71
    .line 72
    move-object p3, p0

    .line 73
    check-cast p3, Lrco;
    :try_end_1
    .catch Ljava/util/concurrent/CancellationException; {:try_start_1 .. :try_end_1} :catch_1
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_0

    .line 74
    .line 75
    goto :goto_2

    .line 76
    :catch_0
    move-exception p0

    .line 77
    sget-object p1, Lhtb;->g:Lxhg;

    .line 78
    .line 79
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 80
    .line 81
    .line 82
    move-result-object p1

    .line 83
    check-cast p1, Lxhd;

    .line 84
    .line 85
    invoke-interface {p1, p0}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 86
    .line 87
    .line 88
    move-result-object p0

    .line 89
    const/16 p1, 0x163

    .line 90
    .line 91
    const-string p3, "WritingToolsSmartReplyController.kt"

    .line 92
    .line 93
    const-string v0, "com/google/android/apps/inputmethod/libs/jarvis/WritingToolsSmartReplyController"

    .line 94
    .line 95
    const-string v1, "resolveZeroStateContext"

    .line 96
    .line 97
    invoke-interface {p0, v0, v1, p1, p3}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 98
    .line 99
    .line 100
    move-result-object p0

    .line 101
    check-cast p0, Lxhd;

    .line 102
    .line 103
    const-string p1, "Failed to resolve Smart Reply zero-state context."

    .line 104
    .line 105
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 106
    .line 107
    .line 108
    move-object p3, p2

    .line 109
    :cond_3
    :goto_2
    return-object p3

    .line 110
    :catch_1
    move-exception p0

    .line 111
    throw p0
.end method

.method public final g(Lhzh;Landroid/content/Context;Lacvx;)Ljava/lang/Object;
    .locals 23

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    move-object/from16 v0, p1

    .line 4
    .line 5
    move-object/from16 v2, p3

    .line 6
    .line 7
    instance-of v3, v2, Lhsz;

    .line 8
    .line 9
    if-eqz v3, :cond_0

    .line 10
    .line 11
    move-object v3, v2

    .line 12
    check-cast v3, Lhsz;

    .line 13
    .line 14
    iget v4, v3, Lhsz;->d:I

    .line 15
    .line 16
    const/high16 v5, -0x80000000

    .line 17
    .line 18
    and-int v6, v4, v5

    .line 19
    .line 20
    if-eqz v6, :cond_0

    .line 21
    .line 22
    sub-int/2addr v4, v5

    .line 23
    iput v4, v3, Lhsz;->d:I

    .line 24
    .line 25
    goto :goto_0

    .line 26
    :cond_0
    new-instance v3, Lhsz;

    .line 27
    .line 28
    invoke-direct {v3, v1, v2}, Lhsz;-><init>(Lhtb;Lacvx;)V

    .line 29
    .line 30
    .line 31
    :goto_0
    iget-object v2, v3, Lhsz;->b:Ljava/lang/Object;

    .line 32
    .line 33
    sget-object v4, Lacwf;->a:Lacwf;

    .line 34
    .line 35
    iget v5, v3, Lhsz;->d:I

    .line 36
    .line 37
    const/4 v6, 0x2

    .line 38
    const/4 v7, 0x6

    .line 39
    const/4 v8, 0x3

    .line 40
    const/4 v9, 0x5

    .line 41
    const/4 v10, 0x4

    .line 42
    const/4 v11, 0x1

    .line 43
    const/4 v12, 0x0

    .line 44
    packed-switch v5, :pswitch_data_0

    .line 45
    .line 46
    .line 47
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 48
    .line 49
    const-string v1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 50
    .line 51
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 52
    .line 53
    .line 54
    throw v0

    .line 55
    :pswitch_0
    invoke-static {v2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 56
    .line 57
    .line 58
    goto/16 :goto_b

    .line 59
    .line 60
    :pswitch_1
    iget-object v0, v3, Lhsz;->a:Ljava/lang/Object;

    .line 61
    .line 62
    iget-object v5, v3, Lhsz;->f:Lhzh;

    .line 63
    .line 64
    :try_start_0
    invoke-static {v2}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_0
    .catch Ljava/util/concurrent/CancellationException; {:try_start_0 .. :try_end_0} :catch_1
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 65
    .line 66
    .line 67
    goto/16 :goto_6

    .line 68
    .line 69
    :pswitch_2
    iget-object v0, v3, Lhsz;->a:Ljava/lang/Object;

    .line 70
    .line 71
    iget-object v5, v3, Lhsz;->f:Lhzh;

    .line 72
    .line 73
    :try_start_1
    invoke-static {v2}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_1
    .catch Ljava/util/concurrent/CancellationException; {:try_start_1 .. :try_end_1} :catch_1
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_0

    .line 74
    .line 75
    .line 76
    goto/16 :goto_5

    .line 77
    .line 78
    :pswitch_3
    iget-object v0, v3, Lhsz;->e:Lhtb;

    .line 79
    .line 80
    iget-object v5, v3, Lhsz;->a:Ljava/lang/Object;

    .line 81
    .line 82
    iget-object v13, v3, Lhsz;->f:Lhzh;

    .line 83
    .line 84
    :try_start_2
    invoke-static {v2}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_2
    .catch Ljava/util/concurrent/CancellationException; {:try_start_2 .. :try_end_2} :catch_1
    .catch Ljava/lang/Exception; {:try_start_2 .. :try_end_2} :catch_0

    .line 85
    .line 86
    .line 87
    goto/16 :goto_4

    .line 88
    .line 89
    :pswitch_4
    iget-object v0, v3, Lhsz;->a:Ljava/lang/Object;

    .line 90
    .line 91
    iget-object v5, v3, Lhsz;->f:Lhzh;

    .line 92
    .line 93
    :try_start_3
    invoke-static {v2}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_3
    .catch Ljava/util/concurrent/CancellationException; {:try_start_3 .. :try_end_3} :catch_1
    .catch Ljava/lang/Exception; {:try_start_3 .. :try_end_3} :catch_0

    .line 94
    .line 95
    .line 96
    move-object v13, v5

    .line 97
    move-object v5, v0

    .line 98
    goto/16 :goto_3

    .line 99
    .line 100
    :pswitch_5
    iget-object v0, v3, Lhsz;->e:Lhtb;

    .line 101
    .line 102
    iget-object v5, v3, Lhsz;->a:Ljava/lang/Object;

    .line 103
    .line 104
    iget-object v13, v3, Lhsz;->f:Lhzh;

    .line 105
    .line 106
    :try_start_4
    invoke-static {v2}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_4
    .catch Ljava/util/concurrent/CancellationException; {:try_start_4 .. :try_end_4} :catch_1
    .catch Ljava/lang/Exception; {:try_start_4 .. :try_end_4} :catch_0

    .line 107
    .line 108
    .line 109
    goto/16 :goto_2

    .line 110
    .line 111
    :pswitch_6
    iget-object v0, v3, Lhsz;->a:Ljava/lang/Object;

    .line 112
    .line 113
    iget-object v5, v3, Lhsz;->f:Lhzh;

    .line 114
    .line 115
    :try_start_5
    invoke-static {v2}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_5
    .catch Ljava/util/concurrent/CancellationException; {:try_start_5 .. :try_end_5} :catch_1
    .catch Ljava/lang/Exception; {:try_start_5 .. :try_end_5} :catch_0

    .line 116
    .line 117
    .line 118
    move-object/from16 v22, v2

    .line 119
    .line 120
    move-object v2, v0

    .line 121
    move-object v0, v5

    .line 122
    move-object/from16 v5, v22

    .line 123
    .line 124
    goto :goto_1

    .line 125
    :pswitch_7
    invoke-static {v2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 126
    .line 127
    .line 128
    :try_start_6
    iget-object v2, v1, Lhtb;->k:Lacjv;

    .line 129
    .line 130
    invoke-virtual {v2}, Lacjv;->aj()V

    .line 131
    .line 132
    .line 133
    invoke-interface {v3}, Lacvx;->dm()Lacwc;

    .line 134
    .line 135
    .line 136
    move-result-object v2

    .line 137
    invoke-static {v2}, Lacyz;->D(Lacwc;)V

    .line 138
    .line 139
    .line 140
    iput-object v0, v3, Lhsz;->f:Lhzh;

    .line 141
    .line 142
    move-object/from16 v2, p2

    .line 143
    .line 144
    iput-object v2, v3, Lhsz;->a:Ljava/lang/Object;

    .line 145
    .line 146
    iput v11, v3, Lhsz;->d:I

    .line 147
    .line 148
    invoke-virtual {v1, v0, v3}, Lhtb;->e(Lhzh;Lacvx;)Ljava/lang/Object;

    .line 149
    .line 150
    .line 151
    move-result-object v5

    .line 152
    if-eq v5, v4, :cond_e

    .line 153
    .line 154
    :goto_1
    check-cast v5, Louo;

    .line 155
    .line 156
    invoke-static {v5}, Lhqa;->c(Louo;)Z

    .line 157
    .line 158
    .line 159
    move-result v13

    .line 160
    if-eqz v13, :cond_2

    .line 161
    .line 162
    iget-object v13, v5, Louo;->e:Ljava/lang/String;

    .line 163
    .line 164
    const-string v14, "getCurrentDraft(...)"

    .line 165
    .line 166
    invoke-static {v13, v14}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 167
    .line 168
    .line 169
    invoke-interface {v13}, Ljava/lang/CharSequence;->length()I

    .line 170
    .line 171
    .line 172
    move-result v13

    .line 173
    if-gtz v13, :cond_1

    .line 174
    .line 175
    iget-object v13, v5, Louo;->g:Ljava/lang/String;

    .line 176
    .line 177
    const-string v14, "getCurrentUserCommand(...)"

    .line 178
    .line 179
    invoke-static {v13, v14}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 180
    .line 181
    .line 182
    invoke-interface {v13}, Ljava/lang/CharSequence;->length()I

    .line 183
    .line 184
    .line 185
    move-result v13

    .line 186
    if-gtz v13, :cond_1

    .line 187
    .line 188
    iget-object v5, v5, Louo;->d:Ljava/lang/String;

    .line 189
    .line 190
    const-string v13, "getUnsubmittedUserCommand(...)"

    .line 191
    .line 192
    invoke-static {v5, v13}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 193
    .line 194
    .line 195
    invoke-interface {v5}, Ljava/lang/CharSequence;->length()I

    .line 196
    .line 197
    .line 198
    move-result v5

    .line 199
    if-lez v5, :cond_2

    .line 200
    .line 201
    :cond_1
    iget-object v0, v1, Lhtb;->k:Lacjv;

    .line 202
    .line 203
    invoke-virtual {v0}, Lacjv;->ag()V

    .line 204
    .line 205
    .line 206
    sget-object v4, Lactx;->a:Lactx;

    .line 207
    .line 208
    return-object v4

    .line 209
    :cond_2
    sget-object v5, Loum;->o:Lomh;

    .line 210
    .line 211
    invoke-static {v5}, Lrfj;->a(Lomh;)Lrfj;

    .line 212
    .line 213
    .line 214
    move-result-object v5

    .line 215
    invoke-virtual {v5}, Lrfj;->m()Z

    .line 216
    .line 217
    .line 218
    move-result v5

    .line 219
    if-eqz v5, :cond_3

    .line 220
    .line 221
    iget-object v5, v1, Lhtb;->c:Lrco;

    .line 222
    .line 223
    move-object v13, v2

    .line 224
    check-cast v13, Landroid/content/Context;

    .line 225
    .line 226
    invoke-static {v13, v5}, Lhqm;->b(Landroid/content/Context;Lrco;)Lycb;

    .line 227
    .line 228
    .line 229
    move-result-object v5

    .line 230
    iput-object v0, v3, Lhsz;->f:Lhzh;

    .line 231
    .line 232
    iput-object v2, v3, Lhsz;->a:Ljava/lang/Object;

    .line 233
    .line 234
    iput-object v1, v3, Lhsz;->e:Lhtb;

    .line 235
    .line 236
    iput v6, v3, Lhsz;->d:I

    .line 237
    .line 238
    invoke-static {v5, v3}, Lacyz;->q(Lycb;Lacvx;)Ljava/lang/Object;

    .line 239
    .line 240
    .line 241
    move-result-object v5

    .line 242
    if-eq v5, v4, :cond_e

    .line 243
    .line 244
    move-object v13, v5

    .line 245
    move-object v5, v2

    .line 246
    move-object v2, v13

    .line 247
    move-object v13, v0

    .line 248
    move-object v0, v1

    .line 249
    :goto_2
    const-string v14, "await(...)"

    .line 250
    .line 251
    invoke-static {v2, v14}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 252
    .line 253
    .line 254
    check-cast v2, Lrco;

    .line 255
    .line 256
    iput-object v13, v3, Lhsz;->f:Lhzh;

    .line 257
    .line 258
    iput-object v5, v3, Lhsz;->a:Ljava/lang/Object;

    .line 259
    .line 260
    iput-object v12, v3, Lhsz;->e:Lhtb;

    .line 261
    .line 262
    iput v8, v3, Lhsz;->d:I

    .line 263
    .line 264
    invoke-direct {v0, v2, v3}, Lhtb;->k(Lrco;Lacvx;)Ljava/lang/Object;

    .line 265
    .line 266
    .line 267
    move-result-object v0

    .line 268
    if-eq v0, v4, :cond_e

    .line 269
    .line 270
    goto :goto_3

    .line 271
    :cond_3
    move-object v13, v0

    .line 272
    move-object v5, v2

    .line 273
    :goto_3
    iget-object v0, v1, Lhtb;->c:Lrco;

    .line 274
    .line 275
    iput-object v13, v3, Lhsz;->f:Lhzh;

    .line 276
    .line 277
    iput-object v5, v3, Lhsz;->a:Ljava/lang/Object;

    .line 278
    .line 279
    iput-object v1, v3, Lhsz;->e:Lhtb;

    .line 280
    .line 281
    iput v10, v3, Lhsz;->d:I

    .line 282
    .line 283
    invoke-virtual {v1, v13, v0, v3}, Lhtb;->f(Lhzh;Lrco;Lacvx;)Ljava/lang/Object;

    .line 284
    .line 285
    .line 286
    move-result-object v2

    .line 287
    if-eq v2, v4, :cond_e

    .line 288
    .line 289
    move-object v0, v1

    .line 290
    :goto_4
    check-cast v2, Lrco;

    .line 291
    .line 292
    iput-object v13, v3, Lhsz;->f:Lhzh;

    .line 293
    .line 294
    iput-object v5, v3, Lhsz;->a:Ljava/lang/Object;

    .line 295
    .line 296
    iput-object v12, v3, Lhsz;->e:Lhtb;

    .line 297
    .line 298
    iput v9, v3, Lhsz;->d:I

    .line 299
    .line 300
    invoke-direct {v0, v2, v3}, Lhtb;->k(Lrco;Lacvx;)Ljava/lang/Object;

    .line 301
    .line 302
    .line 303
    move-result-object v0

    .line 304
    if-eq v0, v4, :cond_e

    .line 305
    .line 306
    move-object v0, v5

    .line 307
    move-object v5, v13

    .line 308
    :goto_5
    iget-object v2, v1, Lhtb;->c:Lrco;

    .line 309
    .line 310
    sget-object v13, Lhtb;->i:Lxaf;

    .line 311
    .line 312
    invoke-virtual {v5, v2, v13}, Lhzh;->x(Lrco;Lxaf;)Z

    .line 313
    .line 314
    .line 315
    move-result v2

    .line 316
    if-nez v2, :cond_4

    .line 317
    .line 318
    iget-object v0, v1, Lhtb;->k:Lacjv;

    .line 319
    .line 320
    invoke-virtual {v0}, Lacjv;->ag()V

    .line 321
    .line 322
    .line 323
    sget-object v4, Lactx;->a:Lactx;

    .line 324
    .line 325
    return-object v4

    .line 326
    :cond_4
    iget-object v2, v1, Lhtb;->c:Lrco;

    .line 327
    .line 328
    invoke-virtual {v5, v2, v13}, Lhzh;->j(Lrco;Lxaf;)Lycb;

    .line 329
    .line 330
    .line 331
    move-result-object v2

    .line 332
    const-string v13, "getZeroStateSuggestion(...)"

    .line 333
    .line 334
    invoke-static {v2, v13}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 335
    .line 336
    .line 337
    iput-object v5, v3, Lhsz;->f:Lhzh;

    .line 338
    .line 339
    iput-object v0, v3, Lhsz;->a:Ljava/lang/Object;

    .line 340
    .line 341
    iput v7, v3, Lhsz;->d:I

    .line 342
    .line 343
    invoke-static {v2, v3}, Lacyz;->q(Lycb;Lacvx;)Ljava/lang/Object;

    .line 344
    .line 345
    .line 346
    move-result-object v2

    .line 347
    if-eq v2, v4, :cond_e

    .line 348
    .line 349
    :goto_6
    check-cast v2, Lwyx;

    .line 350
    .line 351
    invoke-static {v2}, Lacyo;->c(Ljava/lang/Object;)V

    .line 352
    .line 353
    .line 354
    new-instance v13, Ljava/util/ArrayList;

    .line 355
    .line 356
    invoke-direct {v13}, Ljava/util/ArrayList;-><init>()V

    .line 357
    .line 358
    .line 359
    invoke-interface {v2}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 360
    .line 361
    .line 362
    move-result-object v2

    .line 363
    :goto_7
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 364
    .line 365
    .line 366
    move-result v14

    .line 367
    if-eqz v14, :cond_5

    .line 368
    .line 369
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 370
    .line 371
    .line 372
    move-result-object v14

    .line 373
    check-cast v14, Lovc;

    .line 374
    .line 375
    iget-object v14, v14, Lovc;->a:Lwyx;

    .line 376
    .line 377
    const-string v15, "suggestedInstructions(...)"

    .line 378
    .line 379
    invoke-static {v14, v15}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 380
    .line 381
    .line 382
    invoke-static {v13, v14}, Lzws;->aC(Ljava/util/Collection;Ljava/lang/Iterable;)V

    .line 383
    .line 384
    .line 385
    goto :goto_7

    .line 386
    :cond_5
    invoke-static {v13}, Lwcs;->aL(Ljava/util/Collection;)Lwyx;

    .line 387
    .line 388
    .line 389
    move-result-object v2

    .line 390
    invoke-virtual {v2}, Lwyx;->isEmpty()Z

    .line 391
    .line 392
    .line 393
    move-result v13

    .line 394
    if-eqz v13, :cond_6

    .line 395
    .line 396
    iget-object v0, v1, Lhtb;->k:Lacjv;

    .line 397
    .line 398
    invoke-virtual {v0}, Lacjv;->ag()V

    .line 399
    .line 400
    .line 401
    sget-object v4, Lactx;->a:Lactx;

    .line 402
    .line 403
    return-object v4

    .line 404
    :cond_6
    iput-object v2, v1, Lhtb;->d:Lwyx;

    .line 405
    .line 406
    iget-object v13, v1, Lhtb;->a:Lqhw;

    .line 407
    .line 408
    sget-object v14, Louz;->j:Louz;

    .line 409
    .line 410
    invoke-virtual {v1, v5}, Lhtb;->c(Lhzh;)Lrmc;

    .line 411
    .line 412
    .line 413
    move-result-object v15

    .line 414
    check-cast v0, Landroid/content/Context;

    .line 415
    .line 416
    invoke-static {v0}, Lrme;->e(Landroid/content/Context;)Z

    .line 417
    .line 418
    .line 419
    move-result v0

    .line 420
    invoke-static {v0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 421
    .line 422
    .line 423
    move-result-object v0

    .line 424
    invoke-virtual {v1, v5}, Lhtb;->j(Lhzh;)Z

    .line 425
    .line 426
    .line 427
    move-result v16

    .line 428
    invoke-static/range {v16 .. v16}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 429
    .line 430
    .line 431
    move-result-object v16

    .line 432
    move/from16 p3, v6

    .line 433
    .line 434
    iget-object v6, v1, Lhtb;->c:Lrco;

    .line 435
    .line 436
    iget-object v6, v6, Lrco;->i:Lj$/util/Optional;

    .line 437
    .line 438
    move/from16 v17, v7

    .line 439
    .line 440
    const-string v7, "conversationHistory(...)"

    .line 441
    .line 442
    invoke-static {v6, v7}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 443
    .line 444
    .line 445
    const-string v7, ""

    .line 446
    .line 447
    invoke-static {v6, v7}, Lacyo;->D(Lj$/util/Optional;Ljava/lang/Object;)Ljava/lang/Object;

    .line 448
    .line 449
    .line 450
    move-result-object v6

    .line 451
    const/4 v7, 0x0

    .line 452
    invoke-virtual {v2, v7}, Lwyx;->get(I)Ljava/lang/Object;

    .line 453
    .line 454
    .line 455
    move-result-object v18

    .line 456
    move/from16 v19, v8

    .line 457
    .line 458
    move-object/from16 v8, v18

    .line 459
    .line 460
    check-cast v8, Lovd;

    .line 461
    .line 462
    iget-boolean v8, v8, Lovd;->d:Z

    .line 463
    .line 464
    invoke-virtual {v1, v5, v8}, Lhtb;->h(Lhzh;Z)Ljava/lang/String;

    .line 465
    .line 466
    .line 467
    move-result-object v8

    .line 468
    invoke-virtual {v5}, Lhzh;->e()Lxup;

    .line 469
    .line 470
    .line 471
    move-result-object v18

    .line 472
    move/from16 v20, v9

    .line 473
    .line 474
    const/4 v9, 0x7

    .line 475
    move/from16 v21, v10

    .line 476
    .line 477
    new-array v10, v9, [Ljava/lang/Object;

    .line 478
    .line 479
    aput-object v2, v10, v7

    .line 480
    .line 481
    aput-object v15, v10, v11

    .line 482
    .line 483
    aput-object v0, v10, p3

    .line 484
    .line 485
    aput-object v16, v10, v19

    .line 486
    .line 487
    aput-object v6, v10, v21

    .line 488
    .line 489
    aput-object v8, v10, v20

    .line 490
    .line 491
    aput-object v18, v10, v17

    .line 492
    .line 493
    invoke-interface {v13, v14, v10}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V
    :try_end_6
    .catch Ljava/util/concurrent/CancellationException; {:try_start_6 .. :try_end_6} :catch_1
    .catch Ljava/lang/Exception; {:try_start_6 .. :try_end_6} :catch_0

    .line 494
    .line 495
    .line 496
    iget-object v0, v1, Lhtb;->k:Lacjv;

    .line 497
    .line 498
    iget-object v0, v0, Lacjv;->a:Ljava/lang/Object;

    .line 499
    .line 500
    check-cast v0, Lhsn;

    .line 501
    .line 502
    iget-object v6, v0, Lhsn;->H:Lhtt;

    .line 503
    .line 504
    if-eqz v6, :cond_c

    .line 505
    .line 506
    invoke-virtual {v6}, Lhtt;->gJ()I

    .line 507
    .line 508
    .line 509
    move-result v8

    .line 510
    iput-object v2, v6, Lhtt;->n:Lwyx;

    .line 511
    .line 512
    invoke-virtual {v6, v2}, Lhtt;->C(Lwyx;)Lwyx;

    .line 513
    .line 514
    .line 515
    move-result-object v10

    .line 516
    iput-object v10, v6, Lhtt;->g:Lwyx;

    .line 517
    .line 518
    invoke-virtual {v6}, Lhtt;->y()I

    .line 519
    .line 520
    .line 521
    move-result v10

    .line 522
    iput v10, v6, Lhtt;->o:I

    .line 523
    .line 524
    iget-object v11, v6, Lhtt;->g:Lwyx;

    .line 525
    .line 526
    invoke-virtual {v11, v10}, Lwyx;->get(I)Ljava/lang/Object;

    .line 527
    .line 528
    .line 529
    move-result-object v10

    .line 530
    check-cast v10, Lovu;

    .line 531
    .line 532
    iput-object v10, v6, Lhtt;->l:Lovu;

    .line 533
    .line 534
    move v10, v7

    .line 535
    :goto_8
    iget-object v11, v6, Lhtt;->g:Lwyx;

    .line 536
    .line 537
    check-cast v11, Lxed;

    .line 538
    .line 539
    iget v11, v11, Lxed;->d:I

    .line 540
    .line 541
    invoke-static {v8, v11}, Ljava/lang/Math;->min(II)I

    .line 542
    .line 543
    .line 544
    move-result v11

    .line 545
    if-ge v10, v11, :cond_8

    .line 546
    .line 547
    iget-object v11, v6, Lhtt;->f:Landroid/support/v7/widget/RecyclerView;

    .line 548
    .line 549
    invoke-virtual {v11, v10}, Landroid/support/v7/widget/RecyclerView;->im(I)Lku;

    .line 550
    .line 551
    .line 552
    move-result-object v11

    .line 553
    instance-of v13, v11, Lhts;

    .line 554
    .line 555
    if-eqz v13, :cond_7

    .line 556
    .line 557
    check-cast v11, Lhts;

    .line 558
    .line 559
    invoke-virtual {v6, v11, v10}, Lhtt;->H(Lhts;I)V

    .line 560
    .line 561
    .line 562
    goto :goto_9

    .line 563
    :cond_7
    invoke-virtual {v6, v10}, Ljx;->gP(I)V

    .line 564
    .line 565
    .line 566
    :goto_9
    add-int/lit8 v10, v10, 0x1

    .line 567
    .line 568
    goto :goto_8

    .line 569
    :cond_8
    iget-object v10, v6, Lhtt;->g:Lwyx;

    .line 570
    .line 571
    check-cast v10, Lxed;

    .line 572
    .line 573
    iget v10, v10, Lxed;->d:I

    .line 574
    .line 575
    if-le v10, v8, :cond_9

    .line 576
    .line 577
    sub-int/2addr v10, v8

    .line 578
    invoke-virtual {v6, v8, v10}, Ljx;->gV(II)V

    .line 579
    .line 580
    .line 581
    goto :goto_a

    .line 582
    :cond_9
    if-ge v10, v8, :cond_a

    .line 583
    .line 584
    sub-int/2addr v8, v10

    .line 585
    invoke-virtual {v6, v10, v8}, Ljx;->gW(II)V

    .line 586
    .line 587
    .line 588
    :cond_a
    :goto_a
    iget-boolean v8, v6, Lhtt;->p:Z

    .line 589
    .line 590
    if-eqz v8, :cond_b

    .line 591
    .line 592
    iget-boolean v8, v6, Lhtt;->q:Z

    .line 593
    .line 594
    if-eqz v8, :cond_b

    .line 595
    .line 596
    iget-object v8, v6, Lhtt;->f:Landroid/support/v7/widget/RecyclerView;

    .line 597
    .line 598
    new-instance v10, Lhrc;

    .line 599
    .line 600
    const/16 v11, 0xa

    .line 601
    .line 602
    invoke-direct {v10, v6, v11}, Lhrc;-><init>(Ljava/lang/Object;I)V

    .line 603
    .line 604
    .line 605
    invoke-virtual {v8, v10}, Landroid/support/v7/widget/RecyclerView;->post(Ljava/lang/Runnable;)Z

    .line 606
    .line 607
    .line 608
    :cond_b
    invoke-virtual {v0}, Lhsn;->E()V

    .line 609
    .line 610
    .line 611
    :cond_c
    iget-object v0, v0, Lhsn;->h:Lhtu;

    .line 612
    .line 613
    if-eqz v0, :cond_d

    .line 614
    .line 615
    invoke-virtual {v0}, Lhtu;->c()V

    .line 616
    .line 617
    .line 618
    :cond_d
    invoke-virtual {v2, v7}, Lwyx;->get(I)Ljava/lang/Object;

    .line 619
    .line 620
    .line 621
    move-result-object v0

    .line 622
    const-string v2, "get(...)"

    .line 623
    .line 624
    invoke-static {v0, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 625
    .line 626
    .line 627
    check-cast v0, Lovd;

    .line 628
    .line 629
    iput-object v12, v3, Lhsz;->f:Lhzh;

    .line 630
    .line 631
    iput-object v12, v3, Lhsz;->a:Ljava/lang/Object;

    .line 632
    .line 633
    iput v9, v3, Lhsz;->d:I

    .line 634
    .line 635
    invoke-virtual {v1, v5, v7, v0, v3}, Lhtb;->d(Lhzh;ILovd;Lacvx;)Ljava/lang/Object;

    .line 636
    .line 637
    .line 638
    move-result-object v0

    .line 639
    if-eq v0, v4, :cond_e

    .line 640
    .line 641
    :goto_b
    sget-object v4, Lactx;->a:Lactx;

    .line 642
    .line 643
    goto :goto_c

    .line 644
    :catch_0
    move-exception v0

    .line 645
    sget-object v2, Lhtb;->g:Lxhg;

    .line 646
    .line 647
    invoke-virtual {v2}, Lxgw;->d()Lxhu;

    .line 648
    .line 649
    .line 650
    move-result-object v2

    .line 651
    check-cast v2, Lxhd;

    .line 652
    .line 653
    invoke-interface {v2, v0}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 654
    .line 655
    .line 656
    move-result-object v0

    .line 657
    const/16 v2, 0xef

    .line 658
    .line 659
    const-string v3, "WritingToolsSmartReplyController.kt"

    .line 660
    .line 661
    const-string v4, "com/google/android/apps/inputmethod/libs/jarvis/WritingToolsSmartReplyController"

    .line 662
    .line 663
    const-string v5, "runStartFlow"

    .line 664
    .line 665
    invoke-interface {v0, v4, v5, v2, v3}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 666
    .line 667
    .line 668
    move-result-object v0

    .line 669
    check-cast v0, Lxhd;

    .line 670
    .line 671
    const-string v2, "Failed to start Smart Reply flow."

    .line 672
    .line 673
    invoke-interface {v0, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 674
    .line 675
    .line 676
    iget-object v0, v1, Lhtb;->k:Lacjv;

    .line 677
    .line 678
    invoke-virtual {v0}, Lacjv;->ag()V

    .line 679
    .line 680
    .line 681
    sget-object v4, Lactx;->a:Lactx;

    .line 682
    .line 683
    :cond_e
    :goto_c
    return-object v4

    .line 684
    :catch_1
    move-exception v0

    .line 685
    throw v0

    .line 686
    nop

    .line 687
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_7
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method

.method public final h(Lhzh;Z)Ljava/lang/String;
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    if-eq p0, p2, :cond_0

    .line 3
    .line 4
    const/4 p0, 0x5

    .line 5
    goto :goto_0

    .line 6
    :cond_0
    const/4 p0, 0x6

    .line 7
    :goto_0
    invoke-virtual {p1, p0}, Lhzh;->y(I)Ljava/lang/String;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    if-nez p0, :cond_1

    .line 12
    .line 13
    const-string p0, ""

    .line 14
    .line 15
    :cond_1
    return-object p0
.end method

.method public final i(Lhzh;Landroid/content/Context;Lrco;)V
    .locals 6

    .line 1
    const-string v0, "context"

    .line 2
    .line 3
    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "initialTriggerInfo"

    .line 7
    .line 8
    invoke-static {p3, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    invoke-direct {p0}, Lhtb;->l()V

    .line 12
    .line 13
    .line 14
    iput-object p3, p0, Lhtb;->c:Lrco;

    .line 15
    .line 16
    sget-object p3, Lxed;->a:Lwyx;

    .line 17
    .line 18
    const-string v0, "of(...)"

    .line 19
    .line 20
    invoke-static {p3, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 21
    .line 22
    .line 23
    iput-object p3, p0, Lhtb;->d:Lwyx;

    .line 24
    .line 25
    const/4 p3, 0x0

    .line 26
    iput-object p3, p0, Lhtb;->e:Lhsv;

    .line 27
    .line 28
    sget-object p3, Loum;->U:Lomh;

    .line 29
    .line 30
    invoke-static {p3}, Lrfj;->a(Lomh;)Lrfj;

    .line 31
    .line 32
    .line 33
    move-result-object p3

    .line 34
    invoke-virtual {p3}, Lrfj;->m()Z

    .line 35
    .line 36
    .line 37
    move-result p3

    .line 38
    if-nez p3, :cond_0

    .line 39
    .line 40
    iget-object p0, p0, Lhtb;->k:Lacjv;

    .line 41
    .line 42
    invoke-virtual {p0}, Lacjv;->ag()V

    .line 43
    .line 44
    .line 45
    goto :goto_0

    .line 46
    :cond_0
    new-instance v0, Laeq;

    .line 47
    .line 48
    const/4 v4, 0x0

    .line 49
    const/4 v5, 0x6

    .line 50
    move-object v1, p0

    .line 51
    move-object v2, p1

    .line 52
    move-object v3, p2

    .line 53
    invoke-direct/range {v0 .. v5}, Laeq;-><init>(Lhtb;Lhzh;Landroid/content/Context;Lacvx;I)V

    .line 54
    .line 55
    .line 56
    invoke-virtual {v1, v0}, Lhtb;->a(Lacxw;)V

    .line 57
    .line 58
    .line 59
    :goto_0
    return-void
.end method

.method public final j(Lhzh;)Z
    .locals 0

    .line 1
    iget-object p0, p1, Lhzh;->l:Landroid/view/inputmethod/EditorInfo;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    iget-object p0, p0, Landroid/view/inputmethod/EditorInfo;->packageName:Ljava/lang/String;

    .line 6
    .line 7
    if-nez p0, :cond_1

    .line 8
    .line 9
    :cond_0
    const-string p0, ""

    .line 10
    .line 11
    :cond_1
    invoke-static {p0}, Lrme;->a(Ljava/lang/String;)Z

    .line 12
    .line 13
    .line 14
    move-result p0

    .line 15
    return p0
.end method
