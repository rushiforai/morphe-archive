.class public final Ltdl;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Labub;


# instance fields
.field private final synthetic $cid:I

.field private final a:Labug;

.field private final b:Labug;

.field private final c:Labug;

.field private final d:Labug;

.field private final e:Labug;

.field private final f:Labug;


# direct methods
.method public constructor <init>(Labug;Labug;Labug;Labug;Labug;Labug;I)V
    .locals 0

    .line 1
    iput p7, p0, Ltdl;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Ltdl;->a:Labug;

    .line 7
    .line 8
    iput-object p2, p0, Ltdl;->b:Labug;

    .line 9
    .line 10
    iput-object p3, p0, Ltdl;->c:Labug;

    .line 11
    .line 12
    iput-object p4, p0, Ltdl;->d:Labug;

    .line 13
    .line 14
    iput-object p5, p0, Ltdl;->e:Labug;

    .line 15
    .line 16
    iput-object p6, p0, Ltdl;->f:Labug;

    .line 17
    .line 18
    return-void
.end method

.method public constructor <init>(Labug;Labug;Labug;Labug;Labug;Labug;I[B)V
    .locals 0

    .line 19
    iput p7, p0, Ltdl;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Ltdl;->b:Labug;

    iput-object p2, p0, Ltdl;->c:Labug;

    iput-object p3, p0, Ltdl;->a:Labug;

    iput-object p4, p0, Ltdl;->d:Labug;

    iput-object p5, p0, Ltdl;->e:Labug;

    iput-object p6, p0, Ltdl;->f:Labug;

    return-void
.end method

.method public constructor <init>(Labug;Labug;Labug;Labug;Labug;Labug;I[C)V
    .locals 0

    .line 20
    iput p7, p0, Ltdl;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Ltdl;->e:Labug;

    iput-object p2, p0, Ltdl;->d:Labug;

    iput-object p3, p0, Ltdl;->c:Labug;

    iput-object p4, p0, Ltdl;->f:Labug;

    iput-object p5, p0, Ltdl;->b:Labug;

    iput-object p6, p0, Ltdl;->a:Labug;

    return-void
.end method

.method public constructor <init>(Labug;Labug;Labug;Labug;Labug;Labug;I[I)V
    .locals 0

    .line 21
    iput p7, p0, Ltdl;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Ltdl;->f:Labug;

    iput-object p2, p0, Ltdl;->e:Labug;

    iput-object p3, p0, Ltdl;->d:Labug;

    iput-object p4, p0, Ltdl;->a:Labug;

    iput-object p5, p0, Ltdl;->b:Labug;

    iput-object p6, p0, Ltdl;->c:Labug;

    return-void
.end method

.method public constructor <init>(Labug;Labug;Labug;Labug;Labug;Labug;I[S)V
    .locals 0

    .line 22
    iput p7, p0, Ltdl;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Ltdl;->d:Labug;

    iput-object p2, p0, Ltdl;->f:Labug;

    iput-object p3, p0, Ltdl;->c:Labug;

    iput-object p4, p0, Ltdl;->e:Labug;

    iput-object p5, p0, Ltdl;->a:Labug;

    iput-object p6, p0, Ltdl;->b:Labug;

    return-void
.end method

.method public constructor <init>(Labug;Labug;Labug;Labug;Labug;Labug;I[Z)V
    .locals 0

    .line 23
    iput p7, p0, Ltdl;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Ltdl;->e:Labug;

    iput-object p2, p0, Ltdl;->b:Labug;

    iput-object p3, p0, Ltdl;->d:Labug;

    iput-object p4, p0, Ltdl;->a:Labug;

    iput-object p5, p0, Ltdl;->f:Labug;

    iput-object p6, p0, Ltdl;->c:Labug;

    return-void
.end method


# virtual methods
.method public final synthetic get()Ljava/lang/Object;
    .locals 14

    .line 1
    iget v0, p0, Ltdl;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_4

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    if-eq v0, v1, :cond_3

    .line 7
    .line 8
    const/4 v1, 0x2

    .line 9
    if-eq v0, v1, :cond_2

    .line 10
    .line 11
    const/4 v1, 0x3

    .line 12
    if-eq v0, v1, :cond_1

    .line 13
    .line 14
    iget-object v6, p0, Ltdl;->c:Labug;

    .line 15
    .line 16
    const/4 v1, 0x4

    .line 17
    if-eq v0, v1, :cond_0

    .line 18
    .line 19
    iget-object v5, p0, Ltdl;->f:Labug;

    .line 20
    .line 21
    iget-object v4, p0, Ltdl;->d:Labug;

    .line 22
    .line 23
    iget-object v3, p0, Ltdl;->b:Labug;

    .line 24
    .line 25
    new-instance v1, Lvet;

    .line 26
    .line 27
    iget-object v2, p0, Ltdl;->e:Labug;

    .line 28
    .line 29
    invoke-direct/range {v1 .. v6}, Lvet;-><init>(Lactd;Lactd;Lactd;Lactd;Lactd;)V

    .line 30
    .line 31
    .line 32
    return-object v1

    .line 33
    :cond_0
    iget-object v0, p0, Ltdl;->e:Labug;

    .line 34
    .line 35
    check-cast v0, Luch;

    .line 36
    .line 37
    invoke-virtual {v0}, Luch;->a()Landroid/content/Context;

    .line 38
    .line 39
    .line 40
    move-result-object v9

    .line 41
    invoke-interface {v6}, Labug;->get()Ljava/lang/Object;

    .line 42
    .line 43
    .line 44
    move-result-object v0

    .line 45
    move-object v13, v0

    .line 46
    check-cast v13, Lucn;

    .line 47
    .line 48
    iget-object v12, p0, Ltdl;->b:Labug;

    .line 49
    .line 50
    iget-object v11, p0, Ltdl;->a:Labug;

    .line 51
    .line 52
    iget-object v10, p0, Ltdl;->d:Labug;

    .line 53
    .line 54
    new-instance v7, Luzu;

    .line 55
    .line 56
    iget-object v8, p0, Ltdl;->f:Labug;

    .line 57
    .line 58
    invoke-direct/range {v7 .. v13}, Luzu;-><init>(Lactd;Landroid/content/Context;Lactd;Lactd;Lactd;Lucn;)V

    .line 59
    .line 60
    .line 61
    move-object v1, v7

    .line 62
    return-object v1

    .line 63
    :cond_1
    iget-object v0, p0, Ltdl;->f:Labug;

    .line 64
    .line 65
    iget-object v1, p0, Ltdl;->d:Labug;

    .line 66
    .line 67
    invoke-interface {v1}, Labug;->get()Ljava/lang/Object;

    .line 68
    .line 69
    .line 70
    move-result-object v1

    .line 71
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 72
    .line 73
    .line 74
    move-result-object v0

    .line 75
    move-object v4, v0

    .line 76
    check-cast v4, Lycf;

    .line 77
    .line 78
    iget-object v0, p0, Ltdl;->c:Labug;

    .line 79
    .line 80
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 81
    .line 82
    .line 83
    move-result-object v0

    .line 84
    move-object v5, v0

    .line 85
    check-cast v5, Ljava/util/Random;

    .line 86
    .line 87
    new-instance v2, Lvon;

    .line 88
    .line 89
    move-object v3, v1

    .line 90
    check-cast v3, Lutt;

    .line 91
    .line 92
    iget-object v8, p0, Ltdl;->b:Labug;

    .line 93
    .line 94
    iget-object v7, p0, Ltdl;->a:Labug;

    .line 95
    .line 96
    iget-object v6, p0, Ltdl;->e:Labug;

    .line 97
    .line 98
    invoke-direct/range {v2 .. v8}, Lvon;-><init>(Lutt;Lycf;Ljava/util/Random;Lactd;Lactd;Lactd;)V

    .line 99
    .line 100
    .line 101
    move-object v1, v2

    .line 102
    return-object v1

    .line 103
    :cond_2
    iget-object v0, p0, Ltdl;->e:Labug;

    .line 104
    .line 105
    check-cast v0, Luch;

    .line 106
    .line 107
    invoke-virtual {v0}, Luch;->a()Landroid/content/Context;

    .line 108
    .line 109
    .line 110
    iget-object v0, p0, Ltdl;->d:Labug;

    .line 111
    .line 112
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 113
    .line 114
    .line 115
    move-result-object v0

    .line 116
    check-cast v0, Lucg;

    .line 117
    .line 118
    iget-object v1, p0, Ltdl;->c:Labug;

    .line 119
    .line 120
    invoke-interface {v1}, Labug;->get()Ljava/lang/Object;

    .line 121
    .line 122
    .line 123
    move-result-object v1

    .line 124
    check-cast v1, Lvki;

    .line 125
    .line 126
    iget-object v1, p0, Ltdl;->f:Labug;

    .line 127
    .line 128
    invoke-interface {v1}, Labug;->get()Ljava/lang/Object;

    .line 129
    .line 130
    .line 131
    move-result-object v1

    .line 132
    check-cast v1, Lvow;

    .line 133
    .line 134
    iget-object v2, p0, Ltdl;->b:Labug;

    .line 135
    .line 136
    invoke-interface {v2}, Labug;->get()Ljava/lang/Object;

    .line 137
    .line 138
    .line 139
    move-result-object v2

    .line 140
    check-cast v2, Ljava/util/concurrent/Executor;

    .line 141
    .line 142
    iget-object p0, p0, Ltdl;->a:Labug;

    .line 143
    .line 144
    invoke-interface {p0}, Labug;->get()Ljava/lang/Object;

    .line 145
    .line 146
    .line 147
    move-result-object p0

    .line 148
    check-cast p0, Ltxg;

    .line 149
    .line 150
    new-instance p0, Lubm;

    .line 151
    .line 152
    invoke-direct {p0, v0, v1, v2}, Lubm;-><init>(Lucg;Lvow;Ljava/util/concurrent/Executor;)V

    .line 153
    .line 154
    .line 155
    move-object v1, p0

    .line 156
    goto :goto_1

    .line 157
    :cond_3
    iget-object v0, p0, Ltdl;->b:Labug;

    .line 158
    .line 159
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 160
    .line 161
    .line 162
    move-result-object v0

    .line 163
    move-object v1, v0

    .line 164
    check-cast v1, Lsoj;

    .line 165
    .line 166
    iget-object v0, p0, Ltdl;->a:Labug;

    .line 167
    .line 168
    iget-object v2, p0, Ltdl;->c:Labug;

    .line 169
    .line 170
    check-cast v2, Leue;

    .line 171
    .line 172
    invoke-virtual {v2}, Leue;->a()Lj$/util/Optional;

    .line 173
    .line 174
    .line 175
    move-result-object v2

    .line 176
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 177
    .line 178
    .line 179
    move-result-object v0

    .line 180
    move-object v3, v0

    .line 181
    check-cast v3, Ltdy;

    .line 182
    .line 183
    iget-object v0, p0, Ltdl;->f:Labug;

    .line 184
    .line 185
    iget-object v4, p0, Ltdl;->e:Labug;

    .line 186
    .line 187
    iget-object p0, p0, Ltdl;->d:Labug;

    .line 188
    .line 189
    check-cast p0, Lspj;

    .line 190
    .line 191
    invoke-virtual {p0}, Lspj;->a()Lsl;

    .line 192
    .line 193
    .line 194
    move-result-object p0

    .line 195
    check-cast v4, Ltjj;

    .line 196
    .line 197
    invoke-virtual {v4}, Ltjj;->a()Lvon;

    .line 198
    .line 199
    .line 200
    move-result-object v5

    .line 201
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 202
    .line 203
    .line 204
    move-result-object v0

    .line 205
    move-object v6, v0

    .line 206
    check-cast v6, Lwcx;

    .line 207
    .line 208
    new-instance v0, Lsoi;

    .line 209
    .line 210
    move-object v4, p0

    .line 211
    invoke-direct/range {v0 .. v6}, Lsoi;-><init>(Lsoj;Lj$/util/Optional;Ltdy;Lsl;Lvon;Lwcx;)V

    .line 212
    .line 213
    .line 214
    goto :goto_0

    .line 215
    :cond_4
    iget-object v0, p0, Ltdl;->a:Labug;

    .line 216
    .line 217
    check-cast v0, Luch;

    .line 218
    .line 219
    invoke-virtual {v0}, Luch;->a()Landroid/content/Context;

    .line 220
    .line 221
    .line 222
    move-result-object v1

    .line 223
    iget-object v0, p0, Ltdl;->b:Labug;

    .line 224
    .line 225
    check-cast v0, Ltdg;

    .line 226
    .line 227
    invoke-virtual {v0}, Ltdg;->a()Ltdf;

    .line 228
    .line 229
    .line 230
    move-result-object v2

    .line 231
    iget-object v0, p0, Ltdl;->c:Labug;

    .line 232
    .line 233
    check-cast v0, Ltdt;

    .line 234
    .line 235
    invoke-virtual {v0}, Ltdt;->a()Ltds;

    .line 236
    .line 237
    .line 238
    move-result-object v3

    .line 239
    iget-object v0, p0, Ltdl;->d:Labug;

    .line 240
    .line 241
    check-cast v0, Labui;

    .line 242
    .line 243
    invoke-virtual {v0}, Labui;->a()Ljava/util/Set;

    .line 244
    .line 245
    .line 246
    move-result-object v4

    .line 247
    iget-object v0, p0, Ltdl;->e:Labug;

    .line 248
    .line 249
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 250
    .line 251
    .line 252
    move-result-object v0

    .line 253
    move-object v5, v0

    .line 254
    check-cast v5, Ltjc;

    .line 255
    .line 256
    iget-object p0, p0, Ltdl;->f:Labug;

    .line 257
    .line 258
    invoke-interface {p0}, Labug;->get()Ljava/lang/Object;

    .line 259
    .line 260
    .line 261
    move-result-object p0

    .line 262
    move-object v6, p0

    .line 263
    check-cast v6, Ladci;

    .line 264
    .line 265
    new-instance v0, Ltdk;

    .line 266
    .line 267
    invoke-direct/range {v0 .. v6}, Ltdk;-><init>(Landroid/content/Context;Ltdf;Ltds;Ljava/util/Set;Ltjc;Ladci;)V

    .line 268
    .line 269
    .line 270
    :goto_0
    move-object v1, v0

    .line 271
    :goto_1
    return-object v1
.end method
