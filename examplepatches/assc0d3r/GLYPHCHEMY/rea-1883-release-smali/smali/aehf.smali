.class final Laehf;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Laehl;


# static fields
.field public static final a:[I

.field public static final b:Lsun/misc/Unsafe;


# instance fields
.field private final c:[I

.field private final d:[Ljava/lang/Object;

.field private final e:I

.field private final f:I

.field private final g:Laehc;

.field private final h:Z

.field private final i:Z

.field private final j:[I

.field private final k:I

.field private final l:I

.field private final m:Laehu;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    new-array v0, v0, [I

    .line 3
    .line 4
    sput-object v0, Laehf;->a:[I

    .line 5
    .line 6
    invoke-static {}, Laeia;->g()Lsun/misc/Unsafe;

    .line 7
    .line 8
    .line 9
    move-result-object v0

    .line 10
    sput-object v0, Laehf;->b:Lsun/misc/Unsafe;

    .line 11
    .line 12
    return-void
.end method

.method public constructor <init>([I[Ljava/lang/Object;IILaehc;[IIILaehu;Laegz;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Laehf;->c:[I

    .line 5
    .line 6
    iput-object p2, p0, Laehf;->d:[Ljava/lang/Object;

    .line 7
    .line 8
    iput p3, p0, Laehf;->e:I

    .line 9
    .line 10
    iput p4, p0, Laehf;->f:I

    .line 11
    .line 12
    instance-of p1, p5, Laegl;

    .line 13
    .line 14
    iput-boolean p1, p0, Laehf;->i:Z

    .line 15
    .line 16
    const/4 p1, 0x0

    .line 17
    if-eqz p10, :cond_0

    .line 18
    .line 19
    instance-of p2, p5, Laegj;

    .line 20
    .line 21
    if-eqz p2, :cond_0

    .line 22
    .line 23
    const/4 p1, 0x1

    .line 24
    :cond_0
    iput-boolean p1, p0, Laehf;->h:Z

    .line 25
    .line 26
    iput-object p6, p0, Laehf;->j:[I

    .line 27
    .line 28
    iput p7, p0, Laehf;->k:I

    .line 29
    .line 30
    iput p8, p0, Laehf;->l:I

    .line 31
    .line 32
    iput-object p9, p0, Laehf;->m:Laehu;

    .line 33
    .line 34
    iput-object p5, p0, Laehf;->g:Laehc;

    .line 35
    .line 36
    return-void
.end method

.method private final A(Ljava/lang/Object;ILjava/lang/Object;)V
    .locals 3

    .line 1
    sget-object v0, Laehf;->b:Lsun/misc/Unsafe;

    .line 2
    .line 3
    invoke-direct {p0, p2}, Laehf;->n(I)I

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    invoke-static {v1}, Laehf;->o(I)J

    .line 8
    .line 9
    .line 10
    move-result-wide v1

    .line 11
    invoke-virtual {v0, p1, v1, v2, p3}, Lsun/misc/Unsafe;->putObject(Ljava/lang/Object;JLjava/lang/Object;)V

    .line 12
    .line 13
    .line 14
    invoke-direct {p0, p1, p2}, Laehf;->y(Ljava/lang/Object;I)V

    .line 15
    .line 16
    .line 17
    return-void
.end method

.method private final B(Ljava/lang/Object;IILjava/lang/Object;)V
    .locals 3

    .line 1
    sget-object v0, Laehf;->b:Lsun/misc/Unsafe;

    .line 2
    .line 3
    invoke-direct {p0, p3}, Laehf;->n(I)I

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    invoke-static {v1}, Laehf;->o(I)J

    .line 8
    .line 9
    .line 10
    move-result-wide v1

    .line 11
    invoke-virtual {v0, p1, v1, v2, p4}, Lsun/misc/Unsafe;->putObject(Ljava/lang/Object;JLjava/lang/Object;)V

    .line 12
    .line 13
    .line 14
    invoke-direct {p0, p1, p2, p3}, Laehf;->z(Ljava/lang/Object;II)V

    .line 15
    .line 16
    .line 17
    return-void
.end method

.method private final C(Ljava/lang/Object;Ljava/lang/Object;I)Z
    .locals 0

    .line 1
    invoke-direct {p0, p1, p3}, Laehf;->D(Ljava/lang/Object;I)Z

    .line 2
    .line 3
    .line 4
    move-result p1

    .line 5
    invoke-direct {p0, p2, p3}, Laehf;->D(Ljava/lang/Object;I)Z

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    if-ne p1, p0, :cond_0

    .line 10
    .line 11
    const/4 p0, 0x1

    .line 12
    goto :goto_0

    .line 13
    :cond_0
    const/4 p0, 0x0

    .line 14
    :goto_0
    return p0
.end method

.method private final D(Ljava/lang/Object;I)Z
    .locals 6

    .line 1
    invoke-direct {p0, p2}, Laehf;->m(I)I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const v1, 0xfffff

    .line 6
    .line 7
    .line 8
    and-int/2addr v1, v0

    .line 9
    int-to-long v1, v1

    .line 10
    const-wide/32 v3, 0xfffff

    .line 11
    .line 12
    .line 13
    cmp-long v3, v1, v3

    .line 14
    .line 15
    const/4 v4, 0x0

    .line 16
    const/4 v5, 0x1

    .line 17
    if-nez v3, :cond_2

    .line 18
    .line 19
    invoke-direct {p0, p2}, Laehf;->n(I)I

    .line 20
    .line 21
    .line 22
    move-result p2

    .line 23
    invoke-static {p2}, Laehf;->o(I)J

    .line 24
    .line 25
    .line 26
    move-result-wide v0

    .line 27
    ushr-int/lit8 p2, p2, 0x14

    .line 28
    .line 29
    and-int/lit16 p2, p2, 0xff

    .line 30
    .line 31
    const-wide/16 v2, 0x0

    .line 32
    .line 33
    packed-switch p2, :pswitch_data_0

    .line 34
    .line 35
    .line 36
    invoke-direct {p0}, Laehf;->J()Z

    .line 37
    .line 38
    .line 39
    move-result v4

    .line 40
    return v4

    .line 41
    :pswitch_0
    invoke-static {p1, v0, v1}, Laeia;->f(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 42
    .line 43
    .line 44
    move-result-object p0

    .line 45
    if-eqz p0, :cond_3

    .line 46
    .line 47
    goto/16 :goto_0

    .line 48
    .line 49
    :pswitch_1
    invoke-static {p1, v0, v1}, Laeia;->d(Ljava/lang/Object;J)J

    .line 50
    .line 51
    .line 52
    move-result-wide p0

    .line 53
    cmp-long p0, p0, v2

    .line 54
    .line 55
    if-eqz p0, :cond_3

    .line 56
    .line 57
    goto/16 :goto_0

    .line 58
    .line 59
    :pswitch_2
    invoke-static {p1, v0, v1}, Laeia;->c(Ljava/lang/Object;J)I

    .line 60
    .line 61
    .line 62
    move-result p0

    .line 63
    if-eqz p0, :cond_3

    .line 64
    .line 65
    goto/16 :goto_0

    .line 66
    .line 67
    :pswitch_3
    invoke-static {p1, v0, v1}, Laeia;->d(Ljava/lang/Object;J)J

    .line 68
    .line 69
    .line 70
    move-result-wide p0

    .line 71
    cmp-long p0, p0, v2

    .line 72
    .line 73
    if-eqz p0, :cond_3

    .line 74
    .line 75
    goto/16 :goto_0

    .line 76
    .line 77
    :pswitch_4
    invoke-static {p1, v0, v1}, Laeia;->c(Ljava/lang/Object;J)I

    .line 78
    .line 79
    .line 80
    move-result p0

    .line 81
    if-eqz p0, :cond_3

    .line 82
    .line 83
    goto/16 :goto_0

    .line 84
    .line 85
    :pswitch_5
    invoke-static {p1, v0, v1}, Laeia;->c(Ljava/lang/Object;J)I

    .line 86
    .line 87
    .line 88
    move-result p0

    .line 89
    if-eqz p0, :cond_3

    .line 90
    .line 91
    goto/16 :goto_0

    .line 92
    .line 93
    :pswitch_6
    invoke-static {p1, v0, v1}, Laeia;->c(Ljava/lang/Object;J)I

    .line 94
    .line 95
    .line 96
    move-result p0

    .line 97
    if-eqz p0, :cond_3

    .line 98
    .line 99
    goto/16 :goto_0

    .line 100
    .line 101
    :pswitch_7
    sget-object p0, Laefu;->d:Laefu;

    .line 102
    .line 103
    invoke-static {p1, v0, v1}, Laeia;->f(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 104
    .line 105
    .line 106
    move-result-object p1

    .line 107
    invoke-virtual {p0, p1}, Laefu;->equals(Ljava/lang/Object;)Z

    .line 108
    .line 109
    .line 110
    move-result p0

    .line 111
    if-nez p0, :cond_3

    .line 112
    .line 113
    goto/16 :goto_0

    .line 114
    .line 115
    :pswitch_8
    invoke-static {p1, v0, v1}, Laeia;->f(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 116
    .line 117
    .line 118
    move-result-object p0

    .line 119
    if-eqz p0, :cond_3

    .line 120
    .line 121
    goto/16 :goto_0

    .line 122
    .line 123
    :pswitch_9
    invoke-static {p1, v0, v1}, Laeia;->f(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 124
    .line 125
    .line 126
    move-result-object p1

    .line 127
    instance-of p2, p1, Ljava/lang/String;

    .line 128
    .line 129
    if-eqz p2, :cond_0

    .line 130
    .line 131
    check-cast p1, Ljava/lang/String;

    .line 132
    .line 133
    invoke-virtual {p1}, Ljava/lang/String;->isEmpty()Z

    .line 134
    .line 135
    .line 136
    move-result p0

    .line 137
    if-nez p0, :cond_3

    .line 138
    .line 139
    goto/16 :goto_0

    .line 140
    .line 141
    :cond_0
    instance-of p2, p1, Laefu;

    .line 142
    .line 143
    if-eqz p2, :cond_1

    .line 144
    .line 145
    sget-object p0, Laefu;->d:Laefu;

    .line 146
    .line 147
    invoke-virtual {p0, p1}, Laefu;->equals(Ljava/lang/Object;)Z

    .line 148
    .line 149
    .line 150
    move-result p0

    .line 151
    if-nez p0, :cond_3

    .line 152
    .line 153
    goto :goto_0

    .line 154
    :cond_1
    invoke-direct {p0}, Laehf;->J()Z

    .line 155
    .line 156
    .line 157
    move-result v4

    .line 158
    goto :goto_1

    .line 159
    :pswitch_a
    invoke-static {p1, v0, v1}, Laeia;->q(Ljava/lang/Object;J)Z

    .line 160
    .line 161
    .line 162
    move-result v4

    .line 163
    goto :goto_1

    .line 164
    :pswitch_b
    invoke-static {p1, v0, v1}, Laeia;->c(Ljava/lang/Object;J)I

    .line 165
    .line 166
    .line 167
    move-result p0

    .line 168
    if-eqz p0, :cond_3

    .line 169
    .line 170
    goto :goto_0

    .line 171
    :pswitch_c
    invoke-static {p1, v0, v1}, Laeia;->d(Ljava/lang/Object;J)J

    .line 172
    .line 173
    .line 174
    move-result-wide p0

    .line 175
    cmp-long p0, p0, v2

    .line 176
    .line 177
    if-eqz p0, :cond_3

    .line 178
    .line 179
    goto :goto_0

    .line 180
    :pswitch_d
    invoke-static {p1, v0, v1}, Laeia;->c(Ljava/lang/Object;J)I

    .line 181
    .line 182
    .line 183
    move-result p0

    .line 184
    if-eqz p0, :cond_3

    .line 185
    .line 186
    goto :goto_0

    .line 187
    :pswitch_e
    invoke-static {p1, v0, v1}, Laeia;->d(Ljava/lang/Object;J)J

    .line 188
    .line 189
    .line 190
    move-result-wide p0

    .line 191
    cmp-long p0, p0, v2

    .line 192
    .line 193
    if-eqz p0, :cond_3

    .line 194
    .line 195
    goto :goto_0

    .line 196
    :pswitch_f
    invoke-static {p1, v0, v1}, Laeia;->d(Ljava/lang/Object;J)J

    .line 197
    .line 198
    .line 199
    move-result-wide p0

    .line 200
    cmp-long p0, p0, v2

    .line 201
    .line 202
    if-eqz p0, :cond_3

    .line 203
    .line 204
    goto :goto_0

    .line 205
    :pswitch_10
    invoke-static {p1, v0, v1}, Laeia;->b(Ljava/lang/Object;J)F

    .line 206
    .line 207
    .line 208
    move-result p0

    .line 209
    invoke-static {p0}, Ljava/lang/Float;->floatToRawIntBits(F)I

    .line 210
    .line 211
    .line 212
    move-result p0

    .line 213
    if-eqz p0, :cond_3

    .line 214
    .line 215
    goto :goto_0

    .line 216
    :pswitch_11
    invoke-static {p1, v0, v1}, Laeia;->a(Ljava/lang/Object;J)D

    .line 217
    .line 218
    .line 219
    move-result-wide p0

    .line 220
    invoke-static {p0, p1}, Ljava/lang/Double;->doubleToRawLongBits(D)J

    .line 221
    .line 222
    .line 223
    move-result-wide p0

    .line 224
    cmp-long p0, p0, v2

    .line 225
    .line 226
    if-eqz p0, :cond_3

    .line 227
    .line 228
    goto :goto_0

    .line 229
    :cond_2
    ushr-int/lit8 v0, v0, 0x14

    .line 230
    .line 231
    shl-int p0, v5, v0

    .line 232
    .line 233
    invoke-static {p1, v1, v2}, Laeia;->c(Ljava/lang/Object;J)I

    .line 234
    .line 235
    .line 236
    move-result p1

    .line 237
    and-int/2addr p1, p0

    .line 238
    if-eqz p1, :cond_3

    .line 239
    .line 240
    :goto_0
    move v4, v5

    .line 241
    :cond_3
    :goto_1
    return v4

    .line 242
    nop

    .line 243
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

.method private final E(Ljava/lang/Object;IIII)Z
    .locals 1

    .line 1
    const v0, 0xfffff

    .line 2
    .line 3
    .line 4
    if-ne p3, v0, :cond_0

    .line 5
    .line 6
    invoke-direct {p0, p1, p2}, Laehf;->D(Ljava/lang/Object;I)Z

    .line 7
    .line 8
    .line 9
    move-result p0

    .line 10
    goto :goto_0

    .line 11
    :cond_0
    and-int/2addr p4, p5

    .line 12
    if-eqz p4, :cond_1

    .line 13
    .line 14
    const/4 p0, 0x1

    .line 15
    goto :goto_0

    .line 16
    :cond_1
    const/4 p0, 0x0

    .line 17
    :goto_0
    return p0
.end method

.method private static F(Ljava/lang/Object;ILaehl;)Z
    .locals 2

    .line 1
    invoke-static {p1}, Laehf;->o(I)J

    .line 2
    .line 3
    .line 4
    move-result-wide v0

    .line 5
    invoke-static {p0, v0, v1}, Laeia;->f(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    invoke-interface {p2, p0}, Laehl;->i(Ljava/lang/Object;)Z

    .line 10
    .line 11
    .line 12
    move-result p0

    .line 13
    return p0
.end method

.method private static G(Ljava/lang/Object;)Z
    .locals 1

    .line 1
    if-nez p0, :cond_0

    .line 2
    .line 3
    const/4 p0, 0x0

    .line 4
    goto :goto_0

    .line 5
    :cond_0
    instance-of v0, p0, Laegl;

    .line 6
    .line 7
    if-eqz v0, :cond_1

    .line 8
    .line 9
    check-cast p0, Laegl;

    .line 10
    .line 11
    invoke-virtual {p0}, Laegl;->r()Z

    .line 12
    .line 13
    .line 14
    move-result p0

    .line 15
    goto :goto_0

    .line 16
    :cond_1
    const/4 p0, 0x1

    .line 17
    :goto_0
    return p0
.end method

.method private final H(Ljava/lang/Object;Ljava/lang/Object;I)Z
    .locals 2

    .line 1
    invoke-direct {p0, p3}, Laehf;->m(I)I

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    const p3, 0xfffff

    .line 6
    .line 7
    .line 8
    and-int/2addr p0, p3

    .line 9
    int-to-long v0, p0

    .line 10
    invoke-static {p1, v0, v1}, Laeia;->c(Ljava/lang/Object;J)I

    .line 11
    .line 12
    .line 13
    move-result p0

    .line 14
    invoke-static {p2, v0, v1}, Laeia;->c(Ljava/lang/Object;J)I

    .line 15
    .line 16
    .line 17
    move-result p1

    .line 18
    if-ne p0, p1, :cond_0

    .line 19
    .line 20
    const/4 p0, 0x1

    .line 21
    goto :goto_0

    .line 22
    :cond_0
    const/4 p0, 0x0

    .line 23
    :goto_0
    return p0
.end method

.method private final I(Ljava/lang/Object;II)Z
    .locals 2

    .line 1
    invoke-direct {p0, p3}, Laehf;->m(I)I

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    const p3, 0xfffff

    .line 6
    .line 7
    .line 8
    and-int/2addr p0, p3

    .line 9
    int-to-long v0, p0

    .line 10
    invoke-static {p1, v0, v1}, Laeia;->c(Ljava/lang/Object;J)I

    .line 11
    .line 12
    .line 13
    move-result p0

    .line 14
    if-ne p0, p2, :cond_0

    .line 15
    .line 16
    const/4 p0, 0x1

    .line 17
    goto :goto_0

    .line 18
    :cond_0
    const/4 p0, 0x0

    .line 19
    :goto_0
    return p0
.end method

.method private J()Z
    .locals 0

    .line 1
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/IllegalArgumentException;-><init>()V

    .line 4
    .line 5
    .line 6
    throw p0
.end method

.method private final K(I)Laefh;
    .locals 0

    .line 1
    div-int/lit8 p1, p1, 0x3

    .line 2
    .line 3
    shl-int/lit8 p1, p1, 0x1

    .line 4
    .line 5
    iget-object p0, p0, Laehf;->d:[Ljava/lang/Object;

    .line 6
    .line 7
    add-int/lit8 p1, p1, 0x1

    .line 8
    .line 9
    aget-object p0, p0, p1

    .line 10
    .line 11
    check-cast p0, Laefh;

    .line 12
    .line 13
    return-object p0
.end method

.method private final L(Ljava/lang/Object;ILjava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    .locals 5

    .line 1
    invoke-direct {p0, p2}, Laehf;->k(I)I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    invoke-direct {p0, p2}, Laehf;->n(I)I

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    const v2, 0xfffff

    .line 10
    .line 11
    .line 12
    and-int/2addr v1, v2

    .line 13
    sget-object v2, Laeia;->a:Laehz;

    .line 14
    .line 15
    int-to-long v3, v1

    .line 16
    invoke-virtual {v2, p1, v3, v4}, Laehz;->i(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 17
    .line 18
    .line 19
    move-result-object p1

    .line 20
    if-eqz p1, :cond_2

    .line 21
    .line 22
    invoke-direct {p0, p2}, Laehf;->K(I)Laefh;

    .line 23
    .line 24
    .line 25
    move-result-object v1

    .line 26
    if-eqz v1, :cond_2

    .line 27
    .line 28
    check-cast p1, Laegy;

    .line 29
    .line 30
    invoke-direct {p0, p2}, Laehf;->q(I)Ljava/lang/Object;

    .line 31
    .line 32
    .line 33
    move-result-object p0

    .line 34
    check-cast p0, Lzww;

    .line 35
    .line 36
    iget-object p0, p0, Lzww;->a:Ljava/lang/Object;

    .line 37
    .line 38
    invoke-interface {p1}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 39
    .line 40
    .line 41
    move-result-object p1

    .line 42
    invoke-interface {p1}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 43
    .line 44
    .line 45
    move-result-object p1

    .line 46
    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 47
    .line 48
    .line 49
    move-result p2

    .line 50
    if-eqz p2, :cond_2

    .line 51
    .line 52
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 53
    .line 54
    .line 55
    move-result-object p2

    .line 56
    check-cast p2, Ljava/util/Map$Entry;

    .line 57
    .line 58
    invoke-interface {p2}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 59
    .line 60
    .line 61
    move-result-object v1

    .line 62
    check-cast v1, Ljava/lang/Integer;

    .line 63
    .line 64
    invoke-virtual {v1}, Ljava/lang/Integer;->intValue()I

    .line 65
    .line 66
    .line 67
    move-result v1

    .line 68
    invoke-static {v1}, Laefh;->a(I)Z

    .line 69
    .line 70
    .line 71
    move-result v1

    .line 72
    if-nez v1, :cond_1

    .line 73
    .line 74
    if-nez p3, :cond_0

    .line 75
    .line 76
    invoke-static {p4}, Laehu;->e(Ljava/lang/Object;)Laehv;

    .line 77
    .line 78
    .line 79
    move-result-object p3

    .line 80
    :cond_0
    invoke-interface {p2}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 81
    .line 82
    .line 83
    move-result-object v1

    .line 84
    invoke-interface {p2}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 85
    .line 86
    .line 87
    move-result-object v2

    .line 88
    move-object v3, p0

    .line 89
    check-cast v3, Laegx;

    .line 90
    .line 91
    invoke-static {v3, v1, v2}, Lzww;->e(Laegx;Ljava/lang/Object;Ljava/lang/Object;)I

    .line 92
    .line 93
    .line 94
    move-result v1

    .line 95
    sget-object v2, Laefu;->d:Laefu;

    .line 96
    .line 97
    new-array v2, v1, [B

    .line 98
    .line 99
    new-instance v3, Laefp;

    .line 100
    .line 101
    invoke-direct {v3, v2, v1}, Laefp;-><init>([BI)V

    .line 102
    .line 103
    .line 104
    :try_start_0
    invoke-interface {p2}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 105
    .line 106
    .line 107
    move-result-object v1

    .line 108
    invoke-interface {p2}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 109
    .line 110
    .line 111
    move-result-object p2

    .line 112
    move-object v4, p0

    .line 113
    check-cast v4, Laegx;

    .line 114
    .line 115
    invoke-static {v3, v4, v1, p2}, Lzww;->f(Laefp;Laegx;Ljava/lang/Object;Ljava/lang/Object;)V
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0

    .line 116
    .line 117
    .line 118
    invoke-static {v2, v3}, Laaac;->b([BLaefp;)Laefu;

    .line 119
    .line 120
    .line 121
    move-result-object p2

    .line 122
    shl-int/lit8 v1, v0, 0x3

    .line 123
    .line 124
    move-object v2, p3

    .line 125
    check-cast v2, Laehv;

    .line 126
    .line 127
    or-int/lit8 v1, v1, 0x2

    .line 128
    .line 129
    invoke-virtual {v2, v1, p2}, Laehv;->e(ILjava/lang/Object;)V

    .line 130
    .line 131
    .line 132
    invoke-interface {p1}, Ljava/util/Iterator;->remove()V

    .line 133
    .line 134
    .line 135
    goto :goto_1

    .line 136
    :catch_0
    move-exception p0

    .line 137
    new-instance p1, Ljava/lang/RuntimeException;

    .line 138
    .line 139
    invoke-direct {p1, p0}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/Throwable;)V

    .line 140
    .line 141
    .line 142
    throw p1

    .line 143
    :cond_1
    :goto_1
    goto :goto_0

    .line 144
    :cond_2
    return-object p3
.end method

.method private static final M(ILjava/lang/Object;Laaqk;)V
    .locals 1

    .line 1
    instance-of v0, p1, Ljava/lang/String;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    check-cast p1, Ljava/lang/String;

    .line 6
    .line 7
    iget-object p2, p2, Laaqk;->a:Ljava/lang/Object;

    .line 8
    .line 9
    check-cast p2, Laefp;

    .line 10
    .line 11
    invoke-virtual {p2, p0, p1}, Laefp;->C(ILjava/lang/String;)V

    .line 12
    .line 13
    .line 14
    goto :goto_0

    .line 15
    :cond_0
    check-cast p1, Laefu;

    .line 16
    .line 17
    invoke-virtual {p2, p0, p1}, Laaqk;->c(ILaefu;)V

    .line 18
    .line 19
    .line 20
    :goto_0
    return-void
.end method

.method public static d(Ljava/lang/Class;Ljava/lang/String;)Ljava/lang/reflect/Field;
    .locals 6

    .line 1
    :try_start_0
    invoke-virtual {p0, p1}, Ljava/lang/Class;->getDeclaredField(Ljava/lang/String;)Ljava/lang/reflect/Field;

    .line 2
    .line 3
    .line 4
    move-result-object p0
    :try_end_0
    .catch Ljava/lang/NoSuchFieldException; {:try_start_0 .. :try_end_0} :catch_0

    .line 5
    goto :goto_1

    .line 6
    :catch_0
    move-exception v0

    .line 7
    invoke-virtual {p0}, Ljava/lang/Class;->getDeclaredFields()[Ljava/lang/reflect/Field;

    .line 8
    .line 9
    .line 10
    move-result-object v1

    .line 11
    array-length v2, v1

    .line 12
    const/4 v3, 0x0

    .line 13
    :goto_0
    if-ge v3, v2, :cond_1

    .line 14
    .line 15
    aget-object v4, v1, v3

    .line 16
    .line 17
    invoke-virtual {v4}, Ljava/lang/reflect/Field;->getName()Ljava/lang/String;

    .line 18
    .line 19
    .line 20
    move-result-object v5

    .line 21
    invoke-virtual {p1, v5}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 22
    .line 23
    .line 24
    move-result v5

    .line 25
    if-eqz v5, :cond_0

    .line 26
    .line 27
    move-object p0, v4

    .line 28
    :goto_1
    return-object p0

    .line 29
    :cond_0
    add-int/lit8 v3, v3, 0x1

    .line 30
    .line 31
    goto :goto_0

    .line 32
    :cond_1
    new-instance v2, Ljava/lang/RuntimeException;

    .line 33
    .line 34
    new-instance v3, Ljava/lang/StringBuilder;

    .line 35
    .line 36
    const-string v4, "Field "

    .line 37
    .line 38
    invoke-direct {v3, v4}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 39
    .line 40
    .line 41
    invoke-virtual {v3, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 42
    .line 43
    .line 44
    const-string p1, " for "

    .line 45
    .line 46
    invoke-virtual {v3, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 47
    .line 48
    .line 49
    invoke-virtual {p0}, Ljava/lang/Class;->getName()Ljava/lang/String;

    .line 50
    .line 51
    .line 52
    move-result-object p0

    .line 53
    invoke-virtual {v3, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 54
    .line 55
    .line 56
    const-string p0, " not found. Known fields are "

    .line 57
    .line 58
    invoke-virtual {v3, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 59
    .line 60
    .line 61
    invoke-static {v1}, Ljava/util/Arrays;->toString([Ljava/lang/Object;)Ljava/lang/String;

    .line 62
    .line 63
    .line 64
    move-result-object p0

    .line 65
    invoke-virtual {v3, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 66
    .line 67
    .line 68
    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 69
    .line 70
    .line 71
    move-result-object p0

    .line 72
    invoke-direct {v2, p0, v0}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 73
    .line 74
    .line 75
    throw v2
.end method

.method private final k(I)I
    .locals 0

    .line 1
    iget-object p0, p0, Laehf;->c:[I

    .line 2
    .line 3
    aget p0, p0, p1

    .line 4
    .line 5
    return p0
.end method

.method private static l(Ljava/lang/Object;J)I
    .locals 0

    .line 1
    invoke-static {p0, p1, p2}, Laeia;->f(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    check-cast p0, Ljava/lang/Integer;

    .line 6
    .line 7
    invoke-virtual {p0}, Ljava/lang/Integer;->intValue()I

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    return p0
.end method

.method private final m(I)I
    .locals 0

    .line 1
    iget-object p0, p0, Laehf;->c:[I

    .line 2
    .line 3
    add-int/lit8 p1, p1, 0x2

    .line 4
    .line 5
    aget p0, p0, p1

    .line 6
    .line 7
    return p0
.end method

.method private final n(I)I
    .locals 0

    .line 1
    iget-object p0, p0, Laehf;->c:[I

    .line 2
    .line 3
    add-int/lit8 p1, p1, 0x1

    .line 4
    .line 5
    aget p0, p0, p1

    .line 6
    .line 7
    return p0
.end method

.method private static o(I)J
    .locals 2

    .line 1
    const v0, 0xfffff

    .line 2
    .line 3
    .line 4
    and-int/2addr p0, v0

    .line 5
    int-to-long v0, p0

    .line 6
    return-wide v0
.end method

.method private static p(Ljava/lang/Object;J)J
    .locals 0

    .line 1
    invoke-static {p0, p1, p2}, Laeia;->f(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    check-cast p0, Ljava/lang/Long;

    .line 6
    .line 7
    invoke-virtual {p0}, Ljava/lang/Long;->longValue()J

    .line 8
    .line 9
    .line 10
    move-result-wide p0

    .line 11
    return-wide p0
.end method

.method private final q(I)Ljava/lang/Object;
    .locals 0

    .line 1
    div-int/lit8 p1, p1, 0x3

    .line 2
    .line 3
    iget-object p0, p0, Laehf;->d:[Ljava/lang/Object;

    .line 4
    .line 5
    shl-int/lit8 p1, p1, 0x1

    .line 6
    .line 7
    aget-object p0, p0, p1

    .line 8
    .line 9
    return-object p0
.end method

.method private final r(Ljava/lang/Object;I)Ljava/lang/Object;
    .locals 3

    .line 1
    invoke-direct {p0, p2}, Laehf;->t(I)Laehl;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-direct {p0, p2}, Laehf;->n(I)I

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    invoke-static {v1}, Laehf;->o(I)J

    .line 10
    .line 11
    .line 12
    move-result-wide v1

    .line 13
    invoke-direct {p0, p1, p2}, Laehf;->D(Ljava/lang/Object;I)Z

    .line 14
    .line 15
    .line 16
    move-result p0

    .line 17
    if-nez p0, :cond_0

    .line 18
    .line 19
    invoke-interface {v0}, Laehl;->c()Ljava/lang/Object;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    goto :goto_0

    .line 24
    :cond_0
    sget-object p0, Laehf;->b:Lsun/misc/Unsafe;

    .line 25
    .line 26
    invoke-virtual {p0, p1, v1, v2}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    invoke-static {p0}, Laehf;->G(Ljava/lang/Object;)Z

    .line 31
    .line 32
    .line 33
    move-result p1

    .line 34
    if-nez p1, :cond_2

    .line 35
    .line 36
    invoke-interface {v0}, Laehl;->c()Ljava/lang/Object;

    .line 37
    .line 38
    .line 39
    move-result-object p1

    .line 40
    if-eqz p0, :cond_1

    .line 41
    .line 42
    invoke-interface {v0, p1, p0}, Laehl;->f(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 43
    .line 44
    .line 45
    :cond_1
    move-object p0, p1

    .line 46
    :cond_2
    :goto_0
    return-object p0
.end method

.method private final s(Ljava/lang/Object;II)Ljava/lang/Object;
    .locals 3

    .line 1
    invoke-direct {p0, p3}, Laehf;->t(I)Laehl;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-direct {p0, p1, p2, p3}, Laehf;->I(Ljava/lang/Object;II)Z

    .line 6
    .line 7
    .line 8
    move-result p2

    .line 9
    if-nez p2, :cond_0

    .line 10
    .line 11
    invoke-interface {v0}, Laehl;->c()Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    goto :goto_0

    .line 16
    :cond_0
    sget-object p2, Laehf;->b:Lsun/misc/Unsafe;

    .line 17
    .line 18
    invoke-direct {p0, p3}, Laehf;->n(I)I

    .line 19
    .line 20
    .line 21
    move-result p0

    .line 22
    invoke-static {p0}, Laehf;->o(I)J

    .line 23
    .line 24
    .line 25
    move-result-wide v1

    .line 26
    invoke-virtual {p2, p1, v1, v2}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    invoke-static {p0}, Laehf;->G(Ljava/lang/Object;)Z

    .line 31
    .line 32
    .line 33
    move-result p1

    .line 34
    if-nez p1, :cond_2

    .line 35
    .line 36
    invoke-interface {v0}, Laehl;->c()Ljava/lang/Object;

    .line 37
    .line 38
    .line 39
    move-result-object p1

    .line 40
    if-eqz p0, :cond_1

    .line 41
    .line 42
    invoke-interface {v0, p1, p0}, Laehl;->f(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 43
    .line 44
    .line 45
    :cond_1
    move-object p0, p1

    .line 46
    :cond_2
    :goto_0
    return-object p0
.end method

.method private final t(I)Laehl;
    .locals 2

    .line 1
    iget-object p0, p0, Laehf;->d:[Ljava/lang/Object;

    .line 2
    .line 3
    div-int/lit8 p1, p1, 0x3

    .line 4
    .line 5
    shl-int/lit8 p1, p1, 0x1

    .line 6
    .line 7
    aget-object v0, p0, p1

    .line 8
    .line 9
    check-cast v0, Laehl;

    .line 10
    .line 11
    if-nez v0, :cond_0

    .line 12
    .line 13
    add-int/lit8 v0, p1, 0x1

    .line 14
    .line 15
    sget-object v1, Laehi;->a:Laehi;

    .line 16
    .line 17
    aget-object v0, p0, v0

    .line 18
    .line 19
    check-cast v0, Ljava/lang/Class;

    .line 20
    .line 21
    invoke-virtual {v1, v0}, Laehi;->a(Ljava/lang/Class;)Laehl;

    .line 22
    .line 23
    .line 24
    move-result-object v0

    .line 25
    aput-object v0, p0, p1

    .line 26
    .line 27
    :cond_0
    return-object v0
.end method

.method private static u(Ljava/lang/Object;)V
    .locals 2

    .line 1
    invoke-static {p0}, Laehf;->G(Ljava/lang/Object;)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    return-void

    .line 8
    :cond_0
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 9
    .line 10
    invoke-static {p0}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 11
    .line 12
    .line 13
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    const-string v1, "Mutating immutable message: "

    .line 18
    .line 19
    invoke-virtual {v1, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    invoke-direct {v0, p0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 24
    .line 25
    .line 26
    throw v0
.end method

.method private final v(Ljava/lang/Object;Ljava/lang/Object;I)V
    .locals 5

    .line 1
    invoke-direct {p0, p2, p3}, Laehf;->D(Ljava/lang/Object;I)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_3

    .line 6
    .line 7
    invoke-direct {p0, p3}, Laehf;->n(I)I

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    invoke-static {v0}, Laehf;->o(I)J

    .line 12
    .line 13
    .line 14
    move-result-wide v0

    .line 15
    sget-object v2, Laehf;->b:Lsun/misc/Unsafe;

    .line 16
    .line 17
    invoke-virtual {v2, p2, v0, v1}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    move-result-object v3

    .line 21
    if-eqz v3, :cond_4

    .line 22
    .line 23
    invoke-direct {p0, p3}, Laehf;->t(I)Laehl;

    .line 24
    .line 25
    .line 26
    move-result-object p2

    .line 27
    invoke-direct {p0, p1, p3}, Laehf;->D(Ljava/lang/Object;I)Z

    .line 28
    .line 29
    .line 30
    move-result v4

    .line 31
    if-nez v4, :cond_1

    .line 32
    .line 33
    invoke-static {v3}, Laehf;->G(Ljava/lang/Object;)Z

    .line 34
    .line 35
    .line 36
    move-result v4

    .line 37
    if-nez v4, :cond_0

    .line 38
    .line 39
    invoke-virtual {v2, p1, v0, v1, v3}, Lsun/misc/Unsafe;->putObject(Ljava/lang/Object;JLjava/lang/Object;)V

    .line 40
    .line 41
    .line 42
    goto :goto_0

    .line 43
    :cond_0
    invoke-interface {p2}, Laehl;->c()Ljava/lang/Object;

    .line 44
    .line 45
    .line 46
    move-result-object v4

    .line 47
    invoke-interface {p2, v4, v3}, Laehl;->f(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 48
    .line 49
    .line 50
    invoke-virtual {v2, p1, v0, v1, v4}, Lsun/misc/Unsafe;->putObject(Ljava/lang/Object;JLjava/lang/Object;)V

    .line 51
    .line 52
    .line 53
    :goto_0
    invoke-direct {p0, p1, p3}, Laehf;->y(Ljava/lang/Object;I)V

    .line 54
    .line 55
    .line 56
    goto :goto_1

    .line 57
    :cond_1
    invoke-virtual {v2, p1, v0, v1}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 58
    .line 59
    .line 60
    move-result-object p0

    .line 61
    invoke-static {p0}, Laehf;->G(Ljava/lang/Object;)Z

    .line 62
    .line 63
    .line 64
    move-result p3

    .line 65
    if-nez p3, :cond_2

    .line 66
    .line 67
    invoke-interface {p2}, Laehl;->c()Ljava/lang/Object;

    .line 68
    .line 69
    .line 70
    move-result-object p3

    .line 71
    invoke-interface {p2, p3, p0}, Laehl;->f(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 72
    .line 73
    .line 74
    invoke-virtual {v2, p1, v0, v1, p3}, Lsun/misc/Unsafe;->putObject(Ljava/lang/Object;JLjava/lang/Object;)V

    .line 75
    .line 76
    .line 77
    move-object p0, p3

    .line 78
    :cond_2
    invoke-interface {p2, p0, v3}, Laehl;->f(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 79
    .line 80
    .line 81
    :cond_3
    :goto_1
    return-void

    .line 82
    :cond_4
    new-instance p1, Ljava/lang/IllegalStateException;

    .line 83
    .line 84
    new-instance v0, Ljava/lang/StringBuilder;

    .line 85
    .line 86
    const-string v1, "Source subfield "

    .line 87
    .line 88
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 89
    .line 90
    .line 91
    invoke-direct {p0, p3}, Laehf;->k(I)I

    .line 92
    .line 93
    .line 94
    move-result p0

    .line 95
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 96
    .line 97
    .line 98
    const-string p0, " is present but null: "

    .line 99
    .line 100
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 101
    .line 102
    .line 103
    invoke-virtual {v0, p2}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 104
    .line 105
    .line 106
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 107
    .line 108
    .line 109
    move-result-object p0

    .line 110
    invoke-direct {p1, p0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 111
    .line 112
    .line 113
    throw p1
.end method

.method private final w(Ljava/lang/Object;Ljava/lang/Object;I)V
    .locals 6

    .line 1
    invoke-direct {p0, p3}, Laehf;->k(I)I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    invoke-direct {p0, p2, v0, p3}, Laehf;->I(Ljava/lang/Object;II)Z

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    if-eqz v1, :cond_3

    .line 10
    .line 11
    invoke-direct {p0, p3}, Laehf;->n(I)I

    .line 12
    .line 13
    .line 14
    move-result v1

    .line 15
    invoke-static {v1}, Laehf;->o(I)J

    .line 16
    .line 17
    .line 18
    move-result-wide v1

    .line 19
    sget-object v3, Laehf;->b:Lsun/misc/Unsafe;

    .line 20
    .line 21
    invoke-virtual {v3, p2, v1, v2}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 22
    .line 23
    .line 24
    move-result-object v4

    .line 25
    if-eqz v4, :cond_4

    .line 26
    .line 27
    invoke-direct {p0, p3}, Laehf;->t(I)Laehl;

    .line 28
    .line 29
    .line 30
    move-result-object p2

    .line 31
    invoke-direct {p0, p1, v0, p3}, Laehf;->I(Ljava/lang/Object;II)Z

    .line 32
    .line 33
    .line 34
    move-result v5

    .line 35
    if-nez v5, :cond_1

    .line 36
    .line 37
    invoke-static {v4}, Laehf;->G(Ljava/lang/Object;)Z

    .line 38
    .line 39
    .line 40
    move-result v5

    .line 41
    if-nez v5, :cond_0

    .line 42
    .line 43
    invoke-virtual {v3, p1, v1, v2, v4}, Lsun/misc/Unsafe;->putObject(Ljava/lang/Object;JLjava/lang/Object;)V

    .line 44
    .line 45
    .line 46
    goto :goto_0

    .line 47
    :cond_0
    invoke-interface {p2}, Laehl;->c()Ljava/lang/Object;

    .line 48
    .line 49
    .line 50
    move-result-object v5

    .line 51
    invoke-interface {p2, v5, v4}, Laehl;->f(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 52
    .line 53
    .line 54
    invoke-virtual {v3, p1, v1, v2, v5}, Lsun/misc/Unsafe;->putObject(Ljava/lang/Object;JLjava/lang/Object;)V

    .line 55
    .line 56
    .line 57
    :goto_0
    invoke-direct {p0, p1, v0, p3}, Laehf;->z(Ljava/lang/Object;II)V

    .line 58
    .line 59
    .line 60
    goto :goto_1

    .line 61
    :cond_1
    invoke-virtual {v3, p1, v1, v2}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 62
    .line 63
    .line 64
    move-result-object p0

    .line 65
    invoke-static {p0}, Laehf;->G(Ljava/lang/Object;)Z

    .line 66
    .line 67
    .line 68
    move-result p3

    .line 69
    if-nez p3, :cond_2

    .line 70
    .line 71
    invoke-interface {p2}, Laehl;->c()Ljava/lang/Object;

    .line 72
    .line 73
    .line 74
    move-result-object p3

    .line 75
    invoke-interface {p2, p3, p0}, Laehl;->f(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 76
    .line 77
    .line 78
    invoke-virtual {v3, p1, v1, v2, p3}, Lsun/misc/Unsafe;->putObject(Ljava/lang/Object;JLjava/lang/Object;)V

    .line 79
    .line 80
    .line 81
    move-object p0, p3

    .line 82
    :cond_2
    invoke-interface {p2, p0, v4}, Laehl;->f(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 83
    .line 84
    .line 85
    :cond_3
    :goto_1
    return-void

    .line 86
    :cond_4
    new-instance p1, Ljava/lang/IllegalStateException;

    .line 87
    .line 88
    new-instance v0, Ljava/lang/StringBuilder;

    .line 89
    .line 90
    const-string v1, "Source subfield "

    .line 91
    .line 92
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 93
    .line 94
    .line 95
    invoke-direct {p0, p3}, Laehf;->k(I)I

    .line 96
    .line 97
    .line 98
    move-result p0

    .line 99
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 100
    .line 101
    .line 102
    const-string p0, " is present but null: "

    .line 103
    .line 104
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 105
    .line 106
    .line 107
    invoke-virtual {v0, p2}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 108
    .line 109
    .line 110
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 111
    .line 112
    .line 113
    move-result-object p0

    .line 114
    invoke-direct {p1, p0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 115
    .line 116
    .line 117
    throw p1
.end method

.method private final x(Ljava/lang/Object;ILaefy;)V
    .locals 3

    .line 1
    const/high16 v0, 0x20000000

    .line 2
    .line 3
    and-int/2addr v0, p2

    .line 4
    const v1, 0xfffff

    .line 5
    .line 6
    .line 7
    and-int/2addr p2, v1

    .line 8
    int-to-long v1, p2

    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    invoke-virtual {p3}, Laefy;->r()Ljava/lang/String;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    sget-object p2, Laeia;->a:Laehz;

    .line 16
    .line 17
    invoke-virtual {p2, p1, v1, v2, p0}, Laehz;->l(Ljava/lang/Object;JLjava/lang/Object;)V

    .line 18
    .line 19
    .line 20
    goto :goto_0

    .line 21
    :cond_0
    iget-boolean p0, p0, Laehf;->i:Z

    .line 22
    .line 23
    if-eqz p0, :cond_1

    .line 24
    .line 25
    invoke-virtual {p3}, Laefy;->q()Ljava/lang/String;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    sget-object p2, Laeia;->a:Laehz;

    .line 30
    .line 31
    invoke-virtual {p2, p1, v1, v2, p0}, Laehz;->l(Ljava/lang/Object;JLjava/lang/Object;)V

    .line 32
    .line 33
    .line 34
    goto :goto_0

    .line 35
    :cond_1
    invoke-virtual {p3}, Laefy;->s()Laefu;

    .line 36
    .line 37
    .line 38
    move-result-object p0

    .line 39
    sget-object p2, Laeia;->a:Laehz;

    .line 40
    .line 41
    invoke-virtual {p2, p1, v1, v2, p0}, Laehz;->l(Ljava/lang/Object;JLjava/lang/Object;)V

    .line 42
    .line 43
    .line 44
    :goto_0
    return-void
.end method

.method private final y(Ljava/lang/Object;I)V
    .locals 4

    .line 1
    invoke-direct {p0, p2}, Laehf;->m(I)I

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    const p2, 0xfffff

    .line 6
    .line 7
    .line 8
    and-int/2addr p2, p0

    .line 9
    int-to-long v0, p2

    .line 10
    const-wide/32 v2, 0xfffff

    .line 11
    .line 12
    .line 13
    cmp-long p2, v0, v2

    .line 14
    .line 15
    if-eqz p2, :cond_0

    .line 16
    .line 17
    ushr-int/lit8 p0, p0, 0x14

    .line 18
    .line 19
    sget-object p2, Laeia;->a:Laehz;

    .line 20
    .line 21
    invoke-virtual {p2, p1, v0, v1}, Laehz;->g(Ljava/lang/Object;J)I

    .line 22
    .line 23
    .line 24
    move-result v2

    .line 25
    const/4 v3, 0x1

    .line 26
    shl-int/2addr v3, p0

    .line 27
    or-int/2addr v2, v3

    .line 28
    invoke-virtual {p2, p1, v0, v1, v2}, Laehz;->j(Ljava/lang/Object;JI)V

    .line 29
    .line 30
    .line 31
    :cond_0
    return-void
.end method

.method private final z(Ljava/lang/Object;II)V
    .locals 2

    .line 1
    invoke-direct {p0, p3}, Laehf;->m(I)I

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    const p3, 0xfffff

    .line 6
    .line 7
    .line 8
    and-int/2addr p0, p3

    .line 9
    sget-object p3, Laeia;->a:Laehz;

    .line 10
    .line 11
    int-to-long v0, p0

    .line 12
    invoke-virtual {p3, p1, v0, v1, p2}, Laehz;->j(Ljava/lang/Object;JI)V

    .line 13
    .line 14
    .line 15
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)I
    .locals 16

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    sget-object v6, Laehf;->b:Lsun/misc/Unsafe;

    .line 6
    .line 7
    const/4 v7, 0x0

    .line 8
    const v8, 0xfffff

    .line 9
    .line 10
    .line 11
    move v2, v7

    .line 12
    move v4, v2

    .line 13
    move v9, v4

    .line 14
    move v3, v8

    .line 15
    :goto_0
    iget-object v5, v0, Laehf;->c:[I

    .line 16
    .line 17
    array-length v10, v5

    .line 18
    if-ge v2, v10, :cond_18

    .line 19
    .line 20
    invoke-direct {v0, v2}, Laehf;->n(I)I

    .line 21
    .line 22
    .line 23
    move-result v10

    .line 24
    ushr-int/lit8 v11, v10, 0x14

    .line 25
    .line 26
    invoke-direct {v0, v2}, Laehf;->k(I)I

    .line 27
    .line 28
    .line 29
    move-result v12

    .line 30
    add-int/lit8 v13, v2, 0x2

    .line 31
    .line 32
    aget v5, v5, v13

    .line 33
    .line 34
    and-int v13, v5, v8

    .line 35
    .line 36
    and-int/lit16 v11, v11, 0xff

    .line 37
    .line 38
    const/16 v14, 0x11

    .line 39
    .line 40
    const/4 v15, 0x1

    .line 41
    if-gt v11, v14, :cond_2

    .line 42
    .line 43
    if-eq v13, v3, :cond_1

    .line 44
    .line 45
    if-ne v13, v8, :cond_0

    .line 46
    .line 47
    move v3, v7

    .line 48
    goto :goto_1

    .line 49
    :cond_0
    int-to-long v3, v13

    .line 50
    invoke-virtual {v6, v1, v3, v4}, Lsun/misc/Unsafe;->getInt(Ljava/lang/Object;J)I

    .line 51
    .line 52
    .line 53
    move-result v3

    .line 54
    :goto_1
    move v4, v3

    .line 55
    move v3, v13

    .line 56
    :cond_1
    ushr-int/lit8 v5, v5, 0x14

    .line 57
    .line 58
    shl-int v5, v15, v5

    .line 59
    .line 60
    goto :goto_2

    .line 61
    :cond_2
    move v5, v7

    .line 62
    :goto_2
    invoke-static {v10}, Laehf;->o(I)J

    .line 63
    .line 64
    .line 65
    move-result-wide v13

    .line 66
    sget-object v10, Laegg;->J:Laegg;

    .line 67
    .line 68
    iget v10, v10, Laegg;->Z:I

    .line 69
    .line 70
    if-lt v11, v10, :cond_3

    .line 71
    .line 72
    sget-object v10, Laegg;->W:Laegg;

    .line 73
    .line 74
    iget v10, v10, Laegg;->Z:I

    .line 75
    .line 76
    :cond_3
    packed-switch v11, :pswitch_data_0

    .line 77
    .line 78
    .line 79
    goto/16 :goto_19

    .line 80
    .line 81
    :pswitch_0
    invoke-direct {v0, v1, v12, v2}, Laehf;->I(Ljava/lang/Object;II)Z

    .line 82
    .line 83
    .line 84
    move-result v5

    .line 85
    if-eqz v5, :cond_17

    .line 86
    .line 87
    invoke-virtual {v6, v1, v13, v14}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 88
    .line 89
    .line 90
    move-result-object v5

    .line 91
    check-cast v5, Laehc;

    .line 92
    .line 93
    invoke-direct {v0, v2}, Laehf;->t(I)Laehl;

    .line 94
    .line 95
    .line 96
    move-result-object v10

    .line 97
    invoke-static {v12, v5, v10}, Laehm;->a(ILaehc;Laehl;)I

    .line 98
    .line 99
    .line 100
    move-result v5

    .line 101
    goto/16 :goto_15

    .line 102
    .line 103
    :pswitch_1
    invoke-direct {v0, v1, v12, v2}, Laehf;->I(Ljava/lang/Object;II)Z

    .line 104
    .line 105
    .line 106
    move-result v5

    .line 107
    if-eqz v5, :cond_17

    .line 108
    .line 109
    invoke-static {v1, v13, v14}, Laehf;->p(Ljava/lang/Object;J)J

    .line 110
    .line 111
    .line 112
    move-result-wide v10

    .line 113
    invoke-static {v12, v10, v11}, Laefp;->g(IJ)I

    .line 114
    .line 115
    .line 116
    move-result v5

    .line 117
    goto/16 :goto_15

    .line 118
    .line 119
    :pswitch_2
    invoke-direct {v0, v1, v12, v2}, Laehf;->I(Ljava/lang/Object;II)Z

    .line 120
    .line 121
    .line 122
    move-result v5

    .line 123
    if-eqz v5, :cond_17

    .line 124
    .line 125
    invoke-static {v1, v13, v14}, Laehf;->l(Ljava/lang/Object;J)I

    .line 126
    .line 127
    .line 128
    move-result v5

    .line 129
    invoke-static {v12, v5}, La;->aN(II)I

    .line 130
    .line 131
    .line 132
    move-result v5

    .line 133
    goto/16 :goto_15

    .line 134
    .line 135
    :pswitch_3
    invoke-direct {v0, v1, v12, v2}, Laehf;->I(Ljava/lang/Object;II)Z

    .line 136
    .line 137
    .line 138
    move-result v5

    .line 139
    if-eqz v5, :cond_17

    .line 140
    .line 141
    shl-int/lit8 v12, v12, 0x3

    .line 142
    .line 143
    invoke-static {v12}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 144
    .line 145
    .line 146
    move-result v5

    .line 147
    goto/16 :goto_4

    .line 148
    .line 149
    :pswitch_4
    invoke-direct {v0, v1, v12, v2}, Laehf;->I(Ljava/lang/Object;II)Z

    .line 150
    .line 151
    .line 152
    move-result v5

    .line 153
    if-eqz v5, :cond_17

    .line 154
    .line 155
    shl-int/lit8 v12, v12, 0x3

    .line 156
    .line 157
    invoke-static {v12}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 158
    .line 159
    .line 160
    move-result v5

    .line 161
    goto/16 :goto_3

    .line 162
    .line 163
    :pswitch_5
    invoke-direct {v0, v1, v12, v2}, Laehf;->I(Ljava/lang/Object;II)Z

    .line 164
    .line 165
    .line 166
    move-result v5

    .line 167
    if-eqz v5, :cond_17

    .line 168
    .line 169
    invoke-static {v1, v13, v14}, Laehf;->l(Ljava/lang/Object;J)I

    .line 170
    .line 171
    .line 172
    move-result v5

    .line 173
    invoke-static {v12, v5}, Laefp;->c(II)I

    .line 174
    .line 175
    .line 176
    move-result v5

    .line 177
    goto/16 :goto_15

    .line 178
    .line 179
    :pswitch_6
    invoke-direct {v0, v1, v12, v2}, Laehf;->I(Ljava/lang/Object;II)Z

    .line 180
    .line 181
    .line 182
    move-result v5

    .line 183
    if-eqz v5, :cond_17

    .line 184
    .line 185
    invoke-static {v1, v13, v14}, Laehf;->l(Ljava/lang/Object;J)I

    .line 186
    .line 187
    .line 188
    move-result v5

    .line 189
    invoke-static {v12, v5}, Laefp;->j(II)I

    .line 190
    .line 191
    .line 192
    move-result v5

    .line 193
    goto/16 :goto_15

    .line 194
    .line 195
    :pswitch_7
    invoke-direct {v0, v1, v12, v2}, Laehf;->I(Ljava/lang/Object;II)Z

    .line 196
    .line 197
    .line 198
    move-result v5

    .line 199
    if-eqz v5, :cond_17

    .line 200
    .line 201
    invoke-virtual {v6, v1, v13, v14}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 202
    .line 203
    .line 204
    move-result-object v5

    .line 205
    check-cast v5, Laefu;

    .line 206
    .line 207
    invoke-static {v12, v5}, Laefp;->a(ILaefu;)I

    .line 208
    .line 209
    .line 210
    move-result v5

    .line 211
    goto/16 :goto_15

    .line 212
    .line 213
    :pswitch_8
    invoke-direct {v0, v1, v12, v2}, Laehf;->I(Ljava/lang/Object;II)Z

    .line 214
    .line 215
    .line 216
    move-result v5

    .line 217
    if-eqz v5, :cond_17

    .line 218
    .line 219
    invoke-virtual {v6, v1, v13, v14}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 220
    .line 221
    .line 222
    move-result-object v5

    .line 223
    invoke-direct {v0, v2}, Laehf;->t(I)Laehl;

    .line 224
    .line 225
    .line 226
    move-result-object v10

    .line 227
    invoke-static {v12, v5, v10}, Laehm;->c(ILjava/lang/Object;Laehl;)I

    .line 228
    .line 229
    .line 230
    move-result v5

    .line 231
    goto/16 :goto_15

    .line 232
    .line 233
    :pswitch_9
    invoke-direct {v0, v1, v12, v2}, Laehf;->I(Ljava/lang/Object;II)Z

    .line 234
    .line 235
    .line 236
    move-result v5

    .line 237
    if-eqz v5, :cond_17

    .line 238
    .line 239
    invoke-virtual {v6, v1, v13, v14}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 240
    .line 241
    .line 242
    move-result-object v5

    .line 243
    instance-of v10, v5, Laefu;

    .line 244
    .line 245
    if-eqz v10, :cond_4

    .line 246
    .line 247
    check-cast v5, Laefu;

    .line 248
    .line 249
    invoke-static {v12, v5}, Laefp;->a(ILaefu;)I

    .line 250
    .line 251
    .line 252
    move-result v5

    .line 253
    goto/16 :goto_15

    .line 254
    .line 255
    :cond_4
    check-cast v5, Ljava/lang/String;

    .line 256
    .line 257
    invoke-static {v12, v5}, Laefp;->h(ILjava/lang/String;)I

    .line 258
    .line 259
    .line 260
    move-result v5

    .line 261
    goto/16 :goto_15

    .line 262
    .line 263
    :pswitch_a
    invoke-direct {v0, v1, v12, v2}, Laehf;->I(Ljava/lang/Object;II)Z

    .line 264
    .line 265
    .line 266
    move-result v5

    .line 267
    if-eqz v5, :cond_17

    .line 268
    .line 269
    shl-int/lit8 v12, v12, 0x3

    .line 270
    .line 271
    invoke-static {v12}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 272
    .line 273
    .line 274
    move-result v5

    .line 275
    mul-int/lit8 v5, v5, 0x9

    .line 276
    .line 277
    rsub-int v5, v5, 0x160

    .line 278
    .line 279
    ushr-int/lit8 v5, v5, 0x6

    .line 280
    .line 281
    add-int/2addr v5, v15

    .line 282
    goto/16 :goto_15

    .line 283
    .line 284
    :pswitch_b
    invoke-direct {v0, v1, v12, v2}, Laehf;->I(Ljava/lang/Object;II)Z

    .line 285
    .line 286
    .line 287
    move-result v5

    .line 288
    if-eqz v5, :cond_17

    .line 289
    .line 290
    shl-int/lit8 v12, v12, 0x3

    .line 291
    .line 292
    invoke-static {v12}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 293
    .line 294
    .line 295
    move-result v5

    .line 296
    goto :goto_3

    .line 297
    :pswitch_c
    invoke-direct {v0, v1, v12, v2}, Laehf;->I(Ljava/lang/Object;II)Z

    .line 298
    .line 299
    .line 300
    move-result v5

    .line 301
    if-eqz v5, :cond_17

    .line 302
    .line 303
    shl-int/lit8 v12, v12, 0x3

    .line 304
    .line 305
    invoke-static {v12}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 306
    .line 307
    .line 308
    move-result v5

    .line 309
    goto :goto_4

    .line 310
    :pswitch_d
    invoke-direct {v0, v1, v12, v2}, Laehf;->I(Ljava/lang/Object;II)Z

    .line 311
    .line 312
    .line 313
    move-result v5

    .line 314
    if-eqz v5, :cond_17

    .line 315
    .line 316
    invoke-static {v1, v13, v14}, Laehf;->l(Ljava/lang/Object;J)I

    .line 317
    .line 318
    .line 319
    move-result v5

    .line 320
    invoke-static {v12, v5}, Laefp;->d(II)I

    .line 321
    .line 322
    .line 323
    move-result v5

    .line 324
    goto/16 :goto_15

    .line 325
    .line 326
    :pswitch_e
    invoke-direct {v0, v1, v12, v2}, Laehf;->I(Ljava/lang/Object;II)Z

    .line 327
    .line 328
    .line 329
    move-result v5

    .line 330
    if-eqz v5, :cond_17

    .line 331
    .line 332
    invoke-static {v1, v13, v14}, Laehf;->p(Ljava/lang/Object;J)J

    .line 333
    .line 334
    .line 335
    move-result-wide v10

    .line 336
    invoke-static {v12, v10, v11}, Laefp;->k(IJ)I

    .line 337
    .line 338
    .line 339
    move-result v5

    .line 340
    goto/16 :goto_15

    .line 341
    .line 342
    :pswitch_f
    invoke-direct {v0, v1, v12, v2}, Laehf;->I(Ljava/lang/Object;II)Z

    .line 343
    .line 344
    .line 345
    move-result v5

    .line 346
    if-eqz v5, :cond_17

    .line 347
    .line 348
    invoke-static {v1, v13, v14}, Laehf;->p(Ljava/lang/Object;J)J

    .line 349
    .line 350
    .line 351
    move-result-wide v10

    .line 352
    invoke-static {v12, v10, v11}, Laefp;->f(IJ)I

    .line 353
    .line 354
    .line 355
    move-result v5

    .line 356
    goto/16 :goto_15

    .line 357
    .line 358
    :pswitch_10
    invoke-direct {v0, v1, v12, v2}, Laehf;->I(Ljava/lang/Object;II)Z

    .line 359
    .line 360
    .line 361
    move-result v5

    .line 362
    if-eqz v5, :cond_17

    .line 363
    .line 364
    shl-int/lit8 v12, v12, 0x3

    .line 365
    .line 366
    invoke-static {v12}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 367
    .line 368
    .line 369
    move-result v5

    .line 370
    :goto_3
    mul-int/lit8 v5, v5, 0x9

    .line 371
    .line 372
    rsub-int v5, v5, 0x160

    .line 373
    .line 374
    ushr-int/lit8 v5, v5, 0x6

    .line 375
    .line 376
    add-int/lit8 v5, v5, 0x4

    .line 377
    .line 378
    goto/16 :goto_15

    .line 379
    .line 380
    :pswitch_11
    invoke-direct {v0, v1, v12, v2}, Laehf;->I(Ljava/lang/Object;II)Z

    .line 381
    .line 382
    .line 383
    move-result v5

    .line 384
    if-eqz v5, :cond_17

    .line 385
    .line 386
    shl-int/lit8 v12, v12, 0x3

    .line 387
    .line 388
    invoke-static {v12}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 389
    .line 390
    .line 391
    move-result v5

    .line 392
    :goto_4
    mul-int/lit8 v5, v5, 0x9

    .line 393
    .line 394
    rsub-int v5, v5, 0x160

    .line 395
    .line 396
    ushr-int/lit8 v5, v5, 0x6

    .line 397
    .line 398
    add-int/lit8 v5, v5, 0x8

    .line 399
    .line 400
    goto/16 :goto_15

    .line 401
    .line 402
    :pswitch_12
    invoke-virtual {v6, v1, v13, v14}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 403
    .line 404
    .line 405
    move-result-object v5

    .line 406
    invoke-direct {v0, v2}, Laehf;->q(I)Ljava/lang/Object;

    .line 407
    .line 408
    .line 409
    move-result-object v10

    .line 410
    check-cast v5, Laegy;

    .line 411
    .line 412
    check-cast v10, Lzww;

    .line 413
    .line 414
    invoke-virtual {v5}, Laegy;->isEmpty()Z

    .line 415
    .line 416
    .line 417
    move-result v11

    .line 418
    if-nez v11, :cond_7

    .line 419
    .line 420
    invoke-virtual {v5}, Laegy;->entrySet()Ljava/util/Set;

    .line 421
    .line 422
    .line 423
    move-result-object v5

    .line 424
    invoke-interface {v5}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 425
    .line 426
    .line 427
    move-result-object v5

    .line 428
    move v11, v7

    .line 429
    :goto_5
    invoke-interface {v5}, Ljava/util/Iterator;->hasNext()Z

    .line 430
    .line 431
    .line 432
    move-result v13

    .line 433
    if-eqz v13, :cond_a

    .line 434
    .line 435
    shl-int/lit8 v13, v12, 0x3

    .line 436
    .line 437
    invoke-interface {v5}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 438
    .line 439
    .line 440
    move-result-object v14

    .line 441
    check-cast v14, Ljava/util/Map$Entry;

    .line 442
    .line 443
    invoke-interface {v14}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 444
    .line 445
    .line 446
    move-result-object v15

    .line 447
    invoke-interface {v14}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 448
    .line 449
    .line 450
    move-result-object v14

    .line 451
    invoke-static {v13}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 452
    .line 453
    .line 454
    move-result v13

    .line 455
    mul-int/lit8 v13, v13, 0x9

    .line 456
    .line 457
    iget-object v8, v10, Lzww;->a:Ljava/lang/Object;

    .line 458
    .line 459
    check-cast v8, Laegx;

    .line 460
    .line 461
    invoke-static {v8, v15, v14}, Lzww;->e(Laegx;Ljava/lang/Object;Ljava/lang/Object;)I

    .line 462
    .line 463
    .line 464
    move-result v8

    .line 465
    invoke-static {v8}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 466
    .line 467
    .line 468
    move-result v14

    .line 469
    mul-int/lit8 v14, v14, 0x9

    .line 470
    .line 471
    rsub-int v14, v14, 0x160

    .line 472
    .line 473
    ushr-int/lit8 v14, v14, 0x6

    .line 474
    .line 475
    add-int/2addr v14, v8

    .line 476
    rsub-int v8, v13, 0x160

    .line 477
    .line 478
    ushr-int/lit8 v8, v8, 0x6

    .line 479
    .line 480
    add-int/2addr v8, v14

    .line 481
    add-int/2addr v11, v8

    .line 482
    goto :goto_5

    .line 483
    :pswitch_13
    invoke-virtual {v6, v1, v13, v14}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 484
    .line 485
    .line 486
    move-result-object v5

    .line 487
    check-cast v5, Ljava/util/List;

    .line 488
    .line 489
    invoke-direct {v0, v2}, Laehf;->t(I)Laehl;

    .line 490
    .line 491
    .line 492
    move-result-object v8

    .line 493
    sget-object v10, Laehm;->a:Laehu;

    .line 494
    .line 495
    invoke-interface {v5}, Ljava/util/List;->size()I

    .line 496
    .line 497
    .line 498
    move-result v10

    .line 499
    if-nez v10, :cond_5

    .line 500
    .line 501
    move v13, v7

    .line 502
    goto :goto_7

    .line 503
    :cond_5
    move v11, v7

    .line 504
    move v13, v11

    .line 505
    :goto_6
    if-ge v11, v10, :cond_6

    .line 506
    .line 507
    invoke-interface {v5, v11}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 508
    .line 509
    .line 510
    move-result-object v14

    .line 511
    check-cast v14, Laehc;

    .line 512
    .line 513
    invoke-static {v12, v14, v8}, Laehm;->a(ILaehc;Laehl;)I

    .line 514
    .line 515
    .line 516
    move-result v14

    .line 517
    add-int/2addr v13, v14

    .line 518
    add-int/lit8 v11, v11, 0x1

    .line 519
    .line 520
    goto :goto_6

    .line 521
    :cond_6
    :goto_7
    add-int/2addr v9, v13

    .line 522
    goto/16 :goto_19

    .line 523
    .line 524
    :pswitch_14
    invoke-virtual {v6, v1, v13, v14}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 525
    .line 526
    .line 527
    move-result-object v5

    .line 528
    check-cast v5, Ljava/util/List;

    .line 529
    .line 530
    invoke-static {v5}, Laehm;->e(Ljava/util/List;)I

    .line 531
    .line 532
    .line 533
    move-result v5

    .line 534
    if-lez v5, :cond_17

    .line 535
    .line 536
    shl-int/lit8 v12, v12, 0x3

    .line 537
    .line 538
    invoke-static {v12}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 539
    .line 540
    .line 541
    move-result v8

    .line 542
    mul-int/lit8 v8, v8, 0x9

    .line 543
    .line 544
    invoke-static {v5}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 545
    .line 546
    .line 547
    move-result v10

    .line 548
    goto/16 :goto_8

    .line 549
    .line 550
    :pswitch_15
    invoke-virtual {v6, v1, v13, v14}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 551
    .line 552
    .line 553
    move-result-object v5

    .line 554
    check-cast v5, Ljava/util/List;

    .line 555
    .line 556
    invoke-static {v5}, Laehm;->d(Ljava/util/List;)I

    .line 557
    .line 558
    .line 559
    move-result v5

    .line 560
    if-lez v5, :cond_17

    .line 561
    .line 562
    shl-int/lit8 v12, v12, 0x3

    .line 563
    .line 564
    invoke-static {v12}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 565
    .line 566
    .line 567
    move-result v8

    .line 568
    mul-int/lit8 v8, v8, 0x9

    .line 569
    .line 570
    invoke-static {v5}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 571
    .line 572
    .line 573
    move-result v10

    .line 574
    goto/16 :goto_8

    .line 575
    .line 576
    :pswitch_16
    invoke-virtual {v6, v1, v13, v14}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 577
    .line 578
    .line 579
    move-result-object v5

    .line 580
    check-cast v5, Ljava/util/List;

    .line 581
    .line 582
    sget-object v8, Laehm;->a:Laehu;

    .line 583
    .line 584
    invoke-interface {v5}, Ljava/util/List;->size()I

    .line 585
    .line 586
    .line 587
    move-result v5

    .line 588
    shl-int/lit8 v5, v5, 0x3

    .line 589
    .line 590
    if-lez v5, :cond_17

    .line 591
    .line 592
    shl-int/lit8 v12, v12, 0x3

    .line 593
    .line 594
    invoke-static {v12}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 595
    .line 596
    .line 597
    move-result v8

    .line 598
    mul-int/lit8 v8, v8, 0x9

    .line 599
    .line 600
    invoke-static {v5}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 601
    .line 602
    .line 603
    move-result v10

    .line 604
    goto/16 :goto_8

    .line 605
    .line 606
    :pswitch_17
    invoke-virtual {v6, v1, v13, v14}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 607
    .line 608
    .line 609
    move-result-object v5

    .line 610
    check-cast v5, Ljava/util/List;

    .line 611
    .line 612
    sget-object v8, Laehm;->a:Laehu;

    .line 613
    .line 614
    invoke-interface {v5}, Ljava/util/List;->size()I

    .line 615
    .line 616
    .line 617
    move-result v5

    .line 618
    shl-int/lit8 v5, v5, 0x2

    .line 619
    .line 620
    if-lez v5, :cond_17

    .line 621
    .line 622
    shl-int/lit8 v12, v12, 0x3

    .line 623
    .line 624
    invoke-static {v12}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 625
    .line 626
    .line 627
    move-result v8

    .line 628
    mul-int/lit8 v8, v8, 0x9

    .line 629
    .line 630
    invoke-static {v5}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 631
    .line 632
    .line 633
    move-result v10

    .line 634
    goto/16 :goto_8

    .line 635
    .line 636
    :pswitch_18
    invoke-virtual {v6, v1, v13, v14}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 637
    .line 638
    .line 639
    move-result-object v5

    .line 640
    check-cast v5, Ljava/util/List;

    .line 641
    .line 642
    invoke-static {v5}, Laehm;->j(Ljava/util/List;)I

    .line 643
    .line 644
    .line 645
    move-result v5

    .line 646
    if-lez v5, :cond_17

    .line 647
    .line 648
    shl-int/lit8 v12, v12, 0x3

    .line 649
    .line 650
    invoke-static {v12}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 651
    .line 652
    .line 653
    move-result v8

    .line 654
    mul-int/lit8 v8, v8, 0x9

    .line 655
    .line 656
    invoke-static {v5}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 657
    .line 658
    .line 659
    move-result v10

    .line 660
    goto/16 :goto_8

    .line 661
    .line 662
    :pswitch_19
    invoke-virtual {v6, v1, v13, v14}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 663
    .line 664
    .line 665
    move-result-object v5

    .line 666
    check-cast v5, Ljava/util/List;

    .line 667
    .line 668
    invoke-static {v5}, Laehm;->f(Ljava/util/List;)I

    .line 669
    .line 670
    .line 671
    move-result v5

    .line 672
    if-lez v5, :cond_17

    .line 673
    .line 674
    shl-int/lit8 v12, v12, 0x3

    .line 675
    .line 676
    invoke-static {v12}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 677
    .line 678
    .line 679
    move-result v8

    .line 680
    mul-int/lit8 v8, v8, 0x9

    .line 681
    .line 682
    invoke-static {v5}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 683
    .line 684
    .line 685
    move-result v10

    .line 686
    goto/16 :goto_8

    .line 687
    .line 688
    :pswitch_1a
    invoke-virtual {v6, v1, v13, v14}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 689
    .line 690
    .line 691
    move-result-object v5

    .line 692
    check-cast v5, Ljava/util/List;

    .line 693
    .line 694
    sget-object v8, Laehm;->a:Laehu;

    .line 695
    .line 696
    invoke-interface {v5}, Ljava/util/List;->size()I

    .line 697
    .line 698
    .line 699
    move-result v5

    .line 700
    if-lez v5, :cond_17

    .line 701
    .line 702
    shl-int/lit8 v12, v12, 0x3

    .line 703
    .line 704
    invoke-static {v12}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 705
    .line 706
    .line 707
    move-result v8

    .line 708
    mul-int/lit8 v8, v8, 0x9

    .line 709
    .line 710
    invoke-static {v5}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 711
    .line 712
    .line 713
    move-result v10

    .line 714
    goto/16 :goto_8

    .line 715
    .line 716
    :pswitch_1b
    invoke-virtual {v6, v1, v13, v14}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 717
    .line 718
    .line 719
    move-result-object v5

    .line 720
    check-cast v5, Ljava/util/List;

    .line 721
    .line 722
    sget-object v8, Laehm;->a:Laehu;

    .line 723
    .line 724
    invoke-interface {v5}, Ljava/util/List;->size()I

    .line 725
    .line 726
    .line 727
    move-result v5

    .line 728
    shl-int/lit8 v5, v5, 0x2

    .line 729
    .line 730
    if-lez v5, :cond_17

    .line 731
    .line 732
    shl-int/lit8 v12, v12, 0x3

    .line 733
    .line 734
    invoke-static {v12}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 735
    .line 736
    .line 737
    move-result v8

    .line 738
    mul-int/lit8 v8, v8, 0x9

    .line 739
    .line 740
    invoke-static {v5}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 741
    .line 742
    .line 743
    move-result v10

    .line 744
    goto/16 :goto_8

    .line 745
    .line 746
    :pswitch_1c
    invoke-virtual {v6, v1, v13, v14}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 747
    .line 748
    .line 749
    move-result-object v5

    .line 750
    check-cast v5, Ljava/util/List;

    .line 751
    .line 752
    sget-object v8, Laehm;->a:Laehu;

    .line 753
    .line 754
    invoke-interface {v5}, Ljava/util/List;->size()I

    .line 755
    .line 756
    .line 757
    move-result v5

    .line 758
    shl-int/lit8 v5, v5, 0x3

    .line 759
    .line 760
    if-lez v5, :cond_17

    .line 761
    .line 762
    shl-int/lit8 v12, v12, 0x3

    .line 763
    .line 764
    invoke-static {v12}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 765
    .line 766
    .line 767
    move-result v8

    .line 768
    mul-int/lit8 v8, v8, 0x9

    .line 769
    .line 770
    invoke-static {v5}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 771
    .line 772
    .line 773
    move-result v10

    .line 774
    goto/16 :goto_8

    .line 775
    .line 776
    :pswitch_1d
    invoke-virtual {v6, v1, v13, v14}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 777
    .line 778
    .line 779
    move-result-object v5

    .line 780
    check-cast v5, Ljava/util/List;

    .line 781
    .line 782
    invoke-static {v5}, Laehm;->j(Ljava/util/List;)I

    .line 783
    .line 784
    .line 785
    move-result v5

    .line 786
    if-lez v5, :cond_17

    .line 787
    .line 788
    shl-int/lit8 v12, v12, 0x3

    .line 789
    .line 790
    invoke-static {v12}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 791
    .line 792
    .line 793
    move-result v8

    .line 794
    mul-int/lit8 v8, v8, 0x9

    .line 795
    .line 796
    invoke-static {v5}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 797
    .line 798
    .line 799
    move-result v10

    .line 800
    goto :goto_8

    .line 801
    :pswitch_1e
    invoke-virtual {v6, v1, v13, v14}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 802
    .line 803
    .line 804
    move-result-object v5

    .line 805
    check-cast v5, Ljava/util/List;

    .line 806
    .line 807
    invoke-static {v5}, Laehm;->k(Ljava/util/List;)I

    .line 808
    .line 809
    .line 810
    move-result v5

    .line 811
    if-lez v5, :cond_17

    .line 812
    .line 813
    shl-int/lit8 v12, v12, 0x3

    .line 814
    .line 815
    invoke-static {v12}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 816
    .line 817
    .line 818
    move-result v8

    .line 819
    mul-int/lit8 v8, v8, 0x9

    .line 820
    .line 821
    invoke-static {v5}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 822
    .line 823
    .line 824
    move-result v10

    .line 825
    goto :goto_8

    .line 826
    :pswitch_1f
    invoke-virtual {v6, v1, v13, v14}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 827
    .line 828
    .line 829
    move-result-object v5

    .line 830
    check-cast v5, Ljava/util/List;

    .line 831
    .line 832
    invoke-static {v5}, Laehm;->k(Ljava/util/List;)I

    .line 833
    .line 834
    .line 835
    move-result v5

    .line 836
    if-lez v5, :cond_17

    .line 837
    .line 838
    shl-int/lit8 v12, v12, 0x3

    .line 839
    .line 840
    invoke-static {v12}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 841
    .line 842
    .line 843
    move-result v8

    .line 844
    mul-int/lit8 v8, v8, 0x9

    .line 845
    .line 846
    invoke-static {v5}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 847
    .line 848
    .line 849
    move-result v10

    .line 850
    goto :goto_8

    .line 851
    :pswitch_20
    invoke-virtual {v6, v1, v13, v14}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 852
    .line 853
    .line 854
    move-result-object v5

    .line 855
    check-cast v5, Ljava/util/List;

    .line 856
    .line 857
    sget-object v8, Laehm;->a:Laehu;

    .line 858
    .line 859
    invoke-interface {v5}, Ljava/util/List;->size()I

    .line 860
    .line 861
    .line 862
    move-result v5

    .line 863
    shl-int/lit8 v5, v5, 0x2

    .line 864
    .line 865
    if-lez v5, :cond_17

    .line 866
    .line 867
    shl-int/lit8 v12, v12, 0x3

    .line 868
    .line 869
    invoke-static {v12}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 870
    .line 871
    .line 872
    move-result v8

    .line 873
    mul-int/lit8 v8, v8, 0x9

    .line 874
    .line 875
    invoke-static {v5}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 876
    .line 877
    .line 878
    move-result v10

    .line 879
    goto :goto_8

    .line 880
    :pswitch_21
    invoke-virtual {v6, v1, v13, v14}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 881
    .line 882
    .line 883
    move-result-object v5

    .line 884
    check-cast v5, Ljava/util/List;

    .line 885
    .line 886
    sget-object v8, Laehm;->a:Laehu;

    .line 887
    .line 888
    invoke-interface {v5}, Ljava/util/List;->size()I

    .line 889
    .line 890
    .line 891
    move-result v5

    .line 892
    shl-int/lit8 v5, v5, 0x3

    .line 893
    .line 894
    if-lez v5, :cond_17

    .line 895
    .line 896
    shl-int/lit8 v12, v12, 0x3

    .line 897
    .line 898
    invoke-static {v12}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 899
    .line 900
    .line 901
    move-result v8

    .line 902
    mul-int/lit8 v8, v8, 0x9

    .line 903
    .line 904
    invoke-static {v5}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 905
    .line 906
    .line 907
    move-result v10

    .line 908
    :goto_8
    mul-int/lit8 v10, v10, 0x9

    .line 909
    .line 910
    rsub-int v8, v8, 0x160

    .line 911
    .line 912
    ushr-int/lit8 v8, v8, 0x6

    .line 913
    .line 914
    rsub-int v10, v10, 0x160

    .line 915
    .line 916
    ushr-int/lit8 v10, v10, 0x6

    .line 917
    .line 918
    add-int/2addr v8, v10

    .line 919
    goto/16 :goto_13

    .line 920
    .line 921
    :pswitch_22
    invoke-virtual {v6, v1, v13, v14}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 922
    .line 923
    .line 924
    move-result-object v5

    .line 925
    check-cast v5, Ljava/util/List;

    .line 926
    .line 927
    sget-object v8, Laehm;->a:Laehu;

    .line 928
    .line 929
    invoke-interface {v5}, Ljava/util/List;->size()I

    .line 930
    .line 931
    .line 932
    move-result v8

    .line 933
    if-eqz v8, :cond_10

    .line 934
    .line 935
    shl-int/lit8 v12, v12, 0x3

    .line 936
    .line 937
    invoke-static {v5}, Laehm;->e(Ljava/util/List;)I

    .line 938
    .line 939
    .line 940
    move-result v5

    .line 941
    invoke-static {v12}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 942
    .line 943
    .line 944
    move-result v10

    .line 945
    goto/16 :goto_12

    .line 946
    .line 947
    :pswitch_23
    invoke-virtual {v6, v1, v13, v14}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 948
    .line 949
    .line 950
    move-result-object v5

    .line 951
    check-cast v5, Ljava/util/List;

    .line 952
    .line 953
    sget-object v8, Laehm;->a:Laehu;

    .line 954
    .line 955
    invoke-interface {v5}, Ljava/util/List;->size()I

    .line 956
    .line 957
    .line 958
    move-result v8

    .line 959
    if-eqz v8, :cond_10

    .line 960
    .line 961
    shl-int/lit8 v12, v12, 0x3

    .line 962
    .line 963
    invoke-static {v5}, Laehm;->d(Ljava/util/List;)I

    .line 964
    .line 965
    .line 966
    move-result v5

    .line 967
    invoke-static {v12}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 968
    .line 969
    .line 970
    move-result v10

    .line 971
    goto/16 :goto_12

    .line 972
    .line 973
    :pswitch_24
    invoke-virtual {v6, v1, v13, v14}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 974
    .line 975
    .line 976
    move-result-object v5

    .line 977
    check-cast v5, Ljava/util/List;

    .line 978
    .line 979
    invoke-static {v12, v5}, Laehm;->i(ILjava/util/List;)I

    .line 980
    .line 981
    .line 982
    move-result v5

    .line 983
    goto/16 :goto_15

    .line 984
    .line 985
    :pswitch_25
    invoke-virtual {v6, v1, v13, v14}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 986
    .line 987
    .line 988
    move-result-object v5

    .line 989
    check-cast v5, Ljava/util/List;

    .line 990
    .line 991
    invoke-static {v12, v5}, Laehm;->h(ILjava/util/List;)I

    .line 992
    .line 993
    .line 994
    move-result v5

    .line 995
    goto/16 :goto_15

    .line 996
    .line 997
    :pswitch_26
    invoke-virtual {v6, v1, v13, v14}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 998
    .line 999
    .line 1000
    move-result-object v5

    .line 1001
    check-cast v5, Ljava/util/List;

    .line 1002
    .line 1003
    sget-object v8, Laehm;->a:Laehu;

    .line 1004
    .line 1005
    invoke-interface {v5}, Ljava/util/List;->size()I

    .line 1006
    .line 1007
    .line 1008
    move-result v8

    .line 1009
    if-eqz v8, :cond_10

    .line 1010
    .line 1011
    shl-int/lit8 v12, v12, 0x3

    .line 1012
    .line 1013
    invoke-static {v5}, Laehm;->j(Ljava/util/List;)I

    .line 1014
    .line 1015
    .line 1016
    move-result v5

    .line 1017
    invoke-static {v12}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 1018
    .line 1019
    .line 1020
    move-result v10

    .line 1021
    goto/16 :goto_12

    .line 1022
    .line 1023
    :pswitch_27
    invoke-virtual {v6, v1, v13, v14}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 1024
    .line 1025
    .line 1026
    move-result-object v5

    .line 1027
    check-cast v5, Ljava/util/List;

    .line 1028
    .line 1029
    sget-object v8, Laehm;->a:Laehu;

    .line 1030
    .line 1031
    invoke-interface {v5}, Ljava/util/List;->size()I

    .line 1032
    .line 1033
    .line 1034
    move-result v8

    .line 1035
    if-eqz v8, :cond_10

    .line 1036
    .line 1037
    shl-int/lit8 v12, v12, 0x3

    .line 1038
    .line 1039
    invoke-static {v5}, Laehm;->f(Ljava/util/List;)I

    .line 1040
    .line 1041
    .line 1042
    move-result v5

    .line 1043
    invoke-static {v12}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 1044
    .line 1045
    .line 1046
    move-result v10

    .line 1047
    goto/16 :goto_12

    .line 1048
    .line 1049
    :pswitch_28
    invoke-virtual {v6, v1, v13, v14}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 1050
    .line 1051
    .line 1052
    move-result-object v5

    .line 1053
    check-cast v5, Ljava/util/List;

    .line 1054
    .line 1055
    sget-object v8, Laehm;->a:Laehu;

    .line 1056
    .line 1057
    invoke-interface {v5}, Ljava/util/List;->size()I

    .line 1058
    .line 1059
    .line 1060
    move-result v8

    .line 1061
    if-eqz v8, :cond_12

    .line 1062
    .line 1063
    shl-int/lit8 v12, v12, 0x3

    .line 1064
    .line 1065
    invoke-static {v12}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 1066
    .line 1067
    .line 1068
    move-result v10

    .line 1069
    mul-int/lit8 v10, v10, 0x9

    .line 1070
    .line 1071
    rsub-int v10, v10, 0x160

    .line 1072
    .line 1073
    ushr-int/lit8 v10, v10, 0x6

    .line 1074
    .line 1075
    mul-int/2addr v8, v10

    .line 1076
    move v10, v7

    .line 1077
    :goto_9
    invoke-interface {v5}, Ljava/util/List;->size()I

    .line 1078
    .line 1079
    .line 1080
    move-result v11

    .line 1081
    if-ge v10, v11, :cond_14

    .line 1082
    .line 1083
    invoke-interface {v5, v10}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 1084
    .line 1085
    .line 1086
    move-result-object v11

    .line 1087
    check-cast v11, Laefu;

    .line 1088
    .line 1089
    invoke-static {v11}, Laefp;->b(Laefu;)I

    .line 1090
    .line 1091
    .line 1092
    move-result v11

    .line 1093
    add-int/2addr v8, v11

    .line 1094
    add-int/lit8 v10, v10, 0x1

    .line 1095
    .line 1096
    goto :goto_9

    .line 1097
    :pswitch_29
    invoke-virtual {v6, v1, v13, v14}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 1098
    .line 1099
    .line 1100
    move-result-object v5

    .line 1101
    check-cast v5, Ljava/util/List;

    .line 1102
    .line 1103
    invoke-direct {v0, v2}, Laehf;->t(I)Laehl;

    .line 1104
    .line 1105
    .line 1106
    move-result-object v8

    .line 1107
    sget-object v10, Laehm;->a:Laehu;

    .line 1108
    .line 1109
    invoke-interface {v5}, Ljava/util/List;->size()I

    .line 1110
    .line 1111
    .line 1112
    move-result v10

    .line 1113
    if-nez v10, :cond_8

    .line 1114
    .line 1115
    :cond_7
    move v11, v7

    .line 1116
    goto :goto_c

    .line 1117
    :cond_8
    shl-int/lit8 v12, v12, 0x3

    .line 1118
    .line 1119
    invoke-static {v12}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 1120
    .line 1121
    .line 1122
    move-result v11

    .line 1123
    mul-int/lit8 v11, v11, 0x9

    .line 1124
    .line 1125
    rsub-int v11, v11, 0x160

    .line 1126
    .line 1127
    ushr-int/lit8 v11, v11, 0x6

    .line 1128
    .line 1129
    mul-int/2addr v11, v10

    .line 1130
    move v12, v7

    .line 1131
    :goto_a
    if-ge v12, v10, :cond_a

    .line 1132
    .line 1133
    invoke-interface {v5, v12}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 1134
    .line 1135
    .line 1136
    move-result-object v13

    .line 1137
    instance-of v14, v13, Laegu;

    .line 1138
    .line 1139
    if-eqz v14, :cond_9

    .line 1140
    .line 1141
    check-cast v13, Laegu;

    .line 1142
    .line 1143
    invoke-virtual {v13}, Laegu;->a()I

    .line 1144
    .line 1145
    .line 1146
    move-result v13

    .line 1147
    goto :goto_b

    .line 1148
    :cond_9
    check-cast v13, Laefk;

    .line 1149
    .line 1150
    invoke-static {v13, v8}, Laehm;->b(Laefk;Laehl;)I

    .line 1151
    .line 1152
    .line 1153
    move-result v13

    .line 1154
    :goto_b
    add-int/2addr v11, v13

    .line 1155
    add-int/lit8 v12, v12, 0x1

    .line 1156
    .line 1157
    goto :goto_a

    .line 1158
    :cond_a
    :goto_c
    add-int/2addr v9, v11

    .line 1159
    goto/16 :goto_19

    .line 1160
    .line 1161
    :pswitch_2a
    invoke-virtual {v6, v1, v13, v14}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 1162
    .line 1163
    .line 1164
    move-result-object v5

    .line 1165
    check-cast v5, Ljava/util/List;

    .line 1166
    .line 1167
    sget-object v8, Laehm;->a:Laehu;

    .line 1168
    .line 1169
    invoke-interface {v5}, Ljava/util/List;->size()I

    .line 1170
    .line 1171
    .line 1172
    move-result v8

    .line 1173
    if-nez v8, :cond_b

    .line 1174
    .line 1175
    move v10, v7

    .line 1176
    goto :goto_11

    .line 1177
    :cond_b
    shl-int/lit8 v12, v12, 0x3

    .line 1178
    .line 1179
    invoke-static {v12}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 1180
    .line 1181
    .line 1182
    move-result v10

    .line 1183
    mul-int/lit8 v10, v10, 0x9

    .line 1184
    .line 1185
    instance-of v11, v5, Laegv;

    .line 1186
    .line 1187
    rsub-int v10, v10, 0x160

    .line 1188
    .line 1189
    ushr-int/lit8 v10, v10, 0x6

    .line 1190
    .line 1191
    mul-int/2addr v10, v8

    .line 1192
    if-eqz v11, :cond_d

    .line 1193
    .line 1194
    check-cast v5, Laegv;

    .line 1195
    .line 1196
    move v11, v7

    .line 1197
    :goto_d
    if-ge v11, v8, :cond_f

    .line 1198
    .line 1199
    invoke-interface {v5}, Laegv;->b()Ljava/lang/Object;

    .line 1200
    .line 1201
    .line 1202
    move-result-object v12

    .line 1203
    instance-of v13, v12, Laefu;

    .line 1204
    .line 1205
    if-eqz v13, :cond_c

    .line 1206
    .line 1207
    check-cast v12, Laefu;

    .line 1208
    .line 1209
    invoke-static {v12}, Laefp;->b(Laefu;)I

    .line 1210
    .line 1211
    .line 1212
    move-result v12

    .line 1213
    goto :goto_e

    .line 1214
    :cond_c
    check-cast v12, Ljava/lang/String;

    .line 1215
    .line 1216
    invoke-static {v12}, Laefp;->i(Ljava/lang/String;)I

    .line 1217
    .line 1218
    .line 1219
    move-result v12

    .line 1220
    :goto_e
    add-int/2addr v10, v12

    .line 1221
    add-int/lit8 v11, v11, 0x1

    .line 1222
    .line 1223
    goto :goto_d

    .line 1224
    :cond_d
    move v11, v7

    .line 1225
    :goto_f
    if-ge v11, v8, :cond_f

    .line 1226
    .line 1227
    invoke-interface {v5, v11}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 1228
    .line 1229
    .line 1230
    move-result-object v12

    .line 1231
    instance-of v13, v12, Laefu;

    .line 1232
    .line 1233
    if-eqz v13, :cond_e

    .line 1234
    .line 1235
    check-cast v12, Laefu;

    .line 1236
    .line 1237
    invoke-static {v12}, Laefp;->b(Laefu;)I

    .line 1238
    .line 1239
    .line 1240
    move-result v12

    .line 1241
    goto :goto_10

    .line 1242
    :cond_e
    check-cast v12, Ljava/lang/String;

    .line 1243
    .line 1244
    invoke-static {v12}, Laefp;->i(Ljava/lang/String;)I

    .line 1245
    .line 1246
    .line 1247
    move-result v12

    .line 1248
    :goto_10
    add-int/2addr v10, v12

    .line 1249
    add-int/lit8 v11, v11, 0x1

    .line 1250
    .line 1251
    goto :goto_f

    .line 1252
    :cond_f
    :goto_11
    add-int/2addr v9, v10

    .line 1253
    goto/16 :goto_19

    .line 1254
    .line 1255
    :pswitch_2b
    invoke-virtual {v6, v1, v13, v14}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 1256
    .line 1257
    .line 1258
    move-result-object v5

    .line 1259
    check-cast v5, Ljava/util/List;

    .line 1260
    .line 1261
    sget-object v8, Laehm;->a:Laehu;

    .line 1262
    .line 1263
    invoke-interface {v5}, Ljava/util/List;->size()I

    .line 1264
    .line 1265
    .line 1266
    move-result v5

    .line 1267
    if-eqz v5, :cond_10

    .line 1268
    .line 1269
    shl-int/lit8 v12, v12, 0x3

    .line 1270
    .line 1271
    invoke-static {v12}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 1272
    .line 1273
    .line 1274
    move-result v8

    .line 1275
    mul-int/lit8 v8, v8, 0x9

    .line 1276
    .line 1277
    rsub-int v8, v8, 0x160

    .line 1278
    .line 1279
    ushr-int/lit8 v8, v8, 0x6

    .line 1280
    .line 1281
    add-int/2addr v8, v15

    .line 1282
    mul-int/2addr v5, v8

    .line 1283
    goto/16 :goto_15

    .line 1284
    .line 1285
    :pswitch_2c
    invoke-virtual {v6, v1, v13, v14}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 1286
    .line 1287
    .line 1288
    move-result-object v5

    .line 1289
    check-cast v5, Ljava/util/List;

    .line 1290
    .line 1291
    invoke-static {v12, v5}, Laehm;->h(ILjava/util/List;)I

    .line 1292
    .line 1293
    .line 1294
    move-result v5

    .line 1295
    goto/16 :goto_15

    .line 1296
    .line 1297
    :pswitch_2d
    invoke-virtual {v6, v1, v13, v14}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 1298
    .line 1299
    .line 1300
    move-result-object v5

    .line 1301
    check-cast v5, Ljava/util/List;

    .line 1302
    .line 1303
    invoke-static {v12, v5}, Laehm;->i(ILjava/util/List;)I

    .line 1304
    .line 1305
    .line 1306
    move-result v5

    .line 1307
    goto/16 :goto_15

    .line 1308
    .line 1309
    :pswitch_2e
    invoke-virtual {v6, v1, v13, v14}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 1310
    .line 1311
    .line 1312
    move-result-object v5

    .line 1313
    check-cast v5, Ljava/util/List;

    .line 1314
    .line 1315
    sget-object v8, Laehm;->a:Laehu;

    .line 1316
    .line 1317
    invoke-interface {v5}, Ljava/util/List;->size()I

    .line 1318
    .line 1319
    .line 1320
    move-result v8

    .line 1321
    if-eqz v8, :cond_10

    .line 1322
    .line 1323
    shl-int/lit8 v12, v12, 0x3

    .line 1324
    .line 1325
    invoke-static {v5}, Laehm;->j(Ljava/util/List;)I

    .line 1326
    .line 1327
    .line 1328
    move-result v5

    .line 1329
    invoke-static {v12}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 1330
    .line 1331
    .line 1332
    move-result v10

    .line 1333
    goto :goto_12

    .line 1334
    :pswitch_2f
    invoke-virtual {v6, v1, v13, v14}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 1335
    .line 1336
    .line 1337
    move-result-object v5

    .line 1338
    check-cast v5, Ljava/util/List;

    .line 1339
    .line 1340
    sget-object v8, Laehm;->a:Laehu;

    .line 1341
    .line 1342
    invoke-interface {v5}, Ljava/util/List;->size()I

    .line 1343
    .line 1344
    .line 1345
    move-result v8

    .line 1346
    if-nez v8, :cond_11

    .line 1347
    .line 1348
    :cond_10
    move v5, v7

    .line 1349
    goto/16 :goto_15

    .line 1350
    .line 1351
    :cond_11
    shl-int/lit8 v12, v12, 0x3

    .line 1352
    .line 1353
    invoke-static {v5}, Laehm;->k(Ljava/util/List;)I

    .line 1354
    .line 1355
    .line 1356
    move-result v5

    .line 1357
    invoke-static {v12}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 1358
    .line 1359
    .line 1360
    move-result v10

    .line 1361
    :goto_12
    mul-int/lit8 v10, v10, 0x9

    .line 1362
    .line 1363
    rsub-int v10, v10, 0x160

    .line 1364
    .line 1365
    ushr-int/lit8 v10, v10, 0x6

    .line 1366
    .line 1367
    mul-int/2addr v8, v10

    .line 1368
    add-int/2addr v5, v8

    .line 1369
    goto/16 :goto_15

    .line 1370
    .line 1371
    :pswitch_30
    invoke-virtual {v6, v1, v13, v14}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 1372
    .line 1373
    .line 1374
    move-result-object v5

    .line 1375
    check-cast v5, Ljava/util/List;

    .line 1376
    .line 1377
    sget-object v8, Laehm;->a:Laehu;

    .line 1378
    .line 1379
    invoke-interface {v5}, Ljava/util/List;->size()I

    .line 1380
    .line 1381
    .line 1382
    move-result v8

    .line 1383
    if-nez v8, :cond_13

    .line 1384
    .line 1385
    :cond_12
    move v8, v7

    .line 1386
    goto :goto_14

    .line 1387
    :cond_13
    shl-int/lit8 v12, v12, 0x3

    .line 1388
    .line 1389
    invoke-static {v5}, Laehm;->k(Ljava/util/List;)I

    .line 1390
    .line 1391
    .line 1392
    move-result v8

    .line 1393
    invoke-interface {v5}, Ljava/util/List;->size()I

    .line 1394
    .line 1395
    .line 1396
    move-result v5

    .line 1397
    invoke-static {v12}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 1398
    .line 1399
    .line 1400
    move-result v10

    .line 1401
    mul-int/lit8 v10, v10, 0x9

    .line 1402
    .line 1403
    rsub-int v10, v10, 0x160

    .line 1404
    .line 1405
    ushr-int/lit8 v10, v10, 0x6

    .line 1406
    .line 1407
    mul-int/2addr v5, v10

    .line 1408
    :goto_13
    add-int/2addr v8, v5

    .line 1409
    :cond_14
    :goto_14
    add-int/2addr v9, v8

    .line 1410
    goto/16 :goto_19

    .line 1411
    .line 1412
    :pswitch_31
    invoke-virtual {v6, v1, v13, v14}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 1413
    .line 1414
    .line 1415
    move-result-object v5

    .line 1416
    check-cast v5, Ljava/util/List;

    .line 1417
    .line 1418
    invoke-static {v12, v5}, Laehm;->h(ILjava/util/List;)I

    .line 1419
    .line 1420
    .line 1421
    move-result v5

    .line 1422
    goto/16 :goto_15

    .line 1423
    .line 1424
    :pswitch_32
    invoke-virtual {v6, v1, v13, v14}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 1425
    .line 1426
    .line 1427
    move-result-object v5

    .line 1428
    check-cast v5, Ljava/util/List;

    .line 1429
    .line 1430
    invoke-static {v12, v5}, Laehm;->i(ILjava/util/List;)I

    .line 1431
    .line 1432
    .line 1433
    move-result v5

    .line 1434
    goto/16 :goto_15

    .line 1435
    .line 1436
    :pswitch_33
    invoke-direct/range {v0 .. v5}, Laehf;->E(Ljava/lang/Object;IIII)Z

    .line 1437
    .line 1438
    .line 1439
    move-result v5

    .line 1440
    if-eqz v5, :cond_17

    .line 1441
    .line 1442
    invoke-virtual {v6, v1, v13, v14}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 1443
    .line 1444
    .line 1445
    move-result-object v5

    .line 1446
    check-cast v5, Laehc;

    .line 1447
    .line 1448
    invoke-direct {v0, v2}, Laehf;->t(I)Laehl;

    .line 1449
    .line 1450
    .line 1451
    move-result-object v8

    .line 1452
    invoke-static {v12, v5, v8}, Laehm;->a(ILaehc;Laehl;)I

    .line 1453
    .line 1454
    .line 1455
    move-result v5

    .line 1456
    goto/16 :goto_15

    .line 1457
    .line 1458
    :pswitch_34
    invoke-direct/range {v0 .. v5}, Laehf;->E(Ljava/lang/Object;IIII)Z

    .line 1459
    .line 1460
    .line 1461
    move-result v5

    .line 1462
    if-eqz v5, :cond_16

    .line 1463
    .line 1464
    invoke-virtual {v6, v1, v13, v14}, Lsun/misc/Unsafe;->getLong(Ljava/lang/Object;J)J

    .line 1465
    .line 1466
    .line 1467
    move-result-wide v10

    .line 1468
    invoke-static {v12, v10, v11}, Laefp;->g(IJ)I

    .line 1469
    .line 1470
    .line 1471
    move-result v0

    .line 1472
    goto/16 :goto_18

    .line 1473
    .line 1474
    :pswitch_35
    invoke-direct/range {v0 .. v5}, Laehf;->E(Ljava/lang/Object;IIII)Z

    .line 1475
    .line 1476
    .line 1477
    move-result v5

    .line 1478
    if-eqz v5, :cond_16

    .line 1479
    .line 1480
    invoke-virtual {v6, v1, v13, v14}, Lsun/misc/Unsafe;->getInt(Ljava/lang/Object;J)I

    .line 1481
    .line 1482
    .line 1483
    move-result v0

    .line 1484
    invoke-static {v12, v0}, La;->aN(II)I

    .line 1485
    .line 1486
    .line 1487
    move-result v0

    .line 1488
    goto/16 :goto_18

    .line 1489
    .line 1490
    :pswitch_36
    invoke-direct/range {v0 .. v5}, Laehf;->E(Ljava/lang/Object;IIII)Z

    .line 1491
    .line 1492
    .line 1493
    move-result v5

    .line 1494
    if-eqz v5, :cond_16

    .line 1495
    .line 1496
    shl-int/lit8 v12, v12, 0x3

    .line 1497
    .line 1498
    invoke-static {v12}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 1499
    .line 1500
    .line 1501
    move-result v0

    .line 1502
    goto/16 :goto_16

    .line 1503
    .line 1504
    :pswitch_37
    invoke-direct/range {v0 .. v5}, Laehf;->E(Ljava/lang/Object;IIII)Z

    .line 1505
    .line 1506
    .line 1507
    move-result v5

    .line 1508
    if-eqz v5, :cond_16

    .line 1509
    .line 1510
    shl-int/lit8 v12, v12, 0x3

    .line 1511
    .line 1512
    invoke-static {v12}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 1513
    .line 1514
    .line 1515
    move-result v0

    .line 1516
    goto/16 :goto_17

    .line 1517
    .line 1518
    :pswitch_38
    invoke-direct/range {v0 .. v5}, Laehf;->E(Ljava/lang/Object;IIII)Z

    .line 1519
    .line 1520
    .line 1521
    move-result v5

    .line 1522
    if-eqz v5, :cond_16

    .line 1523
    .line 1524
    invoke-virtual {v6, v1, v13, v14}, Lsun/misc/Unsafe;->getInt(Ljava/lang/Object;J)I

    .line 1525
    .line 1526
    .line 1527
    move-result v0

    .line 1528
    invoke-static {v12, v0}, Laefp;->c(II)I

    .line 1529
    .line 1530
    .line 1531
    move-result v0

    .line 1532
    goto/16 :goto_18

    .line 1533
    .line 1534
    :pswitch_39
    invoke-direct/range {v0 .. v5}, Laehf;->E(Ljava/lang/Object;IIII)Z

    .line 1535
    .line 1536
    .line 1537
    move-result v5

    .line 1538
    if-eqz v5, :cond_16

    .line 1539
    .line 1540
    invoke-virtual {v6, v1, v13, v14}, Lsun/misc/Unsafe;->getInt(Ljava/lang/Object;J)I

    .line 1541
    .line 1542
    .line 1543
    move-result v0

    .line 1544
    invoke-static {v12, v0}, Laefp;->j(II)I

    .line 1545
    .line 1546
    .line 1547
    move-result v0

    .line 1548
    goto/16 :goto_18

    .line 1549
    .line 1550
    :pswitch_3a
    invoke-direct/range {v0 .. v5}, Laehf;->E(Ljava/lang/Object;IIII)Z

    .line 1551
    .line 1552
    .line 1553
    move-result v5

    .line 1554
    if-eqz v5, :cond_16

    .line 1555
    .line 1556
    invoke-virtual {v6, v1, v13, v14}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 1557
    .line 1558
    .line 1559
    move-result-object v0

    .line 1560
    check-cast v0, Laefu;

    .line 1561
    .line 1562
    invoke-static {v12, v0}, Laefp;->a(ILaefu;)I

    .line 1563
    .line 1564
    .line 1565
    move-result v0

    .line 1566
    goto/16 :goto_18

    .line 1567
    .line 1568
    :pswitch_3b
    invoke-direct/range {v0 .. v5}, Laehf;->E(Ljava/lang/Object;IIII)Z

    .line 1569
    .line 1570
    .line 1571
    move-result v5

    .line 1572
    if-eqz v5, :cond_17

    .line 1573
    .line 1574
    invoke-virtual {v6, v1, v13, v14}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 1575
    .line 1576
    .line 1577
    move-result-object v5

    .line 1578
    invoke-direct {v0, v2}, Laehf;->t(I)Laehl;

    .line 1579
    .line 1580
    .line 1581
    move-result-object v8

    .line 1582
    invoke-static {v12, v5, v8}, Laehm;->c(ILjava/lang/Object;Laehl;)I

    .line 1583
    .line 1584
    .line 1585
    move-result v5

    .line 1586
    :goto_15
    add-int/2addr v9, v5

    .line 1587
    goto/16 :goto_19

    .line 1588
    .line 1589
    :pswitch_3c
    invoke-direct/range {v0 .. v5}, Laehf;->E(Ljava/lang/Object;IIII)Z

    .line 1590
    .line 1591
    .line 1592
    move-result v5

    .line 1593
    if-eqz v5, :cond_16

    .line 1594
    .line 1595
    invoke-virtual {v6, v1, v13, v14}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 1596
    .line 1597
    .line 1598
    move-result-object v0

    .line 1599
    instance-of v5, v0, Laefu;

    .line 1600
    .line 1601
    if-eqz v5, :cond_15

    .line 1602
    .line 1603
    check-cast v0, Laefu;

    .line 1604
    .line 1605
    invoke-static {v12, v0}, Laefp;->a(ILaefu;)I

    .line 1606
    .line 1607
    .line 1608
    move-result v0

    .line 1609
    goto/16 :goto_18

    .line 1610
    .line 1611
    :cond_15
    check-cast v0, Ljava/lang/String;

    .line 1612
    .line 1613
    invoke-static {v12, v0}, Laefp;->h(ILjava/lang/String;)I

    .line 1614
    .line 1615
    .line 1616
    move-result v0

    .line 1617
    goto/16 :goto_18

    .line 1618
    .line 1619
    :pswitch_3d
    invoke-direct/range {v0 .. v5}, Laehf;->E(Ljava/lang/Object;IIII)Z

    .line 1620
    .line 1621
    .line 1622
    move-result v5

    .line 1623
    if-eqz v5, :cond_16

    .line 1624
    .line 1625
    shl-int/lit8 v12, v12, 0x3

    .line 1626
    .line 1627
    invoke-static {v12}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 1628
    .line 1629
    .line 1630
    move-result v0

    .line 1631
    mul-int/lit8 v0, v0, 0x9

    .line 1632
    .line 1633
    rsub-int v0, v0, 0x160

    .line 1634
    .line 1635
    ushr-int/lit8 v0, v0, 0x6

    .line 1636
    .line 1637
    add-int/2addr v0, v15

    .line 1638
    goto :goto_18

    .line 1639
    :pswitch_3e
    invoke-direct/range {v0 .. v5}, Laehf;->E(Ljava/lang/Object;IIII)Z

    .line 1640
    .line 1641
    .line 1642
    move-result v5

    .line 1643
    if-eqz v5, :cond_16

    .line 1644
    .line 1645
    shl-int/lit8 v12, v12, 0x3

    .line 1646
    .line 1647
    invoke-static {v12}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 1648
    .line 1649
    .line 1650
    move-result v0

    .line 1651
    goto :goto_17

    .line 1652
    :pswitch_3f
    invoke-direct/range {v0 .. v5}, Laehf;->E(Ljava/lang/Object;IIII)Z

    .line 1653
    .line 1654
    .line 1655
    move-result v5

    .line 1656
    if-eqz v5, :cond_16

    .line 1657
    .line 1658
    shl-int/lit8 v12, v12, 0x3

    .line 1659
    .line 1660
    invoke-static {v12}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 1661
    .line 1662
    .line 1663
    move-result v0

    .line 1664
    :goto_16
    mul-int/lit8 v0, v0, 0x9

    .line 1665
    .line 1666
    rsub-int v0, v0, 0x160

    .line 1667
    .line 1668
    ushr-int/lit8 v0, v0, 0x6

    .line 1669
    .line 1670
    add-int/lit8 v0, v0, 0x8

    .line 1671
    .line 1672
    goto :goto_18

    .line 1673
    :pswitch_40
    invoke-direct/range {v0 .. v5}, Laehf;->E(Ljava/lang/Object;IIII)Z

    .line 1674
    .line 1675
    .line 1676
    move-result v5

    .line 1677
    if-eqz v5, :cond_16

    .line 1678
    .line 1679
    invoke-virtual {v6, v1, v13, v14}, Lsun/misc/Unsafe;->getInt(Ljava/lang/Object;J)I

    .line 1680
    .line 1681
    .line 1682
    move-result v0

    .line 1683
    invoke-static {v12, v0}, Laefp;->d(II)I

    .line 1684
    .line 1685
    .line 1686
    move-result v0

    .line 1687
    goto :goto_18

    .line 1688
    :pswitch_41
    invoke-direct/range {v0 .. v5}, Laehf;->E(Ljava/lang/Object;IIII)Z

    .line 1689
    .line 1690
    .line 1691
    move-result v5

    .line 1692
    if-eqz v5, :cond_16

    .line 1693
    .line 1694
    invoke-virtual {v6, v1, v13, v14}, Lsun/misc/Unsafe;->getLong(Ljava/lang/Object;J)J

    .line 1695
    .line 1696
    .line 1697
    move-result-wide v10

    .line 1698
    invoke-static {v12, v10, v11}, Laefp;->k(IJ)I

    .line 1699
    .line 1700
    .line 1701
    move-result v0

    .line 1702
    goto :goto_18

    .line 1703
    :pswitch_42
    invoke-direct/range {v0 .. v5}, Laehf;->E(Ljava/lang/Object;IIII)Z

    .line 1704
    .line 1705
    .line 1706
    move-result v5

    .line 1707
    if-eqz v5, :cond_16

    .line 1708
    .line 1709
    invoke-virtual {v6, v1, v13, v14}, Lsun/misc/Unsafe;->getLong(Ljava/lang/Object;J)J

    .line 1710
    .line 1711
    .line 1712
    move-result-wide v10

    .line 1713
    invoke-static {v12, v10, v11}, Laefp;->f(IJ)I

    .line 1714
    .line 1715
    .line 1716
    move-result v0

    .line 1717
    goto :goto_18

    .line 1718
    :pswitch_43
    invoke-direct/range {v0 .. v5}, Laehf;->E(Ljava/lang/Object;IIII)Z

    .line 1719
    .line 1720
    .line 1721
    move-result v5

    .line 1722
    if-eqz v5, :cond_16

    .line 1723
    .line 1724
    shl-int/lit8 v12, v12, 0x3

    .line 1725
    .line 1726
    invoke-static {v12}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 1727
    .line 1728
    .line 1729
    move-result v0

    .line 1730
    :goto_17
    mul-int/lit8 v0, v0, 0x9

    .line 1731
    .line 1732
    rsub-int v0, v0, 0x160

    .line 1733
    .line 1734
    ushr-int/lit8 v0, v0, 0x6

    .line 1735
    .line 1736
    add-int/lit8 v0, v0, 0x4

    .line 1737
    .line 1738
    :goto_18
    add-int/2addr v9, v0

    .line 1739
    :cond_16
    move-object/from16 v0, p0

    .line 1740
    .line 1741
    goto :goto_19

    .line 1742
    :pswitch_44
    invoke-direct/range {v0 .. v5}, Laehf;->E(Ljava/lang/Object;IIII)Z

    .line 1743
    .line 1744
    .line 1745
    move-result v5

    .line 1746
    if-eqz v5, :cond_17

    .line 1747
    .line 1748
    shl-int/lit8 v12, v12, 0x3

    .line 1749
    .line 1750
    invoke-static {v12}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 1751
    .line 1752
    .line 1753
    move-result v1

    .line 1754
    mul-int/lit8 v1, v1, 0x9

    .line 1755
    .line 1756
    rsub-int v1, v1, 0x160

    .line 1757
    .line 1758
    ushr-int/lit8 v1, v1, 0x6

    .line 1759
    .line 1760
    add-int/lit8 v1, v1, 0x8

    .line 1761
    .line 1762
    add-int/2addr v9, v1

    .line 1763
    :cond_17
    :goto_19
    add-int/lit8 v2, v2, 0x3

    .line 1764
    .line 1765
    move-object/from16 v1, p1

    .line 1766
    .line 1767
    const v8, 0xfffff

    .line 1768
    .line 1769
    .line 1770
    goto/16 :goto_0

    .line 1771
    .line 1772
    :cond_18
    invoke-static/range {p1 .. p1}, Laehu;->c(Ljava/lang/Object;)Laehv;

    .line 1773
    .line 1774
    .line 1775
    move-result-object v1

    .line 1776
    invoke-virtual {v1}, Laehv;->a()I

    .line 1777
    .line 1778
    .line 1779
    move-result v1

    .line 1780
    add-int/2addr v9, v1

    .line 1781
    iget-boolean v0, v0, Laehf;->h:Z

    .line 1782
    .line 1783
    if-eqz v0, :cond_19

    .line 1784
    .line 1785
    invoke-static/range {p1 .. p1}, Laegz;->g(Ljava/lang/Object;)Laegf;

    .line 1786
    .line 1787
    .line 1788
    move-result-object v0

    .line 1789
    iget-object v0, v0, Laegf;->b:Laehq;

    .line 1790
    .line 1791
    invoke-virtual {v0}, Laehq;->size()I

    .line 1792
    .line 1793
    .line 1794
    move-result v1

    .line 1795
    if-lez v1, :cond_19

    .line 1796
    .line 1797
    invoke-virtual {v0, v7}, Laehq;->a(I)Ljava/util/Map$Entry;

    .line 1798
    .line 1799
    .line 1800
    move-result-object v0

    .line 1801
    check-cast v0, Laehn;

    .line 1802
    .line 1803
    iget-object v1, v0, Laehn;->c:Laegk;

    .line 1804
    .line 1805
    iget-object v0, v0, Laehn;->a:Ljava/lang/Object;

    .line 1806
    .line 1807
    const/4 v0, 0x0

    .line 1808
    throw v0

    .line 1809
    :cond_19
    return v9

    .line 1810
    nop

    .line 1811
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_44
        :pswitch_43
        :pswitch_42
        :pswitch_41
        :pswitch_40
        :pswitch_3f
        :pswitch_3e
        :pswitch_3d
        :pswitch_3c
        :pswitch_3b
        :pswitch_3a
        :pswitch_39
        :pswitch_38
        :pswitch_37
        :pswitch_36
        :pswitch_35
        :pswitch_34
        :pswitch_33
        :pswitch_32
        :pswitch_31
        :pswitch_30
        :pswitch_2f
        :pswitch_2e
        :pswitch_2d
        :pswitch_2c
        :pswitch_2b
        :pswitch_2a
        :pswitch_29
        :pswitch_28
        :pswitch_27
        :pswitch_26
        :pswitch_25
        :pswitch_24
        :pswitch_23
        :pswitch_22
        :pswitch_21
        :pswitch_20
        :pswitch_1f
        :pswitch_1e
        :pswitch_1d
        :pswitch_1c
        :pswitch_1b
        :pswitch_1a
        :pswitch_19
        :pswitch_18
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

.method public final b(Ljava/lang/Object;)I
    .locals 7

    .line 1
    const/4 v0, 0x0

    .line 2
    move v1, v0

    .line 3
    move v2, v1

    .line 4
    :goto_0
    iget-object v3, p0, Laehf;->c:[I

    .line 5
    .line 6
    array-length v3, v3

    .line 7
    if-ge v1, v3, :cond_3

    .line 8
    .line 9
    invoke-direct {p0, v1}, Laehf;->n(I)I

    .line 10
    .line 11
    .line 12
    move-result v3

    .line 13
    ushr-int/lit8 v4, v3, 0x14

    .line 14
    .line 15
    and-int/lit16 v4, v4, 0xff

    .line 16
    .line 17
    const/16 v5, 0x32

    .line 18
    .line 19
    if-le v4, v5, :cond_0

    .line 20
    .line 21
    const/16 v5, 0x45

    .line 22
    .line 23
    if-lt v4, v5, :cond_2

    .line 24
    .line 25
    :cond_0
    invoke-static {v3}, Laehf;->o(I)J

    .line 26
    .line 27
    .line 28
    move-result-wide v5

    .line 29
    const/16 v3, 0x25

    .line 30
    .line 31
    packed-switch v4, :pswitch_data_0

    .line 32
    .line 33
    .line 34
    goto/16 :goto_2

    .line 35
    .line 36
    :pswitch_0
    mul-int/lit8 v2, v2, 0x35

    .line 37
    .line 38
    invoke-static {p1, v5, v6}, Laeia;->f(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 39
    .line 40
    .line 41
    move-result-object v3

    .line 42
    invoke-virtual {v3}, Ljava/lang/Object;->hashCode()I

    .line 43
    .line 44
    .line 45
    move-result v3

    .line 46
    goto/16 :goto_1

    .line 47
    .line 48
    :pswitch_1
    mul-int/lit8 v2, v2, 0x35

    .line 49
    .line 50
    invoke-static {p1, v5, v6}, Laeia;->f(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 51
    .line 52
    .line 53
    move-result-object v3

    .line 54
    invoke-virtual {v3}, Ljava/lang/Object;->hashCode()I

    .line 55
    .line 56
    .line 57
    move-result v3

    .line 58
    goto/16 :goto_1

    .line 59
    .line 60
    :pswitch_2
    mul-int/lit8 v2, v2, 0x35

    .line 61
    .line 62
    invoke-static {p1, v5, v6}, Laeia;->f(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 63
    .line 64
    .line 65
    move-result-object v4

    .line 66
    if-eqz v4, :cond_1

    .line 67
    .line 68
    invoke-virtual {v4}, Ljava/lang/Object;->hashCode()I

    .line 69
    .line 70
    .line 71
    move-result v3

    .line 72
    goto/16 :goto_1

    .line 73
    .line 74
    :pswitch_3
    mul-int/lit8 v2, v2, 0x35

    .line 75
    .line 76
    invoke-static {p1, v5, v6}, Laeia;->d(Ljava/lang/Object;J)J

    .line 77
    .line 78
    .line 79
    move-result-wide v3

    .line 80
    sget-object v5, Laegp;->a:[B

    .line 81
    .line 82
    invoke-static {v3, v4}, La;->j(J)I

    .line 83
    .line 84
    .line 85
    move-result v3

    .line 86
    goto/16 :goto_1

    .line 87
    .line 88
    :pswitch_4
    mul-int/lit8 v2, v2, 0x35

    .line 89
    .line 90
    invoke-static {p1, v5, v6}, Laeia;->c(Ljava/lang/Object;J)I

    .line 91
    .line 92
    .line 93
    move-result v3

    .line 94
    goto/16 :goto_1

    .line 95
    .line 96
    :pswitch_5
    mul-int/lit8 v2, v2, 0x35

    .line 97
    .line 98
    invoke-static {p1, v5, v6}, Laeia;->d(Ljava/lang/Object;J)J

    .line 99
    .line 100
    .line 101
    move-result-wide v3

    .line 102
    sget-object v5, Laegp;->a:[B

    .line 103
    .line 104
    invoke-static {v3, v4}, La;->j(J)I

    .line 105
    .line 106
    .line 107
    move-result v3

    .line 108
    goto/16 :goto_1

    .line 109
    .line 110
    :pswitch_6
    mul-int/lit8 v2, v2, 0x35

    .line 111
    .line 112
    invoke-static {p1, v5, v6}, Laeia;->c(Ljava/lang/Object;J)I

    .line 113
    .line 114
    .line 115
    move-result v3

    .line 116
    goto/16 :goto_1

    .line 117
    .line 118
    :pswitch_7
    mul-int/lit8 v2, v2, 0x35

    .line 119
    .line 120
    invoke-static {p1, v5, v6}, Laeia;->c(Ljava/lang/Object;J)I

    .line 121
    .line 122
    .line 123
    move-result v3

    .line 124
    goto/16 :goto_1

    .line 125
    .line 126
    :pswitch_8
    mul-int/lit8 v2, v2, 0x35

    .line 127
    .line 128
    invoke-static {p1, v5, v6}, Laeia;->c(Ljava/lang/Object;J)I

    .line 129
    .line 130
    .line 131
    move-result v3

    .line 132
    goto/16 :goto_1

    .line 133
    .line 134
    :pswitch_9
    mul-int/lit8 v2, v2, 0x35

    .line 135
    .line 136
    invoke-static {p1, v5, v6}, Laeia;->f(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 137
    .line 138
    .line 139
    move-result-object v3

    .line 140
    invoke-virtual {v3}, Ljava/lang/Object;->hashCode()I

    .line 141
    .line 142
    .line 143
    move-result v3

    .line 144
    goto/16 :goto_1

    .line 145
    .line 146
    :pswitch_a
    mul-int/lit8 v2, v2, 0x35

    .line 147
    .line 148
    invoke-static {p1, v5, v6}, Laeia;->f(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 149
    .line 150
    .line 151
    move-result-object v4

    .line 152
    if-eqz v4, :cond_1

    .line 153
    .line 154
    invoke-virtual {v4}, Ljava/lang/Object;->hashCode()I

    .line 155
    .line 156
    .line 157
    move-result v3

    .line 158
    goto :goto_1

    .line 159
    :pswitch_b
    mul-int/lit8 v2, v2, 0x35

    .line 160
    .line 161
    invoke-static {p1, v5, v6}, Laeia;->f(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 162
    .line 163
    .line 164
    move-result-object v3

    .line 165
    check-cast v3, Ljava/lang/String;

    .line 166
    .line 167
    invoke-virtual {v3}, Ljava/lang/String;->hashCode()I

    .line 168
    .line 169
    .line 170
    move-result v3

    .line 171
    goto :goto_1

    .line 172
    :pswitch_c
    mul-int/lit8 v2, v2, 0x35

    .line 173
    .line 174
    invoke-static {p1, v5, v6}, Laeia;->q(Ljava/lang/Object;J)Z

    .line 175
    .line 176
    .line 177
    move-result v3

    .line 178
    sget-object v4, Laegp;->a:[B

    .line 179
    .line 180
    invoke-static {v3}, La;->i(Z)I

    .line 181
    .line 182
    .line 183
    move-result v3

    .line 184
    goto :goto_1

    .line 185
    :pswitch_d
    mul-int/lit8 v2, v2, 0x35

    .line 186
    .line 187
    invoke-static {p1, v5, v6}, Laeia;->c(Ljava/lang/Object;J)I

    .line 188
    .line 189
    .line 190
    move-result v3

    .line 191
    goto :goto_1

    .line 192
    :pswitch_e
    mul-int/lit8 v2, v2, 0x35

    .line 193
    .line 194
    invoke-static {p1, v5, v6}, Laeia;->d(Ljava/lang/Object;J)J

    .line 195
    .line 196
    .line 197
    move-result-wide v3

    .line 198
    sget-object v5, Laegp;->a:[B

    .line 199
    .line 200
    invoke-static {v3, v4}, La;->j(J)I

    .line 201
    .line 202
    .line 203
    move-result v3

    .line 204
    goto :goto_1

    .line 205
    :pswitch_f
    mul-int/lit8 v2, v2, 0x35

    .line 206
    .line 207
    invoke-static {p1, v5, v6}, Laeia;->c(Ljava/lang/Object;J)I

    .line 208
    .line 209
    .line 210
    move-result v3

    .line 211
    goto :goto_1

    .line 212
    :pswitch_10
    mul-int/lit8 v2, v2, 0x35

    .line 213
    .line 214
    invoke-static {p1, v5, v6}, Laeia;->d(Ljava/lang/Object;J)J

    .line 215
    .line 216
    .line 217
    move-result-wide v3

    .line 218
    sget-object v5, Laegp;->a:[B

    .line 219
    .line 220
    invoke-static {v3, v4}, La;->j(J)I

    .line 221
    .line 222
    .line 223
    move-result v3

    .line 224
    goto :goto_1

    .line 225
    :pswitch_11
    mul-int/lit8 v2, v2, 0x35

    .line 226
    .line 227
    invoke-static {p1, v5, v6}, Laeia;->d(Ljava/lang/Object;J)J

    .line 228
    .line 229
    .line 230
    move-result-wide v3

    .line 231
    sget-object v5, Laegp;->a:[B

    .line 232
    .line 233
    invoke-static {v3, v4}, La;->j(J)I

    .line 234
    .line 235
    .line 236
    move-result v3

    .line 237
    goto :goto_1

    .line 238
    :pswitch_12
    mul-int/lit8 v2, v2, 0x35

    .line 239
    .line 240
    invoke-static {p1, v5, v6}, Laeia;->b(Ljava/lang/Object;J)F

    .line 241
    .line 242
    .line 243
    move-result v3

    .line 244
    invoke-static {v3}, Ljava/lang/Float;->floatToIntBits(F)I

    .line 245
    .line 246
    .line 247
    move-result v3

    .line 248
    goto :goto_1

    .line 249
    :pswitch_13
    mul-int/lit8 v2, v2, 0x35

    .line 250
    .line 251
    invoke-static {p1, v5, v6}, Laeia;->a(Ljava/lang/Object;J)D

    .line 252
    .line 253
    .line 254
    move-result-wide v3

    .line 255
    invoke-static {v3, v4}, Ljava/lang/Double;->doubleToLongBits(D)J

    .line 256
    .line 257
    .line 258
    move-result-wide v3

    .line 259
    sget-object v5, Laegp;->a:[B

    .line 260
    .line 261
    invoke-static {v3, v4}, La;->j(J)I

    .line 262
    .line 263
    .line 264
    move-result v3

    .line 265
    :cond_1
    :goto_1
    add-int/2addr v2, v3

    .line 266
    :cond_2
    :goto_2
    add-int/lit8 v1, v1, 0x3

    .line 267
    .line 268
    goto/16 :goto_0

    .line 269
    .line 270
    :cond_3
    iget v1, p0, Laehf;->l:I

    .line 271
    .line 272
    :goto_3
    iget-object v3, p0, Laehf;->j:[I

    .line 273
    .line 274
    array-length v4, v3

    .line 275
    if-ge v1, v4, :cond_5

    .line 276
    .line 277
    aget v3, v3, v1

    .line 278
    .line 279
    invoke-direct {p0, p1, v0, v3}, Laehf;->I(Ljava/lang/Object;II)Z

    .line 280
    .line 281
    .line 282
    move-result v4

    .line 283
    if-nez v4, :cond_4

    .line 284
    .line 285
    mul-int/lit8 v2, v2, 0x35

    .line 286
    .line 287
    invoke-direct {p0, v3}, Laehf;->n(I)I

    .line 288
    .line 289
    .line 290
    move-result v3

    .line 291
    invoke-static {v3}, Laehf;->o(I)J

    .line 292
    .line 293
    .line 294
    move-result-wide v3

    .line 295
    invoke-static {p1, v3, v4}, Laeia;->f(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 296
    .line 297
    .line 298
    move-result-object v3

    .line 299
    invoke-virtual {v3}, Ljava/lang/Object;->hashCode()I

    .line 300
    .line 301
    .line 302
    move-result v3

    .line 303
    add-int/2addr v2, v3

    .line 304
    :cond_4
    add-int/lit8 v1, v1, 0x1

    .line 305
    .line 306
    goto :goto_3

    .line 307
    :cond_5
    mul-int/lit8 v2, v2, 0x35

    .line 308
    .line 309
    invoke-static {p1}, Laehu;->c(Ljava/lang/Object;)Laehv;

    .line 310
    .line 311
    .line 312
    move-result-object v0

    .line 313
    invoke-virtual {v0}, Ljava/lang/Object;->hashCode()I

    .line 314
    .line 315
    .line 316
    move-result v0

    .line 317
    add-int/2addr v2, v0

    .line 318
    iget-boolean p0, p0, Laehf;->h:Z

    .line 319
    .line 320
    if-eqz p0, :cond_6

    .line 321
    .line 322
    mul-int/lit8 v2, v2, 0x35

    .line 323
    .line 324
    invoke-static {p1}, Laegz;->g(Ljava/lang/Object;)Laegf;

    .line 325
    .line 326
    .line 327
    move-result-object p0

    .line 328
    invoke-virtual {p0}, Laegf;->hashCode()I

    .line 329
    .line 330
    .line 331
    move-result p0

    .line 332
    add-int/2addr v2, p0

    .line 333
    :cond_6
    return v2

    .line 334
    nop

    .line 335
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_13
        :pswitch_12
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
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method

.method public final c()Ljava/lang/Object;
    .locals 0

    .line 1
    iget-object p0, p0, Laehf;->g:Laehc;

    .line 2
    .line 3
    check-cast p0, Laegl;

    .line 4
    .line 5
    invoke-virtual {p0}, Laegl;->l()Laegl;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    return-object p0
.end method

.method public final e(Ljava/lang/Object;)V
    .locals 7

    .line 1
    invoke-static {p1}, Laehf;->G(Ljava/lang/Object;)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_5

    .line 6
    .line 7
    instance-of v0, p1, Laegl;

    .line 8
    .line 9
    const/4 v1, 0x0

    .line 10
    if-eqz v0, :cond_0

    .line 11
    .line 12
    move-object v0, p1

    .line 13
    check-cast v0, Laegl;

    .line 14
    .line 15
    const v2, 0x7fffffff

    .line 16
    .line 17
    .line 18
    invoke-virtual {v0, v2}, Laegl;->q(I)V

    .line 19
    .line 20
    .line 21
    iput v1, v0, Laegl;->memoizedHashCode:I

    .line 22
    .line 23
    invoke-virtual {v0}, Laegl;->o()V

    .line 24
    .line 25
    .line 26
    :cond_0
    iget-object v0, p0, Laehf;->c:[I

    .line 27
    .line 28
    :goto_0
    array-length v2, v0

    .line 29
    if-ge v1, v2, :cond_4

    .line 30
    .line 31
    invoke-direct {p0, v1}, Laehf;->n(I)I

    .line 32
    .line 33
    .line 34
    move-result v2

    .line 35
    const v3, 0xfffff

    .line 36
    .line 37
    .line 38
    and-int/2addr v3, v2

    .line 39
    ushr-int/lit8 v2, v2, 0x14

    .line 40
    .line 41
    and-int/lit16 v2, v2, 0xff

    .line 42
    .line 43
    int-to-long v3, v3

    .line 44
    const/16 v5, 0x9

    .line 45
    .line 46
    if-eq v2, v5, :cond_2

    .line 47
    .line 48
    const/16 v5, 0x3c

    .line 49
    .line 50
    if-eq v2, v5, :cond_1

    .line 51
    .line 52
    const/16 v5, 0x44

    .line 53
    .line 54
    if-eq v2, v5, :cond_1

    .line 55
    .line 56
    packed-switch v2, :pswitch_data_0

    .line 57
    .line 58
    .line 59
    goto :goto_1

    .line 60
    :pswitch_0
    sget-object v2, Laehf;->b:Lsun/misc/Unsafe;

    .line 61
    .line 62
    invoke-virtual {v2, p1, v3, v4}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 63
    .line 64
    .line 65
    move-result-object v5

    .line 66
    if-eqz v5, :cond_3

    .line 67
    .line 68
    move-object v6, v5

    .line 69
    check-cast v6, Laegy;

    .line 70
    .line 71
    invoke-virtual {v6}, Laegy;->c()V

    .line 72
    .line 73
    .line 74
    invoke-virtual {v2, p1, v3, v4, v5}, Lsun/misc/Unsafe;->putObject(Ljava/lang/Object;JLjava/lang/Object;)V

    .line 75
    .line 76
    .line 77
    goto :goto_1

    .line 78
    :pswitch_1
    sget-object v2, Laeia;->a:Laehz;

    .line 79
    .line 80
    invoke-virtual {v2, p1, v3, v4}, Laehz;->i(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 81
    .line 82
    .line 83
    move-result-object v2

    .line 84
    check-cast v2, Laego;

    .line 85
    .line 86
    invoke-interface {v2}, Laego;->b()V

    .line 87
    .line 88
    .line 89
    goto :goto_1

    .line 90
    :cond_1
    invoke-direct {p0, v1}, Laehf;->k(I)I

    .line 91
    .line 92
    .line 93
    move-result v2

    .line 94
    invoke-direct {p0, p1, v2, v1}, Laehf;->I(Ljava/lang/Object;II)Z

    .line 95
    .line 96
    .line 97
    move-result v2

    .line 98
    if-eqz v2, :cond_3

    .line 99
    .line 100
    invoke-direct {p0, v1}, Laehf;->t(I)Laehl;

    .line 101
    .line 102
    .line 103
    move-result-object v2

    .line 104
    sget-object v5, Laehf;->b:Lsun/misc/Unsafe;

    .line 105
    .line 106
    invoke-virtual {v5, p1, v3, v4}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 107
    .line 108
    .line 109
    move-result-object v3

    .line 110
    invoke-interface {v2, v3}, Laehl;->e(Ljava/lang/Object;)V

    .line 111
    .line 112
    .line 113
    goto :goto_1

    .line 114
    :cond_2
    :pswitch_2
    invoke-direct {p0, p1, v1}, Laehf;->D(Ljava/lang/Object;I)Z

    .line 115
    .line 116
    .line 117
    move-result v2

    .line 118
    if-eqz v2, :cond_3

    .line 119
    .line 120
    invoke-direct {p0, v1}, Laehf;->t(I)Laehl;

    .line 121
    .line 122
    .line 123
    move-result-object v2

    .line 124
    sget-object v5, Laehf;->b:Lsun/misc/Unsafe;

    .line 125
    .line 126
    invoke-virtual {v5, p1, v3, v4}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 127
    .line 128
    .line 129
    move-result-object v3

    .line 130
    invoke-interface {v2, v3}, Laehl;->e(Ljava/lang/Object;)V

    .line 131
    .line 132
    .line 133
    :cond_3
    :goto_1
    add-int/lit8 v1, v1, 0x3

    .line 134
    .line 135
    goto :goto_0

    .line 136
    :cond_4
    move-object v0, p1

    .line 137
    check-cast v0, Laegl;

    .line 138
    .line 139
    iget-object v0, v0, Laegl;->unknownFields:Laehv;

    .line 140
    .line 141
    invoke-virtual {v0}, Laehv;->d()V

    .line 142
    .line 143
    .line 144
    iget-boolean p0, p0, Laehf;->h:Z

    .line 145
    .line 146
    if-eqz p0, :cond_5

    .line 147
    .line 148
    invoke-static {p1}, Laegz;->i(Ljava/lang/Object;)V

    .line 149
    .line 150
    .line 151
    :cond_5
    return-void

    .line 152
    nop

    .line 153
    :pswitch_data_0
    .packed-switch 0x11
        :pswitch_2
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method

.method public final f(Ljava/lang/Object;Ljava/lang/Object;)V
    .locals 8

    .line 1
    invoke-static {p1}, Laehf;->u(Ljava/lang/Object;)V

    .line 2
    .line 3
    .line 4
    invoke-static {p2}, Laegp;->b(Ljava/lang/Object;)V

    .line 5
    .line 6
    .line 7
    const/4 v0, 0x0

    .line 8
    :goto_0
    iget-object v1, p0, Laehf;->c:[I

    .line 9
    .line 10
    array-length v1, v1

    .line 11
    if-ge v0, v1, :cond_4

    .line 12
    .line 13
    invoke-direct {p0, v0}, Laehf;->n(I)I

    .line 14
    .line 15
    .line 16
    move-result v1

    .line 17
    invoke-static {v1}, Laehf;->o(I)J

    .line 18
    .line 19
    .line 20
    move-result-wide v2

    .line 21
    invoke-direct {p0, v0}, Laehf;->k(I)I

    .line 22
    .line 23
    .line 24
    move-result v4

    .line 25
    ushr-int/lit8 v1, v1, 0x14

    .line 26
    .line 27
    and-int/lit16 v1, v1, 0xff

    .line 28
    .line 29
    packed-switch v1, :pswitch_data_0

    .line 30
    .line 31
    .line 32
    goto/16 :goto_1

    .line 33
    .line 34
    :pswitch_0
    invoke-direct {p0, p1, p2, v0}, Laehf;->w(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 35
    .line 36
    .line 37
    goto/16 :goto_1

    .line 38
    .line 39
    :pswitch_1
    invoke-direct {p0, p2, v4, v0}, Laehf;->I(Ljava/lang/Object;II)Z

    .line 40
    .line 41
    .line 42
    move-result v1

    .line 43
    if-eqz v1, :cond_3

    .line 44
    .line 45
    invoke-static {p2, v2, v3}, Laeia;->f(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 46
    .line 47
    .line 48
    move-result-object v1

    .line 49
    invoke-static {p1, v2, v3, v1}, Laeia;->o(Ljava/lang/Object;JLjava/lang/Object;)V

    .line 50
    .line 51
    .line 52
    invoke-direct {p0, p1, v4, v0}, Laehf;->z(Ljava/lang/Object;II)V

    .line 53
    .line 54
    .line 55
    goto/16 :goto_1

    .line 56
    .line 57
    :pswitch_2
    invoke-direct {p0, p1, p2, v0}, Laehf;->w(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 58
    .line 59
    .line 60
    goto/16 :goto_1

    .line 61
    .line 62
    :pswitch_3
    invoke-direct {p0, p2, v4, v0}, Laehf;->I(Ljava/lang/Object;II)Z

    .line 63
    .line 64
    .line 65
    move-result v1

    .line 66
    if-eqz v1, :cond_3

    .line 67
    .line 68
    invoke-static {p2, v2, v3}, Laeia;->f(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 69
    .line 70
    .line 71
    move-result-object v1

    .line 72
    invoke-static {p1, v2, v3, v1}, Laeia;->o(Ljava/lang/Object;JLjava/lang/Object;)V

    .line 73
    .line 74
    .line 75
    invoke-direct {p0, p1, v4, v0}, Laehf;->z(Ljava/lang/Object;II)V

    .line 76
    .line 77
    .line 78
    goto/16 :goto_1

    .line 79
    .line 80
    :pswitch_4
    sget-object v1, Laehm;->a:Laehu;

    .line 81
    .line 82
    invoke-static {p1, v2, v3}, Laeia;->f(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 83
    .line 84
    .line 85
    move-result-object v1

    .line 86
    invoke-static {p2, v2, v3}, Laeia;->f(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 87
    .line 88
    .line 89
    move-result-object v4

    .line 90
    invoke-static {v1, v4}, Laegz;->c(Ljava/lang/Object;Ljava/lang/Object;)Laegy;

    .line 91
    .line 92
    .line 93
    move-result-object v1

    .line 94
    invoke-static {p1, v2, v3, v1}, Laeia;->o(Ljava/lang/Object;JLjava/lang/Object;)V

    .line 95
    .line 96
    .line 97
    goto/16 :goto_1

    .line 98
    .line 99
    :pswitch_5
    invoke-static {p1, v2, v3}, Laegz;->e(Ljava/lang/Object;J)Laego;

    .line 100
    .line 101
    .line 102
    move-result-object v1

    .line 103
    invoke-static {p2, v2, v3}, Laegz;->e(Ljava/lang/Object;J)Laego;

    .line 104
    .line 105
    .line 106
    move-result-object v4

    .line 107
    invoke-interface {v1}, Laego;->size()I

    .line 108
    .line 109
    .line 110
    move-result v5

    .line 111
    invoke-interface {v4}, Laego;->size()I

    .line 112
    .line 113
    .line 114
    move-result v6

    .line 115
    if-lez v5, :cond_1

    .line 116
    .line 117
    if-lez v6, :cond_1

    .line 118
    .line 119
    invoke-interface {v1}, Laego;->c()Z

    .line 120
    .line 121
    .line 122
    move-result v7

    .line 123
    if-nez v7, :cond_0

    .line 124
    .line 125
    add-int/2addr v6, v5

    .line 126
    invoke-interface {v1, v6}, Laego;->d(I)Laego;

    .line 127
    .line 128
    .line 129
    move-result-object v1

    .line 130
    :cond_0
    invoke-interface {v1, v4}, Laego;->addAll(Ljava/util/Collection;)Z

    .line 131
    .line 132
    .line 133
    :cond_1
    if-lez v5, :cond_2

    .line 134
    .line 135
    move-object v4, v1

    .line 136
    :cond_2
    invoke-static {p1, v2, v3, v4}, Laeia;->o(Ljava/lang/Object;JLjava/lang/Object;)V

    .line 137
    .line 138
    .line 139
    goto/16 :goto_1

    .line 140
    .line 141
    :pswitch_6
    invoke-direct {p0, p1, p2, v0}, Laehf;->v(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 142
    .line 143
    .line 144
    goto/16 :goto_1

    .line 145
    .line 146
    :pswitch_7
    invoke-direct {p0, p2, v0}, Laehf;->D(Ljava/lang/Object;I)Z

    .line 147
    .line 148
    .line 149
    move-result v1

    .line 150
    if-eqz v1, :cond_3

    .line 151
    .line 152
    invoke-static {p2, v2, v3}, Laeia;->d(Ljava/lang/Object;J)J

    .line 153
    .line 154
    .line 155
    move-result-wide v4

    .line 156
    invoke-static {p1, v2, v3, v4, v5}, Laeia;->n(Ljava/lang/Object;JJ)V

    .line 157
    .line 158
    .line 159
    invoke-direct {p0, p1, v0}, Laehf;->y(Ljava/lang/Object;I)V

    .line 160
    .line 161
    .line 162
    goto/16 :goto_1

    .line 163
    .line 164
    :pswitch_8
    invoke-direct {p0, p2, v0}, Laehf;->D(Ljava/lang/Object;I)Z

    .line 165
    .line 166
    .line 167
    move-result v1

    .line 168
    if-eqz v1, :cond_3

    .line 169
    .line 170
    invoke-static {p2, v2, v3}, Laeia;->c(Ljava/lang/Object;J)I

    .line 171
    .line 172
    .line 173
    move-result v1

    .line 174
    invoke-static {p1, v2, v3, v1}, Laeia;->m(Ljava/lang/Object;JI)V

    .line 175
    .line 176
    .line 177
    invoke-direct {p0, p1, v0}, Laehf;->y(Ljava/lang/Object;I)V

    .line 178
    .line 179
    .line 180
    goto/16 :goto_1

    .line 181
    .line 182
    :pswitch_9
    invoke-direct {p0, p2, v0}, Laehf;->D(Ljava/lang/Object;I)Z

    .line 183
    .line 184
    .line 185
    move-result v1

    .line 186
    if-eqz v1, :cond_3

    .line 187
    .line 188
    invoke-static {p2, v2, v3}, Laeia;->d(Ljava/lang/Object;J)J

    .line 189
    .line 190
    .line 191
    move-result-wide v4

    .line 192
    invoke-static {p1, v2, v3, v4, v5}, Laeia;->n(Ljava/lang/Object;JJ)V

    .line 193
    .line 194
    .line 195
    invoke-direct {p0, p1, v0}, Laehf;->y(Ljava/lang/Object;I)V

    .line 196
    .line 197
    .line 198
    goto/16 :goto_1

    .line 199
    .line 200
    :pswitch_a
    invoke-direct {p0, p2, v0}, Laehf;->D(Ljava/lang/Object;I)Z

    .line 201
    .line 202
    .line 203
    move-result v1

    .line 204
    if-eqz v1, :cond_3

    .line 205
    .line 206
    invoke-static {p2, v2, v3}, Laeia;->c(Ljava/lang/Object;J)I

    .line 207
    .line 208
    .line 209
    move-result v1

    .line 210
    invoke-static {p1, v2, v3, v1}, Laeia;->m(Ljava/lang/Object;JI)V

    .line 211
    .line 212
    .line 213
    invoke-direct {p0, p1, v0}, Laehf;->y(Ljava/lang/Object;I)V

    .line 214
    .line 215
    .line 216
    goto/16 :goto_1

    .line 217
    .line 218
    :pswitch_b
    invoke-direct {p0, p2, v0}, Laehf;->D(Ljava/lang/Object;I)Z

    .line 219
    .line 220
    .line 221
    move-result v1

    .line 222
    if-eqz v1, :cond_3

    .line 223
    .line 224
    invoke-static {p2, v2, v3}, Laeia;->c(Ljava/lang/Object;J)I

    .line 225
    .line 226
    .line 227
    move-result v1

    .line 228
    invoke-static {p1, v2, v3, v1}, Laeia;->m(Ljava/lang/Object;JI)V

    .line 229
    .line 230
    .line 231
    invoke-direct {p0, p1, v0}, Laehf;->y(Ljava/lang/Object;I)V

    .line 232
    .line 233
    .line 234
    goto/16 :goto_1

    .line 235
    .line 236
    :pswitch_c
    invoke-direct {p0, p2, v0}, Laehf;->D(Ljava/lang/Object;I)Z

    .line 237
    .line 238
    .line 239
    move-result v1

    .line 240
    if-eqz v1, :cond_3

    .line 241
    .line 242
    invoke-static {p2, v2, v3}, Laeia;->c(Ljava/lang/Object;J)I

    .line 243
    .line 244
    .line 245
    move-result v1

    .line 246
    invoke-static {p1, v2, v3, v1}, Laeia;->m(Ljava/lang/Object;JI)V

    .line 247
    .line 248
    .line 249
    invoke-direct {p0, p1, v0}, Laehf;->y(Ljava/lang/Object;I)V

    .line 250
    .line 251
    .line 252
    goto/16 :goto_1

    .line 253
    .line 254
    :pswitch_d
    invoke-direct {p0, p2, v0}, Laehf;->D(Ljava/lang/Object;I)Z

    .line 255
    .line 256
    .line 257
    move-result v1

    .line 258
    if-eqz v1, :cond_3

    .line 259
    .line 260
    invoke-static {p2, v2, v3}, Laeia;->f(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 261
    .line 262
    .line 263
    move-result-object v1

    .line 264
    invoke-static {p1, v2, v3, v1}, Laeia;->o(Ljava/lang/Object;JLjava/lang/Object;)V

    .line 265
    .line 266
    .line 267
    invoke-direct {p0, p1, v0}, Laehf;->y(Ljava/lang/Object;I)V

    .line 268
    .line 269
    .line 270
    goto/16 :goto_1

    .line 271
    .line 272
    :pswitch_e
    invoke-direct {p0, p1, p2, v0}, Laehf;->v(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 273
    .line 274
    .line 275
    goto/16 :goto_1

    .line 276
    .line 277
    :pswitch_f
    invoke-direct {p0, p2, v0}, Laehf;->D(Ljava/lang/Object;I)Z

    .line 278
    .line 279
    .line 280
    move-result v1

    .line 281
    if-eqz v1, :cond_3

    .line 282
    .line 283
    invoke-static {p2, v2, v3}, Laeia;->f(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 284
    .line 285
    .line 286
    move-result-object v1

    .line 287
    invoke-static {p1, v2, v3, v1}, Laeia;->o(Ljava/lang/Object;JLjava/lang/Object;)V

    .line 288
    .line 289
    .line 290
    invoke-direct {p0, p1, v0}, Laehf;->y(Ljava/lang/Object;I)V

    .line 291
    .line 292
    .line 293
    goto/16 :goto_1

    .line 294
    .line 295
    :pswitch_10
    invoke-direct {p0, p2, v0}, Laehf;->D(Ljava/lang/Object;I)Z

    .line 296
    .line 297
    .line 298
    move-result v1

    .line 299
    if-eqz v1, :cond_3

    .line 300
    .line 301
    invoke-static {p2, v2, v3}, Laeia;->q(Ljava/lang/Object;J)Z

    .line 302
    .line 303
    .line 304
    move-result v1

    .line 305
    invoke-static {p1, v2, v3, v1}, Laeia;->h(Ljava/lang/Object;JZ)V

    .line 306
    .line 307
    .line 308
    invoke-direct {p0, p1, v0}, Laehf;->y(Ljava/lang/Object;I)V

    .line 309
    .line 310
    .line 311
    goto/16 :goto_1

    .line 312
    .line 313
    :pswitch_11
    invoke-direct {p0, p2, v0}, Laehf;->D(Ljava/lang/Object;I)Z

    .line 314
    .line 315
    .line 316
    move-result v1

    .line 317
    if-eqz v1, :cond_3

    .line 318
    .line 319
    invoke-static {p2, v2, v3}, Laeia;->c(Ljava/lang/Object;J)I

    .line 320
    .line 321
    .line 322
    move-result v1

    .line 323
    invoke-static {p1, v2, v3, v1}, Laeia;->m(Ljava/lang/Object;JI)V

    .line 324
    .line 325
    .line 326
    invoke-direct {p0, p1, v0}, Laehf;->y(Ljava/lang/Object;I)V

    .line 327
    .line 328
    .line 329
    goto :goto_1

    .line 330
    :pswitch_12
    invoke-direct {p0, p2, v0}, Laehf;->D(Ljava/lang/Object;I)Z

    .line 331
    .line 332
    .line 333
    move-result v1

    .line 334
    if-eqz v1, :cond_3

    .line 335
    .line 336
    invoke-static {p2, v2, v3}, Laeia;->d(Ljava/lang/Object;J)J

    .line 337
    .line 338
    .line 339
    move-result-wide v4

    .line 340
    invoke-static {p1, v2, v3, v4, v5}, Laeia;->n(Ljava/lang/Object;JJ)V

    .line 341
    .line 342
    .line 343
    invoke-direct {p0, p1, v0}, Laehf;->y(Ljava/lang/Object;I)V

    .line 344
    .line 345
    .line 346
    goto :goto_1

    .line 347
    :pswitch_13
    invoke-direct {p0, p2, v0}, Laehf;->D(Ljava/lang/Object;I)Z

    .line 348
    .line 349
    .line 350
    move-result v1

    .line 351
    if-eqz v1, :cond_3

    .line 352
    .line 353
    invoke-static {p2, v2, v3}, Laeia;->c(Ljava/lang/Object;J)I

    .line 354
    .line 355
    .line 356
    move-result v1

    .line 357
    invoke-static {p1, v2, v3, v1}, Laeia;->m(Ljava/lang/Object;JI)V

    .line 358
    .line 359
    .line 360
    invoke-direct {p0, p1, v0}, Laehf;->y(Ljava/lang/Object;I)V

    .line 361
    .line 362
    .line 363
    goto :goto_1

    .line 364
    :pswitch_14
    invoke-direct {p0, p2, v0}, Laehf;->D(Ljava/lang/Object;I)Z

    .line 365
    .line 366
    .line 367
    move-result v1

    .line 368
    if-eqz v1, :cond_3

    .line 369
    .line 370
    invoke-static {p2, v2, v3}, Laeia;->d(Ljava/lang/Object;J)J

    .line 371
    .line 372
    .line 373
    move-result-wide v4

    .line 374
    invoke-static {p1, v2, v3, v4, v5}, Laeia;->n(Ljava/lang/Object;JJ)V

    .line 375
    .line 376
    .line 377
    invoke-direct {p0, p1, v0}, Laehf;->y(Ljava/lang/Object;I)V

    .line 378
    .line 379
    .line 380
    goto :goto_1

    .line 381
    :pswitch_15
    invoke-direct {p0, p2, v0}, Laehf;->D(Ljava/lang/Object;I)Z

    .line 382
    .line 383
    .line 384
    move-result v1

    .line 385
    if-eqz v1, :cond_3

    .line 386
    .line 387
    invoke-static {p2, v2, v3}, Laeia;->d(Ljava/lang/Object;J)J

    .line 388
    .line 389
    .line 390
    move-result-wide v4

    .line 391
    invoke-static {p1, v2, v3, v4, v5}, Laeia;->n(Ljava/lang/Object;JJ)V

    .line 392
    .line 393
    .line 394
    invoke-direct {p0, p1, v0}, Laehf;->y(Ljava/lang/Object;I)V

    .line 395
    .line 396
    .line 397
    goto :goto_1

    .line 398
    :pswitch_16
    invoke-direct {p0, p2, v0}, Laehf;->D(Ljava/lang/Object;I)Z

    .line 399
    .line 400
    .line 401
    move-result v1

    .line 402
    if-eqz v1, :cond_3

    .line 403
    .line 404
    invoke-static {p2, v2, v3}, Laeia;->b(Ljava/lang/Object;J)F

    .line 405
    .line 406
    .line 407
    move-result v1

    .line 408
    invoke-static {p1, v2, v3, v1}, Laeia;->l(Ljava/lang/Object;JF)V

    .line 409
    .line 410
    .line 411
    invoke-direct {p0, p1, v0}, Laehf;->y(Ljava/lang/Object;I)V

    .line 412
    .line 413
    .line 414
    goto :goto_1

    .line 415
    :pswitch_17
    invoke-direct {p0, p2, v0}, Laehf;->D(Ljava/lang/Object;I)Z

    .line 416
    .line 417
    .line 418
    move-result v1

    .line 419
    if-eqz v1, :cond_3

    .line 420
    .line 421
    invoke-static {p2, v2, v3}, Laeia;->a(Ljava/lang/Object;J)D

    .line 422
    .line 423
    .line 424
    move-result-wide v4

    .line 425
    invoke-static {p1, v2, v3, v4, v5}, Laeia;->k(Ljava/lang/Object;JD)V

    .line 426
    .line 427
    .line 428
    invoke-direct {p0, p1, v0}, Laehf;->y(Ljava/lang/Object;I)V

    .line 429
    .line 430
    .line 431
    :cond_3
    :goto_1
    add-int/lit8 v0, v0, 0x3

    .line 432
    .line 433
    goto/16 :goto_0

    .line 434
    .line 435
    :cond_4
    invoke-static {p1, p2}, Laehm;->m(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 436
    .line 437
    .line 438
    iget-boolean p0, p0, Laehf;->h:Z

    .line 439
    .line 440
    if-eqz p0, :cond_5

    .line 441
    .line 442
    invoke-static {p1, p2}, Laehm;->l(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 443
    .line 444
    .line 445
    :cond_5
    return-void

    .line 446
    nop

    .line 447
    :pswitch_data_0
    .packed-switch 0x0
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
        :pswitch_c
        :pswitch_b
        :pswitch_a
        :pswitch_9
        :pswitch_8
        :pswitch_7
        :pswitch_6
        :pswitch_5
        :pswitch_5
        :pswitch_5
        :pswitch_5
        :pswitch_5
        :pswitch_5
        :pswitch_5
        :pswitch_5
        :pswitch_5
        :pswitch_5
        :pswitch_5
        :pswitch_5
        :pswitch_5
        :pswitch_5
        :pswitch_5
        :pswitch_5
        :pswitch_5
        :pswitch_5
        :pswitch_5
        :pswitch_5
        :pswitch_5
        :pswitch_5
        :pswitch_5
        :pswitch_5
        :pswitch_5
        :pswitch_5
        :pswitch_5
        :pswitch_5
        :pswitch_5
        :pswitch_5
        :pswitch_5
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_3
        :pswitch_3
        :pswitch_3
        :pswitch_3
        :pswitch_3
        :pswitch_3
        :pswitch_3
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method

.method public final g(Ljava/lang/Object;Laefy;Laegd;)V
    .locals 18

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    move-object/from16 v2, p1

    .line 4
    .line 5
    move-object/from16 v8, p2

    .line 6
    .line 7
    move-object/from16 v9, p3

    .line 8
    .line 9
    sget-object v0, Laegp;->a:[B

    .line 10
    .line 11
    invoke-virtual {v9}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 12
    .line 13
    .line 14
    invoke-static {v2}, Laehf;->u(Ljava/lang/Object;)V

    .line 15
    .line 16
    .line 17
    iget-object v7, v1, Laehf;->m:Laehu;

    .line 18
    .line 19
    const/4 v10, 0x0

    .line 20
    move-object v6, v10

    .line 21
    :goto_0
    :try_start_0
    invoke-virtual {v8}, Laefy;->c()I

    .line 22
    .line 23
    .line 24
    move-result v3

    .line 25
    iget v0, v1, Laehf;->e:I

    .line 26
    .line 27
    const/4 v4, 0x3

    .line 28
    const/4 v11, 0x0

    .line 29
    const/4 v5, -0x1

    .line 30
    const/4 v12, 0x1

    .line 31
    if-lt v3, v0, :cond_2

    .line 32
    .line 33
    iget v0, v1, Laehf;->f:I

    .line 34
    .line 35
    if-gt v3, v0, :cond_2

    .line 36
    .line 37
    iget-object v0, v1, Laehf;->c:[I

    .line 38
    .line 39
    array-length v0, v0

    .line 40
    div-int/2addr v0, v4

    .line 41
    add-int/2addr v0, v5

    .line 42
    move v13, v11

    .line 43
    :goto_1
    if-gt v13, v0, :cond_2

    .line 44
    .line 45
    add-int v14, v0, v13

    .line 46
    .line 47
    ushr-int/2addr v14, v12

    .line 48
    mul-int/lit8 v15, v14, 0x3

    .line 49
    .line 50
    invoke-direct {v1, v15}, Laehf;->k(I)I

    .line 51
    .line 52
    .line 53
    move-result v5
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_2

    .line 54
    if-ne v3, v5, :cond_0

    .line 55
    .line 56
    move v5, v15

    .line 57
    goto :goto_3

    .line 58
    :cond_0
    if-ge v3, v5, :cond_1

    .line 59
    .line 60
    add-int/lit8 v14, v14, -0x1

    .line 61
    .line 62
    move v0, v14

    .line 63
    goto :goto_2

    .line 64
    :cond_1
    add-int/lit8 v13, v14, 0x1

    .line 65
    .line 66
    :goto_2
    goto :goto_1

    .line 67
    :cond_2
    const/4 v5, -0x1

    .line 68
    :goto_3
    const v13, 0x7fffffff

    .line 69
    .line 70
    .line 71
    if-gez v5, :cond_7

    .line 72
    .line 73
    if-ne v3, v13, :cond_3

    .line 74
    .line 75
    iget v0, v1, Laehf;->k:I

    .line 76
    .line 77
    :goto_4
    iget v3, v1, Laehf;->l:I

    .line 78
    .line 79
    if-ge v0, v3, :cond_1d

    .line 80
    .line 81
    iget-object v3, v1, Laehf;->j:[I

    .line 82
    .line 83
    aget v3, v3, v0

    .line 84
    .line 85
    invoke-direct {v1, v2, v3, v6, v2}, Laehf;->L(Ljava/lang/Object;ILjava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 86
    .line 87
    .line 88
    move-result-object v6

    .line 89
    add-int/lit8 v0, v0, 0x1

    .line 90
    .line 91
    goto :goto_4

    .line 92
    :cond_3
    :try_start_1
    iget-boolean v0, v1, Laehf;->h:Z

    .line 93
    .line 94
    if-nez v0, :cond_4

    .line 95
    .line 96
    move-object v0, v10

    .line 97
    goto :goto_5

    .line 98
    :cond_4
    iget-object v0, v1, Laehf;->g:Laehc;

    .line 99
    .line 100
    invoke-virtual {v9, v0, v3}, Laegd;->b(Laehc;I)Laajv;

    .line 101
    .line 102
    .line 103
    move-result-object v0

    .line 104
    :goto_5
    if-nez v0, :cond_6

    .line 105
    .line 106
    if-nez v6, :cond_5

    .line 107
    .line 108
    invoke-static {v2}, Laehu;->e(Ljava/lang/Object;)Laehv;

    .line 109
    .line 110
    .line 111
    move-result-object v6

    .line 112
    :cond_5
    invoke-virtual {v7, v6, v8, v11}, Laehu;->a(Ljava/lang/Object;Laefy;I)Z

    .line 113
    .line 114
    .line 115
    move-result v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_2

    .line 116
    if-nez v0, :cond_9

    .line 117
    .line 118
    iget v0, v1, Laehf;->k:I

    .line 119
    .line 120
    :goto_6
    iget v3, v1, Laehf;->l:I

    .line 121
    .line 122
    if-ge v0, v3, :cond_1d

    .line 123
    .line 124
    iget-object v3, v1, Laehf;->j:[I

    .line 125
    .line 126
    aget v3, v3, v0

    .line 127
    .line 128
    invoke-direct {v1, v2, v3, v6, v2}, Laehf;->L(Ljava/lang/Object;ILjava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 129
    .line 130
    .line 131
    move-result-object v6

    .line 132
    add-int/lit8 v0, v0, 0x1

    .line 133
    .line 134
    goto :goto_6

    .line 135
    :cond_6
    :try_start_2
    invoke-static {v2}, Laegz;->h(Ljava/lang/Object;)V

    .line 136
    .line 137
    .line 138
    throw v10

    .line 139
    :cond_7
    invoke-direct {v1, v5}, Laehf;->n(I)I

    .line 140
    .line 141
    .line 142
    move-result v0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_2

    .line 143
    ushr-int/lit8 v14, v0, 0x14

    .line 144
    .line 145
    and-int/lit16 v14, v14, 0xff

    .line 146
    .line 147
    const/4 v15, 0x2

    .line 148
    const v16, 0xfffff

    .line 149
    .line 150
    .line 151
    packed-switch v14, :pswitch_data_0

    .line 152
    .line 153
    .line 154
    move-object v13, v10

    .line 155
    if-nez v6, :cond_1b

    .line 156
    .line 157
    :try_start_3
    invoke-static {v2}, Laehu;->e(Ljava/lang/Object;)Laehv;

    .line 158
    .line 159
    .line 160
    move-result-object v6
    :try_end_3
    .catch Laegr; {:try_start_3 .. :try_end_3} :catch_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_2

    .line 161
    goto/16 :goto_10

    .line 162
    .line 163
    :pswitch_0
    :try_start_4
    invoke-direct {v1, v2, v3, v5}, Laehf;->s(Ljava/lang/Object;II)Ljava/lang/Object;

    .line 164
    .line 165
    .line 166
    move-result-object v0

    .line 167
    check-cast v0, Laehc;

    .line 168
    .line 169
    invoke-direct {v1, v5}, Laehf;->t(I)Laehl;

    .line 170
    .line 171
    .line 172
    move-result-object v4

    .line 173
    invoke-virtual {v8, v0, v4, v9}, Laefy;->t(Ljava/lang/Object;Laehl;Laegd;)V

    .line 174
    .line 175
    .line 176
    invoke-direct {v1, v2, v3, v5, v0}, Laehf;->B(Ljava/lang/Object;IILjava/lang/Object;)V

    .line 177
    .line 178
    .line 179
    goto/16 :goto_7

    .line 180
    .line 181
    :pswitch_1
    and-int v0, v0, v16

    .line 182
    .line 183
    invoke-virtual {v8}, Laefy;->m()J

    .line 184
    .line 185
    .line 186
    move-result-wide v12

    .line 187
    invoke-static {v12, v13}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 188
    .line 189
    .line 190
    move-result-object v4

    .line 191
    sget-object v12, Laeia;->a:Laehz;

    .line 192
    .line 193
    int-to-long v13, v0

    .line 194
    invoke-virtual {v12, v2, v13, v14, v4}, Laehz;->l(Ljava/lang/Object;JLjava/lang/Object;)V

    .line 195
    .line 196
    .line 197
    invoke-direct {v1, v2, v3, v5}, Laehf;->z(Ljava/lang/Object;II)V

    .line 198
    .line 199
    .line 200
    goto/16 :goto_7

    .line 201
    .line 202
    :pswitch_2
    and-int v0, v0, v16

    .line 203
    .line 204
    invoke-virtual {v8}, Laefy;->h()I

    .line 205
    .line 206
    .line 207
    move-result v4

    .line 208
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 209
    .line 210
    .line 211
    move-result-object v4

    .line 212
    sget-object v12, Laeia;->a:Laehz;

    .line 213
    .line 214
    int-to-long v13, v0

    .line 215
    invoke-virtual {v12, v2, v13, v14, v4}, Laehz;->l(Ljava/lang/Object;JLjava/lang/Object;)V

    .line 216
    .line 217
    .line 218
    invoke-direct {v1, v2, v3, v5}, Laehf;->z(Ljava/lang/Object;II)V

    .line 219
    .line 220
    .line 221
    goto/16 :goto_7

    .line 222
    .line 223
    :pswitch_3
    and-int v0, v0, v16

    .line 224
    .line 225
    invoke-virtual {v8}, Laefy;->l()J

    .line 226
    .line 227
    .line 228
    move-result-wide v12

    .line 229
    invoke-static {v12, v13}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 230
    .line 231
    .line 232
    move-result-object v4

    .line 233
    sget-object v12, Laeia;->a:Laehz;

    .line 234
    .line 235
    int-to-long v13, v0

    .line 236
    invoke-virtual {v12, v2, v13, v14, v4}, Laehz;->l(Ljava/lang/Object;JLjava/lang/Object;)V

    .line 237
    .line 238
    .line 239
    invoke-direct {v1, v2, v3, v5}, Laehf;->z(Ljava/lang/Object;II)V

    .line 240
    .line 241
    .line 242
    goto/16 :goto_7

    .line 243
    .line 244
    :pswitch_4
    and-int v0, v0, v16

    .line 245
    .line 246
    invoke-virtual {v8}, Laefy;->g()I

    .line 247
    .line 248
    .line 249
    move-result v4

    .line 250
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 251
    .line 252
    .line 253
    move-result-object v4

    .line 254
    sget-object v12, Laeia;->a:Laehz;

    .line 255
    .line 256
    int-to-long v13, v0

    .line 257
    invoke-virtual {v12, v2, v13, v14, v4}, Laehz;->l(Ljava/lang/Object;JLjava/lang/Object;)V

    .line 258
    .line 259
    .line 260
    invoke-direct {v1, v2, v3, v5}, Laehf;->z(Ljava/lang/Object;II)V

    .line 261
    .line 262
    .line 263
    goto/16 :goto_7

    .line 264
    .line 265
    :pswitch_5
    invoke-virtual {v8}, Laefy;->d()I

    .line 266
    .line 267
    .line 268
    move-result v4

    .line 269
    invoke-direct {v1, v5}, Laehf;->K(I)Laefh;

    .line 270
    .line 271
    .line 272
    move-result-object v12

    .line 273
    if-eqz v12, :cond_8

    .line 274
    .line 275
    invoke-static {v4}, Laefh;->a(I)Z

    .line 276
    .line 277
    .line 278
    move-result v12

    .line 279
    if-nez v12, :cond_8

    .line 280
    .line 281
    invoke-static {v2, v3, v4, v6}, Laehm;->n(Ljava/lang/Object;IILjava/lang/Object;)Ljava/lang/Object;

    .line 282
    .line 283
    .line 284
    move-result-object v6

    .line 285
    goto/16 :goto_7

    .line 286
    .line 287
    :cond_8
    and-int v0, v0, v16

    .line 288
    .line 289
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 290
    .line 291
    .line 292
    move-result-object v4

    .line 293
    sget-object v12, Laeia;->a:Laehz;

    .line 294
    .line 295
    int-to-long v13, v0

    .line 296
    invoke-virtual {v12, v2, v13, v14, v4}, Laehz;->l(Ljava/lang/Object;JLjava/lang/Object;)V

    .line 297
    .line 298
    .line 299
    invoke-direct {v1, v2, v3, v5}, Laehf;->z(Ljava/lang/Object;II)V

    .line 300
    .line 301
    .line 302
    goto/16 :goto_7

    .line 303
    .line 304
    :pswitch_6
    and-int v0, v0, v16

    .line 305
    .line 306
    invoke-virtual {v8}, Laefy;->i()I

    .line 307
    .line 308
    .line 309
    move-result v4

    .line 310
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 311
    .line 312
    .line 313
    move-result-object v4

    .line 314
    sget-object v12, Laeia;->a:Laehz;

    .line 315
    .line 316
    int-to-long v13, v0

    .line 317
    invoke-virtual {v12, v2, v13, v14, v4}, Laehz;->l(Ljava/lang/Object;JLjava/lang/Object;)V

    .line 318
    .line 319
    .line 320
    invoke-direct {v1, v2, v3, v5}, Laehf;->z(Ljava/lang/Object;II)V

    .line 321
    .line 322
    .line 323
    goto/16 :goto_7

    .line 324
    .line 325
    :pswitch_7
    and-int v0, v0, v16

    .line 326
    .line 327
    invoke-virtual {v8}, Laefy;->s()Laefu;

    .line 328
    .line 329
    .line 330
    move-result-object v4

    .line 331
    sget-object v12, Laeia;->a:Laehz;

    .line 332
    .line 333
    int-to-long v13, v0

    .line 334
    invoke-virtual {v12, v2, v13, v14, v4}, Laehz;->l(Ljava/lang/Object;JLjava/lang/Object;)V

    .line 335
    .line 336
    .line 337
    invoke-direct {v1, v2, v3, v5}, Laehf;->z(Ljava/lang/Object;II)V

    .line 338
    .line 339
    .line 340
    goto/16 :goto_7

    .line 341
    .line 342
    :pswitch_8
    invoke-direct {v1, v2, v3, v5}, Laehf;->s(Ljava/lang/Object;II)Ljava/lang/Object;

    .line 343
    .line 344
    .line 345
    move-result-object v0

    .line 346
    check-cast v0, Laehc;

    .line 347
    .line 348
    invoke-direct {v1, v5}, Laehf;->t(I)Laehl;

    .line 349
    .line 350
    .line 351
    move-result-object v4

    .line 352
    invoke-virtual {v8, v0, v4, v9}, Laefy;->v(Ljava/lang/Object;Laehl;Laegd;)V

    .line 353
    .line 354
    .line 355
    invoke-direct {v1, v2, v3, v5, v0}, Laehf;->B(Ljava/lang/Object;IILjava/lang/Object;)V

    .line 356
    .line 357
    .line 358
    goto/16 :goto_7

    .line 359
    .line 360
    :pswitch_9
    invoke-direct {v1, v2, v0, v8}, Laehf;->x(Ljava/lang/Object;ILaefy;)V

    .line 361
    .line 362
    .line 363
    invoke-direct {v1, v2, v3, v5}, Laehf;->z(Ljava/lang/Object;II)V

    .line 364
    .line 365
    .line 366
    goto/16 :goto_7

    .line 367
    .line 368
    :pswitch_a
    and-int v0, v0, v16

    .line 369
    .line 370
    invoke-virtual {v8}, Laefy;->M()Z

    .line 371
    .line 372
    .line 373
    move-result v4

    .line 374
    invoke-static {v4}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 375
    .line 376
    .line 377
    move-result-object v4

    .line 378
    sget-object v12, Laeia;->a:Laehz;

    .line 379
    .line 380
    int-to-long v13, v0

    .line 381
    invoke-virtual {v12, v2, v13, v14, v4}, Laehz;->l(Ljava/lang/Object;JLjava/lang/Object;)V

    .line 382
    .line 383
    .line 384
    invoke-direct {v1, v2, v3, v5}, Laehf;->z(Ljava/lang/Object;II)V

    .line 385
    .line 386
    .line 387
    goto/16 :goto_7

    .line 388
    .line 389
    :pswitch_b
    and-int v0, v0, v16

    .line 390
    .line 391
    invoke-virtual {v8}, Laefy;->e()I

    .line 392
    .line 393
    .line 394
    move-result v4

    .line 395
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 396
    .line 397
    .line 398
    move-result-object v4

    .line 399
    sget-object v12, Laeia;->a:Laehz;

    .line 400
    .line 401
    int-to-long v13, v0

    .line 402
    invoke-virtual {v12, v2, v13, v14, v4}, Laehz;->l(Ljava/lang/Object;JLjava/lang/Object;)V

    .line 403
    .line 404
    .line 405
    invoke-direct {v1, v2, v3, v5}, Laehf;->z(Ljava/lang/Object;II)V

    .line 406
    .line 407
    .line 408
    goto/16 :goto_7

    .line 409
    .line 410
    :pswitch_c
    and-int v0, v0, v16

    .line 411
    .line 412
    invoke-virtual {v8}, Laefy;->j()J

    .line 413
    .line 414
    .line 415
    move-result-wide v12

    .line 416
    invoke-static {v12, v13}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 417
    .line 418
    .line 419
    move-result-object v4

    .line 420
    sget-object v12, Laeia;->a:Laehz;

    .line 421
    .line 422
    int-to-long v13, v0

    .line 423
    invoke-virtual {v12, v2, v13, v14, v4}, Laehz;->l(Ljava/lang/Object;JLjava/lang/Object;)V

    .line 424
    .line 425
    .line 426
    invoke-direct {v1, v2, v3, v5}, Laehf;->z(Ljava/lang/Object;II)V

    .line 427
    .line 428
    .line 429
    goto :goto_7

    .line 430
    :pswitch_d
    and-int v0, v0, v16

    .line 431
    .line 432
    invoke-virtual {v8}, Laefy;->f()I

    .line 433
    .line 434
    .line 435
    move-result v4

    .line 436
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 437
    .line 438
    .line 439
    move-result-object v4

    .line 440
    sget-object v12, Laeia;->a:Laehz;

    .line 441
    .line 442
    int-to-long v13, v0

    .line 443
    invoke-virtual {v12, v2, v13, v14, v4}, Laehz;->l(Ljava/lang/Object;JLjava/lang/Object;)V

    .line 444
    .line 445
    .line 446
    invoke-direct {v1, v2, v3, v5}, Laehf;->z(Ljava/lang/Object;II)V

    .line 447
    .line 448
    .line 449
    goto :goto_7

    .line 450
    :pswitch_e
    and-int v0, v0, v16

    .line 451
    .line 452
    invoke-virtual {v8}, Laefy;->n()J

    .line 453
    .line 454
    .line 455
    move-result-wide v12

    .line 456
    invoke-static {v12, v13}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 457
    .line 458
    .line 459
    move-result-object v4

    .line 460
    sget-object v12, Laeia;->a:Laehz;

    .line 461
    .line 462
    int-to-long v13, v0

    .line 463
    invoke-virtual {v12, v2, v13, v14, v4}, Laehz;->l(Ljava/lang/Object;JLjava/lang/Object;)V

    .line 464
    .line 465
    .line 466
    invoke-direct {v1, v2, v3, v5}, Laehf;->z(Ljava/lang/Object;II)V

    .line 467
    .line 468
    .line 469
    goto :goto_7

    .line 470
    :pswitch_f
    and-int v0, v0, v16

    .line 471
    .line 472
    invoke-virtual {v8}, Laefy;->k()J

    .line 473
    .line 474
    .line 475
    move-result-wide v12

    .line 476
    invoke-static {v12, v13}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 477
    .line 478
    .line 479
    move-result-object v4

    .line 480
    sget-object v12, Laeia;->a:Laehz;

    .line 481
    .line 482
    int-to-long v13, v0

    .line 483
    invoke-virtual {v12, v2, v13, v14, v4}, Laehz;->l(Ljava/lang/Object;JLjava/lang/Object;)V

    .line 484
    .line 485
    .line 486
    invoke-direct {v1, v2, v3, v5}, Laehf;->z(Ljava/lang/Object;II)V

    .line 487
    .line 488
    .line 489
    goto :goto_7

    .line 490
    :pswitch_10
    and-int v0, v0, v16

    .line 491
    .line 492
    invoke-virtual {v8}, Laefy;->b()F

    .line 493
    .line 494
    .line 495
    move-result v4

    .line 496
    invoke-static {v4}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 497
    .line 498
    .line 499
    move-result-object v4

    .line 500
    sget-object v12, Laeia;->a:Laehz;

    .line 501
    .line 502
    int-to-long v13, v0

    .line 503
    invoke-virtual {v12, v2, v13, v14, v4}, Laehz;->l(Ljava/lang/Object;JLjava/lang/Object;)V

    .line 504
    .line 505
    .line 506
    invoke-direct {v1, v2, v3, v5}, Laehf;->z(Ljava/lang/Object;II)V

    .line 507
    .line 508
    .line 509
    goto :goto_7

    .line 510
    :pswitch_11
    and-int v0, v0, v16

    .line 511
    .line 512
    invoke-virtual {v8}, Laefy;->a()D

    .line 513
    .line 514
    .line 515
    move-result-wide v12

    .line 516
    invoke-static {v12, v13}, Ljava/lang/Double;->valueOf(D)Ljava/lang/Double;

    .line 517
    .line 518
    .line 519
    move-result-object v4

    .line 520
    sget-object v12, Laeia;->a:Laehz;

    .line 521
    .line 522
    int-to-long v13, v0

    .line 523
    invoke-virtual {v12, v2, v13, v14, v4}, Laehz;->l(Ljava/lang/Object;JLjava/lang/Object;)V

    .line 524
    .line 525
    .line 526
    invoke-direct {v1, v2, v3, v5}, Laehf;->z(Ljava/lang/Object;II)V

    .line 527
    .line 528
    .line 529
    :cond_9
    :goto_7
    move-object v13, v10

    .line 530
    goto/16 :goto_14

    .line 531
    .line 532
    :pswitch_12
    invoke-direct {v1, v5}, Laehf;->q(I)Ljava/lang/Object;

    .line 533
    .line 534
    .line 535
    move-result-object v0

    .line 536
    invoke-direct {v1, v5}, Laehf;->n(I)I

    .line 537
    .line 538
    .line 539
    move-result v3

    .line 540
    and-int v3, v3, v16

    .line 541
    .line 542
    sget-object v4, Laeia;->a:Laehz;
    :try_end_4
    .catch Laegr; {:try_start_4 .. :try_end_4} :catch_2
    .catchall {:try_start_4 .. :try_end_4} :catchall_2

    .line 543
    .line 544
    int-to-long v10, v3

    .line 545
    :try_start_5
    invoke-virtual {v4, v2, v10, v11}, Laehz;->i(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 546
    .line 547
    .line 548
    move-result-object v3

    .line 549
    if-nez v3, :cond_a

    .line 550
    .line 551
    sget-object v3, Laegy;->a:Laegy;

    .line 552
    .line 553
    invoke-virtual {v3}, Laegy;->a()Laegy;

    .line 554
    .line 555
    .line 556
    move-result-object v3

    .line 557
    invoke-virtual {v4, v2, v10, v11, v3}, Laehz;->l(Ljava/lang/Object;JLjava/lang/Object;)V

    .line 558
    .line 559
    .line 560
    goto :goto_8

    .line 561
    :cond_a
    move-object v5, v3

    .line 562
    check-cast v5, Laegy;

    .line 563
    .line 564
    iget-boolean v5, v5, Laegy;->b:Z

    .line 565
    .line 566
    if-nez v5, :cond_b

    .line 567
    .line 568
    sget-object v5, Laegy;->a:Laegy;

    .line 569
    .line 570
    invoke-virtual {v5}, Laegy;->a()Laegy;

    .line 571
    .line 572
    .line 573
    move-result-object v5

    .line 574
    invoke-static {v5, v3}, Laegz;->c(Ljava/lang/Object;Ljava/lang/Object;)Laegy;

    .line 575
    .line 576
    .line 577
    invoke-virtual {v4, v2, v10, v11, v5}, Laehz;->l(Ljava/lang/Object;JLjava/lang/Object;)V

    .line 578
    .line 579
    .line 580
    move-object v3, v5

    .line 581
    :cond_b
    :goto_8
    check-cast v3, Laegy;

    .line 582
    .line 583
    check-cast v0, Lzww;

    .line 584
    .line 585
    iget-object v4, v0, Lzww;->a:Ljava/lang/Object;

    .line 586
    .line 587
    invoke-virtual {v8, v15}, Laefy;->L(I)V

    .line 588
    .line 589
    .line 590
    iget-object v5, v8, Laefy;->a:Laefx;

    .line 591
    .line 592
    invoke-virtual {v5}, Laefx;->n()I

    .line 593
    .line 594
    .line 595
    move-result v0

    .line 596
    invoke-virtual {v5, v0}, Laefx;->f(I)I

    .line 597
    .line 598
    .line 599
    move-result v10

    .line 600
    move-object v0, v4

    .line 601
    check-cast v0, Laegx;

    .line 602
    .line 603
    iget-object v0, v0, Laegx;->a:Ljava/lang/Object;

    .line 604
    .line 605
    move-object v11, v4

    .line 606
    check-cast v11, Laegx;

    .line 607
    .line 608
    iget-object v11, v11, Laegx;->b:Ljava/lang/Object;
    :try_end_5
    .catch Laegr; {:try_start_5 .. :try_end_5} :catch_1
    .catchall {:try_start_5 .. :try_end_5} :catchall_2

    .line 609
    .line 610
    move-object v14, v0

    .line 611
    move-object/from16 v17, v11

    .line 612
    .line 613
    :goto_9
    :try_start_6
    invoke-virtual {v8}, Laefy;->c()I

    .line 614
    .line 615
    .line 616
    move-result v0

    .line 617
    if-eq v0, v13, :cond_11

    .line 618
    .line 619
    invoke-virtual {v5}, Laefx;->z()Z

    .line 620
    .line 621
    .line 622
    move-result v16
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_1

    .line 623
    if-eqz v16, :cond_c

    .line 624
    .line 625
    move-object/from16 v11, v17

    .line 626
    .line 627
    const/4 v13, 0x0

    .line 628
    goto :goto_b

    .line 629
    :cond_c
    if-eq v0, v12, :cond_e

    .line 630
    .line 631
    if-eq v0, v15, :cond_d

    .line 632
    .line 633
    :try_start_7
    invoke-virtual {v8}, Laefy;->N()Z

    .line 634
    .line 635
    .line 636
    move-result v0

    .line 637
    if-nez v0, :cond_f

    .line 638
    .line 639
    new-instance v0, Laegs;

    .line 640
    .line 641
    const-string v13, "Unable to parse map entry."

    .line 642
    .line 643
    invoke-direct {v0, v13}, Laegs;-><init>(Ljava/lang/String;)V

    .line 644
    .line 645
    .line 646
    throw v0

    .line 647
    :cond_d
    move-object v0, v4

    .line 648
    check-cast v0, Laegx;

    .line 649
    .line 650
    iget-object v0, v0, Laegx;->d:Ljava/lang/Object;

    .line 651
    .line 652
    invoke-virtual {v11}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 653
    .line 654
    .line 655
    move-result-object v13

    .line 656
    check-cast v0, Laeie;

    .line 657
    .line 658
    invoke-virtual {v8, v0, v13, v9}, Laefy;->o(Laeie;Ljava/lang/Class;Laegd;)Ljava/lang/Object;

    .line 659
    .line 660
    .line 661
    move-result-object v17

    .line 662
    goto :goto_a

    .line 663
    :cond_e
    move-object v0, v4

    .line 664
    check-cast v0, Laegx;

    .line 665
    .line 666
    iget-object v0, v0, Laegx;->c:Ljava/lang/Object;

    .line 667
    .line 668
    check-cast v0, Laeie;

    .line 669
    .line 670
    const/4 v13, 0x0

    .line 671
    invoke-virtual {v8, v0, v13, v13}, Laefy;->o(Laeie;Ljava/lang/Class;Laegd;)Ljava/lang/Object;

    .line 672
    .line 673
    .line 674
    move-result-object v0
    :try_end_7
    .catch Laegr; {:try_start_7 .. :try_end_7} :catch_0
    .catchall {:try_start_7 .. :try_end_7} :catchall_1

    .line 675
    move-object v14, v0

    .line 676
    goto :goto_a

    .line 677
    :catch_0
    move-exception v0

    .line 678
    :try_start_8
    invoke-virtual {v8}, Laefy;->N()Z

    .line 679
    .line 680
    .line 681
    move-result v13

    .line 682
    if-eqz v13, :cond_10

    .line 683
    .line 684
    :cond_f
    :goto_a
    const v13, 0x7fffffff

    .line 685
    .line 686
    .line 687
    goto :goto_9

    .line 688
    :cond_10
    new-instance v3, Laegs;
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_1

    .line 689
    .line 690
    const/4 v13, 0x0

    .line 691
    :try_start_9
    invoke-direct {v3, v0, v13}, Laegs;-><init>(Ljava/io/IOException;[B)V

    .line 692
    .line 693
    .line 694
    throw v3

    .line 695
    :cond_11
    const/4 v13, 0x0

    .line 696
    move-object/from16 v11, v17

    .line 697
    .line 698
    :goto_b
    invoke-interface {v3, v14, v11}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 699
    .line 700
    .line 701
    iget-object v0, v8, Laefy;->a:Laefx;

    .line 702
    .line 703
    invoke-virtual {v0}, Laefx;->d()I

    .line 704
    .line 705
    .line 706
    move-result v3
    :try_end_9
    .catchall {:try_start_9 .. :try_end_9} :catchall_0

    .line 707
    if-nez v3, :cond_12

    .line 708
    .line 709
    :try_start_a
    invoke-virtual {v0, v10}, Laefx;->x(I)V
    :try_end_a
    .catch Laegr; {:try_start_a .. :try_end_a} :catch_3
    .catchall {:try_start_a .. :try_end_a} :catchall_2

    .line 710
    .line 711
    .line 712
    goto/16 :goto_14

    .line 713
    .line 714
    :cond_12
    :try_start_b
    new-instance v0, Laegs;

    .line 715
    .line 716
    const-string v3, "While parsing a protocol message, the input ended unexpectedly in the middle of a field.  This could mean either that the input has been truncated or that an embedded message misreported its own length."

    .line 717
    .line 718
    invoke-direct {v0, v3}, Laegs;-><init>(Ljava/lang/String;)V

    .line 719
    .line 720
    .line 721
    throw v0
    :try_end_b
    .catchall {:try_start_b .. :try_end_b} :catchall_0

    .line 722
    :catchall_0
    move-exception v0

    .line 723
    goto :goto_c

    .line 724
    :catchall_1
    move-exception v0

    .line 725
    const/4 v13, 0x0

    .line 726
    :goto_c
    :try_start_c
    iget-object v3, v8, Laefy;->a:Laefx;

    .line 727
    .line 728
    invoke-virtual {v3, v10}, Laefx;->x(I)V

    .line 729
    .line 730
    .line 731
    throw v0

    .line 732
    :catch_1
    const/4 v13, 0x0

    .line 733
    goto/16 :goto_12

    .line 734
    .line 735
    :catch_2
    move-object v13, v10

    .line 736
    goto/16 :goto_12

    .line 737
    .line 738
    :pswitch_13
    move-object v13, v10

    .line 739
    and-int v0, v0, v16

    .line 740
    .line 741
    invoke-direct {v1, v5}, Laehf;->t(I)Laehl;

    .line 742
    .line 743
    .line 744
    move-result-object v3

    .line 745
    int-to-long v10, v0

    .line 746
    invoke-static {v2, v10, v11}, Laegz;->f(Ljava/lang/Object;J)Ljava/util/List;

    .line 747
    .line 748
    .line 749
    move-result-object v0

    .line 750
    iget v5, v8, Laefy;->b:I

    .line 751
    .line 752
    and-int/lit8 v10, v5, 0x7

    .line 753
    .line 754
    if-ne v10, v4, :cond_14

    .line 755
    .line 756
    :goto_d
    invoke-interface {v3}, Laehl;->c()Ljava/lang/Object;

    .line 757
    .line 758
    .line 759
    move-result-object v4

    .line 760
    invoke-virtual {v8, v4, v3, v9}, Laefy;->u(Ljava/lang/Object;Laehl;Laegd;)V

    .line 761
    .line 762
    .line 763
    invoke-interface {v3, v4}, Laehl;->e(Ljava/lang/Object;)V

    .line 764
    .line 765
    .line 766
    invoke-interface {v0, v4}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 767
    .line 768
    .line 769
    iget-object v4, v8, Laefy;->a:Laefx;

    .line 770
    .line 771
    invoke-virtual {v4}, Laefx;->z()Z

    .line 772
    .line 773
    .line 774
    move-result v10

    .line 775
    if-nez v10, :cond_1f

    .line 776
    .line 777
    iget v10, v8, Laefy;->c:I

    .line 778
    .line 779
    if-nez v10, :cond_1f

    .line 780
    .line 781
    invoke-virtual {v4}, Laefx;->m()I

    .line 782
    .line 783
    .line 784
    move-result v4

    .line 785
    if-eq v4, v5, :cond_13

    .line 786
    .line 787
    iput v4, v8, Laefy;->c:I

    .line 788
    .line 789
    goto/16 :goto_14

    .line 790
    .line 791
    :cond_13
    goto :goto_d

    .line 792
    :cond_14
    new-instance v0, Laegr;

    .line 793
    .line 794
    invoke-direct {v0}, Laegr;-><init>()V

    .line 795
    .line 796
    .line 797
    throw v0

    .line 798
    :pswitch_14
    move-object v13, v10

    .line 799
    and-int v0, v0, v16

    .line 800
    .line 801
    int-to-long v3, v0

    .line 802
    invoke-static {v2, v3, v4}, Laegz;->f(Ljava/lang/Object;J)Ljava/util/List;

    .line 803
    .line 804
    .line 805
    move-result-object v0

    .line 806
    invoke-virtual {v8, v0}, Laefy;->H(Ljava/util/List;)V

    .line 807
    .line 808
    .line 809
    goto/16 :goto_14

    .line 810
    .line 811
    :pswitch_15
    move-object v13, v10

    .line 812
    and-int v0, v0, v16

    .line 813
    .line 814
    int-to-long v3, v0

    .line 815
    invoke-static {v2, v3, v4}, Laegz;->f(Ljava/lang/Object;J)Ljava/util/List;

    .line 816
    .line 817
    .line 818
    move-result-object v0

    .line 819
    invoke-virtual {v8, v0}, Laefy;->G(Ljava/util/List;)V

    .line 820
    .line 821
    .line 822
    goto/16 :goto_14

    .line 823
    .line 824
    :pswitch_16
    move-object v13, v10

    .line 825
    and-int v0, v0, v16

    .line 826
    .line 827
    int-to-long v3, v0

    .line 828
    invoke-static {v2, v3, v4}, Laegz;->f(Ljava/lang/Object;J)Ljava/util/List;

    .line 829
    .line 830
    .line 831
    move-result-object v0

    .line 832
    invoke-virtual {v8, v0}, Laefy;->F(Ljava/util/List;)V

    .line 833
    .line 834
    .line 835
    goto/16 :goto_14

    .line 836
    .line 837
    :pswitch_17
    move-object v13, v10

    .line 838
    and-int v0, v0, v16

    .line 839
    .line 840
    int-to-long v3, v0

    .line 841
    invoke-static {v2, v3, v4}, Laegz;->f(Ljava/lang/Object;J)Ljava/util/List;

    .line 842
    .line 843
    .line 844
    move-result-object v0

    .line 845
    invoke-virtual {v8, v0}, Laefy;->E(Ljava/util/List;)V

    .line 846
    .line 847
    .line 848
    goto/16 :goto_14

    .line 849
    .line 850
    :pswitch_18
    move-object v13, v10

    .line 851
    and-int v0, v0, v16

    .line 852
    .line 853
    int-to-long v10, v0

    .line 854
    invoke-static {v2, v10, v11}, Laegz;->f(Ljava/lang/Object;J)Ljava/util/List;

    .line 855
    .line 856
    .line 857
    move-result-object v4

    .line 858
    invoke-virtual {v8, v4}, Laefy;->y(Ljava/util/List;)V

    .line 859
    .line 860
    .line 861
    invoke-direct {v1, v5}, Laehf;->K(I)Laefh;

    .line 862
    .line 863
    .line 864
    move-result-object v5

    .line 865
    invoke-static/range {v2 .. v7}, Laehm;->g(Ljava/lang/Object;ILjava/util/List;Laefh;Ljava/lang/Object;Laehu;)Ljava/lang/Object;

    .line 866
    .line 867
    .line 868
    move-result-object v6

    .line 869
    goto/16 :goto_14

    .line 870
    .line 871
    :pswitch_19
    move-object v13, v10

    .line 872
    and-int v0, v0, v16

    .line 873
    .line 874
    int-to-long v3, v0

    .line 875
    invoke-static {v2, v3, v4}, Laegz;->f(Ljava/lang/Object;J)Ljava/util/List;

    .line 876
    .line 877
    .line 878
    move-result-object v0

    .line 879
    invoke-virtual {v8, v0}, Laefy;->J(Ljava/util/List;)V

    .line 880
    .line 881
    .line 882
    goto/16 :goto_14

    .line 883
    .line 884
    :pswitch_1a
    move-object v13, v10

    .line 885
    and-int v0, v0, v16

    .line 886
    .line 887
    int-to-long v3, v0

    .line 888
    invoke-static {v2, v3, v4}, Laegz;->f(Ljava/lang/Object;J)Ljava/util/List;

    .line 889
    .line 890
    .line 891
    move-result-object v0

    .line 892
    invoke-virtual {v8, v0}, Laefy;->w(Ljava/util/List;)V

    .line 893
    .line 894
    .line 895
    goto/16 :goto_14

    .line 896
    .line 897
    :pswitch_1b
    move-object v13, v10

    .line 898
    and-int v0, v0, v16

    .line 899
    .line 900
    int-to-long v3, v0

    .line 901
    invoke-static {v2, v3, v4}, Laegz;->f(Ljava/lang/Object;J)Ljava/util/List;

    .line 902
    .line 903
    .line 904
    move-result-object v0

    .line 905
    invoke-virtual {v8, v0}, Laefy;->z(Ljava/util/List;)V

    .line 906
    .line 907
    .line 908
    goto/16 :goto_14

    .line 909
    .line 910
    :pswitch_1c
    move-object v13, v10

    .line 911
    and-int v0, v0, v16

    .line 912
    .line 913
    int-to-long v3, v0

    .line 914
    invoke-static {v2, v3, v4}, Laegz;->f(Ljava/lang/Object;J)Ljava/util/List;

    .line 915
    .line 916
    .line 917
    move-result-object v0

    .line 918
    invoke-virtual {v8, v0}, Laefy;->A(Ljava/util/List;)V

    .line 919
    .line 920
    .line 921
    goto/16 :goto_14

    .line 922
    .line 923
    :pswitch_1d
    move-object v13, v10

    .line 924
    and-int v0, v0, v16

    .line 925
    .line 926
    int-to-long v3, v0

    .line 927
    invoke-static {v2, v3, v4}, Laegz;->f(Ljava/lang/Object;J)Ljava/util/List;

    .line 928
    .line 929
    .line 930
    move-result-object v0

    .line 931
    invoke-virtual {v8, v0}, Laefy;->C(Ljava/util/List;)V

    .line 932
    .line 933
    .line 934
    goto/16 :goto_14

    .line 935
    .line 936
    :pswitch_1e
    move-object v13, v10

    .line 937
    and-int v0, v0, v16

    .line 938
    .line 939
    int-to-long v3, v0

    .line 940
    invoke-static {v2, v3, v4}, Laegz;->f(Ljava/lang/Object;J)Ljava/util/List;

    .line 941
    .line 942
    .line 943
    move-result-object v0

    .line 944
    invoke-virtual {v8, v0}, Laefy;->K(Ljava/util/List;)V

    .line 945
    .line 946
    .line 947
    goto/16 :goto_14

    .line 948
    .line 949
    :pswitch_1f
    move-object v13, v10

    .line 950
    and-int v0, v0, v16

    .line 951
    .line 952
    int-to-long v3, v0

    .line 953
    invoke-static {v2, v3, v4}, Laegz;->f(Ljava/lang/Object;J)Ljava/util/List;

    .line 954
    .line 955
    .line 956
    move-result-object v0

    .line 957
    invoke-virtual {v8, v0}, Laefy;->D(Ljava/util/List;)V

    .line 958
    .line 959
    .line 960
    goto/16 :goto_14

    .line 961
    .line 962
    :pswitch_20
    move-object v13, v10

    .line 963
    and-int v0, v0, v16

    .line 964
    .line 965
    int-to-long v3, v0

    .line 966
    invoke-static {v2, v3, v4}, Laegz;->f(Ljava/lang/Object;J)Ljava/util/List;

    .line 967
    .line 968
    .line 969
    move-result-object v0

    .line 970
    invoke-virtual {v8, v0}, Laefy;->B(Ljava/util/List;)V

    .line 971
    .line 972
    .line 973
    goto/16 :goto_14

    .line 974
    .line 975
    :pswitch_21
    move-object v13, v10

    .line 976
    and-int v0, v0, v16

    .line 977
    .line 978
    int-to-long v3, v0

    .line 979
    invoke-static {v2, v3, v4}, Laegz;->f(Ljava/lang/Object;J)Ljava/util/List;

    .line 980
    .line 981
    .line 982
    move-result-object v0

    .line 983
    invoke-virtual {v8, v0}, Laefy;->x(Ljava/util/List;)V

    .line 984
    .line 985
    .line 986
    goto/16 :goto_14

    .line 987
    .line 988
    :pswitch_22
    move-object v13, v10

    .line 989
    and-int v0, v0, v16

    .line 990
    .line 991
    int-to-long v3, v0

    .line 992
    invoke-static {v2, v3, v4}, Laegz;->f(Ljava/lang/Object;J)Ljava/util/List;

    .line 993
    .line 994
    .line 995
    move-result-object v0

    .line 996
    invoke-virtual {v8, v0}, Laefy;->H(Ljava/util/List;)V

    .line 997
    .line 998
    .line 999
    goto/16 :goto_14

    .line 1000
    .line 1001
    :pswitch_23
    move-object v13, v10

    .line 1002
    and-int v0, v0, v16

    .line 1003
    .line 1004
    int-to-long v3, v0

    .line 1005
    invoke-static {v2, v3, v4}, Laegz;->f(Ljava/lang/Object;J)Ljava/util/List;

    .line 1006
    .line 1007
    .line 1008
    move-result-object v0

    .line 1009
    invoke-virtual {v8, v0}, Laefy;->G(Ljava/util/List;)V

    .line 1010
    .line 1011
    .line 1012
    goto/16 :goto_14

    .line 1013
    .line 1014
    :pswitch_24
    move-object v13, v10

    .line 1015
    and-int v0, v0, v16

    .line 1016
    .line 1017
    int-to-long v3, v0

    .line 1018
    invoke-static {v2, v3, v4}, Laegz;->f(Ljava/lang/Object;J)Ljava/util/List;

    .line 1019
    .line 1020
    .line 1021
    move-result-object v0

    .line 1022
    invoke-virtual {v8, v0}, Laefy;->F(Ljava/util/List;)V

    .line 1023
    .line 1024
    .line 1025
    goto/16 :goto_14

    .line 1026
    .line 1027
    :pswitch_25
    move-object v13, v10

    .line 1028
    and-int v0, v0, v16

    .line 1029
    .line 1030
    int-to-long v3, v0

    .line 1031
    invoke-static {v2, v3, v4}, Laegz;->f(Ljava/lang/Object;J)Ljava/util/List;

    .line 1032
    .line 1033
    .line 1034
    move-result-object v0

    .line 1035
    invoke-virtual {v8, v0}, Laefy;->E(Ljava/util/List;)V

    .line 1036
    .line 1037
    .line 1038
    goto/16 :goto_14

    .line 1039
    .line 1040
    :pswitch_26
    move-object v13, v10

    .line 1041
    and-int v0, v0, v16

    .line 1042
    .line 1043
    int-to-long v10, v0

    .line 1044
    invoke-static {v2, v10, v11}, Laegz;->f(Ljava/lang/Object;J)Ljava/util/List;

    .line 1045
    .line 1046
    .line 1047
    move-result-object v4

    .line 1048
    invoke-virtual {v8, v4}, Laefy;->y(Ljava/util/List;)V

    .line 1049
    .line 1050
    .line 1051
    invoke-direct {v1, v5}, Laehf;->K(I)Laefh;

    .line 1052
    .line 1053
    .line 1054
    move-result-object v5

    .line 1055
    invoke-static/range {v2 .. v7}, Laehm;->g(Ljava/lang/Object;ILjava/util/List;Laefh;Ljava/lang/Object;Laehu;)Ljava/lang/Object;

    .line 1056
    .line 1057
    .line 1058
    move-result-object v6

    .line 1059
    goto/16 :goto_14

    .line 1060
    .line 1061
    :pswitch_27
    move-object v13, v10

    .line 1062
    and-int v0, v0, v16

    .line 1063
    .line 1064
    int-to-long v3, v0

    .line 1065
    invoke-static {v2, v3, v4}, Laegz;->f(Ljava/lang/Object;J)Ljava/util/List;

    .line 1066
    .line 1067
    .line 1068
    move-result-object v0

    .line 1069
    invoke-virtual {v8, v0}, Laefy;->J(Ljava/util/List;)V

    .line 1070
    .line 1071
    .line 1072
    goto/16 :goto_14

    .line 1073
    .line 1074
    :pswitch_28
    move-object v13, v10

    .line 1075
    and-int v0, v0, v16

    .line 1076
    .line 1077
    int-to-long v3, v0

    .line 1078
    invoke-static {v2, v3, v4}, Laegz;->f(Ljava/lang/Object;J)Ljava/util/List;

    .line 1079
    .line 1080
    .line 1081
    move-result-object v0

    .line 1082
    iget v3, v8, Laefy;->b:I

    .line 1083
    .line 1084
    and-int/lit8 v3, v3, 0x7

    .line 1085
    .line 1086
    if-ne v3, v15, :cond_16

    .line 1087
    .line 1088
    :goto_e
    invoke-virtual {v8}, Laefy;->s()Laefu;

    .line 1089
    .line 1090
    .line 1091
    move-result-object v3

    .line 1092
    invoke-interface {v0, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 1093
    .line 1094
    .line 1095
    iget-object v3, v8, Laefy;->a:Laefx;

    .line 1096
    .line 1097
    invoke-virtual {v3}, Laefx;->z()Z

    .line 1098
    .line 1099
    .line 1100
    move-result v4

    .line 1101
    if-nez v4, :cond_1f

    .line 1102
    .line 1103
    invoke-virtual {v3}, Laefx;->m()I

    .line 1104
    .line 1105
    .line 1106
    move-result v3

    .line 1107
    iget v4, v8, Laefy;->b:I

    .line 1108
    .line 1109
    if-eq v3, v4, :cond_15

    .line 1110
    .line 1111
    iput v3, v8, Laefy;->c:I

    .line 1112
    .line 1113
    goto/16 :goto_14

    .line 1114
    .line 1115
    :cond_15
    goto :goto_e

    .line 1116
    :cond_16
    new-instance v0, Laegr;

    .line 1117
    .line 1118
    invoke-direct {v0}, Laegr;-><init>()V

    .line 1119
    .line 1120
    .line 1121
    throw v0

    .line 1122
    :pswitch_29
    move-object v13, v10

    .line 1123
    invoke-direct {v1, v5}, Laehf;->t(I)Laehl;

    .line 1124
    .line 1125
    .line 1126
    move-result-object v3

    .line 1127
    and-int v0, v0, v16

    .line 1128
    .line 1129
    int-to-long v4, v0

    .line 1130
    invoke-static {v2, v4, v5}, Laegz;->f(Ljava/lang/Object;J)Ljava/util/List;

    .line 1131
    .line 1132
    .line 1133
    move-result-object v0

    .line 1134
    iget v4, v8, Laefy;->b:I

    .line 1135
    .line 1136
    and-int/lit8 v5, v4, 0x7

    .line 1137
    .line 1138
    if-ne v5, v15, :cond_18

    .line 1139
    .line 1140
    :goto_f
    invoke-virtual {v8, v3, v9}, Laefy;->p(Laehl;Laegd;)Ljava/lang/Object;

    .line 1141
    .line 1142
    .line 1143
    move-result-object v5

    .line 1144
    invoke-interface {v0, v5}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 1145
    .line 1146
    .line 1147
    iget-object v5, v8, Laefy;->a:Laefx;

    .line 1148
    .line 1149
    invoke-virtual {v5}, Laefx;->z()Z

    .line 1150
    .line 1151
    .line 1152
    move-result v10

    .line 1153
    if-nez v10, :cond_1f

    .line 1154
    .line 1155
    iget v10, v8, Laefy;->c:I

    .line 1156
    .line 1157
    if-nez v10, :cond_1f

    .line 1158
    .line 1159
    invoke-virtual {v5}, Laefx;->m()I

    .line 1160
    .line 1161
    .line 1162
    move-result v5

    .line 1163
    if-eq v5, v4, :cond_17

    .line 1164
    .line 1165
    iput v5, v8, Laefy;->c:I

    .line 1166
    .line 1167
    goto/16 :goto_14

    .line 1168
    .line 1169
    :cond_17
    goto :goto_f

    .line 1170
    :cond_18
    new-instance v0, Laegr;

    .line 1171
    .line 1172
    invoke-direct {v0}, Laegr;-><init>()V

    .line 1173
    .line 1174
    .line 1175
    throw v0

    .line 1176
    :pswitch_2a
    move-object v13, v10

    .line 1177
    const/high16 v3, 0x20000000

    .line 1178
    .line 1179
    and-int/2addr v3, v0

    .line 1180
    and-int v0, v0, v16

    .line 1181
    .line 1182
    if-eqz v3, :cond_19

    .line 1183
    .line 1184
    int-to-long v3, v0

    .line 1185
    invoke-static {v2, v3, v4}, Laegz;->f(Ljava/lang/Object;J)Ljava/util/List;

    .line 1186
    .line 1187
    .line 1188
    move-result-object v0

    .line 1189
    invoke-virtual {v8, v0, v12}, Laefy;->I(Ljava/util/List;Z)V

    .line 1190
    .line 1191
    .line 1192
    goto/16 :goto_14

    .line 1193
    .line 1194
    :cond_19
    int-to-long v3, v0

    .line 1195
    invoke-static {v2, v3, v4}, Laegz;->f(Ljava/lang/Object;J)Ljava/util/List;

    .line 1196
    .line 1197
    .line 1198
    move-result-object v0

    .line 1199
    const/4 v14, 0x0

    .line 1200
    invoke-virtual {v8, v0, v14}, Laefy;->I(Ljava/util/List;Z)V

    .line 1201
    .line 1202
    .line 1203
    goto/16 :goto_14

    .line 1204
    .line 1205
    :pswitch_2b
    move-object v13, v10

    .line 1206
    and-int v0, v0, v16

    .line 1207
    .line 1208
    int-to-long v3, v0

    .line 1209
    invoke-static {v2, v3, v4}, Laegz;->f(Ljava/lang/Object;J)Ljava/util/List;

    .line 1210
    .line 1211
    .line 1212
    move-result-object v0

    .line 1213
    invoke-virtual {v8, v0}, Laefy;->w(Ljava/util/List;)V

    .line 1214
    .line 1215
    .line 1216
    goto/16 :goto_14

    .line 1217
    .line 1218
    :pswitch_2c
    move-object v13, v10

    .line 1219
    and-int v0, v0, v16

    .line 1220
    .line 1221
    int-to-long v3, v0

    .line 1222
    invoke-static {v2, v3, v4}, Laegz;->f(Ljava/lang/Object;J)Ljava/util/List;

    .line 1223
    .line 1224
    .line 1225
    move-result-object v0

    .line 1226
    invoke-virtual {v8, v0}, Laefy;->z(Ljava/util/List;)V

    .line 1227
    .line 1228
    .line 1229
    goto/16 :goto_14

    .line 1230
    .line 1231
    :pswitch_2d
    move-object v13, v10

    .line 1232
    and-int v0, v0, v16

    .line 1233
    .line 1234
    int-to-long v3, v0

    .line 1235
    invoke-static {v2, v3, v4}, Laegz;->f(Ljava/lang/Object;J)Ljava/util/List;

    .line 1236
    .line 1237
    .line 1238
    move-result-object v0

    .line 1239
    invoke-virtual {v8, v0}, Laefy;->A(Ljava/util/List;)V

    .line 1240
    .line 1241
    .line 1242
    goto/16 :goto_14

    .line 1243
    .line 1244
    :pswitch_2e
    move-object v13, v10

    .line 1245
    and-int v0, v0, v16

    .line 1246
    .line 1247
    int-to-long v3, v0

    .line 1248
    invoke-static {v2, v3, v4}, Laegz;->f(Ljava/lang/Object;J)Ljava/util/List;

    .line 1249
    .line 1250
    .line 1251
    move-result-object v0

    .line 1252
    invoke-virtual {v8, v0}, Laefy;->C(Ljava/util/List;)V

    .line 1253
    .line 1254
    .line 1255
    goto/16 :goto_14

    .line 1256
    .line 1257
    :pswitch_2f
    move-object v13, v10

    .line 1258
    and-int v0, v0, v16

    .line 1259
    .line 1260
    int-to-long v3, v0

    .line 1261
    invoke-static {v2, v3, v4}, Laegz;->f(Ljava/lang/Object;J)Ljava/util/List;

    .line 1262
    .line 1263
    .line 1264
    move-result-object v0

    .line 1265
    invoke-virtual {v8, v0}, Laefy;->K(Ljava/util/List;)V

    .line 1266
    .line 1267
    .line 1268
    goto/16 :goto_14

    .line 1269
    .line 1270
    :pswitch_30
    move-object v13, v10

    .line 1271
    and-int v0, v0, v16

    .line 1272
    .line 1273
    int-to-long v3, v0

    .line 1274
    invoke-static {v2, v3, v4}, Laegz;->f(Ljava/lang/Object;J)Ljava/util/List;

    .line 1275
    .line 1276
    .line 1277
    move-result-object v0

    .line 1278
    invoke-virtual {v8, v0}, Laefy;->D(Ljava/util/List;)V

    .line 1279
    .line 1280
    .line 1281
    goto/16 :goto_14

    .line 1282
    .line 1283
    :pswitch_31
    move-object v13, v10

    .line 1284
    and-int v0, v0, v16

    .line 1285
    .line 1286
    int-to-long v3, v0

    .line 1287
    invoke-static {v2, v3, v4}, Laegz;->f(Ljava/lang/Object;J)Ljava/util/List;

    .line 1288
    .line 1289
    .line 1290
    move-result-object v0

    .line 1291
    invoke-virtual {v8, v0}, Laefy;->B(Ljava/util/List;)V

    .line 1292
    .line 1293
    .line 1294
    goto/16 :goto_14

    .line 1295
    .line 1296
    :pswitch_32
    move-object v13, v10

    .line 1297
    and-int v0, v0, v16

    .line 1298
    .line 1299
    int-to-long v3, v0

    .line 1300
    invoke-static {v2, v3, v4}, Laegz;->f(Ljava/lang/Object;J)Ljava/util/List;

    .line 1301
    .line 1302
    .line 1303
    move-result-object v0

    .line 1304
    invoke-virtual {v8, v0}, Laefy;->x(Ljava/util/List;)V

    .line 1305
    .line 1306
    .line 1307
    goto/16 :goto_14

    .line 1308
    .line 1309
    :pswitch_33
    move-object v13, v10

    .line 1310
    invoke-direct {v1, v2, v5}, Laehf;->r(Ljava/lang/Object;I)Ljava/lang/Object;

    .line 1311
    .line 1312
    .line 1313
    move-result-object v0

    .line 1314
    check-cast v0, Laehc;

    .line 1315
    .line 1316
    invoke-direct {v1, v5}, Laehf;->t(I)Laehl;

    .line 1317
    .line 1318
    .line 1319
    move-result-object v3

    .line 1320
    invoke-virtual {v8, v0, v3, v9}, Laefy;->t(Ljava/lang/Object;Laehl;Laegd;)V

    .line 1321
    .line 1322
    .line 1323
    invoke-direct {v1, v2, v5, v0}, Laehf;->A(Ljava/lang/Object;ILjava/lang/Object;)V

    .line 1324
    .line 1325
    .line 1326
    goto/16 :goto_14

    .line 1327
    .line 1328
    :pswitch_34
    move-object v13, v10

    .line 1329
    and-int v0, v0, v16

    .line 1330
    .line 1331
    invoke-virtual {v8}, Laefy;->m()J

    .line 1332
    .line 1333
    .line 1334
    move-result-wide v3

    .line 1335
    int-to-long v10, v0

    .line 1336
    invoke-static {v2, v10, v11, v3, v4}, Laeia;->n(Ljava/lang/Object;JJ)V

    .line 1337
    .line 1338
    .line 1339
    invoke-direct {v1, v2, v5}, Laehf;->y(Ljava/lang/Object;I)V

    .line 1340
    .line 1341
    .line 1342
    goto/16 :goto_14

    .line 1343
    .line 1344
    :pswitch_35
    move-object v13, v10

    .line 1345
    and-int v0, v0, v16

    .line 1346
    .line 1347
    invoke-virtual {v8}, Laefy;->h()I

    .line 1348
    .line 1349
    .line 1350
    move-result v3

    .line 1351
    sget-object v4, Laeia;->a:Laehz;

    .line 1352
    .line 1353
    int-to-long v10, v0

    .line 1354
    invoke-virtual {v4, v2, v10, v11, v3}, Laehz;->j(Ljava/lang/Object;JI)V

    .line 1355
    .line 1356
    .line 1357
    invoke-direct {v1, v2, v5}, Laehf;->y(Ljava/lang/Object;I)V

    .line 1358
    .line 1359
    .line 1360
    goto/16 :goto_14

    .line 1361
    .line 1362
    :pswitch_36
    move-object v13, v10

    .line 1363
    and-int v0, v0, v16

    .line 1364
    .line 1365
    invoke-virtual {v8}, Laefy;->l()J

    .line 1366
    .line 1367
    .line 1368
    move-result-wide v3

    .line 1369
    int-to-long v10, v0

    .line 1370
    invoke-static {v2, v10, v11, v3, v4}, Laeia;->n(Ljava/lang/Object;JJ)V

    .line 1371
    .line 1372
    .line 1373
    invoke-direct {v1, v2, v5}, Laehf;->y(Ljava/lang/Object;I)V

    .line 1374
    .line 1375
    .line 1376
    goto/16 :goto_14

    .line 1377
    .line 1378
    :pswitch_37
    move-object v13, v10

    .line 1379
    and-int v0, v0, v16

    .line 1380
    .line 1381
    invoke-virtual {v8}, Laefy;->g()I

    .line 1382
    .line 1383
    .line 1384
    move-result v3

    .line 1385
    sget-object v4, Laeia;->a:Laehz;

    .line 1386
    .line 1387
    int-to-long v10, v0

    .line 1388
    invoke-virtual {v4, v2, v10, v11, v3}, Laehz;->j(Ljava/lang/Object;JI)V

    .line 1389
    .line 1390
    .line 1391
    invoke-direct {v1, v2, v5}, Laehf;->y(Ljava/lang/Object;I)V

    .line 1392
    .line 1393
    .line 1394
    goto/16 :goto_14

    .line 1395
    .line 1396
    :pswitch_38
    move-object v13, v10

    .line 1397
    invoke-virtual {v8}, Laefy;->d()I

    .line 1398
    .line 1399
    .line 1400
    move-result v4

    .line 1401
    invoke-direct {v1, v5}, Laehf;->K(I)Laefh;

    .line 1402
    .line 1403
    .line 1404
    move-result-object v10

    .line 1405
    if-eqz v10, :cond_1a

    .line 1406
    .line 1407
    invoke-static {v4}, Laefh;->a(I)Z

    .line 1408
    .line 1409
    .line 1410
    move-result v10

    .line 1411
    if-nez v10, :cond_1a

    .line 1412
    .line 1413
    invoke-static {v2, v3, v4, v6}, Laehm;->n(Ljava/lang/Object;IILjava/lang/Object;)Ljava/lang/Object;

    .line 1414
    .line 1415
    .line 1416
    move-result-object v6

    .line 1417
    goto/16 :goto_14

    .line 1418
    .line 1419
    :cond_1a
    and-int v0, v0, v16

    .line 1420
    .line 1421
    sget-object v3, Laeia;->a:Laehz;

    .line 1422
    .line 1423
    int-to-long v10, v0

    .line 1424
    invoke-virtual {v3, v2, v10, v11, v4}, Laehz;->j(Ljava/lang/Object;JI)V

    .line 1425
    .line 1426
    .line 1427
    invoke-direct {v1, v2, v5}, Laehf;->y(Ljava/lang/Object;I)V

    .line 1428
    .line 1429
    .line 1430
    goto/16 :goto_14

    .line 1431
    .line 1432
    :pswitch_39
    move-object v13, v10

    .line 1433
    and-int v0, v0, v16

    .line 1434
    .line 1435
    invoke-virtual {v8}, Laefy;->i()I

    .line 1436
    .line 1437
    .line 1438
    move-result v3

    .line 1439
    sget-object v4, Laeia;->a:Laehz;

    .line 1440
    .line 1441
    int-to-long v10, v0

    .line 1442
    invoke-virtual {v4, v2, v10, v11, v3}, Laehz;->j(Ljava/lang/Object;JI)V

    .line 1443
    .line 1444
    .line 1445
    invoke-direct {v1, v2, v5}, Laehf;->y(Ljava/lang/Object;I)V

    .line 1446
    .line 1447
    .line 1448
    goto/16 :goto_14

    .line 1449
    .line 1450
    :pswitch_3a
    move-object v13, v10

    .line 1451
    and-int v0, v0, v16

    .line 1452
    .line 1453
    invoke-virtual {v8}, Laefy;->s()Laefu;

    .line 1454
    .line 1455
    .line 1456
    move-result-object v3

    .line 1457
    sget-object v4, Laeia;->a:Laehz;

    .line 1458
    .line 1459
    int-to-long v10, v0

    .line 1460
    invoke-virtual {v4, v2, v10, v11, v3}, Laehz;->l(Ljava/lang/Object;JLjava/lang/Object;)V

    .line 1461
    .line 1462
    .line 1463
    invoke-direct {v1, v2, v5}, Laehf;->y(Ljava/lang/Object;I)V

    .line 1464
    .line 1465
    .line 1466
    goto/16 :goto_14

    .line 1467
    .line 1468
    :pswitch_3b
    move-object v13, v10

    .line 1469
    invoke-direct {v1, v2, v5}, Laehf;->r(Ljava/lang/Object;I)Ljava/lang/Object;

    .line 1470
    .line 1471
    .line 1472
    move-result-object v0

    .line 1473
    check-cast v0, Laehc;

    .line 1474
    .line 1475
    invoke-direct {v1, v5}, Laehf;->t(I)Laehl;

    .line 1476
    .line 1477
    .line 1478
    move-result-object v3

    .line 1479
    invoke-virtual {v8, v0, v3, v9}, Laefy;->v(Ljava/lang/Object;Laehl;Laegd;)V

    .line 1480
    .line 1481
    .line 1482
    invoke-direct {v1, v2, v5, v0}, Laehf;->A(Ljava/lang/Object;ILjava/lang/Object;)V

    .line 1483
    .line 1484
    .line 1485
    goto/16 :goto_14

    .line 1486
    .line 1487
    :pswitch_3c
    move-object v13, v10

    .line 1488
    invoke-direct {v1, v2, v0, v8}, Laehf;->x(Ljava/lang/Object;ILaefy;)V

    .line 1489
    .line 1490
    .line 1491
    invoke-direct {v1, v2, v5}, Laehf;->y(Ljava/lang/Object;I)V

    .line 1492
    .line 1493
    .line 1494
    goto/16 :goto_14

    .line 1495
    .line 1496
    :pswitch_3d
    move-object v13, v10

    .line 1497
    and-int v0, v0, v16

    .line 1498
    .line 1499
    invoke-virtual {v8}, Laefy;->M()Z

    .line 1500
    .line 1501
    .line 1502
    move-result v3

    .line 1503
    int-to-long v10, v0

    .line 1504
    invoke-static {v2, v10, v11, v3}, Laeia;->h(Ljava/lang/Object;JZ)V

    .line 1505
    .line 1506
    .line 1507
    invoke-direct {v1, v2, v5}, Laehf;->y(Ljava/lang/Object;I)V

    .line 1508
    .line 1509
    .line 1510
    goto/16 :goto_14

    .line 1511
    .line 1512
    :pswitch_3e
    move-object v13, v10

    .line 1513
    and-int v0, v0, v16

    .line 1514
    .line 1515
    invoke-virtual {v8}, Laefy;->e()I

    .line 1516
    .line 1517
    .line 1518
    move-result v3

    .line 1519
    sget-object v4, Laeia;->a:Laehz;

    .line 1520
    .line 1521
    int-to-long v10, v0

    .line 1522
    invoke-virtual {v4, v2, v10, v11, v3}, Laehz;->j(Ljava/lang/Object;JI)V

    .line 1523
    .line 1524
    .line 1525
    invoke-direct {v1, v2, v5}, Laehf;->y(Ljava/lang/Object;I)V

    .line 1526
    .line 1527
    .line 1528
    goto/16 :goto_14

    .line 1529
    .line 1530
    :pswitch_3f
    move-object v13, v10

    .line 1531
    and-int v0, v0, v16

    .line 1532
    .line 1533
    invoke-virtual {v8}, Laefy;->j()J

    .line 1534
    .line 1535
    .line 1536
    move-result-wide v3

    .line 1537
    int-to-long v10, v0

    .line 1538
    invoke-static {v2, v10, v11, v3, v4}, Laeia;->n(Ljava/lang/Object;JJ)V

    .line 1539
    .line 1540
    .line 1541
    invoke-direct {v1, v2, v5}, Laehf;->y(Ljava/lang/Object;I)V

    .line 1542
    .line 1543
    .line 1544
    goto/16 :goto_14

    .line 1545
    .line 1546
    :pswitch_40
    move-object v13, v10

    .line 1547
    and-int v0, v0, v16

    .line 1548
    .line 1549
    invoke-virtual {v8}, Laefy;->f()I

    .line 1550
    .line 1551
    .line 1552
    move-result v3

    .line 1553
    sget-object v4, Laeia;->a:Laehz;

    .line 1554
    .line 1555
    int-to-long v10, v0

    .line 1556
    invoke-virtual {v4, v2, v10, v11, v3}, Laehz;->j(Ljava/lang/Object;JI)V

    .line 1557
    .line 1558
    .line 1559
    invoke-direct {v1, v2, v5}, Laehf;->y(Ljava/lang/Object;I)V

    .line 1560
    .line 1561
    .line 1562
    goto/16 :goto_14

    .line 1563
    .line 1564
    :pswitch_41
    move-object v13, v10

    .line 1565
    and-int v0, v0, v16

    .line 1566
    .line 1567
    invoke-virtual {v8}, Laefy;->n()J

    .line 1568
    .line 1569
    .line 1570
    move-result-wide v3

    .line 1571
    int-to-long v10, v0

    .line 1572
    invoke-static {v2, v10, v11, v3, v4}, Laeia;->n(Ljava/lang/Object;JJ)V

    .line 1573
    .line 1574
    .line 1575
    invoke-direct {v1, v2, v5}, Laehf;->y(Ljava/lang/Object;I)V

    .line 1576
    .line 1577
    .line 1578
    goto/16 :goto_14

    .line 1579
    .line 1580
    :pswitch_42
    move-object v13, v10

    .line 1581
    and-int v0, v0, v16

    .line 1582
    .line 1583
    invoke-virtual {v8}, Laefy;->k()J

    .line 1584
    .line 1585
    .line 1586
    move-result-wide v3

    .line 1587
    int-to-long v10, v0

    .line 1588
    invoke-static {v2, v10, v11, v3, v4}, Laeia;->n(Ljava/lang/Object;JJ)V

    .line 1589
    .line 1590
    .line 1591
    invoke-direct {v1, v2, v5}, Laehf;->y(Ljava/lang/Object;I)V

    .line 1592
    .line 1593
    .line 1594
    goto :goto_14

    .line 1595
    :pswitch_43
    move-object v13, v10

    .line 1596
    and-int v0, v0, v16

    .line 1597
    .line 1598
    invoke-virtual {v8}, Laefy;->b()F

    .line 1599
    .line 1600
    .line 1601
    move-result v3

    .line 1602
    int-to-long v10, v0

    .line 1603
    invoke-static {v2, v10, v11, v3}, Laeia;->l(Ljava/lang/Object;JF)V

    .line 1604
    .line 1605
    .line 1606
    invoke-direct {v1, v2, v5}, Laehf;->y(Ljava/lang/Object;I)V

    .line 1607
    .line 1608
    .line 1609
    goto :goto_14

    .line 1610
    :pswitch_44
    move-object v13, v10

    .line 1611
    and-int v0, v0, v16

    .line 1612
    .line 1613
    invoke-virtual {v8}, Laefy;->a()D

    .line 1614
    .line 1615
    .line 1616
    move-result-wide v3

    .line 1617
    int-to-long v10, v0

    .line 1618
    invoke-static {v2, v10, v11, v3, v4}, Laeia;->k(Ljava/lang/Object;JD)V

    .line 1619
    .line 1620
    .line 1621
    invoke-direct {v1, v2, v5}, Laehf;->y(Ljava/lang/Object;I)V

    .line 1622
    .line 1623
    .line 1624
    goto :goto_14

    .line 1625
    :cond_1b
    :goto_10
    const/4 v14, 0x0

    .line 1626
    invoke-virtual {v7, v6, v8, v14}, Laehu;->a(Ljava/lang/Object;Laefy;I)Z

    .line 1627
    .line 1628
    .line 1629
    move-result v0
    :try_end_c
    .catch Laegr; {:try_start_c .. :try_end_c} :catch_3
    .catchall {:try_start_c .. :try_end_c} :catchall_2

    .line 1630
    if-nez v0, :cond_1f

    .line 1631
    .line 1632
    iget v0, v1, Laehf;->k:I

    .line 1633
    .line 1634
    :goto_11
    iget v3, v1, Laehf;->l:I

    .line 1635
    .line 1636
    if-ge v0, v3, :cond_1d

    .line 1637
    .line 1638
    iget-object v3, v1, Laehf;->j:[I

    .line 1639
    .line 1640
    aget v3, v3, v0

    .line 1641
    .line 1642
    invoke-direct {v1, v2, v3, v6, v2}, Laehf;->L(Ljava/lang/Object;ILjava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 1643
    .line 1644
    .line 1645
    move-result-object v6

    .line 1646
    add-int/lit8 v0, v0, 0x1

    .line 1647
    .line 1648
    goto :goto_11

    .line 1649
    :catch_3
    :goto_12
    if-nez v6, :cond_1c

    .line 1650
    .line 1651
    :try_start_d
    invoke-static {v2}, Laehu;->e(Ljava/lang/Object;)Laehv;

    .line 1652
    .line 1653
    .line 1654
    move-result-object v0

    .line 1655
    move-object v6, v0

    .line 1656
    :cond_1c
    const/4 v14, 0x0

    .line 1657
    invoke-virtual {v7, v6, v8, v14}, Laehu;->a(Ljava/lang/Object;Laefy;I)Z

    .line 1658
    .line 1659
    .line 1660
    move-result v0
    :try_end_d
    .catchall {:try_start_d .. :try_end_d} :catchall_2

    .line 1661
    if-nez v0, :cond_1f

    .line 1662
    .line 1663
    iget v0, v1, Laehf;->k:I

    .line 1664
    .line 1665
    :goto_13
    iget v3, v1, Laehf;->l:I

    .line 1666
    .line 1667
    if-ge v0, v3, :cond_1d

    .line 1668
    .line 1669
    iget-object v3, v1, Laehf;->j:[I

    .line 1670
    .line 1671
    aget v3, v3, v0

    .line 1672
    .line 1673
    invoke-direct {v1, v2, v3, v6, v2}, Laehf;->L(Ljava/lang/Object;ILjava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 1674
    .line 1675
    .line 1676
    move-result-object v6

    .line 1677
    add-int/lit8 v0, v0, 0x1

    .line 1678
    .line 1679
    goto :goto_13

    .line 1680
    :cond_1d
    if-eqz v6, :cond_1e

    .line 1681
    .line 1682
    check-cast v6, Laehv;

    .line 1683
    .line 1684
    invoke-static {v2, v6}, Laehu;->d(Ljava/lang/Object;Laehv;)V

    .line 1685
    .line 1686
    .line 1687
    :cond_1e
    return-void

    .line 1688
    :cond_1f
    :goto_14
    move-object v10, v13

    .line 1689
    goto/16 :goto_0

    .line 1690
    .line 1691
    :catchall_2
    move-exception v0

    .line 1692
    iget v3, v1, Laehf;->k:I

    .line 1693
    .line 1694
    :goto_15
    iget v4, v1, Laehf;->l:I

    .line 1695
    .line 1696
    if-ge v3, v4, :cond_20

    .line 1697
    .line 1698
    iget-object v4, v1, Laehf;->j:[I

    .line 1699
    .line 1700
    aget v4, v4, v3

    .line 1701
    .line 1702
    invoke-direct {v1, v2, v4, v6, v2}, Laehf;->L(Ljava/lang/Object;ILjava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 1703
    .line 1704
    .line 1705
    move-result-object v6

    .line 1706
    add-int/lit8 v3, v3, 0x1

    .line 1707
    .line 1708
    goto :goto_15

    .line 1709
    :cond_20
    if-eqz v6, :cond_21

    .line 1710
    .line 1711
    check-cast v6, Laehv;

    .line 1712
    .line 1713
    invoke-static {v2, v6}, Laehu;->d(Ljava/lang/Object;Laehv;)V

    .line 1714
    .line 1715
    .line 1716
    :cond_21
    throw v0

    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_44
        :pswitch_43
        :pswitch_42
        :pswitch_41
        :pswitch_40
        :pswitch_3f
        :pswitch_3e
        :pswitch_3d
        :pswitch_3c
        :pswitch_3b
        :pswitch_3a
        :pswitch_39
        :pswitch_38
        :pswitch_37
        :pswitch_36
        :pswitch_35
        :pswitch_34
        :pswitch_33
        :pswitch_32
        :pswitch_31
        :pswitch_30
        :pswitch_2f
        :pswitch_2e
        :pswitch_2d
        :pswitch_2c
        :pswitch_2b
        :pswitch_2a
        :pswitch_29
        :pswitch_28
        :pswitch_27
        :pswitch_26
        :pswitch_25
        :pswitch_24
        :pswitch_23
        :pswitch_22
        :pswitch_21
        :pswitch_20
        :pswitch_1f
        :pswitch_1e
        :pswitch_1d
        :pswitch_1c
        :pswitch_1b
        :pswitch_1a
        :pswitch_19
        :pswitch_18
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

.method public final h(Ljava/lang/Object;Ljava/lang/Object;)Z
    .locals 6

    .line 1
    const/4 v0, 0x0

    .line 2
    move v1, v0

    .line 3
    :goto_0
    iget-object v2, p0, Laehf;->c:[I

    .line 4
    .line 5
    array-length v2, v2

    .line 6
    if-ge v1, v2, :cond_2

    .line 7
    .line 8
    invoke-direct {p0, v1}, Laehf;->n(I)I

    .line 9
    .line 10
    .line 11
    move-result v2

    .line 12
    ushr-int/lit8 v3, v2, 0x14

    .line 13
    .line 14
    and-int/lit16 v3, v3, 0xff

    .line 15
    .line 16
    const/16 v4, 0x32

    .line 17
    .line 18
    if-le v3, v4, :cond_0

    .line 19
    .line 20
    const/16 v4, 0x45

    .line 21
    .line 22
    if-lt v3, v4, :cond_1

    .line 23
    .line 24
    :cond_0
    invoke-static {v2}, Laehf;->o(I)J

    .line 25
    .line 26
    .line 27
    move-result-wide v4

    .line 28
    packed-switch v3, :pswitch_data_0

    .line 29
    .line 30
    .line 31
    goto/16 :goto_2

    .line 32
    .line 33
    :pswitch_0
    invoke-direct {p0, p1, p2, v1}, Laehf;->H(Ljava/lang/Object;Ljava/lang/Object;I)Z

    .line 34
    .line 35
    .line 36
    move-result v2

    .line 37
    if-eqz v2, :cond_6

    .line 38
    .line 39
    invoke-static {p1, v4, v5}, Laeia;->f(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 40
    .line 41
    .line 42
    move-result-object v2

    .line 43
    invoke-static {p2, v4, v5}, Laeia;->f(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 44
    .line 45
    .line 46
    move-result-object v3

    .line 47
    sget-object v4, Laehm;->a:Laehu;

    .line 48
    .line 49
    invoke-static {v2, v3}, La;->g(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 50
    .line 51
    .line 52
    move-result v2

    .line 53
    if-eqz v2, :cond_6

    .line 54
    .line 55
    goto/16 :goto_2

    .line 56
    .line 57
    :pswitch_1
    invoke-static {p1, v4, v5}, Laeia;->f(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 58
    .line 59
    .line 60
    move-result-object v2

    .line 61
    invoke-static {p2, v4, v5}, Laeia;->f(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 62
    .line 63
    .line 64
    move-result-object v3

    .line 65
    sget-object v4, Laehm;->a:Laehu;

    .line 66
    .line 67
    invoke-static {v2, v3}, La;->g(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 68
    .line 69
    .line 70
    move-result v2

    .line 71
    goto :goto_1

    .line 72
    :pswitch_2
    invoke-static {p1, v4, v5}, Laeia;->f(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 73
    .line 74
    .line 75
    move-result-object v2

    .line 76
    invoke-static {p2, v4, v5}, Laeia;->f(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 77
    .line 78
    .line 79
    move-result-object v3

    .line 80
    sget-object v4, Laehm;->a:Laehu;

    .line 81
    .line 82
    invoke-static {v2, v3}, La;->g(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 83
    .line 84
    .line 85
    move-result v2

    .line 86
    :goto_1
    if-nez v2, :cond_1

    .line 87
    .line 88
    return v0

    .line 89
    :pswitch_3
    invoke-direct {p0, p1, p2, v1}, Laehf;->C(Ljava/lang/Object;Ljava/lang/Object;I)Z

    .line 90
    .line 91
    .line 92
    move-result v2

    .line 93
    if-eqz v2, :cond_6

    .line 94
    .line 95
    invoke-static {p1, v4, v5}, Laeia;->f(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 96
    .line 97
    .line 98
    move-result-object v2

    .line 99
    invoke-static {p2, v4, v5}, Laeia;->f(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 100
    .line 101
    .line 102
    move-result-object v3

    .line 103
    sget-object v4, Laehm;->a:Laehu;

    .line 104
    .line 105
    invoke-static {v2, v3}, La;->g(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 106
    .line 107
    .line 108
    move-result v2

    .line 109
    if-eqz v2, :cond_6

    .line 110
    .line 111
    goto/16 :goto_2

    .line 112
    .line 113
    :pswitch_4
    invoke-direct {p0, p1, p2, v1}, Laehf;->C(Ljava/lang/Object;Ljava/lang/Object;I)Z

    .line 114
    .line 115
    .line 116
    move-result v2

    .line 117
    if-eqz v2, :cond_6

    .line 118
    .line 119
    invoke-static {p1, v4, v5}, Laeia;->d(Ljava/lang/Object;J)J

    .line 120
    .line 121
    .line 122
    move-result-wide v2

    .line 123
    invoke-static {p2, v4, v5}, Laeia;->d(Ljava/lang/Object;J)J

    .line 124
    .line 125
    .line 126
    move-result-wide v4

    .line 127
    cmp-long v2, v2, v4

    .line 128
    .line 129
    if-nez v2, :cond_6

    .line 130
    .line 131
    goto/16 :goto_2

    .line 132
    .line 133
    :pswitch_5
    invoke-direct {p0, p1, p2, v1}, Laehf;->C(Ljava/lang/Object;Ljava/lang/Object;I)Z

    .line 134
    .line 135
    .line 136
    move-result v2

    .line 137
    if-eqz v2, :cond_6

    .line 138
    .line 139
    invoke-static {p1, v4, v5}, Laeia;->c(Ljava/lang/Object;J)I

    .line 140
    .line 141
    .line 142
    move-result v2

    .line 143
    invoke-static {p2, v4, v5}, Laeia;->c(Ljava/lang/Object;J)I

    .line 144
    .line 145
    .line 146
    move-result v3

    .line 147
    if-ne v2, v3, :cond_6

    .line 148
    .line 149
    goto/16 :goto_2

    .line 150
    .line 151
    :pswitch_6
    invoke-direct {p0, p1, p2, v1}, Laehf;->C(Ljava/lang/Object;Ljava/lang/Object;I)Z

    .line 152
    .line 153
    .line 154
    move-result v2

    .line 155
    if-eqz v2, :cond_6

    .line 156
    .line 157
    invoke-static {p1, v4, v5}, Laeia;->d(Ljava/lang/Object;J)J

    .line 158
    .line 159
    .line 160
    move-result-wide v2

    .line 161
    invoke-static {p2, v4, v5}, Laeia;->d(Ljava/lang/Object;J)J

    .line 162
    .line 163
    .line 164
    move-result-wide v4

    .line 165
    cmp-long v2, v2, v4

    .line 166
    .line 167
    if-nez v2, :cond_6

    .line 168
    .line 169
    goto/16 :goto_2

    .line 170
    .line 171
    :pswitch_7
    invoke-direct {p0, p1, p2, v1}, Laehf;->C(Ljava/lang/Object;Ljava/lang/Object;I)Z

    .line 172
    .line 173
    .line 174
    move-result v2

    .line 175
    if-eqz v2, :cond_6

    .line 176
    .line 177
    invoke-static {p1, v4, v5}, Laeia;->c(Ljava/lang/Object;J)I

    .line 178
    .line 179
    .line 180
    move-result v2

    .line 181
    invoke-static {p2, v4, v5}, Laeia;->c(Ljava/lang/Object;J)I

    .line 182
    .line 183
    .line 184
    move-result v3

    .line 185
    if-ne v2, v3, :cond_6

    .line 186
    .line 187
    goto/16 :goto_2

    .line 188
    .line 189
    :pswitch_8
    invoke-direct {p0, p1, p2, v1}, Laehf;->C(Ljava/lang/Object;Ljava/lang/Object;I)Z

    .line 190
    .line 191
    .line 192
    move-result v2

    .line 193
    if-eqz v2, :cond_6

    .line 194
    .line 195
    invoke-static {p1, v4, v5}, Laeia;->c(Ljava/lang/Object;J)I

    .line 196
    .line 197
    .line 198
    move-result v2

    .line 199
    invoke-static {p2, v4, v5}, Laeia;->c(Ljava/lang/Object;J)I

    .line 200
    .line 201
    .line 202
    move-result v3

    .line 203
    if-ne v2, v3, :cond_6

    .line 204
    .line 205
    goto/16 :goto_2

    .line 206
    .line 207
    :pswitch_9
    invoke-direct {p0, p1, p2, v1}, Laehf;->C(Ljava/lang/Object;Ljava/lang/Object;I)Z

    .line 208
    .line 209
    .line 210
    move-result v2

    .line 211
    if-eqz v2, :cond_6

    .line 212
    .line 213
    invoke-static {p1, v4, v5}, Laeia;->c(Ljava/lang/Object;J)I

    .line 214
    .line 215
    .line 216
    move-result v2

    .line 217
    invoke-static {p2, v4, v5}, Laeia;->c(Ljava/lang/Object;J)I

    .line 218
    .line 219
    .line 220
    move-result v3

    .line 221
    if-ne v2, v3, :cond_6

    .line 222
    .line 223
    goto/16 :goto_2

    .line 224
    .line 225
    :pswitch_a
    invoke-direct {p0, p1, p2, v1}, Laehf;->C(Ljava/lang/Object;Ljava/lang/Object;I)Z

    .line 226
    .line 227
    .line 228
    move-result v2

    .line 229
    if-eqz v2, :cond_6

    .line 230
    .line 231
    invoke-static {p1, v4, v5}, Laeia;->f(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 232
    .line 233
    .line 234
    move-result-object v2

    .line 235
    invoke-static {p2, v4, v5}, Laeia;->f(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 236
    .line 237
    .line 238
    move-result-object v3

    .line 239
    sget-object v4, Laehm;->a:Laehu;

    .line 240
    .line 241
    invoke-static {v2, v3}, La;->g(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 242
    .line 243
    .line 244
    move-result v2

    .line 245
    if-eqz v2, :cond_6

    .line 246
    .line 247
    goto/16 :goto_2

    .line 248
    .line 249
    :pswitch_b
    invoke-direct {p0, p1, p2, v1}, Laehf;->C(Ljava/lang/Object;Ljava/lang/Object;I)Z

    .line 250
    .line 251
    .line 252
    move-result v2

    .line 253
    if-eqz v2, :cond_6

    .line 254
    .line 255
    invoke-static {p1, v4, v5}, Laeia;->f(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 256
    .line 257
    .line 258
    move-result-object v2

    .line 259
    invoke-static {p2, v4, v5}, Laeia;->f(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 260
    .line 261
    .line 262
    move-result-object v3

    .line 263
    sget-object v4, Laehm;->a:Laehu;

    .line 264
    .line 265
    invoke-static {v2, v3}, La;->g(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 266
    .line 267
    .line 268
    move-result v2

    .line 269
    if-eqz v2, :cond_6

    .line 270
    .line 271
    goto/16 :goto_2

    .line 272
    .line 273
    :pswitch_c
    invoke-direct {p0, p1, p2, v1}, Laehf;->C(Ljava/lang/Object;Ljava/lang/Object;I)Z

    .line 274
    .line 275
    .line 276
    move-result v2

    .line 277
    if-eqz v2, :cond_6

    .line 278
    .line 279
    invoke-static {p1, v4, v5}, Laeia;->f(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 280
    .line 281
    .line 282
    move-result-object v2

    .line 283
    invoke-static {p2, v4, v5}, Laeia;->f(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 284
    .line 285
    .line 286
    move-result-object v3

    .line 287
    sget-object v4, Laehm;->a:Laehu;

    .line 288
    .line 289
    invoke-static {v2, v3}, La;->g(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 290
    .line 291
    .line 292
    move-result v2

    .line 293
    if-eqz v2, :cond_6

    .line 294
    .line 295
    goto/16 :goto_2

    .line 296
    .line 297
    :pswitch_d
    invoke-direct {p0, p1, p2, v1}, Laehf;->C(Ljava/lang/Object;Ljava/lang/Object;I)Z

    .line 298
    .line 299
    .line 300
    move-result v2

    .line 301
    if-eqz v2, :cond_6

    .line 302
    .line 303
    invoke-static {p1, v4, v5}, Laeia;->q(Ljava/lang/Object;J)Z

    .line 304
    .line 305
    .line 306
    move-result v2

    .line 307
    invoke-static {p2, v4, v5}, Laeia;->q(Ljava/lang/Object;J)Z

    .line 308
    .line 309
    .line 310
    move-result v3

    .line 311
    if-ne v2, v3, :cond_6

    .line 312
    .line 313
    goto/16 :goto_2

    .line 314
    .line 315
    :pswitch_e
    invoke-direct {p0, p1, p2, v1}, Laehf;->C(Ljava/lang/Object;Ljava/lang/Object;I)Z

    .line 316
    .line 317
    .line 318
    move-result v2

    .line 319
    if-eqz v2, :cond_6

    .line 320
    .line 321
    invoke-static {p1, v4, v5}, Laeia;->c(Ljava/lang/Object;J)I

    .line 322
    .line 323
    .line 324
    move-result v2

    .line 325
    invoke-static {p2, v4, v5}, Laeia;->c(Ljava/lang/Object;J)I

    .line 326
    .line 327
    .line 328
    move-result v3

    .line 329
    if-ne v2, v3, :cond_6

    .line 330
    .line 331
    goto/16 :goto_2

    .line 332
    .line 333
    :pswitch_f
    invoke-direct {p0, p1, p2, v1}, Laehf;->C(Ljava/lang/Object;Ljava/lang/Object;I)Z

    .line 334
    .line 335
    .line 336
    move-result v2

    .line 337
    if-eqz v2, :cond_6

    .line 338
    .line 339
    invoke-static {p1, v4, v5}, Laeia;->d(Ljava/lang/Object;J)J

    .line 340
    .line 341
    .line 342
    move-result-wide v2

    .line 343
    invoke-static {p2, v4, v5}, Laeia;->d(Ljava/lang/Object;J)J

    .line 344
    .line 345
    .line 346
    move-result-wide v4

    .line 347
    cmp-long v2, v2, v4

    .line 348
    .line 349
    if-nez v2, :cond_6

    .line 350
    .line 351
    goto :goto_2

    .line 352
    :pswitch_10
    invoke-direct {p0, p1, p2, v1}, Laehf;->C(Ljava/lang/Object;Ljava/lang/Object;I)Z

    .line 353
    .line 354
    .line 355
    move-result v2

    .line 356
    if-eqz v2, :cond_6

    .line 357
    .line 358
    invoke-static {p1, v4, v5}, Laeia;->c(Ljava/lang/Object;J)I

    .line 359
    .line 360
    .line 361
    move-result v2

    .line 362
    invoke-static {p2, v4, v5}, Laeia;->c(Ljava/lang/Object;J)I

    .line 363
    .line 364
    .line 365
    move-result v3

    .line 366
    if-ne v2, v3, :cond_6

    .line 367
    .line 368
    goto :goto_2

    .line 369
    :pswitch_11
    invoke-direct {p0, p1, p2, v1}, Laehf;->C(Ljava/lang/Object;Ljava/lang/Object;I)Z

    .line 370
    .line 371
    .line 372
    move-result v2

    .line 373
    if-eqz v2, :cond_6

    .line 374
    .line 375
    invoke-static {p1, v4, v5}, Laeia;->d(Ljava/lang/Object;J)J

    .line 376
    .line 377
    .line 378
    move-result-wide v2

    .line 379
    invoke-static {p2, v4, v5}, Laeia;->d(Ljava/lang/Object;J)J

    .line 380
    .line 381
    .line 382
    move-result-wide v4

    .line 383
    cmp-long v2, v2, v4

    .line 384
    .line 385
    if-nez v2, :cond_6

    .line 386
    .line 387
    goto :goto_2

    .line 388
    :pswitch_12
    invoke-direct {p0, p1, p2, v1}, Laehf;->C(Ljava/lang/Object;Ljava/lang/Object;I)Z

    .line 389
    .line 390
    .line 391
    move-result v2

    .line 392
    if-eqz v2, :cond_6

    .line 393
    .line 394
    invoke-static {p1, v4, v5}, Laeia;->d(Ljava/lang/Object;J)J

    .line 395
    .line 396
    .line 397
    move-result-wide v2

    .line 398
    invoke-static {p2, v4, v5}, Laeia;->d(Ljava/lang/Object;J)J

    .line 399
    .line 400
    .line 401
    move-result-wide v4

    .line 402
    cmp-long v2, v2, v4

    .line 403
    .line 404
    if-nez v2, :cond_6

    .line 405
    .line 406
    goto :goto_2

    .line 407
    :pswitch_13
    invoke-direct {p0, p1, p2, v1}, Laehf;->C(Ljava/lang/Object;Ljava/lang/Object;I)Z

    .line 408
    .line 409
    .line 410
    move-result v2

    .line 411
    if-eqz v2, :cond_6

    .line 412
    .line 413
    invoke-static {p1, v4, v5}, Laeia;->b(Ljava/lang/Object;J)F

    .line 414
    .line 415
    .line 416
    move-result v2

    .line 417
    invoke-static {v2}, Ljava/lang/Float;->floatToIntBits(F)I

    .line 418
    .line 419
    .line 420
    move-result v2

    .line 421
    invoke-static {p2, v4, v5}, Laeia;->b(Ljava/lang/Object;J)F

    .line 422
    .line 423
    .line 424
    move-result v3

    .line 425
    invoke-static {v3}, Ljava/lang/Float;->floatToIntBits(F)I

    .line 426
    .line 427
    .line 428
    move-result v3

    .line 429
    if-ne v2, v3, :cond_6

    .line 430
    .line 431
    goto :goto_2

    .line 432
    :pswitch_14
    invoke-direct {p0, p1, p2, v1}, Laehf;->C(Ljava/lang/Object;Ljava/lang/Object;I)Z

    .line 433
    .line 434
    .line 435
    move-result v2

    .line 436
    if-eqz v2, :cond_6

    .line 437
    .line 438
    invoke-static {p1, v4, v5}, Laeia;->a(Ljava/lang/Object;J)D

    .line 439
    .line 440
    .line 441
    move-result-wide v2

    .line 442
    invoke-static {v2, v3}, Ljava/lang/Double;->doubleToLongBits(D)J

    .line 443
    .line 444
    .line 445
    move-result-wide v2

    .line 446
    invoke-static {p2, v4, v5}, Laeia;->a(Ljava/lang/Object;J)D

    .line 447
    .line 448
    .line 449
    move-result-wide v4

    .line 450
    invoke-static {v4, v5}, Ljava/lang/Double;->doubleToLongBits(D)J

    .line 451
    .line 452
    .line 453
    move-result-wide v4

    .line 454
    cmp-long v2, v2, v4

    .line 455
    .line 456
    if-nez v2, :cond_6

    .line 457
    .line 458
    :cond_1
    :goto_2
    add-int/lit8 v1, v1, 0x3

    .line 459
    .line 460
    goto/16 :goto_0

    .line 461
    .line 462
    :cond_2
    iget v1, p0, Laehf;->l:I

    .line 463
    .line 464
    :goto_3
    iget-object v2, p0, Laehf;->j:[I

    .line 465
    .line 466
    array-length v3, v2

    .line 467
    if-ge v1, v3, :cond_4

    .line 468
    .line 469
    aget v2, v2, v1

    .line 470
    .line 471
    invoke-direct {p0, p1, p2, v2}, Laehf;->H(Ljava/lang/Object;Ljava/lang/Object;I)Z

    .line 472
    .line 473
    .line 474
    move-result v3

    .line 475
    if-eqz v3, :cond_6

    .line 476
    .line 477
    invoke-direct {p0, p1, v0, v2}, Laehf;->I(Ljava/lang/Object;II)Z

    .line 478
    .line 479
    .line 480
    move-result v3

    .line 481
    if-nez v3, :cond_3

    .line 482
    .line 483
    invoke-direct {p0, v2}, Laehf;->n(I)I

    .line 484
    .line 485
    .line 486
    move-result v2

    .line 487
    invoke-static {v2}, Laehf;->o(I)J

    .line 488
    .line 489
    .line 490
    move-result-wide v2

    .line 491
    invoke-static {p1, v2, v3}, Laeia;->f(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 492
    .line 493
    .line 494
    move-result-object v4

    .line 495
    invoke-static {p2, v2, v3}, Laeia;->f(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 496
    .line 497
    .line 498
    move-result-object v2

    .line 499
    sget-object v3, Laehm;->a:Laehu;

    .line 500
    .line 501
    invoke-static {v4, v2}, La;->g(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 502
    .line 503
    .line 504
    move-result v2

    .line 505
    if-eqz v2, :cond_6

    .line 506
    .line 507
    :cond_3
    add-int/lit8 v1, v1, 0x1

    .line 508
    .line 509
    goto :goto_3

    .line 510
    :cond_4
    invoke-static {p1}, Laehu;->c(Ljava/lang/Object;)Laehv;

    .line 511
    .line 512
    .line 513
    move-result-object v1

    .line 514
    invoke-static {p2}, Laehu;->c(Ljava/lang/Object;)Laehv;

    .line 515
    .line 516
    .line 517
    move-result-object v2

    .line 518
    invoke-virtual {v1, v2}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 519
    .line 520
    .line 521
    move-result v1

    .line 522
    if-eqz v1, :cond_6

    .line 523
    .line 524
    iget-boolean p0, p0, Laehf;->h:Z

    .line 525
    .line 526
    if-eqz p0, :cond_5

    .line 527
    .line 528
    invoke-static {p1}, Laegz;->g(Ljava/lang/Object;)Laegf;

    .line 529
    .line 530
    .line 531
    move-result-object p0

    .line 532
    invoke-static {p2}, Laegz;->g(Ljava/lang/Object;)Laegf;

    .line 533
    .line 534
    .line 535
    move-result-object p1

    .line 536
    invoke-virtual {p0, p1}, Laegf;->equals(Ljava/lang/Object;)Z

    .line 537
    .line 538
    .line 539
    move-result v0

    .line 540
    goto :goto_4

    .line 541
    :cond_5
    const/4 v0, 0x1

    .line 542
    :cond_6
    :goto_4
    return v0

    .line 543
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_14
        :pswitch_13
        :pswitch_12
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
        :pswitch_2
        :pswitch_2
        :pswitch_2
        :pswitch_2
        :pswitch_2
        :pswitch_2
        :pswitch_2
        :pswitch_2
        :pswitch_2
        :pswitch_2
        :pswitch_2
        :pswitch_2
        :pswitch_2
        :pswitch_2
        :pswitch_2
        :pswitch_2
        :pswitch_2
        :pswitch_2
        :pswitch_2
        :pswitch_2
        :pswitch_2
        :pswitch_2
        :pswitch_2
        :pswitch_2
        :pswitch_2
        :pswitch_2
        :pswitch_2
        :pswitch_2
        :pswitch_2
        :pswitch_2
        :pswitch_2
        :pswitch_1
        :pswitch_0
        :pswitch_0
        :pswitch_0
        :pswitch_0
        :pswitch_0
        :pswitch_0
        :pswitch_0
        :pswitch_0
        :pswitch_0
        :pswitch_0
        :pswitch_0
        :pswitch_0
        :pswitch_0
        :pswitch_0
        :pswitch_0
        :pswitch_0
        :pswitch_0
        :pswitch_0
    .end packed-switch
.end method

.method public final i(Ljava/lang/Object;)Z
    .locals 13

    .line 1
    const/4 v0, 0x0

    .line 2
    const v1, 0xfffff

    .line 3
    .line 4
    .line 5
    move v2, v0

    .line 6
    move v4, v2

    .line 7
    move v3, v1

    .line 8
    :goto_0
    iget v5, p0, Laehf;->k:I

    .line 9
    .line 10
    const/4 v6, 0x1

    .line 11
    if-ge v2, v5, :cond_8

    .line 12
    .line 13
    iget-object v5, p0, Laehf;->j:[I

    .line 14
    .line 15
    aget v9, v5, v2

    .line 16
    .line 17
    invoke-direct {p0, v9}, Laehf;->n(I)I

    .line 18
    .line 19
    .line 20
    move-result v5

    .line 21
    iget-object v7, p0, Laehf;->c:[I

    .line 22
    .line 23
    add-int/lit8 v8, v9, 0x2

    .line 24
    .line 25
    aget v7, v7, v8

    .line 26
    .line 27
    and-int v8, v7, v1

    .line 28
    .line 29
    ushr-int/lit8 v7, v7, 0x14

    .line 30
    .line 31
    shl-int v12, v6, v7

    .line 32
    .line 33
    if-eq v8, v3, :cond_1

    .line 34
    .line 35
    if-eq v8, v1, :cond_0

    .line 36
    .line 37
    int-to-long v3, v8

    .line 38
    sget-object v6, Laehf;->b:Lsun/misc/Unsafe;

    .line 39
    .line 40
    invoke-virtual {v6, p1, v3, v4}, Lsun/misc/Unsafe;->getInt(Ljava/lang/Object;J)I

    .line 41
    .line 42
    .line 43
    move-result v4

    .line 44
    :cond_0
    move v11, v4

    .line 45
    move v10, v8

    .line 46
    goto :goto_1

    .line 47
    :cond_1
    move v10, v3

    .line 48
    move v11, v4

    .line 49
    :goto_1
    const/high16 v3, 0x10000000

    .line 50
    .line 51
    and-int/2addr v3, v5

    .line 52
    move-object v7, p0

    .line 53
    move-object v8, p1

    .line 54
    if-eqz v3, :cond_2

    .line 55
    .line 56
    invoke-direct/range {v7 .. v12}, Laehf;->E(Ljava/lang/Object;IIII)Z

    .line 57
    .line 58
    .line 59
    move-result p0

    .line 60
    if-eqz p0, :cond_a

    .line 61
    .line 62
    :cond_2
    ushr-int/lit8 p0, v5, 0x14

    .line 63
    .line 64
    and-int/lit16 p0, p0, 0xff

    .line 65
    .line 66
    const/16 p1, 0x9

    .line 67
    .line 68
    if-eq p0, p1, :cond_6

    .line 69
    .line 70
    const/16 p1, 0x11

    .line 71
    .line 72
    if-eq p0, p1, :cond_6

    .line 73
    .line 74
    const/16 p1, 0x1b

    .line 75
    .line 76
    if-eq p0, p1, :cond_5

    .line 77
    .line 78
    const/16 p1, 0x3c

    .line 79
    .line 80
    if-eq p0, p1, :cond_4

    .line 81
    .line 82
    const/16 p1, 0x44

    .line 83
    .line 84
    if-eq p0, p1, :cond_4

    .line 85
    .line 86
    const/16 p1, 0x31

    .line 87
    .line 88
    if-eq p0, p1, :cond_5

    .line 89
    .line 90
    const/16 p1, 0x32

    .line 91
    .line 92
    if-ne p0, p1, :cond_7

    .line 93
    .line 94
    invoke-static {v5}, Laehf;->o(I)J

    .line 95
    .line 96
    .line 97
    move-result-wide p0

    .line 98
    invoke-static {v8, p0, p1}, Laeia;->f(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 99
    .line 100
    .line 101
    move-result-object p0

    .line 102
    check-cast p0, Laegy;

    .line 103
    .line 104
    invoke-interface {p0}, Ljava/util/Map;->isEmpty()Z

    .line 105
    .line 106
    .line 107
    move-result p1

    .line 108
    if-nez p1, :cond_7

    .line 109
    .line 110
    invoke-direct {v7, v9}, Laehf;->q(I)Ljava/lang/Object;

    .line 111
    .line 112
    .line 113
    move-result-object p1

    .line 114
    invoke-static {p1}, Laegz;->d(Ljava/lang/Object;)Laegx;

    .line 115
    .line 116
    .line 117
    move-result-object p1

    .line 118
    iget-object p1, p1, Laegx;->d:Ljava/lang/Object;

    .line 119
    .line 120
    sget-object v3, Laeif;->i:Laeif;

    .line 121
    .line 122
    check-cast p1, Laeie;

    .line 123
    .line 124
    iget-object p1, p1, Laeie;->s:Laeif;

    .line 125
    .line 126
    if-ne p1, v3, :cond_7

    .line 127
    .line 128
    invoke-interface {p0}, Ljava/util/Map;->values()Ljava/util/Collection;

    .line 129
    .line 130
    .line 131
    move-result-object p0

    .line 132
    invoke-interface {p0}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 133
    .line 134
    .line 135
    move-result-object p0

    .line 136
    const/4 p1, 0x0

    .line 137
    :goto_2
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 138
    .line 139
    .line 140
    move-result v3

    .line 141
    if-eqz v3, :cond_7

    .line 142
    .line 143
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 144
    .line 145
    .line 146
    move-result-object v3

    .line 147
    if-nez p1, :cond_3

    .line 148
    .line 149
    sget-object p1, Laehi;->a:Laehi;

    .line 150
    .line 151
    move-object v4, v3

    .line 152
    check-cast v4, Laegl;

    .line 153
    .line 154
    invoke-virtual {v4}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 155
    .line 156
    .line 157
    move-result-object v4

    .line 158
    invoke-virtual {p1, v4}, Laehi;->a(Ljava/lang/Class;)Laehl;

    .line 159
    .line 160
    .line 161
    move-result-object p1

    .line 162
    :cond_3
    invoke-interface {p1, v3}, Laehl;->i(Ljava/lang/Object;)Z

    .line 163
    .line 164
    .line 165
    move-result v3

    .line 166
    if-eqz v3, :cond_a

    .line 167
    .line 168
    goto :goto_2

    .line 169
    :cond_4
    invoke-direct {v7, v9}, Laehf;->k(I)I

    .line 170
    .line 171
    .line 172
    move-result p0

    .line 173
    invoke-direct {v7, v8, p0, v9}, Laehf;->I(Ljava/lang/Object;II)Z

    .line 174
    .line 175
    .line 176
    move-result p0

    .line 177
    if-eqz p0, :cond_7

    .line 178
    .line 179
    invoke-direct {v7, v9}, Laehf;->t(I)Laehl;

    .line 180
    .line 181
    .line 182
    move-result-object p0

    .line 183
    invoke-static {v8, v5, p0}, Laehf;->F(Ljava/lang/Object;ILaehl;)Z

    .line 184
    .line 185
    .line 186
    move-result p0

    .line 187
    if-nez p0, :cond_7

    .line 188
    .line 189
    goto :goto_4

    .line 190
    :cond_5
    invoke-static {v5}, Laehf;->o(I)J

    .line 191
    .line 192
    .line 193
    move-result-wide p0

    .line 194
    invoke-static {v8, p0, p1}, Laeia;->f(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 195
    .line 196
    .line 197
    move-result-object p0

    .line 198
    check-cast p0, Ljava/util/List;

    .line 199
    .line 200
    invoke-interface {p0}, Ljava/util/List;->isEmpty()Z

    .line 201
    .line 202
    .line 203
    move-result p1

    .line 204
    if-nez p1, :cond_7

    .line 205
    .line 206
    invoke-direct {v7, v9}, Laehf;->t(I)Laehl;

    .line 207
    .line 208
    .line 209
    move-result-object p1

    .line 210
    move v3, v0

    .line 211
    :goto_3
    invoke-interface {p0}, Ljava/util/List;->size()I

    .line 212
    .line 213
    .line 214
    move-result v4

    .line 215
    if-ge v3, v4, :cond_7

    .line 216
    .line 217
    invoke-interface {p0, v3}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 218
    .line 219
    .line 220
    move-result-object v4

    .line 221
    invoke-interface {p1, v4}, Laehl;->i(Ljava/lang/Object;)Z

    .line 222
    .line 223
    .line 224
    move-result v4

    .line 225
    if-eqz v4, :cond_a

    .line 226
    .line 227
    add-int/lit8 v3, v3, 0x1

    .line 228
    .line 229
    goto :goto_3

    .line 230
    :cond_6
    invoke-direct/range {v7 .. v12}, Laehf;->E(Ljava/lang/Object;IIII)Z

    .line 231
    .line 232
    .line 233
    move-result p0

    .line 234
    if-eqz p0, :cond_7

    .line 235
    .line 236
    invoke-direct {v7, v9}, Laehf;->t(I)Laehl;

    .line 237
    .line 238
    .line 239
    move-result-object p0

    .line 240
    invoke-static {v8, v5, p0}, Laehf;->F(Ljava/lang/Object;ILaehl;)Z

    .line 241
    .line 242
    .line 243
    move-result p0

    .line 244
    if-eqz p0, :cond_a

    .line 245
    .line 246
    :cond_7
    add-int/lit8 v2, v2, 0x1

    .line 247
    .line 248
    move-object p0, v7

    .line 249
    move-object p1, v8

    .line 250
    move v3, v10

    .line 251
    move v4, v11

    .line 252
    goto/16 :goto_0

    .line 253
    .line 254
    :cond_8
    move-object v7, p0

    .line 255
    move-object v8, p1

    .line 256
    iget-boolean p0, v7, Laehf;->h:Z

    .line 257
    .line 258
    if-eqz p0, :cond_9

    .line 259
    .line 260
    invoke-static {v8}, Laegz;->g(Ljava/lang/Object;)Laegf;

    .line 261
    .line 262
    .line 263
    move-result-object p0

    .line 264
    invoke-virtual {p0}, Laegf;->f()V

    .line 265
    .line 266
    .line 267
    :cond_9
    move v0, v6

    .line 268
    :cond_a
    :goto_4
    return v0
.end method

.method public final j(Ljava/lang/Object;Laaqk;)V
    .locals 19

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    move-object/from16 v6, p2

    .line 6
    .line 7
    iget-boolean v2, v0, Laehf;->h:Z

    .line 8
    .line 9
    if-eqz v2, :cond_0

    .line 10
    .line 11
    invoke-static {v1}, Laegz;->g(Ljava/lang/Object;)Laegf;

    .line 12
    .line 13
    .line 14
    move-result-object v2

    .line 15
    invoke-virtual {v2}, Laegf;->d()Z

    .line 16
    .line 17
    .line 18
    move-result v3

    .line 19
    if-nez v3, :cond_0

    .line 20
    .line 21
    invoke-virtual {v2}, Laegf;->b()Ljava/util/Iterator;

    .line 22
    .line 23
    .line 24
    move-result-object v2

    .line 25
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 26
    .line 27
    .line 28
    move-result-object v2

    .line 29
    check-cast v2, Ljava/util/Map$Entry;

    .line 30
    .line 31
    move-object v8, v2

    .line 32
    goto :goto_0

    .line 33
    :cond_0
    const/4 v8, 0x0

    .line 34
    :goto_0
    iget-object v9, v0, Laehf;->c:[I

    .line 35
    .line 36
    sget-object v10, Laehf;->b:Lsun/misc/Unsafe;

    .line 37
    .line 38
    const v11, 0xfffff

    .line 39
    .line 40
    .line 41
    move v3, v11

    .line 42
    const/4 v2, 0x0

    .line 43
    const/4 v4, 0x0

    .line 44
    :goto_1
    array-length v5, v9

    .line 45
    if-ge v2, v5, :cond_9

    .line 46
    .line 47
    invoke-direct {v0, v2}, Laehf;->n(I)I

    .line 48
    .line 49
    .line 50
    move-result v5

    .line 51
    invoke-direct {v0, v2}, Laehf;->k(I)I

    .line 52
    .line 53
    .line 54
    move-result v13

    .line 55
    ushr-int/lit8 v14, v5, 0x14

    .line 56
    .line 57
    and-int/lit16 v14, v14, 0xff

    .line 58
    .line 59
    const/16 v15, 0x11

    .line 60
    .line 61
    const/16 v16, 0x0

    .line 62
    .line 63
    const/4 v7, 0x1

    .line 64
    if-gt v14, v15, :cond_3

    .line 65
    .line 66
    add-int/lit8 v15, v2, 0x2

    .line 67
    .line 68
    aget v15, v9, v15

    .line 69
    .line 70
    and-int v12, v15, v11

    .line 71
    .line 72
    if-eq v12, v3, :cond_2

    .line 73
    .line 74
    if-ne v12, v11, :cond_1

    .line 75
    .line 76
    const/4 v3, 0x0

    .line 77
    goto :goto_2

    .line 78
    :cond_1
    int-to-long v3, v12

    .line 79
    invoke-virtual {v10, v1, v3, v4}, Lsun/misc/Unsafe;->getInt(Ljava/lang/Object;J)I

    .line 80
    .line 81
    .line 82
    move-result v3

    .line 83
    :goto_2
    move v4, v3

    .line 84
    move v3, v12

    .line 85
    :cond_2
    ushr-int/lit8 v15, v15, 0x14

    .line 86
    .line 87
    shl-int v12, v7, v15

    .line 88
    .line 89
    move/from16 v18, v12

    .line 90
    .line 91
    move v12, v5

    .line 92
    move/from16 v5, v18

    .line 93
    .line 94
    goto :goto_3

    .line 95
    :cond_3
    move v12, v5

    .line 96
    const/4 v5, 0x0

    .line 97
    :goto_3
    if-nez v8, :cond_8

    .line 98
    .line 99
    invoke-static {v12}, Laehf;->o(I)J

    .line 100
    .line 101
    .line 102
    move-result-wide v11

    .line 103
    packed-switch v14, :pswitch_data_0

    .line 104
    .line 105
    .line 106
    goto/16 :goto_c

    .line 107
    .line 108
    :pswitch_0
    invoke-direct {v0, v1, v13, v2}, Laehf;->I(Ljava/lang/Object;II)Z

    .line 109
    .line 110
    .line 111
    move-result v5

    .line 112
    if-eqz v5, :cond_7

    .line 113
    .line 114
    invoke-virtual {v10, v1, v11, v12}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 115
    .line 116
    .line 117
    move-result-object v5

    .line 118
    invoke-direct {v0, v2}, Laehf;->t(I)Laehl;

    .line 119
    .line 120
    .line 121
    move-result-object v7

    .line 122
    invoke-virtual {v6, v13, v5, v7}, Laaqk;->i(ILjava/lang/Object;Laehl;)V

    .line 123
    .line 124
    .line 125
    goto/16 :goto_c

    .line 126
    .line 127
    :pswitch_1
    invoke-direct {v0, v1, v13, v2}, Laehf;->I(Ljava/lang/Object;II)Z

    .line 128
    .line 129
    .line 130
    move-result v5

    .line 131
    if-eqz v5, :cond_7

    .line 132
    .line 133
    invoke-static {v1, v11, v12}, Laehf;->p(Ljava/lang/Object;J)J

    .line 134
    .line 135
    .line 136
    move-result-wide v11

    .line 137
    invoke-virtual {v6, v13, v11, v12}, Laaqk;->p(IJ)V

    .line 138
    .line 139
    .line 140
    goto/16 :goto_c

    .line 141
    .line 142
    :pswitch_2
    invoke-direct {v0, v1, v13, v2}, Laehf;->I(Ljava/lang/Object;II)Z

    .line 143
    .line 144
    .line 145
    move-result v5

    .line 146
    if-eqz v5, :cond_7

    .line 147
    .line 148
    invoke-static {v1, v11, v12}, Laehf;->l(Ljava/lang/Object;J)I

    .line 149
    .line 150
    .line 151
    move-result v5

    .line 152
    invoke-virtual {v6, v13, v5}, Laaqk;->o(II)V

    .line 153
    .line 154
    .line 155
    goto/16 :goto_c

    .line 156
    .line 157
    :pswitch_3
    invoke-direct {v0, v1, v13, v2}, Laehf;->I(Ljava/lang/Object;II)Z

    .line 158
    .line 159
    .line 160
    move-result v5

    .line 161
    if-eqz v5, :cond_7

    .line 162
    .line 163
    invoke-static {v1, v11, v12}, Laehf;->p(Ljava/lang/Object;J)J

    .line 164
    .line 165
    .line 166
    move-result-wide v11

    .line 167
    invoke-virtual {v6, v13, v11, v12}, Laaqk;->n(IJ)V

    .line 168
    .line 169
    .line 170
    goto/16 :goto_c

    .line 171
    .line 172
    :pswitch_4
    invoke-direct {v0, v1, v13, v2}, Laehf;->I(Ljava/lang/Object;II)Z

    .line 173
    .line 174
    .line 175
    move-result v5

    .line 176
    if-eqz v5, :cond_7

    .line 177
    .line 178
    invoke-static {v1, v11, v12}, Laehf;->l(Ljava/lang/Object;J)I

    .line 179
    .line 180
    .line 181
    move-result v5

    .line 182
    invoke-virtual {v6, v13, v5}, Laaqk;->m(II)V

    .line 183
    .line 184
    .line 185
    goto/16 :goto_c

    .line 186
    .line 187
    :pswitch_5
    invoke-direct {v0, v1, v13, v2}, Laehf;->I(Ljava/lang/Object;II)Z

    .line 188
    .line 189
    .line 190
    move-result v5

    .line 191
    if-eqz v5, :cond_7

    .line 192
    .line 193
    invoke-static {v1, v11, v12}, Laehf;->l(Ljava/lang/Object;J)I

    .line 194
    .line 195
    .line 196
    move-result v5

    .line 197
    invoke-virtual {v6, v13, v5}, Laaqk;->e(II)V

    .line 198
    .line 199
    .line 200
    goto/16 :goto_c

    .line 201
    .line 202
    :pswitch_6
    invoke-direct {v0, v1, v13, v2}, Laehf;->I(Ljava/lang/Object;II)Z

    .line 203
    .line 204
    .line 205
    move-result v5

    .line 206
    if-eqz v5, :cond_7

    .line 207
    .line 208
    invoke-static {v1, v11, v12}, Laehf;->l(Ljava/lang/Object;J)I

    .line 209
    .line 210
    .line 211
    move-result v5

    .line 212
    invoke-virtual {v6, v13, v5}, Laaqk;->q(II)V

    .line 213
    .line 214
    .line 215
    goto/16 :goto_c

    .line 216
    .line 217
    :pswitch_7
    invoke-direct {v0, v1, v13, v2}, Laehf;->I(Ljava/lang/Object;II)Z

    .line 218
    .line 219
    .line 220
    move-result v5

    .line 221
    if-eqz v5, :cond_7

    .line 222
    .line 223
    invoke-virtual {v10, v1, v11, v12}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 224
    .line 225
    .line 226
    move-result-object v5

    .line 227
    check-cast v5, Laefu;

    .line 228
    .line 229
    invoke-virtual {v6, v13, v5}, Laaqk;->c(ILaefu;)V

    .line 230
    .line 231
    .line 232
    goto/16 :goto_c

    .line 233
    .line 234
    :pswitch_8
    invoke-direct {v0, v1, v13, v2}, Laehf;->I(Ljava/lang/Object;II)Z

    .line 235
    .line 236
    .line 237
    move-result v5

    .line 238
    if-eqz v5, :cond_7

    .line 239
    .line 240
    invoke-virtual {v10, v1, v11, v12}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 241
    .line 242
    .line 243
    move-result-object v5

    .line 244
    invoke-direct {v0, v2}, Laehf;->t(I)Laehl;

    .line 245
    .line 246
    .line 247
    move-result-object v7

    .line 248
    invoke-virtual {v6, v13, v5, v7}, Laaqk;->l(ILjava/lang/Object;Laehl;)V

    .line 249
    .line 250
    .line 251
    goto/16 :goto_c

    .line 252
    .line 253
    :pswitch_9
    invoke-direct {v0, v1, v13, v2}, Laehf;->I(Ljava/lang/Object;II)Z

    .line 254
    .line 255
    .line 256
    move-result v5

    .line 257
    if-eqz v5, :cond_7

    .line 258
    .line 259
    invoke-virtual {v10, v1, v11, v12}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 260
    .line 261
    .line 262
    move-result-object v5

    .line 263
    invoke-static {v13, v5, v6}, Laehf;->M(ILjava/lang/Object;Laaqk;)V

    .line 264
    .line 265
    .line 266
    goto/16 :goto_c

    .line 267
    .line 268
    :pswitch_a
    invoke-direct {v0, v1, v13, v2}, Laehf;->I(Ljava/lang/Object;II)Z

    .line 269
    .line 270
    .line 271
    move-result v5

    .line 272
    if-eqz v5, :cond_7

    .line 273
    .line 274
    invoke-static {v1, v11, v12}, Laeia;->f(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 275
    .line 276
    .line 277
    move-result-object v5

    .line 278
    check-cast v5, Ljava/lang/Boolean;

    .line 279
    .line 280
    invoke-virtual {v5}, Ljava/lang/Boolean;->booleanValue()Z

    .line 281
    .line 282
    .line 283
    move-result v5

    .line 284
    invoke-virtual {v6, v13, v5}, Laaqk;->b(IZ)V

    .line 285
    .line 286
    .line 287
    goto/16 :goto_c

    .line 288
    .line 289
    :pswitch_b
    invoke-direct {v0, v1, v13, v2}, Laehf;->I(Ljava/lang/Object;II)Z

    .line 290
    .line 291
    .line 292
    move-result v5

    .line 293
    if-eqz v5, :cond_7

    .line 294
    .line 295
    invoke-static {v1, v11, v12}, Laehf;->l(Ljava/lang/Object;J)I

    .line 296
    .line 297
    .line 298
    move-result v5

    .line 299
    invoke-virtual {v6, v13, v5}, Laaqk;->f(II)V

    .line 300
    .line 301
    .line 302
    goto/16 :goto_c

    .line 303
    .line 304
    :pswitch_c
    invoke-direct {v0, v1, v13, v2}, Laehf;->I(Ljava/lang/Object;II)Z

    .line 305
    .line 306
    .line 307
    move-result v5

    .line 308
    if-eqz v5, :cond_7

    .line 309
    .line 310
    invoke-static {v1, v11, v12}, Laehf;->p(Ljava/lang/Object;J)J

    .line 311
    .line 312
    .line 313
    move-result-wide v11

    .line 314
    invoke-virtual {v6, v13, v11, v12}, Laaqk;->g(IJ)V

    .line 315
    .line 316
    .line 317
    goto/16 :goto_c

    .line 318
    .line 319
    :pswitch_d
    invoke-direct {v0, v1, v13, v2}, Laehf;->I(Ljava/lang/Object;II)Z

    .line 320
    .line 321
    .line 322
    move-result v5

    .line 323
    if-eqz v5, :cond_7

    .line 324
    .line 325
    invoke-static {v1, v11, v12}, Laehf;->l(Ljava/lang/Object;J)I

    .line 326
    .line 327
    .line 328
    move-result v5

    .line 329
    invoke-virtual {v6, v13, v5}, Laaqk;->j(II)V

    .line 330
    .line 331
    .line 332
    goto/16 :goto_c

    .line 333
    .line 334
    :pswitch_e
    invoke-direct {v0, v1, v13, v2}, Laehf;->I(Ljava/lang/Object;II)Z

    .line 335
    .line 336
    .line 337
    move-result v5

    .line 338
    if-eqz v5, :cond_7

    .line 339
    .line 340
    invoke-static {v1, v11, v12}, Laehf;->p(Ljava/lang/Object;J)J

    .line 341
    .line 342
    .line 343
    move-result-wide v11

    .line 344
    invoke-virtual {v6, v13, v11, v12}, Laaqk;->r(IJ)V

    .line 345
    .line 346
    .line 347
    goto/16 :goto_c

    .line 348
    .line 349
    :pswitch_f
    invoke-direct {v0, v1, v13, v2}, Laehf;->I(Ljava/lang/Object;II)Z

    .line 350
    .line 351
    .line 352
    move-result v5

    .line 353
    if-eqz v5, :cond_7

    .line 354
    .line 355
    invoke-static {v1, v11, v12}, Laehf;->p(Ljava/lang/Object;J)J

    .line 356
    .line 357
    .line 358
    move-result-wide v11

    .line 359
    invoke-virtual {v6, v13, v11, v12}, Laaqk;->k(IJ)V

    .line 360
    .line 361
    .line 362
    goto/16 :goto_c

    .line 363
    .line 364
    :pswitch_10
    invoke-direct {v0, v1, v13, v2}, Laehf;->I(Ljava/lang/Object;II)Z

    .line 365
    .line 366
    .line 367
    move-result v5

    .line 368
    if-eqz v5, :cond_7

    .line 369
    .line 370
    invoke-static {v1, v11, v12}, Laeia;->f(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 371
    .line 372
    .line 373
    move-result-object v5

    .line 374
    check-cast v5, Ljava/lang/Float;

    .line 375
    .line 376
    invoke-virtual {v5}, Ljava/lang/Float;->floatValue()F

    .line 377
    .line 378
    .line 379
    move-result v5

    .line 380
    invoke-virtual {v6, v13, v5}, Laaqk;->h(IF)V

    .line 381
    .line 382
    .line 383
    goto/16 :goto_c

    .line 384
    .line 385
    :pswitch_11
    invoke-direct {v0, v1, v13, v2}, Laehf;->I(Ljava/lang/Object;II)Z

    .line 386
    .line 387
    .line 388
    move-result v5

    .line 389
    if-eqz v5, :cond_7

    .line 390
    .line 391
    invoke-static {v1, v11, v12}, Laeia;->f(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 392
    .line 393
    .line 394
    move-result-object v5

    .line 395
    check-cast v5, Ljava/lang/Double;

    .line 396
    .line 397
    invoke-virtual {v5}, Ljava/lang/Double;->doubleValue()D

    .line 398
    .line 399
    .line 400
    move-result-wide v11

    .line 401
    invoke-virtual {v6, v13, v11, v12}, Laaqk;->d(ID)V

    .line 402
    .line 403
    .line 404
    goto/16 :goto_c

    .line 405
    .line 406
    :pswitch_12
    invoke-virtual {v10, v1, v11, v12}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 407
    .line 408
    .line 409
    move-result-object v5

    .line 410
    if-eqz v5, :cond_7

    .line 411
    .line 412
    invoke-direct {v0, v2}, Laehf;->q(I)Ljava/lang/Object;

    .line 413
    .line 414
    .line 415
    move-result-object v7

    .line 416
    invoke-static {v7}, Laegz;->d(Ljava/lang/Object;)Laegx;

    .line 417
    .line 418
    .line 419
    move-result-object v7

    .line 420
    iget-object v11, v6, Laaqk;->a:Ljava/lang/Object;

    .line 421
    .line 422
    check-cast v5, Laegy;

    .line 423
    .line 424
    invoke-interface {v5}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 425
    .line 426
    .line 427
    move-result-object v5

    .line 428
    invoke-interface {v5}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 429
    .line 430
    .line 431
    move-result-object v5

    .line 432
    :goto_4
    invoke-interface {v5}, Ljava/util/Iterator;->hasNext()Z

    .line 433
    .line 434
    .line 435
    move-result v12

    .line 436
    if-eqz v12, :cond_7

    .line 437
    .line 438
    invoke-interface {v5}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 439
    .line 440
    .line 441
    move-result-object v12

    .line 442
    check-cast v12, Ljava/util/Map$Entry;

    .line 443
    .line 444
    shl-int/lit8 v14, v13, 0x3

    .line 445
    .line 446
    or-int/lit8 v14, v14, 0x2

    .line 447
    .line 448
    move-object v15, v11

    .line 449
    check-cast v15, Laefp;

    .line 450
    .line 451
    invoke-virtual {v15, v14}, Laefp;->F(I)V

    .line 452
    .line 453
    .line 454
    invoke-interface {v12}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 455
    .line 456
    .line 457
    move-result-object v14

    .line 458
    move/from16 v17, v3

    .line 459
    .line 460
    invoke-interface {v12}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 461
    .line 462
    .line 463
    move-result-object v3

    .line 464
    invoke-static {v7, v14, v3}, Lzww;->e(Laegx;Ljava/lang/Object;Ljava/lang/Object;)I

    .line 465
    .line 466
    .line 467
    move-result v3

    .line 468
    invoke-virtual {v15, v3}, Laefp;->F(I)V

    .line 469
    .line 470
    .line 471
    invoke-interface {v12}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 472
    .line 473
    .line 474
    move-result-object v3

    .line 475
    invoke-interface {v12}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 476
    .line 477
    .line 478
    move-result-object v12

    .line 479
    invoke-static {v15, v7, v3, v12}, Lzww;->f(Laefp;Laegx;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 480
    .line 481
    .line 482
    move/from16 v3, v17

    .line 483
    .line 484
    goto :goto_4

    .line 485
    :pswitch_13
    move/from16 v17, v3

    .line 486
    .line 487
    invoke-direct {v0, v2}, Laehf;->k(I)I

    .line 488
    .line 489
    .line 490
    move-result v3

    .line 491
    invoke-virtual {v10, v1, v11, v12}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 492
    .line 493
    .line 494
    move-result-object v5

    .line 495
    check-cast v5, Ljava/util/List;

    .line 496
    .line 497
    invoke-direct {v0, v2}, Laehf;->t(I)Laehl;

    .line 498
    .line 499
    .line 500
    move-result-object v7

    .line 501
    sget-object v11, Laehm;->a:Laehu;

    .line 502
    .line 503
    if-eqz v5, :cond_6

    .line 504
    .line 505
    invoke-interface {v5}, Ljava/util/List;->isEmpty()Z

    .line 506
    .line 507
    .line 508
    move-result v11

    .line 509
    if-nez v11, :cond_6

    .line 510
    .line 511
    const/4 v11, 0x0

    .line 512
    :goto_5
    invoke-interface {v5}, Ljava/util/List;->size()I

    .line 513
    .line 514
    .line 515
    move-result v12

    .line 516
    if-ge v11, v12, :cond_6

    .line 517
    .line 518
    invoke-interface {v5, v11}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 519
    .line 520
    .line 521
    move-result-object v12

    .line 522
    invoke-virtual {v6, v3, v12, v7}, Laaqk;->i(ILjava/lang/Object;Laehl;)V

    .line 523
    .line 524
    .line 525
    add-int/lit8 v11, v11, 0x1

    .line 526
    .line 527
    goto :goto_5

    .line 528
    :pswitch_14
    move/from16 v17, v3

    .line 529
    .line 530
    invoke-direct {v0, v2}, Laehf;->k(I)I

    .line 531
    .line 532
    .line 533
    move-result v3

    .line 534
    invoke-virtual {v10, v1, v11, v12}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 535
    .line 536
    .line 537
    move-result-object v5

    .line 538
    check-cast v5, Ljava/util/List;

    .line 539
    .line 540
    invoke-static {v3, v5, v6, v7}, Laehm;->s(ILjava/util/List;Laaqk;Z)V

    .line 541
    .line 542
    .line 543
    goto/16 :goto_b

    .line 544
    .line 545
    :pswitch_15
    move/from16 v17, v3

    .line 546
    .line 547
    invoke-direct {v0, v2}, Laehf;->k(I)I

    .line 548
    .line 549
    .line 550
    move-result v3

    .line 551
    invoke-virtual {v10, v1, v11, v12}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 552
    .line 553
    .line 554
    move-result-object v5

    .line 555
    check-cast v5, Ljava/util/List;

    .line 556
    .line 557
    invoke-static {v3, v5, v6, v7}, Laehm;->r(ILjava/util/List;Laaqk;Z)V

    .line 558
    .line 559
    .line 560
    goto/16 :goto_b

    .line 561
    .line 562
    :pswitch_16
    move/from16 v17, v3

    .line 563
    .line 564
    invoke-direct {v0, v2}, Laehf;->k(I)I

    .line 565
    .line 566
    .line 567
    move-result v3

    .line 568
    invoke-virtual {v10, v1, v11, v12}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 569
    .line 570
    .line 571
    move-result-object v5

    .line 572
    check-cast v5, Ljava/util/List;

    .line 573
    .line 574
    invoke-static {v3, v5, v6, v7}, Laehm;->w(ILjava/util/List;Laaqk;Z)V

    .line 575
    .line 576
    .line 577
    goto/16 :goto_b

    .line 578
    .line 579
    :pswitch_17
    move/from16 v17, v3

    .line 580
    .line 581
    invoke-direct {v0, v2}, Laehf;->k(I)I

    .line 582
    .line 583
    .line 584
    move-result v3

    .line 585
    invoke-virtual {v10, v1, v11, v12}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 586
    .line 587
    .line 588
    move-result-object v5

    .line 589
    check-cast v5, Ljava/util/List;

    .line 590
    .line 591
    invoke-static {v3, v5, v6, v7}, Laehm;->v(ILjava/util/List;Laaqk;Z)V

    .line 592
    .line 593
    .line 594
    goto/16 :goto_b

    .line 595
    .line 596
    :pswitch_18
    move/from16 v17, v3

    .line 597
    .line 598
    invoke-direct {v0, v2}, Laehf;->k(I)I

    .line 599
    .line 600
    .line 601
    move-result v3

    .line 602
    invoke-virtual {v10, v1, v11, v12}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 603
    .line 604
    .line 605
    move-result-object v5

    .line 606
    check-cast v5, Ljava/util/List;

    .line 607
    .line 608
    invoke-static {v3, v5, v6, v7}, Laehm;->u(ILjava/util/List;Laaqk;Z)V

    .line 609
    .line 610
    .line 611
    goto/16 :goto_b

    .line 612
    .line 613
    :pswitch_19
    move/from16 v17, v3

    .line 614
    .line 615
    invoke-direct {v0, v2}, Laehf;->k(I)I

    .line 616
    .line 617
    .line 618
    move-result v3

    .line 619
    invoke-virtual {v10, v1, v11, v12}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 620
    .line 621
    .line 622
    move-result-object v5

    .line 623
    check-cast v5, Ljava/util/List;

    .line 624
    .line 625
    invoke-static {v3, v5, v6, v7}, Laehm;->t(ILjava/util/List;Laaqk;Z)V

    .line 626
    .line 627
    .line 628
    goto/16 :goto_b

    .line 629
    .line 630
    :pswitch_1a
    move/from16 v17, v3

    .line 631
    .line 632
    invoke-direct {v0, v2}, Laehf;->k(I)I

    .line 633
    .line 634
    .line 635
    move-result v3

    .line 636
    invoke-virtual {v10, v1, v11, v12}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 637
    .line 638
    .line 639
    move-result-object v5

    .line 640
    check-cast v5, Ljava/util/List;

    .line 641
    .line 642
    invoke-static {v3, v5, v6, v7}, Laehm;->o(ILjava/util/List;Laaqk;Z)V

    .line 643
    .line 644
    .line 645
    goto/16 :goto_b

    .line 646
    .line 647
    :pswitch_1b
    move/from16 v17, v3

    .line 648
    .line 649
    invoke-direct {v0, v2}, Laehf;->k(I)I

    .line 650
    .line 651
    .line 652
    move-result v3

    .line 653
    invoke-virtual {v10, v1, v11, v12}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 654
    .line 655
    .line 656
    move-result-object v5

    .line 657
    check-cast v5, Ljava/util/List;

    .line 658
    .line 659
    invoke-static {v3, v5, v6, v7}, Laehm;->v(ILjava/util/List;Laaqk;Z)V

    .line 660
    .line 661
    .line 662
    goto/16 :goto_b

    .line 663
    .line 664
    :pswitch_1c
    move/from16 v17, v3

    .line 665
    .line 666
    invoke-direct {v0, v2}, Laehf;->k(I)I

    .line 667
    .line 668
    .line 669
    move-result v3

    .line 670
    invoke-virtual {v10, v1, v11, v12}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 671
    .line 672
    .line 673
    move-result-object v5

    .line 674
    check-cast v5, Ljava/util/List;

    .line 675
    .line 676
    invoke-static {v3, v5, v6, v7}, Laehm;->w(ILjava/util/List;Laaqk;Z)V

    .line 677
    .line 678
    .line 679
    goto/16 :goto_b

    .line 680
    .line 681
    :pswitch_1d
    move/from16 v17, v3

    .line 682
    .line 683
    invoke-direct {v0, v2}, Laehf;->k(I)I

    .line 684
    .line 685
    .line 686
    move-result v3

    .line 687
    invoke-virtual {v10, v1, v11, v12}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 688
    .line 689
    .line 690
    move-result-object v5

    .line 691
    check-cast v5, Ljava/util/List;

    .line 692
    .line 693
    invoke-static {v3, v5, v6, v7}, Laehm;->u(ILjava/util/List;Laaqk;Z)V

    .line 694
    .line 695
    .line 696
    goto/16 :goto_b

    .line 697
    .line 698
    :pswitch_1e
    move/from16 v17, v3

    .line 699
    .line 700
    invoke-direct {v0, v2}, Laehf;->k(I)I

    .line 701
    .line 702
    .line 703
    move-result v3

    .line 704
    invoke-virtual {v10, v1, v11, v12}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 705
    .line 706
    .line 707
    move-result-object v5

    .line 708
    check-cast v5, Ljava/util/List;

    .line 709
    .line 710
    invoke-static {v3, v5, v6, v7}, Laehm;->x(ILjava/util/List;Laaqk;Z)V

    .line 711
    .line 712
    .line 713
    goto/16 :goto_b

    .line 714
    .line 715
    :pswitch_1f
    move/from16 v17, v3

    .line 716
    .line 717
    invoke-direct {v0, v2}, Laehf;->k(I)I

    .line 718
    .line 719
    .line 720
    move-result v3

    .line 721
    invoke-virtual {v10, v1, v11, v12}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 722
    .line 723
    .line 724
    move-result-object v5

    .line 725
    check-cast v5, Ljava/util/List;

    .line 726
    .line 727
    invoke-static {v3, v5, v6, v7}, Laehm;->x(ILjava/util/List;Laaqk;Z)V

    .line 728
    .line 729
    .line 730
    goto/16 :goto_b

    .line 731
    .line 732
    :pswitch_20
    move/from16 v17, v3

    .line 733
    .line 734
    invoke-direct {v0, v2}, Laehf;->k(I)I

    .line 735
    .line 736
    .line 737
    move-result v3

    .line 738
    invoke-virtual {v10, v1, v11, v12}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 739
    .line 740
    .line 741
    move-result-object v5

    .line 742
    check-cast v5, Ljava/util/List;

    .line 743
    .line 744
    invoke-static {v3, v5, v6, v7}, Laehm;->q(ILjava/util/List;Laaqk;Z)V

    .line 745
    .line 746
    .line 747
    goto/16 :goto_b

    .line 748
    .line 749
    :pswitch_21
    move/from16 v17, v3

    .line 750
    .line 751
    invoke-direct {v0, v2}, Laehf;->k(I)I

    .line 752
    .line 753
    .line 754
    move-result v3

    .line 755
    invoke-virtual {v10, v1, v11, v12}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 756
    .line 757
    .line 758
    move-result-object v5

    .line 759
    check-cast v5, Ljava/util/List;

    .line 760
    .line 761
    invoke-static {v3, v5, v6, v7}, Laehm;->p(ILjava/util/List;Laaqk;Z)V

    .line 762
    .line 763
    .line 764
    goto/16 :goto_b

    .line 765
    .line 766
    :pswitch_22
    move/from16 v17, v3

    .line 767
    .line 768
    invoke-direct {v0, v2}, Laehf;->k(I)I

    .line 769
    .line 770
    .line 771
    move-result v3

    .line 772
    invoke-virtual {v10, v1, v11, v12}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 773
    .line 774
    .line 775
    move-result-object v5

    .line 776
    check-cast v5, Ljava/util/List;

    .line 777
    .line 778
    const/4 v7, 0x0

    .line 779
    invoke-static {v3, v5, v6, v7}, Laehm;->s(ILjava/util/List;Laaqk;Z)V

    .line 780
    .line 781
    .line 782
    goto/16 :goto_b

    .line 783
    .line 784
    :pswitch_23
    move/from16 v17, v3

    .line 785
    .line 786
    const/4 v7, 0x0

    .line 787
    invoke-direct {v0, v2}, Laehf;->k(I)I

    .line 788
    .line 789
    .line 790
    move-result v3

    .line 791
    invoke-virtual {v10, v1, v11, v12}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 792
    .line 793
    .line 794
    move-result-object v5

    .line 795
    check-cast v5, Ljava/util/List;

    .line 796
    .line 797
    invoke-static {v3, v5, v6, v7}, Laehm;->r(ILjava/util/List;Laaqk;Z)V

    .line 798
    .line 799
    .line 800
    goto/16 :goto_b

    .line 801
    .line 802
    :pswitch_24
    move/from16 v17, v3

    .line 803
    .line 804
    const/4 v7, 0x0

    .line 805
    invoke-direct {v0, v2}, Laehf;->k(I)I

    .line 806
    .line 807
    .line 808
    move-result v3

    .line 809
    invoke-virtual {v10, v1, v11, v12}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 810
    .line 811
    .line 812
    move-result-object v5

    .line 813
    check-cast v5, Ljava/util/List;

    .line 814
    .line 815
    invoke-static {v3, v5, v6, v7}, Laehm;->w(ILjava/util/List;Laaqk;Z)V

    .line 816
    .line 817
    .line 818
    goto/16 :goto_b

    .line 819
    .line 820
    :pswitch_25
    move/from16 v17, v3

    .line 821
    .line 822
    const/4 v7, 0x0

    .line 823
    invoke-direct {v0, v2}, Laehf;->k(I)I

    .line 824
    .line 825
    .line 826
    move-result v3

    .line 827
    invoke-virtual {v10, v1, v11, v12}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 828
    .line 829
    .line 830
    move-result-object v5

    .line 831
    check-cast v5, Ljava/util/List;

    .line 832
    .line 833
    invoke-static {v3, v5, v6, v7}, Laehm;->v(ILjava/util/List;Laaqk;Z)V

    .line 834
    .line 835
    .line 836
    goto/16 :goto_b

    .line 837
    .line 838
    :pswitch_26
    move/from16 v17, v3

    .line 839
    .line 840
    const/4 v7, 0x0

    .line 841
    invoke-direct {v0, v2}, Laehf;->k(I)I

    .line 842
    .line 843
    .line 844
    move-result v3

    .line 845
    invoke-virtual {v10, v1, v11, v12}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 846
    .line 847
    .line 848
    move-result-object v5

    .line 849
    check-cast v5, Ljava/util/List;

    .line 850
    .line 851
    invoke-static {v3, v5, v6, v7}, Laehm;->u(ILjava/util/List;Laaqk;Z)V

    .line 852
    .line 853
    .line 854
    goto/16 :goto_b

    .line 855
    .line 856
    :pswitch_27
    move/from16 v17, v3

    .line 857
    .line 858
    const/4 v7, 0x0

    .line 859
    invoke-direct {v0, v2}, Laehf;->k(I)I

    .line 860
    .line 861
    .line 862
    move-result v3

    .line 863
    invoke-virtual {v10, v1, v11, v12}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 864
    .line 865
    .line 866
    move-result-object v5

    .line 867
    check-cast v5, Ljava/util/List;

    .line 868
    .line 869
    invoke-static {v3, v5, v6, v7}, Laehm;->t(ILjava/util/List;Laaqk;Z)V

    .line 870
    .line 871
    .line 872
    goto/16 :goto_b

    .line 873
    .line 874
    :pswitch_28
    move/from16 v17, v3

    .line 875
    .line 876
    invoke-direct {v0, v2}, Laehf;->k(I)I

    .line 877
    .line 878
    .line 879
    move-result v3

    .line 880
    invoke-virtual {v10, v1, v11, v12}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 881
    .line 882
    .line 883
    move-result-object v5

    .line 884
    check-cast v5, Ljava/util/List;

    .line 885
    .line 886
    sget-object v7, Laehm;->a:Laehu;

    .line 887
    .line 888
    if-eqz v5, :cond_6

    .line 889
    .line 890
    invoke-interface {v5}, Ljava/util/List;->isEmpty()Z

    .line 891
    .line 892
    .line 893
    move-result v7

    .line 894
    if-nez v7, :cond_6

    .line 895
    .line 896
    const/4 v7, 0x0

    .line 897
    :goto_6
    invoke-interface {v5}, Ljava/util/List;->size()I

    .line 898
    .line 899
    .line 900
    move-result v11

    .line 901
    if-ge v7, v11, :cond_6

    .line 902
    .line 903
    iget-object v11, v6, Laaqk;->a:Ljava/lang/Object;

    .line 904
    .line 905
    invoke-interface {v5, v7}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 906
    .line 907
    .line 908
    move-result-object v12

    .line 909
    check-cast v12, Laefu;

    .line 910
    .line 911
    check-cast v11, Laefp;

    .line 912
    .line 913
    invoke-virtual {v11, v3, v12}, Laefp;->t(ILaefu;)V

    .line 914
    .line 915
    .line 916
    add-int/lit8 v7, v7, 0x1

    .line 917
    .line 918
    goto :goto_6

    .line 919
    :pswitch_29
    move/from16 v17, v3

    .line 920
    .line 921
    invoke-direct {v0, v2}, Laehf;->k(I)I

    .line 922
    .line 923
    .line 924
    move-result v3

    .line 925
    invoke-virtual {v10, v1, v11, v12}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 926
    .line 927
    .line 928
    move-result-object v5

    .line 929
    check-cast v5, Ljava/util/List;

    .line 930
    .line 931
    invoke-direct {v0, v2}, Laehf;->t(I)Laehl;

    .line 932
    .line 933
    .line 934
    move-result-object v7

    .line 935
    sget-object v11, Laehm;->a:Laehu;

    .line 936
    .line 937
    if-eqz v5, :cond_6

    .line 938
    .line 939
    invoke-interface {v5}, Ljava/util/List;->isEmpty()Z

    .line 940
    .line 941
    .line 942
    move-result v11

    .line 943
    if-nez v11, :cond_6

    .line 944
    .line 945
    const/4 v11, 0x0

    .line 946
    :goto_7
    invoke-interface {v5}, Ljava/util/List;->size()I

    .line 947
    .line 948
    .line 949
    move-result v12

    .line 950
    if-ge v11, v12, :cond_6

    .line 951
    .line 952
    invoke-interface {v5, v11}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 953
    .line 954
    .line 955
    move-result-object v12

    .line 956
    invoke-virtual {v6, v3, v12, v7}, Laaqk;->l(ILjava/lang/Object;Laehl;)V

    .line 957
    .line 958
    .line 959
    add-int/lit8 v11, v11, 0x1

    .line 960
    .line 961
    goto :goto_7

    .line 962
    :pswitch_2a
    move/from16 v17, v3

    .line 963
    .line 964
    invoke-direct {v0, v2}, Laehf;->k(I)I

    .line 965
    .line 966
    .line 967
    move-result v3

    .line 968
    invoke-virtual {v10, v1, v11, v12}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 969
    .line 970
    .line 971
    move-result-object v5

    .line 972
    check-cast v5, Ljava/util/List;

    .line 973
    .line 974
    sget-object v7, Laehm;->a:Laehu;

    .line 975
    .line 976
    if-eqz v5, :cond_6

    .line 977
    .line 978
    invoke-interface {v5}, Ljava/util/List;->isEmpty()Z

    .line 979
    .line 980
    .line 981
    move-result v7

    .line 982
    if-nez v7, :cond_6

    .line 983
    .line 984
    instance-of v7, v5, Laegv;

    .line 985
    .line 986
    if-eqz v7, :cond_5

    .line 987
    .line 988
    move-object v7, v5

    .line 989
    check-cast v7, Laegv;

    .line 990
    .line 991
    const/4 v11, 0x0

    .line 992
    :goto_8
    invoke-interface {v5}, Ljava/util/List;->size()I

    .line 993
    .line 994
    .line 995
    move-result v12

    .line 996
    if-ge v11, v12, :cond_6

    .line 997
    .line 998
    invoke-interface {v7}, Laegv;->b()Ljava/lang/Object;

    .line 999
    .line 1000
    .line 1001
    move-result-object v12

    .line 1002
    instance-of v13, v12, Ljava/lang/String;

    .line 1003
    .line 1004
    if-eqz v13, :cond_4

    .line 1005
    .line 1006
    iget-object v13, v6, Laaqk;->a:Ljava/lang/Object;

    .line 1007
    .line 1008
    check-cast v12, Ljava/lang/String;

    .line 1009
    .line 1010
    check-cast v13, Laefp;

    .line 1011
    .line 1012
    invoke-virtual {v13, v3, v12}, Laefp;->C(ILjava/lang/String;)V

    .line 1013
    .line 1014
    .line 1015
    goto :goto_9

    .line 1016
    :cond_4
    iget-object v13, v6, Laaqk;->a:Ljava/lang/Object;

    .line 1017
    .line 1018
    check-cast v12, Laefu;

    .line 1019
    .line 1020
    check-cast v13, Laefp;

    .line 1021
    .line 1022
    invoke-virtual {v13, v3, v12}, Laefp;->t(ILaefu;)V

    .line 1023
    .line 1024
    .line 1025
    :goto_9
    add-int/lit8 v11, v11, 0x1

    .line 1026
    .line 1027
    goto :goto_8

    .line 1028
    :cond_5
    const/4 v7, 0x0

    .line 1029
    :goto_a
    invoke-interface {v5}, Ljava/util/List;->size()I

    .line 1030
    .line 1031
    .line 1032
    move-result v11

    .line 1033
    if-ge v7, v11, :cond_6

    .line 1034
    .line 1035
    iget-object v11, v6, Laaqk;->a:Ljava/lang/Object;

    .line 1036
    .line 1037
    invoke-interface {v5, v7}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 1038
    .line 1039
    .line 1040
    move-result-object v12

    .line 1041
    check-cast v12, Ljava/lang/String;

    .line 1042
    .line 1043
    check-cast v11, Laefp;

    .line 1044
    .line 1045
    invoke-virtual {v11, v3, v12}, Laefp;->C(ILjava/lang/String;)V

    .line 1046
    .line 1047
    .line 1048
    add-int/lit8 v7, v7, 0x1

    .line 1049
    .line 1050
    goto :goto_a

    .line 1051
    :pswitch_2b
    move/from16 v17, v3

    .line 1052
    .line 1053
    invoke-direct {v0, v2}, Laehf;->k(I)I

    .line 1054
    .line 1055
    .line 1056
    move-result v3

    .line 1057
    invoke-virtual {v10, v1, v11, v12}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 1058
    .line 1059
    .line 1060
    move-result-object v5

    .line 1061
    check-cast v5, Ljava/util/List;

    .line 1062
    .line 1063
    const/4 v7, 0x0

    .line 1064
    invoke-static {v3, v5, v6, v7}, Laehm;->o(ILjava/util/List;Laaqk;Z)V

    .line 1065
    .line 1066
    .line 1067
    goto/16 :goto_b

    .line 1068
    .line 1069
    :pswitch_2c
    move/from16 v17, v3

    .line 1070
    .line 1071
    const/4 v7, 0x0

    .line 1072
    invoke-direct {v0, v2}, Laehf;->k(I)I

    .line 1073
    .line 1074
    .line 1075
    move-result v3

    .line 1076
    invoke-virtual {v10, v1, v11, v12}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 1077
    .line 1078
    .line 1079
    move-result-object v5

    .line 1080
    check-cast v5, Ljava/util/List;

    .line 1081
    .line 1082
    invoke-static {v3, v5, v6, v7}, Laehm;->v(ILjava/util/List;Laaqk;Z)V

    .line 1083
    .line 1084
    .line 1085
    goto :goto_b

    .line 1086
    :pswitch_2d
    move/from16 v17, v3

    .line 1087
    .line 1088
    const/4 v7, 0x0

    .line 1089
    invoke-direct {v0, v2}, Laehf;->k(I)I

    .line 1090
    .line 1091
    .line 1092
    move-result v3

    .line 1093
    invoke-virtual {v10, v1, v11, v12}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 1094
    .line 1095
    .line 1096
    move-result-object v5

    .line 1097
    check-cast v5, Ljava/util/List;

    .line 1098
    .line 1099
    invoke-static {v3, v5, v6, v7}, Laehm;->w(ILjava/util/List;Laaqk;Z)V

    .line 1100
    .line 1101
    .line 1102
    goto :goto_b

    .line 1103
    :pswitch_2e
    move/from16 v17, v3

    .line 1104
    .line 1105
    const/4 v7, 0x0

    .line 1106
    invoke-direct {v0, v2}, Laehf;->k(I)I

    .line 1107
    .line 1108
    .line 1109
    move-result v3

    .line 1110
    invoke-virtual {v10, v1, v11, v12}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 1111
    .line 1112
    .line 1113
    move-result-object v5

    .line 1114
    check-cast v5, Ljava/util/List;

    .line 1115
    .line 1116
    invoke-static {v3, v5, v6, v7}, Laehm;->u(ILjava/util/List;Laaqk;Z)V

    .line 1117
    .line 1118
    .line 1119
    goto :goto_b

    .line 1120
    :pswitch_2f
    move/from16 v17, v3

    .line 1121
    .line 1122
    const/4 v7, 0x0

    .line 1123
    invoke-direct {v0, v2}, Laehf;->k(I)I

    .line 1124
    .line 1125
    .line 1126
    move-result v3

    .line 1127
    invoke-virtual {v10, v1, v11, v12}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 1128
    .line 1129
    .line 1130
    move-result-object v5

    .line 1131
    check-cast v5, Ljava/util/List;

    .line 1132
    .line 1133
    invoke-static {v3, v5, v6, v7}, Laehm;->x(ILjava/util/List;Laaqk;Z)V

    .line 1134
    .line 1135
    .line 1136
    goto :goto_b

    .line 1137
    :pswitch_30
    move/from16 v17, v3

    .line 1138
    .line 1139
    const/4 v7, 0x0

    .line 1140
    invoke-direct {v0, v2}, Laehf;->k(I)I

    .line 1141
    .line 1142
    .line 1143
    move-result v3

    .line 1144
    invoke-virtual {v10, v1, v11, v12}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 1145
    .line 1146
    .line 1147
    move-result-object v5

    .line 1148
    check-cast v5, Ljava/util/List;

    .line 1149
    .line 1150
    invoke-static {v3, v5, v6, v7}, Laehm;->x(ILjava/util/List;Laaqk;Z)V

    .line 1151
    .line 1152
    .line 1153
    goto :goto_b

    .line 1154
    :pswitch_31
    move/from16 v17, v3

    .line 1155
    .line 1156
    const/4 v7, 0x0

    .line 1157
    invoke-direct {v0, v2}, Laehf;->k(I)I

    .line 1158
    .line 1159
    .line 1160
    move-result v3

    .line 1161
    invoke-virtual {v10, v1, v11, v12}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 1162
    .line 1163
    .line 1164
    move-result-object v5

    .line 1165
    check-cast v5, Ljava/util/List;

    .line 1166
    .line 1167
    invoke-static {v3, v5, v6, v7}, Laehm;->q(ILjava/util/List;Laaqk;Z)V

    .line 1168
    .line 1169
    .line 1170
    goto :goto_b

    .line 1171
    :pswitch_32
    move/from16 v17, v3

    .line 1172
    .line 1173
    const/4 v7, 0x0

    .line 1174
    invoke-direct {v0, v2}, Laehf;->k(I)I

    .line 1175
    .line 1176
    .line 1177
    move-result v3

    .line 1178
    invoke-virtual {v10, v1, v11, v12}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 1179
    .line 1180
    .line 1181
    move-result-object v5

    .line 1182
    check-cast v5, Ljava/util/List;

    .line 1183
    .line 1184
    invoke-static {v3, v5, v6, v7}, Laehm;->p(ILjava/util/List;Laaqk;Z)V

    .line 1185
    .line 1186
    .line 1187
    :cond_6
    :goto_b
    move/from16 v3, v17

    .line 1188
    .line 1189
    goto/16 :goto_c

    .line 1190
    .line 1191
    :pswitch_33
    invoke-direct/range {v0 .. v5}, Laehf;->E(Ljava/lang/Object;IIII)Z

    .line 1192
    .line 1193
    .line 1194
    move-result v5

    .line 1195
    if-eqz v5, :cond_7

    .line 1196
    .line 1197
    invoke-virtual {v10, v1, v11, v12}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 1198
    .line 1199
    .line 1200
    move-result-object v5

    .line 1201
    invoke-direct {v0, v2}, Laehf;->t(I)Laehl;

    .line 1202
    .line 1203
    .line 1204
    move-result-object v11

    .line 1205
    invoke-virtual {v6, v13, v5, v11}, Laaqk;->i(ILjava/lang/Object;Laehl;)V

    .line 1206
    .line 1207
    .line 1208
    goto/16 :goto_c

    .line 1209
    .line 1210
    :pswitch_34
    invoke-direct/range {v0 .. v5}, Laehf;->E(Ljava/lang/Object;IIII)Z

    .line 1211
    .line 1212
    .line 1213
    move-result v5

    .line 1214
    if-eqz v5, :cond_7

    .line 1215
    .line 1216
    invoke-virtual {v10, v1, v11, v12}, Lsun/misc/Unsafe;->getLong(Ljava/lang/Object;J)J

    .line 1217
    .line 1218
    .line 1219
    move-result-wide v11

    .line 1220
    invoke-virtual {v6, v13, v11, v12}, Laaqk;->p(IJ)V

    .line 1221
    .line 1222
    .line 1223
    goto/16 :goto_c

    .line 1224
    .line 1225
    :pswitch_35
    invoke-direct/range {v0 .. v5}, Laehf;->E(Ljava/lang/Object;IIII)Z

    .line 1226
    .line 1227
    .line 1228
    move-result v5

    .line 1229
    if-eqz v5, :cond_7

    .line 1230
    .line 1231
    invoke-virtual {v10, v1, v11, v12}, Lsun/misc/Unsafe;->getInt(Ljava/lang/Object;J)I

    .line 1232
    .line 1233
    .line 1234
    move-result v0

    .line 1235
    invoke-virtual {v6, v13, v0}, Laaqk;->o(II)V

    .line 1236
    .line 1237
    .line 1238
    goto/16 :goto_c

    .line 1239
    .line 1240
    :pswitch_36
    invoke-direct/range {v0 .. v5}, Laehf;->E(Ljava/lang/Object;IIII)Z

    .line 1241
    .line 1242
    .line 1243
    move-result v5

    .line 1244
    if-eqz v5, :cond_7

    .line 1245
    .line 1246
    invoke-virtual {v10, v1, v11, v12}, Lsun/misc/Unsafe;->getLong(Ljava/lang/Object;J)J

    .line 1247
    .line 1248
    .line 1249
    move-result-wide v11

    .line 1250
    invoke-virtual {v6, v13, v11, v12}, Laaqk;->n(IJ)V

    .line 1251
    .line 1252
    .line 1253
    goto/16 :goto_c

    .line 1254
    .line 1255
    :pswitch_37
    invoke-direct/range {v0 .. v5}, Laehf;->E(Ljava/lang/Object;IIII)Z

    .line 1256
    .line 1257
    .line 1258
    move-result v5

    .line 1259
    if-eqz v5, :cond_7

    .line 1260
    .line 1261
    invoke-virtual {v10, v1, v11, v12}, Lsun/misc/Unsafe;->getInt(Ljava/lang/Object;J)I

    .line 1262
    .line 1263
    .line 1264
    move-result v0

    .line 1265
    invoke-virtual {v6, v13, v0}, Laaqk;->m(II)V

    .line 1266
    .line 1267
    .line 1268
    goto/16 :goto_c

    .line 1269
    .line 1270
    :pswitch_38
    invoke-direct/range {v0 .. v5}, Laehf;->E(Ljava/lang/Object;IIII)Z

    .line 1271
    .line 1272
    .line 1273
    move-result v5

    .line 1274
    if-eqz v5, :cond_7

    .line 1275
    .line 1276
    invoke-virtual {v10, v1, v11, v12}, Lsun/misc/Unsafe;->getInt(Ljava/lang/Object;J)I

    .line 1277
    .line 1278
    .line 1279
    move-result v0

    .line 1280
    invoke-virtual {v6, v13, v0}, Laaqk;->e(II)V

    .line 1281
    .line 1282
    .line 1283
    goto/16 :goto_c

    .line 1284
    .line 1285
    :pswitch_39
    invoke-direct/range {v0 .. v5}, Laehf;->E(Ljava/lang/Object;IIII)Z

    .line 1286
    .line 1287
    .line 1288
    move-result v5

    .line 1289
    if-eqz v5, :cond_7

    .line 1290
    .line 1291
    invoke-virtual {v10, v1, v11, v12}, Lsun/misc/Unsafe;->getInt(Ljava/lang/Object;J)I

    .line 1292
    .line 1293
    .line 1294
    move-result v0

    .line 1295
    invoke-virtual {v6, v13, v0}, Laaqk;->q(II)V

    .line 1296
    .line 1297
    .line 1298
    goto/16 :goto_c

    .line 1299
    .line 1300
    :pswitch_3a
    invoke-direct/range {v0 .. v5}, Laehf;->E(Ljava/lang/Object;IIII)Z

    .line 1301
    .line 1302
    .line 1303
    move-result v5

    .line 1304
    if-eqz v5, :cond_7

    .line 1305
    .line 1306
    invoke-virtual {v10, v1, v11, v12}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 1307
    .line 1308
    .line 1309
    move-result-object v0

    .line 1310
    check-cast v0, Laefu;

    .line 1311
    .line 1312
    invoke-virtual {v6, v13, v0}, Laaqk;->c(ILaefu;)V

    .line 1313
    .line 1314
    .line 1315
    goto/16 :goto_c

    .line 1316
    .line 1317
    :pswitch_3b
    invoke-direct/range {v0 .. v5}, Laehf;->E(Ljava/lang/Object;IIII)Z

    .line 1318
    .line 1319
    .line 1320
    move-result v5

    .line 1321
    if-eqz v5, :cond_7

    .line 1322
    .line 1323
    invoke-virtual {v10, v1, v11, v12}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 1324
    .line 1325
    .line 1326
    move-result-object v5

    .line 1327
    invoke-direct {v0, v2}, Laehf;->t(I)Laehl;

    .line 1328
    .line 1329
    .line 1330
    move-result-object v11

    .line 1331
    invoke-virtual {v6, v13, v5, v11}, Laaqk;->l(ILjava/lang/Object;Laehl;)V

    .line 1332
    .line 1333
    .line 1334
    goto/16 :goto_c

    .line 1335
    .line 1336
    :pswitch_3c
    invoke-direct/range {v0 .. v5}, Laehf;->E(Ljava/lang/Object;IIII)Z

    .line 1337
    .line 1338
    .line 1339
    move-result v5

    .line 1340
    if-eqz v5, :cond_7

    .line 1341
    .line 1342
    invoke-virtual {v10, v1, v11, v12}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 1343
    .line 1344
    .line 1345
    move-result-object v0

    .line 1346
    invoke-static {v13, v0, v6}, Laehf;->M(ILjava/lang/Object;Laaqk;)V

    .line 1347
    .line 1348
    .line 1349
    goto/16 :goto_c

    .line 1350
    .line 1351
    :pswitch_3d
    invoke-direct/range {v0 .. v5}, Laehf;->E(Ljava/lang/Object;IIII)Z

    .line 1352
    .line 1353
    .line 1354
    move-result v5

    .line 1355
    if-eqz v5, :cond_7

    .line 1356
    .line 1357
    invoke-static {v1, v11, v12}, Laeia;->q(Ljava/lang/Object;J)Z

    .line 1358
    .line 1359
    .line 1360
    move-result v0

    .line 1361
    invoke-virtual {v6, v13, v0}, Laaqk;->b(IZ)V

    .line 1362
    .line 1363
    .line 1364
    goto :goto_c

    .line 1365
    :pswitch_3e
    invoke-direct/range {v0 .. v5}, Laehf;->E(Ljava/lang/Object;IIII)Z

    .line 1366
    .line 1367
    .line 1368
    move-result v5

    .line 1369
    if-eqz v5, :cond_7

    .line 1370
    .line 1371
    invoke-virtual {v10, v1, v11, v12}, Lsun/misc/Unsafe;->getInt(Ljava/lang/Object;J)I

    .line 1372
    .line 1373
    .line 1374
    move-result v0

    .line 1375
    invoke-virtual {v6, v13, v0}, Laaqk;->f(II)V

    .line 1376
    .line 1377
    .line 1378
    goto :goto_c

    .line 1379
    :pswitch_3f
    invoke-direct/range {v0 .. v5}, Laehf;->E(Ljava/lang/Object;IIII)Z

    .line 1380
    .line 1381
    .line 1382
    move-result v5

    .line 1383
    if-eqz v5, :cond_7

    .line 1384
    .line 1385
    invoke-virtual {v10, v1, v11, v12}, Lsun/misc/Unsafe;->getLong(Ljava/lang/Object;J)J

    .line 1386
    .line 1387
    .line 1388
    move-result-wide v11

    .line 1389
    invoke-virtual {v6, v13, v11, v12}, Laaqk;->g(IJ)V

    .line 1390
    .line 1391
    .line 1392
    goto :goto_c

    .line 1393
    :pswitch_40
    invoke-direct/range {v0 .. v5}, Laehf;->E(Ljava/lang/Object;IIII)Z

    .line 1394
    .line 1395
    .line 1396
    move-result v5

    .line 1397
    if-eqz v5, :cond_7

    .line 1398
    .line 1399
    invoke-virtual {v10, v1, v11, v12}, Lsun/misc/Unsafe;->getInt(Ljava/lang/Object;J)I

    .line 1400
    .line 1401
    .line 1402
    move-result v0

    .line 1403
    invoke-virtual {v6, v13, v0}, Laaqk;->j(II)V

    .line 1404
    .line 1405
    .line 1406
    goto :goto_c

    .line 1407
    :pswitch_41
    invoke-direct/range {v0 .. v5}, Laehf;->E(Ljava/lang/Object;IIII)Z

    .line 1408
    .line 1409
    .line 1410
    move-result v5

    .line 1411
    if-eqz v5, :cond_7

    .line 1412
    .line 1413
    invoke-virtual {v10, v1, v11, v12}, Lsun/misc/Unsafe;->getLong(Ljava/lang/Object;J)J

    .line 1414
    .line 1415
    .line 1416
    move-result-wide v11

    .line 1417
    invoke-virtual {v6, v13, v11, v12}, Laaqk;->r(IJ)V

    .line 1418
    .line 1419
    .line 1420
    goto :goto_c

    .line 1421
    :pswitch_42
    invoke-direct/range {v0 .. v5}, Laehf;->E(Ljava/lang/Object;IIII)Z

    .line 1422
    .line 1423
    .line 1424
    move-result v5

    .line 1425
    if-eqz v5, :cond_7

    .line 1426
    .line 1427
    invoke-virtual {v10, v1, v11, v12}, Lsun/misc/Unsafe;->getLong(Ljava/lang/Object;J)J

    .line 1428
    .line 1429
    .line 1430
    move-result-wide v11

    .line 1431
    invoke-virtual {v6, v13, v11, v12}, Laaqk;->k(IJ)V

    .line 1432
    .line 1433
    .line 1434
    goto :goto_c

    .line 1435
    :pswitch_43
    invoke-direct/range {v0 .. v5}, Laehf;->E(Ljava/lang/Object;IIII)Z

    .line 1436
    .line 1437
    .line 1438
    move-result v5

    .line 1439
    if-eqz v5, :cond_7

    .line 1440
    .line 1441
    invoke-static {v1, v11, v12}, Laeia;->b(Ljava/lang/Object;J)F

    .line 1442
    .line 1443
    .line 1444
    move-result v0

    .line 1445
    invoke-virtual {v6, v13, v0}, Laaqk;->h(IF)V

    .line 1446
    .line 1447
    .line 1448
    goto :goto_c

    .line 1449
    :pswitch_44
    invoke-direct/range {v0 .. v5}, Laehf;->E(Ljava/lang/Object;IIII)Z

    .line 1450
    .line 1451
    .line 1452
    move-result v5

    .line 1453
    if-eqz v5, :cond_7

    .line 1454
    .line 1455
    invoke-static {v1, v11, v12}, Laeia;->a(Ljava/lang/Object;J)D

    .line 1456
    .line 1457
    .line 1458
    move-result-wide v11

    .line 1459
    invoke-virtual {v6, v13, v11, v12}, Laaqk;->d(ID)V

    .line 1460
    .line 1461
    .line 1462
    :cond_7
    :goto_c
    add-int/lit8 v2, v2, 0x3

    .line 1463
    .line 1464
    const v11, 0xfffff

    .line 1465
    .line 1466
    .line 1467
    move-object/from16 v0, p0

    .line 1468
    .line 1469
    goto/16 :goto_1

    .line 1470
    .line 1471
    :cond_8
    invoke-interface {v8}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 1472
    .line 1473
    .line 1474
    move-result-object v0

    .line 1475
    check-cast v0, Laegk;

    .line 1476
    .line 1477
    throw v16

    .line 1478
    :cond_9
    const/16 v16, 0x0

    .line 1479
    .line 1480
    if-nez v8, :cond_a

    .line 1481
    .line 1482
    invoke-static {v1}, Laehu;->c(Ljava/lang/Object;)Laehv;

    .line 1483
    .line 1484
    .line 1485
    move-result-object v0

    .line 1486
    invoke-virtual {v0, v6}, Laehv;->f(Laaqk;)V

    .line 1487
    .line 1488
    .line 1489
    return-void

    .line 1490
    :cond_a
    invoke-interface {v8}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 1491
    .line 1492
    .line 1493
    move-result-object v0

    .line 1494
    check-cast v0, Laegk;

    .line 1495
    .line 1496
    throw v16

    .line 1497
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_44
        :pswitch_43
        :pswitch_42
        :pswitch_41
        :pswitch_40
        :pswitch_3f
        :pswitch_3e
        :pswitch_3d
        :pswitch_3c
        :pswitch_3b
        :pswitch_3a
        :pswitch_39
        :pswitch_38
        :pswitch_37
        :pswitch_36
        :pswitch_35
        :pswitch_34
        :pswitch_33
        :pswitch_32
        :pswitch_31
        :pswitch_30
        :pswitch_2f
        :pswitch_2e
        :pswitch_2d
        :pswitch_2c
        :pswitch_2b
        :pswitch_2a
        :pswitch_29
        :pswitch_28
        :pswitch_27
        :pswitch_26
        :pswitch_25
        :pswitch_24
        :pswitch_23
        :pswitch_22
        :pswitch_21
        :pswitch_20
        :pswitch_1f
        :pswitch_1e
        :pswitch_1d
        :pswitch_1c
        :pswitch_1b
        :pswitch_1a
        :pswitch_19
        :pswitch_18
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
