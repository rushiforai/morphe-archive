.class final Le/e/a/TabSwipe310;
.super Ljava/lang/Object;


# instance fields
.field private final body:Landroid/view/View;

.field private final from:Landroid/graphics/Rect;

.field private fromLine:Landroid/view/View;

.field private initialX:F

.field private lastX:F

.field private marker:Landroid/graphics/drawable/GradientDrawable;

.field private moving:Z

.field private originalAlpha:F

.field private strip:Landroid/widget/LinearLayout;

.field private final to:Landroid/graphics/Rect;

.field private toLine:Landroid/view/View;

.field private toTab:Le/e/a/SavedTabs227$Tab;


# direct methods
.method private constructor <init>(Le/e/a/TabPager233$Drag;)V
    .registers 3

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    new-instance v0, Landroid/graphics/Rect;

    invoke-direct {v0}, Landroid/graphics/Rect;-><init>()V

    iput-object v0, p0, Le/e/a/TabSwipe310;->from:Landroid/graphics/Rect;

    new-instance v0, Landroid/graphics/Rect;

    invoke-direct {v0}, Landroid/graphics/Rect;-><init>()V

    iput-object v0, p0, Le/e/a/TabSwipe310;->to:Landroid/graphics/Rect;

    iget-object p1, p1, Le/e/a/TabPager233$Drag;->body:Landroid/view/View;

    iput-object p1, p0, Le/e/a/TabSwipe310;->body:Landroid/view/View;

    return-void
.end method

.method static beforeSelect(Le/e/a/TabPager233$Drag;)V
    .registers 1

    iget-object p0, p0, Le/e/a/TabPager233$Drag;->feedback310:Le/e/a/TabSwipe310;

    if-eqz p0, :cond_7

    invoke-direct {p0}, Le/e/a/TabSwipe310;->resetBody()V

    :cond_7
    return-void
.end method

.method static begin(Le/e/a/TabPager233$Drag;Z)V
    .registers 3

    new-instance v0, Le/e/a/TabSwipe310;

    invoke-direct {v0, p0}, Le/e/a/TabSwipe310;-><init>(Le/e/a/TabPager233$Drag;)V

    iput-object v0, p0, Le/e/a/TabPager233$Drag;->feedback310:Le/e/a/TabSwipe310;

    if-eqz p1, :cond_16

    iget-object p0, v0, Le/e/a/TabSwipe310;->body:Landroid/view/View;

    invoke-virtual {p0}, Landroid/view/View;->getTranslationX()F

    move-result p0

    iput p0, v0, Le/e/a/TabSwipe310;->lastX:F

    iput p0, v0, Le/e/a/TabSwipe310;->initialX:F

    const/4 p0, 0x1

    iput-boolean p0, v0, Le/e/a/TabSwipe310;->moving:Z

    :cond_16
    return-void
.end method

.method static canLive(Le/e/a/TabPager233$Drag;)Z
    .registers 2

    iget-object v0, p0, Le/e/a/TabPager233$Drag;->origin:Le/e/a/SavedTabs227$Tab;

    invoke-static {v0}, Le/e/a/TabSwipe310;->video(Le/e/a/SavedTabs227$Tab;)Z

    move-result v0

    if-eqz v0, :cond_3a

    iget-object v0, p0, Le/e/a/TabPager233$Drag;->body:Landroid/view/View;

    if-eqz v0, :cond_3a

    iget-object v0, p0, Le/e/a/TabPager233$Drag;->body:Landroid/view/View;

    invoke-virtual {v0}, Landroid/view/View;->isShown()Z

    move-result v0

    if-eqz v0, :cond_3a

    iget-object v0, p0, Le/e/a/TabPager233$Drag;->body:Landroid/view/View;

    invoke-virtual {v0}, Landroid/view/View;->isAttachedToWindow()Z

    move-result v0

    if-eqz v0, :cond_3a

    iget-object v0, p0, Le/e/a/TabPager233$Drag;->body:Landroid/view/View;

    invoke-virtual {v0}, Landroid/view/View;->getWidth()I

    move-result v0

    if-lez v0, :cond_3a

    iget-object v0, p0, Le/e/a/TabPager233$Drag;->body:Landroid/view/View;

    invoke-virtual {v0}, Landroid/view/View;->getHeight()I

    move-result v0

    if-lez v0, :cond_3a

    iget-object v0, p0, Le/e/a/TabPager233$Drag;->body:Landroid/view/View;

    iget-object p0, p0, Le/e/a/TabPager233$Drag;->host:Le/e/a/MultiTabs227$Host;

    iget-object p0, p0, Le/e/a/MultiTabs227$Host;->a:Landroid/app/Activity;

    invoke-static {p0}, Le/e/a/VideoTabInlineController248;->swipeBody(Landroid/app/Activity;)Landroid/view/View;

    move-result-object p0

    if-ne v0, p0, :cond_3a

    const/4 p0, 0x1

    return p0

    :cond_3a
    const/4 p0, 0x0

    return p0
