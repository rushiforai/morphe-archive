.class public final Lopf;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lopb;


# instance fields
.field final synthetic a:Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorKeyboard;

.field private final b:I

.field private final c:I


# direct methods
.method public constructor <init>(Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorKeyboard;IIZ)V
    .locals 0

    .line 1
    iput-object p1, p0, Lopf;->a:Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorKeyboard;

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput p2, p0, Lopf;->b:I

    .line 7
    .line 8
    iput p3, p0, Lopf;->c:I

    .line 9
    .line 10
    invoke-virtual {p1, p4}, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorKeyboard;->R(Z)V

    .line 11
    .line 12
    .line 13
    return-void
.end method


# virtual methods
.method public final a(Lojj;)Lopb;
    .locals 17

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    const-string v2, "event"

    .line 6
    .line 7
    invoke-static {v1, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 8
    .line 9
    .line 10
    sget-object v2, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorKeyboard;->b:[Ljava/lang/Integer;

    .line 11
    .line 12
    invoke-virtual {v1}, Lojj;->a()I

    .line 13
    .line 14
    .line 15
    move-result v3

    .line 16
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 17
    .line 18
    .line 19
    move-result-object v3

    .line 20
    invoke-static {v2, v3}, Lacsp;->w([Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 21
    .line 22
    .line 23
    move-result v2

    .line 24
    if-eqz v2, :cond_a

    .line 25
    .line 26
    invoke-virtual/range {p0 .. p1}, Lopf;->c(Lojj;)Z

    .line 27
    .line 28
    .line 29
    move-result v2

    .line 30
    iget-object v3, v0, Lopf;->a:Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorKeyboard;

    .line 31
    .line 32
    invoke-virtual {v1}, Lojj;->a()I

    .line 33
    .line 34
    .line 35
    move-result v4

    .line 36
    invoke-virtual {v3, v4}, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorKeyboard;->U(I)Z

    .line 37
    .line 38
    .line 39
    move-result v4

    .line 40
    iget-object v5, v1, Lojj;->l:Ljava/lang/Object;

    .line 41
    .line 42
    instance-of v6, v5, Loqd;

    .line 43
    .line 44
    const/4 v7, 0x0

    .line 45
    if-eqz v6, :cond_0

    .line 46
    .line 47
    check-cast v5, Loqd;

    .line 48
    .line 49
    goto :goto_0

    .line 50
    :cond_0
    move-object v5, v7

    .line 51
    :goto_0
    if-eqz v5, :cond_1

    .line 52
    .line 53
    iget-object v7, v5, Loqd;->a:Ljava/lang/Double;

    .line 54
    .line 55
    :cond_1
    const/4 v5, 0x0

    .line 56
    const/4 v6, 0x1

    .line 57
    if-eqz v7, :cond_2

    .line 58
    .line 59
    invoke-virtual {v7}, Ljava/lang/Double;->doubleValue()D

    .line 60
    .line 61
    .line 62
    move-result-wide v7

    .line 63
    sget-object v9, Loou;->m:Lomh;

    .line 64
    .line 65
    invoke-interface {v9}, Lomh;->g()Ljava/lang/Object;

    .line 66
    .line 67
    .line 68
    move-result-object v9

    .line 69
    check-cast v9, Ljava/lang/Number;

    .line 70
    .line 71
    invoke-virtual {v9}, Ljava/lang/Number;->doubleValue()D

    .line 72
    .line 73
    .line 74
    move-result-wide v9

    .line 75
    cmpl-double v7, v7, v9

    .line 76
    .line 77
    if-ltz v7, :cond_2

    .line 78
    .line 79
    move v7, v6

    .line 80
    goto :goto_1

    .line 81
    :cond_2
    move v7, v5

    .line 82
    :goto_1
    if-eqz v2, :cond_3

    .line 83
    .line 84
    iget v7, v0, Lopf;->c:I

    .line 85
    .line 86
    goto :goto_2

    .line 87
    :cond_3
    if-eqz v7, :cond_4

    .line 88
    .line 89
    iget v7, v0, Lopf;->c:I

    .line 90
    .line 91
    add-int/2addr v7, v6

    .line 92
    goto :goto_2

    .line 93
    :cond_4
    move v7, v5

    .line 94
    :goto_2
    sget-object v8, Loou;->n:Lomh;

    .line 95
    .line 96
    invoke-interface {v8}, Lomh;->g()Ljava/lang/Object;

    .line 97
    .line 98
    .line 99
    move-result-object v8

    .line 100
    const-string v9, "getValue(...)"

    .line 101
    .line 102
    invoke-static {v8, v9}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 103
    .line 104
    .line 105
    check-cast v8, Ljava/lang/Number;

    .line 106
    .line 107
    invoke-virtual {v8}, Ljava/lang/Number;->longValue()J

    .line 108
    .line 109
    .line 110
    move-result-wide v10

    .line 111
    const-wide/16 v12, 0x1

    .line 112
    .line 113
    invoke-static {v10, v11, v12, v13}, Lacyo;->v(JJ)J

    .line 114
    .line 115
    .line 116
    move-result-wide v10

    .line 117
    sget-object v8, Loou;->o:Lomh;

    .line 118
    .line 119
    invoke-interface {v8}, Lomh;->g()Ljava/lang/Object;

    .line 120
    .line 121
    .line 122
    move-result-object v8

    .line 123
    invoke-static {v8, v9}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 124
    .line 125
    .line 126
    check-cast v8, Ljava/lang/Number;

    .line 127
    .line 128
    invoke-virtual {v8}, Ljava/lang/Number;->longValue()J

    .line 129
    .line 130
    .line 131
    move-result-wide v8

    .line 132
    iget-object v12, v3, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorKeyboard;->o:Ljava/lang/Long;

    .line 133
    .line 134
    invoke-virtual {v3, v1}, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorKeyboard;->o(Lojj;)J

    .line 135
    .line 136
    .line 137
    move-result-wide v13

    .line 138
    if-eqz v12, :cond_5

    .line 139
    .line 140
    const-wide/16 v15, 0x0

    .line 141
    .line 142
    cmp-long v15, v8, v15

    .line 143
    .line 144
    if-lez v15, :cond_5

    .line 145
    .line 146
    invoke-virtual {v12}, Ljava/lang/Long;->longValue()J

    .line 147
    .line 148
    .line 149
    move-result-wide v15

    .line 150
    sub-long/2addr v13, v15

    .line 151
    cmp-long v8, v13, v8

    .line 152
    .line 153
    if-gez v8, :cond_5

    .line 154
    .line 155
    move v8, v5

    .line 156
    goto :goto_3

    .line 157
    :cond_5
    move v8, v6

    .line 158
    :goto_3
    if-nez v2, :cond_7

    .line 159
    .line 160
    int-to-long v12, v7

    .line 161
    cmp-long v2, v12, v10

    .line 162
    .line 163
    if-ltz v2, :cond_7

    .line 164
    .line 165
    if-eqz v8, :cond_7

    .line 166
    .line 167
    if-eqz v4, :cond_6

    .line 168
    .line 169
    invoke-virtual {v3}, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorKeyboard;->K()V

    .line 170
    .line 171
    .line 172
    :cond_6
    new-instance v0, Lopd;

    .line 173
    .line 174
    invoke-direct {v0, v3}, Lopd;-><init>(Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorKeyboard;)V

    .line 175
    .line 176
    .line 177
    goto :goto_5

    .line 178
    :cond_7
    iget v0, v0, Lopf;->b:I

    .line 179
    .line 180
    invoke-virtual {v1}, Lojj;->a()I

    .line 181
    .line 182
    .line 183
    move-result v1

    .line 184
    const/16 v2, 0x13

    .line 185
    .line 186
    if-eq v1, v2, :cond_8

    .line 187
    .line 188
    const/16 v2, 0x14

    .line 189
    .line 190
    if-ne v1, v2, :cond_9

    .line 191
    .line 192
    move v5, v6

    .line 193
    goto :goto_4

    .line 194
    :cond_8
    const/4 v5, -0x1

    .line 195
    :cond_9
    :goto_4
    add-int/2addr v0, v5

    .line 196
    new-instance v1, Lopf;

    .line 197
    .line 198
    invoke-direct {v1, v3, v0, v7, v4}, Lopf;-><init>(Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorKeyboard;IIZ)V

    .line 199
    .line 200
    .line 201
    move-object v0, v1

    .line 202
    :cond_a
    :goto_5
    return-object v0
.end method

.method public final b()V
    .locals 0

    .line 1
    iget-object p0, p0, Lopf;->a:Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorKeyboard;

    .line 2
    .line 3
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorKeyboard;->H()V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final c(Lojj;)Z
    .locals 4

    .line 1
    const-string v0, "event"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Lopf;->a:Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorKeyboard;

    .line 7
    .line 8
    invoke-virtual {v0, p1}, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorKeyboard;->V(Lojj;)Z

    .line 9
    .line 10
    .line 11
    move-result v0

    .line 12
    const/4 v1, 0x1

    .line 13
    if-nez v0, :cond_1

    .line 14
    .line 15
    sget-object v0, Loou;->j:Lomh;

    .line 16
    .line 17
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    check-cast v0, Ljava/lang/Number;

    .line 22
    .line 23
    invoke-virtual {v0}, Ljava/lang/Number;->longValue()J

    .line 24
    .line 25
    .line 26
    move-result-wide v2

    .line 27
    long-to-int v0, v2

    .line 28
    invoke-virtual {p1}, Lojj;->a()I

    .line 29
    .line 30
    .line 31
    move-result p1

    .line 32
    invoke-static {p1}, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorKeyboard;->X(I)Z

    .line 33
    .line 34
    .line 35
    move-result p1

    .line 36
    if-eqz p1, :cond_0

    .line 37
    .line 38
    iget p0, p0, Lopf;->b:I

    .line 39
    .line 40
    invoke-static {p0}, Ljava/lang/Math;->abs(I)I

    .line 41
    .line 42
    .line 43
    move-result p0

    .line 44
    rem-int/2addr p0, v0

    .line 45
    add-int/lit8 v0, v0, -0x1

    .line 46
    .line 47
    if-ne p0, v0, :cond_1

    .line 48
    .line 49
    :cond_0
    const/4 v1, 0x0

    .line 50
    :cond_1
    return v1
.end method
