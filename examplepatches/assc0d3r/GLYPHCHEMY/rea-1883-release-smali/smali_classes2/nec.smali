.class public Lnec;
.super Lq;
.source "PG"

# interfaces
.implements Lndv;


# instance fields
.field private ai:Lndw;

.field private aj:Lndq;


# direct methods
.method public constructor <init>()V
    .locals 0

    .line 1
    invoke-direct {p0}, Lq;-><init>()V

    .line 2
    .line 3
    .line 4
    return-void
.end method


# virtual methods
.method public final Z()V
    .locals 1

    .line 1
    iget-object v0, p0, Lnec;->ai:Lndw;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0}, Lndw;->f()Z

    .line 6
    .line 7
    .line 8
    :cond_0
    invoke-super {p0}, Lq;->Z()V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public final a(Landroid/os/Bundle;)Landroid/app/Dialog;
    .locals 1

    .line 1
    iget-object p1, p0, Lnec;->ai:Lndw;

    .line 2
    .line 3
    iget v0, p1, Lndw;->c:I

    .line 4
    .line 5
    invoke-virtual {p0, v0}, Lnec;->ay(I)Lndq;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    iput-object v0, p0, Lnec;->aj:Lndq;

    .line 10
    .line 11
    iget-object p1, p1, Lndw;->b:Ljava/lang/String;

    .line 12
    .line 13
    iget-object p0, p0, Lnec;->aj:Lndq;

    .line 14
    .line 15
    const/4 v0, 0x1

    .line 16
    invoke-virtual {p0, p1, v0}, Lndq;->a(Ljava/lang/String;Z)Landroid/app/Dialog;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    return-object p0
.end method

.method protected ay(I)Lndq;
    .locals 2

    .line 1
    new-instance v0, Lned;

    .line 2
    .line 3
    invoke-virtual {p0}, Lac;->x()Landroid/content/Context;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    new-instance v1, Lcg;

    .line 8
    .line 9
    invoke-direct {v1, p0, p1}, Lcg;-><init>(Landroid/content/Context;I)V

    .line 10
    .line 11
    .line 12
    invoke-direct {v0, v1, p1}, Lned;-><init>(Lcg;I)V

    .line 13
    .line 14
    .line 15
    return-object v0
.end method

.method public final az(Laf;Ljava/lang/String;I)V
    .locals 1

    .line 1
    new-instance v0, Lndw;

    .line 2
    .line 3
    invoke-direct {v0, p2, p3}, Lndw;-><init>(Ljava/lang/String;I)V

    .line 4
    .line 5
    .line 6
    iput-object v0, p0, Lnec;->ai:Lndw;

    .line 7
    .line 8
    invoke-virtual {p1}, Laf;->fw()Laz;

    .line 9
    .line 10
    .line 11
    move-result-object p1

    .line 12
    const/4 p2, 0x0

    .line 13
    invoke-virtual {p0, p1, p2}, Lq;->o(Laz;Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    return-void
.end method

.method public final e(Landroid/os/Bundle;)V
    .locals 1

    .line 1
    invoke-super {p0, p1}, Lq;->e(Landroid/os/Bundle;)V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Lnec;->ai:Lndw;

    .line 5
    .line 6
    if-nez v0, :cond_0

    .line 7
    .line 8
    if-eqz p1, :cond_0

    .line 9
    .line 10
    invoke-static {p0, p1}, Lndw;->a(Lndv;Landroid/os/Bundle;)Lndw;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    iput-object v0, p0, Lnec;->ai:Lndw;

    .line 15
    .line 16
    :cond_0
    if-eqz v0, :cond_1

    .line 17
    .line 18
    invoke-virtual {v0, p0}, Lndw;->c(Lndv;)V

    .line 19
    .line 20
    .line 21
    :cond_1
    return-void
.end method

.method public final h(Landroid/os/Bundle;)V
    .locals 0

    .line 1
    invoke-super {p0, p1}, Lq;->h(Landroid/os/Bundle;)V

    .line 2
    .line 3
    .line 4
    iget-object p0, p0, Lnec;->ai:Lndw;

    .line 5
    .line 6
    if-eqz p0, :cond_0

    .line 7
    .line 8
    invoke-virtual {p0, p1}, Lndw;->e(Landroid/os/Bundle;)V

    .line 9
    .line 10
    .line 11
    :cond_0
    return-void
.end method

.method public final hM()V
    .locals 2

    .line 1
    invoke-virtual {p0}, Lac;->D()Laf;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-virtual {v0}, Laf;->isFinishing()Z

    .line 8
    .line 9
    .line 10
    move-result v1

    .line 11
    if-nez v1, :cond_0

    .line 12
    .line 13
    invoke-virtual {v0}, Laf;->isDestroyed()Z

    .line 14
    .line 15
    .line 16
    move-result v1

    .line 17
    if-nez v1, :cond_0

    .line 18
    .line 19
    invoke-virtual {v0}, Laf;->fw()Laz;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    new-instance v1, Lc;

    .line 24
    .line 25
    invoke-direct {v1, v0}, Lc;-><init>(Laz;)V

    .line 26
    .line 27
    .line 28
    invoke-virtual {v1, p0}, Lbj;->i(Lac;)V

    .line 29
    .line 30
    .line 31
    invoke-virtual {v1}, Lbj;->c()V

    .line 32
    .line 33
    .line 34
    const/4 v1, 0x0

    .line 35
    invoke-virtual {p0, v0, v1}, Lq;->o(Laz;Ljava/lang/String;)V

    .line 36
    .line 37
    .line 38
    :cond_0
    return-void
.end method

.method public final onCancel(Landroid/content/DialogInterface;)V
    .locals 1

    .line 1
    iget-object p1, p0, Lnec;->ai:Lndw;

    .line 2
    .line 3
    if-eqz p1, :cond_0

    .line 4
    .line 5
    iget-object v0, p0, Lnec;->aj:Lndq;

    .line 6
    .line 7
    iget-object p0, p0, Lq;->e:Landroid/app/Dialog;

    .line 8
    .line 9
    invoke-virtual {p1, v0, p0}, Lndw;->b(Lndq;Landroid/app/Dialog;)V

    .line 10
    .line 11
    .line 12
    :cond_0
    return-void
.end method

.method public final onDismiss(Landroid/content/DialogInterface;)V
    .locals 3

    .line 1
    iget-object v0, p0, Lnec;->ai:Lndw;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object v1, p0, Lnec;->aj:Lndq;

    .line 6
    .line 7
    iget-object v2, p0, Lq;->e:Landroid/app/Dialog;

    .line 8
    .line 9
    invoke-virtual {v0, v1, v2}, Lndw;->d(Lndq;Landroid/app/Dialog;)V

    .line 10
    .line 11
    .line 12
    :cond_0
    invoke-super {p0, p1}, Lq;->onDismiss(Landroid/content/DialogInterface;)V

    .line 13
    .line 14
    .line 15
    return-void
.end method
