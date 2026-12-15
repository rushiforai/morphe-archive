.class public final Lcom/google/android/libraries/inputmethod/ime/processor/AppCompletionsProcessor;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lpch;


# instance fields
.field public a:Z

.field private b:Landroid/os/Handler;

.field private final c:Ljava/lang/Runnable;

.field private d:Z

.field private e:Lozm;

.field private f:Lpbs;

.field private g:Lqzm;

.field private h:Z

.field private i:Ljava/lang/CharSequence;

.field private j:Z

.field private k:Z

.field private l:Z

.field private m:Lpcj;


# direct methods
.method public constructor <init>()V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Landroid/os/Handler;

    .line 5
    .line 6
    invoke-static {}, Landroid/os/Looper;->getMainLooper()Landroid/os/Looper;

    .line 7
    .line 8
    .line 9
    move-result-object v1

    .line 10
    invoke-direct {v0, v1}, Landroid/os/Handler;-><init>(Landroid/os/Looper;)V

    .line 11
    .line 12
    .line 13
    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/ime/processor/AppCompletionsProcessor;->b:Landroid/os/Handler;

    .line 14
    .line 15
    new-instance v0, Lpai;

    .line 16
    .line 17
    const/4 v1, 0x5

    .line 18
    invoke-direct {v0, p0, v1}, Lpai;-><init>(Ljava/lang/Object;I)V

    .line 19
    .line 20
    .line 21
    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/ime/processor/AppCompletionsProcessor;->c:Ljava/lang/Runnable;

    .line 22
    .line 23
    return-void
.end method

.method private final b()V
    .locals 3

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-boolean v0, p0, Lcom/google/android/libraries/inputmethod/ime/processor/AppCompletionsProcessor;->d:Z

    .line 3
    .line 4
    const/4 v1, 0x0

    .line 5
    iput-object v1, p0, Lcom/google/android/libraries/inputmethod/ime/processor/AppCompletionsProcessor;->e:Lozm;

    .line 6
    .line 7
    iput-object v1, p0, Lcom/google/android/libraries/inputmethod/ime/processor/AppCompletionsProcessor;->f:Lpbs;

    .line 8
    .line 9
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/ime/processor/AppCompletionsProcessor;->b:Landroid/os/Handler;

    .line 10
    .line 11
    iget-object v2, p0, Lcom/google/android/libraries/inputmethod/ime/processor/AppCompletionsProcessor;->c:Ljava/lang/Runnable;

    .line 12
    .line 13
    invoke-virtual {v1, v2}, Landroid/os/Handler;->removeCallbacks(Ljava/lang/Runnable;)V

    .line 14
    .line 15
    .line 16
    iput-boolean v0, p0, Lcom/google/android/libraries/inputmethod/ime/processor/AppCompletionsProcessor;->a:Z

    .line 17
    .line 18
    return-void
.end method


# virtual methods
.method public final a(Lpbs;)V
    .locals 3

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/ime/processor/AppCompletionsProcessor;->e:Lozm;

    .line 3
    .line 4
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/ime/processor/AppCompletionsProcessor;->f:Lpbs;

    .line 5
    .line 6
    if-eq v0, p1, :cond_1

    .line 7
    .line 8
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/ime/processor/AppCompletionsProcessor;->m:Lpcj;

    .line 9
    .line 10
    if-eqz v0, :cond_1

    .line 11
    .line 12
    const/4 v1, 0x0

    .line 13
    if-eqz p1, :cond_0

    .line 14
    .line 15
    invoke-virtual {p1}, Lpbs;->hasNext()Z

    .line 16
    .line 17
    .line 18
    move-result v2

    .line 19
    if-eqz v2, :cond_0

    .line 20
    .line 21
    const/4 v1, 0x1

    .line 22
    :cond_0
    iput-boolean v1, p0, Lcom/google/android/libraries/inputmethod/ime/processor/AppCompletionsProcessor;->d:Z

    .line 23
    .line 24
    iput-object p1, p0, Lcom/google/android/libraries/inputmethod/ime/processor/AppCompletionsProcessor;->f:Lpbs;

    .line 25
    .line 26
    invoke-static {v1, p0}, Lpck;->g(ZLjava/lang/Object;)Lpck;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    invoke-virtual {v0, p0}, Lpcj;->a(Lpck;)Z

    .line 31
    .line 32
    .line 33
    :cond_1
    return-void
