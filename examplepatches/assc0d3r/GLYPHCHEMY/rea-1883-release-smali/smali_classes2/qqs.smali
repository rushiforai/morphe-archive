.class public final Lqqs;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lomh;

.field public static final g:Lqua;

.field private static final h:Lomh;

.field private static final i:Lomh;


# instance fields
.field public final b:Ljava/util/function/Consumer;

.field public c:I

.field public d:Z

.field public e:Z

.field public f:Ltsg;

.field private final j:Ljava/lang/String;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Lqua;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lqqs;->g:Lqua;

    .line 7
    .line 8
    const-string v0, "voice_toolbar_onboarding"

    .line 9
    .line 10
    const/4 v1, 0x1

    .line 11
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    sput-object v0, Lqqs;->a:Lomh;

    .line 16
    .line 17
    const-string v0, "voice_toolbar_onboarding_message_with_icon"

    .line 18
    .line 19
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    sput-object v0, Lqqs;->h:Lomh;

    .line 24
    .line 25
    const-string v0, "voice_toolbar_illustration_for_phones"

    .line 26
    .line 27
    const/4 v1, 0x0

    .line 28
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 29
    .line 30
    .line 31
    move-result-object v0

    .line 32
    sput-object v0, Lqqs;->i:Lomh;

    .line 33
    .line 34
    return-void
.end method

