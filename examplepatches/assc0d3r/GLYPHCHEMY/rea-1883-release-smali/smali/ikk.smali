.class public Likk;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lqkk;
.implements Lnhn;


# static fields
.field static final a:Lwyx;

.field private static final b:Lxhg;


# instance fields
.field private final c:Lskp;

.field private final d:Landroid/content/Context;

.field private final e:Limz;


# direct methods
.method static constructor <clinit>()V
    .locals 6

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/mozc/extension/MozcBackupDataProviderModule"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Likk;->b:Lxhg;

    .line 8
    .line 9
    const-string v4, "cform.db"

    .line 10
    .line 11
    const-string v5, "segment.db"

    .line 12
    .line 13
    const-string v0, ".encrypt_key.db"

    .line 14
    .line 15
    const-string v1, ".history.db"

    .line 16
    .line 17
    const-string v2, ".registry.db"

    .line 18
    .line 19
    const-string v3, "boundary.db"

    .line 20
    .line 21
    invoke-static/range {v0 .. v5}, Lwyx;->v(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lwyx;

    .line 22
    .line 23
    .line 24
    move-result-object v0

    .line 25
    sput-object v0, Likk;->a:Lwyx;

    .line 26
    .line 27
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;)V
    .locals 2

    .line 1
    sget-object v0, Lskp;->b:Lskp;

    .line 2
    .line 3
    invoke-static {}, Limz;->a()Limz;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 8
    .line 9
    .line 10
    iput-object v0, p0, Likk;->c:Lskp;

    .line 11
    .line 12
    iput-object p1, p0, Likk;->d:Landroid/content/Context;

    .line 13
    .line 14
    iput-object v1, p0, Likk;->e:Limz;

    .line 15
    .line 16
    return-void
.end method

