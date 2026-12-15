.class public final Lzzt;
.super Ljava/lang/Object;
.source "PG"


# direct methods
.method public static a(DD)D
    .locals 17

    .line 1
    const-wide/16 v0, 0x0

    .line 2
    .line 3
    cmpg-double v2, p0, v0

    .line 4
    .line 5
    const-wide/high16 v3, -0x4010000000000000L    # -1.0

    .line 6
    .line 7
    if-ltz v2, :cond_2

    .line 8
    .line 9
    const-wide/high16 v5, 0x4059000000000000L    # 100.0

    .line 10
    .line 11
    cmpl-double v2, p0, v5

    .line 12
    .line 13
    if-gtz v2, :cond_2

    .line 14
    .line 15
    const-wide/high16 v7, 0x4030000000000000L    # 16.0

    .line 16
    .line 17
    add-double v7, p0, v7

    .line 18
    .line 19
    const-wide/high16 v9, 0x405d000000000000L    # 116.0

    .line 20
    .line 21
    div-double/2addr v7, v9

    .line 22
    invoke-static {v7, v8}, Labpn;->b(D)D

    .line 23
    .line 24
    .line 25
    move-result-wide v7

    .line 26
    mul-double/2addr v7, v5

    .line 27
    const-wide/high16 v11, 0x4014000000000000L    # 5.0

    .line 28
    .line 29
    add-double v13, v7, v11

    .line 30
    .line 31
    div-double v13, v13, p2

    .line 32
    .line 33
    const-wide/high16 v15, -0x3fec000000000000L    # -5.0

    .line 34
    .line 35
    add-double/2addr v13, v15

    .line 36
    cmpg-double v2, v13, v0

    .line 37
    .line 38
    if-ltz v2, :cond_2

    .line 39
    .line 40
    cmpl-double v2, v13, v5

    .line 41
    .line 42
    if-gtz v2, :cond_2

    .line 43
    .line 44
    invoke-static {v7, v8, v13, v14}, Ljava/lang/Math;->max(DD)D

    .line 45
    .line 46
    .line 47
    move-result-wide v15

    .line 48
    cmpl-double v2, v15, v13

    .line 49
    .line 50
    if-eqz v2, :cond_0

    .line 51
    .line 52
    move-wide v7, v13

    .line 53
    :cond_0
    add-double/2addr v15, v11

    .line 54
    add-double/2addr v7, v11

    .line 55
    div-double/2addr v15, v7

    .line 56
    sub-double v7, v15, p2

    .line 57
    .line 58
    cmpg-double v2, v15, p2

    .line 59
    .line 60
    invoke-static {v7, v8}, Ljava/lang/Math;->abs(D)D

    .line 61
    .line 62
    .line 63
    move-result-wide v7

    .line 64
    if-gez v2, :cond_1

    .line 65
    .line 66
    const-wide v11, 0x3fa47ae147ae147bL    # 0.04

    .line 67
    .line 68
    .line 69
    .line 70
    .line 71
    cmpl-double v2, v7, v11

    .line 72
    .line 73
    if-gtz v2, :cond_2

    .line 74
    .line 75
    :cond_1
    div-double/2addr v13, v5

    .line 76
    invoke-static {v13, v14}, Labpn;->a(D)D

    .line 77
    .line 78
    .line 79
    move-result-wide v7

    .line 80
    mul-double/2addr v7, v9

    .line 81
    const-wide/high16 v9, -0x3fd0000000000000L    # -16.0

    .line 82
    .line 83
    add-double/2addr v7, v9

    .line 84
    const-wide v9, -0x4026666666666666L    # -0.4

    .line 85
    .line 86
    .line 87
    .line 88
    .line 89
    add-double/2addr v7, v9

    .line 90
    cmpg-double v0, v7, v0

    .line 91
    .line 92
    if-ltz v0, :cond_2

    .line 93
    .line 94
    cmpl-double v0, v7, v5

    .line 95
    .line 96
    if-gtz v0, :cond_2

    .line 97
    .line 98
    move-wide v3, v7

    .line 99
    :cond_2
    return-wide v3
.end method

