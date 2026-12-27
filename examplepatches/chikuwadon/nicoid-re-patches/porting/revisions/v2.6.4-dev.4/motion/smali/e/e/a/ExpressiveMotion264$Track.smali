.class public final Le/e/a/ExpressiveMotion264$Track;
.super Ljava/lang/Object;


# annotations
.annotation system Ldalvik/annotation/EnclosingClass;
    value = Le/e/a/ExpressiveMotion264;
.end annotation

.annotation system Ldalvik/annotation/InnerClass;
    accessFlags = 0x19
    name = "Track"
.end annotation


# static fields
.field static final A:D

.field static final B:D

.field static final EFFECT_W:D

.field static final W:D


# instance fields
.field goal:D

.field initial:D

.field initialOpacity:D

.field public opacity:F

.field v:D

.field velocity:D

.field public x:F


# direct methods
.method static constructor <clinit>()V
    .registers 4

    const-wide/high16 v0, 0x4089000000000000L    # 800.0

    invoke-static {v0, v1}, Ljava/lang/Math;->sqrt(D)D

    move-result-wide v0

    sput-wide v0, Le/e/a/ExpressiveMotion264$Track;->W:D

    const-wide v2, 0x3fe3333333333333L    # 0.6

    mul-double v2, v2, v0

    sput-wide v2, Le/e/a/ExpressiveMotion264$Track;->A:D

    const-wide v2, 0x3fe999999999999aL    # 0.8

    mul-double v0, v0, v2

    sput-wide v0, Le/e/a/ExpressiveMotion264$Track;->B:D

    const-wide v0, 0x40adb00000000000L    # 3800.0

    invoke-static {v0, v1}, Ljava/lang/Math;->sqrt(D)D

    move-result-wide v0

    sput-wide v0, Le/e/a/ExpressiveMotion264$Track;->EFFECT_W:D

    return-void
.end method

.method public constructor <init>()V
    .registers 1

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method


# virtual methods
.method public snap(F)V
    .registers 4

    iput p1, p0, Le/e/a/ExpressiveMotion264$Track;->opacity:F

    iput p1, p0, Le/e/a/ExpressiveMotion264$Track;->x:F

    float-to-double v0, p1

    iput-wide v0, p0, Le/e/a/ExpressiveMotion264$Track;->initial:D

    iput-wide v0, p0, Le/e/a/ExpressiveMotion264$Track;->goal:D

    iput-wide v0, p0, Le/e/a/ExpressiveMotion264$Track;->initialOpacity:D

    const-wide/16 v0, 0x0

    iput-wide v0, p0, Le/e/a/ExpressiveMotion264$Track;->velocity:D

    iput-wide v0, p0, Le/e/a/ExpressiveMotion264$Track;->v:D

    return-void
.end method

