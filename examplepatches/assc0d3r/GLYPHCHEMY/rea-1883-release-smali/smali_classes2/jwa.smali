.class public final synthetic Ljwa;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/concurrent/Callable;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:I

.field public final synthetic b:Lorm;

.field public final synthetic c:Landroid/content/Context;

.field public final synthetic d:Ljava/lang/Object;

.field public final synthetic e:Ljava/lang/Object;

.field public final synthetic f:Ljava/lang/Object;

.field public final synthetic g:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljwc;Lorm;ILorm;Landroid/content/Context;Lkbf;Ljava/lang/String;I)V
    .locals 0

    .line 1
    iput p8, p0, Ljwa;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Ljwa;->d:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Ljwa;->e:Ljava/lang/Object;

    .line 9
    .line 10
    iput p3, p0, Ljwa;->a:I

    .line 11
    .line 12
    iput-object p4, p0, Ljwa;->b:Lorm;

    .line 13
    .line 14
    iput-object p5, p0, Ljwa;->c:Landroid/content/Context;

    .line 15
    .line 16
    iput-object p6, p0, Ljwa;->f:Ljava/lang/Object;

    .line 17
    .line 18
    iput-object p7, p0, Ljwa;->g:Ljava/lang/Object;

    .line 19
    .line 20
    return-void
.end method

