.class public final Lnob;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public a:Ljava/lang/String;

.field public b:Ljava/lang/Runnable;

.field public c:Ljava/lang/Runnable;

.field public d:Lj$/time/Duration;

.field public e:Ljava/lang/Runnable;

.field public f:Ljava/lang/Runnable;

.field public g:Lnoc;

.field public h:S

.field private i:Z

.field private j:I

.field private k:Landroid/view/View;

.field private l:I

.field private m:I

.field private n:I

.field private o:Z

.field private p:I

.field private q:Z

.field private r:Lj$/time/Duration;

.field private s:Z

.field private t:I


# direct methods
.method public constructor <init>()V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    return-void
.end method


# virtual methods
.method public final a()Lnod;
    .locals 21

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget-object v1, v0, Lnob;->k:Landroid/view/View;

    .line 4
    .line 5
    if-eqz v1, :cond_10

    .line 6
    .line 7
    iget-short v1, v0, Lnob;->h:S

    .line 8
    .line 9
    const/16 v2, 0x7ff

    .line 10
    .line 11
    if-ne v1, v2, :cond_0

    .line 12
    .line 13
    iget-object v1, v0, Lnob;->a:Ljava/lang/String;

    .line 14
    .line 15
    if-eqz v1, :cond_0

    .line 16
    .line 17
    iget-object v1, v0, Lnob;->r:Lj$/time/Duration;

    .line 18
    .line 19
    if-eqz v1, :cond_0

    .line 20
    .line 21
    iget-object v1, v0, Lnob;->g:Lnoc;

    .line 22
    .line 23
    if-eqz v1, :cond_0

    .line 24
    .line 25
    new-instance v1, Lnod;

    .line 26
    .line 27
    move-object v2, v1

    .line 28
    iget-object v1, v0, Lnob;->a:Ljava/lang/String;

    .line 29
    .line 30
    move-object v3, v2

    .line 31
    iget-boolean v2, v0, Lnob;->i:Z

    .line 32
    .line 33
    move-object v4, v3

    .line 34
    iget v3, v0, Lnob;->j:I

    .line 35
    .line 36
    move-object v5, v4

    .line 37
    iget-object v4, v0, Lnob;->k:Landroid/view/View;

    .line 38
    .line 39
    move-object v6, v5

    .line 40
    iget v5, v0, Lnob;->l:I

    .line 41
    .line 42
    move-object v7, v6

    .line 43
    iget v6, v0, Lnob;->m:I

    .line 44
    .line 45
    move-object v8, v7

    .line 46
    iget v7, v0, Lnob;->n:I

    .line 47
    .line 48
    move-object v9, v8

    .line 49
    iget-boolean v8, v0, Lnob;->o:Z

    .line 50
    .line 51
    move-object v10, v9

    .line 52
    iget-object v9, v0, Lnob;->b:Ljava/lang/Runnable;

    .line 53
    .line 54
    move-object v11, v10

    .line 55
    iget v10, v0, Lnob;->p:I

    .line 56
    .line 57
    move-object v12, v11

    .line 58
    iget-boolean v11, v0, Lnob;->q:Z

    .line 59
    .line 60
    move-object v13, v12

    .line 61
    iget-object v12, v0, Lnob;->c:Ljava/lang/Runnable;

    .line 62
    .line 63
    move-object v14, v13

    .line 64
    iget-object v13, v0, Lnob;->r:Lj$/time/Duration;

    .line 65
    .line 66
    move-object v15, v14

    .line 67
    iget-object v14, v0, Lnob;->d:Lj$/time/Duration;

    .line 68
    .line 69
    move-object/from16 v16, v15

    .line 70
    .line 71
    iget-object v15, v0, Lnob;->e:Ljava/lang/Runnable;

    .line 72
    .line 73
    move-object/from16 v17, v1

    .line 74
    .line 75
    iget-object v1, v0, Lnob;->f:Ljava/lang/Runnable;

    .line 76
    .line 77
    move-object/from16 v18, v1

    .line 78
    .line 79
    iget-boolean v1, v0, Lnob;->s:Z

    .line 80
    .line 81
    move/from16 v19, v1

    .line 82
    .line 83
    iget v1, v0, Lnob;->t:I

    .line 84
    .line 85
    iget-object v0, v0, Lnob;->g:Lnoc;

    .line 86
    .line 87
    move/from16 v20, v19

    .line 88
    .line 89
    move-object/from16 v19, v0

    .line 90
    .line 91
    move-object/from16 v0, v16

    .line 92
    .line 93
    move-object/from16 v16, v18

    .line 94
    .line 95
    move/from16 v18, v1

    .line 96
    .line 97
    move-object/from16 v1, v17

    .line 98
    .line 99
    move/from16 v17, v20

    .line 100
    .line 101
    invoke-direct/range {v0 .. v19}, Lnod;-><init>(Ljava/lang/String;ZILandroid/view/View;IIIZLjava/lang/Runnable;IZLjava/lang/Runnable;Lj$/time/Duration;Lj$/time/Duration;Ljava/lang/Runnable;Ljava/lang/Runnable;ZILnoc;)V

    .line 102
    .line 103
    .line 104
    return-object v0

    .line 105
    :cond_0
    new-instance v1, Ljava/lang/StringBuilder;

    .line 106
    .line 107
    invoke-direct {v1}, Ljava/lang/StringBuilder;-><init>()V

    .line 108
    .line 109
    .line 110
    iget-object v2, v0, Lnob;->a:Ljava/lang/String;

    .line 111
    .line 112
    if-nez v2, :cond_1

    .line 113
    .line 114
    const-string v2, " tooltipId"

    .line 115
    .line 116
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 117
    .line 118
    .line 119
    :cond_1
    iget-short v2, v0, Lnob;->h:S

    .line 120
    .line 121
    and-int/lit8 v2, v2, 0x1

    .line 122
    .line 123
    if-nez v2, :cond_2

    .line 124
    .line 125
    const-string v2, " isEducationTooltip"

    .line 126
    .line 127
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 128
    .line 129
    .line 130
    :cond_2
    iget-short v2, v0, Lnob;->h:S

    .line 131
    .line 132
    and-int/lit8 v2, v2, 0x2

    .line 133
    .line 134
    if-nez v2, :cond_3

    .line 135
    .line 136
    const-string v2, " tooltipLayout"

    .line 137
    .line 138
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 139
    .line 140
    .line 141
    :cond_3
    iget-object v2, v0, Lnob;->k:Landroid/view/View;

    .line 142
    .line 143
    if-nez v2, :cond_4

    .line 144
    .line 145
    const-string v2, " anchorView"

    .line 146
    .line 147
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 148
    .line 149
    .line 150
    :cond_4
    iget-short v2, v0, Lnob;->h:S

    .line 151
    .line 152
    and-int/lit8 v2, v2, 0x4

    .line 153
    .line 154
    if-nez v2, :cond_5

    .line 155
    .line 156
    const-string v2, " tooltipIconId"

    .line 157
    .line 158
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 159
    .line 160
    .line 161
    :cond_5
    iget-short v2, v0, Lnob;->h:S

    .line 162
    .line 163
    and-int/lit8 v2, v2, 0x8

    .line 164
    .line 165
    if-nez v2, :cond_6

    .line 166
    .line 167
    const-string v2, " tooltipLabelId"

    .line 168
    .line 169
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 170
    .line 171
    .line 172
    :cond_6
    iget-short v2, v0, Lnob;->h:S

    .line 173
    .line 174
    and-int/lit8 v2, v2, 0x10

    .line 175
    .line 176
    if-nez v2, :cond_7

    .line 177
    .line 178
    const-string v2, " positiveButtonLabelId"

    .line 179
    .line 180
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 181
    .line 182
    .line 183
    :cond_7
    iget-short v2, v0, Lnob;->h:S

    .line 184
    .line 185
    and-int/lit8 v2, v2, 0x20

    .line 186
    .line 187
    if-nez v2, :cond_8

    .line 188
    .line 189
    const-string v2, " positiveButtonLabelMarqueeEllipsize"

    .line 190
    .line 191
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 192
    .line 193
    .line 194
    :cond_8
    iget-short v2, v0, Lnob;->h:S

    .line 195
    .line 196
    and-int/lit8 v2, v2, 0x40

    .line 197
    .line 198
    if-nez v2, :cond_9

    .line 199
    .line 200
    const-string v2, " neutralButtonLabelId"

    .line 201
    .line 202
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 203
    .line 204
    .line 205
    :cond_9
    iget-short v2, v0, Lnob;->h:S

    .line 206
    .line 207
    and-int/lit16 v2, v2, 0x80

    .line 208
    .line 209
    if-nez v2, :cond_a

    .line 210
    .line 211
    const-string v2, " neutralButtonLabelMarqueeEllipsize"

    .line 212
    .line 213
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 214
    .line 215
    .line 216
    :cond_a
    iget-object v2, v0, Lnob;->r:Lj$/time/Duration;

    .line 217
    .line 218
    if-nez v2, :cond_b

    .line 219
    .line 220
    const-string v2, " displayDuration"

    .line 221
    .line 222
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 223
    .line 224
    .line 225
    :cond_b
    iget-short v2, v0, Lnob;->h:S

    .line 226
    .line 227
    and-int/lit16 v2, v2, 0x100

    .line 228
    .line 229
    if-nez v2, :cond_c

    .line 230
    .line 231
    const-string v2, " dismissWhenUserInput"

    .line 232
    .line 233
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 234
    .line 235
    .line 236
    :cond_c
    iget-short v2, v0, Lnob;->h:S

    .line 237
    .line 238
    and-int/lit16 v2, v2, 0x200

    .line 239
    .line 240
    if-nez v2, :cond_d

    .line 241
    .line 242
    const-string v2, " dismissWhenVoiceDictating"

    .line 243
    .line 244
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 245
    .line 246
    .line 247
    :cond_d
    iget-short v2, v0, Lnob;->h:S

    .line 248
    .line 249
    and-int/lit16 v2, v2, 0x400

    .line 250
    .line 251
    if-nez v2, :cond_e

    .line 252
    .line 253
    const-string v2, " initiallyFocusedViewId"

    .line 254
    .line 255
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 256
    .line 257
    .line 258
    :cond_e
    iget-object v0, v0, Lnob;->g:Lnoc;

    .line 259
    .line 260
    if-nez v0, :cond_f

    .line 261
    .line 262
    const-string v0, " tooltipType"

    .line 263
    .line 264
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 265
    .line 266
    .line 267
    :cond_f
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 268
    .line 269
    invoke-virtual {v1}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 270
    .line 271
    .line 272
    move-result-object v1

    .line 273
    const-string v2, "Missing required properties:"

    .line 274
    .line 275
    invoke-virtual {v2, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 276
    .line 277
    .line 278
    move-result-object v1

    .line 279
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 280
    .line 281
    .line 282
    throw v0

    .line 283
    :cond_10
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 284
    .line 285
    const-string v1, "Property \"anchorView\" has not been set"

    .line 286
    .line 287
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 288
    .line 289
    .line 290
    throw v0
.end method

.method public final b(Landroid/view/View;)V
    .locals 0

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    iput-object p1, p0, Lnob;->k:Landroid/view/View;

    .line 4
    .line 5
    return-void

    .line 6
    :cond_0
    new-instance p0, Ljava/lang/NullPointerException;

    .line 7
    .line 8
    const-string p1, "Null anchorView"

    .line 9
    .line 10
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    throw p0
.end method

.method public final c(Z)V
    .locals 0

    .line 1
    iput-boolean p1, p0, Lnob;->s:Z

    .line 2
    .line 3
    iget-short p1, p0, Lnob;->h:S

    .line 4
    .line 5
    or-int/lit16 p1, p1, 0x200

    .line 6
    .line 7
    int-to-short p1, p1

    .line 8
    iput-short p1, p0, Lnob;->h:S

    .line 9
    .line 10
    return-void
.end method

.method public final d(Lj$/time/Duration;)V
    .locals 0

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    iput-object p1, p0, Lnob;->r:Lj$/time/Duration;

    .line 4
    .line 5
    return-void

    .line 6
    :cond_0
    new-instance p0, Ljava/lang/NullPointerException;

    .line 7
    .line 8
    const-string p1, "Null displayDuration"

    .line 9
    .line 10
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    throw p0
.end method

.method public final e(I)V
    .locals 0

    .line 1
    iput p1, p0, Lnob;->t:I

    .line 2
    .line 3
    iget-short p1, p0, Lnob;->h:S

    .line 4
    .line 5
    or-int/lit16 p1, p1, 0x400

    .line 6
    .line 7
    int-to-short p1, p1

    .line 8
    iput-short p1, p0, Lnob;->h:S

    .line 9
    .line 10
    return-void
.end method

.method public final f(Z)V
    .locals 0

    .line 1
    iput-boolean p1, p0, Lnob;->i:Z

    .line 2
    .line 3
    iget-short p1, p0, Lnob;->h:S

    .line 4
    .line 5
    or-int/lit8 p1, p1, 0x1

    .line 6
    .line 7
    int-to-short p1, p1

    .line 8
    iput-short p1, p0, Lnob;->h:S

    .line 9
    .line 10
    return-void
.end method

.method public final g(I)V
    .locals 0

    .line 1
    iput p1, p0, Lnob;->p:I

    .line 2
    .line 3
    iget-short p1, p0, Lnob;->h:S

    .line 4
    .line 5
    or-int/lit8 p1, p1, 0x40

    .line 6
    .line 7
    int-to-short p1, p1

    .line 8
    iput-short p1, p0, Lnob;->h:S

    .line 9
    .line 10
    return-void
.end method

.method public final h(Z)V
    .locals 0

    .line 1
    iput-boolean p1, p0, Lnob;->q:Z

    .line 2
    .line 3
    iget-short p1, p0, Lnob;->h:S

    .line 4
    .line 5
    or-int/lit16 p1, p1, 0x80

    .line 6
    .line 7
    int-to-short p1, p1

    .line 8
    iput-short p1, p0, Lnob;->h:S

    .line 9
    .line 10
    return-void
.end method

.method public final i(I)V
    .locals 0

    .line 1
    iput p1, p0, Lnob;->n:I

    .line 2
    .line 3
    iget-short p1, p0, Lnob;->h:S

    .line 4
    .line 5
    or-int/lit8 p1, p1, 0x10

    .line 6
    .line 7
    int-to-short p1, p1

    .line 8
    iput-short p1, p0, Lnob;->h:S

    .line 9
    .line 10
    return-void
.end method

.method public final j(Z)V
    .locals 0

    .line 1
    iput-boolean p1, p0, Lnob;->o:Z

    .line 2
    .line 3
    iget-short p1, p0, Lnob;->h:S

    .line 4
    .line 5
    or-int/lit8 p1, p1, 0x20

    .line 6
    .line 7
    int-to-short p1, p1

    .line 8
    iput-short p1, p0, Lnob;->h:S

    .line 9
    .line 10
    return-void
.end method

.method public final k(I)V
    .locals 0

    .line 1
    iput p1, p0, Lnob;->l:I

    .line 2
    .line 3
    iget-short p1, p0, Lnob;->h:S

    .line 4
    .line 5
    or-int/lit8 p1, p1, 0x4

    .line 6
    .line 7
    int-to-short p1, p1

    .line 8
    iput-short p1, p0, Lnob;->h:S

    .line 9
    .line 10
    return-void
.end method

.method public final l(I)V
    .locals 0

    .line 1
    iput p1, p0, Lnob;->m:I

    .line 2
    .line 3
    iget-short p1, p0, Lnob;->h:S

    .line 4
    .line 5
    or-int/lit8 p1, p1, 0x8

    .line 6
    .line 7
    int-to-short p1, p1

    .line 8
    iput-short p1, p0, Lnob;->h:S

    .line 9
    .line 10
    return-void
.end method

.method public final m(I)V
    .locals 0

    .line 1
    iput p1, p0, Lnob;->j:I

    .line 2
    .line 3
    iget-short p1, p0, Lnob;->h:S

    .line 4
    .line 5
    or-int/lit8 p1, p1, 0x2

    .line 6
    .line 7
    int-to-short p1, p1

    .line 8
    iput-short p1, p0, Lnob;->h:S

    .line 9
    .line 10
    return-void
.end method
