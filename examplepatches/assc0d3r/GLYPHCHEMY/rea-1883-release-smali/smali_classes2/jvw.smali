.class public final synthetic Ljvw;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyag;


# instance fields
.field public final synthetic a:Ljwc;

.field public final synthetic b:Lorm;

.field public final synthetic c:I

.field public final synthetic d:Lorm;

.field public final synthetic e:Lorm;

.field public final synthetic f:Landroid/content/Context;

.field public final synthetic g:Landroid/view/inputmethod/EditorInfo;

.field public final synthetic h:Lkbf;


# direct methods
.method public synthetic constructor <init>(Ljwc;Lorm;ILorm;Lorm;Landroid/content/Context;Landroid/view/inputmethod/EditorInfo;Lkbf;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Ljvw;->a:Ljwc;

    .line 5
    .line 6
    iput-object p2, p0, Ljvw;->b:Lorm;

    .line 7
    .line 8
    iput p3, p0, Ljvw;->c:I

    .line 9
    .line 10
    iput-object p4, p0, Ljvw;->d:Lorm;

    .line 11
    .line 12
    iput-object p5, p0, Ljvw;->e:Lorm;

    .line 13
    .line 14
    iput-object p6, p0, Ljvw;->f:Landroid/content/Context;

    .line 15
    .line 16
    iput-object p7, p0, Ljvw;->g:Landroid/view/inputmethod/EditorInfo;

    .line 17
    .line 18
    iput-object p8, p0, Ljvw;->h:Lkbf;

    .line 19
    .line 20
    return-void
.end method


# virtual methods
.method public final a()Lycb;
    .locals 12

    .line 1
    iget-object v0, p0, Ljvw;->b:Lorm;

    .line 2
    .line 3
    sget-object v1, Lxed;->a:Lwyx;

    .line 4
    .line 5
    invoke-virtual {v0, v1}, Lorm;->z(Ljava/lang/Object;)Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    check-cast v0, Lwyx;

    .line 10
    .line 11
    iget-object v2, p0, Ljvw;->a:Ljwc;

    .line 12
    .line 13
    iget v3, p0, Ljvw;->c:I

    .line 14
    .line 15
    invoke-virtual {v2, v0, v3}, Ljwc;->a(Lwyx;I)Lwyx;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    iget-object v4, p0, Ljvw;->d:Lorm;

    .line 20
    .line 21
    invoke-virtual {v4, v1}, Lorm;->z(Ljava/lang/Object;)Ljava/lang/Object;

    .line 22
    .line 23
    .line 24
    move-result-object v4

    .line 25
    move-object v9, v4

    .line 26
    check-cast v9, Ljava/util/List;

    .line 27
    .line 28
    iget-object v4, p0, Ljvw;->e:Lorm;

    .line 29
    .line 30
    invoke-virtual {v4, v1}, Lorm;->z(Ljava/lang/Object;)Ljava/lang/Object;

    .line 31
    .line 32
    .line 33
    move-result-object v4

    .line 34
    move-object v10, v4

    .line 35
    check-cast v10, Ljava/util/List;

    .line 36
    .line 37
    invoke-virtual {v0}, Lwyx;->isEmpty()Z

    .line 38
    .line 39
    .line 40
    move-result v4

    .line 41
    iget-object v6, p0, Ljvw;->f:Landroid/content/Context;

    .line 42
    .line 43
    move-object v11, v9

    .line 44
    iget-object v9, p0, Ljvw;->g:Landroid/view/inputmethod/EditorInfo;

    .line 45
    .line 46
    iget-object v5, p0, Ljvw;->h:Lkbf;

    .line 47
    .line 48
    const/4 p0, 0x1

    .line 49
    if-eqz v4, :cond_2

    .line 50
    .line 51
    invoke-interface {v11}, Ljava/util/List;->isEmpty()Z

    .line 52
    .line 53
    .line 54
    move-result v4

    .line 55
    if-eqz v4, :cond_2

    .line 56
    .line 57
    invoke-interface {v10}, Ljava/util/List;->isEmpty()Z

    .line 58
    .line 59
    .line 60
    move-result v4

    .line 61
    if-eqz v4, :cond_2

    .line 62
    .line 63
    const/4 v0, 0x2

    .line 64
    invoke-static {v0}, Lkvl;->Q(I)I

    .line 65
    .line 66
    .line 67
    move-result v8

    .line 68
    invoke-virtual {v2, v6, v9}, Ljwc;->c(Landroid/content/Context;Landroid/view/inputmethod/EditorInfo;)Z

    .line 69
    .line 70
    .line 71
    move-result v3

    .line 72
    if-eqz v3, :cond_0

    .line 73
    .line 74
    iget-object v3, v2, Ljwc;->d:Ljvn;

    .line 75
    .line 76
    invoke-virtual {v3, v8}, Ljvn;->a(I)Lwyx;

    .line 77
    .line 78
    .line 79
    move-result-object v3

    .line 80
    invoke-static {v3}, Lorm;->l(Ljava/lang/Object;)Lorm;

    .line 81
    .line 82
    .line 83
    move-result-object v3

    .line 84
    goto :goto_0

    .line 85
    :cond_0
    invoke-static {v1}, Lorm;->l(Ljava/lang/Object;)Lorm;

    .line 86
    .line 87
    .line 88
    move-result-object v3

    .line 89
    :goto_0
    move-object v4, v3

    .line 90
    invoke-static {v6, v9}, Ljwc;->o(Landroid/content/Context;Landroid/view/inputmethod/EditorInfo;)Z

    .line 91
    .line 92
    .line 93
    move-result v3

    .line 94
    if-eqz v3, :cond_1

    .line 95
    .line 96
    iget-object v1, v2, Ljwc;->m:Lnyp;

    .line 97
    .line 98
    invoke-static {}, Lhbp;->a()Lccz;

    .line 99
    .line 100
    .line 101
    invoke-static {}, Lroz;->f()Laalq;

    .line 102
    .line 103
    .line 104
    move-result-object v3

    .line 105
    invoke-virtual {v3}, Laalq;->g()Lroz;

    .line 106
    .line 107
    .line 108
    move-result-object v3

    .line 109
    iget-object v7, v1, Lnyp;->a:Ljava/lang/Object;

    .line 110
    .line 111
    check-cast v7, Lrpv;

    .line 112
    .line 113
    invoke-virtual {v7, v3}, Lrpv;->c(Lroz;)Lorm;

    .line 114
    .line 115
    .line 116
    move-result-object v3

    .line 117
    new-instance v7, Ljtz;

    .line 118
    .line 119
    const/16 v10, 0xd

    .line 120
    .line 121
    invoke-direct {v7, v10}, Ljtz;-><init>(I)V

    .line 122
    .line 123
    .line 124
    iget-object v1, v1, Lnyp;->b:Ljava/lang/Object;

    .line 125
    .line 126
    invoke-virtual {v3, v7, v1}, Lorm;->s(Lwqz;Ljava/util/concurrent/Executor;)Lorm;

    .line 127
    .line 128
    .line 129
    move-result-object v1

    .line 130
    new-instance v3, Ljfh;

    .line 131
    .line 132
    const/16 v7, 0x13

    .line 133
    .line 134
    invoke-direct {v3, v2, v7}, Ljfh;-><init>(Ljava/lang/Object;I)V

    .line 135
    .line 136
    .line 137
    iget-object v7, v2, Ljwc;->k:Lycf;

    .line 138
    .line 139
    invoke-virtual {v1, v3, v7}, Lorm;->s(Lwqz;Ljava/util/concurrent/Executor;)Lorm;

    .line 140
    .line 141
    .line 142
    move-result-object v1

    .line 143
    goto :goto_1

    .line 144
    :cond_1
    invoke-static {v1}, Lorm;->l(Ljava/lang/Object;)Lorm;

    .line 145
    .line 146
    .line 147
    move-result-object v1

    .line 148
    :goto_1
    new-array v0, v0, [Lycb;

    .line 149
    .line 150
    const/4 v3, 0x0

    .line 151
    aput-object v4, v0, v3

    .line 152
    .line 153
    aput-object v1, v0, p0

    .line 154
    .line 155
    invoke-static {v0}, Lorm;->L([Lycb;)Llut;

    .line 156
    .line 157
    .line 158
    move-result-object p0

    .line 159
    move-object v3, v2

    .line 160
    new-instance v2, Ljwa;

    .line 161
    .line 162
    const/4 v10, 0x1

    .line 163
    move-object v7, v5

    .line 164
    move-object v5, v1

    .line 165
    invoke-direct/range {v2 .. v10}, Ljwa;-><init>(Ljwc;Lorm;Lorm;Landroid/content/Context;Lkbf;ILandroid/view/inputmethod/EditorInfo;I)V

    .line 166
    .line 167
    .line 168
    sget-object v0, Lnqi;->b:Lnqi;

    .line 169
    .line 170
    invoke-virtual {p0, v2, v0}, Llut;->l(Ljava/util/concurrent/Callable;Ljava/util/concurrent/Executor;)Lorm;

    .line 171
    .line 172
    .line 173
    move-result-object p0

    .line 174
    goto :goto_2

    .line 175
    :cond_2
    move-object v4, v5

    .line 176
    invoke-static {v0}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 177
    .line 178
    .line 179
    move-result-object v0

    .line 180
    new-instance v1, Ljqh;

    .line 181
    .line 182
    const/16 v5, 0xa

    .line 183
    .line 184
    invoke-direct {v1, v5}, Ljqh;-><init>(I)V

    .line 185
    .line 186
    .line 187
    invoke-interface {v0, v1}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 188
    .line 189
    .line 190
    move-result-object v0

    .line 191
    sget-object v1, Lwwd;->a:Lj$/util/stream/Collector;

    .line 192
    .line 193
    invoke-interface {v0, v1}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 194
    .line 195
    .line 196
    move-result-object v0

    .line 197
    move-object v5, v0

    .line 198
    check-cast v5, Lwyx;

    .line 199
    .line 200
    new-instance v8, Ljvu;

    .line 201
    .line 202
    invoke-direct {v8, v3, p0, p0}, Ljvu;-><init>(IZZ)V

    .line 203
    .line 204
    .line 205
    move-object v3, v6

    .line 206
    const-string v6, ""

    .line 207
    .line 208
    const/4 v7, 0x2

    .line 209
    invoke-virtual/range {v2 .. v8}, Ljwc;->q(Landroid/content/Context;Lkbf;Lwyx;Ljava/lang/String;ILjvu;)Lj$/util/Optional;

    .line 210
    .line 211
    .line 212
    move-result-object p0

    .line 213
    new-instance v8, Ljwf;

    .line 214
    .line 215
    invoke-virtual {p0}, Lj$/util/Optional;->isEmpty()Z

    .line 216
    .line 217
    .line 218
    move-result v0

    .line 219
    invoke-direct {v8, v0}, Ljwf;-><init>(Z)V

    .line 220
    .line 221
    .line 222
    move-object v5, v4

    .line 223
    move-object v4, v9

    .line 224
    move-object v7, v10

    .line 225
    move-object v6, v11

    .line 226
    invoke-virtual/range {v2 .. v8}, Ljwc;->r(Landroid/content/Context;Landroid/view/inputmethod/EditorInfo;Lkbf;Ljava/util/List;Ljava/util/List;Ljwf;)Lj$/util/Optional;

    .line 227
    .line 228
    .line 229
    move-result-object v0

    .line 230
    move-object v4, v5

    .line 231
    const v1, 0x7f1404ff

    .line 232
    .line 233
    .line 234
    invoke-virtual {v3, v1}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 235
    .line 236
    .line 237
    move-result-object v1

    .line 238
    invoke-static {v4, p0, v0, v1}, Ljwc;->b(Lkbf;Lj$/util/Optional;Lj$/util/Optional;Ljava/lang/String;)Lwyx;

    .line 239
    .line 240
    .line 241
    move-result-object p0

    .line 242
    invoke-static {p0}, Lorm;->l(Ljava/lang/Object;)Lorm;

    .line 243
    .line 244
    .line 245
    move-result-object p0

    .line 246
    :goto_2
    return-object p0
.end method
