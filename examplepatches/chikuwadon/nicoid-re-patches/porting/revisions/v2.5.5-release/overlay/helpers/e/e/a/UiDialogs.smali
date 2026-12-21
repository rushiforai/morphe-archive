.class public final Le/e/a/UiDialogs;
.super Ljava/lang/Object;
.source "UiDialogs.java"


# static fields
.field private static glassStack257:Ljava/util/ArrayList;


# direct methods
.method public constructor <init>()V
    .registers 1

    .line 12
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public static accent(Landroid/content/Context;)I
    .registers 2
    .param p0, "context"    # Landroid/content/Context;

    .line 22
    invoke-static {p0}, Le/e/a/UiDialogs;->owner(Landroid/content/Context;)Landroid/content/Context;

    move-result-object v0

    invoke-static {v0}, Le/e/a/ThemeChoice;->accent(Landroid/content/Context;)I

    move-result v0

    return v0
.end method

.method static synthetic access$000(Landroid/view/View;IZ)V
    .registers 3
    .param p0, "x0"    # Landroid/view/View;
    .param p1, "x1"    # I
    .param p2, "x2"    # Z

    .line 12
    invoke-static {p0, p1, p2}, Le/e/a/UiDialogs;->inputs(Landroid/view/View;IZ)V

    return-void
.end method

.method public static actionButton(Landroid/widget/Button;Z)V
    .registers 19
    .param p0, "b"    # Landroid/widget/Button;
    .param p1, "primary"    # Z

    .line 61
    move-object/from16 v0, p0

    invoke-virtual {v0}, Landroid/widget/Button;->getContext()Landroid/content/Context;

    move-result-object v1

    .local v1, "c":Landroid/content/Context;
    const/16 v2, 0x10

    invoke-static {v1, v2}, Le/e/a/PanelUi;->dp(Landroid/content/Context;I)I

    move-result v3

    .local v3, "pad":I
    const-string v4, "nicoid-dialog-action"

    invoke-virtual {v0, v4}, Landroid/widget/Button;->setTag(Ljava/lang/Object;)V

    const/4 v4, 0x0

    invoke-virtual {v0, v4}, Landroid/widget/Button;->setAllCaps(Z)V

    const/high16 v5, 0x41600000    # 14.0f

    invoke-virtual {v0, v5}, Landroid/widget/Button;->setTextSize(F)V

    const/4 v5, 0x1

    invoke-virtual {v0, v5}, Landroid/widget/Button;->setSingleLine(Z)V

    const/16 v6, 0x11

    invoke-virtual {v0, v6}, Landroid/widget/Button;->setGravity(I)V

    invoke-virtual {v0, v4}, Landroid/widget/Button;->setIncludeFontPadding(Z)V

    const/16 v6, 0x50

    invoke-static {v1, v6}, Le/e/a/PanelUi;->dp(Landroid/content/Context;I)I

    move-result v7

    invoke-virtual {v0, v7}, Landroid/widget/Button;->setMinWidth(I)V

    invoke-static {v1, v6}, Le/e/a/PanelUi;->dp(Landroid/content/Context;I)I

    move-result v7

    invoke-virtual {v0, v7}, Landroid/widget/Button;->setMinimumWidth(I)V

    const/16 v7, 0x30

    invoke-static {v1, v7}, Le/e/a/PanelUi;->dp(Landroid/content/Context;I)I

    move-result v8

    invoke-virtual {v0, v8}, Landroid/widget/Button;->setMinHeight(I)V

    invoke-static {v1, v7}, Le/e/a/PanelUi;->dp(Landroid/content/Context;I)I

    move-result v8

    invoke-virtual {v0, v8}, Landroid/widget/Button;->setMinimumHeight(I)V

    invoke-virtual {v0, v3, v4, v3, v4}, Landroid/widget/Button;->setPadding(IIII)V

    const/4 v8, 0x0

    invoke-virtual {v0, v8}, Landroid/widget/Button;->setElevation(F)V

    const/4 v9, 0x0

    invoke-virtual {v0, v9}, Landroid/widget/Button;->setBackgroundTintList(Landroid/content/res/ColorStateList;)V

    .line 62
    const/4 v10, 0x2

    if-eqz p1, :cond_0

    new-instance v11, Landroid/graphics/drawable/InsetDrawable;

    invoke-static {v1}, Le/e/a/UiDialogs;->primaryAccent(Landroid/content/Context;)I

    move-result v12

    const/16 v13, 0x16

    invoke-static {v1, v12, v13}, Le/e/a/PanelUi;->round(Landroid/content/Context;II)Landroid/graphics/drawable/GradientDrawable;

    move-result-object v12

    invoke-static {v1, v10}, Le/e/a/PanelUi;->dp(Landroid/content/Context;I)I

    move-result v14

    const/4 v15, 0x0

    invoke-static {v1, v10}, Le/e/a/PanelUi;->dp(Landroid/content/Context;I)I

    move-result v16

    const/4 v13, 0x0

    invoke-direct/range {v11 .. v16}, Landroid/graphics/drawable/InsetDrawable;-><init>(Landroid/graphics/drawable/Drawable;IIII)V

    goto :goto_0

    :cond_0
    new-instance v11, Landroid/graphics/drawable/ColorDrawable;

    invoke-direct {v11, v4}, Landroid/graphics/drawable/ColorDrawable;-><init>(I)V

    .line 63
    .local v11, "bg":Landroid/graphics/drawable/Drawable;
    :goto_0
    nop

    invoke-static {v1}, Le/e/a/UiDialogs;->accent(Landroid/content/Context;)I

    move-result v13

    const v14, 0xffffff

    and-int/2addr v13, v14

    const/high16 v14, 0x33000000

    or-int/2addr v13, v14

    invoke-static {v13}, Landroid/content/res/ColorStateList;->valueOf(I)Landroid/content/res/ColorStateList;

    move-result-object v13

    invoke-static {v1, v11, v13}, Le/e/a/UiDialogs;->ripple233(Landroid/content/Context;Landroid/graphics/drawable/Drawable;Landroid/content/res/ColorStateList;)Landroid/graphics/drawable/RippleDrawable;

    move-result-object v12

    invoke-virtual {v0, v12}, Landroid/widget/Button;->setBackground(Landroid/graphics/drawable/Drawable;)V

    .line 64
    new-instance v9, Landroid/content/res/ColorStateList;

    new-array v12, v4, [I

    new-array v10, v10, [[I

    const v13, -0x101009e

    filled-new-array {v13}, [I

    move-result-object v13

    aput-object v13, v10, v4

    aput-object v12, v10, v5

    if-eqz p1, :cond_1

    invoke-static {v1}, Le/e/a/UiDialogs;->primaryAccent(Landroid/content/Context;)I

    move-result v4

    invoke-static {v4}, Le/e/a/DialogColors;->onAccent(I)I

    move-result v4

    goto :goto_1

    :cond_1
    invoke-static {v1}, Le/e/a/UiDialogs;->actionTextAccent(Landroid/content/Context;)I

    move-result v4

    :goto_1
    const v5, -0x8a8781

    filled-new-array {v5, v4}, [I

    move-result-object v4

    invoke-direct {v9, v10, v4}, Landroid/content/res/ColorStateList;-><init>([[I[I)V

    invoke-virtual {v0, v9}, Landroid/widget/Button;->setTextColor(Landroid/content/res/ColorStateList;)V

    .line 65
    invoke-virtual {v0}, Landroid/widget/Button;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    move-result-object v4

    .local v4, "lp":Landroid/view/ViewGroup$LayoutParams;
    if-eqz v4, :cond_4

    invoke-static {v1, v7}, Le/e/a/PanelUi;->dp(Landroid/content/Context;I)I

    move-result v5

    iput v5, v4, Landroid/view/ViewGroup$LayoutParams;->height:I

    if-eqz p1, :cond_2

    invoke-static {v1, v6}, Le/e/a/PanelUi;->dp(Landroid/content/Context;I)I

    move-result v5

    invoke-virtual {v0}, Landroid/widget/Button;->getPaint()Landroid/text/TextPaint;

    move-result-object v6

    invoke-virtual {v0}, Landroid/widget/Button;->getText()Ljava/lang/CharSequence;

    move-result-object v7

    invoke-interface {v7}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    move-result-object v7

    invoke-virtual {v6, v7}, Landroid/text/TextPaint;->measureText(Ljava/lang/String;)F

    move-result v6

    float-to-int v6, v6

    mul-int/lit8 v7, v3, 0x2

    add-int/2addr v6, v7

    invoke-static {v5, v6}, Ljava/lang/Math;->max(II)I

    move-result v5

    goto :goto_2

    :cond_2
    const/4 v5, -0x2

    :goto_2
    iput v5, v4, Landroid/view/ViewGroup$LayoutParams;->width:I

    instance-of v5, v4, Landroid/widget/LinearLayout$LayoutParams;

    if-eqz v5, :cond_3

    move-object v5, v4

    check-cast v5, Landroid/widget/LinearLayout$LayoutParams;

    .local v5, "l":Landroid/widget/LinearLayout$LayoutParams;
    iput v8, v5, Landroid/widget/LinearLayout$LayoutParams;->weight:F

    iput v2, v5, Landroid/widget/LinearLayout$LayoutParams;->gravity:I

    const/4 v2, 0x4

    invoke-static {v1, v2}, Le/e/a/PanelUi;->dp(Landroid/content/Context;I)I

    move-result v2

    iput v2, v5, Landroid/widget/LinearLayout$LayoutParams;->leftMargin:I

    .end local v5    # "l":Landroid/widget/LinearLayout$LayoutParams;
    :cond_3
    invoke-virtual {v0, v4}, Landroid/widget/Button;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 66
    :cond_4
    invoke-virtual {v0}, Landroid/widget/Button;->getParent()Landroid/view/ViewParent;

    move-result-object v2

    instance-of v2, v2, Landroid/widget/LinearLayout;

    if-eqz v2, :cond_5

    invoke-virtual {v0}, Landroid/widget/Button;->getParent()Landroid/view/ViewParent;

    move-result-object v2

    check-cast v2, Landroid/widget/LinearLayout;

    const v5, 0x800015

    invoke-virtual {v2, v5}, Landroid/widget/LinearLayout;->setGravity(I)V

    .line 67
    :cond_5
    return-void
.end method

.method static actionTextAccent(Landroid/content/Context;)I
    .registers 3

    invoke-static {p0}, Le/e/a/UiDialogs;->accent(Landroid/content/Context;)I

    move-result v0

    invoke-static {p0}, Le/e/a/UiDialogs;->surface(Landroid/content/Context;)I

    move-result v1

    invoke-static {v0, v1}, Le/e/a/DialogColors;->readableAccent(II)I

    move-result v0

    return v0
.end method

.method private static blackPanels(Landroid/view/View;)V
    .registers 4
    .param p0, "view"    # Landroid/view/View;

    .line 68
    invoke-static {p0}, Le/e/a/UiDialogs;->preserveColors(Landroid/view/View;)Z

    move-result v0

    if-eqz v0, :cond_0

    return-void

    :cond_0
    instance-of v0, p0, Landroid/view/ViewGroup;

    if-eqz v0, :cond_1

    const/high16 v0, -0x1000000

    invoke-virtual {p0, v0}, Landroid/view/View;->setBackgroundColor(I)V

    move-object v0, p0

    check-cast v0, Landroid/view/ViewGroup;

    .local v0, "group":Landroid/view/ViewGroup;
    const/4 v1, 0x0

    .local v1, "n":I
    :goto_0
    invoke-virtual {v0}, Landroid/view/ViewGroup;->getChildCount()I

    move-result v2

    if-ge v1, v2, :cond_1

    invoke-virtual {v0, v1}, Landroid/view/ViewGroup;->getChildAt(I)Landroid/view/View;

    move-result-object v2

    invoke-static {v2}, Le/e/a/UiDialogs;->blackPanels(Landroid/view/View;)V

    add-int/lit8 v1, v1, 0x1

    goto :goto_0

    .end local v0    # "group":Landroid/view/ViewGroup;
    .end local v1    # "n":I
    :cond_1
    return-void
.end method

.method public static builder(Landroid/content/Context;)Landroid/app/AlertDialog$Builder;
    .registers 5

    .line 43
    invoke-static {p0}, Le/e/a/UiTheme191;->context(Landroid/content/Context;)Landroid/content/Context;

    move-result-object v0

    .line 44
    if-eqz v0, :cond_2

    sget v1, Landroid/os/Build$VERSION;->SDK_INT:I

    const/16 v2, 0x1f

    if-lt v1, v2, :cond_2

    invoke-static {p0}, Le/e/a/UiDialogs;->glassEnabled17(Landroid/content/Context;)Z

    move-result v1

    if-eqz v1, :cond_2

    invoke-static {p0}, Le/e/a/UiDialogs;->glassFrost17(Landroid/content/Context;)Z

    move-result v1

    if-eqz v1, :cond_2

    .line 47
    invoke-static {p0}, Le/e/a/ThemeChoice;->isAmoled(Landroid/content/Context;)Z

    move-result v1

    if-eqz v1, :cond_0

    const-string p0, "NicoidDialogAMOLED"

    goto :goto_0

    .line 48
    :cond_0
    invoke-static {p0}, Le/e/a/ThemeChoice;->isNight(Landroid/content/Context;)Z

    move-result p0

    if-eqz p0, :cond_1

    const-string p0, "NicoidDialogDark"

    goto :goto_0

    :cond_1
    const-string p0, "NicoidDialogLight"

    .line 47
    :goto_0
    nop

    .line 49
    invoke-virtual {v0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    move-result-object v1

    const-string v2, "style"

    invoke-virtual {v0}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    move-result-object v3

    invoke-virtual {v1, p0, v2, v3}, Landroid/content/res/Resources;->getIdentifier(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)I

    move-result p0

    .line 50
    if-eqz p0, :cond_2

    new-instance v1, Landroid/app/AlertDialog$Builder;

    invoke-direct {v1, v0, p0}, Landroid/app/AlertDialog$Builder;-><init>(Landroid/content/Context;I)V

    return-object v1

    .line 52
    :cond_2
    new-instance p0, Landroid/app/AlertDialog$Builder;

    invoke-direct {p0, v0}, Landroid/app/AlertDialog$Builder;-><init>(Landroid/content/Context;)V

    return-object p0
.end method

.method private static choiceMix(III)I
    .registers 8

    .line 23
    nop

    .line 24
    const/high16 v0, -0x1000000

    const/4 v1, 0x0

    :goto_0
    const/16 v2, 0x18

    if-lt v1, v2, :cond_0

    .line 28
    return v0

    .line 25
    :cond_0
    ushr-int v2, p0, v1

    and-int/lit16 v2, v2, 0xff

    mul-int v2, v2, p2

    ushr-int v3, p1, v1

    and-int/lit16 v3, v3, 0xff

    rsub-int v4, p2, 0xff

    mul-int v3, v3, v4

    add-int/2addr v2, v3

    .line 26
    add-int/lit8 v2, v2, 0x7f

    div-int/lit16 v2, v2, 0xff

    shl-int/2addr v2, v1

    or-int/2addr v0, v2

    .line 24
    add-int/lit8 v1, v1, 0x8

    goto :goto_0
.end method

.method private static choiceReadable(III)Z
    .registers 7

    .line 32
    ushr-int/lit8 v0, p0, 0x18

    const/16 v1, 0xff

    if-ne v0, v1, :cond_0

    invoke-static {p0, p1}, Le/e/a/DialogColors;->contrast20(II)D

    move-result-wide v0

    const-wide/high16 v2, 0x4012000000000000L    # 4.5

    cmpl-double p1, v0, v2

    if-ltz p1, :cond_0

    .line 33
    invoke-static {p0, p2}, Le/e/a/DialogColors;->contrast20(II)D

    move-result-wide p0

    .line 32
    cmpl-double p2, p0, v2

    if-ltz p2, :cond_0

    const/4 p0, 0x1

    return p0

    :cond_0
    const/4 p0, 0x0

    return p0
.end method

.method public static glassAlready18(Landroid/app/Dialog;)Z
    .registers 3

    .line 129
    const/4 v0, 0x0

    :try_start_0
    instance-of v1, p0, Landroid/app/Dialog;

    if-eqz v1, :cond_2

    invoke-virtual {p0}, Landroid/app/Dialog;->isShowing()Z

    move-result v1

    if-eqz v1, :cond_2

    .line 130
    invoke-virtual {p0}, Landroid/app/Dialog;->getWindow()Landroid/view/Window;

    move-result-object p0

    .line 131
    if-nez p0, :cond_0

    return v0

    .line 132
    :cond_0
    invoke-virtual {p0}, Landroid/view/Window;->getDecorView()Landroid/view/View;

    move-result-object p0

    .line 133
    const v1, 0x7e024818

    invoke-virtual {p0, v1}, Landroid/view/View;->getTag(I)Ljava/lang/Object;

    move-result-object v1

    .line 134
    if-eqz v1, :cond_1

    invoke-virtual {p0}, Landroid/view/View;->getBackground()Landroid/graphics/drawable/Drawable;

    move-result-object p0
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_1
    .catch Ljava/lang/LinkageError; {:try_start_0 .. :try_end_0} :catch_0

    if-ne v1, p0, :cond_1

    const/4 p0, 0x1

    return p0

    :cond_1
    return v0

    .line 129
    :cond_2
    return v0

    .line 135
    :catch_0
    move-exception p0

    goto :goto_0

    :catch_1
    move-exception p0

    .line 136
    :goto_0
    return v0
.end method

.method public static glassAmbient37(Landroid/view/View;[I)V
    .registers 11

    .line 1025
    if-nez p0, :cond_0

    return-void

    .line 1026
    :cond_0
    invoke-virtual {p0}, Landroid/view/View;->getContext()Landroid/content/Context;

    move-result-object v0

    invoke-static {v0}, Le/e/a/UiDialogs;->owner(Landroid/content/Context;)Landroid/content/Context;

    move-result-object v0

    .line 1027
    invoke-static {v0}, Le/e/a/UiDialogs;->glassHome24(Landroid/content/Context;)Z

    move-result v1

    if-eqz v1, :cond_9

    const-string v1, "nicoid_glass_main_bars"

    invoke-static {v0, v1}, Le/e/a/UiDialogs;->glassPref27(Landroid/content/Context;Ljava/lang/String;)Z

    move-result v1

    if-eqz v1, :cond_9

    .line 1028
    move-object v1, v0

    check-cast v1, Landroid/app/Activity;

    invoke-static {v1, p0}, Le/e/a/VideoTabInlineController248;->ambientTab37(Landroid/app/Activity;Landroid/view/View;)Landroid/view/View;

    move-result-object p0

    .line 1029
    if-eqz p0, :cond_8

    .line 1030
    if-eqz p1, :cond_7

    array-length v1, p1

    const/4 v2, 0x2

    if-lt v1, v2, :cond_7

    invoke-virtual {p0}, Landroid/view/View;->isShown()Z

    move-result v1

    if-eqz v1, :cond_8

    .line 1031
    const v1, 0x7e02485d

    invoke-virtual {p0, v1}, Landroid/view/View;->getTag(I)Ljava/lang/Object;

    move-result-object v1

    const v3, 0x7e02484e

    invoke-virtual {p0, v3}, Landroid/view/View;->getTag(I)Ljava/lang/Object;

    move-result-object v3

    .line 1032
    instance-of v4, v1, Landroid/graphics/drawable/GradientDrawable;

    if-eqz v4, :cond_6

    instance-of v4, v3, [Ljava/lang/Object;

    if-eqz v4, :cond_6

    check-cast v3, [Ljava/lang/Object;

    const/4 v4, 0x1

    aget-object v5, v3, v4

    invoke-virtual {p0}, Landroid/view/View;->getBackground()Landroid/graphics/drawable/Drawable;

    move-result-object v6

    if-ne v5, v6, :cond_6

    .line 1033
    aget-object v2, v3, v2

    check-cast v2, [I

    .line 1034
    invoke-static {v0}, Le/e/a/ThemeChoice;->isNight(Landroid/content/Context;)Z

    move-result v0

    .line 1035
    if-eqz v0, :cond_1

    const/16 v3, 0x4c

    goto :goto_0

    :cond_1
    const/16 v3, 0x32

    .line 1036
    :goto_0
    const/4 v5, 0x0

    aget v6, p1, v5

    array-length v7, p1

    sub-int/2addr v7, v4

    aget p1, p1, v7

    .line 1037
    or-int v7, v6, p1

    if-nez v7, :cond_2

    return-void

    .line 1038
    :cond_2
    const v7, 0xf8f8f8

    and-int/2addr v6, v7

    aget v8, v2, v5

    invoke-static {v6, v8, v3}, Le/e/a/UiDialogs;->choiceMix(III)I

    move-result v6

    .line 1039
    and-int/2addr p1, v7

    aget v7, v2, v5

    invoke-static {p1, v7, v3}, Le/e/a/UiDialogs;->choiceMix(III)I

    move-result p1

    .line 1040
    invoke-static {v0}, Le/e/a/DialogColors;->ink(Z)I

    move-result v0

    .line 1041
    invoke-static {v0, v6, p1}, Le/e/a/UiDialogs;->choiceReadable(III)Z

    move-result v0

    if-nez v0, :cond_3

    return-void

    .line 1042
    :cond_3
    aget v0, v2, v4

    shl-int/lit8 v0, v0, 0x18

    .line 1043
    const v2, 0xffffff

    and-int/2addr v6, v2

    or-int/2addr v6, v0

    and-int/2addr p1, v2

    or-int/2addr v0, p1

    .line 1044
    const p1, 0x7e02485e

    invoke-virtual {p0, p1}, Landroid/view/View;->getTag(I)Ljava/lang/Object;

    move-result-object v2

    .line 1045
    instance-of v3, v2, [I

    if-eqz v3, :cond_4

    check-cast v2, [I

    aget v3, v2, v5

    if-ne v3, v6, :cond_4

    aget v2, v2, v4

    if-ne v2, v0, :cond_4

    return-void

    .line 1046
    :cond_4
    filled-new-array {v6, v0}, [I

    move-result-object v0

    .line 1047
    check-cast v1, Landroid/graphics/drawable/GradientDrawable;

    .line 1048
    sget-object v2, Landroid/graphics/drawable/GradientDrawable$Orientation;->LEFT_RIGHT:Landroid/graphics/drawable/GradientDrawable$Orientation;

    invoke-virtual {v1}, Landroid/graphics/drawable/GradientDrawable;->getOrientation()Landroid/graphics/drawable/GradientDrawable$Orientation;

    move-result-object v3

    if-eq v3, v2, :cond_5

    invoke-virtual {v1, v2}, Landroid/graphics/drawable/GradientDrawable;->setOrientation(Landroid/graphics/drawable/GradientDrawable$Orientation;)V

    .line 1049
    :cond_5
    invoke-virtual {v1, v0}, Landroid/graphics/drawable/GradientDrawable;->setColors([I)V

    .line 1050
    invoke-virtual {p0, p1, v0}, Landroid/view/View;->setTag(ILjava/lang/Object;)V

    .line 1051
    return-void

    .line 1032
    :cond_6
    return-void

    .line 1030
    :cond_7
    invoke-static {p0}, Le/e/a/UiDialogs;->glassAmbientClear37(Landroid/view/View;)V

    return-void

    .line 1029
    :cond_8
    return-void

    .line 1027
    :cond_9
    return-void
.end method

.method private static glassAmbientClear37(Landroid/view/View;)V
    .registers 5

    .line 1015
    const v0, 0x7e02485e

    invoke-virtual {p0, v0}, Landroid/view/View;->getTag(I)Ljava/lang/Object;

    move-result-object v1

    .line 1016
    instance-of v1, v1, [I

    if-nez v1, :cond_0

    return-void

    .line 1017
    :cond_0
    const/4 v1, 0x0

    invoke-virtual {p0, v0, v1}, Landroid/view/View;->setTag(ILjava/lang/Object;)V

    .line 1018
    const v0, 0x7e02485d

    invoke-virtual {p0, v0}, Landroid/view/View;->getTag(I)Ljava/lang/Object;

    move-result-object v0

    const v1, 0x7e02484e

    invoke-virtual {p0, v1}, Landroid/view/View;->getTag(I)Ljava/lang/Object;

    move-result-object v1

    .line 1019
    instance-of v2, v0, Landroid/graphics/drawable/GradientDrawable;

    if-eqz v2, :cond_1

    instance-of v2, v1, [Ljava/lang/Object;

    if-eqz v2, :cond_1

    check-cast v1, [Ljava/lang/Object;

    const/4 v2, 0x1

    aget-object v3, v1, v2

    invoke-virtual {p0}, Landroid/view/View;->getBackground()Landroid/graphics/drawable/Drawable;

    move-result-object p0

    if-ne v3, p0, :cond_1

    .line 1020
    const/4 p0, 0x2

    aget-object p0, v1, p0

    check-cast p0, [I

    .line 1021
    check-cast v0, Landroid/graphics/drawable/GradientDrawable;

    aget v1, p0, v2

    shl-int/lit8 v1, v1, 0x18

    const/4 v2, 0x0

    aget p0, p0, v2

    const v2, 0xffffff

    and-int/2addr p0, v2

    or-int/2addr v1, p0

    invoke-virtual {v0, v1}, Landroid/graphics/drawable/GradientDrawable;->setColor(I)V

    .line 1023
    :cond_1
    return-void
.end method

.method private static glassApply17(Landroid/app/AlertDialog;Z)V
    .registers 3

    const/4 v0, 0x0

    invoke-static {p0, p1, v0}, Le/e/a/UiDialogs;->glassApply257(Landroid/app/Dialog;ZLandroid/view/View;)V

    return-void
.end method

.method private static glassApply257(Landroid/app/Dialog;ZLandroid/view/View;)V
    .registers 20

    .line 183
    if-eqz p0, :cond_16

    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    invoke-virtual/range {p0 .. p0}, Landroid/app/Dialog;->isShowing()Z

    move-result v0

    if-eqz v0, :cond_16

    invoke-static/range {p0 .. p0}, Le/e/a/UiDialogs;->glassAlready18(Landroid/app/Dialog;)Z

    move-result v0

    if-nez v0, :cond_16

    .line 185
    :try_start_0
    invoke-virtual/range {p0 .. p0}, Landroid/app/Dialog;->getContext()Landroid/content/Context;

    move-result-object v0

    invoke-static {v0}, Le/e/a/UiDialogs;->owner(Landroid/content/Context;)Landroid/content/Context;

    move-result-object v0

    .line 186
    if-eqz v0, :cond_14

    if-nez p1, :cond_0

    invoke-static {v0}, Le/e/a/UiDialogs;->glassEnabled17(Landroid/content/Context;)Z

    move-result v1

    if-eqz v1, :cond_14

    .line 187
    :cond_0
    invoke-virtual/range {p0 .. p0}, Landroid/app/Dialog;->getWindow()Landroid/view/Window;

    move-result-object v3

    .line 188
    if-eqz v3, :cond_13

    invoke-virtual {v3}, Landroid/view/Window;->isFloating()Z

    move-result v1

    if-eqz v1, :cond_13

    .line 189
    move-object/from16 v2, p0

    invoke-static {v2}, Le/e/a/UiDialogs;->glassTrack257(Landroid/app/Dialog;)V

    invoke-virtual {v3}, Landroid/view/Window;->getDecorView()Landroid/view/View;

    move-result-object v4

    .line 190
    const v1, 0x1020002

    invoke-virtual {v4, v1}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    move-result-object v1

    .line 191
    if-eqz v1, :cond_12

    const/16 v2, 0x200

    filled-new-array {v2}, [I

    move-result-object v2

    const/4 v5, 0x0

    invoke-static {v1, v5, v2}, Le/e/a/UiDialogs;->glassSafe17(Landroid/view/View;I[I)Z

    move-result v2

    if-eqz v2, :cond_12

    .line 192
    new-instance v2, Ljava/lang/ref/WeakReference;

    invoke-direct {v2, v3}, Ljava/lang/ref/WeakReference;-><init>(Ljava/lang/Object;)V

    const v6, 0x7e024864

    invoke-virtual {v4, v6, v2}, Landroid/view/View;->setTag(ILjava/lang/Object;)V

    .line 193
    invoke-virtual {v4}, Landroid/view/View;->getBackground()Landroid/graphics/drawable/Drawable;

    move-result-object v2

    .line 194
    if-nez v2, :cond_1

    return-void

    .line 195
    :cond_1
    move-object/from16 v16, v2

    new-instance v6, Landroid/graphics/Rect;

    invoke-direct {v6}, Landroid/graphics/Rect;-><init>()V

    .line 196
    invoke-virtual {v2, v6}, Landroid/graphics/drawable/Drawable;->getPadding(Landroid/graphics/Rect;)Z

    .line 197
    iget v7, v6, Landroid/graphics/Rect;->left:I

    iget v8, v6, Landroid/graphics/Rect;->top:I

    or-int/2addr v7, v8

    iget v8, v6, Landroid/graphics/Rect;->right:I

    or-int/2addr v7, v8

    iget v8, v6, Landroid/graphics/Rect;->bottom:I

    or-int/2addr v7, v8

    if-gez v7, :cond_2

    return-void

    .line 198
    :cond_2
    invoke-static {v0}, Le/e/a/ThemeChoice;->isNight(Landroid/content/Context;)Z

    move-result v7

    .line 199
    invoke-static {v0}, Le/e/a/UiDialogs;->surface(Landroid/content/Context;)I

    move-result v8

    .line 200
    invoke-static {v7}, Le/e/a/DialogColors;->ink(Z)I

    move-result v9

    .line 201
    move-object/from16 v2, p0

    invoke-static {v2}, Le/e/a/UiDialogs;->glassParent257(Landroid/app/Dialog;)Landroid/view/View;

    move-result-object v11

    const/4 v13, 0x0

    if-nez v11, :cond_3

    invoke-static {v0, v4}, Le/e/a/UiDialogs;->glassSettingList21(Landroid/content/Context;Landroid/view/View;)Landroid/view/View;

    move-result-object v11

    goto :goto_0

    :cond_3
    const/4 v13, 0x1

    invoke-static {v0}, Le/e/a/UiDialogs;->glassMaySample24(Landroid/content/Context;)Z

    move-result v2

    if-nez v2, :cond_4

    const/4 v11, 0x0

    :cond_4
    :goto_0
    invoke-static {v0}, Le/e/a/UiDialogs;->glassStrength22(Landroid/content/Context;)I

    move-result v10

    .line 203
    if-nez v13, :cond_5

    if-eqz v11, :cond_6

    invoke-static {v0}, Le/e/a/UiDialogs;->glassHome24(Landroid/content/Context;)Z

    move-result v12

    if-eqz v12, :cond_6

    :cond_5
    move v12, v5

    goto :goto_1

    :cond_6
    invoke-static {v3, v0}, Le/e/a/UiDialogs;->glassRadius17(Landroid/view/Window;Landroid/content/Context;)I

    move-result v12

    .line 204
    :goto_1
    if-nez v12, :cond_7

    if-eqz v11, :cond_7

    if-lez v10, :cond_7

    const/4 v14, 0x1

    goto :goto_2

    :cond_7
    move v14, v5

    .line 205
    :goto_2
    if-gtz v12, :cond_8

    if-nez v14, :cond_8

    move v15, v5

    goto :goto_3

    :cond_8
    const/4 v15, 0x1

    .line 207
    :goto_3
    if-eqz v15, :cond_9

    move v15, v10

    goto :goto_4

    :cond_9
    move v15, v5

    :goto_4
    invoke-static {v7, v15}, Le/e/a/UiDialogs;->glassTint23(ZI)I

    move-result v15

    .line 208
    const/high16 v13, -0x1000000

    invoke-static {v8, v13, v15}, Le/e/a/UiDialogs;->choiceMix(III)I

    move-result v5

    .line 209
    const/4 v13, -0x1

    invoke-static {v8, v13, v15}, Le/e/a/UiDialogs;->choiceMix(III)I

    move-result v2

    .line 210
    invoke-static {v9, v5, v2}, Le/e/a/UiDialogs;->choiceReadable(III)Z

    move-result v2

    if-nez v2, :cond_a

    .line 211
    nop

    .line 212
    const/16 v15, 0xf9

    const/high16 v2, -0x1000000

    invoke-static {v8, v2, v15}, Le/e/a/UiDialogs;->choiceMix(III)I

    move-result v2

    .line 213
    invoke-static {v8, v13, v15}, Le/e/a/UiDialogs;->choiceMix(III)I

    move-result v5

    .line 214
    invoke-static {v9, v2, v5}, Le/e/a/UiDialogs;->choiceReadable(III)Z

    move-result v2

    if-nez v2, :cond_a

    return-void

    .line 218
    :cond_a
    invoke-static {v0}, Le/e/a/UiDialogs;->glassEdgeEnabled22(Landroid/content/Context;)Z

    move-result v2

    if-eqz v2, :cond_b

    invoke-static {v7}, Le/e/a/UiDialogs;->glassEdge20(Z)I

    move-result v2

    move v9, v2

    goto :goto_5

    :cond_b
    const/4 v9, 0x0

    .line 219
    :goto_5
    invoke-static {v0, v8, v15, v9, v6}, Le/e/a/UiDialogs;->glassFace17(Landroid/content/Context;IIILandroid/graphics/Rect;)Landroid/graphics/drawable/Drawable;

    move-result-object v2

    .line 220
    new-instance v5, Landroid/graphics/Rect;

    invoke-direct {v5}, Landroid/graphics/Rect;-><init>()V

    .line 221
    invoke-virtual {v2, v5}, Landroid/graphics/drawable/Drawable;->getPadding(Landroid/graphics/Rect;)Z

    .line 222
    invoke-virtual {v6, v5}, Landroid/graphics/Rect;->equals(Ljava/lang/Object;)Z

    move-result v5

    if-eqz v5, :cond_11

    invoke-static {v0}, Le/e/a/UiDialogs;->glassHome24(Landroid/content/Context;)Z

    move-result v5

    if-nez v5, :cond_c

    .line 223
    invoke-virtual/range {v16 .. v16}, Landroid/graphics/drawable/Drawable;->getMinimumWidth()I

    move-result v5

    invoke-virtual {v2}, Landroid/graphics/drawable/Drawable;->getMinimumWidth()I

    move-result v13

    if-ne v5, v13, :cond_11

    .line 224
    invoke-virtual/range {v16 .. v16}, Landroid/graphics/drawable/Drawable;->getMinimumHeight()I

    move-result v5

    invoke-virtual {v2}, Landroid/graphics/drawable/Drawable;->getMinimumHeight()I

    move-result v13

    if-eq v5, v13, :cond_c

    goto :goto_8

    .line 225
    :cond_c
    if-lez v12, :cond_f

    invoke-static {v3, v12}, Le/e/a/UiDialogs;->glassNative17(Landroid/view/Window;I)Z

    move-result v5

    if-nez v5, :cond_f

    .line 226
    if-eqz v11, :cond_d

    if-lez v10, :cond_d

    const/4 v13, 0x1

    goto :goto_6

    :cond_d
    const/4 v13, 0x0

    .line 227
    :goto_6
    if-nez v13, :cond_e

    const/4 v2, 0x0

    invoke-static {v7, v2}, Le/e/a/UiDialogs;->glassTint20(ZZ)I

    move-result v5

    invoke-static {v15, v5}, Ljava/lang/Math;->max(II)I

    move-result v2

    invoke-static {v0, v8, v2, v9, v6}, Le/e/a/UiDialogs;->glassFace17(Landroid/content/Context;IIILandroid/graphics/Rect;)Landroid/graphics/drawable/Drawable;

    move-result-object v2

    :cond_e
    move v14, v13

    .line 229
    :cond_f
    invoke-virtual {v3, v2}, Landroid/view/Window;->setBackgroundDrawable(Landroid/graphics/drawable/Drawable;)V

    .line 230
    const v0, 0x7e024818

    invoke-virtual {v4, v0, v2}, Landroid/view/View;->setTag(ILjava/lang/Object;)V

    .line 231
    if-eqz p2, :cond_10

    invoke-static/range {p2 .. p2}, Le/e/a/UiDialogs;->glassClearPanel257(Landroid/view/View;)V

    goto :goto_7

    :cond_10
    const/4 v2, 0x0

    invoke-static {v1, v2}, Le/e/a/UiDialogs;->glassClear17(Landroid/view/View;I)V

    .line 232
    invoke-static {v1}, Le/e/a/UiDialogs;->glassDialogControls36(Landroid/view/View;)V

    .line 233
    :goto_7
    if-eqz v14, :cond_15

    move-object/from16 v2, p0

    move v7, v8

    move-object v5, v11

    move v8, v15

    invoke-static/range {v2 .. v10}, Le/e/a/UiDialogs;->glassBind22(Landroid/app/Dialog;Landroid/view/Window;Landroid/view/View;Landroid/view/View;Landroid/graphics/Rect;IIII)V
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_1
    .catch Ljava/lang/LinkageError; {:try_start_0 .. :try_end_0} :catch_0

    goto :goto_9

    .line 224
    :cond_11
    :goto_8
    return-void

    .line 191
    :cond_12
    return-void

    .line 188
    :cond_13
    return-void

    .line 186
    :cond_14
    return-void

    .line 234
    :catch_0
    move-exception v0

    goto :goto_9

    :catch_1
    move-exception v0

    :goto_9
    nop

    .line 235
    :cond_15
    return-void

    .line 183
    :cond_16
    return-void
.end method

.method private static glassBackdrop24(Landroid/content/Context;Landroid/view/View;IIIII[ILandroid/graphics/Rect;)Landroid/graphics/drawable/Drawable;
    .registers 19

    .line 419
    const/4 v9, 0x0

    move-object v0, p0

    move-object v1, p1

    move v2, p2

    move v3, p3

    move v4, p4

    move v5, p5

    move/from16 v6, p6

    move-object/from16 v7, p7

    move-object/from16 v8, p8

    invoke-static/range {v0 .. v9}, Le/e/a/UiDialogs;->glassBackdrop27(Landroid/content/Context;Landroid/view/View;IIIII[ILandroid/graphics/Rect;Z)Landroid/graphics/drawable/Drawable;

    move-result-object p0

    return-object p0
.end method

.method private static glassBackdrop257(Landroid/content/Context;Landroid/view/View;IIIII[ILandroid/graphics/Rect;)Landroid/graphics/drawable/Drawable;
    .registers 16

    const v0, 0x7e024871

    invoke-virtual {p1, v0}, Landroid/view/View;->getTag(I)Ljava/lang/Object;

    move-result-object v0

    if-eqz v0, :cond_0

    instance-of v1, v0, Ljava/lang/ref/WeakReference;

    if-eqz v1, :cond_1

    check-cast v0, Ljava/lang/ref/WeakReference;

    invoke-virtual {v0}, Ljava/lang/ref/WeakReference;->get()Ljava/lang/Object;

    move-result-object v0

    instance-of v1, v0, Landroid/view/Window;

    if-eqz v1, :cond_1

    check-cast v0, Landroid/view/Window;

    invoke-virtual {v0}, Landroid/view/Window;->getAttributes()Landroid/view/WindowManager$LayoutParams;

    move-result-object v0

    iget v0, v0, Landroid/view/WindowManager$LayoutParams;->flags:I

    and-int/lit16 v0, v0, 0x2000

    if-nez v0, :cond_1

    const/16 v0, 0x200

    filled-new-array {v0}, [I

    move-result-object v0

    const/4 v1, 0x0

    invoke-static {p1, v1, v0}, Le/e/a/UiDialogs;->glassStatic24(Landroid/view/View;I[I)Z

    move-result v0

    if-eqz v0, :cond_1

    const/4 v0, 0x3

    aget v0, p7, v0

    if-lez v0, :cond_1

    invoke-static {p1, p2, p3, p4, p5}, Le/e/a/UiDialogs;->glassOverlap258(Landroid/view/View;IIII)Z

    move-result v0

    if-eqz v0, :cond_1

    invoke-static/range {p0 .. p8}, Le/e/a/UiDialogs;->glassModal258(Landroid/content/Context;Landroid/view/View;IIIII[ILandroid/graphics/Rect;)Landroid/graphics/drawable/Drawable;

    move-result-object v0

    return-object v0

    :cond_0
    invoke-static/range {p0 .. p8}, Le/e/a/UiDialogs;->glassBackdrop24(Landroid/content/Context;Landroid/view/View;IIIII[ILandroid/graphics/Rect;)Landroid/graphics/drawable/Drawable;

    move-result-object v0

    return-object v0

    :cond_1
    const/4 v0, 0x0

    aget v1, p7, v0

    const/4 v0, 0x1

    aget v2, p7, v0

    const/4 v0, 0x2

    aget v3, p7, v0

    invoke-static {p0, v1, v2, v3, p8}, Le/e/a/UiDialogs;->glassFace17(Landroid/content/Context;IIILandroid/graphics/Rect;)Landroid/graphics/drawable/Drawable;

    move-result-object v0

    return-object v0
.end method

.method private static glassBackdrop27(Landroid/content/Context;Landroid/view/View;IIIII[ILandroid/graphics/Rect;Z)Landroid/graphics/drawable/Drawable;
    .registers 21

    move-object/from16 v0, p0

    move-object/from16 v1, p1

    move/from16 v2, p2

    move/from16 v3, p3

    move/from16 v4, p4

    move/from16 v5, p5

    move/from16 v6, p6

    move-object/from16 v7, p7

    move-object/from16 v8, p8

    move/from16 v9, p9

    const/4 v10, 0x0

    invoke-static/range {v0 .. v10}, Le/e/a/UiDialogs;->glassCompose258(Landroid/content/Context;Landroid/view/View;IIIII[ILandroid/graphics/Rect;ZZ)Landroid/graphics/drawable/Drawable;

    move-result-object v0

    return-object v0
.end method

.method private static glassBar27(Landroid/view/View;ZIIII)V
    .registers 28

    .line 812
    move-object/from16 v0, p0

    move/from16 v1, p2

    move/from16 v2, p3

    move/from16 v3, p4

    move/from16 v4, p5

    if-nez v0, :cond_0

    return-void

    .line 813
    :cond_0
    invoke-virtual {v0}, Landroid/view/View;->getBackground()Landroid/graphics/drawable/Drawable;

    move-result-object v5

    .line 814
    invoke-static {v0, v5}, Le/e/a/UiDialogs;->glassBarOriginal27(Landroid/view/View;Landroid/graphics/drawable/Drawable;)Landroid/graphics/drawable/Drawable;

    move-result-object v6

    .line 815
    const v7, 0x7e02484e

    invoke-virtual {v0, v7}, Landroid/view/View;->getTag(I)Ljava/lang/Object;

    move-result-object v8

    .line 816
    const v9, 0x7e02485e

    const v10, 0x7e02485d

    const/4 v11, 0x0

    if-nez p1, :cond_3

    .line 817
    instance-of v1, v8, [Ljava/lang/Object;

    if-eqz v1, :cond_2

    .line 818
    if-eq v5, v6, :cond_1

    invoke-static {v0, v6}, Le/e/a/UiDialogs;->glassSetView24(Landroid/view/View;Landroid/graphics/drawable/Drawable;)V

    .line 819
    :cond_1
    invoke-virtual {v0, v7, v11}, Landroid/view/View;->setTag(ILjava/lang/Object;)V

    .line 820
    invoke-virtual {v0, v10, v11}, Landroid/view/View;->setTag(ILjava/lang/Object;)V

    .line 821
    invoke-virtual {v0, v9, v11}, Landroid/view/View;->setTag(ILjava/lang/Object;)V

    .line 823
    :cond_2
    return-void

    .line 825
    :cond_3
    instance-of v12, v8, [Ljava/lang/Object;

    const/4 v14, 0x2

    const/4 v15, 0x0

    const/16 p1, 0x3

    const/4 v13, 0x1

    if-eqz v12, :cond_4

    .line 826
    check-cast v8, [Ljava/lang/Object;

    .line 827
    aget-object v12, v8, v14

    check-cast v12, [I

    .line 828
    aget-object v8, v8, v13

    if-ne v8, v5, :cond_4

    aget v5, v12, v15

    if-ne v5, v1, :cond_4

    aget v5, v12, v13

    if-ne v5, v2, :cond_4

    aget v5, v12, v14

    if-ne v5, v3, :cond_4

    aget v5, v12, p1

    if-ne v5, v4, :cond_4

    return-void

    .line 830
    :cond_4
    new-instance v5, Landroid/graphics/drawable/GradientDrawable;

    invoke-direct {v5}, Landroid/graphics/drawable/GradientDrawable;-><init>()V

    .line 831
    shl-int/lit8 v8, v2, 0x18

    const v12, 0xffffff

    and-int/2addr v12, v1

    or-int/2addr v8, v12

    invoke-virtual {v5, v8}, Landroid/graphics/drawable/GradientDrawable;->setColor(I)V

    .line 832
    invoke-virtual {v0}, Landroid/view/View;->getContext()Landroid/content/Context;

    move-result-object v8

    const/16 v12, 0xd

    invoke-static {v8, v12}, Le/e/a/PanelUi;->dp(Landroid/content/Context;I)I

    move-result v8

    .line 833
    if-ne v4, v13, :cond_5

    move v12, v15

    goto :goto_0

    :cond_5
    move v12, v8

    :goto_0
    if-ne v4, v14, :cond_6

    move v8, v15

    .line 834
    :cond_6
    int-to-float v12, v12

    int-to-float v8, v8

    move/from16 v16, v14

    const/16 v14, 0x8

    new-array v14, v14, [F

    aput v12, v14, v15

    aput v12, v14, v13

    aput v12, v14, v16

    aput v12, v14, p1

    const/4 v12, 0x4

    aput v8, v14, v12

    const/16 v16, 0x5

    aput v8, v14, v16

    const/16 v16, 0x6

    aput v8, v14, v16

    const/16 v16, 0x7

    aput v8, v14, v16

    invoke-virtual {v5, v14}, Landroid/graphics/drawable/GradientDrawable;->setCornerRadii([F)V

    .line 835
    if-eqz v3, :cond_7

    invoke-virtual {v0}, Landroid/view/View;->getContext()Landroid/content/Context;

    move-result-object v8

    invoke-static {v8, v13}, Le/e/a/PanelUi;->dp(Landroid/content/Context;I)I

    move-result v8

    invoke-static {v13, v8}, Ljava/lang/Math;->max(II)I

    move-result v8

    invoke-virtual {v5, v8, v3}, Landroid/graphics/drawable/GradientDrawable;->setStroke(II)V

    .line 836
    :cond_7
    if-nez v4, :cond_8

    invoke-virtual {v0}, Landroid/view/View;->getContext()Landroid/content/Context;

    move-result-object v8

    invoke-static {v8, v12}, Le/e/a/PanelUi;->dp(Landroid/content/Context;I)I

    move-result v15

    :cond_8
    move/from16 v18, v15

    .line 838
    if-nez v18, :cond_9

    move-object v8, v5

    goto :goto_1

    :cond_9
    new-instance v16, Landroid/graphics/drawable/InsetDrawable;

    const/16 v19, 0x0

    const/16 v21, 0x0

    move/from16 v20, v18

    move-object/from16 v17, v5

    invoke-direct/range {v16 .. v21}, Landroid/graphics/drawable/InsetDrawable;-><init>(Landroid/graphics/drawable/Drawable;IIII)V

    move-object/from16 v8, v16

    .line 839
    :goto_1
    invoke-static {v0, v8}, Le/e/a/UiDialogs;->glassSetView24(Landroid/view/View;Landroid/graphics/drawable/Drawable;)V

    .line 840
    invoke-virtual {v0, v10, v5}, Landroid/view/View;->setTag(ILjava/lang/Object;)V

    .line 841
    invoke-virtual {v0, v9, v11}, Landroid/view/View;->setTag(ILjava/lang/Object;)V

    .line 842
    filled-new-array/range {p2 .. p5}, [I

    move-result-object v1

    filled-new-array {v6, v8, v1}, [Ljava/lang/Object;

    move-result-object v1

    invoke-virtual {v0, v7, v1}, Landroid/view/View;->setTag(ILjava/lang/Object;)V

    .line 843
    return-void
.end method

.method private static glassBarOriginal27(Landroid/view/View;Landroid/graphics/drawable/Drawable;)Landroid/graphics/drawable/Drawable;
    .registers 3

    .line 754
    const v0, 0x7e02484e

    invoke-virtual {p0, v0}, Landroid/view/View;->getTag(I)Ljava/lang/Object;

    move-result-object p0

    .line 755
    instance-of v0, p0, [Ljava/lang/Object;

    if-eqz v0, :cond_0

    check-cast p0, [Ljava/lang/Object;

    const/4 v0, 0x1

    aget-object v0, p0, v0

    if-ne v0, p1, :cond_0

    .line 756
    const/4 p1, 0x0

    aget-object p0, p0, p1

    check-cast p0, Landroid/graphics/drawable/Drawable;

    return-object p0

    .line 757
    :cond_0
    return-object p1
.end method

.method public static glassBars27(Landroid/app/Activity;Landroid/view/View;Landroid/view/View;)V
    .registers 14

    .line 845
    invoke-static {p0}, Le/e/a/UiDialogs;->glassHome24(Landroid/content/Context;)Z

    move-result p1

    if-eqz p1, :cond_f

    if-eqz p2, :cond_f

    .line 847
    :try_start_0
    const-string p1, "nicoid_glass_main_bars"

    invoke-static {p0, p1}, Le/e/a/UiDialogs;->glassPref27(Landroid/content/Context;Ljava/lang/String;)Z

    move-result v1

    if-nez v1, :cond_0

    move-object v0, p2

    const/4 v2, 0x0

    const/4 v3, 0x0

    const/4 v4, 0x0

    const/4 v5, 0x0

    const/4 v7, 0x0

    goto/16 :goto_7

    .line 848
    :cond_0
    invoke-static {p0}, Le/e/a/ThemeChoice;->isNight(Landroid/content/Context;)Z

    move-result p1

    .line 849
    invoke-static {p0}, Le/e/a/UiDialogs;->surface(Landroid/content/Context;)I

    move-result v0

    invoke-static {p1}, Le/e/a/DialogColors;->ink(Z)I

    move-result v2

    .line 850
    if-eqz p1, :cond_1

    const/16 v3, 0xb9

    goto :goto_0

    :cond_1
    const/16 v3, 0xce

    .line 851
    :goto_0
    const/high16 v4, -0x1000000

    invoke-static {v0, v4, v3}, Le/e/a/UiDialogs;->choiceMix(III)I

    move-result v5

    const/4 v6, -0x1

    invoke-static {v0, v6, v3}, Le/e/a/UiDialogs;->choiceMix(III)I

    move-result v7

    invoke-static {v2, v5, v7}, Le/e/a/UiDialogs;->choiceReadable(III)Z

    move-result v5

    if-nez v5, :cond_2

    .line 852
    const/16 v3, 0xde

    .line 853
    :cond_2
    invoke-static {p0}, Le/e/a/UiDialogs;->glassEdgeEnabled22(Landroid/content/Context;)Z

    move-result v5

    const/4 v7, 0x0

    if-eqz v5, :cond_4

    if-eqz p1, :cond_3

    const v5, 0x35ffffff

    goto :goto_1

    :cond_3
    const/high16 v5, 0x26000000

    goto :goto_1

    :cond_4
    move v5, v7

    .line 854
    :goto_1
    if-eqz v1, :cond_5

    invoke-static {p0}, Le/e/a/MultiTabPlacement;->prefs(Landroid/content/Context;)Landroid/content/SharedPreferences;

    move-result-object v8

    invoke-static {v8}, Le/e/a/MultiTabPlacement;->layout(Landroid/content/SharedPreferences;)I

    move-result v8

    goto :goto_2

    :cond_5
    move v8, v6

    .line 855
    :goto_2
    const/4 v9, 0x1

    if-eqz v8, :cond_7

    const/4 v10, 0x4

    if-eq v8, v10, :cond_7

    if-eq v8, v9, :cond_6

    const/4 v10, 0x5

    if-eq v8, v10, :cond_6

    move v8, v7

    goto :goto_3

    :cond_6
    const/4 v8, 0x2

    goto :goto_3

    :cond_7
    move v8, v9

    .line 856
    :goto_3
    if-eqz v1, :cond_8

    invoke-static {p0}, Le/e/a/VideoTabInlineController248;->videoChromeActive(Landroid/app/Activity;)Z

    move-result v10

    if-eqz v10, :cond_8

    move v7, v9

    .line 857
    :cond_8
    if-eqz v7, :cond_c

    .line 858
    invoke-static {p0}, Le/e/a/UiDialogs;->surface(Landroid/content/Context;)I

    move-result v0

    .line 859
    if-eqz p1, :cond_9

    const/16 v3, 0x9b

    goto :goto_4

    :cond_9
    const/16 v3, 0xb7

    .line 860
    :goto_4
    invoke-static {v0, v4, v3}, Le/e/a/UiDialogs;->choiceMix(III)I

    move-result v4

    invoke-static {v0, v6, v3}, Le/e/a/UiDialogs;->choiceMix(III)I

    move-result v6

    invoke-static {v2, v4, v6}, Le/e/a/UiDialogs;->choiceReadable(III)Z

    move-result v2

    if-nez v2, :cond_b

    .line 861
    if-eqz p1, :cond_a

    const/16 p1, 0xaf

    goto :goto_5

    :cond_a
    const/16 p1, 0xcf

    :goto_5
    move v3, p1

    move v2, v0

    goto :goto_6

    .line 860
    :cond_b
    move v2, v0

    goto :goto_6

    .line 857
    :cond_c
    move v2, v0

    .line 863
    :goto_6
    move-object v0, p2

    move v4, v5

    move v5, v8

    :goto_7
    invoke-static/range {v0 .. v5}, Le/e/a/UiDialogs;->glassBar27(Landroid/view/View;ZIIII)V

    .line 864
    invoke-static {p0}, Le/e/a/VideoTabInlineController248;->infoGlassButton35(Landroid/app/Activity;)Landroid/widget/Button;

    move-result-object p0

    if-eqz v7, :cond_d

    if-nez p0, :cond_e

    .line 865
    :cond_d
    invoke-static {v0}, Le/e/a/UiDialogs;->glassAmbientClear37(Landroid/view/View;)V

    .line 866
    :cond_e
    invoke-static {v0, v1}, Le/e/a/UiDialogs;->glassUnderlines34(Landroid/view/View;Z)V

    .line 867
    invoke-static {p0, v1}, Le/e/a/UiDialogs;->glassInfoButton35(Landroid/widget/Button;Z)V
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_1
    .catch Ljava/lang/LinkageError; {:try_start_0 .. :try_end_0} :catch_0

    goto :goto_8

    .line 868
    :catch_0
    move-exception v0

    goto :goto_8

    :catch_1
    move-exception v0

    :goto_8
    nop

    .line 869
    return-void

    .line 845
    :cond_f
    return-void
.end method

.method private static glassBind22(Landroid/app/Dialog;Landroid/view/Window;Landroid/view/View;Landroid/view/View;Landroid/graphics/Rect;IIII)V
    .registers 10

    .line 282
    invoke-static {p2}, Le/e/a/UiDialogs;->glassDetach21(Landroid/view/View;)V

    .line 283
    new-instance v0, Le/e/a/UiDialogs$0;

    invoke-direct {v0}, Le/e/a/UiDialogs$0;-><init>()V

    .line 284
    filled-new-array {p5, p6, p7, p8}, [I

    move-result-object p5

    new-instance p6, Ljava/lang/ref/WeakReference;

    invoke-direct {p6, p0}, Ljava/lang/ref/WeakReference;-><init>(Ljava/lang/Object;)V

    const/16 p0, 0x8

    new-array p0, p0, [Ljava/lang/Object;

    const/4 p7, 0x0

    new-instance p8, Ljava/lang/ref/WeakReference;

    invoke-direct {p8, p3}, Ljava/lang/ref/WeakReference;-><init>(Ljava/lang/Object;)V

    aput-object p8, p0, p7

    const p8, 0x7e024871

    invoke-virtual {p3, p8}, Landroid/view/View;->getTag(I)Ljava/lang/Object;

    move-result-object p8

    const/4 p7, 0x7

    aput-object p8, p0, p7

    const/4 p3, 0x1

    aput-object v0, p0, p3

    const/4 p3, 0x2

    aput-object p1, p0, p3

    const/4 p1, 0x3

    aput-object p4, p0, p1

    const/4 p1, 0x4

    aput-object p5, p0, p1

    const/4 p1, 0x5

    aput-object p6, p0, p1

    const/4 p1, -0x1

    filled-new-array {p1, p1, p1, p1}, [I

    move-result-object p1

    const/4 p3, 0x6

    aput-object p1, p0, p3

    const p1, 0x7e024830

    invoke-virtual {p2, p1, p0}, Landroid/view/View;->setTag(ILjava/lang/Object;)V

    .line 285
    invoke-virtual {p2, v0}, Landroid/view/View;->addOnAttachStateChangeListener(Landroid/view/View$OnAttachStateChangeListener;)V

    .line 286
    invoke-virtual {p2, v0}, Landroid/view/View;->addOnLayoutChangeListener(Landroid/view/View$OnLayoutChangeListener;)V

    .line 287
    invoke-static {p2}, Le/e/a/UiDialogs;->glassCrop22(Landroid/view/View;)V

    .line 288
    return-void
.end method

.method private static glassBlend23([I[II)V
    .registers 11

    .line 287
    const/16 v0, 0x64

    if-lt p2, v0, :cond_0

    return-void

    .line 288
    :cond_0
    const/4 v1, 0x0

    if-gtz p2, :cond_1

    .line 289
    array-length p2, p0

    invoke-static {p1, v1, p0, v1, p2}, Ljava/lang/System;->arraycopy(Ljava/lang/Object;ILjava/lang/Object;II)V

    .line 290
    return-void

    .line 292
    :cond_1
    rsub-int/lit8 v2, p2, 0x64

    .line 293
    nop

    :goto_0
    array-length v3, p0

    if-lt v1, v3, :cond_2

    .line 300
    return-void

    .line 294
    :cond_2
    aget v3, p0, v1

    aget v4, p1, v1

    .line 295
    ushr-int/lit8 v5, v3, 0x10

    and-int/lit16 v5, v5, 0xff

    mul-int v5, v5, p2

    ushr-int/lit8 v6, v4, 0x10

    and-int/lit16 v6, v6, 0xff

    mul-int v6, v6, v2

    add-int/2addr v5, v6

    add-int/lit8 v5, v5, 0x32

    div-int/2addr v5, v0

    .line 296
    ushr-int/lit8 v6, v3, 0x8

    and-int/lit16 v6, v6, 0xff

    mul-int v6, v6, p2

    ushr-int/lit8 v7, v4, 0x8

    and-int/lit16 v7, v7, 0xff

    mul-int v7, v7, v2

    add-int/2addr v6, v7

    add-int/lit8 v6, v6, 0x32

    div-int/2addr v6, v0

    .line 297
    and-int/lit16 v3, v3, 0xff

    mul-int v3, v3, p2

    and-int/lit16 v4, v4, 0xff

    mul-int v4, v4, v2

    add-int/2addr v3, v4

    add-int/lit8 v3, v3, 0x32

    div-int/2addr v3, v0

    .line 298
    const/high16 v4, -0x1000000

    shl-int/lit8 v5, v5, 0x10

    or-int/2addr v5, v4

    shl-int/lit8 v6, v6, 0x8

    or-int/2addr v5, v6

    or-int/2addr v5, v3

    aput v5, p0, v1

    .line 293
    add-int/lit8 v1, v1, 0x1

    goto :goto_0
.end method

.method private static glassBox22([I[IIIIZ)V
    .registers 22

    .line 301
    move/from16 v0, p4

    if-eqz p5, :cond_0

    move/from16 v1, p3

    goto :goto_0

    :cond_0
    move/from16 v1, p2

    :goto_0
    if-eqz p5, :cond_1

    move/from16 v2, p2

    goto :goto_1

    :cond_1
    move/from16 v2, p3

    :goto_1
    const/4 v3, 0x1

    if-eqz p5, :cond_2

    const/4 v4, 0x1

    goto :goto_2

    :cond_2
    move/from16 v4, p2

    .line 302
    :goto_2
    mul-int/lit8 v5, v0, 0x2

    add-int/2addr v5, v3

    .line 303
    const/4 v6, 0x0

    const/4 v7, 0x0

    :goto_3
    if-lt v7, v1, :cond_3

    .line 319
    return-void

    .line 304
    :cond_3
    if-eqz p5, :cond_4

    mul-int v8, v7, p2

    goto :goto_4

    :cond_4
    move v8, v7

    .line 305
    :goto_4
    nop

    .line 306
    neg-int v9, v0

    const/4 v10, 0x0

    const/4 v11, 0x0

    const/4 v12, 0x0

    :goto_5
    if-le v9, v0, :cond_6

    .line 310
    const/4 v9, 0x0

    :goto_6
    if-lt v9, v2, :cond_5

    .line 303
    add-int/lit8 v7, v7, 0x1

    goto :goto_3

    .line 311
    :cond_5
    mul-int v13, v9, v4

    add-int/2addr v13, v8

    div-int v14, v10, v5

    shl-int/lit8 v14, v14, 0x10

    const/high16 v15, -0x1000000

    or-int/2addr v14, v15

    div-int v15, v11, v5

    shl-int/lit8 v15, v15, 0x8

    or-int/2addr v14, v15

    div-int v15, v12, v5

    or-int/2addr v14, v15

    aput v14, p1, v13

    .line 312
    sub-int v13, v9, v0

    invoke-static {v6, v13}, Ljava/lang/Math;->max(II)I

    move-result v13

    mul-int v13, v13, v4

    add-int/2addr v13, v8

    aget v13, p0, v13

    .line 313
    add-int/lit8 v14, v2, -0x1

    add-int v15, v9, v0

    add-int/2addr v15, v3

    invoke-static {v14, v15}, Ljava/lang/Math;->min(II)I

    move-result v14

    mul-int v14, v14, v4

    add-int/2addr v14, v8

    aget v14, p0, v14

    .line 314
    ushr-int/lit8 v15, v14, 0x10

    and-int/lit16 v15, v15, 0xff

    ushr-int/lit8 v3, v13, 0x10

    and-int/lit16 v3, v3, 0xff

    sub-int/2addr v15, v3

    add-int/2addr v10, v15

    .line 315
    ushr-int/lit8 v3, v14, 0x8

    and-int/lit16 v3, v3, 0xff

    ushr-int/lit8 v15, v13, 0x8

    and-int/lit16 v15, v15, 0xff

    sub-int/2addr v3, v15

    add-int/2addr v11, v3

    .line 316
    and-int/lit16 v14, v14, 0xff

    and-int/lit16 v13, v13, 0xff

    sub-int/2addr v14, v13

    add-int/2addr v12, v14

    .line 310
    add-int/lit8 v9, v9, 0x1

    const/4 v3, 0x1

    goto :goto_6

    .line 307
    :cond_6
    add-int/lit8 v3, v2, -0x1

    invoke-static {v6, v9}, Ljava/lang/Math;->max(II)I

    move-result v13

    invoke-static {v3, v13}, Ljava/lang/Math;->min(II)I

    move-result v3

    mul-int v3, v3, v4

    add-int/2addr v3, v8

    aget v3, p0, v3

    .line 308
    ushr-int/lit8 v13, v3, 0x10

    and-int/lit16 v13, v13, 0xff

    add-int/2addr v10, v13

    ushr-int/lit8 v13, v3, 0x8

    and-int/lit16 v13, v13, 0xff

    add-int/2addr v11, v13

    and-int/lit16 v3, v3, 0xff

    add-int/2addr v12, v3

    .line 306
    add-int/lit8 v9, v9, 0x1

    const/4 v3, 0x1

    goto :goto_5
.end method

.method private static glassCheck20(Landroid/content/Context;Ljava/lang/String;IZ)Landroid/widget/CheckBox;
    .registers 5

    .line 233
    new-instance v0, Landroid/widget/CheckBox;

    invoke-direct {v0, p0}, Landroid/widget/CheckBox;-><init>(Landroid/content/Context;)V

    .line 234
    invoke-virtual {v0, p1}, Landroid/widget/CheckBox;->setText(Ljava/lang/CharSequence;)V

    .line 235
    invoke-virtual {v0, p2}, Landroid/widget/CheckBox;->setId(I)V

    .line 236
    invoke-virtual {v0, p3}, Landroid/widget/CheckBox;->setChecked(Z)V

    .line 237
    const/16 p1, 0x30

    invoke-static {p0, p1}, Le/e/a/PanelUi;->dp(Landroid/content/Context;I)I

    move-result p0

    invoke-virtual {v0, p0}, Landroid/widget/CheckBox;->setMinHeight(I)V

    .line 238
    return-object v0
.end method

.method private static glassClear17(Landroid/view/View;I)V
    .registers 6

    .line 89
    const/16 v0, 0x18

    if-gt p1, v0, :cond_5

    invoke-virtual {p0}, Landroid/view/View;->getVisibility()I

    move-result v0

    if-nez v0, :cond_5

    .line 90
    invoke-static {p0}, Le/e/a/UiDialogs;->glassId17(Landroid/view/View;)Ljava/lang/String;

    move-result-object v0

    .line 91
    instance-of v1, p0, Landroid/widget/ListView;

    const/4 v2, 0x0

    if-eqz v1, :cond_0

    move-object v3, p0

    check-cast v3, Landroid/widget/ListView;

    invoke-virtual {v3, v2}, Landroid/widget/ListView;->setCacheColorHint(I)V

    .line 93
    :cond_0
    if-nez v1, :cond_1

    const-string v3, "content"

    invoke-virtual {v3, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v3

    if-nez v3, :cond_1

    const-string v3, "parentPanel"

    invoke-virtual {v3, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v3

    if-nez v3, :cond_1

    .line 94
    const-string v3, "topPanel"

    invoke-virtual {v3, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v3

    if-nez v3, :cond_1

    const-string v3, "contentPanel"

    invoke-virtual {v3, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v3

    if-nez v3, :cond_1

    const-string v3, "buttonPanel"

    invoke-virtual {v3, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v3

    if-nez v3, :cond_1

    .line 95
    const-string v3, "customPanel"

    invoke-virtual {v3, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v3

    if-nez v3, :cond_1

    const-string v3, "custom"

    invoke-virtual {v3, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v0

    if-nez v0, :cond_1

    goto :goto_0

    .line 96
    :cond_1
    invoke-virtual {p0}, Landroid/view/View;->getBackground()Landroid/graphics/drawable/Drawable;

    move-result-object v0

    .line 97
    instance-of v3, v0, Landroid/graphics/drawable/ColorDrawable;

    if-eqz v3, :cond_2

    invoke-virtual {p0, v2}, Landroid/view/View;->setBackgroundColor(I)V

    goto :goto_0

    .line 98
    :cond_2
    instance-of v3, v0, Landroid/graphics/drawable/GradientDrawable;

    if-eqz v3, :cond_3

    .line 99
    invoke-virtual {v0}, Landroid/graphics/drawable/Drawable;->mutate()Landroid/graphics/drawable/Drawable;

    move-result-object v0

    check-cast v0, Landroid/graphics/drawable/GradientDrawable;

    invoke-virtual {v0, v2}, Landroid/graphics/drawable/GradientDrawable;->setColor(I)V

    .line 103
    :cond_3
    :goto_0
    instance-of v0, p0, Landroid/view/ViewGroup;

    if-eqz v0, :cond_4

    if-nez v1, :cond_4

    .line 104
    check-cast p0, Landroid/view/ViewGroup;

    .line 105
    nop

    :goto_1
    invoke-virtual {p0}, Landroid/view/ViewGroup;->getChildCount()I

    move-result v0

    if-ge v2, v0, :cond_4

    invoke-virtual {p0, v2}, Landroid/view/ViewGroup;->getChildAt(I)Landroid/view/View;

    move-result-object v0

    add-int/lit8 v1, p1, 0x1

    invoke-static {v0, v1}, Le/e/a/UiDialogs;->glassClear17(Landroid/view/View;I)V

    add-int/lit8 v2, v2, 0x1

    goto :goto_1

    .line 107
    :cond_4
    return-void

    .line 89
    :cond_5
    return-void
.end method

.method private static glassClearLayer30(Landroid/view/View;Z)V
    .registers 7

    .line 760
    if-nez p0, :cond_0

    return-void

    .line 761
    :cond_0
    nop

    .line 762
    invoke-virtual {p0}, Landroid/view/View;->getBackground()Landroid/graphics/drawable/Drawable;

    move-result-object v0

    .line 763
    const v1, 0x7e024851

    invoke-virtual {p0, v1}, Landroid/view/View;->getTag(I)Ljava/lang/Object;

    move-result-object v2

    .line 764
    const/4 v3, 0x0

    const/4 v4, 0x1

    if-eqz p1, :cond_2

    .line 765
    instance-of p1, v2, [Ljava/lang/Object;

    if-eqz p1, :cond_1

    check-cast v2, [Ljava/lang/Object;

    aget-object p1, v2, v4

    if-ne p1, v0, :cond_1

    return-void

    .line 766
    :cond_1
    new-instance p1, Landroid/graphics/drawable/ColorDrawable;

    invoke-direct {p1, v3}, Landroid/graphics/drawable/ColorDrawable;-><init>(I)V

    .line 767
    invoke-static {p0, p1}, Le/e/a/UiDialogs;->glassSetView24(Landroid/view/View;Landroid/graphics/drawable/Drawable;)V

    .line 768
    filled-new-array {v0, p1}, [Ljava/lang/Object;

    move-result-object p1

    invoke-virtual {p0, v1, p1}, Landroid/view/View;->setTag(ILjava/lang/Object;)V

    goto :goto_0

    .line 769
    :cond_2
    instance-of p1, v2, [Ljava/lang/Object;

    if-eqz p1, :cond_4

    .line 770
    check-cast v2, [Ljava/lang/Object;

    .line 771
    aget-object p1, v2, v4

    if-ne v0, p1, :cond_3

    aget-object p1, v2, v3

    check-cast p1, Landroid/graphics/drawable/Drawable;

    invoke-static {p0, p1}, Le/e/a/UiDialogs;->glassSetView24(Landroid/view/View;Landroid/graphics/drawable/Drawable;)V

    .line 772
    :cond_3
    const/4 p1, 0x0

    invoke-virtual {p0, v1, p1}, Landroid/view/View;->setTag(ILjava/lang/Object;)V

    goto :goto_1

    .line 769
    :cond_4
    :goto_0
    nop

    .line 774
    :goto_1
    return-void
.end method

.method private static glassClearPanel257(Landroid/view/View;)V
    .registers 4

    if-eqz p0, :cond_1

    invoke-virtual {p0}, Landroid/view/View;->getBackground()Landroid/graphics/drawable/Drawable;

    move-result-object v0

    instance-of v1, v0, Landroid/graphics/drawable/GradientDrawable;

    if-eqz v1, :cond_0

    invoke-virtual {v0}, Landroid/graphics/drawable/Drawable;->getConstantState()Landroid/graphics/drawable/Drawable$ConstantState;

    move-result-object v1

    if-eqz v1, :cond_1

    invoke-virtual {v1}, Landroid/graphics/drawable/Drawable$ConstantState;->newDrawable()Landroid/graphics/drawable/Drawable;

    move-result-object v0

    invoke-virtual {v0}, Landroid/graphics/drawable/Drawable;->mutate()Landroid/graphics/drawable/Drawable;

    move-result-object v0

    check-cast v0, Landroid/graphics/drawable/GradientDrawable;

    const/4 v2, 0x0

    invoke-virtual {v0, v2}, Landroid/graphics/drawable/GradientDrawable;->setColor(I)V

    invoke-virtual {p0, v0}, Landroid/view/View;->setBackground(Landroid/graphics/drawable/Drawable;)V

    return-void

    :cond_0
    instance-of v1, v0, Landroid/graphics/drawable/ColorDrawable;

    if-eqz v1, :cond_1

    const/4 v2, 0x0

    invoke-virtual {p0, v2}, Landroid/view/View;->setBackgroundColor(I)V

    :cond_1
    return-void
.end method

.method private static glassClip258(Landroid/graphics/Canvas;Landroid/view/View;)Z
    .registers 7

    invoke-virtual {p1}, Landroid/view/View;->getPaddingLeft()I

    move-result v0

    invoke-virtual {p1}, Landroid/view/View;->getPaddingTop()I

    move-result v1

    invoke-virtual {p1}, Landroid/view/View;->getWidth()I

    move-result v2

    invoke-virtual {p1}, Landroid/view/View;->getPaddingRight()I

    move-result v4

    sub-int/2addr v2, v4

    invoke-virtual {p1}, Landroid/view/View;->getHeight()I

    move-result v3

    invoke-virtual {p1}, Landroid/view/View;->getPaddingBottom()I

    move-result v4

    sub-int/2addr v3, v4

    invoke-virtual {p0, v0, v1, v2, v3}, Landroid/graphics/Canvas;->clipRect(IIII)Z

    move-result v0

    return v0
.end method

.method private static glassCompose258(Landroid/content/Context;Landroid/view/View;IIIII[ILandroid/graphics/Rect;ZZ)Landroid/graphics/drawable/Drawable;
    .registers 31

    .line 422
    move-object/from16 v0, p0

    move-object/from16 v1, p8

    invoke-static {v0}, Le/e/a/UiDialogs;->owner(Landroid/content/Context;)Landroid/content/Context;

    move-result-object v2

    .line 423
    invoke-static/range {p4 .. p5}, Ljava/lang/Math;->max(II)I

    move-result v3

    .line 424
    invoke-static {v2}, Le/e/a/UiDialogs;->glassHome24(Landroid/content/Context;)Z

    move-result v4

    if-eqz v4, :cond_0

    .line 425
    invoke-virtual {v2}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    move-result-object v2

    invoke-virtual {v2}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    move-result-object v2

    .line 426
    iget v4, v2, Landroid/util/DisplayMetrics;->widthPixels:I

    iget v2, v2, Landroid/util/DisplayMetrics;->heightPixels:I

    invoke-static {v4, v2}, Ljava/lang/Math;->max(II)I

    move-result v2

    invoke-static {v3, v2}, Ljava/lang/Math;->max(II)I

    move-result v3

    .line 428
    :cond_0
    const/high16 v2, 0x43d00000    # 416.0f

    int-to-float v3, v3

    div-float/2addr v2, v3

    const/high16 v3, 0x3f800000    # 1.0f

    invoke-static {v3, v2}, Ljava/lang/Math;->min(FF)F

    move-result v2

    .line 429
    const/16 v4, 0x22

    invoke-static {v0, v4}, Le/e/a/PanelUi;->dp(Landroid/content/Context;I)I

    move-result v4

    int-to-float v4, v4

    mul-float/2addr v4, v2

    const v5, 0x3f19999a    # 0.6f

    mul-float/2addr v4, v5

    const/4 v5, 0x3

    aget v6, p7, v5

    if-eqz p10, :cond_1

    invoke-static {v4, v6}, Le/e/a/UiDialogs;->glassModalRadius258(FI)I

    move-result v4

    goto :goto_0

    :cond_1
    invoke-static {v4, v6}, Le/e/a/UiDialogs;->glassRadius23(FI)I

    move-result v4

    :goto_0
    const/4 v6, 0x1

    invoke-static {v6, v4}, Ljava/lang/Math;->max(II)I

    move-result v4

    const/16 v7, 0x16

    invoke-static {v7, v4}, Ljava/lang/Math;->min(II)I

    move-result v4

    .line 430
    mul-int/lit8 v7, v4, 0x2

    .line 431
    move/from16 v8, p4

    int-to-float v8, v8

    mul-float/2addr v8, v2

    float-to-double v8, v8

    invoke-static {v8, v9}, Ljava/lang/Math;->ceil(D)D

    move-result-wide v8

    double-to-int v8, v8

    mul-int/lit8 v9, v7, 0x2

    add-int v13, v8, v9

    move/from16 v8, p5

    int-to-float v8, v8

    mul-float/2addr v8, v2

    float-to-double v10, v8

    invoke-static {v10, v11}, Ljava/lang/Math;->ceil(D)D

    move-result-wide v10

    double-to-int v8, v10

    add-int/2addr v8, v9

    .line 432
    sget-object v9, Landroid/graphics/Bitmap$Config;->ARGB_8888:Landroid/graphics/Bitmap$Config;

    invoke-static {v13, v8, v9}, Landroid/graphics/Bitmap;->createBitmap(IILandroid/graphics/Bitmap$Config;)Landroid/graphics/Bitmap;

    move-result-object v10

    .line 433
    new-instance v9, Landroid/graphics/Canvas;

    invoke-direct {v9, v10}, Landroid/graphics/Canvas;-><init>(Landroid/graphics/Bitmap;)V

    .line 434
    const/16 v18, 0x0

    aget v11, p7, v18

    const/high16 v12, -0x1000000

    or-int/2addr v11, v12

    invoke-virtual {v9, v11}, Landroid/graphics/Canvas;->drawColor(I)V

    .line 435
    invoke-virtual {v9}, Landroid/graphics/Canvas;->save()I

    move-result v11

    .line 436
    int-to-float v12, v7

    move/from16 v14, p2

    int-to-float v14, v14

    mul-float/2addr v14, v2

    sub-float v14, v12, v14

    move/from16 v15, p3

    int-to-float v15, v15

    mul-float/2addr v15, v2

    sub-float/2addr v12, v15

    invoke-virtual {v9, v14, v12}, Landroid/graphics/Canvas;->translate(FF)V

    .line 437
    invoke-virtual {v9, v2, v2}, Landroid/graphics/Canvas;->scale(FF)V

    .line 438
    move-object/from16 v12, p1

    if-eqz p10, :cond_2

    invoke-static {v9, v12}, Le/e/a/UiDialogs;->glassClip258(Landroid/graphics/Canvas;Landroid/view/View;)Z

    move-result v14

    if-eqz v14, :cond_3

    :cond_2
    invoke-virtual {v12, v9}, Landroid/view/View;->draw(Landroid/graphics/Canvas;)V

    .line 439
    :cond_3
    invoke-virtual {v9, v11}, Landroid/graphics/Canvas;->restoreToCount(I)V

    .line 440
    const/16 v11, 0x18

    if-nez p10, :cond_4

    shl-int/lit8 v12, p6, 0x18

    invoke-virtual {v9, v12}, Landroid/graphics/Canvas;->drawColor(I)V

    .line 441
    :cond_4
    mul-int v9, v13, v8

    move v12, v11

    new-array v11, v9, [I

    new-array v9, v9, [I

    .line 442
    const/4 v14, 0x0

    const/4 v15, 0x0

    move/from16 v16, v12

    const/4 v12, 0x0

    move/from16 v17, v16

    move/from16 v16, v13

    move/from16 v19, v17

    move/from16 v17, v8

    move/from16 v8, v19

    invoke-virtual/range {v10 .. v17}, Landroid/graphics/Bitmap;->getPixels([IIIIIII)V

    .line 443
    const/4 v12, 0x1

    move/from16 p5, v4

    move-object/from16 p2, v9

    move-object/from16 p1, v11

    move/from16 p6, v12

    move/from16 p3, v13

    move/from16 p4, v17

    invoke-static/range {p1 .. p6}, Le/e/a/UiDialogs;->glassBox22([I[IIIIZ)V

    .line 444
    const/4 v12, 0x0

    move-object/from16 p1, v9

    move-object/from16 p2, v11

    move/from16 p6, v12

    invoke-static/range {p1 .. p6}, Le/e/a/UiDialogs;->glassBox22([I[IIIIZ)V

    .line 445
    const/4 v12, 0x1

    move-object/from16 p2, v9

    move-object/from16 p1, v11

    move/from16 p6, v12

    invoke-static/range {p1 .. p6}, Le/e/a/UiDialogs;->glassBox22([I[IIIIZ)V

    .line 446
    const/4 v12, 0x0

    move-object/from16 p1, v9

    move-object/from16 p2, v11

    move/from16 p6, v12

    invoke-static/range {p1 .. p6}, Le/e/a/UiDialogs;->glassBox22([I[IIIIZ)V

    .line 447
    move-object/from16 v4, p2

    if-nez p10, :cond_5

    aget v11, p7, v5

    const/16 v12, 0x64

    if-ge v11, v12, :cond_5

    .line 448
    const/4 v14, 0x0

    const/4 v15, 0x0

    const/4 v12, 0x0

    move/from16 v16, v13

    move-object v11, v9

    invoke-virtual/range {v10 .. v17}, Landroid/graphics/Bitmap;->getPixels([IIIIIII)V

    .line 449
    aget v5, p7, v5

    invoke-static {v4, v9, v5}, Le/e/a/UiDialogs;->glassBlend23([I[II)V

    .line 451
    :cond_5
    const/4 v14, 0x0

    const/4 v15, 0x0

    const/4 v12, 0x0

    move/from16 v16, v13

    move-object v11, v4

    invoke-virtual/range {v10 .. v17}, Landroid/graphics/Bitmap;->setPixels([IIIIIII)V

    .line 452
    new-instance v4, Landroid/graphics/BitmapShader;

    sget-object v5, Landroid/graphics/Shader$TileMode;->CLAMP:Landroid/graphics/Shader$TileMode;

    sget-object v9, Landroid/graphics/Shader$TileMode;->CLAMP:Landroid/graphics/Shader$TileMode;

    invoke-direct {v4, v10, v5, v9}, Landroid/graphics/BitmapShader;-><init>(Landroid/graphics/Bitmap;Landroid/graphics/Shader$TileMode;Landroid/graphics/Shader$TileMode;)V

    .line 453
    new-instance v5, Landroid/graphics/Matrix;

    invoke-direct {v5}, Landroid/graphics/Matrix;-><init>()V

    .line 454
    div-float/2addr v3, v2

    invoke-virtual {v5, v3, v3}, Landroid/graphics/Matrix;->setScale(FF)V

    .line 455
    neg-int v3, v7

    int-to-float v3, v3

    div-float/2addr v3, v2

    invoke-virtual {v5, v3, v3}, Landroid/graphics/Matrix;->postTranslate(FF)Z

    .line 456
    invoke-virtual {v4, v5}, Landroid/graphics/BitmapShader;->setLocalMatrix(Landroid/graphics/Matrix;)V

    .line 457
    new-instance v2, Landroid/graphics/drawable/PaintDrawable;

    invoke-direct {v2}, Landroid/graphics/drawable/PaintDrawable;-><init>()V

    .line 458
    if-eqz p9, :cond_6

    move/from16 v3, v18

    goto :goto_1

    :cond_6
    invoke-static {v0, v8}, Le/e/a/PanelUi;->dp(Landroid/content/Context;I)I

    move-result v3

    :goto_1
    int-to-float v3, v3

    invoke-virtual {v2, v3}, Landroid/graphics/drawable/PaintDrawable;->setCornerRadius(F)V

    .line 459
    invoke-virtual {v2}, Landroid/graphics/drawable/PaintDrawable;->getPaint()Landroid/graphics/Paint;

    move-result-object v3

    invoke-virtual {v3, v6}, Landroid/graphics/Paint;->setFilterBitmap(Z)V

    .line 460
    invoke-virtual {v2}, Landroid/graphics/drawable/PaintDrawable;->getPaint()Landroid/graphics/Paint;

    move-result-object v3

    invoke-virtual {v3, v4}, Landroid/graphics/Paint;->setShader(Landroid/graphics/Shader;)Landroid/graphics/Shader;

    .line 461
    const/4 v3, 0x2

    if-eqz p9, :cond_7

    aget v4, p7, v18

    aget v5, p7, v6

    aget v7, p7, v3

    invoke-static {v4, v5, v7, v0}, Le/e/a/UiDialogs;->glassPlate27(IIILandroid/content/Context;)Landroid/graphics/drawable/Drawable;

    move-result-object v0

    goto :goto_2

    .line 462
    :cond_7
    aget v4, p7, v18

    aget v5, p7, v6

    aget v7, p7, v3

    new-instance v8, Landroid/graphics/Rect;

    invoke-direct {v8}, Landroid/graphics/Rect;-><init>()V

    if-eqz p10, :cond_8

    move-object/from16 v4, p7

    invoke-static {v0, v4, v8}, Le/e/a/UiDialogs;->glassModalFace259(Landroid/content/Context;[ILandroid/graphics/Rect;)Landroid/graphics/drawable/Drawable;

    move-result-object v0

    goto :goto_2

    :cond_8
    invoke-static {v0, v4, v5, v7, v8}, Le/e/a/UiDialogs;->glassFace17(Landroid/content/Context;IIILandroid/graphics/Rect;)Landroid/graphics/drawable/Drawable;

    move-result-object v0

    .line 461
    :goto_2
    nop

    .line 463
    new-instance v4, Landroid/graphics/drawable/LayerDrawable;

    new-array v3, v3, [Landroid/graphics/drawable/Drawable;

    aput-object v2, v3, v18

    aput-object v0, v3, v6

    invoke-direct {v4, v3}, Landroid/graphics/drawable/LayerDrawable;-><init>([Landroid/graphics/drawable/Drawable;)V

    .line 464
    iget v0, v1, Landroid/graphics/Rect;->left:I

    iget v2, v1, Landroid/graphics/Rect;->top:I

    or-int/2addr v0, v2

    iget v2, v1, Landroid/graphics/Rect;->right:I

    or-int/2addr v0, v2

    iget v2, v1, Landroid/graphics/Rect;->bottom:I

    or-int/2addr v0, v2

    if-eqz v0, :cond_9

    .line 465
    new-instance v0, Landroid/graphics/drawable/InsetDrawable;

    iget v2, v1, Landroid/graphics/Rect;->left:I

    iget v3, v1, Landroid/graphics/Rect;->top:I

    iget v5, v1, Landroid/graphics/Rect;->right:I

    iget v1, v1, Landroid/graphics/Rect;->bottom:I

    move-object/from16 p0, v0

    move/from16 p5, v1

    move/from16 p2, v2

    move/from16 p3, v3

    move-object/from16 p1, v4

    move/from16 p4, v5

    invoke-direct/range {p0 .. p5}, Landroid/graphics/drawable/InsetDrawable;-><init>(Landroid/graphics/drawable/Drawable;IIII)V

    move-object/from16 v4, p0

    .line 466
    :cond_9
    return-object v4
.end method

.method public static glassControlClick20(Landroid/view/View;)V
    .registers 6

    .line 606
    instance-of v0, p0, Landroid/widget/CompoundButton;

    if-nez v0, :cond_0

    return-void

    .line 607
    :cond_0
    invoke-virtual {p0}, Landroid/view/View;->getId()I

    move-result v0

    .line 608
    invoke-virtual {p0}, Landroid/view/View;->getContext()Landroid/content/Context;

    move-result-object v1

    .line 609
    invoke-static {v1}, Landroid/preference/PreferenceManager;->getDefaultSharedPreferences(Landroid/content/Context;)Landroid/content/SharedPreferences;

    move-result-object v1

    invoke-interface {v1}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences$Editor;

    move-result-object v1

    .line 610
    move-object v2, p0

    check-cast v2, Landroid/widget/CompoundButton;

    invoke-virtual {v2}, Landroid/widget/CompoundButton;->isChecked()Z

    move-result v2

    const v3, 0x7e02486b

    if-ne v0, v3, :cond_1

    const-string v0, "nicoid_glass_normal_controls"

    invoke-interface {v1, v0, v2}, Landroid/content/SharedPreferences$Editor;->putBoolean(Ljava/lang/String;Z)Landroid/content/SharedPreferences$Editor;

    move-result-object v0

    invoke-interface {v0}, Landroid/content/SharedPreferences$Editor;->apply()V

    return-void

    .line 611
    :cond_1
    const v3, 0x7e024825

    if-ne v0, v3, :cond_2

    const-string p0, "nicoid_glass_fullscreen_controls"

    invoke-interface {v1, p0, v2}, Landroid/content/SharedPreferences$Editor;->putBoolean(Ljava/lang/String;Z)Landroid/content/SharedPreferences$Editor;

    move-result-object p0

    invoke-interface {p0}, Landroid/content/SharedPreferences$Editor;->apply()V

    goto/16 :goto_3

    .line 612
    :cond_2
    const v3, 0x7e024833

    if-ne v0, v3, :cond_3

    .line 613
    const-string v0, "nicoid_glass_dialog_edge"

    invoke-interface {v1, v0, v2}, Landroid/content/SharedPreferences$Editor;->putBoolean(Ljava/lang/String;Z)Landroid/content/SharedPreferences$Editor;

    move-result-object v0

    invoke-interface {v0}, Landroid/content/SharedPreferences$Editor;->apply()V

    .line 614
    invoke-virtual {p0}, Landroid/view/View;->getRootView()Landroid/view/View;

    move-result-object p0

    invoke-static {p0}, Le/e/a/UiDialogs;->glassRepaint21(Landroid/view/View;)V

    .line 615
    goto/16 :goto_3

    .line 616
    :cond_3
    const v3, 0x7e024826

    if-ne v0, v3, :cond_4

    .line 617
    const-string v0, "nicoid_glass_choice_dialogs"

    invoke-interface {v1, v0, v2}, Landroid/content/SharedPreferences$Editor;->putBoolean(Ljava/lang/String;Z)Landroid/content/SharedPreferences$Editor;

    move-result-object v0

    invoke-interface {v0}, Landroid/content/SharedPreferences$Editor;->apply()V

    .line 618
    invoke-virtual {p0}, Landroid/view/View;->getRootView()Landroid/view/View;

    move-result-object p0

    invoke-static {p0}, Le/e/a/UiDialogs;->glassRepaint21(Landroid/view/View;)V

    .line 619
    goto :goto_3

    .line 620
    :cond_4
    const v3, 0x7e02484c

    const v4, 0x7e02484b

    if-eq v0, v4, :cond_9

    if-eq v0, v3, :cond_9

    .line 624
    if-eqz v2, :cond_b

    const v2, 0x7e024827

    const v3, 0x7e024828

    if-eq v0, v2, :cond_5

    if-ne v0, v3, :cond_b

    .line 625
    :cond_5
    if-ne v0, v3, :cond_6

    const/4 v0, 0x1

    goto :goto_0

    :cond_6
    const/4 v0, 0x0

    .line 626
    :goto_0
    if-eqz v0, :cond_7

    const-string v2, "frosted"

    goto :goto_1

    :cond_7
    const-string v2, "light"

    :goto_1
    const-string v3, "nicoid_glass_dialog_style"

    invoke-interface {v1, v3, v2}, Landroid/content/SharedPreferences$Editor;->putString(Ljava/lang/String;Ljava/lang/String;)Landroid/content/SharedPreferences$Editor;

    move-result-object v1

    invoke-interface {v1}, Landroid/content/SharedPreferences$Editor;->apply()V

    .line 627
    invoke-virtual {p0}, Landroid/view/View;->getRootView()Landroid/view/View;

    move-result-object v1

    const v2, 0x7e024834

    invoke-virtual {v1, v2}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    move-result-object v1

    .line 628
    if-eqz v1, :cond_8

    invoke-virtual {v1, v0}, Landroid/view/View;->setEnabled(Z)V

    .line 629
    :cond_8
    invoke-virtual {p0}, Landroid/view/View;->getRootView()Landroid/view/View;

    move-result-object p0

    invoke-static {p0}, Le/e/a/UiDialogs;->glassRepaint21(Landroid/view/View;)V

    goto :goto_3

    .line 621
    :cond_9
    if-ne v0, v4, :cond_a

    const-string p0, "nicoid_glass_side_menu"

    goto :goto_2

    :cond_a
    const-string p0, "nicoid_glass_main_bars"

    :goto_2
    invoke-interface {v1, p0, v2}, Landroid/content/SharedPreferences$Editor;->putBoolean(Ljava/lang/String;Z)Landroid/content/SharedPreferences$Editor;

    move-result-object p0

    invoke-interface {p0}, Landroid/content/SharedPreferences$Editor;->apply()V

    .line 622
    if-ne v0, v3, :cond_b

    invoke-static {}, Le/e/a/AppBarPlacement202;->refreshCurrent()V

    .line 623
    nop

    .line 631
    :cond_b
    :goto_3
    return-void
.end method

.method static glassCornerAmbient253(Landroid/view/View;Le/e/a/AmbientCard217$Panel;)Landroid/view/View;
    .registers 11

    invoke-virtual {p0}, Landroid/view/View;->getContext()Landroid/content/Context;

    move-result-object v0

    invoke-static {v0}, Le/e/a/UiDialogs;->owner(Landroid/content/Context;)Landroid/content/Context;

    move-result-object v0

    invoke-static {v0}, Le/e/a/UiDialogs;->glassHome24(Landroid/content/Context;)Z

    move-result v1

    if-eqz v1, :cond_2

    const-string v1, "nicoid_glass_main_bars"

    invoke-static {v0, v1}, Le/e/a/UiDialogs;->glassPref27(Landroid/content/Context;Ljava/lang/String;)Z

    move-result v1

    if-eqz v1, :cond_2

    check-cast v0, Landroid/app/Activity;

    invoke-static {v0, p0}, Le/e/a/VideoTabInlineController248;->ambientTab37(Landroid/app/Activity;Landroid/view/View;)Landroid/view/View;

    move-result-object v1

    if-eqz v1, :cond_2

    invoke-virtual {v1}, Landroid/view/View;->isShown()Z

    move-result v0

    if-eqz v0, :cond_2

    const v0, 0x7e02484e

    invoke-virtual {v1, v0}, Landroid/view/View;->getTag(I)Ljava/lang/Object;

    move-result-object v8

    instance-of v0, v8, [Ljava/lang/Object;

    if-eqz v0, :cond_2

    check-cast v8, [Ljava/lang/Object;

    const/4 v4, 0x1

    aget-object v6, v8, v4

    invoke-virtual {v1}, Landroid/view/View;->getBackground()Landroid/graphics/drawable/Drawable;

    move-result-object v3

    if-ne v3, v6, :cond_2

    if-eqz v3, :cond_2

    instance-of v0, v3, Le/e/a/AmbientCard217$Card;

    if-eqz v0, :cond_1

    check-cast v3, Le/e/a/AmbientCard217$Card;

    iget-boolean v0, v3, Le/e/a/AmbientCard217$Card;->tabUnderlay253:Z

    if-eqz v0, :cond_2

    iget-object v0, v3, Le/e/a/AmbientCard217$Card;->panel:Le/e/a/AmbientCard217$Panel;

    if-ne v0, p1, :cond_0

    invoke-virtual {v3}, Le/e/a/AmbientCard217$Card;->invalidateSelf()V

    return-object v1

    :cond_0
    iget-object v3, v3, Le/e/a/AmbientCard217$Card;->base:Landroid/graphics/drawable/Drawable;

    if-eqz v3, :cond_2

    :cond_1
    new-instance v0, Le/e/a/AmbientCard217$Card;

    move-object v2, p1

    const/4 v5, 0x0

    invoke-direct/range {v0 .. v5}, Le/e/a/AmbientCard217$Card;-><init>(Landroid/view/View;Le/e/a/AmbientCard217$Panel;Landroid/graphics/drawable/Drawable;ZZ)V

    iput-boolean v4, v0, Le/e/a/AmbientCard217$Card;->tabUnderlay253:Z

    invoke-static {v1, v0}, Le/e/a/UiDialogs;->glassSetView24(Landroid/view/View;Landroid/graphics/drawable/Drawable;)V

    invoke-virtual {v3, v0}, Landroid/graphics/drawable/Drawable;->setCallback(Landroid/graphics/drawable/Drawable$Callback;)V

    aput-object v0, v8, v4

    return-object v1

    :cond_2
    const/4 v0, 0x0

    return-object v0
.end method

.method public static glassCrop22(Landroid/view/View;)V
    .registers 16

    .line 386
    const v0, 0x7e024830

    invoke-virtual {p0, v0}, Landroid/view/View;->getTag(I)Ljava/lang/Object;

    move-result-object v0

    .line 387
    instance-of v1, v0, [Ljava/lang/Object;

    if-eqz v1, :cond_6

    invoke-virtual {p0}, Landroid/view/View;->isAttachedToWindow()Z

    move-result v1

    if-eqz v1, :cond_6

    .line 388
    check-cast v0, [Ljava/lang/Object;

    .line 389
    const/4 v1, 0x0

    aget-object v2, v0, v1

    check-cast v2, Ljava/lang/ref/WeakReference;

    invoke-virtual {v2}, Ljava/lang/ref/WeakReference;->get()Ljava/lang/Object;

    move-result-object v4

    check-cast v4, Landroid/view/View;

    .line 390
    const/4 v2, 0x2

    aget-object v3, v0, v2

    move-object v12, v3

    check-cast v12, Landroid/view/Window;

    .line 391
    const/4 v3, 0x3

    aget-object v5, v0, v3

    move-object v11, v5

    check-cast v11, Landroid/graphics/Rect;

    .line 392
    const/4 v5, 0x4

    aget-object v5, v0, v5

    move-object v10, v5

    check-cast v10, [I

    .line 393
    const/4 v5, 0x6

    aget-object v5, v0, v5

    check-cast v5, [I

    .line 394
    const/4 v6, 0x5

    aget-object v0, v0, v6

    check-cast v0, Ljava/lang/ref/WeakReference;

    invoke-virtual {v0}, Ljava/lang/ref/WeakReference;->get()Ljava/lang/Object;

    move-result-object v0

    .line 395
    instance-of v6, v0, Landroid/app/Dialog;

    if-eqz v6, :cond_5

    check-cast v0, Landroid/app/Dialog;

    invoke-virtual {v0}, Landroid/app/Dialog;->isShowing()Z

    move-result v0

    if-eqz v0, :cond_5

    if-eqz v4, :cond_0

    invoke-virtual {v4}, Landroid/view/View;->isAttachedToWindow()Z

    move-result v0

    if-nez v0, :cond_1

    :cond_0
    const v1, 0x7e024830

    invoke-virtual {p0, v1}, Landroid/view/View;->getTag(I)Ljava/lang/Object;

    move-result-object v1

    check-cast v1, [Ljava/lang/Object;

    const/4 v0, 0x7

    aget-object v0, v1, v0

    if-eqz v0, :cond_5

    invoke-static {p0, v12, v10, v11}, Le/e/a/UiDialogs;->glassLose257(Landroid/view/View;Landroid/view/Window;[ILandroid/graphics/Rect;)V

    return-void

    :cond_1
    const/4 v1, 0x0

    .line 396
    invoke-virtual {p0}, Landroid/view/View;->getWidth()I

    move-result v0

    iget v6, v11, Landroid/graphics/Rect;->left:I

    sub-int/2addr v0, v6

    iget v6, v11, Landroid/graphics/Rect;->right:I

    sub-int v7, v0, v6

    invoke-virtual {p0}, Landroid/view/View;->getHeight()I

    move-result v0

    iget v6, v11, Landroid/graphics/Rect;->top:I

    sub-int/2addr v0, v6

    iget v6, v11, Landroid/graphics/Rect;->bottom:I

    sub-int v8, v0, v6

    .line 397
    const/16 v0, 0x18

    if-lt v7, v0, :cond_4

    if-lt v8, v0, :cond_4

    .line 398
    new-array v0, v2, [I

    new-array v6, v2, [I

    .line 399
    invoke-virtual {p0, v0}, Landroid/view/View;->getLocationOnScreen([I)V

    invoke-virtual {v4, v6}, Landroid/view/View;->getLocationOnScreen([I)V

    .line 400
    aget v9, v0, v1

    iget v13, v11, Landroid/graphics/Rect;->left:I

    add-int/2addr v9, v13

    aget v13, v6, v1

    sub-int/2addr v9, v13

    const/4 v13, 0x1

    aget v0, v0, v13

    iget v14, v11, Landroid/graphics/Rect;->top:I

    add-int/2addr v0, v14

    aget v6, v6, v13

    sub-int v6, v0, v6

    .line 401
    aget v0, v5, v1

    if-ne v0, v9, :cond_2

    aget v0, v5, v13

    if-ne v0, v6, :cond_2

    aget v0, v5, v2

    if-ne v0, v7, :cond_2

    aget v0, v5, v3

    if-ne v0, v8, :cond_2

    return-void

    .line 402
    :cond_2
    aput v9, v5, v1

    aput v6, v5, v13

    aput v7, v5, v2

    aput v8, v5, v3

    .line 404
    :try_start_0
    invoke-virtual {p0}, Landroid/view/View;->getContext()Landroid/content/Context;

    move-result-object v0

    invoke-static {v0, v12}, Le/e/a/UiDialogs;->glassSampleDim26(Landroid/content/Context;Landroid/view/Window;)I

    move-result v0

    .line 405
    invoke-virtual {p0}, Landroid/view/View;->getContext()Landroid/content/Context;

    move-result-object v3

    move v5, v9

    move v9, v0

    invoke-static/range {v3 .. v11}, Le/e/a/UiDialogs;->glassBackdrop257(Landroid/content/Context;Landroid/view/View;IIIII[ILandroid/graphics/Rect;)Landroid/graphics/drawable/Drawable;

    move-result-object v0

    .line 406
    new-instance v1, Landroid/graphics/Rect;

    invoke-direct {v1}, Landroid/graphics/Rect;-><init>()V

    .line 407
    invoke-virtual {v0, v1}, Landroid/graphics/drawable/Drawable;->getPadding(Landroid/graphics/Rect;)Z

    .line 408
    invoke-virtual {v1, v11}, Landroid/graphics/Rect;->equals(Ljava/lang/Object;)Z

    move-result v1

    if-nez v1, :cond_3

    return-void

    .line 409
    :cond_3
    invoke-virtual {v12, v0}, Landroid/view/Window;->setBackgroundDrawable(Landroid/graphics/drawable/Drawable;)V

    .line 410
    const v1, 0x7e024818

    invoke-virtual {p0, v1, v0}, Landroid/view/View;->setTag(ILjava/lang/Object;)V
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_1
    .catch Ljava/lang/LinkageError; {:try_start_0 .. :try_end_0} :catch_0

    goto :goto_0

    .line 411
    :catch_0
    move-exception v0

    goto :goto_0

    :catch_1
    move-exception v0

    :goto_0
    nop

    .line 412
    return-void

    .line 397
    :cond_4
    return-void

    .line 395
    :cond_5
    return-void

    .line 387
    :cond_6
    return-void
.end method

.method public static glassCustom257(Landroid/app/Dialog;Landroid/view/View;)V
    .registers 3

    const/4 v0, 0x0

    invoke-static {p0, v0, p1}, Le/e/a/UiDialogs;->glassApply257(Landroid/app/Dialog;ZLandroid/view/View;)V

    return-void
.end method

.method public static glassDetach21(Landroid/view/View;)V
    .registers 4

    .line 290
    const v0, 0x7e024830

    invoke-virtual {p0, v0}, Landroid/view/View;->getTag(I)Ljava/lang/Object;

    move-result-object v1

    .line 291
    instance-of v2, v1, [Ljava/lang/Object;

    if-nez v2, :cond_0

    return-void

    .line 292
    :cond_0
    check-cast v1, [Ljava/lang/Object;

    .line 293
    const/4 v2, 0x0

    invoke-virtual {p0, v0, v2}, Landroid/view/View;->setTag(ILjava/lang/Object;)V

    .line 294
    const/4 v0, 0x1

    aget-object v2, v1, v0

    check-cast v2, Landroid/view/View$OnAttachStateChangeListener;

    invoke-virtual {p0, v2}, Landroid/view/View;->removeOnAttachStateChangeListener(Landroid/view/View$OnAttachStateChangeListener;)V

    .line 295
    aget-object v0, v1, v0

    check-cast v0, Landroid/view/View$OnLayoutChangeListener;

    invoke-virtual {p0, v0}, Landroid/view/View;->removeOnLayoutChangeListener(Landroid/view/View$OnLayoutChangeListener;)V

    .line 296
    return-void
.end method

.method public static glassDialog18(Landroid/app/Dialog;)V
    .registers 2

    .line 141
    instance-of v0, p0, Landroid/app/AlertDialog;

    if-eqz v0, :cond_0

    check-cast p0, Landroid/app/AlertDialog;

    const/4 v0, 0x0

    invoke-static {p0, v0}, Le/e/a/UiDialogs;->glassApply17(Landroid/app/AlertDialog;Z)V

    .line 142
    return-void

    :cond_0
    invoke-static {p0}, Le/e/a/UiDialogs;->glassTrack257(Landroid/app/Dialog;)V

    return-void
.end method

.method private static glassDialogControls36(Landroid/view/View;)V
    .registers 3

    .line 1076
    const v0, 0x7f080187

    invoke-virtual {p0, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    move-result-object v0

    if-eqz v0, :cond_1

    .line 1077
    const v0, 0x7f080188

    invoke-virtual {p0, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    move-result-object v0

    if-eqz v0, :cond_1

    .line 1078
    const v0, 0x7f080086

    invoke-virtual {p0, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    move-result-object v0

    instance-of v0, v0, Landroid/widget/EditText;

    if-nez v0, :cond_0

    goto :goto_0

    .line 1079
    :cond_0
    const/16 v0, 0xb4

    filled-new-array {v0}, [I

    move-result-object v0

    const/4 v1, 0x0

    invoke-static {p0, v1, v0}, Le/e/a/UiDialogs;->glassSearchRows36(Landroid/view/View;I[I)V

    .line 1080
    return-void

    .line 1078
    :cond_1
    :goto_0
    return-void
.end method

.method public static glassDrawer27(Landroid/app/Activity;Landroid/view/View;Z)V
    .registers 4

    .line 709
    const/high16 v0, 0x3f800000    # 1.0f

    invoke-static {p0, p1, p2, v0}, Le/e/a/UiDialogs;->glassDrawerDraw31(Landroid/app/Activity;Landroid/view/View;ZF)V

    .line 710
    return-void
.end method

.method public static glassDrawerCategory41(Landroid/view/View;I)Landroid/graphics/drawable/Drawable;
    .registers 4

    .line 1420
    invoke-virtual {p0}, Landroid/view/View;->getContext()Landroid/content/Context;

    move-result-object p0

    .line 1421
    const-string v0, "nicoid_glass_side_menu"

    invoke-static {p0, v0}, Le/e/a/UiDialogs;->glassPref27(Landroid/content/Context;Ljava/lang/String;)Z

    move-result v0

    if-nez v0, :cond_0

    new-instance p0, Landroid/graphics/drawable/ColorDrawable;

    invoke-direct {p0, p1}, Landroid/graphics/drawable/ColorDrawable;-><init>(I)V

    return-object p0

    .line 1422
    :cond_0
    invoke-static {p0}, Le/e/a/ThemeChoice;->isNight(Landroid/content/Context;)Z

    move-result v0

    .line 1423
    invoke-static {p0}, Le/e/a/UiDialogs;->glassEdgeEnabled22(Landroid/content/Context;)Z

    move-result v1

    if-eqz v1, :cond_2

    if-eqz v0, :cond_1

    const v0, 0x22ffffff

    goto :goto_0

    :cond_1
    const/high16 v0, 0x1a000000

    goto :goto_0

    :cond_2
    const/4 v0, 0x0

    .line 1424
    :goto_0
    const/16 v1, 0xb8

    invoke-static {p1, v1, v0, p0}, Le/e/a/UiDialogs;->glassPlate27(IIILandroid/content/Context;)Landroid/graphics/drawable/Drawable;

    move-result-object p0

    return-object p0
.end method

.method private static glassDrawerDraw31(Landroid/app/Activity;Landroid/view/View;ZF)V
    .registers 21

    .line 730
    move-object/from16 v0, p0

    move-object/from16 v10, p1

    invoke-static {v0}, Le/e/a/UiDialogs;->glassHome24(Landroid/content/Context;)Z

    move-result v1

    if-eqz v1, :cond_e

    if-eqz v10, :cond_e

    invoke-virtual {v10}, Landroid/view/View;->getId()I

    move-result v1

    const v2, 0x7f0800de

    if-ne v1, v2, :cond_e

    .line 732
    nop

    .line 733
    const v11, 0x7e02484d

    :try_start_0
    invoke-virtual {v10, v11}, Landroid/view/View;->getTag(I)Ljava/lang/Object;

    move-result-object v1

    .line 734
    const v2, 0x7f0800f2

    invoke-virtual {v10, v2}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    move-result-object v12

    .line 735
    const/4 v2, 0x0

    const/4 v13, 0x1

    const/4 v3, 0x0

    if-nez p2, :cond_2

    .line 736
    invoke-static {v12, v3}, Le/e/a/UiDialogs;->glassClearLayer30(Landroid/view/View;Z)V

    .line 737
    instance-of v0, v1, [Ljava/lang/Object;

    if-eqz v0, :cond_1

    .line 738
    check-cast v1, [Ljava/lang/Object;

    .line 739
    invoke-virtual {v10}, Landroid/view/View;->getBackground()Landroid/graphics/drawable/Drawable;

    move-result-object v0

    aget-object v4, v1, v13

    if-ne v0, v4, :cond_0

    aget-object v0, v1, v3

    check-cast v0, Landroid/graphics/drawable/Drawable;

    invoke-static {v10, v0}, Le/e/a/UiDialogs;->glassSetView24(Landroid/view/View;Landroid/graphics/drawable/Drawable;)V

    .line 740
    :cond_0
    invoke-virtual {v10, v11, v2}, Landroid/view/View;->setTag(ILjava/lang/Object;)V

    .line 742
    :cond_1
    return-void

    .line 744
    :cond_2
    if-nez v1, :cond_d

    const-string v1, "nicoid_glass_side_menu"

    invoke-static {v0, v1}, Le/e/a/UiDialogs;->glassPref27(Landroid/content/Context;Ljava/lang/String;)Z

    move-result v1

    if-eqz v1, :cond_d

    .line 745
    invoke-virtual {v10}, Landroid/view/View;->getWidth()I

    move-result v1

    const/16 v4, 0x18

    if-lt v1, v4, :cond_d

    invoke-virtual {v10}, Landroid/view/View;->getHeight()I

    move-result v1

    if-lt v1, v4, :cond_d

    invoke-virtual {v10}, Landroid/view/View;->isAttachedToWindow()Z

    move-result v1

    if-eqz v1, :cond_d

    .line 746
    invoke-static {v0}, Le/e/a/ThemeChoice;->isNight(Landroid/content/Context;)Z

    move-result v1

    .line 747
    invoke-static {v0}, Le/e/a/UiDialogs;->surface(Landroid/content/Context;)I

    move-result v4

    invoke-static {v1}, Le/e/a/DialogColors;->ink(Z)I

    move-result v5

    .line 748
    invoke-static {v0}, Le/e/a/UiDialogs;->glassEdgeEnabled22(Landroid/content/Context;)Z

    move-result v6

    if-eqz v6, :cond_3

    invoke-static {v1}, Le/e/a/UiDialogs;->glassEdge20(Z)I

    move-result v6

    goto :goto_0

    :cond_3
    move v6, v3

    .line 749
    :goto_0
    nop

    .line 750
    invoke-static {v0}, Le/e/a/UiDialogs;->glassStrength22(Landroid/content/Context;)I

    move-result v7

    .line 751
    if-lez v7, :cond_7

    invoke-static {v0}, Le/e/a/UiDialogs;->glassMaySample24(Landroid/content/Context;)Z

    move-result v8

    if-eqz v8, :cond_7

    .line 752
    const v8, 0x7f0800dd

    invoke-virtual {v0, v8}, Landroid/app/Activity;->findViewById(I)Landroid/view/View;

    move-result-object v8

    .line 753
    if-eqz v8, :cond_5

    const/16 v9, 0x3e8

    filled-new-array {v9}, [I

    move-result-object v14

    invoke-static {v8, v3, v14}, Le/e/a/UiDialogs;->glassStatic24(Landroid/view/View;I[I)Z

    move-result v14

    if-eqz v14, :cond_4

    .line 754
    goto :goto_1

    :cond_4
    filled-new-array {v9}, [I

    move-result-object v9

    new-instance v14, Landroid/graphics/Rect;

    invoke-direct {v14}, Landroid/graphics/Rect;-><init>()V

    invoke-static {v8, v3, v9, v14}, Le/e/a/UiDialogs;->glassVisibleList25(Landroid/view/View;I[ILandroid/graphics/Rect;)Landroid/view/View;

    move-result-object v8

    goto :goto_1

    .line 753
    :cond_5
    move-object v8, v2

    .line 755
    :goto_1
    if-eqz v8, :cond_8

    invoke-virtual {v8}, Landroid/view/View;->isAttachedToWindow()Z

    move-result v9

    if-eqz v9, :cond_6

    invoke-virtual {v8}, Landroid/view/View;->isHardwareAccelerated()Z

    move-result v9

    if-nez v9, :cond_8

    .line 756
    :cond_6
    move-object v8, v2

    goto :goto_2

    .line 758
    :cond_7
    move-object v8, v2

    :cond_8
    :goto_2
    if-nez v8, :cond_9

    move v9, v3

    goto :goto_3

    :cond_9
    move v9, v7

    :goto_3
    invoke-static {v1, v9}, Le/e/a/UiDialogs;->glassTint23(ZI)I

    move-result v1

    .line 759
    const/high16 v9, -0x1000000

    invoke-static {v4, v9, v1}, Le/e/a/UiDialogs;->choiceMix(III)I

    move-result v9

    const/4 v14, -0x1

    invoke-static {v4, v14, v1}, Le/e/a/UiDialogs;->choiceMix(III)I

    move-result v14

    invoke-static {v5, v9, v14}, Le/e/a/UiDialogs;->choiceReadable(III)Z

    move-result v5

    if-nez v5, :cond_a

    .line 760
    const/16 v1, 0xf9

    .line 761
    :cond_a
    invoke-static {v4, v1, v6, v0}, Le/e/a/UiDialogs;->glassPlate27(IIILandroid/content/Context;)Landroid/graphics/drawable/Drawable;

    move-result-object v14

    .line 762
    if-eqz v8, :cond_b

    .line 763
    const/4 v5, 0x2

    new-array v9, v5, [I

    new-array v5, v5, [I

    .line 764
    invoke-virtual {v10, v9}, Landroid/view/View;->getLocationOnScreen([I)V

    invoke-virtual {v8, v5}, Landroid/view/View;->getLocationOnScreen([I)V
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_5
    .catch Ljava/lang/LinkageError; {:try_start_0 .. :try_end_0} :catch_4

    .line 766
    :try_start_1
    aget v15, v9, v3

    move/from16 v16, v3

    move/from16 v3, p3

    invoke-static {v10, v15, v3}, Le/e/a/UiDialogs;->glassDrawerX31(Landroid/view/View;IF)I

    move-result v3

    aget v15, v5, v16

    sub-int/2addr v3, v15

    aget v9, v9, v13

    aget v5, v5, v13

    sub-int/2addr v9, v5

    invoke-virtual {v10}, Landroid/view/View;->getWidth()I

    move-result v5

    .line 767
    move v15, v5

    invoke-virtual {v10}, Landroid/view/View;->getHeight()I

    move-result v5

    invoke-static {v0, v2}, Le/e/a/UiDialogs;->glassSampleDim26(Landroid/content/Context;Landroid/view/Window;)I

    move-result v2

    filled-new-array {v4, v1, v6, v7}, [I

    move-result-object v7
    :try_end_1
    .catch Ljava/lang/RuntimeException; {:try_start_1 .. :try_end_1} :catch_3
    .catch Ljava/lang/LinkageError; {:try_start_1 .. :try_end_1} :catch_2

    move-object v1, v8

    :try_start_2
    new-instance v8, Landroid/graphics/Rect;

    invoke-direct {v8}, Landroid/graphics/Rect;-><init>()V

    .line 766
    move v6, v2

    move v2, v3

    move v3, v9

    const/4 v9, 0x1

    move v4, v15

    invoke-static/range {v0 .. v9}, Le/e/a/UiDialogs;->glassBackdrop27(Landroid/content/Context;Landroid/view/View;IIIII[ILandroid/graphics/Rect;Z)Landroid/graphics/drawable/Drawable;

    move-result-object v14
    :try_end_2
    .catch Ljava/lang/RuntimeException; {:try_start_2 .. :try_end_2} :catch_1
    .catch Ljava/lang/LinkageError; {:try_start_2 .. :try_end_2} :catch_0

    goto :goto_5

    .line 768
    :catch_0
    move-exception v0

    goto :goto_5

    :catch_1
    move-exception v0

    goto :goto_5

    :catch_2
    move-exception v0

    goto :goto_4

    :catch_3
    move-exception v0

    :goto_4
    move-object v1, v8

    :goto_5
    goto :goto_6

    .line 762
    :cond_b
    move-object v1, v8

    .line 770
    :goto_6
    :try_start_3
    invoke-virtual {v10}, Landroid/view/View;->getBackground()Landroid/graphics/drawable/Drawable;

    move-result-object v0

    .line 771
    invoke-static {v10, v14}, Le/e/a/UiDialogs;->glassSetView24(Landroid/view/View;Landroid/graphics/drawable/Drawable;)V

    .line 772
    filled-new-array {v0, v14}, [Ljava/lang/Object;

    move-result-object v0

    invoke-virtual {v10, v11, v0}, Landroid/view/View;->setTag(ILjava/lang/Object;)V

    .line 773
    invoke-static {v12, v13}, Le/e/a/UiDialogs;->glassClearLayer30(Landroid/view/View;Z)V

    .line 774
    if-nez v1, :cond_c

    const-string v0, "glass side menu: tint"

    goto :goto_7

    :cond_c
    const-string v0, "glass side menu: sampled"

    :goto_7
    invoke-static {v0}, Le/e/a/ModernDebug;->record(Ljava/lang/String;)V
    :try_end_3
    .catch Ljava/lang/RuntimeException; {:try_start_3 .. :try_end_3} :catch_5
    .catch Ljava/lang/LinkageError; {:try_start_3 .. :try_end_3} :catch_4

    goto :goto_8

    .line 745
    :cond_d
    return-void

    .line 775
    :catch_4
    move-exception v0

    goto :goto_8

    :catch_5
    move-exception v0

    :goto_8
    nop

    .line 776
    return-void

    .line 730
    :cond_e
    return-void
.end method

.method public static glassDrawerInset35(Landroid/app/Activity;Landroid/view/View;Landroid/view/View;I)V
    .registers 13

    .line 996
    invoke-static {p0}, Le/e/a/UiDialogs;->glassHome24(Landroid/content/Context;)Z

    move-result v0

    if-nez v0, :cond_0

    return-void

    .line 998
    :cond_0
    const v0, 0x7f0800f2

    :try_start_0
    invoke-virtual {p0, v0}, Landroid/app/Activity;->findViewById(I)Landroid/view/View;

    move-result-object p0

    .line 999
    instance-of v0, p0, Landroid/widget/ListView;

    if-eqz v0, :cond_a

    invoke-virtual {p0}, Landroid/view/View;->getHeight()I

    move-result v0

    if-lez v0, :cond_a

    .line 1000
    move-object v0, p0

    check-cast v0, Landroid/widget/ListView;

    .line 1001
    nop

    .line 1002
    const v1, 0x7e024859

    invoke-virtual {v0, v1}, Landroid/widget/ListView;->getTag(I)Ljava/lang/Object;

    move-result-object v2

    .line 1003
    instance-of v3, v2, [I

    const/4 v4, 0x0

    if-eqz v3, :cond_1

    check-cast v2, [I

    goto :goto_0

    :cond_1
    move-object v2, v4

    .line 1004
    :goto_0
    const/4 v3, 0x0

    const/4 v5, 0x1

    if-eqz v2, :cond_2

    invoke-virtual {v0}, Landroid/widget/ListView;->getPaddingTop()I

    move-result v6

    aget v7, v2, v5

    if-ne v6, v7, :cond_2

    aget v6, v2, v3

    goto :goto_1

    :cond_2
    invoke-virtual {v0}, Landroid/widget/ListView;->getPaddingTop()I

    move-result v6

    .line 1005
    :goto_1
    const/4 v7, 0x2

    if-ne p3, v5, :cond_7

    if-eqz p1, :cond_7

    if-eqz p2, :cond_7

    invoke-virtual {p1}, Landroid/view/View;->isShown()Z

    move-result p3

    if-eqz p3, :cond_7

    invoke-virtual {p2}, Landroid/view/View;->isShown()Z

    move-result p3

    if-eqz p3, :cond_7

    .line 1013
    new-array p3, v7, [I

    new-array v4, v7, [I

    new-array v8, v7, [I

    .line 1014
    invoke-virtual {p0, p3}, Landroid/view/View;->getLocationOnScreen([I)V

    invoke-virtual {p1, v4}, Landroid/view/View;->getLocationOnScreen([I)V

    invoke-virtual {p2, v8}, Landroid/view/View;->getLocationOnScreen([I)V

    .line 1015
    aget p0, v4, v5

    invoke-virtual {p1}, Landroid/view/View;->getHeight()I

    move-result v4

    add-int/2addr p0, v4

    aget v4, v8, v5

    invoke-virtual {p2}, Landroid/view/View;->getHeight()I

    move-result v8

    add-int/2addr v4, v8

    invoke-static {p0, v4}, Ljava/lang/Math;->max(II)I

    move-result p0

    aget p3, p3, v5

    sub-int/2addr p0, p3

    invoke-static {v3, p0}, Ljava/lang/Math;->max(II)I

    move-result p0

    .line 1016
    invoke-virtual {p1}, Landroid/view/View;->getHeight()I

    move-result p1

    invoke-virtual {p2}, Landroid/view/View;->getHeight()I

    move-result p2

    add-int/2addr p1, p2

    invoke-static {p0, p1}, Ljava/lang/Math;->min(II)I

    move-result p0

    add-int/2addr p0, v6

    .line 1017
    invoke-virtual {v0}, Landroid/widget/ListView;->getPaddingTop()I

    move-result p1

    if-ne p0, p1, :cond_3

    if-nez v2, :cond_3

    return-void

    .line 1018
    :cond_3
    if-eqz v2, :cond_4

    aget p1, v2, v5

    if-ne p1, p0, :cond_4

    invoke-virtual {v0}, Landroid/widget/ListView;->getPaddingTop()I

    move-result p1

    if-ne p0, p1, :cond_4

    invoke-virtual {v0}, Landroid/widget/ListView;->getClipToPadding()Z

    move-result p1

    if-eqz p1, :cond_4

    return-void

    .line 1019
    :cond_4
    invoke-virtual {v0}, Landroid/widget/ListView;->getPaddingBottom()I

    move-result p1

    invoke-static {v0, p0, p1}, Le/e/a/UiDialogs;->glassListPadding33(Landroid/view/ViewGroup;II)V

    .line 1020
    if-eqz v2, :cond_5

    aget v3, v2, v7

    goto :goto_2

    :cond_5
    invoke-virtual {v0}, Landroid/widget/ListView;->getClipToPadding()Z

    move-result p1

    if-eqz p1, :cond_6

    move v3, v5

    .line 1021
    :cond_6
    :goto_2
    invoke-virtual {v0, v5}, Landroid/widget/ListView;->setClipToPadding(Z)V

    .line 1022
    filled-new-array {v6, p0, v3}, [I

    move-result-object p0

    invoke-virtual {v0, v1, p0}, Landroid/widget/ListView;->setTag(ILjava/lang/Object;)V

    goto :goto_3

    .line 1006
    :cond_7
    if-eqz v2, :cond_9

    .line 1007
    invoke-virtual {v0}, Landroid/widget/ListView;->getPaddingBottom()I

    move-result p0

    invoke-static {v0, v6, p0}, Le/e/a/UiDialogs;->glassListPadding33(Landroid/view/ViewGroup;II)V

    .line 1008
    aget p0, v2, v7

    if-eqz p0, :cond_8

    move v3, v5

    :cond_8
    invoke-virtual {v0, v3}, Landroid/widget/ListView;->setClipToPadding(Z)V

    .line 1009
    invoke-virtual {v0, v1, v4}, Landroid/widget/ListView;->setTag(ILjava/lang/Object;)V
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_1
    .catch Ljava/lang/LinkageError; {:try_start_0 .. :try_end_0} :catch_0

    .line 1011
    :cond_9
    return-void

    .line 999
    :cond_a
    return-void

    .line 1023
    :catch_0
    move-exception p0

    goto :goto_3

    :catch_1
    move-exception p0

    :goto_3
    nop

    .line 1024
    return-void
.end method

.method public static glassDrawerSlide31(Landroid/view/View;F)V
    .registers 6

    .line 714
    if-eqz p0, :cond_4

    invoke-virtual {p0}, Landroid/view/View;->getId()I

    move-result v0

    const v1, 0x7f0800de

    if-ne v0, v1, :cond_4

    invoke-static {p1}, Ljava/lang/Float;->isNaN(F)Z

    move-result v0

    if-nez v0, :cond_4

    .line 715
    const/4 v0, 0x0

    cmpl-float v0, p1, v0

    const/4 v1, 0x1

    const/4 v2, 0x0

    if-lez v0, :cond_0

    move v0, v1

    goto :goto_0

    :cond_0
    move v0, v2

    .line 716
    :goto_0
    const v3, 0x7e02484d

    invoke-virtual {p0, v3}, Landroid/view/View;->getTag(I)Ljava/lang/Object;

    move-result-object v3

    if-nez v3, :cond_1

    move v1, v2

    :cond_1
    if-ne v0, v1, :cond_2

    return-void

    .line 717
    :cond_2
    invoke-virtual {p0}, Landroid/view/View;->getContext()Landroid/content/Context;

    move-result-object v1

    invoke-static {v1}, Le/e/a/UiDialogs;->owner(Landroid/content/Context;)Landroid/content/Context;

    move-result-object v1

    .line 718
    instance-of v2, v1, Landroid/app/Activity;

    if-eqz v2, :cond_3

    check-cast v1, Landroid/app/Activity;

    const/high16 v2, 0x3f800000    # 1.0f

    invoke-static {v2, p1}, Ljava/lang/Math;->min(FF)F

    move-result p1

    invoke-static {v1, p0, v0, p1}, Le/e/a/UiDialogs;->glassDrawerDraw31(Landroid/app/Activity;Landroid/view/View;ZF)V

    .line 719
    :cond_3
    return-void

    .line 714
    :cond_4
    return-void
.end method

.method private static glassDrawerX31(Landroid/view/View;IF)I
    .registers 5

    .line 721
    invoke-virtual {p0}, Landroid/view/View;->getWidth()I

    move-result v0

    int-to-float v0, v0

    const/high16 v1, 0x3f800000    # 1.0f

    sub-float/2addr v1, p2

    mul-float/2addr v0, v1

    invoke-static {v0}, Ljava/lang/Math;->round(F)I

    move-result p2

    .line 722
    invoke-virtual {p0}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    move-result-object v0

    .line 723
    instance-of v1, v0, Landroidx/drawerlayout/widget/DrawerLayout$LayoutParams;

    if-nez v1, :cond_0

    return p1

    .line 724
    :cond_0
    check-cast v0, Landroidx/drawerlayout/widget/DrawerLayout$LayoutParams;

    iget v0, v0, Landroidx/drawerlayout/widget/DrawerLayout$LayoutParams;->a:I

    .line 725
    invoke-virtual {p0}, Landroid/view/View;->getLayoutDirection()I

    move-result p0

    invoke-static {v0, p0}, Landroid/view/Gravity;->getAbsoluteGravity(II)I

    move-result p0

    and-int/lit8 p0, p0, 0x7

    const/4 v0, 0x5

    if-ne p0, v0, :cond_1

    const/4 p0, 0x1

    goto :goto_0

    :cond_1
    const/4 p0, 0x0

    .line 726
    :goto_0
    if-eqz p0, :cond_2

    neg-int p2, p2

    :cond_2
    add-int/2addr p1, p2

    return p1
.end method

.method private static glassEdge20(Z)I
    .registers 1

    .line 230
    if-eqz p0, :cond_0

    const p0, -0x68000001

    goto :goto_0

    :cond_0
    const/high16 p0, 0x66000000

    :goto_0
    return p0
.end method

.method static glassEdgeEnabled22(Landroid/content/Context;)Z
    .registers 3

    .line 271
    const/4 v0, 0x1

    :try_start_0
    invoke-static {p0}, Landroid/preference/PreferenceManager;->getDefaultSharedPreferences(Landroid/content/Context;)Landroid/content/SharedPreferences;

    move-result-object p0

    const-string v1, "nicoid_glass_dialog_edge"

    invoke-interface {p0, v1, v0}, Landroid/content/SharedPreferences;->getBoolean(Ljava/lang/String;Z)Z

    move-result p0
    :try_end_0
    .catch Ljava/lang/ClassCastException; {:try_start_0 .. :try_end_0} :catch_0

    return p0

    .line 272
    :catch_0
    move-exception p0

    return v0
.end method

.method private static glassElevated36(Landroid/content/Context;)I
    .registers 3

    .line 964
    invoke-static {p0}, Le/e/a/ThemeChoice;->isNight(Landroid/content/Context;)Z

    move-result v0

    .line 965
    if-eqz v0, :cond_0

    const v1, -0xf0d0c

    goto :goto_0

    :cond_0
    const v1, -0xdcd8d3

    :goto_0
    invoke-static {p0}, Le/e/a/UiDialogs;->surface(Landroid/content/Context;)I

    move-result p0

    if-eqz v0, :cond_1

    const/16 v0, 0x22

    goto :goto_1

    :cond_1
    const/16 v0, 0x16

    :goto_1
    invoke-static {v1, p0, v0}, Le/e/a/UiDialogs;->choiceMix(III)I

    move-result p0

    return p0
.end method

.method private static glassEnabled17(Landroid/content/Context;)Z
    .registers 3

    .line 35
    const/4 v0, 0x0

    :try_start_0
    invoke-static {p0}, Landroid/preference/PreferenceManager;->getDefaultSharedPreferences(Landroid/content/Context;)Landroid/content/SharedPreferences;

    move-result-object p0

    const-string v1, "nicoid_glass_choice_dialogs"

    invoke-interface {p0, v1, v0}, Landroid/content/SharedPreferences;->getBoolean(Ljava/lang/String;Z)Z

    move-result p0
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_0

    return p0

    .line 36
    :catch_0
    move-exception p0

    .line 37
    return v0
.end method

.method private static glassFace17(Landroid/content/Context;IIILandroid/graphics/Rect;)Landroid/graphics/drawable/Drawable;
    .registers 12

    .line 140
    const/16 v0, 0x18

    shl-int/2addr p2, v0

    const v1, 0xffffff

    and-int/2addr p1, v1

    or-int/2addr p2, p1

    invoke-static {p0, p2, v0}, Le/e/a/PanelUi;->round(Landroid/content/Context;II)Landroid/graphics/drawable/GradientDrawable;

    move-result-object v2

    .line 141
    if-eqz p3, :cond_0

    const/4 p1, 0x1

    invoke-static {p0, p1}, Le/e/a/PanelUi;->dp(Landroid/content/Context;I)I

    move-result p0

    invoke-static {p1, p0}, Ljava/lang/Math;->max(II)I

    move-result p0

    invoke-virtual {v2, p0, p3}, Landroid/graphics/drawable/GradientDrawable;->setStroke(II)V

    .line 142
    :cond_0
    iget p0, p4, Landroid/graphics/Rect;->left:I

    iget p1, p4, Landroid/graphics/Rect;->top:I

    or-int/2addr p0, p1

    iget p1, p4, Landroid/graphics/Rect;->right:I

    or-int/2addr p0, p1

    iget p1, p4, Landroid/graphics/Rect;->bottom:I

    or-int/2addr p0, p1

    if-nez p0, :cond_1

    return-object v2

    .line 143
    :cond_1
    new-instance v1, Landroid/graphics/drawable/InsetDrawable;

    iget v3, p4, Landroid/graphics/Rect;->left:I

    iget v4, p4, Landroid/graphics/Rect;->top:I

    iget v5, p4, Landroid/graphics/Rect;->right:I

    iget v6, p4, Landroid/graphics/Rect;->bottom:I

    invoke-direct/range {v1 .. v6}, Landroid/graphics/drawable/InsetDrawable;-><init>(Landroid/graphics/drawable/Drawable;IIII)V

    return-object v1
.end method

.method public static glassFindOverflow24(Landroid/app/Activity;)V
    .registers 8

    .line 552
    if-eqz p0, :cond_6

    invoke-virtual {p0}, Landroid/app/Activity;->isFinishing()Z

    move-result v0

    if-nez v0, :cond_6

    invoke-virtual {p0}, Landroid/app/Activity;->isDestroyed()Z

    move-result v0

    if-nez v0, :cond_6

    .line 554
    :try_start_0
    invoke-virtual {p0}, Landroid/app/Activity;->getWindow()Landroid/view/Window;

    move-result-object v0

    invoke-virtual {v0}, Landroid/view/Window;->getDecorView()Landroid/view/View;

    move-result-object v0

    .line 555
    invoke-virtual {v0}, Landroid/view/View;->getApplicationWindowToken()Landroid/os/IBinder;

    move-result-object v1

    .line 556
    if-nez v1, :cond_0

    return-void

    .line 558
    :cond_0
    const-string v2, "android.view.inspector.WindowInspector"

    invoke-static {v2}, Ljava/lang/Class;->forName(Ljava/lang/String;)Ljava/lang/Class;

    move-result-object v2

    .line 559
    const-string v3, "getGlobalWindowViews"

    const/4 v4, 0x0

    new-array v5, v4, [Ljava/lang/Class;

    invoke-virtual {v2, v3, v5}, Ljava/lang/Class;->getMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;

    move-result-object v2

    new-array v3, v4, [Ljava/lang/Object;

    const/4 v5, 0x0

    invoke-virtual {v2, v5, v3}, Ljava/lang/reflect/Method;->invoke(Ljava/lang/Object;[Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v2

    .line 558
    nop

    .line 560
    instance-of v3, v2, Ljava/util/List;

    if-nez v3, :cond_1

    return-void

    .line 561
    :cond_1
    check-cast v2, Ljava/util/List;

    invoke-interface {v2}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object v2

    :cond_2
    :goto_0
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    move-result v3

    if-nez v3, :cond_3

    .line 572
    goto :goto_1

    .line 561
    :cond_3
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v3

    .line 562
    instance-of v5, v3, Landroid/view/View;

    if-nez v5, :cond_4

    goto :goto_0

    .line 563
    :cond_4
    check-cast v3, Landroid/view/View;

    .line 564
    if-eq v3, v0, :cond_2

    invoke-virtual {v3}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    move-result-object v5

    invoke-virtual {v5}, Ljava/lang/Class;->getName()Ljava/lang/String;

    move-result-object v5

    const-string v6, "android.widget.PopupWindow$PopupDecorView"

    invoke-virtual {v5, v6}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v5

    if-eqz v5, :cond_2

    .line 565
    invoke-virtual {v3}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    move-result-object v5

    .line 566
    invoke-virtual {v3}, Landroid/view/View;->getApplicationWindowToken()Landroid/os/IBinder;

    move-result-object v6

    if-eq v6, v1, :cond_5

    .line 567
    instance-of v6, v5, Landroid/view/WindowManager$LayoutParams;

    if-eqz v6, :cond_2

    .line 568
    check-cast v5, Landroid/view/WindowManager$LayoutParams;

    iget-object v5, v5, Landroid/view/WindowManager$LayoutParams;->token:Landroid/os/IBinder;

    if-eq v5, v1, :cond_5

    goto :goto_0

    .line 569
    :cond_5
    const/16 v5, 0xb4

    filled-new-array {v5}, [I

    move-result-object v5

    invoke-static {v3, v4, v5}, Le/e/a/UiDialogs;->glassNativeMenu24(Landroid/view/View;I[I)Landroid/view/View;

    move-result-object v3

    .line 570
    if-eqz v3, :cond_2

    invoke-static {v3, p0}, Le/e/a/UiDialogs;->glassPane24(Landroid/view/View;Landroid/app/Activity;)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_1
    .catch Ljava/lang/LinkageError; {:try_start_0 .. :try_end_0} :catch_0

    goto :goto_0

    .line 572
    :catch_0
    move-exception p0

    goto :goto_1

    :catch_1
    move-exception p0

    .line 573
    :goto_1
    return-void

    .line 552
    :cond_6
    return-void
.end method

.method private static glassFrost17(Landroid/content/Context;)Z
    .registers 3

    .line 42
    const-string v0, "frosted"

    :try_start_0
    invoke-static {p0}, Landroid/preference/PreferenceManager;->getDefaultSharedPreferences(Landroid/content/Context;)Landroid/content/SharedPreferences;

    move-result-object p0

    .line 43
    const-string v1, "nicoid_glass_dialog_style"

    invoke-interface {p0, v1, v0}, Landroid/content/SharedPreferences;->getString(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    move-result-object p0

    .line 42
    invoke-virtual {v0, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result p0
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_0

    return p0

    .line 44
    :catch_0
    move-exception p0

    .line 45
    const/4 p0, 0x0

    return p0
.end method

.method private static glassHome24(Landroid/content/Context;)Z
    .registers 2

    .line 265
    instance-of v0, p0, Landroid/app/Activity;

    if-eqz v0, :cond_0

    invoke-virtual {p0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    move-result-object p0

    invoke-virtual {p0}, Ljava/lang/Class;->getName()Ljava/lang/String;

    move-result-object p0

    const-string v0, "com.sauzask.nicoid.NicoidVideoListActivity"

    invoke-virtual {v0, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result p0

    if-eqz p0, :cond_0

    const/4 p0, 0x1

    return p0

    :cond_0
    const/4 p0, 0x0

    return p0
.end method

.method private static glassId17(Landroid/view/View;)Ljava/lang/String;
    .registers 3

    .line 72
    invoke-virtual {p0}, Landroid/view/View;->getId()I

    move-result v0

    .line 73
    const-string v1, ""

    if-gtz v0, :cond_0

    return-object v1

    .line 74
    :cond_0
    :try_start_0
    invoke-virtual {p0}, Landroid/view/View;->getResources()Landroid/content/res/Resources;

    move-result-object p0

    invoke-virtual {p0, v0}, Landroid/content/res/Resources;->getResourceEntryName(I)Ljava/lang/String;

    move-result-object p0
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_0

    return-object p0

    .line 75
    :catch_0
    move-exception p0

    return-object v1
.end method

.method public static glassInfoBind36(Landroid/widget/Button;)V
    .registers 3

    .line 968
    if-nez p0, :cond_0

    return-void

    .line 969
    :cond_0
    invoke-virtual {p0}, Landroid/widget/Button;->getContext()Landroid/content/Context;

    move-result-object v0

    invoke-static {v0}, Le/e/a/UiDialogs;->owner(Landroid/content/Context;)Landroid/content/Context;

    move-result-object v0

    .line 970
    invoke-static {v0}, Le/e/a/UiDialogs;->glassHome24(Landroid/content/Context;)Z

    move-result v1

    if-eqz v1, :cond_1

    const-string v1, "nicoid_glass_main_bars"

    invoke-static {v0, v1}, Le/e/a/UiDialogs;->glassPref27(Landroid/content/Context;Ljava/lang/String;)Z

    move-result v0

    invoke-static {p0, v0}, Le/e/a/UiDialogs;->glassInfoButton35(Landroid/widget/Button;Z)V

    .line 971
    :cond_1
    return-void
.end method

.method private static glassInfoButton35(Landroid/widget/Button;Z)V
    .registers 15

    .line 1062
    if-nez p0, :cond_0

    return-void

    .line 1063
    :cond_0
    nop

    .line 1064
    invoke-virtual {p0}, Landroid/widget/Button;->getBackground()Landroid/graphics/drawable/Drawable;

    move-result-object v0

    .line 1065
    const v1, 0x7e024858

    invoke-virtual {p0, v1}, Landroid/widget/Button;->getTag(I)Ljava/lang/Object;

    move-result-object v2

    .line 1066
    instance-of v3, v2, [Ljava/lang/Object;

    const/4 v4, 0x0

    if-eqz v3, :cond_1

    check-cast v2, [Ljava/lang/Object;

    goto :goto_0

    :cond_1
    move-object v2, v4

    .line 1067
    :goto_0
    const/4 v3, 0x2

    const/4 v5, 0x0

    const/4 v6, 0x1

    if-nez p1, :cond_4

    .line 1068
    if-eqz v2, :cond_3

    .line 1069
    aget-object p1, v2, v6

    if-ne p1, v0, :cond_2

    .line 1070
    aget-object p1, v2, v5

    check-cast p1, Landroid/graphics/drawable/Drawable;

    invoke-static {p0, p1}, Le/e/a/UiDialogs;->glassSetView24(Landroid/view/View;Landroid/graphics/drawable/Drawable;)V

    .line 1071
    aget-object p1, v2, v3

    check-cast p1, Landroid/content/res/ColorStateList;

    invoke-virtual {p0, p1}, Landroid/widget/Button;->setBackgroundTintList(Landroid/content/res/ColorStateList;)V

    .line 1073
    :cond_2
    invoke-virtual {p0, v1, v4}, Landroid/widget/Button;->setTag(ILjava/lang/Object;)V

    .line 1075
    :cond_3
    return-void

    .line 1077
    :cond_4
    invoke-virtual {p0}, Landroid/widget/Button;->getContext()Landroid/content/Context;

    move-result-object p1

    .line 1078
    invoke-static {p1}, Le/e/a/ThemeChoice;->isNight(Landroid/content/Context;)Z

    move-result v7

    .line 1079
    invoke-virtual {p0}, Landroid/widget/Button;->getCurrentTextColor()I

    move-result v8

    invoke-static {p1}, Le/e/a/UiDialogs;->glassElevated36(Landroid/content/Context;)I

    move-result v9

    .line 1080
    invoke-static {v8, v9, v9}, Le/e/a/UiDialogs;->choiceReadable(III)Z

    move-result v10

    if-nez v10, :cond_6

    if-eqz v7, :cond_5

    const v9, -0xd6d4d1

    goto :goto_1

    :cond_5
    const v9, -0x100f0e

    .line 1081
    :cond_6
    :goto_1
    invoke-static {v8, v9, v9}, Le/e/a/UiDialogs;->choiceReadable(III)Z

    move-result v10

    if-nez v10, :cond_7

    return-void

    .line 1082
    :cond_7
    if-eqz v7, :cond_8

    const/16 v10, 0x9c

    goto :goto_2

    :cond_8
    const/16 v10, 0xb5

    .line 1083
    :goto_2
    const/high16 v11, -0x1000000

    invoke-static {v9, v11, v10}, Le/e/a/UiDialogs;->choiceMix(III)I

    move-result v11

    const/4 v12, -0x1

    invoke-static {v9, v12, v10}, Le/e/a/UiDialogs;->choiceMix(III)I

    move-result v12

    invoke-static {v8, v11, v12}, Le/e/a/UiDialogs;->choiceReadable(III)Z

    move-result v8

    if-nez v8, :cond_9

    .line 1084
    const/16 v10, 0xef

    .line 1085
    :cond_9
    invoke-static {p1}, Le/e/a/UiDialogs;->glassEdgeEnabled22(Landroid/content/Context;)Z

    move-result v8

    if-eqz v8, :cond_a

    invoke-static {v7}, Le/e/a/UiDialogs;->glassEdge20(Z)I

    move-result v8

    goto :goto_3

    :cond_a
    move v8, v5

    .line 1086
    :goto_3
    if-eqz v2, :cond_b

    aget-object v11, v2, v6

    if-ne v11, v0, :cond_b

    const/4 v11, 0x3

    aget-object v11, v2, v11

    check-cast v11, Ljava/lang/Integer;

    invoke-virtual {v11}, Ljava/lang/Integer;->intValue()I

    move-result v11

    if-ne v11, v9, :cond_b

    .line 1087
    const/4 v11, 0x4

    aget-object v11, v2, v11

    check-cast v11, Ljava/lang/Integer;

    invoke-virtual {v11}, Ljava/lang/Integer;->intValue()I

    move-result v11

    if-ne v11, v8, :cond_b

    return-void

    .line 1088
    :cond_b
    if-eqz v2, :cond_c

    aget-object v11, v2, v6

    if-ne v11, v0, :cond_c

    aget-object v11, v2, v5

    check-cast v11, Landroid/graphics/drawable/Drawable;

    goto :goto_4

    :cond_c
    move-object v11, v0

    .line 1089
    :goto_4
    if-eqz v2, :cond_d

    aget-object v6, v2, v6

    if-ne v6, v0, :cond_d

    .line 1090
    aget-object v0, v2, v3

    check-cast v0, Landroid/content/res/ColorStateList;

    goto :goto_5

    :cond_d
    invoke-virtual {p0}, Landroid/widget/Button;->getBackgroundTintList()Landroid/content/res/ColorStateList;

    move-result-object v0

    .line 1089
    :goto_5
    nop

    .line 1091
    new-instance v2, Landroid/graphics/Rect;

    invoke-direct {v2}, Landroid/graphics/Rect;-><init>()V

    invoke-static {p1, v9, v10, v8, v2}, Le/e/a/UiDialogs;->glassFace17(Landroid/content/Context;IIILandroid/graphics/Rect;)Landroid/graphics/drawable/Drawable;

    move-result-object v2

    .line 1092
    if-eqz v7, :cond_e

    const v3, 0x30ffffff

    goto :goto_6

    :cond_e
    const/high16 v3, 0x30000000

    .line 1093
    :goto_6
    new-instance v6, Landroid/graphics/drawable/RippleDrawable;

    .line 1094
    invoke-static {v3}, Landroid/content/res/ColorStateList;->valueOf(I)Landroid/content/res/ColorStateList;

    move-result-object v3

    new-instance v7, Landroid/graphics/Rect;

    invoke-direct {v7}, Landroid/graphics/Rect;-><init>()V

    const/16 v10, 0xff

    invoke-static {p1, v9, v10, v5, v7}, Le/e/a/UiDialogs;->glassFace17(Landroid/content/Context;IIILandroid/graphics/Rect;)Landroid/graphics/drawable/Drawable;

    move-result-object p1

    .line 1093
    invoke-direct {v6, v3, v2, p1}, Landroid/graphics/drawable/RippleDrawable;-><init>(Landroid/content/res/ColorStateList;Landroid/graphics/drawable/Drawable;Landroid/graphics/drawable/Drawable;)V

    .line 1095
    invoke-virtual {p0, v4}, Landroid/widget/Button;->setBackgroundTintList(Landroid/content/res/ColorStateList;)V

    .line 1096
    invoke-static {p0, v6}, Le/e/a/UiDialogs;->glassSetView24(Landroid/view/View;Landroid/graphics/drawable/Drawable;)V

    .line 1097
    invoke-static {v9}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object p1

    invoke-static {v8}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v2

    filled-new-array {v11, v6, v0, p1, v2}, [Ljava/lang/Object;

    move-result-object p1

    invoke-virtual {p0, v1, p1}, Landroid/widget/Button;->setTag(ILjava/lang/Object;)V

    .line 1098
    return-void
.end method

.method private static glassInfoRaise37(Landroid/view/View;Landroid/widget/Button;I)I
    .registers 15

    .line 978
    const v0, 0x7e02485c

    invoke-virtual {p0, v0}, Landroid/view/View;->getTag(I)Ljava/lang/Object;

    move-result-object v1

    .line 979
    instance-of v2, v1, [Ljava/lang/Object;

    const/4 v3, 0x0

    if-eqz v2, :cond_0

    move-object v2, v1

    check-cast v2, [Ljava/lang/Object;

    goto :goto_0

    :cond_0
    move-object v2, v3

    .line 980
    :goto_0
    const/4 v4, 0x0

    if-nez v2, :cond_1

    move-object v5, v3

    goto :goto_1

    :cond_1
    aget-object v5, v2, v4

    check-cast v5, Ljava/lang/ref/WeakReference;

    invoke-virtual {v5}, Ljava/lang/ref/WeakReference;->get()Ljava/lang/Object;

    move-result-object v5

    check-cast v5, Landroid/widget/Button;

    .line 981
    :goto_1
    if-eqz p1, :cond_3

    invoke-virtual {p1}, Landroid/widget/Button;->isAttachedToWindow()Z

    move-result v6

    if-eqz v6, :cond_2

    invoke-virtual {p1}, Landroid/widget/Button;->getHeight()I

    move-result v6

    if-lez v6, :cond_2

    .line 982
    invoke-virtual {p1}, Landroid/widget/Button;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    move-result-object v6

    instance-of v6, v6, Landroid/widget/LinearLayout$LayoutParams;

    if-nez v6, :cond_3

    :cond_2
    move-object p1, v3

    .line 983
    :cond_3
    const/4 v6, 0x2

    const/4 v7, 0x1

    if-eqz v5, :cond_5

    if-eq v5, p1, :cond_5

    invoke-virtual {v5}, Landroid/widget/Button;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    move-result-object v8

    instance-of v8, v8, Landroid/widget/LinearLayout$LayoutParams;

    if-eqz v8, :cond_5

    .line 984
    invoke-virtual {v5}, Landroid/widget/Button;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    move-result-object v8

    check-cast v8, Landroid/widget/LinearLayout$LayoutParams;

    .line 985
    aget-object v9, v2, v7

    check-cast v9, [I

    .line 986
    iget v10, v8, Landroid/widget/LinearLayout$LayoutParams;->topMargin:I

    aget v11, v9, v7

    if-ne v10, v11, :cond_4

    .line 987
    aget v9, v9, v4

    iput v9, v8, Landroid/widget/LinearLayout$LayoutParams;->topMargin:I

    .line 988
    invoke-virtual {v5, v8}, Landroid/widget/Button;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 990
    :cond_4
    aget-object v2, v2, v6

    check-cast v2, Ljava/lang/Float;

    invoke-virtual {v2}, Ljava/lang/Float;->floatValue()F

    move-result v2

    invoke-virtual {v5, v2}, Landroid/widget/Button;->setTranslationY(F)V

    .line 992
    move-object v2, v3

    .line 994
    :cond_5
    if-eqz p1, :cond_d

    if-lez p2, :cond_d

    .line 998
    invoke-virtual {p1}, Landroid/widget/Button;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    move-result-object v1

    check-cast v1, Landroid/widget/LinearLayout$LayoutParams;

    .line 999
    if-eqz v2, :cond_6

    if-ne v5, p1, :cond_6

    move v5, v7

    goto :goto_2

    :cond_6
    move v5, v4

    .line 1000
    :goto_2
    if-eqz v5, :cond_7

    aget-object v3, v2, v7

    check-cast v3, [I

    .line 1001
    :cond_7
    if-eqz v5, :cond_8

    iget v8, v1, Landroid/widget/LinearLayout$LayoutParams;->topMargin:I

    aget v9, v3, v7

    if-ne v8, v9, :cond_8

    aget v4, v3, v4

    goto :goto_3

    :cond_8
    iget v4, v1, Landroid/widget/LinearLayout$LayoutParams;->topMargin:I

    .line 1002
    :goto_3
    if-eqz v5, :cond_9

    aget-object v2, v2, v6

    check-cast v2, Ljava/lang/Float;

    invoke-virtual {v2}, Ljava/lang/Float;->floatValue()F

    move-result v2

    goto :goto_4

    :cond_9
    invoke-virtual {p1}, Landroid/widget/Button;->getTranslationY()F

    move-result v2

    .line 1003
    :goto_4
    invoke-virtual {p1}, Landroid/widget/Button;->getHeight()I

    move-result v6

    .line 1004
    sub-int v8, v4, v6

    .line 1005
    iget v9, v1, Landroid/widget/LinearLayout$LayoutParams;->topMargin:I

    if-eq v9, v8, :cond_a

    .line 1006
    iput v8, v1, Landroid/widget/LinearLayout$LayoutParams;->topMargin:I

    .line 1007
    invoke-virtual {p1, v1}, Landroid/widget/Button;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 1009
    :cond_a
    invoke-virtual {p1}, Landroid/widget/Button;->getTranslationY()F

    move-result v1

    int-to-float p2, p2

    sub-float p2, v2, p2

    cmpl-float v1, v1, p2

    if-eqz v1, :cond_b

    invoke-virtual {p1, p2}, Landroid/widget/Button;->setTranslationY(F)V

    .line 1010
    :cond_b
    if-eqz v5, :cond_c

    aget p2, v3, v7

    if-ne p2, v8, :cond_c

    goto :goto_5

    .line 1011
    :cond_c
    new-instance p2, Ljava/lang/ref/WeakReference;

    invoke-direct {p2, p1}, Ljava/lang/ref/WeakReference;-><init>(Ljava/lang/Object;)V

    filled-new-array {v4, v8}, [I

    move-result-object p1

    invoke-static {v2}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    move-result-object v1

    filled-new-array {p2, p1, v1}, [Ljava/lang/Object;

    move-result-object p1

    invoke-virtual {p0, v0, p1}, Landroid/view/View;->setTag(ILjava/lang/Object;)V

    .line 1012
    :goto_5
    return v6

    .line 995
    :cond_d
    if-eqz v1, :cond_e

    invoke-virtual {p0, v0, v3}, Landroid/view/View;->setTag(ILjava/lang/Object;)V

    .line 996
    :cond_e
    return v4
.end method

.method private static glassInlineChild35(Landroid/view/View;Landroid/view/View;)Z
    .registers 7

    .line 894
    const/4 v0, 0x0

    move v1, v0

    :goto_0
    const/4 v2, 0x1

    if-eqz p0, :cond_3

    const/16 v3, 0x1b

    if-ge v1, v3, :cond_3

    .line 895
    const-string v3, "nicoid-inline-video-content"

    invoke-virtual {p0}, Landroid/view/View;->getTag()Ljava/lang/Object;

    move-result-object v4

    invoke-virtual {v3, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v3

    if-eqz v3, :cond_0

    return v2

    .line 896
    :cond_0
    if-ne p0, p1, :cond_1

    return v0

    .line 897
    :cond_1
    invoke-virtual {p0}, Landroid/view/View;->getParent()Landroid/view/ViewParent;

    move-result-object p0

    .line 898
    instance-of v2, p0, Landroid/view/View;

    if-eqz v2, :cond_2

    check-cast p0, Landroid/view/View;

    goto :goto_1

    :cond_2
    const/4 p0, 0x0

    .line 894
    :goto_1
    add-int/lit8 v1, v1, 0x1

    goto :goto_0

    .line 900
    :cond_3
    return v2
.end method

.method private static glassListPadding33(Landroid/view/ViewGroup;II)V
    .registers 5

    .line 888
    invoke-virtual {p0}, Landroid/view/ViewGroup;->getPaddingTop()I

    move-result v0

    if-ne v0, p1, :cond_0

    invoke-virtual {p0}, Landroid/view/ViewGroup;->getPaddingBottom()I

    move-result v0

    if-ne v0, p2, :cond_0

    return-void

    .line 889
    :cond_0
    invoke-virtual {p0}, Landroid/view/ViewGroup;->isPaddingRelative()Z

    move-result v0

    if-eqz v0, :cond_1

    .line 890
    invoke-virtual {p0}, Landroid/view/ViewGroup;->getPaddingStart()I

    move-result v0

    invoke-virtual {p0}, Landroid/view/ViewGroup;->getPaddingEnd()I

    move-result v1

    invoke-virtual {p0, v0, p1, v1, p2}, Landroid/view/ViewGroup;->setPaddingRelative(IIII)V

    goto :goto_0

    .line 891
    :cond_1
    invoke-virtual {p0}, Landroid/view/ViewGroup;->getPaddingLeft()I

    move-result v0

    invoke-virtual {p0}, Landroid/view/ViewGroup;->getPaddingRight()I

    move-result v1

    invoke-virtual {p0, v0, p1, v1, p2}, Landroid/view/ViewGroup;->setPadding(IIII)V

    .line 892
    :goto_0
    return-void
.end method

.method public static glassLiveNav41(Landroid/widget/LinearLayout;Landroid/widget/ListView;)V
    .registers 27

    .line 1430
    move-object/from16 v0, p0

    move-object/from16 v5, p1

    if-eqz v0, :cond_d

    if-eqz v5, :cond_d

    invoke-virtual {v5}, Landroid/widget/ListView;->getParent()Landroid/view/ViewParent;

    move-result-object v1

    instance-of v1, v1, Landroid/widget/FrameLayout;

    if-eqz v1, :cond_d

    .line 1431
    invoke-virtual {v5}, Landroid/widget/ListView;->getParent()Landroid/view/ViewParent;

    move-result-object v1

    check-cast v1, Landroid/widget/FrameLayout;

    .line 1433
    invoke-virtual {v1}, Landroid/widget/FrameLayout;->getParent()Landroid/view/ViewParent;

    move-result-object v2

    if-ne v2, v0, :cond_c

    const v9, 0x7e02485f

    invoke-virtual {v0, v9}, Landroid/widget/LinearLayout;->getTag(I)Ljava/lang/Object;

    move-result-object v2

    if-nez v2, :cond_c

    .line 1434
    invoke-virtual {v0}, Landroid/widget/LinearLayout;->getContext()Landroid/content/Context;

    move-result-object v2

    .line 1435
    const-string v3, "nicoid_glass_main_bars"

    invoke-static {v2, v3}, Le/e/a/UiDialogs;->glassPref27(Landroid/content/Context;Ljava/lang/String;)Z

    move-result v3

    if-nez v3, :cond_0

    return-void

    .line 1436
    :cond_0
    const-string v3, "nicoid-live-navigation"

    invoke-virtual {v0, v3}, Landroid/widget/LinearLayout;->findViewWithTag(Ljava/lang/Object;)Landroid/view/View;

    move-result-object v3

    .line 1437
    const-string v4, "nicoid-live-bottom-refresh"

    invoke-virtual {v1, v4}, Landroid/widget/FrameLayout;->findViewWithTag(Ljava/lang/Object;)Landroid/view/View;

    move-result-object v6

    .line 1438
    if-eqz v3, :cond_b

    invoke-virtual {v3}, Landroid/view/View;->getParent()Landroid/view/ViewParent;

    move-result-object v4

    if-ne v4, v0, :cond_b

    if-eqz v6, :cond_b

    invoke-virtual {v6}, Landroid/view/View;->getParent()Landroid/view/ViewParent;

    move-result-object v4

    if-ne v4, v1, :cond_b

    .line 1439
    invoke-virtual {v6}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    move-result-object v4

    instance-of v4, v4, Landroid/widget/FrameLayout$LayoutParams;

    if-nez v4, :cond_1

    goto/16 :goto_4

    .line 1440
    :cond_1
    invoke-virtual {v0, v1}, Landroid/widget/LinearLayout;->indexOfChild(Landroid/view/View;)I

    move-result v4

    const/4 v7, 0x1

    add-int/2addr v4, v7

    invoke-virtual {v0, v3}, Landroid/widget/LinearLayout;->indexOfChild(Landroid/view/View;)I

    move-result v8

    sub-int/2addr v8, v4

    add-int/2addr v8, v7

    .line 1441
    if-lez v4, :cond_a

    if-lt v8, v7, :cond_a

    const/4 v10, 0x2

    if-gt v8, v10, :cond_a

    .line 1442
    new-array v11, v8, [Landroid/view/View;

    .line 1443
    new-array v12, v8, [Landroid/widget/LinearLayout$LayoutParams;

    .line 1444
    nop

    .line 1445
    const/4 v14, 0x0

    const/4 v15, 0x0

    :goto_0
    if-lt v14, v8, :cond_7

    .line 1454
    invoke-virtual {v6}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    move-result-object v14

    check-cast v14, Landroid/widget/FrameLayout$LayoutParams;

    .line 1455
    move/from16 v16, v10

    invoke-virtual {v5}, Landroid/widget/ListView;->getPaddingBottom()I

    move-result v10

    const/16 v17, 0x0

    iget v13, v14, Landroid/widget/FrameLayout$LayoutParams;->bottomMargin:I

    .line 1456
    invoke-virtual {v3}, Landroid/view/View;->getBackground()Landroid/graphics/drawable/Drawable;

    move-result-object v18

    invoke-virtual {v6}, Landroid/view/View;->getBackground()Landroid/graphics/drawable/Drawable;

    move-result-object v19

    .line 1457
    invoke-static {v2}, Le/e/a/ThemeChoice;->isNight(Landroid/content/Context;)Z

    move-result v20

    .line 1458
    if-eqz v20, :cond_2

    const/16 v21, 0xb9

    goto :goto_1

    :cond_2
    const/16 v21, 0xce

    :goto_1
    move/from16 v9, v21

    invoke-static {v2}, Le/e/a/UiDialogs;->surface(Landroid/content/Context;)I

    move-result v7

    move-object/from16 v22, v11

    invoke-static/range {v20 .. v20}, Le/e/a/DialogColors;->ink(Z)I

    move-result v11

    .line 1459
    move-object/from16 v23, v12

    const/high16 v12, -0x1000000

    invoke-static {v7, v12, v9}, Le/e/a/UiDialogs;->choiceMix(III)I

    move-result v12

    move/from16 v24, v15

    const/4 v15, -0x1

    invoke-static {v7, v15, v9}, Le/e/a/UiDialogs;->choiceMix(III)I

    move-result v0

    invoke-static {v11, v12, v0}, Le/e/a/UiDialogs;->choiceReadable(III)Z

    move-result v0

    if-nez v0, :cond_3

    const/16 v9, 0xde

    .line 1460
    :cond_3
    shl-int/lit8 v9, v9, 0x18

    const v0, 0xffffff

    and-int/2addr v7, v0

    or-int/2addr v9, v7

    if-eqz v20, :cond_4

    const v0, 0x35ffffff

    goto :goto_2

    :cond_4
    const/high16 v0, 0x26000000

    .line 1461
    :goto_2
    const/16 v7, 0xa

    invoke-static {v2, v9, v7}, Le/e/a/PanelUi;->round(Landroid/content/Context;II)Landroid/graphics/drawable/GradientDrawable;

    move-result-object v7

    .line 1462
    new-instance v11, Landroid/graphics/drawable/GradientDrawable;

    invoke-direct {v11}, Landroid/graphics/drawable/GradientDrawable;-><init>()V

    .line 1463
    const/4 v12, 0x1

    invoke-virtual {v11, v12}, Landroid/graphics/drawable/GradientDrawable;->setShape(I)V

    .line 1464
    invoke-virtual {v11, v9}, Landroid/graphics/drawable/GradientDrawable;->setColor(I)V

    .line 1465
    invoke-static {v2}, Le/e/a/UiDialogs;->glassEdgeEnabled22(Landroid/content/Context;)Z

    move-result v9

    if-eqz v9, :cond_5

    .line 1466
    invoke-static {v2, v12}, Le/e/a/PanelUi;->dp(Landroid/content/Context;I)I

    move-result v9

    invoke-static {v12, v9}, Ljava/lang/Math;->max(II)I

    move-result v9

    .line 1467
    invoke-virtual {v7, v9, v0}, Landroid/graphics/drawable/GradientDrawable;->setStroke(II)V

    .line 1468
    invoke-virtual {v11, v9, v0}, Landroid/graphics/drawable/GradientDrawable;->setStroke(II)V

    .line 1470
    :cond_5
    new-instance v0, Landroid/widget/LinearLayout;

    invoke-direct {v0, v2}, Landroid/widget/LinearLayout;-><init>(Landroid/content/Context;)V

    .line 1471
    const/4 v12, 0x1

    invoke-virtual {v0, v12}, Landroid/widget/LinearLayout;->setOrientation(I)V

    .line 1472
    move/from16 v2, v17

    :goto_3
    if-lt v2, v8, :cond_6

    .line 1476
    new-instance v2, Landroid/widget/FrameLayout$LayoutParams;

    const/4 v8, -0x2

    const/16 v9, 0x50

    invoke-direct {v2, v15, v8, v9}, Landroid/widget/FrameLayout$LayoutParams;-><init>(III)V

    invoke-virtual {v1, v0, v2}, Landroid/widget/FrameLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 1477
    add-int v15, v13, v24

    iput v15, v14, Landroid/widget/FrameLayout$LayoutParams;->bottomMargin:I

    .line 1478
    invoke-virtual {v6, v14}, Landroid/view/View;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 1479
    invoke-virtual {v5}, Landroid/widget/ListView;->getPaddingLeft()I

    move-result v2

    invoke-virtual {v5}, Landroid/widget/ListView;->getPaddingTop()I

    move-result v8

    invoke-virtual {v5}, Landroid/widget/ListView;->getPaddingRight()I

    move-result v9

    add-int v15, v10, v24

    invoke-virtual {v5, v2, v8, v9, v15}, Landroid/widget/ListView;->setPadding(IIII)V

    .line 1480
    invoke-static {v3, v7}, Le/e/a/UiDialogs;->glassSetView24(Landroid/view/View;Landroid/graphics/drawable/Drawable;)V

    .line 1481
    invoke-static {v6, v11}, Le/e/a/UiDialogs;->glassSetView24(Landroid/view/View;Landroid/graphics/drawable/Drawable;)V

    .line 1482
    move-object v9, v7

    filled-new-array {v4, v10, v13}, [I

    move-result-object v7

    .line 1483
    const/4 v2, 0x4

    new-array v8, v2, [Landroid/graphics/drawable/Drawable;

    aput-object v18, v8, v17

    const/16 v21, 0x1

    aput-object v19, v8, v21

    aput-object v9, v8, v16

    const/4 v2, 0x3

    aput-object v11, v8, v2

    move-object v2, v0

    move-object/from16 v3, v22

    move-object/from16 v4, v23

    filled-new-array/range {v1 .. v8}, [Ljava/lang/Object;

    move-result-object v0

    .line 1482
    const v5, 0x7e02485f

    move-object/from16 v1, p0

    invoke-virtual {v1, v5, v0}, Landroid/widget/LinearLayout;->setTag(ILjava/lang/Object;)V

    .line 1484
    return-void

    .line 1473
    :cond_6
    move-object v9, v7

    const v5, 0x7e02485f

    const/16 v21, 0x1

    move-object v7, v0

    move-object v0, v1

    move-object/from16 v1, p0

    aget-object v12, v22, v2

    invoke-virtual {v1, v12}, Landroid/widget/LinearLayout;->removeView(Landroid/view/View;)V

    .line 1474
    aget-object v12, v22, v2

    new-instance v5, Landroid/widget/LinearLayout$LayoutParams;

    aget-object v15, v23, v2

    invoke-direct {v5, v15}, Landroid/widget/LinearLayout$LayoutParams;-><init>(Landroid/widget/LinearLayout$LayoutParams;)V

    invoke-virtual {v7, v12, v5}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 1472
    add-int/lit8 v2, v2, 0x1

    move-object/from16 v5, p1

    move-object v1, v0

    move-object v0, v7

    move-object v7, v9

    const/4 v15, -0x1

    goto :goto_3

    .line 1446
    :cond_7
    move-object/from16 v16, v1

    move-object v1, v0

    move-object/from16 v0, v16

    move/from16 v21, v7

    move/from16 v16, v10

    move-object/from16 v22, v11

    move-object/from16 v23, v12

    move/from16 v24, v15

    const/16 v17, 0x0

    add-int v5, v4, v14

    invoke-virtual {v1, v5}, Landroid/widget/LinearLayout;->getChildAt(I)Landroid/view/View;

    move-result-object v5

    .line 1447
    invoke-virtual {v5}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    move-result-object v7

    instance-of v7, v7, Landroid/widget/LinearLayout$LayoutParams;

    if-eqz v7, :cond_9

    invoke-virtual {v5}, Landroid/view/View;->getVisibility()I

    move-result v7

    if-nez v7, :cond_9

    .line 1448
    invoke-virtual {v5}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    move-result-object v7

    check-cast v7, Landroid/widget/LinearLayout$LayoutParams;

    .line 1449
    iget v9, v7, Landroid/widget/LinearLayout$LayoutParams;->height:I

    if-lez v9, :cond_8

    iget v9, v7, Landroid/widget/LinearLayout$LayoutParams;->weight:F

    const/4 v10, 0x0

    cmpl-float v9, v9, v10

    if-nez v9, :cond_8

    iget v9, v7, Landroid/widget/LinearLayout$LayoutParams;->topMargin:I

    if-ltz v9, :cond_8

    iget v9, v7, Landroid/widget/LinearLayout$LayoutParams;->bottomMargin:I

    if-ltz v9, :cond_8

    .line 1450
    aput-object v5, v22, v14

    .line 1451
    aput-object v7, v23, v14

    .line 1452
    iget v5, v7, Landroid/widget/LinearLayout$LayoutParams;->height:I

    iget v9, v7, Landroid/widget/LinearLayout$LayoutParams;->topMargin:I

    add-int/2addr v5, v9

    iget v7, v7, Landroid/widget/LinearLayout$LayoutParams;->bottomMargin:I

    add-int/2addr v5, v7

    add-int v15, v24, v5

    .line 1445
    add-int/lit8 v14, v14, 0x1

    move-object v5, v1

    move-object v1, v0

    move-object v0, v5

    move-object/from16 v5, p1

    move/from16 v10, v16

    move/from16 v7, v21

    move-object/from16 v11, v22

    move-object/from16 v12, v23

    const v9, 0x7e02485f

    goto/16 :goto_0

    .line 1449
    :cond_8
    return-void

    .line 1447
    :cond_9
    return-void

    .line 1441
    :cond_a
    return-void

    .line 1439
    :cond_b
    :goto_4
    return-void

    .line 1433
    :cond_c
    return-void

    .line 1430
    :cond_d
    return-void
.end method

.method public static glassLiveRestore43(Landroid/widget/LinearLayout;)V
    .registers 16

    .line 1489
    if-nez p0, :cond_0

    return-void

    .line 1490
    :cond_0
    const v0, 0x7e02485f

    invoke-virtual {p0, v0}, Landroid/widget/LinearLayout;->getTag(I)Ljava/lang/Object;

    move-result-object v1

    .line 1491
    instance-of v2, v1, [Ljava/lang/Object;

    if-nez v2, :cond_1

    return-void

    .line 1492
    :cond_1
    check-cast v1, [Ljava/lang/Object;

    .line 1493
    const/4 v2, 0x0

    invoke-virtual {p0, v0, v2}, Landroid/widget/LinearLayout;->setTag(ILjava/lang/Object;)V

    .line 1494
    const/4 v0, 0x0

    aget-object v2, v1, v0

    check-cast v2, Landroid/widget/FrameLayout;

    .line 1495
    const/4 v3, 0x1

    aget-object v4, v1, v3

    check-cast v4, Landroid/widget/LinearLayout;

    .line 1496
    const/4 v5, 0x2

    aget-object v6, v1, v5

    check-cast v6, [Landroid/view/View;

    .line 1497
    const/4 v7, 0x3

    aget-object v8, v1, v7

    check-cast v8, [Landroid/widget/LinearLayout$LayoutParams;

    .line 1498
    const/4 v9, 0x4

    aget-object v9, v1, v9

    check-cast v9, Landroid/widget/ListView;

    .line 1499
    const/4 v10, 0x5

    aget-object v10, v1, v10

    check-cast v10, Landroid/view/View;

    .line 1500
    const/4 v11, 0x6

    aget-object v11, v1, v11

    check-cast v11, [I

    .line 1501
    const/4 v12, 0x7

    aget-object v1, v1, v12

    check-cast v1, [Landroid/graphics/drawable/Drawable;

    .line 1502
    invoke-virtual {v2, v4}, Landroid/widget/FrameLayout;->removeView(Landroid/view/View;)V

    .line 1503
    move v2, v0

    :goto_0
    array-length v12, v6

    if-lt v2, v12, :cond_4

    .line 1507
    array-length p0, v6

    sub-int/2addr p0, v3

    aget-object p0, v6, p0

    .line 1508
    invoke-virtual {p0}, Landroid/view/View;->getBackground()Landroid/graphics/drawable/Drawable;

    move-result-object v2

    aget-object v4, v1, v5

    if-ne v2, v4, :cond_2

    aget-object v0, v1, v0

    invoke-static {p0, v0}, Le/e/a/UiDialogs;->glassSetView24(Landroid/view/View;Landroid/graphics/drawable/Drawable;)V

    .line 1509
    :cond_2
    invoke-virtual {v10}, Landroid/view/View;->getBackground()Landroid/graphics/drawable/Drawable;

    move-result-object p0

    aget-object v0, v1, v7

    if-ne p0, v0, :cond_3

    aget-object p0, v1, v3

    invoke-static {v10, p0}, Le/e/a/UiDialogs;->glassSetView24(Landroid/view/View;Landroid/graphics/drawable/Drawable;)V

    .line 1510
    :cond_3
    invoke-virtual {v10}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    move-result-object p0

    check-cast p0, Landroid/widget/FrameLayout$LayoutParams;

    .line 1511
    aget v0, v11, v5

    iput v0, p0, Landroid/widget/FrameLayout$LayoutParams;->bottomMargin:I

    .line 1512
    invoke-virtual {v10, p0}, Landroid/view/View;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 1513
    invoke-virtual {v9}, Landroid/widget/ListView;->getPaddingLeft()I

    move-result p0

    invoke-virtual {v9}, Landroid/widget/ListView;->getPaddingTop()I

    move-result v0

    invoke-virtual {v9}, Landroid/widget/ListView;->getPaddingRight()I

    move-result v1

    aget v2, v11, v3

    invoke-virtual {v9, p0, v0, v1, v2}, Landroid/widget/ListView;->setPadding(IIII)V

    .line 1514
    return-void

    .line 1504
    :cond_4
    aget-object v12, v6, v2

    invoke-virtual {v4, v12}, Landroid/widget/LinearLayout;->removeView(Landroid/view/View;)V

    .line 1505
    aget-object v12, v6, v2

    aget v13, v11, v0

    add-int/2addr v13, v2

    aget-object v14, v8, v2

    invoke-virtual {p0, v12, v13, v14}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;ILandroid/view/ViewGroup$LayoutParams;)V

    .line 1503
    add-int/lit8 v2, v2, 0x1

    goto :goto_0
.end method

.method private static glassLose257(Landroid/view/View;Landroid/view/Window;[ILandroid/graphics/Rect;)V
    .registers 10

    invoke-static {p0}, Le/e/a/UiDialogs;->glassDetach21(Landroid/view/View;)V

    const v0, 0x7e024818

    invoke-virtual {p0, v0}, Landroid/view/View;->getTag(I)Ljava/lang/Object;

    move-result-object v1

    invoke-virtual {p0}, Landroid/view/View;->getBackground()Landroid/graphics/drawable/Drawable;

    move-result-object v2

    if-ne v1, v2, :cond_0

    :try_start_0
    invoke-virtual {p0}, Landroid/view/View;->getContext()Landroid/content/Context;

    move-result-object v1

    const/4 v2, 0x0

    aget v3, p2, v2

    const/4 v2, 0x1

    aget v4, p2, v2

    const/4 v2, 0x2

    aget v5, p2, v2

    invoke-static {v1, v3, v4, v5, p3}, Le/e/a/UiDialogs;->glassFace17(Landroid/content/Context;IIILandroid/graphics/Rect;)Landroid/graphics/drawable/Drawable;

    move-result-object v1

    invoke-virtual {p1, v1}, Landroid/view/Window;->setBackgroundDrawable(Landroid/graphics/drawable/Drawable;)V

    invoke-virtual {p0, v0, v1}, Landroid/view/View;->setTag(ILjava/lang/Object;)V
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_0
    .catch Ljava/lang/LinkageError; {:try_start_0 .. :try_end_0} :catch_0

    :cond_0
    return-void

    :catch_0
    move-exception v0

    return-void
.end method

.method public static glassManaged30(Landroid/view/View;)Z
    .registers 4

    .line 776
    const/4 v0, 0x0

    if-nez p0, :cond_0

    return v0

    .line 777
    :cond_0
    invoke-virtual {p0}, Landroid/view/View;->getId()I

    move-result v1

    .line 778
    const v2, 0x7f0800de

    if-ne v1, v2, :cond_1

    const v2, 0x7e02484d

    invoke-virtual {p0, v2}, Landroid/view/View;->getTag(I)Ljava/lang/Object;

    move-result-object v2

    if-eqz v2, :cond_1

    goto :goto_0

    .line 779
    :cond_1
    const v2, 0x7f0800f2

    if-ne v1, v2, :cond_2

    const v1, 0x7e024851

    invoke-virtual {p0, v1}, Landroid/view/View;->getTag(I)Ljava/lang/Object;

    move-result-object p0

    if-eqz p0, :cond_2

    .line 778
    :goto_0
    const/4 p0, 0x1

    return p0

    :cond_2
    return v0
.end method

.method public static glassManagesAnimation18(Landroid/app/Dialog;)Z
    .registers 4

    .line 115
    instance-of v0, p0, Landroid/app/AlertDialog;

    const/4 v1, 0x0

    if-eqz v0, :cond_2

    invoke-virtual {p0}, Landroid/app/Dialog;->isShowing()Z

    move-result v0

    if-eqz v0, :cond_2

    .line 117
    :try_start_0
    invoke-virtual {p0}, Landroid/app/Dialog;->getContext()Landroid/content/Context;

    move-result-object v0

    invoke-static {v0}, Le/e/a/UiDialogs;->owner(Landroid/content/Context;)Landroid/content/Context;

    move-result-object v0

    .line 118
    invoke-virtual {p0}, Landroid/app/Dialog;->getWindow()Landroid/view/Window;

    move-result-object p0

    .line 119
    if-eqz v0, :cond_1

    if-eqz p0, :cond_1

    invoke-virtual {p0}, Landroid/view/Window;->isFloating()Z

    move-result v2

    if-eqz v2, :cond_1

    invoke-static {v0}, Le/e/a/UiDialogs;->glassEnabled17(Landroid/content/Context;)Z

    move-result v0

    if-eqz v0, :cond_1

    .line 120
    invoke-virtual {p0}, Landroid/view/Window;->getDecorView()Landroid/view/View;

    move-result-object p0

    const v0, 0x1020002

    invoke-virtual {p0, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    move-result-object p0

    .line 121
    if-eqz p0, :cond_0

    const/16 v0, 0x200

    filled-new-array {v0}, [I

    move-result-object v0

    invoke-static {p0, v1, v0}, Le/e/a/UiDialogs;->glassSafe17(Landroid/view/View;I[I)Z

    move-result p0
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_1
    .catch Ljava/lang/LinkageError; {:try_start_0 .. :try_end_0} :catch_0

    if-eqz p0, :cond_0

    const/4 p0, 0x1

    return p0

    :cond_0
    return v1

    .line 119
    :cond_1
    return v1

    .line 122
    :catch_0
    move-exception p0

    goto :goto_0

    :catch_1
    move-exception p0

    .line 123
    :goto_0
    return v1

    .line 115
    :cond_2
    return v1
.end method

.method private static glassMaySample24(Landroid/content/Context;)Z
    .registers 4

    .line 268
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    const/16 v1, 0x1f

    const/4 v2, 0x0

    if-lt v0, v1, :cond_1

    invoke-static {p0}, Le/e/a/UiDialogs;->glassFrost17(Landroid/content/Context;)Z

    move-result v0

    if-eqz v0, :cond_1

    invoke-static {p0}, Le/e/a/UiDialogs;->glassStrength22(Landroid/content/Context;)I

    move-result v0

    if-eqz v0, :cond_1

    .line 269
    const-string v0, "power"

    invoke-virtual {p0, v0}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    move-result-object p0

    check-cast p0, Landroid/os/PowerManager;

    .line 270
    if-eqz p0, :cond_0

    invoke-virtual {p0}, Landroid/os/PowerManager;->isPowerSaveMode()Z

    move-result p0

    if-eqz p0, :cond_0

    return v2

    :cond_0
    const/4 p0, 0x1

    return p0

    .line 268
    :cond_1
    return v2
.end method

.method private static glassModal258(Landroid/content/Context;Landroid/view/View;IIIII[ILandroid/graphics/Rect;)Landroid/graphics/drawable/Drawable;
    .registers 20

    move-object/from16 v0, p0

    move-object/from16 v1, p1

    move/from16 v2, p2

    move/from16 v3, p3

    move/from16 v4, p4

    move/from16 v5, p5

    move/from16 v6, p6

    move-object/from16 v7, p7

    move-object/from16 v8, p8

    const/4 v9, 0x0

    const/4 v10, 0x1

    invoke-static/range {v0 .. v10}, Le/e/a/UiDialogs;->glassCompose258(Landroid/content/Context;Landroid/view/View;IIIII[ILandroid/graphics/Rect;ZZ)Landroid/graphics/drawable/Drawable;

    move-result-object v0

    return-object v0
.end method

.method private static glassModalAlpha259(IIII)I
    .registers 10

    if-lez p3, :cond_1

    div-int/lit8 v0, p3, 0x2

    const/16 v1, 0x1c

    invoke-static {v0, v1}, Ljava/lang/Math;->min(II)I

    move-result v0

    sub-int v0, p2, v0

    const/16 v1, 0xa0

    invoke-static {v0, v1}, Ljava/lang/Math;->max(II)I

    move-result v0

    const/high16 v3, -0x1000000

    const/4 v4, -0x1

    :goto_0
    if-ge v0, p2, :cond_1

    invoke-static {p0, v3, v0}, Le/e/a/UiDialogs;->choiceMix(III)I

    move-result v1

    invoke-static {p0, v4, v0}, Le/e/a/UiDialogs;->choiceMix(III)I

    move-result v2

    invoke-static {p1, v1, v2}, Le/e/a/UiDialogs;->choiceReadable(III)Z

    move-result v5

    if-nez v5, :cond_0

    add-int/lit8 v0, v0, 0x8

    goto :goto_0

    :cond_0
    return v0

    :cond_1
    return p2
.end method

.method private static glassModalFace259(Landroid/content/Context;[ILandroid/graphics/Rect;)Landroid/graphics/drawable/Drawable;
    .registers 8

    const/4 v4, 0x0

    aget v0, p1, v4

    const/4 v4, 0x1

    aget v1, p1, v4

    const/4 v4, 0x2

    aget v2, p1, v4

    const/4 v4, 0x3

    aget v3, p1, v4

    invoke-static {p0}, Le/e/a/ThemeChoice;->isNight(Landroid/content/Context;)Z

    move-result v4

    invoke-static {v4}, Le/e/a/DialogColors;->ink(Z)I

    move-result v4

    invoke-static {v0, v4, v1, v3}, Le/e/a/UiDialogs;->glassModalAlpha259(IIII)I

    move-result v1

    invoke-static {p0, v0, v1, v2, p2}, Le/e/a/UiDialogs;->glassFace17(Landroid/content/Context;IIILandroid/graphics/Rect;)Landroid/graphics/drawable/Drawable;

    move-result-object v0

    return-object v0
.end method

.method private static glassModalRadius258(FI)I
    .registers 3

    const/16 v0, 0x64

    invoke-static {v0, p1}, Ljava/lang/Math;->min(II)I

    move-result p1

    const/4 v0, 0x0

    invoke-static {v0, p1}, Ljava/lang/Math;->max(II)I

    move-result p1

    int-to-float p1, p1

    const v0, 0x3c23d70a    # 0.01f

    mul-float p1, p1, v0

    mul-float p0, p0, p1

    const v0, 0x3dcccccd    # 0.1f

    mul-float v0, v0, p1

    const p1, 0x3e8f5c29    # 0.28f

    add-float v0, v0, p1

    mul-float p0, p0, v0

    invoke-static {p0}, Ljava/lang/Math;->round(F)I

    move-result p0

    return p0
.end method

.method private static glassNative17(Landroid/view/Window;I)Z
    .registers 8

    .line 87
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    const/16 v1, 0x1f

    const/4 v2, 0x0

    if-ge v0, v1, :cond_0

    return v2

    .line 89
    :cond_0
    :try_start_0
    const-class v0, Landroid/view/Window;

    const-string v1, "setBackgroundBlurRadius"

    const/4 v3, 0x1

    new-array v4, v3, [Ljava/lang/Class;

    sget-object v5, Ljava/lang/Integer;->TYPE:Ljava/lang/Class;

    aput-object v5, v4, v2

    invoke-virtual {v0, v1, v4}, Ljava/lang/Class;->getMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;

    move-result-object v0

    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object p1

    new-array v1, v3, [Ljava/lang/Object;

    aput-object p1, v1, v2

    invoke-virtual {v0, p0, v1}, Ljava/lang/reflect/Method;->invoke(Ljava/lang/Object;[Ljava/lang/Object;)Ljava/lang/Object;
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_1
    .catch Ljava/lang/LinkageError; {:try_start_0 .. :try_end_0} :catch_0

    .line 90
    return v3

    .line 91
    :catch_0
    move-exception p0

    goto :goto_0

    :catch_1
    move-exception p0

    .line 92
    :goto_0
    return v2
.end method

.method private static glassNativeMenu24(Landroid/view/View;I[I)Landroid/view/View;
    .registers 7

    .line 530
    const/16 v0, 0xc

    const/4 v1, 0x0

    if-gt p1, v0, :cond_5

    const/4 v0, 0x0

    aget v2, p2, v0

    add-int/lit8 v2, v2, -0x1

    aput v2, p2, v0

    if-ltz v2, :cond_5

    invoke-virtual {p0}, Landroid/view/View;->getVisibility()I

    move-result v2

    if-nez v2, :cond_5

    .line 531
    invoke-virtual {p0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    move-result-object v2

    invoke-virtual {v2}, Ljava/lang/Class;->getName()Ljava/lang/String;

    move-result-object v2

    .line 532
    instance-of v3, p0, Landroid/widget/ListView;

    if-eqz v3, :cond_1

    const-string v3, "android.widget.MenuPopupWindow$MenuDropDownListView"

    invoke-virtual {v2, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v3

    if-nez v3, :cond_0

    .line 533
    const-string v3, "androidx.appcompat.widget.MenuPopupWindow$MenuDropDownListView"

    invoke-virtual {v2, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v3

    if-nez v3, :cond_0

    .line 534
    const-string v3, "d.b.q.w$a"

    invoke-virtual {v2, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v2

    if-eqz v2, :cond_1

    :cond_0
    return-object p0

    .line 535
    :cond_1
    instance-of v2, p0, Landroid/view/ViewGroup;

    if-eqz v2, :cond_4

    .line 536
    check-cast p0, Landroid/view/ViewGroup;

    .line 537
    nop

    :goto_0
    invoke-virtual {p0}, Landroid/view/ViewGroup;->getChildCount()I

    move-result v2

    if-lt v0, v2, :cond_2

    goto :goto_1

    .line 538
    :cond_2
    invoke-virtual {p0, v0}, Landroid/view/ViewGroup;->getChildAt(I)Landroid/view/View;

    move-result-object v2

    add-int/lit8 v3, p1, 0x1

    invoke-static {v2, v3, p2}, Le/e/a/UiDialogs;->glassNativeMenu24(Landroid/view/View;I[I)Landroid/view/View;

    move-result-object v2

    .line 539
    if-eqz v2, :cond_3

    return-object v2

    .line 537
    :cond_3
    add-int/lit8 v0, v0, 0x1

    goto :goto_0

    .line 542
    :cond_4
    :goto_1
    return-object v1

    .line 530
    :cond_5
    return-object v1
.end method

.method public static glassNav27(Landroid/app/Activity;ZI)V
    .registers 13

    .line 808
    invoke-static {p0}, Le/e/a/UiDialogs;->glassHome24(Landroid/content/Context;)Z

    move-result v0

    if-nez v0, :cond_0

    return-void

    .line 810
    :cond_0
    :try_start_0
    invoke-virtual {p0}, Landroid/app/Activity;->getWindow()Landroid/view/Window;

    move-result-object p0

    .line 811
    invoke-virtual {p0}, Landroid/view/Window;->getDecorView()Landroid/view/View;

    move-result-object v0

    .line 812
    nop

    .line 813
    const v1, 0x7e02484f

    invoke-virtual {v0, v1}, Landroid/view/View;->getTag(I)Ljava/lang/Object;

    move-result-object v2

    .line 814
    invoke-virtual {p0}, Landroid/view/Window;->getNavigationBarColor()I

    move-result v3

    .line 815
    instance-of v4, v2, [I

    const/4 v5, 0x1

    const/4 v6, 0x0

    if-eqz v4, :cond_1

    .line 816
    move-object v4, v2

    check-cast v4, [I

    .line 817
    aget v7, v4, v5

    if-ne v3, v7, :cond_1

    aget v4, v4, v6

    goto :goto_0

    .line 819
    :cond_1
    move v4, v3

    :goto_0
    if-nez p1, :cond_4

    .line 820
    if-eq v4, v3, :cond_2

    invoke-virtual {p0, v4}, Landroid/view/Window;->setNavigationBarColor(I)V

    .line 821
    :cond_2
    if-eqz v2, :cond_3

    const/4 p0, 0x0

    invoke-virtual {v0, v1, p0}, Landroid/view/View;->setTag(ILjava/lang/Object;)V

    .line 822
    :cond_3
    return-void

    .line 825
    :cond_4
    ushr-int/lit8 p1, v4, 0x18

    const/16 v2, 0xff

    if-eq p1, v2, :cond_5

    return-void

    .line 826
    :cond_5
    invoke-virtual {v0}, Landroid/view/View;->getSystemUiVisibility()I

    move-result p1

    and-int/lit8 p1, p1, 0x10

    if-eqz p1, :cond_6

    move p1, v5

    goto :goto_1

    :cond_6
    move p1, v6

    .line 827
    :goto_1
    sget v2, Landroid/os/Build$VERSION;->SDK_INT:I
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_3
    .catch Ljava/lang/LinkageError; {:try_start_0 .. :try_end_0} :catch_2

    const/16 v7, 0x1e

    if-lt v2, v7, :cond_8

    .line 829
    :try_start_1
    const-class v2, Landroid/view/Window;

    const-string v7, "getInsetsController"

    new-array v8, v6, [Ljava/lang/Class;

    invoke-virtual {v2, v7, v8}, Ljava/lang/Class;->getMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;

    move-result-object v2

    new-array v7, v6, [Ljava/lang/Object;

    invoke-virtual {v2, p0, v7}, Ljava/lang/reflect/Method;->invoke(Ljava/lang/Object;[Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v2

    .line 830
    if-eqz v2, :cond_8

    .line 831
    const-string v7, "android.view.WindowInsetsController"

    invoke-static {v7}, Ljava/lang/Class;->forName(Ljava/lang/String;)Ljava/lang/Class;

    move-result-object v7

    .line 832
    const-string v8, "getSystemBarsAppearance"

    new-array v9, v6, [Ljava/lang/Class;

    invoke-virtual {v7, v8, v9}, Ljava/lang/Class;->getMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;

    move-result-object v7

    new-array v8, v6, [Ljava/lang/Object;

    invoke-virtual {v7, v2, v8}, Ljava/lang/reflect/Method;->invoke(Ljava/lang/Object;[Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v2

    check-cast v2, Ljava/lang/Integer;

    invoke-virtual {v2}, Ljava/lang/Integer;->intValue()I

    move-result p1
    :try_end_1
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_1
    .catch Ljava/lang/LinkageError; {:try_start_1 .. :try_end_1} :catch_0
    .catch Ljava/lang/RuntimeException; {:try_start_1 .. :try_end_1} :catch_3

    and-int/lit8 p1, p1, 0x10

    if-nez p1, :cond_7

    move v5, v6

    .line 834
    :cond_7
    move p1, v5

    goto :goto_2

    :catch_0
    move-exception v2

    goto :goto_2

    :catch_1
    move-exception v2

    .line 836
    :cond_8
    :goto_2
    const/high16 v2, -0x1000000

    or-int/2addr p2, v2

    .line 837
    if-nez p1, :cond_9

    const/4 v2, -0x1

    .line 838
    :cond_9
    :try_start_2
    invoke-static {v2, p2, p2}, Le/e/a/UiDialogs;->choiceReadable(III)Z

    move-result p1

    if-nez p1, :cond_a

    .line 839
    const/16 p1, 0xd6

    invoke-static {v4, p2, p1}, Le/e/a/UiDialogs;->choiceMix(III)I

    move-result p2

    .line 840
    invoke-static {v2, p2, p2}, Le/e/a/UiDialogs;->choiceReadable(III)Z

    move-result p1

    if-nez p1, :cond_a

    return-void

    .line 842
    :cond_a
    if-ne p2, v3, :cond_b

    return-void

    .line 843
    :cond_b
    invoke-virtual {p0, p2}, Landroid/view/Window;->setNavigationBarColor(I)V

    .line 844
    invoke-virtual {p0}, Landroid/view/Window;->getNavigationBarColor()I

    move-result p0

    if-ne p0, p2, :cond_c

    filled-new-array {v4, p2}, [I

    move-result-object p0

    invoke-virtual {v0, v1, p0}, Landroid/view/View;->setTag(ILjava/lang/Object;)V
    :try_end_2
    .catch Ljava/lang/RuntimeException; {:try_start_2 .. :try_end_2} :catch_3
    .catch Ljava/lang/LinkageError; {:try_start_2 .. :try_end_2} :catch_2

    goto :goto_3

    .line 845
    :catch_2
    move-exception p0

    goto :goto_3

    :catch_3
    move-exception p0

    :goto_3
    nop

    .line 846
    :cond_c
    return-void
.end method

.method public static glassOverflow24(Landroid/app/Activity;I)V
    .registers 5

    .line 523
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    const/16 v1, 0x1d

    if-lt v0, v1, :cond_1

    const/16 v0, 0x8

    if-eq p1, v0, :cond_0

    const/16 v0, 0x6c

    if-ne p1, v0, :cond_1

    .line 524
    :cond_0
    invoke-static {p0}, Le/e/a/UiDialogs;->glassHome24(Landroid/content/Context;)Z

    move-result p1

    if-eqz p1, :cond_1

    invoke-static {p0}, Le/e/a/UiDialogs;->glassEnabled17(Landroid/content/Context;)Z

    move-result p1

    if-eqz p1, :cond_1

    .line 525
    invoke-virtual {p0}, Landroid/app/Activity;->getWindow()Landroid/view/Window;

    move-result-object p1

    invoke-virtual {p1}, Landroid/view/Window;->getDecorView()Landroid/view/View;

    move-result-object p1

    .line 526
    new-instance v0, Le/e/a/UiDialogs$0;

    invoke-direct {v0, p0}, Le/e/a/UiDialogs$0;-><init>(Landroid/app/Activity;)V

    const-wide/16 v1, 0x28

    invoke-virtual {p1, v0, v1, v2}, Landroid/view/View;->postDelayed(Ljava/lang/Runnable;J)Z

    .line 527
    new-instance v0, Le/e/a/UiDialogs$0;

    invoke-direct {v0, p0}, Le/e/a/UiDialogs$0;-><init>(Landroid/app/Activity;)V

    const-wide/16 v1, 0x7d

    invoke-virtual {p1, v0, v1, v2}, Landroid/view/View;->postDelayed(Ljava/lang/Runnable;J)Z

    .line 528
    return-void

    .line 524
    :cond_1
    return-void
.end method

.method private static glassOverlap258(Landroid/view/View;IIII)Z
    .registers 10

    if-lez p3, :cond_0

    if-lez p4, :cond_0

    invoke-virtual {p0}, Landroid/view/View;->getPaddingLeft()I

    move-result v0

    invoke-virtual {p0}, Landroid/view/View;->getPaddingTop()I

    move-result v1

    invoke-virtual {p0}, Landroid/view/View;->getWidth()I

    move-result v2

    invoke-virtual {p0}, Landroid/view/View;->getPaddingRight()I

    move-result v4

    sub-int/2addr v2, v4

    invoke-virtual {p0}, Landroid/view/View;->getHeight()I

    move-result v3

    invoke-virtual {p0}, Landroid/view/View;->getPaddingBottom()I

    move-result v4

    sub-int/2addr v3, v4

    if-ge v0, v2, :cond_0

    if-ge v1, v3, :cond_0

    if-ge p1, v2, :cond_0

    if-ge p2, v3, :cond_0

    sub-int/2addr v0, p3

    sub-int/2addr v1, p4

    if-le p1, v0, :cond_0

    if-le p2, v1, :cond_0

    const/4 v0, 0x1

    return v0

    :cond_0
    const/4 v0, 0x0

    return v0
.end method

.method private static glassPane24(Landroid/view/View;Landroid/app/Activity;)V
    .registers 18

    .line 475
    move-object/from16 v1, p0

    move-object/from16 v2, p1

    invoke-virtual {v1}, Landroid/view/View;->isAttachedToWindow()Z

    move-result v0

    if-eqz v0, :cond_9

    invoke-virtual {v1}, Landroid/view/View;->getWidth()I

    move-result v0

    const/16 v3, 0x18

    if-lt v0, v3, :cond_9

    invoke-virtual {v1}, Landroid/view/View;->getHeight()I

    move-result v0

    if-lt v0, v3, :cond_9

    .line 476
    const v11, 0x7e024848

    invoke-virtual {v1, v11}, Landroid/view/View;->getTag(I)Ljava/lang/Object;

    move-result-object v0

    if-nez v0, :cond_9

    invoke-static {v2}, Le/e/a/UiDialogs;->glassEnabled17(Landroid/content/Context;)Z

    move-result v0

    if-eqz v0, :cond_9

    .line 477
    invoke-virtual {v1}, Landroid/view/View;->getRootView()Landroid/view/View;

    move-result-object v12

    .line 478
    invoke-virtual {v2}, Landroid/app/Activity;->getWindow()Landroid/view/Window;

    move-result-object v0

    invoke-virtual {v0}, Landroid/view/Window;->getDecorView()Landroid/view/View;

    move-result-object v0

    if-ne v12, v0, :cond_0

    return-void

    .line 480
    :cond_0
    :try_start_0
    invoke-static {v2}, Le/e/a/ThemeChoice;->isNight(Landroid/content/Context;)Z

    move-result v13

    .line 481
    invoke-static {v2}, Le/e/a/UiDialogs;->surface(Landroid/content/Context;)I

    move-result v14

    invoke-static {v13}, Le/e/a/DialogColors;->ink(Z)I

    move-result v0

    .line 482
    invoke-static {v2, v12}, Le/e/a/UiDialogs;->glassSettingList21(Landroid/content/Context;Landroid/view/View;)Landroid/view/View;

    move-result-object v3

    .line 483
    const/4 v15, 0x0

    if-nez v3, :cond_1

    move v4, v15

    goto :goto_0

    :cond_1
    invoke-static {v2}, Le/e/a/UiDialogs;->glassStrength22(Landroid/content/Context;)I

    move-result v4

    .line 484
    :goto_0
    invoke-static {v13, v4}, Le/e/a/UiDialogs;->glassTint23(ZI)I

    move-result v5

    .line 485
    const/high16 v6, -0x1000000

    invoke-static {v14, v6, v5}, Le/e/a/UiDialogs;->choiceMix(III)I

    move-result v7

    const/4 v8, -0x1

    invoke-static {v14, v8, v5}, Le/e/a/UiDialogs;->choiceMix(III)I

    move-result v9

    invoke-static {v0, v7, v9}, Le/e/a/UiDialogs;->choiceReadable(III)Z

    move-result v7

    if-nez v7, :cond_2

    .line 486
    nop

    .line 487
    const/16 v5, 0xf9

    invoke-static {v14, v6, v5}, Le/e/a/UiDialogs;->choiceMix(III)I

    move-result v6

    invoke-static {v14, v8, v5}, Le/e/a/UiDialogs;->choiceMix(III)I

    move-result v7

    invoke-static {v0, v6, v7}, Le/e/a/UiDialogs;->choiceReadable(III)Z

    move-result v0

    if-nez v0, :cond_2

    return-void

    .line 489
    :cond_2
    invoke-static {v2}, Le/e/a/UiDialogs;->glassEdgeEnabled22(Landroid/content/Context;)Z

    move-result v0

    if-eqz v0, :cond_3

    invoke-static {v13}, Le/e/a/UiDialogs;->glassEdge20(Z)I

    move-result v0

    move v6, v0

    goto :goto_1

    :cond_3
    move v6, v15

    .line 490
    :goto_1
    new-instance v10, Landroid/graphics/Rect;

    invoke-direct {v10}, Landroid/graphics/Rect;-><init>()V
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_5
    .catch Ljava/lang/LinkageError; {:try_start_0 .. :try_end_0} :catch_4

    .line 493
    if-eqz v3, :cond_4

    if-lez v4, :cond_4

    .line 494
    const/4 v0, 0x2

    :try_start_1
    new-array v7, v0, [I

    new-array v0, v0, [I

    .line 495
    invoke-virtual {v1, v7}, Landroid/view/View;->getLocationOnScreen([I)V

    invoke-virtual {v3, v0}, Landroid/view/View;->getLocationOnScreen([I)V

    .line 496
    aget v8, v7, v15

    aget v9, v0, v15

    sub-int/2addr v8, v9

    const/4 v9, 0x1

    aget v7, v7, v9

    aget v0, v0, v9

    sub-int/2addr v7, v0

    .line 497
    invoke-virtual {v1}, Landroid/view/View;->getWidth()I

    move-result v0

    move v9, v7

    invoke-virtual {v1}, Landroid/view/View;->getHeight()I

    move-result v7

    const/4 v11, 0x0

    invoke-static {v2, v11}, Le/e/a/UiDialogs;->glassSampleDim26(Landroid/content/Context;Landroid/view/Window;)I

    move-result v11

    filled-new-array {v14, v5, v6, v4}, [I

    move-result-object v4
    :try_end_1
    .catch Ljava/lang/RuntimeException; {:try_start_1 .. :try_end_1} :catch_1
    .catch Ljava/lang/LinkageError; {:try_start_1 .. :try_end_1} :catch_0

    .line 496
    move v5, v9

    move-object v9, v4

    move v4, v8

    move v8, v11

    move v11, v6

    move v6, v0

    :try_start_2
    invoke-static/range {v2 .. v10}, Le/e/a/UiDialogs;->glassBackdrop24(Landroid/content/Context;Landroid/view/View;IIIII[ILandroid/graphics/Rect;)Landroid/graphics/drawable/Drawable;

    move-result-object v0

    .line 498
    goto :goto_4

    .line 499
    :catch_0
    move-exception v0

    goto :goto_2

    :catch_1
    move-exception v0

    :goto_2
    move v11, v6

    goto :goto_3

    .line 493
    :cond_4
    move v11, v6

    .line 498
    invoke-static {v2, v14, v5, v11, v10}, Le/e/a/UiDialogs;->glassFace17(Landroid/content/Context;IIILandroid/graphics/Rect;)Landroid/graphics/drawable/Drawable;

    move-result-object v0
    :try_end_2
    .catch Ljava/lang/RuntimeException; {:try_start_2 .. :try_end_2} :catch_3
    .catch Ljava/lang/LinkageError; {:try_start_2 .. :try_end_2} :catch_2

    .line 499
    goto :goto_4

    :catch_2
    move-exception v0

    goto :goto_3

    :catch_3
    move-exception v0

    .line 500
    :goto_3
    :try_start_3
    invoke-static {v13, v15}, Le/e/a/UiDialogs;->glassTint20(ZZ)I

    move-result v0

    invoke-static {v2, v14, v0, v11, v10}, Le/e/a/UiDialogs;->glassFace17(Landroid/content/Context;IIILandroid/graphics/Rect;)Landroid/graphics/drawable/Drawable;

    move-result-object v0

    .line 502
    :goto_4
    invoke-virtual {v1}, Landroid/view/View;->getParent()Landroid/view/ViewParent;

    move-result-object v2

    .line 504
    move v3, v15

    :goto_5
    const/4 v4, 0x5

    if-ge v3, v4, :cond_7

    instance-of v4, v2, Landroid/view/View;

    if-eqz v4, :cond_7

    .line 505
    check-cast v2, Landroid/view/View;

    .line 506
    invoke-virtual {v2}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    move-result-object v4

    invoke-virtual {v4}, Ljava/lang/Class;->getName()Ljava/lang/String;

    move-result-object v4

    const-string v5, "android.widget.PopupWindow$"

    invoke-virtual {v4, v5}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    move-result v4

    if-eqz v4, :cond_5

    .line 507
    new-instance v4, Landroid/graphics/drawable/ColorDrawable;

    invoke-direct {v4, v15}, Landroid/graphics/drawable/ColorDrawable;-><init>(I)V

    invoke-static {v2, v4}, Le/e/a/UiDialogs;->glassSetView24(Landroid/view/View;Landroid/graphics/drawable/Drawable;)V

    .line 508
    :cond_5
    if-ne v2, v12, :cond_6

    goto :goto_6

    .line 509
    :cond_6
    invoke-virtual {v2}, Landroid/view/View;->getParent()Landroid/view/ViewParent;

    move-result-object v2

    .line 504
    add-int/lit8 v3, v3, 0x1

    goto :goto_5

    .line 511
    :cond_7
    :goto_6
    instance-of v2, v1, Landroid/widget/ListView;

    if-eqz v2, :cond_8

    move-object v2, v1

    check-cast v2, Landroid/widget/ListView;

    invoke-virtual {v2, v15}, Landroid/widget/ListView;->setCacheColorHint(I)V

    .line 512
    :cond_8
    invoke-static {v1, v0}, Le/e/a/UiDialogs;->glassSetView24(Landroid/view/View;Landroid/graphics/drawable/Drawable;)V

    .line 513
    sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    const v2, 0x7e024848

    invoke-virtual {v1, v2, v0}, Landroid/view/View;->setTag(ILjava/lang/Object;)V
    :try_end_3
    .catch Ljava/lang/RuntimeException; {:try_start_3 .. :try_end_3} :catch_5
    .catch Ljava/lang/LinkageError; {:try_start_3 .. :try_end_3} :catch_4

    goto :goto_7

    .line 514
    :catch_4
    move-exception v0

    goto :goto_7

    :catch_5
    move-exception v0

    :goto_7
    nop

    .line 515
    return-void

    .line 476
    :cond_9
    return-void
.end method

.method private static glassParent257(Landroid/app/Dialog;)Landroid/view/View;
    .registers 9

    sget-object v0, Le/e/a/UiDialogs;->glassStack257:Ljava/util/ArrayList;

    if-eqz v0, :cond_2

    invoke-virtual {p0}, Landroid/app/Dialog;->getContext()Landroid/content/Context;

    move-result-object v1

    invoke-static {v1}, Le/e/a/UiDialogs;->owner(Landroid/content/Context;)Landroid/content/Context;

    move-result-object v1

    const/4 v2, 0x0

    invoke-virtual {v0}, Ljava/util/ArrayList;->size()I

    move-result v3

    add-int/lit8 v3, v3, -0x1

    :goto_0
    if-ltz v3, :cond_2

    invoke-virtual {v0, v3}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    move-result-object v4

    check-cast v4, Ljava/lang/ref/WeakReference;

    invoke-virtual {v4}, Ljava/lang/ref/WeakReference;->get()Ljava/lang/Object;

    move-result-object v4

    check-cast v4, Landroid/app/Dialog;

    if-eqz v4, :cond_1

    if-ne v4, p0, :cond_0

    const/4 v2, 0x1

    goto :goto_1

    :cond_0
    if-eqz v2, :cond_1

    invoke-virtual {v4}, Landroid/app/Dialog;->isShowing()Z

    move-result v5

    if-eqz v5, :cond_1

    invoke-virtual {v4}, Landroid/app/Dialog;->getContext()Landroid/content/Context;

    move-result-object v5

    invoke-static {v5}, Le/e/a/UiDialogs;->owner(Landroid/content/Context;)Landroid/content/Context;

    move-result-object v5

    if-ne v1, v5, :cond_1

    invoke-virtual {v4}, Landroid/app/Dialog;->getWindow()Landroid/view/Window;

    move-result-object v5

    if-eqz v5, :cond_1

    invoke-virtual {v5}, Landroid/view/Window;->getDecorView()Landroid/view/View;

    move-result-object v5

    invoke-virtual {v5}, Landroid/view/View;->getVisibility()I

    move-result v6

    if-nez v6, :cond_1

    return-object v5

    :cond_1
    :goto_1
    add-int/lit8 v3, v3, -0x1

    goto :goto_0

    :cond_2
    const/4 v0, 0x0

    return-object v0
.end method

.method private static glassPlain36(Landroid/view/View;)V
    .registers 7

    .line 1046
    if-nez p0, :cond_0

    return-void

    .line 1047
    :cond_0
    invoke-virtual {p0}, Landroid/view/View;->getBackground()Landroid/graphics/drawable/Drawable;

    move-result-object v0

    .line 1048
    instance-of v1, v0, Landroid/graphics/drawable/ColorDrawable;

    if-nez v1, :cond_1

    instance-of v1, v0, Landroid/graphics/drawable/GradientDrawable;

    if-nez v1, :cond_1

    goto :goto_0

    .line 1049
    :cond_1
    invoke-virtual {p0}, Landroid/view/View;->getPaddingLeft()I

    move-result v1

    invoke-virtual {p0}, Landroid/view/View;->getPaddingTop()I

    move-result v2

    invoke-virtual {p0}, Landroid/view/View;->getPaddingRight()I

    move-result v3

    invoke-virtual {p0}, Landroid/view/View;->getPaddingBottom()I

    move-result v4

    .line 1050
    instance-of v5, v0, Landroid/graphics/drawable/GradientDrawable;

    if-nez v5, :cond_2

    check-cast v0, Landroid/graphics/drawable/ColorDrawable;

    invoke-virtual {v0}, Landroid/graphics/drawable/ColorDrawable;->getColor()I

    move-result v0

    if-nez v0, :cond_2

    goto :goto_0

    .line 1051
    :cond_2
    const/4 v0, 0x0

    invoke-virtual {p0, v0}, Landroid/view/View;->setBackgroundColor(I)V

    .line 1052
    invoke-virtual {p0, v1, v2, v3, v4}, Landroid/view/View;->setPadding(IIII)V

    .line 1055
    :goto_0
    return-void
.end method

.method private static glassPlate27(IIILandroid/content/Context;)Landroid/graphics/drawable/Drawable;
    .registers 6

    .line 703
    new-instance v0, Landroid/graphics/drawable/GradientDrawable;

    invoke-direct {v0}, Landroid/graphics/drawable/GradientDrawable;-><init>()V

    .line 704
    shl-int/lit8 p1, p1, 0x18

    const v1, 0xffffff

    and-int/2addr p0, v1

    or-int/2addr p1, p0

    invoke-virtual {v0, p1}, Landroid/graphics/drawable/GradientDrawable;->setColor(I)V

    .line 705
    if-eqz p2, :cond_0

    const/4 p0, 0x1

    invoke-static {p3, p0}, Le/e/a/PanelUi;->dp(Landroid/content/Context;I)I

    move-result p1

    invoke-static {p0, p1}, Ljava/lang/Math;->max(II)I

    move-result p0

    invoke-virtual {v0, p0, p2}, Landroid/graphics/drawable/GradientDrawable;->setStroke(II)V

    .line 706
    :cond_0
    return-object v0
.end method

.method public static glassPopup24(Landroid/widget/PopupWindow;Landroid/view/View;)V
    .registers 4

    .line 506
    if-eqz p0, :cond_3

    if-eqz p1, :cond_3

    invoke-virtual {p0}, Landroid/widget/PopupWindow;->isShowing()Z

    move-result v0

    if-eqz v0, :cond_3

    .line 507
    invoke-virtual {p1}, Landroid/view/View;->getContext()Landroid/content/Context;

    move-result-object p1

    invoke-static {p1}, Le/e/a/UiDialogs;->owner(Landroid/content/Context;)Landroid/content/Context;

    move-result-object p1

    .line 508
    invoke-virtual {p0}, Landroid/widget/PopupWindow;->getContentView()Landroid/view/View;

    move-result-object p0

    .line 509
    if-nez p0, :cond_0

    return-void

    .line 510
    :cond_0
    invoke-static {p1}, Le/e/a/UiDialogs;->glassHome24(Landroid/content/Context;)Z

    move-result v0

    if-nez v0, :cond_1

    invoke-virtual {p0}, Landroid/view/View;->getContext()Landroid/content/Context;

    move-result-object p1

    invoke-static {p1}, Le/e/a/UiDialogs;->owner(Landroid/content/Context;)Landroid/content/Context;

    move-result-object p1

    .line 511
    :cond_1
    invoke-static {p1}, Le/e/a/UiDialogs;->glassHome24(Landroid/content/Context;)Z

    move-result v0

    if-eqz v0, :cond_2

    invoke-static {p1}, Le/e/a/UiDialogs;->glassEnabled17(Landroid/content/Context;)Z

    move-result v0

    if-eqz v0, :cond_2

    .line 512
    const v0, 0x7e024849

    invoke-virtual {p0, v0}, Landroid/view/View;->getTag(I)Ljava/lang/Object;

    move-result-object v1

    if-nez v1, :cond_2

    const v1, 0x7e024848

    invoke-virtual {p0, v1}, Landroid/view/View;->getTag(I)Ljava/lang/Object;

    move-result-object v1

    if-nez v1, :cond_2

    .line 513
    new-instance v1, Ljava/lang/ref/WeakReference;

    check-cast p1, Landroid/app/Activity;

    invoke-direct {v1, p1}, Ljava/lang/ref/WeakReference;-><init>(Ljava/lang/Object;)V

    invoke-virtual {p0, v0, v1}, Landroid/view/View;->setTag(ILjava/lang/Object;)V

    .line 514
    new-instance p1, Le/e/a/UiDialogs$0;

    invoke-direct {p1}, Le/e/a/UiDialogs$0;-><init>()V

    .line 515
    invoke-virtual {p0, p1}, Landroid/view/View;->addOnLayoutChangeListener(Landroid/view/View$OnLayoutChangeListener;)V

    .line 516
    const v0, 0x7e02484a

    invoke-virtual {p0, v0, p1}, Landroid/view/View;->setTag(ILjava/lang/Object;)V

    .line 517
    invoke-static {p0}, Le/e/a/UiDialogs;->glassPopupLayout24(Landroid/view/View;)V

    .line 518
    return-void

    .line 512
    :cond_2
    return-void

    .line 506
    :cond_3
    return-void
.end method

.method public static glassPopupLayout24(Landroid/view/View;)V
    .registers 5

    .line 499
    const v0, 0x7e024849

    invoke-virtual {p0, v0}, Landroid/view/View;->getTag(I)Ljava/lang/Object;

    move-result-object v1

    .line 500
    instance-of v2, v1, Ljava/lang/ref/WeakReference;

    if-eqz v2, :cond_2

    invoke-virtual {p0}, Landroid/view/View;->getWidth()I

    move-result v2

    const/16 v3, 0x18

    if-lt v2, v3, :cond_2

    invoke-virtual {p0}, Landroid/view/View;->getHeight()I

    move-result v2

    if-lt v2, v3, :cond_2

    invoke-virtual {p0}, Landroid/view/View;->isAttachedToWindow()Z

    move-result v2

    if-eqz v2, :cond_2

    .line 501
    const/4 v2, 0x0

    invoke-virtual {p0, v0, v2}, Landroid/view/View;->setTag(ILjava/lang/Object;)V

    .line 502
    const v0, 0x7e02484a

    invoke-virtual {p0, v0}, Landroid/view/View;->getTag(I)Ljava/lang/Object;

    move-result-object v3

    .line 503
    invoke-virtual {p0, v0, v2}, Landroid/view/View;->setTag(ILjava/lang/Object;)V

    .line 504
    instance-of v0, v3, Landroid/view/View$OnLayoutChangeListener;

    if-eqz v0, :cond_0

    check-cast v3, Landroid/view/View$OnLayoutChangeListener;

    invoke-virtual {p0, v3}, Landroid/view/View;->removeOnLayoutChangeListener(Landroid/view/View$OnLayoutChangeListener;)V

    .line 505
    :cond_0
    check-cast v1, Ljava/lang/ref/WeakReference;

    invoke-virtual {v1}, Ljava/lang/ref/WeakReference;->get()Ljava/lang/Object;

    move-result-object v0

    .line 506
    instance-of v1, v0, Landroid/app/Activity;

    if-eqz v1, :cond_1

    check-cast v0, Landroid/app/Activity;

    invoke-static {p0, v0}, Le/e/a/UiDialogs;->glassPane24(Landroid/view/View;Landroid/app/Activity;)V

    .line 507
    :cond_1
    return-void

    .line 500
    :cond_2
    return-void
.end method

.method static glassPref27(Landroid/content/Context;Ljava/lang/String;)Z
    .registers 3

    .line 699
    const/4 v0, 0x0

    if-eqz p0, :cond_0

    :try_start_0
    invoke-static {p0}, Landroid/preference/PreferenceManager;->getDefaultSharedPreferences(Landroid/content/Context;)Landroid/content/SharedPreferences;

    move-result-object p0

    invoke-interface {p0, p1, v0}, Landroid/content/SharedPreferences;->getBoolean(Ljava/lang/String;Z)Z

    move-result p0
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_0

    if-eqz p0, :cond_0

    const/4 p0, 0x1

    return p0

    .line 700
    :catch_0
    move-exception p0

    return v0

    .line 699
    :cond_0
    return v0
.end method

.method public static glassPreview17(Landroid/content/Context;)V
    .registers 5

    .line 191
    if-nez p0, :cond_0

    return-void

    .line 192
    :cond_0
    invoke-static {p0}, Le/e/a/UiDialogs;->builder(Landroid/content/Context;)Landroid/app/AlertDialog$Builder;

    move-result-object v0

    .line 193
    const-string v1, "Glass appearance preview"

    const-string/jumbo v2, "\u73bb\u7483\u98a8\u683c\u9810\u89bd"

    const-string/jumbo v3, "\u30ac\u30e9\u30b9\u98a8\u8868\u793a\u306e\u30d7\u30ec\u30d3\u30e5\u30fc"

    invoke-static {p0, v3, v1, v2}, Le/e/a/PanelUi;->tr(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    move-result-object v1

    invoke-virtual {v0, v1}, Landroid/app/AlertDialog$Builder;->setTitle(Ljava/lang/CharSequence;)Landroid/app/AlertDialog$Builder;

    move-result-object v0

    .line 194
    const-string v1, "Compare the background blur and the edge."

    const-string/jumbo v2, "\u78ba\u8a8d\u80cc\u666f\u6a21\u7cca\u548c\u908a\u7de3\u6548\u679c\u3002"

    const-string/jumbo v3, "\u80cc\u666f\u306e\u307c\u304b\u3057\u3068\u3001\u7e01\u306e\u898b\u3048\u65b9\u3092\u78ba\u8a8d\u3067\u304d\u307e\u3059\u3002"

    invoke-static {p0, v3, v1, v2}, Le/e/a/PanelUi;->tr(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    move-result-object v1

    invoke-virtual {v0, v1}, Landroid/app/AlertDialog$Builder;->setMessage(Ljava/lang/CharSequence;)Landroid/app/AlertDialog$Builder;

    move-result-object v0

    .line 195
    const-string v1, "Close"

    const-string/jumbo v2, "\u95dc\u9589"

    const-string/jumbo v3, "\u9589\u3058\u308b"

    invoke-static {p0, v3, v1, v2}, Le/e/a/PanelUi;->tr(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    move-result-object v1

    const/4 v2, 0x0

    invoke-virtual {v0, v1, v2}, Landroid/app/AlertDialog$Builder;->setNegativeButton(Ljava/lang/CharSequence;Landroid/content/DialogInterface$OnClickListener;)Landroid/app/AlertDialog$Builder;

    move-result-object v0

    .line 196
    invoke-virtual {v0}, Landroid/app/AlertDialog$Builder;->create()Landroid/app/AlertDialog;

    move-result-object v0

    .line 192
    nop

    .line 197
    invoke-static {v0}, Le/e/a/UiDialogs;->show(Landroid/app/AlertDialog;)V

    .line 198
    invoke-static {p0}, Le/e/a/UiDialogs;->glassEnabled17(Landroid/content/Context;)Z

    move-result p0

    if-nez p0, :cond_1

    const/4 p0, 0x1

    invoke-static {v0, p0}, Le/e/a/UiDialogs;->glassApply17(Landroid/app/AlertDialog;Z)V

    .line 199
    :cond_1
    return-void
.end method

.method private static glassRadio20(Landroid/content/Context;Ljava/lang/String;I)Landroid/widget/RadioButton;
    .registers 4

    .line 241
    new-instance v0, Landroid/widget/RadioButton;

    invoke-direct {v0, p0}, Landroid/widget/RadioButton;-><init>(Landroid/content/Context;)V

    .line 242
    invoke-virtual {v0, p1}, Landroid/widget/RadioButton;->setText(Ljava/lang/CharSequence;)V

    .line 243
    invoke-virtual {v0, p2}, Landroid/widget/RadioButton;->setId(I)V

    .line 244
    const/16 p1, 0x30

    invoke-static {p0, p1}, Le/e/a/PanelUi;->dp(Landroid/content/Context;I)I

    move-result p0

    invoke-virtual {v0, p0}, Landroid/widget/RadioButton;->setMinHeight(I)V

    .line 245
    return-object v0
.end method

.method private static glassRadius17(Landroid/view/Window;Landroid/content/Context;)I
    .registers 7

    .line 80
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    const/16 v1, 0x1f

    const/4 v2, 0x0

    if-lt v0, v1, :cond_2

    invoke-static {p1}, Le/e/a/UiDialogs;->glassFrost17(Landroid/content/Context;)Z

    move-result v0

    if-eqz v0, :cond_2

    invoke-virtual {p0}, Landroid/view/Window;->isFloating()Z

    move-result v0

    if-eqz v0, :cond_2

    .line 82
    :try_start_0
    invoke-virtual {p0}, Landroid/view/Window;->getContext()Landroid/content/Context;

    move-result-object v0

    const v1, 0x1010058

    filled-new-array {v1}, [I

    move-result-object v1

    invoke-virtual {v0, v1}, Landroid/content/Context;->obtainStyledAttributes([I)Landroid/content/res/TypedArray;

    move-result-object v0
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_1
    .catch Ljava/lang/LinkageError; {:try_start_0 .. :try_end_0} :catch_0

    .line 84
    :try_start_1
    invoke-virtual {v0, v2, v2}, Landroid/content/res/TypedArray;->getBoolean(IZ)Z

    move-result v1
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    :try_start_2
    invoke-virtual {v0}, Landroid/content/res/TypedArray;->recycle()V

    .line 85
    if-nez v1, :cond_0

    return v2

    .line 86
    :cond_0
    sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    const-class v1, Landroid/view/WindowManager;

    const-string v3, "isCrossWindowBlurEnabled"

    new-array v4, v2, [Ljava/lang/Class;

    invoke-virtual {v1, v3, v4}, Ljava/lang/Class;->getMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;

    move-result-object v1

    .line 87
    invoke-virtual {p0}, Landroid/view/Window;->getWindowManager()Landroid/view/WindowManager;

    move-result-object p0

    new-array v3, v2, [Ljava/lang/Object;

    invoke-virtual {v1, p0, v3}, Ljava/lang/reflect/Method;->invoke(Ljava/lang/Object;[Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object p0

    .line 86
    invoke-virtual {v0, p0}, Ljava/lang/Boolean;->equals(Ljava/lang/Object;)Z

    move-result p0

    .line 87
    if-nez p0, :cond_1

    return v2

    .line 88
    :cond_1
    const/16 p0, 0x22

    invoke-static {p1, p0}, Le/e/a/PanelUi;->dp(Landroid/content/Context;I)I

    move-result p0

    const/16 v0, 0x50

    invoke-static {v0, p0}, Ljava/lang/Math;->min(II)I

    move-result p0

    int-to-float p0, p0

    invoke-static {p1}, Le/e/a/UiDialogs;->glassStrength22(Landroid/content/Context;)I

    move-result p1

    invoke-static {p0, p1}, Le/e/a/UiDialogs;->glassRadius23(FI)I

    move-result p0

    return p0

    .line 84
    :catchall_0
    move-exception p0

    invoke-virtual {v0}, Landroid/content/res/TypedArray;->recycle()V

    throw p0
    :try_end_2
    .catch Ljava/lang/Exception; {:try_start_2 .. :try_end_2} :catch_1
    .catch Ljava/lang/LinkageError; {:try_start_2 .. :try_end_2} :catch_0

    .line 89
    :catch_0
    move-exception p0

    goto :goto_0

    :catch_1
    move-exception p0

    .line 90
    :goto_0
    return v2

    .line 80
    :cond_2
    return v2
.end method

.method private static glassRadius23(FI)I
    .registers 3

    .line 279
    const/16 v0, 0x64

    invoke-static {v0, p1}, Ljava/lang/Math;->min(II)I

    move-result p1

    const/4 v0, 0x0

    invoke-static {v0, p1}, Ljava/lang/Math;->max(II)I

    move-result p1

    int-to-float p1, p1

    const v0, 0x3c23d70a    # 0.01f

    mul-float p1, p1, v0

    .line 280
    mul-float p0, p0, p1

    mul-float p0, p0, p1

    mul-float p0, p0, p1

    invoke-static {p0}, Ljava/lang/Math;->round(F)I

    move-result p0

    return p0
.end method

.method private static glassRepaint21(Landroid/view/View;)V
    .registers 4

    .line 314
    const v0, 0x7e024832

    invoke-virtual {p0, v0}, Landroid/view/View;->getTag(I)Ljava/lang/Object;

    move-result-object v0

    .line 315
    instance-of v1, v0, Ljava/lang/ref/WeakReference;

    if-nez v1, :cond_0

    return-void

    .line 316
    :cond_0
    check-cast v0, Ljava/lang/ref/WeakReference;

    invoke-virtual {v0}, Ljava/lang/ref/WeakReference;->get()Ljava/lang/Object;

    move-result-object v0

    .line 317
    instance-of v1, v0, Landroid/app/AlertDialog;

    if-nez v1, :cond_1

    return-void

    .line 318
    :cond_1
    check-cast v0, Landroid/app/AlertDialog;

    .line 319
    invoke-virtual {v0}, Landroid/app/AlertDialog;->getWindow()Landroid/view/Window;

    move-result-object v1

    .line 320
    if-eqz v1, :cond_2

    invoke-virtual {v0}, Landroid/app/AlertDialog;->isShowing()Z

    move-result v2

    if-eqz v2, :cond_2

    .line 321
    invoke-static {p0}, Le/e/a/UiDialogs;->glassDetach21(Landroid/view/View;)V

    .line 322
    const/4 v2, 0x0

    invoke-static {v1, v2}, Le/e/a/UiDialogs;->glassNative17(Landroid/view/Window;I)Z

    .line 323
    const v1, 0x7e024818

    const/4 v2, 0x0

    invoke-virtual {p0, v1, v2}, Landroid/view/View;->setTag(ILjava/lang/Object;)V

    .line 326
    invoke-static {v0}, Le/e/a/UiDialogs;->style(Landroid/app/AlertDialog;)V

    .line 327
    return-void

    .line 320
    :cond_2
    return-void
.end method

.method private static glassSafe17(Landroid/view/View;I[I)Z
    .registers 8

    .line 79
    invoke-virtual {p0}, Landroid/view/View;->getVisibility()I

    move-result v0

    const/4 v1, 0x1

    if-eqz v0, :cond_0

    return v1

    .line 80
    :cond_0
    const/16 v0, 0x18

    const/4 v2, 0x0

    if-gt p1, v0, :cond_4

    aget v0, p2, v2

    sub-int/2addr v0, v1

    aput v0, p2, v2

    if-ltz v0, :cond_4

    instance-of v0, p0, Landroid/webkit/WebView;

    if-nez v0, :cond_4

    .line 81
    instance-of v0, p0, Landroid/view/ViewGroup;

    if-eqz v0, :cond_3

    .line 82
    check-cast p0, Landroid/view/ViewGroup;

    .line 83
    const/4 v0, 0x0

    :goto_0
    invoke-virtual {p0}, Landroid/view/ViewGroup;->getChildCount()I

    move-result v3

    if-lt v0, v3, :cond_1

    goto :goto_1

    .line 84
    :cond_1
    invoke-virtual {p0, v0}, Landroid/view/ViewGroup;->getChildAt(I)Landroid/view/View;

    move-result-object v3

    add-int/lit8 v4, p1, 0x1

    invoke-static {v3, v4, p2}, Le/e/a/UiDialogs;->glassSafe17(Landroid/view/View;I[I)Z

    move-result v3

    if-nez v3, :cond_2

    return v2

    .line 83
    :cond_2
    add-int/lit8 v0, v0, 0x1

    goto :goto_0

    .line 86
    :cond_3
    :goto_1
    return v1

    .line 80
    :cond_4
    return v2
.end method

.method private static glassSampleDim26(Landroid/content/Context;Landroid/view/Window;)I
    .registers 2

    .line 415
    invoke-static {p0}, Le/e/a/UiDialogs;->owner(Landroid/content/Context;)Landroid/content/Context;

    move-result-object p0

    invoke-static {p0}, Le/e/a/UiDialogs;->glassHome24(Landroid/content/Context;)Z

    move-result p0

    if-eqz p0, :cond_0

    const/16 p0, 0x40

    return p0

    .line 416
    :cond_0
    if-nez p1, :cond_1

    const/4 p0, 0x0

    goto :goto_0

    :cond_1
    invoke-virtual {p1}, Landroid/view/Window;->getAttributes()Landroid/view/WindowManager$LayoutParams;

    move-result-object p0

    iget p0, p0, Landroid/view/WindowManager$LayoutParams;->dimAmount:F

    const/high16 p1, 0x3f400000    # 0.75f

    invoke-static {p1, p0}, Ljava/lang/Math;->min(FF)F

    move-result p0

    const/4 p1, 0x0

    invoke-static {p1, p0}, Ljava/lang/Math;->max(FF)F

    move-result p0

    const/high16 p1, 0x437f0000    # 255.0f

    mul-float/2addr p0, p1

    invoke-static {p0}, Ljava/lang/Math;->round(F)I

    move-result p0

    :goto_0
    return p0
.end method

.method public static glassScreenSort36(Landroid/app/Activity;Landroid/view/View;)V
    .registers 3

    .line 1100
    if-eqz p0, :cond_3

    if-eqz p1, :cond_3

    invoke-static {p0}, Le/e/a/UiDialogs;->glassEnabled17(Landroid/content/Context;)Z

    move-result p0

    if-eqz p0, :cond_3

    .line 1101
    const p0, 0x7f080183

    invoke-virtual {p1, p0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    move-result-object p0

    .line 1102
    instance-of v0, p0, Landroid/widget/Spinner;

    if-eqz v0, :cond_0

    check-cast p0, Landroid/widget/Spinner;

    invoke-static {p0}, Le/e/a/UiDialogs;->glassSortInstall33(Landroid/widget/Spinner;)V

    .line 1103
    :cond_0
    const p0, 0x7f080187

    invoke-virtual {p1, p0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    move-result-object p0

    .line 1104
    instance-of v0, p0, Landroid/widget/Spinner;

    if-eqz v0, :cond_1

    check-cast p0, Landroid/widget/Spinner;

    invoke-static {p0}, Le/e/a/UiDialogs;->glassSortInstall33(Landroid/widget/Spinner;)V

    .line 1105
    :cond_1
    const p0, 0x7f080188

    invoke-virtual {p1, p0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    move-result-object p0

    .line 1106
    instance-of p1, p0, Landroid/widget/Spinner;

    if-eqz p1, :cond_2

    check-cast p0, Landroid/widget/Spinner;

    invoke-static {p0}, Le/e/a/UiDialogs;->glassSortInstall33(Landroid/widget/Spinner;)V

    .line 1107
    :cond_2
    return-void

    .line 1100
    :cond_3
    return-void
.end method

.method public static glassSearchBind36(Landroid/content/Context;Landroid/view/View;)V
    .registers 6

    .line 1155
    if-nez p1, :cond_0

    return-void

    .line 1156
    :cond_0
    const v0, 0x7f080086

    invoke-virtual {p1, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    move-result-object v0

    .line 1157
    instance-of v1, v0, Landroid/widget/EditText;

    if-eqz v1, :cond_1

    const v1, 0x7e024863

    sget-object v2, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    invoke-virtual {v0, v1, v2}, Landroid/view/View;->setTag(ILjava/lang/Object;)V

    .line 1158
    :cond_1
    invoke-static {p0}, Le/e/a/UiDialogs;->owner(Landroid/content/Context;)Landroid/content/Context;

    move-result-object p0

    invoke-static {p0}, Le/e/a/UiDialogs;->glassEnabled17(Landroid/content/Context;)Z

    move-result p0

    if-nez p0, :cond_2

    return-void

    .line 1159
    :cond_2
    const p0, 0x7f080189

    const v0, 0x7f08018a

    const v1, 0x7f080187

    const v2, 0x7f080188

    filled-new-array {v1, v2, p0, v0}, [I

    move-result-object p0

    .line 1160
    const/4 v0, 0x0

    :goto_0
    const/4 v1, 0x4

    if-lt v0, v1, :cond_3

    .line 1171
    return-void

    .line 1160
    :cond_3
    aget v1, p0, v0

    .line 1161
    invoke-virtual {p1, v1}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    move-result-object v1

    .line 1162
    instance-of v2, v1, Landroid/widget/Spinner;

    if-eqz v2, :cond_4

    .line 1163
    check-cast v1, Landroid/widget/Spinner;

    .line 1166
    const v2, 0x7e02485b

    sget-object v3, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    invoke-virtual {v1, v2, v3}, Landroid/widget/Spinner;->setTag(ILjava/lang/Object;)V

    .line 1167
    invoke-static {v1}, Le/e/a/ThemeChoice;->spinner(Landroid/widget/Spinner;)V

    .line 1168
    invoke-static {v1}, Le/e/a/UiDialogs;->glassSortInstall33(Landroid/widget/Spinner;)V

    .line 1160
    :cond_4
    add-int/lit8 v0, v0, 0x1

    goto :goto_0
.end method

.method public static glassSearchFooter37(Landroid/app/AlertDialog;I)I
    .registers 3

    .line 1150
    const/4 v0, 0x0

    if-nez p0, :cond_0

    move-object p0, v0

    goto :goto_0

    :cond_0
    invoke-virtual {p0}, Landroid/app/AlertDialog;->getWindow()Landroid/view/Window;

    move-result-object p0

    .line 1151
    :goto_0
    if-eqz p0, :cond_1

    invoke-virtual {p0}, Landroid/view/Window;->getDecorView()Landroid/view/View;

    move-result-object p0

    const v0, 0x7f080086

    invoke-virtual {p0, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    move-result-object v0

    .line 1152
    :cond_1
    if-eqz v0, :cond_2

    const p0, 0x7e024863

    invoke-virtual {v0, p0}, Landroid/view/View;->getTag(I)Ljava/lang/Object;

    move-result-object p0

    if-eqz p0, :cond_2

    const/4 p1, 0x0

    :cond_2
    return p1
.end method

.method private static glassSearchRows36(Landroid/view/View;I[I)V
    .registers 6

    .line 1082
    const/16 v0, 0x14

    if-gt p1, v0, :cond_4

    const/4 v0, 0x0

    aget v1, p2, v0

    add-int/lit8 v1, v1, -0x1

    aput v1, p2, v0

    if-ltz v1, :cond_4

    .line 1083
    invoke-static {p0}, Le/e/a/UiDialogs;->glassId17(Landroid/view/View;)Ljava/lang/String;

    move-result-object v1

    .line 1084
    const-string v2, "buttonPanel"

    invoke-virtual {v2, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v2

    if-nez v2, :cond_0

    const-string v2, "buttonPanelContainer"

    invoke-virtual {v2, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v2

    if-nez v2, :cond_0

    .line 1085
    const-string v2, "buttonBarLayout"

    invoke-virtual {v2, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v2

    if-nez v2, :cond_0

    const-string v2, "buttonBar"

    invoke-virtual {v2, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v2

    if-nez v2, :cond_0

    .line 1086
    const-string v2, "buttonPanelLayout"

    invoke-virtual {v2, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v1

    if-eqz v1, :cond_1

    .line 1087
    :cond_0
    instance-of v1, p0, Landroid/view/ViewGroup;

    if-eqz v1, :cond_1

    invoke-virtual {p0}, Landroid/view/View;->getBackground()Landroid/graphics/drawable/Drawable;

    move-result-object v1

    if-eqz v1, :cond_1

    const/4 v1, 0x0

    invoke-static {p0, v1}, Le/e/a/UiDialogs;->glassSetView24(Landroid/view/View;Landroid/graphics/drawable/Drawable;)V

    .line 1089
    :cond_1
    instance-of v1, p0, Landroid/widget/Spinner;

    if-eqz v1, :cond_2

    invoke-static {p0}, Le/e/a/UiDialogs;->glassSearchSpinner36(Landroid/view/View;)Z

    move-result v1

    if-eqz v1, :cond_2

    .line 1090
    move-object p1, p0

    check-cast p1, Landroid/widget/Spinner;

    invoke-static {p1}, Le/e/a/UiDialogs;->glassSortInstall33(Landroid/widget/Spinner;)V

    .line 1091
    invoke-static {p0, v0}, Le/e/a/UiDialogs;->glassSort33(Landroid/view/View;Z)V

    .line 1092
    return-void

    .line 1094
    :cond_2
    instance-of v1, p0, Landroid/view/ViewGroup;

    if-eqz v1, :cond_3

    instance-of v1, p0, Landroid/widget/ListView;

    if-nez v1, :cond_3

    .line 1095
    check-cast p0, Landroid/view/ViewGroup;

    .line 1096
    nop

    :goto_0
    invoke-virtual {p0}, Landroid/view/ViewGroup;->getChildCount()I

    move-result v1

    if-ge v0, v1, :cond_3

    invoke-virtual {p0, v0}, Landroid/view/ViewGroup;->getChildAt(I)Landroid/view/View;

    move-result-object v1

    add-int/lit8 v2, p1, 0x1

    invoke-static {v1, v2, p2}, Le/e/a/UiDialogs;->glassSearchRows36(Landroid/view/View;I[I)V

    add-int/lit8 v0, v0, 0x1

    goto :goto_0

    .line 1098
    :cond_3
    return-void

    .line 1082
    :cond_4
    return-void
.end method

.method private static glassSearchSpinner36(Landroid/view/View;)Z
    .registers 2

    .line 1057
    invoke-virtual {p0}, Landroid/view/View;->getId()I

    move-result p0

    .line 1058
    const v0, 0x7f080187

    if-eq p0, v0, :cond_0

    const v0, 0x7f080188

    if-eq p0, v0, :cond_0

    const v0, 0x7f080189

    if-eq p0, v0, :cond_0

    const v0, 0x7f08018a

    if-eq p0, v0, :cond_0

    const/4 p0, 0x0

    return p0

    :cond_0
    const/4 p0, 0x1

    return p0
.end method

.method public static glassSeek22(Landroid/widget/SeekBar;IZI)V
    .registers 8

    .line 386
    invoke-virtual {p0}, Landroid/widget/SeekBar;->getRootView()Landroid/view/View;

    move-result-object v0

    .line 387
    const/4 v1, 0x1

    const v2, 0x7e024835

    if-ne p3, v1, :cond_0

    .line 388
    sget-object p1, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    invoke-virtual {p0, v2, p1}, Landroid/widget/SeekBar;->setTag(ILjava/lang/Object;)V

    .line 389
    return-void

    .line 391
    :cond_0
    const/4 v1, 0x2

    if-ne p3, v1, :cond_1

    const/4 v3, 0x0

    invoke-virtual {p0, v2, v3}, Landroid/widget/SeekBar;->setTag(ILjava/lang/Object;)V

    .line 392
    :cond_1
    if-eq p3, v1, :cond_3

    if-eqz p2, :cond_2

    invoke-virtual {p0, v2}, Landroid/widget/SeekBar;->getTag(I)Ljava/lang/Object;

    move-result-object p2

    if-eqz p2, :cond_3

    :cond_2
    goto :goto_0

    .line 393
    :cond_3
    invoke-virtual {p0}, Landroid/widget/SeekBar;->getContext()Landroid/content/Context;

    move-result-object p2

    invoke-static {p2}, Landroid/preference/PreferenceManager;->getDefaultSharedPreferences(Landroid/content/Context;)Landroid/content/SharedPreferences;

    move-result-object p2

    invoke-interface {p2}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences$Editor;

    move-result-object p2

    .line 394
    const/16 p3, 0x64

    invoke-static {p3, p1}, Ljava/lang/Math;->min(II)I

    move-result p3

    const/4 v1, 0x0

    invoke-static {v1, p3}, Ljava/lang/Math;->max(II)I

    move-result p3

    const-string v1, "nicoid_glass_blur_strength"

    invoke-interface {p2, v1, p3}, Landroid/content/SharedPreferences$Editor;->putInt(Ljava/lang/String;I)Landroid/content/SharedPreferences$Editor;

    move-result-object p2

    invoke-interface {p2}, Landroid/content/SharedPreferences$Editor;->apply()V

    .line 395
    invoke-static {v0}, Le/e/a/UiDialogs;->glassRepaint21(Landroid/view/View;)V

    .line 397
    :goto_0
    const p2, 0x7e024836

    invoke-virtual {p0, p2}, Landroid/widget/SeekBar;->getTag(I)Ljava/lang/Object;

    move-result-object p0

    .line 398
    instance-of p2, p0, Landroid/widget/TextView;

    if-eqz p2, :cond_4

    check-cast p0, Landroid/widget/TextView;

    invoke-static {p0, p1}, Le/e/a/UiDialogs;->glassSeekLabel22(Landroid/widget/TextView;I)V

    .line 399
    :cond_4
    return-void
.end method

.method private static glassSeekLabel22(Landroid/widget/TextView;I)V
    .registers 7

    .line 401
    invoke-virtual {p0}, Landroid/widget/TextView;->getContext()Landroid/content/Context;

    move-result-object v0

    .line 402
    new-instance v1, Ljava/lang/StringBuilder;

    const-string v2, "Blur strength"

    const-string/jumbo v3, "\u6a21\u7cca\u5f37\u5ea6"

    const-string/jumbo v4, "\u307c\u304b\u3057\u306e\u5f37\u3055"

    invoke-static {v0, v4, v2, v3}, Le/e/a/PanelUi;->tr(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    move-result-object v0

    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    move-result-object v0

    invoke-direct {v1, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    const-string v0, "  "

    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    invoke-virtual {v0, p1}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    move-result-object p1

    const-string v0, "%"

    invoke-virtual {p1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p1

    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p1

    invoke-virtual {p0, p1}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 403
    return-void
.end method

.method private static glassSetView24(Landroid/view/View;Landroid/graphics/drawable/Drawable;)V
    .registers 7

    .line 436
    invoke-virtual {p0}, Landroid/view/View;->isPaddingRelative()Z

    move-result v0

    .line 437
    if-eqz v0, :cond_0

    invoke-virtual {p0}, Landroid/view/View;->getPaddingStart()I

    move-result v1

    goto :goto_0

    :cond_0
    invoke-virtual {p0}, Landroid/view/View;->getPaddingLeft()I

    move-result v1

    .line 438
    :goto_0
    if-eqz v0, :cond_1

    invoke-virtual {p0}, Landroid/view/View;->getPaddingEnd()I

    move-result v2

    goto :goto_1

    :cond_1
    invoke-virtual {p0}, Landroid/view/View;->getPaddingRight()I

    move-result v2

    .line 439
    :goto_1
    invoke-virtual {p0}, Landroid/view/View;->getPaddingTop()I

    move-result v3

    invoke-virtual {p0}, Landroid/view/View;->getPaddingBottom()I

    move-result v4

    .line 440
    invoke-virtual {p0, p1}, Landroid/view/View;->setBackground(Landroid/graphics/drawable/Drawable;)V

    .line 441
    if-eqz v0, :cond_2

    invoke-virtual {p0, v1, v3, v2, v4}, Landroid/view/View;->setPaddingRelative(IIII)V

    goto :goto_2

    .line 442
    :cond_2
    invoke-virtual {p0, v1, v3, v2, v4}, Landroid/view/View;->setPadding(IIII)V

    .line 443
    :goto_2
    return-void
.end method

.method private static glassSettingList21(Landroid/content/Context;Landroid/view/View;)Landroid/view/View;
    .registers 6

    .line 284
    instance-of v0, p0, Landroid/app/Activity;

    const/4 v1, 0x0

    if-eqz v0, :cond_6

    invoke-static {p0}, Le/e/a/UiDialogs;->glassMaySample24(Landroid/content/Context;)Z

    move-result v0

    if-eqz v0, :cond_6

    .line 285
    move-object v0, p0

    check-cast v0, Landroid/app/Activity;

    .line 286
    invoke-virtual {v0}, Landroid/app/Activity;->isFinishing()Z

    move-result v2

    if-nez v2, :cond_5

    invoke-virtual {v0}, Landroid/app/Activity;->isDestroyed()Z

    move-result v2

    if-nez v2, :cond_5

    .line 288
    instance-of v2, p0, Landroid/preference/PreferenceActivity;

    if-eqz v2, :cond_0

    invoke-virtual {p0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    move-result-object v2

    invoke-virtual {v2}, Ljava/lang/Class;->getName()Ljava/lang/String;

    move-result-object v2

    const-string v3, "com.sauzask.nicoid.NicoidSetting"

    invoke-virtual {v3, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v2

    if-eqz v2, :cond_0

    .line 289
    check-cast p0, Landroid/preference/PreferenceActivity;

    invoke-virtual {p0}, Landroid/preference/PreferenceActivity;->getListView()Landroid/widget/ListView;

    move-result-object p0

    goto :goto_0

    .line 290
    :cond_0
    invoke-static {p0}, Le/e/a/UiDialogs;->glassHome24(Landroid/content/Context;)Z

    move-result p0

    if-eqz p0, :cond_4

    .line 291
    const p0, 0x1020002

    invoke-virtual {v0, p0}, Landroid/app/Activity;->findViewById(I)Landroid/view/View;

    move-result-object p0

    .line 292
    if-nez p0, :cond_1

    return-object v1

    .line 293
    :cond_1
    const/16 v0, 0x3e8

    filled-new-array {v0}, [I

    move-result-object v2

    const/4 v3, 0x0

    invoke-static {p0, v3, v2}, Le/e/a/UiDialogs;->glassStatic24(Landroid/view/View;I[I)Z

    move-result v2

    if-nez v2, :cond_2

    .line 294
    filled-new-array {v0}, [I

    move-result-object v0

    new-instance v2, Landroid/graphics/Rect;

    invoke-direct {v2}, Landroid/graphics/Rect;-><init>()V

    invoke-static {p0, v3, v0, v2}, Le/e/a/UiDialogs;->glassVisibleList25(Landroid/view/View;I[ILandroid/graphics/Rect;)Landroid/view/View;

    move-result-object p0

    .line 295
    nop

    .line 296
    :cond_2
    :goto_0
    if-eqz p0, :cond_3

    invoke-virtual {p0}, Landroid/view/View;->getRootView()Landroid/view/View;

    move-result-object v0

    if-eq v0, p1, :cond_3

    invoke-virtual {p0}, Landroid/view/View;->isAttachedToWindow()Z

    move-result p1

    if-eqz p1, :cond_3

    .line 297
    invoke-virtual {p0}, Landroid/view/View;->isHardwareAccelerated()Z

    move-result p1

    if-eqz p1, :cond_3

    move-object v1, p0

    goto :goto_1

    :cond_3
    nop

    .line 296
    :goto_1
    return-object v1

    .line 295
    :cond_4
    return-object v1

    .line 286
    :cond_5
    return-object v1

    .line 284
    :cond_6
    return-object v1
.end method

.method public static glassSettings20(Landroid/content/Context;)V
    .registers 11

    .line 634
    if-nez p0, :cond_0

    return-void

    .line 635
    :cond_0
    invoke-static {p0}, Le/e/a/UiDialogs;->builder(Landroid/content/Context;)Landroid/app/AlertDialog$Builder;

    move-result-object v0

    .line 636
    invoke-virtual {v0}, Landroid/app/AlertDialog$Builder;->getContext()Landroid/content/Context;

    move-result-object v1

    .line 637
    new-instance v2, Landroid/widget/LinearLayout;

    invoke-direct {v2, v1}, Landroid/widget/LinearLayout;-><init>(Landroid/content/Context;)V

    .line 638
    const/4 v3, 0x1

    invoke-virtual {v2, v3}, Landroid/widget/LinearLayout;->setOrientation(I)V

    .line 639
    const/16 v3, 0x12

    invoke-static {v1, v3}, Le/e/a/PanelUi;->dp(Landroid/content/Context;I)I

    move-result v3

    .line 640
    const/16 v4, 0x8

    invoke-static {v1, v4}, Le/e/a/PanelUi;->dp(Landroid/content/Context;I)I

    move-result v4

    const/4 v5, 0x0

    invoke-virtual {v2, v3, v5, v3, v4}, Landroid/widget/LinearLayout;->setPadding(IIII)V

    .line 641
    new-instance v3, Landroid/widget/ScrollView;

    invoke-direct {v3, v1}, Landroid/widget/ScrollView;-><init>(Landroid/content/Context;)V

    .line 642
    invoke-virtual {v3, v2}, Landroid/widget/ScrollView;->addView(Landroid/view/View;)V

    .line 643
    invoke-static {p0}, Landroid/preference/PreferenceManager;->getDefaultSharedPreferences(Landroid/content/Context;)Landroid/content/SharedPreferences;

    move-result-object v4

    .line 644
    nop

    .line 645
    :try_start_0
    const-string v6, "nicoid_glass_fullscreen_controls"

    invoke-interface {v4, v6, v5}, Landroid/content/SharedPreferences;->getBoolean(Ljava/lang/String;Z)Z

    move-result v5
    :try_end_0
    .catch Ljava/lang/ClassCastException; {:try_start_0 .. :try_end_0} :catch_0

    goto :goto_0

    .line 646
    :catch_0
    move-exception v4

    .line 647
    :goto_0
    new-instance v4, Le/e/a/UiDialogs$0;

    invoke-direct {v4}, Le/e/a/UiDialogs$0;-><init>()V

    .line 648
    const-string v6, "Fullscreen controls"

    const-string/jumbo v7, "\u5168\u87a2\u5e55\u63a7\u5236\u5217"

    const-string/jumbo v8, "\u5168\u753b\u9762\u306e\u64cd\u4f5c\u30d0\u30fc"

    invoke-static {v1, v8, v6, v7}, Le/e/a/PanelUi;->tr(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    move-result-object v6

    const v7, 0x7e024825

    invoke-static {v1, v6, v7, v5}, Le/e/a/UiDialogs;->glassCheck20(Landroid/content/Context;Ljava/lang/String;IZ)Landroid/widget/CheckBox;

    move-result-object v5

    .line 649
    const-string v6, "Dialogs"

    const-string/jumbo v7, "\u5c0d\u8a71\u6846"

    const-string/jumbo v8, "\u30c0\u30a4\u30a2\u30ed\u30b0"

    invoke-static {v1, v8, v6, v7}, Le/e/a/PanelUi;->tr(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    move-result-object v6

    const v7, 0x7e024826

    invoke-static {p0}, Le/e/a/UiDialogs;->glassEnabled17(Landroid/content/Context;)Z

    move-result v8

    invoke-static {v1, v6, v7, v8}, Le/e/a/UiDialogs;->glassCheck20(Landroid/content/Context;Ljava/lang/String;IZ)Landroid/widget/CheckBox;

    move-result-object v6

    .line 650
    invoke-virtual {v2, v5}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    invoke-virtual {v2, v6}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 651
    invoke-virtual {v5, v4}, Landroid/widget/CheckBox;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    invoke-virtual {v6, v4}, Landroid/widget/CheckBox;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    const-string v5, "Normal playback controls"

    const-string/jumbo v6, "\u4e00\u822c\u64ad\u653e\u63a7\u5236\u5217"

    const-string/jumbo v7, "\u901a\u5e38\u518d\u751f\u306e\u64cd\u4f5c\u30d0\u30fc"

    invoke-static {v1, v7, v5, v6}, Le/e/a/PanelUi;->tr(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    move-result-object v5

    const-string v6, "nicoid_glass_normal_controls"

    invoke-static {p0, v6}, Le/e/a/UiDialogs;->glassPref27(Landroid/content/Context;Ljava/lang/String;)Z

    move-result v6

    const v7, 0x7e02486b

    invoke-static {v1, v5, v7, v6}, Le/e/a/UiDialogs;->glassCheck20(Landroid/content/Context;Ljava/lang/String;IZ)Landroid/widget/CheckBox;

    move-result-object v5

    const/4 v6, 0x1

    invoke-virtual {v2, v5, v6}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;I)V

    invoke-virtual {v5, v4}, Landroid/widget/CheckBox;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 652
    const-string v5, "Side menu"

    const-string/jumbo v6, "\u5074\u908a\u9078\u55ae"

    const-string/jumbo v7, "\u30b5\u30a4\u30c9\u30e1\u30cb\u30e5\u30fc"

    invoke-static {v1, v7, v5, v6}, Le/e/a/PanelUi;->tr(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    move-result-object v5

    .line 653
    const-string v6, "nicoid_glass_side_menu"

    invoke-static {p0, v6}, Le/e/a/UiDialogs;->glassPref27(Landroid/content/Context;Ljava/lang/String;)Z

    move-result v6

    .line 652
    const v7, 0x7e02484b

    invoke-static {v1, v5, v7, v6}, Le/e/a/UiDialogs;->glassCheck20(Landroid/content/Context;Ljava/lang/String;IZ)Landroid/widget/CheckBox;

    move-result-object v5

    .line 654
    const-string v6, "Tab bar"

    const-string/jumbo v7, "\u5206\u9801\u5217"

    const-string/jumbo v8, "\u30bf\u30d6\u30d0\u30fc"

    invoke-static {v1, v8, v6, v7}, Le/e/a/PanelUi;->tr(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    move-result-object v6

    .line 655
    const-string v7, "nicoid_glass_main_bars"

    invoke-static {p0, v7}, Le/e/a/UiDialogs;->glassPref27(Landroid/content/Context;Ljava/lang/String;)Z

    move-result v7

    .line 654
    const v8, 0x7e02484c

    invoke-static {v1, v6, v8, v7}, Le/e/a/UiDialogs;->glassCheck20(Landroid/content/Context;Ljava/lang/String;IZ)Landroid/widget/CheckBox;

    move-result-object v6

    .line 656
    invoke-virtual {v2, v5}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    invoke-virtual {v2, v6}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 657
    invoke-virtual {v5, v4}, Landroid/widget/CheckBox;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    invoke-virtual {v6, v4}, Landroid/widget/CheckBox;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 658
    new-instance v5, Landroid/widget/TextView;

    invoke-direct {v5, v1}, Landroid/widget/TextView;-><init>(Landroid/content/Context;)V

    .line 659
    const-string v6, "Dialog and side menu effect"

    const-string/jumbo v7, "\u5c0d\u8a71\u6846\u8207\u5074\u908a\u9078\u55ae\u6548\u679c"

    const-string/jumbo v8, "\u30c0\u30a4\u30a2\u30ed\u30b0\u30fb\u30b5\u30a4\u30c9\u30e1\u30cb\u30e5\u30fc\u306e\u8868\u793a\u52b9\u679c"

    invoke-static {v1, v8, v6, v7}, Le/e/a/PanelUi;->tr(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    move-result-object v6

    invoke-virtual {v5, v6}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 660
    invoke-virtual {v2, v5}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 661
    new-instance v5, Landroid/widget/RadioGroup;

    invoke-direct {v5, v1}, Landroid/widget/RadioGroup;-><init>(Landroid/content/Context;)V

    .line 662
    const-string v6, "Lightweight"

    const-string/jumbo v7, "\u8f15\u91cf"

    const-string/jumbo v8, "\u8efd\u91cf"

    invoke-static {v1, v8, v6, v7}, Le/e/a/PanelUi;->tr(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    move-result-object v6

    const v7, 0x7e024827

    invoke-static {v1, v6, v7}, Le/e/a/UiDialogs;->glassRadio20(Landroid/content/Context;Ljava/lang/String;I)Landroid/widget/RadioButton;

    move-result-object v6

    .line 663
    const-string v7, "Frosted glass"

    const-string/jumbo v8, "\u78e8\u7802\u73bb\u7483"

    const-string/jumbo v9, "\u3059\u308a\u30ac\u30e9\u30b9"

    invoke-static {v1, v9, v7, v8}, Le/e/a/PanelUi;->tr(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    move-result-object v7

    const v8, 0x7e024828

    invoke-static {v1, v7, v8}, Le/e/a/UiDialogs;->glassRadio20(Landroid/content/Context;Ljava/lang/String;I)Landroid/widget/RadioButton;

    move-result-object v7

    .line 664
    invoke-virtual {v5, v6}, Landroid/widget/RadioGroup;->addView(Landroid/view/View;)V

    invoke-virtual {v5, v7}, Landroid/widget/RadioGroup;->addView(Landroid/view/View;)V

    .line 665
    invoke-virtual {v2, v5}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 666
    invoke-static {p0}, Le/e/a/UiDialogs;->glassFrost17(Landroid/content/Context;)Z

    move-result v8

    .line 667
    if-eqz v8, :cond_1

    invoke-virtual {v7}, Landroid/widget/RadioButton;->getId()I

    move-result v9

    goto :goto_1

    :cond_1
    invoke-virtual {v6}, Landroid/widget/RadioButton;->getId()I

    move-result v9

    :goto_1
    invoke-virtual {v5, v9}, Landroid/widget/RadioGroup;->check(I)V

    .line 668
    invoke-virtual {v6, v4}, Landroid/widget/RadioButton;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    invoke-virtual {v7, v4}, Landroid/widget/RadioButton;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 669
    const-string v5, "Glass edge"

    const-string/jumbo v6, "\u73bb\u7483\u908a\u7de3"

    const-string/jumbo v7, "\u30ac\u30e9\u30b9\u306e\u7e01\u53d6\u308a"

    invoke-static {v1, v7, v5, v6}, Le/e/a/PanelUi;->tr(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    move-result-object v5

    const v6, 0x7e024833

    invoke-static {p0}, Le/e/a/UiDialogs;->glassEdgeEnabled22(Landroid/content/Context;)Z

    move-result v7

    invoke-static {v1, v5, v6, v7}, Le/e/a/UiDialogs;->glassCheck20(Landroid/content/Context;Ljava/lang/String;IZ)Landroid/widget/CheckBox;

    move-result-object v5

    .line 670
    invoke-virtual {v2, v5}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 671
    invoke-virtual {v5, v4}, Landroid/widget/CheckBox;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 672
    new-instance v5, Landroid/widget/TextView;

    invoke-direct {v5, v1}, Landroid/widget/TextView;-><init>(Landroid/content/Context;)V

    .line 673
    new-instance v6, Landroid/widget/SeekBar;

    invoke-direct {v6, v1}, Landroid/widget/SeekBar;-><init>(Landroid/content/Context;)V

    .line 674
    const v7, 0x7e024834

    invoke-virtual {v6, v7}, Landroid/widget/SeekBar;->setId(I)V

    .line 675
    const/16 v7, 0x64

    invoke-virtual {v6, v7}, Landroid/widget/SeekBar;->setMax(I)V

    .line 676
    invoke-static {p0}, Le/e/a/UiDialogs;->glassStrength22(Landroid/content/Context;)I

    move-result p0

    invoke-virtual {v6, p0}, Landroid/widget/SeekBar;->setProgress(I)V

    .line 677
    invoke-virtual {v6, v8}, Landroid/widget/SeekBar;->setEnabled(Z)V

    .line 678
    const/16 p0, 0x30

    invoke-static {v1, p0}, Le/e/a/PanelUi;->dp(Landroid/content/Context;I)I

    move-result p0

    invoke-virtual {v6, p0}, Landroid/widget/SeekBar;->setMinimumHeight(I)V

    .line 679
    const-string p0, "Blur strength"

    const-string/jumbo v7, "\u6a21\u7cca\u5f37\u5ea6"

    const-string/jumbo v8, "\u307c\u304b\u3057\u306e\u5f37\u3055"

    invoke-static {v1, v8, p0, v7}, Le/e/a/PanelUi;->tr(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    move-result-object p0

    invoke-virtual {v6, p0}, Landroid/widget/SeekBar;->setContentDescription(Ljava/lang/CharSequence;)V

    .line 680
    const p0, 0x7e024836

    invoke-virtual {v6, p0, v5}, Landroid/widget/SeekBar;->setTag(ILjava/lang/Object;)V

    .line 681
    invoke-virtual {v6, v4}, Landroid/widget/SeekBar;->setOnSeekBarChangeListener(Landroid/widget/SeekBar$OnSeekBarChangeListener;)V

    .line 682
    invoke-virtual {v6}, Landroid/widget/SeekBar;->getProgress()I

    move-result p0

    invoke-static {v5, p0}, Le/e/a/UiDialogs;->glassSeekLabel22(Landroid/widget/TextView;I)V

    .line 683
    invoke-virtual {v2, v5}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 684
    invoke-virtual {v2, v6}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 685
    new-instance p0, Landroid/widget/TextView;

    invoke-direct {p0, v1}, Landroid/widget/TextView;-><init>(Landroid/content/Context;)V

    .line 686
    nop

    .line 687
    nop

    .line 688
    nop

    .line 686
    const-string/jumbo v4, "\u30bf\u30d6\u30d0\u30fc\u306f\u4e00\u89a7\u304c\u900f\u3051\u308b\u534a\u900f\u660e\u8868\u793a\u3067\u3059\u3002\u307c\u304b\u3057\u306f\u30c0\u30a4\u30a2\u30ed\u30b0\u30fb\u30b5\u30a4\u30c9\u30e1\u30cb\u30e5\u30fc\u306b\u9069\u7528\u3055\u308c\u307e\u3059\u3002"

    const-string v5, "The list shows through the tab bar. Blur applies to dialogs and the side menu."

    const-string/jumbo v6, "\u5206\u9801\u5217\u63a1\u900f\u660e\u986f\u793a\uff0c\u6a21\u7cca\u5957\u7528\u65bc\u5c0d\u8a71\u6846\u8207\u5074\u908a\u9078\u55ae\u3002"

    invoke-static {v1, v4, v5, v6}, Le/e/a/PanelUi;->tr(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    move-result-object v4

    invoke-virtual {p0, v4}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 689
    invoke-virtual {v2, p0}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 690
    const-string p0, "Glass appearance"

    const-string/jumbo v2, "\u73bb\u7483\u98a8\u683c"

    const-string/jumbo v4, "\u30ac\u30e9\u30b9\u98a8\u8868\u793a"

    invoke-static {v1, v4, p0, v2}, Le/e/a/PanelUi;->tr(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    move-result-object p0

    invoke-virtual {v0, p0}, Landroid/app/AlertDialog$Builder;->setTitle(Ljava/lang/CharSequence;)Landroid/app/AlertDialog$Builder;

    .line 691
    invoke-virtual {v0, v3}, Landroid/app/AlertDialog$Builder;->setView(Landroid/view/View;)Landroid/app/AlertDialog$Builder;

    .line 692
    const-string p0, "Close"

    const-string/jumbo v2, "\u95dc\u9589"

    const-string/jumbo v3, "\u9589\u3058\u308b"

    invoke-static {v1, v3, p0, v2}, Le/e/a/PanelUi;->tr(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    move-result-object p0

    const/4 v1, 0x0

    invoke-virtual {v0, p0, v1}, Landroid/app/AlertDialog$Builder;->setNegativeButton(Ljava/lang/CharSequence;Landroid/content/DialogInterface$OnClickListener;)Landroid/app/AlertDialog$Builder;

    .line 693
    invoke-virtual {v0}, Landroid/app/AlertDialog$Builder;->create()Landroid/app/AlertDialog;

    move-result-object p0

    .line 694
    invoke-static {p0}, Le/e/a/UiDialogs;->show(Landroid/app/AlertDialog;)V

    .line 695
    invoke-virtual {p0}, Landroid/app/AlertDialog;->getWindow()Landroid/view/Window;

    move-result-object v0

    if-eqz v0, :cond_2

    .line 696
    invoke-virtual {p0}, Landroid/app/AlertDialog;->getWindow()Landroid/view/Window;

    move-result-object v0

    invoke-virtual {v0}, Landroid/view/Window;->getDecorView()Landroid/view/View;

    move-result-object v0

    new-instance v1, Ljava/lang/ref/WeakReference;

    invoke-direct {v1, p0}, Ljava/lang/ref/WeakReference;-><init>(Ljava/lang/Object;)V

    const p0, 0x7e024832

    invoke-virtual {v0, p0, v1}, Landroid/view/View;->setTag(ILjava/lang/Object;)V

    .line 697
    :cond_2
    return-void
.end method

.method public static glassSort33(Landroid/view/View;Z)V
    .registers 11

    .line 1321
    instance-of p1, p0, Landroid/widget/Spinner;

    if-eqz p1, :cond_b

    const p1, 0x7e02485a

    invoke-virtual {p0, p1}, Landroid/view/View;->getTag(I)Ljava/lang/Object;

    move-result-object p1

    if-eqz p1, :cond_b

    .line 1322
    check-cast p0, Landroid/widget/Spinner;

    .line 1324
    :try_start_0
    invoke-virtual {p0}, Landroid/widget/Spinner;->getContext()Landroid/content/Context;

    move-result-object p1

    invoke-static {p1}, Le/e/a/UiDialogs;->owner(Landroid/content/Context;)Landroid/content/Context;

    move-result-object p1

    .line 1325
    instance-of v0, p1, Landroid/app/Activity;

    if-eqz v0, :cond_9

    invoke-virtual {p0}, Landroid/widget/Spinner;->getWidth()I

    move-result v0

    const/16 v1, 0x18

    if-lt v0, v1, :cond_9

    invoke-virtual {p0}, Landroid/widget/Spinner;->isAttachedToWindow()Z

    move-result v0

    if-eqz v0, :cond_9

    .line 1326
    nop

    .line 1327
    invoke-virtual {p0}, Landroid/widget/Spinner;->getPopupBackground()Landroid/graphics/drawable/Drawable;

    move-result-object v0

    .line 1328
    const v1, 0x7e024855

    invoke-virtual {p0, v1}, Landroid/widget/Spinner;->getTag(I)Ljava/lang/Object;

    move-result-object v2

    .line 1329
    instance-of v3, v2, [Ljava/lang/Object;

    const/4 v4, 0x0

    if-eqz v3, :cond_0

    move-object v3, v2

    check-cast v3, [Ljava/lang/Object;

    goto :goto_0

    :cond_0
    move-object v3, v4

    .line 1330
    :goto_0
    const/4 v5, 0x1

    const/4 v6, 0x0

    if-eqz v3, :cond_1

    aget-object v7, v3, v5

    if-ne v7, v0, :cond_1

    aget-object v7, v3, v6

    check-cast v7, Landroid/graphics/drawable/Drawable;

    goto :goto_1

    :cond_1
    move-object v7, v0

    .line 1331
    :goto_1
    invoke-static {p1}, Le/e/a/UiDialogs;->glassEnabled17(Landroid/content/Context;)Z

    move-result v8

    if-nez v8, :cond_4

    .line 1332
    if-eq v7, v0, :cond_2

    invoke-virtual {p0, v7}, Landroid/widget/Spinner;->setPopupBackgroundDrawable(Landroid/graphics/drawable/Drawable;)V

    .line 1333
    :cond_2
    if-eqz v2, :cond_3

    invoke-virtual {p0, v1, v4}, Landroid/widget/Spinner;->setTag(ILjava/lang/Object;)V

    .line 1334
    :cond_3
    return-void

    .line 1336
    :cond_4
    const v2, 0x7e02485b

    invoke-virtual {p0, v2}, Landroid/widget/Spinner;->getTag(I)Ljava/lang/Object;

    move-result-object v2

    if-eqz v2, :cond_5

    invoke-virtual {p0}, Landroid/widget/Spinner;->getSelectedView()Landroid/view/View;

    move-result-object v2

    invoke-static {v2}, Le/e/a/UiDialogs;->glassPlain36(Landroid/view/View;)V

    .line 1337
    :cond_5
    invoke-static {p1}, Le/e/a/ThemeChoice;->isNight(Landroid/content/Context;)Z

    move-result v2

    .line 1338
    invoke-static {p1}, Le/e/a/UiDialogs;->glassEdgeEnabled22(Landroid/content/Context;)Z

    move-result v4

    if-eqz v4, :cond_6

    invoke-static {v2}, Le/e/a/UiDialogs;->glassEdge20(Z)I

    move-result v4

    goto :goto_2

    :cond_6
    move v4, v6

    .line 1339
    :goto_2
    if-eqz v3, :cond_7

    aget-object v5, v3, v5

    if-ne v5, v0, :cond_7

    const/4 v0, 0x2

    aget-object v0, v3, v0

    check-cast v0, Ljava/lang/Integer;

    invoke-virtual {v0}, Ljava/lang/Integer;->intValue()I

    move-result v0

    if-ne v0, v4, :cond_7

    return-void

    .line 1340
    :cond_7
    new-instance v0, Landroid/graphics/Rect;

    invoke-direct {v0}, Landroid/graphics/Rect;-><init>()V

    .line 1341
    if-eqz v7, :cond_8

    invoke-virtual {v7, v0}, Landroid/graphics/drawable/Drawable;->getPadding(Landroid/graphics/Rect;)Z

    .line 1342
    :cond_8
    invoke-static {p1}, Le/e/a/UiDialogs;->surface(Landroid/content/Context;)I

    move-result v3

    .line 1343
    invoke-static {v2, v6}, Le/e/a/UiDialogs;->glassTint23(ZI)I

    move-result v2

    invoke-static {p1, v3, v2, v4, v0}, Le/e/a/UiDialogs;->glassFace17(Landroid/content/Context;IIILandroid/graphics/Rect;)Landroid/graphics/drawable/Drawable;

    move-result-object p1

    .line 1344
    invoke-virtual {p0, p1}, Landroid/widget/Spinner;->setPopupBackgroundDrawable(Landroid/graphics/drawable/Drawable;)V

    .line 1345
    invoke-virtual {p0}, Landroid/widget/Spinner;->getPopupBackground()Landroid/graphics/drawable/Drawable;

    move-result-object v0

    if-ne v0, p1, :cond_a

    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v0

    filled-new-array {v7, p1, v0}, [Ljava/lang/Object;

    move-result-object p1

    invoke-virtual {p0, v1, p1}, Landroid/widget/Spinner;->setTag(ILjava/lang/Object;)V
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_1
    .catch Ljava/lang/LinkageError; {:try_start_0 .. :try_end_0} :catch_0

    goto :goto_3

    .line 1325
    :cond_9
    return-void

    .line 1346
    :catch_0
    move-exception p0

    goto :goto_3

    :catch_1
    move-exception p0

    :goto_3
    nop

    .line 1347
    :cond_a
    return-void

    .line 1321
    :cond_b
    return-void
.end method

.method public static glassSortCopy38([Ljava/lang/Object;I)V
    .registers 27

    .line 154
    move-object/from16 v1, p0

    if-nez v1, :cond_0

    return-void

    .line 155
    :cond_0
    const/4 v0, 0x1

    aget-object v2, v1, v0

    check-cast v2, Landroid/graphics/Bitmap;

    .line 156
    const/4 v3, 0x0

    aget-object v4, v1, v3

    check-cast v4, Ljava/lang/ref/WeakReference;

    invoke-virtual {v4}, Ljava/lang/ref/WeakReference;->get()Ljava/lang/Object;

    move-result-object v4

    .line 157
    nop

    .line 159
    const/4 v5, 0x0

    const v6, 0x7e024867

    :try_start_0
    instance-of v7, v4, Landroid/widget/ListView;
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_5
    .catch Ljava/lang/LinkageError; {:try_start_0 .. :try_end_0} :catch_4
    .catchall {:try_start_0 .. :try_end_0} :catchall_3

    if-nez v7, :cond_2

    .line 222
    invoke-virtual {v2}, Landroid/graphics/Bitmap;->recycle()V

    .line 223
    nop

    .line 224
    instance-of v0, v4, Landroid/view/View;

    if-eqz v0, :cond_1

    check-cast v4, Landroid/view/View;

    invoke-virtual {v4, v6}, Landroid/view/View;->getTag(I)Ljava/lang/Object;

    move-result-object v0

    if-ne v0, v1, :cond_1

    .line 225
    invoke-static {v4}, Le/e/a/UiDialogs;->glassSortReset253(Landroid/view/View;)V

    .line 159
    :cond_1
    return-void

    .line 160
    :cond_2
    :try_start_1
    move-object v7, v4

    check-cast v7, Landroid/widget/ListView;

    .line 161
    invoke-virtual {v7, v6}, Landroid/widget/ListView;->getTag(I)Ljava/lang/Object;

    move-result-object v8
    :try_end_1
    .catch Ljava/lang/RuntimeException; {:try_start_1 .. :try_end_1} :catch_5
    .catch Ljava/lang/LinkageError; {:try_start_1 .. :try_end_1} :catch_4
    .catchall {:try_start_1 .. :try_end_1} :catchall_3

    if-eq v8, v1, :cond_4

    .line 222
    invoke-virtual {v2}, Landroid/graphics/Bitmap;->recycle()V

    .line 223
    nop

    .line 224
    instance-of v0, v4, Landroid/view/View;

    if-eqz v0, :cond_3

    check-cast v4, Landroid/view/View;

    invoke-virtual {v4, v6}, Landroid/view/View;->getTag(I)Ljava/lang/Object;

    move-result-object v0

    if-ne v0, v1, :cond_3

    .line 225
    invoke-static {v4}, Le/e/a/UiDialogs;->glassSortReset253(Landroid/view/View;)V

    .line 161
    :cond_3
    return-void

    .line 162
    :cond_4
    const/4 v8, 0x2

    :try_start_2
    aget-object v9, v1, v8

    check-cast v9, [Ljava/lang/Object;

    invoke-static {v7}, Le/e/a/UiDialogs;->glassSortGeometry253(Landroid/view/View;)[Ljava/lang/Object;

    move-result-object v10

    .line 163
    if-nez p1, :cond_d

    invoke-static {v9, v10}, Le/e/a/UiDialogs;->glassSortSameGeometry253([Ljava/lang/Object;[Ljava/lang/Object;)Z

    move-result v9

    if-eqz v9, :cond_d

    .line 164
    invoke-virtual {v7}, Landroid/widget/ListView;->getBackground()Landroid/graphics/drawable/Drawable;

    move-result-object v9

    const/4 v11, 0x5

    aget-object v12, v1, v11

    if-eq v9, v12, :cond_5

    goto/16 :goto_6

    .line 172
    :cond_5
    aget-object v9, v10, v3

    check-cast v9, Landroid/content/Context;

    .line 173
    const/4 v12, 0x4

    aget-object v13, v10, v12

    check-cast v13, Landroid/graphics/Rect;

    aget-object v14, v10, v11

    check-cast v14, Landroid/graphics/Rect;

    .line 174
    const/4 v15, 0x3

    aget-object v15, v1, v15

    check-cast v15, Ljava/lang/Float;

    invoke-virtual {v15}, Ljava/lang/Float;->floatValue()F

    move-result v15

    .line 175
    const/16 v16, 0x9

    aget-object v10, v10, v16

    check-cast v10, Ljava/lang/Integer;

    invoke-virtual {v10}, Ljava/lang/Integer;->intValue()I

    move-result v10

    .line 176
    invoke-static {v2, v13, v14, v15}, Le/e/a/UiDialogs;->glassSortCrop253(Landroid/graphics/Bitmap;Landroid/graphics/Rect;Landroid/graphics/Rect;F)Landroid/graphics/Bitmap;

    move-result-object v16
    :try_end_2
    .catch Ljava/lang/RuntimeException; {:try_start_2 .. :try_end_2} :catch_5
    .catch Ljava/lang/LinkageError; {:try_start_2 .. :try_end_2} :catch_4
    .catchall {:try_start_2 .. :try_end_2} :catchall_3

    .line 177
    :try_start_3
    invoke-virtual/range {v16 .. v16}, Landroid/graphics/Bitmap;->getWidth()I

    move-result v19

    invoke-virtual/range {v16 .. v16}, Landroid/graphics/Bitmap;->getHeight()I

    move-result v20

    .line 178
    const/16 v13, 0x22

    invoke-static {v9, v13}, Le/e/a/PanelUi;->dp(Landroid/content/Context;I)I

    move-result v13

    int-to-float v13, v13

    mul-float/2addr v15, v13

    const v13, 0x3f19999a    # 0.6f

    mul-float/2addr v15, v13

    invoke-static {v15, v10}, Le/e/a/UiDialogs;->glassRadius23(FI)I

    move-result v13

    invoke-static {v0, v13}, Ljava/lang/Math;->max(II)I

    move-result v13

    const/16 v15, 0x16

    invoke-static {v15, v13}, Ljava/lang/Math;->min(II)I

    move-result v13

    .line 179
    mul-int v15, v19, v20

    move/from16 p1, v12

    new-array v12, v15, [I

    new-array v15, v15, [I

    .line 180
    move/from16 v23, v20

    const/16 v20, 0x0

    const/16 v21, 0x0

    const/16 v18, 0x0

    move/from16 v22, v19

    move-object/from16 v17, v12

    invoke-virtual/range {v16 .. v23}, Landroid/graphics/Bitmap;->getPixels([IIIIIII)V

    move/from16 v20, v23

    .line 181
    const/16 v22, 0x1

    move/from16 v21, v13

    move-object/from16 v18, v15

    invoke-static/range {v17 .. v22}, Le/e/a/UiDialogs;->glassBox22([I[IIIIZ)V

    .line 182
    const/16 v22, 0x0

    move-object/from16 v24, v18

    move-object/from16 v18, v17

    move-object/from16 v17, v24

    invoke-static/range {v17 .. v22}, Le/e/a/UiDialogs;->glassBox22([I[IIIIZ)V

    move-object/from16 v24, v18

    move-object/from16 v18, v17

    move-object/from16 v17, v24

    .line 183
    const/16 v22, 0x1

    invoke-static/range {v17 .. v22}, Le/e/a/UiDialogs;->glassBox22([I[IIIIZ)V

    .line 184
    const/16 v22, 0x0

    move-object/from16 v24, v18

    move-object/from16 v18, v17

    move-object/from16 v17, v24

    invoke-static/range {v17 .. v22}, Le/e/a/UiDialogs;->glassBox22([I[IIIIZ)V
    :try_end_3
    .catch Ljava/lang/RuntimeException; {:try_start_3 .. :try_end_3} :catch_3
    .catch Ljava/lang/LinkageError; {:try_start_3 .. :try_end_3} :catch_2
    .catchall {:try_start_3 .. :try_end_3} :catchall_2

    move-object/from16 v12, v18

    move-object/from16 v18, v17

    .line 185
    const/16 v13, 0x64

    if-ge v10, v13, :cond_6

    .line 186
    move/from16 v23, v20

    const/16 v20, 0x0

    const/16 v21, 0x0

    move-object/from16 v17, v18

    const/16 v18, 0x0

    move/from16 v22, v19

    :try_start_4
    invoke-virtual/range {v16 .. v23}, Landroid/graphics/Bitmap;->getPixels([IIIIIII)V

    move-object/from16 v13, v17

    move/from16 v20, v23

    .line 187
    invoke-static {v12, v13, v10}, Le/e/a/UiDialogs;->glassBlend23([I[II)V
    :try_end_4
    .catch Ljava/lang/RuntimeException; {:try_start_4 .. :try_end_4} :catch_3
    .catch Ljava/lang/LinkageError; {:try_start_4 .. :try_end_4} :catch_2
    .catchall {:try_start_4 .. :try_end_4} :catchall_0

    goto :goto_0

    .line 221
    :catchall_0
    move-exception v0

    move-object/from16 v5, v16

    goto/16 :goto_7

    .line 189
    :cond_6
    :goto_0
    move/from16 v23, v20

    const/16 v20, 0x0

    const/16 v21, 0x0

    const/16 v18, 0x0

    move/from16 v22, v19

    move-object/from16 v17, v12

    :try_start_5
    invoke-virtual/range {v16 .. v23}, Landroid/graphics/Bitmap;->setPixels([IIIIIII)V
    :try_end_5
    .catch Ljava/lang/RuntimeException; {:try_start_5 .. :try_end_5} :catch_3
    .catch Ljava/lang/LinkageError; {:try_start_5 .. :try_end_5} :catch_2
    .catchall {:try_start_5 .. :try_end_5} :catchall_2

    move-object/from16 v12, v16

    move/from16 v13, v19

    move/from16 v15, v23

    .line 190
    :try_start_6
    new-instance v6, Landroid/graphics/Matrix;

    invoke-direct {v6}, Landroid/graphics/Matrix;-><init>()V

    .line 191
    move/from16 v17, v3

    invoke-virtual {v14}, Landroid/graphics/Rect;->width()I

    move-result v3

    int-to-float v3, v3

    int-to-float v13, v13

    div-float/2addr v3, v13

    invoke-virtual {v14}, Landroid/graphics/Rect;->height()I

    move-result v13

    int-to-float v13, v13

    int-to-float v14, v15

    div-float/2addr v13, v14

    invoke-virtual {v6, v3, v13}, Landroid/graphics/Matrix;->setScale(FF)V

    .line 192
    new-instance v3, Landroid/graphics/BitmapShader;

    sget-object v13, Landroid/graphics/Shader$TileMode;->CLAMP:Landroid/graphics/Shader$TileMode;

    sget-object v14, Landroid/graphics/Shader$TileMode;->CLAMP:Landroid/graphics/Shader$TileMode;

    invoke-direct {v3, v12, v13, v14}, Landroid/graphics/BitmapShader;-><init>(Landroid/graphics/Bitmap;Landroid/graphics/Shader$TileMode;Landroid/graphics/Shader$TileMode;)V

    .line 193
    invoke-virtual {v3, v6}, Landroid/graphics/BitmapShader;->setLocalMatrix(Landroid/graphics/Matrix;)V

    .line 194
    new-instance v6, Landroid/graphics/drawable/PaintDrawable;

    invoke-direct {v6}, Landroid/graphics/drawable/PaintDrawable;-><init>()V

    .line 195
    const/16 v13, 0x18

    invoke-static {v9, v13}, Le/e/a/PanelUi;->dp(Landroid/content/Context;I)I

    move-result v13

    int-to-float v13, v13

    invoke-virtual {v6, v13}, Landroid/graphics/drawable/PaintDrawable;->setCornerRadius(F)V

    .line 196
    invoke-virtual {v6}, Landroid/graphics/drawable/PaintDrawable;->getPaint()Landroid/graphics/Paint;

    move-result-object v13

    invoke-virtual {v13, v0}, Landroid/graphics/Paint;->setFilterBitmap(Z)V

    .line 197
    invoke-virtual {v6}, Landroid/graphics/drawable/PaintDrawable;->getPaint()Landroid/graphics/Paint;

    move-result-object v13

    invoke-virtual {v13, v3}, Landroid/graphics/Paint;->setShader(Landroid/graphics/Shader;)Landroid/graphics/Shader;

    .line 198
    invoke-static {v9}, Le/e/a/ThemeChoice;->isNight(Landroid/content/Context;)Z

    move-result v3

    .line 199
    invoke-static {v9}, Le/e/a/UiDialogs;->surface(Landroid/content/Context;)I

    move-result v13

    invoke-static {v3, v10}, Le/e/a/UiDialogs;->glassTint23(ZI)I

    move-result v10

    .line 200
    invoke-static {v3}, Le/e/a/DialogColors;->ink(Z)I

    move-result v14

    const/high16 v15, -0x1000000

    invoke-static {v13, v15, v10}, Le/e/a/UiDialogs;->choiceMix(III)I

    move-result v15

    move/from16 v18, v0

    const/4 v0, -0x1

    invoke-static {v13, v0, v10}, Le/e/a/UiDialogs;->choiceMix(III)I

    move-result v0

    invoke-static {v14, v15, v0}, Le/e/a/UiDialogs;->choiceReadable(III)Z

    move-result v0

    if-nez v0, :cond_7

    const/16 v10, 0xf9

    .line 201
    :cond_7
    invoke-static {v9}, Le/e/a/UiDialogs;->glassEdgeEnabled22(Landroid/content/Context;)Z

    move-result v0

    if-eqz v0, :cond_8

    invoke-static {v3}, Le/e/a/UiDialogs;->glassEdge20(Z)I

    move-result v0

    goto :goto_1

    :cond_8
    move/from16 v0, v17

    .line 202
    :goto_1
    new-instance v3, Landroid/graphics/drawable/LayerDrawable;

    new-array v8, v8, [Landroid/graphics/drawable/Drawable;

    aput-object v6, v8, v17

    new-instance v6, Landroid/graphics/Rect;

    invoke-direct {v6}, Landroid/graphics/Rect;-><init>()V

    invoke-static {v9, v13, v10, v0, v6}, Le/e/a/UiDialogs;->glassFace17(Landroid/content/Context;IIILandroid/graphics/Rect;)Landroid/graphics/drawable/Drawable;

    move-result-object v0

    aput-object v0, v8, v18

    invoke-direct {v3, v8}, Landroid/graphics/drawable/LayerDrawable;-><init>([Landroid/graphics/drawable/Drawable;)V

    .line 203
    invoke-virtual {v7}, Landroid/widget/ListView;->getParent()Landroid/view/ViewParent;

    move-result-object v0

    .line 204
    const/16 v6, 0xa

    new-array v6, v6, [Ljava/lang/Object;

    .line 205
    const/4 v8, 0x6

    aput-object v6, v1, v8

    .line 206
    move/from16 v8, v17

    :goto_2
    if-ge v8, v11, :cond_a

    instance-of v9, v0, Landroid/view/View;

    if-eqz v9, :cond_a

    .line 207
    check-cast v0, Landroid/view/View;

    .line 208
    invoke-virtual {v0}, Landroid/view/View;->getBackground()Landroid/graphics/drawable/Drawable;

    move-result-object v9

    .line 209
    invoke-virtual {v0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    move-result-object v10

    invoke-virtual {v10}, Ljava/lang/Class;->getName()Ljava/lang/String;

    move-result-object v10

    const-string v13, "android.widget.PopupWindow$"

    invoke-virtual {v10, v13}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    move-result v10

    if-eqz v10, :cond_9

    if-eqz v9, :cond_9

    .line 210
    mul-int/lit8 v10, v8, 0x2

    aput-object v0, v6, v10

    .line 211
    add-int/lit8 v10, v10, 0x1

    aput-object v9, v6, v10

    .line 212
    invoke-static {v0, v5}, Le/e/a/UiDialogs;->glassSetView24(Landroid/view/View;Landroid/graphics/drawable/Drawable;)V

    .line 214
    :cond_9
    invoke-virtual {v0}, Landroid/view/View;->getParent()Landroid/view/ViewParent;

    move-result-object v0

    .line 206
    add-int/lit8 v8, v8, 0x1

    goto :goto_2

    .line 216
    :cond_a
    move/from16 v0, v17

    invoke-virtual {v7, v0}, Landroid/widget/ListView;->setCacheColorHint(I)V

    .line 217
    aput-object v3, v1, p1

    .line 218
    invoke-static {v7, v3}, Le/e/a/UiDialogs;->glassSetView24(Landroid/view/View;Landroid/graphics/drawable/Drawable;)V

    .line 219
    invoke-virtual {v7}, Landroid/widget/ListView;->getBackground()Landroid/graphics/drawable/Drawable;

    move-result-object v5
    :try_end_6
    .catch Ljava/lang/RuntimeException; {:try_start_6 .. :try_end_6} :catch_1
    .catch Ljava/lang/LinkageError; {:try_start_6 .. :try_end_6} :catch_0
    .catchall {:try_start_6 .. :try_end_6} :catchall_1

    if-ne v5, v3, :cond_b

    move/from16 v0, v18

    .line 220
    :cond_b
    nop

    .line 222
    invoke-virtual {v2}, Landroid/graphics/Bitmap;->recycle()V

    .line 223
    if-nez v0, :cond_c

    if-eqz v12, :cond_c

    invoke-virtual {v12}, Landroid/graphics/Bitmap;->recycle()V

    .line 224
    :cond_c
    if-nez v0, :cond_13

    instance-of v0, v4, Landroid/view/View;

    if-eqz v0, :cond_13

    check-cast v4, Landroid/view/View;

    const v2, 0x7e024867

    invoke-virtual {v4, v2}, Landroid/view/View;->getTag(I)Ljava/lang/Object;

    move-result-object v0

    if-ne v0, v1, :cond_13

    .line 225
    goto/16 :goto_9

    .line 221
    :catchall_1
    move-exception v0

    goto :goto_3

    .line 220
    :catch_0
    move-exception v0

    goto :goto_5

    :catch_1
    move-exception v0

    goto :goto_5

    .line 221
    :catchall_2
    move-exception v0

    move-object/from16 v12, v16

    :goto_3
    move-object v5, v12

    goto :goto_7

    .line 220
    :catch_2
    move-exception v0

    goto :goto_4

    :catch_3
    move-exception v0

    :goto_4
    move-object/from16 v12, v16

    .line 222
    :goto_5
    move-object v5, v12

    goto :goto_8

    .line 165
    :cond_d
    :goto_6
    :try_start_7
    invoke-static {v7}, Le/e/a/UiDialogs;->glassSortReset253(Landroid/view/View;)V

    .line 166
    if-eqz v10, :cond_e

    const v0, 0x7e024869

    invoke-virtual {v7, v0}, Landroid/widget/ListView;->getTag(I)Ljava/lang/Object;

    move-result-object v3

    if-nez v3, :cond_e

    .line 167
    sget-object v3, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    invoke-virtual {v7, v0, v3}, Landroid/widget/ListView;->setTag(ILjava/lang/Object;)V

    .line 168
    invoke-static {v7}, Le/e/a/UiDialogs;->glassSortQueue38(Landroid/view/View;)V
    :try_end_7
    .catch Ljava/lang/RuntimeException; {:try_start_7 .. :try_end_7} :catch_5
    .catch Ljava/lang/LinkageError; {:try_start_7 .. :try_end_7} :catch_4
    .catchall {:try_start_7 .. :try_end_7} :catchall_3

    .line 222
    :cond_e
    invoke-virtual {v2}, Landroid/graphics/Bitmap;->recycle()V

    .line 223
    nop

    .line 224
    instance-of v0, v4, Landroid/view/View;

    if-eqz v0, :cond_f

    check-cast v4, Landroid/view/View;

    const v2, 0x7e024867

    invoke-virtual {v4, v2}, Landroid/view/View;->getTag(I)Ljava/lang/Object;

    move-result-object v0

    if-ne v0, v1, :cond_f

    .line 225
    invoke-static {v4}, Le/e/a/UiDialogs;->glassSortReset253(Landroid/view/View;)V

    .line 170
    :cond_f
    return-void

    .line 221
    :catchall_3
    move-exception v0

    .line 222
    :goto_7
    invoke-virtual {v2}, Landroid/graphics/Bitmap;->recycle()V

    .line 223
    if-eqz v5, :cond_10

    invoke-virtual {v5}, Landroid/graphics/Bitmap;->recycle()V

    .line 224
    :cond_10
    instance-of v2, v4, Landroid/view/View;

    if-eqz v2, :cond_11

    check-cast v4, Landroid/view/View;

    const v2, 0x7e024867

    invoke-virtual {v4, v2}, Landroid/view/View;->getTag(I)Ljava/lang/Object;

    move-result-object v2

    if-ne v2, v1, :cond_11

    .line 225
    invoke-static {v4}, Le/e/a/UiDialogs;->glassSortReset253(Landroid/view/View;)V

    .line 226
    :cond_11
    throw v0

    .line 220
    :catch_4
    move-exception v0

    goto :goto_8

    :catch_5
    move-exception v0

    .line 222
    :goto_8
    invoke-virtual {v2}, Landroid/graphics/Bitmap;->recycle()V

    .line 223
    if-eqz v5, :cond_12

    invoke-virtual {v5}, Landroid/graphics/Bitmap;->recycle()V

    .line 224
    :cond_12
    instance-of v0, v4, Landroid/view/View;

    if-eqz v0, :cond_13

    check-cast v4, Landroid/view/View;

    const v2, 0x7e024867

    invoke-virtual {v4, v2}, Landroid/view/View;->getTag(I)Ljava/lang/Object;

    move-result-object v0

    if-ne v0, v1, :cond_13

    .line 225
    :goto_9
    invoke-static {v4}, Le/e/a/UiDialogs;->glassSortReset253(Landroid/view/View;)V

    .line 227
    :cond_13
    return-void
.end method

.method private static glassSortCrop253(Landroid/graphics/Bitmap;Landroid/graphics/Rect;Landroid/graphics/Rect;F)Landroid/graphics/Bitmap;
    .registers 11

    .line 135
    invoke-virtual {p2}, Landroid/graphics/Rect;->width()I

    move-result v0

    int-to-float v0, v0

    mul-float/2addr v0, p3

    float-to-double v0, v0

    invoke-static {v0, v1}, Ljava/lang/Math;->ceil(D)D

    move-result-wide v0

    double-to-int v0, v0

    const/4 v1, 0x1

    invoke-static {v1, v0}, Ljava/lang/Math;->max(II)I

    move-result v0

    .line 136
    invoke-virtual {p2}, Landroid/graphics/Rect;->height()I

    move-result v2

    int-to-float v2, v2

    mul-float/2addr v2, p3

    float-to-double v2, v2

    invoke-static {v2, v3}, Ljava/lang/Math;->ceil(D)D

    move-result-wide v2

    double-to-int p3, v2

    invoke-static {v1, p3}, Ljava/lang/Math;->max(II)I

    move-result p3

    .line 137
    sget-object v1, Landroid/graphics/Bitmap$Config;->ARGB_8888:Landroid/graphics/Bitmap$Config;

    invoke-static {v0, p3, v1}, Landroid/graphics/Bitmap;->createBitmap(IILandroid/graphics/Bitmap$Config;)Landroid/graphics/Bitmap;

    move-result-object v1

    .line 138
    nop

    .line 140
    :try_start_0
    invoke-virtual {p0}, Landroid/graphics/Bitmap;->getWidth()I

    move-result v2

    int-to-float v2, v2

    invoke-virtual {p1}, Landroid/graphics/Rect;->width()I

    move-result v3

    int-to-float v3, v3

    div-float/2addr v2, v3

    invoke-virtual {p0}, Landroid/graphics/Bitmap;->getHeight()I

    move-result v3

    int-to-float v3, v3

    invoke-virtual {p1}, Landroid/graphics/Rect;->height()I

    move-result v4

    int-to-float v4, v4

    div-float/2addr v3, v4

    .line 141
    int-to-float v0, v0

    invoke-virtual {p2}, Landroid/graphics/Rect;->width()I

    move-result v4

    int-to-float v4, v4

    mul-float/2addr v4, v2

    div-float/2addr v0, v4

    int-to-float p3, p3

    invoke-virtual {p2}, Landroid/graphics/Rect;->height()I

    move-result v4

    int-to-float v4, v4

    mul-float/2addr v4, v3

    div-float/2addr p3, v4

    .line 142
    new-instance v4, Landroid/graphics/Matrix;

    invoke-direct {v4}, Landroid/graphics/Matrix;-><init>()V

    .line 143
    invoke-virtual {v4, v0, p3}, Landroid/graphics/Matrix;->setScale(FF)V

    .line 144
    iget v5, p2, Landroid/graphics/Rect;->left:I

    iget v6, p1, Landroid/graphics/Rect;->left:I

    sub-int/2addr v5, v6

    neg-int v5, v5

    int-to-float v5, v5

    mul-float/2addr v5, v2

    mul-float/2addr v5, v0

    iget p2, p2, Landroid/graphics/Rect;->top:I

    iget p1, p1, Landroid/graphics/Rect;->top:I

    sub-int/2addr p2, p1

    neg-int p1, p2

    int-to-float p1, p1

    mul-float/2addr p1, v3

    mul-float/2addr p1, p3

    invoke-virtual {v4, v5, p1}, Landroid/graphics/Matrix;->postTranslate(FF)Z

    .line 145
    new-instance p1, Landroid/graphics/Canvas;

    invoke-direct {p1, v1}, Landroid/graphics/Canvas;-><init>(Landroid/graphics/Bitmap;)V

    new-instance p2, Landroid/graphics/Paint;

    const/4 p3, 0x2

    invoke-direct {p2, p3}, Landroid/graphics/Paint;-><init>(I)V

    invoke-virtual {p1, p0, v4, p2}, Landroid/graphics/Canvas;->drawBitmap(Landroid/graphics/Bitmap;Landroid/graphics/Matrix;Landroid/graphics/Paint;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 146
    nop

    .line 147
    nop

    .line 149
    nop

    .line 147
    return-object v1

    .line 148
    :catchall_0
    move-exception p0

    .line 149
    invoke-virtual {v1}, Landroid/graphics/Bitmap;->recycle()V

    .line 150
    throw p0
.end method

.method public static glassSortEnable37(Landroid/widget/Spinner;Z)V
    .registers 4

    .line 1211
    if-eqz p0, :cond_3

    invoke-virtual {p0}, Landroid/widget/Spinner;->getContext()Landroid/content/Context;

    move-result-object v0

    invoke-static {v0}, Le/e/a/UiDialogs;->owner(Landroid/content/Context;)Landroid/content/Context;

    move-result-object v0

    invoke-static {v0}, Le/e/a/UiDialogs;->glassEnabled17(Landroid/content/Context;)Z

    move-result v0

    if-eqz v0, :cond_3

    .line 1212
    const v0, 0x7e02485a

    invoke-virtual {p0, v0}, Landroid/widget/Spinner;->getTag(I)Ljava/lang/Object;

    move-result-object v1

    if-nez v1, :cond_0

    .line 1213
    new-instance v1, Le/e/a/UiDialogs$0;

    invoke-direct {v1}, Le/e/a/UiDialogs$0;-><init>()V

    .line 1214
    invoke-virtual {p0, v0, v1}, Landroid/widget/Spinner;->setTag(ILjava/lang/Object;)V

    .line 1215
    invoke-virtual {p0, v1}, Landroid/widget/Spinner;->addOnLayoutChangeListener(Landroid/view/View$OnLayoutChangeListener;)V

    .line 1219
    :cond_0
    if-nez p1, :cond_1

    const-string p1, "nicoid_history_sort"

    invoke-virtual {p0}, Landroid/widget/Spinner;->getTag()Ljava/lang/Object;

    move-result-object v0

    invoke-virtual {p1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result p1

    if-nez p1, :cond_1

    .line 1220
    invoke-static {p0}, Le/e/a/UiDialogs;->glassSearchSpinner36(Landroid/view/View;)Z

    move-result p1

    if-nez p1, :cond_1

    invoke-virtual {p0}, Landroid/widget/Spinner;->getId()I

    move-result p1

    const v0, 0x7f080183

    if-eq p1, v0, :cond_1

    goto :goto_0

    .line 1221
    :cond_1
    invoke-static {p0}, Le/e/a/ThemeChoice;->glassWrapSort38(Landroid/widget/Spinner;)V

    .line 1222
    :goto_0
    invoke-virtual {p0}, Landroid/widget/Spinner;->isAttachedToWindow()Z

    move-result p1

    if-eqz p1, :cond_2

    const/4 p1, 0x0

    invoke-static {p0, p1}, Le/e/a/UiDialogs;->glassSort33(Landroid/view/View;Z)V

    .line 1223
    :cond_2
    return-void

    .line 1211
    :cond_3
    return-void
.end method

.method private static glassSortGeometry253(Landroid/view/View;)[Ljava/lang/Object;
    .registers 15

    .line 34
    instance-of v0, p0, Landroid/widget/ListView;

    const/4 v1, 0x0

    if-eqz v0, :cond_c

    invoke-virtual {p0}, Landroid/view/View;->isAttachedToWindow()Z

    move-result v0

    if-eqz v0, :cond_c

    invoke-virtual {p0}, Landroid/view/View;->isShown()Z

    move-result v0

    if-eqz v0, :cond_c

    .line 35
    const v0, 0x7e024865

    invoke-virtual {p0, v0}, Landroid/view/View;->getTag(I)Ljava/lang/Object;

    move-result-object v0

    .line 36
    instance-of v2, v0, Ljava/lang/ref/WeakReference;

    if-eqz v2, :cond_0

    check-cast v0, Ljava/lang/ref/WeakReference;

    invoke-virtual {v0}, Ljava/lang/ref/WeakReference;->get()Ljava/lang/Object;

    move-result-object v0

    goto :goto_0

    :cond_0
    move-object v0, v1

    .line 37
    :goto_0
    instance-of v2, v0, Landroid/widget/Spinner;

    if-nez v2, :cond_1

    return-object v1

    .line 38
    :cond_1
    check-cast v0, Landroid/view/View;

    .line 39
    invoke-virtual {v0}, Landroid/view/View;->getContext()Landroid/content/Context;

    move-result-object v2

    invoke-static {v2}, Le/e/a/UiDialogs;->owner(Landroid/content/Context;)Landroid/content/Context;

    move-result-object v3

    .line 40
    instance-of v2, v3, Landroid/app/Activity;

    if-eqz v2, :cond_b

    invoke-virtual {v0}, Landroid/view/View;->isAttachedToWindow()Z

    move-result v2

    if-eqz v2, :cond_b

    invoke-virtual {v0}, Landroid/view/View;->isShown()Z

    move-result v2

    if-eqz v2, :cond_b

    .line 41
    invoke-static {v3}, Le/e/a/UiDialogs;->glassEnabled17(Landroid/content/Context;)Z

    move-result v2

    if-eqz v2, :cond_b

    invoke-static {v3}, Le/e/a/UiDialogs;->glassMaySample24(Landroid/content/Context;)Z

    move-result v2

    if-eqz v2, :cond_b

    .line 42
    move-object v2, v3

    check-cast v2, Landroid/app/Activity;

    .line 43
    invoke-virtual {v2}, Landroid/app/Activity;->isFinishing()Z

    move-result v4

    if-nez v4, :cond_a

    invoke-virtual {v2}, Landroid/app/Activity;->isDestroyed()Z

    move-result v4

    if-nez v4, :cond_a

    invoke-static {v2}, Le/e/a/VideoTabInlineController248;->videoChromeActive(Landroid/app/Activity;)Z

    move-result v4

    if-nez v4, :cond_a

    .line 44
    invoke-virtual {p0}, Landroid/view/View;->getRootView()Landroid/view/View;

    move-result-object v5

    invoke-virtual {v0}, Landroid/view/View;->getRootView()Landroid/view/View;

    move-result-object v6

    .line 45
    if-eq v5, v6, :cond_9

    invoke-virtual {v5}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    move-result-object v4

    invoke-virtual {v4}, Ljava/lang/Class;->getName()Ljava/lang/String;

    move-result-object v4

    const-string v7, "android.widget.PopupWindow$PopupDecorView"

    invoke-virtual {v7, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v4

    if-eqz v4, :cond_9

    .line 46
    invoke-virtual {v2}, Landroid/app/Activity;->getWindow()Landroid/view/Window;

    move-result-object v2

    .line 47
    if-eqz v2, :cond_2

    invoke-virtual {v2}, Landroid/view/Window;->peekDecorView()Landroid/view/View;

    move-result-object v4

    if-ne v4, v6, :cond_2

    move-object v4, v2

    goto :goto_2

    .line 48
    :cond_2
    const v2, 0x7e024864

    invoke-virtual {v6, v2}, Landroid/view/View;->getTag(I)Ljava/lang/Object;

    move-result-object v2

    .line 49
    instance-of v4, v2, Ljava/lang/ref/WeakReference;

    if-eqz v4, :cond_3

    check-cast v2, Ljava/lang/ref/WeakReference;

    invoke-virtual {v2}, Ljava/lang/ref/WeakReference;->get()Ljava/lang/Object;

    move-result-object v2

    goto :goto_1

    :cond_3
    move-object v2, v1

    .line 50
    :goto_1
    instance-of v4, v2, Landroid/view/Window;

    if-eqz v4, :cond_8

    check-cast v2, Landroid/view/Window;

    invoke-virtual {v2}, Landroid/view/Window;->peekDecorView()Landroid/view/View;

    move-result-object v4

    if-ne v4, v6, :cond_8

    .line 51
    move-object v4, v2

    .line 53
    :goto_2
    invoke-virtual {v4}, Landroid/view/Window;->getAttributes()Landroid/view/WindowManager$LayoutParams;

    move-result-object v2

    iget v2, v2, Landroid/view/WindowManager$LayoutParams;->flags:I

    and-int/lit16 v2, v2, 0x2000

    if-nez v2, :cond_7

    .line 54
    invoke-virtual {v6}, Landroid/view/View;->isAttachedToWindow()Z

    move-result v2

    if-eqz v2, :cond_7

    invoke-virtual {v6}, Landroid/view/View;->isHardwareAccelerated()Z

    move-result v2

    if-eqz v2, :cond_7

    .line 55
    invoke-virtual {v6}, Landroid/view/View;->getDisplay()Landroid/view/Display;

    move-result-object v2

    invoke-virtual {v5}, Landroid/view/View;->getDisplay()Landroid/view/Display;

    move-result-object v7

    .line 56
    if-eqz v2, :cond_6

    if-eqz v7, :cond_6

    invoke-virtual {v2}, Landroid/view/Display;->getDisplayId()I

    move-result v8

    invoke-virtual {v7}, Landroid/view/Display;->getDisplayId()I

    move-result v9

    if-ne v8, v9, :cond_6

    .line 57
    invoke-virtual {v2}, Landroid/view/Display;->getRotation()I

    move-result v8

    invoke-virtual {v7}, Landroid/view/Display;->getRotation()I

    move-result v7

    if-eq v8, v7, :cond_4

    goto :goto_3

    .line 58
    :cond_4
    invoke-static {v6}, Le/e/a/UiDialogs;->glassSortScreenRect253(Landroid/view/View;)Landroid/graphics/Rect;

    move-result-object v7

    invoke-static {p0}, Le/e/a/UiDialogs;->glassSortScreenRect253(Landroid/view/View;)Landroid/graphics/Rect;

    move-result-object v8

    .line 59
    new-instance v9, Landroid/graphics/Rect;

    invoke-direct {v9}, Landroid/graphics/Rect;-><init>()V

    .line 60
    invoke-virtual {v6, v9}, Landroid/view/View;->getWindowVisibleDisplayFrame(Landroid/graphics/Rect;)V

    .line 63
    const/4 p0, 0x2

    new-array p0, p0, [I

    .line 64
    invoke-virtual {v6, p0}, Landroid/view/View;->getLocationInWindow([I)V

    .line 65
    const/4 v10, 0x0

    aget v10, p0, v10

    if-nez v10, :cond_5

    const/4 v10, 0x1

    aget p0, p0, v10

    if-nez p0, :cond_5

    invoke-virtual {v8}, Landroid/graphics/Rect;->width()I

    move-result p0

    const/16 v10, 0x18

    if-lt p0, v10, :cond_5

    invoke-virtual {v8}, Landroid/graphics/Rect;->height()I

    move-result p0

    if-lt p0, v10, :cond_5

    .line 66
    invoke-virtual {v7}, Landroid/graphics/Rect;->isEmpty()Z

    move-result p0

    if-nez p0, :cond_5

    invoke-virtual {v7, v8}, Landroid/graphics/Rect;->contains(Landroid/graphics/Rect;)Z

    move-result p0

    if-eqz p0, :cond_5

    invoke-virtual {v9, v8}, Landroid/graphics/Rect;->contains(Landroid/graphics/Rect;)Z

    move-result p0

    if-eqz p0, :cond_5

    .line 67
    nop

    .line 68
    invoke-virtual {v2}, Landroid/view/Display;->getDisplayId()I

    move-result p0

    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v10

    invoke-virtual {v2}, Landroid/view/Display;->getRotation()I

    move-result p0

    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v11

    .line 69
    invoke-static {v3}, Le/e/a/UiDialogs;->glassStrength22(Landroid/content/Context;)I

    move-result p0

    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v12

    invoke-static {v0}, Le/e/a/UiDialogs;->glassSortScreenRect253(Landroid/view/View;)Landroid/graphics/Rect;

    move-result-object v13

    filled-new-array/range {v3 .. v13}, [Ljava/lang/Object;

    move-result-object p0

    .line 67
    return-object p0

    .line 66
    :cond_5
    return-object v1

    .line 57
    :cond_6
    :goto_3
    return-object v1

    .line 54
    :cond_7
    return-object v1

    .line 50
    :cond_8
    return-object v1

    .line 45
    :cond_9
    return-object v1

    .line 43
    :cond_a
    return-object v1

    .line 41
    :cond_b
    return-object v1

    .line 34
    :cond_c
    return-object v1
.end method

.method public static glassSortInstall33(Landroid/widget/Spinner;)V
    .registers 2

    .line 1206
    const/4 v0, 0x0

    invoke-static {p0, v0}, Le/e/a/UiDialogs;->glassSortEnable37(Landroid/widget/Spinner;Z)V

    .line 1207
    return-void
.end method

.method public static glassSortPane38(Landroid/view/ViewGroup;Landroid/widget/Spinner;)V
    .registers 4

    .line 1228
    instance-of v0, p0, Landroid/widget/ListView;

    if-eqz v0, :cond_4

    if-eqz p1, :cond_4

    .line 1229
    invoke-virtual {p0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    move-result-object v0

    invoke-virtual {v0}, Ljava/lang/Class;->getName()Ljava/lang/String;

    move-result-object v0

    .line 1230
    const-string v1, "d.b.q.q"

    invoke-virtual {v1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v1

    if-nez v1, :cond_1

    const-string v1, "DropDownListView"

    invoke-virtual {v0, v1}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    move-result v1

    if-eqz v1, :cond_0

    const-string v1, "MenuDropDown"

    invoke-virtual {v0, v1}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    move-result v0

    if-eqz v0, :cond_1

    :cond_0
    return-void

    .line 1231
    :cond_1
    invoke-virtual {p1}, Landroid/widget/Spinner;->getContext()Landroid/content/Context;

    move-result-object v0

    invoke-static {v0}, Le/e/a/UiDialogs;->owner(Landroid/content/Context;)Landroid/content/Context;

    move-result-object v0

    .line 1232
    instance-of v1, v0, Landroid/app/Activity;

    if-eqz v1, :cond_3

    invoke-static {v0}, Le/e/a/UiDialogs;->glassEnabled17(Landroid/content/Context;)Z

    move-result v1

    if-eqz v1, :cond_3

    invoke-static {v0}, Le/e/a/UiDialogs;->glassMaySample24(Landroid/content/Context;)Z

    move-result v0

    if-eqz v0, :cond_3

    .line 1233
    const v0, 0x7e024865

    invoke-virtual {p0, v0}, Landroid/view/ViewGroup;->getTag(I)Ljava/lang/Object;

    move-result-object v1

    if-eqz v1, :cond_2

    return-void

    .line 1234
    :cond_2
    new-instance v1, Ljava/lang/ref/WeakReference;

    invoke-direct {v1, p1}, Ljava/lang/ref/WeakReference;-><init>(Ljava/lang/Object;)V

    invoke-virtual {p0, v0, v1}, Landroid/view/ViewGroup;->setTag(ILjava/lang/Object;)V

    .line 1235
    new-instance p1, Le/e/a/UiDialogs$0;

    invoke-direct {p1}, Le/e/a/UiDialogs$0;-><init>()V

    .line 1236
    const v0, 0x7e024866

    invoke-virtual {p0, v0, p1}, Landroid/view/ViewGroup;->setTag(ILjava/lang/Object;)V

    .line 1237
    invoke-virtual {p0, p1}, Landroid/view/ViewGroup;->addOnLayoutChangeListener(Landroid/view/View$OnLayoutChangeListener;)V

    .line 1238
    invoke-virtual {p0, p1}, Landroid/view/ViewGroup;->addOnAttachStateChangeListener(Landroid/view/View$OnAttachStateChangeListener;)V

    .line 1239
    invoke-static {p0}, Le/e/a/UiDialogs;->glassSortQueue38(Landroid/view/View;)V

    .line 1240
    return-void

    .line 1232
    :cond_3
    return-void

    .line 1228
    :cond_4
    return-void
.end method

.method public static glassSortPopup37(Landroid/view/View;)V
    .registers 11

    .line 86
    instance-of v0, p0, Landroid/widget/ListView;

    if-nez v0, :cond_0

    return-void

    .line 87
    :cond_0
    const v0, 0x7e024868

    const/4 v1, 0x0

    invoke-virtual {p0, v0, v1}, Landroid/view/View;->setTag(ILjava/lang/Object;)V

    .line 88
    nop

    .line 89
    nop

    .line 91
    const v0, 0x7e024867

    :try_start_0
    invoke-static {p0}, Le/e/a/UiDialogs;->glassSortGeometry253(Landroid/view/View;)[Ljava/lang/Object;

    move-result-object v2

    .line 92
    invoke-virtual {p0, v0}, Landroid/view/View;->getTag(I)Ljava/lang/Object;

    move-result-object v3

    .line 93
    instance-of v4, v3, [Ljava/lang/Object;

    if-eqz v4, :cond_1

    check-cast v3, [Ljava/lang/Object;

    goto :goto_0

    :cond_1
    move-object v3, v1

    .line 94
    :goto_0
    const/4 v4, 0x2

    const/4 v5, 0x4

    if-eqz v2, :cond_3

    if-eqz v3, :cond_3

    aget-object v6, v3, v4

    check-cast v6, [Ljava/lang/Object;

    invoke-static {v6, v2}, Le/e/a/UiDialogs;->glassSortSameGeometry253([Ljava/lang/Object;[Ljava/lang/Object;)Z

    move-result v6

    if-eqz v6, :cond_3

    .line 95
    aget-object v6, v3, v5

    if-eqz v6, :cond_2

    aget-object v3, v3, v5

    invoke-virtual {p0}, Landroid/view/View;->getBackground()Landroid/graphics/drawable/Drawable;

    move-result-object v6

    if-eq v3, v6, :cond_2

    goto :goto_1

    :cond_2
    return-void

    .line 96
    :cond_3
    :goto_1
    invoke-static {p0}, Le/e/a/UiDialogs;->glassSortReset253(Landroid/view/View;)V

    .line 97
    if-nez v2, :cond_4

    return-void

    .line 98
    :cond_4
    aget-object v3, v2, v5

    check-cast v3, Landroid/graphics/Rect;

    .line 99
    invoke-virtual {v3}, Landroid/graphics/Rect;->width()I

    move-result v5

    invoke-virtual {v3}, Landroid/graphics/Rect;->height()I

    move-result v6

    invoke-static {v5, v6}, Ljava/lang/Math;->max(II)I

    move-result v5

    int-to-float v5, v5

    const/high16 v6, 0x43d00000    # 416.0f

    div-float/2addr v6, v5

    const/high16 v5, 0x3f800000    # 1.0f

    invoke-static {v5, v6}, Ljava/lang/Math;->min(FF)F

    move-result v5

    .line 100
    invoke-virtual {v3}, Landroid/graphics/Rect;->width()I

    move-result v6

    int-to-float v6, v6

    mul-float/2addr v6, v5

    float-to-double v6, v6

    invoke-static {v6, v7}, Ljava/lang/Math;->ceil(D)D

    move-result-wide v6

    double-to-int v6, v6

    const/4 v7, 0x1

    invoke-static {v7, v6}, Ljava/lang/Math;->max(II)I

    move-result v6

    .line 101
    invoke-virtual {v3}, Landroid/graphics/Rect;->height()I

    move-result v3

    int-to-float v3, v3

    mul-float/2addr v3, v5

    float-to-double v8, v3

    invoke-static {v8, v9}, Ljava/lang/Math;->ceil(D)D

    move-result-wide v8

    double-to-int v3, v8

    invoke-static {v7, v3}, Ljava/lang/Math;->max(II)I

    move-result v3

    .line 102
    sget-object v8, Landroid/graphics/Bitmap$Config;->ARGB_8888:Landroid/graphics/Bitmap$Config;

    invoke-static {v6, v3, v8}, Landroid/graphics/Bitmap;->createBitmap(IILandroid/graphics/Bitmap$Config;)Landroid/graphics/Bitmap;

    move-result-object v3
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_5
    .catch Ljava/lang/LinkageError; {:try_start_0 .. :try_end_0} :catch_4

    .line 103
    const/4 v6, 0x7

    :try_start_1
    new-array v6, v6, [Ljava/lang/Object;

    new-instance v8, Ljava/lang/ref/WeakReference;

    invoke-direct {v8, p0}, Ljava/lang/ref/WeakReference;-><init>(Ljava/lang/Object;)V

    const/4 v9, 0x0

    aput-object v8, v6, v9

    aput-object v3, v6, v7

    aput-object v2, v6, v4

    .line 104
    invoke-static {v5}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    move-result-object v4

    const/4 v5, 0x3

    aput-object v4, v6, v5

    invoke-virtual {p0}, Landroid/view/View;->getBackground()Landroid/graphics/drawable/Drawable;

    move-result-object v4

    const/4 v5, 0x5

    aput-object v4, v6, v5
    :try_end_1
    .catch Ljava/lang/RuntimeException; {:try_start_1 .. :try_end_1} :catch_3
    .catch Ljava/lang/LinkageError; {:try_start_1 .. :try_end_1} :catch_2

    .line 103
    nop

    .line 105
    :try_start_2
    invoke-virtual {p0, v0, v6}, Landroid/view/View;->setTag(ILjava/lang/Object;)V

    .line 108
    aget-object v1, v2, v7

    check-cast v1, Landroid/view/Window;

    new-instance v2, Le/e/a/UiDialogs$0;

    invoke-direct {v2, v6}, Le/e/a/UiDialogs$0;-><init>([Ljava/lang/Object;)V

    new-instance v4, Landroid/os/Handler;

    invoke-static {}, Landroid/os/Looper;->getMainLooper()Landroid/os/Looper;

    move-result-object v5

    invoke-direct {v4, v5}, Landroid/os/Handler;-><init>(Landroid/os/Looper;)V

    invoke-static {v1, v3, v2, v4}, Landroid/view/PixelCopy;->request(Landroid/view/Window;Landroid/graphics/Bitmap;Landroid/view/PixelCopy$OnPixelCopyFinishedListener;Landroid/os/Handler;)V
    :try_end_2
    .catch Ljava/lang/RuntimeException; {:try_start_2 .. :try_end_2} :catch_1
    .catch Ljava/lang/LinkageError; {:try_start_2 .. :try_end_2} :catch_0

    .line 109
    goto :goto_6

    :catch_0
    move-exception v1

    goto :goto_3

    :catch_1
    move-exception v1

    goto :goto_3

    :catch_2
    move-exception v2

    goto :goto_2

    :catch_3
    move-exception v2

    .line 110
    :goto_2
    move-object v6, v1

    :goto_3
    move-object v1, v3

    goto :goto_5

    .line 109
    :catch_4
    move-exception v2

    goto :goto_4

    :catch_5
    move-exception v2

    .line 110
    :goto_4
    move-object v6, v1

    :goto_5
    if-eqz v1, :cond_5

    invoke-virtual {v1}, Landroid/graphics/Bitmap;->recycle()V

    .line 111
    :cond_5
    if-eqz v6, :cond_6

    invoke-virtual {p0, v0}, Landroid/view/View;->getTag(I)Ljava/lang/Object;

    move-result-object v0

    if-ne v0, v6, :cond_6

    invoke-static {p0}, Le/e/a/UiDialogs;->glassSortReset253(Landroid/view/View;)V

    .line 113
    :cond_6
    :goto_6
    return-void
.end method

.method public static glassSortQueue38(Landroid/view/View;)V
    .registers 3

    .line 1242
    instance-of v0, p0, Landroid/widget/ListView;

    if-eqz v0, :cond_0

    invoke-virtual {p0}, Landroid/view/View;->isAttachedToWindow()Z

    move-result v0

    if-eqz v0, :cond_0

    .line 1243
    const v0, 0x7e024865

    invoke-virtual {p0, v0}, Landroid/view/View;->getTag(I)Ljava/lang/Object;

    move-result-object v0

    if-eqz v0, :cond_0

    const v0, 0x7e024868

    invoke-virtual {p0, v0}, Landroid/view/View;->getTag(I)Ljava/lang/Object;

    move-result-object v1

    if-nez v1, :cond_0

    .line 1244
    new-instance v1, Le/e/a/UiDialogs$0;

    invoke-direct {v1, p0}, Le/e/a/UiDialogs$0;-><init>(Landroid/view/View;)V

    .line 1245
    invoke-virtual {p0, v0, v1}, Landroid/view/View;->setTag(ILjava/lang/Object;)V

    .line 1246
    invoke-virtual {p0, v1}, Landroid/view/View;->postOnAnimation(Ljava/lang/Runnable;)V

    .line 1247
    return-void

    .line 1243
    :cond_0
    return-void
.end method

.method private static glassSortReset253(Landroid/view/View;)V
    .registers 5

    .line 116
    const v0, 0x7e024867

    invoke-virtual {p0, v0}, Landroid/view/View;->getTag(I)Ljava/lang/Object;

    move-result-object v1

    .line 117
    instance-of v2, v1, [Ljava/lang/Object;

    if-nez v2, :cond_0

    return-void

    .line 118
    :cond_0
    check-cast v1, [Ljava/lang/Object;

    .line 119
    const/4 v2, 0x0

    invoke-virtual {p0, v0, v2}, Landroid/view/View;->setTag(ILjava/lang/Object;)V

    .line 120
    const/4 v0, 0x4

    aget-object v2, v1, v0

    if-eqz v2, :cond_1

    invoke-virtual {p0}, Landroid/view/View;->getBackground()Landroid/graphics/drawable/Drawable;

    move-result-object v2

    aget-object v0, v1, v0

    if-ne v2, v0, :cond_1

    const/4 v0, 0x5

    aget-object v0, v1, v0

    check-cast v0, Landroid/graphics/drawable/Drawable;

    invoke-static {p0, v0}, Le/e/a/UiDialogs;->glassSetView24(Landroid/view/View;Landroid/graphics/drawable/Drawable;)V

    .line 121
    :cond_1
    const/4 p0, 0x6

    aget-object p0, v1, p0

    check-cast p0, [Ljava/lang/Object;

    .line 122
    if-eqz p0, :cond_4

    .line 123
    const/4 v0, 0x0

    :goto_0
    array-length v1, p0

    if-lt v0, v1, :cond_2

    goto :goto_1

    .line 124
    :cond_2
    aget-object v1, p0, v0

    instance-of v1, v1, Landroid/view/View;

    if-eqz v1, :cond_3

    add-int/lit8 v1, v0, 0x1

    aget-object v2, p0, v1

    instance-of v2, v2, Landroid/graphics/drawable/Drawable;

    if-eqz v2, :cond_3

    .line 125
    aget-object v2, p0, v0

    check-cast v2, Landroid/view/View;

    .line 126
    invoke-virtual {v2}, Landroid/view/View;->getBackground()Landroid/graphics/drawable/Drawable;

    move-result-object v3

    if-nez v3, :cond_3

    aget-object v1, p0, v1

    check-cast v1, Landroid/graphics/drawable/Drawable;

    invoke-static {v2, v1}, Le/e/a/UiDialogs;->glassSetView24(Landroid/view/View;Landroid/graphics/drawable/Drawable;)V

    .line 123
    :cond_3
    add-int/lit8 v0, v0, 0x2

    goto :goto_0

    .line 132
    :cond_4
    :goto_1
    return-void
.end method

.method private static glassSortSameGeometry253([Ljava/lang/Object;[Ljava/lang/Object;)Z
    .registers 6

    .line 79
    const/4 v0, 0x0

    if-eqz p0, :cond_4

    if-eqz p1, :cond_4

    .line 80
    move v1, v0

    :goto_0
    const/4 v2, 0x4

    if-lt v1, v2, :cond_2

    .line 81
    nop

    :goto_1
    array-length v1, p0

    if-lt v2, v1, :cond_0

    .line 82
    const/4 p0, 0x1

    return p0

    .line 81
    :cond_0
    aget-object v1, p0, v2

    aget-object v3, p1, v2

    invoke-virtual {v1, v3}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    move-result v1

    if-nez v1, :cond_1

    return v0

    :cond_1
    add-int/lit8 v2, v2, 0x1

    goto :goto_1

    .line 80
    :cond_2
    aget-object v2, p0, v1

    aget-object v3, p1, v1

    if-eq v2, v3, :cond_3

    return v0

    :cond_3
    add-int/lit8 v1, v1, 0x1

    goto :goto_0

    .line 79
    :cond_4
    return v0
.end method

.method private static glassSortScreenRect253(Landroid/view/View;)Landroid/graphics/Rect;
    .registers 8

    .line 73
    const/4 v0, 0x2

    new-array v0, v0, [I

    .line 74
    invoke-virtual {p0, v0}, Landroid/view/View;->getLocationOnScreen([I)V

    .line 75
    new-instance v1, Landroid/graphics/Rect;

    const/4 v2, 0x0

    aget v3, v0, v2

    const/4 v4, 0x1

    aget v5, v0, v4

    aget v2, v0, v2

    invoke-virtual {p0}, Landroid/view/View;->getWidth()I

    move-result v6

    add-int/2addr v2, v6

    aget v0, v0, v4

    invoke-virtual {p0}, Landroid/view/View;->getHeight()I

    move-result p0

    add-int/2addr v0, p0

    invoke-direct {v1, v3, v5, v2, v0}, Landroid/graphics/Rect;-><init>(IIII)V

    return-object v1
.end method

.method public static glassSortTouch33(Landroid/view/View;Landroid/view/MotionEvent;)V
    .registers 2

    .line 1226
    return-void
.end method

.method public static glassSortUnbind38(Landroid/view/View;)V
    .registers 6

    .line 1249
    if-nez p0, :cond_0

    return-void

    .line 1250
    :cond_0
    const v0, 0x7e024866

    invoke-virtual {p0, v0}, Landroid/view/View;->getTag(I)Ljava/lang/Object;

    move-result-object v1

    .line 1251
    instance-of v2, v1, Le/e/a/UiDialogs$0;

    if-nez v2, :cond_1

    return-void

    .line 1252
    :cond_1
    check-cast v1, Le/e/a/UiDialogs$0;

    .line 1253
    invoke-virtual {p0, v1}, Landroid/view/View;->removeOnLayoutChangeListener(Landroid/view/View$OnLayoutChangeListener;)V

    .line 1254
    invoke-virtual {p0, v1}, Landroid/view/View;->removeOnAttachStateChangeListener(Landroid/view/View$OnAttachStateChangeListener;)V

    .line 1255
    const v1, 0x7e024865

    const/4 v2, 0x0

    invoke-virtual {p0, v1, v2}, Landroid/view/View;->setTag(ILjava/lang/Object;)V

    .line 1256
    invoke-virtual {p0, v0, v2}, Landroid/view/View;->setTag(ILjava/lang/Object;)V

    .line 1257
    const v0, 0x7e024868

    invoke-virtual {p0, v0}, Landroid/view/View;->getTag(I)Ljava/lang/Object;

    move-result-object v1

    .line 1258
    instance-of v3, v1, Ljava/lang/Runnable;

    if-eqz v3, :cond_2

    check-cast v1, Ljava/lang/Runnable;

    invoke-virtual {p0, v1}, Landroid/view/View;->removeCallbacks(Ljava/lang/Runnable;)Z

    .line 1259
    :cond_2
    invoke-virtual {p0, v0, v2}, Landroid/view/View;->setTag(ILjava/lang/Object;)V

    .line 1260
    const v0, 0x7e024869

    invoke-virtual {p0, v0, v2}, Landroid/view/View;->setTag(ILjava/lang/Object;)V

    invoke-static {p0}, Le/e/a/UiDialogs;->glassSortReset253(Landroid/view/View;)V

    return-void
.end method

.method private static glassStatic24(Landroid/view/View;I[I)Z
    .registers 8

    .line 273
    invoke-virtual {p0}, Landroid/view/View;->getVisibility()I

    move-result v0

    const/4 v1, 0x1

    if-eqz v0, :cond_0

    return v1

    .line 274
    :cond_0
    const/16 v0, 0x18

    const/4 v2, 0x0

    if-gt p1, v0, :cond_4

    aget v0, p2, v2

    sub-int/2addr v0, v1

    aput v0, p2, v2

    if-ltz v0, :cond_4

    instance-of v0, p0, Landroid/view/SurfaceView;

    if-nez v0, :cond_4

    instance-of v0, p0, Landroid/view/TextureView;

    if-nez v0, :cond_4

    instance-of v0, p0, Landroid/webkit/WebView;

    if-nez v0, :cond_4

    .line 275
    instance-of v0, p0, Landroid/view/ViewGroup;

    if-eqz v0, :cond_3

    .line 276
    check-cast p0, Landroid/view/ViewGroup;

    .line 277
    const/4 v0, 0x0

    :goto_0
    invoke-virtual {p0}, Landroid/view/ViewGroup;->getChildCount()I

    move-result v3

    if-lt v0, v3, :cond_1

    goto :goto_1

    .line 278
    :cond_1
    invoke-virtual {p0, v0}, Landroid/view/ViewGroup;->getChildAt(I)Landroid/view/View;

    move-result-object v3

    add-int/lit8 v4, p1, 0x1

    invoke-static {v3, v4, p2}, Le/e/a/UiDialogs;->glassStatic24(Landroid/view/View;I[I)Z

    move-result v3

    if-nez v3, :cond_2

    return v2

    .line 277
    :cond_2
    add-int/lit8 v0, v0, 0x1

    goto :goto_0

    .line 280
    :cond_3
    :goto_1
    return v1

    .line 274
    :cond_4
    return v2
.end method

.method private static glassStrength22(Landroid/content/Context;)I
    .registers 3

    .line 275
    const/16 v0, 0x37

    :try_start_0
    invoke-static {p0}, Landroid/preference/PreferenceManager;->getDefaultSharedPreferences(Landroid/content/Context;)Landroid/content/SharedPreferences;

    move-result-object p0

    const-string v1, "nicoid_glass_blur_strength"

    invoke-interface {p0, v1, v0}, Landroid/content/SharedPreferences;->getInt(Ljava/lang/String;I)I

    move-result p0

    const/4 v1, 0x0

    invoke-static {v1, p0}, Ljava/lang/Math;->max(II)I

    move-result p0

    const/16 v1, 0x64

    invoke-static {v1, p0}, Ljava/lang/Math;->min(II)I

    move-result p0
    :try_end_0
    .catch Ljava/lang/ClassCastException; {:try_start_0 .. :try_end_0} :catch_0

    return p0

    .line 276
    :catch_0
    move-exception p0

    return v0
.end method

.method public static glassTabInset33(Landroid/app/Activity;Landroid/view/View;II)I
    .registers 21

    .line 919
    move-object/from16 v0, p1

    move/from16 v1, p2

    move/from16 v2, p3

    invoke-static/range {p0 .. p0}, Le/e/a/UiDialogs;->glassHome24(Landroid/content/Context;)Z

    move-result v3

    if-nez v3, :cond_0

    return v2

    .line 921
    :cond_0
    :try_start_0
    invoke-virtual/range {p0 .. p0}, Landroid/app/Activity;->getWindow()Landroid/view/Window;

    move-result-object v3

    invoke-virtual {v3}, Landroid/view/Window;->getDecorView()Landroid/view/View;

    move-result-object v3

    .line 922
    nop

    .line 923
    const v4, 0x7e024854

    invoke-virtual {v3, v4}, Landroid/view/View;->getTag(I)Ljava/lang/Object;

    move-result-object v5

    .line 924
    nop

    .line 925
    nop

    .line 926
    instance-of v6, v5, [Ljava/lang/Object;

    const/4 v7, 0x1

    const/4 v8, 0x0

    const/4 v9, 0x0

    if-eqz v6, :cond_1

    .line 927
    move-object v6, v5

    check-cast v6, [Ljava/lang/Object;

    .line 928
    aget-object v10, v6, v9

    check-cast v10, Ljava/lang/ref/WeakReference;

    invoke-virtual {v10}, Ljava/lang/ref/WeakReference;->get()Ljava/lang/Object;

    move-result-object v10

    check-cast v10, Landroid/view/ViewGroup;

    .line 929
    aget-object v6, v6, v7

    check-cast v6, [I

    goto :goto_0

    .line 926
    :cond_1
    move-object v6, v8

    move-object v10, v6

    .line 931
    :goto_0
    nop

    .line 932
    if-eqz v0, :cond_7

    if-lez v2, :cond_7

    const-string v11, "nicoid_glass_main_bars"

    move-object/from16 v12, p0

    invoke-static {v12, v11}, Le/e/a/UiDialogs;->glassPref27(Landroid/content/Context;Ljava/lang/String;)Z

    move-result v11

    if-eqz v11, :cond_8

    .line 933
    invoke-static {v12}, Le/e/a/VideoTabInlineController248;->videoChromeActive(Landroid/app/Activity;)Z

    move-result v11

    if-eqz v11, :cond_4

    .line 934
    invoke-static {v12}, Le/e/a/VideoTabInlineController248;->infoGlassButton35(Landroid/app/Activity;)Landroid/widget/Button;

    move-result-object v0

    .line 935
    if-nez v0, :cond_2

    move-object v0, v8

    goto :goto_1

    :cond_2
    invoke-virtual {v0}, Landroid/widget/Button;->getParent()Landroid/view/ViewParent;

    move-result-object v0

    .line 936
    :goto_1
    instance-of v11, v0, Landroid/view/View;

    if-eqz v11, :cond_3

    check-cast v0, Landroid/view/View;

    const v11, 0x7f0800d3

    invoke-virtual {v0, v11}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    move-result-object v0

    goto :goto_2

    :cond_3
    move-object v0, v8

    .line 937
    :goto_2
    instance-of v11, v0, Landroid/widget/ScrollView;

    if-eqz v11, :cond_8

    invoke-virtual {v0}, Landroid/view/View;->isAttachedToWindow()Z

    move-result v11

    if-eqz v11, :cond_8

    invoke-virtual {v0}, Landroid/view/View;->isShown()Z

    move-result v11

    if-eqz v11, :cond_8

    .line 938
    invoke-virtual {v0}, Landroid/view/View;->getHeight()I

    move-result v11

    mul-int/lit8 v13, v2, 0x2

    if-le v11, v13, :cond_8

    check-cast v0, Landroid/widget/ScrollView;

    .line 939
    goto :goto_3

    .line 940
    :cond_4
    const v11, 0x7f0800e5

    invoke-virtual {v0, v11}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    move-result-object v13

    .line 941
    instance-of v14, v13, Landroid/widget/ListView;

    if-eqz v14, :cond_5

    invoke-virtual {v13}, Landroid/view/View;->isShown()Z

    move-result v14

    if-eqz v14, :cond_5

    invoke-virtual {v13}, Landroid/view/View;->isAttachedToWindow()Z

    move-result v14

    if-eqz v14, :cond_5

    .line 942
    new-instance v14, Landroid/graphics/Rect;

    invoke-direct {v14}, Landroid/graphics/Rect;-><init>()V

    invoke-virtual {v13, v14}, Landroid/view/View;->getGlobalVisibleRect(Landroid/graphics/Rect;)Z

    move-result v14

    if-nez v14, :cond_6

    .line 943
    :cond_5
    const/16 v13, 0x15e

    filled-new-array {v13}, [I

    move-result-object v13

    new-instance v14, Landroid/graphics/Rect;

    invoke-direct {v14}, Landroid/graphics/Rect;-><init>()V

    invoke-static {v0, v9, v13, v14}, Le/e/a/UiDialogs;->glassVisibleList25(Landroid/view/View;I[ILandroid/graphics/Rect;)Landroid/view/View;

    move-result-object v13

    .line 944
    :cond_6
    instance-of v14, v13, Landroid/widget/ListView;

    if-eqz v14, :cond_8

    invoke-virtual {v13}, Landroid/view/View;->getId()I

    move-result v14

    if-ne v14, v11, :cond_8

    invoke-virtual {v13}, Landroid/view/View;->isAttachedToWindow()Z

    move-result v11

    if-eqz v11, :cond_8

    .line 945
    invoke-static {v13, v0}, Le/e/a/UiDialogs;->glassInlineChild35(Landroid/view/View;Landroid/view/View;)Z

    move-result v0

    if-nez v0, :cond_8

    move-object v0, v13

    check-cast v0, Landroid/widget/ListView;

    goto :goto_3

    .line 932
    :cond_7
    move-object/from16 v12, p0

    .line 948
    :cond_8
    move-object v0, v8

    :goto_3
    const/4 v11, 0x4

    const/4 v13, 0x2

    if-eq v1, v13, :cond_9

    if-eq v1, v11, :cond_9

    const/4 v14, 0x5

    if-eq v1, v14, :cond_9

    move v1, v9

    goto :goto_4

    :cond_9
    move v1, v7

    .line 949
    :goto_4
    if-eqz v1, :cond_a

    move v14, v9

    goto :goto_5

    :cond_a
    move v14, v2

    :goto_5
    if-eqz v1, :cond_b

    move v15, v2

    goto :goto_6

    :cond_b
    move v15, v9

    .line 950
    :goto_6
    move/from16 v16, v7

    instance-of v7, v0, Landroid/widget/ScrollView;

    if-eqz v7, :cond_c

    invoke-static {v12}, Le/e/a/VideoTabInlineController248;->infoGlassButton35(Landroid/app/Activity;)Landroid/widget/Button;

    move-result-object v7

    goto :goto_7

    :cond_c
    move-object v7, v8

    .line 951
    :goto_7
    if-nez v1, :cond_d

    move-object v7, v8

    :cond_d
    invoke-static {v3, v7, v2}, Le/e/a/UiDialogs;->glassInfoRaise37(Landroid/view/View;Landroid/widget/Button;I)I

    move-result v7

    .line 952
    if-eqz v1, :cond_f

    instance-of v1, v0, Landroid/widget/ScrollView;

    if-eqz v1, :cond_f

    .line 953
    if-lez v7, :cond_e

    add-int/2addr v15, v7

    goto :goto_8

    .line 954
    :cond_e
    move-object v0, v8

    .line 956
    :cond_f
    :goto_8
    const/4 v1, 0x3

    if-eqz v10, :cond_10

    if-ne v10, v0, :cond_10

    if-eqz v6, :cond_10

    .line 957
    aget v7, v6, v1

    if-ne v7, v14, :cond_10

    aget v7, v6, v11

    if-ne v7, v15, :cond_10

    .line 958
    invoke-virtual {v0}, Landroid/view/ViewGroup;->getPaddingTop()I

    move-result v7

    aget v12, v6, v9

    add-int/2addr v12, v14

    if-ne v7, v12, :cond_10

    invoke-virtual {v0}, Landroid/view/ViewGroup;->getPaddingBottom()I

    move-result v7

    aget v12, v6, v16

    add-int/2addr v12, v15

    if-ne v7, v12, :cond_10

    .line 959
    invoke-virtual {v0}, Landroid/view/ViewGroup;->getClipToPadding()Z

    move-result v7

    if-nez v7, :cond_10

    return v9

    .line 960
    :cond_10
    if-eqz v10, :cond_12

    if-eqz v6, :cond_12

    .line 961
    invoke-virtual {v10}, Landroid/view/ViewGroup;->getPaddingTop()I

    move-result v7

    aget v12, v6, v9

    aget v1, v6, v1

    add-int/2addr v12, v1

    if-ne v7, v12, :cond_12

    .line 962
    invoke-virtual {v10}, Landroid/view/ViewGroup;->getPaddingBottom()I

    move-result v1

    aget v7, v6, v16

    aget v11, v6, v11

    add-int/2addr v7, v11

    if-ne v1, v7, :cond_12

    .line 963
    aget v1, v6, v9

    aget v7, v6, v16

    invoke-static {v10, v1, v7}, Le/e/a/UiDialogs;->glassListPadding33(Landroid/view/ViewGroup;II)V

    .line 964
    aget v1, v6, v13

    if-eqz v1, :cond_11

    move/from16 v1, v16

    goto :goto_9

    :cond_11
    move v1, v9

    :goto_9
    invoke-virtual {v10, v1}, Landroid/view/ViewGroup;->setClipToPadding(Z)V

    .line 967
    :cond_12
    if-eqz v5, :cond_13

    invoke-virtual {v3, v4, v8}, Landroid/view/View;->setTag(ILjava/lang/Object;)V

    .line 968
    :cond_13
    if-eqz v0, :cond_15

    invoke-virtual {v0}, Landroid/view/ViewGroup;->getHeight()I

    move-result v1

    div-int/2addr v1, v13

    if-ge v2, v1, :cond_15

    .line 969
    invoke-virtual {v0}, Landroid/view/ViewGroup;->getPaddingTop()I

    move-result v1

    invoke-virtual {v0}, Landroid/view/ViewGroup;->getPaddingBottom()I

    move-result v5

    invoke-virtual {v0}, Landroid/view/ViewGroup;->getClipToPadding()Z

    move-result v6

    if-eqz v6, :cond_14

    move/from16 v7, v16

    goto :goto_a

    :cond_14
    move v7, v9

    .line 970
    :goto_a
    add-int v6, v1, v14

    add-int v8, v5, v15

    invoke-static {v0, v6, v8}, Le/e/a/UiDialogs;->glassListPadding33(Landroid/view/ViewGroup;II)V

    .line 971
    invoke-virtual {v0, v9}, Landroid/view/ViewGroup;->setClipToPadding(Z)V

    .line 972
    new-instance v6, Ljava/lang/ref/WeakReference;

    invoke-direct {v6, v0}, Ljava/lang/ref/WeakReference;-><init>(Ljava/lang/Object;)V

    filled-new-array {v1, v5, v7, v14, v15}, [I

    move-result-object v0

    filled-new-array {v6, v0}, [Ljava/lang/Object;

    move-result-object v0

    invoke-virtual {v3, v4, v0}, Landroid/view/View;->setTag(ILjava/lang/Object;)V
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_1
    .catch Ljava/lang/LinkageError; {:try_start_0 .. :try_end_0} :catch_0

    .line 973
    return v9

    .line 968
    :cond_15
    return v2

    .line 974
    :catch_0
    move-exception v0

    goto :goto_b

    :catch_1
    move-exception v0

    :goto_b
    return v2
.end method

.method public static glassTabSelection36(Landroid/content/Context;I)I
    .registers 2

    .line 1042
    invoke-static {p0}, Le/e/a/UiDialogs;->owner(Landroid/content/Context;)Landroid/content/Context;

    move-result-object p0

    invoke-static {p0}, Le/e/a/UiDialogs;->glassEnabled17(Landroid/content/Context;)Z

    move-result p0

    if-nez p0, :cond_0

    return p1

    .line 1043
    :cond_0
    const p0, 0xffffff

    and-int/2addr p1, p0

    const/high16 p0, 0x48000000    # 131072.0f

    or-int/2addr p1, p0

    return p1
.end method

.method private static glassTint20(ZZ)I
    .registers 2

    .line 227
    if-eqz p1, :cond_1

    if-eqz p0, :cond_0

    const/16 p0, 0xa4

    goto :goto_0

    :cond_0
    const/16 p0, 0xb2

    goto :goto_0

    :cond_1
    if-eqz p0, :cond_2

    const/16 p0, 0xc6

    goto :goto_0

    :cond_2
    const/16 p0, 0xd1

    :goto_0
    return p0
.end method

.method private static glassTint23(ZI)I
    .registers 5

    .line 283
    const/4 v0, 0x0

    invoke-static {p0, v0}, Le/e/a/UiDialogs;->glassTint20(ZZ)I

    move-result v1

    .line 284
    const/4 v2, 0x1

    invoke-static {p0, v2}, Le/e/a/UiDialogs;->glassTint20(ZZ)I

    move-result p0

    sub-int p0, v1, p0

    const/16 v2, 0x64

    invoke-static {v2, p1}, Ljava/lang/Math;->min(II)I

    move-result p1

    invoke-static {v0, p1}, Ljava/lang/Math;->max(II)I

    move-result p1

    mul-int p0, p0, p1

    div-int/2addr p0, v2

    sub-int/2addr v1, p0

    return v1
.end method

.method private static glassTrack257(Landroid/app/Dialog;)V
    .registers 8

    if-eqz p0, :cond_6

    invoke-virtual {p0}, Landroid/app/Dialog;->isShowing()Z

    move-result v0

    if-eqz v0, :cond_6

    invoke-virtual {p0}, Landroid/app/Dialog;->getWindow()Landroid/view/Window;

    move-result-object v0

    if-eqz v0, :cond_6

    invoke-virtual {v0}, Landroid/view/Window;->isFloating()Z

    move-result v1

    if-eqz v1, :cond_6

    invoke-virtual {p0}, Landroid/app/Dialog;->getContext()Landroid/content/Context;

    move-result-object v1

    invoke-static {v1}, Le/e/a/UiDialogs;->owner(Landroid/content/Context;)Landroid/content/Context;

    move-result-object v1

    instance-of v2, v1, Landroid/app/Activity;

    if-eqz v2, :cond_6

    invoke-static {v1}, Le/e/a/UiDialogs;->glassEnabled17(Landroid/content/Context;)Z

    move-result v1

    if-eqz v1, :cond_6

    sget-object v1, Le/e/a/UiDialogs;->glassStack257:Ljava/util/ArrayList;

    if-nez v1, :cond_0

    new-instance v1, Ljava/util/ArrayList;

    invoke-direct {v1}, Ljava/util/ArrayList;-><init>()V

    sput-object v1, Le/e/a/UiDialogs;->glassStack257:Ljava/util/ArrayList;

    :cond_0
    invoke-virtual {v1}, Ljava/util/ArrayList;->size()I

    move-result v2

    add-int/lit8 v2, v2, -0x1

    const/4 v3, 0x0

    :goto_0
    if-ltz v2, :cond_3

    invoke-virtual {v1, v2}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    move-result-object v4

    check-cast v4, Ljava/lang/ref/WeakReference;

    invoke-virtual {v4}, Ljava/lang/ref/WeakReference;->get()Ljava/lang/Object;

    move-result-object v4

    check-cast v4, Landroid/app/Dialog;

    if-eqz v4, :cond_1

    invoke-virtual {v4}, Landroid/app/Dialog;->isShowing()Z

    move-result v5

    if-eqz v5, :cond_1

    if-ne v4, p0, :cond_2

    const/4 v3, 0x1

    goto :goto_1

    :cond_1
    invoke-virtual {v1, v2}, Ljava/util/ArrayList;->remove(I)Ljava/lang/Object;

    :cond_2
    :goto_1
    add-int/lit8 v2, v2, -0x1

    goto :goto_0

    :cond_3
    if-nez v3, :cond_5

    invoke-virtual {v1}, Ljava/util/ArrayList;->size()I

    move-result v2

    const/16 v3, 0x10

    if-lt v2, v3, :cond_4

    const/4 v3, 0x0

    invoke-virtual {v1, v3}, Ljava/util/ArrayList;->remove(I)Ljava/lang/Object;

    :cond_4
    new-instance v2, Ljava/lang/ref/WeakReference;

    invoke-direct {v2, p0}, Ljava/lang/ref/WeakReference;-><init>(Ljava/lang/Object;)V

    invoke-virtual {v1, v2}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    :cond_5
    invoke-virtual {v0}, Landroid/view/Window;->getDecorView()Landroid/view/View;

    move-result-object v1

    const v2, 0x7e024871

    invoke-virtual {v1, v2}, Landroid/view/View;->getTag(I)Ljava/lang/Object;

    move-result-object v3

    if-nez v3, :cond_6

    new-instance v3, Ljava/lang/ref/WeakReference;

    invoke-direct {v3, v0}, Ljava/lang/ref/WeakReference;-><init>(Ljava/lang/Object;)V

    invoke-virtual {v1, v2, v3}, Landroid/view/View;->setTag(ILjava/lang/Object;)V

    :cond_6
    return-void
.end method

.method private static glassUnderlines34(Landroid/view/View;Z)V
    .registers 15

    .line 856
    instance-of v0, p0, Landroid/widget/LinearLayout;

    if-nez v0, :cond_0

    return-void

    .line 857
    :cond_0
    move-object v0, p0

    check-cast v0, Landroid/widget/LinearLayout;

    const/4 v1, 0x0

    invoke-virtual {v0, v1}, Landroid/widget/LinearLayout;->getChildAt(I)Landroid/view/View;

    move-result-object v0

    .line 858
    instance-of v2, v0, Landroid/widget/HorizontalScrollView;

    if-nez v2, :cond_1

    return-void

    .line 859
    :cond_1
    check-cast v0, Landroid/widget/HorizontalScrollView;

    invoke-virtual {v0, v1}, Landroid/widget/HorizontalScrollView;->getChildAt(I)Landroid/view/View;

    move-result-object v0

    .line 860
    instance-of v2, v0, Landroid/widget/LinearLayout;

    if-nez v2, :cond_2

    return-void

    .line 861
    :cond_2
    check-cast v0, Landroid/widget/LinearLayout;

    .line 862
    invoke-virtual {v0}, Landroid/widget/LinearLayout;->getChildCount()I

    move-result v2

    .line 863
    if-eqz p1, :cond_3

    invoke-virtual {p0}, Landroid/view/View;->getContext()Landroid/content/Context;

    move-result-object p0

    const/4 v3, 0x4

    invoke-static {p0, v3}, Le/e/a/PanelUi;->dp(Landroid/content/Context;I)I

    move-result p0

    goto :goto_0

    :cond_3
    move p0, v1

    .line 864
    :goto_0
    const v3, 0x7e024856

    invoke-virtual {v0, v3}, Landroid/widget/LinearLayout;->getTag(I)Ljava/lang/Object;

    move-result-object v4

    .line 865
    instance-of v5, v4, [I

    const/4 v6, 0x1

    if-eqz v5, :cond_4

    .line 866
    check-cast v4, [I

    .line 867
    aget v5, v4, v1

    if-ne v5, v2, :cond_5

    aget v4, v4, v6

    if-ne v4, p0, :cond_5

    return-void

    .line 868
    :cond_4
    if-nez p1, :cond_5

    return-void

    .line 869
    :cond_5
    move v4, v1

    :goto_1
    const/4 v5, 0x2

    const/4 v7, 0x0

    if-lt v4, v2, :cond_7

    .line 883
    if-eqz p1, :cond_6

    new-array v7, v5, [I

    aput v2, v7, v1

    aput p0, v7, v6

    :cond_6
    invoke-virtual {v0, v3, v7}, Landroid/widget/LinearLayout;->setTag(ILjava/lang/Object;)V

    .line 884
    return-void

    .line 870
    :cond_7
    invoke-virtual {v0, v4}, Landroid/widget/LinearLayout;->getChildAt(I)Landroid/view/View;

    move-result-object v8

    const-string v9, "tab-underline"

    invoke-virtual {v8, v9}, Landroid/view/View;->findViewWithTag(Ljava/lang/Object;)Landroid/view/View;

    move-result-object v8

    .line 871
    if-nez v8, :cond_8

    goto :goto_3

    .line 872
    :cond_8
    nop

    .line 873
    const v9, 0x7e024857

    invoke-virtual {v8, v9}, Landroid/view/View;->getTag(I)Ljava/lang/Object;

    move-result-object v10

    .line 874
    invoke-virtual {v8}, Landroid/view/View;->getTranslationY()F

    move-result v11

    .line 875
    instance-of v12, v10, [F

    if-eqz v12, :cond_9

    .line 876
    check-cast v10, [F

    .line 877
    aget v12, v10, v6

    cmpl-float v12, v11, v12

    if-nez v12, :cond_9

    aget v10, v10, v1

    goto :goto_2

    .line 879
    :cond_9
    move v10, v11

    :goto_2
    int-to-float v12, p0

    sub-float v12, v10, v12

    .line 880
    cmpl-float v11, v12, v11

    if-eqz v11, :cond_a

    invoke-virtual {v8, v12}, Landroid/view/View;->setTranslationY(F)V

    .line 881
    :cond_a
    if-eqz p1, :cond_b

    new-array v7, v5, [F

    aput v10, v7, v1

    aput v12, v7, v6

    :cond_b
    invoke-virtual {v8, v9, v7}, Landroid/view/View;->setTag(ILjava/lang/Object;)V

    .line 869
    :goto_3
    add-int/lit8 v4, v4, 0x1

    goto :goto_1
.end method

.method private static glassVisibleList25(Landroid/view/View;I[ILandroid/graphics/Rect;)Landroid/view/View;
    .registers 8

    .line 301
    const/16 v0, 0x18

    const/4 v1, 0x0

    if-gt p1, v0, :cond_6

    const/4 v0, 0x0

    aget v2, p2, v0

    add-int/lit8 v2, v2, -0x1

    aput v2, p2, v0

    if-ltz v2, :cond_6

    invoke-virtual {p0}, Landroid/view/View;->isShown()Z

    move-result v2

    if-eqz v2, :cond_6

    invoke-virtual {p0}, Landroid/view/View;->getAlpha()F

    move-result v2

    const/4 v3, 0x0

    cmpg-float v2, v2, v3

    if-lez v2, :cond_6

    .line 302
    invoke-virtual {p0, p3}, Landroid/view/View;->getGlobalVisibleRect(Landroid/graphics/Rect;)Z

    move-result v2

    if-nez v2, :cond_0

    goto :goto_3

    .line 303
    :cond_0
    instance-of v2, p0, Landroid/widget/ListView;

    if-eqz v2, :cond_2

    .line 304
    invoke-virtual {p0}, Landroid/view/View;->getId()I

    move-result v2

    const v3, 0x7f0800e5

    if-eq v2, v3, :cond_1

    invoke-virtual {p0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    move-result-object v2

    invoke-virtual {v2}, Ljava/lang/Class;->getName()Ljava/lang/String;

    move-result-object v2

    const-string v3, "com.sauzask.nicoid.NicoidListView"

    invoke-virtual {v3, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v2

    if-nez v2, :cond_1

    goto :goto_0

    .line 305
    :cond_1
    const/16 v2, 0x226

    filled-new-array {v2}, [I

    move-result-object v2

    invoke-static {p0, v0, v2}, Le/e/a/UiDialogs;->glassStatic24(Landroid/view/View;I[I)Z

    move-result v0

    if-eqz v0, :cond_2

    return-object p0

    .line 306
    :cond_2
    :goto_0
    instance-of v0, p0, Landroid/view/ViewGroup;

    if-eqz v0, :cond_5

    .line 307
    check-cast p0, Landroid/view/ViewGroup;

    .line 308
    invoke-virtual {p0}, Landroid/view/ViewGroup;->getChildCount()I

    move-result v0

    add-int/lit8 v0, v0, -0x1

    :goto_1
    if-gez v0, :cond_3

    goto :goto_2

    .line 309
    :cond_3
    invoke-virtual {p0, v0}, Landroid/view/ViewGroup;->getChildAt(I)Landroid/view/View;

    move-result-object v2

    add-int/lit8 v3, p1, 0x1

    invoke-static {v2, v3, p2, p3}, Le/e/a/UiDialogs;->glassVisibleList25(Landroid/view/View;I[ILandroid/graphics/Rect;)Landroid/view/View;

    move-result-object v2

    .line 310
    if-eqz v2, :cond_4

    return-object v2

    .line 308
    :cond_4
    add-int/lit8 v0, v0, -0x1

    goto :goto_1

    .line 313
    :cond_5
    :goto_2
    return-object v1

    .line 302
    :cond_6
    :goto_3
    return-object v1
.end method

.method private static inputs(Landroid/view/View;IZ)V
    .registers 10
    .param p0, "v"    # Landroid/view/View;
    .param p1, "accent"    # I
    .param p2, "dark"    # Z

    .line 70
    invoke-static {p0}, Le/e/a/UiDialogs;->preserveColors(Landroid/view/View;)Z

    move-result v0

    if-eqz v0, :cond_0

    return-void

    :cond_0
    instance-of v0, p0, Landroid/widget/AbsListView;

    if-eqz v0, :cond_1

    .line 71
    move-object v0, p0

    check-cast v0, Landroid/widget/AbsListView;

    .local v0, "list":Landroid/widget/AbsListView;
    invoke-virtual {p0}, Landroid/view/View;->getContext()Landroid/content/Context;

    move-result-object v1

    invoke-static {v1}, Le/e/a/UiDialogs;->owner(Landroid/content/Context;)Landroid/content/Context;

    move-result-object v1

    invoke-static {v1}, Le/e/a/UiDialogs;->surface(Landroid/content/Context;)I

    move-result v1

    invoke-virtual {v0, v1}, Landroid/widget/AbsListView;->setBackgroundColor(I)V

    .line 72
    new-instance v1, Le/e/a/UiDialogs$1;

    invoke-direct {v1, p1, p2}, Le/e/a/UiDialogs$1;-><init>(IZ)V

    .line 73
    .local v1, "listener":Landroid/widget/AbsListView$OnScrollListener;
    invoke-virtual {v0, v1}, Landroid/widget/AbsListView;->setOnScrollListener(Landroid/widget/AbsListView$OnScrollListener;)V

    new-instance v2, Le/e/a/UiDialogs$0;

    invoke-direct {v2, v1, v0}, Le/e/a/UiDialogs$0;-><init>(Landroid/widget/AbsListView$OnScrollListener;Landroid/widget/AbsListView;)V

    invoke-virtual {v0, v2}, Landroid/widget/AbsListView;->post(Ljava/lang/Runnable;)Z

    .line 75
    .end local v0    # "list":Landroid/widget/AbsListView;
    .end local v1    # "listener":Landroid/widget/AbsListView$OnScrollListener;
    :cond_1
    instance-of v0, p0, Landroid/widget/TextView;

    const v1, -0x111112

    const v2, -0xdfdedc

    if-eqz v0, :cond_4

    const-string v0, "nicoid_duration"

    invoke-virtual {p0}, Landroid/view/View;->getTag()Ljava/lang/Object;

    move-result-object v3

    invoke-virtual {v0, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v0

    if-nez v0, :cond_4

    move-object v0, p0

    check-cast v0, Landroid/widget/TextView;

    instance-of v3, p0, Landroid/widget/Button;

    if-eqz v3, :cond_2

    instance-of v3, p0, Landroid/widget/CompoundButton;

    if-nez v3, :cond_2

    const-string v3, "nicoid-range-control"

    invoke-virtual {p0}, Landroid/view/View;->getTag()Ljava/lang/Object;

    move-result-object v4

    invoke-virtual {v3, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v3

    if-nez v3, :cond_2

    move v3, p1

    goto :goto_0

    :cond_2
    if-eqz p2, :cond_3

    const v3, -0x111112

    goto :goto_0

    :cond_3
    const v3, -0xdfdedc

    :goto_0
    invoke-virtual {v0, v3}, Landroid/widget/TextView;->setTextColor(I)V

    .line 76
    :cond_4
    const-string v0, ""

    .local v0, "name":Ljava/lang/String;
    :try_start_0
    invoke-virtual {p0}, Landroid/view/View;->getId()I

    move-result v3

    const/4 v4, -0x1

    if-eq v3, v4, :cond_5

    invoke-virtual {p0}, Landroid/view/View;->getResources()Landroid/content/res/Resources;

    move-result-object v3

    invoke-virtual {p0}, Landroid/view/View;->getId()I

    move-result v4

    invoke-static {v3, v4}, Le/e/a/ResourceNames110;->entry(Landroid/content/res/Resources;I)Ljava/lang/String;

    move-result-object v3
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    move-object v0, v3

    .end local v0    # "name":Ljava/lang/String;
    .local v3, "name":Ljava/lang/String;
    goto :goto_1

    .end local v3    # "name":Ljava/lang/String;
    .restart local v0    # "name":Ljava/lang/String;
    :catch_0
    move-exception v3

    .line 78
    :cond_5
    :goto_1
    const-string v3, "mainlay"

    invoke-virtual {v0, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v3

    const/4 v4, 0x0

    if-eqz v3, :cond_6

    instance-of v3, p0, Landroid/widget/LinearLayout;

    if-eqz v3, :cond_6

    .line 79
    move-object v3, p0

    check-cast v3, Landroid/widget/LinearLayout;

    .line 80
    .local v3, "form":Landroid/widget/LinearLayout;
    invoke-virtual {v3}, Landroid/widget/LinearLayout;->getChildCount()I

    move-result v5

    const/4 v6, 0x2

    if-ne v5, v6, :cond_6

    invoke-virtual {v3, v4}, Landroid/widget/LinearLayout;->getChildAt(I)Landroid/view/View;

    move-result-object v5

    instance-of v5, v5, Landroid/widget/Spinner;

    if-eqz v5, :cond_6

    const/4 v5, 0x1

    invoke-virtual {v3, v5}, Landroid/widget/LinearLayout;->getChildAt(I)Landroid/view/View;

    move-result-object v5

    instance-of v5, v5, Landroid/widget/EditText;

    if-eqz v5, :cond_6

    .line 81
    invoke-static {v3}, Le/e/a/UiDialogs;->insetContent(Landroid/view/View;)V

    invoke-static {v3}, Le/e/a/DialogInputs;->pad(Landroid/view/View;)V

    .line 84
    .end local v3    # "form":Landroid/widget/LinearLayout;
    :cond_6
    const-string v3, "parentPanel"

    invoke-virtual {v0, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v3

    if-nez v3, :cond_7

    const-string v3, "topPanel"

    invoke-virtual {v0, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v3

    if-nez v3, :cond_7

    const-string v3, "contentPanel"

    invoke-virtual {v0, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v3

    if-nez v3, :cond_7

    const-string v3, "buttonPanel"

    invoke-virtual {v0, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v3

    if-nez v3, :cond_7

    const-string v3, "customPanel"

    invoke-virtual {v0, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v3

    if-eqz v3, :cond_8

    :cond_7
    invoke-virtual {p0, v4}, Landroid/view/View;->setBackgroundColor(I)V

    .line 85
    :cond_8
    instance-of v3, p0, Landroid/widget/Spinner;

    if-eqz v3, :cond_9

    move-object v3, p0

    check-cast v3, Landroid/widget/Spinner;

    invoke-static {v3}, Le/e/a/ThemeChoice;->spinner(Landroid/widget/Spinner;)V

    .line 86
    :cond_9
    invoke-static {p0}, Le/e/a/ThemeChoice;->controlsOne(Landroid/view/View;)V

    .line 87
    instance-of v3, p0, Landroid/widget/EditText;

    if-eqz v3, :cond_d

    .line 88
    move-object v3, p0

    check-cast v3, Landroid/widget/EditText;

    .local v3, "e":Landroid/widget/EditText;
    if-eqz p2, :cond_a

    goto :goto_2

    :cond_a
    const v1, -0xdfdedc

    :goto_2
    invoke-virtual {v3, v1}, Landroid/widget/EditText;->setTextColor(I)V

    if-eqz p2, :cond_b

    const v1, -0x48453d

    goto :goto_3

    :cond_b
    const v1, -0x99958d

    :goto_3
    invoke-virtual {v3, v1}, Landroid/widget/EditText;->setHintTextColor(I)V

    const-string v1, "nicoid-managed-input"

    invoke-virtual {p0}, Landroid/view/View;->getTag()Ljava/lang/Object;

    move-result-object v2

    invoke-virtual {v1, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v1

    if-nez v1, :cond_c

    invoke-static {v3}, Le/e/a/UiControls194;->apply(Landroid/view/View;)V

    .line 89
    :cond_c
    sget v1, Landroid/os/Build$VERSION;->SDK_INT:I

    const/16 v2, 0x1d

    if-lt v1, v2, :cond_d

    .line 90
    invoke-virtual {v3}, Landroid/widget/EditText;->getTextCursorDrawable()Landroid/graphics/drawable/Drawable;

    move-result-object v1

    .local v1, "cursor":Landroid/graphics/drawable/Drawable;
    if-eqz v1, :cond_d

    invoke-virtual {v1}, Landroid/graphics/drawable/Drawable;->mutate()Landroid/graphics/drawable/Drawable;

    move-result-object v1

    invoke-virtual {v1, p1}, Landroid/graphics/drawable/Drawable;->setTint(I)V

    invoke-virtual {v3, v1}, Landroid/widget/EditText;->setTextCursorDrawable(Landroid/graphics/drawable/Drawable;)V

    .line 93
    .end local v1    # "cursor":Landroid/graphics/drawable/Drawable;
    .end local v3    # "e":Landroid/widget/EditText;
    :cond_d
    instance-of v1, p0, Landroid/view/ViewGroup;

    if-eqz v1, :cond_e

    move-object v1, p0

    check-cast v1, Landroid/view/ViewGroup;

    .local v1, "g":Landroid/view/ViewGroup;
    const/4 v2, 0x0

    .local v2, "n":I
    :goto_4
    invoke-virtual {v1}, Landroid/view/ViewGroup;->getChildCount()I

    move-result v3

    if-ge v2, v3, :cond_e

    invoke-virtual {v1, v2}, Landroid/view/ViewGroup;->getChildAt(I)Landroid/view/View;

    move-result-object v3

    invoke-static {v3, p1, p2}, Le/e/a/UiDialogs;->inputs(Landroid/view/View;IZ)V

    add-int/lit8 v2, v2, 0x1

    goto :goto_4

    .line 94
    .end local v1    # "g":Landroid/view/ViewGroup;
    .end local v2    # "n":I
    :cond_e
    return-void
.end method

.method public static insetContent(Landroid/view/View;)V
    .registers 7
    .param p0, "content"    # Landroid/view/View;

    .line 33
    invoke-virtual {p0}, Landroid/view/View;->getContext()Landroid/content/Context;

    move-result-object v0

    const/16 v1, 0x14

    invoke-static {v0, v1}, Le/e/a/PanelUi;->dp(Landroid/content/Context;I)I

    move-result v0

    .local v0, "horizontal":I
    invoke-virtual {p0}, Landroid/view/View;->getContext()Landroid/content/Context;

    move-result-object v1

    const/16 v2, 0xc

    invoke-static {v1, v2}, Le/e/a/PanelUi;->dp(Landroid/content/Context;I)I

    move-result v1

    .line 34
    .local v1, "vertical":I
    invoke-virtual {p0}, Landroid/view/View;->getPaddingLeft()I

    move-result v2

    invoke-static {v0, v2}, Ljava/lang/Math;->max(II)I

    move-result v2

    invoke-virtual {p0}, Landroid/view/View;->getPaddingTop()I

    move-result v3

    invoke-static {v1, v3}, Ljava/lang/Math;->max(II)I

    move-result v3

    invoke-virtual {p0}, Landroid/view/View;->getPaddingRight()I

    move-result v4

    invoke-static {v0, v4}, Ljava/lang/Math;->max(II)I

    move-result v4

    invoke-virtual {p0}, Landroid/view/View;->getPaddingBottom()I

    move-result v5

    invoke-static {v1, v5}, Ljava/lang/Math;->max(II)I

    move-result v5

    invoke-virtual {p0, v2, v3, v4, v5}, Landroid/view/View;->setPadding(IIII)V

    .line 35
    return-void
.end method

.method static synthetic lambda$inputs$0(Landroid/widget/AbsListView$OnScrollListener;Landroid/widget/AbsListView;)V
    .registers 5
    .param p0, "listener"    # Landroid/widget/AbsListView$OnScrollListener;
    .param p1, "list"    # Landroid/widget/AbsListView;

    .line 73
    invoke-virtual {p1}, Landroid/widget/AbsListView;->getChildCount()I

    move-result v0

    invoke-virtual {p1}, Landroid/widget/AbsListView;->getCount()I

    move-result v1

    const/4 v2, 0x0

    invoke-interface {p0, p1, v2, v0, v1}, Landroid/widget/AbsListView$OnScrollListener;->onScroll(Landroid/widget/AbsListView;III)V

    return-void
.end method

.method static owner(Landroid/content/Context;)Landroid/content/Context;
    .registers 3
    .param p0, "context"    # Landroid/content/Context;

    .line 15
    const/4 v0, 0x0

    .local v0, "n":I
    :goto_0
    const/16 v1, 0xc

    if-ge v0, v1, :cond_1

    instance-of v1, p0, Landroid/content/ContextWrapper;

    if-eqz v1, :cond_1

    instance-of v1, p0, Landroid/app/Activity;

    if-nez v1, :cond_1

    .line 16
    move-object v1, p0

    check-cast v1, Landroid/content/ContextWrapper;

    invoke-virtual {v1}, Landroid/content/ContextWrapper;->getBaseContext()Landroid/content/Context;

    move-result-object v1

    .line 17
    .local v1, "base":Landroid/content/Context;
    if-eqz v1, :cond_1

    if-ne v1, p0, :cond_0

    goto :goto_1

    .line 18
    :cond_0
    move-object p0, v1

    .line 15
    .end local v1    # "base":Landroid/content/Context;
    add-int/lit8 v0, v0, 0x1

    goto :goto_0

    .line 20
    .end local v0    # "n":I
    :cond_1
    :goto_1
    return-object p0
.end method

.method static preserveColors(Landroid/view/View;)Z
    .registers 3

    if-eqz p0, :cond_1

    invoke-virtual {p0}, Landroid/view/View;->getTag()Ljava/lang/Object;

    move-result-object v0

    const-string v1, "nicoid-placement-preview"

    invoke-virtual {v1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v1

    if-nez v1, :cond_0

    const-string v1, "nicoid-dialog-action"

    invoke-virtual {v1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v1

    return v1

    :cond_0
    const/4 v1, 0x1

    return v1

    :cond_1
    const/4 v1, 0x0

    return v1
.end method

.method public static primaryAccent(Landroid/content/Context;)I
    .registers 3

    invoke-static {p0}, Le/e/a/UiDialogs;->accent(Landroid/content/Context;)I

    move-result v0

    invoke-static {p0}, Le/e/a/ThemeChoice;->isNight(Landroid/content/Context;)Z

    move-result v1

    invoke-static {v0, v1}, Le/e/a/DialogColors;->primaryFill(IZ)I

    move-result v0

    return v0
.end method

.method static releaseGlassCornerAmbient253(Landroid/view/View;Le/e/a/AmbientCard217$Panel;)V
    .registers 7

    invoke-virtual {p0}, Landroid/view/View;->getBackground()Landroid/graphics/drawable/Drawable;

    move-result-object v0

    instance-of v1, v0, Le/e/a/AmbientCard217$Card;

    if-eqz v1, :cond_0

    check-cast v0, Le/e/a/AmbientCard217$Card;

    iget-boolean v1, v0, Le/e/a/AmbientCard217$Card;->tabUnderlay253:Z

    if-eqz v1, :cond_0

    iget-object v1, v0, Le/e/a/AmbientCard217$Card;->panel:Le/e/a/AmbientCard217$Panel;

    if-ne v1, p1, :cond_0

    const v1, 0x7e02484e

    invoke-virtual {p0, v1}, Landroid/view/View;->getTag(I)Ljava/lang/Object;

    move-result-object v2

    instance-of v1, v2, [Ljava/lang/Object;

    if-eqz v1, :cond_0

    check-cast v2, [Ljava/lang/Object;

    const/4 v3, 0x1

    aget-object v1, v2, v3

    if-ne v1, v0, :cond_0

    iget-object v4, v0, Le/e/a/AmbientCard217$Card;->base:Landroid/graphics/drawable/Drawable;

    invoke-static {p0, v4}, Le/e/a/UiDialogs;->glassSetView24(Landroid/view/View;Landroid/graphics/drawable/Drawable;)V

    aput-object v4, v2, v3

    :cond_0
    return-void
.end method

.method private static ripple233(Landroid/content/Context;Landroid/graphics/drawable/Drawable;Landroid/content/res/ColorStateList;)Landroid/graphics/drawable/RippleDrawable;
    .registers 6

    const/4 v0, 0x0

    instance-of v1, p1, Landroid/graphics/drawable/InsetDrawable;

    if-eqz v1, :cond_0

    invoke-static {p0}, Le/e/a/UiDialogs;->primaryAccent(Landroid/content/Context;)I

    move-result v1

    invoke-static {v1}, Le/e/a/DialogColors;->onAccent(I)I

    move-result v1

    goto :goto_0

    :cond_0
    instance-of v1, p1, Landroid/graphics/drawable/ColorDrawable;

    if-eqz v1, :cond_1

    move-object v1, p1

    check-cast v1, Landroid/graphics/drawable/ColorDrawable;

    invoke-virtual {v1}, Landroid/graphics/drawable/ColorDrawable;->getColor()I

    move-result v1

    ushr-int/lit8 v1, v1, 0x18

    if-nez v1, :cond_1

    const/4 v1, -0x1

    const/16 v2, 0x16

    invoke-static {p0, v1, v2}, Le/e/a/PanelUi;->round(Landroid/content/Context;II)Landroid/graphics/drawable/GradientDrawable;

    move-result-object v0

    invoke-static {p0}, Le/e/a/UiDialogs;->actionTextAccent(Landroid/content/Context;)I

    move-result v1

    :goto_0
    const v2, 0xffffff

    and-int/2addr v1, v2

    const/high16 v2, 0x33000000

    or-int/2addr v1, v2

    invoke-static {v1}, Landroid/content/res/ColorStateList;->valueOf(I)Landroid/content/res/ColorStateList;

    move-result-object p2

    :cond_1
    new-instance v1, Landroid/graphics/drawable/RippleDrawable;

    invoke-direct {v1, p2, p1, v0}, Landroid/graphics/drawable/RippleDrawable;-><init>(Landroid/content/res/ColorStateList;Landroid/graphics/drawable/Drawable;Landroid/graphics/drawable/Drawable;)V

    return-object v1
.end method

.method public static secondaryButton(Landroid/widget/Button;)V
    .registers 1

    invoke-static {p0}, Le/e/a/UiDialogs;->secondaryButton233Base(Landroid/widget/Button;)V

    invoke-static {p0}, Le/e/a/FlatUi191;->button233(Landroid/widget/Button;)V

    return-void
.end method

.method private static secondaryButton233Base(Landroid/widget/Button;)V
    .registers 15
    .param p0, "button"    # Landroid/widget/Button;

    .line 37
    invoke-virtual {p0}, Landroid/widget/Button;->getContext()Landroid/content/Context;

    move-result-object v0

    .local v0, "c":Landroid/content/Context;
    invoke-static {v0}, Le/e/a/UiDialogs;->owner(Landroid/content/Context;)Landroid/content/Context;

    move-result-object v1

    invoke-static {v1}, Le/e/a/ThemeChoice;->isNight(Landroid/content/Context;)Z

    move-result v1

    .line 38
    .local v1, "dark":Z
    invoke-static {v0}, Le/e/a/UiDialogs;->surface(Landroid/content/Context;)I

    move-result v2

    invoke-static {v2, v1}, Le/e/a/DialogColors;->secondary(IZ)I

    move-result v2

    .line 39
    .local v2, "color":I
    new-instance v3, Landroid/graphics/drawable/GradientDrawable;

    invoke-direct {v3}, Landroid/graphics/drawable/GradientDrawable;-><init>()V

    move-object v5, v3

    .local v5, "background":Landroid/graphics/drawable/GradientDrawable;
    invoke-virtual {v5, v2}, Landroid/graphics/drawable/GradientDrawable;->setColor(I)V

    invoke-virtual {v0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    move-result-object v3

    invoke-virtual {v3}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    move-result-object v3

    iget v3, v3, Landroid/util/DisplayMetrics;->density:F

    const/high16 v4, 0x40000000    # 2.0f

    mul-float v3, v3, v4

    invoke-virtual {v5, v3}, Landroid/graphics/drawable/GradientDrawable;->setCornerRadius(F)V

    .line 40
    const-string v3, "nicoid-range-control"

    invoke-virtual {p0, v3}, Landroid/widget/Button;->setTag(Ljava/lang/Object;)V

    .line 41
    const/4 v3, 0x0

    invoke-virtual {p0, v3}, Landroid/widget/Button;->setBackgroundTintList(Landroid/content/res/ColorStateList;)V

    new-instance v10, Landroid/graphics/drawable/RippleDrawable;

    invoke-static {v0}, Le/e/a/UiDialogs;->accent(Landroid/content/Context;)I

    move-result v4

    const v6, 0xffffff

    and-int/2addr v4, v6

    const/high16 v6, 0x33000000

    or-int/2addr v4, v6

    invoke-static {v4}, Landroid/content/res/ColorStateList;->valueOf(I)Landroid/content/res/ColorStateList;

    move-result-object v11

    new-instance v4, Landroid/graphics/drawable/InsetDrawable;

    invoke-virtual {v0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    move-result-object v6

    invoke-virtual {v6}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    move-result-object v6

    iget v6, v6, Landroid/util/DisplayMetrics;->density:F

    const/high16 v7, 0x40400000    # 3.0f

    mul-float v6, v6, v7

    invoke-static {v6}, Ljava/lang/Math;->round(F)I

    move-result v6

    invoke-virtual {v0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    move-result-object v8

    invoke-virtual {v8}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    move-result-object v8

    iget v8, v8, Landroid/util/DisplayMetrics;->density:F

    const/high16 v9, 0x40800000    # 4.0f

    mul-float v8, v8, v9

    invoke-static {v8}, Ljava/lang/Math;->round(F)I

    move-result v8

    invoke-virtual {v0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    move-result-object v12

    invoke-virtual {v12}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    move-result-object v12

    iget v12, v12, Landroid/util/DisplayMetrics;->density:F

    mul-float v12, v12, v7

    invoke-static {v12}, Ljava/lang/Math;->round(F)I

    move-result v7

    invoke-virtual {v0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    move-result-object v12

    invoke-virtual {v12}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    move-result-object v12

    iget v12, v12, Landroid/util/DisplayMetrics;->density:F

    mul-float v12, v12, v9

    invoke-static {v12}, Ljava/lang/Math;->round(F)I

    move-result v9

    move v13, v8

    move v8, v7

    move v7, v13

    invoke-direct/range {v4 .. v9}, Landroid/graphics/drawable/InsetDrawable;-><init>(Landroid/graphics/drawable/Drawable;IIII)V

    invoke-direct {v10, v11, v4, v3}, Landroid/graphics/drawable/RippleDrawable;-><init>(Landroid/content/res/ColorStateList;Landroid/graphics/drawable/Drawable;Landroid/graphics/drawable/Drawable;)V

    invoke-virtual {p0, v10}, Landroid/widget/Button;->setBackground(Landroid/graphics/drawable/Drawable;)V

    .line 42
    const/4 v3, 0x0

    invoke-virtual {p0, v3}, Landroid/widget/Button;->setElevation(F)V

    const/4 v3, 0x0

    invoke-virtual {p0, v3}, Landroid/widget/Button;->setAllCaps(Z)V

    if-eqz v1, :cond_0

    const v4, -0x111112

    goto :goto_0

    :cond_0
    const v4, -0xdfdedc

    :goto_0
    invoke-virtual {p0, v4}, Landroid/widget/Button;->setTextColor(I)V

    const/high16 v4, 0x41600000    # 14.0f

    invoke-virtual {p0, v4}, Landroid/widget/Button;->setTextSize(F)V

    .line 43
    invoke-virtual {v0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    move-result-object v4

    invoke-virtual {v4}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    move-result-object v4

    iget v4, v4, Landroid/util/DisplayMetrics;->density:F

    const/high16 v6, 0x41400000    # 12.0f

    mul-float v4, v4, v6

    invoke-static {v4}, Ljava/lang/Math;->round(F)I

    move-result v4

    .local v4, "pad":I
    invoke-virtual {v0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    move-result-object v6

    invoke-virtual {v6}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    move-result-object v6

    iget v6, v6, Landroid/util/DisplayMetrics;->density:F

    const/high16 v7, 0x41000000    # 8.0f

    mul-float v6, v6, v7

    invoke-static {v6}, Ljava/lang/Math;->round(F)I

    move-result v6

    .line 44
    .local v6, "vertical":I
    invoke-virtual {p0, v4, v6, v4, v6}, Landroid/widget/Button;->setPadding(IIII)V

    invoke-virtual {p0, v3}, Landroid/widget/Button;->setMinWidth(I)V

    invoke-virtual {p0, v3}, Landroid/widget/Button;->setMinimumWidth(I)V

    invoke-virtual {v0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    move-result-object v7

    invoke-virtual {v7}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    move-result-object v7

    iget v7, v7, Landroid/util/DisplayMetrics;->density:F

    const/high16 v8, 0x42400000    # 48.0f

    mul-float v7, v7, v8

    invoke-static {v7}, Ljava/lang/Math;->round(F)I

    move-result v7

    invoke-virtual {p0, v7}, Landroid/widget/Button;->setMinHeight(I)V

    invoke-virtual {v0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    move-result-object v7

    invoke-virtual {v7}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    move-result-object v7

    iget v7, v7, Landroid/util/DisplayMetrics;->density:F

    mul-float v7, v7, v8

    invoke-static {v7}, Ljava/lang/Math;->round(F)I

    move-result v7

    invoke-virtual {p0, v7}, Landroid/widget/Button;->setMinimumHeight(I)V

    const/16 v7, 0x11

    invoke-virtual {p0, v7}, Landroid/widget/Button;->setGravity(I)V

    const/4 v7, 0x1

    invoke-virtual {p0, v7}, Landroid/widget/Button;->setIncludeFontPadding(Z)V

    invoke-virtual {p0, v3}, Landroid/widget/Button;->setSingleLine(Z)V

    .line 45
    return-void
.end method

.method public static show(Landroid/app/AlertDialog;)V
    .registers 1
    .param p0, "dialog"    # Landroid/app/AlertDialog;

    .line 95
    invoke-virtual {p0}, Landroid/app/AlertDialog;->show()V

    invoke-static {p0}, Le/e/a/PlaybackSession;->styleDialog(Landroid/app/AlertDialog;)V

    invoke-static {p0}, Le/e/a/UiDialogs;->style(Landroid/app/AlertDialog;)V

    return-void
.end method

.method public static showBuilder(Landroid/app/AlertDialog$Builder;)Landroid/app/AlertDialog;
    .registers 2
    .param p0, "builder"    # Landroid/app/AlertDialog$Builder;

    .line 96
    invoke-virtual {p0}, Landroid/app/AlertDialog$Builder;->create()Landroid/app/AlertDialog;

    move-result-object v0

    .local v0, "d":Landroid/app/AlertDialog;
    invoke-static {v0}, Le/e/a/UiDialogs;->show(Landroid/app/AlertDialog;)V

    return-object v0
.end method

.method public static style(Landroid/app/AlertDialog;)V
    .registers 13
    .param p0, "dialog"    # Landroid/app/AlertDialog;

    invoke-static {p0}, Le/e/a/UiDialogs;->glassAlready18(Landroid/app/Dialog;)Z

    move-result v0

    if-eqz v0, :cond_0

    return-void

    :cond_0
    invoke-static {p0}, Le/e/a/PressFeedback;->dialog(Landroid/app/AlertDialog;)V

    .line 47
    invoke-virtual {p0}, Landroid/app/AlertDialog;->getWindow()Landroid/view/Window;

    move-result-object v0

    if-nez v0, :cond_1

    invoke-static {p0}, Le/e/a/CustomTheme119;->dialog(Landroid/app/AlertDialog;)V

    return-void

    .line 48
    :cond_1
    invoke-virtual {p0}, Landroid/app/AlertDialog;->getContext()Landroid/content/Context;

    move-result-object v0

    invoke-static {v0}, Le/e/a/UiDialogs;->owner(Landroid/content/Context;)Landroid/content/Context;

    move-result-object v0

    .local v0, "c":Landroid/content/Context;
    invoke-static {v0}, Le/e/a/UiDialogs;->accent(Landroid/content/Context;)I

    move-result v1

    .line 49
    .local v1, "accent":I
    new-instance v2, Landroid/graphics/drawable/GradientDrawable;

    invoke-direct {v2}, Landroid/graphics/drawable/GradientDrawable;-><init>()V

    .local v2, "background":Landroid/graphics/drawable/GradientDrawable;
    invoke-static {v0}, Le/e/a/UiDialogs;->surface(Landroid/content/Context;)I

    move-result v3

    invoke-virtual {v2, v3}, Landroid/graphics/drawable/GradientDrawable;->setColor(I)V

    invoke-virtual {v0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    move-result-object v3

    invoke-virtual {v3}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    move-result-object v3

    iget v3, v3, Landroid/util/DisplayMetrics;->density:F

    const/high16 v4, 0x41c00000    # 24.0f

    mul-float v3, v3, v4

    invoke-virtual {v2, v3}, Landroid/graphics/drawable/GradientDrawable;->setCornerRadius(F)V

    .line 50
    invoke-virtual {p0}, Landroid/app/AlertDialog;->getWindow()Landroid/view/Window;

    move-result-object v3

    invoke-virtual {v3, v2}, Landroid/view/Window;->setBackgroundDrawable(Landroid/graphics/drawable/Drawable;)V

    .line 51
    const/4 v3, -0x1

    const/4 v4, -0x2

    const/4 v5, -0x3

    filled-new-array {v3, v4, v5}, [I

    move-result-object v6

    const/4 v7, 0x0

    const/4 v8, 0x0

    :goto_0
    const/4 v9, 0x3

    if-ge v8, v9, :cond_3

    aget v9, v6, v8

    .local v9, "which":I
    invoke-virtual {p0, v9}, Landroid/app/AlertDialog;->getButton(I)Landroid/widget/Button;

    move-result-object v10

    if-eqz v10, :cond_2

    invoke-virtual {p0, v9}, Landroid/app/AlertDialog;->getButton(I)Landroid/widget/Button;

    move-result-object v10

    invoke-virtual {v10, v1}, Landroid/widget/Button;->setTextColor(I)V

    .end local v9    # "which":I
    :cond_2
    add-int/lit8 v8, v8, 0x1

    goto :goto_0

    .line 52
    :cond_3
    invoke-static {v0}, Le/e/a/UiDialogs;->owner(Landroid/content/Context;)Landroid/content/Context;

    move-result-object v6

    invoke-static {v6}, Le/e/a/ThemeChoice;->isNight(Landroid/content/Context;)Z

    move-result v6

    .line 53
    .local v6, "dark":Z
    invoke-virtual {p0}, Landroid/app/AlertDialog;->getWindow()Landroid/view/Window;

    move-result-object v8

    invoke-virtual {v8}, Landroid/view/Window;->getDecorView()Landroid/view/View;

    move-result-object v8

    invoke-static {v8}, Le/e/a/UiTheme191;->surface(Landroid/view/View;)V

    .line 54
    invoke-virtual {p0}, Landroid/app/AlertDialog;->getWindow()Landroid/view/Window;

    move-result-object v8

    invoke-virtual {v8}, Landroid/view/Window;->getDecorView()Landroid/view/View;

    move-result-object v8

    invoke-static {v8, v1, v6}, Le/e/a/UiDialogs;->inputs(Landroid/view/View;IZ)V

    invoke-virtual {p0}, Landroid/app/AlertDialog;->getWindow()Landroid/view/Window;

    move-result-object v8

    invoke-virtual {v8}, Landroid/view/Window;->getDecorView()Landroid/view/View;

    move-result-object v8

    invoke-static {v8}, Le/e/a/ListDividers191;->tree(Landroid/view/View;)V

    .line 55
    filled-new-array {v3, v4, v5}, [I

    move-result-object v4

    const/4 v5, 0x0

    :goto_1
    if-ge v5, v9, :cond_6

    aget v8, v4, v5

    .local v8, "which":I
    invoke-virtual {p0, v8}, Landroid/app/AlertDialog;->getButton(I)Landroid/widget/Button;

    move-result-object v10

    if-eqz v10, :cond_5

    invoke-virtual {p0, v8}, Landroid/app/AlertDialog;->getButton(I)Landroid/widget/Button;

    move-result-object v10

    if-ne v8, v3, :cond_4

    const/4 v11, 0x1

    goto :goto_2

    :cond_4
    const/4 v11, 0x0

    :goto_2
    invoke-static {v10, v11}, Le/e/a/UiDialogs;->actionButton(Landroid/widget/Button;Z)V

    invoke-static {v10}, Le/e/a/PressFeedback;->force(Landroid/view/View;)V

    .end local v8    # "which":I
    :cond_5
    add-int/lit8 v5, v5, 0x1

    goto :goto_1

    :cond_6
    invoke-static {p0}, Le/e/a/DialogActions194;->watch(Landroid/app/AlertDialog;)V

    invoke-static {p0}, Le/e/a/FlatUi191;->window(Landroid/app/Dialog;)V

    .line 58
    invoke-static {p0}, Le/e/a/CustomTheme119;->dialog(Landroid/app/AlertDialog;)V

    const/4 v0, 0x0

    invoke-static {p0, v0}, Le/e/a/UiDialogs;->glassApply17(Landroid/app/AlertDialog;Z)V

    return-void
.end method

.method public static surface(Landroid/content/Context;)I
    .registers 8
    .param p0, "context"    # Landroid/content/Context;

    invoke-static {p0}, Le/e/a/CustomSurface119;->color(Landroid/content/Context;)I

    move-result v0

    if-eqz v0, :cond_0

    return v0

    .line 24
    :cond_0
    invoke-static {p0}, Le/e/a/UiDialogs;->owner(Landroid/content/Context;)Landroid/content/Context;

    move-result-object v0

    .local v0, "c":Landroid/content/Context;
    invoke-static {v0}, Le/e/a/ThemeChoice;->isAmoled(Landroid/content/Context;)Z

    move-result v1

    if-eqz v1, :cond_1

    const/high16 v1, -0x1000000

    return v1

    :cond_1
    invoke-static {v0}, Le/e/a/ThemeChoice;->isNight(Landroid/content/Context;)Z

    move-result v1

    .local v1, "dark":Z
    const v2, -0xe6e4e0

    if-eqz v1, :cond_2

    return v2

    .line 25
    :cond_2
    sget v3, Landroid/os/Build$VERSION;->SDK_INT:I

    const/16 v4, 0x1f

    if-lt v3, v4, :cond_4

    invoke-static {v0}, Landroid/preference/PreferenceManager;->getDefaultSharedPreferences(Landroid/content/Context;)Landroid/content/SharedPreferences;

    move-result-object v3

    const-string v4, "material_you_mode"

    const/4 v5, 0x0

    invoke-interface {v3, v4, v5}, Landroid/content/SharedPreferences;->getBoolean(Ljava/lang/String;Z)Z

    move-result v3

    if-eqz v3, :cond_4

    .line 26
    invoke-virtual {v0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    move-result-object v3

    if-eqz v1, :cond_3

    const-string v4, "system_neutral1_900"

    goto :goto_0

    :cond_3
    const-string v4, "system_neutral1_50"

    :goto_0
    const-string v5, "color"

    const-string v6, "android"

    invoke-virtual {v3, v4, v5, v6}, Landroid/content/res/Resources;->getIdentifier(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)I

    move-result v3

    .line 27
    .local v3, "id":I
    if-eqz v3, :cond_4

    invoke-virtual {v0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    move-result-object v2

    invoke-virtual {v0}, Landroid/content/Context;->getTheme()Landroid/content/res/Resources$Theme;

    move-result-object v4

    invoke-virtual {v2, v3, v4}, Landroid/content/res/Resources;->getColor(ILandroid/content/res/Resources$Theme;)I

    move-result v2

    return v2

    .line 29
    .end local v3    # "id":I
    :cond_4
    if-eqz v1, :cond_5

    goto :goto_1

    :cond_5
    const v2, -0x50506

    :goto_1
    return v2
.end method
