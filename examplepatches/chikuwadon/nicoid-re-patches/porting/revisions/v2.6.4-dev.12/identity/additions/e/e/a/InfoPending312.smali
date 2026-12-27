.class public final Le/e/a/InfoPending312;
.super Landroid/widget/TextView;
.source "InfoPending312.java"

# interfaces
.implements Landroid/view/View$OnLayoutChangeListener;
.implements Landroid/view/View$OnAttachStateChangeListener;


# instance fields
.field private final anchor:Landroid/view/View;

.field private closed:Z

.field private final frame:Landroid/widget/FrameLayout;

.field private final location:[I

.field private final previousA11y:I

.field private final tabs:Landroid/view/View;

.field private final toolbar:Landroid/view/View;


# direct methods
.method private constructor <init>(Landroid/app/Activity;Landroid/widget/FrameLayout;Landroid/view/View;Landroid/view/View;Ljava/lang/String;Ljava/lang/String;)V
    .registers 8

    .line 23
    invoke-direct {p0, p1}, Landroid/widget/TextView;-><init>(Landroid/content/Context;)V

    .line 19
    const/4 v0, 0x2

    new-array v0, v0, [I

    iput-object v0, p0, Le/e/a/InfoPending312;->location:[I

    .line 24
    iput-object p2, p0, Le/e/a/InfoPending312;->frame:Landroid/widget/FrameLayout;

    .line 25
    iput-object p3, p0, Le/e/a/InfoPending312;->anchor:Landroid/view/View;

    .line 26
    iput-object p4, p0, Le/e/a/InfoPending312;->tabs:Landroid/view/View;

    .line 27
    const p2, 0x7f08002f

    invoke-virtual {p1, p2}, Landroid/app/Activity;->findViewById(I)Landroid/view/View;

    move-result-object p2

    iput-object p2, p0, Le/e/a/InfoPending312;->toolbar:Landroid/view/View;

    .line 28
    invoke-virtual {p3}, Landroid/view/View;->getImportantForAccessibility()I

    move-result p2

    iput p2, p0, Le/e/a/InfoPending312;->previousA11y:I

    .line 29
    const-string p2, "Loading video information\u2026"

    const-string p3, "\u6b63\u5728\u8f09\u5165\u5f71\u7247\u8cc7\u8a0a\u2026"

    const-string p4, "\u52d5\u753b\u60c5\u5831\u3092\u8aad\u307f\u8fbc\u307f\u4e2d\u2026"

    invoke-static {p1, p4, p2, p3}, Le/e/a/PanelUi;->tr(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    move-result-object p2

    .line 30
    if-eqz p5, :cond_34

    invoke-virtual {p5}, Ljava/lang/String;->trim()Ljava/lang/String;

    move-result-object p3

    invoke-virtual {p3}, Ljava/lang/String;->isEmpty()Z

    move-result p3

    if-nez p3, :cond_34

    goto :goto_35

    :cond_34
    move-object p5, p6

    .line 31
    :goto_35
    const/4 p3, 0x0

    if-eqz p5, :cond_57

    invoke-virtual {p5}, Ljava/lang/String;->length()I

    move-result p4

    const/16 p6, 0xa0

    if-le p4, p6, :cond_57

    new-instance p4, Ljava/lang/StringBuilder;

    invoke-virtual {p5, p3, p6}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    move-result-object p5

    invoke-static {p5}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    move-result-object p5

    invoke-direct {p4, p5}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    const-string p5, "\u2026"

    invoke-virtual {p4, p5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p4

    invoke-virtual {p4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p5

    .line 32
    :cond_57
    if-eqz p5, :cond_70

    new-instance p4, Ljava/lang/StringBuilder;

    invoke-static {p2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    move-result-object p2

    invoke-direct {p4, p2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    const-string p2, "\n\n"

    invoke-virtual {p4, p2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p2

    invoke-virtual {p2, p5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p2

    invoke-virtual {p2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p2

    :cond_70
    invoke-virtual {p0, p2}, Le/e/a/InfoPending312;->setText(Ljava/lang/CharSequence;)V

    .line 33
    const/high16 p2, 0x41600000    # 14.0f

    invoke-virtual {p0, p2}, Le/e/a/InfoPending312;->setTextSize(F)V

    .line 34
    invoke-static {p0}, Le/e/a/DynamicTheme;->textColor(Landroid/view/View;)I

    move-result p2

    invoke-virtual {p0, p2}, Le/e/a/InfoPending312;->setTextColor(I)V

    .line 35
    const/16 p2, 0x11

    invoke-virtual {p0, p2}, Le/e/a/InfoPending312;->setGravity(I)V

    .line 36
    const/4 p2, 0x6

    invoke-virtual {p0, p2}, Le/e/a/InfoPending312;->setMaxLines(I)V

    .line 37
    sget-object p2, Landroid/text/TextUtils$TruncateAt;->END:Landroid/text/TextUtils$TruncateAt;

    invoke-virtual {p0, p2}, Le/e/a/InfoPending312;->setEllipsize(Landroid/text/TextUtils$TruncateAt;)V

    .line 38
    const/16 p2, 0x14

    invoke-static {p1, p2}, Le/e/a/PanelUi;->dp(Landroid/content/Context;I)I

    move-result p2

    .line 39
    invoke-virtual {p0, p2, p2, p2, p2}, Le/e/a/InfoPending312;->setPadding(IIII)V

    .line 40
    invoke-static {p1}, Le/e/a/ThemeChoice;->backgroundColor(Landroid/content/Context;)I

    move-result p1

    const/high16 p2, -0x1000000

    or-int/2addr p1, p2

    invoke-virtual {p0, p1}, Le/e/a/InfoPending312;->setBackgroundColor(I)V

    .line 41
    const/4 p1, 0x1

    invoke-virtual {p0, p1}, Le/e/a/InfoPending312;->setImportantForAccessibility(I)V

    .line 42
    invoke-virtual {p0, p1}, Le/e/a/InfoPending312;->setAccessibilityLiveRegion(I)V

    .line 43
    invoke-virtual {p0, p3}, Le/e/a/InfoPending312;->setFocusable(Z)V

    .line 44
    return-void
.end method

.method private static belongsTo(Landroid/view/View;Landroid/view/View;)Z
    .registers 5

    .line 77
    nop

    .line 78
    move-object v0, p0

    :goto_2
    const/4 v1, 0x0

    if-ne v0, p1, :cond_a

    .line 82
    if-eq p0, p1, :cond_9

    const/4 p0, 0x1

    return p0

    :cond_9
    return v1

    .line 79
    :cond_a
    invoke-virtual {v0}, Landroid/view/View;->getParent()Landroid/view/ViewParent;

    move-result-object v2

    instance-of v2, v2, Landroid/view/View;

    if-nez v2, :cond_13

    return v1

    .line 80
    :cond_13
    invoke-virtual {v0}, Landroid/view/View;->getParent()Landroid/view/ViewParent;

    move-result-object v0

    check-cast v0, Landroid/view/View;

    goto :goto_2
.end method

.method private fit(Landroid/widget/FrameLayout$LayoutParams;Z)Z
    .registers 21

    .line 86
    move-object/from16 v0, p0

    move-object/from16 v1, p1

    iget-boolean v2, v0, Le/e/a/InfoPending312;->closed:Z

    const/4 v3, 0x0

    if-nez v2, :cond_129

    iget-object v2, v0, Le/e/a/InfoPending312;->anchor:Landroid/view/View;

    invoke-virtual {v2}, Landroid/view/View;->isShown()Z

    move-result v2

    if-eqz v2, :cond_129

    iget-object v2, v0, Le/e/a/InfoPending312;->anchor:Landroid/view/View;

    iget-object v4, v0, Le/e/a/InfoPending312;->frame:Landroid/widget/FrameLayout;

    invoke-static {v2, v4}, Le/e/a/InfoPending312;->belongsTo(Landroid/view/View;Landroid/view/View;)Z

    move-result v2

    if-eqz v2, :cond_129

    .line 87
    iget-object v2, v0, Le/e/a/InfoPending312;->frame:Landroid/widget/FrameLayout;

    invoke-virtual {v2}, Landroid/widget/FrameLayout;->getWidth()I

    move-result v2

    if-lez v2, :cond_129

    iget-object v2, v0, Le/e/a/InfoPending312;->frame:Landroid/widget/FrameLayout;

    invoke-virtual {v2}, Landroid/widget/FrameLayout;->getHeight()I

    move-result v2

    if-lez v2, :cond_129

    .line 89
    iget-object v2, v0, Le/e/a/InfoPending312;->anchor:Landroid/view/View;

    iget-object v4, v0, Le/e/a/InfoPending312;->location:[I

    invoke-virtual {v2, v4}, Landroid/view/View;->getLocationInWindow([I)V

    .line 90
    iget-object v2, v0, Le/e/a/InfoPending312;->location:[I

    aget v2, v2, v3

    iget-object v4, v0, Le/e/a/InfoPending312;->location:[I

    const/4 v5, 0x1

    aget v4, v4, v5

    .line 91
    iget-object v6, v0, Le/e/a/InfoPending312;->frame:Landroid/widget/FrameLayout;

    iget-object v7, v0, Le/e/a/InfoPending312;->location:[I

    invoke-virtual {v6, v7}, Landroid/widget/FrameLayout;->getLocationInWindow([I)V

    .line 92
    iget-object v6, v0, Le/e/a/InfoPending312;->location:[I

    aget v6, v6, v3

    sub-int/2addr v2, v6

    iget-object v6, v0, Le/e/a/InfoPending312;->location:[I

    aget v6, v6, v5

    sub-int/2addr v4, v6

    .line 93
    iget-object v6, v0, Le/e/a/InfoPending312;->location:[I

    aget v6, v6, v3

    iget-object v7, v0, Le/e/a/InfoPending312;->location:[I

    aget v7, v7, v5

    .line 94
    invoke-static {v3, v2}, Ljava/lang/Math;->max(II)I

    move-result v8

    invoke-static {v3, v4}, Ljava/lang/Math;->max(II)I

    move-result v9

    .line 95
    iget-object v10, v0, Le/e/a/InfoPending312;->frame:Landroid/widget/FrameLayout;

    invoke-virtual {v10}, Landroid/widget/FrameLayout;->getWidth()I

    move-result v10

    iget-object v11, v0, Le/e/a/InfoPending312;->anchor:Landroid/view/View;

    invoke-virtual {v11}, Landroid/view/View;->getWidth()I

    move-result v11

    add-int/2addr v2, v11

    invoke-static {v10, v2}, Ljava/lang/Math;->min(II)I

    move-result v2

    .line 96
    iget-object v10, v0, Le/e/a/InfoPending312;->frame:Landroid/widget/FrameLayout;

    invoke-virtual {v10}, Landroid/widget/FrameLayout;->getHeight()I

    move-result v10

    iget-object v11, v0, Le/e/a/InfoPending312;->anchor:Landroid/view/View;

    invoke-virtual {v11}, Landroid/view/View;->getHeight()I

    move-result v11

    add-int/2addr v4, v11

    invoke-static {v10, v4}, Ljava/lang/Math;->min(II)I

    move-result v4

    .line 99
    move v10, v3

    :goto_7f
    const/4 v11, 0x2

    if-lt v10, v11, :cond_a8

    .line 111
    sub-int/2addr v2, v8

    sub-int/2addr v4, v9

    .line 112
    if-lez v2, :cond_a7

    if-lez v4, :cond_a7

    .line 113
    iget v3, v1, Landroid/widget/FrameLayout$LayoutParams;->width:I

    if-ne v3, v2, :cond_99

    iget v3, v1, Landroid/widget/FrameLayout$LayoutParams;->height:I

    if-ne v3, v4, :cond_99

    iget v3, v1, Landroid/widget/FrameLayout$LayoutParams;->leftMargin:I

    if-ne v3, v8, :cond_99

    iget v3, v1, Landroid/widget/FrameLayout$LayoutParams;->topMargin:I

    if-ne v3, v9, :cond_99

    goto :goto_a6

    .line 114
    :cond_99
    iput v2, v1, Landroid/widget/FrameLayout$LayoutParams;->width:I

    iput v4, v1, Landroid/widget/FrameLayout$LayoutParams;->height:I

    iput v8, v1, Landroid/widget/FrameLayout$LayoutParams;->leftMargin:I

    iput v9, v1, Landroid/widget/FrameLayout$LayoutParams;->topMargin:I

    .line 115
    if-eqz p2, :cond_a6

    invoke-virtual/range {p0 .. p1}, Le/e/a/InfoPending312;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 117
    :cond_a6
    :goto_a6
    return v5

    .line 112
    :cond_a7
    return v3

    .line 100
    :cond_a8
    if-nez v10, :cond_ad

    iget-object v11, v0, Le/e/a/InfoPending312;->tabs:Landroid/view/View;

    goto :goto_af

    :cond_ad
    iget-object v11, v0, Le/e/a/InfoPending312;->toolbar:Landroid/view/View;

    .line 101
    :goto_af
    if-eqz v11, :cond_120

    invoke-virtual {v11}, Landroid/view/View;->isShown()Z

    move-result v12

    if-eqz v12, :cond_120

    invoke-virtual {v11}, Landroid/view/View;->isAttachedToWindow()Z

    move-result v12

    if-eqz v12, :cond_120

    .line 102
    invoke-virtual {v11}, Landroid/view/View;->getWindowToken()Landroid/os/IBinder;

    move-result-object v12

    iget-object v13, v0, Le/e/a/InfoPending312;->frame:Landroid/widget/FrameLayout;

    invoke-virtual {v13}, Landroid/widget/FrameLayout;->getWindowToken()Landroid/os/IBinder;

    move-result-object v13

    if-eq v12, v13, :cond_cc

    move/from16 v16, v6

    goto :goto_122

    .line 103
    :cond_cc
    iget-object v12, v0, Le/e/a/InfoPending312;->location:[I

    invoke-virtual {v11, v12}, Landroid/view/View;->getLocationInWindow([I)V

    .line 104
    iget-object v12, v0, Le/e/a/InfoPending312;->location:[I

    aget v12, v12, v3

    sub-int/2addr v12, v6

    iget-object v13, v0, Le/e/a/InfoPending312;->location:[I

    aget v13, v13, v5

    sub-int/2addr v13, v7

    .line 105
    invoke-virtual {v11}, Landroid/view/View;->getTranslationY()F

    move-result v14

    invoke-static {v14}, Ljava/lang/Math;->round(F)I

    move-result v14

    sub-int v14, v13, v14

    .line 106
    invoke-static {v13, v14}, Ljava/lang/Math;->min(II)I

    move-result v15

    invoke-static {v13, v14}, Ljava/lang/Math;->max(II)I

    move-result v13

    invoke-virtual {v11}, Landroid/view/View;->getHeight()I

    move-result v14

    add-int/2addr v13, v14

    .line 107
    if-ge v12, v2, :cond_11d

    invoke-virtual {v11}, Landroid/view/View;->getWidth()I

    move-result v11

    add-int/2addr v12, v11

    if-le v12, v8, :cond_11d

    if-ge v15, v4, :cond_11d

    if-gt v13, v9, :cond_102

    move/from16 v16, v6

    goto :goto_122

    .line 108
    :cond_102
    int-to-long v11, v15

    move/from16 v16, v6

    int-to-long v5, v13

    add-long/2addr v11, v5

    int-to-long v5, v9

    move/from16 v17, v15

    int-to-long v14, v4

    add-long/2addr v5, v14

    cmp-long v5, v11, v5

    if-gtz v5, :cond_116

    invoke-static {v9, v13}, Ljava/lang/Math;->max(II)I

    move-result v5

    move v9, v5

    goto :goto_122

    .line 109
    :cond_116
    move/from16 v5, v17

    invoke-static {v4, v5}, Ljava/lang/Math;->min(II)I

    move-result v4

    goto :goto_122

    .line 107
    :cond_11d
    move/from16 v16, v6

    goto :goto_122

    .line 101
    :cond_120
    move/from16 v16, v6

    .line 99
    :goto_122
    add-int/lit8 v10, v10, 0x1

    move/from16 v6, v16

    const/4 v5, 0x1

    goto/16 :goto_7f

    .line 87
    :cond_129
    return v3
.end method

.method public static show(Landroid/app/Activity;Landroid/view/View;Landroid/view/View;Ljava/lang/String;Ljava/lang/String;)Landroid/view/View;
    .registers 16

    .line 47
    const/4 v1, 0x0

    if-eqz p0, :cond_a3

    if-eqz p1, :cond_a3

    invoke-virtual {p0}, Landroid/app/Activity;->isFinishing()Z

    move-result v0

    if-nez v0, :cond_a3

    invoke-virtual {p0}, Landroid/app/Activity;->isDestroyed()Z

    move-result v0

    if-nez v0, :cond_a3

    .line 48
    invoke-virtual {p1}, Landroid/view/View;->isShown()Z

    move-result v0

    if-eqz v0, :cond_a3

    invoke-virtual {p1}, Landroid/view/View;->isAttachedToWindow()Z

    move-result v0

    if-eqz v0, :cond_a3

    .line 49
    const v0, 0x1020002

    invoke-virtual {p0, v0}, Landroid/app/Activity;->findViewById(I)Landroid/view/View;

    move-result-object v0

    .line 50
    instance-of v2, v0, Landroid/widget/FrameLayout;

    if-eqz v2, :cond_a2

    invoke-virtual {v0}, Landroid/view/View;->isAttachedToWindow()Z

    move-result v2

    if-eqz v2, :cond_a2

    .line 51
    invoke-static {p1, v0}, Le/e/a/InfoPending312;->belongsTo(Landroid/view/View;Landroid/view/View;)Z

    move-result v2

    if-nez v2, :cond_36

    goto/16 :goto_a2

    .line 52
    :cond_36
    nop

    .line 54
    nop

    .line 55
    move-object v2, p1

    :goto_39
    :try_start_39
    invoke-virtual {v2}, Landroid/view/View;->getParent()Landroid/view/ViewParent;

    move-result-object v3

    if-ne v3, v0, :cond_88

    .line 56
    move-object v3, v0

    check-cast v3, Landroid/widget/FrameLayout;

    invoke-virtual {v3, v2}, Landroid/widget/FrameLayout;->indexOfChild(Landroid/view/View;)I

    move-result v2

    const/4 v3, 0x1

    add-int/2addr v2, v3

    .line 57
    new-instance v4, Le/e/a/InfoPending312;

    move-object v6, v0

    check-cast v6, Landroid/widget/FrameLayout;

    move-object v5, p0

    move-object v7, p1

    move-object v8, p2

    move-object v9, p3

    move-object v10, p4

    invoke-direct/range {v4 .. v10}, Le/e/a/InfoPending312;-><init>(Landroid/app/Activity;Landroid/widget/FrameLayout;Landroid/view/View;Landroid/view/View;Ljava/lang/String;Ljava/lang/String;)V
    :try_end_55
    .catch Ljava/lang/RuntimeException; {:try_start_39 .. :try_end_55} :catch_9a

    .line 58
    :try_start_55
    new-instance p0, Landroid/widget/FrameLayout$LayoutParams;

    const/16 p1, 0x33

    invoke-direct {p0, v3, v3, p1}, Landroid/widget/FrameLayout$LayoutParams;-><init>(III)V

    .line 59
    const/4 p1, 0x0

    invoke-direct {v4, p0, p1}, Le/e/a/InfoPending312;->fit(Landroid/widget/FrameLayout$LayoutParams;Z)Z

    move-result p1

    if-nez p1, :cond_64

    return-object v1

    .line 61
    :cond_64
    const/4 p1, 0x4

    invoke-virtual {v7, p1}, Landroid/view/View;->setImportantForAccessibility(I)V

    .line 63
    move-object p1, v0

    check-cast p1, Landroid/widget/FrameLayout;

    invoke-virtual {p1, v4, v2, p0}, Landroid/widget/FrameLayout;->addView(Landroid/view/View;ILandroid/view/ViewGroup$LayoutParams;)V

    .line 64
    invoke-virtual {v7, v4}, Landroid/view/View;->addOnLayoutChangeListener(Landroid/view/View$OnLayoutChangeListener;)V

    .line 65
    invoke-virtual {v0, v4}, Landroid/view/View;->addOnLayoutChangeListener(Landroid/view/View$OnLayoutChangeListener;)V

    .line 66
    if-eqz v8, :cond_79

    invoke-virtual {v8, v4}, Landroid/view/View;->addOnLayoutChangeListener(Landroid/view/View$OnLayoutChangeListener;)V

    .line 67
    :cond_79
    iget-object p0, v4, Le/e/a/InfoPending312;->toolbar:Landroid/view/View;

    if-eqz p0, :cond_82

    iget-object p0, v4, Le/e/a/InfoPending312;->toolbar:Landroid/view/View;

    invoke-virtual {p0, v4}, Landroid/view/View;->addOnLayoutChangeListener(Landroid/view/View$OnLayoutChangeListener;)V

    .line 68
    :cond_82
    invoke-virtual {v7, v4}, Landroid/view/View;->addOnAttachStateChangeListener(Landroid/view/View$OnAttachStateChangeListener;)V
    :try_end_85
    .catch Ljava/lang/RuntimeException; {:try_start_55 .. :try_end_85} :catch_86

    .line 69
    return-object v4

    .line 70
    :catch_86
    move-exception v0

    goto :goto_9c

    .line 55
    :cond_88
    move-object v5, p0

    move-object v7, p1

    move-object v8, p2

    move-object v9, p3

    move-object v10, p4

    :try_start_8d
    invoke-virtual {v2}, Landroid/view/View;->getParent()Landroid/view/ViewParent;

    move-result-object p0

    move-object v2, p0

    check-cast v2, Landroid/view/View;
    :try_end_94
    .catch Ljava/lang/RuntimeException; {:try_start_8d .. :try_end_94} :catch_9a

    move-object p0, v5

    move-object p1, v7

    move-object p2, v8

    move-object p3, v9

    move-object p4, v10

    goto :goto_39

    .line 70
    :catch_9a
    move-exception v0

    move-object v4, v1

    .line 71
    :goto_9c
    if-eqz v4, :cond_a1

    invoke-virtual {v4}, Le/e/a/InfoPending312;->release()V

    .line 72
    :cond_a1
    return-object v1

    .line 51
    :cond_a2
    :goto_a2
    return-object v1

    .line 48
    :cond_a3
    return-object v1
.end method


# virtual methods
.method public onLayoutChange(Landroid/view/View;IIIIIIII)V
    .registers 10

    .line 143
    iget-boolean p1, p0, Le/e/a/InfoPending312;->closed:Z

    if-nez p1, :cond_1d

    invoke-virtual {p0}, Le/e/a/InfoPending312;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    move-result-object p1

    instance-of p1, p1, Landroid/widget/FrameLayout$LayoutParams;

    if-eqz p1, :cond_1d

    .line 144
    invoke-virtual {p0}, Le/e/a/InfoPending312;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    move-result-object p1

    check-cast p1, Landroid/widget/FrameLayout$LayoutParams;

    const/4 p2, 0x1

    invoke-direct {p0, p1, p2}, Le/e/a/InfoPending312;->fit(Landroid/widget/FrameLayout$LayoutParams;Z)Z

    move-result p1

    if-nez p1, :cond_1c

    invoke-virtual {p0}, Le/e/a/InfoPending312;->release()V

    .line 145
    :cond_1c
    return-void

    .line 143
    :cond_1d
    return-void
.end method

.method public onTouchEvent(Landroid/view/MotionEvent;)Z
    .registers 2

    .line 151
    const/4 p1, 0x1

    return p1
.end method

.method public onViewAttachedToWindow(Landroid/view/View;)V
    .registers 2

    .line 147
    return-void
.end method

.method public onViewDetachedFromWindow(Landroid/view/View;)V
    .registers 2

    .line 148
    invoke-virtual {p0}, Le/e/a/InfoPending312;->release()V

    return-void
.end method

.method public release()V
    .registers 3

    .line 126
    iget-boolean v0, p0, Le/e/a/InfoPending312;->closed:Z

    if-eqz v0, :cond_5

    return-void

    .line 127
    :cond_5
    const/4 v0, 0x1

    iput-boolean v0, p0, Le/e/a/InfoPending312;->closed:Z

    .line 128
    iget-object v0, p0, Le/e/a/InfoPending312;->anchor:Landroid/view/View;

    invoke-virtual {v0, p0}, Landroid/view/View;->removeOnLayoutChangeListener(Landroid/view/View$OnLayoutChangeListener;)V

    .line 129
    iget-object v0, p0, Le/e/a/InfoPending312;->frame:Landroid/widget/FrameLayout;

    invoke-virtual {v0, p0}, Landroid/widget/FrameLayout;->removeOnLayoutChangeListener(Landroid/view/View$OnLayoutChangeListener;)V

    .line 130
    iget-object v0, p0, Le/e/a/InfoPending312;->tabs:Landroid/view/View;

    if-eqz v0, :cond_1b

    iget-object v0, p0, Le/e/a/InfoPending312;->tabs:Landroid/view/View;

    invoke-virtual {v0, p0}, Landroid/view/View;->removeOnLayoutChangeListener(Landroid/view/View$OnLayoutChangeListener;)V

    .line 131
    :cond_1b
    iget-object v0, p0, Le/e/a/InfoPending312;->toolbar:Landroid/view/View;

    if-eqz v0, :cond_24

    iget-object v0, p0, Le/e/a/InfoPending312;->toolbar:Landroid/view/View;

    invoke-virtual {v0, p0}, Landroid/view/View;->removeOnLayoutChangeListener(Landroid/view/View$OnLayoutChangeListener;)V

    .line 132
    :cond_24
    iget-object v0, p0, Le/e/a/InfoPending312;->anchor:Landroid/view/View;

    invoke-virtual {v0, p0}, Landroid/view/View;->removeOnAttachStateChangeListener(Landroid/view/View$OnAttachStateChangeListener;)V

    .line 133
    iget-object v0, p0, Le/e/a/InfoPending312;->anchor:Landroid/view/View;

    invoke-virtual {v0}, Landroid/view/View;->getImportantForAccessibility()I

    move-result v0

    const/4 v1, 0x4

    if-ne v0, v1, :cond_39

    .line 134
    iget-object v0, p0, Le/e/a/InfoPending312;->anchor:Landroid/view/View;

    iget v1, p0, Le/e/a/InfoPending312;->previousA11y:I

    invoke-virtual {v0, v1}, Landroid/view/View;->setImportantForAccessibility(I)V

    .line 135
    :cond_39
    invoke-virtual {p0}, Le/e/a/InfoPending312;->getParent()Landroid/view/ViewParent;

    move-result-object v0

    iget-object v1, p0, Le/e/a/InfoPending312;->frame:Landroid/widget/FrameLayout;

    if-ne v0, v1, :cond_4d

    .line 136
    :try_start_41
    iget-object v0, p0, Le/e/a/InfoPending312;->frame:Landroid/widget/FrameLayout;

    invoke-virtual {v0, p0}, Landroid/widget/FrameLayout;->removeView(Landroid/view/View;)V
    :try_end_46
    .catch Ljava/lang/RuntimeException; {:try_start_41 .. :try_end_46} :catch_47

    goto :goto_4d

    .line 137
    :catch_47
    move-exception v0

    const/16 v0, 0x8

    invoke-virtual {p0, v0}, Le/e/a/InfoPending312;->setVisibility(I)V

    .line 139
    :cond_4d
    :goto_4d
    return-void
.end method

.method public visible312()Z
    .registers 3

    .line 121
    iget-boolean v0, p0, Le/e/a/InfoPending312;->closed:Z

    if-nez v0, :cond_24

    invoke-virtual {p0}, Le/e/a/InfoPending312;->isAttachedToWindow()Z

    move-result v0

    if-eqz v0, :cond_24

    invoke-virtual {p0}, Le/e/a/InfoPending312;->isShown()Z

    move-result v0

    if-eqz v0, :cond_24

    .line 122
    invoke-virtual {p0}, Le/e/a/InfoPending312;->getParent()Landroid/view/ViewParent;

    move-result-object v0

    iget-object v1, p0, Le/e/a/InfoPending312;->frame:Landroid/widget/FrameLayout;

    if-ne v0, v1, :cond_24

    iget-object v0, p0, Le/e/a/InfoPending312;->anchor:Landroid/view/View;

    iget-object v1, p0, Le/e/a/InfoPending312;->frame:Landroid/widget/FrameLayout;

    invoke-static {v0, v1}, Le/e/a/InfoPending312;->belongsTo(Landroid/view/View;Landroid/view/View;)Z

    move-result v0

    if-eqz v0, :cond_24

    .line 121
    const/4 v0, 0x1

    return v0

    :cond_24
    const/4 v0, 0x0

    return v0
.end method
