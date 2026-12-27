.class public final Le/e/a/NavigationEntrance264;
.super Landroid/animation/AnimatorListenerAdapter;

# interfaces
.implements Landroid/view/View$OnAttachStateChangeListener;
.implements Landroid/view/ViewTreeObserver$OnPreDrawListener;
.implements Landroid/animation/ValueAnimator$AnimatorUpdateListener;


# static fields
.field private static final OWNER:I = 0x7e026478


# instance fields
.field animator:Landroid/animation/ValueAnimator;

.field final direction:I

.field distance:F

.field driven:Z

.field lastAlpha:F

.field lastX:F

.field observer:Landroid/view/ViewTreeObserver;

.field final scaledMs:I

.field final target:Landroid/view/View;


# direct methods
.method constructor <init>(Landroid/view/View;II)V
    .registers 5

    invoke-direct {p0}, Landroid/animation/AnimatorListenerAdapter;-><init>()V

    const/high16 v0, 0x3f800000    # 1.0f

    iput v0, p0, Le/e/a/NavigationEntrance264;->lastAlpha:F

    iput-object p1, p0, Le/e/a/NavigationEntrance264;->target:Landroid/view/View;

    iput p2, p0, Le/e/a/NavigationEntrance264;->scaledMs:I

    iput p3, p0, Le/e/a/NavigationEntrance264;->direction:I

    return-void
.end method

.method public static controls(Landroid/view/View;)V
    .registers 10

    instance-of v0, p0, Landroid/view/ViewGroup;

    if-eqz v0, :cond_5c

    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    const/16 v1, 0x1a

    if-lt v0, v1, :cond_5c

    move-object v0, p0

    check-cast v0, Landroid/view/ViewGroup;

    invoke-virtual {v0}, Landroid/view/ViewGroup;->getChildCount()I

    move-result v1

    const/16 v2, 0x8

    if-gt v1, v2, :cond_5c

    const-wide/16 v2, 0x96

    invoke-static {p0, v2, v3}, Le/e/a/ExpressiveMotion264;->duration(Landroid/view/View;J)J

    move-result-wide v2

    const-wide/16 v4, 0x0

    cmp-long p0, v2, v4

    if-lez p0, :cond_5c

    const/4 p0, 0x0

    const/4 v4, 0x0

    :goto_23
    if-ge v4, v1, :cond_5c

    invoke-virtual {v0, v4}, Landroid/view/ViewGroup;->getChildAt(I)Landroid/view/View;

    move-result-object v5

    instance-of v6, v5, Landroid/widget/TextView;

    if-eqz v6, :cond_59

    invoke-virtual {v5}, Landroid/view/View;->getVisibility()I

    move-result v6

    if-nez v6, :cond_59

    invoke-virtual {v5}, Landroid/view/View;->getAnimation()Landroid/view/animation/Animation;

    move-result-object v6

    if-eqz v6, :cond_3f

    invoke-virtual {v6}, Landroid/view/animation/Animation;->hasEnded()Z

    move-result v6

    if-eqz v6, :cond_59

    :cond_3f
    new-instance v6, Landroid/view/animation/AlphaAnimation;

    const v7, 0x3f47ae14    # 0.78f

    const/high16 v8, 0x3f800000    # 1.0f

    invoke-direct {v6, v7, v8}, Landroid/view/animation/AlphaAnimation;-><init>(FF)V

    invoke-virtual {v6, v2, v3}, Landroid/view/animation/AlphaAnimation;->setDuration(J)V

    invoke-static {}, Le/e/a/ExpressiveMotion264;->fastEffects()Landroid/view/animation/Interpolator;

    move-result-object v7

    invoke-virtual {v6, v7}, Landroid/view/animation/AlphaAnimation;->setInterpolator(Landroid/view/animation/Interpolator;)V

    invoke-virtual {v6, p0}, Landroid/view/animation/AlphaAnimation;->setFillAfter(Z)V

    invoke-virtual {v5, v6}, Landroid/view/View;->startAnimation(Landroid/view/animation/Animation;)V

    :cond_59
    add-int/lit8 v4, v4, 0x1

    goto :goto_23

    :cond_5c
    return-void
.end method

