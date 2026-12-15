.class public Ldut;
.super Lefu;
.source "PG"

# interfaces
.implements Ljava/lang/Cloneable;


# instance fields
.field private A:Ljava/lang/Object;

.field private B:Ljava/util/List;

.field private C:Ldut;

.field private D:Ldut;

.field private E:Ljava/lang/Float;

.field private F:Z

.field private G:Z

.field private H:Z

.field public final a:Lduw;

.field private final w:Landroid/content/Context;

.field private final x:Ljava/lang/Class;

.field private final y:Lduh;

.field private z:Ldux;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Legc;

    .line 2
    .line 3
    invoke-direct {v0}, Lefu;-><init>()V

    .line 4
    .line 5
    .line 6
    sget-object v1, Ldxv;->c:Ldxv;

    .line 7
    .line 8
    invoke-virtual {v0, v1}, Lefu;->y(Ldxv;)Lefu;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    check-cast v0, Legc;

    .line 13
    .line 14
    sget-object v1, Lduk;->d:Lduk;

    .line 15
    .line 16
    invoke-virtual {v0, v1}, Lefu;->M(Lduk;)Lefu;

    .line 17
    .line 18
    .line 19
    move-result-object v0

    .line 20
    check-cast v0, Legc;

    .line 21
    .line 22
    invoke-virtual {v0}, Lefu;->aa()Lefu;

    .line 23
    .line 24
    .line 25
    move-result-object v0

    .line 26
    check-cast v0, Legc;

    .line 27
    .line 28
    return-void
.end method

