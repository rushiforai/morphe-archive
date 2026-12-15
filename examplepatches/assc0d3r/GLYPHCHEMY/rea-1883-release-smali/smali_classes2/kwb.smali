.class public final Lkwb;
.super Llog;
.source "PG"


# static fields
.field public static final CREATOR:Landroid/os/Parcelable$Creator;


# instance fields
.field public final A:I

.field public final B:F

.field public final C:F

.field public final D:I

.field public final E:I

.field public final F:I

.field public final G:I

.field public final H:Ljava/lang/String;

.field public final I:Z

.field public final J:I

.field public final K:I

.field private final L:Ljava/lang/CharSequence;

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

.field public final u:Ljava/lang/String;

.field public final v:Landroid/graphics/drawable/Icon;

.field public final w:I

.field public final x:I

.field public final y:F

.field public final z:F


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    new-instance v0, Lkwc;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lkwb;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 7
    .line 8
    return-void
.end method

.method public constructor <init>(IIIIIIILandroid/graphics/drawable/Icon;IIFFLandroid/graphics/drawable/Icon;Ljava/lang/String;ILjava/lang/String;FFLandroid/os/IBinder;Ljava/lang/String;Ljava/lang/String;Ljava/lang/CharSequence;Landroid/graphics/drawable/Icon;IIFFIFFIIIILjava/lang/String;ZII)V
    .locals 0

    .line 1
    invoke-direct {p0}, Llog;-><init>()V

    iput p1, p0, Lkwb;->a:I

    iput p2, p0, Lkwb;->b:I

    iput p3, p0, Lkwb;->c:I

    iput p4, p0, Lkwb;->d:I

    iput p5, p0, Lkwb;->e:I

    iput p6, p0, Lkwb;->f:I

    iput p7, p0, Lkwb;->g:I

    iput-object p8, p0, Lkwb;->h:Landroid/graphics/drawable/Icon;

    iput p9, p0, Lkwb;->i:I

    iput p10, p0, Lkwb;->j:I

    iput p11, p0, Lkwb;->k:F

    iput p12, p0, Lkwb;->l:F

    iput-object p13, p0, Lkwb;->m:Landroid/graphics/drawable/Icon;

    iput-object p14, p0, Lkwb;->n:Ljava/lang/String;

    iput p15, p0, Lkwb;->o:I

    move-object/from16 p1, p16

    iput-object p1, p0, Lkwb;->p:Ljava/lang/String;

    move/from16 p1, p17

    iput p1, p0, Lkwb;->q:F

    move/from16 p1, p18

    iput p1, p0, Lkwb;->r:F

    move-object/from16 p1, p19

    iput-object p1, p0, Lkwb;->s:Landroid/os/IBinder;

    move-object/from16 p1, p20

    iput-object p1, p0, Lkwb;->t:Ljava/lang/String;

    move-object/from16 p1, p21

    iput-object p1, p0, Lkwb;->u:Ljava/lang/String;

    move-object/from16 p1, p22

    iput-object p1, p0, Lkwb;->L:Ljava/lang/CharSequence;

    move-object/from16 p1, p23

    iput-object p1, p0, Lkwb;->v:Landroid/graphics/drawable/Icon;

    move/from16 p1, p24

    iput p1, p0, Lkwb;->w:I

    move/from16 p1, p25

    iput p1, p0, Lkwb;->x:I

    move/from16 p1, p26

    iput p1, p0, Lkwb;->y:F

    move/from16 p1, p27

    iput p1, p0, Lkwb;->z:F

    move/from16 p1, p28

    iput p1, p0, Lkwb;->A:I

    move/from16 p1, p29

    iput p1, p0, Lkwb;->B:F

    move/from16 p1, p30

    iput p1, p0, Lkwb;->C:F

    move/from16 p1, p31

    iput p1, p0, Lkwb;->D:I

    move/from16 p1, p32

    iput p1, p0, Lkwb;->E:I

    move/from16 p1, p33

    iput p1, p0, Lkwb;->F:I

    move/from16 p1, p34

    iput p1, p0, Lkwb;->G:I

    move-object/from16 p1, p35

    iput-object p1, p0, Lkwb;->H:Ljava/lang/String;

    move/from16 p1, p36

    iput-boolean p1, p0, Lkwb;->I:Z

    move/from16 p1, p37

    iput p1, p0, Lkwb;->J:I

    move/from16 p1, p38

    iput p1, p0, Lkwb;->K:I

    return-void
.end method


