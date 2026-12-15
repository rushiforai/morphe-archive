.class public abstract Lhdy;
.super Lhec;
.source "PG"


# static fields
.field private static final l:Lxhg;


# instance fields
.field public a:Ljava/lang/String;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/extension/AbstractEditableExtension"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lhdy;->l:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>()V
    .locals 0

    .line 1
    invoke-direct {p0}, Lhec;-><init>()V

    .line 2
    .line 3
    .line 4
    return-void
.end method


# virtual methods
.method protected A(Lhed;)V
    .locals 0

    .line 1
    invoke-virtual {p0}, Lhdy;->t()Ljava/lang/CharSequence;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-interface {p1, p0}, Lhed;->i(Ljava/lang/CharSequence;)V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public declared-synchronized fH(Lpho;Landroid/view/inputmethod/EditorInfo;ZLjava/util/Map;Lojw;)Z
    .locals 1

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    sget-object v0, Lqna;->a:Lqpc;

    .line 3
    .line 4
    invoke-static {v0}, Lqpg;->g(Lqpc;)Z

    .line 5
    .line 6
    .line 7
    invoke-super/range {p0 .. p5}, Lhec;->fH(Lpho;Landroid/view/inputmethod/EditorInfo;ZLjava/util/Map;Lojw;)Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 8
    .line 9
    .line 10
    monitor-exit p0

    .line 11
    const/4 p0, 0x1

    .line 12
    return p0

    .line 13
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 14
    throw p1

    .line 15
    :catchall_0
    move-exception v0

    .line 16
    move-object p1, v0

    .line 17
    goto :goto_0
.end method

.method protected abstract t()Ljava/lang/CharSequence;
.end method

