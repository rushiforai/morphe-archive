.class public final Lvte;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static a:Lwze;


# instance fields
.field public b:Labfp;

.field public c:Labge;

.field public d:Lcom/google/android/libraries/surveys/internal/view/SurveyViewPager;

.field public e:Lvqt;

.field public f:Landroid/os/Bundle;

.field public g:Landroid/widget/ScrollView;

.field public h:Lcom/google/android/material/card/MaterialCardView;

.field public i:Landroid/widget/LinearLayout;

.field public j:Z

.field public k:Z

.field public l:I

.field public m:Z

.field public n:Z

.field public o:Z

.field public final p:Landroid/os/Handler;

.field public final q:Ljava/lang/Runnable;

.field public r:Ljava/lang/Integer;

.field public s:Z

.field public t:Lvqh;

.field public final u:Landroid/app/Activity;

.field public final v:Lvtf;

.field public final w:Laz;

.field public x:Limy;


# direct methods
.method public constructor <init>(Landroid/app/Activity;Laz;Lvtf;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Landroid/os/Bundle;

    .line 5
    .line 6
    invoke-direct {v0}, Landroid/os/Bundle;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lvte;->f:Landroid/os/Bundle;

    .line 10
    .line 11
    new-instance v0, Landroid/os/Handler;

    .line 12
    .line 13
    invoke-direct {v0}, Landroid/os/Handler;-><init>()V

    .line 14
    .line 15
    .line 16
    iput-object v0, p0, Lvte;->p:Landroid/os/Handler;

    .line 17
    .line 18
    new-instance v0, Lviy;

    .line 19
    .line 20
    const/16 v1, 0xd

    .line 21
    .line 22
    invoke-direct {v0, p0, v1}, Lviy;-><init>(Ljava/lang/Object;I)V

    .line 23
    .line 24
    .line 25
    iput-object v0, p0, Lvte;->q:Ljava/lang/Runnable;

    .line 26
    .line 27
    iput-object p1, p0, Lvte;->u:Landroid/app/Activity;

    .line 28
    .line 29
    iput-object p2, p0, Lvte;->w:Laz;

    .line 30
    .line 31
    iput-object p3, p0, Lvte;->v:Lvtf;

    .line 32
    .line 33
    return-void
.end method

.method private final q()V
    .locals 3

    .line 1
    iget-object v0, p0, Lvte;->d:Lcom/google/android/libraries/surveys/internal/view/SurveyViewPager;

    .line 2
    .line 3
    invoke-virtual {v0}, Lcom/google/android/libraries/surveys/internal/view/SurveyViewPager;->A()Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-nez v0, :cond_0

    .line 8
    .line 9
    invoke-virtual {p0}, Lvte;->a()I

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    iget-object v1, p0, Lvte;->b:Labfp;

    .line 14
    .line 15
    iget-object v2, p0, Lvte;->e:Lvqt;

    .line 16
    .line 17
    invoke-static {v0, v1, v2}, Lvxv;->n(ILabfp;Lvqt;)Z

    .line 18
    .line 19
    .line 20
    move-result v0

    .line 21
    if-eqz v0, :cond_0

    .line 22
    .line 23
    iget-object v0, p0, Lvte;->d:Lcom/google/android/libraries/surveys/internal/view/SurveyViewPager;

    .line 24
    .line 25
    invoke-virtual {v0}, Lcql;->a()I

    .line 26
    .line 27
    .line 28
    move-result v0

    .line 29
    add-int/lit8 v0, v0, 0x1

    .line 30
    .line 31
    invoke-direct {p0, v0}, Lvte;->s(I)V

    .line 32
    .line 33
    .line 34
    goto :goto_0

    .line 35
    :cond_0
    invoke-direct {p0}, Lvte;->t()V

    .line 36
    .line 37
    .line 38
    :goto_0
    return-void
.end method

.method private final r(Landroid/view/ViewGroup;Z)V
    .locals 4

    .line 1
    invoke-virtual {p1, p2}, Landroid/view/ViewGroup;->setEnabled(Z)V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    :goto_0
    invoke-virtual {p1}, Landroid/view/ViewGroup;->getChildCount()I

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    if-ge v0, v1, :cond_2

    .line 10
    .line 11
    invoke-virtual {p1, v0}, Landroid/view/ViewGroup;->getChildAt(I)Landroid/view/View;

    .line 12
    .line 13
    .line 14
    move-result-object v1

    .line 15
    instance-of v2, v1, Landroid/view/ViewGroup;

    .line 16
    .line 17
    if-eqz v2, :cond_0

    .line 18
    .line 19
    check-cast v1, Landroid/view/ViewGroup;

    .line 20
    .line 21
    invoke-direct {p0, v1, p2}, Lvte;->r(Landroid/view/ViewGroup;Z)V

    .line 22
    .line 23
    .line 24
    goto :goto_1

    .line 25
    :cond_0
    invoke-virtual {v1}, Landroid/view/View;->getId()I

    .line 26
    .line 27
    .line 28
    move-result v2

    .line 29
    const v3, 0x7f0b293b

    .line 30
    .line 31
    .line 32
    if-ne v2, v3, :cond_1

    .line 33
    .line 34
    if-eqz p2, :cond_1

    .line 35
    .line 36
    invoke-virtual {p0, v3}, Lvte;->b(I)Landroid/view/View;

    .line 37
    .line 38
    .line 39
    move-result-object v1

    .line 40
    iget-boolean v2, p0, Lvte;->k:Z

    .line 41
    .line 42
    invoke-virtual {v1, v2}, Landroid/view/View;->setEnabled(Z)V

    .line 43
    .line 44
    .line 45
    goto :goto_1

    .line 46
    :cond_1
    invoke-virtual {v1, p2}, Landroid/view/View;->setEnabled(Z)V

    .line 47
    .line 48
    .line 49
    :goto_1
    add-int/lit8 v0, v0, 0x1

    .line 50
    .line 51
    goto :goto_0

    .line 52
    :cond_2
    return-void
.end method

.method private final s(I)V
    .locals 1

    .line 1
    sget-object v0, Lvri;->c:Lswj;

    .line 2
    .line 3
    sget-object v0, Lvri;->b:Landroid/content/Context;

    .line 4
    .line 5
    invoke-static {v0}, Labyd;->b(Landroid/content/Context;)Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    invoke-static {v0}, Lvri;->b(Z)Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    if-eqz v0, :cond_0

    .line 14
    .line 15
    invoke-virtual {p0}, Lvte;->m()Z

    .line 16
    .line 17
    .line 18
    move-result v0

    .line 19
    invoke-virtual {p0, v0}, Lvte;->j(Z)V

    .line 20
    .line 21
    .line 22
    :cond_0
    invoke-virtual {p0}, Lvte;->h()V

    .line 23
    .line 24
    .line 25
    const/4 v0, 0x5

    .line 26
    invoke-virtual {p0, v0}, Lvte;->o(I)V

    .line 27
    .line 28
    .line 29
    iget-object v0, p0, Lvte;->d:Lcom/google/android/libraries/surveys/internal/view/SurveyViewPager;

    .line 30
    .line 31
    invoke-virtual {v0, p1}, Lcom/google/android/libraries/surveys/internal/view/SurveyViewPager;->x(I)V

    .line 32
    .line 33
    .line 34
    invoke-virtual {p0}, Lvte;->l()V

    .line 35
    .line 36
    .line 37
    invoke-virtual {p0}, Lvte;->k()V

    .line 38
    .line 39
    .line 40
    iget-object p0, p0, Lvte;->d:Lcom/google/android/libraries/surveys/internal/view/SurveyViewPager;

    .line 41
    .line 42
    invoke-virtual {p0}, Lcom/google/android/libraries/surveys/internal/view/SurveyViewPager;->u()Lvrp;

    .line 43
    .line 44
    .line 45
    move-result-object p0

    .line 46
    iget-object p0, p0, Lac;->R:Landroid/view/View;

    .line 47
    .line 48
    const/16 p1, 0x20

    .line 49
    .line 50
    invoke-virtual {p0, p1}, Landroid/view/View;->sendAccessibilityEvent(I)V

    .line 51
    .line 52
    .line 53
    sget-wide p0, Lvrk;->a:J

    .line 54
    .line 55
    return-void
.end method

.method private final t()V
    .locals 4

    .line 1
    sget-wide v0, Lvrk;->a:J

    .line 2
    .line 3
    const/4 v0, 0x5

    .line 4
    invoke-virtual {p0, v0}, Lvte;->o(I)V

    .line 5
    .line 6
    .line 7
    const/4 v0, 0x1

    .line 8
    iput-boolean v0, p0, Lvte;->j:Z

    .line 9
    .line 10
    const/4 v0, 0x0

    .line 11
    invoke-virtual {p0, v0}, Lvte;->i(Z)V

    .line 12
    .line 13
    .line 14
    new-instance v0, Landroid/content/Intent;

    .line 15
    .line 16
    invoke-direct {v0}, Landroid/content/Intent;-><init>()V

    .line 17
    .line 18
    .line 19
    iget-object v1, p0, Lvte;->u:Landroid/app/Activity;

    .line 20
    .line 21
    const/4 v2, -0x1

    .line 22
    invoke-virtual {v1, v2, v0}, Landroid/app/Activity;->setResult(ILandroid/content/Intent;)V

    .line 23
    .line 24
    .line 25
    sget-object v0, Lvri;->c:Lswj;

    .line 26
    .line 27
    sget-object v0, Lvri;->b:Landroid/content/Context;

    .line 28
    .line 29
    invoke-static {v0}, Labyf;->a(Landroid/content/Context;)Z

    .line 30
    .line 31
    .line 32
    move-result v0

    .line 33
    invoke-static {v0}, Lvri;->c(Z)Z

    .line 34
    .line 35
    .line 36
    move-result v0

    .line 37
    if-eqz v0, :cond_3

    .line 38
    .line 39
    iget-object v0, p0, Lvte;->t:Lvqh;

    .line 40
    .line 41
    sget-object v3, Lvqh;->a:Lvqh;

    .line 42
    .line 43
    if-ne v0, v3, :cond_0

    .line 44
    .line 45
    iget-object p0, p0, Lvte;->d:Lcom/google/android/libraries/surveys/internal/view/SurveyViewPager;

    .line 46
    .line 47
    invoke-virtual {p0}, Lcom/google/android/libraries/surveys/internal/view/SurveyViewPager;->w()V

    .line 48
    .line 49
    .line 50
    goto :goto_0

    .line 51
    :cond_0
    iget-object v0, p0, Lvte;->h:Lcom/google/android/material/card/MaterialCardView;

    .line 52
    .line 53
    const/16 v3, 0x8

    .line 54
    .line 55
    invoke-virtual {v0, v3}, Lcom/google/android/material/card/MaterialCardView;->setVisibility(I)V

    .line 56
    .line 57
    .line 58
    iget-object v0, p0, Lvte;->t:Lvqh;

    .line 59
    .line 60
    sget-object v3, Lvqh;->b:Lvqh;

    .line 61
    .line 62
    if-ne v0, v3, :cond_2

    .line 63
    .line 64
    invoke-virtual {v1}, Landroid/app/Activity;->getWindow()Landroid/view/Window;

    .line 65
    .line 66
    .line 67
    move-result-object v0

    .line 68
    const v1, 0x1020002

    .line 69
    .line 70
    .line 71
    invoke-virtual {v0, v1}, Landroid/view/Window;->findViewById(I)Landroid/view/View;

    .line 72
    .line 73
    .line 74
    move-result-object v0

    .line 75
    iget-object v1, p0, Lvte;->b:Labfp;

    .line 76
    .line 77
    iget-object v1, v1, Labfp;->d:Labew;

    .line 78
    .line 79
    if-nez v1, :cond_1

    .line 80
    .line 81
    sget-object v1, Labew;->b:Labew;

    .line 82
    .line 83
    :cond_1
    const/4 v3, 0x0

    .line 84
    iget-object v1, v1, Labew;->c:Ljava/lang/String;

    .line 85
    .line 86
    invoke-static {v3, v0, v1, v2}, Lweu;->k(Landroid/content/Context;Landroid/view/View;Ljava/lang/CharSequence;I)Lweu;

    .line 87
    .line 88
    .line 89
    move-result-object v0

    .line 90
    invoke-virtual {v0}, Lwes;->f()V

    .line 91
    .line 92
    .line 93
    invoke-virtual {p0}, Lvte;->e()V

    .line 94
    .line 95
    .line 96
    goto :goto_0

    .line 97
    :cond_2
    sget-object p0, Lvqh;->c:Lvqh;

    .line 98
    .line 99
    if-ne v0, p0, :cond_4

    .line 100
    .line 101
    invoke-virtual {v1}, Landroid/app/Activity;->finish()V

    .line 102
    .line 103
    .line 104
    goto :goto_0

    .line 105
    :cond_3
    iget-object p0, p0, Lvte;->d:Lcom/google/android/libraries/surveys/internal/view/SurveyViewPager;

    .line 106
    .line 107
    invoke-virtual {p0}, Lcom/google/android/libraries/surveys/internal/view/SurveyViewPager;->w()V

    .line 108
    .line 109
    .line 110
    :cond_4
    :goto_0
    return-void
.end method


# virtual methods
.method public final a()I
    .locals 2

    .line 1
    iget-object v0, p0, Lvte;->d:Lcom/google/android/libraries/surveys/internal/view/SurveyViewPager;

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    invoke-virtual {v0}, Lcql;->a()I

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    invoke-static {}, Lvri;->a()Z

    .line 10
    .line 11
    .line 12
    move-result v1

    .line 13
    if-eqz v1, :cond_0

    .line 14
    .line 15
    iget p0, p0, Lvte;->l:I

    .line 16
    .line 17
    add-int/2addr v0, p0

    .line 18
    goto :goto_0

    .line 19
    :cond_0
    iget-boolean p0, p0, Lvte;->s:Z

    .line 20
    .line 21
    if-eqz p0, :cond_2

    .line 22
    .line 23
    add-int/lit8 v0, v0, 0x1

    .line 24
    .line 25
    goto :goto_0

    .line 26
    :cond_1
    const/4 v0, 0x0

    .line 27
    :cond_2
    :goto_0
    return v0
.end method

.method public final b(I)Landroid/view/View;
    .locals 0

    .line 1
    iget-object p0, p0, Lvte;->u:Landroid/app/Activity;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Landroid/app/Activity;->findViewById(I)Landroid/view/View;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final c()Lvqs;
    .locals 4

    .line 1
    iget-object v0, p0, Lvte;->u:Landroid/app/Activity;

    .line 2
    .line 3
    invoke-virtual {v0}, Landroid/app/Activity;->getIntent()Landroid/content/Intent;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    const-string v1, "TriggerId"

    .line 8
    .line 9
    invoke-virtual {v0, v1}, Landroid/content/Intent;->getStringExtra(Ljava/lang/String;)Ljava/lang/String;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    iget-object p0, p0, Lvte;->c:Labge;

    .line 14
    .line 15
    const/4 v1, 0x0

    .line 16
    if-eqz p0, :cond_0

    .line 17
    .line 18
    if-eqz v0, :cond_0

    .line 19
    .line 20
    new-instance v2, Laavh;

    .line 21
    .line 22
    invoke-direct {v2, v1}, Laavh;-><init>([B)V

    .line 23
    .line 24
    .line 25
    iget-object p0, p0, Labge;->b:Ljava/lang/String;

    .line 26
    .line 27
    invoke-virtual {v2, p0}, Laavh;->g(Ljava/lang/String;)V

    .line 28
    .line 29
    .line 30
    invoke-virtual {v2, v0}, Laavh;->i(Ljava/lang/String;)V

    .line 31
    .line 32
    .line 33
    sget-object p0, Lvqw;->b:Lvqw;

    .line 34
    .line 35
    invoke-virtual {v2, p0}, Laavh;->h(Lvqw;)V

    .line 36
    .line 37
    .line 38
    invoke-virtual {v2}, Laavh;->f()Lvqs;

    .line 39
    .line 40
    .line 41
    move-result-object v1

    .line 42
    goto :goto_0

    .line 43
    :cond_0
    sget-wide v2, Lvrk;->a:J

    .line 44
    .line 45
    :goto_0
    return-object v1
.end method

.method public final d()Labfg;
    .locals 0

    .line 1
    iget-object p0, p0, Lvte;->e:Lvqt;

    .line 2
    .line 3
    iget-object p0, p0, Lvqt;->a:Labfg;

    .line 4
    .line 5
    return-object p0
.end method

.method public final e()V
    .locals 3

    .line 1
    new-instance v0, Landroid/content/Intent;

    .line 2
    .line 3
    invoke-direct {v0}, Landroid/content/Intent;-><init>()V

    .line 4
    .line 5
    .line 6
    iget-object v1, p0, Lvte;->u:Landroid/app/Activity;

    .line 7
    .line 8
    const/4 v2, -0x1

    .line 9
    invoke-virtual {v1, v2, v0}, Landroid/app/Activity;->setResult(ILandroid/content/Intent;)V

    .line 10
    .line 11
    .line 12
    iget-object v0, p0, Lvte;->p:Landroid/os/Handler;

    .line 13
    .line 14
    iget-object p0, p0, Lvte;->q:Ljava/lang/Runnable;

    .line 15
    .line 16
    const-wide/16 v1, 0x960

    .line 17
    .line 18
    invoke-virtual {v0, p0, v1, v2}, Landroid/os/Handler;->postDelayed(Ljava/lang/Runnable;J)Z

    .line 19
    .line 20
    .line 21
    return-void
.end method

.method public final f()V
    .locals 12

    .line 1
    iget-object v0, p0, Lvte;->d:Lcom/google/android/libraries/surveys/internal/view/SurveyViewPager;

    .line 2
    .line 3
    const/4 v1, 0x3

    .line 4
    if-eqz v0, :cond_1

    .line 5
    .line 6
    invoke-virtual {v0}, Lcom/google/android/libraries/surveys/internal/view/SurveyViewPager;->z()Z

    .line 7
    .line 8
    .line 9
    move-result v0

    .line 10
    if-eqz v0, :cond_1

    .line 11
    .line 12
    iget-object v0, p0, Lvte;->b:Labfp;

    .line 13
    .line 14
    iget-object v0, v0, Labfp;->c:Labfl;

    .line 15
    .line 16
    if-nez v0, :cond_0

    .line 17
    .line 18
    sget-object v0, Labfl;->a:Labfl;

    .line 19
    .line 20
    :cond_0
    iget-boolean v0, v0, Labfl;->b:Z

    .line 21
    .line 22
    if-nez v0, :cond_1

    .line 23
    .line 24
    invoke-virtual {p0, v1}, Lvte;->o(I)V

    .line 25
    .line 26
    .line 27
    :cond_1
    iget-object v0, p0, Lvte;->i:Landroid/widget/LinearLayout;

    .line 28
    .line 29
    invoke-static {v0}, Lvrk;->h(Landroid/view/View;)V

    .line 30
    .line 31
    .line 32
    invoke-virtual {p0}, Lvte;->p()V

    .line 33
    .line 34
    .line 35
    invoke-virtual {p0}, Lvte;->c()Lvqs;

    .line 36
    .line 37
    .line 38
    move-result-object v0

    .line 39
    const/4 v2, -0x1

    .line 40
    const/4 v3, 0x2

    .line 41
    const/4 v4, 0x4

    .line 42
    const/4 v5, 0x1

    .line 43
    if-eqz v0, :cond_c

    .line 44
    .line 45
    iget-object v6, p0, Lvte;->b:Labfp;

    .line 46
    .line 47
    invoke-virtual {p0}, Lvte;->a()I

    .line 48
    .line 49
    .line 50
    move-result v7

    .line 51
    iget-object v6, v6, Labfp;->g:Laaxu;

    .line 52
    .line 53
    invoke-interface {v6, v7}, Laaxu;->get(I)Ljava/lang/Object;

    .line 54
    .line 55
    .line 56
    move-result-object v6

    .line 57
    check-cast v6, Labfv;

    .line 58
    .line 59
    iget v6, v6, Labfv;->i:I

    .line 60
    .line 61
    invoke-static {v6}, La;->aD(I)I

    .line 62
    .line 63
    .line 64
    move-result v6

    .line 65
    if-nez v6, :cond_2

    .line 66
    .line 67
    move v6, v5

    .line 68
    :cond_2
    add-int/lit8 v6, v6, -0x2

    .line 69
    .line 70
    if-eq v6, v5, :cond_9

    .line 71
    .line 72
    if-eq v6, v3, :cond_6

    .line 73
    .line 74
    if-eq v6, v1, :cond_3

    .line 75
    .line 76
    if-ne v6, v4, :cond_c

    .line 77
    .line 78
    sget-object v6, Lswj;->a:Lacjv;

    .line 79
    .line 80
    invoke-static {v6, v0}, Lacjv;->m(Lacjv;Lvqs;)V

    .line 81
    .line 82
    .line 83
    goto/16 :goto_4

    .line 84
    .line 85
    :cond_3
    iget-object v6, p0, Lvte;->d:Lcom/google/android/libraries/surveys/internal/view/SurveyViewPager;

    .line 86
    .line 87
    invoke-virtual {v6}, Lcom/google/android/libraries/surveys/internal/view/SurveyViewPager;->v()Labfg;

    .line 88
    .line 89
    .line 90
    move-result-object v6

    .line 91
    iget v7, v6, Labfg;->b:I

    .line 92
    .line 93
    if-ne v7, v4, :cond_4

    .line 94
    .line 95
    iget-object v6, v6, Labfg;->c:Ljava/lang/Object;

    .line 96
    .line 97
    check-cast v6, Labfd;

    .line 98
    .line 99
    goto :goto_0

    .line 100
    :cond_4
    sget-object v6, Labfd;->a:Labfd;

    .line 101
    .line 102
    :goto_0
    iget-object v6, v6, Labfd;->c:Labfe;

    .line 103
    .line 104
    if-nez v6, :cond_5

    .line 105
    .line 106
    sget-object v6, Labfe;->a:Labfe;

    .line 107
    .line 108
    :cond_5
    iget v6, v6, Labfe;->c:I

    .line 109
    .line 110
    sget-object v6, Lswj;->a:Lacjv;

    .line 111
    .line 112
    invoke-static {v6, v0}, Lacjv;->m(Lacjv;Lvqs;)V

    .line 113
    .line 114
    .line 115
    goto :goto_4

    .line 116
    :cond_6
    new-instance v6, Ljava/util/ArrayList;

    .line 117
    .line 118
    invoke-direct {v6}, Ljava/util/ArrayList;-><init>()V

    .line 119
    .line 120
    .line 121
    iget-object v7, p0, Lvte;->d:Lcom/google/android/libraries/surveys/internal/view/SurveyViewPager;

    .line 122
    .line 123
    invoke-virtual {v7}, Lcom/google/android/libraries/surveys/internal/view/SurveyViewPager;->v()Labfg;

    .line 124
    .line 125
    .line 126
    move-result-object v7

    .line 127
    iget v8, v7, Labfg;->b:I

    .line 128
    .line 129
    if-ne v8, v1, :cond_7

    .line 130
    .line 131
    iget-object v7, v7, Labfg;->c:Ljava/lang/Object;

    .line 132
    .line 133
    check-cast v7, Labfb;

    .line 134
    .line 135
    goto :goto_1

    .line 136
    :cond_7
    sget-object v7, Labfb;->a:Labfb;

    .line 137
    .line 138
    :goto_1
    iget-object v7, v7, Labfb;->b:Laaxu;

    .line 139
    .line 140
    invoke-interface {v7}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 141
    .line 142
    .line 143
    move-result-object v7

    .line 144
    :goto_2
    invoke-interface {v7}, Ljava/util/Iterator;->hasNext()Z

    .line 145
    .line 146
    .line 147
    move-result v8

    .line 148
    if-eqz v8, :cond_8

    .line 149
    .line 150
    invoke-interface {v7}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 151
    .line 152
    .line 153
    move-result-object v8

    .line 154
    check-cast v8, Labfe;

    .line 155
    .line 156
    iget v8, v8, Labfe;->c:I

    .line 157
    .line 158
    add-int/2addr v8, v2

    .line 159
    invoke-static {v8}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 160
    .line 161
    .line 162
    move-result-object v8

    .line 163
    invoke-interface {v6, v8}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 164
    .line 165
    .line 166
    goto :goto_2

    .line 167
    :cond_8
    sget-object v7, Lswj;->a:Lacjv;

    .line 168
    .line 169
    invoke-static {v6}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 170
    .line 171
    .line 172
    invoke-static {v7, v0}, Lacjv;->m(Lacjv;Lvqs;)V

    .line 173
    .line 174
    .line 175
    goto :goto_4

    .line 176
    :cond_9
    iget-object v6, p0, Lvte;->d:Lcom/google/android/libraries/surveys/internal/view/SurveyViewPager;

    .line 177
    .line 178
    invoke-virtual {v6}, Lcom/google/android/libraries/surveys/internal/view/SurveyViewPager;->v()Labfg;

    .line 179
    .line 180
    .line 181
    move-result-object v6

    .line 182
    iget v7, v6, Labfg;->b:I

    .line 183
    .line 184
    if-ne v7, v3, :cond_a

    .line 185
    .line 186
    iget-object v6, v6, Labfg;->c:Ljava/lang/Object;

    .line 187
    .line 188
    check-cast v6, Labff;

    .line 189
    .line 190
    goto :goto_3

    .line 191
    :cond_a
    sget-object v6, Labff;->a:Labff;

    .line 192
    .line 193
    :goto_3
    iget-object v6, v6, Labff;->c:Labfe;

    .line 194
    .line 195
    if-nez v6, :cond_b

    .line 196
    .line 197
    sget-object v6, Labfe;->a:Labfe;

    .line 198
    .line 199
    :cond_b
    iget v6, v6, Labfe;->c:I

    .line 200
    .line 201
    sget-object v6, Lswj;->a:Lacjv;

    .line 202
    .line 203
    invoke-static {v6, v0}, Lacjv;->m(Lacjv;Lvqs;)V

    .line 204
    .line 205
    .line 206
    :cond_c
    :goto_4
    sget-object v0, Lvri;->c:Lswj;

    .line 207
    .line 208
    sget-object v0, Lvri;->b:Landroid/content/Context;

    .line 209
    .line 210
    invoke-static {v0}, Labyd;->b(Landroid/content/Context;)Z

    .line 211
    .line 212
    .line 213
    move-result v0

    .line 214
    invoke-static {v0}, Lvri;->b(Z)Z

    .line 215
    .line 216
    .line 217
    move-result v0

    .line 218
    const/4 v6, 0x5

    .line 219
    if-nez v0, :cond_d

    .line 220
    .line 221
    iget-object v0, p0, Lvte;->b:Labfp;

    .line 222
    .line 223
    invoke-virtual {p0}, Lvte;->a()I

    .line 224
    .line 225
    .line 226
    move-result v7

    .line 227
    iget-object v0, v0, Labfp;->g:Laaxu;

    .line 228
    .line 229
    invoke-interface {v0, v7}, Laaxu;->get(I)Ljava/lang/Object;

    .line 230
    .line 231
    .line 232
    move-result-object v0

    .line 233
    check-cast v0, Labfv;

    .line 234
    .line 235
    invoke-virtual {p0}, Lvte;->m()Z

    .line 236
    .line 237
    .line 238
    move-result v7

    .line 239
    if-eqz v7, :cond_d

    .line 240
    .line 241
    iget v0, v0, Labfv;->i:I

    .line 242
    .line 243
    invoke-static {v0}, La;->aD(I)I

    .line 244
    .line 245
    .line 246
    move-result v0

    .line 247
    if-eqz v0, :cond_d

    .line 248
    .line 249
    if-ne v0, v6, :cond_d

    .line 250
    .line 251
    invoke-virtual {p0, v5}, Lvte;->j(Z)V

    .line 252
    .line 253
    .line 254
    :cond_d
    iget-object v0, p0, Lvte;->d:Lcom/google/android/libraries/surveys/internal/view/SurveyViewPager;

    .line 255
    .line 256
    invoke-virtual {v0}, Lcom/google/android/libraries/surveys/internal/view/SurveyViewPager;->v()Labfg;

    .line 257
    .line 258
    .line 259
    move-result-object v0

    .line 260
    if-eqz v0, :cond_e

    .line 261
    .line 262
    iget-object v7, p0, Lvte;->e:Lvqt;

    .line 263
    .line 264
    iput-object v0, v7, Lvqt;->a:Labfg;

    .line 265
    .line 266
    :cond_e
    invoke-static {}, Lvri;->a()Z

    .line 267
    .line 268
    .line 269
    move-result v0

    .line 270
    if-eqz v0, :cond_29

    .line 271
    .line 272
    iget-object v0, p0, Lvte;->d:Lcom/google/android/libraries/surveys/internal/view/SurveyViewPager;

    .line 273
    .line 274
    if-nez v0, :cond_f

    .line 275
    .line 276
    invoke-direct {p0}, Lvte;->q()V

    .line 277
    .line 278
    .line 279
    return-void

    .line 280
    :cond_f
    invoke-virtual {v0}, Lcom/google/android/libraries/surveys/internal/view/SurveyViewPager;->u()Lvrp;

    .line 281
    .line 282
    .line 283
    move-result-object v0

    .line 284
    iget-object v0, v0, Lvrp;->a:Labfv;

    .line 285
    .line 286
    iget-object v7, v0, Labfv;->k:Labfu;

    .line 287
    .line 288
    if-nez v7, :cond_10

    .line 289
    .line 290
    sget-object v7, Labfu;->a:Labfu;

    .line 291
    .line 292
    :cond_10
    iget v7, v7, Labfu;->b:I

    .line 293
    .line 294
    and-int/2addr v7, v5

    .line 295
    if-eqz v7, :cond_13

    .line 296
    .line 297
    iget-object v7, v0, Labfv;->k:Labfu;

    .line 298
    .line 299
    if-nez v7, :cond_11

    .line 300
    .line 301
    sget-object v7, Labfu;->a:Labfu;

    .line 302
    .line 303
    :cond_11
    iget-object v7, v7, Labfu;->d:Labeo;

    .line 304
    .line 305
    if-nez v7, :cond_12

    .line 306
    .line 307
    sget-object v7, Labeo;->a:Labeo;

    .line 308
    .line 309
    :cond_12
    iget v7, v7, Labeo;->b:I

    .line 310
    .line 311
    invoke-static {v7}, La;->aw(I)I

    .line 312
    .line 313
    .line 314
    move-result v7

    .line 315
    if-eqz v7, :cond_13

    .line 316
    .line 317
    if-ne v7, v6, :cond_13

    .line 318
    .line 319
    invoke-direct {p0}, Lvte;->t()V

    .line 320
    .line 321
    .line 322
    return-void

    .line 323
    :cond_13
    sget-object v7, Lvri;->c:Lswj;

    .line 324
    .line 325
    sget-object v7, Lvri;->b:Landroid/content/Context;

    .line 326
    .line 327
    invoke-static {v7}, Labxn;->b(Landroid/content/Context;)Z

    .line 328
    .line 329
    .line 330
    move-result v7

    .line 331
    invoke-static {v7}, Lvri;->c(Z)Z

    .line 332
    .line 333
    .line 334
    move-result v7

    .line 335
    const/4 v8, 0x0

    .line 336
    if-eqz v7, :cond_19

    .line 337
    .line 338
    iget v7, v0, Labfv;->i:I

    .line 339
    .line 340
    invoke-static {v7}, La;->aD(I)I

    .line 341
    .line 342
    .line 343
    move-result v7

    .line 344
    if-eqz v7, :cond_19

    .line 345
    .line 346
    if-ne v7, v6, :cond_19

    .line 347
    .line 348
    iget-object v1, p0, Lvte;->d:Lcom/google/android/libraries/surveys/internal/view/SurveyViewPager;

    .line 349
    .line 350
    invoke-virtual {v1}, Lcom/google/android/libraries/surveys/internal/view/SurveyViewPager;->v()Labfg;

    .line 351
    .line 352
    .line 353
    move-result-object v1

    .line 354
    iget v3, v1, Labfg;->b:I

    .line 355
    .line 356
    if-ne v3, v4, :cond_14

    .line 357
    .line 358
    iget-object v1, v1, Labfg;->c:Ljava/lang/Object;

    .line 359
    .line 360
    check-cast v1, Labfd;

    .line 361
    .line 362
    goto :goto_5

    .line 363
    :cond_14
    sget-object v1, Labfd;->a:Labfd;

    .line 364
    .line 365
    :goto_5
    iget-object v1, v1, Labfd;->c:Labfe;

    .line 366
    .line 367
    if-nez v1, :cond_15

    .line 368
    .line 369
    sget-object v1, Labfe;->a:Labfe;

    .line 370
    .line 371
    :cond_15
    iget v1, v1, Labfe;->c:I

    .line 372
    .line 373
    new-instance v3, Laeku;

    .line 374
    .line 375
    const/4 v4, 0x0

    .line 376
    invoke-direct {v3, v4, v4}, Laeku;-><init>([B[B)V

    .line 377
    .line 378
    .line 379
    sget-object v4, Lvte;->a:Lwze;

    .line 380
    .line 381
    iget-object v5, p0, Lvte;->b:Labfp;

    .line 382
    .line 383
    iget-object v5, v5, Labfp;->g:Laaxu;

    .line 384
    .line 385
    invoke-interface {v5}, Laaxu;->size()I

    .line 386
    .line 387
    .line 388
    move-result v5

    .line 389
    invoke-virtual {v3, v4, v5, v1, v0}, Laeku;->b(Lwze;IILabfv;)I

    .line 390
    .line 391
    .line 392
    move-result v0

    .line 393
    if-ne v0, v2, :cond_16

    .line 394
    .line 395
    invoke-direct {p0}, Lvte;->q()V

    .line 396
    .line 397
    .line 398
    return-void

    .line 399
    :cond_16
    add-int/lit8 v1, v0, -0x1

    .line 400
    .line 401
    iget-object v2, p0, Lvte;->b:Labfp;

    .line 402
    .line 403
    iget-object v2, v2, Labfp;->g:Laaxu;

    .line 404
    .line 405
    invoke-interface {v2}, Laaxu;->size()I

    .line 406
    .line 407
    .line 408
    move-result v2

    .line 409
    if-eq v1, v2, :cond_18

    .line 410
    .line 411
    iget-object v1, p0, Lvte;->d:Lcom/google/android/libraries/surveys/internal/view/SurveyViewPager;

    .line 412
    .line 413
    iget-object v1, v1, Lcql;->b:Lcqb;

    .line 414
    .line 415
    check-cast v1, Lvtm;

    .line 416
    .line 417
    if-eqz v1, :cond_17

    .line 418
    .line 419
    invoke-virtual {v1, v0}, Lvtm;->n(I)I

    .line 420
    .line 421
    .line 422
    move-result v8

    .line 423
    :cond_17
    invoke-direct {p0, v8}, Lvte;->s(I)V

    .line 424
    .line 425
    .line 426
    return-void

    .line 427
    :cond_18
    invoke-direct {p0}, Lvte;->t()V

    .line 428
    .line 429
    .line 430
    return-void

    .line 431
    :cond_19
    sget-object v2, Lvri;->c:Lswj;

    .line 432
    .line 433
    sget-object v2, Lvri;->b:Landroid/content/Context;

    .line 434
    .line 435
    invoke-static {v2}, Labxn;->a(Landroid/content/Context;)Z

    .line 436
    .line 437
    .line 438
    move-result v2

    .line 439
    invoke-static {v2}, Lvri;->c(Z)Z

    .line 440
    .line 441
    .line 442
    move-result v2

    .line 443
    if-eqz v2, :cond_28

    .line 444
    .line 445
    iget v2, v0, Labfv;->i:I

    .line 446
    .line 447
    invoke-static {v2}, La;->aD(I)I

    .line 448
    .line 449
    .line 450
    move-result v2

    .line 451
    if-eqz v2, :cond_28

    .line 452
    .line 453
    if-ne v2, v1, :cond_28

    .line 454
    .line 455
    sget-object v2, Labem;->a:Labem;

    .line 456
    .line 457
    iget v6, v0, Labfv;->c:I

    .line 458
    .line 459
    if-ne v6, v4, :cond_1a

    .line 460
    .line 461
    iget-object v6, v0, Labfv;->d:Ljava/lang/Object;

    .line 462
    .line 463
    check-cast v6, Labgf;

    .line 464
    .line 465
    goto :goto_6

    .line 466
    :cond_1a
    sget-object v6, Labgf;->a:Labgf;

    .line 467
    .line 468
    :goto_6
    iget-object v6, v6, Labgf;->c:Laben;

    .line 469
    .line 470
    if-nez v6, :cond_1b

    .line 471
    .line 472
    sget-object v6, Laben;->a:Laben;

    .line 473
    .line 474
    :cond_1b
    iget-object v6, v6, Laben;->b:Laaxu;

    .line 475
    .line 476
    invoke-interface {v6}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 477
    .line 478
    .line 479
    move-result-object v6

    .line 480
    :goto_7
    invoke-interface {v6}, Ljava/util/Iterator;->hasNext()Z

    .line 481
    .line 482
    .line 483
    move-result v7

    .line 484
    if-eqz v7, :cond_1f

    .line 485
    .line 486
    invoke-interface {v6}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 487
    .line 488
    .line 489
    move-result-object v7

    .line 490
    check-cast v7, Labem;

    .line 491
    .line 492
    iget v9, v7, Labem;->d:I

    .line 493
    .line 494
    iget-object v10, p0, Lvte;->d:Lcom/google/android/libraries/surveys/internal/view/SurveyViewPager;

    .line 495
    .line 496
    invoke-virtual {v10}, Lcom/google/android/libraries/surveys/internal/view/SurveyViewPager;->v()Labfg;

    .line 497
    .line 498
    .line 499
    move-result-object v10

    .line 500
    iget v11, v10, Labfg;->b:I

    .line 501
    .line 502
    if-ne v11, v3, :cond_1c

    .line 503
    .line 504
    iget-object v10, v10, Labfg;->c:Ljava/lang/Object;

    .line 505
    .line 506
    check-cast v10, Labff;

    .line 507
    .line 508
    goto :goto_8

    .line 509
    :cond_1c
    sget-object v10, Labff;->a:Labff;

    .line 510
    .line 511
    :goto_8
    iget-object v10, v10, Labff;->c:Labfe;

    .line 512
    .line 513
    if-nez v10, :cond_1d

    .line 514
    .line 515
    sget-object v10, Labfe;->a:Labfe;

    .line 516
    .line 517
    :cond_1d
    iget v10, v10, Labfe;->c:I

    .line 518
    .line 519
    if-ne v9, v10, :cond_1e

    .line 520
    .line 521
    move-object v2, v7

    .line 522
    goto :goto_9

    .line 523
    :cond_1e
    goto :goto_7

    .line 524
    :cond_1f
    :goto_9
    iget v6, v0, Labfv;->c:I

    .line 525
    .line 526
    if-ne v6, v4, :cond_20

    .line 527
    .line 528
    iget-object v0, v0, Labfv;->d:Ljava/lang/Object;

    .line 529
    .line 530
    check-cast v0, Labgf;

    .line 531
    .line 532
    goto :goto_a

    .line 533
    :cond_20
    sget-object v0, Labgf;->a:Labgf;

    .line 534
    .line 535
    :goto_a
    iget v0, v0, Labgf;->b:I

    .line 536
    .line 537
    and-int/2addr v0, v5

    .line 538
    if-eqz v0, :cond_27

    .line 539
    .line 540
    iget v0, v2, Labem;->b:I

    .line 541
    .line 542
    and-int/2addr v0, v5

    .line 543
    if-eqz v0, :cond_27

    .line 544
    .line 545
    iget-object v0, v2, Labem;->g:Labeo;

    .line 546
    .line 547
    if-nez v0, :cond_21

    .line 548
    .line 549
    sget-object v0, Labeo;->a:Labeo;

    .line 550
    .line 551
    :cond_21
    iget v0, v0, Labeo;->b:I

    .line 552
    .line 553
    invoke-static {v0}, La;->aw(I)I

    .line 554
    .line 555
    .line 556
    move-result v0

    .line 557
    if-eqz v0, :cond_22

    .line 558
    .line 559
    move v5, v0

    .line 560
    :cond_22
    add-int/lit8 v5, v5, -0x2

    .line 561
    .line 562
    if-eq v5, v3, :cond_24

    .line 563
    .line 564
    if-eq v5, v1, :cond_23

    .line 565
    .line 566
    invoke-direct {p0}, Lvte;->q()V

    .line 567
    .line 568
    .line 569
    goto :goto_b

    .line 570
    :cond_23
    invoke-direct {p0}, Lvte;->t()V

    .line 571
    .line 572
    .line 573
    goto :goto_b

    .line 574
    :cond_24
    iget-object v0, v2, Labem;->g:Labeo;

    .line 575
    .line 576
    if-nez v0, :cond_25

    .line 577
    .line 578
    sget-object v0, Labeo;->a:Labeo;

    .line 579
    .line 580
    :cond_25
    iget-object v0, v0, Labeo;->c:Ljava/lang/String;

    .line 581
    .line 582
    iget-object v1, p0, Lvte;->d:Lcom/google/android/libraries/surveys/internal/view/SurveyViewPager;

    .line 583
    .line 584
    iget-object v1, v1, Lcql;->b:Lcqb;

    .line 585
    .line 586
    check-cast v1, Lvtm;

    .line 587
    .line 588
    if-eqz v1, :cond_26

    .line 589
    .line 590
    sget-object v2, Lvte;->a:Lwze;

    .line 591
    .line 592
    invoke-virtual {v2, v0}, Lwze;->containsKey(Ljava/lang/Object;)Z

    .line 593
    .line 594
    .line 595
    move-result v2

    .line 596
    if-eqz v2, :cond_26

    .line 597
    .line 598
    sget-object v2, Lvte;->a:Lwze;

    .line 599
    .line 600
    invoke-virtual {v2, v0}, Lwze;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 601
    .line 602
    .line 603
    move-result-object v0

    .line 604
    check-cast v0, Ljava/lang/Integer;

    .line 605
    .line 606
    invoke-virtual {v0}, Ljava/lang/Integer;->intValue()I

    .line 607
    .line 608
    .line 609
    move-result v0

    .line 610
    invoke-virtual {v1, v0}, Lvtm;->n(I)I

    .line 611
    .line 612
    .line 613
    move-result v8

    .line 614
    :cond_26
    invoke-direct {p0, v8}, Lvte;->s(I)V

    .line 615
    .line 616
    .line 617
    goto :goto_b

    .line 618
    :cond_27
    invoke-direct {p0}, Lvte;->q()V

    .line 619
    .line 620
    .line 621
    goto :goto_b

    .line 622
    :cond_28
    invoke-direct {p0}, Lvte;->q()V

    .line 623
    .line 624
    .line 625
    goto :goto_b

    .line 626
    :cond_29
    invoke-direct {p0}, Lvte;->q()V

    .line 627
    .line 628
    .line 629
    :goto_b
    return-void
.end method

.method public final g(Z)V
    .locals 3

    .line 1
    iget-object v0, p0, Lvte;->i:Landroid/widget/LinearLayout;

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    if-eq v1, p1, :cond_0

    .line 5
    .line 6
    const/high16 v2, 0x40000

    .line 7
    .line 8
    goto :goto_0

    .line 9
    :cond_0
    const/high16 v2, 0x60000

    .line 10
    .line 11
    :goto_0
    invoke-virtual {v0, v2}, Landroid/widget/LinearLayout;->setDescendantFocusability(I)V

    .line 12
    .line 13
    .line 14
    iget-object v0, p0, Lvte;->i:Landroid/widget/LinearLayout;

    .line 15
    .line 16
    if-eq v1, p1, :cond_1

    .line 17
    .line 18
    const/high16 v2, 0x3f800000    # 1.0f

    .line 19
    .line 20
    goto :goto_1

    .line 21
    :cond_1
    const v2, 0x3ecccccd    # 0.4f

    .line 22
    .line 23
    .line 24
    :goto_1
    invoke-virtual {v0, v2}, Landroid/widget/LinearLayout;->setAlpha(F)V

    .line 25
    .line 26
    .line 27
    if-eqz p1, :cond_2

    .line 28
    .line 29
    const v0, 0x7f0b293b

    .line 30
    .line 31
    .line 32
    invoke-virtual {p0, v0}, Lvte;->b(I)Landroid/view/View;

    .line 33
    .line 34
    .line 35
    move-result-object v0

    .line 36
    invoke-virtual {v0}, Landroid/view/View;->isEnabled()Z

    .line 37
    .line 38
    .line 39
    move-result v0

    .line 40
    iput-boolean v0, p0, Lvte;->k:Z

    .line 41
    .line 42
    :cond_2
    iget-object v0, p0, Lvte;->i:Landroid/widget/LinearLayout;

    .line 43
    .line 44
    xor-int/2addr p1, v1

    .line 45
    invoke-direct {p0, v0, p1}, Lvte;->r(Landroid/view/ViewGroup;Z)V

    .line 46
    .line 47
    .line 48
    return-void
.end method

.method public final h()V
    .locals 4

    .line 1
    invoke-virtual {p0}, Lvte;->d()Labfg;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    iget v0, v0, Labfg;->b:I

    .line 6
    .line 7
    invoke-static {v0}, Lzzh;->a(I)I

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    if-eqz v0, :cond_3

    .line 12
    .line 13
    const/4 v1, 0x1

    .line 14
    if-ne v0, v1, :cond_2

    .line 15
    .line 16
    iget-object v0, p0, Lvte;->f:Landroid/os/Bundle;

    .line 17
    .line 18
    invoke-virtual {p0}, Lvte;->d()Labfg;

    .line 19
    .line 20
    .line 21
    move-result-object v1

    .line 22
    iget v1, v1, Labfg;->d:I

    .line 23
    .line 24
    invoke-static {v1}, Ljava/lang/String;->valueOf(I)Ljava/lang/String;

    .line 25
    .line 26
    .line 27
    move-result-object v1

    .line 28
    invoke-virtual {p0}, Lvte;->d()Labfg;

    .line 29
    .line 30
    .line 31
    move-result-object p0

    .line 32
    iget v2, p0, Labfg;->b:I

    .line 33
    .line 34
    const/4 v3, 0x2

    .line 35
    if-ne v2, v3, :cond_0

    .line 36
    .line 37
    iget-object p0, p0, Labfg;->c:Ljava/lang/Object;

    .line 38
    .line 39
    check-cast p0, Labff;

    .line 40
    .line 41
    goto :goto_0

    .line 42
    :cond_0
    sget-object p0, Labff;->a:Labff;

    .line 43
    .line 44
    :goto_0
    iget-object p0, p0, Labff;->c:Labfe;

    .line 45
    .line 46
    if-nez p0, :cond_1

    .line 47
    .line 48
    sget-object p0, Labfe;->a:Labfe;

    .line 49
    .line 50
    :cond_1
    iget-object p0, p0, Labfe;->d:Ljava/lang/String;

    .line 51
    .line 52
    invoke-virtual {v0, v1, p0}, Landroid/os/Bundle;->putString(Ljava/lang/String;Ljava/lang/String;)V

    .line 53
    .line 54
    .line 55
    :cond_2
    return-void

    .line 56
    :cond_3
    const/4 p0, 0x0

    .line 57
    throw p0
.end method

.method public final i(Z)V
    .locals 2

    .line 1
    const v0, 0x7f0b293b

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0, v0}, Lvte;->b(I)Landroid/view/View;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    check-cast v0, Lcom/google/android/material/button/MaterialButton;

    .line 9
    .line 10
    if-eqz v0, :cond_0

    .line 11
    .line 12
    invoke-virtual {v0}, Lcom/google/android/material/button/MaterialButton;->isEnabled()Z

    .line 13
    .line 14
    .line 15
    move-result v1

    .line 16
    if-eq v1, p1, :cond_0

    .line 17
    .line 18
    invoke-virtual {v0, p1}, Lcom/google/android/material/button/MaterialButton;->setEnabled(Z)V

    .line 19
    .line 20
    .line 21
    :cond_0
    iput-boolean p1, p0, Lvte;->k:Z

    .line 22
    .line 23
    return-void
.end method

.method public final j(Z)V
    .locals 1

    .line 1
    const v0, 0x7f0b293b

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0, v0}, Lvte;->b(I)Landroid/view/View;

    .line 5
    .line 6
    .line 7
    move-result-object p0

    .line 8
    check-cast p0, Lcom/google/android/material/button/MaterialButton;

    .line 9
    .line 10
    if-eqz p0, :cond_1

    .line 11
    .line 12
    const/4 v0, 0x1

    .line 13
    if-eq v0, p1, :cond_0

    .line 14
    .line 15
    const/16 p1, 0x8

    .line 16
    .line 17
    goto :goto_0

    .line 18
    :cond_0
    const/4 p1, 0x0

    .line 19
    :goto_0
    invoke-virtual {p0, p1}, Lcom/google/android/material/button/MaterialButton;->setVisibility(I)V

    .line 20
    .line 21
    .line 22
    :cond_1
    return-void
.end method

.method public final k()V
    .locals 2

    .line 1
    const v0, 0x7f0b293b

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0, v0}, Lvte;->b(I)Landroid/view/View;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    check-cast v0, Lcom/google/android/material/button/MaterialButton;

    .line 9
    .line 10
    if-eqz v0, :cond_0

    .line 11
    .line 12
    iget-object v1, p0, Lvte;->d:Lcom/google/android/libraries/surveys/internal/view/SurveyViewPager;

    .line 13
    .line 14
    invoke-virtual {v1}, Lcom/google/android/libraries/surveys/internal/view/SurveyViewPager;->A()Z

    .line 15
    .line 16
    .line 17
    move-result v1

    .line 18
    if-eqz v1, :cond_0

    .line 19
    .line 20
    iget-boolean p0, p0, Lvte;->m:Z

    .line 21
    .line 22
    if-nez p0, :cond_0

    .line 23
    .line 24
    const p0, 0x7f1410ef

    .line 25
    .line 26
    .line 27
    invoke-virtual {v0, p0}, Lcom/google/android/material/button/MaterialButton;->setText(I)V

    .line 28
    .line 29
    .line 30
    :cond_0
    return-void
.end method

.method public final l()V
    .locals 10

    .line 1
    iget-object v0, p0, Lvte;->d:Lcom/google/android/libraries/surveys/internal/view/SurveyViewPager;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0}, Lcom/google/android/libraries/surveys/internal/view/SurveyViewPager;->B()Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-nez v0, :cond_6

    .line 10
    .line 11
    :cond_0
    iget-object v0, p0, Lvte;->b:Labfp;

    .line 12
    .line 13
    invoke-virtual {p0}, Lvte;->a()I

    .line 14
    .line 15
    .line 16
    move-result v1

    .line 17
    iget-object v0, v0, Labfp;->g:Laaxu;

    .line 18
    .line 19
    invoke-interface {v0, v1}, Laaxu;->get(I)Ljava/lang/Object;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    check-cast v0, Labfv;

    .line 24
    .line 25
    iget-object v1, v0, Labfv;->g:Ljava/lang/String;

    .line 26
    .line 27
    invoke-virtual {v1}, Ljava/lang/String;->isEmpty()Z

    .line 28
    .line 29
    .line 30
    move-result v1

    .line 31
    if-eqz v1, :cond_1

    .line 32
    .line 33
    iget-object v1, v0, Labfv;->f:Ljava/lang/String;

    .line 34
    .line 35
    goto :goto_0

    .line 36
    :cond_1
    iget-object v1, v0, Labfv;->g:Ljava/lang/String;

    .line 37
    .line 38
    :goto_0
    iget-object v2, v0, Labfv;->h:Laaxu;

    .line 39
    .line 40
    invoke-interface {v2}, Laaxu;->size()I

    .line 41
    .line 42
    .line 43
    move-result v2

    .line 44
    new-array v3, v2, [Ljava/lang/String;

    .line 45
    .line 46
    new-array v4, v2, [Ljava/lang/String;

    .line 47
    .line 48
    const/4 v5, 0x0

    .line 49
    :goto_1
    if-ge v5, v2, :cond_5

    .line 50
    .line 51
    iget-object v6, v0, Labfv;->h:Laaxu;

    .line 52
    .line 53
    invoke-interface {v6, v5}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 54
    .line 55
    .line 56
    move-result-object v6

    .line 57
    check-cast v6, Labgh;

    .line 58
    .line 59
    iget v7, v6, Labgh;->b:I

    .line 60
    .line 61
    invoke-static {v7}, Lzzj;->a(I)I

    .line 62
    .line 63
    .line 64
    move-result v8

    .line 65
    const/4 v9, 0x3

    .line 66
    if-ne v8, v9, :cond_4

    .line 67
    .line 68
    const/4 v8, 0x2

    .line 69
    if-ne v7, v8, :cond_2

    .line 70
    .line 71
    iget-object v7, v6, Labgh;->c:Ljava/lang/Object;

    .line 72
    .line 73
    check-cast v7, Labgg;

    .line 74
    .line 75
    goto :goto_2

    .line 76
    :cond_2
    sget-object v7, Labgg;->a:Labgg;

    .line 77
    .line 78
    :goto_2
    iget v7, v7, Labgg;->b:I

    .line 79
    .line 80
    iget-object v8, p0, Lvte;->f:Landroid/os/Bundle;

    .line 81
    .line 82
    invoke-static {v7}, Ljava/lang/String;->valueOf(I)Ljava/lang/String;

    .line 83
    .line 84
    .line 85
    move-result-object v9

    .line 86
    invoke-virtual {v8, v9}, Landroid/os/Bundle;->getString(Ljava/lang/String;)Ljava/lang/String;

    .line 87
    .line 88
    .line 89
    move-result-object v8

    .line 90
    if-eqz v8, :cond_3

    .line 91
    .line 92
    iget-object v6, v6, Labgh;->d:Ljava/lang/String;

    .line 93
    .line 94
    aput-object v6, v3, v5

    .line 95
    .line 96
    aput-object v8, v4, v5

    .line 97
    .line 98
    goto :goto_3

    .line 99
    :cond_3
    const-string v6, "No single-select question with ordinal "

    .line 100
    .line 101
    const-string v8, " was found."

    .line 102
    .line 103
    invoke-static {v7, v6, v8}, La;->cb(ILjava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 104
    .line 105
    .line 106
    move-result-object v6

    .line 107
    const-string v7, "SurveyActivityImpl"

    .line 108
    .line 109
    invoke-static {v7, v6}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 110
    .line 111
    .line 112
    :cond_4
    :goto_3
    add-int/lit8 v5, v5, 0x1

    .line 113
    .line 114
    goto :goto_1

    .line 115
    :cond_5
    invoke-static {v1, v3, v4}, Landroid/text/TextUtils;->replace(Ljava/lang/CharSequence;[Ljava/lang/String;[Ljava/lang/CharSequence;)Ljava/lang/CharSequence;

    .line 116
    .line 117
    .line 118
    move-result-object v0

    .line 119
    invoke-interface {v0}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 120
    .line 121
    .line 122
    move-result-object v0

    .line 123
    iget-object p0, p0, Lvte;->d:Lcom/google/android/libraries/surveys/internal/view/SurveyViewPager;

    .line 124
    .line 125
    invoke-virtual {p0, v0}, Lcom/google/android/libraries/surveys/internal/view/SurveyViewPager;->y(Ljava/lang/String;)V

    .line 126
    .line 127
    .line 128
    :cond_6
    return-void
.end method

.method public final m()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lvte;->b:Labfp;

    .line 2
    .line 3
    invoke-static {p0}, Lvrk;->n(Labfp;)Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method

.method public final n(Landroid/view/MotionEvent;)Z
    .locals 3

    .line 1
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getAction()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    new-instance v0, Landroid/graphics/Rect;

    .line 8
    .line 9
    invoke-direct {v0}, Landroid/graphics/Rect;-><init>()V

    .line 10
    .line 11
    .line 12
    iget-object v1, p0, Lvte;->h:Lcom/google/android/material/card/MaterialCardView;

    .line 13
    .line 14
    invoke-virtual {v1, v0}, Lcom/google/android/material/card/MaterialCardView;->getGlobalVisibleRect(Landroid/graphics/Rect;)Z

    .line 15
    .line 16
    .line 17
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getX()F

    .line 18
    .line 19
    .line 20
    move-result v1

    .line 21
    float-to-int v1, v1

    .line 22
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getY()F

    .line 23
    .line 24
    .line 25
    move-result v2

    .line 26
    float-to-int v2, v2

    .line 27
    invoke-virtual {v0, v1, v2}, Landroid/graphics/Rect;->contains(II)Z

    .line 28
    .line 29
    .line 30
    move-result v0

    .line 31
    if-nez v0, :cond_0

    .line 32
    .line 33
    iget-boolean v0, p0, Lvte;->j:Z

    .line 34
    .line 35
    if-eqz v0, :cond_0

    .line 36
    .line 37
    sget-wide v0, Lvrk;->a:J

    .line 38
    .line 39
    iget-object p0, p0, Lvte;->u:Landroid/app/Activity;

    .line 40
    .line 41
    invoke-virtual {p0}, Landroid/app/Activity;->finish()V

    .line 42
    .line 43
    .line 44
    const/4 p0, 0x1

    .line 45
    goto :goto_0

    .line 46
    :cond_0
    sget-object v0, Lvri;->c:Lswj;

    .line 47
    .line 48
    iget-object p0, p0, Lvte;->u:Landroid/app/Activity;

    .line 49
    .line 50
    invoke-static {p0}, Labxv;->a(Landroid/content/Context;)Z

    .line 51
    .line 52
    .line 53
    move-result v0

    .line 54
    if-nez v0, :cond_1

    .line 55
    .line 56
    invoke-virtual {p0, p1}, Landroid/app/Activity;->onTouchEvent(Landroid/view/MotionEvent;)Z

    .line 57
    .line 58
    .line 59
    move-result p0

    .line 60
    goto :goto_0

    .line 61
    :cond_1
    const/4 p0, 0x0

    .line 62
    :goto_0
    return p0
.end method

.method public final o(I)V
    .locals 1

    .line 1
    iget-object v0, p0, Lvte;->e:Lvqt;

    .line 2
    .line 3
    iput p1, v0, Lvqt;->g:I

    .line 4
    .line 5
    iget-object p1, p0, Lvte;->x:Limy;

    .line 6
    .line 7
    iget-object p0, p0, Lvte;->b:Labfp;

    .line 8
    .line 9
    invoke-static {p0}, Lvrk;->l(Labfp;)Z

    .line 10
    .line 11
    .line 12
    move-result p0

    .line 13
    invoke-virtual {p1, v0, p0}, Limy;->e(Lvqt;Z)V

    .line 14
    .line 15
    .line 16
    return-void
.end method

.method public final p()V
    .locals 2

    .line 1
    const v0, 0x7f0b2933

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0, v0}, Lvte;->b(I)Landroid/view/View;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    const/16 v1, 0x8

    .line 9
    .line 10
    invoke-virtual {v0, v1}, Landroid/view/View;->setVisibility(I)V

    .line 11
    .line 12
    .line 13
    const v0, 0x7f0b2934

    .line 14
    .line 15
    .line 16
    invoke-virtual {p0, v0}, Lvte;->b(I)Landroid/view/View;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    invoke-virtual {p0, v1}, Landroid/view/View;->setVisibility(I)V

    .line 21
    .line 22
    .line 23
    return-void
.end method
