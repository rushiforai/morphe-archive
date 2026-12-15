.class public final Lrfz;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lqkk;
.implements Lmvw;


# instance fields
.field private a:Lmvx;

.field private b:Landroid/content/Context;

.field private c:Lomj;


# direct methods
.method public constructor <init>()V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method private static g(Ljava/lang/String;I)Lmuy;
    .locals 3

    .line 1
    invoke-static {}, Lmvd;->c()Lmuy;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-virtual {v0, p0}, Lmuy;->l(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    invoke-virtual {v0, p1}, Lmuy;->i(I)V

    .line 9
    .line 10
    .line 11
    const p0, 0x7f140506

    .line 12
    .line 13
    .line 14
    invoke-virtual {v0, p0}, Lmuy;->j(I)V

    .line 15
    .line 16
    .line 17
    invoke-virtual {v0, p0}, Lmuy;->h(I)V

    .line 18
    .line 19
    .line 20
    sget-object p0, Lrhi;->b:Lomh;

    .line 21
    .line 22
    invoke-interface {p0}, Lomh;->g()Ljava/lang/Object;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    check-cast p0, Ljava/lang/Boolean;

    .line 27
    .line 28
    invoke-virtual {p0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 29
    .line 30
    .line 31
    move-result p0

    .line 32
    if-eqz p0, :cond_0

    .line 33
    .line 34
    sget-object p0, Lrhi;->c:Lomh;

    .line 35
    .line 36
    invoke-interface {p0}, Lomh;->g()Ljava/lang/Object;

    .line 37
    .line 38
    .line 39
    move-result-object p0

    .line 40
    check-cast p0, Ljava/lang/Boolean;

    .line 41
    .line 42
    invoke-virtual {p0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 43
    .line 44
    .line 45
    move-result p0

    .line 46
    if-nez p0, :cond_1

    .line 47
    .line 48
    :cond_0
    const/16 p0, 0x25

    .line 49
    .line 50
    const/4 p1, 0x0

    .line 51
    filled-new-array {p0, p1}, [I

    .line 52
    .line 53
    .line 54
    move-result-object p0

    .line 55
    const p1, 0x7f140cf7

    .line 56
    .line 57
    .line 58
    const/16 v1, 0x320

    .line 59
    .line 60
    const/4 v2, 0x2

    .line 61
    invoke-virtual {v0, p1, v1, v2, p0}, Lmuy;->b(III[I)V

    .line 62
    .line 63
    .line 64
    :cond_1
    return-object v0
.end method

.method private final h()V
    .locals 16

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget-object v1, v0, Lrfz;->b:Landroid/content/Context;

    .line 4
    .line 5
    const v2, 0x7f1404b1

    .line 6
    .line 7
    .line 8
    invoke-virtual {v1, v2}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 9
    .line 10
    .line 11
    move-result-object v1

    .line 12
    const v2, 0x7f0804d3

    .line 13
    .line 14
    .line 15
    invoke-static {v1, v2}, Lrfz;->g(Ljava/lang/String;I)Lmuy;

    .line 16
    .line 17
    .line 18
    move-result-object v3

    .line 19
    invoke-virtual {v3}, Lmuy;->n()V

    .line 20
    .line 21
    .line 22
    sget-object v4, Lrfw;->e:Lomh;

    .line 23
    .line 24
    invoke-interface {v4}, Lomh;->g()Ljava/lang/Object;

    .line 25
    .line 26
    .line 27
    move-result-object v4

    .line 28
    check-cast v4, Ljava/lang/Boolean;

    .line 29
    .line 30
    invoke-virtual {v4}, Ljava/lang/Boolean;->booleanValue()Z

    .line 31
    .line 32
    .line 33
    move-result v4

    .line 34
    const/4 v5, 0x1

    .line 35
    xor-int/2addr v4, v5

    .line 36
    const-string v6, "not_close_more_access_points"

    .line 37
    .line 38
    invoke-static {v4}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 39
    .line 40
    .line 41
    move-result-object v4

    .line 42
    invoke-virtual {v3, v6, v4}, Lmuy;->c(Ljava/lang/String;Ljava/lang/Object;)V

    .line 43
    .line 44
    .line 45
    new-instance v4, Leux;

    .line 46
    .line 47
    const/16 v6, 0x9

    .line 48
    .line 49
    invoke-direct {v4, v6}, Leux;-><init>(I)V

    .line 50
    .line 51
    .line 52
    invoke-virtual {v3, v4}, Lmuy;->q(Ljava/lang/Runnable;)V

    .line 53
    .line 54
    .line 55
    invoke-virtual {v3}, Lmuy;->a()Lmvd;

    .line 56
    .line 57
    .line 58
    move-result-object v3

    .line 59
    invoke-static {v1, v2}, Lrfz;->g(Ljava/lang/String;I)Lmuy;

    .line 60
    .line 61
    .line 62
    move-result-object v4

    .line 63
    invoke-virtual {v4}, Lmuy;->n()V

    .line 64
    .line 65
    .line 66
    sget-object v6, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 67
    .line 68
    const-string v7, "disabled"

    .line 69
    .line 70
    invoke-virtual {v4, v7, v6}, Lmuy;->c(Ljava/lang/String;Ljava/lang/Object;)V

    .line 71
    .line 72
    .line 73
    const v6, 0x7f140cd1

    .line 74
    .line 75
    .line 76
    invoke-static {v6}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 77
    .line 78
    .line 79
    move-result-object v8

    .line 80
    const/16 v9, -0x275b

    .line 81
    .line 82
    invoke-virtual {v4, v9, v8}, Lmuy;->p(ILjava/lang/Object;)V

    .line 83
    .line 84
    .line 85
    invoke-virtual {v4, v6}, Lmuy;->g(I)V

    .line 86
    .line 87
    .line 88
    invoke-virtual {v4}, Lmuy;->a()Lmvd;

    .line 89
    .line 90
    .line 91
    move-result-object v4

    .line 92
    invoke-static {v1, v2}, Lrfz;->g(Ljava/lang/String;I)Lmuy;

    .line 93
    .line 94
    .line 95
    move-result-object v2

    .line 96
    invoke-virtual {v2}, Lmuy;->n()V

    .line 97
    .line 98
    .line 99
    const v10, 0x7f140506

    .line 100
    .line 101
    .line 102
    invoke-virtual {v2, v10}, Lmuy;->k(I)V

    .line 103
    .line 104
    .line 105
    invoke-virtual {v2}, Lmuy;->a()Lmvd;

    .line 106
    .line 107
    .line 108
    move-result-object v2

    .line 109
    new-instance v11, Lmvh;

    .line 110
    .line 111
    const/4 v12, 0x0

    .line 112
    filled-new-array {v12}, [I

    .line 113
    .line 114
    .line 115
    move-result-object v12

    .line 116
    new-instance v13, Llhc;

    .line 117
    .line 118
    const/4 v14, 0x0

    .line 119
    invoke-direct {v13, v14}, Llhc;-><init>([B)V

    .line 120
    .line 121
    .line 122
    const/4 v15, 0x2

    .line 123
    invoke-virtual {v13, v15, v3}, Llhc;->i(ILmvd;)V

    .line 124
    .line 125
    .line 126
    const/4 v3, 0x4

    .line 127
    invoke-virtual {v13, v3, v4}, Llhc;->i(ILmvd;)V

    .line 128
    .line 129
    .line 130
    const/4 v4, 0x6

    .line 131
    invoke-virtual {v13, v4, v2}, Llhc;->i(ILmvd;)V

    .line 132
    .line 133
    .line 134
    invoke-direct {v11, v12, v1, v13}, Lmvh;-><init>([ILjava/lang/String;Llhc;)V

    .line 135
    .line 136
    .line 137
    iget-object v1, v0, Lrfz;->b:Landroid/content/Context;

    .line 138
    .line 139
    const v2, 0x7f1404dc

    .line 140
    .line 141
    .line 142
    invoke-virtual {v1, v2}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 143
    .line 144
    .line 145
    move-result-object v1

    .line 146
    const v2, 0x7f0804d6

    .line 147
    .line 148
    .line 149
    invoke-static {v1, v2}, Lrfz;->g(Ljava/lang/String;I)Lmuy;

    .line 150
    .line 151
    .line 152
    move-result-object v12

    .line 153
    new-instance v13, Leux;

    .line 154
    .line 155
    const/16 v5, 0x8

    .line 156
    .line 157
    invoke-direct {v13, v5}, Leux;-><init>(I)V

    .line 158
    .line 159
    .line 160
    invoke-virtual {v12, v13}, Lmuy;->q(Ljava/lang/Runnable;)V

    .line 161
    .line 162
    .line 163
    invoke-virtual {v12}, Lmuy;->a()Lmvd;

    .line 164
    .line 165
    .line 166
    move-result-object v5

    .line 167
    invoke-static {v1, v2}, Lrfz;->g(Ljava/lang/String;I)Lmuy;

    .line 168
    .line 169
    .line 170
    move-result-object v12

    .line 171
    sget-object v13, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 172
    .line 173
    invoke-virtual {v12, v7, v13}, Lmuy;->c(Ljava/lang/String;Ljava/lang/Object;)V

    .line 174
    .line 175
    .line 176
    invoke-virtual {v12, v9, v8}, Lmuy;->p(ILjava/lang/Object;)V

    .line 177
    .line 178
    .line 179
    invoke-virtual {v12, v6}, Lmuy;->g(I)V

    .line 180
    .line 181
    .line 182
    invoke-virtual {v12}, Lmuy;->a()Lmvd;

    .line 183
    .line 184
    .line 185
    move-result-object v6

    .line 186
    invoke-static {v1, v2}, Lrfz;->g(Ljava/lang/String;I)Lmuy;

    .line 187
    .line 188
    .line 189
    move-result-object v2

    .line 190
    invoke-virtual {v2, v10}, Lmuy;->k(I)V

    .line 191
    .line 192
    .line 193
    invoke-virtual {v2}, Lmuy;->a()Lmvd;

    .line 194
    .line 195
    .line 196
    move-result-object v2

    .line 197
    new-instance v7, Lmvh;

    .line 198
    .line 199
    const v8, 0x7f0b2a6b

    .line 200
    .line 201
    .line 202
    const v9, 0x7f0b2924

    .line 203
    .line 204
    .line 205
    filled-new-array {v8, v9}, [I

    .line 206
    .line 207
    .line 208
    move-result-object v8

    .line 209
    new-instance v9, Llhc;

    .line 210
    .line 211
    invoke-direct {v9, v14}, Llhc;-><init>([B)V

    .line 212
    .line 213
    .line 214
    invoke-virtual {v9, v15, v5}, Llhc;->i(ILmvd;)V

    .line 215
    .line 216
    .line 217
    invoke-virtual {v9, v3, v6}, Llhc;->i(ILmvd;)V

    .line 218
    .line 219
    .line 220
    invoke-virtual {v9, v4, v2}, Llhc;->i(ILmvd;)V

    .line 221
    .line 222
    .line 223
    invoke-direct {v7, v8, v1, v9}, Lmvh;-><init>([ILjava/lang/String;Llhc;)V

    .line 224
    .line 225
    .line 226
    new-instance v1, Lmvx;

    .line 227
    .line 228
    invoke-static {v11, v7}, Lwyx;->r(Ljava/lang/Object;Ljava/lang/Object;)Lwyx;

    .line 229
    .line 230
    .line 231
    move-result-object v2

    .line 232
    const/4 v3, 0x1

    .line 233
    invoke-direct {v1, v2, v0, v3}, Lmvx;-><init>(Lwyx;Lmvw;Z)V

    .line 234
    .line 235
    .line 236
    iput-object v1, v0, Lrfz;->a:Lmvx;

    .line 237
    .line 238
    return-void
.end method


# virtual methods
.method public final synthetic a()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method

.method public final d()Z
    .locals 1

    .line 1
    sget-object p0, Lrfw;->a:Lomh;

    .line 2
    .line 3
    invoke-interface {p0}, Lomh;->g()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Ljava/lang/Boolean;

    .line 8
    .line 9
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    if-nez v0, :cond_0

    .line 14
    .line 15
    invoke-interface {p0}, Lomh;->a()I

    .line 16
    .line 17
    .line 18
    move-result p0

    .line 19
    const/4 v0, 0x2

    .line 20
    if-ne p0, v0, :cond_0

    .line 21
    .line 22
    const/4 p0, 0x1

    .line 23
    goto :goto_0

    .line 24
    :cond_0
    const/4 p0, 0x0

    .line 25
    :goto_0
    return p0
.end method

.method public final dump(Landroid/util/Printer;Z)V
    .locals 0

    .line 1
    iget-object p0, p0, Lrfz;->a:Lmvx;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0, p1, p2}, Lmvx;->dump(Landroid/util/Printer;Z)V

    .line 6
    .line 7
    .line 8
    :cond_0
    return-void
.end method

.method public final synthetic dump(Loby;Landroid/util/Printer;Z)V
    .locals 0

    const/4 p1, 0x0

    .line 9
    invoke-interface {p0, p2, p1}, Lobz;->dump(Landroid/util/Printer;Z)V

    return-void
.end method

.method public final e()V
    .locals 1

    .line 1
    iget-object v0, p0, Lrfz;->a:Lmvx;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0}, Lmvx;->a()V

    .line 6
    .line 7
    .line 8
    :cond_0
    invoke-direct {p0}, Lrfz;->h()V

    .line 9
    .line 10
    .line 11
    iget-object p0, p0, Lrfz;->a:Lmvx;

    .line 12
    .line 13
    if-eqz p0, :cond_1

    .line 14
    .line 15
    invoke-virtual {p0}, Lmvx;->d()V

    .line 16
    .line 17
    .line 18
    :cond_1
    return-void
.end method

.method public final gb(Landroid/content/Context;Lqkv;)V
    .locals 1

    .line 1
    const-string p2, "SettingsActivityAccessPointProviderModule.onCreate"

    .line 2
    .line 3
    invoke-static {p2}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    iput-object p1, p0, Lrfz;->b:Landroid/content/Context;

    .line 7
    .line 8
    invoke-direct {p0}, Lrfz;->h()V

    .line 9
    .line 10
    .line 11
    new-instance p1, Lrfy;

    .line 12
    .line 13
    invoke-direct {p1, p0}, Lrfy;-><init>(Lrfz;)V

    .line 14
    .line 15
    .line 16
    iput-object p1, p0, Lrfz;->c:Lomj;

    .line 17
    .line 18
    const/4 p0, 0x3

    .line 19
    new-array p0, p0, [Lomh;

    .line 20
    .line 21
    sget-object p2, Lrhi;->b:Lomh;

    .line 22
    .line 23
    const/4 v0, 0x0

    .line 24
    aput-object p2, p0, v0

    .line 25
    .line 26
    sget-object p2, Lrhi;->c:Lomh;

    .line 27
    .line 28
    const/4 v0, 0x1

    .line 29
    aput-object p2, p0, v0

    .line 30
    .line 31
    sget-object p2, Lrfw;->e:Lomh;

    .line 32
    .line 33
    const/4 v0, 0x2

    .line 34
    aput-object p2, p0, v0

    .line 35
    .line 36
    sget-object p2, Lomk;->a:Lomh;

    .line 37
    .line 38
    sget-object p2, Lomq;->a:Lomq;

    .line 39
    .line 40
    invoke-virtual {p2, p1, p0}, Lomq;->o(Lomj;[Lomh;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 41
    .line 42
    .line 43
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 44
    .line 45
    .line 46
    return-void

    .line 47
    :catchall_0
    move-exception p0

    .line 48
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 49
    .line 50
    .line 51
    throw p0
.end method

.method public final gc()V
    .locals 1

    .line 1
    const-string v0, "SettingsActivityAccessPointProviderModule.onDestroy"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    iget-object v0, p0, Lrfz;->c:Lomj;

    .line 7
    .line 8
    if-eqz v0, :cond_0

    .line 9
    .line 10
    invoke-static {v0}, Lomk;->l(Lomj;)V

    .line 11
    .line 12
    .line 13
    :cond_0
    iget-object v0, p0, Lrfz;->a:Lmvx;

    .line 14
    .line 15
    if-eqz v0, :cond_1

    .line 16
    .line 17
    invoke-virtual {v0}, Lmvx;->a()V

    .line 18
    .line 19
    .line 20
    const/4 v0, 0x0

    .line 21
    iput-object v0, p0, Lrfz;->a:Lmvx;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 22
    .line 23
    :cond_1
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 24
    .line 25
    .line 26
    return-void

    .line 27
    :catchall_0
    move-exception p0

    .line 28
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 29
    .line 30
    .line 31
    throw p0
.end method

.method public final getDumpableTag()Ljava/lang/String;
    .locals 0

    .line 1
    const-string p0, "SettingsActivityAccessPointProviderModule"

    .line 2
    .line 3
    return-object p0
.end method

.method public final gi(Landroid/view/inputmethod/EditorInfo;Landroid/view/inputmethod/EditorInfo;)Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method

.method public final synthetic gj()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method

.method public final synthetic supportDumpOnWorkerThread()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method
