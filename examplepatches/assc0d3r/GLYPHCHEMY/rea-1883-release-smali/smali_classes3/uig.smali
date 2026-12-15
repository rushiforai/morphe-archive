.class public final synthetic Luig;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyag;


# instance fields
.field public final synthetic a:Luin;

.field public final synthetic b:Ljava/lang/String;

.field public final synthetic c:Lukc;

.field public final synthetic d:J


# direct methods
.method public synthetic constructor <init>(Luin;Ljava/lang/String;Lukc;J)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Luig;->a:Luin;

    .line 5
    .line 6
    iput-object p2, p0, Luig;->b:Ljava/lang/String;

    .line 7
    .line 8
    iput-object p3, p0, Luig;->c:Lukc;

    .line 9
    .line 10
    iput-wide p4, p0, Luig;->d:J

    .line 11
    .line 12
    return-void
.end method


# virtual methods
.method public final a()Lycb;
    .locals 18

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget-object v1, v0, Luig;->a:Luin;

    .line 4
    .line 5
    invoke-virtual {v1}, Luin;->i()V

    .line 6
    .line 7
    .line 8
    iget-object v2, v1, Luin;->i:Lume;

    .line 9
    .line 10
    iget-object v7, v0, Luig;->b:Ljava/lang/String;

    .line 11
    .line 12
    invoke-interface {v2, v7}, Lume;->a(Ljava/lang/String;)I

    .line 13
    .line 14
    .line 15
    move-result v8

    .line 16
    sget-object v2, Lujt;->a:Lxin;

    .line 17
    .line 18
    const-string v2, "sync"

    .line 19
    .line 20
    invoke-virtual {v1, v7, v8, v2}, Luin;->a(Ljava/lang/String;ILjava/lang/String;)Luhz;

    .line 21
    .line 22
    .line 23
    move-result-object v9

    .line 24
    if-eqz v9, :cond_3

    .line 25
    .line 26
    invoke-virtual {v9}, Luhz;->e()Luld;

    .line 27
    .line 28
    .line 29
    move-result-object v2

    .line 30
    check-cast v2, Lujd;

    .line 31
    .line 32
    iget-object v2, v2, Lujd;->a:Ljava/lang/String;

    .line 33
    .line 34
    iget-object v3, v1, Luin;->d:Luip;

    .line 35
    .line 36
    invoke-virtual {v3, v2}, Luip;->b(Ljava/lang/String;)Luhx;

    .line 37
    .line 38
    .line 39
    move-result-object v3

    .line 40
    sget-object v4, Lujt;->a:Lxin;

    .line 41
    .line 42
    invoke-virtual {v9}, Luhz;->e()Luld;

    .line 43
    .line 44
    .line 45
    iget-object v4, v1, Luin;->b:Lump;

    .line 46
    .line 47
    const/4 v5, 0x1

    .line 48
    invoke-interface {v4, v2, v5}, Lump;->a(Ljava/lang/String;Z)Lumo;

    .line 49
    .line 50
    .line 51
    move-result-object v4

    .line 52
    if-eqz v4, :cond_0

    .line 53
    .line 54
    iget-object v6, v4, Lumo;->a:Lwyx;

    .line 55
    .line 56
    goto :goto_0

    .line 57
    :cond_0
    sget-object v6, Lxed;->a:Lwyx;

    .line 58
    .line 59
    :goto_0
    iget-object v10, v0, Luig;->c:Lukc;

    .line 60
    .line 61
    iget-object v11, v1, Luin;->m:Lucn;

    .line 62
    .line 63
    invoke-static {v6}, Luke;->c(Ljava/util/Collection;)Ljava/util/Set;

    .line 64
    .line 65
    .line 66
    move-result-object v12

    .line 67
    invoke-interface {v3, v9, v10, v11}, Luhx;->b(Luhz;Lukc;Lucn;)Luhw;

    .line 68
    .line 69
    .line 70
    move-result-object v16

    .line 71
    invoke-virtual/range {v16 .. v16}, Luhw;->d()Lwyx;

    .line 72
    .line 73
    .line 74
    move-result-object v10

    .line 75
    invoke-virtual {v1, v2, v10}, Luin;->k(Ljava/lang/String;Ljava/util/List;)V

    .line 76
    .line 77
    .line 78
    sget-object v10, Lujt;->a:Lxin;

    .line 79
    .line 80
    invoke-virtual {v10}, Lxgw;->b()Lxhu;

    .line 81
    .line 82
    .line 83
    move-result-object v10

    .line 84
    check-cast v10, Lxij;

    .line 85
    .line 86
    const/16 v11, 0x6bf

    .line 87
    .line 88
    const-string v13, "Superpacks.java"

    .line 89
    .line 90
    const-string v14, "com/google/android/libraries/micore/superpacks/Superpacks"

    .line 91
    .line 92
    const-string v15, "requestSlices"

    .line 93
    .line 94
    invoke-interface {v10, v14, v15, v11, v13}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 95
    .line 96
    .line 97
    move-result-object v10

    .line 98
    check-cast v10, Lxij;

    .line 99
    .line 100
    invoke-static {v8}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 101
    .line 102
    .line 103
    move-result-object v13

    .line 104
    new-instance v11, Lubl;

    .line 105
    .line 106
    const/16 v14, 0x11

    .line 107
    .line 108
    invoke-direct {v11, v14}, Lubl;-><init>(I)V

    .line 109
    .line 110
    .line 111
    move-object/from16 v14, v16

    .line 112
    .line 113
    check-cast v14, Lugp;

    .line 114
    .line 115
    iget-object v15, v14, Lugp;->a:Lwyx;

    .line 116
    .line 117
    invoke-static {v15, v11}, Lulc;->f(Ljava/util/Collection;Lwqz;)Ljava/lang/String;

    .line 118
    .line 119
    .line 120
    move-result-object v11

    .line 121
    iget-object v14, v14, Lugp;->c:[B

    .line 122
    .line 123
    if-nez v14, :cond_1

    .line 124
    .line 125
    const/4 v5, 0x0

    .line 126
    :cond_1
    invoke-static {v5}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 127
    .line 128
    .line 129
    move-result-object v5

    .line 130
    move-object v14, v11

    .line 131
    const-string v11, "Syncing %s (%d) with slices: %s, metadata: %b"

    .line 132
    .line 133
    move-object/from16 v17, v12

    .line 134
    .line 135
    move-object v12, v2

    .line 136
    move-object/from16 v2, v17

    .line 137
    .line 138
    move-object/from16 v17, v15

    .line 139
    .line 140
    move-object v15, v5

    .line 141
    move-object/from16 v5, v17

    .line 142
    .line 143
    invoke-interface/range {v10 .. v15}, Lxij;->P(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 144
    .line 145
    .line 146
    invoke-interface {v2}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 147
    .line 148
    .line 149
    move-result-object v10

    .line 150
    :goto_1
    invoke-interface {v10}, Ljava/util/Iterator;->hasNext()Z

    .line 151
    .line 152
    .line 153
    move-result v11

    .line 154
    if-eqz v11, :cond_2

    .line 155
    .line 156
    invoke-interface {v10}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 157
    .line 158
    .line 159
    move-result-object v11

    .line 160
    check-cast v11, Lukd;

    .line 161
    .line 162
    iget-object v13, v1, Luin;->f:Lunb;

    .line 163
    .line 164
    sget-object v14, Lujl;->a:Lujl;

    .line 165
    .line 166
    invoke-virtual {v13, v11}, Lunb;->g(Lukd;)Ljava/io/File;

    .line 167
    .line 168
    .line 169
    move-result-object v11

    .line 170
    invoke-virtual {v14, v11}, Lujl;->a(Ljava/io/File;)J

    .line 171
    .line 172
    .line 173
    goto :goto_1

    .line 174
    :cond_2
    iget-wide v10, v0, Luig;->d:J

    .line 175
    .line 176
    invoke-interface {v3}, Luhx;->a()V

    .line 177
    .line 178
    .line 179
    iget-object v0, v1, Luin;->e:Lupa;

    .line 180
    .line 181
    invoke-virtual {v0, v12, v5, v2}, Lupa;->c(Ljava/lang/String;Ljava/util/Collection;Ljava/util/Set;)Lycb;

    .line 182
    .line 183
    .line 184
    move-result-object v13

    .line 185
    new-instance v0, Lhzd;

    .line 186
    .line 187
    move-object v3, v6

    .line 188
    const/16 v6, 0xf

    .line 189
    .line 190
    move-object v5, v4

    .line 191
    move-object v2, v12

    .line 192
    move-object/from16 v4, v16

    .line 193
    .line 194
    invoke-direct/range {v0 .. v6}, Lhzd;-><init>(Luin;Ljava/lang/String;Lwyx;Luhw;Lumo;I)V

    .line 195
    .line 196
    .line 197
    iget-object v12, v1, Luin;->g:Lyce;

    .line 198
    .line 199
    sget v2, Lyab;->c:I

    .line 200
    .line 201
    new-instance v14, Lxzz;

    .line 202
    .line 203
    invoke-direct {v14, v13, v0}, Lxzz;-><init>(Lycb;Lyah;)V

    .line 204
    .line 205
    .line 206
    invoke-static {v12, v14}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 207
    .line 208
    .line 209
    move-result-object v0

    .line 210
    invoke-interface {v13, v14, v0}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 211
    .line 212
    .line 213
    new-instance v0, Luih;

    .line 214
    .line 215
    move-object v4, v7

    .line 216
    move v6, v8

    .line 217
    move-object v5, v9

    .line 218
    move-wide v2, v10

    .line 219
    invoke-direct/range {v0 .. v6}, Luih;-><init>(Luin;JLjava/lang/String;Luhz;I)V

    .line 220
    .line 221
    .line 222
    new-instance v1, Lxzz;

    .line 223
    .line 224
    invoke-direct {v1, v14, v0}, Lxzz;-><init>(Lycb;Lyah;)V

    .line 225
    .line 226
    .line 227
    invoke-static {v12, v1}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 228
    .line 229
    .line 230
    move-result-object v0

    .line 231
    invoke-interface {v14, v1, v0}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 232
    .line 233
    .line 234
    return-object v1

    .line 235
    :cond_3
    move-object v4, v7

    .line 236
    invoke-static {v4}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 237
    .line 238
    .line 239
    move-result-object v0

    .line 240
    new-instance v1, Lujw;

    .line 241
    .line 242
    const-string v2, "No manifest registered for "

    .line 243
    .line 244
    invoke-virtual {v2, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 245
    .line 246
    .line 247
    move-result-object v0

    .line 248
    invoke-direct {v1, v0}, Lujw;-><init>(Ljava/lang/String;)V

    .line 249
    .line 250
    .line 251
    throw v1
.end method