.end method

.method private clearMarker()V
    .registers 3

    iget-object v0, p0, Le/e/a/TabSwipe310;->strip:Landroid/widget/LinearLayout;

    if-eqz v0, :cond_11

    iget-object v1, p0, Le/e/a/TabSwipe310;->marker:Landroid/graphics/drawable/GradientDrawable;

    if-eqz v1, :cond_11

    invoke-virtual {v0}, Landroid/widget/LinearLayout;->getOverlay()Landroid/view/ViewGroupOverlay;

    move-result-object v0

    iget-object v1, p0, Le/e/a/TabSwipe310;->marker:Landroid/graphics/drawable/GradientDrawable;

    invoke-virtual {v0, v1}, Landroid/view/ViewGroupOverlay;->remove(Landroid/graphics/drawable/Drawable;)V

    :cond_11
    iget-object v0, p0, Le/e/a/TabSwipe310;->fromLine:Landroid/view/View;

    if-eqz v0, :cond_25

    invoke-virtual {v0}, Landroid/view/View;->getAlpha()F

    move-result v0

    const/4 v1, 0x0

    cmpl-float v0, v0, v1

    if-nez v0, :cond_25

    iget-object v0, p0, Le/e/a/TabSwipe310;->fromLine:Landroid/view/View;

    iget v1, p0, Le/e/a/TabSwipe310;->originalAlpha:F

    invoke-virtual {v0, v1}, Landroid/view/View;->setAlpha(F)V

    :cond_25
    const/4 v0, 0x0

    iput-object v0, p0, Le/e/a/TabSwipe310;->strip:Landroid/widget/LinearLayout;

    iput-object v0, p0, Le/e/a/TabSwipe310;->marker:Landroid/graphics/drawable/GradientDrawable;

    iput-object v0, p0, Le/e/a/TabSwipe310;->toLine:Landroid/view/View;

    iput-object v0, p0, Le/e/a/TabSwipe310;->fromLine:Landroid/view/View;

    iput-object v0, p0, Le/e/a/TabSwipe310;->toTab:Le/e/a/SavedTabs227$Tab;

    return-void
.end method

.method static end(Le/e/a/TabPager233$Drag;)V
    .registers 3

    iget-object v0, p0, Le/e/a/TabPager233$Drag;->feedback310:Le/e/a/TabSwipe310;

    const/4 v1, 0x0

    iput-object v1, p0, Le/e/a/TabPager233$Drag;->feedback310:Le/e/a/TabSwipe310;

    if-eqz v0, :cond_d

    invoke-direct {v0}, Le/e/a/TabSwipe310;->resetBody()V

    invoke-direct {v0}, Le/e/a/TabSwipe310;->clearMarker()V

    :cond_d
    return-void
.end method

