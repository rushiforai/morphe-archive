.class public final Ltai;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ltad;


# static fields
.field public static final a:Lxhg;

.field public static final b:Lj$/time/Duration;

.field public static final c:Lj$/time/Duration;

.field public static final d:Lj$/time/Duration;

.field public static final e:Lj$/time/Duration;

.field public static final f:Lj$/time/Duration;

.field public static final g:Lj$/time/Duration;


# instance fields
.field public final h:Labso;

.field public final i:Ltas;

.field public final j:Labso;

.field public final k:Labso;

.field public final l:Ljava/util/concurrent/Executor;

.field public final m:Ltba;

.field public final n:Labso;

.field public final o:Labso;

.field public final p:Labso;

.field public q:Lj$/time/Instant;

.field public r:Lj$/time/Instant;

.field public final s:Lqhw;

.field private final t:Labso;


# direct methods
.method static constructor <clinit>()V
    .locals 4

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/voice/smartdictation/service/keyboardui/KeyboardUiManagerImpl"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Ltai;->a:Lxhg;

    .line 8
    .line 9
    const-wide/16 v0, 0xc8

    .line 10
    .line 11
    invoke-static {v0, v1}, Lj$/time/Duration;->ofMillis(J)Lj$/time/Duration;

    .line 12
    .line 13
    .line 14
    move-result-object v2

    .line 15
    sput-object v2, Ltai;->b:Lj$/time/Duration;

    .line 16
    .line 17
    invoke-static {v0, v1}, Lj$/time/Duration;->ofMillis(J)Lj$/time/Duration;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    sput-object v0, Ltai;->c:Lj$/time/Duration;

    .line 22
    .line 23
    const-wide/16 v0, 0x1f4

    .line 24
    .line 25
    invoke-static {v0, v1}, Lj$/time/Duration;->ofMillis(J)Lj$/time/Duration;

    .line 26
    .line 27
    .line 28
    move-result-object v0

    .line 29
    sput-object v0, Ltai;->d:Lj$/time/Duration;

    .line 30
    .line 31
    const-wide/16 v0, 0x1

    .line 32
    .line 33
    invoke-static {v0, v1}, Lj$/time/Duration;->ofSeconds(J)Lj$/time/Duration;

    .line 34
    .line 35
    .line 36
    move-result-object v2

    .line 37
    sput-object v2, Ltai;->e:Lj$/time/Duration;

    .line 38
    .line 39
    const-wide/16 v2, 0x2

    .line 40
    .line 41
    invoke-static {v2, v3}, Lj$/time/Duration;->ofSeconds(J)Lj$/time/Duration;

    .line 42
    .line 43
    .line 44
    move-result-object v2

    .line 45
    sput-object v2, Ltai;->f:Lj$/time/Duration;

    .line 46
    .line 47
    invoke-static {v0, v1}, Lj$/time/Duration;->ofSeconds(J)Lj$/time/Duration;

    .line 48
    .line 49
    .line 50
    move-result-object v0

    .line 51
    sput-object v0, Ltai;->g:Lj$/time/Duration;

    .line 52
    .line 53
    return-void
.end method

