.class public final synthetic Llpe;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/Comparator;


# instance fields
.field private final synthetic $cid:I


# direct methods
.method public synthetic constructor <init>(I)V
    .locals 0

    .line 1
    iput p1, p0, Llpe;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final compare(Ljava/lang/Object;Ljava/lang/Object;)I
    .locals 5

    .line 1
    iget p0, p0, Llpe;->$cid:I

    .line 2
    .line 3
    const/4 v0, -0x1

    .line 4
    const/4 v1, 0x0

    .line 5
    const/4 v2, 0x1

    .line 6
    packed-switch p0, :pswitch_data_0

    .line 7
    .line 8
    .line 9
    check-cast p1, Ljava/lang/String;

    .line 10
    .line 11
    check-cast p2, Ljava/lang/String;

    .line 12
    .line 13
    sget p0, Ladyy;->e:I

    .line 14
    .line 15
    if-ne p1, p2, :cond_7

    .line 16
    .line 17
    goto/16 :goto_0

    .line 18
    .line 19
    :pswitch_0
    check-cast p1, Ljava/util/Map$Entry;

    .line 20
    .line 21
    invoke-interface {p1}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    check-cast p0, Ljava/lang/String;

    .line 26
    .line 27
    check-cast p2, Ljava/util/Map$Entry;

    .line 28
    .line 29
    invoke-interface {p2}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 30
    .line 31
    .line 32
    move-result-object p1

    .line 33
    check-cast p1, Ljava/lang/String;

    .line 34
    .line 35
    invoke-virtual {p0, p1}, Ljava/lang/String;->compareTo(Ljava/lang/String;)I

    .line 36
    .line 37
    .line 38
    move-result v0

    .line 39
    return v0

    .line 40
    :pswitch_1
    invoke-static {p1}, Lxla;->a(Ljava/lang/Object;)Lxla;

    .line 41
    .line 42
    .line 43
    move-result-object p0

    .line 44
    invoke-static {p2}, Lxla;->a(Ljava/lang/Object;)Lxla;

    .line 45
    .line 46
    .line 47
    move-result-object v0

    .line 48
    if-ne p0, v0, :cond_4

    .line 49
    .line 50
    invoke-virtual {p0}, Ljava/lang/Enum;->ordinal()I

    .line 51
    .line 52
    .line 53
    move-result p0

    .line 54
    if-eqz p0, :cond_3

    .line 55
    .line 56
    if-eq p0, v2, :cond_2

    .line 57
    .line 58
    const/4 v0, 0x2

    .line 59
    if-eq p0, v0, :cond_1

    .line 60
    .line 61
    const/4 v0, 0x3

    .line 62
    if-ne p0, v0, :cond_0

    .line 63
    .line 64
    check-cast p1, Ljava/lang/Double;

    .line 65
    .line 66
    check-cast p2, Ljava/lang/Double;

    .line 67
    .line 68
    invoke-virtual {p1, p2}, Ljava/lang/Double;->compareTo(Ljava/lang/Double;)I

    .line 69
    .line 70
    .line 71
    move-result v0

    .line 72
    return v0

    .line 73
    :cond_0
    const/4 p0, 0x0

    .line 74
    throw p0

    .line 75
    :cond_1
    check-cast p1, Ljava/lang/Long;

    .line 76
    .line 77
    check-cast p2, Ljava/lang/Long;

    .line 78
    .line 79
    invoke-virtual {p1, p2}, Ljava/lang/Long;->compareTo(Ljava/lang/Long;)I

    .line 80
    .line 81
    .line 82
    move-result v0

    .line 83
    return v0

    .line 84
    :cond_2
    check-cast p1, Ljava/lang/String;

    .line 85
    .line 86
    check-cast p2, Ljava/lang/String;

    .line 87
    .line 88
    invoke-virtual {p1, p2}, Ljava/lang/String;->compareTo(Ljava/lang/String;)I

    .line 89
    .line 90
    .line 91
    move-result v0

    .line 92
    return v0

    .line 93
    :cond_3
    check-cast p1, Ljava/lang/Boolean;

    .line 94
    .line 95
    check-cast p2, Ljava/lang/Boolean;

    .line 96
    .line 97
    invoke-virtual {p1, p2}, Ljava/lang/Boolean;->compareTo(Ljava/lang/Boolean;)I

    .line 98
    .line 99
    .line 100
    move-result v0

    .line 101
    return v0

    .line 102
    :cond_4
    invoke-virtual {p0, v0}, Lxla;->compareTo(Ljava/lang/Enum;)I

    .line 103
    .line 104
    .line 105
    move-result v0

    .line 106
    return v0

    .line 107
    :pswitch_2
    check-cast p1, Lung;

    .line 108
    .line 109
    check-cast p2, Lung;

    .line 110
    .line 111
    sget p0, Lunb;->n:I

    .line 112
    .line 113
    invoke-virtual {p1}, Lung;->b()I

    .line 114
    .line 115
    .line 116
    move-result p0

    .line 117
    int-to-long v0, p0

    .line 118
    invoke-virtual {p2}, Lung;->b()I

    .line 119
    .line 120
    .line 121
    move-result p0

    .line 122
    int-to-long v2, p0

    .line 123
    invoke-static {v0, v1, v2, v3}, Ljava/lang/Long;->compare(JJ)I

    .line 124
    .line 125
    .line 126
    move-result v0

    .line 127
    if-nez v0, :cond_a

    .line 128
    .line 129
    invoke-virtual {p1}, Lung;->f()I

    .line 130
    .line 131
    .line 132
    move-result p0

    .line 133
    int-to-long v0, p0

    .line 134
    invoke-virtual {p2}, Lung;->f()I

    .line 135
    .line 136
    .line 137
    move-result p0

    .line 138
    int-to-long v2, p0

    .line 139
    invoke-static {v0, v1, v2, v3}, Ljava/lang/Long;->compare(JJ)I

    .line 140
    .line 141
    .line 142
    move-result v0

    .line 143
    if-nez v0, :cond_a

    .line 144
    .line 145
    invoke-virtual {p1}, Lung;->c()J

    .line 146
    .line 147
    .line 148
    move-result-wide p0

    .line 149
    invoke-virtual {p2}, Lung;->c()J

    .line 150
    .line 151
    .line 152
    move-result-wide v0

    .line 153
    invoke-static {p0, p1, v0, v1}, Ljava/lang/Long;->compare(JJ)I

    .line 154
    .line 155
    .line 156
    move-result v0

    .line 157
    return v0

    .line 158
    :pswitch_3
    check-cast p1, Lung;

    .line 159
    .line 160
    check-cast p2, Lung;

    .line 161
    .line 162
    sget p0, Lunb;->n:I

    .line 163
    .line 164
    invoke-virtual {p1}, Lung;->e()Lukd;

    .line 165
    .line 166
    .line 167
    move-result-object p0

    .line 168
    invoke-virtual {p2}, Lung;->e()Lukd;

    .line 169
    .line 170
    .line 171
    move-result-object p1

    .line 172
    invoke-virtual {p0, p1}, Lukd;->c(Lukd;)I

    .line 173
    .line 174
    .line 175
    move-result v0

    .line 176
    return v0

    .line 177
    :pswitch_4
    check-cast p1, Lulo;

    .line 178
    .line 179
    check-cast p2, Lulo;

    .line 180
    .line 181
    invoke-virtual {p1}, Lulo;->o()Lukd;

    .line 182
    .line 183
    .line 184
    move-result-object p0

    .line 185
    invoke-virtual {p2}, Lulo;->o()Lukd;

    .line 186
    .line 187
    .line 188
    move-result-object p1

    .line 189
    invoke-virtual {p0, p1}, Lukd;->c(Lukd;)I

    .line 190
    .line 191
    .line 192
    move-result v0

    .line 193
    return v0

    .line 194
    :pswitch_5
    check-cast p1, Lulo;

    .line 195
    .line 196
    check-cast p2, Lulo;

    .line 197
    .line 198
    invoke-virtual {p1}, Lulo;->o()Lukd;

    .line 199
    .line 200
    .line 201
    move-result-object p0

    .line 202
    invoke-virtual {p2}, Lulo;->o()Lukd;

    .line 203
    .line 204
    .line 205
    move-result-object p1

    .line 206
    invoke-virtual {p0, p1}, Lukd;->c(Lukd;)I

    .line 207
    .line 208
    .line 209
    move-result v0

    .line 210
    return v0

    .line 211
    :pswitch_6
    check-cast p1, Lrsj;

    .line 212
    .line 213
    iget-object p0, p1, Lrsj;->d:Lrsi;

    .line 214
    .line 215
    iget p0, p0, Lrsi;->a:I

    .line 216
    .line 217
    iget p1, p1, Lrsj;->c:I

    .line 218
    .line 219
    check-cast p2, Lrsj;

    .line 220
    .line 221
    iget-object v0, p2, Lrsj;->d:Lrsi;

    .line 222
    .line 223
    iget v0, v0, Lrsi;->a:I

    .line 224
    .line 225
    iget p2, p2, Lrsj;->c:I

    .line 226
    .line 227
    sget-object v1, Lrsc;->a:Ljava/util/Comparator;

    .line 228
    .line 229
    invoke-static {v0, p0}, Ljava/lang/Integer;->compare(II)I

    .line 230
    .line 231
    .line 232
    move-result v0

    .line 233
    if-nez v0, :cond_a

    .line 234
    .line 235
    invoke-static {p2, p1}, Ljava/lang/Integer;->compare(II)I

    .line 236
    .line 237
    .line 238
    move-result v0

    .line 239
    goto :goto_1

    .line 240
    :pswitch_7
    check-cast p1, Lrsa;

    .line 241
    .line 242
    iget p0, p1, Lrsa;->f:I

    .line 243
    .line 244
    iget p1, p1, Lrsa;->e:I

    .line 245
    .line 246
    check-cast p2, Lrsa;

    .line 247
    .line 248
    iget v0, p2, Lrsa;->f:I

    .line 249
    .line 250
    iget p2, p2, Lrsa;->e:I

    .line 251
    .line 252
    sget-object v1, Lrsc;->a:Ljava/util/Comparator;

    .line 253
    .line 254
    invoke-static {v0, p0}, Ljava/lang/Integer;->compare(II)I

    .line 255
    .line 256
    .line 257
    move-result v0

    .line 258
    if-nez v0, :cond_a

    .line 259
    .line 260
    invoke-static {p2, p1}, Ljava/lang/Integer;->compare(II)I

    .line 261
    .line 262
    .line 263
    move-result v0

    .line 264
    goto :goto_1

    .line 265
    :pswitch_8
    check-cast p1, Lcom/google/learning/expander/pod/inferenceapi/core/PredictionResult;

    .line 266
    .line 267
    iget p0, p1, Lcom/google/learning/expander/pod/inferenceapi/core/PredictionResult;->b:F

    .line 268
    .line 269
    check-cast p2, Lcom/google/learning/expander/pod/inferenceapi/core/PredictionResult;

    .line 270
    .line 271
    iget v3, p2, Lcom/google/learning/expander/pod/inferenceapi/core/PredictionResult;->b:F

    .line 272
    .line 273
    sget-object v4, Ljjx;->a:Lxhg;

    .line 274
    .line 275
    invoke-static {p0, v3}, Ljava/lang/Float;->compare(FF)I

    .line 276
    .line 277
    .line 278
    move-result p0

    .line 279
    if-eqz p0, :cond_5

    .line 280
    .line 281
    move v0, p0

    .line 282
    goto :goto_1

    .line 283
    :cond_5
    iget-object p0, p1, Lcom/google/learning/expander/pod/inferenceapi/core/PredictionResult;->a:Ljava/lang/Object;

    .line 284
    .line 285
    const-string p1, "neutral"

    .line 286
    .line 287
    invoke-virtual {p1, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 288
    .line 289
    .line 290
    move-result p0

    .line 291
    if-nez p0, :cond_8

    .line 292
    .line 293
    iget-object p0, p2, Lcom/google/learning/expander/pod/inferenceapi/core/PredictionResult;->a:Ljava/lang/Object;

    .line 294
    .line 295
    invoke-virtual {p1, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 296
    .line 297
    .line 298
    move-result p0

    .line 299
    if-nez p0, :cond_a

    .line 300
    .line 301
    :goto_0
    move v0, v1

    .line 302
    goto :goto_1

    .line 303
    :pswitch_9
    check-cast p1, Llhz;

    .line 304
    .line 305
    iget-object p0, p1, Llhz;->a:Ljava/lang/String;

    .line 306
    .line 307
    check-cast p2, Llhz;

    .line 308
    .line 309
    iget-object v0, p2, Llhz;->a:Ljava/lang/String;

    .line 310
    .line 311
    invoke-virtual {p0, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 312
    .line 313
    .line 314
    move-result v1

    .line 315
    if-nez v1, :cond_6

    .line 316
    .line 317
    invoke-virtual {p0, v0}, Ljava/lang/String;->compareTo(Ljava/lang/String;)I

    .line 318
    .line 319
    .line 320
    move-result v0

    .line 321
    goto :goto_1

    .line 322
    :cond_6
    invoke-virtual {p1}, Llhz;->a()J

    .line 323
    .line 324
    .line 325
    move-result-wide p0

    .line 326
    invoke-virtual {p2}, Llhz;->a()J

    .line 327
    .line 328
    .line 329
    move-result-wide v0

    .line 330
    invoke-static {p0, p1, v0, v1}, Ljava/lang/Long;->compare(JJ)I

    .line 331
    .line 332
    .line 333
    move-result v0

    .line 334
    goto :goto_1

    .line 335
    :cond_7
    if-eqz p1, :cond_a

    .line 336
    .line 337
    if-nez p2, :cond_9

    .line 338
    .line 339
    :cond_8
    move v0, v2

    .line 340
    goto :goto_1

    .line 341
    :cond_9
    invoke-virtual {p1, p2}, Ljava/lang/String;->compareToIgnoreCase(Ljava/lang/String;)I

    .line 342
    .line 343
    .line 344
    move-result v0

    .line 345
    :cond_a
    :goto_1
    return v0

    .line 346
    nop

    .line 347
    :pswitch_data_0
    .packed-switch 0x0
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