.method protected constructor <init>(Ldtn;Lduw;Ljava/lang/Class;Landroid/content/Context;)V
    .locals 3

    .line 1
    invoke-direct {p0}, Lefu;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x1

    .line 5
    iput-boolean v0, p0, Ldut;->F:Z

    .line 6
    .line 7
    iput-object p2, p0, Ldut;->a:Lduw;

    .line 8
    .line 9
    iput-object p3, p0, Ldut;->x:Ljava/lang/Class;

    .line 10
    .line 11
    iput-object p4, p0, Ldut;->w:Landroid/content/Context;

    .line 12
    .line 13
    iget-object p4, p2, Lduw;->a:Ldtn;

    .line 14
    .line 15
    iget-object p4, p4, Ldtn;->b:Lduh;

    .line 16
    .line 17
    iget-object v0, p4, Lduh;->c:Ljava/util/Map;

    .line 18
    .line 19
    invoke-interface {v0, p3}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    check-cast v0, Ldux;

    .line 24
    .line 25
    if-nez v0, :cond_1

    .line 26
    .line 27
    iget-object p4, p4, Lduh;->c:Ljava/util/Map;

    .line 28
    .line 29
    invoke-interface {p4}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 30
    .line 31
    .line 32
    move-result-object p4

    .line 33
    invoke-interface {p4}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 34
    .line 35
    .line 36
    move-result-object p4

    .line 37
    :goto_0
    invoke-interface {p4}, Ljava/util/Iterator;->hasNext()Z

    .line 38
    .line 39
    .line 40
    move-result v1

    .line 41
    if-eqz v1, :cond_1

    .line 42
    .line 43
    invoke-interface {p4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 44
    .line 45
    .line 46
    move-result-object v1

    .line 47
    check-cast v1, Ljava/util/Map$Entry;

    .line 48
    .line 49
    invoke-interface {v1}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 50
    .line 51
    .line 52
    move-result-object v2

    .line 53
    check-cast v2, Ljava/lang/Class;

    .line 54
    .line 55
    invoke-virtual {v2, p3}, Ljava/lang/Class;->isAssignableFrom(Ljava/lang/Class;)Z

    .line 56
    .line 57
    .line 58
    move-result v2

    .line 59
    if-eqz v2, :cond_0

    .line 60
    .line 61
    invoke-interface {v1}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 62
    .line 63
    .line 64
    move-result-object v0

    .line 65
    check-cast v0, Ldux;

    .line 66
    .line 67
    :cond_0
    goto :goto_0

    .line 68
    :cond_1
    if-nez v0, :cond_2

    .line 69
    .line 70
    sget-object v0, Lduh;->a:Ldux;

    .line 71
    .line 72
    :cond_2
    iput-object v0, p0, Ldut;->z:Ldux;

    .line 73
    .line 74
    iget-object p1, p1, Ldtn;->b:Lduh;

    .line 75
    .line 76
    iput-object p1, p0, Ldut;->y:Lduh;

    .line 77
    .line 78
    iget-object p1, p2, Lduw;->d:Ljava/util/concurrent/CopyOnWriteArrayList;

    .line 79
    .line 80
    invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 81
    .line 82
    .line 83
    move-result-object p1

    .line 84
    :goto_1
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 85
    .line 86
    .line 87
    move-result p3

    .line 88
    if-eqz p3, :cond_3

    .line 89
    .line 90
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 91
    .line 92
    .line 93
    move-result-object p3

    .line 94
    check-cast p3, Legb;

    .line 95
    .line 96
    invoke-virtual {p0, p3}, Ldut;->a(Legb;)Ldut;

    .line 97
    .line 98
    .line 99
    goto :goto_1

    .line 100
    :cond_3
    invoke-virtual {p2}, Lduw;->j()Legc;

    .line 101
    .line 102
    .line 103
    move-result-object p1

    .line 104
    invoke-virtual {p0, p1}, Ldut;->b(Lefu;)Ldut;

    .line 105
    .line 106
    .line 107
    return-void
.end method

.method private final ac(Ldut;)Ldut;
    .locals 5

    .line 1
    iget-object p0, p0, Ldut;->w:Landroid/content/Context;

    .line 2
    .line 3
    invoke-virtual {p0}, Landroid/content/Context;->getTheme()Landroid/content/res/Resources$Theme;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-virtual {p1, v0}, Lefu;->Q(Landroid/content/res/Resources$Theme;)Lefu;

    .line 8
    .line 9
    .line 10
    move-result-object p1

    .line 11
    check-cast p1, Ldut;

    .line 12
    .line 13
    sget-object v0, Legt;->a:Ljava/util/concurrent/ConcurrentMap;

    .line 14
    .line 15
    invoke-virtual {p0}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    sget-object v1, Legt;->a:Ljava/util/concurrent/ConcurrentMap;

    .line 20
    .line 21
    invoke-interface {v1, v0}, Ljava/util/concurrent/ConcurrentMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 22
    .line 23
    .line 24
    move-result-object v1

    .line 25
    check-cast v1, Ldvx;

    .line 26
    .line 27
    if-nez v1, :cond_1

    .line 28
    .line 29
    :try_start_0
    invoke-virtual {p0}, Landroid/content/Context;->getPackageManager()Landroid/content/pm/PackageManager;

    .line 30
    .line 31
    .line 32
    move-result-object v1

    .line 33
    invoke-virtual {p0}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    .line 34
    .line 35
    .line 36
    move-result-object v2

    .line 37
    const/4 v3, 0x0

    .line 38
    invoke-virtual {v1, v2, v3}, Landroid/content/pm/PackageManager;->getPackageInfo(Ljava/lang/String;I)Landroid/content/pm/PackageInfo;

    .line 39
    .line 40
    .line 41
    move-result-object v1
    :try_end_0
    .catch Landroid/content/pm/PackageManager$NameNotFoundException; {:try_start_0 .. :try_end_0} :catch_0

    .line 42
    goto :goto_0

    .line 43
    :catch_0
    move-exception v1

    .line 44
    invoke-virtual {p0}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    .line 45
    .line 46
    .line 47
    move-result-object v2

    .line 48
    invoke-static {v2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 49
    .line 50
    .line 51
    move-result-object v2

    .line 52
    const-string v3, "AppVersionSignature"

    .line 53
    .line 54
    const-string v4, "Cannot resolve info for"

    .line 55
    .line 56
    invoke-virtual {v4, v2}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 57
    .line 58
    .line 59
    move-result-object v2

    .line 60
    invoke-static {v3, v2, v1}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 61
    .line 62
    .line 63
    const/4 v1, 0x0

    .line 64
    :goto_0
    if-eqz v1, :cond_0

    .line 65
    .line 66
    iget v1, v1, Landroid/content/pm/PackageInfo;->versionCode:I

    .line 67
    .line 68
    invoke-static {v1}, Ljava/lang/String;->valueOf(I)Ljava/lang/String;

    .line 69
    .line 70
    .line 71
    move-result-object v1

    .line 72
    goto :goto_1

    .line 73
    :cond_0
    invoke-static {}, Ljava/util/UUID;->randomUUID()Ljava/util/UUID;

    .line 74
    .line 75
    .line 76
    move-result-object v1

    .line 77
    invoke-virtual {v1}, Ljava/util/UUID;->toString()Ljava/lang/String;

    .line 78
    .line 79
    .line 80
    move-result-object v1

    .line 81
    :goto_1
    new-instance v2, Legv;

    .line 82
    .line 83
    invoke-direct {v2, v1}, Legv;-><init>(Ljava/lang/Object;)V

    .line 84
    .line 85
    .line 86
    sget-object v1, Legt;->a:Ljava/util/concurrent/ConcurrentMap;

    .line 87
    .line 88
    invoke-interface {v1, v0, v2}, Ljava/util/concurrent/ConcurrentMap;->putIfAbsent(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 89
    .line 90
    .line 91
    move-result-object v0

    .line 92
    move-object v1, v0

    .line 93
    check-cast v1, Ldvx;

    .line 94
    .line 95
    if-nez v1, :cond_1

    .line 96
    .line 97
    move-object v1, v2

    .line 98
    :cond_1
    invoke-virtual {p0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 99
    .line 100
    .line 101
    move-result-object p0

    .line 102
    invoke-virtual {p0}, Landroid/content/res/Resources;->getConfiguration()Landroid/content/res/Configuration;

    .line 103
    .line 104
    .line 105
    move-result-object p0

    .line 106
    iget p0, p0, Landroid/content/res/Configuration;->uiMode:I

    .line 107
    .line 108
    and-int/lit8 p0, p0, 0x30

    .line 109
    .line 110
    new-instance v0, Legs;

    .line 111
    .line 112
    invoke-direct {v0, p0, v1}, Legs;-><init>(ILdvx;)V

    .line 113
    .line 114
    .line 115
    invoke-virtual {p1, v0}, Lefu;->P(Ldvx;)Lefu;

    .line 116
    .line 117
    .line 118
    move-result-object p0

    .line 119
    check-cast p0, Ldut;

    .line 120
    .line 121
    return-object p0
.end method

.method private final ad(Ljava/lang/Object;Legn;Legb;Lefz;Ldux;Lduk;IILefu;Ljava/util/concurrent/Executor;)Lefx;
    .locals 17

    move-object/from16 v0, p0

    move-object/from16 v1, p1

    move-object/from16 v4, p9

    .line 1
    iget-object v2, v0, Ldut;->D:Ldut;

    if-eqz v2, :cond_0

    new-instance v2, Lefv;

    move-object/from16 v3, p4

    invoke-direct {v2, v1, v3}, Lefv;-><init>(Ljava/lang/Object;Lefz;)V

    move-object v5, v2

    move-object v11, v5

    goto :goto_0

    :cond_0
    move-object/from16 v3, p4

    const/4 v2, 0x0

    move-object v11, v2

    move-object v5, v3

    :goto_0
    iget-object v2, v0, Ldut;->C:Ldut;

    if-eqz v2, :cond_8

    iget-boolean v3, v0, Ldut;->H:Z

    if-nez v3, :cond_7

    .line 2
    iget-object v3, v2, Ldut;->z:Ldux;

    iget-boolean v6, v2, Ldut;->F:Z

    const/4 v12, 0x1

    if-ne v12, v6, :cond_1

    move-object/from16 v13, p5

    goto :goto_1

    :cond_1
    move-object v13, v3

    :goto_1
    const/16 v3, 0x8

    invoke-super {v2, v3}, Lefu;->W(I)Z

    move-result v3

    if-eqz v3, :cond_2

    iget-object v2, v2, Lefu;->d:Lduk;

    goto :goto_2

    .line 3
    :cond_2
    sget-object v2, Ldus;->b:[I

    invoke-virtual/range {p6 .. p6}, Lduk;->ordinal()I

    move-result v3

    aget v2, v2, v3

    if-eq v2, v12, :cond_5

    const/4 v3, 0x2

    if-eq v2, v3, :cond_4

    const/4 v3, 0x3

    if-eq v2, v3, :cond_3

    const/4 v3, 0x4

    if-eq v2, v3, :cond_3

    .line 4
    new-instance v1, Ljava/lang/IllegalArgumentException;

    iget-object v0, v0, Lefu;->d:Lduk;

    .line 5
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    move-result-object v0

    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    move-result-object v0

    const-string v2, "unknown priority: "

    invoke-virtual {v2, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v0

    invoke-direct {v1, v0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    throw v1

    .line 6
    :cond_3
    sget-object v2, Lduk;->a:Lduk;

    goto :goto_2

    :cond_4
    sget-object v2, Lduk;->b:Lduk;

    goto :goto_2

    :cond_5
    sget-object v2, Lduk;->c:Lduk;

    :goto_2
    move-object v14, v2

    .line 7
    iget-object v2, v0, Ldut;->C:Ldut;

    iget v3, v2, Lefu;->j:I

    iget v2, v2, Lefu;->i:I

    .line 8
    invoke-static/range {p7 .. p8}, Lehk;->k(II)Z

    move-result v6

    if-eqz v6, :cond_6

    iget-object v6, v0, Ldut;->C:Ldut;

    .line 9
    invoke-virtual {v6}, Lefu;->X()Z

    move-result v6

    if-nez v6, :cond_6

    iget v3, v4, Lefu;->j:I

    iget v2, v4, Lefu;->i:I

    :cond_6
    move v15, v2

    move/from16 v16, v3

    new-instance v2, Lege;

    .line 10
    invoke-direct {v2, v1, v5}, Lege;-><init>(Ljava/lang/Object;Lefz;)V

    move-object/from16 v3, p3

    move-object/from16 v6, p5

    move-object/from16 v7, p6

    move/from16 v8, p7

    move/from16 v9, p8

    move-object/from16 v10, p10

    move-object v5, v2

    move-object/from16 v2, p2

    .line 11
    invoke-direct/range {v0 .. v10}, Ldut;->ae(Ljava/lang/Object;Legn;Legb;Lefu;Lefz;Ldux;Lduk;IILjava/util/concurrent/Executor;)Lefx;

    move-result-object v6

    iput-boolean v12, v0, Ldut;->H:Z

    move-object v1, v0

    iget-object v0, v1, Ldut;->C:Ldut;

    move-object v9, v0

    move-object v12, v1

    move-object v4, v5

    move-object v5, v13

    move v8, v15

    move/from16 v7, v16

    move-object/from16 v1, p1

    move-object v13, v6

    move-object v6, v14

    .line 12
    invoke-direct/range {v0 .. v10}, Ldut;->ad(Ljava/lang/Object;Legn;Legb;Lefz;Ldux;Lduk;IILefu;Ljava/util/concurrent/Executor;)Lefx;

    move-result-object v0

    move-object v5, v4

    const/4 v1, 0x0

    iput-boolean v1, v12, Ldut;->H:Z

    iput-object v13, v5, Lege;->a:Lefx;

    iput-object v0, v5, Lege;->b:Lefx;

    move-object/from16 v4, p9

    move-object v0, v12

    goto :goto_3

    .line 13
    :cond_7
    new-instance v0, Ljava/lang/IllegalStateException;

    const-string v1, "You cannot use a request as both the main request and a thumbnail, consider using clone() on the request(s) passed to thumbnail()"

    .line 14
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    throw v0

    :cond_8
    move-object/from16 v2, p2

    move-object/from16 v3, p3

    move-object/from16 v6, p5

    move-object/from16 v7, p6

    move/from16 v8, p7

    move/from16 v9, p8

    move-object/from16 v10, p10

    .line 15
    invoke-direct/range {v0 .. v10}, Ldut;->ae(Ljava/lang/Object;Legn;Legb;Lefu;Lefz;Ldux;Lduk;IILjava/util/concurrent/Executor;)Lefx;

    move-result-object v5

    :goto_3
    move-object v12, v5

    if-nez v11, :cond_9

    move-object v11, v12

    goto :goto_4

    .line 16
    :cond_9
    iget-object v1, v0, Ldut;->D:Ldut;

    iget v2, v1, Lefu;->j:I

    iget v1, v1, Lefu;->i:I

    .line 17
    invoke-static/range {p7 .. p8}, Lehk;->k(II)Z

    move-result v3

    if-eqz v3, :cond_a

    iget-object v3, v0, Ldut;->D:Ldut;

    invoke-virtual {v3}, Lefu;->X()Z

    move-result v3

    if-nez v3, :cond_a

    iget v2, v4, Lefu;->j:I

    iget v1, v4, Lefu;->i:I

    :cond_a
    move v8, v1

    move v7, v2

    iget-object v0, v0, Ldut;->D:Ldut;

    .line 18
    iget-object v5, v0, Ldut;->z:Ldux;

    iget-object v6, v0, Lefu;->d:Lduk;

    move-object v9, v0

    move-object/from16 v1, p1

    move-object/from16 v2, p2

    move-object/from16 v3, p3

    move-object/from16 v10, p10

    move-object v4, v11

    .line 19
    invoke-direct/range {v0 .. v10}, Ldut;->ad(Ljava/lang/Object;Legn;Legb;Lefz;Ldux;Lduk;IILefu;Ljava/util/concurrent/Executor;)Lefx;

    move-result-object v0

    iput-object v12, v4, Lefv;->a:Lefx;

    iput-object v0, v4, Lefv;->b:Lefx;

    :goto_4
    return-object v11
.end method

.method private final ae(Ljava/lang/Object;Legn;Legb;Lefu;Lefz;Ldux;Lduk;IILjava/util/concurrent/Executor;)Lefx;
    .locals 16

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget-object v4, v0, Ldut;->A:Ljava/lang/Object;

    .line 4
    .line 5
    iget-object v12, v0, Ldut;->B:Ljava/util/List;

    .line 6
    .line 7
    move-object/from16 v1, p6

    .line 8
    .line 9
    iget-object v1, v1, Ldux;->a:Ldtk;

    .line 10
    .line 11
    new-instance v1, Legd;

    .line 12
    .line 13
    move-object v2, v1

    .line 14
    iget-object v1, v0, Ldut;->w:Landroid/content/Context;

    .line 15
    .line 16
    iget-object v5, v0, Ldut;->x:Ljava/lang/Class;

    .line 17
    .line 18
    iget-object v0, v0, Ldut;->y:Lduh;

    .line 19
    .line 20
    iget-object v14, v0, Lduh;->g:Luww;

    .line 21
    .line 22
    move-object v3, v2

    .line 23
    move-object v2, v0

    .line 24
    move-object v0, v3

    .line 25
    move-object/from16 v3, p1

    .line 26
    .line 27
    move-object/from16 v10, p2

    .line 28
    .line 29
    move-object/from16 v11, p3

    .line 30
    .line 31
    move-object/from16 v6, p4

    .line 32
    .line 33
    move-object/from16 v13, p5

    .line 34
    .line 35
    move-object/from16 v9, p7

    .line 36
    .line 37
    move/from16 v7, p8

    .line 38
    .line 39
    move/from16 v8, p9

    .line 40
    .line 41
    move-object/from16 v15, p10

    .line 42
    .line 43
    invoke-direct/range {v0 .. v15}, Legd;-><init>(Landroid/content/Context;Lduh;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Class;Lefu;IILduk;Legn;Legb;Ljava/util/List;Lefz;Luww;Ljava/util/concurrent/Executor;)V

    .line 44
    .line 45
    .line 46
    return-object v0
.end method

.method private final af(Legn;Legb;Lefu;Ljava/util/concurrent/Executor;)V
    .locals 11

    .line 1
    invoke-static {p1}, Ldtk;->q(Ljava/lang/Object;)V

    .line 2
    .line 3
    .line 4
    iget-boolean v0, p0, Ldut;->G:Z

    .line 5
    .line 6
    if-eqz v0, :cond_3

    .line 7
    .line 8
    new-instance v1, Ljava/lang/Object;

    .line 9
    .line 10
    invoke-direct {v1}, Ljava/lang/Object;-><init>()V

    .line 11
    .line 12
    .line 13
    iget-object v5, p0, Ldut;->z:Ldux;

    .line 14
    .line 15
    iget-object v6, p3, Lefu;->d:Lduk;

    .line 16
    .line 17
    iget v7, p3, Lefu;->j:I

    .line 18
    .line 19
    iget v8, p3, Lefu;->i:I

    .line 20
    .line 21
    const/4 v4, 0x0

    .line 22
    move-object v0, p0

    .line 23
    move-object v2, p1

    .line 24
    move-object v3, p2

    .line 25
    move-object v9, p3

    .line 26
    move-object v10, p4

    .line 27
    invoke-direct/range {v0 .. v10}, Ldut;->ad(Ljava/lang/Object;Legn;Legb;Lefz;Ldux;Lduk;IILefu;Ljava/util/concurrent/Executor;)Lefx;

    .line 28
    .line 29
    .line 30
    move-result-object p0

    .line 31
    invoke-interface {v2}, Legn;->e()Lefx;

    .line 32
    .line 33
    .line 34
    move-result-object p1

    .line 35
    invoke-interface {p0, p1}, Lefx;->m(Lefx;)Z

    .line 36
    .line 37
    .line 38
    move-result p2

    .line 39
    if-eqz p2, :cond_1

    .line 40
    .line 41
    iget-boolean p2, v9, Lefu;->h:Z

    .line 42
    .line 43
    if-nez p2, :cond_0

    .line 44
    .line 45
    invoke-interface {p1}, Lefx;->l()Z

    .line 46
    .line 47
    .line 48
    move-result p2

    .line 49
    if-nez p2, :cond_1

    .line 50
    .line 51
    :cond_0
    invoke-static {p1}, Ldtk;->q(Ljava/lang/Object;)V

    .line 52
    .line 53
    .line 54
    invoke-interface {p1}, Lefx;->n()Z

    .line 55
    .line 56
    .line 57
    move-result p0

    .line 58
    if-nez p0, :cond_2

    .line 59
    .line 60
    invoke-interface {p1}, Lefx;->b()V

    .line 61
    .line 62
    .line 63
    goto :goto_0

    .line 64
    :cond_1
    iget-object p1, v0, Ldut;->a:Lduw;

    .line 65
    .line 66
    invoke-virtual {p1, v2}, Lduw;->l(Legn;)V

    .line 67
    .line 68
    .line 69
    invoke-interface {v2, p0}, Legn;->g(Lefx;)V

    .line 70
    .line 71
    .line 72
    invoke-virtual {p1, v2, p0}, Lduw;->s(Legn;Lefx;)V

    .line 73
    .line 74
    .line 75
    :cond_2
    :goto_0
    return-void

    .line 76
    :cond_3
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 77
    .line 78
    const-string p1, "You must call #load() before calling #into()"

    .line 79
    .line 80
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 81
    .line 82
    .line 83
    throw p0
.end method


# virtual methods
.method public a(Legb;)Ldut;
    .locals 1

    .line 1
    iget-boolean v0, p0, Lefu;->s:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Ldut;->c()Ldut;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    invoke-virtual {p0, p1}, Ldut;->a(Legb;)Ldut;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    goto :goto_0

    .line 14
    :cond_0
    if-eqz p1, :cond_2

    .line 15
    .line 16
    iget-object v0, p0, Ldut;->B:Ljava/util/List;

    .line 17
    .line 18
    if-nez v0, :cond_1

    .line 19
    .line 20
    new-instance v0, Ljava/util/ArrayList;

    .line 21
    .line 22
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 23
    .line 24
    .line 25
    iput-object v0, p0, Ldut;->B:Ljava/util/List;

    .line 26
    .line 27
    :cond_1
    iget-object v0, p0, Ldut;->B:Ljava/util/List;

    .line 28
    .line 29
    invoke-interface {v0, p1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 30
    .line 31
    .line 32
    :cond_2
    invoke-virtual {p0}, Lefu;->Z()V

    .line 33
    .line 34
    .line 35
    :goto_0
    return-object p0
.end method

.method public b(Lefu;)Ldut;
    .locals 0

    .line 1
    invoke-static {p1}, Ldtk;->q(Ljava/lang/Object;)V

    .line 2
    .line 3
    .line 4
    invoke-super {p0, p1}, Lefu;->p(Lefu;)Lefu;

    .line 5
    .line 6
    .line 7
    move-result-object p0

    .line 8
    check-cast p0, Ldut;

    .line 9
    .line 10
    return-object p0
.end method

.method public c()Ldut;
    .locals 2

    .line 1
    invoke-super {p0}, Lefu;->q()Lefu;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    check-cast p0, Ldut;

    .line 6
    .line 7
    iget-object v0, p0, Ldut;->z:Ldux;

    .line 8
    .line 9
    invoke-virtual {v0}, Ldux;->a()Ldux;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    iput-object v0, p0, Ldut;->z:Ldux;

    .line 14
    .line 15
    iget-object v0, p0, Ldut;->B:Ljava/util/List;

    .line 16
    .line 17
    if-eqz v0, :cond_0

    .line 18
    .line 19
    new-instance v1, Ljava/util/ArrayList;

    .line 20
    .line 21
    invoke-direct {v1, v0}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 22
    .line 23
    .line 24
    iput-object v1, p0, Ldut;->B:Ljava/util/List;

    .line 25
    .line 26
    :cond_0
    iget-object v0, p0, Ldut;->C:Ldut;

    .line 27
    .line 28
    if-eqz v0, :cond_1

    .line 29
    .line 30
    invoke-virtual {v0}, Ldut;->c()Ldut;

    .line 31
    .line 32
    .line 33
    move-result-object v0

    .line 34
    iput-object v0, p0, Ldut;->C:Ldut;

    .line 35
    .line 36
    :cond_1
    iget-object v0, p0, Ldut;->D:Ldut;

    .line 37
    .line 38
    if-eqz v0, :cond_2

    .line 39
    .line 40
    invoke-virtual {v0}, Ldut;->c()Ldut;

    .line 41
    .line 42
    .line 43
    move-result-object v0

    .line 44
    iput-object v0, p0, Ldut;->D:Ldut;

    .line 45
    .line 46
    :cond_2
    return-object p0
.end method

.method public bridge synthetic clone()Ljava/lang/Object;
    .locals 0

    .line 1
    invoke-virtual {p0}, Ldut;->c()Ldut;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public d(Ldut;)Ldut;
    .locals 1

    .line 1
    iget-boolean v0, p0, Lefu;->s:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Ldut;->c()Ldut;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    invoke-virtual {p0, p1}, Ldut;->d(Ldut;)Ldut;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    goto :goto_0

    .line 14
    :cond_0
    iput-object p1, p0, Ldut;->D:Ldut;

    .line 15
    .line 16
    invoke-virtual {p0}, Lefu;->Z()V

    .line 17
    .line 18
    .line 19
    :goto_0
    return-object p0
.end method

.method public e(Legb;)Ldut;
    .locals 1

    .line 1
    iget-boolean v0, p0, Lefu;->s:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Ldut;->c()Ldut;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    invoke-virtual {p0, p1}, Ldut;->e(Legb;)Ldut;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    goto :goto_0

    .line 14
    :cond_0
    const/4 v0, 0x0

    .line 15
    iput-object v0, p0, Ldut;->B:Ljava/util/List;

    .line 16
    .line 17
    invoke-virtual {p0, p1}, Ldut;->a(Legb;)Ldut;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    :goto_0
    return-object p0
.end method

.method public final equals(Ljava/lang/Object;)Z
    .locals 3

    .line 1
    instance-of v0, p1, Ldut;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    check-cast p1, Ldut;

    .line 7
    .line 8
    invoke-super {p0, p1}, Lefu;->equals(Ljava/lang/Object;)Z

    .line 9
    .line 10
    .line 11
    move-result v0

    .line 12
    if-eqz v0, :cond_0

    .line 13
    .line 14
    iget-object v0, p0, Ldut;->x:Ljava/lang/Class;

    .line 15
    .line 16
    iget-object v2, p1, Ldut;->x:Ljava/lang/Class;

    .line 17
    .line 18
    invoke-static {v0, v2}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 19
    .line 20
    .line 21
    move-result v0

    .line 22
    if-eqz v0, :cond_0

    .line 23
    .line 24
    iget-object v0, p0, Ldut;->z:Ldux;

    .line 25
    .line 26
    iget-object v2, p1, Ldut;->z:Ldux;

    .line 27
    .line 28
    invoke-virtual {v0, v2}, Ldux;->equals(Ljava/lang/Object;)Z

    .line 29
    .line 30
    .line 31
    move-result v0

    .line 32
    if-eqz v0, :cond_0

    .line 33
    .line 34
    iget-object v0, p0, Ldut;->A:Ljava/lang/Object;

    .line 35
    .line 36
    iget-object v2, p1, Ldut;->A:Ljava/lang/Object;

    .line 37
    .line 38
    invoke-static {v0, v2}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 39
    .line 40
    .line 41
    move-result v0

    .line 42
    if-eqz v0, :cond_0

    .line 43
    .line 44
    iget-object v0, p0, Ldut;->B:Ljava/util/List;

    .line 45
    .line 46
    iget-object v2, p1, Ldut;->B:Ljava/util/List;

    .line 47
    .line 48
    invoke-static {v0, v2}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 49
    .line 50
    .line 51
    move-result v0

    .line 52
    if-eqz v0, :cond_0

    .line 53
    .line 54
    iget-object v0, p0, Ldut;->C:Ldut;

    .line 55
    .line 56
    iget-object v2, p1, Ldut;->C:Ldut;

    .line 57
    .line 58
    invoke-static {v0, v2}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 59
    .line 60
    .line 61
    move-result v0

    .line 62
    if-eqz v0, :cond_0

    .line 63
    .line 64
    iget-object v0, p0, Ldut;->D:Ldut;

    .line 65
    .line 66
    iget-object v2, p1, Ldut;->D:Ldut;

    .line 67
    .line 68
    invoke-static {v0, v2}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 69
    .line 70
    .line 71
    move-result v0

    .line 72
    if-eqz v0, :cond_0

    .line 73
    .line 74
    iget-object v0, p1, Ldut;->E:Ljava/lang/Float;

    .line 75
    .line 76
    const/4 v0, 0x0

    .line 77
    invoke-static {v0, v0}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 78
    .line 79
    .line 80
    move-result v0

    .line 81
    if-eqz v0, :cond_0

    .line 82
    .line 83
    iget-boolean v0, p0, Ldut;->F:Z

    .line 84
    .line 85
    iget-boolean v2, p1, Ldut;->F:Z

    .line 86
    .line 87
    if-ne v0, v2, :cond_0

    .line 88
    .line 89
    iget-boolean p0, p0, Ldut;->G:Z

    .line 90
    .line 91
    iget-boolean p1, p1, Ldut;->G:Z

    .line 92
    .line 93
    if-ne p0, p1, :cond_0

    .line 94
    .line 95
    const/4 v1, 0x1

    .line 96
    :cond_0
    return v1
.end method

.method public f(Landroid/graphics/Bitmap;)Ldut;
    .locals 0

    .line 1
    invoke-virtual {p0, p1}, Ldut;->n(Ljava/lang/Object;)Ldut;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    sget-object p1, Ldxv;->b:Ldxv;

    .line 6
    .line 7
    invoke-static {p1}, Legc;->c(Ldxv;)Legc;

    .line 8
    .line 9
    .line 10
    move-result-object p1

    .line 11
    invoke-virtual {p0, p1}, Ldut;->b(Lefu;)Ldut;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    return-object p0
.end method

.method public g(Landroid/graphics/drawable/Drawable;)Ldut;
    .locals 0

    .line 1
    invoke-virtual {p0, p1}, Ldut;->n(Ljava/lang/Object;)Ldut;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    sget-object p1, Ldxv;->b:Ldxv;

    .line 6
    .line 7
    invoke-static {p1}, Legc;->c(Ldxv;)Legc;

    .line 8
    .line 9
    .line 10
    move-result-object p1

    .line 11
    invoke-virtual {p0, p1}, Ldut;->b(Lefu;)Ldut;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    return-object p0
.end method

.method public h(Landroid/net/Uri;)Ldut;
    .locals 2

    .line 1
    invoke-virtual {p0, p1}, Ldut;->n(Ljava/lang/Object;)Ldut;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    if-eqz p1, :cond_0

    .line 6
    .line 7
    const-string v1, "android.resource"

    .line 8
    .line 9
    invoke-virtual {p1}, Landroid/net/Uri;->getScheme()Ljava/lang/String;

    .line 10
    .line 11
    .line 12
    move-result-object p1

    .line 13
    invoke-virtual {v1, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 14
    .line 15
    .line 16
    move-result p1

    .line 17
    if-eqz p1, :cond_0

    .line 18
    .line 19
    invoke-direct {p0, v0}, Ldut;->ac(Ldut;)Ldut;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    :cond_0
    return-object v0
.end method

.method public final hashCode()I
    .locals 2

    .line 1
    iget-object v0, p0, Ldut;->x:Ljava/lang/Class;

    .line 2
    .line 3
    invoke-super {p0}, Lefu;->hashCode()I

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    invoke-static {v0, v1}, Lehk;->c(Ljava/lang/Object;I)I

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    iget-object v1, p0, Ldut;->z:Ldux;

    .line 12
    .line 13
    invoke-static {v1, v0}, Lehk;->c(Ljava/lang/Object;I)I

    .line 14
    .line 15
    .line 16
    move-result v0

    .line 17
    iget-object v1, p0, Ldut;->A:Ljava/lang/Object;

    .line 18
    .line 19
    invoke-static {v1, v0}, Lehk;->c(Ljava/lang/Object;I)I

    .line 20
    .line 21
    .line 22
    move-result v0

    .line 23
    iget-object v1, p0, Ldut;->B:Ljava/util/List;

    .line 24
    .line 25
    invoke-static {v1, v0}, Lehk;->c(Ljava/lang/Object;I)I

    .line 26
    .line 27
    .line 28
    move-result v0

    .line 29
    iget-object v1, p0, Ldut;->C:Ldut;

    .line 30
    .line 31
    invoke-static {v1, v0}, Lehk;->c(Ljava/lang/Object;I)I

    .line 32
    .line 33
    .line 34
    move-result v0

    .line 35
    iget-object v1, p0, Ldut;->D:Ldut;

    .line 36
    .line 37
    invoke-static {v1, v0}, Lehk;->c(Ljava/lang/Object;I)I

    .line 38
    .line 39
    .line 40
    move-result v0

    .line 41
    const/4 v1, 0x0

    .line 42
    invoke-static {v1, v0}, Lehk;->c(Ljava/lang/Object;I)I

    .line 43
    .line 44
    .line 45
    move-result v0

    .line 46
    mul-int/lit8 v0, v0, 0x1f

    .line 47
    .line 48
    iget-boolean v1, p0, Ldut;->F:Z

    .line 49
    .line 50
    add-int/2addr v0, v1

    .line 51
    mul-int/lit8 v0, v0, 0x1f

    .line 52
    .line 53
    iget-boolean p0, p0, Ldut;->G:Z

    .line 54
    .line 55
    add-int/2addr v0, p0

    .line 56
    return v0
.end method

.method public i(Ljava/io/File;)Ldut;
    .locals 0

    .line 1
    invoke-virtual {p0, p1}, Ldut;->n(Ljava/lang/Object;)Ldut;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public j(Ljava/lang/Integer;)Ldut;
    .locals 0

    .line 1
    invoke-virtual {p0, p1}, Ldut;->n(Ljava/lang/Object;)Ldut;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    invoke-direct {p0, p1}, Ldut;->ac(Ldut;)Ldut;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    return-object p0
.end method

.method public k(Ljava/lang/Object;)Ldut;
    .locals 2

    .line 1
    iget-object v0, p0, Ldut;->y:Lduh;

    .line 2
    .line 3
    iget-object v0, v0, Lduh;->h:Llhc;

    .line 4
    .line 5
    const-class v1, Lduf;

    .line 6
    .line 7
    invoke-virtual {v0, v1}, Llhc;->s(Ljava/lang/Class;)Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    if-eqz v0, :cond_2

    .line 12
    .line 13
    instance-of v0, p1, Landroid/graphics/Bitmap;

    .line 14
    .line 15
    if-eqz v0, :cond_0

    .line 16
    .line 17
    check-cast p1, Landroid/graphics/Bitmap;

    .line 18
    .line 19
    invoke-virtual {p0, p1}, Ldut;->f(Landroid/graphics/Bitmap;)Ldut;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    goto :goto_0

    .line 24
    :cond_0
    instance-of v0, p1, Landroid/graphics/drawable/Drawable;

    .line 25
    .line 26
    if-eqz v0, :cond_1

    .line 27
    .line 28
    check-cast p1, Landroid/graphics/drawable/Drawable;

    .line 29
    .line 30
    invoke-virtual {p0, p1}, Ldut;->g(Landroid/graphics/drawable/Drawable;)Ldut;

    .line 31
    .line 32
    .line 33
    move-result-object p0

    .line 34
    goto :goto_0

    .line 35
    :cond_1
    instance-of v0, p1, [B

    .line 36
    .line 37
    if-eqz v0, :cond_2

    .line 38
    .line 39
    check-cast p1, [B

    .line 40
    .line 41
    invoke-virtual {p0, p1}, Ldut;->m([B)Ldut;

    .line 42
    .line 43
    .line 44
    move-result-object p0

    .line 45
    goto :goto_0

    .line 46
    :cond_2
    invoke-virtual {p0, p1}, Ldut;->n(Ljava/lang/Object;)Ldut;

    .line 47
    .line 48
    .line 49
    move-result-object p0

    .line 50
    :goto_0
    return-object p0
.end method

.method public l(Ljava/lang/String;)Ldut;
    .locals 0

    .line 1
    invoke-virtual {p0, p1}, Ldut;->n(Ljava/lang/Object;)Ldut;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public m([B)Ldut;
    .locals 0

    .line 1
    invoke-virtual {p0, p1}, Ldut;->n(Ljava/lang/Object;)Ldut;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    const/4 p1, 0x4

    .line 6
    invoke-super {p0, p1}, Lefu;->W(I)Z

    .line 7
    .line 8
    .line 9
    move-result p1

    .line 10
    if-nez p1, :cond_0

    .line 11
    .line 12
    sget-object p1, Ldxv;->b:Ldxv;

    .line 13
    .line 14
    invoke-static {p1}, Legc;->c(Ldxv;)Legc;

    .line 15
    .line 16
    .line 17
    move-result-object p1

    .line 18
    invoke-virtual {p0, p1}, Ldut;->b(Lefu;)Ldut;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    :cond_0
    const/16 p1, 0x100

    .line 23
    .line 24
    invoke-super {p0, p1}, Lefu;->W(I)Z

    .line 25
    .line 26
    .line 27
    move-result p1

    .line 28
    if-nez p1, :cond_2

    .line 29
    .line 30
    sget-object p1, Legc;->a:Legc;

    .line 31
    .line 32
    if-nez p1, :cond_1

    .line 33
    .line 34
    new-instance p1, Legc;

    .line 35
    .line 36
    invoke-direct {p1}, Lefu;-><init>()V

    .line 37
    .line 38
    .line 39
    invoke-virtual {p1}, Lefu;->aa()Lefu;

    .line 40
    .line 41
    .line 42
    move-result-object p1

    .line 43
    check-cast p1, Legc;

    .line 44
    .line 45
    invoke-virtual {p1}, Lefu;->u()Lefu;

    .line 46
    .line 47
    .line 48
    move-result-object p1

    .line 49
    check-cast p1, Legc;

    .line 50
    .line 51
    sput-object p1, Legc;->a:Legc;

    .line 52
    .line 53
    :cond_1
    sget-object p1, Legc;->a:Legc;

    .line 54
    .line 55
    invoke-virtual {p0, p1}, Ldut;->b(Lefu;)Ldut;

    .line 56
    .line 57
    .line 58
    move-result-object p0

    .line 59
    :cond_2
    return-object p0
.end method

.method public final n(Ljava/lang/Object;)Ldut;
    .locals 1

    .line 1
    iget-boolean v0, p0, Lefu;->s:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Ldut;->c()Ldut;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    invoke-virtual {p0, p1}, Ldut;->n(Ljava/lang/Object;)Ldut;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    goto :goto_0

    .line 14
    :cond_0
    iput-object p1, p0, Ldut;->A:Ljava/lang/Object;

    .line 15
    .line 16
    const/4 p1, 0x1

    .line 17
    iput-boolean p1, p0, Ldut;->G:Z

    .line 18
    .line 19
    invoke-virtual {p0}, Lefu;->Z()V

    .line 20
    .line 21
    .line 22
    :goto_0
    return-object p0
.end method

.method public o(Ldut;)Ldut;
    .locals 1

    .line 1
    iget-boolean v0, p0, Lefu;->s:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Ldut;->c()Ldut;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    invoke-virtual {p0, p1}, Ldut;->o(Ldut;)Ldut;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    goto :goto_0

    .line 14
    :cond_0
    iput-object p1, p0, Ldut;->C:Ldut;

    .line 15
    .line 16
    invoke-virtual {p0}, Lefu;->Z()V

    .line 17
    .line 18
    .line 19
    :goto_0
    return-object p0
.end method

.method public bridge synthetic p(Lefu;)Lefu;
    .locals 0

    .line 1
    invoke-virtual {p0, p1}, Ldut;->b(Lefu;)Ldut;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public bridge synthetic q()Lefu;
    .locals 0

    .line 1
    invoke-virtual {p0}, Ldut;->c()Ldut;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final r(Landroid/widget/ImageView;)V
    .locals 3

    .line 1
    invoke-static {}, Lehk;->f()V

    .line 2
    .line 3
    .line 4
    invoke-static {p1}, Ldtk;->q(Ljava/lang/Object;)V

    .line 5
    .line 6
    .line 7
    const/16 v0, 0x800

    .line 8
    .line 9
    invoke-super {p0, v0}, Lefu;->W(I)Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    if-nez v0, :cond_0

    .line 14
    .line 15
    iget-boolean v0, p0, Lefu;->m:Z

    .line 16
    .line 17
    if-eqz v0, :cond_0

    .line 18
    .line 19
    invoke-virtual {p1}, Landroid/widget/ImageView;->getScaleType()Landroid/widget/ImageView$ScaleType;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    if-eqz v0, :cond_0

    .line 24
    .line 25
    sget-object v0, Ldus;->a:[I

    .line 26
    .line 27
    invoke-virtual {p1}, Landroid/widget/ImageView;->getScaleType()Landroid/widget/ImageView$ScaleType;

    .line 28
    .line 29
    .line 30
    move-result-object v1

    .line 31
    invoke-virtual {v1}, Landroid/widget/ImageView$ScaleType;->ordinal()I

    .line 32
    .line 33
    .line 34
    move-result v1

    .line 35
    aget v0, v0, v1

    .line 36
    .line 37
    packed-switch v0, :pswitch_data_0

    .line 38
    .line 39
    .line 40
    goto :goto_0

    .line 41
    :pswitch_0
    invoke-virtual {p0}, Lefu;->q()Lefu;

    .line 42
    .line 43
    .line 44
    move-result-object v0

    .line 45
    invoke-virtual {v0}, Lefu;->G()Lefu;

    .line 46
    .line 47
    .line 48
    move-result-object v0

    .line 49
    goto :goto_1

    .line 50
    :pswitch_1
    invoke-virtual {p0}, Lefu;->q()Lefu;

    .line 51
    .line 52
    .line 53
    move-result-object v0

    .line 54
    invoke-virtual {v0}, Lefu;->H()Lefu;

    .line 55
    .line 56
    .line 57
    move-result-object v0

    .line 58
    goto :goto_1

    .line 59
    :pswitch_2
    invoke-virtual {p0}, Lefu;->q()Lefu;

    .line 60
    .line 61
    .line 62
    move-result-object v0

    .line 63
    invoke-virtual {v0}, Lefu;->G()Lefu;

    .line 64
    .line 65
    .line 66
    move-result-object v0

    .line 67
    goto :goto_1

    .line 68
    :pswitch_3
    invoke-virtual {p0}, Lefu;->q()Lefu;

    .line 69
    .line 70
    .line 71
    move-result-object v0

    .line 72
    invoke-virtual {v0}, Lefu;->F()Lefu;

    .line 73
    .line 74
    .line 75
    move-result-object v0

    .line 76
    goto :goto_1

    .line 77
    :cond_0
    :goto_0
    move-object v0, p0

    .line 78
    :goto_1
    iget-object v1, p0, Ldut;->y:Lduh;

    .line 79
    .line 80
    iget-object v2, p0, Ldut;->x:Ljava/lang/Class;

    .line 81
    .line 82
    iget-object v1, v1, Lduh;->f:Ldtk;

    .line 83
    .line 84
    const-class v1, Landroid/graphics/Bitmap;

    .line 85
    .line 86
    invoke-virtual {v1, v2}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 87
    .line 88
    .line 89
    move-result v1

    .line 90
    if-eqz v1, :cond_1

    .line 91
    .line 92
    new-instance v1, Legg;

    .line 93
    .line 94
    invoke-direct {v1, p1}, Legk;-><init>(Landroid/widget/ImageView;)V

    .line 95
    .line 96
    .line 97
    goto :goto_2

    .line 98
    :cond_1
    const-class v1, Landroid/graphics/drawable/Drawable;

    .line 99
    .line 100
    invoke-virtual {v1, v2}, Ljava/lang/Class;->isAssignableFrom(Ljava/lang/Class;)Z

    .line 101
    .line 102
    .line 103
    move-result v1

    .line 104
    if-eqz v1, :cond_2

    .line 105
    .line 106
    new-instance v1, Legj;

    .line 107
    .line 108
    invoke-direct {v1, p1}, Legk;-><init>(Landroid/widget/ImageView;)V

    .line 109
    .line 110
    .line 111
    :goto_2
    const/4 p1, 0x0

    .line 112
    sget-object v2, Lehc;->a:Ljava/util/concurrent/Executor;

    .line 113
    .line 114
    invoke-direct {p0, v1, p1, v0, v2}, Ldut;->af(Legn;Legb;Lefu;Ljava/util/concurrent/Executor;)V

    .line 115
    .line 116
    .line 117
    return-void

    .line 118
    :cond_2
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 119
    .line 120
    const-string p1, "Unhandled class: "

    .line 121
    .line 122
    const-string v0, ", try .as*(Class).transcode(ResourceTranscoder)"

    .line 123
    .line 124
    invoke-static {v2, p1, v0}, Ldkc;->d(Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 125
    .line 126
    .line 127
    move-result-object p1

    .line 128
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 129
    .line 130
    .line 131
    throw p0

    .line 132
    nop

    .line 133
    :pswitch_data_0
    .packed-switch 0x1
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method

.method public final s()Lega;
    .locals 2

    .line 1
    new-instance v0, Lega;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sget-object v1, Lehc;->b:Ljava/util/concurrent/Executor;

    .line 7
    .line 8
    invoke-direct {p0, v0, v0, p0, v1}, Ldut;->af(Legn;Legb;Lefu;Ljava/util/concurrent/Executor;)V

    .line 9
    .line 10
    .line 11
    return-object v0
.end method

.method public final t(Legn;)V
    .locals 2

    .line 1
    const/4 v0, 0x0

    .line 2
    sget-object v1, Lehc;->a:Ljava/util/concurrent/Executor;

    .line 3
    .line 4
    invoke-direct {p0, p1, v0, p0, v1}, Ldut;->af(Legn;Legb;Lefu;Ljava/util/concurrent/Executor;)V

    .line 5
    .line 6
    .line 7
    return-void
.end method
