.class final Le/e/a/RoundSeek308;
.super Landroid/graphics/drawable/Drawable;
.source "RoundSeek308.java"


# instance fields
.field private final accent:I

.field private alpha:I

.field private emphasized:Z

.field private enabled:Z

.field private final large:I

.field private motion:Le/e/a/PlayerMotion308;

.field private final normal:I

.field private final paint:Landroid/graphics/Paint;


# direct methods
.method constructor <init>(III)V
    .registers 6

    .line 13
    invoke-direct {p0}, Landroid/graphics/drawable/Drawable;-><init>()V

    .line 9
    const/4 v0, 0x1

    iput-boolean v0, p0, Le/e/a/RoundSeek308;->enabled:Z

    .line 10
    new-instance v1, Landroid/graphics/Paint;

    invoke-direct {v1, v0}, Landroid/graphics/Paint;-><init>(I)V

    iput-object v1, p0, Le/e/a/RoundSeek308;->paint:Landroid/graphics/Paint;

    .line 11
    const/16 v0, 0xff

    iput v0, p0, Le/e/a/RoundSeek308;->alpha:I

    .line 14
    iput p1, p0, Le/e/a/RoundSeek308;->normal:I

    iput p2, p0, Le/e/a/RoundSeek308;->large:I

    iput p3, p0, Le/e/a/RoundSeek308;->accent:I

    .line 15
    return-void
.end method


# virtual methods
.method public draw(Landroid/graphics/Canvas;)V
    .registers 7

    .line 39
    iget-boolean v0, p0, Le/e/a/RoundSeek308;->enabled:Z

    if-eqz v0, :cond_5d

    iget v0, p0, Le/e/a/RoundSeek308;->alpha:I

    if-eqz v0, :cond_5d

    .line 40
    invoke-virtual {p0}, Le/e/a/RoundSeek308;->getBounds()Landroid/graphics/Rect;

    move-result-object v0

    .line 41
    iget-object v1, p0, Le/e/a/RoundSeek308;->motion:Le/e/a/PlayerMotion308;

    if-nez v1, :cond_14

    iget-boolean v1, p0, Le/e/a/RoundSeek308;->emphasized:Z

    int-to-float v1, v1

    goto :goto_18

    :cond_14
    iget-object v1, p0, Le/e/a/RoundSeek308;->motion:Le/e/a/PlayerMotion308;

    iget v1, v1, Le/e/a/PlayerMotion308;->value:F

    .line 42
    :goto_18
    iget v2, p0, Le/e/a/RoundSeek308;->normal:I

    int-to-float v2, v2

    iget v3, p0, Le/e/a/RoundSeek308;->large:I

    int-to-float v3, v3

    invoke-static {v2, v3, v1}, Le/e/a/PlayerMotion308;->mix(FFF)F

    move-result v1

    .line 43
    iget-object v2, p0, Le/e/a/RoundSeek308;->paint:Landroid/graphics/Paint;

    iget v3, p0, Le/e/a/RoundSeek308;->accent:I

    invoke-virtual {v2, v3}, Landroid/graphics/Paint;->setColor(I)V

    iget-object v2, p0, Le/e/a/RoundSeek308;->paint:Landroid/graphics/Paint;

    iget v3, p0, Le/e/a/RoundSeek308;->accent:I

    ushr-int/lit8 v3, v3, 0x18

    iget v4, p0, Le/e/a/RoundSeek308;->alpha:I

    mul-int v3, v3, v4

    add-int/lit8 v3, v3, 0x7f

    div-int/lit16 v3, v3, 0xff

    invoke-virtual {v2, v3}, Landroid/graphics/Paint;->setAlpha(I)V

    .line 44
    invoke-virtual {v0}, Landroid/graphics/Rect;->exactCenterX()F

    move-result v2

    invoke-virtual {v0}, Landroid/graphics/Rect;->exactCenterY()F

    move-result v3

    invoke-virtual {v0}, Landroid/graphics/Rect;->width()I

    move-result v4

    invoke-virtual {v0}, Landroid/graphics/Rect;->height()I

    move-result v0

    invoke-static {v4, v0}, Ljava/lang/Math;->min(II)I

    move-result v0

    int-to-float v0, v0

    invoke-static {v0, v1}, Ljava/lang/Math;->min(FF)F

    move-result v0

    const/high16 v1, 0x3f000000    # 0.5f

    mul-float v0, v0, v1

    iget-object v1, p0, Le/e/a/RoundSeek308;->paint:Landroid/graphics/Paint;

    invoke-virtual {p1, v2, v3, v0, v1}, Landroid/graphics/Canvas;->drawCircle(FFFLandroid/graphics/Paint;)V

    .line 45
    return-void

    .line 39
    :cond_5d
    return-void
.end method

.method public getAlpha()I
    .registers 2

    .line 49
    iget v0, p0, Le/e/a/RoundSeek308;->alpha:I

    return v0
.end method

.method public getIntrinsicHeight()I
    .registers 2

    .line 47
    iget v0, p0, Le/e/a/RoundSeek308;->large:I

    return v0
.end method

.method public getIntrinsicWidth()I
    .registers 2

    .line 46
    iget v0, p0, Le/e/a/RoundSeek308;->large:I

    return v0
.end method

.method public getOpacity()I
    .registers 2

    .line 51
    const/4 v0, -0x3

    return v0
.end method

.method public isStateful()Z
    .registers 2

    .line 16
    const/4 v0, 0x1

    return v0
.end method

