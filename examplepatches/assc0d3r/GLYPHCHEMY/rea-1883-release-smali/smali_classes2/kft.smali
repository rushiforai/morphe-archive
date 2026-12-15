.class public abstract Lkft;
.super Lck;
.source "PG"

# interfaces
.implements Lkgc;
.implements Lode;
.implements Lnfc;


# instance fields
.field o:Lcom/google/android/libraries/inputmethod/widgets/SlidePageCancelableViewPager;

.field public p:I

.field private q:Lkgd;

.field private final r:Landroid/content/res/Configuration;


# direct methods
.method public constructor <init>()V
    .locals 1

    .line 1
    invoke-direct {p0}, Lck;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    iput-object v0, p0, Lkft;->q:Lkgd;

    .line 6
    .line 7
    new-instance v0, Landroid/content/res/Configuration;

    .line 8
    .line 9
    invoke-direct {v0}, Landroid/content/res/Configuration;-><init>()V

    .line 10
    .line 11
    .line 12
    iput-object v0, p0, Lkft;->r:Landroid/content/res/Configuration;

    .line 13
    .line 14
    return-void
.end method

.method private final B(I)V
    .locals 2

    .line 1
    iget-object v0, p0, Lkft;->q:Lkgd;

    .line 2
    .line 3
    if-eqz v0, :cond_2

    .line 4
    .line 5
    const/4 v1, 0x2

    .line 6
    if-lt p1, v1, :cond_0

    .line 7
    .line 8
    invoke-virtual {p0}, Lkft;->z()V

    .line 9
    .line 10
    .line 11
    goto :goto_0

    .line 12
    :cond_0
    if-gez p1, :cond_1

    .line 13
    .line 14
    invoke-virtual {p0}, Lkft;->y()V

    .line 15
    .line 16
    .line 17
    goto :goto_0

    .line 18
    :cond_1
    iget-object p0, p0, Lkft;->o:Lcom/google/android/libraries/inputmethod/widgets/SlidePageCancelableViewPager;

    .line 19
    .line 20
    invoke-virtual {p0, p1}, Lcql;->l(I)V

    .line 21
    .line 22
    .line 23
    iget-object p0, v0, Lkgd;->c:[Lkge;

    .line 24
    .line 25
    aget-object p0, p0, p1

    .line 26
    .line 27
    invoke-interface {p0}, Lkge;->a()V

    .line 28
    .line 29
    .line 30
    :cond_2
    :goto_0
    return-void
.end method

.method private final C()V
    .locals 2

    .line 1
    const v0, 0x7f0e07de

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0, v0}, Lmr;->setContentView(I)V

    .line 5
    .line 6
    .line 7
    const v0, 0x7f0b29a8

    .line 8
    .line 9
    .line 10
    invoke-virtual {p0, v0}, Lck;->findViewById(I)Landroid/view/View;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    check-cast v0, Lcom/google/android/libraries/inputmethod/widgets/SlidePageCancelableViewPager;

    .line 15
    .line 16
    iput-object v0, p0, Lkft;->o:Lcom/google/android/libraries/inputmethod/widgets/SlidePageCancelableViewPager;

    .line 17
    .line 18
    const/4 v1, 0x0

    .line 19
    iput-boolean v1, v0, Lcom/google/android/libraries/inputmethod/widgets/SlidePageCancelableViewPager;->h:Z

    .line 20
    .line 21
    invoke-virtual {p0}, Lkft;->u()Lkgf;

    .line 22
    .line 23
    .line 24
    move-result-object v0

    .line 25
    invoke-virtual {p0, v0}, Lkft;->A(Lkgf;)V

    .line 26
    .line 27
    .line 28
    return-void
.end method


# virtual methods
.method public final A(Lkgf;)V
    .locals 0

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    const/4 p1, 0x0

    .line 4
    goto :goto_0

    .line 5
    :cond_0
    invoke-virtual {p0, p1}, Lkft;->t(Lkgf;)Lkgd;

    .line 6
    .line 7
    .line 8
    move-result-object p1

    .line 9
    :goto_0
    iput-object p1, p0, Lkft;->q:Lkgd;

    .line 10
    .line 11
    iget-object p0, p0, Lkft;->o:Lcom/google/android/libraries/inputmethod/widgets/SlidePageCancelableViewPager;

    .line 12
    .line 13
    invoke-virtual {p0, p1}, Lcql;->k(Lcqb;)V

    .line 14
    .line 15
    .line 16
    return-void
