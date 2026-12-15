.class final Liwz;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lkbk;


# instance fields
.field public final a:Lkbf;

.field private final b:Ljava/lang/String;

.field private final c:Ljava/lang/String;

.field private final d:I

.field private final e:I


# direct methods
.method public constructor <init>(Lkbf;Ljava/lang/String;Ljava/lang/String;II)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Liwz;->a:Lkbf;

    .line 5
    .line 6
    iput-object p2, p0, Liwz;->b:Ljava/lang/String;

    .line 7
    .line 8
    iput-object p3, p0, Liwz;->c:Ljava/lang/String;

    .line 9
    .line 10
    iput p4, p0, Liwz;->d:I

    .line 11
    .line 12
    iput p5, p0, Liwz;->e:I

    .line 13
    .line 14
    return-void
.end method


# virtual methods
.method public final synthetic a(Landroid/view/ViewGroup;)Landroid/view/View;
    .locals 0

    .line 1
    invoke-static {}, Lkvl;->J()Landroid/view/View;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final b()Ljava/util/function/Function;
    .locals 0

    .line 1
    sget-object p0, Lixa;->b:Ljava/util/function/Function;

    .line 2
    .line 3
    return-object p0
.end method

.method public final c(Landroid/view/View;)V
    .locals 19

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    new-instance v2, Lrxm;

    .line 6
    .line 7
    const-string v3, "BrowsingHistorySuperInsertItemProvider.onBindView"

    .line 8
    .line 9
    invoke-direct {v2, v3}, Lrxm;-><init>(Ljava/lang/String;)V

    .line 10
    .line 11
    .line 12
    const-string v3, "BrowsingHistorySuperInsertItemProvider.java"

    .line 13
    .line 14
    :try_start_0
    invoke-virtual {v1}, Landroid/view/View;->getParent()Landroid/view/ViewParent;

    .line 15
    .line 16
    .line 17
    move-result-object v4

    .line 18
    instance-of v4, v4, Landroid/view/View;

    .line 19
    .line 20
    const/4 v5, 0x0

    .line 21
    const/4 v6, 0x0

    .line 22
    if-eqz v4, :cond_0

    .line 23
    .line 24
    invoke-virtual {v1}, Landroid/view/View;->getParent()Landroid/view/ViewParent;

    .line 25
    .line 26
    .line 27
    move-result-object v4

    .line 28
    check-cast v4, Landroid/view/View;

    .line 29
    .line 30
    invoke-virtual {v4, v5}, Landroid/view/View;->setBackground(Landroid/graphics/drawable/Drawable;)V

    .line 31
    .line 32
    .line 33
    invoke-virtual {v1}, Landroid/view/View;->getParent()Landroid/view/ViewParent;

    .line 34
    .line 35
    .line 36
    move-result-object v4

    .line 37
    check-cast v4, Landroid/view/View;

    .line 38
    .line 39
    invoke-virtual {v4, v6}, Landroid/view/View;->setClipToOutline(Z)V

    .line 40
    .line 41
    .line 42
    :cond_0
    instance-of v4, v1, Ldmy;

    .line 43
    .line 44
    if-eqz v4, :cond_8

    .line 45
    .line 46
    move-object v4, v1

    .line 47
    check-cast v4, Ldmy;

    .line 48
    .line 49
    invoke-virtual {v4, v6}, Ldmy;->l(I)V

    .line 50
    .line 51
    .line 52
    const/high16 v7, 0x42400000    # 48.0f

    .line 53
    .line 54
    invoke-static {v4, v7, v6}, Lixh;->b(Landroid/view/View;FI)V

    .line 55
    .line 56
    .line 57
    iget-object v7, v0, Liwz;->a:Lkbf;

    .line 58
    .line 59
    invoke-interface {v7}, Lkbf;->E()Lpnq;

    .line 60
    .line 61
    .line 62
    move-result-object v7

    .line 63
    invoke-interface {v7}, Lpnq;->E()Lqxf;

    .line 64
    .line 65
    .line 66
    move-result-object v7

    .line 67
    invoke-static {v4, v7}, Lixj;->e(Ldmy;Lqxf;)V

    .line 68
    .line 69
    .line 70
    invoke-virtual {v1}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 71
    .line 72
    .line 73
    move-result-object v7

    .line 74
    invoke-static {v7, v6}, Lixa;->a(Landroid/content/Context;Z)I

    .line 75
    .line 76
    .line 77
    move-result v7

    .line 78
    invoke-virtual {v4, v7}, Ldmy;->n(I)V

    .line 79
    .line 80
    .line 81
    new-instance v7, Liwv;

    .line 82
    .line 83
    invoke-direct {v7, v4, v1}, Liwv;-><init>(Ldmy;Landroid/view/View;)V

    .line 84
    .line 85
    .line 86
    const v8, 0x7f0b0359

    .line 87
    .line 88
    .line 89
    invoke-virtual {v4, v8, v7}, Ldmy;->setTag(ILjava/lang/Object;)V

    .line 90
    .line 91
    .line 92
    invoke-static {v1}, Lrfl;->N(Landroid/view/View;)Ltqp;

    .line 93
    .line 94
    .line 95
    move-result-object v1

    .line 96
    const/4 v7, 0x1

    .line 97
    if-eqz v1, :cond_4

    .line 98
    .line 99
    invoke-interface {v1}, Ltqp;->c()I

    .line 100
    .line 101
    .line 102
    move-result v1

    .line 103
    add-int/lit8 v8, v1, -0x1

    .line 104
    .line 105
    if-eqz v1, :cond_7

    .line 106
    .line 107
    if-eq v8, v7, :cond_3

    .line 108
    .line 109
    const/4 v1, 0x2

    .line 110
    if-eq v8, v1, :cond_2

    .line 111
    .line 112
    const/4 v1, 0x3

    .line 113
    if-eq v8, v1, :cond_1

    .line 114
    .line 115
    const/4 v1, 0x4

    .line 116
    if-ne v8, v1, :cond_4

    .line 117
    .line 118
    sget-object v5, Ldqs;->a:Ldqs;

    .line 119
    .line 120
    goto :goto_0

    .line 121
    :cond_1
    sget-object v5, Ldqs;->c:Ldqs;

    .line 122
    .line 123
    goto :goto_0

    .line 124
    :cond_2
    sget-object v5, Ldqs;->d:Ldqs;

    .line 125
    .line 126
    goto :goto_0

    .line 127
    :cond_3
    sget-object v5, Ldqs;->b:Ldqs;

    .line 128
    .line 129
    :cond_4
    :goto_0
    move-object v12, v5

    .line 130
    new-instance v1, Landroid/os/Bundle;

    .line 131
    .line 132
    invoke-direct {v1}, Landroid/os/Bundle;-><init>()V

    .line 133
    .line 134
    .line 135
    if-eqz v12, :cond_5

    .line 136
    .line 137
    const-string v5, "positional_state"

    .line 138
    .line 139
    iget-object v8, v12, Ldqs;->f:Ljava/lang/String;

    .line 140
    .line 141
    invoke-virtual {v1, v5, v8}, Landroid/os/Bundle;->putString(Ljava/lang/String;Ljava/lang/String;)V

    .line 142
    .line 143
    .line 144
    :cond_5
    iget v5, v0, Liwz;->d:I

    .line 145
    .line 146
    if-le v5, v7, :cond_6

    .line 147
    .line 148
    const-string v7, "max_count"

    .line 149
    .line 150
    invoke-virtual {v1, v7, v5}, Landroid/os/Bundle;->putInt(Ljava/lang/String;I)V

    .line 151
    .line 152
    .line 153
    const-string v7, "item_index"

    .line 154
    .line 155
    iget v8, v0, Liwz;->e:I

    .line 156
    .line 157
    invoke-virtual {v1, v7, v8}, Landroid/os/Bundle;->putInt(Ljava/lang/String;I)V

    .line 158
    .line 159
    .line 160
    :cond_6
    new-instance v13, Ldqu;

    .line 161
    .line 162
    iget-object v14, v0, Liwz;->c:Ljava/lang/String;

    .line 163
    .line 164
    iget-object v15, v0, Liwz;->b:Ljava/lang/String;

    .line 165
    .line 166
    sget-object v16, Ldqt;->a:Ldqt;

    .line 167
    .line 168
    const/16 v17, 0x0

    .line 169
    .line 170
    move-object/from16 v18, v1

    .line 171
    .line 172
    invoke-direct/range {v13 .. v18}, Ldqu;-><init>(Ljava/lang/String;Ljava/lang/String;Ldqt;Landroid/os/Bundle;Landroid/os/Bundle;)V

    .line 173
    .line 174
    .line 175
    invoke-static {v13}, Lfhf;->ad(Ldop;)Landroid/service/personalcontext/hint/ContextHint;

    .line 176
    .line 177
    .line 178
    move-result-object v1

    .line 179
    sget-object v7, Lixa;->a:Lxhg;

    .line 180
    .line 181
    invoke-virtual {v7}, Lxgw;->b()Lxhu;

    .line 182
    .line 183
    .line 184
    move-result-object v7

    .line 185
    check-cast v7, Lxhd;

    .line 186
    .line 187
    const-string v8, "com/google/android/apps/inputmethod/libs/personalcontext/BrowsingHistorySuperInsertItemProvider$DuiViewAdapter"

    .line 188
    .line 189
    const-string v9, "onBindView"

    .line 190
    .line 191
    const/16 v10, 0x125

    .line 192
    .line 193
    invoke-interface {v7, v8, v9, v10, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 194
    .line 195
    .line 196
    move-result-object v3

    .line 197
    move-object v8, v3

    .line 198
    check-cast v8, Lxhd;

    .line 199
    .line 200
    const-string v9, "Publishing GboardHint on AceEmbeddedSurfaceViewCompat: contextText=\'%s\', queryText=\'%s\', positionalState=\'%s\', maxCount=%d, itemIndex=%d"

    .line 201
    .line 202
    invoke-static {v5}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 203
    .line 204
    .line 205
    move-result-object v13

    .line 206
    iget v3, v0, Liwz;->e:I

    .line 207
    .line 208
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 209
    .line 210
    .line 211
    move-result-object v3

    .line 212
    move-object v10, v14

    .line 213
    move-object v11, v15

    .line 214
    move-object v14, v3

    .line 215
    invoke-interface/range {v8 .. v14}, Lxhd;->Q(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 216
    .line 217
    .line 218
    const-string v3, "BrowsingHistorySuperInsertItemProvider.setHints"

    .line 219
    .line 220
    new-instance v5, Lrxm;

    .line 221
    .line 222
    invoke-direct {v5, v3}, Lrxm;-><init>(Ljava/lang/String;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_2

    .line 223
    .line 224
    .line 225
    :try_start_1
    new-instance v3, Lxev;

    .line 226
    .line 227
    invoke-direct {v3, v1}, Lxev;-><init>(Ljava/lang/Object;)V

    .line 228
    .line 229
    .line 230
    invoke-virtual {v4, v3}, Ldmy;->m(Ljava/util/Set;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 231
    .line 232
    .line 233
    :try_start_2
    invoke-virtual {v5}, Lrxm;->close()V

    .line 234
    .line 235
    .line 236
    new-instance v3, Liww;

    .line 237
    .line 238
    invoke-direct {v3, v1, v6}, Liww;-><init>(Ljava/lang/Object;I)V

    .line 239
    .line 240
    .line 241
    const v1, 0x7f0b0294

    .line 242
    .line 243
    .line 244
    invoke-virtual {v4, v1, v3}, Ldmy;->setTag(ILjava/lang/Object;)V

    .line 245
    .line 246
    .line 247
    new-instance v1, Liwy;

    .line 248
    .line 249
    invoke-direct {v1, v0, v4}, Liwy;-><init>(Liwz;Ldmy;)V

    .line 250
    .line 251
    .line 252
    iput-object v1, v4, Ldmy;->h:Ldmv;
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_2

    .line 253
    .line 254
    goto :goto_2

    .line 255
    :catchall_0
    move-exception v0

    .line 256
    move-object v1, v0

    .line 257
    :try_start_3
    invoke-virtual {v5}, Lrxm;->close()V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 258
    .line 259
    .line 260
    goto :goto_1

    .line 261
    :catchall_1
    move-exception v0

    .line 262
    :try_start_4
    invoke-virtual {v1, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 263
    .line 264
    .line 265
    :goto_1
    throw v1

    .line 266
    :cond_7
    throw v5
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_2

    .line 267
    :cond_8
    :goto_2
    invoke-virtual {v2}, Lrxm;->close()V

    .line 268
    .line 269
    .line 270
    return-void

    .line 271
    :catchall_2
    move-exception v0

    .line 272
    move-object v1, v0

    .line 273
    :try_start_5
    invoke-virtual {v2}, Lrxm;->close()V
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_3

    .line 274
    .line 275
    .line 276
    goto :goto_3

    .line 277
    :catchall_3
    move-exception v0

    .line 278
    invoke-virtual {v1, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 279
    .line 280
    .line 281
    :goto_3
    throw v1
.end method

.method public final d(Landroid/view/View;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lfhf;->bc(Landroid/view/View;)V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public final synthetic e()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public final synthetic f()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public final synthetic g()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public final synthetic h()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method
