.class public final synthetic Lnkz;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/view/View$OnClickListener;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;

.field public final synthetic c:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p4, p0, Lnkz;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lnkz;->a:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Lnkz;->b:Ljava/lang/Object;

    .line 9
    .line 10
    iput-object p3, p0, Lnkz;->c:Ljava/lang/Object;

    .line 11
    .line 12
    return-void
.end method

.method public synthetic constructor <init>(Lkhs;Lkhm;Lku;I)V
    .locals 0

    .line 13
    iput p4, p0, Lnkz;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lnkz;->c:Ljava/lang/Object;

    iput-object p2, p0, Lnkz;->a:Ljava/lang/Object;

    iput-object p3, p0, Lnkz;->b:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Lrhx;Landroid/content/Context;Lqgi;I)V
    .locals 0

    .line 14
    iput p4, p0, Lnkz;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lnkz;->c:Ljava/lang/Object;

    iput-object p2, p0, Lnkz;->b:Ljava/lang/Object;

    iput-object p3, p0, Lnkz;->a:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Lvsi;Landroid/widget/LinearLayout;Ljava/lang/String;I)V
    .locals 0

    .line 15
    iput p4, p0, Lnkz;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lnkz;->b:Ljava/lang/Object;

    iput-object p2, p0, Lnkz;->a:Ljava/lang/Object;

    iput-object p3, p0, Lnkz;->c:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final onClick(Landroid/view/View;)V
    .locals 6

    .line 1
    iget v0, p0, Lnkz;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    packed-switch v0, :pswitch_data_0

    .line 5
    .line 6
    .line 7
    new-instance p1, Ladnf;

    .line 8
    .line 9
    invoke-direct {p1}, Ladnf;-><init>()V

    .line 10
    .line 11
    .line 12
    iget-object v0, p0, Lnkz;->b:Ljava/lang/Object;

    .line 13
    .line 14
    check-cast v0, Lvrv;

    .line 15
    .line 16
    iput-object v1, v0, Lvrv;->c:Lvru;

    .line 17
    .line 18
    iget-object v0, p0, Lnkz;->a:Ljava/lang/Object;

    .line 19
    .line 20
    check-cast v0, Lvsi;

    .line 21
    .line 22
    iget-object v1, v0, Lvsi;->d:Landroid/content/Context;

    .line 23
    .line 24
    iget-object v2, v0, Lvsi;->k:Ljava/lang/String;

    .line 25
    .line 26
    iget-object v3, v0, Lvsi;->h:Labge;

    .line 27
    .line 28
    iget-object v4, v0, Lvsi;->f:Labfp;

    .line 29
    .line 30
    invoke-static {v4}, Lvrk;->l(Labfp;)Z

    .line 31
    .line 32
    .line 33
    move-result v4

    .line 34
    invoke-virtual {v0, v1, v2, v3, v4}, Lvsi;->j(Landroid/content/Context;Ljava/lang/String;Labge;Z)V

    .line 35
    .line 36
    .line 37
    iget-object v1, v0, Lvsi;->b:Lvsh;

    .line 38
    .line 39
    invoke-interface {v1}, Lvsh;->dismissAllowingStateLoss()V

    .line 40
    .line 41
    .line 42
    iget-object v0, v0, Lvsi;->d:Landroid/content/Context;

    .line 43
    .line 44
    iget-object p0, p0, Lnkz;->c:Ljava/lang/Object;

    .line 45
    .line 46
    check-cast p0, Ljava/lang/String;

    .line 47
    .line 48
    invoke-static {p1, v0, p0}, Lswj;->m(Ladnf;Landroid/content/Context;Ljava/lang/String;)V

    .line 49
    .line 50
    .line 51
    return-void

    .line 52
    :pswitch_0
    new-instance v0, Ladnf;

    .line 53
    .line 54
    invoke-direct {v0}, Ladnf;-><init>()V

    .line 55
    .line 56
    .line 57
    iget-object v1, p0, Lnkz;->b:Ljava/lang/Object;

    .line 58
    .line 59
    invoke-interface {v1, p1}, Landroid/view/View$OnClickListener;->onClick(Landroid/view/View;)V

    .line 60
    .line 61
    .line 62
    iget-object p1, p0, Lnkz;->a:Ljava/lang/Object;

    .line 63
    .line 64
    check-cast p1, Lvsi;

    .line 65
    .line 66
    iget-object p1, p1, Lvsi;->d:Landroid/content/Context;

    .line 67
    .line 68
    iget-object p0, p0, Lnkz;->c:Ljava/lang/Object;

    .line 69
    .line 70
    check-cast p0, Ljava/lang/String;

    .line 71
    .line 72
    invoke-static {v0, p1, p0}, Lswj;->n(Ladnf;Landroid/content/Context;Ljava/lang/String;)V

    .line 73
    .line 74
    .line 75
    return-void

    .line 76
    :pswitch_1
    new-instance p1, Ladnf;

    .line 77
    .line 78
    invoke-direct {p1}, Ladnf;-><init>()V

    .line 79
    .line 80
    .line 81
    iget-object v0, p0, Lnkz;->a:Ljava/lang/Object;

    .line 82
    .line 83
    check-cast v0, Lvsq;

    .line 84
    .line 85
    iput-object v1, v0, Lvsq;->a:Lvsp;

    .line 86
    .line 87
    iget-object v0, p0, Lnkz;->b:Ljava/lang/Object;

    .line 88
    .line 89
    check-cast v0, Lvsi;

    .line 90
    .line 91
    iget-object v1, v0, Lvsi;->d:Landroid/content/Context;

    .line 92
    .line 93
    iget-object v2, v0, Lvsi;->k:Ljava/lang/String;

    .line 94
    .line 95
    iget-object v3, v0, Lvsi;->h:Labge;

    .line 96
    .line 97
    iget-object v4, v0, Lvsi;->f:Labfp;

    .line 98
    .line 99
    invoke-static {v4}, Lvrk;->l(Labfp;)Z

    .line 100
    .line 101
    .line 102
    move-result v4

    .line 103
    invoke-virtual {v0, v1, v2, v3, v4}, Lvsi;->j(Landroid/content/Context;Ljava/lang/String;Labge;Z)V

    .line 104
    .line 105
    .line 106
    iget-object v1, v0, Lvsi;->b:Lvsh;

    .line 107
    .line 108
    invoke-interface {v1}, Lvsh;->dismissAllowingStateLoss()V

    .line 109
    .line 110
    .line 111
    iget-object v0, v0, Lvsi;->d:Landroid/content/Context;

    .line 112
    .line 113
    iget-object p0, p0, Lnkz;->c:Ljava/lang/Object;

    .line 114
    .line 115
    check-cast p0, Ljava/lang/String;

    .line 116
    .line 117
    invoke-static {p1, v0, p0}, Lswj;->m(Ladnf;Landroid/content/Context;Ljava/lang/String;)V

    .line 118
    .line 119
    .line 120
    return-void

    .line 121
    :pswitch_2
    new-instance p1, Ladnf;

    .line 122
    .line 123
    invoke-direct {p1}, Ladnf;-><init>()V

    .line 124
    .line 125
    .line 126
    iget-object v0, p0, Lnkz;->a:Ljava/lang/Object;

    .line 127
    .line 128
    check-cast v0, Lvta;

    .line 129
    .line 130
    iput-object v1, v0, Lvta;->a:Lvsz;

    .line 131
    .line 132
    iget-object v0, p0, Lnkz;->b:Ljava/lang/Object;

    .line 133
    .line 134
    check-cast v0, Lvsi;

    .line 135
    .line 136
    iget-object v1, v0, Lvsi;->d:Landroid/content/Context;

    .line 137
    .line 138
    iget-object v2, v0, Lvsi;->k:Ljava/lang/String;

    .line 139
    .line 140
    iget-object v3, v0, Lvsi;->h:Labge;

    .line 141
    .line 142
    iget-object v4, v0, Lvsi;->f:Labfp;

    .line 143
    .line 144
    invoke-static {v4}, Lvrk;->l(Labfp;)Z

    .line 145
    .line 146
    .line 147
    move-result v4

    .line 148
    invoke-virtual {v0, v1, v2, v3, v4}, Lvsi;->j(Landroid/content/Context;Ljava/lang/String;Labge;Z)V

    .line 149
    .line 150
    .line 151
    iget-object v1, v0, Lvsi;->b:Lvsh;

    .line 152
    .line 153
    invoke-interface {v1}, Lvsh;->dismissAllowingStateLoss()V

    .line 154
    .line 155
    .line 156
    iget-object v0, v0, Lvsi;->d:Landroid/content/Context;

    .line 157
    .line 158
    iget-object p0, p0, Lnkz;->c:Ljava/lang/Object;

    .line 159
    .line 160
    check-cast p0, Ljava/lang/String;

    .line 161
    .line 162
    invoke-static {p1, v0, p0}, Lswj;->m(Ladnf;Landroid/content/Context;Ljava/lang/String;)V

    .line 163
    .line 164
    .line 165
    return-void

    .line 166
    :pswitch_3
    invoke-static {}, Lpxk;->a()Lpxm;

    .line 167
    .line 168
    .line 169
    move-result-object v0

    .line 170
    const/4 v1, 0x0

    .line 171
    invoke-interface {v0, p1, v1}, Lpxm;->d(Landroid/view/View;I)V

    .line 172
    .line 173
    .line 174
    iget-object p1, p0, Lnkz;->a:Ljava/lang/Object;

    .line 175
    .line 176
    check-cast p1, Lqgi;

    .line 177
    .line 178
    invoke-static {p1}, Lrhx;->e(Lqgi;)Lrbh;

    .line 179
    .line 180
    .line 181
    move-result-object p1

    .line 182
    iget-object v0, p0, Lnkz;->b:Ljava/lang/Object;

    .line 183
    .line 184
    iget-object p0, p0, Lnkz;->c:Ljava/lang/Object;

    .line 185
    .line 186
    check-cast p0, Lrhx;

    .line 187
    .line 188
    check-cast v0, Landroid/content/Context;

    .line 189
    .line 190
    invoke-virtual {p0, v0, p1}, Lrhx;->u(Landroid/content/Context;Lrbh;)V

    .line 191
    .line 192
    .line 193
    goto :goto_0

    .line 194
    :pswitch_4
    iget-object p1, p0, Lnkz;->b:Ljava/lang/Object;

    .line 195
    .line 196
    const-string v0, "flag"

    .line 197
    .line 198
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 199
    .line 200
    .line 201
    iget-object v0, p0, Lnkz;->c:Ljava/lang/Object;

    .line 202
    .line 203
    const-string v1, "priority"

    .line 204
    .line 205
    invoke-static {v0, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 206
    .line 207
    .line 208
    check-cast v0, Lonp;

    .line 209
    .line 210
    invoke-static {v0}, Lomk;->g(Lonp;)Lomu;

    .line 211
    .line 212
    .line 213
    move-result-object v0

    .line 214
    move-object v1, v0

    .line 215
    check-cast v1, Lomv;

    .line 216
    .line 217
    iget-object v2, v1, Lomv;->a:Lomq;

    .line 218
    .line 219
    iget-object v3, v1, Lomv;->b:Lonp;

    .line 220
    .line 221
    invoke-interface {p1}, Lomh;->h()Ljava/lang/String;

    .line 222
    .line 223
    .line 224
    move-result-object p1

    .line 225
    invoke-virtual {v2, v3, p1, v0}, Lomq;->a(Lonp;Ljava/lang/String;Loml;)Lomh;

    .line 226
    .line 227
    .line 228
    invoke-virtual {v1}, Lomv;->a()V

    .line 229
    .line 230
    .line 231
    iget-object p0, p0, Lnkz;->a:Ljava/lang/Object;

    .line 232
    .line 233
    check-cast p0, Lonm;

    .line 234
    .line 235
    iget-object p0, p0, Lonm;->a:Lcom/google/android/libraries/inputmethod/flag/preference/FlagEditorFragment;

    .line 236
    .line 237
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/flag/preference/FlagEditorFragment;->m()V

    .line 238
    .line 239
    .line 240
    goto :goto_0

    .line 241
    :pswitch_5
    iget-object p1, p0, Lnkz;->b:Ljava/lang/Object;

    .line 242
    .line 243
    check-cast p1, Lku;

    .line 244
    .line 245
    invoke-virtual {p1}, Lku;->b()I

    .line 246
    .line 247
    .line 248
    move-result p1

    .line 249
    iget-object v0, p0, Lnkz;->c:Ljava/lang/Object;

    .line 250
    .line 251
    check-cast v0, Lkhs;

    .line 252
    .line 253
    iget-object v1, v0, Lkhs;->j:Lkhk;

    .line 254
    .line 255
    iget-object p0, p0, Lnkz;->a:Ljava/lang/Object;

    .line 256
    .line 257
    invoke-interface {p0, v1, v0, p1}, Lkhm;->f(Lkhk;Lkhs;I)V

    .line 258
    .line 259
    .line 260
    goto :goto_0

    .line 261
    :pswitch_6
    iget-object p1, p0, Lnkz;->b:Ljava/lang/Object;

    .line 262
    .line 263
    sget-object v0, Lqdz;->a:Lqdz;

    .line 264
    .line 265
    check-cast p1, Lmvd;

    .line 266
    .line 267
    invoke-virtual {p1, v0}, Lmvd;->n(Lqdz;)Z

    .line 268
    .line 269
    .line 270
    move-result v2

    .line 271
    if-eqz v2, :cond_0

    .line 272
    .line 273
    iget-object v2, p0, Lnkz;->c:Ljava/lang/Object;

    .line 274
    .line 275
    new-instance v3, Lqey;

    .line 276
    .line 277
    new-instance v4, Lmty;

    .line 278
    .line 279
    sget-object v5, Lmvg;->h:Lmvg;

    .line 280
    .line 281
    invoke-direct {v4, v5, v0, p1}, Lmty;-><init>(Lmvg;Lqdz;Lmvd;)V

    .line 282
    .line 283
    .line 284
    const p1, 0x7fffffff

    .line 285
    .line 286
    .line 287
    const v0, -0x9c42

    .line 288
    .line 289
    .line 290
    invoke-direct {v3, v0, v1, v4, p1}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 291
    .line 292
    .line 293
    invoke-static {v3}, Lojj;->d(Lqey;)Lojj;

    .line 294
    .line 295
    .line 296
    move-result-object p1

    .line 297
    sget-object v0, Lmvo;->b:Ljava/lang/Object;

    .line 298
    .line 299
    iput-object v0, p1, Lojj;->l:Ljava/lang/Object;

    .line 300
    .line 301
    check-cast v2, Loki;

    .line 302
    .line 303
    invoke-virtual {v2, p1}, Loki;->O(Lojj;)V

    .line 304
    .line 305
    .line 306
    :cond_0
    iget-object p0, p0, Lnkz;->a:Ljava/lang/Object;

    .line 307
    .line 308
    check-cast p0, Lnlb;

    .line 309
    .line 310
    iget-object p0, p0, Lnlb;->s:Ljava/lang/Runnable;

    .line 311
    .line 312
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 313
    .line 314
    .line 315
    :goto_0
    return-void

    .line 316
    nop

    .line 317
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method
