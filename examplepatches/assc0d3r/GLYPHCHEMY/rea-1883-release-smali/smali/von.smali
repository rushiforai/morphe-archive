.class public final Lvon;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Ljava/lang/Object;

.field public final b:Ljava/lang/Object;

.field public final c:Ljava/lang/Object;

.field public final d:Ljava/lang/Object;

.field public final e:Ljava/lang/Object;

.field public final f:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Labug;Labug;Labug;Labug;Labug;Labug;)V
    .locals 0

    .line 78
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lvon;->d:Ljava/lang/Object;

    iput-object p2, p0, Lvon;->b:Ljava/lang/Object;

    iput-object p3, p0, Lvon;->f:Ljava/lang/Object;

    iput-object p4, p0, Lvon;->e:Ljava/lang/Object;

    iput-object p5, p0, Lvon;->c:Ljava/lang/Object;

    iput-object p6, p0, Lvon;->a:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Labug;Labug;Labug;Labug;Labug;Labug;[B)V
    .locals 0

    .line 75
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lvon;->c:Ljava/lang/Object;

    iput-object p2, p0, Lvon;->d:Ljava/lang/Object;

    iput-object p3, p0, Lvon;->e:Ljava/lang/Object;

    iput-object p4, p0, Lvon;->f:Ljava/lang/Object;

    iput-object p5, p0, Lvon;->a:Ljava/lang/Object;

    iput-object p6, p0, Lvon;->b:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Ltjg;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lvon;->b:Ljava/lang/Object;

    .line 5
    .line 6
    iput-object p2, p0, Lvon;->d:Ljava/lang/Object;

    .line 7
    .line 8
    invoke-static {p1}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 9
    .line 10
    .line 11
    move-result-object p2

    .line 12
    iput-object p2, p0, Lvon;->c:Ljava/lang/Object;

    .line 13
    .line 14
    sget-object p2, Lsnk;->r:Lomh;

    .line 15
    .line 16
    invoke-interface {p2}, Lomh;->g()Ljava/lang/Object;

    .line 17
    .line 18
    .line 19
    move-result-object p2

    .line 20
    check-cast p2, Ljava/lang/Boolean;

    .line 21
    .line 22
    invoke-virtual {p2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 23
    .line 24
    .line 25
    new-instance p2, Lrsd;

    .line 26
    .line 27
    const/16 v0, 0xa

    .line 28
    .line 29
    invoke-direct {p2, p1, v0}, Lrsd;-><init>(Ljava/lang/Object;I)V

    .line 30
    .line 31
    .line 32
    invoke-static {p2}, Lwcs;->bc(Lwsj;)Lwsj;

    .line 33
    .line 34
    .line 35
    new-instance p2, Lrsd;

    .line 36
    .line 37
    const/16 v0, 0xb

    .line 38
    .line 39
    invoke-direct {p2, p1, v0}, Lrsd;-><init>(Ljava/lang/Object;I)V

    .line 40
    .line 41
    .line 42
    invoke-static {p2}, Lwcs;->bc(Lwsj;)Lwsj;

    .line 43
    .line 44
    .line 45
    move-result-object p2

    .line 46
    iput-object p2, p0, Lvon;->f:Ljava/lang/Object;

    .line 47
    .line 48
    new-instance p2, Lrsd;

    .line 49
    .line 50
    const/16 v0, 0xc

    .line 51
    .line 52
    invoke-direct {p2, p1, v0}, Lrsd;-><init>(Ljava/lang/Object;I)V

    .line 53
    .line 54
    .line 55
    invoke-static {p2}, Lwcs;->bc(Lwsj;)Lwsj;

    .line 56
    .line 57
    .line 58
    move-result-object p2

    .line 59
    iput-object p2, p0, Lvon;->e:Ljava/lang/Object;

    .line 60
    .line 61
    new-instance p2, Lrsd;

    .line 62
    .line 63
    const/16 v0, 0xd

    .line 64
    .line 65
    invoke-direct {p2, p1, v0}, Lrsd;-><init>(Ljava/lang/Object;I)V

    .line 66
    .line 67
    .line 68
    invoke-static {p2}, Lwcs;->bc(Lwsj;)Lwsj;

    .line 69
    .line 70
    .line 71
    move-result-object p1

    .line 72
    iput-object p1, p0, Lvon;->a:Ljava/lang/Object;

    .line 73
    .line 74
    return-void
.end method

.method public constructor <init>(Ljava/util/concurrent/Executor;Lysr;Lvoy;Ljava/util/Map;)V
    .locals 1

    .line 79
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    new-instance v0, Lj$/util/concurrent/ConcurrentHashMap;

    invoke-direct {v0}, Lj$/util/concurrent/ConcurrentHashMap;-><init>()V

    iput-object v0, p0, Lvon;->a:Ljava/lang/Object;

    .line 80
    invoke-virtual {p1}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 81
    iput-object p1, p0, Lvon;->b:Ljava/lang/Object;

    .line 82
    invoke-virtual {p2}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 83
    iput-object p2, p0, Lvon;->c:Ljava/lang/Object;

    iput-object p3, p0, Lvon;->f:Ljava/lang/Object;

    iput-object p4, p0, Lvon;->e:Ljava/lang/Object;

    .line 84
    invoke-interface {p4}, Ljava/util/Map;->isEmpty()Z

    move-result p1

    if-nez p1, :cond_0

    .line 85
    new-instance p1, Lsdc;

    const/16 p2, 0xd

    invoke-direct {p1, p2}, Lsdc;-><init>(I)V

    iput-object p1, p0, Lvon;->d:Ljava/lang/Object;

    return-void

    .line 86
    :cond_0
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 87
    invoke-direct {p0}, Ljava/lang/IllegalArgumentException;-><init>()V

    throw p0
.end method

.method public constructor <init>(Lutt;Lycf;Ljava/util/Random;Lactd;Lactd;Lactd;)V
    .locals 0

    .line 76
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lvon;->f:Ljava/lang/Object;

    iput-object p2, p0, Lvon;->e:Ljava/lang/Object;

    iput-object p3, p0, Lvon;->a:Ljava/lang/Object;

    iput-object p4, p0, Lvon;->c:Ljava/lang/Object;

    iput-object p5, p0, Lvon;->d:Ljava/lang/Object;

    iput-object p6, p0, Lvon;->b:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Lvmi;)V
    .locals 1

    .line 77
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iget-object v0, p1, Lvmi;->a:Ljava/lang/Object;

    iput-object v0, p0, Lvon;->a:Ljava/lang/Object;

    iget-object v0, p1, Lvmi;->b:Ljava/lang/Object;

    iput-object v0, p0, Lvon;->c:Ljava/lang/Object;

    iget-object v0, p1, Lvmi;->c:Ljava/lang/Object;

    iput-object v0, p0, Lvon;->b:Ljava/lang/Object;

    iget-object v0, p1, Lvmi;->d:Ljava/lang/Object;

    iput-object v0, p0, Lvon;->d:Ljava/lang/Object;

    iget-object v0, p1, Lvmi;->e:Ljava/lang/Object;

    iput-object v0, p0, Lvon;->e:Ljava/lang/Object;

    iget-object p1, p1, Lvmi;->f:Ljava/lang/Object;

    iput-object p1, p0, Lvon;->f:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Lycf;Lj$/time/Duration;Lacjv;)V
    .locals 1

    if-nez p2, :cond_0

    .line 88
    const-string v0, "timeout"

    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    :cond_0
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lvon;->f:Ljava/lang/Object;

    iput-object p2, p0, Lvon;->d:Ljava/lang/Object;

    iput-object p3, p0, Lvon;->a:Ljava/lang/Object;

    new-instance p1, Ljava/util/concurrent/atomic/AtomicReference;

    .line 89
    invoke-direct {p1}, Ljava/util/concurrent/atomic/AtomicReference;-><init>()V

    iput-object p1, p0, Lvon;->e:Ljava/lang/Object;

    .line 90
    new-instance p1, Ljava/util/concurrent/atomic/AtomicLong;

    invoke-direct {p1}, Ljava/util/concurrent/atomic/AtomicLong;-><init>()V

    iput-object p1, p0, Lvon;->c:Ljava/lang/Object;

    new-instance p1, Lybg;

    .line 91
    invoke-direct {p1}, Lybg;-><init>()V

    iput-object p1, p0, Lvon;->b:Ljava/lang/Object;

    return-void