.method static frame(Le/e/a/TabPager233$Drag;F)V
    .registers 9

    iget-object v0, p0, Le/e/a/TabPager233$Drag;->feedback310:Le/e/a/TabSwipe310;

    if-eqz v0, :cond_13c

    iget-boolean v1, v0, Le/e/a/TabSwipe310;->moving:Z

    if-eqz v1, :cond_12

    iget v1, v0, Le/e/a/TabSwipe310;->initialX:F

    add-float/2addr v1, p1

    iput v1, v0, Le/e/a/TabSwipe310;->lastX:F

    iget-object v2, v0, Le/e/a/TabSwipe310;->body:Landroid/view/View;

    invoke-virtual {v2, v1}, Landroid/view/View;->setTranslationX(F)V

    :cond_12
    iget-object v1, p0, Le/e/a/TabPager233$Drag;->host:Le/e/a/MultiTabs227$Host;

    iget-object v1, v1, Le/e/a/MultiTabs227$Host;->strip:Landroid/widget/LinearLayout;

    iget-object v2, v0, Le/e/a/TabSwipe310;->strip:Landroid/widget/LinearLayout;

    if-ne v2, v1, :cond_20

    iget-object v2, v0, Le/e/a/TabSwipe310;->toTab:Le/e/a/SavedTabs227$Tab;

    iget-object v3, p0, Le/e/a/TabPager233$Drag;->target:Le/e/a/SavedTabs227$Tab;

    if-eq v2, v3, :cond_ec

    :cond_20
    invoke-direct {v0}, Le/e/a/TabSwipe310;->clearMarker()V

    iget-object v2, p0, Le/e/a/TabPager233$Drag;->target:Le/e/a/SavedTabs227$Tab;

    iput-object v2, v0, Le/e/a/TabSwipe310;->toTab:Le/e/a/SavedTabs227$Tab;

    iput-object v1, v0, Le/e/a/TabSwipe310;->strip:Landroid/widget/LinearLayout;

    if-eqz v1, :cond_ec

    invoke-virtual {v1}, Landroid/widget/LinearLayout;->isShown()Z

    move-result v2

    if-eqz v2, :cond_ec

    iget-object v2, p0, Le/e/a/TabPager233$Drag;->target:Le/e/a/SavedTabs227$Tab;

    if-eqz v2, :cond_ec

    iget-object v2, p0, Le/e/a/TabPager233$Drag;->origin:Le/e/a/SavedTabs227$Tab;

    iget-object v2, v2, Le/e/a/SavedTabs227$Tab;->id:Ljava/lang/String;

    invoke-virtual {v1, v2}, Landroid/widget/LinearLayout;->findViewWithTag(Ljava/lang/Object;)Landroid/view/View;

    move-result-object v2

    iget-object v3, p0, Le/e/a/TabPager233$Drag;->target:Le/e/a/SavedTabs227$Tab;

    iget-object v3, v3, Le/e/a/SavedTabs227$Tab;->id:Ljava/lang/String;

    invoke-virtual {v1, v3}, Landroid/widget/LinearLayout;->findViewWithTag(Ljava/lang/Object;)Landroid/view/View;

    move-result-object v3

    if-eqz v2, :cond_ec

    if-eqz v3, :cond_ec

    const-string v4, "tab-underline"

    invoke-virtual {v2, v4}, Landroid/view/View;->findViewWithTag(Ljava/lang/Object;)Landroid/view/View;

    move-result-object v2

    invoke-virtual {v3, v4}, Landroid/view/View;->findViewWithTag(Ljava/lang/Object;)Landroid/view/View;

    move-result-object v3

    if-eqz v2, :cond_ec

    if-eqz v3, :cond_ec

    invoke-virtual {v2}, Landroid/view/View;->getWidth()I

    move-result v4

    if-lez v4, :cond_ec

    invoke-virtual {v3}, Landroid/view/View;->getWidth()I

    move-result v4

    if-lez v4, :cond_ec

    invoke-virtual {v2}, Landroid/view/View;->getHeight()I

    move-result v4

    if-lez v4, :cond_ec

    invoke-virtual {v3}, Landroid/view/View;->getHeight()I

    move-result v4

    if-lez v4, :cond_ec

    iput-object v2, v0, Le/e/a/TabSwipe310;->fromLine:Landroid/view/View;

    iput-object v3, v0, Le/e/a/TabSwipe310;->toLine:Landroid/view/View;

    invoke-virtual {v2}, Landroid/view/View;->getAlpha()F

    move-result v4

    iput v4, v0, Le/e/a/TabSwipe310;->originalAlpha:F

    iget-object v4, v0, Le/e/a/TabSwipe310;->from:Landroid/graphics/Rect;

    invoke-virtual {v2, v4}, Landroid/view/View;->getDrawingRect(Landroid/graphics/Rect;)V

    iget-object v4, v0, Le/e/a/TabSwipe310;->from:Landroid/graphics/Rect;

    invoke-virtual {v1, v2, v4}, Landroid/widget/LinearLayout;->offsetDescendantRectToMyCoords(Landroid/view/View;Landroid/graphics/Rect;)V

    iget-object v4, v0, Le/e/a/TabSwipe310;->to:Landroid/graphics/Rect;

    invoke-virtual {v3, v4}, Landroid/view/View;->getDrawingRect(Landroid/graphics/Rect;)V

    iget-object v4, v0, Le/e/a/TabSwipe310;->to:Landroid/graphics/Rect;

    invoke-virtual {v1, v3, v4}, Landroid/widget/LinearLayout;->offsetDescendantRectToMyCoords(Landroid/view/View;Landroid/graphics/Rect;)V

    invoke-virtual {v1}, Landroid/widget/LinearLayout;->getResources()Landroid/content/res/Resources;

    move-result-object v3

    invoke-virtual {v3}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    move-result-object v3

    iget v3, v3, Landroid/util/DisplayMetrics;->density:F

    const/high16 v4, 0x40c00000    # 6.0f

    mul-float v3, v3, v4

    invoke-static {v3}, Ljava/lang/Math;->round(F)I

    move-result v3

    iget-object v4, v0, Le/e/a/TabSwipe310;->from:Landroid/graphics/Rect;

    invoke-virtual {v4}, Landroid/graphics/Rect;->width()I

    move-result v5

    div-int/lit8 v5, v5, 0x3

    invoke-static {v3, v5}, Ljava/lang/Math;->min(II)I

    move-result v5

    const/4 v6, 0x0

    invoke-virtual {v4, v5, v6}, Landroid/graphics/Rect;->inset(II)V

    iget-object v4, v0, Le/e/a/TabSwipe310;->to:Landroid/graphics/Rect;

    invoke-virtual {v4}, Landroid/graphics/Rect;->width()I

    move-result v5

    div-int/lit8 v5, v5, 0x3

    invoke-static {v3, v5}, Ljava/lang/Math;->min(II)I

    move-result v3

    invoke-virtual {v4, v3, v6}, Landroid/graphics/Rect;->inset(II)V

    new-instance v3, Landroid/graphics/drawable/GradientDrawable;

    invoke-direct {v3}, Landroid/graphics/drawable/GradientDrawable;-><init>()V

    iput-object v3, v0, Le/e/a/TabSwipe310;->marker:Landroid/graphics/drawable/GradientDrawable;

    invoke-virtual {v1}, Landroid/widget/LinearLayout;->getContext()Landroid/content/Context;

    move-result-object v4

    invoke-static {v4}, Le/e/a/UiDialogs;->accent(Landroid/content/Context;)I

    move-result v4

    invoke-virtual {v3, v4}, Landroid/graphics/drawable/GradientDrawable;->setColor(I)V

    iget-object v3, v0, Le/e/a/TabSwipe310;->marker:Landroid/graphics/drawable/GradientDrawable;

    iget-object v4, v0, Le/e/a/TabSwipe310;->from:Landroid/graphics/Rect;

    invoke-virtual {v4}, Landroid/graphics/Rect;->height()I

    move-result v4

    int-to-float v4, v4

    const/high16 v5, 0x40000000    # 2.0f

    div-float/2addr v4, v5

    invoke-virtual {v3, v4}, Landroid/graphics/drawable/GradientDrawable;->setCornerRadius(F)V

    invoke-virtual {v1}, Landroid/widget/LinearLayout;->getOverlay()Landroid/view/ViewGroupOverlay;

    move-result-object v1

    iget-object v3, v0, Le/e/a/TabSwipe310;->marker:Landroid/graphics/drawable/GradientDrawable;

    invoke-virtual {v1, v3}, Landroid/view/ViewGroupOverlay;->add(Landroid/graphics/drawable/Drawable;)V

    const/4 v1, 0x0

    invoke-virtual {v2, v1}, Landroid/view/View;->setAlpha(F)V

    :cond_ec
    iget-object v1, v0, Le/e/a/TabSwipe310;->marker:Landroid/graphics/drawable/GradientDrawable;

    if-eqz v1, :cond_13c

    invoke-static {p1}, Ljava/lang/Math;->abs(F)F

    move-result p1

    iget-object p0, p0, Le/e/a/TabPager233$Drag;->body:Landroid/view/View;

    invoke-virtual {p0}, Landroid/view/View;->getWidth()I

    move-result p0

    const/4 v1, 0x1

    invoke-static {v1, p0}, Ljava/lang/Math;->max(II)I

    move-result p0

    int-to-float p0, p0

    div-float/2addr p1, p0

    const/high16 p0, 0x3f800000    # 1.0f

    invoke-static {p0, p1}, Ljava/lang/Math;->min(FF)F

    move-result p0

    iget-object p1, v0, Le/e/a/TabSwipe310;->marker:Landroid/graphics/drawable/GradientDrawable;

    iget-object v1, v0, Le/e/a/TabSwipe310;->from:Landroid/graphics/Rect;

    iget v1, v1, Landroid/graphics/Rect;->left:I

    iget-object v2, v0, Le/e/a/TabSwipe310;->to:Landroid/graphics/Rect;

    iget v2, v2, Landroid/graphics/Rect;->left:I

    invoke-static {v1, v2, p0}, Le/e/a/TabSwipe310;->mix(IIF)I

    move-result v1

    iget-object v2, v0, Le/e/a/TabSwipe310;->from:Landroid/graphics/Rect;

    iget v2, v2, Landroid/graphics/Rect;->top:I

    iget-object v3, v0, Le/e/a/TabSwipe310;->to:Landroid/graphics/Rect;

    iget v3, v3, Landroid/graphics/Rect;->top:I

    invoke-static {v2, v3, p0}, Le/e/a/TabSwipe310;->mix(IIF)I

    move-result v2

    iget-object v3, v0, Le/e/a/TabSwipe310;->from:Landroid/graphics/Rect;

    iget v3, v3, Landroid/graphics/Rect;->right:I

    iget-object v4, v0, Le/e/a/TabSwipe310;->to:Landroid/graphics/Rect;

    iget v4, v4, Landroid/graphics/Rect;->right:I

    invoke-static {v3, v4, p0}, Le/e/a/TabSwipe310;->mix(IIF)I

    move-result v3

    iget-object v4, v0, Le/e/a/TabSwipe310;->from:Landroid/graphics/Rect;

    iget v4, v4, Landroid/graphics/Rect;->bottom:I

    iget-object v0, v0, Le/e/a/TabSwipe310;->to:Landroid/graphics/Rect;

    iget v0, v0, Landroid/graphics/Rect;->bottom:I

    invoke-static {v4, v0, p0}, Le/e/a/TabSwipe310;->mix(IIF)I

    move-result p0

    invoke-virtual {p1, v1, v2, v3, p0}, Landroid/graphics/drawable/GradientDrawable;->setBounds(IIII)V

    :cond_13c
    return-void
