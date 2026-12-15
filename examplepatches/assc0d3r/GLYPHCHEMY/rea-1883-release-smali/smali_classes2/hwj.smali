.class public final Lhwj;
.super Lndy;
.source "PG"


# instance fields
.field final synthetic a:Lpqu;


# direct methods
.method public constructor <init>(Lpqu;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lhwj;->a:Lpqu;

    .line 5
    .line 6
    const-string p1, "JarvisFeedbackConsent"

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
    .locals 4

    .line 1
    const v0, 0x7f14053c

    .line 2
    .line 3
    .line 4
    invoke-interface {p1, v0}, Lndr;->B(I)V

    .line 5
    .line 6
    .line 7
    invoke-interface {p1}, Lndr;->p()Landroid/content/Context;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    sget-object v1, Lhwk;->t:Lomh;

    .line 12
    .line 13
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object v1

    .line 17
    check-cast v1, Ljava/lang/Boolean;

    .line 18
    .line 19
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 20
    .line 21
    .line 22
    move-result v1

    .line 23
    if-eqz v1, :cond_0

    .line 24
    .line 25
    const v1, 0x7f1416fc

    .line 26
    .line 27
    .line 28
    invoke-virtual {v0, v1}, Landroid/content/Context;->getText(I)Ljava/lang/CharSequence;

    .line 29
    .line 30
    .line 31
    move-result-object v0

    .line 32
    goto :goto_0

    .line 33
    :cond_0
    const v1, 0x7f14053b

    .line 34
    .line 35
    .line 36
    invoke-virtual {v0, v1}, Landroid/content/Context;->getText(I)Ljava/lang/CharSequence;

    .line 37
    .line 38
    .line 39
    move-result-object v1

    .line 40
    const/4 v2, 0x0

    .line 41
    const/4 v3, 0x0

    .line 42
    invoke-static {v0, v1, v2, v3}, Lslt;->h(Landroid/content/Context;Ljava/lang/CharSequence;ZLjava/lang/Runnable;)Ljava/lang/CharSequence;

    .line 43
    .line 44
    .line 45
    move-result-object v0

    .line 46
    :goto_0
    invoke-interface {p1, v0}, Lndr;->w(Ljava/lang/CharSequence;)V

    .line 47
    .line 48
    .line 49
    new-instance v0, Lfci;

    .line 50
    .line 51
    const/4 v1, 0x4

    .line 52
    invoke-direct {v0, p0, v1}, Lfci;-><init>(Ljava/lang/Object;I)V

    .line 53
    .line 54
    .line 55
    const v1, 0x7f1404ed

    .line 56
    .line 57
    .line 58
    invoke-interface {p1, v1, v0}, Lndr;->A(ILandroid/content/DialogInterface$OnClickListener;)V

    .line 59
    .line 60
    .line 61
    new-instance v0, Lfci;

    .line 62
    .line 63
    const/4 v1, 0x5

    .line 64
    invoke-direct {v0, p0, v1}, Lfci;-><init>(Ljava/lang/Object;I)V

    .line 65
    .line 66
    .line 67
    const p0, 0x7f1404f7

    .line 68
    .line 69
    .line 70
    invoke-interface {p1, p0, v0}, Lndr;->z(ILandroid/content/DialogInterface$OnClickListener;)V

    .line 71
    .line 72
    .line 73
    const/4 p0, 0x1

    .line 74
    invoke-interface {p1, p0}, Lndr;->s(Z)V

    .line 75
    .line 76
    .line 77
    invoke-interface {p1}, Lndr;->k()V

    .line 78
    .line 79
    .line 80
    invoke-interface {p1}, Lndr;->j()V

    .line 81
    .line 82
    .line 83
    return-void
.end method

.method protected final b(Landroid/app/Dialog;)V
    .locals 1

    .line 1
    const v0, 0x102000b

    .line 2
    .line 3
    .line 4
    invoke-virtual {p1, v0}, Landroid/app/Dialog;->findViewById(I)Landroid/view/View;

    .line 5
    .line 6
    .line 7
    move-result-object p1

    .line 8
    check-cast p1, Landroid/widget/TextView;

    .line 9
    .line 10
    if-eqz p1, :cond_0

    .line 11
    .line 12
    const/16 v0, 0x11

    .line 13
    .line 14
    invoke-virtual {p1, v0}, Landroid/widget/TextView;->setGravity(I)V

    .line 15
    .line 16
    .line 17
    :cond_0
    iget-object p0, p0, Lhwj;->a:Lpqu;

    .line 18
    .line 19
    sget-object p1, Lxts;->b:Lxts;

    .line 20
    .line 21
    invoke-virtual {p0, p1}, Lpqu;->v(Lxts;)V

    .line 22
    .line 23
    .line 24
    return-void
.end method

.method public final c(Landroid/app/Dialog;)V
    .locals 2

    .line 1
    iget-object p1, p0, Lhwj;->a:Lpqu;

    .line 2
    .line 3
    iget-object v0, p1, Lpqu;->b:Ljava/lang/Object;

    .line 4
    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    sget-object v0, Lxts;->e:Lxts;

    .line 8
    .line 9
    const/4 v1, 0x0

    .line 10
    invoke-virtual {p0, v0, v1}, Lhwj;->d(Lxts;Z)V

    .line 11
    .line 12
    .line 13
    :cond_0
    invoke-virtual {p1}, Lpqu;->y()V

    .line 14
    .line 15
    .line 16
    return-void
.end method

.method public final d(Lxts;Z)V
    .locals 1

    .line 1
    iget-object p0, p0, Lhwj;->a:Lpqu;

    .line 2
    .line 3
    iget-object v0, p0, Lpqu;->b:Ljava/lang/Object;

    .line 4
    .line 5
    if-eqz v0, :cond_1

    .line 6
    .line 7
    if-eqz p2, :cond_0

    .line 8
    .line 9
    invoke-interface {v0}, Ljava/lang/Runnable;->run()V

    .line 10
    .line 11
    .line 12
    :cond_0
    const/4 p2, 0x0

    .line 13
    iput-object p2, p0, Lpqu;->b:Ljava/lang/Object;

    .line 14
    .line 15
    invoke-virtual {p0, p1}, Lpqu;->v(Lxts;)V

    .line 16
    .line 17
    .line 18
    :cond_1
    return-void
.end method
