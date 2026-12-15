.class public final Lpgj;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lxhg;

.field public static final b:Lomh;

.field public static final c:Lomh;


# instance fields
.field public d:I

.field public final e:Lpgg;

.field public final f:Lpge;

.field public final g:Lqhw;

.field public final h:Z

.field public i:I

.field public final j:Ljava/util/LinkedList;

.field public k:I

.field public l:I

.field public m:I

.field public n:I

.field public o:I

.field public p:Lpgi;

.field public q:Lpgi;

.field public r:I

.field public s:Z

.field public t:Lpgo;

.field public u:Z

.field public v:Z

.field public w:Lqpd;

.field public final x:Lpkf;

.field private final y:Lvvk;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/inputcontext/InputContextChangeTracker"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lpgj;->a:Lxhg;

    .line 8
    .line 9
    const-string v0, "max_chars_to_read_before_and_after_cursor"

    .line 10
    .line 11
    const-wide/16 v1, 0x3c

    .line 12
    .line 13
    invoke-static {v0, v1, v2}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    sput-object v0, Lpgj;->b:Lomh;

    .line 18
    .line 19
    const-string v0, "use_initial_surrounding_text_at_restart"

    .line 20
    .line 21
    const/4 v1, 0x0

    .line 22
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 23
    .line 24
    .line 25
    move-result-object v0

    .line 26
    sput-object v0, Lpgj;->c:Lomh;

    .line 27
    .line 28
    return-void
.end method

.method public constructor <init>(Lvvk;Lpkf;Lpgf;Lqhw;Z)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Ljava/util/LinkedList;

    .line 5
    .line 6
    invoke-direct {v0}, Ljava/util/LinkedList;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lpgj;->j:Ljava/util/LinkedList;

    .line 10
    .line 11
    const/4 v0, 0x0

    .line 12
    iput-object v0, p0, Lpgj;->t:Lpgo;

    .line 13
    .line 14
    iput-object p1, p0, Lpgj;->y:Lvvk;

    .line 15
    .line 16
    iput-object p2, p0, Lpgj;->x:Lpkf;

    .line 17
    .line 18
    new-instance p1, Lpgg;

    .line 19
    .line 20
    invoke-direct {p1, p3}, Lpgg;-><init>(Lpgf;)V

    .line 21
    .line 22
    .line 23
    iput-object p1, p0, Lpgj;->e:Lpgg;

    .line 24
    .line 25
    new-instance p1, Lpge;

    .line 26
    .line 27
    invoke-direct {p1}, Lpge;-><init>()V

    .line 28
    .line 29
    .line 30
    iput-object p1, p0, Lpgj;->f:Lpge;

    .line 31
    .line 32
    iput-object p4, p0, Lpgj;->g:Lqhw;

    .line 33
    .line 34
    sget-object p1, Lpgj;->b:Lomh;

    .line 35
    .line 36
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 37
    .line 38
    .line 39
    move-result-object p1

    .line 40
    check-cast p1, Ljava/lang/Long;

    .line 41
    .line 42
    invoke-virtual {p1}, Ljava/lang/Long;->intValue()I

    .line 43
    .line 44
    .line 45
    move-result p1

    .line 46
    iput p1, p0, Lpgj;->d:I

    .line 47
    .line 48
    iput-boolean p5, p0, Lpgj;->h:Z

    .line 49
    .line 50
    return-void
.end method