.end method

.method static info(Le/e/a/SavedTabs227$Tab;)Z
    .registers 2

    invoke-static {p0}, Le/e/a/TabSwipe310;->route(Le/e/a/SavedTabs227$Tab;)Le/e/a/VideoTabHistory248$Entry;

    move-result-object p0

    if-eqz p0, :cond_c

    iget p0, p0, Le/e/a/VideoTabHistory248$Entry;->page:I

    const/4 v0, 0x1

    if-ne p0, v0, :cond_c

    return v0

    :cond_c
    const/4 p0, 0x0

    return p0
.end method

.method static label(Le/e/a/SavedTabs227$Tab;)Ljava/lang/String;
    .registers 4

    const-string v0, ""

    if-nez p0, :cond_5

    return-object v0

    :cond_5
    invoke-static {p0}, Le/e/a/TabSwipe310;->route(Le/e/a/SavedTabs227$Tab;)Le/e/a/VideoTabHistory248$Entry;

    move-result-object v1

    if-eqz v1, :cond_1a

    iget-object v2, v1, Le/e/a/VideoTabHistory248$Entry;->title:Ljava/lang/String;

    if-eqz v2, :cond_1a

    iget-object v2, v1, Le/e/a/VideoTabHistory248$Entry;->title:Ljava/lang/String;

    invoke-virtual {v2}, Ljava/lang/String;->isEmpty()Z

    move-result v2

    if-nez v2, :cond_1a

    iget-object p0, v1, Le/e/a/VideoTabHistory248$Entry;->title:Ljava/lang/String;

    return-object p0

    :cond_1a
    iget-object v2, p0, Le/e/a/SavedTabs227$Tab;->label:Ljava/lang/String;

    if-eqz v2, :cond_29

    iget-object v2, p0, Le/e/a/SavedTabs227$Tab;->label:Ljava/lang/String;

    invoke-virtual {v2}, Ljava/lang/String;->isEmpty()Z

    move-result v2

    if-nez v2, :cond_29

    iget-object p0, p0, Le/e/a/SavedTabs227$Tab;->label:Ljava/lang/String;

    return-object p0

    :cond_29
    if-nez v1, :cond_2c

    return-object v0

    :cond_2c
    iget-object p0, v1, Le/e/a/VideoTabHistory248$Entry;->videoId:Ljava/lang/String;

    return-object p0
