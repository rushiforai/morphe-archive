.class public Lnex;
.super Lpmw;
.source "PG"

# interfaces
.implements Lode;
.implements Lney;
.implements Lncn;
.implements Lnfc;


# static fields
.field private static final o:Lxhg;

.field private static final p:Lomh;


# instance fields
.field public A:Z

.field private B:Landroid/view/ViewGroup;

.field private C:Landroid/view/ViewGroup;

.field private D:Landroid/view/View;

.field private E:I

.field private F:Z

.field private G:Lbmr;

.field private H:Lcto;

.field private q:Lcom/google/android/material/appbar/CollapsingToolbarLayout;

.field private r:Lcom/google/android/material/appbar/CollapsingToolbarLayout;

.field protected final s:Z

.field public t:Landroid/view/ViewGroup;

.field public u:Landroid/view/ViewGroup;

.field protected v:Lcom/google/android/material/appbar/AppBarLayout;

.field protected w:Lcom/google/android/material/appbar/AppBarLayout;

.field public x:Landroid/support/v7/widget/Toolbar;

.field public y:Landroid/widget/ProgressBar;

.field public z:Landroid/view/ViewGroup;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/appcompat/CollapsingToolbarBaseActivity"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lnex;->o:Lxhg;

    .line 8
    .line 9
    const-string v0, "enable_settings_two_pane_display"

    .line 10
    .line 11
    const/4 v1, 0x0

    .line 12
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    sput-object v0, Lnex;->p:Lomh;

    .line 17
    .line 18
    return-void
.end method

.method public constructor <init>()V
    .locals 4

    .line 1
    invoke-direct {p0}, Lpmw;-><init>()V

    .line 2
    .line 3
    .line 4
    sget-object v0, Lnex;->p:Lomh;

    .line 5
    .line 6
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 7
    .line 8
    .line 9
    move-result-object v0

    .line 10
    check-cast v0, Ljava/lang/Boolean;

    .line 11
    .line 12
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 13
    .line 14
    .line 15
    move-result v0

    .line 16
    const/4 v1, 0x0

    .line 17
    if-eqz v0, :cond_0

    .line 18
    .line 19
    invoke-static {}, La;->I()Z

    .line 20
    .line 21
    .line 22
    move-result v0

    .line 23
    if-eqz v0, :cond_0

    .line 24
    .line 25
    invoke-virtual {p0}, Lnex;->z()Z

    .line 26
    .line 27
    .line 28
    move-result v0

    .line 29
    if-eqz v0, :cond_0

    .line 30
    .line 31
    invoke-static {}, Loaq;->f()Z

    .line 32
    .line 33
    .line 34
    move-result v0

    .line 35
    const/4 v2, 0x1

    .line 36
    if-eqz v0, :cond_1

    .line 37
    .line 38
    invoke-static {p0}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 39
    .line 40
    .line 41
    move-result-object v0

    .line 42
    const-string v3, "is_foldable_device"

    .line 43
    .line 44
    invoke-virtual {v0, v3, v1, v1}, Lqzm;->am(Ljava/lang/String;ZZ)Z

    .line 45
    .line 46
    .line 47
    move-result v0

    .line 48
    if-nez v0, :cond_1

    .line 49
    .line 50
    :cond_0
    move v2, v1

    .line 51
    :cond_1
    iput-boolean v2, p0, Lnex;->s:Z

    .line 52
    .line 53
    iput v1, p0, Lnex;->E:I

    .line 54
    .line 55
    iput-boolean v1, p0, Lnex;->F:Z

    .line 56
    .line 57
    return-void
.end method

.method private static t(Landroid/content/res/Configuration;)I
    .locals 0

    .line 1
    iget p0, p0, Landroid/content/res/Configuration;->uiMode:I

    .line 2
    .line 3
    and-int/lit8 p0, p0, 0x30

    .line 4
    .line 5
    return p0
.end method

.method private final x()Z
    .locals 3

    .line 1
    invoke-virtual {p0}, Lnex;->getResources()Landroid/content/res/Resources;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-virtual {v0}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    iget v1, v0, Landroid/util/DisplayMetrics;->widthPixels:I

    .line 10
    .line 11
    int-to-float v1, v1

    .line 12
    iget v2, v0, Landroid/util/DisplayMetrics;->density:F

    .line 13
    .line 14
    div-float/2addr v1, v2

    .line 15
    invoke-virtual {p0}, Lnex;->getResources()Landroid/content/res/Resources;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    const v2, 0x7f0709dd

    .line 20
    .line 21
    .line 22
    invoke-virtual {p0, v2}, Landroid/content/res/Resources;->getDimension(I)F

    .line 23
    .line 24
    .line 25
    move-result p0

    .line 26
    iget v0, v0, Landroid/util/DisplayMetrics;->density:F

    .line 27
    .line 28
    div-float/2addr p0, v0

    .line 29
    float-to-int p0, p0

    .line 30
    const/4 v0, 0x1

    .line 31
    shl-int/2addr p0, v0

    .line 32
    int-to-float p0, p0

    .line 33
    cmpl-float p0, v1, p0

    .line 34
    .line 35
    if-gez p0, :cond_0

    .line 36
    .line 37
    const/4 v0, 0x0

    .line 38
    :cond_0
    return v0
.end method


# virtual methods
.method public final A(Lac;)Lbj;
    .locals 1

    .line 1
    invoke-virtual {p0}, Laf;->fw()Laz;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-virtual {v0}, Laz;->j()Ljava/util/List;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    invoke-interface {v0}, Ljava/util/List;->isEmpty()Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    if-eqz v0, :cond_0

    .line 14
    .line 15
    invoke-virtual {p0, p1}, Lnex;->C(Lac;)Lbj;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    goto :goto_0

    .line 20
    :cond_0
    invoke-virtual {p0, p1}, Lnex;->C(Lac;)Lbj;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    invoke-virtual {p0}, Lbj;->k()V

    .line 25
    .line 26
    .line 27
    :goto_0
    return-object p0
.end method

.method protected final B(Lac;)Lbj;
    .locals 2

    .line 1
    invoke-virtual {p0}, Laf;->fw()Laz;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    new-instance v0, Lc;

    .line 6
    .line 7
    invoke-direct {v0, p0}, Lc;-><init>(Laz;)V

    .line 8
    .line 9
    .line 10
    const p0, 0x7f0b01e2

    .line 11
    .line 12
    .line 13
    const/4 v1, 0x0

    .line 14
    invoke-virtual {v0, p0, p1, v1}, Lbj;->m(ILac;Ljava/lang/String;)V

    .line 15
    .line 16
    .line 17
    return-object v0
