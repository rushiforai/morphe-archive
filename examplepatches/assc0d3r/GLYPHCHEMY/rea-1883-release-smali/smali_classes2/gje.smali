.class public final Lgje;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lgkf;


# static fields
.field public static final a:Lxhg;

.field private static final f:Ljava/util/regex/Pattern;


# instance fields
.field public final b:Landroid/content/Context;

.field public final c:Lgkj;

.field public final d:Lhbr;

.field public final e:Ljava/util/Random;

.field private final g:Lactd;

.field private h:Ljava/lang/String;

.field private i:Ljava/lang/String;

.field private j:Lwyx;

.field private final k:Lqhw;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/expression/candidatesupplier/DynamicArtSupplier"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lgje;->a:Lxhg;

    .line 8
    .line 9
    const-string v0, "_([0-9])+line"

    .line 10
    .line 11
    invoke-static {v0}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    sput-object v0, Lgje;->f:Ljava/util/regex/Pattern;

    .line 16
    .line 17
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lgkj;Lhbr;Ljava/util/Random;Lactd;Lqhw;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    sget-object v0, Lxed;->a:Lwyx;

    .line 5
    .line 6
    iput-object v0, p0, Lgje;->j:Lwyx;

    .line 7
    .line 8
    iput-object p1, p0, Lgje;->b:Landroid/content/Context;

    .line 9
    .line 10
    iput-object p2, p0, Lgje;->c:Lgkj;

    .line 11
    .line 12
    iput-object p3, p0, Lgje;->d:Lhbr;

    .line 13
    .line 14
    iput-object p4, p0, Lgje;->e:Ljava/util/Random;

    .line 15
    .line 16
    iput-object p5, p0, Lgje;->g:Lactd;

    .line 17
    .line 18
    iput-object p6, p0, Lgje;->k:Lqhw;

    .line 19
    .line 20
    return-void
.end method

.method private static f(Lwyx;Lzdq;)Lwrk;
    .locals 5

    .line 1
    invoke-static {p0}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    new-instance v0, Lfum;

    .line 6
    .line 7
    const/4 v1, 0x5

    .line 8
    invoke-direct {v0, p1, v1}, Lfum;-><init>(Ljava/lang/Object;I)V

    .line 9
    .line 10
    .line 11
    invoke-interface {p0, v0}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    sget-object v0, Lwwd;->a:Lj$/util/stream/Collector;

    .line 16
    .line 17
    invoke-interface {p0, v0}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    check-cast p0, Lwyx;

    .line 22
    .line 23
    invoke-virtual {p0}, Lwyx;->size()I

    .line 24
    .line 25
    .line 26
    move-result v0

    .line 27
    const/4 v1, 0x1

    .line 28
    if-ne v0, v1, :cond_0

    .line 29
    .line 30
    const/4 p1, 0x0

    .line 31
    invoke-virtual {p0, p1}, Lwyx;->get(I)Ljava/lang/Object;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    check-cast p0, Lzeg;

    .line 36
    .line 37
    invoke-static {p0}, Lwrk;->i(Ljava/lang/Object;)Lwrk;

    .line 38
    .line 39
    .line 40
    move-result-object p0

    .line 41
    goto :goto_0

    .line 42
    :cond_0
    sget-object v0, Lgje;->a:Lxhg;

    .line 43
    .line 44
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 45
    .line 46
    .line 47
    move-result-object v0

    .line 48
    check-cast v0, Lxhd;

    .line 49
    .line 50
    const/16 v1, 0x13f

    .line 51
    .line 52
    const-string v2, "DynamicArtSupplier.java"

    .line 53
    .line 54
    const-string v3, "com/google/android/apps/inputmethod/libs/expression/candidatesupplier/DynamicArtSupplier"

    .line 55
    .line 56
    const-string v4, "getOnlyCandidateFromType"

    .line 57
    .line 58
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 59
    .line 60
    .line 61
    move-result-object v0

    .line 62
    check-cast v0, Lxhd;

    .line 63
    .line 64
    iget p1, p1, Lzdq;->J:I

    .line 65
    .line 66
    invoke-virtual {p0}, Lwyx;->size()I

    .line 67
    .line 68
    .line 69
    move-result p0

    .line 70
    const-string v1, "The number of candidate type %d is :%d, the number is not correct, it should be 1"

    .line 71
    .line 72
    invoke-interface {v0, v1, p1, p0}, Lxhd;->z(Ljava/lang/String;II)V

    .line 73
    .line 74
    .line 75
    sget-object p0, Lwpr;->a:Lwpr;

    .line 76
    .line 77
    :goto_0
    return-object p0
.end method

