.class public final Lnas;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field private static final f:Landroid/graphics/drawable/ColorDrawable;


# instance fields
.field public final a:Loxc;

.field public b:Landroid/animation/Animator;

.field public c:Lbwe;

.field public d:Lbwe;

.field public e:I

.field private final g:Landroid/graphics/drawable/LayerDrawable;

.field private h:Landroid/view/View;

.field private i:I


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Landroid/graphics/drawable/ColorDrawable;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-direct {v0, v1}, Landroid/graphics/drawable/ColorDrawable;-><init>(I)V

    .line 5
    .line 6
    .line 7
    sput-object v0, Lnas;->f:Landroid/graphics/drawable/ColorDrawable;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;)V
    .locals 5

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    iput v0, p0, Lnas;->i:I

    .line 6
    .line 7
    iput v0, p0, Lnas;->e:I

    .line 8
    .line 9
    invoke-virtual {p1}, Landroid/content/Context;->getTheme()Landroid/content/res/Resources$Theme;

    .line 10
    .line 11
    .line 12
    move-result-object v1

    .line 13
    const v2, 0x7f0404f0

    .line 14
    .line 15
    .line 16
    invoke-static {v2, v1}, Lslw;->m(ILandroid/content/res/Resources$Theme;)I

    .line 17
    .line 18
    .line 19
    move-result v2

    .line 20
    const v3, 0x7f0404cc

    .line 21
    .line 22
    .line 23
    invoke-static {v3, v1}, Lslw;->m(ILandroid/content/res/Resources$Theme;)I

    .line 24
    .line 25
    .line 26
    move-result v3

    .line 27
    const v4, 0x7f0404c8

    .line 28
    .line 29
    .line 30
    invoke-static {v4, v1}, Lslw;->m(ILandroid/content/res/Resources$Theme;)I

    .line 31
    .line 32
    .line 33
    move-result v1

    .line 34
    filled-new-array {v2, v3, v1}, [I

    .line 35
    .line 36
    .line 37
    move-result-object v1

    .line 38
    new-instance v2, Loxc;

    .line 39
    .line 40
    const/4 v3, 0x3

    .line 41
    new-array v3, v3, [F

    .line 42
    .line 43
    fill-array-data v3, :array_0

    .line 44
    .line 45
    .line 46
    invoke-virtual {p1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 47
    .line 48
    .line 49
    move-result-object p1

    .line 50
    const v4, 0x7f070056

    .line 51
    .line 52
    .line 53
    invoke-virtual {p1, v4}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 54
    .line 55
    .line 56
    move-result p1

    .line 57
    invoke-direct {v2, v1, v3, p1}, Loxc;-><init>([I[FI)V

    .line 58
    .line 59
    .line 60
    iput-object v2, p0, Lnas;->a:Loxc;

    .line 61
    .line 62
    invoke-virtual {v2, v0}, Loxc;->setAlpha(I)V

    .line 63
    .line 64
    .line 65
    new-instance p1, Landroid/graphics/drawable/LayerDrawable;

    .line 66
    .line 67
    const/4 v1, 0x2

    .line 68
    new-array v1, v1, [Landroid/graphics/drawable/Drawable;

    .line 69
    .line 70
    sget-object v3, Lnas;->f:Landroid/graphics/drawable/ColorDrawable;

    .line 71
    .line 72
    aput-object v3, v1, v0

    .line 73
    .line 74
    const/4 v0, 0x1

    .line 75
    aput-object v2, v1, v0

    .line 76
    .line 77
    invoke-direct {p1, v1}, Landroid/graphics/drawable/LayerDrawable;-><init>([Landroid/graphics/drawable/Drawable;)V

    .line 78
    .line 79
    .line 80
    iput-object p1, p0, Lnas;->g:Landroid/graphics/drawable/LayerDrawable;

    .line 81
    .line 82
    return-void

    .line 83
    :array_0
    .array-data 4
        0x3e4ccccd    # 0.2f
        0x3f000000    # 0.5f
        0x3f4ccccd    # 0.8f
    .end array-data
.end method

.method private final e(Landroid/view/View;)V
    .locals 5

    .line 1
    iget-object v0, p0, Lnas;->g:Landroid/graphics/drawable/LayerDrawable;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-virtual {v0, v1}, Landroid/graphics/drawable/LayerDrawable;->getDrawable(I)Landroid/graphics/drawable/Drawable;

    .line 5
    .line 6
    .line 7
    move-result-object v2

    .line 8
    sget-object v3, Lnas;->f:Landroid/graphics/drawable/ColorDrawable;

    .line 9
    .line 10
    if-ne v2, v3, :cond_0

    .line 11
    .line 12
    const/4 v2, 0x0

    .line 13
    goto :goto_0

    .line 14
    :cond_0
    if-eqz v2, :cond_1

    .line 15
    .line 16
    iget v4, p0, Lnas;->i:I

    .line 17
    .line 18
    invoke-static {v2, v4}, Lnas;->f(Landroid/graphics/drawable/Drawable;I)V

    .line 19
    .line 20
    .line 21
    const/4 v4, -0x1

    .line 22
    iput v4, p0, Lnas;->i:I

    .line 23
    .line 24
    :cond_1
    :goto_0
    invoke-virtual {v0, v1, v3}, Landroid/graphics/drawable/LayerDrawable;->setDrawable(ILandroid/graphics/drawable/Drawable;)V

    .line 25
    .line 26
    .line 27
    invoke-static {p1, v2}, Lnas;->g(Landroid/view/View;Landroid/graphics/drawable/Drawable;)V

    .line 28
    .line 29
    .line 30
    return-void
.end method

.method private static f(Landroid/graphics/drawable/Drawable;I)V
    .locals 2

    .line 1
    instance-of v0, p0, Landroid/graphics/drawable/RippleDrawable;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    check-cast p0, Landroid/graphics/drawable/RippleDrawable;

    .line 6
    .line 7
    const/high16 v0, 0x1020000

    .line 8
    .line 9
    invoke-virtual {p0, v0}, Landroid/graphics/drawable/RippleDrawable;->findIndexByLayerId(I)I

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    const/4 v1, -0x1

    .line 14
    if-eq v0, v1, :cond_1

    .line 15
    .line 16
    invoke-virtual {p0, v0}, Landroid/graphics/drawable/RippleDrawable;->getDrawable(I)Landroid/graphics/drawable/Drawable;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    invoke-virtual {p0, p1}, Landroid/graphics/drawable/Drawable;->setAlpha(I)V

    .line 21
    .line 22
    .line 23
    goto :goto_0

    .line 24
    :cond_0
    invoke-virtual {p0, p1}, Landroid/graphics/drawable/Drawable;->setAlpha(I)V

    .line 25
    .line 26
    .line 27
    :cond_1
    :goto_0
    return-void
.end method

.method private static g(Landroid/view/View;Landroid/graphics/drawable/Drawable;)V
    .locals 1

    .line 1
    const v0, 0x7f0b0084

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 5
    .line 6
    .line 7
    move-result-object p0

    .line 8
    if-eqz p0, :cond_0

    .line 9
    .line 10
    invoke-virtual {p0, p1}, Landroid/view/View;->setBackground(Landroid/graphics/drawable/Drawable;)V

    .line 11
    .line 12
    .line 13
    :cond_0
    return-void
.end method


# virtual methods
.method public final a(IILjava/lang/Runnable;)Lbwe;
    .locals 3

    .line 1
    new-instance v0, Lbwe;

    .line 2
    .line 3
    new-instance v1, Lbwc;

    .line 4
    .line 5
    invoke-direct {v1}, Lbwc;-><init>()V

    .line 6
    .line 7
    .line 8
    int-to-float v2, p2

    .line 9
    invoke-direct {v0, v1, v2}, Lbwe;-><init>(Lbwc;F)V

    .line 10
    .line 11
    .line 12
    int-to-float p1, p1

    .line 13
    invoke-virtual {v0, p1}, Lbvz;->o(F)V

    .line 14
    .line 15
    .line 16
    iget-object p1, v0, Lbwe;->t:Lbwf;

    .line 17
    .line 18
    const/high16 v1, 0x3f800000    # 1.0f

    .line 19
    .line 20
    invoke-virtual {p1, v1}, Lbwf;->c(F)V

    .line 21
    .line 22
    .line 23
    const/high16 v1, 0x44c80000    # 1600.0f

    .line 24
    .line 25
    invoke-virtual {p1, v1}, Lbwf;->e(F)V

    .line 26
    .line 27
    .line 28
    new-instance p1, Lnal;

    .line 29
    .line 30
    const/4 v1, 0x3

    .line 31
    invoke-direct {p1, p0, v1}, Lnal;-><init>(Ljava/lang/Object;I)V

    .line 32
    .line 33
    .line 34
    invoke-virtual {v0, p1}, Lbvz;->m(Lbvx;)V

    .line 35
    .line 36
    .line 37
    new-instance p1, Lnap;

    .line 38
    .line 39
    invoke-direct {p1, p0, p2, p3}, Lnap;-><init>(Lnas;ILjava/lang/Runnable;)V

    .line 40
    .line 41
    .line 42
    invoke-virtual {v0, p1}, Lbvz;->l(Lbvw;)V

    .line 43
    .line 44
    .line 45
    return-object v0
.end method

.method final b(Landroid/view/View;)V
    .locals 4

    .line 1
    iget-object v0, p0, Lnas;->h:Landroid/view/View;

    .line 2
    .line 3
    if-eq v0, p1, :cond_6

    .line 4
    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-direct {p0, v0}, Lnas;->e(Landroid/view/View;)V

    .line 8
    .line 9
    .line 10
    :cond_0
    iput-object p1, p0, Lnas;->h:Landroid/view/View;

    .line 11
    .line 12
    const v0, 0x7f0b0084

    .line 13
    .line 14
    .line 15
    invoke-virtual {p1, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    if-eqz v0, :cond_1

    .line 20
    .line 21
    invoke-virtual {v0}, Landroid/view/View;->getBackground()Landroid/graphics/drawable/Drawable;

    .line 22
    .line 23
    .line 24
    move-result-object v0

    .line 25
    goto :goto_0

    .line 26
    :cond_1
    const/4 v0, 0x0

    .line 27
    :goto_0
    const/4 v1, -0x1

    .line 28
    if-eqz v0, :cond_4

    .line 29
    .line 30
    instance-of v2, v0, Landroid/graphics/drawable/RippleDrawable;

    .line 31
    .line 32
    if-eqz v2, :cond_2

    .line 33
    .line 34
    move-object v2, v0

    .line 35
    check-cast v2, Landroid/graphics/drawable/RippleDrawable;

    .line 36
    .line 37
    const/high16 v3, 0x1020000

    .line 38
    .line 39
    invoke-virtual {v2, v3}, Landroid/graphics/drawable/RippleDrawable;->findIndexByLayerId(I)I

    .line 40
    .line 41
    .line 42
    move-result v3

    .line 43
    if-eq v3, v1, :cond_3

    .line 44
    .line 45
    invoke-virtual {v2, v3}, Landroid/graphics/drawable/RippleDrawable;->getDrawable(I)Landroid/graphics/drawable/Drawable;

    .line 46
    .line 47
    .line 48
    move-result-object v1

    .line 49
    invoke-virtual {v1}, Landroid/graphics/drawable/Drawable;->getAlpha()I

    .line 50
    .line 51
    .line 52
    move-result v1

    .line 53
    goto :goto_1

    .line 54
    :cond_2
    invoke-virtual {v0}, Landroid/graphics/drawable/Drawable;->getAlpha()I

    .line 55
    .line 56
    .line 57
    move-result v1

    .line 58
    :cond_3
    :goto_1
    iput v1, p0, Lnas;->i:I

    .line 59
    .line 60
    iget v2, p0, Lnas;->e:I

    .line 61
    .line 62
    int-to-float v2, v2

    .line 63
    const/high16 v3, 0x437f0000    # 255.0f

    .line 64
    .line 65
    div-float/2addr v2, v3

    .line 66
    int-to-float v1, v1

    .line 67
    mul-float/2addr v2, v1

    .line 68
    float-to-int v1, v2

    .line 69
    invoke-static {v0, v1}, Lnas;->f(Landroid/graphics/drawable/Drawable;I)V

    .line 70
    .line 71
    .line 72
    goto :goto_2

    .line 73
    :cond_4
    iput v1, p0, Lnas;->i:I

    .line 74
    .line 75
    :goto_2
    iget-object p0, p0, Lnas;->g:Landroid/graphics/drawable/LayerDrawable;

    .line 76
    .line 77
    invoke-static {p1, p0}, Lnas;->g(Landroid/view/View;Landroid/graphics/drawable/Drawable;)V

    .line 78
    .line 79
    .line 80
    if-nez v0, :cond_5

    .line 81
    .line 82
    sget-object v0, Lnas;->f:Landroid/graphics/drawable/ColorDrawable;

    .line 83
    .line 84
    :cond_5
    const/4 p1, 0x0

    .line 85
    invoke-virtual {p0, p1, v0}, Landroid/graphics/drawable/LayerDrawable;->setDrawable(ILandroid/graphics/drawable/Drawable;)V

    .line 86
    .line 87
    .line 88
    :cond_6
    return-void
.end method

.method final c(Landroid/view/View;)V
    .locals 1

    .line 1
    iget-object v0, p0, Lnas;->h:Landroid/view/View;

    .line 2
    .line 3
    if-ne v0, p1, :cond_0

    .line 4
    .line 5
    invoke-direct {p0, p1}, Lnas;->e(Landroid/view/View;)V

    .line 6
    .line 7
    .line 8
    const/4 p1, 0x0

    .line 9
    iput-object p1, p0, Lnas;->h:Landroid/view/View;

    .line 10
    .line 11
    :cond_0
    return-void
.end method

.method public final d(I)V
    .locals 3

    .line 1
    const/16 v0, 0xff

    .line 2
    .line 3
    invoke-static {v0, p1}, Ljava/lang/Math;->min(II)I

    .line 4
    .line 5
    .line 6
    move-result p1

    .line 7
    const/4 v0, 0x0

    .line 8
    invoke-static {v0, p1}, Ljava/lang/Math;->max(II)I

    .line 9
    .line 10
    .line 11
    move-result p1

    .line 12
    iget v1, p0, Lnas;->e:I

    .line 13
    .line 14
    if-eq p1, v1, :cond_0

    .line 15
    .line 16
    iput p1, p0, Lnas;->e:I

    .line 17
    .line 18
    iget-object p1, p0, Lnas;->g:Landroid/graphics/drawable/LayerDrawable;

    .line 19
    .line 20
    invoke-virtual {p1, v0}, Landroid/graphics/drawable/LayerDrawable;->getDrawable(I)Landroid/graphics/drawable/Drawable;

    .line 21
    .line 22
    .line 23
    move-result-object v0

    .line 24
    if-eqz v0, :cond_0

    .line 25
    .line 26
    iget v1, p0, Lnas;->i:I

    .line 27
    .line 28
    if-ltz v1, :cond_0

    .line 29
    .line 30
    sget-object v2, Lnas;->f:Landroid/graphics/drawable/ColorDrawable;

    .line 31
    .line 32
    if-eq v0, v2, :cond_0

    .line 33
    .line 34
    iget p0, p0, Lnas;->e:I

    .line 35
    .line 36
    int-to-float p0, p0

    .line 37
    const/high16 v2, 0x437f0000    # 255.0f

    .line 38
    .line 39
    div-float/2addr p0, v2

    .line 40
    int-to-float v1, v1

    .line 41
    mul-float/2addr p0, v1

    .line 42
    float-to-int p0, p0

    .line 43
    invoke-static {v0, p0}, Lnas;->f(Landroid/graphics/drawable/Drawable;I)V

    .line 44
    .line 45
    .line 46
    invoke-virtual {p1}, Landroid/graphics/drawable/LayerDrawable;->invalidateSelf()V

    .line 47
    .line 48
    .line 49
    :cond_0
    return-void
.end method
