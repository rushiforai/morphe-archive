.class public final synthetic Lupb;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyah;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Z

.field public final synthetic b:Ljava/lang/Object;

.field public final synthetic c:Ljava/lang/Object;

.field public final synthetic d:Ljava/lang/Object;

.field public final synthetic e:Ljava/lang/Object;

.field public final synthetic f:Ljava/lang/Object;

.field public final synthetic g:Ljava/lang/Object;

.field public final synthetic h:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Luom;Lyay;Lukd;Lulo;ZLjava/io/File;Lukd;Lukd;I)V
    .locals 0

    .line 1
    iput p9, p0, Lupb;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lupb;->e:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Lupb;->b:Ljava/lang/Object;

    .line 9
    .line 10
    iput-object p3, p0, Lupb;->f:Ljava/lang/Object;

    .line 11
    .line 12
    iput-object p4, p0, Lupb;->h:Ljava/lang/Object;

    .line 13
    .line 14
    iput-boolean p5, p0, Lupb;->a:Z

    .line 15
    .line 16
    iput-object p6, p0, Lupb;->c:Ljava/lang/Object;

    .line 17
    .line 18
    iput-object p7, p0, Lupb;->d:Ljava/lang/Object;

    .line 19
    .line 20
    iput-object p8, p0, Lupb;->g:Ljava/lang/Object;

    .line 21
    .line 22
    return-void
.end method