.method private final h(Ljava/lang/String;)Ljava/io/File;
    .locals 2

    .line 1
    invoke-static {p1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    new-instance v0, Ljava/io/File;

    .line 6
    .line 7
    invoke-virtual {p0}, Likk;->g()Ljava/io/File;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    const-string v1, ".old"

    .line 12
    .line 13
    invoke-virtual {p1, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 14
    .line 15
    .line 16
    move-result-object p1

    .line 17
    invoke-direct {v0, p0, p1}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 18
    .line 19
    .line 20
    return-object v0
.end method


# virtual methods
.method public final a()Ljava/lang/String;
    .locals 0

    .line 1
    const-string p0, "user_history"

    .line 2
    .line 3
    return-object p0
.end method

.method public final b()Ljava/lang/String;
    .locals 0

    .line 1
    const-string p0, "mozc"

    .line 2
    .line 3
    return-object p0
.end method

.method public final synthetic c(ZZ)Z
    .locals 0

    .line 1
    invoke-static {p1, p2}, Lnrp;->h(ZZ)Z

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    return p0
.end method

.method public final d(Lnhi;)V
    .locals 8

    .line 1
    iget-object v0, p0, Likk;->e:Limz;

    .line 2
    .line 3
    invoke-virtual {v0}, Limz;->t()Z

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    sget-object v1, Lmla;->a:Lmla;

    .line 10
    .line 11
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 12
    .line 13
    .line 14
    move-result-object v1

    .line 15
    invoke-virtual {v1}, Laawz;->O()V

    .line 16
    .line 17
    .line 18
    iget-object v2, v1, Laawz;->b:Laaxe;

    .line 19
    .line 20
    check-cast v2, Lmla;

    .line 21
    .line 22
    const/16 v3, 0x8

    .line 23
    .line 24
    iput v3, v2, Lmla;->c:I

    .line 25
    .line 26
    iget v3, v2, Lmla;->b:I

    .line 27
    .line 28
    or-int/lit8 v3, v3, 0x1

    .line 29
    .line 30
    iput v3, v2, Lmla;->b:I

    .line 31
    .line 32
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 33
    .line 34
    .line 35
    move-result-object v1

    .line 36
    check-cast v1, Lmla;

    .line 37
    .line 38
    invoke-virtual {v0, v1}, Limz;->u(Lmla;)V

    .line 39
    .line 40
    .line 41
    :cond_0
    new-instance v0, Ljava/util/HashSet;

    .line 42
    .line 43
    sget-object v1, Likk;->a:Lwyx;

    .line 44
    .line 45
    invoke-direct {v0, v1}, Ljava/util/HashSet;-><init>(Ljava/util/Collection;)V

    .line 46
    .line 47
    .line 48
    iget-object v1, p0, Likk;->c:Lskp;

    .line 49
    .line 50
    new-instance v2, Ljava/io/File;

    .line 51
    .line 52
    invoke-virtual {p0}, Likk;->g()Ljava/io/File;

    .line 53
    .line 54
    .line 55
    move-result-object v3

    .line 56
    const-string v4, ".history.db"

    .line 57
    .line 58
    invoke-direct {v2, v3, v4}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 59
    .line 60
    .line 61
    invoke-virtual {v1, v2}, Lskp;->f(Ljava/io/File;)Z

    .line 62
    .line 63
    .line 64
    move-result v2

    .line 65
    const-string v3, ".encrypt_key.db"

    .line 66
    .line 67
    if-eqz v2, :cond_1

    .line 68
    .line 69
    new-instance v2, Ljava/io/File;

    .line 70
    .line 71
    invoke-virtual {p0}, Likk;->g()Ljava/io/File;

    .line 72
    .line 73
    .line 74
    move-result-object v5

    .line 75
    invoke-direct {v2, v5, v3}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 76
    .line 77
    .line 78
    invoke-virtual {v1, v2}, Lskp;->f(Ljava/io/File;)Z

    .line 79
    .line 80
    .line 81
    move-result v1

    .line 82
    if-nez v1, :cond_2

    .line 83
    .line 84
    :cond_1
    invoke-interface {v0, v4}, Ljava/util/Set;->remove(Ljava/lang/Object;)Z

    .line 85
    .line 86
    .line 87
    invoke-interface {v0, v3}, Ljava/util/Set;->remove(Ljava/lang/Object;)Z

    .line 88
    .line 89
    .line 90
    :cond_2
    invoke-interface {v0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 91
    .line 92
    .line 93
    move-result-object v0

    .line 94
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 95
    .line 96
    .line 97
    move-result v1

    .line 98
    if-eqz v1, :cond_3

    .line 99
    .line 100
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 101
    .line 102
    .line 103
    move-result-object v1

    .line 104
    check-cast v1, Ljava/lang/String;

    .line 105
    .line 106
    new-instance v2, Ljava/io/File;

    .line 107
    .line 108
    invoke-virtual {p0}, Likk;->g()Ljava/io/File;

    .line 109
    .line 110
    .line 111
    move-result-object v3

    .line 112
    invoke-direct {v2, v3, v1}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 113
    .line 114
    .line 115
    const-string v3, "mozc"

    .line 116
    .line 117
    invoke-virtual {p1, v3, v1, v2}, Lnhi;->a(Ljava/lang/String;Ljava/lang/String;Ljava/io/File;)Z

    .line 118
    .line 119
    .line 120
    move-result v2

    .line 121
    sget-object v3, Likk;->b:Lxhg;

    .line 122
    .line 123
    invoke-virtual {v3}, Lxgw;->b()Lxhu;

    .line 124
    .line 125
    .line 126
    move-result-object v3

    .line 127
    check-cast v3, Lxhd;

    .line 128
    .line 129
    const/16 v4, 0x58

    .line 130
    .line 131
    const-string v5, "MozcBackupDataProviderModule.java"

    .line 132
    .line 133
    const-string v6, "com/google/android/apps/inputmethod/libs/mozc/extension/MozcBackupDataProviderModule"

    .line 134
    .line 135
    const-string v7, "backupFiles"

    .line 136
    .line 137
    invoke-interface {v3, v6, v7, v4, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 138
    .line 139
    .line 140
    move-result-object v3

    .line 141
    check-cast v3, Lxhd;

    .line 142
    .line 143
    const-string v4, "Backed up: %s, result=%s"

    .line 144
    .line 145
    invoke-interface {v3, v4, v1, v2}, Lxhd;->J(Ljava/lang/String;Ljava/lang/Object;Z)V

    .line 146
    .line 147
    .line 148
    goto :goto_0

    .line 149
    :cond_3
    return-void
.end method

.method public final synthetic dump(Landroid/util/Printer;Z)V
    .locals 0

    .line 6
    return-void
.end method

.method public final synthetic dump(Loby;Landroid/util/Printer;Z)V
    .locals 0

    .line 1
    const/4 p1, 0x0

    .line 2
    invoke-interface {p0, p2, p1}, Lobz;->dump(Landroid/util/Printer;Z)V

    .line 3
    .line 4
    .line 5
    return-void
.end method

.method public final e(Ljava/util/Map;)Ljava/util/Collection;
    .locals 16

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    invoke-virtual {v0}, Likk;->g()Ljava/io/File;

    .line 6
    .line 7
    .line 8
    move-result-object v2

    .line 9
    invoke-virtual {v2}, Ljava/io/File;->isDirectory()Z

    .line 10
    .line 11
    .line 12
    move-result v3

    .line 13
    const/4 v4, 0x0

    .line 14
    const-string v5, "restoreFiles"

    .line 15
    .line 16
    const-string v6, "com/google/android/apps/inputmethod/libs/mozc/extension/MozcBackupDataProviderModule"

    .line 17
    .line 18
    const-string v7, "MozcBackupDataProviderModule.java"

    .line 19
    .line 20
    if-nez v3, :cond_0

    .line 21
    .line 22
    iget-object v3, v0, Likk;->c:Lskp;

    .line 23
    .line 24
    invoke-virtual {v3, v2, v4}, Lskp;->e(Ljava/io/File;Ljava/io/FileFilter;)Z

    .line 25
    .line 26
    .line 27
    invoke-virtual {v2}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 28
    .line 29
    .line 30
    move-result-object v3

    .line 31
    invoke-static {v3}, Lskp;->l(Ljava/lang/String;)Ljava/io/File;

    .line 32
    .line 33
    .line 34
    sget-object v3, Likk;->b:Lxhg;

    .line 35
    .line 36
    invoke-virtual {v3}, Lxgw;->b()Lxhu;

    .line 37
    .line 38
    .line 39
    move-result-object v3

    .line 40
    check-cast v3, Lxhd;

    .line 41
    .line 42
    const/16 v8, 0x64

    .line 43
    .line 44
    invoke-interface {v3, v6, v5, v8, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 45
    .line 46
    .line 47
    move-result-object v3

    .line 48
    check-cast v3, Lxhd;

    .line 49
    .line 50
    const-string v8, "Created directory %s"

    .line 51
    .line 52
    invoke-interface {v3, v8, v2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 53
    .line 54
    .line 55
    :cond_0
    new-instance v3, Ljava/util/HashSet;

    .line 56
    .line 57
    invoke-direct {v3}, Ljava/util/HashSet;-><init>()V

    .line 58
    .line 59
    .line 60
    invoke-interface {v1}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 61
    .line 62
    .line 63
    move-result-object v8

    .line 64
    invoke-interface {v8}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 65
    .line 66
    .line 67
    move-result-object v8

    .line 68
    :goto_0
    invoke-interface {v8}, Ljava/util/Iterator;->hasNext()Z

    .line 69
    .line 70
    .line 71
    move-result v9

    .line 72
    if-eqz v9, :cond_4

    .line 73
    .line 74
    invoke-interface {v8}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 75
    .line 76
    .line 77
    move-result-object v9

    .line 78
    check-cast v9, Ljava/util/Map$Entry;

    .line 79
    .line 80
    invoke-interface {v9}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 81
    .line 82
    .line 83
    move-result-object v10

    .line 84
    check-cast v10, Ljava/lang/String;

    .line 85
    .line 86
    new-instance v11, Ljava/io/File;

    .line 87
    .line 88
    invoke-direct {v11, v2, v10}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 89
    .line 90
    .line 91
    invoke-direct {v0, v10}, Likk;->h(Ljava/lang/String;)Ljava/io/File;

    .line 92
    .line 93
    .line 94
    move-result-object v12

    .line 95
    iget-object v13, v0, Likk;->c:Lskp;

    .line 96
    .line 97
    invoke-virtual {v13, v11}, Lskp;->f(Ljava/io/File;)Z

    .line 98
    .line 99
    .line 100
    move-result v14

    .line 101
    if-eqz v14, :cond_2

    .line 102
    .line 103
    invoke-virtual {v13, v11, v12}, Lskp;->h(Ljava/io/File;Ljava/io/File;)Z

    .line 104
    .line 105
    .line 106
    move-result v14

    .line 107
    sget-object v15, Likk;->b:Lxhg;

    .line 108
    .line 109
    if-nez v14, :cond_1

    .line 110
    .line 111
    invoke-virtual {v15}, Lxgw;->d()Lxhu;

    .line 112
    .line 113
    .line 114
    move-result-object v9

    .line 115
    check-cast v9, Lxhd;

    .line 116
    .line 117
    const/16 v10, 0x77

    .line 118
    .line 119
    invoke-interface {v9, v6, v5, v10, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 120
    .line 121
    .line 122
    move-result-object v9

    .line 123
    check-cast v9, Lxhd;

    .line 124
    .line 125
    const-string v10, "Failed in moving %s to %s"

    .line 126
    .line 127
    invoke-interface {v9, v10, v11, v12}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 128
    .line 129
    .line 130
    goto :goto_2

    .line 131
    :cond_1
    invoke-virtual {v15}, Lxgw;->b()Lxhu;

    .line 132
    .line 133
    .line 134
    move-result-object v14

    .line 135
    check-cast v14, Lxhd;

    .line 136
    .line 137
    const/16 v4, 0x7a

    .line 138
    .line 139
    invoke-interface {v14, v6, v5, v4, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 140
    .line 141
    .line 142
    move-result-object v4

    .line 143
    check-cast v4, Lxhd;

    .line 144
    .line 145
    const-string v14, "Moved %s to %s"

    .line 146
    .line 147
    invoke-interface {v4, v14, v11, v12}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 148
    .line 149
    .line 150
    goto :goto_1

    .line 151
    :cond_2
    sget-object v15, Likk;->b:Lxhg;

    .line 152
    .line 153
    invoke-virtual {v15}, Lxgw;->b()Lxhu;

    .line 154
    .line 155
    .line 156
    move-result-object v4

    .line 157
    check-cast v4, Lxhd;

    .line 158
    .line 159
    const/16 v14, 0x7c

    .line 160
    .line 161
    invoke-interface {v4, v6, v5, v14, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 162
    .line 163
    .line 164
    move-result-object v4

    .line 165
    check-cast v4, Lxhd;

    .line 166
    .line 167
    const-string v14, "Skipped moving non-existent %s"

    .line 168
    .line 169
    invoke-interface {v4, v14, v11}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 170
    .line 171
    .line 172
    :goto_1
    invoke-interface {v9}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 173
    .line 174
    .line 175
    move-result-object v4

    .line 176
    check-cast v4, Ljava/io/File;

    .line 177
    .line 178
    invoke-virtual {v13, v4, v11}, Lskp;->i(Ljava/io/File;Ljava/io/File;)Z

    .line 179
    .line 180
    .line 181
    move-result v4

    .line 182
    if-nez v4, :cond_3

    .line 183
    .line 184
    invoke-virtual {v13, v12, v11}, Lskp;->h(Ljava/io/File;Ljava/io/File;)Z

    .line 185
    .line 186
    .line 187
    invoke-virtual {v15}, Lxgw;->d()Lxhu;

    .line 188
    .line 189
    .line 190
    move-result-object v4

    .line 191
    check-cast v4, Lxhd;

    .line 192
    .line 193
    const/16 v10, 0x81

    .line 194
    .line 195
    invoke-interface {v4, v6, v5, v10, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 196
    .line 197
    .line 198
    move-result-object v4

    .line 199
    check-cast v4, Lxhd;

    .line 200
    .line 201
    invoke-interface {v9}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 202
    .line 203
    .line 204
    move-result-object v9

    .line 205
    const-string v10, "Failed in moving/copying %s to %s"

    .line 206
    .line 207
    invoke-interface {v4, v10, v9, v11}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 208
    .line 209
    .line 210
    goto :goto_2

    .line 211
    :cond_3
    invoke-virtual {v15}, Lxgw;->b()Lxhu;

    .line 212
    .line 213
    .line 214
    move-result-object v4

    .line 215
    check-cast v4, Lxhd;

    .line 216
    .line 217
    const/16 v9, 0x84

    .line 218
    .line 219
    invoke-interface {v4, v6, v5, v9, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 220
    .line 221
    .line 222
    move-result-object v4

    .line 223
    check-cast v4, Lxhd;

    .line 224
    .line 225
    const-string v9, "Restored %s as key=%s"

    .line 226
    .line 227
    invoke-interface {v4, v9, v11, v10}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 228
    .line 229
    .line 230
    invoke-interface {v3, v10}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 231
    .line 232
    .line 233
    :goto_2
    goto/16 :goto_0

    .line 234
    .line 235
    :cond_4
    const-string v4, ".history.db"

    .line 236
    .line 237
    invoke-interface {v1, v4}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 238
    .line 239
    .line 240
    move-result-object v8

    .line 241
    check-cast v8, Ljava/io/File;

    .line 242
    .line 243
    const-string v9, ".encrypt_key.db"

    .line 244
    .line 245
    invoke-interface {v1, v9}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 246
    .line 247
    .line 248
    move-result-object v1

    .line 249
    check-cast v1, Ljava/io/File;

    .line 250
    .line 251
    const-string v10, "%s was found but %s was not. Canceling the restoration."

    .line 252
    .line 253
    if-nez v1, :cond_5

    .line 254
    .line 255
    if-eqz v8, :cond_6

    .line 256
    .line 257
    new-instance v1, Ljava/io/File;

    .line 258
    .line 259
    invoke-direct {v1, v2, v4}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 260
    .line 261
    .line 262
    iget-object v2, v0, Likk;->c:Lskp;

    .line 263
    .line 264
    invoke-virtual {v2, v1, v8}, Lskp;->h(Ljava/io/File;Ljava/io/File;)Z

    .line 265
    .line 266
    .line 267
    invoke-direct {v0, v4}, Likk;->h(Ljava/lang/String;)Ljava/io/File;

    .line 268
    .line 269
    .line 270
    move-result-object v8

    .line 271
    invoke-virtual {v2, v8, v1}, Lskp;->h(Ljava/io/File;Ljava/io/File;)Z

    .line 272
    .line 273
    .line 274
    invoke-interface {v3, v4}, Ljava/util/Set;->remove(Ljava/lang/Object;)Z

    .line 275
    .line 276
    .line 277
    sget-object v1, Likk;->b:Lxhg;

    .line 278
    .line 279
    invoke-virtual {v1}, Lxgw;->d()Lxhu;

    .line 280
    .line 281
    .line 282
    move-result-object v1

    .line 283
    check-cast v1, Lxhd;

    .line 284
    .line 285
    const/16 v2, 0x8f

    .line 286
    .line 287
    invoke-interface {v1, v6, v5, v2, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 288
    .line 289
    .line 290
    move-result-object v1

    .line 291
    check-cast v1, Lxhd;

    .line 292
    .line 293
    invoke-interface {v1, v10, v4, v9}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 294
    .line 295
    .line 296
    goto :goto_3

    .line 297
    :cond_5
    if-nez v8, :cond_6

    .line 298
    .line 299
    new-instance v8, Ljava/io/File;

    .line 300
    .line 301
    invoke-direct {v8, v2, v9}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 302
    .line 303
    .line 304
    iget-object v2, v0, Likk;->c:Lskp;

    .line 305
    .line 306
    invoke-virtual {v2, v8, v1}, Lskp;->h(Ljava/io/File;Ljava/io/File;)Z

    .line 307
    .line 308
    .line 309
    invoke-direct {v0, v9}, Likk;->h(Ljava/lang/String;)Ljava/io/File;

    .line 310
    .line 311
    .line 312
    move-result-object v1

    .line 313
    invoke-virtual {v2, v1, v8}, Lskp;->h(Ljava/io/File;Ljava/io/File;)Z

    .line 314
    .line 315
    .line 316
    invoke-interface {v3, v9}, Ljava/util/Set;->remove(Ljava/lang/Object;)Z

    .line 317
    .line 318
    .line 319
    sget-object v1, Likk;->b:Lxhg;

    .line 320
    .line 321
    invoke-virtual {v1}, Lxgw;->d()Lxhu;

    .line 322
    .line 323
    .line 324
    move-result-object v1

    .line 325
    check-cast v1, Lxhd;

    .line 326
    .line 327
    const/16 v2, 0x97

    .line 328
    .line 329
    invoke-interface {v1, v6, v5, v2, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 330
    .line 331
    .line 332
    move-result-object v1

    .line 333
    check-cast v1, Lxhd;

    .line 334
    .line 335
    invoke-interface {v1, v10, v9, v4}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 336
    .line 337
    .line 338
    :cond_6
    :goto_3
    iget-object v1, v0, Likk;->e:Limz;

    .line 339
    .line 340
    invoke-virtual {v1}, Limz;->t()Z

    .line 341
    .line 342
    .line 343
    move-result v2

    .line 344
    if-eqz v2, :cond_7

    .line 345
    .line 346
    invoke-virtual {v1}, Limz;->h()V

    .line 347
    .line 348
    .line 349
    sget-object v1, Likk;->b:Lxhg;

    .line 350
    .line 351
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 352
    .line 353
    .line 354
    move-result-object v1

    .line 355
    check-cast v1, Lxhd;

    .line 356
    .line 357
    const/16 v2, 0x9f

    .line 358
    .line 359
    invoke-interface {v1, v6, v5, v2, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 360
    .line 361
    .line 362
    move-result-object v1

    .line 363
    check-cast v1, Lxhd;

    .line 364
    .line 365
    const-string v2, "Reloaded Mozc engine"

    .line 366
    .line 367
    invoke-interface {v1, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 368
    .line 369
    .line 370
    :cond_7
    invoke-interface {v3}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 371
    .line 372
    .line 373
    move-result-object v1

    .line 374
    :goto_4
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 375
    .line 376
    .line 377
    move-result v2

    .line 378
    if-eqz v2, :cond_8

    .line 379
    .line 380
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 381
    .line 382
    .line 383
    move-result-object v2

    .line 384
    check-cast v2, Ljava/lang/String;

    .line 385
    .line 386
    invoke-direct {v0, v2}, Likk;->h(Ljava/lang/String;)Ljava/io/File;

    .line 387
    .line 388
    .line 389
    move-result-object v2

    .line 390
    iget-object v4, v0, Likk;->c:Lskp;

    .line 391
    .line 392
    const/4 v8, 0x0

    .line 393
    invoke-virtual {v4, v2, v8}, Lskp;->e(Ljava/io/File;Ljava/io/FileFilter;)Z

    .line 394
    .line 395
    .line 396
    move-result v4

    .line 397
    sget-object v9, Likk;->b:Lxhg;

    .line 398
    .line 399
    invoke-virtual {v9}, Lxgw;->b()Lxhu;

    .line 400
    .line 401
    .line 402
    move-result-object v9

    .line 403
    check-cast v9, Lxhd;

    .line 404
    .line 405
    const/16 v10, 0xa5

    .line 406
    .line 407
    invoke-interface {v9, v6, v5, v10, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 408
    .line 409
    .line 410
    move-result-object v9

    .line 411
    check-cast v9, Lxhd;

    .line 412
    .line 413
    const-string v10, "Deleted %s, result = %s"

    .line 414
    .line 415
    invoke-interface {v9, v10, v2, v4}, Lxhd;->J(Ljava/lang/String;Ljava/lang/Object;Z)V

    .line 416
    .line 417
    .line 418
    goto :goto_4

    .line 419
    :cond_8
    return-object v3
.end method

.method final g()Ljava/io/File;
    .locals 2

    .line 1
    iget-object p0, p0, Likk;->d:Landroid/content/Context;

    .line 2
    .line 3
    new-instance v0, Ljava/io/File;

    .line 4
    .line 5
    invoke-virtual {p0}, Landroid/content/Context;->getApplicationInfo()Landroid/content/pm/ApplicationInfo;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    iget-object p0, p0, Landroid/content/pm/ApplicationInfo;->dataDir:Ljava/lang/String;

    .line 10
    .line 11
    const-string v1, ".mozc"

    .line 12
    .line 13
    invoke-direct {v0, p0, v1}, Ljava/io/File;-><init>(Ljava/lang/String;Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    return-object v0
.end method

.method public final gb(Landroid/content/Context;Lqkv;)V
    .locals 0

    .line 1
    const-string p0, "MozcBackupDataProviderModule.onCreate"

    .line 2
    .line 3
    invoke-static {p0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method public final gc()V
    .locals 0

    .line 1
    const-string p0, "MozcBackupDataProviderModule.onDestroy"

    .line 2
    .line 3
    invoke-static {p0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method public final synthetic getDumpableTag()Ljava/lang/String;
    .locals 0

    .line 1
    invoke-static {p0}, Lrfl;->B(Lobz;)Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final synthetic supportDumpOnWorkerThread()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method