.method public constructor <init>(Ljava/util/function/Consumer;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lqqs;->b:Ljava/util/function/Consumer;

    .line 5
    .line 6
    const-string p1, "MINIMIZE"

    .line 7
    .line 8
    iput-object p1, p0, Lqqs;->j:Ljava/lang/String;

    .line 9
    .line 10
    return-void
.end method

.method public static final b(Lqqs;Landroid/view/View;Landroid/widget/TextView;Lcom/airbnb/lottie/LottieAnimationView;ZLandroid/widget/TextView;Landroid/widget/Button;Landroid/widget/Button;Landroid/view/View;Landroid/view/View;I)V
    .locals 16

    move-object/from16 v0, p0

    move-object/from16 v1, p2

    move-object/from16 v2, p3

    move-object/from16 v3, p5

    move-object/from16 v4, p6

    move-object/from16 v5, p7

    move-object/from16 v6, p8

    move-object/from16 v7, p9

    move/from16 v8, p10

    const/4 v9, 0x1

    const/4 v11, 0x2

    if-ne v8, v11, :cond_0

    move v13, v9

    goto :goto_0

    :cond_0
    const/4 v13, 0x0

    :goto_0
    move-object/from16 v12, p1

    .line 1
    invoke-static {v12, v13}, Lqqs;->d(Landroid/view/View;Z)V

    iput v8, v0, Lqqs;->c:I

    if-ne v8, v9, :cond_6

    .line 2
    invoke-static {v1}, Lacyo;->c(Ljava/lang/Object;)V

    const v13, 0x7f1416cd

    invoke-static {v1, v13}, Lqqs;->e(Landroid/widget/TextView;I)V

    .line 3
    invoke-static {}, Loap;->a()Loam;

    move-result-object v1

    sget-object v13, Loam;->g:Loam;

    invoke-virtual {v1, v13}, Loam;->equals(Ljava/lang/Object;)Z

    move-result v1

    if-nez v1, :cond_2

    sget-object v1, Lqqs;->i:Lomh;

    .line 4
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    move-result-object v1

    check-cast v1, Ljava/lang/Boolean;

    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    move-result v1

    if-eqz v1, :cond_2

    if-eqz p4, :cond_1

    const v1, 0x7f130079

    goto :goto_1

    :cond_1
    const v1, 0x7f130078

    goto :goto_1

    :cond_2
    if-eqz p4, :cond_3

    const v1, 0x7f13007a

    goto :goto_1

    :cond_3
    const v1, 0x7f130077

    .line 5
    :goto_1
    invoke-virtual {v2, v1}, Lcom/airbnb/lottie/LottieAnimationView;->h(I)V

    sget-object v1, Lqqs;->h:Lomh;

    .line 6
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    move-result-object v1

    check-cast v1, Ljava/lang/Boolean;

    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    move-result v1

    const v13, 0x7f1416c9

    if-eqz v1, :cond_5

    .line 7
    invoke-static {v3}, Lacyo;->c(Ljava/lang/Object;)V

    .line 8
    invoke-virtual {v12}, Landroid/view/View;->getContext()Landroid/content/Context;

    move-result-object v1

    const v14, 0x7f080481

    .line 9
    invoke-virtual {v1, v14}, Landroid/content/Context;->getDrawable(I)Landroid/graphics/drawable/Drawable;

    move-result-object v1

    if-nez v1, :cond_4

    .line 10
    invoke-virtual {v3, v13}, Landroid/widget/TextView;->setText(I)V

    move v0, v13

    const/4 v11, 0x0

    goto :goto_2

    .line 11
    :cond_4
    invoke-virtual {v3}, Landroid/widget/TextView;->getLineHeight()I

    move-result v14

    .line 12
    invoke-virtual {v1}, Landroid/graphics/drawable/Drawable;->getIntrinsicWidth()I

    move-result v15

    mul-int/2addr v15, v14

    invoke-virtual {v1}, Landroid/graphics/drawable/Drawable;->getIntrinsicHeight()I

    move-result v11

    int-to-double v9, v11

    .line 13
    invoke-virtual {v1}, Landroid/graphics/drawable/Drawable;->mutate()Landroid/graphics/drawable/Drawable;

    move/from16 p4, v14

    int-to-double v13, v15

    div-double/2addr v13, v9

    double-to-int v9, v13

    move/from16 v10, p4

    const/4 v11, 0x0

    .line 14
    invoke-virtual {v1, v11, v11, v9, v10}, Landroid/graphics/drawable/Drawable;->setBounds(IIII)V

    .line 15
    invoke-virtual {v12}, Landroid/view/View;->getContext()Landroid/content/Context;

    move-result-object v9

    const v10, 0x7f1416ca

    invoke-virtual {v9, v10}, Landroid/content/Context;->getText(I)Ljava/lang/CharSequence;

    move-result-object v9

    const-string v10, "getText(...)"

    invoke-static {v9, v10}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    iget-object v0, v0, Lqqs;->j:Ljava/lang/String;

    .line 16
    invoke-static {v9, v0, v11, v11}, Lacyo;->ab(Ljava/lang/CharSequence;Ljava/lang/String;IZ)I

    move-result v10

    new-instance v13, Landroid/text/SpannableString;

    .line 17
    invoke-direct {v13, v9}, Landroid/text/SpannableString;-><init>(Ljava/lang/CharSequence;)V

    .line 18
    new-instance v9, Landroid/text/style/ImageSpan;

    invoke-direct {v9, v1, v11}, Landroid/text/style/ImageSpan;-><init>(Landroid/graphics/drawable/Drawable;I)V

    invoke-virtual {v0}, Ljava/lang/String;->length()I

    move-result v0

    add-int/2addr v0, v10

    const/16 v1, 0x11

    .line 19
    invoke-virtual {v13, v9, v10, v0, v1}, Landroid/text/SpannableString;->setSpan(Ljava/lang/Object;III)V

    .line 20
    invoke-virtual {v3, v13}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    const v0, 0x7f1416c9

    goto :goto_2

    :cond_5
    move v0, v13

    const/4 v11, 0x0

    .line 21
    invoke-virtual {v3, v0}, Landroid/widget/TextView;->setText(I)V

    .line 22
    :goto_2
    invoke-virtual {v12}, Landroid/view/View;->getContext()Landroid/content/Context;

    move-result-object v1

    invoke-virtual {v1, v0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    move-result-object v0

    .line 23
    invoke-static {v3, v0}, Ltrw;->x(Landroid/view/View;Ljava/lang/CharSequence;)V

    .line 24
    invoke-static {v4}, Lacyo;->c(Ljava/lang/Object;)V

    const v0, 0x7f1416cc

    invoke-static {v4, v0}, Lqqs;->e(Landroid/widget/TextView;I)V

    .line 25
    invoke-static {v5}, Lacyo;->c(Ljava/lang/Object;)V

    const v0, 0x7f1404f5

    invoke-static {v5, v0}, Lqqs;->e(Landroid/widget/TextView;I)V

    goto :goto_4

    :cond_6
    const/4 v11, 0x0

    .line 26
    invoke-static {v1}, Lacyo;->c(Ljava/lang/Object;)V

    const v0, 0x7f1416ce

    invoke-static {v1, v0}, Lqqs;->e(Landroid/widget/TextView;I)V

    .line 27
    invoke-static {}, Loap;->a()Loam;

    move-result-object v0

    sget-object v1, Loam;->g:Loam;

    invoke-virtual {v0, v1}, Loam;->equals(Ljava/lang/Object;)Z

    move-result v0

    if-nez v0, :cond_8

    sget-object v0, Lqqs;->i:Lomh;

    .line 28
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Ljava/lang/Boolean;

    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    move-result v0

    if-eqz v0, :cond_8

    if-eqz p4, :cond_7

    const v0, 0x7f13007d

    goto :goto_3

    :cond_7
    const v0, 0x7f13007c

    goto :goto_3

    :cond_8
    if-eqz p4, :cond_9

    const v0, 0x7f13007e

    goto :goto_3

    :cond_9
    const v0, 0x7f13007b

    .line 29
    :goto_3
    invoke-virtual {v2, v0}, Lcom/airbnb/lottie/LottieAnimationView;->h(I)V

    .line 30
    invoke-static {v3}, Lacyo;->c(Ljava/lang/Object;)V

    const v0, 0x7f1416cb

    invoke-static {v3, v0}, Lqqs;->e(Landroid/widget/TextView;I)V

    .line 31
    invoke-static {v4}, Lacyo;->c(Ljava/lang/Object;)V

    const v0, 0x7f1416c8

    invoke-static {v4, v0}, Lqqs;->e(Landroid/widget/TextView;I)V

    .line 32
    invoke-static {v5}, Lacyo;->c(Ljava/lang/Object;)V

    const v0, 0x7f1404f1

    invoke-static {v5, v0}, Lqqs;->e(Landroid/widget/TextView;I)V

    .line 33
    :goto_4
    sget-object v0, Lqqs;->i:Lomh;

    .line 34
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Ljava/lang/Boolean;

    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    move-result v0

    if-eqz v0, :cond_b

    .line 35
    invoke-static {}, Loap;->a()Loam;

    move-result-object v0

    sget-object v1, Loam;->g:Loam;

    invoke-virtual {v0, v1}, Loam;->equals(Ljava/lang/Object;)Z

    move-result v0

    if-nez v0, :cond_b

    new-instance v0, Lqaq;

    .line 36
    invoke-virtual {v12}, Landroid/view/View;->getContext()Landroid/content/Context;

    move-result-object v1

    const-string v3, "getContext(...)"

    invoke-static {v1, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 37
    invoke-direct {v0, v1}, Lqaq;-><init>(Landroid/content/Context;)V

    .line 38
    invoke-static {v2}, Lacyo;->c(Ljava/lang/Object;)V

    const-string v1, "lottieView"

    .line 39
    invoke-static {v2, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    iget-object v1, v0, Lqaq;->a:Landroid/content/Context;

    .line 40
    invoke-static {v1}, Lpjh;->aU(Landroid/content/Context;)Z

    move-result v1

    if-eqz v1, :cond_a

    iget-object v0, v0, Lqaq;->c:Lacth;

    .line 41
    invoke-interface {v0}, Lacth;->a()Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Ljava/util/Map;

    goto :goto_5

    .line 42
    :cond_a
    iget-object v0, v0, Lqaq;->b:Lacth;

    .line 43
    invoke-interface {v0}, Lacth;->a()Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Ljava/util/Map;

    .line 44
    :goto_5
    invoke-interface {v0}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    move-result-object v0

    invoke-interface {v0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    move-result-object v0

    :goto_6
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    move-result v1

    if-eqz v1, :cond_b

    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v1

    check-cast v1, Ljava/util/Map$Entry;

    invoke-interface {v1}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    move-result-object v3

    check-cast v3, Ldgw;

    invoke-interface {v1}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    move-result-object v1

    check-cast v1, Ldks;

    .line 45
    sget-object v4, Ldes;->K:Landroid/graphics/ColorFilter;

    invoke-virtual {v2, v3, v4, v1}, Lcom/airbnb/lottie/LottieAnimationView;->c(Ldgw;Ljava/lang/Object;Ldks;)V

    goto :goto_6

    .line 46
    :cond_b
    invoke-virtual {v2}, Lcom/airbnb/lottie/LottieAnimationView;->f()V

    const/4 v0, 0x1

    if-ne v8, v0, :cond_c

    move v1, v0

    goto :goto_7

    :cond_c
    move v1, v11

    .line 47
    :goto_7
    invoke-virtual {v6, v1}, Landroid/view/View;->setActivated(Z)V

    const/high16 v1, 0x3f800000    # 1.0f

    const/high16 v2, 0x3f000000    # 0.5f

    if-ne v8, v0, :cond_d

    move v3, v1

    goto :goto_8

    :cond_d
    move v3, v2

    .line 48
    :goto_8
    invoke-virtual {v6, v3}, Landroid/view/View;->setAlpha(F)V

    const/4 v3, 0x2

    if-ne v8, v3, :cond_e

    move v9, v0

    goto :goto_9

    :cond_e
    move v9, v11

    .line 49
    :goto_9
    invoke-virtual {v7, v9}, Landroid/view/View;->setActivated(Z)V

    if-eq v8, v3, :cond_f

    move v1, v2

    .line 50
    :cond_f
    invoke-virtual {v7, v1}, Landroid/view/View;->setAlpha(F)V

    return-void
.end method

.method public static final c(Lqzm;)Z
    .locals 2

    .line 1
    const-string v0, "preferences"

    .line 2
    .line 3
    invoke-static {p0, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    sget-object v0, Lqqs;->a:Lomh;

    .line 7
    .line 8
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    check-cast v0, Ljava/lang/Boolean;

    .line 13
    .line 14
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 15
    .line 16
    .line 17
    move-result v0

    .line 18
    const/4 v1, 0x0

    .line 19
    if-eqz v0, :cond_0

    .line 20
    .line 21
    const-string v0, "voice_toolbar_onboarding"

    .line 22
    .line 23
    invoke-virtual {p0, v0, v1}, Lcgm;->b(Ljava/lang/String;I)I

    .line 24
    .line 25
    .line 26
    move-result p0

    .line 27
    if-nez p0, :cond_0

    .line 28
    .line 29
    const/4 v1, 0x1

    .line 30
    :cond_0
    return v1
.end method

.method public static final d(Landroid/view/View;Z)V
    .locals 2

    .line 1
    const v0, 0x7f0b2a6a

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    instance-of v1, v0, Lmup;

    .line 9
    .line 10
    if-eqz v1, :cond_0

    .line 11
    .line 12
    check-cast v0, Lmup;

    .line 13
    .line 14
    invoke-virtual {p0}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    const v1, 0x7f1404db

    .line 19
    .line 20
    .line 21
    invoke-virtual {p0, v1}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    invoke-interface {v0, p0}, Lmup;->i(Ljava/lang/String;)Landroid/view/View;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    if-eqz p0, :cond_0

    .line 30
    .line 31
    invoke-virtual {p0, p1}, Landroid/view/View;->setSelected(Z)V

    .line 32
    .line 33
    .line 34
    :cond_0
    return-void
.end method

.method private static final e(Landroid/widget/TextView;I)V
    .locals 1

    .line 1
    invoke-virtual {p0, p1}, Landroid/widget/TextView;->setText(I)V

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0}, Landroid/widget/TextView;->getContext()Landroid/content/Context;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    invoke-virtual {v0, p1}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 9
    .line 10
    .line 11
    move-result-object p1

    .line 12
    invoke-static {p0, p1}, Ltrw;->x(Landroid/view/View;Ljava/lang/CharSequence;)V

    .line 13
    .line 14
    .line 15
    return-void
.end method


# virtual methods
.method public final a(Z)V
    .locals 10

    .line 1
    iget-boolean v0, p0, Lqqs;->e:Z

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    const-string v0, "voice_toolbar_onboarding"

    .line 7
    .line 8
    const/4 v2, 0x1

    .line 9
    invoke-static {v0, v2, v2}, Loyh;->a(Ljava/lang/String;ZZ)V

    .line 10
    .line 11
    .line 12
    iput-boolean v1, p0, Lqqs;->e:Z

    .line 13
    .line 14
    :cond_0
    iget-boolean v0, p0, Lqqs;->d:Z

    .line 15
    .line 16
    if-eqz v0, :cond_1

    .line 17
    .line 18
    new-instance v2, Lrhg;

    .line 19
    .line 20
    const/4 v8, 0x0

    .line 21
    new-array v9, v1, [I

    .line 22
    .line 23
    const/4 v3, 0x3

    .line 24
    const/4 v4, 0x0

    .line 25
    const/4 v5, 0x0

    .line 26
    const/4 v6, 0x0

    .line 27
    const/4 v7, 0x0

    .line 28
    invoke-direct/range {v2 .. v9}, Lrhg;-><init>(ILpjh;ILjava/util/concurrent/Callable;II[I)V

    .line 29
    .line 30
    .line 31
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 32
    .line 33
    .line 34
    move-result-object v0

    .line 35
    const-string v3, "HardKeyShortcutNotification.enableShortcuts->NotificationCenter.notify"

    .line 36
    .line 37
    invoke-static {v3}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 38
    .line 39
    .line 40
    :try_start_0
    invoke-virtual {v0, v2}, Lqpm;->k(Lqph;)Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 41
    .line 42
    .line 43
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 44
    .line 45
    .line 46
    iput-boolean v1, p0, Lqqs;->d:Z

    .line 47
    .line 48
    if-eqz p1, :cond_1

    .line 49
    .line 50
    iget-object p1, p0, Lqqs;->b:Ljava/util/function/Consumer;

    .line 51
    .line 52
    new-instance v0, Lqey;

    .line 53
    .line 54
    const/4 v1, 0x0

    .line 55
    const v2, 0x7fffffff

    .line 56
    .line 57
    .line 58
    const/16 v3, -0x273a

    .line 59
    .line 60
    const-string v4, ""

    .line 61
    .line 62
    invoke-direct {v0, v3, v1, v4, v2}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 63
    .line 64
    .line 65
    invoke-static {v0}, Lojj;->d(Lqey;)Lojj;

    .line 66
    .line 67
    .line 68
    move-result-object v0

    .line 69
    invoke-static {p1, v0}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Consumer;Ljava/lang/Object;)V

    .line 70
    .line 71
    .line 72
    goto :goto_0

    .line 73
    :catchall_0
    move-exception v0

    .line 74
    move-object p0, v0

    .line 75
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 76
    .line 77
    .line 78
    throw p0

    .line 79
    :cond_1
    :goto_0
    iget-object p0, p0, Lqqs;->f:Ltsg;

    .line 80
    .line 81
    if-eqz p0, :cond_2

    .line 82
    .line 83
    invoke-virtual {p0}, Ltsg;->f()V

    .line 84
    .line 85
    .line 86
    :cond_2
    return-void
.end method
