.class public final Lrnh;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/AutoCloseable;


# static fields
.field public static final a:Lxhg;

.field public static final h:Lkwf;

.field private static final i:Landroid/content/ComponentName;


# instance fields
.field public b:Ladds;

.field public final c:Ladci;

.field public final d:Lj$/util/concurrent/ConcurrentHashMap;

.field public final e:Lj$/util/concurrent/ConcurrentHashMap;

.field public final f:Lj$/util/concurrent/ConcurrentHashMap;

.field public g:Lkvx;

.field private final j:Landroid/content/Context;

.field private final k:Lacwc;

.field private l:Landroid/content/ServiceConnection;

.field private final m:Lj$/util/concurrent/ConcurrentHashMap;

.field private final n:Lj$/util/concurrent/ConcurrentHashMap;

.field private final o:Ladno;

.field private p:Lkvu;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    new-instance v0, Lkwf;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lrnh;->h:Lkwf;

    .line 7
    .line 8
    new-instance v0, Landroid/content/ComponentName;

    .line 9
    .line 10
    const-string v1, "com.google.android.as.oss"

    .line 11
    .line 12
    const-string v2, "com.google.android.apps.miphone.astrea.supericon.service.SuperIconRenderService"

    .line 13
    .line 14
    invoke-direct {v0, v1, v2}, Landroid/content/ComponentName;-><init>(Ljava/lang/String;Ljava/lang/String;)V

    .line 15
    .line 16
    .line 17
    sput-object v0, Lrnh;->i:Landroid/content/ComponentName;

    .line 18
    .line 19
    const-string v0, "com/google/android/libraries/inputmethod/supericon/impl/RemoteSuperIconRenderService"

    .line 20
    .line 21
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 22
    .line 23
    .line 24
    move-result-object v0

    .line 25
    sput-object v0, Lrnh;->a:Lxhg;

    .line 26
    .line 27
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lacwc;)V
    .locals 1

    .line 1
    const-string v0, "appContext"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "lightweightContext"

    .line 7
    .line 8
    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 12
    .line 13
    .line 14
    iput-object p1, p0, Lrnh;->j:Landroid/content/Context;

    .line 15
    .line 16
    iput-object p2, p0, Lrnh;->k:Lacwc;

    .line 17
    .line 18
    invoke-static {p2}, Ladcl;->g(Lacwc;)Ladci;

    .line 19
    .line 20
    .line 21
    move-result-object p1

    .line 22
    iput-object p1, p0, Lrnh;->c:Ladci;

    .line 23
    .line 24
    new-instance p1, Ladno;

    .line 25
    .line 26
    invoke-direct {p1}, Ladno;-><init>()V

    .line 27
    .line 28
    .line 29
    iput-object p1, p0, Lrnh;->o:Ladno;

    .line 30
    .line 31
    new-instance p1, Lj$/util/concurrent/ConcurrentHashMap;

    .line 32
    .line 33
    invoke-direct {p1}, Lj$/util/concurrent/ConcurrentHashMap;-><init>()V

    .line 34
    .line 35
    .line 36
    iput-object p1, p0, Lrnh;->d:Lj$/util/concurrent/ConcurrentHashMap;

    .line 37
    .line 38
    new-instance p1, Lj$/util/concurrent/ConcurrentHashMap;

    .line 39
    .line 40
    invoke-direct {p1}, Lj$/util/concurrent/ConcurrentHashMap;-><init>()V

    .line 41
    .line 42
    .line 43
    iput-object p1, p0, Lrnh;->e:Lj$/util/concurrent/ConcurrentHashMap;

    .line 44
    .line 45
    new-instance p1, Lj$/util/concurrent/ConcurrentHashMap;

    .line 46
    .line 47
    invoke-direct {p1}, Lj$/util/concurrent/ConcurrentHashMap;-><init>()V

    .line 48
    .line 49
    .line 50
    iput-object p1, p0, Lrnh;->m:Lj$/util/concurrent/ConcurrentHashMap;

    .line 51
    .line 52
    new-instance p1, Lj$/util/concurrent/ConcurrentHashMap;

    .line 53
    .line 54
    invoke-direct {p1}, Lj$/util/concurrent/ConcurrentHashMap;-><init>()V

    .line 55
    .line 56
    .line 57
    iput-object p1, p0, Lrnh;->f:Lj$/util/concurrent/ConcurrentHashMap;

    .line 58
    .line 59
    new-instance p1, Lj$/util/concurrent/ConcurrentHashMap;

    .line 60
    .line 61
    invoke-direct {p1}, Lj$/util/concurrent/ConcurrentHashMap;-><init>()V

    .line 62
    .line 63
    .line 64
    iput-object p1, p0, Lrnh;->n:Lj$/util/concurrent/ConcurrentHashMap;

    .line 65
    .line 66
    new-instance p0, Ljava/util/concurrent/atomic/AtomicLong;

    .line 67
    .line 68
    const-wide/16 p1, 0x0

    .line 69
    .line 70
    invoke-direct {p0, p1, p2}, Ljava/util/concurrent/atomic/AtomicLong;-><init>(J)V

    .line 71
    .line 72
    .line 73
    return-void
.end method

.method private final m(Lrmg;Ljava/lang/Object;)Z
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    if-eqz p2, :cond_0

    .line 3
    .line 4
    iget-object p0, p0, Lrnh;->n:Lj$/util/concurrent/ConcurrentHashMap;

    .line 5
    .line 6
    iget p1, p1, Lrmg;->I:I

    .line 7
    .line 8
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 9
    .line 10
    .line 11
    move-result-object p1

    .line 12
    invoke-virtual {p0, p1}, Lj$/util/concurrent/ConcurrentHashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    if-eq p0, p2, :cond_0

    .line 17
    .line 18
    const/4 v0, 0x1

    .line 19
    :cond_0
    return v0
.end method

.method private final n(Lkvx;Lrmg;ILandroid/content/res/Configuration;Landroid/window/InputTransferToken;Lacwc;Lrmf;JLjava/lang/Object;)V
    .locals 15

    .line 1
    move-object/from16 v3, p2

    .line 2
    .line 3
    sget-object v0, Lrme;->i:Lomh;

    .line 4
    .line 5
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    check-cast v0, Ljava/lang/Number;

    .line 10
    .line 11
    invoke-virtual {v0}, Ljava/lang/Number;->longValue()J

    .line 12
    .line 13
    .line 14
    move-result-wide v0

    .line 15
    cmp-long v0, p8, v0

    .line 16
    .line 17
    const/4 v12, 0x1

    .line 18
    const/4 v13, 0x0

    .line 19
    if-ltz v0, :cond_1

    .line 20
    .line 21
    move-object/from16 v4, p10

    .line 22
    .line 23
    invoke-virtual {p0, v3, v4}, Lrnh;->i(Lrmg;Ljava/lang/Object;)Z

    .line 24
    .line 25
    .line 26
    move-result v0

    .line 27
    if-nez v0, :cond_0

    .line 28
    .line 29
    iget p0, v3, Lrmg;->I:I

    .line 30
    .line 31
    goto :goto_0

    .line 32
    :cond_0
    invoke-static {v3}, Lkwf;->G(Lrmg;)Lkwb;

    .line 33
    .line 34
    .line 35
    move-result-object v1

    .line 36
    move-object/from16 v5, p6

    .line 37
    .line 38
    move-object/from16 v6, p7

    .line 39
    .line 40
    invoke-virtual {p0, v5, v6, v12, v13}, Lrnh;->a(Lacwc;Lrmf;ILrmq;)Lkvw;

    .line 41
    .line 42
    .line 43
    move-result-object v5

    .line 44
    move-object/from16 v0, p1

    .line 45
    .line 46
    move/from16 v2, p3

    .line 47
    .line 48
    move-object/from16 v3, p4

    .line 49
    .line 50
    move-object/from16 v4, p5

    .line 51
    .line 52
    invoke-virtual/range {v0 .. v5}, Lkvx;->e(Lkwb;ILandroid/content/res/Configuration;Landroid/window/InputTransferToken;Lkvw;)V

    .line 53
    .line 54
    .line 55
    goto :goto_0

    .line 56
    :cond_1
    move-object/from16 v5, p6

    .line 57
    .line 58
    move-object/from16 v6, p7

    .line 59
    .line 60
    move-object/from16 v4, p10

    .line 61
    .line 62
    iget v7, v3, Lrmg;->g:I

    .line 63
    .line 64
    iget-object v0, p0, Lrnh;->m:Lj$/util/concurrent/ConcurrentHashMap;

    .line 65
    .line 66
    invoke-static {v7}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 67
    .line 68
    .line 69
    move-result-object v1

    .line 70
    new-instance v2, Looo;

    .line 71
    .line 72
    const/16 v8, 0x14

    .line 73
    .line 74
    invoke-direct {v2, v8}, Looo;-><init>(I)V

    .line 75
    .line 76
    .line 77
    new-instance v9, Lmon;

    .line 78
    .line 79
    invoke-direct {v9, v2, v8}, Lmon;-><init>(Ljava/lang/Object;I)V

    .line 80
    .line 81
    .line 82
    invoke-static {v0, v1, v9}, Lj$/util/concurrent/ConcurrentMap$-EL;->computeIfAbsent(Ljava/util/concurrent/ConcurrentMap;Ljava/lang/Object;Ljava/util/function/Function;)Ljava/lang/Object;

    .line 83
    .line 84
    .line 85
    move-result-object v0

    .line 86
    move-object v1, v0

    .line 87
    check-cast v1, Ladno;

    .line 88
    .line 89
    iget-object v14, p0, Lrnh;->c:Ladci;

    .line 90
    .line 91
    new-instance v0, Lrmy;

    .line 92
    .line 93
    const/4 v11, 0x0

    .line 94
    move-object v2, p0

    .line 95
    move/from16 v8, p3

    .line 96
    .line 97
    move-object/from16 v9, p4

    .line 98
    .line 99
    move-object/from16 v10, p5

    .line 100
    .line 101
    invoke-direct/range {v0 .. v11}, Lrmy;-><init>(Ladno;Lrnh;Lrmg;Ljava/lang/Object;Lacwc;Lrmf;IILandroid/content/res/Configuration;Landroid/window/InputTransferToken;Lacvx;)V

    .line 102
    .line 103
    .line 104
    const/4 p0, 0x4

    .line 105
    invoke-static {v14, v13, p0, v0, v12}, Lacyz;->n(Ladci;Lacwc;ILacxw;I)Ladds;

    .line 106
    .line 107
    .line 108
    :goto_0
    return-void
