.class public final synthetic Lhrc;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lhsn;I[C)V
    .locals 0

    .line 1
    iput p2, p0, Lhrc;->$cid:I

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lhrc;->a:Ljava/lang/Object;

    .line 7
    .line 8
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 12
    iput p2, p0, Lhrc;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lhrc;->a:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final run()V
    .locals 5

    .line 1
    iget v0, p0, Lhrc;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    const/4 v2, 0x0

    .line 5
    packed-switch v0, :pswitch_data_0

    .line 6
    .line 7
    .line 8
    iget-object p0, p0, Lhrc;->a:Ljava/lang/Object;

    .line 9
    .line 10
    check-cast p0, Lhtz;

    .line 11
    .line 12
    iget-object v0, p0, Lhtz;->h:Lrmo;

    .line 13
    .line 14
    if-eqz v0, :cond_3

    .line 15
    .line 16
    iget-boolean v0, v0, Lrmo;->q:Z

    .line 17
    .line 18
    if-eqz v0, :cond_3

    .line 19
    .line 20
    invoke-virtual {p0}, Lhtz;->c()V

    .line 21
    .line 22
    .line 23
    return-void

    .line 24
    :pswitch_0
    iget-object p0, p0, Lhrc;->a:Ljava/lang/Object;

    .line 25
    .line 26
    check-cast p0, Lhtw;

    .line 27
    .line 28
    iput-boolean v2, p0, Lhtw;->e:Z

    .line 29
    .line 30
    invoke-virtual {p0}, Lhtw;->l()V

    .line 31
    .line 32
    .line 33
    return-void

    .line 34
    :pswitch_1
    iget-object p0, p0, Lhrc;->a:Ljava/lang/Object;

    .line 35
    .line 36
    check-cast p0, Lhtw;

    .line 37
    .line 38
    iput-boolean v1, p0, Lhtw;->e:Z

    .line 39
    .line 40
    invoke-virtual {p0}, Lhtw;->l()V

    .line 41
    .line 42
    .line 43
    return-void

    .line 44
    :pswitch_2
    iget-object p0, p0, Lhrc;->a:Ljava/lang/Object;

    .line 45
    .line 46
    check-cast p0, Lhtw;

    .line 47
    .line 48
    invoke-virtual {p0}, Lhtw;->l()V

    .line 49
    .line 50
    .line 51
    return-void

    .line 52
    :pswitch_3
    iget-object p0, p0, Lhrc;->a:Ljava/lang/Object;

    .line 53
    .line 54
    check-cast p0, Lhtw;

    .line 55
    .line 56
    iput-boolean v2, p0, Lhtw;->d:Z

    .line 57
    .line 58
    invoke-virtual {p0}, Lhtw;->l()V

    .line 59
    .line 60
    .line 61
    return-void

    .line 62
    :pswitch_4
    iget-object p0, p0, Lhrc;->a:Ljava/lang/Object;

    .line 63
    .line 64
    check-cast p0, Lhtw;

    .line 65
    .line 66
    iput-boolean v1, p0, Lhtw;->d:Z

    .line 67
    .line 68
    invoke-virtual {p0}, Lhtw;->l()V

    .line 69
    .line 70
    .line 71
    return-void

    .line 72
    :pswitch_5
    iget-object p0, p0, Lhrc;->a:Ljava/lang/Object;

    .line 73
    .line 74
    check-cast p0, Lhtw;

    .line 75
    .line 76
    invoke-virtual {p0}, Lhtw;->a()Landroid/content/Context;

    .line 77
    .line 78
    .line 79
    move-result-object v0

    .line 80
    if-nez v0, :cond_0

    .line 81
    .line 82
    iget-object v0, p0, Lhtw;->a:Landroid/content/Context;

    .line 83
    .line 84
    :cond_0
    invoke-static {v0}, Lhvd;->c(Landroid/content/Context;)V

    .line 85
    .line 86
    .line 87
    return-void

    .line 88
    :pswitch_6
    iget-object p0, p0, Lhrc;->a:Ljava/lang/Object;

    .line 89
    .line 90
    check-cast p0, Lhtu;

    .line 91
    .line 92
    iput-boolean v1, p0, Lhtu;->f:Z

    .line 93
    .line 94
    invoke-virtual {p0}, Lhtu;->c()V

    .line 95
    .line 96
    .line 97
    return-void

    .line 98
    :pswitch_7
    iget-object p0, p0, Lhrc;->a:Ljava/lang/Object;

    .line 99
    .line 100
    check-cast p0, Landroid/animation/ValueAnimator;

    .line 101
    .line 102
    invoke-virtual {p0}, Landroid/animation/ValueAnimator;->start()V

    .line 103
    .line 104
    .line 105
    return-void

    .line 106
    :pswitch_8
    iget-object p0, p0, Lhrc;->a:Ljava/lang/Object;

    .line 107
    .line 108
    check-cast p0, Lbvz;

    .line 109
    .line 110
    invoke-virtual {p0}, Lbvz;->j()V

    .line 111
    .line 112
    .line 113
    return-void

    .line 114
    :pswitch_9
    iget-object p0, p0, Lhrc;->a:Ljava/lang/Object;

    .line 115
    .line 116
    check-cast p0, Lhtt;

    .line 117
    .line 118
    invoke-virtual {p0}, Lhtt;->F()V

    .line 119
    .line 120
    .line 121
    return-void

    .line 122
    :pswitch_a
    iget-object p0, p0, Lhrc;->a:Ljava/lang/Object;

    .line 123
    .line 124
    check-cast p0, Lhtt;

    .line 125
    .line 126
    iput-boolean v1, p0, Lhtt;->q:Z

    .line 127
    .line 128
    invoke-virtual {p0}, Lhtt;->F()V

    .line 129
    .line 130
    .line 131
    return-void

    .line 132
    :pswitch_b
    iget-object p0, p0, Lhrc;->a:Ljava/lang/Object;

    .line 133
    .line 134
    check-cast p0, Lhsn;

    .line 135
    .line 136
    invoke-virtual {p0}, Lhsn;->p()V

    .line 137
    .line 138
    .line 139
    return-void

    .line 140
    :pswitch_c
    iget-object v0, p0, Lhrc;->a:Ljava/lang/Object;

    .line 141
    .line 142
    check-cast v0, Lhsn;

    .line 143
    .line 144
    iget-object v1, v0, Lhsn;->w:Landroid/support/v7/widget/RecyclerView;

    .line 145
    .line 146
    if-eqz v1, :cond_4

    .line 147
    .line 148
    iget-boolean v3, v0, Lhsn;->V:Z

    .line 149
    .line 150
    if-nez v3, :cond_4

    .line 151
    .line 152
    iget-object v3, v0, Lhsn;->J:Lhtf;

    .line 153
    .line 154
    if-eqz v3, :cond_1

    .line 155
    .line 156
    iget-boolean v3, v3, Lhtf;->d:Z

    .line 157
    .line 158
    if-nez v3, :cond_4

    .line 159
    .line 160
    :cond_1
    iget-object v3, v0, Lhsn;->l:Lhsm;

    .line 161
    .line 162
    sget-object v4, Lhsm;->a:Lhsm;

    .line 163
    .line 164
    if-ne v3, v4, :cond_2

    .line 165
    .line 166
    iget-boolean v3, v0, Lhsn;->W:Z

    .line 167
    .line 168
    if-eqz v3, :cond_2

    .line 169
    .line 170
    iput-boolean v2, v0, Lhsn;->W:Z

    .line 171
    .line 172
    const-wide/16 v2, 0x32

    .line 173
    .line 174
    invoke-virtual {v1, p0, v2, v3}, Landroid/support/v7/widget/RecyclerView;->postDelayed(Ljava/lang/Runnable;J)Z

    .line 175
    .line 176
    .line 177
    goto :goto_0

    .line 178
    :cond_2
    invoke-virtual {v1, v2}, Landroid/support/v7/widget/RecyclerView;->im(I)Lku;

    .line 179
    .line 180
    .line 181
    move-result-object p0

    .line 182
    invoke-virtual {v0, p0}, Lhsn;->i(Lku;)V

    .line 183
    .line 184
    .line 185
    goto :goto_0

    .line 186
    :pswitch_d
    iget-object p0, p0, Lhrc;->a:Ljava/lang/Object;

    .line 187
    .line 188
    check-cast p0, Lhsn;

    .line 189
    .line 190
    iput-boolean v2, p0, Lhsn;->S:Z

    .line 191
    .line 192
    goto :goto_0

    .line 193
    :pswitch_e
    iget-object p0, p0, Lhrc;->a:Ljava/lang/Object;

    .line 194
    .line 195
    check-cast p0, Lhsn;

    .line 196
    .line 197
    iget-object p0, p0, Lhsn;->G:Lhrk;

    .line 198
    .line 199
    if-eqz p0, :cond_4

    .line 200
    .line 201
    invoke-virtual {p0}, Ljx;->gO()V

    .line 202
    .line 203
    .line 204
    goto :goto_0

    .line 205
    :pswitch_f
    iget-object p0, p0, Lhrc;->a:Ljava/lang/Object;

    .line 206
    .line 207
    check-cast p0, Lhsa;

    .line 208
    .line 209
    invoke-virtual {p0}, Lhsa;->d()V

    .line 210
    .line 211
    .line 212
    goto :goto_0

    .line 213
    :pswitch_10
    iget-object p0, p0, Lhrc;->a:Ljava/lang/Object;

    .line 214
    .line 215
    check-cast p0, Lhsa;

    .line 216
    .line 217
    iget-object p0, p0, Lhsa;->d:Lhrf;

    .line 218
    .line 219
    if-eqz p0, :cond_4

    .line 220
    .line 221
    invoke-virtual {p0}, Ljx;->gO()V

    .line 222
    .line 223
    .line 224
    goto :goto_0

    .line 225
    :pswitch_11
    iget-object p0, p0, Lhrc;->a:Ljava/lang/Object;

    .line 226
    .line 227
    check-cast p0, Lhrk;

    .line 228
    .line 229
    iget-object v0, p0, Lhrk;->n:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 230
    .line 231
    invoke-virtual {v0, v1}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 232
    .line 233
    .line 234
    iget-object v0, p0, Lhrk;->l:Landroid/support/v7/widget/RecyclerView;

    .line 235
    .line 236
    iget-object p0, p0, Lhrk;->f:Lhrn;

    .line 237
    .line 238
    invoke-virtual {p0, v0}, Lhrn;->b(Landroid/view/View;)V

    .line 239
    .line 240
    .line 241
    goto :goto_0

    .line 242
    :pswitch_12
    iget-object p0, p0, Lhrc;->a:Ljava/lang/Object;

    .line 243
    .line 244
    check-cast p0, Lhre;

    .line 245
    .line 246
    invoke-virtual {p0, v2}, Lhre;->M(Z)V

    .line 247
    .line 248
    .line 249
    iget-object p0, p0, Lhre;->E:Lhrf;

    .line 250
    .line 251
    iput-boolean v2, p0, Lhrf;->q:Z

    .line 252
    .line 253
    goto :goto_0

    .line 254
    :pswitch_13
    iget-object p0, p0, Lhrc;->a:Ljava/lang/Object;

    .line 255
    .line 256
    check-cast p0, Lhre;

    .line 257
    .line 258
    invoke-virtual {p0, v2}, Lhre;->M(Z)V

    .line 259
    .line 260
    .line 261
    goto :goto_0

    .line 262
    :cond_3
    iget-object v0, p0, Lhtz;->b:Lhve;

    .line 263
    .line 264
    invoke-virtual {p0}, Lhtz;->g()Z

    .line 265
    .line 266
    .line 267
    move-result p0

    .line 268
    invoke-virtual {v0, p0}, Lhve;->a(Z)V

    .line 269
    .line 270
    .line 271
    :cond_4
    :goto_0
    return-void

    .line 272
    nop

    .line 273
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_13
        :pswitch_12
        :pswitch_11
        :pswitch_10
        :pswitch_f
        :pswitch_e
        :pswitch_d
        :pswitch_c
        :pswitch_b
        :pswitch_a
        :pswitch_9
        :pswitch_8
        :pswitch_7
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method