.method public static b(DD)D
    .locals 17

    .line 1
    const-wide/16 v0, 0x0

    .line 2
    .line 3
    cmpg-double v2, p0, v0

    .line 4
    .line 5
    const-wide/high16 v3, -0x4010000000000000L    # -1.0

    .line 6
    .line 7
    if-ltz v2, :cond_2

    .line 8
    .line 9
    const-wide/high16 v5, 0x4059000000000000L    # 100.0

    .line 10
    .line 11
    cmpl-double v2, p0, v5

    .line 12
    .line 13
    if-gtz v2, :cond_2

    .line 14
    .line 15
    const-wide/high16 v7, 0x4030000000000000L    # 16.0

    .line 16
    .line 17
    add-double v7, p0, v7

    .line 18
    .line 19
    const-wide/high16 v9, 0x405d000000000000L    # 116.0

    .line 20
    .line 21
    div-double/2addr v7, v9

    .line 22
    invoke-static {v7, v8}, Labpn;->b(D)D

    .line 23
    .line 24
    .line 25
    move-result-wide v7

    .line 26
    mul-double/2addr v7, v5

    .line 27
    const-wide/high16 v11, 0x4014000000000000L    # 5.0

    .line 28
    .line 29
    add-double v13, v7, v11

    .line 30
    .line 31
    mul-double v13, v13, p2

    .line 32
    .line 33
    const-wide/high16 v15, -0x3fec000000000000L    # -5.0

    .line 34
    .line 35
    add-double/2addr v13, v15

    .line 36
    cmpg-double v2, v13, v0

    .line 37
    .line 38
    if-ltz v2, :cond_2

    .line 39
    .line 40
    cmpl-double v2, v13, v5

    .line 41
    .line 42
    if-gtz v2, :cond_2

    .line 43
    .line 44
    invoke-static {v13, v14, v7, v8}, Ljava/lang/Math;->max(DD)D

    .line 45
    .line 46
    .line 47
    move-result-wide v15

    .line 48
    cmpl-double v2, v15, v7

    .line 49
    .line 50
    if-nez v2, :cond_0

    .line 51
    .line 52
    move-wide v7, v13

    .line 53
    :cond_0
    add-double/2addr v15, v11

    .line 54
    add-double/2addr v7, v11

    .line 55
    div-double/2addr v15, v7

    .line 56
    sub-double v7, v15, p2

    .line 57
    .line 58
    cmpg-double v2, v15, p2

    .line 59
    .line 60
    invoke-static {v7, v8}, Ljava/lang/Math;->abs(D)D

    .line 61
    .line 62
    .line 63
    move-result-wide v7

    .line 64
    if-gez v2, :cond_1

    .line 65
    .line 66
    const-wide v11, 0x3fa47ae147ae147bL    # 0.04

    .line 67
    .line 68
    .line 69
    .line 70
    .line 71
    cmpl-double v2, v7, v11

    .line 72
    .line 73
    if-gtz v2, :cond_2

    .line 74
    .line 75
    :cond_1
    div-double/2addr v13, v5

    .line 76
    invoke-static {v13, v14}, Labpn;->a(D)D

    .line 77
    .line 78
    .line 79
    move-result-wide v7

    .line 80
    mul-double/2addr v7, v9

    .line 81
    const-wide/high16 v9, -0x3fd0000000000000L    # -16.0

    .line 82
    .line 83
    add-double/2addr v7, v9

    .line 84
    const-wide v9, 0x3fd999999999999aL    # 0.4

    .line 85
    .line 86
    .line 87
    .line 88
    .line 89
    add-double/2addr v7, v9

    .line 90
    cmpg-double v0, v7, v0

    .line 91
    .line 92
    if-ltz v0, :cond_2

    .line 93
    .line 94
    cmpl-double v0, v7, v5

    .line 95
    .line 96
    if-gtz v0, :cond_2

    .line 97
    .line 98
    move-wide v3, v7

    .line 99
    :cond_2
    return-wide v3
.end method

.method public static c(DD)D
    .locals 6

    .line 1
    const-wide/high16 v0, 0x4030000000000000L    # 16.0

    .line 2
    .line 3
    add-double/2addr p0, v0

    .line 4
    add-double/2addr p2, v0

    .line 5
    const-wide/high16 v0, 0x405d000000000000L    # 116.0

    .line 6
    .line 7
    div-double/2addr p0, v0

    .line 8
    invoke-static {p0, p1}, Labpn;->b(D)D

    .line 9
    .line 10
    .line 11
    move-result-wide p0

    .line 12
    div-double/2addr p2, v0

    .line 13
    invoke-static {p2, p3}, Labpn;->b(D)D

    .line 14
    .line 15
    .line 16
    move-result-wide p2

    .line 17
    const-wide/high16 v0, 0x4059000000000000L    # 100.0

    .line 18
    .line 19
    mul-double/2addr p0, v0

    .line 20
    mul-double/2addr p2, v0

    .line 21
    invoke-static {p0, p1, p2, p3}, Ljava/lang/Math;->max(DD)D

    .line 22
    .line 23
    .line 24
    move-result-wide v0

    .line 25
    const-wide/high16 v2, 0x4014000000000000L    # 5.0

    .line 26
    .line 27
    add-double v4, v0, v2

    .line 28
    .line 29
    cmpl-double v0, v0, p2

    .line 30
    .line 31
    if-eqz v0, :cond_0

    .line 32
    .line 33
    move-wide p0, p2

    .line 34
    :cond_0
    add-double/2addr p0, v2

    .line 35
    div-double/2addr v4, p0

    .line 36
    return-wide v4