.method private finish()V
    .registers 5

    iget-object v0, p0, Le/e/a/NavigationEntrance264;->target:Landroid/view/View;

    invoke-direct {p0}, Le/e/a/NavigationEntrance264;->unwatch()V

    invoke-virtual {v0, p0}, Landroid/view/View;->removeOnAttachStateChangeListener(Landroid/view/View$OnAttachStateChangeListener;)V

    iget-object v1, p0, Le/e/a/NavigationEntrance264;->animator:Landroid/animation/ValueAnimator;

    const/4 v2, 0x0

    iput-object v2, p0, Le/e/a/NavigationEntrance264;->animator:Landroid/animation/ValueAnimator;

    if-eqz v1, :cond_1e

    invoke-virtual {v1, p0}, Landroid/animation/ValueAnimator;->removeUpdateListener(Landroid/animation/ValueAnimator$AnimatorUpdateListener;)V

    invoke-virtual {v1, p0}, Landroid/animation/ValueAnimator;->removeListener(Landroid/animation/Animator$AnimatorListener;)V

    invoke-virtual {v1}, Landroid/animation/ValueAnimator;->isRunning()Z

    move-result v3

    if-eqz v3, :cond_1e

    invoke-virtual {v1}, Landroid/animation/ValueAnimator;->cancel()V

    :cond_1e
    const v1, 0x7e026478

    invoke-virtual {v0, v1}, Landroid/view/View;->getTag(I)Ljava/lang/Object;

    move-result-object v3

    if-ne v3, p0, :cond_52

    invoke-virtual {v0, v1, v2}, Landroid/view/View;->setTag(ILjava/lang/Object;)V

    iget-boolean v1, p0, Le/e/a/NavigationEntrance264;->driven:Z

    if-eqz v1, :cond_52

    invoke-virtual {v0}, Landroid/view/View;->getAlpha()F

    move-result v1

    iget v2, p0, Le/e/a/NavigationEntrance264;->lastAlpha:F

    cmpl-float v1, v1, v2

    if-nez v1, :cond_3d

    const/high16 v1, 0x3f800000    # 1.0f

    invoke-virtual {v0, v1}, Landroid/view/View;->setAlpha(F)V

    :cond_3d
    iget v1, p0, Le/e/a/NavigationEntrance264;->direction:I

    if-eqz v1, :cond_4f

    invoke-virtual {v0}, Landroid/view/View;->getTranslationX()F

    move-result v1

    iget v2, p0, Le/e/a/NavigationEntrance264;->lastX:F

    cmpl-float v1, v1, v2

    if-nez v1, :cond_4f

    const/4 v1, 0x0

    invoke-virtual {v0, v1}, Landroid/view/View;->setTranslationX(F)V

    :cond_4f
    const/4 v0, 0x0

    iput-boolean v0, p0, Le/e/a/NavigationEntrance264;->driven:Z

    :cond_52
    return-void
.end method

.method public static list(Landroid/view/View;IZ)V
    .registers 4

    instance-of v0, p0, Landroid/widget/ListView;

    if-eqz v0, :cond_7

    invoke-static {p0, p1, p2}, Le/e/a/NavigationEntrance264;->queue(Landroid/view/View;II)V

    :cond_7
    return-void
.end method

