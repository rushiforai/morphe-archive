.class public final Lqvd;
.super Lojv;
.source "PG"


# static fields
.field public static final a:Lxaf;

.field public static final b:Landroid/util/SparseLongArray;

.field private static final e:Lxhg;

.field private static final f:Lomh;


# instance fields
.field public final c:Lazq;

.field public final d:Lqve;

.field private final g:Lojl;


# direct methods
.method static constructor <clinit>()V
    .locals 15

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/pksimulator/PkSimulatorEventHelperExtension"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lqvd;->e:Lxhg;

    .line 8
    .line 9
    const-string v0, "enable_set_can_change_global_touch_mode_api"

    .line 10
    .line 11
    const/4 v1, 0x1

    .line 12
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    sput-object v0, Lqvd;->f:Lomh;

    .line 17
    .line 18
    const/16 v0, 0x3b

    .line 19
    .line 20
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 21
    .line 22
    .line 23
    move-result-object v2

    .line 24
    const/16 v3, 0x3c

    .line 25
    .line 26
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 27
    .line 28
    .line 29
    move-result-object v3

    .line 30
    const/16 v9, 0x39

    .line 31
    .line 32
    invoke-static {v9}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 33
    .line 34
    .line 35
    move-result-object v4

    .line 36
    const/16 v10, 0x3a

    .line 37
    .line 38
    invoke-static {v10}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 39
    .line 40
    .line 41
    move-result-object v5

    .line 42
    const/16 v11, 0x71

    .line 43
    .line 44
    invoke-static {v11}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 45
    .line 46
    .line 47
    move-result-object v6

    .line 48
    const/16 v7, 0x72

    .line 49
    .line 50
    invoke-static {v7}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 51
    .line 52
    .line 53
    move-result-object v7

    .line 54
    const/16 v12, 0x75

    .line 55
    .line 56
    invoke-static {v12}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 57
    .line 58
    .line 59
    move-result-object v8

    .line 60
    const/4 v13, 0x2

    .line 61
    new-array v13, v13, [Ljava/lang/Integer;

    .line 62
    .line 63
    const/4 v14, 0x0

    .line 64
    aput-object v8, v13, v14

    .line 65
    .line 66
    const/16 v8, 0x76

    .line 67
    .line 68
    invoke-static {v8}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 69
    .line 70
    .line 71
    move-result-object v8

    .line 72
    aput-object v8, v13, v1

    .line 73
    .line 74
    move-object v8, v13

    .line 75
    invoke-static/range {v2 .. v8}, Lxaf;->u(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;[Ljava/lang/Object;)Lxaf;

    .line 76
    .line 77
    .line 78
    move-result-object v1

    .line 79
    sput-object v1, Lqvd;->a:Lxaf;

    .line 80
    .line 81
    new-instance v1, Landroid/util/SparseLongArray;

    .line 82
    .line 83
    invoke-direct {v1}, Landroid/util/SparseLongArray;-><init>()V

    .line 84
    .line 85
    .line 86
    sput-object v1, Lqvd;->b:Landroid/util/SparseLongArray;

    .line 87
    .line 88
    const-wide/16 v2, 0x41

    .line 89
    .line 90
    invoke-virtual {v1, v0, v2, v3}, Landroid/util/SparseLongArray;->put(IJ)V

    .line 91
    .line 92
    .line 93
    const-wide/16 v2, 0x4

    .line 94
    .line 95
    invoke-virtual {v1, v9, v2, v3}, Landroid/util/SparseLongArray;->put(IJ)V

    .line 96
    .line 97
    .line 98
    const-wide v2, 0x100000000000L

    .line 99
    .line 100
    .line 101
    .line 102
    .line 103
    invoke-virtual {v1, v10, v2, v3}, Landroid/util/SparseLongArray;->put(IJ)V

    .line 104
    .line 105
    .line 106
    const-wide/16 v2, 0x8

    .line 107
    .line 108
    invoke-virtual {v1, v11, v2, v3}, Landroid/util/SparseLongArray;->put(IJ)V

    .line 109
    .line 110
    .line 111
    const-wide/16 v2, 0x10

    .line 112
    .line 113
    invoke-virtual {v1, v12, v2, v3}, Landroid/util/SparseLongArray;->put(IJ)V

    .line 114
    .line 115
    .line 116
    return-void
.end method

.method public constructor <init>(Lqve;)V
    .locals 3

    .line 1
    invoke-direct {p0}, Lojv;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Lazq;

    .line 5
    .line 6
    const/4 v1, 0x0

    .line 7
    invoke-direct {v0, v1}, Lazq;-><init>(I)V

    .line 8
    .line 9
    .line 10
    iput-object v0, p0, Lqvd;->c:Lazq;

    .line 11
    .line 12
    new-instance v0, Lhhm;

    .line 13
    .line 14
    const/4 v2, 0x5

    .line 15
    invoke-direct {v0, p0, v2}, Lhhm;-><init>(Ljava/lang/Object;I)V

    .line 16
    .line 17
    .line 18
    iput-object v0, p0, Lqvd;->g:Lojl;

    .line 19
    .line 20
    iput-object p1, p0, Lqvd;->d:Lqve;

    .line 21
    .line 22
    if-eqz p1, :cond_0

    .line 23
    .line 24
    sget-object p0, Lqvx;->a:Lqpc;

    .line 25
    .line 26
    invoke-static {p0}, Lqpg;->g(Lqpc;)Z

    .line 27
    .line 28
    .line 29
    invoke-static {v1}, Lqvd;->v(Z)V

    .line 30
    .line 31
    .line 32
    goto :goto_0

    .line 33
    :cond_0
    sget-object p0, Lqvx;->a:Lqpc;

    .line 34
    .line 35
    invoke-static {p0}, Lqpg;->h(Lqpc;)Z

    .line 36
    .line 37
    .line 38
    :goto_0
    return-void
.end method

.method private final t()V
    .locals 6

    .line 1
    iget-object v0, p0, Lqvd;->d:Lqve;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object v1, p0, Lqvd;->c:Lazq;

    .line 6
    .line 7
    new-instance v2, Lazp;

    .line 8
    .line 9
    invoke-direct {v2, v1}, Lazp;-><init>(Lazq;)V

    .line 10
    .line 11
    .line 12
    :goto_0
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 13
    .line 14
    .line 15
    move-result v1

    .line 16
    if-eqz v1, :cond_0

    .line 17
    .line 18
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 19
    .line 20
    .line 21
    move-result-object v1

    .line 22
    check-cast v1, Ljava/lang/Integer;

    .line 23
    .line 24
    invoke-virtual {v1}, Ljava/lang/Integer;->intValue()I

    .line 25
    .line 26
    .line 27
    move-result v1

    .line 28
    invoke-static {}, Landroid/os/SystemClock;->uptimeMillis()J

    .line 29
    .line 30
    .line 31
    move-result-wide v3

    .line 32
    const/4 v5, 0x1

    .line 33
    invoke-virtual {v0, v5, v1, v3, v4}, Lqve;->a(IIJ)V

    .line 34
    .line 35
    .line 36
    goto :goto_0

    .line 37
    :cond_0
    iget-object p0, p0, Lqvd;->c:Lazq;

    .line 38
    .line 39
    invoke-virtual {p0}, Lazq;->clear()V

    .line 40
    .line 41
    .line 42
    return-void
.end method

.method private final u()V
    .locals 1

    .line 1
    iget-object v0, p0, Lqvd;->d:Lqve;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    iget-object p0, p0, Lqvd;->g:Lojl;

    .line 10
    .line 11
    invoke-virtual {v0, p0}, Loki;->ak(Lojl;)V

    .line 12
    .line 13
    .line 14
    :cond_0
    return-void
.end method

.method private static final v(Z)V
    .locals 14

    .line 1
    invoke-static {}, La;->ae()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const v1, 0x387520

    .line 6
    .line 7
    .line 8
    const-string v7, "PkSimulatorEventHelperExtension.java"

    .line 9
    .line 10
    if-lt v0, v1, :cond_1

    .line 11
    .line 12
    sget-object v0, Lqvd;->f:Lomh;

    .line 13
    .line 14
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 15
    .line 16
    .line 17
    move-result-object v0

    .line 18
    check-cast v0, Ljava/lang/Boolean;

    .line 19
    .line 20
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 21
    .line 22
    .line 23
    move-result v0

    .line 24
    if-eqz v0, :cond_1

    .line 25
    .line 26
    :try_start_0
    new-instance v1, Lpjr;

    .line 27
    .line 28
    invoke-direct {v1}, Lpjq;-><init>()V
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_0

    .line 29
    .line 30
    .line 31
    :try_start_1
    invoke-virtual {v1}, Lpjq;->e()Landroid/view/Window;

    .line 32
    .line 33
    .line 34
    move-result-object v0

    .line 35
    if-eqz v0, :cond_0

    .line 36
    .line 37
    invoke-virtual {v0}, Landroid/view/Window;->getAttributes()Landroid/view/WindowManager$LayoutParams;

    .line 38
    .line 39
    .line 40
    move-result-object v11

    .line 41
    const-class v8, Landroid/view/WindowManager$LayoutParams;

    .line 42
    .line 43
    const-string v9, "setCanChangeGlobalTouchMode"

    .line 44
    .line 45
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 46
    .line 47
    .line 48
    move-result-object p0

    .line 49
    const/4 v2, 0x1

    .line 50
    new-array v12, v2, [Ljava/lang/Object;

    .line 51
    .line 52
    const/4 v3, 0x0

    .line 53
    aput-object p0, v12, v3

    .line 54
    .line 55
    new-array v13, v2, [Ljava/lang/Class;

    .line 56
    .line 57
    sget-object p0, Ljava/lang/Boolean;->TYPE:Ljava/lang/Class;

    .line 58
    .line 59
    aput-object p0, v13, v3

    .line 60
    .line 61
    const/4 v10, 0x1

    .line 62
    invoke-static/range {v8 .. v13}, Lslw;->s(Ljava/lang/Class;Ljava/lang/String;ZLjava/lang/Object;[Ljava/lang/Object;[Ljava/lang/Class;)Ljava/lang/Object;

    .line 63
    .line 64
    .line 65
    invoke-virtual {v0, v11}, Landroid/view/Window;->setAttributes(Landroid/view/WindowManager$LayoutParams;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 66
    .line 67
    .line 68
    :cond_0
    :try_start_2
    invoke-virtual {v1}, Lpjq;->close()V
    :try_end_2
    .catch Ljava/lang/RuntimeException; {:try_start_2 .. :try_end_2} :catch_0

    .line 69
    .line 70
    .line 71
    goto :goto_1

    .line 72
    :catchall_0
    move-exception v0

    .line 73
    move-object p0, v0

    .line 74
    :try_start_3
    invoke-virtual {v1}, Lpjq;->close()V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 75
    .line 76
    .line 77
    goto :goto_0

    .line 78
    :catchall_1
    move-exception v0

    .line 79
    :try_start_4
    invoke-virtual {p0, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 80
    .line 81
    .line 82
    :goto_0
    throw p0
    :try_end_4
    .catch Ljava/lang/RuntimeException; {:try_start_4 .. :try_end_4} :catch_0

    .line 83
    :catch_0
    move-exception v0

    .line 84
    move-object p0, v0

    .line 85
    move-object v8, p0

    .line 86
    sget-object p0, Lqvd;->e:Lxhg;

    .line 87
    .line 88
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 89
    .line 90
    .line 91
    move-result-object v2

    .line 92
    const-string v5, "maybeCallSetCanChangeGlobalTouchModeApi"

    .line 93
    .line 94
    const/16 v6, 0x12b

    .line 95
    .line 96
    const-string v3, "Failed to invoke canChangeGlobalTouchMode()"

    .line 97
    .line 98
    const-string v4, "com/google/android/libraries/inputmethod/pksimulator/PkSimulatorEventHelperExtension"

    .line 99
    .line 100
    invoke-static/range {v2 .. v8}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 101
    .line 102
    .line 103
    goto :goto_1

    .line 104
    :cond_1
    sget-object p0, Lqvd;->e:Lxhg;

    .line 105
    .line 106
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 107
    .line 108
    .line 109
    move-result-object p0

    .line 110
    check-cast p0, Lxhd;

    .line 111
    .line 112
    const-string v0, "maybeCallSetCanChangeGlobalTouchModeApi"

    .line 113
    .line 114
    const/16 v1, 0x11b

    .line 115
    .line 116
    const-string v2, "com/google/android/libraries/inputmethod/pksimulator/PkSimulatorEventHelperExtension"

    .line 117
    .line 118
    invoke-interface {p0, v2, v0, v1, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 119
    .line 120
    .line 121
    move-result-object p0

    .line 122
    check-cast p0, Lxhd;

    .line 123
    .line 124
    const-string v0, "SDK version too low(%d) or flag disabled"

    .line 125
    .line 126
    invoke-static {}, La;->ae()I

    .line 127
    .line 128
    .line 129
    move-result v1

    .line 130
    invoke-interface {p0, v0, v1}, Lxhd;->u(Ljava/lang/String;I)V

    .line 131
    .line 132
    .line 133
    :goto_1
    return-void
.end method


# virtual methods
.method protected final c()V
    .locals 0

    .line 1
    invoke-direct {p0}, Lqvd;->u()V

    .line 2
    .line 3
    .line 4
    invoke-direct {p0}, Lqvd;->t()V

    .line 5
    .line 6
    .line 7
    iget-object p0, p0, Lqvd;->d:Lqve;

    .line 8
    .line 9
    if-eqz p0, :cond_0

    .line 10
    .line 11
    invoke-virtual {p0}, Lqve;->close()V

    .line 12
    .line 13
    .line 14
    const/4 p0, 0x1

    .line 15
    invoke-static {p0}, Lqvd;->v(Z)V

    .line 16
    .line 17
    .line 18
    :cond_0
    return-void
.end method

.method public final e(Lqve;Ljava/util/List;I)V
    .locals 4

    .line 1
    invoke-interface {p2}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 2
    .line 3
    .line 4
    move-result-object p2

    .line 5
    :goto_0
    invoke-interface {p2}, Ljava/util/Iterator;->hasNext()Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-eqz v0, :cond_2

    .line 10
    .line 11
    invoke-interface {p2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    check-cast v0, Ljava/lang/Integer;

    .line 16
    .line 17
    invoke-virtual {v0}, Ljava/lang/Integer;->intValue()I

    .line 18
    .line 19
    .line 20
    move-result v1

    .line 21
    iget-object v2, p0, Lqvd;->c:Lazq;

    .line 22
    .line 23
    if-nez p3, :cond_0

    .line 24
    .line 25
    invoke-virtual {v2, v0}, Lazq;->add(Ljava/lang/Object;)Z

    .line 26
    .line 27
    .line 28
    move-result v0

    .line 29
    goto :goto_1

    .line 30
    :cond_0
    invoke-virtual {v2, v0}, Lazq;->remove(Ljava/lang/Object;)Z

    .line 31
    .line 32
    .line 33
    move-result v0

    .line 34
    :goto_1
    if-eqz v0, :cond_1

    .line 35
    .line 36
    invoke-static {}, Landroid/os/SystemClock;->uptimeMillis()J

    .line 37
    .line 38
    .line 39
    move-result-wide v2

    .line 40
    invoke-virtual {p1, p3, v1, v2, v3}, Lqve;->a(IIJ)V

    .line 41
    .line 42
    .line 43
    :cond_1
    goto :goto_0

    .line 44
    :cond_2
    return-void
.end method

.method public final fH(Lpho;Landroid/view/inputmethod/EditorInfo;ZLjava/util/Map;Lojw;)Z
    .locals 0

    .line 1
    invoke-super/range {p0 .. p5}, Lojv;->fH(Lpho;Landroid/view/inputmethod/EditorInfo;ZLjava/util/Map;Lojw;)Z

    .line 2
    .line 3
    .line 4
    iget-object p1, p0, Lqvd;->d:Lqve;

    .line 5
    .line 6
    if-eqz p1, :cond_0

    .line 7
    .line 8
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 9
    .line 10
    .line 11
    move-result-object p1

    .line 12
    iget-object p0, p0, Lqvd;->g:Lojl;

    .line 13
    .line 14
    const/16 p2, 0x4b0

    .line 15
    .line 16
    invoke-virtual {p1, p0, p2}, Loki;->Y(Lojl;I)V

    .line 17
    .line 18
    .line 19
    const/4 p0, 0x1

    .line 20
    goto :goto_0

    .line 21
    :cond_0
    const/4 p0, 0x0

    .line 22
    :goto_0
    return p0
.end method

.method public final gd(JJ)V
    .locals 11

    .line 1
    invoke-virtual {p0}, Lojv;->ai()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_3

    .line 6
    .line 7
    xor-long/2addr p1, p3

    .line 8
    const-wide v0, 0x10000000005dL

    .line 9
    .line 10
    .line 11
    .line 12
    .line 13
    and-long/2addr v0, p1

    .line 14
    const-wide/16 v2, 0x0

    .line 15
    .line 16
    cmp-long v0, v0, v2

    .line 17
    .line 18
    if-eqz v0, :cond_3

    .line 19
    .line 20
    iget-object v0, p0, Lqvd;->d:Lqve;

    .line 21
    .line 22
    if-eqz v0, :cond_1

    .line 23
    .line 24
    const/4 v1, 0x0

    .line 25
    move v4, v1

    .line 26
    :goto_0
    sget-object v5, Lqvd;->b:Landroid/util/SparseLongArray;

    .line 27
    .line 28
    invoke-virtual {v5}, Landroid/util/SparseLongArray;->size()I

    .line 29
    .line 30
    .line 31
    move-result v6

    .line 32
    if-ge v4, v6, :cond_1

    .line 33
    .line 34
    invoke-virtual {v5, v4}, Landroid/util/SparseLongArray;->keyAt(I)I

    .line 35
    .line 36
    .line 37
    move-result v6

    .line 38
    invoke-virtual {v5, v4}, Landroid/util/SparseLongArray;->valueAt(I)J

    .line 39
    .line 40
    .line 41
    move-result-wide v7

    .line 42
    and-long v9, p1, v7

    .line 43
    .line 44
    cmp-long v5, v9, v7

    .line 45
    .line 46
    if-nez v5, :cond_0

    .line 47
    .line 48
    and-long v9, p3, v7

    .line 49
    .line 50
    cmp-long v5, v9, v7

    .line 51
    .line 52
    if-nez v5, :cond_0

    .line 53
    .line 54
    iget-object v5, p0, Lqvd;->c:Lazq;

    .line 55
    .line 56
    invoke-static {v6}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 57
    .line 58
    .line 59
    move-result-object v7

    .line 60
    invoke-virtual {v5, v7}, Lazq;->add(Ljava/lang/Object;)Z

    .line 61
    .line 62
    .line 63
    move-result v5

    .line 64
    if-eqz v5, :cond_0

    .line 65
    .line 66
    invoke-static {}, Landroid/os/SystemClock;->uptimeMillis()J

    .line 67
    .line 68
    .line 69
    move-result-wide v7

    .line 70
    invoke-virtual {v0, v1, v6, v7, v8}, Lqve;->a(IIJ)V

    .line 71
    .line 72
    .line 73
    :cond_0
    add-int/lit8 v4, v4, 0x1

    .line 74
    .line 75
    goto :goto_0

    .line 76
    :cond_1
    if-eqz v0, :cond_3

    .line 77
    .line 78
    iget-object p0, p0, Lqvd;->c:Lazq;

    .line 79
    .line 80
    new-instance v1, Lazp;

    .line 81
    .line 82
    invoke-direct {v1, p0}, Lazp;-><init>(Lazq;)V

    .line 83
    .line 84
    .line 85
    :goto_1
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 86
    .line 87
    .line 88
    move-result p0

    .line 89
    if-eqz p0, :cond_3

    .line 90
    .line 91
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 92
    .line 93
    .line 94
    move-result-object p0

    .line 95
    check-cast p0, Ljava/lang/Integer;

    .line 96
    .line 97
    invoke-virtual {p0}, Ljava/lang/Integer;->intValue()I

    .line 98
    .line 99
    .line 100
    move-result p0

    .line 101
    sget-object v4, Lqvd;->b:Landroid/util/SparseLongArray;

    .line 102
    .line 103
    invoke-virtual {v4, p0}, Landroid/util/SparseLongArray;->get(I)J

    .line 104
    .line 105
    .line 106
    move-result-wide v4

    .line 107
    and-long v6, p1, v4

    .line 108
    .line 109
    cmp-long v6, v6, v4

    .line 110
    .line 111
    if-nez v6, :cond_2

    .line 112
    .line 113
    and-long/2addr v4, p3

    .line 114
    cmp-long v4, v4, v2

    .line 115
    .line 116
    if-nez v4, :cond_2

    .line 117
    .line 118
    invoke-static {}, Landroid/os/SystemClock;->uptimeMillis()J

    .line 119
    .line 120
    .line 121
    move-result-wide v4

    .line 122
    const/4 v6, 0x1

    .line 123
    invoke-virtual {v0, v6, p0, v4, v5}, Lqve;->a(IIJ)V

    .line 124
    .line 125
    .line 126
    invoke-interface {v1}, Ljava/util/Iterator;->remove()V

    .line 127
    .line 128
    .line 129
    :cond_2
    goto :goto_1

    .line 130
    :cond_3
    return-void
.end method

.method public final hp()V
    .locals 0

    .line 1
    invoke-super {p0}, Lojv;->hp()V

    .line 2
    .line 3
    .line 4
    invoke-direct {p0}, Lqvd;->t()V

    .line 5
    .line 6
    .line 7
    invoke-direct {p0}, Lqvd;->u()V

    .line 8
    .line 9
    .line 10
    return-void
.end method

.method public final n()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method
