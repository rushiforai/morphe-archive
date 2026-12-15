.class public final Ltwe;
.super Landroid/graphics/drawable/Drawable;
.source "PG"

# interfaces
.implements Landroid/graphics/drawable/Animatable;
.implements Ltvs;


# annotations
.annotation runtime Ljava/lang/Deprecated;
.end annotation


# instance fields
.field public final a:Landroid/animation/AnimatorSet;

.field public b:Z

.field private final c:I

.field private final d:Z

.field private final e:I

.field private final f:I

.field private final g:I

.field private final h:I

.field private final i:Landroid/graphics/Paint;

.field private final j:Landroid/animation/ObjectAnimator;

.field private final k:Landroid/animation/ObjectAnimator;

.field private final l:F

.field private final m:F

.field private n:F

.field private o:F

.field private p:F

.field private q:F

.field private r:F

.field private s:F

.field private final t:Landroid/graphics/Rect;


# direct methods
.method public constructor <init>(IIIFZI)V
    .locals 16

    move-object/from16 v0, p0

    move/from16 v1, p6

    .line 1
    invoke-direct {v0}, Landroid/graphics/drawable/Drawable;-><init>()V

    move/from16 v2, p1

    iput v2, v0, Ltwe;->e:I

    move/from16 v2, p2

    iput v2, v0, Ltwe;->g:I

    const/high16 v2, 0x437f0000    # 255.0f

    mul-float v2, v2, p4

    .line 2
    invoke-static {v2}, Ljava/lang/Math;->round(F)I

    move-result v2

    iput v2, v0, Ltwe;->c:I

    move/from16 v2, p5

    iput-boolean v2, v0, Ltwe;->d:Z

    iput v1, v0, Ltwe;->h:I

    move/from16 v2, p3

    iput v2, v0, Ltwe;->f:I

    const/high16 v2, 0x3f800000    # 1.0f

    iput v2, v0, Ltwe;->n:F

    .line 3
    invoke-virtual {v0}, Ltwe;->isVisible()Z

    move-result v3

    iput-boolean v3, v0, Ltwe;->b:Z

    new-instance v3, Landroid/graphics/Paint;

    .line 4
    invoke-direct {v3}, Landroid/graphics/Paint;-><init>()V

    iput-object v3, v0, Ltwe;->i:Landroid/graphics/Paint;

    sget-object v4, Landroid/graphics/Paint$Style;->FILL:Landroid/graphics/Paint$Style;

    .line 5
    invoke-virtual {v3, v4}, Landroid/graphics/Paint;->setStyle(Landroid/graphics/Paint$Style;)V

    const/4 v4, 0x1

    .line 6
    invoke-virtual {v3, v4}, Landroid/graphics/Paint;->setAntiAlias(Z)V

    .line 7
    new-instance v3, Landroid/animation/AnimatorSet;

    invoke-direct {v3}, Landroid/animation/AnimatorSet;-><init>()V

    const/4 v5, 0x2

    new-array v6, v5, [F

    fill-array-data v6, :array_0

    .line 8
    const-string v7, "rect1ScaleX"

    invoke-static {v0, v7, v6}, Landroid/animation/ObjectAnimator;->ofFloat(Ljava/lang/Object;Ljava/lang/String;[F)Landroid/animation/ObjectAnimator;

    move-result-object v6

    new-instance v8, Landroid/view/animation/LinearInterpolator;

    .line 9
    invoke-direct {v8}, Landroid/view/animation/LinearInterpolator;-><init>()V

    invoke-virtual {v6, v8}, Landroid/animation/ObjectAnimator;->setInterpolator(Landroid/animation/TimeInterpolator;)V

    const-wide/16 v8, 0x2dd

    .line 10
    invoke-virtual {v6, v8, v9}, Landroid/animation/ObjectAnimator;->setDuration(J)Landroid/animation/ObjectAnimator;

    new-array v8, v5, [F

    fill-array-data v8, :array_1

    .line 11
    invoke-static {v0, v7, v8}, Landroid/animation/ObjectAnimator;->ofFloat(Ljava/lang/Object;Ljava/lang/String;[F)Landroid/animation/ObjectAnimator;

    move-result-object v8

    .line 12
    new-instance v9, Landroid/view/animation/PathInterpolator;

    const v10, 0x3dffa189

    const v11, 0x3f492d12

    const v12, 0x3eab61eb

    invoke-direct {v9, v12, v10, v11, v2}, Landroid/view/animation/PathInterpolator;-><init>(FFFF)V

    .line 13
    invoke-virtual {v8, v9}, Landroid/animation/ObjectAnimator;->setInterpolator(Landroid/animation/TimeInterpolator;)V

    const-wide/16 v9, 0x28a

    .line 14
    invoke-virtual {v8, v9, v10}, Landroid/animation/ObjectAnimator;->setDuration(J)Landroid/animation/ObjectAnimator;

    new-array v9, v5, [F

    fill-array-data v9, :array_2

    .line 15
    invoke-static {v0, v7, v9}, Landroid/animation/ObjectAnimator;->ofFloat(Ljava/lang/Object;Ljava/lang/String;[F)Landroid/animation/ObjectAnimator;

    move-result-object v7

    .line 16
    new-instance v9, Landroid/view/animation/PathInterpolator;

    const v10, 0x3eb33333    # 0.35f

    const v11, 0x3f866666    # 1.05f

    const v12, 0x3e67264a

    const/4 v13, 0x0

    invoke-direct {v9, v12, v13, v10, v11}, Landroid/view/animation/PathInterpolator;-><init>(FFFF)V

    .line 17
    invoke-virtual {v7, v9}, Landroid/animation/ObjectAnimator;->setInterpolator(Landroid/animation/TimeInterpolator;)V

    const-wide/16 v9, 0x269

    .line 18
    invoke-virtual {v7, v9, v10}, Landroid/animation/ObjectAnimator;->setDuration(J)Landroid/animation/ObjectAnimator;

    const/4 v9, 0x3

    new-array v10, v9, [Landroid/animation/Animator;

    const/4 v11, 0x0

    aput-object v6, v10, v11

    aput-object v8, v10, v4

    aput-object v7, v10, v5

    .line 19
    invoke-virtual {v3, v10}, Landroid/animation/AnimatorSet;->playSequentially([Landroid/animation/Animator;)V

    new-array v6, v5, [F

    fill-array-data v6, :array_3

    const-string v7, "rect1TranslationX"

    .line 20
    invoke-static {v0, v7, v6}, Landroid/animation/ObjectAnimator;->ofFloat(Ljava/lang/Object;Ljava/lang/String;[F)Landroid/animation/ObjectAnimator;

    move-result-object v6

    .line 21
    new-instance v7, Landroid/view/animation/PathInterpolator;

    const v8, 0x3eae147b    # 0.34f

    const v10, 0x3f47ae14    # 0.78f

    invoke-direct {v7, v8, v13, v10, v2}, Landroid/view/animation/PathInterpolator;-><init>(FFFF)V

    .line 22
    invoke-virtual {v6, v7}, Landroid/animation/ObjectAnimator;->setInterpolator(Landroid/animation/TimeInterpolator;)V

    const-wide/16 v7, 0x190

    .line 23
    invoke-virtual {v6, v7, v8}, Landroid/animation/ObjectAnimator;->setStartDelay(J)V

    const-wide/16 v7, 0x640

    .line 24
    invoke-virtual {v6, v7, v8}, Landroid/animation/ObjectAnimator;->setDuration(J)Landroid/animation/ObjectAnimator;

    .line 25
    invoke-virtual {v3, v6}, Landroid/animation/AnimatorSet;->play(Landroid/animation/Animator;)Landroid/animation/AnimatorSet$Builder;

    new-array v6, v5, [F

    fill-array-data v6, :array_4

    .line 26
    const-string v7, "rect2ScaleX"

    invoke-static {v0, v7, v6}, Landroid/animation/ObjectAnimator;->ofFloat(Ljava/lang/Object;Ljava/lang/String;[F)Landroid/animation/ObjectAnimator;

    move-result-object v6

    .line 27
    new-instance v8, Landroid/view/animation/PathInterpolator;

    const v10, 0x3d69ae23

    const/high16 v12, 0x3f000000    # 0.5f

    const v14, 0x3e51f2e8

    invoke-direct {v8, v14, v10, v12, v12}, Landroid/view/animation/PathInterpolator;-><init>(FFFF)V

    .line 28
    invoke-virtual {v6, v8}, Landroid/animation/ObjectAnimator;->setInterpolator(Landroid/animation/TimeInterpolator;)V

    const-wide/16 v14, 0x160

    .line 29
    invoke-virtual {v6, v14, v15}, Landroid/animation/ObjectAnimator;->setDuration(J)Landroid/animation/ObjectAnimator;

    new-array v8, v5, [F

    fill-array-data v8, :array_5

    .line 30
    invoke-static {v0, v7, v8}, Landroid/animation/ObjectAnimator;->ofFloat(Ljava/lang/Object;Ljava/lang/String;[F)Landroid/animation/ObjectAnimator;

    move-result-object v8

    .line 31
    new-instance v10, Landroid/view/animation/PathInterpolator;

    const v12, 0x3f25fbd3

    const v14, 0x3f808d68

    const v15, 0x3e19999a    # 0.15f

    move/from16 p1, v4

    const v4, 0x3e4ccccd    # 0.2f

    invoke-direct {v10, v15, v4, v12, v14}, Landroid/view/animation/PathInterpolator;-><init>(FFFF)V

    .line 32
    invoke-virtual {v8, v10}, Landroid/animation/ObjectAnimator;->setInterpolator(Landroid/animation/TimeInterpolator;)V

    const-wide/16 v14, 0x214

    .line 33
    invoke-virtual {v8, v14, v15}, Landroid/animation/ObjectAnimator;->setDuration(J)Landroid/animation/ObjectAnimator;

    new-array v4, v5, [F

    fill-array-data v4, :array_6

    .line 34
    invoke-static {v0, v7, v4}, Landroid/animation/ObjectAnimator;->ofFloat(Ljava/lang/Object;Ljava/lang/String;[F)Landroid/animation/ObjectAnimator;

    move-result-object v4

    .line 35
    new-instance v7, Landroid/view/animation/PathInterpolator;

    const v10, 0x3e58d81e

    const v12, 0x3fb0de7b

    const v14, 0x3e83f8f7

    const v15, -0x44b0afad

    invoke-direct {v7, v14, v15, v10, v12}, Landroid/view/animation/PathInterpolator;-><init>(FFFF)V

    .line 36
    invoke-virtual {v4, v7}, Landroid/animation/ObjectAnimator;->setInterpolator(Landroid/animation/TimeInterpolator;)V

    const-wide/16 v14, 0x45c

    .line 37
    invoke-virtual {v4, v14, v15}, Landroid/animation/ObjectAnimator;->setDuration(J)Landroid/animation/ObjectAnimator;

    new-array v7, v9, [Landroid/animation/Animator;

    aput-object v6, v7, v11

    aput-object v8, v7, p1

    aput-object v4, v7, v5

    .line 38
    invoke-virtual {v3, v7}, Landroid/animation/AnimatorSet;->playSequentially([Landroid/animation/Animator;)V

    new-array v4, v5, [F

    fill-array-data v4, :array_7

    .line 39
    const-string v6, "rect2TranslationX"

    invoke-static {v0, v6, v4}, Landroid/animation/ObjectAnimator;->ofFloat(Ljava/lang/Object;Ljava/lang/String;[F)Landroid/animation/ObjectAnimator;

    move-result-object v4

    .line 40
    new-instance v7, Landroid/view/animation/PathInterpolator;

    const/high16 v8, 0x3f400000    # 0.75f

    const v9, 0x3f2e147b    # 0.68f

    const v10, 0x3e851eb8    # 0.26f

    invoke-direct {v7, v10, v13, v8, v9}, Landroid/view/animation/PathInterpolator;-><init>(FFFF)V

    .line 41
    invoke-virtual {v4, v7}, Landroid/animation/ObjectAnimator;->setInterpolator(Landroid/animation/TimeInterpolator;)V

    const-wide/16 v7, 0x3c4

    .line 42
    invoke-virtual {v4, v7, v8}, Landroid/animation/ObjectAnimator;->setDuration(J)Landroid/animation/ObjectAnimator;

    new-array v7, v5, [F

    fill-array-data v7, :array_8

    .line 43
    invoke-static {v0, v6, v7}, Landroid/animation/ObjectAnimator;->ofFloat(Ljava/lang/Object;Ljava/lang/String;[F)Landroid/animation/ObjectAnimator;

    move-result-object v6

    .line 44
    new-instance v7, Landroid/view/animation/PathInterpolator;

    const v8, 0x3f19999a    # 0.6f

    const v9, 0x3f66eb2a

    const v10, 0x3ecccccd    # 0.4f

    const v12, 0x3f20855c

    invoke-direct {v7, v10, v12, v8, v9}, Landroid/view/animation/PathInterpolator;-><init>(FFFF)V

    .line 45
    invoke-virtual {v6, v7}, Landroid/animation/ObjectAnimator;->setInterpolator(Landroid/animation/TimeInterpolator;)V

    const-wide/16 v7, 0x40c

    .line 46
    invoke-virtual {v6, v7, v8}, Landroid/animation/ObjectAnimator;->setDuration(J)Landroid/animation/ObjectAnimator;

    new-array v7, v5, [Landroid/animation/Animator;

    aput-object v4, v7, v11

    aput-object v6, v7, p1

    .line 47
    invoke-virtual {v3, v7}, Landroid/animation/AnimatorSet;->playSequentially([Landroid/animation/Animator;)V

    new-instance v4, Ltwc;

    .line 48
    invoke-direct {v4, v0}, Ltwc;-><init>(Ltwe;)V

    invoke-virtual {v3, v4}, Landroid/animation/AnimatorSet;->addListener(Landroid/animation/Animator$AnimatorListener;)V

    .line 49
    invoke-static {}, Ltwg;->a()V

    const/4 v4, 0x0

    .line 50
    invoke-static {v3, v4}, Ltvi;->b(Landroid/animation/Animator;Ljava/lang/Runnable;)V

    iput-object v3, v0, Ltwe;->a:Landroid/animation/AnimatorSet;

    iput v2, v0, Ltwe;->l:F

    if-eq v1, v5, :cond_0

    move v2, v13

    :cond_0
    iput v2, v0, Ltwe;->m:F

    .line 51
    invoke-static {v0}, Ltri;->e(Ljava/lang/Object;)Landroid/animation/ObjectAnimator;

    move-result-object v1

    iput-object v1, v0, Ltwe;->j:Landroid/animation/ObjectAnimator;

    .line 52
    invoke-static {v0}, Ltri;->f(Ljava/lang/Object;)Landroid/animation/ObjectAnimator;

    move-result-object v1

    new-instance v2, Ltwd;

    .line 53
    invoke-direct {v2, v0}, Ltwd;-><init>(Ltwe;)V

    invoke-virtual {v1, v2}, Landroid/animation/ObjectAnimator;->addListener(Landroid/animation/Animator$AnimatorListener;)V

    iput-object v1, v0, Ltwe;->k:Landroid/animation/ObjectAnimator;

    new-instance v1, Landroid/graphics/Rect;

    .line 54
    invoke-direct {v1}, Landroid/graphics/Rect;-><init>()V

    iput-object v1, v0, Ltwe;->t:Landroid/graphics/Rect;

    .line 55
    invoke-virtual {v0}, Ltwe;->b()V

    return-void

    :array_0
    .array-data 4
        0x3dcccccd    # 0.1f
        0x3dcccccd    # 0.1f
    .end array-data

    :array_1
    .array-data 4
        0x3dcccccd    # 0.1f
        0x3f53ac64
    .end array-data

    :array_2
    .array-data 4
        0x3f53ac64
        0x3dcccccd    # 0.1f
    .end array-data

    :array_3
    .array-data 4
        -0x3bfd599a    # -522.6f
        0x4347999a    # 199.6f
    .end array-data

    :array_4
    .array-data 4
        0x3dcccccd    # 0.1f
        0x3f0ccccd    # 0.55f
    .end array-data

    :array_5
    .array-data 4
        0x3f0ccccd    # 0.55f
        0x3f68f280
    .end array-data

    :array_6
    .array-data 4
        0x3f68f280
        0x3dcccccd    # 0.1f
    .end array-data

    :array_7
    .array-data 4
        -0x3cb00000    # -208.0f
        0x43040000    # 132.0f
    .end array-data

    :array_8
    .array-data 4
        0x43040000    # 132.0f
        0x43d34ccd    # 422.6f
    .end array-data
.end method

.method static synthetic c(Ltwe;Z)V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    invoke-super {p0, p1, v0}, Landroid/graphics/drawable/Drawable;->setVisible(ZZ)Z

    .line 3
    .line 4
    .line 5
    return-void
.end method


# virtual methods
.method public final a()V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-boolean v0, p0, Ltwe;->b:Z

    .line 3
    .line 4
    invoke-super {p0, v0, v0}, Landroid/graphics/drawable/Drawable;->setVisible(ZZ)Z

    .line 5
    .line 6
    .line 7
    move-result v0

    .line 8
    if-eqz v0, :cond_0

    .line 9
    .line 10
    iget-object v0, p0, Ltwe;->j:Landroid/animation/ObjectAnimator;

    .line 11
    .line 12
    invoke-virtual {v0}, Landroid/animation/ObjectAnimator;->cancel()V

    .line 13
    .line 14
    .line 15
    iget-object v0, p0, Ltwe;->k:Landroid/animation/ObjectAnimator;

    .line 16
    .line 17
    invoke-virtual {v0}, Landroid/animation/ObjectAnimator;->cancel()V

    .line 18
    .line 19
    .line 20
    iget-object p0, p0, Ltwe;->a:Landroid/animation/AnimatorSet;

    .line 21
    .line 22
    invoke-virtual {p0}, Landroid/animation/AnimatorSet;->cancel()V

    .line 23
    .line 24
    .line 25
    :cond_0
    return-void
.end method

.method public final b()V
    .locals 2

    .line 1
    iget-object v0, p0, Ltwe;->j:Landroid/animation/ObjectAnimator;

    .line 2
    .line 3
    invoke-virtual {v0}, Landroid/animation/ObjectAnimator;->cancel()V

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Ltwe;->k:Landroid/animation/ObjectAnimator;

    .line 7
    .line 8
    invoke-virtual {v0}, Landroid/animation/ObjectAnimator;->cancel()V

    .line 9
    .line 10
    .line 11
    iget-object v0, p0, Ltwe;->a:Landroid/animation/AnimatorSet;

    .line 12
    .line 13
    invoke-virtual {v0}, Landroid/animation/AnimatorSet;->cancel()V

    .line 14
    .line 15
    .line 16
    const v0, 0x3dcccccd    # 0.1f

    .line 17
    .line 18
    .line 19
    iput v0, p0, Ltwe;->o:F

    .line 20
    .line 21
    const v1, -0x3bfd599a    # -522.6f

    .line 22
    .line 23
    .line 24
    iput v1, p0, Ltwe;->p:F

    .line 25
    .line 26
    iput v0, p0, Ltwe;->q:F

    .line 27
    .line 28
    const v0, -0x3cba6666    # -197.6f

    .line 29
    .line 30
    .line 31
    iput v0, p0, Ltwe;->r:F

    .line 32
    .line 33
    iget v0, p0, Ltwe;->m:F

    .line 34
    .line 35
    iput v0, p0, Ltwe;->s:F

    .line 36
    .line 37
    return-void
.end method

.method public final draw(Landroid/graphics/Canvas;)V
    .locals 12

    .line 1
    invoke-virtual {p0}, Ltwe;->getBounds()Landroid/graphics/Rect;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-virtual {v0}, Landroid/graphics/Rect;->isEmpty()Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-nez v0, :cond_5

    .line 10
    .line 11
    invoke-virtual {p0}, Ltwe;->isVisible()Z

    .line 12
    .line 13
    .line 14
    move-result v0

    .line 15
    if-eqz v0, :cond_5

    .line 16
    .line 17
    iget-object v0, p0, Ltwe;->t:Landroid/graphics/Rect;

    .line 18
    .line 19
    invoke-virtual {p1, v0}, Landroid/graphics/Canvas;->getClipBounds(Landroid/graphics/Rect;)Z

    .line 20
    .line 21
    .line 22
    move-result v1

    .line 23
    if-eqz v1, :cond_5

    .line 24
    .line 25
    invoke-virtual {p1}, Landroid/graphics/Canvas;->save()I

    .line 26
    .line 27
    .line 28
    invoke-virtual {v0}, Landroid/graphics/Rect;->height()I

    .line 29
    .line 30
    .line 31
    move-result v1

    .line 32
    int-to-float v1, v1

    .line 33
    iget v2, p0, Ltwe;->e:I

    .line 34
    .line 35
    int-to-float v2, v2

    .line 36
    cmpl-float v3, v1, v2

    .line 37
    .line 38
    const/high16 v4, 0x40000000    # 2.0f

    .line 39
    .line 40
    const/4 v5, 0x0

    .line 41
    if-lez v3, :cond_0

    .line 42
    .line 43
    sub-float/2addr v1, v2

    .line 44
    div-float/2addr v1, v4

    .line 45
    invoke-virtual {p1, v5, v1}, Landroid/graphics/Canvas;->translate(FF)V

    .line 46
    .line 47
    .line 48
    :cond_0
    invoke-virtual {v0}, Landroid/graphics/Rect;->width()I

    .line 49
    .line 50
    .line 51
    move-result v0

    .line 52
    int-to-float v0, v0

    .line 53
    const/high16 v1, 0x43b40000    # 360.0f

    .line 54
    .line 55
    div-float/2addr v0, v1

    .line 56
    const/high16 v1, 0x40800000    # 4.0f

    .line 57
    .line 58
    div-float/2addr v2, v1

    .line 59
    invoke-virtual {p1, v0, v2}, Landroid/graphics/Canvas;->scale(FF)V

    .line 60
    .line 61
    .line 62
    const/high16 v0, 0x43340000    # 180.0f

    .line 63
    .line 64
    invoke-virtual {p1, v0, v4}, Landroid/graphics/Canvas;->translate(FF)V

    .line 65
    .line 66
    .line 67
    const/high16 v2, -0x3ccc0000    # -180.0f

    .line 68
    .line 69
    const/high16 v3, -0x40000000    # -2.0f

    .line 70
    .line 71
    invoke-virtual {p1, v2, v3, v0, v4}, Landroid/graphics/Canvas;->clipRect(FFFF)Z

    .line 72
    .line 73
    .line 74
    iget v0, p0, Ltwe;->s:F

    .line 75
    .line 76
    const/high16 v2, 0x3f800000    # 1.0f

    .line 77
    .line 78
    cmpg-float v0, v0, v2

    .line 79
    .line 80
    const/high16 v3, -0x40800000    # -1.0f

    .line 81
    .line 82
    if-gez v0, :cond_2

    .line 83
    .line 84
    iget v0, p0, Ltwe;->h:I

    .line 85
    .line 86
    if-nez v0, :cond_1

    .line 87
    .line 88
    invoke-virtual {p1, v2, v3}, Landroid/graphics/Canvas;->scale(FF)V

    .line 89
    .line 90
    .line 91
    :cond_1
    iget v0, p0, Ltwe;->s:F

    .line 92
    .line 93
    add-float/2addr v0, v3

    .line 94
    mul-float/2addr v0, v1

    .line 95
    const/high16 v1, 0x3f000000    # 0.5f

    .line 96
    .line 97
    mul-float/2addr v0, v1

    .line 98
    invoke-virtual {p1, v5, v0}, Landroid/graphics/Canvas;->translate(FF)V

    .line 99
    .line 100
    .line 101
    iget v0, p0, Ltwe;->s:F

    .line 102
    .line 103
    invoke-virtual {p1, v2, v0}, Landroid/graphics/Canvas;->scale(FF)V

    .line 104
    .line 105
    .line 106
    :cond_2
    iget v0, p0, Ltwe;->f:I

    .line 107
    .line 108
    iget-object v1, p0, Ltwe;->i:Landroid/graphics/Paint;

    .line 109
    .line 110
    const/4 v4, -0x1

    .line 111
    if-eq v0, v4, :cond_3

    .line 112
    .line 113
    invoke-virtual {v1, v0}, Landroid/graphics/Paint;->setColor(I)V

    .line 114
    .line 115
    .line 116
    iget v0, p0, Ltwe;->n:F

    .line 117
    .line 118
    iget v4, p0, Ltwe;->c:I

    .line 119
    .line 120
    int-to-float v4, v4

    .line 121
    mul-float/2addr v0, v4

    .line 122
    float-to-int v0, v0

    .line 123
    invoke-virtual {v1, v0}, Landroid/graphics/Paint;->setAlpha(I)V

    .line 124
    .line 125
    .line 126
    goto :goto_0

    .line 127
    :cond_3
    iget v0, p0, Ltwe;->g:I

    .line 128
    .line 129
    invoke-virtual {v1, v0}, Landroid/graphics/Paint;->setColor(I)V

    .line 130
    .line 131
    .line 132
    iget v0, p0, Ltwe;->n:F

    .line 133
    .line 134
    iget v4, p0, Ltwe;->c:I

    .line 135
    .line 136
    int-to-float v4, v4

    .line 137
    mul-float/2addr v0, v4

    .line 138
    float-to-int v0, v0

    .line 139
    invoke-virtual {v1, v0}, Landroid/graphics/Paint;->setAlpha(I)V

    .line 140
    .line 141
    .line 142
    :goto_0
    iget-object v11, p0, Ltwe;->i:Landroid/graphics/Paint;

    .line 143
    .line 144
    const/high16 v9, 0x43340000    # 180.0f

    .line 145
    .line 146
    const/high16 v10, 0x40000000    # 2.0f

    .line 147
    .line 148
    const/high16 v7, -0x3ccc0000    # -180.0f

    .line 149
    .line 150
    const/high16 v8, -0x40000000    # -2.0f

    .line 151
    .line 152
    move-object v6, p1

    .line 153
    invoke-virtual/range {v6 .. v11}, Landroid/graphics/Canvas;->drawRect(FFFFLandroid/graphics/Paint;)V

    .line 154
    .line 155
    .line 156
    iget p1, p0, Ltwe;->g:I

    .line 157
    .line 158
    invoke-virtual {v11, p1}, Landroid/graphics/Paint;->setColor(I)V

    .line 159
    .line 160
    .line 161
    iget-boolean p1, p0, Ltwe;->d:Z

    .line 162
    .line 163
    if-eqz p1, :cond_4

    .line 164
    .line 165
    invoke-virtual {v6, v3, v2}, Landroid/graphics/Canvas;->scale(FF)V

    .line 166
    .line 167
    .line 168
    :cond_4
    iget p1, p0, Ltwe;->n:F

    .line 169
    .line 170
    const/high16 v0, 0x437f0000    # 255.0f

    .line 171
    .line 172
    mul-float/2addr p1, v0

    .line 173
    float-to-int p1, p1

    .line 174
    invoke-virtual {v11, p1}, Landroid/graphics/Paint;->setAlpha(I)V

    .line 175
    .line 176
    .line 177
    invoke-virtual {v6}, Landroid/graphics/Canvas;->save()I

    .line 178
    .line 179
    .line 180
    iget p1, p0, Ltwe;->p:F

    .line 181
    .line 182
    invoke-virtual {v6, p1, v5}, Landroid/graphics/Canvas;->translate(FF)V

    .line 183
    .line 184
    .line 185
    iget p1, p0, Ltwe;->o:F

    .line 186
    .line 187
    invoke-virtual {v6, p1, v2}, Landroid/graphics/Canvas;->scale(FF)V

    .line 188
    .line 189
    .line 190
    const/high16 v9, 0x43100000    # 144.0f

    .line 191
    .line 192
    const/high16 v10, 0x40000000    # 2.0f

    .line 193
    .line 194
    const/high16 v7, -0x3cf00000    # -144.0f

    .line 195
    .line 196
    const/high16 v8, -0x40000000    # -2.0f

    .line 197
    .line 198
    invoke-virtual/range {v6 .. v11}, Landroid/graphics/Canvas;->drawRect(FFFFLandroid/graphics/Paint;)V

    .line 199
    .line 200
    .line 201
    invoke-virtual {v6}, Landroid/graphics/Canvas;->restore()V

    .line 202
    .line 203
    .line 204
    invoke-virtual {v6}, Landroid/graphics/Canvas;->save()I

    .line 205
    .line 206
    .line 207
    iget p1, p0, Ltwe;->r:F

    .line 208
    .line 209
    invoke-virtual {v6, p1, v5}, Landroid/graphics/Canvas;->translate(FF)V

    .line 210
    .line 211
    .line 212
    iget p0, p0, Ltwe;->q:F

    .line 213
    .line 214
    invoke-virtual {v6, p0, v2}, Landroid/graphics/Canvas;->scale(FF)V

    .line 215
    .line 216
    .line 217
    invoke-virtual/range {v6 .. v11}, Landroid/graphics/Canvas;->drawRect(FFFFLandroid/graphics/Paint;)V

    .line 218
    .line 219
    .line 220
    invoke-virtual {v6}, Landroid/graphics/Canvas;->restore()V

    .line 221
    .line 222
    .line 223
    invoke-virtual {v6}, Landroid/graphics/Canvas;->restore()V

    .line 224
    .line 225
    .line 226
    :cond_5
    return-void
.end method

.method public getGrowScale()F
    .locals 0

    .line 1
    iget p0, p0, Ltwe;->s:F

    .line 2
    .line 3
    return p0
.end method

.method public final getIntrinsicHeight()I
    .locals 0

    .line 1
    iget p0, p0, Ltwe;->e:I

    .line 2
    .line 3
    return p0
.end method

.method public final getIntrinsicWidth()I
    .locals 0

    .line 1
    const/4 p0, -0x1

    .line 2
    return p0
.end method

.method public final getOpacity()I
    .locals 0

    .line 1
    const/4 p0, -0x3

    .line 2
    return p0
.end method

.method public getRect1ScaleX()F
    .locals 0

    .line 1
    iget p0, p0, Ltwe;->o:F

    .line 2
    .line 3
    return p0
.end method

.method public getRect1TranslationX()F
    .locals 0

    .line 1
    iget p0, p0, Ltwe;->p:F

    .line 2
    .line 3
    return p0
.end method

.method public getRect2ScaleX()F
    .locals 0

    .line 1
    iget p0, p0, Ltwe;->q:F

    .line 2
    .line 3
    return p0
.end method

.method public getRect2TranslationX()F
    .locals 0

    .line 1
    iget p0, p0, Ltwe;->r:F

    .line 2
    .line 3
    return p0
.end method

.method public final isRunning()Z
    .locals 0

    .line 1
    invoke-virtual {p0}, Ltwe;->isVisible()Z

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    return p0
.end method

.method public final setAlpha(I)V
    .locals 0

    .line 1
    int-to-float p1, p1

    .line 2
    iput p1, p0, Ltwe;->n:F

    .line 3
    .line 4
    invoke-virtual {p0}, Ltwe;->invalidateSelf()V

    .line 5
    .line 6
    .line 7
    return-void
.end method

.method public final setColorFilter(Landroid/graphics/ColorFilter;)V
    .locals 1

    .line 1
    iget-object v0, p0, Ltwe;->i:Landroid/graphics/Paint;

    .line 2
    .line 3
    invoke-virtual {v0, p1}, Landroid/graphics/Paint;->setColorFilter(Landroid/graphics/ColorFilter;)Landroid/graphics/ColorFilter;

    .line 4
    .line 5
    .line 6
    invoke-virtual {p0}, Ltwe;->invalidateSelf()V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method public setGrowScale(F)V
    .locals 0

    .line 1
    iput p1, p0, Ltwe;->s:F

    .line 2
    .line 3
    invoke-virtual {p0}, Ltwe;->invalidateSelf()V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public setRect1ScaleX(F)V
    .locals 0

    .line 1
    iput p1, p0, Ltwe;->o:F

    .line 2
    .line 3
    invoke-virtual {p0}, Ltwe;->invalidateSelf()V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public setRect1TranslationX(F)V
    .locals 0

    .line 1
    iput p1, p0, Ltwe;->p:F

    .line 2
    .line 3
    invoke-virtual {p0}, Ltwe;->invalidateSelf()V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public setRect2ScaleX(F)V
    .locals 0

    .line 1
    iput p1, p0, Ltwe;->q:F

    .line 2
    .line 3
    invoke-virtual {p0}, Ltwe;->invalidateSelf()V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public setRect2TranslationX(F)V
    .locals 0

    .line 1
    iput p1, p0, Ltwe;->r:F

    .line 2
    .line 3
    invoke-virtual {p0}, Ltwe;->invalidateSelf()V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final setVisible(ZZ)Z
    .locals 3

    .line 1
    iget-boolean v0, p0, Ltwe;->b:Z

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    const/4 v2, 0x0

    .line 5
    if-eq p1, v0, :cond_0

    .line 6
    .line 7
    move v0, v1

    .line 8
    goto :goto_0

    .line 9
    :cond_0
    move v0, v2

    .line 10
    :goto_0
    if-nez v0, :cond_1

    .line 11
    .line 12
    if-eqz p2, :cond_5

    .line 13
    .line 14
    :cond_1
    iput-boolean p1, p0, Ltwe;->b:Z

    .line 15
    .line 16
    if-eqz p1, :cond_3

    .line 17
    .line 18
    invoke-super {p0, v1, p2}, Landroid/graphics/drawable/Drawable;->setVisible(ZZ)Z

    .line 19
    .line 20
    .line 21
    if-eqz p2, :cond_2

    .line 22
    .line 23
    invoke-virtual {p0}, Ltwe;->b()V

    .line 24
    .line 25
    .line 26
    :cond_2
    iget-object p1, p0, Ltwe;->k:Landroid/animation/ObjectAnimator;

    .line 27
    .line 28
    invoke-virtual {p1}, Landroid/animation/ObjectAnimator;->cancel()V

    .line 29
    .line 30
    .line 31
    iget-object p1, p0, Ltwe;->j:Landroid/animation/ObjectAnimator;

    .line 32
    .line 33
    iget p2, p0, Ltwe;->l:F

    .line 34
    .line 35
    new-array v1, v1, [F

    .line 36
    .line 37
    aput p2, v1, v2

    .line 38
    .line 39
    invoke-virtual {p1, v1}, Landroid/animation/ObjectAnimator;->setFloatValues([F)V

    .line 40
    .line 41
    .line 42
    invoke-virtual {p1}, Landroid/animation/ObjectAnimator;->start()V

    .line 43
    .line 44
    .line 45
    iget-object p0, p0, Ltwe;->a:Landroid/animation/AnimatorSet;

    .line 46
    .line 47
    invoke-virtual {p0}, Landroid/animation/AnimatorSet;->isStarted()Z

    .line 48
    .line 49
    .line 50
    move-result p1

    .line 51
    if-nez p1, :cond_4

    .line 52
    .line 53
    invoke-virtual {p0}, Landroid/animation/AnimatorSet;->start()V

    .line 54
    .line 55
    .line 56
    goto :goto_1

    .line 57
    :cond_3
    if-eqz v0, :cond_4

    .line 58
    .line 59
    iget-object p1, p0, Ltwe;->j:Landroid/animation/ObjectAnimator;

    .line 60
    .line 61
    invoke-virtual {p1}, Landroid/animation/ObjectAnimator;->cancel()V

    .line 62
    .line 63
    .line 64
    iget-object p1, p0, Ltwe;->k:Landroid/animation/ObjectAnimator;

    .line 65
    .line 66
    iget p0, p0, Ltwe;->m:F

    .line 67
    .line 68
    new-array p2, v1, [F

    .line 69
    .line 70
    aput p0, p2, v2

    .line 71
    .line 72
    invoke-virtual {p1, p2}, Landroid/animation/ObjectAnimator;->setFloatValues([F)V

    .line 73
    .line 74
    .line 75
    invoke-virtual {p1}, Landroid/animation/ObjectAnimator;->start()V

    .line 76
    .line 77
    .line 78
    :cond_4
    :goto_1
    move v2, v0

    .line 79
    :cond_5
    return v2
.end method

.method public final start()V
    .locals 1

    .line 1
    const/4 v0, 0x1

    .line 2
    invoke-virtual {p0, v0, v0}, Ltwe;->setVisible(ZZ)Z

    .line 3
    .line 4
    .line 5
    return-void
.end method

.method public final stop()V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    invoke-virtual {p0, v0, v0}, Ltwe;->setVisible(ZZ)Z

    .line 3
    .line 4
    .line 5
    return-void
.end method