.end method

.method private static mix(IIF)I
    .registers 3

    sub-int/2addr p1, p0

    int-to-float p1, p1

    mul-float p1, p1, p2

    invoke-static {p1}, Ljava/lang/Math;->round(F)I

    move-result p1

    add-int/2addr p0, p1

    return p0
.end method

.method private resetBody()V
    .registers 3

    iget-boolean v0, p0, Le/e/a/TabSwipe310;->moving:Z

    if-eqz v0, :cond_17

    iget-object v0, p0, Le/e/a/TabSwipe310;->body:Landroid/view/View;

    invoke-virtual {v0}, Landroid/view/View;->getTranslationX()F

    move-result v0

    iget v1, p0, Le/e/a/TabSwipe310;->lastX:F

    cmpl-float v0, v0, v1

    if-nez v0, :cond_17

    iget-object v0, p0, Le/e/a/TabSwipe310;->body:Landroid/view/View;

    iget v1, p0, Le/e/a/TabSwipe310;->initialX:F

    invoke-virtual {v0, v1}, Landroid/view/View;->setTranslationX(F)V

    :cond_17
    const/4 v0, 0x0

    iput-boolean v0, p0, Le/e/a/TabSwipe310;->moving:Z

    return-void
.end method

.method static route(Le/e/a/SavedTabs227$Tab;)Le/e/a/VideoTabHistory248$Entry;
    .registers 2

    invoke-static {p0}, Le/e/a/TabSwipe310;->video(Le/e/a/SavedTabs227$Tab;)Z

    move-result v0

    if-eqz v0, :cond_11

    iget-object v0, p0, Le/e/a/SavedTabs227$Tab;->videoHistory248:Le/e/a/VideoTabHistory248;

    if-eqz v0, :cond_11

    iget-object p0, p0, Le/e/a/SavedTabs227$Tab;->videoHistory248:Le/e/a/VideoTabHistory248;

    invoke-virtual {p0}, Le/e/a/VideoTabHistory248;->current()Le/e/a/VideoTabHistory248$Entry;

    move-result-object p0

    return-object p0

    :cond_11
    const/4 p0, 0x0

    return-object p0
