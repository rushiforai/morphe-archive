.class public Lrad;
.super Lnex;
.source "PG"

# interfaces
.implements Lav;


# instance fields
.field public C:Lmrb;

.field private o:Ljava/lang/String;

.field private p:Z


# direct methods
.method public constructor <init>()V
    .locals 1

    .line 1
    invoke-direct {p0}, Lnex;-><init>()V

    .line 2
    .line 3
    .line 4
    const-string v0, ""

    .line 5
    .line 6
    iput-object v0, p0, Lrad;->o:Ljava/lang/String;

    .line 7
    .line 8
    const/4 v0, 0x1

    .line 9
    iput-boolean v0, p0, Lrad;->p:Z

    .line 10
    .line 11
    return-void
.end method

.method private final ac(Lac;)V
    .locals 2

    .line 1
    iget-object v0, p0, Lrad;->u:Landroid/view/ViewGroup;

    .line 2
    .line 3
    const/16 v1, 0x8

    .line 4
    .line 5
    invoke-virtual {v0, v1}, Landroid/view/ViewGroup;->setVisibility(I)V

    .line 6
    .line 7
    .line 8
    iget-object v0, p0, Lrad;->t:Landroid/view/ViewGroup;

    .line 9
    .line 10
    const/4 v1, 0x0

    .line 11
    invoke-virtual {v0, v1}, Landroid/view/ViewGroup;->setVisibility(I)V

    .line 12
    .line 13
    .line 14
    iget-object v0, p0, Lrad;->w:Lcom/google/android/material/appbar/AppBarLayout;

    .line 15
    .line 16
    const v1, 0x7f0b00c6

    .line 17
    .line 18
    .line 19
    invoke-direct {p0, p1, v0, v1}, Lrad;->ad(Lac;Lcom/google/android/material/appbar/AppBarLayout;I)V

    .line 20
    .line 21
    .line 22
    return-void
.end method

.method private final ad(Lac;Lcom/google/android/material/appbar/AppBarLayout;I)V
    .locals 0

    .line 1
    invoke-virtual {p2, p3}, Lcom/google/android/material/appbar/AppBarLayout;->findViewById(I)Landroid/view/View;

    .line 2
    .line 3
    .line 4
    move-result-object p3

    .line 5
    check-cast p3, Landroid/support/v7/widget/Toolbar;

    .line 6
    .line 7
    invoke-virtual {p0, p3}, Lck;->j(Landroid/support/v7/widget/Toolbar;)V

    .line 8
    .line 9
    .line 10
    iget-boolean p3, p0, Lrad;->p:Z

    .line 11
    .line 12
    if-eqz p3, :cond_0

    .line 13
    .line 14
    instance-of p3, p1, Lcom/google/android/libraries/inputmethod/preferencewidgets/CommonPreferenceFragment;

    .line 15
    .line 16
    if-eqz p3, :cond_0

    .line 17
    .line 18
    check-cast p1, Lcom/google/android/libraries/inputmethod/preferencewidgets/CommonPreferenceFragment;

    .line 19
    .line 20
    iget-object p1, p1, Lcom/google/android/libraries/inputmethod/preferencewidgets/CommonPreferenceFragment;->az:Lrag;

    .line 21
    .line 22
    if-eqz p1, :cond_0

    .line 23
    .line 24
    const/4 p1, 0x0

    .line 25
    invoke-virtual {p2, p1}, Lcom/google/android/material/appbar/AppBarLayout;->k(Z)V

    .line 26
    .line 27
    .line 28
    iput-boolean p1, p0, Lrad;->p:Z

    .line 29
    .line 30
    :cond_0
    return-void
.end method

.method private final ae()V
    .locals 0

    .line 1
    invoke-direct {p0}, Lrad;->t()Lac;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    check-cast p0, Lcom/google/android/libraries/inputmethod/preferencewidgets/PreferenceHeaderFragment;

    .line 6
    .line 7
    if-eqz p0, :cond_0

    .line 8
    .line 9
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/preferencewidgets/PreferenceHeaderFragment;->aK()V

    .line 10
    .line 11
    .line 12
    :cond_0
    return-void
.end method

.method private final t()Lac;
    .locals 1

    .line 1
    invoke-virtual {p0}, Laf;->fw()Laz;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    const v0, 0x7f0b01e2

    .line 6
    .line 7
    .line 8
    invoke-virtual {p0, v0}, Laz;->d(I)Lac;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    return-object p0
.end method

