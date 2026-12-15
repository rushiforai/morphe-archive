.class public final Ldio;
.super Ldif;
.source "PG"


# instance fields
.field private A:Ldfy;

.field private B:Ldfy;

.field private C:Ldfy;

.field private D:Ldfy;

.field private final j:Ljava/lang/StringBuilder;

.field private final k:Landroid/graphics/RectF;

.field private final l:Landroid/graphics/Matrix;

.field private final m:Landroid/graphics/Paint;

.field private final n:Landroid/graphics/Paint;

.field private final o:Ljava/util/Map;

.field private final p:Lbah;

.field private final q:Ljava/util/List;

.field private final r:Ldgn;

.field private final s:Lden;

.field private final t:Ldec;

.field private u:Ldfy;

.field private v:Ldfy;

.field private w:Ldfy;

.field private x:Ldfy;

.field private y:Ldfy;

.field private z:Ldfy;


# direct methods
.method public constructor <init>(Lden;Ldii;)V
    .locals 2

    .line 1
    invoke-direct {p0, p1, p2}, Ldif;-><init>(Lden;Ldii;)V

    .line 2
    .line 3
    .line 4
    new-instance v0, Ljava/lang/StringBuilder;

    .line 5
    .line 6
    const/4 v1, 0x2

    .line 7
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(I)V

    .line 8
    .line 9
    .line 10
    iput-object v0, p0, Ldio;->j:Ljava/lang/StringBuilder;

    .line 11
    .line 12
    new-instance v0, Landroid/graphics/RectF;

    .line 13
    .line 14
    invoke-direct {v0}, Landroid/graphics/RectF;-><init>()V

    .line 15
    .line 16
    .line 17
    iput-object v0, p0, Ldio;->k:Landroid/graphics/RectF;

    .line 18
    .line 19
    new-instance v0, Landroid/graphics/Matrix;

    .line 20
    .line 21
    invoke-direct {v0}, Landroid/graphics/Matrix;-><init>()V

    .line 22
    .line 23
    .line 24
    iput-object v0, p0, Ldio;->l:Landroid/graphics/Matrix;

    .line 25
    .line 26
    new-instance v0, Ldim;

    .line 27
    .line 28
    const/4 v1, 0x0

    .line 29
    invoke-direct {v0, p0, v1}, Ldim;-><init>(Ldio;[B)V

    .line 30
    .line 31
    .line 32
    iput-object v0, p0, Ldio;->m:Landroid/graphics/Paint;

    .line 33
    .line 34
    new-instance v0, Ldim;

    .line 35
    .line 36
    invoke-direct {v0, p0}, Ldim;-><init>(Ldio;)V

    .line 37
    .line 38
    .line 39
    iput-object v0, p0, Ldio;->n:Landroid/graphics/Paint;

    .line 40
    .line 41
    new-instance v0, Ljava/util/HashMap;

    .line 42
    .line 43
    invoke-direct {v0}, Ljava/util/HashMap;-><init>()V

    .line 44
    .line 45
    .line 46
    iput-object v0, p0, Ldio;->o:Ljava/util/Map;

    .line 47
    .line 48
    new-instance v0, Lbah;

    .line 49
    .line 50
    const/16 v1, 0xa

    .line 51
    .line 52
    invoke-direct {v0, v1}, Lbah;-><init>(I)V

    .line 53
    .line 54
    .line 55
    iput-object v0, p0, Ldio;->p:Lbah;

    .line 56
    .line 57
    new-instance v0, Ljava/util/ArrayList;

    .line 58
    .line 59
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 60
    .line 61
    .line 62
    iput-object v0, p0, Ldio;->q:Ljava/util/List;

    .line 63
    .line 64
    iput-object p1, p0, Ldio;->s:Lden;

    .line 65
    .line 66
    iget-object p1, p2, Ldii;->b:Ldec;

    .line 67
    .line 68
    iput-object p1, p0, Ldio;->t:Ldec;

    .line 69
    .line 70
    iget-object p1, p2, Ldii;->p:Ldhj;

    .line 71
    .line 72
    invoke-virtual {p1}, Ldhj;->d()Ldgn;

    .line 73
    .line 74
    .line 75
    move-result-object p1

    .line 76
    iput-object p1, p0, Ldio;->r:Ldgn;

    .line 77
    .line 78
    invoke-virtual {p1, p0}, Ldgn;->h(Ldft;)V

    .line 79
    .line 80
    .line 81
    invoke-virtual {p0, p1}, Ldif;->i(Ldfy;)V

    .line 82
    .line 83
    .line 84
    iget-object p1, p2, Ldii;->w:Lcsv;

    .line 85
    .line 86
    if-eqz p1, :cond_0

    .line 87
    .line 88
    iget-object p2, p1, Lcsv;->d:Ljava/lang/Object;

    .line 89
    .line 90
    if-eqz p2, :cond_0

    .line 91
    .line 92
    check-cast p2, Ldha;

    .line 93
    .line 94
    invoke-virtual {p2}, Ldha;->a()Ldfy;

    .line 95
    .line 96
    .line 97
    move-result-object p2

    .line 98
    iput-object p2, p0, Ldio;->u:Ldfy;

    .line 99
    .line 100
    invoke-virtual {p2, p0}, Ldfy;->h(Ldft;)V

    .line 101
    .line 102
    .line 103
    iget-object p2, p0, Ldio;->u:Ldfy;

    .line 104
    .line 105
    invoke-virtual {p0, p2}, Ldif;->i(Ldfy;)V

    .line 106
    .line 107
    .line 108
    :cond_0
    if-eqz p1, :cond_1

    .line 109
    .line 110
    iget-object p2, p1, Lcsv;->b:Ljava/lang/Object;

    .line 111
    .line 112
    if-eqz p2, :cond_1

    .line 113
    .line 114
    check-cast p2, Ldha;

    .line 115
    .line 116
    invoke-virtual {p2}, Ldha;->a()Ldfy;

    .line 117
    .line 118
    .line 119
    move-result-object p2

    .line 120
    iput-object p2, p0, Ldio;->w:Ldfy;

    .line 121
    .line 122
    invoke-virtual {p2, p0}, Ldfy;->h(Ldft;)V

    .line 123
    .line 124
    .line 125
    iget-object p2, p0, Ldio;->w:Ldfy;

    .line 126
    .line 127
    invoke-virtual {p0, p2}, Ldif;->i(Ldfy;)V

    .line 128
    .line 129
    .line 130
    :cond_1
    if-eqz p1, :cond_2

    .line 131
    .line 132
    iget-object p2, p1, Lcsv;->a:Ljava/lang/Object;

    .line 133
    .line 134
    if-eqz p2, :cond_2

    .line 135
    .line 136
    check-cast p2, Ldhb;

    .line 137
    .line 138
    invoke-virtual {p2}, Ldhb;->a()Ldfy;

    .line 139
    .line 140
    .line 141
    move-result-object p2

    .line 142
    iput-object p2, p0, Ldio;->y:Ldfy;

    .line 143
    .line 144
    invoke-virtual {p2, p0}, Ldfy;->h(Ldft;)V

    .line 145
    .line 146
    .line 147
    iget-object p2, p0, Ldio;->y:Ldfy;

    .line 148
    .line 149
    invoke-virtual {p0, p2}, Ldif;->i(Ldfy;)V

    .line 150
    .line 151
    .line 152
    :cond_2
    if-eqz p1, :cond_3

    .line 153
    .line 154
    iget-object p1, p1, Lcsv;->c:Ljava/lang/Object;

    .line 155
    .line 156
    if-eqz p1, :cond_3

    .line 157
    .line 158
    check-cast p1, Ldhb;

    .line 159
    .line 160
    invoke-virtual {p1}, Ldhb;->a()Ldfy;

    .line 161
    .line 162
    .line 163
    move-result-object p1

    .line 164
    iput-object p1, p0, Ldio;->A:Ldfy;

    .line 165
    .line 166
    invoke-virtual {p1, p0}, Ldfy;->h(Ldft;)V

    .line 167
    .line 168
    .line 169
    iget-object p1, p0, Ldio;->A:Ldfy;

    .line 170
    .line 171
    invoke-virtual {p0, p1}, Ldif;->i(Ldfy;)V

    .line 172
    .line 173
    .line 174
    :cond_3
    return-void
.end method

.method private final s(I)Ldin;
    .locals 2

    .line 1
    iget-object p0, p0, Ldio;->q:Ljava/util/List;

    .line 2
    .line 3
    invoke-interface {p0}, Ljava/util/List;->size()I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    :goto_0
    if-ge v0, p1, :cond_0

    .line 8
    .line 9
    new-instance v1, Ldin;

    .line 10
    .line 11
    invoke-direct {v1}, Ldin;-><init>()V

    .line 12
    .line 13
    .line 14
    invoke-interface {p0, v1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 15
    .line 16
    .line 17
    add-int/lit8 v0, v0, 0x1

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    add-int/lit8 p1, p1, -0x1

    .line 21
    .line 22
    invoke-interface {p0, p1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    check-cast p0, Ldin;

    .line 27
    .line 28
    return-object p0
.end method

.method private final t(Ljava/lang/String;FLdgu;FFZ)Ljava/util/List;
    .locals 18

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    move-object/from16 v2, p3

    .line 6
    .line 7
    const/4 v5, 0x0

    .line 8
    const/4 v6, 0x0

    .line 9
    const/4 v7, 0x0

    .line 10
    const/4 v8, 0x0

    .line 11
    const/4 v9, 0x0

    .line 12
    const/4 v10, 0x0

    .line 13
    const/4 v11, 0x0

    .line 14
    const/4 v12, 0x0

    .line 15
    :goto_0
    invoke-virtual {v1}, Ljava/lang/String;->length()I

    .line 16
    .line 17
    .line 18
    move-result v13

    .line 19
    if-ge v5, v13, :cond_5

    .line 20
    .line 21
    add-int/lit8 v13, v5, 0x1

    .line 22
    .line 23
    invoke-virtual {v1, v5}, Ljava/lang/String;->charAt(I)C

    .line 24
    .line 25
    .line 26
    move-result v14

    .line 27
    if-eqz p6, :cond_0

    .line 28
    .line 29
    iget-object v15, v2, Ldgu;->a:Ljava/lang/String;

    .line 30
    .line 31
    const/16 v16, 0x0

    .line 32
    .line 33
    iget-object v4, v2, Ldgu;->c:Ljava/lang/String;

    .line 34
    .line 35
    mul-int/lit8 v17, v14, 0x1f

    .line 36
    .line 37
    invoke-virtual {v15}, Ljava/lang/String;->hashCode()I

    .line 38
    .line 39
    .line 40
    move-result v15

    .line 41
    add-int v17, v17, v15

    .line 42
    .line 43
    mul-int/lit8 v17, v17, 0x1f

    .line 44
    .line 45
    invoke-virtual {v4}, Ljava/lang/String;->hashCode()I

    .line 46
    .line 47
    .line 48
    move-result v4

    .line 49
    add-int v4, v17, v4

    .line 50
    .line 51
    iget-object v15, v0, Ldio;->t:Ldec;

    .line 52
    .line 53
    iget-object v15, v15, Ldec;->f:Lbas;

    .line 54
    .line 55
    invoke-static {v15, v4}, Lbat;->a(Lbas;I)Ljava/lang/Object;

    .line 56
    .line 57
    .line 58
    move-result-object v4

    .line 59
    check-cast v4, Ldgv;

    .line 60
    .line 61
    if-eqz v4, :cond_4

    .line 62
    .line 63
    iget-wide v3, v4, Ldgv;->b:D

    .line 64
    .line 65
    double-to-float v3, v3

    .line 66
    mul-float v3, v3, p4

    .line 67
    .line 68
    sget-object v4, Ldkn;->a:Ljava/lang/ThreadLocal;

    .line 69
    .line 70
    invoke-static {}, Landroid/content/res/Resources;->getSystem()Landroid/content/res/Resources;

    .line 71
    .line 72
    .line 73
    move-result-object v4

    .line 74
    invoke-virtual {v4}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    .line 75
    .line 76
    .line 77
    move-result-object v4

    .line 78
    iget v4, v4, Landroid/util/DisplayMetrics;->density:F

    .line 79
    .line 80
    mul-float/2addr v3, v4

    .line 81
    goto :goto_1

    .line 82
    :cond_0
    const/16 v16, 0x0

    .line 83
    .line 84
    iget-object v3, v0, Ldio;->m:Landroid/graphics/Paint;

    .line 85
    .line 86
    invoke-virtual {v1, v5, v13}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 87
    .line 88
    .line 89
    move-result-object v4

    .line 90
    invoke-virtual {v3, v4}, Landroid/graphics/Paint;->measureText(Ljava/lang/String;)F

    .line 91
    .line 92
    .line 93
    move-result v3

    .line 94
    :goto_1
    add-float v3, v3, p5

    .line 95
    .line 96
    const/16 v4, 0x20

    .line 97
    .line 98
    if-ne v14, v4, :cond_1

    .line 99
    .line 100
    const/4 v9, 0x1

    .line 101
    move v12, v3

    .line 102
    goto :goto_3

    .line 103
    :cond_1
    if-eqz v9, :cond_2

    .line 104
    .line 105
    move v10, v3

    .line 106
    move v11, v5

    .line 107
    goto :goto_2

    .line 108
    :cond_2
    add-float/2addr v10, v3

    .line 109
    :goto_2
    const/4 v9, 0x0

    .line 110
    :goto_3
    add-float/2addr v6, v3

    .line 111
    cmpl-float v17, p2, v16

    .line 112
    .line 113
    if-lez v17, :cond_4

    .line 114
    .line 115
    cmpl-float v17, v6, p2

    .line 116
    .line 117
    if-ltz v17, :cond_4

    .line 118
    .line 119
    if-eq v14, v4, :cond_4

    .line 120
    .line 121
    add-int/lit8 v7, v7, 0x1

    .line 122
    .line 123
    invoke-direct {v0, v7}, Ldio;->s(I)Ldin;

    .line 124
    .line 125
    .line 126
    move-result-object v4

    .line 127
    if-ne v11, v8, :cond_3

    .line 128
    .line 129
    invoke-virtual {v1, v8, v5}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 130
    .line 131
    .line 132
    move-result-object v8

    .line 133
    invoke-virtual {v8}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 134
    .line 135
    .line 136
    move-result-object v10

    .line 137
    invoke-virtual {v10}, Ljava/lang/String;->length()I

    .line 138
    .line 139
    .line 140
    move-result v11

    .line 141
    invoke-virtual {v8}, Ljava/lang/String;->length()I

    .line 142
    .line 143
    .line 144
    move-result v8

    .line 145
    sub-int/2addr v11, v8

    .line 146
    int-to-float v8, v11

    .line 147
    mul-float/2addr v8, v12

    .line 148
    sub-float/2addr v6, v3

    .line 149
    sub-float/2addr v6, v8

    .line 150
    invoke-virtual {v4, v10, v6}, Ldin;->a(Ljava/lang/String;F)V

    .line 151
    .line 152
    .line 153
    move v6, v3

    .line 154
    move v10, v6

    .line 155
    move v8, v5

    .line 156
    move v11, v8

    .line 157
    goto :goto_4

    .line 158
    :cond_3
    add-int/lit8 v3, v11, -0x1

    .line 159
    .line 160
    invoke-virtual {v1, v8, v3}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 161
    .line 162
    .line 163
    move-result-object v3

    .line 164
    invoke-virtual {v3}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 165
    .line 166
    .line 167
    move-result-object v5

    .line 168
    invoke-virtual {v3}, Ljava/lang/String;->length()I

    .line 169
    .line 170
    .line 171
    move-result v3

    .line 172
    invoke-virtual {v5}, Ljava/lang/String;->length()I

    .line 173
    .line 174
    .line 175
    move-result v8

    .line 176
    sub-int/2addr v3, v8

    .line 177
    int-to-float v3, v3

    .line 178
    mul-float/2addr v3, v12

    .line 179
    sub-float/2addr v6, v10

    .line 180
    sub-float/2addr v6, v3

    .line 181
    sub-float/2addr v6, v12

    .line 182
    invoke-virtual {v4, v5, v6}, Ldin;->a(Ljava/lang/String;F)V

    .line 183
    .line 184
    .line 185
    move v6, v10

    .line 186
    move v8, v11

    .line 187
    :cond_4
    :goto_4
    move v5, v13

    .line 188
    goto/16 :goto_0

    .line 189
    .line 190
    :cond_5
    const/16 v16, 0x0

    .line 191
    .line 192
    cmpl-float v2, v6, v16

    .line 193
    .line 194
    if-lez v2, :cond_6

    .line 195
    .line 196
    add-int/lit8 v7, v7, 0x1

    .line 197
    .line 198
    invoke-direct {v0, v7}, Ldio;->s(I)Ldin;

    .line 199
    .line 200
    .line 201
    move-result-object v2

    .line 202
    invoke-virtual {v1, v8}, Ljava/lang/String;->substring(I)Ljava/lang/String;

    .line 203
    .line 204
    .line 205
    move-result-object v1

    .line 206
    invoke-virtual {v2, v1, v6}, Ldin;->a(Ljava/lang/String;F)V

    .line 207
    .line 208
    .line 209
    :cond_6
    iget-object v0, v0, Ldio;->q:Ljava/util/List;

    .line 210
    .line 211
    const/4 v15, 0x0

    .line 212
    invoke-interface {v0, v15, v7}, Ljava/util/List;->subList(II)Ljava/util/List;

    .line 213
    .line 214
    .line 215
    move-result-object v0

    .line 216
    return-object v0
.end method

.method private final u(Landroid/graphics/Canvas;Ldgt;IF)Z
    .locals 6

    .line 1
    iget-object v0, p2, Ldgt;->k:Landroid/graphics/PointF;

    .line 2
    .line 3
    iget-object v1, p2, Ldgt;->l:Landroid/graphics/PointF;

    .line 4
    .line 5
    invoke-static {}, Ldkn;->a()F

    .line 6
    .line 7
    .line 8
    move-result v2

    .line 9
    const/4 v3, 0x0

    .line 10
    if-nez v0, :cond_0

    .line 11
    .line 12
    move v4, v3

    .line 13
    goto :goto_0

    .line 14
    :cond_0
    iget v4, p2, Ldgt;->e:F

    .line 15
    .line 16
    mul-float/2addr v4, v2

    .line 17
    iget v5, v0, Landroid/graphics/PointF;->y:F

    .line 18
    .line 19
    add-float/2addr v4, v5

    .line 20
    :goto_0
    int-to-float p3, p3

    .line 21
    iget v5, p2, Ldgt;->e:F

    .line 22
    .line 23
    mul-float/2addr p3, v5

    .line 24
    mul-float/2addr p3, v2

    .line 25
    iget-object p0, p0, Ldio;->s:Lden;

    .line 26
    .line 27
    add-float/2addr p3, v4

    .line 28
    iget-boolean p0, p0, Lden;->m:Z

    .line 29
    .line 30
    if-eqz p0, :cond_1

    .line 31
    .line 32
    if-eqz v1, :cond_1

    .line 33
    .line 34
    if-eqz v0, :cond_1

    .line 35
    .line 36
    iget p0, v0, Landroid/graphics/PointF;->y:F

    .line 37
    .line 38
    iget v2, v1, Landroid/graphics/PointF;->y:F

    .line 39
    .line 40
    add-float/2addr p0, v2

    .line 41
    iget v2, p2, Ldgt;->c:F

    .line 42
    .line 43
    add-float/2addr p0, v2

    .line 44
    cmpl-float p0, p3, p0

    .line 45
    .line 46
    if-ltz p0, :cond_1

    .line 47
    .line 48
    const/4 p0, 0x0

    .line 49
    goto :goto_3

    .line 50
    :cond_1
    if-nez v0, :cond_2

    .line 51
    .line 52
    move p0, v3

    .line 53
    goto :goto_1

    .line 54
    :cond_2
    iget p0, v0, Landroid/graphics/PointF;->x:F

    .line 55
    .line 56
    :goto_1
    if-eqz v1, :cond_3

    .line 57
    .line 58
    iget v3, v1, Landroid/graphics/PointF;->x:F

    .line 59
    .line 60
    :cond_3
    iget p2, p2, Ldgt;->m:I

    .line 61
    .line 62
    add-int/lit8 v0, p2, -0x1

    .line 63
    .line 64
    if-eqz p2, :cond_7

    .line 65
    .line 66
    const/4 p2, 0x1

    .line 67
    if-eqz v0, :cond_5

    .line 68
    .line 69
    if-eq v0, p2, :cond_4

    .line 70
    .line 71
    const/4 v1, 0x2

    .line 72
    if-ne v0, v1, :cond_6

    .line 73
    .line 74
    const/high16 v0, 0x40000000    # 2.0f

    .line 75
    .line 76
    div-float/2addr v3, v0

    .line 77
    add-float/2addr p0, v3

    .line 78
    div-float/2addr p4, v0

    .line 79
    sub-float/2addr p0, p4

    .line 80
    invoke-virtual {p1, p0, p3}, Landroid/graphics/Canvas;->translate(FF)V

    .line 81
    .line 82
    .line 83
    goto :goto_2

    .line 84
    :cond_4
    add-float/2addr p0, v3

    .line 85
    sub-float/2addr p0, p4

    .line 86
    invoke-virtual {p1, p0, p3}, Landroid/graphics/Canvas;->translate(FF)V

    .line 87
    .line 88
    .line 89
    goto :goto_2

    .line 90
    :cond_5
    invoke-virtual {p1, p0, p3}, Landroid/graphics/Canvas;->translate(FF)V

    .line 91
    .line 92
    .line 93
    :cond_6
    :goto_2
    move p0, p2

    .line 94
    :goto_3
    return p0

    .line 95
    :cond_7
    const/4 p0, 0x0

    .line 96
    throw p0
.end method

.method private static final v(Ljava/lang/String;Landroid/graphics/Paint;Landroid/graphics/Canvas;)V
    .locals 7

    .line 1
    invoke-virtual {p1}, Landroid/graphics/Paint;->getColor()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_1

    .line 6
    .line 7
    invoke-virtual {p1}, Landroid/graphics/Paint;->getStyle()Landroid/graphics/Paint$Style;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    sget-object v1, Landroid/graphics/Paint$Style;->STROKE:Landroid/graphics/Paint$Style;

    .line 12
    .line 13
    if-ne v0, v1, :cond_0

    .line 14
    .line 15
    invoke-virtual {p1}, Landroid/graphics/Paint;->getStrokeWidth()F

    .line 16
    .line 17
    .line 18
    move-result v0

    .line 19
    const/4 v1, 0x0

    .line 20
    cmpl-float v0, v0, v1

    .line 21
    .line 22
    if-eqz v0, :cond_1

    .line 23
    .line 24
    :cond_0
    invoke-virtual {p0}, Ljava/lang/String;->length()I

    .line 25
    .line 26
    .line 27
    move-result v3

    .line 28
    const/4 v4, 0x0

    .line 29
    const/4 v5, 0x0

    .line 30
    const/4 v2, 0x0

    .line 31
    move-object v1, p0

    .line 32
    move-object v6, p1

    .line 33
    move-object v0, p2

    .line 34
    invoke-virtual/range {v0 .. v6}, Landroid/graphics/Canvas;->drawText(Ljava/lang/String;IIFFLandroid/graphics/Paint;)V

    .line 35
    .line 36
    .line 37
    :cond_1
    return-void
.end method

.method private static final w(Landroid/graphics/Path;Landroid/graphics/Paint;Landroid/graphics/Canvas;)V
    .locals 2

    .line 1
    invoke-virtual {p1}, Landroid/graphics/Paint;->getColor()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_1

    .line 6
    .line 7
    invoke-virtual {p1}, Landroid/graphics/Paint;->getStyle()Landroid/graphics/Paint$Style;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    sget-object v1, Landroid/graphics/Paint$Style;->STROKE:Landroid/graphics/Paint$Style;

    .line 12
    .line 13
    if-ne v0, v1, :cond_0

    .line 14
    .line 15
    invoke-virtual {p1}, Landroid/graphics/Paint;->getStrokeWidth()F

    .line 16
    .line 17
    .line 18
    move-result v0

    .line 19
    const/4 v1, 0x0

    .line 20
    cmpl-float v0, v0, v1

    .line 21
    .line 22
    if-eqz v0, :cond_1

    .line 23
    .line 24
    :cond_0
    invoke-virtual {p2, p0, p1}, Landroid/graphics/Canvas;->drawPath(Landroid/graphics/Path;Landroid/graphics/Paint;)V

    .line 25
    .line 26
    .line 27
    :cond_1
    return-void
.end method

.method private static final x(Ljava/lang/String;)Ljava/util/List;
    .locals 2

    .line 1
    const-string v0, "\r\n"

    .line 2
    .line 3
    const-string v1, "\r"

    .line 4
    .line 5
    invoke-virtual {p0, v0, v1}, Ljava/lang/String;->replaceAll(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    const-string v0, "\u0003"

    .line 10
    .line 11
    invoke-virtual {p0, v0, v1}, Ljava/lang/String;->replaceAll(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    const-string v0, "\n"

    .line 16
    .line 17
    invoke-virtual {p0, v0, v1}, Ljava/lang/String;->replaceAll(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    invoke-virtual {p0, v1}, Ljava/lang/String;->split(Ljava/lang/String;)[Ljava/lang/String;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    invoke-static {p0}, Ljava/util/Arrays;->asList([Ljava/lang/Object;)Ljava/util/List;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    return-object p0
.end method


# virtual methods
.method public final a(Ljava/lang/Object;Ldkq;)V
    .locals 2

    .line 1
    invoke-super {p0, p1, p2}, Ldif;->a(Ljava/lang/Object;Ldkq;)V

    .line 2
    .line 3
    .line 4
    sget-object v0, Ldes;->a:Ljava/lang/Integer;

    .line 5
    .line 6
    const/4 v1, 0x0

    .line 7
    if-ne p1, v0, :cond_1

    .line 8
    .line 9
    iget-object p1, p0, Ldio;->v:Ldfy;

    .line 10
    .line 11
    if-eqz p1, :cond_0

    .line 12
    .line 13
    invoke-virtual {p0, p1}, Ldif;->k(Ldfy;)V

    .line 14
    .line 15
    .line 16
    :cond_0
    new-instance p1, Ldgp;

    .line 17
    .line 18
    invoke-direct {p1, p2, v1}, Ldgp;-><init>(Ldkq;Ljava/lang/Object;)V

    .line 19
    .line 20
    .line 21
    iput-object p1, p0, Ldio;->v:Ldfy;

    .line 22
    .line 23
    invoke-virtual {p1, p0}, Ldfy;->h(Ldft;)V

    .line 24
    .line 25
    .line 26
    iget-object p1, p0, Ldio;->v:Ldfy;

    .line 27
    .line 28
    invoke-virtual {p0, p1}, Ldif;->i(Ldfy;)V

    .line 29
    .line 30
    .line 31
    return-void

    .line 32
    :cond_1
    sget-object v0, Ldes;->b:Ljava/lang/Integer;

    .line 33
    .line 34
    if-ne p1, v0, :cond_3

    .line 35
    .line 36
    iget-object p1, p0, Ldio;->x:Ldfy;

    .line 37
    .line 38
    if-eqz p1, :cond_2

    .line 39
    .line 40
    invoke-virtual {p0, p1}, Ldif;->k(Ldfy;)V

    .line 41
    .line 42
    .line 43
    :cond_2
    new-instance p1, Ldgp;

    .line 44
    .line 45
    invoke-direct {p1, p2, v1}, Ldgp;-><init>(Ldkq;Ljava/lang/Object;)V

    .line 46
    .line 47
    .line 48
    iput-object p1, p0, Ldio;->x:Ldfy;

    .line 49
    .line 50
    invoke-virtual {p1, p0}, Ldfy;->h(Ldft;)V

    .line 51
    .line 52
    .line 53
    iget-object p1, p0, Ldio;->x:Ldfy;

    .line 54
    .line 55
    invoke-virtual {p0, p1}, Ldif;->i(Ldfy;)V

    .line 56
    .line 57
    .line 58
    return-void

    .line 59
    :cond_3
    sget-object v0, Ldes;->s:Ljava/lang/Float;

    .line 60
    .line 61
    if-ne p1, v0, :cond_5

    .line 62
    .line 63
    iget-object p1, p0, Ldio;->z:Ldfy;

    .line 64
    .line 65
    if-eqz p1, :cond_4

    .line 66
    .line 67
    invoke-virtual {p0, p1}, Ldif;->k(Ldfy;)V

    .line 68
    .line 69
    .line 70
    :cond_4
    new-instance p1, Ldgp;

    .line 71
    .line 72
    invoke-direct {p1, p2, v1}, Ldgp;-><init>(Ldkq;Ljava/lang/Object;)V

    .line 73
    .line 74
    .line 75
    iput-object p1, p0, Ldio;->z:Ldfy;

    .line 76
    .line 77
    invoke-virtual {p1, p0}, Ldfy;->h(Ldft;)V

    .line 78
    .line 79
    .line 80
    iget-object p1, p0, Ldio;->z:Ldfy;

    .line 81
    .line 82
    invoke-virtual {p0, p1}, Ldif;->i(Ldfy;)V

    .line 83
    .line 84
    .line 85
    goto :goto_0

    .line 86
    :cond_5
    sget-object v0, Ldes;->t:Ljava/lang/Float;

    .line 87
    .line 88
    if-ne p1, v0, :cond_7

    .line 89
    .line 90
    iget-object p1, p0, Ldio;->B:Ldfy;

    .line 91
    .line 92
    if-eqz p1, :cond_6

    .line 93
    .line 94
    invoke-virtual {p0, p1}, Ldif;->k(Ldfy;)V

    .line 95
    .line 96
    .line 97
    :cond_6
    new-instance p1, Ldgp;

    .line 98
    .line 99
    invoke-direct {p1, p2, v1}, Ldgp;-><init>(Ldkq;Ljava/lang/Object;)V

    .line 100
    .line 101
    .line 102
    iput-object p1, p0, Ldio;->B:Ldfy;

    .line 103
    .line 104
    invoke-virtual {p1, p0}, Ldfy;->h(Ldft;)V

    .line 105
    .line 106
    .line 107
    iget-object p1, p0, Ldio;->B:Ldfy;

    .line 108
    .line 109
    invoke-virtual {p0, p1}, Ldif;->i(Ldfy;)V

    .line 110
    .line 111
    .line 112
    goto :goto_0

    .line 113
    :cond_7
    sget-object v0, Ldes;->F:Ljava/lang/Float;

    .line 114
    .line 115
    if-ne p1, v0, :cond_9

    .line 116
    .line 117
    iget-object p1, p0, Ldio;->C:Ldfy;

    .line 118
    .line 119
    if-eqz p1, :cond_8

    .line 120
    .line 121
    invoke-virtual {p0, p1}, Ldif;->k(Ldfy;)V

    .line 122
    .line 123
    .line 124
    :cond_8
    new-instance p1, Ldgp;

    .line 125
    .line 126
    invoke-direct {p1, p2, v1}, Ldgp;-><init>(Ldkq;Ljava/lang/Object;)V

    .line 127
    .line 128
    .line 129
    iput-object p1, p0, Ldio;->C:Ldfy;

    .line 130
    .line 131
    invoke-virtual {p1, p0}, Ldfy;->h(Ldft;)V

    .line 132
    .line 133
    .line 134
    iget-object p1, p0, Ldio;->C:Ldfy;

    .line 135
    .line 136
    invoke-virtual {p0, p1}, Ldif;->i(Ldfy;)V

    .line 137
    .line 138
    .line 139
    goto :goto_0

    .line 140
    :cond_9
    sget-object v0, Ldes;->M:Landroid/graphics/Typeface;

    .line 141
    .line 142
    if-ne p1, v0, :cond_b

    .line 143
    .line 144
    iget-object p1, p0, Ldio;->D:Ldfy;

    .line 145
    .line 146
    if-eqz p1, :cond_a

    .line 147
    .line 148
    invoke-virtual {p0, p1}, Ldif;->k(Ldfy;)V

    .line 149
    .line 150
    .line 151
    :cond_a
    new-instance p1, Ldgp;

    .line 152
    .line 153
    invoke-direct {p1, p2, v1}, Ldgp;-><init>(Ldkq;Ljava/lang/Object;)V

    .line 154
    .line 155
    .line 156
    iput-object p1, p0, Ldio;->D:Ldfy;

    .line 157
    .line 158
    invoke-virtual {p1, p0}, Ldfy;->h(Ldft;)V

    .line 159
    .line 160
    .line 161
    iget-object p1, p0, Ldio;->D:Ldfy;

    .line 162
    .line 163
    invoke-virtual {p0, p1}, Ldif;->i(Ldfy;)V

    .line 164
    .line 165
    .line 166
    goto :goto_0

    .line 167
    :cond_b
    sget-object v0, Ldes;->O:Ljava/lang/CharSequence;

    .line 168
    .line 169
    if-ne p1, v0, :cond_c

    .line 170
    .line 171
    iget-object p0, p0, Ldio;->r:Ldgn;

    .line 172
    .line 173
    new-instance p1, Ldkp;

    .line 174
    .line 175
    invoke-direct {p1}, Ljava/lang/Object;-><init>()V

    .line 176
    .line 177
    .line 178
    new-instance v0, Ldgt;

    .line 179
    .line 180
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 181
    .line 182
    .line 183
    new-instance v1, Ldgm;

    .line 184
    .line 185
    invoke-direct {v1, p0, p1, p2, v0}, Ldgm;-><init>(Ldgn;Ldkp;Ldkq;Ldgt;)V

    .line 186
    .line 187
    .line 188
    iput-object v1, p0, Ldfy;->d:Ldkq;

    .line 189
    .line 190
    :cond_c
    :goto_0
    return-void
.end method

.method public final c(Landroid/graphics/RectF;Landroid/graphics/Matrix;Z)V
    .locals 0

    .line 1
    invoke-super {p0, p1, p2, p3}, Ldif;->c(Landroid/graphics/RectF;Landroid/graphics/Matrix;Z)V

    .line 2
    .line 3
    .line 4
    iget-object p0, p0, Ldio;->t:Ldec;

    .line 5
    .line 6
    iget-object p2, p0, Ldec;->i:Landroid/graphics/Rect;

    .line 7
    .line 8
    invoke-virtual {p2}, Landroid/graphics/Rect;->width()I

    .line 9
    .line 10
    .line 11
    move-result p2

    .line 12
    int-to-float p2, p2

    .line 13
    iget-object p0, p0, Ldec;->i:Landroid/graphics/Rect;

    .line 14
    .line 15
    invoke-virtual {p0}, Landroid/graphics/Rect;->height()I

    .line 16
    .line 17
    .line 18
    move-result p0

    .line 19
    int-to-float p0, p0

    .line 20
    const/4 p3, 0x0

    .line 21
    invoke-virtual {p1, p3, p3, p2, p0}, Landroid/graphics/RectF;->set(FFFF)V

    .line 22
    .line 23
    .line 24
    return-void
.end method

.method public final j(Landroid/graphics/Canvas;Landroid/graphics/Matrix;I)V
    .locals 26

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v7, p1

    .line 4
    .line 5
    iget-object v1, v0, Ldio;->r:Ldgn;

    .line 6
    .line 7
    invoke-virtual {v1}, Ldgn;->e()Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    move-result-object v1

    .line 11
    move-object v8, v1

    .line 12
    check-cast v8, Ldgt;

    .line 13
    .line 14
    iget-object v9, v0, Ldio;->t:Ldec;

    .line 15
    .line 16
    iget-object v1, v9, Ldec;->d:Ljava/util/Map;

    .line 17
    .line 18
    iget-object v2, v8, Ldgt;->b:Ljava/lang/String;

    .line 19
    .line 20
    invoke-interface {v1, v2}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 21
    .line 22
    .line 23
    move-result-object v1

    .line 24
    move-object v3, v1

    .line 25
    check-cast v3, Ldgu;

    .line 26
    .line 27
    if-eqz v3, :cond_30

    .line 28
    .line 29
    invoke-virtual {v7}, Landroid/graphics/Canvas;->save()I

    .line 30
    .line 31
    .line 32
    invoke-virtual/range {p1 .. p2}, Landroid/graphics/Canvas;->concat(Landroid/graphics/Matrix;)V

    .line 33
    .line 34
    .line 35
    iget-object v1, v0, Ldio;->v:Ldfy;

    .line 36
    .line 37
    if-eqz v1, :cond_0

    .line 38
    .line 39
    iget-object v2, v0, Ldio;->m:Landroid/graphics/Paint;

    .line 40
    .line 41
    invoke-virtual {v1}, Ldfy;->e()Ljava/lang/Object;

    .line 42
    .line 43
    .line 44
    move-result-object v1

    .line 45
    check-cast v1, Ljava/lang/Integer;

    .line 46
    .line 47
    invoke-virtual {v1}, Ljava/lang/Integer;->intValue()I

    .line 48
    .line 49
    .line 50
    move-result v1

    .line 51
    invoke-virtual {v2, v1}, Landroid/graphics/Paint;->setColor(I)V

    .line 52
    .line 53
    .line 54
    goto :goto_0

    .line 55
    :cond_0
    iget-object v1, v0, Ldio;->u:Ldfy;

    .line 56
    .line 57
    iget-object v2, v0, Ldio;->m:Landroid/graphics/Paint;

    .line 58
    .line 59
    if-eqz v1, :cond_1

    .line 60
    .line 61
    invoke-virtual {v1}, Ldfy;->e()Ljava/lang/Object;

    .line 62
    .line 63
    .line 64
    move-result-object v1

    .line 65
    check-cast v1, Ljava/lang/Integer;

    .line 66
    .line 67
    invoke-virtual {v1}, Ljava/lang/Integer;->intValue()I

    .line 68
    .line 69
    .line 70
    move-result v1

    .line 71
    invoke-virtual {v2, v1}, Landroid/graphics/Paint;->setColor(I)V

    .line 72
    .line 73
    .line 74
    goto :goto_0

    .line 75
    :cond_1
    iget v1, v8, Ldgt;->g:I

    .line 76
    .line 77
    invoke-virtual {v2, v1}, Landroid/graphics/Paint;->setColor(I)V

    .line 78
    .line 79
    .line 80
    :goto_0
    iget-object v1, v0, Ldio;->x:Ldfy;

    .line 81
    .line 82
    if-eqz v1, :cond_2

    .line 83
    .line 84
    iget-object v2, v0, Ldio;->n:Landroid/graphics/Paint;

    .line 85
    .line 86
    invoke-virtual {v1}, Ldfy;->e()Ljava/lang/Object;

    .line 87
    .line 88
    .line 89
    move-result-object v1

    .line 90
    check-cast v1, Ljava/lang/Integer;

    .line 91
    .line 92
    invoke-virtual {v1}, Ljava/lang/Integer;->intValue()I

    .line 93
    .line 94
    .line 95
    move-result v1

    .line 96
    invoke-virtual {v2, v1}, Landroid/graphics/Paint;->setColor(I)V

    .line 97
    .line 98
    .line 99
    goto :goto_1

    .line 100
    :cond_2
    iget-object v1, v0, Ldio;->w:Ldfy;

    .line 101
    .line 102
    iget-object v2, v0, Ldio;->n:Landroid/graphics/Paint;

    .line 103
    .line 104
    if-eqz v1, :cond_3

    .line 105
    .line 106
    invoke-virtual {v1}, Ldfy;->e()Ljava/lang/Object;

    .line 107
    .line 108
    .line 109
    move-result-object v1

    .line 110
    check-cast v1, Ljava/lang/Integer;

    .line 111
    .line 112
    invoke-virtual {v1}, Ljava/lang/Integer;->intValue()I

    .line 113
    .line 114
    .line 115
    move-result v1

    .line 116
    invoke-virtual {v2, v1}, Landroid/graphics/Paint;->setColor(I)V

    .line 117
    .line 118
    .line 119
    goto :goto_1

    .line 120
    :cond_3
    iget v1, v8, Ldgt;->h:I

    .line 121
    .line 122
    invoke-virtual {v2, v1}, Landroid/graphics/Paint;->setColor(I)V

    .line 123
    .line 124
    .line 125
    :goto_1
    iget-object v1, v0, Ldio;->g:Ldgo;

    .line 126
    .line 127
    iget-object v1, v1, Ldgo;->e:Ldfy;

    .line 128
    .line 129
    const/16 v2, 0x64

    .line 130
    .line 131
    if-nez v1, :cond_4

    .line 132
    .line 133
    move v1, v2

    .line 134
    goto :goto_2

    .line 135
    :cond_4
    invoke-virtual {v1}, Ldfy;->e()Ljava/lang/Object;

    .line 136
    .line 137
    .line 138
    move-result-object v1

    .line 139
    check-cast v1, Ljava/lang/Integer;

    .line 140
    .line 141
    invoke-virtual {v1}, Ljava/lang/Integer;->intValue()I

    .line 142
    .line 143
    .line 144
    move-result v1

    .line 145
    :goto_2
    mul-int/lit16 v1, v1, 0xff

    .line 146
    .line 147
    div-int/2addr v1, v2

    .line 148
    mul-int v1, v1, p3

    .line 149
    .line 150
    iget-object v10, v0, Ldio;->m:Landroid/graphics/Paint;

    .line 151
    .line 152
    div-int/lit16 v1, v1, 0xff

    .line 153
    .line 154
    invoke-virtual {v10, v1}, Landroid/graphics/Paint;->setAlpha(I)V

    .line 155
    .line 156
    .line 157
    iget-object v11, v0, Ldio;->n:Landroid/graphics/Paint;

    .line 158
    .line 159
    invoke-virtual {v11, v1}, Landroid/graphics/Paint;->setAlpha(I)V

    .line 160
    .line 161
    .line 162
    iget-object v1, v0, Ldio;->z:Ldfy;

    .line 163
    .line 164
    if-eqz v1, :cond_5

    .line 165
    .line 166
    invoke-virtual {v1}, Ldfy;->e()Ljava/lang/Object;

    .line 167
    .line 168
    .line 169
    move-result-object v1

    .line 170
    check-cast v1, Ljava/lang/Float;

    .line 171
    .line 172
    invoke-virtual {v1}, Ljava/lang/Float;->floatValue()F

    .line 173
    .line 174
    .line 175
    move-result v1

    .line 176
    invoke-virtual {v11, v1}, Landroid/graphics/Paint;->setStrokeWidth(F)V

    .line 177
    .line 178
    .line 179
    goto :goto_3

    .line 180
    :cond_5
    iget-object v1, v0, Ldio;->y:Ldfy;

    .line 181
    .line 182
    if-eqz v1, :cond_6

    .line 183
    .line 184
    invoke-virtual {v1}, Ldfy;->e()Ljava/lang/Object;

    .line 185
    .line 186
    .line 187
    move-result-object v1

    .line 188
    check-cast v1, Ljava/lang/Float;

    .line 189
    .line 190
    invoke-virtual {v1}, Ljava/lang/Float;->floatValue()F

    .line 191
    .line 192
    .line 193
    move-result v1

    .line 194
    invoke-virtual {v11, v1}, Landroid/graphics/Paint;->setStrokeWidth(F)V

    .line 195
    .line 196
    .line 197
    goto :goto_3

    .line 198
    :cond_6
    iget v1, v8, Ldgt;->i:F

    .line 199
    .line 200
    sget-object v2, Ldkn;->a:Ljava/lang/ThreadLocal;

    .line 201
    .line 202
    invoke-static {}, Landroid/content/res/Resources;->getSystem()Landroid/content/res/Resources;

    .line 203
    .line 204
    .line 205
    move-result-object v2

    .line 206
    invoke-virtual {v2}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    .line 207
    .line 208
    .line 209
    move-result-object v2

    .line 210
    iget v2, v2, Landroid/util/DisplayMetrics;->density:F

    .line 211
    .line 212
    mul-float/2addr v1, v2

    .line 213
    invoke-virtual {v11, v1}, Landroid/graphics/Paint;->setStrokeWidth(F)V

    .line 214
    .line 215
    .line 216
    :goto_3
    iget-object v12, v0, Ldio;->s:Lden;

    .line 217
    .line 218
    iget-object v1, v12, Lden;->t:Lgna;

    .line 219
    .line 220
    const/high16 v4, 0x41200000    # 10.0f

    .line 221
    .line 222
    const/high16 v5, 0x42c80000    # 100.0f

    .line 223
    .line 224
    if-nez v1, :cond_13

    .line 225
    .line 226
    iget-object v1, v12, Lden;->a:Ldec;

    .line 227
    .line 228
    iget-object v1, v1, Ldec;->f:Lbas;

    .line 229
    .line 230
    invoke-virtual {v1}, Lbas;->b()I

    .line 231
    .line 232
    .line 233
    move-result v1

    .line 234
    if-lez v1, :cond_13

    .line 235
    .line 236
    iget-object v1, v0, Ldio;->C:Ldfy;

    .line 237
    .line 238
    if-eqz v1, :cond_7

    .line 239
    .line 240
    invoke-virtual {v1}, Ldfy;->e()Ljava/lang/Object;

    .line 241
    .line 242
    .line 243
    move-result-object v1

    .line 244
    check-cast v1, Ljava/lang/Float;

    .line 245
    .line 246
    invoke-virtual {v1}, Ljava/lang/Float;->floatValue()F

    .line 247
    .line 248
    .line 249
    move-result v1

    .line 250
    goto :goto_4

    .line 251
    :cond_7
    iget v1, v8, Ldgt;->c:F

    .line 252
    .line 253
    :goto_4
    div-float/2addr v1, v5

    .line 254
    invoke-static/range {p2 .. p2}, Ldkn;->b(Landroid/graphics/Matrix;)F

    .line 255
    .line 256
    .line 257
    iget-object v5, v8, Ldgt;->a:Ljava/lang/String;

    .line 258
    .line 259
    invoke-static {v5}, Ldio;->x(Ljava/lang/String;)Ljava/util/List;

    .line 260
    .line 261
    .line 262
    move-result-object v15

    .line 263
    invoke-interface {v15}, Ljava/util/List;->size()I

    .line 264
    .line 265
    .line 266
    move-result v5

    .line 267
    iget v6, v8, Ldgt;->d:I

    .line 268
    .line 269
    int-to-float v6, v6

    .line 270
    div-float/2addr v6, v4

    .line 271
    iget-object v4, v0, Ldio;->B:Ldfy;

    .line 272
    .line 273
    if-eqz v4, :cond_8

    .line 274
    .line 275
    invoke-virtual {v4}, Ldfy;->e()Ljava/lang/Object;

    .line 276
    .line 277
    .line 278
    move-result-object v4

    .line 279
    check-cast v4, Ljava/lang/Float;

    .line 280
    .line 281
    invoke-virtual {v4}, Ljava/lang/Float;->floatValue()F

    .line 282
    .line 283
    .line 284
    move-result v4

    .line 285
    goto :goto_5

    .line 286
    :cond_8
    iget-object v4, v0, Ldio;->A:Ldfy;

    .line 287
    .line 288
    if-eqz v4, :cond_9

    .line 289
    .line 290
    invoke-virtual {v4}, Ldfy;->e()Ljava/lang/Object;

    .line 291
    .line 292
    .line 293
    move-result-object v4

    .line 294
    check-cast v4, Ljava/lang/Float;

    .line 295
    .line 296
    invoke-virtual {v4}, Ljava/lang/Float;->floatValue()F

    .line 297
    .line 298
    .line 299
    move-result v4

    .line 300
    :goto_5
    add-float/2addr v6, v4

    .line 301
    :cond_9
    const/4 v2, 0x0

    .line 302
    const/16 v16, -0x1

    .line 303
    .line 304
    :goto_6
    if-ge v2, v5, :cond_2f

    .line 305
    .line 306
    invoke-interface {v15, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 307
    .line 308
    .line 309
    move-result-object v4

    .line 310
    check-cast v4, Ljava/lang/String;

    .line 311
    .line 312
    iget-object v13, v8, Ldgt;->l:Landroid/graphics/PointF;

    .line 313
    .line 314
    if-nez v13, :cond_a

    .line 315
    .line 316
    const/4 v13, 0x0

    .line 317
    goto :goto_7

    .line 318
    :cond_a
    iget v13, v13, Landroid/graphics/PointF;->x:F

    .line 319
    .line 320
    :goto_7
    move/from16 v17, v5

    .line 321
    .line 322
    move v5, v6

    .line 323
    const/4 v6, 0x1

    .line 324
    move-object/from16 v25, v4

    .line 325
    .line 326
    move v4, v1

    .line 327
    move-object/from16 v1, v25

    .line 328
    .line 329
    move/from16 v25, v13

    .line 330
    .line 331
    move v13, v2

    .line 332
    move/from16 v2, v25

    .line 333
    .line 334
    invoke-direct/range {v0 .. v6}, Ldio;->t(Ljava/lang/String;FLdgu;FFZ)Ljava/util/List;

    .line 335
    .line 336
    .line 337
    move-result-object v1

    .line 338
    const/4 v2, 0x0

    .line 339
    :goto_8
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 340
    .line 341
    .line 342
    move-result v6

    .line 343
    if-ge v2, v6, :cond_12

    .line 344
    .line 345
    invoke-interface {v1, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 346
    .line 347
    .line 348
    move-result-object v6

    .line 349
    check-cast v6, Ldin;

    .line 350
    .line 351
    add-int/lit8 v14, v16, 0x1

    .line 352
    .line 353
    invoke-virtual {v7}, Landroid/graphics/Canvas;->save()I

    .line 354
    .line 355
    .line 356
    move-object/from16 p2, v1

    .line 357
    .line 358
    iget v1, v6, Ldin;->b:F

    .line 359
    .line 360
    invoke-direct {v0, v7, v8, v14, v1}, Ldio;->u(Landroid/graphics/Canvas;Ldgt;IF)Z

    .line 361
    .line 362
    .line 363
    move-result v1

    .line 364
    if-eqz v1, :cond_10

    .line 365
    .line 366
    iget-object v1, v6, Ldin;->a:Ljava/lang/String;

    .line 367
    .line 368
    move/from16 v18, v2

    .line 369
    .line 370
    const/4 v6, 0x0

    .line 371
    :goto_9
    invoke-virtual {v1}, Ljava/lang/String;->length()I

    .line 372
    .line 373
    .line 374
    move-result v2

    .line 375
    if-ge v6, v2, :cond_11

    .line 376
    .line 377
    invoke-virtual {v1, v6}, Ljava/lang/String;->charAt(I)C

    .line 378
    .line 379
    .line 380
    move-result v2

    .line 381
    move-object/from16 v16, v1

    .line 382
    .line 383
    iget-object v1, v3, Ldgu;->a:Ljava/lang/String;

    .line 384
    .line 385
    move-object/from16 v19, v1

    .line 386
    .line 387
    iget-object v1, v3, Ldgu;->c:Ljava/lang/String;

    .line 388
    .line 389
    mul-int/lit8 v2, v2, 0x1f

    .line 390
    .line 391
    invoke-virtual/range {v19 .. v19}, Ljava/lang/String;->hashCode()I

    .line 392
    .line 393
    .line 394
    move-result v19

    .line 395
    add-int v2, v2, v19

    .line 396
    .line 397
    mul-int/lit8 v2, v2, 0x1f

    .line 398
    .line 399
    invoke-virtual {v1}, Ljava/lang/String;->hashCode()I

    .line 400
    .line 401
    .line 402
    move-result v1

    .line 403
    add-int/2addr v2, v1

    .line 404
    iget-object v1, v9, Ldec;->f:Lbas;

    .line 405
    .line 406
    invoke-static {v1, v2}, Lbat;->a(Lbas;I)Ljava/lang/Object;

    .line 407
    .line 408
    .line 409
    move-result-object v1

    .line 410
    check-cast v1, Ldgv;

    .line 411
    .line 412
    if-nez v1, :cond_b

    .line 413
    .line 414
    move/from16 v19, v5

    .line 415
    .line 416
    move/from16 v20, v6

    .line 417
    .line 418
    move/from16 v21, v13

    .line 419
    .line 420
    move/from16 v22, v14

    .line 421
    .line 422
    goto/16 :goto_e

    .line 423
    .line 424
    :cond_b
    iget-object v2, v0, Ldio;->o:Ljava/util/Map;

    .line 425
    .line 426
    invoke-interface {v2, v1}, Ljava/util/Map;->containsKey(Ljava/lang/Object;)Z

    .line 427
    .line 428
    .line 429
    move-result v19

    .line 430
    if-eqz v19, :cond_c

    .line 431
    .line 432
    invoke-interface {v2, v1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 433
    .line 434
    .line 435
    move-result-object v2

    .line 436
    check-cast v2, Ljava/util/List;

    .line 437
    .line 438
    move/from16 v19, v5

    .line 439
    .line 440
    move/from16 v20, v6

    .line 441
    .line 442
    move/from16 v21, v13

    .line 443
    .line 444
    move/from16 v22, v14

    .line 445
    .line 446
    goto :goto_b

    .line 447
    :cond_c
    move/from16 v19, v5

    .line 448
    .line 449
    iget-object v5, v1, Ldgv;->a:Ljava/util/List;

    .line 450
    .line 451
    move/from16 v20, v6

    .line 452
    .line 453
    invoke-interface {v5}, Ljava/util/List;->size()I

    .line 454
    .line 455
    .line 456
    move-result v6

    .line 457
    move/from16 v21, v13

    .line 458
    .line 459
    new-instance v13, Ljava/util/ArrayList;

    .line 460
    .line 461
    invoke-direct {v13, v6}, Ljava/util/ArrayList;-><init>(I)V

    .line 462
    .line 463
    .line 464
    move/from16 v22, v14

    .line 465
    .line 466
    const/4 v14, 0x0

    .line 467
    :goto_a
    if-ge v14, v6, :cond_d

    .line 468
    .line 469
    invoke-interface {v5, v14}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 470
    .line 471
    .line 472
    move-result-object v23

    .line 473
    move-object/from16 v24, v5

    .line 474
    .line 475
    move-object/from16 v5, v23

    .line 476
    .line 477
    check-cast v5, Ldia;

    .line 478
    .line 479
    move/from16 v23, v6

    .line 480
    .line 481
    new-instance v6, Ldfc;

    .line 482
    .line 483
    invoke-direct {v6, v12, v0, v5, v9}, Ldfc;-><init>(Lden;Ldif;Ldia;Ldec;)V

    .line 484
    .line 485
    .line 486
    invoke-interface {v13, v6}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 487
    .line 488
    .line 489
    add-int/lit8 v14, v14, 0x1

    .line 490
    .line 491
    move/from16 v6, v23

    .line 492
    .line 493
    move-object/from16 v5, v24

    .line 494
    .line 495
    goto :goto_a

    .line 496
    :cond_d
    invoke-interface {v2, v1, v13}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 497
    .line 498
    .line 499
    move-object v2, v13

    .line 500
    :goto_b
    const/4 v5, 0x0

    .line 501
    :goto_c
    invoke-interface {v2}, Ljava/util/List;->size()I

    .line 502
    .line 503
    .line 504
    move-result v6

    .line 505
    if-ge v5, v6, :cond_f

    .line 506
    .line 507
    invoke-interface {v2, v5}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 508
    .line 509
    .line 510
    move-result-object v6

    .line 511
    check-cast v6, Ldfc;

    .line 512
    .line 513
    invoke-virtual {v6}, Ldfc;->i()Landroid/graphics/Path;

    .line 514
    .line 515
    .line 516
    move-result-object v6

    .line 517
    iget-object v13, v0, Ldio;->k:Landroid/graphics/RectF;

    .line 518
    .line 519
    const/4 v14, 0x0

    .line 520
    invoke-virtual {v6, v13, v14}, Landroid/graphics/Path;->computeBounds(Landroid/graphics/RectF;Z)V

    .line 521
    .line 522
    .line 523
    iget-object v13, v0, Ldio;->l:Landroid/graphics/Matrix;

    .line 524
    .line 525
    invoke-virtual {v13}, Landroid/graphics/Matrix;->reset()V

    .line 526
    .line 527
    .line 528
    iget v14, v8, Ldgt;->f:F

    .line 529
    .line 530
    neg-float v14, v14

    .line 531
    invoke-static {}, Landroid/content/res/Resources;->getSystem()Landroid/content/res/Resources;

    .line 532
    .line 533
    .line 534
    move-result-object v23

    .line 535
    move-object/from16 v24, v2

    .line 536
    .line 537
    invoke-virtual/range {v23 .. v23}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    .line 538
    .line 539
    .line 540
    move-result-object v2

    .line 541
    iget v2, v2, Landroid/util/DisplayMetrics;->density:F

    .line 542
    .line 543
    mul-float/2addr v14, v2

    .line 544
    const/4 v2, 0x0

    .line 545
    invoke-virtual {v13, v2, v14}, Landroid/graphics/Matrix;->preTranslate(FF)Z

    .line 546
    .line 547
    .line 548
    invoke-virtual {v13, v4, v4}, Landroid/graphics/Matrix;->preScale(FF)Z

    .line 549
    .line 550
    .line 551
    invoke-virtual {v6, v13}, Landroid/graphics/Path;->transform(Landroid/graphics/Matrix;)V

    .line 552
    .line 553
    .line 554
    iget-boolean v2, v8, Ldgt;->j:Z

    .line 555
    .line 556
    if-eqz v2, :cond_e

    .line 557
    .line 558
    invoke-static {v6, v10, v7}, Ldio;->w(Landroid/graphics/Path;Landroid/graphics/Paint;Landroid/graphics/Canvas;)V

    .line 559
    .line 560
    .line 561
    invoke-static {v6, v11, v7}, Ldio;->w(Landroid/graphics/Path;Landroid/graphics/Paint;Landroid/graphics/Canvas;)V

    .line 562
    .line 563
    .line 564
    goto :goto_d

    .line 565
    :cond_e
    invoke-static {v6, v11, v7}, Ldio;->w(Landroid/graphics/Path;Landroid/graphics/Paint;Landroid/graphics/Canvas;)V

    .line 566
    .line 567
    .line 568
    invoke-static {v6, v10, v7}, Ldio;->w(Landroid/graphics/Path;Landroid/graphics/Paint;Landroid/graphics/Canvas;)V

    .line 569
    .line 570
    .line 571
    :goto_d
    add-int/lit8 v5, v5, 0x1

    .line 572
    .line 573
    move-object/from16 v2, v24

    .line 574
    .line 575
    goto :goto_c

    .line 576
    :cond_f
    iget-wide v1, v1, Ldgv;->b:D

    .line 577
    .line 578
    double-to-float v1, v1

    .line 579
    mul-float/2addr v1, v4

    .line 580
    invoke-static {}, Landroid/content/res/Resources;->getSystem()Landroid/content/res/Resources;

    .line 581
    .line 582
    .line 583
    move-result-object v2

    .line 584
    invoke-virtual {v2}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    .line 585
    .line 586
    .line 587
    move-result-object v2

    .line 588
    iget v2, v2, Landroid/util/DisplayMetrics;->density:F

    .line 589
    .line 590
    mul-float/2addr v1, v2

    .line 591
    add-float v1, v1, v19

    .line 592
    .line 593
    const/4 v2, 0x0

    .line 594
    invoke-virtual {v7, v1, v2}, Landroid/graphics/Canvas;->translate(FF)V

    .line 595
    .line 596
    .line 597
    :goto_e
    add-int/lit8 v6, v20, 0x1

    .line 598
    .line 599
    move-object/from16 v1, v16

    .line 600
    .line 601
    move/from16 v5, v19

    .line 602
    .line 603
    move/from16 v13, v21

    .line 604
    .line 605
    move/from16 v14, v22

    .line 606
    .line 607
    goto/16 :goto_9

    .line 608
    .line 609
    :cond_10
    move/from16 v18, v2

    .line 610
    .line 611
    :cond_11
    move/from16 v19, v5

    .line 612
    .line 613
    move/from16 v21, v13

    .line 614
    .line 615
    move/from16 v22, v14

    .line 616
    .line 617
    invoke-virtual {v7}, Landroid/graphics/Canvas;->restore()V

    .line 618
    .line 619
    .line 620
    add-int/lit8 v2, v18, 0x1

    .line 621
    .line 622
    move-object/from16 v1, p2

    .line 623
    .line 624
    move/from16 v5, v19

    .line 625
    .line 626
    move/from16 v13, v21

    .line 627
    .line 628
    move/from16 v16, v22

    .line 629
    .line 630
    goto/16 :goto_8

    .line 631
    .line 632
    :cond_12
    move/from16 v19, v5

    .line 633
    .line 634
    move/from16 v21, v13

    .line 635
    .line 636
    add-int/lit8 v2, v21, 0x1

    .line 637
    .line 638
    move v1, v4

    .line 639
    move/from16 v5, v17

    .line 640
    .line 641
    move/from16 v6, v19

    .line 642
    .line 643
    goto/16 :goto_6

    .line 644
    .line 645
    :cond_13
    iget-object v1, v0, Ldio;->D:Ldfy;

    .line 646
    .line 647
    if-eqz v1, :cond_14

    .line 648
    .line 649
    invoke-virtual {v1}, Ldfy;->e()Ljava/lang/Object;

    .line 650
    .line 651
    .line 652
    move-result-object v1

    .line 653
    check-cast v1, Landroid/graphics/Typeface;

    .line 654
    .line 655
    if-eqz v1, :cond_14

    .line 656
    .line 657
    move/from16 v18, v4

    .line 658
    .line 659
    move/from16 v19, v5

    .line 660
    .line 661
    goto/16 :goto_13

    .line 662
    .line 663
    :cond_14
    invoke-virtual {v12}, Lden;->f()Ldgq;

    .line 664
    .line 665
    .line 666
    move-result-object v1

    .line 667
    const/4 v6, 0x0

    .line 668
    if-eqz v1, :cond_1f

    .line 669
    .line 670
    iget-object v9, v3, Ldgu;->a:Ljava/lang/String;

    .line 671
    .line 672
    iget-object v13, v3, Ldgu;->c:Ljava/lang/String;

    .line 673
    .line 674
    iget-object v14, v1, Ldgq;->a:Ldgz;

    .line 675
    .line 676
    iput-object v9, v14, Ldgz;->a:Ljava/lang/Object;

    .line 677
    .line 678
    iput-object v13, v14, Ldgz;->b:Ljava/lang/Object;

    .line 679
    .line 680
    iget-object v15, v1, Ldgq;->b:Ljava/util/Map;

    .line 681
    .line 682
    invoke-interface {v15, v14}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 683
    .line 684
    .line 685
    move-result-object v16

    .line 686
    check-cast v16, Landroid/graphics/Typeface;

    .line 687
    .line 688
    if-nez v16, :cond_1e

    .line 689
    .line 690
    iget-object v2, v1, Ldgq;->c:Ljava/util/Map;

    .line 691
    .line 692
    invoke-interface {v2, v9}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 693
    .line 694
    .line 695
    move-result-object v16

    .line 696
    check-cast v16, Landroid/graphics/Typeface;

    .line 697
    .line 698
    move/from16 v18, v4

    .line 699
    .line 700
    if-eqz v16, :cond_15

    .line 701
    .line 702
    move/from16 v19, v5

    .line 703
    .line 704
    move-object/from16 v1, v16

    .line 705
    .line 706
    goto :goto_10

    .line 707
    :cond_15
    iget-object v4, v1, Ldgq;->f:Lacjv;

    .line 708
    .line 709
    if-eqz v4, :cond_16

    .line 710
    .line 711
    iget-object v4, v4, Lacjv;->a:Ljava/lang/Object;

    .line 712
    .line 713
    check-cast v4, Landroid/widget/TextView;

    .line 714
    .line 715
    invoke-virtual {v4}, Landroid/widget/TextView;->getTypeface()Landroid/graphics/Typeface;

    .line 716
    .line 717
    .line 718
    move-result-object v4

    .line 719
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 720
    .line 721
    .line 722
    move-result-object v4

    .line 723
    move-object v6, v4

    .line 724
    check-cast v6, Landroid/graphics/Typeface;

    .line 725
    .line 726
    :cond_16
    iget-object v4, v3, Ldgu;->d:Landroid/graphics/Typeface;

    .line 727
    .line 728
    if-eqz v4, :cond_17

    .line 729
    .line 730
    move-object v1, v4

    .line 731
    move/from16 v19, v5

    .line 732
    .line 733
    goto :goto_10

    .line 734
    :cond_17
    if-nez v6, :cond_18

    .line 735
    .line 736
    iget-object v4, v1, Ldgq;->e:Ljava/lang/String;

    .line 737
    .line 738
    new-instance v6, Ljava/lang/StringBuilder;

    .line 739
    .line 740
    move/from16 v19, v5

    .line 741
    .line 742
    const-string v5, "fonts/"

    .line 743
    .line 744
    invoke-direct {v6, v5}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 745
    .line 746
    .line 747
    invoke-virtual {v6, v9}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 748
    .line 749
    .line 750
    invoke-virtual {v6, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 751
    .line 752
    .line 753
    invoke-virtual {v6}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 754
    .line 755
    .line 756
    move-result-object v4

    .line 757
    iget-object v1, v1, Ldgq;->d:Landroid/content/res/AssetManager;

    .line 758
    .line 759
    invoke-static {v1, v4}, Landroid/graphics/Typeface;->createFromAsset(Landroid/content/res/AssetManager;Ljava/lang/String;)Landroid/graphics/Typeface;

    .line 760
    .line 761
    .line 762
    move-result-object v1

    .line 763
    goto :goto_f

    .line 764
    :cond_18
    move/from16 v19, v5

    .line 765
    .line 766
    move-object v1, v6

    .line 767
    :goto_f
    invoke-interface {v2, v9, v1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 768
    .line 769
    .line 770
    :goto_10
    const-string v2, "Italic"

    .line 771
    .line 772
    invoke-virtual {v13, v2}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    .line 773
    .line 774
    .line 775
    move-result v2

    .line 776
    const-string v4, "Bold"

    .line 777
    .line 778
    invoke-virtual {v13, v4}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    .line 779
    .line 780
    .line 781
    move-result v4

    .line 782
    if-eqz v2, :cond_1a

    .line 783
    .line 784
    if-eqz v4, :cond_19

    .line 785
    .line 786
    const/4 v2, 0x3

    .line 787
    goto :goto_11

    .line 788
    :cond_19
    const/4 v4, 0x0

    .line 789
    :cond_1a
    if-eqz v2, :cond_1b

    .line 790
    .line 791
    const/4 v2, 0x2

    .line 792
    goto :goto_11

    .line 793
    :cond_1b
    if-eqz v4, :cond_1c

    .line 794
    .line 795
    const/4 v2, 0x1

    .line 796
    goto :goto_11

    .line 797
    :cond_1c
    const/4 v2, 0x0

    .line 798
    :goto_11
    invoke-virtual {v1}, Landroid/graphics/Typeface;->getStyle()I

    .line 799
    .line 800
    .line 801
    move-result v4

    .line 802
    if-eq v4, v2, :cond_1d

    .line 803
    .line 804
    invoke-static {v1, v2}, Landroid/graphics/Typeface;->create(Landroid/graphics/Typeface;I)Landroid/graphics/Typeface;

    .line 805
    .line 806
    .line 807
    move-result-object v1

    .line 808
    :cond_1d
    invoke-interface {v15, v14, v1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 809
    .line 810
    .line 811
    goto :goto_12

    .line 812
    :cond_1e
    move/from16 v18, v4

    .line 813
    .line 814
    move/from16 v19, v5

    .line 815
    .line 816
    move-object/from16 v1, v16

    .line 817
    .line 818
    goto :goto_12

    .line 819
    :cond_1f
    move/from16 v18, v4

    .line 820
    .line 821
    move/from16 v19, v5

    .line 822
    .line 823
    move-object v1, v6

    .line 824
    :goto_12
    if-nez v1, :cond_20

    .line 825
    .line 826
    iget-object v1, v3, Ldgu;->d:Landroid/graphics/Typeface;

    .line 827
    .line 828
    :cond_20
    :goto_13
    if-eqz v1, :cond_2f

    .line 829
    .line 830
    iget-object v2, v8, Ldgt;->a:Ljava/lang/String;

    .line 831
    .line 832
    iget-object v4, v12, Lden;->t:Lgna;

    .line 833
    .line 834
    if-eqz v4, :cond_22

    .line 835
    .line 836
    invoke-virtual {v0}, Ldif;->g()Ljava/lang/String;

    .line 837
    .line 838
    .line 839
    iget-object v4, v4, Lgna;->b:Ljava/lang/Object;

    .line 840
    .line 841
    invoke-interface {v4, v2}, Ljava/util/Map;->containsKey(Ljava/lang/Object;)Z

    .line 842
    .line 843
    .line 844
    move-result v5

    .line 845
    if-eqz v5, :cond_21

    .line 846
    .line 847
    invoke-interface {v4, v2}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 848
    .line 849
    .line 850
    move-result-object v2

    .line 851
    check-cast v2, Ljava/lang/String;

    .line 852
    .line 853
    goto :goto_14

    .line 854
    :cond_21
    invoke-interface {v4, v2, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 855
    .line 856
    .line 857
    :cond_22
    :goto_14
    invoke-virtual {v10, v1}, Landroid/graphics/Paint;->setTypeface(Landroid/graphics/Typeface;)Landroid/graphics/Typeface;

    .line 858
    .line 859
    .line 860
    iget-object v1, v0, Ldio;->C:Ldfy;

    .line 861
    .line 862
    if-eqz v1, :cond_23

    .line 863
    .line 864
    invoke-virtual {v1}, Ldfy;->e()Ljava/lang/Object;

    .line 865
    .line 866
    .line 867
    move-result-object v1

    .line 868
    check-cast v1, Ljava/lang/Float;

    .line 869
    .line 870
    invoke-virtual {v1}, Ljava/lang/Float;->floatValue()F

    .line 871
    .line 872
    .line 873
    move-result v1

    .line 874
    goto :goto_15

    .line 875
    :cond_23
    iget v1, v8, Ldgt;->c:F

    .line 876
    .line 877
    :goto_15
    sget-object v4, Ldkn;->a:Ljava/lang/ThreadLocal;

    .line 878
    .line 879
    invoke-static {}, Landroid/content/res/Resources;->getSystem()Landroid/content/res/Resources;

    .line 880
    .line 881
    .line 882
    move-result-object v4

    .line 883
    invoke-virtual {v4}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    .line 884
    .line 885
    .line 886
    move-result-object v4

    .line 887
    iget v4, v4, Landroid/util/DisplayMetrics;->density:F

    .line 888
    .line 889
    mul-float/2addr v4, v1

    .line 890
    invoke-virtual {v10, v4}, Landroid/graphics/Paint;->setTextSize(F)V

    .line 891
    .line 892
    .line 893
    invoke-virtual {v10}, Landroid/graphics/Paint;->getTypeface()Landroid/graphics/Typeface;

    .line 894
    .line 895
    .line 896
    move-result-object v4

    .line 897
    invoke-virtual {v11, v4}, Landroid/graphics/Paint;->setTypeface(Landroid/graphics/Typeface;)Landroid/graphics/Typeface;

    .line 898
    .line 899
    .line 900
    invoke-virtual {v10}, Landroid/graphics/Paint;->getTextSize()F

    .line 901
    .line 902
    .line 903
    move-result v4

    .line 904
    invoke-virtual {v11, v4}, Landroid/graphics/Paint;->setTextSize(F)V

    .line 905
    .line 906
    .line 907
    iget v4, v8, Ldgt;->d:I

    .line 908
    .line 909
    int-to-float v4, v4

    .line 910
    div-float v4, v4, v18

    .line 911
    .line 912
    iget-object v5, v0, Ldio;->B:Ldfy;

    .line 913
    .line 914
    if-eqz v5, :cond_24

    .line 915
    .line 916
    invoke-virtual {v5}, Ldfy;->e()Ljava/lang/Object;

    .line 917
    .line 918
    .line 919
    move-result-object v5

    .line 920
    check-cast v5, Ljava/lang/Float;

    .line 921
    .line 922
    invoke-virtual {v5}, Ljava/lang/Float;->floatValue()F

    .line 923
    .line 924
    .line 925
    move-result v5

    .line 926
    goto :goto_16

    .line 927
    :cond_24
    iget-object v5, v0, Ldio;->A:Ldfy;

    .line 928
    .line 929
    if-eqz v5, :cond_25

    .line 930
    .line 931
    invoke-virtual {v5}, Ldfy;->e()Ljava/lang/Object;

    .line 932
    .line 933
    .line 934
    move-result-object v5

    .line 935
    check-cast v5, Ljava/lang/Float;

    .line 936
    .line 937
    invoke-virtual {v5}, Ljava/lang/Float;->floatValue()F

    .line 938
    .line 939
    .line 940
    move-result v5

    .line 941
    :goto_16
    add-float/2addr v4, v5

    .line 942
    :cond_25
    invoke-static {}, Landroid/content/res/Resources;->getSystem()Landroid/content/res/Resources;

    .line 943
    .line 944
    .line 945
    move-result-object v5

    .line 946
    invoke-virtual {v5}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    .line 947
    .line 948
    .line 949
    move-result-object v5

    .line 950
    iget v5, v5, Landroid/util/DisplayMetrics;->density:F

    .line 951
    .line 952
    mul-float/2addr v4, v5

    .line 953
    mul-float/2addr v4, v1

    .line 954
    div-float v5, v4, v19

    .line 955
    .line 956
    invoke-static {v2}, Ldio;->x(Ljava/lang/String;)Ljava/util/List;

    .line 957
    .line 958
    .line 959
    move-result-object v9

    .line 960
    invoke-interface {v9}, Ljava/util/List;->size()I

    .line 961
    .line 962
    .line 963
    move-result v12

    .line 964
    const/4 v14, 0x0

    .line 965
    const/16 v17, -0x1

    .line 966
    .line 967
    :goto_17
    if-ge v14, v12, :cond_2f

    .line 968
    .line 969
    invoke-interface {v9, v14}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 970
    .line 971
    .line 972
    move-result-object v1

    .line 973
    check-cast v1, Ljava/lang/String;

    .line 974
    .line 975
    iget-object v2, v8, Ldgt;->l:Landroid/graphics/PointF;

    .line 976
    .line 977
    if-nez v2, :cond_26

    .line 978
    .line 979
    const/4 v2, 0x0

    .line 980
    goto :goto_18

    .line 981
    :cond_26
    iget v2, v2, Landroid/graphics/PointF;->x:F

    .line 982
    .line 983
    :goto_18
    const/4 v4, 0x0

    .line 984
    const/4 v6, 0x0

    .line 985
    invoke-direct/range {v0 .. v6}, Ldio;->t(Ljava/lang/String;FLdgu;FFZ)Ljava/util/List;

    .line 986
    .line 987
    .line 988
    move-result-object v1

    .line 989
    const/4 v2, 0x0

    .line 990
    :goto_19
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 991
    .line 992
    .line 993
    move-result v4

    .line 994
    if-ge v2, v4, :cond_2e

    .line 995
    .line 996
    invoke-interface {v1, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 997
    .line 998
    .line 999
    move-result-object v4

    .line 1000
    check-cast v4, Ldin;

    .line 1001
    .line 1002
    add-int/lit8 v6, v17, 0x1

    .line 1003
    .line 1004
    invoke-virtual {v7}, Landroid/graphics/Canvas;->save()I

    .line 1005
    .line 1006
    .line 1007
    iget v13, v4, Ldin;->b:F

    .line 1008
    .line 1009
    invoke-direct {v0, v7, v8, v6, v13}, Ldio;->u(Landroid/graphics/Canvas;Ldgt;IF)Z

    .line 1010
    .line 1011
    .line 1012
    move-result v13

    .line 1013
    if-eqz v13, :cond_2d

    .line 1014
    .line 1015
    iget-object v4, v4, Ldin;->a:Ljava/lang/String;

    .line 1016
    .line 1017
    const/4 v13, 0x0

    .line 1018
    :goto_1a
    invoke-virtual {v4}, Ljava/lang/String;->length()I

    .line 1019
    .line 1020
    .line 1021
    move-result v15

    .line 1022
    if-ge v13, v15, :cond_2d

    .line 1023
    .line 1024
    invoke-virtual {v4, v13}, Ljava/lang/String;->codePointAt(I)I

    .line 1025
    .line 1026
    .line 1027
    move-result v15

    .line 1028
    invoke-static {v15}, Ljava/lang/Character;->charCount(I)I

    .line 1029
    .line 1030
    .line 1031
    move-result v16

    .line 1032
    add-int v16, v13, v16

    .line 1033
    .line 1034
    move-object/from16 p2, v1

    .line 1035
    .line 1036
    move/from16 v1, v16

    .line 1037
    .line 1038
    move/from16 v16, v2

    .line 1039
    .line 1040
    :goto_1b
    invoke-virtual {v4}, Ljava/lang/String;->length()I

    .line 1041
    .line 1042
    .line 1043
    move-result v2

    .line 1044
    if-ge v1, v2, :cond_28

    .line 1045
    .line 1046
    invoke-virtual {v4, v1}, Ljava/lang/String;->codePointAt(I)I

    .line 1047
    .line 1048
    .line 1049
    move-result v2

    .line 1050
    move/from16 v17, v2

    .line 1051
    .line 1052
    invoke-static/range {v17 .. v17}, Ljava/lang/Character;->getType(I)I

    .line 1053
    .line 1054
    .line 1055
    move-result v2

    .line 1056
    move-object/from16 v18, v3

    .line 1057
    .line 1058
    const/16 v3, 0x10

    .line 1059
    .line 1060
    if-eq v2, v3, :cond_27

    .line 1061
    .line 1062
    invoke-static/range {v17 .. v17}, Ljava/lang/Character;->getType(I)I

    .line 1063
    .line 1064
    .line 1065
    move-result v2

    .line 1066
    const/16 v3, 0x1b

    .line 1067
    .line 1068
    if-eq v2, v3, :cond_27

    .line 1069
    .line 1070
    invoke-static/range {v17 .. v17}, Ljava/lang/Character;->getType(I)I

    .line 1071
    .line 1072
    .line 1073
    move-result v2

    .line 1074
    const/4 v3, 0x6

    .line 1075
    if-eq v2, v3, :cond_27

    .line 1076
    .line 1077
    invoke-static/range {v17 .. v17}, Ljava/lang/Character;->getType(I)I

    .line 1078
    .line 1079
    .line 1080
    move-result v2

    .line 1081
    const/16 v3, 0x1c

    .line 1082
    .line 1083
    if-eq v2, v3, :cond_27

    .line 1084
    .line 1085
    invoke-static/range {v17 .. v17}, Ljava/lang/Character;->getType(I)I

    .line 1086
    .line 1087
    .line 1088
    move-result v2

    .line 1089
    const/16 v3, 0x8

    .line 1090
    .line 1091
    if-eq v2, v3, :cond_27

    .line 1092
    .line 1093
    invoke-static/range {v17 .. v17}, Ljava/lang/Character;->getType(I)I

    .line 1094
    .line 1095
    .line 1096
    move-result v2

    .line 1097
    const/16 v3, 0x13

    .line 1098
    .line 1099
    if-ne v2, v3, :cond_29

    .line 1100
    .line 1101
    :cond_27
    invoke-static/range {v17 .. v17}, Ljava/lang/Character;->charCount(I)I

    .line 1102
    .line 1103
    .line 1104
    move-result v2

    .line 1105
    add-int/2addr v1, v2

    .line 1106
    mul-int/lit8 v15, v15, 0x1f

    .line 1107
    .line 1108
    add-int v15, v15, v17

    .line 1109
    .line 1110
    move-object/from16 v3, v18

    .line 1111
    .line 1112
    goto :goto_1b

    .line 1113
    :cond_28
    move-object/from16 v18, v3

    .line 1114
    .line 1115
    :cond_29
    iget-object v2, v0, Ldio;->p:Lbah;

    .line 1116
    .line 1117
    move v3, v5

    .line 1118
    move/from16 v17, v6

    .line 1119
    .line 1120
    int-to-long v5, v15

    .line 1121
    invoke-virtual {v2, v5, v6}, Lbah;->a(J)I

    .line 1122
    .line 1123
    .line 1124
    move-result v15

    .line 1125
    if-ltz v15, :cond_2a

    .line 1126
    .line 1127
    invoke-virtual {v2, v5, v6}, Lbah;->d(J)Ljava/lang/Object;

    .line 1128
    .line 1129
    .line 1130
    move-result-object v1

    .line 1131
    check-cast v1, Ljava/lang/String;

    .line 1132
    .line 1133
    goto :goto_1d

    .line 1134
    :cond_2a
    iget-object v15, v0, Ldio;->j:Ljava/lang/StringBuilder;

    .line 1135
    .line 1136
    const/4 v0, 0x0

    .line 1137
    invoke-virtual {v15, v0}, Ljava/lang/StringBuilder;->setLength(I)V

    .line 1138
    .line 1139
    .line 1140
    move v0, v13

    .line 1141
    :goto_1c
    if-ge v0, v1, :cond_2b

    .line 1142
    .line 1143
    move/from16 v19, v1

    .line 1144
    .line 1145
    invoke-virtual {v4, v0}, Ljava/lang/String;->codePointAt(I)I

    .line 1146
    .line 1147
    .line 1148
    move-result v1

    .line 1149
    invoke-virtual {v15, v1}, Ljava/lang/StringBuilder;->appendCodePoint(I)Ljava/lang/StringBuilder;

    .line 1150
    .line 1151
    .line 1152
    invoke-static {v1}, Ljava/lang/Character;->charCount(I)I

    .line 1153
    .line 1154
    .line 1155
    move-result v1

    .line 1156
    add-int/2addr v0, v1

    .line 1157
    move/from16 v1, v19

    .line 1158
    .line 1159
    goto :goto_1c

    .line 1160
    :cond_2b
    invoke-virtual {v15}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 1161
    .line 1162
    .line 1163
    move-result-object v1

    .line 1164
    invoke-virtual {v2, v5, v6, v1}, Lbah;->g(JLjava/lang/Object;)V

    .line 1165
    .line 1166
    .line 1167
    :goto_1d
    invoke-virtual {v1}, Ljava/lang/String;->length()I

    .line 1168
    .line 1169
    .line 1170
    move-result v0

    .line 1171
    add-int/2addr v13, v0

    .line 1172
    iget-boolean v0, v8, Ldgt;->j:Z

    .line 1173
    .line 1174
    if-eqz v0, :cond_2c

    .line 1175
    .line 1176
    invoke-static {v1, v10, v7}, Ldio;->v(Ljava/lang/String;Landroid/graphics/Paint;Landroid/graphics/Canvas;)V

    .line 1177
    .line 1178
    .line 1179
    invoke-static {v1, v11, v7}, Ldio;->v(Ljava/lang/String;Landroid/graphics/Paint;Landroid/graphics/Canvas;)V

    .line 1180
    .line 1181
    .line 1182
    goto :goto_1e

    .line 1183
    :cond_2c
    invoke-static {v1, v11, v7}, Ldio;->v(Ljava/lang/String;Landroid/graphics/Paint;Landroid/graphics/Canvas;)V

    .line 1184
    .line 1185
    .line 1186
    invoke-static {v1, v10, v7}, Ldio;->v(Ljava/lang/String;Landroid/graphics/Paint;Landroid/graphics/Canvas;)V

    .line 1187
    .line 1188
    .line 1189
    :goto_1e
    invoke-virtual {v10, v1}, Landroid/graphics/Paint;->measureText(Ljava/lang/String;)F

    .line 1190
    .line 1191
    .line 1192
    move-result v0

    .line 1193
    add-float/2addr v0, v3

    .line 1194
    const/4 v2, 0x0

    .line 1195
    invoke-virtual {v7, v0, v2}, Landroid/graphics/Canvas;->translate(FF)V

    .line 1196
    .line 1197
    .line 1198
    move-object/from16 v0, p0

    .line 1199
    .line 1200
    move-object/from16 v1, p2

    .line 1201
    .line 1202
    move v5, v3

    .line 1203
    move/from16 v2, v16

    .line 1204
    .line 1205
    move/from16 v6, v17

    .line 1206
    .line 1207
    move-object/from16 v3, v18

    .line 1208
    .line 1209
    goto/16 :goto_1a

    .line 1210
    .line 1211
    :cond_2d
    move-object/from16 p2, v1

    .line 1212
    .line 1213
    move/from16 v16, v2

    .line 1214
    .line 1215
    move-object/from16 v18, v3

    .line 1216
    .line 1217
    move v3, v5

    .line 1218
    move/from16 v17, v6

    .line 1219
    .line 1220
    invoke-virtual {v7}, Landroid/graphics/Canvas;->restore()V

    .line 1221
    .line 1222
    .line 1223
    add-int/lit8 v0, v16, 0x1

    .line 1224
    .line 1225
    move-object/from16 v1, p2

    .line 1226
    .line 1227
    move v2, v0

    .line 1228
    move v5, v3

    .line 1229
    move-object/from16 v3, v18

    .line 1230
    .line 1231
    move-object/from16 v0, p0

    .line 1232
    .line 1233
    goto/16 :goto_19

    .line 1234
    .line 1235
    :cond_2e
    move-object/from16 v18, v3

    .line 1236
    .line 1237
    add-int/lit8 v14, v14, 0x1

    .line 1238
    .line 1239
    move-object/from16 v0, p0

    .line 1240
    .line 1241
    move-object/from16 v3, v18

    .line 1242
    .line 1243
    goto/16 :goto_17

    .line 1244
    .line 1245
    :cond_2f
    invoke-virtual {v7}, Landroid/graphics/Canvas;->restore()V

    .line 1246
    .line 1247
    .line 1248
    :cond_30
    return-void
.end method
