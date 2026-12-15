.class public final Ldjb;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ldjx;


# static fields
.field public static final a:Ldjb;

.field public static final b:Ldjb;

.field public static final c:Ldjb;

.field public static final d:Ldjb;

.field public static final e:Ldjb;

.field public static final f:Ldjb;


# instance fields
.field private final synthetic $cid:I


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Ldjb;

    .line 2
    .line 3
    const/4 v1, 0x5

    .line 4
    invoke-direct {v0, v1}, Ldjb;-><init>(I)V

    .line 5
    .line 6
    .line 7
    sput-object v0, Ldjb;->f:Ldjb;

    .line 8
    .line 9
    new-instance v0, Ldjb;

    .line 10
    .line 11
    const/4 v1, 0x4

    .line 12
    invoke-direct {v0, v1}, Ldjb;-><init>(I)V

    .line 13
    .line 14
    .line 15
    sput-object v0, Ldjb;->e:Ldjb;

    .line 16
    .line 17
    new-instance v0, Ldjb;

    .line 18
    .line 19
    const/4 v1, 0x3

    .line 20
    invoke-direct {v0, v1}, Ldjb;-><init>(I)V

    .line 21
    .line 22
    .line 23
    sput-object v0, Ldjb;->d:Ldjb;

    .line 24
    .line 25
    new-instance v0, Ldjb;

    .line 26
    .line 27
    const/4 v1, 0x2

    .line 28
    invoke-direct {v0, v1}, Ldjb;-><init>(I)V

    .line 29
    .line 30
    .line 31
    sput-object v0, Ldjb;->c:Ldjb;

    .line 32
    .line 33
    new-instance v0, Ldjb;

    .line 34
    .line 35
    const/4 v1, 0x1

    .line 36
    invoke-direct {v0, v1}, Ldjb;-><init>(I)V

    .line 37
    .line 38
    .line 39
    sput-object v0, Ldjb;->b:Ldjb;

    .line 40
    .line 41
    new-instance v0, Ldjb;

    .line 42
    .line 43
    const/4 v1, 0x0

    .line 44
    invoke-direct {v0, v1}, Ldjb;-><init>(I)V

    .line 45
    .line 46
    .line 47
    sput-object v0, Ldjb;->a:Ldjb;

    .line 48
    .line 49
    return-void
.end method