.end method

.method public static d(Landroid/content/Context;Ljava/lang/String;)J
    .locals 1

    .line 1
    :try_start_0
    invoke-virtual {p0}, Landroid/content/Context;->getPackageManager()Landroid/content/pm/PackageManager;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    const/4 v0, 0x0

    .line 6
    invoke-virtual {p0, p1, v0}, Landroid/content/pm/PackageManager;->getPackageInfo(Ljava/lang/String;I)Landroid/content/pm/PackageInfo;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    iget p0, p0, Landroid/content/pm/PackageInfo;->versionCode:I
    :try_end_0
    .catch Landroid/content/pm/PackageManager$NameNotFoundException; {:try_start_0 .. :try_end_0} :catch_0

    .line 11
    .line 12
    int-to-long p0, p0

    .line 13
    goto :goto_0

    .line 14
    :catch_0
    const-wide/16 p0, -0x1

    .line 15
    .line 16
    :goto_0
    return-wide p0
.end method

.method public static final h()Z
    .locals 1

    .line 1
    sget-object v0, Lsnk;->I:Lomh;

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
    const/4 v0, 0x0

    .line 16
    goto :goto_0

    .line 17
    :cond_0
    const/4 v0, 0x1

    .line 18
    :goto_0
    return v0
.end method

