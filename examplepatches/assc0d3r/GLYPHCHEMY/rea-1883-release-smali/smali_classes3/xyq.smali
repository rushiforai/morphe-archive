.class public final Lxyq;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final synthetic a:I


# direct methods
.method static constructor <clinit>()V
    .locals 0

    .line 1
    return-void
.end method

.method public static a(DLjava/math/RoundingMode;)J
    .locals 7

    .line 1
    invoke-static {p0, p1}, Lswv;->i(D)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_4

    .line 6
    .line 7
    sget-object v0, Lxyp;->a:[I

    .line 8
    .line 9
    invoke-virtual {p2}, Ljava/math/RoundingMode;->ordinal()I

    .line 10
    .line 11
    .line 12
    move-result v1

    .line 13
    aget v0, v0, v1

    .line 14
    .line 15
    const-wide/high16 v1, 0x3fe0000000000000L    # 0.5

    .line 16
    .line 17
    const-wide/16 v3, 0x0

    .line 18
    .line 19
    packed-switch v0, :pswitch_data_0

    .line 20
    .line 21
    .line 22
    new-instance p0, Ljava/lang/AssertionError;

    .line 23
    .line 24
    invoke-direct {p0}, Ljava/lang/AssertionError;-><init>()V

    .line 25
    .line 26
    .line 27
    throw p0

    .line 28
    :pswitch_0
    invoke-static {p0, p1}, Ljava/lang/Math;->rint(D)D

    .line 29
    .line 30
    .line 31
    move-result-wide v3

    .line 32
    sub-double v5, p0, v3

    .line 33
    .line 34
    invoke-static {v5, v6}, Ljava/lang/Math;->abs(D)D

    .line 35
    .line 36
    .line 37
    move-result-wide v5

    .line 38
    cmpl-double v0, v5, v1

    .line 39
    .line 40
    if-nez v0, :cond_2

    .line 41
    .line 42
    goto :goto_2

    .line 43
    :pswitch_1
    invoke-static {p0, p1}, Ljava/lang/Math;->rint(D)D

    .line 44
    .line 45
    .line 46
    move-result-wide v3

    .line 47
    sub-double v5, p0, v3

    .line 48
    .line 49
    invoke-static {v5, v6}, Ljava/lang/Math;->abs(D)D

    .line 50
    .line 51
    .line 52
    move-result-wide v5

    .line 53
    cmpl-double v0, v5, v1

    .line 54
    .line 55
    if-nez v0, :cond_2

    .line 56
    .line 57
    invoke-static {v1, v2, p0, p1}, Ljava/lang/Math;->copySign(DD)D

    .line 58
    .line 59
    .line 60
    move-result-wide v0

    .line 61
    add-double v3, p0, v0

    .line 62
    .line 63
    goto :goto_3

    .line 64
    :pswitch_2
    invoke-static {p0, p1}, Ljava/lang/Math;->rint(D)D

    .line 65
    .line 66
    .line 67
    move-result-wide v3

    .line 68
    goto :goto_3

    .line 69
    :pswitch_3
    invoke-static {p0, p1}, Lxyq;->b(D)Z

    .line 70
    .line 71
    .line 72
    move-result v0

    .line 73
    if-nez v0, :cond_1

    .line 74
    .line 75
    double-to-long v0, p0

    .line 76
    cmpl-double v2, p0, v3

    .line 77
    .line 78
    if-lez v2, :cond_0

    .line 79
    .line 80
    const/4 v2, 0x1

    .line 81
    goto :goto_0

    .line 82
    :cond_0
    const/4 v2, -0x1

    .line 83
    :goto_0
    int-to-long v2, v2

    .line 84
    goto :goto_1

    .line 85
    :pswitch_4
    cmpg-double v0, p0, v3

    .line 86
    .line 87
    if-lez v0, :cond_1

    .line 88
    .line 89
    invoke-static {p0, p1}, Lxyq;->b(D)Z

    .line 90
    .line 91
    .line 92
    move-result v0

    .line 93
    if-nez v0, :cond_1

    .line 94
    .line 95
    double-to-long v0, p0

    .line 96
    const-wide/16 v2, 0x1

    .line 97
    .line 98
    goto :goto_1

    .line 99
    :pswitch_5
    cmpl-double v0, p0, v3

    .line 100
    .line 101
    if-gez v0, :cond_1

    .line 102
    .line 103
    invoke-static {p0, p1}, Lxyq;->b(D)Z

    .line 104
    .line 105
    .line 106
    move-result v0

    .line 107
    if-nez v0, :cond_1

    .line 108
    .line 109
    double-to-long v0, p0

    .line 110
    const-wide/16 v2, -0x1

    .line 111
    .line 112
    :goto_1
    add-long/2addr v0, v2

    .line 113
    long-to-double v3, v0

    .line 114
    goto :goto_3

    .line 115
    :pswitch_6
    invoke-static {p0, p1}, Lxyq;->b(D)Z

    .line 116
    .line 117
    .line 118
    move-result v0

    .line 119
    invoke-static {v0}, Lxku;->z(Z)V

    .line 120
    .line 121
    .line 122
    :cond_1
    :goto_2
    :pswitch_7
    move-wide v3, p0

    .line 123
    :cond_2
    :goto_3
    const-wide/high16 v0, -0x3c20000000000000L    # -9.223372036854776E18

    .line 124
    .line 125
    sub-double/2addr v0, v3

    .line 126
    const-wide/high16 v5, 0x3ff0000000000000L    # 1.0

    .line 127
    .line 128
    cmpg-double v0, v0, v5

    .line 129
    .line 130
    const-wide/high16 v1, 0x43e0000000000000L    # 9.223372036854776E18

    .line 131
    .line 132
    cmpg-double v1, v3, v1

    .line 133
    .line 134
    and-int/2addr v0, v1

    .line 135
    if-gez v0, :cond_3

    .line 136
    .line 137
    double-to-long p0, v3

    .line 138
    return-wide p0

    .line 139
    :cond_3
    new-instance v0, Ljava/lang/ArithmeticException;

    .line 140
    .line 141
    invoke-static {p2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 142
    .line 143
    .line 144
    move-result-object p2

    .line 145
    new-instance v1, Ljava/lang/StringBuilder;

    .line 146
    .line 147
    const-string v2, "rounded value is out of range for input "

    .line 148
    .line 149
    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 150
    .line 151
    .line 152
    invoke-virtual {v1, p0, p1}, Ljava/lang/StringBuilder;->append(D)Ljava/lang/StringBuilder;

    .line 153
    .line 154
    .line 155
    const-string p0, " and rounding mode "

    .line 156
    .line 157
    invoke-virtual {v1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 158
    .line 159
    .line 160
    invoke-virtual {v1, p2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 161
    .line 162
    .line 163
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 164
    .line 165
    .line 166
    move-result-object p0

    .line 167
    invoke-direct {v0, p0}, Ljava/lang/ArithmeticException;-><init>(Ljava/lang/String;)V

    .line 168
    .line 169
    .line 170
    throw v0

    .line 171
    :cond_4
    new-instance p0, Ljava/lang/ArithmeticException;

    .line 172
    .line 173
    const-string p1, "input is infinite or NaN"

    .line 174
    .line 175
    invoke-direct {p0, p1}, Ljava/lang/ArithmeticException;-><init>(Ljava/lang/String;)V

    .line 176
    .line 177
    .line 178
    throw p0

    .line 179
    :pswitch_data_0
    .packed-switch 0x1
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_7
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method

.method public static b(D)Z
    .locals 7

    .line 1
    invoke-static {p0, p1}, Lswv;->i(D)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x0

    .line 6
    if-eqz v0, :cond_2

    .line 7
    .line 8
    const-wide/16 v2, 0x0

    .line 9
    .line 10
    cmpl-double v0, p0, v2

    .line 11
    .line 12
    const/4 v2, 0x1

    .line 13
    if-eqz v0, :cond_1

    .line 14
    .line 15
    invoke-static {p0, p1}, Lswv;->i(D)Z

    .line 16
    .line 17
    .line 18
    move-result v0

    .line 19
    const-string v3, "not a normal value"

    .line 20
    .line 21
    invoke-static {v0, v3}, Lwcs;->bi(ZLjava/lang/Object;)V

    .line 22
    .line 23
    .line 24
    invoke-static {p0, p1}, Ljava/lang/Math;->getExponent(D)I

    .line 25
    .line 26
    .line 27
    move-result v0

    .line 28
    invoke-static {p0, p1}, Ljava/lang/Double;->doubleToRawLongBits(D)J

    .line 29
    .line 30
    .line 31
    move-result-wide v3

    .line 32
    const-wide v5, 0xfffffffffffffL

    .line 33
    .line 34
    .line 35
    .line 36
    .line 37
    and-long/2addr v3, v5

    .line 38
    const/16 v5, -0x3ff

    .line 39
    .line 40
    if-ne v0, v5, :cond_0

    .line 41
    .line 42
    shl-long/2addr v3, v2

    .line 43
    goto :goto_0

    .line 44
    :cond_0
    const-wide/high16 v5, 0x10000000000000L

    .line 45
    .line 46
    or-long/2addr v3, v5

    .line 47
    :goto_0
    invoke-static {v3, v4}, Ljava/lang/Long;->numberOfTrailingZeros(J)I

    .line 48
    .line 49
    .line 50
    move-result v0

    .line 51
    rsub-int/lit8 v0, v0, 0x34

    .line 52
    .line 53
    invoke-static {p0, p1}, Ljava/lang/Math;->getExponent(D)I

    .line 54
    .line 55
    .line 56
    move-result p0

    .line 57
    if-gt v0, p0, :cond_2

    .line 58
    .line 59
    :cond_1
    move v1, v2

    .line 60
    :cond_2
    return v1
.end method
