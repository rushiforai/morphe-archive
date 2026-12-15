.class public final Lieb;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field private static final m:Lxhg;


# instance fields
.field public final a:Landroid/content/Context;

.field public final b:Lrrc;

.field public final c:F

.field public final d:I

.field public final e:I

.field public final f:F

.field public final g:Lnja;

.field public final h:Z

.field public final i:Z

.field public final j:Z

.field public final k:[Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;

.field public final l:Landroid/view/inputmethod/EditorInfo;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/keyboardpreview/KeyboardPreviewRenderer"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lieb;->m:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lrrc;FIIFLnja;ZZZ)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    invoke-static {}, Lqgi;->values()[Lqgi;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    array-length v0, v0

    .line 9
    new-array v0, v0, [Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;

    .line 10
    .line 11
    iput-object v0, p0, Lieb;->k:[Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;

    .line 12
    .line 13
    iput-object p1, p0, Lieb;->a:Landroid/content/Context;

    .line 14
    .line 15
    iput-object p2, p0, Lieb;->b:Lrrc;

    .line 16
    .line 17
    iput p3, p0, Lieb;->c:F

    .line 18
    .line 19
    iput p4, p0, Lieb;->d:I

    .line 20
    .line 21
    iput p5, p0, Lieb;->e:I

    .line 22
    .line 23
    iput p6, p0, Lieb;->f:F

    .line 24
    .line 25
    iput-object p7, p0, Lieb;->g:Lnja;

    .line 26
    .line 27
    iput-boolean p8, p0, Lieb;->h:Z

    .line 28
    .line 29
    iput-boolean p9, p0, Lieb;->i:Z

    .line 30
    .line 31
    iput-boolean p10, p0, Lieb;->j:Z

    .line 32
    .line 33
    new-instance p1, Landroid/view/inputmethod/EditorInfo;

    .line 34
    .line 35
    invoke-direct {p1}, Landroid/view/inputmethod/EditorInfo;-><init>()V

    .line 36
    .line 37
    .line 38
    const/4 p2, 0x1

    .line 39
    iput p2, p1, Landroid/view/inputmethod/EditorInfo;->inputType:I

    .line 40
    .line 41
    iput-object p1, p0, Lieb;->l:Landroid/view/inputmethod/EditorInfo;

    .line 42
    .line 43
    return-void
.end method

.method public static d(Landroid/view/View;)V
    .locals 4

    .line 1
    const/4 v0, 0x0

    .line 2
    invoke-virtual {p0, v0}, Landroid/view/View;->setBackground(Landroid/graphics/drawable/Drawable;)V

    .line 3
    .line 4
    .line 5
    instance-of v1, p0, Landroid/view/ViewGroup;

    .line 6
    .line 7
    if-eqz v1, :cond_2

    .line 8
    .line 9
    move-object v1, p0

    .line 10
    check-cast v1, Landroid/view/ViewGroup;

    .line 11
    .line 12
    const/4 v2, 0x0

    .line 13
    :goto_0
    invoke-virtual {v1}, Landroid/view/ViewGroup;->getChildCount()I

    .line 14
    .line 15
    .line 16
    move-result v3

    .line 17
    if-ge v2, v3, :cond_0

    .line 18
    .line 19
    invoke-virtual {v1, v2}, Landroid/view/ViewGroup;->getChildAt(I)Landroid/view/View;

    .line 20
    .line 21
    .line 22
    move-result-object v3

    .line 23
    invoke-static {v3}, Lieb;->d(Landroid/view/View;)V

    .line 24
    .line 25
    .line 26
    add-int/lit8 v2, v2, 0x1

    .line 27
    .line 28
    goto :goto_0

    .line 29
    :cond_0
    instance-of v2, p0, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 30
    .line 31
    if-eqz v2, :cond_1

    .line 32
    .line 33
    check-cast p0, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 34
    .line 35
    invoke-virtual {p0, v0}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->c(Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;)V

    .line 36
    .line 37
    .line 38
    :cond_1
    invoke-virtual {v1}, Landroid/view/ViewGroup;->removeAllViews()V

    .line 39
    .line 40
    .line 41
    :cond_2
    return-void
.end method

.method public static e(Landroid/view/View;)V
    .locals 2

    .line 1
    const/4 v0, 0x0

    .line 2
    invoke-virtual {p0, v0}, Landroid/view/View;->setVisibility(I)V

    .line 3
    .line 4
    .line 5
    :goto_0
    invoke-virtual {p0}, Landroid/view/View;->getParent()Landroid/view/ViewParent;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    instance-of v1, p0, Landroid/view/View;

    .line 10
    .line 11
    if-eqz v1, :cond_0

    .line 12
    .line 13
    check-cast p0, Landroid/view/View;

    .line 14
    .line 15
    invoke-virtual {p0}, Landroid/view/View;->getVisibility()I

    .line 16
    .line 17
    .line 18
    move-result v1

    .line 19
    if-eqz v1, :cond_0

    .line 20
    .line 21
    invoke-virtual {p0, v0}, Landroid/view/View;->setVisibility(I)V

    .line 22
    .line 23
    .line 24
    goto :goto_0

    .line 25
    :cond_0
    return-void
.end method

.method public static f(Landroid/content/Context;)Z
    .locals 2

    .line 1
    sget-object v0, Lndf;->a:Lomh;

    .line 2
    .line 3
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Ljava/lang/Boolean;

    .line 8
    .line 9
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    const/4 v1, 0x0

    .line 14
    if-eqz v0, :cond_0

    .line 15
    .line 16
    invoke-static {p0}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    const v0, 0x7f140956

    .line 21
    .line 22
    .line 23
    invoke-virtual {p0, v0, v1}, Lcgm;->x(IZ)Z

    .line 24
    .line 25
    .line 26
    move-result p0

    .line 27
    if-eqz p0, :cond_0

    .line 28
    .line 29
    const/4 v1, 0x1

    .line 30
    :cond_0
    return v1
.end method


# virtual methods
.method public final a()Landroid/graphics/drawable/Drawable;
    .locals 6

    .line 1
    new-instance v0, Landroid/graphics/drawable/LayerDrawable;

    .line 2
    .line 3
    const/4 v1, 0x2

    .line 4
    new-array v1, v1, [Landroid/graphics/drawable/Drawable;

    .line 5
    .line 6
    new-instance v2, Landroid/graphics/drawable/ShapeDrawable;

    .line 7
    .line 8
    new-instance v3, Landroid/graphics/drawable/shapes/RectShape;

    .line 9
    .line 10
    invoke-direct {v3}, Landroid/graphics/drawable/shapes/RectShape;-><init>()V

    .line 11
    .line 12
    .line 13
    invoke-direct {v2, v3}, Landroid/graphics/drawable/ShapeDrawable;-><init>(Landroid/graphics/drawable/shapes/Shape;)V

    .line 14
    .line 15
    .line 16
    iget v3, p0, Lieb;->e:I

    .line 17
    .line 18
    int-to-float v3, v3

    .line 19
    iget v4, p0, Lieb;->c:F

    .line 20
    .line 21
    mul-float v5, v3, v4

    .line 22
    .line 23
    float-to-int v5, v5

    .line 24
    invoke-virtual {v2, v5}, Landroid/graphics/drawable/ShapeDrawable;->setIntrinsicWidth(I)V

    .line 25
    .line 26
    .line 27
    const v5, 0x3f59999a    # 0.85f

    .line 28
    .line 29
    .line 30
    mul-float/2addr v3, v5

    .line 31
    mul-float/2addr v3, v4

    .line 32
    float-to-int v3, v3

    .line 33
    invoke-virtual {v2, v3}, Landroid/graphics/drawable/ShapeDrawable;->setIntrinsicHeight(I)V

    .line 34
    .line 35
    .line 36
    const/4 v3, 0x0

    .line 37
    invoke-virtual {v2, v3}, Landroid/graphics/drawable/ShapeDrawable;->setAlpha(I)V

    .line 38
    .line 39
    .line 40
    invoke-virtual {v2}, Landroid/graphics/drawable/ShapeDrawable;->getPaint()Landroid/graphics/Paint;

    .line 41
    .line 42
    .line 43
    move-result-object v4

    .line 44
    invoke-virtual {v4, v3}, Landroid/graphics/Paint;->setColor(I)V

    .line 45
    .line 46
    .line 47
    aput-object v2, v1, v3

    .line 48
    .line 49
    iget-object p0, p0, Lieb;->a:Landroid/content/Context;

    .line 50
    .line 51
    invoke-static {p0}, Landroid/view/LayoutInflater;->from(Landroid/content/Context;)Landroid/view/LayoutInflater;

    .line 52
    .line 53
    .line 54
    move-result-object p0

    .line 55
    const v2, 0x7f0e066f

    .line 56
    .line 57
    .line 58
    const/4 v4, 0x0

    .line 59
    invoke-virtual {p0, v2, v4, v3}, Landroid/view/LayoutInflater;->inflate(ILandroid/view/ViewGroup;Z)Landroid/view/View;

    .line 60
    .line 61
    .line 62
    move-result-object p0

    .line 63
    invoke-virtual {p0}, Landroid/view/View;->getBackground()Landroid/graphics/drawable/Drawable;

    .line 64
    .line 65
    .line 66
    move-result-object v2

    .line 67
    invoke-virtual {p0, v4}, Landroid/view/View;->setBackground(Landroid/graphics/drawable/Drawable;)V

    .line 68
    .line 69
    .line 70
    if-nez v2, :cond_0

    .line 71
    .line 72
    new-instance v2, Landroid/graphics/drawable/ShapeDrawable;

    .line 73
    .line 74
    new-instance p0, Landroid/graphics/drawable/shapes/RectShape;

    .line 75
    .line 76
    invoke-direct {p0}, Landroid/graphics/drawable/shapes/RectShape;-><init>()V

    .line 77
    .line 78
    .line 79
    invoke-direct {v2, p0}, Landroid/graphics/drawable/ShapeDrawable;-><init>(Landroid/graphics/drawable/shapes/Shape;)V

    .line 80
    .line 81
    .line 82
    :cond_0
    const/4 p0, 0x1

    .line 83
    aput-object v2, v1, p0

    .line 84
    .line 85
    invoke-direct {v0, v1}, Landroid/graphics/drawable/LayerDrawable;-><init>([Landroid/graphics/drawable/Drawable;)V

    .line 86
    .line 87
    .line 88
    return-object v0
.end method

.method public final b(Lcom/google/android/libraries/inputmethod/metadata/ImeDef;Lpho;Lqge;I)Lycb;
    .locals 10

    .line 1
    const-string v0, "Expected in UI thread, but not."

    .line 2
    .line 3
    invoke-static {v0}, Lpjh;->aC(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    new-instance v1, Liea;

    .line 7
    .line 8
    invoke-direct {v1, p0, p1, p2, p4}, Liea;-><init>(Lieb;Lcom/google/android/libraries/inputmethod/metadata/ImeDef;Lpho;I)V

    .line 9
    .line 10
    .line 11
    invoke-virtual {p0, v1, p3}, Lieb;->c(Liea;Lqge;)Ljava/lang/String;

    .line 12
    .line 13
    .line 14
    move-result-object v4

    .line 15
    new-instance p1, Lyaw;

    .line 16
    .line 17
    invoke-direct {p1}, Lyaw;-><init>()V

    .line 18
    .line 19
    .line 20
    iget-object p2, p0, Lieb;->g:Lnja;

    .line 21
    .line 22
    invoke-virtual {p2, v4, p1}, Lnja;->b(Ljava/lang/String;Lyce;)Lycb;

    .line 23
    .line 24
    .line 25
    move-result-object p1

    .line 26
    const/4 p2, 0x0

    .line 27
    :try_start_0
    invoke-static {p1}, Lxku;->as(Ljava/util/concurrent/Future;)Ljava/lang/Object;

    .line 28
    .line 29
    .line 30
    move-result-object p1

    .line 31
    check-cast p1, Landroid/graphics/Bitmap;

    .line 32
    .line 33
    if-eqz p1, :cond_0

    .line 34
    .line 35
    iget-object p4, p0, Lieb;->a:Landroid/content/Context;

    .line 36
    .line 37
    invoke-virtual {p4}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 38
    .line 39
    .line 40
    move-result-object p4

    .line 41
    invoke-virtual {p4}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    .line 42
    .line 43
    .line 44
    move-result-object p4

    .line 45
    iget p4, p4, Landroid/util/DisplayMetrics;->densityDpi:I

    .line 46
    .line 47
    invoke-virtual {p1, p4}, Landroid/graphics/Bitmap;->setDensity(I)V
    :try_end_0
    .catch Ljava/util/concurrent/ExecutionException; {:try_start_0 .. :try_end_0} :catch_0

    .line 48
    .line 49
    .line 50
    goto :goto_0

    .line 51
    :catch_0
    move-exception v0

    .line 52
    move-object p1, v0

    .line 53
    move-object v9, p1

    .line 54
    sget-object p1, Lieb;->m:Lxhg;

    .line 55
    .line 56
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 57
    .line 58
    .line 59
    move-result-object v2

    .line 60
    const/16 v7, 0x1b1

    .line 61
    .line 62
    const-string v8, "KeyboardPreviewRenderer.java"

    .line 63
    .line 64
    const-string v3, "Failed to load a cached bitmap: %s"

    .line 65
    .line 66
    const-string v5, "com/google/android/apps/inputmethod/libs/keyboardpreview/KeyboardPreviewRenderer"

    .line 67
    .line 68
    const-string v6, "getCachedBitmap"

    .line 69
    .line 70
    invoke-static/range {v2 .. v9}, La;->cl(Lxhu;Ljava/lang/String;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 71
    .line 72
    .line 73
    move-object p1, p2

    .line 74
    :cond_0
    :goto_0
    if-eqz p1, :cond_1

    .line 75
    .line 76
    iget-object p0, p0, Lieb;->a:Landroid/content/Context;

    .line 77
    .line 78
    new-instance p2, Landroid/graphics/drawable/BitmapDrawable;

    .line 79
    .line 80
    invoke-virtual {p0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 81
    .line 82
    .line 83
    move-result-object p0

    .line 84
    invoke-direct {p2, p0, p1}, Landroid/graphics/drawable/BitmapDrawable;-><init>(Landroid/content/res/Resources;Landroid/graphics/Bitmap;)V

    .line 85
    .line 86
    .line 87
    invoke-static {p2}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 88
    .line 89
    .line 90
    move-result-object p0

    .line 91
    goto :goto_1

    .line 92
    :cond_1
    new-instance p0, Lpx;

    .line 93
    .line 94
    const/16 p1, 0xc

    .line 95
    .line 96
    invoke-direct {p0, v1, p3, p1, p2}, Lpx;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 97
    .line 98
    .line 99
    invoke-static {p0}, Lbou;->C(Lbdk;)Lycb;

    .line 100
    .line 101
    .line 102
    move-result-object p0

    .line 103
    :goto_1
    return-object p0
.end method

.method public final c(Liea;Lqge;)Ljava/lang/String;
    .locals 18

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    iget v2, v0, Lieb;->f:F

    .line 6
    .line 7
    iget-object v3, v0, Lieb;->a:Landroid/content/Context;

    .line 8
    .line 9
    const/high16 v4, 0x42c80000    # 100.0f

    .line 10
    .line 11
    mul-float/2addr v2, v4

    .line 12
    iget v5, v0, Lieb;->c:F

    .line 13
    .line 14
    mul-float/2addr v5, v4

    .line 15
    invoke-static {v5}, Ljava/lang/Math;->round(F)I

    .line 16
    .line 17
    .line 18
    move-result v4

    .line 19
    invoke-static {v2}, Ljava/lang/Math;->round(F)I

    .line 20
    .line 21
    .line 22
    move-result v2

    .line 23
    invoke-static {v3}, Lieb;->f(Landroid/content/Context;)Z

    .line 24
    .line 25
    .line 26
    move-result v5

    .line 27
    const-string v6, "Off"

    .line 28
    .line 29
    const-string v7, "On"

    .line 30
    .line 31
    const/4 v8, 0x1

    .line 32
    if-eq v8, v5, :cond_0

    .line 33
    .line 34
    move-object v5, v6

    .line 35
    goto :goto_0

    .line 36
    :cond_0
    move-object v5, v7

    .line 37
    :goto_0
    iget-object v9, v1, Liea;->b:Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

    .line 38
    .line 39
    iget-object v10, v9, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->c:Ljava/lang/String;

    .line 40
    .line 41
    iget-object v9, v9, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->h:Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;

    .line 42
    .line 43
    iget-object v9, v9, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;->c:Ljava/lang/String;

    .line 44
    .line 45
    invoke-static {}, Ltsh;->D()Z

    .line 46
    .line 47
    .line 48
    move-result v11

    .line 49
    invoke-virtual {v3}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 50
    .line 51
    .line 52
    move-result-object v3

    .line 53
    invoke-static {}, Lriw;->c()Landroid/content/res/Configuration;

    .line 54
    .line 55
    .line 56
    move-result-object v12

    .line 57
    if-eqz v12, :cond_1

    .line 58
    .line 59
    iget v12, v12, Landroid/content/res/Configuration;->orientation:I

    .line 60
    .line 61
    invoke-static {v12}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 62
    .line 63
    .line 64
    move-result-object v12

    .line 65
    goto :goto_1

    .line 66
    :cond_1
    const/4 v12, 0x0

    .line 67
    :goto_1
    if-nez v12, :cond_2

    .line 68
    .line 69
    invoke-virtual {v3}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 70
    .line 71
    .line 72
    move-result-object v3

    .line 73
    invoke-virtual {v3}, Landroid/content/res/Resources;->getConfiguration()Landroid/content/res/Configuration;

    .line 74
    .line 75
    .line 76
    move-result-object v3

    .line 77
    iget v3, v3, Landroid/content/res/Configuration;->orientation:I

    .line 78
    .line 79
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 80
    .line 81
    .line 82
    move-result-object v12

    .line 83
    :cond_2
    invoke-virtual {v12}, Ljava/lang/Integer;->intValue()I

    .line 84
    .line 85
    .line 86
    move-result v3

    .line 87
    if-eq v3, v8, :cond_4

    .line 88
    .line 89
    const/4 v13, 0x2

    .line 90
    if-eq v3, v13, :cond_3

    .line 91
    .line 92
    const-string v3, "_orientation"

    .line 93
    .line 94
    invoke-virtual {v12}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 95
    .line 96
    .line 97
    move-result-object v12

    .line 98
    invoke-virtual {v3, v12}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 99
    .line 100
    .line 101
    move-result-object v3

    .line 102
    goto :goto_2

    .line 103
    :cond_3
    const-string v3, "_land"

    .line 104
    .line 105
    goto :goto_2

    .line 106
    :cond_4
    const-string v3, "_port"

    .line 107
    .line 108
    :goto_2
    iget-object v12, v0, Lieb;->b:Lrrc;

    .line 109
    .line 110
    iget-boolean v13, v0, Lieb;->j:Z

    .line 111
    .line 112
    iget-boolean v14, v0, Lieb;->i:Z

    .line 113
    .line 114
    iget-boolean v15, v0, Lieb;->h:Z

    .line 115
    .line 116
    iget v0, v0, Lieb;->e:I

    .line 117
    .line 118
    move-object/from16 v8, p2

    .line 119
    .line 120
    iget-object v8, v8, Lqge;->m:Ljava/lang/String;

    .line 121
    .line 122
    iget-object v1, v1, Liea;->g:Lysr;

    .line 123
    .line 124
    move-object/from16 v16, v6

    .line 125
    .line 126
    new-instance v6, Ljava/lang/StringBuilder;

    .line 127
    .line 128
    move-object/from16 v17, v7

    .line 129
    .line 130
    const-string v7, "preview_"

    .line 131
    .line 132
    invoke-direct {v6, v7}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 133
    .line 134
    .line 135
    invoke-virtual {v6, v10}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 136
    .line 137
    .line 138
    const/16 v7, 0x5f

    .line 139
    .line 140
    invoke-virtual {v6, v7}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 141
    .line 142
    .line 143
    invoke-virtual {v6, v9}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 144
    .line 145
    .line 146
    invoke-virtual {v6, v7}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 147
    .line 148
    .line 149
    invoke-virtual {v6, v11}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 150
    .line 151
    .line 152
    invoke-virtual {v6, v7}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 153
    .line 154
    .line 155
    invoke-virtual {v6, v0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 156
    .line 157
    .line 158
    invoke-virtual {v6, v7}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 159
    .line 160
    .line 161
    invoke-virtual {v6, v8}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 162
    .line 163
    .line 164
    invoke-virtual {v6, v7}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 165
    .line 166
    .line 167
    check-cast v12, Lrvr;

    .line 168
    .line 169
    iget-object v0, v12, Lrvr;->c:Ljava/lang/String;

    .line 170
    .line 171
    invoke-virtual {v6, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 172
    .line 173
    .line 174
    const-string v0, "_sp"

    .line 175
    .line 176
    invoke-virtual {v6, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 177
    .line 178
    .line 179
    invoke-virtual {v6, v4}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 180
    .line 181
    .line 182
    const-string v0, "_khp"

    .line 183
    .line 184
    invoke-virtual {v6, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 185
    .line 186
    .line 187
    invoke-virtual {v6, v2}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 188
    .line 189
    .line 190
    const-string v0, "_mp"

    .line 191
    .line 192
    invoke-virtual {v6, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 193
    .line 194
    .line 195
    const/4 v0, 0x1

    .line 196
    if-eq v0, v15, :cond_5

    .line 197
    .line 198
    move-object/from16 v0, v16

    .line 199
    .line 200
    goto :goto_3

    .line 201
    :cond_5
    move-object/from16 v0, v17

    .line 202
    .line 203
    :goto_3
    invoke-virtual {v6, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 204
    .line 205
    .line 206
    const-string v0, "_cck"

    .line 207
    .line 208
    invoke-virtual {v6, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 209
    .line 210
    .line 211
    iget-object v0, v1, Lysr;->a:Ljava/lang/Object;

    .line 212
    .line 213
    check-cast v0, Ljava/lang/String;

    .line 214
    .line 215
    invoke-virtual {v6, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 216
    .line 217
    .line 218
    const-string v0, "_es"

    .line 219
    .line 220
    invoke-virtual {v6, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 221
    .line 222
    .line 223
    const-string v0, "Hide"

    .line 224
    .line 225
    const-string v1, "Show"

    .line 226
    .line 227
    const/4 v2, 0x1

    .line 228
    if-eq v2, v14, :cond_6

    .line 229
    .line 230
    move-object v4, v0

    .line 231
    goto :goto_4

    .line 232
    :cond_6
    move-object v4, v1

    .line 233
    :goto_4
    invoke-virtual {v6, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 234
    .line 235
    .line 236
    const-string v4, "_ls"

    .line 237
    .line 238
    invoke-virtual {v6, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 239
    .line 240
    .line 241
    if-ne v2, v13, :cond_7

    .line 242
    .line 243
    move-object v0, v1

    .line 244
    :cond_7
    invoke-virtual {v6, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 245
    .line 246
    .line 247
    const-string v0, "_jt"

    .line 248
    .line 249
    invoke-virtual {v6, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 250
    .line 251
    .line 252
    invoke-virtual {v6, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 253
    .line 254
    .line 255
    invoke-virtual {v6, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 256
    .line 257
    .line 258
    invoke-virtual {v6}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 259
    .line 260
    .line 261
    move-result-object v0

    .line 262
    invoke-static {v0}, Lslv;->a(Ljava/lang/String;)Ljava/lang/String;

    .line 263
    .line 264
    .line 265
    move-result-object v1

    .line 266
    invoke-static {v1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 267
    .line 268
    .line 269
    move-result-object v1

    .line 270
    sget-object v2, Lidw;->a:Lidw;

    .line 271
    .line 272
    iget-object v2, v2, Lidw;->b:Ljava/util/Map;

    .line 273
    .line 274
    const-string v3, ".png"

    .line 275
    .line 276
    invoke-virtual {v1, v3}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 277
    .line 278
    .line 279
    move-result-object v1

    .line 280
    invoke-interface {v2, v1, v0}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 281
    .line 282
    .line 283
    return-object v1
.end method