.method public jumpToCurrentState()V
    .registers 3

    .line 33
    iget-object v0, p0, Le/e/a/RoundSeek308;->motion:Le/e/a/PlayerMotion308;

    if-eqz v0, :cond_c

    iget-object v0, p0, Le/e/a/RoundSeek308;->motion:Le/e/a/PlayerMotion308;

    iget-boolean v1, p0, Le/e/a/RoundSeek308;->emphasized:Z

    int-to-float v1, v1

    invoke-virtual {v0, v1}, Le/e/a/PlayerMotion308;->settle(F)V

    :cond_c
    return-void
.end method

.method protected onStateChange([I)Z
    .registers 10

    .line 18
    nop

    .line 19
    array-length v0, p1

    const/4 v1, 0x0

    const/4 v2, 0x0

    const/4 v3, 0x0

    const/4 v4, 0x0

    :goto_6
    const/4 v5, 0x1

    if-lt v2, v0, :cond_5a

    .line 23
    if-eqz v3, :cond_f

    if-eqz v4, :cond_f

    const/4 p1, 0x1

    goto :goto_10

    :cond_f
    const/4 p1, 0x0

    .line 24
    :goto_10
    iget-boolean v0, p0, Le/e/a/RoundSeek308;->enabled:Z

    if-ne v3, v0, :cond_19

    iget-boolean v0, p0, Le/e/a/RoundSeek308;->emphasized:Z

    if-ne p1, v0, :cond_19

    return v1

    .line 25
    :cond_19
    iget-boolean v0, p0, Le/e/a/RoundSeek308;->emphasized:Z

    int-to-float v0, v0

    .line 26
    iput-boolean v3, p0, Le/e/a/RoundSeek308;->enabled:Z

    iput-boolean p1, p0, Le/e/a/RoundSeek308;->emphasized:Z

    .line 27
    if-eqz v3, :cond_3e

    invoke-virtual {p0}, Le/e/a/RoundSeek308;->getCallback()Landroid/graphics/drawable/Drawable$Callback;

    move-result-object v2

    instance-of v2, v2, Landroid/view/View;

    if-eqz v2, :cond_3e

    .line 28
    invoke-virtual {p0}, Le/e/a/RoundSeek308;->getCallback()Landroid/graphics/drawable/Drawable$Callback;

    move-result-object v2

    check-cast v2, Landroid/view/View;

    invoke-static {v2}, Le/e/a/ExpressiveMotion264;->startEnabled(Landroid/view/View;)Z

    move-result v2

    if-eqz v2, :cond_3e

    invoke-virtual {p0}, Le/e/a/RoundSeek308;->isVisible()Z

    move-result v2

    if-eqz v2, :cond_3e

    .line 27
    const/4 v1, 0x1

    goto :goto_3f

    :cond_3e
    nop

    .line 29
    :goto_3f
    if-eqz v1, :cond_4c

    iget-object v2, p0, Le/e/a/RoundSeek308;->motion:Le/e/a/PlayerMotion308;

    if-nez v2, :cond_4c

    new-instance v2, Le/e/a/PlayerMotion308;

    invoke-direct {v2, p0, v0}, Le/e/a/PlayerMotion308;-><init>(Landroid/graphics/drawable/Drawable;F)V

    iput-object v2, p0, Le/e/a/RoundSeek308;->motion:Le/e/a/PlayerMotion308;

    .line 30
    :cond_4c
    iget-object v0, p0, Le/e/a/RoundSeek308;->motion:Le/e/a/PlayerMotion308;

    if-eqz v0, :cond_56

    iget-object v0, p0, Le/e/a/RoundSeek308;->motion:Le/e/a/PlayerMotion308;

    int-to-float p1, p1

    invoke-virtual {v0, p1, v1}, Le/e/a/PlayerMotion308;->to(FZ)V

    .line 31
    :cond_56
    invoke-virtual {p0}, Le/e/a/RoundSeek308;->invalidateSelf()V

    return v5

    .line 19
    :cond_5a
    aget v6, p1, v2

    .line 20
    const v7, 0x101009e

    if-ne v6, v7, :cond_62

    const/4 v3, 0x1

    .line 21
    :cond_62
    const v7, 0x101009c

    if-eq v6, v7, :cond_6d

    const v7, 0x10100a7

    if-eq v6, v7, :cond_6d

    goto :goto_6e

    :cond_6d
    const/4 v4, 0x1

    .line 19
    :goto_6e
    add-int/lit8 v2, v2, 0x1

    goto :goto_6
.end method

.method public setAlpha(I)V
    .registers 3

    .line 48
    iget v0, p0, Le/e/a/RoundSeek308;->alpha:I

    if-eq v0, p1, :cond_9

    iput p1, p0, Le/e/a/RoundSeek308;->alpha:I

    invoke-virtual {p0}, Le/e/a/RoundSeek308;->invalidateSelf()V

    :cond_9
    return-void
.end method

.method public setColorFilter(Landroid/graphics/ColorFilter;)V
    .registers 3

    .line 50
    iget-object v0, p0, Le/e/a/RoundSeek308;->paint:Landroid/graphics/Paint;

    invoke-virtual {v0, p1}, Landroid/graphics/Paint;->setColorFilter(Landroid/graphics/ColorFilter;)Landroid/graphics/ColorFilter;

    invoke-virtual {p0}, Le/e/a/RoundSeek308;->invalidateSelf()V

    return-void
.end method

.method public setVisible(ZZ)Z
    .registers 3

    .line 35
    if-nez p1, :cond_5

    invoke-virtual {p0}, Le/e/a/RoundSeek308;->jumpToCurrentState()V

    .line 36
    :cond_5
    invoke-super {p0, p1, p2}, Landroid/graphics/drawable/Drawable;->setVisible(ZZ)Z

    move-result p1

    return p1
.end method