.method private static g(Lwyx;)Lwyx;
    .locals 9

    .line 1
    new-instance v0, Ljava/util/LinkedHashMap;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/util/LinkedHashMap;-><init>()V

    .line 4
    .line 5
    .line 6
    invoke-interface {p0}, Ljava/util/List;->size()I

    .line 7
    .line 8
    .line 9
    move-result v1

    .line 10
    const/4 v2, 0x0

    .line 11
    move v3, v2

    .line 12
    :goto_0
    if-ge v3, v1, :cond_6

    .line 13
    .line 14
    invoke-interface {p0, v3}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 15
    .line 16
    .line 17
    move-result-object v4

    .line 18
    check-cast v4, Lgkc;

    .line 19
    .line 20
    invoke-virtual {v4}, Lgkc;->h()Lozf;

    .line 21
    .line 22
    .line 23
    move-result-object v5

    .line 24
    iget-object v5, v5, Lozf;->j:Landroid/net/Uri;

    .line 25
    .line 26
    invoke-static {v5}, Lhca;->t(Landroid/net/Uri;)Z

    .line 27
    .line 28
    .line 29
    move-result v6

    .line 30
    const/4 v7, 0x0

    .line 31
    if-nez v6, :cond_0

    .line 32
    .line 33
    move-object v6, v7

    .line 34
    goto :goto_1

    .line 35
    :cond_0
    const-string v6, "animation"

    .line 36
    .line 37
    invoke-virtual {v5, v6}, Landroid/net/Uri;->getQueryParameter(Ljava/lang/String;)Ljava/lang/String;

    .line 38
    .line 39
    .line 40
    move-result-object v6

    .line 41
    :goto_1
    if-eqz v6, :cond_2

    .line 42
    .line 43
    sget-object v7, Lgje;->f:Ljava/util/regex/Pattern;

    .line 44
    .line 45
    invoke-virtual {v7, v6}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    .line 46
    .line 47
    .line 48
    move-result-object v7

    .line 49
    invoke-virtual {v7}, Ljava/util/regex/Matcher;->find()Z

    .line 50
    .line 51
    .line 52
    move-result v8

    .line 53
    if-eqz v8, :cond_1

    .line 54
    .line 55
    invoke-virtual {v7}, Ljava/util/regex/Matcher;->start()I

    .line 56
    .line 57
    .line 58
    move-result v7

    .line 59
    invoke-virtual {v6, v2, v7}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 60
    .line 61
    .line 62
    move-result-object v7

    .line 63
    goto :goto_2

    .line 64
    :cond_1
    move-object v7, v6

    .line 65
    :cond_2
    :goto_2
    if-nez v7, :cond_3

    .line 66
    .line 67
    sget-object v4, Lgje;->a:Lxhg;

    .line 68
    .line 69
    invoke-virtual {v4}, Lxgw;->d()Lxhu;

    .line 70
    .line 71
    .line 72
    move-result-object v4

    .line 73
    check-cast v4, Lxhd;

    .line 74
    .line 75
    const/16 v5, 0x10d

    .line 76
    .line 77
    const-string v6, "DynamicArtSupplier.java"

    .line 78
    .line 79
    const-string v7, "com/google/android/apps/inputmethod/libs/expression/candidatesupplier/DynamicArtSupplier"

    .line 80
    .line 81
    const-string v8, "dedupAndLimitCandidateList"

    .line 82
    .line 83
    invoke-interface {v4, v7, v8, v5, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 84
    .line 85
    .line 86
    move-result-object v4

    .line 87
    check-cast v4, Lxhd;

    .line 88
    .line 89
    const-string v5, "the base dynamic art template should not be null"

    .line 90
    .line 91
    invoke-interface {v4, v5}, Lxhd;->t(Ljava/lang/String;)V

    .line 92
    .line 93
    .line 94
    goto :goto_3

    .line 95
    :cond_3
    invoke-interface {v0, v7}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 96
    .line 97
    .line 98
    move-result-object v6

    .line 99
    check-cast v6, Lgkc;

    .line 100
    .line 101
    if-nez v6, :cond_4

    .line 102
    .line 103
    invoke-interface {v0, v7, v4}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 104
    .line 105
    .line 106
    goto :goto_3

    .line 107
    :cond_4
    invoke-static {v5}, Lhca;->a(Landroid/net/Uri;)I

    .line 108
    .line 109
    .line 110
    move-result v5

    .line 111
    invoke-virtual {v6}, Lgkc;->h()Lozf;

    .line 112
    .line 113
    .line 114
    move-result-object v6

    .line 115
    iget-object v6, v6, Lozf;->j:Landroid/net/Uri;

    .line 116
    .line 117
    invoke-static {v6}, Lhca;->a(Landroid/net/Uri;)I

    .line 118
    .line 119
    .line 120
    move-result v6

    .line 121
    if-le v5, v6, :cond_5

    .line 122
    .line 123
    invoke-interface {v0, v7, v4}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 124
    .line 125
    .line 126
    :cond_5
    :goto_3
    add-int/lit8 v3, v3, 0x1

    .line 127
    .line 128
    goto :goto_0

    .line 129
    :cond_6
    invoke-interface {v0}, Ljava/util/Map;->values()Ljava/util/Collection;

    .line 130
    .line 131
    .line 132
    move-result-object p0

    .line 133
    invoke-static {p0}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 134
    .line 135
    .line 136
    move-result-object p0

    .line 137
    new-instance v0, Lgja;

    .line 138
    .line 139
    const/4 v1, 0x2

    .line 140
    invoke-direct {v0, v1}, Lgja;-><init>(I)V

    .line 141
    .line 142
    .line 143
    invoke-static {v0}, Lswa;->n(Ljava/util/function/Function;)Ljava/util/function/Predicate;

    .line 144
    .line 145
    .line 146
    move-result-object v0

    .line 147
    invoke-interface {p0, v0}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 148
    .line 149
    .line 150
    move-result-object p0

    .line 151
    sget-object v0, Lwwd;->a:Lj$/util/stream/Collector;

    .line 152
    .line 153
    invoke-interface {p0, v0}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 154
    .line 155
    .line 156
    move-result-object p0

    .line 157
    check-cast p0, Lwyx;

    .line 158
    .line 159
    return-object p0
.end method

.method private final h(Lwyx;)Z
    .locals 7

    .line 1
    invoke-interface {p1}, Ljava/util/List;->size()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x0

    .line 6
    move v2, v1

    .line 7
    :goto_0
    if-ge v2, v0, :cond_4

    .line 8
    .line 9
    invoke-interface {p1, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    move-result-object v3

    .line 13
    check-cast v3, Lzeg;

    .line 14
    .line 15
    iget-object v4, p0, Lgje;->d:Lhbr;

    .line 16
    .line 17
    iget v5, v3, Lzeg;->d:I

    .line 18
    .line 19
    invoke-static {v5}, Lzdq;->b(I)Lzdq;

    .line 20
    .line 21
    .line 22
    move-result-object v5

    .line 23
    if-nez v5, :cond_0

    .line 24
    .line 25
    sget-object v5, Lzdq;->a:Lzdq;

    .line 26
    .line 27
    :cond_0
    iget v6, v3, Lzeg;->c:I

    .line 28
    .line 29
    and-int/lit16 v6, v6, 0x4000

    .line 30
    .line 31
    if-eqz v6, :cond_1

    .line 32
    .line 33
    iget-object v3, v3, Lzeg;->r:Ljava/lang/String;

    .line 34
    .line 35
    goto :goto_1

    .line 36
    :cond_1
    iget-object v3, v3, Lzeg;->e:Ljava/lang/String;

    .line 37
    .line 38
    :goto_1
    invoke-virtual {v4, v5, v3}, Lhbr;->c(Lzdq;Ljava/lang/String;)Lxaf;

    .line 39
    .line 40
    .line 41
    move-result-object v3

    .line 42
    const/4 v4, 0x1

    .line 43
    if-eqz v3, :cond_2

    .line 44
    .line 45
    invoke-virtual {v3}, Lxaf;->isEmpty()Z

    .line 46
    .line 47
    .line 48
    move-result v3

    .line 49
    if-nez v3, :cond_2

    .line 50
    .line 51
    move v3, v4

    .line 52
    goto :goto_2

    .line 53
    :cond_2
    move v3, v1

    .line 54
    :goto_2
    add-int/lit8 v2, v2, 0x1

    .line 55
    .line 56
    if-eqz v3, :cond_3

    .line 57
    .line 58
    move v1, v4

    .line 59
    goto :goto_3

    .line 60
    :cond_3
    goto :goto_0

    .line 61
    :cond_4
    :goto_3
    return v1
.end method

.method private final i(Ljava/lang/String;Lwyx;Lgju;)Lwyx;
    .locals 6

    .line 1
    invoke-static {p2}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 2
    .line 3
    .line 4
    move-result-object p2

    .line 5
    new-instance v0, Lfun;

    .line 6
    .line 7
    const/4 v4, 0x2

    .line 8
    const/4 v5, 0x0

    .line 9
    move-object v1, p0

    .line 10
    move-object v2, p1

    .line 11
    move-object v3, p3

    .line 12
    invoke-direct/range {v0 .. v5}, Lfun;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 13
    .line 14
    .line 15
    invoke-interface {p2, v0}, Lj$/util/stream/Stream;->flatMap(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    new-instance p1, Lgja;

    .line 20
    .line 21
    const/4 p2, 0x3

    .line 22
    invoke-direct {p1, p2}, Lgja;-><init>(I)V

    .line 23
    .line 24
    .line 25
    invoke-static {p1}, Lswa;->n(Ljava/util/function/Function;)Ljava/util/function/Predicate;

    .line 26
    .line 27
    .line 28
    move-result-object p1

    .line 29
    invoke-interface {p0, p1}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 30
    .line 31
    .line 32
    move-result-object p0

    .line 33
    sget-object p1, Lwwd;->a:Lj$/util/stream/Collector;

    .line 34
    .line 35
    invoke-interface {p0, p1}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 36
    .line 37
    .line 38
    move-result-object p0

    .line 39
    check-cast p0, Lwyx;

    .line 40
    .line 41
    return-object p0
.end method


# virtual methods
.method public final a()Lgkh;
    .locals 0

    .line 1
    sget-object p0, Lgkh;->h:Lgkh;

    .line 2
    .line 3
    return-object p0
.end method

.method public final b(Lzeg;)Z
    .locals 0

    .line 1
    iget p0, p1, Lzeg;->d:I

    .line 2
    .line 3
    invoke-static {p0}, Lzdq;->b(I)Lzdq;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    if-nez p0, :cond_0

    .line 8
    .line 9
    sget-object p0, Lzdq;->a:Lzdq;

    .line 10
    .line 11
    :cond_0
    sget-object p1, Lzdq;->p:Lzdq;

    .line 12
    .line 13
    if-eq p0, p1, :cond_1

    .line 14
    .line 15
    sget-object p1, Lzdq;->B:Lzdq;

    .line 16
    .line 17
    if-eq p0, p1, :cond_1

    .line 18
    .line 19
    sget-object p1, Lzdq;->w:Lzdq;

    .line 20
    .line 21
    if-eq p0, p1, :cond_1

    .line 22
    .line 23
    sget-object p1, Lzdq;->D:Lzdq;

    .line 24
    .line 25
    if-eq p0, p1, :cond_1

    .line 26
    .line 27
    const/4 p0, 0x0

    .line 28
    goto :goto_0

    .line 29
    :cond_1
    const/4 p0, 0x1

    .line 30
    :goto_0
    return p0
.end method

.method public final c(Landroid/view/inputmethod/EditorInfo;)Z
    .locals 6

    .line 1
    sget-object v0, Lolu;->a:Lqpc;

    .line 2
    .line 3
    invoke-static {v0}, Lqpg;->f(Lqpc;)Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    const/4 v1, 0x1

    .line 8
    const/4 v2, 0x0

    .line 9
    if-nez v0, :cond_0

    .line 10
    .line 11
    sget-object p1, Lgje;->a:Lxhg;

    .line 12
    .line 13
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 14
    .line 15
    .line 16
    move-result-object p1

    .line 17
    check-cast p1, Lxhd;

    .line 18
    .line 19
    const/16 v0, 0x1e4

    .line 20
    .line 21
    const-string v3, "DynamicArtSupplier.java"

    .line 22
    .line 23
    const-string v4, "com/google/android/apps/inputmethod/libs/expression/candidatesupplier/DynamicArtSupplier"

    .line 24
    .line 25
    const-string v5, "isCandidateSupported"

    .line 26
    .line 27
    invoke-interface {p1, v4, v5, v0, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 28
    .line 29
    .line 30
    move-result-object p1

    .line 31
    check-cast p1, Lxhd;

    .line 32
    .line 33
    const-string v0, "The dynamic art feature module is not ready."

    .line 34
    .line 35
    invoke-interface {p1, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 36
    .line 37
    .line 38
    iget-object p0, p0, Lgje;->k:Lqhw;

    .line 39
    .line 40
    sget-object p1, Lgyq;->d:Lgyq;

    .line 41
    .line 42
    new-array v0, v1, [Ljava/lang/Object;

    .line 43
    .line 44
    sget-object v1, Lgyc;->b:Lgyc;

    .line 45
    .line 46
    aput-object v1, v0, v2

    .line 47
    .line 48
    invoke-interface {p0, p1, v0}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 49
    .line 50
    .line 51
    goto :goto_0

    .line 52
    :cond_0
    iget-object v0, p0, Lgje;->k:Lqhw;

    .line 53
    .line 54
    sget-object v3, Lgyq;->d:Lgyq;

    .line 55
    .line 56
    new-array v4, v1, [Ljava/lang/Object;

    .line 57
    .line 58
    sget-object v5, Lgyc;->a:Lgyc;

    .line 59
    .line 60
    aput-object v5, v4, v2

    .line 61
    .line 62
    invoke-interface {v0, v3, v4}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 63
    .line 64
    .line 65
    iget-object v4, p0, Lgje;->g:Lactd;

    .line 66
    .line 67
    check-cast v4, Lgjj;

    .line 68
    .line 69
    invoke-virtual {v4}, Lgjj;->a()Ljava/lang/Boolean;

    .line 70
    .line 71
    .line 72
    move-result-object v4

    .line 73
    invoke-virtual {v4}, Ljava/lang/Boolean;->booleanValue()Z

    .line 74
    .line 75
    .line 76
    move-result v4

    .line 77
    if-nez v4, :cond_1

    .line 78
    .line 79
    new-array p0, v1, [Ljava/lang/Object;

    .line 80
    .line 81
    sget-object p1, Lgyc;->e:Lgyc;

    .line 82
    .line 83
    aput-object p1, p0, v2

    .line 84
    .line 85
    invoke-interface {v0, v3, p0}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 86
    .line 87
    .line 88
    goto :goto_0

    .line 89
    :cond_1
    sget-object v4, Lhcd;->c:Lomh;

    .line 90
    .line 91
    invoke-interface {v4}, Lomh;->g()Ljava/lang/Object;

    .line 92
    .line 93
    .line 94
    move-result-object v4

    .line 95
    check-cast v4, Ljava/lang/Boolean;

    .line 96
    .line 97
    invoke-virtual {v4}, Ljava/lang/Boolean;->booleanValue()Z

    .line 98
    .line 99
    .line 100
    move-result v4

    .line 101
    if-nez v4, :cond_2

    .line 102
    .line 103
    iget-object p0, p0, Lgje;->d:Lhbr;

    .line 104
    .line 105
    invoke-virtual {p0}, Lhbr;->a()Lwrk;

    .line 106
    .line 107
    .line 108
    move-result-object p0

    .line 109
    invoke-virtual {p0}, Lwrk;->f()Z

    .line 110
    .line 111
    .line 112
    move-result p0

    .line 113
    if-nez p0, :cond_2

    .line 114
    .line 115
    new-array p0, v1, [Ljava/lang/Object;

    .line 116
    .line 117
    sget-object p1, Lgyc;->d:Lgyc;

    .line 118
    .line 119
    aput-object p1, p0, v2

    .line 120
    .line 121
    invoke-interface {v0, v3, p0}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 122
    .line 123
    .line 124
    goto :goto_0

    .line 125
    :cond_2
    invoke-static {p1}, Lodi;->o(Landroid/view/inputmethod/EditorInfo;)Ljava/util/List;

    .line 126
    .line 127
    .line 128
    move-result-object p0

    .line 129
    const-string p1, "image/png"

    .line 130
    .line 131
    invoke-static {p1, p0}, Lsld;->f(Ljava/lang/String;Ljava/lang/Iterable;)Z

    .line 132
    .line 133
    .line 134
    move-result p0

    .line 135
    if-nez p0, :cond_3

    .line 136
    .line 137
    new-array p0, v1, [Ljava/lang/Object;

    .line 138
    .line 139
    sget-object p1, Lgyc;->f:Lgyc;

    .line 140
    .line 141
    aput-object p1, p0, v2

    .line 142
    .line 143
    invoke-interface {v0, v3, p0}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 144
    .line 145
    .line 146
    :goto_0
    move v1, v2

    .line 147
    goto :goto_1

    .line 148
    :cond_3
    new-array p0, v1, [Ljava/lang/Object;

    .line 149
    .line 150
    sget-object p1, Lgyc;->g:Lgyc;

    .line 151
    .line 152
    aput-object p1, p0, v2

    .line 153
    .line 154
    invoke-interface {v0, v3, p0}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 155
    .line 156
    .line 157
    :goto_1
    return v1
.end method

.method public final d(Ljava/util/List;Lwyx;Lgju;)Lwyx;
    .locals 10

    .line 1
    sget-object p1, Lzdq;->w:Lzdq;

    .line 2
    .line 3
    invoke-static {p2, p1}, Lgje;->f(Lwyx;Lzdq;)Lwrk;

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    invoke-virtual {p1}, Lwrk;->f()Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    if-nez v0, :cond_0

    .line 12
    .line 13
    sget-object p0, Lxed;->a:Lwyx;

    .line 14
    .line 15
    return-object p0

    .line 16
    :cond_0
    invoke-virtual {p1}, Lwrk;->b()Ljava/lang/Object;

    .line 17
    .line 18
    .line 19
    move-result-object v0

    .line 20
    sget-object v1, Lgjf;->C:Lomh;

    .line 21
    .line 22
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 23
    .line 24
    .line 25
    move-result-object v1

    .line 26
    check-cast v1, Ljava/lang/Boolean;

    .line 27
    .line 28
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 29
    .line 30
    .line 31
    move-result v1

    .line 32
    if-eqz v1, :cond_1

    .line 33
    .line 34
    move-object v1, v0

    .line 35
    check-cast v1, Lzeg;

    .line 36
    .line 37
    iget-object v2, v1, Lzeg;->g:Ljava/lang/String;

    .line 38
    .line 39
    invoke-virtual {v2}, Ljava/lang/String;->isEmpty()Z

    .line 40
    .line 41
    .line 42
    move-result v2

    .line 43
    if-nez v2, :cond_1

    .line 44
    .line 45
    iget-object v0, v1, Lzeg;->g:Ljava/lang/String;

    .line 46
    .line 47
    goto :goto_0

    .line 48
    :cond_1
    check-cast v0, Lzeg;

    .line 49
    .line 50
    iget v1, v0, Lzeg;->c:I

    .line 51
    .line 52
    and-int/lit16 v1, v1, 0x4000

    .line 53
    .line 54
    if-eqz v1, :cond_2

    .line 55
    .line 56
    iget-object v0, v0, Lzeg;->r:Ljava/lang/String;

    .line 57
    .line 58
    goto :goto_0

    .line 59
    :cond_2
    iget-object v0, v0, Lzeg;->e:Ljava/lang/String;

    .line 60
    .line 61
    :goto_0
    sget-object v1, Lzdq;->D:Lzdq;

    .line 62
    .line 63
    invoke-static {p2, v1}, Lgje;->f(Lwyx;Lzdq;)Lwrk;

    .line 64
    .line 65
    .line 66
    move-result-object v1

    .line 67
    invoke-virtual {v1}, Lwrk;->f()Z

    .line 68
    .line 69
    .line 70
    move-result v2

    .line 71
    if-eqz v2, :cond_4

    .line 72
    .line 73
    invoke-virtual {v1}, Lwrk;->b()Ljava/lang/Object;

    .line 74
    .line 75
    .line 76
    move-result-object v2

    .line 77
    check-cast v2, Lzeg;

    .line 78
    .line 79
    iget v2, v2, Lzeg;->c:I

    .line 80
    .line 81
    and-int/lit16 v2, v2, 0x4000

    .line 82
    .line 83
    if-eqz v2, :cond_3

    .line 84
    .line 85
    invoke-virtual {v1}, Lwrk;->b()Ljava/lang/Object;

    .line 86
    .line 87
    .line 88
    move-result-object v1

    .line 89
    check-cast v1, Lzeg;

    .line 90
    .line 91
    iget-object v1, v1, Lzeg;->r:Ljava/lang/String;

    .line 92
    .line 93
    goto :goto_1

    .line 94
    :cond_3
    invoke-virtual {v1}, Lwrk;->b()Ljava/lang/Object;

    .line 95
    .line 96
    .line 97
    move-result-object v1

    .line 98
    check-cast v1, Lzeg;

    .line 99
    .line 100
    iget-object v1, v1, Lzeg;->e:Ljava/lang/String;

    .line 101
    .line 102
    goto :goto_1

    .line 103
    :cond_4
    const/4 v1, 0x0

    .line 104
    :goto_1
    iget-object v2, p0, Lgje;->h:Ljava/lang/String;

    .line 105
    .line 106
    invoke-static {v0, v2}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 107
    .line 108
    .line 109
    move-result v2

    .line 110
    if-eqz v2, :cond_5

    .line 111
    .line 112
    iget-object v2, p0, Lgje;->i:Ljava/lang/String;

    .line 113
    .line 114
    invoke-static {v1, v2}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 115
    .line 116
    .line 117
    move-result v2

    .line 118
    if-nez v2, :cond_10

    .line 119
    .line 120
    :cond_5
    sget-object v2, Lhcd;->c:Lomh;

    .line 121
    .line 122
    invoke-interface {v2}, Lomh;->g()Ljava/lang/Object;

    .line 123
    .line 124
    .line 125
    move-result-object v2

    .line 126
    check-cast v2, Ljava/lang/Boolean;

    .line 127
    .line 128
    invoke-virtual {v2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 129
    .line 130
    .line 131
    move-result v2

    .line 132
    const/4 v3, 0x0

    .line 133
    if-eqz v2, :cond_6

    .line 134
    .line 135
    sget-object v2, Lhbr;->b:Lhbr;

    .line 136
    .line 137
    invoke-virtual {v2}, Lhbr;->a()Lwrk;

    .line 138
    .line 139
    .line 140
    move-result-object v2

    .line 141
    invoke-virtual {v2}, Lwrk;->f()Z

    .line 142
    .line 143
    .line 144
    move-result v2

    .line 145
    if-nez v2, :cond_6

    .line 146
    .line 147
    iget-object v2, p0, Lgje;->b:Landroid/content/Context;

    .line 148
    .line 149
    invoke-static {v2}, Lhcc;->b(Landroid/content/Context;)Lhcc;

    .line 150
    .line 151
    .line 152
    move-result-object v2

    .line 153
    invoke-virtual {v2, v3}, Lhcc;->c(Z)V

    .line 154
    .line 155
    .line 156
    :cond_6
    iput-object v0, p0, Lgje;->h:Ljava/lang/String;

    .line 157
    .line 158
    iput-object v1, p0, Lgje;->i:Ljava/lang/String;

    .line 159
    .line 160
    sget-object v1, Lgjf;->v:Lona;

    .line 161
    .line 162
    invoke-virtual {v1}, Lona;->l()Laayi;

    .line 163
    .line 164
    .line 165
    move-result-object v1

    .line 166
    check-cast v1, Lgkg;

    .line 167
    .line 168
    iget-object v1, v1, Lgkg;->b:Laaxu;

    .line 169
    .line 170
    invoke-static {v1}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 171
    .line 172
    .line 173
    move-result-object v1

    .line 174
    new-instance v2, Lequ;

    .line 175
    .line 176
    const/16 v4, 0xd

    .line 177
    .line 178
    invoke-direct {v2, v4}, Lequ;-><init>(I)V

    .line 179
    .line 180
    .line 181
    invoke-interface {v1, v2}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 182
    .line 183
    .line 184
    move-result-object v1

    .line 185
    invoke-interface {v1}, Lj$/util/stream/Stream;->findFirst()Lj$/util/Optional;

    .line 186
    .line 187
    .line 188
    move-result-object v1

    .line 189
    invoke-virtual {v1}, Lj$/util/Optional;->isPresent()Z

    .line 190
    .line 191
    .line 192
    move-result v2

    .line 193
    const/4 v4, 0x1

    .line 194
    if-ne v4, v2, :cond_7

    .line 195
    .line 196
    invoke-virtual {v1}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 197
    .line 198
    .line 199
    move-result-object v1

    .line 200
    check-cast v1, Lgki;

    .line 201
    .line 202
    iget v1, v1, Lgki;->e:I

    .line 203
    .line 204
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 205
    .line 206
    .line 207
    move-result-object v1

    .line 208
    invoke-static {v1}, Lj$/util/Optional;->ofNullable(Ljava/lang/Object;)Lj$/util/Optional;

    .line 209
    .line 210
    .line 211
    move-result-object v1

    .line 212
    :cond_7
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 213
    .line 214
    .line 215
    move-result-object v2

    .line 216
    invoke-virtual {v1, v2}, Lj$/util/Optional;->orElse(Ljava/lang/Object;)Ljava/lang/Object;

    .line 217
    .line 218
    .line 219
    move-result-object v1

    .line 220
    check-cast v1, Ljava/lang/Integer;

    .line 221
    .line 222
    invoke-virtual {v1}, Ljava/lang/Integer;->intValue()I

    .line 223
    .line 224
    .line 225
    move-result v1

    .line 226
    invoke-static {p2}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 227
    .line 228
    .line 229
    move-result-object v2

    .line 230
    new-instance v5, Lequ;

    .line 231
    .line 232
    const/16 v6, 0xe

    .line 233
    .line 234
    invoke-direct {v5, v6}, Lequ;-><init>(I)V

    .line 235
    .line 236
    .line 237
    invoke-interface {v2, v5}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 238
    .line 239
    .line 240
    move-result-object v2

    .line 241
    sget-object v5, Lwwd;->a:Lj$/util/stream/Collector;

    .line 242
    .line 243
    invoke-interface {v2, v5}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 244
    .line 245
    .line 246
    move-result-object v2

    .line 247
    check-cast v2, Lwyx;

    .line 248
    .line 249
    invoke-direct {p0, v0, v2, p3}, Lgje;->i(Ljava/lang/String;Lwyx;Lgju;)Lwyx;

    .line 250
    .line 251
    .line 252
    move-result-object v2

    .line 253
    invoke-virtual {v2}, Lwyx;->size()I

    .line 254
    .line 255
    .line 256
    move-result v6

    .line 257
    if-lt v6, v1, :cond_8

    .line 258
    .line 259
    invoke-static {v2}, Lgje;->g(Lwyx;)Lwyx;

    .line 260
    .line 261
    .line 262
    move-result-object p1

    .line 263
    iput-object p1, p0, Lgje;->j:Lwyx;

    .line 264
    .line 265
    goto :goto_2

    .line 266
    :cond_8
    new-instance v6, Lwys;

    .line 267
    .line 268
    const/4 v7, 0x4

    .line 269
    invoke-direct {v6, v7}, Lwym;-><init>(I)V

    .line 270
    .line 271
    .line 272
    invoke-virtual {v6, v2}, Lwys;->j(Ljava/lang/Iterable;)V

    .line 273
    .line 274
    .line 275
    invoke-static {p2}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 276
    .line 277
    .line 278
    move-result-object v2

    .line 279
    new-instance v8, Lequ;

    .line 280
    .line 281
    const/16 v9, 0xf

    .line 282
    .line 283
    invoke-direct {v8, v9}, Lequ;-><init>(I)V

    .line 284
    .line 285
    .line 286
    invoke-interface {v2, v8}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 287
    .line 288
    .line 289
    move-result-object v2

    .line 290
    invoke-interface {v2, v5}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 291
    .line 292
    .line 293
    move-result-object v2

    .line 294
    check-cast v2, Lwyx;

    .line 295
    .line 296
    invoke-direct {p0, v0, v2, p3}, Lgje;->i(Ljava/lang/String;Lwyx;Lgju;)Lwyx;

    .line 297
    .line 298
    .line 299
    move-result-object v8

    .line 300
    invoke-virtual {v6, v8}, Lwys;->j(Ljava/lang/Iterable;)V

    .line 301
    .line 302
    .line 303
    invoke-virtual {v6}, Lwys;->g()Lwyx;

    .line 304
    .line 305
    .line 306
    move-result-object v8

    .line 307
    move-object v9, v8

    .line 308
    check-cast v9, Lxed;

    .line 309
    .line 310
    iget v9, v9, Lxed;->d:I

    .line 311
    .line 312
    if-lt v9, v1, :cond_9

    .line 313
    .line 314
    invoke-static {v8}, Lgje;->g(Lwyx;)Lwyx;

    .line 315
    .line 316
    .line 317
    move-result-object p1

    .line 318
    iput-object p1, p0, Lgje;->j:Lwyx;

    .line 319
    .line 320
    goto :goto_2

    .line 321
    :cond_9
    invoke-static {p2}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 322
    .line 323
    .line 324
    move-result-object p2

    .line 325
    new-instance v1, Lequ;

    .line 326
    .line 327
    const/16 v8, 0x10

    .line 328
    .line 329
    invoke-direct {v1, v8}, Lequ;-><init>(I)V

    .line 330
    .line 331
    .line 332
    invoke-interface {p2, v1}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 333
    .line 334
    .line 335
    move-result-object p2

    .line 336
    invoke-interface {p2, v5}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 337
    .line 338
    .line 339
    move-result-object p2

    .line 340
    check-cast p2, Lwyx;

    .line 341
    .line 342
    invoke-direct {p0, v0, p2, p3}, Lgje;->i(Ljava/lang/String;Lwyx;Lgju;)Lwyx;

    .line 343
    .line 344
    .line 345
    move-result-object v1

    .line 346
    invoke-virtual {v6, v1}, Lwys;->j(Ljava/lang/Iterable;)V

    .line 347
    .line 348
    .line 349
    invoke-virtual {v6}, Lwys;->g()Lwyx;

    .line 350
    .line 351
    .line 352
    move-result-object v1

    .line 353
    invoke-virtual {v1}, Lwyx;->isEmpty()Z

    .line 354
    .line 355
    .line 356
    move-result v5

    .line 357
    if-nez v5, :cond_a

    .line 358
    .line 359
    invoke-static {v1}, Lgje;->g(Lwyx;)Lwyx;

    .line 360
    .line 361
    .line 362
    move-result-object p1

    .line 363
    iput-object p1, p0, Lgje;->j:Lwyx;

    .line 364
    .line 365
    :goto_2
    move-object p0, p1

    .line 366
    return-object p0

    .line 367
    :cond_a
    invoke-virtual {p1}, Lwrk;->b()Ljava/lang/Object;

    .line 368
    .line 369
    .line 370
    move-result-object p1

    .line 371
    iget-object v1, p0, Lgje;->d:Lhbr;

    .line 372
    .line 373
    iget-object v5, p0, Lgje;->e:Ljava/util/Random;

    .line 374
    .line 375
    iget-object v6, v1, Lhbr;->c:Ljava/util/concurrent/atomic/AtomicReference;

    .line 376
    .line 377
    invoke-virtual {v6}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 378
    .line 379
    .line 380
    move-result-object v6

    .line 381
    check-cast v6, Lhbx;

    .line 382
    .line 383
    if-nez v6, :cond_b

    .line 384
    .line 385
    sget-object v0, Lhbr;->a:Lxhg;

    .line 386
    .line 387
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 388
    .line 389
    .line 390
    move-result-object v0

    .line 391
    check-cast v0, Lxhd;

    .line 392
    .line 393
    const/16 v1, 0x97

    .line 394
    .line 395
    const-string v5, "DynamicArtAnimationCache.java"

    .line 396
    .line 397
    const-string v6, "com/google/android/apps/inputmethod/libs/expression/tenoranimation/DynamicArtAnimationCache"

    .line 398
    .line 399
    const-string v9, "getDynamicArtParamsFromGenericTemplates"

    .line 400
    .line 401
    invoke-interface {v0, v6, v9, v1, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 402
    .line 403
    .line 404
    move-result-object v0

    .line 405
    check-cast v0, Lxhd;

    .line 406
    .line 407
    const-string v1, "Dynamic art information is null"

    .line 408
    .line 409
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 410
    .line 411
    .line 412
    sget-object v0, Lxed;->a:Lwyx;

    .line 413
    .line 414
    goto :goto_3

    .line 415
    :cond_b
    iget-object v6, v6, Lhbx;->d:Lxaf;

    .line 416
    .line 417
    invoke-virtual {v1, v0, v6, v5}, Lhbr;->b(Ljava/lang/String;Lxaf;Ljava/util/Random;)Lwyx;

    .line 418
    .line 419
    .line 420
    move-result-object v0

    .line 421
    :goto_3
    invoke-virtual {p3}, Lgju;->b()I

    .line 422
    .line 423
    .line 424
    move-result p3

    .line 425
    check-cast p1, Lzeg;

    .line 426
    .line 427
    invoke-virtual {p0, p1, v0, p3}, Lgje;->e(Lzeg;Lwyx;I)Lwyx;

    .line 428
    .line 429
    .line 430
    move-result-object p1

    .line 431
    invoke-virtual {p1}, Lwyx;->size()I

    .line 432
    .line 433
    .line 434
    move-result p3

    .line 435
    invoke-static {p3, v4}, Ljava/lang/Math;->min(II)I

    .line 436
    .line 437
    .line 438
    move-result p3

    .line 439
    invoke-virtual {p1, v3, p3}, Lwyx;->c(II)Lwyx;

    .line 440
    .line 441
    .line 442
    move-result-object p1

    .line 443
    invoke-static {p1}, Lgje;->g(Lwyx;)Lwyx;

    .line 444
    .line 445
    .line 446
    move-result-object p1

    .line 447
    iput-object p1, p0, Lgje;->j:Lwyx;

    .line 448
    .line 449
    invoke-virtual {p1}, Lwyx;->isEmpty()Z

    .line 450
    .line 451
    .line 452
    move-result p1

    .line 453
    if-eqz p1, :cond_10

    .line 454
    .line 455
    invoke-virtual {p2}, Lwyx;->isEmpty()Z

    .line 456
    .line 457
    .line 458
    move-result p1

    .line 459
    invoke-virtual {v2}, Lwyx;->isEmpty()Z

    .line 460
    .line 461
    .line 462
    move-result p3

    .line 463
    invoke-direct {p0, p2}, Lgje;->h(Lwyx;)Z

    .line 464
    .line 465
    .line 466
    move-result p2

    .line 467
    invoke-direct {p0, v2}, Lgje;->h(Lwyx;)Z

    .line 468
    .line 469
    .line 470
    move-result v0

    .line 471
    if-eqz p1, :cond_c

    .line 472
    .line 473
    move v7, v4

    .line 474
    goto :goto_4

    .line 475
    :cond_c
    if-nez p2, :cond_d

    .line 476
    .line 477
    const/4 v7, 0x2

    .line 478
    :cond_d
    :goto_4
    if-eqz p3, :cond_e

    .line 479
    .line 480
    const/16 v8, 0x8

    .line 481
    .line 482
    goto :goto_5

    .line 483
    :cond_e
    if-eqz v0, :cond_f

    .line 484
    .line 485
    const/16 v8, 0x20

    .line 486
    .line 487
    :cond_f
    :goto_5
    or-int/2addr v7, v8

    .line 488
    iget-object p1, p0, Lgje;->k:Lqhw;

    .line 489
    .line 490
    sget-object p2, Lgyn;->X:Lgyn;

    .line 491
    .line 492
    invoke-static {v7}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 493
    .line 494
    .line 495
    move-result-object p3

    .line 496
    new-array v0, v4, [Ljava/lang/Object;

    .line 497
    .line 498
    aput-object p3, v0, v3

    .line 499
    .line 500
    invoke-interface {p1, p2, v0}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 501
    .line 502
    .line 503
    :cond_10
    iget-object p0, p0, Lgje;->j:Lwyx;

    .line 504
    .line 505
    return-object p0
.end method

.method public final e(Lzeg;Lwyx;I)Lwyx;
    .locals 2

    .line 1
    invoke-static {p2}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 2
    .line 3
    .line 4
    move-result-object p2

    .line 5
    new-instance v0, Lgjd;

    .line 6
    .line 7
    const/4 v1, 0x0

    .line 8
    invoke-direct {v0, p0, p1, p3, v1}, Lgjd;-><init>(Lgje;Lzeg;II)V

    .line 9
    .line 10
    .line 11
    invoke-interface {p2, v0}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    sget-object p1, Lwwd;->a:Lj$/util/stream/Collector;

    .line 16
    .line 17
    invoke-interface {p0, p1}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    check-cast p0, Lwyx;

    .line 22
    .line 23
    return-object p0
.end method
