.class public final Lhia;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field private final a:J

.field private b:I

.field private c:I

.field private d:I

.field private e:I


# direct methods
.method public constructor <init>()V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    iput v0, p0, Lhia;->b:I

    .line 6
    .line 7
    iput v0, p0, Lhia;->c:I

    .line 8
    .line 9
    iput v0, p0, Lhia;->d:I

    .line 10
    .line 11
    iput v0, p0, Lhia;->e:I

    .line 12
    .line 13
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 14
    .line 15
    .line 16
    move-result-wide v0

    .line 17
    iput-wide v0, p0, Lhia;->a:J

    .line 18
    .line 19
    return-void
.end method


# virtual methods
.method final a()Ljava/lang/String;
    .locals 14

    .line 1
    sget-object v0, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 2
    .line 3
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 4
    .line 5
    .line 6
    move-result-wide v1

    .line 7
    iget-wide v3, p0, Lhia;->a:J

    .line 8
    .line 9
    sub-long/2addr v1, v3

    .line 10
    const-wide/16 v3, 0x3e8

    .line 11
    .line 12
    div-long/2addr v1, v3

    .line 13
    sget-object v3, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 14
    .line 15
    const-wide/32 v4, 0x15180

    .line 16
    .line 17
    .line 18
    div-long v6, v1, v4

    .line 19
    .line 20
    invoke-static {v6, v7}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 21
    .line 22
    .line 23
    move-result-object v6

    .line 24
    const/4 v7, 0x4

    .line 25
    new-array v8, v7, [Ljava/lang/Object;

    .line 26
    .line 27
    const/4 v9, 0x0

    .line 28
    aput-object v6, v8, v9

    .line 29
    .line 30
    rem-long v4, v1, v4

    .line 31
    .line 32
    const-wide/16 v10, 0xe10

    .line 33
    .line 34
    div-long/2addr v4, v10

    .line 35
    invoke-static {v4, v5}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 36
    .line 37
    .line 38
    move-result-object v4

    .line 39
    const/4 v5, 0x1

    .line 40
    aput-object v4, v8, v5

    .line 41
    .line 42
    rem-long v10, v1, v10

    .line 43
    .line 44
    const-wide/16 v12, 0x3c

    .line 45
    .line 46
    div-long/2addr v10, v12

    .line 47
    invoke-static {v10, v11}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 48
    .line 49
    .line 50
    move-result-object v4

    .line 51
    const/4 v6, 0x2

    .line 52
    aput-object v4, v8, v6

    .line 53
    .line 54
    rem-long/2addr v1, v12

    .line 55
    invoke-static {v1, v2}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 56
    .line 57
    .line 58
    move-result-object v1

    .line 59
    const/4 v2, 0x3

    .line 60
    aput-object v1, v8, v2

    .line 61
    .line 62
    const-string v1, "%dd %02d:%02d:%02d"

    .line 63
    .line 64
    invoke-static {v3, v1, v8}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 65
    .line 66
    .line 67
    move-result-object v1

    .line 68
    iget v3, p0, Lhia;->b:I

    .line 69
    .line 70
    iget v4, p0, Lhia;->c:I

    .line 71
    .line 72
    add-int/2addr v4, v3

    .line 73
    const-wide/high16 v10, -0x4010000000000000L    # -1.0

    .line 74
    .line 75
    if-lez v4, :cond_0

    .line 76
    .line 77
    int-to-double v12, v3

    .line 78
    int-to-double v3, v4

    .line 79
    div-double/2addr v12, v3

    .line 80
    goto :goto_0

    .line 81
    :cond_0
    move-wide v12, v10

    .line 82
    :goto_0
    const-wide/high16 v3, 0x4059000000000000L    # 100.0

    .line 83
    .line 84
    mul-double/2addr v12, v3

    .line 85
    invoke-static {v12, v13}, Ljava/lang/Double;->valueOf(D)Ljava/lang/Double;

    .line 86
    .line 87
    .line 88
    move-result-object v3

    .line 89
    iget v4, p0, Lhia;->e:I

    .line 90
    .line 91
    if-lez v4, :cond_1

    .line 92
    .line 93
    iget v8, p0, Lhia;->d:I

    .line 94
    .line 95
    int-to-double v10, v8

    .line 96
    int-to-double v12, v4

    .line 97
    div-double/2addr v10, v12

    .line 98
    :cond_1
    invoke-static {v10, v11}, Ljava/lang/Double;->valueOf(D)Ljava/lang/Double;

    .line 99
    .line 100
    .line 101
    move-result-object v4

    .line 102
    const/4 v8, 0x7

    .line 103
    new-array v8, v8, [Ljava/lang/Object;

    .line 104
    .line 105
    aput-object v4, v8, v6

    .line 106
    .line 107
    iget v4, p0, Lhia;->b:I

    .line 108
    .line 109
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 110
    .line 111
    .line 112
    move-result-object v4

    .line 113
    aput-object v4, v8, v2

    .line 114
    .line 115
    iget v2, p0, Lhia;->c:I

    .line 116
    .line 117
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 118
    .line 119
    .line 120
    move-result-object v2

    .line 121
    aput-object v2, v8, v7

    .line 122
    .line 123
    iget v2, p0, Lhia;->d:I

    .line 124
    .line 125
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 126
    .line 127
    .line 128
    move-result-object v2

    .line 129
    const/4 v4, 0x5

    .line 130
    aput-object v2, v8, v4

    .line 131
    .line 132
    iget p0, p0, Lhia;->e:I

    .line 133
    .line 134
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 135
    .line 136
    .line 137
    move-result-object p0

    .line 138
    aput-object v1, v8, v9

    .line 139
    .line 140
    aput-object v3, v8, v5

    .line 141
    .line 142
    const/4 v1, 0x6

    .line 143
    aput-object p0, v8, v1

    .line 144
    .line 145
    const-string p0, "[%s] Top1Confirmation: %f CharacterDeletionRate: %f (Top1Confirms: %d SelectOtherCandidates: %d NumCharsConfirmed: %d NumCharsDeleted: %d)"

    .line 146
    .line 147
    invoke-static {v0, p0, v8}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 148
    .line 149
    .line 150
    move-result-object p0

    .line 151
    return-object p0
.end method

.method final b(Lxra;I)Z
    .locals 1

    .line 1
    invoke-virtual {p1}, Lxra;->ordinal()I

    .line 2
    .line 3
    .line 4
    move-result p1

    .line 5
    const/4 v0, 0x1

    .line 6
    packed-switch p1, :pswitch_data_0

    .line 7
    .line 8
    .line 9
    :pswitch_0
    const/4 v0, 0x0

    .line 10
    goto :goto_2

    .line 11
    :pswitch_1
    iget p1, p0, Lhia;->d:I

    .line 12
    .line 13
    add-int/2addr p1, v0

    .line 14
    iput p1, p0, Lhia;->d:I

    .line 15
    .line 16
    :pswitch_2
    iget p1, p0, Lhia;->b:I

    .line 17
    .line 18
    add-int/2addr p1, v0

    .line 19
    iput p1, p0, Lhia;->b:I

    .line 20
    .line 21
    goto :goto_0

    .line 22
    :pswitch_3
    iget p1, p0, Lhia;->e:I

    .line 23
    .line 24
    add-int/2addr p1, v0

    .line 25
    iput p1, p0, Lhia;->e:I

    .line 26
    .line 27
    :pswitch_4
    iget p1, p0, Lhia;->c:I

    .line 28
    .line 29
    add-int/2addr p1, v0

    .line 30
    iput p1, p0, Lhia;->c:I

    .line 31
    .line 32
    :goto_0
    iget p1, p0, Lhia;->d:I

    .line 33
    .line 34
    add-int/2addr p1, p2

    .line 35
    goto :goto_1

    .line 36
    :pswitch_5
    iget p1, p0, Lhia;->e:I

    .line 37
    .line 38
    add-int/2addr p1, v0

    .line 39
    iput p1, p0, Lhia;->e:I

    .line 40
    .line 41
    goto :goto_2

    .line 42
    :pswitch_6
    iget p1, p0, Lhia;->d:I

    .line 43
    .line 44
    add-int/2addr p1, v0

    .line 45
    :goto_1
    iput p1, p0, Lhia;->d:I

    .line 46
    .line 47
    :goto_2
    return v0

    .line 48
    nop

    .line 49
    :pswitch_data_0
    .packed-switch 0x6
        :pswitch_6
        :pswitch_0
        :pswitch_5
        :pswitch_3
        :pswitch_2
        :pswitch_4
        :pswitch_0
        :pswitch_0
        :pswitch_2
        :pswitch_1
        :pswitch_2
        :pswitch_2
        :pswitch_2
    .end packed-switch
.end method