.method public static playlist(Le/e/a/LocalPlaylists$Page;Z)V
    .registers 7

    if-eqz p0, :cond_71

    iget-object v0, p0, Le/e/a/LocalPlaylists$Page;->root:Landroid/widget/LinearLayout;

    if-eqz v0, :cond_71

    invoke-static {}, Le/e/a/ExpressiveMotion264;->systemEnabled()Z

    move-result v0

    if-eqz v0, :cond_71

    iget-object v0, p0, Le/e/a/LocalPlaylists$Page;->folder:Ljava/lang/String;

    if-eqz v0, :cond_13

    iget-object v0, p0, Le/e/a/LocalPlaylists$Page;->videoList:Landroid/widget/ListView;

    goto :goto_1d

    :cond_13
    iget-object v0, p0, Le/e/a/LocalPlaylists$Page;->catalog98:Le/e/a/CatalogReorder98;

    if-nez v0, :cond_19

    const/4 v0, 0x0

    goto :goto_1d

    :cond_19
    iget-object v0, p0, Le/e/a/LocalPlaylists$Page;->catalog98:Le/e/a/CatalogReorder98;

    iget-object v0, v0, Le/e/a/CatalogReorder98;->scroll:Landroid/widget/ScrollView;

    :goto_1d
    if-eqz v0, :cond_71

    const/4 v1, 0x0

    move-object v2, v0

    :goto_21
    iget-object v3, p0, Le/e/a/LocalPlaylists$Page;->root:Landroid/widget/LinearLayout;

    const/4 v4, 0x1

    if-eq v2, v3, :cond_3a

    invoke-virtual {v2}, Landroid/view/View;->getParent()Landroid/view/ViewParent;

    move-result-object v3

    instance-of v3, v3, Landroid/view/View;

    if-eqz v3, :cond_3a

    add-int/2addr v1, v4

    const/16 v3, 0xc

    if-gt v1, v3, :cond_3a

    invoke-virtual {v2}, Landroid/view/View;->getParent()Landroid/view/ViewParent;

    move-result-object v2

    check-cast v2, Landroid/view/View;

    goto :goto_21

    :cond_3a
    iget-object p0, p0, Le/e/a/LocalPlaylists$Page;->root:Landroid/widget/LinearLayout;

    if-ne v2, p0, :cond_71

    :try_start_3e
    invoke-virtual {v0}, Landroid/view/View;->getContext()Landroid/content/Context;

    move-result-object p0

    invoke-virtual {p0}, Landroid/content/Context;->getContentResolver()Landroid/content/ContentResolver;

    move-result-object p0

    const-string v1, "transition_animation_scale"

    const/high16 v2, 0x3f800000    # 1.0f

    invoke-static {p0, v1, v2}, Landroid/provider/Settings$Global;->getFloat(Landroid/content/ContentResolver;Ljava/lang/String;F)F

    move-result p0

    const/4 v1, 0x0

    cmpl-float v1, p0, v1

    if-lez v1, :cond_71

    invoke-static {p0}, Ljava/lang/Float;->isInfinite(F)Z

    move-result v1

    if-nez v1, :cond_71

    const/high16 v1, 0x41200000    # 10.0f

    invoke-static {v1, p0}, Ljava/lang/Math;->min(FF)F

    move-result p0

    const/high16 v1, 0x43200000    # 160.0f

    mul-float p0, p0, v1

    invoke-static {p0}, Ljava/lang/Math;->round(F)I

    move-result p0

    invoke-static {v4, p0}, Ljava/lang/Math;->max(II)I

    move-result p0

    if-eqz p1, :cond_6e

    const/4 v4, -0x1

    :cond_6e
    invoke-static {v0, p0, v4}, Le/e/a/NavigationEntrance264;->queue(Landroid/view/View;II)V
    :try_end_71
    .catch Ljava/lang/RuntimeException; {:try_start_3e .. :try_end_71} :catch_71

    :catch_71
    :cond_71
    return-void
.end method

.method private static queue(Landroid/view/View;II)V
    .registers 5

    if-lez p1, :cond_2b

    invoke-static {}, Le/e/a/ExpressiveMotion264;->systemEnabled()Z

    move-result v0

    if-eqz v0, :cond_2b

    const v0, 0x7e026478

    invoke-virtual {p0, v0}, Landroid/view/View;->getTag(I)Ljava/lang/Object;

    move-result-object v1

    if-nez v1, :cond_2b

    invoke-virtual {p0}, Landroid/view/View;->getVisibility()I

    move-result v1

    if-nez v1, :cond_2b

    new-instance v1, Le/e/a/NavigationEntrance264;

    invoke-direct {v1, p0, p1, p2}, Le/e/a/NavigationEntrance264;-><init>(Landroid/view/View;II)V

    invoke-virtual {p0, v0, v1}, Landroid/view/View;->setTag(ILjava/lang/Object;)V

    invoke-virtual {p0, v1}, Landroid/view/View;->addOnAttachStateChangeListener(Landroid/view/View$OnAttachStateChangeListener;)V

    invoke-virtual {p0}, Landroid/view/View;->getWindowToken()Landroid/os/IBinder;

    move-result-object p1

    if-eqz p1, :cond_2b

    invoke-virtual {v1, p0}, Le/e/a/NavigationEntrance264;->onViewAttachedToWindow(Landroid/view/View;)V

    :cond_2b
    return-void
.end method

