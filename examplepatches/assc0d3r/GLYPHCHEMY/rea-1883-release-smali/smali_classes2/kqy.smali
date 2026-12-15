.class public final Lkqy;
.super Lndy;
.source "PG"


# instance fields
.field public a:Landroid/app/Dialog;

.field public final synthetic b:Lkra;


# direct methods
.method public constructor <init>(Lkra;Ljava/lang/String;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lkqy;->b:Lkra;

    .line 5
    .line 6
    invoke-direct {p0, p2}, Lndy;-><init>(Ljava/lang/String;)V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method protected final a(Lndr;)V
    .locals 3

    .line 1
    invoke-interface {p1}, Lndr;->p()Landroid/content/Context;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    const/4 v1, 0x0

    .line 6
    invoke-interface {p1, v1}, Lndr;->n(Z)V

    .line 7
    .line 8
    .line 9
    invoke-interface {p1}, Lndr;->k()V

    .line 10
    .line 11
    .line 12
    const v1, 0x7f0e080d

    .line 13
    .line 14
    .line 15
    invoke-interface {p1, v1}, Lndr;->D(I)V

    .line 16
    .line 17
    .line 18
    new-instance v1, Lfci;

    .line 19
    .line 20
    const/16 v2, 0x11

    .line 21
    .line 22
    invoke-direct {v1, p0, v2}, Lfci;-><init>(Ljava/lang/Object;I)V

    .line 23
    .line 24
    .line 25
    const v2, 0x7f1404f7

    .line 26
    .line 27
    .line 28
    invoke-interface {p1, v2, v1}, Lndr;->z(ILandroid/content/DialogInterface$OnClickListener;)V

    .line 29
    .line 30
    .line 31
    new-instance v1, Lhwg;

    .line 32
    .line 33
    const/4 v2, 0x7

    .line 34
    invoke-direct {v1, p0, v0, v2}, Lhwg;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 35
    .line 36
    .line 37
    const p0, 0x7f1416aa

    .line 38
    .line 39
    .line 40
    invoke-interface {p1, p0, v1}, Lndr;->A(ILandroid/content/DialogInterface$OnClickListener;)V

    .line 41
    .line 42
    .line 43
    return-void
.end method

.method protected final c(Landroid/app/Dialog;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lkqy;->b:Lkra;

    .line 2
    .line 3
    iget-object p0, p0, Lkra;->g:Landroid/app/Dialog;

    .line 4
    .line 5
    if-ne p0, p1, :cond_0

    .line 6
    .line 7
    invoke-static {}, Lkrd;->d()V

    .line 8
    .line 9
    .line 10
    :cond_0
    return-void
.end method

.method protected final f(Landroid/app/Dialog;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lkqy;->a:Landroid/app/Dialog;

    .line 2
    .line 3
    iget-object p0, p0, Lkqy;->b:Lkra;

    .line 4
    .line 5
    iput-object p1, p0, Lkra;->g:Landroid/app/Dialog;

    .line 6
    .line 7
    return-void
.end method
