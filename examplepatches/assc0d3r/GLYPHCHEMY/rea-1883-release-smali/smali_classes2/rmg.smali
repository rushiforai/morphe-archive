.class public final Lrmg;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final J:Lkwf;


# instance fields
.field public final A:I

.field public final B:F

.field public final C:F

.field public final D:I

.field public final E:I

.field public final F:I

.field public final G:I

.field public final H:Ljava/lang/String;

.field public final I:I

.field private final K:Ljava/lang/String;

.field private final L:I

.field public final a:I

.field public final b:I

.field public final c:I

.field public final d:I

.field public final e:I

.field public final f:I

.field public final g:I

.field public final h:Landroid/graphics/drawable/Icon;

.field public final i:I

.field public final j:I

.field public final k:F

.field public final l:F

.field public final m:Landroid/graphics/drawable/Icon;

.field public final n:Ljava/lang/String;

.field public final o:I

.field public final p:Ljava/lang/String;

.field public final q:F

.field public final r:F

.field public final s:Landroid/os/IBinder;

.field public final t:Ljava/lang/String;

.field public final u:Ljava/lang/CharSequence;

.field public final v:Landroid/graphics/drawable/Icon;

.field public final w:I

.field public final x:I

.field public final y:F

.field public final z:F


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    new-instance v0, Lkwf;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lrmg;->J:Lkwf;

    .line 7
    .line 8
    return-void
.end method

