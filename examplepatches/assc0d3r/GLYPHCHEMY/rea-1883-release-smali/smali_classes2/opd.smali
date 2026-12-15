.class public final Lopd;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lopb;


# instance fields
.field final synthetic a:Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorKeyboard;

.field private b:Ladba;


# direct methods
.method public constructor <init>(Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorKeyboard;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lopd;->a:Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorKeyboard;

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorKeyboard;->I()V

    .line 7
    .line 8
    .line 9
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorKeyboard;->M()V

    .line 10
    .line 11
    .line 12
    return-void
.end method


# virtual methods
.method public final a(Lojj;)Lopb;
    .locals 10

    .line 1
    const-string v0, "event"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    sget-object v0, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorKeyboard;->b:[Ljava/lang/Integer;

    .line 7
    .line 8
    invoke-virtual {p1}, Lojj;->a()I

    .line 9
    .line 10
    .line 11
    move-result v1

    .line 12
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 13
    .line 14
    .line 15
    move-result-object v1

    .line 16
    invoke-static {v0, v1}, Lacsp;->w([Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 17
    .line 18
    .line 19
    move-result v0

    .line 20
    if-eqz v0, :cond_8

    .line 21
    .line 22
    iget-object v0, p0, Lopd;->a:Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorKeyboard;

    .line 23
    .line 24
    invoke-virtual {p1}, Lojj;->a()I

    .line 25
    .line 26
    .line 27
    move-result v1

    .line 28
    invoke-virtual {v0, v1}, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorKeyboard;->S(I)Z

    .line 29
    .line 30
    .line 31
    move-result v1

    .line 32
    if-nez v1, :cond_8

    .line 33
    .line 34
    invoke-virtual {p1}, Lojj;->a()I

    .line 35
    .line 36
    .line 37
    move-result v1

    .line 38
    invoke-virtual {v0, v1}, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorKeyboard;->U(I)Z

    .line 39
    .line 40
    .line 41
    move-result v1

    .line 42
    iget-object v2, p1, Lojj;->l:Ljava/lang/Object;

    .line 43
    .line 44
    instance-of v3, v2, Loqd;

    .line 45
    .line 46
    const/4 v4, 0x0

    .line 47
    if-eqz v3, :cond_0

    .line 48
    .line 49
    check-cast v2, Loqd;

    .line 50
    .line 51
    goto :goto_0

    .line 52
    :cond_0
    move-object v2, v4

    .line 53
    :goto_0
    if-eqz v2, :cond_1

    .line 54
    .line 55
    iget-object v2, v2, Loqd;->a:Ljava/lang/Double;

    .line 56
    .line 57
    goto :goto_1

    .line 58
    :cond_1
    move-object v2, v4

    .line 59
    :goto_1
    if-eqz v2, :cond_6

    .line 60
    .line 61
    invoke-virtual {v2}, Ljava/lang/Double;->doubleValue()D

    .line 62
    .line 63
    .line 64
    move-result-wide v2

    .line 65
    sget-object v5, Loou;->k:Lomh;

    .line 66
    .line 67
    invoke-interface {v5}, Lomh;->g()Ljava/lang/Object;

    .line 68
    .line 69
    .line 70
    move-result-object v5

    .line 71
    check-cast v5, Ljava/lang/Number;

    .line 72
    .line 73
    invoke-virtual {v5}, Ljava/lang/Number;->doubleValue()D

    .line 74
    .line 75
    .line 76
    move-result-wide v5

    .line 77
    cmpg-double v2, v2, v5

    .line 78
    .line 79
    if-gtz v2, :cond_6

    .line 80
    .line 81
    sget v2, Ladba;->b:I

    .line 82
    .line 83
    sget-object v2, Loou;->l:Lomh;

    .line 84
    .line 85
    invoke-interface {v2}, Lomh;->g()Ljava/lang/Object;

    .line 86
    .line 87
    .line 88
    move-result-object v2

    .line 89
    const-string v3, "getValue(...)"

    .line 90
    .line 91
    invoke-static {v2, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 92
    .line 93
    .line 94
    check-cast v2, Ljava/lang/Number;

    .line 95
    .line 96
    invoke-virtual {v2}, Ljava/lang/Number;->longValue()J

    .line 97
    .line 98
    .line 99
    move-result-wide v2

    .line 100
    sget-object v5, Ladbc;->c:Ladbc;

    .line 101
    .line 102
    invoke-static {v2, v3, v5}, Lacyo;->N(JLadbc;)J

    .line 103
    .line 104
    .line 105
    move-result-wide v2

    .line 106
    invoke-static {v2, v3}, Ladba;->n(J)Z

    .line 107
    .line 108
    .line 109
    move-result v6

    .line 110
    const/4 v7, 0x0

    .line 111
    if-nez v6, :cond_2

    .line 112
    .line 113
    iput-object v4, p0, Lopd;->b:Ladba;

    .line 114
    .line 115
    new-instance p0, Lopf;

    .line 116
    .line 117
    invoke-direct {p0, v0, v7, v7, v1}, Lopf;-><init>(Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorKeyboard;IIZ)V

    .line 118
    .line 119
    .line 120
    goto :goto_3

    .line 121
    :cond_2
    invoke-virtual {v0, p1}, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorKeyboard;->o(Lojj;)J

    .line 122
    .line 123
    .line 124
    move-result-wide v8

    .line 125
    invoke-static {v8, v9, v5}, Lacyo;->N(JLadbc;)J

    .line 126
    .line 127
    .line 128
    move-result-wide v5

    .line 129
    iget-object p1, p0, Lopd;->b:Ladba;

    .line 130
    .line 131
    if-eqz p1, :cond_4

    .line 132
    .line 133
    iget-wide v8, p1, Ladba;->a:J

    .line 134
    .line 135
    invoke-static {v5, v6, v8, v9}, Ladba;->b(JJ)I

    .line 136
    .line 137
    .line 138
    move-result v8

    .line 139
    if-gez v8, :cond_3

    .line 140
    .line 141
    move-object p1, v4

    .line 142
    :cond_3
    if-eqz p1, :cond_4

    .line 143
    .line 144
    iget-wide v8, p1, Ladba;->a:J

    .line 145
    .line 146
    goto :goto_2

    .line 147
    :cond_4
    move-wide v8, v5

    .line 148
    :goto_2
    invoke-static {v5, v6, v8, v9}, Ladba;->f(JJ)J

    .line 149
    .line 150
    .line 151
    move-result-wide v5

    .line 152
    invoke-static {v5, v6, v2, v3}, Ladba;->b(JJ)I

    .line 153
    .line 154
    .line 155
    move-result p1

    .line 156
    if-ltz p1, :cond_5

    .line 157
    .line 158
    iput-object v4, p0, Lopd;->b:Ladba;

    .line 159
    .line 160
    new-instance p0, Lopf;

    .line 161
    .line 162
    invoke-direct {p0, v0, v7, v7, v1}, Lopf;-><init>(Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorKeyboard;IIZ)V

    .line 163
    .line 164
    .line 165
    goto :goto_3

    .line 166
    :cond_5
    new-instance p1, Ladba;

    .line 167
    .line 168
    invoke-direct {p1, v8, v9}, Ladba;-><init>(J)V

    .line 169
    .line 170
    .line 171
    iput-object p1, p0, Lopd;->b:Ladba;

    .line 172
    .line 173
    invoke-virtual {v0, v1}, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorKeyboard;->R(Z)V

    .line 174
    .line 175
    .line 176
    goto :goto_3

    .line 177
    :cond_6
    iput-object v4, p0, Lopd;->b:Ladba;

    .line 178
    .line 179
    if-eqz v1, :cond_7

    .line 180
    .line 181
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorKeyboard;->K()V

    .line 182
    .line 183
    .line 184
    goto :goto_3

    .line 185
    :cond_7
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorKeyboard;->M()V

    .line 186
    .line 187
    .line 188
    :cond_8
    :goto_3
    return-object p0
.end method

.method public final b()V
    .locals 0

    .line 1
    iget-object p0, p0, Lopd;->a:Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorKeyboard;

    .line 2
    .line 3
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorKeyboard;->H()V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final c(Lojj;)Z
    .locals 16

    .line 1
    move-object/from16 v0, p1

    .line 2
    .line 3
    const-string v1, "event"

    .line 4
    .line 5
    invoke-static {v0, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    move-object/from16 v1, p0

    .line 9
    .line 10
    iget-object v1, v1, Lopd;->a:Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorKeyboard;

    .line 11
    .line 12
    invoke-virtual {v1, v0}, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorKeyboard;->V(Lojj;)Z

    .line 13
    .line 14
    .line 15
    move-result v2

    .line 16
    const/4 v3, 0x1

    .line 17
    if-nez v2, :cond_f

    .line 18
    .line 19
    iget-object v1, v1, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorKeyboard;->h:Lope;

    .line 20
    .line 21
    if-eqz v1, :cond_d

    .line 22
    .line 23
    iget-object v4, v1, Lope;->d:Loow;

    .line 24
    .line 25
    const/4 v5, 0x0

    .line 26
    if-eqz v4, :cond_0

    .line 27
    .line 28
    iget-object v4, v4, Loow;->c:Lactr;

    .line 29
    .line 30
    goto :goto_0

    .line 31
    :cond_0
    move-object v4, v5

    .line 32
    :goto_0
    invoke-virtual {v0}, Lojj;->a()I

    .line 33
    .line 34
    .line 35
    move-result v0

    .line 36
    iget-boolean v6, v1, Lope;->h:Z

    .line 37
    .line 38
    if-eqz v6, :cond_d

    .line 39
    .line 40
    sget-object v6, Loou;->ah:Lomh;

    .line 41
    .line 42
    invoke-interface {v6}, Lomh;->g()Ljava/lang/Object;

    .line 43
    .line 44
    .line 45
    move-result-object v6

    .line 46
    const-string v7, "getValue(...)"

    .line 47
    .line 48
    invoke-static {v6, v7}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 49
    .line 50
    .line 51
    check-cast v6, Ljava/lang/Number;

    .line 52
    .line 53
    invoke-virtual {v6}, Ljava/lang/Number;->longValue()J

    .line 54
    .line 55
    .line 56
    move-result-wide v6

    .line 57
    const-wide/16 v8, 0x0

    .line 58
    .line 59
    cmp-long v10, v6, v8

    .line 60
    .line 61
    if-lez v10, :cond_d

    .line 62
    .line 63
    if-eqz v4, :cond_d

    .line 64
    .line 65
    iget-object v1, v1, Lope;->g:Lore;

    .line 66
    .line 67
    iget-object v10, v1, Lore;->a:Lpfx;

    .line 68
    .line 69
    if-eqz v10, :cond_d

    .line 70
    .line 71
    invoke-virtual {v10}, Lpfx;->c()I

    .line 72
    .line 73
    .line 74
    move-result v11

    .line 75
    iget v12, v4, Lactr;->a:I

    .line 76
    .line 77
    sub-int/2addr v12, v11

    .line 78
    invoke-virtual {v10}, Lpfx;->i()Ljava/lang/CharSequence;

    .line 79
    .line 80
    .line 81
    move-result-object v10

    .line 82
    const-string v11, "getText(...)"

    .line 83
    .line 84
    invoke-static {v10, v11}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 85
    .line 86
    .line 87
    if-ltz v12, :cond_d

    .line 88
    .line 89
    invoke-interface {v10}, Ljava/lang/CharSequence;->length()I

    .line 90
    .line 91
    .line 92
    move-result v11

    .line 93
    if-gt v12, v11, :cond_d

    .line 94
    .line 95
    const/16 v11, 0x16

    .line 96
    .line 97
    if-eq v0, v11, :cond_1

    .line 98
    .line 99
    const/16 v13, 0x15

    .line 100
    .line 101
    if-ne v0, v13, :cond_d

    .line 102
    .line 103
    move v0, v13

    .line 104
    :cond_1
    if-lez v12, :cond_2

    .line 105
    .line 106
    add-int/lit8 v13, v12, -0x1

    .line 107
    .line 108
    invoke-static {v10, v13}, Lore;->c(Ljava/lang/CharSequence;I)Lord;

    .line 109
    .line 110
    .line 111
    move-result-object v13

    .line 112
    goto :goto_1

    .line 113
    :cond_2
    sget-object v13, Lorb;->a:Lorb;

    .line 114
    .line 115
    :goto_1
    invoke-interface {v10}, Ljava/lang/CharSequence;->length()I

    .line 116
    .line 117
    .line 118
    move-result v14

    .line 119
    if-ge v12, v14, :cond_3

    .line 120
    .line 121
    invoke-static {v10, v12}, Lore;->c(Ljava/lang/CharSequence;I)Lord;

    .line 122
    .line 123
    .line 124
    move-result-object v14

    .line 125
    goto :goto_2

    .line 126
    :cond_3
    sget-object v14, Lorb;->a:Lorb;

    .line 127
    .line 128
    :goto_2
    invoke-static {v13, v14}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 129
    .line 130
    .line 131
    move-result v15

    .line 132
    if-nez v15, :cond_d

    .line 133
    .line 134
    instance-of v13, v13, Lorc;

    .line 135
    .line 136
    instance-of v14, v14, Lorc;

    .line 137
    .line 138
    if-nez v13, :cond_4

    .line 139
    .line 140
    if-eqz v14, :cond_d

    .line 141
    .line 142
    move v14, v3

    .line 143
    :cond_4
    if-lez v12, :cond_5

    .line 144
    .line 145
    add-int/lit8 v15, v12, -0x1

    .line 146
    .line 147
    invoke-interface {v10, v15}, Ljava/lang/CharSequence;->charAt(I)C

    .line 148
    .line 149
    .line 150
    move-result v15

    .line 151
    invoke-static {v15}, Ljava/lang/Character;->valueOf(C)Ljava/lang/Character;

    .line 152
    .line 153
    .line 154
    move-result-object v15

    .line 155
    goto :goto_3

    .line 156
    :cond_5
    move-object v15, v5

    .line 157
    :goto_3
    const/16 p0, 0x0

    .line 158
    .line 159
    invoke-interface {v10}, Ljava/lang/CharSequence;->length()I

    .line 160
    .line 161
    .line 162
    move-result v2

    .line 163
    if-ge v12, v2, :cond_6

    .line 164
    .line 165
    invoke-interface {v10, v12}, Ljava/lang/CharSequence;->charAt(I)C

    .line 166
    .line 167
    .line 168
    move-result v2

    .line 169
    invoke-static {v2}, Ljava/lang/Character;->valueOf(C)Ljava/lang/Character;

    .line 170
    .line 171
    .line 172
    move-result-object v5

    .line 173
    :cond_6
    const/4 v2, 0x2

    .line 174
    new-array v10, v2, [Ljava/lang/Character;

    .line 175
    .line 176
    aput-object v15, v10, p0

    .line 177
    .line 178
    aput-object v5, v10, v3

    .line 179
    .line 180
    invoke-static {v10}, Lzws;->an([Ljava/lang/Object;)Ljava/util/List;

    .line 181
    .line 182
    .line 183
    move-result-object v5

    .line 184
    invoke-interface {v5}, Ljava/util/Collection;->isEmpty()Z

    .line 185
    .line 186
    .line 187
    move-result v10

    .line 188
    if-nez v10, :cond_8

    .line 189
    .line 190
    invoke-interface {v5}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 191
    .line 192
    .line 193
    move-result-object v5

    .line 194
    :goto_4
    invoke-interface {v5}, Ljava/util/Iterator;->hasNext()Z

    .line 195
    .line 196
    .line 197
    move-result v10

    .line 198
    if-eqz v10, :cond_8

    .line 199
    .line 200
    invoke-interface {v5}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 201
    .line 202
    .line 203
    move-result-object v10

    .line 204
    check-cast v10, Ljava/lang/Character;

    .line 205
    .line 206
    invoke-virtual {v10}, Ljava/lang/Character;->charValue()C

    .line 207
    .line 208
    .line 209
    move-result v10

    .line 210
    invoke-static {v10}, Ljava/lang/Character;->getDirectionality(C)B

    .line 211
    .line 212
    .line 213
    move-result v10

    .line 214
    if-eq v10, v3, :cond_7

    .line 215
    .line 216
    if-eq v10, v2, :cond_7

    .line 217
    .line 218
    goto :goto_4

    .line 219
    :cond_7
    move v2, v3

    .line 220
    goto :goto_5

    .line 221
    :cond_8
    move/from16 v2, p0

    .line 222
    .line 223
    :goto_5
    if-eq v3, v2, :cond_9

    .line 224
    .line 225
    move v5, v13

    .line 226
    goto :goto_6

    .line 227
    :cond_9
    move v5, v14

    .line 228
    :goto_6
    if-eq v3, v2, :cond_a

    .line 229
    .line 230
    move v13, v14

    .line 231
    :cond_a
    if-ne v0, v11, :cond_b

    .line 232
    .line 233
    if-eqz v5, :cond_e

    .line 234
    .line 235
    goto :goto_7

    .line 236
    :cond_b
    if-eqz v13, :cond_e

    .line 237
    .line 238
    :goto_7
    iget-object v0, v1, Lore;->c:Lactr;

    .line 239
    .line 240
    invoke-static {v0, v4}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 241
    .line 242
    .line 243
    move-result v0

    .line 244
    if-nez v0, :cond_c

    .line 245
    .line 246
    iput-wide v6, v1, Lore;->b:J

    .line 247
    .line 248
    iput-object v4, v1, Lore;->c:Lactr;

    .line 249
    .line 250
    :cond_c
    iget-wide v4, v1, Lore;->b:J

    .line 251
    .line 252
    cmp-long v0, v4, v8

    .line 253
    .line 254
    if-lez v0, :cond_e

    .line 255
    .line 256
    const-wide/16 v6, -0x1

    .line 257
    .line 258
    add-long/2addr v4, v6

    .line 259
    iput-wide v4, v1, Lore;->b:J

    .line 260
    .line 261
    goto :goto_8

    .line 262
    :cond_d
    const/16 p0, 0x0

    .line 263
    .line 264
    :cond_e
    move/from16 v3, p0

    .line 265
    .line 266
    :cond_f
    :goto_8
    return v3
.end method