# virtual methods
.method public final equals(Ljava/lang/Object;)Z
    .locals 4

    .line 1
    const/4 v0, 0x1

    .line 2
    if-eq p0, p1, :cond_4

    .line 3
    .line 4
    const/4 v1, 0x0

    .line 5
    if-eqz p1, :cond_3

    .line 6
    .line 7
    invoke-virtual {p0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 8
    .line 9
    .line 10
    move-result-object v2

    .line 11
    invoke-virtual {p1}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 12
    .line 13
    .line 14
    move-result-object v3

    .line 15
    invoke-static {v2, v3}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 16
    .line 17
    .line 18
    move-result v2

    .line 19
    if-eqz v2, :cond_3

    .line 20
    .line 21
    check-cast p1, Lkwb;

    .line 22
    .line 23
    iget v2, p0, Lkwb;->a:I

    .line 24
    .line 25
    iget v3, p1, Lkwb;->a:I

    .line 26
    .line 27
    if-ne v2, v3, :cond_3

    .line 28
    .line 29
    iget v2, p0, Lkwb;->b:I

    .line 30
    .line 31
    iget v3, p1, Lkwb;->b:I

    .line 32
    .line 33
    if-ne v2, v3, :cond_3

    .line 34
    .line 35
    iget v2, p0, Lkwb;->c:I

    .line 36
    .line 37
    iget v3, p1, Lkwb;->c:I

    .line 38
    .line 39
    if-ne v2, v3, :cond_3

    .line 40
    .line 41
    iget v2, p0, Lkwb;->d:I

    .line 42
    .line 43
    iget v3, p1, Lkwb;->d:I

    .line 44
    .line 45
    if-ne v2, v3, :cond_3

    .line 46
    .line 47
    iget v2, p0, Lkwb;->e:I

    .line 48
    .line 49
    iget v3, p1, Lkwb;->e:I

    .line 50
    .line 51
    if-ne v2, v3, :cond_3

    .line 52
    .line 53
    iget v2, p0, Lkwb;->f:I

    .line 54
    .line 55
    iget v3, p1, Lkwb;->f:I

    .line 56
    .line 57
    if-ne v2, v3, :cond_3

    .line 58
    .line 59
    iget v2, p0, Lkwb;->g:I

    .line 60
    .line 61
    iget v3, p1, Lkwb;->g:I

    .line 62
    .line 63
    if-ne v2, v3, :cond_3

    .line 64
    .line 65
    iget v2, p0, Lkwb;->i:I

    .line 66
    .line 67
    iget v3, p1, Lkwb;->i:I

    .line 68
    .line 69
    if-ne v2, v3, :cond_3

    .line 70
    .line 71
    iget v2, p0, Lkwb;->j:I

    .line 72
    .line 73
    iget v3, p1, Lkwb;->j:I

    .line 74
    .line 75
    if-ne v2, v3, :cond_3

    .line 76
    .line 77
    iget v2, p0, Lkwb;->k:F

    .line 78
    .line 79
    iget v3, p1, Lkwb;->k:F

    .line 80
    .line 81
    cmpg-float v2, v2, v3

    .line 82
    .line 83
    if-nez v2, :cond_3

    .line 84
    .line 85
    iget v2, p0, Lkwb;->l:F

    .line 86
    .line 87
    iget v3, p1, Lkwb;->l:F

    .line 88
    .line 89
    cmpg-float v2, v2, v3

    .line 90
    .line 91
    if-nez v2, :cond_3

    .line 92
    .line 93
    iget-object v2, p0, Lkwb;->h:Landroid/graphics/drawable/Icon;

    .line 94
    .line 95
    if-eqz v2, :cond_0

    .line 96
    .line 97
    iget-object v3, p1, Lkwb;->h:Landroid/graphics/drawable/Icon;

    .line 98
    .line 99
    invoke-virtual {v2, v3}, Landroid/graphics/drawable/Icon;->equals(Ljava/lang/Object;)Z

    .line 100
    .line 101
    .line 102
    move-result v2

    .line 103
    if-eqz v2, :cond_3

    .line 104
    .line 105
    goto :goto_0

    .line 106
    :cond_0
    iget-object v2, p1, Lkwb;->h:Landroid/graphics/drawable/Icon;

    .line 107
    .line 108
    if-nez v2, :cond_3

    .line 109
    .line 110
    :goto_0
    iget-object v2, p0, Lkwb;->m:Landroid/graphics/drawable/Icon;

    .line 111
    .line 112
    if-eqz v2, :cond_1

    .line 113
    .line 114
    iget-object v3, p1, Lkwb;->m:Landroid/graphics/drawable/Icon;

    .line 115
    .line 116
    invoke-virtual {v2, v3}, Landroid/graphics/drawable/Icon;->equals(Ljava/lang/Object;)Z

    .line 117
    .line 118
    .line 119
    move-result v2

    .line 120
    if-eqz v2, :cond_3

    .line 121
    .line 122
    goto :goto_1

    .line 123
    :cond_1
    iget-object v2, p1, Lkwb;->m:Landroid/graphics/drawable/Icon;

    .line 124
    .line 125
    if-nez v2, :cond_3

    .line 126
    .line 127
    :goto_1
    iget-object v2, p0, Lkwb;->n:Ljava/lang/String;

    .line 128
    .line 129
    iget-object v3, p1, Lkwb;->n:Ljava/lang/String;

    .line 130
    .line 131
    invoke-static {v2, v3}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 132
    .line 133
    .line 134
    move-result v2

    .line 135
    if-eqz v2, :cond_3

    .line 136
    .line 137
    iget v2, p0, Lkwb;->o:I

    .line 138
    .line 139
    iget v3, p1, Lkwb;->o:I

    .line 140
    .line 141
    if-ne v2, v3, :cond_3

    .line 142
    .line 143
    iget-object v2, p0, Lkwb;->p:Ljava/lang/String;

    .line 144
    .line 145
    iget-object v3, p1, Lkwb;->p:Ljava/lang/String;

    .line 146
    .line 147
    invoke-static {v2, v3}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 148
    .line 149
    .line 150
    move-result v2

    .line 151
    if-eqz v2, :cond_3

    .line 152
    .line 153
    iget v2, p0, Lkwb;->q:F

    .line 154
    .line 155
    iget v3, p1, Lkwb;->q:F

    .line 156
    .line 157
    cmpg-float v2, v2, v3

    .line 158
    .line 159
    if-nez v2, :cond_3

    .line 160
    .line 161
    iget v2, p0, Lkwb;->r:F

    .line 162
    .line 163
    iget v3, p1, Lkwb;->r:F

    .line 164
    .line 165
    cmpg-float v2, v2, v3

    .line 166
    .line 167
    if-nez v2, :cond_3

    .line 168
    .line 169
    iget-object v2, p0, Lkwb;->s:Landroid/os/IBinder;

    .line 170
    .line 171
    iget-object v3, p1, Lkwb;->s:Landroid/os/IBinder;

    .line 172
    .line 173
    invoke-static {v2, v3}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 174
    .line 175
    .line 176
    move-result v2

    .line 177
    if-eqz v2, :cond_3

    .line 178
    .line 179
    iget-object v2, p0, Lkwb;->t:Ljava/lang/String;

    .line 180
    .line 181
    iget-object v3, p1, Lkwb;->t:Ljava/lang/String;

    .line 182
    .line 183
    invoke-static {v2, v3}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 184
    .line 185
    .line 186
    move-result v2

    .line 187
    if-eqz v2, :cond_3

    .line 188
    .line 189
    iget-object v2, p0, Lkwb;->u:Ljava/lang/String;

    .line 190
    .line 191
    iget-object v3, p1, Lkwb;->u:Ljava/lang/String;

    .line 192
    .line 193
    invoke-static {v2, v3}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 194
    .line 195
    .line 196
    move-result v2

    .line 197
    if-eqz v2, :cond_3

    .line 198
    .line 199
    iget-object v2, p0, Lkwb;->L:Ljava/lang/CharSequence;

    .line 200
    .line 201
    iget-object v3, p1, Lkwb;->L:Ljava/lang/CharSequence;

    .line 202
    .line 203
    invoke-static {v2, v3}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 204
    .line 205
    .line 206
    move-result v2

    .line 207
    if-eqz v2, :cond_3

    .line 208
    .line 209
    iget-object v2, p0, Lkwb;->v:Landroid/graphics/drawable/Icon;

    .line 210
    .line 211
    if-eqz v2, :cond_2

    .line 212
    .line 213
    iget-object v3, p1, Lkwb;->v:Landroid/graphics/drawable/Icon;

    .line 214
    .line 215
    invoke-virtual {v2, v3}, Landroid/graphics/drawable/Icon;->equals(Ljava/lang/Object;)Z

    .line 216
    .line 217
    .line 218
    move-result v2

    .line 219
    if-eqz v2, :cond_3

    .line 220
    .line 221
    goto :goto_2

    .line 222
    :cond_2
    iget-object v2, p1, Lkwb;->v:Landroid/graphics/drawable/Icon;

    .line 223
    .line 224
    if-nez v2, :cond_3

    .line 225
    .line 226
    :goto_2
    iget v2, p0, Lkwb;->w:I

    .line 227
    .line 228
    iget v3, p1, Lkwb;->w:I

    .line 229
    .line 230
    if-ne v2, v3, :cond_3

    .line 231
    .line 232
    iget v2, p0, Lkwb;->x:I

    .line 233
    .line 234
    iget v3, p1, Lkwb;->x:I

    .line 235
    .line 236
    if-ne v2, v3, :cond_3

    .line 237
    .line 238
    iget v2, p0, Lkwb;->y:F

    .line 239
    .line 240
    iget v3, p1, Lkwb;->y:F

    .line 241
    .line 242
    cmpg-float v2, v2, v3

    .line 243
    .line 244
    if-nez v2, :cond_3

    .line 245
    .line 246
    iget v2, p0, Lkwb;->z:F

    .line 247
    .line 248
    iget v3, p1, Lkwb;->z:F

    .line 249
    .line 250
    cmpg-float v2, v2, v3

    .line 251
    .line 252
    if-nez v2, :cond_3

    .line 253
    .line 254
    iget v2, p0, Lkwb;->A:I

    .line 255
    .line 256
    iget v3, p1, Lkwb;->A:I

    .line 257
    .line 258
    if-ne v2, v3, :cond_3

    .line 259
    .line 260
    iget v2, p0, Lkwb;->B:F

    .line 261
    .line 262
    iget v3, p1, Lkwb;->B:F

    .line 263
    .line 264
    cmpg-float v2, v2, v3

    .line 265
    .line 266
    if-nez v2, :cond_3

    .line 267
    .line 268
    iget v2, p0, Lkwb;->C:F

    .line 269
    .line 270
    iget v3, p1, Lkwb;->C:F

    .line 271
    .line 272
    cmpg-float v2, v2, v3

    .line 273
    .line 274
    if-nez v2, :cond_3

    .line 275
    .line 276
    iget v2, p0, Lkwb;->D:I

    .line 277
    .line 278
    iget v3, p1, Lkwb;->D:I

    .line 279
    .line 280
    if-ne v2, v3, :cond_3

    .line 281
    .line 282
    iget v2, p0, Lkwb;->E:I

    .line 283
    .line 284
    iget v3, p1, Lkwb;->E:I

    .line 285
    .line 286
    if-ne v2, v3, :cond_3

    .line 287
    .line 288
    iget v2, p0, Lkwb;->F:I

    .line 289
    .line 290
    iget v3, p1, Lkwb;->F:I

    .line 291
    .line 292
    if-ne v2, v3, :cond_3

    .line 293
    .line 294
    iget v2, p0, Lkwb;->G:I

    .line 295
    .line 296
    iget v3, p1, Lkwb;->G:I

    .line 297
    .line 298
    if-ne v2, v3, :cond_3

    .line 299
    .line 300
    iget-object v2, p0, Lkwb;->H:Ljava/lang/String;

    .line 301
    .line 302
    iget-object v3, p1, Lkwb;->H:Ljava/lang/String;

    .line 303
    .line 304
    invoke-static {v2, v3}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 305
    .line 306
    .line 307
    move-result v2

    .line 308
    if-eqz v2, :cond_3

    .line 309
    .line 310
    iget-boolean v2, p0, Lkwb;->I:Z

    .line 311
    .line 312
    iget-boolean v3, p1, Lkwb;->I:Z

    .line 313
    .line 314
    if-ne v2, v3, :cond_3

    .line 315
    .line 316
    iget v2, p0, Lkwb;->J:I

    .line 317
    .line 318
    iget v3, p1, Lkwb;->J:I

    .line 319
    .line 320
    if-ne v2, v3, :cond_3

    .line 321
    .line 322
    iget p0, p0, Lkwb;->K:I

    .line 323
    .line 324
    iget p1, p1, Lkwb;->K:I

    .line 325
    .line 326
    if-eq p0, p1, :cond_4

    .line 327
    .line 328
    :cond_3
    move v0, v1

    .line 329
    :cond_4
    return v0
.end method

.method public final hashCode()I
    .locals 28

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget v1, v0, Lkwb;->a:I

    .line 4
    .line 5
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    iget v2, v0, Lkwb;->b:I

    .line 10
    .line 11
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 12
    .line 13
    .line 14
    move-result-object v2

    .line 15
    iget v3, v0, Lkwb;->c:I

    .line 16
    .line 17
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 18
    .line 19
    .line 20
    move-result-object v3

    .line 21
    iget v4, v0, Lkwb;->d:I

    .line 22
    .line 23
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 24
    .line 25
    .line 26
    move-result-object v4

    .line 27
    iget v5, v0, Lkwb;->e:I

    .line 28
    .line 29
    invoke-static {v5}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 30
    .line 31
    .line 32
    move-result-object v5

    .line 33
    iget v6, v0, Lkwb;->f:I

    .line 34
    .line 35
    invoke-static {v6}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 36
    .line 37
    .line 38
    move-result-object v6

    .line 39
    iget v7, v0, Lkwb;->g:I

    .line 40
    .line 41
    invoke-static {v7}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 42
    .line 43
    .line 44
    move-result-object v7

    .line 45
    iget-object v8, v0, Lkwb;->h:Landroid/graphics/drawable/Icon;

    .line 46
    .line 47
    iget v9, v0, Lkwb;->i:I

    .line 48
    .line 49
    invoke-static {v9}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 50
    .line 51
    .line 52
    move-result-object v9

    .line 53
    iget v10, v0, Lkwb;->j:I

    .line 54
    .line 55
    invoke-static {v10}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 56
    .line 57
    .line 58
    move-result-object v10

    .line 59
    iget v11, v0, Lkwb;->k:F

    .line 60
    .line 61
    invoke-static {v11}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 62
    .line 63
    .line 64
    move-result-object v11

    .line 65
    iget v12, v0, Lkwb;->l:F

    .line 66
    .line 67
    invoke-static {v12}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 68
    .line 69
    .line 70
    move-result-object v12

    .line 71
    iget-object v13, v0, Lkwb;->m:Landroid/graphics/drawable/Icon;

    .line 72
    .line 73
    iget-object v14, v0, Lkwb;->n:Ljava/lang/String;

    .line 74
    .line 75
    iget v15, v0, Lkwb;->o:I

    .line 76
    .line 77
    invoke-static {v15}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 78
    .line 79
    .line 80
    move-result-object v15

    .line 81
    move-object/from16 v16, v1

    .line 82
    .line 83
    iget-object v1, v0, Lkwb;->p:Ljava/lang/String;

    .line 84
    .line 85
    move-object/from16 v17, v1

    .line 86
    .line 87
    iget v1, v0, Lkwb;->q:F

    .line 88
    .line 89
    invoke-static {v1}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 90
    .line 91
    .line 92
    move-result-object v1

    .line 93
    move-object/from16 v18, v1

    .line 94
    .line 95
    iget v1, v0, Lkwb;->r:F

    .line 96
    .line 97
    invoke-static {v1}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 98
    .line 99
    .line 100
    move-result-object v1

    .line 101
    move-object/from16 v19, v1

    .line 102
    .line 103
    iget-object v1, v0, Lkwb;->s:Landroid/os/IBinder;

    .line 104
    .line 105
    move-object/from16 v20, v1

    .line 106
    .line 107
    iget-object v1, v0, Lkwb;->t:Ljava/lang/String;

    .line 108
    .line 109
    move-object/from16 v21, v1

    .line 110
    .line 111
    iget-object v1, v0, Lkwb;->u:Ljava/lang/String;

    .line 112
    .line 113
    move-object/from16 v22, v1

    .line 114
    .line 115
    iget-object v1, v0, Lkwb;->L:Ljava/lang/CharSequence;

    .line 116
    .line 117
    if-eqz v1, :cond_0

    .line 118
    .line 119
    invoke-virtual {v1}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 120
    .line 121
    .line 122
    move-result-object v1

    .line 123
    goto :goto_0

    .line 124
    :cond_0
    const/4 v1, 0x0

    .line 125
    :goto_0
    move-object/from16 v23, v1

    .line 126
    .line 127
    iget-object v1, v0, Lkwb;->v:Landroid/graphics/drawable/Icon;

    .line 128
    .line 129
    move-object/from16 v24, v1

    .line 130
    .line 131
    iget v1, v0, Lkwb;->w:I

    .line 132
    .line 133
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 134
    .line 135
    .line 136
    move-result-object v1

    .line 137
    move-object/from16 v25, v1

    .line 138
    .line 139
    const/16 v1, 0x26

    .line 140
    .line 141
    new-array v1, v1, [Ljava/lang/Object;

    .line 142
    .line 143
    const/16 v26, 0x17

    .line 144
    .line 145
    aput-object v25, v1, v26

    .line 146
    .line 147
    move-object/from16 v25, v1

    .line 148
    .line 149
    iget v1, v0, Lkwb;->x:I

    .line 150
    .line 151
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 152
    .line 153
    .line 154
    move-result-object v1

    .line 155
    const/16 v26, 0x18

    .line 156
    .line 157
    aput-object v1, v25, v26

    .line 158
    .line 159
    iget v1, v0, Lkwb;->y:F

    .line 160
    .line 161
    invoke-static {v1}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 162
    .line 163
    .line 164
    move-result-object v1

    .line 165
    const/16 v26, 0x19

    .line 166
    .line 167
    aput-object v1, v25, v26

    .line 168
    .line 169
    iget v1, v0, Lkwb;->z:F

    .line 170
    .line 171
    invoke-static {v1}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 172
    .line 173
    .line 174
    move-result-object v1

    .line 175
    const/16 v26, 0x1a

    .line 176
    .line 177
    aput-object v1, v25, v26

    .line 178
    .line 179
    iget v1, v0, Lkwb;->A:I

    .line 180
    .line 181
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 182
    .line 183
    .line 184
    move-result-object v1

    .line 185
    const/16 v26, 0x1b

    .line 186
    .line 187
    aput-object v1, v25, v26

    .line 188
    .line 189
    iget v1, v0, Lkwb;->B:F

    .line 190
    .line 191
    invoke-static {v1}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 192
    .line 193
    .line 194
    move-result-object v1

    .line 195
    const/16 v26, 0x1c

    .line 196
    .line 197
    aput-object v1, v25, v26

    .line 198
    .line 199
    iget v1, v0, Lkwb;->C:F

    .line 200
    .line 201
    invoke-static {v1}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 202
    .line 203
    .line 204
    move-result-object v1

    .line 205
    const/16 v26, 0x1d

    .line 206
    .line 207
    aput-object v1, v25, v26

    .line 208
    .line 209
    iget v1, v0, Lkwb;->D:I

    .line 210
    .line 211
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 212
    .line 213
    .line 214
    move-result-object v1

    .line 215
    const/16 v26, 0x1e

    .line 216
    .line 217
    aput-object v1, v25, v26

    .line 218
    .line 219
    iget v1, v0, Lkwb;->E:I

    .line 220
    .line 221
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 222
    .line 223
    .line 224
    move-result-object v1

    .line 225
    const/16 v26, 0x1f

    .line 226
    .line 227
    aput-object v1, v25, v26

    .line 228
    .line 229
    iget v1, v0, Lkwb;->F:I

    .line 230
    .line 231
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 232
    .line 233
    .line 234
    move-result-object v1

    .line 235
    const/16 v26, 0x20

    .line 236
    .line 237
    aput-object v1, v25, v26

    .line 238
    .line 239
    iget v1, v0, Lkwb;->G:I

    .line 240
    .line 241
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 242
    .line 243
    .line 244
    move-result-object v1

    .line 245
    const/16 v26, 0x21

    .line 246
    .line 247
    aput-object v1, v25, v26

    .line 248
    .line 249
    iget-object v1, v0, Lkwb;->H:Ljava/lang/String;

    .line 250
    .line 251
    move-object/from16 v26, v1

    .line 252
    .line 253
    iget-boolean v1, v0, Lkwb;->I:Z

    .line 254
    .line 255
    invoke-static {v1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 256
    .line 257
    .line 258
    move-result-object v1

    .line 259
    const/16 v27, 0x23

    .line 260
    .line 261
    aput-object v1, v25, v27

    .line 262
    .line 263
    iget v1, v0, Lkwb;->J:I

    .line 264
    .line 265
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 266
    .line 267
    .line 268
    move-result-object v1

    .line 269
    const/16 v27, 0x24

    .line 270
    .line 271
    aput-object v1, v25, v27

    .line 272
    .line 273
    iget v0, v0, Lkwb;->K:I

    .line 274
    .line 275
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 276
    .line 277
    .line 278
    move-result-object v0

    .line 279
    const/4 v1, 0x0

    .line 280
    aput-object v16, v25, v1

    .line 281
    .line 282
    const/4 v1, 0x1

    .line 283
    aput-object v2, v25, v1

    .line 284
    .line 285
    const/4 v1, 0x2

    .line 286
    aput-object v3, v25, v1

    .line 287
    .line 288
    const/4 v1, 0x3

    .line 289
    aput-object v4, v25, v1

    .line 290
    .line 291
    const/4 v1, 0x4

    .line 292
    aput-object v5, v25, v1

    .line 293
    .line 294
    const/4 v1, 0x5

    .line 295
    aput-object v6, v25, v1

    .line 296
    .line 297
    const/4 v1, 0x6

    .line 298
    aput-object v7, v25, v1

    .line 299
    .line 300
    const/4 v1, 0x7

    .line 301
    aput-object v8, v25, v1

    .line 302
    .line 303
    const/16 v1, 0x8

    .line 304
    .line 305
    aput-object v9, v25, v1

    .line 306
    .line 307
    const/16 v1, 0x9

    .line 308
    .line 309
    aput-object v10, v25, v1

    .line 310
    .line 311
    const/16 v1, 0xa

    .line 312
    .line 313
    aput-object v11, v25, v1

    .line 314
    .line 315
    const/16 v1, 0xb

    .line 316
    .line 317
    aput-object v12, v25, v1

    .line 318
    .line 319
    const/16 v1, 0xc

    .line 320
    .line 321
    aput-object v13, v25, v1

    .line 322
    .line 323
    const/16 v1, 0xd

    .line 324
    .line 325
    aput-object v14, v25, v1

    .line 326
    .line 327
    const/16 v1, 0xe

    .line 328
    .line 329
    aput-object v15, v25, v1

    .line 330
    .line 331
    const/16 v1, 0xf

    .line 332
    .line 333
    aput-object v17, v25, v1

    .line 334
    .line 335
    const/16 v1, 0x10

    .line 336
    .line 337
    aput-object v18, v25, v1

    .line 338
    .line 339
    const/16 v1, 0x11

    .line 340
    .line 341
    aput-object v19, v25, v1

    .line 342
    .line 343
    const/16 v1, 0x12

    .line 344
    .line 345
    aput-object v20, v25, v1

    .line 346
    .line 347
    const/16 v1, 0x13

    .line 348
    .line 349
    aput-object v21, v25, v1

    .line 350
    .line 351
    const/16 v1, 0x14

    .line 352
    .line 353
    aput-object v22, v25, v1

    .line 354
    .line 355
    const/16 v1, 0x15

    .line 356
    .line 357
    aput-object v23, v25, v1

    .line 358
    .line 359
    const/16 v1, 0x16

    .line 360
    .line 361
    aput-object v24, v25, v1

    .line 362
    .line 363
    const/16 v1, 0x22

    .line 364
    .line 365
    aput-object v26, v25, v1

    .line 366
    .line 367
    const/16 v1, 0x25

    .line 368
    .line 369
    aput-object v0, v25, v1

    .line 370
    .line 371
    invoke-static/range {v25 .. v25}, Lj$/util/Objects;->hash([Ljava/lang/Object;)I

    .line 372
    .line 373
    .line 374
    move-result v0

    .line 375
    return v0
.end method

.method public final toString()Ljava/lang/String;
    .locals 20

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    new-instance v1, Ljava/lang/StringBuilder;

    .line 4
    .line 5
    const-string v2, "RenderOptions(width="

    .line 6
    .line 7
    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 8
    .line 9
    .line 10
    iget v2, v0, Lkwb;->a:I

    .line 11
    .line 12
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 13
    .line 14
    .line 15
    const-string v2, ", height="

    .line 16
    .line 17
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 18
    .line 19
    .line 20
    iget v2, v0, Lkwb;->b:I

    .line 21
    .line 22
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 23
    .line 24
    .line 25
    const-string v2, ", minWidth="

    .line 26
    .line 27
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 28
    .line 29
    .line 30
    iget v2, v0, Lkwb;->c:I

    .line 31
    .line 32
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 33
    .line 34
    .line 35
    const-string v2, ", minHeight="

    .line 36
    .line 37
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 38
    .line 39
    .line 40
    iget v2, v0, Lkwb;->d:I

    .line 41
    .line 42
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 43
    .line 44
    .line 45
    const-string v2, ", maxWidth="

    .line 46
    .line 47
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 48
    .line 49
    .line 50
    iget v2, v0, Lkwb;->e:I

    .line 51
    .line 52
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 53
    .line 54
    .line 55
    const-string v2, ", maxHeight="

    .line 56
    .line 57
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 58
    .line 59
    .line 60
    iget v2, v0, Lkwb;->f:I

    .line 61
    .line 62
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 63
    .line 64
    .line 65
    const-string v2, ", uiType="

    .line 66
    .line 67
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 68
    .line 69
    .line 70
    iget v2, v0, Lkwb;->g:I

    .line 71
    .line 72
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 73
    .line 74
    .line 75
    const-string v2, ", icon="

    .line 76
    .line 77
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 78
    .line 79
    .line 80
    iget-object v2, v0, Lkwb;->h:Landroid/graphics/drawable/Icon;

    .line 81
    .line 82
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 83
    .line 84
    .line 85
    const-string v2, ", iconWidth="

    .line 86
    .line 87
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 88
    .line 89
    .line 90
    iget v2, v0, Lkwb;->i:I

    .line 91
    .line 92
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 93
    .line 94
    .line 95
    const-string v2, ", iconHeight="

    .line 96
    .line 97
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 98
    .line 99
    .line 100
    iget v2, v0, Lkwb;->j:I

    .line 101
    .line 102
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 103
    .line 104
    .line 105
    const-string v2, ", iconScaleX="

    .line 106
    .line 107
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 108
    .line 109
    .line 110
    iget v2, v0, Lkwb;->k:F

    .line 111
    .line 112
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(F)Ljava/lang/StringBuilder;

    .line 113
    .line 114
    .line 115
    const-string v2, ", iconScaleY="

    .line 116
    .line 117
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 118
    .line 119
    .line 120
    iget v2, v0, Lkwb;->l:F

    .line 121
    .line 122
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(F)Ljava/lang/StringBuilder;

    .line 123
    .line 124
    .line 125
    const-string v2, ", background="

    .line 126
    .line 127
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 128
    .line 129
    .line 130
    iget-object v2, v0, Lkwb;->m:Landroid/graphics/drawable/Icon;

    .line 131
    .line 132
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 133
    .line 134
    .line 135
    const-string v2, ", label="

    .line 136
    .line 137
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 138
    .line 139
    .line 140
    iget-object v2, v0, Lkwb;->n:Ljava/lang/String;

    .line 141
    .line 142
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 143
    .line 144
    .line 145
    const-string v2, ", labelColor="

    .line 146
    .line 147
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 148
    .line 149
    .line 150
    iget v2, v0, Lkwb;->o:I

    .line 151
    .line 152
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 153
    .line 154
    .line 155
    const-string v2, ", fontFamily="

    .line 156
    .line 157
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 158
    .line 159
    .line 160
    iget-object v2, v0, Lkwb;->p:Ljava/lang/String;

    .line 161
    .line 162
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 163
    .line 164
    .line 165
    const-string v2, ", textSizeInPixels="

    .line 166
    .line 167
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 168
    .line 169
    .line 170
    iget v2, v0, Lkwb;->q:F

    .line 171
    .line 172
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(F)Ljava/lang/StringBuilder;

    .line 173
    .line 174
    .line 175
    const-string v2, ", textScaleX="

    .line 176
    .line 177
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 178
    .line 179
    .line 180
    iget v2, v0, Lkwb;->r:F

    .line 181
    .line 182
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(F)Ljava/lang/StringBuilder;

    .line 183
    .line 184
    .line 185
    const-string v2, ", windowToken="

    .line 186
    .line 187
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 188
    .line 189
    .line 190
    iget-object v2, v0, Lkwb;->s:Landroid/os/IBinder;

    .line 191
    .line 192
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 193
    .line 194
    .line 195
    const-string v2, ", contentDescription="

    .line 196
    .line 197
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 198
    .line 199
    .line 200
    iget-object v2, v0, Lkwb;->t:Ljava/lang/String;

    .line 201
    .line 202
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 203
    .line 204
    .line 205
    iget v2, v0, Lkwb;->K:I

    .line 206
    .line 207
    iget v3, v0, Lkwb;->J:I

    .line 208
    .line 209
    iget-boolean v4, v0, Lkwb;->I:Z

    .line 210
    .line 211
    iget-object v5, v0, Lkwb;->H:Ljava/lang/String;

    .line 212
    .line 213
    iget v6, v0, Lkwb;->G:I

    .line 214
    .line 215
    iget v7, v0, Lkwb;->F:I

    .line 216
    .line 217
    iget v8, v0, Lkwb;->E:I

    .line 218
    .line 219
    iget v9, v0, Lkwb;->D:I

    .line 220
    .line 221
    iget v10, v0, Lkwb;->C:F

    .line 222
    .line 223
    iget v11, v0, Lkwb;->B:F

    .line 224
    .line 225
    iget v12, v0, Lkwb;->A:I

    .line 226
    .line 227
    iget v13, v0, Lkwb;->z:F

    .line 228
    .line 229
    iget v14, v0, Lkwb;->y:F

    .line 230
    .line 231
    iget v15, v0, Lkwb;->x:I

    .line 232
    .line 233
    move/from16 v16, v2

    .line 234
    .line 235
    iget v2, v0, Lkwb;->w:I

    .line 236
    .line 237
    move/from16 v17, v3

    .line 238
    .line 239
    iget-object v3, v0, Lkwb;->v:Landroid/graphics/drawable/Icon;

    .line 240
    .line 241
    move/from16 v18, v4

    .line 242
    .line 243
    iget-object v4, v0, Lkwb;->L:Ljava/lang/CharSequence;

    .line 244
    .line 245
    iget-object v0, v0, Lkwb;->u:Ljava/lang/String;

    .line 246
    .line 247
    move-object/from16 v19, v5

    .line 248
    .line 249
    const-string v5, ", roleDescription="

    .line 250
    .line 251
    invoke-virtual {v1, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 252
    .line 253
    .line 254
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 255
    .line 256
    .line 257
    const-string v0, ", accessibilityPaneTitle="

    .line 258
    .line 259
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 260
    .line 261
    .line 262
    invoke-virtual {v1, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 263
    .line 264
    .line 265
    const-string v0, ", subIcon="

    .line 266
    .line 267
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 268
    .line 269
    .line 270
    invoke-virtual {v1, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 271
    .line 272
    .line 273
    const-string v0, ", subIconWidth="

    .line 274
    .line 275
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 276
    .line 277
    .line 278
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 279
    .line 280
    .line 281
    const-string v0, ", subIconHeight="

    .line 282
    .line 283
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 284
    .line 285
    .line 286
    invoke-virtual {v1, v15}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 287
    .line 288
    .line 289
    const-string v0, ", subIconScaleX="

    .line 290
    .line 291
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 292
    .line 293
    .line 294
    invoke-virtual {v1, v14}, Ljava/lang/StringBuilder;->append(F)Ljava/lang/StringBuilder;

    .line 295
    .line 296
    .line 297
    const-string v0, ", subIconScaleY="

    .line 298
    .line 299
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 300
    .line 301
    .line 302
    invoke-virtual {v1, v13}, Ljava/lang/StringBuilder;->append(F)Ljava/lang/StringBuilder;

    .line 303
    .line 304
    .line 305
    const-string v0, ", backgroundRippleColor="

    .line 306
    .line 307
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 308
    .line 309
    .line 310
    invoke-virtual {v1, v12}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 311
    .line 312
    .line 313
    const-string v0, ", lineSpacingExtra="

    .line 314
    .line 315
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 316
    .line 317
    .line 318
    invoke-virtual {v1, v11}, Ljava/lang/StringBuilder;->append(F)Ljava/lang/StringBuilder;

    .line 319
    .line 320
    .line 321
    const-string v0, ", lineSpacingMultiplier="

    .line 322
    .line 323
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 324
    .line 325
    .line 326
    invoke-virtual {v1, v10}, Ljava/lang/StringBuilder;->append(F)Ljava/lang/StringBuilder;

    .line 327
    .line 328
    .line 329
    const-string v0, ", textWeight="

    .line 330
    .line 331
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 332
    .line 333
    .line 334
    invoke-virtual {v1, v9}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 335
    .line 336
    .line 337
    const-string v0, ", consentVersion="

    .line 338
    .line 339
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 340
    .line 341
    .line 342
    invoke-virtual {v1, v8}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 343
    .line 344
    .line 345
    const-string v0, ", backgroundWidth="

    .line 346
    .line 347
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 348
    .line 349
    .line 350
    invoke-virtual {v1, v7}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 351
    .line 352
    .line 353
    const-string v0, ", backgroundHeight="

    .line 354
    .line 355
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 356
    .line 357
    .line 358
    invoke-virtual {v1, v6}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 359
    .line 360
    .line 361
    const-string v0, ", packageName="

    .line 362
    .line 363
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 364
    .line 365
    .line 366
    move-object/from16 v0, v19

    .line 367
    .line 368
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 369
    .line 370
    .line 371
    const-string v0, ", supportsRenderCancelledError="

    .line 372
    .line 373
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 374
    .line 375
    .line 376
    move/from16 v0, v18

    .line 377
    .line 378
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 379
    .line 380
    .line 381
    const-string v0, ", requestKey="

    .line 382
    .line 383
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 384
    .line 385
    .line 386
    move/from16 v0, v17

    .line 387
    .line 388
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 389
    .line 390
    .line 391
    const-string v0, ", interactionMode="

    .line 392
    .line 393
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 394
    .line 395
    .line 396
    move/from16 v0, v16

    .line 397
    .line 398
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 399
    .line 400
    .line 401
    const/16 v0, 0x29

    .line 402
    .line 403
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 404
    .line 405
    .line 406
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 407
    .line 408
    .line 409
    move-result-object v0

    .line 410
    return-object v0
.end method

.method public final writeToParcel(Landroid/os/Parcel;I)V
    .locals 4

    .line 1
    const-string v0, "dest"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget v0, p0, Lkwb;->a:I

    .line 7
    .line 8
    const/16 v1, 0x4f45

    .line 9
    .line 10
    invoke-static {p1, v1}, Llqe;->n(Landroid/os/Parcel;I)I

    .line 11
    .line 12
    .line 13
    move-result v1

    .line 14
    const/4 v2, 0x1

    .line 15
    invoke-static {p1, v2, v0}, Llqe;->s(Landroid/os/Parcel;II)V

    .line 16
    .line 17
    .line 18
    const/4 v0, 0x2

    .line 19
    iget v2, p0, Lkwb;->b:I

    .line 20
    .line 21
    invoke-static {p1, v0, v2}, Llqe;->s(Landroid/os/Parcel;II)V

    .line 22
    .line 23
    .line 24
    const/4 v0, 0x3

    .line 25
    iget v2, p0, Lkwb;->c:I

    .line 26
    .line 27
    invoke-static {p1, v0, v2}, Llqe;->s(Landroid/os/Parcel;II)V

    .line 28
    .line 29
    .line 30
    const/4 v0, 0x4

    .line 31
    iget v2, p0, Lkwb;->d:I

    .line 32
    .line 33
    invoke-static {p1, v0, v2}, Llqe;->s(Landroid/os/Parcel;II)V

    .line 34
    .line 35
    .line 36
    const/4 v0, 0x5

    .line 37
    iget v2, p0, Lkwb;->e:I

    .line 38
    .line 39
    invoke-static {p1, v0, v2}, Llqe;->s(Landroid/os/Parcel;II)V

    .line 40
    .line 41
    .line 42
    const/4 v0, 0x6

    .line 43
    iget v2, p0, Lkwb;->f:I

    .line 44
    .line 45
    invoke-static {p1, v0, v2}, Llqe;->s(Landroid/os/Parcel;II)V

    .line 46
    .line 47
    .line 48
    const/4 v0, 0x7

    .line 49
    iget v2, p0, Lkwb;->g:I

    .line 50
    .line 51
    invoke-static {p1, v0, v2}, Llqe;->s(Landroid/os/Parcel;II)V

    .line 52
    .line 53
    .line 54
    const/16 v0, 0x8

    .line 55
    .line 56
    iget-object v2, p0, Lkwb;->h:Landroid/graphics/drawable/Icon;

    .line 57
    .line 58
    invoke-static {p1, v0, v2, p2}, Llqe;->F(Landroid/os/Parcel;ILandroid/os/Parcelable;I)V

    .line 59
    .line 60
    .line 61
    const/16 v0, 0x9

    .line 62
    .line 63
    iget v2, p0, Lkwb;->i:I

    .line 64
    .line 65
    invoke-static {p1, v0, v2}, Llqe;->s(Landroid/os/Parcel;II)V

    .line 66
    .line 67
    .line 68
    const/16 v0, 0xa

    .line 69
    .line 70
    iget v2, p0, Lkwb;->j:I

    .line 71
    .line 72
    invoke-static {p1, v0, v2}, Llqe;->s(Landroid/os/Parcel;II)V

    .line 73
    .line 74
    .line 75
    const/16 v0, 0xb

    .line 76
    .line 77
    iget v2, p0, Lkwb;->k:F

    .line 78
    .line 79
    invoke-static {p1, v0, v2}, Llqe;->r(Landroid/os/Parcel;IF)V

    .line 80
    .line 81
    .line 82
    const/16 v0, 0xc

    .line 83
    .line 84
    iget v2, p0, Lkwb;->l:F

    .line 85
    .line 86
    invoke-static {p1, v0, v2}, Llqe;->r(Landroid/os/Parcel;IF)V

    .line 87
    .line 88
    .line 89
    const/16 v0, 0xd

    .line 90
    .line 91
    iget-object v2, p0, Lkwb;->m:Landroid/graphics/drawable/Icon;

    .line 92
    .line 93
    invoke-static {p1, v0, v2, p2}, Llqe;->F(Landroid/os/Parcel;ILandroid/os/Parcelable;I)V

    .line 94
    .line 95
    .line 96
    const/16 v0, 0xe

    .line 97
    .line 98
    iget-object v2, p0, Lkwb;->n:Ljava/lang/String;

    .line 99
    .line 100
    invoke-static {p1, v0, v2}, Llqe;->G(Landroid/os/Parcel;ILjava/lang/String;)V

    .line 101
    .line 102
    .line 103
    const/16 v0, 0xf

    .line 104
    .line 105
    iget v2, p0, Lkwb;->o:I

    .line 106
    .line 107
    invoke-static {p1, v0, v2}, Llqe;->s(Landroid/os/Parcel;II)V

    .line 108
    .line 109
    .line 110
    const/16 v0, 0x10

    .line 111
    .line 112
    iget-object v2, p0, Lkwb;->p:Ljava/lang/String;

    .line 113
    .line 114
    invoke-static {p1, v0, v2}, Llqe;->G(Landroid/os/Parcel;ILjava/lang/String;)V

    .line 115
    .line 116
    .line 117
    const/16 v0, 0x11

    .line 118
    .line 119
    iget v2, p0, Lkwb;->q:F

    .line 120
    .line 121
    invoke-static {p1, v0, v2}, Llqe;->r(Landroid/os/Parcel;IF)V

    .line 122
    .line 123
    .line 124
    const/16 v0, 0x12

    .line 125
    .line 126
    iget v2, p0, Lkwb;->r:F

    .line 127
    .line 128
    invoke-static {p1, v0, v2}, Llqe;->r(Landroid/os/Parcel;IF)V

    .line 129
    .line 130
    .line 131
    const/16 v0, 0x13

    .line 132
    .line 133
    iget-object v2, p0, Lkwb;->s:Landroid/os/IBinder;

    .line 134
    .line 135
    invoke-static {p1, v0, v2}, Llqe;->A(Landroid/os/Parcel;ILandroid/os/IBinder;)V

    .line 136
    .line 137
    .line 138
    const/16 v0, 0x14

    .line 139
    .line 140
    iget-object v2, p0, Lkwb;->t:Ljava/lang/String;

    .line 141
    .line 142
    invoke-static {p1, v0, v2}, Llqe;->G(Landroid/os/Parcel;ILjava/lang/String;)V

    .line 143
    .line 144
    .line 145
    const/16 v0, 0x15

    .line 146
    .line 147
    iget-object v2, p0, Lkwb;->u:Ljava/lang/String;

    .line 148
    .line 149
    invoke-static {p1, v0, v2}, Llqe;->G(Landroid/os/Parcel;ILjava/lang/String;)V

    .line 150
    .line 151
    .line 152
    iget-object v0, p0, Lkwb;->L:Ljava/lang/CharSequence;

    .line 153
    .line 154
    if-nez v0, :cond_0

    .line 155
    .line 156
    const/4 v0, 0x0

    .line 157
    goto :goto_0

    .line 158
    :cond_0
    new-instance v2, Landroid/os/Bundle;

    .line 159
    .line 160
    invoke-direct {v2}, Landroid/os/Bundle;-><init>()V

    .line 161
    .line 162
    .line 163
    const-string v3, "accessibility_pane_title"

    .line 164
    .line 165
    invoke-virtual {v2, v3, v0}, Landroid/os/Bundle;->putCharSequence(Ljava/lang/String;Ljava/lang/CharSequence;)V

    .line 166
    .line 167
    .line 168
    move-object v0, v2

    .line 169
    :goto_0
    const/16 v2, 0x16

    .line 170
    .line 171
    invoke-static {p1, v2, v0}, Llqe;->w(Landroid/os/Parcel;ILandroid/os/Bundle;)V

    .line 172
    .line 173
    .line 174
    const/16 v0, 0x17

    .line 175
    .line 176
    iget-object v2, p0, Lkwb;->v:Landroid/graphics/drawable/Icon;

    .line 177
    .line 178
    invoke-static {p1, v0, v2, p2}, Llqe;->F(Landroid/os/Parcel;ILandroid/os/Parcelable;I)V

    .line 179
    .line 180
    .line 181
    const/16 p2, 0x18

    .line 182
    .line 183
    iget v0, p0, Lkwb;->w:I

    .line 184
    .line 185
    invoke-static {p1, p2, v0}, Llqe;->s(Landroid/os/Parcel;II)V

    .line 186
    .line 187
    .line 188
    const/16 p2, 0x19

    .line 189
    .line 190
    iget v0, p0, Lkwb;->x:I

    .line 191
    .line 192
    invoke-static {p1, p2, v0}, Llqe;->s(Landroid/os/Parcel;II)V

    .line 193
    .line 194
    .line 195
    const/16 p2, 0x1a

    .line 196
    .line 197
    iget v0, p0, Lkwb;->y:F

    .line 198
    .line 199
    invoke-static {p1, p2, v0}, Llqe;->r(Landroid/os/Parcel;IF)V

    .line 200
    .line 201
    .line 202
    const/16 p2, 0x1b

    .line 203
    .line 204
    iget v0, p0, Lkwb;->z:F

    .line 205
    .line 206
    invoke-static {p1, p2, v0}, Llqe;->r(Landroid/os/Parcel;IF)V

    .line 207
    .line 208
    .line 209
    const/16 p2, 0x1c

    .line 210
    .line 211
    iget v0, p0, Lkwb;->A:I

    .line 212
    .line 213
    invoke-static {p1, p2, v0}, Llqe;->s(Landroid/os/Parcel;II)V

    .line 214
    .line 215
    .line 216
    const/16 p2, 0x1d

    .line 217
    .line 218
    iget v0, p0, Lkwb;->B:F

    .line 219
    .line 220
    invoke-static {p1, p2, v0}, Llqe;->r(Landroid/os/Parcel;IF)V

    .line 221
    .line 222
    .line 223
    const/16 p2, 0x1e

    .line 224
    .line 225
    iget v0, p0, Lkwb;->C:F

    .line 226
    .line 227
    invoke-static {p1, p2, v0}, Llqe;->r(Landroid/os/Parcel;IF)V

    .line 228
    .line 229
    .line 230
    const/16 p2, 0x1f

    .line 231
    .line 232
    iget v0, p0, Lkwb;->D:I

    .line 233
    .line 234
    invoke-static {p1, p2, v0}, Llqe;->s(Landroid/os/Parcel;II)V

    .line 235
    .line 236
    .line 237
    const/16 p2, 0x20

    .line 238
    .line 239
    iget v0, p0, Lkwb;->E:I

    .line 240
    .line 241
    invoke-static {p1, p2, v0}, Llqe;->s(Landroid/os/Parcel;II)V

    .line 242
    .line 243
    .line 244
    const/16 p2, 0x21

    .line 245
    .line 246
    iget v0, p0, Lkwb;->F:I

    .line 247
    .line 248
    invoke-static {p1, p2, v0}, Llqe;->s(Landroid/os/Parcel;II)V

    .line 249
    .line 250
    .line 251
    const/16 p2, 0x22

    .line 252
    .line 253
    iget v0, p0, Lkwb;->G:I

    .line 254
    .line 255
    invoke-static {p1, p2, v0}, Llqe;->s(Landroid/os/Parcel;II)V

    .line 256
    .line 257
    .line 258
    const/16 p2, 0x23

    .line 259
    .line 260
    iget-object v0, p0, Lkwb;->H:Ljava/lang/String;

    .line 261
    .line 262
    invoke-static {p1, p2, v0}, Llqe;->G(Landroid/os/Parcel;ILjava/lang/String;)V

    .line 263
    .line 264
    .line 265
    const/16 p2, 0x24

    .line 266
    .line 267
    iget-boolean v0, p0, Lkwb;->I:Z

    .line 268
    .line 269
    invoke-static {p1, p2, v0}, Llqe;->p(Landroid/os/Parcel;IZ)V

    .line 270
    .line 271
    .line 272
    const/16 p2, 0x25

    .line 273
    .line 274
    iget v0, p0, Lkwb;->J:I

    .line 275
    .line 276
    invoke-static {p1, p2, v0}, Llqe;->s(Landroid/os/Parcel;II)V

    .line 277
    .line 278
    .line 279
    const/16 p2, 0x26

    .line 280
    .line 281
    iget p0, p0, Lkwb;->K:I

    .line 282
    .line 283
    invoke-static {p1, p2, p0}, Llqe;->s(Landroid/os/Parcel;II)V

    .line 284
    .line 285
    .line 286
    invoke-static {p1, v1}, Llqe;->o(Landroid/os/Parcel;I)V

    .line 287
    .line 288
    .line 289
    return-void
.end method