.end method

.method public final ad(Lojj;)Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public final af(Landroid/content/Context;Lpcj;Lcom/google/android/libraries/inputmethod/metadata/ImeDef;)V
    .locals 2

    .line 1
    invoke-static {}, Landroid/os/Looper;->myLooper()Landroid/os/Looper;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    new-instance v1, Landroid/os/Handler;

    .line 6
    .line 7
    if-nez v0, :cond_0

    .line 8
    .line 9
    invoke-static {}, Landroid/os/Looper;->getMainLooper()Landroid/os/Looper;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    :cond_0
    invoke-direct {v1, v0}, Landroid/os/Handler;-><init>(Landroid/os/Looper;)V

    .line 14
    .line 15
    .line 16
    iput-object v1, p0, Lcom/google/android/libraries/inputmethod/ime/processor/AppCompletionsProcessor;->b:Landroid/os/Handler;

    .line 17
    .line 18
    invoke-static {p1}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 19
    .line 20
    .line 21
    move-result-object p1

    .line 22
    iput-object p1, p0, Lcom/google/android/libraries/inputmethod/ime/processor/AppCompletionsProcessor;->g:Lqzm;

    .line 23
    .line 24
    iput-object p2, p0, Lcom/google/android/libraries/inputmethod/ime/processor/AppCompletionsProcessor;->m:Lpcj;

    .line 25
    .line 26
    iget-object p1, p3, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->q:Lqel;

    .line 27
    .line 28
    const p2, 0x7f0b02e9

    .line 29
    .line 30
    .line 31
    const/4 v0, 0x0

    .line 32
    invoke-virtual {p1, p2, v0}, Lqel;->d(IZ)Z

    .line 33
    .line 34
    .line 35
    move-result p2

    .line 36
    iput-boolean p2, p0, Lcom/google/android/libraries/inputmethod/ime/processor/AppCompletionsProcessor;->h:Z

    .line 37
    .line 38
    const p2, 0x7f0b0304

    .line 39
    .line 40
    .line 41
    const/4 v0, 0x0

    .line 42
    invoke-virtual {p1, p2, v0}, Lqel;->c(ILjava/lang/String;)Ljava/lang/CharSequence;

    .line 43
    .line 44
    .line 45
    move-result-object p1

    .line 46
    iput-object p1, p0, Lcom/google/android/libraries/inputmethod/ime/processor/AppCompletionsProcessor;->i:Ljava/lang/CharSequence;

    .line 47
    .line 48
    iget-boolean p1, p3, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->j:Z

    .line 49
    .line 50
    iput-boolean p1, p0, Lcom/google/android/libraries/inputmethod/ime/processor/AppCompletionsProcessor;->l:Z

    .line 51
    .line 52
    return-void
.end method

.method public final synthetic close()V
    .locals 0

    .line 1
    return-void
.end method

