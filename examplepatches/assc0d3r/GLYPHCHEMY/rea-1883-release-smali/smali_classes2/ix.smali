.class public final Lix;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/Comparator;


# instance fields
.field private final synthetic $cid:I


# direct methods
.method public constructor <init>(I)V
    .locals 0

    .line 10
    iput p1, p0, Lix;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Lacbo;I)V
    .locals 0

    .line 11
    iput p2, p0, Lix;->$cid:I

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Laebh;I)V
    .locals 0

    .line 12
    iput p2, p0, Lix;->$cid:I

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Lfhf;I)V
    .locals 0

    .line 1
    iput p2, p0, Lix;->$cid:I

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final synthetic compare(Ljava/lang/Object;Ljava/lang/Object;)I
    .locals 5

    .line 1
    iget p0, p0, Lix;->$cid:I

    .line 2
    .line 3
    const/4 v0, -0x1

    .line 4
    const/4 v1, 0x1

    .line 5
    const/4 v2, 0x0

    .line 6
    packed-switch p0, :pswitch_data_0

    .line 7
    .line 8
    .line 9
    check-cast p1, Laeci;

    .line 10
    .line 11
    check-cast p2, Laeci;

    .line 12
    .line 13
    iget p0, p2, Laeci;->b:I

    .line 14
    .line 15
    iget p1, p1, Laeci;->b:I

    .line 16
    .line 17
    invoke-static {p0, p1}, Ljava/lang/Integer;->compare(II)I

    .line 18
    .line 19
    .line 20
    move-result v0

    .line 21
    return v0

    .line 22
    :pswitch_0
    check-cast p1, Laebk;

    .line 23
    .line 24
    iget-wide p0, p1, Laebk;->a:J

    .line 25
    .line 26
    check-cast p2, Laebk;

    .line 27
    .line 28
    iget-wide v0, p2, Laebk;->a:J

    .line 29
    .line 30
    invoke-static {p0, p1, v0, v1}, Ljava/lang/Long;->compare(JJ)I

    .line 31
    .line 32
    .line 33
    move-result v0

    .line 34
    return v0

    .line 35
    :pswitch_1
    check-cast p1, Lacbl;

    .line 36
    .line 37
    check-cast p2, Lacbl;

    .line 38
    .line 39
    invoke-virtual {p1}, Lacbl;->a()I

    .line 40
    .line 41
    .line 42
    move-result p0

    .line 43
    invoke-virtual {p2}, Lacbl;->a()I

    .line 44
    .line 45
    .line 46
    move-result p1

    .line 47
    goto/16 :goto_0

    .line 48
    .line 49
    :pswitch_2
    check-cast p1, Landroid/view/View;

    .line 50
    .line 51
    check-cast p2, Landroid/view/View;

    .line 52
    .line 53
    invoke-virtual {p1}, Landroid/view/View;->getTop()I

    .line 54
    .line 55
    .line 56
    move-result p0

    .line 57
    invoke-virtual {p2}, Landroid/view/View;->getTop()I

    .line 58
    .line 59
    .line 60
    move-result p1

    .line 61
    goto/16 :goto_0

    .line 62
    .line 63
    :pswitch_3
    check-cast p1, Lvxa;

    .line 64
    .line 65
    check-cast p2, Lvxa;

    .line 66
    .line 67
    iget-short p0, p1, Lvxa;->c:S

    .line 68
    .line 69
    iget-short p1, p2, Lvxa;->c:S

    .line 70
    .line 71
    goto/16 :goto_0

    .line 72
    .line 73
    :pswitch_4
    check-cast p1, Lqac;

    .line 74
    .line 75
    check-cast p2, Lqac;

    .line 76
    .line 77
    iget-wide p0, p1, Lqac;->e:J

    .line 78
    .line 79
    iget-wide v0, p2, Lqac;->e:J

    .line 80
    .line 81
    invoke-static {p0, p1, v0, v1}, Ljava/lang/Long;->compare(JJ)I

    .line 82
    .line 83
    .line 84
    move-result v0

    .line 85
    return v0

    .line 86
    :pswitch_5
    check-cast p1, Lpzl;

    .line 87
    .line 88
    check-cast p2, Lpzl;

    .line 89
    .line 90
    invoke-virtual {p1}, Lpzl;->b()F

    .line 91
    .line 92
    .line 93
    move-result p0

    .line 94
    invoke-virtual {p2}, Lpzl;->b()F

    .line 95
    .line 96
    .line 97
    move-result p1

    .line 98
    invoke-static {p0, p1}, Ljava/lang/Float;->compare(FF)I

    .line 99
    .line 100
    .line 101
    move-result v0

    .line 102
    return v0

    .line 103
    :pswitch_6
    check-cast p1, Lpzl;

    .line 104
    .line 105
    check-cast p2, Lpzl;

    .line 106
    .line 107
    invoke-virtual {p1}, Lpzl;->c()F

    .line 108
    .line 109
    .line 110
    move-result p0

    .line 111
    invoke-virtual {p2}, Lpzl;->c()F

    .line 112
    .line 113
    .line 114
    move-result v0

    .line 115
    invoke-static {p0, v0}, Ljava/lang/Float;->compare(FF)I

    .line 116
    .line 117
    .line 118
    move-result v0

    .line 119
    if-nez v0, :cond_6

    .line 120
    .line 121
    iget p0, p2, Lpzl;->c:F

    .line 122
    .line 123
    iget p1, p1, Lpzl;->c:F

    .line 124
    .line 125
    invoke-static {p0, p1}, Ljava/lang/Float;->compare(FF)I

    .line 126
    .line 127
    .line 128
    move-result v0

    .line 129
    return v0

    .line 130
    :pswitch_7
    check-cast p1, Lpzl;

    .line 131
    .line 132
    check-cast p2, Lpzl;

    .line 133
    .line 134
    invoke-virtual {p1}, Lpzl;->a()F

    .line 135
    .line 136
    .line 137
    move-result p0

    .line 138
    invoke-virtual {p2}, Lpzl;->a()F

    .line 139
    .line 140
    .line 141
    move-result p1

    .line 142
    invoke-static {p0, p1}, Ljava/lang/Float;->compare(FF)I

    .line 143
    .line 144
    .line 145
    move-result v0

    .line 146
    return v0

    .line 147
    :pswitch_8
    check-cast p1, Lnqy;

    .line 148
    .line 149
    check-cast p2, Lnqy;

    .line 150
    .line 151
    iget p0, p2, Lnqy;->e:F

    .line 152
    .line 153
    iget p1, p1, Lnqy;->e:F

    .line 154
    .line 155
    invoke-static {p0, p1}, Ljava/lang/Float;->compare(FF)I

    .line 156
    .line 157
    .line 158
    move-result v0

    .line 159
    return v0

    .line 160
    :pswitch_9
    check-cast p1, Lbmt;

    .line 161
    .line 162
    check-cast p2, Lbmt;

    .line 163
    .line 164
    iget-object p0, p1, Lbmt;->b:Ljava/lang/Object;

    .line 165
    .line 166
    check-cast p0, Ljava/lang/Float;

    .line 167
    .line 168
    invoke-virtual {p0}, Ljava/lang/Float;->floatValue()F

    .line 169
    .line 170
    .line 171
    move-result p0

    .line 172
    iget-object p1, p2, Lbmt;->b:Ljava/lang/Object;

    .line 173
    .line 174
    check-cast p1, Ljava/lang/Float;

    .line 175
    .line 176
    invoke-virtual {p1}, Ljava/lang/Float;->floatValue()F

    .line 177
    .line 178
    .line 179
    move-result p1

    .line 180
    cmpl-float p2, p1, p0

    .line 181
    .line 182
    if-gtz p2, :cond_3

    .line 183
    .line 184
    cmpl-float p0, p0, p1

    .line 185
    .line 186
    if-lez p0, :cond_5

    .line 187
    .line 188
    goto :goto_4

    .line 189
    :pswitch_a
    check-cast p1, [I

    .line 190
    .line 191
    check-cast p2, [I

    .line 192
    .line 193
    aget p0, p1, v2

    .line 194
    .line 195
    aget p1, p2, v2

    .line 196
    .line 197
    goto :goto_0

    .line 198
    :pswitch_b
    check-cast p1, Lcqe;

    .line 199
    .line 200
    check-cast p2, Lcqe;

    .line 201
    .line 202
    iget p0, p1, Lcqe;->b:I

    .line 203
    .line 204
    iget p1, p2, Lcqe;->b:I

    .line 205
    .line 206
    goto :goto_0

    .line 207
    :pswitch_c
    check-cast p1, Landroid/view/View;

    .line 208
    .line 209
    check-cast p2, Landroid/view/View;

    .line 210
    .line 211
    sget-object p0, Lboz;->a:[I

    .line 212
    .line 213
    invoke-virtual {p1}, Landroid/view/View;->getZ()F

    .line 214
    .line 215
    .line 216
    move-result p0

    .line 217
    invoke-virtual {p2}, Landroid/view/View;->getZ()F

    .line 218
    .line 219
    .line 220
    move-result p1

    .line 221
    cmpl-float p2, p0, p1

    .line 222
    .line 223
    if-gtz p2, :cond_6

    .line 224
    .line 225
    cmpg-float p0, p0, p1

    .line 226
    .line 227
    if-gez p0, :cond_5

    .line 228
    .line 229
    goto :goto_3

    .line 230
    :pswitch_d
    check-cast p1, Lbef;

    .line 231
    .line 232
    check-cast p2, Lbef;

    .line 233
    .line 234
    iget p0, p1, Lbef;->a:I

    .line 235
    .line 236
    iget p1, p2, Lbef;->a:I

    .line 237
    .line 238
    invoke-static {p0, p1}, Ljava/lang/Integer;->compare(II)I

    .line 239
    .line 240
    .line 241
    move-result v0

    .line 242
    goto :goto_4

    .line 243
    :pswitch_e
    check-cast p1, Lbdx;

    .line 244
    .line 245
    check-cast p2, Lbdx;

    .line 246
    .line 247
    iget p0, p1, Lbdx;->c:I

    .line 248
    .line 249
    iget p1, p2, Lbdx;->c:I

    .line 250
    .line 251
    goto :goto_0

    .line 252
    :pswitch_f
    check-cast p1, Lwnm;

    .line 253
    .line 254
    check-cast p2, Lwnm;

    .line 255
    .line 256
    iget p0, p1, Lwnm;->b:I

    .line 257
    .line 258
    iget p1, p2, Lwnm;->b:I

    .line 259
    .line 260
    :goto_0
    sub-int v0, p0, p1

    .line 261
    .line 262
    goto :goto_4

    .line 263
    :pswitch_10
    check-cast p1, Laave;

    .line 264
    .line 265
    check-cast p2, Laave;

    .line 266
    .line 267
    iget-object p0, p1, Laave;->e:Ljava/lang/Object;

    .line 268
    .line 269
    if-eqz p0, :cond_0

    .line 270
    .line 271
    move v3, v2

    .line 272
    goto :goto_1

    .line 273
    :cond_0
    move v3, v1

    .line 274
    :goto_1
    iget-object v4, p2, Laave;->e:Ljava/lang/Object;

    .line 275
    .line 276
    if-eqz v4, :cond_1

    .line 277
    .line 278
    move v4, v2

    .line 279
    goto :goto_2

    .line 280
    :cond_1
    move v4, v1

    .line 281
    :goto_2
    if-eq v3, v4, :cond_2

    .line 282
    .line 283
    if-nez p0, :cond_6

    .line 284
    .line 285
    goto :goto_3

    .line 286
    :cond_2
    iget-boolean p0, p1, Laave;->d:Z

    .line 287
    .line 288
    iget-boolean v3, p2, Laave;->d:Z

    .line 289
    .line 290
    if-eq p0, v3, :cond_4

    .line 291
    .line 292
    if-nez p0, :cond_6

    .line 293
    .line 294
    :cond_3
    :goto_3
    move v0, v1

    .line 295
    goto :goto_4

    .line 296
    :cond_4
    iget p0, p2, Laave;->b:I

    .line 297
    .line 298
    iget v0, p1, Laave;->b:I

    .line 299
    .line 300
    sub-int v0, p0, v0

    .line 301
    .line 302
    if-nez v0, :cond_6

    .line 303
    .line 304
    iget p0, p1, Laave;->a:I

    .line 305
    .line 306
    iget p1, p2, Laave;->a:I

    .line 307
    .line 308
    sub-int v0, p0, p1

    .line 309
    .line 310
    if-nez v0, :cond_6

    .line 311
    .line 312
    :cond_5
    move v0, v2

    .line 313
    :cond_6
    :goto_4
    return v0

    .line 314
    nop

    .line 315
    :pswitch_data_0
    .packed-switch 0x0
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
