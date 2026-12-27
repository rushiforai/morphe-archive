.class public final Le/e/a/LoadingMotion314;
.super Landroid/graphics/drawable/Drawable;
.source "LoadingMotion314.java"

# interfaces
.implements Landroid/graphics/drawable/Animatable;
.implements Landroid/animation/ValueAnimator$AnimatorUpdateListener;
.implements Landroid/view/View$OnAttachStateChangeListener;
.implements Landroid/view/ViewTreeObserver$OnGlobalLayoutListener;
.implements Landroid/text/TextWatcher;
.implements Ljava/lang/Runnable;


# instance fields
.field private alpha:I

.field private final color:I

.field private frozen:Z

.field private final ink:Landroid/graphics/Paint;

.field private loadingText:Ljava/lang/CharSequence;

.field private motion:Landroid/animation/ValueAnimator;

.field private nextGateCheck:J

.field private observer:Landroid/view/ViewTreeObserver;

.field private final owner:Landroid/view/View;

.field private phase:F

.field private previous:[Landroid/graphics/drawable/Drawable;

.field private previousDescription:Ljava/lang/CharSequence;

.field private requested:Z

.field private final size:I

.field private textOwned:Z

.field private tried:Z


# direct methods
.method private constructor <init>(Landroid/view/View;II)V
    .registers 6

    .line 40
    invoke-direct {p0}, Landroid/graphics/drawable/Drawable;-><init>()V

    .line 30
    new-instance v0, Landroid/graphics/Paint;

    const/4 v1, 0x1

    invoke-direct {v0, v1}, Landroid/graphics/Paint;-><init>(I)V

    iput-object v0, p0, Le/e/a/LoadingMotion314;->ink:Landroid/graphics/Paint;

    .line 31
    const/16 v0, 0xff

    iput v0, p0, Le/e/a/LoadingMotion314;->alpha:I

    .line 41
    iput-object p1, p0, Le/e/a/LoadingMotion314;->owner:Landroid/view/View;

    .line 42
    iput p2, p0, Le/e/a/LoadingMotion314;->color:I

    .line 43
    invoke-virtual {p1}, Landroid/view/View;->getResources()Landroid/content/res/Resources;

    move-result-object p1

    invoke-virtual {p1}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    move-result-object p1

    iget p1, p1, Landroid/util/DisplayMetrics;->density:F

    int-to-float p2, p3

    mul-float/2addr p1, p2

    invoke-static {p1}, Ljava/lang/Math;->round(F)I

    move-result p1

    invoke-static {v1, p1}, Ljava/lang/Math;->max(II)I

    move-result p1

    iput p1, p0, Le/e/a/LoadingMotion314;->size:I

    .line 44
    return-void
.end method

.method public static activity(Landroid/app/Activity;)V
    .registers 2

    .line 89
    if-eqz p0, :cond_c

    const v0, 0x1020002

    invoke-virtual {p0, v0}, Landroid/app/Activity;->findViewById(I)Landroid/view/View;

    move-result-object p0

    invoke-static {p0}, Le/e/a/LoadingMotion314;->nativeTree(Landroid/view/View;)V

    :cond_c
    return-void
.end method

.method private static attachLabel(Landroid/widget/TextView;Z)Le/e/a/LoadingMotion314;
    .registers 10

    .line 135
    const/4 v0, 0x0

    if-nez p0, :cond_4

    return-object v0

    .line 136
    :cond_4
    invoke-virtual {p0}, Landroid/widget/TextView;->getCompoundDrawablesRelative()[Landroid/graphics/drawable/Drawable;

    move-result-object v1

    .line 137
    array-length v2, v1

    const/4 v3, 0x0

    move v4, v3

    :goto_b
    if-lt v4, v2, :cond_74

    .line 140
    invoke-virtual {p0}, Landroid/widget/TextView;->getText()Ljava/lang/CharSequence;

    move-result-object v2

    .line 141
    if-eqz v2, :cond_73

    invoke-interface {v2}, Ljava/lang/CharSequence;->length()I

    move-result v4

    if-eqz v4, :cond_73

    .line 142
    new-instance v4, Le/e/a/LoadingMotion314;

    invoke-virtual {p0}, Landroid/widget/TextView;->getContext()Landroid/content/Context;

    move-result-object v5

    invoke-static {v5}, Le/e/a/ThemeChoice;->accent(Landroid/content/Context;)I

    move-result v5

    if-eqz p1, :cond_28

    const/16 v6, 0x28

    goto :goto_2a

    :cond_28
    const/16 v6, 0x16

    :goto_2a
    invoke-direct {v4, p0, v5, v6}, Le/e/a/LoadingMotion314;-><init>(Landroid/view/View;II)V

    .line 143
    iput-object v1, v4, Le/e/a/LoadingMotion314;->previous:[Landroid/graphics/drawable/Drawable;

    .line 144
    iput-object v2, v4, Le/e/a/LoadingMotion314;->loadingText:Ljava/lang/CharSequence;

    .line 145
    invoke-virtual {p0}, Landroid/widget/TextView;->getContentDescription()Ljava/lang/CharSequence;

    move-result-object v5

    iput-object v5, v4, Le/e/a/LoadingMotion314;->previousDescription:Ljava/lang/CharSequence;

    .line 146
    const/4 v5, 0x1

    iput-boolean v5, v4, Le/e/a/LoadingMotion314;->textOwned:Z

    .line 147
    iput-boolean v5, v4, Le/e/a/LoadingMotion314;->requested:Z

    .line 148
    iget v6, v4, Le/e/a/LoadingMotion314;->size:I

    iget v7, v4, Le/e/a/LoadingMotion314;->size:I

    invoke-virtual {v4, v3, v3, v6, v7}, Le/e/a/LoadingMotion314;->setBounds(IIII)V

    .line 150
    if-eqz p1, :cond_51

    .line 151
    :try_start_45
    invoke-virtual {p0, v2}, Landroid/widget/TextView;->setContentDescription(Ljava/lang/CharSequence;)V

    .line 152
    const-string v1, ""

    invoke-virtual {p0, v1}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 153
    invoke-virtual {p0, v0, v4, v0, v0}, Landroid/widget/TextView;->setCompoundDrawablesRelative(Landroid/graphics/drawable/Drawable;Landroid/graphics/drawable/Drawable;Landroid/graphics/drawable/Drawable;Landroid/graphics/drawable/Drawable;)V

    .line 154
    goto :goto_5c

    .line 157
    :cond_51
    aget-object v3, v1, v5

    const/4 v5, 0x2

    aget-object v5, v1, v5

    const/4 v6, 0x3

    aget-object v1, v1, v6

    invoke-virtual {p0, v4, v3, v5, v1}, Landroid/widget/TextView;->setCompoundDrawablesRelative(Landroid/graphics/drawable/Drawable;Landroid/graphics/drawable/Drawable;Landroid/graphics/drawable/Drawable;Landroid/graphics/drawable/Drawable;)V

    .line 159
    :goto_5c
    invoke-virtual {p0, v4}, Landroid/widget/TextView;->addTextChangedListener(Landroid/text/TextWatcher;)V

    .line 160
    invoke-direct {v4}, Le/e/a/LoadingMotion314;->watch()V

    .line 161
    invoke-direct {v4}, Le/e/a/LoadingMotion314;->reconcile()V
    :try_end_65
    .catch Ljava/lang/RuntimeException; {:try_start_45 .. :try_end_65} :catch_66

    .line 162
    return-object v4

    .line 163
    :catch_66
    move-exception v1

    .line 164
    invoke-direct {v4}, Le/e/a/LoadingMotion314;->clearLabel()V

    .line 165
    invoke-virtual {p0, v4}, Landroid/widget/TextView;->removeTextChangedListener(Landroid/text/TextWatcher;)V

    .line 166
    if-eqz p1, :cond_72

    invoke-virtual {p0, v2}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 167
    :cond_72
    return-object v0

    .line 141
    :cond_73
    return-object v0

    .line 137
    :cond_74
    aget-object v5, v1, v4

    .line 138
    instance-of v6, v5, Le/e/a/LoadingMotion314;

    if-eqz v6, :cond_7d

    check-cast v5, Le/e/a/LoadingMotion314;

    return-object v5

    .line 137
    :cond_7d
    add-int/lit8 v4, v4, 0x1

    goto :goto_b
.end method

.method public static body(Landroid/widget/TextView;)V
    .registers 2

    .line 119
    const/4 v0, 0x1

    invoke-static {p0, v0}, Le/e/a/LoadingMotion314;->attachLabel(Landroid/widget/TextView;Z)Le/e/a/LoadingMotion314;

    return-void
.end method

.method public static centered(Landroid/widget/TextView;)Le/e/a/LoadingMotion314;
    .registers 2

    .line 133
    const/4 v0, 0x1

    invoke-static {p0, v0}, Le/e/a/LoadingMotion314;->attachLabel(Landroid/widget/TextView;Z)Le/e/a/LoadingMotion314;

    move-result-object p0

    return-object p0
.end method

.method public static circular(Landroid/widget/ProgressBar;)V
    .registers 3

    .line 92
    if-eqz p0, :cond_1c

    invoke-virtual {p0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    move-result-object v0

    const-class v1, Landroid/widget/ProgressBar;

    if-ne v0, v1, :cond_1c

    invoke-virtual {p0}, Landroid/widget/ProgressBar;->isIndeterminate()Z

    move-result v0

    if-eqz v0, :cond_1c

    .line 93
    invoke-virtual {p0}, Landroid/widget/ProgressBar;->getContext()Landroid/content/Context;

    move-result-object v0

    invoke-static {v0}, Le/e/a/ThemeChoice;->accent(Landroid/content/Context;)I

    move-result v0

    invoke-static {p0, v0}, Le/e/a/LoadingMotion314;->replace(Landroid/widget/ProgressBar;I)V

    .line 94
    return-void

    .line 92
    :cond_1c
    return-void
.end method

.method private clearLabel()V
    .registers 9

    .line 303
    iget-boolean v0, p0, Le/e/a/LoadingMotion314;->textOwned:Z

    if-nez v0, :cond_5

    return-void

    .line 304
    :cond_5
    const/4 v0, 0x0

    iput-boolean v0, p0, Le/e/a/LoadingMotion314;->textOwned:Z

    iput-boolean v0, p0, Le/e/a/LoadingMotion314;->requested:Z

    const/4 v1, 0x1

    invoke-direct {p0, v1}, Le/e/a/LoadingMotion314;->pause(Z)V

    invoke-direct {p0}, Le/e/a/LoadingMotion314;->unwatch()V

    .line 305
    iget-object v2, p0, Le/e/a/LoadingMotion314;->owner:Landroid/view/View;

    check-cast v2, Landroid/widget/TextView;

    .line 307
    invoke-virtual {v2}, Landroid/widget/TextView;->getCompoundDrawablesRelative()[Landroid/graphics/drawable/Drawable;

    move-result-object v3

    .line 308
    aget-object v4, v3, v0

    if-eq v4, p0, :cond_22

    aget-object v4, v3, v1

    if-eq v4, p0, :cond_22

    goto :goto_54

    .line 309
    :cond_22
    iget-object v4, p0, Le/e/a/LoadingMotion314;->previous:[Landroid/graphics/drawable/Drawable;

    if-eqz v4, :cond_3b

    iget-object v4, p0, Le/e/a/LoadingMotion314;->previous:[Landroid/graphics/drawable/Drawable;

    aget-object v0, v4, v0

    iget-object v4, p0, Le/e/a/LoadingMotion314;->previous:[Landroid/graphics/drawable/Drawable;

    aget-object v4, v4, v1

    iget-object v5, p0, Le/e/a/LoadingMotion314;->previous:[Landroid/graphics/drawable/Drawable;

    const/4 v6, 0x2

    aget-object v5, v5, v6

    iget-object v6, p0, Le/e/a/LoadingMotion314;->previous:[Landroid/graphics/drawable/Drawable;

    const/4 v7, 0x3

    aget-object v6, v6, v7

    invoke-virtual {v2, v0, v4, v5, v6}, Landroid/widget/TextView;->setCompoundDrawablesRelative(Landroid/graphics/drawable/Drawable;Landroid/graphics/drawable/Drawable;Landroid/graphics/drawable/Drawable;Landroid/graphics/drawable/Drawable;)V

    .line 310
    :cond_3b
    aget-object v0, v3, v1

    if-ne v0, p0, :cond_54

    iget-object v0, p0, Le/e/a/LoadingMotion314;->loadingText:Ljava/lang/CharSequence;

    if-eqz v0, :cond_54

    iget-object v0, p0, Le/e/a/LoadingMotion314;->loadingText:Ljava/lang/CharSequence;

    invoke-virtual {v2}, Landroid/widget/TextView;->getContentDescription()Ljava/lang/CharSequence;

    move-result-object v1

    invoke-virtual {v0, v1}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    move-result v0

    if-eqz v0, :cond_54

    iget-object v0, p0, Le/e/a/LoadingMotion314;->previousDescription:Ljava/lang/CharSequence;

    invoke-virtual {v2, v0}, Landroid/widget/TextView;->setContentDescription(Ljava/lang/CharSequence;)V

    .line 312
    :cond_54
    :goto_54
    const/4 v0, 0x0

    iput-object v0, p0, Le/e/a/LoadingMotion314;->previous:[Landroid/graphics/drawable/Drawable;

    iput-object v0, p0, Le/e/a/LoadingMotion314;->previousDescription:Ljava/lang/CharSequence;

    iput-object v0, p0, Le/e/a/LoadingMotion314;->loadingText:Ljava/lang/CharSequence;

    .line 313
    return-void
.end method

.method public static create(Landroid/content/Context;)Landroid/widget/ProgressBar;
    .registers 2

    .line 60
    invoke-static {p0}, Le/e/a/ThemeChoice;->accent(Landroid/content/Context;)I

    move-result v0

    invoke-static {p0, v0}, Le/e/a/LoadingMotion314;->create(Landroid/content/Context;I)Landroid/widget/ProgressBar;

    move-result-object p0

    return-object p0
.end method

.method public static create(Landroid/content/Context;I)Landroid/widget/ProgressBar;
    .registers 3

    .line 63
    new-instance v0, Landroid/widget/ProgressBar;

    invoke-direct {v0, p0}, Landroid/widget/ProgressBar;-><init>(Landroid/content/Context;)V

    .line 64
    const/4 p0, 0x1

    invoke-virtual {v0, p0}, Landroid/widget/ProgressBar;->setIndeterminate(Z)V

    .line 65
    invoke-static {v0, p1}, Le/e/a/LoadingMotion314;->replace(Landroid/widget/ProgressBar;I)V

    .line 66
    return-object v0
.end method

.method public static freeze(Landroid/widget/TextView;)V
    .registers 7

    .line 171
    if-nez p0, :cond_3

    return-void

    .line 172
    :cond_3
    invoke-virtual {p0}, Landroid/widget/TextView;->getCompoundDrawablesRelative()[Landroid/graphics/drawable/Drawable;

    move-result-object v0

    array-length v1, v0

    const/4 v2, 0x0

    move v3, v2

    :goto_a
    if-lt v3, v1, :cond_d

    .line 183
    return-void

    .line 172
    :cond_d
    aget-object v4, v0, v3

    .line 173
    instance-of v5, v4, Le/e/a/LoadingMotion314;

    if-eqz v5, :cond_2a

    .line 174
    check-cast v4, Le/e/a/LoadingMotion314;

    .line 175
    const/4 v5, 0x1

    iput-boolean v5, v4, Le/e/a/LoadingMotion314;->frozen:Z

    iput-boolean v2, v4, Le/e/a/LoadingMotion314;->requested:Z

    .line 176
    invoke-direct {v4, v2}, Le/e/a/LoadingMotion314;->pause(Z)V

    .line 177
    invoke-direct {v4}, Le/e/a/LoadingMotion314;->unwatch()V

    .line 178
    invoke-virtual {p0, v4}, Landroid/widget/TextView;->removeTextChangedListener(Landroid/text/TextWatcher;)V

    .line 179
    iput-boolean v2, v4, Le/e/a/LoadingMotion314;->textOwned:Z

    .line 180
    const/4 v5, 0x0

    iput-object v5, v4, Le/e/a/LoadingMotion314;->previous:[Landroid/graphics/drawable/Drawable;

    iput-object v5, v4, Le/e/a/LoadingMotion314;->previousDescription:Ljava/lang/CharSequence;

    .line 172
    :cond_2a
    add-int/lit8 v3, v3, 0x1

    goto :goto_a
.end method

.method public static glyph(Landroid/graphics/Canvas;Landroid/graphics/Paint;FFFF)V
    .registers 15

    .line 47
    const/4 v0, 0x0

    cmpl-float v1, p4, v0

    if-gtz v1, :cond_6

    return-void

    .line 48
    :cond_6
    const/high16 v1, 0x3f800000    # 1.0f

    invoke-static {v1, p5}, Ljava/lang/Math;->min(FF)F

    move-result p5

    invoke-static {v0, p5}, Ljava/lang/Math;->max(FF)F

    move-result p5

    .line 49
    invoke-static {}, Le/e/a/ExpressiveMotion264;->fastEffects()Landroid/view/animation/Interpolator;

    move-result-object v0

    const/high16 v2, 0x40000000    # 2.0f

    mul-float/2addr v2, p5

    sub-float/2addr v2, v1

    invoke-static {v2}, Ljava/lang/Math;->abs(F)F

    move-result v2

    sub-float/2addr v1, v2

    invoke-interface {v0, v1}, Landroid/view/animation/Interpolator;->getInterpolation(F)F

    move-result v0

    .line 50
    const v1, 0x3cf5c28f    # 0.03f

    mul-float/2addr v1, v0

    const v2, 0x3eae147b    # 0.34f

    sub-float/2addr v2, v1

    mul-float/2addr p4, v2

    .line 51
    invoke-static {p4, v0}, Le/e/a/RefreshMotion264;->corner(FF)F

    move-result v6

    .line 52
    invoke-virtual {p0}, Landroid/graphics/Canvas;->save()I

    move-result v0

    .line 53
    const/high16 v1, 0x42b40000    # 90.0f

    mul-float/2addr p5, v1

    invoke-virtual {p0, p5, p2, p3}, Landroid/graphics/Canvas;->rotate(FFF)V

    .line 54
    sget-object p5, Landroid/graphics/Paint$Style;->FILL:Landroid/graphics/Paint$Style;

    invoke-virtual {p1, p5}, Landroid/graphics/Paint;->setStyle(Landroid/graphics/Paint$Style;)V

    .line 55
    sub-float v2, p2, p4

    sub-float v3, p3, p4

    add-float v4, p2, p4

    add-float v5, p3, p4

    move v7, v6

    move-object v1, p0

    move-object v8, p1

    invoke-virtual/range {v1 .. v8}, Landroid/graphics/Canvas;->drawRoundRect(FFFFFFLandroid/graphics/Paint;)V

    .line 56
    invoke-virtual {v1, v0}, Landroid/graphics/Canvas;->restoreToCount(I)V

    .line 57
    return-void
.end method

.method public static label(Landroid/widget/TextView;)V
    .registers 2

    .line 120
    const/4 v0, 0x0

    invoke-static {p0, v0}, Le/e/a/LoadingMotion314;->attachLabel(Landroid/widget/TextView;Z)Le/e/a/LoadingMotion314;

    return-void
.end method

.method public static label(Landroid/widget/TextView;Z)V
    .registers 2

    .line 132
    invoke-static {p0, p1}, Le/e/a/LoadingMotion314;->attachLabel(Landroid/widget/TextView;Z)Le/e/a/LoadingMotion314;

    return-void
.end method

.method public static labelWhen(Landroid/widget/TextView;Z)V
    .registers 2

    .line 121
    if-eqz p1, :cond_6

    invoke-static {p0}, Le/e/a/LoadingMotion314;->label(Landroid/widget/TextView;)V

    goto :goto_9

    :cond_6
    invoke-static {p0}, Le/e/a/LoadingMotion314;->unlabel(Landroid/widget/TextView;)V

    :goto_9
    return-void
.end method

.method public static nativeRole(Landroid/view/View;)V
    .registers 3

    .line 71
    if-eqz p0, :cond_42

    invoke-virtual {p0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    move-result-object v0

    const-class v1, Landroid/widget/ProgressBar;

    if-ne v0, v1, :cond_42

    .line 72
    invoke-virtual {p0}, Landroid/view/View;->getId()I

    move-result v0

    .line 73
    const v1, 0x7f080160

    if-eq v0, v1, :cond_2d

    const v1, 0x7f080161

    if-eq v0, v1, :cond_2d

    const v1, 0x7f0800a5

    if-eq v0, v1, :cond_2d

    .line 74
    const v1, 0x7f0801d8

    if-eq v0, v1, :cond_2d

    const v1, 0x7f0800d2

    if-eq v0, v1, :cond_2d

    const v1, 0x7f080099

    if-eq v0, v1, :cond_2d

    return-void

    .line 75
    :cond_2d
    check-cast p0, Landroid/widget/ProgressBar;

    .line 76
    invoke-virtual {p0}, Landroid/widget/ProgressBar;->isIndeterminate()Z

    move-result v0

    if-nez v0, :cond_36

    return-void

    .line 77
    :cond_36
    invoke-virtual {p0}, Landroid/widget/ProgressBar;->getContext()Landroid/content/Context;

    move-result-object v0

    invoke-static {v0}, Le/e/a/ThemeChoice;->accent(Landroid/content/Context;)I

    move-result v0

    invoke-static {p0, v0}, Le/e/a/LoadingMotion314;->replace(Landroid/widget/ProgressBar;I)V

    .line 78
    return-void

    .line 71
    :cond_42
    return-void
.end method

.method public static nativeTree(Landroid/view/View;)V
    .registers 2

    .line 81
    if-nez p0, :cond_3

    return-void

    .line 82
    :cond_3
    const v0, 0x7f080160

    invoke-virtual {p0, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    move-result-object v0

    invoke-static {v0}, Le/e/a/LoadingMotion314;->nativeRole(Landroid/view/View;)V

    .line 83
    const v0, 0x7f080161

    invoke-virtual {p0, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    move-result-object v0

    invoke-static {v0}, Le/e/a/LoadingMotion314;->nativeRole(Landroid/view/View;)V

    .line 84
    const v0, 0x7f0800a5

    invoke-virtual {p0, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    move-result-object v0

    invoke-static {v0}, Le/e/a/LoadingMotion314;->nativeRole(Landroid/view/View;)V

    .line 85
    const v0, 0x7f0801d8

    invoke-virtual {p0, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    move-result-object v0

    invoke-static {v0}, Le/e/a/LoadingMotion314;->nativeRole(Landroid/view/View;)V

    .line 86
    const v0, 0x7f0800d2

    invoke-virtual {p0, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    move-result-object v0

    invoke-static {v0}, Le/e/a/LoadingMotion314;->nativeRole(Landroid/view/View;)V

    .line 87
    const v0, 0x7f080099

    invoke-virtual {p0, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    move-result-object p0

    invoke-static {p0}, Le/e/a/LoadingMotion314;->nativeRole(Landroid/view/View;)V

    .line 88
    return-void
.end method

.method private owns()Z
    .registers 4

    .line 205
    invoke-virtual {p0}, Le/e/a/LoadingMotion314;->getCallback()Landroid/graphics/drawable/Drawable$Callback;

    move-result-object v0

    iget-object v1, p0, Le/e/a/LoadingMotion314;->owner:Landroid/view/View;

    const/4 v2, 0x0

    if-eq v0, v1, :cond_a

    return v2

    .line 206
    :cond_a
    iget-object v0, p0, Le/e/a/LoadingMotion314;->owner:Landroid/view/View;

    instance-of v0, v0, Landroid/widget/ProgressBar;

    if-eqz v0, :cond_23

    .line 207
    iget-object v0, p0, Le/e/a/LoadingMotion314;->owner:Landroid/view/View;

    check-cast v0, Landroid/widget/ProgressBar;

    .line 208
    invoke-virtual {v0}, Landroid/widget/ProgressBar;->isIndeterminate()Z

    move-result v1

    if-eqz v1, :cond_22

    invoke-virtual {v0}, Landroid/widget/ProgressBar;->getIndeterminateDrawable()Landroid/graphics/drawable/Drawable;

    move-result-object v0

    if-ne v0, p0, :cond_22

    const/4 v0, 0x1

    return v0

    :cond_22
    return v2

    .line 210
    :cond_23
    iget-boolean v0, p0, Le/e/a/LoadingMotion314;->textOwned:Z

    return v0
.end method

.method private pause(Z)V
    .registers 3

    .line 233
    iget-object v0, p0, Le/e/a/LoadingMotion314;->motion:Landroid/animation/ValueAnimator;

    if-eqz v0, :cond_11

    iget-object v0, p0, Le/e/a/LoadingMotion314;->motion:Landroid/animation/ValueAnimator;

    invoke-virtual {v0}, Landroid/animation/ValueAnimator;->isStarted()Z

    move-result v0

    if-eqz v0, :cond_11

    iget-object v0, p0, Le/e/a/LoadingMotion314;->motion:Landroid/animation/ValueAnimator;

    invoke-virtual {v0}, Landroid/animation/ValueAnimator;->cancel()V

    .line 234
    :cond_11
    if-eqz p1, :cond_19

    const/4 p1, 0x0

    iput-boolean p1, p0, Le/e/a/LoadingMotion314;->tried:Z

    const/4 p1, 0x0

    iput p1, p0, Le/e/a/LoadingMotion314;->phase:F

    .line 235
    :cond_19
    return-void
.end method

.method private reconcile()V
    .registers 5

    .line 218
    invoke-direct {p0}, Le/e/a/LoadingMotion314;->visible()Z

    move-result v0

    const/4 v1, 0x1

    if-nez v0, :cond_b

    invoke-direct {p0, v1}, Le/e/a/LoadingMotion314;->pause(Z)V

    return-void

    .line 219
    :cond_b
    iget-boolean v0, p0, Le/e/a/LoadingMotion314;->tried:Z

    if-eqz v0, :cond_10

    return-void

    .line 220
    :cond_10
    iput-boolean v1, p0, Le/e/a/LoadingMotion314;->tried:Z

    .line 221
    iget-object v0, p0, Le/e/a/LoadingMotion314;->owner:Landroid/view/View;

    invoke-static {v0}, Le/e/a/ExpressiveMotion264;->startEnabled(Landroid/view/View;)Z

    move-result v0

    if-nez v0, :cond_21

    const/4 v0, 0x0

    iput v0, p0, Le/e/a/LoadingMotion314;->phase:F

    invoke-virtual {p0}, Le/e/a/LoadingMotion314;->invalidateSelf()V

    return-void

    .line 222
    :cond_21
    iget-object v0, p0, Le/e/a/LoadingMotion314;->motion:Landroid/animation/ValueAnimator;

    if-nez v0, :cond_4d

    .line 223
    const/4 v0, 0x2

    new-array v0, v0, [F

    fill-array-data v0, :array_5c

    invoke-static {v0}, Landroid/animation/ValueAnimator;->ofFloat([F)Landroid/animation/ValueAnimator;

    move-result-object v0

    iput-object v0, p0, Le/e/a/LoadingMotion314;->motion:Landroid/animation/ValueAnimator;

    .line 224
    iget-object v0, p0, Le/e/a/LoadingMotion314;->motion:Landroid/animation/ValueAnimator;

    const-wide/16 v1, 0x578

    invoke-virtual {v0, v1, v2}, Landroid/animation/ValueAnimator;->setDuration(J)Landroid/animation/ValueAnimator;

    .line 225
    iget-object v0, p0, Le/e/a/LoadingMotion314;->motion:Landroid/animation/ValueAnimator;

    const/4 v1, -0x1

    invoke-virtual {v0, v1}, Landroid/animation/ValueAnimator;->setRepeatCount(I)V

    .line 226
    iget-object v0, p0, Le/e/a/LoadingMotion314;->motion:Landroid/animation/ValueAnimator;

    new-instance v1, Landroid/view/animation/LinearInterpolator;

    invoke-direct {v1}, Landroid/view/animation/LinearInterpolator;-><init>()V

    invoke-virtual {v0, v1}, Landroid/animation/ValueAnimator;->setInterpolator(Landroid/animation/TimeInterpolator;)V

    .line 227
    iget-object v0, p0, Le/e/a/LoadingMotion314;->motion:Landroid/animation/ValueAnimator;

    invoke-virtual {v0, p0}, Landroid/animation/ValueAnimator;->addUpdateListener(Landroid/animation/ValueAnimator$AnimatorUpdateListener;)V

    .line 229
    :cond_4d
    invoke-static {}, Landroid/os/SystemClock;->uptimeMillis()J

    move-result-wide v0

    const-wide/16 v2, 0x3e8

    add-long/2addr v0, v2

    iput-wide v0, p0, Le/e/a/LoadingMotion314;->nextGateCheck:J

    .line 230
    iget-object v0, p0, Le/e/a/LoadingMotion314;->motion:Landroid/animation/ValueAnimator;

    invoke-virtual {v0}, Landroid/animation/ValueAnimator;->start()V

    .line 231
    return-void

    :array_5c
    .array-data 4
        0x0
        0x3f800000    # 1.0f
    .end array-data
.end method

.method private static replace(Landroid/widget/ProgressBar;I)V
    .registers 5

    .line 96
    invoke-virtual {p0}, Landroid/widget/ProgressBar;->getIndeterminateDrawable()Landroid/graphics/drawable/Drawable;

    move-result-object v0

    instance-of v0, v0, Le/e/a/LoadingMotion314;

    if-eqz v0, :cond_9

    return-void

    .line 97
    :cond_9
    invoke-virtual {p0}, Landroid/widget/ProgressBar;->getIndeterminateDrawable()Landroid/graphics/drawable/Drawable;

    move-result-object v0

    .line 98
    nop

    .line 100
    :try_start_e
    new-instance v1, Le/e/a/LoadingMotion314;

    const/16 v2, 0x28

    invoke-direct {v1, p0, p1, v2}, Le/e/a/LoadingMotion314;-><init>(Landroid/view/View;II)V
    :try_end_15
    .catch Ljava/lang/RuntimeException; {:try_start_e .. :try_end_15} :catch_2e

    .line 101
    :try_start_15
    invoke-virtual {p0, v1}, Landroid/widget/ProgressBar;->setIndeterminateDrawable(Landroid/graphics/drawable/Drawable;)V

    .line 102
    invoke-static {p1}, Landroid/content/res/ColorStateList;->valueOf(I)Landroid/content/res/ColorStateList;

    move-result-object p1

    invoke-virtual {p0, p1}, Landroid/widget/ProgressBar;->setIndeterminateTintList(Landroid/content/res/ColorStateList;)V

    .line 105
    invoke-virtual {p0}, Landroid/widget/ProgressBar;->isIndeterminate()Z

    move-result p1

    iput-boolean p1, v1, Le/e/a/LoadingMotion314;->requested:Z

    .line 106
    invoke-direct {v1}, Le/e/a/LoadingMotion314;->watch()V

    .line 107
    invoke-direct {v1}, Le/e/a/LoadingMotion314;->reconcile()V
    :try_end_2b
    .catch Ljava/lang/RuntimeException; {:try_start_15 .. :try_end_2b} :catch_2c

    .line 108
    goto :goto_45

    :catch_2c
    move-exception p1

    goto :goto_30

    :catch_2e
    move-exception p1

    .line 109
    const/4 v1, 0x0

    :goto_30
    if-eqz v1, :cond_38

    invoke-virtual {v1}, Le/e/a/LoadingMotion314;->stop()V

    invoke-direct {v1}, Le/e/a/LoadingMotion314;->unwatch()V

    .line 110
    :cond_38
    if-eqz v0, :cond_45

    invoke-virtual {p0}, Landroid/widget/ProgressBar;->getIndeterminateDrawable()Landroid/graphics/drawable/Drawable;

    move-result-object p1

    if-eq p1, v0, :cond_45

    .line 111
    :try_start_40
    invoke-virtual {p0, v0}, Landroid/widget/ProgressBar;->setIndeterminateDrawable(Landroid/graphics/drawable/Drawable;)V
    :try_end_43
    .catch Ljava/lang/RuntimeException; {:try_start_40 .. :try_end_43} :catch_44

    goto :goto_45

    :catch_44
    move-exception p0

    .line 114
    :cond_45
    :goto_45
    return-void
.end method

.method public static unlabel(Landroid/widget/TextView;)V
    .registers 6

    .line 123
    if-nez p0, :cond_3

    return-void

    .line 124
    :cond_3
    invoke-virtual {p0}, Landroid/widget/TextView;->getCompoundDrawablesRelative()[Landroid/graphics/drawable/Drawable;

    move-result-object v0

    array-length v1, v0

    const/4 v2, 0x0

    :goto_9
    if-lt v2, v1, :cond_c

    .line 131
    return-void

    .line 124
    :cond_c
    aget-object v3, v0, v2

    .line 125
    instance-of v4, v3, Le/e/a/LoadingMotion314;

    if-eqz v4, :cond_1a

    .line 126
    check-cast v3, Le/e/a/LoadingMotion314;

    .line 127
    invoke-direct {v3}, Le/e/a/LoadingMotion314;->clearLabel()V

    .line 128
    invoke-virtual {p0, v3}, Landroid/widget/TextView;->removeTextChangedListener(Landroid/text/TextWatcher;)V

    .line 124
    :cond_1a
    add-int/lit8 v2, v2, 0x1

    goto :goto_9
.end method

.method private unwatch()V
    .registers 2

    .line 203
    invoke-direct {p0}, Le/e/a/LoadingMotion314;->unwatchLayout()V

    iget-object v0, p0, Le/e/a/LoadingMotion314;->owner:Landroid/view/View;

    invoke-virtual {v0, p0}, Landroid/view/View;->removeOnAttachStateChangeListener(Landroid/view/View$OnAttachStateChangeListener;)V

    return-void
.end method

.method private unwatchLayout()V
    .registers 2

    .line 198
    iget-object v0, p0, Le/e/a/LoadingMotion314;->observer:Landroid/view/ViewTreeObserver;

    if-eqz v0, :cond_14

    .line 199
    iget-object v0, p0, Le/e/a/LoadingMotion314;->observer:Landroid/view/ViewTreeObserver;

    invoke-virtual {v0}, Landroid/view/ViewTreeObserver;->isAlive()Z

    move-result v0

    if-eqz v0, :cond_11

    iget-object v0, p0, Le/e/a/LoadingMotion314;->observer:Landroid/view/ViewTreeObserver;

    invoke-virtual {v0, p0}, Landroid/view/ViewTreeObserver;->removeOnGlobalLayoutListener(Landroid/view/ViewTreeObserver$OnGlobalLayoutListener;)V

    .line 200
    :cond_11
    const/4 v0, 0x0

    iput-object v0, p0, Le/e/a/LoadingMotion314;->observer:Landroid/view/ViewTreeObserver;

    .line 202
    :cond_14
    return-void
.end method

.method private visible()Z
    .registers 2

    .line 213
    iget-boolean v0, p0, Le/e/a/LoadingMotion314;->frozen:Z

    if-nez v0, :cond_32

    iget-boolean v0, p0, Le/e/a/LoadingMotion314;->requested:Z

    if-eqz v0, :cond_32

    iget-boolean v0, p0, Le/e/a/LoadingMotion314;->textOwned:Z

    if-nez v0, :cond_12

    invoke-virtual {p0}, Le/e/a/LoadingMotion314;->isVisible()Z

    move-result v0

    if-eqz v0, :cond_32

    :cond_12
    invoke-direct {p0}, Le/e/a/LoadingMotion314;->owns()Z

    move-result v0

    if-eqz v0, :cond_32

    .line 214
    iget-object v0, p0, Le/e/a/LoadingMotion314;->owner:Landroid/view/View;

    invoke-virtual {v0}, Landroid/view/View;->isAttachedToWindow()Z

    move-result v0

    if-eqz v0, :cond_32

    iget-object v0, p0, Le/e/a/LoadingMotion314;->owner:Landroid/view/View;

    invoke-virtual {v0}, Landroid/view/View;->getWindowVisibility()I

    move-result v0

    if-nez v0, :cond_32

    .line 215
    iget-object v0, p0, Le/e/a/LoadingMotion314;->owner:Landroid/view/View;

    invoke-virtual {v0}, Landroid/view/View;->isShown()Z

    move-result v0

    if-eqz v0, :cond_32

    .line 213
    const/4 v0, 0x1

    return v0

    :cond_32
    const/4 v0, 0x0

    return v0
.end method

.method private watch()V
    .registers 2

    .line 185
    iget-object v0, p0, Le/e/a/LoadingMotion314;->owner:Landroid/view/View;

    invoke-virtual {v0, p0}, Landroid/view/View;->addOnAttachStateChangeListener(Landroid/view/View$OnAttachStateChangeListener;)V

    .line 186
    iget-object v0, p0, Le/e/a/LoadingMotion314;->owner:Landroid/view/View;

    invoke-virtual {v0}, Landroid/view/View;->isAttachedToWindow()Z

    move-result v0

    if-eqz v0, :cond_10

    invoke-direct {p0}, Le/e/a/LoadingMotion314;->watchLayout()V

    .line 187
    :cond_10
    return-void
.end method

.method private watchLayout()V
    .registers 3

    .line 189
    iget-object v0, p0, Le/e/a/LoadingMotion314;->owner:Landroid/view/View;

    invoke-virtual {v0}, Landroid/view/View;->getViewTreeObserver()Landroid/view/ViewTreeObserver;

    move-result-object v0

    .line 190
    iget-object v1, p0, Le/e/a/LoadingMotion314;->observer:Landroid/view/ViewTreeObserver;

    if-ne v1, v0, :cond_b

    return-void

    .line 191
    :cond_b
    invoke-direct {p0}, Le/e/a/LoadingMotion314;->unwatchLayout()V

    .line 192
    invoke-virtual {v0}, Landroid/view/ViewTreeObserver;->isAlive()Z

    move-result v1

    if-eqz v1, :cond_19

    .line 193
    iput-object v0, p0, Le/e/a/LoadingMotion314;->observer:Landroid/view/ViewTreeObserver;

    .line 194
    invoke-virtual {v0, p0}, Landroid/view/ViewTreeObserver;->addOnGlobalLayoutListener(Landroid/view/ViewTreeObserver$OnGlobalLayoutListener;)V

    .line 196
    :cond_19
    return-void
.end method


# virtual methods
.method public afterTextChanged(Landroid/text/Editable;)V
    .registers 2

    .line 301
    return-void
.end method

.method public beforeTextChanged(Ljava/lang/CharSequence;III)V
    .registers 5

    .line 292
    return-void
.end method

.method public draw(Landroid/graphics/Canvas;)V
    .registers 11

    .line 277
    invoke-virtual {p0}, Le/e/a/LoadingMotion314;->getBounds()Landroid/graphics/Rect;

    move-result-object v0

    .line 278
    iget-object v1, p0, Le/e/a/LoadingMotion314;->ink:Landroid/graphics/Paint;

    iget v2, p0, Le/e/a/LoadingMotion314;->color:I

    invoke-virtual {v1, v2}, Landroid/graphics/Paint;->setColor(I)V

    .line 279
    iget-object v1, p0, Le/e/a/LoadingMotion314;->ink:Landroid/graphics/Paint;

    iget v2, p0, Le/e/a/LoadingMotion314;->color:I

    invoke-static {v2}, Landroid/graphics/Color;->alpha(I)I

    move-result v2

    iget v3, p0, Le/e/a/LoadingMotion314;->alpha:I

    mul-int/2addr v2, v3

    add-int/lit8 v2, v2, 0x7f

    div-int/lit16 v2, v2, 0xff

    invoke-virtual {v1, v2}, Landroid/graphics/Paint;->setAlpha(I)V

    .line 280
    iget-object v4, p0, Le/e/a/LoadingMotion314;->ink:Landroid/graphics/Paint;

    invoke-virtual {v0}, Landroid/graphics/Rect;->exactCenterX()F

    move-result v5

    invoke-virtual {v0}, Landroid/graphics/Rect;->exactCenterY()F

    move-result v6

    invoke-virtual {v0}, Landroid/graphics/Rect;->width()I

    move-result v1

    invoke-virtual {v0}, Landroid/graphics/Rect;->height()I

    move-result v0

    invoke-static {v1, v0}, Ljava/lang/Math;->min(II)I

    move-result v0

    int-to-float v7, v0

    iget v8, p0, Le/e/a/LoadingMotion314;->phase:F

    move-object v3, p1

    invoke-static/range {v3 .. v8}, Le/e/a/LoadingMotion314;->glyph(Landroid/graphics/Canvas;Landroid/graphics/Paint;FFFF)V

    .line 281
    return-void
.end method

.method public drawCentered(Landroid/graphics/Canvas;)V
    .registers 10

    .line 283
    iget-object v0, p0, Le/e/a/LoadingMotion314;->ink:Landroid/graphics/Paint;

    iget v1, p0, Le/e/a/LoadingMotion314;->color:I

    invoke-virtual {v0, v1}, Landroid/graphics/Paint;->setColor(I)V

    .line 284
    iget-object v0, p0, Le/e/a/LoadingMotion314;->ink:Landroid/graphics/Paint;

    iget v1, p0, Le/e/a/LoadingMotion314;->color:I

    invoke-static {v1}, Landroid/graphics/Color;->alpha(I)I

    move-result v1

    iget v2, p0, Le/e/a/LoadingMotion314;->alpha:I

    mul-int/2addr v1, v2

    add-int/lit8 v1, v1, 0x7f

    div-int/lit16 v1, v1, 0xff

    invoke-virtual {v0, v1}, Landroid/graphics/Paint;->setAlpha(I)V

    .line 285
    iget-object v3, p0, Le/e/a/LoadingMotion314;->ink:Landroid/graphics/Paint;

    iget-object v0, p0, Le/e/a/LoadingMotion314;->owner:Landroid/view/View;

    invoke-virtual {v0}, Landroid/view/View;->getWidth()I

    move-result v0

    int-to-float v0, v0

    const/high16 v1, 0x3f000000    # 0.5f

    mul-float v4, v0, v1

    iget-object v0, p0, Le/e/a/LoadingMotion314;->owner:Landroid/view/View;

    invoke-virtual {v0}, Landroid/view/View;->getHeight()I

    move-result v0

    int-to-float v0, v0

    mul-float v5, v0, v1

    iget v0, p0, Le/e/a/LoadingMotion314;->size:I

    iget-object v1, p0, Le/e/a/LoadingMotion314;->owner:Landroid/view/View;

    invoke-virtual {v1}, Landroid/view/View;->getWidth()I

    move-result v1

    iget-object v2, p0, Le/e/a/LoadingMotion314;->owner:Landroid/view/View;

    invoke-virtual {v2}, Landroid/view/View;->getHeight()I

    move-result v2

    invoke-static {v1, v2}, Ljava/lang/Math;->min(II)I

    move-result v1

    invoke-static {v0, v1}, Ljava/lang/Math;->min(II)I

    move-result v0

    int-to-float v6, v0

    iget v7, p0, Le/e/a/LoadingMotion314;->phase:F

    move-object v2, p1

    invoke-static/range {v2 .. v7}, Le/e/a/LoadingMotion314;->glyph(Landroid/graphics/Canvas;Landroid/graphics/Paint;FFFF)V

    .line 286
    return-void
.end method

.method public getIntrinsicHeight()I
    .registers 2

    .line 291
    iget v0, p0, Le/e/a/LoadingMotion314;->size:I

    return v0
.end method

.method public getIntrinsicWidth()I
    .registers 2

    .line 290
    iget v0, p0, Le/e/a/LoadingMotion314;->size:I

    return v0
.end method

.method public getOpacity()I
    .registers 2

    .line 289
    const/4 v0, -0x3

    return v0
.end method

.method public isRunning()Z
    .registers 2

    .line 238
    iget-object v0, p0, Le/e/a/LoadingMotion314;->motion:Landroid/animation/ValueAnimator;

    if-eqz v0, :cond_e

    iget-object v0, p0, Le/e/a/LoadingMotion314;->motion:Landroid/animation/ValueAnimator;

    invoke-virtual {v0}, Landroid/animation/ValueAnimator;->isRunning()Z

    move-result v0

    if-eqz v0, :cond_e

    const/4 v0, 0x1

    return v0

    :cond_e
    const/4 v0, 0x0

    return v0
.end method

.method public onAnimationUpdate(Landroid/animation/ValueAnimator;)V
    .registers 6

    .line 260
    invoke-direct {p0}, Le/e/a/LoadingMotion314;->visible()Z

    move-result v0

    if-nez v0, :cond_e

    .line 261
    const/4 p1, 0x1

    invoke-direct {p0, p1}, Le/e/a/LoadingMotion314;->pause(Z)V

    invoke-virtual {p0}, Le/e/a/LoadingMotion314;->invalidateSelf()V

    .line 262
    return-void

    .line 266
    :cond_e
    invoke-static {}, Landroid/os/SystemClock;->uptimeMillis()J

    move-result-wide v0

    .line 267
    invoke-static {}, Le/e/a/ExpressiveMotion264;->systemEnabled()Z

    move-result v2

    if-eqz v2, :cond_3c

    .line 268
    iget-wide v2, p0, Le/e/a/LoadingMotion314;->nextGateCheck:J

    cmp-long v2, v0, v2

    if-ltz v2, :cond_27

    iget-object v2, p0, Le/e/a/LoadingMotion314;->owner:Landroid/view/View;

    invoke-static {v2}, Le/e/a/ExpressiveMotion264;->startEnabled(Landroid/view/View;)Z

    move-result v2

    if-nez v2, :cond_27

    goto :goto_3c

    .line 272
    :cond_27
    iget-wide v2, p0, Le/e/a/LoadingMotion314;->nextGateCheck:J

    cmp-long v2, v0, v2

    if-ltz v2, :cond_32

    const-wide/16 v2, 0x3e8

    add-long/2addr v0, v2

    iput-wide v0, p0, Le/e/a/LoadingMotion314;->nextGateCheck:J

    .line 273
    :cond_32
    invoke-virtual {p1}, Landroid/animation/ValueAnimator;->getAnimatedFraction()F

    move-result p1

    iput p1, p0, Le/e/a/LoadingMotion314;->phase:F

    .line 274
    invoke-virtual {p0}, Le/e/a/LoadingMotion314;->invalidateSelf()V

    .line 275
    return-void

    .line 269
    :cond_3c
    :goto_3c
    const/4 p1, 0x0

    invoke-direct {p0, p1}, Le/e/a/LoadingMotion314;->pause(Z)V

    const/4 p1, 0x0

    iput p1, p0, Le/e/a/LoadingMotion314;->phase:F

    invoke-virtual {p0}, Le/e/a/LoadingMotion314;->invalidateSelf()V

    .line 270
    return-void
.end method

.method public onGlobalLayout()V
    .registers 3

    .line 252
    invoke-direct {p0}, Le/e/a/LoadingMotion314;->owns()Z

    move-result v0

    if-nez v0, :cond_16

    .line 253
    const/4 v0, 0x1

    invoke-direct {p0, v0}, Le/e/a/LoadingMotion314;->pause(Z)V

    .line 254
    invoke-virtual {p0}, Le/e/a/LoadingMotion314;->getCallback()Landroid/graphics/drawable/Drawable$Callback;

    move-result-object v0

    iget-object v1, p0, Le/e/a/LoadingMotion314;->owner:Landroid/view/View;

    if-eq v0, v1, :cond_15

    invoke-direct {p0}, Le/e/a/LoadingMotion314;->unwatch()V

    .line 255
    :cond_15
    return-void

    .line 257
    :cond_16
    invoke-direct {p0}, Le/e/a/LoadingMotion314;->reconcile()V

    .line 258
    return-void
.end method

.method public onTextChanged(Ljava/lang/CharSequence;III)V
    .registers 5

    .line 294
    iget-boolean p2, p0, Le/e/a/LoadingMotion314;->textOwned:Z

    if-eqz p2, :cond_1d

    iget-object p2, p0, Le/e/a/LoadingMotion314;->loadingText:Ljava/lang/CharSequence;

    if-eqz p2, :cond_14

    iget-object p2, p0, Le/e/a/LoadingMotion314;->loadingText:Ljava/lang/CharSequence;

    invoke-virtual {p2}, Ljava/lang/Object;->toString()Ljava/lang/String;

    move-result-object p2

    invoke-virtual {p2, p1}, Ljava/lang/String;->contentEquals(Ljava/lang/CharSequence;)Z

    move-result p1

    if-nez p1, :cond_1d

    .line 295
    :cond_14
    invoke-direct {p0}, Le/e/a/LoadingMotion314;->clearLabel()V

    .line 298
    iget-object p1, p0, Le/e/a/LoadingMotion314;->owner:Landroid/view/View;

    invoke-virtual {p1, p0}, Landroid/view/View;->post(Ljava/lang/Runnable;)Z

    .line 299
    return-void

    .line 294
    :cond_1d
    return-void
.end method

.method public onViewAttachedToWindow(Landroid/view/View;)V
    .registers 2

    .line 247
    iget-boolean p1, p0, Le/e/a/LoadingMotion314;->frozen:Z

    if-nez p1, :cond_d

    invoke-direct {p0}, Le/e/a/LoadingMotion314;->watchLayout()V

    const/4 p1, 0x0

    iput-boolean p1, p0, Le/e/a/LoadingMotion314;->tried:Z

    invoke-direct {p0}, Le/e/a/LoadingMotion314;->reconcile()V

    :cond_d
    return-void
.end method

.method public onViewDetachedFromWindow(Landroid/view/View;)V
    .registers 2

    .line 248
    invoke-direct {p0}, Le/e/a/LoadingMotion314;->unwatchLayout()V

    const/4 p1, 0x1

    invoke-direct {p0, p1}, Le/e/a/LoadingMotion314;->pause(Z)V

    return-void
.end method

.method public run()V
    .registers 2

    .line 300
    iget-object v0, p0, Le/e/a/LoadingMotion314;->owner:Landroid/view/View;

    check-cast v0, Landroid/widget/TextView;

    invoke-virtual {v0, p0}, Landroid/widget/TextView;->removeTextChangedListener(Landroid/text/TextWatcher;)V

    return-void
.end method

.method public setAlpha(I)V
    .registers 2

    .line 287
    iput p1, p0, Le/e/a/LoadingMotion314;->alpha:I

    invoke-virtual {p0}, Le/e/a/LoadingMotion314;->invalidateSelf()V

    return-void
.end method

.method public setColorFilter(Landroid/graphics/ColorFilter;)V
    .registers 3

    .line 288
    iget-object v0, p0, Le/e/a/LoadingMotion314;->ink:Landroid/graphics/Paint;

    invoke-virtual {v0, p1}, Landroid/graphics/Paint;->setColorFilter(Landroid/graphics/ColorFilter;)Landroid/graphics/ColorFilter;

    invoke-virtual {p0}, Le/e/a/LoadingMotion314;->invalidateSelf()V

    return-void
.end method

.method public setVisible(ZZ)Z
    .registers 5

    .line 240
    invoke-super {p0, p1, p2}, Landroid/graphics/drawable/Drawable;->setVisible(ZZ)Z

    move-result v0

    .line 241
    const/4 v1, 0x1

    if-eqz p1, :cond_14

    iget-boolean p1, p0, Le/e/a/LoadingMotion314;->frozen:Z

    if-nez p1, :cond_14

    .line 242
    if-eqz p2, :cond_10

    invoke-direct {p0, v1}, Le/e/a/LoadingMotion314;->pause(Z)V

    .line 243
    :cond_10
    invoke-direct {p0}, Le/e/a/LoadingMotion314;->reconcile()V

    .line 244
    goto :goto_1a

    :cond_14
    iget-boolean p1, p0, Le/e/a/LoadingMotion314;->frozen:Z

    xor-int/2addr p1, v1

    invoke-direct {p0, p1}, Le/e/a/LoadingMotion314;->pause(Z)V

    .line 245
    :goto_1a
    return v0
.end method

.method public start()V
    .registers 2

    .line 236
    iget-boolean v0, p0, Le/e/a/LoadingMotion314;->frozen:Z

    if-nez v0, :cond_a

    const/4 v0, 0x1

    iput-boolean v0, p0, Le/e/a/LoadingMotion314;->requested:Z

    invoke-direct {p0}, Le/e/a/LoadingMotion314;->reconcile()V

    :cond_a
    return-void
.end method

.method public stop()V
    .registers 2

    .line 237
    const/4 v0, 0x0

    iput-boolean v0, p0, Le/e/a/LoadingMotion314;->requested:Z

    const/4 v0, 0x1

    invoke-direct {p0, v0}, Le/e/a/LoadingMotion314;->pause(Z)V

    invoke-virtual {p0}, Le/e/a/LoadingMotion314;->invalidateSelf()V

    return-void
.end method