.end method


# virtual methods
.method public final a(Lacwc;Lrmf;ILrmq;)Lkvw;
    .locals 13

    .line 1
    move-object/from16 v1, p4

    .line 2
    .line 3
    new-instance v2, Ljava/lang/ref/WeakReference;

    .line 4
    .line 5
    invoke-direct {v2, p0}, Ljava/lang/ref/WeakReference;-><init>(Ljava/lang/Object;)V

    .line 6
    .line 7
    .line 8
    new-instance v3, Ljava/lang/ref/WeakReference;

    .line 9
    .line 10
    invoke-direct {v3, p2}, Ljava/lang/ref/WeakReference;-><init>(Ljava/lang/Object;)V

    .line 11
    .line 12
    .line 13
    iget-object v4, p0, Lrnh;->d:Lj$/util/concurrent/ConcurrentHashMap;

    .line 14
    .line 15
    invoke-interface {v4, p2, p2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 16
    .line 17
    .line 18
    new-instance v4, Lrmv;

    .line 19
    .line 20
    move-object v5, v4

    .line 21
    new-instance v4, Lkmv;

    .line 22
    .line 23
    const/16 v6, 0xf

    .line 24
    .line 25
    invoke-direct {v4, v2, v6}, Lkmv;-><init>(Ljava/lang/Object;I)V

    .line 26
    .line 27
    .line 28
    move-object v6, v5

    .line 29
    new-instance v5, Lrhv;

    .line 30
    .line 31
    const/4 v7, 0x2

    .line 32
    invoke-direct {v5, v3, v1, v2, v7}, Lrhv;-><init>(Ljava/lang/ref/WeakReference;Lrmq;Ljava/lang/ref/WeakReference;I)V

    .line 33
    .line 34
    .line 35
    move-object v7, v6

    .line 36
    new-instance v6, Lkmx;

    .line 37
    .line 38
    const/4 v8, 0x7

    .line 39
    invoke-direct {v6, v2, v8}, Lkmx;-><init>(Ljava/lang/Object;I)V

    .line 40
    .line 41
    .line 42
    move-object v8, v7

    .line 43
    new-instance v7, Lqda;

    .line 44
    .line 45
    const/4 v9, 0x6

    .line 46
    invoke-direct {v7, v2, v9}, Lqda;-><init>(Ljava/lang/Object;I)V

    .line 47
    .line 48
    .line 49
    move-object v9, v8

    .line 50
    new-instance v8, Lqm;

    .line 51
    .line 52
    const/16 v11, 0x13

    .line 53
    .line 54
    invoke-direct {v8, v3, v2, v11}, Lqm;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 55
    .line 56
    .line 57
    move-object v3, v9

    .line 58
    new-instance v9, Lrof;

    .line 59
    .line 60
    const/4 v11, 0x1

    .line 61
    move/from16 v12, p3

    .line 62
    .line 63
    invoke-direct {v9, v1, v2, v12, v11}, Lrof;-><init>(Lrmq;Ljava/lang/ref/WeakReference;II)V

    .line 64
    .line 65
    .line 66
    move-object v1, v3

    .line 67
    iget-object v3, p0, Lrnh;->c:Ladci;

    .line 68
    .line 69
    iget-object v0, p0, Lrnh;->j:Landroid/content/Context;

    .line 70
    .line 71
    move-object v2, v1

    .line 72
    move-object v1, v0

    .line 73
    move-object v0, v2

    .line 74
    move-object v2, p1

    .line 75
    move-object v10, p2

    .line 76
    invoke-direct/range {v0 .. v10}, Lrmv;-><init>(Landroid/content/Context;Lacwc;Ladci;Lacxh;Lacxh;Lacxw;Lacxs;Lacxh;Lacxh;Lrmf;)V

    .line 77
    .line 78
    .line 79
    return-object v0
.end method

.method public final b(Lrmg;ILandroid/content/res/Configuration;Landroid/window/InputTransferToken;Lacwc;Lrmf;Ljava/lang/Object;Lacvx;)Ljava/lang/Object;
    .locals 15

    .line 1
    move-object/from16 v2, p1

    .line 2
    .line 3
    move-object/from16 v3, p7

    .line 4
    .line 5
    move-object/from16 v0, p8

    .line 6
    .line 7
    instance-of v4, v0, Lrna;

    .line 8
    .line 9
    const-string v5, "RemoteSuperIconRenderService.kt"

    .line 10
    .line 11
    if-eqz v4, :cond_0

    .line 12
    .line 13
    move-object v4, v0

    .line 14
    check-cast v4, Lrna;

    .line 15
    .line 16
    iget v6, v4, Lrna;->f:I

    .line 17
    .line 18
    const/high16 v7, -0x80000000

    .line 19
    .line 20
    and-int v8, v6, v7

    .line 21
    .line 22
    if-eqz v8, :cond_0

    .line 23
    .line 24
    sub-int/2addr v6, v7

    .line 25
    iput v6, v4, Lrna;->f:I

    .line 26
    .line 27
    goto :goto_0

    .line 28
    :cond_0
    new-instance v4, Lrna;

    .line 29
    .line 30
    invoke-direct {v4, p0, v0}, Lrna;-><init>(Lrnh;Lacvx;)V

    .line 31
    .line 32
    .line 33
    :goto_0
    iget-object v0, v4, Lrna;->d:Ljava/lang/Object;

    .line 34
    .line 35
    sget-object v6, Lacwf;->a:Lacwf;

    .line 36
    .line 37
    iget v7, v4, Lrna;->f:I

    .line 38
    .line 39
    const/4 v8, 0x1

    .line 40
    const/4 v9, 0x0

    .line 41
    if-eqz v7, :cond_2

    .line 42
    .line 43
    if-ne v7, v8, :cond_1

    .line 44
    .line 45
    iget v2, v4, Lrna;->c:I

    .line 46
    .line 47
    iget-object v3, v4, Lrna;->b:Ljava/lang/Object;

    .line 48
    .line 49
    iget-object v6, v4, Lrna;->j:Lhvw;

    .line 50
    .line 51
    iget-object v7, v4, Lrna;->a:Ljava/lang/Object;

    .line 52
    .line 53
    iget-object v8, v4, Lrna;->i:Landroid/window/InputTransferToken;

    .line 54
    .line 55
    iget-object v10, v4, Lrna;->h:Landroid/content/res/Configuration;

    .line 56
    .line 57
    iget-object v4, v4, Lrna;->g:Lrmg;

    .line 58
    .line 59
    :try_start_0
    invoke-static {v0}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 60
    .line 61
    .line 62
    move-object v11, v4

    .line 63
    move v4, v2

    .line 64
    move-object v2, v3

    .line 65
    move-object v3, v11

    .line 66
    move-object v11, v8

    .line 67
    move-object v8, v6

    .line 68
    move-object v6, v11

    .line 69
    move-object v11, v7

    .line 70
    move-object v7, v10

    .line 71
    goto :goto_1

    .line 72
    :catch_0
    move-exception v0

    .line 73
    move-object v2, v4

    .line 74
    move-object v8, v6

    .line 75
    goto/16 :goto_4

    .line 76
    .line 77
    :cond_1
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 78
    .line 79
    const-string v1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 80
    .line 81
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 82
    .line 83
    .line 84
    throw v0

    .line 85
    :cond_2
    invoke-static {v0}, Lacsp;->P(Ljava/lang/Object;)V

    .line 86
    .line 87
    .line 88
    invoke-direct {p0, v2, v3}, Lrnh;->m(Lrmg;Ljava/lang/Object;)Z

    .line 89
    .line 90
    .line 91
    move-result v0

    .line 92
    if-nez v0, :cond_5

    .line 93
    .line 94
    :try_start_1
    new-instance v0, Ljcr;

    .line 95
    .line 96
    const/16 v7, 0x13

    .line 97
    .line 98
    invoke-direct {v0, p0, v9, v7}, Ljcr;-><init>(Lrnh;Lacvx;I)V

    .line 99
    .line 100
    .line 101
    iput-object v2, v4, Lrna;->g:Lrmg;

    .line 102
    .line 103
    move-object/from16 v7, p3

    .line 104
    .line 105
    iput-object v7, v4, Lrna;->h:Landroid/content/res/Configuration;

    .line 106
    .line 107
    move-object/from16 v10, p4

    .line 108
    .line 109
    iput-object v10, v4, Lrna;->i:Landroid/window/InputTransferToken;
    :try_end_1
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_4

    .line 110
    .line 111
    move-object/from16 v11, p5

    .line 112
    .line 113
    :try_start_2
    iput-object v11, v4, Lrna;->a:Ljava/lang/Object;

    .line 114
    .line 115
    move-object/from16 v12, p6

    .line 116
    .line 117
    check-cast v12, Lhvw;

    .line 118
    .line 119
    iput-object v12, v4, Lrna;->j:Lhvw;

    .line 120
    .line 121
    iput-object v3, v4, Lrna;->b:Ljava/lang/Object;

    .line 122
    .line 123
    move/from16 v12, p2

    .line 124
    .line 125
    iput v12, v4, Lrna;->c:I

    .line 126
    .line 127
    iput v8, v4, Lrna;->f:I

    .line 128
    .line 129
    const-wide/16 v13, 0x7d0

    .line 130
    .line 131
    invoke-static {v13, v14, v0, v4}, Lzyx;->e(JLacxw;Lacvx;)Ljava/lang/Object;

    .line 132
    .line 133
    .line 134
    move-result-object v0
    :try_end_2
    .catch Ljava/lang/Exception; {:try_start_2 .. :try_end_2} :catch_3

    .line 135
    if-eq v0, v6, :cond_6

    .line 136
    .line 137
    move-object v4, v3

    .line 138
    move-object v3, v2

    .line 139
    move-object v2, v4

    .line 140
    move-object/from16 v8, p6

    .line 141
    .line 142
    move-object v6, v10

    .line 143
    move v4, v12

    .line 144
    :goto_1
    :try_start_3
    check-cast v0, Lkvx;

    .line 145
    .line 146
    if-nez v0, :cond_3

    .line 147
    .line 148
    invoke-virtual {p0, v3, v2}, Lrnh;->i(Lrmg;Ljava/lang/Object;)Z

    .line 149
    .line 150
    .line 151
    sget-object v0, Lrnh;->a:Lxhg;

    .line 152
    .line 153
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 154
    .line 155
    .line 156
    move-result-object v0

    .line 157
    const-string v4, "com/google/android/libraries/inputmethod/supericon/impl/RemoteSuperIconRenderService"

    .line 158
    .line 159
    const-string v6, "executeConsentToggleRender"

    .line 160
    .line 161
    const/16 v7, 0x220

    .line 162
    .line 163
    invoke-interface {v0, v4, v6, v7, v5}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 164
    .line 165
    .line 166
    move-result-object v0

    .line 167
    check-cast v0, Lxhd;

    .line 168
    .line 169
    const-string v4, "The remote service is not connected."

    .line 170
    .line 171
    invoke-interface {v0, v4}, Lxhd;->t(Ljava/lang/String;)V

    .line 172
    .line 173
    .line 174
    iget-object v0, p0, Lrnh;->c:Ladci;

    .line 175
    .line 176
    new-instance v4, Lvj;

    .line 177
    .line 178
    const/16 v5, 0x10

    .line 179
    .line 180
    invoke-direct {v4, v8, v9, v5, v9}, Lvj;-><init>(Lrmf;Lacvx;I[B)V

    .line 181
    .line 182
    .line 183
    const/4 v5, 0x0

    .line 184
    const/4 v6, 0x2

    .line 185
    invoke-static {v0, v11, v5, v4, v6}, Lacyz;->n(Ladci;Lacwc;ILacxw;I)Ladds;

    .line 186
    .line 187
    .line 188
    sget-object v6, Lactx;->a:Lactx;

    .line 189
    .line 190
    goto :goto_6

    .line 191
    :cond_3
    iget v5, v3, Lrmg;->g:I

    .line 192
    .line 193
    const/4 v9, 0x3

    .line 194
    if-eq v5, v9, :cond_4

    .line 195
    .line 196
    invoke-virtual {p0, v3, v2}, Lrnh;->i(Lrmg;Ljava/lang/Object;)Z

    .line 197
    .line 198
    .line 199
    sget-object v6, Lactx;->a:Lactx;

    .line 200
    .line 201
    goto :goto_6

    .line 202
    :cond_4
    iget-object v5, p0, Lrnh;->j:Landroid/content/Context;

    .line 203
    .line 204
    const-string v9, "com.google.android.as.oss"

    .line 205
    .line 206
    invoke-static {v5, v9}, Lsle;->a(Landroid/content/Context;Ljava/lang/String;)J

    .line 207
    .line 208
    .line 209
    move-result-wide v9
    :try_end_3
    .catch Ljava/lang/Exception; {:try_start_3 .. :try_end_3} :catch_2

    .line 210
    move-object v1, p0

    .line 211
    move-object v5, v7

    .line 212
    move-object v7, v11

    .line 213
    move-object v11, v2

    .line 214
    move-object v2, v0

    .line 215
    :try_start_4
    invoke-direct/range {v1 .. v11}, Lrnh;->n(Lkvx;Lrmg;ILandroid/content/res/Configuration;Landroid/window/InputTransferToken;Lacwc;Lrmf;JLjava/lang/Object;)V
    :try_end_4
    .catch Ljava/lang/Exception; {:try_start_4 .. :try_end_4} :catch_1

    .line 216
    .line 217
    .line 218
    goto :goto_5

    .line 219
    :catch_1
    move-exception v0

    .line 220
    goto :goto_2

    .line 221
    :catch_2
    move-exception v0

    .line 222
    move-object v7, v11

    .line 223
    move-object v11, v2

    .line 224
    :goto_2
    move-object v2, v3

    .line 225
    move-object v3, v11

    .line 226
    goto :goto_4

    .line 227
    :catch_3
    move-exception v0

    .line 228
    goto :goto_3

    .line 229
    :catch_4
    move-exception v0

    .line 230
    move-object/from16 v11, p5

    .line 231
    .line 232
    :goto_3
    move-object/from16 v8, p6

    .line 233
    .line 234
    move-object v7, v11

    .line 235
    :goto_4
    invoke-virtual {p0, v2, v3}, Lrnh;->i(Lrmg;Ljava/lang/Object;)Z

    .line 236
    .line 237
    .line 238
    invoke-virtual {p0, v0, v7, v8}, Lrnh;->g(Ljava/lang/Exception;Lacwc;Lrmf;)V

    .line 239
    .line 240
    .line 241
    :goto_5
    sget-object v6, Lactx;->a:Lactx;

    .line 242
    .line 243
    goto :goto_6

    .line 244
    :cond_5
    iget v0, v2, Lrmg;->I:I

    .line 245
    .line 246
    sget-object v6, Lactx;->a:Lactx;

    .line 247
    .line 248
    :cond_6
    :goto_6
    return-object v6
.end method

.method public final c(Landroid/window/InputTransferToken;Lrmg;ILandroid/content/res/Configuration;Lacwc;Lrmf;Ljava/lang/Object;Lacvx;)Ljava/lang/Object;
    .locals 17

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    move-object/from16 v2, p2

    .line 4
    .line 5
    move-object/from16 v3, p7

    .line 6
    .line 7
    move-object/from16 v0, p8

    .line 8
    .line 9
    instance-of v4, v0, Lrnb;

    .line 10
    .line 11
    const-string v5, "RemoteSuperIconRenderService.kt"

    .line 12
    .line 13
    if-eqz v4, :cond_0

    .line 14
    .line 15
    move-object v4, v0

    .line 16
    check-cast v4, Lrnb;

    .line 17
    .line 18
    iget v6, v4, Lrnb;->f:I

    .line 19
    .line 20
    const/high16 v7, -0x80000000

    .line 21
    .line 22
    and-int v8, v6, v7

    .line 23
    .line 24
    if-eqz v8, :cond_0

    .line 25
    .line 26
    sub-int/2addr v6, v7

    .line 27
    iput v6, v4, Lrnb;->f:I

    .line 28
    .line 29
    goto :goto_0

    .line 30
    :cond_0
    new-instance v4, Lrnb;

    .line 31
    .line 32
    invoke-direct {v4, v1, v0}, Lrnb;-><init>(Lrnh;Lacvx;)V

    .line 33
    .line 34
    .line 35
    :goto_0
    iget-object v0, v4, Lrnb;->d:Ljava/lang/Object;

    .line 36
    .line 37
    sget-object v6, Lacwf;->a:Lacwf;

    .line 38
    .line 39
    iget v7, v4, Lrnb;->f:I

    .line 40
    .line 41
    const/4 v12, 0x1

    .line 42
    const/4 v13, 0x0

    .line 43
    if-eqz v7, :cond_2

    .line 44
    .line 45
    if-ne v7, v12, :cond_1

    .line 46
    .line 47
    iget v2, v4, Lrnb;->c:I

    .line 48
    .line 49
    iget-object v3, v4, Lrnb;->b:Ljava/lang/Object;

    .line 50
    .line 51
    iget-object v6, v4, Lrnb;->j:Lrnp;

    .line 52
    .line 53
    iget-object v7, v4, Lrnb;->a:Ljava/lang/Object;

    .line 54
    .line 55
    iget-object v8, v4, Lrnb;->i:Landroid/content/res/Configuration;

    .line 56
    .line 57
    iget-object v9, v4, Lrnb;->h:Lrmg;

    .line 58
    .line 59
    iget-object v4, v4, Lrnb;->g:Landroid/window/InputTransferToken;

    .line 60
    .line 61
    :try_start_0
    invoke-static {v0}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 62
    .line 63
    .line 64
    move-object v11, v4

    .line 65
    move v4, v2

    .line 66
    move-object v2, v6

    .line 67
    move-object v6, v11

    .line 68
    move-object v11, v3

    .line 69
    move-object v3, v9

    .line 70
    goto :goto_1

    .line 71
    :catch_0
    move-exception v0

    .line 72
    move-object v8, v6

    .line 73
    goto/16 :goto_5

    .line 74
    .line 75
    :cond_1
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 76
    .line 77
    const-string v1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 78
    .line 79
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 80
    .line 81
    .line 82
    throw v0

    .line 83
    :cond_2
    invoke-static {v0}, Lacsp;->P(Ljava/lang/Object;)V

    .line 84
    .line 85
    .line 86
    invoke-direct {v1, v2, v3}, Lrnh;->m(Lrmg;Ljava/lang/Object;)Z

    .line 87
    .line 88
    .line 89
    move-result v0

    .line 90
    if-nez v0, :cond_6

    .line 91
    .line 92
    :try_start_1
    new-instance v0, Ljcr;

    .line 93
    .line 94
    const/16 v7, 0x14

    .line 95
    .line 96
    invoke-direct {v0, v1, v13, v7, v13}, Ljcr;-><init>(Lrnh;Lacvx;I[B)V

    .line 97
    .line 98
    .line 99
    move-object/from16 v7, p1

    .line 100
    .line 101
    iput-object v7, v4, Lrnb;->g:Landroid/window/InputTransferToken;

    .line 102
    .line 103
    iput-object v2, v4, Lrnb;->h:Lrmg;

    .line 104
    .line 105
    move-object/from16 v8, p4

    .line 106
    .line 107
    iput-object v8, v4, Lrnb;->i:Landroid/content/res/Configuration;
    :try_end_1
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_6

    .line 108
    .line 109
    move-object/from16 v9, p5

    .line 110
    .line 111
    :try_start_2
    iput-object v9, v4, Lrnb;->a:Ljava/lang/Object;

    .line 112
    .line 113
    move-object/from16 v10, p6

    .line 114
    .line 115
    check-cast v10, Lrnp;

    .line 116
    .line 117
    iput-object v10, v4, Lrnb;->j:Lrnp;

    .line 118
    .line 119
    iput-object v3, v4, Lrnb;->b:Ljava/lang/Object;

    .line 120
    .line 121
    move/from16 v10, p3

    .line 122
    .line 123
    iput v10, v4, Lrnb;->c:I

    .line 124
    .line 125
    iput v12, v4, Lrnb;->f:I

    .line 126
    .line 127
    const-wide/16 v14, 0x7d0

    .line 128
    .line 129
    invoke-static {v14, v15, v0, v4}, Lzyx;->e(JLacxw;Lacvx;)Ljava/lang/Object;

    .line 130
    .line 131
    .line 132
    move-result-object v0
    :try_end_2
    .catch Ljava/lang/Exception; {:try_start_2 .. :try_end_2} :catch_5

    .line 133
    if-eq v0, v6, :cond_7

    .line 134
    .line 135
    move-object v11, v3

    .line 136
    move-object v6, v7

    .line 137
    move-object v7, v9

    .line 138
    move v4, v10

    .line 139
    move-object v3, v2

    .line 140
    move-object/from16 v2, p6

    .line 141
    .line 142
    :goto_1
    :try_start_3
    check-cast v0, Lkvx;

    .line 143
    .line 144
    if-nez v0, :cond_3

    .line 145
    .line 146
    invoke-virtual {v1, v3, v11}, Lrnh;->i(Lrmg;Ljava/lang/Object;)Z

    .line 147
    .line 148
    .line 149
    sget-object v0, Lrnh;->a:Lxhg;

    .line 150
    .line 151
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 152
    .line 153
    .line 154
    move-result-object v0

    .line 155
    const-string v4, "com/google/android/libraries/inputmethod/supericon/impl/RemoteSuperIconRenderService"

    .line 156
    .line 157
    const-string v6, "executeRender"

    .line 158
    .line 159
    const/16 v8, 0x1d3

    .line 160
    .line 161
    invoke-interface {v0, v4, v6, v8, v5}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 162
    .line 163
    .line 164
    move-result-object v0

    .line 165
    check-cast v0, Lxhd;

    .line 166
    .line 167
    const-string v4, "The remote service is not connected."

    .line 168
    .line 169
    invoke-interface {v0, v4}, Lxhd;->t(Ljava/lang/String;)V

    .line 170
    .line 171
    .line 172
    iget-object v0, v1, Lrnh;->c:Ladci;

    .line 173
    .line 174
    new-instance v4, Lvj;

    .line 175
    .line 176
    const/16 v5, 0x11

    .line 177
    .line 178
    invoke-direct {v4, v2, v13, v5, v13}, Lvj;-><init>(Lrmf;Lacvx;I[C)V

    .line 179
    .line 180
    .line 181
    const/4 v5, 0x0

    .line 182
    const/4 v6, 0x2

    .line 183
    invoke-static {v0, v7, v5, v4, v6}, Lacyz;->n(Ladci;Lacwc;ILacxw;I)Ladds;

    .line 184
    .line 185
    .line 186
    sget-object v6, Lactx;->a:Lactx;

    .line 187
    .line 188
    return-object v6

    .line 189
    :cond_3
    iget-object v5, v1, Lrnh;->j:Landroid/content/Context;

    .line 190
    .line 191
    const-string v9, "com.google.android.as.oss"

    .line 192
    .line 193
    invoke-static {v5, v9}, Lsle;->a(Landroid/content/Context;Ljava/lang/String;)J

    .line 194
    .line 195
    .line 196
    move-result-wide v9

    .line 197
    sget-object v5, Lrme;->d:Lomh;

    .line 198
    .line 199
    invoke-interface {v5}, Lomh;->g()Ljava/lang/Object;

    .line 200
    .line 201
    .line 202
    move-result-object v5

    .line 203
    check-cast v5, Ljava/lang/Number;

    .line 204
    .line 205
    invoke-virtual {v5}, Ljava/lang/Number;->longValue()J

    .line 206
    .line 207
    .line 208
    move-result-wide v14
    :try_end_3
    .catch Ljava/lang/Exception; {:try_start_3 .. :try_end_3} :catch_4

    .line 209
    cmp-long v5, v9, v14

    .line 210
    .line 211
    if-ltz v5, :cond_4

    .line 212
    .line 213
    move-object v5, v8

    .line 214
    move-object v8, v2

    .line 215
    move-object v2, v0

    .line 216
    :try_start_4
    invoke-direct/range {v1 .. v11}, Lrnh;->n(Lkvx;Lrmg;ILandroid/content/res/Configuration;Landroid/window/InputTransferToken;Lacwc;Lrmf;JLjava/lang/Object;)V

    .line 217
    .line 218
    .line 219
    goto/16 :goto_6

    .line 220
    .line 221
    :cond_4
    move-object v5, v8

    .line 222
    move-object v8, v2

    .line 223
    move-object v2, v0

    .line 224
    invoke-virtual {v1, v3, v11}, Lrnh;->i(Lrmg;Ljava/lang/Object;)Z

    .line 225
    .line 226
    .line 227
    move-result v0

    .line 228
    if-nez v0, :cond_5

    .line 229
    .line 230
    iget v0, v3, Lrmg;->I:I

    .line 231
    .line 232
    sget-object v6, Lactx;->a:Lactx;

    .line 233
    .line 234
    return-object v6

    .line 235
    :cond_5
    iget-object v0, v3, Lrmg;->h:Landroid/graphics/drawable/Icon;

    .line 236
    .line 237
    iget v9, v3, Lrmg;->i:I

    .line 238
    .line 239
    iget v10, v3, Lrmg;->j:I

    .line 240
    .line 241
    iget-object v14, v3, Lrmg;->m:Landroid/graphics/drawable/Icon;

    .line 242
    .line 243
    iget v15, v3, Lrmg;->a:I

    .line 244
    .line 245
    iget v12, v3, Lrmg;->b:I

    .line 246
    .line 247
    iget v13, v3, Lrmg;->c:I
    :try_end_4
    .catch Ljava/lang/Exception; {:try_start_4 .. :try_end_4} :catch_3

    .line 248
    .line 249
    move-object/from16 p1, v11

    .line 250
    .line 251
    :try_start_5
    iget v11, v3, Lrmg;->d:I

    .line 252
    .line 253
    move-object/from16 p2, v2

    .line 254
    .line 255
    iget v2, v3, Lrmg;->e:I

    .line 256
    .line 257
    move-object/from16 p3, v6

    .line 258
    .line 259
    iget v6, v3, Lrmg;->f:I
    :try_end_5
    .catch Ljava/lang/Exception; {:try_start_5 .. :try_end_5} :catch_2

    .line 260
    .line 261
    move-object/from16 p4, v3

    .line 262
    .line 263
    move-object/from16 v16, v5

    .line 264
    .line 265
    const/4 v3, 0x1

    .line 266
    const/4 v5, 0x0

    .line 267
    :try_start_6
    invoke-virtual {v1, v7, v8, v3, v5}, Lrnh;->a(Lacwc;Lrmf;ILrmq;)Lkvw;

    .line 268
    .line 269
    .line 270
    move-result-object v5

    .line 271
    invoke-virtual/range {p2 .. p2}, Lemk;->a()Landroid/os/Parcel;

    .line 272
    .line 273
    .line 274
    move-result-object v3

    .line 275
    invoke-static {v3, v0}, Lemm;->c(Landroid/os/Parcel;Landroid/os/Parcelable;)V

    .line 276
    .line 277
    .line 278
    invoke-virtual {v3, v9}, Landroid/os/Parcel;->writeInt(I)V

    .line 279
    .line 280
    .line 281
    invoke-virtual {v3, v10}, Landroid/os/Parcel;->writeInt(I)V

    .line 282
    .line 283
    .line 284
    invoke-static {v3, v14}, Lemm;->c(Landroid/os/Parcel;Landroid/os/Parcelable;)V

    .line 285
    .line 286
    .line 287
    invoke-virtual {v3, v15}, Landroid/os/Parcel;->writeInt(I)V

    .line 288
    .line 289
    .line 290
    invoke-virtual {v3, v12}, Landroid/os/Parcel;->writeInt(I)V

    .line 291
    .line 292
    .line 293
    invoke-virtual {v3, v13}, Landroid/os/Parcel;->writeInt(I)V

    .line 294
    .line 295
    .line 296
    invoke-virtual {v3, v11}, Landroid/os/Parcel;->writeInt(I)V

    .line 297
    .line 298
    .line 299
    invoke-virtual {v3, v2}, Landroid/os/Parcel;->writeInt(I)V

    .line 300
    .line 301
    .line 302
    invoke-virtual {v3, v6}, Landroid/os/Parcel;->writeInt(I)V

    .line 303
    .line 304
    .line 305
    invoke-virtual {v3, v4}, Landroid/os/Parcel;->writeInt(I)V

    .line 306
    .line 307
    .line 308
    move-object/from16 v0, v16

    .line 309
    .line 310
    invoke-static {v3, v0}, Lemm;->c(Landroid/os/Parcel;Landroid/os/Parcelable;)V

    .line 311
    .line 312
    .line 313
    move-object/from16 v6, p3

    .line 314
    .line 315
    invoke-static {v3, v6}, Lemm;->c(Landroid/os/Parcel;Landroid/os/Parcelable;)V

    .line 316
    .line 317
    .line 318
    invoke-static {v3, v5}, Lemm;->d(Landroid/os/Parcel;Landroid/os/IInterface;)V

    .line 319
    .line 320
    .line 321
    move-object/from16 v2, p2

    .line 322
    .line 323
    const/4 v0, 0x1

    .line 324
    invoke-virtual {v2, v0, v3}, Lemk;->D(ILandroid/os/Parcel;)V
    :try_end_6
    .catch Ljava/lang/Exception; {:try_start_6 .. :try_end_6} :catch_1

    .line 325
    .line 326
    .line 327
    goto :goto_6

    .line 328
    :catch_1
    move-exception v0

    .line 329
    goto :goto_3

    .line 330
    :catch_2
    move-exception v0

    .line 331
    move-object/from16 p4, v3

    .line 332
    .line 333
    goto :goto_3

    .line 334
    :catch_3
    move-exception v0

    .line 335
    goto :goto_2

    .line 336
    :catch_4
    move-exception v0

    .line 337
    move-object v8, v2

    .line 338
    :goto_2
    move-object/from16 p4, v3

    .line 339
    .line 340
    move-object/from16 p1, v11

    .line 341
    .line 342
    :goto_3
    move-object/from16 v3, p1

    .line 343
    .line 344
    move-object/from16 v9, p4

    .line 345
    .line 346
    goto :goto_5

    .line 347
    :catch_5
    move-exception v0

    .line 348
    goto :goto_4

    .line 349
    :catch_6
    move-exception v0

    .line 350
    move-object/from16 v9, p5

    .line 351
    .line 352
    :goto_4
    move-object/from16 v8, p6

    .line 353
    .line 354
    move-object v7, v9

    .line 355
    move-object v9, v2

    .line 356
    :goto_5
    invoke-virtual {v1, v9, v3}, Lrnh;->i(Lrmg;Ljava/lang/Object;)Z

    .line 357
    .line 358
    .line 359
    invoke-virtual {v1, v0, v7, v8}, Lrnh;->g(Ljava/lang/Exception;Lacwc;Lrmf;)V

    .line 360
    .line 361
    .line 362
    :goto_6
    sget-object v6, Lactx;->a:Lactx;

    .line 363
    .line 364
    goto :goto_7

    .line 365
    :cond_6
    iget v0, v2, Lrmg;->I:I

    .line 366
    .line 367
    sget-object v6, Lactx;->a:Lactx;

    .line 368
    .line 369
    :cond_7
    :goto_7
    return-object v6
.end method

.method public final close()V
    .locals 6

    .line 1
    iget-object v0, p0, Lrnh;->e:Lj$/util/concurrent/ConcurrentHashMap;

    .line 2
    .line 3
    invoke-interface {v0}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-interface {v0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 12
    .line 13
    .line 14
    move-result v1

    .line 15
    if-eqz v1, :cond_0

    .line 16
    .line 17
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    check-cast v1, Ljava/util/Map$Entry;

    .line 22
    .line 23
    invoke-interface {v1}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 24
    .line 25
    .line 26
    move-result-object v2

    .line 27
    check-cast v2, Lkvz;

    .line 28
    .line 29
    invoke-interface {v1}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 30
    .line 31
    .line 32
    move-result-object v1

    .line 33
    check-cast v1, Lrmp;

    .line 34
    .line 35
    invoke-virtual {v1}, Lrmp;->a()V

    .line 36
    .line 37
    .line 38
    :try_start_0
    iget v1, v1, Lrmp;->a:I

    .line 39
    .line 40
    invoke-virtual {v2, v1}, Lkvz;->e(I)V
    :try_end_0
    .catch Landroid/os/RemoteException; {:try_start_0 .. :try_end_0} :catch_0

    .line 41
    .line 42
    .line 43
    goto :goto_1

    .line 44
    :catch_0
    move-exception v1

    .line 45
    sget-object v2, Lrnh;->a:Lxhg;

    .line 46
    .line 47
    invoke-virtual {v2}, Lxgw;->c()Lxhu;

    .line 48
    .line 49
    .line 50
    move-result-object v2

    .line 51
    check-cast v2, Lxhd;

    .line 52
    .line 53
    invoke-interface {v2, v1}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 54
    .line 55
    .line 56
    move-result-object v1

    .line 57
    const/16 v2, 0x83

    .line 58
    .line 59
    const-string v3, "RemoteSuperIconRenderService.kt"

    .line 60
    .line 61
    const-string v4, "com/google/android/libraries/inputmethod/supericon/impl/RemoteSuperIconRenderService"

    .line 62
    .line 63
    const-string v5, "close"

    .line 64
    .line 65
    invoke-interface {v1, v4, v5, v2, v3}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 66
    .line 67
    .line 68
    move-result-object v1

    .line 69
    check-cast v1, Lxhd;

    .line 70
    .line 71
    const-string v2, "RemoteException when releasing host"

    .line 72
    .line 73
    invoke-interface {v1, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 74
    .line 75
    .line 76
    :goto_1
    goto :goto_0

    .line 77
    :cond_0
    iget-object v0, p0, Lrnh;->c:Ladci;

    .line 78
    .line 79
    const/4 v1, 0x0

    .line 80
    invoke-static {v0, v1}, Ladcl;->i(Ladci;Ljava/util/concurrent/CancellationException;)V

    .line 81
    .line 82
    .line 83
    iget-object v0, p0, Lrnh;->n:Lj$/util/concurrent/ConcurrentHashMap;

    .line 84
    .line 85
    invoke-virtual {v0}, Lj$/util/concurrent/ConcurrentHashMap;->clear()V

    .line 86
    .line 87
    .line 88
    invoke-virtual {p0}, Lrnh;->k()V

    .line 89
    .line 90
    .line 91
    iget-object p0, p0, Lrnh;->d:Lj$/util/concurrent/ConcurrentHashMap;

    .line 92
    .line 93
    invoke-virtual {p0}, Lj$/util/concurrent/ConcurrentHashMap;->clear()V

    .line 94
    .line 95
    .line 96
    return-void
.end method

.method public final d(Lacvx;)Ljava/lang/Object;
    .locals 11

    .line 1
    const-string v0, "bind"

    .line 2
    .line 3
    const-string v1, "com/google/android/libraries/inputmethod/supericon/impl/RemoteSuperIconRenderService"

    .line 4
    .line 5
    instance-of v2, p1, Lrnc;

    .line 6
    .line 7
    const-string v3, "RemoteSuperIconRenderService.kt"

    .line 8
    .line 9
    if-eqz v2, :cond_0

    .line 10
    .line 11
    move-object v2, p1

    .line 12
    check-cast v2, Lrnc;

    .line 13
    .line 14
    iget v4, v2, Lrnc;->c:I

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
    iput v4, v2, Lrnc;->c:I

    .line 24
    .line 25
    goto :goto_0

    .line 26
    :cond_0
    new-instance v2, Lrnc;

    .line 27
    .line 28
    invoke-direct {v2, p0, p1}, Lrnc;-><init>(Lrnh;Lacvx;)V

    .line 29
    .line 30
    .line 31
    :goto_0
    iget-object p1, v2, Lrnc;->a:Ljava/lang/Object;

    .line 32
    .line 33
    sget-object v4, Lacwf;->a:Lacwf;

    .line 34
    .line 35
    iget v5, v2, Lrnc;->c:I

    .line 36
    .line 37
    const/4 v6, 0x2

    .line 38
    const/4 v7, 0x1

    .line 39
    if-eqz v5, :cond_3

    .line 40
    .line 41
    if-eq v5, v7, :cond_2

    .line 42
    .line 43
    if-ne v5, v6, :cond_1

    .line 44
    .line 45
    iget-object p0, v2, Lrnc;->d:Ladno;

    .line 46
    .line 47
    :try_start_0
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 48
    .line 49
    .line 50
    goto/16 :goto_3

    .line 51
    .line 52
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 53
    .line 54
    const-string p1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 55
    .line 56
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 57
    .line 58
    .line 59
    throw p0

    .line 60
    :cond_2
    iget-object v5, v2, Lrnc;->d:Ladno;

    .line 61
    .line 62
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 63
    .line 64
    .line 65
    move-object p1, v5

    .line 66
    goto :goto_1

    .line 67
    :cond_3
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 68
    .line 69
    .line 70
    iget-object p1, p0, Lrnh;->g:Lkvx;

    .line 71
    .line 72
    if-eqz p1, :cond_4

    .line 73
    .line 74
    move-object v4, p1

    .line 75
    return-object v4

    .line 76
    :cond_4
    iget-object p1, p0, Lrnh;->o:Ladno;

    .line 77
    .line 78
    iput-object p1, v2, Lrnc;->d:Ladno;

    .line 79
    .line 80
    iput v7, v2, Lrnc;->c:I

    .line 81
    .line 82
    invoke-virtual {p1, v2}, Ladno;->b(Lacvx;)Ljava/lang/Object;

    .line 83
    .line 84
    .line 85
    move-result-object v5

    .line 86
    if-eq v5, v4, :cond_7

    .line 87
    .line 88
    :goto_1
    :try_start_1
    iget-object v5, p0, Lrnh;->g:Lkvx;

    .line 89
    .line 90
    if-eqz v5, :cond_5

    .line 91
    .line 92
    move-object v4, v5

    .line 93
    goto/16 :goto_4

    .line 94
    .line 95
    :cond_5
    iput-object p1, v2, Lrnc;->d:Ladno;

    .line 96
    .line 97
    iput v6, v2, Lrnc;->c:I

    .line 98
    .line 99
    new-instance v5, Ladbs;

    .line 100
    .line 101
    invoke-static {v2}, Lzws;->D(Lacvx;)Lacvx;

    .line 102
    .line 103
    .line 104
    move-result-object v2

    .line 105
    invoke-direct {v5, v2, v7}, Ladbs;-><init>(Lacvx;I)V

    .line 106
    .line 107
    .line 108
    invoke-virtual {v5}, Ladbs;->A()V

    .line 109
    .line 110
    .line 111
    new-instance v2, Lrmx;

    .line 112
    .line 113
    invoke-direct {v2, p0, v5}, Lrmx;-><init>(Lrnh;Ladbr;)V

    .line 114
    .line 115
    .line 116
    iput-object v2, p0, Lrnh;->l:Landroid/content/ServiceConnection;

    .line 117
    .line 118
    sget-object v6, Lrnh;->a:Lxhg;

    .line 119
    .line 120
    invoke-virtual {v6}, Lxgw;->b()Lxhu;

    .line 121
    .line 122
    .line 123
    move-result-object v8

    .line 124
    const/16 v9, 0x53c

    .line 125
    .line 126
    invoke-interface {v8, v1, v0, v9, v3}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 127
    .line 128
    .line 129
    move-result-object v8

    .line 130
    check-cast v8, Lxhd;

    .line 131
    .line 132
    invoke-interface {v8, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 133
    .line 134
    .line 135
    new-instance v8, Landroid/content/Intent;

    .line 136
    .line 137
    invoke-direct {v8}, Landroid/content/Intent;-><init>()V

    .line 138
    .line 139
    .line 140
    sget-object v9, Lrnh;->i:Landroid/content/ComponentName;

    .line 141
    .line 142
    invoke-virtual {v8, v9}, Landroid/content/Intent;->setComponent(Landroid/content/ComponentName;)Landroid/content/Intent;
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 143
    .line 144
    .line 145
    :try_start_2
    iget-object v9, p0, Lrnh;->j:Landroid/content/Context;

    .line 146
    .line 147
    invoke-virtual {v9, v8, v2, v7}, Landroid/content/Context;->bindService(Landroid/content/Intent;Landroid/content/ServiceConnection;I)Z

    .line 148
    .line 149
    .line 150
    move-result v7

    .line 151
    if-nez v7, :cond_6

    .line 152
    .line 153
    invoke-virtual {p0}, Lrnh;->k()V
    :try_end_2
    .catch Ljava/lang/Exception; {:try_start_2 .. :try_end_2} :catch_0
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 154
    .line 155
    .line 156
    goto :goto_2

    .line 157
    :catch_0
    move-exception v6

    .line 158
    :try_start_3
    invoke-virtual {p0}, Lrnh;->k()V

    .line 159
    .line 160
    .line 161
    sget-object v7, Lrnh;->a:Lxhg;

    .line 162
    .line 163
    invoke-virtual {v7}, Lxgw;->d()Lxhu;

    .line 164
    .line 165
    .line 166
    move-result-object v8

    .line 167
    check-cast v8, Lxhd;

    .line 168
    .line 169
    invoke-interface {v8, v6}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 170
    .line 171
    .line 172
    move-result-object v6

    .line 173
    const/16 v8, 0x549

    .line 174
    .line 175
    invoke-interface {v6, v1, v0, v8, v3}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 176
    .line 177
    .line 178
    move-result-object v0

    .line 179
    check-cast v0, Lxhd;

    .line 180
    .line 181
    const-string v6, "Unable to bind service."

    .line 182
    .line 183
    invoke-interface {v0, v6}, Lxhd;->t(Ljava/lang/String;)V

    .line 184
    .line 185
    .line 186
    move-object v6, v7

    .line 187
    :goto_2
    invoke-virtual {v6}, Lxgw;->c()Lxhu;

    .line 188
    .line 189
    .line 190
    move-result-object v0

    .line 191
    const-string v6, "getService$<anonymous>$<anonymous>"

    .line 192
    .line 193
    const/16 v7, 0x52d

    .line 194
    .line 195
    invoke-interface {v0, v1, v6, v7, v3}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 196
    .line 197
    .line 198
    move-result-object v0

    .line 199
    check-cast v0, Lxhd;

    .line 200
    .line 201
    const-string v1, "Failed to bind to service"

    .line 202
    .line 203
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 204
    .line 205
    .line 206
    invoke-virtual {v2}, Lrmx;->a()Ladbr;

    .line 207
    .line 208
    .line 209
    invoke-interface {v5}, Ladbr;->j()Z

    .line 210
    .line 211
    .line 212
    move-result v0

    .line 213
    if-eqz v0, :cond_6

    .line 214
    .line 215
    const/4 v0, 0x0

    .line 216
    invoke-interface {v5, v0}, Lacvx;->dp(Ljava/lang/Object;)V

    .line 217
    .line 218
    .line 219
    :cond_6
    new-instance v0, Lrnd;

    .line 220
    .line 221
    const/4 v1, 0x0

    .line 222
    invoke-direct {v0, v2, p0, v1}, Lrnd;-><init>(Lrmx;Lrnh;I)V

    .line 223
    .line 224
    .line 225
    invoke-interface {v5, v0}, Ladbr;->f(Lacxs;)V

    .line 226
    .line 227
    .line 228
    invoke-virtual {v5}, Ladbs;->n()Ljava/lang/Object;

    .line 229
    .line 230
    .line 231
    move-result-object p0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 232
    if-eq p0, v4, :cond_7

    .line 233
    .line 234
    move-object v10, p1

    .line 235
    move-object p1, p0

    .line 236
    move-object p0, v10

    .line 237
    :goto_3
    :try_start_4
    check-cast p1, Lkvx;
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_0

    .line 238
    .line 239
    move-object v4, p1

    .line 240
    move-object p1, p0

    .line 241
    :goto_4
    invoke-virtual {p1}, Ladno;->d()V

    .line 242
    .line 243
    .line 244
    goto :goto_6

    .line 245
    :catchall_0
    move-exception p1

    .line 246
    goto :goto_5

    .line 247
    :catchall_1
    move-exception p0

    .line 248
    move-object v10, p1

    .line 249
    move-object p1, p0

    .line 250
    move-object p0, v10

    .line 251
    :goto_5
    invoke-virtual {p0}, Ladno;->d()V

    .line 252
    .line 253
    .line 254
    throw p1

    .line 255
    :cond_7
    :goto_6
    return-object v4
.end method

.method public final e(Lrmg;)Ljava/lang/Object;
    .locals 5

    .line 1
    iget v0, p1, Lrmg;->I:I

    .line 2
    .line 3
    iget p1, p1, Lrmg;->g:I

    .line 4
    .line 5
    if-ne v0, p1, :cond_0

    .line 6
    .line 7
    sget-object p0, Lrnh;->a:Lxhg;

    .line 8
    .line 9
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    const/16 v1, 0x16a

    .line 14
    .line 15
    const-string v2, "RemoteSuperIconRenderService.kt"

    .line 16
    .line 17
    const-string v3, "com/google/android/libraries/inputmethod/supericon/impl/RemoteSuperIconRenderService"

    .line 18
    .line 19
    const-string v4, "registerPendingRequestKey"

    .line 20
    .line 21
    invoke-interface {p0, v3, v4, v1, v2}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    check-cast p0, Lxhd;

    .line 26
    .line 27
    const-string v1, "requestKey (%d) should not equal uiType (%d)"

    .line 28
    .line 29
    invoke-interface {p0, v1, v0, p1}, Lxhd;->z(Ljava/lang/String;II)V

    .line 30
    .line 31
    .line 32
    const/4 p0, 0x0

    .line 33
    goto :goto_0

    .line 34
    :cond_0
    new-instance p1, Ljava/lang/Object;

    .line 35
    .line 36
    invoke-direct {p1}, Ljava/lang/Object;-><init>()V

    .line 37
    .line 38
    .line 39
    iget-object p0, p0, Lrnh;->n:Lj$/util/concurrent/ConcurrentHashMap;

    .line 40
    .line 41
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 42
    .line 43
    .line 44
    move-result-object v0

    .line 45
    invoke-interface {p0, v0, p1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 46
    .line 47
    .line 48
    move-object p0, p1

    .line 49
    :goto_0
    return-object p0
.end method

.method public final declared-synchronized f()Ladds;
    .locals 1

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Lrnh;->b:Ladds;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 3
    .line 4
    monitor-exit p0

    .line 5
    return-object v0

    .line 6
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 7
    throw v0

    .line 8
    :catchall_0
    move-exception v0

    .line 9
    goto :goto_0
.end method

.method public final g(Ljava/lang/Exception;Lacwc;Lrmf;)V
    .locals 9

    .line 1
    iget-object v0, p0, Lrnh;->d:Lj$/util/concurrent/ConcurrentHashMap;

    .line 2
    .line 3
    invoke-virtual {v0, p3}, Lj$/util/concurrent/ConcurrentHashMap;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    instance-of v0, p1, Ljava/util/concurrent/CancellationException;

    .line 7
    .line 8
    if-eqz v0, :cond_0

    .line 9
    .line 10
    instance-of v0, p1, Ladfe;

    .line 11
    .line 12
    if-nez v0, :cond_0

    .line 13
    .line 14
    throw p1

    .line 15
    :cond_0
    instance-of v0, p1, Landroid/os/RemoteException;

    .line 16
    .line 17
    const/4 v1, 0x2

    .line 18
    const/4 v2, 0x0

    .line 19
    if-eqz v0, :cond_1

    .line 20
    .line 21
    new-instance v0, Lrmw;

    .line 22
    .line 23
    const/4 v3, 0x4

    .line 24
    const-string v4, "remote render service feature is disabled"

    .line 25
    .line 26
    invoke-direct {v0, v3, v4}, Lrmw;-><init>(ILjava/lang/String;)V

    .line 27
    .line 28
    .line 29
    goto :goto_0

    .line 30
    :cond_1
    instance-of v0, p1, Ljava/lang/SecurityException;

    .line 31
    .line 32
    if-eqz v0, :cond_2

    .line 33
    .line 34
    new-instance v0, Lrmw;

    .line 35
    .line 36
    const/4 v3, 0x5

    .line 37
    const-string v4, "the caller is not authorized"

    .line 38
    .line 39
    invoke-direct {v0, v3, v4}, Lrmw;-><init>(ILjava/lang/String;)V

    .line 40
    .line 41
    .line 42
    goto :goto_0

    .line 43
    :cond_2
    instance-of v0, p1, Ladfe;

    .line 44
    .line 45
    if-eqz v0, :cond_3

    .line 46
    .line 47
    new-instance v0, Lrmw;

    .line 48
    .line 49
    const-string v3, "Service connection timed out"

    .line 50
    .line 51
    invoke-direct {v0, v1, v3}, Lrmw;-><init>(ILjava/lang/String;)V

    .line 52
    .line 53
    .line 54
    goto :goto_0

    .line 55
    :cond_3
    new-instance v0, Lrmw;

    .line 56
    .line 57
    const-string v3, "cannot connect remote render service"

    .line 58
    .line 59
    invoke-direct {v0, v2, v3}, Lrmw;-><init>(ILjava/lang/String;)V

    .line 60
    .line 61
    .line 62
    :goto_0
    sget-object v3, Lrnh;->a:Lxhg;

    .line 63
    .line 64
    invoke-virtual {v3}, Lxgw;->d()Lxhu;

    .line 65
    .line 66
    .line 67
    move-result-object v3

    .line 68
    check-cast v3, Lxhd;

    .line 69
    .line 70
    invoke-interface {v3, p1}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 71
    .line 72
    .line 73
    move-result-object p1

    .line 74
    const/16 v3, 0x2ec

    .line 75
    .line 76
    const-string v4, "RemoteSuperIconRenderService.kt"

    .line 77
    .line 78
    const-string v5, "com/google/android/libraries/inputmethod/supericon/impl/RemoteSuperIconRenderService"

    .line 79
    .line 80
    const-string v6, "handleRenderException"

    .line 81
    .line 82
    invoke-interface {p1, v5, v6, v3, v4}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 83
    .line 84
    .line 85
    move-result-object p1

    .line 86
    check-cast p1, Lxhd;

    .line 87
    .line 88
    iget-object v6, v0, Lrmw;->b:Ljava/lang/String;

    .line 89
    .line 90
    const-string v3, "%s"

    .line 91
    .line 92
    invoke-interface {p1, v3, v6}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 93
    .line 94
    .line 95
    iget-object p0, p0, Lrnh;->c:Ladci;

    .line 96
    .line 97
    new-instance v3, Lrne;

    .line 98
    .line 99
    iget v5, v0, Lrmw;->a:I

    .line 100
    .line 101
    const/4 v7, 0x0

    .line 102
    const/4 v8, 0x0

    .line 103
    move-object v4, p3

    .line 104
    invoke-direct/range {v3 .. v8}, Lrne;-><init>(Lrmf;ILjava/lang/String;Lacvx;I)V

    .line 105
    .line 106
    .line 107
    invoke-static {p0, p2, v2, v3, v1}, Lacyz;->n(Ladci;Lacwc;ILacxw;I)Ladds;

    .line 108
    .line 109
    .line 110
    return-void
.end method

.method public final h(ILrmq;)V
    .locals 3

    .line 1
    iget-object v0, p0, Lrnh;->f:Lj$/util/concurrent/ConcurrentHashMap;

    .line 2
    .line 3
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    invoke-virtual {v0, p1, p2}, Lj$/util/concurrent/ConcurrentHashMap;->remove(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 8
    .line 9
    .line 10
    monitor-enter p2

    .line 11
    :try_start_0
    iget-object p1, p2, Lrmq;->a:Lrmf;

    .line 12
    .line 13
    const/4 v0, 0x0

    .line 14
    iput-object v0, p2, Lrmq;->a:Lrmf;

    .line 15
    .line 16
    if-eqz p1, :cond_0

    .line 17
    .line 18
    const/4 v1, 0x1

    .line 19
    iput-boolean v1, p2, Lrmq;->d:Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 20
    .line 21
    :cond_0
    monitor-exit p2

    .line 22
    iget-object v1, p2, Lrmq;->e:Laddu;

    .line 23
    .line 24
    invoke-virtual {v1}, Laddu;->b()V

    .line 25
    .line 26
    .line 27
    if-eqz p1, :cond_1

    .line 28
    .line 29
    iget-object v1, p0, Lrnh;->d:Lj$/util/concurrent/ConcurrentHashMap;

    .line 30
    .line 31
    invoke-virtual {v1, p1}, Lj$/util/concurrent/ConcurrentHashMap;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 32
    .line 33
    .line 34
    move-result-object v1

    .line 35
    if-eqz v1, :cond_1

    .line 36
    .line 37
    iget-object v1, p0, Lrnh;->n:Lj$/util/concurrent/ConcurrentHashMap;

    .line 38
    .line 39
    iget v2, p2, Lrmq;->b:I

    .line 40
    .line 41
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 42
    .line 43
    .line 44
    move-result-object v2

    .line 45
    invoke-virtual {v1, v2}, Lj$/util/concurrent/ConcurrentHashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 46
    .line 47
    .line 48
    move-result-object v1

    .line 49
    if-nez v1, :cond_1

    .line 50
    .line 51
    iget-object p0, p0, Lrnh;->c:Ladci;

    .line 52
    .line 53
    iget-object p2, p2, Lrmq;->c:Lacwc;

    .line 54
    .line 55
    new-instance v1, Lvj;

    .line 56
    .line 57
    const/16 v2, 0x12

    .line 58
    .line 59
    invoke-direct {v1, p1, v0, v2, v0}, Lvj;-><init>(Lrmf;Lacvx;I[S)V

    .line 60
    .line 61
    .line 62
    const/4 p1, 0x2

    .line 63
    const/4 v0, 0x0

    .line 64
    invoke-static {p0, p2, v0, v1, p1}, Lacyz;->n(Ladci;Lacwc;ILacxw;I)Ladds;

    .line 65
    .line 66
    .line 67
    :cond_1
    return-void

    .line 68
    :catchall_0
    move-exception p0

    .line 69
    monitor-exit p2

    .line 70
    throw p0
.end method

.method public final i(Lrmg;Ljava/lang/Object;)Z
    .locals 0

    .line 1
    if-nez p2, :cond_0

    .line 2
    .line 3
    const/4 p0, 0x1

    .line 4
    goto :goto_0

    .line 5
    :cond_0
    iget-object p0, p0, Lrnh;->n:Lj$/util/concurrent/ConcurrentHashMap;

    .line 6
    .line 7
    iget p1, p1, Lrmg;->I:I

    .line 8
    .line 9
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 10
    .line 11
    .line 12
    move-result-object p1

    .line 13
    invoke-virtual {p0, p1, p2}, Lj$/util/concurrent/ConcurrentHashMap;->remove(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 14
    .line 15
    .line 16
    move-result p0

    .line 17
    :goto_0
    return p0
.end method

.method public final j(Ljava/lang/Object;Lacxs;)V
    .locals 10

    .line 1
    sget-object v0, Lrme;->q:Lomh;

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
    const/4 v1, 0x3

    .line 14
    const/4 v2, 0x0

    .line 15
    const/4 v3, 0x0

    .line 16
    if-nez v0, :cond_0

    .line 17
    .line 18
    iget-object v0, p0, Lrnh;->c:Ladci;

    .line 19
    .line 20
    new-instance v4, Laeq;

    .line 21
    .line 22
    const/4 v8, 0x0

    .line 23
    const/16 v9, 0x9

    .line 24
    .line 25
    move-object v5, p0

    .line 26
    move-object v6, p1

    .line 27
    move-object v7, p2

    .line 28
    invoke-direct/range {v4 .. v9}, Laeq;-><init>(Lrnh;Ljava/lang/Object;Lacxs;Lacvx;I)V

    .line 29
    .line 30
    .line 31
    invoke-static {v0, v3, v2, v4, v1}, Lacyz;->n(Ladci;Lacwc;ILacxw;I)Ladds;

    .line 32
    .line 33
    .line 34
    goto :goto_0

    .line 35
    :cond_0
    move-object v5, p0

    .line 36
    move-object v6, p1

    .line 37
    move-object v7, p2

    .line 38
    monitor-enter v5

    .line 39
    move-object v8, v5

    .line 40
    :try_start_0
    iget-object v5, v8, Lrnh;->b:Ladds;

    .line 41
    .line 42
    iget-object p0, v8, Lrnh;->c:Ladci;

    .line 43
    .line 44
    new-instance v4, Lrmz;

    .line 45
    .line 46
    const/4 v9, 0x0

    .line 47
    invoke-direct/range {v4 .. v9}, Lrmz;-><init>(Ladds;Ljava/lang/Object;Lacxs;Lrnh;Lacvx;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 48
    .line 49
    .line 50
    move-object v5, v8

    .line 51
    :try_start_1
    invoke-static {p0, v3, v2, v4, v1}, Lacyz;->n(Ladci;Lacwc;ILacxw;I)Ladds;

    .line 52
    .line 53
    .line 54
    move-result-object p0

    .line 55
    iput-object p0, v5, Lrnh;->b:Ladds;
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 56
    .line 57
    monitor-exit v5

    .line 58
    :goto_0
    return-void

    .line 59
    :catchall_0
    move-exception v0

    .line 60
    goto :goto_1

    .line 61
    :catchall_1
    move-exception v0

    .line 62
    move-object v5, v8

    .line 63
    :goto_1
    move-object p0, v0

    .line 64
    monitor-exit v5

    .line 65
    throw p0
.end method

.method public final k()V
    .locals 6

    .line 1
    sget-object v0, Lrnh;->a:Lxhg;

    .line 2
    .line 3
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    const-string v1, "com/google/android/libraries/inputmethod/supericon/impl/RemoteSuperIconRenderService"

    .line 8
    .line 9
    const-string v2, "unbindInternal"

    .line 10
    .line 11
    const-string v3, "RemoteSuperIconRenderService.kt"

    .line 12
    .line 13
    const/16 v4, 0x558

    .line 14
    .line 15
    invoke-interface {v0, v1, v2, v4, v3}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    check-cast v0, Lxhd;

    .line 20
    .line 21
    const-string v1, "unbind"

    .line 22
    .line 23
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 24
    .line 25
    .line 26
    monitor-enter p0

    .line 27
    const/4 v0, 0x0

    .line 28
    :try_start_0
    iput-object v0, p0, Lrnh;->g:Lkvx;

    .line 29
    .line 30
    iget-object v1, p0, Lrnh;->e:Lj$/util/concurrent/ConcurrentHashMap;

    .line 31
    .line 32
    invoke-virtual {v1}, Lj$/util/concurrent/ConcurrentHashMap;->values()Ljava/util/Collection;

    .line 33
    .line 34
    .line 35
    move-result-object v2

    .line 36
    invoke-interface {v2}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 37
    .line 38
    .line 39
    move-result-object v2

    .line 40
    :goto_0
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 41
    .line 42
    .line 43
    move-result v4

    .line 44
    if-eqz v4, :cond_0

    .line 45
    .line 46
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 47
    .line 48
    .line 49
    move-result-object v4

    .line 50
    const-string v5, "next(...)"

    .line 51
    .line 52
    invoke-static {v4, v5}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 53
    .line 54
    .line 55
    check-cast v4, Lrmp;

    .line 56
    .line 57
    invoke-virtual {v4}, Lrmp;->a()V

    .line 58
    .line 59
    .line 60
    goto :goto_0

    .line 61
    :cond_0
    invoke-virtual {v1}, Lj$/util/concurrent/ConcurrentHashMap;->clear()V

    .line 62
    .line 63
    .line 64
    iget-object v1, p0, Lrnh;->f:Lj$/util/concurrent/ConcurrentHashMap;

    .line 65
    .line 66
    invoke-virtual {v1}, Lj$/util/concurrent/ConcurrentHashMap;->values()Ljava/util/Collection;

    .line 67
    .line 68
    .line 69
    move-result-object v2

    .line 70
    invoke-interface {v2}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 71
    .line 72
    .line 73
    move-result-object v2

    .line 74
    :goto_1
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 75
    .line 76
    .line 77
    move-result v4

    .line 78
    if-eqz v4, :cond_1

    .line 79
    .line 80
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 81
    .line 82
    .line 83
    move-result-object v4

    .line 84
    const-string v5, "next(...)"

    .line 85
    .line 86
    invoke-static {v4, v5}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 87
    .line 88
    .line 89
    check-cast v4, Lrmq;

    .line 90
    .line 91
    invoke-virtual {v4}, Lrmq;->a()V

    .line 92
    .line 93
    .line 94
    goto :goto_1

    .line 95
    :cond_1
    invoke-virtual {v1}, Lj$/util/concurrent/ConcurrentHashMap;->clear()V

    .line 96
    .line 97
    .line 98
    iget-object v1, p0, Lrnh;->l:Landroid/content/ServiceConnection;

    .line 99
    .line 100
    iput-object v0, p0, Lrnh;->l:Landroid/content/ServiceConnection;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 101
    .line 102
    monitor-exit p0

    .line 103
    if-eqz v1, :cond_2

    .line 104
    .line 105
    :try_start_1
    iget-object p0, p0, Lrnh;->j:Landroid/content/Context;

    .line 106
    .line 107
    invoke-virtual {p0, v1}, Landroid/content/Context;->unbindService(Landroid/content/ServiceConnection;)V
    :try_end_1
    .catch Ljava/lang/IllegalArgumentException; {:try_start_1 .. :try_end_1} :catch_0

    .line 108
    .line 109
    .line 110
    goto :goto_2

    .line 111
    :catch_0
    move-exception p0

    .line 112
    sget-object v0, Lrnh;->a:Lxhg;

    .line 113
    .line 114
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 115
    .line 116
    .line 117
    move-result-object v0

    .line 118
    check-cast v0, Lxhd;

    .line 119
    .line 120
    invoke-interface {v0, p0}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 121
    .line 122
    .line 123
    move-result-object p0

    .line 124
    const-string v0, "com/google/android/libraries/inputmethod/supericon/impl/RemoteSuperIconRenderService"

    .line 125
    .line 126
    const-string v1, "unbindInternal"

    .line 127
    .line 128
    const/16 v2, 0x579

    .line 129
    .line 130
    invoke-interface {p0, v0, v1, v2, v3}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 131
    .line 132
    .line 133
    move-result-object p0

    .line 134
    check-cast p0, Lxhd;

    .line 135
    .line 136
    const-string v0, "Service not registered when unbinding."

    .line 137
    .line 138
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 139
    .line 140
    .line 141
    :cond_2
    :goto_2
    return-void

    .line 142
    :catchall_0
    move-exception v0

    .line 143
    monitor-exit p0

    .line 144
    throw v0
.end method

.method public final declared-synchronized l(Lkvz;Lrmp;)Z
    .locals 1

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Lrnh;->g:Lkvx;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 3
    .line 4
    if-nez v0, :cond_0

    .line 5
    .line 6
    monitor-exit p0

    .line 7
    const/4 p0, 0x0

    .line 8
    goto :goto_0

    .line 9
    :cond_0
    :try_start_1
    iget-object v0, p0, Lrnh;->e:Lj$/util/concurrent/ConcurrentHashMap;

    .line 10
    .line 11
    invoke-interface {v0, p1, p2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 12
    .line 13
    .line 14
    monitor-exit p0

    .line 15
    const/4 p0, 0x1

    .line 16
    :goto_0
    return p0

    .line 17
    :goto_1
    :try_start_2
    monitor-exit p0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 18
    throw p1

    .line 19
    :catchall_0
    move-exception p1

    .line 20
    goto :goto_1
.end method
