.class public final Le/e/a/PredictiveBack264;
.super Ljava/lang/Object;

# interfaces
.implements Ljava/lang/reflect/InvocationHandler;
.implements Landroid/view/View$OnAttachStateChangeListener;


# instance fields
.field private alpha:F

.field private final delegate:Ljava/lang/reflect/InvocationHandler;

.field private direction:F

.field private disabled:Z

.field private final getEdge:Ljava/lang/reflect/Method;

.field private final getProgress:Ljava/lang/reflect/Method;

.field private lastAlpha:F

.field private lastOffset:F

.field private offset:F

.field private final owner:Le/e/a/NicoliveActivity;

.field private terminal:Z

.field private title:Landroid/widget/TextView;


# direct methods
.method private constructor <init>(Le/e/a/NicoliveActivity;Ljava/lang/reflect/InvocationHandler;Ljava/lang/reflect/Method;Ljava/lang/reflect/Method;)V
    .registers 5

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Le/e/a/PredictiveBack264;->owner:Le/e/a/NicoliveActivity;

    iput-object p2, p0, Le/e/a/PredictiveBack264;->delegate:Ljava/lang/reflect/InvocationHandler;

    iput-object p3, p0, Le/e/a/PredictiveBack264;->getProgress:Ljava/lang/reflect/Method;

    iput-object p4, p0, Le/e/a/PredictiveBack264;->getEdge:Ljava/lang/reflect/Method;

    return-void
.end method

