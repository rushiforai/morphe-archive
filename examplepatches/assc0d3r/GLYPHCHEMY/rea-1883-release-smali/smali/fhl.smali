.class public final synthetic Lfhl;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lomf;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Lfhl;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lfhl;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final flagUpdated(Lomh;)V
    .locals 2

    .line 1
    iget v0, p0, Lfhl;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    packed-switch v0, :pswitch_data_0

    .line 5
    .line 6
    .line 7
    iget-object p0, p0, Lfhl;->a:Ljava/lang/Object;

    .line 8
    .line 9
    check-cast p0, Lqip;

    .line 10
    .line 11
    invoke-virtual {p0}, Lqip;->h()V

    .line 12
    .line 13
    .line 14
    return-void

    .line 15
    :pswitch_0
    iget-object p0, p0, Lfhl;->a:Ljava/lang/Object;

    .line 16
    .line 17
    check-cast p0, Lpgw;

    .line 18
    .line 19
    invoke-virtual {p0}, Lpgw;->g()V

    .line 20
    .line 21
    .line 22
    return-void

    .line 23
    :pswitch_1
    iget-object p0, p0, Lfhl;->a:Ljava/lang/Object;

    .line 24
    .line 25
    check-cast p0, Lpdb;

    .line 26
    .line 27
    invoke-virtual {p0, p1}, Lpdb;->d(Lomh;)V

    .line 28
    .line 29
    .line 30
    return-void

    .line 31
    :pswitch_2
    iget-object p0, p0, Lfhl;->a:Ljava/lang/Object;

    .line 32
    .line 33
    check-cast p0, Lpdb;

    .line 34
    .line 35
    invoke-virtual {p0}, Lpdb;->c()V

    .line 36
    .line 37
    .line 38
    return-void

    .line 39
    :pswitch_3
    iget-object p0, p0, Lfhl;->a:Ljava/lang/Object;

    .line 40
    .line 41
    check-cast p0, Loqp;

    .line 42
    .line 43
    invoke-virtual {p0}, Loqp;->a()V

    .line 44
    .line 45
    .line 46
    return-void

    .line 47
    :pswitch_4
    iget-object p0, p0, Lfhl;->a:Ljava/lang/Object;

    .line 48
    .line 49
    check-cast p0, Loas;

    .line 50
    .line 51
    invoke-virtual {p0}, Loas;->c()V

    .line 52
    .line 53
    .line 54
    return-void

    .line 55
    :pswitch_5
    iget-object p0, p0, Lfhl;->a:Ljava/lang/Object;

    .line 56
    .line 57
    check-cast p0, Lnmh;

    .line 58
    .line 59
    invoke-virtual {p0}, Lnmh;->a()V

    .line 60
    .line 61
    .line 62
    return-void

    .line 63
    :pswitch_6
    iget-object p0, p0, Lfhl;->a:Ljava/lang/Object;

    .line 64
    .line 65
    check-cast p0, Lmxn;

    .line 66
    .line 67
    invoke-virtual {p0}, Lmxn;->a()V

    .line 68
    .line 69
    .line 70
    return-void

    .line 71
    :pswitch_7
    iget-object p0, p0, Lfhl;->a:Ljava/lang/Object;

    .line 72
    .line 73
    check-cast p0, Lmwx;

    .line 74
    .line 75
    invoke-virtual {p0}, Lmwx;->q()V

    .line 76
    .line 77
    .line 78
    return-void

    .line 79
    :pswitch_8
    iget-object p0, p0, Lfhl;->a:Ljava/lang/Object;

    .line 80
    .line 81
    check-cast p0, Lmtx;

    .line 82
    .line 83
    invoke-virtual {p0}, Lmtx;->hB()V

    .line 84
    .line 85
    .line 86
    iget-object p1, p0, Lmtx;->b:Ljava/util/Set;

    .line 87
    .line 88
    invoke-interface {p1}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 89
    .line 90
    .line 91
    move-result-object p1

    .line 92
    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 93
    .line 94
    .line 95
    move-result v0

    .line 96
    if-eqz v0, :cond_1

    .line 97
    .line 98
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 99
    .line 100
    .line 101
    move-result-object v0

    .line 102
    check-cast v0, Lmvd;

    .line 103
    .line 104
    invoke-virtual {p0, v0}, Lmtx;->hz(Lmvd;)V

    .line 105
    .line 106
    .line 107
    goto :goto_0

    .line 108
    :pswitch_9
    iget-object p0, p0, Lfhl;->a:Ljava/lang/Object;

    .line 109
    .line 110
    check-cast p0, Lkud;

    .line 111
    .line 112
    invoke-virtual {p0, p1}, Lkud;->f(Lomh;)V

    .line 113
    .line 114
    .line 115
    return-void

    .line 116
    :pswitch_a
    invoke-static {p1}, Lksv;->f(Lomh;)V

    .line 117
    .line 118
    .line 119
    return-void

    .line 120
    :pswitch_b
    iget-object p0, p0, Lfhl;->a:Ljava/lang/Object;

    .line 121
    .line 122
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/search/expressiveconcepts/BlocklistManager;

    .line 123
    .line 124
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/libs/search/expressiveconcepts/BlocklistManager;->e:Ljava/util/concurrent/atomic/AtomicReference;

    .line 125
    .line 126
    invoke-virtual {p0, v1}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 127
    .line 128
    .line 129
    goto :goto_1

    .line 130
    :pswitch_c
    iget-object p0, p0, Lfhl;->a:Ljava/lang/Object;

    .line 131
    .line 132
    check-cast p0, Ljdz;

    .line 133
    .line 134
    invoke-virtual {p0}, Ljdz;->a()V

    .line 135
    .line 136
    .line 137
    invoke-virtual {p0}, Ljdz;->d()V

    .line 138
    .line 139
    .line 140
    goto :goto_1

    .line 141
    :pswitch_d
    sget-object p1, Lhjp;->a:Lona;

    .line 142
    .line 143
    invoke-virtual {p1}, Lona;->l()Laayi;

    .line 144
    .line 145
    .line 146
    move-result-object p1

    .line 147
    check-cast p1, Labaq;

    .line 148
    .line 149
    iget-object p1, p1, Labaq;->b:Laaxu;

    .line 150
    .line 151
    invoke-static {p1}, Lhjo;->e(Ljava/util/List;)Lwyx;

    .line 152
    .line 153
    .line 154
    move-result-object p1

    .line 155
    iget-object p0, p0, Lfhl;->a:Ljava/lang/Object;

    .line 156
    .line 157
    check-cast p0, Lhjo;

    .line 158
    .line 159
    iput-object p1, p0, Lhjo;->d:Lwyx;

    .line 160
    .line 161
    invoke-virtual {p0}, Lhjo;->v()V

    .line 162
    .line 163
    .line 164
    goto :goto_1

    .line 165
    :pswitch_e
    iget-object p0, p0, Lfhl;->a:Ljava/lang/Object;

    .line 166
    .line 167
    check-cast p0, Landroid/content/Context;

    .line 168
    .line 169
    invoke-static {p0}, Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;->g(Landroid/content/Context;)Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;

    .line 170
    .line 171
    .line 172
    move-result-object p0

    .line 173
    invoke-virtual {p0}, Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;->v()V

    .line 174
    .line 175
    .line 176
    goto :goto_1

    .line 177
    :pswitch_f
    iget-object p0, p0, Lfhl;->a:Ljava/lang/Object;

    .line 178
    .line 179
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;

    .line 180
    .line 181
    invoke-virtual {p0}, Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;->u()V

    .line 182
    .line 183
    .line 184
    goto :goto_1

    .line 185
    :pswitch_10
    iget-object p0, p0, Lfhl;->a:Ljava/lang/Object;

    .line 186
    .line 187
    check-cast p0, Lqzm;

    .line 188
    .line 189
    invoke-static {p0}, Lfzz;->c(Lqzm;)V

    .line 190
    .line 191
    .line 192
    goto :goto_1

    .line 193
    :pswitch_11
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 194
    .line 195
    .line 196
    move-result-object p1

    .line 197
    check-cast p1, Ljava/lang/Boolean;

    .line 198
    .line 199
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 200
    .line 201
    .line 202
    move-result p1

    .line 203
    if-eqz p1, :cond_1

    .line 204
    .line 205
    iget-object p0, p0, Lfhl;->a:Ljava/lang/Object;

    .line 206
    .line 207
    check-cast p0, Lfzq;

    .line 208
    .line 209
    invoke-virtual {p0}, Lfzq;->y()V

    .line 210
    .line 211
    .line 212
    goto :goto_1

    .line 213
    :pswitch_12
    iget-object p0, p0, Lfhl;->a:Ljava/lang/Object;

    .line 214
    .line 215
    check-cast p0, Lfhq;

    .line 216
    .line 217
    invoke-virtual {p0}, Lfhq;->b()V

    .line 218
    .line 219
    .line 220
    goto :goto_1

    .line 221
    :pswitch_13
    iget-object p0, p0, Lfhl;->a:Ljava/lang/Object;

    .line 222
    .line 223
    check-cast p0, Lfhq;

    .line 224
    .line 225
    iget-object p1, p0, Lfhq;->b:Landroid/util/SparseArray;

    .line 226
    .line 227
    const/16 v0, 0x40

    .line 228
    .line 229
    invoke-virtual {p1, v0}, Landroid/util/SparseArray;->remove(I)V

    .line 230
    .line 231
    .line 232
    iget-object p1, p0, Lfhq;->c:Landroid/util/SparseArray;

    .line 233
    .line 234
    invoke-virtual {p1, v0}, Landroid/util/SparseArray;->remove(I)V

    .line 235
    .line 236
    .line 237
    iput-object v1, p0, Lfhq;->m:Lmvg;

    .line 238
    .line 239
    iget-object p1, p0, Lfhq;->n:Loki;

    .line 240
    .line 241
    if-eqz p1, :cond_0

    .line 242
    .line 243
    iget-object v0, p0, Lfhq;->g:Lojl;

    .line 244
    .line 245
    invoke-virtual {p1, v0}, Loki;->ak(Lojl;)V

    .line 246
    .line 247
    .line 248
    :cond_0
    invoke-virtual {p0}, Lfhq;->b()V

    .line 249
    .line 250
    .line 251
    :cond_1
    :goto_1
    return-void

    .line 252
    nop

    .line 253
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
