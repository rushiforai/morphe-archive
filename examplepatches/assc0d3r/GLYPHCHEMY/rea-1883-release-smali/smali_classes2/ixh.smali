.class public final Lixh;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field private static final a:Lxhg;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/personalcontext/SuperInsertDuiRowCollapse"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lixh;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method static a(Landroid/view/View;Ldnl;FI)V
    .locals 3

    .line 1
    iget-object p1, p1, Ldnl;->a:Ldoe;

    .line 2
    .line 3
    instance-of v0, p1, Ldnp;

    .line 4
    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    sget-object p2, Lixh;->a:Lxhg;

    .line 8
    .line 9
    invoke-virtual {p2}, Lxgw;->b()Lxhu;

    .line 10
    .line 11
    .line 12
    move-result-object p2

    .line 13
    check-cast p2, Lxhd;

    .line 14
    .line 15
    const/16 p3, 0x3a

    .line 16
    .line 17
    const-string v0, "SuperInsertDuiRowCollapse.java"

    .line 18
    .line 19
    const-string v1, "com/google/android/apps/inputmethod/libs/personalcontext/SuperInsertDuiRowCollapse"

    .line 20
    .line 21
    const-string v2, "applyUiState"

    .line 22
    .line 23
    invoke-interface {p2, v1, v2, p3, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 24
    .line 25
    .line 26
    move-result-object p2

    .line 27
    check-cast p2, Lxhd;

    .line 28
    .line 29
    const-string p3, "Collapsing Super Insert DUI row, embedded session has nothing to show: %s"

    .line 30
    .line 31
    invoke-interface {p2, p3, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 32
    .line 33
    .line 34
    const/4 p1, 0x0

    .line 35
    invoke-static {p0, p1}, Lixh;->e(Landroid/view/View;Z)V

    .line 36
    .line 37
    .line 38
    invoke-static {p0, p1, p1}, Lixh;->d(Landroid/view/View;II)V

    .line 39
    .line 40
    .line 41
    goto :goto_0

    .line 42
    :cond_0
    instance-of p1, p1, Ldob;

    .line 43
    .line 44
    if-eqz p1, :cond_1

    .line 45
    .line 46
    const/4 p1, 0x1

    .line 47
    invoke-static {p0, p1}, Lixh;->e(Landroid/view/View;Z)V

    .line 48
    .line 49
    .line 50
    invoke-static {p0, p2}, Lixh;->c(Landroid/view/View;F)I

    .line 51
    .line 52
    .line 53
    move-result p1

    .line 54
    invoke-static {p0, p1, p3}, Lixh;->d(Landroid/view/View;II)V

    .line 55
    .line 56
    .line 57
    :cond_1
    :goto_0
    return-void
.end method

.method public static b(Landroid/view/View;FI)V
    .locals 1

    .line 1
    const/4 v0, 0x1

    .line 2
    invoke-static {p0, v0}, Lixh;->e(Landroid/view/View;Z)V

    .line 3
    .line 4
    .line 5
    invoke-static {p0, p1}, Lixh;->c(Landroid/view/View;F)I

    .line 6
    .line 7
    .line 8
    move-result p1

    .line 9
    invoke-static {p0, p1, p2}, Lixh;->d(Landroid/view/View;II)V

    .line 10
    .line 11
    .line 12
    return-void
.end method

.method private static c(Landroid/view/View;F)I
    .locals 0

    .line 1
    invoke-virtual {p0}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-static {p0, p1}, Lpjh;->aJ(Landroid/content/Context;F)I

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    return p0
.end method

.method private static d(Landroid/view/View;II)V
    .locals 4

    .line 1
    invoke-virtual {p0}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    sget-object p0, Lixh;->a:Lxhg;

    .line 8
    .line 9
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    check-cast p0, Lxhd;

    .line 14
    .line 15
    const/16 p1, 0x71

    .line 16
    .line 17
    const-string p2, "SuperInsertDuiRowCollapse.java"

    .line 18
    .line 19
    const-string v0, "com/google/android/apps/inputmethod/libs/personalcontext/SuperInsertDuiRowCollapse"

    .line 20
    .line 21
    const-string v1, "setHeightAndTopMarginPx"

    .line 22
    .line 23
    invoke-interface {p0, v0, v1, p1, p2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    check-cast p0, Lxhd;

    .line 28
    .line 29
    const-string p1, "Super Insert DUI row has no LayoutParams; leaving its height as is."

    .line 30
    .line 31
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 32
    .line 33
    .line 34
    goto :goto_0

    .line 35
    :cond_0
    instance-of v1, v0, Landroid/view/ViewGroup$MarginLayoutParams;

    .line 36
    .line 37
    const/4 v2, 0x0

    .line 38
    if-eqz v1, :cond_1

    .line 39
    .line 40
    move-object v1, v0

    .line 41
    check-cast v1, Landroid/view/ViewGroup$MarginLayoutParams;

    .line 42
    .line 43
    iget v3, v1, Landroid/view/ViewGroup$MarginLayoutParams;->topMargin:I

    .line 44
    .line 45
    if-eq v3, p2, :cond_1

    .line 46
    .line 47
    iput p2, v1, Landroid/view/ViewGroup$MarginLayoutParams;->topMargin:I

    .line 48
    .line 49
    const/4 v2, 0x1

    .line 50
    :cond_1
    iget p2, v0, Landroid/view/ViewGroup$LayoutParams;->height:I

    .line 51
    .line 52
    if-ne p2, p1, :cond_2

    .line 53
    .line 54
    if-eqz v2, :cond_3

    .line 55
    .line 56
    :cond_2
    iput p1, v0, Landroid/view/ViewGroup$LayoutParams;->height:I

    .line 57
    .line 58
    invoke-virtual {p0, v0}, Landroid/view/View;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 59
    .line 60
    .line 61
    :cond_3
    :goto_0
    return-void
.end method

.method private static e(Landroid/view/View;Z)V
    .locals 2

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    invoke-virtual {p0}, Landroid/view/View;->hasFocus()Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    invoke-virtual {p0}, Landroid/view/View;->clearFocus()V

    .line 10
    .line 11
    .line 12
    :cond_0
    invoke-virtual {p0, p1}, Landroid/view/View;->setFocusable(Z)V

    .line 13
    .line 14
    .line 15
    invoke-virtual {p0, p1}, Landroid/view/View;->setClickable(Z)V

    .line 16
    .line 17
    .line 18
    if-eqz p1, :cond_1

    .line 19
    .line 20
    const/4 v0, 0x0

    .line 21
    goto :goto_0

    .line 22
    :cond_1
    sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 23
    .line 24
    :goto_0
    const v1, 0x7f0b0699

    .line 25
    .line 26
    .line 27
    invoke-virtual {p0, v1, v0}, Landroid/view/View;->setTag(ILjava/lang/Object;)V

    .line 28
    .line 29
    .line 30
    const/4 v0, 0x1

    .line 31
    if-eq v0, p1, :cond_2

    .line 32
    .line 33
    const/4 p1, 0x4

    .line 34
    goto :goto_1

    .line 35
    :cond_2
    const/4 p1, 0x0

    .line 36
    :goto_1
    invoke-virtual {p0, p1}, Landroid/view/View;->setImportantForAccessibility(I)V

    .line 37
    .line 38
    .line 39
    return-void
.end method
