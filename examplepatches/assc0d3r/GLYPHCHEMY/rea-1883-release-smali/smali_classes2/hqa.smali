.class public final Lhqa;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field private static final a:Lxhg;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/jarvis/JarvisPromptUtil"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lhqa;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public static a()Ljava/lang/String;
    .locals 2

    .line 1
    invoke-static {}, Lnya;->a()Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-static {v0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    if-eqz v1, :cond_0

    .line 10
    .line 11
    invoke-static {}, Lpmj;->a()Landroid/view/inputmethod/EditorInfo;

    .line 12
    .line 13
    .line 14
    move-result-object v1

    .line 15
    if-eqz v1, :cond_0

    .line 16
    .line 17
    invoke-static {v1}, Lodi;->i(Landroid/view/inputmethod/EditorInfo;)Ljava/lang/String;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    :cond_0
    return-object v0
.end method

.method public static b(Landroid/widget/TextView;)V
    .locals 4

    .line 1
    invoke-virtual {p0}, Landroid/widget/TextView;->getContext()Landroid/content/Context;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    sget v1, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 6
    .line 7
    const/16 v2, 0x1d

    .line 8
    .line 9
    if-lt v1, v2, :cond_0

    .line 10
    .line 11
    invoke-static {v0}, Lrrl;->e(Landroid/content/Context;)Z

    .line 12
    .line 13
    .line 14
    move-result v1

    .line 15
    if-nez v1, :cond_0

    .line 16
    .line 17
    invoke-static {p0}, Ley$$ExternalSyntheticApiModelOutline0;->m(Landroid/widget/TextView;)Landroid/graphics/drawable/Drawable;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    if-eqz v1, :cond_0

    .line 22
    .line 23
    invoke-virtual {v1}, Landroid/graphics/drawable/Drawable;->mutate()Landroid/graphics/drawable/Drawable;

    .line 24
    .line 25
    .line 26
    move-result-object v1

    .line 27
    invoke-static {v0}, Lpjh;->aD(Landroid/content/Context;)Lnin;

    .line 28
    .line 29
    .line 30
    move-result-object v0

    .line 31
    invoke-virtual {p0}, Landroid/widget/TextView;->getCurrentTextColor()I

    .line 32
    .line 33
    .line 34
    move-result v2

    .line 35
    const-string v3, ".jarvis-prompt-result-text-cursor"

    .line 36
    .line 37
    invoke-interface {v0, v3, v2}, Lnin;->e(Ljava/lang/String;I)Landroid/content/res/ColorStateList;

    .line 38
    .line 39
    .line 40
    move-result-object v0

    .line 41
    invoke-virtual {v0}, Landroid/content/res/ColorStateList;->getDefaultColor()I

    .line 42
    .line 43
    .line 44
    move-result v0

    .line 45
    invoke-virtual {v1, v0}, Landroid/graphics/drawable/Drawable;->setTint(I)V

    .line 46
    .line 47
    .line 48
    invoke-static {p0, v1}, Ley$$ExternalSyntheticApiModelOutline0;->m(Landroid/widget/TextView;Landroid/graphics/drawable/Drawable;)V

    .line 49
    .line 50
    .line 51
    :cond_0
    return-void
.end method

.method public static c(Louo;)Z
    .locals 3

    .line 1
    if-eqz p0, :cond_1

    .line 2
    .line 3
    sget-object v0, Louo;->a:Louo;

    .line 4
    .line 5
    invoke-virtual {p0, v0}, Laaxe;->equals(Ljava/lang/Object;)Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-nez v0, :cond_1

    .line 10
    .line 11
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    sget-object v1, Lhwk;->ao:Lomh;

    .line 16
    .line 17
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    check-cast v1, Ljava/lang/Long;

    .line 22
    .line 23
    invoke-virtual {v1}, Ljava/lang/Long;->longValue()J

    .line 24
    .line 25
    .line 26
    move-result-wide v1

    .line 27
    invoke-static {v1, v2}, Lj$/time/Duration;->ofMinutes(J)Lj$/time/Duration;

    .line 28
    .line 29
    .line 30
    move-result-object v1

    .line 31
    invoke-virtual {v0, v1}, Lj$/time/Instant;->minus(Lj$/time/temporal/TemporalAmount;)Lj$/time/Instant;

    .line 32
    .line 33
    .line 34
    move-result-object v0

    .line 35
    iget-object v1, p0, Louo;->f:Laazg;

    .line 36
    .line 37
    if-nez v1, :cond_0

    .line 38
    .line 39
    sget-object v1, Laazg;->a:Laazg;

    .line 40
    .line 41
    :cond_0
    invoke-static {v1}, Laatr;->i(Laazg;)Lj$/time/Instant;

    .line 42
    .line 43
    .line 44
    move-result-object v1

    .line 45
    invoke-virtual {v0, v1}, Lj$/time/Instant;->isAfter(Lj$/time/Instant;)Z

    .line 46
    .line 47
    .line 48
    move-result v0

    .line 49
    if-nez v0, :cond_1

    .line 50
    .line 51
    iget-object p0, p0, Louo;->j:Ljava/lang/String;

    .line 52
    .line 53
    invoke-static {}, Lhqa;->a()Ljava/lang/String;

    .line 54
    .line 55
    .line 56
    move-result-object v0

    .line 57
    invoke-virtual {p0, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 58
    .line 59
    .line 60
    move-result p0

    .line 61
    goto :goto_0

    .line 62
    :cond_1
    const/4 p0, 0x0

    .line 63
    :goto_0
    return p0
.end method

.method public static d()Z
    .locals 1

    .line 1
    invoke-static {}, Lriw;->f()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-static {}, Loaq;->f()Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    if-eqz v0, :cond_0

    .line 12
    .line 13
    const/4 v0, 0x1

    .line 14
    goto :goto_0

    .line 15
    :cond_0
    const/4 v0, 0x0

    .line 16
    :goto_0
    return v0
.end method

.method public static e(Landroid/content/Context;ZLrco;Lovu;Lxrt;ZZZZLandroid/view/View;ILjava/util/function/Consumer;)Z
    .locals 14

    move-object/from16 v0, p2

    move-object/from16 v1, p3

    const/4 v2, 0x0

    const/4 v3, -0x1

    const/4 v4, 0x1

    if-eqz p1, :cond_d

    .line 1
    invoke-static {}, Ltsh;->u()I

    move-result v5

    const/4 v6, 0x0

    if-nez p9, :cond_0

    if-gtz p10, :cond_0

    move v9, v3

    goto :goto_2

    .line 2
    :cond_0
    invoke-virtual {p0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    move-result-object v7

    if-eqz p9, :cond_1

    .line 3
    invoke-virtual/range {p9 .. p9}, Landroid/view/View;->getHeight()I

    move-result v8

    goto :goto_0

    :cond_1
    move v8, v6

    :goto_0
    if-lez p10, :cond_2

    move/from16 v8, p10

    goto :goto_1

    :cond_2
    if-eqz p8, :cond_3

    const v9, 0x7f070398

    .line 4
    invoke-virtual {v7, v9}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    move-result v9

    sub-int/2addr v8, v9

    :cond_3
    :goto_1
    sub-int v9, v5, v8

    const v10, 0x7f0703a5

    .line 5
    invoke-virtual {v7, v10}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    move-result v7

    if-ge v9, v7, :cond_4

    move v9, v3

    :cond_4
    sget-object v7, Lhqa;->a:Lxhg;

    invoke-virtual {v7}, Lxgw;->b()Lxhu;

    move-result-object v7

    .line 6
    check-cast v7, Lxhd;

    const/16 v10, 0x94

    const-string v11, "JarvisPromptUtil.java"

    const-string v12, "com/google/android/apps/inputmethod/libs/jarvis/JarvisPromptUtil"

    const-string v13, "calculatePromptViewHeightInPx"

    invoke-interface {v7, v12, v13, v10, v11}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object v7

    check-cast v7, Lxhd;

    .line 7
    invoke-static {v5}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v5

    invoke-static {v8}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v8

    invoke-static {v9}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v10

    const-string v11, "calculatePromptViewHeightInPx: imeWindowHeight=%d, keyboardHeight=%d -> promptViewHeight=%d"

    .line 8
    invoke-interface {v7, v11, v5, v8, v10}, Lxhd;->O(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    :goto_2
    if-nez p6, :cond_5

    if-gtz v9, :cond_5

    move v5, v6

    goto :goto_3

    :cond_5
    move v5, v4

    .line 9
    :goto_3
    invoke-static/range {p6 .. p6}, Lhwk;->a(Z)Z

    move-result v7

    if-nez v7, :cond_7

    if-eqz p5, :cond_6

    const-string v0, "use_google_servers_toast_tag"

    const v1, 0x7f141717

    .line 10
    invoke-static {p0, v0, v1, v3, v2}, Lhqd;->b(Landroid/content/Context;Ljava/lang/String;IILandroid/view/View$OnClickListener;)V

    :cond_6
    move v4, v6

    goto :goto_4

    :cond_7
    new-instance p0, Lwza;

    const/4 v3, 0x4

    .line 11
    invoke-direct {p0, v3}, Lwza;-><init>(I)V

    const-string v3, "extension_interface"

    const-class v7, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/IJarvisPromptExtension;

    .line 12
    invoke-virtual {p0, v3, v7}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    const-string v3, "activation_source"

    sget-object v7, Lojw;->c:Lojw;

    .line 13
    invoke-virtual {p0, v3, v7}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    const-string v3, "query"

    const-string v7, ""

    .line 14
    invoke-virtual {p0, v3, v7}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    if-eqz p7, :cond_8

    if-eqz p6, :cond_9

    :cond_8
    if-nez v5, :cond_a

    :cond_9
    move v6, v4

    :cond_a
    const-string v3, "writing_tools_use_v2_landscape_layout"

    .line 15
    invoke-static {v6}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    move-result-object v5

    .line 16
    invoke-virtual {p0, v3, v5}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    if-eqz v0, :cond_b

    const-string v3, "trigger_info"

    .line 17
    invoke-virtual {p0, v3, v0}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    :cond_b
    if-eqz v1, :cond_c

    const-string v0, "writing_tool_style"

    .line 18
    invoke-virtual {p0, v0, v1}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 19
    :cond_c
    invoke-static/range {p8 .. p8}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    move-result-object v0

    const-string v1, "from_jarvis_keyboard"

    invoke-virtual {p0, v1, v0}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    move-object/from16 v0, p4

    iget v0, v0, Lxrt;->e:I

    const-string v1, "cuj_transition"

    .line 20
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v0

    invoke-virtual {p0, v1, v0}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 21
    new-instance v0, Lqey;

    .line 22
    invoke-virtual {p0, v4}, Lwza;->f(Z)Lwze;

    move-result-object p0

    const v1, 0x7fffffff

    const/16 v3, -0x274b

    .line 23
    invoke-direct {v0, v3, v2, p0, v1}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 24
    invoke-static {v0}, Lojj;->d(Lqey;)Lojj;

    move-result-object p0

    move-object/from16 v0, p11

    .line 25
    invoke-static {v0, p0}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Consumer;Ljava/lang/Object;)V

    goto :goto_4

    .line 26
    :cond_d
    const-string v0, "feature_not_available_toast_tag"

    const v1, 0x7f141703

    .line 27
    invoke-static {p0, v0, v1, v3, v2}, Lhqd;->b(Landroid/content/Context;Ljava/lang/String;IILandroid/view/View$OnClickListener;)V

    :goto_4
    return v4
.end method