.method public constructor <init>(IIIIIIILandroid/graphics/drawable/Icon;IIFFLandroid/graphics/drawable/Icon;Ljava/lang/String;ILjava/lang/String;FFLandroid/os/IBinder;Ljava/lang/String;Ljava/lang/CharSequence;Landroid/graphics/drawable/Icon;IIFFIFFIIIILjava/lang/String;I)V
    .locals 2

    .line 1
    move-object/from16 v0, p16

    const-string v1, "fontFamily"

    invoke-static {v0, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput p1, p0, Lrmg;->a:I

    iput p2, p0, Lrmg;->b:I

    iput p3, p0, Lrmg;->c:I

    iput p4, p0, Lrmg;->d:I

    iput p5, p0, Lrmg;->e:I

    iput p6, p0, Lrmg;->f:I

    iput p7, p0, Lrmg;->g:I

    iput-object p8, p0, Lrmg;->h:Landroid/graphics/drawable/Icon;

    iput p9, p0, Lrmg;->i:I

    iput p10, p0, Lrmg;->j:I

    iput p11, p0, Lrmg;->k:F

    iput p12, p0, Lrmg;->l:F

    iput-object p13, p0, Lrmg;->m:Landroid/graphics/drawable/Icon;

    move-object/from16 p1, p14

    iput-object p1, p0, Lrmg;->n:Ljava/lang/String;

    move/from16 p1, p15

    iput p1, p0, Lrmg;->o:I

    iput-object v0, p0, Lrmg;->p:Ljava/lang/String;

    move/from16 p1, p17

    iput p1, p0, Lrmg;->q:F

    move/from16 p1, p18

    iput p1, p0, Lrmg;->r:F

    move-object/from16 p1, p19

    iput-object p1, p0, Lrmg;->s:Landroid/os/IBinder;

    move-object/from16 p1, p20

    iput-object p1, p0, Lrmg;->t:Ljava/lang/String;

    const/4 p1, 0x0

    iput-object p1, p0, Lrmg;->K:Ljava/lang/String;

    move-object/from16 p1, p21

    iput-object p1, p0, Lrmg;->u:Ljava/lang/CharSequence;

    move-object/from16 p1, p22

    iput-object p1, p0, Lrmg;->v:Landroid/graphics/drawable/Icon;

    move/from16 p1, p23

    iput p1, p0, Lrmg;->w:I

    move/from16 p1, p24

    iput p1, p0, Lrmg;->x:I

    move/from16 p1, p25

    iput p1, p0, Lrmg;->y:F

    move/from16 p1, p26

    iput p1, p0, Lrmg;->z:F

    move/from16 p1, p27

    iput p1, p0, Lrmg;->A:I

    move/from16 p1, p28

    iput p1, p0, Lrmg;->B:F

    move/from16 p1, p29

    iput p1, p0, Lrmg;->C:F

    move/from16 p1, p30

    iput p1, p0, Lrmg;->D:I

    move/from16 p1, p31

    iput p1, p0, Lrmg;->E:I

    move/from16 p1, p32

    iput p1, p0, Lrmg;->F:I

    move/from16 p1, p33

    iput p1, p0, Lrmg;->G:I

    move-object/from16 p1, p34

    iput-object p1, p0, Lrmg;->H:Ljava/lang/String;

    move/from16 p1, p35

    iput p1, p0, Lrmg;->I:I

    const/4 p1, 0x0

    iput p1, p0, Lrmg;->L:I

    return-void
.end method


# virtual methods
.method public final equals(Ljava/lang/Object;)Z
    .locals 4

    .line 1
    const/4 v0, 0x1

    .line 2
    if-eq p0, p1, :cond_2

    .line 3
    .line 4
    instance-of v1, p1, Lrmg;

    .line 5
    .line 6
    const/4 v2, 0x0

    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    check-cast p1, Lrmg;

    .line 10
    .line 11
    iget v1, p0, Lrmg;->a:I

    .line 12
    .line 13
    iget v3, p1, Lrmg;->a:I

    .line 14
    .line 15
    if-ne v1, v3, :cond_0

    .line 16
    .line 17
    iget v1, p0, Lrmg;->b:I

    .line 18
    .line 19
    iget v3, p1, Lrmg;->b:I

    .line 20
    .line 21
    if-ne v1, v3, :cond_0

    .line 22
    .line 23
    iget v1, p0, Lrmg;->c:I

    .line 24
    .line 25
    iget v3, p1, Lrmg;->c:I

    .line 26
    .line 27
    if-ne v1, v3, :cond_0

    .line 28
    .line 29
    iget v1, p0, Lrmg;->d:I

    .line 30
    .line 31
    iget v3, p1, Lrmg;->d:I

    .line 32
    .line 33
    if-ne v1, v3, :cond_0

    .line 34
    .line 35
    iget v1, p0, Lrmg;->e:I

    .line 36
    .line 37
    iget v3, p1, Lrmg;->e:I

    .line 38
    .line 39
    if-ne v1, v3, :cond_0

    .line 40
    .line 41
    iget v1, p0, Lrmg;->f:I

    .line 42
    .line 43
    iget v3, p1, Lrmg;->f:I

    .line 44
    .line 45
    if-ne v1, v3, :cond_0

    .line 46
    .line 47
    iget v1, p0, Lrmg;->g:I

    .line 48
    .line 49
    iget v3, p1, Lrmg;->g:I

    .line 50
    .line 51
    if-ne v1, v3, :cond_0

    .line 52
    .line 53
    iget-object v1, p0, Lrmg;->h:Landroid/graphics/drawable/Icon;

    .line 54
    .line 55
    iget-object v3, p1, Lrmg;->h:Landroid/graphics/drawable/Icon;

    .line 56
    .line 57
    invoke-static {v1, v3}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 58
    .line 59
    .line 60
    move-result v1

    .line 61
    if-eqz v1, :cond_0

    .line 62
    .line 63
    iget v1, p0, Lrmg;->i:I

    .line 64
    .line 65
    iget v3, p1, Lrmg;->i:I

    .line 66
    .line 67
    if-ne v1, v3, :cond_0

    .line 68
    .line 69
    iget v1, p0, Lrmg;->j:I

    .line 70
    .line 71
    iget v3, p1, Lrmg;->j:I

    .line 72
    .line 73
    if-ne v1, v3, :cond_0

    .line 74
    .line 75
    iget v1, p0, Lrmg;->k:F

    .line 76
    .line 77
    iget v3, p1, Lrmg;->k:F

    .line 78
    .line 79
    invoke-static {v1, v3}, Ljava/lang/Float;->compare(FF)I

    .line 80
    .line 81
    .line 82
    move-result v1

    .line 83
    if-nez v1, :cond_0

    .line 84
    .line 85
    iget v1, p0, Lrmg;->l:F

    .line 86
    .line 87
    iget v3, p1, Lrmg;->l:F

    .line 88
    .line 89
    invoke-static {v1, v3}, Ljava/lang/Float;->compare(FF)I

    .line 90
    .line 91
    .line 92
    move-result v1

    .line 93
    if-nez v1, :cond_0

    .line 94
    .line 95
    iget-object v1, p0, Lrmg;->m:Landroid/graphics/drawable/Icon;

    .line 96
    .line 97
    iget-object v3, p1, Lrmg;->m:Landroid/graphics/drawable/Icon;

    .line 98
    .line 99
    invoke-static {v1, v3}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 100
    .line 101
    .line 102
    move-result v1

    .line 103
    if-eqz v1, :cond_0

    .line 104
    .line 105
    iget-object v1, p0, Lrmg;->n:Ljava/lang/String;

    .line 106
    .line 107
    iget-object v3, p1, Lrmg;->n:Ljava/lang/String;

    .line 108
    .line 109
    invoke-static {v1, v3}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 110
    .line 111
    .line 112
    move-result v1

    .line 113
    if-eqz v1, :cond_0

    .line 114
    .line 115
    iget v1, p0, Lrmg;->o:I

    .line 116
    .line 117
    iget v3, p1, Lrmg;->o:I

    .line 118
    .line 119
    if-ne v1, v3, :cond_0

    .line 120
    .line 121
    iget-object v1, p0, Lrmg;->p:Ljava/lang/String;

    .line 122
    .line 123
    iget-object v3, p1, Lrmg;->p:Ljava/lang/String;

    .line 124
    .line 125
    invoke-static {v1, v3}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 126
    .line 127
    .line 128
    move-result v1

    .line 129
    if-eqz v1, :cond_0

    .line 130
    .line 131
    iget v1, p0, Lrmg;->q:F

    .line 132
    .line 133
    iget v3, p1, Lrmg;->q:F

    .line 134
    .line 135
    invoke-static {v1, v3}, Ljava/lang/Float;->compare(FF)I

    .line 136
    .line 137
    .line 138
    move-result v1

    .line 139
    if-nez v1, :cond_0

    .line 140
    .line 141
    iget v1, p0, Lrmg;->r:F

    .line 142
    .line 143
    iget v3, p1, Lrmg;->r:F

    .line 144
    .line 145
    invoke-static {v1, v3}, Ljava/lang/Float;->compare(FF)I

    .line 146
    .line 147
    .line 148
    move-result v1

    .line 149
    if-nez v1, :cond_0

    .line 150
    .line 151
    iget-object v1, p0, Lrmg;->s:Landroid/os/IBinder;

    .line 152
    .line 153
    iget-object v3, p1, Lrmg;->s:Landroid/os/IBinder;

    .line 154
    .line 155
    invoke-static {v1, v3}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 156
    .line 157
    .line 158
    move-result v1

    .line 159
    if-eqz v1, :cond_0

    .line 160
    .line 161
    iget-object v1, p0, Lrmg;->t:Ljava/lang/String;

    .line 162
    .line 163
    iget-object v3, p1, Lrmg;->t:Ljava/lang/String;

    .line 164
    .line 165
    invoke-static {v1, v3}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 166
    .line 167
    .line 168
    move-result v1

    .line 169
    if-eqz v1, :cond_0

    .line 170
    .line 171
    iget-object v1, p1, Lrmg;->K:Ljava/lang/String;

    .line 172
    .line 173
    const/4 v1, 0x0

    .line 174
    invoke-static {v1, v1}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 175
    .line 176
    .line 177
    move-result v1

    .line 178
    if-eqz v1, :cond_0

    .line 179
    .line 180
    iget-object v1, p0, Lrmg;->u:Ljava/lang/CharSequence;

    .line 181
    .line 182
    iget-object v3, p1, Lrmg;->u:Ljava/lang/CharSequence;

    .line 183
    .line 184
    invoke-static {v1, v3}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 185
    .line 186
    .line 187
    move-result v1

    .line 188
    if-eqz v1, :cond_0

    .line 189
    .line 190
    iget-object v1, p0, Lrmg;->v:Landroid/graphics/drawable/Icon;

    .line 191
    .line 192
    iget-object v3, p1, Lrmg;->v:Landroid/graphics/drawable/Icon;

    .line 193
    .line 194
    invoke-static {v1, v3}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 195
    .line 196
    .line 197
    move-result v1

    .line 198
    if-eqz v1, :cond_0

    .line 199
    .line 200
    iget v1, p0, Lrmg;->w:I

    .line 201
    .line 202
    iget v3, p1, Lrmg;->w:I

    .line 203
    .line 204
    if-ne v1, v3, :cond_0

    .line 205
    .line 206
    iget v1, p0, Lrmg;->x:I

    .line 207
    .line 208
    iget v3, p1, Lrmg;->x:I

    .line 209
    .line 210
    if-ne v1, v3, :cond_0

    .line 211
    .line 212
    iget v1, p0, Lrmg;->y:F

    .line 213
    .line 214
    iget v3, p1, Lrmg;->y:F

    .line 215
    .line 216
    invoke-static {v1, v3}, Ljava/lang/Float;->compare(FF)I

    .line 217
    .line 218
    .line 219
    move-result v1

    .line 220
    if-nez v1, :cond_0

    .line 221
    .line 222
    iget v1, p0, Lrmg;->z:F

    .line 223
    .line 224
    iget v3, p1, Lrmg;->z:F

    .line 225
    .line 226
    invoke-static {v1, v3}, Ljava/lang/Float;->compare(FF)I

    .line 227
    .line 228
    .line 229
    move-result v1

    .line 230
    if-nez v1, :cond_0

    .line 231
    .line 232
    iget v1, p0, Lrmg;->A:I

    .line 233
    .line 234
    iget v3, p1, Lrmg;->A:I

    .line 235
    .line 236
    if-ne v1, v3, :cond_0

    .line 237
    .line 238
    iget v1, p0, Lrmg;->B:F

    .line 239
    .line 240
    iget v3, p1, Lrmg;->B:F

    .line 241
    .line 242
    invoke-static {v1, v3}, Ljava/lang/Float;->compare(FF)I

    .line 243
    .line 244
    .line 245
    move-result v1

    .line 246
    if-nez v1, :cond_0

    .line 247
    .line 248
    iget v1, p0, Lrmg;->C:F

    .line 249
    .line 250
    iget v3, p1, Lrmg;->C:F

    .line 251
    .line 252
    invoke-static {v1, v3}, Ljava/lang/Float;->compare(FF)I

    .line 253
    .line 254
    .line 255
    move-result v1

    .line 256
    if-nez v1, :cond_0

    .line 257
    .line 258
    iget v1, p0, Lrmg;->D:I

    .line 259
    .line 260
    iget v3, p1, Lrmg;->D:I

    .line 261
    .line 262
    if-ne v1, v3, :cond_0

    .line 263
    .line 264
    iget v1, p0, Lrmg;->E:I

    .line 265
    .line 266
    iget v3, p1, Lrmg;->E:I

    .line 267
    .line 268
    if-ne v1, v3, :cond_0

    .line 269
    .line 270
    iget v1, p0, Lrmg;->F:I

    .line 271
    .line 272
    iget v3, p1, Lrmg;->F:I

    .line 273
    .line 274
    if-ne v1, v3, :cond_0

    .line 275
    .line 276
    iget v1, p0, Lrmg;->G:I

    .line 277
    .line 278
    iget v3, p1, Lrmg;->G:I

    .line 279
    .line 280
    if-ne v1, v3, :cond_0

    .line 281
    .line 282
    iget-object v1, p0, Lrmg;->H:Ljava/lang/String;

    .line 283
    .line 284
    iget-object v3, p1, Lrmg;->H:Ljava/lang/String;

    .line 285
    .line 286
    invoke-static {v1, v3}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 287
    .line 288
    .line 289
    move-result v1

    .line 290
    if-eqz v1, :cond_0

    .line 291
    .line 292
    iget p0, p0, Lrmg;->I:I

    .line 293
    .line 294
    iget v1, p1, Lrmg;->I:I

    .line 295
    .line 296
    if-eq p0, v1, :cond_1

    .line 297
    .line 298
    :cond_0
    move v0, v2

    .line 299
    goto :goto_0

    .line 300
    :cond_1
    iget p0, p1, Lrmg;->L:I

    .line 301
    .line 302
    :cond_2
    :goto_0
    return v0
.end method

.method public final hashCode()I
    .locals 9

    .line 1
    iget-object v0, p0, Lrmg;->h:Landroid/graphics/drawable/Icon;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-nez v0, :cond_0

    .line 5
    .line 6
    move v0, v1

    .line 7
    goto :goto_0

    .line 8
    :cond_0
    invoke-virtual {v0}, Landroid/graphics/drawable/Icon;->hashCode()I

    .line 9
    .line 10
    .line 11
    move-result v0

    .line 12
    :goto_0
    iget v2, p0, Lrmg;->a:I

    .line 13
    .line 14
    iget v3, p0, Lrmg;->b:I

    .line 15
    .line 16
    iget v4, p0, Lrmg;->c:I

    .line 17
    .line 18
    iget v5, p0, Lrmg;->d:I

    .line 19
    .line 20
    iget v6, p0, Lrmg;->e:I

    .line 21
    .line 22
    iget v7, p0, Lrmg;->f:I

    .line 23
    .line 24
    iget v8, p0, Lrmg;->g:I

    .line 25
    .line 26
    mul-int/lit8 v2, v2, 0x1f

    .line 27
    .line 28
    add-int/2addr v2, v3

    .line 29
    mul-int/lit8 v2, v2, 0x1f

    .line 30
    .line 31
    add-int/2addr v2, v4

    .line 32
    mul-int/lit8 v2, v2, 0x1f

    .line 33
    .line 34
    add-int/2addr v2, v5

    .line 35
    mul-int/lit8 v2, v2, 0x1f

    .line 36
    .line 37
    add-int/2addr v2, v6

    .line 38
    mul-int/lit8 v2, v2, 0x1f

    .line 39
    .line 40
    add-int/2addr v2, v7

    .line 41
    mul-int/lit8 v2, v2, 0x1f

    .line 42
    .line 43
    add-int/2addr v2, v8

    .line 44
    mul-int/lit8 v2, v2, 0x1f

    .line 45
    .line 46
    add-int/2addr v2, v0

    .line 47
    mul-int/lit8 v2, v2, 0x1f

    .line 48
    .line 49
    iget v0, p0, Lrmg;->i:I

    .line 50
    .line 51
    add-int/2addr v2, v0

    .line 52
    mul-int/lit8 v2, v2, 0x1f

    .line 53
    .line 54
    iget v0, p0, Lrmg;->j:I

    .line 55
    .line 56
    iget v3, p0, Lrmg;->k:F

    .line 57
    .line 58
    add-int/2addr v2, v0

    .line 59
    mul-int/lit8 v2, v2, 0x1f

    .line 60
    .line 61
    invoke-static {v3}, Ljava/lang/Float;->floatToIntBits(F)I

    .line 62
    .line 63
    .line 64
    move-result v0

    .line 65
    add-int/2addr v2, v0

    .line 66
    iget v0, p0, Lrmg;->l:F

    .line 67
    .line 68
    mul-int/lit8 v2, v2, 0x1f

    .line 69
    .line 70
    invoke-static {v0}, Ljava/lang/Float;->floatToIntBits(F)I

    .line 71
    .line 72
    .line 73
    move-result v0

    .line 74
    add-int/2addr v2, v0

    .line 75
    iget-object v0, p0, Lrmg;->m:Landroid/graphics/drawable/Icon;

    .line 76
    .line 77
    if-nez v0, :cond_1

    .line 78
    .line 79
    move v0, v1

    .line 80
    goto :goto_1

    .line 81
    :cond_1
    invoke-virtual {v0}, Landroid/graphics/drawable/Icon;->hashCode()I

    .line 82
    .line 83
    .line 84
    move-result v0

    .line 85
    :goto_1
    mul-int/lit8 v2, v2, 0x1f

    .line 86
    .line 87
    add-int/2addr v2, v0

    .line 88
    mul-int/lit8 v2, v2, 0x1f

    .line 89
    .line 90
    iget-object v0, p0, Lrmg;->n:Ljava/lang/String;

    .line 91
    .line 92
    if-nez v0, :cond_2

    .line 93
    .line 94
    move v0, v1

    .line 95
    goto :goto_2

    .line 96
    :cond_2
    invoke-virtual {v0}, Ljava/lang/String;->hashCode()I

    .line 97
    .line 98
    .line 99
    move-result v0

    .line 100
    :goto_2
    add-int/2addr v2, v0

    .line 101
    mul-int/lit8 v2, v2, 0x1f

    .line 102
    .line 103
    iget v0, p0, Lrmg;->o:I

    .line 104
    .line 105
    add-int/2addr v2, v0

    .line 106
    mul-int/lit8 v2, v2, 0x1f

    .line 107
    .line 108
    iget-object v0, p0, Lrmg;->p:Ljava/lang/String;

    .line 109
    .line 110
    invoke-virtual {v0}, Ljava/lang/String;->hashCode()I

    .line 111
    .line 112
    .line 113
    move-result v0

    .line 114
    add-int/2addr v2, v0

    .line 115
    mul-int/lit8 v2, v2, 0x1f

    .line 116
    .line 117
    iget v0, p0, Lrmg;->q:F

    .line 118
    .line 119
    invoke-static {v0}, Ljava/lang/Float;->floatToIntBits(F)I

    .line 120
    .line 121
    .line 122
    move-result v0

    .line 123
    add-int/2addr v2, v0

    .line 124
    mul-int/lit8 v2, v2, 0x1f

    .line 125
    .line 126
    iget v0, p0, Lrmg;->r:F

    .line 127
    .line 128
    invoke-static {v0}, Ljava/lang/Float;->floatToIntBits(F)I

    .line 129
    .line 130
    .line 131
    move-result v0

    .line 132
    add-int/2addr v2, v0

    .line 133
    mul-int/lit8 v2, v2, 0x1f

    .line 134
    .line 135
    iget-object v0, p0, Lrmg;->s:Landroid/os/IBinder;

    .line 136
    .line 137
    if-nez v0, :cond_3

    .line 138
    .line 139
    move v0, v1

    .line 140
    goto :goto_3

    .line 141
    :cond_3
    invoke-virtual {v0}, Ljava/lang/Object;->hashCode()I

    .line 142
    .line 143
    .line 144
    move-result v0

    .line 145
    :goto_3
    add-int/2addr v2, v0

    .line 146
    mul-int/lit8 v2, v2, 0x1f

    .line 147
    .line 148
    iget-object v0, p0, Lrmg;->t:Ljava/lang/String;

    .line 149
    .line 150
    if-nez v0, :cond_4

    .line 151
    .line 152
    move v0, v1

    .line 153
    goto :goto_4

    .line 154
    :cond_4
    invoke-virtual {v0}, Ljava/lang/String;->hashCode()I

    .line 155
    .line 156
    .line 157
    move-result v0

    .line 158
    :goto_4
    add-int/2addr v2, v0

    .line 159
    iget-object v0, p0, Lrmg;->u:Ljava/lang/CharSequence;

    .line 160
    .line 161
    if-nez v0, :cond_5

    .line 162
    .line 163
    move v0, v1

    .line 164
    goto :goto_5

    .line 165
    :cond_5
    invoke-virtual {v0}, Ljava/lang/Object;->hashCode()I

    .line 166
    .line 167
    .line 168
    move-result v0

    .line 169
    :goto_5
    mul-int/lit16 v2, v2, 0x3c1

    .line 170
    .line 171
    add-int/2addr v2, v0

    .line 172
    mul-int/lit8 v2, v2, 0x1f

    .line 173
    .line 174
    iget-object v0, p0, Lrmg;->v:Landroid/graphics/drawable/Icon;

    .line 175
    .line 176
    if-nez v0, :cond_6

    .line 177
    .line 178
    move v0, v1

    .line 179
    goto :goto_6

    .line 180
    :cond_6
    invoke-virtual {v0}, Landroid/graphics/drawable/Icon;->hashCode()I

    .line 181
    .line 182
    .line 183
    move-result v0

    .line 184
    :goto_6
    add-int/2addr v2, v0

    .line 185
    mul-int/lit8 v2, v2, 0x1f

    .line 186
    .line 187
    iget v0, p0, Lrmg;->w:I

    .line 188
    .line 189
    add-int/2addr v2, v0

    .line 190
    mul-int/lit8 v2, v2, 0x1f

    .line 191
    .line 192
    iget v0, p0, Lrmg;->x:I

    .line 193
    .line 194
    add-int/2addr v2, v0

    .line 195
    mul-int/lit8 v2, v2, 0x1f

    .line 196
    .line 197
    iget v0, p0, Lrmg;->y:F

    .line 198
    .line 199
    invoke-static {v0}, Ljava/lang/Float;->floatToIntBits(F)I

    .line 200
    .line 201
    .line 202
    move-result v0

    .line 203
    add-int/2addr v2, v0

    .line 204
    mul-int/lit8 v2, v2, 0x1f

    .line 205
    .line 206
    iget v0, p0, Lrmg;->z:F

    .line 207
    .line 208
    invoke-static {v0}, Ljava/lang/Float;->floatToIntBits(F)I

    .line 209
    .line 210
    .line 211
    move-result v0

    .line 212
    add-int/2addr v2, v0

    .line 213
    mul-int/lit8 v2, v2, 0x1f

    .line 214
    .line 215
    iget v0, p0, Lrmg;->A:I

    .line 216
    .line 217
    add-int/2addr v2, v0

    .line 218
    mul-int/lit8 v2, v2, 0x1f

    .line 219
    .line 220
    iget v0, p0, Lrmg;->B:F

    .line 221
    .line 222
    invoke-static {v0}, Ljava/lang/Float;->floatToIntBits(F)I

    .line 223
    .line 224
    .line 225
    move-result v0

    .line 226
    add-int/2addr v2, v0

    .line 227
    mul-int/lit8 v2, v2, 0x1f

    .line 228
    .line 229
    iget v0, p0, Lrmg;->C:F

    .line 230
    .line 231
    invoke-static {v0}, Ljava/lang/Float;->floatToIntBits(F)I

    .line 232
    .line 233
    .line 234
    move-result v0

    .line 235
    add-int/2addr v2, v0

    .line 236
    mul-int/lit8 v2, v2, 0x1f

    .line 237
    .line 238
    iget v0, p0, Lrmg;->D:I

    .line 239
    .line 240
    add-int/2addr v2, v0

    .line 241
    mul-int/lit8 v2, v2, 0x1f

    .line 242
    .line 243
    iget v0, p0, Lrmg;->E:I

    .line 244
    .line 245
    add-int/2addr v2, v0

    .line 246
    mul-int/lit8 v2, v2, 0x1f

    .line 247
    .line 248
    iget v0, p0, Lrmg;->F:I

    .line 249
    .line 250
    add-int/2addr v2, v0

    .line 251
    mul-int/lit8 v2, v2, 0x1f

    .line 252
    .line 253
    iget v0, p0, Lrmg;->G:I

    .line 254
    .line 255
    add-int/2addr v2, v0

    .line 256
    mul-int/lit8 v2, v2, 0x1f

    .line 257
    .line 258
    iget-object v0, p0, Lrmg;->H:Ljava/lang/String;

    .line 259
    .line 260
    if-eqz v0, :cond_7

    .line 261
    .line 262
    invoke-virtual {v0}, Ljava/lang/String;->hashCode()I

    .line 263
    .line 264
    .line 265
    move-result v1

    .line 266
    :cond_7
    add-int/2addr v2, v1

    .line 267
    mul-int/lit8 v2, v2, 0x1f

    .line 268
    .line 269
    iget p0, p0, Lrmg;->I:I

    .line 270
    .line 271
    add-int/2addr v2, p0

    .line 272
    mul-int/lit8 v2, v2, 0x1f

    .line 273
    .line 274
    return v2
.end method

.method public final toString()Ljava/lang/String;
    .locals 15

    .line 1
    new-instance v0, Ljava/lang/StringBuilder;

    .line 2
    .line 3
    const-string v1, "SuperIconRenderOptions(width="

    .line 4
    .line 5
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    iget v1, p0, Lrmg;->a:I

    .line 9
    .line 10
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 11
    .line 12
    .line 13
    const-string v1, ", height="

    .line 14
    .line 15
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 16
    .line 17
    .line 18
    iget v1, p0, Lrmg;->b:I

    .line 19
    .line 20
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 21
    .line 22
    .line 23
    const-string v1, ", minWidth="

    .line 24
    .line 25
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 26
    .line 27
    .line 28
    iget v1, p0, Lrmg;->c:I

    .line 29
    .line 30
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 31
    .line 32
    .line 33
    const-string v1, ", minHeight="

    .line 34
    .line 35
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 36
    .line 37
    .line 38
    iget v1, p0, Lrmg;->d:I

    .line 39
    .line 40
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 41
    .line 42
    .line 43
    const-string v1, ", maxWidth="

    .line 44
    .line 45
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 46
    .line 47
    .line 48
    iget v1, p0, Lrmg;->e:I

    .line 49
    .line 50
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 51
    .line 52
    .line 53
    const-string v1, ", maxHeight="

    .line 54
    .line 55
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 56
    .line 57
    .line 58
    iget v1, p0, Lrmg;->f:I

    .line 59
    .line 60
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 61
    .line 62
    .line 63
    const-string v1, ", uiType="

    .line 64
    .line 65
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 66
    .line 67
    .line 68
    iget v1, p0, Lrmg;->g:I

    .line 69
    .line 70
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 71
    .line 72
    .line 73
    const-string v1, ", icon="

    .line 74
    .line 75
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 76
    .line 77
    .line 78
    iget-object v1, p0, Lrmg;->h:Landroid/graphics/drawable/Icon;

    .line 79
    .line 80
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 81
    .line 82
    .line 83
    const-string v1, ", iconWidth="

    .line 84
    .line 85
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 86
    .line 87
    .line 88
    iget v1, p0, Lrmg;->i:I

    .line 89
    .line 90
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 91
    .line 92
    .line 93
    const-string v1, ", iconHeight="

    .line 94
    .line 95
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 96
    .line 97
    .line 98
    iget v1, p0, Lrmg;->j:I

    .line 99
    .line 100
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 101
    .line 102
    .line 103
    const-string v1, ", iconScaleX="

    .line 104
    .line 105
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 106
    .line 107
    .line 108
    iget v1, p0, Lrmg;->k:F

    .line 109
    .line 110
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(F)Ljava/lang/StringBuilder;

    .line 111
    .line 112
    .line 113
    const-string v1, ", iconScaleY="

    .line 114
    .line 115
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 116
    .line 117
    .line 118
    iget v1, p0, Lrmg;->l:F

    .line 119
    .line 120
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(F)Ljava/lang/StringBuilder;

    .line 121
    .line 122
    .line 123
    const-string v1, ", background="

    .line 124
    .line 125
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 126
    .line 127
    .line 128
    iget-object v1, p0, Lrmg;->m:Landroid/graphics/drawable/Icon;

    .line 129
    .line 130
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 131
    .line 132
    .line 133
    const-string v1, ", label="

    .line 134
    .line 135
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 136
    .line 137
    .line 138
    iget-object v1, p0, Lrmg;->n:Ljava/lang/String;

    .line 139
    .line 140
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 141
    .line 142
    .line 143
    const-string v1, ", labelColor="

    .line 144
    .line 145
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 146
    .line 147
    .line 148
    iget v1, p0, Lrmg;->o:I

    .line 149
    .line 150
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 151
    .line 152
    .line 153
    const-string v1, ", fontFamily="

    .line 154
    .line 155
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 156
    .line 157
    .line 158
    iget-object v1, p0, Lrmg;->p:Ljava/lang/String;

    .line 159
    .line 160
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 161
    .line 162
    .line 163
    const-string v1, ", textSizeInPixels="

    .line 164
    .line 165
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 166
    .line 167
    .line 168
    iget v1, p0, Lrmg;->q:F

    .line 169
    .line 170
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(F)Ljava/lang/StringBuilder;

    .line 171
    .line 172
    .line 173
    const-string v1, ", textScaleX="

    .line 174
    .line 175
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 176
    .line 177
    .line 178
    iget v1, p0, Lrmg;->r:F

    .line 179
    .line 180
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(F)Ljava/lang/StringBuilder;

    .line 181
    .line 182
    .line 183
    const-string v1, ", windowToken="

    .line 184
    .line 185
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 186
    .line 187
    .line 188
    iget-object v1, p0, Lrmg;->s:Landroid/os/IBinder;

    .line 189
    .line 190
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 191
    .line 192
    .line 193
    const-string v1, ", contentDescription="

    .line 194
    .line 195
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 196
    .line 197
    .line 198
    iget-object v1, p0, Lrmg;->t:Ljava/lang/String;

    .line 199
    .line 200
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 201
    .line 202
    .line 203
    const-string v1, ", roleDescription=null, accessibilityPaneTitle="

    .line 204
    .line 205
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 206
    .line 207
    .line 208
    iget-object v1, p0, Lrmg;->u:Ljava/lang/CharSequence;

    .line 209
    .line 210
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 211
    .line 212
    .line 213
    iget v1, p0, Lrmg;->I:I

    .line 214
    .line 215
    iget-object v2, p0, Lrmg;->H:Ljava/lang/String;

    .line 216
    .line 217
    iget v3, p0, Lrmg;->G:I

    .line 218
    .line 219
    iget v4, p0, Lrmg;->F:I

    .line 220
    .line 221
    iget v5, p0, Lrmg;->E:I

    .line 222
    .line 223
    iget v6, p0, Lrmg;->D:I

    .line 224
    .line 225
    iget v7, p0, Lrmg;->C:F

    .line 226
    .line 227
    iget v8, p0, Lrmg;->B:F

    .line 228
    .line 229
    iget v9, p0, Lrmg;->A:I

    .line 230
    .line 231
    iget v10, p0, Lrmg;->z:F

    .line 232
    .line 233
    iget v11, p0, Lrmg;->y:F

    .line 234
    .line 235
    iget v12, p0, Lrmg;->x:I

    .line 236
    .line 237
    iget v13, p0, Lrmg;->w:I

    .line 238
    .line 239
    iget-object p0, p0, Lrmg;->v:Landroid/graphics/drawable/Icon;

    .line 240
    .line 241
    const-string v14, ", subIcon="

    .line 242
    .line 243
    invoke-virtual {v0, v14}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 244
    .line 245
    .line 246
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 247
    .line 248
    .line 249
    const-string p0, ", subIconWidth="

    .line 250
    .line 251
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 252
    .line 253
    .line 254
    invoke-virtual {v0, v13}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 255
    .line 256
    .line 257
    const-string p0, ", subIconHeight="

    .line 258
    .line 259
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 260
    .line 261
    .line 262
    invoke-virtual {v0, v12}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 263
    .line 264
    .line 265
    const-string p0, ", subIconScaleX="

    .line 266
    .line 267
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 268
    .line 269
    .line 270
    invoke-virtual {v0, v11}, Ljava/lang/StringBuilder;->append(F)Ljava/lang/StringBuilder;

    .line 271
    .line 272
    .line 273
    const-string p0, ", subIconScaleY="

    .line 274
    .line 275
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 276
    .line 277
    .line 278
    invoke-virtual {v0, v10}, Ljava/lang/StringBuilder;->append(F)Ljava/lang/StringBuilder;

    .line 279
    .line 280
    .line 281
    const-string p0, ", backgroundRippleColor="

    .line 282
    .line 283
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 284
    .line 285
    .line 286
    invoke-virtual {v0, v9}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 287
    .line 288
    .line 289
    const-string p0, ", lineSpacingExtra="

    .line 290
    .line 291
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 292
    .line 293
    .line 294
    invoke-virtual {v0, v8}, Ljava/lang/StringBuilder;->append(F)Ljava/lang/StringBuilder;

    .line 295
    .line 296
    .line 297
    const-string p0, ", lineSpacingMultiplier="

    .line 298
    .line 299
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 300
    .line 301
    .line 302
    invoke-virtual {v0, v7}, Ljava/lang/StringBuilder;->append(F)Ljava/lang/StringBuilder;

    .line 303
    .line 304
    .line 305
    const-string p0, ", textWeight="

    .line 306
    .line 307
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 308
    .line 309
    .line 310
    invoke-virtual {v0, v6}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 311
    .line 312
    .line 313
    const-string p0, ", consentVersion="

    .line 314
    .line 315
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 316
    .line 317
    .line 318
    invoke-virtual {v0, v5}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 319
    .line 320
    .line 321
    const-string p0, ", backgroundWidth="

    .line 322
    .line 323
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 324
    .line 325
    .line 326
    invoke-virtual {v0, v4}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 327
    .line 328
    .line 329
    const-string p0, ", backgroundHeight="

    .line 330
    .line 331
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 332
    .line 333
    .line 334
    invoke-virtual {v0, v3}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 335
    .line 336
    .line 337
    const-string p0, ", packageName="

    .line 338
    .line 339
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 340
    .line 341
    .line 342
    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 343
    .line 344
    .line 345
    const-string p0, ", requestKey="

    .line 346
    .line 347
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 348
    .line 349
    .line 350
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 351
    .line 352
    .line 353
    const-string p0, ", interactionMode=0)"

    .line 354
    .line 355
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 356
    .line 357
    .line 358
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 359
    .line 360
    .line 361
    move-result-object p0

    .line 362
    return-object p0
.end method