.method private static j(Ljava/lang/String;Lwsj;JLtjf;)Ltjh;
    .locals 8

    .line 1
    const-wide/16 v0, 0x0

    .line 2
    .line 3
    cmp-long v0, p2, v0

    .line 4
    .line 5
    const/4 v1, 0x0

    .line 6
    const/4 v2, 0x0

    .line 7
    const/4 v3, 0x1

    .line 8
    if-gtz v0, :cond_0

    .line 9
    .line 10
    new-array p1, v3, [Ljava/lang/Object;

    .line 11
    .line 12
    aput-object p0, p1, v2

    .line 13
    .line 14
    const-string p0, "minVersionCode <= 0. Skipping version check for %s [SD]"

    .line 15
    .line 16
    invoke-static {p0, p1}, Ltkg;->a(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 17
    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    invoke-interface {p1}, Lwsj;->get()Ljava/lang/Object;

    .line 21
    .line 22
    .line 23
    move-result-object p1

    .line 24
    check-cast p1, Ljava/lang/Long;

    .line 25
    .line 26
    invoke-virtual {p1}, Ljava/lang/Long;->longValue()J

    .line 27
    .line 28
    .line 29
    move-result-wide v4

    .line 30
    const-wide/16 v6, -0x1

    .line 31
    .line 32
    cmp-long v0, v4, v6

    .line 33
    .line 34
    if-nez v0, :cond_1

    .line 35
    .line 36
    new-array p1, v3, [Ljava/lang/Object;

    .line 37
    .line 38
    aput-object p0, p1, v2

    .line 39
    .line 40
    const-string p0, "Speech enhancement is disabled because %s package not found [SD]"

    .line 41
    .line 42
    invoke-static {p0, p1}, Ltkg;->a(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 43
    .line 44
    .line 45
    new-instance v1, Ltjh;

    .line 46
    .line 47
    sget-object p0, Lvjw;->a:Lvjw;

    .line 48
    .line 49
    invoke-direct {v1, p4, p0}, Ltjh;-><init>(Ltjf;Lvjw;)V

    .line 50
    .line 51
    .line 52
    goto :goto_0

    .line 53
    :cond_1
    cmp-long p2, v4, p2

    .line 54
    .line 55
    if-gez p2, :cond_2

    .line 56
    .line 57
    const/4 p2, 0x2

    .line 58
    new-array p2, p2, [Ljava/lang/Object;

    .line 59
    .line 60
    aput-object p0, p2, v2

    .line 61
    .line 62
    aput-object p1, p2, v3

    .line 63
    .line 64
    const-string p0, "Speech enhancement is disabled because of outdated %s version %s [SD]"

    .line 65
    .line 66
    invoke-static {p0, p2}, Ltkg;->a(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 67
    .line 68
    .line 69
    new-instance v1, Ltjh;

    .line 70
    .line 71
    sget-object p0, Lvjw;->a:Lvjw;

    .line 72
    .line 73
    invoke-direct {v1, p4, p0}, Ltjh;-><init>(Ltjf;Lvjw;)V

    .line 74
    .line 75
    .line 76
    :cond_2
    :goto_0
    return-object v1
.end method


# virtual methods
.method public final a(Lvom;)Lvow;
    .locals 11

    .line 1
    iget-object v0, p0, Lvon;->a:Ljava/lang/Object;

    .line 2
    .line 3
    iget-object v1, p1, Lvom;->a:Landroid/net/Uri;

    .line 4
    .line 5
    invoke-interface {v0, v1}, Ljava/util/concurrent/ConcurrentMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object v2

    .line 9
    check-cast v2, Landroid/util/Pair;

    .line 10
    .line 11
    const/4 v3, 0x1

    .line 12
    const/4 v4, 0x0

    .line 13
    if-nez v2, :cond_9

    .line 14
    .line 15
    invoke-virtual {v1}, Landroid/net/Uri;->isHierarchical()Z

    .line 16
    .line 17
    .line 18
    move-result v2

    .line 19
    const-string v5, "Uri must be hierarchical: %s"

    .line 20
    .line 21
    invoke-static {v2, v5, v1}, Lwcs;->bm(ZLjava/lang/String;Ljava/lang/Object;)V

    .line 22
    .line 23
    .line 24
    invoke-virtual {v1}, Landroid/net/Uri;->getLastPathSegment()Ljava/lang/String;

    .line 25
    .line 26
    .line 27
    move-result-object v2

    .line 28
    const-string v5, ""

    .line 29
    .line 30
    if-nez v2, :cond_0

    .line 31
    .line 32
    move-object v2, v5

    .line 33
    :cond_0
    const/16 v6, 0x2e

    .line 34
    .line 35
    invoke-virtual {v2, v6}, Ljava/lang/String;->lastIndexOf(I)I

    .line 36
    .line 37
    .line 38
    move-result v7

    .line 39
    const/4 v8, -0x1

    .line 40
    if-ne v7, v8, :cond_1

    .line 41
    .line 42
    move-object v2, v5

    .line 43
    goto :goto_0

    .line 44
    :cond_1
    add-int/2addr v7, v3

    .line 45
    invoke-virtual {v2, v7}, Ljava/lang/String;->substring(I)Ljava/lang/String;

    .line 46
    .line 47
    .line 48
    move-result-object v2

    .line 49
    :goto_0
    const-string v7, "pb"

    .line 50
    .line 51
    invoke-virtual {v2, v7}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 52
    .line 53
    .line 54
    move-result v2

    .line 55
    const-string v7, "Uri extension must be .pb: %s"

    .line 56
    .line 57
    invoke-static {v2, v7, v1}, Lwcs;->bm(ZLjava/lang/String;Ljava/lang/Object;)V

    .line 58
    .line 59
    .line 60
    iget-object v2, p1, Lvom;->b:Laayi;

    .line 61
    .line 62
    if-eqz v2, :cond_8

    .line 63
    .line 64
    iget-object v2, p1, Lvom;->c:Lwrk;

    .line 65
    .line 66
    if-eqz v2, :cond_7

    .line 67
    .line 68
    iget-object v2, p0, Lvon;->e:Ljava/lang/Object;

    .line 69
    .line 70
    const-string v7, "singleproc"

    .line 71
    .line 72
    invoke-interface {v2, v7}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 73
    .line 74
    .line 75
    move-result-object v2

    .line 76
    check-cast v2, Lvox;

    .line 77
    .line 78
    if-eqz v2, :cond_2

    .line 79
    .line 80
    move v9, v3

    .line 81
    goto :goto_1

    .line 82
    :cond_2
    move v9, v4

    .line 83
    :goto_1
    const-string v10, "No XDataStoreVariantFactory registered for ID %s"

    .line 84
    .line 85
    invoke-static {v9, v10, v7}, Lwcs;->bm(ZLjava/lang/String;Ljava/lang/Object;)V

    .line 86
    .line 87
    .line 88
    invoke-virtual {v1}, Landroid/net/Uri;->getLastPathSegment()Ljava/lang/String;

    .line 89
    .line 90
    .line 91
    move-result-object v7

    .line 92
    if-eqz v7, :cond_3

    .line 93
    .line 94
    move-object v5, v7

    .line 95
    :cond_3
    invoke-virtual {v5, v6}, Ljava/lang/String;->lastIndexOf(I)I

    .line 96
    .line 97
    .line 98
    move-result v6

    .line 99
    if-eq v6, v8, :cond_4

    .line 100
    .line 101
    invoke-virtual {v5, v4, v6}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 102
    .line 103
    .line 104
    move-result-object v5

    .line 105
    :cond_4
    if-nez v1, :cond_5

    .line 106
    .line 107
    sget-object v6, Lybx;->a:Lycb;

    .line 108
    .line 109
    goto :goto_2

    .line 110
    :cond_5
    new-instance v6, Lybx;

    .line 111
    .line 112
    invoke-direct {v6, v1}, Lybx;-><init>(Ljava/lang/Object;)V

    .line 113
    .line 114
    .line 115
    :goto_2
    iget-object v7, p0, Lvon;->d:Ljava/lang/Object;

    .line 116
    .line 117
    sget-object v8, Lyav;->a:Lyav;

    .line 118
    .line 119
    sget v9, Lyab;->c:I

    .line 120
    .line 121
    new-instance v9, Lxzz;

    .line 122
    .line 123
    invoke-direct {v9, v6, v7}, Lxzz;-><init>(Lycb;Lyah;)V

    .line 124
    .line 125
    .line 126
    invoke-static {v8, v9}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 127
    .line 128
    .line 129
    move-result-object v7

    .line 130
    invoke-interface {v6, v9, v7}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 131
    .line 132
    .line 133
    iget-object v6, p0, Lvon;->b:Ljava/lang/Object;

    .line 134
    .line 135
    iget-object p0, p0, Lvon;->c:Ljava/lang/Object;

    .line 136
    .line 137
    check-cast p0, Lysr;

    .line 138
    .line 139
    invoke-virtual {v2, p1, v5, v6, p0}, Lvox;->b(Lvom;Ljava/lang/String;Ljava/util/concurrent/Executor;Lysr;)Lvou;

    .line 140
    .line 141
    .line 142
    move-result-object p0

    .line 143
    new-instance v5, Lvow;

    .line 144
    .line 145
    invoke-virtual {v2}, Lvox;->a()V

    .line 146
    .line 147
    .line 148
    invoke-direct {v5, p0, v9}, Lvow;-><init>(Lvou;Lycb;)V

    .line 149
    .line 150
    .line 151
    iget-object p0, p1, Lvom;->d:Lwyx;

    .line 152
    .line 153
    invoke-interface {p0}, Ljava/util/List;->isEmpty()Z

    .line 154
    .line 155
    .line 156
    move-result v2

    .line 157
    if-nez v2, :cond_6

    .line 158
    .line 159
    new-instance v2, Lvok;

    .line 160
    .line 161
    invoke-direct {v2, p0, v6}, Lvok;-><init>(Ljava/util/List;Ljava/util/concurrent/Executor;)V

    .line 162
    .line 163
    .line 164
    invoke-virtual {v5, v2}, Lvow;->c(Lyah;)V

    .line 165
    .line 166
    .line 167
    :cond_6
    invoke-static {v5, p1}, Landroid/util/Pair;->create(Ljava/lang/Object;Ljava/lang/Object;)Landroid/util/Pair;

    .line 168
    .line 169
    .line 170
    move-result-object v2

    .line 171
    invoke-interface {v0, v1, v2}, Ljava/util/concurrent/ConcurrentMap;->putIfAbsent(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 172
    .line 173
    .line 174
    move-result-object p0

    .line 175
    check-cast p0, Landroid/util/Pair;

    .line 176
    .line 177
    if-eqz p0, :cond_9

    .line 178
    .line 179
    move-object v2, p0

    .line 180
    goto :goto_3

    .line 181
    :cond_7
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 182
    .line 183
    const-string p1, "Handler cannot be null"

    .line 184
    .line 185
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 186
    .line 187
    .line 188
    throw p0

    .line 189
    :cond_8
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 190
    .line 191
    const-string p1, "Proto schema cannot be null"

    .line 192
    .line 193
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 194
    .line 195
    .line 196
    throw p0

    .line 197
    :cond_9
    :goto_3
    iget-object p0, v2, Landroid/util/Pair;->first:Ljava/lang/Object;

    .line 198
    .line 199
    check-cast p0, Lvow;

    .line 200
    .line 201
    iget-object v0, v2, Landroid/util/Pair;->second:Ljava/lang/Object;

    .line 202
    .line 203
    check-cast v0, Lvom;

    .line 204
    .line 205
    invoke-virtual {p1, v0}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 206
    .line 207
    .line 208
    move-result v2

    .line 209
    if-eqz v2, :cond_a

    .line 210
    .line 211
    return-object p0

    .line 212
    :cond_a
    iget-object p0, p1, Lvom;->b:Laayi;

    .line 213
    .line 214
    invoke-virtual {p0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 215
    .line 216
    .line 217
    move-result-object v2

    .line 218
    invoke-virtual {v2}, Ljava/lang/Class;->getSimpleName()Ljava/lang/String;

    .line 219
    .line 220
    .line 221
    move-result-object v2

    .line 222
    const/4 v5, 0x2

    .line 223
    new-array v5, v5, [Ljava/lang/Object;

    .line 224
    .line 225
    aput-object v2, v5, v4

    .line 226
    .line 227
    aput-object v1, v5, v3

    .line 228
    .line 229
    const-string v2, "ProtoDataStoreConfig<%s> doesn\'t match previous call [uri=%s] [%s]"

    .line 230
    .line 231
    invoke-static {v2, v5}, Lwcs;->bd(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 232
    .line 233
    .line 234
    move-result-object v2

    .line 235
    iget-object v5, v0, Lvom;->a:Landroid/net/Uri;

    .line 236
    .line 237
    invoke-virtual {v1, v5}, Landroid/net/Uri;->equals(Ljava/lang/Object;)Z

    .line 238
    .line 239
    .line 240
    move-result v1

    .line 241
    const-string v5, "uri"

    .line 242
    .line 243
    invoke-static {v1, v2, v5}, Lwcs;->bm(ZLjava/lang/String;Ljava/lang/Object;)V

    .line 244
    .line 245
    .line 246
    iget-object v1, v0, Lvom;->b:Laayi;

    .line 247
    .line 248
    invoke-virtual {p0, v1}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 249
    .line 250
    .line 251
    move-result p0

    .line 252
    const-string v1, "schema"

    .line 253
    .line 254
    invoke-static {p0, v2, v1}, Lwcs;->bm(ZLjava/lang/String;Ljava/lang/Object;)V

    .line 255
    .line 256
    .line 257
    iget-object p0, p1, Lvom;->c:Lwrk;

    .line 258
    .line 259
    iget-object v1, v0, Lvom;->c:Lwrk;

    .line 260
    .line 261
    invoke-virtual {p0, v1}, Lwrk;->equals(Ljava/lang/Object;)Z

    .line 262
    .line 263
    .line 264
    move-result p0

    .line 265
    const-string v1, "handler"

    .line 266
    .line 267
    invoke-static {p0, v2, v1}, Lwcs;->bm(ZLjava/lang/String;Ljava/lang/Object;)V

    .line 268
    .line 269
    .line 270
    iget-object p0, p1, Lvom;->d:Lwyx;

    .line 271
    .line 272
    iget-object v1, v0, Lvom;->d:Lwyx;

    .line 273
    .line 274
    invoke-static {p0, v1}, Lwcs;->ae(Ljava/util/List;Ljava/lang/Object;)Z

    .line 275
    .line 276
    .line 277
    move-result p0

    .line 278
    const-string v1, "migrations"

    .line 279
    .line 280
    invoke-static {p0, v2, v1}, Lwcs;->bm(ZLjava/lang/String;Ljava/lang/Object;)V

    .line 281
    .line 282
    .line 283
    iget-object p0, p1, Lvom;->f:Lvki;

    .line 284
    .line 285
    iget-object v1, v0, Lvom;->f:Lvki;

    .line 286
    .line 287
    invoke-virtual {p0, v1}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 288
    .line 289
    .line 290
    move-result p0

    .line 291
    const-string v1, "variantConfig"

    .line 292
    .line 293
    invoke-static {p0, v2, v1}, Lwcs;->bm(ZLjava/lang/String;Ljava/lang/Object;)V

    .line 294
    .line 295
    .line 296
    iget-boolean p0, p1, Lvom;->e:Z

    .line 297
    .line 298
    iget-boolean p1, v0, Lvom;->e:Z

    .line 299
    .line 300
    if-ne p0, p1, :cond_b

    .line 301
    .line 302
    move p0, v3

    .line 303
    goto :goto_4

    .line 304
    :cond_b
    move p0, v4

    .line 305
    :goto_4
    const-string p1, "useGeneratedExtensionRegistry"

    .line 306
    .line 307
    invoke-static {p0, v2, p1}, Lwcs;->bm(ZLjava/lang/String;Ljava/lang/Object;)V

    .line 308
    .line 309
    .line 310
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 311
    .line 312
    new-array p1, v3, [Ljava/lang/Object;

    .line 313
    .line 314
    const-string v0, "unknown"

    .line 315
    .line 316
    aput-object v0, p1, v4

    .line 317
    .line 318
    invoke-static {v2, p1}, Lwcs;->bd(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 319
    .line 320
    .line 321
    move-result-object p1

    .line 322
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 323
    .line 324
    .line 325
    throw p0
.end method

.method public final b(Ljava/io/OutputStream;)Ljava/util/List;
    .locals 6

    .line 1
    new-instance v0, Ljava/util/ArrayList;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 4
    .line 5
    .line 6
    invoke-interface {v0, p1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 7
    .line 8
    .line 9
    iget-object v1, p0, Lvon;->d:Ljava/lang/Object;

    .line 10
    .line 11
    invoke-interface {v1}, Ljava/util/List;->isEmpty()Z

    .line 12
    .line 13
    .line 14
    move-result v2

    .line 15
    if-nez v2, :cond_3

    .line 16
    .line 17
    iget-object v2, p0, Lvon;->e:Ljava/lang/Object;

    .line 18
    .line 19
    sget v3, Lvmh;->a:I

    .line 20
    .line 21
    new-instance v3, Ljava/util/ArrayList;

    .line 22
    .line 23
    invoke-direct {v3}, Ljava/util/ArrayList;-><init>()V

    .line 24
    .line 25
    .line 26
    invoke-interface {v1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 27
    .line 28
    .line 29
    move-result-object v1

    .line 30
    :goto_0
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 31
    .line 32
    .line 33
    move-result v4

    .line 34
    if-eqz v4, :cond_1

    .line 35
    .line 36
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 37
    .line 38
    .line 39
    move-result-object v4

    .line 40
    check-cast v4, Lvof;

    .line 41
    .line 42
    move-object v5, v2

    .line 43
    check-cast v5, Landroid/net/Uri;

    .line 44
    .line 45
    invoke-interface {v4, v5}, Lvof;->b(Landroid/net/Uri;)Lvoe;

    .line 46
    .line 47
    .line 48
    move-result-object v4

    .line 49
    if-eqz v4, :cond_0

    .line 50
    .line 51
    invoke-interface {v3, v4}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 52
    .line 53
    .line 54
    :cond_0
    goto :goto_0

    .line 55
    :cond_1
    invoke-interface {v3}, Ljava/util/List;->isEmpty()Z

    .line 56
    .line 57
    .line 58
    move-result v1

    .line 59
    if-nez v1, :cond_2

    .line 60
    .line 61
    new-instance v1, Lvmh;

    .line 62
    .line 63
    invoke-direct {v1, p1, v3}, Lvmh;-><init>(Ljava/io/OutputStream;Ljava/util/List;)V

    .line 64
    .line 65
    .line 66
    goto :goto_1

    .line 67
    :cond_2
    const/4 v1, 0x0

    .line 68
    :goto_1
    if-eqz v1, :cond_3

    .line 69
    .line 70
    invoke-interface {v0, v1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 71
    .line 72
    .line 73
    :cond_3
    iget-object p0, p0, Lvon;->b:Ljava/lang/Object;

    .line 74
    .line 75
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 76
    .line 77
    .line 78
    move-result-object p0

    .line 79
    :goto_2
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 80
    .line 81
    .line 82
    move-result p1

    .line 83
    if-eqz p1, :cond_4

    .line 84
    .line 85
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 86
    .line 87
    .line 88
    move-result-object p1

    .line 89
    check-cast p1, Lvog;

    .line 90
    .line 91
    invoke-static {v0}, Lwcs;->az(Ljava/lang/Iterable;)Ljava/lang/Object;

    .line 92
    .line 93
    .line 94
    move-result-object v1

    .line 95
    check-cast v1, Ljava/io/OutputStream;

    .line 96
    .line 97
    invoke-interface {p1, v1}, Lvog;->c(Ljava/io/OutputStream;)Ljava/io/OutputStream;

    .line 98
    .line 99
    .line 100
    move-result-object p1

    .line 101
    invoke-interface {v0, p1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 102
    .line 103
    .line 104
    goto :goto_2

    .line 105
    :cond_4
    invoke-static {v0}, Ljava/util/Collections;->reverse(Ljava/util/List;)V

    .line 106
    .line 107
    .line 108
    return-object v0
.end method

.method public final c()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lvon;->b:Ljava/lang/Object;

    .line 2
    .line 3
    invoke-interface {p0}, Ljava/util/List;->isEmpty()Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    if-nez p0, :cond_0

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

.method public final e()Ltjf;
    .locals 0

    .line 1
    invoke-virtual {p0}, Lvon;->f()Ltjh;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    iget-object p0, p0, Ltjh;->a:Ltjf;

    .line 6
    .line 7
    return-object p0
.end method

.method public final f()Ltjh;
    .locals 6

    .line 1
    iget-object v0, p0, Lvon;->f:Ljava/lang/Object;

    .line 2
    .line 3
    invoke-interface {v0}, Lwsj;->get()Ljava/lang/Object;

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
    const/4 v1, 0x0

    .line 14
    if-eqz v0, :cond_6

    .line 15
    .line 16
    iget-object v0, p0, Lvon;->b:Ljava/lang/Object;

    .line 17
    .line 18
    check-cast v0, Landroid/content/Context;

    .line 19
    .line 20
    invoke-static {v0}, Lpiq;->F(Landroid/content/Context;)Lpiq;

    .line 21
    .line 22
    .line 23
    invoke-static {}, Laakf;->l()Lpho;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    const-string v2, ""

    .line 28
    .line 29
    if-eqz v0, :cond_0

    .line 30
    .line 31
    invoke-interface {v0}, Lpho;->i()Lskw;

    .line 32
    .line 33
    .line 34
    move-result-object v0

    .line 35
    iget-object v0, v0, Lskw;->g:Ljava/lang/String;

    .line 36
    .line 37
    if-eqz v0, :cond_0

    .line 38
    .line 39
    move-object v2, v0

    .line 40
    :cond_0
    sget-object v0, Lsnk;->p:Lona;

    .line 41
    .line 42
    invoke-virtual {v0}, Lona;->l()Laayi;

    .line 43
    .line 44
    .line 45
    move-result-object v0

    .line 46
    check-cast v0, Labaq;

    .line 47
    .line 48
    iget-object v0, v0, Labaq;->b:Laaxu;

    .line 49
    .line 50
    invoke-interface {v0, v2}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 51
    .line 52
    .line 53
    move-result v0

    .line 54
    if-eqz v0, :cond_1

    .line 55
    .line 56
    const/4 p0, 0x1

    .line 57
    new-array p0, p0, [Ljava/lang/Object;

    .line 58
    .line 59
    aput-object v2, p0, v1

    .line 60
    .line 61
    const-string v0, "Speech enhancement is disabled because keyboard primary language is not supported: %s [SD]"

    .line 62
    .line 63
    invoke-static {v0, p0}, Ltkg;->a(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 64
    .line 65
    .line 66
    new-instance p0, Ltjh;

    .line 67
    .line 68
    sget-object v0, Ltjf;->d:Ltjf;

    .line 69
    .line 70
    sget-object v1, Lvjw;->a:Lvjw;

    .line 71
    .line 72
    invoke-direct {p0, v0, v1}, Ltjh;-><init>(Ltjf;Lvjw;)V

    .line 73
    .line 74
    .line 75
    return-object p0

    .line 76
    :cond_1
    iget-object v0, p0, Lvon;->e:Ljava/lang/Object;

    .line 77
    .line 78
    sget-object v2, Lsnk;->u:Lomh;

    .line 79
    .line 80
    invoke-interface {v2}, Lomh;->g()Ljava/lang/Object;

    .line 81
    .line 82
    .line 83
    move-result-object v2

    .line 84
    check-cast v2, Ljava/lang/Long;

    .line 85
    .line 86
    invoke-virtual {v2}, Ljava/lang/Long;->longValue()J

    .line 87
    .line 88
    .line 89
    move-result-wide v2

    .line 90
    sget-object v4, Ltjf;->h:Ltjf;

    .line 91
    .line 92
    const-string v5, "com.google.android.tts"

    .line 93
    .line 94
    invoke-static {v5, v0, v2, v3, v4}, Lvon;->j(Ljava/lang/String;Lwsj;JLtjf;)Ltjh;

    .line 95
    .line 96
    .line 97
    move-result-object v0

    .line 98
    if-nez v0, :cond_4

    .line 99
    .line 100
    iget-object v0, p0, Lvon;->a:Ljava/lang/Object;

    .line 101
    .line 102
    sget-object v2, Lsnk;->v:Lomh;

    .line 103
    .line 104
    invoke-interface {v2}, Lomh;->g()Ljava/lang/Object;

    .line 105
    .line 106
    .line 107
    move-result-object v2

    .line 108
    check-cast v2, Ljava/lang/Long;

    .line 109
    .line 110
    invoke-virtual {v2}, Ljava/lang/Long;->longValue()J

    .line 111
    .line 112
    .line 113
    move-result-wide v2

    .line 114
    sget-object v4, Ltjf;->i:Ltjf;

    .line 115
    .line 116
    const-string v5, "com.google.android.aicore"

    .line 117
    .line 118
    invoke-static {v5, v0, v2, v3, v4}, Lvon;->j(Ljava/lang/String;Lwsj;JLtjf;)Ltjh;

    .line 119
    .line 120
    .line 121
    move-result-object v0

    .line 122
    if-eqz v0, :cond_2

    .line 123
    .line 124
    goto :goto_0

    .line 125
    :cond_2
    sget-object v0, Lsnk;->q:Lomh;

    .line 126
    .line 127
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 128
    .line 129
    .line 130
    move-result-object v0

    .line 131
    check-cast v0, Ljava/lang/Boolean;

    .line 132
    .line 133
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 134
    .line 135
    .line 136
    move-result v0

    .line 137
    if-nez v0, :cond_3

    .line 138
    .line 139
    iget-object p0, p0, Lvon;->d:Ljava/lang/Object;

    .line 140
    .line 141
    invoke-interface {p0}, Ltjg;->a()Z

    .line 142
    .line 143
    .line 144
    move-result p0

    .line 145
    if-eqz p0, :cond_3

    .line 146
    .line 147
    new-array p0, v1, [Ljava/lang/Object;

    .line 148
    .line 149
    const-string v0, "Speech enhancement is disabled because multilang is enabled [SD]"

    .line 150
    .line 151
    invoke-static {v0, p0}, Ltkg;->a(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 152
    .line 153
    .line 154
    new-instance p0, Ltjh;

    .line 155
    .line 156
    sget-object v0, Ltjf;->f:Ltjf;

    .line 157
    .line 158
    sget-object v1, Lvjw;->a:Lvjw;

    .line 159
    .line 160
    invoke-direct {p0, v0, v1}, Ltjh;-><init>(Ltjf;Lvjw;)V

    .line 161
    .line 162
    .line 163
    goto :goto_1

    .line 164
    :cond_3
    sget-object p0, Lsnk;->i:Lomh;

    .line 165
    .line 166
    invoke-interface {p0}, Lomh;->g()Ljava/lang/Object;

    .line 167
    .line 168
    .line 169
    move-result-object p0

    .line 170
    check-cast p0, Ljava/lang/Long;

    .line 171
    .line 172
    invoke-virtual {p0}, Ljava/lang/Long;->intValue()I

    .line 173
    .line 174
    .line 175
    move-result p0

    .line 176
    invoke-static {p0}, Lvjw;->b(I)Lvjw;

    .line 177
    .line 178
    .line 179
    move-result-object p0

    .line 180
    if-eqz p0, :cond_5

    .line 181
    .line 182
    sget-object v0, Lvjw;->a:Lvjw;

    .line 183
    .line 184
    if-eq p0, v0, :cond_5

    .line 185
    .line 186
    new-instance v0, Ltjh;

    .line 187
    .line 188
    sget-object v1, Ltjf;->b:Ltjf;

    .line 189
    .line 190
    invoke-direct {v0, v1, p0}, Ltjh;-><init>(Ltjf;Lvjw;)V

    .line 191
    .line 192
    .line 193
    :cond_4
    :goto_0
    move-object p0, v0

    .line 194
    goto :goto_1

    .line 195
    :cond_5
    new-array p0, v1, [Ljava/lang/Object;

    .line 196
    .line 197
    const-string v0, "Speech enhancement is disabled because flag is disabled [SD]"

    .line 198
    .line 199
    invoke-static {v0, p0}, Ltkg;->a(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 200
    .line 201
    .line 202
    new-instance p0, Ltjh;

    .line 203
    .line 204
    sget-object v0, Ltjf;->g:Ltjf;

    .line 205
    .line 206
    sget-object v1, Lvjw;->a:Lvjw;

    .line 207
    .line 208
    invoke-direct {p0, v0, v1}, Ltjh;-><init>(Ltjf;Lvjw;)V

    .line 209
    .line 210
    .line 211
    goto :goto_1

    .line 212
    :cond_6
    new-array p0, v1, [Ljava/lang/Object;

    .line 213
    .line 214
    const-string v0, "Speech enhancement is disabled because device model is not supported [SD]"

    .line 215
    .line 216
    invoke-static {v0, p0}, Ltkg;->a(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 217
    .line 218
    .line 219
    new-instance p0, Ltjh;

    .line 220
    .line 221
    sget-object v0, Ltjf;->c:Ltjf;

    .line 222
    .line 223
    sget-object v1, Lvjw;->a:Lvjw;

    .line 224
    .line 225
    invoke-direct {p0, v0, v1}, Ltjh;-><init>(Ltjf;Lvjw;)V

    .line 226
    .line 227
    .line 228
    :goto_1
    return-object p0
.end method

.method public final g()Z
    .locals 1

    .line 1
    invoke-virtual {p0}, Lvon;->e()Ltjf;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    sget-object v0, Ltjf;->b:Ltjf;

    .line 6
    .line 7
    if-ne p0, v0, :cond_0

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

.method public final i(Ljava/lang/Object;Lyag;)Lycb;
    .locals 4

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    const-string v0, "input"

    .line 4
    .line 5
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    const-string v1, "instant(...)"

    .line 13
    .line 14
    invoke-static {v0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 15
    .line 16
    .line 17
    iget-object v1, p0, Lvon;->c:Ljava/lang/Object;

    .line 18
    .line 19
    check-cast v1, Ljava/util/concurrent/atomic/AtomicLong;

    .line 20
    .line 21
    invoke-virtual {v1}, Ljava/util/concurrent/atomic/AtomicLong;->incrementAndGet()J

    .line 22
    .line 23
    .line 24
    iget-object v1, p0, Lvon;->b:Ljava/lang/Object;

    .line 25
    .line 26
    new-instance v2, Ltbd;

    .line 27
    .line 28
    const/4 v3, 0x1

    .line 29
    invoke-direct {v2, p1, p0, p2, v3}, Ltbd;-><init>(Ljava/lang/Object;Lvon;Lyag;I)V

    .line 30
    .line 31
    .line 32
    iget-object p1, p0, Lvon;->f:Ljava/lang/Object;

    .line 33
    .line 34
    check-cast v1, Lybg;

    .line 35
    .line 36
    invoke-virtual {v1, v2, p1}, Lybg;->b(Lyag;Ljava/util/concurrent/Executor;)Lycb;

    .line 37
    .line 38
    .line 39
    move-result-object p2

    .line 40
    const-string v1, "submitAsync(...)"

    .line 41
    .line 42
    invoke-static {p2, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 43
    .line 44
    .line 45
    new-instance v1, Lczk;

    .line 46
    .line 47
    const/4 v2, 0x2

    .line 48
    const/4 v3, 0x0

    .line 49
    invoke-direct {v1, p0, v0, v2, v3}, Lczk;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 50
    .line 51
    .line 52
    iget-object p0, p0, Lvon;->d:Ljava/lang/Object;

    .line 53
    .line 54
    check-cast p0, Lj$/time/Duration;

    .line 55
    .line 56
    invoke-virtual {p0}, Lj$/time/Duration;->toMillis()J

    .line 57
    .line 58
    .line 59
    move-result-wide v2

    .line 60
    sget-object p0, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 61
    .line 62
    invoke-static {p2, v2, v3, p0, p1}, Lxku;->ar(Lycb;JLjava/util/concurrent/TimeUnit;Ljava/util/concurrent/ScheduledExecutorService;)Lycb;

    .line 63
    .line 64
    .line 65
    move-result-object p0

    .line 66
    new-instance p2, Lexu;

    .line 67
    .line 68
    const/16 v0, 0xe

    .line 69
    .line 70
    invoke-direct {p2, v1, v0}, Lexu;-><init>(Ljava/lang/Object;I)V

    .line 71
    .line 72
    .line 73
    new-instance v0, Lsnv;

    .line 74
    .line 75
    const/4 v1, 0x0

    .line 76
    invoke-direct {v0, p2, v1}, Lsnv;-><init>(Ljava/lang/Object;I)V

    .line 77
    .line 78
    .line 79
    sget p2, Lxzi;->d:I

    .line 80
    .line 81
    new-instance p2, Lxzg;

    .line 82
    .line 83
    const-class v1, Ljava/util/concurrent/TimeoutException;

    .line 84
    .line 85
    invoke-direct {p2, p0, v1, v0}, Lxzg;-><init>(Lycb;Ljava/lang/Class;Lyah;)V

    .line 86
    .line 87
    .line 88
    invoke-static {p1, p2}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 89
    .line 90
    .line 91
    move-result-object p1

    .line 92
    invoke-interface {p0, p2, p1}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 93
    .line 94
    .line 95
    return-object p2
.end method
