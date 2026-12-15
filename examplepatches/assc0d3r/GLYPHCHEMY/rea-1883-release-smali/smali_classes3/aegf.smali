.class public final Laegf;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Laegf;


# instance fields
.field public final b:Laehq;

.field private c:Z


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Laegf;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-direct {v0, v1}, Laegf;-><init>([B)V

    .line 5
    .line 6
    .line 7
    sput-object v0, Laegf;->a:Laegf;

    .line 8
    .line 9
    return-void
.end method

.method private constructor <init>()V
    .locals 1

    .line 18
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    new-instance v0, Laehq;

    invoke-direct {v0}, Laehq;-><init>()V

    iput-object v0, p0, Laegf;->b:Laehq;

    return-void
.end method

.method private constructor <init>([B)V
    .locals 0

    .line 1
    new-instance p1, Laehq;

    .line 2
    .line 3
    invoke-direct {p1}, Laehq;-><init>()V

    .line 4
    .line 5
    .line 6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object p1, p0, Laegf;->b:Laehq;

    .line 10
    .line 11
    invoke-virtual {p0}, Laegf;->c()V

    .line 12
    .line 13
    .line 14
    invoke-virtual {p0}, Laegf;->c()V

    .line 15
    .line 16
    .line 17
    return-void
.end method

.method public static a(Laeie;ILjava/lang/Object;)I
    .locals 5

    .line 1
    shl-int/lit8 p1, p1, 0x3

    .line 2
    .line 3
    invoke-static {p1}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 4
    .line 5
    .line 6
    move-result p1

    .line 7
    mul-int/lit8 p1, p1, 0x9

    .line 8
    .line 9
    rsub-int p1, p1, 0x160

    .line 10
    .line 11
    ushr-int/lit8 p1, p1, 0x6

    .line 12
    .line 13
    sget-object v0, Laeie;->j:Laeie;

    .line 14
    .line 15
    if-ne p0, v0, :cond_0

    .line 16
    .line 17
    shl-int/lit8 p1, p1, 0x1

    .line 18
    .line 19
    :cond_0
    sget-object v0, Laeif;->a:Laeif;

    .line 20
    .line 21
    invoke-virtual {p0}, Laeie;->ordinal()I

    .line 22
    .line 23
    .line 24
    move-result p0

    .line 25
    const/4 v0, 0x4

    .line 26
    const/16 v1, 0x8

    .line 27
    .line 28
    const/4 v2, 0x1

    .line 29
    packed-switch p0, :pswitch_data_0

    .line 30
    .line 31
    .line 32
    new-instance p0, Ljava/lang/RuntimeException;

    .line 33
    .line 34
    const-string p1, "There is no way to get here, but the compiler thinks otherwise."

    .line 35
    .line 36
    invoke-direct {p0, p1}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/String;)V

    .line 37
    .line 38
    .line 39
    throw p0

    .line 40
    :pswitch_0
    check-cast p2, Ljava/lang/Long;

    .line 41
    .line 42
    invoke-virtual {p2}, Ljava/lang/Long;->longValue()J

    .line 43
    .line 44
    .line 45
    move-result-wide v0

    .line 46
    const/16 p0, 0x3f

    .line 47
    .line 48
    shr-long v3, v0, p0

    .line 49
    .line 50
    shl-long/2addr v0, v2

    .line 51
    xor-long/2addr v0, v3

    .line 52
    invoke-static {v0, v1}, Ljava/lang/Long;->numberOfLeadingZeros(J)I

    .line 53
    .line 54
    .line 55
    move-result p0

    .line 56
    goto/16 :goto_2

    .line 57
    .line 58
    :pswitch_1
    check-cast p2, Ljava/lang/Integer;

    .line 59
    .line 60
    invoke-virtual {p2}, Ljava/lang/Integer;->intValue()I

    .line 61
    .line 62
    .line 63
    move-result p0

    .line 64
    shr-int/lit8 p2, p0, 0x1f

    .line 65
    .line 66
    shl-int/2addr p0, v2

    .line 67
    xor-int/2addr p0, p2

    .line 68
    invoke-static {p0}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 69
    .line 70
    .line 71
    move-result p0

    .line 72
    goto :goto_0

    .line 73
    :pswitch_2
    check-cast p2, Ljava/lang/Long;

    .line 74
    .line 75
    invoke-virtual {p2}, Ljava/lang/Long;->longValue()J

    .line 76
    .line 77
    .line 78
    goto/16 :goto_4

    .line 79
    .line 80
    :pswitch_3
    check-cast p2, Ljava/lang/Integer;

    .line 81
    .line 82
    invoke-virtual {p2}, Ljava/lang/Integer;->intValue()I

    .line 83
    .line 84
    .line 85
    goto/16 :goto_5

    .line 86
    .line 87
    :pswitch_4
    instance-of p0, p2, Laegn;

    .line 88
    .line 89
    if-eqz p0, :cond_1

    .line 90
    .line 91
    check-cast p2, Laegn;

    .line 92
    .line 93
    invoke-interface {p2}, Laegn;->a()I

    .line 94
    .line 95
    .line 96
    move-result p0

    .line 97
    invoke-static {p0}, Laefp;->e(I)I

    .line 98
    .line 99
    .line 100
    move-result v0

    .line 101
    goto/16 :goto_5

    .line 102
    .line 103
    :cond_1
    check-cast p2, Ljava/lang/Integer;

    .line 104
    .line 105
    invoke-virtual {p2}, Ljava/lang/Integer;->intValue()I

    .line 106
    .line 107
    .line 108
    move-result p0

    .line 109
    invoke-static {p0}, Laefp;->e(I)I

    .line 110
    .line 111
    .line 112
    move-result v0

    .line 113
    goto/16 :goto_5

    .line 114
    .line 115
    :pswitch_5
    check-cast p2, Ljava/lang/Integer;

    .line 116
    .line 117
    invoke-virtual {p2}, Ljava/lang/Integer;->intValue()I

    .line 118
    .line 119
    .line 120
    move-result p0

    .line 121
    invoke-static {p0}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 122
    .line 123
    .line 124
    move-result p0

    .line 125
    :goto_0
    mul-int/lit8 p0, p0, 0x9

    .line 126
    .line 127
    rsub-int p0, p0, 0x160

    .line 128
    .line 129
    goto/16 :goto_3

    .line 130
    .line 131
    :pswitch_6
    instance-of p0, p2, Laefu;

    .line 132
    .line 133
    if-eqz p0, :cond_2

    .line 134
    .line 135
    check-cast p2, Laefu;

    .line 136
    .line 137
    invoke-static {p2}, Laefp;->b(Laefu;)I

    .line 138
    .line 139
    .line 140
    move-result v0

    .line 141
    goto/16 :goto_5

    .line 142
    .line 143
    :cond_2
    check-cast p2, [B

    .line 144
    .line 145
    array-length p0, p2

    .line 146
    invoke-static {p0}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 147
    .line 148
    .line 149
    move-result p2

    .line 150
    goto :goto_1

    .line 151
    :pswitch_7
    instance-of p0, p2, Laegq;

    .line 152
    .line 153
    if-nez p0, :cond_3

    .line 154
    .line 155
    check-cast p2, Laehc;

    .line 156
    .line 157
    invoke-interface {p2}, Laehc;->g()I

    .line 158
    .line 159
    .line 160
    move-result p0

    .line 161
    invoke-static {p0}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 162
    .line 163
    .line 164
    move-result p2

    .line 165
    :goto_1
    mul-int/lit8 p2, p2, 0x9

    .line 166
    .line 167
    rsub-int p2, p2, 0x160

    .line 168
    .line 169
    ushr-int/lit8 p2, p2, 0x6

    .line 170
    .line 171
    add-int v0, p2, p0

    .line 172
    .line 173
    goto :goto_5

    .line 174
    :cond_3
    check-cast p2, Laegq;

    .line 175
    .line 176
    const/4 p0, 0x0

    .line 177
    throw p0

    .line 178
    :pswitch_8
    check-cast p2, Laehc;

    .line 179
    .line 180
    invoke-interface {p2}, Laehc;->g()I

    .line 181
    .line 182
    .line 183
    move-result v0

    .line 184
    goto :goto_5

    .line 185
    :pswitch_9
    instance-of p0, p2, Laefu;

    .line 186
    .line 187
    if-eqz p0, :cond_4

    .line 188
    .line 189
    check-cast p2, Laefu;

    .line 190
    .line 191
    invoke-static {p2}, Laefp;->b(Laefu;)I

    .line 192
    .line 193
    .line 194
    move-result v0

    .line 195
    goto :goto_5

    .line 196
    :cond_4
    check-cast p2, Ljava/lang/String;

    .line 197
    .line 198
    invoke-static {p2}, Laefp;->i(Ljava/lang/String;)I

    .line 199
    .line 200
    .line 201
    move-result v0

    .line 202
    goto :goto_5

    .line 203
    :pswitch_a
    check-cast p2, Ljava/lang/Boolean;

    .line 204
    .line 205
    invoke-virtual {p2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 206
    .line 207
    .line 208
    move v0, v2

    .line 209
    goto :goto_5

    .line 210
    :pswitch_b
    check-cast p2, Ljava/lang/Integer;

    .line 211
    .line 212
    invoke-virtual {p2}, Ljava/lang/Integer;->intValue()I

    .line 213
    .line 214
    .line 215
    goto :goto_5

    .line 216
    :pswitch_c
    check-cast p2, Ljava/lang/Long;

    .line 217
    .line 218
    invoke-virtual {p2}, Ljava/lang/Long;->longValue()J

    .line 219
    .line 220
    .line 221
    goto :goto_4

    .line 222
    :pswitch_d
    check-cast p2, Ljava/lang/Integer;

    .line 223
    .line 224
    invoke-virtual {p2}, Ljava/lang/Integer;->intValue()I

    .line 225
    .line 226
    .line 227
    move-result p0

    .line 228
    invoke-static {p0}, Laefp;->e(I)I

    .line 229
    .line 230
    .line 231
    move-result v0

    .line 232
    goto :goto_5

    .line 233
    :pswitch_e
    check-cast p2, Ljava/lang/Long;

    .line 234
    .line 235
    invoke-virtual {p2}, Ljava/lang/Long;->longValue()J

    .line 236
    .line 237
    .line 238
    move-result-wide v0

    .line 239
    invoke-static {v0, v1}, Ljava/lang/Long;->numberOfLeadingZeros(J)I

    .line 240
    .line 241
    .line 242
    move-result p0

    .line 243
    goto :goto_2

    .line 244
    :pswitch_f
    check-cast p2, Ljava/lang/Long;

    .line 245
    .line 246
    invoke-virtual {p2}, Ljava/lang/Long;->longValue()J

    .line 247
    .line 248
    .line 249
    move-result-wide v0

    .line 250
    invoke-static {v0, v1}, Ljava/lang/Long;->numberOfLeadingZeros(J)I

    .line 251
    .line 252
    .line 253
    move-result p0

    .line 254
    :goto_2
    mul-int/lit8 p0, p0, 0x9

    .line 255
    .line 256
    rsub-int p0, p0, 0x280

    .line 257
    .line 258
    :goto_3
    ushr-int/lit8 v0, p0, 0x6

    .line 259
    .line 260
    goto :goto_5

    .line 261
    :pswitch_10
    check-cast p2, Ljava/lang/Float;

    .line 262
    .line 263
    invoke-virtual {p2}, Ljava/lang/Float;->floatValue()F

    .line 264
    .line 265
    .line 266
    goto :goto_5

    .line 267
    :pswitch_11
    check-cast p2, Ljava/lang/Double;

    .line 268
    .line 269
    invoke-virtual {p2}, Ljava/lang/Double;->doubleValue()D

    .line 270
    .line 271
    .line 272
    :goto_4
    move v0, v1

    .line 273
    :goto_5
    add-int/2addr p1, v0

    .line 274
    return p1

    .line 275
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_11
        :pswitch_10
        :pswitch_f
        :pswitch_e
        :pswitch_d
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

.method public static e(Laefp;Laeie;ILjava/lang/Object;)V
    .locals 4

    .line 1
    shl-int/lit8 p2, p2, 0x3

    .line 2
    .line 3
    sget-object v0, Laeie;->j:Laeie;

    .line 4
    .line 5
    if-eq p1, v0, :cond_3

    .line 6
    .line 7
    iget v0, p1, Laeie;->t:I

    .line 8
    .line 9
    or-int/2addr p2, v0

    .line 10
    invoke-virtual {p0, p2}, Laefp;->F(I)V

    .line 11
    .line 12
    .line 13
    sget-object p2, Laeif;->a:Laeif;

    .line 14
    .line 15
    invoke-virtual {p1}, Laeie;->ordinal()I

    .line 16
    .line 17
    .line 18
    move-result p1

    .line 19
    const/4 p2, 0x1

    .line 20
    packed-switch p1, :pswitch_data_0

    .line 21
    .line 22
    .line 23
    return-void

    .line 24
    :pswitch_0
    check-cast p3, Ljava/lang/Long;

    .line 25
    .line 26
    invoke-virtual {p3}, Ljava/lang/Long;->longValue()J

    .line 27
    .line 28
    .line 29
    move-result-wide v0

    .line 30
    const/16 p1, 0x3f

    .line 31
    .line 32
    shr-long v2, v0, p1

    .line 33
    .line 34
    shl-long/2addr v0, p2

    .line 35
    xor-long/2addr v0, v2

    .line 36
    invoke-virtual {p0, v0, v1}, Laefp;->H(J)V

    .line 37
    .line 38
    .line 39
    return-void

    .line 40
    :pswitch_1
    check-cast p3, Ljava/lang/Integer;

    .line 41
    .line 42
    invoke-virtual {p3}, Ljava/lang/Integer;->intValue()I

    .line 43
    .line 44
    .line 45
    move-result p1

    .line 46
    shr-int/lit8 p3, p1, 0x1f

    .line 47
    .line 48
    shl-int/2addr p1, p2

    .line 49
    xor-int/2addr p1, p3

    .line 50
    invoke-virtual {p0, p1}, Laefp;->F(I)V

    .line 51
    .line 52
    .line 53
    return-void

    .line 54
    :pswitch_2
    check-cast p3, Ljava/lang/Long;

    .line 55
    .line 56
    invoke-virtual {p3}, Ljava/lang/Long;->longValue()J

    .line 57
    .line 58
    .line 59
    move-result-wide p1

    .line 60
    invoke-virtual {p0, p1, p2}, Laefp;->y(J)V

    .line 61
    .line 62
    .line 63
    return-void

    .line 64
    :pswitch_3
    check-cast p3, Ljava/lang/Integer;

    .line 65
    .line 66
    invoke-virtual {p3}, Ljava/lang/Integer;->intValue()I

    .line 67
    .line 68
    .line 69
    move-result p1

    .line 70
    invoke-virtual {p0, p1}, Laefp;->w(I)V

    .line 71
    .line 72
    .line 73
    return-void

    .line 74
    :pswitch_4
    instance-of p1, p3, Laegn;

    .line 75
    .line 76
    if-eqz p1, :cond_0

    .line 77
    .line 78
    check-cast p3, Laegn;

    .line 79
    .line 80
    invoke-interface {p3}, Laegn;->a()I

    .line 81
    .line 82
    .line 83
    move-result p1

    .line 84
    invoke-virtual {p0, p1}, Laefp;->A(I)V

    .line 85
    .line 86
    .line 87
    return-void

    .line 88
    :cond_0
    check-cast p3, Ljava/lang/Integer;

    .line 89
    .line 90
    invoke-virtual {p3}, Ljava/lang/Integer;->intValue()I

    .line 91
    .line 92
    .line 93
    move-result p1

    .line 94
    invoke-virtual {p0, p1}, Laefp;->A(I)V

    .line 95
    .line 96
    .line 97
    return-void

    .line 98
    :pswitch_5
    check-cast p3, Ljava/lang/Integer;

    .line 99
    .line 100
    invoke-virtual {p3}, Ljava/lang/Integer;->intValue()I

    .line 101
    .line 102
    .line 103
    move-result p1

    .line 104
    invoke-virtual {p0, p1}, Laefp;->F(I)V

    .line 105
    .line 106
    .line 107
    return-void

    .line 108
    :pswitch_6
    instance-of p1, p3, Laefu;

    .line 109
    .line 110
    if-eqz p1, :cond_1

    .line 111
    .line 112
    check-cast p3, Laefu;

    .line 113
    .line 114
    invoke-virtual {p0, p3}, Laefp;->u(Laefu;)V

    .line 115
    .line 116
    .line 117
    return-void

    .line 118
    :cond_1
    check-cast p3, [B

    .line 119
    .line 120
    array-length p1, p3

    .line 121
    invoke-virtual {p0, p1}, Laefp;->F(I)V

    .line 122
    .line 123
    .line 124
    const/4 p2, 0x0

    .line 125
    invoke-virtual {p0, p3, p2, p1}, Laefp;->r([BII)V

    .line 126
    .line 127
    .line 128
    goto :goto_0

    .line 129
    :pswitch_7
    check-cast p3, Laehc;

    .line 130
    .line 131
    invoke-virtual {p0, p3}, Laefp;->B(Laehc;)V

    .line 132
    .line 133
    .line 134
    goto :goto_0

    .line 135
    :pswitch_8
    check-cast p3, Laehc;

    .line 136
    .line 137
    invoke-interface {p3, p0}, Laehc;->s(Laefp;)V

    .line 138
    .line 139
    .line 140
    goto :goto_0

    .line 141
    :pswitch_9
    instance-of p1, p3, Laefu;

    .line 142
    .line 143
    if-eqz p1, :cond_2

    .line 144
    .line 145
    check-cast p3, Laefu;

    .line 146
    .line 147
    invoke-virtual {p0, p3}, Laefp;->u(Laefu;)V

    .line 148
    .line 149
    .line 150
    goto :goto_0

    .line 151
    :cond_2
    check-cast p3, Ljava/lang/String;

    .line 152
    .line 153
    invoke-virtual {p0, p3}, Laefp;->D(Ljava/lang/String;)V

    .line 154
    .line 155
    .line 156
    goto :goto_0

    .line 157
    :pswitch_a
    check-cast p3, Ljava/lang/Boolean;

    .line 158
    .line 159
    invoke-virtual {p3}, Ljava/lang/Boolean;->booleanValue()Z

    .line 160
    .line 161
    .line 162
    move-result p1

    .line 163
    invoke-virtual {p0, p1}, Laefp;->q(B)V

    .line 164
    .line 165
    .line 166
    goto :goto_0

    .line 167
    :pswitch_b
    check-cast p3, Ljava/lang/Integer;

    .line 168
    .line 169
    invoke-virtual {p3}, Ljava/lang/Integer;->intValue()I

    .line 170
    .line 171
    .line 172
    move-result p1

    .line 173
    invoke-virtual {p0, p1}, Laefp;->w(I)V

    .line 174
    .line 175
    .line 176
    goto :goto_0

    .line 177
    :pswitch_c
    check-cast p3, Ljava/lang/Long;

    .line 178
    .line 179
    invoke-virtual {p3}, Ljava/lang/Long;->longValue()J

    .line 180
    .line 181
    .line 182
    move-result-wide p1

    .line 183
    invoke-virtual {p0, p1, p2}, Laefp;->y(J)V

    .line 184
    .line 185
    .line 186
    goto :goto_0

    .line 187
    :pswitch_d
    check-cast p3, Ljava/lang/Integer;

    .line 188
    .line 189
    invoke-virtual {p3}, Ljava/lang/Integer;->intValue()I

    .line 190
    .line 191
    .line 192
    move-result p1

    .line 193
    invoke-virtual {p0, p1}, Laefp;->A(I)V

    .line 194
    .line 195
    .line 196
    goto :goto_0

    .line 197
    :pswitch_e
    check-cast p3, Ljava/lang/Long;

    .line 198
    .line 199
    invoke-virtual {p3}, Ljava/lang/Long;->longValue()J

    .line 200
    .line 201
    .line 202
    move-result-wide p1

    .line 203
    invoke-virtual {p0, p1, p2}, Laefp;->H(J)V

    .line 204
    .line 205
    .line 206
    goto :goto_0

    .line 207
    :pswitch_f
    check-cast p3, Ljava/lang/Long;

    .line 208
    .line 209
    invoke-virtual {p3}, Ljava/lang/Long;->longValue()J

    .line 210
    .line 211
    .line 212
    move-result-wide p1

    .line 213
    invoke-virtual {p0, p1, p2}, Laefp;->H(J)V

    .line 214
    .line 215
    .line 216
    goto :goto_0

    .line 217
    :pswitch_10
    check-cast p3, Ljava/lang/Float;

    .line 218
    .line 219
    invoke-virtual {p3}, Ljava/lang/Float;->floatValue()F

    .line 220
    .line 221
    .line 222
    move-result p1

    .line 223
    invoke-virtual {p0, p1}, Laefp;->o(F)V

    .line 224
    .line 225
    .line 226
    goto :goto_0

    .line 227
    :pswitch_11
    check-cast p3, Ljava/lang/Double;

    .line 228
    .line 229
    invoke-virtual {p3}, Ljava/lang/Double;->doubleValue()D

    .line 230
    .line 231
    .line 232
    move-result-wide p1

    .line 233
    invoke-virtual {p0, p1, p2}, Laefp;->m(D)V

    .line 234
    .line 235
    .line 236
    goto :goto_0

    .line 237
    :cond_3
    check-cast p3, Laehc;

    .line 238
    .line 239
    or-int/lit8 p1, p2, 0x3

    .line 240
    .line 241
    invoke-virtual {p0, p1}, Laefp;->F(I)V

    .line 242
    .line 243
    .line 244
    invoke-interface {p3, p0}, Laehc;->s(Laefp;)V

    .line 245
    .line 246
    .line 247
    or-int/lit8 p2, p2, 0x4

    .line 248
    .line 249
    invoke-virtual {p0, p2}, Laefp;->F(I)V

    .line 250
    .line 251
    .line 252
    :goto_0
    return-void

    .line 253
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_11
        :pswitch_10
        :pswitch_f
        :pswitch_e
        :pswitch_d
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


# virtual methods
.method public final b()Ljava/util/Iterator;
    .locals 1

    .line 1
    invoke-virtual {p0}, Laegf;->d()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-static {}, Ljava/util/Collections;->emptyIterator()Ljava/util/Iterator;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    goto :goto_0

    .line 12
    :cond_0
    iget-object p0, p0, Laegf;->b:Laehq;

    .line 13
    .line 14
    invoke-virtual {p0}, Laehq;->entrySet()Ljava/util/Set;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    invoke-interface {p0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    :goto_0
    return-object p0
.end method

.method public final c()V
    .locals 6

    .line 1
    iget-boolean v0, p0, Laegf;->c:Z

    .line 2
    .line 3
    if-nez v0, :cond_4

    .line 4
    .line 5
    iget-object v0, p0, Laegf;->b:Laehq;

    .line 6
    .line 7
    invoke-virtual {v0}, Laehq;->size()I

    .line 8
    .line 9
    .line 10
    move-result v1

    .line 11
    const/4 v2, 0x0

    .line 12
    move v3, v2

    .line 13
    :goto_0
    if-ge v3, v1, :cond_1

    .line 14
    .line 15
    invoke-virtual {v0, v3}, Laehq;->a(I)Ljava/util/Map$Entry;

    .line 16
    .line 17
    .line 18
    move-result-object v4

    .line 19
    check-cast v4, Laehn;

    .line 20
    .line 21
    iget-object v4, v4, Laehn;->a:Ljava/lang/Object;

    .line 22
    .line 23
    instance-of v5, v4, Laegl;

    .line 24
    .line 25
    if-eqz v5, :cond_0

    .line 26
    .line 27
    check-cast v4, Laegl;

    .line 28
    .line 29
    invoke-virtual {v4}, Laegl;->n()V

    .line 30
    .line 31
    .line 32
    :cond_0
    add-int/lit8 v3, v3, 0x1

    .line 33
    .line 34
    goto :goto_0

    .line 35
    :cond_1
    iget-boolean v1, v0, Laehq;->c:Z

    .line 36
    .line 37
    const/4 v3, 0x1

    .line 38
    if-nez v1, :cond_3

    .line 39
    .line 40
    invoke-virtual {v0}, Laehq;->c()V

    .line 41
    .line 42
    .line 43
    iget-object v1, v0, Laehq;->a:[Ljava/lang/Object;

    .line 44
    .line 45
    if-eqz v1, :cond_2

    .line 46
    .line 47
    iget v4, v0, Laehq;->b:I

    .line 48
    .line 49
    if-lez v4, :cond_2

    .line 50
    .line 51
    aget-object p0, v1, v2

    .line 52
    .line 53
    check-cast p0, Laehn;

    .line 54
    .line 55
    iget-object p0, p0, Laehn;->c:Laegk;

    .line 56
    .line 57
    const/4 p0, 0x0

    .line 58
    throw p0

    .line 59
    :cond_2
    iput-boolean v3, v0, Laehq;->c:Z

    .line 60
    .line 61
    :cond_3
    iput-boolean v3, p0, Laegf;->c:Z

    .line 62
    .line 63
    :cond_4
    return-void
.end method

.method public final synthetic clone()Ljava/lang/Object;
    .locals 2

    .line 1
    new-instance v0, Laegf;

    .line 2
    .line 3
    invoke-direct {v0}, Laegf;-><init>()V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Laegf;->b:Laehq;

    .line 7
    .line 8
    invoke-virtual {p0}, Laehq;->size()I

    .line 9
    .line 10
    .line 11
    move-result v1

    .line 12
    if-gtz v1, :cond_0

    .line 13
    .line 14
    return-object v0

    .line 15
    :cond_0
    const/4 v0, 0x0

    .line 16
    invoke-virtual {p0, v0}, Laehq;->a(I)Ljava/util/Map$Entry;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    check-cast p0, Laehn;

    .line 21
    .line 22
    iget-object v0, p0, Laehn;->c:Laegk;

    .line 23
    .line 24
    iget-object p0, p0, Laehn;->a:Ljava/lang/Object;

    .line 25
    .line 26
    const/4 p0, 0x0

    .line 27
    throw p0
.end method

.method final d()Z
    .locals 0

    .line 1
    iget-object p0, p0, Laegf;->b:Laehq;

    .line 2
    .line 3
    invoke-virtual {p0}, Laehq;->isEmpty()Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method

.method public final equals(Ljava/lang/Object;)Z
    .locals 5

    .line 1
    const/4 v0, 0x1

    .line 2
    if-eq p0, p1, :cond_6

    .line 3
    .line 4
    instance-of v1, p1, Laegf;

    .line 5
    .line 6
    const/4 v2, 0x0

    .line 7
    if-eqz v1, :cond_4

    .line 8
    .line 9
    check-cast p1, Laegf;

    .line 10
    .line 11
    iget-object p0, p0, Laegf;->b:Laehq;

    .line 12
    .line 13
    iget-object p1, p1, Laegf;->b:Laehq;

    .line 14
    .line 15
    invoke-virtual {p0}, Laehq;->size()I

    .line 16
    .line 17
    .line 18
    move-result v1

    .line 19
    invoke-virtual {p1}, Laehq;->size()I

    .line 20
    .line 21
    .line 22
    move-result v3

    .line 23
    if-ne v1, v3, :cond_4

    .line 24
    .line 25
    invoke-virtual {p0}, Laehq;->keySet()Ljava/util/Set;

    .line 26
    .line 27
    .line 28
    move-result-object v1

    .line 29
    invoke-virtual {p1}, Laehq;->keySet()Ljava/util/Set;

    .line 30
    .line 31
    .line 32
    move-result-object v3

    .line 33
    invoke-interface {v1, v3}, Ljava/util/Set;->equals(Ljava/lang/Object;)Z

    .line 34
    .line 35
    .line 36
    move-result v1

    .line 37
    if-eqz v1, :cond_4

    .line 38
    .line 39
    invoke-virtual {p0}, Laehq;->entrySet()Ljava/util/Set;

    .line 40
    .line 41
    .line 42
    move-result-object p0

    .line 43
    invoke-interface {p0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 44
    .line 45
    .line 46
    move-result-object p0

    .line 47
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 48
    .line 49
    .line 50
    move-result v1

    .line 51
    if-eqz v1, :cond_6

    .line 52
    .line 53
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 54
    .line 55
    .line 56
    move-result-object v1

    .line 57
    check-cast v1, Ljava/util/Map$Entry;

    .line 58
    .line 59
    invoke-interface {v1}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 60
    .line 61
    .line 62
    move-result-object v3

    .line 63
    invoke-interface {v1}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 64
    .line 65
    .line 66
    move-result-object v1

    .line 67
    invoke-virtual {p1, v3}, Laehq;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 68
    .line 69
    .line 70
    move-result-object v3

    .line 71
    if-ne v1, v3, :cond_0

    .line 72
    .line 73
    move v1, v0

    .line 74
    goto :goto_1

    .line 75
    :cond_0
    if-eqz v1, :cond_3

    .line 76
    .line 77
    if-eqz v3, :cond_3

    .line 78
    .line 79
    instance-of v4, v1, Laegq;

    .line 80
    .line 81
    if-eqz v4, :cond_1

    .line 82
    .line 83
    invoke-virtual {v1, v3}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 84
    .line 85
    .line 86
    move-result v1

    .line 87
    goto :goto_1

    .line 88
    :cond_1
    instance-of v4, v3, Laegq;

    .line 89
    .line 90
    if-eqz v4, :cond_2

    .line 91
    .line 92
    invoke-virtual {v3, v1}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 93
    .line 94
    .line 95
    move-result v1

    .line 96
    goto :goto_1

    .line 97
    :cond_2
    invoke-virtual {v1, v3}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 98
    .line 99
    .line 100
    move-result v1

    .line 101
    goto :goto_1

    .line 102
    :cond_3
    move v1, v2

    .line 103
    :goto_1
    if-nez v1, :cond_5

    .line 104
    .line 105
    :cond_4
    move v0, v2

    .line 106
    goto :goto_2

    .line 107
    :cond_5
    goto :goto_0

    .line 108
    :cond_6
    :goto_2
    return v0
.end method

.method public final f()V
    .locals 1

    .line 1
    iget-object p0, p0, Laegf;->b:Laehq;

    .line 2
    .line 3
    invoke-virtual {p0}, Laehq;->size()I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-gtz v0, :cond_0

    .line 8
    .line 9
    return-void

    .line 10
    :cond_0
    const/4 v0, 0x0

    .line 11
    invoke-virtual {p0, v0}, Laehq;->a(I)Ljava/util/Map$Entry;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    check-cast p0, Laehn;

    .line 16
    .line 17
    iget-object p0, p0, Laehn;->c:Laegk;

    .line 18
    .line 19
    const/4 p0, 0x0

    .line 20
    throw p0
.end method

.method public final hashCode()I
    .locals 0

    .line 1
    iget-object p0, p0, Laegf;->b:Laehq;

    .line 2
    .line 3
    invoke-virtual {p0}, Laehq;->hashCode()I

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method
