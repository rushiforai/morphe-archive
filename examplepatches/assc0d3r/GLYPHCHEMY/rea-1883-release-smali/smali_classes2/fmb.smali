.class public final Lfmb;
.super Landroid/graphics/RuntimeShader;
.source "PG"


# static fields
.field private static final n:[F

.field private static final o:[I


# instance fields
.field public final a:F

.field public final b:F

.field public c:J

.field public d:F

.field public e:F

.field public f:F

.field public g:J

.field public h:F

.field public i:F

.field public j:F

.field public k:F

.field public l:F

.field public m:F

.field private p:Landroid/graphics/BitmapShader;

.field private q:Z

.field private r:Landroid/animation/ValueAnimator;

.field private s:F


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const/16 v0, 0xe

    .line 2
    .line 3
    new-array v1, v0, [F

    .line 4
    .line 5
    fill-array-data v1, :array_0

    .line 6
    .line 7
    .line 8
    sput-object v1, Lfmb;->n:[F

    .line 9
    .line 10
    new-array v0, v0, [I

    .line 11
    .line 12
    fill-array-data v0, :array_1

    .line 13
    .line 14
    .line 15
    sput-object v0, Lfmb;->o:[I

    .line 16
    .line 17
    return-void

    .line 18
    nop

    .line 19
    :array_0
    .array-data 4
        0x3e4ccccd    # 0.2f
        0x3e851eb8    # 0.26f
        0x3e947ae1    # 0.29f
        0x3ea8f5c3    # 0.33f
        0x3ec7ae14    # 0.39f
        0x3ee147ae    # 0.44f
        0x3efae148    # 0.49f
        0x3f11eb85    # 0.57f
        0x3f1c28f6    # 0.61f
        0x3f2b851f    # 0.67f
        0x3f3d70a4    # 0.74f
        0x3f47ae14    # 0.78f
        0x3f51eb85    # 0.82f
        0x3f666666    # 0.9f
    .end array-data

    .line 20
    .line 21
    :array_1
    .array-data 4
        -0xce7901
        -0x6c8701
        -0x6942a
        -0x3bec1
        -0x3bec1
        -0x94d5
        -0x13900
        -0x24f1
        -0x7721be
        -0xf143a1
        -0xf143a1
        -0xff5645
        -0xc36f01
        -0xce7901
    .end array-data
.end method

.method public constructor <init>(Lfmd;)V
    .locals 1

    .line 1
    const-string v0, "uniform vec2 in_size;\nlayout(color) uniform vec4 in_color_start;\nlayout(color) uniform vec4 in_color_end;\nuniform float in_Inset;\nuniform float in_CornerRadius;\nuniform float in_FeatherRadius;\nuniform float in_OffsetY;\n\nuniform int in_use_turbulence;\nuniform int in_single_noise;\nuniform float in_gridNum;\nuniform vec3 in_noiseMove;\nuniform float in_noise_threshold_min;\nuniform float in_noise_threshold_max;\nuniform float in_warpAmplitude;\nuniform float in_noiseRatio;\nuniform float in_gradient_alpha;\nuniform shader in_gradient_lut;\n\nfloat dist_to_range(float x, float x1, float x2) {\n  float d1 = x - x1;\n  float d2 = x - x2;\n  return min(abs(d1), abs(d2)) * sign(d1 * d2);\n}\n\nfloat dist_to_rect(vec2 n, float x1, float y1, float x2, float y2) {\n  float dx = dist_to_range(n.x, x1, x2);\n  float dy = dist_to_range(n.y, y1, y2);\n  float out_x = step(0.0, dx);\n  float out_y = step(0.0, dy);\n  float in_rect = step(2.0, 2.0 - out_x - out_y);\n  float dist_out = length(vec2(dx * out_x, dy * out_y));\n  float dist_in = max(dx, dy);\n  return dist_in * in_rect + dist_out * (1.0 - in_rect);\n}\n\nfloat feather(float x, float noiseVal) {\n  float xx = x;\n  float a = 1. / (1.0 + exp(-xx/.5/(1.+noiseVal*2.)));\n  return a;\n}\n\nhalf getColorTurbulenceMask(float luma) {\n  luma = luma * 0.5 + 0.5;\n  return clamp(luma, 0.0, 1.0);\n}\n\nint imod(int a, int b) {\n  return a - (b * (a / b));\n}\n\nivec3 imod(ivec3 a, int b) {\n  return ivec3(imod(a.x, b), imod(a.y, b), imod(a.z, b));\n}\n\nvec3 hash(vec3 p) {\n  ivec3 v = ivec3(p);\n  v = v * 1671731 + 10139267;\n  v.x += v.y * v.z;\n  v.y += v.z * v.x;\n  v.z += v.x * v.y;\n  ivec3 v2 = v / 65536;\n  v = imod((10 - imod((v + v2), 10)), 10);\n  v.x += v.y * v.z;\n  v.y += v.z * v.x;\n  v.z += v.x * v.y;\n  return vec3(sin(float(v.x)), cos(float(v.y)), sin(float(v.z)));\n}\n\nconst float SKEW = 0.3333333;\nconst float UNSKEW = 0.1666667;\n\nfloat simplex3d(vec3 p) {\n  vec3 s = floor(p + (p.x + p.y + p.z) * SKEW);\n  vec3 u = s - (s.x + s.y + s.z) * UNSKEW;\n  vec3 c0 = p - u;\n  vec3 en = c0 - c0.yzx;\n  en = step(vec3(0.0), en);\n  vec3 offset1 = en * (1.0 - en.zxy);\n  vec3 offset2 = 1.0 - en.zxy * (1.0 - en);\n  vec3 offset3 = vec3(1.0);\n  vec3 c1 = c0 - offset1 + UNSKEW;\n  vec3 c2 = c0 - offset2 + UNSKEW * 2.0;\n  vec3 c3 = c0 - offset3 + UNSKEW * 3.0;\n  vec4 w;\n  w.x = dot(c0, c0);\n  w.y = dot(c1, c1);\n  w.z = dot(c2, c2);\n  w.w = dot(c3, c3);\n  w = max(0.6 - w, 0.0);\n  vec4 nc;\n  nc.x = dot(hash(s), c0);\n  nc.y = dot(hash(s + offset1), c1);\n  nc.z = dot(hash(s + offset2), c2);\n  nc.w = dot(hash(s + offset3), c3);\n  nc *= w*w*w*w;\n  return dot(vec4(32.0), nc);\n}\n\nfloat turbulenceNoise(vec2 p) {\n  vec2 uv = p / in_size.yy;\n  vec3 noiseP = vec3(uv + in_noiseMove.xy, in_noiseMove.z) * in_gridNum;\n  return getColorTurbulenceMask(simplex3d(noiseP));\n}\n\nfloat featuredRoundedRect(vec2 n) {\n  float inset = in_Inset + in_CornerRadius + in_FeatherRadius;\n  float d = dist_to_rect(n - vec2(0.0, in_OffsetY), inset, inset, in_size.x - inset, in_size.y - inset);\n\n  float noiseVal = 0.0;\n  noiseVal = turbulenceNoise(n);\n\n  float noiseVal1D = in_single_noise != 0\n      ? noiseVal\n      : turbulenceNoise(vec2(n.x, in_size.y * 0.5));\n  d += (noiseVal1D - 0.5) * in_warpAmplitude; // Warp distance symmetrically\n\n  return feather((d - in_CornerRadius - in_FeatherRadius) / in_FeatherRadius, noiseVal);\n}\n\nvec4 main(vec2 p) {\n  float alpha = featuredRoundedRect(p);\n  if (alpha <= 0.0 && in_color_end.a <= 0.0) {\n    return vec4(0.0);\n  }\n  vec4 currentColor = mix(in_color_end, in_color_start, alpha);\n\n  float t = in_size.x > 0.0 ? clamp(p.x / in_size.x, 0.0, 1.0) : 0.0;\n  vec3 gradientRgb = in_gradient_lut.eval(vec2(t * 255.0 + 0.5, 0.5)).rgb;\n  vec4 gradientColor = vec4(gradientRgb, alpha);\n\n  vec4 color = mix(currentColor, gradientColor, clamp(in_gradient_alpha, 0.0, 1.0));\n  return vec4(color.rgb * color.a, color.a);\n}\n"

    .line 2
    .line 3
    invoke-direct {p0, v0}, Landroid/graphics/RuntimeShader;-><init>(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const/4 v0, 0x0

    .line 7
    iput v0, p0, Lfmb;->m:F

    .line 8
    .line 9
    iput v0, p0, Lfmb;->s:F

    .line 10
    .line 11
    invoke-virtual {p1}, Lfmd;->k()F

    .line 12
    .line 13
    .line 14
    move-result v0

    .line 15
    iput v0, p0, Lfmb;->a:F

    .line 16
    .line 17
    invoke-virtual {p1}, Lfmd;->l()F

    .line 18
    .line 19
    .line 20
    move-result p1

    .line 21
    iput p1, p0, Lfmb;->b:F

    .line 22
    .line 23
    return-void
.end method


# virtual methods
.method public final declared-synchronized a()Landroid/graphics/BitmapShader;
    .locals 12

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Lfmb;->p:Landroid/graphics/BitmapShader;

    .line 3
    .line 4
    if-nez v0, :cond_4

    .line 5
    .line 6
    const/16 v0, 0x100

    .line 7
    .line 8
    new-array v1, v0, [I

    .line 9
    .line 10
    const/4 v2, 0x0

    .line 11
    move v3, v2

    .line 12
    :goto_0
    const/4 v4, 0x1

    .line 13
    if-ge v3, v0, :cond_3

    .line 14
    .line 15
    int-to-float v5, v3

    .line 16
    sget-object v6, Lfmb;->n:[F

    .line 17
    .line 18
    const/high16 v7, 0x437f0000    # 255.0f

    .line 19
    .line 20
    div-float/2addr v5, v7

    .line 21
    aget v7, v6, v2

    .line 22
    .line 23
    cmpg-float v7, v5, v7

    .line 24
    .line 25
    if-gtz v7, :cond_0

    .line 26
    .line 27
    sget-object v4, Lfmb;->o:[I

    .line 28
    .line 29
    aget v4, v4, v2

    .line 30
    .line 31
    goto :goto_2

    .line 32
    :cond_0
    :goto_1
    array-length v7, v6

    .line 33
    const/16 v7, 0xe

    .line 34
    .line 35
    if-ge v4, v7, :cond_2

    .line 36
    .line 37
    aget v7, v6, v4

    .line 38
    .line 39
    cmpg-float v8, v5, v7

    .line 40
    .line 41
    if-gtz v8, :cond_1

    .line 42
    .line 43
    add-int/lit8 v8, v4, -0x1

    .line 44
    .line 45
    aget v6, v6, v8

    .line 46
    .line 47
    sub-float/2addr v5, v6

    .line 48
    sub-float/2addr v7, v6

    .line 49
    sget-object v6, Lfmb;->o:[I

    .line 50
    .line 51
    aget v8, v6, v8

    .line 52
    .line 53
    aget v4, v6, v4

    .line 54
    .line 55
    shr-int/lit8 v6, v8, 0x10

    .line 56
    .line 57
    shr-int/lit8 v9, v8, 0x8

    .line 58
    .line 59
    and-int/lit16 v8, v8, 0xff

    .line 60
    .line 61
    shr-int/lit8 v10, v4, 0x10

    .line 62
    .line 63
    shr-int/lit8 v11, v4, 0x8

    .line 64
    .line 65
    and-int/lit16 v4, v4, 0xff

    .line 66
    .line 67
    and-int/lit16 v10, v10, 0xff

    .line 68
    .line 69
    and-int/lit16 v6, v6, 0xff

    .line 70
    .line 71
    sub-int/2addr v10, v6

    .line 72
    int-to-float v10, v10

    .line 73
    div-float/2addr v5, v7

    .line 74
    int-to-float v6, v6

    .line 75
    mul-float/2addr v10, v5

    .line 76
    add-float/2addr v6, v10

    .line 77
    invoke-static {v6}, Ljava/lang/Math;->round(F)I

    .line 78
    .line 79
    .line 80
    move-result v6

    .line 81
    shl-int/lit8 v6, v6, 0x10

    .line 82
    .line 83
    and-int/lit16 v11, v11, 0xff

    .line 84
    .line 85
    and-int/lit16 v9, v9, 0xff

    .line 86
    .line 87
    sub-int/2addr v11, v9

    .line 88
    int-to-float v7, v11

    .line 89
    int-to-float v9, v9

    .line 90
    mul-float/2addr v7, v5

    .line 91
    add-float/2addr v9, v7

    .line 92
    invoke-static {v9}, Ljava/lang/Math;->round(F)I

    .line 93
    .line 94
    .line 95
    move-result v7

    .line 96
    shl-int/lit8 v7, v7, 0x8

    .line 97
    .line 98
    const/high16 v9, -0x1000000

    .line 99
    .line 100
    or-int/2addr v6, v9

    .line 101
    or-int/2addr v6, v7

    .line 102
    sub-int/2addr v4, v8

    .line 103
    int-to-float v4, v4

    .line 104
    int-to-float v7, v8

    .line 105
    mul-float/2addr v4, v5

    .line 106
    add-float/2addr v7, v4

    .line 107
    invoke-static {v7}, Ljava/lang/Math;->round(F)I

    .line 108
    .line 109
    .line 110
    move-result v4

    .line 111
    or-int/2addr v4, v6

    .line 112
    goto :goto_2

    .line 113
    :cond_1
    add-int/lit8 v4, v4, 0x1

    .line 114
    .line 115
    goto :goto_1

    .line 116
    :cond_2
    sget-object v4, Lfmb;->o:[I

    .line 117
    .line 118
    array-length v5, v4

    .line 119
    const/16 v5, 0xd

    .line 120
    .line 121
    aget v4, v4, v5

    .line 122
    .line 123
    :goto_2
    aput v4, v1, v3

    .line 124
    .line 125
    add-int/lit8 v3, v3, 0x1

    .line 126
    .line 127
    goto :goto_0

    .line 128
    :cond_3
    sget-object v2, Landroid/graphics/Bitmap$Config;->ARGB_8888:Landroid/graphics/Bitmap$Config;

    .line 129
    .line 130
    invoke-static {v1, v0, v4, v2}, Landroid/graphics/Bitmap;->createBitmap([IIILandroid/graphics/Bitmap$Config;)Landroid/graphics/Bitmap;

    .line 131
    .line 132
    .line 133
    move-result-object v0

    .line 134
    new-instance v1, Landroid/graphics/BitmapShader;

    .line 135
    .line 136
    sget-object v2, Landroid/graphics/Shader$TileMode;->CLAMP:Landroid/graphics/Shader$TileMode;

    .line 137
    .line 138
    sget-object v3, Landroid/graphics/Shader$TileMode;->CLAMP:Landroid/graphics/Shader$TileMode;

    .line 139
    .line 140
    invoke-direct {v1, v0, v2, v3}, Landroid/graphics/BitmapShader;-><init>(Landroid/graphics/Bitmap;Landroid/graphics/Shader$TileMode;Landroid/graphics/Shader$TileMode;)V

    .line 141
    .line 142
    .line 143
    const/4 v0, 0x2

    .line 144
    invoke-static {v1, v0}, Lan$$ExternalSyntheticApiModelOutline0;->m(Landroid/graphics/BitmapShader;I)V

    .line 145
    .line 146
    .line 147
    iput-object v1, p0, Lfmb;->p:Landroid/graphics/BitmapShader;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 148
    .line 149
    move-object v0, v1

    .line 150
    :cond_4
    monitor-exit p0

    .line 151
    return-object v0

    .line 152
    :goto_3
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 153
    throw v0

    .line 154
    :catchall_0
    move-exception v0

    .line 155
    goto :goto_3
.end method

.method public final b()V
    .locals 1

    .line 1
    const v0, -0x42333333    # -0.1f

    .line 2
    .line 3
    .line 4
    iput v0, p0, Lfmb;->e:F

    .line 5
    .line 6
    const/4 v0, 0x1

    .line 7
    iput-boolean v0, p0, Lfmb;->q:Z

    .line 8
    .line 9
    return-void
.end method

.method public final c(FJ)V
    .locals 3

    .line 1
    iget v0, p0, Lfmb;->m:F

    .line 2
    .line 3
    cmpl-float v0, v0, p1

    .line 4
    .line 5
    if-eqz v0, :cond_3

    .line 6
    .line 7
    const-wide/16 v0, 0x0

    .line 8
    .line 9
    cmp-long v0, p2, v0

    .line 10
    .line 11
    if-gtz v0, :cond_1

    .line 12
    .line 13
    iget-object p2, p0, Lfmb;->r:Landroid/animation/ValueAnimator;

    .line 14
    .line 15
    if-eqz p2, :cond_0

    .line 16
    .line 17
    invoke-virtual {p2}, Landroid/animation/ValueAnimator;->cancel()V

    .line 18
    .line 19
    .line 20
    :cond_0
    iput p1, p0, Lfmb;->s:F

    .line 21
    .line 22
    iput p1, p0, Lfmb;->m:F

    .line 23
    .line 24
    const-string p2, "in_gradient_alpha"

    .line 25
    .line 26
    invoke-static {p0, p2, p1}, Lan$$ExternalSyntheticApiModelOutline0;->m(Lfmb;Ljava/lang/String;F)V

    .line 27
    .line 28
    .line 29
    goto :goto_0

    .line 30
    :cond_1
    iget v0, p0, Lfmb;->s:F

    .line 31
    .line 32
    cmpl-float v0, p1, v0

    .line 33
    .line 34
    if-eqz v0, :cond_3

    .line 35
    .line 36
    iget-object v0, p0, Lfmb;->r:Landroid/animation/ValueAnimator;

    .line 37
    .line 38
    if-eqz v0, :cond_2

    .line 39
    .line 40
    invoke-virtual {v0}, Landroid/animation/ValueAnimator;->cancel()V

    .line 41
    .line 42
    .line 43
    :cond_2
    iput p1, p0, Lfmb;->s:F

    .line 44
    .line 45
    iget v0, p0, Lfmb;->m:F

    .line 46
    .line 47
    const/4 v1, 0x2

    .line 48
    new-array v1, v1, [F

    .line 49
    .line 50
    const/4 v2, 0x0

    .line 51
    aput v0, v1, v2

    .line 52
    .line 53
    const/4 v0, 0x1

    .line 54
    aput p1, v1, v0

    .line 55
    .line 56
    invoke-static {v1}, Landroid/animation/ValueAnimator;->ofFloat([F)Landroid/animation/ValueAnimator;

    .line 57
    .line 58
    .line 59
    move-result-object p1

    .line 60
    iput-object p1, p0, Lfmb;->r:Landroid/animation/ValueAnimator;

    .line 61
    .line 62
    invoke-virtual {p1, p2, p3}, Landroid/animation/ValueAnimator;->setDuration(J)Landroid/animation/ValueAnimator;

    .line 63
    .line 64
    .line 65
    iget-object p1, p0, Lfmb;->r:Landroid/animation/ValueAnimator;

    .line 66
    .line 67
    new-instance p2, Lmd;

    .line 68
    .line 69
    const/16 p3, 0xd

    .line 70
    .line 71
    const/4 v0, 0x0

    .line 72
    invoke-direct {p2, p0, p3, v0}, Lmd;-><init>(Ljava/lang/Object;I[B)V

    .line 73
    .line 74
    .line 75
    invoke-virtual {p1, p2}, Landroid/animation/ValueAnimator;->addUpdateListener(Landroid/animation/ValueAnimator$AnimatorUpdateListener;)V

    .line 76
    .line 77
    .line 78
    iget-object p0, p0, Lfmb;->r:Landroid/animation/ValueAnimator;

    .line 79
    .line 80
    invoke-virtual {p0}, Landroid/animation/ValueAnimator;->start()V

    .line 81
    .line 82
    .line 83
    :cond_3
    :goto_0
    return-void
.end method

.method public final d(F)V
    .locals 1

    .line 1
    iget-boolean v0, p0, Lfmb;->q:Z

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    iput p1, p0, Lfmb;->e:F

    .line 6
    .line 7
    :cond_0
    return-void
.end method

.method public final e(F)V
    .locals 2

    .line 1
    const/high16 v0, 0x41a00000    # 20.0f

    .line 2
    .line 3
    mul-float/2addr v0, p1

    .line 4
    const/high16 v1, 0x42140000    # 37.0f

    .line 5
    .line 6
    add-float/2addr v0, v1

    .line 7
    neg-float v0, v0

    .line 8
    iget v1, p0, Lfmb;->d:F

    .line 9
    .line 10
    mul-float/2addr v0, v1

    .line 11
    const-string v1, "in_OffsetY"

    .line 12
    .line 13
    invoke-static {p0, v1, v0}, Lan$$ExternalSyntheticApiModelOutline0;->m(Lfmb;Ljava/lang/String;F)V

    .line 14
    .line 15
    .line 16
    const/high16 v0, 0x41c80000    # 25.0f

    .line 17
    .line 18
    mul-float/2addr v0, p1

    .line 19
    const/high16 v1, 0x41500000    # 13.0f

    .line 20
    .line 21
    add-float/2addr v0, v1

    .line 22
    iget v1, p0, Lfmb;->d:F

    .line 23
    .line 24
    mul-float/2addr v0, v1

    .line 25
    const-string v1, "in_warpAmplitude"

    .line 26
    .line 27
    invoke-static {p0, v1, v0}, Lan$$ExternalSyntheticApiModelOutline0;->m(Lfmb;Ljava/lang/String;F)V

    .line 28
    .line 29
    .line 30
    iput p1, p0, Lfmb;->f:F

    .line 31
    .line 32
    invoke-static {}, Landroid/view/animation/AnimationUtils;->currentAnimationTimeMillis()J

    .line 33
    .line 34
    .line 35
    move-result-wide v0

    .line 36
    iput-wide v0, p0, Lfmb;->g:J

    .line 37
    .line 38
    const v0, -0x41a8f5c2    # -0.21000001f

    .line 39
    .line 40
    .line 41
    iput v0, p0, Lfmb;->h:F

    .line 42
    .line 43
    const/high16 v0, 0x41100000    # 9.0f

    .line 44
    .line 45
    mul-float/2addr p1, v0

    .line 46
    const/high16 v0, 0x3f800000    # 1.0f

    .line 47
    .line 48
    add-float/2addr p1, v0

    .line 49
    const v0, 0x3f733333    # 0.95f

    .line 50
    .line 51
    .line 52
    mul-float/2addr p1, v0

    .line 53
    iput p1, p0, Lfmb;->i:F

    .line 54
    .line 55
    return-void
.end method
