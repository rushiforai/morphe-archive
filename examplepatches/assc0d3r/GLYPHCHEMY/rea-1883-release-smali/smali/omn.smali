.class public final Lomn;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lomy;


# static fields
.field public static final synthetic b:I

.field private static final c:[Lonp;


# instance fields
.field public final a:Ljava/lang/String;

.field private final d:Ljava/lang/Class;

.field private final e:Z

.field private volatile f:Lomw;

.field private final g:[Ljava/lang/Object;

.field private h:[Z

.field private i:Ljava/util/Map;

.field private j:Ljava/util/Map;

.field private k:Z

.field private l:Lomx;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    invoke-static {}, Lonp;->values()[Lonp;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    sput-object v0, Lomn;->c:[Lonp;

    .line 6
    .line 7
    return-void
.end method

.method public constructor <init>(Ljava/lang/String;Ljava/lang/Class;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lomn;->a:Ljava/lang/String;

    .line 5
    .line 6
    iput-object p2, p0, Lomn;->d:Ljava/lang/Class;

    .line 7
    .line 8
    invoke-virtual {p2}, Ljava/lang/Class;->isArray()Z

    .line 9
    .line 10
    .line 11
    move-result p1

    .line 12
    iput-boolean p1, p0, Lomn;->e:Z

    .line 13
    .line 14
    sget-object p1, Lomn;->c:[Lonp;

    .line 15
    .line 16
    array-length p1, p1

    .line 17
    invoke-static {p2, p1}, Ljava/lang/reflect/Array;->newInstance(Ljava/lang/Class;I)Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    move-result-object p1

    .line 21
    check-cast p1, [Ljava/lang/Object;

    .line 22
    .line 23
    iput-object p1, p0, Lomn;->g:[Ljava/lang/Object;

    .line 24
    .line 25
    return-void
.end method

.method static t(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 1

    .line 1
    instance-of v0, p0, [B

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    check-cast p0, [B

    .line 6
    .line 7
    sget-object v0, Lxnn;->d:Lxnn;

    .line 8
    .line 9
    invoke-virtual {v0, p0}, Lxnn;->j([B)Ljava/lang/String;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    :cond_0
    return-object p0
.end method

.method private final v(I)Z
    .locals 0

    .line 1
    iget-object p0, p0, Lomn;->h:[Z

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    aget-boolean p0, p0, p1

    .line 6
    .line 7
    if-eqz p0, :cond_0

    .line 8
    .line 9
    const/4 p0, 0x1

    .line 10
    goto :goto_0

    .line 11
    :cond_0
    const/4 p0, 0x0

    .line 12
    :goto_0
    return p0
.end method

.method private static w(I)Z
    .locals 1

    .line 1
    const/4 v0, 0x3

    .line 2
    if-eq p0, v0, :cond_0

    .line 3
    .line 4
    const/4 v0, 0x2

    .line 5
    if-eq p0, v0, :cond_0

    .line 6
    .line 7
    const/4 p0, 0x0

    .line 8
    goto :goto_0

    .line 9
    :cond_0
    const/4 p0, 0x1

    .line 10
    :goto_0
    return p0
.end method

.method private final x()Z
    .locals 10

    .line 1
    iget-object v0, p0, Lomn;->f:Lomw;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const/4 v2, -0x1

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    iget-object v3, v0, Lomw;->a:Ljava/lang/Object;

    .line 8
    .line 9
    iget v4, v0, Lomw;->b:I

    .line 10
    .line 11
    goto :goto_0

    .line 12
    :cond_0
    move-object v3, v1

    .line 13
    move v4, v2

    .line 14
    :goto_0
    sget-object v5, Lomn;->c:[Lonp;

    .line 15
    .line 16
    array-length v6, v5

    .line 17
    add-int/2addr v6, v2

    .line 18
    :goto_1
    if-ltz v6, :cond_2

    .line 19
    .line 20
    aget-object v7, v5, v6

    .line 21
    .line 22
    iget v7, v7, Lonp;->h:I

    .line 23
    .line 24
    iget-object v8, p0, Lomn;->g:[Ljava/lang/Object;

    .line 25
    .line 26
    aget-object v8, v8, v7

    .line 27
    .line 28
    if-eqz v8, :cond_1

    .line 29
    .line 30
    invoke-direct {p0, v7}, Lomn;->v(I)Z

    .line 31
    .line 32
    .line 33
    move-result v9

    .line 34
    if-eqz v9, :cond_3

    .line 35
    .line 36
    :cond_1
    add-int/lit8 v6, v6, -0x1

    .line 37
    .line 38
    goto :goto_1

    .line 39
    :cond_2
    move-object v8, v1

    .line 40
    move v7, v2

    .line 41
    :cond_3
    const/4 v5, 0x1

    .line 42
    const/4 v6, 0x0

    .line 43
    if-eqz v0, :cond_7

    .line 44
    .line 45
    if-ne v3, v8, :cond_4

    .line 46
    .line 47
    move v0, v5

    .line 48
    goto :goto_2

    .line 49
    :cond_4
    if-nez v8, :cond_5

    .line 50
    .line 51
    move v0, v6

    .line 52
    goto :goto_2

    .line 53
    :cond_5
    iget-boolean v0, p0, Lomn;->e:Z

    .line 54
    .line 55
    if-eqz v0, :cond_6

    .line 56
    .line 57
    invoke-static {v3, v8}, Lj$/util/Objects;->deepEquals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 58
    .line 59
    .line 60
    move-result v0

    .line 61
    goto :goto_2

    .line 62
    :cond_6
    invoke-virtual {v3, v8}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 63
    .line 64
    .line 65
    move-result v0

    .line 66
    :goto_2
    if-ne v4, v7, :cond_8

    .line 67
    .line 68
    if-nez v0, :cond_a

    .line 69
    .line 70
    goto :goto_3

    .line 71
    :cond_7
    move v0, v6

    .line 72
    :cond_8
    :goto_3
    if-nez v8, :cond_9

    .line 73
    .line 74
    iput-object v1, p0, Lomn;->f:Lomw;

    .line 75
    .line 76
    goto :goto_4

    .line 77
    :cond_9
    new-instance v1, Lomw;

    .line 78
    .line 79
    invoke-direct {v1, v8, v7}, Lomw;-><init>(Ljava/lang/Object;I)V

    .line 80
    .line 81
    .line 82
    iput-object v1, p0, Lomn;->f:Lomw;

    .line 83
    .line 84
    if-eq v4, v2, :cond_a

    .line 85
    .line 86
    if-eqz v0, :cond_b

    .line 87
    .line 88
    invoke-static {v4}, Lomn;->w(I)Z

    .line 89
    .line 90
    .line 91
    move-result p0

    .line 92
    if-nez p0, :cond_b

    .line 93
    .line 94
    invoke-static {v7}, Lomn;->w(I)Z

    .line 95
    .line 96
    .line 97
    move-result p0

    .line 98
    if-nez p0, :cond_b

    .line 99
    .line 100
    :cond_a
    :goto_4
    move v5, v6

    .line 101
    :cond_b
    return v5
.end method


# virtual methods
.method public final a()I
    .locals 2

    .line 1
    iget-object v0, p0, Lomn;->f:Lomw;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget p0, v0, Lomw;->b:I

    .line 6
    .line 7
    return p0

    .line 8
    :cond_0
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 9
    .line 10
    invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 11
    .line 12
    .line 13
    move-result-object p0

    .line 14
    const-string v1, "Invalid flag: "

    .line 15
    .line 16
    invoke-virtual {v1, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    invoke-direct {v0, p0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 21
    .line 22
    .line 23
    throw v0
.end method

.method public final declared-synchronized b()Lonq;
    .locals 7

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    sget-object v0, Lonq;->a:Lonq;

    .line 3
    .line 4
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    invoke-virtual {v0}, Laawz;->O()V

    .line 9
    .line 10
    .line 11
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 12
    .line 13
    check-cast v1, Lonq;

    .line 14
    .line 15
    iget-object v2, p0, Lomn;->a:Ljava/lang/String;

    .line 16
    .line 17
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    iget v3, v1, Lonq;->b:I

    .line 21
    .line 22
    or-int/lit8 v3, v3, 0x1

    .line 23
    .line 24
    iput v3, v1, Lonq;->b:I

    .line 25
    .line 26
    iput-object v2, v1, Lonq;->c:Ljava/lang/String;

    .line 27
    .line 28
    iget-object v1, p0, Lomn;->f:Lomw;

    .line 29
    .line 30
    if-eqz v1, :cond_0

    .line 31
    .line 32
    sget-object v2, Lonu;->a:Lonu;

    .line 33
    .line 34
    iget-object v1, v1, Lomw;->a:Ljava/lang/Object;

    .line 35
    .line 36
    invoke-static {v1}, Lonu;->a(Ljava/lang/Object;)Lonr;

    .line 37
    .line 38
    .line 39
    move-result-object v1

    .line 40
    if-eqz v1, :cond_0

    .line 41
    .line 42
    invoke-virtual {v0}, Laawz;->O()V

    .line 43
    .line 44
    .line 45
    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 46
    .line 47
    check-cast v2, Lonq;

    .line 48
    .line 49
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 50
    .line 51
    .line 52
    iput-object v1, v2, Lonq;->d:Lonr;

    .line 53
    .line 54
    iget v1, v2, Lonq;->b:I

    .line 55
    .line 56
    or-int/lit8 v1, v1, 0x2

    .line 57
    .line 58
    iput v1, v2, Lonq;->b:I

    .line 59
    .line 60
    :cond_0
    sget-object v1, Lomn;->c:[Lonp;

    .line 61
    .line 62
    array-length v2, v1

    .line 63
    const/4 v3, 0x0

    .line 64
    move v4, v3

    .line 65
    :goto_0
    if-ge v4, v2, :cond_2

    .line 66
    .line 67
    aget-object v5, v1, v4

    .line 68
    .line 69
    sget-object v6, Lonu;->a:Lonu;

    .line 70
    .line 71
    invoke-virtual {p0, v5, v3}, Lomn;->f(Lonp;Z)Ljava/lang/Object;

    .line 72
    .line 73
    .line 74
    move-result-object v6

    .line 75
    invoke-static {v6}, Lonu;->a(Ljava/lang/Object;)Lonr;

    .line 76
    .line 77
    .line 78
    move-result-object v6

    .line 79
    if-eqz v6, :cond_1

    .line 80
    .line 81
    iget v5, v5, Lonp;->h:I

    .line 82
    .line 83
    invoke-virtual {v0, v5, v6}, Laawz;->ay(ILonr;)V

    .line 84
    .line 85
    .line 86
    :cond_1
    add-int/lit8 v4, v4, 0x1

    .line 87
    .line 88
    goto :goto_0

    .line 89
    :cond_2
    iget-object v2, p0, Lomn;->h:[Z

    .line 90
    .line 91
    if-eqz v2, :cond_5

    .line 92
    .line 93
    :goto_1
    iget-object v2, p0, Lomn;->h:[Z

    .line 94
    .line 95
    array-length v4, v2

    .line 96
    if-ge v3, v4, :cond_5

    .line 97
    .line 98
    aget-boolean v2, v2, v3

    .line 99
    .line 100
    if-eqz v2, :cond_4

    .line 101
    .line 102
    aget-object v2, v1, v3

    .line 103
    .line 104
    invoke-virtual {v0}, Laawz;->O()V

    .line 105
    .line 106
    .line 107
    iget-object v4, v0, Laawz;->b:Laaxe;

    .line 108
    .line 109
    check-cast v4, Lonq;

    .line 110
    .line 111
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 112
    .line 113
    .line 114
    iget-object v5, v4, Lonq;->f:Laaxl;

    .line 115
    .line 116
    invoke-interface {v5}, Laaxl;->c()Z

    .line 117
    .line 118
    .line 119
    move-result v6

    .line 120
    if-nez v6, :cond_3

    .line 121
    .line 122
    invoke-static {v5}, Laaxe;->C(Laaxl;)Laaxl;

    .line 123
    .line 124
    .line 125
    move-result-object v5

    .line 126
    iput-object v5, v4, Lonq;->f:Laaxl;

    .line 127
    .line 128
    :cond_3
    iget-object v4, v4, Lonq;->f:Laaxl;

    .line 129
    .line 130
    iget v2, v2, Lonp;->h:I

    .line 131
    .line 132
    invoke-interface {v4, v2}, Laaxl;->g(I)V

    .line 133
    .line 134
    .line 135
    :cond_4
    add-int/lit8 v3, v3, 0x1

    .line 136
    .line 137
    goto :goto_1

    .line 138
    :cond_5
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 139
    .line 140
    .line 141
    move-result-object v0

    .line 142
    check-cast v0, Lonq;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 143
    .line 144
    monitor-exit p0

    .line 145
    return-object v0

    .line 146
    :goto_2
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 147
    throw v0

    .line 148
    :catchall_0
    move-exception v0

    .line 149
    goto :goto_2
.end method

.method public final c()Ljava/lang/Class;
    .locals 0

    .line 1
    iget-object p0, p0, Lomn;->d:Ljava/lang/Class;

    .line 2
    .line 3
    return-object p0
.end method

.method public final d()Ljava/lang/Object;
    .locals 2

    .line 1
    sget-object v0, Lonp;->a:Lonp;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-virtual {p0, v0, v1}, Lomn;->f(Lonp;Z)Ljava/lang/Object;

    .line 5
    .line 6
    .line 7
    move-result-object p0

    .line 8
    return-object p0
.end method

.method public final e()Ljava/lang/Object;
    .locals 2

    .line 1
    sget-object v0, Lonp;->f:Lonp;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-virtual {p0, v0, v1}, Lomn;->f(Lonp;Z)Ljava/lang/Object;

    .line 5
    .line 6
    .line 7
    move-result-object p0

    .line 8
    return-object p0
.end method

.method public final declared-synchronized f(Lonp;Z)Ljava/lang/Object;
    .locals 0

    .line 1
    monitor-enter p0

    .line 2
    if-eqz p2, :cond_0

    .line 3
    .line 4
    :try_start_0
    iget p2, p1, Lonp;->h:I

    .line 5
    .line 6
    invoke-direct {p0, p2}, Lomn;->v(I)Z

    .line 7
    .line 8
    .line 9
    move-result p2
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 10
    if-eqz p2, :cond_0

    .line 11
    .line 12
    monitor-exit p0

    .line 13
    const/4 p0, 0x0

    .line 14
    goto :goto_0

    .line 15
    :cond_0
    :try_start_1
    iget-object p2, p0, Lomn;->g:[Ljava/lang/Object;

    .line 16
    .line 17
    iget p1, p1, Lonp;->h:I

    .line 18
    .line 19
    aget-object p1, p2, p1
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 20
    .line 21
    monitor-exit p0

    .line 22
    move-object p0, p1

    .line 23
    :goto_0
    return-object p0

    .line 24
    :goto_1
    :try_start_2
    monitor-exit p0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 25
    throw p1

    .line 26
    :catchall_0
    move-exception p1

    .line 27
    goto :goto_1
.end method

.method public final g()Ljava/lang/Object;
    .locals 2

    .line 1
    iget-object v0, p0, Lomn;->f:Lomw;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object p0, v0, Lomw;->a:Ljava/lang/Object;

    .line 6
    .line 7
    return-object p0

    .line 8
    :cond_0
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 9
    .line 10
    invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 11
    .line 12
    .line 13
    move-result-object p0

    .line 14
    const-string v1, "Invalid flag: "

    .line 15
    .line 16
    invoke-virtual {v1, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    invoke-direct {v0, p0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 21
    .line 22
    .line 23
    throw v0
.end method

.method public final h()Ljava/lang/String;
    .locals 0

    .line 1
    iget-object p0, p0, Lomn;->a:Ljava/lang/String;

    .line 2
    .line 3
    return-object p0
.end method

.method public final declared-synchronized i(Lomf;)V
    .locals 1

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    sget-object v0, Lnqi;->b:Lnqi;

    .line 3
    .line 4
    invoke-virtual {p0, p1, v0}, Lomn;->j(Lomf;Ljava/util/concurrent/Executor;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 5
    .line 6
    .line 7
    monitor-exit p0

    .line 8
    return-void

    .line 9
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 10
    throw p1

    .line 11
    :catchall_0
    move-exception p1

    .line 12
    goto :goto_0
.end method

.method public final declared-synchronized j(Lomf;Ljava/util/concurrent/Executor;)V
    .locals 1

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Lomn;->i:Ljava/util/Map;

    .line 3
    .line 4
    if-nez v0, :cond_0

    .line 5
    .line 6
    new-instance v0, Ljava/util/WeakHashMap;

    .line 7
    .line 8
    invoke-direct {v0}, Ljava/util/WeakHashMap;-><init>()V

    .line 9
    .line 10
    .line 11
    iput-object v0, p0, Lomn;->i:Ljava/util/Map;

    .line 12
    .line 13
    :cond_0
    iget-object v0, p0, Lomn;->i:Ljava/util/Map;

    .line 14
    .line 15
    invoke-interface {v0, p1, p2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 16
    .line 17
    .line 18
    iget-object p2, p0, Lomn;->j:Ljava/util/Map;

    .line 19
    .line 20
    if-nez p2, :cond_1

    .line 21
    .line 22
    new-instance p2, Ljava/util/WeakHashMap;

    .line 23
    .line 24
    invoke-direct {p2}, Ljava/util/WeakHashMap;-><init>()V

    .line 25
    .line 26
    .line 27
    iput-object p2, p0, Lomn;->j:Ljava/util/Map;

    .line 28
    .line 29
    :cond_1
    iget-object p2, p0, Lomn;->j:Ljava/util/Map;

    .line 30
    .line 31
    new-instance v0, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 32
    .line 33
    invoke-direct {v0}, Ljava/util/concurrent/atomic/AtomicBoolean;-><init>()V

    .line 34
    .line 35
    .line 36
    invoke-interface {p2, p1, v0}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 37
    .line 38
    .line 39
    monitor-exit p0

    .line 40
    return-void

    .line 41
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 42
    throw p1

    .line 43
    :catchall_0
    move-exception p1

    .line 44
    goto :goto_0
.end method

.method public final declared-synchronized k(Lomf;)V
    .locals 2

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Lomn;->i:Ljava/util/Map;

    .line 3
    .line 4
    const/4 v1, 0x0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-interface {v0, p1}, Ljava/util/Map;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    iget-object v0, p0, Lomn;->i:Ljava/util/Map;

    .line 11
    .line 12
    invoke-interface {v0}, Ljava/util/Map;->isEmpty()Z

    .line 13
    .line 14
    .line 15
    move-result v0

    .line 16
    if-eqz v0, :cond_0

    .line 17
    .line 18
    iput-object v1, p0, Lomn;->i:Ljava/util/Map;

    .line 19
    .line 20
    :cond_0
    iget-object v0, p0, Lomn;->j:Ljava/util/Map;

    .line 21
    .line 22
    if-eqz v0, :cond_2

    .line 23
    .line 24
    invoke-interface {v0, p1}, Ljava/util/Map;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 25
    .line 26
    .line 27
    move-result-object p1

    .line 28
    check-cast p1, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 29
    .line 30
    iget-object v0, p0, Lomn;->j:Ljava/util/Map;

    .line 31
    .line 32
    invoke-interface {v0}, Ljava/util/Map;->isEmpty()Z

    .line 33
    .line 34
    .line 35
    move-result v0

    .line 36
    if-eqz v0, :cond_1

    .line 37
    .line 38
    iput-object v1, p0, Lomn;->j:Ljava/util/Map;

    .line 39
    .line 40
    :cond_1
    if-eqz p1, :cond_2

    .line 41
    .line 42
    const/4 v0, 0x1

    .line 43
    invoke-virtual {p1, v0}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 44
    .line 45
    .line 46
    :cond_2
    monitor-exit p0

    .line 47
    return-void

    .line 48
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 49
    throw p1

    .line 50
    :catchall_0
    move-exception p1

    .line 51
    goto :goto_0
.end method

.method public final l(Lonp;)Z
    .locals 2

    .line 1
    sget-object v0, Lonp;->a:Lonp;

    .line 2
    .line 3
    if-eq p1, v0, :cond_2

    .line 4
    .line 5
    monitor-enter p0

    .line 6
    :try_start_0
    iget-object v0, p0, Lomn;->g:[Ljava/lang/Object;

    .line 7
    .line 8
    iget p1, p1, Lonp;->h:I

    .line 9
    .line 10
    aget-object v1, v0, p1

    .line 11
    .line 12
    if-nez v1, :cond_0

    .line 13
    .line 14
    monitor-exit p0

    .line 15
    const/4 p0, 0x0

    .line 16
    goto :goto_0

    .line 17
    :cond_0
    const/4 v1, 0x0

    .line 18
    aput-object v1, v0, p1

    .line 19
    .line 20
    invoke-direct {p0}, Lomn;->x()Z

    .line 21
    .line 22
    .line 23
    move-result p1

    .line 24
    monitor-exit p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 25
    if-eqz p1, :cond_1

    .line 26
    .line 27
    invoke-virtual {p0}, Lomn;->u()V

    .line 28
    .line 29
    .line 30
    :cond_1
    move p0, p1

    .line 31
    :goto_0
    return p0

    .line 32
    :goto_1
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 33
    throw p1

    .line 34
    :catchall_0
    move-exception p1

    .line 35
    goto :goto_1

    .line 36
    :cond_2
    iget-object p0, p0, Lomn;->a:Ljava/lang/String;

    .line 37
    .line 38
    new-instance p1, Ljava/lang/IllegalStateException;

    .line 39
    .line 40
    new-instance v0, Ljava/lang/StringBuilder;

    .line 41
    .line 42
    const-string v1, "Clearing default value is disallowed ["

    .line 43
    .line 44
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 45
    .line 46
    .line 47
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 48
    .line 49
    .line 50
    const-string p0, "]."

    .line 51
    .line 52
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 53
    .line 54
    .line 55
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 56
    .line 57
    .line 58
    move-result-object p0

    .line 59
    invoke-direct {p1, p0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 60
    .line 61
    .line 62
    throw p1
.end method

.method public final m()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lomn;->f:Lomw;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    const/4 p0, 0x1

    .line 6
    goto :goto_0

    .line 7
    :cond_0
    const/4 p0, 0x0

    .line 8
    :goto_0
    return p0
.end method

.method public final n(Ljava/lang/Object;Z)Z
    .locals 5

    .line 1
    const-string v0, "Flag ["

    .line 2
    .line 3
    const-string v1, "Resetting default value is disallowed ["

    .line 4
    .line 5
    sget-object v2, Lonp;->a:Lonp;

    .line 6
    .line 7
    iget v2, v2, Lonp;->h:I

    .line 8
    .line 9
    monitor-enter p0

    .line 10
    :try_start_0
    iget-object v3, p0, Lomn;->g:[Ljava/lang/Object;

    .line 11
    .line 12
    aget-object v4, v3, v2

    .line 13
    .line 14
    if-eqz v4, :cond_3

    .line 15
    .line 16
    invoke-static {v4, p1}, Lj$/util/Objects;->deepEquals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 17
    .line 18
    .line 19
    move-result p1

    .line 20
    if-eqz p1, :cond_2

    .line 21
    .line 22
    const/4 p1, 0x0

    .line 23
    if-nez p2, :cond_1

    .line 24
    .line 25
    iget-boolean p2, p0, Lomn;->k:Z

    .line 26
    .line 27
    if-eqz p2, :cond_0

    .line 28
    .line 29
    iput-boolean p1, p0, Lomn;->k:Z

    .line 30
    .line 31
    goto :goto_0

    .line 32
    :cond_0
    new-instance p1, Ljava/lang/IllegalStateException;

    .line 33
    .line 34
    iget-object p2, p0, Lomn;->a:Ljava/lang/String;

    .line 35
    .line 36
    new-instance v1, Ljava/lang/StringBuilder;

    .line 37
    .line 38
    invoke-direct {v1, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 39
    .line 40
    .line 41
    invoke-virtual {v1, p2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 42
    .line 43
    .line 44
    const-string p2, "] was already created."

    .line 45
    .line 46
    invoke-virtual {v1, p2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 47
    .line 48
    .line 49
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 50
    .line 51
    .line 52
    move-result-object p2

    .line 53
    invoke-direct {p1, p2}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 54
    .line 55
    .line 56
    throw p1

    .line 57
    :cond_1
    :goto_0
    monitor-exit p0

    .line 58
    goto :goto_1

    .line 59
    :cond_2
    new-instance p1, Ljava/lang/IllegalStateException;

    .line 60
    .line 61
    iget-object p2, p0, Lomn;->a:Ljava/lang/String;

    .line 62
    .line 63
    new-instance v0, Ljava/lang/StringBuilder;

    .line 64
    .line 65
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 66
    .line 67
    .line 68
    invoke-virtual {v0, p2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 69
    .line 70
    .line 71
    const-string p2, "]."

    .line 72
    .line 73
    invoke-virtual {v0, p2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 74
    .line 75
    .line 76
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 77
    .line 78
    .line 79
    move-result-object p2

    .line 80
    invoke-direct {p1, p2}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 81
    .line 82
    .line 83
    throw p1

    .line 84
    :cond_3
    aput-object p1, v3, v2

    .line 85
    .line 86
    if-eqz p2, :cond_4

    .line 87
    .line 88
    const/4 p1, 0x1

    .line 89
    iput-boolean p1, p0, Lomn;->k:Z

    .line 90
    .line 91
    :cond_4
    invoke-direct {p0}, Lomn;->x()Z

    .line 92
    .line 93
    .line 94
    move-result p1

    .line 95
    monitor-exit p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 96
    if-eqz p1, :cond_5

    .line 97
    .line 98
    invoke-virtual {p0}, Lomn;->u()V

    .line 99
    .line 100
    .line 101
    :cond_5
    :goto_1
    return p1

    .line 102
    :goto_2
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 103
    throw p1

    .line 104
    :catchall_0
    move-exception p1

    .line 105
    goto :goto_2
.end method

.method public final o(Lonp;Z)Z
    .locals 3

    .line 1
    sget-object v0, Lonp;->a:Lonp;

    .line 2
    .line 3
    if-eq p1, v0, :cond_5

    .line 4
    .line 5
    monitor-enter p0

    .line 6
    :try_start_0
    iget-object v0, p0, Lomn;->h:[Z

    .line 7
    .line 8
    const/4 v1, 0x0

    .line 9
    if-eqz p2, :cond_1

    .line 10
    .line 11
    if-nez v0, :cond_0

    .line 12
    .line 13
    sget-object p2, Lomn;->c:[Lonp;

    .line 14
    .line 15
    array-length p2, p2

    .line 16
    new-array p2, p2, [Z

    .line 17
    .line 18
    iput-object p2, p0, Lomn;->h:[Z

    .line 19
    .line 20
    move-object v0, p2

    .line 21
    :cond_0
    iget p2, p1, Lonp;->h:I

    .line 22
    .line 23
    const/4 v2, 0x1

    .line 24
    aput-boolean v2, v0, p2

    .line 25
    .line 26
    goto :goto_0

    .line 27
    :cond_1
    if-eqz v0, :cond_2

    .line 28
    .line 29
    iget p2, p1, Lonp;->h:I

    .line 30
    .line 31
    aput-boolean v1, v0, p2

    .line 32
    .line 33
    :cond_2
    :goto_0
    iget-object p2, p0, Lomn;->g:[Ljava/lang/Object;

    .line 34
    .line 35
    iget p1, p1, Lonp;->h:I

    .line 36
    .line 37
    aget-object p1, p2, p1

    .line 38
    .line 39
    if-eqz p1, :cond_3

    .line 40
    .line 41
    if-eqz v0, :cond_3

    .line 42
    .line 43
    invoke-direct {p0}, Lomn;->x()Z

    .line 44
    .line 45
    .line 46
    move-result v1

    .line 47
    monitor-exit p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 48
    if-eqz v1, :cond_4

    .line 49
    .line 50
    invoke-virtual {p0}, Lomn;->u()V

    .line 51
    .line 52
    .line 53
    goto :goto_1

    .line 54
    :cond_3
    :try_start_1
    monitor-exit p0

    .line 55
    :cond_4
    :goto_1
    return v1

    .line 56
    :goto_2
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 57
    throw p1

    .line 58
    :catchall_0
    move-exception p1

    .line 59
    goto :goto_2

    .line 60
    :cond_5
    iget-object p0, p0, Lomn;->a:Ljava/lang/String;

    .line 61
    .line 62
    new-instance p1, Ljava/lang/IllegalStateException;

    .line 63
    .line 64
    new-instance p2, Ljava/lang/StringBuilder;

    .line 65
    .line 66
    const-string v0, "Ignoring default value is disallowed ["

    .line 67
    .line 68
    invoke-direct {p2, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 69
    .line 70
    .line 71
    invoke-virtual {p2, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 72
    .line 73
    .line 74
    const-string p0, "]."

    .line 75
    .line 76
    invoke-virtual {p2, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 77
    .line 78
    .line 79
    invoke-virtual {p2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 80
    .line 81
    .line 82
    move-result-object p0

    .line 83
    invoke-direct {p1, p0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 84
    .line 85
    .line 86
    throw p1
.end method

.method public final p(Lonp;Ljava/lang/Object;)Z
    .locals 0

    .line 1
    invoke-virtual {p0, p1, p2}, Lomn;->q(Lonp;Ljava/lang/Object;)Z

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    return p0
.end method

.method public final q(Lonp;Ljava/lang/Object;)Z
    .locals 1

    .line 1
    sget-object v0, Lonp;->a:Lonp;

    .line 2
    .line 3
    if-ne p1, v0, :cond_0

    .line 4
    .line 5
    const/4 p1, 0x0

    .line 6
    invoke-virtual {p0, p2, p1}, Lomn;->n(Ljava/lang/Object;Z)Z

    .line 7
    .line 8
    .line 9
    move-result p0

    .line 10
    goto :goto_0

    .line 11
    :cond_0
    monitor-enter p0

    .line 12
    :try_start_0
    iget-object v0, p0, Lomn;->g:[Ljava/lang/Object;

    .line 13
    .line 14
    iget p1, p1, Lonp;->h:I

    .line 15
    .line 16
    aput-object p2, v0, p1

    .line 17
    .line 18
    invoke-direct {p0}, Lomn;->x()Z

    .line 19
    .line 20
    .line 21
    move-result p1

    .line 22
    monitor-exit p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 23
    if-eqz p1, :cond_1

    .line 24
    .line 25
    invoke-virtual {p0}, Lomn;->u()V

    .line 26
    .line 27
    .line 28
    :cond_1
    move p0, p1

    .line 29
    :goto_0
    return p0

    .line 30
    :goto_1
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 31
    throw p1

    .line 32
    :catchall_0
    move-exception p1

    .line 33
    goto :goto_1
.end method

.method public final r()V
    .locals 2

    .line 1
    sget-object v0, Lonp;->f:Lonp;

    .line 2
    .line 3
    invoke-virtual {p0, v0}, Lomn;->l(Lonp;)Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    sget-object v0, Lomq;->a:Lomq;

    .line 10
    .line 11
    new-instance v1, Lxev;

    .line 12
    .line 13
    invoke-direct {v1, p0}, Lxev;-><init>(Ljava/lang/Object;)V

    .line 14
    .line 15
    .line 16
    invoke-virtual {v0, v1}, Lomq;->l(Ljava/util/Set;)V

    .line 17
    .line 18
    .line 19
    :cond_0
    return-void
.end method

.method public final s(Ljava/lang/Object;)V
    .locals 1

    .line 1
    sget-object v0, Lomk;->a:Lomh;

    .line 2
    .line 3
    sget-object v0, Lonp;->f:Lonp;

    .line 4
    .line 5
    invoke-virtual {p0, v0, p1}, Lomn;->q(Lonp;Ljava/lang/Object;)Z

    .line 6
    .line 7
    .line 8
    move-result p1

    .line 9
    if-eqz p1, :cond_0

    .line 10
    .line 11
    sget-object p1, Lomq;->a:Lomq;

    .line 12
    .line 13
    new-instance v0, Lxev;

    .line 14
    .line 15
    invoke-direct {v0, p0}, Lxev;-><init>(Ljava/lang/Object;)V

    .line 16
    .line 17
    .line 18
    invoke-virtual {p1, v0}, Lomq;->l(Ljava/util/Set;)V

    .line 19
    .line 20
    .line 21
    :cond_0
    return-void
.end method

.method public final declared-synchronized toString()Ljava/lang/String;
    .locals 6

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Lomn;->d:Ljava/lang/Class;

    .line 3
    .line 4
    invoke-virtual {v0}, Ljava/lang/Class;->getSimpleName()Ljava/lang/String;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    iget-object v1, p0, Lomn;->f:Lomw;

    .line 9
    .line 10
    new-instance v2, Lwrj;

    .line 11
    .line 12
    iget-object v3, p0, Lomn;->a:Ljava/lang/String;

    .line 13
    .line 14
    invoke-direct {v2, v3}, Lwrj;-><init>(Ljava/lang/String;)V

    .line 15
    .line 16
    .line 17
    const-string v3, "type"

    .line 18
    .line 19
    invoke-virtual {v2, v3, v0}, Lwrj;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 20
    .line 21
    .line 22
    if-eqz v1, :cond_0

    .line 23
    .line 24
    iget-object v0, v1, Lomw;->a:Ljava/lang/Object;

    .line 25
    .line 26
    invoke-static {v0}, Lomn;->t(Ljava/lang/Object;)Ljava/lang/Object;

    .line 27
    .line 28
    .line 29
    move-result-object v0

    .line 30
    goto :goto_0

    .line 31
    :cond_0
    const/4 v0, 0x0

    .line 32
    :goto_0
    const-string v1, "finalValue"

    .line 33
    .line 34
    invoke-virtual {v2, v1, v0}, Lwrj;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 35
    .line 36
    .line 37
    sget-object v0, Lomn;->c:[Lonp;

    .line 38
    .line 39
    array-length v1, v0

    .line 40
    const/4 v3, 0x0

    .line 41
    :goto_1
    if-ge v3, v1, :cond_2

    .line 42
    .line 43
    aget-object v4, v0, v3

    .line 44
    .line 45
    const/4 v5, 0x1

    .line 46
    invoke-virtual {p0, v4, v5}, Lomn;->f(Lonp;Z)Ljava/lang/Object;

    .line 47
    .line 48
    .line 49
    move-result-object v5

    .line 50
    if-eqz v5, :cond_1

    .line 51
    .line 52
    invoke-virtual {v4}, Lonp;->name()Ljava/lang/String;

    .line 53
    .line 54
    .line 55
    move-result-object v4

    .line 56
    invoke-static {v5}, Lomn;->t(Ljava/lang/Object;)Ljava/lang/Object;

    .line 57
    .line 58
    .line 59
    move-result-object v5

    .line 60
    invoke-virtual {v2, v4, v5}, Lwrj;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 61
    .line 62
    .line 63
    :cond_1
    add-int/lit8 v3, v3, 0x1

    .line 64
    .line 65
    goto :goto_1

    .line 66
    :cond_2
    invoke-virtual {v2}, Lwrj;->toString()Ljava/lang/String;

    .line 67
    .line 68
    .line 69
    move-result-object v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 70
    monitor-exit p0

    .line 71
    return-object v0

    .line 72
    :goto_2
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 73
    throw v0

    .line 74
    :catchall_0
    move-exception v0

    .line 75
    goto :goto_2
.end method

.method final u()V
    .locals 5

    .line 1
    new-instance v0, Lazo;

    .line 2
    .line 3
    invoke-direct {v0}, Lazo;-><init>()V

    .line 4
    .line 5
    .line 6
    monitor-enter p0

    .line 7
    :try_start_0
    iget-object v1, p0, Lomn;->i:Ljava/util/Map;

    .line 8
    .line 9
    if-eqz v1, :cond_0

    .line 10
    .line 11
    iget-object v2, p0, Lomn;->j:Ljava/util/Map;

    .line 12
    .line 13
    if-eqz v2, :cond_0

    .line 14
    .line 15
    new-instance v3, Lomo;

    .line 16
    .line 17
    const/4 v4, 0x1

    .line 18
    invoke-direct {v3, v2, v0, v4}, Lomo;-><init>(Ljava/util/Map;Lazo;I)V

    .line 19
    .line 20
    .line 21
    invoke-static {v1, v3}, Lj$/util/Map$-EL;->forEach(Ljava/util/Map;Ljava/util/function/BiConsumer;)V

    .line 22
    .line 23
    .line 24
    :cond_0
    monitor-exit p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 25
    new-instance v1, Liqn;

    .line 26
    .line 27
    const/4 v2, 0x7

    .line 28
    invoke-direct {v1, p0, v2}, Liqn;-><init>(Ljava/lang/Object;I)V

    .line 29
    .line 30
    .line 31
    invoke-static {v0, v1}, Lj$/util/Map$-EL;->forEach(Ljava/util/Map;Ljava/util/function/BiConsumer;)V

    .line 32
    .line 33
    .line 34
    return-void

    .line 35
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 36
    throw v0

    .line 37
    :catchall_0
    move-exception v0

    .line 38
    goto :goto_0
.end method
