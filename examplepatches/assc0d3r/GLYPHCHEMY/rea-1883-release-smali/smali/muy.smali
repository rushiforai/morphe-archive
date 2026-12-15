.class public final Lmuy;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Lwza;

.field public final b:Lwza;

.field public c:Landroid/graphics/drawable/Icon;

.field public d:Ljava/lang/String;

.field public e:Lwze;

.field public f:Lmtu;

.field public g:Lmvb;

.field public h:Lmva;

.field public i:Lmvc;

.field public j:Lmuz;

.field public k:Lmux;

.field public l:Lwys;

.field public m:Lwyx;

.field public n:Lwze;

.field public o:I

.field public p:B

.field private q:Ljava/lang/String;

.field private r:I

.field private s:I

.field private t:I

.field private u:I

.field private v:I


# direct methods
.method public constructor <init>()V
    .locals 2

    .line 81
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    new-instance v0, Lwza;

    const/4 v1, 0x4

    invoke-direct {v0, v1}, Lwza;-><init>(I)V

    iput-object v0, p0, Lmuy;->a:Lwza;

    new-instance v0, Lwza;

    .line 82
    invoke-direct {v0, v1}, Lwza;-><init>(I)V

    iput-object v0, p0, Lmuy;->b:Lwza;

    return-void
.end method

