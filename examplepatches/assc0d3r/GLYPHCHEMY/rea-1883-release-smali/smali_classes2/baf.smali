.class public final Lbaf;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public a:[J

.field public b:[J

.field public c:I

.field public d:I


# direct methods
.method public constructor <init>()V
    .locals 1

    .line 32
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    sget-object v0, Lbap;->a:[J

    iput-object v0, p0, Lbaf;->a:[J

    .line 33
    sget-object v0, Lbag;->a:[J

    iput-object v0, p0, Lbaf;->b:[J

    return-void
.end method

.method public constructor <init>([B)V
    .locals 5

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    sget-object p1, Lbap;->a:[J

    .line 5
    .line 6
    iput-object p1, p0, Lbaf;->a:[J

    .line 7
    .line 8
    sget-object v0, Lbag;->a:[J

    .line 9
    .line 10
    iput-object v0, p0, Lbaf;->b:[J

    .line 11
    .line 12
    const/4 v0, 0x0

    .line 13
    iput v0, p0, Lbaf;->c:I

    .line 14
    .line 15
    iput-object p1, p0, Lbaf;->a:[J

    .line 16
    .line 17
    aget-wide v1, p1, v0

    .line 18
    .line 19
    const-wide/16 v3, -0x100

    .line 20
    .line 21
    and-long/2addr v1, v3

    .line 22
    const-wide/16 v3, 0xff

    .line 23
    .line 24
    or-long/2addr v1, v3

    .line 25
    aput-wide v1, p1, v0

    .line 26
    .line 27
    new-array p1, v0, [J

    .line 28
    .line 29
    iput-object p1, p0, Lbaf;->b:[J

    .line 30
    .line 31
    return-void
.end method


# virtual methods
.method public final equals(Ljava/lang/Object;)Z
    .locals 20

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    if-ne v1, v0, :cond_0

    .line 6
    .line 7
    const/4 v2, 0x1

    .line 8
    return v2

    .line 9
    :cond_0
    instance-of v3, v1, Lbaf;

    .line 10
    .line 11
    const/4 v4, 0x0

    .line 12
    if-eqz v3, :cond_3

    .line 13
    .line 14
    check-cast v1, Lbaf;

    .line 15
    .line 16
    iget v3, v1, Lbaf;->d:I

    .line 17
    .line 18
    iget-object v3, v0, Lbaf;->b:[J

    .line 19
    .line 20
    iget-object v0, v0, Lbaf;->a:[J

    .line 21
    .line 22
    array-length v5, v0

    .line 23
    aget-wide v5, v0, v4

    .line 24
    .line 25
    not-long v5, v5

    .line 26
    const-wide v7, -0x7f7f7f7f7f7f7f80L    # -2.937446524422997E-306

    .line 27
    .line 28
    .line 29
    .line 30
    .line 31
    and-long/2addr v5, v7

    .line 32
    :goto_0
    const-wide/16 v9, 0x0

    .line 33
    .line 34
    cmp-long v0, v5, v9

    .line 35
    .line 36
    if-eqz v0, :cond_5

    .line 37
    .line 38
    invoke-static {v5, v6}, Ljava/lang/Long;->numberOfTrailingZeros(J)I

    .line 39
    .line 40
    .line 41
    move-result v0

    .line 42
    ushr-int/lit8 v0, v0, 0x3

    .line 43
    .line 44
    aget-wide v11, v3, v0

    .line 45
    .line 46
    invoke-static {v11, v12}, La;->j(J)I

    .line 47
    .line 48
    .line 49
    move-result v0

    .line 50
    iget v13, v1, Lbaf;->c:I

    .line 51
    .line 52
    :goto_1
    ushr-int/lit8 v13, v0, 0x10

    .line 53
    .line 54
    xor-int/2addr v13, v0

    .line 55
    iget-object v14, v1, Lbaf;->a:[J

    .line 56
    .line 57
    move-object/from16 p1, v3

    .line 58
    .line 59
    const/4 v15, 0x1

    .line 60
    aget-wide v2, v14, v4

    .line 61
    .line 62
    aget-wide v16, v14, v15

    .line 63
    .line 64
    const v14, -0x3361d2af    # -8.293031E7f

    .line 65
    .line 66
    .line 67
    mul-int/2addr v13, v14

    .line 68
    ushr-int/lit8 v14, v13, 0x10

    .line 69
    .line 70
    xor-int/2addr v13, v14

    .line 71
    and-int/lit8 v13, v13, 0x7f

    .line 72
    .line 73
    int-to-long v13, v13

    .line 74
    const-wide v16, 0x101010101010101L

    .line 75
    .line 76
    .line 77
    .line 78
    .line 79
    mul-long v13, v13, v16

    .line 80
    .line 81
    xor-long/2addr v13, v2

    .line 82
    const-wide v16, -0x101010101010101L

    .line 83
    .line 84
    .line 85
    .line 86
    .line 87
    add-long v16, v13, v16

    .line 88
    .line 89
    not-long v13, v13

    .line 90
    and-long v16, v16, v13

    .line 91
    .line 92
    and-long v16, v16, v7

    .line 93
    .line 94
    :goto_2
    cmp-long v13, v16, v9

    .line 95
    .line 96
    if-eqz v13, :cond_2

    .line 97
    .line 98
    iget-object v13, v1, Lbaf;->b:[J

    .line 99
    .line 100
    aget-wide v18, v13, v4

    .line 101
    .line 102
    cmp-long v13, v18, v11

    .line 103
    .line 104
    const-wide/16 v18, -0x1

    .line 105
    .line 106
    if-nez v13, :cond_1

    .line 107
    .line 108
    add-long v18, v5, v18

    .line 109
    .line 110
    and-long v5, v5, v18

    .line 111
    .line 112
    move-object/from16 v3, p1

    .line 113
    .line 114
    goto :goto_0

    .line 115
    :cond_1
    add-long v18, v16, v18

    .line 116
    .line 117
    and-long v16, v16, v18

    .line 118
    .line 119
    goto :goto_2

    .line 120
    :cond_2
    not-long v13, v2

    .line 121
    const/16 v16, 0x6

    .line 122
    .line 123
    shl-long v13, v13, v16

    .line 124
    .line 125
    and-long/2addr v2, v13

    .line 126
    and-long/2addr v2, v7

    .line 127
    cmp-long v2, v2, v9

    .line 128
    .line 129
    if-eqz v2, :cond_4

    .line 130
    .line 131
    :cond_3
    move v2, v4

    .line 132
    goto :goto_3

    .line 133
    :cond_4
    move-object/from16 v3, p1

    .line 134
    .line 135
    goto :goto_1

    .line 136
    :cond_5
    const/4 v15, 0x1

    .line 137
    move v2, v15

    .line 138
    :goto_3
    return v2
.end method

.method public final hashCode()I
    .locals 6

    .line 1
    iget-object v0, p0, Lbaf;->b:[J

    .line 2
    .line 3
    iget-object p0, p0, Lbaf;->a:[J

    .line 4
    .line 5
    array-length v1, p0

    .line 6
    const/4 v1, 0x0

    .line 7
    aget-wide v2, p0, v1

    .line 8
    .line 9
    not-long v2, v2

    .line 10
    const-wide v4, -0x7f7f7f7f7f7f7f80L    # -2.937446524422997E-306

    .line 11
    .line 12
    .line 13
    .line 14
    .line 15
    and-long/2addr v2, v4

    .line 16
    :goto_0
    const-wide/16 v4, 0x0

    .line 17
    .line 18
    cmp-long p0, v2, v4

    .line 19
    .line 20
    if-eqz p0, :cond_0

    .line 21
    .line 22
    invoke-static {v2, v3}, Ljava/lang/Long;->numberOfTrailingZeros(J)I

    .line 23
    .line 24
    .line 25
    move-result p0

    .line 26
    ushr-int/lit8 p0, p0, 0x3

    .line 27
    .line 28
    aget-wide v4, v0, p0

    .line 29
    .line 30
    invoke-static {v4, v5}, La;->j(J)I

    .line 31
    .line 32
    .line 33
    move-result p0

    .line 34
    add-int/2addr v1, p0

    .line 35
    const-wide/16 v4, -0x1

    .line 36
    .line 37
    add-long/2addr v4, v2

    .line 38
    and-long/2addr v2, v4

    .line 39
    goto :goto_0

    .line 40
    :cond_0
    return v1
.end method

.method public final toString()Ljava/lang/String;
    .locals 7

    .line 1
    new-instance v0, Ljava/lang/StringBuilder;

    .line 2
    .line 3
    const-string v1, "["

    .line 4
    .line 5
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    iget-object v1, p0, Lbaf;->b:[J

    .line 9
    .line 10
    iget-object p0, p0, Lbaf;->a:[J

    .line 11
    .line 12
    array-length v2, p0

    .line 13
    const/4 v2, 0x0

    .line 14
    aget-wide v3, p0, v2

    .line 15
    .line 16
    not-long v3, v3

    .line 17
    const-wide v5, -0x7f7f7f7f7f7f7f80L    # -2.937446524422997E-306

    .line 18
    .line 19
    .line 20
    .line 21
    .line 22
    and-long/2addr v3, v5

    .line 23
    :goto_0
    const-wide/16 v5, 0x0

    .line 24
    .line 25
    cmp-long p0, v3, v5

    .line 26
    .line 27
    if-eqz p0, :cond_2

    .line 28
    .line 29
    invoke-static {v3, v4}, Ljava/lang/Long;->numberOfTrailingZeros(J)I

    .line 30
    .line 31
    .line 32
    move-result p0

    .line 33
    ushr-int/lit8 p0, p0, 0x3

    .line 34
    .line 35
    aget-wide v5, v1, p0

    .line 36
    .line 37
    if-eqz v2, :cond_0

    .line 38
    .line 39
    const-string p0, ", "

    .line 40
    .line 41
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/CharSequence;)Ljava/lang/StringBuilder;

    .line 42
    .line 43
    .line 44
    :cond_0
    const/4 p0, -0x1

    .line 45
    if-ne v2, p0, :cond_1

    .line 46
    .line 47
    const-string p0, "..."

    .line 48
    .line 49
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/CharSequence;)Ljava/lang/StringBuilder;

    .line 50
    .line 51
    .line 52
    goto :goto_1

    .line 53
    :cond_1
    invoke-virtual {v0, v5, v6}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    .line 54
    .line 55
    .line 56
    add-int/lit8 v2, v2, 0x1

    .line 57
    .line 58
    const-wide/16 v5, -0x1

    .line 59
    .line 60
    add-long/2addr v5, v3

    .line 61
    and-long/2addr v3, v5

    .line 62
    goto :goto_0

    .line 63
    :cond_2
    :goto_1
    const-string p0, "]"

    .line 64
    .line 65
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/CharSequence;)Ljava/lang/StringBuilder;

    .line 66
    .line 67
    .line 68
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 69
    .line 70
    .line 71
    move-result-object p0

    .line 72
    return-object p0
.end method