.method private unwatch()V
    .registers 2

    iget-object v0, p0, Le/e/a/NavigationEntrance264;->observer:Landroid/view/ViewTreeObserver;

    if-eqz v0, :cond_f

    invoke-virtual {v0}, Landroid/view/ViewTreeObserver;->isAlive()Z

    move-result v0

    if-eqz v0, :cond_f

    iget-object v0, p0, Le/e/a/NavigationEntrance264;->observer:Landroid/view/ViewTreeObserver;

    invoke-virtual {v0, p0}, Landroid/view/ViewTreeObserver;->removeOnPreDrawListener(Landroid/view/ViewTreeObserver$OnPreDrawListener;)V

    :cond_f
    const/4 v0, 0x0

    iput-object v0, p0, Le/e/a/NavigationEntrance264;->observer:Landroid/view/ViewTreeObserver;

    return-void
.end method


# virtual methods
.method public onAnimationEnd(Landroid/animation/Animator;)V
    .registers 3

    iget-object v0, p0, Le/e/a/NavigationEntrance264;->animator:Landroid/animation/ValueAnimator;

    if-ne p1, v0, :cond_7

    invoke-direct {p0}, Le/e/a/NavigationEntrance264;->finish()V

    :cond_7
    return-void
.end method

.method public onAnimationUpdate(Landroid/animation/ValueAnimator;)V
    .registers 5

    iget-object v0, p0, Le/e/a/NavigationEntrance264;->animator:Landroid/animation/ValueAnimator;

    if-ne p1, v0, :cond_5f

    iget-object v0, p0, Le/e/a/NavigationEntrance264;->target:Landroid/view/View;

    const v1, 0x7e026478

    invoke-virtual {v0, v1}, Landroid/view/View;->getTag(I)Ljava/lang/Object;

    move-result-object v1

    if-ne v1, p0, :cond_60

    invoke-static {v0}, Le/e/a/ExpressiveMotion264;->enabled(Landroid/view/View;)Z

    move-result v1

    if-eqz v1, :cond_60

    invoke-virtual {v0}, Landroid/view/View;->getAlpha()F

    move-result v1

    iget v2, p0, Le/e/a/NavigationEntrance264;->lastAlpha:F

    cmpl-float v1, v1, v2

    if-nez v1, :cond_60

    iget v1, p0, Le/e/a/NavigationEntrance264;->direction:I

    if-eqz v1, :cond_2d

    invoke-virtual {v0}, Landroid/view/View;->getTranslationX()F

    move-result v1

    iget v2, p0, Le/e/a/NavigationEntrance264;->lastX:F

    cmpl-float v1, v1, v2

    if-nez v1, :cond_60

    :cond_2d
    invoke-virtual {p1}, Landroid/animation/ValueAnimator;->getAnimatedFraction()F

    move-result p1

    invoke-static {}, Le/e/a/ExpressiveMotion264;->fastEffects()Landroid/view/animation/Interpolator;

    move-result-object v1

    invoke-interface {v1, p1}, Landroid/view/animation/Interpolator;->getInterpolation(F)F

    move-result v1

    const v2, 0x3e0f5c29    # 0.14f

    mul-float v1, v1, v2

    const v2, 0x3f5c28f6    # 0.86f

    add-float/2addr v1, v2

    iput v1, p0, Le/e/a/NavigationEntrance264;->lastAlpha:F

    invoke-virtual {v0, v1}, Landroid/view/View;->setAlpha(F)V

    iget v1, p0, Le/e/a/NavigationEntrance264;->direction:I

    if-eqz v1, :cond_5f

    iget v1, p0, Le/e/a/NavigationEntrance264;->distance:F

    invoke-static {}, Le/e/a/ExpressiveMotion264;->indicator()Landroid/view/animation/Interpolator;

    move-result-object v2

    invoke-interface {v2, p1}, Landroid/view/animation/Interpolator;->getInterpolation(F)F

    move-result p1

    const/high16 v2, 0x3f800000    # 1.0f

    sub-float/2addr v2, p1

    mul-float v1, v1, v2

    iput v1, p0, Le/e/a/NavigationEntrance264;->lastX:F

    invoke-virtual {v0, v1}, Landroid/view/View;->setTranslationX(F)V

    :cond_5f
    return-void

    :cond_60
    invoke-direct {p0}, Le/e/a/NavigationEntrance264;->finish()V

    return-void
.end method

