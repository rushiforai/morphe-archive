.class public final Lidi;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field private static final d:Lxhg;


# instance fields
.field public a:Ltsh;

.field public b:I

.field public c:Lpvf;

.field private final e:Lrvq;

.field private final f:Landroid/content/Context;

.field private final g:Lrri;

.field private final h:Lrxd;

.field private final i:I

.field private final j:Loam;

.field private final k:Ljava/util/List;

.field private final l:Ljava/util/List;

.field private m:I

.field private n:I


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/keyboard/StyledKeyboardThemeBuilder"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lidi;->d:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lrrp;ILoam;)V
    .locals 4

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Ljava/util/ArrayList;

    .line 5
    .line 6
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lidi;->k:Ljava/util/List;

    .line 10
    .line 11
    new-instance v0, Ljava/util/ArrayList;

    .line 12
    .line 13
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 14
    .line 15
    .line 16
    iput-object v0, p0, Lidi;->l:Ljava/util/List;

    .line 17
    .line 18
    const/4 v0, -0x1

    .line 19
    iput v0, p0, Lidi;->b:I

    .line 20
    .line 21
    sget-object v0, Lpvf;->a:Lpvf;

    .line 22
    .line 23
    iput-object v0, p0, Lidi;->c:Lpvf;

    .line 24
    .line 25
    const v0, 0x7f1503ad

    .line 26
    .line 27
    .line 28
    iput v0, p0, Lidi;->n:I

    .line 29
    .line 30
    iput-object p1, p0, Lidi;->f:Landroid/content/Context;

    .line 31
    .line 32
    iput p3, p0, Lidi;->i:I

    .line 33
    .line 34
    iput-object p4, p0, Lidi;->j:Loam;

    .line 35
    .line 36
    iget-object p4, p2, Lrrp;->a:Ljava/lang/String;

    .line 37
    .line 38
    invoke-static {p1, p4}, Lrsp;->i(Landroid/content/Context;Ljava/lang/String;)Z

    .line 39
    .line 40
    .line 41
    move-result p4

    .line 42
    if-nez p4, :cond_0

    .line 43
    .line 44
    sget-object p4, Lidi;->d:Lxhg;

    .line 45
    .line 46
    invoke-virtual {p4}, Lxgw;->d()Lxhu;

    .line 47
    .line 48
    .line 49
    move-result-object p4

    .line 50
    check-cast p4, Lxhd;

    .line 51
    .line 52
    const/16 v0, 0x54

    .line 53
    .line 54
    const-string v1, "StyledKeyboardThemeBuilder.java"

    .line 55
    .line 56
    const-string v2, "com/google/android/apps/inputmethod/libs/keyboard/StyledKeyboardThemeBuilder"

    .line 57
    .line 58
    const-string v3, "<init>"

    .line 59
    .line 60
    invoke-interface {p4, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 61
    .line 62
    .line 63
    move-result-object p4

    .line 64
    check-cast p4, Lxhd;

    .line 65
    .line 66
    iget-object p2, p2, Lrrp;->a:Ljava/lang/String;

    .line 67
    .line 68
    const-string v0, "Invalid theme. Fallback to the default. %s"

    .line 69
    .line 70
    invoke-interface {p4, v0, p2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 71
    .line 72
    .line 73
    invoke-static {p1}, Lpjh;->aU(Landroid/content/Context;)Z

    .line 74
    .line 75
    .line 76
    move-result p2

    .line 77
    invoke-static {p1, p2}, Lrrp;->t(Landroid/content/Context;Z)Lrrp;

    .line 78
    .line 79
    .line 80
    move-result-object p2

    .line 81
    :cond_0
    invoke-static {p1, p2}, Lrsp;->a(Landroid/content/Context;Lrrp;)Lrri;

    .line 82
    .line 83
    .line 84
    move-result-object p4

    .line 85
    iput-object p4, p0, Lidi;->g:Lrri;

    .line 86
    .line 87
    if-eqz p4, :cond_1

    .line 88
    .line 89
    invoke-interface {p4}, Lrri;->c()Lrxd;

    .line 90
    .line 91
    .line 92
    move-result-object v0

    .line 93
    goto :goto_0

    .line 94
    :cond_1
    const/4 v0, 0x0

    .line 95
    :goto_0
    iput-object v0, p0, Lidi;->h:Lrxd;

    .line 96
    .line 97
    invoke-static {p1}, Lpjh;->bI(Landroid/content/Context;)Z

    .line 98
    .line 99
    .line 100
    move-result v1

    .line 101
    invoke-static {v0, v1}, Lpjh;->bJ(Lrxd;Z)Z

    .line 102
    .line 103
    .line 104
    move-result v0

    .line 105
    invoke-static {p1, v0}, Lpjh;->bG(Landroid/content/Context;Z)I

    .line 106
    .line 107
    .line 108
    move-result v0

    .line 109
    iput v0, p0, Lidi;->m:I

    .line 110
    .line 111
    new-instance v0, Lrvq;

    .line 112
    .line 113
    invoke-direct {v0, p1}, Lrvq;-><init>(Landroid/content/Context;)V

    .line 114
    .line 115
    .line 116
    invoke-static {p3}, Lpvr;->u(I)Z

    .line 117
    .line 118
    .line 119
    move-result p1

    .line 120
    xor-int/lit8 p1, p1, 0x1

    .line 121
    .line 122
    iput-boolean p1, v0, Lrvq;->e:Z

    .line 123
    .line 124
    iget-object p1, p2, Lrrp;->a:Ljava/lang/String;

    .line 125
    .line 126
    iput-object p1, v0, Lrvq;->b:Ljava/lang/String;

    .line 127
    .line 128
    iput-object p4, v0, Lrvq;->c:Lrri;

    .line 129
    .line 130
    iput-object v0, p0, Lidi;->e:Lrvq;

    .line 131
    .line 132
    sget-object p0, Lrrh;->j:Lomh;

    .line 133
    .line 134
    invoke-interface {p0}, Lomh;->g()Ljava/lang/Object;

    .line 135
    .line 136
    .line 137
    move-result-object p0

    .line 138
    check-cast p0, Ljava/lang/Boolean;

    .line 139
    .line 140
    invoke-virtual {p0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 141
    .line 142
    .line 143
    move-result p0

    .line 144
    if-eqz p0, :cond_2

    .line 145
    .line 146
    iget-object p0, p2, Lrrp;->a:Ljava/lang/String;

    .line 147
    .line 148
    invoke-static {p0}, Lrwe;->b(Ljava/lang/String;)Lrwd;

    .line 149
    .line 150
    .line 151
    move-result-object p0

    .line 152
    if-eqz p0, :cond_2

    .line 153
    .line 154
    iput-object p0, v0, Lrvq;->d:Lrwd;

    .line 155
    .line 156
    :cond_2
    return-void
.end method

.method private final e()Ltsh;
    .locals 14

    .line 1
    iget-object v0, p0, Lidi;->a:Ltsh;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    iget-object v0, p0, Lidi;->f:Landroid/content/Context;

    .line 6
    .line 7
    invoke-virtual {v0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 8
    .line 9
    .line 10
    move-result-object v1

    .line 11
    invoke-virtual {v1}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    .line 12
    .line 13
    .line 14
    move-result-object v1

    .line 15
    invoke-static {v0}, Lnig;->d(Landroid/content/Context;)Landroid/view/Display;

    .line 16
    .line 17
    .line 18
    move-result-object v2

    .line 19
    invoke-virtual {v2}, Landroid/view/Display;->getDisplayId()I

    .line 20
    .line 21
    .line 22
    move-result v13

    .line 23
    new-instance v3, Landroid/graphics/Rect;

    .line 24
    .line 25
    iget v2, v1, Landroid/util/DisplayMetrics;->widthPixels:I

    .line 26
    .line 27
    iget v4, v1, Landroid/util/DisplayMetrics;->heightPixels:I

    .line 28
    .line 29
    const/4 v5, 0x0

    .line 30
    invoke-direct {v3, v5, v5, v2, v4}, Landroid/graphics/Rect;-><init>(IIII)V

    .line 31
    .line 32
    .line 33
    new-instance v4, Landroid/graphics/Rect;

    .line 34
    .line 35
    invoke-direct {v4}, Landroid/graphics/Rect;-><init>()V

    .line 36
    .line 37
    .line 38
    new-instance v5, Landroid/graphics/Rect;

    .line 39
    .line 40
    invoke-direct {v5}, Landroid/graphics/Rect;-><init>()V

    .line 41
    .line 42
    .line 43
    iget v6, v1, Landroid/util/DisplayMetrics;->densityDpi:I

    .line 44
    .line 45
    invoke-virtual {v0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 46
    .line 47
    .line 48
    move-result-object v0

    .line 49
    invoke-virtual {v0}, Landroid/content/res/Resources;->getConfiguration()Landroid/content/res/Configuration;

    .line 50
    .line 51
    .line 52
    move-result-object v0

    .line 53
    iget v7, v0, Landroid/content/res/Configuration;->smallestScreenWidthDp:I

    .line 54
    .line 55
    iget v8, v1, Landroid/util/DisplayMetrics;->widthPixels:I

    .line 56
    .line 57
    iget v9, v1, Landroid/util/DisplayMetrics;->heightPixels:I

    .line 58
    .line 59
    iget v10, v1, Landroid/util/DisplayMetrics;->xdpi:F

    .line 60
    .line 61
    iget v11, v1, Landroid/util/DisplayMetrics;->ydpi:F

    .line 62
    .line 63
    new-instance v2, Ltsh;

    .line 64
    .line 65
    const/4 v12, 0x1

    .line 66
    invoke-direct/range {v2 .. v13}, Ltsh;-><init>(Landroid/graphics/Rect;Landroid/graphics/Rect;Landroid/graphics/Rect;IIIIFFZI)V

    .line 67
    .line 68
    .line 69
    iput-object v2, p0, Lidi;->a:Ltsh;

    .line 70
    .line 71
    move-object v0, v2

    .line 72
    :cond_0
    return-object v0
.end method


# virtual methods
.method public final a()Lrvr;
    .locals 23

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget-object v1, v0, Lidi;->g:Lrri;

    .line 4
    .line 5
    if-nez v1, :cond_0

    .line 6
    .line 7
    const-string v1, "default"

    .line 8
    .line 9
    goto :goto_0

    .line 10
    :cond_0
    invoke-interface {v1}, Lrri;->d()Ljava/lang/String;

    .line 11
    .line 12
    .line 13
    move-result-object v1

    .line 14
    :goto_0
    iget-object v2, v0, Lidi;->e:Lrvq;

    .line 15
    .line 16
    invoke-virtual {v2, v1}, Lrvq;->a(Ljava/lang/String;)V

    .line 17
    .line 18
    .line 19
    sget-object v1, Lrrh;->a:Lxhg;

    .line 20
    .line 21
    iget-object v1, v0, Lidi;->f:Landroid/content/Context;

    .line 22
    .line 23
    iget-object v3, v0, Lidi;->j:Loam;

    .line 24
    .line 25
    sget-object v4, Lido;->a:Lidk;

    .line 26
    .line 27
    new-instance v4, Lwys;

    .line 28
    .line 29
    const/4 v5, 0x4

    .line 30
    invoke-direct {v4, v5}, Lwym;-><init>(I)V

    .line 31
    .line 32
    .line 33
    invoke-static {}, Lidq;->a()Lycq;

    .line 34
    .line 35
    .line 36
    move-result-object v6

    .line 37
    invoke-static {v1}, Lpjh;->bE(Landroid/content/Context;)Leuw;

    .line 38
    .line 39
    .line 40
    move-result-object v7

    .line 41
    const/4 v8, 0x1

    .line 42
    if-nez v7, :cond_1

    .line 43
    .line 44
    sget-object v7, Lxed;->a:Lwyx;

    .line 45
    .line 46
    goto :goto_1

    .line 47
    :cond_1
    invoke-static {v8}, Leuw;->h(Z)Lwyx;

    .line 48
    .line 49
    .line 50
    move-result-object v7

    .line 51
    :goto_1
    invoke-virtual {v6, v7}, Lycq;->k(Ljava/util/Collection;)V

    .line 52
    .line 53
    .line 54
    new-array v7, v8, [Lrxb;

    .line 55
    .line 56
    sget-object v9, Lrxb;->b:Lrxb;

    .line 57
    .line 58
    const/4 v10, 0x0

    .line 59
    aput-object v9, v7, v10

    .line 60
    .line 61
    invoke-virtual {v6, v7}, Lycq;->j([Lrxb;)V

    .line 62
    .line 63
    .line 64
    sget-object v7, Lido;->s:Lidk;

    .line 65
    .line 66
    invoke-virtual {v6, v7}, Lycq;->i(Lidc;)V

    .line 67
    .line 68
    .line 69
    invoke-virtual {v6}, Lycq;->h()Lidq;

    .line 70
    .line 71
    .line 72
    move-result-object v6

    .line 73
    invoke-virtual {v4, v6}, Lwys;->h(Ljava/lang/Object;)V

    .line 74
    .line 75
    .line 76
    invoke-static {v1}, Lpjh;->bE(Landroid/content/Context;)Leuw;

    .line 77
    .line 78
    .line 79
    move-result-object v6

    .line 80
    if-nez v6, :cond_2

    .line 81
    .line 82
    sget-object v6, Lxed;->a:Lwyx;

    .line 83
    .line 84
    goto :goto_2

    .line 85
    :cond_2
    invoke-static {v10}, Leuw;->h(Z)Lwyx;

    .line 86
    .line 87
    .line 88
    move-result-object v6

    .line 89
    :goto_2
    new-array v9, v8, [Lidc;

    .line 90
    .line 91
    new-instance v11, Licz;

    .line 92
    .line 93
    invoke-direct {v11, v7}, Licz;-><init>(Lidc;)V

    .line 94
    .line 95
    .line 96
    aput-object v11, v9, v10

    .line 97
    .line 98
    invoke-static {}, Lidq;->a()Lycq;

    .line 99
    .line 100
    .line 101
    move-result-object v11

    .line 102
    invoke-virtual {v11, v6}, Lycq;->k(Ljava/util/Collection;)V

    .line 103
    .line 104
    .line 105
    aget-object v6, v9, v10

    .line 106
    .line 107
    invoke-virtual {v11, v6}, Lycq;->i(Lidc;)V

    .line 108
    .line 109
    .line 110
    invoke-virtual {v11}, Lycq;->h()Lidq;

    .line 111
    .line 112
    .line 113
    move-result-object v6

    .line 114
    invoke-virtual {v4, v6}, Lwys;->h(Ljava/lang/Object;)V

    .line 115
    .line 116
    .line 117
    invoke-static {}, Lidq;->a()Lycq;

    .line 118
    .line 119
    .line 120
    move-result-object v6

    .line 121
    new-array v9, v8, [Lrxb;

    .line 122
    .line 123
    sget-object v11, Lrxb;->c:Lrxb;

    .line 124
    .line 125
    aput-object v11, v9, v10

    .line 126
    .line 127
    invoke-virtual {v6, v9}, Lycq;->j([Lrxb;)V

    .line 128
    .line 129
    .line 130
    sget-object v9, Lido;->t:Lidk;

    .line 131
    .line 132
    invoke-virtual {v6, v9}, Lycq;->i(Lidc;)V

    .line 133
    .line 134
    .line 135
    invoke-virtual {v6}, Lycq;->h()Lidq;

    .line 136
    .line 137
    .line 138
    move-result-object v6

    .line 139
    invoke-virtual {v4, v6}, Lwys;->h(Ljava/lang/Object;)V

    .line 140
    .line 141
    .line 142
    new-array v6, v8, [Lidc;

    .line 143
    .line 144
    new-instance v11, Licz;

    .line 145
    .line 146
    invoke-direct {v11, v7}, Licz;-><init>(Lidc;)V

    .line 147
    .line 148
    .line 149
    aput-object v11, v6, v10

    .line 150
    .line 151
    const v7, 0x7f1504ef

    .line 152
    .line 153
    .line 154
    invoke-static {v7, v6, v4}, Lido;->a(I[Lidc;Lwys;)V

    .line 155
    .line 156
    .line 157
    invoke-static {}, Lidq;->a()Lycq;

    .line 158
    .line 159
    .line 160
    move-result-object v6

    .line 161
    const v7, 0x7f15046a

    .line 162
    .line 163
    .line 164
    invoke-static {v7}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 165
    .line 166
    .line 167
    move-result-object v7

    .line 168
    new-array v11, v8, [Ljava/lang/Integer;

    .line 169
    .line 170
    aput-object v7, v11, v10

    .line 171
    .line 172
    invoke-virtual {v6, v11}, Lycq;->l([Ljava/lang/Integer;)V

    .line 173
    .line 174
    .line 175
    new-array v7, v8, [Lrxb;

    .line 176
    .line 177
    sget-object v11, Lrxb;->n:Lrxb;

    .line 178
    .line 179
    aput-object v11, v7, v10

    .line 180
    .line 181
    invoke-virtual {v6, v7}, Lycq;->j([Lrxb;)V

    .line 182
    .line 183
    .line 184
    sget-object v7, Lido;->y:Lidk;

    .line 185
    .line 186
    invoke-virtual {v6, v7}, Lycq;->i(Lidc;)V

    .line 187
    .line 188
    .line 189
    invoke-virtual {v6}, Lycq;->h()Lidq;

    .line 190
    .line 191
    .line 192
    move-result-object v6

    .line 193
    invoke-virtual {v4, v6}, Lwys;->h(Ljava/lang/Object;)V

    .line 194
    .line 195
    .line 196
    new-array v6, v8, [Lidc;

    .line 197
    .line 198
    new-instance v11, Licz;

    .line 199
    .line 200
    invoke-direct {v11, v7}, Licz;-><init>(Lidc;)V

    .line 201
    .line 202
    .line 203
    aput-object v11, v6, v10

    .line 204
    .line 205
    const v7, 0x7f15024c

    .line 206
    .line 207
    .line 208
    invoke-static {v7, v6, v4}, Lido;->a(I[Lidc;Lwys;)V

    .line 209
    .line 210
    .line 211
    invoke-static {}, Lidq;->a()Lycq;

    .line 212
    .line 213
    .line 214
    move-result-object v6

    .line 215
    new-array v7, v8, [Lrxb;

    .line 216
    .line 217
    sget-object v11, Lrxb;->o:Lrxb;

    .line 218
    .line 219
    aput-object v11, v7, v10

    .line 220
    .line 221
    invoke-virtual {v6, v7}, Lycq;->j([Lrxb;)V

    .line 222
    .line 223
    .line 224
    sget-object v7, Lido;->D:Lidc;

    .line 225
    .line 226
    invoke-virtual {v6, v7}, Lycq;->i(Lidc;)V

    .line 227
    .line 228
    .line 229
    invoke-virtual {v6}, Lycq;->h()Lidq;

    .line 230
    .line 231
    .line 232
    move-result-object v6

    .line 233
    invoke-virtual {v4, v6}, Lwys;->h(Ljava/lang/Object;)V

    .line 234
    .line 235
    .line 236
    sget-object v6, Lido;->R:Lidk;

    .line 237
    .line 238
    invoke-static {}, Lidq;->a()Lycq;

    .line 239
    .line 240
    .line 241
    move-result-object v7

    .line 242
    invoke-virtual {v7, v6}, Lycq;->i(Lidc;)V

    .line 243
    .line 244
    .line 245
    invoke-virtual {v7}, Lycq;->h()Lidq;

    .line 246
    .line 247
    .line 248
    move-result-object v6

    .line 249
    invoke-virtual {v4, v6}, Lwys;->h(Ljava/lang/Object;)V

    .line 250
    .line 251
    .line 252
    sget-object v6, Lido;->S:Lidk;

    .line 253
    .line 254
    invoke-static {}, Lidq;->a()Lycq;

    .line 255
    .line 256
    .line 257
    move-result-object v7

    .line 258
    invoke-virtual {v7, v6}, Lycq;->i(Lidc;)V

    .line 259
    .line 260
    .line 261
    invoke-virtual {v7}, Lycq;->h()Lidq;

    .line 262
    .line 263
    .line 264
    move-result-object v6

    .line 265
    invoke-virtual {v4, v6}, Lwys;->h(Ljava/lang/Object;)V

    .line 266
    .line 267
    .line 268
    sget-object v6, Lido;->T:Lidk;

    .line 269
    .line 270
    invoke-static {}, Lidq;->a()Lycq;

    .line 271
    .line 272
    .line 273
    move-result-object v7

    .line 274
    invoke-virtual {v7, v6}, Lycq;->i(Lidc;)V

    .line 275
    .line 276
    .line 277
    invoke-virtual {v7}, Lycq;->h()Lidq;

    .line 278
    .line 279
    .line 280
    move-result-object v6

    .line 281
    invoke-virtual {v4, v6}, Lwys;->h(Ljava/lang/Object;)V

    .line 282
    .line 283
    .line 284
    sget-object v6, Lido;->U:Lidk;

    .line 285
    .line 286
    invoke-static {}, Lidq;->a()Lycq;

    .line 287
    .line 288
    .line 289
    move-result-object v7

    .line 290
    invoke-virtual {v7, v6}, Lycq;->i(Lidc;)V

    .line 291
    .line 292
    .line 293
    invoke-virtual {v7}, Lycq;->h()Lidq;

    .line 294
    .line 295
    .line 296
    move-result-object v6

    .line 297
    invoke-virtual {v4, v6}, Lwys;->h(Ljava/lang/Object;)V

    .line 298
    .line 299
    .line 300
    sget-object v11, Lrxb;->h:Lrxb;

    .line 301
    .line 302
    sget-object v12, Lrxb;->i:Lrxb;

    .line 303
    .line 304
    sget-object v13, Lrxb;->j:Lrxb;

    .line 305
    .line 306
    sget-object v14, Lrxb;->k:Lrxb;

    .line 307
    .line 308
    sget-object v15, Lrxb;->l:Lrxb;

    .line 309
    .line 310
    sget-object v16, Lrxb;->m:Lrxb;

    .line 311
    .line 312
    invoke-static/range {v11 .. v16}, Lwyx;->v(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lwyx;

    .line 313
    .line 314
    .line 315
    move-result-object v6

    .line 316
    move-object v7, v6

    .line 317
    check-cast v7, Lxed;

    .line 318
    .line 319
    iget v7, v7, Lxed;->d:I

    .line 320
    .line 321
    move v11, v10

    .line 322
    :goto_3
    const/4 v12, 0x3

    .line 323
    if-ge v11, v7, :cond_3

    .line 324
    .line 325
    invoke-interface {v6, v11}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 326
    .line 327
    .line 328
    move-result-object v13

    .line 329
    check-cast v13, Lrxb;

    .line 330
    .line 331
    invoke-static {}, Lidq;->a()Lycq;

    .line 332
    .line 333
    .line 334
    move-result-object v14

    .line 335
    new-array v15, v8, [Lrxb;

    .line 336
    .line 337
    aput-object v13, v15, v10

    .line 338
    .line 339
    invoke-virtual {v14, v15}, Lycq;->j([Lrxb;)V

    .line 340
    .line 341
    .line 342
    new-instance v15, Lidj;

    .line 343
    .line 344
    invoke-direct {v15}, Ljava/lang/Object;-><init>()V

    .line 345
    .line 346
    .line 347
    sget-object v5, Lidh;->d:Lidh;

    .line 348
    .line 349
    iput-object v5, v15, Lidj;->a:Lidh;

    .line 350
    .line 351
    new-instance v5, Lglg;

    .line 352
    .line 353
    invoke-direct {v5, v13, v12}, Lglg;-><init>(Ljava/lang/Object;I)V

    .line 354
    .line 355
    .line 356
    iput-object v5, v15, Lidj;->b:Ljava/util/function/Predicate;

    .line 357
    .line 358
    invoke-virtual {v15}, Lidj;->a()Lidk;

    .line 359
    .line 360
    .line 361
    move-result-object v5

    .line 362
    invoke-virtual {v14, v5}, Lycq;->i(Lidc;)V

    .line 363
    .line 364
    .line 365
    invoke-virtual {v14}, Lycq;->h()Lidq;

    .line 366
    .line 367
    .line 368
    move-result-object v5

    .line 369
    invoke-virtual {v4, v5}, Lwys;->h(Ljava/lang/Object;)V

    .line 370
    .line 371
    .line 372
    add-int/lit8 v11, v11, 0x1

    .line 373
    .line 374
    goto :goto_3

    .line 375
    :cond_3
    invoke-static {}, Lidq;->a()Lycq;

    .line 376
    .line 377
    .line 378
    move-result-object v5

    .line 379
    new-array v6, v8, [Lrxb;

    .line 380
    .line 381
    sget-object v7, Lrxb;->f:Lrxb;

    .line 382
    .line 383
    aput-object v7, v6, v10

    .line 384
    .line 385
    invoke-virtual {v5, v6}, Lycq;->j([Lrxb;)V

    .line 386
    .line 387
    .line 388
    const/4 v6, 0x2

    .line 389
    new-array v7, v6, [Lidc;

    .line 390
    .line 391
    sget-object v11, Lido;->o:Lidk;

    .line 392
    .line 393
    aput-object v11, v7, v10

    .line 394
    .line 395
    new-array v13, v6, [Lidc;

    .line 396
    .line 397
    sget-object v14, Lido;->v:Lidk;

    .line 398
    .line 399
    aput-object v14, v13, v10

    .line 400
    .line 401
    sget-object v15, Lido;->w:Lidk;

    .line 402
    .line 403
    aput-object v15, v13, v8

    .line 404
    .line 405
    move/from16 v17, v12

    .line 406
    .line 407
    new-instance v12, Lgdd;

    .line 408
    .line 409
    move/from16 v18, v10

    .line 410
    .line 411
    const/16 v10, 0x9

    .line 412
    .line 413
    invoke-direct {v12, v10}, Lgdd;-><init>(I)V

    .line 414
    .line 415
    .line 416
    new-instance v10, Lidb;

    .line 417
    .line 418
    invoke-direct {v10, v12, v13}, Lidb;-><init>(Ljava/util/function/Predicate;[Lidc;)V

    .line 419
    .line 420
    .line 421
    new-instance v12, Licz;

    .line 422
    .line 423
    invoke-direct {v12, v10}, Licz;-><init>(Lidc;)V

    .line 424
    .line 425
    .line 426
    aput-object v12, v7, v8

    .line 427
    .line 428
    new-instance v10, Lgdd;

    .line 429
    .line 430
    const/4 v12, 0x7

    .line 431
    invoke-direct {v10, v12}, Lgdd;-><init>(I)V

    .line 432
    .line 433
    .line 434
    new-instance v13, Lidb;

    .line 435
    .line 436
    invoke-direct {v13, v10, v7}, Lidb;-><init>(Ljava/util/function/Predicate;[Lidc;)V

    .line 437
    .line 438
    .line 439
    invoke-virtual {v5, v13}, Lycq;->i(Lidc;)V

    .line 440
    .line 441
    .line 442
    invoke-virtual {v5}, Lycq;->h()Lidq;

    .line 443
    .line 444
    .line 445
    move-result-object v5

    .line 446
    invoke-virtual {v4, v5}, Lwys;->h(Ljava/lang/Object;)V

    .line 447
    .line 448
    .line 449
    invoke-static {}, Lidq;->a()Lycq;

    .line 450
    .line 451
    .line 452
    move-result-object v5

    .line 453
    new-array v7, v8, [Lrxb;

    .line 454
    .line 455
    sget-object v10, Lrxb;->e:Lrxb;

    .line 456
    .line 457
    aput-object v10, v7, v18

    .line 458
    .line 459
    invoke-virtual {v5, v7}, Lycq;->j([Lrxb;)V

    .line 460
    .line 461
    .line 462
    new-array v7, v6, [Lidc;

    .line 463
    .line 464
    sget-object v10, Lido;->n:Lidk;

    .line 465
    .line 466
    aput-object v10, v7, v18

    .line 467
    .line 468
    new-array v13, v6, [Lidc;

    .line 469
    .line 470
    aput-object v14, v13, v18

    .line 471
    .line 472
    aput-object v15, v13, v8

    .line 473
    .line 474
    new-instance v6, Lgdd;

    .line 475
    .line 476
    move/from16 v20, v8

    .line 477
    .line 478
    const/16 v8, 0x9

    .line 479
    .line 480
    invoke-direct {v6, v8}, Lgdd;-><init>(I)V

    .line 481
    .line 482
    .line 483
    new-instance v8, Lidb;

    .line 484
    .line 485
    invoke-direct {v8, v6, v13}, Lidb;-><init>(Ljava/util/function/Predicate;[Lidc;)V

    .line 486
    .line 487
    .line 488
    new-instance v6, Licz;

    .line 489
    .line 490
    invoke-direct {v6, v8}, Licz;-><init>(Lidc;)V

    .line 491
    .line 492
    .line 493
    aput-object v6, v7, v20

    .line 494
    .line 495
    new-instance v6, Lgdd;

    .line 496
    .line 497
    invoke-direct {v6, v12}, Lgdd;-><init>(I)V

    .line 498
    .line 499
    .line 500
    new-instance v8, Lidb;

    .line 501
    .line 502
    invoke-direct {v8, v6, v7}, Lidb;-><init>(Ljava/util/function/Predicate;[Lidc;)V

    .line 503
    .line 504
    .line 505
    invoke-virtual {v5, v8}, Lycq;->i(Lidc;)V

    .line 506
    .line 507
    .line 508
    invoke-virtual {v5}, Lycq;->h()Lidq;

    .line 509
    .line 510
    .line 511
    move-result-object v5

    .line 512
    invoke-virtual {v4, v5}, Lwys;->h(Ljava/lang/Object;)V

    .line 513
    .line 514
    .line 515
    invoke-static {}, Lidq;->a()Lycq;

    .line 516
    .line 517
    .line 518
    move-result-object v5

    .line 519
    move/from16 v6, v20

    .line 520
    .line 521
    new-array v7, v6, [Lrxb;

    .line 522
    .line 523
    sget-object v8, Lrxb;->d:Lrxb;

    .line 524
    .line 525
    aput-object v8, v7, v18

    .line 526
    .line 527
    invoke-virtual {v5, v7}, Lycq;->j([Lrxb;)V

    .line 528
    .line 529
    .line 530
    sget-object v7, Lido;->m:Lidk;

    .line 531
    .line 532
    invoke-virtual {v5, v7}, Lycq;->i(Lidc;)V

    .line 533
    .line 534
    .line 535
    invoke-virtual {v5}, Lycq;->h()Lidq;

    .line 536
    .line 537
    .line 538
    move-result-object v5

    .line 539
    invoke-virtual {v4, v5}, Lwys;->h(Ljava/lang/Object;)V

    .line 540
    .line 541
    .line 542
    invoke-static {}, Lidq;->a()Lycq;

    .line 543
    .line 544
    .line 545
    move-result-object v5

    .line 546
    new-array v8, v6, [Lrxb;

    .line 547
    .line 548
    sget-object v13, Lrxb;->g:Lrxb;

    .line 549
    .line 550
    aput-object v13, v8, v18

    .line 551
    .line 552
    invoke-virtual {v5, v8}, Lycq;->j([Lrxb;)V

    .line 553
    .line 554
    .line 555
    const/4 v8, 0x2

    .line 556
    new-array v13, v8, [Lidc;

    .line 557
    .line 558
    sget-object v21, Lido;->b:Lidk;

    .line 559
    .line 560
    aput-object v21, v13, v18

    .line 561
    .line 562
    new-array v6, v8, [Lidc;

    .line 563
    .line 564
    aput-object v14, v6, v18

    .line 565
    .line 566
    aput-object v15, v6, v20

    .line 567
    .line 568
    new-instance v8, Lgdd;

    .line 569
    .line 570
    const/16 v12, 0x9

    .line 571
    .line 572
    invoke-direct {v8, v12}, Lgdd;-><init>(I)V

    .line 573
    .line 574
    .line 575
    new-instance v12, Lidb;

    .line 576
    .line 577
    invoke-direct {v12, v8, v6}, Lidb;-><init>(Ljava/util/function/Predicate;[Lidc;)V

    .line 578
    .line 579
    .line 580
    new-instance v6, Licz;

    .line 581
    .line 582
    invoke-direct {v6, v12}, Licz;-><init>(Lidc;)V

    .line 583
    .line 584
    .line 585
    aput-object v6, v13, v20

    .line 586
    .line 587
    new-instance v6, Lgdd;

    .line 588
    .line 589
    const/4 v8, 0x7

    .line 590
    invoke-direct {v6, v8}, Lgdd;-><init>(I)V

    .line 591
    .line 592
    .line 593
    new-instance v8, Lidb;

    .line 594
    .line 595
    invoke-direct {v8, v6, v13}, Lidb;-><init>(Ljava/util/function/Predicate;[Lidc;)V

    .line 596
    .line 597
    .line 598
    invoke-virtual {v5, v8}, Lycq;->i(Lidc;)V

    .line 599
    .line 600
    .line 601
    invoke-virtual {v5}, Lycq;->h()Lidq;

    .line 602
    .line 603
    .line 604
    move-result-object v5

    .line 605
    invoke-virtual {v4, v5}, Lwys;->h(Ljava/lang/Object;)V

    .line 606
    .line 607
    .line 608
    const v5, 0x7f030020

    .line 609
    .line 610
    .line 611
    move/from16 v6, v18

    .line 612
    .line 613
    new-array v8, v6, [Lidc;

    .line 614
    .line 615
    invoke-static {v5, v8, v4}, Lido;->a(I[Lidc;Lwys;)V

    .line 616
    .line 617
    .line 618
    move/from16 v5, v20

    .line 619
    .line 620
    new-array v8, v5, [Lidc;

    .line 621
    .line 622
    aput-object v21, v8, v6

    .line 623
    .line 624
    const v12, 0x7f03001f

    .line 625
    .line 626
    .line 627
    invoke-static {v12, v8, v4}, Lido;->a(I[Lidc;Lwys;)V

    .line 628
    .line 629
    .line 630
    new-array v8, v5, [Lidc;

    .line 631
    .line 632
    sget-object v12, Lido;->e:Lidk;

    .line 633
    .line 634
    aput-object v12, v8, v6

    .line 635
    .line 636
    const v13, 0x7f03006c

    .line 637
    .line 638
    .line 639
    invoke-static {v13, v8, v4}, Lido;->a(I[Lidc;Lwys;)V

    .line 640
    .line 641
    .line 642
    const/4 v8, 0x2

    .line 643
    new-array v13, v8, [Lidc;

    .line 644
    .line 645
    aput-object v12, v13, v6

    .line 646
    .line 647
    aput-object v21, v13, v5

    .line 648
    .line 649
    const v8, 0x7f030068

    .line 650
    .line 651
    .line 652
    invoke-static {v8, v13, v4}, Lido;->a(I[Lidc;Lwys;)V

    .line 653
    .line 654
    .line 655
    sget-object v8, Loam;->f:Loam;

    .line 656
    .line 657
    if-ne v3, v8, :cond_4

    .line 658
    .line 659
    move/from16 v18, v6

    .line 660
    .line 661
    goto/16 :goto_4

    .line 662
    .line 663
    :cond_4
    new-array v8, v5, [Lidc;

    .line 664
    .line 665
    sget-object v13, Lido;->r:Lidk;

    .line 666
    .line 667
    aput-object v13, v8, v6

    .line 668
    .line 669
    move/from16 v18, v6

    .line 670
    .line 671
    const v6, 0x7f03008b

    .line 672
    .line 673
    .line 674
    invoke-static {v6, v8, v4}, Lido;->a(I[Lidc;Lwys;)V

    .line 675
    .line 676
    .line 677
    const/4 v8, 0x2

    .line 678
    new-array v6, v8, [Lidc;

    .line 679
    .line 680
    aput-object v13, v6, v18

    .line 681
    .line 682
    aput-object v21, v6, v5

    .line 683
    .line 684
    const v8, 0x7f03008c

    .line 685
    .line 686
    .line 687
    invoke-static {v8, v6, v4}, Lido;->a(I[Lidc;Lwys;)V

    .line 688
    .line 689
    .line 690
    sget-object v6, Loaq;->a:Lomh;

    .line 691
    .line 692
    invoke-static {}, Loap;->a()Loam;

    .line 693
    .line 694
    .line 695
    move-result-object v6

    .line 696
    sget-object v8, Loam;->b:Loam;

    .line 697
    .line 698
    if-eq v6, v8, :cond_5

    .line 699
    .line 700
    new-array v6, v5, [Lidc;

    .line 701
    .line 702
    sget-object v8, Lido;->k:Lidk;

    .line 703
    .line 704
    aput-object v8, v6, v18

    .line 705
    .line 706
    const v13, 0x7f0300c0

    .line 707
    .line 708
    .line 709
    invoke-static {v13, v6, v4}, Lido;->a(I[Lidc;Lwys;)V

    .line 710
    .line 711
    .line 712
    const/4 v6, 0x2

    .line 713
    new-array v13, v6, [Lidc;

    .line 714
    .line 715
    aput-object v8, v13, v18

    .line 716
    .line 717
    aput-object v21, v13, v5

    .line 718
    .line 719
    const v8, 0x7f0300bf

    .line 720
    .line 721
    .line 722
    invoke-static {v8, v13, v4}, Lido;->a(I[Lidc;Lwys;)V

    .line 723
    .line 724
    .line 725
    new-array v8, v5, [Lidc;

    .line 726
    .line 727
    sget-object v13, Lido;->l:Lidk;

    .line 728
    .line 729
    aput-object v13, v8, v18

    .line 730
    .line 731
    move/from16 v20, v5

    .line 732
    .line 733
    const v5, 0x7f030092

    .line 734
    .line 735
    .line 736
    invoke-static {v5, v8, v4}, Lido;->a(I[Lidc;Lwys;)V

    .line 737
    .line 738
    .line 739
    new-array v5, v6, [Lidc;

    .line 740
    .line 741
    aput-object v13, v5, v18

    .line 742
    .line 743
    aput-object v21, v5, v20

    .line 744
    .line 745
    const v8, 0x7f030091

    .line 746
    .line 747
    .line 748
    invoke-static {v8, v5, v4}, Lido;->a(I[Lidc;Lwys;)V

    .line 749
    .line 750
    .line 751
    move/from16 v5, v20

    .line 752
    .line 753
    new-array v8, v5, [Lidc;

    .line 754
    .line 755
    aput-object v7, v8, v18

    .line 756
    .line 757
    const v13, 0x7f030086

    .line 758
    .line 759
    .line 760
    invoke-static {v13, v8, v4}, Lido;->a(I[Lidc;Lwys;)V

    .line 761
    .line 762
    .line 763
    new-array v8, v6, [Lidc;

    .line 764
    .line 765
    aput-object v7, v8, v18

    .line 766
    .line 767
    aput-object v21, v8, v5

    .line 768
    .line 769
    const v7, 0x7f030085

    .line 770
    .line 771
    .line 772
    invoke-static {v7, v8, v4}, Lido;->a(I[Lidc;Lwys;)V

    .line 773
    .line 774
    .line 775
    new-array v7, v5, [Lidc;

    .line 776
    .line 777
    aput-object v10, v7, v18

    .line 778
    .line 779
    const v8, 0x7f0300d7

    .line 780
    .line 781
    .line 782
    invoke-static {v8, v7, v4}, Lido;->a(I[Lidc;Lwys;)V

    .line 783
    .line 784
    .line 785
    new-array v7, v6, [Lidc;

    .line 786
    .line 787
    aput-object v10, v7, v18

    .line 788
    .line 789
    aput-object v21, v7, v5

    .line 790
    .line 791
    const v8, 0x7f0300d3

    .line 792
    .line 793
    .line 794
    invoke-static {v8, v7, v4}, Lido;->a(I[Lidc;Lwys;)V

    .line 795
    .line 796
    .line 797
    new-array v7, v5, [Lidc;

    .line 798
    .line 799
    aput-object v11, v7, v18

    .line 800
    .line 801
    const v8, 0x7f030088

    .line 802
    .line 803
    .line 804
    invoke-static {v8, v7, v4}, Lido;->a(I[Lidc;Lwys;)V

    .line 805
    .line 806
    .line 807
    new-array v7, v6, [Lidc;

    .line 808
    .line 809
    aput-object v11, v7, v18

    .line 810
    .line 811
    aput-object v21, v7, v5

    .line 812
    .line 813
    const v8, 0x7f030087

    .line 814
    .line 815
    .line 816
    invoke-static {v8, v7, v4}, Lido;->a(I[Lidc;Lwys;)V

    .line 817
    .line 818
    .line 819
    new-array v7, v5, [Lidc;

    .line 820
    .line 821
    sget-object v8, Lido;->p:Lidk;

    .line 822
    .line 823
    aput-object v8, v7, v18

    .line 824
    .line 825
    const v10, 0x7f030073

    .line 826
    .line 827
    .line 828
    invoke-static {v10, v7, v4}, Lido;->a(I[Lidc;Lwys;)V

    .line 829
    .line 830
    .line 831
    new-array v7, v6, [Lidc;

    .line 832
    .line 833
    aput-object v8, v7, v18

    .line 834
    .line 835
    aput-object v21, v7, v5

    .line 836
    .line 837
    const v8, 0x7f030072

    .line 838
    .line 839
    .line 840
    invoke-static {v8, v7, v4}, Lido;->a(I[Lidc;Lwys;)V

    .line 841
    .line 842
    .line 843
    new-array v7, v5, [Lidc;

    .line 844
    .line 845
    sget-object v8, Lido;->q:Lidk;

    .line 846
    .line 847
    aput-object v8, v7, v18

    .line 848
    .line 849
    const v10, 0x7f030089

    .line 850
    .line 851
    .line 852
    invoke-static {v10, v7, v4}, Lido;->a(I[Lidc;Lwys;)V

    .line 853
    .line 854
    .line 855
    new-array v7, v6, [Lidc;

    .line 856
    .line 857
    aput-object v8, v7, v18

    .line 858
    .line 859
    aput-object v21, v7, v5

    .line 860
    .line 861
    const v6, 0x7f03008a

    .line 862
    .line 863
    .line 864
    invoke-static {v6, v7, v4}, Lido;->a(I[Lidc;Lwys;)V

    .line 865
    .line 866
    .line 867
    :cond_5
    :goto_4
    const v6, 0x7f0300ce

    .line 868
    .line 869
    .line 870
    move/from16 v7, v18

    .line 871
    .line 872
    new-array v8, v7, [Lidc;

    .line 873
    .line 874
    invoke-static {v6, v8, v4}, Lido;->a(I[Lidc;Lwys;)V

    .line 875
    .line 876
    .line 877
    new-array v6, v5, [Lidc;

    .line 878
    .line 879
    aput-object v21, v6, v7

    .line 880
    .line 881
    const v8, 0x7f0300cd

    .line 882
    .line 883
    .line 884
    invoke-static {v8, v6, v4}, Lido;->a(I[Lidc;Lwys;)V

    .line 885
    .line 886
    .line 887
    new-array v6, v5, [Lidc;

    .line 888
    .line 889
    sget-object v8, Lido;->j:Lidk;

    .line 890
    .line 891
    aput-object v8, v6, v7

    .line 892
    .line 893
    const v10, 0x7f0300cc

    .line 894
    .line 895
    .line 896
    invoke-static {v10, v6, v4}, Lido;->a(I[Lidc;Lwys;)V

    .line 897
    .line 898
    .line 899
    const/4 v6, 0x2

    .line 900
    new-array v10, v6, [Lidc;

    .line 901
    .line 902
    aput-object v8, v10, v7

    .line 903
    .line 904
    aput-object v21, v10, v5

    .line 905
    .line 906
    const v8, 0x7f0300cb

    .line 907
    .line 908
    .line 909
    invoke-static {v8, v10, v4}, Lido;->a(I[Lidc;Lwys;)V

    .line 910
    .line 911
    .line 912
    new-array v8, v5, [Lidc;

    .line 913
    .line 914
    sget-object v10, Lido;->i:Lidk;

    .line 915
    .line 916
    aput-object v10, v8, v7

    .line 917
    .line 918
    const v11, 0x7f0300ca

    .line 919
    .line 920
    .line 921
    invoke-static {v11, v8, v4}, Lido;->a(I[Lidc;Lwys;)V

    .line 922
    .line 923
    .line 924
    new-array v8, v6, [Lidc;

    .line 925
    .line 926
    aput-object v10, v8, v7

    .line 927
    .line 928
    aput-object v21, v8, v5

    .line 929
    .line 930
    const v10, 0x7f0300c9

    .line 931
    .line 932
    .line 933
    invoke-static {v10, v8, v4}, Lido;->a(I[Lidc;Lwys;)V

    .line 934
    .line 935
    .line 936
    new-array v8, v5, [Lidc;

    .line 937
    .line 938
    sget-object v10, Lido;->h:Lidk;

    .line 939
    .line 940
    aput-object v10, v8, v7

    .line 941
    .line 942
    const v11, 0x7f0300c8

    .line 943
    .line 944
    .line 945
    invoke-static {v11, v8, v4}, Lido;->a(I[Lidc;Lwys;)V

    .line 946
    .line 947
    .line 948
    new-array v8, v6, [Lidc;

    .line 949
    .line 950
    aput-object v10, v8, v7

    .line 951
    .line 952
    aput-object v21, v8, v5

    .line 953
    .line 954
    const v10, 0x7f0300c7

    .line 955
    .line 956
    .line 957
    invoke-static {v10, v8, v4}, Lido;->a(I[Lidc;Lwys;)V

    .line 958
    .line 959
    .line 960
    new-array v8, v5, [Lidc;

    .line 961
    .line 962
    sget-object v10, Lido;->g:Lidk;

    .line 963
    .line 964
    aput-object v10, v8, v7

    .line 965
    .line 966
    const v11, 0x7f0300c6

    .line 967
    .line 968
    .line 969
    invoke-static {v11, v8, v4}, Lido;->a(I[Lidc;Lwys;)V

    .line 970
    .line 971
    .line 972
    new-array v8, v6, [Lidc;

    .line 973
    .line 974
    aput-object v10, v8, v7

    .line 975
    .line 976
    aput-object v21, v8, v5

    .line 977
    .line 978
    const v6, 0x7f0300c5

    .line 979
    .line 980
    .line 981
    invoke-static {v6, v8, v4}, Lido;->a(I[Lidc;Lwys;)V

    .line 982
    .line 983
    .line 984
    new-array v6, v5, [Lidc;

    .line 985
    .line 986
    sget-object v8, Lido;->A:Lidk;

    .line 987
    .line 988
    aput-object v8, v6, v7

    .line 989
    .line 990
    const v8, 0x7f03005d

    .line 991
    .line 992
    .line 993
    invoke-static {v8, v6, v4}, Lido;->a(I[Lidc;Lwys;)V

    .line 994
    .line 995
    .line 996
    const/4 v6, 0x4

    .line 997
    new-array v8, v6, [Lidc;

    .line 998
    .line 999
    sget-object v6, Lido;->z:Lidk;

    .line 1000
    .line 1001
    aput-object v6, v8, v7

    .line 1002
    .line 1003
    sget-object v6, Lido;->B:Lidk;

    .line 1004
    .line 1005
    aput-object v6, v8, v5

    .line 1006
    .line 1007
    sget-object v6, Lido;->C:Lidk;

    .line 1008
    .line 1009
    const/16 v19, 0x2

    .line 1010
    .line 1011
    aput-object v6, v8, v19

    .line 1012
    .line 1013
    sget-object v6, Lido;->c:Lidk;

    .line 1014
    .line 1015
    aput-object v6, v8, v17

    .line 1016
    .line 1017
    const v7, 0x7f03005e

    .line 1018
    .line 1019
    .line 1020
    invoke-static {v7, v8, v4}, Lido;->a(I[Lidc;Lwys;)V

    .line 1021
    .line 1022
    .line 1023
    new-array v7, v5, [Lidc;

    .line 1024
    .line 1025
    sget-object v8, Lido;->a:Lidk;

    .line 1026
    .line 1027
    new-instance v10, Licz;

    .line 1028
    .line 1029
    invoke-direct {v10, v8}, Licz;-><init>(Lidc;)V

    .line 1030
    .line 1031
    .line 1032
    const/16 v18, 0x0

    .line 1033
    .line 1034
    aput-object v10, v7, v18

    .line 1035
    .line 1036
    const v10, 0x7f03007f

    .line 1037
    .line 1038
    .line 1039
    invoke-static {v10, v7, v4}, Lido;->a(I[Lidc;Lwys;)V

    .line 1040
    .line 1041
    .line 1042
    new-array v7, v5, [Lidc;

    .line 1043
    .line 1044
    aput-object v8, v7, v18

    .line 1045
    .line 1046
    const v8, 0x7f030080

    .line 1047
    .line 1048
    .line 1049
    invoke-static {v8, v7, v4}, Lido;->a(I[Lidc;Lwys;)V

    .line 1050
    .line 1051
    .line 1052
    new-array v7, v5, [Lidc;

    .line 1053
    .line 1054
    sget-object v8, Lido;->V:Lidc;

    .line 1055
    .line 1056
    aput-object v8, v7, v18

    .line 1057
    .line 1058
    const v10, 0x7f03009a

    .line 1059
    .line 1060
    .line 1061
    invoke-static {v10, v7, v4}, Lido;->a(I[Lidc;Lwys;)V

    .line 1062
    .line 1063
    .line 1064
    const/4 v7, 0x2

    .line 1065
    new-array v10, v7, [Lidc;

    .line 1066
    .line 1067
    aput-object v8, v10, v18

    .line 1068
    .line 1069
    aput-object v21, v10, v5

    .line 1070
    .line 1071
    const v7, 0x7f030099

    .line 1072
    .line 1073
    .line 1074
    invoke-static {v7, v10, v4}, Lido;->a(I[Lidc;Lwys;)V

    .line 1075
    .line 1076
    .line 1077
    new-array v7, v5, [Lidc;

    .line 1078
    .line 1079
    sget-object v10, Lido;->u:Lidk;

    .line 1080
    .line 1081
    aput-object v10, v7, v18

    .line 1082
    .line 1083
    const v11, 0x7f030096

    .line 1084
    .line 1085
    .line 1086
    invoke-static {v11, v7, v4}, Lido;->a(I[Lidc;Lwys;)V

    .line 1087
    .line 1088
    .line 1089
    invoke-static {}, Lidq;->a()Lycq;

    .line 1090
    .line 1091
    .line 1092
    move-result-object v7

    .line 1093
    const v11, 0x7f030095

    .line 1094
    .line 1095
    .line 1096
    invoke-static {v11}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 1097
    .line 1098
    .line 1099
    move-result-object v11

    .line 1100
    new-array v13, v5, [Ljava/lang/Integer;

    .line 1101
    .line 1102
    aput-object v11, v13, v18

    .line 1103
    .line 1104
    invoke-virtual {v7, v13}, Lycq;->l([Ljava/lang/Integer;)V

    .line 1105
    .line 1106
    .line 1107
    new-array v11, v5, [Lrxb;

    .line 1108
    .line 1109
    sget-object v13, Lrxb;->w:Lrxb;

    .line 1110
    .line 1111
    aput-object v13, v11, v18

    .line 1112
    .line 1113
    invoke-virtual {v7, v11}, Lycq;->j([Lrxb;)V

    .line 1114
    .line 1115
    .line 1116
    const/4 v11, 0x2

    .line 1117
    new-array v13, v11, [Lidc;

    .line 1118
    .line 1119
    aput-object v10, v13, v18

    .line 1120
    .line 1121
    move/from16 v20, v5

    .line 1122
    .line 1123
    new-array v5, v11, [Lidc;

    .line 1124
    .line 1125
    aput-object v12, v5, v18

    .line 1126
    .line 1127
    sget-object v11, Lido;->r:Lidk;

    .line 1128
    .line 1129
    aput-object v11, v5, v20

    .line 1130
    .line 1131
    new-instance v11, Lgdd;

    .line 1132
    .line 1133
    move-object/from16 v22, v6

    .line 1134
    .line 1135
    const/16 v6, 0x8

    .line 1136
    .line 1137
    invoke-direct {v11, v6}, Lgdd;-><init>(I)V

    .line 1138
    .line 1139
    .line 1140
    new-instance v6, Lidb;

    .line 1141
    .line 1142
    invoke-direct {v6, v11, v5}, Lidb;-><init>(Ljava/util/function/Predicate;[Lidc;)V

    .line 1143
    .line 1144
    .line 1145
    aput-object v6, v13, v20

    .line 1146
    .line 1147
    new-instance v5, Lgdd;

    .line 1148
    .line 1149
    const/4 v6, 0x7

    .line 1150
    invoke-direct {v5, v6}, Lgdd;-><init>(I)V

    .line 1151
    .line 1152
    .line 1153
    new-instance v6, Lidb;

    .line 1154
    .line 1155
    invoke-direct {v6, v5, v13}, Lidb;-><init>(Ljava/util/function/Predicate;[Lidc;)V

    .line 1156
    .line 1157
    .line 1158
    invoke-virtual {v7, v6}, Lycq;->i(Lidc;)V

    .line 1159
    .line 1160
    .line 1161
    invoke-virtual {v7}, Lycq;->h()Lidq;

    .line 1162
    .line 1163
    .line 1164
    move-result-object v5

    .line 1165
    invoke-virtual {v4, v5}, Lwys;->h(Ljava/lang/Object;)V

    .line 1166
    .line 1167
    .line 1168
    const/4 v6, 0x2

    .line 1169
    new-array v5, v6, [Lidc;

    .line 1170
    .line 1171
    const/16 v18, 0x0

    .line 1172
    .line 1173
    aput-object v14, v5, v18

    .line 1174
    .line 1175
    new-instance v6, Licz;

    .line 1176
    .line 1177
    invoke-direct {v6, v8}, Licz;-><init>(Lidc;)V

    .line 1178
    .line 1179
    .line 1180
    const/4 v7, 0x1

    .line 1181
    aput-object v6, v5, v7

    .line 1182
    .line 1183
    const v6, 0x7f030061

    .line 1184
    .line 1185
    .line 1186
    invoke-static {v6, v5, v4}, Lido;->a(I[Lidc;Lwys;)V

    .line 1187
    .line 1188
    .line 1189
    move/from16 v5, v17

    .line 1190
    .line 1191
    new-array v6, v5, [Lidc;

    .line 1192
    .line 1193
    aput-object v14, v6, v18

    .line 1194
    .line 1195
    aput-object v21, v6, v7

    .line 1196
    .line 1197
    new-instance v5, Licz;

    .line 1198
    .line 1199
    invoke-direct {v5, v8}, Licz;-><init>(Lidc;)V

    .line 1200
    .line 1201
    .line 1202
    const/4 v11, 0x2

    .line 1203
    aput-object v5, v6, v11

    .line 1204
    .line 1205
    const v5, 0x7f030062

    .line 1206
    .line 1207
    .line 1208
    invoke-static {v5, v6, v4}, Lido;->a(I[Lidc;Lwys;)V

    .line 1209
    .line 1210
    .line 1211
    new-array v5, v7, [Lidc;

    .line 1212
    .line 1213
    aput-object v15, v5, v18

    .line 1214
    .line 1215
    const v6, 0x7f030064

    .line 1216
    .line 1217
    .line 1218
    invoke-static {v6, v5, v4}, Lido;->a(I[Lidc;Lwys;)V

    .line 1219
    .line 1220
    .line 1221
    new-array v5, v11, [Lidc;

    .line 1222
    .line 1223
    aput-object v15, v5, v18

    .line 1224
    .line 1225
    aput-object v21, v5, v7

    .line 1226
    .line 1227
    const v6, 0x7f030063

    .line 1228
    .line 1229
    .line 1230
    invoke-static {v6, v5, v4}, Lido;->a(I[Lidc;Lwys;)V

    .line 1231
    .line 1232
    .line 1233
    new-array v5, v11, [Lidc;

    .line 1234
    .line 1235
    aput-object v14, v5, v18

    .line 1236
    .line 1237
    aput-object v8, v5, v7

    .line 1238
    .line 1239
    const v6, 0x7f030098

    .line 1240
    .line 1241
    .line 1242
    invoke-static {v6, v5, v4}, Lido;->a(I[Lidc;Lwys;)V

    .line 1243
    .line 1244
    .line 1245
    const/4 v5, 0x3

    .line 1246
    new-array v6, v5, [Lidc;

    .line 1247
    .line 1248
    sget-object v5, Lido;->x:Lidk;

    .line 1249
    .line 1250
    aput-object v5, v6, v18

    .line 1251
    .line 1252
    aput-object v21, v6, v7

    .line 1253
    .line 1254
    sget-object v8, Lido;->d:Lidk;

    .line 1255
    .line 1256
    aput-object v8, v6, v11

    .line 1257
    .line 1258
    const v8, 0x7f0300c2

    .line 1259
    .line 1260
    .line 1261
    invoke-static {v8, v6, v4}, Lido;->a(I[Lidc;Lwys;)V

    .line 1262
    .line 1263
    .line 1264
    new-array v6, v11, [Lidc;

    .line 1265
    .line 1266
    aput-object v5, v6, v18

    .line 1267
    .line 1268
    new-array v5, v11, [Lidc;

    .line 1269
    .line 1270
    aput-object v12, v5, v18

    .line 1271
    .line 1272
    sget-object v8, Lido;->f:Lidk;

    .line 1273
    .line 1274
    aput-object v8, v5, v7

    .line 1275
    .line 1276
    new-instance v8, Lgdd;

    .line 1277
    .line 1278
    const/16 v13, 0x8

    .line 1279
    .line 1280
    invoke-direct {v8, v13}, Lgdd;-><init>(I)V

    .line 1281
    .line 1282
    .line 1283
    new-instance v13, Lidb;

    .line 1284
    .line 1285
    invoke-direct {v13, v8, v5}, Lidb;-><init>(Ljava/util/function/Predicate;[Lidc;)V

    .line 1286
    .line 1287
    .line 1288
    aput-object v13, v6, v7

    .line 1289
    .line 1290
    const v5, 0x7f0300c1

    .line 1291
    .line 1292
    .line 1293
    invoke-static {v5, v6, v4}, Lido;->a(I[Lidc;Lwys;)V

    .line 1294
    .line 1295
    .line 1296
    new-array v5, v11, [Lidc;

    .line 1297
    .line 1298
    sget-object v6, Lido;->F:Lidk;

    .line 1299
    .line 1300
    const/16 v18, 0x0

    .line 1301
    .line 1302
    aput-object v6, v5, v18

    .line 1303
    .line 1304
    const/4 v6, 0x4

    .line 1305
    new-array v6, v6, [Lidc;

    .line 1306
    .line 1307
    new-instance v8, Licz;

    .line 1308
    .line 1309
    invoke-direct {v8, v12}, Licz;-><init>(Lidc;)V

    .line 1310
    .line 1311
    .line 1312
    aput-object v8, v6, v18

    .line 1313
    .line 1314
    aput-object v14, v6, v7

    .line 1315
    .line 1316
    aput-object v15, v6, v11

    .line 1317
    .line 1318
    const/16 v17, 0x3

    .line 1319
    .line 1320
    aput-object v10, v6, v17

    .line 1321
    .line 1322
    new-instance v8, Lgdd;

    .line 1323
    .line 1324
    const/16 v13, 0x8

    .line 1325
    .line 1326
    invoke-direct {v8, v13}, Lgdd;-><init>(I)V

    .line 1327
    .line 1328
    .line 1329
    new-instance v10, Lidb;

    .line 1330
    .line 1331
    invoke-direct {v10, v8, v6}, Lidb;-><init>(Ljava/util/function/Predicate;[Lidc;)V

    .line 1332
    .line 1333
    .line 1334
    aput-object v10, v5, v7

    .line 1335
    .line 1336
    const v6, 0x7f150284

    .line 1337
    .line 1338
    .line 1339
    invoke-static {v6, v5, v4}, Lido;->a(I[Lidc;Lwys;)V

    .line 1340
    .line 1341
    .line 1342
    const v5, 0x7f150790

    .line 1343
    .line 1344
    .line 1345
    const/4 v6, 0x0

    .line 1346
    new-array v8, v6, [Lidc;

    .line 1347
    .line 1348
    invoke-static {v5, v8, v4}, Lido;->a(I[Lidc;Lwys;)V

    .line 1349
    .line 1350
    .line 1351
    sget-object v5, Lido;->H:Lidk;

    .line 1352
    .line 1353
    invoke-static {}, Lidq;->a()Lycq;

    .line 1354
    .line 1355
    .line 1356
    move-result-object v8

    .line 1357
    invoke-virtual {v8, v5}, Lycq;->i(Lidc;)V

    .line 1358
    .line 1359
    .line 1360
    invoke-virtual {v8}, Lycq;->h()Lidq;

    .line 1361
    .line 1362
    .line 1363
    move-result-object v5

    .line 1364
    invoke-virtual {v4, v5}, Lwys;->h(Ljava/lang/Object;)V

    .line 1365
    .line 1366
    .line 1367
    new-array v5, v7, [Lidc;

    .line 1368
    .line 1369
    sget-object v8, Lido;->M:Lidk;

    .line 1370
    .line 1371
    aput-object v8, v5, v6

    .line 1372
    .line 1373
    const v8, 0x7f150513

    .line 1374
    .line 1375
    .line 1376
    invoke-static {v8, v5, v4}, Lido;->a(I[Lidc;Lwys;)V

    .line 1377
    .line 1378
    .line 1379
    new-array v5, v7, [Lidc;

    .line 1380
    .line 1381
    sget-object v8, Lido;->N:Lidk;

    .line 1382
    .line 1383
    aput-object v8, v5, v6

    .line 1384
    .line 1385
    const v8, 0x7f030005

    .line 1386
    .line 1387
    .line 1388
    invoke-static {v8, v5, v4}, Lido;->a(I[Lidc;Lwys;)V

    .line 1389
    .line 1390
    .line 1391
    new-array v5, v7, [Lidc;

    .line 1392
    .line 1393
    sget-object v8, Lido;->O:Lidk;

    .line 1394
    .line 1395
    aput-object v8, v5, v6

    .line 1396
    .line 1397
    const v8, 0x7f030004

    .line 1398
    .line 1399
    .line 1400
    invoke-static {v8, v5, v4}, Lido;->a(I[Lidc;Lwys;)V

    .line 1401
    .line 1402
    .line 1403
    new-array v5, v7, [Lidc;

    .line 1404
    .line 1405
    sget-object v8, Lido;->P:Lidk;

    .line 1406
    .line 1407
    aput-object v8, v5, v6

    .line 1408
    .line 1409
    const v8, 0x7f030003

    .line 1410
    .line 1411
    .line 1412
    invoke-static {v8, v5, v4}, Lido;->a(I[Lidc;Lwys;)V

    .line 1413
    .line 1414
    .line 1415
    new-array v5, v7, [Lidc;

    .line 1416
    .line 1417
    aput-object v9, v5, v6

    .line 1418
    .line 1419
    const v8, 0x7f0300bb

    .line 1420
    .line 1421
    .line 1422
    invoke-static {v8, v5, v4}, Lido;->a(I[Lidc;Lwys;)V

    .line 1423
    .line 1424
    .line 1425
    const/4 v8, 0x2

    .line 1426
    new-array v5, v8, [Lidc;

    .line 1427
    .line 1428
    aput-object v21, v5, v6

    .line 1429
    .line 1430
    aput-object v9, v5, v7

    .line 1431
    .line 1432
    const v10, 0x7f150541

    .line 1433
    .line 1434
    .line 1435
    invoke-static {v10, v5, v4}, Lido;->a(I[Lidc;Lwys;)V

    .line 1436
    .line 1437
    .line 1438
    new-array v5, v8, [Lidc;

    .line 1439
    .line 1440
    aput-object v22, v5, v6

    .line 1441
    .line 1442
    aput-object v9, v5, v7

    .line 1443
    .line 1444
    const v7, 0x7f150542

    .line 1445
    .line 1446
    .line 1447
    invoke-static {v7, v5, v4}, Lido;->a(I[Lidc;Lwys;)V

    .line 1448
    .line 1449
    .line 1450
    const v5, 0x7f150323

    .line 1451
    .line 1452
    .line 1453
    new-array v7, v6, [Lidc;

    .line 1454
    .line 1455
    invoke-static {v5, v7, v4}, Lido;->a(I[Lidc;Lwys;)V

    .line 1456
    .line 1457
    .line 1458
    sget-object v5, Lido;->G:Lidk;

    .line 1459
    .line 1460
    invoke-static {}, Lidq;->a()Lycq;

    .line 1461
    .line 1462
    .line 1463
    move-result-object v7

    .line 1464
    invoke-virtual {v7, v5}, Lycq;->i(Lidc;)V

    .line 1465
    .line 1466
    .line 1467
    invoke-virtual {v7}, Lycq;->h()Lidq;

    .line 1468
    .line 1469
    .line 1470
    move-result-object v7

    .line 1471
    invoke-virtual {v4, v7}, Lwys;->h(Ljava/lang/Object;)V

    .line 1472
    .line 1473
    .line 1474
    const/4 v8, 0x2

    .line 1475
    new-array v7, v8, [Lidc;

    .line 1476
    .line 1477
    new-instance v9, Licz;

    .line 1478
    .line 1479
    invoke-direct {v9, v5}, Licz;-><init>(Lidc;)V

    .line 1480
    .line 1481
    .line 1482
    aput-object v9, v7, v6

    .line 1483
    .line 1484
    sget-object v9, Lido;->K:Lidk;

    .line 1485
    .line 1486
    const/4 v10, 0x1

    .line 1487
    aput-object v9, v7, v10

    .line 1488
    .line 1489
    const v11, 0x7f1503b5

    .line 1490
    .line 1491
    .line 1492
    invoke-static {v11, v7, v4}, Lido;->a(I[Lidc;Lwys;)V

    .line 1493
    .line 1494
    .line 1495
    invoke-static {v5, v9}, Lccz;->A(Lidc;Lidc;)Lidc;

    .line 1496
    .line 1497
    .line 1498
    move-result-object v5

    .line 1499
    new-array v7, v8, [Lidc;

    .line 1500
    .line 1501
    new-instance v9, Licz;

    .line 1502
    .line 1503
    invoke-direct {v9, v5}, Licz;-><init>(Lidc;)V

    .line 1504
    .line 1505
    .line 1506
    aput-object v9, v7, v6

    .line 1507
    .line 1508
    sget-object v9, Lido;->L:Lidk;

    .line 1509
    .line 1510
    aput-object v9, v7, v10

    .line 1511
    .line 1512
    const v11, 0x7f1503a0

    .line 1513
    .line 1514
    .line 1515
    invoke-static {v11, v7, v4}, Lido;->a(I[Lidc;Lwys;)V

    .line 1516
    .line 1517
    .line 1518
    invoke-static {v5, v9}, Lccz;->A(Lidc;Lidc;)Lidc;

    .line 1519
    .line 1520
    .line 1521
    move-result-object v5

    .line 1522
    new-array v7, v8, [Lidc;

    .line 1523
    .line 1524
    new-instance v9, Licz;

    .line 1525
    .line 1526
    invoke-direct {v9, v5}, Licz;-><init>(Lidc;)V

    .line 1527
    .line 1528
    .line 1529
    aput-object v9, v7, v6

    .line 1530
    .line 1531
    sget-object v9, Lido;->I:Lidk;

    .line 1532
    .line 1533
    aput-object v9, v7, v10

    .line 1534
    .line 1535
    const v11, 0x7f1503b6

    .line 1536
    .line 1537
    .line 1538
    invoke-static {v11, v7, v4}, Lido;->a(I[Lidc;Lwys;)V

    .line 1539
    .line 1540
    .line 1541
    invoke-static {v5, v9}, Lccz;->A(Lidc;Lidc;)Lidc;

    .line 1542
    .line 1543
    .line 1544
    move-result-object v5

    .line 1545
    new-array v7, v8, [Lidc;

    .line 1546
    .line 1547
    new-instance v8, Licz;

    .line 1548
    .line 1549
    invoke-direct {v8, v5}, Licz;-><init>(Lidc;)V

    .line 1550
    .line 1551
    .line 1552
    aput-object v8, v7, v6

    .line 1553
    .line 1554
    sget-object v5, Lido;->J:Lidk;

    .line 1555
    .line 1556
    aput-object v5, v7, v10

    .line 1557
    .line 1558
    const v5, 0x7f1503a1

    .line 1559
    .line 1560
    .line 1561
    invoke-static {v5, v7, v4}, Lido;->a(I[Lidc;Lwys;)V

    .line 1562
    .line 1563
    .line 1564
    invoke-static {}, Lpvs;->values()[Lpvs;

    .line 1565
    .line 1566
    .line 1567
    move-result-object v5

    .line 1568
    array-length v6, v5

    .line 1569
    const/4 v7, 0x0

    .line 1570
    :goto_5
    if-ge v7, v6, :cond_7

    .line 1571
    .line 1572
    aget-object v8, v5, v7

    .line 1573
    .line 1574
    invoke-static {}, Lidq;->a()Lycq;

    .line 1575
    .line 1576
    .line 1577
    move-result-object v9

    .line 1578
    iget v11, v8, Lpvs;->o:I

    .line 1579
    .line 1580
    invoke-static {v11}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 1581
    .line 1582
    .line 1583
    move-result-object v11

    .line 1584
    new-array v12, v10, [Ljava/lang/Integer;

    .line 1585
    .line 1586
    const/16 v18, 0x0

    .line 1587
    .line 1588
    aput-object v11, v12, v18

    .line 1589
    .line 1590
    invoke-virtual {v9, v12}, Lycq;->l([Ljava/lang/Integer;)V

    .line 1591
    .line 1592
    .line 1593
    iget-object v11, v8, Lpvs;->p:Lrxb;

    .line 1594
    .line 1595
    if-eqz v11, :cond_6

    .line 1596
    .line 1597
    new-array v12, v10, [Lrxb;

    .line 1598
    .line 1599
    aput-object v11, v12, v18

    .line 1600
    .line 1601
    invoke-virtual {v9, v12}, Lycq;->j([Lrxb;)V

    .line 1602
    .line 1603
    .line 1604
    :cond_6
    new-instance v10, Lidj;

    .line 1605
    .line 1606
    invoke-direct {v10}, Ljava/lang/Object;-><init>()V

    .line 1607
    .line 1608
    .line 1609
    sget-object v11, Lidh;->h:Lidh;

    .line 1610
    .line 1611
    iput-object v11, v10, Lidj;->a:Lidh;

    .line 1612
    .line 1613
    new-instance v11, Lglg;

    .line 1614
    .line 1615
    const/4 v12, 0x5

    .line 1616
    invoke-direct {v11, v8, v12}, Lglg;-><init>(Ljava/lang/Object;I)V

    .line 1617
    .line 1618
    .line 1619
    iput-object v11, v10, Lidj;->b:Ljava/util/function/Predicate;

    .line 1620
    .line 1621
    invoke-virtual {v10}, Lidj;->a()Lidk;

    .line 1622
    .line 1623
    .line 1624
    move-result-object v8

    .line 1625
    invoke-virtual {v9, v8}, Lycq;->i(Lidc;)V

    .line 1626
    .line 1627
    .line 1628
    invoke-virtual {v9}, Lycq;->h()Lidq;

    .line 1629
    .line 1630
    .line 1631
    move-result-object v8

    .line 1632
    invoke-virtual {v4, v8}, Lwys;->h(Ljava/lang/Object;)V

    .line 1633
    .line 1634
    .line 1635
    add-int/lit8 v7, v7, 0x1

    .line 1636
    .line 1637
    const/4 v10, 0x1

    .line 1638
    goto :goto_5

    .line 1639
    :cond_7
    move v7, v10

    .line 1640
    new-array v5, v7, [Lidc;

    .line 1641
    .line 1642
    sget-object v6, Lido;->Q:Lidk;

    .line 1643
    .line 1644
    const/16 v18, 0x0

    .line 1645
    .line 1646
    aput-object v6, v5, v18

    .line 1647
    .line 1648
    const v6, 0x7f030002

    .line 1649
    .line 1650
    .line 1651
    invoke-static {v6, v5, v4}, Lido;->a(I[Lidc;Lwys;)V

    .line 1652
    .line 1653
    .line 1654
    new-array v5, v7, [Lidc;

    .line 1655
    .line 1656
    sget-object v6, Lido;->E:Lidk;

    .line 1657
    .line 1658
    aput-object v6, v5, v18

    .line 1659
    .line 1660
    const v6, 0x7f150276

    .line 1661
    .line 1662
    .line 1663
    invoke-static {v6, v5, v4}, Lido;->a(I[Lidc;Lwys;)V

    .line 1664
    .line 1665
    .line 1666
    new-array v5, v7, [Lidc;

    .line 1667
    .line 1668
    sget-object v6, Lido;->W:Lidk;

    .line 1669
    .line 1670
    aput-object v6, v5, v18

    .line 1671
    .line 1672
    const v6, 0x7f030009

    .line 1673
    .line 1674
    .line 1675
    invoke-static {v6, v5, v4}, Lido;->a(I[Lidc;Lwys;)V

    .line 1676
    .line 1677
    .line 1678
    const/4 v5, 0x3

    .line 1679
    new-array v6, v5, [Lidc;

    .line 1680
    .line 1681
    aput-object v15, v6, v18

    .line 1682
    .line 1683
    sget-object v8, Lido;->Y:Lidk;

    .line 1684
    .line 1685
    aput-object v8, v6, v7

    .line 1686
    .line 1687
    sget-object v9, Lido;->X:Lidk;

    .line 1688
    .line 1689
    new-instance v10, Licz;

    .line 1690
    .line 1691
    invoke-direct {v10, v9}, Licz;-><init>(Lidc;)V

    .line 1692
    .line 1693
    .line 1694
    const/4 v11, 0x2

    .line 1695
    aput-object v10, v6, v11

    .line 1696
    .line 1697
    const v10, 0x7f1502e1

    .line 1698
    .line 1699
    .line 1700
    invoke-static {v10, v6, v4}, Lido;->a(I[Lidc;Lwys;)V

    .line 1701
    .line 1702
    .line 1703
    new-array v5, v5, [Lidc;

    .line 1704
    .line 1705
    aput-object v15, v5, v18

    .line 1706
    .line 1707
    aput-object v8, v5, v7

    .line 1708
    .line 1709
    aput-object v9, v5, v11

    .line 1710
    .line 1711
    const v6, 0x7f1502e4

    .line 1712
    .line 1713
    .line 1714
    invoke-static {v6, v5, v4}, Lido;->a(I[Lidc;Lwys;)V

    .line 1715
    .line 1716
    .line 1717
    new-array v5, v11, [Lidc;

    .line 1718
    .line 1719
    aput-object v15, v5, v18

    .line 1720
    .line 1721
    sget-object v6, Lido;->Z:Lidk;

    .line 1722
    .line 1723
    aput-object v6, v5, v7

    .line 1724
    .line 1725
    const v6, 0x7f1502e2

    .line 1726
    .line 1727
    .line 1728
    invoke-static {v6, v5, v4}, Lido;->a(I[Lidc;Lwys;)V

    .line 1729
    .line 1730
    .line 1731
    new-array v5, v11, [Lidc;

    .line 1732
    .line 1733
    aput-object v15, v5, v18

    .line 1734
    .line 1735
    sget-object v6, Lido;->aa:Lidk;

    .line 1736
    .line 1737
    aput-object v6, v5, v7

    .line 1738
    .line 1739
    const v6, 0x7f1502e3

    .line 1740
    .line 1741
    .line 1742
    invoke-static {v6, v5, v4}, Lido;->a(I[Lidc;Lwys;)V

    .line 1743
    .line 1744
    .line 1745
    invoke-virtual {v4}, Lwys;->g()Lwyx;

    .line 1746
    .line 1747
    .line 1748
    move-result-object v4

    .line 1749
    new-instance v5, Ljava/util/EnumMap;

    .line 1750
    .line 1751
    const-class v6, Lidh;

    .line 1752
    .line 1753
    invoke-direct {v5, v6}, Ljava/util/EnumMap;-><init>(Ljava/lang/Class;)V

    .line 1754
    .line 1755
    .line 1756
    new-instance v6, Lsqn;

    .line 1757
    .line 1758
    invoke-direct {v6, v0, v5, v7}, Lsqn;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 1759
    .line 1760
    .line 1761
    new-instance v5, Ljava/util/ArrayList;

    .line 1762
    .line 1763
    invoke-direct {v5}, Ljava/util/ArrayList;-><init>()V

    .line 1764
    .line 1765
    .line 1766
    new-instance v7, Ljava/util/HashSet;

    .line 1767
    .line 1768
    invoke-direct {v7}, Ljava/util/HashSet;-><init>()V

    .line 1769
    .line 1770
    .line 1771
    const/4 v8, 0x0

    .line 1772
    invoke-virtual {v4, v8}, Lwyx;->E(I)Lxfp;

    .line 1773
    .line 1774
    .line 1775
    move-result-object v4

    .line 1776
    :goto_6
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 1777
    .line 1778
    .line 1779
    move-result v8

    .line 1780
    if-eqz v8, :cond_9

    .line 1781
    .line 1782
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 1783
    .line 1784
    .line 1785
    move-result-object v8

    .line 1786
    check-cast v8, Lidq;

    .line 1787
    .line 1788
    iget-object v9, v8, Lidq;->c:Lidc;

    .line 1789
    .line 1790
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1791
    .line 1792
    .line 1793
    new-instance v10, Lgbb;

    .line 1794
    .line 1795
    const/16 v12, 0x9

    .line 1796
    .line 1797
    invoke-direct {v10, v5, v12}, Lgbb;-><init>(Ljava/lang/Object;I)V

    .line 1798
    .line 1799
    .line 1800
    invoke-interface {v9, v6, v10}, Lidc;->a(Ljava/util/function/Function;Ljava/util/function/Consumer;)Z

    .line 1801
    .line 1802
    .line 1803
    move-result v9

    .line 1804
    if-eqz v9, :cond_8

    .line 1805
    .line 1806
    iget-object v9, v8, Lidq;->a:Lwyx;

    .line 1807
    .line 1808
    invoke-virtual {v2, v9}, Lrvq;->c(Ljava/util/List;)V

    .line 1809
    .line 1810
    .line 1811
    invoke-virtual {v2, v5}, Lrvq;->b(Ljava/util/List;)V

    .line 1812
    .line 1813
    .line 1814
    iget-object v8, v8, Lidq;->b:Lwyx;

    .line 1815
    .line 1816
    iget-object v9, v2, Lrvq;->f:Ljava/util/Set;

    .line 1817
    .line 1818
    invoke-interface {v9, v8}, Ljava/util/Set;->addAll(Ljava/util/Collection;)Z

    .line 1819
    .line 1820
    .line 1821
    invoke-interface {v7, v8}, Ljava/util/Set;->addAll(Ljava/util/Collection;)Z

    .line 1822
    .line 1823
    .line 1824
    :cond_8
    invoke-interface {v5}, Ljava/util/List;->clear()V

    .line 1825
    .line 1826
    .line 1827
    goto :goto_6

    .line 1828
    :cond_9
    invoke-interface {v7}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 1829
    .line 1830
    .line 1831
    move-result-object v4

    .line 1832
    :goto_7
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 1833
    .line 1834
    .line 1835
    move-result v5

    .line 1836
    if-eqz v5, :cond_a

    .line 1837
    .line 1838
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 1839
    .line 1840
    .line 1841
    move-result-object v5

    .line 1842
    check-cast v5, Lrxb;

    .line 1843
    .line 1844
    invoke-virtual {v5}, Lrxb;->name()Ljava/lang/String;

    .line 1845
    .line 1846
    .line 1847
    move-result-object v5

    .line 1848
    invoke-virtual {v2, v5}, Lrvq;->a(Ljava/lang/String;)V

    .line 1849
    .line 1850
    .line 1851
    goto :goto_7

    .line 1852
    :cond_a
    invoke-static {v1, v7}, Lrvl;->k(Landroid/content/Context;Ljava/util/Set;)Ljava/util/Set;

    .line 1853
    .line 1854
    .line 1855
    move-result-object v4

    .line 1856
    invoke-interface {v4}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 1857
    .line 1858
    .line 1859
    move-result-object v4

    .line 1860
    :goto_8
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 1861
    .line 1862
    .line 1863
    move-result v5

    .line 1864
    if-eqz v5, :cond_b

    .line 1865
    .line 1866
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 1867
    .line 1868
    .line 1869
    move-result-object v5

    .line 1870
    check-cast v5, Lrwl;

    .line 1871
    .line 1872
    invoke-virtual {v5}, Lrwl;->name()Ljava/lang/String;

    .line 1873
    .line 1874
    .line 1875
    move-result-object v5

    .line 1876
    invoke-virtual {v2, v5}, Lrvq;->a(Ljava/lang/String;)V

    .line 1877
    .line 1878
    .line 1879
    goto :goto_8

    .line 1880
    :cond_b
    iget v4, v0, Lidi;->i:I

    .line 1881
    .line 1882
    invoke-static {v1}, Licy;->a(Landroid/content/Context;)F

    .line 1883
    .line 1884
    .line 1885
    move-result v1

    .line 1886
    sget-object v5, Lide;->a:Lxhg;

    .line 1887
    .line 1888
    sget-object v5, Loam;->a:Loam;

    .line 1889
    .line 1890
    if-ne v3, v5, :cond_12

    .line 1891
    .line 1892
    const/4 v8, 0x2

    .line 1893
    if-eq v4, v8, :cond_12

    .line 1894
    .line 1895
    invoke-static {v4}, Lpvr;->u(I)Z

    .line 1896
    .line 1897
    .line 1898
    move-result v3

    .line 1899
    if-nez v3, :cond_12

    .line 1900
    .line 1901
    sget-object v3, Lidd;->a:Lomh;

    .line 1902
    .line 1903
    invoke-interface {v3}, Lomh;->g()Ljava/lang/Object;

    .line 1904
    .line 1905
    .line 1906
    move-result-object v3

    .line 1907
    check-cast v3, Ljava/lang/String;

    .line 1908
    .line 1909
    invoke-virtual {v3}, Ljava/lang/String;->isEmpty()Z

    .line 1910
    .line 1911
    .line 1912
    move-result v4

    .line 1913
    const-string v5, "KeyboardHeightThemeHelper.java"

    .line 1914
    .line 1915
    const-string v6, "com/google/android/apps/inputmethod/libs/keyboard/KeyboardHeightThemeHelper"

    .line 1916
    .line 1917
    if-nez v4, :cond_d

    .line 1918
    .line 1919
    sget-object v4, Lide;->b:Lwze;

    .line 1920
    .line 1921
    invoke-virtual {v4, v3}, Lwze;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1922
    .line 1923
    .line 1924
    move-result-object v4

    .line 1925
    check-cast v4, Ljava/lang/Integer;

    .line 1926
    .line 1927
    if-eqz v4, :cond_c

    .line 1928
    .line 1929
    invoke-virtual {v4}, Ljava/lang/Integer;->intValue()I

    .line 1930
    .line 1931
    .line 1932
    move-result v7

    .line 1933
    if-eqz v7, :cond_c

    .line 1934
    .line 1935
    invoke-virtual {v4}, Ljava/lang/Integer;->intValue()I

    .line 1936
    .line 1937
    .line 1938
    move-result v1

    .line 1939
    invoke-static {v2, v3, v1}, Lide;->a(Lrvq;Ljava/lang/String;I)V

    .line 1940
    .line 1941
    .line 1942
    goto/16 :goto_c

    .line 1943
    .line 1944
    :cond_c
    sget-object v4, Lide;->a:Lxhg;

    .line 1945
    .line 1946
    invoke-virtual {v4}, Lxgw;->d()Lxhu;

    .line 1947
    .line 1948
    .line 1949
    move-result-object v4

    .line 1950
    check-cast v4, Lxhd;

    .line 1951
    .line 1952
    const-string v7, "maybeApplyPhysicalHeightTheme"

    .line 1953
    .line 1954
    const/16 v8, 0x78

    .line 1955
    .line 1956
    invoke-interface {v4, v6, v7, v8, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1957
    .line 1958
    .line 1959
    move-result-object v4

    .line 1960
    check-cast v4, Lxhd;

    .line 1961
    .line 1962
    const-string v7, "No height theme defined for OEM config %s."

    .line 1963
    .line 1964
    invoke-interface {v4, v7, v3}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 1965
    .line 1966
    .line 1967
    :cond_d
    sget-object v3, Lrrh;->v:Lomh;

    .line 1968
    .line 1969
    invoke-interface {v3}, Lomh;->g()Ljava/lang/Object;

    .line 1970
    .line 1971
    .line 1972
    move-result-object v3

    .line 1973
    check-cast v3, Ljava/lang/Boolean;

    .line 1974
    .line 1975
    invoke-virtual {v3}, Ljava/lang/Boolean;->booleanValue()Z

    .line 1976
    .line 1977
    .line 1978
    move-result v3

    .line 1979
    if-eqz v3, :cond_12

    .line 1980
    .line 1981
    sget-object v3, Lide;->c:Lona;

    .line 1982
    .line 1983
    invoke-virtual {v3}, Lona;->l()Laayi;

    .line 1984
    .line 1985
    .line 1986
    move-result-object v3

    .line 1987
    check-cast v3, Lidg;

    .line 1988
    .line 1989
    const-string v4, "parseKeyboardHeightThemeListFromFlag"

    .line 1990
    .line 1991
    if-eqz v3, :cond_f

    .line 1992
    .line 1993
    iget-object v7, v3, Lidg;->b:Laaxu;

    .line 1994
    .line 1995
    invoke-interface {v7}, Ljava/util/List;->isEmpty()Z

    .line 1996
    .line 1997
    .line 1998
    move-result v7

    .line 1999
    if-nez v7, :cond_f

    .line 2000
    .line 2001
    new-instance v7, Ljava/util/ArrayList;

    .line 2002
    .line 2003
    invoke-direct {v7}, Ljava/util/ArrayList;-><init>()V

    .line 2004
    .line 2005
    .line 2006
    iget-object v3, v3, Lidg;->b:Laaxu;

    .line 2007
    .line 2008
    invoke-interface {v3}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 2009
    .line 2010
    .line 2011
    move-result-object v3

    .line 2012
    :goto_9
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 2013
    .line 2014
    .line 2015
    move-result v8

    .line 2016
    if-eqz v8, :cond_10

    .line 2017
    .line 2018
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 2019
    .line 2020
    .line 2021
    move-result-object v8

    .line 2022
    check-cast v8, Lidf;

    .line 2023
    .line 2024
    iget-object v9, v8, Lidf;->c:Ljava/lang/String;

    .line 2025
    .line 2026
    sget-object v10, Lide;->b:Lwze;

    .line 2027
    .line 2028
    invoke-virtual {v10, v9}, Lwze;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2029
    .line 2030
    .line 2031
    move-result-object v10

    .line 2032
    check-cast v10, Ljava/lang/Integer;

    .line 2033
    .line 2034
    if-eqz v10, :cond_e

    .line 2035
    .line 2036
    invoke-virtual {v10}, Ljava/lang/Integer;->intValue()I

    .line 2037
    .line 2038
    .line 2039
    move-result v11

    .line 2040
    if-eqz v11, :cond_e

    .line 2041
    .line 2042
    iget v11, v8, Lidf;->d:F

    .line 2043
    .line 2044
    iget v8, v8, Lidf;->e:F

    .line 2045
    .line 2046
    new-instance v12, Ltpi;

    .line 2047
    .line 2048
    invoke-virtual {v10}, Ljava/lang/Integer;->intValue()I

    .line 2049
    .line 2050
    .line 2051
    move-result v10

    .line 2052
    invoke-direct {v12, v9, v10, v11, v8}, Ltpi;-><init>(Ljava/lang/String;IFF)V

    .line 2053
    .line 2054
    .line 2055
    invoke-interface {v7, v12}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 2056
    .line 2057
    .line 2058
    goto :goto_a

    .line 2059
    :cond_e
    sget-object v8, Lide;->a:Lxhg;

    .line 2060
    .line 2061
    invoke-virtual {v8}, Lxgw;->d()Lxhu;

    .line 2062
    .line 2063
    .line 2064
    move-result-object v8

    .line 2065
    check-cast v8, Lxhd;

    .line 2066
    .line 2067
    const/16 v10, 0xc7

    .line 2068
    .line 2069
    invoke-interface {v8, v6, v4, v10, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 2070
    .line 2071
    .line 2072
    move-result-object v8

    .line 2073
    check-cast v8, Lxhd;

    .line 2074
    .line 2075
    const-string v10, "No theme is defined for %s."

    .line 2076
    .line 2077
    invoke-interface {v8, v10, v9}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 2078
    .line 2079
    .line 2080
    :goto_a
    goto :goto_9

    .line 2081
    :cond_f
    sget-object v3, Lide;->a:Lxhg;

    .line 2082
    .line 2083
    invoke-virtual {v3}, Lxgw;->d()Lxhu;

    .line 2084
    .line 2085
    .line 2086
    move-result-object v3

    .line 2087
    check-cast v3, Lxhd;

    .line 2088
    .line 2089
    const/16 v7, 0xbe

    .line 2090
    .line 2091
    invoke-interface {v3, v6, v4, v7, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 2092
    .line 2093
    .line 2094
    move-result-object v3

    .line 2095
    check-cast v3, Lxhd;

    .line 2096
    .line 2097
    const-string v4, "Phenotype keyboard height theme list is empty or invalid."

    .line 2098
    .line 2099
    invoke-interface {v3, v4}, Lxhd;->t(Ljava/lang/String;)V

    .line 2100
    .line 2101
    .line 2102
    const/4 v7, 0x0

    .line 2103
    :cond_10
    if-eqz v7, :cond_12

    .line 2104
    .line 2105
    new-instance v3, Lhsq;

    .line 2106
    .line 2107
    const/4 v8, 0x2

    .line 2108
    invoke-direct {v3, v1, v8}, Lhsq;-><init>(FI)V

    .line 2109
    .line 2110
    .line 2111
    new-instance v1, Lffk;

    .line 2112
    .line 2113
    const/16 v4, 0x14

    .line 2114
    .line 2115
    invoke-direct {v1, v4}, Lffk;-><init>(I)V

    .line 2116
    .line 2117
    .line 2118
    invoke-interface {v7}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 2119
    .line 2120
    .line 2121
    move-result-object v4

    .line 2122
    :goto_b
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 2123
    .line 2124
    .line 2125
    move-result v5

    .line 2126
    if-eqz v5, :cond_12

    .line 2127
    .line 2128
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 2129
    .line 2130
    .line 2131
    move-result-object v5

    .line 2132
    check-cast v5, Ltpi;

    .line 2133
    .line 2134
    if-eqz v5, :cond_11

    .line 2135
    .line 2136
    invoke-static {v3, v5}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Predicate;Ljava/lang/Object;)Z

    .line 2137
    .line 2138
    .line 2139
    move-result v6

    .line 2140
    if-eqz v6, :cond_11

    .line 2141
    .line 2142
    iget-object v3, v5, Ltpi;->d:Ljava/lang/Object;

    .line 2143
    .line 2144
    iget v4, v5, Ltpi;->a:I

    .line 2145
    .line 2146
    check-cast v3, Ljava/lang/String;

    .line 2147
    .line 2148
    invoke-static {v2, v3, v4}, Lide;->a(Lrvq;Ljava/lang/String;I)V

    .line 2149
    .line 2150
    .line 2151
    invoke-static {v1, v5}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Consumer;Ljava/lang/Object;)V

    .line 2152
    .line 2153
    .line 2154
    goto :goto_c

    .line 2155
    :cond_11
    goto :goto_b

    .line 2156
    :cond_12
    :goto_c
    iget-object v1, v0, Lidi;->k:Ljava/util/List;

    .line 2157
    .line 2158
    invoke-virtual {v2, v1}, Lrvq;->c(Ljava/util/List;)V

    .line 2159
    .line 2160
    .line 2161
    iget-object v0, v0, Lidi;->l:Ljava/util/List;

    .line 2162
    .line 2163
    invoke-virtual {v2, v0}, Lrvq;->b(Ljava/util/List;)V

    .line 2164
    .line 2165
    .line 2166
    iget-object v0, v2, Lrvq;->d:Lrwd;

    .line 2167
    .line 2168
    if-eqz v0, :cond_13

    .line 2169
    .line 2170
    sget-object v0, Lrrh;->j:Lomh;

    .line 2171
    .line 2172
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 2173
    .line 2174
    .line 2175
    move-result-object v0

    .line 2176
    check-cast v0, Ljava/lang/Boolean;

    .line 2177
    .line 2178
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 2179
    .line 2180
    .line 2181
    move-result v0

    .line 2182
    if-eqz v0, :cond_13

    .line 2183
    .line 2184
    sget-object v0, Lowx;->a:Lomh;

    .line 2185
    .line 2186
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 2187
    .line 2188
    .line 2189
    move-result-object v0

    .line 2190
    check-cast v0, Ljava/lang/Boolean;

    .line 2191
    .line 2192
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 2193
    .line 2194
    .line 2195
    move-result v0

    .line 2196
    iget-object v1, v2, Lrvq;->d:Lrwd;

    .line 2197
    .line 2198
    iget-object v3, v2, Lrvq;->a:Landroid/content/Context;

    .line 2199
    .line 2200
    invoke-interface {v1, v3, v0}, Lrwd;->b(Landroid/content/Context;Z)Ljava/lang/String;

    .line 2201
    .line 2202
    .line 2203
    move-result-object v0

    .line 2204
    invoke-virtual {v2, v0}, Lrvq;->a(Ljava/lang/String;)V

    .line 2205
    .line 2206
    .line 2207
    :cond_13
    iget-object v0, v2, Lrvq;->a:Landroid/content/Context;

    .line 2208
    .line 2209
    invoke-static {v0}, Lqou;->a(Landroid/content/Context;)F

    .line 2210
    .line 2211
    .line 2212
    move-result v1

    .line 2213
    new-instance v3, Ljava/lang/StringBuilder;

    .line 2214
    .line 2215
    const-string v4, "font_scale_"

    .line 2216
    .line 2217
    invoke-direct {v3, v4}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 2218
    .line 2219
    .line 2220
    invoke-virtual {v3, v1}, Ljava/lang/StringBuilder;->append(F)Ljava/lang/StringBuilder;

    .line 2221
    .line 2222
    .line 2223
    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 2224
    .line 2225
    .line 2226
    move-result-object v1

    .line 2227
    invoke-virtual {v2, v1}, Lrvq;->a(Ljava/lang/String;)V

    .line 2228
    .line 2229
    .line 2230
    invoke-virtual {v0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 2231
    .line 2232
    .line 2233
    move-result-object v0

    .line 2234
    invoke-virtual {v0}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    .line 2235
    .line 2236
    .line 2237
    move-result-object v0

    .line 2238
    iget v0, v0, Landroid/util/DisplayMetrics;->density:F

    .line 2239
    .line 2240
    new-instance v1, Ljava/lang/StringBuilder;

    .line 2241
    .line 2242
    const-string v3, "density_"

    .line 2243
    .line 2244
    invoke-direct {v1, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 2245
    .line 2246
    .line 2247
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(F)Ljava/lang/StringBuilder;

    .line 2248
    .line 2249
    .line 2250
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 2251
    .line 2252
    .line 2253
    move-result-object v0

    .line 2254
    invoke-virtual {v2, v0}, Lrvq;->a(Ljava/lang/String;)V

    .line 2255
    .line 2256
    .line 2257
    new-instance v0, Lrvr;

    .line 2258
    .line 2259
    invoke-direct {v0, v2}, Lrvr;-><init>(Lrvq;)V

    .line 2260
    .line 2261
    .line 2262
    return-object v0
.end method

.method public final b(Lidh;)Ljava/lang/Object;
    .locals 7

    .line 1
    invoke-virtual {p1}, Lidh;->ordinal()I

    .line 2
    .line 3
    .line 4
    move-result p1

    .line 5
    packed-switch p1, :pswitch_data_0

    .line 6
    .line 7
    .line 8
    const-string p0, ""

    .line 9
    .line 10
    return-object p0

    .line 11
    :pswitch_0
    iget-object p0, p0, Lidi;->f:Landroid/content/Context;

    .line 12
    .line 13
    invoke-virtual {p0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    invoke-virtual {p0}, Landroid/content/res/Resources;->getConfiguration()Landroid/content/res/Configuration;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    iget p0, p0, Landroid/content/res/Configuration;->screenWidthDp:I

    .line 22
    .line 23
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    return-object p0

    .line 28
    :pswitch_1
    iget-object p0, p0, Lidi;->f:Landroid/content/Context;

    .line 29
    .line 30
    invoke-virtual {p0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 31
    .line 32
    .line 33
    move-result-object p1

    .line 34
    invoke-virtual {p1}, Landroid/content/res/Resources;->getConfiguration()Landroid/content/res/Configuration;

    .line 35
    .line 36
    .line 37
    move-result-object p1

    .line 38
    sget-object v0, Lrrh;->w:Lomh;

    .line 39
    .line 40
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 41
    .line 42
    .line 43
    move-result-object v0

    .line 44
    check-cast v0, Ljava/lang/Boolean;

    .line 45
    .line 46
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 47
    .line 48
    .line 49
    move-result v0

    .line 50
    if-nez v0, :cond_0

    .line 51
    .line 52
    iget p0, p1, Landroid/content/res/Configuration;->smallestScreenWidthDp:I

    .line 53
    .line 54
    goto :goto_0

    .line 55
    :cond_0
    invoke-virtual {p0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 56
    .line 57
    .line 58
    move-result-object p1

    .line 59
    invoke-virtual {p1}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    .line 60
    .line 61
    .line 62
    move-result-object p1

    .line 63
    sget-object v0, Lrrh;->x:Lomh;

    .line 64
    .line 65
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 66
    .line 67
    .line 68
    move-result-object v0

    .line 69
    check-cast v0, Ljava/lang/Boolean;

    .line 70
    .line 71
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 72
    .line 73
    .line 74
    move-result v0

    .line 75
    invoke-static {p0, p1, v0}, Lnig;->a(Landroid/content/Context;Landroid/util/DisplayMetrics;Z)I

    .line 76
    .line 77
    .line 78
    move-result p0

    .line 79
    int-to-float p0, p0

    .line 80
    iget v0, p1, Landroid/util/DisplayMetrics;->widthPixels:I

    .line 81
    .line 82
    iget p1, p1, Landroid/util/DisplayMetrics;->heightPixels:I

    .line 83
    .line 84
    invoke-static {v0, p1}, Ljava/lang/Math;->min(II)I

    .line 85
    .line 86
    .line 87
    move-result p1

    .line 88
    int-to-float p1, p1

    .line 89
    div-float/2addr p1, p0

    .line 90
    const/high16 p0, 0x43200000    # 160.0f

    .line 91
    .line 92
    mul-float/2addr p1, p0

    .line 93
    float-to-int p0, p1

    .line 94
    :goto_0
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 95
    .line 96
    .line 97
    move-result-object p0

    .line 98
    return-object p0

    .line 99
    :pswitch_2
    iget-object p0, p0, Lidi;->f:Landroid/content/Context;

    .line 100
    .line 101
    invoke-virtual {p0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 102
    .line 103
    .line 104
    move-result-object p0

    .line 105
    invoke-virtual {p0}, Landroid/content/res/Resources;->getConfiguration()Landroid/content/res/Configuration;

    .line 106
    .line 107
    .line 108
    move-result-object p0

    .line 109
    iget p0, p0, Landroid/content/res/Configuration;->smallestScreenWidthDp:I

    .line 110
    .line 111
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 112
    .line 113
    .line 114
    move-result-object p0

    .line 115
    return-object p0

    .line 116
    :pswitch_3
    iget-object p0, p0, Lidi;->f:Landroid/content/Context;

    .line 117
    .line 118
    invoke-static {p0}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 119
    .line 120
    .line 121
    move-result-object p0

    .line 122
    return-object p0

    .line 123
    :pswitch_4
    invoke-direct {p0}, Lidi;->e()Ltsh;

    .line 124
    .line 125
    .line 126
    move-result-object p1

    .line 127
    iget p1, p1, Ltsh;->e:I

    .line 128
    .line 129
    invoke-direct {p0}, Lidi;->e()Ltsh;

    .line 130
    .line 131
    .line 132
    move-result-object p0

    .line 133
    iget-object p0, p0, Ltsh;->b:Landroid/graphics/Rect;

    .line 134
    .line 135
    invoke-virtual {p0}, Landroid/graphics/Rect;->width()I

    .line 136
    .line 137
    .line 138
    move-result v0

    .line 139
    invoke-virtual {p0}, Landroid/graphics/Rect;->height()I

    .line 140
    .line 141
    .line 142
    move-result p0

    .line 143
    invoke-static {v0, p0}, Ljava/lang/Math;->min(II)I

    .line 144
    .line 145
    .line 146
    move-result p0

    .line 147
    int-to-float p0, p0

    .line 148
    int-to-float p1, p1

    .line 149
    div-float/2addr p0, p1

    .line 150
    invoke-static {p0}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 151
    .line 152
    .line 153
    move-result-object p0

    .line 154
    return-object p0

    .line 155
    :pswitch_5
    iget-object p0, p0, Lidi;->f:Landroid/content/Context;

    .line 156
    .line 157
    invoke-static {p0}, Licy;->a(Landroid/content/Context;)F

    .line 158
    .line 159
    .line 160
    move-result p0

    .line 161
    invoke-static {p0}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 162
    .line 163
    .line 164
    move-result-object p0

    .line 165
    return-object p0

    .line 166
    :pswitch_6
    invoke-direct {p0}, Lidi;->e()Ltsh;

    .line 167
    .line 168
    .line 169
    move-result-object p1

    .line 170
    iget-object p1, p1, Ltsh;->b:Landroid/graphics/Rect;

    .line 171
    .line 172
    sget-object v0, Lrrh;->w:Lomh;

    .line 173
    .line 174
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 175
    .line 176
    .line 177
    move-result-object v0

    .line 178
    check-cast v0, Ljava/lang/Boolean;

    .line 179
    .line 180
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 181
    .line 182
    .line 183
    move-result v0

    .line 184
    if-eqz v0, :cond_1

    .line 185
    .line 186
    iget-object p0, p0, Lidi;->f:Landroid/content/Context;

    .line 187
    .line 188
    invoke-static {p0}, Lnig;->d(Landroid/content/Context;)Landroid/view/Display;

    .line 189
    .line 190
    .line 191
    move-result-object v0

    .line 192
    new-instance v1, Landroid/util/DisplayMetrics;

    .line 193
    .line 194
    invoke-direct {v1}, Landroid/util/DisplayMetrics;-><init>()V

    .line 195
    .line 196
    .line 197
    invoke-virtual {v0, v1}, Landroid/view/Display;->getRealMetrics(Landroid/util/DisplayMetrics;)V

    .line 198
    .line 199
    .line 200
    sget-object v0, Lrrh;->x:Lomh;

    .line 201
    .line 202
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 203
    .line 204
    .line 205
    move-result-object v0

    .line 206
    check-cast v0, Ljava/lang/Boolean;

    .line 207
    .line 208
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 209
    .line 210
    .line 211
    move-result v0

    .line 212
    invoke-static {p0, v1, v0}, Lnig;->a(Landroid/content/Context;Landroid/util/DisplayMetrics;Z)I

    .line 213
    .line 214
    .line 215
    move-result p0

    .line 216
    goto :goto_1

    .line 217
    :cond_1
    invoke-direct {p0}, Lidi;->e()Ltsh;

    .line 218
    .line 219
    .line 220
    move-result-object p0

    .line 221
    iget p0, p0, Ltsh;->e:I

    .line 222
    .line 223
    :goto_1
    invoke-virtual {p1}, Landroid/graphics/Rect;->width()I

    .line 224
    .line 225
    .line 226
    move-result v0

    .line 227
    invoke-virtual {p1}, Landroid/graphics/Rect;->height()I

    .line 228
    .line 229
    .line 230
    move-result p1

    .line 231
    int-to-float v0, v0

    .line 232
    int-to-float p1, p1

    .line 233
    int-to-float p0, p0

    .line 234
    div-float/2addr p1, p0

    .line 235
    div-float/2addr v0, p0

    .line 236
    float-to-double v0, v0

    .line 237
    float-to-double p0, p1

    .line 238
    invoke-static {v0, v1, p0, p1}, Ljava/lang/Math;->hypot(DD)D

    .line 239
    .line 240
    .line 241
    move-result-wide p0

    .line 242
    double-to-float p0, p0

    .line 243
    invoke-static {p0}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 244
    .line 245
    .line 246
    move-result-object p0

    .line 247
    return-object p0

    .line 248
    :pswitch_7
    iget-object p0, p0, Lidi;->f:Landroid/content/Context;

    .line 249
    .line 250
    invoke-virtual {p0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 251
    .line 252
    .line 253
    move-result-object p0

    .line 254
    invoke-virtual {p0}, Landroid/content/res/Resources;->getConfiguration()Landroid/content/res/Configuration;

    .line 255
    .line 256
    .line 257
    move-result-object p0

    .line 258
    iget p0, p0, Landroid/content/res/Configuration;->orientation:I

    .line 259
    .line 260
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 261
    .line 262
    .line 263
    move-result-object p0

    .line 264
    return-object p0

    .line 265
    :pswitch_8
    iget-object p0, p0, Lidi;->h:Lrxd;

    .line 266
    .line 267
    const/4 p1, 0x0

    .line 268
    if-eqz p0, :cond_2

    .line 269
    .line 270
    iget-boolean p0, p0, Lrxd;->j:Z

    .line 271
    .line 272
    if-eqz p0, :cond_2

    .line 273
    .line 274
    const/4 p1, 0x1

    .line 275
    :cond_2
    invoke-static {p1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 276
    .line 277
    .line 278
    move-result-object p0

    .line 279
    return-object p0

    .line 280
    :pswitch_9
    iget p0, p0, Lidi;->n:I

    .line 281
    .line 282
    const p1, 0x7f1503ad

    .line 283
    .line 284
    .line 285
    if-eq p0, p1, :cond_6

    .line 286
    .line 287
    const p1, 0x7f1503b3

    .line 288
    .line 289
    .line 290
    if-ne p0, p1, :cond_3

    .line 291
    .line 292
    sget-object p0, Lidl;->b:Lidl;

    .line 293
    .line 294
    return-object p0

    .line 295
    :cond_3
    const p1, 0x7f1503ae

    .line 296
    .line 297
    .line 298
    if-ne p0, p1, :cond_4

    .line 299
    .line 300
    sget-object p0, Lidl;->c:Lidl;

    .line 301
    .line 302
    return-object p0

    .line 303
    :cond_4
    const p1, 0x7f1503af

    .line 304
    .line 305
    .line 306
    if-ne p0, p1, :cond_5

    .line 307
    .line 308
    sget-object p0, Lidl;->d:Lidl;

    .line 309
    .line 310
    return-object p0

    .line 311
    :cond_5
    const p1, 0x7f1503b0

    .line 312
    .line 313
    .line 314
    if-ne p0, p1, :cond_6

    .line 315
    .line 316
    sget-object p0, Lidl;->e:Lidl;

    .line 317
    .line 318
    goto :goto_3

    .line 319
    :cond_6
    sget-object p0, Lidl;->a:Lidl;

    .line 320
    .line 321
    goto :goto_3

    .line 322
    :pswitch_a
    iget p1, p0, Lidi;->b:I

    .line 323
    .line 324
    if-lez p1, :cond_7

    .line 325
    .line 326
    iget-object v0, p0, Lidi;->f:Landroid/content/Context;

    .line 327
    .line 328
    iget p0, p0, Lidi;->i:I

    .line 329
    .line 330
    invoke-static {v0, p0, p1}, Lpvr;->m(Landroid/content/Context;II)Lpvs;

    .line 331
    .line 332
    .line 333
    move-result-object p0

    .line 334
    goto :goto_3

    .line 335
    :cond_7
    new-instance p1, Landroid/graphics/Rect;

    .line 336
    .line 337
    invoke-direct {p1}, Landroid/graphics/Rect;-><init>()V

    .line 338
    .line 339
    .line 340
    invoke-direct {p0}, Lidi;->e()Ltsh;

    .line 341
    .line 342
    .line 343
    move-result-object v0

    .line 344
    invoke-virtual {v0, p1}, Ltsh;->y(Landroid/graphics/Rect;)V

    .line 345
    .line 346
    .line 347
    iget-object v0, p0, Lidi;->f:Landroid/content/Context;

    .line 348
    .line 349
    iget p0, p0, Lidi;->i:I

    .line 350
    .line 351
    invoke-virtual {p1}, Landroid/graphics/Rect;->width()I

    .line 352
    .line 353
    .line 354
    move-result p1

    .line 355
    const/4 v1, 0x4

    .line 356
    if-ne p0, v1, :cond_8

    .line 357
    .line 358
    invoke-static {v0}, Lpvr;->g(Landroid/content/Context;)I

    .line 359
    .line 360
    .line 361
    move-result p0

    .line 362
    goto :goto_2

    .line 363
    :cond_8
    move v1, p0

    .line 364
    move p0, p1

    .line 365
    :goto_2
    if-lez p0, :cond_9

    .line 366
    .line 367
    move p1, p0

    .line 368
    :cond_9
    invoke-static {v0, v1, p1}, Lpvr;->m(Landroid/content/Context;II)Lpvs;

    .line 369
    .line 370
    .line 371
    move-result-object p0

    .line 372
    goto :goto_3

    .line 373
    :pswitch_b
    iget p0, p0, Lidi;->i:I

    .line 374
    .line 375
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 376
    .line 377
    .line 378
    move-result-object p0

    .line 379
    goto :goto_3

    .line 380
    :pswitch_c
    iget p0, p0, Lidi;->m:I

    .line 381
    .line 382
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 383
    .line 384
    .line 385
    move-result-object p0

    .line 386
    goto :goto_3

    .line 387
    :pswitch_d
    iget-object p0, p0, Lidi;->c:Lpvf;

    .line 388
    .line 389
    goto :goto_3

    .line 390
    :pswitch_e
    :try_start_0
    iget-object p0, p0, Lidi;->f:Landroid/content/Context;

    .line 391
    .line 392
    invoke-virtual {p0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 393
    .line 394
    .line 395
    move-result-object p0

    .line 396
    const p1, 0x7f0c00f0

    .line 397
    .line 398
    .line 399
    invoke-virtual {p0, p1}, Landroid/content/res/Resources;->getInteger(I)I

    .line 400
    .line 401
    .line 402
    move-result p0

    .line 403
    invoke-static {p0}, Lrxb;->b(I)Lrxb;

    .line 404
    .line 405
    .line 406
    move-result-object p0

    .line 407
    if-nez p0, :cond_a

    .line 408
    .line 409
    sget-object p0, Lrxb;->k:Lrxb;
    :try_end_0
    .catch Landroid/content/res/Resources$NotFoundException; {:try_start_0 .. :try_end_0} :catch_0

    .line 410
    .line 411
    goto :goto_3

    .line 412
    :catch_0
    move-exception v0

    .line 413
    move-object p0, v0

    .line 414
    move-object v6, p0

    .line 415
    sget-object p0, Lidi;->d:Lxhg;

    .line 416
    .line 417
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 418
    .line 419
    .line 420
    move-result-object v0

    .line 421
    const/16 v4, 0xea

    .line 422
    .line 423
    const-string v5, "StyledKeyboardThemeBuilder.java"

    .line 424
    .line 425
    const-string v1, "Resources#getInteger failed for some reasons."

    .line 426
    .line 427
    const-string v2, "com/google/android/apps/inputmethod/libs/keyboard/StyledKeyboardThemeBuilder"

    .line 428
    .line 429
    const-string v3, "getDimensionValue"

    .line 430
    .line 431
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 432
    .line 433
    .line 434
    sget-object p0, Lrxb;->k:Lrxb;

    .line 435
    .line 436
    goto :goto_3

    .line 437
    :pswitch_f
    iget-object p0, p0, Lidi;->j:Loam;

    .line 438
    .line 439
    goto :goto_3

    .line 440
    :pswitch_10
    iget-object p0, p0, Lidi;->f:Landroid/content/Context;

    .line 441
    .line 442
    :cond_a
    :goto_3
    return-object p0

    .line 443
    :pswitch_data_0
    .packed-switch 0x1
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

.method public final c(I)V
    .locals 2

    .line 1
    iget-object v0, p0, Lidi;->h:Lrxd;

    .line 2
    .line 3
    invoke-static {p1}, Lpjh;->bK(I)Z

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    invoke-static {v0, v1}, Lpjh;->bJ(Lrxd;Z)Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    const/4 v1, 0x2

    .line 12
    if-ne p1, v1, :cond_0

    .line 13
    .line 14
    const/4 p1, 0x1

    .line 15
    goto :goto_0

    .line 16
    :cond_0
    const/4 p1, 0x0

    .line 17
    :goto_0
    iget-object v1, p0, Lidi;->f:Landroid/content/Context;

    .line 18
    .line 19
    invoke-static {v1, v0, p1}, Lpjh;->bH(Landroid/content/Context;ZZ)I

    .line 20
    .line 21
    .line 22
    move-result p1

    .line 23
    iput p1, p0, Lidi;->m:I

    .line 24
    .line 25
    return-void
.end method

.method public final d(I)V
    .locals 1

    .line 1
    const v0, 0x7f1503ad

    .line 2
    .line 3
    .line 4
    if-eq p1, v0, :cond_0

    .line 5
    .line 6
    const v0, 0x7f1503b3

    .line 7
    .line 8
    .line 9
    if-eq p1, v0, :cond_0

    .line 10
    .line 11
    const v0, 0x7f1503ae

    .line 12
    .line 13
    .line 14
    if-eq p1, v0, :cond_0

    .line 15
    .line 16
    const v0, 0x7f1503af

    .line 17
    .line 18
    .line 19
    if-eq p1, v0, :cond_0

    .line 20
    .line 21
    const v0, 0x7f1503b0

    .line 22
    .line 23
    .line 24
    if-ne p1, v0, :cond_1

    .line 25
    .line 26
    move p1, v0

    .line 27
    :cond_0
    iput p1, p0, Lidi;->n:I

    .line 28
    .line 29
    :cond_1
    return-void
.end method