.end method

.method public final C(Lac;)Lbj;
    .locals 2

    .line 1
    iget-boolean v0, p0, Lnex;->s:Z

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    instance-of v0, p1, Lcom/google/android/libraries/inputmethod/preferencewidgets/PreferenceHeaderFragment;

    .line 6
    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    invoke-virtual {p0, p1}, Lnex;->B(Lac;)Lbj;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    goto :goto_0

    .line 14
    :cond_0
    invoke-virtual {p0}, Laf;->fw()Laz;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    new-instance v0, Lc;

    .line 19
    .line 20
    invoke-direct {v0, p0}, Lc;-><init>(Laz;)V

    .line 21
    .line 22
    .line 23
    const p0, 0x7f0b022e

    .line 24
    .line 25
    .line 26
    const/4 v1, 0x0

    .line 27
    invoke-virtual {v0, p0, p1, v1}, Lbj;->m(ILac;Ljava/lang/String;)V

    .line 28
    .line 29
    .line 30
    move-object p0, v0

    .line 31
    goto :goto_0

    .line 32
    :cond_1
    invoke-virtual {p0, p1}, Lnex;->B(Lac;)Lbj;

    .line 33
    .line 34
    .line 35
    move-result-object p0

    .line 36
    :goto_0
    return-object p0
.end method

.method public synthetic D()Ljava/lang/String;
    .locals 0

    .line 1
    const-string p0, ""

    .line 2
    .line 3
    return-object p0
.end method

