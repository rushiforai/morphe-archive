.class public final synthetic Lhnv;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/function/Consumer;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Lgqk;Ljava/util/List;I)V
    .locals 0

    .line 1
    iput p3, p0, Lhnv;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lhnv;->b:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Lhnv;->a:Ljava/lang/Object;

    .line 9
    .line 10
    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I)V
    .locals 0

    .line 11
    iput p3, p0, Lhnv;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lhnv;->a:Ljava/lang/Object;

    iput-object p2, p0, Lhnv;->b:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final accept(Ljava/lang/Object;)V
    .locals 13

    .line 1
    iget v0, p0, Lhnv;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const/16 v2, 0xd

    .line 5
    .line 6
    const/4 v3, 0x1

    .line 7
    if-eqz v0, :cond_2

    .line 8
    .line 9
    const/4 v4, 0x2

    .line 10
    if-eq v0, v3, :cond_1

    .line 11
    .line 12
    iget-object v1, p0, Lhnv;->b:Ljava/lang/Object;

    .line 13
    .line 14
    if-eq v0, v4, :cond_0

    .line 15
    .line 16
    check-cast v1, Lhpq;

    .line 17
    .line 18
    iget-object v0, v1, Lhpq;->a:Ljava/lang/String;

    .line 19
    .line 20
    iget v0, v1, Lhpq;->f:I

    .line 21
    .line 22
    check-cast p1, Lozf;

    .line 23
    .line 24
    iget-object p0, p0, Lhnv;->a:Ljava/lang/Object;

    .line 25
    .line 26
    invoke-interface {p0}, Lhwf;->ac()V

    .line 27
    .line 28
    .line 29
    return-void

    .line 30
    :cond_0
    check-cast v1, Lhpq;

    .line 31
    .line 32
    iget-object v0, v1, Lhpq;->a:Ljava/lang/String;

    .line 33
    .line 34
    iget v0, v1, Lhpq;->f:I

    .line 35
    .line 36
    check-cast p1, Lozf;

    .line 37
    .line 38
    iget-object p0, p0, Lhnv;->a:Ljava/lang/Object;

    .line 39
    .line 40
    invoke-interface {p0}, Lhwf;->ac()V

    .line 41
    .line 42
    .line 43
    return-void

    .line 44
    :cond_1
    move-object v8, p1

    .line 45
    check-cast v8, Lgkc;

    .line 46
    .line 47
    iget-object p1, p0, Lhnv;->a:Ljava/lang/Object;

    .line 48
    .line 49
    invoke-interface {p1, v8}, Ljava/util/List;->indexOf(Ljava/lang/Object;)I

    .line 50
    .line 51
    .line 52
    move-result v0

    .line 53
    invoke-interface {p1, v8}, Ljava/util/List;->remove(Ljava/lang/Object;)Z

    .line 54
    .line 55
    .line 56
    invoke-virtual {v8}, Lgkc;->h()Lozf;

    .line 57
    .line 58
    .line 59
    move-result-object v3

    .line 60
    iget-object v3, v3, Lozf;->j:Landroid/net/Uri;

    .line 61
    .line 62
    invoke-static {v3}, Lhah;->r(Landroid/net/Uri;)Lhah;

    .line 63
    .line 64
    .line 65
    move-result-object v3

    .line 66
    iget-object v5, v3, Lhah;->d:Ljava/lang/String;

    .line 67
    .line 68
    iget v3, v3, Lhah;->e:I

    .line 69
    .line 70
    invoke-static {p1}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 71
    .line 72
    .line 73
    move-result-object p1

    .line 74
    invoke-static {p1}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 75
    .line 76
    .line 77
    move-result-object p1

    .line 78
    new-instance v6, Lgja;

    .line 79
    .line 80
    const/4 v7, 0x7

    .line 81
    invoke-direct {v6, v7}, Lgja;-><init>(I)V

    .line 82
    .line 83
    .line 84
    invoke-interface {p1, v6}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 85
    .line 86
    .line 87
    move-result-object p1

    .line 88
    sget-object v6, Lwwd;->b:Lj$/util/stream/Collector;

    .line 89
    .line 90
    invoke-interface {p1, v6}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 91
    .line 92
    .line 93
    move-result-object p1

    .line 94
    move-object v7, p1

    .line 95
    check-cast v7, Lxaf;

    .line 96
    .line 97
    iget-object p0, p0, Lhnv;->b:Ljava/lang/Object;

    .line 98
    .line 99
    move-object p1, p0

    .line 100
    check-cast p1, Lgqk;

    .line 101
    .line 102
    iget-object v6, p1, Lgqk;->w:Lmmr;

    .line 103
    .line 104
    iget-object v9, v6, Lmmr;->c:Ljava/lang/Object;

    .line 105
    .line 106
    new-instance v10, Lnvp;

    .line 107
    .line 108
    sget-object v11, Ljas;->y:Lomh;

    .line 109
    .line 110
    invoke-interface {v11}, Lomh;->g()Ljava/lang/Object;

    .line 111
    .line 112
    .line 113
    move-result-object v11

    .line 114
    check-cast v11, Ljava/lang/Double;

    .line 115
    .line 116
    invoke-virtual {v11}, Ljava/lang/Double;->floatValue()F

    .line 117
    .line 118
    .line 119
    move-result v11

    .line 120
    sget-object v12, Lnvs;->b:Lnvs;

    .line 121
    .line 122
    invoke-direct {v10, v1, v3, v11, v12}, Lnvp;-><init>(IIFLnvs;)V

    .line 123
    .line 124
    .line 125
    invoke-interface {v9, v5, v10}, Lnvt;->b(Ljava/lang/String;Lnvp;)Lorm;

    .line 126
    .line 127
    .line 128
    move-result-object v1

    .line 129
    invoke-static {v1}, Lorm;->i(Lycb;)Lorm;

    .line 130
    .line 131
    .line 132
    move-result-object v1

    .line 133
    new-instance v5, Lgql;

    .line 134
    .line 135
    const/4 v9, 0x0

    .line 136
    const/4 v10, 0x0

    .line 137
    invoke-direct/range {v5 .. v10}, Lgql;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[S)V

    .line 138
    .line 139
    .line 140
    iget-object v3, v6, Lmmr;->d:Ljava/lang/Object;

    .line 141
    .line 142
    invoke-virtual {v1, v5, v3}, Lorm;->s(Lwqz;Ljava/util/concurrent/Executor;)Lorm;

    .line 143
    .line 144
    .line 145
    move-result-object v1

    .line 146
    iput-object v1, p1, Lgqk;->t:Lorm;

    .line 147
    .line 148
    iget-object v1, p1, Lgqk;->t:Lorm;

    .line 149
    .line 150
    new-instance v3, Lorv;

    .line 151
    .line 152
    invoke-direct {v3}, Lorv;-><init>()V

    .line 153
    .line 154
    .line 155
    new-instance v5, Lezn;

    .line 156
    .line 157
    invoke-direct {v5, p0, v0, v4}, Lezn;-><init>(Ljava/lang/Object;II)V

    .line 158
    .line 159
    .line 160
    invoke-virtual {v3, v5}, Lorv;->d(Ljava/util/function/Consumer;)V

    .line 161
    .line 162
    .line 163
    new-instance p0, Lffk;

    .line 164
    .line 165
    invoke-direct {p0, v2}, Lffk;-><init>(I)V

    .line 166
    .line 167
    .line 168
    invoke-virtual {v3, p0}, Lorv;->c(Ljava/util/function/Consumer;)V

    .line 169
    .line 170
    .line 171
    iget-object p0, p1, Lgqk;->g:Lgzw;

    .line 172
    .line 173
    iput-object p0, v3, Lorv;->b:Lcdh;

    .line 174
    .line 175
    sget-object p0, Lnqi;->a:Lnqi;

    .line 176
    .line 177
    iput-object p0, v3, Lorv;->a:Ljava/util/concurrent/Executor;

    .line 178
    .line 179
    invoke-virtual {v3}, Lorv;->a()Lorh;

    .line 180
    .line 181
    .line 182
    move-result-object p0

    .line 183
    invoke-virtual {v1, p0}, Lorm;->E(Lorh;)V

    .line 184
    .line 185
    .line 186
    goto :goto_0

    .line 187
    :cond_2
    check-cast p1, Lcom/google/android/apps/inputmethod/libs/japanese/keyboard/widget/MonolithicCandidatesRecyclerView;

    .line 188
    .line 189
    new-instance v7, Lfue;

    .line 190
    .line 191
    iget-object v0, p0, Lhnv;->b:Ljava/lang/Object;

    .line 192
    .line 193
    const/16 v4, 0xb

    .line 194
    .line 195
    invoke-direct {v7, v0, v4}, Lfue;-><init>(Ljava/lang/Object;I)V

    .line 196
    .line 197
    .line 198
    new-instance v8, Lfue;

    .line 199
    .line 200
    const/16 v4, 0xc

    .line 201
    .line 202
    invoke-direct {v8, v0, v4}, Lfue;-><init>(Ljava/lang/Object;I)V

    .line 203
    .line 204
    .line 205
    new-instance v9, Lfue;

    .line 206
    .line 207
    invoke-direct {v9, v0, v2}, Lfue;-><init>(Ljava/lang/Object;I)V

    .line 208
    .line 209
    .line 210
    iget-object v6, p1, Lcom/google/android/apps/inputmethod/libs/japanese/keyboard/widget/MonolithicCandidatesRecyclerView;->ae:Ltol;

    .line 211
    .line 212
    iget v2, p1, Lcom/google/android/apps/inputmethod/libs/japanese/keyboard/widget/MonolithicCandidatesRecyclerView;->ab:I

    .line 213
    .line 214
    int-to-float v2, v2

    .line 215
    new-instance v4, Lhom;

    .line 216
    .line 217
    iget v5, p1, Lcom/google/android/apps/inputmethod/libs/japanese/keyboard/widget/MonolithicCandidatesRecyclerView;->ac:F

    .line 218
    .line 219
    mul-float/2addr v2, v5

    .line 220
    float-to-int v2, v2

    .line 221
    invoke-static {v3, v2}, Ljava/lang/Math;->max(II)I

    .line 222
    .line 223
    .line 224
    move-result v10

    .line 225
    move-object v5, v0

    .line 226
    check-cast v5, Landroid/content/Context;

    .line 227
    .line 228
    invoke-direct/range {v4 .. v10}, Lhom;-><init>(Landroid/content/Context;Ltol;Lwsj;Lwsj;Lwsj;I)V

    .line 229
    .line 230
    .line 231
    iget-object p0, p0, Lhnv;->a:Ljava/lang/Object;

    .line 232
    .line 233
    check-cast p0, Lhob;

    .line 234
    .line 235
    iput-object v4, p0, Lhob;->b:Lhom;

    .line 236
    .line 237
    iget-object v0, p0, Lhob;->b:Lhom;

    .line 238
    .line 239
    invoke-virtual {p1, v0}, Landroid/support/v7/widget/RecyclerView;->af(Ljx;)V

    .line 240
    .line 241
    .line 242
    new-instance v0, Landroid/support/v7/widget/LinearLayoutManager;

    .line 243
    .line 244
    invoke-direct {v0, v1}, Landroid/support/v7/widget/LinearLayoutManager;-><init>(I)V

    .line 245
    .line 246
    .line 247
    invoke-virtual {p1, v0}, Landroid/support/v7/widget/RecyclerView;->ai(Lkd;)V

    .line 248
    .line 249
    .line 250
    new-instance v1, Lhnw;

    .line 251
    .line 252
    invoke-direct {v1, p0, v0}, Lhnw;-><init>(Lhob;Landroid/support/v7/widget/LinearLayoutManager;)V

    .line 253
    .line 254
    .line 255
    iput-object v1, p0, Lhob;->g:Ljz;

    .line 256
    .line 257
    iget-object p0, p0, Lhob;->g:Ljz;

    .line 258
    .line 259
    invoke-virtual {p1, p0}, Landroid/support/v7/widget/RecyclerView;->aC(Ljz;)V

    .line 260
    .line 261
    .line 262
    const/4 p0, 0x0

    .line 263
    invoke-virtual {p1, p0}, Landroid/support/v7/widget/RecyclerView;->ag(Lka;)V

    .line 264
    .line 265
    .line 266
    :goto_0
    return-void
.end method

.method public final synthetic andThen(Ljava/util/function/Consumer;)Ljava/util/function/Consumer;
    .locals 2

    .line 1
    iget v0, p0, Lhnv;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_2

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    if-eq v0, v1, :cond_1

    .line 7
    .line 8
    const/4 v1, 0x2

    .line 9
    if-eq v0, v1, :cond_0

    .line 10
    .line 11
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    goto :goto_0

    .line 16
    :cond_0
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    goto :goto_0

    .line 21
    :cond_1
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    goto :goto_0

    .line 26
    :cond_2
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    :goto_0
    return-object p0
.end method
