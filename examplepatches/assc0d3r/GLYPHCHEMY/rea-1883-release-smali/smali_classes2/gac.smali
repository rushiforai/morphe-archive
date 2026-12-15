.class public final synthetic Lgac;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyah;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:I

.field public final synthetic b:Ljava/lang/Object;

.field public final synthetic c:Ljava/lang/Object;

.field public final synthetic d:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Lgaf;ILjava/util/List;Luhx;I)V
    .locals 0

    .line 1
    iput p5, p0, Lgac;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lgac;->b:Ljava/lang/Object;

    .line 7
    .line 8
    iput p2, p0, Lgac;->a:I

    .line 9
    .line 10
    iput-object p3, p0, Lgac;->d:Ljava/lang/Object;

    .line 11
    .line 12
    iput-object p4, p0, Lgac;->c:Ljava/lang/Object;

    .line 13
    .line 14
    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;II)V
    .locals 0

    .line 15
    iput p5, p0, Lgac;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lgac;->b:Ljava/lang/Object;

    iput-object p2, p0, Lgac;->c:Ljava/lang/Object;

    iput-object p3, p0, Lgac;->d:Ljava/lang/Object;

    iput p4, p0, Lgac;->a:I

    return-void
.end method

.method public synthetic constructor <init>(Losv;Landroid/content/Context;Ljava/lang/String;II)V
    .locals 0

    .line 16
    iput p5, p0, Lgac;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lgac;->c:Ljava/lang/Object;

    iput-object p2, p0, Lgac;->b:Ljava/lang/Object;

    iput-object p3, p0, Lgac;->d:Ljava/lang/Object;

    iput p4, p0, Lgac;->a:I

    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Lycb;
    .locals 10

    .line 1
    iget v0, p0, Lgac;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_6

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    if-eq v0, v1, :cond_5

    .line 7
    .line 8
    const/4 v1, 0x2

    .line 9
    if-eq v0, v1, :cond_4

    .line 10
    .line 11
    const/4 v1, 0x3

    .line 12
    if-eq v0, v1, :cond_3

    .line 13
    .line 14
    const/4 v1, 0x4

    .line 15
    if-eq v0, v1, :cond_1

    .line 16
    .line 17
    const/4 v1, 0x5

    .line 18
    if-eq v0, v1, :cond_0

    .line 19
    .line 20
    move-object v2, p1

    .line 21
    check-cast v2, Ljava/lang/Throwable;

    .line 22
    .line 23
    iget v5, p0, Lgac;->a:I

    .line 24
    .line 25
    iget-object p1, p0, Lgac;->d:Ljava/lang/Object;

    .line 26
    .line 27
    iget-object v0, p0, Lgac;->b:Ljava/lang/Object;

    .line 28
    .line 29
    iget-object p0, p0, Lgac;->c:Ljava/lang/Object;

    .line 30
    .line 31
    check-cast p0, Losv;

    .line 32
    .line 33
    move-object v1, v0

    .line 34
    check-cast v1, Landroid/content/Context;

    .line 35
    .line 36
    const-string v3, "generateResponse"

    .line 37
    .line 38
    move-object v4, p1

    .line 39
    check-cast v4, Ljava/lang/String;

    .line 40
    .line 41
    move-object v0, p0

    .line 42
    invoke-virtual/range {v0 .. v5}, Losv;->i(Landroid/content/Context;Ljava/lang/Throwable;Ljava/lang/String;Ljava/lang/String;I)Lycb;

    .line 43
    .line 44
    .line 45
    move-result-object p0

    .line 46
    return-object p0

    .line 47
    :cond_0
    move-object v2, p1

    .line 48
    check-cast v2, Ljava/lang/Throwable;

    .line 49
    .line 50
    iget v5, p0, Lgac;->a:I

    .line 51
    .line 52
    iget-object p1, p0, Lgac;->d:Ljava/lang/Object;

    .line 53
    .line 54
    iget-object v0, p0, Lgac;->b:Ljava/lang/Object;

    .line 55
    .line 56
    iget-object p0, p0, Lgac;->c:Ljava/lang/Object;

    .line 57
    .line 58
    check-cast p0, Losv;

    .line 59
    .line 60
    move-object v1, v0

    .line 61
    check-cast v1, Landroid/content/Context;

    .line 62
    .line 63
    const-string v3, "generateResponseForTextStylization"

    .line 64
    .line 65
    move-object v4, p1

    .line 66
    check-cast v4, Ljava/lang/String;

    .line 67
    .line 68
    move-object v0, p0

    .line 69
    invoke-virtual/range {v0 .. v5}, Losv;->i(Landroid/content/Context;Ljava/lang/Throwable;Ljava/lang/String;Ljava/lang/String;I)Lycb;

    .line 70
    .line 71
    .line 72
    move-result-object p0

    .line 73
    return-object p0

    .line 74
    :cond_1
    check-cast p1, Lwyx;

    .line 75
    .line 76
    new-instance v0, Lwys;

    .line 77
    .line 78
    invoke-direct {v0, v1}, Lwym;-><init>(I)V

    .line 79
    .line 80
    .line 81
    invoke-interface {p1}, Ljava/util/List;->size()I

    .line 82
    .line 83
    .line 84
    move-result v1

    .line 85
    const/4 v2, 0x0

    .line 86
    :goto_0
    iget-object v3, p0, Lgac;->c:Ljava/lang/Object;

    .line 87
    .line 88
    if-ge v2, v1, :cond_2

    .line 89
    .line 90
    invoke-interface {p1, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 91
    .line 92
    .line 93
    move-result-object v4

    .line 94
    check-cast v4, Ljava/lang/String;

    .line 95
    .line 96
    new-instance v5, Ljava/lang/StringBuilder;

    .line 97
    .line 98
    invoke-direct {v5}, Ljava/lang/StringBuilder;-><init>()V

    .line 99
    .line 100
    .line 101
    check-cast v3, Ljava/lang/String;

    .line 102
    .line 103
    invoke-virtual {v5, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 104
    .line 105
    .line 106
    const/16 v3, 0x5f

    .line 107
    .line 108
    invoke-virtual {v5, v3}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 109
    .line 110
    .line 111
    invoke-virtual {v5, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 112
    .line 113
    .line 114
    invoke-virtual {v5}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 115
    .line 116
    .line 117
    move-result-object v3

    .line 118
    invoke-virtual {v0, v3}, Lwys;->h(Ljava/lang/Object;)V

    .line 119
    .line 120
    .line 121
    add-int/lit8 v2, v2, 0x1

    .line 122
    .line 123
    goto :goto_0

    .line 124
    :cond_2
    iget v9, p0, Lgac;->a:I

    .line 125
    .line 126
    iget-object p1, p0, Lgac;->d:Ljava/lang/Object;

    .line 127
    .line 128
    iget-object p0, p0, Lgac;->b:Ljava/lang/Object;

    .line 129
    .line 130
    invoke-virtual {v0}, Lwys;->g()Lwyx;

    .line 131
    .line 132
    .line 133
    move-result-object v6

    .line 134
    move-object v4, p0

    .line 135
    check-cast v4, Lnsh;

    .line 136
    .line 137
    move-object v5, p1

    .line 138
    check-cast v5, Ljava/lang/String;

    .line 139
    .line 140
    move-object v7, v3

    .line 141
    check-cast v7, Ljava/lang/String;

    .line 142
    .line 143
    const/4 v8, 0x1

    .line 144
    invoke-virtual/range {v4 .. v9}, Lnsh;->d(Ljava/lang/String;Lwyx;Ljava/lang/String;ZI)Lorm;

    .line 145
    .line 146
    .line 147
    move-result-object p0

    .line 148
    return-object p0

    .line 149
    :cond_3
    iget-object v0, p0, Lgac;->b:Ljava/lang/Object;

    .line 150
    .line 151
    check-cast v0, Lgaf;

    .line 152
    .line 153
    iget-object v1, v0, Lgaf;->c:Lfzt;

    .line 154
    .line 155
    check-cast p1, Lfyv;

    .line 156
    .line 157
    invoke-static {}, Luhz;->f()Luhy;

    .line 158
    .line 159
    .line 160
    move-result-object v2

    .line 161
    iget-object v1, v1, Lfzt;->a:Ljava/lang/String;

    .line 162
    .line 163
    invoke-virtual {v2, v1}, Luhy;->e(Ljava/lang/String;)V

    .line 164
    .line 165
    .line 166
    iget v1, p0, Lgac;->a:I

    .line 167
    .line 168
    invoke-virtual {v2, v1}, Luhy;->f(I)V

    .line 169
    .line 170
    .line 171
    iget-object v1, p0, Lgac;->d:Ljava/lang/Object;

    .line 172
    .line 173
    invoke-virtual {v2, v1}, Luhy;->c(Ljava/util/List;)V

    .line 174
    .line 175
    .line 176
    invoke-virtual {v2}, Luhy;->a()Luhz;

    .line 177
    .line 178
    .line 179
    move-result-object v1

    .line 180
    iget-object p0, p0, Lgac;->c:Ljava/lang/Object;

    .line 181
    .line 182
    sget-object v2, Lukc;->a:Lukc;

    .line 183
    .line 184
    invoke-virtual {v0, v1, p0, v2, p1}, Lgaf;->g(Luhz;Luhx;Lukc;Lfyv;)Lycb;

    .line 185
    .line 186
    .line 187
    move-result-object p0

    .line 188
    goto :goto_2

    .line 189
    :cond_4
    check-cast p1, Ljava/lang/Exception;

    .line 190
    .line 191
    sget-object v0, Lgaf;->a:Lxhg;

    .line 192
    .line 193
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 194
    .line 195
    .line 196
    move-result-object v0

    .line 197
    check-cast v0, Lxhd;

    .line 198
    .line 199
    invoke-interface {v0, p1}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 200
    .line 201
    .line 202
    move-result-object p1

    .line 203
    check-cast p1, Lxhd;

    .line 204
    .line 205
    const-string v0, "com/google/android/apps/inputmethod/libs/dataservice/superpacks/mdd/MddSuperpacks"

    .line 206
    .line 207
    const-string v1, "syncInternal"

    .line 208
    .line 209
    const/16 v2, 0x142

    .line 210
    .line 211
    const-string v3, "MddSuperpacks.java"

    .line 212
    .line 213
    invoke-interface {p1, v0, v1, v2, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 214
    .line 215
    .line 216
    move-result-object p1

    .line 217
    check-cast p1, Lxhd;

    .line 218
    .line 219
    iget-object v0, p0, Lgac;->b:Ljava/lang/Object;

    .line 220
    .line 221
    check-cast v0, Lgaf;

    .line 222
    .line 223
    const-string v1, "Sync failed for %s, removing data and retrying"

    .line 224
    .line 225
    iget-object v2, v0, Lgaf;->h:Ljava/lang/String;

    .line 226
    .line 227
    invoke-interface {p1, v1, v2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 228
    .line 229
    .line 230
    iget p1, p0, Lgac;->a:I

    .line 231
    .line 232
    iget-object v1, p0, Lgac;->d:Ljava/lang/Object;

    .line 233
    .line 234
    iget-object p0, p0, Lgac;->c:Ljava/lang/Object;

    .line 235
    .line 236
    check-cast v1, Lukc;

    .line 237
    .line 238
    invoke-virtual {v0, p0, v1, p1}, Lgaf;->k(Luhx;Lukc;I)Lycb;

    .line 239
    .line 240
    .line 241
    move-result-object p0

    .line 242
    goto :goto_2

    .line 243
    :cond_5
    check-cast p1, Ljava/lang/Void;

    .line 244
    .line 245
    iget p1, p0, Lgac;->a:I

    .line 246
    .line 247
    iget-object v0, p0, Lgac;->d:Ljava/lang/Object;

    .line 248
    .line 249
    iget-object v2, p0, Lgac;->c:Ljava/lang/Object;

    .line 250
    .line 251
    iget-object v3, p0, Lgac;->b:Ljava/lang/Object;

    .line 252
    .line 253
    monitor-enter v3

    .line 254
    :try_start_0
    move-object p0, v3

    .line 255
    check-cast p0, Lgaf;

    .line 256
    .line 257
    const/4 v4, 0x0

    .line 258
    iput-object v4, p0, Lgaf;->n:Lybv;

    .line 259
    .line 260
    add-int/2addr p1, v1

    .line 261
    move-object p0, v3

    .line 262
    check-cast p0, Lgaf;

    .line 263
    .line 264
    check-cast v0, Lukc;

    .line 265
    .line 266
    invoke-virtual {p0, v2, v0, p1}, Lgaf;->l(Luhx;Lukc;I)Lycb;

    .line 267
    .line 268
    .line 269
    move-result-object p0

    .line 270
    monitor-exit v3

    .line 271
    goto :goto_2

    .line 272
    :goto_1
    monitor-exit v3
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 273
    throw p0

    .line 274
    :catchall_0
    move-exception v0

    .line 275
    move-object p0, v0

    .line 276
    goto :goto_1

    .line 277
    :cond_6
    check-cast p1, Luiu;

    .line 278
    .line 279
    sget-object v0, Lgaf;->b:Luiu;

    .line 280
    .line 281
    if-eq p1, v0, :cond_7

    .line 282
    .line 283
    invoke-static {p1}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 284
    .line 285
    .line 286
    move-result-object p0

    .line 287
    goto :goto_2

    .line 288
    :cond_7
    iget p1, p0, Lgac;->a:I

    .line 289
    .line 290
    iget-object v0, p0, Lgac;->d:Ljava/lang/Object;

    .line 291
    .line 292
    iget-object v1, p0, Lgac;->c:Ljava/lang/Object;

    .line 293
    .line 294
    iget-object p0, p0, Lgac;->b:Ljava/lang/Object;

    .line 295
    .line 296
    check-cast p0, Lgaf;

    .line 297
    .line 298
    check-cast v0, Lukc;

    .line 299
    .line 300
    invoke-virtual {p0, v1, v0, p1}, Lgaf;->k(Luhx;Lukc;I)Lycb;

    .line 301
    .line 302
    .line 303
    move-result-object p0

    .line 304
    :goto_2
    return-object p0
.end method