.method public final ev(Lpck;)Z
    .locals 7

    .line 1
    iget v0, p1, Lpck;->B:I

    .line 2
    .line 3
    add-int/lit8 v1, v0, -0x1

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    if-eqz v0, :cond_15

    .line 7
    .line 8
    const/4 v0, 0x1

    .line 9
    const/4 v3, 0x0

    .line 10
    if-eq v1, v0, :cond_10

    .line 11
    .line 12
    const/4 v4, 0x2

    .line 13
    if-eq v1, v4, :cond_e

    .line 14
    .line 15
    const/4 v4, 0x3

    .line 16
    const-wide/16 v5, 0x3e8

    .line 17
    .line 18
    if-eq v1, v4, :cond_b

    .line 19
    .line 20
    const/4 v4, 0x7

    .line 21
    if-eq v1, v4, :cond_8

    .line 22
    .line 23
    const/16 v4, 0xd

    .line 24
    .line 25
    if-eq v1, v4, :cond_6

    .line 26
    .line 27
    const/16 v2, 0x16

    .line 28
    .line 29
    if-eq v1, v2, :cond_2

    .line 30
    .line 31
    const/16 v0, 0x20

    .line 32
    .line 33
    if-eq v1, v0, :cond_1

    .line 34
    .line 35
    const/16 p1, 0x18

    .line 36
    .line 37
    if-eq v1, p1, :cond_0

    .line 38
    .line 39
    const/16 p1, 0x19

    .line 40
    .line 41
    if-ne v1, p1, :cond_13

    .line 42
    .line 43
    :cond_0
    invoke-direct {p0}, Lcom/google/android/libraries/inputmethod/ime/processor/AppCompletionsProcessor;->b()V

    .line 44
    .line 45
    .line 46
    goto/16 :goto_1

    .line 47
    .line 48
    :cond_1
    iget-boolean p1, p1, Lpck;->A:Z

    .line 49
    .line 50
    iput-boolean p1, p0, Lcom/google/android/libraries/inputmethod/ime/processor/AppCompletionsProcessor;->k:Z

    .line 51
    .line 52
    goto/16 :goto_1

    .line 53
    .line 54
    :cond_2
    iget-object p1, p1, Lpck;->o:[Landroid/view/inputmethod/CompletionInfo;

    .line 55
    .line 56
    iget-boolean v1, p0, Lcom/google/android/libraries/inputmethod/ime/processor/AppCompletionsProcessor;->h:Z

    .line 57
    .line 58
    if-eqz v1, :cond_3

    .line 59
    .line 60
    iget-boolean v1, p0, Lcom/google/android/libraries/inputmethod/ime/processor/AppCompletionsProcessor;->j:Z

    .line 61
    .line 62
    if-nez v1, :cond_4

    .line 63
    .line 64
    :cond_3
    iget-boolean v1, p0, Lcom/google/android/libraries/inputmethod/ime/processor/AppCompletionsProcessor;->k:Z

    .line 65
    .line 66
    if-eqz v1, :cond_13

    .line 67
    .line 68
    :cond_4
    if-eqz p1, :cond_5

    .line 69
    .line 70
    array-length v1, p1

    .line 71
    if-lez v1, :cond_5

    .line 72
    .line 73
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/ime/processor/AppCompletionsProcessor;->b:Landroid/os/Handler;

    .line 74
    .line 75
    iget-object v2, p0, Lcom/google/android/libraries/inputmethod/ime/processor/AppCompletionsProcessor;->c:Ljava/lang/Runnable;

    .line 76
    .line 77
    invoke-virtual {v1, v2}, Landroid/os/Handler;->removeCallbacks(Ljava/lang/Runnable;)V

    .line 78
    .line 79
    .line 80
    iput-boolean v3, p0, Lcom/google/android/libraries/inputmethod/ime/processor/AppCompletionsProcessor;->a:Z

    .line 81
    .line 82
    new-instance v1, Lpbs;

    .line 83
    .line 84
    invoke-direct {v1, p1}, Lpbs;-><init>([Landroid/view/inputmethod/CompletionInfo;)V

    .line 85
    .line 86
    .line 87
    invoke-virtual {p0, v1}, Lcom/google/android/libraries/inputmethod/ime/processor/AppCompletionsProcessor;->a(Lpbs;)V

    .line 88
    .line 89
    .line 90
    return v0

    .line 91
    :cond_5
    iget-boolean p1, p0, Lcom/google/android/libraries/inputmethod/ime/processor/AppCompletionsProcessor;->a:Z

    .line 92
    .line 93
    if-nez p1, :cond_14

    .line 94
    .line 95
    iget-object p1, p0, Lcom/google/android/libraries/inputmethod/ime/processor/AppCompletionsProcessor;->b:Landroid/os/Handler;

    .line 96
    .line 97
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/ime/processor/AppCompletionsProcessor;->c:Ljava/lang/Runnable;

    .line 98
    .line 99
    invoke-virtual {p1, v1, v5, v6}, Landroid/os/Handler;->postDelayed(Ljava/lang/Runnable;J)Z

    .line 100
    .line 101
    .line 102
    iput-boolean v0, p0, Lcom/google/android/libraries/inputmethod/ime/processor/AppCompletionsProcessor;->a:Z

    .line 103
    .line 104
    return v0

    .line 105
    :cond_6
    iget-object v1, p1, Lpck;->j:Lozm;

    .line 106
    .line 107
    iget-boolean p1, p1, Lpck;->k:Z

    .line 108
    .line 109
    if-eqz v1, :cond_13

    .line 110
    .line 111
    iget-object v4, v1, Lozm;->e:Lozl;

    .line 112
    .line 113
    sget-object v5, Lozl;->d:Lozl;

    .line 114
    .line 115
    if-ne v4, v5, :cond_13

    .line 116
    .line 117
    if-eqz p1, :cond_7

    .line 118
    .line 119
    iget-object p1, p0, Lcom/google/android/libraries/inputmethod/ime/processor/AppCompletionsProcessor;->m:Lpcj;

    .line 120
    .line 121
    if-eqz p1, :cond_7

    .line 122
    .line 123
    iget-object v1, v1, Lozm;->a:Ljava/lang/CharSequence;

    .line 124
    .line 125
    invoke-static {v1, p0}, Lpck;->b(Ljava/lang/CharSequence;Ljava/lang/Object;)Lpck;

    .line 126
    .line 127
    .line 128
    move-result-object v1

    .line 129
    invoke-virtual {p1, v1}, Lpcj;->a(Lpck;)Z

    .line 130
    .line 131
    .line 132
    iput-object v2, p0, Lcom/google/android/libraries/inputmethod/ime/processor/AppCompletionsProcessor;->e:Lozm;

    .line 133
    .line 134
    return v0

    .line 135
    :cond_7
    iput-object v1, p0, Lcom/google/android/libraries/inputmethod/ime/processor/AppCompletionsProcessor;->e:Lozm;

    .line 136
    .line 137
    return v0

    .line 138
    :cond_8
    iget p1, p1, Lpck;->m:I

    .line 139
    .line 140
    iget-boolean v1, p0, Lcom/google/android/libraries/inputmethod/ime/processor/AppCompletionsProcessor;->d:Z

    .line 141
    .line 142
    if-eqz v1, :cond_13

    .line 143
    .line 144
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/ime/processor/AppCompletionsProcessor;->f:Lpbs;

    .line 145
    .line 146
    if-eqz v1, :cond_13

    .line 147
    .line 148
    iget-object v2, p0, Lcom/google/android/libraries/inputmethod/ime/processor/AppCompletionsProcessor;->m:Lpcj;

    .line 149
    .line 150
    if-eqz v2, :cond_13

    .line 151
    .line 152
    new-instance v2, Ljava/util/ArrayList;

    .line 153
    .line 154
    invoke-direct {v2}, Ljava/util/ArrayList;-><init>()V

    .line 155
    .line 156
    .line 157
    :goto_0
    invoke-interface {v2}, Ljava/util/List;->size()I

    .line 158
    .line 159
    .line 160
    move-result v3

    .line 161
    if-ge v3, p1, :cond_a

    .line 162
    .line 163
    invoke-virtual {v1}, Lpbs;->hasNext()Z

    .line 164
    .line 165
    .line 166
    move-result v3

    .line 167
    if-eqz v3, :cond_a

    .line 168
    .line 169
    invoke-virtual {v1}, Lpbs;->a()Lozm;

    .line 170
    .line 171
    .line 172
    move-result-object v3

    .line 173
    if-eqz v3, :cond_9

    .line 174
    .line 175
    invoke-interface {v2, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 176
    .line 177
    .line 178
    :cond_9
    goto :goto_0

    .line 179
    :cond_a
    iget-object p1, p0, Lcom/google/android/libraries/inputmethod/ime/processor/AppCompletionsProcessor;->m:Lpcj;

    .line 180
    .line 181
    iget-object v3, p0, Lcom/google/android/libraries/inputmethod/ime/processor/AppCompletionsProcessor;->e:Lozm;

    .line 182
    .line 183
    invoke-virtual {v1}, Lpbs;->hasNext()Z

    .line 184
    .line 185
    .line 186
    move-result v1

    .line 187
    invoke-static {v2, v3, v1, p0}, Lpck;->a(Ljava/util/List;Lozm;ZLjava/lang/Object;)Lpck;

    .line 188
    .line 189
    .line 190
    move-result-object p0

    .line 191
    invoke-virtual {p1, p0}, Lpcj;->a(Lpck;)Z

    .line 192
    .line 193
    .line 194
    goto :goto_2

    .line 195
    :cond_b
    iget-object p1, p1, Lpck;->i:Lojj;

    .line 196
    .line 197
    if-eqz p1, :cond_13

    .line 198
    .line 199
    iget-boolean v1, p0, Lcom/google/android/libraries/inputmethod/ime/processor/AppCompletionsProcessor;->d:Z

    .line 200
    .line 201
    if-eqz v1, :cond_c

    .line 202
    .line 203
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/ime/processor/AppCompletionsProcessor;->b:Landroid/os/Handler;

    .line 204
    .line 205
    iget-object v4, p0, Lcom/google/android/libraries/inputmethod/ime/processor/AppCompletionsProcessor;->c:Ljava/lang/Runnable;

    .line 206
    .line 207
    invoke-virtual {v1, v4}, Landroid/os/Handler;->removeCallbacks(Ljava/lang/Runnable;)V

    .line 208
    .line 209
    .line 210
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/ime/processor/AppCompletionsProcessor;->b:Landroid/os/Handler;

    .line 211
    .line 212
    invoke-virtual {v1, v4, v5, v6}, Landroid/os/Handler;->postDelayed(Ljava/lang/Runnable;J)Z

    .line 213
    .line 214
    .line 215
    iput-boolean v0, p0, Lcom/google/android/libraries/inputmethod/ime/processor/AppCompletionsProcessor;->a:Z

    .line 216
    .line 217
    :cond_c
    iget-object p1, p1, Lojj;->b:[Lqey;

    .line 218
    .line 219
    aget-object p1, p1, v3

    .line 220
    .line 221
    iget-boolean v0, p0, Lcom/google/android/libraries/inputmethod/ime/processor/AppCompletionsProcessor;->d:Z

    .line 222
    .line 223
    if-eqz v0, :cond_13

    .line 224
    .line 225
    iget p1, p1, Lqey;->c:I

    .line 226
    .line 227
    const/16 v0, 0x42

    .line 228
    .line 229
    if-eq p1, v0, :cond_d

    .line 230
    .line 231
    const/16 v0, 0x3e

    .line 232
    .line 233
    if-eq p1, v0, :cond_d

    .line 234
    .line 235
    const/16 v0, 0x17

    .line 236
    .line 237
    if-ne p1, v0, :cond_13

    .line 238
    .line 239
    :cond_d
    iget-object p1, p0, Lcom/google/android/libraries/inputmethod/ime/processor/AppCompletionsProcessor;->e:Lozm;

    .line 240
    .line 241
    if-eqz p1, :cond_13

    .line 242
    .line 243
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/ime/processor/AppCompletionsProcessor;->m:Lpcj;

    .line 244
    .line 245
    if-eqz v0, :cond_13

    .line 246
    .line 247
    iget-object p1, p1, Lozm;->a:Ljava/lang/CharSequence;

    .line 248
    .line 249
    invoke-static {p1, p0}, Lpck;->b(Ljava/lang/CharSequence;Ljava/lang/Object;)Lpck;

    .line 250
    .line 251
    .line 252
    move-result-object p1

    .line 253
    invoke-virtual {v0, p1}, Lpcj;->a(Lpck;)Z

    .line 254
    .line 255
    .line 256
    iput-object v2, p0, Lcom/google/android/libraries/inputmethod/ime/processor/AppCompletionsProcessor;->e:Lozm;

    .line 257
    .line 258
    goto :goto_1

    .line 259
    :cond_e
    iget-boolean p1, p0, Lcom/google/android/libraries/inputmethod/ime/processor/AppCompletionsProcessor;->l:Z

    .line 260
    .line 261
    if-nez p1, :cond_f

    .line 262
    .line 263
    invoke-direct {p0}, Lcom/google/android/libraries/inputmethod/ime/processor/AppCompletionsProcessor;->b()V

    .line 264
    .line 265
    .line 266
    goto :goto_1

    .line 267
    :cond_f
    iget-boolean p1, p0, Lcom/google/android/libraries/inputmethod/ime/processor/AppCompletionsProcessor;->d:Z

    .line 268
    .line 269
    if-eqz p1, :cond_13

    .line 270
    .line 271
    iget-object p1, p0, Lcom/google/android/libraries/inputmethod/ime/processor/AppCompletionsProcessor;->f:Lpbs;

    .line 272
    .line 273
    if-eqz p1, :cond_13

    .line 274
    .line 275
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/ime/processor/AppCompletionsProcessor;->m:Lpcj;

    .line 276
    .line 277
    if-eqz v1, :cond_13

    .line 278
    .line 279
    iput v3, p1, Lpbs;->a:I

    .line 280
    .line 281
    invoke-static {v0, p0}, Lpck;->g(ZLjava/lang/Object;)Lpck;

    .line 282
    .line 283
    .line 284
    move-result-object p0

    .line 285
    invoke-virtual {v1, p0}, Lpcj;->a(Lpck;)Z

    .line 286
    .line 287
    .line 288
    goto :goto_1

    .line 289
    :cond_10
    iget-object p1, p1, Lpck;->b:Landroid/view/inputmethod/EditorInfo;

    .line 290
    .line 291
    invoke-direct {p0}, Lcom/google/android/libraries/inputmethod/ime/processor/AppCompletionsProcessor;->b()V

    .line 292
    .line 293
    .line 294
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/ime/processor/AppCompletionsProcessor;->i:Ljava/lang/CharSequence;

    .line 295
    .line 296
    if-eqz v1, :cond_12

    .line 297
    .line 298
    iget-object v2, p0, Lcom/google/android/libraries/inputmethod/ime/processor/AppCompletionsProcessor;->g:Lqzm;

    .line 299
    .line 300
    if-eqz v2, :cond_11

    .line 301
    .line 302
    invoke-interface {v1}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 303
    .line 304
    .line 305
    move-result-object v1

    .line 306
    invoke-virtual {v2, v1, v0, v0}, Lqzm;->am(Ljava/lang/String;ZZ)Z

    .line 307
    .line 308
    .line 309
    move-result v1

    .line 310
    if-nez v1, :cond_12

    .line 311
    .line 312
    :cond_11
    move v0, v3

    .line 313
    :cond_12
    invoke-static {p1, v0}, Lodi;->an(Landroid/view/inputmethod/EditorInfo;Z)Z

    .line 314
    .line 315
    .line 316
    move-result p1

    .line 317
    iput-boolean p1, p0, Lcom/google/android/libraries/inputmethod/ime/processor/AppCompletionsProcessor;->j:Z

    .line 318
    .line 319
    :cond_13
    :goto_1
    move v0, v3

    .line 320
    :cond_14
    :goto_2
    return v0

    .line 321
    :cond_15
    throw v2
.end method
