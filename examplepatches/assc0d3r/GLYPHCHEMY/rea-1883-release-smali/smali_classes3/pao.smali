.class public final synthetic Lpao;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:I

.field public final synthetic b:I

.field public final synthetic c:Ljava/lang/Object;

.field public final synthetic d:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Landroid/view/inputmethod/InputConnection;ILjava/lang/CharSequence;II)V
    .locals 0

    .line 20
    iput p5, p0, Lpao;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lpao;->c:Ljava/lang/Object;

    iput p2, p0, Lpao;->a:I

    iput-object p3, p0, Lpao;->d:Ljava/lang/Object;

    iput p4, p0, Lpao;->b:I

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;IILjava/lang/Object;I)V
    .locals 0

    .line 18
    iput p5, p0, Lpao;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lpao;->c:Ljava/lang/Object;

    iput p2, p0, Lpao;->a:I

    iput p3, p0, Lpao;->b:I

    iput-object p4, p0, Lpao;->d:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;III)V
    .locals 0

    .line 19
    iput p5, p0, Lpao;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lpao;->c:Ljava/lang/Object;

    iput-object p2, p0, Lpao;->d:Ljava/lang/Object;

    iput p3, p0, Lpao;->a:I

    iput p4, p0, Lpao;->b:I

    return-void
.end method

.method public constructor <init>(Lwic;Lwim;III)V
    .locals 0

    .line 1
    iput p5, p0, Lpao;->$cid:I

    .line 2
    .line 3
    iput-object p2, p0, Lpao;->d:Ljava/lang/Object;

    .line 4
    .line 5
    iput p3, p0, Lpao;->b:I

    .line 6
    .line 7
    iput p4, p0, Lpao;->a:I

    .line 8
    .line 9
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    iput-object p1, p0, Lpao;->c:Ljava/lang/Object;

    .line 13
    .line 14
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 15
    .line 16
    .line 17
    return-void
.end method


