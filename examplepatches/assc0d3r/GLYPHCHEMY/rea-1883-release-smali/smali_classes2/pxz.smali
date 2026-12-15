.class public final Lpxz;
.super Lndy;
.source "PG"


# instance fields
.field public a:Ljava/util/concurrent/Future;

.field public b:Landroid/app/Dialog;

.field public final synthetic c:Lpya;

.field private d:Lpyc;


# direct methods
.method public constructor <init>(Lpya;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lpxz;->c:Lpya;

    .line 5
    .line 6
    const-string p1, "LanguagePicker"

    .line 7
    .line 8
    invoke-direct {p0, p1}, Lndy;-><init>(Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    return-void
.end method


# virtual methods
.method protected final a(Lndr;)V
    .locals 17

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    invoke-interface {v1}, Lndr;->p()Landroid/content/Context;

    .line 6
    .line 7
    .line 8
    move-result-object v2

    .line 9
    const/4 v3, 0x1

    .line 10
    invoke-interface {v1, v3}, Lndr;->s(Z)V

    .line 11
    .line 12
    .line 13
    invoke-interface {v1, v3}, Lndr;->n(Z)V

    .line 14
    .line 15
    .line 16
    invoke-interface {v1, v3}, Lndr;->m(Z)V

    .line 17
    .line 18
    .line 19
    invoke-interface {v1}, Lndr;->h()V

    .line 20
    .line 21
    .line 22
    invoke-interface {v1}, Lndr;->k()V

    .line 23
    .line 24
    .line 25
    invoke-static {}, Lpyi;->b()Z

    .line 26
    .line 27
    .line 28
    move-result v4

    .line 29
    if-eqz v4, :cond_0

    .line 30
    .line 31
    const v5, 0x7f0e0574

    .line 32
    .line 33
    .line 34
    goto :goto_0

    .line 35
    :cond_0
    const v5, 0x7f0e0573

    .line 36
    .line 37
    .line 38
    :goto_0
    iget-object v6, v0, Lpxz;->c:Lpya;

    .line 39
    .line 40
    new-instance v7, Lpyc;

    .line 41
    .line 42
    new-instance v8, Loej;

    .line 43
    .line 44
    const/16 v9, 0xa

    .line 45
    .line 46
    invoke-direct {v8, v9}, Loej;-><init>(I)V

    .line 47
    .line 48
    .line 49
    new-instance v10, Loej;

    .line 50
    .line 51
    const/16 v11, 0xb

    .line 52
    .line 53
    invoke-direct {v10, v11}, Loej;-><init>(I)V

    .line 54
    .line 55
    .line 56
    new-instance v11, Ljava/util/ArrayList;

    .line 57
    .line 58
    invoke-direct {v11}, Ljava/util/ArrayList;-><init>()V

    .line 59
    .line 60
    .line 61
    iget-object v6, v6, Lpya;->f:Lskr;

    .line 62
    .line 63
    iget-object v12, v6, Lskr;->b:Landroid/content/Context;

    .line 64
    .line 65
    invoke-virtual {v12}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    .line 66
    .line 67
    .line 68
    move-result-object v12

    .line 69
    invoke-virtual {v6}, Lskr;->h()Ljava/util/List;

    .line 70
    .line 71
    .line 72
    move-result-object v13

    .line 73
    invoke-interface {v13}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 74
    .line 75
    .line 76
    move-result-object v13

    .line 77
    :goto_1
    invoke-interface {v13}, Ljava/util/Iterator;->hasNext()Z

    .line 78
    .line 79
    .line 80
    move-result v14

    .line 81
    const/4 v15, 0x0

    .line 82
    if-eqz v14, :cond_4

    .line 83
    .line 84
    invoke-interface {v13}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 85
    .line 86
    .line 87
    move-result-object v14

    .line 88
    check-cast v14, Landroid/view/inputmethod/InputMethodInfo;

    .line 89
    .line 90
    invoke-virtual {v14}, Landroid/view/inputmethod/InputMethodInfo;->getPackageName()Ljava/lang/String;

    .line 91
    .line 92
    .line 93
    move-result-object v3

    .line 94
    if-eqz v3, :cond_3

    .line 95
    .line 96
    invoke-virtual {v3, v12}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 97
    .line 98
    .line 99
    move-result v3

    .line 100
    if-nez v3, :cond_3

    .line 101
    .line 102
    invoke-interface {v8, v14}, Lwrm;->a(Ljava/lang/Object;)Z

    .line 103
    .line 104
    .line 105
    move-result v3

    .line 106
    if-eqz v3, :cond_3

    .line 107
    .line 108
    invoke-virtual {v6, v14}, Lskr;->r(Landroid/view/inputmethod/InputMethodInfo;)Ljava/util/List;

    .line 109
    .line 110
    .line 111
    move-result-object v3

    .line 112
    invoke-interface {v3}, Ljava/util/List;->isEmpty()Z

    .line 113
    .line 114
    .line 115
    move-result v16

    .line 116
    if-eqz v16, :cond_1

    .line 117
    .line 118
    new-instance v3, Lskq;

    .line 119
    .line 120
    invoke-direct {v3, v14, v15}, Lskq;-><init>(Landroid/view/inputmethod/InputMethodInfo;Landroid/view/inputmethod/InputMethodSubtype;)V

    .line 121
    .line 122
    .line 123
    invoke-interface {v11, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 124
    .line 125
    .line 126
    goto :goto_3

    .line 127
    :cond_1
    invoke-interface {v3}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 128
    .line 129
    .line 130
    move-result-object v3

    .line 131
    :goto_2
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 132
    .line 133
    .line 134
    move-result v15

    .line 135
    if-eqz v15, :cond_3

    .line 136
    .line 137
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 138
    .line 139
    .line 140
    move-result-object v15

    .line 141
    check-cast v15, Landroid/view/inputmethod/InputMethodSubtype;

    .line 142
    .line 143
    invoke-interface {v10, v15}, Lwrm;->a(Ljava/lang/Object;)Z

    .line 144
    .line 145
    .line 146
    move-result v16

    .line 147
    if-eqz v16, :cond_2

    .line 148
    .line 149
    new-instance v9, Lskq;

    .line 150
    .line 151
    invoke-direct {v9, v14, v15}, Lskq;-><init>(Landroid/view/inputmethod/InputMethodInfo;Landroid/view/inputmethod/InputMethodSubtype;)V

    .line 152
    .line 153
    .line 154
    invoke-interface {v11, v9}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 155
    .line 156
    .line 157
    :cond_2
    goto :goto_2

    .line 158
    :cond_3
    :goto_3
    goto :goto_1

    .line 159
    :cond_4
    invoke-direct {v7, v2, v5, v11}, Lpyc;-><init>(Landroid/content/Context;ILjava/util/List;)V

    .line 160
    .line 161
    .line 162
    iput-object v7, v0, Lpxz;->d:Lpyc;

    .line 163
    .line 164
    iget-object v3, v7, Lpyc;->b:Lqpl;

    .line 165
    .line 166
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 167
    .line 168
    .line 169
    move-result-object v5

    .line 170
    const-class v6, Lphf;

    .line 171
    .line 172
    sget-object v8, Lyav;->a:Lyav;

    .line 173
    .line 174
    invoke-virtual {v5, v3, v6, v8}, Lqpm;->a(Lqpl;Ljava/lang/Class;Ljava/util/concurrent/Executor;)Lqph;

    .line 175
    .line 176
    .line 177
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 178
    .line 179
    .line 180
    move-result-object v5

    .line 181
    const-class v6, Lphn;

    .line 182
    .line 183
    invoke-virtual {v5, v3, v6, v8}, Lqpm;->a(Lqpl;Ljava/lang/Class;Ljava/util/concurrent/Executor;)Lqph;

    .line 184
    .line 185
    .line 186
    invoke-virtual {v7}, Lpyc;->a()V

    .line 187
    .line 188
    .line 189
    new-instance v3, Lhwg;

    .line 190
    .line 191
    const/16 v5, 0x9

    .line 192
    .line 193
    invoke-direct {v3, v0, v7, v5}, Lhwg;-><init>(Lndy;Ljava/lang/Object;I)V

    .line 194
    .line 195
    .line 196
    invoke-interface {v1, v7, v3}, Lndr;->q(Landroid/widget/ListAdapter;Landroid/content/DialogInterface$OnClickListener;)V

    .line 197
    .line 198
    .line 199
    invoke-static {}, Lskh;->a()Z

    .line 200
    .line 201
    .line 202
    move-result v5

    .line 203
    const/4 v6, 0x0

    .line 204
    if-eqz v5, :cond_5

    .line 205
    .line 206
    invoke-static {}, Lrjb;->d()Z

    .line 207
    .line 208
    .line 209
    move-result v5

    .line 210
    if-eqz v5, :cond_5

    .line 211
    .line 212
    invoke-static {}, Lrjp;->a()Z

    .line 213
    .line 214
    .line 215
    move-result v5

    .line 216
    if-eqz v5, :cond_5

    .line 217
    .line 218
    sget-object v5, Lrfw;->a:Lomh;

    .line 219
    .line 220
    invoke-interface {v5}, Lomh;->g()Ljava/lang/Object;

    .line 221
    .line 222
    .line 223
    move-result-object v5

    .line 224
    check-cast v5, Ljava/lang/Boolean;

    .line 225
    .line 226
    invoke-virtual {v5}, Ljava/lang/Boolean;->booleanValue()Z

    .line 227
    .line 228
    .line 229
    move-result v5

    .line 230
    if-eqz v5, :cond_5

    .line 231
    .line 232
    const/4 v6, 0x1

    .line 233
    :cond_5
    if-eqz v4, :cond_7

    .line 234
    .line 235
    invoke-static {v2}, Landroid/view/LayoutInflater;->from(Landroid/content/Context;)Landroid/view/LayoutInflater;

    .line 236
    .line 237
    .line 238
    move-result-object v2

    .line 239
    const v4, 0x7f0e0576

    .line 240
    .line 241
    .line 242
    invoke-virtual {v2, v4, v15}, Landroid/view/LayoutInflater;->inflate(ILandroid/view/ViewGroup;)Landroid/view/View;

    .line 243
    .line 244
    .line 245
    move-result-object v2

    .line 246
    new-instance v4, Logt;

    .line 247
    .line 248
    const/16 v5, 0x12

    .line 249
    .line 250
    invoke-direct {v4, v0, v3, v5}, Logt;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 251
    .line 252
    .line 253
    const v0, 0x7f0b0601

    .line 254
    .line 255
    .line 256
    invoke-virtual {v2, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 257
    .line 258
    .line 259
    move-result-object v0

    .line 260
    if-eqz v6, :cond_6

    .line 261
    .line 262
    new-instance v3, Lpmp;

    .line 263
    .line 264
    const/16 v5, 0xa

    .line 265
    .line 266
    invoke-direct {v3, v4, v5}, Lpmp;-><init>(Ljava/lang/Object;I)V

    .line 267
    .line 268
    .line 269
    invoke-virtual {v0, v3}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 270
    .line 271
    .line 272
    goto :goto_4

    .line 273
    :cond_6
    const/4 v3, 0x4

    .line 274
    invoke-virtual {v0, v3}, Landroid/view/View;->setVisibility(I)V

    .line 275
    .line 276
    .line 277
    :goto_4
    invoke-interface {v1, v2}, Lndr;->r(Landroid/view/View;)V

    .line 278
    .line 279
    .line 280
    goto :goto_5

    .line 281
    :cond_7
    invoke-static {v2}, Landroid/view/LayoutInflater;->from(Landroid/content/Context;)Landroid/view/LayoutInflater;

    .line 282
    .line 283
    .line 284
    move-result-object v0

    .line 285
    const v2, 0x7f0e0575

    .line 286
    .line 287
    .line 288
    invoke-virtual {v0, v2, v15}, Landroid/view/LayoutInflater;->inflate(ILandroid/view/ViewGroup;)Landroid/view/View;

    .line 289
    .line 290
    .line 291
    move-result-object v0

    .line 292
    invoke-interface {v1, v0}, Lndr;->r(Landroid/view/View;)V

    .line 293
    .line 294
    .line 295
    if-eqz v6, :cond_8

    .line 296
    .line 297
    invoke-interface {v1, v3}, Lndr;->i(Landroid/content/DialogInterface$OnClickListener;)V

    .line 298
    .line 299
    .line 300
    :cond_8
    :goto_5
    return-void
.end method

.method protected final c(Landroid/app/Dialog;)V
    .locals 2

    .line 1
    const/4 p1, 0x0

    .line 2
    iput-object p1, p0, Lpxz;->b:Landroid/app/Dialog;

    .line 3
    .line 4
    iget-object v0, p0, Lpxz;->a:Ljava/util/concurrent/Future;

    .line 5
    .line 6
    if-eqz v0, :cond_0

    .line 7
    .line 8
    const/4 v1, 0x0

    .line 9
    invoke-interface {v0, v1}, Ljava/util/concurrent/Future;->cancel(Z)Z

    .line 10
    .line 11
    .line 12
    iput-object p1, p0, Lpxz;->a:Ljava/util/concurrent/Future;

    .line 13
    .line 14
    :cond_0
    iget-object p1, p0, Lpxz;->d:Lpyc;

    .line 15
    .line 16
    if-eqz p1, :cond_1

    .line 17
    .line 18
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    iget-object p1, p1, Lpyc;->b:Lqpl;

    .line 23
    .line 24
    const-class v1, Lphf;

    .line 25
    .line 26
    invoke-virtual {v0, p1, v1}, Lqpm;->g(Lqpl;Ljava/lang/Class;)V

    .line 27
    .line 28
    .line 29
    const-class v0, Lphn;

    .line 30
    .line 31
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 32
    .line 33
    .line 34
    move-result-object v1

    .line 35
    invoke-virtual {v1, p1, v0}, Lqpm;->g(Lqpl;Ljava/lang/Class;)V

    .line 36
    .line 37
    .line 38
    :cond_1
    iget-object p0, p0, Lpxz;->c:Lpya;

    .line 39
    .line 40
    iget-object p0, p0, Lpya;->h:Lndy;

    .line 41
    .line 42
    invoke-virtual {p0}, Lndy;->h()V

    .line 43
    .line 44
    .line 45
    return-void
.end method

.method protected final f(Landroid/app/Dialog;)V
    .locals 1

    .line 1
    iput-object p1, p0, Lpxz;->b:Landroid/app/Dialog;

    .line 2
    .line 3
    invoke-static {}, Lpyi;->b()Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    if-eqz p0, :cond_0

    .line 8
    .line 9
    invoke-static {p1}, Lppj;->v(Landroid/app/Dialog;)Landroid/widget/ListView;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    if-eqz p0, :cond_0

    .line 14
    .line 15
    new-instance p1, Lgqj;

    .line 16
    .line 17
    const/4 v0, 0x4

    .line 18
    invoke-direct {p1, p0, v0}, Lgqj;-><init>(Ljava/lang/Object;I)V

    .line 19
    .line 20
    .line 21
    invoke-virtual {p0, p1}, Landroid/widget/AdapterView;->setOnFocusChangeListener(Landroid/view/View$OnFocusChangeListener;)V

    .line 22
    .line 23
    .line 24
    new-instance p1, Lpyf;

    .line 25
    .line 26
    invoke-direct {p1}, Ljava/lang/Object;-><init>()V

    .line 27
    .line 28
    .line 29
    invoke-virtual {p0, p1}, Landroid/widget/AdapterView;->setOnKeyListener(Landroid/view/View$OnKeyListener;)V

    .line 30
    .line 31
    .line 32
    :cond_0
    return-void
.end method
