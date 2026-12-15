.class public final Lrye;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lrxv;


# static fields
.field public static final a:Lxhg;

.field private static volatile g:Lrye;


# instance fields
.field public final b:Ljava/util/concurrent/Executor;

.field public final c:Ljava/util/function/Function;

.field public final d:Lmph;

.field public e:Lycb;

.field public final f:Lj$/util/concurrent/ConcurrentHashMap;

.field private final h:Landroid/app/Application;

.field private i:I


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/trainingcache/consumer/materializermanager/MaterializerManager"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lrye;->a:Lxhg;

    .line 8
    .line 9
    const/4 v0, 0x0

    .line 10
    sput-object v0, Lrye;->g:Lrye;

    .line 11
    .line 12
    return-void
.end method

.method private constructor <init>(Landroid/content/Context;)V
    .locals 4

    .line 1
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 2
    .line 3
    .line 4
    const-string v0, "MatMgr"

    .line 5
    .line 6
    const/16 v1, 0xa

    .line 7
    .line 8
    invoke-static {v0, v1}, Lnqa;->i(Ljava/lang/String;I)Lycf;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    new-instance v1, Lryb;

    .line 13
    .line 14
    const/4 v2, 0x0

    .line 15
    invoke-direct {v1, v2}, Lryb;-><init>(I)V

    .line 16
    .line 17
    .line 18
    sget-object v3, Lnhz;->a:Lmph;

    .line 19
    .line 20
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 21
    .line 22
    .line 23
    iput v2, p0, Lrye;->i:I

    .line 24
    .line 25
    new-instance v2, Lj$/util/concurrent/ConcurrentHashMap;

    .line 26
    .line 27
    invoke-direct {v2}, Lj$/util/concurrent/ConcurrentHashMap;-><init>()V

    .line 28
    .line 29
    .line 30
    iput-object v2, p0, Lrye;->f:Lj$/util/concurrent/ConcurrentHashMap;

    .line 31
    .line 32
    invoke-virtual {p1}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 33
    .line 34
    .line 35
    move-result-object p1

    .line 36
    check-cast p1, Landroid/app/Application;

    .line 37
    .line 38
    iput-object p1, p0, Lrye;->h:Landroid/app/Application;

    .line 39
    .line 40
    iput-object v0, p0, Lrye;->b:Ljava/util/concurrent/Executor;

    .line 41
    .line 42
    iput-object v1, p0, Lrye;->c:Ljava/util/function/Function;

    .line 43
    .line 44
    iput-object v3, p0, Lrye;->d:Lmph;

    .line 45
    .line 46
    return-void
.end method

.method public static f(Landroid/content/Context;)Lrxv;
    .locals 2

    .line 1
    sget-object v0, Lrye;->g:Lrye;

    .line 2
    .line 3
    if-nez v0, :cond_1

    .line 4
    .line 5
    const-class v1, Lrye;

    .line 6
    .line 7
    monitor-enter v1

    .line 8
    :try_start_0
    sget-object v0, Lrye;->g:Lrye;

    .line 9
    .line 10
    if-nez v0, :cond_0

    .line 11
    .line 12
    new-instance v0, Lrye;

    .line 13
    .line 14
    invoke-direct {v0, p0}, Lrye;-><init>(Landroid/content/Context;)V

    .line 15
    .line 16
    .line 17
    sput-object v0, Lrye;->g:Lrye;

    .line 18
    .line 19
    :cond_0
    monitor-exit v1

    .line 20
    goto :goto_1

    .line 21
    :goto_0
    monitor-exit v1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 22
    throw p0

    .line 23
    :catchall_0
    move-exception p0

    .line 24
    goto :goto_0

    .line 25
    :cond_1
    :goto_1
    return-object v0
.end method

