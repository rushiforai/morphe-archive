.class public Laki;
.super Ljava/lang/Object;
.source "PG"


# direct methods
.method private constructor <init>()V
    .locals 0

    .line 20
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Lzpm;Lzk;Lya;)V
    .locals 1

    .line 1
    const-string v0, "threads"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string p1, "cameraMetadata"

    .line 7
    .line 8
    invoke-static {p2, p1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    const-string p1, "memoryEstimator"

    .line 12
    .line 13
    invoke-static {p3, p1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 17
    .line 18
    .line 19
    return-void
.end method

.method public constructor <init>([B)V
    .locals 0

    .line 21
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public static b(Ljava/lang/String;Ljava/lang/Class;)Laka;
    .locals 5

    .line 1
    const-string v0, "Key \'"

    .line 2
    .line 3
    sget-object v1, Laka;->a:Ljava/util/Map;

    .line 4
    .line 5
    monitor-enter v1

    .line 6
    :try_start_0
    invoke-interface {v1, p0}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 7
    .line 8
    .line 9
    move-result-object v2

    .line 10
    if-nez v2, :cond_0

    .line 11
    .line 12
    new-instance v2, Laka;

    .line 13
    .line 14
    invoke-direct {v2, p0, p1}, Laka;-><init>(Ljava/lang/String;Ljava/lang/Class;)V

    .line 15
    .line 16
    .line 17
    invoke-interface {v1, p0, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    :cond_0
    check-cast v2, Laka;

    .line 21
    .line 22
    iget-object v3, v2, Laka;->b:Ljava/lang/Class;

    .line 23
    .line 24
    invoke-static {v3, p1}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 25
    .line 26
    .line 27
    move-result v4
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 28
    if-eqz v4, :cond_1

    .line 29
    .line 30
    monitor-exit v1

    .line 31
    return-object v2

    .line 32
    :cond_1
    :try_start_1
    invoke-virtual {v3}, Ljava/lang/Class;->getName()Ljava/lang/String;

    .line 33
    .line 34
    .line 35
    move-result-object v2

    .line 36
    invoke-virtual {p1}, Ljava/lang/Class;->getName()Ljava/lang/String;

    .line 37
    .line 38
    .line 39
    move-result-object p1

    .line 40
    new-instance v3, Ljava/lang/StringBuilder;

    .line 41
    .line 42
    invoke-direct {v3, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 43
    .line 44
    .line 45
    invoke-virtual {v3, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 46
    .line 47
    .line 48
    const-string p0, "\' already exists with a different type: "

    .line 49
    .line 50
    invoke-virtual {v3, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 51
    .line 52
    .line 53
    invoke-virtual {v3, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 54
    .line 55
    .line 56
    const-string p0, " (requested: "

    .line 57
    .line 58
    invoke-virtual {v3, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 59
    .line 60
    .line 61
    invoke-virtual {v3, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 62
    .line 63
    .line 64
    const/16 p0, 0x29

    .line 65
    .line 66
    invoke-virtual {v3, p0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 67
    .line 68
    .line 69
    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 70
    .line 71
    .line 72
    move-result-object p0

    .line 73
    new-instance p1, Ljava/lang/IllegalStateException;

    .line 74
    .line 75
    invoke-direct {p1, p0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 76
    .line 77
    .line 78
    throw p1
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 79
    :catchall_0
    move-exception p0

    .line 80
    monitor-exit v1

    .line 81
    throw p0
.end method

.method public static c(Ljava/util/LinkedHashSet;Ljava/lang/String;Ljava/lang/Integer;)Laku;
    .locals 2

    .line 1
    const/4 v0, 0x1

    .line 2
    if-eqz p1, :cond_0

    .line 3
    .line 4
    if-eqz p2, :cond_0

    .line 5
    .line 6
    const/4 v0, 0x0

    .line 7
    :cond_0
    const-string v1, "Cannot set both physical camera ID and lens category."

    .line 8
    .line 9
    invoke-static {v0, v1}, Lbou;->h(ZLjava/lang/Object;)V

    .line 10
    .line 11
    .line 12
    new-instance v0, Laku;

    .line 13
    .line 14
    invoke-direct {v0, p0, p1, p2}, Laku;-><init>(Ljava/util/LinkedHashSet;Ljava/lang/String;Ljava/lang/Integer;)V

    .line 15
    .line 16
    .line 17
    return-object v0
.end method

.method public static d(ILjava/util/LinkedHashSet;)V
    .locals 1

    .line 1
    new-instance v0, Larv;

    .line 2
    .line 3
    invoke-direct {v0, p0}, Larv;-><init>(I)V

    .line 4
    .line 5
    .line 6
    invoke-virtual {p1, v0}, Ljava/util/LinkedHashSet;->add(Ljava/lang/Object;)Z

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method public static e(Ljava/util/List;Larl;)Lakr;
    .locals 1

    .line 1
    const-string v0, "cameraIds"

    .line 2
    .line 3
    invoke-static {p0, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    new-instance v0, Lakr;

    .line 7
    .line 8
    invoke-direct {v0, p0, p1}, Lakr;-><init>(Ljava/util/List;Larl;)V

    .line 9
    .line 10
    .line 11
    return-object v0
.end method

.method public static f(Lapg;Lapg;)Lakr;
    .locals 5

    .line 1
    new-instance v0, Lacvd;

    .line 2
    .line 3
    const/16 v1, 0xa

    .line 4
    .line 5
    invoke-direct {v0, v1}, Lacvd;-><init>(I)V

    .line 6
    .line 7
    .line 8
    new-instance v1, Lakq;

    .line 9
    .line 10
    invoke-virtual {p0}, Lark;->l()Ljava/lang/String;

    .line 11
    .line 12
    .line 13
    move-result-object v2

    .line 14
    const-string v3, "getCameraId(...)"

    .line 15
    .line 16
    invoke-static {v2, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 17
    .line 18
    .line 19
    iget-object v4, p0, Lapg;->c:Ljava/lang/String;

    .line 20
    .line 21
    invoke-direct {v1, v2, v4}, Lakq;-><init>(Ljava/lang/String;Ljava/lang/String;)V

    .line 22
    .line 23
    .line 24
    invoke-interface {v0, v1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 25
    .line 26
    .line 27
    if-eqz p1, :cond_0

    .line 28
    .line 29
    new-instance v1, Lakq;

    .line 30
    .line 31
    invoke-virtual {p1}, Lark;->l()Ljava/lang/String;

    .line 32
    .line 33
    .line 34
    move-result-object v2

    .line 35
    invoke-static {v2, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 36
    .line 37
    .line 38
    iget-object p1, p1, Lapg;->c:Ljava/lang/String;

    .line 39
    .line 40
    invoke-direct {v1, v2, p1}, Lakq;-><init>(Ljava/lang/String;Ljava/lang/String;)V

    .line 41
    .line 42
    .line 43
    invoke-interface {v0, v1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 44
    .line 45
    .line 46
    :cond_0
    invoke-virtual {v0}, Lacvd;->f()Ljava/util/List;

    .line 47
    .line 48
    .line 49
    move-result-object p1

    .line 50
    iget-object p0, p0, Lapg;->b:Lapt;

    .line 51
    .line 52
    check-cast p0, Lapv;

    .line 53
    .line 54
    iget-object p0, p0, Lapv;->h:Larl;

    .line 55
    .line 56
    invoke-static {p1, p0}, Laki;->e(Ljava/util/List;Larl;)Lakr;

    .line 57
    .line 58
    .line 59
    move-result-object p0

    .line 60
    return-object p0
.end method

.method public static g(Ljava/lang/String;)Lakr;
    .locals 3

    .line 1
    const-string v0, "primaryCameraId"

    .line 2
    .line 3
    invoke-static {p0, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const/4 v0, 0x1

    .line 7
    new-array v0, v0, [Lakq;

    .line 8
    .line 9
    new-instance v1, Lakq;

    .line 10
    .line 11
    const/4 v2, 0x0

    .line 12
    invoke-direct {v1, p0, v2}, Lakq;-><init>(Ljava/lang/String;Ljava/lang/String;)V

    .line 13
    .line 14
    .line 15
    const/4 p0, 0x0

    .line 16
    aput-object v1, v0, p0

    .line 17
    .line 18
    invoke-static {v0}, Lzws;->ao([Ljava/lang/Object;)Ljava/util/List;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    invoke-static {p0, v2}, Laki;->e(Ljava/util/List;Larl;)Lakr;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    return-object p0
.end method

.method public static h(I)I
    .locals 5

    .line 1
    const/4 v0, 0x4

    .line 2
    const/16 v1, 0x10

    .line 3
    .line 4
    if-eq p0, v0, :cond_2

    .line 5
    .line 6
    const/16 v0, 0x14

    .line 7
    .line 8
    if-eq p0, v0, :cond_2

    .line 9
    .line 10
    const/16 v0, 0x20

    .line 11
    .line 12
    if-eq p0, v0, :cond_2

    .line 13
    .line 14
    const/16 v2, 0x23

    .line 15
    .line 16
    const/16 v3, 0xc

    .line 17
    .line 18
    if-eq p0, v2, :cond_1

    .line 19
    .line 20
    const/16 v2, 0x1002

    .line 21
    .line 22
    if-eq p0, v2, :cond_2

    .line 23
    .line 24
    const v2, 0x20203859

    .line 25
    .line 26
    .line 27
    const/16 v4, 0x8

    .line 28
    .line 29
    if-eq p0, v2, :cond_0

    .line 30
    .line 31
    const v2, 0x20363159

    .line 32
    .line 33
    .line 34
    if-eq p0, v2, :cond_2

    .line 35
    .line 36
    const v2, 0x32315659

    .line 37
    .line 38
    .line 39
    if-eq p0, v2, :cond_1

    .line 40
    .line 41
    const v2, 0x44363159

    .line 42
    .line 43
    .line 44
    if-eq p0, v2, :cond_2

    .line 45
    .line 46
    if-eq p0, v1, :cond_2

    .line 47
    .line 48
    const/16 v2, 0x11

    .line 49
    .line 50
    if-eq p0, v2, :cond_1

    .line 51
    .line 52
    const/16 v2, 0x18

    .line 53
    .line 54
    packed-switch p0, :pswitch_data_0

    .line 55
    .line 56
    .line 57
    const/16 v3, 0x40

    .line 58
    .line 59
    packed-switch p0, :pswitch_data_1

    .line 60
    .line 61
    .line 62
    const/4 v1, -0x1

    .line 63
    goto :goto_0

    .line 64
    :pswitch_0
    move v1, v0

    .line 65
    goto :goto_0

    .line 66
    :pswitch_1
    move v1, v2

    .line 67
    goto :goto_0

    .line 68
    :pswitch_2
    const/16 v1, 0xa

    .line 69
    .line 70
    goto :goto_0

    .line 71
    :cond_0
    :pswitch_3
    move v1, v4

    .line 72
    goto :goto_0

    .line 73
    :cond_1
    :pswitch_4
    move v1, v3

    .line 74
    :cond_2
    :goto_0
    :pswitch_5
    return v1

    .line 75
    :pswitch_data_0
    .packed-switch 0x25
        :pswitch_2
        :pswitch_4
        :pswitch_5
        :pswitch_1
        :pswitch_1
        :pswitch_0
    .end packed-switch

    .line 76
    .line 77
    .line 78
    .line 79
    .line 80
    .line 81
    .line 82
    .line 83
    .line 84
    .line 85
    .line 86
    .line 87
    .line 88
    .line 89
    .line 90
    .line 91
    :pswitch_data_1
    .packed-switch 0x30
        :pswitch_5
        :pswitch_0
        :pswitch_0
        :pswitch_0
        :pswitch_4
        :pswitch_3
        :pswitch_1
        :pswitch_1
        :pswitch_3
        :pswitch_5
        :pswitch_0
        :pswitch_4
        :pswitch_0
    .end packed-switch
.end method

.method public static i(III)J
    .locals 5

    .line 1
    invoke-static {p0}, Laki;->h(I)I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-gtz v0, :cond_0

    .line 6
    .line 7
    const/16 v1, 0x101

    .line 8
    .line 9
    if-ne p0, v1, :cond_0

    .line 10
    .line 11
    const/16 v0, 0x10

    .line 12
    .line 13
    move p0, v1

    .line 14
    :cond_0
    int-to-long v1, p2

    .line 15
    const-wide/16 v3, 0x8

    .line 16
    .line 17
    if-gtz v0, :cond_2

    .line 18
    .line 19
    const/16 p2, 0x21

    .line 20
    .line 21
    if-eq p0, p2, :cond_1

    .line 22
    .line 23
    const/16 p2, 0x100

    .line 24
    .line 25
    if-eq p0, p2, :cond_1

    .line 26
    .line 27
    const p2, 0x48454946

    .line 28
    .line 29
    .line 30
    if-eq p0, p2, :cond_1

    .line 31
    .line 32
    const p2, 0x69656963

    .line 33
    .line 34
    .line 35
    if-eq p0, p2, :cond_1

    .line 36
    .line 37
    const/16 p2, 0x1005

    .line 38
    .line 39
    if-eq p0, p2, :cond_1

    .line 40
    .line 41
    const/16 p2, 0x1006

    .line 42
    .line 43
    if-eq p0, p2, :cond_1

    .line 44
    .line 45
    const/16 p2, 0x22

    .line 46
    .line 47
    if-ne p0, p2, :cond_2

    .line 48
    .line 49
    const/16 p0, 0x23

    .line 50
    .line 51
    invoke-static {p0}, Laki;->h(I)I

    .line 52
    .line 53
    .line 54
    move-result v0

    .line 55
    goto :goto_0

    .line 56
    :cond_1
    mul-int/lit8 p1, p1, 0x18

    .line 57
    .line 58
    int-to-long p0, p1

    .line 59
    mul-long/2addr p0, v1

    .line 60
    div-long/2addr p0, v3

    .line 61
    const-wide/16 v0, 0x4

    .line 62
    .line 63
    div-long/2addr p0, v0

    .line 64
    goto :goto_1

    .line 65
    :cond_2
    :goto_0
    const/4 p0, 0x0

    .line 66
    invoke-static {v0, p0}, Ljava/lang/Math;->max(II)I

    .line 67
    .line 68
    .line 69
    move-result p0

    .line 70
    mul-int/2addr p1, p0

    .line 71
    int-to-long p0, p1

    .line 72
    mul-long/2addr p0, v1

    .line 73
    div-long/2addr p0, v3

    .line 74
    :goto_1
    return-wide p0
.end method

.method public static j(I)Ljava/lang/String;
    .locals 2

    .line 1
    const/4 v0, -0x3

    .line 2
    if-eq p0, v0, :cond_b

    .line 3
    .line 4
    const/4 v0, -0x2

    .line 5
    if-eq p0, v0, :cond_a

    .line 6
    .line 7
    const/4 v0, -0x1

    .line 8
    if-eq p0, v0, :cond_9

    .line 9
    .line 10
    if-eqz p0, :cond_8

    .line 11
    .line 12
    const/16 v0, 0x10

    .line 13
    .line 14
    if-eq p0, v0, :cond_7

    .line 15
    .line 16
    const/16 v1, 0x11

    .line 17
    .line 18
    if-eq p0, v1, :cond_6

    .line 19
    .line 20
    const/16 v1, 0x100

    .line 21
    .line 22
    if-eq p0, v1, :cond_5

    .line 23
    .line 24
    const/16 v1, 0x101

    .line 25
    .line 26
    if-eq p0, v1, :cond_4

    .line 27
    .line 28
    const/16 v1, 0x1002

    .line 29
    .line 30
    if-eq p0, v1, :cond_3

    .line 31
    .line 32
    const/16 v1, 0x1003

    .line 33
    .line 34
    if-eq p0, v1, :cond_2

    .line 35
    .line 36
    const/16 v1, 0x1005

    .line 37
    .line 38
    if-eq p0, v1, :cond_1

    .line 39
    .line 40
    const/16 v1, 0x1006

    .line 41
    .line 42
    if-eq p0, v1, :cond_0

    .line 43
    .line 44
    sparse-switch p0, :sswitch_data_0

    .line 45
    .line 46
    .line 47
    packed-switch p0, :pswitch_data_0

    .line 48
    .line 49
    .line 50
    packed-switch p0, :pswitch_data_1

    .line 51
    .line 52
    .line 53
    invoke-static {p0, v0}, Ljava/lang/Integer;->toString(II)Ljava/lang/String;

    .line 54
    .line 55
    .line 56
    move-result-object p0

    .line 57
    const-string v0, "toString(...)"

    .line 58
    .line 59
    invoke-static {p0, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 60
    .line 61
    .line 62
    new-instance v0, Ljava/lang/StringBuilder;

    .line 63
    .line 64
    const-string v1, "UNKNOWN("

    .line 65
    .line 66
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 67
    .line 68
    .line 69
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 70
    .line 71
    .line 72
    const/16 p0, 0x29

    .line 73
    .line 74
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 75
    .line 76
    .line 77
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 78
    .line 79
    .line 80
    move-result-object p0

    .line 81
    return-object p0

    .line 82
    :pswitch_0
    const-string p0, "YCBCR_P210"

    .line 83
    .line 84
    return-object p0

    .line 85
    :pswitch_1
    const-string p0, "RGBA_10101010"

    .line 86
    .line 87
    goto :goto_0

    .line 88
    :pswitch_2
    const-string p0, "RG_1616"

    .line 89
    .line 90
    goto :goto_0

    .line 91
    :pswitch_3
    const-string p0, "R_16"

    .line 92
    .line 93
    goto :goto_0

    .line 94
    :pswitch_4
    const-string p0, "R_8"

    .line 95
    .line 96
    goto :goto_0

    .line 97
    :pswitch_5
    const-string p0, "HSV_888"

    .line 98
    .line 99
    goto :goto_0

    .line 100
    :pswitch_6
    const-string p0, "YCBCR_P010"

    .line 101
    .line 102
    goto :goto_0

    .line 103
    :pswitch_7
    const-string p0, "S_UI8"

    .line 104
    .line 105
    goto :goto_0

    .line 106
    :pswitch_8
    const-string p0, "DS_FP32UI8"

    .line 107
    .line 108
    goto :goto_0

    .line 109
    :pswitch_9
    const-string p0, "D_FP32"

    .line 110
    .line 111
    goto :goto_0

    .line 112
    :pswitch_a
    const-string p0, "DS_24UI8"

    .line 113
    .line 114
    goto :goto_0

    .line 115
    :pswitch_b
    const-string p0, "D_24"

    .line 116
    .line 117
    goto :goto_0

    .line 118
    :pswitch_c
    const-string p0, "D_16"

    .line 119
    .line 120
    goto :goto_0

    .line 121
    :pswitch_d
    const-string p0, "FLEX_RGBA_8888"

    .line 122
    .line 123
    goto :goto_0

    .line 124
    :pswitch_e
    const-string p0, "FLEX_RGB_888"

    .line 125
    .line 126
    goto :goto_0

    .line 127
    :pswitch_f
    const-string p0, "YUV_444_888"

    .line 128
    .line 129
    goto :goto_0

    .line 130
    :pswitch_10
    const-string p0, "YUV_422_888"

    .line 131
    .line 132
    goto :goto_0

    .line 133
    :pswitch_11
    const-string p0, "RAW12"

    .line 134
    .line 135
    goto :goto_0

    .line 136
    :pswitch_12
    const-string p0, "RAW10"

    .line 137
    .line 138
    goto :goto_0

    .line 139
    :pswitch_13
    const-string p0, "RAW_PRIVATE"

    .line 140
    .line 141
    goto :goto_0

    .line 142
    :pswitch_14
    const-string p0, "YUV_420_888"

    .line 143
    .line 144
    goto :goto_0

    .line 145
    :pswitch_15
    const-string p0, "PRIVATE"

    .line 146
    .line 147
    goto :goto_0

    .line 148
    :pswitch_16
    const-string p0, "BLOB"

    .line 149
    .line 150
    goto :goto_0

    .line 151
    :pswitch_17
    const-string p0, "RAW_SENSOR"

    .line 152
    .line 153
    goto :goto_0

    .line 154
    :sswitch_0
    const-string p0, "DEPTH_JPEG"

    .line 155
    .line 156
    goto :goto_0

    .line 157
    :sswitch_1
    const-string p0, "HEIC"

    .line 158
    .line 159
    goto :goto_0

    .line 160
    :sswitch_2
    const-string p0, "DEPTH16"

    .line 161
    .line 162
    goto :goto_0

    .line 163
    :sswitch_3
    const-string p0, "YV12"

    .line 164
    .line 165
    goto :goto_0

    .line 166
    :sswitch_4
    const-string p0, "Y16"

    .line 167
    .line 168
    goto :goto_0

    .line 169
    :sswitch_5
    const-string p0, "Y8"

    .line 170
    .line 171
    goto :goto_0

    .line 172
    :sswitch_6
    const-string p0, "YUY2"

    .line 173
    .line 174
    goto :goto_0

    .line 175
    :sswitch_7
    const-string p0, "RGB_565"

    .line 176
    .line 177
    goto :goto_0

    .line 178
    :cond_0
    const-string p0, "HEIC_ULTRAHDR"

    .line 179
    .line 180
    goto :goto_0

    .line 181
    :cond_1
    const-string p0, "JPEG_R"

    .line 182
    .line 183
    goto :goto_0

    .line 184
    :cond_2
    const-string p0, "RAW_DEPTH10"

    .line 185
    .line 186
    goto :goto_0

    .line 187
    :cond_3
    const-string p0, "RAW_DEPTH"

    .line 188
    .line 189
    goto :goto_0

    .line 190
    :cond_4
    const-string p0, "DEPTH_POINT_CLOUD"

    .line 191
    .line 192
    goto :goto_0

    .line 193
    :cond_5
    const-string p0, "JPEG"

    .line 194
    .line 195
    goto :goto_0

    .line 196
    :cond_6
    const-string p0, "NV21"

    .line 197
    .line 198
    goto :goto_0

    .line 199
    :cond_7
    const-string p0, "NV16"

    .line 200
    .line 201
    goto :goto_0

    .line 202
    :cond_8
    const-string p0, "UNKNOWN"

    .line 203
    .line 204
    goto :goto_0

    .line 205
    :cond_9
    const-string p0, "OPAQUE"

    .line 206
    .line 207
    goto :goto_0

    .line 208
    :cond_a
    const-string p0, "TRANSPARENT"

    .line 209
    .line 210
    goto :goto_0

    .line 211
    :cond_b
    const-string p0, "TRANSLUCENT"

    .line 212
    .line 213
    :goto_0
    return-object p0

    .line 214
    nop

    .line 215
    :sswitch_data_0
    .sparse-switch
        0x4 -> :sswitch_7
        0x14 -> :sswitch_6
        0x20203859 -> :sswitch_5
        0x20363159 -> :sswitch_4
        0x32315659 -> :sswitch_3
        0x44363159 -> :sswitch_2
        0x48454946 -> :sswitch_1
        0x69656963 -> :sswitch_0
    .end sparse-switch

    .line 216
    .line 217
    .line 218
    .line 219
    .line 220
    .line 221
    .line 222
    .line 223
    .line 224
    .line 225
    .line 226
    .line 227
    .line 228
    .line 229
    .line 230
    .line 231
    .line 232
    .line 233
    .line 234
    .line 235
    .line 236
    .line 237
    .line 238
    .line 239
    .line 240
    .line 241
    .line 242
    .line 243
    .line 244
    .line 245
    .line 246
    .line 247
    .line 248
    .line 249
    :pswitch_data_0
    .packed-switch 0x20
        :pswitch_17
        :pswitch_16
        :pswitch_15
        :pswitch_14
        :pswitch_13
        :pswitch_12
        :pswitch_11
        :pswitch_10
        :pswitch_f
        :pswitch_e
        :pswitch_d
    .end packed-switch

    .line 250
    .line 251
    .line 252
    .line 253
    .line 254
    .line 255
    .line 256
    .line 257
    .line 258
    .line 259
    .line 260
    .line 261
    .line 262
    .line 263
    .line 264
    .line 265
    .line 266
    .line 267
    .line 268
    .line 269
    .line 270
    .line 271
    .line 272
    .line 273
    .line 274
    .line 275
    :pswitch_data_1
    .packed-switch 0x30
        :pswitch_c
        :pswitch_b
        :pswitch_a
        :pswitch_9
        :pswitch_8
        :pswitch_7
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method

.method public static k(Ljava/lang/String;)V
    .locals 1

    .line 1
    const-string v0, "value"

    .line 2
    .line 3
    invoke-static {p0, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-static {p0}, Laju;->b(Ljava/lang/String;)V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method public static o()Ljava/io/File;
    .locals 4

    .line 1
    const/4 v0, 0x0

    .line 2
    :try_start_0
    throw v0
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0

    .line 3
    :catch_0
    move-exception v0

    .line 4
    new-instance v1, Lamf;

    .line 5
    .line 6
    const/4 v2, 0x1

    .line 7
    const-string v3, "Failed to create temp file."

    .line 8
    .line 9
    invoke-direct {v1, v2, v3, v0}, Lamf;-><init>(ILjava/lang/String;Ljava/lang/Throwable;)V

    .line 10
    .line 11
    .line 12
    throw v1
.end method

.method public static p(IIIIJ)Lars;
    .locals 2

    .line 1
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 2
    .line 3
    const/16 v1, 0x1d

    .line 4
    .line 5
    if-lt v0, v1, :cond_0

    .line 6
    .line 7
    const-wide/16 v0, 0x0

    .line 8
    .line 9
    cmp-long v0, p4, v0

    .line 10
    .line 11
    if-eqz v0, :cond_0

    .line 12
    .line 13
    invoke-static/range {p0 .. p5}, Lck$$ExternalSyntheticApiModelOutline0;->m(IIIIJ)Landroid/media/ImageReader;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    goto :goto_0

    .line 18
    :cond_0
    invoke-static {p0, p1, p2, p3}, Landroid/media/ImageReader;->newInstance(IIII)Landroid/media/ImageReader;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    :goto_0
    new-instance p1, Lakh;

    .line 23
    .line 24
    invoke-direct {p1, p0}, Lakh;-><init>(Landroid/media/ImageReader;)V

    .line 25
    .line 26
    .line 27
    return-object p1
.end method

.method public static synthetic q(I)Ljava/lang/String;
    .locals 1

    .line 1
    const/4 v0, 0x1

    .line 2
    if-eq p0, v0, :cond_3

    .line 3
    .line 4
    const/4 v0, 0x2

    .line 5
    if-eq p0, v0, :cond_2

    .line 6
    .line 7
    const/4 v0, 0x3

    .line 8
    if-eq p0, v0, :cond_1

    .line 9
    .line 10
    const/4 v0, 0x4

    .line 11
    if-eq p0, v0, :cond_0

    .line 12
    .line 13
    const-string p0, "CLOSED"

    .line 14
    .line 15
    goto :goto_0

    .line 16
    :cond_0
    const-string p0, "CLOSING"

    .line 17
    .line 18
    goto :goto_0

    .line 19
    :cond_1
    const-string p0, "OPEN"

    .line 20
    .line 21
    goto :goto_0

    .line 22
    :cond_2
    const-string p0, "OPENING"

    .line 23
    .line 24
    goto :goto_0

    .line 25
    :cond_3
    const-string p0, "PENDING_OPEN"

    .line 26
    .line 27
    :goto_0
    return-object p0
.end method


# virtual methods
.method public a(ILapp;)V
    .locals 0

    .line 1
    return-void
.end method

.method public l(I)V
    .locals 0

    .line 1
    return-void
.end method

.method public m(II)V
    .locals 0

    .line 1
    return-void
.end method

.method public n(I)V
    .locals 0

    .line 1
    return-void
.end method

.method public r(ILauh;)V
    .locals 0

    .line 1
    return-void
.end method
