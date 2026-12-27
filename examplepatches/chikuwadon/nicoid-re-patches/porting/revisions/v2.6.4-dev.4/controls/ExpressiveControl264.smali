.class final Le/e/a/ExpressiveControl264;
.super Ljava/lang/Object;
.source "ExpressiveControl264.java"


# direct methods
.method private constructor <init>()V
    .registers 1

    .line 15
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method static action(Landroid/content/Context;II)Landroid/graphics/drawable/Drawable;
    .registers 5

    .line 65
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    const/16 v1, 0x15

    if-ge v0, v1, :cond_c

    new-instance p0, Landroid/graphics/drawable/ColorDrawable;

    invoke-direct {p0, p1}, Landroid/graphics/drawable/ColorDrawable;-><init>(I)V

    return-object p0

    .line 66
    :cond_c
    new-instance v0, Le/e/a/MorphCommand264;

    invoke-direct {v0, p0, p1, p2}, Le/e/a/MorphCommand264;-><init>(Landroid/content/Context;II)V

    return-object v0
.end method

.method static check(Landroid/content/Context;)Landroid/widget/CheckBox;
    .registers 4

    .line 20
    invoke-static {}, Le/e/a/ExpressiveMotion264;->systemEnabled()Z

    move-result v0

    if-eqz v0, :cond_b

    invoke-static {p0}, Le/e/a/RankingMaterialCheck44;->create(Landroid/content/Context;)Landroid/widget/CheckBox;

    move-result-object v0

    goto :goto_18

    .line 22
    :cond_b
    invoke-static {p0}, Le/e/a/RankingCheck44;->create(Landroid/content/Context;)Landroid/widget/CheckBox;

    move-result-object v0

    .line 23
    sget v1, Landroid/os/Build$VERSION;->SDK_INT:I

    const/16 v2, 0x15

    if-lt v1, v2, :cond_18

    invoke-static {v0}, Le/e/a/M3Close43;->rankingCheck(Landroid/widget/CompoundButton;)V

    .line 25
    :cond_18
    :goto_18
    const/16 v1, 0x30

    invoke-static {p0, v1}, Le/e/a/PanelUi;->dp(Landroid/content/Context;I)I

    move-result p0

    .line 26
    invoke-virtual {v0}, Landroid/widget/CheckBox;->getMinimumHeight()I

    move-result v1

    invoke-static {p0, v1}, Ljava/lang/Math;->max(II)I

    move-result v1

    invoke-virtual {v0, v1}, Landroid/widget/CheckBox;->setMinimumHeight(I)V

    .line 27
    invoke-virtual {v0}, Landroid/widget/CheckBox;->getMinHeight()I

    move-result v1

    invoke-static {p0, v1}, Ljava/lang/Math;->max(II)I

    move-result v1

    invoke-virtual {v0, v1}, Landroid/widget/CheckBox;->setMinHeight(I)V

    .line 28
    invoke-virtual {v0}, Landroid/widget/CheckBox;->getMinimumWidth()I

    move-result v1

    invoke-static {p0, v1}, Ljava/lang/Math;->max(II)I

    move-result v1

    invoke-virtual {v0, v1}, Landroid/widget/CheckBox;->setMinimumWidth(I)V

    .line 29
    invoke-virtual {v0}, Landroid/widget/CheckBox;->getMinWidth()I

    move-result v1

    invoke-static {p0, v1}, Ljava/lang/Math;->max(II)I

    move-result p0

    invoke-virtual {v0, p0}, Landroid/widget/CheckBox;->setMinWidth(I)V

    .line 30
    return-object v0
.end method

