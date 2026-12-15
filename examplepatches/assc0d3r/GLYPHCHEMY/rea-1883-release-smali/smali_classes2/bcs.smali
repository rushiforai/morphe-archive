.class public final synthetic Lbcs;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lbco;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Lbcs;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lbcs;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a(D)D
    .locals 12

    .line 1
    iget v0, p0, Lbcs;->$cid:I

    .line 2
    .line 3
    packed-switch v0, :pswitch_data_0

    .line 4
    .line 5
    .line 6
    move-wide v0, p1

    .line 7
    iget-object p0, p0, Lbcs;->a:Ljava/lang/Object;

    .line 8
    .line 9
    check-cast p0, Lbcv;

    .line 10
    .line 11
    iget-wide p1, p0, Lbcv;->e:D

    .line 12
    .line 13
    iget-wide v2, p0, Lbcv;->d:D

    .line 14
    .line 15
    mul-double/2addr p1, v2

    .line 16
    cmpl-double p1, v0, p1

    .line 17
    .line 18
    if-ltz p1, :cond_1

    .line 19
    .line 20
    iget-wide p1, p0, Lbcv;->a:D

    .line 21
    .line 22
    iget-wide v2, p0, Lbcv;->f:D

    .line 23
    .line 24
    iget-wide v4, p0, Lbcv;->c:D

    .line 25
    .line 26
    iget-wide v6, p0, Lbcv;->b:D

    .line 27
    .line 28
    sub-double/2addr v0, v2

    .line 29
    const-wide/high16 v2, 0x3ff0000000000000L    # 1.0

    .line 30
    .line 31
    div-double/2addr v2, p1

    .line 32
    invoke-static {v0, v1, v2, v3}, Ljava/lang/Math;->pow(DD)D

    .line 33
    .line 34
    .line 35
    move-result-wide p0

    .line 36
    sub-double/2addr p0, v4

    .line 37
    div-double/2addr p0, v6

    .line 38
    return-wide p0

    .line 39
    :pswitch_0
    iget-object p0, p0, Lbcs;->a:Ljava/lang/Object;

    .line 40
    .line 41
    check-cast p0, Lbcv;

    .line 42
    .line 43
    iget-wide v10, p0, Lbcv;->a:D

    .line 44
    .line 45
    iget-wide v8, p0, Lbcv;->e:D

    .line 46
    .line 47
    iget-wide v6, p0, Lbcv;->d:D

    .line 48
    .line 49
    iget-wide v4, p0, Lbcv;->c:D

    .line 50
    .line 51
    iget-wide v2, p0, Lbcv;->b:D

    .line 52
    .line 53
    move-wide v0, p1

    .line 54
    invoke-static/range {v0 .. v11}, Lbbx;->e(DDDDDD)D

    .line 55
    .line 56
    .line 57
    move-result-wide p0

    .line 58
    return-wide p0

    .line 59
    :pswitch_1
    move-wide v0, p1

    .line 60
    sget-object p1, Lbcj;->a:[F

    .line 61
    .line 62
    iget-object p0, p0, Lbcs;->a:Ljava/lang/Object;

    .line 63
    .line 64
    check-cast p0, Lbcv;

    .line 65
    .line 66
    invoke-static {p0, v0, v1}, Lbcj;->d(Lbcv;D)D

    .line 67
    .line 68
    .line 69
    move-result-wide p0

    .line 70
    return-wide p0

    .line 71
    :pswitch_2
    move-wide v0, p1

    .line 72
    sget-object p1, Lbcj;->a:[F

    .line 73
    .line 74
    iget-object p0, p0, Lbcs;->a:Ljava/lang/Object;

    .line 75
    .line 76
    check-cast p0, Lbcv;

    .line 77
    .line 78
    invoke-static {p0, v0, v1}, Lbcj;->b(Lbcv;D)D

    .line 79
    .line 80
    .line 81
    move-result-wide p0

    .line 82
    return-wide p0

    .line 83
    :pswitch_3
    move-wide v0, p1

    .line 84
    iget-object p0, p0, Lbcs;->a:Ljava/lang/Object;

    .line 85
    .line 86
    check-cast p0, Lbcv;

    .line 87
    .line 88
    iget-wide p1, p0, Lbcv;->e:D

    .line 89
    .line 90
    cmpl-double p1, v0, p1

    .line 91
    .line 92
    if-ltz p1, :cond_0

    .line 93
    .line 94
    iget-wide p1, p0, Lbcv;->a:D

    .line 95
    .line 96
    iget-wide v2, p0, Lbcv;->f:D

    .line 97
    .line 98
    iget-wide v4, p0, Lbcv;->c:D

    .line 99
    .line 100
    iget-wide v6, p0, Lbcv;->b:D

    .line 101
    .line 102
    mul-double/2addr v6, v0

    .line 103
    add-double/2addr v6, v4

    .line 104
    invoke-static {v6, v7, p1, p2}, Ljava/lang/Math;->pow(DD)D

    .line 105
    .line 106
    .line 107
    move-result-wide p0

    .line 108
    add-double/2addr p0, v2

    .line 109
    goto :goto_0

    .line 110
    :cond_0
    iget-wide p1, p0, Lbcv;->g:D

    .line 111
    .line 112
    iget-wide v2, p0, Lbcv;->d:D

    .line 113
    .line 114
    mul-double/2addr v2, v0

    .line 115
    add-double p0, v2, p1

    .line 116
    .line 117
    goto :goto_0

    .line 118
    :pswitch_4
    move-wide v0, p1

    .line 119
    iget-object p0, p0, Lbcs;->a:Ljava/lang/Object;

    .line 120
    .line 121
    check-cast p0, Lbcv;

    .line 122
    .line 123
    iget-wide v10, p0, Lbcv;->a:D

    .line 124
    .line 125
    iget-wide v8, p0, Lbcv;->e:D

    .line 126
    .line 127
    iget-wide v6, p0, Lbcv;->d:D

    .line 128
    .line 129
    iget-wide v4, p0, Lbcv;->c:D

    .line 130
    .line 131
    iget-wide v2, p0, Lbcv;->b:D

    .line 132
    .line 133
    invoke-static/range {v0 .. v11}, Lbbx;->f(DDDDDD)D

    .line 134
    .line 135
    .line 136
    move-result-wide p0

    .line 137
    goto :goto_0

    .line 138
    :pswitch_5
    move-wide v0, p1

    .line 139
    sget-object p1, Lbcj;->a:[F

    .line 140
    .line 141
    iget-object p0, p0, Lbcs;->a:Ljava/lang/Object;

    .line 142
    .line 143
    check-cast p0, Lbcv;

    .line 144
    .line 145
    invoke-static {p0, v0, v1}, Lbcj;->c(Lbcv;D)D

    .line 146
    .line 147
    .line 148
    move-result-wide p0

    .line 149
    goto :goto_0

    .line 150
    :pswitch_6
    move-wide v0, p1

    .line 151
    sget-object p1, Lbcj;->a:[F

    .line 152
    .line 153
    iget-object p0, p0, Lbcs;->a:Ljava/lang/Object;

    .line 154
    .line 155
    check-cast p0, Lbcv;

    .line 156
    .line 157
    invoke-static {p0, v0, v1}, Lbcj;->a(Lbcv;D)D

    .line 158
    .line 159
    .line 160
    move-result-wide p0

    .line 161
    goto :goto_0

    .line 162
    :pswitch_7
    move-wide v0, p1

    .line 163
    iget-object p0, p0, Lbcs;->a:Ljava/lang/Object;

    .line 164
    .line 165
    check-cast p0, Lbcu;

    .line 166
    .line 167
    iget p1, p0, Lbcu;->f:F

    .line 168
    .line 169
    iget p2, p0, Lbcu;->e:F

    .line 170
    .line 171
    iget-object p0, p0, Lbcu;->k:Lbco;

    .line 172
    .line 173
    invoke-interface {p0, v0, v1}, Lbco;->a(D)D

    .line 174
    .line 175
    .line 176
    move-result-wide v0

    .line 177
    float-to-double v2, p2

    .line 178
    float-to-double v4, p1

    .line 179
    invoke-static/range {v0 .. v5}, Lacyo;->o(DDD)D

    .line 180
    .line 181
    .line 182
    move-result-wide p0

    .line 183
    goto :goto_0

    .line 184
    :pswitch_8
    move-wide v0, p1

    .line 185
    iget-object p0, p0, Lbcs;->a:Ljava/lang/Object;

    .line 186
    .line 187
    check-cast p0, Lbcu;

    .line 188
    .line 189
    iget p1, p0, Lbcu;->f:F

    .line 190
    .line 191
    iget p2, p0, Lbcu;->e:F

    .line 192
    .line 193
    float-to-double v2, p2

    .line 194
    float-to-double v4, p1

    .line 195
    invoke-static/range {v0 .. v5}, Lacyo;->o(DDD)D

    .line 196
    .line 197
    .line 198
    move-result-wide p1

    .line 199
    iget-object p0, p0, Lbcu;->m:Lbco;

    .line 200
    .line 201
    invoke-interface {p0, p1, p2}, Lbco;->a(D)D

    .line 202
    .line 203
    .line 204
    move-result-wide p0

    .line 205
    goto :goto_0

    .line 206
    :cond_1
    iget-wide p0, p0, Lbcv;->g:D

    .line 207
    .line 208
    sub-double p1, v0, p0

    .line 209
    .line 210
    div-double p0, p1, v2

    .line 211
    .line 212
    :goto_0
    return-wide p0

    .line 213
    :pswitch_data_0
    .packed-switch 0x0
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
