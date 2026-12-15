.class public final synthetic Lipx;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/function/Supplier;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Lipx;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lipx;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final get()Ljava/lang/Object;
    .locals 4

    .line 1
    iget v0, p0, Lipx;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    packed-switch v0, :pswitch_data_0

    .line 5
    .line 6
    .line 7
    iget-object p0, p0, Lipx;->a:Ljava/lang/Object;

    .line 8
    .line 9
    check-cast p0, Lsfv;

    .line 10
    .line 11
    invoke-virtual {p0}, Lsfv;->b()Lsgf;

    .line 12
    .line 13
    .line 14
    move-result-object v1

    .line 15
    return-object v1

    .line 16
    :pswitch_0
    iget-object p0, p0, Lipx;->a:Ljava/lang/Object;

    .line 17
    .line 18
    check-cast p0, Lsfv;

    .line 19
    .line 20
    invoke-virtual {p0}, Lsfv;->a()Lsgf;

    .line 21
    .line 22
    .line 23
    move-result-object v1

    .line 24
    return-object v1

    .line 25
    :pswitch_1
    iget-object p0, p0, Lipx;->a:Ljava/lang/Object;

    .line 26
    .line 27
    check-cast p0, Lniv;

    .line 28
    .line 29
    invoke-virtual {p0}, Lniv;->a()Lniy;

    .line 30
    .line 31
    .line 32
    move-result-object v1

    .line 33
    return-object v1

    .line 34
    :pswitch_2
    iget-object p0, p0, Lipx;->a:Ljava/lang/Object;

    .line 35
    .line 36
    check-cast p0, Lqfy;

    .line 37
    .line 38
    iget-object p0, p0, Lqfy;->e:Landroid/content/Context;

    .line 39
    .line 40
    invoke-static {p0}, Lniy;->g(Landroid/content/Context;)V

    .line 41
    .line 42
    .line 43
    sget v0, Lslw;->a:I

    .line 44
    .line 45
    invoke-static {p0}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/content/Context;)Z

    .line 46
    .line 47
    .line 48
    move-result v0

    .line 49
    if-eqz v0, :cond_0

    .line 50
    .line 51
    move-object v0, p0

    .line 52
    goto :goto_0

    .line 53
    :cond_0
    invoke-static {p0}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/content/Context;)Landroid/content/Context;

    .line 54
    .line 55
    .line 56
    move-result-object v0

    .line 57
    :goto_0
    if-nez v0, :cond_1

    .line 58
    .line 59
    move-object v0, p0

    .line 60
    :cond_1
    sget-object v1, Lniy;->a:Lnik;

    .line 61
    .line 62
    new-instance v2, Lkrq;

    .line 63
    .line 64
    const/4 v3, 0x2

    .line 65
    invoke-direct {v2, p0, v3}, Lkrq;-><init>(Ljava/lang/Object;I)V

    .line 66
    .line 67
    .line 68
    invoke-virtual {v1, v2}, Lnik;->a(Lwsj;)Ljava/lang/Object;

    .line 69
    .line 70
    .line 71
    move-result-object p0

    .line 72
    check-cast p0, Lniw;

    .line 73
    .line 74
    new-instance v1, Lniv;

    .line 75
    .line 76
    const-string v2, "kb_def"

    .line 77
    .line 78
    invoke-direct {v1, v0, v2, p0}, Lniv;-><init>(Landroid/content/Context;Ljava/lang/String;Lniw;)V

    .line 79
    .line 80
    .line 81
    invoke-virtual {v1}, Lniv;->c()V

    .line 82
    .line 83
    .line 84
    invoke-virtual {v1}, Lniv;->b()V

    .line 85
    .line 86
    .line 87
    invoke-virtual {v1}, Lniv;->a()Lniy;

    .line 88
    .line 89
    .line 90
    move-result-object v1

    .line 91
    return-object v1

    .line 92
    :pswitch_3
    iget-object p0, p0, Lipx;->a:Ljava/lang/Object;

    .line 93
    .line 94
    check-cast p0, Lped;

    .line 95
    .line 96
    iget-object v1, p0, Lped;->e:Lqge;

    .line 97
    .line 98
    return-object v1

    .line 99
    :pswitch_4
    sget-object v0, Loma;->a:Lj$/time/Duration;

    .line 100
    .line 101
    iget-object p0, p0, Lipx;->a:Ljava/lang/Object;

    .line 102
    .line 103
    new-instance v1, Lobs;

    .line 104
    .line 105
    check-cast p0, Landroid/content/Context;

    .line 106
    .line 107
    invoke-direct {v1, p0}, Lobs;-><init>(Landroid/content/Context;)V

    .line 108
    .line 109
    .line 110
    return-object v1

    .line 111
    :pswitch_5
    iget-object p0, p0, Lipx;->a:Ljava/lang/Object;

    .line 112
    .line 113
    check-cast p0, Lniv;

    .line 114
    .line 115
    invoke-virtual {p0}, Lniv;->a()Lniy;

    .line 116
    .line 117
    .line 118
    move-result-object v1

    .line 119
    return-object v1

    .line 120
    :pswitch_6
    iget-object p0, p0, Lipx;->a:Ljava/lang/Object;

    .line 121
    .line 122
    check-cast p0, Lsqe;

    .line 123
    .line 124
    iget-object p0, p0, Lsqe;->a:Ljava/lang/Object;

    .line 125
    .line 126
    check-cast p0, Lnls;

    .line 127
    .line 128
    iget-object p0, p0, Lnls;->s:Loki;

    .line 129
    .line 130
    if-eqz p0, :cond_2

    .line 131
    .line 132
    invoke-virtual {p0}, Loki;->A()Lpvz;

    .line 133
    .line 134
    .line 135
    move-result-object v1

    .line 136
    return-object v1

    .line 137
    :cond_2
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 138
    .line 139
    const-string v0, "delegate is null"

    .line 140
    .line 141
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 142
    .line 143
    .line 144
    throw p0

    .line 145
    :pswitch_7
    iget-object p0, p0, Lipx;->a:Ljava/lang/Object;

    .line 146
    .line 147
    check-cast p0, Lnls;

    .line 148
    .line 149
    iget-object p0, p0, Lnls;->s:Loki;

    .line 150
    .line 151
    if-eqz p0, :cond_3

    .line 152
    .line 153
    invoke-virtual {p0}, Loki;->E()Lqxf;

    .line 154
    .line 155
    .line 156
    move-result-object v1

    .line 157
    return-object v1

    .line 158
    :pswitch_8
    iget-object p0, p0, Lipx;->a:Ljava/lang/Object;

    .line 159
    .line 160
    check-cast p0, Lojv;

    .line 161
    .line 162
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 163
    .line 164
    .line 165
    move-result-object p0

    .line 166
    invoke-virtual {p0}, Loki;->E()Lqxf;

    .line 167
    .line 168
    .line 169
    move-result-object v1

    .line 170
    goto :goto_1

    .line 171
    :pswitch_9
    iget-object p0, p0, Lipx;->a:Ljava/lang/Object;

    .line 172
    .line 173
    check-cast p0, Lmyf;

    .line 174
    .line 175
    invoke-virtual {p0}, Lmyf;->u()Lmye;

    .line 176
    .line 177
    .line 178
    move-result-object p0

    .line 179
    invoke-interface {p0}, Lmye;->j()Lqxf;

    .line 180
    .line 181
    .line 182
    move-result-object v1

    .line 183
    goto :goto_1

    .line 184
    :pswitch_a
    iget-object p0, p0, Lipx;->a:Ljava/lang/Object;

    .line 185
    .line 186
    check-cast p0, Lmyf;

    .line 187
    .line 188
    invoke-virtual {p0}, Lmyf;->u()Lmye;

    .line 189
    .line 190
    .line 191
    move-result-object p0

    .line 192
    invoke-interface {p0}, Lmye;->f()Lmrd;

    .line 193
    .line 194
    .line 195
    move-result-object v1

    .line 196
    goto :goto_1

    .line 197
    :pswitch_b
    iget-object p0, p0, Lipx;->a:Ljava/lang/Object;

    .line 198
    .line 199
    check-cast p0, Lmsv;

    .line 200
    .line 201
    iget-object p0, p0, Lmsv;->r:Loki;

    .line 202
    .line 203
    invoke-virtual {p0}, Loki;->A()Lpvz;

    .line 204
    .line 205
    .line 206
    move-result-object p0

    .line 207
    sget-object v0, Lqgi;->b:Lqgi;

    .line 208
    .line 209
    invoke-interface {p0, v0}, Lpvz;->a(Lqgi;)Landroid/view/View;

    .line 210
    .line 211
    .line 212
    move-result-object p0

    .line 213
    instance-of v0, p0, Landroid/view/ViewGroup;

    .line 214
    .line 215
    if-eqz v0, :cond_3

    .line 216
    .line 217
    move-object v1, p0

    .line 218
    check-cast v1, Landroid/view/ViewGroup;

    .line 219
    .line 220
    goto :goto_1

    .line 221
    :pswitch_c
    iget-object p0, p0, Lipx;->a:Ljava/lang/Object;

    .line 222
    .line 223
    invoke-interface {p0}, Lsmi;->b()Lmrd;

    .line 224
    .line 225
    .line 226
    move-result-object p0

    .line 227
    invoke-interface {p0}, Lmrd;->v()Z

    .line 228
    .line 229
    .line 230
    move-result p0

    .line 231
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 232
    .line 233
    .line 234
    move-result-object v1

    .line 235
    goto :goto_1

    .line 236
    :pswitch_d
    iget-object p0, p0, Lipx;->a:Ljava/lang/Object;

    .line 237
    .line 238
    check-cast p0, Lkiq;

    .line 239
    .line 240
    iget-object p0, p0, Lkiq;->a:Landroid/content/Context;

    .line 241
    .line 242
    invoke-static {p0}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->getInstance(Landroid/content/Context;)Lcom/google/android/libraries/inputmethod/module/ModuleManager;

    .line 243
    .line 244
    .line 245
    move-result-object p0

    .line 246
    const-class v0, Lsjz;

    .line 247
    .line 248
    invoke-virtual {p0, v0}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->b(Ljava/lang/Class;)Lqkk;

    .line 249
    .line 250
    .line 251
    move-result-object p0

    .line 252
    move-object v1, p0

    .line 253
    check-cast v1, Lsjz;

    .line 254
    .line 255
    goto :goto_1

    .line 256
    :pswitch_e
    iget-object p0, p0, Lipx;->a:Ljava/lang/Object;

    .line 257
    .line 258
    check-cast p0, Landroid/content/Context;

    .line 259
    .line 260
    invoke-static {p0}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->getInstance(Landroid/content/Context;)Lcom/google/android/libraries/inputmethod/module/ModuleManager;

    .line 261
    .line 262
    .line 263
    move-result-object p0

    .line 264
    const-class v0, Lsjz;

    .line 265
    .line 266
    invoke-virtual {p0, v0}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->b(Ljava/lang/Class;)Lqkk;

    .line 267
    .line 268
    .line 269
    move-result-object p0

    .line 270
    move-object v1, p0

    .line 271
    check-cast v1, Lsjz;

    .line 272
    .line 273
    goto :goto_1

    .line 274
    :pswitch_f
    iget-object p0, p0, Lipx;->a:Ljava/lang/Object;

    .line 275
    .line 276
    check-cast p0, Lpki;

    .line 277
    .line 278
    iget-object p0, p0, Lpki;->X:Lpks;

    .line 279
    .line 280
    iget-object v1, p0, Lpks;->e:Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;

    .line 281
    .line 282
    goto :goto_1

    .line 283
    :pswitch_10
    iget-object p0, p0, Lipx;->a:Ljava/lang/Object;

    .line 284
    .line 285
    check-cast p0, Liqo;

    .line 286
    .line 287
    iget-object v1, p0, Liqo;->l:Lipm;

    .line 288
    .line 289
    :cond_3
    :goto_1
    return-object v1

    .line 290
    nop

    .line 291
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