.end method

.method public final ft()V
    .locals 1

    .line 1
    invoke-virtual {p0}, Lkft;->isFinishing()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    iget-object v0, p0, Lkft;->o:Lcom/google/android/libraries/inputmethod/widgets/SlidePageCancelableViewPager;

    .line 8
    .line 9
    invoke-virtual {v0}, Lcql;->a()I

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    add-int/lit8 v0, v0, -0x1

    .line 14
    .line 15
    invoke-direct {p0, v0}, Lkft;->B(I)V

    .line 16
    .line 17
    .line 18
    :cond_0
    return-void
.end method

.method public final synthetic fv()V
    .locals 0

    .line 1
    return-void
.end method

.method public final onConfigurationChanged(Landroid/content/res/Configuration;)V
    .locals 2

    .line 1
    invoke-super {p0, p1}, Lck;->onConfigurationChanged(Landroid/content/res/Configuration;)V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Lkft;->r:Landroid/content/res/Configuration;

    .line 5
    .line 6
    invoke-static {p1, v0}, Lpjh;->aT(Landroid/content/res/Configuration;Landroid/content/res/Configuration;)I

    .line 7
    .line 8
    .line 9
    move-result v1

    .line 10
    invoke-virtual {v0, p1}, Landroid/content/res/Configuration;->setTo(Landroid/content/res/Configuration;)V

    .line 11
    .line 12
    .line 13
    const/16 p1, 0x200

    .line 14
    .line 15
    if-eq v1, p1, :cond_0

    .line 16
    .line 17
    invoke-direct {p0}, Lkft;->C()V

    .line 18
    .line 19
    .line 20
    :cond_0
    return-void
.end method

.method public onCreate(Landroid/os/Bundle;)V
    .locals 1

    .line 1
    invoke-super {p0, p1}, Lck;->onCreate(Landroid/os/Bundle;)V

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0}, Lkft;->getResources()Landroid/content/res/Resources;

    .line 5
    .line 6
    .line 7
    move-result-object p1

    .line 8
    invoke-virtual {p1}, Landroid/content/res/Resources;->getConfiguration()Landroid/content/res/Configuration;

    .line 9
    .line 10
    .line 11
    move-result-object p1

    .line 12
    iget-object v0, p0, Lkft;->r:Landroid/content/res/Configuration;

    .line 13
    .line 14
    invoke-virtual {v0, p1}, Landroid/content/res/Configuration;->setTo(Landroid/content/res/Configuration;)V

    .line 15
    .line 16
    .line 17
    invoke-direct {p0}, Lkft;->C()V

    .line 18
    .line 19
    .line 20
    invoke-virtual {p0}, Lkft;->getRequestedOrientation()I

    .line 21
    .line 22
    .line 23
    move-result p1

    .line 24
    iput p1, p0, Lkft;->p:I

    .line 25
    .line 26
    return-void
.end method

.method public final onStop()V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    invoke-direct {p0, v0}, Lkft;->B(I)V

    .line 3
    .line 4
    .line 5
    invoke-super {p0}, Lck;->onStop()V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public abstract t(Lkgf;)Lkgd;
.end method

.method public final u()Lkgf;
    .locals 0

    .line 1
    iget-object p0, p0, Lkft;->q:Lkgd;

    .line 2
    .line 3
    if-nez p0, :cond_0

    .line 4
    .line 5
    const/4 p0, 0x0

    .line 6
    goto :goto_0

    .line 7
    :cond_0
    iget-object p0, p0, Lkgd;->b:Lkgf;

    .line 8
    .line 9
    :goto_0
    return-object p0
.end method

.method public final x()V
    .locals 1

    .line 1
    invoke-virtual {p0}, Lkft;->isFinishing()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    iget-object v0, p0, Lkft;->o:Lcom/google/android/libraries/inputmethod/widgets/SlidePageCancelableViewPager;

    .line 8
    .line 9
    invoke-virtual {v0}, Lcql;->a()I

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    add-int/lit8 v0, v0, 0x1

    .line 14
    .line 15
    invoke-direct {p0, v0}, Lkft;->B(I)V

    .line 16
    .line 17
    .line 18
    :cond_0
    return-void
.end method

.method public abstract y()V
.end method

.method public abstract z()V
.end method
