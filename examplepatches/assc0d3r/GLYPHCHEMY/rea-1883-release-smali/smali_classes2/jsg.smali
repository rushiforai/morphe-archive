.class public final synthetic Ljsg;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwsj;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Ljsg;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Ljsg;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final get()Ljava/lang/Object;
    .locals 2

    .line 1
    iget v0, p0, Ljsg;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    packed-switch v0, :pswitch_data_0

    .line 5
    .line 6
    .line 7
    iget-object p0, p0, Ljsg;->a:Ljava/lang/Object;

    .line 8
    .line 9
    check-cast p0, Lpsd;

    .line 10
    .line 11
    invoke-virtual {p0}, Lpsd;->H()Lpsc;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    iget p0, p0, Lpsc;->c:I

    .line 16
    .line 17
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    return-object v1

    .line 22
    :pswitch_0
    iget-object p0, p0, Ljsg;->a:Ljava/lang/Object;

    .line 23
    .line 24
    move-object v0, p0

    .line 25
    check-cast v0, Lpsd;

    .line 26
    .line 27
    iget-object v0, v0, Lpsd;->p:Lpjl;

    .line 28
    .line 29
    if-eqz v0, :cond_0

    .line 30
    .line 31
    invoke-interface {v0}, Lpjl;->g()Z

    .line 32
    .line 33
    .line 34
    move-result v1

    .line 35
    if-eqz v1, :cond_0

    .line 36
    .line 37
    invoke-interface {v0}, Lpjl;->a()F

    .line 38
    .line 39
    .line 40
    move-result p0

    .line 41
    float-to-double v0, p0

    .line 42
    invoke-static {v0, v1}, Ljava/lang/Math;->sqrt(D)D

    .line 43
    .line 44
    .line 45
    move-result-wide v0

    .line 46
    goto :goto_0

    .line 47
    :cond_0
    check-cast p0, Lpux;

    .line 48
    .line 49
    invoke-virtual {p0}, Lpux;->ak()Lptl;

    .line 50
    .line 51
    .line 52
    move-result-object p0

    .line 53
    invoke-virtual {p0}, Lptl;->b()F

    .line 54
    .line 55
    .line 56
    move-result p0

    .line 57
    float-to-double v0, p0

    .line 58
    invoke-static {v0, v1}, Ljava/lang/Math;->sqrt(D)D

    .line 59
    .line 60
    .line 61
    move-result-wide v0

    .line 62
    :goto_0
    double-to-float p0, v0

    .line 63
    invoke-static {p0}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 64
    .line 65
    .line 66
    move-result-object v1

    .line 67
    return-object v1

    .line 68
    :pswitch_1
    invoke-static {}, Lqnq;->a()Lqnp;

    .line 69
    .line 70
    .line 71
    move-result-object v0

    .line 72
    invoke-virtual {v0}, Lqnp;->a()Lqnq;

    .line 73
    .line 74
    .line 75
    move-result-object v0

    .line 76
    new-instance v1, Lqnp;

    .line 77
    .line 78
    invoke-direct {v1, v0}, Lqnp;-><init>(Lqnq;)V

    .line 79
    .line 80
    .line 81
    sget-object v0, Lj$/time/Duration;->ZERO:Lj$/time/Duration;

    .line 82
    .line 83
    invoke-virtual {v1, v0}, Lqnp;->b(Lj$/time/Duration;)V

    .line 84
    .line 85
    .line 86
    invoke-virtual {v1}, Lqnp;->a()Lqnq;

    .line 87
    .line 88
    .line 89
    move-result-object v0

    .line 90
    iget-object p0, p0, Ljsg;->a:Ljava/lang/Object;

    .line 91
    .line 92
    check-cast p0, Landroid/content/Context;

    .line 93
    .line 94
    const/4 v1, 0x0

    .line 95
    invoke-static {p0, v0, v1}, Lqnd;->b(Landroid/content/Context;Lqnq;I)Lqnd;

    .line 96
    .line 97
    .line 98
    move-result-object v1

    .line 99
    return-object v1

    .line 100
    :pswitch_2
    iget-object p0, p0, Ljsg;->a:Ljava/lang/Object;

    .line 101
    .line 102
    invoke-interface {p0}, Lomh;->g()Ljava/lang/Object;

    .line 103
    .line 104
    .line 105
    move-result-object p0

    .line 106
    move-object v1, p0

    .line 107
    check-cast v1, Ljava/lang/String;

    .line 108
    .line 109
    return-object v1

    .line 110
    :pswitch_3
    iget-object p0, p0, Ljsg;->a:Ljava/lang/Object;

    .line 111
    .line 112
    check-cast p0, Loge;

    .line 113
    .line 114
    invoke-virtual {p0}, Loge;->c()Loew;

    .line 115
    .line 116
    .line 117
    move-result-object p0

    .line 118
    if-eqz p0, :cond_1

    .line 119
    .line 120
    invoke-interface {p0}, Loew;->d()Ljava/lang/String;

    .line 121
    .line 122
    .line 123
    move-result-object v1

    .line 124
    return-object v1

    .line 125
    :pswitch_4
    iget-object p0, p0, Ljsg;->a:Ljava/lang/Object;

    .line 126
    .line 127
    check-cast p0, Loge;

    .line 128
    .line 129
    iget-object p0, p0, Loge;->i:Ljava/util/concurrent/atomic/AtomicReference;

    .line 130
    .line 131
    invoke-virtual {p0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 132
    .line 133
    .line 134
    move-result-object p0

    .line 135
    check-cast p0, Loew;

    .line 136
    .line 137
    if-eqz p0, :cond_1

    .line 138
    .line 139
    invoke-interface {p0}, Loew;->d()Ljava/lang/String;

    .line 140
    .line 141
    .line 142
    move-result-object v1

    .line 143
    return-object v1

    .line 144
    :pswitch_5
    iget-object p0, p0, Ljsg;->a:Ljava/lang/Object;

    .line 145
    .line 146
    check-cast p0, Lnwo;

    .line 147
    .line 148
    iget-object v1, p0, Lnwo;->p:Lnsu;

    .line 149
    .line 150
    return-object v1

    .line 151
    :pswitch_6
    sget-object v0, Lmrb;->a:Lxhg;

    .line 152
    .line 153
    iget-object p0, p0, Ljsg;->a:Ljava/lang/Object;

    .line 154
    .line 155
    check-cast p0, Landroid/content/Context;

    .line 156
    .line 157
    const-string v0, "power"

    .line 158
    .line 159
    invoke-virtual {p0, v0}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    .line 160
    .line 161
    .line 162
    move-result-object p0

    .line 163
    move-object v1, p0

    .line 164
    check-cast v1, Landroid/os/PowerManager;

    .line 165
    .line 166
    return-object v1

    .line 167
    :pswitch_7
    iget-object p0, p0, Ljsg;->a:Ljava/lang/Object;

    .line 168
    .line 169
    check-cast p0, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 170
    .line 171
    invoke-virtual {p0}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 172
    .line 173
    .line 174
    move-result p0

    .line 175
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 176
    .line 177
    .line 178
    move-result-object v1

    .line 179
    goto :goto_1

    .line 180
    :pswitch_8
    sget-object v0, Lltc;->a:Lktq;

    .line 181
    .line 182
    iget-object p0, p0, Ljsg;->a:Ljava/lang/Object;

    .line 183
    .line 184
    new-instance v1, Llto;

    .line 185
    .line 186
    check-cast p0, Landroid/app/Activity;

    .line 187
    .line 188
    invoke-direct {v1, p0}, Llto;-><init>(Landroid/app/Activity;)V

    .line 189
    .line 190
    .line 191
    goto :goto_1

    .line 192
    :pswitch_9
    iget-object p0, p0, Ljsg;->a:Ljava/lang/Object;

    .line 193
    .line 194
    invoke-interface {p0}, Lsmi;->e()Lqhw;

    .line 195
    .line 196
    .line 197
    move-result-object v1

    .line 198
    goto :goto_1

    .line 199
    :pswitch_a
    iget-object p0, p0, Ljsg;->a:Ljava/lang/Object;

    .line 200
    .line 201
    check-cast p0, Lkih;

    .line 202
    .line 203
    invoke-virtual {p0}, Lkih;->i()Lrrp;

    .line 204
    .line 205
    .line 206
    move-result-object v1

    .line 207
    goto :goto_1

    .line 208
    :pswitch_b
    iget-object p0, p0, Ljsg;->a:Ljava/lang/Object;

    .line 209
    .line 210
    check-cast p0, Lkih;

    .line 211
    .line 212
    invoke-virtual {p0}, Lkih;->j()Lrrp;

    .line 213
    .line 214
    .line 215
    move-result-object v1

    .line 216
    goto :goto_1

    .line 217
    :pswitch_c
    iget-object p0, p0, Ljsg;->a:Ljava/lang/Object;

    .line 218
    .line 219
    check-cast p0, Landroid/content/Context;

    .line 220
    .line 221
    const-string v0, "theme_builder"

    .line 222
    .line 223
    invoke-static {p0, v0}, Lniy;->a(Landroid/content/Context;Ljava/lang/String;)Lniv;

    .line 224
    .line 225
    .line 226
    move-result-object p0

    .line 227
    invoke-virtual {p0}, Lniv;->c()V

    .line 228
    .line 229
    .line 230
    invoke-virtual {p0}, Lniv;->b()V

    .line 231
    .line 232
    .line 233
    invoke-virtual {p0}, Lniv;->d()V

    .line 234
    .line 235
    .line 236
    invoke-virtual {p0}, Lniv;->a()Lniy;

    .line 237
    .line 238
    .line 239
    move-result-object v1

    .line 240
    goto :goto_1

    .line 241
    :pswitch_d
    iget-object p0, p0, Ljsg;->a:Ljava/lang/Object;

    .line 242
    .line 243
    check-cast p0, Ljuf;

    .line 244
    .line 245
    iget-object v1, p0, Ljuf;->C:Lnev;

    .line 246
    .line 247
    goto :goto_1

    .line 248
    :pswitch_e
    iget-object p0, p0, Ljsg;->a:Ljava/lang/Object;

    .line 249
    .line 250
    invoke-interface {p0}, Lgzw;->eJ()Z

    .line 251
    .line 252
    .line 253
    move-result p0

    .line 254
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 255
    .line 256
    .line 257
    move-result-object v1

    .line 258
    goto :goto_1

    .line 259
    :pswitch_f
    iget-object p0, p0, Ljsg;->a:Ljava/lang/Object;

    .line 260
    .line 261
    check-cast p0, Ljto;

    .line 262
    .line 263
    iget-object v1, p0, Ljto;->u:Lnev;

    .line 264
    .line 265
    goto :goto_1

    .line 266
    :pswitch_10
    iget-object p0, p0, Ljsg;->a:Ljava/lang/Object;

    .line 267
    .line 268
    invoke-interface {p0}, Lgzw;->eJ()Z

    .line 269
    .line 270
    .line 271
    move-result p0

    .line 272
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 273
    .line 274
    .line 275
    move-result-object v1

    .line 276
    goto :goto_1

    .line 277
    :pswitch_11
    iget-object p0, p0, Ljsg;->a:Ljava/lang/Object;

    .line 278
    .line 279
    invoke-interface {p0}, Lgzw;->eJ()Z

    .line 280
    .line 281
    .line 282
    move-result p0

    .line 283
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 284
    .line 285
    .line 286
    move-result-object v1

    .line 287
    goto :goto_1

    .line 288
    :pswitch_12
    iget-object p0, p0, Ljsg;->a:Ljava/lang/Object;

    .line 289
    .line 290
    check-cast p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/AbstractKeyboard;

    .line 291
    .line 292
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/keyboard/impl/AbstractKeyboard;->eN()Lmrd;

    .line 293
    .line 294
    .line 295
    move-result-object v1

    .line 296
    goto :goto_1

    .line 297
    :pswitch_13
    iget-object p0, p0, Ljsg;->a:Ljava/lang/Object;

    .line 298
    .line 299
    check-cast p0, Ljso;

    .line 300
    .line 301
    iget-object v1, p0, Ljso;->n:Lnev;

    .line 302
    .line 303
    :cond_1
    :goto_1
    return-object v1

    .line 304
    nop

    .line 305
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
        :pswitch_0
    .end packed-switch
.end method
