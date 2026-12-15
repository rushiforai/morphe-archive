.class public final enum Lxtw;
.super Ljava/lang/Enum;
.source "PG"

# interfaces
.implements Laaxi;


# static fields
.field private static final synthetic B:[Lxtw;

.field public static final enum a:Lxtw;

.field public static final enum b:Lxtw;

.field public static final enum c:Lxtw;

.field public static final enum d:Lxtw;

.field public static final enum e:Lxtw;

.field public static final enum f:Lxtw;

.field public static final enum g:Lxtw;

.field public static final enum h:Lxtw;

.field public static final enum i:Lxtw;

.field public static final enum j:Lxtw;

.field public static final enum k:Lxtw;

.field public static final enum l:Lxtw;

.field public static final enum m:Lxtw;

.field public static final enum n:Lxtw;

.field public static final enum o:Lxtw;

.field public static final enum p:Lxtw;
    .annotation runtime Ljava/lang/Deprecated;
    .end annotation
.end field

.field public static final enum q:Lxtw;

.field public static final enum r:Lxtw;

.field public static final enum s:Lxtw;

.field public static final enum t:Lxtw;

.field public static final enum u:Lxtw;

.field public static final enum v:Lxtw;

.field public static final enum w:Lxtw;

.field public static final enum x:Lxtw;

.field public static final enum y:Lxtw;

.field public static final enum z:Lxtw;


# instance fields
.field public final A:I


# direct methods
.method static constructor <clinit>()V
    .locals 15

    .line 1
    new-instance v0, Lxtw;

    .line 2
    .line 3
    const-string v1, "UNKNOWN_TRIGGER_SOURCE"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    invoke-direct {v0, v1, v2, v2}, Lxtw;-><init>(Ljava/lang/String;II)V

    .line 7
    .line 8
    .line 9
    sput-object v0, Lxtw;->a:Lxtw;

    .line 10
    .line 11
    const/16 v1, 0x1a

    .line 12
    .line 13
    new-array v1, v1, [Lxtw;

    .line 14
    .line 15
    aput-object v0, v1, v2

    .line 16
    .line 17
    new-instance v0, Lxtw;

    .line 18
    .line 19
    const-string v2, "WORD_END"

    .line 20
    .line 21
    const/4 v3, 0x1

    .line 22
    invoke-direct {v0, v2, v3, v3}, Lxtw;-><init>(Ljava/lang/String;II)V

    .line 23
    .line 24
    .line 25
    sput-object v0, Lxtw;->b:Lxtw;

    .line 26
    .line 27
    aput-object v0, v1, v3

    .line 28
    .line 29
    new-instance v0, Lxtw;

    .line 30
    .line 31
    const-string v2, "EOS_AFTER_GESTURE"

    .line 32
    .line 33
    const/4 v3, 0x2

    .line 34
    const/16 v4, 0x9

    .line 35
    .line 36
    invoke-direct {v0, v2, v3, v4}, Lxtw;-><init>(Ljava/lang/String;II)V

    .line 37
    .line 38
    .line 39
    sput-object v0, Lxtw;->c:Lxtw;

    .line 40
    .line 41
    aput-object v0, v1, v3

    .line 42
    .line 43
    new-instance v0, Lxtw;

    .line 44
    .line 45
    const-string v2, "EOS_ON_NWP"

    .line 46
    .line 47
    const/4 v5, 0x3

    .line 48
    const/16 v6, 0xa

    .line 49
    .line 50
    invoke-direct {v0, v2, v5, v6}, Lxtw;-><init>(Ljava/lang/String;II)V

    .line 51
    .line 52
    .line 53
    sput-object v0, Lxtw;->d:Lxtw;

    .line 54
    .line 55
    aput-object v0, v1, v5

    .line 56
    .line 57
    new-instance v0, Lxtw;

    .line 58
    .line 59
    const-string v2, "DELAYED_EOS_ON_NWP"

    .line 60
    .line 61
    const/4 v7, 0x4

    .line 62
    const/16 v8, 0xf

    .line 63
    .line 64
    invoke-direct {v0, v2, v7, v8}, Lxtw;-><init>(Ljava/lang/String;II)V

    .line 65
    .line 66
    .line 67
    sput-object v0, Lxtw;->e:Lxtw;

    .line 68
    .line 69
    aput-object v0, v1, v7

    .line 70
    .line 71
    new-instance v0, Lxtw;

    .line 72
    .line 73
    const-string v2, "WORD_ON_ZERO_STATE"

    .line 74
    .line 75
    const/4 v9, 0x5

    .line 76
    const/16 v10, 0xb

    .line 77
    .line 78
    invoke-direct {v0, v2, v9, v10}, Lxtw;-><init>(Ljava/lang/String;II)V

    .line 79
    .line 80
    .line 81
    sput-object v0, Lxtw;->f:Lxtw;

    .line 82
    .line 83
    aput-object v0, v1, v9

    .line 84
    .line 85
    new-instance v0, Lxtw;

    .line 86
    .line 87
    const-string v2, "EOS_UNKNOWN"

    .line 88
    .line 89
    const/4 v11, 0x6

    .line 90
    const/16 v12, 0xc

    .line 91
    .line 92
    invoke-direct {v0, v2, v11, v12}, Lxtw;-><init>(Ljava/lang/String;II)V

    .line 93
    .line 94
    .line 95
    sput-object v0, Lxtw;->g:Lxtw;

    .line 96
    .line 97
    aput-object v0, v1, v11

    .line 98
    .line 99
    new-instance v0, Lxtw;

    .line 100
    .line 101
    const-string v2, "SENTENCE_END"

    .line 102
    .line 103
    const/4 v13, 0x7

    .line 104
    invoke-direct {v0, v2, v13, v3}, Lxtw;-><init>(Ljava/lang/String;II)V

    .line 105
    .line 106
    .line 107
    sput-object v0, Lxtw;->h:Lxtw;

    .line 108
    .line 109
    aput-object v0, v1, v13

    .line 110
    .line 111
    new-instance v0, Lxtw;

    .line 112
    .line 113
    const-string v2, "TEXT_SELECTION"

    .line 114
    .line 115
    const/16 v3, 0x8

    .line 116
    .line 117
    const/16 v14, 0xd

    .line 118
    .line 119
    invoke-direct {v0, v2, v3, v14}, Lxtw;-><init>(Ljava/lang/String;II)V

    .line 120
    .line 121
    .line 122
    sput-object v0, Lxtw;->i:Lxtw;

    .line 123
    .line 124
    aput-object v0, v1, v3

    .line 125
    .line 126
    new-instance v0, Lxtw;

    .line 127
    .line 128
    const-string v2, "NGA_AUTO_FIX"

    .line 129
    .line 130
    invoke-direct {v0, v2, v4, v5}, Lxtw;-><init>(Ljava/lang/String;II)V

    .line 131
    .line 132
    .line 133
    sput-object v0, Lxtw;->j:Lxtw;

    .line 134
    .line 135
    aput-object v0, v1, v4

    .line 136
    .line 137
    new-instance v0, Lxtw;

    .line 138
    .line 139
    const-string v2, "NGA_FIX_IT_COMMAND"

    .line 140
    .line 141
    const/16 v4, 0xe

    .line 142
    .line 143
    invoke-direct {v0, v2, v6, v4}, Lxtw;-><init>(Ljava/lang/String;II)V

    .line 144
    .line 145
    .line 146
    sput-object v0, Lxtw;->k:Lxtw;

    .line 147
    .line 148
    aput-object v0, v1, v6

    .line 149
    .line 150
    new-instance v0, Lxtw;

    .line 151
    .line 152
    const-string v2, "NGA_SMARTEDIT_FIX"

    .line 153
    .line 154
    const/16 v5, 0x10

    .line 155
    .line 156
    invoke-direct {v0, v2, v10, v5}, Lxtw;-><init>(Ljava/lang/String;II)V

    .line 157
    .line 158
    .line 159
    sput-object v0, Lxtw;->l:Lxtw;

    .line 160
    .line 161
    aput-object v0, v1, v10

    .line 162
    .line 163
    new-instance v0, Lxtw;

    .line 164
    .line 165
    const-string v2, "KEYBOARD_FROM_ACCESS_POINT"

    .line 166
    .line 167
    invoke-direct {v0, v2, v12, v7}, Lxtw;-><init>(Ljava/lang/String;II)V

    .line 168
    .line 169
    .line 170
    sput-object v0, Lxtw;->m:Lxtw;

    .line 171
    .line 172
    aput-object v0, v1, v12

    .line 173
    .line 174
    new-instance v0, Lxtw;

    .line 175
    .line 176
    const-string v2, "KEYBOARD_FROM_UNKNOWN"

    .line 177
    .line 178
    invoke-direct {v0, v2, v14, v9}, Lxtw;-><init>(Ljava/lang/String;II)V

    .line 179
    .line 180
    .line 181
    sput-object v0, Lxtw;->n:Lxtw;

    .line 182
    .line 183
    aput-object v0, v1, v14

    .line 184
    .line 185
    new-instance v0, Lxtw;

    .line 186
    .line 187
    const-string v2, "KEYBOARD_FROM_RETRY"

    .line 188
    .line 189
    invoke-direct {v0, v2, v4, v11}, Lxtw;-><init>(Ljava/lang/String;II)V

    .line 190
    .line 191
    .line 192
    sput-object v0, Lxtw;->o:Lxtw;

    .line 193
    .line 194
    aput-object v0, v1, v4

    .line 195
    .line 196
    new-instance v0, Lxtw;

    .line 197
    .line 198
    const-string v2, "KEYBOARD_FROM_MORE_FIXES"

    .line 199
    .line 200
    invoke-direct {v0, v2, v8, v13}, Lxtw;-><init>(Ljava/lang/String;II)V

    .line 201
    .line 202
    .line 203
    sput-object v0, Lxtw;->p:Lxtw;

    .line 204
    .line 205
    aput-object v0, v1, v8

    .line 206
    .line 207
    new-instance v0, Lxtw;

    .line 208
    .line 209
    const-string v2, "KEYBOARD_FROM_NGA"

    .line 210
    .line 211
    invoke-direct {v0, v2, v5, v3}, Lxtw;-><init>(Ljava/lang/String;II)V

    .line 212
    .line 213
    .line 214
    sput-object v0, Lxtw;->q:Lxtw;

    .line 215
    .line 216
    aput-object v0, v1, v5

    .line 217
    .line 218
    new-instance v0, Lxtw;

    .line 219
    .line 220
    const-string v2, "KEYBOARD_FROM_SPELL_CHECKER"

    .line 221
    .line 222
    const/16 v3, 0x11

    .line 223
    .line 224
    invoke-direct {v0, v2, v3, v3}, Lxtw;-><init>(Ljava/lang/String;II)V

    .line 225
    .line 226
    .line 227
    sput-object v0, Lxtw;->r:Lxtw;

    .line 228
    .line 229
    aput-object v0, v1, v3

    .line 230
    .line 231
    new-instance v0, Lxtw;

    .line 232
    .line 233
    const-string v2, "KEYBOARD_FROM_CLIPBOARD"

    .line 234
    .line 235
    const/16 v3, 0x12

    .line 236
    .line 237
    invoke-direct {v0, v2, v3, v3}, Lxtw;-><init>(Ljava/lang/String;II)V

    .line 238
    .line 239
    .line 240
    sput-object v0, Lxtw;->s:Lxtw;

    .line 241
    .line 242
    aput-object v0, v1, v3

    .line 243
    .line 244
    new-instance v0, Lxtw;

    .line 245
    .line 246
    const-string v2, "KEYBOARD_FROM_JARVIS_PROMPT"

    .line 247
    .line 248
    const/16 v3, 0x13

    .line 249
    .line 250
    invoke-direct {v0, v2, v3, v3}, Lxtw;-><init>(Ljava/lang/String;II)V

    .line 251
    .line 252
    .line 253
    sput-object v0, Lxtw;->t:Lxtw;

    .line 254
    .line 255
    aput-object v0, v1, v3

    .line 256
    .line 257
    new-instance v0, Lxtw;

    .line 258
    .line 259
    const-string v2, "KEYBOARD_FROM_ACCESS_POINT_COOPERATIVE_MODE"

    .line 260
    .line 261
    const/16 v3, 0x14

    .line 262
    .line 263
    invoke-direct {v0, v2, v3, v3}, Lxtw;-><init>(Ljava/lang/String;II)V

    .line 264
    .line 265
    .line 266
    sput-object v0, Lxtw;->u:Lxtw;

    .line 267
    .line 268
    aput-object v0, v1, v3

    .line 269
    .line 270
    new-instance v0, Lxtw;

    .line 271
    .line 272
    const-string v2, "KEYBOARD_FROM_SMART_RETRY_PCV2"

    .line 273
    .line 274
    const/16 v3, 0x15

    .line 275
    .line 276
    invoke-direct {v0, v2, v3, v3}, Lxtw;-><init>(Ljava/lang/String;II)V

    .line 277
    .line 278
    .line 279
    sput-object v0, Lxtw;->v:Lxtw;

    .line 280
    .line 281
    aput-object v0, v1, v3

    .line 282
    .line 283
    new-instance v0, Lxtw;

    .line 284
    .line 285
    const-string v2, "JETSON_VOICE_ACTION"

    .line 286
    .line 287
    const/16 v3, 0x16

    .line 288
    .line 289
    invoke-direct {v0, v2, v3, v3}, Lxtw;-><init>(Ljava/lang/String;II)V

    .line 290
    .line 291
    .line 292
    sput-object v0, Lxtw;->w:Lxtw;

    .line 293
    .line 294
    const/16 v2, 0x16

    .line 295
    .line 296
    aput-object v0, v1, v2

    .line 297
    .line 298
    new-instance v0, Lxtw;

    .line 299
    .line 300
    const-string v2, "KEYBOARD_FROM_ACCESS_POINT_WITH_SCREEN_CONTENT"

    .line 301
    .line 302
    const/16 v3, 0x17

    .line 303
    .line 304
    invoke-direct {v0, v2, v3, v3}, Lxtw;-><init>(Ljava/lang/String;II)V

    .line 305
    .line 306
    .line 307
    sput-object v0, Lxtw;->x:Lxtw;

    .line 308
    .line 309
    const/16 v2, 0x17

    .line 310
    .line 311
    aput-object v0, v1, v2

    .line 312
    .line 313
    new-instance v0, Lxtw;

    .line 314
    .line 315
    const-string v2, "KEYBOARD_FROM_ACCESS_POINT_COOPERATIVE_MODE_WITH_SCREEN_CONTENT"

    .line 316
    .line 317
    const/16 v3, 0x18

    .line 318
    .line 319
    invoke-direct {v0, v2, v3, v3}, Lxtw;-><init>(Ljava/lang/String;II)V

    .line 320
    .line 321
    .line 322
    sput-object v0, Lxtw;->y:Lxtw;

    .line 323
    .line 324
    const/16 v2, 0x18

    .line 325
    .line 326
    aput-object v0, v1, v2

    .line 327
    .line 328
    new-instance v0, Lxtw;

    .line 329
    .line 330
    const-string v2, "KEYBOARD_FROM_REMOTE_SPELL_CHECKER_CHIP"

    .line 331
    .line 332
    const/16 v3, 0x19

    .line 333
    .line 334
    invoke-direct {v0, v2, v3, v3}, Lxtw;-><init>(Ljava/lang/String;II)V

    .line 335
    .line 336
    .line 337
    sput-object v0, Lxtw;->z:Lxtw;

    .line 338
    .line 339
    const/16 v2, 0x19

    .line 340
    .line 341
    aput-object v0, v1, v2

    .line 342
    .line 343
    sput-object v1, Lxtw;->B:[Lxtw;

    .line 344
    .line 345
    return-void
.end method

.method private constructor <init>(Ljava/lang/String;II)V
    .locals 0

    .line 1
    invoke-direct {p0, p1, p2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 2
    .line 3
    .line 4
    iput p3, p0, Lxtw;->A:I

    .line 5
    .line 6
    return-void
.end method

.method public static b(I)Lxtw;
    .locals 0

    .line 1
    packed-switch p0, :pswitch_data_0

    .line 2
    .line 3
    .line 4
    const/4 p0, 0x0

    .line 5
    goto :goto_0

    .line 6
    :pswitch_0
    sget-object p0, Lxtw;->z:Lxtw;

    .line 7
    .line 8
    goto :goto_0

    .line 9
    :pswitch_1
    sget-object p0, Lxtw;->y:Lxtw;

    .line 10
    .line 11
    goto :goto_0

    .line 12
    :pswitch_2
    sget-object p0, Lxtw;->x:Lxtw;

    .line 13
    .line 14
    goto :goto_0

    .line 15
    :pswitch_3
    sget-object p0, Lxtw;->w:Lxtw;

    .line 16
    .line 17
    goto :goto_0

    .line 18
    :pswitch_4
    sget-object p0, Lxtw;->v:Lxtw;

    .line 19
    .line 20
    goto :goto_0

    .line 21
    :pswitch_5
    sget-object p0, Lxtw;->u:Lxtw;

    .line 22
    .line 23
    goto :goto_0

    .line 24
    :pswitch_6
    sget-object p0, Lxtw;->t:Lxtw;

    .line 25
    .line 26
    goto :goto_0

    .line 27
    :pswitch_7
    sget-object p0, Lxtw;->s:Lxtw;

    .line 28
    .line 29
    goto :goto_0

    .line 30
    :pswitch_8
    sget-object p0, Lxtw;->r:Lxtw;

    .line 31
    .line 32
    goto :goto_0

    .line 33
    :pswitch_9
    sget-object p0, Lxtw;->l:Lxtw;

    .line 34
    .line 35
    goto :goto_0

    .line 36
    :pswitch_a
    sget-object p0, Lxtw;->e:Lxtw;

    .line 37
    .line 38
    goto :goto_0

    .line 39
    :pswitch_b
    sget-object p0, Lxtw;->k:Lxtw;

    .line 40
    .line 41
    goto :goto_0

    .line 42
    :pswitch_c
    sget-object p0, Lxtw;->i:Lxtw;

    .line 43
    .line 44
    goto :goto_0

    .line 45
    :pswitch_d
    sget-object p0, Lxtw;->g:Lxtw;

    .line 46
    .line 47
    goto :goto_0

    .line 48
    :pswitch_e
    sget-object p0, Lxtw;->f:Lxtw;

    .line 49
    .line 50
    goto :goto_0

    .line 51
    :pswitch_f
    sget-object p0, Lxtw;->d:Lxtw;

    .line 52
    .line 53
    goto :goto_0

    .line 54
    :pswitch_10
    sget-object p0, Lxtw;->c:Lxtw;

    .line 55
    .line 56
    goto :goto_0

    .line 57
    :pswitch_11
    sget-object p0, Lxtw;->q:Lxtw;

    .line 58
    .line 59
    goto :goto_0

    .line 60
    :pswitch_12
    sget-object p0, Lxtw;->p:Lxtw;

    .line 61
    .line 62
    goto :goto_0

    .line 63
    :pswitch_13
    sget-object p0, Lxtw;->o:Lxtw;

    .line 64
    .line 65
    goto :goto_0

    .line 66
    :pswitch_14
    sget-object p0, Lxtw;->n:Lxtw;

    .line 67
    .line 68
    goto :goto_0

    .line 69
    :pswitch_15
    sget-object p0, Lxtw;->m:Lxtw;

    .line 70
    .line 71
    goto :goto_0

    .line 72
    :pswitch_16
    sget-object p0, Lxtw;->j:Lxtw;

    .line 73
    .line 74
    goto :goto_0

    .line 75
    :pswitch_17
    sget-object p0, Lxtw;->h:Lxtw;

    .line 76
    .line 77
    goto :goto_0

    .line 78
    :pswitch_18
    sget-object p0, Lxtw;->b:Lxtw;

    .line 79
    .line 80
    goto :goto_0

    .line 81
    :pswitch_19
    sget-object p0, Lxtw;->a:Lxtw;

    .line 82
    .line 83
    :goto_0
    return-object p0

    .line 84
    nop

    .line 85
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_19
        :pswitch_18
        :pswitch_17
        :pswitch_16
        :pswitch_15
        :pswitch_14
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

.method public static values()[Lxtw;
    .locals 1

    .line 1
    sget-object v0, Lxtw;->B:[Lxtw;

    .line 2
    .line 3
    invoke-virtual {v0}, [Lxtw;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Lxtw;

    .line 8
    .line 9
    return-object v0
.end method


# virtual methods
.method public final a()I
    .locals 0

    .line 1
    iget p0, p0, Lxtw;->A:I

    .line 2
    .line 3
    return p0
.end method

.method public final toString()Ljava/lang/String;
    .locals 0

    .line 1
    iget p0, p0, Lxtw;->A:I

    .line 2
    .line 3
    invoke-static {p0}, Ljava/lang/Integer;->toString(I)Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method
