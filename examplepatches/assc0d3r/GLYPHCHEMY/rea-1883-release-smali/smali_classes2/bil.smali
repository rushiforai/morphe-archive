.class public final Lbil;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Lbig;

.field b:Lbik;

.field public final c:Ljava/util/ArrayList;

.field public final d:Ljava/util/ArrayList;

.field public final e:Landroid/util/SparseArray;

.field public final f:Landroid/util/SparseIntArray;

.field public g:I

.field public h:I

.field public i:Landroid/view/MotionEvent;

.field public j:Z

.field public k:Z

.field public l:Z

.field final m:Lbip;

.field n:F

.field o:F

.field public p:Lbie;

.field q:Laejl;

.field private r:Lbik;

.field private final s:Ljava/util/HashMap;


# direct methods
.method public constructor <init>(Landroid/content/Context;Lbig;I)V
    .locals 3

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    iput-object v0, p0, Lbil;->q:Laejl;

    .line 6
    .line 7
    iput-object v0, p0, Lbil;->b:Lbik;

    .line 8
    .line 9
    new-instance v1, Ljava/util/ArrayList;

    .line 10
    .line 11
    invoke-direct {v1}, Ljava/util/ArrayList;-><init>()V

    .line 12
    .line 13
    .line 14
    iput-object v1, p0, Lbil;->c:Ljava/util/ArrayList;

    .line 15
    .line 16
    iput-object v0, p0, Lbil;->r:Lbik;

    .line 17
    .line 18
    new-instance v0, Ljava/util/ArrayList;

    .line 19
    .line 20
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 21
    .line 22
    .line 23
    iput-object v0, p0, Lbil;->d:Ljava/util/ArrayList;

    .line 24
    .line 25
    new-instance v0, Landroid/util/SparseArray;

    .line 26
    .line 27
    invoke-direct {v0}, Landroid/util/SparseArray;-><init>()V

    .line 28
    .line 29
    .line 30
    iput-object v0, p0, Lbil;->e:Landroid/util/SparseArray;

    .line 31
    .line 32
    new-instance v1, Ljava/util/HashMap;

    .line 33
    .line 34
    invoke-direct {v1}, Ljava/util/HashMap;-><init>()V

    .line 35
    .line 36
    .line 37
    iput-object v1, p0, Lbil;->s:Ljava/util/HashMap;

    .line 38
    .line 39
    new-instance v2, Landroid/util/SparseIntArray;

    .line 40
    .line 41
    invoke-direct {v2}, Landroid/util/SparseIntArray;-><init>()V

    .line 42
    .line 43
    .line 44
    iput-object v2, p0, Lbil;->f:Landroid/util/SparseIntArray;

    .line 45
    .line 46
    const/16 v2, 0x190

    .line 47
    .line 48
    iput v2, p0, Lbil;->g:I

    .line 49
    .line 50
    const/4 v2, 0x0

    .line 51
    iput v2, p0, Lbil;->h:I

    .line 52
    .line 53
    iput-boolean v2, p0, Lbil;->j:Z

    .line 54
    .line 55
    iput-boolean v2, p0, Lbil;->k:Z

    .line 56
    .line 57
    iput-object p2, p0, Lbil;->a:Lbig;

    .line 58
    .line 59
    new-instance v2, Lbip;

    .line 60
    .line 61
    invoke-direct {v2, p2}, Lbip;-><init>(Lbig;)V

    .line 62
    .line 63
    .line 64
    iput-object v2, p0, Lbil;->m:Lbip;

    .line 65
    .line 66
    invoke-direct {p0, p1, p3}, Lbil;->o(Landroid/content/Context;I)V

    .line 67
    .line 68
    .line 69
    new-instance p0, Lbjd;

    .line 70
    .line 71
    invoke-direct {p0}, Lbjd;-><init>()V

    .line 72
    .line 73
    .line 74
    const p1, 0x7f0b0660

    .line 75
    .line 76
    .line 77
    invoke-virtual {v0, p1, p0}, Landroid/util/SparseArray;->put(ILjava/lang/Object;)V

    .line 78
    .line 79
    .line 80
    const-string p0, "motion_base"

    .line 81
    .line 82
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 83
    .line 84
    .line 85
    move-result-object p1

    .line 86
    invoke-virtual {v1, p0, p1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 87
    .line 88
    .line 89
    return-void
.end method

.method private final n(Landroid/content/Context;Lorg/xmlpull/v1/XmlPullParser;)I
    .locals 11

    .line 1
    new-instance v0, Lbjd;

    .line 2
    .line 3
    invoke-direct {v0}, Lbjd;-><init>()V

    .line 4
    .line 5
    .line 6
    const/4 v1, 0x0

    .line 7
    iput-boolean v1, v0, Lbjd;->f:Z

    .line 8
    .line 9
    invoke-interface {p2}, Lorg/xmlpull/v1/XmlPullParser;->getAttributeCount()I

    .line 10
    .line 11
    .line 12
    move-result v2

    .line 13
    const/4 v3, -0x1

    .line 14
    move v4, v1

    .line 15
    move v5, v3

    .line 16
    move v6, v5

    .line 17
    :goto_0
    if-ge v4, v2, :cond_6

    .line 18
    .line 19
    invoke-interface {p2, v4}, Lorg/xmlpull/v1/XmlPullParser;->getAttributeName(I)Ljava/lang/String;

    .line 20
    .line 21
    .line 22
    move-result-object v7

    .line 23
    invoke-interface {p2, v4}, Lorg/xmlpull/v1/XmlPullParser;->getAttributeValue(I)Ljava/lang/String;

    .line 24
    .line 25
    .line 26
    move-result-object v8

    .line 27
    invoke-virtual {v7}, Ljava/lang/String;->hashCode()I

    .line 28
    .line 29
    .line 30
    move-result v9

    .line 31
    const v10, -0x59328327

    .line 32
    .line 33
    .line 34
    if-eq v9, v10, :cond_4

    .line 35
    .line 36
    const v10, -0x44bbba68

    .line 37
    .line 38
    .line 39
    if-eq v9, v10, :cond_3

    .line 40
    .line 41
    const/16 v10, 0xd1b

    .line 42
    .line 43
    if-eq v9, v10, :cond_0

    .line 44
    .line 45
    const v10, 0x3a049ff0

    .line 46
    .line 47
    .line 48
    if-ne v9, v10, :cond_5

    .line 49
    .line 50
    const-string v9, "stateLabels"

    .line 51
    .line 52
    invoke-virtual {v7, v9}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 53
    .line 54
    .line 55
    move-result v7

    .line 56
    if-eqz v7, :cond_5

    .line 57
    .line 58
    const-string v7, ","

    .line 59
    .line 60
    invoke-virtual {v8, v7}, Ljava/lang/String;->split(Ljava/lang/String;)[Ljava/lang/String;

    .line 61
    .line 62
    .line 63
    move-result-object v7

    .line 64
    iput-object v7, v0, Lbjd;->d:[Ljava/lang/String;

    .line 65
    .line 66
    move v7, v1

    .line 67
    :goto_1
    iget-object v8, v0, Lbjd;->d:[Ljava/lang/String;

    .line 68
    .line 69
    array-length v9, v8

    .line 70
    if-ge v7, v9, :cond_5

    .line 71
    .line 72
    aget-object v9, v8, v7

    .line 73
    .line 74
    invoke-virtual {v9}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 75
    .line 76
    .line 77
    move-result-object v9

    .line 78
    aput-object v9, v8, v7

    .line 79
    .line 80
    add-int/lit8 v7, v7, 0x1

    .line 81
    .line 82
    goto :goto_1

    .line 83
    :cond_0
    const-string v9, "id"

    .line 84
    .line 85
    invoke-virtual {v7, v9}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 86
    .line 87
    .line 88
    move-result v7

    .line 89
    if-eqz v7, :cond_5

    .line 90
    .line 91
    invoke-static {p1, v8}, Lbil;->p(Landroid/content/Context;Ljava/lang/String;)I

    .line 92
    .line 93
    .line 94
    move-result v5

    .line 95
    iget-object v7, p0, Lbil;->s:Ljava/util/HashMap;

    .line 96
    .line 97
    if-nez v8, :cond_1

    .line 98
    .line 99
    const-string v8, ""

    .line 100
    .line 101
    goto :goto_2

    .line 102
    :cond_1
    const/16 v9, 0x2f

    .line 103
    .line 104
    invoke-virtual {v8, v9}, Ljava/lang/String;->indexOf(I)I

    .line 105
    .line 106
    .line 107
    move-result v9

    .line 108
    if-ltz v9, :cond_2

    .line 109
    .line 110
    add-int/lit8 v9, v9, 0x1

    .line 111
    .line 112
    invoke-virtual {v8, v9}, Ljava/lang/String;->substring(I)Ljava/lang/String;

    .line 113
    .line 114
    .line 115
    move-result-object v8

    .line 116
    :cond_2
    :goto_2
    invoke-static {v5}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 117
    .line 118
    .line 119
    move-result-object v9

    .line 120
    invoke-virtual {v7, v8, v9}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 121
    .line 122
    .line 123
    invoke-static {p1, v5}, Lbhi;->c(Landroid/content/Context;I)Ljava/lang/String;

    .line 124
    .line 125
    .line 126
    move-result-object v7

    .line 127
    iput-object v7, v0, Lbjd;->b:Ljava/lang/String;

    .line 128
    .line 129
    goto :goto_4

    .line 130
    :cond_3
    const-string v9, "constraintRotate"

    .line 131
    .line 132
    invoke-virtual {v7, v9}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 133
    .line 134
    .line 135
    move-result v7

    .line 136
    if-eqz v7, :cond_5

    .line 137
    .line 138
    :try_start_0
    invoke-static {v8}, Ljava/lang/Integer;->parseInt(Ljava/lang/String;)I

    .line 139
    .line 140
    .line 141
    move-result v7

    .line 142
    iput v7, v0, Lbjd;->e:I
    :try_end_0
    .catch Ljava/lang/NumberFormatException; {:try_start_0 .. :try_end_0} :catch_0

    .line 143
    .line 144
    goto :goto_4

    .line 145
    :catch_0
    invoke-virtual {v8}, Ljava/lang/String;->hashCode()I

    .line 146
    .line 147
    .line 148
    move-result v7

    .line 149
    sparse-switch v7, :sswitch_data_0

    .line 150
    .line 151
    .line 152
    goto :goto_4

    .line 153
    :sswitch_0
    const-string v7, "x_right"

    .line 154
    .line 155
    invoke-virtual {v8, v7}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 156
    .line 157
    .line 158
    move-result v7

    .line 159
    if-eqz v7, :cond_5

    .line 160
    .line 161
    const/4 v7, 0x3

    .line 162
    goto :goto_3

    .line 163
    :sswitch_1
    const-string v7, "right"

    .line 164
    .line 165
    invoke-virtual {v8, v7}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 166
    .line 167
    .line 168
    move-result v7

    .line 169
    if-eqz v7, :cond_5

    .line 170
    .line 171
    const/4 v7, 0x1

    .line 172
    goto :goto_3

    .line 173
    :sswitch_2
    const-string v7, "none"

    .line 174
    .line 175
    invoke-virtual {v8, v7}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 176
    .line 177
    .line 178
    move-result v7

    .line 179
    if-eqz v7, :cond_5

    .line 180
    .line 181
    iput v1, v0, Lbjd;->e:I

    .line 182
    .line 183
    goto :goto_4

    .line 184
    :sswitch_3
    const-string v7, "left"

    .line 185
    .line 186
    invoke-virtual {v8, v7}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 187
    .line 188
    .line 189
    move-result v7

    .line 190
    if-eqz v7, :cond_5

    .line 191
    .line 192
    const/4 v7, 0x2

    .line 193
    goto :goto_3

    .line 194
    :sswitch_4
    const-string v7, "x_left"

    .line 195
    .line 196
    invoke-virtual {v8, v7}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 197
    .line 198
    .line 199
    move-result v7

    .line 200
    if-eqz v7, :cond_5

    .line 201
    .line 202
    const/4 v7, 0x4

    .line 203
    :goto_3
    iput v7, v0, Lbjd;->e:I

    .line 204
    .line 205
    goto :goto_4

    .line 206
    :cond_4
    const-string v9, "deriveConstraintsFrom"

    .line 207
    .line 208
    invoke-virtual {v7, v9}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 209
    .line 210
    .line 211
    move-result v7

    .line 212
    if-eqz v7, :cond_5

    .line 213
    .line 214
    invoke-static {p1, v8}, Lbil;->p(Landroid/content/Context;Ljava/lang/String;)I

    .line 215
    .line 216
    .line 217
    move-result v6

    .line 218
    :cond_5
    :goto_4
    add-int/lit8 v4, v4, 0x1

    .line 219
    .line 220
    goto/16 :goto_0

    .line 221
    .line 222
    :cond_6
    if-eq v5, v3, :cond_8

    .line 223
    .line 224
    invoke-virtual {v0, p1, p2}, Lbjd;->m(Landroid/content/Context;Lorg/xmlpull/v1/XmlPullParser;)V

    .line 225
    .line 226
    .line 227
    if-eq v6, v3, :cond_7

    .line 228
    .line 229
    iget-object p1, p0, Lbil;->f:Landroid/util/SparseIntArray;

    .line 230
    .line 231
    invoke-virtual {p1, v5, v6}, Landroid/util/SparseIntArray;->put(II)V

    .line 232
    .line 233
    .line 234
    :cond_7
    iget-object p0, p0, Lbil;->e:Landroid/util/SparseArray;

    .line 235
    .line 236
    invoke-virtual {p0, v5, v0}, Landroid/util/SparseArray;->put(ILjava/lang/Object;)V

    .line 237
    .line 238
    .line 239
    :cond_8
    return v5

    .line 240
    nop

    .line 241
    :sswitch_data_0
    .sparse-switch
        -0x2dcd1c92 -> :sswitch_4
        0x32a007 -> :sswitch_3
        0x33af38 -> :sswitch_2
        0x677c21c -> :sswitch_1
        0x747feb95 -> :sswitch_0
    .end sparse-switch
.end method

.method private final o(Landroid/content/Context;I)V
    .locals 12

    .line 1
    const-string v0, "Error parsing resource: "

    .line 2
    .line 3
    const-string v1, "MotionScene"

    .line 4
    .line 5
    invoke-virtual {p1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 6
    .line 7
    .line 8
    move-result-object v2

    .line 9
    invoke-virtual {v2, p2}, Landroid/content/res/Resources;->getXml(I)Landroid/content/res/XmlResourceParser;

    .line 10
    .line 11
    .line 12
    move-result-object v2

    .line 13
    :try_start_0
    invoke-interface {v2}, Lorg/xmlpull/v1/XmlPullParser;->getEventType()I

    .line 14
    .line 15
    .line 16
    move-result v3

    .line 17
    const/4 v4, 0x0

    .line 18
    move-object v5, v4

    .line 19
    :goto_0
    const/4 v6, 0x1

    .line 20
    if-eq v3, v6, :cond_b

    .line 21
    .line 22
    const/4 v7, 0x2

    .line 23
    if-ne v3, v7, :cond_a

    .line 24
    .line 25
    invoke-interface {v2}, Lorg/xmlpull/v1/XmlPullParser;->getName()Ljava/lang/String;

    .line 26
    .line 27
    .line 28
    move-result-object v3

    .line 29
    invoke-virtual {v3}, Ljava/lang/String;->hashCode()I

    .line 30
    .line 31
    .line 32
    move-result v7
    :try_end_0
    .catch Lorg/xmlpull/v1/XmlPullParserException; {:try_start_0 .. :try_end_0} :catch_1
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0

    .line 33
    const/4 v8, -0x1

    .line 34
    const/4 v9, 0x0

    .line 35
    sparse-switch v7, :sswitch_data_0

    .line 36
    .line 37
    .line 38
    goto/16 :goto_6

    .line 39
    .line 40
    :sswitch_0
    const-string v6, "include"

    .line 41
    .line 42
    invoke-virtual {v3, v6}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 43
    .line 44
    .line 45
    move-result v3

    .line 46
    if-eqz v3, :cond_a

    .line 47
    .line 48
    goto/16 :goto_4

    .line 49
    .line 50
    :sswitch_1
    const-string v6, "StateSet"

    .line 51
    .line 52
    invoke-virtual {v3, v6}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 53
    .line 54
    .line 55
    move-result v3

    .line 56
    if-eqz v3, :cond_a

    .line 57
    .line 58
    :try_start_1
    new-instance v3, Laejl;

    .line 59
    .line 60
    invoke-direct {v3, p1, v2}, Laejl;-><init>(Landroid/content/Context;Lorg/xmlpull/v1/XmlPullParser;)V

    .line 61
    .line 62
    .line 63
    iput-object v3, p0, Lbil;->q:Laejl;
    :try_end_1
    .catch Lorg/xmlpull/v1/XmlPullParserException; {:try_start_1 .. :try_end_1} :catch_1
    .catch Ljava/io/IOException; {:try_start_1 .. :try_end_1} :catch_0

    .line 64
    .line 65
    goto/16 :goto_6

    .line 66
    .line 67
    :sswitch_2
    invoke-virtual {v3, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 68
    .line 69
    .line 70
    move-result v3

    .line 71
    if-eqz v3, :cond_a

    .line 72
    .line 73
    :try_start_2
    invoke-static {v2}, Landroid/util/Xml;->asAttributeSet(Lorg/xmlpull/v1/XmlPullParser;)Landroid/util/AttributeSet;

    .line 74
    .line 75
    .line 76
    move-result-object v3

    .line 77
    sget-object v7, Lbjh;->m:[I

    .line 78
    .line 79
    invoke-virtual {p1, v3, v7}, Landroid/content/Context;->obtainStyledAttributes(Landroid/util/AttributeSet;[I)Landroid/content/res/TypedArray;

    .line 80
    .line 81
    .line 82
    move-result-object v3

    .line 83
    invoke-virtual {v3}, Landroid/content/res/TypedArray;->getIndexCount()I

    .line 84
    .line 85
    .line 86
    move-result v7

    .line 87
    move v8, v9

    .line 88
    :goto_1
    if-ge v8, v7, :cond_2

    .line 89
    .line 90
    invoke-virtual {v3, v8}, Landroid/content/res/TypedArray;->getIndex(I)I

    .line 91
    .line 92
    .line 93
    move-result v10

    .line 94
    if-nez v10, :cond_0

    .line 95
    .line 96
    iget v10, p0, Lbil;->g:I

    .line 97
    .line 98
    invoke-virtual {v3, v9, v10}, Landroid/content/res/TypedArray;->getInt(II)I

    .line 99
    .line 100
    .line 101
    move-result v10

    .line 102
    iput v10, p0, Lbil;->g:I

    .line 103
    .line 104
    const/16 v11, 0x8

    .line 105
    .line 106
    if-ge v10, v11, :cond_1

    .line 107
    .line 108
    iput v11, p0, Lbil;->g:I

    .line 109
    .line 110
    goto :goto_2

    .line 111
    :cond_0
    if-ne v10, v6, :cond_1

    .line 112
    .line 113
    invoke-virtual {v3, v6, v9}, Landroid/content/res/TypedArray;->getInteger(II)I

    .line 114
    .line 115
    .line 116
    move-result v10

    .line 117
    iput v10, p0, Lbil;->h:I

    .line 118
    .line 119
    :cond_1
    :goto_2
    add-int/lit8 v8, v8, 0x1

    .line 120
    .line 121
    goto :goto_1

    .line 122
    :cond_2
    invoke-virtual {v3}, Landroid/content/res/TypedArray;->recycle()V
    :try_end_2
    .catch Lorg/xmlpull/v1/XmlPullParserException; {:try_start_2 .. :try_end_2} :catch_1
    .catch Ljava/io/IOException; {:try_start_2 .. :try_end_2} :catch_0

    .line 123
    .line 124
    .line 125
    goto/16 :goto_6

    .line 126
    .line 127
    :sswitch_3
    const-string v6, "OnSwipe"

    .line 128
    .line 129
    invoke-virtual {v3, v6}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 130
    .line 131
    .line 132
    move-result v3

    .line 133
    if-eqz v3, :cond_a

    .line 134
    .line 135
    if-nez v5, :cond_3

    .line 136
    .line 137
    :try_start_3
    invoke-virtual {p1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 138
    .line 139
    .line 140
    move-result-object v3

    .line 141
    invoke-virtual {v3, p2}, Landroid/content/res/Resources;->getResourceEntryName(I)Ljava/lang/String;

    .line 142
    .line 143
    .line 144
    invoke-interface {v2}, Lorg/xmlpull/v1/XmlPullParser;->getLineNumber()I

    .line 145
    .line 146
    .line 147
    goto/16 :goto_6

    .line 148
    .line 149
    :cond_3
    new-instance v3, Lbim;

    .line 150
    .line 151
    iget-object v6, p0, Lbil;->a:Lbig;

    .line 152
    .line 153
    invoke-direct {v3, p1, v6, v2}, Lbim;-><init>(Landroid/content/Context;Lbig;Lorg/xmlpull/v1/XmlPullParser;)V

    .line 154
    .line 155
    .line 156
    iput-object v3, v5, Lbik;->k:Lbim;
    :try_end_3
    .catch Lorg/xmlpull/v1/XmlPullParserException; {:try_start_3 .. :try_end_3} :catch_1
    .catch Ljava/io/IOException; {:try_start_3 .. :try_end_3} :catch_0

    .line 157
    .line 158
    goto/16 :goto_6

    .line 159
    .line 160
    :sswitch_4
    const-string v6, "OnClick"

    .line 161
    .line 162
    invoke-virtual {v3, v6}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 163
    .line 164
    .line 165
    move-result v3

    .line 166
    if-eqz v3, :cond_a

    .line 167
    .line 168
    if-eqz v5, :cond_9

    .line 169
    .line 170
    :try_start_4
    iget-object v3, p0, Lbil;->a:Lbig;

    .line 171
    .line 172
    invoke-virtual {v3}, Lbig;->isInEditMode()Z

    .line 173
    .line 174
    .line 175
    move-result v3

    .line 176
    if-nez v3, :cond_a

    .line 177
    .line 178
    iget-object v3, v5, Lbik;->l:Ljava/util/ArrayList;

    .line 179
    .line 180
    new-instance v6, Lbij;

    .line 181
    .line 182
    invoke-direct {v6, p1, v5, v2}, Lbij;-><init>(Landroid/content/Context;Lbik;Lorg/xmlpull/v1/XmlPullParser;)V

    .line 183
    .line 184
    .line 185
    invoke-virtual {v3, v6}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z
    :try_end_4
    .catch Lorg/xmlpull/v1/XmlPullParserException; {:try_start_4 .. :try_end_4} :catch_1
    .catch Ljava/io/IOException; {:try_start_4 .. :try_end_4} :catch_0

    .line 186
    .line 187
    .line 188
    goto/16 :goto_6

    .line 189
    .line 190
    :sswitch_5
    const-string v6, "Transition"

    .line 191
    .line 192
    invoke-virtual {v3, v6}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 193
    .line 194
    .line 195
    move-result v3

    .line 196
    if-eqz v3, :cond_a

    .line 197
    .line 198
    :try_start_5
    iget-object v3, p0, Lbil;->c:Ljava/util/ArrayList;

    .line 199
    .line 200
    new-instance v5, Lbik;

    .line 201
    .line 202
    invoke-direct {v5, p0, p1, v2}, Lbik;-><init>(Lbil;Landroid/content/Context;Lorg/xmlpull/v1/XmlPullParser;)V

    .line 203
    .line 204
    .line 205
    invoke-virtual {v3, v5}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 206
    .line 207
    .line 208
    iget-object v6, p0, Lbil;->b:Lbik;

    .line 209
    .line 210
    if-nez v6, :cond_4

    .line 211
    .line 212
    iget-boolean v6, v5, Lbik;->a:Z

    .line 213
    .line 214
    if-nez v6, :cond_4

    .line 215
    .line 216
    iput-object v5, p0, Lbil;->b:Lbik;

    .line 217
    .line 218
    iget-object v6, v5, Lbik;->k:Lbim;

    .line 219
    .line 220
    if-eqz v6, :cond_4

    .line 221
    .line 222
    iget-boolean v7, p0, Lbil;->l:Z

    .line 223
    .line 224
    invoke-virtual {v6, v7}, Lbim;->c(Z)V

    .line 225
    .line 226
    .line 227
    :cond_4
    iget-boolean v6, v5, Lbik;->a:Z

    .line 228
    .line 229
    if-eqz v6, :cond_a

    .line 230
    .line 231
    iget v6, v5, Lbik;->b:I

    .line 232
    .line 233
    if-ne v6, v8, :cond_5

    .line 234
    .line 235
    iput-object v5, p0, Lbil;->r:Lbik;

    .line 236
    .line 237
    goto :goto_3

    .line 238
    :cond_5
    iget-object v6, p0, Lbil;->d:Ljava/util/ArrayList;

    .line 239
    .line 240
    invoke-virtual {v6, v5}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 241
    .line 242
    .line 243
    :goto_3
    invoke-virtual {v3, v5}, Ljava/util/ArrayList;->remove(Ljava/lang/Object;)Z
    :try_end_5
    .catch Lorg/xmlpull/v1/XmlPullParserException; {:try_start_5 .. :try_end_5} :catch_1
    .catch Ljava/io/IOException; {:try_start_5 .. :try_end_5} :catch_0

    .line 244
    .line 245
    .line 246
    goto/16 :goto_6

    .line 247
    .line 248
    :sswitch_6
    const-string v6, "ViewTransition"

    .line 249
    .line 250
    invoke-virtual {v3, v6}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 251
    .line 252
    .line 253
    move-result v3

    .line 254
    if-eqz v3, :cond_a

    .line 255
    .line 256
    :try_start_6
    new-instance v3, Lbio;

    .line 257
    .line 258
    invoke-direct {v3, p1, v2}, Lbio;-><init>(Landroid/content/Context;Lorg/xmlpull/v1/XmlPullParser;)V

    .line 259
    .line 260
    .line 261
    iget-object v6, p0, Lbil;->m:Lbip;

    .line 262
    .line 263
    iget-object v7, v6, Lbip;->b:Ljava/util/ArrayList;

    .line 264
    .line 265
    invoke-virtual {v7, v3}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 266
    .line 267
    .line 268
    iput-object v4, v6, Lbip;->c:Ljava/util/HashSet;

    .line 269
    .line 270
    iget v6, v3, Lbio;->b:I

    .line 271
    .line 272
    const/4 v7, 0x4

    .line 273
    if-ne v6, v7, :cond_6

    .line 274
    .line 275
    invoke-static {v3}, Lbip;->c(Lbio;)V

    .line 276
    .line 277
    .line 278
    goto :goto_6

    .line 279
    :cond_6
    const/4 v7, 0x5

    .line 280
    if-ne v6, v7, :cond_a

    .line 281
    .line 282
    invoke-static {v3}, Lbip;->c(Lbio;)V
    :try_end_6
    .catch Lorg/xmlpull/v1/XmlPullParserException; {:try_start_6 .. :try_end_6} :catch_1
    .catch Ljava/io/IOException; {:try_start_6 .. :try_end_6} :catch_0

    .line 283
    .line 284
    .line 285
    goto :goto_6

    .line 286
    :sswitch_7
    const-string v6, "Include"

    .line 287
    .line 288
    invoke-virtual {v3, v6}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 289
    .line 290
    .line 291
    move-result v3

    .line 292
    if-eqz v3, :cond_a

    .line 293
    .line 294
    :goto_4
    :try_start_7
    invoke-static {v2}, Landroid/util/Xml;->asAttributeSet(Lorg/xmlpull/v1/XmlPullParser;)Landroid/util/AttributeSet;

    .line 295
    .line 296
    .line 297
    move-result-object v3

    .line 298
    sget-object v6, Lbjh;->w:[I

    .line 299
    .line 300
    invoke-virtual {p1, v3, v6}, Landroid/content/Context;->obtainStyledAttributes(Landroid/util/AttributeSet;[I)Landroid/content/res/TypedArray;

    .line 301
    .line 302
    .line 303
    move-result-object v3

    .line 304
    invoke-virtual {v3}, Landroid/content/res/TypedArray;->getIndexCount()I

    .line 305
    .line 306
    .line 307
    move-result v6

    .line 308
    move v7, v9

    .line 309
    :goto_5
    if-ge v7, v6, :cond_8

    .line 310
    .line 311
    invoke-virtual {v3, v7}, Landroid/content/res/TypedArray;->getIndex(I)I

    .line 312
    .line 313
    .line 314
    move-result v10

    .line 315
    if-nez v10, :cond_7

    .line 316
    .line 317
    invoke-virtual {v3, v9, v8}, Landroid/content/res/TypedArray;->getResourceId(II)I

    .line 318
    .line 319
    .line 320
    move-result v10

    .line 321
    invoke-virtual {p0, p1, v10}, Lbil;->g(Landroid/content/Context;I)I

    .line 322
    .line 323
    .line 324
    :cond_7
    add-int/lit8 v7, v7, 0x1

    .line 325
    .line 326
    goto :goto_5

    .line 327
    :cond_8
    invoke-virtual {v3}, Landroid/content/res/TypedArray;->recycle()V
    :try_end_7
    .catch Lorg/xmlpull/v1/XmlPullParserException; {:try_start_7 .. :try_end_7} :catch_1
    .catch Ljava/io/IOException; {:try_start_7 .. :try_end_7} :catch_0

    .line 328
    .line 329
    .line 330
    goto :goto_6

    .line 331
    :sswitch_8
    const-string v6, "KeyFrameSet"

    .line 332
    .line 333
    invoke-virtual {v3, v6}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 334
    .line 335
    .line 336
    move-result v3

    .line 337
    if-eqz v3, :cond_a

    .line 338
    .line 339
    :try_start_8
    new-instance v3, Lbhp;

    .line 340
    .line 341
    invoke-direct {v3, p1, v2}, Lbhp;-><init>(Landroid/content/Context;Lorg/xmlpull/v1/XmlPullParser;)V

    .line 342
    .line 343
    .line 344
    if-eqz v5, :cond_9

    .line 345
    .line 346
    iget-object v6, v5, Lbik;->j:Ljava/util/ArrayList;

    .line 347
    .line 348
    invoke-virtual {v6, v3}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z
    :try_end_8
    .catch Lorg/xmlpull/v1/XmlPullParserException; {:try_start_8 .. :try_end_8} :catch_1
    .catch Ljava/io/IOException; {:try_start_8 .. :try_end_8} :catch_0

    .line 349
    .line 350
    .line 351
    goto :goto_6

    .line 352
    :cond_9
    move-object v5, v4

    .line 353
    goto :goto_6

    .line 354
    :sswitch_9
    const-string v6, "ConstraintSet"

    .line 355
    .line 356
    invoke-virtual {v3, v6}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 357
    .line 358
    .line 359
    move-result v3

    .line 360
    if-eqz v3, :cond_a

    .line 361
    .line 362
    :try_start_9
    invoke-direct {p0, p1, v2}, Lbil;->n(Landroid/content/Context;Lorg/xmlpull/v1/XmlPullParser;)I

    .line 363
    .line 364
    .line 365
    :cond_a
    :goto_6
    invoke-interface {v2}, Lorg/xmlpull/v1/XmlPullParser;->next()I

    .line 366
    .line 367
    .line 368
    move-result v3
    :try_end_9
    .catch Lorg/xmlpull/v1/XmlPullParserException; {:try_start_9 .. :try_end_9} :catch_1
    .catch Ljava/io/IOException; {:try_start_9 .. :try_end_9} :catch_0

    .line 369
    goto/16 :goto_0

    .line 370
    .line 371
    :catch_0
    move-exception p0

    .line 372
    invoke-static {p2, v0}, La;->cd(ILjava/lang/String;)Ljava/lang/String;

    .line 373
    .line 374
    .line 375
    move-result-object p1

    .line 376
    invoke-static {v1, p1, p0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 377
    .line 378
    .line 379
    goto :goto_7

    .line 380
    :catch_1
    move-exception p0

    .line 381
    invoke-static {p2, v0}, La;->cd(ILjava/lang/String;)Ljava/lang/String;

    .line 382
    .line 383
    .line 384
    move-result-object p1

    .line 385
    invoke-static {v1, p1, p0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 386
    .line 387
    .line 388
    :cond_b
    :goto_7
    return-void

    .line 389
    :sswitch_data_0
    .sparse-switch
        -0x50764adb -> :sswitch_9
        -0x49df9cec -> :sswitch_8
        -0x28fe1378 -> :sswitch_7
        0x3b205fa -> :sswitch_6
        0x100d4975 -> :sswitch_5
        0x12a432c9 -> :sswitch_4
        0x138aac7b -> :sswitch_3
        0x2f487256 -> :sswitch_2
        0x526c4e31 -> :sswitch_1
        0x73c954a8 -> :sswitch_0
    .end sparse-switch
.end method

.method private static final p(Landroid/content/Context;Ljava/lang/String;)I
    .locals 5

    .line 1
    const-string v0, "/"

    .line 2
    .line 3
    invoke-virtual {p1, v0}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    const/4 v1, 0x1

    .line 8
    const/4 v2, -0x1

    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    const/16 v0, 0x2f

    .line 12
    .line 13
    invoke-virtual {p1, v0}, Ljava/lang/String;->indexOf(I)I

    .line 14
    .line 15
    .line 16
    move-result v0

    .line 17
    add-int/2addr v0, v1

    .line 18
    invoke-virtual {p1, v0}, Ljava/lang/String;->substring(I)Ljava/lang/String;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    invoke-virtual {p0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 23
    .line 24
    .line 25
    move-result-object v3

    .line 26
    invoke-virtual {p0}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    const-string v4, "id"

    .line 31
    .line 32
    invoke-virtual {v3, v0, v4, p0}, Landroid/content/res/Resources;->getIdentifier(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)I

    .line 33
    .line 34
    .line 35
    move-result p0

    .line 36
    goto :goto_0

    .line 37
    :cond_0
    move p0, v2

    .line 38
    :goto_0
    if-ne p0, v2, :cond_2

    .line 39
    .line 40
    if-eqz p1, :cond_1

    .line 41
    .line 42
    invoke-virtual {p1}, Ljava/lang/String;->length()I

    .line 43
    .line 44
    .line 45
    move-result p0

    .line 46
    if-le p0, v1, :cond_1

    .line 47
    .line 48
    invoke-virtual {p1, v1}, Ljava/lang/String;->substring(I)Ljava/lang/String;

    .line 49
    .line 50
    .line 51
    move-result-object p0

    .line 52
    invoke-static {p0}, Ljava/lang/Integer;->parseInt(Ljava/lang/String;)I

    .line 53
    .line 54
    .line 55
    move-result v2

    .line 56
    goto :goto_1

    .line 57
    :cond_1
    const-string p0, "MotionScene"

    .line 58
    .line 59
    const-string p1, "error in parsing id"

    .line 60
    .line 61
    invoke-static {p0, p1}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 62
    .line 63
    .line 64
    goto :goto_1

    .line 65
    :cond_2
    move v2, p0

    .line 66
    :goto_1
    return v2
.end method


# virtual methods
.method final a()F
    .locals 0

    .line 1
    iget-object p0, p0, Lbil;->b:Lbik;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    iget-object p0, p0, Lbik;->k:Lbim;

    .line 6
    .line 7
    if-eqz p0, :cond_0

    .line 8
    .line 9
    iget p0, p0, Lbim;->s:F

    .line 10
    .line 11
    goto :goto_0

    .line 12
    :cond_0
    const/4 p0, 0x0

    .line 13
    :goto_0
    return p0
.end method

.method final b()F
    .locals 0

    .line 1
    iget-object p0, p0, Lbil;->b:Lbik;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    iget-object p0, p0, Lbik;->k:Lbim;

    .line 6
    .line 7
    if-eqz p0, :cond_0

    .line 8
    .line 9
    iget p0, p0, Lbim;->r:F

    .line 10
    .line 11
    goto :goto_0

    .line 12
    :cond_0
    const/4 p0, 0x0

    .line 13
    :goto_0
    return p0
.end method

.method public final c()F
    .locals 0

    .line 1
    iget-object p0, p0, Lbil;->b:Lbik;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    iget p0, p0, Lbik;->h:F

    .line 6
    .line 7
    goto :goto_0

    .line 8
    :cond_0
    const/4 p0, 0x0

    .line 9
    :goto_0
    return p0
.end method

.method public final d()I
    .locals 1

    .line 1
    iget-object v0, p0, Lbil;->b:Lbik;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget p0, v0, Lbik;->g:I

    .line 6
    .line 7
    goto :goto_0

    .line 8
    :cond_0
    iget p0, p0, Lbil;->g:I

    .line 9
    .line 10
    :goto_0
    return p0
.end method

.method final e()I
    .locals 0

    .line 1
    iget-object p0, p0, Lbil;->b:Lbik;

    .line 2
    .line 3
    if-nez p0, :cond_0

    .line 4
    .line 5
    const/4 p0, -0x1

    .line 6
    goto :goto_0

    .line 7
    :cond_0
    iget p0, p0, Lbik;->b:I

    .line 8
    .line 9
    :goto_0
    return p0
.end method

.method final f()I
    .locals 0

    .line 1
    iget-object p0, p0, Lbil;->b:Lbik;

    .line 2
    .line 3
    if-nez p0, :cond_0

    .line 4
    .line 5
    const/4 p0, -0x1

    .line 6
    goto :goto_0

    .line 7
    :cond_0
    iget p0, p0, Lbik;->c:I

    .line 8
    .line 9
    :goto_0
    return p0
.end method

.method public final g(Landroid/content/Context;I)I
    .locals 6

    .line 1
    const-string v0, "MotionScene"

    .line 2
    .line 3
    const-string v1, "Error parsing resource: "

    .line 4
    .line 5
    invoke-virtual {p1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 6
    .line 7
    .line 8
    move-result-object v2

    .line 9
    invoke-virtual {v2, p2}, Landroid/content/res/Resources;->getXml(I)Landroid/content/res/XmlResourceParser;

    .line 10
    .line 11
    .line 12
    move-result-object v2

    .line 13
    :try_start_0
    invoke-interface {v2}, Lorg/xmlpull/v1/XmlPullParser;->getEventType()I

    .line 14
    .line 15
    .line 16
    move-result v3

    .line 17
    :goto_0
    const/4 v4, 0x1

    .line 18
    if-eq v3, v4, :cond_1

    .line 19
    .line 20
    invoke-interface {v2}, Lorg/xmlpull/v1/XmlPullParser;->getName()Ljava/lang/String;

    .line 21
    .line 22
    .line 23
    move-result-object v4

    .line 24
    const/4 v5, 0x2

    .line 25
    if-ne v3, v5, :cond_0

    .line 26
    .line 27
    const-string v3, "ConstraintSet"

    .line 28
    .line 29
    invoke-virtual {v3, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 30
    .line 31
    .line 32
    move-result v3

    .line 33
    if-eqz v3, :cond_0

    .line 34
    .line 35
    invoke-direct {p0, p1, v2}, Lbil;->n(Landroid/content/Context;Lorg/xmlpull/v1/XmlPullParser;)I

    .line 36
    .line 37
    .line 38
    move-result p0

    .line 39
    goto :goto_2

    .line 40
    :cond_0
    invoke-interface {v2}, Lorg/xmlpull/v1/XmlPullParser;->next()I

    .line 41
    .line 42
    .line 43
    move-result v3
    :try_end_0
    .catch Lorg/xmlpull/v1/XmlPullParserException; {:try_start_0 .. :try_end_0} :catch_1
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0

    .line 44
    goto :goto_0

    .line 45
    :catch_0
    move-exception p0

    .line 46
    invoke-static {p2, v1}, La;->cd(ILjava/lang/String;)Ljava/lang/String;

    .line 47
    .line 48
    .line 49
    move-result-object p1

    .line 50
    invoke-static {v0, p1, p0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 51
    .line 52
    .line 53
    goto :goto_1

    .line 54
    :catch_1
    move-exception p0

    .line 55
    invoke-static {p2, v1}, La;->cd(ILjava/lang/String;)Ljava/lang/String;

    .line 56
    .line 57
    .line 58
    move-result-object p1

    .line 59
    invoke-static {v0, p1, p0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 60
    .line 61
    .line 62
    :cond_1
    :goto_1
    const/4 p0, -0x1

    .line 63
    :goto_2
    return p0
.end method

.method public final h(Lbhy;)V
    .locals 3

    .line 1
    iget-object v0, p0, Lbil;->b:Lbik;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-nez v0, :cond_0

    .line 5
    .line 6
    iget-object p0, p0, Lbil;->r:Lbik;

    .line 7
    .line 8
    if-eqz p0, :cond_1

    .line 9
    .line 10
    iget-object p0, p0, Lbik;->j:Ljava/util/ArrayList;

    .line 11
    .line 12
    invoke-interface {p0}, Ljava/util/List;->size()I

    .line 13
    .line 14
    .line 15
    move-result v0

    .line 16
    :goto_0
    if-ge v1, v0, :cond_1

    .line 17
    .line 18
    invoke-interface {p0, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 19
    .line 20
    .line 21
    move-result-object v2

    .line 22
    check-cast v2, Lbhp;

    .line 23
    .line 24
    invoke-virtual {v2, p1}, Lbhp;->a(Lbhy;)V

    .line 25
    .line 26
    .line 27
    add-int/lit8 v1, v1, 0x1

    .line 28
    .line 29
    goto :goto_0

    .line 30
    :cond_0
    iget-object p0, v0, Lbik;->j:Ljava/util/ArrayList;

    .line 31
    .line 32
    invoke-interface {p0}, Ljava/util/List;->size()I

    .line 33
    .line 34
    .line 35
    move-result v0

    .line 36
    :goto_1
    if-ge v1, v0, :cond_1

    .line 37
    .line 38
    invoke-interface {p0, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 39
    .line 40
    .line 41
    move-result-object v2

    .line 42
    check-cast v2, Lbhp;

    .line 43
    .line 44
    invoke-virtual {v2, p1}, Lbhp;->a(Lbhy;)V

    .line 45
    .line 46
    .line 47
    add-int/lit8 v1, v1, 0x1

    .line 48
    .line 49
    goto :goto_1

    .line 50
    :cond_1
    return-void
.end method

.method public final i(ILbig;)V
    .locals 9

    .line 1
    iget-object v0, p0, Lbil;->e:Landroid/util/SparseArray;

    .line 2
    .line 3
    invoke-virtual {v0, p1}, Landroid/util/SparseArray;->get(I)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    check-cast v1, Lbjd;

    .line 8
    .line 9
    iget-object v2, v1, Lbjd;->b:Ljava/lang/String;

    .line 10
    .line 11
    iput-object v2, v1, Lbjd;->c:Ljava/lang/String;

    .line 12
    .line 13
    iget-object v2, p0, Lbil;->f:Landroid/util/SparseIntArray;

    .line 14
    .line 15
    invoke-virtual {v2, p1}, Landroid/util/SparseIntArray;->get(I)I

    .line 16
    .line 17
    .line 18
    move-result p1

    .line 19
    if-lez p1, :cond_8

    .line 20
    .line 21
    invoke-virtual {p0, p1, p2}, Lbil;->i(ILbig;)V

    .line 22
    .line 23
    .line 24
    invoke-virtual {v0, p1}, Landroid/util/SparseArray;->get(I)Ljava/lang/Object;

    .line 25
    .line 26
    .line 27
    move-result-object p2

    .line 28
    check-cast p2, Lbjd;

    .line 29
    .line 30
    if-nez p2, :cond_0

    .line 31
    .line 32
    iget-object p0, p0, Lbil;->a:Lbig;

    .line 33
    .line 34
    invoke-virtual {p0}, Lbig;->getContext()Landroid/content/Context;

    .line 35
    .line 36
    .line 37
    move-result-object p0

    .line 38
    invoke-static {p0, p1}, Lbhi;->c(Landroid/content/Context;I)Ljava/lang/String;

    .line 39
    .line 40
    .line 41
    move-result-object p0

    .line 42
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 43
    .line 44
    .line 45
    move-result-object p0

    .line 46
    const-string p1, "MotionScene"

    .line 47
    .line 48
    const-string p2, "ERROR! invalid deriveConstraintsFrom: @id/"

    .line 49
    .line 50
    invoke-virtual {p2, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 51
    .line 52
    .line 53
    move-result-object p0

    .line 54
    invoke-static {p1, p0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 55
    .line 56
    .line 57
    return-void

    .line 58
    :cond_0
    new-instance p0, Ljava/lang/StringBuilder;

    .line 59
    .line 60
    invoke-direct {p0}, Ljava/lang/StringBuilder;-><init>()V

    .line 61
    .line 62
    .line 63
    iget-object p1, v1, Lbjd;->c:Ljava/lang/String;

    .line 64
    .line 65
    invoke-virtual {p0, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 66
    .line 67
    .line 68
    const/16 p1, 0x2f

    .line 69
    .line 70
    invoke-virtual {p0, p1}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 71
    .line 72
    .line 73
    iget-object p1, p2, Lbjd;->c:Ljava/lang/String;

    .line 74
    .line 75
    invoke-virtual {p0, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 76
    .line 77
    .line 78
    invoke-virtual {p0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 79
    .line 80
    .line 81
    move-result-object p0

    .line 82
    iput-object p0, v1, Lbjd;->c:Ljava/lang/String;

    .line 83
    .line 84
    iget-object p0, p2, Lbjd;->g:Ljava/util/HashMap;

    .line 85
    .line 86
    invoke-virtual {p0}, Ljava/util/HashMap;->keySet()Ljava/util/Set;

    .line 87
    .line 88
    .line 89
    move-result-object p1

    .line 90
    invoke-interface {p1}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 91
    .line 92
    .line 93
    move-result-object p1

    .line 94
    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 95
    .line 96
    .line 97
    move-result p2

    .line 98
    if-eqz p2, :cond_11

    .line 99
    .line 100
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 101
    .line 102
    .line 103
    move-result-object p2

    .line 104
    check-cast p2, Ljava/lang/Integer;

    .line 105
    .line 106
    invoke-virtual {p2}, Ljava/lang/Integer;->intValue()I

    .line 107
    .line 108
    .line 109
    invoke-virtual {p0, p2}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 110
    .line 111
    .line 112
    move-result-object v0

    .line 113
    check-cast v0, Lbiy;

    .line 114
    .line 115
    iget-object v2, v1, Lbjd;->g:Ljava/util/HashMap;

    .line 116
    .line 117
    invoke-virtual {v2, p2}, Ljava/util/HashMap;->containsKey(Ljava/lang/Object;)Z

    .line 118
    .line 119
    .line 120
    move-result v3

    .line 121
    if-nez v3, :cond_1

    .line 122
    .line 123
    new-instance v3, Lbiy;

    .line 124
    .line 125
    invoke-direct {v3}, Lbiy;-><init>()V

    .line 126
    .line 127
    .line 128
    invoke-virtual {v2, p2, v3}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 129
    .line 130
    .line 131
    :cond_1
    invoke-virtual {v2, p2}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 132
    .line 133
    .line 134
    move-result-object p2

    .line 135
    check-cast p2, Lbiy;

    .line 136
    .line 137
    if-eqz p2, :cond_7

    .line 138
    .line 139
    iget-object v2, p2, Lbiy;->e:Lbiz;

    .line 140
    .line 141
    iget-boolean v3, v2, Lbiz;->c:Z

    .line 142
    .line 143
    if-nez v3, :cond_2

    .line 144
    .line 145
    iget-object v3, v0, Lbiy;->e:Lbiz;

    .line 146
    .line 147
    invoke-virtual {v2, v3}, Lbiz;->a(Lbiz;)V

    .line 148
    .line 149
    .line 150
    :cond_2
    iget-object v2, p2, Lbiy;->c:Lbjb;

    .line 151
    .line 152
    iget-boolean v3, v2, Lbjb;->a:Z

    .line 153
    .line 154
    if-nez v3, :cond_3

    .line 155
    .line 156
    iget-object v3, v0, Lbiy;->c:Lbjb;

    .line 157
    .line 158
    invoke-virtual {v2, v3}, Lbjb;->a(Lbjb;)V

    .line 159
    .line 160
    .line 161
    :cond_3
    iget-object v2, p2, Lbiy;->f:Lbjc;

    .line 162
    .line 163
    iget-boolean v3, v2, Lbjc;->b:Z

    .line 164
    .line 165
    if-nez v3, :cond_4

    .line 166
    .line 167
    iget-object v3, v0, Lbiy;->f:Lbjc;

    .line 168
    .line 169
    invoke-virtual {v2, v3}, Lbjc;->a(Lbjc;)V

    .line 170
    .line 171
    .line 172
    :cond_4
    iget-object v2, p2, Lbiy;->d:Lbja;

    .line 173
    .line 174
    iget-boolean v3, v2, Lbja;->b:Z

    .line 175
    .line 176
    if-nez v3, :cond_5

    .line 177
    .line 178
    iget-object v3, v0, Lbiy;->d:Lbja;

    .line 179
    .line 180
    invoke-virtual {v2, v3}, Lbja;->a(Lbja;)V

    .line 181
    .line 182
    .line 183
    :cond_5
    iget-object v2, v0, Lbiy;->g:Ljava/util/HashMap;

    .line 184
    .line 185
    invoke-virtual {v2}, Ljava/util/HashMap;->keySet()Ljava/util/Set;

    .line 186
    .line 187
    .line 188
    move-result-object v2

    .line 189
    invoke-interface {v2}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 190
    .line 191
    .line 192
    move-result-object v2

    .line 193
    :goto_1
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 194
    .line 195
    .line 196
    move-result v3

    .line 197
    if-eqz v3, :cond_7

    .line 198
    .line 199
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 200
    .line 201
    .line 202
    move-result-object v3

    .line 203
    check-cast v3, Ljava/lang/String;

    .line 204
    .line 205
    iget-object v4, p2, Lbiy;->g:Ljava/util/HashMap;

    .line 206
    .line 207
    invoke-virtual {v4, v3}, Ljava/util/HashMap;->containsKey(Ljava/lang/Object;)Z

    .line 208
    .line 209
    .line 210
    move-result v4

    .line 211
    if-nez v4, :cond_6

    .line 212
    .line 213
    iget-object v4, p2, Lbiy;->g:Ljava/util/HashMap;

    .line 214
    .line 215
    iget-object v5, v0, Lbiy;->g:Ljava/util/HashMap;

    .line 216
    .line 217
    invoke-virtual {v5, v3}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 218
    .line 219
    .line 220
    move-result-object v5

    .line 221
    check-cast v5, Lbiq;

    .line 222
    .line 223
    invoke-virtual {v4, v3, v5}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 224
    .line 225
    .line 226
    :cond_6
    goto :goto_1

    .line 227
    :cond_7
    goto/16 :goto_0

    .line 228
    .line 229
    :cond_8
    iget-object p0, v1, Lbjd;->c:Ljava/lang/String;

    .line 230
    .line 231
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 232
    .line 233
    .line 234
    move-result-object p0

    .line 235
    const-string p1, "  layout"

    .line 236
    .line 237
    invoke-virtual {p0, p1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 238
    .line 239
    .line 240
    move-result-object p0

    .line 241
    iput-object p0, v1, Lbjd;->c:Ljava/lang/String;

    .line 242
    .line 243
    invoke-virtual {p2}, Landroidx/constraintlayout/widget/ConstraintLayout;->getChildCount()I

    .line 244
    .line 245
    .line 246
    move-result p0

    .line 247
    const/4 p1, 0x0

    .line 248
    :goto_2
    if-ge p1, p0, :cond_11

    .line 249
    .line 250
    invoke-virtual {p2, p1}, Landroidx/constraintlayout/widget/ConstraintLayout;->getChildAt(I)Landroid/view/View;

    .line 251
    .line 252
    .line 253
    move-result-object v0

    .line 254
    invoke-virtual {v0}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 255
    .line 256
    .line 257
    move-result-object v2

    .line 258
    check-cast v2, Lbit;

    .line 259
    .line 260
    invoke-virtual {v0}, Landroid/view/View;->getId()I

    .line 261
    .line 262
    .line 263
    move-result v3

    .line 264
    iget-boolean v4, v1, Lbjd;->f:Z

    .line 265
    .line 266
    if-eqz v4, :cond_9

    .line 267
    .line 268
    const/4 v4, -0x1

    .line 269
    if-ne v3, v4, :cond_9

    .line 270
    .line 271
    new-instance p0, Ljava/lang/RuntimeException;

    .line 272
    .line 273
    const-string p1, "All children of ConstraintLayout must have ids to use ConstraintSet"

    .line 274
    .line 275
    invoke-direct {p0, p1}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/String;)V

    .line 276
    .line 277
    .line 278
    throw p0

    .line 279
    :cond_9
    iget-object v4, v1, Lbjd;->g:Ljava/util/HashMap;

    .line 280
    .line 281
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 282
    .line 283
    .line 284
    move-result-object v5

    .line 285
    invoke-virtual {v4, v5}, Ljava/util/HashMap;->containsKey(Ljava/lang/Object;)Z

    .line 286
    .line 287
    .line 288
    move-result v6

    .line 289
    if-nez v6, :cond_a

    .line 290
    .line 291
    new-instance v6, Lbiy;

    .line 292
    .line 293
    invoke-direct {v6}, Lbiy;-><init>()V

    .line 294
    .line 295
    .line 296
    invoke-virtual {v4, v5, v6}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 297
    .line 298
    .line 299
    :cond_a
    invoke-virtual {v4, v5}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 300
    .line 301
    .line 302
    move-result-object v4

    .line 303
    check-cast v4, Lbiy;

    .line 304
    .line 305
    if-eqz v4, :cond_10

    .line 306
    .line 307
    iget-object v5, v4, Lbiy;->e:Lbiz;

    .line 308
    .line 309
    iget-boolean v6, v5, Lbiz;->c:Z

    .line 310
    .line 311
    const/4 v7, 0x1

    .line 312
    if-nez v6, :cond_c

    .line 313
    .line 314
    invoke-virtual {v4, v3, v2}, Lbiy;->d(ILbit;)V

    .line 315
    .line 316
    .line 317
    instance-of v2, v0, Lbir;

    .line 318
    .line 319
    if-eqz v2, :cond_b

    .line 320
    .line 321
    move-object v2, v0

    .line 322
    check-cast v2, Lbir;

    .line 323
    .line 324
    invoke-virtual {v2}, Lbir;->l()[I

    .line 325
    .line 326
    .line 327
    move-result-object v2

    .line 328
    iput-object v2, v5, Lbiz;->ak:[I

    .line 329
    .line 330
    instance-of v2, v0, Landroidx/constraintlayout/widget/Barrier;

    .line 331
    .line 332
    if-eqz v2, :cond_b

    .line 333
    .line 334
    move-object v2, v0

    .line 335
    check-cast v2, Landroidx/constraintlayout/widget/Barrier;

    .line 336
    .line 337
    invoke-virtual {v2}, Landroidx/constraintlayout/widget/Barrier;->f()Z

    .line 338
    .line 339
    .line 340
    move-result v3

    .line 341
    iput-boolean v3, v5, Lbiz;->ap:Z

    .line 342
    .line 343
    iget v3, v2, Landroidx/constraintlayout/widget/Barrier;->a:I

    .line 344
    .line 345
    iput v3, v5, Lbiz;->ah:I

    .line 346
    .line 347
    invoke-virtual {v2}, Landroidx/constraintlayout/widget/Barrier;->b()I

    .line 348
    .line 349
    .line 350
    move-result v2

    .line 351
    iput v2, v5, Lbiz;->ai:I

    .line 352
    .line 353
    :cond_b
    iput-boolean v7, v5, Lbiz;->c:Z

    .line 354
    .line 355
    :cond_c
    iget-object v2, v4, Lbiy;->c:Lbjb;

    .line 356
    .line 357
    iget-boolean v3, v2, Lbjb;->a:Z

    .line 358
    .line 359
    if-nez v3, :cond_d

    .line 360
    .line 361
    invoke-virtual {v0}, Landroid/view/View;->getVisibility()I

    .line 362
    .line 363
    .line 364
    move-result v3

    .line 365
    iput v3, v2, Lbjb;->b:I

    .line 366
    .line 367
    invoke-virtual {v0}, Landroid/view/View;->getAlpha()F

    .line 368
    .line 369
    .line 370
    move-result v3

    .line 371
    iput v3, v2, Lbjb;->d:F

    .line 372
    .line 373
    iput-boolean v7, v2, Lbjb;->a:Z

    .line 374
    .line 375
    :cond_d
    iget-object v2, v4, Lbiy;->f:Lbjc;

    .line 376
    .line 377
    iget-boolean v3, v2, Lbjc;->b:Z

    .line 378
    .line 379
    if-nez v3, :cond_10

    .line 380
    .line 381
    iput-boolean v7, v2, Lbjc;->b:Z

    .line 382
    .line 383
    invoke-virtual {v0}, Landroid/view/View;->getRotation()F

    .line 384
    .line 385
    .line 386
    move-result v3

    .line 387
    iput v3, v2, Lbjc;->c:F

    .line 388
    .line 389
    invoke-virtual {v0}, Landroid/view/View;->getRotationX()F

    .line 390
    .line 391
    .line 392
    move-result v3

    .line 393
    iput v3, v2, Lbjc;->d:F

    .line 394
    .line 395
    invoke-virtual {v0}, Landroid/view/View;->getRotationY()F

    .line 396
    .line 397
    .line 398
    move-result v3

    .line 399
    iput v3, v2, Lbjc;->e:F

    .line 400
    .line 401
    invoke-virtual {v0}, Landroid/view/View;->getScaleX()F

    .line 402
    .line 403
    .line 404
    move-result v3

    .line 405
    iput v3, v2, Lbjc;->f:F

    .line 406
    .line 407
    invoke-virtual {v0}, Landroid/view/View;->getScaleY()F

    .line 408
    .line 409
    .line 410
    move-result v3

    .line 411
    iput v3, v2, Lbjc;->g:F

    .line 412
    .line 413
    invoke-virtual {v0}, Landroid/view/View;->getPivotX()F

    .line 414
    .line 415
    .line 416
    move-result v3

    .line 417
    invoke-virtual {v0}, Landroid/view/View;->getPivotY()F

    .line 418
    .line 419
    .line 420
    move-result v4

    .line 421
    float-to-double v5, v3

    .line 422
    const-wide/16 v7, 0x0

    .line 423
    .line 424
    cmpl-double v5, v5, v7

    .line 425
    .line 426
    if-nez v5, :cond_e

    .line 427
    .line 428
    float-to-double v5, v4

    .line 429
    cmpl-double v5, v5, v7

    .line 430
    .line 431
    if-eqz v5, :cond_f

    .line 432
    .line 433
    :cond_e
    iput v3, v2, Lbjc;->h:F

    .line 434
    .line 435
    iput v4, v2, Lbjc;->i:F

    .line 436
    .line 437
    :cond_f
    invoke-virtual {v0}, Landroid/view/View;->getTranslationX()F

    .line 438
    .line 439
    .line 440
    move-result v3

    .line 441
    iput v3, v2, Lbjc;->k:F

    .line 442
    .line 443
    invoke-virtual {v0}, Landroid/view/View;->getTranslationY()F

    .line 444
    .line 445
    .line 446
    move-result v3

    .line 447
    iput v3, v2, Lbjc;->l:F

    .line 448
    .line 449
    invoke-virtual {v0}, Landroid/view/View;->getTranslationZ()F

    .line 450
    .line 451
    .line 452
    move-result v3

    .line 453
    iput v3, v2, Lbjc;->m:F

    .line 454
    .line 455
    iget-boolean v3, v2, Lbjc;->n:Z

    .line 456
    .line 457
    if-eqz v3, :cond_10

    .line 458
    .line 459
    invoke-virtual {v0}, Landroid/view/View;->getElevation()F

    .line 460
    .line 461
    .line 462
    move-result v0

    .line 463
    iput v0, v2, Lbjc;->o:F

    .line 464
    .line 465
    :cond_10
    add-int/lit8 p1, p1, 0x1

    .line 466
    .line 467
    goto/16 :goto_2

    .line 468
    .line 469
    :cond_11
    iget-object p0, v1, Lbjd;->g:Ljava/util/HashMap;

    .line 470
    .line 471
    invoke-virtual {p0}, Ljava/util/HashMap;->values()Ljava/util/Collection;

    .line 472
    .line 473
    .line 474
    move-result-object p1

    .line 475
    invoke-interface {p1}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 476
    .line 477
    .line 478
    move-result-object p1

    .line 479
    :goto_3
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 480
    .line 481
    .line 482
    move-result p2

    .line 483
    if-eqz p2, :cond_15

    .line 484
    .line 485
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 486
    .line 487
    .line 488
    move-result-object p2

    .line 489
    check-cast p2, Lbiy;

    .line 490
    .line 491
    iget-object v0, p2, Lbiy;->h:Lbix;

    .line 492
    .line 493
    if-eqz v0, :cond_14

    .line 494
    .line 495
    iget-object v0, p2, Lbiy;->b:Ljava/lang/String;

    .line 496
    .line 497
    if-nez v0, :cond_12

    .line 498
    .line 499
    iget v0, p2, Lbiy;->a:I

    .line 500
    .line 501
    invoke-virtual {v1, v0}, Lbjd;->e(I)Lbiy;

    .line 502
    .line 503
    .line 504
    move-result-object v0

    .line 505
    iget-object p2, p2, Lbiy;->h:Lbix;

    .line 506
    .line 507
    invoke-virtual {p2, v0}, Lbix;->e(Lbiy;)V

    .line 508
    .line 509
    .line 510
    goto :goto_5

    .line 511
    :cond_12
    invoke-virtual {p0}, Ljava/util/HashMap;->keySet()Ljava/util/Set;

    .line 512
    .line 513
    .line 514
    move-result-object v0

    .line 515
    invoke-interface {v0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 516
    .line 517
    .line 518
    move-result-object v0

    .line 519
    :goto_4
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 520
    .line 521
    .line 522
    move-result v2

    .line 523
    if-eqz v2, :cond_14

    .line 524
    .line 525
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 526
    .line 527
    .line 528
    move-result-object v2

    .line 529
    check-cast v2, Ljava/lang/Integer;

    .line 530
    .line 531
    invoke-virtual {v2}, Ljava/lang/Integer;->intValue()I

    .line 532
    .line 533
    .line 534
    move-result v2

    .line 535
    invoke-virtual {v1, v2}, Lbjd;->e(I)Lbiy;

    .line 536
    .line 537
    .line 538
    move-result-object v2

    .line 539
    iget-object v3, v2, Lbiy;->e:Lbiz;

    .line 540
    .line 541
    iget-object v3, v3, Lbiz;->am:Ljava/lang/String;

    .line 542
    .line 543
    if-eqz v3, :cond_13

    .line 544
    .line 545
    iget-object v4, p2, Lbiy;->b:Ljava/lang/String;

    .line 546
    .line 547
    invoke-virtual {v4, v3}, Ljava/lang/String;->matches(Ljava/lang/String;)Z

    .line 548
    .line 549
    .line 550
    move-result v3

    .line 551
    if-eqz v3, :cond_13

    .line 552
    .line 553
    iget-object v3, p2, Lbiy;->h:Lbix;

    .line 554
    .line 555
    invoke-virtual {v3, v2}, Lbix;->e(Lbiy;)V

    .line 556
    .line 557
    .line 558
    iget-object v3, p2, Lbiy;->g:Ljava/util/HashMap;

    .line 559
    .line 560
    invoke-virtual {v3}, Ljava/util/HashMap;->clone()Ljava/lang/Object;

    .line 561
    .line 562
    .line 563
    move-result-object v3

    .line 564
    check-cast v3, Ljava/util/HashMap;

    .line 565
    .line 566
    iget-object v2, v2, Lbiy;->g:Ljava/util/HashMap;

    .line 567
    .line 568
    invoke-virtual {v2, v3}, Ljava/util/HashMap;->putAll(Ljava/util/Map;)V

    .line 569
    .line 570
    .line 571
    :cond_13
    goto :goto_4

    .line 572
    :cond_14
    :goto_5
    goto :goto_3

    .line 573
    :cond_15
    return-void
.end method

.method final j(II)V
    .locals 10

    .line 1
    iget-object v0, p0, Lbil;->q:Laejl;

    .line 2
    .line 3
    const/4 v1, -0x1

    .line 4
    if-eqz v0, :cond_1

    .line 5
    .line 6
    invoke-virtual {v0, p1}, Laejl;->n(I)I

    .line 7
    .line 8
    .line 9
    move-result v0

    .line 10
    if-ne v0, v1, :cond_0

    .line 11
    .line 12
    move v0, p1

    .line 13
    :cond_0
    iget-object v2, p0, Lbil;->q:Laejl;

    .line 14
    .line 15
    invoke-virtual {v2, p2}, Laejl;->n(I)I

    .line 16
    .line 17
    .line 18
    move-result v2

    .line 19
    if-ne v2, v1, :cond_2

    .line 20
    .line 21
    goto :goto_0

    .line 22
    :cond_1
    move v0, p1

    .line 23
    :goto_0
    move v2, p2

    .line 24
    :cond_2
    iget-object v3, p0, Lbil;->b:Lbik;

    .line 25
    .line 26
    if-eqz v3, :cond_3

    .line 27
    .line 28
    iget v4, v3, Lbik;->b:I

    .line 29
    .line 30
    if-ne v4, p2, :cond_3

    .line 31
    .line 32
    iget v3, v3, Lbik;->c:I

    .line 33
    .line 34
    if-eq v3, p1, :cond_b

    .line 35
    .line 36
    :cond_3
    iget-object v3, p0, Lbil;->c:Ljava/util/ArrayList;

    .line 37
    .line 38
    invoke-interface {v3}, Ljava/util/List;->size()I

    .line 39
    .line 40
    .line 41
    move-result v4

    .line 42
    const/4 v5, 0x0

    .line 43
    move v6, v5

    .line 44
    :goto_1
    if-ge v6, v4, :cond_7

    .line 45
    .line 46
    invoke-interface {v3, v6}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 47
    .line 48
    .line 49
    move-result-object v7

    .line 50
    check-cast v7, Lbik;

    .line 51
    .line 52
    iget v8, v7, Lbik;->b:I

    .line 53
    .line 54
    if-ne v8, v2, :cond_4

    .line 55
    .line 56
    iget v9, v7, Lbik;->c:I

    .line 57
    .line 58
    if-eq v9, v0, :cond_5

    .line 59
    .line 60
    :cond_4
    if-ne v8, p2, :cond_6

    .line 61
    .line 62
    iget v8, v7, Lbik;->c:I

    .line 63
    .line 64
    if-ne v8, p1, :cond_6

    .line 65
    .line 66
    :cond_5
    iput-object v7, p0, Lbil;->b:Lbik;

    .line 67
    .line 68
    if-eqz v7, :cond_b

    .line 69
    .line 70
    iget-object p1, v7, Lbik;->k:Lbim;

    .line 71
    .line 72
    if-eqz p1, :cond_b

    .line 73
    .line 74
    iget-boolean p0, p0, Lbil;->l:Z

    .line 75
    .line 76
    invoke-virtual {p1, p0}, Lbim;->c(Z)V

    .line 77
    .line 78
    .line 79
    goto :goto_3

    .line 80
    :cond_6
    add-int/lit8 v6, v6, 0x1

    .line 81
    .line 82
    goto :goto_1

    .line 83
    :cond_7
    iget-object p1, p0, Lbil;->r:Lbik;

    .line 84
    .line 85
    iget-object v4, p0, Lbil;->d:Ljava/util/ArrayList;

    .line 86
    .line 87
    invoke-interface {v4}, Ljava/util/List;->size()I

    .line 88
    .line 89
    .line 90
    move-result v6

    .line 91
    :goto_2
    if-ge v5, v6, :cond_9

    .line 92
    .line 93
    invoke-interface {v4, v5}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 94
    .line 95
    .line 96
    move-result-object v7

    .line 97
    check-cast v7, Lbik;

    .line 98
    .line 99
    iget v8, v7, Lbik;->b:I

    .line 100
    .line 101
    if-ne v8, p2, :cond_8

    .line 102
    .line 103
    move-object p1, v7

    .line 104
    :cond_8
    add-int/lit8 v5, v5, 0x1

    .line 105
    .line 106
    goto :goto_2

    .line 107
    :cond_9
    new-instance p2, Lbik;

    .line 108
    .line 109
    invoke-direct {p2, p0, p1}, Lbik;-><init>(Lbil;Lbik;)V

    .line 110
    .line 111
    .line 112
    iput v0, p2, Lbik;->c:I

    .line 113
    .line 114
    iput v2, p2, Lbik;->b:I

    .line 115
    .line 116
    if-eq v0, v1, :cond_a

    .line 117
    .line 118
    invoke-virtual {v3, p2}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 119
    .line 120
    .line 121
    :cond_a
    iput-object p2, p0, Lbil;->b:Lbik;

    .line 122
    .line 123
    :cond_b
    :goto_3
    return-void
.end method

.method final k(Lbig;I)Z
    .locals 10

    .line 1
    iget-object v0, p0, Lbil;->p:Lbie;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-nez v0, :cond_7

    .line 5
    .line 6
    iget-object v0, p0, Lbil;->c:Ljava/util/ArrayList;

    .line 7
    .line 8
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 9
    .line 10
    .line 11
    move-result v2

    .line 12
    move v3, v1

    .line 13
    :goto_0
    if-ge v3, v2, :cond_7

    .line 14
    .line 15
    invoke-interface {v0, v3}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 16
    .line 17
    .line 18
    move-result-object v4

    .line 19
    check-cast v4, Lbik;

    .line 20
    .line 21
    iget v5, v4, Lbik;->m:I

    .line 22
    .line 23
    if-eqz v5, :cond_6

    .line 24
    .line 25
    iget-object v5, p0, Lbil;->b:Lbik;

    .line 26
    .line 27
    const/4 v6, 0x2

    .line 28
    if-ne v5, v4, :cond_0

    .line 29
    .line 30
    invoke-virtual {v5, v6}, Lbik;->b(I)Z

    .line 31
    .line 32
    .line 33
    move-result v5

    .line 34
    if-nez v5, :cond_6

    .line 35
    .line 36
    :cond_0
    iget v5, v4, Lbik;->c:I

    .line 37
    .line 38
    const/4 v7, 0x3

    .line 39
    const/4 v8, 0x4

    .line 40
    const/4 v9, 0x1

    .line 41
    if-ne p2, v5, :cond_3

    .line 42
    .line 43
    iget v5, v4, Lbik;->m:I

    .line 44
    .line 45
    if-eq v5, v8, :cond_1

    .line 46
    .line 47
    if-ne v5, v6, :cond_3

    .line 48
    .line 49
    :cond_1
    invoke-virtual {p1, v8}, Lbig;->z(I)V

    .line 50
    .line 51
    .line 52
    invoke-virtual {p1, v4}, Lbig;->r(Lbik;)V

    .line 53
    .line 54
    .line 55
    iget p0, v4, Lbik;->m:I

    .line 56
    .line 57
    if-ne p0, v8, :cond_2

    .line 58
    .line 59
    invoke-virtual {p1}, Lbig;->v()V

    .line 60
    .line 61
    .line 62
    invoke-virtual {p1, v6}, Lbig;->z(I)V

    .line 63
    .line 64
    .line 65
    invoke-virtual {p1, v7}, Lbig;->z(I)V

    .line 66
    .line 67
    .line 68
    goto :goto_1

    .line 69
    :cond_2
    const/high16 p0, 0x3f800000    # 1.0f

    .line 70
    .line 71
    invoke-virtual {p1, p0}, Lbig;->q(F)V

    .line 72
    .line 73
    .line 74
    invoke-virtual {p1, v9}, Lbig;->k(Z)V

    .line 75
    .line 76
    .line 77
    invoke-virtual {p1, v6}, Lbig;->z(I)V

    .line 78
    .line 79
    .line 80
    invoke-virtual {p1, v7}, Lbig;->z(I)V

    .line 81
    .line 82
    .line 83
    invoke-virtual {p1, v8}, Lbig;->z(I)V

    .line 84
    .line 85
    .line 86
    invoke-virtual {p1}, Lbig;->n()V

    .line 87
    .line 88
    .line 89
    goto :goto_1

    .line 90
    :cond_3
    iget v5, v4, Lbik;->b:I

    .line 91
    .line 92
    if-ne p2, v5, :cond_6

    .line 93
    .line 94
    iget v5, v4, Lbik;->m:I

    .line 95
    .line 96
    if-eq v5, v7, :cond_4

    .line 97
    .line 98
    if-ne v5, v9, :cond_6

    .line 99
    .line 100
    :cond_4
    invoke-virtual {p1, v8}, Lbig;->z(I)V

    .line 101
    .line 102
    .line 103
    invoke-virtual {p1, v4}, Lbig;->r(Lbik;)V

    .line 104
    .line 105
    .line 106
    iget p0, v4, Lbik;->m:I

    .line 107
    .line 108
    const/4 p2, 0x0

    .line 109
    if-ne p0, v7, :cond_5

    .line 110
    .line 111
    invoke-virtual {p1, p2}, Lbig;->i(F)V

    .line 112
    .line 113
    .line 114
    invoke-virtual {p1, v6}, Lbig;->z(I)V

    .line 115
    .line 116
    .line 117
    invoke-virtual {p1, v7}, Lbig;->z(I)V

    .line 118
    .line 119
    .line 120
    goto :goto_1

    .line 121
    :cond_5
    invoke-virtual {p1, p2}, Lbig;->q(F)V

    .line 122
    .line 123
    .line 124
    invoke-virtual {p1, v9}, Lbig;->k(Z)V

    .line 125
    .line 126
    .line 127
    invoke-virtual {p1, v6}, Lbig;->z(I)V

    .line 128
    .line 129
    .line 130
    invoke-virtual {p1, v7}, Lbig;->z(I)V

    .line 131
    .line 132
    .line 133
    invoke-virtual {p1, v8}, Lbig;->z(I)V

    .line 134
    .line 135
    .line 136
    invoke-virtual {p1}, Lbig;->n()V

    .line 137
    .line 138
    .line 139
    :goto_1
    move v1, v9

    .line 140
    goto :goto_2

    .line 141
    :cond_6
    add-int/lit8 v3, v3, 0x1

    .line 142
    .line 143
    goto/16 :goto_0

    .line 144
    .line 145
    :cond_7
    :goto_2
    return v1
.end method

.method final l()Z
    .locals 6

    .line 1
    iget-object v0, p0, Lbil;->c:Ljava/util/ArrayList;

    .line 2
    .line 3
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    const/4 v2, 0x0

    .line 8
    move v3, v2

    .line 9
    :goto_0
    const/4 v4, 0x1

    .line 10
    if-ge v3, v1, :cond_0

    .line 11
    .line 12
    invoke-interface {v0, v3}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 13
    .line 14
    .line 15
    move-result-object v5

    .line 16
    check-cast v5, Lbik;

    .line 17
    .line 18
    iget-object v5, v5, Lbik;->k:Lbim;

    .line 19
    .line 20
    add-int/lit8 v3, v3, 0x1

    .line 21
    .line 22
    if-nez v5, :cond_1

    .line 23
    .line 24
    goto :goto_0

    .line 25
    :cond_0
    iget-object p0, p0, Lbil;->b:Lbik;

    .line 26
    .line 27
    if-eqz p0, :cond_2

    .line 28
    .line 29
    iget-object p0, p0, Lbik;->k:Lbim;

    .line 30
    .line 31
    if-eqz p0, :cond_2

    .line 32
    .line 33
    :cond_1
    move v2, v4

    .line 34
    :cond_2
    return v2
.end method

.method final m(I)Lbjd;
    .locals 3

    .line 1
    iget-object v0, p0, Lbil;->q:Laejl;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0, p1}, Laejl;->n(I)I

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    const/4 v1, -0x1

    .line 10
    if-eq v0, v1, :cond_0

    .line 11
    .line 12
    move p1, v0

    .line 13
    :cond_0
    iget-object v0, p0, Lbil;->e:Landroid/util/SparseArray;

    .line 14
    .line 15
    invoke-virtual {v0, p1}, Landroid/util/SparseArray;->get(I)Ljava/lang/Object;

    .line 16
    .line 17
    .line 18
    move-result-object v1

    .line 19
    if-nez v1, :cond_1

    .line 20
    .line 21
    new-instance v1, Ljava/lang/StringBuilder;

    .line 22
    .line 23
    const-string v2, "Warning could not find ConstraintSet id/"

    .line 24
    .line 25
    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 26
    .line 27
    .line 28
    iget-object p0, p0, Lbil;->a:Lbig;

    .line 29
    .line 30
    invoke-virtual {p0}, Lbig;->getContext()Landroid/content/Context;

    .line 31
    .line 32
    .line 33
    move-result-object p0

    .line 34
    invoke-static {p0, p1}, Lbhi;->c(Landroid/content/Context;I)Ljava/lang/String;

    .line 35
    .line 36
    .line 37
    move-result-object p0

    .line 38
    invoke-virtual {v1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 39
    .line 40
    .line 41
    const-string p0, " In MotionScene"

    .line 42
    .line 43
    invoke-virtual {v1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 44
    .line 45
    .line 46
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 47
    .line 48
    .line 49
    move-result-object p0

    .line 50
    const-string p1, "MotionScene"

    .line 51
    .line 52
    invoke-static {p1, p0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 53
    .line 54
    .line 55
    const/4 p0, 0x0

    .line 56
    invoke-virtual {v0, p0}, Landroid/util/SparseArray;->keyAt(I)I

    .line 57
    .line 58
    .line 59
    move-result p0

    .line 60
    invoke-virtual {v0, p0}, Landroid/util/SparseArray;->get(I)Ljava/lang/Object;

    .line 61
    .line 62
    .line 63
    move-result-object p0

    .line 64
    check-cast p0, Lbjd;

    .line 65
    .line 66
    goto :goto_0

    .line 67
    :cond_1
    invoke-virtual {v0, p1}, Landroid/util/SparseArray;->get(I)Ljava/lang/Object;

    .line 68
    .line 69
    .line 70
    move-result-object p0

    .line 71
    check-cast p0, Lbjd;

    .line 72
    .line 73
    :goto_0
    return-object p0
.end method
