.class public final synthetic Lgw;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lbmr;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Lgw;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lgw;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final accept(Ljava/lang/Object;)V
    .locals 3

    .line 1
    iget v0, p0, Lgw;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    packed-switch v0, :pswitch_data_0

    .line 5
    .line 6
    .line 7
    check-cast p1, Lann;

    .line 8
    .line 9
    sget-object p1, Lvjf;->a:Lxhg;

    .line 10
    .line 11
    iget-object p0, p0, Lgw;->a:Ljava/lang/Object;

    .line 12
    .line 13
    check-cast p0, Landroid/view/Surface;

    .line 14
    .line 15
    invoke-virtual {p0}, Landroid/view/Surface;->release()V

    .line 16
    .line 17
    .line 18
    return-void

    .line 19
    :pswitch_0
    check-cast p1, Lann;

    .line 20
    .line 21
    sget-object v0, Lvjf;->a:Lxhg;

    .line 22
    .line 23
    iget p1, p1, Lann;->a:I

    .line 24
    .line 25
    if-eqz p1, :cond_5

    .line 26
    .line 27
    if-eq p1, v1, :cond_0

    .line 28
    .line 29
    const/4 v0, 0x4

    .line 30
    if-eq p1, v0, :cond_0

    .line 31
    .line 32
    const/4 v0, 0x2

    .line 33
    if-ne p1, v0, :cond_5

    .line 34
    .line 35
    :cond_0
    iget-object p0, p0, Lgw;->a:Ljava/lang/Object;

    .line 36
    .line 37
    check-cast p0, Landroid/view/Surface;

    .line 38
    .line 39
    invoke-virtual {p0}, Landroid/view/Surface;->release()V

    .line 40
    .line 41
    .line 42
    return-void

    .line 43
    :pswitch_1
    check-cast p1, Lmhm;

    .line 44
    .line 45
    iget-object p0, p0, Lgw;->a:Ljava/lang/Object;

    .line 46
    .line 47
    check-cast p0, Lmho;

    .line 48
    .line 49
    invoke-virtual {p0, p1}, Lmho;->c(Lmhm;)V

    .line 50
    .line 51
    .line 52
    return-void

    .line 53
    :pswitch_2
    check-cast p1, Lcty;

    .line 54
    .line 55
    iget-object p0, p0, Lgw;->a:Ljava/lang/Object;

    .line 56
    .line 57
    check-cast p0, Ladgg;

    .line 58
    .line 59
    invoke-virtual {p0, p1}, Ladgg;->j(Ljava/lang/Object;)Ljava/lang/Object;

    .line 60
    .line 61
    .line 62
    return-void

    .line 63
    :pswitch_3
    check-cast p1, Lann;

    .line 64
    .line 65
    iget-object p0, p0, Lgw;->a:Ljava/lang/Object;

    .line 66
    .line 67
    check-cast p0, Lbdi;

    .line 68
    .line 69
    invoke-virtual {p0, p1}, Lbdi;->b(Ljava/lang/Object;)Z

    .line 70
    .line 71
    .line 72
    return-void

    .line 73
    :pswitch_4
    iget-object p0, p0, Lgw;->a:Ljava/lang/Object;

    .line 74
    .line 75
    check-cast p1, Lano;

    .line 76
    .line 77
    invoke-interface {p0}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 78
    .line 79
    .line 80
    move-result-object p0

    .line 81
    invoke-interface {p0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 82
    .line 83
    .line 84
    move-result-object p0

    .line 85
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 86
    .line 87
    .line 88
    move-result v0

    .line 89
    if-eqz v0, :cond_5

    .line 90
    .line 91
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 92
    .line 93
    .line 94
    move-result-object v0

    .line 95
    check-cast v0, Ljava/util/Map$Entry;

    .line 96
    .line 97
    iget v1, p1, Lano;->b:I

    .line 98
    .line 99
    invoke-interface {v0}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 100
    .line 101
    .line 102
    move-result-object v2

    .line 103
    check-cast v2, Laxi;

    .line 104
    .line 105
    iget v2, v2, Laxi;->e:I

    .line 106
    .line 107
    sub-int/2addr v1, v2

    .line 108
    invoke-interface {v0}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 109
    .line 110
    .line 111
    move-result-object v2

    .line 112
    check-cast v2, Laxi;

    .line 113
    .line 114
    iget-boolean v2, v2, Laxi;->f:Z

    .line 115
    .line 116
    if-eqz v2, :cond_1

    .line 117
    .line 118
    neg-int v1, v1

    .line 119
    :cond_1
    sget-object v2, Lauk;->a:Landroid/graphics/RectF;

    .line 120
    .line 121
    invoke-interface {v0}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 122
    .line 123
    .line 124
    move-result-object v0

    .line 125
    check-cast v0, Lawp;

    .line 126
    .line 127
    rem-int/lit16 v1, v1, 0x168

    .line 128
    .line 129
    add-int/lit16 v1, v1, 0x168

    .line 130
    .line 131
    rem-int/lit16 v1, v1, 0x168

    .line 132
    .line 133
    const/4 v2, -0x1

    .line 134
    invoke-virtual {v0, v1, v2}, Lawp;->j(II)V

    .line 135
    .line 136
    .line 137
    goto :goto_0

    .line 138
    :pswitch_5
    check-cast p1, Laou;

    .line 139
    .line 140
    iget-object v0, p1, Laou;->a:Laow;

    .line 141
    .line 142
    invoke-virtual {v0}, Laow;->b()Z

    .line 143
    .line 144
    .line 145
    move-result v0

    .line 146
    if-eqz v0, :cond_2

    .line 147
    .line 148
    const-string p0, "ProcessingNode"

    .line 149
    .line 150
    const-string v0, "The postview image is closed due to request aborted"

    .line 151
    .line 152
    invoke-static {p0, v0}, Lamq;->d(Ljava/lang/String;Ljava/lang/String;)V

    .line 153
    .line 154
    .line 155
    iget-object p0, p1, Laou;->b:Lamm;

    .line 156
    .line 157
    invoke-interface {p0}, Lamm;->close()V

    .line 158
    .line 159
    .line 160
    goto :goto_1

    .line 161
    :cond_2
    iget-object p0, p0, Lgw;->a:Ljava/lang/Object;

    .line 162
    .line 163
    new-instance v0, Lvq;

    .line 164
    .line 165
    const/16 v1, 0x12

    .line 166
    .line 167
    invoke-direct {v0, p0, p1, v1}, Lvq;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 168
    .line 169
    .line 170
    check-cast p0, Laov;

    .line 171
    .line 172
    iget-object p0, p0, Laov;->a:Ljava/util/concurrent/Executor;

    .line 173
    .line 174
    invoke-interface {p0, v0}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 175
    .line 176
    .line 177
    goto :goto_1

    .line 178
    :pswitch_6
    check-cast p1, Laou;

    .line 179
    .line 180
    iget-object v0, p1, Laou;->a:Laow;

    .line 181
    .line 182
    invoke-virtual {v0}, Laow;->b()Z

    .line 183
    .line 184
    .line 185
    move-result v0

    .line 186
    if-eqz v0, :cond_3

    .line 187
    .line 188
    iget-object p0, p1, Laou;->b:Lamm;

    .line 189
    .line 190
    invoke-interface {p0}, Lamm;->close()V

    .line 191
    .line 192
    .line 193
    goto :goto_1

    .line 194
    :cond_3
    iget-object p0, p0, Lgw;->a:Ljava/lang/Object;

    .line 195
    .line 196
    new-instance v0, Lvq;

    .line 197
    .line 198
    const/16 v1, 0xf

    .line 199
    .line 200
    invoke-direct {v0, p0, p1, v1}, Lvq;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 201
    .line 202
    .line 203
    check-cast p0, Laov;

    .line 204
    .line 205
    iget-object p0, p0, Laov;->a:Ljava/util/concurrent/Executor;

    .line 206
    .line 207
    invoke-interface {p0, v0}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 208
    .line 209
    .line 210
    goto :goto_1

    .line 211
    :pswitch_7
    check-cast p1, Laoy;

    .line 212
    .line 213
    iget-object p0, p0, Lgw;->a:Ljava/lang/Object;

    .line 214
    .line 215
    check-cast p0, Laaqb;

    .line 216
    .line 217
    invoke-virtual {p0, p1}, Laaqb;->k(Laoy;)V

    .line 218
    .line 219
    .line 220
    goto :goto_1

    .line 221
    :pswitch_8
    check-cast p1, Laow;

    .line 222
    .line 223
    iget-object p0, p0, Lgw;->a:Ljava/lang/Object;

    .line 224
    .line 225
    check-cast p0, Laaqb;

    .line 226
    .line 227
    invoke-virtual {p0, p1}, Laaqb;->j(Laow;)V

    .line 228
    .line 229
    .line 230
    iget-object p0, p0, Laaqb;->c:Ljava/lang/Object;

    .line 231
    .line 232
    check-cast p0, Laop;

    .line 233
    .line 234
    iget-object v0, p0, Laop;->a:Laow;

    .line 235
    .line 236
    if-eqz v0, :cond_4

    .line 237
    .line 238
    const/4 v1, 0x0

    .line 239
    :cond_4
    const-string v0, "Pending request should be null"

    .line 240
    .line 241
    invoke-static {v1, v0}, Lbou;->i(ZLjava/lang/String;)V

    .line 242
    .line 243
    .line 244
    iput-object p1, p0, Laop;->a:Laow;

    .line 245
    .line 246
    goto :goto_1

    .line 247
    :pswitch_9
    check-cast p1, Laow;

    .line 248
    .line 249
    iget-object p0, p0, Lgw;->a:Ljava/lang/Object;

    .line 250
    .line 251
    check-cast p0, Laaqb;

    .line 252
    .line 253
    invoke-virtual {p0, p1}, Laaqb;->j(Laow;)V

    .line 254
    .line 255
    .line 256
    goto :goto_1

    .line 257
    :pswitch_a
    check-cast p1, Landroid/graphics/Typeface;

    .line 258
    .line 259
    iget-object p0, p0, Lgw;->a:Ljava/lang/Object;

    .line 260
    .line 261
    check-cast p0, Lgr;

    .line 262
    .line 263
    invoke-static {p0, p1}, Lgr;->b(Lgr;Landroid/graphics/Typeface;)V

    .line 264
    .line 265
    .line 266
    goto :goto_1

    .line 267
    :pswitch_b
    check-cast p1, Landroid/graphics/Typeface;

    .line 268
    .line 269
    iget-object p0, p0, Lgw;->a:Ljava/lang/Object;

    .line 270
    .line 271
    check-cast p0, Lgx;

    .line 272
    .line 273
    invoke-static {p0, p1}, Lgx;->c(Lgx;Landroid/graphics/Typeface;)V

    .line 274
    .line 275
    .line 276
    :cond_5
    :goto_1
    return-void

    .line 277
    :pswitch_data_0
    .packed-switch 0x0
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