.method public synthetic constructor <init>(Ljwc;Lorm;Lorm;Landroid/content/Context;Lkbf;ILandroid/view/inputmethod/EditorInfo;I)V
    .locals 0

    .line 21
    iput p8, p0, Ljwa;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Ljwa;->f:Ljava/lang/Object;

    iput-object p2, p0, Ljwa;->b:Lorm;

    iput-object p3, p0, Ljwa;->g:Ljava/lang/Object;

    iput-object p4, p0, Ljwa;->c:Landroid/content/Context;

    iput-object p5, p0, Ljwa;->e:Ljava/lang/Object;

    iput p6, p0, Ljwa;->a:I

    iput-object p7, p0, Ljwa;->d:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final call()Ljava/lang/Object;
    .locals 15

    .line 1
    iget v0, p0, Ljwa;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    iget-object v0, p0, Ljwa;->b:Lorm;

    .line 7
    .line 8
    sget-object v7, Lxed;->a:Lwyx;

    .line 9
    .line 10
    invoke-virtual {v0, v7}, Lorm;->z(Ljava/lang/Object;)Ljava/lang/Object;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    check-cast v0, Lwyx;

    .line 15
    .line 16
    iget-object v2, p0, Ljwa;->g:Ljava/lang/Object;

    .line 17
    .line 18
    check-cast v2, Lorm;

    .line 19
    .line 20
    invoke-virtual {v2, v7}, Lorm;->z(Ljava/lang/Object;)Ljava/lang/Object;

    .line 21
    .line 22
    .line 23
    move-result-object v2

    .line 24
    move-object v6, v2

    .line 25
    check-cast v6, Ljava/util/List;

    .line 26
    .line 27
    invoke-static {v0}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 28
    .line 29
    .line 30
    move-result-object v0

    .line 31
    new-instance v2, Ljqh;

    .line 32
    .line 33
    const/16 v3, 0xf

    .line 34
    .line 35
    invoke-direct {v2, v3}, Ljqh;-><init>(I)V

    .line 36
    .line 37
    .line 38
    invoke-interface {v0, v2}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 39
    .line 40
    .line 41
    move-result-object v0

    .line 42
    sget-object v2, Lwwd;->a:Lj$/util/stream/Collector;

    .line 43
    .line 44
    invoke-interface {v0, v2}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 45
    .line 46
    .line 47
    move-result-object v0

    .line 48
    move-object v11, v0

    .line 49
    check-cast v11, Lwyx;

    .line 50
    .line 51
    new-instance v14, Ljvu;

    .line 52
    .line 53
    iget v0, p0, Ljwa;->a:I

    .line 54
    .line 55
    invoke-direct {v14, v0, v1, v1}, Ljvu;-><init>(IZZ)V

    .line 56
    .line 57
    .line 58
    iget-object v5, p0, Ljwa;->e:Ljava/lang/Object;

    .line 59
    .line 60
    iget-object v3, p0, Ljwa;->c:Landroid/content/Context;

    .line 61
    .line 62
    iget-object v0, p0, Ljwa;->f:Ljava/lang/Object;

    .line 63
    .line 64
    move-object v2, v0

    .line 65
    check-cast v2, Ljwc;

    .line 66
    .line 67
    const-string v12, ""

    .line 68
    .line 69
    const/4 v13, 0x2

    .line 70
    move-object v8, v2

    .line 71
    move-object v9, v3

    .line 72
    move-object v10, v5

    .line 73
    invoke-virtual/range {v8 .. v14}, Ljwc;->q(Landroid/content/Context;Lkbf;Lwyx;Ljava/lang/String;ILjvu;)Lj$/util/Optional;

    .line 74
    .line 75
    .line 76
    move-result-object v0

    .line 77
    new-instance v8, Ljwf;

    .line 78
    .line 79
    invoke-virtual {v0}, Lj$/util/Optional;->isEmpty()Z

    .line 80
    .line 81
    .line 82
    move-result v1

    .line 83
    invoke-direct {v8, v1}, Ljwf;-><init>(Z)V

    .line 84
    .line 85
    .line 86
    iget-object p0, p0, Ljwa;->d:Ljava/lang/Object;

    .line 87
    .line 88
    move-object v4, p0

    .line 89
    check-cast v4, Landroid/view/inputmethod/EditorInfo;

    .line 90
    .line 91
    invoke-virtual/range {v2 .. v8}, Ljwc;->r(Landroid/content/Context;Landroid/view/inputmethod/EditorInfo;Lkbf;Ljava/util/List;Ljava/util/List;Ljwf;)Lj$/util/Optional;

    .line 92
    .line 93
    .line 94
    move-result-object p0

    .line 95
    const v1, 0x7f1403af

    .line 96
    .line 97
    .line 98
    invoke-virtual {v3, v1}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 99
    .line 100
    .line 101
    move-result-object v1

    .line 102
    invoke-static {v5, v0, p0, v1}, Ljwc;->b(Lkbf;Lj$/util/Optional;Lj$/util/Optional;Ljava/lang/String;)Lwyx;

    .line 103
    .line 104
    .line 105
    move-result-object p0

    .line 106
    return-object p0

    .line 107
    :cond_0
    iget-object v0, p0, Ljwa;->e:Ljava/lang/Object;

    .line 108
    .line 109
    sget-object v2, Lxed;->a:Lwyx;

    .line 110
    .line 111
    check-cast v0, Lorm;

    .line 112
    .line 113
    invoke-virtual {v0, v2}, Lorm;->z(Ljava/lang/Object;)Ljava/lang/Object;

    .line 114
    .line 115
    .line 116
    move-result-object v0

    .line 117
    check-cast v0, Lwyx;

    .line 118
    .line 119
    iget-object v3, p0, Ljwa;->d:Ljava/lang/Object;

    .line 120
    .line 121
    iget v4, p0, Ljwa;->a:I

    .line 122
    .line 123
    move-object v5, v3

    .line 124
    check-cast v5, Ljwc;

    .line 125
    .line 126
    invoke-virtual {v5, v0, v4}, Ljwc;->a(Lwyx;I)Lwyx;

    .line 127
    .line 128
    .line 129
    move-result-object v0

    .line 130
    new-instance v3, Lwys;

    .line 131
    .line 132
    const/4 v6, 0x4

    .line 133
    invoke-direct {v3, v6}, Lwym;-><init>(I)V

    .line 134
    .line 135
    .line 136
    iget-object v6, p0, Ljwa;->b:Lorm;

    .line 137
    .line 138
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 139
    .line 140
    .line 141
    move-result-object v7

    .line 142
    invoke-virtual {v6, v7}, Lorm;->z(Ljava/lang/Object;)Ljava/lang/Object;

    .line 143
    .line 144
    .line 145
    move-result-object v6

    .line 146
    move-object v12, v6

    .line 147
    check-cast v12, Lj$/util/Optional;

    .line 148
    .line 149
    invoke-virtual {v0}, Lwyx;->isEmpty()Z

    .line 150
    .line 151
    .line 152
    move-result v6

    .line 153
    if-eqz v6, :cond_1

    .line 154
    .line 155
    invoke-virtual {v12}, Lj$/util/Optional;->isPresent()Z

    .line 156
    .line 157
    .line 158
    move-result v0

    .line 159
    if-eqz v0, :cond_2

    .line 160
    .line 161
    sget-object v0, Ljvk;->a:Ljvk;

    .line 162
    .line 163
    invoke-static {v0}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 164
    .line 165
    .line 166
    move-result-object v2

    .line 167
    goto :goto_0

    .line 168
    :cond_1
    invoke-static {v0}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 169
    .line 170
    .line 171
    move-result-object v0

    .line 172
    new-instance v2, Ljqh;

    .line 173
    .line 174
    const/16 v7, 0xe

    .line 175
    .line 176
    invoke-direct {v2, v7}, Ljqh;-><init>(I)V

    .line 177
    .line 178
    .line 179
    invoke-interface {v0, v2}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 180
    .line 181
    .line 182
    move-result-object v0

    .line 183
    sget-object v2, Lwwd;->a:Lj$/util/stream/Collector;

    .line 184
    .line 185
    invoke-interface {v0, v2}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 186
    .line 187
    .line 188
    move-result-object v0

    .line 189
    move-object v2, v0

    .line 190
    check-cast v2, Lwyx;

    .line 191
    .line 192
    :cond_2
    :goto_0
    move-object v8, v2

    .line 193
    iget-object v0, p0, Ljwa;->g:Ljava/lang/Object;

    .line 194
    .line 195
    iget-object v7, p0, Ljwa;->f:Ljava/lang/Object;

    .line 196
    .line 197
    iget-object p0, p0, Ljwa;->c:Landroid/content/Context;

    .line 198
    .line 199
    xor-int/2addr v6, v1

    .line 200
    new-instance v11, Ljvu;

    .line 201
    .line 202
    invoke-direct {v11, v4, v1, v6}, Ljvu;-><init>(IZZ)V

    .line 203
    .line 204
    .line 205
    move-object v9, v0

    .line 206
    check-cast v9, Ljava/lang/String;

    .line 207
    .line 208
    const/4 v10, 0x2

    .line 209
    move-object v6, p0

    .line 210
    invoke-virtual/range {v5 .. v11}, Ljwc;->q(Landroid/content/Context;Lkbf;Lwyx;Ljava/lang/String;ILjvu;)Lj$/util/Optional;

    .line 211
    .line 212
    .line 213
    move-result-object p0

    .line 214
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 215
    .line 216
    .line 217
    new-instance v0, Liqz;

    .line 218
    .line 219
    const/4 v2, 0x5

    .line 220
    invoke-direct {v0, v3, v2}, Liqz;-><init>(Ljava/lang/Object;I)V

    .line 221
    .line 222
    .line 223
    invoke-virtual {p0}, Lj$/util/Optional;->isPresent()Z

    .line 224
    .line 225
    .line 226
    move-result v4

    .line 227
    if-ne v1, v4, :cond_3

    .line 228
    .line 229
    invoke-virtual {p0}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 230
    .line 231
    .line 232
    move-result-object p0

    .line 233
    iget-object v0, v0, Liqz;->a:Ljava/lang/Object;

    .line 234
    .line 235
    check-cast v0, Lwys;

    .line 236
    .line 237
    invoke-virtual {v0, p0}, Lwys;->h(Ljava/lang/Object;)V

    .line 238
    .line 239
    .line 240
    :cond_3
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 241
    .line 242
    .line 243
    new-instance p0, Liqz;

    .line 244
    .line 245
    invoke-direct {p0, v3, v2}, Liqz;-><init>(Ljava/lang/Object;I)V

    .line 246
    .line 247
    .line 248
    invoke-virtual {v12}, Lj$/util/Optional;->isPresent()Z

    .line 249
    .line 250
    .line 251
    move-result v0

    .line 252
    if-ne v1, v0, :cond_4

    .line 253
    .line 254
    invoke-virtual {v12}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 255
    .line 256
    .line 257
    move-result-object v0

    .line 258
    iget-object p0, p0, Liqz;->a:Ljava/lang/Object;

    .line 259
    .line 260
    check-cast v0, Lkbi;

    .line 261
    .line 262
    check-cast p0, Lwys;

    .line 263
    .line 264
    invoke-virtual {p0, v0}, Lwys;->h(Ljava/lang/Object;)V

    .line 265
    .line 266
    .line 267
    :cond_4
    invoke-virtual {v3}, Lwys;->g()Lwyx;

    .line 268
    .line 269
    .line 270
    move-result-object p0

    .line 271
    return-object p0
.end method
