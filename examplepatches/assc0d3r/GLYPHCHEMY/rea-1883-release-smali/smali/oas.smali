.class public final Loas;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lqkk;


# static fields
.field public static final a:Lxhg;


# instance fields
.field public b:Ltsh;

.field public c:Z

.field public final d:Lomj;

.field public final e:Ltse;

.field private final f:Landroid/content/Context;

.field private final g:Lomf;

.field private final h:Lqhw;

.field private final i:Lriv;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/devicemode/module/DeviceModeModule"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Loas;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Lfhl;

    .line 5
    .line 6
    const/16 v1, 0xf

    .line 7
    .line 8
    invoke-direct {v0, p0, v1}, Lfhl;-><init>(Ljava/lang/Object;I)V

    .line 9
    .line 10
    .line 11
    iput-object v0, p0, Loas;->g:Lomf;

    .line 12
    .line 13
    new-instance v0, Levm;

    .line 14
    .line 15
    const/16 v1, 0xb

    .line 16
    .line 17
    invoke-direct {v0, p0, v1}, Levm;-><init>(Ljava/lang/Object;I)V

    .line 18
    .line 19
    .line 20
    iput-object v0, p0, Loas;->d:Lomj;

    .line 21
    .line 22
    new-instance v0, Ltse;

    .line 23
    .line 24
    invoke-direct {v0, p0}, Ltse;-><init>(Loas;)V

    .line 25
    .line 26
    .line 27
    iput-object v0, p0, Loas;->e:Ltse;

    .line 28
    .line 29
    new-instance v0, Loar;

    .line 30
    .line 31
    invoke-direct {v0, p0}, Loar;-><init>(Loas;)V

    .line 32
    .line 33
    .line 34
    iput-object v0, p0, Loas;->i:Lriv;

    .line 35
    .line 36
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 37
    .line 38
    .line 39
    move-result-object v0

    .line 40
    iput-object v0, p0, Loas;->f:Landroid/content/Context;

    .line 41
    .line 42
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getMetrics()Lqhw;

    .line 43
    .line 44
    .line 45
    move-result-object p1

    .line 46
    iput-object p1, p0, Loas;->h:Lqhw;

    .line 47
    .line 48
    return-void
.end method