.method private final y(Lac;)V
    .locals 2

    .line 1
    iget-object v0, p0, Lrad;->t:Landroid/view/ViewGroup;

    .line 2
    .line 3
    const/16 v1, 0x8

    .line 4
    .line 5
    invoke-virtual {v0, v1}, Landroid/view/ViewGroup;->setVisibility(I)V

    .line 6
    .line 7
    .line 8
    iget-object v0, p0, Lrad;->u:Landroid/view/ViewGroup;

    .line 9
    .line 10
    const/4 v1, 0x0

    .line 11
    invoke-virtual {v0, v1}, Landroid/view/ViewGroup;->setVisibility(I)V

    .line 12
    .line 13
    .line 14
    iget-object v0, p0, Lrad;->v:Lcom/google/android/material/appbar/AppBarLayout;

    .line 15
    .line 16
    const v1, 0x7f0b0229

    .line 17
    .line 18
    .line 19
    invoke-direct {p0, p1, v0, v1}, Lrad;->ad(Lac;Lcom/google/android/material/appbar/AppBarLayout;I)V

    .line 20
    .line 21
    .line 22
    return-void
.end method


# virtual methods
.method public final D()Ljava/lang/String;
    .locals 0

    .line 1
    iget-object p0, p0, Lrad;->o:Ljava/lang/String;

    .line 2
    .line 3
    return-object p0
.end method

.method public final T(Lac;ILandroid/content/Intent;)V
    .locals 0

    .line 1
    invoke-virtual {p0}, Lnex;->ft()V

    .line 2
    .line 3
    .line 4
    const/4 p0, 0x1

    .line 5
    invoke-virtual {p1, p0}, Lac;->B(Z)Lac;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    if-eqz p0, :cond_0

    .line 10
    .line 11
    invoke-virtual {p1}, Lac;->v()I

    .line 12
    .line 13
    .line 14
    move-result p1

    .line 15
    invoke-virtual {p0, p1, p2, p3}, Lac;->X(IILandroid/content/Intent;)V

    .line 16
    .line 17
    .line 18
    :cond_0
    return-void
.end method

.method public final aa(Z)V
    .locals 2

    .line 1
    iget-boolean v0, p0, Lnex;->A:Z

    .line 2
    .line 3
    if-nez v0, :cond_3

    .line 4
    .line 5
    iget-boolean v0, p0, Lrad;->s:Z

    .line 6
    .line 7
    if-eqz v0, :cond_3

    .line 8
    .line 9
    invoke-virtual {p0}, Laf;->fw()Laz;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    const v1, 0x7f0b022e

    .line 14
    .line 15
    .line 16
    invoke-virtual {v0, v1}, Laz;->d(I)Lac;

    .line 17
    .line 18
    .line 19
    move-result-object v0

    .line 20
    if-eqz v0, :cond_1

    .line 21
    .line 22
    if-eqz p1, :cond_0

    .line 23
    .line 24
    iget-boolean p1, p0, Lnex;->A:Z

    .line 25
    .line 26
    if-nez p1, :cond_0

    .line 27
    .line 28
    instance-of p1, v0, Lcom/google/android/libraries/inputmethod/preferencewidgets/PreferenceHeaderFragment;

    .line 29
    .line 30
    if-nez p1, :cond_0

    .line 31
    .line 32
    invoke-virtual {p0}, Laf;->fw()Laz;

    .line 33
    .line 34
    .line 35
    move-result-object p1

    .line 36
    invoke-virtual {p1}, Laz;->a()I

    .line 37
    .line 38
    .line 39
    move-result p1

    .line 40
    if-eqz p1, :cond_1

    .line 41
    .line 42
    :cond_0
    invoke-direct {p0, v0}, Lrad;->y(Lac;)V

    .line 43
    .line 44
    .line 45
    goto :goto_0

    .line 46
    :cond_1
    invoke-direct {p0}, Lrad;->t()Lac;

    .line 47
    .line 48
    .line 49
    move-result-object p1

    .line 50
    invoke-direct {p0, p1}, Lrad;->ac(Lac;)V

    .line 51
    .line 52
    .line 53
    if-eqz v0, :cond_2

    .line 54
    .line 55
    invoke-virtual {p0}, Laf;->fw()Laz;

    .line 56
    .line 57
    .line 58
    move-result-object p1

    .line 59
    new-instance v1, Lc;

    .line 60
    .line 61
    invoke-direct {v1, p1}, Lc;-><init>(Laz;)V

    .line 62
    .line 63
    .line 64
    invoke-virtual {v1, v0}, Lbj;->i(Lac;)V

    .line 65
    .line 66
    .line 67
    invoke-virtual {v1}, Lbj;->c()V

    .line 68
    .line 69
    .line 70
    :cond_2
    const-string p1, ""

    .line 71
    .line 72
    iput-object p1, p0, Lrad;->o:Ljava/lang/String;

    .line 73
    .line 74
    invoke-virtual {p0}, Lrad;->getIntent()Landroid/content/Intent;

    .line 75
    .line 76
    .line 77
    move-result-object p1

    .line 78
    const-string v0, "sub_page_as_root_fragment"

    .line 79
    .line 80
    invoke-virtual {p1, v0}, Landroid/content/Intent;->removeExtra(Ljava/lang/String;)V

    .line 81
    .line 82
    .line 83
    invoke-virtual {p0}, Lrad;->getIntent()Landroid/content/Intent;

    .line 84
    .line 85
    .line 86
    move-result-object p0

    .line 87
    const-string p1, "exit_activity_when_back"

    .line 88
    .line 89
    invoke-virtual {p0, p1}, Landroid/content/Intent;->removeExtra(Ljava/lang/String;)V

    .line 90
    .line 91
    .line 92
    :cond_3
    :goto_0
    return-void
