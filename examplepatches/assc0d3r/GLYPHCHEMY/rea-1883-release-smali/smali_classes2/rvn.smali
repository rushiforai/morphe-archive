.class public final Lrvn;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lxhg;

.field public static final b:Lomh;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/theme/inflater/utils/ThemeImageUtil"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lrvn;->a:Lxhg;

    .line 8
    .line 9
    const-string v0, "render_effect_blur"

    .line 10
    .line 11
    const/4 v1, 0x0

    .line 12
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    invoke-static {v0}, Lply;->c(Lomh;)V

    .line 17
    .line 18
    .line 19
    sput-object v0, Lrvn;->b:Lomh;

    .line 20
    .line 21
    return-void
.end method

.method public static a(IIII)I
    .locals 5

    .line 1
    const/16 v0, 0x200

    .line 2
    .line 3
    if-nez p2, :cond_0

    .line 4
    .line 5
    move p2, v0

    .line 6
    :cond_0
    int-to-double v1, p0

    .line 7
    int-to-double v3, p2

    .line 8
    div-double/2addr v1, v3

    .line 9
    invoke-static {v1, v2}, Ljava/lang/Math;->floor(D)D

    .line 10
    .line 11
    .line 12
    move-result-wide v1

    .line 13
    double-to-int p2, v1

    .line 14
    int-to-double v1, p1

    .line 15
    if-nez p3, :cond_1

    .line 16
    .line 17
    move p3, v0

    .line 18
    :cond_1
    int-to-double v3, p3

    .line 19
    div-double/2addr v1, v3

    .line 20
    invoke-static {v1, v2}, Ljava/lang/Math;->floor(D)D

    .line 21
    .line 22
    .line 23
    move-result-wide v0

    .line 24
    double-to-int p3, v0

    .line 25
    invoke-static {p2, p3}, Ljava/lang/Math;->min(II)I

    .line 26
    .line 27
    .line 28
    move-result p2

    .line 29
    invoke-static {p0, p1}, Ljava/lang/Math;->max(II)I

    .line 30
    .line 31
    .line 32
    move-result p0

    .line 33
    int-to-double p0, p0

    .line 34
    const-wide/high16 v0, 0x40a0000000000000L    # 2048.0

    .line 35
    .line 36
    div-double/2addr p0, v0

    .line 37
    invoke-static {p0, p1}, Ljava/lang/Math;->ceil(D)D

    .line 38
    .line 39
    .line 40
    move-result-wide p0

    .line 41
    double-to-int p0, p0

    .line 42
    if-gez p0, :cond_2

    .line 43
    .line 44
    sget-object p1, Lrvn;->a:Lxhg;

    .line 45
    .line 46
    sget-object p3, Lood;->a:Lood;

    .line 47
    .line 48
    invoke-virtual {p1, p3}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 49
    .line 50
    .line 51
    move-result-object p1

    .line 52
    const/16 p3, 0x9b

    .line 53
    .line 54
    const-string v0, "ThemeImageUtil.java"

    .line 55
    .line 56
    const-string v1, "com/google/android/libraries/inputmethod/theme/inflater/utils/ThemeImageUtil"

    .line 57
    .line 58
    const-string v2, "roundUpToNearestPowerOf2"

    .line 59
    .line 60
    invoke-interface {p1, v1, v2, p3, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 61
    .line 62
    .line 63
    move-result-object p1

    .line 64
    check-cast p1, Lxhd;

    .line 65
    .line 66
    const-string p3, "value should be >= 0, but is: %d"

    .line 67
    .line 68
    invoke-interface {p1, p3, p0}, Lxhd;->u(Ljava/lang/String;I)V

    .line 69
    .line 70
    .line 71
    const/4 p0, 0x0

    .line 72
    :cond_2
    if-nez p0, :cond_3

    .line 73
    .line 74
    const/4 p0, 0x1

    .line 75
    goto :goto_0

    .line 76
    :cond_3
    invoke-static {p0}, Ljava/lang/Integer;->highestOneBit(I)I

    .line 77
    .line 78
    .line 79
    move-result p1

    .line 80
    if-eq p1, p0, :cond_4

    .line 81
    .line 82
    shl-int/lit8 p0, p1, 0x1

    .line 83
    .line 84
    goto :goto_0

    .line 85
    :cond_4
    move p0, p1

    .line 86
    :goto_0
    invoke-static {p0, p2}, Ljava/lang/Math;->max(II)I

    .line 87
    .line 88
    .line 89
    move-result p0

    .line 90
    return p0
.end method

.method public static b(Ljava/io/InputStream;II)I
    .locals 3

    .line 1
    new-instance v0, Landroid/graphics/BitmapFactory$Options;

    .line 2
    .line 3
    invoke-direct {v0}, Landroid/graphics/BitmapFactory$Options;-><init>()V

    .line 4
    .line 5
    .line 6
    const/4 v1, 0x1

    .line 7
    iput-boolean v1, v0, Landroid/graphics/BitmapFactory$Options;->inJustDecodeBounds:Z

    .line 8
    .line 9
    const/4 v2, 0x0

    .line 10
    invoke-static {p0, v2, v0}, Landroid/graphics/BitmapFactory;->decodeStream(Ljava/io/InputStream;Landroid/graphics/Rect;Landroid/graphics/BitmapFactory$Options;)Landroid/graphics/Bitmap;

    .line 11
    .line 12
    .line 13
    iget p0, v0, Landroid/graphics/BitmapFactory$Options;->outWidth:I

    .line 14
    .line 15
    if-ltz p0, :cond_0

    .line 16
    .line 17
    iget p0, v0, Landroid/graphics/BitmapFactory$Options;->outHeight:I

    .line 18
    .line 19
    if-gez p0, :cond_1

    .line 20
    .line 21
    :cond_0
    move-object v0, v2

    .line 22
    :cond_1
    if-nez v0, :cond_2

    .line 23
    .line 24
    sget-object p0, Lrvn;->a:Lxhg;

    .line 25
    .line 26
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    check-cast p0, Lxhd;

    .line 31
    .line 32
    const/16 p1, 0x59

    .line 33
    .line 34
    const-string p2, "ThemeImageUtil.java"

    .line 35
    .line 36
    const-string v0, "com/google/android/libraries/inputmethod/theme/inflater/utils/ThemeImageUtil"

    .line 37
    .line 38
    const-string v2, "loadPreferredSamplingSizeFromDesiredSize"

    .line 39
    .line 40
    invoke-interface {p0, v0, v2, p1, p2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 41
    .line 42
    .line 43
    move-result-object p0

    .line 44
    check-cast p0, Lxhd;

    .line 45
    .line 46
    const-string p1, "Failed to decode bitmap bounds."

    .line 47
    .line 48
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 49
    .line 50
    .line 51
    goto :goto_0

    .line 52
    :cond_2
    iget p0, v0, Landroid/graphics/BitmapFactory$Options;->outWidth:I

    .line 53
    .line 54
    iget v0, v0, Landroid/graphics/BitmapFactory$Options;->outHeight:I

    .line 55
    .line 56
    invoke-static {p0, v0, p1, p2}, Lrvn;->a(IIII)I

    .line 57
    .line 58
    .line 59
    move-result v1

    .line 60
    :goto_0
    return v1
.end method

.method public static c(Landroid/content/Context;Landroid/graphics/Bitmap;F)Landroid/graphics/Bitmap;
    .locals 8

    .line 1
    const/4 v0, 0x0

    .line 2
    cmpg-float v0, p2, v0

    .line 3
    .line 4
    if-lez v0, :cond_2

    .line 5
    .line 6
    invoke-static {p2}, Ljava/lang/Float;->isNaN(F)Z

    .line 7
    .line 8
    .line 9
    move-result v0

    .line 10
    if-nez v0, :cond_2

    .line 11
    .line 12
    const/high16 v0, 0x41c80000    # 25.0f

    .line 13
    .line 14
    invoke-static {v0, p2}, Ljava/lang/Math;->min(FF)F

    .line 15
    .line 16
    .line 17
    move-result p2

    .line 18
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 19
    .line 20
    const/16 v1, 0x1f

    .line 21
    .line 22
    if-lt v0, v1, :cond_1

    .line 23
    .line 24
    sget-object v0, Lrvn;->b:Lomh;

    .line 25
    .line 26
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 27
    .line 28
    .line 29
    move-result-object v0

    .line 30
    check-cast v0, Ljava/lang/Boolean;

    .line 31
    .line 32
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 33
    .line 34
    .line 35
    move-result v0

    .line 36
    if-eqz v0, :cond_1

    .line 37
    .line 38
    const p0, 0x3f333333    # 0.7f

    .line 39
    .line 40
    .line 41
    mul-float/2addr p2, p0

    .line 42
    sget-boolean p0, Lskm;->b:Z

    .line 43
    .line 44
    if-eqz p0, :cond_0

    .line 45
    .line 46
    sget p0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 47
    .line 48
    const/16 v0, 0x22

    .line 49
    .line 50
    if-gt p0, v0, :cond_0

    .line 51
    .line 52
    add-float p0, p2, p2

    .line 53
    .line 54
    float-to-double v0, p0

    .line 55
    invoke-static {v0, v1}, Ljava/lang/Math;->ceil(D)D

    .line 56
    .line 57
    .line 58
    move-result-wide v0

    .line 59
    double-to-int p0, v0

    .line 60
    invoke-virtual {p1}, Landroid/graphics/Bitmap;->getWidth()I

    .line 61
    .line 62
    .line 63
    move-result v0

    .line 64
    shl-int/lit8 v1, p0, 0x1

    .line 65
    .line 66
    add-int/2addr v0, v1

    .line 67
    invoke-virtual {p1}, Landroid/graphics/Bitmap;->getHeight()I

    .line 68
    .line 69
    .line 70
    move-result v2

    .line 71
    add-int/2addr v2, v1

    .line 72
    sget-object v1, Landroid/graphics/Bitmap$Config;->ARGB_8888:Landroid/graphics/Bitmap$Config;

    .line 73
    .line 74
    invoke-static {v0, v2, v1}, Landroid/graphics/Bitmap;->createBitmap(IILandroid/graphics/Bitmap$Config;)Landroid/graphics/Bitmap;

    .line 75
    .line 76
    .line 77
    move-result-object v0

    .line 78
    new-instance v1, Landroid/graphics/BitmapShader;

    .line 79
    .line 80
    sget-object v2, Landroid/graphics/Shader$TileMode;->MIRROR:Landroid/graphics/Shader$TileMode;

    .line 81
    .line 82
    sget-object v3, Landroid/graphics/Shader$TileMode;->MIRROR:Landroid/graphics/Shader$TileMode;

    .line 83
    .line 84
    invoke-direct {v1, p1, v2, v3}, Landroid/graphics/BitmapShader;-><init>(Landroid/graphics/Bitmap;Landroid/graphics/Shader$TileMode;Landroid/graphics/Shader$TileMode;)V

    .line 85
    .line 86
    .line 87
    new-instance v2, Landroid/graphics/Matrix;

    .line 88
    .line 89
    invoke-direct {v2}, Landroid/graphics/Matrix;-><init>()V

    .line 90
    .line 91
    .line 92
    int-to-float v3, p0

    .line 93
    invoke-virtual {v2, v3, v3}, Landroid/graphics/Matrix;->setTranslate(FF)V

    .line 94
    .line 95
    .line 96
    invoke-virtual {v1, v2}, Landroid/graphics/BitmapShader;->setLocalMatrix(Landroid/graphics/Matrix;)V

    .line 97
    .line 98
    .line 99
    new-instance v7, Landroid/graphics/Paint;

    .line 100
    .line 101
    invoke-direct {v7}, Landroid/graphics/Paint;-><init>()V

    .line 102
    .line 103
    .line 104
    invoke-virtual {v7, v1}, Landroid/graphics/Paint;->setShader(Landroid/graphics/Shader;)Landroid/graphics/Shader;

    .line 105
    .line 106
    .line 107
    new-instance v2, Landroid/graphics/Canvas;

    .line 108
    .line 109
    invoke-direct {v2, v0}, Landroid/graphics/Canvas;-><init>(Landroid/graphics/Bitmap;)V

    .line 110
    .line 111
    .line 112
    invoke-virtual {v0}, Landroid/graphics/Bitmap;->getWidth()I

    .line 113
    .line 114
    .line 115
    move-result v1

    .line 116
    int-to-float v5, v1

    .line 117
    invoke-virtual {v0}, Landroid/graphics/Bitmap;->getHeight()I

    .line 118
    .line 119
    .line 120
    move-result v1

    .line 121
    int-to-float v6, v1

    .line 122
    const/4 v3, 0x0

    .line 123
    const/4 v4, 0x0

    .line 124
    invoke-virtual/range {v2 .. v7}, Landroid/graphics/Canvas;->drawRect(FFFFLandroid/graphics/Paint;)V

    .line 125
    .line 126
    .line 127
    invoke-static {v0, p2}, Lrvn;->g(Landroid/graphics/Bitmap;F)Landroid/graphics/Bitmap;

    .line 128
    .line 129
    .line 130
    move-result-object p2

    .line 131
    invoke-virtual {p1}, Landroid/graphics/Bitmap;->getWidth()I

    .line 132
    .line 133
    .line 134
    move-result v0

    .line 135
    invoke-virtual {p1}, Landroid/graphics/Bitmap;->getHeight()I

    .line 136
    .line 137
    .line 138
    move-result v1

    .line 139
    invoke-static {p2, p0, p0, v0, v1}, Landroid/graphics/Bitmap;->createBitmap(Landroid/graphics/Bitmap;IIII)Landroid/graphics/Bitmap;

    .line 140
    .line 141
    .line 142
    move-result-object p0

    .line 143
    invoke-virtual {p1}, Landroid/graphics/Bitmap;->getDensity()I

    .line 144
    .line 145
    .line 146
    move-result p1

    .line 147
    invoke-virtual {p0, p1}, Landroid/graphics/Bitmap;->setDensity(I)V

    .line 148
    .line 149
    .line 150
    move-object p1, p0

    .line 151
    goto :goto_0

    .line 152
    :cond_0
    invoke-static {p1, p2}, Lrvn;->g(Landroid/graphics/Bitmap;F)Landroid/graphics/Bitmap;

    .line 153
    .line 154
    .line 155
    move-result-object p1

    .line 156
    goto :goto_0

    .line 157
    :cond_1
    invoke-static {p0, p1, p2}, Lrvn;->h(Landroid/content/Context;Landroid/graphics/Bitmap;F)Landroid/graphics/Bitmap;

    .line 158
    .line 159
    .line 160
    move-result-object p1

    .line 161
    :cond_2
    :goto_0
    return-object p1
.end method

.method public static d(Ljava/io/InputStream;I)Landroid/graphics/Bitmap;
    .locals 5

    .line 1
    if-gtz p1, :cond_0

    .line 2
    .line 3
    sget-object v0, Lrvn;->a:Lxhg;

    .line 4
    .line 5
    sget-object v1, Lood;->a:Lood;

    .line 6
    .line 7
    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    const/16 v1, 0xa8

    .line 12
    .line 13
    const-string v2, "ThemeImageUtil.java"

    .line 14
    .line 15
    const-string v3, "com/google/android/libraries/inputmethod/theme/inflater/utils/ThemeImageUtil"

    .line 16
    .line 17
    const-string v4, "loadBitmapWithSampling"

    .line 18
    .line 19
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    check-cast v0, Lxhd;

    .line 24
    .line 25
    const-string v1, "samplingSize should be >= 1, but is: %d"

    .line 26
    .line 27
    invoke-interface {v0, v1, p1}, Lxhd;->u(Ljava/lang/String;I)V

    .line 28
    .line 29
    .line 30
    const/4 p1, 0x1

    .line 31
    :cond_0
    new-instance v0, Landroid/graphics/BitmapFactory$Options;

    .line 32
    .line 33
    invoke-direct {v0}, Landroid/graphics/BitmapFactory$Options;-><init>()V

    .line 34
    .line 35
    .line 36
    iput p1, v0, Landroid/graphics/BitmapFactory$Options;->inSampleSize:I

    .line 37
    .line 38
    const/4 p1, 0x0

    .line 39
    invoke-static {p0, p1, v0}, Landroid/graphics/BitmapFactory;->decodeStream(Ljava/io/InputStream;Landroid/graphics/Rect;Landroid/graphics/BitmapFactory$Options;)Landroid/graphics/Bitmap;

    .line 40
    .line 41
    .line 42
    move-result-object p0

    .line 43
    return-object p0
.end method

.method public static e(Landroid/graphics/Bitmap;Ljava/io/OutputStream;)V
    .locals 2

    .line 1
    invoke-virtual {p0}, Landroid/graphics/Bitmap;->hasAlpha()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    sget-object v0, Landroid/graphics/Bitmap$CompressFormat;->PNG:Landroid/graphics/Bitmap$CompressFormat;

    .line 8
    .line 9
    goto :goto_0

    .line 10
    :cond_0
    sget-object v0, Landroid/graphics/Bitmap$CompressFormat;->JPEG:Landroid/graphics/Bitmap$CompressFormat;

    .line 11
    .line 12
    :goto_0
    const/16 v1, 0x5a

    .line 13
    .line 14
    invoke-virtual {p0, v0, v1, p1}, Landroid/graphics/Bitmap;->compress(Landroid/graphics/Bitmap$CompressFormat;ILjava/io/OutputStream;)Z

    .line 15
    .line 16
    .line 17
    return-void
.end method

.method public static f(Landroid/graphics/Bitmap;)[B
    .locals 1

    .line 1
    new-instance v0, Ljava/io/ByteArrayOutputStream;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/io/ByteArrayOutputStream;-><init>()V

    .line 4
    .line 5
    .line 6
    invoke-static {p0, v0}, Lrvn;->e(Landroid/graphics/Bitmap;Ljava/io/OutputStream;)V

    .line 7
    .line 8
    .line 9
    invoke-virtual {v0}, Ljava/io/ByteArrayOutputStream;->toByteArray()[B

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    return-object p0
.end method

.method private static g(Landroid/graphics/Bitmap;F)Landroid/graphics/Bitmap;
    .locals 10

    .line 1
    new-instance v1, Landroid/graphics/RenderNode;

    .line 2
    .line 3
    const-string v0, "BlurEffect"

    .line 4
    .line 5
    invoke-direct {v1, v0}, Landroid/graphics/RenderNode;-><init>(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    new-instance v2, Landroid/graphics/HardwareRenderer;

    .line 9
    .line 10
    invoke-direct {v2}, Landroid/graphics/HardwareRenderer;-><init>()V

    .line 11
    .line 12
    .line 13
    :try_start_0
    invoke-virtual {p0}, Landroid/graphics/Bitmap;->getWidth()I

    .line 14
    .line 15
    .line 16
    move-result v3

    .line 17
    invoke-virtual {p0}, Landroid/graphics/Bitmap;->getHeight()I

    .line 18
    .line 19
    .line 20
    move-result v4

    .line 21
    const/4 v6, 0x1

    .line 22
    const-wide/16 v7, 0x300

    .line 23
    .line 24
    const/4 v5, 0x1

    .line 25
    invoke-static/range {v3 .. v8}, Lck$$ExternalSyntheticApiModelOutline0;->m(IIIIJ)Landroid/media/ImageReader;

    .line 26
    .line 27
    .line 28
    move-result-object v3
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_6

    .line 29
    :try_start_1
    invoke-virtual {v3}, Landroid/media/ImageReader;->getSurface()Landroid/view/Surface;

    .line 30
    .line 31
    .line 32
    move-result-object v0

    .line 33
    invoke-static {v2, v0}, Ley$$ExternalSyntheticApiModelOutline0;->m(Landroid/graphics/HardwareRenderer;Landroid/view/Surface;)V

    .line 34
    .line 35
    .line 36
    invoke-static {v2, v1}, Ley$$ExternalSyntheticApiModelOutline0;->m(Landroid/graphics/HardwareRenderer;Landroid/graphics/RenderNode;)V

    .line 37
    .line 38
    .line 39
    invoke-virtual {v3}, Landroid/media/ImageReader;->getWidth()I

    .line 40
    .line 41
    .line 42
    move-result v0

    .line 43
    invoke-virtual {v3}, Landroid/media/ImageReader;->getHeight()I

    .line 44
    .line 45
    .line 46
    move-result v4

    .line 47
    const/4 v5, 0x0

    .line 48
    invoke-static {v1, v5, v5, v0, v4}, Ley$$ExternalSyntheticApiModelOutline0;->m(Landroid/graphics/RenderNode;IIII)Z

    .line 49
    .line 50
    .line 51
    sget-object v0, Landroid/graphics/Shader$TileMode;->MIRROR:Landroid/graphics/Shader$TileMode;

    .line 52
    .line 53
    invoke-static {p1, p1, v0}, Lht$$ExternalSyntheticApiModelOutline0;->m(FFLandroid/graphics/Shader$TileMode;)Landroid/graphics/RenderEffect;

    .line 54
    .line 55
    .line 56
    move-result-object p1

    .line 57
    invoke-static {v1, p1}, Lpz$$ExternalSyntheticApiModelOutline6;->m(Landroid/graphics/RenderNode;Landroid/graphics/RenderEffect;)Z

    .line 58
    .line 59
    .line 60
    invoke-static {v1}, Ley$$ExternalSyntheticApiModelOutline0;->m(Landroid/graphics/RenderNode;)Landroid/graphics/RecordingCanvas;

    .line 61
    .line 62
    .line 63
    move-result-object p1

    .line 64
    const/4 v0, 0x0

    .line 65
    const/4 v4, 0x0

    .line 66
    invoke-virtual {p1, p0, v0, v0, v4}, Landroid/graphics/Canvas;->drawBitmap(Landroid/graphics/Bitmap;FFLandroid/graphics/Paint;)V

    .line 67
    .line 68
    .line 69
    invoke-static {v1}, Ley$$ExternalSyntheticApiModelOutline0;->m(Landroid/graphics/RenderNode;)V

    .line 70
    .line 71
    .line 72
    invoke-static {v2}, Ley$$ExternalSyntheticApiModelOutline0;->m(Landroid/graphics/HardwareRenderer;)Landroid/graphics/HardwareRenderer$FrameRenderRequest;

    .line 73
    .line 74
    .line 75
    move-result-object p1

    .line 76
    const/4 v0, 0x1

    .line 77
    invoke-static {p1, v0}, Ley$$ExternalSyntheticApiModelOutline0;->m(Landroid/graphics/HardwareRenderer$FrameRenderRequest;Z)Landroid/graphics/HardwareRenderer$FrameRenderRequest;

    .line 78
    .line 79
    .line 80
    move-result-object p1

    .line 81
    invoke-static {p1}, Ley$$ExternalSyntheticApiModelOutline0;->m(Landroid/graphics/HardwareRenderer$FrameRenderRequest;)I

    .line 82
    .line 83
    .line 84
    invoke-virtual {v3}, Landroid/media/ImageReader;->acquireNextImage()Landroid/media/Image;

    .line 85
    .line 86
    .line 87
    move-result-object p1
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_4

    .line 88
    const-string v0, "com/google/android/libraries/inputmethod/theme/inflater/utils/ThemeImageUtil"

    .line 89
    .line 90
    const-string v6, "ThemeImageUtil.java"

    .line 91
    .line 92
    if-nez p1, :cond_0

    .line 93
    .line 94
    :try_start_2
    sget-object v4, Lrvn;->a:Lxhg;

    .line 95
    .line 96
    invoke-virtual {v4}, Lxgw;->b()Lxhu;

    .line 97
    .line 98
    .line 99
    move-result-object v4

    .line 100
    check-cast v4, Lxhd;

    .line 101
    .line 102
    const-string v5, "blurBitmapByRenderEffectInternal"

    .line 103
    .line 104
    const/16 v7, 0x10f

    .line 105
    .line 106
    invoke-interface {v4, v0, v5, v7, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 107
    .line 108
    .line 109
    move-result-object v0

    .line 110
    check-cast v0, Lxhd;

    .line 111
    .line 112
    const-string v4, "Failed to blur an image."

    .line 113
    .line 114
    invoke-interface {v0, v4}, Lxhd;->t(Ljava/lang/String;)V

    .line 115
    .line 116
    .line 117
    if-eqz v3, :cond_7

    .line 118
    .line 119
    goto :goto_1

    .line 120
    :cond_0
    sget-boolean v7, Lskm;->b:Z

    .line 121
    .line 122
    if-eqz v7, :cond_1

    .line 123
    .line 124
    invoke-virtual {p1}, Landroid/media/Image;->getPlanes()[Landroid/media/Image$Plane;

    .line 125
    .line 126
    .line 127
    move-result-object v0

    .line 128
    if-eqz v0, :cond_4

    .line 129
    .line 130
    array-length v6, v0

    .line 131
    if-eqz v6, :cond_4

    .line 132
    .line 133
    invoke-virtual {p1}, Landroid/media/Image;->getWidth()I

    .line 134
    .line 135
    .line 136
    move-result v4

    .line 137
    invoke-virtual {p1}, Landroid/media/Image;->getHeight()I

    .line 138
    .line 139
    .line 140
    move-result v6

    .line 141
    sget-object v7, Landroid/graphics/Bitmap$Config;->ARGB_8888:Landroid/graphics/Bitmap$Config;

    .line 142
    .line 143
    invoke-static {v4, v6, v7}, Landroid/graphics/Bitmap;->createBitmap(IILandroid/graphics/Bitmap$Config;)Landroid/graphics/Bitmap;

    .line 144
    .line 145
    .line 146
    move-result-object v4

    .line 147
    aget-object v0, v0, v5

    .line 148
    .line 149
    invoke-virtual {v0}, Landroid/media/Image$Plane;->getBuffer()Ljava/nio/ByteBuffer;

    .line 150
    .line 151
    .line 152
    move-result-object v0

    .line 153
    invoke-virtual {v4, v0}, Landroid/graphics/Bitmap;->copyPixelsFromBuffer(Ljava/nio/Buffer;)V

    .line 154
    .line 155
    .line 156
    goto :goto_0

    .line 157
    :cond_1
    invoke-static {p1}, Lfe$$ExternalSyntheticApiModelOutline0;->m(Landroid/media/Image;)Landroid/hardware/HardwareBuffer;

    .line 158
    .line 159
    .line 160
    move-result-object v5
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_2

    .line 161
    const-string v7, "createBitmapFromImage"

    .line 162
    .line 163
    if-nez v5, :cond_2

    .line 164
    .line 165
    :try_start_3
    sget-object v8, Lrvn;->a:Lxhg;

    .line 166
    .line 167
    invoke-virtual {v8}, Lxgw;->b()Lxhu;

    .line 168
    .line 169
    .line 170
    move-result-object v8

    .line 171
    check-cast v8, Lxhd;

    .line 172
    .line 173
    const/16 v9, 0x140

    .line 174
    .line 175
    invoke-interface {v8, v0, v7, v9, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 176
    .line 177
    .line 178
    move-result-object v0

    .line 179
    check-cast v0, Lxhd;

    .line 180
    .line 181
    const-string v6, "Failed to get a hardware buffer."

    .line 182
    .line 183
    invoke-interface {v0, v6}, Lxhd;->t(Ljava/lang/String;)V

    .line 184
    .line 185
    .line 186
    goto :goto_0

    .line 187
    :cond_2
    invoke-static {v5, v4}, Ley$$ExternalSyntheticApiModelOutline0;->m(Landroid/hardware/HardwareBuffer;Landroid/graphics/ColorSpace;)Landroid/graphics/Bitmap;

    .line 188
    .line 189
    .line 190
    move-result-object v4

    .line 191
    if-nez v4, :cond_3

    .line 192
    .line 193
    sget-object v8, Lrvn;->a:Lxhg;

    .line 194
    .line 195
    invoke-virtual {v8}, Lxgw;->b()Lxhu;

    .line 196
    .line 197
    .line 198
    move-result-object v8

    .line 199
    check-cast v8, Lxhd;

    .line 200
    .line 201
    const/16 v9, 0x145

    .line 202
    .line 203
    invoke-interface {v8, v0, v7, v9, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 204
    .line 205
    .line 206
    move-result-object v0

    .line 207
    check-cast v0, Lxhd;

    .line 208
    .line 209
    const-string v6, "Failed to wrap a hardware buffer."

    .line 210
    .line 211
    invoke-interface {v0, v6}, Lxhd;->t(Ljava/lang/String;)V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 212
    .line 213
    .line 214
    :cond_3
    :try_start_4
    invoke-static {v5}, Lck$$ExternalSyntheticApiModelOutline1;->m(Landroid/hardware/HardwareBuffer;)V
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_2

    .line 215
    .line 216
    .line 217
    :cond_4
    :goto_0
    if-nez v4, :cond_5

    .line 218
    .line 219
    :try_start_5
    invoke-virtual {p1}, Landroid/media/Image;->close()V
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_4

    .line 220
    .line 221
    .line 222
    if-eqz v3, :cond_7

    .line 223
    .line 224
    :goto_1
    :try_start_6
    invoke-virtual {v3}, Landroid/media/ImageReader;->close()V
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_6

    .line 225
    .line 226
    .line 227
    goto :goto_2

    .line 228
    :cond_5
    :try_start_7
    invoke-virtual {p0}, Landroid/graphics/Bitmap;->getDensity()I

    .line 229
    .line 230
    .line 231
    move-result p0

    .line 232
    invoke-virtual {v4, p0}, Landroid/graphics/Bitmap;->setDensity(I)V
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_2

    .line 233
    .line 234
    .line 235
    :try_start_8
    invoke-virtual {p1}, Landroid/media/Image;->close()V
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_4

    .line 236
    .line 237
    .line 238
    if-eqz v3, :cond_6

    .line 239
    .line 240
    :try_start_9
    invoke-virtual {v3}, Landroid/media/ImageReader;->close()V
    :try_end_9
    .catchall {:try_start_9 .. :try_end_9} :catchall_6

    .line 241
    .line 242
    .line 243
    :cond_6
    move-object p0, v4

    .line 244
    :cond_7
    :goto_2
    invoke-static {v1}, Ley$$ExternalSyntheticApiModelOutline0;->m$1(Landroid/graphics/RenderNode;)V

    .line 245
    .line 246
    .line 247
    invoke-static {v2}, Ley$$ExternalSyntheticApiModelOutline0;->m(Landroid/graphics/HardwareRenderer;)V

    .line 248
    .line 249
    .line 250
    return-object p0

    .line 251
    :catchall_0
    move-exception v0

    .line 252
    move-object p0, v0

    .line 253
    if-eqz v5, :cond_8

    .line 254
    .line 255
    :try_start_a
    invoke-static {v5}, Lck$$ExternalSyntheticApiModelOutline1;->m(Landroid/hardware/HardwareBuffer;)V
    :try_end_a
    .catchall {:try_start_a .. :try_end_a} :catchall_1

    .line 256
    .line 257
    .line 258
    goto :goto_3

    .line 259
    :catchall_1
    move-exception v0

    .line 260
    :try_start_b
    invoke-virtual {p0, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 261
    .line 262
    .line 263
    :cond_8
    :goto_3
    throw p0
    :try_end_b
    .catchall {:try_start_b .. :try_end_b} :catchall_2

    .line 264
    :catchall_2
    move-exception v0

    .line 265
    move-object p0, v0

    .line 266
    if-eqz p1, :cond_9

    .line 267
    .line 268
    :try_start_c
    invoke-virtual {p1}, Landroid/media/Image;->close()V
    :try_end_c
    .catchall {:try_start_c .. :try_end_c} :catchall_3

    .line 269
    .line 270
    .line 271
    goto :goto_4

    .line 272
    :catchall_3
    move-exception v0

    .line 273
    move-object p1, v0

    .line 274
    :try_start_d
    invoke-virtual {p0, p1}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 275
    .line 276
    .line 277
    :cond_9
    :goto_4
    throw p0
    :try_end_d
    .catchall {:try_start_d .. :try_end_d} :catchall_4

    .line 278
    :catchall_4
    move-exception v0

    .line 279
    move-object p0, v0

    .line 280
    if-eqz v3, :cond_a

    .line 281
    .line 282
    :try_start_e
    invoke-virtual {v3}, Landroid/media/ImageReader;->close()V
    :try_end_e
    .catchall {:try_start_e .. :try_end_e} :catchall_5

    .line 283
    .line 284
    .line 285
    goto :goto_5

    .line 286
    :catchall_5
    move-exception v0

    .line 287
    move-object p1, v0

    .line 288
    :try_start_f
    invoke-virtual {p0, p1}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 289
    .line 290
    .line 291
    :cond_a
    :goto_5
    throw p0
    :try_end_f
    .catchall {:try_start_f .. :try_end_f} :catchall_6

    .line 292
    :catchall_6
    move-exception v0

    .line 293
    move-object p0, v0

    .line 294
    invoke-static {v1}, Ley$$ExternalSyntheticApiModelOutline0;->m$1(Landroid/graphics/RenderNode;)V

    .line 295
    .line 296
    .line 297
    invoke-static {v2}, Ley$$ExternalSyntheticApiModelOutline0;->m(Landroid/graphics/HardwareRenderer;)V

    .line 298
    .line 299
    .line 300
    throw p0
.end method

.method private static h(Landroid/content/Context;Landroid/graphics/Bitmap;F)Landroid/graphics/Bitmap;
    .locals 9

    .line 1
    invoke-virtual {p1}, Landroid/graphics/Bitmap;->getConfig()Landroid/graphics/Bitmap$Config;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    if-eqz v0, :cond_7

    .line 6
    .line 7
    const/4 v1, 0x0

    .line 8
    :try_start_0
    sget-object v2, Lrvj;->a:Lnyp;

    .line 9
    .line 10
    iget-object v3, v2, Lnyp;->a:Ljava/lang/Object;

    .line 11
    .line 12
    monitor-enter v3
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_4

    .line 13
    :try_start_1
    move-object v4, v3

    .line 14
    check-cast v4, Ljava/util/WeakHashMap;

    .line 15
    .line 16
    invoke-virtual {v4, p0}, Ljava/util/WeakHashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 17
    .line 18
    .line 19
    move-result-object v4

    .line 20
    if-nez v4, :cond_0

    .line 21
    .line 22
    iget-object v2, v2, Lnyp;->b:Ljava/lang/Object;

    .line 23
    .line 24
    invoke-static {p0}, Landroid/renderscript/RenderScript;->create(Landroid/content/Context;)Landroid/renderscript/RenderScript;

    .line 25
    .line 26
    .line 27
    move-result-object v4

    .line 28
    move-object v2, v3

    .line 29
    check-cast v2, Ljava/util/WeakHashMap;

    .line 30
    .line 31
    invoke-virtual {v2, p0, v4}, Ljava/util/WeakHashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 32
    .line 33
    .line 34
    :cond_0
    monitor-exit v3
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_3

    .line 35
    :try_start_2
    check-cast v4, Landroid/renderscript/RenderScript;

    .line 36
    .line 37
    invoke-static {v4, p1}, Landroid/renderscript/Allocation;->createFromBitmap(Landroid/renderscript/RenderScript;Landroid/graphics/Bitmap;)Landroid/renderscript/Allocation;

    .line 38
    .line 39
    .line 40
    move-result-object p0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_4

    .line 41
    :try_start_3
    invoke-virtual {p1}, Landroid/graphics/Bitmap;->getWidth()I

    .line 42
    .line 43
    .line 44
    move-result v2

    .line 45
    invoke-virtual {p1}, Landroid/graphics/Bitmap;->getHeight()I

    .line 46
    .line 47
    .line 48
    move-result v3

    .line 49
    invoke-static {v2, v3, v0}, Landroid/graphics/Bitmap;->createBitmap(IILandroid/graphics/Bitmap$Config;)Landroid/graphics/Bitmap;

    .line 50
    .line 51
    .line 52
    move-result-object v0

    .line 53
    invoke-virtual {p1}, Landroid/graphics/Bitmap;->getDensity()I

    .line 54
    .line 55
    .line 56
    move-result p1

    .line 57
    invoke-virtual {v0, p1}, Landroid/graphics/Bitmap;->setDensity(I)V

    .line 58
    .line 59
    .line 60
    invoke-static {v4, v0}, Landroid/renderscript/Allocation;->createFromBitmap(Landroid/renderscript/RenderScript;Landroid/graphics/Bitmap;)Landroid/renderscript/Allocation;

    .line 61
    .line 62
    .line 63
    move-result-object p1
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_2

    .line 64
    :try_start_4
    invoke-static {v4}, Landroid/renderscript/Element;->U8_4(Landroid/renderscript/RenderScript;)Landroid/renderscript/Element;

    .line 65
    .line 66
    .line 67
    move-result-object v2

    .line 68
    invoke-static {v4, v2}, Landroid/renderscript/ScriptIntrinsicBlur;->create(Landroid/renderscript/RenderScript;Landroid/renderscript/Element;)Landroid/renderscript/ScriptIntrinsicBlur;

    .line 69
    .line 70
    .line 71
    move-result-object v2
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_1

    .line 72
    :try_start_5
    invoke-virtual {v2, p2}, Landroid/renderscript/ScriptIntrinsicBlur;->setRadius(F)V

    .line 73
    .line 74
    .line 75
    invoke-virtual {v2, p0}, Landroid/renderscript/ScriptIntrinsicBlur;->setInput(Landroid/renderscript/Allocation;)V

    .line 76
    .line 77
    .line 78
    invoke-virtual {v2, p1}, Landroid/renderscript/ScriptIntrinsicBlur;->forEach(Landroid/renderscript/Allocation;)V

    .line 79
    .line 80
    .line 81
    invoke-virtual {p1, v0}, Landroid/renderscript/Allocation;->copyTo(Landroid/graphics/Bitmap;)V
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_0

    .line 82
    .line 83
    .line 84
    if-eqz v2, :cond_1

    .line 85
    .line 86
    :try_start_6
    invoke-virtual {v2}, Landroid/renderscript/ScriptIntrinsicBlur;->destroy()V

    .line 87
    .line 88
    .line 89
    :cond_1
    if-eqz p1, :cond_2

    .line 90
    .line 91
    invoke-virtual {p1}, Landroid/renderscript/Allocation;->destroy()V

    .line 92
    .line 93
    .line 94
    :cond_2
    if-eqz p0, :cond_3

    .line 95
    .line 96
    invoke-virtual {p0}, Landroid/renderscript/Allocation;->destroy()V
    :try_end_6
    .catch Landroid/renderscript/RSRuntimeException; {:try_start_6 .. :try_end_6} :catch_0

    .line 97
    .line 98
    .line 99
    :cond_3
    move-object p1, v0

    .line 100
    goto :goto_3

    .line 101
    :catchall_0
    move-exception v0

    .line 102
    move-object p2, v0

    .line 103
    goto :goto_2

    .line 104
    :catchall_1
    move-exception v0

    .line 105
    move-object p2, v0

    .line 106
    move-object v2, v1

    .line 107
    goto :goto_2

    .line 108
    :catchall_2
    move-exception v0

    .line 109
    move-object p1, v0

    .line 110
    move-object p2, p1

    .line 111
    move-object p1, v1

    .line 112
    goto :goto_1

    .line 113
    :goto_0
    :try_start_7
    monitor-exit v3
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_3

    .line 114
    :try_start_8
    throw p0
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_4

    .line 115
    :catchall_3
    move-exception v0

    .line 116
    move-object p0, v0

    .line 117
    goto :goto_0

    .line 118
    :catchall_4
    move-exception v0

    .line 119
    move-object p0, v0

    .line 120
    move-object p2, p0

    .line 121
    move-object p0, v1

    .line 122
    move-object p1, p0

    .line 123
    :goto_1
    move-object v2, p1

    .line 124
    :goto_2
    if-eqz v2, :cond_4

    .line 125
    .line 126
    :try_start_9
    invoke-virtual {v2}, Landroid/renderscript/ScriptIntrinsicBlur;->destroy()V

    .line 127
    .line 128
    .line 129
    :cond_4
    if-eqz p1, :cond_5

    .line 130
    .line 131
    invoke-virtual {p1}, Landroid/renderscript/Allocation;->destroy()V

    .line 132
    .line 133
    .line 134
    :cond_5
    if-eqz p0, :cond_6

    .line 135
    .line 136
    invoke-virtual {p0}, Landroid/renderscript/Allocation;->destroy()V

    .line 137
    .line 138
    .line 139
    :cond_6
    throw p2
    :try_end_9
    .catch Landroid/renderscript/RSRuntimeException; {:try_start_9 .. :try_end_9} :catch_0

    .line 140
    :catch_0
    move-exception v0

    .line 141
    move-object p0, v0

    .line 142
    move-object v8, p0

    .line 143
    sget-object p0, Lrvn;->a:Lxhg;

    .line 144
    .line 145
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 146
    .line 147
    .line 148
    move-result-object v2

    .line 149
    const-string v3, "RenderScript internal error."

    .line 150
    .line 151
    const-string v4, "com/google/android/libraries/inputmethod/theme/inflater/utils/ThemeImageUtil"

    .line 152
    .line 153
    const-string v5, "blurBitmapByRenderScript"

    .line 154
    .line 155
    const/16 v6, 0x176

    .line 156
    .line 157
    const-string v7, "ThemeImageUtil.java"

    .line 158
    .line 159
    invoke-static/range {v2 .. v8}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 160
    .line 161
    .line 162
    move-object p1, v1

    .line 163
    :cond_7
    :goto_3
    return-object p1
.end method
