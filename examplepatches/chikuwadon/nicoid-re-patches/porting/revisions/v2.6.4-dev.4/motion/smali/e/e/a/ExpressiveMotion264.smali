.class public final Le/e/a/ExpressiveMotion264;
.super Ljava/lang/Object;

# interfaces
.implements Landroid/view/animation/Interpolator;


# annotations
.annotation system Ldalvik/annotation/MemberClasses;
    value = {
        Le/e/a/ExpressiveMotion264$Track;
    }
.end annotation


# static fields
.field static final DEFAULT_MS:I = 0x1a4

.field private static final EFFECT:Le/e/a/ExpressiveMotion264;

.field static final FAST_MS:I = 0x168

.field private static final IN_BOUNDS:Le/e/a/ExpressiveMotion264;

.field private static final SPACE:Le/e/a/ExpressiveMotion264;


# instance fields
.field private final role:I


# direct methods
.method static constructor <clinit>()V
    .registers 2

    new-instance v0, Le/e/a/ExpressiveMotion264;

    const/4 v1, 0x0

    invoke-direct {v0, v1}, Le/e/a/ExpressiveMotion264;-><init>(I)V

    sput-object v0, Le/e/a/ExpressiveMotion264;->SPACE:Le/e/a/ExpressiveMotion264;

    new-instance v0, Le/e/a/ExpressiveMotion264;

    const/4 v1, 0x1

    invoke-direct {v0, v1}, Le/e/a/ExpressiveMotion264;-><init>(I)V

    sput-object v0, Le/e/a/ExpressiveMotion264;->EFFECT:Le/e/a/ExpressiveMotion264;

    new-instance v0, Le/e/a/ExpressiveMotion264;

    const/4 v1, 0x2

    invoke-direct {v0, v1}, Le/e/a/ExpressiveMotion264;-><init>(I)V

    sput-object v0, Le/e/a/ExpressiveMotion264;->IN_BOUNDS:Le/e/a/ExpressiveMotion264;

    return-void
.end method

.method private constructor <init>(I)V
    .registers 2

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput p1, p0, Le/e/a/ExpressiveMotion264;->role:I

    return-void
.end method

.method static critical(DDDD)D
    .registers 12

    sub-double/2addr p0, p2

    const-wide/high16 v0, 0x3ff0000000000000L    # 1.0

    mul-double v2, p4, p6

    add-double/2addr v2, v0

    mul-double p0, p0, v2

    neg-double p4, p4

    mul-double p4, p4, p6

    invoke-static {p4, p5}, Ljava/lang/Math;->exp(D)D

    move-result-wide p4

    mul-double p0, p0, p4

    add-double/2addr p2, p0

    return-wide p2
.end method

.method public static effects()Landroid/view/animation/Interpolator;
    .registers 1

    sget-object v0, Le/e/a/ExpressiveMotion264;->EFFECT:Le/e/a/ExpressiveMotion264;

    return-object v0
.end method

.method public static enabled(Landroid/view/View;)Z
    .registers 3

    invoke-static {p0}, Le/e/a/ExpressiveMotion264;->visible(Landroid/view/View;)Z

    move-result v0

    const/4 v1, 0x0

    if-eqz v0, :cond_24

    invoke-static {}, Le/e/a/ExpressiveMotion264;->systemEnabled()Z

    move-result v0

    if-eqz v0, :cond_24

    :try_start_d
    invoke-virtual {p0}, Landroid/view/View;->getContext()Landroid/content/Context;

    move-result-object p0

    const-string v0, "accessibility"

    invoke-virtual {p0, v0}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    move-result-object p0

    check-cast p0, Landroid/view/accessibility/AccessibilityManager;

    if-eqz p0, :cond_22

    invoke-virtual {p0}, Landroid/view/accessibility/AccessibilityManager;->isTouchExplorationEnabled()Z

    move-result p0
    :try_end_1f
    .catch Ljava/lang/RuntimeException; {:try_start_d .. :try_end_1f} :catch_24

    if-eqz p0, :cond_22

    return v1

    :cond_22
    const/4 p0, 0x1

    return p0

    :catch_24
    :cond_24
    return v1
.end method