.method public constructor <init>(Ljava/util/concurrent/Executor;Ltas;Labso;Labso;Labso;Ltba;Labso;Labso;Labso;Labso;Lqhw;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    sget-object v0, Lj$/time/Instant;->EPOCH:Lj$/time/Instant;

    .line 5
    .line 6
    iput-object v0, p0, Ltai;->q:Lj$/time/Instant;

    .line 7
    .line 8
    sget-object v0, Lj$/time/Instant;->EPOCH:Lj$/time/Instant;

    .line 9
    .line 10
    iput-object v0, p0, Ltai;->r:Lj$/time/Instant;

    .line 11
    .line 12
    iput-object p2, p0, Ltai;->i:Ltas;

    .line 13
    .line 14
    iput-object p3, p0, Ltai;->t:Labso;

    .line 15
    .line 16
    iput-object p4, p0, Ltai;->k:Labso;

    .line 17
    .line 18
    iput-object p5, p0, Ltai;->h:Labso;

    .line 19
    .line 20
    iput-object p6, p0, Ltai;->m:Ltba;

    .line 21
    .line 22
    iput-object p7, p0, Ltai;->o:Labso;

    .line 23
    .line 24
    iput-object p8, p0, Ltai;->p:Labso;

    .line 25
    .line 26
    new-instance p2, Lycn;

    .line 27
    .line 28
    invoke-direct {p2, p1}, Lycn;-><init>(Ljava/util/concurrent/Executor;)V

    .line 29
    .line 30
    .line 31
    iput-object p2, p0, Ltai;->l:Ljava/util/concurrent/Executor;

    .line 32
    .line 33
    iput-object p9, p0, Ltai;->n:Labso;

    .line 34
    .line 35
    iput-object p10, p0, Ltai;->j:Labso;

    .line 36
    .line 37
    iput-object p11, p0, Ltai;->s:Lqhw;

    .line 38
    .line 39
    return-void
.end method


# virtual methods
.method public final A()V
    .locals 1

    .line 1
    iget-object v0, p0, Ltai;->t:Labso;

    .line 2
    .line 3
    invoke-interface {v0}, Labso;->get()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Ltaa;

    .line 8
    .line 9
    invoke-interface {v0}, Ltaa;->f()Leta;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    iget-object p0, p0, Ltai;->m:Ltba;

    .line 14
    .line 15
    invoke-interface {p0, v0}, Ltba;->m(Leta;)V

    .line 16
    .line 17
    .line 18
    return-void
.end method

.method public final B(Ljava/util/List;I)V
    .locals 2

    .line 1
    new-instance v0, Lpfn;

    .line 2
    .line 3
    const/4 v1, 0x6

    .line 4
    invoke-direct {v0, p0, p1, p2, v1}, Lpfn;-><init>(Ljava/lang/Object;Ljava/lang/Object;II)V

    .line 5
    .line 6
    .line 7
    iget-object p0, p0, Ltai;->l:Ljava/util/concurrent/Executor;

    .line 8
    .line 9
    invoke-interface {p0, v0}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 10
    .line 11
    .line 12
    return-void
.end method

.method public final C(Ljava/util/List;I)V
    .locals 2

    .line 1
    new-instance v0, Lpfn;

    .line 2
    .line 3
    const/4 v1, 0x5

    .line 4
    invoke-direct {v0, p0, p1, p2, v1}, Lpfn;-><init>(Ljava/lang/Object;Ljava/lang/Object;II)V

    .line 5
    .line 6
    .line 7
    iget-object p0, p0, Ltai;->l:Ljava/util/concurrent/Executor;

    .line 8
    .line 9
    invoke-interface {p0, v0}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 10
    .line 11
    .line 12
    return-void
.end method

.method public final D()V
    .locals 7

    .line 1
    iget-object v0, p0, Ltai;->i:Ltas;

    .line 2
    .line 3
    invoke-virtual {v0}, Ltas;->a()Lkxw;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    sget-object v2, Ltax;->a:Ljava/util/regex/Pattern;

    .line 8
    .line 9
    iget-object v2, v1, Lkxw;->c:Laaxu;

    .line 10
    .line 11
    invoke-interface {v2}, Laaxu;->size()I

    .line 12
    .line 13
    .line 14
    move-result v2

    .line 15
    invoke-virtual {v1}, Laaxe;->q()Laawz;

    .line 16
    .line 17
    .line 18
    move-result-object v3

    .line 19
    const/4 v4, 0x1

    .line 20
    if-lez v2, :cond_0

    .line 21
    .line 22
    add-int/lit8 v5, v2, -0x1

    .line 23
    .line 24
    invoke-virtual {v3, v5}, Laawz;->ak(I)V

    .line 25
    .line 26
    .line 27
    if-le v2, v4, :cond_0

    .line 28
    .line 29
    add-int/lit8 v2, v2, -0x2

    .line 30
    .line 31
    iget-object v5, v1, Lkxw;->c:Laaxu;

    .line 32
    .line 33
    invoke-interface {v5, v2}, Laaxu;->get(I)Ljava/lang/Object;

    .line 34
    .line 35
    .line 36
    move-result-object v5

    .line 37
    check-cast v5, Labib;

    .line 38
    .line 39
    iget-object v5, v5, Labib;->c:Ljava/lang/String;

    .line 40
    .line 41
    const-string v6, " "

    .line 42
    .line 43
    invoke-virtual {v5, v6}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 44
    .line 45
    .line 46
    move-result v5

    .line 47
    if-eqz v5, :cond_0

    .line 48
    .line 49
    invoke-virtual {v3, v2}, Laawz;->ak(I)V

    .line 50
    .line 51
    .line 52
    :cond_0
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 53
    .line 54
    .line 55
    move-result-object v2

    .line 56
    check-cast v2, Lkxw;

    .line 57
    .line 58
    iget-object v3, v1, Lkxw;->c:Laaxu;

    .line 59
    .line 60
    invoke-interface {v3}, Ljava/util/List;->isEmpty()Z

    .line 61
    .line 62
    .line 63
    move-result v3

    .line 64
    if-eqz v3, :cond_1

    .line 65
    .line 66
    const-string v1, ""

    .line 67
    .line 68
    goto :goto_0

    .line 69
    :cond_1
    iget-object v3, v2, Lkxw;->c:Laaxu;

    .line 70
    .line 71
    invoke-interface {v3}, Laaxu;->size()I

    .line 72
    .line 73
    .line 74
    move-result v3

    .line 75
    iget-object v5, v1, Lkxw;->c:Laaxu;

    .line 76
    .line 77
    invoke-interface {v5}, Laaxu;->size()I

    .line 78
    .line 79
    .line 80
    move-result v5

    .line 81
    invoke-static {v3, v5}, Lj$/util/stream/IntStream$-CC;->range(II)Lj$/util/stream/IntStream;

    .line 82
    .line 83
    .line 84
    move-result-object v3

    .line 85
    new-instance v5, Loau;

    .line 86
    .line 87
    const/4 v6, 0x4

    .line 88
    invoke-direct {v5, v1, v6}, Loau;-><init>(Ljava/lang/Object;I)V

    .line 89
    .line 90
    .line 91
    invoke-interface {v3, v5}, Lj$/util/stream/IntStream;->mapToObj(Ljava/util/function/IntFunction;)Lj$/util/stream/Stream;

    .line 92
    .line 93
    .line 94
    move-result-object v1

    .line 95
    invoke-static {}, Lj$/util/stream/Collectors;->joining()Lj$/util/stream/Collector;

    .line 96
    .line 97
    .line 98
    move-result-object v3

    .line 99
    invoke-interface {v1, v3}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 100
    .line 101
    .line 102
    move-result-object v1

    .line 103
    check-cast v1, Ljava/lang/String;

    .line 104
    .line 105
    invoke-virtual {v1}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 106
    .line 107
    .line 108
    move-result-object v1

    .line 109
    :goto_0
    invoke-virtual {v0}, Ltas;->c()Ltan;

    .line 110
    .line 111
    .line 112
    move-result-object v3

    .line 113
    iget-boolean v3, v3, Ltan;->c:Z

    .line 114
    .line 115
    const/4 v5, 0x0

    .line 116
    if-eqz v3, :cond_2

    .line 117
    .line 118
    sget-object v3, Ltax;->a:Ljava/util/regex/Pattern;

    .line 119
    .line 120
    invoke-virtual {v3, v1}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    .line 121
    .line 122
    .line 123
    move-result-object v1

    .line 124
    invoke-virtual {v1}, Ljava/util/regex/Matcher;->matches()Z

    .line 125
    .line 126
    .line 127
    move-result v1

    .line 128
    if-nez v1, :cond_3

    .line 129
    .line 130
    :cond_2
    move v4, v5

    .line 131
    :cond_3
    invoke-virtual {v0}, Ltas;->c()Ltan;

    .line 132
    .line 133
    .line 134
    move-result-object v1

    .line 135
    iget-boolean v1, v1, Ltan;->c:Z

    .line 136
    .line 137
    invoke-virtual {v0}, Ltas;->c()Ltan;

    .line 138
    .line 139
    .line 140
    move-result-object v3

    .line 141
    iget-object v3, v3, Ltan;->d:Ltar;

    .line 142
    .line 143
    invoke-virtual {v0, v4, v1, v3, v2}, Ltas;->i(ZZLtar;Lkxw;)V

    .line 144
    .line 145
    .line 146
    iget-object p0, p0, Ltai;->m:Ltba;

    .line 147
    .line 148
    invoke-interface {p0}, Ltba;->a()V

    .line 149
    .line 150
    .line 151
    return-void
.end method

.method public final E(Z)V
    .locals 3

    .line 1
    new-instance v0, Ltaf;

    .line 2
    .line 3
    invoke-direct {v0, p0, p1}, Ltaf;-><init>(Ltai;Z)V

    .line 4
    .line 5
    .line 6
    sget-object p1, Ltai;->e:Lj$/time/Duration;

    .line 7
    .line 8
    new-instance v1, Lsqm;

    .line 9
    .line 10
    const/16 v2, 0x11

    .line 11
    .line 12
    invoke-direct {v1, v2}, Lsqm;-><init>(I)V

    .line 13
    .line 14
    .line 15
    iget-object p0, p0, Ltai;->m:Ltba;

    .line 16
    .line 17
    invoke-interface {p0, v0, p1, v1}, Ltba;->e(Lyag;Lj$/time/Duration;Ljava/util/function/Function;)V

    .line 18
    .line 19
    .line 20
    return-void
.end method

.method public final F()V
    .locals 4

    .line 1
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    iget-object v1, p0, Ltai;->q:Lj$/time/Instant;

    .line 6
    .line 7
    invoke-virtual {v0, v1}, Lj$/time/Instant;->isBefore(Lj$/time/Instant;)Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    if-eqz v0, :cond_0

    .line 12
    .line 13
    sget-object p0, Ltai;->a:Lxhg;

    .line 14
    .line 15
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    check-cast p0, Lxhd;

    .line 20
    .line 21
    const/16 v0, 0x34b

    .line 22
    .line 23
    const-string v1, "KeyboardUiManagerImpl.java"

    .line 24
    .line 25
    const-string v2, "com/google/android/libraries/inputmethod/voice/smartdictation/service/keyboardui/KeyboardUiManagerImpl"

    .line 26
    .line 27
    const-string v3, "sendCloseTooltipsCommand"

    .line 28
    .line 29
    invoke-interface {p0, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 30
    .line 31
    .line 32
    move-result-object p0

    .line 33
    check-cast p0, Lxhd;

    .line 34
    .line 35
    const-string v0, "Skip sending CLOSE_TOOLTIPS command, debouncing still active [SD]"

    .line 36
    .line 37
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 38
    .line 39
    .line 40
    goto :goto_0

    .line 41
    :cond_0
    iget-object p0, p0, Ltai;->m:Ltba;

    .line 42
    .line 43
    sget-object v0, Leta;->a:Leta;

    .line 44
    .line 45
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 46
    .line 47
    .line 48
    move-result-object v0

    .line 49
    sget-object v1, Lesy;->a:Lesy;

    .line 50
    .line 51
    invoke-virtual {v0}, Laawz;->O()V

    .line 52
    .line 53
    .line 54
    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 55
    .line 56
    check-cast v2, Leta;

    .line 57
    .line 58
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 59
    .line 60
    .line 61
    iput-object v1, v2, Leta;->c:Ljava/lang/Object;

    .line 62
    .line 63
    const/16 v1, 0xb

    .line 64
    .line 65
    iput v1, v2, Leta;->b:I

    .line 66
    .line 67
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 68
    .line 69
    .line 70
    move-result-object v0

    .line 71
    check-cast v0, Leta;

    .line 72
    .line 73
    invoke-interface {p0, v0}, Ltba;->m(Leta;)V

    .line 74
    .line 75
    .line 76
    :goto_0
    return-void
.end method

.method public final G()V
    .locals 8

    .line 1
    iget-object v0, p0, Ltai;->h:Labso;

    .line 2
    .line 3
    invoke-interface {v0}, Labso;->get()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Laalr;

    .line 8
    .line 9
    iget-object v1, v0, Laalr;->b:Ljava/lang/Object;

    .line 10
    .line 11
    iget-object v2, p0, Ltai;->i:Ltas;

    .line 12
    .line 13
    invoke-virtual {v2}, Ltas;->d()Ltaq;

    .line 14
    .line 15
    .line 16
    move-result-object v2

    .line 17
    invoke-virtual {v0, v2}, Laalr;->g(Ltaq;)Ltbx;

    .line 18
    .line 19
    .line 20
    move-result-object v3

    .line 21
    invoke-static {v3}, Limy;->i(Ltbx;)Lkyd;

    .line 22
    .line 23
    .line 24
    move-result-object v4

    .line 25
    invoke-static {v4}, Lvki;->bf(Lkyd;)Z

    .line 26
    .line 27
    .line 28
    move-result v4

    .line 29
    if-nez v4, :cond_0

    .line 30
    .line 31
    sget-object v4, Ltau;->b:Ltau;

    .line 32
    .line 33
    check-cast v1, Limy;

    .line 34
    .line 35
    invoke-virtual {v1, v3, v4}, Limy;->j(Ltbx;Ltau;)Lycb;

    .line 36
    .line 37
    .line 38
    move-result-object v1

    .line 39
    goto :goto_0

    .line 40
    :cond_0
    move-object v4, v1

    .line 41
    check-cast v4, Limy;

    .line 42
    .line 43
    iget-object v5, v4, Limy;->a:Ljava/lang/Object;

    .line 44
    .line 45
    check-cast v5, Limy;

    .line 46
    .line 47
    iget-object v5, v5, Limy;->c:Ljava/lang/Object;

    .line 48
    .line 49
    check-cast v5, Ltcr;

    .line 50
    .line 51
    invoke-virtual {v5, v3}, Ltcr;->a(Ltbx;)Lycb;

    .line 52
    .line 53
    .line 54
    move-result-object v5

    .line 55
    new-instance v6, Llbd;

    .line 56
    .line 57
    const/16 v7, 0x13

    .line 58
    .line 59
    invoke-direct {v6, v1, v3, v7}, Llbd;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 60
    .line 61
    .line 62
    iget-object v4, v4, Limy;->c:Ljava/lang/Object;

    .line 63
    .line 64
    invoke-static {v5, v6, v4}, Lyab;->g(Lycb;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    .line 65
    .line 66
    .line 67
    move-result-object v4

    .line 68
    new-instance v5, Llbd;

    .line 69
    .line 70
    const/16 v6, 0x14

    .line 71
    .line 72
    invoke-direct {v5, v1, v3, v6}, Llbd;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 73
    .line 74
    .line 75
    sget-object v1, Lyav;->a:Lyav;

    .line 76
    .line 77
    invoke-static {v4, v5, v1}, Lyab;->g(Lycb;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    .line 78
    .line 79
    .line 80
    move-result-object v1

    .line 81
    :goto_0
    iget-object p0, p0, Ltai;->m:Ltba;

    .line 82
    .line 83
    invoke-virtual {v0, v2, v1}, Laalr;->j(Ltaq;Lycb;)Lycb;

    .line 84
    .line 85
    .line 86
    move-result-object v0

    .line 87
    invoke-interface {p0, v0}, Ltba;->l(Lycb;)V

    .line 88
    .line 89
    .line 90
    return-void
.end method

.method public final H()V
    .locals 2

    .line 1
    iget-object v0, p0, Ltai;->h:Labso;

    .line 2
    .line 3
    invoke-interface {v0}, Labso;->get()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Laalr;

    .line 8
    .line 9
    iget-object v1, p0, Ltai;->i:Ltas;

    .line 10
    .line 11
    invoke-virtual {v1}, Ltas;->d()Ltaq;

    .line 12
    .line 13
    .line 14
    move-result-object v1

    .line 15
    invoke-virtual {v0, v1}, Laalr;->i(Ltaq;)Lycb;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    iget-object p0, p0, Ltai;->m:Ltba;

    .line 20
    .line 21
    invoke-interface {p0, v0}, Ltba;->l(Lycb;)V

    .line 22
    .line 23
    .line 24
    return-void
.end method

.method public final I()V
    .locals 6

    .line 1
    iget-object v0, p0, Ltai;->h:Labso;

    .line 2
    .line 3
    invoke-interface {v0}, Labso;->get()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Laalr;

    .line 8
    .line 9
    iget-object v1, p0, Ltai;->i:Ltas;

    .line 10
    .line 11
    invoke-virtual {v1}, Ltas;->d()Ltaq;

    .line 12
    .line 13
    .line 14
    move-result-object v1

    .line 15
    invoke-virtual {v0, v1}, Laalr;->h(Ltaq;)Lycb;

    .line 16
    .line 17
    .line 18
    move-result-object v2

    .line 19
    new-instance v3, Llbd;

    .line 20
    .line 21
    const/16 v4, 0x10

    .line 22
    .line 23
    const/4 v5, 0x0

    .line 24
    invoke-direct {v3, v0, v1, v4, v5}, Llbd;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 25
    .line 26
    .line 27
    sget-object v4, Lyav;->a:Lyav;

    .line 28
    .line 29
    invoke-static {v2, v3, v4}, Lyab;->g(Lycb;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    .line 30
    .line 31
    .line 32
    move-result-object v2

    .line 33
    new-instance v3, Lnvh;

    .line 34
    .line 35
    const/16 v4, 0x12

    .line 36
    .line 37
    invoke-direct {v3, v0, v1, v4, v5}, Lnvh;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 38
    .line 39
    .line 40
    iget-object v0, v0, Laalr;->e:Ljava/lang/Object;

    .line 41
    .line 42
    invoke-static {v2, v3, v0}, Lyab;->f(Lycb;Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 43
    .line 44
    .line 45
    move-result-object v0

    .line 46
    iget-object p0, p0, Ltai;->m:Ltba;

    .line 47
    .line 48
    invoke-interface {p0, v0}, Ltba;->l(Lycb;)V

    .line 49
    .line 50
    .line 51
    return-void
.end method

.method public final J()Z
    .locals 2

    .line 1
    iget-object p0, p0, Ltai;->i:Ltas;

    .line 2
    .line 3
    invoke-virtual {p0}, Ltas;->e()Lj$/util/Optional;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    invoke-virtual {p0}, Lj$/util/Optional;->isPresent()Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    const/4 v1, 0x1

    .line 12
    if-ne v1, v0, :cond_0

    .line 13
    .line 14
    invoke-virtual {p0}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    check-cast p0, Ltjn;

    .line 19
    .line 20
    iget-object p0, p0, Ltjn;->h:Lkyd;

    .line 21
    .line 22
    invoke-static {p0}, Lvki;->be(Lkyd;)Z

    .line 23
    .line 24
    .line 25
    move-result p0

    .line 26
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    invoke-static {p0}, Lj$/util/Optional;->ofNullable(Ljava/lang/Object;)Lj$/util/Optional;

    .line 31
    .line 32
    .line 33
    move-result-object p0

    .line 34
    :cond_0
    invoke-virtual {p0}, Lj$/util/Optional;->isPresent()Z

    .line 35
    .line 36
    .line 37
    move-result v0

    .line 38
    if-eq v1, v0, :cond_1

    .line 39
    .line 40
    invoke-static {}, Lsqy;->a()Z

    .line 41
    .line 42
    .line 43
    move-result p0

    .line 44
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 45
    .line 46
    .line 47
    move-result-object p0

    .line 48
    goto :goto_0

    .line 49
    :cond_1
    invoke-virtual {p0}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 50
    .line 51
    .line 52
    move-result-object p0

    .line 53
    :goto_0
    check-cast p0, Ljava/lang/Boolean;

    .line 54
    .line 55
    invoke-virtual {p0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 56
    .line 57
    .line 58
    move-result p0

    .line 59
    return p0
.end method

.method public final a()Lkyi;
    .locals 0

    .line 1
    iget-object p0, p0, Ltai;->i:Ltas;

    .line 2
    .line 3
    invoke-virtual {p0}, Ltas;->b()Lkyi;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final b(Labau;)Lycb;
    .locals 0

    .line 1
    iget-object p0, p0, Ltai;->j:Labso;

    .line 2
    .line 3
    invoke-interface {p0}, Labso;->get()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Lszv;

    .line 8
    .line 9
    invoke-interface {p0, p1}, Lszv;->b(Labau;)Lycb;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    return-object p0
.end method

.method public final c(Letc;)V
    .locals 2

    .line 1
    new-instance v0, Lsqg;

    .line 2
    .line 3
    const/4 v1, 0x4

    .line 4
    invoke-direct {v0, p0, p1, v1}, Lsqg;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 5
    .line 6
    .line 7
    iget-object p0, p0, Ltai;->l:Ljava/util/concurrent/Executor;

    .line 8
    .line 9
    invoke-interface {p0, v0}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 10
    .line 11
    .line 12
    return-void
.end method

.method public final d()V
    .locals 2

    .line 1
    new-instance v0, Lsbh;

    .line 2
    .line 3
    const/16 v1, 0xc

    .line 4
    .line 5
    invoke-direct {v0, p0, v1}, Lsbh;-><init>(Ljava/lang/Object;I)V

    .line 6
    .line 7
    .line 8
    iget-object p0, p0, Ltai;->l:Ljava/util/concurrent/Executor;

    .line 9
    .line 10
    invoke-interface {p0, v0}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 11
    .line 12
    .line 13
    return-void
.end method

.method public final e(Labat;)V
    .locals 5

    .line 1
    sget-object v0, Ltai;->a:Lxhg;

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
    const/16 v1, 0xfd

    .line 10
    .line 11
    const-string v2, "KeyboardUiManagerImpl.java"

    .line 12
    .line 13
    const-string v3, "com/google/android/libraries/inputmethod/voice/smartdictation/service/keyboardui/KeyboardUiManagerImpl"

    .line 14
    .line 15
    const-string v4, "onDictationEnded"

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
    new-instance v1, Luuk;

    .line 24
    .line 25
    invoke-direct {v1, p1}, Luuk;-><init>(Ljava/lang/Enum;)V

    .line 26
    .line 27
    .line 28
    const-string v2, "#onDictationEnded scheduled: %s [SD]"

    .line 29
    .line 30
    invoke-interface {v0, v2, v1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 31
    .line 32
    .line 33
    new-instance v0, Lsqg;

    .line 34
    .line 35
    const/16 v1, 0xa

    .line 36
    .line 37
    const/4 v2, 0x0

    .line 38
    invoke-direct {v0, p0, p1, v1, v2}, Lsqg;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 39
    .line 40
    .line 41
    iget-object p0, p0, Ltai;->l:Ljava/util/concurrent/Executor;

    .line 42
    .line 43
    invoke-interface {p0, v0}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 44
    .line 45
    .line 46
    return-void
.end method

.method public final f(Ltjn;)V
    .locals 5

    .line 1
    sget-object v0, Ltai;->a:Lxhg;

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
    const/16 v1, 0xd5

    .line 10
    .line 11
    const-string v2, "KeyboardUiManagerImpl.java"

    .line 12
    .line 13
    const-string v3, "com/google/android/libraries/inputmethod/voice/smartdictation/service/keyboardui/KeyboardUiManagerImpl"

    .line 14
    .line 15
    const-string v4, "onDictationLocaleChanged"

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
    const-string v1, "#onDictationLocaleChanged scheduled: %s [SD]"

    .line 24
    .line 25
    invoke-interface {v0, v1, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 26
    .line 27
    .line 28
    new-instance v0, Lqiz;

    .line 29
    .line 30
    const/16 v1, 0x9

    .line 31
    .line 32
    invoke-direct {v0, p0, p1, v1}, Lqiz;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 33
    .line 34
    .line 35
    iget-object p0, p0, Ltai;->l:Ljava/util/concurrent/Executor;

    .line 36
    .line 37
    invoke-interface {p0, v0}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 38
    .line 39
    .line 40
    return-void
.end method

.method public final g(Ltjn;)V
    .locals 0

    .line 1
    iget-object p0, p0, Ltai;->i:Ltas;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Ltas;->g(Ltjn;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final h(Ltjn;)V
    .locals 5

    .line 1
    sget-object v0, Ltai;->a:Lxhg;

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
    const/16 v1, 0xaa

    .line 10
    .line 11
    const-string v2, "KeyboardUiManagerImpl.java"

    .line 12
    .line 13
    const-string v3, "com/google/android/libraries/inputmethod/voice/smartdictation/service/keyboardui/KeyboardUiManagerImpl"

    .line 14
    .line 15
    const-string v4, "onDictationStarted"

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
    const-string v1, "#onDictationStarted scheduled: %s [SD]"

    .line 24
    .line 25
    invoke-interface {v0, v1, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 26
    .line 27
    .line 28
    new-instance v0, Lsqg;

    .line 29
    .line 30
    const/4 v1, 0x5

    .line 31
    const/4 v2, 0x0

    .line 32
    invoke-direct {v0, p0, p1, v1, v2}, Lsqg;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 33
    .line 34
    .line 35
    iget-object p0, p0, Ltai;->l:Ljava/util/concurrent/Executor;

    .line 36
    .line 37
    invoke-interface {p0, v0}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 38
    .line 39
    .line 40
    return-void
.end method

.method public final i(Lycb;)V
    .locals 2

    .line 1
    new-instance v0, Ltak;

    .line 2
    .line 3
    const/4 v1, 0x7

    .line 4
    invoke-direct {v0, p1, v1}, Ltak;-><init>(Ljava/lang/Object;I)V

    .line 5
    .line 6
    .line 7
    iget-object p0, p0, Ltai;->i:Ltas;

    .line 8
    .line 9
    invoke-virtual {p0, v0}, Ltas;->j(Lacxs;)V

    .line 10
    .line 11
    .line 12
    return-void
.end method

.method public final j(Lkyi;)V
    .locals 9

    .line 1
    invoke-virtual {p0}, Ltai;->a()Lkyi;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    iget v1, v0, Lkyi;->b:I

    .line 6
    .line 7
    invoke-static {v1}, Lkyh;->b(I)Lkyh;

    .line 8
    .line 9
    .line 10
    move-result-object v1

    .line 11
    if-nez v1, :cond_0

    .line 12
    .line 13
    sget-object v1, Lkyh;->j:Lkyh;

    .line 14
    .line 15
    :cond_0
    sget-object v2, Lkyh;->h:Lkyh;

    .line 16
    .line 17
    const/4 v3, 0x0

    .line 18
    const/4 v4, 0x1

    .line 19
    if-eq v1, v2, :cond_1

    .line 20
    .line 21
    move v1, v3

    .line 22
    goto :goto_0

    .line 23
    :cond_1
    move v1, v4

    .line 24
    :goto_0
    iget v5, p1, Lkyi;->b:I

    .line 25
    .line 26
    invoke-static {v5}, Lkyh;->b(I)Lkyh;

    .line 27
    .line 28
    .line 29
    move-result-object v5

    .line 30
    if-nez v5, :cond_2

    .line 31
    .line 32
    sget-object v5, Lkyh;->j:Lkyh;

    .line 33
    .line 34
    :cond_2
    if-eq v5, v2, :cond_3

    .line 35
    .line 36
    move v2, v3

    .line 37
    goto :goto_1

    .line 38
    :cond_3
    move v2, v4

    .line 39
    :goto_1
    if-ne v1, v2, :cond_9

    .line 40
    .line 41
    iget v1, v0, Lkyi;->h:I

    .line 42
    .line 43
    iget v2, p1, Lkyi;->h:I

    .line 44
    .line 45
    if-ne v1, v2, :cond_9

    .line 46
    .line 47
    iget v1, v0, Lkyi;->m:I

    .line 48
    .line 49
    iget v2, p1, Lkyi;->m:I

    .line 50
    .line 51
    if-ne v1, v2, :cond_9

    .line 52
    .line 53
    iget-boolean v1, v0, Lkyi;->i:Z

    .line 54
    .line 55
    iget-boolean v2, p1, Lkyi;->i:Z

    .line 56
    .line 57
    if-ne v1, v2, :cond_9

    .line 58
    .line 59
    iget v1, v0, Lkyi;->k:I

    .line 60
    .line 61
    invoke-static {v1}, La;->aI(I)I

    .line 62
    .line 63
    .line 64
    move-result v1

    .line 65
    if-nez v1, :cond_4

    .line 66
    .line 67
    move v1, v4

    .line 68
    :cond_4
    iget v2, p1, Lkyi;->k:I

    .line 69
    .line 70
    invoke-static {v2}, La;->aI(I)I

    .line 71
    .line 72
    .line 73
    move-result v2

    .line 74
    if-nez v2, :cond_5

    .line 75
    .line 76
    move v2, v4

    .line 77
    :cond_5
    if-ne v1, v2, :cond_9

    .line 78
    .line 79
    iget v1, v0, Lkyi;->l:I

    .line 80
    .line 81
    invoke-static {v1}, La;->ba(I)I

    .line 82
    .line 83
    .line 84
    move-result v1

    .line 85
    if-nez v1, :cond_6

    .line 86
    .line 87
    move v1, v4

    .line 88
    :cond_6
    iget v2, p1, Lkyi;->l:I

    .line 89
    .line 90
    invoke-static {v2}, La;->ba(I)I

    .line 91
    .line 92
    .line 93
    move-result v2

    .line 94
    if-nez v2, :cond_7

    .line 95
    .line 96
    move v2, v4

    .line 97
    :cond_7
    if-ne v1, v2, :cond_9

    .line 98
    .line 99
    iget-object v1, p0, Ltai;->p:Labso;

    .line 100
    .line 101
    invoke-interface {v1}, Labso;->get()Ljava/lang/Object;

    .line 102
    .line 103
    .line 104
    move-result-object v2

    .line 105
    check-cast v2, Ltka;

    .line 106
    .line 107
    invoke-virtual {v2}, Ltka;->d()Z

    .line 108
    .line 109
    .line 110
    move-result v2

    .line 111
    sget-object v3, Ltai;->a:Lxhg;

    .line 112
    .line 113
    invoke-virtual {v3}, Lxgw;->b()Lxhu;

    .line 114
    .line 115
    .line 116
    move-result-object v3

    .line 117
    check-cast v3, Lxhd;

    .line 118
    .line 119
    const/16 v5, 0x257

    .line 120
    .line 121
    const-string v6, "KeyboardUiManagerImpl.java"

    .line 122
    .line 123
    const-string v7, "com/google/android/libraries/inputmethod/voice/smartdictation/service/keyboardui/KeyboardUiManagerImpl"

    .line 124
    .line 125
    const-string v8, "onJarvisState"

    .line 126
    .line 127
    invoke-interface {v3, v7, v8, v5, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 128
    .line 129
    .line 130
    move-result-object v3

    .line 131
    check-cast v3, Lxhd;

    .line 132
    .line 133
    const-string v5, "#onJarvisState: %s isProofreadEnabled %s [SD]"

    .line 134
    .line 135
    invoke-interface {v3, v5, p1, v2}, Lxhd;->J(Ljava/lang/String;Ljava/lang/Object;Z)V

    .line 136
    .line 137
    .line 138
    if-eqz v2, :cond_a

    .line 139
    .line 140
    invoke-interface {v1}, Labso;->get()Ljava/lang/Object;

    .line 141
    .line 142
    .line 143
    move-result-object v2

    .line 144
    check-cast v2, Ltka;

    .line 145
    .line 146
    invoke-virtual {v2, v0}, Ltka;->b(Lkyi;)Z

    .line 147
    .line 148
    .line 149
    move-result v2

    .line 150
    invoke-interface {v1}, Labso;->get()Ljava/lang/Object;

    .line 151
    .line 152
    .line 153
    move-result-object v3

    .line 154
    check-cast v3, Ltka;

    .line 155
    .line 156
    invoke-virtual {v3, p1}, Ltka;->b(Lkyi;)Z

    .line 157
    .line 158
    .line 159
    move-result v3

    .line 160
    iget-boolean v0, v0, Lkyi;->d:Z

    .line 161
    .line 162
    iget-boolean v5, p1, Lkyi;->d:Z

    .line 163
    .line 164
    iget-object v6, p0, Ltai;->i:Ltas;

    .line 165
    .line 166
    invoke-virtual {v6, p1}, Ltas;->h(Lkyi;)V

    .line 167
    .line 168
    .line 169
    if-nez v2, :cond_8

    .line 170
    .line 171
    if-nez v3, :cond_8

    .line 172
    .line 173
    if-ne v0, v5, :cond_8

    .line 174
    .line 175
    invoke-interface {v1}, Labso;->get()Ljava/lang/Object;

    .line 176
    .line 177
    .line 178
    move-result-object v0

    .line 179
    check-cast v0, Ltka;

    .line 180
    .line 181
    invoke-virtual {v0, p1}, Ltka;->e(Lkyi;)Z

    .line 182
    .line 183
    .line 184
    move-result p1

    .line 185
    if-eqz p1, :cond_a

    .line 186
    .line 187
    :cond_8
    invoke-virtual {p0}, Ltai;->G()V

    .line 188
    .line 189
    .line 190
    invoke-virtual {p0, v4}, Ltai;->E(Z)V

    .line 191
    .line 192
    .line 193
    goto :goto_2

    .line 194
    :cond_9
    iget-object v0, p0, Ltai;->i:Ltas;

    .line 195
    .line 196
    invoke-virtual {v0, p1}, Ltas;->h(Lkyi;)V

    .line 197
    .line 198
    .line 199
    invoke-virtual {p0}, Ltai;->G()V

    .line 200
    .line 201
    .line 202
    invoke-virtual {p0, v3}, Ltai;->E(Z)V

    .line 203
    .line 204
    .line 205
    :cond_a
    :goto_2
    return-void
.end method

.method public final k(Lkyp;)V
    .locals 2

    .line 1
    new-instance v0, Lsqg;

    .line 2
    .line 3
    const/4 v1, 0x7

    .line 4
    invoke-direct {v0, p0, p1, v1}, Lsqg;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 5
    .line 6
    .line 7
    iget-object p0, p0, Ltai;->l:Ljava/util/concurrent/Executor;

    .line 8
    .line 9
    invoke-interface {p0, v0}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 10
    .line 11
    .line 12
    return-void
.end method

.method public final l()V
    .locals 5

    .line 1
    sget-object v0, Ltai;->a:Lxhg;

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
    const/16 v1, 0x92

    .line 10
    .line 11
    const-string v2, "KeyboardUiManagerImpl.java"

    .line 12
    .line 13
    const-string v3, "com/google/android/libraries/inputmethod/voice/smartdictation/service/keyboardui/KeyboardUiManagerImpl"

    .line 14
    .line 15
    const-string v4, "onKeyboardShown"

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
    const-string v1, "#onKeyboardShown scheduled [SD]"

    .line 24
    .line 25
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 26
    .line 27
    .line 28
    new-instance v0, Lqvl;

    .line 29
    .line 30
    const/16 v1, 0xb

    .line 31
    .line 32
    invoke-direct {v0, p0, v1}, Lqvl;-><init>(Ljava/lang/Object;I)V

    .line 33
    .line 34
    .line 35
    iget-object p0, p0, Ltai;->l:Ljava/util/concurrent/Executor;

    .line 36
    .line 37
    invoke-interface {p0, v0}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 38
    .line 39
    .line 40
    return-void
.end method

.method public final m()V
    .locals 5

    .line 1
    sget-object v0, Ltai;->a:Lxhg;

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
    const/16 v1, 0xa0

    .line 10
    .line 11
    const-string v2, "KeyboardUiManagerImpl.java"

    .line 12
    .line 13
    const-string v3, "com/google/android/libraries/inputmethod/voice/smartdictation/service/keyboardui/KeyboardUiManagerImpl"

    .line 14
    .line 15
    const-string v4, "onKeyboardShownAgain"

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
    const-string v1, "#onKeyboardShownAgain scheduled [SD]"

    .line 24
    .line 25
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 26
    .line 27
    .line 28
    new-instance v0, Lqvl;

    .line 29
    .line 30
    const/16 v1, 0xa

    .line 31
    .line 32
    invoke-direct {v0, p0, v1}, Lqvl;-><init>(Ljava/lang/Object;I)V

    .line 33
    .line 34
    .line 35
    iget-object p0, p0, Ltai;->l:Ljava/util/concurrent/Executor;

    .line 36
    .line 37
    invoke-interface {p0, v0}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 38
    .line 39
    .line 40
    return-void
.end method

.method public final n(Lwyx;)V
    .locals 2

    .line 1
    const-string v0, "suggestions"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    new-instance v0, Ltak;

    .line 7
    .line 8
    const/4 v1, 0x2

    .line 9
    invoke-direct {v0, p1, v1}, Ltak;-><init>(Ljava/lang/Object;I)V

    .line 10
    .line 11
    .line 12
    iget-object p0, p0, Ltai;->i:Ltas;

    .line 13
    .line 14
    invoke-virtual {p0, v0}, Ltas;->j(Lacxs;)V

    .line 15
    .line 16
    .line 17
    return-void
.end method

.method public final o(Lkyk;)V
    .locals 2

    .line 1
    new-instance v0, Lsqg;

    .line 2
    .line 3
    const/4 v1, 0x6

    .line 4
    invoke-direct {v0, p0, p1, v1}, Lsqg;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 5
    .line 6
    .line 7
    iget-object p0, p0, Ltai;->l:Ljava/util/concurrent/Executor;

    .line 8
    .line 9
    invoke-interface {p0, v0}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 10
    .line 11
    .line 12
    return-void
.end method

.method public final p()V
    .locals 1

    .line 1
    iget-object v0, p0, Ltai;->t:Labso;

    .line 2
    .line 3
    invoke-interface {v0}, Labso;->get()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Ltaa;

    .line 8
    .line 9
    invoke-interface {v0}, Ltaa;->a()Leta;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    iget-object p0, p0, Ltai;->m:Ltba;

    .line 14
    .line 15
    invoke-interface {p0, v0}, Ltba;->m(Leta;)V

    .line 16
    .line 17
    .line 18
    return-void
.end method

.method public final q()V
    .locals 1

    .line 1
    iget-object v0, p0, Ltai;->t:Labso;

    .line 2
    .line 3
    invoke-interface {v0}, Labso;->get()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Ltaa;

    .line 8
    .line 9
    invoke-interface {v0}, Ltaa;->b()Leta;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    iget-object p0, p0, Ltai;->m:Ltba;

    .line 14
    .line 15
    invoke-interface {p0, v0}, Ltba;->m(Leta;)V

    .line 16
    .line 17
    .line 18
    return-void
.end method

.method public final r(Letd;Letc;Ltac;)V
    .locals 1

    .line 1
    new-instance v0, Ltae;

    .line 2
    .line 3
    invoke-direct {v0, p0, p1, p2, p3}, Ltae;-><init>(Ltai;Letd;Letc;Ltac;)V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Ltai;->l:Ljava/util/concurrent/Executor;

    .line 7
    .line 8
    invoke-interface {p0, v0}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public final s(Lkxr;)V
    .locals 3

    .line 1
    invoke-virtual {p1}, Lkxr;->name()Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0}, Ltai;->F()V

    .line 5
    .line 6
    .line 7
    iget-object v0, p0, Ltai;->j:Labso;

    .line 8
    .line 9
    invoke-interface {v0}, Labso;->get()Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    check-cast v0, Lszv;

    .line 14
    .line 15
    sget-object v1, Lkyk;->n:Lkyk;

    .line 16
    .line 17
    invoke-interface {v0, v1}, Lszv;->i(Lkyk;)Lycb;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    const/4 v1, 0x0

    .line 22
    new-array v1, v1, [Ljava/lang/Object;

    .line 23
    .line 24
    const-string v2, "Dismissing learning center tip failed [SD]"

    .line 25
    .line 26
    invoke-static {v0, v2, v1}, Ltjs;->k(Lycb;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 27
    .line 28
    .line 29
    iget-object v0, p0, Ltai;->t:Labso;

    .line 30
    .line 31
    invoke-interface {v0}, Labso;->get()Ljava/lang/Object;

    .line 32
    .line 33
    .line 34
    move-result-object v0

    .line 35
    check-cast v0, Ltaa;

    .line 36
    .line 37
    invoke-interface {v0, p1}, Ltaa;->c(Lkxr;)Leta;

    .line 38
    .line 39
    .line 40
    move-result-object p1

    .line 41
    iget-object p0, p0, Ltai;->m:Ltba;

    .line 42
    .line 43
    invoke-interface {p0, p1}, Ltba;->m(Leta;)V

    .line 44
    .line 45
    .line 46
    return-void
.end method

.method public final t()V
    .locals 2

    .line 1
    new-instance v0, Lsbh;

    .line 2
    .line 3
    const/16 v1, 0xd

    .line 4
    .line 5
    invoke-direct {v0, p0, v1}, Lsbh;-><init>(Ljava/lang/Object;I)V

    .line 6
    .line 7
    .line 8
    iget-object p0, p0, Ltai;->l:Ljava/util/concurrent/Executor;

    .line 9
    .line 10
    invoke-interface {p0, v0}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 11
    .line 12
    .line 13
    return-void
.end method

.method public final u()V
    .locals 1

    .line 1
    iget-object v0, p0, Ltai;->t:Labso;

    .line 2
    .line 3
    invoke-interface {v0}, Labso;->get()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Ltaa;

    .line 8
    .line 9
    invoke-interface {v0}, Ltaa;->d()Leta;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    iget-object p0, p0, Ltai;->m:Ltba;

    .line 14
    .line 15
    invoke-interface {p0, v0}, Ltba;->m(Leta;)V

    .line 16
    .line 17
    .line 18
    return-void
.end method

.method public final v(ZLj$/util/Optional;)V
    .locals 6

    .line 1
    new-instance v0, Lfjf;

    .line 2
    .line 3
    const/16 v4, 0xc

    .line 4
    .line 5
    const/4 v5, 0x0

    .line 6
    move-object v1, p0

    .line 7
    move v2, p1

    .line 8
    move-object v3, p2

    .line 9
    invoke-direct/range {v0 .. v5}, Lfjf;-><init>(Ljava/lang/Object;ZLjava/lang/Object;I[B)V

    .line 10
    .line 11
    .line 12
    iget-object p0, v1, Ltai;->l:Ljava/util/concurrent/Executor;

    .line 13
    .line 14
    invoke-interface {p0, v0}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 15
    .line 16
    .line 17
    return-void
.end method

.method public final w(Ltjn;)V
    .locals 5

    .line 1
    sget-object v0, Ltai;->a:Lxhg;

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
    const/16 v1, 0xc8

    .line 10
    .line 11
    const-string v2, "KeyboardUiManagerImpl.java"

    .line 12
    .line 13
    const-string v3, "com/google/android/libraries/inputmethod/voice/smartdictation/service/keyboardui/KeyboardUiManagerImpl"

    .line 14
    .line 15
    const-string v4, "onStickyChanged"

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
    const-string v1, "#onStickyChanged scheduled: %s [SD]"

    .line 24
    .line 25
    invoke-interface {v0, v1, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 26
    .line 27
    .line 28
    new-instance v0, Lsqg;

    .line 29
    .line 30
    const/16 v1, 0x8

    .line 31
    .line 32
    const/4 v2, 0x0

    .line 33
    invoke-direct {v0, p0, p1, v1, v2}, Lsqg;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 34
    .line 35
    .line 36
    iget-object p0, p0, Ltai;->l:Ljava/util/concurrent/Executor;

    .line 37
    .line 38
    invoke-interface {p0, v0}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 39
    .line 40
    .line 41
    return-void
.end method

.method public final x(Lkzr;)V
    .locals 2

    .line 1
    new-instance v0, Lsqg;

    .line 2
    .line 3
    const/16 v1, 0x9

    .line 4
    .line 5
    invoke-direct {v0, p0, p1, v1}, Lsqg;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 6
    .line 7
    .line 8
    iget-object p0, p0, Ltai;->l:Ljava/util/concurrent/Executor;

    .line 9
    .line 10
    invoke-interface {p0, v0}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 11
    .line 12
    .line 13
    return-void
.end method

.method public final y()V
    .locals 5

    .line 1
    sget-object v0, Ltai;->a:Lxhg;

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
    const/16 v1, 0x28c

    .line 10
    .line 11
    const-string v2, "KeyboardUiManagerImpl.java"

    .line 12
    .line 13
    const-string v3, "com/google/android/libraries/inputmethod/voice/smartdictation/service/keyboardui/KeyboardUiManagerImpl"

    .line 14
    .line 15
    const-string v4, "onUserTriggeredLanguagePackDownload"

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
    const-string v1, "onUserTriggeredLanguagePackDownload [SD]"

    .line 24
    .line 25
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 26
    .line 27
    .line 28
    iget-object v0, p0, Ltai;->t:Labso;

    .line 29
    .line 30
    invoke-interface {v0}, Labso;->get()Ljava/lang/Object;

    .line 31
    .line 32
    .line 33
    move-result-object v0

    .line 34
    check-cast v0, Ltaa;

    .line 35
    .line 36
    invoke-interface {v0}, Ltaa;->e()Leta;

    .line 37
    .line 38
    .line 39
    move-result-object v0

    .line 40
    iget-object p0, p0, Ltai;->m:Ltba;

    .line 41
    .line 42
    invoke-interface {p0, v0}, Ltba;->m(Leta;)V

    .line 43
    .line 44
    .line 45
    return-void
.end method

.method public final z(Lkxw;Z)V
    .locals 2

    .line 1
    new-instance v0, Lfjf;

    .line 2
    .line 3
    const/16 v1, 0xb

    .line 4
    .line 5
    invoke-direct {v0, p0, p2, p1, v1}, Lfjf;-><init>(Ljava/lang/Object;ZLjava/lang/Object;I)V

    .line 6
    .line 7
    .line 8
    iget-object p0, p0, Ltai;->l:Ljava/util/concurrent/Executor;

    .line 9
    .line 10
    invoke-interface {p0, v0}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 11
    .line 12
    .line 13
    return-void
.end method