# virtual methods
.method public final run()V
    .locals 13

    .line 1
    iget v0, p0, Lpao;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_b

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    if-eq v0, v1, :cond_a

    .line 7
    .line 8
    const/4 v2, 0x2

    .line 9
    if-eq v0, v2, :cond_9

    .line 10
    .line 11
    const/4 v3, 0x3

    .line 12
    if-eq v0, v3, :cond_1

    .line 13
    .line 14
    const/4 v1, 0x4

    .line 15
    if-eq v0, v1, :cond_0

    .line 16
    .line 17
    iget-object v0, p0, Lpao;->d:Ljava/lang/Object;

    .line 18
    .line 19
    new-instance v1, Lwim;

    .line 20
    .line 21
    check-cast v0, Lwim;

    .line 22
    .line 23
    iget v2, v0, Lwim;->a:I

    .line 24
    .line 25
    iget-wide v5, v0, Lwim;->d:J

    .line 26
    .line 27
    iget-wide v7, v0, Lwim;->e:J

    .line 28
    .line 29
    iget-object v9, v0, Lwim;->f:Ljava/util/List;

    .line 30
    .line 31
    iget-object v10, v0, Lwim;->g:Ljava/util/List;

    .line 32
    .line 33
    iget-object v11, v0, Lwim;->h:Landroid/app/PendingIntent;

    .line 34
    .line 35
    iget-object v12, v0, Lwim;->i:Ljava/util/List;

    .line 36
    .line 37
    iget v4, p0, Lpao;->a:I

    .line 38
    .line 39
    iget v3, p0, Lpao;->b:I

    .line 40
    .line 41
    invoke-direct/range {v1 .. v12}, Lwim;-><init>(IIIJJLjava/util/List;Ljava/util/List;Landroid/app/PendingIntent;Ljava/util/List;)V

    .line 42
    .line 43
    .line 44
    iget-object p0, p0, Lpao;->c:Ljava/lang/Object;

    .line 45
    .line 46
    check-cast p0, Lwic;

    .line 47
    .line 48
    invoke-virtual {p0, v1}, Lwic;->g(Lwim;)V

    .line 49
    .line 50
    .line 51
    return-void

    .line 52
    :cond_0
    sget v0, Lvrc;->a:I

    .line 53
    .line 54
    new-instance v0, Landroid/graphics/Rect;

    .line 55
    .line 56
    invoke-direct {v0}, Landroid/graphics/Rect;-><init>()V

    .line 57
    .line 58
    .line 59
    iget-object v1, p0, Lpao;->c:Ljava/lang/Object;

    .line 60
    .line 61
    check-cast v1, Landroid/view/View;

    .line 62
    .line 63
    invoke-virtual {v1, v0}, Landroid/view/View;->getHitRect(Landroid/graphics/Rect;)V

    .line 64
    .line 65
    .line 66
    iget v2, v0, Landroid/graphics/Rect;->top:I

    .line 67
    .line 68
    const v3, -0x7f070949

    .line 69
    .line 70
    .line 71
    add-int/2addr v2, v3

    .line 72
    iput v2, v0, Landroid/graphics/Rect;->top:I

    .line 73
    .line 74
    iget v2, v0, Landroid/graphics/Rect;->left:I

    .line 75
    .line 76
    iput v2, v0, Landroid/graphics/Rect;->left:I

    .line 77
    .line 78
    iget v2, v0, Landroid/graphics/Rect;->right:I

    .line 79
    .line 80
    iget v3, p0, Lpao;->a:I

    .line 81
    .line 82
    add-int/2addr v2, v3

    .line 83
    iput v2, v0, Landroid/graphics/Rect;->right:I

    .line 84
    .line 85
    iget v2, v0, Landroid/graphics/Rect;->bottom:I

    .line 86
    .line 87
    iget v3, p0, Lpao;->b:I

    .line 88
    .line 89
    add-int/2addr v2, v3

    .line 90
    iput v2, v0, Landroid/graphics/Rect;->bottom:I

    .line 91
    .line 92
    new-instance v2, Landroid/view/TouchDelegate;

    .line 93
    .line 94
    invoke-direct {v2, v0, v1}, Landroid/view/TouchDelegate;-><init>(Landroid/graphics/Rect;Landroid/view/View;)V

    .line 95
    .line 96
    .line 97
    iget-object p0, p0, Lpao;->d:Ljava/lang/Object;

    .line 98
    .line 99
    check-cast p0, Landroid/view/View;

    .line 100
    .line 101
    invoke-virtual {p0, v2}, Landroid/view/View;->setTouchDelegate(Landroid/view/TouchDelegate;)V

    .line 102
    .line 103
    .line 104
    return-void

    .line 105
    :cond_1
    iget-object v0, p0, Lpao;->c:Ljava/lang/Object;

    .line 106
    .line 107
    check-cast v0, Ltli;

    .line 108
    .line 109
    iget-object v3, v0, Ltli;->k:Ljava/io/OutputStream;

    .line 110
    .line 111
    if-eqz v3, :cond_c

    .line 112
    .line 113
    iget-object v3, p0, Lpao;->d:Ljava/lang/Object;

    .line 114
    .line 115
    new-instance v4, Ljava/util/ArrayList;

    .line 116
    .line 117
    invoke-direct {v4}, Ljava/util/ArrayList;-><init>()V

    .line 118
    .line 119
    .line 120
    invoke-interface {v3}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 121
    .line 122
    .line 123
    move-result-object v3

    .line 124
    :goto_0
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 125
    .line 126
    .line 127
    move-result v5

    .line 128
    if-eqz v5, :cond_4

    .line 129
    .line 130
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 131
    .line 132
    .line 133
    move-result-object v5

    .line 134
    move-object v6, v5

    .line 135
    check-cast v6, Labib;

    .line 136
    .line 137
    iget-object v7, v6, Labib;->c:Ljava/lang/String;

    .line 138
    .line 139
    const-string v8, "getText(...)"

    .line 140
    .line 141
    invoke-static {v7, v8}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 142
    .line 143
    .line 144
    invoke-interface {v7}, Ljava/lang/CharSequence;->length()I

    .line 145
    .line 146
    .line 147
    move-result v7

    .line 148
    if-gtz v7, :cond_2

    .line 149
    .line 150
    iget v6, v6, Labib;->b:I

    .line 151
    .line 152
    and-int/lit8 v6, v6, 0x40

    .line 153
    .line 154
    if-eqz v6, :cond_3

    .line 155
    .line 156
    :cond_2
    invoke-interface {v4, v5}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 157
    .line 158
    .line 159
    :cond_3
    goto :goto_0

    .line 160
    :cond_4
    invoke-interface {v4}, Ljava/util/Collection;->isEmpty()Z

    .line 161
    .line 162
    .line 163
    move-result v3

    .line 164
    if-nez v3, :cond_c

    .line 165
    .line 166
    iget v3, p0, Lpao;->a:I

    .line 167
    .line 168
    add-int/lit8 v3, v3, -0x1

    .line 169
    .line 170
    if-eqz v3, :cond_7

    .line 171
    .line 172
    if-eq v3, v1, :cond_6

    .line 173
    .line 174
    if-eq v3, v2, :cond_5

    .line 175
    .line 176
    iget-object v0, v0, Ltli;->r:Ljava/util/List;

    .line 177
    .line 178
    goto :goto_1

    .line 179
    :cond_5
    iget-object v0, v0, Ltli;->q:Ljava/util/List;

    .line 180
    .line 181
    goto :goto_1

    .line 182
    :cond_6
    iget-object v0, v0, Ltli;->p:Ljava/util/List;

    .line 183
    .line 184
    goto :goto_1

    .line 185
    :cond_7
    iget-object v0, v0, Ltli;->o:Ljava/util/List;

    .line 186
    .line 187
    :goto_1
    new-instance v1, Ljava/util/ArrayList;

    .line 188
    .line 189
    const/16 v2, 0xa

    .line 190
    .line 191
    invoke-static {v4, v2}, Lzws;->aw(Ljava/lang/Iterable;I)I

    .line 192
    .line 193
    .line 194
    move-result v2

    .line 195
    invoke-direct {v1, v2}, Ljava/util/ArrayList;-><init>(I)V

    .line 196
    .line 197
    .line 198
    invoke-interface {v4}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 199
    .line 200
    .line 201
    move-result-object v2

    .line 202
    :goto_2
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 203
    .line 204
    .line 205
    move-result v3

    .line 206
    if-eqz v3, :cond_8

    .line 207
    .line 208
    iget v3, p0, Lpao;->b:I

    .line 209
    .line 210
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 211
    .line 212
    .line 213
    move-result-object v4

    .line 214
    check-cast v4, Labib;

    .line 215
    .line 216
    new-instance v5, Ltlh;

    .line 217
    .line 218
    invoke-direct {v5, v4, v3}, Ltlh;-><init>(Labib;I)V

    .line 219
    .line 220
    .line 221
    invoke-interface {v1, v5}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 222
    .line 223
    .line 224
    goto :goto_2

    .line 225
    :cond_8
    invoke-interface {v0, v1}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    .line 226
    .line 227
    .line 228
    goto :goto_3

    .line 229
    :cond_9
    iget v0, p0, Lpao;->b:I

    .line 230
    .line 231
    iget-object v1, p0, Lpao;->d:Ljava/lang/Object;

    .line 232
    .line 233
    iget-object v2, p0, Lpao;->c:Ljava/lang/Object;

    .line 234
    .line 235
    sget-object v3, Lpfp;->a:Lxhg;

    .line 236
    .line 237
    new-instance v3, Landroid/view/inputmethod/CorrectionInfo;

    .line 238
    .line 239
    iget p0, p0, Lpao;->a:I

    .line 240
    .line 241
    const-string v4, ""

    .line 242
    .line 243
    invoke-direct {v3, p0, v4, v1}, Landroid/view/inputmethod/CorrectionInfo;-><init>(ILjava/lang/CharSequence;Ljava/lang/CharSequence;)V

    .line 244
    .line 245
    .line 246
    invoke-static {v2, v3}, Lpfu;->e(Landroid/view/inputmethod/InputConnection;Landroid/view/inputmethod/CorrectionInfo;)V

    .line 247
    .line 248
    .line 249
    invoke-static {v2, v1, v0}, Lpfu;->f(Landroid/view/inputmethod/InputConnection;Ljava/lang/CharSequence;I)V

    .line 250
    .line 251
    .line 252
    goto :goto_3

    .line 253
    :cond_a
    iget v0, p0, Lpao;->b:I

    .line 254
    .line 255
    iget-object v1, p0, Lpao;->c:Ljava/lang/Object;

    .line 256
    .line 257
    check-cast v1, Lhkn;

    .line 258
    .line 259
    invoke-virtual {v1, v0}, Lhkn;->G(I)I

    .line 260
    .line 261
    .line 262
    move-result v0

    .line 263
    iget v2, p0, Lpao;->a:I

    .line 264
    .line 265
    iget-object p0, p0, Lpao;->d:Ljava/lang/Object;

    .line 266
    .line 267
    check-cast p0, Ljava/lang/String;

    .line 268
    .line 269
    invoke-virtual {v1, p0, v2, v0}, Lhkn;->v(Ljava/lang/String;II)V

    .line 270
    .line 271
    .line 272
    invoke-virtual {v1}, Lhkn;->y()V

    .line 273
    .line 274
    .line 275
    goto :goto_3

    .line 276
    :cond_b
    iget-object v0, p0, Lpao;->d:Ljava/lang/Object;

    .line 277
    .line 278
    iget v1, p0, Lpao;->b:I

    .line 279
    .line 280
    iget v2, p0, Lpao;->a:I

    .line 281
    .line 282
    iget-object p0, p0, Lpao;->c:Ljava/lang/Object;

    .line 283
    .line 284
    check-cast p0, Lpaq;

    .line 285
    .line 286
    iget-object p0, p0, Lpaq;->a:Lpac;

    .line 287
    .line 288
    invoke-interface {p0, v2, v1, v0}, Lpac;->t(IILjava/lang/CharSequence;)V

    .line 289
    .line 290
    .line 291
    :cond_c
    :goto_3
    return-void
.end method