.method public final E(Ljava/lang/String;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lnex;->D:Landroid/view/View;

    .line 2
    .line 3
    invoke-static {p0, p1}, Lboz;->s(Landroid/view/View;Ljava/lang/CharSequence;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final F(I)V
    .locals 2

    .line 1
    iget-object v0, p0, Lnex;->z:Landroid/view/ViewGroup;

    .line 2
    .line 3
    invoke-virtual {v0}, Landroid/view/ViewGroup;->removeAllViews()V

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Lnex;->z:Landroid/view/ViewGroup;

    .line 7
    .line 8
    if-eqz p1, :cond_0

    .line 9
    .line 10
    const/4 v1, 0x0

    .line 11
    invoke-virtual {v0, v1}, Landroid/view/ViewGroup;->setVisibility(I)V

    .line 12
    .line 13
    .line 14
    invoke-static {p0}, Landroid/view/LayoutInflater;->from(Landroid/content/Context;)Landroid/view/LayoutInflater;

    .line 15
    .line 16
    .line 17
    move-result-object v0

    .line 18
    iget-object p0, p0, Lnex;->z:Landroid/view/ViewGroup;

    .line 19
    .line 20
    invoke-virtual {v0, p1, p0}, Landroid/view/LayoutInflater;->inflate(ILandroid/view/ViewGroup;)Landroid/view/View;

    .line 21
    .line 22
    .line 23
    goto :goto_0

    .line 24
    :cond_0
    const/16 p0, 0x8

    .line 25
    .line 26
    invoke-virtual {v0, p0}, Landroid/view/ViewGroup;->setVisibility(I)V

    .line 27
    .line 28
    .line 29
    :goto_0
    return-void
.end method

.method public final G(I)V
    .locals 2

    .line 1
    iget-boolean v0, p0, Lnex;->s:Z

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    iget-object v0, p0, Lnex;->C:Landroid/view/ViewGroup;

    .line 6
    .line 7
    invoke-virtual {v0}, Landroid/view/ViewGroup;->removeAllViews()V

    .line 8
    .line 9
    .line 10
    iget-object v0, p0, Lnex;->C:Landroid/view/ViewGroup;

    .line 11
    .line 12
    if-eqz p1, :cond_0

    .line 13
    .line 14
    const/4 v1, 0x0

    .line 15
    invoke-virtual {v0, v1}, Landroid/view/ViewGroup;->setVisibility(I)V

    .line 16
    .line 17
    .line 18
    invoke-static {p0}, Landroid/view/LayoutInflater;->from(Landroid/content/Context;)Landroid/view/LayoutInflater;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    iget-object p0, p0, Lnex;->C:Landroid/view/ViewGroup;

    .line 23
    .line 24
    invoke-virtual {v0, p1, p0}, Landroid/view/LayoutInflater;->inflate(ILandroid/view/ViewGroup;)Landroid/view/View;

    .line 25
    .line 26
    .line 27
    goto :goto_0

    .line 28
    :cond_0
    const/16 p0, 0x8

    .line 29
    .line 30
    invoke-virtual {v0, p0}, Landroid/view/ViewGroup;->setVisibility(I)V

    .line 31
    .line 32
    .line 33
    :cond_1
    :goto_0
    return-void
.end method

.method public final H(Z)V
    .locals 1

    .line 1
    iget-object p0, p0, Lnex;->y:Landroid/widget/ProgressBar;

    .line 2
    .line 3
    if-eqz p0, :cond_1

    .line 4
    .line 5
    const/4 v0, 0x1

    .line 6
    if-eq v0, p1, :cond_0

    .line 7
    .line 8
    const/16 p1, 0x8

    .line 9
    .line 10
    goto :goto_0

    .line 11
    :cond_0
    const/4 p1, 0x0

    .line 12
    :goto_0
    invoke-virtual {p0, p1}, Landroid/widget/ProgressBar;->setVisibility(I)V

    .line 13
    .line 14
    .line 15
    :cond_1
    return-void
.end method

.method public final I(Lac;)V
    .locals 1

    .line 1
    invoke-virtual {p0, p1}, Lnex;->A(Lac;)Lbj;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    check-cast p0, Lc;

    .line 6
    .line 7
    const/4 p1, 0x0

    .line 8
    const/4 v0, 0x1

    .line 9
    invoke-virtual {p0, p1, v0}, Lc;->h(ZZ)V

    .line 10
    .line 11
    .line 12
    return-void
.end method

.method protected final J()Z
    .locals 7

    .line 1
    :try_start_0
    invoke-static {p0}, Ldir;->j(Landroid/content/Context;)Ldir;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-virtual {v0, p0}, Ldir;->i(Landroid/app/Activity;)Z

    .line 6
    .line 7
    .line 8
    move-result p0
    :try_end_0
    .catch Ljava/lang/NoSuchMethodError; {:try_start_0 .. :try_end_0} :catch_0

    .line 9
    goto :goto_0

    .line 10
    :catch_0
    move-exception v0

    .line 11
    move-object p0, v0

    .line 12
    move-object v6, p0

    .line 13
    sget-object p0, Lnex;->o:Lxhg;

    .line 14
    .line 15
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    const/16 v4, 0x1e9

    .line 20
    .line 21
    const-string v5, "CollapsingToolbarBaseActivity.java"

    .line 22
    .line 23
    const-string v1, "SplitController method not found. Returning false."

    .line 24
    .line 25
    const-string v2, "com/google/android/libraries/inputmethod/appcompat/CollapsingToolbarBaseActivity"

    .line 26
    .line 27
    const-string v3, "isEmbedded"

    .line 28
    .line 29
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 30
    .line 31
    .line 32
    const/4 p0, 0x0

    .line 33
    :goto_0
    return p0
.end method

.method public final K()Z
    .locals 0

    .line 1
    iget-boolean p0, p0, Lnex;->A:Z

    .line 2
    .line 3
    return p0
.end method

.method public final N()Z
    .locals 0

    .line 1
    iget-boolean p0, p0, Lnex;->s:Z

    .line 2
    .line 3
    return p0
.end method

.method public final S(Ljava/lang/String;Landroid/os/Bundle;Lac;)V
    .locals 0

    .line 1
    invoke-static {p0, p1, p2}, Lac;->C(Landroid/content/Context;Ljava/lang/String;Landroid/os/Bundle;)Lac;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    const/4 p2, 0x0

    .line 6
    invoke-virtual {p1, p3, p2}, Lac;->am(Lac;I)V

    .line 7
    .line 8
    .line 9
    invoke-virtual {p0, p1}, Lnex;->A(Lac;)Lbj;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    check-cast p0, Lc;

    .line 14
    .line 15
    const/4 p1, 0x1

    .line 16
    invoke-virtual {p0, p2, p1}, Lc;->h(ZZ)V

    .line 17
    .line 18
    .line 19
    return-void
.end method

.method public final f(Lac;Ljava/lang/CharSequence;)V
    .locals 1

    .line 1
    iget-boolean v0, p0, Lnex;->s:Z

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    instance-of p1, p1, Lcom/google/android/libraries/inputmethod/preferencewidgets/PreferenceHeaderFragment;

    .line 6
    .line 7
    if-eqz p1, :cond_0

    .line 8
    .line 9
    iget-object p0, p0, Lnex;->r:Lcom/google/android/material/appbar/CollapsingToolbarLayout;

    .line 10
    .line 11
    invoke-virtual {p0, p2}, Lcom/google/android/material/appbar/CollapsingToolbarLayout;->g(Ljava/lang/CharSequence;)V

    .line 12
    .line 13
    .line 14
    goto :goto_0

    .line 15
    :cond_0
    iget-object p0, p0, Lnex;->q:Lcom/google/android/material/appbar/CollapsingToolbarLayout;

    .line 16
    .line 17
    invoke-virtual {p0, p2}, Lcom/google/android/material/appbar/CollapsingToolbarLayout;->g(Ljava/lang/CharSequence;)V

    .line 18
    .line 19
    .line 20
    goto :goto_0

    .line 21
    :cond_1
    iget-object p0, p0, Lnex;->r:Lcom/google/android/material/appbar/CollapsingToolbarLayout;

    .line 22
    .line 23
    invoke-virtual {p0, p2}, Lcom/google/android/material/appbar/CollapsingToolbarLayout;->g(Ljava/lang/CharSequence;)V

    .line 24
    .line 25
    .line 26
    :goto_0
    return-void
.end method

.method public ft()V
    .locals 2

    .line 1
    invoke-virtual {p0}, Laf;->fw()Laz;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-virtual {v0}, Laz;->a()I

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    if-lez v1, :cond_0

    .line 10
    .line 11
    const/4 p0, 0x0

    .line 12
    invoke-virtual {v0, p0}, Laz;->ak(I)Z

    .line 13
    .line 14
    .line 15
    goto :goto_0

    .line 16
    :cond_0
    invoke-virtual {p0}, Lnex;->finishAfterTransition()V

    .line 17
    .line 18
    .line 19
    :goto_0
    return-void
.end method

.method public final fv()V
    .locals 2

    .line 1
    iget-object v0, p0, Lnex;->z:Landroid/view/ViewGroup;

    .line 2
    .line 3
    const/16 v1, 0x207

    .line 4
    .line 5
    invoke-static {v0, p0, v1}, Lrfl;->y(Landroid/view/ViewGroup;Landroid/app/Activity;I)V

    .line 6
    .line 7
    .line 8
    iget-boolean v0, p0, Lnex;->s:Z

    .line 9
    .line 10
    if-eqz v0, :cond_0

    .line 11
    .line 12
    iget-object v0, p0, Lnex;->C:Landroid/view/ViewGroup;

    .line 13
    .line 14
    invoke-static {v0, p0, v1}, Lrfl;->y(Landroid/view/ViewGroup;Landroid/app/Activity;I)V

    .line 15
    .line 16
    .line 17
    :cond_0
    return-void
.end method

.method public final j(Landroid/support/v7/widget/Toolbar;)V
    .locals 0

    .line 1
    invoke-super {p0, p1}, Lpmw;->j(Landroid/support/v7/widget/Toolbar;)V

    .line 2
    .line 3
    .line 4
    iget-boolean p1, p0, Lnex;->F:Z

    .line 5
    .line 6
    if-eqz p1, :cond_0

    .line 7
    .line 8
    invoke-virtual {p0}, Lck;->h()Lbz;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    if-eqz p0, :cond_0

    .line 13
    .line 14
    const/4 p1, 0x1

    .line 15
    invoke-virtual {p0, p1}, Lbz;->g(Z)V

    .line 16
    .line 17
    .line 18
    invoke-virtual {p0}, Lbz;->t()V

    .line 19
    .line 20
    .line 21
    invoke-virtual {p0}, Lbz;->s()V

    .line 22
    .line 23
    .line 24
    :cond_0
    return-void
.end method

.method public onConfigurationChanged(Landroid/content/res/Configuration;)V
    .locals 2

    .line 1
    invoke-super {p0, p1}, Lpmw;->onConfigurationChanged(Landroid/content/res/Configuration;)V

    .line 2
    .line 3
    .line 4
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 5
    .line 6
    const/16 v1, 0x1c

    .line 7
    .line 8
    if-lt v0, v1, :cond_0

    .line 9
    .line 10
    invoke-static {p1}, Lnex;->t(Landroid/content/res/Configuration;)I

    .line 11
    .line 12
    .line 13
    move-result p1

    .line 14
    iget v0, p0, Lnex;->E:I

    .line 15
    .line 16
    if-eq p1, v0, :cond_0

    .line 17
    .line 18
    iput p1, p0, Lnex;->E:I

    .line 19
    .line 20
    invoke-static {p0}, Lbjr;->a(Landroid/app/Activity;)V

    .line 21
    .line 22
    .line 23
    :cond_0
    return-void
.end method

.method protected onCreate(Landroid/os/Bundle;)V
    .locals 12

    .line 1
    invoke-static {p0}, Ldsu;->a(Landroid/content/Context;)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x1

    .line 6
    if-eqz v0, :cond_0

    .line 7
    .line 8
    iput-boolean v1, p0, Lnex;->F:Z

    .line 9
    .line 10
    const v0, 0x7f150358

    .line 11
    .line 12
    .line 13
    invoke-virtual {p0, v0}, Lck;->setTheme(I)V

    .line 14
    .line 15
    .line 16
    goto :goto_0

    .line 17
    :cond_0
    invoke-static {}, La;->I()Z

    .line 18
    .line 19
    .line 20
    move-result v0

    .line 21
    if-eqz v0, :cond_1

    .line 22
    .line 23
    const v0, 0x7f150357

    .line 24
    .line 25
    .line 26
    invoke-virtual {p0, v0}, Lck;->setTheme(I)V

    .line 27
    .line 28
    .line 29
    goto :goto_0

    .line 30
    :cond_1
    const v0, 0x7f15024e

    .line 31
    .line 32
    .line 33
    invoke-virtual {p0, v0}, Lck;->setTheme(I)V

    .line 34
    .line 35
    .line 36
    :goto_0
    sget v0, Lvxm;->a:I

    .line 37
    .line 38
    new-instance v0, Lxyt;

    .line 39
    .line 40
    const/4 v2, 0x0

    .line 41
    invoke-direct {v0, v2}, Lxyt;-><init>([B)V

    .line 42
    .line 43
    .line 44
    new-instance v3, Lvxo;

    .line 45
    .line 46
    invoke-direct {v3, v0}, Lvxo;-><init>(Lxyt;)V

    .line 47
    .line 48
    .line 49
    invoke-static {p0, v3}, Lvxm;->a(Landroid/app/Activity;Lvxo;)V

    .line 50
    .line 51
    .line 52
    invoke-virtual {p0}, Lnex;->z()Z

    .line 53
    .line 54
    .line 55
    move-result v0

    .line 56
    const/4 v3, 0x0

    .line 57
    if-eqz v0, :cond_2

    .line 58
    .line 59
    sget-object v0, Lnex;->o:Lxhg;

    .line 60
    .line 61
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 62
    .line 63
    .line 64
    move-result-object v0

    .line 65
    check-cast v0, Lxhd;

    .line 66
    .line 67
    const/16 v4, 0x1cc

    .line 68
    .line 69
    const-string v5, "CollapsingToolbarBaseActivity.java"

    .line 70
    .line 71
    const-string v6, "com/google/android/libraries/inputmethod/appcompat/CollapsingToolbarBaseActivity"

    .line 72
    .line 73
    const-string v7, "twoPaneAllowed"

    .line 74
    .line 75
    invoke-interface {v0, v6, v7, v4, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 76
    .line 77
    .line 78
    move-result-object v0

    .line 79
    move-object v4, v0

    .line 80
    check-cast v4, Lxhd;

    .line 81
    .line 82
    iget-boolean v0, p0, Lnex;->s:Z

    .line 83
    .line 84
    invoke-static {v0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 85
    .line 86
    .line 87
    move-result-object v6

    .line 88
    invoke-direct {p0}, Lnex;->x()Z

    .line 89
    .line 90
    .line 91
    move-result v5

    .line 92
    invoke-static {v5}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 93
    .line 94
    .line 95
    move-result-object v7

    .line 96
    invoke-static {}, La;->I()Z

    .line 97
    .line 98
    .line 99
    move-result v5

    .line 100
    invoke-static {v5}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 101
    .line 102
    .line 103
    move-result-object v8

    .line 104
    invoke-virtual {p0}, Lnex;->J()Z

    .line 105
    .line 106
    .line 107
    move-result v5

    .line 108
    invoke-static {v5}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 109
    .line 110
    .line 111
    move-result-object v9

    .line 112
    const-string v5, "twoPaneAllowed: flag enabled %s, screen allowed %s, Api Allowed %s Embedded %s"

    .line 113
    .line 114
    invoke-interface/range {v4 .. v9}, Lxhd;->P(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 115
    .line 116
    .line 117
    if-eqz v0, :cond_2

    .line 118
    .line 119
    invoke-direct {p0}, Lnex;->x()Z

    .line 120
    .line 121
    .line 122
    move-result v0

    .line 123
    if-eqz v0, :cond_2

    .line 124
    .line 125
    invoke-static {}, La;->I()Z

    .line 126
    .line 127
    .line 128
    move-result v0

    .line 129
    if-eqz v0, :cond_2

    .line 130
    .line 131
    invoke-virtual {p0}, Lnex;->J()Z

    .line 132
    .line 133
    .line 134
    move-result v0

    .line 135
    if-nez v0, :cond_2

    .line 136
    .line 137
    move v0, v1

    .line 138
    goto :goto_1

    .line 139
    :cond_2
    move v0, v3

    .line 140
    :goto_1
    iput-boolean v0, p0, Lnex;->A:Z

    .line 141
    .line 142
    invoke-super {p0, p1}, Lpmw;->onCreate(Landroid/os/Bundle;)V

    .line 143
    .line 144
    .line 145
    invoke-virtual {p0}, Laf;->fw()Laz;

    .line 146
    .line 147
    .line 148
    move-result-object p1

    .line 149
    iget-boolean v0, p0, Lnex;->s:Z

    .line 150
    .line 151
    iget-boolean v4, p0, Lnex;->F:Z

    .line 152
    .line 153
    const v5, 0x7f0b01c6

    .line 154
    .line 155
    .line 156
    const v6, 0x7f0b013b

    .line 157
    .line 158
    .line 159
    const v7, 0x7f0b00c6

    .line 160
    .line 161
    .line 162
    const v8, 0x7f0b0113

    .line 163
    .line 164
    .line 165
    if-eqz v0, :cond_6

    .line 166
    .line 167
    if-eq v1, v4, :cond_3

    .line 168
    .line 169
    const v0, 0x7f0e0804

    .line 170
    .line 171
    .line 172
    goto :goto_2

    .line 173
    :cond_3
    const v0, 0x7f0e0118

    .line 174
    .line 175
    .line 176
    :goto_2
    invoke-super {p0, v0}, Lpmw;->setContentView(I)V

    .line 177
    .line 178
    .line 179
    const v0, 0x7f0b022a

    .line 180
    .line 181
    .line 182
    invoke-virtual {p0, v0}, Lck;->findViewById(I)Landroid/view/View;

    .line 183
    .line 184
    .line 185
    move-result-object v0

    .line 186
    check-cast v0, Lcom/google/android/material/appbar/AppBarLayout;

    .line 187
    .line 188
    iput-object v0, p0, Lnex;->v:Lcom/google/android/material/appbar/AppBarLayout;

    .line 189
    .line 190
    const v4, 0x7f0b022c

    .line 191
    .line 192
    .line 193
    invoke-virtual {v0, v4}, Lcom/google/android/material/appbar/AppBarLayout;->findViewById(I)Landroid/view/View;

    .line 194
    .line 195
    .line 196
    move-result-object v0

    .line 197
    check-cast v0, Lcom/google/android/material/appbar/CollapsingToolbarLayout;

    .line 198
    .line 199
    iput-object v0, p0, Lnex;->q:Lcom/google/android/material/appbar/CollapsingToolbarLayout;

    .line 200
    .line 201
    const v0, 0x7f0b0229

    .line 202
    .line 203
    .line 204
    invoke-virtual {p0, v0}, Lck;->findViewById(I)Landroid/view/View;

    .line 205
    .line 206
    .line 207
    move-result-object v4

    .line 208
    check-cast v4, Landroid/support/v7/widget/Toolbar;

    .line 209
    .line 210
    iput-object v4, p0, Lnex;->x:Landroid/support/v7/widget/Toolbar;

    .line 211
    .line 212
    const v4, 0x7f0b022f

    .line 213
    .line 214
    .line 215
    invoke-virtual {p0, v4}, Lck;->findViewById(I)Landroid/view/View;

    .line 216
    .line 217
    .line 218
    move-result-object v4

    .line 219
    check-cast v4, Landroid/widget/ProgressBar;

    .line 220
    .line 221
    iput-object v4, p0, Lnex;->y:Landroid/widget/ProgressBar;

    .line 222
    .line 223
    const v4, 0x7f0b022e

    .line 224
    .line 225
    .line 226
    invoke-virtual {p0, v4}, Lck;->findViewById(I)Landroid/view/View;

    .line 227
    .line 228
    .line 229
    move-result-object v4

    .line 230
    check-cast v4, Landroid/view/ViewGroup;

    .line 231
    .line 232
    iput-object v4, p0, Lnex;->B:Landroid/view/ViewGroup;

    .line 233
    .line 234
    invoke-virtual {p0, v6}, Lck;->findViewById(I)Landroid/view/View;

    .line 235
    .line 236
    .line 237
    move-result-object v4

    .line 238
    check-cast v4, Landroid/view/ViewGroup;

    .line 239
    .line 240
    iput-object v4, p0, Lnex;->C:Landroid/view/ViewGroup;

    .line 241
    .line 242
    const v4, 0x7f0b022b

    .line 243
    .line 244
    .line 245
    invoke-virtual {p0, v4}, Lck;->findViewById(I)Landroid/view/View;

    .line 246
    .line 247
    .line 248
    move-result-object v4

    .line 249
    check-cast v4, Landroid/view/ViewGroup;

    .line 250
    .line 251
    iput-object v4, p0, Lnex;->z:Landroid/view/ViewGroup;

    .line 252
    .line 253
    const v4, 0x7f0b0620

    .line 254
    .line 255
    .line 256
    invoke-virtual {p0, v4}, Lck;->findViewById(I)Landroid/view/View;

    .line 257
    .line 258
    .line 259
    move-result-object v4

    .line 260
    check-cast v4, Landroid/view/ViewGroup;

    .line 261
    .line 262
    iput-object v4, p0, Lnex;->t:Landroid/view/ViewGroup;

    .line 263
    .line 264
    const v4, 0x7f0b022d

    .line 265
    .line 266
    .line 267
    invoke-virtual {p0, v4}, Lck;->findViewById(I)Landroid/view/View;

    .line 268
    .line 269
    .line 270
    move-result-object v4

    .line 271
    check-cast v4, Landroid/view/ViewGroup;

    .line 272
    .line 273
    iput-object v4, p0, Lnex;->u:Landroid/view/ViewGroup;

    .line 274
    .line 275
    invoke-virtual {p0, v8}, Lck;->findViewById(I)Landroid/view/View;

    .line 276
    .line 277
    .line 278
    move-result-object v4

    .line 279
    check-cast v4, Lcom/google/android/material/appbar/AppBarLayout;

    .line 280
    .line 281
    iput-object v4, p0, Lnex;->w:Lcom/google/android/material/appbar/AppBarLayout;

    .line 282
    .line 283
    invoke-virtual {v4, v5}, Lcom/google/android/material/appbar/AppBarLayout;->findViewById(I)Landroid/view/View;

    .line 284
    .line 285
    .line 286
    move-result-object v4

    .line 287
    check-cast v4, Lcom/google/android/material/appbar/CollapsingToolbarLayout;

    .line 288
    .line 289
    iput-object v4, p0, Lnex;->r:Lcom/google/android/material/appbar/CollapsingToolbarLayout;

    .line 290
    .line 291
    iget-boolean v4, p0, Lnex;->A:Z

    .line 292
    .line 293
    if-eqz v4, :cond_5

    .line 294
    .line 295
    new-instance v4, Lcto;

    .line 296
    .line 297
    sget v5, Lctt;->a:I

    .line 298
    .line 299
    sget-object v5, Lctv;->c:Lctu;

    .line 300
    .line 301
    invoke-virtual {v5, p0}, Lctu;->a(Landroid/content/Context;)Lctv;

    .line 302
    .line 303
    .line 304
    move-result-object v5

    .line 305
    invoke-direct {v4, v5}, Lcto;-><init>(Lctv;)V

    .line 306
    .line 307
    .line 308
    iput-object v4, p0, Lnex;->H:Lcto;

    .line 309
    .line 310
    new-instance v4, Lbmd;

    .line 311
    .line 312
    const/4 v5, 0x2

    .line 313
    invoke-direct {v4, p0, v5}, Lbmd;-><init>(Lnex;I)V

    .line 314
    .line 315
    .line 316
    iput-object v4, p0, Lnex;->G:Lbmr;

    .line 317
    .line 318
    iget-object v4, p0, Lnex;->H:Lcto;

    .line 319
    .line 320
    sget-object v5, Lnqi;->b:Lnqi;

    .line 321
    .line 322
    iget-object v6, p0, Lnex;->G:Lbmr;

    .line 323
    .line 324
    const-string v7, "executor"

    .line 325
    .line 326
    invoke-static {v5, v7}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 327
    .line 328
    .line 329
    const-string v9, "consumer"

    .line 330
    .line 331
    invoke-static {v6, v9}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 332
    .line 333
    .line 334
    iget-object v10, v4, Lcto;->b:Lgna;

    .line 335
    .line 336
    iget-object v4, v4, Lcto;->a:Lctv;

    .line 337
    .line 338
    check-cast v4, Lctw;

    .line 339
    .line 340
    invoke-virtual {v4, p0}, Lctw;->a(Landroid/content/Context;)Ladhd;

    .line 341
    .line 342
    .line 343
    move-result-object v4

    .line 344
    invoke-static {v5, v7}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 345
    .line 346
    .line 347
    invoke-static {v6, v9}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 348
    .line 349
    .line 350
    iget-object v7, v10, Lgna;->a:Ljava/lang/Object;

    .line 351
    .line 352
    invoke-interface {v7}, Ljava/util/concurrent/locks/Lock;->lock()V

    .line 353
    .line 354
    .line 355
    :try_start_0
    iget-object v9, v10, Lgna;->b:Ljava/lang/Object;

    .line 356
    .line 357
    invoke-interface {v9, v6}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 358
    .line 359
    .line 360
    move-result-object v10

    .line 361
    if-nez v10, :cond_4

    .line 362
    .line 363
    invoke-static {v5}, Lacyo;->aN(Ljava/util/concurrent/Executor;)Ladcf;

    .line 364
    .line 365
    .line 366
    move-result-object v5

    .line 367
    invoke-static {v5}, Ladcl;->g(Lacwc;)Ladci;

    .line 368
    .line 369
    .line 370
    move-result-object v5

    .line 371
    new-instance v10, Lwi;

    .line 372
    .line 373
    const/4 v11, 0x5

    .line 374
    invoke-direct {v10, v4, v6, v2, v11}, Lwi;-><init>(Ladhd;Lbmr;Lacvx;I)V

    .line 375
    .line 376
    .line 377
    const/4 v4, 0x3

    .line 378
    invoke-static {v5, v2, v3, v10, v4}, Lacyz;->n(Ladci;Lacwc;ILacxw;I)Ladds;

    .line 379
    .line 380
    .line 381
    move-result-object v2

    .line 382
    invoke-interface {v9, v6, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 383
    .line 384
    .line 385
    :cond_4
    invoke-interface {v7}, Ljava/util/concurrent/locks/Lock;->unlock()V

    .line 386
    .line 387
    .line 388
    iget-object v2, p0, Lnex;->v:Lcom/google/android/material/appbar/AppBarLayout;

    .line 389
    .line 390
    invoke-virtual {v2, v0}, Lcom/google/android/material/appbar/AppBarLayout;->findViewById(I)Landroid/view/View;

    .line 391
    .line 392
    .line 393
    move-result-object v0

    .line 394
    check-cast v0, Landroid/support/v7/widget/Toolbar;

    .line 395
    .line 396
    invoke-virtual {p0, v0}, Lck;->j(Landroid/support/v7/widget/Toolbar;)V

    .line 397
    .line 398
    .line 399
    goto :goto_4

    .line 400
    :catchall_0
    move-exception v0

    .line 401
    move-object p0, v0

    .line 402
    invoke-interface {v7}, Ljava/util/concurrent/locks/Lock;->unlock()V

    .line 403
    .line 404
    .line 405
    throw p0

    .line 406
    :cond_5
    iget-object v0, p0, Lnex;->w:Lcom/google/android/material/appbar/AppBarLayout;

    .line 407
    .line 408
    invoke-virtual {v0, v7}, Lcom/google/android/material/appbar/AppBarLayout;->findViewById(I)Landroid/view/View;

    .line 409
    .line 410
    .line 411
    move-result-object v0

    .line 412
    check-cast v0, Landroid/support/v7/widget/Toolbar;

    .line 413
    .line 414
    invoke-virtual {p0, v0}, Lck;->j(Landroid/support/v7/widget/Toolbar;)V

    .line 415
    .line 416
    .line 417
    goto :goto_4

    .line 418
    :cond_6
    if-eq v1, v4, :cond_7

    .line 419
    .line 420
    const v0, 0x7f0e0035

    .line 421
    .line 422
    .line 423
    goto :goto_3

    .line 424
    :cond_7
    const v0, 0x7f0e0117

    .line 425
    .line 426
    .line 427
    :goto_3
    invoke-super {p0, v0}, Lpmw;->setContentView(I)V

    .line 428
    .line 429
    .line 430
    invoke-virtual {p0, v8}, Lck;->findViewById(I)Landroid/view/View;

    .line 431
    .line 432
    .line 433
    move-result-object v0

    .line 434
    check-cast v0, Lcom/google/android/material/appbar/AppBarLayout;

    .line 435
    .line 436
    invoke-virtual {v0, v7}, Lcom/google/android/material/appbar/AppBarLayout;->findViewById(I)Landroid/view/View;

    .line 437
    .line 438
    .line 439
    move-result-object v2

    .line 440
    check-cast v2, Landroid/support/v7/widget/Toolbar;

    .line 441
    .line 442
    iput-object v2, p0, Lnex;->x:Landroid/support/v7/widget/Toolbar;

    .line 443
    .line 444
    invoke-virtual {p0, v2}, Lck;->j(Landroid/support/v7/widget/Toolbar;)V

    .line 445
    .line 446
    .line 447
    const v2, 0x7f0b0733

    .line 448
    .line 449
    .line 450
    invoke-virtual {p0, v2}, Lck;->findViewById(I)Landroid/view/View;

    .line 451
    .line 452
    .line 453
    move-result-object v2

    .line 454
    check-cast v2, Landroid/widget/ProgressBar;

    .line 455
    .line 456
    iput-object v2, p0, Lnex;->y:Landroid/widget/ProgressBar;

    .line 457
    .line 458
    const v2, 0x7f0b01e2

    .line 459
    .line 460
    .line 461
    invoke-virtual {p0, v2}, Lck;->findViewById(I)Landroid/view/View;

    .line 462
    .line 463
    .line 464
    move-result-object v2

    .line 465
    check-cast v2, Landroid/view/ViewGroup;

    .line 466
    .line 467
    iput-object v2, p0, Lnex;->B:Landroid/view/ViewGroup;

    .line 468
    .line 469
    invoke-virtual {p0, v6}, Lck;->findViewById(I)Landroid/view/View;

    .line 470
    .line 471
    .line 472
    move-result-object v2

    .line 473
    check-cast v2, Landroid/view/ViewGroup;

    .line 474
    .line 475
    iput-object v2, p0, Lnex;->z:Landroid/view/ViewGroup;

    .line 476
    .line 477
    invoke-virtual {v0, v5}, Lcom/google/android/material/appbar/AppBarLayout;->findViewById(I)Landroid/view/View;

    .line 478
    .line 479
    .line 480
    move-result-object v0

    .line 481
    check-cast v0, Lcom/google/android/material/appbar/CollapsingToolbarLayout;

    .line 482
    .line 483
    iput-object v0, p0, Lnex;->r:Lcom/google/android/material/appbar/CollapsingToolbarLayout;

    .line 484
    .line 485
    :goto_4
    const v0, 0x1020002

    .line 486
    .line 487
    .line 488
    invoke-virtual {p0, v0}, Lck;->findViewById(I)Landroid/view/View;

    .line 489
    .line 490
    .line 491
    move-result-object v0

    .line 492
    iput-object v0, p0, Lnex;->D:Landroid/view/View;

    .line 493
    .line 494
    iget-boolean v0, p0, Lnex;->F:Z

    .line 495
    .line 496
    if-nez v0, :cond_8

    .line 497
    .line 498
    invoke-static {}, La;->I()Z

    .line 499
    .line 500
    .line 501
    move-result v0

    .line 502
    if-eqz v0, :cond_8

    .line 503
    .line 504
    invoke-virtual {p0}, Lnex;->getResources()Landroid/content/res/Resources;

    .line 505
    .line 506
    .line 507
    move-result-object v0

    .line 508
    const v2, 0x7f07016d

    .line 509
    .line 510
    .line 511
    invoke-virtual {v0, v2}, Landroid/content/res/Resources;->getDimension(I)F

    .line 512
    .line 513
    .line 514
    move-result v0

    .line 515
    float-to-int v0, v0

    .line 516
    iget-object v2, p0, Lnex;->r:Lcom/google/android/material/appbar/CollapsingToolbarLayout;

    .line 517
    .line 518
    invoke-virtual {v2, v0}, Lcom/google/android/material/appbar/CollapsingToolbarLayout;->d(I)V

    .line 519
    .line 520
    .line 521
    iget-object v2, p0, Lnex;->r:Lcom/google/android/material/appbar/CollapsingToolbarLayout;

    .line 522
    .line 523
    invoke-virtual {v2}, Lcom/google/android/material/appbar/CollapsingToolbarLayout;->i()V

    .line 524
    .line 525
    .line 526
    iget-object v2, p0, Lnex;->q:Lcom/google/android/material/appbar/CollapsingToolbarLayout;

    .line 527
    .line 528
    if-eqz v2, :cond_8

    .line 529
    .line 530
    invoke-virtual {v2, v0}, Lcom/google/android/material/appbar/CollapsingToolbarLayout;->d(I)V

    .line 531
    .line 532
    .line 533
    iget-object v0, p0, Lnex;->q:Lcom/google/android/material/appbar/CollapsingToolbarLayout;

    .line 534
    .line 535
    invoke-virtual {v0}, Lcom/google/android/material/appbar/CollapsingToolbarLayout;->i()V

    .line 536
    .line 537
    .line 538
    :cond_8
    iget-object v0, p0, Lnex;->z:Landroid/view/ViewGroup;

    .line 539
    .line 540
    const/16 v2, 0x8

    .line 541
    .line 542
    invoke-virtual {v0, v2}, Landroid/view/ViewGroup;->setVisibility(I)V

    .line 543
    .line 544
    .line 545
    new-instance v0, Lnew;

    .line 546
    .line 547
    invoke-direct {v0, p0}, Lnew;-><init>(Lnex;)V

    .line 548
    .line 549
    .line 550
    invoke-virtual {p1, v0, v3}, Laz;->al(La;Z)V

    .line 551
    .line 552
    .line 553
    sget p1, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 554
    .line 555
    const/16 v0, 0x1c

    .line 556
    .line 557
    if-lt p1, v0, :cond_9

    .line 558
    .line 559
    invoke-virtual {p0}, Lnex;->getResources()Landroid/content/res/Resources;

    .line 560
    .line 561
    .line 562
    move-result-object p1

    .line 563
    invoke-virtual {p1}, Landroid/content/res/Resources;->getConfiguration()Landroid/content/res/Configuration;

    .line 564
    .line 565
    .line 566
    move-result-object p1

    .line 567
    invoke-static {p1}, Lnex;->t(Landroid/content/res/Configuration;)I

    .line 568
    .line 569
    .line 570
    move-result p1

    .line 571
    iput p1, p0, Lnex;->E:I

    .line 572
    .line 573
    :cond_9
    const p1, 0x7f060ad3

    .line 574
    .line 575
    .line 576
    invoke-virtual {p0, p1}, Lnex;->getColorStateList(I)Landroid/content/res/ColorStateList;

    .line 577
    .line 578
    .line 579
    move-result-object p1

    .line 580
    invoke-virtual {p1}, Landroid/content/res/ColorStateList;->getDefaultColor()I

    .line 581
    .line 582
    .line 583
    move-result p1

    .line 584
    iget-boolean v0, p0, Lnex;->s:Z

    .line 585
    .line 586
    if-eqz v0, :cond_b

    .line 587
    .line 588
    iget-object v0, p0, Lnex;->u:Landroid/view/ViewGroup;

    .line 589
    .line 590
    invoke-virtual {v0, p1}, Landroid/view/ViewGroup;->setBackgroundColor(I)V

    .line 591
    .line 592
    .line 593
    iget-object v0, p0, Lnex;->v:Lcom/google/android/material/appbar/AppBarLayout;

    .line 594
    .line 595
    invoke-virtual {v0, p1}, Lcom/google/android/material/appbar/AppBarLayout;->setBackgroundColor(I)V

    .line 596
    .line 597
    .line 598
    const v0, 0x7f060ad5

    .line 599
    .line 600
    .line 601
    invoke-virtual {p0, v0}, Lnex;->getColorStateList(I)Landroid/content/res/ColorStateList;

    .line 602
    .line 603
    .line 604
    move-result-object v0

    .line 605
    invoke-virtual {v0}, Landroid/content/res/ColorStateList;->getDefaultColor()I

    .line 606
    .line 607
    .line 608
    move-result v0

    .line 609
    iget-boolean v2, p0, Lnex;->A:Z

    .line 610
    .line 611
    if-ne v1, v2, :cond_a

    .line 612
    .line 613
    move p1, v0

    .line 614
    :cond_a
    iget-object v0, p0, Lnex;->t:Landroid/view/ViewGroup;

    .line 615
    .line 616
    invoke-virtual {v0, p1}, Landroid/view/ViewGroup;->setBackgroundColor(I)V

    .line 617
    .line 618
    .line 619
    iget-object p0, p0, Lnex;->w:Lcom/google/android/material/appbar/AppBarLayout;

    .line 620
    .line 621
    invoke-virtual {p0, p1}, Lcom/google/android/material/appbar/AppBarLayout;->setBackgroundColor(I)V

    .line 622
    .line 623
    .line 624
    goto :goto_5

    .line 625
    :cond_b
    iget-object v0, p0, Lnex;->B:Landroid/view/ViewGroup;

    .line 626
    .line 627
    invoke-virtual {v0, p1}, Landroid/view/ViewGroup;->setBackgroundColor(I)V

    .line 628
    .line 629
    .line 630
    invoke-virtual {p0, v8}, Lck;->findViewById(I)Landroid/view/View;

    .line 631
    .line 632
    .line 633
    move-result-object v0

    .line 634
    invoke-virtual {v0, p1}, Landroid/view/View;->setBackgroundColor(I)V

    .line 635
    .line 636
    .line 637
    const v0, 0x7f0b01e3

    .line 638
    .line 639
    .line 640
    invoke-virtual {p0, v0}, Lck;->findViewById(I)Landroid/view/View;

    .line 641
    .line 642
    .line 643
    move-result-object p0

    .line 644
    if-eqz p0, :cond_c

    .line 645
    .line 646
    invoke-virtual {p0, p1}, Landroid/view/View;->setBackgroundColor(I)V

    .line 647
    .line 648
    .line 649
    :cond_c
    :goto_5
    return-void
.end method

.method protected onDestroy()V
    .locals 4

    .line 1
    invoke-super {p0}, Lpmw;->onDestroy()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Lnex;->H:Lcto;

    .line 5
    .line 6
    if-eqz v0, :cond_1

    .line 7
    .line 8
    iget-object p0, p0, Lnex;->G:Lbmr;

    .line 9
    .line 10
    if-eqz p0, :cond_1

    .line 11
    .line 12
    iget-object v0, v0, Lcto;->b:Lgna;

    .line 13
    .line 14
    iget-object v1, v0, Lgna;->a:Ljava/lang/Object;

    .line 15
    .line 16
    invoke-interface {v1}, Ljava/util/concurrent/locks/Lock;->lock()V

    .line 17
    .line 18
    .line 19
    :try_start_0
    iget-object v0, v0, Lgna;->b:Ljava/lang/Object;

    .line 20
    .line 21
    invoke-interface {v0, p0}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 22
    .line 23
    .line 24
    move-result-object v2

    .line 25
    check-cast v2, Ladds;

    .line 26
    .line 27
    if-eqz v2, :cond_0

    .line 28
    .line 29
    const/4 v3, 0x0

    .line 30
    invoke-interface {v2, v3}, Ladds;->t(Ljava/util/concurrent/CancellationException;)V

    .line 31
    .line 32
    .line 33
    :cond_0
    invoke-interface {v0, p0}, Ljava/util/Map;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 34
    .line 35
    .line 36
    move-result-object p0

    .line 37
    check-cast p0, Ladds;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 38
    .line 39
    invoke-interface {v1}, Ljava/util/concurrent/locks/Lock;->unlock()V

    .line 40
    .line 41
    .line 42
    goto :goto_0

    .line 43
    :catchall_0
    move-exception p0

    .line 44
    invoke-interface {v1}, Ljava/util/concurrent/locks/Lock;->unlock()V

    .line 45
    .line 46
    .line 47
    throw p0

    .line 48
    :cond_1
    :goto_0
    return-void
.end method

.method public onOptionsItemSelected(Landroid/view/MenuItem;)Z
    .locals 2

    .line 1
    invoke-interface {p1}, Landroid/view/MenuItem;->getItemId()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const v1, 0x102002c

    .line 6
    .line 7
    .line 8
    if-ne v0, v1, :cond_0

    .line 9
    .line 10
    invoke-virtual {p0}, Lmr;->onBackPressed()V

    .line 11
    .line 12
    .line 13
    const/4 p0, 0x1

    .line 14
    goto :goto_0

    .line 15
    :cond_0
    invoke-super {p0, p1}, Lpmw;->onOptionsItemSelected(Landroid/view/MenuItem;)Z

    .line 16
    .line 17
    .line 18
    move-result p0

    .line 19
    :goto_0
    return p0
.end method

.method public final setContentView(I)V
    .locals 1

    .line 1
    iget-object v0, p0, Lnex;->B:Landroid/view/ViewGroup;

    .line 2
    .line 3
    invoke-virtual {v0}, Landroid/view/ViewGroup;->removeAllViews()V

    .line 4
    .line 5
    .line 6
    if-eqz p1, :cond_0

    .line 7
    .line 8
    invoke-static {p0}, Landroid/view/LayoutInflater;->from(Landroid/content/Context;)Landroid/view/LayoutInflater;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    iget-object p0, p0, Lnex;->B:Landroid/view/ViewGroup;

    .line 13
    .line 14
    invoke-virtual {v0, p1, p0}, Landroid/view/LayoutInflater;->inflate(ILandroid/view/ViewGroup;)Landroid/view/View;

    .line 15
    .line 16
    .line 17
    :cond_0
    return-void
.end method

.method public synthetic u()I
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method protected z()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method