.method public step(F)V
    .registers 27

    move-object/from16 v0, p0

    move/from16 v1, p1

    const/4 v2, 0x0

    cmpl-float v2, v1, v2

    if-gtz v2, :cond_18

    iget-wide v1, v0, Le/e/a/ExpressiveMotion264$Track;->initial:D

    double-to-float v1, v1

    iput v1, v0, Le/e/a/ExpressiveMotion264$Track;->x:F

    iget-wide v1, v0, Le/e/a/ExpressiveMotion264$Track;->velocity:D

    iput-wide v1, v0, Le/e/a/ExpressiveMotion264$Track;->v:D

    iget-wide v1, v0, Le/e/a/ExpressiveMotion264$Track;->initialOpacity:D

    double-to-float v1, v1

    iput v1, v0, Le/e/a/ExpressiveMotion264$Track;->opacity:F

    return-void

    :cond_18
    const/high16 v2, 0x3f800000    # 1.0f

    cmpl-float v2, v1, v2

    if-ltz v2, :cond_25

    iget-wide v1, v0, Le/e/a/ExpressiveMotion264$Track;->goal:D

    double-to-float v1, v1

    invoke-virtual {v0, v1}, Le/e/a/ExpressiveMotion264$Track;->snap(F)V

    return-void

    :cond_25
    float-to-double v1, v1

    const-wide v3, 0x3fd70a3d70a3d70aL    # 0.36

    mul-double v11, v1, v3

    iget-wide v1, v0, Le/e/a/ExpressiveMotion264$Track;->initial:D

    iget-wide v3, v0, Le/e/a/ExpressiveMotion264$Track;->goal:D

    sub-double/2addr v1, v3

    iget-wide v3, v0, Le/e/a/ExpressiveMotion264$Track;->velocity:D

    sget-wide v5, Le/e/a/ExpressiveMotion264$Track;->A:D

    mul-double v7, v5, v1

    add-double/2addr v3, v7

    sget-wide v7, Le/e/a/ExpressiveMotion264$Track;->B:D

    div-double/2addr v3, v7

    mul-double v9, v7, v11

    invoke-static {v9, v10}, Ljava/lang/Math;->cos(D)D

    move-result-wide v9

    mul-double v13, v7, v11

    invoke-static {v13, v14}, Ljava/lang/Math;->sin(D)D

    move-result-wide v13

    move-wide v15, v1

    neg-double v1, v5

    mul-double v1, v1, v11

    invoke-static {v1, v2}, Ljava/lang/Math;->exp(D)D

    move-result-wide v1

    mul-double v17, v15, v9

    mul-double v19, v3, v13

    add-double v17, v17, v19

    move-wide/from16 v19, v7

    iget-wide v7, v0, Le/e/a/ExpressiveMotion264$Track;->goal:D

    mul-double v21, v1, v17

    move-wide/from16 v23, v1

    add-double v1, v7, v21

    double-to-float v1, v1

    iput v1, v0, Le/e/a/ExpressiveMotion264$Track;->x:F

    neg-double v1, v5

    mul-double v1, v1, v17

    mul-double v3, v3, v9

    mul-double v5, v15, v13

    sub-double/2addr v3, v5

    mul-double v3, v3, v19

    add-double/2addr v1, v3

    mul-double v1, v1, v23

    iput-wide v1, v0, Le/e/a/ExpressiveMotion264$Track;->v:D

    iget-wide v5, v0, Le/e/a/ExpressiveMotion264$Track;->initialOpacity:D

    sget-wide v9, Le/e/a/ExpressiveMotion264$Track;->EFFECT_W:D

    invoke-static/range {v5 .. v12}, Le/e/a/ExpressiveMotion264;->critical(DDDD)D

    move-result-wide v1

    const-wide/16 v3, 0x0

    invoke-static {v3, v4, v1, v2}, Ljava/lang/Math;->max(DD)D

    move-result-wide v1

    const-wide/high16 v3, 0x3ff0000000000000L    # 1.0

    invoke-static {v3, v4, v1, v2}, Ljava/lang/Math;->min(DD)D

    move-result-wide v1

    double-to-float v1, v1

    iput v1, v0, Le/e/a/ExpressiveMotion264$Track;->opacity:F

    return-void
.end method

.method public to(F)V
    .registers 4

    iget v0, p0, Le/e/a/ExpressiveMotion264$Track;->x:F

    float-to-double v0, v0

    iput-wide v0, p0, Le/e/a/ExpressiveMotion264$Track;->initial:D

    iget-wide v0, p0, Le/e/a/ExpressiveMotion264$Track;->v:D

    iput-wide v0, p0, Le/e/a/ExpressiveMotion264$Track;->velocity:D

    iget v0, p0, Le/e/a/ExpressiveMotion264$Track;->opacity:F

    float-to-double v0, v0

    iput-wide v0, p0, Le/e/a/ExpressiveMotion264$Track;->initialOpacity:D

    float-to-double v0, p1

    iput-wide v0, p0, Le/e/a/ExpressiveMotion264$Track;->goal:D

    return-void
.end method
