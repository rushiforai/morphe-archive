.class public final Lotv;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field private static a:Landroid/content/Context;


# direct methods
.method public synthetic constructor <init>()V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public static declared-synchronized A(Landroid/content/Context;)V
    .locals 2

    .line 1
    const-class v0, Lotv;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    sget-object v1, Lotv;->a:Landroid/content/Context;

    .line 5
    .line 6
    if-nez v1, :cond_0

    .line 7
    .line 8
    sput-object p0, Lotv;->a:Landroid/content/Context;

    .line 9
    .line 10
    goto :goto_0

    .line 11
    :cond_0
    const-string p0, "DynamiteAppCtx"

    .line 12
    .line 13
    const-string v1, "Duplicated init of DynamiteApplicationContext"

    .line 14
    .line 15
    invoke-static {p0, v1}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 16
    .line 17
    .line 18
    :goto_0
    monitor-exit v0

    .line 19
    return-void

    .line 20
    :goto_1
    :try_start_1
    monitor-exit v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 21
    throw p0

    .line 22
    :catchall_0
    move-exception p0

    .line 23
    goto :goto_1
.end method

.method private static B(Landroid/content/Context;Landroid/view/View;I)Landroid/animation/Animator;
    .locals 1

    .line 1
    invoke-static {p0, p2}, Landroid/animation/AnimatorInflater;->loadAnimator(Landroid/content/Context;I)Landroid/animation/Animator;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    check-cast p0, Landroid/animation/ObjectAnimator;

    .line 6
    .line 7
    invoke-virtual {p0, p1}, Landroid/animation/ObjectAnimator;->setTarget(Ljava/lang/Object;)V

    .line 8
    .line 9
    .line 10
    new-instance p2, Ljava/util/ArrayList;

    .line 11
    .line 12
    invoke-direct {p2}, Ljava/util/ArrayList;-><init>()V

    .line 13
    .line 14
    .line 15
    new-instance v0, Lmxt;

    .line 16
    .line 17
    invoke-direct {v0, p2, p1}, Lmxt;-><init>(Ljava/util/List;Landroid/view/View;)V

    .line 18
    .line 19
    .line 20
    invoke-virtual {p0, v0}, Landroid/animation/ObjectAnimator;->addListener(Landroid/animation/Animator$AnimatorListener;)V

    .line 21
    .line 22
    .line 23
    new-instance p1, Lhth;

    .line 24
    .line 25
    const/16 v0, 0xf

    .line 26
    .line 27
    invoke-direct {p1, p2, v0}, Lhth;-><init>(Ljava/lang/Object;I)V

    .line 28
    .line 29
    .line 30
    invoke-virtual {p0, p1}, Landroid/animation/ObjectAnimator;->addUpdateListener(Landroid/animation/ValueAnimator$AnimatorUpdateListener;)V

    .line 31
    .line 32
    .line 33
    return-object p0
.end method

.method private static C(Landroid/view/View;)Landroid/view/View;
    .locals 1

    .line 1
    const v0, 0x7f0b0090

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    if-eqz v0, :cond_0

    .line 9
    .line 10
    move-object p0, v0

    .line 11
    :cond_0
    return-object p0
.end method

