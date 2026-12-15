.class public final synthetic Ljmi;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/function/BiConsumer;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Lfiu;Lpgo;I)V
    .locals 0

    .line 1
    iput p3, p0, Ljmi;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Ljmi;->b:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Ljmi;->a:Ljava/lang/Object;

    .line 9
    .line 10
    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Landroid/content/Context;I)V
    .locals 0

    .line 11
    iput p3, p0, Ljmi;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Ljmi;->a:Ljava/lang/Object;

    iput-object p2, p0, Ljmi;->b:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final accept(Ljava/lang/Object;Ljava/lang/Object;)V
    .locals 7

    .line 1
    iget v0, p0, Ljmi;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_4

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    const/4 v2, 0x2

    .line 7
    if-eq v0, v1, :cond_1

    .line 8
    .line 9
    if-eq v0, v2, :cond_0

    .line 10
    .line 11
    check-cast p1, Lnxc;

    .line 12
    .line 13
    check-cast p2, Ljava/lang/Integer;

    .line 14
    .line 15
    invoke-virtual {p1}, Lnxc;->d()Lnst;

    .line 16
    .line 17
    .line 18
    move-result-object p1

    .line 19
    iget-object v0, p0, Ljmi;->b:Ljava/lang/Object;

    .line 20
    .line 21
    check-cast v0, Landroid/content/Context;

    .line 22
    .line 23
    invoke-static {p1, v0}, Lnst;->y(Lnst;Landroid/content/Context;)Lnst;

    .line 24
    .line 25
    .line 26
    move-result-object p1

    .line 27
    invoke-virtual {p2}, Ljava/lang/Integer;->intValue()I

    .line 28
    .line 29
    .line 30
    move-result p2

    .line 31
    iget-object p0, p0, Ljmi;->a:Ljava/lang/Object;

    .line 32
    .line 33
    check-cast p0, Lnwi;

    .line 34
    .line 35
    iget-object v0, p0, Lnwi;->r:Lnyp;

    .line 36
    .line 37
    iget-object v1, p0, Lnwi;->o:Lwsj;

    .line 38
    .line 39
    invoke-interface {v1}, Lwsj;->get()Ljava/lang/Object;

    .line 40
    .line 41
    .line 42
    move-result-object v1

    .line 43
    iget-object p0, p0, Lnwi;->d:Lnvw;

    .line 44
    .line 45
    check-cast v1, Lnsu;

    .line 46
    .line 47
    invoke-interface {p0, p1, p2, v1, v0}, Lnvw;->a(Lnst;ILnsu;Lnyp;)V

    .line 48
    .line 49
    .line 50
    return-void

    .line 51
    :cond_0
    check-cast p1, Lnxc;

    .line 52
    .line 53
    check-cast p2, Ljava/lang/Integer;

    .line 54
    .line 55
    iget-object p1, p0, Ljmi;->a:Ljava/lang/Object;

    .line 56
    .line 57
    check-cast p1, Lnwi;

    .line 58
    .line 59
    iget-object p1, p1, Lnwi;->e:Lnvu;

    .line 60
    .line 61
    invoke-virtual {p1}, Lnvu;->c()Ljava/util/function/Consumer;

    .line 62
    .line 63
    .line 64
    move-result-object p1

    .line 65
    iget-object p0, p0, Ljmi;->b:Ljava/lang/Object;

    .line 66
    .line 67
    invoke-static {p1, p0}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Consumer;Ljava/lang/Object;)V

    .line 68
    .line 69
    .line 70
    return-void

    .line 71
    :cond_1
    check-cast p1, Ljava/lang/String;

    .line 72
    .line 73
    check-cast p2, Ljava/lang/String;

    .line 74
    .line 75
    iget-object v0, p0, Ljmi;->b:Ljava/lang/Object;

    .line 76
    .line 77
    const/4 v1, 0x0

    .line 78
    const/16 v3, -0x27d3

    .line 79
    .line 80
    if-eqz p1, :cond_3

    .line 81
    .line 82
    check-cast v0, Lfiu;

    .line 83
    .line 84
    iget-object p0, v0, Lfiu;->q:Lfjp;

    .line 85
    .line 86
    if-eqz p0, :cond_5

    .line 87
    .line 88
    invoke-static {}, Lfjp;->d()Z

    .line 89
    .line 90
    .line 91
    move-result v0

    .line 92
    if-eqz v0, :cond_5

    .line 93
    .line 94
    iget-object v0, p0, Lfjp;->f:Lsei;

    .line 95
    .line 96
    const-string v4, "makeUndoAndFullTranscriptChips"

    .line 97
    .line 98
    const-string v5, "com/google/android/apps/inputmethod/libs/agenticdictation/extension/RamblerUndoStateMachine"

    .line 99
    .line 100
    const-string v6, "RamblerUndoStateMachine.java"

    .line 101
    .line 102
    if-nez v0, :cond_2

    .line 103
    .line 104
    sget-object p0, Lfjp;->a:Lxhg;

    .line 105
    .line 106
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 107
    .line 108
    .line 109
    move-result-object p0

    .line 110
    check-cast p0, Lxhd;

    .line 111
    .line 112
    const/16 p1, 0x6d

    .line 113
    .line 114
    invoke-interface {p0, v5, v4, p1, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 115
    .line 116
    .line 117
    move-result-object p0

    .line 118
    check-cast p0, Lxhd;

    .line 119
    .line 120
    const-string p1, "latestUndoRange is null, cannot prepare chip."

    .line 121
    .line 122
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 123
    .line 124
    .line 125
    return-void

    .line 126
    :cond_2
    iput-object p1, p0, Lfjp;->d:Ljava/lang/String;

    .line 127
    .line 128
    iput-object p2, p0, Lfjp;->e:Ljava/lang/String;

    .line 129
    .line 130
    iput-object v1, p0, Lfjp;->b:Ljava/lang/Integer;

    .line 131
    .line 132
    iput v2, p0, Lfjp;->i:I

    .line 133
    .line 134
    sget-object p2, Lfjp;->a:Lxhg;

    .line 135
    .line 136
    invoke-virtual {p2}, Lxgw;->b()Lxhu;

    .line 137
    .line 138
    .line 139
    move-result-object p2

    .line 140
    check-cast p2, Lxhd;

    .line 141
    .line 142
    const/16 v1, 0x75

    .line 143
    .line 144
    invoke-interface {p2, v5, v4, v1, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 145
    .line 146
    .line 147
    move-result-object p2

    .line 148
    check-cast p2, Lxhd;

    .line 149
    .line 150
    iget-object v1, p0, Lfjp;->f:Lsei;

    .line 151
    .line 152
    iget v0, v0, Lsei;->d:I

    .line 153
    .line 154
    const-string v4, "currentChunkId=%d, latestUndoRange=%s"

    .line 155
    .line 156
    invoke-interface {p2, v4, v0, v1}, Lxhd;->B(Ljava/lang/String;ILjava/lang/Object;)V

    .line 157
    .line 158
    .line 159
    const/16 p2, -0x27fe

    .line 160
    .line 161
    invoke-static {p2, p1}, Lojj;->e(ILjava/lang/Object;)Lojj;

    .line 162
    .line 163
    .line 164
    move-result-object p1

    .line 165
    sget-object p2, Lxwj;->j:Lxwj;

    .line 166
    .line 167
    invoke-static {p2}, Lsey;->a(Lxwj;)Lsey;

    .line 168
    .line 169
    .line 170
    move-result-object p2

    .line 171
    const v1, 0x7f140037

    .line 172
    .line 173
    .line 174
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 175
    .line 176
    .line 177
    move-result-object v1

    .line 178
    iput-object v1, p2, Lsey;->b:Ljava/lang/Integer;

    .line 179
    .line 180
    iget-byte v1, p2, Lsey;->f:B

    .line 181
    .line 182
    or-int/2addr v1, v2

    .line 183
    iput v2, p2, Lsey;->g:I

    .line 184
    .line 185
    iput-object p1, p2, Lsey;->c:Lojj;

    .line 186
    .line 187
    int-to-byte p1, v1

    .line 188
    or-int/lit8 p1, p1, 0x4

    .line 189
    .line 190
    int-to-byte p1, p1

    .line 191
    or-int/lit8 p1, p1, 0x8

    .line 192
    .line 193
    int-to-byte p1, p1

    .line 194
    iput-byte p1, p2, Lsey;->f:B

    .line 195
    .line 196
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 197
    .line 198
    .line 199
    move-result-object p1

    .line 200
    invoke-virtual {p2, p1}, Lsey;->d(Ljava/lang/Integer;)V

    .line 201
    .line 202
    .line 203
    invoke-virtual {p2}, Lsey;->c()V

    .line 204
    .line 205
    .line 206
    invoke-virtual {p2}, Lsey;->b()Lsea;

    .line 207
    .line 208
    .line 209
    move-result-object p1

    .line 210
    iget-object p0, p0, Lfjp;->h:Loki;

    .line 211
    .line 212
    invoke-static {v3, p1}, Lojj;->e(ILjava/lang/Object;)Lojj;

    .line 213
    .line 214
    .line 215
    move-result-object p1

    .line 216
    invoke-virtual {p0, p1}, Loki;->O(Lojj;)V

    .line 217
    .line 218
    .line 219
    goto :goto_0

    .line 220
    :cond_3
    iget-object p0, p0, Ljmi;->a:Ljava/lang/Object;

    .line 221
    .line 222
    check-cast p0, Lpgo;

    .line 223
    .line 224
    invoke-static {p0, p2}, Lfix;->i(Lpgo;Ljava/lang/String;)Ljava/lang/String;

    .line 225
    .line 226
    .line 227
    move-result-object p1

    .line 228
    iget-object p0, p0, Lpgo;->b:Ljava/lang/CharSequence;

    .line 229
    .line 230
    invoke-static {p0, p1}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 231
    .line 232
    .line 233
    move-result p0

    .line 234
    if-nez p0, :cond_5

    .line 235
    .line 236
    check-cast v0, Lojv;

    .line 237
    .line 238
    invoke-virtual {v0}, Lojv;->aj()Loki;

    .line 239
    .line 240
    .line 241
    move-result-object p0

    .line 242
    new-instance p1, Lqey;

    .line 243
    .line 244
    sget-object p2, Lxwj;->j:Lxwj;

    .line 245
    .line 246
    invoke-static {p2}, Lsey;->a(Lxwj;)Lsey;

    .line 247
    .line 248
    .line 249
    move-result-object p2

    .line 250
    invoke-virtual {p2}, Lsey;->c()V

    .line 251
    .line 252
    .line 253
    invoke-virtual {p2}, Lsey;->b()Lsea;

    .line 254
    .line 255
    .line 256
    move-result-object p2

    .line 257
    const v0, 0x7fffffff

    .line 258
    .line 259
    .line 260
    invoke-direct {p1, v3, v1, p2, v0}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 261
    .line 262
    .line 263
    invoke-static {p1}, Lojj;->d(Lqey;)Lojj;

    .line 264
    .line 265
    .line 266
    move-result-object p1

    .line 267
    invoke-virtual {p0, p1}, Loki;->O(Lojj;)V

    .line 268
    .line 269
    .line 270
    goto :goto_0

    .line 271
    :cond_4
    check-cast p1, Lozf;

    .line 272
    .line 273
    check-cast p2, Ljava/lang/Integer;

    .line 274
    .line 275
    iget-object p1, p1, Lozf;->j:Landroid/net/Uri;

    .line 276
    .line 277
    iget-object p2, p0, Ljmi;->b:Ljava/lang/Object;

    .line 278
    .line 279
    check-cast p2, Landroid/content/Context;

    .line 280
    .line 281
    invoke-static {p2, p1}, Lnrp;->ax(Landroid/content/Context;Landroid/net/Uri;)V

    .line 282
    .line 283
    .line 284
    iget-object p0, p0, Ljmi;->a:Ljava/lang/Object;

    .line 285
    .line 286
    sget-object p1, Lnev;->a:Lnev;

    .line 287
    .line 288
    check-cast p0, Ljmo;

    .line 289
    .line 290
    invoke-virtual {p0, p1}, Ljmo;->u(Lnev;)V

    .line 291
    .line 292
    .line 293
    :cond_5
    :goto_0
    return-void
.end method

.method public final synthetic andThen(Ljava/util/function/BiConsumer;)Ljava/util/function/BiConsumer;
    .locals 2

    .line 1
    iget v0, p0, Ljmi;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_2

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    if-eq v0, v1, :cond_1

    .line 7
    .line 8
    const/4 v1, 0x2

    .line 9
    if-eq v0, v1, :cond_0

    .line 10
    .line 11
    invoke-static {p0, p1}, Lj$/util/function/BiConsumer$-CC;->$default$andThen(Ljava/util/function/BiConsumer;Ljava/util/function/BiConsumer;)Ljava/util/function/BiConsumer;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    goto :goto_0

    .line 16
    :cond_0
    invoke-static {p0, p1}, Lj$/util/function/BiConsumer$-CC;->$default$andThen(Ljava/util/function/BiConsumer;Ljava/util/function/BiConsumer;)Ljava/util/function/BiConsumer;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    goto :goto_0

    .line 21
    :cond_1
    invoke-static {p0, p1}, Lj$/util/function/BiConsumer$-CC;->$default$andThen(Ljava/util/function/BiConsumer;Ljava/util/function/BiConsumer;)Ljava/util/function/BiConsumer;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    goto :goto_0

    .line 26
    :cond_2
    invoke-static {p0, p1}, Lj$/util/function/BiConsumer$-CC;->$default$andThen(Ljava/util/function/BiConsumer;Ljava/util/function/BiConsumer;)Ljava/util/function/BiConsumer;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    :goto_0
    return-object p0
.end method