.method private final A(IIIII)Lpgo;
    .locals 16

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move/from16 v1, p1

    .line 4
    .line 5
    move/from16 v2, p2

    .line 6
    .line 7
    iget-object v3, v0, Lpgj;->f:Lpge;

    .line 8
    .line 9
    move/from16 v4, p5

    .line 10
    .line 11
    invoke-virtual {v3, v1, v2, v4}, Lpge;->c(III)Ljava/lang/CharSequence;

    .line 12
    .line 13
    .line 14
    move-result-object v4

    .line 15
    invoke-interface {v4}, Ljava/lang/CharSequence;->length()I

    .line 16
    .line 17
    .line 18
    move-result v5

    .line 19
    iget v0, v0, Lpgj;->i:I

    .line 20
    .line 21
    add-int/2addr v0, v1

    .line 22
    sub-int v6, p3, v1

    .line 23
    .line 24
    sub-int v7, p4, v1

    .line 25
    .line 26
    const/4 v8, 0x0

    .line 27
    if-ltz v6, :cond_0

    .line 28
    .line 29
    if-ltz v7, :cond_0

    .line 30
    .line 31
    invoke-static {v6, v7}, Ljava/lang/Math;->max(II)I

    .line 32
    .line 33
    .line 34
    move-result v9

    .line 35
    if-le v9, v5, :cond_1

    .line 36
    .line 37
    :cond_0
    sget-object v0, Lpgj;->a:Lxhg;

    .line 38
    .line 39
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 40
    .line 41
    .line 42
    move-result-object v0

    .line 43
    check-cast v0, Lxhd;

    .line 44
    .line 45
    const/16 v9, 0x614

    .line 46
    .line 47
    const-string v10, "InputContextChangeTracker.java"

    .line 48
    .line 49
    const-string v11, "com/google/android/libraries/inputmethod/inputcontext/InputContextChangeTracker"

    .line 50
    .line 51
    const-string v12, "getSubSurroundText"

    .line 52
    .line 53
    invoke-interface {v0, v11, v12, v9, v10}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 54
    .line 55
    .line 56
    move-result-object v0

    .line 57
    move-object v9, v0

    .line 58
    check-cast v9, Lxhd;

    .line 59
    .line 60
    iget-object v0, v3, Lpge;->a:Landroid/text/Editable;

    .line 61
    .line 62
    invoke-interface {v0}, Landroid/text/Editable;->length()I

    .line 63
    .line 64
    .line 65
    move-result v0

    .line 66
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 67
    .line 68
    .line 69
    move-result-object v11

    .line 70
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 71
    .line 72
    .line 73
    move-result-object v12

    .line 74
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 75
    .line 76
    .line 77
    move-result-object v13

    .line 78
    invoke-static/range {p3 .. p3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 79
    .line 80
    .line 81
    move-result-object v14

    .line 82
    invoke-static/range {p4 .. p4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 83
    .line 84
    .line 85
    move-result-object v15

    .line 86
    const-string v10, "Invalid sub surrounding text: contentLength=%s, subStringInContent=[%d, %d], selectionInContent=[%d, %d]"

    .line 87
    .line 88
    invoke-interface/range {v9 .. v15}, Lxhd;->Q(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 89
    .line 90
    .line 91
    invoke-static {v8, v6}, Ljava/lang/Math;->max(II)I

    .line 92
    .line 93
    .line 94
    move-result v0

    .line 95
    invoke-static {v0, v5}, Ljava/lang/Math;->min(II)I

    .line 96
    .line 97
    .line 98
    move-result v6

    .line 99
    invoke-static {v8, v7}, Ljava/lang/Math;->max(II)I

    .line 100
    .line 101
    .line 102
    move-result v0

    .line 103
    invoke-static {v0, v5}, Ljava/lang/Math;->min(II)I

    .line 104
    .line 105
    .line 106
    move-result v7

    .line 107
    const/4 v0, -0x1

    .line 108
    :cond_1
    sget-object v1, Lpgo;->a:Lpgo;

    .line 109
    .line 110
    new-instance v1, Lpgn;

    .line 111
    .line 112
    invoke-direct {v1}, Ljava/lang/Object;-><init>()V

    .line 113
    .line 114
    .line 115
    iput-object v4, v1, Lpgn;->a:Ljava/lang/CharSequence;

    .line 116
    .line 117
    iput v6, v1, Lpgn;->b:I

    .line 118
    .line 119
    iput v7, v1, Lpgn;->c:I

    .line 120
    .line 121
    iput v0, v1, Lpgn;->d:I

    .line 122
    .line 123
    iget-boolean v0, v3, Lpge;->d:Z

    .line 124
    .line 125
    iput-boolean v0, v1, Lpgn;->e:Z

    .line 126
    .line 127
    iget-boolean v0, v3, Lpge;->f:Z

    .line 128
    .line 129
    const/4 v4, 0x1

    .line 130
    if-eqz v0, :cond_2

    .line 131
    .line 132
    invoke-virtual {v3}, Lpge;->a()I

    .line 133
    .line 134
    .line 135
    move-result v0

    .line 136
    if-ge v2, v0, :cond_3

    .line 137
    .line 138
    :cond_2
    move v8, v4

    .line 139
    :cond_3
    iput-boolean v8, v1, Lpgn;->f:Z

    .line 140
    .line 141
    new-instance v0, Lpgo;

    .line 142
    .line 143
    invoke-direct {v0, v1}, Lpgo;-><init>(Lpgn;)V

    .line 144
    .line 145
    .line 146
    return-object v0
.end method

.method private final B(Lpgo;Z)V
    .locals 19

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    sget-object v1, Lpgo;->a:Lpgo;

    .line 4
    .line 5
    if-nez p1, :cond_0

    .line 6
    .line 7
    sget-object v1, Lpgo;->a:Lpgo;

    .line 8
    .line 9
    move-object v6, v1

    .line 10
    goto :goto_0

    .line 11
    :cond_0
    move-object/from16 v6, p1

    .line 12
    .line 13
    :goto_0
    iget-object v1, v0, Lpgj;->f:Lpge;

    .line 14
    .line 15
    iget-boolean v2, v6, Lpgo;->g:Z

    .line 16
    .line 17
    const/4 v7, 0x1

    .line 18
    xor-int/2addr v2, v7

    .line 19
    iget-object v3, v1, Lpge;->a:Landroid/text/Editable;

    .line 20
    .line 21
    invoke-interface {v3}, Landroid/text/Editable;->clear()V

    .line 22
    .line 23
    .line 24
    invoke-interface {v3}, Landroid/text/Editable;->clearSpans()V

    .line 25
    .line 26
    .line 27
    iget-object v4, v6, Lpgo;->b:Ljava/lang/CharSequence;

    .line 28
    .line 29
    const/4 v8, 0x0

    .line 30
    :try_start_0
    invoke-interface {v3, v4}, Landroid/text/Editable;->append(Ljava/lang/CharSequence;)Landroid/text/Editable;

    .line 31
    .line 32
    .line 33
    iput-boolean v7, v1, Lpge;->e:Z
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_0

    .line 34
    .line 35
    goto :goto_1

    .line 36
    :catch_0
    iget-object v3, v1, Lpge;->a:Landroid/text/Editable;

    .line 37
    .line 38
    invoke-interface {v4}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 39
    .line 40
    .line 41
    move-result-object v4

    .line 42
    invoke-interface {v3, v4}, Landroid/text/Editable;->append(Ljava/lang/CharSequence;)Landroid/text/Editable;

    .line 43
    .line 44
    .line 45
    iput-boolean v8, v1, Lpge;->e:Z

    .line 46
    .line 47
    :goto_1
    iget-boolean v3, v6, Lpgo;->f:Z

    .line 48
    .line 49
    iput-boolean v3, v1, Lpge;->d:Z

    .line 50
    .line 51
    iput-boolean v2, v1, Lpge;->f:Z

    .line 52
    .line 53
    invoke-virtual {v1}, Lpge;->d()V

    .line 54
    .line 55
    .line 56
    if-eqz p2, :cond_a

    .line 57
    .line 58
    if-eqz v6, :cond_a

    .line 59
    .line 60
    iget-object v1, v0, Lpgj;->j:Ljava/util/LinkedList;

    .line 61
    .line 62
    invoke-virtual {v1}, Ljava/util/LinkedList;->isEmpty()Z

    .line 63
    .line 64
    .line 65
    move-result v2

    .line 66
    if-nez v2, :cond_1

    .line 67
    .line 68
    invoke-virtual {v1}, Ljava/util/LinkedList;->getLast()Ljava/lang/Object;

    .line 69
    .line 70
    .line 71
    move-result-object v2

    .line 72
    check-cast v2, Lpgh;

    .line 73
    .line 74
    goto :goto_2

    .line 75
    :cond_1
    const/4 v2, 0x0

    .line 76
    :goto_2
    if-eqz v2, :cond_2

    .line 77
    .line 78
    iget-object v3, v2, Lpgh;->b:Lpgc;

    .line 79
    .line 80
    invoke-static {v3}, Lpgc;->d(Lpgc;)Z

    .line 81
    .line 82
    .line 83
    move-result v3

    .line 84
    if-eqz v3, :cond_a

    .line 85
    .line 86
    :cond_2
    iget v12, v0, Lpgj;->m:I

    .line 87
    .line 88
    iget v3, v6, Lpgo;->e:I

    .line 89
    .line 90
    if-ltz v3, :cond_3

    .line 91
    .line 92
    iget v4, v6, Lpgo;->c:I

    .line 93
    .line 94
    add-int/2addr v3, v4

    .line 95
    goto :goto_3

    .line 96
    :cond_3
    move v3, v12

    .line 97
    :goto_3
    invoke-virtual {v6}, Lpgo;->d()I

    .line 98
    .line 99
    .line 100
    move-result v4

    .line 101
    add-int/2addr v4, v3

    .line 102
    if-ne v12, v3, :cond_4

    .line 103
    .line 104
    iget v5, v0, Lpgj;->n:I

    .line 105
    .line 106
    if-eq v5, v4, :cond_a

    .line 107
    .line 108
    :cond_4
    iget v13, v0, Lpgj;->n:I

    .line 109
    .line 110
    if-eq v12, v3, :cond_5

    .line 111
    .line 112
    move v5, v7

    .line 113
    goto :goto_4

    .line 114
    :cond_5
    move v5, v8

    .line 115
    :goto_4
    if-eq v13, v4, :cond_6

    .line 116
    .line 117
    or-int/lit8 v5, v5, 0x2

    .line 118
    .line 119
    :cond_6
    move/from16 v18, v5

    .line 120
    .line 121
    sget-object v5, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 122
    .line 123
    iget v9, v0, Lpgj;->m:I

    .line 124
    .line 125
    invoke-static {v9}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 126
    .line 127
    .line 128
    move-result-object v9

    .line 129
    const/4 v10, 0x5

    .line 130
    new-array v10, v10, [Ljava/lang/Object;

    .line 131
    .line 132
    aput-object v9, v10, v8

    .line 133
    .line 134
    iget v9, v0, Lpgj;->n:I

    .line 135
    .line 136
    invoke-static {v9}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 137
    .line 138
    .line 139
    move-result-object v9

    .line 140
    aput-object v9, v10, v7

    .line 141
    .line 142
    invoke-virtual {v0}, Lpgj;->h()Lpgi;

    .line 143
    .line 144
    .line 145
    move-result-object v9

    .line 146
    const/4 v11, 0x2

    .line 147
    aput-object v9, v10, v11

    .line 148
    .line 149
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 150
    .line 151
    .line 152
    move-result-object v9

    .line 153
    const/4 v11, 0x3

    .line 154
    aput-object v9, v10, v11

    .line 155
    .line 156
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 157
    .line 158
    .line 159
    move-result-object v9

    .line 160
    const/4 v11, 0x4

    .line 161
    aput-object v9, v10, v11

    .line 162
    .line 163
    const-string v9, "fixLyingSelectionRangeFromSurroundingText(): [%d, %d](%s) -> [%d, %d]"

    .line 164
    .line 165
    invoke-static {v5, v9, v10}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 166
    .line 167
    .line 168
    move-result-object v9

    .line 169
    iput v3, v0, Lpgj;->m:I

    .line 170
    .line 171
    iput v4, v0, Lpgj;->n:I

    .line 172
    .line 173
    sub-int v5, v4, v3

    .line 174
    .line 175
    iput v5, v0, Lpgj;->o:I

    .line 176
    .line 177
    if-nez v3, :cond_7

    .line 178
    .line 179
    if-nez v4, :cond_7

    .line 180
    .line 181
    iget v4, v0, Lpgj;->k:I

    .line 182
    .line 183
    if-nez v4, :cond_7

    .line 184
    .line 185
    move v10, v7

    .line 186
    goto :goto_5

    .line 187
    :cond_7
    move v10, v8

    .line 188
    :goto_5
    iget v4, v0, Lpgj;->k:I

    .line 189
    .line 190
    if-lez v4, :cond_8

    .line 191
    .line 192
    iget v5, v0, Lpgj;->l:I

    .line 193
    .line 194
    sub-int v5, v12, v5

    .line 195
    .line 196
    sub-int/2addr v3, v5

    .line 197
    iput v3, v0, Lpgj;->l:I

    .line 198
    .line 199
    add-int/2addr v4, v5

    .line 200
    move v14, v4

    .line 201
    move v15, v5

    .line 202
    goto :goto_6

    .line 203
    :cond_8
    const/4 v5, -0x1

    .line 204
    move v14, v5

    .line 205
    move v15, v14

    .line 206
    :goto_6
    if-eqz v2, :cond_9

    .line 207
    .line 208
    iget-object v3, v2, Lpgh;->b:Lpgc;

    .line 209
    .line 210
    invoke-static {v3}, Lpgc;->d(Lpgc;)Z

    .line 211
    .line 212
    .line 213
    move-result v3

    .line 214
    if-eqz v3, :cond_9

    .line 215
    .line 216
    invoke-virtual {v1}, Ljava/util/LinkedList;->poll()Ljava/lang/Object;

    .line 217
    .line 218
    .line 219
    iget-object v1, v2, Lpgh;->b:Lpgc;

    .line 220
    .line 221
    iget v2, v0, Lpgj;->n:I

    .line 222
    .line 223
    iget v3, v0, Lpgj;->o:I

    .line 224
    .line 225
    iget v4, v0, Lpgj;->k:I

    .line 226
    .line 227
    iget v5, v0, Lpgj;->l:I

    .line 228
    .line 229
    invoke-virtual/range {v0 .. v5}, Lpgj;->t(Lpgc;IIII)V

    .line 230
    .line 231
    .line 232
    :cond_9
    new-instance v1, Lpgi;

    .line 233
    .line 234
    iget v2, v0, Lpgj;->m:I

    .line 235
    .line 236
    iget v3, v0, Lpgj;->n:I

    .line 237
    .line 238
    invoke-direct {v1, v2, v3}, Lpgi;-><init>(II)V

    .line 239
    .line 240
    .line 241
    iput-object v1, v0, Lpgj;->p:Lpgi;

    .line 242
    .line 243
    new-instance v1, Lpgi;

    .line 244
    .line 245
    invoke-direct {v1, v15, v14}, Lpgi;-><init>(II)V

    .line 246
    .line 247
    .line 248
    iput-object v1, v0, Lpgj;->q:Lpgi;

    .line 249
    .line 250
    move-object v1, v9

    .line 251
    iget-object v9, v0, Lpgj;->y:Lvvk;

    .line 252
    .line 253
    sget-object v2, Lpgb;->d:Lpgb;

    .line 254
    .line 255
    new-instance v3, Lwza;

    .line 256
    .line 257
    invoke-direct {v3, v11}, Lwza;-><init>(I)V

    .line 258
    .line 259
    .line 260
    invoke-static {v2, v3}, Lpjh;->k(Lpgb;Lwza;)Lpgc;

    .line 261
    .line 262
    .line 263
    move-result-object v2

    .line 264
    move/from16 v17, v14

    .line 265
    .line 266
    iget v14, v0, Lpgj;->m:I

    .line 267
    .line 268
    move/from16 v16, v15

    .line 269
    .line 270
    iget v15, v0, Lpgj;->n:I

    .line 271
    .line 272
    move v11, v10

    .line 273
    move-object v10, v2

    .line 274
    invoke-virtual/range {v9 .. v17}, Lvvk;->a(Lpgc;ZIIIIII)V

    .line 275
    .line 276
    .line 277
    iget-object v2, v0, Lpgj;->g:Lqhw;

    .line 278
    .line 279
    sget-object v3, Lpgk;->e:Lpgk;

    .line 280
    .line 281
    invoke-static/range {v18 .. v18}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 282
    .line 283
    .line 284
    move-result-object v4

    .line 285
    new-array v5, v7, [Ljava/lang/Object;

    .line 286
    .line 287
    aput-object v4, v5, v8

    .line 288
    .line 289
    invoke-interface {v2, v3, v5}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 290
    .line 291
    .line 292
    sget-object v2, Lpgj;->a:Lxhg;

    .line 293
    .line 294
    invoke-virtual {v2}, Lxgw;->b()Lxhu;

    .line 295
    .line 296
    .line 297
    move-result-object v2

    .line 298
    check-cast v2, Lxhd;

    .line 299
    .line 300
    const/16 v3, 0x727

    .line 301
    .line 302
    const-string v4, "InputContextChangeTracker.java"

    .line 303
    .line 304
    const-string v5, "com/google/android/libraries/inputmethod/inputcontext/InputContextChangeTracker"

    .line 305
    .line 306
    const-string v7, "fixLyingSelectionRangeFromSurroundingText"

    .line 307
    .line 308
    invoke-interface {v2, v5, v7, v3, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 309
    .line 310
    .line 311
    move-result-object v2

    .line 312
    check-cast v2, Lxhd;

    .line 313
    .line 314
    invoke-virtual {v0}, Lpgj;->h()Lpgi;

    .line 315
    .line 316
    .line 317
    move-result-object v3

    .line 318
    const-string v4, "%s(%s)"

    .line 319
    .line 320
    invoke-interface {v2, v4, v1, v3}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 321
    .line 322
    .line 323
    :cond_a
    invoke-virtual {v0}, Lpgj;->f()I

    .line 324
    .line 325
    .line 326
    move-result v1

    .line 327
    iget v2, v6, Lpgo;->c:I

    .line 328
    .line 329
    sub-int/2addr v1, v2

    .line 330
    invoke-static {v8, v1}, Ljava/lang/Math;->max(II)I

    .line 331
    .line 332
    .line 333
    move-result v1

    .line 334
    iput v1, v0, Lpgj;->i:I

    .line 335
    .line 336
    return-void
.end method

.method private static z(III)I
    .locals 0

    .line 1
    if-le p0, p1, :cond_1

    .line 2
    .line 3
    if-gt p0, p2, :cond_0

    .line 4
    .line 5
    move p0, p1

    .line 6
    goto :goto_0

    .line 7
    :cond_0
    sub-int/2addr p2, p1

    .line 8
    sub-int/2addr p0, p2

    .line 9
    :cond_1
    :goto_0
    return p0
.end method


# virtual methods
.method public final a(I)I
    .locals 8

    .line 1
    sget-object v0, Lpgk;->c:Lpgk;

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    new-array v1, v1, [Ljava/lang/Object;

    .line 5
    .line 6
    sget-object v2, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 7
    .line 8
    const/4 v3, 0x0

    .line 9
    aput-object v2, v1, v3

    .line 10
    .line 11
    iget-object v2, p0, Lpgj;->g:Lqhw;

    .line 12
    .line 13
    invoke-interface {v2, v0, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 14
    .line 15
    .line 16
    const-string v0, "InputConnectionWrapper.getCursorCapsModeFromInputConnection"

    .line 17
    .line 18
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 19
    .line 20
    .line 21
    iget-object p0, p0, Lpgj;->e:Lpgg;

    .line 22
    .line 23
    iget-object p0, p0, Lpgg;->a:Lpgf;

    .line 24
    .line 25
    check-cast p0, Lpfv;

    .line 26
    .line 27
    iget-object p0, p0, Lpfv;->a:Lpfw;

    .line 28
    .line 29
    :try_start_0
    iget-object v0, p0, Lpfw;->j:Lpfe;

    .line 30
    .line 31
    if-eqz v0, :cond_1

    .line 32
    .line 33
    sget-object v1, Lnhz;->a:Lmph;

    .line 34
    .line 35
    invoke-interface {v1}, Lmph;->d()Lj$/time/Duration;

    .line 36
    .line 37
    .line 38
    move-result-object v2

    .line 39
    invoke-virtual {v2}, Lj$/time/Duration;->toMillis()J

    .line 40
    .line 41
    .line 42
    move-result-wide v4

    .line 43
    move-object v2, v0

    .line 44
    check-cast v2, Lpfp;

    .line 45
    .line 46
    invoke-virtual {v2}, Lpfp;->n()Landroid/view/inputmethod/InputConnection;

    .line 47
    .line 48
    .line 49
    move-result-object v2

    .line 50
    const/4 v6, 0x5

    .line 51
    if-nez v2, :cond_0

    .line 52
    .line 53
    const/4 p1, 0x0

    .line 54
    invoke-static {p1}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 55
    .line 56
    .line 57
    move-result-object p1

    .line 58
    goto :goto_0

    .line 59
    :cond_0
    new-instance v7, Lhok;

    .line 60
    .line 61
    invoke-direct {v7, v2, p1, v6}, Lhok;-><init>(Ljava/lang/Object;II)V

    .line 62
    .line 63
    .line 64
    check-cast v0, Lpfp;

    .line 65
    .line 66
    invoke-virtual {v0, v7}, Lpfp;->o(Ljava/util/concurrent/Callable;)Lycb;

    .line 67
    .line 68
    .line 69
    move-result-object p1

    .line 70
    :goto_0
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 71
    .line 72
    .line 73
    move-result-object v0

    .line 74
    iget-object p0, p0, Lpfw;->k:Lqhw;

    .line 75
    .line 76
    invoke-static {p1, v0, v3, p0, v6}, Lpfw;->e(Lycb;Ljava/lang/Object;ZLqhw;I)Ljava/lang/Object;

    .line 77
    .line 78
    .line 79
    move-result-object p1

    .line 80
    check-cast p1, Ljava/lang/Integer;

    .line 81
    .line 82
    sget-object v0, Lpft;->d:Lpft;

    .line 83
    .line 84
    invoke-interface {v1}, Lmph;->d()Lj$/time/Duration;

    .line 85
    .line 86
    .line 87
    move-result-object v1

    .line 88
    invoke-virtual {v1}, Lj$/time/Duration;->toMillis()J

    .line 89
    .line 90
    .line 91
    move-result-wide v1

    .line 92
    sub-long/2addr v1, v4

    .line 93
    invoke-static {p0, v0, v1, v2}, Lpfw;->k(Lqhw;Lqif;J)V

    .line 94
    .line 95
    .line 96
    if-eqz p1, :cond_1

    .line 97
    .line 98
    invoke-virtual {p1}, Ljava/lang/Integer;->intValue()I

    .line 99
    .line 100
    .line 101
    move-result v3
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 102
    :cond_1
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 103
    .line 104
    .line 105
    return v3

    .line 106
    :catchall_0
    move-exception p0

    .line 107
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 108
    .line 109
    .line 110
    throw p0
.end method

.method public final b()I
    .locals 2

    .line 1
    iget-object v0, p0, Lpgj;->j:Ljava/util/LinkedList;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/util/LinkedList;->isEmpty()Z

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    iget p0, p0, Lpgj;->k:I

    .line 10
    .line 11
    goto :goto_0

    .line 12
    :cond_0
    invoke-virtual {v0}, Ljava/util/LinkedList;->getLast()Ljava/lang/Object;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    check-cast p0, Lpgh;

    .line 17
    .line 18
    iget p0, p0, Lpgh;->e:I

    .line 19
    .line 20
    :goto_0
    return p0
.end method

.method public final c()I
    .locals 2

    .line 1
    iget-object v0, p0, Lpgj;->j:Ljava/util/LinkedList;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/util/LinkedList;->isEmpty()Z

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    iget p0, p0, Lpgj;->l:I

    .line 10
    .line 11
    goto :goto_0

    .line 12
    :cond_0
    invoke-virtual {v0}, Ljava/util/LinkedList;->getLast()Ljava/lang/Object;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    check-cast p0, Lpgh;

    .line 17
    .line 18
    iget p0, p0, Lpgh;->f:I

    .line 19
    .line 20
    :goto_0
    return p0
.end method

.method public final d()I
    .locals 2

    .line 1
    iget-object v0, p0, Lpgj;->j:Ljava/util/LinkedList;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/util/LinkedList;->isEmpty()Z

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    iget p0, p0, Lpgj;->n:I

    .line 10
    .line 11
    goto :goto_0

    .line 12
    :cond_0
    invoke-virtual {v0}, Ljava/util/LinkedList;->getLast()Ljava/lang/Object;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    check-cast p0, Lpgh;

    .line 17
    .line 18
    iget p0, p0, Lpgh;->c:I

    .line 19
    .line 20
    :goto_0
    return p0
.end method

.method public final e()I
    .locals 2

    .line 1
    iget-object v0, p0, Lpgj;->j:Ljava/util/LinkedList;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/util/LinkedList;->isEmpty()Z

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    iget p0, p0, Lpgj;->o:I

    .line 10
    .line 11
    goto :goto_0

    .line 12
    :cond_0
    invoke-virtual {v0}, Ljava/util/LinkedList;->getLast()Ljava/lang/Object;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    check-cast p0, Lpgh;

    .line 17
    .line 18
    iget p0, p0, Lpgh;->d:I

    .line 19
    .line 20
    :goto_0
    return p0
.end method

.method public final f()I
    .locals 1

    .line 1
    invoke-virtual {p0}, Lpgj;->d()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    invoke-virtual {p0}, Lpgj;->e()I

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    sub-int/2addr v0, p0

    .line 10
    return v0
.end method

.method public final g()Lpgi;
    .locals 2

    .line 1
    invoke-virtual {p0}, Lpgj;->f()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    invoke-virtual {p0}, Lpgj;->c()I

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    sub-int/2addr v0, v1

    .line 10
    invoke-virtual {p0}, Lpgj;->b()I

    .line 11
    .line 12
    .line 13
    move-result p0

    .line 14
    add-int/2addr p0, v0

    .line 15
    new-instance v1, Lpgi;

    .line 16
    .line 17
    invoke-direct {v1, v0, p0}, Lpgi;-><init>(II)V

    .line 18
    .line 19
    .line 20
    return-object v1
.end method

.method public final h()Lpgi;
    .locals 2

    .line 1
    invoke-virtual {p0}, Lpgj;->d()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    invoke-virtual {p0}, Lpgj;->e()I

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    sub-int p0, v0, p0

    .line 10
    .line 11
    new-instance v1, Lpgi;

    .line 12
    .line 13
    invoke-direct {v1, p0, v0}, Lpgi;-><init>(II)V

    .line 14
    .line 15
    .line 16
    return-object v1
.end method

.method public final i(III)Lpgo;
    .locals 17

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move/from16 v1, p2

    .line 4
    .line 5
    move/from16 v5, p3

    .line 6
    .line 7
    const-string v2, "InputContextChangeTracker.getSurroundingText"

    .line 8
    .line 9
    invoke-static {v2}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 10
    .line 11
    .line 12
    const/4 v2, 0x1

    .line 13
    const/4 v3, -0x1

    .line 14
    move/from16 v4, p1

    .line 15
    .line 16
    if-ne v4, v3, :cond_2

    .line 17
    .line 18
    if-ne v1, v3, :cond_1

    .line 19
    .line 20
    :try_start_0
    iget-boolean v1, v0, Lpgj;->s:Z

    .line 21
    .line 22
    if-nez v1, :cond_0

    .line 23
    .line 24
    sget-object v0, Lpgo;->a:Lpgo;

    .line 25
    .line 26
    goto/16 :goto_6

    .line 27
    .line 28
    :cond_0
    sget-object v1, Lpgo;->a:Lpgo;

    .line 29
    .line 30
    new-instance v1, Lpgn;

    .line 31
    .line 32
    invoke-direct {v1}, Ljava/lang/Object;-><init>()V

    .line 33
    .line 34
    .line 35
    iget-object v3, v0, Lpgj;->f:Lpge;

    .line 36
    .line 37
    invoke-virtual {v3}, Lpge;->b()Ljava/lang/CharSequence;

    .line 38
    .line 39
    .line 40
    move-result-object v4

    .line 41
    iput-object v4, v1, Lpgn;->a:Ljava/lang/CharSequence;

    .line 42
    .line 43
    invoke-virtual {v0}, Lpgj;->f()I

    .line 44
    .line 45
    .line 46
    move-result v4

    .line 47
    iget v5, v0, Lpgj;->i:I

    .line 48
    .line 49
    sub-int/2addr v4, v5

    .line 50
    iput v4, v1, Lpgn;->b:I

    .line 51
    .line 52
    invoke-virtual {v0}, Lpgj;->d()I

    .line 53
    .line 54
    .line 55
    move-result v4

    .line 56
    iget v0, v0, Lpgj;->i:I

    .line 57
    .line 58
    sub-int/2addr v4, v0

    .line 59
    iput v4, v1, Lpgn;->c:I

    .line 60
    .line 61
    iput v0, v1, Lpgn;->d:I

    .line 62
    .line 63
    iget-boolean v0, v3, Lpge;->d:Z

    .line 64
    .line 65
    iput-boolean v0, v1, Lpgn;->e:Z

    .line 66
    .line 67
    iget-boolean v0, v3, Lpge;->f:Z

    .line 68
    .line 69
    xor-int/2addr v0, v2

    .line 70
    iput-boolean v0, v1, Lpgn;->f:Z

    .line 71
    .line 72
    new-instance v0, Lpgo;

    .line 73
    .line 74
    invoke-direct {v0, v1}, Lpgo;-><init>(Lpgn;)V

    .line 75
    .line 76
    .line 77
    goto/16 :goto_6

    .line 78
    .line 79
    :cond_1
    move v4, v3

    .line 80
    :cond_2
    const/4 v6, 0x0

    .line 81
    invoke-static {v6, v4}, Ljava/lang/Math;->max(II)I

    .line 82
    .line 83
    .line 84
    move-result v4

    .line 85
    invoke-static {v6, v1}, Ljava/lang/Math;->max(II)I

    .line 86
    .line 87
    .line 88
    move-result v1

    .line 89
    iget-boolean v7, v0, Lpgj;->s:Z

    .line 90
    .line 91
    if-nez v7, :cond_3

    .line 92
    .line 93
    iget-object v0, v0, Lpgj;->e:Lpgg;

    .line 94
    .line 95
    invoke-virtual {v0, v4, v1, v5}, Lpgg;->a(III)Lpgo;

    .line 96
    .line 97
    .line 98
    move-result-object v0

    .line 99
    sget-object v1, Lpgo;->a:Lpgo;

    .line 100
    .line 101
    if-nez v0, :cond_11

    .line 102
    .line 103
    sget-object v0, Lpgo;->a:Lpgo;

    .line 104
    .line 105
    goto/16 :goto_6

    .line 106
    .line 107
    :cond_3
    invoke-virtual {v0}, Lpgj;->f()I

    .line 108
    .line 109
    .line 110
    move-result v7

    .line 111
    invoke-virtual {v0}, Lpgj;->d()I

    .line 112
    .line 113
    .line 114
    move-result v8

    .line 115
    iget v9, v0, Lpgj;->d:I

    .line 116
    .line 117
    invoke-static {v4, v9}, Ljava/lang/Math;->max(II)I

    .line 118
    .line 119
    .line 120
    move-result v9

    .line 121
    iget v10, v0, Lpgj;->d:I

    .line 122
    .line 123
    invoke-static {v1, v10}, Ljava/lang/Math;->max(II)I

    .line 124
    .line 125
    .line 126
    move-result v10

    .line 127
    iget v11, v0, Lpgj;->i:I

    .line 128
    .line 129
    sub-int v11, v7, v11

    .line 130
    .line 131
    invoke-static {v4, v7}, Ljava/lang/Math;->min(II)I

    .line 132
    .line 133
    .line 134
    move-result v12

    .line 135
    sub-int v12, v11, v12

    .line 136
    .line 137
    iget v13, v0, Lpgj;->i:I

    .line 138
    .line 139
    sub-int v13, v8, v13

    .line 140
    .line 141
    add-int v14, v13, v1

    .line 142
    .line 143
    if-ltz v11, :cond_4

    .line 144
    .line 145
    if-ltz v12, :cond_4

    .line 146
    .line 147
    move v15, v6

    .line 148
    goto :goto_0

    .line 149
    :cond_4
    move v15, v2

    .line 150
    :goto_0
    iget-object v3, v0, Lpgj;->e:Lpgg;

    .line 151
    .line 152
    iget-boolean v6, v3, Lpgg;->b:Z

    .line 153
    .line 154
    if-nez v6, :cond_6

    .line 155
    .line 156
    if-ltz v13, :cond_5

    .line 157
    .line 158
    iget-object v6, v0, Lpgj;->f:Lpge;

    .line 159
    .line 160
    invoke-virtual {v6}, Lpge;->a()I

    .line 161
    .line 162
    .line 163
    move-result v2

    .line 164
    if-le v14, v2, :cond_6

    .line 165
    .line 166
    iget-boolean v2, v6, Lpge;->f:Z

    .line 167
    .line 168
    if-nez v2, :cond_6

    .line 169
    .line 170
    :cond_5
    const/4 v2, 0x1

    .line 171
    goto :goto_1

    .line 172
    :cond_6
    const/4 v2, 0x0

    .line 173
    :goto_1
    if-eqz v15, :cond_7

    .line 174
    .line 175
    if-nez v2, :cond_9

    .line 176
    .line 177
    const/4 v2, 0x0

    .line 178
    :cond_7
    if-nez v15, :cond_8

    .line 179
    .line 180
    if-nez v2, :cond_8

    .line 181
    .line 182
    const/4 v6, 0x0

    .line 183
    goto :goto_2

    .line 184
    :cond_8
    const/4 v6, 0x1

    .line 185
    :goto_2
    invoke-virtual {v0, v5, v6}, Lpgj;->u(IZ)Z

    .line 186
    .line 187
    .line 188
    move-result v6

    .line 189
    if-eqz v6, :cond_c

    .line 190
    .line 191
    :cond_9
    const/4 v6, 0x1

    .line 192
    invoke-virtual {v3, v9, v10, v6}, Lpgg;->a(III)Lpgo;

    .line 193
    .line 194
    .line 195
    move-result-object v2

    .line 196
    const/4 v3, 0x0

    .line 197
    invoke-direct {v0, v2, v3}, Lpgj;->B(Lpgo;Z)V

    .line 198
    .line 199
    .line 200
    sget-object v3, Lpgb;->f:Lpgb;

    .line 201
    .line 202
    new-instance v5, Lwza;

    .line 203
    .line 204
    const/4 v6, 0x4

    .line 205
    invoke-direct {v5, v6}, Lwza;-><init>(I)V

    .line 206
    .line 207
    .line 208
    invoke-static {v3, v5}, Lpjh;->k(Lpgb;Lwza;)Lpgc;

    .line 209
    .line 210
    .line 211
    move-result-object v3

    .line 212
    invoke-virtual {v0, v3}, Lpgj;->k(Lpgc;)V

    .line 213
    .line 214
    .line 215
    if-nez v2, :cond_a

    .line 216
    .line 217
    sget-object v0, Lpgo;->a:Lpgo;

    .line 218
    .line 219
    goto/16 :goto_6

    .line 220
    .line 221
    :cond_a
    iget v3, v2, Lpgo;->e:I

    .line 222
    .line 223
    const/4 v5, -0x1

    .line 224
    if-ne v3, v5, :cond_b

    .line 225
    .line 226
    invoke-virtual {v2}, Lpgo;->f()Lpgn;

    .line 227
    .line 228
    .line 229
    move-result-object v2

    .line 230
    iget v0, v0, Lpgj;->i:I

    .line 231
    .line 232
    iput v0, v2, Lpgn;->d:I

    .line 233
    .line 234
    new-instance v0, Lpgo;

    .line 235
    .line 236
    invoke-direct {v0, v2}, Lpgo;-><init>(Lpgn;)V

    .line 237
    .line 238
    .line 239
    move-object v2, v0

    .line 240
    :cond_b
    invoke-virtual {v2, v4, v1}, Lpgo;->k(II)Lpgo;

    .line 241
    .line 242
    .line 243
    move-result-object v0

    .line 244
    goto/16 :goto_6

    .line 245
    .line 246
    :cond_c
    const/4 v6, 0x1

    .line 247
    if-nez v15, :cond_f

    .line 248
    .line 249
    if-nez v2, :cond_d

    .line 250
    .line 251
    iget-object v1, v0, Lpgj;->f:Lpge;

    .line 252
    .line 253
    invoke-virtual {v1}, Lpge;->a()I

    .line 254
    .line 255
    .line 256
    move-result v1

    .line 257
    invoke-static {v14, v1}, Ljava/lang/Math;->min(II)I

    .line 258
    .line 259
    .line 260
    move-result v2

    .line 261
    move v3, v11

    .line 262
    move v1, v12

    .line 263
    move v4, v13

    .line 264
    invoke-direct/range {v0 .. v5}, Lpgj;->A(IIIII)Lpgo;

    .line 265
    .line 266
    .line 267
    move-result-object v0

    .line 268
    goto/16 :goto_6

    .line 269
    .line 270
    :cond_d
    move v4, v13

    .line 271
    invoke-virtual {v3, v10, v5}, Lpgg;->b(II)Ljava/lang/CharSequence;

    .line 272
    .line 273
    .line 274
    move-result-object v2

    .line 275
    iget-object v7, v0, Lpgj;->f:Lpge;

    .line 276
    .line 277
    iget-object v9, v7, Lpge;->a:Landroid/text/Editable;

    .line 278
    .line 279
    invoke-interface {v9}, Landroid/text/Editable;->length()I

    .line 280
    .line 281
    .line 282
    move-result v9

    .line 283
    invoke-virtual {v7, v4, v9, v2}, Lpge;->i(IILjava/lang/CharSequence;)V

    .line 284
    .line 285
    .line 286
    iget-boolean v3, v3, Lpgg;->b:Z

    .line 287
    .line 288
    if-nez v3, :cond_e

    .line 289
    .line 290
    if-eqz v2, :cond_e

    .line 291
    .line 292
    invoke-interface {v2}, Ljava/lang/CharSequence;->length()I

    .line 293
    .line 294
    .line 295
    move-result v2

    .line 296
    if-ge v2, v10, :cond_e

    .line 297
    .line 298
    move v2, v6

    .line 299
    goto :goto_3

    .line 300
    :cond_e
    const/4 v2, 0x0

    .line 301
    :goto_3
    iput-boolean v2, v7, Lpge;->f:Z

    .line 302
    .line 303
    goto :goto_5

    .line 304
    :cond_f
    invoke-virtual {v3, v9, v5}, Lpgg;->d(II)Ljava/lang/CharSequence;

    .line 305
    .line 306
    .line 307
    move-result-object v2

    .line 308
    iget-object v3, v0, Lpgj;->f:Lpge;

    .line 309
    .line 310
    const/4 v6, 0x0

    .line 311
    invoke-virtual {v3, v6, v11, v2}, Lpge;->i(IILjava/lang/CharSequence;)V

    .line 312
    .line 313
    .line 314
    if-eqz v2, :cond_10

    .line 315
    .line 316
    invoke-interface {v2}, Ljava/lang/CharSequence;->length()I

    .line 317
    .line 318
    .line 319
    move-result v2

    .line 320
    goto :goto_4

    .line 321
    :cond_10
    move v2, v6

    .line 322
    :goto_4
    sub-int v2, v7, v2

    .line 323
    .line 324
    invoke-static {v2, v6}, Ljava/lang/Math;->max(II)I

    .line 325
    .line 326
    .line 327
    move-result v2

    .line 328
    iput v2, v0, Lpgj;->i:I

    .line 329
    .line 330
    sub-int v11, v7, v2

    .line 331
    .line 332
    invoke-static {v4, v7}, Ljava/lang/Math;->min(II)I

    .line 333
    .line 334
    .line 335
    move-result v2

    .line 336
    sub-int v12, v11, v2

    .line 337
    .line 338
    :goto_5
    move v3, v11

    .line 339
    sget-object v2, Lpgb;->f:Lpgb;

    .line 340
    .line 341
    new-instance v4, Lwza;

    .line 342
    .line 343
    const/4 v6, 0x4

    .line 344
    invoke-direct {v4, v6}, Lwza;-><init>(I)V

    .line 345
    .line 346
    .line 347
    invoke-static {v2, v4}, Lpjh;->k(Lpgb;Lwza;)Lpgc;

    .line 348
    .line 349
    .line 350
    move-result-object v2

    .line 351
    invoke-virtual {v0, v2}, Lpgj;->k(Lpgc;)V

    .line 352
    .line 353
    .line 354
    const/4 v6, 0x0

    .line 355
    invoke-static {v6, v12}, Ljava/lang/Math;->max(II)I

    .line 356
    .line 357
    .line 358
    move-result v2

    .line 359
    iget v4, v0, Lpgj;->i:I

    .line 360
    .line 361
    sub-int v4, v8, v4

    .line 362
    .line 363
    add-int/2addr v1, v4

    .line 364
    iget-object v6, v0, Lpgj;->f:Lpge;

    .line 365
    .line 366
    invoke-virtual {v6}, Lpge;->a()I

    .line 367
    .line 368
    .line 369
    move-result v6

    .line 370
    invoke-static {v1, v6}, Ljava/lang/Math;->min(II)I

    .line 371
    .line 372
    .line 373
    move-result v1

    .line 374
    move/from16 v16, v2

    .line 375
    .line 376
    move v2, v1

    .line 377
    move/from16 v1, v16

    .line 378
    .line 379
    invoke-direct/range {v0 .. v5}, Lpgj;->A(IIIII)Lpgo;

    .line 380
    .line 381
    .line 382
    move-result-object v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 383
    :cond_11
    :goto_6
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 384
    .line 385
    .line 386
    return-object v0

    .line 387
    :catchall_0
    move-exception v0

    .line 388
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 389
    .line 390
    .line 391
    throw v0
.end method

.method public final j(IIII)Lpgo;
    .locals 4

    .line 1
    iget-object v0, p0, Lpgj;->t:Lpgo;

    .line 2
    .line 3
    iget-object v1, p0, Lpgj;->e:Lpgg;

    .line 4
    .line 5
    const/4 v2, 0x1

    .line 6
    const/4 v3, 0x0

    .line 7
    if-nez v0, :cond_0

    .line 8
    .line 9
    invoke-virtual {v1, p1, p2, v2}, Lpgg;->a(III)Lpgo;

    .line 10
    .line 11
    .line 12
    move-result-object p1

    .line 13
    goto :goto_0

    .line 14
    :cond_0
    iget-boolean p1, v1, Lpgg;->b:Z

    .line 15
    .line 16
    if-eqz p1, :cond_1

    .line 17
    .line 18
    iget p1, v0, Lpgo;->c:I

    .line 19
    .line 20
    invoke-virtual {v0, p1, v3}, Lpgo;->k(II)Lpgo;

    .line 21
    .line 22
    .line 23
    move-result-object p1

    .line 24
    iget-boolean p2, p1, Lpgo;->g:Z

    .line 25
    .line 26
    if-eqz p2, :cond_2

    .line 27
    .line 28
    invoke-virtual {p1}, Lpgo;->f()Lpgn;

    .line 29
    .line 30
    .line 31
    move-result-object p1

    .line 32
    iput-boolean v3, p1, Lpgn;->f:Z

    .line 33
    .line 34
    new-instance p2, Lpgo;

    .line 35
    .line 36
    invoke-direct {p2, p1}, Lpgo;-><init>(Lpgn;)V

    .line 37
    .line 38
    .line 39
    move-object p1, p2

    .line 40
    goto :goto_0

    .line 41
    :cond_1
    move-object p1, v0

    .line 42
    :cond_2
    :goto_0
    const/4 p2, -0x1

    .line 43
    if-eq p3, p2, :cond_3

    .line 44
    .line 45
    if-eq p4, p2, :cond_3

    .line 46
    .line 47
    if-eqz p1, :cond_3

    .line 48
    .line 49
    iget p4, p1, Lpgo;->e:I

    .line 50
    .line 51
    if-ne p4, p2, :cond_3

    .line 52
    .line 53
    invoke-virtual {p1}, Lpgo;->f()Lpgn;

    .line 54
    .line 55
    .line 56
    move-result-object p2

    .line 57
    iget p1, p1, Lpgo;->c:I

    .line 58
    .line 59
    sub-int/2addr p3, p1

    .line 60
    iput p3, p2, Lpgn;->d:I

    .line 61
    .line 62
    new-instance p1, Lpgo;

    .line 63
    .line 64
    invoke-direct {p1, p2}, Lpgo;-><init>(Lpgn;)V

    .line 65
    .line 66
    .line 67
    :cond_3
    iget-boolean p2, p0, Lpgj;->u:Z

    .line 68
    .line 69
    invoke-direct {p0, p1, p2}, Lpgj;->B(Lpgo;Z)V

    .line 70
    .line 71
    .line 72
    iput-boolean v3, p0, Lpgj;->u:Z

    .line 73
    .line 74
    sget p2, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 75
    .line 76
    const/16 p3, 0x1e

    .line 77
    .line 78
    if-lt p2, p3, :cond_5

    .line 79
    .line 80
    iget-object p2, p0, Lpgj;->g:Lqhw;

    .line 81
    .line 82
    sget-object p3, Lpgk;->a:Lpgk;

    .line 83
    .line 84
    if-eqz v0, :cond_4

    .line 85
    .line 86
    move p4, v2

    .line 87
    goto :goto_1

    .line 88
    :cond_4
    move p4, v3

    .line 89
    :goto_1
    invoke-static {p4}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 90
    .line 91
    .line 92
    move-result-object p4

    .line 93
    new-array v0, v2, [Ljava/lang/Object;

    .line 94
    .line 95
    aput-object p4, v0, v3

    .line 96
    .line 97
    invoke-interface {p2, p3, v0}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 98
    .line 99
    .line 100
    :cond_5
    invoke-virtual {p0}, Lpgj;->s()V

    .line 101
    .line 102
    .line 103
    return-object p1
.end method

.method public final k(Lpgc;)V
    .locals 12

    .line 1
    iget v0, p0, Lpgj;->r:I

    .line 2
    .line 3
    if-gtz v0, :cond_2

    .line 4
    .line 5
    invoke-virtual {p0}, Lpgj;->h()Lpgi;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    invoke-virtual {p0}, Lpgj;->g()Lpgi;

    .line 10
    .line 11
    .line 12
    move-result-object v1

    .line 13
    invoke-virtual {v1}, Lpgi;->b()Z

    .line 14
    .line 15
    .line 16
    move-result v2

    .line 17
    iget-object v3, p0, Lpgj;->x:Lpkf;

    .line 18
    .line 19
    iget-object v4, p0, Lpgj;->f:Lpge;

    .line 20
    .line 21
    iget v5, v0, Lpgi;->a:I

    .line 22
    .line 23
    invoke-virtual {v4}, Lpge;->b()Ljava/lang/CharSequence;

    .line 24
    .line 25
    .line 26
    move-result-object v6

    .line 27
    iget v9, p0, Lpgj;->i:I

    .line 28
    .line 29
    sub-int v7, v5, v9

    .line 30
    .line 31
    iget v0, v0, Lpgi;->b:I

    .line 32
    .line 33
    sub-int v8, v0, v9

    .line 34
    .line 35
    iget-boolean v10, v4, Lpge;->d:Z

    .line 36
    .line 37
    iget-boolean v0, v4, Lpge;->f:Z

    .line 38
    .line 39
    const/4 v4, 0x1

    .line 40
    xor-int/lit8 v11, v0, 0x1

    .line 41
    .line 42
    invoke-static/range {v6 .. v11}, Lpgo;->h(Ljava/lang/CharSequence;IIIZZ)Lpgo;

    .line 43
    .line 44
    .line 45
    move-result-object v0

    .line 46
    if-nez v2, :cond_0

    .line 47
    .line 48
    iget v2, v1, Lpgi;->a:I

    .line 49
    .line 50
    iget v5, p0, Lpgj;->i:I

    .line 51
    .line 52
    sub-int/2addr v2, v5

    .line 53
    iget v1, v1, Lpgi;->b:I

    .line 54
    .line 55
    iget v5, p0, Lpgj;->i:I

    .line 56
    .line 57
    sub-int/2addr v1, v5

    .line 58
    goto :goto_0

    .line 59
    :cond_0
    const/4 v2, -0x1

    .line 60
    move v1, v2

    .line 61
    :goto_0
    new-instance v5, Lpfx;

    .line 62
    .line 63
    invoke-direct {v5, p1, v0, v2, v1}, Lpfx;-><init>(Lpgc;Lpgo;II)V

    .line 64
    .line 65
    .line 66
    iget-boolean v0, v3, Lpkf;->a:Z

    .line 67
    .line 68
    if-eqz v0, :cond_1

    .line 69
    .line 70
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 71
    .line 72
    .line 73
    move-result-object v0

    .line 74
    new-instance v1, Lpgm;

    .line 75
    .line 76
    invoke-static {}, Lpgm;->c()Lpfx;

    .line 77
    .line 78
    .line 79
    move-result-object v2

    .line 80
    invoke-direct {v1, v5, v2}, Lpgm;-><init>(Lpfx;Lpfx;)V

    .line 81
    .line 82
    .line 83
    const-string v2, "InputContextNotification.notifyAppInputContextChanged->NotificationCenter.notify"

    .line 84
    .line 85
    invoke-static {v2}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 86
    .line 87
    .line 88
    :try_start_0
    invoke-virtual {v0, v1}, Lqpm;->k(Lqph;)Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 89
    .line 90
    .line 91
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 92
    .line 93
    .line 94
    goto :goto_1

    .line 95
    :catchall_0
    move-exception v0

    .line 96
    move-object p0, v0

    .line 97
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 98
    .line 99
    .line 100
    throw p0

    .line 101
    :cond_1
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 102
    .line 103
    .line 104
    move-result-object v0

    .line 105
    new-instance v1, Lpgm;

    .line 106
    .line 107
    invoke-static {}, Lpgm;->a()Lpfx;

    .line 108
    .line 109
    .line 110
    move-result-object v2

    .line 111
    invoke-direct {v1, v2, v5}, Lpgm;-><init>(Lpfx;Lpfx;)V

    .line 112
    .line 113
    .line 114
    const-string v2, "InputContextNotification.notifyImeInputContextChanged->NotificationCenter.notify"

    .line 115
    .line 116
    invoke-static {v2}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 117
    .line 118
    .line 119
    :try_start_1
    invoke-virtual {v0, v1}, Lqpm;->k(Lqph;)Z
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 120
    .line 121
    .line 122
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 123
    .line 124
    .line 125
    :goto_1
    iget-object p0, p0, Lpgj;->g:Lqhw;

    .line 126
    .line 127
    sget-object v0, Lpgk;->d:Lpgk;

    .line 128
    .line 129
    new-array v1, v4, [Ljava/lang/Object;

    .line 130
    .line 131
    const/4 v2, 0x0

    .line 132
    aput-object p1, v1, v2

    .line 133
    .line 134
    invoke-interface {p0, v0, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 135
    .line 136
    .line 137
    :cond_2
    return-void

    .line 138
    :catchall_1
    move-exception v0

    .line 139
    move-object p0, v0

    .line 140
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 141
    .line 142
    .line 143
    throw p0
.end method

.method public final l(Lpgc;ZIIIIII)V
    .locals 4

    .line 1
    iget-object v0, p1, Lpgc;->i:Lpgb;

    .line 2
    .line 3
    sget-object v1, Lpgb;->g:Lpgb;

    .line 4
    .line 5
    if-eq v0, v1, :cond_6

    .line 6
    .line 7
    invoke-static {p1}, Lpgc;->d(Lpgc;)Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    const/4 v1, 0x0

    .line 12
    if-eqz v0, :cond_0

    .line 13
    .line 14
    iget-object v0, p0, Lpgj;->e:Lpgg;

    .line 15
    .line 16
    iput-boolean v1, v0, Lpgg;->b:Z

    .line 17
    .line 18
    :cond_0
    invoke-static {p1}, Lpgc;->d(Lpgc;)Z

    .line 19
    .line 20
    .line 21
    move-result v0

    .line 22
    if-nez v0, :cond_1

    .line 23
    .line 24
    invoke-virtual {p0}, Lpgj;->h()Lpgi;

    .line 25
    .line 26
    .line 27
    move-result-object v0

    .line 28
    iget v2, v0, Lpgi;->a:I

    .line 29
    .line 30
    iget v3, p0, Lpgj;->i:I

    .line 31
    .line 32
    if-lt v2, v3, :cond_1

    .line 33
    .line 34
    iget v0, v0, Lpgi;->b:I

    .line 35
    .line 36
    iget-object v2, p0, Lpgj;->f:Lpge;

    .line 37
    .line 38
    invoke-virtual {v2}, Lpge;->a()I

    .line 39
    .line 40
    .line 41
    move-result v2

    .line 42
    add-int/2addr v3, v2

    .line 43
    if-le v0, v3, :cond_5

    .line 44
    .line 45
    :cond_1
    iget-boolean v0, p0, Lpgj;->s:Z

    .line 46
    .line 47
    if-eqz v0, :cond_2

    .line 48
    .line 49
    const/4 v0, -0x1

    .line 50
    invoke-virtual {p0, v0, v0, v1}, Lpgj;->i(III)Lpgo;

    .line 51
    .line 52
    .line 53
    move-result-object v0

    .line 54
    goto :goto_0

    .line 55
    :cond_2
    const/4 v0, 0x0

    .line 56
    :goto_0
    invoke-virtual {p0}, Lpgj;->s()V

    .line 57
    .line 58
    .line 59
    iget-boolean v1, p0, Lpgj;->s:Z

    .line 60
    .line 61
    if-eqz v1, :cond_5

    .line 62
    .line 63
    iget v1, p0, Lpgj;->d:I

    .line 64
    .line 65
    invoke-virtual {p0, v1, v1, p5, p6}, Lpgj;->j(IIII)Lpgo;

    .line 66
    .line 67
    .line 68
    move-result-object v1

    .line 69
    sget-object v2, Lpgb;->f:Lpgb;

    .line 70
    .line 71
    invoke-static {v2}, Lpgc;->a(Lpgb;)Lpgc;

    .line 72
    .line 73
    .line 74
    move-result-object v2

    .line 75
    invoke-static {p1}, Lpgc;->d(Lpgc;)Z

    .line 76
    .line 77
    .line 78
    move-result v3

    .line 79
    if-eqz v3, :cond_4

    .line 80
    .line 81
    invoke-static {v0, v1}, Lpgo;->r(Lpgo;Lpgo;)Z

    .line 82
    .line 83
    .line 84
    move-result p1

    .line 85
    if-eqz p1, :cond_3

    .line 86
    .line 87
    sget-object p1, Lpgb;->d:Lpgb;

    .line 88
    .line 89
    invoke-static {p1}, Lpgc;->a(Lpgb;)Lpgc;

    .line 90
    .line 91
    .line 92
    move-result-object p1

    .line 93
    goto :goto_1

    .line 94
    :cond_3
    sget-object p1, Lpgb;->e:Lpgb;

    .line 95
    .line 96
    invoke-static {p1}, Lpgc;->a(Lpgb;)Lpgc;

    .line 97
    .line 98
    .line 99
    move-result-object p1

    .line 100
    :goto_1
    move-object v2, p1

    .line 101
    move-object p1, v2

    .line 102
    :cond_4
    invoke-virtual {p0, v2}, Lpgj;->k(Lpgc;)V

    .line 103
    .line 104
    .line 105
    :cond_5
    iget-object p0, p0, Lpgj;->y:Lvvk;

    .line 106
    .line 107
    invoke-virtual/range {p0 .. p8}, Lvvk;->a(Lpgc;ZIIIIII)V

    .line 108
    .line 109
    .line 110
    :cond_6
    return-void
.end method

.method public final m(Lpgc;Ljava/lang/CharSequence;I)V
    .locals 1

    .line 1
    const-string v0, "InputContextChangeTracker.onCommitText"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    invoke-virtual {p0, p1, p2, p3}, Lpgj;->y(Lpgc;Ljava/lang/CharSequence;I)V

    .line 7
    .line 8
    .line 9
    iget-boolean p2, p0, Lpgj;->s:Z

    .line 10
    .line 11
    if-eqz p2, :cond_0

    .line 12
    .line 13
    invoke-virtual {p0, p1}, Lpgj;->k(Lpgc;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 14
    .line 15
    .line 16
    :cond_0
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 17
    .line 18
    .line 19
    return-void

    .line 20
    :catchall_0
    move-exception p0

    .line 21
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 22
    .line 23
    .line 24
    throw p0
.end method

.method public final n()V
    .locals 10

    .line 1
    invoke-virtual {p0}, Lpgj;->h()Lpgi;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-virtual {p0}, Lpgj;->g()Lpgi;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    invoke-virtual {v0}, Lpgi;->b()Z

    .line 10
    .line 11
    .line 12
    move-result v2

    .line 13
    const/4 v3, 0x0

    .line 14
    if-nez v2, :cond_0

    .line 15
    .line 16
    iget v2, v0, Lpgi;->a:I

    .line 17
    .line 18
    goto :goto_0

    .line 19
    :cond_0
    iget v2, v0, Lpgi;->a:I

    .line 20
    .line 21
    if-eqz v2, :cond_4

    .line 22
    .line 23
    iget-boolean v4, p0, Lpgj;->s:Z

    .line 24
    .line 25
    const/4 v5, 0x1

    .line 26
    if-eqz v4, :cond_1

    .line 27
    .line 28
    iget v4, p0, Lpgj;->i:I

    .line 29
    .line 30
    sub-int v4, v2, v4

    .line 31
    .line 32
    if-lez v4, :cond_1

    .line 33
    .line 34
    iget-object v6, p0, Lpgj;->f:Lpge;

    .line 35
    .line 36
    invoke-virtual {v6}, Lpge;->a()I

    .line 37
    .line 38
    .line 39
    move-result v7

    .line 40
    if-gt v4, v7, :cond_1

    .line 41
    .line 42
    invoke-virtual {v6}, Lpge;->b()Ljava/lang/CharSequence;

    .line 43
    .line 44
    .line 45
    move-result-object v5

    .line 46
    invoke-static {v5, v4}, Ljava/lang/Character;->codePointBefore(Ljava/lang/CharSequence;I)I

    .line 47
    .line 48
    .line 49
    move-result v4

    .line 50
    invoke-static {v4}, Ljava/lang/Character;->charCount(I)I

    .line 51
    .line 52
    .line 53
    move-result v5

    .line 54
    :cond_1
    sub-int/2addr v2, v5

    .line 55
    invoke-static {v3, v2}, Ljava/lang/Math;->max(II)I

    .line 56
    .line 57
    .line 58
    move-result v2

    .line 59
    :goto_0
    move v6, v2

    .line 60
    invoke-virtual {p0}, Lpgj;->b()I

    .line 61
    .line 62
    .line 63
    move-result v2

    .line 64
    invoke-virtual {p0}, Lpgj;->c()I

    .line 65
    .line 66
    .line 67
    move-result v4

    .line 68
    invoke-virtual {v1}, Lpgi;->b()Z

    .line 69
    .line 70
    .line 71
    move-result v5

    .line 72
    if-nez v5, :cond_3

    .line 73
    .line 74
    iget v2, v1, Lpgi;->a:I

    .line 75
    .line 76
    iget v4, v0, Lpgi;->b:I

    .line 77
    .line 78
    invoke-static {v2, v6, v4}, Lpgj;->z(III)I

    .line 79
    .line 80
    .line 81
    move-result v2

    .line 82
    iget v1, v1, Lpgi;->b:I

    .line 83
    .line 84
    invoke-static {v1, v6, v4}, Lpgj;->z(III)I

    .line 85
    .line 86
    .line 87
    move-result v1

    .line 88
    sub-int/2addr v1, v2

    .line 89
    if-lez v1, :cond_2

    .line 90
    .line 91
    sub-int v3, v6, v2

    .line 92
    .line 93
    :cond_2
    move v8, v1

    .line 94
    move v9, v3

    .line 95
    goto :goto_1

    .line 96
    :cond_3
    move v8, v2

    .line 97
    move v9, v4

    .line 98
    :goto_1
    sget-object v1, Lpgb;->c:Lpgb;

    .line 99
    .line 100
    invoke-static {v1}, Lpgc;->a(Lpgb;)Lpgc;

    .line 101
    .line 102
    .line 103
    move-result-object v5

    .line 104
    const/4 v7, 0x0

    .line 105
    move-object v4, p0

    .line 106
    invoke-virtual/range {v4 .. v9}, Lpgj;->t(Lpgc;IIII)V

    .line 107
    .line 108
    .line 109
    iget-boolean p0, v4, Lpgj;->s:Z

    .line 110
    .line 111
    if-eqz p0, :cond_4

    .line 112
    .line 113
    iget p0, v0, Lpgi;->b:I

    .line 114
    .line 115
    const-string v0, ""

    .line 116
    .line 117
    invoke-virtual {v4, v6, p0, v0}, Lpgj;->r(IILjava/lang/CharSequence;)V

    .line 118
    .line 119
    .line 120
    invoke-static {v1}, Lpgc;->a(Lpgb;)Lpgc;

    .line 121
    .line 122
    .line 123
    move-result-object p0

    .line 124
    invoke-virtual {v4, p0}, Lpgj;->k(Lpgc;)V

    .line 125
    .line 126
    .line 127
    :cond_4
    return-void
.end method

.method public final o(Lpgc;II)V
    .locals 10

    .line 1
    const-string v0, ""

    .line 2
    .line 3
    const-string v1, "InputContextChangeTracker.onDeleteSurroundingText"

    .line 4
    .line 5
    invoke-static {v1}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    if-ltz p2, :cond_4

    .line 9
    .line 10
    if-ltz p3, :cond_4

    .line 11
    .line 12
    if-nez p2, :cond_0

    .line 13
    .line 14
    if-eqz p3, :cond_4

    .line 15
    .line 16
    :cond_0
    :try_start_0
    invoke-virtual {p0}, Lpgj;->h()Lpgi;

    .line 17
    .line 18
    .line 19
    move-result-object v1

    .line 20
    invoke-virtual {p0}, Lpgj;->g()Lpgi;

    .line 21
    .line 22
    .line 23
    move-result-object v2

    .line 24
    iget v3, v1, Lpgi;->a:I

    .line 25
    .line 26
    iget v1, v1, Lpgi;->b:I

    .line 27
    .line 28
    invoke-virtual {v2}, Lpgi;->b()Z

    .line 29
    .line 30
    .line 31
    move-result v4

    .line 32
    if-nez v4, :cond_2

    .line 33
    .line 34
    iget v4, v2, Lpgi;->a:I

    .line 35
    .line 36
    if-ge v4, v3, :cond_1

    .line 37
    .line 38
    move v3, v4

    .line 39
    :cond_1
    iget v2, v2, Lpgi;->b:I

    .line 40
    .line 41
    if-gt v2, v1, :cond_3

    .line 42
    .line 43
    :cond_2
    move v2, v1

    .line 44
    :cond_3
    invoke-static {p2, v3}, Ljava/lang/Math;->min(II)I

    .line 45
    .line 46
    .line 47
    move-result p2

    .line 48
    sub-int v6, v1, p2

    .line 49
    .line 50
    invoke-virtual {p0}, Lpgj;->e()I

    .line 51
    .line 52
    .line 53
    move-result v7

    .line 54
    invoke-virtual {p0}, Lpgj;->b()I

    .line 55
    .line 56
    .line 57
    move-result v8

    .line 58
    invoke-virtual {p0}, Lpgj;->c()I

    .line 59
    .line 60
    .line 61
    move-result v9

    .line 62
    move-object v4, p0

    .line 63
    move-object v5, p1

    .line 64
    invoke-virtual/range {v4 .. v9}, Lpgj;->t(Lpgc;IIII)V

    .line 65
    .line 66
    .line 67
    iget-boolean p0, v4, Lpgj;->s:Z

    .line 68
    .line 69
    if-eqz p0, :cond_4

    .line 70
    .line 71
    add-int/2addr p3, v2

    .line 72
    invoke-virtual {v4, v2, p3, v0}, Lpgj;->r(IILjava/lang/CharSequence;)V

    .line 73
    .line 74
    .line 75
    sub-int p0, v3, p2

    .line 76
    .line 77
    invoke-virtual {v4, p0, v3, v0}, Lpgj;->r(IILjava/lang/CharSequence;)V

    .line 78
    .line 79
    .line 80
    invoke-virtual {v4, v5}, Lpgj;->k(Lpgc;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 81
    .line 82
    .line 83
    goto :goto_0

    .line 84
    :catchall_0
    move-exception v0

    .line 85
    move-object p0, v0

    .line 86
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 87
    .line 88
    .line 89
    throw p0

    .line 90
    :cond_4
    :goto_0
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 91
    .line 92
    .line 93
    return-void
.end method

.method public final p(Lpgc;Ljava/lang/CharSequence;I)V
    .locals 7

    .line 1
    const-string v0, "InputContextChangeTracker.onSetComposingText"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    invoke-virtual {p0}, Lpgj;->h()Lpgi;

    .line 7
    .line 8
    .line 9
    move-result-object v0

    .line 10
    invoke-virtual {p0}, Lpgj;->g()Lpgi;

    .line 11
    .line 12
    .line 13
    move-result-object v1

    .line 14
    invoke-virtual {v1}, Lpgi;->b()Z

    .line 15
    .line 16
    .line 17
    move-result v2

    .line 18
    const/4 v3, 0x1

    .line 19
    if-eq v3, v2, :cond_0

    .line 20
    .line 21
    move-object v0, v1

    .line 22
    :cond_0
    if-lez p3, :cond_1

    .line 23
    .line 24
    iget v1, v0, Lpgi;->a:I

    .line 25
    .line 26
    invoke-interface {p2}, Ljava/lang/CharSequence;->length()I

    .line 27
    .line 28
    .line 29
    move-result v2

    .line 30
    add-int/2addr v1, v2

    .line 31
    add-int/2addr v1, p3

    .line 32
    add-int/lit8 v1, v1, -0x1

    .line 33
    .line 34
    goto :goto_0

    .line 35
    :cond_1
    iget v1, v0, Lpgi;->a:I

    .line 36
    .line 37
    add-int/2addr v1, p3

    .line 38
    :goto_0
    move v3, v1

    .line 39
    invoke-interface {p2}, Ljava/lang/CharSequence;->length()I

    .line 40
    .line 41
    .line 42
    move-result v5

    .line 43
    iget p3, v0, Lpgi;->a:I

    .line 44
    .line 45
    sub-int v6, v3, p3

    .line 46
    .line 47
    const/4 v4, 0x0

    .line 48
    move-object v1, p0

    .line 49
    move-object v2, p1

    .line 50
    invoke-virtual/range {v1 .. v6}, Lpgj;->t(Lpgc;IIII)V

    .line 51
    .line 52
    .line 53
    iget-boolean p0, v1, Lpgj;->s:Z

    .line 54
    .line 55
    if-eqz p0, :cond_2

    .line 56
    .line 57
    iget p0, v0, Lpgi;->b:I

    .line 58
    .line 59
    invoke-virtual {v1, p3, p0, p2}, Lpgj;->r(IILjava/lang/CharSequence;)V

    .line 60
    .line 61
    .line 62
    invoke-virtual {v1, v2}, Lpgj;->k(Lpgc;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 63
    .line 64
    .line 65
    :cond_2
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 66
    .line 67
    .line 68
    return-void

    .line 69
    :catchall_0
    move-exception v0

    .line 70
    move-object p0, v0

    .line 71
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 72
    .line 73
    .line 74
    throw p0
.end method

.method public final q(Lpgc;II)V
    .locals 1

    .line 1
    const-string v0, "InputContextChangeTracker.onSetSelection"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    invoke-virtual {p0, p1, p2, p3}, Lpgj;->w(Lpgc;II)Z

    .line 7
    .line 8
    .line 9
    move-result p2

    .line 10
    iget-boolean p3, p0, Lpgj;->s:Z

    .line 11
    .line 12
    if-eqz p3, :cond_0

    .line 13
    .line 14
    if-eqz p2, :cond_0

    .line 15
    .line 16
    invoke-virtual {p0, p1}, Lpgj;->k(Lpgc;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 17
    .line 18
    .line 19
    :cond_0
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 20
    .line 21
    .line 22
    return-void

    .line 23
    :catchall_0
    move-exception p0

    .line 24
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 25
    .line 26
    .line 27
    throw p0
.end method

.method public final r(IILjava/lang/CharSequence;)V
    .locals 1

    .line 1
    iget v0, p0, Lpgj;->i:I

    .line 2
    .line 3
    sub-int/2addr p1, v0

    .line 4
    sub-int/2addr p2, v0

    .line 5
    iget-object p0, p0, Lpgj;->f:Lpge;

    .line 6
    .line 7
    invoke-virtual {p0, p1, p2, p3}, Lpge;->i(IILjava/lang/CharSequence;)V

    .line 8
    .line 9
    .line 10
    return-void
.end method

.method public final s()V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-object v0, p0, Lpgj;->t:Lpgo;

    .line 3
    .line 4
    return-void
.end method

.method public final t(Lpgc;IIII)V
    .locals 1

    .line 1
    iget v0, p0, Lpgj;->r:I

    .line 2
    .line 3
    if-lez v0, :cond_0

    .line 4
    .line 5
    iget-object v0, p0, Lpgj;->j:Ljava/util/LinkedList;

    .line 6
    .line 7
    invoke-virtual {v0}, Ljava/util/LinkedList;->pollLast()Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    check-cast v0, Lpgh;

    .line 12
    .line 13
    if-eqz v0, :cond_0

    .line 14
    .line 15
    invoke-virtual {v0}, Lpgh;->e()V

    .line 16
    .line 17
    .line 18
    :cond_0
    iget-object p0, p0, Lpgj;->j:Ljava/util/LinkedList;

    .line 19
    .line 20
    sget-object v0, Lpgh;->a:Lbmv;

    .line 21
    .line 22
    invoke-interface {v0}, Lbmv;->a()Ljava/lang/Object;

    .line 23
    .line 24
    .line 25
    move-result-object v0

    .line 26
    check-cast v0, Lpgh;

    .line 27
    .line 28
    if-nez v0, :cond_1

    .line 29
    .line 30
    new-instance v0, Lpgh;

    .line 31
    .line 32
    invoke-direct {v0}, Lpgh;-><init>()V

    .line 33
    .line 34
    .line 35
    :cond_1
    iput-object p1, v0, Lpgh;->b:Lpgc;

    .line 36
    .line 37
    iput p2, v0, Lpgh;->c:I

    .line 38
    .line 39
    iput p3, v0, Lpgh;->d:I

    .line 40
    .line 41
    iput p4, v0, Lpgh;->e:I

    .line 42
    .line 43
    iput p5, v0, Lpgh;->f:I

    .line 44
    .line 45
    invoke-virtual {p0, v0}, Ljava/util/LinkedList;->offer(Ljava/lang/Object;)Z

    .line 46
    .line 47
    .line 48
    return-void
.end method

.method public final u(IZ)Z
    .locals 2

    .line 1
    iget v0, p0, Lpgj;->r:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-gtz v0, :cond_1

    .line 5
    .line 6
    if-eqz p1, :cond_1

    .line 7
    .line 8
    iget-object p0, p0, Lpgj;->f:Lpge;

    .line 9
    .line 10
    iget-boolean p0, p0, Lpge;->e:Z

    .line 11
    .line 12
    const/4 p1, 0x1

    .line 13
    if-eqz p0, :cond_0

    .line 14
    .line 15
    if-eqz p2, :cond_1

    .line 16
    .line 17
    :cond_0
    move v1, p1

    .line 18
    :cond_1
    return v1
.end method

.method public final v(Lpgc;)Z
    .locals 7

    .line 1
    invoke-virtual {p0}, Lpgj;->b()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    invoke-virtual {p0}, Lpgj;->d()I

    .line 6
    .line 7
    .line 8
    move-result v3

    .line 9
    invoke-virtual {p0}, Lpgj;->e()I

    .line 10
    .line 11
    .line 12
    move-result v4

    .line 13
    const/4 v5, 0x0

    .line 14
    const/4 v6, 0x0

    .line 15
    move-object v1, p0

    .line 16
    move-object v2, p1

    .line 17
    invoke-virtual/range {v1 .. v6}, Lpgj;->t(Lpgc;IIII)V

    .line 18
    .line 19
    .line 20
    if-eqz v0, :cond_0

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

.method public final w(Lpgc;II)Z
    .locals 8

    .line 1
    invoke-virtual {p0}, Lpgj;->h()Lpgi;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-virtual {p0}, Lpgj;->b()I

    .line 6
    .line 7
    .line 8
    move-result v5

    .line 9
    const/4 v7, 0x0

    .line 10
    if-lez v5, :cond_0

    .line 11
    .line 12
    invoke-virtual {p0}, Lpgj;->c()I

    .line 13
    .line 14
    .line 15
    move-result v1

    .line 16
    iget v2, v0, Lpgi;->a:I

    .line 17
    .line 18
    sub-int v2, p2, v2

    .line 19
    .line 20
    add-int/2addr v1, v2

    .line 21
    move v6, v1

    .line 22
    goto :goto_0

    .line 23
    :cond_0
    move v6, v7

    .line 24
    :goto_0
    sub-int v4, p3, p2

    .line 25
    .line 26
    move-object v1, p0

    .line 27
    move-object v2, p1

    .line 28
    move v3, p3

    .line 29
    invoke-virtual/range {v1 .. v6}, Lpgj;->t(Lpgc;IIII)V

    .line 30
    .line 31
    .line 32
    iget p0, v0, Lpgi;->a:I

    .line 33
    .line 34
    if-ne p0, p2, :cond_1

    .line 35
    .line 36
    iget p0, v0, Lpgi;->b:I

    .line 37
    .line 38
    if-eq p0, v3, :cond_2

    .line 39
    .line 40
    :cond_1
    const/4 v7, 0x1

    .line 41
    :cond_2
    return v7
.end method

.method public final x()V
    .locals 2

    .line 1
    iget v0, p0, Lpgj;->d:I

    .line 2
    .line 3
    const/4 v1, -0x1

    .line 4
    invoke-virtual {p0, v0, v0, v1, v1}, Lpgj;->j(IIII)Lpgo;

    .line 5
    .line 6
    .line 7
    return-void
.end method

.method public final y(Lpgc;Ljava/lang/CharSequence;I)V
    .locals 7

    .line 1
    invoke-virtual {p0}, Lpgj;->h()Lpgi;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-virtual {p0}, Lpgj;->g()Lpgi;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    const/4 v2, 0x1

    .line 10
    invoke-virtual {v0}, Lpgi;->b()Z

    .line 11
    .line 12
    .line 13
    move-result v3

    .line 14
    if-ne v2, v3, :cond_0

    .line 15
    .line 16
    move-object v0, v1

    .line 17
    :cond_0
    if-lez p3, :cond_1

    .line 18
    .line 19
    iget p3, v0, Lpgi;->a:I

    .line 20
    .line 21
    invoke-interface {p2}, Ljava/lang/CharSequence;->length()I

    .line 22
    .line 23
    .line 24
    move-result v1

    .line 25
    add-int/2addr p3, v1

    .line 26
    goto :goto_0

    .line 27
    :cond_1
    iget v1, v0, Lpgi;->a:I

    .line 28
    .line 29
    add-int/2addr v1, p3

    .line 30
    const/4 p3, 0x0

    .line 31
    invoke-static {v1, p3}, Ljava/lang/Math;->max(II)I

    .line 32
    .line 33
    .line 34
    move-result p3

    .line 35
    :goto_0
    move v3, p3

    .line 36
    const/4 v5, 0x0

    .line 37
    const/4 v6, 0x0

    .line 38
    const/4 v4, 0x0

    .line 39
    move-object v1, p0

    .line 40
    move-object v2, p1

    .line 41
    invoke-virtual/range {v1 .. v6}, Lpgj;->t(Lpgc;IIII)V

    .line 42
    .line 43
    .line 44
    iget-boolean p0, v1, Lpgj;->s:Z

    .line 45
    .line 46
    if-eqz p0, :cond_2

    .line 47
    .line 48
    iget p0, v0, Lpgi;->a:I

    .line 49
    .line 50
    iget p1, v0, Lpgi;->b:I

    .line 51
    .line 52
    invoke-virtual {v1, p0, p1, p2}, Lpgj;->r(IILjava/lang/CharSequence;)V

    .line 53
    .line 54
    .line 55
    :cond_2
    return-void
.end method