.end method

.method public final ab(Lcgs;Landroidx/preference/Preference;)V
    .locals 6

    .line 1
    iget-boolean v0, p0, Lnex;->A:Z

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const/4 v2, 0x1

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-virtual {p2}, Landroidx/preference/Preference;->v()Ljava/lang/CharSequence;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    new-array v3, v2, [Ljava/lang/Object;

    .line 12
    .line 13
    aput-object v0, v3, v1

    .line 14
    .line 15
    const v0, 0x7f1406f5

    .line 16
    .line 17
    .line 18
    invoke-virtual {p0, v0, v3}, Lrad;->getString(I[Ljava/lang/Object;)Ljava/lang/String;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    goto :goto_0

    .line 23
    :cond_0
    invoke-virtual {p2}, Landroidx/preference/Preference;->v()Ljava/lang/CharSequence;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    new-array v3, v2, [Ljava/lang/Object;

    .line 28
    .line 29
    aput-object v0, v3, v1

    .line 30
    .line 31
    const v0, 0x7f1406f4

    .line 32
    .line 33
    .line 34
    invoke-virtual {p0, v0, v3}, Lrad;->getString(I[Ljava/lang/Object;)Ljava/lang/String;

    .line 35
    .line 36
    .line 37
    move-result-object v0

    .line 38
    :goto_0
    sget-boolean v3, Lmqs;->a:Z

    .line 39
    .line 40
    if-eqz v3, :cond_1

    .line 41
    .line 42
    invoke-virtual {p0, v0}, Lnex;->E(Ljava/lang/String;)V

    .line 43
    .line 44
    .line 45
    goto :goto_1

    .line 46
    :cond_1
    iget-object v3, p0, Lrad;->C:Lmrb;

    .line 47
    .line 48
    const/4 v4, 0x0

    .line 49
    const/4 v5, 0x2

    .line 50
    invoke-virtual {v3, v4, v0, v5, v1}, Lmrb;->t(Landroid/content/Context;Ljava/lang/CharSequence;II)Lycb;

    .line 51
    .line 52
    .line 53
    :goto_1
    instance-of p1, p1, Lcom/google/android/libraries/inputmethod/preferencewidgets/PreferenceHeaderFragment;

    .line 54
    .line 55
    if-eqz p1, :cond_3

    .line 56
    .line 57
    iget-object p1, p2, Landroidx/preference/Preference;->r:Ljava/lang/String;

    .line 58
    .line 59
    iput-object p1, p0, Lrad;->o:Ljava/lang/String;

    .line 60
    .line 61
    iget-boolean p1, p0, Lnex;->A:Z

    .line 62
    .line 63
    if-eqz p1, :cond_2

    .line 64
    .line 65
    invoke-virtual {p0}, Laf;->fw()Laz;

    .line 66
    .line 67
    .line 68
    move-result-object p1

    .line 69
    invoke-virtual {p1, v2}, Laz;->ak(I)Z

    .line 70
    .line 71
    .line 72
    invoke-direct {p0}, Lrad;->ae()V

    .line 73
    .line 74
    .line 75
    iget-object p1, p2, Landroidx/preference/Preference;->t:Ljava/lang/String;

    .line 76
    .line 77
    iget-object p2, p2, Landroidx/preference/Preference;->u:Landroid/os/Bundle;

    .line 78
    .line 79
    invoke-static {p0, p1, p2}, Lac;->C(Landroid/content/Context;Ljava/lang/String;Landroid/os/Bundle;)Lac;

    .line 80
    .line 81
    .line 82
    move-result-object p1

    .line 83
    invoke-virtual {p0, p1}, Lnex;->C(Lac;)Lbj;

    .line 84
    .line 85
    .line 86
    move-result-object p1

    .line 87
    invoke-virtual {p1}, Lbj;->c()V

    .line 88
    .line 89
    .line 90
    invoke-virtual {p0}, Lrad;->getIntent()Landroid/content/Intent;

    .line 91
    .line 92
    .line 93
    move-result-object p0

    .line 94
    const-string p1, "sub_page_as_root_fragment"

    .line 95
    .line 96
    invoke-virtual {p0, p1, v2}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Z)Landroid/content/Intent;

    .line 97
    .line 98
    .line 99
    goto :goto_2

    .line 100
    :cond_2
    invoke-virtual {p0}, Lrad;->getIntent()Landroid/content/Intent;

    .line 101
    .line 102
    .line 103
    move-result-object p1

    .line 104
    const-string v0, "exit_activity_when_back"

    .line 105
    .line 106
    invoke-virtual {p1, v0, v2}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Z)Landroid/content/Intent;

    .line 107
    .line 108
    .line 109
    :cond_3
    iget-object p1, p2, Landroidx/preference/Preference;->t:Ljava/lang/String;

    .line 110
    .line 111
    iget-object p2, p2, Landroidx/preference/Preference;->u:Landroid/os/Bundle;

    .line 112
    .line 113
    invoke-static {p0, p1, p2}, Lac;->C(Landroid/content/Context;Ljava/lang/String;Landroid/os/Bundle;)Lac;

    .line 114
    .line 115
    .line 116
    move-result-object p1

    .line 117
    invoke-virtual {p0, p1}, Lnex;->I(Lac;)V

    .line 118
    .line 119
    .line 120
    :goto_2
    return-void
.end method

.method public final synthetic c()V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic d()V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic e()V
    .locals 0

    .line 1
    return-void
.end method

.method public fs()V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    invoke-virtual {p0, v0}, Lrad;->aa(Z)V

    .line 3
    .line 4
    .line 5
    return-void
.end method

.method public final ft()V
    .locals 4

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
    move-result v0

    .line 9
    const/4 v1, 0x1

    .line 10
    if-ne v0, v1, :cond_1

    .line 11
    .line 12
    invoke-virtual {p0}, Lrad;->getIntent()Landroid/content/Intent;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    iget-boolean v1, p0, Lnex;->A:Z

    .line 17
    .line 18
    const-string v2, "exit_activity_when_back"

    .line 19
    .line 20
    const/4 v3, 0x0

    .line 21
    if-nez v1, :cond_0

    .line 22
    .line 23
    const-string v1, "sub_page_as_root_fragment"

    .line 24
    .line 25
    invoke-virtual {v0, v1, v3}, Landroid/content/Intent;->getBooleanExtra(Ljava/lang/String;Z)Z

    .line 26
    .line 27
    .line 28
    move-result v1

    .line 29
    if-nez v1, :cond_0

    .line 30
    .line 31
    const-string v1, ""

    .line 32
    .line 33
    iput-object v1, p0, Lrad;->o:Ljava/lang/String;

    .line 34
    .line 35
    invoke-virtual {v0, v2}, Landroid/content/Intent;->removeExtra(Ljava/lang/String;)V

    .line 36
    .line 37
    .line 38
    :cond_0
    iget-boolean v1, p0, Lnex;->A:Z

    .line 39
    .line 40
    if-eqz v1, :cond_1

    .line 41
    .line 42
    invoke-virtual {v0, v2, v3}, Landroid/content/Intent;->getBooleanExtra(Ljava/lang/String;Z)Z

    .line 43
    .line 44
    .line 45
    move-result v0

    .line 46
    if-eqz v0, :cond_1

    .line 47
    .line 48
    invoke-virtual {p0}, Lrad;->finishAfterTransition()V

    .line 49
    .line 50
    .line 51
    goto :goto_0

    .line 52
    :cond_1
    invoke-super {p0}, Lnex;->ft()V

    .line 53
    .line 54
    .line 55
    :goto_0
    return-void
.end method

.method public final synthetic fu()V
    .locals 0

    .line 1
    return-void
.end method

.method protected onCreate(Landroid/os/Bundle;)V
    .locals 8

    .line 1
    const-string v0, ""

    .line 2
    .line 3
    if-eqz p1, :cond_0

    .line 4
    .line 5
    const-string v1, "displayed_header_preference"

    .line 6
    .line 7
    invoke-virtual {p1, v1, v0}, Landroid/os/Bundle;->getString(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 8
    .line 9
    .line 10
    move-result-object v1

    .line 11
    iput-object v1, p0, Lrad;->o:Ljava/lang/String;

    .line 12
    .line 13
    :cond_0
    invoke-super {p0, p1}, Lnex;->onCreate(Landroid/os/Bundle;)V

    .line 14
    .line 15
    .line 16
    invoke-virtual {p0}, Laf;->fw()Laz;

    .line 17
    .line 18
    .line 19
    move-result-object v1

    .line 20
    invoke-virtual {v1, p0}, Laz;->m(Lav;)V

    .line 21
    .line 22
    .line 23
    sget v1, Lrgj;->a:I

    .line 24
    .line 25
    invoke-static {p0}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->getInstance(Landroid/content/Context;)Lcom/google/android/libraries/inputmethod/module/ModuleManager;

    .line 26
    .line 27
    .line 28
    move-result-object v1

    .line 29
    const-class v2, Lrgj;

    .line 30
    .line 31
    invoke-virtual {v1, v2}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->l(Ljava/lang/Class;)Z

    .line 32
    .line 33
    .line 34
    move-result v3

    .line 35
    const/4 v4, 0x0

    .line 36
    if-nez v3, :cond_2

    .line 37
    .line 38
    invoke-virtual {v1, v2}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->b(Ljava/lang/Class;)Lqkk;

    .line 39
    .line 40
    .line 41
    move-result-object v1

    .line 42
    check-cast v1, Lrgj;

    .line 43
    .line 44
    if-eqz v1, :cond_1

    .line 45
    .line 46
    invoke-virtual {v1, p0, v4}, Lrgj;->onActivityCreated(Landroid/app/Activity;Landroid/os/Bundle;)V

    .line 47
    .line 48
    .line 49
    goto :goto_0

    .line 50
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 51
    .line 52
    const-string p1, "PreferenceActivityLifecycleModule is not available."

    .line 53
    .line 54
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 55
    .line 56
    .line 57
    throw p0

    .line 58
    :cond_2
    :goto_0
    invoke-static {p0}, Lmrb;->b(Landroid/content/Context;)Lmrb;

    .line 59
    .line 60
    .line 61
    move-result-object v1

    .line 62
    iput-object v1, p0, Lrad;->C:Lmrb;

    .line 63
    .line 64
    invoke-virtual {p0}, Laf;->fw()Laz;

    .line 65
    .line 66
    .line 67
    move-result-object v1

    .line 68
    new-instance v2, Lrac;

    .line 69
    .line 70
    invoke-direct {v2, p0}, Lrac;-><init>(Lrad;)V

    .line 71
    .line 72
    .line 73
    const/4 v3, 0x1

    .line 74
    invoke-virtual {v1, v2, v3}, Laz;->al(La;Z)V

    .line 75
    .line 76
    .line 77
    invoke-virtual {p0}, Lrad;->getIntent()Landroid/content/Intent;

    .line 78
    .line 79
    .line 80
    move-result-object v1

    .line 81
    invoke-virtual {v1}, Landroid/content/Intent;->getAction()Ljava/lang/String;

    .line 82
    .line 83
    .line 84
    move-result-object v2

    .line 85
    const-string v5, "android.view.inputmethod.action.IME_LANGUAGE_SETTINGS"

    .line 86
    .line 87
    invoke-static {v2, v5}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 88
    .line 89
    .line 90
    move-result v2

    .line 91
    const v5, 0x7f140a6d

    .line 92
    .line 93
    .line 94
    const-string v6, "ENTER_PREF_HEADER"

    .line 95
    .line 96
    if-eqz v2, :cond_3

    .line 97
    .line 98
    invoke-virtual {v1, v6, v5}, Landroid/content/Intent;->putExtra(Ljava/lang/String;I)Landroid/content/Intent;

    .line 99
    .line 100
    .line 101
    :cond_3
    invoke-virtual {p0}, Lrad;->getIntent()Landroid/content/Intent;

    .line 102
    .line 103
    .line 104
    move-result-object v1

    .line 105
    const/4 v2, 0x0

    .line 106
    invoke-virtual {v1, v6, v2}, Landroid/content/Intent;->getIntExtra(Ljava/lang/String;I)I

    .line 107
    .line 108
    .line 109
    move-result v7

    .line 110
    invoke-virtual {v1, v6}, Landroid/content/Intent;->removeExtra(Ljava/lang/String;)V

    .line 111
    .line 112
    .line 113
    invoke-virtual {p0}, Lrad;->getIntent()Landroid/content/Intent;

    .line 114
    .line 115
    .line 116
    move-result-object v1

    .line 117
    const-string v6, ":settings:fragment_args_key"

    .line 118
    .line 119
    invoke-virtual {v1, v6}, Landroid/content/Intent;->getStringExtra(Ljava/lang/String;)Ljava/lang/String;

    .line 120
    .line 121
    .line 122
    move-result-object v1

    .line 123
    if-eqz v7, :cond_5

    .line 124
    .line 125
    invoke-virtual {p0, v7, v0}, Lrad;->w(ILjava/lang/String;)Lac;

    .line 126
    .line 127
    .line 128
    move-result-object v0

    .line 129
    if-eqz v0, :cond_9

    .line 130
    .line 131
    invoke-virtual {p0}, Lrad;->getIntent()Landroid/content/Intent;

    .line 132
    .line 133
    .line 134
    move-result-object v1

    .line 135
    const-string v6, "FRAGMENT_HEADER_PREFERENCE_KEY"

    .line 136
    .line 137
    invoke-virtual {v1, v6, v2}, Landroid/content/Intent;->getIntExtra(Ljava/lang/String;I)I

    .line 138
    .line 139
    .line 140
    move-result v1

    .line 141
    if-eqz v1, :cond_4

    .line 142
    .line 143
    invoke-virtual {p0, v1}, Lrad;->getString(I)Ljava/lang/String;

    .line 144
    .line 145
    .line 146
    move-result-object v1

    .line 147
    goto :goto_1

    .line 148
    :cond_4
    invoke-virtual {p0, v7}, Lrad;->getString(I)Ljava/lang/String;

    .line 149
    .line 150
    .line 151
    move-result-object v1

    .line 152
    :goto_1
    iput-object v1, p0, Lrad;->o:Ljava/lang/String;

    .line 153
    .line 154
    goto :goto_2

    .line 155
    :cond_5
    invoke-static {v1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 156
    .line 157
    .line 158
    move-result v0

    .line 159
    if-nez v0, :cond_8

    .line 160
    .line 161
    const-string v0, ">"

    .line 162
    .line 163
    invoke-virtual {v1, v0}, Ljava/lang/String;->split(Ljava/lang/String;)[Ljava/lang/String;

    .line 164
    .line 165
    .line 166
    move-result-object v0

    .line 167
    array-length v1, v0

    .line 168
    if-ne v1, v3, :cond_7

    .line 169
    .line 170
    iget-boolean v1, p0, Lnex;->A:Z

    .line 171
    .line 172
    if-eqz v1, :cond_6

    .line 173
    .line 174
    aget-object v0, v0, v2

    .line 175
    .line 176
    iput-object v0, p0, Lrad;->o:Ljava/lang/String;

    .line 177
    .line 178
    invoke-virtual {p0, v2, v0}, Lrad;->w(ILjava/lang/String;)Lac;

    .line 179
    .line 180
    .line 181
    move-result-object v0

    .line 182
    invoke-virtual {p0}, Lrad;->getIntent()Landroid/content/Intent;

    .line 183
    .line 184
    .line 185
    move-result-object v1

    .line 186
    invoke-virtual {v1, v6}, Landroid/content/Intent;->removeExtra(Ljava/lang/String;)V

    .line 187
    .line 188
    .line 189
    goto :goto_2

    .line 190
    :cond_6
    move v1, v3

    .line 191
    :cond_7
    if-le v1, v3, :cond_8

    .line 192
    .line 193
    aget-object v6, v0, v2

    .line 194
    .line 195
    iput-object v6, p0, Lrad;->o:Ljava/lang/String;

    .line 196
    .line 197
    add-int/lit8 v1, v1, -0x2

    .line 198
    .line 199
    aget-object v0, v0, v1

    .line 200
    .line 201
    invoke-virtual {p0, v2, v0}, Lrad;->w(ILjava/lang/String;)Lac;

    .line 202
    .line 203
    .line 204
    move-result-object v0

    .line 205
    goto :goto_2

    .line 206
    :cond_8
    move-object v0, v4

    .line 207
    :cond_9
    :goto_2
    iget-boolean v1, p0, Lrad;->s:Z

    .line 208
    .line 209
    if-eqz v1, :cond_11

    .line 210
    .line 211
    iget-boolean v1, p0, Lnex;->A:Z

    .line 212
    .line 213
    const-string v6, "load_header_when_unfold"

    .line 214
    .line 215
    if-nez p1, :cond_e

    .line 216
    .line 217
    if-nez v1, :cond_b

    .line 218
    .line 219
    if-nez v7, :cond_a

    .line 220
    .line 221
    if-nez v0, :cond_a

    .line 222
    .line 223
    invoke-virtual {p0}, Lrad;->x()Lac;

    .line 224
    .line 225
    .line 226
    move-result-object p1

    .line 227
    invoke-virtual {p0, p1}, Lnex;->B(Lac;)Lbj;

    .line 228
    .line 229
    .line 230
    move-result-object p1

    .line 231
    invoke-virtual {p1}, Lbj;->c()V

    .line 232
    .line 233
    .line 234
    invoke-direct {p0}, Lrad;->t()Lac;

    .line 235
    .line 236
    .line 237
    move-result-object p1

    .line 238
    invoke-direct {p0, p1}, Lrad;->ac(Lac;)V

    .line 239
    .line 240
    .line 241
    return-void

    .line 242
    :cond_a
    if-eqz v0, :cond_13

    .line 243
    .line 244
    invoke-virtual {p0}, Lrad;->getIntent()Landroid/content/Intent;

    .line 245
    .line 246
    .line 247
    move-result-object p1

    .line 248
    invoke-virtual {p1, v6, v3}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Z)Landroid/content/Intent;

    .line 249
    .line 250
    .line 251
    invoke-virtual {p0, v0}, Lnex;->A(Lac;)Lbj;

    .line 252
    .line 253
    .line 254
    move-result-object p1

    .line 255
    invoke-virtual {p1}, Lbj;->c()V

    .line 256
    .line 257
    .line 258
    invoke-direct {p0, v0}, Lrad;->y(Lac;)V

    .line 259
    .line 260
    .line 261
    return-void

    .line 262
    :cond_b
    if-nez v0, :cond_c

    .line 263
    .line 264
    invoke-virtual {p0}, Lrad;->v()Lac;

    .line 265
    .line 266
    .line 267
    move-result-object p1

    .line 268
    if-eqz p1, :cond_d

    .line 269
    .line 270
    invoke-virtual {p0, v5}, Lrad;->getString(I)Ljava/lang/String;

    .line 271
    .line 272
    .line 273
    move-result-object p1

    .line 274
    invoke-virtual {p0}, Lrad;->v()Lac;

    .line 275
    .line 276
    .line 277
    move-result-object v4

    .line 278
    iput-object p1, p0, Lrad;->o:Ljava/lang/String;

    .line 279
    .line 280
    goto :goto_3

    .line 281
    :cond_c
    move-object v4, v0

    .line 282
    :cond_d
    :goto_3
    invoke-virtual {p0}, Lrad;->x()Lac;

    .line 283
    .line 284
    .line 285
    move-result-object p1

    .line 286
    invoke-virtual {p0, p1}, Lnex;->B(Lac;)Lbj;

    .line 287
    .line 288
    .line 289
    move-result-object p1

    .line 290
    invoke-virtual {p1}, Lbj;->c()V

    .line 291
    .line 292
    .line 293
    invoke-direct {p0}, Lrad;->ae()V

    .line 294
    .line 295
    .line 296
    invoke-virtual {p0, v4}, Lnex;->C(Lac;)Lbj;

    .line 297
    .line 298
    .line 299
    move-result-object p0

    .line 300
    invoke-virtual {p0}, Lbj;->c()V

    .line 301
    .line 302
    .line 303
    goto :goto_4

    .line 304
    :cond_e
    if-eqz v1, :cond_10

    .line 305
    .line 306
    invoke-virtual {p0}, Lrad;->getIntent()Landroid/content/Intent;

    .line 307
    .line 308
    .line 309
    move-result-object p1

    .line 310
    invoke-virtual {p1, v6, v2}, Landroid/content/Intent;->getBooleanExtra(Ljava/lang/String;Z)Z

    .line 311
    .line 312
    .line 313
    move-result p1

    .line 314
    if-eqz p1, :cond_f

    .line 315
    .line 316
    invoke-virtual {p0}, Lrad;->x()Lac;

    .line 317
    .line 318
    .line 319
    move-result-object p1

    .line 320
    invoke-virtual {p0, p1}, Lnex;->B(Lac;)Lbj;

    .line 321
    .line 322
    .line 323
    move-result-object p1

    .line 324
    invoke-virtual {p1}, Lbj;->c()V

    .line 325
    .line 326
    .line 327
    invoke-direct {p0}, Lrad;->ae()V

    .line 328
    .line 329
    .line 330
    invoke-virtual {p0}, Lrad;->getIntent()Landroid/content/Intent;

    .line 331
    .line 332
    .line 333
    move-result-object p1

    .line 334
    invoke-virtual {p1, v6}, Landroid/content/Intent;->removeExtra(Ljava/lang/String;)V

    .line 335
    .line 336
    .line 337
    :cond_f
    iget-object p1, p0, Lrad;->o:Ljava/lang/String;

    .line 338
    .line 339
    invoke-virtual {p1}, Ljava/lang/String;->isEmpty()Z

    .line 340
    .line 341
    .line 342
    move-result p1

    .line 343
    if-eqz p1, :cond_10

    .line 344
    .line 345
    invoke-virtual {p0}, Lrad;->v()Lac;

    .line 346
    .line 347
    .line 348
    move-result-object p1

    .line 349
    if-eqz p1, :cond_10

    .line 350
    .line 351
    invoke-virtual {p0, v5}, Lrad;->getString(I)Ljava/lang/String;

    .line 352
    .line 353
    .line 354
    move-result-object p1

    .line 355
    iput-object p1, p0, Lrad;->o:Ljava/lang/String;

    .line 356
    .line 357
    invoke-virtual {p0}, Lrad;->v()Lac;

    .line 358
    .line 359
    .line 360
    move-result-object p1

    .line 361
    invoke-virtual {p0, p1}, Lnex;->C(Lac;)Lbj;

    .line 362
    .line 363
    .line 364
    move-result-object p1

    .line 365
    invoke-virtual {p1}, Lbj;->c()V

    .line 366
    .line 367
    .line 368
    :cond_10
    invoke-virtual {p0, v3}, Lrad;->aa(Z)V

    .line 369
    .line 370
    .line 371
    goto :goto_4

    .line 372
    :cond_11
    if-nez p1, :cond_13

    .line 373
    .line 374
    if-nez v7, :cond_12

    .line 375
    .line 376
    if-nez v0, :cond_12

    .line 377
    .line 378
    invoke-virtual {p0}, Lrad;->x()Lac;

    .line 379
    .line 380
    .line 381
    move-result-object p1

    .line 382
    invoke-virtual {p0, p1}, Lnex;->I(Lac;)V

    .line 383
    .line 384
    .line 385
    goto :goto_4

    .line 386
    :cond_12
    if-eqz v0, :cond_13

    .line 387
    .line 388
    invoke-virtual {p0, v0}, Lnex;->I(Lac;)V

    .line 389
    .line 390
    .line 391
    :cond_13
    :goto_4
    return-void
.end method

.method public final onSaveInstanceState(Landroid/os/Bundle;)V
    .locals 1

    .line 1
    invoke-super {p0, p1}, Lnex;->onSaveInstanceState(Landroid/os/Bundle;)V

    .line 2
    .line 3
    .line 4
    const-string v0, "displayed_header_preference"

    .line 5
    .line 6
    iget-object p0, p0, Lrad;->o:Ljava/lang/String;

    .line 7
    .line 8
    invoke-virtual {p1, v0, p0}, Landroid/os/Bundle;->putString(Ljava/lang/String;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method protected v()Lac;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return-object p0
.end method

.method protected w(ILjava/lang/String;)Lac;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return-object p0
.end method

.method protected x()Lac;
    .locals 0

    .line 1
    new-instance p0, Lcom/google/android/libraries/inputmethod/preferencewidgets/PreferenceHeaderFragment;

    .line 2
    .line 3
    invoke-direct {p0}, Lcom/google/android/libraries/inputmethod/preferencewidgets/PreferenceHeaderFragment;-><init>()V

    .line 4
    .line 5
    .line 6
    return-object p0
.end method