.end method

.method public static d(Ljava/io/InputStream;J)J
    .locals 8

    .line 1
    new-instance v0, Lonv;

    .line 2
    .line 3
    const/16 v1, 0x11

    .line 4
    .line 5
    invoke-direct {v0, v1}, Lonv;-><init>(I)V

    .line 6
    .line 7
    .line 8
    sget-object v1, Laebt;->a:[B

    .line 9
    .line 10
    const-wide/16 v1, 0x0

    .line 11
    .line 12
    cmp-long v3, p1, v1

    .line 13
    .line 14
    if-ltz v3, :cond_1

    .line 15
    .line 16
    move-wide v3, p1

    .line 17
    :goto_0
    cmp-long v5, v3, v1

    .line 18
    .line 19
    if-lez v5, :cond_0

    .line 20
    .line 21
    invoke-static {v0}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Supplier;)Ljava/lang/Object;

    .line 22
    .line 23
    .line 24
    move-result-object v5

    .line 25
    check-cast v5, [B

    .line 26
    .line 27
    array-length v6, v5

    .line 28
    int-to-long v6, v6

    .line 29
    invoke-static {v3, v4, v6, v7}, Ljava/lang/Math;->min(JJ)J

    .line 30
    .line 31
    .line 32
    move-result-wide v6

    .line 33
    long-to-int v6, v6

    .line 34
    const/4 v7, 0x0

    .line 35
    invoke-virtual {p0, v5, v7, v6}, Ljava/io/InputStream;->read([BII)I

    .line 36
    .line 37
    .line 38
    move-result v5

    .line 39
    int-to-long v5, v5

    .line 40
    cmp-long v7, v5, v1

    .line 41
    .line 42
    if-ltz v7, :cond_0

    .line 43
    .line 44
    sub-long/2addr v3, v5

    .line 45
    goto :goto_0

    .line 46
    :cond_0
    sub-long/2addr p1, v3

    .line 47
    return-wide p1

    .line 48
    :cond_1
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 49
    .line 50
    new-instance v0, Ljava/lang/StringBuilder;

    .line 51
    .line 52
    const-string v1, "Skip count must be non-negative, actual: "

    .line 53
    .line 54
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 55
    .line 56
    .line 57
    invoke-virtual {v0, p1, p2}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    .line 58
    .line 59
    .line 60
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 61
    .line 62
    .line 63
    move-result-object p1

    .line 64
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 65
    .line 66
    .line 67
    throw p0
.end method

.method public static e(Ljava/lang/String;[BII)Z
    .locals 6

    .line 1
    sget-object v0, Ljava/nio/charset/StandardCharsets;->US_ASCII:Ljava/nio/charset/Charset;

    .line 2
    .line 3
    invoke-virtual {p0, v0}, Ljava/lang/String;->getBytes(Ljava/nio/charset/Charset;)[B

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    array-length v0, p0

    .line 8
    invoke-static {v0, p3}, Ljava/lang/Math;->min(II)I

    .line 9
    .line 10
    .line 11
    move-result v1

    .line 12
    const/4 v2, 0x0

    .line 13
    move v3, v2

    .line 14
    :goto_0
    if-ge v3, v1, :cond_0

    .line 15
    .line 16
    aget-byte v4, p0, v3

    .line 17
    .line 18
    add-int v5, p2, v3

    .line 19
    .line 20
    aget-byte v5, p1, v5

    .line 21
    .line 22
    if-ne v4, v5, :cond_1

    .line 23
    .line 24
    add-int/lit8 v3, v3, 0x1

    .line 25
    .line 26
    goto :goto_0

    .line 27
    :cond_0
    if-ne v0, p3, :cond_1

    .line 28
    .line 29
    const/4 v2, 0x1

    .line 30
    :cond_1
    return v2
.end method
