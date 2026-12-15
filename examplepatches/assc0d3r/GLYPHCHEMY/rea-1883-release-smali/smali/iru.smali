.class final Liru;
.super Lpgl;
.source "PG"


# instance fields
.field final synthetic a:Lirw;


# direct methods
.method public constructor <init>(Lirw;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Liru;->a:Lirw;

    .line 5
    .line 6
    invoke-direct {p0}, Lpgl;-><init>()V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method protected final a(Lpfx;)V
    .locals 12

    .line 1
    iget-object p0, p0, Liru;->a:Lirw;

    .line 2
    .line 3
    iget-object v0, p0, Lirw;->e:Ljava/util/concurrent/atomic/AtomicReference;

    .line 4
    .line 5
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    check-cast v1, Lirv;

    .line 10
    .line 11
    iget-object v2, v1, Lirv;->a:Lpfx;

    .line 12
    .line 13
    invoke-virtual {v2}, Lpfx;->i()Ljava/lang/CharSequence;

    .line 14
    .line 15
    .line 16
    move-result-object v3

    .line 17
    invoke-virtual {p1}, Lpfx;->i()Ljava/lang/CharSequence;

    .line 18
    .line 19
    .line 20
    move-result-object v4

    .line 21
    invoke-static {v3, v4}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 22
    .line 23
    .line 24
    move-result v3

    .line 25
    if-eqz v3, :cond_0

    .line 26
    .line 27
    invoke-virtual {v2}, Lpfx;->k()Ljava/lang/CharSequence;

    .line 28
    .line 29
    .line 30
    move-result-object v3

    .line 31
    invoke-virtual {p1}, Lpfx;->k()Ljava/lang/CharSequence;

    .line 32
    .line 33
    .line 34
    move-result-object v4

    .line 35
    invoke-static {v3, v4}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 36
    .line 37
    .line 38
    move-result v3

    .line 39
    if-nez v3, :cond_9

    .line 40
    .line 41
    :cond_0
    invoke-virtual {p1}, Lpfx;->i()Ljava/lang/CharSequence;

    .line 42
    .line 43
    .line 44
    move-result-object v3

    .line 45
    invoke-static {v3}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 46
    .line 47
    .line 48
    move-result v3

    .line 49
    if-eqz v3, :cond_1

    .line 50
    .line 51
    iget-object p1, p0, Lirw;->c:Lpgl;

    .line 52
    .line 53
    invoke-virtual {p1}, Lpgl;->j()V

    .line 54
    .line 55
    .line 56
    invoke-virtual {p0}, Lirw;->c()V

    .line 57
    .line 58
    .line 59
    return-void

    .line 60
    :cond_1
    iget-object v3, p0, Lirw;->f:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 61
    .line 62
    invoke-virtual {v3}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 63
    .line 64
    .line 65
    move-result v3

    .line 66
    const/4 v4, 0x0

    .line 67
    if-eqz v3, :cond_2

    .line 68
    .line 69
    new-instance p0, Lirv;

    .line 70
    .line 71
    invoke-direct {p0, p1, v4}, Lirv;-><init>(Lpfx;Z)V

    .line 72
    .line 73
    .line 74
    invoke-virtual {v0, p0}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 75
    .line 76
    .line 77
    return-void

    .line 78
    :cond_2
    invoke-virtual {p1}, Lpfx;->i()Ljava/lang/CharSequence;

    .line 79
    .line 80
    .line 81
    move-result-object v3

    .line 82
    invoke-static {v3}, Lirw;->a(Ljava/lang/CharSequence;)I

    .line 83
    .line 84
    .line 85
    move-result v3

    .line 86
    invoke-virtual {v2}, Lpfx;->i()Ljava/lang/CharSequence;

    .line 87
    .line 88
    .line 89
    move-result-object v5

    .line 90
    invoke-static {v5}, Lirw;->a(Ljava/lang/CharSequence;)I

    .line 91
    .line 92
    .line 93
    move-result v5

    .line 94
    iget-object v6, p0, Lirw;->i:Lwsj;

    .line 95
    .line 96
    invoke-interface {v6}, Lwsj;->get()Ljava/lang/Object;

    .line 97
    .line 98
    .line 99
    move-result-object v6

    .line 100
    check-cast v6, Lipm;

    .line 101
    .line 102
    iget-object v6, v6, Lipm;->j:Lkyd;

    .line 103
    .line 104
    invoke-static {v6}, Lvki;->bf(Lkyd;)Z

    .line 105
    .line 106
    .line 107
    move-result v7

    .line 108
    const/4 v8, 0x1

    .line 109
    if-ge v3, v5, :cond_3

    .line 110
    .line 111
    if-eqz v7, :cond_4

    .line 112
    .line 113
    sub-int v1, v5, v3

    .line 114
    .line 115
    move v6, v4

    .line 116
    :goto_0
    if-ge v6, v1, :cond_4

    .line 117
    .line 118
    iget-object v9, p0, Lirw;->h:Lqhw;

    .line 119
    .line 120
    sget-object v10, Lsni;->j:Lsni;

    .line 121
    .line 122
    new-array v11, v4, [Ljava/lang/Object;

    .line 123
    .line 124
    invoke-interface {v9, v10, v11}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 125
    .line 126
    .line 127
    add-int/lit8 v6, v6, 0x1

    .line 128
    .line 129
    goto :goto_0

    .line 130
    :cond_3
    iget-boolean v1, v1, Lirv;->b:Z

    .line 131
    .line 132
    if-eqz v1, :cond_4

    .line 133
    .line 134
    add-int/lit8 v1, v5, 0x1

    .line 135
    .line 136
    if-ne v3, v1, :cond_4

    .line 137
    .line 138
    iget-object v1, p0, Lirw;->h:Lqhw;

    .line 139
    .line 140
    sget-object v9, Lsni;->l:Lsni;

    .line 141
    .line 142
    new-array v10, v8, [Ljava/lang/Object;

    .line 143
    .line 144
    aput-object v6, v10, v4

    .line 145
    .line 146
    invoke-interface {v1, v9, v10}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 147
    .line 148
    .line 149
    :cond_4
    invoke-virtual {p1}, Lpfx;->f()I

    .line 150
    .line 151
    .line 152
    move-result v1

    .line 153
    invoke-virtual {v2}, Lpfx;->f()I

    .line 154
    .line 155
    .line 156
    move-result v6

    .line 157
    add-int/lit8 v6, v6, -0x1

    .line 158
    .line 159
    if-ne v1, v6, :cond_5

    .line 160
    .line 161
    add-int/lit8 v5, v5, -0x1

    .line 162
    .line 163
    if-eq v3, v5, :cond_6

    .line 164
    .line 165
    :cond_5
    move v8, v4

    .line 166
    :cond_6
    if-eqz v8, :cond_8

    .line 167
    .line 168
    if-eqz v7, :cond_8

    .line 169
    .line 170
    invoke-virtual {p1}, Lpfx;->i()Ljava/lang/CharSequence;

    .line 171
    .line 172
    .line 173
    move-result-object v1

    .line 174
    invoke-virtual {v2}, Lpfx;->i()Ljava/lang/CharSequence;

    .line 175
    .line 176
    .line 177
    move-result-object v2

    .line 178
    invoke-interface {v2}, Ljava/lang/CharSequence;->length()I

    .line 179
    .line 180
    .line 181
    move-result v3

    .line 182
    if-eqz v3, :cond_8

    .line 183
    .line 184
    add-int/lit8 v3, v3, -0x1

    .line 185
    .line 186
    sget-object v5, Lirw;->b:Lxaf;

    .line 187
    .line 188
    invoke-interface {v2, v3}, Ljava/lang/CharSequence;->charAt(I)C

    .line 189
    .line 190
    .line 191
    move-result v2

    .line 192
    invoke-static {v2}, Ljava/lang/Character;->valueOf(C)Ljava/lang/Character;

    .line 193
    .line 194
    .line 195
    move-result-object v2

    .line 196
    invoke-virtual {v5, v2}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 197
    .line 198
    .line 199
    move-result v2

    .line 200
    if-eqz v2, :cond_8

    .line 201
    .line 202
    invoke-interface {v1}, Ljava/lang/CharSequence;->length()I

    .line 203
    .line 204
    .line 205
    move-result v2

    .line 206
    if-eqz v2, :cond_7

    .line 207
    .line 208
    add-int/lit8 v2, v2, -0x1

    .line 209
    .line 210
    invoke-interface {v1, v2}, Ljava/lang/CharSequence;->charAt(I)C

    .line 211
    .line 212
    .line 213
    move-result v1

    .line 214
    invoke-static {v1}, Ljava/lang/Character;->valueOf(C)Ljava/lang/Character;

    .line 215
    .line 216
    .line 217
    move-result-object v1

    .line 218
    invoke-virtual {v5, v1}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 219
    .line 220
    .line 221
    move-result v1

    .line 222
    if-nez v1, :cond_8

    .line 223
    .line 224
    :cond_7
    iget-object p0, p0, Lirw;->h:Lqhw;

    .line 225
    .line 226
    sget-object v1, Lsni;->k:Lsni;

    .line 227
    .line 228
    new-array v2, v4, [Ljava/lang/Object;

    .line 229
    .line 230
    invoke-interface {p0, v1, v2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 231
    .line 232
    .line 233
    :cond_8
    new-instance p0, Lirv;

    .line 234
    .line 235
    invoke-direct {p0, p1, v8}, Lirv;-><init>(Lpfx;Z)V

    .line 236
    .line 237
    .line 238
    invoke-virtual {v0, p0}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 239
    .line 240
    .line 241
    :cond_9
    return-void
.end method

.method protected final d()V
    .locals 0

    .line 1
    iget-object p0, p0, Liru;->a:Lirw;

    .line 2
    .line 3
    invoke-virtual {p0}, Lirw;->c()V

    .line 4
    .line 5
    .line 6
    return-void
.end method
