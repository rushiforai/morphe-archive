.class final Lae;
.super Lak;
.source "PG"

# interfaces
.implements Lbkl;
.implements Lbkm;
.implements Lbkf;
.implements Lbkg;
.implements Lceo;
.implements Lnh;
.implements Lns;
.implements Lckr;
.implements Lbc;
.implements Lbnq;


# instance fields
.field final synthetic a:Laf;


# direct methods
.method public constructor <init>(Laf;)V
    .locals 1

    .line 1
    iput-object p1, p0, Lae;->a:Laf;

    .line 2
    .line 3
    new-instance v0, Landroid/os/Handler;

    .line 4
    .line 5
    invoke-direct {v0}, Landroid/os/Handler;-><init>()V

    .line 6
    .line 7
    .line 8
    invoke-direct {p0, p1, p1, v0}, Lak;-><init>(Landroid/app/Activity;Landroid/content/Context;Landroid/os/Handler;)V

    .line 9
    .line 10
    .line 11
    return-void
.end method


# virtual methods
.method public final M()Lcdc;
    .locals 0

    .line 1
    iget-object p0, p0, Lae;->a:Laf;

    .line 2
    .line 3
    iget-object p0, p0, Laf;->d:Lcdc;

    .line 4
    .line 5
    return-object p0
.end method

.method public final P()Lcen;
    .locals 0

    .line 1
    iget-object p0, p0, Lae;->a:Laf;

    .line 2
    .line 3
    invoke-virtual {p0}, Lmr;->P()Lcen;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final R()Lckq;
    .locals 0

    .line 1
    iget-object p0, p0, Lae;->a:Laf;

    .line 2
    .line 3
    invoke-virtual {p0}, Lmr;->R()Lckq;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final a(I)Landroid/view/View;
    .locals 0

    .line 1
    iget-object p0, p0, Lae;->a:Laf;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Laf;->findViewById(I)Landroid/view/View;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final b()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lae;->a:Laf;

    .line 2
    .line 3
    invoke-virtual {p0}, Laf;->getWindow()Landroid/view/Window;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    if-eqz p0, :cond_0

    .line 8
    .line 9
    invoke-virtual {p0}, Landroid/view/Window;->peekDecorView()Landroid/view/View;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    if-eqz p0, :cond_0

    .line 14
    .line 15
    const/4 p0, 0x1

    .line 16
    goto :goto_0

    .line 17
    :cond_0
    const/4 p0, 0x0

    .line 18
    :goto_0
    return p0
.end method

.method public final e()V
    .locals 0

    .line 1
    iget-object p0, p0, Lae;->a:Laf;

    .line 2
    .line 3
    invoke-virtual {p0}, Lmr;->invalidateOptionsMenu()V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final fA(Lbmr;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lae;->a:Laf;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lmr;->fA(Lbmr;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final fB(Lbmr;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lae;->a:Laf;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lmr;->fB(Lbmr;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final fz()Lnr;
    .locals 0

    .line 1
    iget-object p0, p0, Lae;->a:Laf;

    .line 2
    .line 3
    iget-object p0, p0, Lmr;->g:Lnr;

    .line 4
    .line 5
    return-object p0
.end method

.method public final g()V
    .locals 0

    .line 1
    return-void
.end method