.method public static h(Lryh;Lscn;Ljava/lang/String;[B[BLsbo;)Lryg;
    .locals 0

    .line 1
    iget-object p0, p0, Lryh;->c:Lwqz;

    .line 2
    .line 3
    invoke-interface {p0, p1}, Lwqz;->apply(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Lryg;

    .line 8
    .line 9
    if-nez p5, :cond_0

    .line 10
    .line 11
    :try_start_0
    invoke-interface {p0, p2, p3, p4}, Lryg;->c(Ljava/lang/String;[B[B)V

    .line 12
    .line 13
    .line 14
    goto :goto_0

    .line 15
    :cond_0
    invoke-interface {p0, p2, p3, p4, p5}, Lryg;->e(Ljava/lang/String;[B[BLsbo;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 16
    .line 17
    .line 18
    :goto_0
    invoke-static {}, Lsdb;->g()Z

    .line 19
    .line 20
    .line 21
    move-result p1

    .line 22
    if-eqz p1, :cond_1

    .line 23
    .line 24
    invoke-interface {p0}, Lryg;->d()Z

    .line 25
    .line 26
    .line 27
    move-result p1

    .line 28
    if-nez p1, :cond_1

    .line 29
    .line 30
    new-instance p1, Lryd;

    .line 31
    .line 32
    invoke-direct {p1, p0}, Lryd;-><init>(Lryg;)V

    .line 33
    .line 34
    .line 35
    move-object p0, p1

    .line 36
    :cond_1
    return-object p0

    .line 37
    :catchall_0
    move-exception p1

    .line 38
    invoke-static {p0}, Lnia;->a(Ljava/lang/AutoCloseable;)V

    .line 39
    .line 40
    .line 41
    throw p1
.end method

.method private final i(Ljava/lang/String;)Lryh;
    .locals 9

    .line 1
    new-instance v0, Ljava/util/ArrayList;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 4
    .line 5
    .line 6
    new-instance v1, Ljava/util/ArrayList;

    .line 7
    .line 8
    invoke-direct {v1}, Ljava/util/ArrayList;-><init>()V

    .line 9
    .line 10
    .line 11
    iget-object p0, p0, Lrye;->h:Landroid/app/Application;

    .line 12
    .line 13
    invoke-static {p0}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->getInstance(Landroid/content/Context;)Lcom/google/android/libraries/inputmethod/module/ModuleManager;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    const-class v2, Lryi;

    .line 18
    .line 19
    const/4 v3, 0x0

    .line 20
    invoke-virtual {p0, v2, v3}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->e(Ljava/lang/Class;Ljava/util/function/BiConsumer;)Lxaf;

    .line 21
    .line 22
    .line 23
    move-result-object v2

    .line 24
    invoke-virtual {v2}, Lxaf;->k()Lxfo;

    .line 25
    .line 26
    .line 27
    move-result-object v2

    .line 28
    :goto_0
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 29
    .line 30
    .line 31
    move-result v4

    .line 32
    const/4 v5, 0x0

    .line 33
    if-eqz v4, :cond_3

    .line 34
    .line 35
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 36
    .line 37
    .line 38
    move-result-object v4

    .line 39
    check-cast v4, Ljava/lang/Class;

    .line 40
    .line 41
    invoke-virtual {p0, v4}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->b(Ljava/lang/Class;)Lqkk;

    .line 42
    .line 43
    .line 44
    move-result-object v4

    .line 45
    instance-of v6, v4, Lryi;

    .line 46
    .line 47
    if-eqz v6, :cond_0

    .line 48
    .line 49
    check-cast v4, Lryi;

    .line 50
    .line 51
    goto :goto_1

    .line 52
    :cond_0
    move-object v4, v3

    .line 53
    :goto_1
    if-eqz v4, :cond_2

    .line 54
    .line 55
    invoke-interface {v4}, Lryi;->a()Lwyx;

    .line 56
    .line 57
    .line 58
    move-result-object v4

    .line 59
    move-object v6, v4

    .line 60
    check-cast v6, Lxed;

    .line 61
    .line 62
    iget v6, v6, Lxed;->d:I

    .line 63
    .line 64
    :goto_2
    if-ge v5, v6, :cond_2

    .line 65
    .line 66
    invoke-interface {v4, v5}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 67
    .line 68
    .line 69
    move-result-object v7

    .line 70
    check-cast v7, Lryh;

    .line 71
    .line 72
    iget-object v8, v7, Lryh;->b:Ljava/lang/String;

    .line 73
    .line 74
    invoke-static {v8}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;

    .line 75
    .line 76
    .line 77
    move-result-object v8

    .line 78
    invoke-virtual {v8, p1}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    .line 79
    .line 80
    .line 81
    move-result-object v8

    .line 82
    invoke-virtual {v8}, Ljava/util/regex/Matcher;->matches()Z

    .line 83
    .line 84
    .line 85
    move-result v8

    .line 86
    if-eqz v8, :cond_1

    .line 87
    .line 88
    invoke-interface {v0, v7}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 89
    .line 90
    .line 91
    iget-object v7, v7, Lryh;->a:Ljava/lang/String;

    .line 92
    .line 93
    invoke-interface {v1, v7}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 94
    .line 95
    .line 96
    :cond_1
    add-int/lit8 v5, v5, 0x1

    .line 97
    .line 98
    goto :goto_2

    .line 99
    :cond_2
    goto :goto_0

    .line 100
    :cond_3
    invoke-interface {v0}, Ljava/util/List;->isEmpty()Z

    .line 101
    .line 102
    .line 103
    move-result p0

    .line 104
    if-nez p0, :cond_5

    .line 105
    .line 106
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 107
    .line 108
    .line 109
    move-result p0

    .line 110
    const/4 v2, 0x1

    .line 111
    if-ne p0, v2, :cond_4

    .line 112
    .line 113
    invoke-interface {v0, v5}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 114
    .line 115
    .line 116
    move-result-object p0

    .line 117
    move-object v3, p0

    .line 118
    check-cast v3, Lryh;

    .line 119
    .line 120
    goto :goto_3

    .line 121
    :cond_4
    sget-object p0, Lrye;->a:Lxhg;

    .line 122
    .line 123
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 124
    .line 125
    .line 126
    move-result-object p0

    .line 127
    check-cast p0, Lxhd;

    .line 128
    .line 129
    const/16 v2, 0x1d8

    .line 130
    .line 131
    const-string v3, "MaterializerManager.java"

    .line 132
    .line 133
    const-string v4, "com/google/android/libraries/inputmethod/trainingcache/consumer/materializermanager/MaterializerManager"

    .line 134
    .line 135
    const-string v6, "findMatchedMaterializerInfo"

    .line 136
    .line 137
    invoke-interface {p0, v4, v6, v2, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 138
    .line 139
    .line 140
    move-result-object p0

    .line 141
    check-cast p0, Lxhd;

    .line 142
    .line 143
    invoke-interface {v1, v5}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 144
    .line 145
    .line 146
    move-result-object v2

    .line 147
    const-string v3, "Multiple materializers %s can match for collection %s. Use the first one %s"

    .line 148
    .line 149
    invoke-interface {p0, v3, v1, p1, v2}, Lxhd;->O(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 150
    .line 151
    .line 152
    invoke-interface {v0, v5}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 153
    .line 154
    .line 155
    move-result-object p0

    .line 156
    move-object v3, p0

    .line 157
    check-cast v3, Lryh;

    .line 158
    .line 159
    :cond_5
    :goto_3
    return-object v3
.end method

.method private final j(Lryh;)Lycb;
    .locals 6

    .line 1
    iget-object v0, p1, Lryh;->d:Lwyx;

    .line 2
    .line 3
    invoke-virtual {v0}, Lwyx;->isEmpty()Z

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    sget-object p0, Lybx;->a:Lycb;

    .line 10
    .line 11
    goto :goto_0

    .line 12
    :cond_0
    const/4 v1, 0x0

    .line 13
    new-array v1, v1, [Lqpc;

    .line 14
    .line 15
    invoke-virtual {v0, v1}, Lwyn;->toArray([Ljava/lang/Object;)[Ljava/lang/Object;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    move-object v2, v0

    .line 20
    check-cast v2, [Lqpc;

    .line 21
    .line 22
    new-instance v0, Lawc;

    .line 23
    .line 24
    const/16 v4, 0xa

    .line 25
    .line 26
    const/4 v5, 0x0

    .line 27
    move-object v1, p0

    .line 28
    move-object v3, p1

    .line 29
    invoke-direct/range {v0 .. v5}, Lawc;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[C)V

    .line 30
    .line 31
    .line 32
    invoke-static {v0}, Lbou;->C(Lbdk;)Lycb;

    .line 33
    .line 34
    .line 35
    move-result-object p0

    .line 36
    :goto_0
    return-object p0
.end method


# virtual methods
.method public final declared-synchronized a()V
    .locals 1

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget v0, p0, Lrye;->i:I

    .line 3
    .line 4
    if-nez v0, :cond_0

    .line 5
    .line 6
    iget-object v0, p0, Lrye;->h:Landroid/app/Application;

    .line 7
    .line 8
    invoke-static {v0}, Lscp;->b(Landroid/content/Context;)Lscp;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    invoke-virtual {v0}, Lscp;->d()Lycb;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    iput-object v0, p0, Lrye;->e:Lycb;

    .line 17
    .line 18
    :cond_0
    iget v0, p0, Lrye;->i:I

    .line 19
    .line 20
    add-int/lit8 v0, v0, 0x1

    .line 21
    .line 22
    iput v0, p0, Lrye;->i:I
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 23
    .line 24
    monitor-exit p0

    .line 25
    return-void

    .line 26
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 27
    throw v0

    .line 28
    :catchall_0
    move-exception v0

    .line 29
    goto :goto_0
.end method

.method public final declared-synchronized b()V
    .locals 4

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget v0, p0, Lrye;->i:I

    .line 3
    .line 4
    if-lez v0, :cond_0

    .line 5
    .line 6
    add-int/lit8 v0, v0, -0x1

    .line 7
    .line 8
    iput v0, p0, Lrye;->i:I

    .line 9
    .line 10
    if-nez v0, :cond_0

    .line 11
    .line 12
    iget-object v0, p0, Lrye;->e:Lycb;

    .line 13
    .line 14
    if-eqz v0, :cond_0

    .line 15
    .line 16
    new-instance v1, Lqbv;

    .line 17
    .line 18
    const/16 v2, 0x12

    .line 19
    .line 20
    invoke-direct {v1, v2}, Lqbv;-><init>(I)V

    .line 21
    .line 22
    .line 23
    iget-object v2, p0, Lrye;->b:Ljava/util/concurrent/Executor;

    .line 24
    .line 25
    invoke-static {v0, v1, v2}, Lyab;->f(Lycb;Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 26
    .line 27
    .line 28
    move-result-object v0

    .line 29
    new-instance v1, Lfli;

    .line 30
    .line 31
    const/16 v3, 0x14

    .line 32
    .line 33
    invoke-direct {v1, p0, v3}, Lfli;-><init>(Lrye;I)V

    .line 34
    .line 35
    .line 36
    invoke-static {v0, v1, v2}, Lxku;->au(Lycb;Lybn;Ljava/util/concurrent/Executor;)V

    .line 37
    .line 38
    .line 39
    const/4 v0, 0x0

    .line 40
    iput-object v0, p0, Lrye;->e:Lycb;

    .line 41
    .line 42
    iget-object v0, p0, Lrye;->f:Lj$/util/concurrent/ConcurrentHashMap;

    .line 43
    .line 44
    invoke-virtual {v0}, Lj$/util/concurrent/ConcurrentHashMap;->clear()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 45
    .line 46
    .line 47
    monitor-exit p0

    .line 48
    goto :goto_0

    .line 49
    :cond_0
    monitor-exit p0

    .line 50
    :goto_0
    return-void

    .line 51
    :goto_1
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 52
    throw v0

    .line 53
    :catchall_0
    move-exception v0

    .line 54
    goto :goto_1
.end method

.method public final declared-synchronized c()Z
    .locals 1

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Lrye;->e:Lycb;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 3
    .line 4
    monitor-exit p0

    .line 5
    if-eqz v0, :cond_0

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

    .line 11
    :goto_1
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 12
    throw v0

    .line 13
    :catchall_0
    move-exception v0

    .line 14
    goto :goto_1
.end method

.method public final d(Ljava/lang/String;[B[BLsbo;)Lycb;
    .locals 10

    .line 1
    invoke-direct {p0, p1}, Lrye;->i(Ljava/lang/String;)Lryh;

    .line 2
    .line 3
    .line 4
    move-result-object v3

    .line 5
    if-nez v3, :cond_0

    .line 6
    .line 7
    sget-object p0, Lrye;->a:Lxhg;

    .line 8
    .line 9
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    check-cast p0, Lxhd;

    .line 14
    .line 15
    const/16 p2, 0x127

    .line 16
    .line 17
    const-string p3, "MaterializerManager.java"

    .line 18
    .line 19
    const-string p4, "com/google/android/libraries/inputmethod/trainingcache/consumer/materializermanager/MaterializerManager"

    .line 20
    .line 21
    const-string v0, "queryAll"

    .line 22
    .line 23
    invoke-interface {p0, p4, v0, p2, p3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    check-cast p0, Lxhd;

    .line 28
    .line 29
    const-string p2, "Materializer not registered for [%s]."

    .line 30
    .line 31
    invoke-interface {p0, p2, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 32
    .line 33
    .line 34
    invoke-static {p1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 35
    .line 36
    .line 37
    move-result-object p0

    .line 38
    new-instance p1, Ljava/lang/IllegalArgumentException;

    .line 39
    .line 40
    const-string p2, "Materializer not registered for "

    .line 41
    .line 42
    invoke-virtual {p2, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 43
    .line 44
    .line 45
    move-result-object p0

    .line 46
    invoke-direct {p1, p0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 47
    .line 48
    .line 49
    invoke-static {p1}, Lxku;->ah(Ljava/lang/Throwable;)Lycb;

    .line 50
    .line 51
    .line 52
    move-result-object p0

    .line 53
    goto :goto_0

    .line 54
    :cond_0
    invoke-direct {p0, v3}, Lrye;->j(Lryh;)Lycb;

    .line 55
    .line 56
    .line 57
    move-result-object v0

    .line 58
    invoke-static {v0}, Lybv;->v(Lycb;)Lybv;

    .line 59
    .line 60
    .line 61
    move-result-object v0

    .line 62
    new-instance v1, Lkpu;

    .line 63
    .line 64
    const/16 v2, 0x12

    .line 65
    .line 66
    invoke-direct {v1, p0, v2}, Lkpu;-><init>(Ljava/lang/Object;I)V

    .line 67
    .line 68
    .line 69
    iget-object v8, p0, Lrye;->b:Ljava/util/concurrent/Executor;

    .line 70
    .line 71
    invoke-virtual {v0, v1, v8}, Lybv;->x(Lyah;Ljava/util/concurrent/Executor;)Lybv;

    .line 72
    .line 73
    .line 74
    move-result-object v9

    .line 75
    new-instance v0, Ljab;

    .line 76
    .line 77
    const/4 v7, 0x3

    .line 78
    move-object v1, p0

    .line 79
    move-object v2, p1

    .line 80
    move-object v4, p2

    .line 81
    move-object v5, p3

    .line 82
    move-object v6, p4

    .line 83
    invoke-direct/range {v0 .. v7}, Ljab;-><init>(Lrye;Ljava/lang/String;Lryh;[B[BLsbo;I)V

    .line 84
    .line 85
    .line 86
    invoke-virtual {v9, v0, v8}, Lybv;->x(Lyah;Ljava/util/concurrent/Executor;)Lybv;

    .line 87
    .line 88
    .line 89
    move-result-object p0

    .line 90
    :goto_0
    return-object p0
.end method

.method public final declared-synchronized e(Ljava/lang/String;[B[BLlxt;)Z
    .locals 0

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    invoke-virtual {p0, p1, p2, p3, p4}, Lrye;->g(Ljava/lang/String;[B[BLlxt;)Z

    .line 3
    .line 4
    .line 5
    move-result p1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 6
    monitor-exit p0

    .line 7
    return p1

    .line 8
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 9
    throw p1

    .line 10
    :catchall_0
    move-exception p1

    .line 11
    goto :goto_0
.end method

.method public final declared-synchronized g(Ljava/lang/String;[B[BLlxt;)Z
    .locals 11

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    const-string v0, "MaterializerManager.java"

    .line 3
    .line 4
    invoke-direct {p0, p1}, Lrye;->i(Ljava/lang/String;)Lryh;

    .line 5
    .line 6
    .line 7
    move-result-object v3
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 8
    const/4 v1, 0x0

    .line 9
    if-nez v3, :cond_0

    .line 10
    .line 11
    :try_start_1
    sget-object p2, Lrye;->a:Lxhg;

    .line 12
    .line 13
    invoke-virtual {p2}, Lxgw;->d()Lxhu;

    .line 14
    .line 15
    .line 16
    move-result-object p2

    .line 17
    check-cast p2, Lxhd;

    .line 18
    .line 19
    const-string p3, "com/google/android/libraries/inputmethod/trainingcache/consumer/materializermanager/MaterializerManager"

    .line 20
    .line 21
    const-string p4, "startQuery"

    .line 22
    .line 23
    const/16 v2, 0xcb

    .line 24
    .line 25
    invoke-interface {p2, p3, p4, v2, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 26
    .line 27
    .line 28
    move-result-object p2

    .line 29
    check-cast p2, Lxhd;

    .line 30
    .line 31
    const-string p3, "Materializer not registered for [%s]."

    .line 32
    .line 33
    invoke-interface {p2, p3, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 34
    .line 35
    .line 36
    monitor-exit p0

    .line 37
    goto :goto_0

    .line 38
    :cond_0
    :try_start_2
    iget-object v2, p0, Lrye;->e:Lycb;
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 39
    .line 40
    if-nez v2, :cond_1

    .line 41
    .line 42
    :try_start_3
    sget-object p1, Lrye;->a:Lxhg;

    .line 43
    .line 44
    invoke-virtual {p1}, Lxgw;->c()Lxhu;

    .line 45
    .line 46
    .line 47
    move-result-object p1

    .line 48
    check-cast p1, Lxhd;

    .line 49
    .line 50
    const-string p2, "com/google/android/libraries/inputmethod/trainingcache/consumer/materializermanager/MaterializerManager"

    .line 51
    .line 52
    const-string p3, "startQuery"

    .line 53
    .line 54
    const/16 p4, 0xcf

    .line 55
    .line 56
    invoke-interface {p1, p2, p3, p4, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 57
    .line 58
    .line 59
    move-result-object p1

    .line 60
    check-cast p1, Lxhd;

    .line 61
    .line 62
    const-string p2, "storageAdapterFuture is null, please call onCreate() first."

    .line 63
    .line 64
    invoke-interface {p1, p2}, Lxhd;->t(Ljava/lang/String;)V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 65
    .line 66
    .line 67
    monitor-exit p0

    .line 68
    goto :goto_0

    .line 69
    :catchall_0
    move-exception v0

    .line 70
    move-object p1, v0

    .line 71
    move-object v2, p0

    .line 72
    goto :goto_1

    .line 73
    :cond_1
    :try_start_4
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 74
    .line 75
    .line 76
    move-result-object v0

    .line 77
    invoke-virtual {v0}, Lj$/time/Instant;->toEpochMilli()J

    .line 78
    .line 79
    .line 80
    move-result-wide v9

    .line 81
    invoke-direct {p0, v3}, Lrye;->j(Lryh;)Lycb;

    .line 82
    .line 83
    .line 84
    move-result-object v0

    .line 85
    iget-object v1, p0, Lrye;->c:Ljava/util/function/Function;

    .line 86
    .line 87
    invoke-static {v1, p1}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Function;Ljava/lang/Object;)Ljava/lang/Object;

    .line 88
    .line 89
    .line 90
    move-result-object v1

    .line 91
    move-object v5, v1

    .line 92
    check-cast v5, Lycf;

    .line 93
    .line 94
    invoke-static {v0}, Lybv;->v(Lycb;)Lybv;

    .line 95
    .line 96
    .line 97
    move-result-object v0

    .line 98
    new-instance v1, Liwh;
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_1

    .line 99
    .line 100
    const/4 v8, 0x2

    .line 101
    move-object v2, p0

    .line 102
    move-object v4, p1

    .line 103
    move-object v6, p3

    .line 104
    move-object v7, v5

    .line 105
    move-object v5, p2

    .line 106
    :try_start_5
    invoke-direct/range {v1 .. v8}, Liwh;-><init>(Lrye;Lryh;Ljava/lang/String;[B[BLycf;I)V

    .line 107
    .line 108
    .line 109
    move-object v5, v7

    .line 110
    iget-object p0, v2, Lrye;->b:Ljava/util/concurrent/Executor;

    .line 111
    .line 112
    invoke-virtual {v0, v1, p0}, Lybv;->x(Lyah;Ljava/util/concurrent/Executor;)Lybv;

    .line 113
    .line 114
    .line 115
    move-result-object p1

    .line 116
    new-instance v1, Lryc;

    .line 117
    .line 118
    move-object v6, v3

    .line 119
    move-wide v7, v9

    .line 120
    move-object v3, p4

    .line 121
    invoke-direct/range {v1 .. v8}, Lryc;-><init>(Lrye;Llxt;Ljava/lang/String;Lycf;Lryh;J)V

    .line 122
    .line 123
    .line 124
    invoke-static {p1, v1, p0}, Lxku;->au(Lycb;Lybn;Ljava/util/concurrent/Executor;)V
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_2

    .line 125
    .line 126
    .line 127
    monitor-exit v2

    .line 128
    const/4 v1, 0x1

    .line 129
    :goto_0
    return v1

    .line 130
    :catchall_1
    move-exception v0

    .line 131
    move-object v2, p0

    .line 132
    move-object p1, v0

    .line 133
    :goto_1
    :try_start_6
    monitor-exit v2
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_2

    .line 134
    throw p1

    .line 135
    :catchall_2
    move-exception v0

    .line 136
    move-object p1, v0

    .line 137
    goto :goto_1
.end method