.end method

.method static sameRoute(Le/e/a/VideoTabHistory248$Entry;Le/e/a/VideoTabHistory248$Entry;)Z
    .registers 6

    const/4 v0, 0x1

    const/4 v1, 0x0

    if-nez p0, :cond_8

    if-nez p1, :cond_7

    return v0

    :cond_7
    return v1

    :cond_8
    if-eqz p1, :cond_1b

    iget v2, p0, Le/e/a/VideoTabHistory248$Entry;->page:I

    iget v3, p1, Le/e/a/VideoTabHistory248$Entry;->page:I

    if-ne v2, v3, :cond_1b

    iget-object p0, p0, Le/e/a/VideoTabHistory248$Entry;->videoId:Ljava/lang/String;

    iget-object p1, p1, Le/e/a/VideoTabHistory248$Entry;->videoId:Ljava/lang/String;

    invoke-static {p0, p1}, Ljava/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    move-result p0

    if-eqz p0, :cond_1b

    return v0

    :cond_1b
    return v1
.end method

.method static settle(Le/e/a/TabPager233$Drag;F)J
    .registers 5

    iget v0, p0, Le/e/a/TabPager233$Drag;->dx:F

    sub-float/2addr p1, v0

    iget v0, p0, Le/e/a/TabPager233$Drag;->releasePx310:F

    const/high16 v1, 0x43340000    # 180.0f

    invoke-static {p1}, Ljava/lang/Math;->abs(F)F

    move-result v2

    mul-float v2, v2, v1

    iget-object p0, p0, Le/e/a/TabPager233$Drag;->body:Landroid/view/View;

    invoke-virtual {p0}, Landroid/view/View;->getWidth()I

    move-result p0

    const/4 v1, 0x1

    invoke-static {v1, p0}, Ljava/lang/Math;->max(II)I

    move-result p0

    int-to-float p0, p0

    div-float/2addr v2, p0

    mul-float p0, v0, p1

    const/4 v1, 0x0

    cmpl-float p0, p0, v1

    if-lez p0, :cond_2e

    div-float/2addr p1, v0

    invoke-static {p1}, Ljava/lang/Math;->abs(F)F

    move-result p0

    const/high16 p1, 0x447a0000    # 1000.0f

    mul-float p0, p0, p1

    invoke-static {v2, p0}, Ljava/lang/Math;->min(FF)F

    move-result v2

    :cond_2e
    const/16 p0, 0x5a

    invoke-static {v2}, Ljava/lang/Math;->round(F)I

    move-result p1

    invoke-static {p0, p1}, Ljava/lang/Math;->max(II)I

    move-result p0

    const/16 p1, 0xdc

    invoke-static {p1, p0}, Ljava/lang/Math;->min(II)I

    move-result p0

    int-to-long p0, p0

    return-wide p0
.end method

.method static video(Le/e/a/SavedTabs227$Tab;)Z
    .registers 2

    if-eqz p0, :cond_e

    const-string v0, "video"

    iget-object p0, p0, Le/e/a/SavedTabs227$Tab;->screen:Ljava/lang/String;

    invoke-virtual {v0, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result p0

    if-eqz p0, :cond_e

    const/4 p0, 0x1

    return p0

    :cond_e
    const/4 p0, 0x0

    return p0
.end method