.method public constructor <init>(Lmvd;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Lmuy;-><init>()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p1, Lmvd;->b:Ljava/lang/String;

    .line 5
    .line 6
    iput-object v0, p0, Lmuy;->q:Ljava/lang/String;

    .line 7
    .line 8
    iget v0, p1, Lmvd;->c:I

    .line 9
    .line 10
    iput v0, p0, Lmuy;->r:I

    .line 11
    .line 12
    iget-object v0, p1, Lmvd;->d:Landroid/graphics/drawable/Icon;

    .line 13
    .line 14
    iput-object v0, p0, Lmuy;->c:Landroid/graphics/drawable/Icon;

    .line 15
    .line 16
    iget v0, p1, Lmvd;->e:I

    .line 17
    .line 18
    iput v0, p0, Lmuy;->s:I

    .line 19
    .line 20
    iget-object v0, p1, Lmvd;->f:Ljava/lang/String;

    .line 21
    .line 22
    iput-object v0, p0, Lmuy;->d:Ljava/lang/String;

    .line 23
    .line 24
    iget v0, p1, Lmvd;->g:I

    .line 25
    .line 26
    iput v0, p0, Lmuy;->t:I

    .line 27
    .line 28
    iget v0, p1, Lmvd;->h:I

    .line 29
    .line 30
    iput v0, p0, Lmuy;->u:I

    .line 31
    .line 32
    iget v0, p1, Lmvd;->i:I

    .line 33
    .line 34
    iput v0, p0, Lmuy;->v:I

    .line 35
    .line 36
    iget-object v0, p1, Lmvd;->j:Lwze;

    .line 37
    .line 38
    iput-object v0, p0, Lmuy;->e:Lwze;

    .line 39
    .line 40
    iget-object v0, p1, Lmvd;->k:Lmtu;

    .line 41
    .line 42
    iput-object v0, p0, Lmuy;->f:Lmtu;

    .line 43
    .line 44
    iget-object v0, p1, Lmvd;->l:Lmvb;

    .line 45
    .line 46
    iput-object v0, p0, Lmuy;->g:Lmvb;

    .line 47
    .line 48
    iget-object v0, p1, Lmvd;->m:Lmva;

    .line 49
    .line 50
    iput-object v0, p0, Lmuy;->h:Lmva;

    .line 51
    .line 52
    iget-object v0, p1, Lmvd;->n:Lmvc;

    .line 53
    .line 54
    iput-object v0, p0, Lmuy;->i:Lmvc;

    .line 55
    .line 56
    iget-object v0, p1, Lmvd;->o:Lmuz;

    .line 57
    .line 58
    iput-object v0, p0, Lmuy;->j:Lmuz;

    .line 59
    .line 60
    iget-object v0, p1, Lmvd;->p:Lmux;

    .line 61
    .line 62
    iput-object v0, p0, Lmuy;->k:Lmux;

    .line 63
    .line 64
    iget-object v0, p1, Lmvd;->q:Lwyx;

    .line 65
    .line 66
    iput-object v0, p0, Lmuy;->m:Lwyx;

    .line 67
    .line 68
    iget-object v0, p1, Lmvd;->r:Lwze;

    .line 69
    .line 70
    iput-object v0, p0, Lmuy;->n:Lwze;

    .line 71
    .line 72
    iget p1, p1, Lmvd;->s:I

    .line 73
    .line 74
    iput p1, p0, Lmuy;->o:I

    .line 75
    .line 76
    const/16 p1, 0x3f

    .line 77
    .line 78
    iput-byte p1, p0, Lmuy;->p:B

    .line 79
    .line 80
    return-void
.end method


# virtual methods
.method public final a()Lmvd;
    .locals 20

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget-object v1, v0, Lmuy;->a:Lwza;

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    invoke-virtual {v1, v2}, Lwza;->f(Z)Lwze;

    .line 7
    .line 8
    .line 9
    move-result-object v1

    .line 10
    iput-object v1, v0, Lmuy;->e:Lwze;

    .line 11
    .line 12
    iget-object v1, v0, Lmuy;->b:Lwza;

    .line 13
    .line 14
    invoke-virtual {v1, v2}, Lwza;->f(Z)Lwze;

    .line 15
    .line 16
    .line 17
    move-result-object v1

    .line 18
    iput-object v1, v0, Lmuy;->n:Lwze;

    .line 19
    .line 20
    iget-object v1, v0, Lmuy;->l:Lwys;

    .line 21
    .line 22
    if-eqz v1, :cond_0

    .line 23
    .line 24
    invoke-virtual {v1}, Lwys;->g()Lwyx;

    .line 25
    .line 26
    .line 27
    move-result-object v1

    .line 28
    iput-object v1, v0, Lmuy;->m:Lwyx;

    .line 29
    .line 30
    goto :goto_0

    .line 31
    :cond_0
    iget-object v1, v0, Lmuy;->m:Lwyx;

    .line 32
    .line 33
    if-nez v1, :cond_1

    .line 34
    .line 35
    sget-object v1, Lxed;->a:Lwyx;

    .line 36
    .line 37
    iput-object v1, v0, Lmuy;->m:Lwyx;

    .line 38
    .line 39
    :cond_1
    :goto_0
    iget-byte v1, v0, Lmuy;->p:B

    .line 40
    .line 41
    const/16 v2, 0x3f

    .line 42
    .line 43
    if-ne v1, v2, :cond_2

    .line 44
    .line 45
    iget-object v1, v0, Lmuy;->q:Ljava/lang/String;

    .line 46
    .line 47
    if-eqz v1, :cond_2

    .line 48
    .line 49
    iget-object v9, v0, Lmuy;->e:Lwze;

    .line 50
    .line 51
    if-eqz v9, :cond_2

    .line 52
    .line 53
    iget-object v2, v0, Lmuy;->n:Lwze;

    .line 54
    .line 55
    if-eqz v2, :cond_2

    .line 56
    .line 57
    new-instance v3, Lmvd;

    .line 58
    .line 59
    move-object/from16 v17, v2

    .line 60
    .line 61
    iget v2, v0, Lmuy;->r:I

    .line 62
    .line 63
    move-object v4, v3

    .line 64
    iget-object v3, v0, Lmuy;->c:Landroid/graphics/drawable/Icon;

    .line 65
    .line 66
    move-object v5, v4

    .line 67
    iget v4, v0, Lmuy;->s:I

    .line 68
    .line 69
    move-object v6, v5

    .line 70
    iget-object v5, v0, Lmuy;->d:Ljava/lang/String;

    .line 71
    .line 72
    move-object v7, v6

    .line 73
    iget v6, v0, Lmuy;->t:I

    .line 74
    .line 75
    move-object v8, v7

    .line 76
    iget v7, v0, Lmuy;->u:I

    .line 77
    .line 78
    move-object v10, v8

    .line 79
    iget v8, v0, Lmuy;->v:I

    .line 80
    .line 81
    move-object v11, v10

    .line 82
    iget-object v10, v0, Lmuy;->f:Lmtu;

    .line 83
    .line 84
    move-object v12, v11

    .line 85
    iget-object v11, v0, Lmuy;->g:Lmvb;

    .line 86
    .line 87
    move-object v13, v12

    .line 88
    iget-object v12, v0, Lmuy;->h:Lmva;

    .line 89
    .line 90
    move-object v14, v13

    .line 91
    iget-object v13, v0, Lmuy;->i:Lmvc;

    .line 92
    .line 93
    move-object v15, v14

    .line 94
    iget-object v14, v0, Lmuy;->j:Lmuz;

    .line 95
    .line 96
    move-object/from16 v16, v15

    .line 97
    .line 98
    iget-object v15, v0, Lmuy;->k:Lmux;

    .line 99
    .line 100
    move-object/from16 v18, v1

    .line 101
    .line 102
    iget-object v1, v0, Lmuy;->m:Lwyx;

    .line 103
    .line 104
    iget v0, v0, Lmuy;->o:I

    .line 105
    .line 106
    move-object/from16 v19, v18

    .line 107
    .line 108
    move/from16 v18, v0

    .line 109
    .line 110
    move-object/from16 v0, v16

    .line 111
    .line 112
    move-object/from16 v16, v1

    .line 113
    .line 114
    move-object/from16 v1, v19

    .line 115
    .line 116
    invoke-direct/range {v0 .. v18}, Lmvd;-><init>(Ljava/lang/String;ILandroid/graphics/drawable/Icon;ILjava/lang/String;IIILwze;Lmtu;Lmvb;Lmva;Lmvc;Lmuz;Lmux;Lwyx;Lwze;I)V

    .line 117
    .line 118
    .line 119
    return-object v0

    .line 120
    :cond_2
    new-instance v1, Ljava/lang/StringBuilder;

    .line 121
    .line 122
    invoke-direct {v1}, Ljava/lang/StringBuilder;-><init>()V

    .line 123
    .line 124
    .line 125
    iget-object v2, v0, Lmuy;->q:Ljava/lang/String;

    .line 126
    .line 127
    if-nez v2, :cond_3

    .line 128
    .line 129
    const-string v2, " stringId"

    .line 130
    .line 131
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 132
    .line 133
    .line 134
    :cond_3
    iget-byte v2, v0, Lmuy;->p:B

    .line 135
    .line 136
    and-int/lit8 v2, v2, 0x1

    .line 137
    .line 138
    if-nez v2, :cond_4

    .line 139
    .line 140
    const-string v2, " icon"

    .line 141
    .line 142
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 143
    .line 144
    .line 145
    :cond_4
    iget-byte v2, v0, Lmuy;->p:B

    .line 146
    .line 147
    and-int/lit8 v2, v2, 0x2

    .line 148
    .line 149
    if-nez v2, :cond_5

    .line 150
    .line 151
    const-string v2, " label"

    .line 152
    .line 153
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 154
    .line 155
    .line 156
    :cond_5
    iget-byte v2, v0, Lmuy;->p:B

    .line 157
    .line 158
    and-int/lit8 v2, v2, 0x4

    .line 159
    .line 160
    if-nez v2, :cond_6

    .line 161
    .line 162
    const-string v2, " contentDescription"

    .line 163
    .line 164
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 165
    .line 166
    .line 167
    :cond_6
    iget-byte v2, v0, Lmuy;->p:B

    .line 168
    .line 169
    and-int/lit8 v2, v2, 0x8

    .line 170
    .line 171
    if-nez v2, :cond_7

    .line 172
    .line 173
    const-string v2, " additionalContentDescription"

    .line 174
    .line 175
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 176
    .line 177
    .line 178
    :cond_7
    iget-byte v2, v0, Lmuy;->p:B

    .line 179
    .line 180
    and-int/lit8 v2, v2, 0x10

    .line 181
    .line 182
    if-nez v2, :cond_8

    .line 183
    .line 184
    const-string v2, " a11yClickActionLabel"

    .line 185
    .line 186
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 187
    .line 188
    .line 189
    :cond_8
    iget-object v2, v0, Lmuy;->e:Lwze;

    .line 190
    .line 191
    if-nez v2, :cond_9

    .line 192
    .line 193
    const-string v2, " actions"

    .line 194
    .line 195
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 196
    .line 197
    .line 198
    :cond_9
    iget-object v2, v0, Lmuy;->n:Lwze;

    .line 199
    .line 200
    if-nez v2, :cond_a

    .line 201
    .line 202
    const-string v2, " params"

    .line 203
    .line 204
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 205
    .line 206
    .line 207
    :cond_a
    iget-byte v0, v0, Lmuy;->p:B

    .line 208
    .line 209
    and-int/lit8 v0, v0, 0x20

    .line 210
    .line 211
    if-nez v0, :cond_b

    .line 212
    .line 213
    const-string v0, " id"

    .line 214
    .line 215
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 216
    .line 217
    .line 218
    :cond_b
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 219
    .line 220
    invoke-virtual {v1}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 221
    .line 222
    .line 223
    move-result-object v1

    .line 224
    const-string v2, "Missing required properties:"

    .line 225
    .line 226
    invoke-virtual {v2, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 227
    .line 228
    .line 229
    move-result-object v1

    .line 230
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 231
    .line 232
    .line 233
    throw v0
.end method

.method public final varargs b(III[I)V
    .locals 2

    .line 1
    iget-object v0, p0, Lmuy;->l:Lwys;

    .line 2
    .line 3
    if-nez v0, :cond_1

    .line 4
    .line 5
    iget-object v0, p0, Lmuy;->m:Lwyx;

    .line 6
    .line 7
    const/4 v1, 0x4

    .line 8
    if-nez v0, :cond_0

    .line 9
    .line 10
    new-instance v0, Lwys;

    .line 11
    .line 12
    invoke-direct {v0, v1}, Lwym;-><init>(I)V

    .line 13
    .line 14
    .line 15
    iput-object v0, p0, Lmuy;->l:Lwys;

    .line 16
    .line 17
    goto :goto_0

    .line 18
    :cond_0
    new-instance v0, Lwys;

    .line 19
    .line 20
    invoke-direct {v0, v1}, Lwym;-><init>(I)V

    .line 21
    .line 22
    .line 23
    iput-object v0, p0, Lmuy;->l:Lwys;

    .line 24
    .line 25
    iget-object v1, p0, Lmuy;->m:Lwyx;

    .line 26
    .line 27
    invoke-virtual {v0, v1}, Lwys;->j(Ljava/lang/Iterable;)V

    .line 28
    .line 29
    .line 30
    const/4 v0, 0x0

    .line 31
    iput-object v0, p0, Lmuy;->m:Lwyx;

    .line 32
    .line 33
    :cond_1
    :goto_0
    iget-object p0, p0, Lmuy;->l:Lwys;

    .line 34
    .line 35
    new-instance v0, Lmuw;

    .line 36
    .line 37
    invoke-direct {v0, p1, p2, p3, p4}, Lmuw;-><init>(III[I)V

    .line 38
    .line 39
    .line 40
    invoke-virtual {p0, v0}, Lwys;->h(Ljava/lang/Object;)V

    .line 41
    .line 42
    .line 43
    return-void
.end method

.method public final c(Ljava/lang/String;Ljava/lang/Object;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lmuy;->b:Lwza;

    .line 2
    .line 3
    invoke-virtual {p0, p1, p2}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final d(I)V
    .locals 0

    .line 1
    iput p1, p0, Lmuy;->v:I

    .line 2
    .line 3
    iget-byte p1, p0, Lmuy;->p:B

    .line 4
    .line 5
    or-int/lit8 p1, p1, 0x10

    .line 6
    .line 7
    int-to-byte p1, p1

    .line 8
    iput-byte p1, p0, Lmuy;->p:B

    .line 9
    .line 10
    return-void
.end method

.method public final e(Lqdz;Lqey;)V
    .locals 2

    .line 1
    new-instance v0, Lqea;

    .line 2
    .line 3
    invoke-direct {v0}, Lqea;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, v0, Lqea;->a:Lqdz;

    .line 7
    .line 8
    const/4 p1, 0x1

    .line 9
    new-array p1, p1, [Lqey;

    .line 10
    .line 11
    const/4 v1, 0x0

    .line 12
    aput-object p2, p1, v1

    .line 13
    .line 14
    invoke-virtual {v0, p1}, Lqea;->q([Lqey;)V

    .line 15
    .line 16
    .line 17
    invoke-virtual {v0}, Lqea;->b()Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 18
    .line 19
    .line 20
    move-result-object p1

    .line 21
    invoke-virtual {p0, p1}, Lmuy;->f(Lcom/google/android/libraries/inputmethod/metadata/ActionDef;)V

    .line 22
    .line 23
    .line 24
    return-void
.end method

.method public final f(Lcom/google/android/libraries/inputmethod/metadata/ActionDef;)V
    .locals 1

    .line 1
    iget-object v0, p1, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->c:Lqdz;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object p0, p0, Lmuy;->a:Lwza;

    .line 6
    .line 7
    invoke-virtual {p0, v0, p1}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 8
    .line 9
    .line 10
    :cond_0
    return-void
.end method

.method public final g(I)V
    .locals 0

    .line 1
    iput p1, p0, Lmuy;->u:I

    .line 2
    .line 3
    iget-byte p1, p0, Lmuy;->p:B

    .line 4
    .line 5
    or-int/lit8 p1, p1, 0x8

    .line 6
    .line 7
    int-to-byte p1, p1

    .line 8
    iput-byte p1, p0, Lmuy;->p:B

    .line 9
    .line 10
    return-void
.end method

.method public final h(I)V
    .locals 0

    .line 1
    iput p1, p0, Lmuy;->t:I

    .line 2
    .line 3
    iget-byte p1, p0, Lmuy;->p:B

    .line 4
    .line 5
    or-int/lit8 p1, p1, 0x4

    .line 6
    .line 7
    int-to-byte p1, p1

    .line 8
    iput-byte p1, p0, Lmuy;->p:B

    .line 9
    .line 10
    return-void
.end method

.method public final i(I)V
    .locals 0

    .line 1
    iput p1, p0, Lmuy;->r:I

    .line 2
    .line 3
    iget-byte p1, p0, Lmuy;->p:B

    .line 4
    .line 5
    or-int/lit8 p1, p1, 0x1

    .line 6
    .line 7
    int-to-byte p1, p1

    .line 8
    iput-byte p1, p0, Lmuy;->p:B

    .line 9
    .line 10
    return-void
.end method

.method public final j(I)V
    .locals 0

    .line 1
    iput p1, p0, Lmuy;->s:I

    .line 2
    .line 3
    iget-byte p1, p0, Lmuy;->p:B

    .line 4
    .line 5
    or-int/lit8 p1, p1, 0x2

    .line 6
    .line 7
    int-to-byte p1, p1

    .line 8
    iput-byte p1, p0, Lmuy;->p:B

    .line 9
    .line 10
    return-void
.end method

.method public final k(I)V
    .locals 2

    .line 1
    const-string v0, "disabled"

    .line 2
    .line 3
    sget-object v1, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 4
    .line 5
    invoke-virtual {p0, v0, v1}, Lmuy;->c(Ljava/lang/String;Ljava/lang/Object;)V

    .line 6
    .line 7
    .line 8
    const/16 v0, -0x27a2

    .line 9
    .line 10
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 11
    .line 12
    .line 13
    move-result-object p1

    .line 14
    invoke-virtual {p0, v0, p1}, Lmuy;->p(ILjava/lang/Object;)V

    .line 15
    .line 16
    .line 17
    const p1, 0x7f140785

    .line 18
    .line 19
    .line 20
    invoke-virtual {p0, p1}, Lmuy;->g(I)V

    .line 21
    .line 22
    .line 23
    const p1, 0x7f140784

    .line 24
    .line 25
    .line 26
    invoke-virtual {p0, p1}, Lmuy;->d(I)V

    .line 27
    .line 28
    .line 29
    return-void
.end method

.method public final l(Ljava/lang/String;)V
    .locals 0

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    iput-object p1, p0, Lmuy;->q:Ljava/lang/String;

    .line 4
    .line 5
    return-void

    .line 6
    :cond_0
    new-instance p0, Ljava/lang/NullPointerException;

    .line 7
    .line 8
    const-string p1, "Null stringId"

    .line 9
    .line 10
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    throw p0
.end method

.method public final m()V
    .locals 2

    .line 1
    const-string v0, "closeAction"

    .line 2
    .line 3
    sget-object v1, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 4
    .line 5
    invoke-virtual {p0, v0, v1}, Lmuy;->c(Ljava/lang/String;Ljava/lang/Object;)V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public final n()V
    .locals 2

    .line 1
    const-string v0, "enable_expand_icon"

    .line 2
    .line 3
    sget-object v1, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 4
    .line 5
    invoke-virtual {p0, v0, v1}, Lmuy;->c(Ljava/lang/String;Ljava/lang/Object;)V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public final o(Lqey;)V
    .locals 1

    .line 1
    sget-object v0, Lqdz;->a:Lqdz;

    .line 2
    .line 3
    invoke-virtual {p0, v0, p1}, Lmuy;->e(Lqdz;Lqey;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final p(ILjava/lang/Object;)V
    .locals 3

    .line 1
    new-instance v0, Lqey;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const v2, 0x7fffffff

    .line 5
    .line 6
    .line 7
    invoke-direct {v0, p1, v1, p2, v2}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 8
    .line 9
    .line 10
    invoke-virtual {p0, v0}, Lmuy;->o(Lqey;)V

    .line 11
    .line 12
    .line 13
    return-void
.end method

.method public final q(Ljava/lang/Runnable;)V
    .locals 4

    .line 1
    new-instance v0, Lqey;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const v2, 0x7fffffff

    .line 5
    .line 6
    .line 7
    const v3, -0x9c47

    .line 8
    .line 9
    .line 10
    invoke-direct {v0, v3, v1, p1, v2}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 11
    .line 12
    .line 13
    invoke-virtual {p0, v0}, Lmuy;->o(Lqey;)V

    .line 14
    .line 15
    .line 16
    return-void
.end method
