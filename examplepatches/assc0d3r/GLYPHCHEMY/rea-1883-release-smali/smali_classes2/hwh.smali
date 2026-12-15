.class final Lhwh;
.super Lndy;
.source "PG"


# instance fields
.field final synthetic a:Lhwi;


# direct methods
.method public constructor <init>(Lhwi;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lhwh;->a:Lhwi;

    .line 5
    .line 6
    const-string p1, "JarvisConsent"

    .line 7
    .line 8
    invoke-direct {p0, p1}, Lndy;-><init>(Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    return-void
.end method


# virtual methods
.method public final a(Lndr;)V
    .locals 5

    .line 1
    invoke-interface {p1}, Lndr;->p()Landroid/content/Context;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-static {v0}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    const v2, 0x7f0806ec

    .line 10
    .line 11
    .line 12
    invoke-interface {p1, v2}, Lndr;->t(I)V

    .line 13
    .line 14
    .line 15
    const v2, 0x7f140539

    .line 16
    .line 17
    .line 18
    invoke-interface {p1, v2}, Lndr;->B(I)V

    .line 19
    .line 20
    .line 21
    const v2, 0x7f140537

    .line 22
    .line 23
    .line 24
    invoke-virtual {v0, v2}, Landroid/content/Context;->getText(I)Ljava/lang/CharSequence;

    .line 25
    .line 26
    .line 27
    move-result-object v2

    .line 28
    const/4 v3, 0x0

    .line 29
    const/4 v4, 0x0

    .line 30
    invoke-static {v0, v2, v4, v3}, Lslt;->h(Landroid/content/Context;Ljava/lang/CharSequence;ZLjava/lang/Runnable;)Ljava/lang/CharSequence;

    .line 31
    .line 32
    .line 33
    move-result-object v0

    .line 34
    invoke-interface {p1, v0}, Lndr;->w(Ljava/lang/CharSequence;)V

    .line 35
    .line 36
    .line 37
    new-instance v0, Lhwg;

    .line 38
    .line 39
    invoke-direct {v0, p0, v1, v4}, Lhwg;-><init>(Lndy;Ljava/lang/Object;I)V

    .line 40
    .line 41
    .line 42
    const v2, 0x7f1404ed

    .line 43
    .line 44
    .line 45
    invoke-interface {p1, v2, v0}, Lndr;->A(ILandroid/content/DialogInterface$OnClickListener;)V

    .line 46
    .line 47
    .line 48
    new-instance v0, Lhwg;

    .line 49
    .line 50
    const/4 v2, 0x2

    .line 51
    invoke-direct {v0, p0, v1, v2}, Lhwg;-><init>(Lndy;Ljava/lang/Object;I)V

    .line 52
    .line 53
    .line 54
    const p0, 0x7f1404f8

    .line 55
    .line 56
    .line 57
    invoke-interface {p1, p0, v0}, Lndr;->z(ILandroid/content/DialogInterface$OnClickListener;)V

    .line 58
    .line 59
    .line 60
    const/4 p0, 0x1

    .line 61
    invoke-interface {p1, p0}, Lndr;->s(Z)V

    .line 62
    .line 63
    .line 64
    invoke-interface {p1}, Lndr;->k()V

    .line 65
    .line 66
    .line 67
    invoke-interface {p1}, Lndr;->j()V

    .line 68
    .line 69
    .line 70
    return-void
.end method

.method protected final b(Landroid/app/Dialog;)V
    .locals 2

    .line 1
    const v0, 0x102000b

    .line 2
    .line 3
    .line 4
    invoke-virtual {p1, v0}, Landroid/app/Dialog;->findViewById(I)Landroid/view/View;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    check-cast v0, Landroid/widget/TextView;

    .line 9
    .line 10
    if-eqz v0, :cond_0

    .line 11
    .line 12
    const/16 v1, 0x11

    .line 13
    .line 14
    invoke-virtual {v0, v1}, Landroid/widget/TextView;->setGravity(I)V

    .line 15
    .line 16
    .line 17
    :cond_0
    invoke-virtual {p1}, Landroid/app/Dialog;->getContext()Landroid/content/Context;

    .line 18
    .line 19
    .line 20
    move-result-object p1

    .line 21
    invoke-static {p1}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 22
    .line 23
    .line 24
    move-result-object p1

    .line 25
    const v0, 0x7f1409b1

    .line 26
    .line 27
    .line 28
    const/4 v1, 0x1

    .line 29
    invoke-virtual {p1, v0, v1}, Lcgm;->q(IZ)V

    .line 30
    .line 31
    .line 32
    iget-object p0, p0, Lhwh;->a:Lhwi;

    .line 33
    .line 34
    sget-object p1, Lxts;->b:Lxts;

    .line 35
    .line 36
    invoke-virtual {p0, p1}, Lhwi;->b(Lxts;)V

    .line 37
    .line 38
    .line 39
    return-void
.end method

.method public final c(Landroid/app/Dialog;)V
    .locals 1

    .line 1
    sget-object p1, Lxts;->e:Lxts;

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    invoke-virtual {p0, p1, v0}, Lhwh;->d(Lxts;Z)V

    .line 5
    .line 6
    .line 7
    iget-object p0, p0, Lhwh;->a:Lhwi;

    .line 8
    .line 9
    invoke-virtual {p0}, Lhwi;->c()V

    .line 10
    .line 11
    .line 12
    return-void
.end method

.method public final d(Lxts;Z)V
    .locals 2

    .line 1
    iget-object p0, p0, Lhwh;->a:Lhwi;

    .line 2
    .line 3
    iget-object v0, p0, Lhwi;->a:Ljava/lang/Runnable;

    .line 4
    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    iget-object v1, p0, Lhwi;->b:Ljava/lang/Runnable;

    .line 8
    .line 9
    if-eqz v1, :cond_3

    .line 10
    .line 11
    :cond_0
    if-eqz p2, :cond_1

    .line 12
    .line 13
    if-eqz v0, :cond_2

    .line 14
    .line 15
    invoke-interface {v0}, Ljava/lang/Runnable;->run()V

    .line 16
    .line 17
    .line 18
    goto :goto_0

    .line 19
    :cond_1
    iget-object p2, p0, Lhwi;->b:Ljava/lang/Runnable;

    .line 20
    .line 21
    if-eqz p2, :cond_2

    .line 22
    .line 23
    invoke-interface {p2}, Ljava/lang/Runnable;->run()V

    .line 24
    .line 25
    .line 26
    :cond_2
    :goto_0
    const/4 p2, 0x0

    .line 27
    iput-object p2, p0, Lhwi;->a:Ljava/lang/Runnable;

    .line 28
    .line 29
    iput-object p2, p0, Lhwi;->b:Ljava/lang/Runnable;

    .line 30
    .line 31
    invoke-virtual {p0, p1}, Lhwi;->b(Lxts;)V

    .line 32
    .line 33
    .line 34
    :cond_3
    return-void
.end method
