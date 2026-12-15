.class public final Lgaf;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lxhg;

.field public static final b:Luiu;


# instance fields
.field public final c:Lfzt;

.field public final d:Lqbo;

.field public final e:Lyce;

.field public final f:Lqzm;

.field public final g:Ljava/lang/String;

.field public final h:Ljava/lang/String;

.field public i:Luhw;

.field public j:I

.field public final k:Ljava/util/Set;

.field public final l:Lqhw;

.field public m:I

.field public n:Lybv;

.field public final o:Lybv;

.field private p:Lybv;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/dataservice/superpacks/mdd/MddSuperpacks"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lgaf;->a:Lxhg;

    .line 8
    .line 9
    sget-object v0, Lxed;->a:Lwyx;

    .line 10
    .line 11
    const/4 v1, 0x0

    .line 12
    const/4 v2, 0x0

    .line 13
    invoke-static {v0, v0, v1, v1, v2}, Luiu;->h(Ljava/util/Collection;Ljava/util/Collection;[B[BZ)Luiu;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    sput-object v0, Lgaf;->b:Luiu;

    .line 18
    .line 19
    return-void
.end method

.method public constructor <init>(Lqhw;Lfzt;Lqbo;Lyce;Lqzm;Lfzq;)V
    .locals 8

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x1

    .line 5
    iput v0, p0, Lgaf;->m:I

    .line 6
    .line 7
    const/4 v1, -0x1

    .line 8
    iput v1, p0, Lgaf;->j:I

    .line 9
    .line 10
    invoke-static {}, Lj$/util/concurrent/ConcurrentHashMap;->newKeySet()Lj$/util/concurrent/ConcurrentHashMap$KeySetView;

    .line 11
    .line 12
    .line 13
    move-result-object v1

    .line 14
    iput-object v1, p0, Lgaf;->k:Ljava/util/Set;

    .line 15
    .line 16
    iput-object p1, p0, Lgaf;->l:Lqhw;

    .line 17
    .line 18
    iput-object p2, p0, Lgaf;->c:Lfzt;

    .line 19
    .line 20
    iput-object p3, p0, Lgaf;->d:Lqbo;

    .line 21
    .line 22
    iput-object p4, p0, Lgaf;->e:Lyce;

    .line 23
    .line 24
    iput-object p5, p0, Lgaf;->f:Lqzm;

    .line 25
    .line 26
    iget-object p1, p2, Lfzt;->a:Ljava/lang/String;

    .line 27
    .line 28
    invoke-static {p1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 29
    .line 30
    .line 31
    move-result-object v1

    .line 32
    const-string v2, "__SP_MANIFEST_"

    .line 33
    .line 34
    invoke-virtual {v2, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 35
    .line 36
    .line 37
    move-result-object v1

    .line 38
    iput-object v1, p0, Lgaf;->g:Ljava/lang/String;

    .line 39
    .line 40
    invoke-static {p1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 41
    .line 42
    .line 43
    move-result-object p1

    .line 44
    const-string v1, "__SP_"

    .line 45
    .line 46
    invoke-virtual {v1, p1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 47
    .line 48
    .line 49
    move-result-object p1

    .line 50
    iput-object p1, p0, Lgaf;->h:Ljava/lang/String;

    .line 51
    .line 52
    iget-object p1, p2, Lfzt;->a:Ljava/lang/String;

    .line 53
    .line 54
    const/4 v1, 0x0

    .line 55
    invoke-virtual {p5, p1, v1, v1}, Lqzm;->am(Ljava/lang/String;ZZ)Z

    .line 56
    .line 57
    .line 58
    move-result p1

    .line 59
    if-eqz p1, :cond_0

    .line 60
    .line 61
    sget-object p1, Lybx;->a:Lycb;

    .line 62
    .line 63
    invoke-static {p1}, Lybv;->v(Lycb;)Lybv;

    .line 64
    .line 65
    .line 66
    move-result-object p1

    .line 67
    move-object v2, p0

    .line 68
    move-object v6, p4

    .line 69
    goto :goto_0

    .line 70
    :cond_0
    invoke-virtual {p6, p2}, Lfzq;->n(Lfzt;)V

    .line 71
    .line 72
    .line 73
    iget-object p1, p2, Lfzt;->a:Ljava/lang/String;

    .line 74
    .line 75
    invoke-virtual {p6, p1}, Lfzq;->g(Ljava/lang/String;)Lycb;

    .line 76
    .line 77
    .line 78
    move-result-object p1

    .line 79
    invoke-static {p1}, Lybv;->v(Lycb;)Lybv;

    .line 80
    .line 81
    .line 82
    move-result-object p1

    .line 83
    new-instance v1, Lhzd;

    .line 84
    .line 85
    const/4 v7, 0x1

    .line 86
    move-object v2, p0

    .line 87
    move-object v4, p2

    .line 88
    move-object v5, p3

    .line 89
    move-object v6, p4

    .line 90
    move-object v3, p6

    .line 91
    invoke-direct/range {v1 .. v7}, Lhzd;-><init>(Lgaf;Lfzq;Lfzt;Lqbo;Lyce;I)V

    .line 92
    .line 93
    .line 94
    invoke-virtual {p1, v1, v6}, Lybv;->x(Lyah;Ljava/util/concurrent/Executor;)Lybv;

    .line 95
    .line 96
    .line 97
    move-result-object p1

    .line 98
    :goto_0
    invoke-static {p1}, Lxku;->aj(Lycb;)Lycb;

    .line 99
    .line 100
    .line 101
    move-result-object p0

    .line 102
    invoke-static {p0}, Lybv;->v(Lycb;)Lybv;

    .line 103
    .line 104
    .line 105
    move-result-object p0

    .line 106
    iput-object p0, v2, Lgaf;->o:Lybv;

    .line 107
    .line 108
    new-instance p1, Lork;

    .line 109
    .line 110
    invoke-direct {p1, v2, p5, v0}, Lork;-><init>(Lgaf;Lqzm;I)V

    .line 111
    .line 112
    .line 113
    invoke-static {p0, p1, v6}, Lxku;->au(Lycb;Lybn;Ljava/util/concurrent/Executor;)V

    .line 114
    .line 115
    .line 116
    return-void
.end method

.method public static a(Ljava/io/File;)J
    .locals 5

    .line 1
    invoke-virtual {p0}, Ljava/io/File;->exists()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const-wide/16 v1, 0x0

    .line 6
    .line 7
    if-eqz v0, :cond_1

    .line 8
    .line 9
    invoke-virtual {p0}, Ljava/io/File;->isDirectory()Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    if-nez v0, :cond_0

    .line 14
    .line 15
    invoke-virtual {p0}, Ljava/io/File;->length()J

    .line 16
    .line 17
    .line 18
    move-result-wide v1

    .line 19
    goto :goto_1

    .line 20
    :cond_0
    invoke-virtual {p0}, Ljava/io/File;->listFiles()[Ljava/io/File;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    if-eqz p0, :cond_1

    .line 25
    .line 26
    const/4 v0, 0x0

    .line 27
    :goto_0
    array-length v3, p0

    .line 28
    if-ge v0, v3, :cond_1

    .line 29
    .line 30
    aget-object v3, p0, v0

    .line 31
    .line 32
    invoke-static {v3}, Lgaf;->a(Ljava/io/File;)J

    .line 33
    .line 34
    .line 35
    move-result-wide v3

    .line 36
    add-long/2addr v1, v3

    .line 37
    add-int/lit8 v0, v0, 0x1

    .line 38
    .line 39
    goto :goto_0

    .line 40
    :cond_1
    :goto_1
    return-wide v1
.end method

.method public static d(Ljava/util/Collection;Ljava/util/Collection;Lxaf;Lxaf;[BZ)Luiu;
    .locals 9

    .line 1
    new-instance v0, Lagm;

    .line 2
    .line 3
    const/16 v1, 0x12

    .line 4
    .line 5
    invoke-direct {v0, v1}, Lagm;-><init>(I)V

    .line 6
    .line 7
    .line 8
    invoke-static {v0, p0}, Lwyx;->D(Ljava/util/Comparator;Ljava/lang/Iterable;)Lwyx;

    .line 9
    .line 10
    .line 11
    move-result-object v2

    .line 12
    invoke-static {v0, p1}, Lwyx;->D(Ljava/util/Comparator;Ljava/lang/Iterable;)Lwyx;

    .line 13
    .line 14
    .line 15
    move-result-object v3

    .line 16
    new-instance p0, Lwys;

    .line 17
    .line 18
    const/4 p1, 0x4

    .line 19
    invoke-direct {p0, p1}, Lwym;-><init>(I)V

    .line 20
    .line 21
    .line 22
    move-object v0, v3

    .line 23
    check-cast v0, Lxed;

    .line 24
    .line 25
    iget v0, v0, Lxed;->d:I

    .line 26
    .line 27
    const/4 v1, 0x0

    .line 28
    move v4, v1

    .line 29
    :goto_0
    if-ge v4, v0, :cond_1

    .line 30
    .line 31
    invoke-interface {v3, v4}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 32
    .line 33
    .line 34
    move-result-object v5

    .line 35
    check-cast v5, Lulo;

    .line 36
    .line 37
    invoke-static {v5}, Lgqi;->ab(Lulo;)Lfzx;

    .line 38
    .line 39
    .line 40
    move-result-object v6

    .line 41
    invoke-virtual {p2, v6}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 42
    .line 43
    .line 44
    move-result v6

    .line 45
    if-nez v6, :cond_0

    .line 46
    .line 47
    invoke-virtual {p0, v5}, Lwys;->h(Ljava/lang/Object;)V

    .line 48
    .line 49
    .line 50
    :cond_0
    add-int/lit8 v4, v4, 0x1

    .line 51
    .line 52
    goto :goto_0

    .line 53
    :cond_1
    new-instance p2, Lwys;

    .line 54
    .line 55
    invoke-direct {p2, p1}, Lwym;-><init>(I)V

    .line 56
    .line 57
    .line 58
    move-object p1, v2

    .line 59
    check-cast p1, Lxed;

    .line 60
    .line 61
    iget p1, p1, Lxed;->d:I

    .line 62
    .line 63
    move v0, v1

    .line 64
    :goto_1
    if-ge v0, p1, :cond_3

    .line 65
    .line 66
    invoke-interface {v2, v0}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 67
    .line 68
    .line 69
    move-result-object v4

    .line 70
    check-cast v4, Lulo;

    .line 71
    .line 72
    invoke-static {v4}, Lgqi;->ab(Lulo;)Lfzx;

    .line 73
    .line 74
    .line 75
    move-result-object v5

    .line 76
    invoke-virtual {p3, v5}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 77
    .line 78
    .line 79
    move-result v5

    .line 80
    if-nez v5, :cond_2

    .line 81
    .line 82
    invoke-virtual {p2, v4}, Lwys;->h(Ljava/lang/Object;)V

    .line 83
    .line 84
    .line 85
    :cond_2
    add-int/lit8 v0, v0, 0x1

    .line 86
    .line 87
    goto :goto_1

    .line 88
    :cond_3
    invoke-virtual {p0}, Lwys;->g()Lwyx;

    .line 89
    .line 90
    .line 91
    move-result-object v4

    .line 92
    invoke-virtual {p2}, Lwys;->g()Lwyx;

    .line 93
    .line 94
    .line 95
    move-result-object v5

    .line 96
    invoke-virtual {v4}, Lwyx;->isEmpty()Z

    .line 97
    .line 98
    .line 99
    move-result p0

    .line 100
    const/4 p1, 0x1

    .line 101
    if-eqz p0, :cond_4

    .line 102
    .line 103
    invoke-virtual {v5}, Lwyx;->isEmpty()Z

    .line 104
    .line 105
    .line 106
    move-result p0

    .line 107
    if-eqz p0, :cond_4

    .line 108
    .line 109
    move v6, v1

    .line 110
    goto :goto_2

    .line 111
    :cond_4
    move v6, p1

    .line 112
    :goto_2
    new-instance v1, Lugr;

    .line 113
    .line 114
    move-object v8, p4

    .line 115
    move v7, p5

    .line 116
    invoke-direct/range {v1 .. v8}, Lugr;-><init>(Lwyx;Lwyx;Lwyx;Lwyx;ZZ[B)V

    .line 117
    .line 118
    .line 119
    return-object v1
.end method

.method public static m(Ljava/io/File;)Ljava/io/File;
    .locals 7

    .line 1
    if-eqz p0, :cond_2

    .line 2
    .line 3
    invoke-virtual {p0}, Ljava/io/File;->isDirectory()Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-eqz v0, :cond_2

    .line 8
    .line 9
    invoke-virtual {p0}, Ljava/io/File;->listFiles()[Ljava/io/File;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    const/4 v1, 0x0

    .line 14
    if-eqz v0, :cond_0

    .line 15
    .line 16
    array-length v2, v0

    .line 17
    const/4 v3, 0x1

    .line 18
    if-ne v2, v3, :cond_0

    .line 19
    .line 20
    aget-object p0, v0, v1

    .line 21
    .line 22
    goto :goto_0

    .line 23
    :cond_0
    sget-object v2, Lgaf;->a:Lxhg;

    .line 24
    .line 25
    invoke-virtual {v2}, Lxgw;->c()Lxhu;

    .line 26
    .line 27
    .line 28
    move-result-object v2

    .line 29
    check-cast v2, Lxhd;

    .line 30
    .line 31
    const/16 v3, 0x288

    .line 32
    .line 33
    const-string v4, "MddSuperpacks.java"

    .line 34
    .line 35
    const-string v5, "com/google/android/apps/inputmethod/libs/dataservice/superpacks/mdd/MddSuperpacks"

    .line 36
    .line 37
    const-string v6, "resolveManifestFile"

    .line 38
    .line 39
    invoke-interface {v2, v5, v6, v3, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 40
    .line 41
    .line 42
    move-result-object v2

    .line 43
    check-cast v2, Lxhd;

    .line 44
    .line 45
    if-eqz v0, :cond_1

    .line 46
    .line 47
    array-length v1, v0

    .line 48
    :cond_1
    const-string v0, "expected 1 file in compressed manifest directory %s, found %d"

    .line 49
    .line 50
    invoke-interface {v2, v0, p0, v1}, Lxhd;->G(Ljava/lang/String;Ljava/lang/Object;I)V

    .line 51
    .line 52
    .line 53
    const/4 p0, 0x0

    .line 54
    :cond_2
    :goto_0
    return-object p0
.end method

.method private final o(Lulo;)Ltwt;
    .locals 9

    .line 1
    invoke-virtual {p1}, Lulo;->i()Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    sget-object v1, Ltwt;->a:Ltwt;

    .line 6
    .line 7
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 8
    .line 9
    .line 10
    move-result-object v1

    .line 11
    check-cast v1, Laaxb;

    .line 12
    .line 13
    invoke-virtual {v1}, Laawz;->O()V

    .line 14
    .line 15
    .line 16
    iget-object v2, v1, Laaxb;->b:Laaxe;

    .line 17
    .line 18
    check-cast v2, Ltwt;

    .line 19
    .line 20
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 21
    .line 22
    .line 23
    iget v3, v2, Ltwt;->b:I

    .line 24
    .line 25
    const/4 v4, 0x1

    .line 26
    or-int/2addr v3, v4

    .line 27
    iput v3, v2, Ltwt;->b:I

    .line 28
    .line 29
    iput-object v0, v2, Ltwt;->c:Ljava/lang/String;

    .line 30
    .line 31
    invoke-virtual {p1}, Lulo;->i()Ljava/lang/String;

    .line 32
    .line 33
    .line 34
    move-result-object v2

    .line 35
    invoke-virtual {v1}, Laawz;->O()V

    .line 36
    .line 37
    .line 38
    iget-object v3, v1, Laaxb;->b:Laaxe;

    .line 39
    .line 40
    check-cast v3, Ltwt;

    .line 41
    .line 42
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 43
    .line 44
    .line 45
    iget v5, v3, Ltwt;->b:I

    .line 46
    .line 47
    or-int/lit16 v5, v5, 0x1000

    .line 48
    .line 49
    iput v5, v3, Ltwt;->b:I

    .line 50
    .line 51
    iput-object v2, v3, Ltwt;->l:Ljava/lang/String;

    .line 52
    .line 53
    invoke-virtual {p1}, Lulo;->c()J

    .line 54
    .line 55
    .line 56
    move-result-wide v2

    .line 57
    invoke-virtual {v1}, Laawz;->O()V

    .line 58
    .line 59
    .line 60
    iget-object v5, v1, Laaxb;->b:Laaxe;

    .line 61
    .line 62
    check-cast v5, Ltwt;

    .line 63
    .line 64
    iget v6, v5, Ltwt;->b:I

    .line 65
    .line 66
    or-int/lit16 v6, v6, 0x80

    .line 67
    .line 68
    iput v6, v5, Ltwt;->b:I

    .line 69
    .line 70
    iput-wide v2, v5, Ltwt;->j:J

    .line 71
    .line 72
    invoke-virtual {v1}, Laawz;->O()V

    .line 73
    .line 74
    .line 75
    iget-object v2, v1, Laaxb;->b:Laaxe;

    .line 76
    .line 77
    check-cast v2, Ltwt;

    .line 78
    .line 79
    iput v4, v2, Ltwt;->f:I

    .line 80
    .line 81
    iget v3, v2, Ltwt;->b:I

    .line 82
    .line 83
    or-int/lit8 v3, v3, 0x8

    .line 84
    .line 85
    iput v3, v2, Ltwt;->b:I

    .line 86
    .line 87
    invoke-virtual {p1}, Lulo;->k()Ljava/lang/String;

    .line 88
    .line 89
    .line 90
    move-result-object v2

    .line 91
    if-eqz v2, :cond_1

    .line 92
    .line 93
    const-string v3, "zip"

    .line 94
    .line 95
    invoke-virtual {v2, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 96
    .line 97
    .line 98
    move-result v3

    .line 99
    if-eqz v3, :cond_0

    .line 100
    .line 101
    sget-object v2, Labnr;->a:Labnr;

    .line 102
    .line 103
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 104
    .line 105
    .line 106
    move-result-object v2

    .line 107
    sget-object v3, Labnq;->a:Labnq;

    .line 108
    .line 109
    invoke-virtual {v3}, Laaxe;->n()Laawz;

    .line 110
    .line 111
    .line 112
    move-result-object v3

    .line 113
    sget-object v5, Labns;->a:Labns;

    .line 114
    .line 115
    invoke-virtual {v5}, Laaxe;->n()Laawz;

    .line 116
    .line 117
    .line 118
    move-result-object v5

    .line 119
    invoke-virtual {v5}, Laawz;->O()V

    .line 120
    .line 121
    .line 122
    iget-object v6, v5, Laawz;->b:Laaxe;

    .line 123
    .line 124
    check-cast v6, Labns;

    .line 125
    .line 126
    const-string v7, "*"

    .line 127
    .line 128
    invoke-static {v7}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 129
    .line 130
    .line 131
    iget v8, v6, Labns;->b:I

    .line 132
    .line 133
    or-int/2addr v8, v4

    .line 134
    iput v8, v6, Labns;->b:I

    .line 135
    .line 136
    iput-object v7, v6, Labns;->c:Ljava/lang/String;

    .line 137
    .line 138
    invoke-virtual {v5}, Laawz;->J()Laaxe;

    .line 139
    .line 140
    .line 141
    move-result-object v4

    .line 142
    check-cast v4, Labns;

    .line 143
    .line 144
    invoke-virtual {v3}, Laawz;->O()V

    .line 145
    .line 146
    .line 147
    iget-object v5, v3, Laawz;->b:Laaxe;

    .line 148
    .line 149
    check-cast v5, Labnq;

    .line 150
    .line 151
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 152
    .line 153
    .line 154
    iput-object v4, v5, Labnq;->c:Ljava/lang/Object;

    .line 155
    .line 156
    const/4 v4, 0x4

    .line 157
    iput v4, v5, Labnq;->b:I

    .line 158
    .line 159
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 160
    .line 161
    .line 162
    move-result-object v3

    .line 163
    check-cast v3, Labnq;

    .line 164
    .line 165
    invoke-virtual {v2, v3}, Laawz;->cU(Labnq;)V

    .line 166
    .line 167
    .line 168
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 169
    .line 170
    .line 171
    move-result-object v2

    .line 172
    check-cast v2, Labnr;

    .line 173
    .line 174
    invoke-virtual {v1}, Laawz;->O()V

    .line 175
    .line 176
    .line 177
    iget-object v3, v1, Laaxb;->b:Laaxe;

    .line 178
    .line 179
    check-cast v3, Ltwt;

    .line 180
    .line 181
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 182
    .line 183
    .line 184
    iput-object v2, v3, Ltwt;->h:Labnr;

    .line 185
    .line 186
    iget v2, v3, Ltwt;->b:I

    .line 187
    .line 188
    or-int/lit8 v2, v2, 0x20

    .line 189
    .line 190
    iput v2, v3, Ltwt;->b:I

    .line 191
    .line 192
    goto :goto_0

    .line 193
    :cond_0
    const-string v3, "fst-decompress"

    .line 194
    .line 195
    invoke-virtual {v2, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 196
    .line 197
    .line 198
    move-result v2

    .line 199
    if-eqz v2, :cond_1

    .line 200
    .line 201
    sget-object v2, Labnr;->a:Labnr;

    .line 202
    .line 203
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 204
    .line 205
    .line 206
    move-result-object v2

    .line 207
    sget-object v3, Labnq;->a:Labnq;

    .line 208
    .line 209
    invoke-virtual {v3}, Laaxe;->n()Laawz;

    .line 210
    .line 211
    .line 212
    move-result-object v3

    .line 213
    sget-object v5, Labnm;->a:Labnm;

    .line 214
    .line 215
    invoke-virtual {v5}, Laaxe;->n()Laawz;

    .line 216
    .line 217
    .line 218
    move-result-object v5

    .line 219
    invoke-virtual {v5}, Laawz;->O()V

    .line 220
    .line 221
    .line 222
    iget-object v6, v5, Laawz;->b:Laaxe;

    .line 223
    .line 224
    check-cast v6, Labnm;

    .line 225
    .line 226
    const-string v7, "xz"

    .line 227
    .line 228
    invoke-static {v7}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 229
    .line 230
    .line 231
    iget v8, v6, Labnm;->b:I

    .line 232
    .line 233
    or-int/2addr v8, v4

    .line 234
    iput v8, v6, Labnm;->b:I

    .line 235
    .line 236
    iput-object v7, v6, Labnm;->c:Ljava/lang/String;

    .line 237
    .line 238
    invoke-virtual {v5}, Laawz;->J()Laaxe;

    .line 239
    .line 240
    .line 241
    move-result-object v4

    .line 242
    check-cast v4, Labnm;

    .line 243
    .line 244
    invoke-virtual {v3}, Laawz;->O()V

    .line 245
    .line 246
    .line 247
    iget-object v5, v3, Laawz;->b:Laaxe;

    .line 248
    .line 249
    check-cast v5, Labnq;

    .line 250
    .line 251
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 252
    .line 253
    .line 254
    iput-object v4, v5, Labnq;->c:Ljava/lang/Object;

    .line 255
    .line 256
    const/4 v4, 0x5

    .line 257
    iput v4, v5, Labnq;->b:I

    .line 258
    .line 259
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 260
    .line 261
    .line 262
    move-result-object v3

    .line 263
    check-cast v3, Labnq;

    .line 264
    .line 265
    invoke-virtual {v2, v3}, Laawz;->cU(Labnq;)V

    .line 266
    .line 267
    .line 268
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 269
    .line 270
    .line 271
    move-result-object v2

    .line 272
    check-cast v2, Labnr;

    .line 273
    .line 274
    invoke-virtual {v1}, Laawz;->O()V

    .line 275
    .line 276
    .line 277
    iget-object v3, v1, Laaxb;->b:Laaxe;

    .line 278
    .line 279
    check-cast v3, Ltwt;

    .line 280
    .line 281
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 282
    .line 283
    .line 284
    iput-object v2, v3, Ltwt;->h:Labnr;

    .line 285
    .line 286
    iget v2, v3, Ltwt;->b:I

    .line 287
    .line 288
    or-int/lit8 v2, v2, 0x20

    .line 289
    .line 290
    iput v2, v3, Ltwt;->b:I

    .line 291
    .line 292
    :cond_1
    :goto_0
    iget-object p0, p0, Lgaf;->c:Lfzt;

    .line 293
    .line 294
    iget-object p0, p0, Lfzt;->d:Ljava/util/List;

    .line 295
    .line 296
    const/4 v2, 0x0

    .line 297
    if-eqz p0, :cond_2

    .line 298
    .line 299
    invoke-interface {p0}, Ljava/util/List;->isEmpty()Z

    .line 300
    .line 301
    .line 302
    move-result p0

    .line 303
    if-nez p0, :cond_2

    .line 304
    .line 305
    invoke-static {p1}, Lgqi;->ab(Lulo;)Lfzx;

    .line 306
    .line 307
    .line 308
    move-result-object p0

    .line 309
    invoke-virtual {p0}, Laavp;->j()[B

    .line 310
    .line 311
    .line 312
    move-result-object p0

    .line 313
    invoke-static {p0, v2}, Landroid/util/Base64;->encodeToString([BI)Ljava/lang/String;

    .line 314
    .line 315
    .line 316
    move-result-object p0

    .line 317
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 318
    .line 319
    .line 320
    move-result-object p0

    .line 321
    invoke-virtual {v1}, Laawz;->O()V

    .line 322
    .line 323
    .line 324
    iget-object p1, v1, Laaxb;->b:Laaxe;

    .line 325
    .line 326
    check-cast p1, Ltwt;

    .line 327
    .line 328
    const-string v0, "sp://"

    .line 329
    .line 330
    invoke-virtual {v0, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 331
    .line 332
    .line 333
    move-result-object p0

    .line 334
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 335
    .line 336
    .line 337
    iget v0, p1, Ltwt;->b:I

    .line 338
    .line 339
    or-int/lit8 v0, v0, 0x2

    .line 340
    .line 341
    iput v0, p1, Ltwt;->b:I

    .line 342
    .line 343
    iput-object p0, p1, Ltwt;->d:Ljava/lang/String;

    .line 344
    .line 345
    goto :goto_1

    .line 346
    :cond_2
    invoke-virtual {p1}, Lulo;->g()Lwyx;

    .line 347
    .line 348
    .line 349
    move-result-object p0

    .line 350
    invoke-virtual {p0}, Lwyx;->isEmpty()Z

    .line 351
    .line 352
    .line 353
    move-result p1

    .line 354
    if-nez p1, :cond_3

    .line 355
    .line 356
    invoke-virtual {p0, v2}, Lwyx;->get(I)Ljava/lang/Object;

    .line 357
    .line 358
    .line 359
    move-result-object p0

    .line 360
    check-cast p0, Ljava/lang/String;

    .line 361
    .line 362
    invoke-virtual {v1}, Laawz;->O()V

    .line 363
    .line 364
    .line 365
    iget-object p1, v1, Laaxb;->b:Laaxe;

    .line 366
    .line 367
    check-cast p1, Ltwt;

    .line 368
    .line 369
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 370
    .line 371
    .line 372
    iget v0, p1, Ltwt;->b:I

    .line 373
    .line 374
    or-int/lit8 v0, v0, 0x2

    .line 375
    .line 376
    iput v0, p1, Ltwt;->b:I

    .line 377
    .line 378
    iput-object p0, p1, Ltwt;->d:Ljava/lang/String;

    .line 379
    .line 380
    goto :goto_1

    .line 381
    :cond_3
    sget-object p0, Lgaf;->a:Lxhg;

    .line 382
    .line 383
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 384
    .line 385
    .line 386
    move-result-object p0

    .line 387
    check-cast p0, Lxhd;

    .line 388
    .line 389
    const/16 p1, 0x264

    .line 390
    .line 391
    const-string v2, "MddSuperpacks.java"

    .line 392
    .line 393
    const-string v3, "com/google/android/apps/inputmethod/libs/dataservice/superpacks/mdd/MddSuperpacks"

    .line 394
    .line 395
    const-string v4, "packToFile"

    .line 396
    .line 397
    invoke-interface {p0, v3, v4, p1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 398
    .line 399
    .line 400
    move-result-object p0

    .line 401
    check-cast p0, Lxhd;

    .line 402
    .line 403
    const-string p1, "No download URL found for pack %s"

    .line 404
    .line 405
    invoke-interface {p0, p1, v0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 406
    .line 407
    .line 408
    :goto_1
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 409
    .line 410
    .line 411
    move-result-object p0

    .line 412
    check-cast p0, Ltwt;

    .line 413
    .line 414
    return-object p0
.end method


# virtual methods
.method public final b(ILjava/lang/String;Ljava/lang/String;)Ltwu;
    .locals 6

    .line 1
    invoke-static {}, Lulo;->p()Luln;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    const-string v1, "manifests"

    .line 6
    .line 7
    invoke-virtual {v0, v1}, Luln;->m(Ljava/lang/String;)V

    .line 8
    .line 9
    .line 10
    iget-object v1, p0, Lgaf;->c:Lfzt;

    .line 11
    .line 12
    iget-object v1, v1, Lfzt;->a:Ljava/lang/String;

    .line 13
    .line 14
    sget-object v2, Ljava/util/Locale;->ENGLISH:Ljava/util/Locale;

    .line 15
    .line 16
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 17
    .line 18
    .line 19
    move-result-object v3

    .line 20
    const/4 v4, 0x2

    .line 21
    new-array v4, v4, [Ljava/lang/Object;

    .line 22
    .line 23
    const/4 v5, 0x0

    .line 24
    aput-object v1, v4, v5

    .line 25
    .line 26
    const/4 v5, 0x1

    .line 27
    aput-object v3, v4, v5

    .line 28
    .line 29
    const-string v3, "%s_%d"

    .line 30
    .line 31
    invoke-static {v2, v3, v4}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 32
    .line 33
    .line 34
    move-result-object v2

    .line 35
    invoke-virtual {v0, v2}, Luln;->l(Ljava/lang/String;)V

    .line 36
    .line 37
    .line 38
    invoke-static {v1, p1}, Luld;->c(Ljava/lang/String;I)Luld;

    .line 39
    .line 40
    .line 41
    move-result-object v1

    .line 42
    iput-object v1, v0, Luln;->a:Luld;

    .line 43
    .line 44
    if-eqz p2, :cond_0

    .line 45
    .line 46
    invoke-virtual {v0, p2}, Luln;->d(Ljava/lang/String;)V

    .line 47
    .line 48
    .line 49
    :cond_0
    if-eqz p3, :cond_1

    .line 50
    .line 51
    iput-object p3, v0, Luln;->c:Ljava/lang/String;

    .line 52
    .line 53
    :cond_1
    invoke-virtual {v0}, Luln;->a()Lulo;

    .line 54
    .line 55
    .line 56
    move-result-object p2

    .line 57
    invoke-direct {p0, p2}, Lgaf;->o(Lulo;)Ltwt;

    .line 58
    .line 59
    .line 60
    move-result-object p2

    .line 61
    sget-object p3, Ltwu;->a:Ltwu;

    .line 62
    .line 63
    invoke-virtual {p3}, Laaxe;->n()Laawz;

    .line 64
    .line 65
    .line 66
    move-result-object p3

    .line 67
    invoke-virtual {p3}, Laawz;->O()V

    .line 68
    .line 69
    .line 70
    iget-object v0, p3, Laawz;->b:Laaxe;

    .line 71
    .line 72
    check-cast v0, Ltwu;

    .line 73
    .line 74
    iget v1, v0, Ltwu;->b:I

    .line 75
    .line 76
    or-int/lit8 v1, v1, 0x4

    .line 77
    .line 78
    iput v1, v0, Ltwu;->b:I

    .line 79
    .line 80
    iput p1, v0, Ltwu;->e:I

    .line 81
    .line 82
    iget-object p0, p0, Lgaf;->g:Ljava/lang/String;

    .line 83
    .line 84
    invoke-virtual {p3}, Laawz;->O()V

    .line 85
    .line 86
    .line 87
    iget-object p1, p3, Laawz;->b:Laaxe;

    .line 88
    .line 89
    check-cast p1, Ltwu;

    .line 90
    .line 91
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 92
    .line 93
    .line 94
    iget v0, p1, Ltwu;->b:I

    .line 95
    .line 96
    or-int/2addr v0, v5

    .line 97
    iput v0, p1, Ltwu;->b:I

    .line 98
    .line 99
    iput-object p0, p1, Ltwu;->c:Ljava/lang/String;

    .line 100
    .line 101
    invoke-virtual {p3, p2}, Laawz;->aY(Ltwt;)V

    .line 102
    .line 103
    .line 104
    invoke-virtual {p3}, Laawz;->J()Laaxe;

    .line 105
    .line 106
    .line 107
    move-result-object p0

    .line 108
    check-cast p0, Ltwu;

    .line 109
    .line 110
    return-object p0
.end method

.method public final c(Ltwi;)Luhz;
    .locals 5

    .line 1
    if-eqz p1, :cond_2

    .line 2
    .line 3
    iget-object v0, p1, Ltwi;->h:Laaxu;

    .line 4
    .line 5
    invoke-interface {v0}, Laaxu;->size()I

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    const/4 v1, 0x1

    .line 10
    if-ne v0, v1, :cond_2

    .line 11
    .line 12
    iget-object v0, p0, Lgaf;->c:Lfzt;

    .line 13
    .line 14
    iget-object v2, v0, Lfzt;->c:Luho;

    .line 15
    .line 16
    if-nez v2, :cond_0

    .line 17
    .line 18
    sget-object v2, Luhg;->a:Luhi;

    .line 19
    .line 20
    :cond_0
    iget-object p0, p0, Lgaf;->d:Lqbo;

    .line 21
    .line 22
    iget-object v3, p1, Ltwi;->h:Laaxu;

    .line 23
    .line 24
    const/4 v4, 0x0

    .line 25
    invoke-interface {v3, v4}, Laaxu;->get(I)Ljava/lang/Object;

    .line 26
    .line 27
    .line 28
    move-result-object v3

    .line 29
    check-cast v3, Ltwh;

    .line 30
    .line 31
    invoke-virtual {p0, v3}, Lqbo;->k(Ltwh;)Ljava/io/File;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    invoke-static {p0}, Lgaf;->m(Ljava/io/File;)Ljava/io/File;

    .line 36
    .line 37
    .line 38
    move-result-object p0

    .line 39
    if-eqz p0, :cond_1

    .line 40
    .line 41
    :try_start_0
    new-instance v1, Ljava/io/FileInputStream;

    .line 42
    .line 43
    invoke-direct {v1, p0}, Ljava/io/FileInputStream;-><init>(Ljava/io/File;)V
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_1
    .catch Luhn; {:try_start_0 .. :try_end_0} :catch_0

    .line 44
    .line 45
    .line 46
    :try_start_1
    iget-object p0, v0, Lfzt;->a:Ljava/lang/String;

    .line 47
    .line 48
    iget p1, p1, Ltwi;->f:I

    .line 49
    .line 50
    invoke-interface {v2, v1, p0, p1}, Luho;->w(Ljava/io/InputStream;Ljava/lang/String;I)Luhz;

    .line 51
    .line 52
    .line 53
    move-result-object p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 54
    :try_start_2
    invoke-virtual {v1}, Ljava/io/InputStream;->close()V
    :try_end_2
    .catch Ljava/io/IOException; {:try_start_2 .. :try_end_2} :catch_1
    .catch Luhn; {:try_start_2 .. :try_end_2} :catch_0

    .line 55
    .line 56
    .line 57
    goto :goto_2

    .line 58
    :catchall_0
    move-exception p0

    .line 59
    :try_start_3
    invoke-virtual {v1}, Ljava/io/InputStream;->close()V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 60
    .line 61
    .line 62
    goto :goto_0

    .line 63
    :catchall_1
    move-exception p1

    .line 64
    :try_start_4
    invoke-virtual {p0, p1}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 65
    .line 66
    .line 67
    :goto_0
    throw p0
    :try_end_4
    .catch Ljava/io/IOException; {:try_start_4 .. :try_end_4} :catch_1
    .catch Luhn; {:try_start_4 .. :try_end_4} :catch_0

    .line 68
    :catch_0
    move-exception p0

    .line 69
    goto :goto_1

    .line 70
    :catch_1
    move-exception p0

    .line 71
    :goto_1
    new-instance p1, Ljava/lang/IllegalStateException;

    .line 72
    .line 73
    invoke-direct {p1, p0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/Throwable;)V

    .line 74
    .line 75
    .line 76
    throw p1

    .line 77
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 78
    .line 79
    sget-object v0, Ljava/util/Locale;->ENGLISH:Ljava/util/Locale;

    .line 80
    .line 81
    new-array v1, v1, [Ljava/lang/Object;

    .line 82
    .line 83
    aput-object p1, v1, v4

    .line 84
    .line 85
    const-string p1, "cannot open metadata for %s"

    .line 86
    .line 87
    invoke-static {v0, p1, v1}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 88
    .line 89
    .line 90
    move-result-object p1

    .line 91
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 92
    .line 93
    .line 94
    throw p0

    .line 95
    :cond_2
    sget-object p1, Lgaf;->a:Lxhg;

    .line 96
    .line 97
    invoke-virtual {p1}, Lxgw;->c()Lxhu;

    .line 98
    .line 99
    .line 100
    move-result-object p1

    .line 101
    check-cast p1, Lxhd;

    .line 102
    .line 103
    const/16 v0, 0x26e

    .line 104
    .line 105
    const-string v1, "MddSuperpacks.java"

    .line 106
    .line 107
    const-string v2, "com/google/android/apps/inputmethod/libs/dataservice/superpacks/mdd/MddSuperpacks"

    .line 108
    .line 109
    const-string v3, "parseManifest"

    .line 110
    .line 111
    invoke-interface {p1, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 112
    .line 113
    .line 114
    move-result-object p1

    .line 115
    check-cast p1, Lxhd;

    .line 116
    .line 117
    iget-object p0, p0, Lgaf;->c:Lfzt;

    .line 118
    .line 119
    const-string v0, "cannot find metadata for %s"

    .line 120
    .line 121
    iget-object p0, p0, Lfzt;->a:Ljava/lang/String;

    .line 122
    .line 123
    invoke-interface {p1, v0, p0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 124
    .line 125
    .line 126
    const/4 p0, 0x0

    .line 127
    :goto_2
    return-object p0
.end method

.method public final declared-synchronized e()Lycb;
    .locals 2

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Lgaf;->n:Lybv;

    .line 3
    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    const/4 v1, 0x0

    .line 7
    invoke-virtual {v0, v1}, Lxzq;->cancel(Z)Z

    .line 8
    .line 9
    .line 10
    const/4 v0, 0x0

    .line 11
    iput-object v0, p0, Lgaf;->n:Lybv;

    .line 12
    .line 13
    :cond_0
    sget-object v0, Lybx;->a:Lycb;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 14
    .line 15
    monitor-exit p0

    .line 16
    return-object v0

    .line 17
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 18
    throw v0

    .line 19
    :catchall_0
    move-exception v0

    .line 20
    goto :goto_0
.end method

.method public final f()Lycb;
    .locals 4

    .line 1
    new-instance v0, Lgab;

    .line 2
    .line 3
    const/4 v1, 0x2

    .line 4
    invoke-direct {v0, p0, v1}, Lgab;-><init>(Ljava/lang/Object;I)V

    .line 5
    .line 6
    .line 7
    iget-object v1, p0, Lgaf;->e:Lyce;

    .line 8
    .line 9
    iget-object v2, p0, Lgaf;->o:Lybv;

    .line 10
    .line 11
    invoke-virtual {v2, v0, v1}, Lybv;->x(Lyah;Ljava/util/concurrent/Executor;)Lybv;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    new-instance v2, Lfdi;

    .line 16
    .line 17
    const/16 v3, 0xf

    .line 18
    .line 19
    invoke-direct {v2, p0, v3}, Lfdi;-><init>(Ljava/lang/Object;I)V

    .line 20
    .line 21
    .line 22
    invoke-virtual {v0, v2, v1}, Lybv;->w(Lwqz;Ljava/util/concurrent/Executor;)Lybv;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    return-object p0
.end method

.method public final g(Luhz;Luhx;Lukc;Lfyv;)Lycb;
    .locals 20

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    const-string v1, "MddSuperpacks.java"

    .line 4
    .line 5
    if-nez p2, :cond_0

    .line 6
    .line 7
    sget-object v2, Luhx;->e:Luhx;

    .line 8
    .line 9
    goto :goto_0

    .line 10
    :cond_0
    move-object/from16 v2, p2

    .line 11
    .line 12
    :goto_0
    const/4 v3, 0x0

    .line 13
    move-object/from16 v4, p1

    .line 14
    .line 15
    move-object/from16 v5, p3

    .line 16
    .line 17
    :try_start_0
    invoke-interface {v2, v4, v5, v3}, Luhx;->b(Luhz;Lukc;Lucn;)Luhw;

    .line 18
    .line 19
    .line 20
    move-result-object v7

    .line 21
    iput-object v7, v0, Lgaf;->i:Luhw;

    .line 22
    .line 23
    move-object v2, v7

    .line 24
    check-cast v2, Lugp;

    .line 25
    .line 26
    iget-object v2, v2, Lugp;->a:Lwyx;

    .line 27
    .line 28
    invoke-virtual {v2}, Lwyx;->isEmpty()Z

    .line 29
    .line 30
    .line 31
    move-result v3

    .line 32
    const/4 v5, 0x0

    .line 33
    if-eqz v3, :cond_1

    .line 34
    .line 35
    iget-object v1, v0, Lgaf;->d:Lqbo;

    .line 36
    .line 37
    iget-object v2, v0, Lgaf;->h:Ljava/lang/String;

    .line 38
    .line 39
    invoke-virtual {v1, v2, v5}, Lqbo;->i(Ljava/lang/String;Z)Lycb;

    .line 40
    .line 41
    .line 42
    move-result-object v1

    .line 43
    invoke-static {v1}, Lybv;->v(Lycb;)Lybv;

    .line 44
    .line 45
    .line 46
    move-result-object v1

    .line 47
    new-instance v2, Lfdi;

    .line 48
    .line 49
    const/16 v3, 0xb

    .line 50
    .line 51
    invoke-direct {v2, v7, v3}, Lfdi;-><init>(Ljava/lang/Object;I)V

    .line 52
    .line 53
    .line 54
    iget-object v0, v0, Lgaf;->e:Lyce;

    .line 55
    .line 56
    invoke-virtual {v1, v2, v0}, Lybv;->w(Lwqz;Ljava/util/concurrent/Executor;)Lybv;

    .line 57
    .line 58
    .line 59
    move-result-object v0

    .line 60
    return-object v0

    .line 61
    :cond_1
    invoke-static {}, Lqbp;->r()Lqbd;

    .line 62
    .line 63
    .line 64
    move-result-object v3

    .line 65
    invoke-virtual {v3, v5}, Lqbd;->b(Z)V

    .line 66
    .line 67
    .line 68
    invoke-virtual {v3, v5}, Lqbd;->c(Z)V

    .line 69
    .line 70
    .line 71
    invoke-virtual {v3, v5}, Lqbd;->f(Z)V

    .line 72
    .line 73
    .line 74
    iget-object v6, v0, Lgaf;->c:Lfzt;

    .line 75
    .line 76
    iget v8, v6, Lfzt;->e:I

    .line 77
    .line 78
    invoke-virtual {v3, v8}, Lqbd;->e(I)V

    .line 79
    .line 80
    .line 81
    invoke-virtual {v7}, Luhw;->d()Lwyx;

    .line 82
    .line 83
    .line 84
    move-result-object v8

    .line 85
    invoke-static {v8}, Lgqi;->ac(Ljava/util/Collection;)Lfzy;

    .line 86
    .line 87
    .line 88
    move-result-object v8

    .line 89
    sget-object v9, Ltwu;->a:Ltwu;

    .line 90
    .line 91
    invoke-virtual {v9}, Laaxe;->n()Laawz;

    .line 92
    .line 93
    .line 94
    move-result-object v9

    .line 95
    iget-object v10, v0, Lgaf;->h:Ljava/lang/String;

    .line 96
    .line 97
    invoke-virtual {v9}, Laawz;->O()V

    .line 98
    .line 99
    .line 100
    iget-object v11, v9, Laawz;->b:Laaxe;

    .line 101
    .line 102
    check-cast v11, Ltwu;

    .line 103
    .line 104
    invoke-static {v10}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 105
    .line 106
    .line 107
    iget v12, v11, Ltwu;->b:I

    .line 108
    .line 109
    const/4 v13, 0x1

    .line 110
    or-int/2addr v12, v13

    .line 111
    iput v12, v11, Ltwu;->b:I

    .line 112
    .line 113
    iput-object v10, v11, Ltwu;->c:Ljava/lang/String;

    .line 114
    .line 115
    invoke-virtual {v9}, Laawz;->O()V

    .line 116
    .line 117
    .line 118
    iget-object v11, v9, Laawz;->b:Laaxe;

    .line 119
    .line 120
    check-cast v11, Ltwu;

    .line 121
    .line 122
    iget v12, v11, Ltwu;->b:I

    .line 123
    .line 124
    or-int/lit16 v12, v12, 0x1000

    .line 125
    .line 126
    iput v12, v11, Ltwu;->b:I

    .line 127
    .line 128
    iput-boolean v13, v11, Ltwu;->i:Z

    .line 129
    .line 130
    sget-object v11, Laavs;->a:Laavs;

    .line 131
    .line 132
    invoke-virtual {v11}, Laaxe;->n()Laawz;

    .line 133
    .line 134
    .line 135
    move-result-object v11

    .line 136
    const-class v12, Lfzy;

    .line 137
    .line 138
    invoke-virtual {v12}, Ljava/lang/Class;->getCanonicalName()Ljava/lang/String;

    .line 139
    .line 140
    .line 141
    move-result-object v12

    .line 142
    invoke-virtual {v11}, Laawz;->O()V

    .line 143
    .line 144
    .line 145
    iget-object v14, v11, Laawz;->b:Laaxe;

    .line 146
    .line 147
    check-cast v14, Laavs;

    .line 148
    .line 149
    invoke-static {v12}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 150
    .line 151
    .line 152
    iput-object v12, v14, Laavs;->b:Ljava/lang/String;

    .line 153
    .line 154
    invoke-virtual {v8}, Laavp;->h()Laawg;

    .line 155
    .line 156
    .line 157
    move-result-object v12

    .line 158
    invoke-virtual {v11}, Laawz;->O()V

    .line 159
    .line 160
    .line 161
    iget-object v14, v11, Laawz;->b:Laaxe;

    .line 162
    .line 163
    check-cast v14, Laavs;

    .line 164
    .line 165
    invoke-static {v12}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 166
    .line 167
    .line 168
    iput-object v12, v14, Laavs;->c:Laawg;

    .line 169
    .line 170
    invoke-virtual {v9}, Laawz;->O()V

    .line 171
    .line 172
    .line 173
    iget-object v12, v9, Laawz;->b:Laaxe;

    .line 174
    .line 175
    check-cast v12, Ltwu;

    .line 176
    .line 177
    invoke-virtual {v11}, Laawz;->J()Laaxe;

    .line 178
    .line 179
    .line 180
    move-result-object v11

    .line 181
    check-cast v11, Laavs;

    .line 182
    .line 183
    invoke-static {v11}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 184
    .line 185
    .line 186
    iput-object v11, v12, Ltwu;->f:Laavs;

    .line 187
    .line 188
    iget v11, v12, Ltwu;->b:I

    .line 189
    .line 190
    or-int/lit8 v11, v11, 0x10

    .line 191
    .line 192
    iput v11, v12, Ltwu;->b:I

    .line 193
    .line 194
    invoke-virtual/range {p4 .. p4}, Lfyv;->g()Ljava/util/Collection;

    .line 195
    .line 196
    .line 197
    move-result-object v11

    .line 198
    invoke-static {v11}, Lgqi;->ac(Ljava/util/Collection;)Lfzy;

    .line 199
    .line 200
    .line 201
    move-result-object v11

    .line 202
    iget-object v11, v11, Lfzy;->b:Laaxu;

    .line 203
    .line 204
    invoke-static {v11}, Lxaf;->n(Ljava/util/Collection;)Lxaf;

    .line 205
    .line 206
    .line 207
    move-result-object v11

    .line 208
    iget-object v8, v8, Lfzy;->b:Laaxu;

    .line 209
    .line 210
    invoke-static {v8}, Lxaf;->n(Ljava/util/Collection;)Lxaf;

    .line 211
    .line 212
    .line 213
    move-result-object v8

    .line 214
    invoke-virtual {v11, v8}, Lxaf;->equals(Ljava/lang/Object;)Z

    .line 215
    .line 216
    .line 217
    move-result v12

    .line 218
    invoke-virtual {v2, v5}, Lwyx;->E(I)Lxfp;

    .line 219
    .line 220
    .line 221
    move-result-object v2

    .line 222
    :goto_1
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 223
    .line 224
    .line 225
    move-result v14

    .line 226
    if-eqz v14, :cond_7

    .line 227
    .line 228
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 229
    .line 230
    .line 231
    move-result-object v14

    .line 232
    check-cast v14, Luls;

    .line 233
    .line 234
    invoke-virtual {v14}, Luls;->b()I

    .line 235
    .line 236
    .line 237
    move-result v15

    .line 238
    if-ne v15, v13, :cond_2

    .line 239
    .line 240
    invoke-virtual {v3, v13}, Lqbd;->f(Z)V

    .line 241
    .line 242
    .line 243
    :cond_2
    invoke-virtual {v14}, Luls;->c()I

    .line 244
    .line 245
    .line 246
    move-result v15

    .line 247
    move-object/from16 p2, v2

    .line 248
    .line 249
    const/4 v2, 0x2

    .line 250
    if-ne v15, v2, :cond_3

    .line 251
    .line 252
    invoke-virtual {v3, v13}, Lqbd;->b(Z)V

    .line 253
    .line 254
    .line 255
    :cond_3
    invoke-virtual {v14}, Luls;->e()I

    .line 256
    .line 257
    .line 258
    move-result v2

    .line 259
    if-ne v2, v13, :cond_4

    .line 260
    .line 261
    invoke-virtual {v3, v13}, Lqbd;->c(Z)V

    .line 262
    .line 263
    .line 264
    :cond_4
    iget-object v2, v6, Lfzt;->d:Ljava/util/List;

    .line 265
    .line 266
    if-eqz v2, :cond_5

    .line 267
    .line 268
    invoke-interface {v2}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 269
    .line 270
    .line 271
    move-result-object v2

    .line 272
    :goto_2
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 273
    .line 274
    .line 275
    move-result v15

    .line 276
    if-eqz v15, :cond_5

    .line 277
    .line 278
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 279
    .line 280
    .line 281
    move-result-object v15

    .line 282
    check-cast v15, Lulk;

    .line 283
    .line 284
    invoke-virtual {v14}, Luls;->f()Lulo;

    .line 285
    .line 286
    .line 287
    move-result-object v13

    .line 288
    invoke-interface {v15, v13}, Lulk;->a(Lulo;)Lulh;

    .line 289
    .line 290
    .line 291
    move-result-object v13

    .line 292
    if-nez v13, :cond_6

    .line 293
    .line 294
    goto :goto_2

    .line 295
    :cond_5
    const/4 v5, 0x1

    .line 296
    :cond_6
    invoke-virtual {v14}, Luls;->f()Lulo;

    .line 297
    .line 298
    .line 299
    move-result-object v2

    .line 300
    invoke-direct {v0, v2}, Lgaf;->o(Lulo;)Ltwt;

    .line 301
    .line 302
    .line 303
    move-result-object v2

    .line 304
    invoke-virtual {v9, v2}, Laawz;->aY(Ltwt;)V

    .line 305
    .line 306
    .line 307
    move-object/from16 v2, p2

    .line 308
    .line 309
    const/4 v13, 0x1

    .line 310
    goto :goto_1

    .line 311
    :cond_7
    if-nez v12, :cond_9

    .line 312
    .line 313
    if-nez v5, :cond_8

    .line 314
    .line 315
    const/4 v2, 0x1

    .line 316
    invoke-virtual {v3, v2}, Lqbd;->d(Z)V

    .line 317
    .line 318
    .line 319
    :cond_8
    sget-object v2, Lgaf;->a:Lxhg;

    .line 320
    .line 321
    invoke-virtual {v2}, Lxgw;->b()Lxhu;

    .line 322
    .line 323
    .line 324
    move-result-object v2

    .line 325
    check-cast v2, Lxhd;

    .line 326
    .line 327
    const-string v5, "com/google/android/apps/inputmethod/libs/dataservice/superpacks/mdd/MddSuperpacks"

    .line 328
    .line 329
    const-string v6, "downloadSlices"

    .line 330
    .line 331
    const/16 v12, 0x1c5

    .line 332
    .line 333
    invoke-interface {v2, v5, v6, v12, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 334
    .line 335
    .line 336
    move-result-object v1

    .line 337
    check-cast v1, Lxhd;

    .line 338
    .line 339
    const-string v2, "start download %s"

    .line 340
    .line 341
    invoke-interface {v1, v2, v10}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 342
    .line 343
    .line 344
    iget-object v1, v0, Lgaf;->d:Lqbo;

    .line 345
    .line 346
    invoke-virtual {v9}, Laawz;->J()Laaxe;

    .line 347
    .line 348
    .line 349
    move-result-object v2

    .line 350
    check-cast v2, Ltwu;

    .line 351
    .line 352
    invoke-virtual {v3}, Lqbd;->a()Lqbp;

    .line 353
    .line 354
    .line 355
    move-result-object v3

    .line 356
    invoke-virtual {v1, v2, v3}, Lqbo;->c(Ltwu;Lqbp;)Lycb;

    .line 357
    .line 358
    .line 359
    move-result-object v1

    .line 360
    invoke-static {v1}, Lybv;->v(Lycb;)Lybv;

    .line 361
    .line 362
    .line 363
    move-result-object v1

    .line 364
    new-instance v5, Ljan;

    .line 365
    .line 366
    const/4 v10, 0x1

    .line 367
    move-object/from16 v6, p4

    .line 368
    .line 369
    move-object v9, v8

    .line 370
    move-object v8, v11

    .line 371
    invoke-direct/range {v5 .. v10}, Ljan;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 372
    .line 373
    .line 374
    iget-object v0, v0, Lgaf;->e:Lyce;

    .line 375
    .line 376
    invoke-virtual {v1, v5, v0}, Lybv;->w(Lwqz;Ljava/util/concurrent/Executor;)Lybv;

    .line 377
    .line 378
    .line 379
    move-result-object v0

    .line 380
    goto :goto_3

    .line 381
    :cond_9
    move-object/from16 v17, v8

    .line 382
    .line 383
    move-object/from16 v16, v11

    .line 384
    .line 385
    invoke-virtual/range {p4 .. p4}, Lfyv;->g()Ljava/util/Collection;

    .line 386
    .line 387
    .line 388
    move-result-object v14

    .line 389
    invoke-virtual {v7}, Luhw;->d()Lwyx;

    .line 390
    .line 391
    .line 392
    move-result-object v15

    .line 393
    move-object v0, v7

    .line 394
    check-cast v0, Lugp;

    .line 395
    .line 396
    iget-object v0, v0, Lugp;->c:[B

    .line 397
    .line 398
    check-cast v7, Lugp;

    .line 399
    .line 400
    iget-boolean v1, v7, Lugp;->b:Z

    .line 401
    .line 402
    move-object/from16 v18, v0

    .line 403
    .line 404
    move/from16 v19, v1

    .line 405
    .line 406
    invoke-static/range {v14 .. v19}, Lgaf;->d(Ljava/util/Collection;Ljava/util/Collection;Lxaf;Lxaf;[BZ)Luiu;

    .line 407
    .line 408
    .line 409
    move-result-object v0

    .line 410
    invoke-static {v0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 411
    .line 412
    .line 413
    move-result-object v0
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0

    .line 414
    :goto_3
    return-object v0

    .line 415
    :catch_0
    move-exception v0

    .line 416
    new-instance v1, Ljava/lang/IllegalStateException;

    .line 417
    .line 418
    invoke-virtual {v4}, Luhz;->c()Ljava/lang/String;

    .line 419
    .line 420
    .line 421
    move-result-object v2

    .line 422
    const-string v3, "error slicing"

    .line 423
    .line 424
    invoke-virtual {v3, v2}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 425
    .line 426
    .line 427
    move-result-object v2

    .line 428
    invoke-direct {v1, v2, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 429
    .line 430
    .line 431
    throw v1
.end method

.method public final h()Lycb;
    .locals 5

    .line 1
    sget-object v0, Lgaf;->a:Lxhg;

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
    const/16 v1, 0x2d2

    .line 10
    .line 11
    const-string v2, "MddSuperpacks.java"

    .line 12
    .line 13
    const-string v3, "com/google/android/apps/inputmethod/libs/dataservice/superpacks/mdd/MddSuperpacks"

    .line 14
    .line 15
    const-string v4, "getPacks"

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
    iget-object v1, p0, Lgaf;->c:Lfzt;

    .line 24
    .line 25
    const-string v2, "getting packs for superpack: %s"

    .line 26
    .line 27
    iget-object v1, v1, Lfzt;->a:Ljava/lang/String;

    .line 28
    .line 29
    invoke-interface {v0, v2, v1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 30
    .line 31
    .line 32
    new-instance v0, Lgab;

    .line 33
    .line 34
    const/4 v1, 0x3

    .line 35
    invoke-direct {v0, p0, v1}, Lgab;-><init>(Ljava/lang/Object;I)V

    .line 36
    .line 37
    .line 38
    iget-object v1, p0, Lgaf;->o:Lybv;

    .line 39
    .line 40
    iget-object v2, p0, Lgaf;->e:Lyce;

    .line 41
    .line 42
    invoke-virtual {v1, v0, v2}, Lybv;->x(Lyah;Ljava/util/concurrent/Executor;)Lybv;

    .line 43
    .line 44
    .line 45
    move-result-object v0

    .line 46
    new-instance v1, Lfdi;

    .line 47
    .line 48
    const/16 v3, 0xe

    .line 49
    .line 50
    invoke-direct {v1, p0, v3}, Lfdi;-><init>(Ljava/lang/Object;I)V

    .line 51
    .line 52
    .line 53
    invoke-virtual {v0, v1, v2}, Lybv;->w(Lwqz;Ljava/util/concurrent/Executor;)Lybv;

    .line 54
    .line 55
    .line 56
    move-result-object v0

    .line 57
    new-instance v1, Lfdy;

    .line 58
    .line 59
    const/16 v3, 0xf

    .line 60
    .line 61
    const/4 v4, 0x0

    .line 62
    invoke-direct {v1, p0, v3, v4}, Lfdy;-><init>(Lgaf;I[B)V

    .line 63
    .line 64
    .line 65
    invoke-static {v0, v1, v2}, Lxku;->au(Lycb;Lybn;Ljava/util/concurrent/Executor;)V

    .line 66
    .line 67
    .line 68
    return-object v0
.end method

.method public final i()Lycb;
    .locals 3

    .line 1
    new-instance v0, Lepm;

    .line 2
    .line 3
    const/16 v1, 0x12

    .line 4
    .line 5
    invoke-direct {v0, p0, v1}, Lepm;-><init>(Ljava/lang/Object;I)V

    .line 6
    .line 7
    .line 8
    iget-object v1, p0, Lgaf;->e:Lyce;

    .line 9
    .line 10
    iget-object p0, p0, Lgaf;->o:Lybv;

    .line 11
    .line 12
    invoke-virtual {p0, v0, v1}, Lybv;->x(Lyah;Ljava/util/concurrent/Executor;)Lybv;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    new-instance v0, Lfch;

    .line 17
    .line 18
    const/16 v2, 0x13

    .line 19
    .line 20
    invoke-direct {v0, v2}, Lfch;-><init>(I)V

    .line 21
    .line 22
    .line 23
    invoke-virtual {p0, v0, v1}, Lybv;->w(Lwqz;Ljava/util/concurrent/Executor;)Lybv;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    return-object p0
.end method

.method public final declared-synchronized j(ILukh;)Lycb;
    .locals 4

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Lgaf;->p:Lybv;

    .line 3
    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    invoke-virtual {v0}, Lxzq;->isDone()Z

    .line 7
    .line 8
    .line 9
    move-result v0

    .line 10
    if-nez v0, :cond_0

    .line 11
    .line 12
    iget v0, p0, Lgaf;->j:I

    .line 13
    .line 14
    if-ne v0, p1, :cond_0

    .line 15
    .line 16
    iget-object p1, p0, Lgaf;->p:Lybv;

    .line 17
    .line 18
    invoke-static {p1}, Lxku;->aj(Lycb;)Lycb;

    .line 19
    .line 20
    .line 21
    move-result-object p1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 22
    monitor-exit p0

    .line 23
    goto :goto_0

    .line 24
    :cond_0
    const/4 v0, 0x2

    .line 25
    :try_start_1
    iput v0, p0, Lgaf;->m:I

    .line 26
    .line 27
    iput p1, p0, Lgaf;->j:I

    .line 28
    .line 29
    iget-object v0, p0, Lgaf;->o:Lybv;

    .line 30
    .line 31
    new-instance v1, Lgab;

    .line 32
    .line 33
    const/4 v2, 0x4

    .line 34
    invoke-direct {v1, p0, v2}, Lgab;-><init>(Ljava/lang/Object;I)V

    .line 35
    .line 36
    .line 37
    iget-object v2, p0, Lgaf;->e:Lyce;

    .line 38
    .line 39
    invoke-virtual {v0, v1, v2}, Lybv;->x(Lyah;Ljava/util/concurrent/Executor;)Lybv;

    .line 40
    .line 41
    .line 42
    move-result-object v0

    .line 43
    new-instance v1, Lgae;

    .line 44
    .line 45
    const/4 v3, 0x0

    .line 46
    invoke-direct {v1, p0, p1, p2, v3}, Lgae;-><init>(Ljava/lang/Object;ILjava/lang/Object;I)V

    .line 47
    .line 48
    .line 49
    invoke-virtual {v0, v1, v2}, Lybv;->x(Lyah;Ljava/util/concurrent/Executor;)Lybv;

    .line 50
    .line 51
    .line 52
    move-result-object p1

    .line 53
    iput-object p1, p0, Lgaf;->p:Lybv;

    .line 54
    .line 55
    invoke-static {p1}, Lxku;->aj(Lycb;)Lycb;

    .line 56
    .line 57
    .line 58
    move-result-object p1
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 59
    monitor-exit p0

    .line 60
    :goto_0
    return-object p1

    .line 61
    :goto_1
    :try_start_2
    monitor-exit p0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 62
    throw p1

    .line 63
    :catchall_0
    move-exception p1

    .line 64
    goto :goto_1
.end method

.method public final k(Luhx;Lukc;I)Lycb;
    .locals 9

    .line 1
    sget-object v0, Lgaf;->a:Lxhg;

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
    const/16 v1, 0x167

    .line 10
    .line 11
    const-string v2, "MddSuperpacks.java"

    .line 12
    .line 13
    const-string v3, "com/google/android/apps/inputmethod/libs/dataservice/superpacks/mdd/MddSuperpacks"

    .line 14
    .line 15
    const-string v4, "removeDataAndRetry"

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
    iget-object v1, p0, Lgaf;->h:Ljava/lang/String;

    .line 24
    .line 25
    const-string v2, "Removing data and retrying sync for %s (retryCount=%d)"

    .line 26
    .line 27
    invoke-interface {v0, v2, v1, p3}, Lxhd;->G(Ljava/lang/String;Ljava/lang/Object;I)V

    .line 28
    .line 29
    .line 30
    iget-object v0, p0, Lgaf;->d:Lqbo;

    .line 31
    .line 32
    const/4 v2, 0x1

    .line 33
    invoke-virtual {v0, v1, v2}, Lqbo;->i(Ljava/lang/String;Z)Lycb;

    .line 34
    .line 35
    .line 36
    move-result-object v0

    .line 37
    invoke-static {v0}, Lybv;->v(Lycb;)Lybv;

    .line 38
    .line 39
    .line 40
    move-result-object v0

    .line 41
    new-instance v1, Lepm;

    .line 42
    .line 43
    const/16 v2, 0x11

    .line 44
    .line 45
    invoke-direct {v1, p0, v2}, Lepm;-><init>(Ljava/lang/Object;I)V

    .line 46
    .line 47
    .line 48
    iget-object v2, p0, Lgaf;->e:Lyce;

    .line 49
    .line 50
    invoke-virtual {v0, v1, v2}, Lybv;->x(Lyah;Ljava/util/concurrent/Executor;)Lybv;

    .line 51
    .line 52
    .line 53
    move-result-object v0

    .line 54
    new-instance v3, Lgac;

    .line 55
    .line 56
    const/4 v8, 0x1

    .line 57
    move-object v4, p0

    .line 58
    move-object v5, p1

    .line 59
    move-object v6, p2

    .line 60
    move v7, p3

    .line 61
    invoke-direct/range {v3 .. v8}, Lgac;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;II)V

    .line 62
    .line 63
    .line 64
    invoke-virtual {v0, v3, v2}, Lybv;->x(Lyah;Ljava/util/concurrent/Executor;)Lybv;

    .line 65
    .line 66
    .line 67
    move-result-object p0

    .line 68
    return-object p0
.end method

.method public final declared-synchronized l(Luhx;Lukc;I)Lycb;
    .locals 10

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    sget-object v0, Lgaf;->a:Lxhg;

    .line 3
    .line 4
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    check-cast v0, Lxhd;

    .line 9
    .line 10
    const-string v1, "com/google/android/apps/inputmethod/libs/dataservice/superpacks/mdd/MddSuperpacks"

    .line 11
    .line 12
    const-string v2, "syncInternal"

    .line 13
    .line 14
    const-string v3, "MddSuperpacks.java"

    .line 15
    .line 16
    const/16 v4, 0x111

    .line 17
    .line 18
    invoke-interface {v0, v1, v2, v4, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    check-cast v0, Lxhd;

    .line 23
    .line 24
    iget-object v1, p0, Lgaf;->c:Lfzt;

    .line 25
    .line 26
    const-string v2, "sync requested for %s"

    .line 27
    .line 28
    iget-object v1, v1, Lfzt;->a:Ljava/lang/String;

    .line 29
    .line 30
    invoke-interface {v0, v2, v1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 31
    .line 32
    .line 33
    const/4 v0, 0x3

    .line 34
    const/4 v2, 0x1

    .line 35
    const/4 v3, 0x0

    .line 36
    if-lt p3, v0, :cond_0

    .line 37
    .line 38
    :try_start_1
    new-instance p1, Ljava/lang/RuntimeException;

    .line 39
    .line 40
    sget-object p2, Ljava/util/Locale;->ENGLISH:Ljava/util/Locale;

    .line 41
    .line 42
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 43
    .line 44
    .line 45
    move-result-object p3

    .line 46
    const/4 v0, 0x2

    .line 47
    new-array v0, v0, [Ljava/lang/Object;

    .line 48
    .line 49
    aput-object p3, v0, v3

    .line 50
    .line 51
    aput-object v1, v0, v2

    .line 52
    .line 53
    const-string p3, "retried %d times for pack %s"

    .line 54
    .line 55
    invoke-static {p2, p3, v0}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 56
    .line 57
    .line 58
    move-result-object p2

    .line 59
    invoke-direct {p1, p2}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/String;)V

    .line 60
    .line 61
    .line 62
    invoke-static {p1}, Lxku;->ah(Ljava/lang/Throwable;)Lycb;

    .line 63
    .line 64
    .line 65
    move-result-object p1
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 66
    monitor-exit p0

    .line 67
    goto :goto_1

    .line 68
    :cond_0
    :try_start_2
    iget-object v0, p0, Lgaf;->n:Lybv;
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 69
    .line 70
    if-eqz v0, :cond_1

    .line 71
    .line 72
    :try_start_3
    invoke-virtual {v0, v3}, Lxzq;->cancel(Z)Z

    .line 73
    .line 74
    .line 75
    :cond_1
    if-nez p3, :cond_2

    .line 76
    .line 77
    iget-object v0, p0, Lgaf;->o:Lybv;
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 78
    .line 79
    goto :goto_0

    .line 80
    :catchall_0
    move-exception v0

    .line 81
    move-object p1, v0

    .line 82
    move-object v5, p0

    .line 83
    goto :goto_2

    .line 84
    :cond_2
    :try_start_4
    sget-object v0, Lnqi;->b:Lnqi;

    .line 85
    .line 86
    new-instance v1, Llai;

    .line 87
    .line 88
    invoke-direct {v1, v2}, Llai;-><init>(I)V

    .line 89
    .line 90
    .line 91
    sget-object v4, Ljava/util/concurrent/TimeUnit;->MINUTES:Ljava/util/concurrent/TimeUnit;

    .line 92
    .line 93
    const-wide/16 v5, 0x1

    .line 94
    .line 95
    invoke-interface {v0, v1, v5, v6, v4}, Lycf;->b(Ljava/util/concurrent/Callable;JLjava/util/concurrent/TimeUnit;)Lycd;

    .line 96
    .line 97
    .line 98
    move-result-object v0

    .line 99
    invoke-static {v0}, Lybv;->v(Lycb;)Lybv;

    .line 100
    .line 101
    .line 102
    move-result-object v0

    .line 103
    :goto_0
    new-instance v1, Lgab;

    .line 104
    .line 105
    invoke-direct {v1, p0, v2}, Lgab;-><init>(Ljava/lang/Object;I)V

    .line 106
    .line 107
    .line 108
    iget-object v2, p0, Lgaf;->e:Lyce;

    .line 109
    .line 110
    invoke-virtual {v0, v1, v2}, Lybv;->x(Lyah;Ljava/util/concurrent/Executor;)Lybv;

    .line 111
    .line 112
    .line 113
    move-result-object v0

    .line 114
    new-instance v1, Lfdi;

    .line 115
    .line 116
    const/16 v4, 0xd

    .line 117
    .line 118
    invoke-direct {v1, p0, v4}, Lfdi;-><init>(Ljava/lang/Object;I)V

    .line 119
    .line 120
    .line 121
    invoke-virtual {v0, v1, v2}, Lybv;->w(Lwqz;Ljava/util/concurrent/Executor;)Lybv;

    .line 122
    .line 123
    .line 124
    move-result-object v0

    .line 125
    new-instance v4, Lfnx;
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_1

    .line 126
    .line 127
    const/4 v8, 0x3

    .line 128
    const/4 v9, 0x0

    .line 129
    move-object v5, p0

    .line 130
    move-object v6, p1

    .line 131
    move-object v7, p2

    .line 132
    :try_start_5
    invoke-direct/range {v4 .. v9}, Lfnx;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[C)V

    .line 133
    .line 134
    .line 135
    invoke-virtual {v0, v4, v2}, Lybv;->x(Lyah;Ljava/util/concurrent/Executor;)Lybv;

    .line 136
    .line 137
    .line 138
    move-result-object p0

    .line 139
    new-instance p1, Lgab;

    .line 140
    .line 141
    invoke-direct {p1, v5, v3}, Lgab;-><init>(Ljava/lang/Object;I)V

    .line 142
    .line 143
    .line 144
    invoke-virtual {p0, p1, v2}, Lybv;->x(Lyah;Ljava/util/concurrent/Executor;)Lybv;

    .line 145
    .line 146
    .line 147
    move-result-object p0

    .line 148
    new-instance v4, Lgac;

    .line 149
    .line 150
    const/4 v9, 0x0

    .line 151
    move v8, p3

    .line 152
    invoke-direct/range {v4 .. v9}, Lgac;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;II)V

    .line 153
    .line 154
    .line 155
    invoke-virtual {p0, v4, v2}, Lybv;->x(Lyah;Ljava/util/concurrent/Executor;)Lybv;

    .line 156
    .line 157
    .line 158
    move-result-object p0

    .line 159
    new-instance v4, Lgac;

    .line 160
    .line 161
    const/4 v9, 0x2

    .line 162
    invoke-direct/range {v4 .. v9}, Lgac;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;II)V

    .line 163
    .line 164
    .line 165
    const-class p1, Ljava/lang/Exception;

    .line 166
    .line 167
    invoke-virtual {p0, p1, v4, v2}, Lybv;->u(Ljava/lang/Class;Lyah;Ljava/util/concurrent/Executor;)Lybv;

    .line 168
    .line 169
    .line 170
    move-result-object p0

    .line 171
    iput-object p0, v5, Lgaf;->n:Lybv;

    .line 172
    .line 173
    new-instance p1, Lfdy;

    .line 174
    .line 175
    const/16 p2, 0xe

    .line 176
    .line 177
    invoke-direct {p1, v5, p2}, Lfdy;-><init>(Lgaf;I)V

    .line 178
    .line 179
    .line 180
    invoke-static {p0, p1, v2}, Lxku;->au(Lycb;Lybn;Ljava/util/concurrent/Executor;)V

    .line 181
    .line 182
    .line 183
    iget-object p1, v5, Lgaf;->n:Lybv;
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_2

    .line 184
    .line 185
    monitor-exit v5

    .line 186
    :goto_1
    return-object p1

    .line 187
    :catchall_1
    move-exception v0

    .line 188
    move-object v5, p0

    .line 189
    move-object p1, v0

    .line 190
    :goto_2
    :try_start_6
    monitor-exit v5
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_2

    .line 191
    throw p1

    .line 192
    :catchall_2
    move-exception v0

    .line 193
    move-object p1, v0

    .line 194
    goto :goto_2
.end method

.method public final n(Ljava/io/File;)Ljava/lang/String;
    .locals 3

    .line 1
    invoke-virtual {p1}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    :goto_0
    invoke-virtual {p1}, Ljava/io/File;->getParentFile()Ljava/io/File;

    .line 6
    .line 7
    .line 8
    move-result-object p1

    .line 9
    if-eqz p1, :cond_0

    .line 10
    .line 11
    iget-object v1, p0, Lgaf;->h:Ljava/lang/String;

    .line 12
    .line 13
    invoke-virtual {p1}, Ljava/io/File;->getName()Ljava/lang/String;

    .line 14
    .line 15
    .line 16
    move-result-object v2

    .line 17
    invoke-virtual {v2, v1}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 18
    .line 19
    .line 20
    move-result v1

    .line 21
    if-eqz v1, :cond_1

    .line 22
    .line 23
    invoke-virtual {p1}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 28
    .line 29
    .line 30
    move-result-object p0

    .line 31
    const-string p1, "/"

    .line 32
    .line 33
    invoke-virtual {p0, p1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 34
    .line 35
    .line 36
    move-result-object v0

    .line 37
    :cond_0
    return-object v0

    .line 38
    :cond_1
    goto :goto_0
.end method
