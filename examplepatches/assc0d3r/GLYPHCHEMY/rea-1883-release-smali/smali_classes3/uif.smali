.class public final synthetic Luif;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyah;


# instance fields
.field public final synthetic a:Luin;

.field public final synthetic b:Lulo;

.field public final synthetic c:Ljava/lang/String;

.field public final synthetic d:Ljava/lang/String;

.field public final synthetic e:I

.field public final synthetic f:Luld;

.field public final synthetic g:I


# direct methods
.method public synthetic constructor <init>(Luin;Lulo;Ljava/lang/String;Ljava/lang/String;ILuld;I)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Luif;->a:Luin;

    .line 5
    .line 6
    iput-object p2, p0, Luif;->b:Lulo;

    .line 7
    .line 8
    iput-object p3, p0, Luif;->c:Ljava/lang/String;

    .line 9
    .line 10
    iput-object p4, p0, Luif;->d:Ljava/lang/String;

    .line 11
    .line 12
    iput p5, p0, Luif;->e:I

    .line 13
    .line 14
    iput-object p6, p0, Luif;->f:Luld;

    .line 15
    .line 16
    iput p7, p0, Luif;->g:I

    .line 17
    .line 18
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Lycb;
    .locals 13

    .line 1
    check-cast p1, Ljava/lang/Void;

    .line 2
    .line 3
    iget-object p1, p0, Luif;->b:Lulo;

    .line 4
    .line 5
    invoke-virtual {p1}, Lulo;->o()Lukd;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    sget v1, Luju;->a:I

    .line 10
    .line 11
    sget-object v1, Lujt;->a:Lxin;

    .line 12
    .line 13
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 14
    .line 15
    .line 16
    move-result-object v1

    .line 17
    check-cast v1, Lxij;

    .line 18
    .line 19
    const/16 v2, 0x25e

    .line 20
    .line 21
    const-string v3, "Superpacks.java"

    .line 22
    .line 23
    const-string v4, "com/google/android/libraries/micore/superpacks/Superpacks"

    .line 24
    .line 25
    const-string v5, "registerManifest"

    .line 26
    .line 27
    invoke-interface {v1, v4, v5, v2, v3}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 28
    .line 29
    .line 30
    move-result-object v1

    .line 31
    check-cast v1, Lxij;

    .line 32
    .line 33
    iget-object v2, p0, Luif;->c:Ljava/lang/String;

    .line 34
    .line 35
    const-string v3, "Successfully got manifest for %s: %s"

    .line 36
    .line 37
    invoke-interface {v1, v3, v2, v0}, Lxij;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 38
    .line 39
    .line 40
    iget-object v0, p0, Luif;->d:Ljava/lang/String;

    .line 41
    .line 42
    iget-object v1, p0, Luif;->a:Luin;

    .line 43
    .line 44
    iget v3, p0, Luif;->e:I

    .line 45
    .line 46
    iget-object v4, p0, Luif;->f:Luld;

    .line 47
    .line 48
    const/4 v5, 0x0

    .line 49
    :try_start_0
    iget-object v6, v1, Luin;->l:Lugt;

    .line 50
    .line 51
    invoke-virtual {v6, v0, v3, v5}, Lugt;->a(Ljava/lang/String;IZ)Luhz;

    .line 52
    .line 53
    .line 54
    move-result-object p1
    :try_end_0
    .catch Luhn; {:try_start_0 .. :try_end_0} :catch_0

    .line 55
    if-eqz p1, :cond_4

    .line 56
    .line 57
    iget-object v3, v1, Luin;->i:Lume;

    .line 58
    .line 59
    invoke-interface {v3, v4}, Lume;->d(Luld;)V

    .line 60
    .line 61
    .line 62
    check-cast v4, Lujd;

    .line 63
    .line 64
    iget-object v3, v4, Lujd;->a:Ljava/lang/String;

    .line 65
    .line 66
    new-instance v6, Ljava/util/HashSet;

    .line 67
    .line 68
    invoke-direct {v6}, Ljava/util/HashSet;-><init>()V

    .line 69
    .line 70
    .line 71
    iget v4, v4, Lujd;->b:I

    .line 72
    .line 73
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 74
    .line 75
    .line 76
    move-result-object v4

    .line 77
    invoke-interface {v6, v4}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 78
    .line 79
    .line 80
    iget-object v4, v1, Luin;->e:Lupa;

    .line 81
    .line 82
    iget-object v4, v4, Lupa;->f:Lumn;

    .line 83
    .line 84
    invoke-interface {v4, v2}, Lumn;->b(Ljava/lang/String;)Ljava/util/List;

    .line 85
    .line 86
    .line 87
    move-result-object v4

    .line 88
    invoke-interface {v4}, Ljava/util/Collection;->isEmpty()Z

    .line 89
    .line 90
    .line 91
    move-result v7

    .line 92
    const/4 v8, 0x1

    .line 93
    if-eqz v7, :cond_0

    .line 94
    .line 95
    const/4 v2, 0x0

    .line 96
    goto :goto_0

    .line 97
    :cond_0
    invoke-interface {v4}, Ljava/util/Collection;->size()I

    .line 98
    .line 99
    .line 100
    move-result v7

    .line 101
    if-le v7, v8, :cond_1

    .line 102
    .line 103
    sget-object v7, Lujt;->a:Lxin;

    .line 104
    .line 105
    invoke-virtual {v7}, Lxgw;->d()Lxhu;

    .line 106
    .line 107
    .line 108
    move-result-object v7

    .line 109
    check-cast v7, Lxij;

    .line 110
    .line 111
    const/16 v9, 0x1d

    .line 112
    .line 113
    const-string v10, "PackUtil.java"

    .line 114
    .line 115
    const-string v11, "com/google/android/libraries/micore/superpacks/packs/PackUtil"

    .line 116
    .line 117
    const-string v12, "getPendingManifest"

    .line 118
    .line 119
    invoke-interface {v7, v11, v12, v9, v10}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 120
    .line 121
    .line 122
    move-result-object v7

    .line 123
    check-cast v7, Lxij;

    .line 124
    .line 125
    invoke-interface {v4}, Ljava/util/Collection;->size()I

    .line 126
    .line 127
    .line 128
    move-result v9

    .line 129
    const-string v10, "There is more than 1 pending pack for manifest %s, count: %d"

    .line 130
    .line 131
    invoke-interface {v7, v10, v2, v9}, Lxij;->G(Ljava/lang/String;Ljava/lang/Object;I)V

    .line 132
    .line 133
    .line 134
    :cond_1
    invoke-interface {v4}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 135
    .line 136
    .line 137
    move-result-object v2

    .line 138
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 139
    .line 140
    .line 141
    move-result-object v2

    .line 142
    check-cast v2, Lumm;

    .line 143
    .line 144
    iget-object v2, v2, Lumm;->a:Lukd;

    .line 145
    .line 146
    check-cast v2, Luix;

    .line 147
    .line 148
    iget-object v2, v2, Luix;->b:Ljava/lang/String;

    .line 149
    .line 150
    invoke-static {v2}, Luju;->c(Ljava/lang/String;)Luld;

    .line 151
    .line 152
    .line 153
    move-result-object v2

    .line 154
    :goto_0
    if-eqz v2, :cond_2

    .line 155
    .line 156
    check-cast v2, Lujd;

    .line 157
    .line 158
    iget v2, v2, Lujd;->b:I

    .line 159
    .line 160
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 161
    .line 162
    .line 163
    move-result-object v2

    .line 164
    invoke-interface {v6, v2}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 165
    .line 166
    .line 167
    :cond_2
    iget-object v2, v1, Luin;->b:Lump;

    .line 168
    .line 169
    invoke-interface {v2, v3}, Lump;->c(Ljava/lang/String;)Ljava/util/List;

    .line 170
    .line 171
    .line 172
    move-result-object v2

    .line 173
    check-cast v2, Lwyx;

    .line 174
    .line 175
    invoke-virtual {v2, v5}, Lwyx;->E(I)Lxfp;

    .line 176
    .line 177
    .line 178
    move-result-object v2

    .line 179
    :goto_1
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 180
    .line 181
    .line 182
    move-result v4

    .line 183
    if-eqz v4, :cond_3

    .line 184
    .line 185
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 186
    .line 187
    .line 188
    move-result-object v4

    .line 189
    check-cast v4, Luke;

    .line 190
    .line 191
    invoke-virtual {v4}, Luke;->a()I

    .line 192
    .line 193
    .line 194
    move-result v4

    .line 195
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 196
    .line 197
    .line 198
    move-result-object v4

    .line 199
    invoke-interface {v6, v4}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 200
    .line 201
    .line 202
    goto :goto_1

    .line 203
    :cond_3
    iget p0, p0, Luif;->g:I

    .line 204
    .line 205
    iget-object v2, v1, Luin;->l:Lugt;

    .line 206
    .line 207
    iget v4, v1, Luin;->j:I

    .line 208
    .line 209
    invoke-virtual {v2, v3, v6, v4}, Lugt;->b(Ljava/lang/String;Ljava/util/Set;I)V

    .line 210
    .line 211
    .line 212
    sget-object v2, Lujr;->a:Lujr;

    .line 213
    .line 214
    invoke-virtual {v2, v0}, Lujr;->b(Ljava/lang/String;)Lujm;

    .line 215
    .line 216
    .line 217
    move-result-object v0

    .line 218
    const/4 v2, 0x2

    .line 219
    invoke-interface {v0, v2}, Lujm;->f(I)V

    .line 220
    .line 221
    .line 222
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 223
    .line 224
    .line 225
    move-result-object p0

    .line 226
    new-array v2, v2, [Ljava/lang/Object;

    .line 227
    .line 228
    aput-object p0, v2, v5

    .line 229
    .line 230
    move-object p0, p1

    .line 231
    check-cast p0, Lugq;

    .line 232
    .line 233
    iget p0, p0, Lugq;->b:I

    .line 234
    .line 235
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 236
    .line 237
    .line 238
    move-result-object p0

    .line 239
    aput-object p0, v2, v8

    .line 240
    .line 241
    const-string p0, "api"

    .line 242
    .line 243
    const-string v3, "register_succeeded"

    .line 244
    .line 245
    invoke-interface {v0, p0, v3, v2}, Lujm;->c(Ljava/lang/String;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 246
    .line 247
    .line 248
    iget-object p0, v1, Luin;->n:Lucg;

    .line 249
    .line 250
    new-instance v0, Lugs;

    .line 251
    .line 252
    const/4 v1, 0x6

    .line 253
    invoke-direct {v0, p1, v1}, Lugs;-><init>(Ljava/lang/Object;I)V

    .line 254
    .line 255
    .line 256
    invoke-virtual {p0, v0}, Lucg;->r(Luen;)V

    .line 257
    .line 258
    .line 259
    new-instance p0, Lybx;

    .line 260
    .line 261
    invoke-direct {p0, p1}, Lybx;-><init>(Ljava/lang/Object;)V

    .line 262
    .line 263
    .line 264
    return-object p0

    .line 265
    :cond_4
    const-string p0, "Manifest registration failed for "

    .line 266
    .line 267
    invoke-virtual {p0, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 268
    .line 269
    .line 270
    move-result-object p0

    .line 271
    new-instance p1, Lujw;

    .line 272
    .line 273
    invoke-direct {p1, p0}, Lujw;-><init>(Ljava/lang/String;)V

    .line 274
    .line 275
    .line 276
    throw p1

    .line 277
    :catch_0
    move-exception p0

    .line 278
    iget-object v0, v1, Luin;->f:Lunb;

    .line 279
    .line 280
    invoke-virtual {p1}, Lulo;->o()Lukd;

    .line 281
    .line 282
    .line 283
    move-result-object p1

    .line 284
    invoke-virtual {v0, p1}, Lunb;->k(Lukd;)Ljava/lang/String;

    .line 285
    .line 286
    .line 287
    move-result-object p1

    .line 288
    iget-object v0, v1, Luin;->o:Lucg;

    .line 289
    .line 290
    new-instance v1, Luil;

    .line 291
    .line 292
    invoke-direct {v1, v4, p1, p0, v5}, Luil;-><init>(Ljava/lang/Object;Ljava/lang/String;Ljava/lang/Object;I)V

    .line 293
    .line 294
    .line 295
    invoke-virtual {v0, v1}, Lucg;->r(Luen;)V

    .line 296
    .line 297
    .line 298
    throw p0
.end method