.method public onPreDraw()Z
    .registers 10

    invoke-direct {p0}, Le/e/a/NavigationEntrance264;->unwatch()V

    iget-object v0, p0, Le/e/a/NavigationEntrance264;->target:Landroid/view/View;

    invoke-virtual {v0}, Landroid/view/View;->getAnimation()Landroid/view/animation/Animation;

    move-result-object v1

    const v2, 0x7e026478

    invoke-virtual {v0, v2}, Landroid/view/View;->getTag(I)Ljava/lang/Object;

    move-result-object v2

    const/4 v3, 0x1

    if-ne v2, p0, :cond_e4

    invoke-virtual {v0}, Landroid/view/View;->getAlpha()F

    move-result v2

    const/high16 v4, 0x3f800000    # 1.0f

    cmpl-float v2, v2, v4

    if-nez v2, :cond_e4

    invoke-virtual {v0}, Landroid/view/View;->getTranslationX()F

    move-result v2

    const/4 v5, 0x0

    cmpl-float v2, v2, v5

    if-nez v2, :cond_e4

    invoke-virtual {v0}, Landroid/view/View;->hasTransientState()Z

    move-result v2

    if-nez v2, :cond_e4

    if-eqz v1, :cond_34

    invoke-virtual {v1}, Landroid/view/animation/Animation;->hasEnded()Z

    move-result v1

    if-eqz v1, :cond_e4

    :cond_34
    invoke-virtual {v0}, Landroid/view/View;->getWidth()I

    move-result v1

    if-lez v1, :cond_e4

    sget v1, Landroid/os/Build$VERSION;->SDK_INT:I

    const/16 v2, 0x1a

    if-lt v1, v2, :cond_e4

    invoke-virtual {v0}, Landroid/view/View;->getContext()Landroid/content/Context;

    move-result-object v1

    const-string v2, "nicoid_glass_main_bars"

    invoke-static {v1, v2}, Le/e/a/UiDialogs;->glassPref27(Landroid/content/Context;Ljava/lang/String;)Z

    move-result v1

    if-eqz v1, :cond_56

    invoke-virtual {v0}, Landroid/view/View;->getContext()Landroid/content/Context;

    move-result-object v1

    invoke-static {v1}, Le/e/a/UiDialogs;->glassMaySample24(Landroid/content/Context;)Z

    move-result v1

    if-nez v1, :cond_e4

    :cond_56
    const-wide/16 v1, 0x3e8

    invoke-static {v0, v1, v2}, Le/e/a/ExpressiveMotion264;->duration(Landroid/view/View;J)J

    move-result-wide v1

    long-to-float v1, v1

    const/high16 v2, 0x447a0000    # 1000.0f

    div-float/2addr v1, v2

    cmpl-float v2, v1, v5

    if-lez v2, :cond_e4

    invoke-static {v1}, Ljava/lang/Float;->isInfinite(F)Z

    move-result v2

    if-nez v2, :cond_e4

    iget v2, p0, Le/e/a/NavigationEntrance264;->scaledMs:I

    int-to-float v2, v2

    div-float/2addr v2, v1

    invoke-static {v2}, Ljava/lang/Math;->round(F)I

    move-result v1

    invoke-static {v3, v1}, Ljava/lang/Math;->max(II)I

    move-result v1

    const/16 v2, 0xa0

    invoke-static {v2, v1}, Ljava/lang/Math;->min(II)I

    move-result v1

    int-to-long v1, v1

    iget v6, p0, Le/e/a/NavigationEntrance264;->direction:I

    if-eqz v6, :cond_a8

    int-to-float v5, v6

    invoke-virtual {v0}, Landroid/view/View;->getWidth()I

    move-result v6

    int-to-float v6, v6

    const/high16 v7, 0x42000000    # 32.0f

    div-float/2addr v6, v7

    invoke-virtual {v0}, Landroid/view/View;->getResources()Landroid/content/res/Resources;

    move-result-object v7

    invoke-virtual {v7}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    move-result-object v7

    iget v7, v7, Landroid/util/DisplayMetrics;->density:F

    const/high16 v8, 0x40c00000    # 6.0f

    mul-float v7, v7, v8

    invoke-static {v6, v7}, Ljava/lang/Math;->min(FF)F

    move-result v6

    mul-float v5, v5, v6

    invoke-virtual {v0}, Landroid/view/View;->getLayoutDirection()I

    move-result v6

    if-ne v6, v3, :cond_a6

    const/high16 v4, -0x40800000    # -1.0f

    :cond_a6
    mul-float v5, v5, v4

    :cond_a8
    iput v5, p0, Le/e/a/NavigationEntrance264;->distance:F

    const v4, 0x3f5c28f6    # 0.86f

    iput v4, p0, Le/e/a/NavigationEntrance264;->lastAlpha:F

    iput v5, p0, Le/e/a/NavigationEntrance264;->lastX:F

    iput-boolean v3, p0, Le/e/a/NavigationEntrance264;->driven:Z

    invoke-virtual {v0, v4}, Landroid/view/View;->setAlpha(F)V

    iget v4, p0, Le/e/a/NavigationEntrance264;->direction:I

    if-eqz v4, :cond_bf

    iget v4, p0, Le/e/a/NavigationEntrance264;->lastX:F

    invoke-virtual {v0, v4}, Landroid/view/View;->setTranslationX(F)V

    :cond_bf
    const/4 v0, 0x2

    new-array v0, v0, [F

    fill-array-data v0, :array_e8

    invoke-static {v0}, Landroid/animation/ValueAnimator;->ofFloat([F)Landroid/animation/ValueAnimator;

    move-result-object v0

    iput-object v0, p0, Le/e/a/NavigationEntrance264;->animator:Landroid/animation/ValueAnimator;

    invoke-virtual {v0, v1, v2}, Landroid/animation/ValueAnimator;->setDuration(J)Landroid/animation/ValueAnimator;

    iget-object v0, p0, Le/e/a/NavigationEntrance264;->animator:Landroid/animation/ValueAnimator;

    const/4 v1, 0x0

    invoke-virtual {v0, v1}, Landroid/animation/ValueAnimator;->setInterpolator(Landroid/animation/TimeInterpolator;)V

    iget-object v0, p0, Le/e/a/NavigationEntrance264;->animator:Landroid/animation/ValueAnimator;

    invoke-virtual {v0, p0}, Landroid/animation/ValueAnimator;->addUpdateListener(Landroid/animation/ValueAnimator$AnimatorUpdateListener;)V

    iget-object v0, p0, Le/e/a/NavigationEntrance264;->animator:Landroid/animation/ValueAnimator;

    invoke-virtual {v0, p0}, Landroid/animation/ValueAnimator;->addListener(Landroid/animation/Animator$AnimatorListener;)V

    iget-object v0, p0, Le/e/a/NavigationEntrance264;->animator:Landroid/animation/ValueAnimator;

    invoke-virtual {v0}, Landroid/animation/ValueAnimator;->start()V

    return v3

    :cond_e4
    invoke-direct {p0}, Le/e/a/NavigationEntrance264;->finish()V

    return v3

    :array_e8
    .array-data 4
        0x0
        0x3f800000    # 1.0f
    .end array-data
.end method

.method public onViewAttachedToWindow(Landroid/view/View;)V
    .registers 3

    const v0, 0x7e026478

    invoke-virtual {p1, v0}, Landroid/view/View;->getTag(I)Ljava/lang/Object;

    move-result-object v0

    if-ne v0, p0, :cond_22

    iget-object v0, p0, Le/e/a/NavigationEntrance264;->observer:Landroid/view/ViewTreeObserver;

    if-nez v0, :cond_22

    invoke-virtual {p1}, Landroid/view/View;->getViewTreeObserver()Landroid/view/ViewTreeObserver;

    move-result-object p1

    iput-object p1, p0, Le/e/a/NavigationEntrance264;->observer:Landroid/view/ViewTreeObserver;

    invoke-virtual {p1}, Landroid/view/ViewTreeObserver;->isAlive()Z

    move-result p1

    if-eqz p1, :cond_1f

    iget-object p1, p0, Le/e/a/NavigationEntrance264;->observer:Landroid/view/ViewTreeObserver;

    invoke-virtual {p1, p0}, Landroid/view/ViewTreeObserver;->addOnPreDrawListener(Landroid/view/ViewTreeObserver$OnPreDrawListener;)V

    return-void

    :cond_1f
    invoke-direct {p0}, Le/e/a/NavigationEntrance264;->finish()V

    :cond_22
    return-void
.end method

.method public onViewDetachedFromWindow(Landroid/view/View;)V
    .registers 2

    invoke-direct {p0}, Le/e/a/NavigationEntrance264;->finish()V

    return-void
.end method
