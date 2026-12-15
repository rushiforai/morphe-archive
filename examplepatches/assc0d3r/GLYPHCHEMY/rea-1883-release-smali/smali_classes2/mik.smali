.class public final Lmik;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Lmhz;


# direct methods
.method public constructor <init>(Lmhz;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 5
    .line 6
    .line 7
    move-result-object p1

    .line 8
    check-cast p1, Lmhz;

    .line 9
    .line 10
    iput-object p1, p0, Lmik;->a:Lmhz;

    .line 11
    .line 12
    return-void
.end method

.method static a(Ljava/util/List;J)[J
    .locals 19

    .line 1
    invoke-interface/range {p0 .. p0}, Ljava/util/List;->isEmpty()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x2

    .line 6
    if-eqz v0, :cond_0

    .line 7
    .line 8
    new-array v0, v1, [J

    .line 9
    .line 10
    fill-array-data v0, :array_0

    .line 11
    .line 12
    .line 13
    return-object v0

    .line 14
    :cond_0
    new-array v0, v1, [J

    .line 15
    .line 16
    const/4 v1, 0x0

    .line 17
    const-wide/16 v2, 0x0

    .line 18
    .line 19
    aput-wide v2, v0, v1

    .line 20
    .line 21
    const/4 v4, 0x1

    .line 22
    aput-wide v2, v0, v4

    .line 23
    .line 24
    invoke-interface/range {p0 .. p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 25
    .line 26
    .line 27
    move-result-object v5

    .line 28
    :goto_0
    invoke-interface {v5}, Ljava/util/Iterator;->hasNext()Z

    .line 29
    .line 30
    .line 31
    move-result v6

    .line 32
    if-eqz v6, :cond_3

    .line 33
    .line 34
    invoke-interface {v5}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 35
    .line 36
    .line 37
    move-result-object v6

    .line 38
    check-cast v6, Lmhk;

    .line 39
    .line 40
    invoke-static {v2, v3}, Ljava/lang/Math;->abs(J)J

    .line 41
    .line 42
    .line 43
    move-result-wide v7

    .line 44
    invoke-static/range {p1 .. p2}, Ljava/lang/Math;->abs(J)J

    .line 45
    .line 46
    .line 47
    move-result-wide v9

    .line 48
    cmp-long v7, v7, v9

    .line 49
    .line 50
    if-gez v7, :cond_3

    .line 51
    .line 52
    iget-object v7, v6, Lmhk;->a:Lmhf;

    .line 53
    .line 54
    invoke-virtual {v7}, Lmhf;->a()J

    .line 55
    .line 56
    .line 57
    move-result-wide v7

    .line 58
    invoke-static {v2, v3}, Ljava/lang/Math;->abs(J)J

    .line 59
    .line 60
    .line 61
    move-result-wide v9

    .line 62
    invoke-static {v7, v8}, Ljava/lang/Math;->abs(J)J

    .line 63
    .line 64
    .line 65
    move-result-wide v11

    .line 66
    cmp-long v9, v9, v11

    .line 67
    .line 68
    if-gez v9, :cond_1

    .line 69
    .line 70
    invoke-static {v7, v8}, Ljava/lang/Math;->abs(J)J

    .line 71
    .line 72
    .line 73
    move-result-wide v2

    .line 74
    invoke-static/range {p1 .. p2}, Ljava/lang/Math;->abs(J)J

    .line 75
    .line 76
    .line 77
    move-result-wide v9

    .line 78
    cmp-long v2, v2, v9

    .line 79
    .line 80
    if-gez v2, :cond_3

    .line 81
    .line 82
    move-wide v2, v7

    .line 83
    :cond_1
    iget-object v7, v6, Lmhk;->c:Lmhf;

    .line 84
    .line 85
    invoke-virtual {v7}, Lmhf;->a()J

    .line 86
    .line 87
    .line 88
    move-result-wide v7

    .line 89
    iget-object v9, v6, Lmhk;->d:Lmhf;

    .line 90
    .line 91
    invoke-virtual {v9}, Lmhf;->a()J

    .line 92
    .line 93
    .line 94
    move-result-wide v9

    .line 95
    iget-object v6, v6, Lmhk;->b:Lmhf;

    .line 96
    .line 97
    invoke-virtual {v6}, Lmhf;->a()J

    .line 98
    .line 99
    .line 100
    move-result-wide v11

    .line 101
    invoke-static {v2, v3, v11, v12}, La;->D(JJ)J

    .line 102
    .line 103
    .line 104
    move-result-wide v13

    .line 105
    invoke-static {v13, v14}, Ljava/lang/Math;->abs(J)J

    .line 106
    .line 107
    .line 108
    move-result-wide v15

    .line 109
    invoke-static/range {p1 .. p2}, Ljava/lang/Math;->abs(J)J

    .line 110
    .line 111
    .line 112
    move-result-wide v17

    .line 113
    cmp-long v6, v15, v17

    .line 114
    .line 115
    if-lez v6, :cond_2

    .line 116
    .line 117
    move v6, v4

    .line 118
    move-object/from16 p0, v5

    .line 119
    .line 120
    move-wide/from16 v4, p1

    .line 121
    .line 122
    invoke-static {v4, v5, v2, v3}, Lkvl;->i(JJ)J

    .line 123
    .line 124
    .line 125
    move-result-wide v2

    .line 126
    long-to-double v13, v2

    .line 127
    long-to-double v11, v11

    .line 128
    long-to-double v7, v7

    .line 129
    aget-wide v15, v0, v1

    .line 130
    .line 131
    div-double/2addr v13, v11

    .line 132
    mul-double/2addr v7, v13

    .line 133
    double-to-int v7, v7

    .line 134
    int-to-long v7, v7

    .line 135
    add-long/2addr v15, v7

    .line 136
    aput-wide v15, v0, v1

    .line 137
    .line 138
    long-to-double v7, v9

    .line 139
    aget-wide v9, v0, v6

    .line 140
    .line 141
    mul-double/2addr v7, v13

    .line 142
    double-to-int v7, v7

    .line 143
    int-to-long v7, v7

    .line 144
    add-long/2addr v9, v7

    .line 145
    aput-wide v9, v0, v6

    .line 146
    .line 147
    goto :goto_1

    .line 148
    :cond_2
    move v6, v4

    .line 149
    move-object/from16 p0, v5

    .line 150
    .line 151
    aget-wide v2, v0, v1

    .line 152
    .line 153
    add-long/2addr v2, v7

    .line 154
    aput-wide v2, v0, v1

    .line 155
    .line 156
    aget-wide v2, v0, v6

    .line 157
    .line 158
    add-long/2addr v2, v9

    .line 159
    aput-wide v2, v0, v6

    .line 160
    .line 161
    move-wide v2, v13

    .line 162
    :goto_1
    move-object/from16 v5, p0

    .line 163
    .line 164
    move v4, v6

    .line 165
    goto/16 :goto_0

    .line 166
    .line 167
    :cond_3
    return-object v0

    .line 168
    nop

    .line 169
    :array_0
    .array-data 8
        0x0
        0x0
    .end array-data
.end method


# virtual methods
.method public final equals(Ljava/lang/Object;)Z
    .locals 2

    .line 1
    if-ne p0, p1, :cond_0

    .line 2
    .line 3
    const/4 p0, 0x1

    .line 4
    goto :goto_0

    .line 5
    :cond_0
    if-eqz p1, :cond_1

    .line 6
    .line 7
    invoke-virtual {p0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    invoke-virtual {p1}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 12
    .line 13
    .line 14
    move-result-object v1

    .line 15
    if-ne v0, v1, :cond_1

    .line 16
    .line 17
    check-cast p1, Lmik;

    .line 18
    .line 19
    iget-object p0, p0, Lmik;->a:Lmhz;

    .line 20
    .line 21
    iget-object p1, p1, Lmik;->a:Lmhz;

    .line 22
    .line 23
    invoke-static {p0, p1}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 24
    .line 25
    .line 26
    move-result p0

    .line 27
    goto :goto_0

    .line 28
    :cond_1
    const/4 p0, 0x0

    .line 29
    :goto_0
    return p0
.end method

.method public final hashCode()I
    .locals 2

    .line 1
    iget-object p0, p0, Lmik;->a:Lmhz;

    .line 2
    .line 3
    const/4 v0, 0x1

    .line 4
    new-array v0, v0, [Ljava/lang/Object;

    .line 5
    .line 6
    const/4 v1, 0x0

    .line 7
    aput-object p0, v0, v1

    .line 8
    .line 9
    invoke-static {v0}, Lj$/util/Objects;->hash([Ljava/lang/Object;)I

    .line 10
    .line 11
    .line 12
    move-result p0

    .line 13
    return p0
.end method

.method public final toString()Ljava/lang/String;
    .locals 2

    .line 1
    iget-object p0, p0, Lmik;->a:Lmhz;

    .line 2
    .line 3
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    new-instance v0, Ljava/lang/StringBuilder;

    .line 8
    .line 9
    const-string v1, "TimeSignalAdapter{internalTimeSignal="

    .line 10
    .line 11
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 12
    .line 13
    .line 14
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 15
    .line 16
    .line 17
    const/16 p0, 0x7d

    .line 18
    .line 19
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 20
    .line 21
    .line 22
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    return-object p0
.end method
