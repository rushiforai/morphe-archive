.class public final Lwdv;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public a:I

.field b:[[I

.field public c:Lcdy;

.field public d:[Lcdy;


# direct methods
.method public constructor <init>()V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const/16 v0, 0xa

    .line 5
    .line 6
    new-array v1, v0, [[I

    .line 7
    .line 8
    iput-object v1, p0, Lwdv;->b:[[I

    .line 9
    .line 10
    new-array v0, v0, [Lcdy;

    .line 11
    .line 12
    iput-object v0, p0, Lwdv;->d:[Lcdy;

    .line 13
    .line 14
    return-void
.end method

.method public static b(Landroid/content/Context;Landroid/content/res/TypedArray;)Lwdv;
    .locals 17

    .line 1
    const/4 v0, 0x2

    .line 2
    const/4 v1, 0x0

    .line 3
    move-object/from16 v2, p1

    .line 4
    .line 5
    invoke-virtual {v2, v0, v1}, Landroid/content/res/TypedArray;->getResourceId(II)I

    .line 6
    .line 7
    .line 8
    move-result v2

    .line 9
    const/4 v3, 0x0

    .line 10
    if-eqz v2, :cond_10

    .line 11
    .line 12
    invoke-virtual/range {p0 .. p0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 13
    .line 14
    .line 15
    move-result-object v4

    .line 16
    invoke-virtual {v4, v2}, Landroid/content/res/Resources;->getResourceTypeName(I)Ljava/lang/String;

    .line 17
    .line 18
    .line 19
    move-result-object v4

    .line 20
    const-string v5, "xml"

    .line 21
    .line 22
    invoke-virtual {v4, v5}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 23
    .line 24
    .line 25
    move-result v4

    .line 26
    if-eqz v4, :cond_10

    .line 27
    .line 28
    :try_start_0
    invoke-virtual/range {p0 .. p0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 29
    .line 30
    .line 31
    move-result-object v4

    .line 32
    invoke-virtual {v4, v2}, Landroid/content/res/Resources;->getXml(I)Landroid/content/res/XmlResourceParser;

    .line 33
    .line 34
    .line 35
    move-result-object v2
    :try_end_0
    .catch Lorg/xmlpull/v1/XmlPullParserException; {:try_start_0 .. :try_end_0} :catch_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0
    .catch Landroid/content/res/Resources$NotFoundException; {:try_start_0 .. :try_end_0} :catch_0

    .line 36
    :try_start_1
    new-instance v4, Lwdv;

    .line 37
    .line 38
    invoke-direct {v4}, Lwdv;-><init>()V

    .line 39
    .line 40
    .line 41
    invoke-static {v2}, Landroid/util/Xml;->asAttributeSet(Lorg/xmlpull/v1/XmlPullParser;)Landroid/util/AttributeSet;

    .line 42
    .line 43
    .line 44
    move-result-object v5

    .line 45
    :goto_0
    invoke-interface {v2}, Landroid/content/res/XmlResourceParser;->next()I

    .line 46
    .line 47
    .line 48
    move-result v6

    .line 49
    const/4 v7, 0x1

    .line 50
    if-eq v6, v0, :cond_1

    .line 51
    .line 52
    if-eq v6, v7, :cond_0

    .line 53
    .line 54
    goto :goto_0

    .line 55
    :cond_0
    new-instance v0, Lorg/xmlpull/v1/XmlPullParserException;

    .line 56
    .line 57
    const-string v1, "No start tag found"

    .line 58
    .line 59
    invoke-direct {v0, v1}, Lorg/xmlpull/v1/XmlPullParserException;-><init>(Ljava/lang/String;)V

    .line 60
    .line 61
    .line 62
    throw v0

    .line 63
    :cond_1
    invoke-interface {v2}, Landroid/content/res/XmlResourceParser;->getName()Ljava/lang/String;

    .line 64
    .line 65
    .line 66
    move-result-object v6

    .line 67
    const-string v8, "selector"

    .line 68
    .line 69
    invoke-virtual {v6, v8}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 70
    .line 71
    .line 72
    move-result v6

    .line 73
    if-eqz v6, :cond_d

    .line 74
    .line 75
    invoke-virtual/range {p0 .. p0}, Landroid/content/Context;->getTheme()Landroid/content/res/Resources$Theme;

    .line 76
    .line 77
    .line 78
    move-result-object v6

    .line 79
    invoke-interface {v2}, Lorg/xmlpull/v1/XmlPullParser;->getDepth()I

    .line 80
    .line 81
    .line 82
    move-result v8

    .line 83
    add-int/2addr v8, v7

    .line 84
    :goto_1
    invoke-interface {v2}, Lorg/xmlpull/v1/XmlPullParser;->next()I

    .line 85
    .line 86
    .line 87
    move-result v9

    .line 88
    if-eq v9, v7, :cond_d

    .line 89
    .line 90
    invoke-interface {v2}, Lorg/xmlpull/v1/XmlPullParser;->getDepth()I

    .line 91
    .line 92
    .line 93
    move-result v10

    .line 94
    if-ge v10, v8, :cond_2

    .line 95
    .line 96
    const/4 v11, 0x3

    .line 97
    if-eq v9, v11, :cond_d

    .line 98
    .line 99
    :cond_2
    if-ne v9, v0, :cond_c

    .line 100
    .line 101
    if-gt v10, v8, :cond_c

    .line 102
    .line 103
    invoke-interface {v2}, Lorg/xmlpull/v1/XmlPullParser;->getName()Ljava/lang/String;

    .line 104
    .line 105
    .line 106
    move-result-object v9

    .line 107
    const-string v10, "item"

    .line 108
    .line 109
    invoke-virtual {v9, v10}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 110
    .line 111
    .line 112
    move-result v9

    .line 113
    if-eqz v9, :cond_c

    .line 114
    .line 115
    invoke-virtual/range {p0 .. p0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 116
    .line 117
    .line 118
    move-result-object v9

    .line 119
    if-nez v6, :cond_3

    .line 120
    .line 121
    sget-object v10, Lwda;->c:[I

    .line 122
    .line 123
    invoke-virtual {v9, v5, v10}, Landroid/content/res/Resources;->obtainAttributes(Landroid/util/AttributeSet;[I)Landroid/content/res/TypedArray;

    .line 124
    .line 125
    .line 126
    move-result-object v9

    .line 127
    goto :goto_2

    .line 128
    :cond_3
    sget-object v9, Lwda;->c:[I

    .line 129
    .line 130
    invoke-virtual {v6, v5, v9, v1, v1}, Landroid/content/res/Resources$Theme;->obtainStyledAttributes(Landroid/util/AttributeSet;[III)Landroid/content/res/TypedArray;

    .line 131
    .line 132
    .line 133
    move-result-object v9

    .line 134
    :goto_2
    invoke-virtual {v9, v1}, Landroid/content/res/TypedArray;->peekValue(I)Landroid/util/TypedValue;

    .line 135
    .line 136
    .line 137
    move-result-object v10

    .line 138
    if-eqz v10, :cond_5

    .line 139
    .line 140
    iget v11, v10, Landroid/util/TypedValue;->type:I

    .line 141
    .line 142
    const/4 v12, 0x5

    .line 143
    if-ne v11, v12, :cond_4

    .line 144
    .line 145
    new-instance v11, Lwdu;

    .line 146
    .line 147
    iget v10, v10, Landroid/util/TypedValue;->data:I

    .line 148
    .line 149
    invoke-virtual {v9}, Landroid/content/res/TypedArray;->getResources()Landroid/content/res/Resources;

    .line 150
    .line 151
    .line 152
    move-result-object v12

    .line 153
    invoke-virtual {v12}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    .line 154
    .line 155
    .line 156
    move-result-object v12

    .line 157
    invoke-static {v10, v12}, Landroid/util/TypedValue;->complexToDimensionPixelSize(ILandroid/util/DisplayMetrics;)I

    .line 158
    .line 159
    .line 160
    move-result v10

    .line 161
    int-to-float v10, v10

    .line 162
    invoke-direct {v11, v0, v10}, Lwdu;-><init>(IF)V

    .line 163
    .line 164
    .line 165
    goto :goto_3

    .line 166
    :cond_4
    iget v11, v10, Landroid/util/TypedValue;->type:I

    .line 167
    .line 168
    const/4 v12, 0x6

    .line 169
    if-ne v11, v12, :cond_5

    .line 170
    .line 171
    new-instance v11, Lwdu;

    .line 172
    .line 173
    const/high16 v12, 0x3f800000    # 1.0f

    .line 174
    .line 175
    invoke-virtual {v10, v12, v12}, Landroid/util/TypedValue;->getFraction(FF)F

    .line 176
    .line 177
    .line 178
    move-result v10

    .line 179
    invoke-direct {v11, v7, v10}, Lwdu;-><init>(IF)V

    .line 180
    .line 181
    .line 182
    goto :goto_3

    .line 183
    :cond_5
    move-object v11, v3

    .line 184
    :goto_3
    invoke-virtual {v9}, Landroid/content/res/TypedArray;->recycle()V

    .line 185
    .line 186
    .line 187
    invoke-interface {v5}, Landroid/util/AttributeSet;->getAttributeCount()I

    .line 188
    .line 189
    .line 190
    move-result v9

    .line 191
    new-array v10, v9, [I

    .line 192
    .line 193
    move v12, v1

    .line 194
    move v13, v12

    .line 195
    :goto_4
    if-ge v12, v9, :cond_8

    .line 196
    .line 197
    invoke-interface {v5, v12}, Landroid/util/AttributeSet;->getAttributeNameResource(I)I

    .line 198
    .line 199
    .line 200
    move-result v14

    .line 201
    const v15, 0x7f040abf

    .line 202
    .line 203
    .line 204
    if-eq v14, v15, :cond_7

    .line 205
    .line 206
    add-int/lit8 v15, v13, 0x1

    .line 207
    .line 208
    invoke-interface {v5, v12, v1}, Landroid/util/AttributeSet;->getAttributeBooleanValue(IZ)Z

    .line 209
    .line 210
    .line 211
    move-result v16

    .line 212
    if-nez v16, :cond_6

    .line 213
    .line 214
    neg-int v14, v14

    .line 215
    :cond_6
    aput v14, v10, v13

    .line 216
    .line 217
    move v13, v15

    .line 218
    :cond_7
    add-int/lit8 v12, v12, 0x1

    .line 219
    .line 220
    goto :goto_4

    .line 221
    :cond_8
    invoke-static {v10, v13}, Landroid/util/StateSet;->trimStateSet([II)[I

    .line 222
    .line 223
    .line 224
    move-result-object v9

    .line 225
    new-instance v10, Lcdy;

    .line 226
    .line 227
    invoke-direct {v10, v11}, Lcdy;-><init>(Ljava/lang/Object;)V

    .line 228
    .line 229
    .line 230
    iget v11, v4, Lwdv;->a:I

    .line 231
    .line 232
    if-eqz v11, :cond_9

    .line 233
    .line 234
    array-length v12, v9

    .line 235
    if-nez v12, :cond_a

    .line 236
    .line 237
    :cond_9
    iput-object v10, v4, Lwdv;->c:Lcdy;

    .line 238
    .line 239
    :cond_a
    iget-object v12, v4, Lwdv;->b:[[I

    .line 240
    .line 241
    array-length v13, v12

    .line 242
    if-lt v11, v13, :cond_b

    .line 243
    .line 244
    add-int/lit8 v13, v11, 0xa

    .line 245
    .line 246
    new-array v14, v13, [[I

    .line 247
    .line 248
    invoke-static {v12, v1, v14, v1, v11}, Ljava/lang/System;->arraycopy(Ljava/lang/Object;ILjava/lang/Object;II)V

    .line 249
    .line 250
    .line 251
    iput-object v14, v4, Lwdv;->b:[[I

    .line 252
    .line 253
    new-array v12, v13, [Lcdy;

    .line 254
    .line 255
    iget-object v13, v4, Lwdv;->d:[Lcdy;

    .line 256
    .line 257
    invoke-static {v13, v1, v12, v1, v11}, Ljava/lang/System;->arraycopy(Ljava/lang/Object;ILjava/lang/Object;II)V

    .line 258
    .line 259
    .line 260
    iput-object v12, v4, Lwdv;->d:[Lcdy;

    .line 261
    .line 262
    :cond_b
    iget-object v11, v4, Lwdv;->b:[[I

    .line 263
    .line 264
    iget v12, v4, Lwdv;->a:I

    .line 265
    .line 266
    aput-object v9, v11, v12

    .line 267
    .line 268
    iget-object v9, v4, Lwdv;->d:[Lcdy;

    .line 269
    .line 270
    aput-object v10, v9, v12

    .line 271
    .line 272
    add-int/lit8 v12, v12, 0x1

    .line 273
    .line 274
    iput v12, v4, Lwdv;->a:I
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 275
    .line 276
    :cond_c
    goto/16 :goto_1

    .line 277
    .line 278
    :cond_d
    if-eqz v2, :cond_e

    .line 279
    .line 280
    :try_start_2
    invoke-interface {v2}, Landroid/content/res/XmlResourceParser;->close()V
    :try_end_2
    .catch Lorg/xmlpull/v1/XmlPullParserException; {:try_start_2 .. :try_end_2} :catch_0
    .catch Ljava/io/IOException; {:try_start_2 .. :try_end_2} :catch_0
    .catch Landroid/content/res/Resources$NotFoundException; {:try_start_2 .. :try_end_2} :catch_0

    .line 281
    .line 282
    .line 283
    :cond_e
    move-object v3, v4

    .line 284
    goto :goto_6

    .line 285
    :catchall_0
    move-exception v0

    .line 286
    move-object v1, v0

    .line 287
    if-eqz v2, :cond_f

    .line 288
    .line 289
    :try_start_3
    invoke-interface {v2}, Landroid/content/res/XmlResourceParser;->close()V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 290
    .line 291
    .line 292
    goto :goto_5

    .line 293
    :catchall_1
    move-exception v0

    .line 294
    :try_start_4
    invoke-virtual {v1, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 295
    .line 296
    .line 297
    :cond_f
    :goto_5
    throw v1
    :try_end_4
    .catch Lorg/xmlpull/v1/XmlPullParserException; {:try_start_4 .. :try_end_4} :catch_0
    .catch Ljava/io/IOException; {:try_start_4 .. :try_end_4} :catch_0
    .catch Landroid/content/res/Resources$NotFoundException; {:try_start_4 .. :try_end_4} :catch_0

    .line 298
    :catch_0
    :cond_10
    :goto_6
    return-object v3
.end method


# virtual methods
.method public final a([I)I
    .locals 3

    .line 1
    iget-object v0, p0, Lwdv;->b:[[I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    :goto_0
    iget v2, p0, Lwdv;->a:I

    .line 5
    .line 6
    if-ge v1, v2, :cond_0

    .line 7
    .line 8
    aget-object v2, v0, v1

    .line 9
    .line 10
    invoke-static {v2, p1}, Landroid/util/StateSet;->stateSetMatches([I[I)Z

    .line 11
    .line 12
    .line 13
    move-result v2

    .line 14
    if-nez v2, :cond_1

    .line 15
    .line 16
    add-int/lit8 v1, v1, 0x1

    .line 17
    .line 18
    goto :goto_0

    .line 19
    :cond_0
    const/4 v1, -0x1

    .line 20
    :cond_1
    return v1
.end method
