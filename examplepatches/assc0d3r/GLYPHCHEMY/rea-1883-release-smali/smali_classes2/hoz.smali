.class public final Lhoz;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lbwb;

.field public static final b:Lbwb;


# instance fields
.field public final c:Landroid/support/v7/widget/RecyclerView;

.field public final d:Lhrn;

.field public e:Z

.field public f:Z

.field public g:Lbwe;

.field public h:Lbwe;

.field public i:Lbwe;

.field private final j:Ljava/util/List;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    new-instance v0, Lhox;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lhoz;->a:Lbwb;

    .line 7
    .line 8
    new-instance v0, Lhoy;

    .line 9
    .line 10
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 11
    .line 12
    .line 13
    sput-object v0, Lhoz;->b:Lbwb;

    .line 14
    .line 15
    return-void
.end method

.method public constructor <init>(Landroid/support/v7/widget/RecyclerView;Lhrn;Ljava/util/List;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lhoz;->c:Landroid/support/v7/widget/RecyclerView;

    .line 5
    .line 6
    iput-object p2, p0, Lhoz;->d:Lhrn;

    .line 7
    .line 8
    const/4 p1, 0x1

    .line 9
    iput-boolean p1, p0, Lhoz;->e:Z

    .line 10
    .line 11
    iput-object p3, p0, Lhoz;->j:Ljava/util/List;

    .line 12
    .line 13
    return-void
.end method

.method public static c(Landroid/view/View;II)V
    .locals 1

    .line 1
    invoke-virtual {p0}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    iput p1, v0, Landroid/view/ViewGroup$LayoutParams;->width:I

    .line 8
    .line 9
    iput p2, v0, Landroid/view/ViewGroup$LayoutParams;->height:I

    .line 10
    .line 11
    invoke-virtual {p0, v0}, Landroid/view/View;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 12
    .line 13
    .line 14
    invoke-virtual {p0}, Landroid/view/View;->requestLayout()V

    .line 15
    .line 16
    .line 17
    :cond_0
    return-void
.end method

.method static synthetic d([Ljava/lang/Object;Ljava/lang/Class;)Ljava/lang/String;
    .locals 4

    .line 1
    const-string v0, "status;errorCode;style"

    .line 2
    .line 3
    const-string v1, ";"

    .line 4
    .line 5
    invoke-virtual {v0, v1}, Ljava/lang/String;->split(Ljava/lang/String;)[Ljava/lang/String;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    new-instance v1, Ljava/lang/StringBuilder;

    .line 10
    .line 11
    invoke-direct {v1}, Ljava/lang/StringBuilder;-><init>()V

    .line 12
    .line 13
    .line 14
    invoke-virtual {p1}, Ljava/lang/Class;->getSimpleName()Ljava/lang/String;

    .line 15
    .line 16
    .line 17
    move-result-object p1

    .line 18
    invoke-virtual {v1, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 19
    .line 20
    .line 21
    const/16 p1, 0x5b

    .line 22
    .line 23
    invoke-virtual {v1, p1}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 24
    .line 25
    .line 26
    const/4 p1, 0x0

    .line 27
    :goto_0
    array-length v2, v0

    .line 28
    if-ge p1, v2, :cond_1

    .line 29
    .line 30
    aget-object v3, v0, p1

    .line 31
    .line 32
    invoke-virtual {v1, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 33
    .line 34
    .line 35
    const/16 v3, 0x3d

    .line 36
    .line 37
    invoke-virtual {v1, v3}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 38
    .line 39
    .line 40
    aget-object v3, p0, p1

    .line 41
    .line 42
    invoke-virtual {v1, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 43
    .line 44
    .line 45
    add-int/lit8 v2, v2, -0x1

    .line 46
    .line 47
    if-eq p1, v2, :cond_0

    .line 48
    .line 49
    const-string v2, ", "

    .line 50
    .line 51
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 52
    .line 53
    .line 54
    :cond_0
    add-int/lit8 p1, p1, 0x1

    .line 55
    .line 56
    goto :goto_0

    .line 57
    :cond_1
    const/16 p0, 0x5d

    .line 58
    .line 59
    invoke-virtual {v1, p0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 60
    .line 61
    .line 62
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 63
    .line 64
    .line 65
    move-result-object p0

    .line 66
    return-object p0
.end method

.method public static synthetic e(Landroid/view/View;Ljava/lang/String;)V
    .locals 3

    .line 1
    instance-of v0, p0, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    check-cast p0, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 6
    .line 7
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->e:Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 8
    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    new-instance v0, Lqgs;

    .line 12
    .line 13
    invoke-direct {v0}, Lqgs;-><init>()V

    .line 14
    .line 15
    .line 16
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->e:Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 17
    .line 18
    const-string v2, "softKey"

    .line 19
    .line 20
    invoke-static {v1, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 21
    .line 22
    .line 23
    invoke-virtual {v0, v1}, Lqgs;->p(Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;)V

    .line 24
    .line 25
    .line 26
    iput-object p1, v0, Lqgs;->b:Ljava/lang/String;

    .line 27
    .line 28
    invoke-virtual {v0}, Lqgs;->b()Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 29
    .line 30
    .line 31
    move-result-object p1

    .line 32
    invoke-virtual {p0, p1}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->c(Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;)V

    .line 33
    .line 34
    .line 35
    :cond_0
    return-void
.end method

.method public static synthetic f(Lovv;)Lhpq;
    .locals 10

    .line 1
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 2
    .line 3
    .line 4
    sget-object v8, Lhpp;->a:Lhpp;

    .line 5
    .line 6
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 7
    .line 8
    .line 9
    move-result-object v1

    .line 10
    iget-object v0, p0, Lovv;->f:Lj$/util/Optional;

    .line 11
    .line 12
    sget-object v2, Lovu;->e:Lovu;

    .line 13
    .line 14
    invoke-virtual {v0, v2}, Lj$/util/Optional;->orElse(Ljava/lang/Object;)Ljava/lang/Object;

    .line 15
    .line 16
    .line 17
    move-result-object v0

    .line 18
    move-object v6, v0

    .line 19
    check-cast v6, Lovu;

    .line 20
    .line 21
    iget-boolean v9, p0, Lovv;->l:Z

    .line 22
    .line 23
    iget-object v7, p0, Lovv;->k:Lovr;

    .line 24
    .line 25
    iget v5, p0, Lovv;->d:I

    .line 26
    .line 27
    iget-object v0, p0, Lovv;->g:Ljava/lang/String;

    .line 28
    .line 29
    iget-object v2, p0, Lovv;->b:Ljava/lang/String;

    .line 30
    .line 31
    iget-object v3, p0, Lovv;->c:Lj$/util/Optional;

    .line 32
    .line 33
    const/4 v4, 0x0

    .line 34
    invoke-static/range {v0 .. v9}, Lfhf;->bQ(Ljava/lang/String;Lj$/time/Instant;Ljava/lang/String;Lj$/util/Optional;Ljava/lang/CharSequence;ILovu;Lovr;Lhpp;Z)Lhpq;

    .line 35
    .line 36
    .line 37
    move-result-object p0

    .line 38
    return-object p0
.end method


# virtual methods
.method public final a()V
    .locals 3

    .line 1
    iget-object v0, p0, Lhoz;->g:Lbwe;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    iget-boolean v2, v0, Lbvz;->q:Z

    .line 7
    .line 8
    if-eqz v2, :cond_0

    .line 9
    .line 10
    invoke-virtual {v0}, Lbvz;->d()V

    .line 11
    .line 12
    .line 13
    iput-object v1, p0, Lhoz;->g:Lbwe;

    .line 14
    .line 15
    :cond_0
    iget-object v0, p0, Lhoz;->h:Lbwe;

    .line 16
    .line 17
    if-eqz v0, :cond_1

    .line 18
    .line 19
    iget-boolean v2, v0, Lbvz;->q:Z

    .line 20
    .line 21
    if-eqz v2, :cond_1

    .line 22
    .line 23
    invoke-virtual {v0}, Lbvz;->d()V

    .line 24
    .line 25
    .line 26
    iput-object v1, p0, Lhoz;->h:Lbwe;

    .line 27
    .line 28
    :cond_1
    iget-object v0, p0, Lhoz;->i:Lbwe;

    .line 29
    .line 30
    if-eqz v0, :cond_2

    .line 31
    .line 32
    iget-boolean v2, v0, Lbvz;->q:Z

    .line 33
    .line 34
    if-eqz v2, :cond_2

    .line 35
    .line 36
    invoke-virtual {v0}, Lbvz;->d()V

    .line 37
    .line 38
    .line 39
    iput-object v1, p0, Lhoz;->i:Lbwe;

    .line 40
    .line 41
    :cond_2
    return-void
.end method

.method public final b(Lhre;Landroid/view/View;Landroid/view/View;Ljava/lang/Runnable;)V
    .locals 25

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    move-object/from16 v2, p2

    .line 6
    .line 7
    move-object/from16 v3, p3

    .line 8
    .line 9
    iget-object v4, v0, Lhoz;->j:Ljava/util/List;

    .line 10
    .line 11
    invoke-interface {v4}, Ljava/util/List;->isEmpty()Z

    .line 12
    .line 13
    .line 14
    move-result v5

    .line 15
    if-nez v5, :cond_c

    .line 16
    .line 17
    const/4 v5, 0x0

    .line 18
    invoke-interface {v4, v5}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 19
    .line 20
    .line 21
    move-result-object v4

    .line 22
    iget-boolean v6, v1, Lhre;->D:Z

    .line 23
    .line 24
    const/4 v7, 0x1

    .line 25
    if-eq v7, v6, :cond_0

    .line 26
    .line 27
    move-object v6, v3

    .line 28
    goto :goto_0

    .line 29
    :cond_0
    move-object v6, v2

    .line 30
    :goto_0
    iget-object v8, v0, Lhoz;->c:Landroid/support/v7/widget/RecyclerView;

    .line 31
    .line 32
    invoke-static {v8, v5}, Lhpo;->d(Landroid/view/View;I)V

    .line 33
    .line 34
    .line 35
    instance-of v9, v4, Lhpq;

    .line 36
    .line 37
    const/16 v10, 0x8

    .line 38
    .line 39
    if-eqz v9, :cond_2

    .line 40
    .line 41
    invoke-virtual {v0}, Lhoz;->a()V

    .line 42
    .line 43
    .line 44
    invoke-virtual {v0}, Lhoz;->g()V

    .line 45
    .line 46
    .line 47
    invoke-static {v2, v5}, Lhpo;->d(Landroid/view/View;I)V

    .line 48
    .line 49
    .line 50
    invoke-static {v3, v10}, Lhpo;->d(Landroid/view/View;I)V

    .line 51
    .line 52
    .line 53
    iget-object v2, v1, Lhre;->u:Lhxx;

    .line 54
    .line 55
    new-instance v3, Lfeu;

    .line 56
    .line 57
    const/16 v4, 0xf

    .line 58
    .line 59
    invoke-direct {v3, v0, v1, v6, v4}, Lfeu;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 60
    .line 61
    .line 62
    invoke-interface {v2, v3}, Lhxx;->r(Ljava/lang/Runnable;)V

    .line 63
    .line 64
    .line 65
    iget-object v0, v0, Lhoz;->d:Lhrn;

    .line 66
    .line 67
    invoke-virtual {v0, v8}, Lhrn;->b(Landroid/view/View;)V

    .line 68
    .line 69
    .line 70
    iget-boolean v0, v1, Lhre;->D:Z

    .line 71
    .line 72
    if-eqz v0, :cond_1

    .line 73
    .line 74
    invoke-interface {v2}, Lhxx;->m()V

    .line 75
    .line 76
    .line 77
    :cond_1
    invoke-interface {v2}, Lhxx;->w()V

    .line 78
    .line 79
    .line 80
    return-void

    .line 81
    :cond_2
    instance-of v9, v4, Lhqy;

    .line 82
    .line 83
    if-eqz v9, :cond_c

    .line 84
    .line 85
    check-cast v4, Lhqy;

    .line 86
    .line 87
    iget-object v4, v4, Lhqy;->a:Lhrz;

    .line 88
    .line 89
    sget-object v9, Lhrz;->b:Lhrz;

    .line 90
    .line 91
    if-ne v4, v9, :cond_3

    .line 92
    .line 93
    move v9, v7

    .line 94
    goto :goto_1

    .line 95
    :cond_3
    move v9, v5

    .line 96
    :goto_1
    sget-object v11, Lhrz;->a:Lhrz;

    .line 97
    .line 98
    if-nez v9, :cond_4

    .line 99
    .line 100
    if-eq v4, v11, :cond_4

    .line 101
    .line 102
    invoke-virtual {v0}, Lhoz;->a()V

    .line 103
    .line 104
    .line 105
    invoke-virtual {v0}, Lhoz;->g()V

    .line 106
    .line 107
    .line 108
    :cond_4
    if-eqz v9, :cond_5

    .line 109
    .line 110
    iget-boolean v4, v1, Lhre;->D:Z

    .line 111
    .line 112
    if-eqz v4, :cond_5

    .line 113
    .line 114
    move v4, v7

    .line 115
    goto :goto_2

    .line 116
    :cond_5
    move v4, v5

    .line 117
    :goto_2
    if-eq v7, v4, :cond_6

    .line 118
    .line 119
    move v11, v10

    .line 120
    goto :goto_3

    .line 121
    :cond_6
    move v11, v5

    .line 122
    :goto_3
    invoke-static {v2, v11}, Lhpo;->d(Landroid/view/View;I)V

    .line 123
    .line 124
    .line 125
    if-eq v7, v4, :cond_7

    .line 126
    .line 127
    move v10, v5

    .line 128
    :cond_7
    invoke-static {v3, v10}, Lhpo;->d(Landroid/view/View;I)V

    .line 129
    .line 130
    .line 131
    if-eqz v4, :cond_8

    .line 132
    .line 133
    iget-object v2, v1, Lhre;->u:Lhxx;

    .line 134
    .line 135
    invoke-interface {v2}, Lhxx;->t()V

    .line 136
    .line 137
    .line 138
    const/4 v2, 0x4

    .line 139
    invoke-virtual {v1, v2}, Lhre;->L(I)V

    .line 140
    .line 141
    .line 142
    goto :goto_4

    .line 143
    :cond_8
    invoke-interface/range {p4 .. p4}, Ljava/lang/Runnable;->run()V

    .line 144
    .line 145
    .line 146
    :goto_4
    iget-object v1, v1, Lhre;->u:Lhxx;

    .line 147
    .line 148
    invoke-interface {v1}, Lhxx;->w()V

    .line 149
    .line 150
    .line 151
    if-eqz v9, :cond_b

    .line 152
    .line 153
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 154
    .line 155
    const/4 v1, -0x1

    .line 156
    const-wide/16 v2, 0x3e8

    .line 157
    .line 158
    const v4, 0x7f04033c

    .line 159
    .line 160
    .line 161
    const/4 v7, 0x3

    .line 162
    const v9, 0x7f0404c8

    .line 163
    .line 164
    .line 165
    const v10, 0x7f0404cc

    .line 166
    .line 167
    .line 168
    const v11, 0x7f0404f0

    .line 169
    .line 170
    .line 171
    const/4 v12, 0x0

    .line 172
    const/16 v13, 0x21

    .line 173
    .line 174
    if-lt v0, v13, :cond_9

    .line 175
    .line 176
    invoke-static {}, Lan$$ExternalSyntheticApiModelOutline0;->m()F

    .line 177
    .line 178
    .line 179
    move-result v0

    .line 180
    cmpl-float v0, v0, v12

    .line 181
    .line 182
    if-eqz v0, :cond_9

    .line 183
    .line 184
    invoke-virtual {v6}, Landroid/view/View;->getForeground()Landroid/graphics/drawable/Drawable;

    .line 185
    .line 186
    .line 187
    move-result-object v0

    .line 188
    instance-of v0, v0, Lhwt;

    .line 189
    .line 190
    if-nez v0, :cond_9

    .line 191
    .line 192
    invoke-virtual {v6}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 193
    .line 194
    .line 195
    move-result-object v0

    .line 196
    invoke-virtual {v0}, Landroid/content/Context;->getTheme()Landroid/content/res/Resources$Theme;

    .line 197
    .line 198
    .line 199
    move-result-object v14

    .line 200
    invoke-static {v11, v14}, Lslw;->m(ILandroid/content/res/Resources$Theme;)I

    .line 201
    .line 202
    .line 203
    move-result v15

    .line 204
    move/from16 p0, v12

    .line 205
    .line 206
    invoke-static {v10, v14}, Lslw;->m(ILandroid/content/res/Resources$Theme;)I

    .line 207
    .line 208
    .line 209
    move-result v12

    .line 210
    invoke-static {v9, v14}, Lslw;->m(ILandroid/content/res/Resources$Theme;)I

    .line 211
    .line 212
    .line 213
    move-result v14

    .line 214
    filled-new-array {v15, v12, v14}, [I

    .line 215
    .line 216
    .line 217
    move-result-object v19

    .line 218
    new-instance v14, Landroid/graphics/LinearGradient;

    .line 219
    .line 220
    new-array v12, v7, [F

    .line 221
    .line 222
    fill-array-data v12, :array_0

    .line 223
    .line 224
    .line 225
    sget-object v21, Landroid/graphics/Shader$TileMode;->CLAMP:Landroid/graphics/Shader$TileMode;

    .line 226
    .line 227
    const/4 v15, 0x0

    .line 228
    const/16 v16, 0x0

    .line 229
    .line 230
    const/high16 v17, 0x3f800000    # 1.0f

    .line 231
    .line 232
    const/high16 v18, 0x3f800000    # 1.0f

    .line 233
    .line 234
    move-object/from16 v20, v12

    .line 235
    .line 236
    invoke-direct/range {v14 .. v21}, Landroid/graphics/LinearGradient;-><init>(FFFF[I[FLandroid/graphics/Shader$TileMode;)V

    .line 237
    .line 238
    .line 239
    invoke-static {v0, v4, v5}, Lslw;->g(Landroid/content/Context;II)I

    .line 240
    .line 241
    .line 242
    move-result v12

    .line 243
    new-instance v15, Lhwt;

    .line 244
    .line 245
    invoke-direct {v15}, Lhwt;-><init>()V

    .line 246
    .line 247
    .line 248
    iget-object v4, v15, Lhwt;->a:Landroid/graphics/RuntimeShader;

    .line 249
    .line 250
    const-string v5, "input_shader"

    .line 251
    .line 252
    invoke-static {v4, v5, v14}, Lan$$ExternalSyntheticApiModelOutline0;->m(Landroid/graphics/RuntimeShader;Ljava/lang/String;Landroid/graphics/Shader;)V

    .line 253
    .line 254
    .line 255
    invoke-virtual {v15}, Lhwt;->invalidateSelf()V

    .line 256
    .line 257
    .line 258
    invoke-virtual {v0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 259
    .line 260
    .line 261
    move-result-object v0

    .line 262
    const v4, 0x7f070a50

    .line 263
    .line 264
    .line 265
    invoke-virtual {v0, v4}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 266
    .line 267
    .line 268
    move-result v0

    .line 269
    iget-object v4, v15, Lhwt;->b:Landroid/graphics/Paint;

    .line 270
    .line 271
    int-to-float v5, v0

    .line 272
    invoke-virtual {v4, v5}, Landroid/graphics/Paint;->setStrokeWidth(F)V

    .line 273
    .line 274
    .line 275
    invoke-virtual {v15}, Lhwt;->invalidateSelf()V

    .line 276
    .line 277
    .line 278
    sub-int/2addr v12, v0

    .line 279
    iput v12, v15, Lhwt;->d:I

    .line 280
    .line 281
    invoke-virtual {v15}, Lhwt;->invalidateSelf()V

    .line 282
    .line 283
    .line 284
    sget-object v0, Lhwk;->af:Lomh;

    .line 285
    .line 286
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 287
    .line 288
    .line 289
    move-result-object v0

    .line 290
    check-cast v0, Ljava/lang/Long;

    .line 291
    .line 292
    invoke-virtual {v0}, Ljava/lang/Long;->intValue()I

    .line 293
    .line 294
    .line 295
    move-result v0

    .line 296
    invoke-virtual {v15, v0}, Lhwt;->setAlpha(I)V

    .line 297
    .line 298
    .line 299
    invoke-virtual {v6, v15}, Landroid/view/View;->setForeground(Landroid/graphics/drawable/Drawable;)V

    .line 300
    .line 301
    .line 302
    iget-object v0, v15, Lhwt;->c:Landroid/animation/ValueAnimator;

    .line 303
    .line 304
    invoke-static {v6, v0}, Ltrw;->s(Landroid/view/View;Landroid/animation/Animator;)V

    .line 305
    .line 306
    .line 307
    invoke-virtual {v0, v2, v3}, Landroid/animation/ValueAnimator;->setDuration(J)Landroid/animation/ValueAnimator;

    .line 308
    .line 309
    .line 310
    invoke-virtual {v0, v1}, Landroid/animation/ValueAnimator;->setRepeatCount(I)V

    .line 311
    .line 312
    .line 313
    invoke-virtual {v0}, Landroid/animation/ValueAnimator;->start()V

    .line 314
    .line 315
    .line 316
    goto :goto_5

    .line 317
    :cond_9
    move/from16 p0, v12

    .line 318
    .line 319
    :goto_5
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 320
    .line 321
    if-lt v0, v13, :cond_c

    .line 322
    .line 323
    invoke-static {}, Lan$$ExternalSyntheticApiModelOutline0;->m()F

    .line 324
    .line 325
    .line 326
    move-result v0

    .line 327
    cmpl-float v0, v0, p0

    .line 328
    .line 329
    if-eqz v0, :cond_c

    .line 330
    .line 331
    invoke-virtual {v8}, Landroid/view/View;->getBackground()Landroid/graphics/drawable/Drawable;

    .line 332
    .line 333
    .line 334
    move-result-object v0

    .line 335
    instance-of v0, v0, Lhwv;

    .line 336
    .line 337
    if-nez v0, :cond_c

    .line 338
    .line 339
    invoke-virtual {v8}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 340
    .line 341
    .line 342
    move-result-object v0

    .line 343
    invoke-virtual {v0}, Landroid/content/Context;->getTheme()Landroid/content/res/Resources$Theme;

    .line 344
    .line 345
    .line 346
    move-result-object v4

    .line 347
    sget-object v5, Lhwk;->ae:Lomh;

    .line 348
    .line 349
    invoke-interface {v5}, Lomh;->g()Ljava/lang/Object;

    .line 350
    .line 351
    .line 352
    move-result-object v5

    .line 353
    check-cast v5, Ljava/lang/Long;

    .line 354
    .line 355
    invoke-virtual {v5}, Ljava/lang/Long;->intValue()I

    .line 356
    .line 357
    .line 358
    move-result v5

    .line 359
    invoke-static {v11, v4}, Lslw;->m(ILandroid/content/res/Resources$Theme;)I

    .line 360
    .line 361
    .line 362
    move-result v6

    .line 363
    const/16 v11, 0xff

    .line 364
    .line 365
    and-int/2addr v5, v11

    .line 366
    const v12, 0xffffff

    .line 367
    .line 368
    .line 369
    and-int/2addr v6, v12

    .line 370
    shl-int/lit8 v5, v5, 0x18

    .line 371
    .line 372
    or-int/2addr v6, v5

    .line 373
    invoke-static {v10, v4}, Lslw;->m(ILandroid/content/res/Resources$Theme;)I

    .line 374
    .line 375
    .line 376
    move-result v10

    .line 377
    and-int/2addr v10, v12

    .line 378
    or-int/2addr v10, v5

    .line 379
    invoke-static {v9, v4}, Lslw;->m(ILandroid/content/res/Resources$Theme;)I

    .line 380
    .line 381
    .line 382
    move-result v4

    .line 383
    and-int/2addr v4, v12

    .line 384
    or-int/2addr v5, v4

    .line 385
    filled-new-array {v6, v10, v5}, [I

    .line 386
    .line 387
    .line 388
    move-result-object v22

    .line 389
    new-instance v17, Landroid/graphics/LinearGradient;

    .line 390
    .line 391
    new-array v4, v7, [F

    .line 392
    .line 393
    fill-array-data v4, :array_1

    .line 394
    .line 395
    .line 396
    sget-object v24, Landroid/graphics/Shader$TileMode;->CLAMP:Landroid/graphics/Shader$TileMode;

    .line 397
    .line 398
    const/16 v18, 0x0

    .line 399
    .line 400
    const/16 v19, 0x0

    .line 401
    .line 402
    const/high16 v20, 0x3f800000    # 1.0f

    .line 403
    .line 404
    const/high16 v21, 0x3f800000    # 1.0f

    .line 405
    .line 406
    move-object/from16 v23, v4

    .line 407
    .line 408
    invoke-direct/range {v17 .. v24}, Landroid/graphics/LinearGradient;-><init>(FFFF[I[FLandroid/graphics/Shader$TileMode;)V

    .line 409
    .line 410
    .line 411
    move-object/from16 v4, v17

    .line 412
    .line 413
    const v5, 0x7f04033c

    .line 414
    .line 415
    .line 416
    const/4 v6, 0x0

    .line 417
    invoke-static {v0, v5, v6}, Lslw;->g(Landroid/content/Context;II)I

    .line 418
    .line 419
    .line 420
    move-result v0

    .line 421
    new-instance v5, Lhwv;

    .line 422
    .line 423
    invoke-direct {v5}, Lhwv;-><init>()V

    .line 424
    .line 425
    .line 426
    invoke-virtual {v5, v4}, Lhwv;->e(Landroid/graphics/Shader;)V

    .line 427
    .line 428
    .line 429
    int-to-double v6, v0

    .line 430
    sget-object v4, Lhrn;->a:Lomh;

    .line 431
    .line 432
    invoke-interface {v4}, Lomh;->g()Ljava/lang/Object;

    .line 433
    .line 434
    .line 435
    move-result-object v4

    .line 436
    check-cast v4, Ljava/lang/Double;

    .line 437
    .line 438
    invoke-virtual {v4}, Ljava/lang/Double;->doubleValue()D

    .line 439
    .line 440
    .line 441
    move-result-wide v9

    .line 442
    mul-double/2addr v6, v9

    .line 443
    double-to-int v4, v6

    .line 444
    invoke-virtual {v5, v4}, Lhwv;->d(I)V

    .line 445
    .line 446
    .line 447
    invoke-virtual {v5, v0}, Lhwv;->c(I)V

    .line 448
    .line 449
    .line 450
    invoke-virtual {v5, v11}, Lhwv;->setAlpha(I)V

    .line 451
    .line 452
    .line 453
    invoke-virtual {v8}, Landroid/view/ViewGroup;->getChildCount()I

    .line 454
    .line 455
    .line 456
    move-result v0

    .line 457
    if-lez v0, :cond_a

    .line 458
    .line 459
    const/4 v6, 0x0

    .line 460
    invoke-virtual {v8, v6}, Landroid/view/ViewGroup;->getChildAt(I)Landroid/view/View;

    .line 461
    .line 462
    .line 463
    move-result-object v0

    .line 464
    iput-object v0, v5, Lhwv;->d:Landroid/view/View;

    .line 465
    .line 466
    :cond_a
    invoke-virtual {v8, v5}, Landroid/view/View;->setBackground(Landroid/graphics/drawable/Drawable;)V

    .line 467
    .line 468
    .line 469
    iget-object v0, v5, Lhwv;->b:Landroid/animation/ValueAnimator;

    .line 470
    .line 471
    invoke-static {v8, v0}, Ltrw;->s(Landroid/view/View;Landroid/animation/Animator;)V

    .line 472
    .line 473
    .line 474
    invoke-virtual {v0, v2, v3}, Landroid/animation/ValueAnimator;->setDuration(J)Landroid/animation/ValueAnimator;

    .line 475
    .line 476
    .line 477
    invoke-virtual {v0, v1}, Landroid/animation/ValueAnimator;->setRepeatCount(I)V

    .line 478
    .line 479
    .line 480
    invoke-virtual {v0}, Landroid/animation/ValueAnimator;->start()V

    .line 481
    .line 482
    .line 483
    const v0, 0x7f0b2a91

    .line 484
    .line 485
    .line 486
    invoke-static {v8, v0}, Ltrw;->f(Landroid/view/View;I)Landroid/view/View;

    .line 487
    .line 488
    .line 489
    move-result-object v0

    .line 490
    instance-of v1, v0, Lcom/google/android/apps/inputmethod/libs/jarvis/miscs/ExtendBackgroundView;

    .line 491
    .line 492
    if-eqz v1, :cond_c

    .line 493
    .line 494
    check-cast v0, Lcom/google/android/apps/inputmethod/libs/jarvis/miscs/ExtendBackgroundView;

    .line 495
    .line 496
    invoke-virtual {v0, v8}, Lcom/google/android/apps/inputmethod/libs/jarvis/miscs/ExtendBackgroundView;->a(Landroid/view/View;)V

    .line 497
    .line 498
    .line 499
    goto :goto_6

    .line 500
    :cond_b
    iget-object v0, v0, Lhoz;->d:Lhrn;

    .line 501
    .line 502
    invoke-virtual {v0, v8}, Lhrn;->b(Landroid/view/View;)V

    .line 503
    .line 504
    .line 505
    invoke-virtual {v0, v8}, Lhrn;->a(Landroid/view/View;)V

    .line 506
    .line 507
    .line 508
    :cond_c
    :goto_6
    return-void

    .line 509
    :array_0
    .array-data 4
        0x3e4ccccd    # 0.2f
        0x3f000000    # 0.5f
        0x3f4ccccd    # 0.8f
    .end array-data

    .line 510
    .line 511
    .line 512
    .line 513
    .line 514
    .line 515
    .line 516
    .line 517
    .line 518
    .line 519
    :array_1
    .array-data 4
        0x3e4ccccd    # 0.2f
        0x3f000000    # 0.5f
        0x3f4ccccd    # 0.8f
    .end array-data
.end method

.method public final g()V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-boolean v0, p0, Lhoz;->e:Z

    .line 3
    .line 4
    return-void
.end method