.method public synthetic constructor <init>(Lupf;Ljava/util/Set;ZLunb;Lyce;Lumn;Ladxy;Luom;I)V
    .locals 0

    .line 23
    iput p9, p0, Lupb;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lupb;->b:Ljava/lang/Object;

    iput-object p2, p0, Lupb;->c:Ljava/lang/Object;

    iput-boolean p3, p0, Lupb;->a:Z

    iput-object p4, p0, Lupb;->d:Ljava/lang/Object;

    iput-object p5, p0, Lupb;->e:Ljava/lang/Object;

    iput-object p6, p0, Lupb;->f:Ljava/lang/Object;

    iput-object p7, p0, Lupb;->h:Ljava/lang/Object;

    iput-object p8, p0, Lupb;->g:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Lycb;
    .locals 17

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget v1, v0, Lupb;->$cid:I

    .line 4
    .line 5
    if-eqz v1, :cond_2

    .line 6
    .line 7
    move-object/from16 v1, p1

    .line 8
    .line 9
    check-cast v1, Lulj;

    .line 10
    .line 11
    iget-object v2, v0, Lupb;->b:Ljava/lang/Object;

    .line 12
    .line 13
    check-cast v2, Lyay;

    .line 14
    .line 15
    iget-object v3, v2, Lyay;->b:Ljava/lang/Object;

    .line 16
    .line 17
    check-cast v3, Lujh;

    .line 18
    .line 19
    invoke-virtual {v3}, Lujh;->a()V

    .line 20
    .line 21
    .line 22
    invoke-virtual {v1}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 23
    .line 24
    .line 25
    iget-object v3, v0, Lupb;->e:Ljava/lang/Object;

    .line 26
    .line 27
    iget-object v4, v0, Lupb;->h:Ljava/lang/Object;

    .line 28
    .line 29
    iget-object v5, v0, Lupb;->f:Ljava/lang/Object;

    .line 30
    .line 31
    check-cast v3, Luom;

    .line 32
    .line 33
    iget-object v6, v3, Luom;->c:Lunb;

    .line 34
    .line 35
    iget-object v1, v1, Lulj;->a:Ljava/lang/String;

    .line 36
    .line 37
    check-cast v5, Lukd;

    .line 38
    .line 39
    invoke-virtual {v6, v5, v1}, Lunb;->p(Lukd;Ljava/lang/String;)V

    .line 40
    .line 41
    .line 42
    check-cast v4, Lulo;

    .line 43
    .line 44
    invoke-virtual {v4}, Lulo;->e()Luld;

    .line 45
    .line 46
    .line 47
    move-result-object v1

    .line 48
    if-eqz v1, :cond_0

    .line 49
    .line 50
    invoke-virtual {v6, v5, v1}, Lunb;->q(Lukd;Luld;)V

    .line 51
    .line 52
    .line 53
    :cond_0
    iget-boolean v1, v0, Lupb;->a:Z

    .line 54
    .line 55
    if-eqz v1, :cond_1

    .line 56
    .line 57
    iget-object v1, v0, Lupb;->c:Ljava/lang/Object;

    .line 58
    .line 59
    invoke-static {v4}, Lvki;->y(Lulo;)J

    .line 60
    .line 61
    .line 62
    move-result-wide v6

    .line 63
    check-cast v1, Ljava/io/File;

    .line 64
    .line 65
    invoke-virtual {v3, v1, v6, v7}, Luom;->c(Ljava/io/File;J)V

    .line 66
    .line 67
    .line 68
    :cond_1
    iget-object v1, v0, Lupb;->g:Ljava/lang/Object;

    .line 69
    .line 70
    iget-object v0, v0, Lupb;->d:Ljava/lang/Object;

    .line 71
    .line 72
    check-cast v0, Lukd;

    .line 73
    .line 74
    check-cast v1, Lukd;

    .line 75
    .line 76
    invoke-virtual {v3, v5, v0, v1, v2}, Luom;->e(Lukd;Lukd;Lukd;Lyay;)Lycb;

    .line 77
    .line 78
    .line 79
    move-result-object v0

    .line 80
    return-object v0

    .line 81
    :cond_2
    move-object/from16 v1, p1

    .line 82
    .line 83
    check-cast v1, Ljava/lang/Boolean;

    .line 84
    .line 85
    iget-object v1, v0, Lupb;->c:Ljava/lang/Object;

    .line 86
    .line 87
    invoke-interface {v1}, Ljava/util/Set;->isEmpty()Z

    .line 88
    .line 89
    .line 90
    move-result v1

    .line 91
    if-eqz v1, :cond_3

    .line 92
    .line 93
    sget-object v0, Lybx;->a:Lycb;

    .line 94
    .line 95
    return-object v0

    .line 96
    :cond_3
    iget-object v1, v0, Lupb;->g:Ljava/lang/Object;

    .line 97
    .line 98
    iget-object v2, v0, Lupb;->h:Ljava/lang/Object;

    .line 99
    .line 100
    iget-object v8, v0, Lupb;->f:Ljava/lang/Object;

    .line 101
    .line 102
    iget-object v7, v0, Lupb;->e:Ljava/lang/Object;

    .line 103
    .line 104
    iget-object v14, v0, Lupb;->d:Ljava/lang/Object;

    .line 105
    .line 106
    iget-boolean v5, v0, Lupb;->a:Z

    .line 107
    .line 108
    iget-object v0, v0, Lupb;->b:Ljava/lang/Object;

    .line 109
    .line 110
    move-object v3, v0

    .line 111
    check-cast v3, Lupf;

    .line 112
    .line 113
    iget-object v0, v3, Lupf;->b:Ljava/util/List;

    .line 114
    .line 115
    move-object v4, v0

    .line 116
    check-cast v4, Lxed;

    .line 117
    .line 118
    iget v4, v4, Lxed;->d:I

    .line 119
    .line 120
    const/4 v6, 0x1

    .line 121
    const/4 v15, 0x0

    .line 122
    if-ne v4, v6, :cond_4

    .line 123
    .line 124
    invoke-interface {v0, v15}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 125
    .line 126
    .line 127
    move-result-object v0

    .line 128
    move-object v4, v0

    .line 129
    check-cast v4, Ljava/util/Collection;

    .line 130
    .line 131
    move-object v6, v14

    .line 132
    check-cast v6, Lunb;

    .line 133
    .line 134
    move-object v9, v2

    .line 135
    check-cast v9, Ladxy;

    .line 136
    .line 137
    move-object v10, v1

    .line 138
    check-cast v10, Luom;

    .line 139
    .line 140
    invoke-virtual/range {v3 .. v10}, Lupf;->e(Ljava/util/Collection;ZLunb;Lyce;Lumn;Ladxy;Luom;)Lycb;

    .line 141
    .line 142
    .line 143
    move-result-object v0

    .line 144
    goto/16 :goto_1

    .line 145
    .line 146
    :cond_4
    new-instance v6, Ljava/util/HashMap;

    .line 147
    .line 148
    invoke-direct {v6}, Ljava/util/HashMap;-><init>()V

    .line 149
    .line 150
    .line 151
    new-instance v4, Ljava/util/HashMap;

    .line 152
    .line 153
    invoke-direct {v4}, Ljava/util/HashMap;-><init>()V

    .line 154
    .line 155
    .line 156
    new-instance v9, Lybx;

    .line 157
    .line 158
    invoke-direct {v9, v4}, Lybx;-><init>(Ljava/lang/Object;)V

    .line 159
    .line 160
    .line 161
    check-cast v0, Lwyx;

    .line 162
    .line 163
    invoke-virtual {v0, v15}, Lwyx;->E(I)Lxfp;

    .line 164
    .line 165
    .line 166
    move-result-object v0

    .line 167
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 168
    .line 169
    .line 170
    move-result v4

    .line 171
    if-eqz v4, :cond_5

    .line 172
    .line 173
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 174
    .line 175
    .line 176
    move-result-object v4

    .line 177
    check-cast v4, Ljava/util/Collection;

    .line 178
    .line 179
    move-object v11, v8

    .line 180
    move-object v8, v4

    .line 181
    move-object v4, v3

    .line 182
    new-instance v3, Lupe;

    .line 183
    .line 184
    move-object v10, v7

    .line 185
    move-object v7, v14

    .line 186
    check-cast v7, Lunb;

    .line 187
    .line 188
    move-object v12, v2

    .line 189
    check-cast v12, Ladxy;

    .line 190
    .line 191
    move-object v13, v1

    .line 192
    check-cast v13, Luom;

    .line 193
    .line 194
    move-object/from16 v16, v9

    .line 195
    .line 196
    move v9, v5

    .line 197
    move-object/from16 v5, v16

    .line 198
    .line 199
    invoke-direct/range {v3 .. v13}, Lupe;-><init>(Lupf;Lycb;Ljava/util/Map;Lunb;Ljava/util/Collection;ZLyce;Lumn;Ladxy;Luom;)V

    .line 200
    .line 201
    .line 202
    move-object v7, v4

    .line 203
    move-object v4, v3

    .line 204
    move-object v3, v7

    .line 205
    move v7, v9

    .line 206
    move-object v9, v5

    .line 207
    move v5, v7

    .line 208
    move-object v7, v10

    .line 209
    move-object v8, v11

    .line 210
    sget v10, Lyab;->c:I

    .line 211
    .line 212
    new-instance v10, Lxzz;

    .line 213
    .line 214
    invoke-direct {v10, v9, v4}, Lxzz;-><init>(Lycb;Lyah;)V

    .line 215
    .line 216
    .line 217
    invoke-static {v7, v10}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 218
    .line 219
    .line 220
    move-result-object v4

    .line 221
    invoke-interface {v9, v10, v4}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 222
    .line 223
    .line 224
    move-object v9, v10

    .line 225
    goto :goto_0

    .line 226
    :cond_5
    new-instance v0, Lubi;

    .line 227
    .line 228
    const/16 v1, 0xd

    .line 229
    .line 230
    invoke-direct {v0, v6, v1}, Lubi;-><init>(Ljava/lang/Object;I)V

    .line 231
    .line 232
    .line 233
    sget v1, Lyab;->c:I

    .line 234
    .line 235
    new-instance v1, Lxzz;

    .line 236
    .line 237
    invoke-direct {v1, v9, v0}, Lxzz;-><init>(Lycb;Lyah;)V

    .line 238
    .line 239
    .line 240
    invoke-static {v7, v1}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 241
    .line 242
    .line 243
    move-result-object v0

    .line 244
    invoke-interface {v9, v1, v0}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 245
    .line 246
    .line 247
    move-object v0, v1

    .line 248
    :goto_1
    new-instance v1, Lupc;

    .line 249
    .line 250
    invoke-direct {v1, v3, v8, v7, v15}, Lupc;-><init>(Lupf;Lumn;Lyce;I)V

    .line 251
    .line 252
    .line 253
    sget v2, Lyab;->c:I

    .line 254
    .line 255
    new-instance v2, Lxzz;

    .line 256
    .line 257
    invoke-direct {v2, v0, v1}, Lxzz;-><init>(Lycb;Lyah;)V

    .line 258
    .line 259
    .line 260
    invoke-static {v7, v2}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 261
    .line 262
    .line 263
    move-result-object v1

    .line 264
    invoke-interface {v0, v2, v1}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 265
    .line 266
    .line 267
    move-object v0, v2

    .line 268
    return-object v0
.end method