.method public static clear([Ljava/lang/Object;)V
    .registers 1

    invoke-static {p0}, Le/e/a/PredictiveBack264;->motion([Ljava/lang/Object;)Le/e/a/PredictiveBack264;

    move-result-object p0

    if-eqz p0, :cond_9

    invoke-direct {p0}, Le/e/a/PredictiveBack264;->reset()V

    :cond_9
    return-void
.end method

.method private eligible(Landroid/widget/TextView;)Z
    .registers 3

    if-eqz p1, :cond_40

    iget-object v0, p0, Le/e/a/PredictiveBack264;->owner:Le/e/a/NicoliveActivity;

    iget-object v0, v0, Le/e/a/NicoliveActivity;->heading:Landroid/widget/TextView;

    if-ne v0, p1, :cond_40

    iget-object v0, p0, Le/e/a/PredictiveBack264;->owner:Le/e/a/NicoliveActivity;

    iget-boolean v0, v0, Le/e/a/NicoliveActivity;->watching:Z

    if-eqz v0, :cond_40

    iget-object v0, p0, Le/e/a/PredictiveBack264;->owner:Le/e/a/NicoliveActivity;

    iget-boolean v0, v0, Le/e/a/NicoliveActivity;->fullscreen:Z

    if-nez v0, :cond_40

    iget-object v0, p0, Le/e/a/PredictiveBack264;->owner:Le/e/a/NicoliveActivity;

    invoke-virtual {v0}, Le/e/a/NicoliveActivity;->isFinishing()Z

    move-result v0

    if-nez v0, :cond_40

    iget-object v0, p0, Le/e/a/PredictiveBack264;->owner:Le/e/a/NicoliveActivity;

    invoke-virtual {v0}, Le/e/a/NicoliveActivity;->isDestroyed()Z

    move-result v0

    if-nez v0, :cond_40

    iget-object v0, p0, Le/e/a/PredictiveBack264;->owner:Le/e/a/NicoliveActivity;

    invoke-virtual {v0}, Le/e/a/NicoliveActivity;->hasWindowFocus()Z

    move-result v0

    if-eqz v0, :cond_40

    invoke-virtual {p1}, Landroid/widget/TextView;->isAttachedToWindow()Z

    move-result v0

    if-eqz v0, :cond_40

    invoke-virtual {p1}, Landroid/widget/TextView;->isShown()Z

    move-result v0

    if-eqz v0, :cond_40

    invoke-virtual {p1}, Landroid/widget/TextView;->getWindowVisibility()I

    move-result p1

    if-nez p1, :cond_40

    const/4 p1, 0x1

    return p1

    :cond_40
    const/4 p1, 0x0

    return p1
.end method

.method private static motion([Ljava/lang/Object;)Le/e/a/PredictiveBack264;
    .registers 4

    const/4 v0, 0x0

    if-eqz p0, :cond_23

    array-length v1, p0

    const/4 v2, 0x3

    if-ne v1, v2, :cond_23

    const/4 v1, 0x1

    aget-object v2, p0, v1

    if-eqz v2, :cond_23

    invoke-virtual {v2}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    move-result-object v2

    invoke-static {v2}, Ljava/lang/reflect/Proxy;->isProxyClass(Ljava/lang/Class;)Z

    move-result v2

    if-eqz v2, :cond_23

    aget-object p0, p0, v1

    invoke-static {p0}, Ljava/lang/reflect/Proxy;->getInvocationHandler(Ljava/lang/Object;)Ljava/lang/reflect/InvocationHandler;

    move-result-object p0

    instance-of v1, p0, Le/e/a/PredictiveBack264;

    if-eqz v1, :cond_23

    check-cast p0, Le/e/a/PredictiveBack264;

    return-object p0

    :cond_23
    return-object v0
.end method

.method private progress(Ljava/lang/Object;)V
    .registers 6
    .annotation system Ldalvik/annotation/Throws;
        value = {
            Ljava/lang/ReflectiveOperationException;
        }
    .end annotation

    iget-object v0, p0, Le/e/a/PredictiveBack264;->title:Landroid/widget/TextView;

    if-eqz v0, :cond_71

    invoke-direct {p0, v0}, Le/e/a/PredictiveBack264;->eligible(Landroid/widget/TextView;)Z

    move-result v1

    if-eqz v1, :cond_72

    invoke-static {v0}, Le/e/a/ExpressiveMotion264;->enabled(Landroid/view/View;)Z

    move-result v1

    if-eqz v1, :cond_72

    invoke-virtual {v0}, Landroid/widget/TextView;->getAlpha()F

    move-result v1

    iget v2, p0, Le/e/a/PredictiveBack264;->lastAlpha:F

    cmpl-float v1, v1, v2

    if-nez v1, :cond_72

    invoke-virtual {v0}, Landroid/widget/TextView;->getTranslationX()F

    move-result v1

    iget v2, p0, Le/e/a/PredictiveBack264;->lastOffset:F

    cmpl-float v1, v1, v2

    if-nez v1, :cond_72

    iget-object v1, p0, Le/e/a/PredictiveBack264;->getProgress:Ljava/lang/reflect/Method;

    const/4 v2, 0x0

    new-array v2, v2, [Ljava/lang/Object;

    invoke-virtual {v1, p1, v2}, Ljava/lang/reflect/Method;->invoke(Ljava/lang/Object;[Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object p1

    check-cast p1, Ljava/lang/Number;

    invoke-virtual {p1}, Ljava/lang/Number;->floatValue()F

    move-result p1

    invoke-static {p1}, Ljava/lang/Float;->isNaN(F)Z

    move-result v1

    if-nez v1, :cond_72

    invoke-static {p1}, Ljava/lang/Float;->isInfinite(F)Z

    move-result v1

    if-nez v1, :cond_72

    const/4 v1, 0x0

    const/high16 v2, 0x3f800000    # 1.0f

    invoke-static {v2, p1}, Ljava/lang/Math;->min(FF)F

    move-result p1

    invoke-static {v1, p1}, Ljava/lang/Math;->max(FF)F

    move-result p1

    iget v1, p0, Le/e/a/PredictiveBack264;->alpha:F

    const v3, 0x3e19999a    # 0.15f

    mul-float v3, v3, p1

    sub-float/2addr v2, v3

    mul-float v1, v1, v2

    iget v2, p0, Le/e/a/PredictiveBack264;->offset:F

    iget v3, p0, Le/e/a/PredictiveBack264;->direction:F

    mul-float v3, v3, p1

    add-float/2addr v2, v3

    iget p1, p0, Le/e/a/PredictiveBack264;->lastAlpha:F

    cmpl-float p1, v1, p1

    if-eqz p1, :cond_66

    iput v1, p0, Le/e/a/PredictiveBack264;->lastAlpha:F

    invoke-virtual {v0, v1}, Landroid/widget/TextView;->setAlpha(F)V

    :cond_66
    iget p1, p0, Le/e/a/PredictiveBack264;->lastOffset:F

    cmpl-float p1, v2, p1

    if-eqz p1, :cond_71

    iput v2, p0, Le/e/a/PredictiveBack264;->lastOffset:F

    invoke-virtual {v0, v2}, Landroid/widget/TextView;->setTranslationX(F)V

    :cond_71
    return-void

    :cond_72
    invoke-direct {p0}, Le/e/a/PredictiveBack264;->reset()V

    return-void
.end method

.method public static register(Landroid/app/Activity;Ljava/lang/reflect/InvocationHandler;[Ljava/lang/Object;)[Ljava/lang/Object;
    .registers 19

    move-object/from16 v1, p0

    move-object/from16 v2, p1

    const/4 v3, 0x0

    if-eqz p2, :cond_1b

    invoke-static/range {p2 .. p2}, Le/e/a/PredictiveBack264;->motion([Ljava/lang/Object;)Le/e/a/PredictiveBack264;

    move-result-object v0

    if-eqz v0, :cond_1a

    iget-boolean v4, v0, Le/e/a/PredictiveBack264;->disabled:Z

    if-eqz v4, :cond_1a

    invoke-static/range {p2 .. p2}, Le/e/a/PredictiveBack264;->unregister([Ljava/lang/Object;)[Ljava/lang/Object;

    move-result-object v4

    if-eqz v4, :cond_1d

    iput-boolean v3, v0, Le/e/a/PredictiveBack264;->disabled:Z

    return-object v4

    :cond_1a
    return-object p2

    :cond_1b
    move-object/from16 v4, p2

    :cond_1d
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    const/16 v5, 0x22

    if-lt v0, v5, :cond_db

    instance-of v0, v1, Le/e/a/NicoliveActivity;

    if-eqz v0, :cond_db

    const/4 v5, 0x2

    const/4 v6, 0x1

    :try_start_29
    const-string v0, "android.window.OnBackAnimationCallback"

    invoke-static {v0}, Ljava/lang/Class;->forName(Ljava/lang/String;)Ljava/lang/Class;

    move-result-object v0

    const-string v8, "android.window.OnBackInvokedCallback"

    invoke-static {v8}, Ljava/lang/Class;->forName(Ljava/lang/String;)Ljava/lang/Class;

    move-result-object v8

    const-string v9, "android.window.OnBackInvokedDispatcher"

    invoke-static {v9}, Ljava/lang/Class;->forName(Ljava/lang/String;)Ljava/lang/Class;

    move-result-object v9

    const-string v10, "android.window.BackEvent"

    invoke-static {v10}, Ljava/lang/Class;->forName(Ljava/lang/String;)Ljava/lang/Class;

    move-result-object v10

    const-class v11, Landroid/app/Activity;

    const-string v12, "getOnBackInvokedDispatcher"

    new-array v13, v3, [Ljava/lang/Class;

    invoke-virtual {v11, v12, v13}, Ljava/lang/Class;->getMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;

    move-result-object v11

    new-array v12, v3, [Ljava/lang/Object;

    invoke-virtual {v11, v1, v12}, Ljava/lang/reflect/Method;->invoke(Ljava/lang/Object;[Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v11

    if-nez v11, :cond_58

    invoke-static {v1, v2, v4}, Le/e/a/PlatformBackRegistration;->register(Landroid/app/Activity;Ljava/lang/reflect/InvocationHandler;[Ljava/lang/Object;)[Ljava/lang/Object;

    move-result-object v0

    return-object v0

    :cond_58
    const-string v12, "registerOnBackInvokedCallback"

    new-array v13, v5, [Ljava/lang/Class;

    sget-object v14, Ljava/lang/Integer;->TYPE:Ljava/lang/Class;

    aput-object v14, v13, v3

    aput-object v8, v13, v6

    invoke-virtual {v9, v12, v13}, Ljava/lang/Class;->getMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;

    move-result-object v12

    const-string v13, "unregisterOnBackInvokedCallback"

    new-array v14, v6, [Ljava/lang/Class;

    aput-object v8, v14, v3

    invoke-virtual {v9, v13, v14}, Ljava/lang/Class;->getMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;

    move-result-object v8

    new-instance v9, Le/e/a/PredictiveBack264;

    move-object v13, v1

    check-cast v13, Le/e/a/NicoliveActivity;

    const-string v14, "getProgress"

    new-array v15, v3, [Ljava/lang/Class;

    invoke-virtual {v10, v14, v15}, Ljava/lang/Class;->getMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;

    move-result-object v14

    const-string v15, "getSwipeEdge"

    new-array v7, v3, [Ljava/lang/Class;

    invoke-virtual {v10, v15, v7}, Ljava/lang/Class;->getMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;

    move-result-object v7

    invoke-direct {v9, v13, v2, v14, v7}, Le/e/a/PredictiveBack264;-><init>(Le/e/a/NicoliveActivity;Ljava/lang/reflect/InvocationHandler;Ljava/lang/reflect/Method;Ljava/lang/reflect/Method;)V

    invoke-virtual {v1}, Landroid/app/Activity;->getClassLoader()Ljava/lang/ClassLoader;

    move-result-object v7

    new-array v10, v6, [Ljava/lang/Class;

    aput-object v0, v10, v3

    invoke-static {v7, v10, v9}, Ljava/lang/reflect/Proxy;->newProxyInstance(Ljava/lang/ClassLoader;[Ljava/lang/Class;Ljava/lang/reflect/InvocationHandler;)Ljava/lang/Object;

    move-result-object v0

    const/4 v7, 0x3

    new-array v7, v7, [Ljava/lang/Object;

    aput-object v11, v7, v3

    aput-object v0, v7, v6

    aput-object v8, v7, v5
    :try_end_9d
    .catch Ljava/lang/ReflectiveOperationException; {:try_start_29 .. :try_end_9d} :catch_b5
    .catch Ljava/lang/RuntimeException; {:try_start_29 .. :try_end_9d} :catch_b3
    .catch Ljava/lang/LinkageError; {:try_start_29 .. :try_end_9d} :catch_b1

    :try_start_9d
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v8

    new-array v9, v5, [Ljava/lang/Object;

    aput-object v8, v9, v3

    aput-object v0, v9, v6

    invoke-virtual {v12, v11, v9}, Ljava/lang/reflect/Method;->invoke(Ljava/lang/Object;[Ljava/lang/Object;)Ljava/lang/Object;
    :try_end_aa
    .catch Ljava/lang/ReflectiveOperationException; {:try_start_9d .. :try_end_aa} :catch_af
    .catch Ljava/lang/RuntimeException; {:try_start_9d .. :try_end_aa} :catch_ad
    .catch Ljava/lang/LinkageError; {:try_start_9d .. :try_end_aa} :catch_ab

    return-object v7

    :catch_ab
    move-exception v0

    goto :goto_b7

    :catch_ad
    move-exception v0

    goto :goto_b7

    :catch_af
    move-exception v0

    goto :goto_b7

    :catch_b1
    move-exception v0

    goto :goto_b6

    :catch_b3
    move-exception v0

    goto :goto_b6

    :catch_b5
    move-exception v0

    :goto_b6
    const/4 v7, 0x0

    :goto_b7
    const-string v8, "Predictive callback unavailable"

    const-string v9, "nicoid-back"

    invoke-static {v9, v8, v0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    if-eqz v7, :cond_db

    :try_start_c0
    aget-object v0, v7, v5

    check-cast v0, Ljava/lang/reflect/Method;

    aget-object v5, v7, v3

    aget-object v8, v7, v6

    new-array v6, v6, [Ljava/lang/Object;

    aput-object v8, v6, v3

    invoke-virtual {v0, v5, v6}, Ljava/lang/reflect/Method;->invoke(Ljava/lang/Object;[Ljava/lang/Object;)Ljava/lang/Object;
    :try_end_cf
    .catch Ljava/lang/ReflectiveOperationException; {:try_start_c0 .. :try_end_cf} :catch_d4
    .catch Ljava/lang/RuntimeException; {:try_start_c0 .. :try_end_cf} :catch_d2
    .catch Ljava/lang/LinkageError; {:try_start_c0 .. :try_end_cf} :catch_d0

    goto :goto_db

    :catch_d0
    move-exception v0

    goto :goto_d5

    :catch_d2
    move-exception v0

    goto :goto_d5

    :catch_d4
    move-exception v0

    :goto_d5
    const-string v1, "Predictive callback cleanup pending"

    invoke-static {v9, v1, v0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    return-object v7

    :cond_db
    :goto_db
    invoke-static {v1, v2, v4}, Le/e/a/PlatformBackRegistration;->register(Landroid/app/Activity;Ljava/lang/reflect/InvocationHandler;[Ljava/lang/Object;)[Ljava/lang/Object;

    move-result-object v0

    return-object v0
.end method

.method private reset()V
    .registers 4

    iget-object v0, p0, Le/e/a/PredictiveBack264;->title:Landroid/widget/TextView;

    const/4 v1, 0x0

    iput-object v1, p0, Le/e/a/PredictiveBack264;->title:Landroid/widget/TextView;

    if-eqz v0, :cond_30

    invoke-virtual {v0, p0}, Landroid/widget/TextView;->removeOnAttachStateChangeListener(Landroid/view/View$OnAttachStateChangeListener;)V

    invoke-virtual {v0}, Landroid/widget/TextView;->getAlpha()F

    move-result v1

    iget v2, p0, Le/e/a/PredictiveBack264;->lastAlpha:F

    cmpl-float v1, v1, v2

    if-nez v1, :cond_1d

    iget v1, p0, Le/e/a/PredictiveBack264;->alpha:F

    cmpl-float v2, v2, v1

    if-eqz v2, :cond_1d

    invoke-virtual {v0, v1}, Landroid/widget/TextView;->setAlpha(F)V

    :cond_1d
    invoke-virtual {v0}, Landroid/widget/TextView;->getTranslationX()F

    move-result v1

    iget v2, p0, Le/e/a/PredictiveBack264;->lastOffset:F

    cmpl-float v1, v1, v2

    if-nez v1, :cond_30

    iget v1, p0, Le/e/a/PredictiveBack264;->offset:F

    cmpl-float v2, v2, v1

    if-eqz v2, :cond_30

    invoke-virtual {v0, v1}, Landroid/widget/TextView;->setTranslationX(F)V

    :cond_30
    return-void
.end method

.method private start(Ljava/lang/Object;)V
    .registers 5
    .annotation system Ldalvik/annotation/Throws;
        value = {
            Ljava/lang/ReflectiveOperationException;
        }
    .end annotation

    invoke-direct {p0}, Le/e/a/PredictiveBack264;->reset()V

    iget-object v0, p0, Le/e/a/PredictiveBack264;->owner:Le/e/a/NicoliveActivity;

    iget-object v0, v0, Le/e/a/NicoliveActivity;->heading:Landroid/widget/TextView;

    invoke-direct {p0, v0}, Le/e/a/PredictiveBack264;->eligible(Landroid/widget/TextView;)Z

    move-result v1

    if-eqz v1, :cond_63

    invoke-static {v0}, Le/e/a/ExpressiveMotion264;->startEnabled(Landroid/view/View;)Z

    move-result v1

    if-eqz v1, :cond_63

    iget-object v1, p0, Le/e/a/PredictiveBack264;->owner:Le/e/a/NicoliveActivity;

    invoke-virtual {v1}, Le/e/a/NicoliveActivity;->getWindow()Landroid/view/Window;

    move-result-object v1

    invoke-virtual {v1}, Landroid/view/Window;->getAttributes()Landroid/view/WindowManager$LayoutParams;

    move-result-object v1

    iget v1, v1, Landroid/view/WindowManager$LayoutParams;->flags:I

    and-int/lit16 v1, v1, 0x2000

    if-nez v1, :cond_63

    iget-object v1, p0, Le/e/a/PredictiveBack264;->getEdge:Ljava/lang/reflect/Method;

    const/4 v2, 0x0

    new-array v2, v2, [Ljava/lang/Object;

    invoke-virtual {v1, p1, v2}, Ljava/lang/reflect/Method;->invoke(Ljava/lang/Object;[Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object p1

    check-cast p1, Ljava/lang/Number;

    invoke-virtual {p1}, Ljava/lang/Number;->intValue()I

    move-result p1

    if-eqz p1, :cond_3a

    const/4 v1, 0x1

    if-ne p1, v1, :cond_63

    const/high16 p1, -0x40800000    # -1.0f

    goto :goto_3c

    :cond_3a
    const/high16 p1, 0x3f800000    # 1.0f

    :goto_3c
    const/high16 v1, 0x41000000    # 8.0f

    mul-float p1, p1, v1

    invoke-virtual {v0}, Landroid/widget/TextView;->getResources()Landroid/content/res/Resources;

    move-result-object v1

    invoke-virtual {v1}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    move-result-object v1

    iget v1, v1, Landroid/util/DisplayMetrics;->density:F

    mul-float p1, p1, v1

    iput p1, p0, Le/e/a/PredictiveBack264;->direction:F

    invoke-virtual {v0}, Landroid/widget/TextView;->getAlpha()F

    move-result p1

    iput p1, p0, Le/e/a/PredictiveBack264;->lastAlpha:F

    iput p1, p0, Le/e/a/PredictiveBack264;->alpha:F

    invoke-virtual {v0}, Landroid/widget/TextView;->getTranslationX()F

    move-result p1

    iput p1, p0, Le/e/a/PredictiveBack264;->lastOffset:F

    iput p1, p0, Le/e/a/PredictiveBack264;->offset:F

    iput-object v0, p0, Le/e/a/PredictiveBack264;->title:Landroid/widget/TextView;

    invoke-virtual {v0, p0}, Landroid/widget/TextView;->addOnAttachStateChangeListener(Landroid/view/View$OnAttachStateChangeListener;)V

    :cond_63
    return-void
.end method

.method public static unregister([Ljava/lang/Object;)[Ljava/lang/Object;
    .registers 7

    invoke-static {p0}, Le/e/a/PredictiveBack264;->motion([Ljava/lang/Object;)Le/e/a/PredictiveBack264;

    move-result-object v0

    const/4 v1, 0x0

    if-nez v0, :cond_b

    invoke-static {p0}, Le/e/a/PlatformBackRegistration;->unregister([Ljava/lang/Object;)V

    return-object v1

    :cond_b
    const/4 v2, 0x1

    iput-boolean v2, v0, Le/e/a/PredictiveBack264;->disabled:Z

    invoke-direct {v0}, Le/e/a/PredictiveBack264;->reset()V

    const/4 v0, 0x2

    :try_start_12
    aget-object v0, p0, v0

    check-cast v0, Ljava/lang/reflect/Method;

    const/4 v3, 0x0

    aget-object v4, p0, v3

    aget-object v5, p0, v2

    new-array v2, v2, [Ljava/lang/Object;

    aput-object v5, v2, v3

    invoke-virtual {v0, v4, v2}, Ljava/lang/reflect/Method;->invoke(Ljava/lang/Object;[Ljava/lang/Object;)Ljava/lang/Object;
    :try_end_22
    .catch Ljava/lang/ReflectiveOperationException; {:try_start_12 .. :try_end_22} :catch_27
    .catch Ljava/lang/RuntimeException; {:try_start_12 .. :try_end_22} :catch_25
    .catch Ljava/lang/LinkageError; {:try_start_12 .. :try_end_22} :catch_23

    return-object v1

    :catch_23
    move-exception v0

    goto :goto_28

    :catch_25
    move-exception v0

    goto :goto_28

    :catch_27
    move-exception v0

    :goto_28
    const-string v1, "nicoid-back"

    const-string v2, "Predictive callback cleanup pending"

    invoke-static {v1, v2, v0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    return-object p0
.end method


# virtual methods
.method public invoke(Ljava/lang/Object;Ljava/lang/reflect/Method;[Ljava/lang/Object;)Ljava/lang/Object;
    .registers 9
    .annotation system Ldalvik/annotation/Throws;
        value = {
            Ljava/lang/Throwable;
        }
    .end annotation

    invoke-virtual {p2}, Ljava/lang/reflect/Method;->getName()Ljava/lang/String;

    move-result-object v0

    const-string v1, "onBackStarted"

    invoke-virtual {v1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v1

    const/4 v2, 0x0

    const/4 v3, 0x1

    const/4 v4, 0x0

    if-eqz v1, :cond_24

    iget-boolean p1, p0, Le/e/a/PredictiveBack264;->disabled:Z

    if-nez p1, :cond_23

    iput-boolean v2, p0, Le/e/a/PredictiveBack264;->terminal:Z

    if-eqz p3, :cond_23

    :try_start_17
    array-length p1, p3

    if-ne p1, v3, :cond_23

    aget-object p1, p3, v2

    invoke-direct {p0, p1}, Le/e/a/PredictiveBack264;->start(Ljava/lang/Object;)V
    :try_end_1f
    .catch Ljava/lang/ReflectiveOperationException; {:try_start_17 .. :try_end_1f} :catch_20
    .catch Ljava/lang/RuntimeException; {:try_start_17 .. :try_end_1f} :catch_20
    .catch Ljava/lang/LinkageError; {:try_start_17 .. :try_end_1f} :catch_20

    goto :goto_23

    :catch_20
    invoke-direct {p0}, Le/e/a/PredictiveBack264;->reset()V

    :cond_23
    :goto_23
    return-object v4

    :cond_24
    const-string v1, "onBackProgressed"

    invoke-virtual {v1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v1

    if-eqz v1, :cond_43

    iget-boolean p1, p0, Le/e/a/PredictiveBack264;->disabled:Z

    if-nez p1, :cond_42

    iget-boolean p1, p0, Le/e/a/PredictiveBack264;->terminal:Z

    if-nez p1, :cond_42

    if-eqz p3, :cond_42

    :try_start_36
    array-length p1, p3

    if-ne p1, v3, :cond_42

    aget-object p1, p3, v2

    invoke-direct {p0, p1}, Le/e/a/PredictiveBack264;->progress(Ljava/lang/Object;)V
    :try_end_3e
    .catch Ljava/lang/ReflectiveOperationException; {:try_start_36 .. :try_end_3e} :catch_3f
    .catch Ljava/lang/RuntimeException; {:try_start_36 .. :try_end_3e} :catch_3f
    .catch Ljava/lang/LinkageError; {:try_start_36 .. :try_end_3e} :catch_3f

    goto :goto_42

    :catch_3f
    invoke-direct {p0}, Le/e/a/PredictiveBack264;->reset()V

    :cond_42
    :goto_42
    return-object v4

    :cond_43
    const-string v1, "onBackCancelled"

    invoke-virtual {v1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v1

    if-eqz v1, :cond_51

    iput-boolean v3, p0, Le/e/a/PredictiveBack264;->terminal:Z

    invoke-direct {p0}, Le/e/a/PredictiveBack264;->reset()V

    return-object v4

    :cond_51
    const-string v1, "onBackInvoked"

    invoke-virtual {v1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v0

    if-eqz v0, :cond_63

    iget-boolean v0, p0, Le/e/a/PredictiveBack264;->disabled:Z

    if-eqz v0, :cond_5e

    return-object v4

    :cond_5e
    iput-boolean v3, p0, Le/e/a/PredictiveBack264;->terminal:Z

    invoke-direct {p0}, Le/e/a/PredictiveBack264;->reset()V

    :cond_63
    iget-object v0, p0, Le/e/a/PredictiveBack264;->delegate:Ljava/lang/reflect/InvocationHandler;

    invoke-interface {v0, p1, p2, p3}, Ljava/lang/reflect/InvocationHandler;->invoke(Ljava/lang/Object;Ljava/lang/reflect/Method;[Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object p1

    return-object p1
.end method

.method public onViewAttachedToWindow(Landroid/view/View;)V
    .registers 2

    return-void
.end method

.method public onViewDetachedFromWindow(Landroid/view/View;)V
    .registers 3

    iget-object v0, p0, Le/e/a/PredictiveBack264;->title:Landroid/widget/TextView;

    if-ne p1, v0, :cond_7

    invoke-direct {p0}, Le/e/a/PredictiveBack264;->reset()V

    :cond_7
    return-void
.end method