.method private static D([BI)I
    .locals 3

    .line 1
    aget-byte v0, p0, p1

    .line 2
    .line 3
    and-int/lit16 v0, v0, 0xff

    .line 4
    .line 5
    add-int/lit8 v1, p1, 0x1

    .line 6
    .line 7
    aget-byte v1, p0, v1

    .line 8
    .line 9
    and-int/lit16 v1, v1, 0xff

    .line 10
    .line 11
    add-int/lit8 v2, p1, 0x2

    .line 12
    .line 13
    aget-byte v2, p0, v2

    .line 14
    .line 15
    and-int/lit16 v2, v2, 0xff

    .line 16
    .line 17
    add-int/lit8 p1, p1, 0x3

    .line 18
    .line 19
    aget-byte p0, p0, p1

    .line 20
    .line 21
    and-int/lit16 p0, p0, 0xff

    .line 22
    .line 23
    shl-int/lit8 v1, v1, 0x8

    .line 24
    .line 25
    or-int/2addr v0, v1

    .line 26
    shl-int/lit8 v2, v2, 0x10

    .line 27
    .line 28
    or-int/2addr v0, v2

    .line 29
    shl-int/lit8 p0, p0, 0x18

    .line 30
    .line 31
    or-int/2addr v0, p0

    .line 32
    return v0
.end method

.method private static E([BI)J
    .locals 1

    .line 1
    const/16 v0, 0x8

    .line 2
    .line 3
    invoke-static {p0, p1, v0}, Ljava/nio/ByteBuffer;->wrap([BII)Ljava/nio/ByteBuffer;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    sget-object p1, Ljava/nio/ByteOrder;->LITTLE_ENDIAN:Ljava/nio/ByteOrder;

    .line 8
    .line 9
    invoke-virtual {p0, p1}, Ljava/nio/ByteBuffer;->order(Ljava/nio/ByteOrder;)Ljava/nio/ByteBuffer;

    .line 10
    .line 11
    .line 12
    invoke-virtual {p0}, Ljava/nio/ByteBuffer;->getLong()J

    .line 13
    .line 14
    .line 15
    move-result-wide p0

    .line 16
    return-wide p0
.end method

.method private static F([BIJJ[J)V
    .locals 6

    .line 1
    invoke-static {p0, p1}, Lotv;->E([BI)J

    .line 2
    .line 3
    .line 4
    move-result-wide v0

    .line 5
    add-long/2addr p2, v0

    .line 6
    add-long/2addr p4, p2

    .line 7
    add-int/lit8 v0, p1, 0x18

    .line 8
    .line 9
    add-int/lit8 v1, p1, 0x10

    .line 10
    .line 11
    add-int/lit8 p1, p1, 0x8

    .line 12
    .line 13
    invoke-static {p0, p1}, Lotv;->E([BI)J

    .line 14
    .line 15
    .line 16
    move-result-wide v2

    .line 17
    invoke-static {p0, v1}, Lotv;->E([BI)J

    .line 18
    .line 19
    .line 20
    move-result-wide v4

    .line 21
    invoke-static {p0, v0}, Lotv;->E([BI)J

    .line 22
    .line 23
    .line 24
    move-result-wide p0

    .line 25
    add-long/2addr p4, p0

    .line 26
    add-long/2addr v2, p2

    .line 27
    add-long/2addr v2, v4

    .line 28
    const/16 v0, 0x15

    .line 29
    .line 30
    invoke-static {p4, p5, v0}, Ljava/lang/Long;->rotateRight(JI)J

    .line 31
    .line 32
    .line 33
    move-result-wide p4

    .line 34
    const/16 v0, 0x2c

    .line 35
    .line 36
    invoke-static {v2, v3, v0}, Ljava/lang/Long;->rotateRight(JI)J

    .line 37
    .line 38
    .line 39
    move-result-wide v0

    .line 40
    add-long/2addr p4, v0

    .line 41
    const/4 v0, 0x0

    .line 42
    add-long/2addr v2, p0

    .line 43
    aput-wide v2, p6, v0

    .line 44
    .line 45
    add-long/2addr p4, p2

    .line 46
    const/4 p0, 0x1

    .line 47
    aput-wide p4, p6, p0

    .line 48
    .line 49
    return-void
.end method

.method public static a(Landroid/content/Context;Landroid/view/inputmethod/EditorInfo;)Loue;
    .locals 3

    .line 1
    sget-object v0, Lotw;->a:Lomh;

    .line 2
    .line 3
    sget-object v0, Lotw;->c:Lomh;

    .line 4
    .line 5
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    check-cast v0, Ljava/lang/Boolean;

    .line 10
    .line 11
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 12
    .line 13
    .line 14
    move-result v0

    .line 15
    if-nez v0, :cond_0

    .line 16
    .line 17
    invoke-static {p0}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    const v1, 0x7f140ab9

    .line 22
    .line 23
    .line 24
    const/4 v2, 0x0

    .line 25
    invoke-virtual {v0, v1, v2}, Lcgm;->x(IZ)Z

    .line 26
    .line 27
    .line 28
    move-result v0

    .line 29
    if-eqz v0, :cond_2

    .line 30
    .line 31
    :cond_0
    sget v0, Lotx;->a:I

    .line 32
    .line 33
    if-eqz p1, :cond_2

    .line 34
    .line 35
    invoke-static {p1}, Lodi;->n(Landroid/view/inputmethod/EditorInfo;)Ljava/lang/String;

    .line 36
    .line 37
    .line 38
    move-result-object p1

    .line 39
    if-eqz p1, :cond_2

    .line 40
    .line 41
    const-string v0, "com.whatsapp"

    .line 42
    .line 43
    invoke-static {p1, v0}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 44
    .line 45
    .line 46
    move-result v0

    .line 47
    if-nez v0, :cond_1

    .line 48
    .line 49
    const-string v0, "com.whatsapp."

    .line 50
    .line 51
    invoke-virtual {p1, v0}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 52
    .line 53
    .line 54
    move-result p1

    .line 55
    if-eqz p1, :cond_2

    .line 56
    .line 57
    :cond_1
    new-instance p1, Loud;

    .line 58
    .line 59
    invoke-direct {p1, p0}, Loud;-><init>(Landroid/content/Context;)V

    .line 60
    .line 61
    .line 62
    goto :goto_0

    .line 63
    :cond_2
    sget-object p1, Lotw;->b:Lomh;

    .line 64
    .line 65
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 66
    .line 67
    .line 68
    move-result-object p1

    .line 69
    check-cast p1, Ljava/lang/String;

    .line 70
    .line 71
    invoke-virtual {p1}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 72
    .line 73
    .line 74
    move-result-object p1

    .line 75
    invoke-virtual {p1}, Ljava/lang/String;->isEmpty()Z

    .line 76
    .line 77
    .line 78
    move-result p1

    .line 79
    if-nez p1, :cond_3

    .line 80
    .line 81
    new-instance p1, Loty;

    .line 82
    .line 83
    invoke-direct {p1, p0}, Loty;-><init>(Landroid/content/Context;)V

    .line 84
    .line 85
    .line 86
    goto :goto_0

    .line 87
    :cond_3
    new-instance p1, Loua;

    .line 88
    .line 89
    invoke-direct {p1, p0}, Loua;-><init>(Landroid/content/Context;)V

    .line 90
    .line 91
    .line 92
    :goto_0
    return-object p1
.end method

.method public static synthetic b(I)Ljava/lang/String;
    .locals 1

    .line 1
    const/4 v0, 0x1

    .line 2
    if-eq p0, v0, :cond_0

    .line 3
    .line 4
    const-string p0, "IMAGE"

    .line 5
    .line 6
    goto :goto_0

    .line 7
    :cond_0
    const-string p0, "TEXT"

    .line 8
    .line 9
    :goto_0
    return-object p0
.end method

.method public static c()Z
    .locals 2

    .line 1
    sget-object v0, Lotb;->a:Lj$/time/Duration;

    .line 2
    .line 3
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 4
    .line 5
    const/16 v1, 0x23

    .line 6
    .line 7
    if-lt v0, v1, :cond_0

    .line 8
    .line 9
    const/4 v0, 0x1

    .line 10
    goto :goto_0

    .line 11
    :cond_0
    const/4 v0, 0x0

    .line 12
    :goto_0
    return v0
.end method

.method public static final d(Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorKeyboard;)Landroid/graphics/PointF;
    .locals 5

    .line 1
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorKeyboard;->E()Loow;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    const/4 v1, 0x0

    .line 6
    if-eqz v0, :cond_0

    .line 7
    .line 8
    iget-object v0, v0, Loow;->a:Landroid/graphics/PointF;

    .line 9
    .line 10
    goto :goto_0

    .line 11
    :cond_0
    move-object v0, v1

    .line 12
    :goto_0
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorKeyboard;->E()Loow;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    if-eqz p0, :cond_1

    .line 17
    .line 18
    iget-object v1, p0, Loow;->b:Landroid/graphics/PointF;

    .line 19
    .line 20
    :cond_1
    const/high16 p0, 0x40000000    # 2.0f

    .line 21
    .line 22
    if-eqz v0, :cond_2

    .line 23
    .line 24
    if-eqz v1, :cond_2

    .line 25
    .line 26
    new-instance v2, Landroid/graphics/PointF;

    .line 27
    .line 28
    iget v3, v0, Landroid/graphics/PointF;->x:F

    .line 29
    .line 30
    iget v4, v1, Landroid/graphics/PointF;->x:F

    .line 31
    .line 32
    add-float/2addr v3, v4

    .line 33
    div-float/2addr v3, p0

    .line 34
    iget v0, v0, Landroid/graphics/PointF;->y:F

    .line 35
    .line 36
    iget v1, v1, Landroid/graphics/PointF;->y:F

    .line 37
    .line 38
    add-float/2addr v0, v1

    .line 39
    div-float/2addr v0, p0

    .line 40
    invoke-direct {v2, v3, v0}, Landroid/graphics/PointF;-><init>(FF)V

    .line 41
    .line 42
    .line 43
    goto :goto_1

    .line 44
    :cond_2
    new-instance v2, Landroid/graphics/PointF;

    .line 45
    .line 46
    invoke-static {}, Ltsh;->w()I

    .line 47
    .line 48
    .line 49
    move-result v0

    .line 50
    int-to-float v0, v0

    .line 51
    div-float/2addr v0, p0

    .line 52
    invoke-static {}, Ltsh;->u()I

    .line 53
    .line 54
    .line 55
    move-result v1

    .line 56
    int-to-float v1, v1

    .line 57
    div-float/2addr v1, p0

    .line 58
    invoke-direct {v2, v0, v1}, Landroid/graphics/PointF;-><init>(FF)V

    .line 59
    .line 60
    .line 61
    :goto_1
    return-object v2
.end method

.method public static final e(Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorKeyboard;Lpfx;)V
    .locals 3

    .line 1
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorKeyboard;->m:Ljava/lang/Integer;

    .line 2
    .line 3
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorKeyboard;->T()Z

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    iget-boolean v1, p0, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorKeyboard;->l:Z

    .line 10
    .line 11
    if-eqz v1, :cond_0

    .line 12
    .line 13
    if-eqz v0, :cond_0

    .line 14
    .line 15
    invoke-virtual {p1}, Lpfx;->a()I

    .line 16
    .line 17
    .line 18
    move-result v1

    .line 19
    invoke-virtual {p1}, Lpfx;->b()I

    .line 20
    .line 21
    .line 22
    move-result p1

    .line 23
    invoke-virtual {v0}, Ljava/lang/Integer;->intValue()I

    .line 24
    .line 25
    .line 26
    move-result v2

    .line 27
    if-eq p1, v2, :cond_0

    .line 28
    .line 29
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorKeyboard;->p:Lpfg;

    .line 30
    .line 31
    if-eqz p0, :cond_0

    .line 32
    .line 33
    invoke-virtual {v0}, Ljava/lang/Integer;->intValue()I

    .line 34
    .line 35
    .line 36
    move-result p1

    .line 37
    invoke-interface {p0, p1, v1}, Lpfg;->F(II)V

    .line 38
    .line 39
    .line 40
    :cond_0
    return-void
.end method

.method public static final f(Landroid/view/MotionEvent;)I
    .locals 1

    .line 1
    invoke-virtual {p0}, Landroid/view/MotionEvent;->getActionIndex()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    invoke-virtual {p0, v0}, Landroid/view/MotionEvent;->getPointerId(I)I

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    return p0
.end method

.method public static g(Lcom/airbnb/lottie/LottieAnimationView;Ljava/lang/String;Landroid/content/res/ColorStateList;Landroid/graphics/PorterDuff$Mode;)V
    .locals 3

    .line 1
    if-eqz p2, :cond_0

    .line 2
    .line 3
    new-instance v0, Ldgw;

    .line 4
    .line 5
    const-string v1, "**"

    .line 6
    .line 7
    filled-new-array {v1, p1, v1}, [Ljava/lang/String;

    .line 8
    .line 9
    .line 10
    move-result-object p1

    .line 11
    invoke-direct {v0, p1}, Ldgw;-><init>([Ljava/lang/String;)V

    .line 12
    .line 13
    .line 14
    sget-object p1, Ldes;->K:Landroid/graphics/ColorFilter;

    .line 15
    .line 16
    new-instance v1, Ldkq;

    .line 17
    .line 18
    new-instance v2, Landroid/graphics/PorterDuffColorFilter;

    .line 19
    .line 20
    invoke-virtual {p2}, Landroid/content/res/ColorStateList;->getDefaultColor()I

    .line 21
    .line 22
    .line 23
    move-result p2

    .line 24
    invoke-direct {v2, p2, p3}, Landroid/graphics/PorterDuffColorFilter;-><init>(ILandroid/graphics/PorterDuff$Mode;)V

    .line 25
    .line 26
    .line 27
    invoke-direct {v1, v2}, Ldkq;-><init>(Ljava/lang/Object;)V

    .line 28
    .line 29
    .line 30
    invoke-virtual {p0, v0, p1, v1}, Lcom/airbnb/lottie/LottieAnimationView;->b(Ldgw;Ljava/lang/Object;Ldkq;)V

    .line 31
    .line 32
    .line 33
    :cond_0
    return-void
.end method

.method public static h(Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;)Landroid/animation/Animator;
    .locals 2

    .line 1
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->getContext()Landroid/content/Context;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    const v1, 0x7f02000b

    .line 6
    .line 7
    .line 8
    invoke-static {v0, p0, v1}, Lotv;->B(Landroid/content/Context;Landroid/view/View;I)Landroid/animation/Animator;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    return-object p0
.end method

.method public static i(Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;I)Landroid/animation/Animator;
    .locals 6

    .line 1
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->getResources()Landroid/content/res/Resources;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    const v1, 0x7f0c0004

    .line 6
    .line 7
    .line 8
    invoke-virtual {v0, v1}, Landroid/content/res/Resources;->getInteger(I)I

    .line 9
    .line 10
    .line 11
    move-result v0

    .line 12
    const/4 v1, 0x0

    .line 13
    filled-new-array {v1, p1}, [I

    .line 14
    .line 15
    .line 16
    move-result-object v2

    .line 17
    invoke-static {v2}, Landroid/animation/ValueAnimator;->ofInt([I)Landroid/animation/ValueAnimator;

    .line 18
    .line 19
    .line 20
    move-result-object v2

    .line 21
    new-instance v3, Ljava/util/ArrayList;

    .line 22
    .line 23
    invoke-direct {v3}, Ljava/util/ArrayList;-><init>()V

    .line 24
    .line 25
    .line 26
    int-to-long v4, p1

    .line 27
    invoke-virtual {v2, v4, v5}, Landroid/animation/ValueAnimator;->setDuration(J)Landroid/animation/ValueAnimator;

    .line 28
    .line 29
    .line 30
    new-instance v4, Lmxs;

    .line 31
    .line 32
    invoke-direct {v4, p0, v3, p1, v0}, Lmxs;-><init>(Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;Ljava/util/List;II)V

    .line 33
    .line 34
    .line 35
    invoke-virtual {v2, v4}, Landroid/animation/ValueAnimator;->addListener(Landroid/animation/Animator$AnimatorListener;)V

    .line 36
    .line 37
    .line 38
    new-instance p1, Lmxr;

    .line 39
    .line 40
    invoke-direct {p1, p0, v3, v0, v1}, Lmxr;-><init>(Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;Ljava/util/List;II)V

    .line 41
    .line 42
    .line 43
    invoke-virtual {v2, p1}, Landroid/animation/ValueAnimator;->addUpdateListener(Landroid/animation/ValueAnimator$AnimatorUpdateListener;)V

    .line 44
    .line 45
    .line 46
    return-object v2
.end method

.method public static j(Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;)Landroid/animation/Animator;
    .locals 2

    .line 1
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->getResources()Landroid/content/res/Resources;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    const v1, 0x7f0c0007

    .line 6
    .line 7
    .line 8
    invoke-virtual {v0, v1}, Landroid/content/res/Resources;->getInteger(I)I

    .line 9
    .line 10
    .line 11
    move-result v0

    .line 12
    invoke-static {p0, v0}, Lotv;->i(Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;I)Landroid/animation/Animator;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    return-object p0
.end method

.method public static k(Landroid/view/View;)Landroid/animation/Animator;
    .locals 2

    .line 1
    invoke-virtual {p0}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-static {p0}, Lotv;->C(Landroid/view/View;)Landroid/view/View;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    const v1, 0x7f02000b

    .line 10
    .line 11
    .line 12
    invoke-static {v0, p0, v1}, Lotv;->B(Landroid/content/Context;Landroid/view/View;I)Landroid/animation/Animator;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    return-object p0
.end method

.method public static l(Landroid/view/View;)Landroid/animation/Animator;
    .locals 2

    .line 1
    invoke-virtual {p0}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-static {p0}, Lotv;->C(Landroid/view/View;)Landroid/view/View;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    const v1, 0x7f02000c

    .line 10
    .line 11
    .line 12
    invoke-static {v0, p0, v1}, Lotv;->B(Landroid/content/Context;Landroid/view/View;I)Landroid/animation/Animator;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    return-object p0
.end method

.method public static m(Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;F)V
    .locals 4

    .line 1
    iget v0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->d:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    :goto_0
    if-ge v1, v0, :cond_2

    .line 5
    .line 6
    invoke-virtual {p0, v1}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->s(I)Landroid/view/View;

    .line 7
    .line 8
    .line 9
    move-result-object v2

    .line 10
    if-eqz v2, :cond_1

    .line 11
    .line 12
    const v3, 0x7f0b0084

    .line 13
    .line 14
    .line 15
    invoke-virtual {v2, v3}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 16
    .line 17
    .line 18
    move-result-object v3

    .line 19
    if-eqz v3, :cond_0

    .line 20
    .line 21
    invoke-virtual {v3, p1}, Landroid/view/View;->setAlpha(F)V

    .line 22
    .line 23
    .line 24
    :cond_0
    invoke-static {v2, p1}, Lotv;->n(Landroid/view/View;F)V

    .line 25
    .line 26
    .line 27
    :cond_1
    add-int/lit8 v1, v1, 0x1

    .line 28
    .line 29
    goto :goto_0

    .line 30
    :cond_2
    return-void
.end method

.method public static n(Landroid/view/View;F)V
    .locals 2

    .line 1
    instance-of v0, p0, Landroid/view/ViewGroup;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    check-cast p0, Landroid/view/ViewGroup;

    .line 6
    .line 7
    const-class v0, Landroid/view/SurfaceView;

    .line 8
    .line 9
    const/4 v1, 0x0

    .line 10
    invoke-static {p0, v0, v1}, Ltrw;->o(Landroid/view/View;Ljava/lang/Class;Ljava/util/function/Predicate;)Lwyx;

    .line 11
    .line 12
    .line 13
    move-result-object p0

    .line 14
    invoke-static {p0, p1}, Lotv;->o(Ljava/util/List;F)V

    .line 15
    .line 16
    .line 17
    :cond_0
    return-void
.end method

.method public static o(Ljava/util/List;F)V
    .locals 1

    .line 1
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    check-cast v0, Landroid/view/SurfaceView;

    .line 16
    .line 17
    invoke-virtual {v0, p1}, Landroid/view/SurfaceView;->setAlpha(F)V

    .line 18
    .line 19
    .line 20
    goto :goto_0

    .line 21
    :cond_0
    return-void
.end method

.method public static p(Lqge;Lqge;)Z
    .locals 0

    .line 1
    if-eq p0, p1, :cond_0

    .line 2
    .line 3
    sget-object p1, Lmvf;->a:Lqge;

    .line 4
    .line 5
    if-ne p0, p1, :cond_0

    .line 6
    .line 7
    const/4 p0, 0x1

    .line 8
    goto :goto_0

    .line 9
    :cond_0
    const/4 p0, 0x0

    .line 10
    :goto_0
    return p0
.end method

.method public static q(Lqge;Lqge;)Z
    .locals 0

    .line 1
    if-eq p0, p1, :cond_0

    .line 2
    .line 3
    sget-object p0, Lmvf;->a:Lqge;

    .line 4
    .line 5
    if-ne p1, p0, :cond_0

    .line 6
    .line 7
    const/4 p0, 0x1

    .line 8
    goto :goto_0

    .line 9
    :cond_0
    const/4 p0, 0x0

    .line 10
    :goto_0
    return p0
.end method

.method public static r(Landroid/view/View;)Lmtg;
    .locals 1

    .line 1
    if-eqz p0, :cond_0

    .line 2
    .line 3
    const v0, 0x7f0b067b

    .line 4
    .line 5
    .line 6
    invoke-virtual {p0, v0}, Landroid/view/View;->getTag(I)Ljava/lang/Object;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    instance-of v0, p0, Lmtg;

    .line 11
    .line 12
    if-eqz v0, :cond_0

    .line 13
    .line 14
    check-cast p0, Lmtg;

    .line 15
    .line 16
    goto :goto_0

    .line 17
    :cond_0
    const/4 p0, 0x0

    .line 18
    :goto_0
    return-object p0
.end method

.method public static synthetic s(Lmsa;[Lmsa;[ZILjava/lang/String;)Z
    .locals 2

    .line 1
    aget-boolean v0, p2, p3

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    if-nez v0, :cond_0

    .line 5
    .line 6
    :try_start_0
    invoke-static {p4}, Lmsa;->a(Ljava/lang/String;)Lmsa;

    .line 7
    .line 8
    .line 9
    move-result-object p4

    .line 10
    aput-object p4, p1, p3
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 11
    .line 12
    :catchall_0
    aput-boolean v1, p2, p3

    .line 13
    .line 14
    :cond_0
    const/4 p2, 0x0

    .line 15
    if-eqz p1, :cond_1

    .line 16
    .line 17
    aget-object p1, p1, p3

    .line 18
    .line 19
    if-eq p0, p1, :cond_2

    .line 20
    .line 21
    :cond_1
    move v1, p2

    .line 22
    :cond_2
    return v1
.end method

.method public static final t(Landroid/net/Uri;)Ljava/lang/String;
    .locals 0

    .line 1
    invoke-virtual {p0}, Landroid/net/Uri;->getPath()Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public static synthetic u(Ljava/io/FileInputStream;)Ljava/nio/channels/FileChannel;
    .locals 0

    .line 1
    invoke-virtual {p0}, Ljava/io/FileInputStream;->getChannel()Ljava/nio/channels/FileChannel;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-static {p0}, Lj$/nio/channels/DesugarChannels;->convertMaybeLegacyFileChannelFromLibrary(Ljava/nio/channels/FileChannel;)Ljava/nio/channels/FileChannel;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    return-object p0
.end method

.method public static v(Lmqo;)[[[F
    .locals 16

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    invoke-virtual {v0}, Lmqo;->size()I

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    new-array v1, v1, [[[F

    .line 8
    .line 9
    const/4 v2, 0x0

    .line 10
    const-wide/16 v3, -0x1

    .line 11
    .line 12
    move v5, v2

    .line 13
    move-wide v6, v3

    .line 14
    :goto_0
    invoke-virtual {v0}, Lmqo;->size()I

    .line 15
    .line 16
    .line 17
    move-result v8

    .line 18
    if-ge v5, v8, :cond_3

    .line 19
    .line 20
    cmp-long v8, v6, v3

    .line 21
    .line 22
    if-nez v8, :cond_1

    .line 23
    .line 24
    invoke-virtual {v0, v2}, Lmqo;->get(I)Ljava/lang/Object;

    .line 25
    .line 26
    .line 27
    move-result-object v6

    .line 28
    check-cast v6, Lmqn;

    .line 29
    .line 30
    invoke-virtual {v6}, Lmqn;->g()Z

    .line 31
    .line 32
    .line 33
    move-result v6

    .line 34
    if-nez v6, :cond_0

    .line 35
    .line 36
    invoke-virtual {v0, v2}, Lmqo;->get(I)Ljava/lang/Object;

    .line 37
    .line 38
    .line 39
    move-result-object v6

    .line 40
    check-cast v6, Lmqn;

    .line 41
    .line 42
    invoke-virtual {v6, v2}, Lmqn;->b(I)Lmqm;

    .line 43
    .line 44
    .line 45
    move-result-object v6

    .line 46
    iget-wide v6, v6, Lmqm;->c:J

    .line 47
    .line 48
    goto :goto_1

    .line 49
    :cond_0
    move-wide v6, v3

    .line 50
    :cond_1
    :goto_1
    invoke-virtual {v0, v5}, Lmqo;->get(I)Ljava/lang/Object;

    .line 51
    .line 52
    .line 53
    move-result-object v8

    .line 54
    check-cast v8, Lmqn;

    .line 55
    .line 56
    invoke-virtual {v8}, Lmqn;->a()I

    .line 57
    .line 58
    .line 59
    move-result v9

    .line 60
    const/4 v10, 0x2

    .line 61
    new-array v11, v10, [I

    .line 62
    .line 63
    const/4 v12, 0x1

    .line 64
    const/4 v13, 0x4

    .line 65
    aput v13, v11, v12

    .line 66
    .line 67
    aput v9, v11, v2

    .line 68
    .line 69
    sget-object v9, Ljava/lang/Float;->TYPE:Ljava/lang/Class;

    .line 70
    .line 71
    invoke-static {v9, v11}, Ljava/lang/reflect/Array;->newInstance(Ljava/lang/Class;[I)Ljava/lang/Object;

    .line 72
    .line 73
    .line 74
    move-result-object v9

    .line 75
    check-cast v9, [[F

    .line 76
    .line 77
    move v11, v2

    .line 78
    :goto_2
    invoke-virtual {v8}, Lmqn;->a()I

    .line 79
    .line 80
    .line 81
    move-result v13

    .line 82
    if-ge v11, v13, :cond_2

    .line 83
    .line 84
    invoke-virtual {v8, v11}, Lmqn;->b(I)Lmqm;

    .line 85
    .line 86
    .line 87
    move-result-object v13

    .line 88
    aget-object v14, v9, v11

    .line 89
    .line 90
    iget v15, v13, Lmqm;->a:F

    .line 91
    .line 92
    aput v15, v14, v2

    .line 93
    .line 94
    iget v15, v13, Lmqm;->b:F

    .line 95
    .line 96
    aput v15, v14, v12

    .line 97
    .line 98
    iget-wide v2, v13, Lmqm;->c:J

    .line 99
    .line 100
    sub-long/2addr v2, v6

    .line 101
    long-to-float v2, v2

    .line 102
    aput v2, v14, v10

    .line 103
    .line 104
    const/4 v2, 0x3

    .line 105
    iget v3, v13, Lmqm;->d:F

    .line 106
    .line 107
    aput v3, v14, v2

    .line 108
    .line 109
    add-int/lit8 v11, v11, 0x1

    .line 110
    .line 111
    const/4 v2, 0x0

    .line 112
    goto :goto_2

    .line 113
    :cond_2
    aput-object v9, v1, v5

    .line 114
    .line 115
    add-int/lit8 v5, v5, 0x1

    .line 116
    .line 117
    const/4 v2, 0x0

    .line 118
    const-wide/16 v3, -0x1

    .line 119
    .line 120
    goto :goto_0

    .line 121
    :cond_3
    return-object v1
.end method

.method public static w(Landroid/content/Context;Ljava/lang/Throwable;)V
    .locals 1

    .line 1
    :try_start_0
    invoke-static {p0}, Llqe;->av(Ljava/lang/Object;)V

    .line 2
    .line 3
    .line 4
    invoke-static {p1}, Llqe;->av(Ljava/lang/Object;)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 5
    .line 6
    .line 7
    goto :goto_0

    .line 8
    :catch_0
    move-exception p0

    .line 9
    const-string p1, "CrashUtils"

    .line 10
    .line 11
    const-string v0, "Error adding exception to DropBox!"

    .line 12
    .line 13
    invoke-static {p1, v0, p0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 14
    .line 15
    .line 16
    :goto_0
    return-void
.end method

.method public static x([II)Z
    .locals 3

    .line 1
    const/4 v0, 0x0

    .line 2
    move v1, v0

    .line 3
    :goto_0
    array-length v2, p0

    .line 4
    if-ge v1, v2, :cond_1

    .line 5
    .line 6
    aget v2, p0, v1

    .line 7
    .line 8
    if-ne v2, p1, :cond_0

    .line 9
    .line 10
    const/4 v0, 0x1

    .line 11
    goto :goto_1

    .line 12
    :cond_0
    add-int/lit8 v1, v1, 0x1

    .line 13
    .line 14
    goto :goto_0

    .line 15
    :cond_1
    :goto_1
    return v0
.end method

.method public static y([B)J
    .locals 30

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    array-length v7, v0

    .line 4
    const/16 v1, 0x20

    .line 5
    .line 6
    const/16 v8, 0x25

    .line 7
    .line 8
    const/16 v2, 0x12

    .line 9
    .line 10
    const/16 v3, 0x1e

    .line 11
    .line 12
    const/16 v4, 0x2b

    .line 13
    .line 14
    const/4 v5, 0x2

    .line 15
    const/16 v6, 0x10

    .line 16
    .line 17
    const/16 v9, 0x8

    .line 18
    .line 19
    const-wide v10, -0x4b6d499041670d8dL    # -1.9079014105469082E-55

    .line 20
    .line 21
    .line 22
    .line 23
    .line 24
    const-wide v12, -0x651e95c4d06fbfb1L    # -3.35749372464804E-179

    .line 25
    .line 26
    .line 27
    .line 28
    .line 29
    const/16 v14, 0x2f

    .line 30
    .line 31
    const/4 v15, 0x0

    .line 32
    if-gt v7, v1, :cond_3

    .line 33
    .line 34
    if-gt v7, v6, :cond_2

    .line 35
    .line 36
    if-lt v7, v9, :cond_0

    .line 37
    .line 38
    shl-int/lit8 v1, v7, 0x1

    .line 39
    .line 40
    int-to-long v1, v1

    .line 41
    add-long/2addr v1, v12

    .line 42
    invoke-static {v0, v15}, Lotv;->E([BI)J

    .line 43
    .line 44
    .line 45
    move-result-wide v3

    .line 46
    add-long/2addr v3, v12

    .line 47
    add-int/lit8 v7, v7, -0x8

    .line 48
    .line 49
    invoke-static {v0, v7}, Lotv;->E([BI)J

    .line 50
    .line 51
    .line 52
    move-result-wide v5

    .line 53
    invoke-static {v5, v6, v8}, Ljava/lang/Long;->rotateRight(JI)J

    .line 54
    .line 55
    .line 56
    move-result-wide v7

    .line 57
    mul-long/2addr v7, v1

    .line 58
    const/16 v0, 0x19

    .line 59
    .line 60
    invoke-static {v3, v4, v0}, Ljava/lang/Long;->rotateRight(JI)J

    .line 61
    .line 62
    .line 63
    move-result-wide v9

    .line 64
    add-long/2addr v9, v5

    .line 65
    add-long/2addr v7, v3

    .line 66
    mul-long/2addr v9, v1

    .line 67
    xor-long/2addr v7, v9

    .line 68
    mul-long/2addr v7, v1

    .line 69
    ushr-long v3, v7, v14

    .line 70
    .line 71
    xor-long/2addr v7, v3

    .line 72
    xor-long/2addr v9, v7

    .line 73
    mul-long/2addr v9, v1

    .line 74
    ushr-long v3, v9, v14

    .line 75
    .line 76
    xor-long/2addr v9, v3

    .line 77
    mul-long v12, v9, v1

    .line 78
    .line 79
    return-wide v12

    .line 80
    :cond_0
    const/4 v1, 0x4

    .line 81
    if-lt v7, v1, :cond_1

    .line 82
    .line 83
    shl-int/lit8 v1, v7, 0x1

    .line 84
    .line 85
    int-to-long v1, v1

    .line 86
    add-long/2addr v1, v12

    .line 87
    invoke-static {v0, v15}, Lotv;->D([BI)I

    .line 88
    .line 89
    .line 90
    move-result v3

    .line 91
    int-to-long v3, v3

    .line 92
    add-int/lit8 v5, v7, -0x4

    .line 93
    .line 94
    invoke-static {v0, v5}, Lotv;->D([BI)I

    .line 95
    .line 96
    .line 97
    move-result v0

    .line 98
    int-to-long v5, v0

    .line 99
    int-to-long v7, v7

    .line 100
    const-wide v9, 0xffffffffL

    .line 101
    .line 102
    .line 103
    .line 104
    .line 105
    and-long/2addr v3, v9

    .line 106
    const/4 v0, 0x3

    .line 107
    shl-long/2addr v3, v0

    .line 108
    add-long/2addr v7, v3

    .line 109
    const-wide v3, 0xffffffffL

    .line 110
    .line 111
    .line 112
    .line 113
    .line 114
    and-long/2addr v5, v3

    .line 115
    xor-long/2addr v7, v5

    .line 116
    mul-long/2addr v7, v1

    .line 117
    ushr-long v3, v7, v14

    .line 118
    .line 119
    xor-long/2addr v7, v3

    .line 120
    xor-long/2addr v5, v7

    .line 121
    mul-long/2addr v5, v1

    .line 122
    ushr-long v3, v5, v14

    .line 123
    .line 124
    xor-long/2addr v5, v3

    .line 125
    mul-long v12, v5, v1

    .line 126
    .line 127
    return-wide v12

    .line 128
    :cond_1
    if-lez v7, :cond_5

    .line 129
    .line 130
    aget-byte v1, v0, v15

    .line 131
    .line 132
    shr-int/lit8 v2, v7, 0x1

    .line 133
    .line 134
    aget-byte v2, v0, v2

    .line 135
    .line 136
    add-int/lit8 v3, v7, -0x1

    .line 137
    .line 138
    aget-byte v0, v0, v3

    .line 139
    .line 140
    and-int/lit16 v1, v1, 0xff

    .line 141
    .line 142
    and-int/lit16 v2, v2, 0xff

    .line 143
    .line 144
    shl-int/2addr v2, v9

    .line 145
    and-int/lit16 v0, v0, 0xff

    .line 146
    .line 147
    add-int/2addr v1, v2

    .line 148
    int-to-long v1, v1

    .line 149
    mul-long/2addr v1, v12

    .line 150
    shl-int/2addr v0, v5

    .line 151
    add-int/2addr v7, v0

    .line 152
    int-to-long v3, v7

    .line 153
    const-wide v5, -0x3c5a37a36834ced9L    # -7.848031385787155E17

    .line 154
    .line 155
    .line 156
    .line 157
    .line 158
    mul-long/2addr v3, v5

    .line 159
    xor-long/2addr v1, v3

    .line 160
    ushr-long v3, v1, v14

    .line 161
    .line 162
    xor-long/2addr v1, v3

    .line 163
    mul-long/2addr v12, v1

    .line 164
    return-wide v12

    .line 165
    :cond_2
    invoke-static {v0, v15}, Lotv;->E([BI)J

    .line 166
    .line 167
    .line 168
    move-result-wide v5

    .line 169
    mul-long/2addr v5, v10

    .line 170
    invoke-static {v0, v9}, Lotv;->E([BI)J

    .line 171
    .line 172
    .line 173
    move-result-wide v8

    .line 174
    add-int/lit8 v1, v7, -0x8

    .line 175
    .line 176
    invoke-static {v0, v1}, Lotv;->E([BI)J

    .line 177
    .line 178
    .line 179
    move-result-wide v10

    .line 180
    shl-int/lit8 v1, v7, 0x1

    .line 181
    .line 182
    move-wide/from16 v16, v12

    .line 183
    .line 184
    int-to-long v12, v1

    .line 185
    add-long v12, v12, v16

    .line 186
    .line 187
    mul-long/2addr v10, v12

    .line 188
    add-int/lit8 v7, v7, -0x10

    .line 189
    .line 190
    invoke-static {v0, v7}, Lotv;->E([BI)J

    .line 191
    .line 192
    .line 193
    move-result-wide v0

    .line 194
    mul-long v0, v0, v16

    .line 195
    .line 196
    move/from16 v18, v14

    .line 197
    .line 198
    add-long v14, v5, v8

    .line 199
    .line 200
    invoke-static {v14, v15, v4}, Ljava/lang/Long;->rotateRight(JI)J

    .line 201
    .line 202
    .line 203
    move-result-wide v14

    .line 204
    invoke-static {v10, v11, v3}, Ljava/lang/Long;->rotateRight(JI)J

    .line 205
    .line 206
    .line 207
    move-result-wide v3

    .line 208
    add-long/2addr v14, v3

    .line 209
    add-long v8, v8, v16

    .line 210
    .line 211
    invoke-static {v8, v9, v2}, Ljava/lang/Long;->rotateRight(JI)J

    .line 212
    .line 213
    .line 214
    move-result-wide v2

    .line 215
    add-long/2addr v5, v2

    .line 216
    add-long/2addr v14, v0

    .line 217
    add-long/2addr v5, v10

    .line 218
    xor-long/2addr v14, v5

    .line 219
    mul-long/2addr v14, v12

    .line 220
    ushr-long v0, v14, v18

    .line 221
    .line 222
    xor-long/2addr v14, v0

    .line 223
    xor-long/2addr v5, v14

    .line 224
    mul-long/2addr v5, v12

    .line 225
    ushr-long v0, v5, v18

    .line 226
    .line 227
    xor-long/2addr v5, v0

    .line 228
    mul-long/2addr v12, v5

    .line 229
    return-wide v12

    .line 230
    :cond_3
    move-wide/from16 v16, v12

    .line 231
    .line 232
    move/from16 v18, v14

    .line 233
    .line 234
    const/16 v12, 0x40

    .line 235
    .line 236
    if-gt v7, v12, :cond_4

    .line 237
    .line 238
    invoke-static {v0, v15}, Lotv;->E([BI)J

    .line 239
    .line 240
    .line 241
    move-result-wide v10

    .line 242
    mul-long v10, v10, v16

    .line 243
    .line 244
    invoke-static {v0, v9}, Lotv;->E([BI)J

    .line 245
    .line 246
    .line 247
    move-result-wide v8

    .line 248
    add-int/lit8 v1, v7, -0x8

    .line 249
    .line 250
    invoke-static {v0, v1}, Lotv;->E([BI)J

    .line 251
    .line 252
    .line 253
    move-result-wide v12

    .line 254
    shl-int/lit8 v1, v7, 0x1

    .line 255
    .line 256
    int-to-long v14, v1

    .line 257
    add-long v14, v14, v16

    .line 258
    .line 259
    mul-long/2addr v12, v14

    .line 260
    add-int/lit8 v1, v7, -0x10

    .line 261
    .line 262
    invoke-static {v0, v1}, Lotv;->E([BI)J

    .line 263
    .line 264
    .line 265
    move-result-wide v19

    .line 266
    mul-long v19, v19, v16

    .line 267
    .line 268
    move/from16 v21, v7

    .line 269
    .line 270
    add-long v6, v10, v8

    .line 271
    .line 272
    invoke-static {v6, v7, v4}, Ljava/lang/Long;->rotateRight(JI)J

    .line 273
    .line 274
    .line 275
    move-result-wide v5

    .line 276
    invoke-static {v12, v13, v3}, Ljava/lang/Long;->rotateRight(JI)J

    .line 277
    .line 278
    .line 279
    move-result-wide v22

    .line 280
    add-long v5, v5, v22

    .line 281
    .line 282
    add-long v8, v8, v16

    .line 283
    .line 284
    invoke-static {v8, v9, v2}, Ljava/lang/Long;->rotateRight(JI)J

    .line 285
    .line 286
    .line 287
    move-result-wide v7

    .line 288
    add-long/2addr v7, v10

    .line 289
    const/16 v1, 0x10

    .line 290
    .line 291
    invoke-static {v0, v1}, Lotv;->E([BI)J

    .line 292
    .line 293
    .line 294
    move-result-wide v16

    .line 295
    mul-long v16, v16, v14

    .line 296
    .line 297
    const/16 v1, 0x18

    .line 298
    .line 299
    invoke-static {v0, v1}, Lotv;->E([BI)J

    .line 300
    .line 301
    .line 302
    move-result-wide v22

    .line 303
    add-int/lit8 v1, v21, -0x20

    .line 304
    .line 305
    invoke-static {v0, v1}, Lotv;->E([BI)J

    .line 306
    .line 307
    .line 308
    move-result-wide v24

    .line 309
    add-long v5, v5, v19

    .line 310
    .line 311
    add-long v24, v5, v24

    .line 312
    .line 313
    add-int/lit8 v1, v21, -0x18

    .line 314
    .line 315
    invoke-static {v0, v1}, Lotv;->E([BI)J

    .line 316
    .line 317
    .line 318
    move-result-wide v0

    .line 319
    add-long/2addr v7, v12

    .line 320
    xor-long/2addr v5, v7

    .line 321
    mul-long/2addr v5, v14

    .line 322
    ushr-long v12, v5, v18

    .line 323
    .line 324
    xor-long/2addr v5, v12

    .line 325
    xor-long/2addr v7, v5

    .line 326
    mul-long/2addr v7, v14

    .line 327
    ushr-long v5, v7, v18

    .line 328
    .line 329
    xor-long/2addr v7, v5

    .line 330
    mul-long/2addr v7, v14

    .line 331
    add-long/2addr v7, v0

    .line 332
    add-long v0, v16, v22

    .line 333
    .line 334
    invoke-static {v0, v1, v4}, Ljava/lang/Long;->rotateRight(JI)J

    .line 335
    .line 336
    .line 337
    move-result-wide v0

    .line 338
    mul-long v4, v24, v14

    .line 339
    .line 340
    invoke-static {v4, v5, v3}, Ljava/lang/Long;->rotateRight(JI)J

    .line 341
    .line 342
    .line 343
    move-result-wide v12

    .line 344
    add-long/2addr v0, v12

    .line 345
    add-long v10, v22, v10

    .line 346
    .line 347
    invoke-static {v10, v11, v2}, Ljava/lang/Long;->rotateRight(JI)J

    .line 348
    .line 349
    .line 350
    move-result-wide v2

    .line 351
    add-long v16, v16, v2

    .line 352
    .line 353
    mul-long/2addr v7, v14

    .line 354
    add-long/2addr v0, v7

    .line 355
    add-long v16, v16, v4

    .line 356
    .line 357
    xor-long v0, v0, v16

    .line 358
    .line 359
    mul-long/2addr v0, v14

    .line 360
    ushr-long v2, v0, v18

    .line 361
    .line 362
    xor-long/2addr v0, v2

    .line 363
    xor-long v16, v16, v0

    .line 364
    .line 365
    mul-long v16, v16, v14

    .line 366
    .line 367
    ushr-long v0, v16, v18

    .line 368
    .line 369
    xor-long v16, v16, v0

    .line 370
    .line 371
    mul-long v12, v16, v14

    .line 372
    .line 373
    return-wide v12

    .line 374
    :cond_4
    move/from16 v21, v7

    .line 375
    .line 376
    new-array v6, v5, [J

    .line 377
    .line 378
    new-array v7, v5, [J

    .line 379
    .line 380
    invoke-static {v0, v15}, Lotv;->E([BI)J

    .line 381
    .line 382
    .line 383
    move-result-wide v1

    .line 384
    const-wide v3, 0x1529cba0ca458ffL

    .line 385
    .line 386
    .line 387
    .line 388
    .line 389
    add-long/2addr v1, v3

    .line 390
    const-wide v3, 0x134a747f856d0526L    # 9.592726139023731E-216

    .line 391
    .line 392
    .line 393
    .line 394
    .line 395
    const-wide v13, 0x226bb95b4e64b6d4L    # 7.104748899679321E-143

    .line 396
    .line 397
    .line 398
    .line 399
    .line 400
    move v5, v15

    .line 401
    :goto_0
    add-int/lit8 v9, v21, -0x1

    .line 402
    .line 403
    shr-int/lit8 v16, v9, 0x6

    .line 404
    .line 405
    move-wide/from16 v19, v10

    .line 406
    .line 407
    shl-int/lit8 v10, v16, 0x6

    .line 408
    .line 409
    aget-wide v16, v6, v15

    .line 410
    .line 411
    add-long/2addr v1, v13

    .line 412
    add-long v1, v1, v16

    .line 413
    .line 414
    add-int/lit8 v11, v5, 0x8

    .line 415
    .line 416
    invoke-static {v0, v11}, Lotv;->E([BI)J

    .line 417
    .line 418
    .line 419
    move-result-wide v16

    .line 420
    add-long v1, v1, v16

    .line 421
    .line 422
    invoke-static {v1, v2, v8}, Ljava/lang/Long;->rotateRight(JI)J

    .line 423
    .line 424
    .line 425
    move-result-wide v1

    .line 426
    mul-long v1, v1, v19

    .line 427
    .line 428
    const/4 v11, 0x1

    .line 429
    aget-wide v16, v6, v11

    .line 430
    .line 431
    add-long v13, v13, v16

    .line 432
    .line 433
    move/from16 v16, v11

    .line 434
    .line 435
    add-int/lit8 v11, v5, 0x30

    .line 436
    .line 437
    invoke-static {v0, v11}, Lotv;->E([BI)J

    .line 438
    .line 439
    .line 440
    move-result-wide v22

    .line 441
    add-long v13, v13, v22

    .line 442
    .line 443
    const/16 v11, 0x2a

    .line 444
    .line 445
    invoke-static {v13, v14, v11}, Ljava/lang/Long;->rotateRight(JI)J

    .line 446
    .line 447
    .line 448
    move-result-wide v13

    .line 449
    mul-long v13, v13, v19

    .line 450
    .line 451
    aget-wide v22, v7, v16

    .line 452
    .line 453
    xor-long v22, v1, v22

    .line 454
    .line 455
    aget-wide v1, v6, v15

    .line 456
    .line 457
    move/from16 v17, v12

    .line 458
    .line 459
    add-int/lit8 v12, v5, 0x28

    .line 460
    .line 461
    invoke-static {v0, v12}, Lotv;->E([BI)J

    .line 462
    .line 463
    .line 464
    move-result-wide v24

    .line 465
    add-long v24, v1, v24

    .line 466
    .line 467
    aget-wide v1, v7, v15

    .line 468
    .line 469
    add-long/2addr v3, v1

    .line 470
    const/16 v12, 0x21

    .line 471
    .line 472
    invoke-static {v3, v4, v12}, Ljava/lang/Long;->rotateRight(JI)J

    .line 473
    .line 474
    .line 475
    move-result-wide v1

    .line 476
    mul-long v26, v1, v19

    .line 477
    .line 478
    aget-wide v1, v6, v16

    .line 479
    .line 480
    mul-long v2, v1, v19

    .line 481
    .line 482
    aget-wide v28, v7, v15

    .line 483
    .line 484
    add-long v28, v22, v28

    .line 485
    .line 486
    move v1, v5

    .line 487
    move-wide/from16 v4, v28

    .line 488
    .line 489
    invoke-static/range {v0 .. v6}, Lotv;->F([BIJJ[J)V

    .line 490
    .line 491
    .line 492
    move/from16 v29, v1

    .line 493
    .line 494
    move-object/from16 v28, v6

    .line 495
    .line 496
    add-int/lit8 v1, v29, 0x20

    .line 497
    .line 498
    aget-wide v2, v7, v16

    .line 499
    .line 500
    add-long v2, v26, v2

    .line 501
    .line 502
    add-int/lit8 v5, v29, 0x10

    .line 503
    .line 504
    invoke-static {v0, v5}, Lotv;->E([BI)J

    .line 505
    .line 506
    .line 507
    move-result-wide v4

    .line 508
    add-long v13, v13, v24

    .line 509
    .line 510
    add-long/2addr v4, v13

    .line 511
    move-object v6, v7

    .line 512
    invoke-static/range {v0 .. v6}, Lotv;->F([BIJJ[J)V

    .line 513
    .line 514
    .line 515
    add-int/lit8 v5, v29, 0x40

    .line 516
    .line 517
    if-ne v5, v10, :cond_6

    .line 518
    .line 519
    and-int/lit8 v9, v9, 0x3f

    .line 520
    .line 521
    add-int/2addr v10, v9

    .line 522
    const-wide/16 v1, 0xff

    .line 523
    .line 524
    and-long v1, v22, v1

    .line 525
    .line 526
    shl-long v1, v1, v16

    .line 527
    .line 528
    add-long v19, v1, v19

    .line 529
    .line 530
    aget-wide v1, v7, v15

    .line 531
    .line 532
    int-to-long v3, v9

    .line 533
    add-long/2addr v1, v3

    .line 534
    aget-wide v3, v28, v15

    .line 535
    .line 536
    add-long/2addr v3, v1

    .line 537
    aput-wide v3, v28, v15

    .line 538
    .line 539
    add-long/2addr v1, v3

    .line 540
    aput-wide v1, v7, v15

    .line 541
    .line 542
    add-long v26, v26, v13

    .line 543
    .line 544
    add-int/lit8 v1, v10, -0x3f

    .line 545
    .line 546
    add-int/lit8 v2, v10, -0x37

    .line 547
    .line 548
    invoke-static {v0, v2}, Lotv;->E([BI)J

    .line 549
    .line 550
    .line 551
    move-result-wide v5

    .line 552
    add-long v26, v26, v3

    .line 553
    .line 554
    add-long v2, v26, v5

    .line 555
    .line 556
    invoke-static {v2, v3, v8}, Ljava/lang/Long;->rotateRight(JI)J

    .line 557
    .line 558
    .line 559
    move-result-wide v2

    .line 560
    mul-long v2, v2, v19

    .line 561
    .line 562
    aget-wide v4, v28, v16

    .line 563
    .line 564
    add-long/2addr v13, v4

    .line 565
    add-int/lit8 v4, v10, -0xf

    .line 566
    .line 567
    invoke-static {v0, v4}, Lotv;->E([BI)J

    .line 568
    .line 569
    .line 570
    move-result-wide v4

    .line 571
    add-long/2addr v13, v4

    .line 572
    invoke-static {v13, v14, v11}, Ljava/lang/Long;->rotateRight(JI)J

    .line 573
    .line 574
    .line 575
    move-result-wide v4

    .line 576
    mul-long v8, v4, v19

    .line 577
    .line 578
    aget-wide v4, v7, v16

    .line 579
    .line 580
    const-wide/16 v13, 0x9

    .line 581
    .line 582
    mul-long/2addr v4, v13

    .line 583
    aget-wide v24, v28, v15

    .line 584
    .line 585
    mul-long v24, v24, v13

    .line 586
    .line 587
    add-int/lit8 v6, v10, -0x17

    .line 588
    .line 589
    invoke-static {v0, v6}, Lotv;->E([BI)J

    .line 590
    .line 591
    .line 592
    move-result-wide v13

    .line 593
    add-long v24, v24, v13

    .line 594
    .line 595
    aget-wide v13, v7, v15

    .line 596
    .line 597
    add-long v13, v22, v13

    .line 598
    .line 599
    invoke-static {v13, v14, v12}, Ljava/lang/Long;->rotateRight(JI)J

    .line 600
    .line 601
    .line 602
    move-result-wide v11

    .line 603
    mul-long v11, v11, v19

    .line 604
    .line 605
    aget-wide v13, v28, v16

    .line 606
    .line 607
    mul-long v13, v13, v19

    .line 608
    .line 609
    aget-wide v21, v7, v15

    .line 610
    .line 611
    xor-long v26, v2, v4

    .line 612
    .line 613
    add-long v4, v26, v21

    .line 614
    .line 615
    move-wide v2, v13

    .line 616
    move-object/from16 v6, v28

    .line 617
    .line 618
    invoke-static/range {v0 .. v6}, Lotv;->F([BIJJ[J)V

    .line 619
    .line 620
    .line 621
    add-int/lit8 v1, v10, -0x1f

    .line 622
    .line 623
    aget-wide v2, v7, v16

    .line 624
    .line 625
    add-long/2addr v2, v11

    .line 626
    add-int/lit8 v10, v10, -0x2f

    .line 627
    .line 628
    invoke-static {v0, v10}, Lotv;->E([BI)J

    .line 629
    .line 630
    .line 631
    move-result-wide v4

    .line 632
    add-long v8, v8, v24

    .line 633
    .line 634
    add-long/2addr v4, v8

    .line 635
    move-object v6, v7

    .line 636
    invoke-static/range {v0 .. v6}, Lotv;->F([BIJJ[J)V

    .line 637
    .line 638
    .line 639
    aget-wide v0, v28, v15

    .line 640
    .line 641
    aget-wide v2, v6, v15

    .line 642
    .line 643
    xor-long/2addr v0, v2

    .line 644
    mul-long v0, v0, v19

    .line 645
    .line 646
    ushr-long v4, v0, v18

    .line 647
    .line 648
    xor-long/2addr v0, v4

    .line 649
    xor-long/2addr v2, v0

    .line 650
    ushr-long v0, v8, v18

    .line 651
    .line 652
    aget-wide v4, v28, v16

    .line 653
    .line 654
    aget-wide v13, v6, v16

    .line 655
    .line 656
    xor-long/2addr v4, v13

    .line 657
    mul-long v4, v4, v19

    .line 658
    .line 659
    ushr-long v6, v4, v18

    .line 660
    .line 661
    xor-long/2addr v4, v6

    .line 662
    xor-long/2addr v13, v4

    .line 663
    mul-long v13, v13, v19

    .line 664
    .line 665
    ushr-long v4, v13, v18

    .line 666
    .line 667
    mul-long v2, v2, v19

    .line 668
    .line 669
    ushr-long v6, v2, v18

    .line 670
    .line 671
    xor-long/2addr v8, v0

    .line 672
    xor-long/2addr v2, v6

    .line 673
    mul-long v2, v2, v19

    .line 674
    .line 675
    xor-long/2addr v13, v4

    .line 676
    mul-long v13, v13, v19

    .line 677
    .line 678
    const-wide v0, -0x3c5a37a36834ced9L    # -7.848031385787155E17

    .line 679
    .line 680
    .line 681
    .line 682
    .line 683
    mul-long/2addr v8, v0

    .line 684
    add-long/2addr v2, v8

    .line 685
    add-long v2, v2, v26

    .line 686
    .line 687
    add-long/2addr v13, v11

    .line 688
    xor-long/2addr v2, v13

    .line 689
    mul-long v2, v2, v19

    .line 690
    .line 691
    ushr-long v0, v2, v18

    .line 692
    .line 693
    xor-long/2addr v2, v0

    .line 694
    xor-long/2addr v13, v2

    .line 695
    mul-long v13, v13, v19

    .line 696
    .line 697
    ushr-long v0, v13, v18

    .line 698
    .line 699
    xor-long/2addr v13, v0

    .line 700
    mul-long v12, v13, v19

    .line 701
    .line 702
    :cond_5
    return-wide v12

    .line 703
    :cond_6
    move-object/from16 v0, p0

    .line 704
    .line 705
    move/from16 v12, v17

    .line 706
    .line 707
    move-wide/from16 v10, v19

    .line 708
    .line 709
    move-wide/from16 v3, v22

    .line 710
    .line 711
    move-wide/from16 v1, v26

    .line 712
    .line 713
    move-object/from16 v6, v28

    .line 714
    .line 715
    goto/16 :goto_0
.end method

.method public static z(Llhp;)Ljava/lang/String;
    .locals 2

    .line 1
    iget-object v0, p0, Llhp;->f:Ljava/lang/String;

    .line 2
    .line 3
    invoke-static {v0}, Lwcs;->bG(Ljava/lang/String;)Z

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    if-eqz v1, :cond_1

    .line 8
    .line 9
    iget p0, p0, Llhp;->c:I

    .line 10
    .line 11
    if-lez p0, :cond_0

    .line 12
    .line 13
    invoke-static {p0}, Ljava/lang/String;->valueOf(I)Ljava/lang/String;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    goto :goto_0

    .line 18
    :cond_0
    const-string v0, ""

    .line 19
    .line 20
    :cond_1
    :goto_0
    return-object v0
.end method