.method static a(Landroid/util/DisplayMetrics;Landroid/content/Context;)Landroid/util/SizeF;
    .locals 8

    .line 1
    :try_start_0
    new-instance v1, Lpjr;

    .line 2
    .line 3
    invoke-direct {v1}, Lpjq;-><init>()V
    :try_end_0
    .catch Ljava/lang/IllegalStateException; {:try_start_0 .. :try_end_0} :catch_1

    .line 4
    .line 5
    .line 6
    :try_start_1
    invoke-virtual {v1}, Lpjq;->ad()Landroid/content/Context;

    .line 7
    .line 8
    .line 9
    move-result-object v2
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 10
    :try_start_2
    invoke-virtual {v1}, Lpjq;->close()V
    :try_end_2
    .catch Ljava/lang/IllegalStateException; {:try_start_2 .. :try_end_2} :catch_0

    .line 11
    .line 12
    .line 13
    goto :goto_2

    .line 14
    :catch_0
    move-exception v0

    .line 15
    move-object v7, v2

    .line 16
    goto :goto_1

    .line 17
    :catchall_0
    move-exception v0

    .line 18
    move-object v2, v0

    .line 19
    :try_start_3
    invoke-virtual {v1}, Lpjq;->close()V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 20
    .line 21
    .line 22
    goto :goto_0

    .line 23
    :catchall_1
    move-exception v0

    .line 24
    :try_start_4
    invoke-virtual {v2, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 25
    .line 26
    .line 27
    :goto_0
    throw v2
    :try_end_4
    .catch Ljava/lang/IllegalStateException; {:try_start_4 .. :try_end_4} :catch_1

    .line 28
    :catch_1
    move-exception v0

    .line 29
    const/4 v1, 0x0

    .line 30
    move-object v7, v1

    .line 31
    :goto_1
    move-object v6, v0

    .line 32
    sget-object v0, Loas;->a:Lxhg;

    .line 33
    .line 34
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 35
    .line 36
    .line 37
    move-result-object v0

    .line 38
    const/16 v4, 0x146

    .line 39
    .line 40
    const-string v5, "DeviceModeModule.java"

    .line 41
    .line 42
    const-string v1, "Failed to get context from InputMethodServiceHelper"

    .line 43
    .line 44
    const-string v2, "com/google/android/libraries/inputmethod/devicemode/module/DeviceModeModule"

    .line 45
    .line 46
    const-string v3, "getDimensionsInches"

    .line 47
    .line 48
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 49
    .line 50
    .line 51
    move-object v2, v7

    .line 52
    :goto_2
    if-eqz v2, :cond_0

    .line 53
    .line 54
    move-object p1, v2

    .line 55
    :cond_0
    invoke-virtual {p1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 56
    .line 57
    .line 58
    move-result-object v0

    .line 59
    invoke-virtual {v0}, Landroid/content/res/Resources;->getConfiguration()Landroid/content/res/Configuration;

    .line 60
    .line 61
    .line 62
    move-result-object v0

    .line 63
    iget v0, v0, Landroid/content/res/Configuration;->orientation:I

    .line 64
    .line 65
    sget-object v1, Lnig;->a:Lxhg;

    .line 66
    .line 67
    const-string v1, "window"

    .line 68
    .line 69
    invoke-virtual {p1, v1}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    .line 70
    .line 71
    .line 72
    move-result-object v1

    .line 73
    check-cast v1, Landroid/view/WindowManager;

    .line 74
    .line 75
    const/4 v2, 0x0

    .line 76
    const/4 v3, 0x1

    .line 77
    if-nez v1, :cond_1

    .line 78
    .line 79
    move v5, v2

    .line 80
    goto :goto_5

    .line 81
    :cond_1
    invoke-static {p1}, Lnig;->e(Landroid/content/Context;)Landroid/view/Display;

    .line 82
    .line 83
    .line 84
    move-result-object p1

    .line 85
    new-instance v1, Landroid/util/DisplayMetrics;

    .line 86
    .line 87
    invoke-direct {v1}, Landroid/util/DisplayMetrics;-><init>()V

    .line 88
    .line 89
    .line 90
    invoke-virtual {p1, v1}, Landroid/view/Display;->getRealMetrics(Landroid/util/DisplayMetrics;)V

    .line 91
    .line 92
    .line 93
    iget v4, v1, Landroid/util/DisplayMetrics;->widthPixels:I

    .line 94
    .line 95
    iget v1, v1, Landroid/util/DisplayMetrics;->heightPixels:I

    .line 96
    .line 97
    invoke-virtual {p1}, Landroid/view/Display;->getRotation()I

    .line 98
    .line 99
    .line 100
    move-result p1

    .line 101
    const/4 v5, 0x2

    .line 102
    if-eqz p1, :cond_2

    .line 103
    .line 104
    if-eq p1, v5, :cond_2

    .line 105
    .line 106
    move p1, v3

    .line 107
    goto :goto_3

    .line 108
    :cond_2
    move p1, v2

    .line 109
    :goto_3
    if-eq v3, p1, :cond_3

    .line 110
    .line 111
    move v6, v4

    .line 112
    goto :goto_4

    .line 113
    :cond_3
    move v6, v1

    .line 114
    :goto_4
    if-eq v3, p1, :cond_4

    .line 115
    .line 116
    move v4, v1

    .line 117
    :cond_4
    if-ge v6, v4, :cond_5

    .line 118
    .line 119
    move v5, v3

    .line 120
    :cond_5
    :goto_5
    if-eq v0, v5, :cond_6

    .line 121
    .line 122
    move v2, v3

    .line 123
    :cond_6
    if-eqz v2, :cond_7

    .line 124
    .line 125
    iget p1, p0, Landroid/util/DisplayMetrics;->heightPixels:I

    .line 126
    .line 127
    int-to-float p1, p1

    .line 128
    iget v0, p0, Landroid/util/DisplayMetrics;->widthPixels:I

    .line 129
    .line 130
    goto :goto_6

    .line 131
    :cond_7
    iget p1, p0, Landroid/util/DisplayMetrics;->widthPixels:I

    .line 132
    .line 133
    int-to-float p1, p1

    .line 134
    iget v0, p0, Landroid/util/DisplayMetrics;->heightPixels:I

    .line 135
    .line 136
    :goto_6
    int-to-float v0, v0

    .line 137
    iget v1, p0, Landroid/util/DisplayMetrics;->xdpi:F

    .line 138
    .line 139
    const/4 v2, 0x0

    .line 140
    cmpg-float v3, v1, v2

    .line 141
    .line 142
    const/high16 v4, 0x43200000    # 160.0f

    .line 143
    .line 144
    if-lez v3, :cond_8

    .line 145
    .line 146
    invoke-static {v1}, La;->ad(F)Z

    .line 147
    .line 148
    .line 149
    move-result v3

    .line 150
    if-nez v3, :cond_a

    .line 151
    .line 152
    :cond_8
    iget v1, p0, Landroid/util/DisplayMetrics;->densityDpi:I

    .line 153
    .line 154
    if-lez v1, :cond_9

    .line 155
    .line 156
    iget v1, p0, Landroid/util/DisplayMetrics;->densityDpi:I

    .line 157
    .line 158
    int-to-float v1, v1

    .line 159
    goto :goto_7

    .line 160
    :cond_9
    move v1, v4

    .line 161
    :cond_a
    :goto_7
    iget v3, p0, Landroid/util/DisplayMetrics;->ydpi:F

    .line 162
    .line 163
    cmpg-float v2, v3, v2

    .line 164
    .line 165
    if-lez v2, :cond_b

    .line 166
    .line 167
    invoke-static {v3}, La;->ad(F)Z

    .line 168
    .line 169
    .line 170
    move-result v2

    .line 171
    if-eqz v2, :cond_b

    .line 172
    .line 173
    move v4, v3

    .line 174
    goto :goto_8

    .line 175
    :cond_b
    iget v2, p0, Landroid/util/DisplayMetrics;->densityDpi:I

    .line 176
    .line 177
    if-lez v2, :cond_c

    .line 178
    .line 179
    iget p0, p0, Landroid/util/DisplayMetrics;->densityDpi:I

    .line 180
    .line 181
    int-to-float v4, p0

    .line 182
    :cond_c
    :goto_8
    div-float/2addr p1, v1

    .line 183
    div-float/2addr v0, v4

    .line 184
    new-instance p0, Landroid/util/SizeF;

    .line 185
    .line 186
    invoke-direct {p0, p1, v0}, Landroid/util/SizeF;-><init>(FF)V

    .line 187
    .line 188
    .line 189
    return-object p0
.end method


# virtual methods
.method public final b()V
    .locals 20

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    iget-object v0, v1, Loas;->b:Ltsh;

    .line 4
    .line 5
    const-string v2, "calculateAndNotify"

    .line 6
    .line 7
    const-string v3, "com/google/android/libraries/inputmethod/devicemode/module/DeviceModeModule"

    .line 8
    .line 9
    const/4 v4, 0x0

    .line 10
    const-string v5, "DeviceModeModule.java"

    .line 11
    .line 12
    if-nez v0, :cond_0

    .line 13
    .line 14
    iget-object v0, v1, Loas;->f:Landroid/content/Context;

    .line 15
    .line 16
    sget-object v6, Lnig;->a:Lxhg;

    .line 17
    .line 18
    const-string v6, "display"

    .line 19
    .line 20
    invoke-virtual {v0, v6}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    .line 21
    .line 22
    .line 23
    move-result-object v6

    .line 24
    check-cast v6, Landroid/hardware/display/DisplayManager;

    .line 25
    .line 26
    invoke-virtual {v6, v4}, Landroid/hardware/display/DisplayManager;->getDisplay(I)Landroid/view/Display;

    .line 27
    .line 28
    .line 29
    move-result-object v6

    .line 30
    new-instance v7, Landroid/util/DisplayMetrics;

    .line 31
    .line 32
    invoke-direct {v7}, Landroid/util/DisplayMetrics;-><init>()V

    .line 33
    .line 34
    .line 35
    invoke-virtual {v6, v7}, Landroid/view/Display;->getRealMetrics(Landroid/util/DisplayMetrics;)V

    .line 36
    .line 37
    .line 38
    invoke-virtual {v0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 39
    .line 40
    .line 41
    move-result-object v0

    .line 42
    invoke-virtual {v0}, Landroid/content/res/Resources;->getConfiguration()Landroid/content/res/Configuration;

    .line 43
    .line 44
    .line 45
    move-result-object v0

    .line 46
    iget v13, v0, Landroid/content/res/Configuration;->smallestScreenWidthDp:I

    .line 47
    .line 48
    new-instance v9, Landroid/graphics/Rect;

    .line 49
    .line 50
    invoke-direct {v9}, Landroid/graphics/Rect;-><init>()V

    .line 51
    .line 52
    .line 53
    new-instance v10, Landroid/graphics/Rect;

    .line 54
    .line 55
    invoke-direct {v10}, Landroid/graphics/Rect;-><init>()V

    .line 56
    .line 57
    .line 58
    new-instance v11, Landroid/graphics/Rect;

    .line 59
    .line 60
    invoke-direct {v11}, Landroid/graphics/Rect;-><init>()V

    .line 61
    .line 62
    .line 63
    iget v12, v7, Landroid/util/DisplayMetrics;->densityDpi:I

    .line 64
    .line 65
    iget v14, v7, Landroid/util/DisplayMetrics;->widthPixels:I

    .line 66
    .line 67
    iget v15, v7, Landroid/util/DisplayMetrics;->heightPixels:I

    .line 68
    .line 69
    iget v0, v7, Landroid/util/DisplayMetrics;->xdpi:F

    .line 70
    .line 71
    iget v7, v7, Landroid/util/DisplayMetrics;->ydpi:F

    .line 72
    .line 73
    invoke-virtual {v6}, Landroid/view/Display;->getDisplayId()I

    .line 74
    .line 75
    .line 76
    move-result v19

    .line 77
    new-instance v8, Ltsh;

    .line 78
    .line 79
    const/16 v18, 0x0

    .line 80
    .line 81
    move/from16 v16, v0

    .line 82
    .line 83
    move/from16 v17, v7

    .line 84
    .line 85
    invoke-direct/range {v8 .. v19}, Ltsh;-><init>(Landroid/graphics/Rect;Landroid/graphics/Rect;Landroid/graphics/Rect;IIIIFFZI)V

    .line 86
    .line 87
    .line 88
    sget-object v0, Loas;->a:Lxhg;

    .line 89
    .line 90
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 91
    .line 92
    .line 93
    move-result-object v0

    .line 94
    check-cast v0, Lxhd;

    .line 95
    .line 96
    const/16 v6, 0xd7

    .line 97
    .line 98
    invoke-interface {v0, v3, v2, v6, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 99
    .line 100
    .line 101
    move-result-object v0

    .line 102
    check-cast v0, Lxhd;

    .line 103
    .line 104
    const-string v6, "Window metrics is not available, fallback to app context."

    .line 105
    .line 106
    invoke-interface {v0, v6}, Lxhd;->t(Ljava/lang/String;)V

    .line 107
    .line 108
    .line 109
    goto :goto_0

    .line 110
    :cond_0
    move-object v8, v0

    .line 111
    :goto_0
    new-instance v6, Landroid/util/DisplayMetrics;

    .line 112
    .line 113
    invoke-direct {v6}, Landroid/util/DisplayMetrics;-><init>()V

    .line 114
    .line 115
    .line 116
    iget v0, v8, Ltsh;->g:I

    .line 117
    .line 118
    iput v0, v6, Landroid/util/DisplayMetrics;->widthPixels:I

    .line 119
    .line 120
    iget v0, v8, Ltsh;->h:I

    .line 121
    .line 122
    iput v0, v6, Landroid/util/DisplayMetrics;->heightPixels:I

    .line 123
    .line 124
    iget v0, v8, Ltsh;->e:I

    .line 125
    .line 126
    iput v0, v6, Landroid/util/DisplayMetrics;->densityDpi:I

    .line 127
    .line 128
    iget v0, v8, Ltsh;->i:F

    .line 129
    .line 130
    iput v0, v6, Landroid/util/DisplayMetrics;->xdpi:F

    .line 131
    .line 132
    iget v0, v8, Ltsh;->j:F

    .line 133
    .line 134
    iput v0, v6, Landroid/util/DisplayMetrics;->ydpi:F

    .line 135
    .line 136
    iget-object v7, v1, Loas;->f:Landroid/content/Context;

    .line 137
    .line 138
    invoke-static {v6, v7}, Loas;->a(Landroid/util/DisplayMetrics;Landroid/content/Context;)Landroid/util/SizeF;

    .line 139
    .line 140
    .line 141
    move-result-object v0

    .line 142
    invoke-virtual {v0}, Landroid/util/SizeF;->getWidth()F

    .line 143
    .line 144
    .line 145
    move-result v9

    .line 146
    invoke-virtual {v0}, Landroid/util/SizeF;->getHeight()F

    .line 147
    .line 148
    .line 149
    move-result v10

    .line 150
    invoke-static {v9, v10}, Ljava/lang/Math;->min(FF)F

    .line 151
    .line 152
    .line 153
    move-result v9

    .line 154
    invoke-virtual {v0}, Landroid/util/SizeF;->getWidth()F

    .line 155
    .line 156
    .line 157
    move-result v10

    .line 158
    invoke-virtual {v0}, Landroid/util/SizeF;->getHeight()F

    .line 159
    .line 160
    .line 161
    move-result v0

    .line 162
    invoke-static {v10, v0}, Ljava/lang/Math;->max(FF)F

    .line 163
    .line 164
    .line 165
    move-result v0

    .line 166
    float-to-double v10, v0

    .line 167
    float-to-double v12, v9

    .line 168
    sget-object v0, Loaq;->d:Lomh;

    .line 169
    .line 170
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 171
    .line 172
    .line 173
    move-result-object v0

    .line 174
    check-cast v0, Ljava/lang/Double;

    .line 175
    .line 176
    invoke-virtual {v0}, Ljava/lang/Double;->doubleValue()D

    .line 177
    .line 178
    .line 179
    move-result-wide v14

    .line 180
    cmpl-double v0, v12, v14

    .line 181
    .line 182
    const/4 v9, 0x1

    .line 183
    if-lez v0, :cond_1

    .line 184
    .line 185
    sget-object v0, Loaq;->e:Lomh;

    .line 186
    .line 187
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 188
    .line 189
    .line 190
    move-result-object v0

    .line 191
    check-cast v0, Ljava/lang/Double;

    .line 192
    .line 193
    invoke-virtual {v0}, Ljava/lang/Double;->doubleValue()D

    .line 194
    .line 195
    .line 196
    move-result-wide v14

    .line 197
    cmpg-double v0, v12, v14

    .line 198
    .line 199
    if-gez v0, :cond_1

    .line 200
    .line 201
    div-double/2addr v10, v12

    .line 202
    sget-object v0, Loaq;->f:Lomh;

    .line 203
    .line 204
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 205
    .line 206
    .line 207
    move-result-object v0

    .line 208
    check-cast v0, Ljava/lang/Double;

    .line 209
    .line 210
    invoke-virtual {v0}, Ljava/lang/Double;->doubleValue()D

    .line 211
    .line 212
    .line 213
    move-result-wide v12

    .line 214
    cmpg-double v0, v10, v12

    .line 215
    .line 216
    if-gez v0, :cond_1

    .line 217
    .line 218
    move v0, v9

    .line 219
    goto :goto_1

    .line 220
    :cond_1
    move v0, v4

    .line 221
    :goto_1
    iget v10, v8, Ltsh;->f:I

    .line 222
    .line 223
    if-eqz v0, :cond_3

    .line 224
    .line 225
    invoke-static {v7}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 226
    .line 227
    .line 228
    move-result-object v0

    .line 229
    const-string v7, "is_foldable_device"

    .line 230
    .line 231
    invoke-virtual {v0, v7, v4, v4}, Lqzm;->am(Ljava/lang/String;ZZ)Z

    .line 232
    .line 233
    .line 234
    move-result v11

    .line 235
    if-nez v11, :cond_2

    .line 236
    .line 237
    invoke-virtual {v0, v7, v9}, Lcgm;->f(Ljava/lang/String;Z)V

    .line 238
    .line 239
    .line 240
    :cond_2
    sget-object v0, Loam;->f:Loam;

    .line 241
    .line 242
    goto/16 :goto_6

    .line 243
    .line 244
    :cond_3
    const/16 v0, 0x258

    .line 245
    .line 246
    if-lt v10, v0, :cond_4

    .line 247
    .line 248
    sget-object v0, Loam;->b:Loam;

    .line 249
    .line 250
    goto :goto_2

    .line 251
    :cond_4
    sget-object v0, Loam;->a:Loam;

    .line 252
    .line 253
    :goto_2
    move-object v11, v0

    .line 254
    :try_start_0
    new-instance v12, Lpjr;

    .line 255
    .line 256
    invoke-direct {v12}, Lpjq;-><init>()V
    :try_end_0
    .catch Ljava/lang/IllegalStateException; {:try_start_0 .. :try_end_0} :catch_1

    .line 257
    .line 258
    .line 259
    :try_start_1
    invoke-virtual {v12}, Lpjq;->ad()Landroid/content/Context;

    .line 260
    .line 261
    .line 262
    move-result-object v13
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 263
    :try_start_2
    invoke-virtual {v12}, Lpjq;->close()V
    :try_end_2
    .catch Ljava/lang/IllegalStateException; {:try_start_2 .. :try_end_2} :catch_0

    .line 264
    .line 265
    .line 266
    goto :goto_5

    .line 267
    :catch_0
    move-exception v0

    .line 268
    move-object/from16 v18, v0

    .line 269
    .line 270
    move-object v0, v13

    .line 271
    goto :goto_4

    .line 272
    :catchall_0
    move-exception v0

    .line 273
    move-object v13, v0

    .line 274
    :try_start_3
    invoke-virtual {v12}, Lpjq;->close()V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 275
    .line 276
    .line 277
    goto :goto_3

    .line 278
    :catchall_1
    move-exception v0

    .line 279
    :try_start_4
    invoke-virtual {v13, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 280
    .line 281
    .line 282
    :goto_3
    throw v13
    :try_end_4
    .catch Ljava/lang/IllegalStateException; {:try_start_4 .. :try_end_4} :catch_1

    .line 283
    :catch_1
    move-exception v0

    .line 284
    const/4 v12, 0x0

    .line 285
    move-object/from16 v18, v0

    .line 286
    .line 287
    move-object v0, v12

    .line 288
    :goto_4
    sget-object v12, Loas;->a:Lxhg;

    .line 289
    .line 290
    invoke-virtual {v12}, Lxgw;->b()Lxhu;

    .line 291
    .line 292
    .line 293
    move-result-object v12

    .line 294
    const/16 v16, 0x124

    .line 295
    .line 296
    const-string v17, "DeviceModeModule.java"

    .line 297
    .line 298
    const-string v13, "Failed to get context from InputMethodServiceHelper"

    .line 299
    .line 300
    const-string v14, "com/google/android/libraries/inputmethod/devicemode/module/DeviceModeModule"

    .line 301
    .line 302
    const-string v15, "isLargeTabletDevice"

    .line 303
    .line 304
    invoke-static/range {v12 .. v18}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 305
    .line 306
    .line 307
    move-object v13, v0

    .line 308
    :goto_5
    if-eqz v13, :cond_5

    .line 309
    .line 310
    move-object v7, v13

    .line 311
    :cond_5
    invoke-static {v6, v7}, Loas;->a(Landroid/util/DisplayMetrics;Landroid/content/Context;)Landroid/util/SizeF;

    .line 312
    .line 313
    .line 314
    move-result-object v0

    .line 315
    invoke-virtual {v0}, Landroid/util/SizeF;->getWidth()F

    .line 316
    .line 317
    .line 318
    move-result v7

    .line 319
    invoke-virtual {v0}, Landroid/util/SizeF;->getHeight()F

    .line 320
    .line 321
    .line 322
    move-result v0

    .line 323
    float-to-double v12, v7

    .line 324
    float-to-double v14, v0

    .line 325
    invoke-static {v12, v13, v14, v15}, Ljava/lang/Math;->hypot(DD)D

    .line 326
    .line 327
    .line 328
    move-result-wide v12

    .line 329
    double-to-float v12, v12

    .line 330
    invoke-static {v7, v0}, Ljava/lang/Math;->min(FF)F

    .line 331
    .line 332
    .line 333
    move-result v0

    .line 334
    float-to-double v13, v0

    .line 335
    sget-object v0, Loaq;->b:Lomh;

    .line 336
    .line 337
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 338
    .line 339
    .line 340
    move-result-object v0

    .line 341
    check-cast v0, Ljava/lang/Double;

    .line 342
    .line 343
    invoke-virtual {v0}, Ljava/lang/Double;->doubleValue()D

    .line 344
    .line 345
    .line 346
    move-result-wide v15

    .line 347
    cmpl-double v0, v13, v15

    .line 348
    .line 349
    if-lez v0, :cond_6

    .line 350
    .line 351
    float-to-double v12, v12

    .line 352
    sget-object v0, Loaq;->c:Lomh;

    .line 353
    .line 354
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 355
    .line 356
    .line 357
    move-result-object v0

    .line 358
    check-cast v0, Ljava/lang/Double;

    .line 359
    .line 360
    invoke-virtual {v0}, Ljava/lang/Double;->doubleValue()D

    .line 361
    .line 362
    .line 363
    move-result-wide v14

    .line 364
    cmpl-double v0, v12, v14

    .line 365
    .line 366
    if-lez v0, :cond_6

    .line 367
    .line 368
    sget-object v0, Loam;->g:Loam;

    .line 369
    .line 370
    goto :goto_6

    .line 371
    :cond_6
    move-object v0, v11

    .line 372
    :goto_6
    invoke-virtual {v6}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 373
    .line 374
    .line 375
    move-result-object v7

    .line 376
    new-instance v11, Ljava/lang/StringBuilder;

    .line 377
    .line 378
    const-string v12, "Device mode \'"

    .line 379
    .line 380
    invoke-direct {v11, v12}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 381
    .line 382
    .line 383
    iget-object v12, v0, Loam;->j:Ljava/lang/String;

    .line 384
    .line 385
    invoke-virtual {v11, v12}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 386
    .line 387
    .line 388
    const-string v13, "\' from display metrics \'"

    .line 389
    .line 390
    invoke-virtual {v11, v13}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 391
    .line 392
    .line 393
    invoke-virtual {v11, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 394
    .line 395
    .line 396
    const-string v7, "\' or smallestScreenWidthDp: "

    .line 397
    .line 398
    invoke-virtual {v11, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 399
    .line 400
    .line 401
    invoke-virtual {v11, v10}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 402
    .line 403
    .line 404
    invoke-virtual {v11}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 405
    .line 406
    .line 407
    move-result-object v7

    .line 408
    sget-object v10, Loas;->a:Lxhg;

    .line 409
    .line 410
    invoke-virtual {v10}, Lxgw;->b()Lxhu;

    .line 411
    .line 412
    .line 413
    move-result-object v10

    .line 414
    check-cast v10, Lxhd;

    .line 415
    .line 416
    const/16 v11, 0xf3

    .line 417
    .line 418
    invoke-interface {v10, v3, v2, v11, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 419
    .line 420
    .line 421
    move-result-object v2

    .line 422
    check-cast v2, Lxhd;

    .line 423
    .line 424
    const-string v3, "%s"

    .line 425
    .line 426
    invoke-interface {v2, v3, v7}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 427
    .line 428
    .line 429
    invoke-static {v0, v7}, Loap;->c(Loam;Ljava/lang/String;)Z

    .line 430
    .line 431
    .line 432
    move-result v2

    .line 433
    if-eqz v2, :cond_7

    .line 434
    .line 435
    iget-object v2, v1, Loas;->f:Landroid/content/Context;

    .line 436
    .line 437
    invoke-static {v2}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 438
    .line 439
    .line 440
    move-result-object v2

    .line 441
    const v3, 0x7f140917

    .line 442
    .line 443
    .line 444
    invoke-virtual {v2, v3, v12}, Lcgm;->t(ILjava/lang/String;)V

    .line 445
    .line 446
    .line 447
    :cond_7
    iget-object v2, v1, Loas;->h:Lqhw;

    .line 448
    .line 449
    sget-object v3, Loan;->a:Loan;

    .line 450
    .line 451
    iget-object v1, v1, Loas;->f:Landroid/content/Context;

    .line 452
    .line 453
    invoke-virtual {v1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 454
    .line 455
    .line 456
    move-result-object v5

    .line 457
    invoke-virtual {v5}, Landroid/content/res/Resources;->getConfiguration()Landroid/content/res/Configuration;

    .line 458
    .line 459
    .line 460
    move-result-object v5

    .line 461
    iget v5, v5, Landroid/content/res/Configuration;->screenLayout:I

    .line 462
    .line 463
    invoke-static {v5}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 464
    .line 465
    .line 466
    move-result-object v5

    .line 467
    const/4 v7, 0x4

    .line 468
    new-array v7, v7, [Ljava/lang/Object;

    .line 469
    .line 470
    const/4 v10, 0x2

    .line 471
    aput-object v5, v7, v10

    .line 472
    .line 473
    invoke-static {v1, v6, v4}, Lnig;->a(Landroid/content/Context;Landroid/util/DisplayMetrics;Z)I

    .line 474
    .line 475
    .line 476
    move-result v1

    .line 477
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 478
    .line 479
    .line 480
    move-result-object v1

    .line 481
    aput-object v0, v7, v4

    .line 482
    .line 483
    aput-object v8, v7, v9

    .line 484
    .line 485
    const/4 v0, 0x3

    .line 486
    aput-object v1, v7, v0

    .line 487
    .line 488
    invoke-interface {v2, v3, v7}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 489
    .line 490
    .line 491
    return-void
.end method

.method public final c()V
    .locals 6

    .line 1
    sget-object v0, Loaq;->g:Lomh;

    .line 2
    .line 3
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    check-cast v1, Ljava/lang/String;

    .line 8
    .line 9
    invoke-static {v1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 10
    .line 11
    .line 12
    move-result v2

    .line 13
    if-eqz v2, :cond_0

    .line 14
    .line 15
    sget-object v0, Loam;->i:Loam;

    .line 16
    .line 17
    goto/16 :goto_1

    .line 18
    .line 19
    :cond_0
    const-string v2, "tablet_small"

    .line 20
    .line 21
    invoke-virtual {v1, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 22
    .line 23
    .line 24
    move-result v2

    .line 25
    if-eqz v2, :cond_1

    .line 26
    .line 27
    sget-object v0, Loam;->b:Loam;

    .line 28
    .line 29
    goto/16 :goto_1

    .line 30
    .line 31
    :cond_1
    sget-object v2, Loam;->g:Loam;

    .line 32
    .line 33
    iget-object v3, v2, Loam;->j:Ljava/lang/String;

    .line 34
    .line 35
    invoke-virtual {v1, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 36
    .line 37
    .line 38
    move-result v3

    .line 39
    if-nez v3, :cond_2

    .line 40
    .line 41
    sget-object v2, Loam;->h:Loam;

    .line 42
    .line 43
    iget-object v3, v2, Loam;->j:Ljava/lang/String;

    .line 44
    .line 45
    invoke-virtual {v1, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 46
    .line 47
    .line 48
    move-result v3

    .line 49
    if-nez v3, :cond_2

    .line 50
    .line 51
    sget-object v2, Loam;->a:Loam;

    .line 52
    .line 53
    iget-object v3, v2, Loam;->j:Ljava/lang/String;

    .line 54
    .line 55
    invoke-virtual {v1, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 56
    .line 57
    .line 58
    move-result v3

    .line 59
    if-nez v3, :cond_2

    .line 60
    .line 61
    sget-object v2, Loam;->c:Loam;

    .line 62
    .line 63
    iget-object v3, v2, Loam;->j:Ljava/lang/String;

    .line 64
    .line 65
    invoke-virtual {v1, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 66
    .line 67
    .line 68
    move-result v3

    .line 69
    if-nez v3, :cond_2

    .line 70
    .line 71
    sget-object v2, Loam;->d:Loam;

    .line 72
    .line 73
    iget-object v3, v2, Loam;->j:Ljava/lang/String;

    .line 74
    .line 75
    invoke-virtual {v1, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 76
    .line 77
    .line 78
    move-result v3

    .line 79
    if-nez v3, :cond_2

    .line 80
    .line 81
    sget-object v2, Loam;->e:Loam;

    .line 82
    .line 83
    iget-object v3, v2, Loam;->j:Ljava/lang/String;

    .line 84
    .line 85
    invoke-virtual {v1, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 86
    .line 87
    .line 88
    move-result v3

    .line 89
    if-nez v3, :cond_2

    .line 90
    .line 91
    sget-object v2, Loam;->f:Loam;

    .line 92
    .line 93
    iget-object v3, v2, Loam;->j:Ljava/lang/String;

    .line 94
    .line 95
    invoke-virtual {v1, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 96
    .line 97
    .line 98
    move-result v1

    .line 99
    if-eqz v1, :cond_3

    .line 100
    .line 101
    invoke-interface {v0}, Lomh;->a()I

    .line 102
    .line 103
    .line 104
    move-result v1

    .line 105
    const/4 v3, 0x3

    .line 106
    if-eq v1, v3, :cond_2

    .line 107
    .line 108
    sget-object v1, Loas;->a:Lxhg;

    .line 109
    .line 110
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 111
    .line 112
    .line 113
    move-result-object v1

    .line 114
    check-cast v1, Lxhd;

    .line 115
    .line 116
    const/16 v2, 0xba

    .line 117
    .line 118
    const-string v3, "DeviceModeModule.java"

    .line 119
    .line 120
    const-string v4, "com/google/android/libraries/inputmethod/devicemode/module/DeviceModeModule"

    .line 121
    .line 122
    const-string v5, "getPredefinedDeviceFormFactor"

    .line 123
    .line 124
    invoke-interface {v1, v4, v5, v2, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 125
    .line 126
    .line 127
    move-result-object v1

    .line 128
    check-cast v1, Lxhd;

    .line 129
    .line 130
    invoke-interface {v0}, Lomh;->a()I

    .line 131
    .line 132
    .line 133
    move-result v0

    .line 134
    const-string v2, "Ignore predefined foldable mode because it\'s not set from OEM config: priority=%d"

    .line 135
    .line 136
    invoke-interface {v1, v2, v0}, Lxhd;->u(Ljava/lang/String;I)V

    .line 137
    .line 138
    .line 139
    goto :goto_0

    .line 140
    :cond_2
    move-object v0, v2

    .line 141
    goto :goto_1

    .line 142
    :cond_3
    :goto_0
    sget-object v0, Loam;->i:Loam;

    .line 143
    .line 144
    :goto_1
    sget-object v1, Loam;->i:Loam;

    .line 145
    .line 146
    iget-object v2, p0, Loas;->i:Lriv;

    .line 147
    .line 148
    if-ne v0, v1, :cond_4

    .line 149
    .line 150
    sget-object p0, Lyav;->a:Lyav;

    .line 151
    .line 152
    invoke-virtual {v2, p0}, Lriv;->e(Ljava/util/concurrent/Executor;)V

    .line 153
    .line 154
    .line 155
    goto :goto_3

    .line 156
    :cond_4
    invoke-virtual {v2}, Lriv;->f()V

    .line 157
    .line 158
    .line 159
    iget-object v1, p0, Loas;->f:Landroid/content/Context;

    .line 160
    .line 161
    invoke-static {v1}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 162
    .line 163
    .line 164
    move-result-object v1

    .line 165
    sget-object v2, Loam;->f:Loam;

    .line 166
    .line 167
    const-string v3, "is_foldable_device"

    .line 168
    .line 169
    if-ne v0, v2, :cond_5

    .line 170
    .line 171
    const/4 v2, 0x1

    .line 172
    invoke-virtual {v1, v3, v2}, Lcgm;->f(Ljava/lang/String;Z)V

    .line 173
    .line 174
    .line 175
    goto :goto_2

    .line 176
    :cond_5
    invoke-virtual {v1, v3}, Lqzm;->w(Ljava/lang/String;)V

    .line 177
    .line 178
    .line 179
    :goto_2
    invoke-virtual {p0}, Loas;->d()V

    .line 180
    .line 181
    .line 182
    iget-object v1, v0, Loam;->j:Ljava/lang/String;

    .line 183
    .line 184
    const-string v2, "PredefinedMode: "

    .line 185
    .line 186
    invoke-virtual {v2, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 187
    .line 188
    .line 189
    move-result-object v1

    .line 190
    invoke-virtual {p0, v0, v1}, Loas;->e(Loam;Ljava/lang/String;)V

    .line 191
    .line 192
    .line 193
    :goto_3
    return-void
.end method

.method public final d()V
    .locals 3

    .line 1
    iget-boolean v0, p0, Loas;->c:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object v0, p0, Loas;->d:Lomj;

    .line 6
    .line 7
    invoke-static {v0}, Lomk;->l(Lomj;)V

    .line 8
    .line 9
    .line 10
    iget-object v0, p0, Loas;->e:Ltse;

    .line 11
    .line 12
    const-class v1, Ltsf;

    .line 13
    .line 14
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 15
    .line 16
    .line 17
    move-result-object v2

    .line 18
    invoke-virtual {v2, v0, v1}, Lqpm;->g(Lqpl;Ljava/lang/Class;)V

    .line 19
    .line 20
    .line 21
    const/4 v0, 0x0

    .line 22
    iput-boolean v0, p0, Loas;->c:Z

    .line 23
    .line 24
    :cond_0
    return-void
.end method

.method public final synthetic dump(Landroid/util/Printer;Z)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic dump(Loby;Landroid/util/Printer;Z)V
    .locals 0

    .line 2
    return-void
.end method

.method public final e(Loam;Ljava/lang/String;)V
    .locals 0

    .line 1
    invoke-static {p1, p2}, Loap;->c(Loam;Ljava/lang/String;)Z

    .line 2
    .line 3
    .line 4
    move-result p2

    .line 5
    if-eqz p2, :cond_0

    .line 6
    .line 7
    iget-object p0, p0, Loas;->f:Landroid/content/Context;

    .line 8
    .line 9
    iget-object p1, p1, Loam;->j:Ljava/lang/String;

    .line 10
    .line 11
    invoke-static {p0}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    const p2, 0x7f140917

    .line 16
    .line 17
    .line 18
    invoke-virtual {p0, p2, p1}, Lcgm;->t(ILjava/lang/String;)V

    .line 19
    .line 20
    .line 21
    :cond_0
    return-void
.end method

.method public final gb(Landroid/content/Context;Lqkv;)V
    .locals 0

    .line 1
    const-string p1, "DeviceModeModule.onCreate"

    .line 2
    .line 3
    invoke-static {p1}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    invoke-virtual {p0}, Loas;->c()V

    .line 7
    .line 8
    .line 9
    sget-object p1, Loaq;->g:Lomh;

    .line 10
    .line 11
    iget-object p0, p0, Loas;->g:Lomf;

    .line 12
    .line 13
    invoke-interface {p1, p0}, Lomh;->i(Lomf;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 14
    .line 15
    .line 16
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 17
    .line 18
    .line 19
    return-void

    .line 20
    :catchall_0
    move-exception p0

    .line 21
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 22
    .line 23
    .line 24
    throw p0
.end method

.method public final gc()V
    .locals 1

    .line 1
    const-string v0, "DeviceModeModule.onDestroy"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    invoke-virtual {p0}, Loas;->d()V

    .line 7
    .line 8
    .line 9
    iget-object v0, p0, Loas;->i:Lriv;

    .line 10
    .line 11
    invoke-virtual {v0}, Lriv;->f()V

    .line 12
    .line 13
    .line 14
    sget-object v0, Loaq;->g:Lomh;

    .line 15
    .line 16
    iget-object p0, p0, Loas;->g:Lomf;

    .line 17
    .line 18
    invoke-interface {v0, p0}, Lomh;->k(Lomf;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 19
    .line 20
    .line 21
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 22
    .line 23
    .line 24
    return-void

    .line 25
    :catchall_0
    move-exception p0

    .line 26
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 27
    .line 28
    .line 29
    throw p0
.end method

.method public final synthetic getDumpableTag()Ljava/lang/String;
    .locals 0

    .line 1
    invoke-static {p0}, Lrfl;->B(Lobz;)Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final synthetic supportDumpOnWorkerThread()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method