.method static choice(Landroid/content/Context;Ljava/lang/String;I)Landroid/widget/TextView;
    .registers 9

    .line 33
    invoke-static {}, Le/e/a/ExpressiveMotion264;->systemEnabled()Z

    move-result v0

    const/4 v1, 0x0

    const v2, 0x7fffffff

    const/4 v3, 0x0

    const/4 v4, 0x0

    if-eqz v0, :cond_30

    .line 34
    :try_start_c
    invoke-static {p1}, Le/e/a/UiStrings;->translate(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v0

    invoke-static {p0, v0}, Le/e/a/FeedMaterialButtons276;->createClear(Landroid/content/Context;Ljava/lang/String;)Landroid/widget/Button;

    move-result-object v0

    .line 35
    if-eqz v0, :cond_30

    .line 36
    invoke-virtual {v0, v4}, Landroid/widget/Button;->setTag(Ljava/lang/Object;)V

    .line 37
    invoke-virtual {v0, v1}, Landroid/widget/Button;->setElevation(F)V

    .line 38
    invoke-virtual {v0, v4}, Landroid/widget/Button;->setStateListAnimator(Landroid/animation/StateListAnimator;)V

    .line 39
    invoke-virtual {v0, v3}, Landroid/widget/Button;->setSingleLine(Z)V

    .line 40
    invoke-virtual {v0, v2}, Landroid/widget/Button;->setMaxLines(I)V

    .line 41
    invoke-virtual {v0, v4}, Landroid/widget/Button;->setEllipsize(Landroid/text/TextUtils$TruncateAt;)V

    .line 42
    int-to-float v5, p2

    invoke-virtual {v0, v5}, Landroid/widget/Button;->setTextSize(F)V
    :try_end_2c
    .catch Ljava/lang/LinkageError; {:try_start_c .. :try_end_2c} :catch_2f
    .catch Ljava/lang/RuntimeException; {:try_start_c .. :try_end_2c} :catch_2d

    .line 43
    return-object v0

    .line 45
    :catch_2d
    move-exception v0

    goto :goto_30

    :catch_2f
    move-exception v0

    .line 48
    :cond_30
    :goto_30
    new-instance v0, Landroid/widget/Button;

    invoke-direct {v0, p0}, Landroid/widget/Button;-><init>(Landroid/content/Context;)V

    .line 49
    invoke-virtual {v0, v3}, Landroid/widget/Button;->setAllCaps(Z)V

    .line 50
    invoke-virtual {v0, v3}, Landroid/widget/Button;->setSingleLine(Z)V

    .line 51
    invoke-virtual {v0, v2}, Landroid/widget/Button;->setMaxLines(I)V

    .line 52
    invoke-virtual {v0, v4}, Landroid/widget/Button;->setEllipsize(Landroid/text/TextUtils$TruncateAt;)V

    .line 53
    invoke-static {p1}, Le/e/a/UiStrings;->translate(Ljava/lang/String;)Ljava/lang/String;

    move-result-object p1

    invoke-virtual {v0, p1}, Landroid/widget/Button;->setText(Ljava/lang/CharSequence;)V

    .line 54
    int-to-float p1, p2

    invoke-virtual {v0, p1}, Landroid/widget/Button;->setTextSize(F)V

    .line 55
    invoke-static {p0}, Le/e/a/PanelUi;->ink(Landroid/content/Context;)I

    move-result p1

    invoke-virtual {v0, p1}, Landroid/widget/Button;->setTextColor(I)V

    .line 56
    sget p1, Landroid/os/Build$VERSION;->SDK_INT:I

    const/16 p2, 0x15

    if-lt p1, p2, :cond_62

    .line 57
    invoke-virtual {v0, v4}, Landroid/widget/Button;->setStateListAnimator(Landroid/animation/StateListAnimator;)V

    .line 58
    invoke-virtual {v0, v1}, Landroid/widget/Button;->setElevation(F)V

    .line 59
    invoke-virtual {v0, v4}, Landroid/widget/Button;->setBackgroundTintList(Landroid/content/res/ColorStateList;)V

    .line 61
    :cond_62
    const/16 p1, 0xe

    invoke-static {p0, v3, p1}, Le/e/a/ExpressiveControl264;->action(Landroid/content/Context;II)Landroid/graphics/drawable/Drawable;

    move-result-object p0

    invoke-virtual {v0, p0}, Landroid/widget/Button;->setBackground(Landroid/graphics/drawable/Drawable;)V

    .line 62
    return-object v0
.end method