.method public static indicator()Landroid/view/animation/Interpolator;
    .registers 1

    sget-object v0, Le/e/a/ExpressiveMotion264;->IN_BOUNDS:Le/e/a/ExpressiveMotion264;

    return-object v0
.end method

.method public static spatial()Landroid/view/animation/Interpolator;
    .registers 1

    sget-object v0, Le/e/a/ExpressiveMotion264;->SPACE:Le/e/a/ExpressiveMotion264;

    return-object v0
.end method

.method public static systemEnabled()Z
    .registers 2

    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    const/16 v1, 0x1a

    if-ge v0, v1, :cond_8

    const/4 v0, 0x0

    return v0

    :cond_8
    invoke-static {}, Landroid/animation/ValueAnimator;->areAnimatorsEnabled()Z

    move-result v0

    return v0
.end method

.method public static visible(Landroid/view/View;)Z
    .registers 2

    if-eqz p0, :cond_16

    invoke-virtual {p0}, Landroid/view/View;->getWindowToken()Landroid/os/IBinder;

    move-result-object v0

    if-eqz v0, :cond_16

    invoke-virtual {p0}, Landroid/view/View;->getWindowVisibility()I

    move-result v0

    if-nez v0, :cond_16

    invoke-virtual {p0}, Landroid/view/View;->isShown()Z

    move-result p0

    if-eqz p0, :cond_16

    const/4 p0, 0x1

    return p0

    :cond_16
    const/4 p0, 0x0

    return p0
.end method


# virtual methods
.method public getInterpolation(F)F
    .registers 15

    const/4 v0, 0x0

    cmpl-float v1, p1, v0

    if-gtz v1, :cond_6

    return v0

    :cond_6
    const/high16 v0, 0x3f800000    # 1.0f

    cmpl-float v1, p1, v0

    if-ltz v1, :cond_d

    return v0

    :cond_d
    float-to-double v1, p1

    const-wide v3, 0x3fdae147ae147ae1L    # 0.42

    mul-double v11, v1, v3

    iget p1, p0, Le/e/a/ExpressiveMotion264;->role:I

    const/4 v1, 0x1

    if-ne p1, v1, :cond_26

    const-wide/high16 v7, 0x3ff0000000000000L    # 1.0

    const-wide/high16 v9, 0x4044000000000000L    # 40.0

    const-wide/16 v5, 0x0

    invoke-static/range {v5 .. v12}, Le/e/a/ExpressiveMotion264;->critical(DDDD)D

    move-result-wide v0

    :goto_24
    double-to-float p1, v0

    return p1

    :cond_26
    const-wide v1, 0x4077c00000000000L    # 380.0

    invoke-static {v1, v2}, Ljava/lang/Math;->sqrt(D)D

    move-result-wide v1

    const-wide v3, 0x3fe999999999999aL    # 0.8

    mul-double v3, v3, v1

    const-wide v5, 0x3fe3333333333333L    # 0.6

    mul-double v1, v1, v5

    iget p1, p0, Le/e/a/ExpressiveMotion264;->role:I

    const/4 v5, 0x2

    if-ne p1, v5, :cond_55

    mul-double v5, v11, v1

    div-double v7, v1, v3

    invoke-static {v7, v8}, Ljava/lang/Math;->atan(D)D

    move-result-wide v7

    const-wide v9, 0x400921fb54442d18L    # Math.PI

    sub-double/2addr v9, v7

    cmpl-double p1, v5, v9

    if-ltz p1, :cond_55

    return v0

    :cond_55
    neg-double v5, v3

    mul-double v5, v5, v11

    invoke-static {v5, v6}, Ljava/lang/Math;->exp(D)D

    move-result-wide v5

    mul-double v11, v11, v1

    invoke-static {v11, v12}, Ljava/lang/Math;->cos(D)D

    move-result-wide v7

    div-double/2addr v3, v1

    invoke-static {v11, v12}, Ljava/lang/Math;->sin(D)D

    move-result-wide v0

    mul-double v3, v3, v0

    add-double/2addr v7, v3

    mul-double v5, v5, v7

    const-wide/high16 v0, 0x3ff0000000000000L    # 1.0

    sub-double/2addr v0, v5

    goto :goto_24
.end method