.method protected u(Ljava/util/Map;Lojw;)V
    .locals 6

    .line 1
    iget-object v0, p0, Lhdy;->f:Lqge;

    .line 2
    .line 3
    const-string v1, "onActivateCurrentKeyboard"

    .line 4
    .line 5
    const-string v2, "com/google/android/apps/inputmethod/libs/extension/AbstractEditableExtension"

    .line 6
    .line 7
    const-string v3, "AbstractEditableExtension.java"

    .line 8
    .line 9
    if-nez v0, :cond_0

    .line 10
    .line 11
    sget-object p0, Lhdy;->l:Lxhg;

    .line 12
    .line 13
    sget-object p1, Lood;->a:Lood;

    .line 14
    .line 15
    invoke-virtual {p0, p1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    const/16 p1, 0x4d

    .line 20
    .line 21
    invoke-interface {p0, v2, v1, p1, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    check-cast p0, Lxhd;

    .line 26
    .line 27
    const-string p1, "onActivateCurrentKeyboard called with null keyboard type"

    .line 28
    .line 29
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 30
    .line 31
    .line 32
    return-void

    .line 33
    :cond_0
    iget-object v0, p0, Lhdy;->e:Lpnp;

    .line 34
    .line 35
    if-nez v0, :cond_1

    .line 36
    .line 37
    sget-object p1, Lhdy;->l:Lxhg;

    .line 38
    .line 39
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 40
    .line 41
    .line 42
    move-result-object p1

    .line 43
    check-cast p1, Lxhd;

    .line 44
    .line 45
    const/16 p2, 0x51

    .line 46
    .line 47
    invoke-interface {p1, v2, v1, p2, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 48
    .line 49
    .line 50
    move-result-object p1

    .line 51
    check-cast p1, Lxhd;

    .line 52
    .line 53
    const-string p2, "onActivateCurrentKeyboard: No keyboard to activate"

    .line 54
    .line 55
    invoke-interface {p1, p2}, Lxhd;->t(Ljava/lang/String;)V

    .line 56
    .line 57
    .line 58
    invoke-virtual {p0}, Lhec;->ab()Loki;

    .line 59
    .line 60
    .line 61
    move-result-object p0

    .line 62
    invoke-virtual {p0}, Loki;->L()V

    .line 63
    .line 64
    .line 65
    return-void

    .line 66
    :cond_1
    invoke-virtual {p0}, Lhec;->w()Z

    .line 67
    .line 68
    .line 69
    move-result v4

    .line 70
    invoke-virtual {p0, v0, v4}, Lhec;->O(Lpnp;Z)V

    .line 71
    .line 72
    .line 73
    iget-object v0, p0, Lhdy;->e:Lpnp;

    .line 74
    .line 75
    instance-of v4, v0, Lhed;

    .line 76
    .line 77
    if-eqz v4, :cond_5

    .line 78
    .line 79
    check-cast v0, Lhed;

    .line 80
    .line 81
    invoke-virtual {p0, v0}, Lhdy;->A(Lhed;)V

    .line 82
    .line 83
    .line 84
    iget-object v0, p0, Lhdy;->e:Lpnp;

    .line 85
    .line 86
    check-cast v0, Lhed;

    .line 87
    .line 88
    invoke-virtual {p0}, Lhec;->ab()Loki;

    .line 89
    .line 90
    .line 91
    move-result-object v4

    .line 92
    invoke-virtual {v4}, Loki;->n()Landroid/view/inputmethod/EditorInfo;

    .line 93
    .line 94
    .line 95
    move-result-object v4

    .line 96
    invoke-interface {v0, v4}, Lhed;->hk(Landroid/view/inputmethod/EditorInfo;)Lpfs;

    .line 97
    .line 98
    .line 99
    move-result-object v0

    .line 100
    invoke-virtual {p0}, Lhec;->ab()Loki;

    .line 101
    .line 102
    .line 103
    move-result-object v4

    .line 104
    const/4 v5, 0x0

    .line 105
    invoke-virtual {v4, v0, v5}, Loki;->an(Lpfs;Z)V

    .line 106
    .line 107
    .line 108
    iget-object v4, p0, Lhdy;->e:Lpnp;

    .line 109
    .line 110
    if-nez v4, :cond_2

    .line 111
    .line 112
    sget-object p0, Lhdy;->l:Lxhg;

    .line 113
    .line 114
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 115
    .line 116
    .line 117
    move-result-object p0

    .line 118
    check-cast p0, Lxhd;

    .line 119
    .line 120
    const/16 p1, 0x5d

    .line 121
    .line 122
    invoke-interface {p0, v2, v1, p1, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 123
    .line 124
    .line 125
    move-result-object p0

    .line 126
    check-cast p0, Lxhd;

    .line 127
    .line 128
    const-string p1, "current keyboard is null when activating"

    .line 129
    .line 130
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 131
    .line 132
    .line 133
    return-void

    .line 134
    :cond_2
    check-cast v4, Lhed;

    .line 135
    .line 136
    iget-object v5, p0, Lhdy;->a:Ljava/lang/String;

    .line 137
    .line 138
    invoke-interface {v4, v5}, Lhed;->D(Ljava/lang/String;)V

    .line 139
    .line 140
    .line 141
    if-eqz v0, :cond_3

    .line 142
    .line 143
    invoke-interface {v0}, Lpfs;->getCurrentInputEditorInfo()Landroid/view/inputmethod/EditorInfo;

    .line 144
    .line 145
    .line 146
    move-result-object v0

    .line 147
    goto :goto_0

    .line 148
    :cond_3
    const/4 v0, 0x0

    .line 149
    :goto_0
    invoke-static {}, Lskm;->r()Z

    .line 150
    .line 151
    .line 152
    move-result v4

    .line 153
    if-nez v4, :cond_4

    .line 154
    .line 155
    if-nez v0, :cond_4

    .line 156
    .line 157
    sget-object v0, Lhdy;->l:Lxhg;

    .line 158
    .line 159
    sget-object v4, Lood;->a:Lood;

    .line 160
    .line 161
    invoke-virtual {v0, v4}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 162
    .line 163
    .line 164
    move-result-object v0

    .line 165
    const/16 v4, 0x69

    .line 166
    .line 167
    invoke-interface {v0, v2, v1, v4, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 168
    .line 169
    .line 170
    move-result-object v0

    .line 171
    check-cast v0, Lxhd;

    .line 172
    .line 173
    iget-object v1, p0, Lhdy;->e:Lpnp;

    .line 174
    .line 175
    invoke-virtual {v1}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 176
    .line 177
    .line 178
    move-result-object v1

    .line 179
    invoke-virtual {v1}, Ljava/lang/Class;->getSimpleName()Ljava/lang/String;

    .line 180
    .line 181
    .line 182
    move-result-object v1

    .line 183
    const-string v2, "Editable keyboard %s failed to provide editor info for internal text field. Falling back to external field info."

    .line 184
    .line 185
    invoke-interface {v0, v2, v1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 186
    .line 187
    .line 188
    invoke-virtual {p0}, Lhec;->ab()Loki;

    .line 189
    .line 190
    .line 191
    move-result-object v0

    .line 192
    invoke-virtual {v0}, Loki;->n()Landroid/view/inputmethod/EditorInfo;

    .line 193
    .line 194
    .line 195
    move-result-object v0

    .line 196
    :cond_4
    iget-object v1, p0, Lhdy;->e:Lpnp;

    .line 197
    .line 198
    invoke-static {p1, p2}, Lhdy;->ad(Ljava/util/Map;Lojw;)Lwze;

    .line 199
    .line 200
    .line 201
    move-result-object p1

    .line 202
    invoke-interface {v1, v0, p1}, Lpnp;->e(Landroid/view/inputmethod/EditorInfo;Ljava/lang/Object;)V

    .line 203
    .line 204
    .line 205
    goto :goto_1

    .line 206
    :cond_5
    instance-of v0, v0, Lhee;

    .line 207
    .line 208
    if-eqz v0, :cond_6

    .line 209
    .line 210
    invoke-virtual {p0}, Lhec;->ab()Loki;

    .line 211
    .line 212
    .line 213
    move-result-object v0

    .line 214
    invoke-virtual {v0}, Loki;->L()V

    .line 215
    .line 216
    .line 217
    iget-object v0, p0, Lhdy;->e:Lpnp;

    .line 218
    .line 219
    check-cast v0, Lhee;

    .line 220
    .line 221
    iget-object v1, p0, Lhdy;->a:Ljava/lang/String;

    .line 222
    .line 223
    invoke-interface {v0, v1}, Lhee;->D(Ljava/lang/String;)V

    .line 224
    .line 225
    .line 226
    iget-object v0, p0, Lhdy;->e:Lpnp;

    .line 227
    .line 228
    invoke-virtual {p0}, Lhec;->ab()Loki;

    .line 229
    .line 230
    .line 231
    move-result-object v1

    .line 232
    invoke-virtual {v1}, Loki;->o()Landroid/view/inputmethod/EditorInfo;

    .line 233
    .line 234
    .line 235
    move-result-object v1

    .line 236
    invoke-static {p1, p2}, Lhdy;->ad(Ljava/util/Map;Lojw;)Lwze;

    .line 237
    .line 238
    .line 239
    move-result-object p1

    .line 240
    invoke-interface {v0, v1, p1}, Lpnp;->e(Landroid/view/inputmethod/EditorInfo;Ljava/lang/Object;)V

    .line 241
    .line 242
    .line 243
    goto :goto_1

    .line 244
    :cond_6
    invoke-virtual {p0}, Lhec;->ab()Loki;

    .line 245
    .line 246
    .line 247
    move-result-object v0

    .line 248
    invoke-virtual {v0}, Loki;->L()V

    .line 249
    .line 250
    .line 251
    iget-object v0, p0, Lhdy;->e:Lpnp;

    .line 252
    .line 253
    invoke-virtual {p0}, Lhec;->ab()Loki;

    .line 254
    .line 255
    .line 256
    move-result-object v1

    .line 257
    invoke-virtual {v1}, Loki;->o()Landroid/view/inputmethod/EditorInfo;

    .line 258
    .line 259
    .line 260
    move-result-object v1

    .line 261
    invoke-static {p1, p2}, Lhdy;->ad(Ljava/util/Map;Lojw;)Lwze;

    .line 262
    .line 263
    .line 264
    move-result-object p1

    .line 265
    invoke-interface {v0, v1, p1}, Lpnp;->e(Landroid/view/inputmethod/EditorInfo;Ljava/lang/Object;)V

    .line 266
    .line 267
    .line 268
    :goto_1
    invoke-virtual {p0}, Lhec;->U()V

    .line 269
    .line 270
    .line 271
    return-void
.end method

.method protected v()V
    .locals 1

    .line 1
    invoke-super {p0}, Lhec;->v()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    iput-object v0, p0, Lhdy;->a:Ljava/lang/String;

    .line 6
    .line 7
    sget-object p0, Lqna;->a:Lqpc;

    .line 8
    .line 9
    invoke-static {p0}, Lqpg;->h(Lqpc;)Z

    .line 10
    .line 11
    .line 12
    return-void
.end method

.method public y()V
    .locals 2

    .line 1
    invoke-super {p0}, Lhec;->y()V

    .line 2
    .line 3
    .line 4
    invoke-static {}, Lpgm;->c()Lpfx;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    if-eqz v0, :cond_0

    .line 9
    .line 10
    invoke-virtual {v0}, Lpfx;->i()Ljava/lang/CharSequence;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    invoke-interface {v0}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 15
    .line 16
    .line 17
    move-result-object v0

    .line 18
    iput-object v0, p0, Lhdy;->a:Ljava/lang/String;

    .line 19
    .line 20
    :cond_0
    invoke-virtual {p0}, Lhec;->ab()Loki;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    const/4 v0, 0x0

    .line 25
    const/4 v1, 0x0

    .line 26
    invoke-virtual {p0, v0, v1}, Loki;->an(Lpfs;Z)V

    .line 27
    .line 28
    .line 29
    return-void
.end method

.method public final declared-synchronized z(Ljava/util/Map;Lojw;)V
    .locals 3

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    invoke-virtual {p0}, Lhec;->X()Z

    .line 3
    .line 4
    .line 5
    move-result v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 6
    if-nez v0, :cond_0

    .line 7
    .line 8
    monitor-exit p0

    .line 9
    goto :goto_3

    .line 10
    :cond_0
    :try_start_1
    invoke-virtual {p0}, Lhec;->ab()Loki;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    const-string v1, "Expected in UI thread, but not."

    .line 15
    .line 16
    invoke-static {v1}, Lpjh;->aC(Ljava/lang/String;)V

    .line 17
    .line 18
    .line 19
    iget-object v0, v0, Loki;->n:Lokc;

    .line 20
    .line 21
    iget-object v1, v0, Lokc;->i:Loki;

    .line 22
    .line 23
    if-nez v1, :cond_1

    .line 24
    .line 25
    iget-object v0, v0, Lokc;->j:Loki;

    .line 26
    .line 27
    goto :goto_0

    .line 28
    :cond_1
    iget-object v0, v0, Lokc;->h:Loki;

    .line 29
    .line 30
    :goto_0
    const/4 v1, 0x0

    .line 31
    if-eqz v0, :cond_2

    .line 32
    .line 33
    invoke-virtual {v0}, Loki;->au()Z

    .line 34
    .line 35
    .line 36
    move-result v2

    .line 37
    if-eqz v2, :cond_2

    .line 38
    .line 39
    invoke-virtual {v0}, Loki;->t()Lokn;

    .line 40
    .line 41
    .line 42
    move-result-object v0

    .line 43
    goto :goto_1

    .line 44
    :cond_2
    move-object v0, v1

    .line 45
    :goto_1
    if-eqz p1, :cond_3

    .line 46
    .line 47
    invoke-interface {p1}, Ljava/util/Map;->isEmpty()Z

    .line 48
    .line 49
    .line 50
    move-result v2

    .line 51
    if-nez v2, :cond_3

    .line 52
    .line 53
    const-string v0, "query"

    .line 54
    .line 55
    invoke-interface {p1, v0}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 56
    .line 57
    .line 58
    move-result-object v0

    .line 59
    move-object v1, v0

    .line 60
    check-cast v1, Ljava/lang/String;

    .line 61
    .line 62
    goto :goto_2

    .line 63
    :cond_3
    instance-of v2, v0, Lhdy;

    .line 64
    .line 65
    if-eqz v2, :cond_4

    .line 66
    .line 67
    check-cast v0, Lhdy;

    .line 68
    .line 69
    iget-boolean v2, v0, Lhec;->k:Z

    .line 70
    .line 71
    if-eqz v2, :cond_4

    .line 72
    .line 73
    iget-object v1, v0, Lhdy;->a:Ljava/lang/String;

    .line 74
    .line 75
    :cond_4
    :goto_2
    iput-object v1, p0, Lhdy;->a:Ljava/lang/String;

    .line 76
    .line 77
    invoke-super {p0, p1, p2}, Lhec;->z(Ljava/util/Map;Lojw;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 78
    .line 79
    .line 80
    monitor-exit p0

    .line 81
    :goto_3
    return-void

    .line 82
    :goto_4
    :try_start_2
    monitor-exit p0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 83
    throw p1

    .line 84
    :catchall_0
    move-exception p1

    .line 85
    goto :goto_4
.end method
