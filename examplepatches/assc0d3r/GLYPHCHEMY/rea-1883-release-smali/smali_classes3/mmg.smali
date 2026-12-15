.class public abstract Lmmg;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lmmh;


# static fields
.field private static final a:Laawg;


# instance fields
.field public final c:Lwin;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "hades-persephone"

    .line 2
    .line 3
    invoke-static {v0}, Laawg;->u(Ljava/lang/String;)Laawg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lmmg;->a:Laawg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>()V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    invoke-static {}, Lyil;->a()V

    .line 5
    .line 6
    .line 7
    sget-object v0, Lykp;->a:Lykp;

    .line 8
    .line 9
    invoke-virtual {v0}, Lykp;->c()Lyds;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    new-instance v1, Lwin;

    .line 14
    .line 15
    invoke-direct {v1, v0}, Lwin;-><init>(Ljava/lang/Object;)V

    .line 16
    .line 17
    .line 18
    iput-object v1, p0, Lmmg;->c:Lwin;

    .line 19
    .line 20
    return-void
.end method


# virtual methods
.method protected abstract a()Lydo;
.end method

.method public final c()Lydo;
    .locals 10

    .line 1
    invoke-virtual {p0}, Lmmg;->a()Lydo;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    new-instance v0, Ljava/util/ArrayList;

    .line 6
    .line 7
    iget-object v1, p0, Lydo;->a:Ljava/util/List;

    .line 8
    .line 9
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 10
    .line 11
    .line 12
    move-result v2

    .line 13
    invoke-direct {v0, v2}, Ljava/util/ArrayList;-><init>(I)V

    .line 14
    .line 15
    .line 16
    invoke-interface {v1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 17
    .line 18
    .line 19
    move-result-object v1

    .line 20
    :goto_0
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 21
    .line 22
    .line 23
    move-result v2

    .line 24
    if-eqz v2, :cond_5

    .line 25
    .line 26
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 27
    .line 28
    .line 29
    move-result-object v2

    .line 30
    check-cast v2, Lydn;

    .line 31
    .line 32
    invoke-virtual {v2}, Lydn;->a()Lydf;

    .line 33
    .line 34
    .line 35
    move-result-object v3

    .line 36
    instance-of v3, v3, Lydt;

    .line 37
    .line 38
    if-eqz v3, :cond_0

    .line 39
    .line 40
    invoke-virtual {v2}, Lydn;->a()Lydf;

    .line 41
    .line 42
    .line 43
    move-result-object v3

    .line 44
    check-cast v3, Lydt;

    .line 45
    .line 46
    invoke-interface {v3}, Lydt;->c()Lydf;

    .line 47
    .line 48
    .line 49
    move-result-object v3

    .line 50
    move-object v4, v3

    .line 51
    goto/16 :goto_1

    .line 52
    .line 53
    :cond_0
    invoke-virtual {v2}, Lydn;->a()Lydf;

    .line 54
    .line 55
    .line 56
    move-result-object v3

    .line 57
    instance-of v3, v3, Lyki;

    .line 58
    .line 59
    if-eqz v3, :cond_4

    .line 60
    .line 61
    invoke-virtual {v2}, Lydn;->a()Lydf;

    .line 62
    .line 63
    .line 64
    move-result-object v3

    .line 65
    check-cast v3, Lyki;

    .line 66
    .line 67
    iget-object v3, v3, Lyki;->a:Laalr;

    .line 68
    .line 69
    sget-object v4, Lykc;->a:Lykc;

    .line 70
    .line 71
    iget-object v5, v3, Laalr;->c:Ljava/lang/Object;

    .line 72
    .line 73
    check-cast v5, Ljava/lang/String;

    .line 74
    .line 75
    invoke-virtual {v4, v5}, Lykc;->b(Ljava/lang/String;)Lydg;

    .line 76
    .line 77
    .line 78
    move-result-object v4

    .line 79
    instance-of v6, v4, Lykf;

    .line 80
    .line 81
    if-eqz v6, :cond_3

    .line 82
    .line 83
    check-cast v4, Lykf;

    .line 84
    .line 85
    iget-object v5, v3, Laalr;->e:Ljava/lang/Object;

    .line 86
    .line 87
    iget-object v6, v4, Lykf;->a:Ljava/lang/String;

    .line 88
    .line 89
    iget v4, v4, Lykf;->c:I

    .line 90
    .line 91
    invoke-static {v4}, Ltre;->p(I)Lydu;

    .line 92
    .line 93
    .line 94
    move-result-object v4

    .line 95
    const/4 v7, 0x5

    .line 96
    invoke-static {v7}, Ltre;->q(I)Lydv;

    .line 97
    .line 98
    .line 99
    move-result-object v7

    .line 100
    check-cast v5, Laawg;

    .line 101
    .line 102
    const/4 v8, 0x0

    .line 103
    invoke-static {v6, v5, v4, v7, v8}, Laalr;->k(Ljava/lang/String;Laawg;Lydu;Lydv;Ljava/lang/Integer;)Laalr;

    .line 104
    .line 105
    .line 106
    move-result-object v4

    .line 107
    sget-object v5, Lykr;->a:Lykr;

    .line 108
    .line 109
    sget-object v6, Lyeb;->a:Lyeb;

    .line 110
    .line 111
    invoke-virtual {v5, v4, v6}, Lykr;->g(Laalr;Lyeb;)Lydf;

    .line 112
    .line 113
    .line 114
    move-result-object v4

    .line 115
    instance-of v7, v4, Lydt;

    .line 116
    .line 117
    if-eqz v7, :cond_2

    .line 118
    .line 119
    check-cast v4, Lydt;

    .line 120
    .line 121
    invoke-interface {v4}, Lydt;->c()Lydf;

    .line 122
    .line 123
    .line 124
    move-result-object v4

    .line 125
    invoke-virtual {v5, v4, v6}, Lykr;->h(Lydf;Lyeb;)Laalr;

    .line 126
    .line 127
    .line 128
    move-result-object v4

    .line 129
    sget-object v5, Lyoi;->a:Lyoi;

    .line 130
    .line 131
    invoke-virtual {v5}, Laaxe;->n()Laawz;

    .line 132
    .line 133
    .line 134
    move-result-object v5

    .line 135
    iget-object v6, v4, Laalr;->c:Ljava/lang/Object;

    .line 136
    .line 137
    invoke-virtual {v5}, Laawz;->O()V

    .line 138
    .line 139
    .line 140
    iget-object v7, v5, Laawz;->b:Laaxe;

    .line 141
    .line 142
    check-cast v7, Lyoi;

    .line 143
    .line 144
    invoke-static {v6}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 145
    .line 146
    .line 147
    check-cast v6, Ljava/lang/String;

    .line 148
    .line 149
    iput-object v6, v7, Lyoi;->b:Ljava/lang/String;

    .line 150
    .line 151
    iget-object v6, v4, Laalr;->e:Ljava/lang/Object;

    .line 152
    .line 153
    invoke-virtual {v5}, Laawz;->O()V

    .line 154
    .line 155
    .line 156
    iget-object v7, v5, Laawz;->b:Laaxe;

    .line 157
    .line 158
    check-cast v7, Lyoi;

    .line 159
    .line 160
    invoke-static {v6}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 161
    .line 162
    .line 163
    check-cast v6, Laawg;

    .line 164
    .line 165
    iput-object v6, v7, Lyoi;->c:Laawg;

    .line 166
    .line 167
    iget-object v4, v4, Laalr;->d:Ljava/lang/Object;

    .line 168
    .line 169
    check-cast v4, Lydu;

    .line 170
    .line 171
    invoke-static {v4}, Ltre;->r(Lydu;)I

    .line 172
    .line 173
    .line 174
    move-result v4

    .line 175
    invoke-virtual {v5}, Laawz;->O()V

    .line 176
    .line 177
    .line 178
    iget-object v6, v5, Laawz;->b:Laaxe;

    .line 179
    .line 180
    check-cast v6, Lyoi;

    .line 181
    .line 182
    invoke-static {v4}, La;->aq(I)I

    .line 183
    .line 184
    .line 185
    move-result v4

    .line 186
    iput v4, v6, Lyoi;->d:I

    .line 187
    .line 188
    invoke-virtual {v5}, Laawz;->J()Laaxe;

    .line 189
    .line 190
    .line 191
    move-result-object v4

    .line 192
    check-cast v4, Lyoi;

    .line 193
    .line 194
    iget-object v5, v4, Lyoi;->b:Ljava/lang/String;

    .line 195
    .line 196
    iget-object v6, v4, Lyoi;->c:Laawg;

    .line 197
    .line 198
    iget v4, v4, Lyoi;->d:I

    .line 199
    .line 200
    invoke-static {v4}, La;->aD(I)I

    .line 201
    .line 202
    .line 203
    move-result v4

    .line 204
    if-nez v4, :cond_1

    .line 205
    .line 206
    const/4 v4, 0x1

    .line 207
    :cond_1
    iget-object v7, v3, Laalr;->a:Ljava/lang/Object;

    .line 208
    .line 209
    iget-object v3, v3, Laalr;->b:Ljava/lang/Object;

    .line 210
    .line 211
    invoke-static {v4}, Ltre;->p(I)Lydu;

    .line 212
    .line 213
    .line 214
    move-result-object v4

    .line 215
    check-cast v3, Ljava/lang/Integer;

    .line 216
    .line 217
    check-cast v7, Lydv;

    .line 218
    .line 219
    invoke-static {v5, v6, v4, v7, v3}, Laalr;->k(Ljava/lang/String;Laawg;Lydu;Lydv;Ljava/lang/Integer;)Laalr;

    .line 220
    .line 221
    .line 222
    move-result-object v3

    .line 223
    new-instance v4, Lyki;

    .line 224
    .line 225
    invoke-direct {v4, v3, v8}, Lyki;-><init>(Laalr;Lyeb;)V

    .line 226
    .line 227
    .line 228
    :goto_1
    new-instance v3, Lydn;

    .line 229
    .line 230
    iget v5, v2, Lydn;->g:I

    .line 231
    .line 232
    iget v6, v2, Lydn;->d:I

    .line 233
    .line 234
    iget-boolean v7, v2, Lydn;->e:Z

    .line 235
    .line 236
    const/4 v8, 0x0

    .line 237
    sget-object v9, Lydn;->a:Lydm;

    .line 238
    .line 239
    invoke-direct/range {v3 .. v9}, Lydn;-><init>(Lydf;IIZZLydm;)V

    .line 240
    .line 241
    .line 242
    invoke-static {v4, v6}, Lydo;->k(Lydf;I)V

    .line 243
    .line 244
    .line 245
    invoke-interface {v0, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 246
    .line 247
    .line 248
    goto/16 :goto_0

    .line 249
    .line 250
    :cond_2
    new-instance p0, Ljava/security/GeneralSecurityException;

    .line 251
    .line 252
    const-string v0, "Key not private key"

    .line 253
    .line 254
    invoke-direct {p0, v0}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 255
    .line 256
    .line 257
    throw p0

    .line 258
    :cond_3
    new-instance p0, Ljava/security/GeneralSecurityException;

    .line 259
    .line 260
    const-string v0, "manager for key type "

    .line 261
    .line 262
    const-string v1, " is not a PrivateKeyManager"

    .line 263
    .line 264
    invoke-static {v5, v0, v1}, La;->cf(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 265
    .line 266
    .line 267
    move-result-object v0

    .line 268
    invoke-direct {p0, v0}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 269
    .line 270
    .line 271
    throw p0

    .line 272
    :cond_4
    new-instance p0, Ljava/security/GeneralSecurityException;

    .line 273
    .line 274
    invoke-virtual {v2}, Lydn;->a()Lydf;

    .line 275
    .line 276
    .line 277
    move-result-object v0

    .line 278
    invoke-virtual {v0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 279
    .line 280
    .line 281
    move-result-object v0

    .line 282
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 283
    .line 284
    .line 285
    move-result-object v0

    .line 286
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 287
    .line 288
    .line 289
    move-result-object v0

    .line 290
    const-string v1, "Cannot get Public Key for key of type "

    .line 291
    .line 292
    invoke-virtual {v1, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 293
    .line 294
    .line 295
    move-result-object v0

    .line 296
    invoke-direct {p0, v0}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 297
    .line 298
    .line 299
    throw p0

    .line 300
    :cond_5
    new-instance v1, Lydo;

    .line 301
    .line 302
    iget-object p0, p0, Lydo;->b:Ljava/util/Map;

    .line 303
    .line 304
    invoke-direct {v1, v0, p0}, Lydo;-><init>(Ljava/util/List;Ljava/util/Map;)V

    .line 305
    .line 306
    .line 307
    invoke-static {v1}, Lydo;->e(Lydo;)Lydo;

    .line 308
    .line 309
    .line 310
    move-result-object p0

    .line 311
    return-object p0
.end method

.method public final d(Laawg;Laawg;)[B
    .locals 7

    .line 1
    const-string v0, "ciphertext"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-virtual {p0}, Lmmg;->a()Lydo;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    invoke-static {}, Lyim;->a()Lydb;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    const/4 v1, 0x0

    .line 15
    move v2, v1

    .line 16
    :goto_0
    invoke-virtual {p0}, Lydo;->a()I

    .line 17
    .line 18
    .line 19
    move-result v3

    .line 20
    if-ge v2, v3, :cond_9

    .line 21
    .line 22
    iget-object v3, p0, Lydo;->a:Ljava/util/List;

    .line 23
    .line 24
    invoke-interface {v3, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 25
    .line 26
    .line 27
    move-result-object v4

    .line 28
    check-cast v4, Lydn;

    .line 29
    .line 30
    iget-object v4, v4, Lydn;->c:Lydh;

    .line 31
    .line 32
    sget-object v5, Lydh;->a:Lydh;

    .line 33
    .line 34
    if-ne v4, v5, :cond_8

    .line 35
    .line 36
    move v2, v1

    .line 37
    :goto_1
    invoke-virtual {p0}, Lydo;->a()I

    .line 38
    .line 39
    .line 40
    move-result v4

    .line 41
    if-ge v2, v4, :cond_2

    .line 42
    .line 43
    invoke-interface {v3, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 44
    .line 45
    .line 46
    move-result-object v4

    .line 47
    check-cast v4, Lydn;

    .line 48
    .line 49
    iget-boolean v4, v4, Lydn;->f:Z

    .line 50
    .line 51
    if-nez v4, :cond_0

    .line 52
    .line 53
    invoke-interface {v3, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 54
    .line 55
    .line 56
    move-result-object v4

    .line 57
    check-cast v4, Lydn;

    .line 58
    .line 59
    iget v4, v4, Lydn;->g:I

    .line 60
    .line 61
    invoke-static {v4}, Lydo;->l(I)Z

    .line 62
    .line 63
    .line 64
    move-result v4

    .line 65
    if-eqz v4, :cond_0

    .line 66
    .line 67
    add-int/lit8 v2, v2, 0x1

    .line 68
    .line 69
    goto :goto_1

    .line 70
    :cond_0
    invoke-interface {v3, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 71
    .line 72
    .line 73
    move-result-object p0

    .line 74
    check-cast p0, Lydn;

    .line 75
    .line 76
    iget-object p0, p0, Lydn;->b:Lydf;

    .line 77
    .line 78
    instance-of p1, p0, Lyki;

    .line 79
    .line 80
    if-eqz p1, :cond_1

    .line 81
    .line 82
    check-cast p0, Lyki;

    .line 83
    .line 84
    sget-object p1, Lyeb;->a:Lyeb;

    .line 85
    .line 86
    invoke-virtual {p0, p1}, Lyki;->d(Lyeb;)Laalr;

    .line 87
    .line 88
    .line 89
    move-result-object p0

    .line 90
    iget-object p0, p0, Laalr;->c:Ljava/lang/Object;

    .line 91
    .line 92
    goto :goto_2

    .line 93
    :cond_1
    const-string p0, "(unknown)"

    .line 94
    .line 95
    :goto_2
    new-instance p1, Ljava/security/GeneralSecurityException;

    .line 96
    .line 97
    new-instance p2, Ljava/lang/StringBuilder;

    .line 98
    .line 99
    const-string v0, "Key parsing of key with index "

    .line 100
    .line 101
    invoke-direct {p2, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 102
    .line 103
    .line 104
    invoke-virtual {p2, v2}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 105
    .line 106
    .line 107
    const-string v0, " and type_url "

    .line 108
    .line 109
    invoke-virtual {p2, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 110
    .line 111
    .line 112
    check-cast p0, Ljava/lang/String;

    .line 113
    .line 114
    invoke-virtual {p2, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 115
    .line 116
    .line 117
    const-string p0, " failed, unable to get primitive"

    .line 118
    .line 119
    invoke-virtual {p2, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 120
    .line 121
    .line 122
    invoke-virtual {p2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 123
    .line 124
    .line 125
    move-result-object p0

    .line 126
    invoke-direct {p1, p0}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 127
    .line 128
    .line 129
    throw p1

    .line 130
    :cond_2
    invoke-virtual {p0}, Lydo;->h()Lydo;

    .line 131
    .line 132
    .line 133
    move-result-object v2

    .line 134
    sget v3, Lyec;->a:I

    .line 135
    .line 136
    move v3, v1

    .line 137
    :goto_3
    invoke-virtual {v2}, Lydo;->a()I

    .line 138
    .line 139
    .line 140
    move-result v4

    .line 141
    if-ge v1, v4, :cond_5

    .line 142
    .line 143
    invoke-virtual {v2, v1}, Lydo;->c(I)Lydn;

    .line 144
    .line 145
    .line 146
    move-result-object v4

    .line 147
    iget-object v6, v4, Lydn;->c:Lydh;

    .line 148
    .line 149
    if-ne v6, v5, :cond_4

    .line 150
    .line 151
    iget-boolean v4, v4, Lydn;->e:Z

    .line 152
    .line 153
    if-eqz v4, :cond_4

    .line 154
    .line 155
    if-nez v3, :cond_3

    .line 156
    .line 157
    const/4 v3, 0x1

    .line 158
    goto :goto_4

    .line 159
    :cond_3
    new-instance p0, Ljava/security/GeneralSecurityException;

    .line 160
    .line 161
    const-string p1, "keyset contains multiple primary keys"

    .line 162
    .line 163
    invoke-direct {p0, p1}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 164
    .line 165
    .line 166
    throw p0

    .line 167
    :cond_4
    :goto_4
    add-int/lit8 v1, v1, 0x1

    .line 168
    .line 169
    goto :goto_3

    .line 170
    :cond_5
    invoke-virtual {p0}, Lydo;->h()Lydo;

    .line 171
    .line 172
    .line 173
    move-result-object p0

    .line 174
    move-object v1, v0

    .line 175
    check-cast v1, Lyle;

    .line 176
    .line 177
    iget-object v1, v1, Lyle;->c:Ljava/util/Map;

    .line 178
    .line 179
    const-class v2, Lydd;

    .line 180
    .line 181
    invoke-interface {v1, v2}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 182
    .line 183
    .line 184
    move-result-object v1

    .line 185
    check-cast v1, Laaqe;

    .line 186
    .line 187
    if-eqz v1, :cond_7

    .line 188
    .line 189
    new-instance v2, Lyld;

    .line 190
    .line 191
    const/4 v3, 0x0

    .line 192
    invoke-direct {v2, v0, v1, v3}, Lyld;-><init>(Ljava/lang/Object;Ljava/lang/Object;[B)V

    .line 193
    .line 194
    .line 195
    iget-object v0, v1, Laaqe;->a:Ljava/lang/Object;

    .line 196
    .line 197
    invoke-interface {v0, p0, v2}, Lyll;->a(Lydo;Lyld;)Ljava/lang/Object;

    .line 198
    .line 199
    .line 200
    move-result-object p0

    .line 201
    check-cast p0, Lydd;

    .line 202
    .line 203
    invoke-virtual {p1}, Laawg;->A()[B

    .line 204
    .line 205
    .line 206
    move-result-object p1

    .line 207
    if-nez p2, :cond_6

    .line 208
    .line 209
    sget-object p2, Lmmg;->a:Laawg;

    .line 210
    .line 211
    :cond_6
    invoke-virtual {p2}, Laawg;->A()[B

    .line 212
    .line 213
    .line 214
    move-result-object p2

    .line 215
    invoke-interface {p0, p1, p2}, Lydd;->a([B[B)[B

    .line 216
    .line 217
    .line 218
    move-result-object p0

    .line 219
    const-string p1, "decrypt(...)"

    .line 220
    .line 221
    invoke-static {p0, p1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 222
    .line 223
    .line 224
    return-object p0

    .line 225
    :cond_7
    new-instance p0, Ljava/security/GeneralSecurityException;

    .line 226
    .line 227
    invoke-virtual {v2}, Ljava/lang/Class;->getName()Ljava/lang/String;

    .line 228
    .line 229
    .line 230
    move-result-object p1

    .line 231
    invoke-static {p1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 232
    .line 233
    .line 234
    move-result-object p1

    .line 235
    const-string p2, "No wrapper registered for primitive class: "

    .line 236
    .line 237
    invoke-virtual {p2, p1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 238
    .line 239
    .line 240
    move-result-object p1

    .line 241
    invoke-direct {p0, p1}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 242
    .line 243
    .line 244
    throw p0

    .line 245
    :cond_8
    add-int/lit8 v2, v2, 0x1

    .line 246
    .line 247
    goto/16 :goto_0

    .line 248
    .line 249
    :cond_9
    new-instance p0, Ljava/security/GeneralSecurityException;

    .line 250
    .line 251
    const-string p1, "keyset must contain at least one ENABLED key"

    .line 252
    .line 253
    invoke-direct {p0, p1}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 254
    .line 255
    .line 256
    throw p0
.end method
