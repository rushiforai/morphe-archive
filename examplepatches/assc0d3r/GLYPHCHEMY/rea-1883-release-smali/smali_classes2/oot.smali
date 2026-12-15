.class public final Loot;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lj$/time/Duration;

.field public static final j:Lotv;

.field private static final k:Lj$/time/Duration;


# instance fields
.field public final b:Landroid/content/Context;

.field public final c:Lmph;

.field public final d:Ljava/util/concurrent/Executor;

.field public final e:Ladci;

.field public final f:Lqzm;

.field public final g:Lpgl;

.field public final h:Loki;

.field public final i:Lsgf;

.field private final l:Ljava/util/List;

.field private m:Lj$/time/Duration;

.field private n:I

.field private o:Ladds;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Lotv;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Loot;->j:Lotv;

    .line 7
    .line 8
    const-wide/16 v0, 0xa

    .line 9
    .line 10
    invoke-static {v0, v1}, Lj$/time/Duration;->ofSeconds(J)Lj$/time/Duration;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    const-string v1, "ofSeconds(...)"

    .line 15
    .line 16
    invoke-static {v0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 17
    .line 18
    .line 19
    sput-object v0, Loot;->a:Lj$/time/Duration;

    .line 20
    .line 21
    const-wide/16 v0, 0xc8

    .line 22
    .line 23
    invoke-static {v0, v1}, Lj$/time/Duration;->ofMillis(J)Lj$/time/Duration;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    const-string v1, "ofMillis(...)"

    .line 28
    .line 29
    invoke-static {v0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 30
    .line 31
    .line 32
    sput-object v0, Loot;->k:Lj$/time/Duration;

    .line 33
    .line 34
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Loki;)V
    .locals 7

    .line 1
    const-string v0, "context"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "extensionDelegate"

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
    const-string v2, "getApplicationContext(...)"

    .line 16
    .line 17
    invoke-static {v1, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 18
    .line 19
    .line 20
    const-class v2, Lsgi;

    .line 21
    .line 22
    invoke-static {p1, v2}, Lzws;->n(Landroid/content/Context;Ljava/lang/Class;)Ljava/lang/Object;

    .line 23
    .line 24
    .line 25
    move-result-object v2

    .line 26
    check-cast v2, Lsgi;

    .line 27
    .line 28
    invoke-interface {v2}, Lsgi;->bh()Lsgf;

    .line 29
    .line 30
    .line 31
    move-result-object v2

    .line 32
    const-class v3, Looq;

    .line 33
    .line 34
    invoke-static {p1, v3}, Lzws;->n(Landroid/content/Context;Ljava/lang/Class;)Ljava/lang/Object;

    .line 35
    .line 36
    .line 37
    move-result-object v4

    .line 38
    check-cast v4, Looq;

    .line 39
    .line 40
    invoke-interface {v4}, Looq;->S()Lmph;

    .line 41
    .line 42
    .line 43
    move-result-object v4

    .line 44
    invoke-static {p1, v3}, Lzws;->n(Landroid/content/Context;Ljava/lang/Class;)Ljava/lang/Object;

    .line 45
    .line 46
    .line 47
    move-result-object v5

    .line 48
    check-cast v5, Looq;

    .line 49
    .line 50
    invoke-interface {v5}, Looq;->aL()Lycf;

    .line 51
    .line 52
    .line 53
    move-result-object v5

    .line 54
    invoke-static {p1, v3}, Lzws;->n(Landroid/content/Context;Ljava/lang/Class;)Ljava/lang/Object;

    .line 55
    .line 56
    .line 57
    move-result-object v3

    .line 58
    check-cast v3, Looq;

    .line 59
    .line 60
    invoke-interface {v3}, Looq;->bd()Ladci;

    .line 61
    .line 62
    .line 63
    move-result-object v3

    .line 64
    invoke-static {p1}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 65
    .line 66
    .line 67
    move-result-object p1

    .line 68
    const-string v6, "getPublic(...)"

    .line 69
    .line 70
    invoke-static {p1, v6}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 71
    .line 72
    .line 73
    const-string v6, "applicationContext"

    .line 74
    .line 75
    invoke-static {v1, v6}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 76
    .line 77
    .line 78
    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 79
    .line 80
    .line 81
    const-string v0, "clock"

    .line 82
    .line 83
    invoke-static {v4, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 84
    .line 85
    .line 86
    const-string v0, "coroutineScope"

    .line 87
    .line 88
    invoke-static {v3, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 89
    .line 90
    .line 91
    const-string v0, "preferences"

    .line 92
    .line 93
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 94
    .line 95
    .line 96
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 97
    .line 98
    .line 99
    iput-object v1, p0, Loot;->b:Landroid/content/Context;

    .line 100
    .line 101
    iput-object p2, p0, Loot;->h:Loki;

    .line 102
    .line 103
    iput-object v2, p0, Loot;->i:Lsgf;

    .line 104
    .line 105
    iput-object v4, p0, Loot;->c:Lmph;

    .line 106
    .line 107
    iput-object v5, p0, Loot;->d:Ljava/util/concurrent/Executor;

    .line 108
    .line 109
    iput-object v3, p0, Loot;->e:Ladci;

    .line 110
    .line 111
    iput-object p1, p0, Loot;->f:Lqzm;

    .line 112
    .line 113
    new-instance p1, Ljava/util/ArrayList;

    .line 114
    .line 115
    invoke-direct {p1}, Ljava/util/ArrayList;-><init>()V

    .line 116
    .line 117
    .line 118
    iput-object p1, p0, Loot;->l:Ljava/util/List;

    .line 119
    .line 120
    const/4 p1, -0x1

    .line 121
    iput p1, p0, Loot;->n:I

    .line 122
    .line 123
    new-instance p1, Loor;

    .line 124
    .line 125
    invoke-direct {p1, p0}, Loor;-><init>(Loot;)V

    .line 126
    .line 127
    .line 128
    iput-object p1, p0, Loot;->g:Lpgl;

    .line 129
    .line 130
    return-void
.end method

.method private final d()Z
    .locals 3

    .line 1
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    new-instance v1, Lndx;

    .line 6
    .line 7
    const/16 v2, 0x8

    .line 8
    .line 9
    invoke-direct {v1, p0, v2}, Lndx;-><init>(Ljava/lang/Object;I)V

    .line 10
    .line 11
    .line 12
    const-class p0, Lpgm;

    .line 13
    .line 14
    invoke-virtual {v0, p0, v1}, Lqpm;->j(Ljava/lang/Class;Ljava/util/function/Predicate;)Z

    .line 15
    .line 16
    .line 17
    move-result p0

    .line 18
    return p0
.end method


# virtual methods
.method public final a(Lpfx;)V
    .locals 5

    .line 1
    iget v0, p0, Loot;->n:I

    .line 2
    .line 3
    iget-object v1, p0, Loot;->m:Lj$/time/Duration;

    .line 4
    .line 5
    invoke-virtual {p1}, Lpfx;->a()I

    .line 6
    .line 7
    .line 8
    move-result v2

    .line 9
    iput v2, p0, Loot;->n:I

    .line 10
    .line 11
    iget-object v2, p0, Loot;->c:Lmph;

    .line 12
    .line 13
    invoke-interface {v2}, Lmph;->d()Lj$/time/Duration;

    .line 14
    .line 15
    .line 16
    move-result-object v2

    .line 17
    iput-object v2, p0, Loot;->m:Lj$/time/Duration;

    .line 18
    .line 19
    invoke-virtual {p0}, Loot;->c()Z

    .line 20
    .line 21
    .line 22
    move-result v3

    .line 23
    if-eqz v3, :cond_0

    .line 24
    .line 25
    iget-object p0, p0, Loot;->l:Ljava/util/List;

    .line 26
    .line 27
    invoke-interface {p0}, Ljava/util/List;->clear()V

    .line 28
    .line 29
    .line 30
    return-void

    .line 31
    :cond_0
    iget-object v3, p0, Loot;->h:Loki;

    .line 32
    .line 33
    invoke-virtual {v3}, Loki;->B()Lqge;

    .line 34
    .line 35
    .line 36
    move-result-object v3

    .line 37
    sget-object v4, Lopj;->a:Lqge;

    .line 38
    .line 39
    invoke-static {v3, v4}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 40
    .line 41
    .line 42
    move-result v3

    .line 43
    if-nez v3, :cond_3

    .line 44
    .line 45
    invoke-virtual {p1}, Lpfx;->a()I

    .line 46
    .line 47
    .line 48
    move-result v3

    .line 49
    invoke-virtual {p1}, Lpfx;->b()I

    .line 50
    .line 51
    .line 52
    move-result v4

    .line 53
    if-ne v3, v4, :cond_3

    .line 54
    .line 55
    iget-object v3, p1, Lpfx;->b:Lpgc;

    .line 56
    .line 57
    iget-object v3, v3, Lpgc;->i:Lpgb;

    .line 58
    .line 59
    sget-object v4, Lpgb;->d:Lpgb;

    .line 60
    .line 61
    if-ne v3, v4, :cond_3

    .line 62
    .line 63
    invoke-virtual {p1}, Lpfx;->a()I

    .line 64
    .line 65
    .line 66
    move-result v3

    .line 67
    if-eq v3, v0, :cond_3

    .line 68
    .line 69
    invoke-virtual {p1}, Lpfx;->a()I

    .line 70
    .line 71
    .line 72
    move-result p1

    .line 73
    const/4 v0, -0x1

    .line 74
    if-eq p1, v0, :cond_3

    .line 75
    .line 76
    if-eqz v1, :cond_1

    .line 77
    .line 78
    invoke-virtual {v2, v1}, Lj$/time/Duration;->minus(Lj$/time/Duration;)Lj$/time/Duration;

    .line 79
    .line 80
    .line 81
    move-result-object p1

    .line 82
    sget-object v0, Loot;->k:Lj$/time/Duration;

    .line 83
    .line 84
    invoke-virtual {p1, v0}, Lj$/time/Duration;->compareTo(Lj$/time/Duration;)I

    .line 85
    .line 86
    .line 87
    move-result p1

    .line 88
    if-ltz p1, :cond_3

    .line 89
    .line 90
    :cond_1
    iget-object p1, p0, Loot;->l:Ljava/util/List;

    .line 91
    .line 92
    invoke-static {v2}, Lacyo;->c(Ljava/lang/Object;)V

    .line 93
    .line 94
    .line 95
    invoke-interface {p1, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 96
    .line 97
    .line 98
    new-instance v0, Lhqt;

    .line 99
    .line 100
    const/16 v1, 0x13

    .line 101
    .line 102
    invoke-direct {v0, v2, v1}, Lhqt;-><init>(Ljava/lang/Object;I)V

    .line 103
    .line 104
    .line 105
    invoke-static {p1, v0}, Lzws;->aF(Ljava/util/List;Lacxs;)V

    .line 106
    .line 107
    .line 108
    invoke-interface {p1}, Ljava/util/List;->size()I

    .line 109
    .line 110
    .line 111
    move-result v0

    .line 112
    sget-object v1, Loou;->N:Lomh;

    .line 113
    .line 114
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 115
    .line 116
    .line 117
    move-result-object v1

    .line 118
    check-cast v1, Ljava/lang/Number;

    .line 119
    .line 120
    invoke-virtual {v1}, Ljava/lang/Number;->longValue()J

    .line 121
    .line 122
    .line 123
    move-result-wide v1

    .line 124
    long-to-int v1, v1

    .line 125
    if-lt v0, v1, :cond_3

    .line 126
    .line 127
    iget-object v0, p0, Loot;->o:Ladds;

    .line 128
    .line 129
    const/4 v1, 0x0

    .line 130
    if-eqz v0, :cond_2

    .line 131
    .line 132
    invoke-interface {v0, v1}, Ladds;->t(Ljava/util/concurrent/CancellationException;)V

    .line 133
    .line 134
    .line 135
    :cond_2
    iget-object v0, p0, Loot;->e:Ladci;

    .line 136
    .line 137
    new-instance v2, Ljcr;

    .line 138
    .line 139
    const/16 v3, 0xf

    .line 140
    .line 141
    invoke-direct {v2, p0, v1, v3}, Ljcr;-><init>(Loot;Lacvx;I)V

    .line 142
    .line 143
    .line 144
    const/4 v3, 0x3

    .line 145
    const/4 v4, 0x0

    .line 146
    invoke-static {v0, v1, v4, v2, v3}, Lacyz;->n(Ladci;Lacwc;ILacxw;I)Ladds;

    .line 147
    .line 148
    .line 149
    move-result-object v0

    .line 150
    iput-object v0, p0, Loot;->o:Ladds;

    .line 151
    .line 152
    invoke-interface {p1}, Ljava/util/List;->clear()V

    .line 153
    .line 154
    .line 155
    invoke-direct {p0}, Loot;->d()Z

    .line 156
    .line 157
    .line 158
    move-result p1

    .line 159
    if-eqz p1, :cond_3

    .line 160
    .line 161
    iget-object p0, p0, Loot;->g:Lpgl;

    .line 162
    .line 163
    invoke-virtual {p0}, Lpgl;->j()V

    .line 164
    .line 165
    .line 166
    :cond_3
    return-void
.end method

.method public final b()V
    .locals 2

    .line 1
    invoke-direct {p0}, Loot;->d()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    iget-object v0, p0, Loot;->g:Lpgl;

    .line 8
    .line 9
    invoke-virtual {v0}, Lpgl;->j()V

    .line 10
    .line 11
    .line 12
    :cond_0
    const-string v0, "free_cursor_promotion_banner"

    .line 13
    .line 14
    const/4 v1, 0x1

    .line 15
    invoke-static {v0, v1, v1}, Loyh;->a(Ljava/lang/String;ZZ)V

    .line 16
    .line 17
    .line 18
    iget-object v0, p0, Loot;->o:Ladds;

    .line 19
    .line 20
    const/4 v1, 0x0

    .line 21
    if-eqz v0, :cond_1

    .line 22
    .line 23
    invoke-interface {v0, v1}, Ladds;->t(Ljava/util/concurrent/CancellationException;)V

    .line 24
    .line 25
    .line 26
    :cond_1
    iput-object v1, p0, Loot;->o:Ladds;

    .line 27
    .line 28
    iput-object v1, p0, Loot;->m:Lj$/time/Duration;

    .line 29
    .line 30
    iget-object v0, p0, Loot;->l:Ljava/util/List;

    .line 31
    .line 32
    invoke-interface {v0}, Ljava/util/List;->clear()V

    .line 33
    .line 34
    .line 35
    const/4 v0, -0x1

    .line 36
    iput v0, p0, Loot;->n:I

    .line 37
    .line 38
    return-void
.end method

.method public final c()Z
    .locals 0

    .line 1
    iget-object p0, p0, Loot;->h:Loki;

    .line 2
    .line 3
    invoke-virtual {p0}, Loki;->o()Landroid/view/inputmethod/EditorInfo;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    invoke-static {p0}, Lodi;->Q(Landroid/view/inputmethod/EditorInfo;)Z

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    return p0
.end method