.method private constructor <init>(I)V
    .locals 0

    .line 1
    iput p1, p0, Ldjb;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final synthetic a(Ldka;F)Ljava/lang/Object;
    .locals 12

    .line 1
    iget p0, p0, Ldjb;->$cid:I

    .line 2
    .line 3
    if-eqz p0, :cond_11

    .line 4
    .line 5
    const/4 v0, 0x7

    .line 6
    const/4 v1, 0x0

    .line 7
    const/4 v2, 0x1

    .line 8
    if-eq p0, v2, :cond_b

    .line 9
    .line 10
    const/4 v3, 0x2

    .line 11
    if-eq p0, v3, :cond_a

    .line 12
    .line 13
    const/4 v3, 0x3

    .line 14
    if-eq p0, v3, :cond_9

    .line 15
    .line 16
    const/4 v4, 0x4

    .line 17
    if-eq p0, v4, :cond_4

    .line 18
    .line 19
    invoke-virtual {p1}, Ldka;->p()I

    .line 20
    .line 21
    .line 22
    move-result p0

    .line 23
    if-ne p0, v2, :cond_0

    .line 24
    .line 25
    move v1, v2

    .line 26
    :cond_0
    if-eqz v1, :cond_1

    .line 27
    .line 28
    invoke-virtual {p1}, Ldka;->g()V

    .line 29
    .line 30
    .line 31
    :cond_1
    invoke-virtual {p1}, Ldka;->a()D

    .line 32
    .line 33
    .line 34
    move-result-wide v2

    .line 35
    double-to-float p0, v2

    .line 36
    invoke-virtual {p1}, Ldka;->a()D

    .line 37
    .line 38
    .line 39
    move-result-wide v2

    .line 40
    double-to-float v0, v2

    .line 41
    :goto_0
    invoke-virtual {p1}, Ldka;->n()Z

    .line 42
    .line 43
    .line 44
    move-result v2

    .line 45
    if-eqz v2, :cond_2

    .line 46
    .line 47
    invoke-virtual {p1}, Ldka;->m()V

    .line 48
    .line 49
    .line 50
    goto :goto_0

    .line 51
    :cond_2
    if-eqz v1, :cond_3

    .line 52
    .line 53
    invoke-virtual {p1}, Ldka;->i()V

    .line 54
    .line 55
    .line 56
    :cond_3
    const/high16 p1, 0x42c80000    # 100.0f

    .line 57
    .line 58
    div-float/2addr p0, p1

    .line 59
    mul-float/2addr p0, p2

    .line 60
    div-float/2addr v0, p1

    .line 61
    mul-float/2addr v0, p2

    .line 62
    new-instance p1, Ldkr;

    .line 63
    .line 64
    invoke-direct {p1, p0, v0}, Ldkr;-><init>(FF)V

    .line 65
    .line 66
    .line 67
    return-object p1

    .line 68
    :cond_4
    invoke-virtual {p1}, Ldka;->p()I

    .line 69
    .line 70
    .line 71
    move-result p0

    .line 72
    if-ne p0, v2, :cond_5

    .line 73
    .line 74
    invoke-static {p1, p2}, Ldjh;->c(Ldka;F)Landroid/graphics/PointF;

    .line 75
    .line 76
    .line 77
    move-result-object p1

    .line 78
    return-object p1

    .line 79
    :cond_5
    if-ne p0, v3, :cond_6

    .line 80
    .line 81
    invoke-static {p1, p2}, Ldjh;->c(Ldka;F)Landroid/graphics/PointF;

    .line 82
    .line 83
    .line 84
    move-result-object p1

    .line 85
    return-object p1

    .line 86
    :cond_6
    if-ne p0, v0, :cond_8

    .line 87
    .line 88
    new-instance p0, Landroid/graphics/PointF;

    .line 89
    .line 90
    invoke-virtual {p1}, Ldka;->a()D

    .line 91
    .line 92
    .line 93
    move-result-wide v0

    .line 94
    double-to-float v0, v0

    .line 95
    mul-float/2addr v0, p2

    .line 96
    invoke-virtual {p1}, Ldka;->a()D

    .line 97
    .line 98
    .line 99
    move-result-wide v1

    .line 100
    double-to-float v1, v1

    .line 101
    mul-float/2addr v1, p2

    .line 102
    invoke-direct {p0, v0, v1}, Landroid/graphics/PointF;-><init>(FF)V

    .line 103
    .line 104
    .line 105
    :goto_1
    invoke-virtual {p1}, Ldka;->n()Z

    .line 106
    .line 107
    .line 108
    move-result p2

    .line 109
    if-eqz p2, :cond_7

    .line 110
    .line 111
    invoke-virtual {p1}, Ldka;->m()V

    .line 112
    .line 113
    .line 114
    goto :goto_1

    .line 115
    :cond_7
    move-object p1, p0

    .line 116
    goto :goto_3

    .line 117
    :cond_8
    invoke-static {p0}, La;->aV(I)Ljava/lang/String;

    .line 118
    .line 119
    .line 120
    move-result-object p0

    .line 121
    new-instance p1, Ljava/lang/IllegalArgumentException;

    .line 122
    .line 123
    const-string p2, "Cannot convert json to point. Next token is "

    .line 124
    .line 125
    invoke-virtual {p2, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 126
    .line 127
    .line 128
    move-result-object p0

    .line 129
    invoke-direct {p1, p0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 130
    .line 131
    .line 132
    throw p1

    .line 133
    :cond_9
    invoke-static {p1, p2}, Ldjh;->c(Ldka;F)Landroid/graphics/PointF;

    .line 134
    .line 135
    .line 136
    move-result-object p1

    .line 137
    goto :goto_3

    .line 138
    :cond_a
    invoke-static {p1}, Ldjh;->a(Ldka;)F

    .line 139
    .line 140
    .line 141
    move-result p0

    .line 142
    mul-float/2addr p0, p2

    .line 143
    invoke-static {p0}, Ljava/lang/Math;->round(F)I

    .line 144
    .line 145
    .line 146
    move-result p0

    .line 147
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 148
    .line 149
    .line 150
    move-result-object p1

    .line 151
    goto :goto_3

    .line 152
    :cond_b
    invoke-virtual {p1}, Ldka;->p()I

    .line 153
    .line 154
    .line 155
    move-result p0

    .line 156
    if-ne p0, v2, :cond_c

    .line 157
    .line 158
    move v1, v2

    .line 159
    :cond_c
    if-eqz v1, :cond_d

    .line 160
    .line 161
    invoke-virtual {p1}, Ldka;->g()V

    .line 162
    .line 163
    .line 164
    :cond_d
    invoke-virtual {p1}, Ldka;->a()D

    .line 165
    .line 166
    .line 167
    move-result-wide v2

    .line 168
    invoke-virtual {p1}, Ldka;->a()D

    .line 169
    .line 170
    .line 171
    move-result-wide v4

    .line 172
    invoke-virtual {p1}, Ldka;->a()D

    .line 173
    .line 174
    .line 175
    move-result-wide v6

    .line 176
    invoke-virtual {p1}, Ldka;->p()I

    .line 177
    .line 178
    .line 179
    move-result p0

    .line 180
    const-wide/high16 v8, 0x3ff0000000000000L    # 1.0

    .line 181
    .line 182
    if-ne p0, v0, :cond_e

    .line 183
    .line 184
    invoke-virtual {p1}, Ldka;->a()D

    .line 185
    .line 186
    .line 187
    move-result-wide v10

    .line 188
    goto :goto_2

    .line 189
    :cond_e
    move-wide v10, v8

    .line 190
    :goto_2
    if-eqz v1, :cond_f

    .line 191
    .line 192
    invoke-virtual {p1}, Ldka;->i()V

    .line 193
    .line 194
    .line 195
    :cond_f
    cmpg-double p0, v2, v8

    .line 196
    .line 197
    if-gtz p0, :cond_10

    .line 198
    .line 199
    cmpg-double p0, v4, v8

    .line 200
    .line 201
    if-gtz p0, :cond_10

    .line 202
    .line 203
    cmpg-double p0, v6, v8

    .line 204
    .line 205
    if-gtz p0, :cond_10

    .line 206
    .line 207
    const-wide p0, 0x406fe00000000000L    # 255.0

    .line 208
    .line 209
    .line 210
    .line 211
    .line 212
    mul-double/2addr v2, p0

    .line 213
    mul-double/2addr v4, p0

    .line 214
    mul-double/2addr v6, p0

    .line 215
    cmpg-double p2, v10, v8

    .line 216
    .line 217
    if-gtz p2, :cond_10

    .line 218
    .line 219
    mul-double/2addr v10, p0

    .line 220
    :cond_10
    double-to-int p0, v10

    .line 221
    double-to-int p1, v2

    .line 222
    double-to-int p2, v4

    .line 223
    double-to-int v0, v6

    .line 224
    invoke-static {p0, p1, p2, v0}, Landroid/graphics/Color;->argb(IIII)I

    .line 225
    .line 226
    .line 227
    move-result p0

    .line 228
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 229
    .line 230
    .line 231
    move-result-object p1

    .line 232
    goto :goto_3

    .line 233
    :cond_11
    invoke-static {p1}, Ldjh;->a(Ldka;)F

    .line 234
    .line 235
    .line 236
    move-result p0

    .line 237
    mul-float/2addr p0, p2

    .line 238
    invoke-static {p0}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 239
    .line 240
    .line 241
    move-result-object p1

    .line 242
    :goto_3
    return-object p1
.end method
