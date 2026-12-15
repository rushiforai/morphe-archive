.class public Lq;
.super Lac;
.source "PG"

# interfaces
.implements Landroid/content/DialogInterface$OnCancelListener;
.implements Landroid/content/DialogInterface$OnDismissListener;


# instance fields
.field public final a:Landroid/content/DialogInterface$OnDismissListener;

.field private ai:Landroid/os/Handler;

.field private final aj:Ljava/lang/Runnable;

.field private final ak:Landroid/content/DialogInterface$OnCancelListener;

.field private al:Z

.field private am:I

.field private an:Z

.field private final ao:Lcds;

.field private ap:Z

.field private aq:Z

.field private ar:Z

.field public b:I

.field public c:I

.field public d:Z

.field public e:Landroid/app/Dialog;

.field public f:Z


# direct methods
.method public constructor <init>()V
    .locals 2

    .line 51
    invoke-direct {p0}, Lac;-><init>()V

    new-instance v0, Lr;

    const/4 v1, 0x1

    invoke-direct {v0, p0, v1}, Lr;-><init>(Lq;I)V

    iput-object v0, p0, Lq;->aj:Ljava/lang/Runnable;

    new-instance v0, Ln;

    invoke-direct {v0, p0}, Ln;-><init>(Lq;)V

    iput-object v0, p0, Lq;->ak:Landroid/content/DialogInterface$OnCancelListener;

    new-instance v0, Ltoo;

    invoke-direct {v0, p0, v1}, Ltoo;-><init>(Lq;I)V

    iput-object v0, p0, Lq;->a:Landroid/content/DialogInterface$OnDismissListener;

    const/4 v0, 0x0

    iput v0, p0, Lq;->b:I

    iput v0, p0, Lq;->c:I

    iput-boolean v1, p0, Lq;->al:Z

    iput-boolean v1, p0, Lq;->d:Z

    const/4 v1, -0x1

    iput v1, p0, Lq;->am:I

    new-instance v1, Lo;

    invoke-direct {v1, p0}, Lo;-><init>(Lq;)V

    iput-object v1, p0, Lq;->ao:Lcds;

    iput-boolean v0, p0, Lq;->f:Z

    return-void
.end method

.method public constructor <init>([B)V
    .locals 1

    .line 1
    const p1, 0x7f0e07a4

    .line 2
    .line 3
    .line 4
    invoke-direct {p0, p1}, Lac;-><init>(I)V

    .line 5
    .line 6
    .line 7
    new-instance p1, Lr;

    .line 8
    .line 9
    const/4 v0, 0x1

    .line 10
    invoke-direct {p1, p0, v0}, Lr;-><init>(Lq;I)V

    .line 11
    .line 12
    .line 13
    iput-object p1, p0, Lq;->aj:Ljava/lang/Runnable;

    .line 14
    .line 15
    new-instance p1, Ln;

    .line 16
    .line 17
    invoke-direct {p1, p0}, Ln;-><init>(Lq;)V

    .line 18
    .line 19
    .line 20
    iput-object p1, p0, Lq;->ak:Landroid/content/DialogInterface$OnCancelListener;

    .line 21
    .line 22
    new-instance p1, Ltoo;

    .line 23
    .line 24
    invoke-direct {p1, p0, v0}, Ltoo;-><init>(Lq;I)V

    .line 25
    .line 26
    .line 27
    iput-object p1, p0, Lq;->a:Landroid/content/DialogInterface$OnDismissListener;

    .line 28
    .line 29
    const/4 p1, 0x0

    .line 30
    iput p1, p0, Lq;->b:I

    .line 31
    .line 32
    iput p1, p0, Lq;->c:I

    .line 33
    .line 34
    iput-boolean v0, p0, Lq;->al:Z

    .line 35
    .line 36
    iput-boolean v0, p0, Lq;->d:Z

    .line 37
    .line 38
    const/4 v0, -0x1

    .line 39
    iput v0, p0, Lq;->am:I

    .line 40
    .line 41
    new-instance v0, Lo;

    .line 42
    .line 43
    invoke-direct {v0, p0}, Lo;-><init>(Lq;)V

    .line 44
    .line 45
    .line 46
    iput-object v0, p0, Lq;->ao:Lcds;

    .line 47
    .line 48
    iput-boolean p1, p0, Lq;->f:Z

    .line 49
    .line 50
    return-void
.end method


# virtual methods
.method public a(Landroid/os/Bundle;)Landroid/app/Dialog;
    .locals 1

    .line 1
    const/4 p1, 0x3

    .line 2
    invoke-static {p1}, Laz;->Z(I)Z

    .line 3
    .line 4
    .line 5
    move-result p1

    .line 6
    if-eqz p1, :cond_0

    .line 7
    .line 8
    invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 9
    .line 10
    .line 11
    :cond_0
    new-instance p1, Lmt;

    .line 12
    .line 13
    invoke-virtual {p0}, Lac;->x()Landroid/content/Context;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    iget p0, p0, Lq;->c:I

    .line 18
    .line 19
    invoke-direct {p1, v0, p0}, Lmt;-><init>(Landroid/content/Context;I)V

    .line 20
    .line 21
    .line 22
    return-object p1
.end method

.method public final d(Landroid/content/Context;)V
    .locals 1

    .line 1
    invoke-super {p0, p1}, Lac;->d(Landroid/content/Context;)V

    .line 2
    .line 3
    .line 4
    iget-object p1, p0, Lac;->ab:Lcdr;

    .line 5
    .line 6
    iget-object v0, p0, Lq;->ao:Lcds;

    .line 7
    .line 8
    invoke-virtual {p1, v0}, Lcdo;->g(Lcds;)V

    .line 9
    .line 10
    .line 11
    iget-boolean p1, p0, Lq;->ar:Z

    .line 12
    .line 13
    if-nez p1, :cond_0

    .line 14
    .line 15
    const/4 p1, 0x0

    .line 16
    iput-boolean p1, p0, Lq;->aq:Z

    .line 17
    .line 18
    :cond_0
    return-void
.end method

.method public dismiss()V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    invoke-virtual {p0, v0, v0}, Lq;->p(ZZ)V

    .line 3
    .line 4
    .line 5
    return-void
.end method

.method public final dismissAllowingStateLoss()V
    .locals 2

    .line 1
    const/4 v0, 0x1

    .line 2
    const/4 v1, 0x0

    .line 3
    invoke-virtual {p0, v0, v1}, Lq;->p(ZZ)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public e(Landroid/os/Bundle;)V
    .locals 3

    .line 1
    invoke-super {p0, p1}, Lac;->e(Landroid/os/Bundle;)V

    .line 2
    .line 3
    .line 4
    new-instance v0, Landroid/os/Handler;

    .line 5
    .line 6
    invoke-direct {v0}, Landroid/os/Handler;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lq;->ai:Landroid/os/Handler;

    .line 10
    .line 11
    iget v0, p0, Lq;->H:I

    .line 12
    .line 13
    const/4 v1, 0x1

    .line 14
    const/4 v2, 0x0

    .line 15
    if-nez v0, :cond_0

    .line 16
    .line 17
    move v0, v1

    .line 18
    goto :goto_0

    .line 19
    :cond_0
    move v0, v2

    .line 20
    :goto_0
    iput-boolean v0, p0, Lq;->d:Z

    .line 21
    .line 22
    if-eqz p1, :cond_1

    .line 23
    .line 24
    const-string v0, "android:style"

    .line 25
    .line 26
    invoke-virtual {p1, v0, v2}, Landroid/os/Bundle;->getInt(Ljava/lang/String;I)I

    .line 27
    .line 28
    .line 29
    move-result v0

    .line 30
    iput v0, p0, Lq;->b:I

    .line 31
    .line 32
    const-string v0, "android:theme"

    .line 33
    .line 34
    invoke-virtual {p1, v0, v2}, Landroid/os/Bundle;->getInt(Ljava/lang/String;I)I

    .line 35
    .line 36
    .line 37
    move-result v0

    .line 38
    iput v0, p0, Lq;->c:I

    .line 39
    .line 40
    const-string v0, "android:cancelable"

    .line 41
    .line 42
    invoke-virtual {p1, v0, v1}, Landroid/os/Bundle;->getBoolean(Ljava/lang/String;Z)Z

    .line 43
    .line 44
    .line 45
    move-result v0

    .line 46
    iput-boolean v0, p0, Lq;->al:Z

    .line 47
    .line 48
    iget-boolean v0, p0, Lq;->d:Z

    .line 49
    .line 50
    const-string v1, "android:showsDialog"

    .line 51
    .line 52
    invoke-virtual {p1, v1, v0}, Landroid/os/Bundle;->getBoolean(Ljava/lang/String;Z)Z

    .line 53
    .line 54
    .line 55
    move-result v0

    .line 56
    iput-boolean v0, p0, Lq;->d:Z

    .line 57
    .line 58
    const-string v0, "android:backStackId"

    .line 59
    .line 60
    const/4 v1, -0x1

    .line 61
    invoke-virtual {p1, v0, v1}, Landroid/os/Bundle;->getInt(Ljava/lang/String;I)I

    .line 62
    .line 63
    .line 64
    move-result p1

    .line 65
    iput p1, p0, Lq;->am:I

    .line 66
    .line 67
    :cond_1
    return-void
.end method

.method public f()V
    .locals 2

    .line 1
    invoke-super {p0}, Lac;->f()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Lq;->e:Landroid/app/Dialog;

    .line 5
    .line 6
    if-eqz v0, :cond_1

    .line 7
    .line 8
    const/4 v1, 0x1

    .line 9
    iput-boolean v1, p0, Lq;->ap:Z

    .line 10
    .line 11
    const/4 v1, 0x0

    .line 12
    invoke-virtual {v0, v1}, Landroid/app/Dialog;->setOnDismissListener(Landroid/content/DialogInterface$OnDismissListener;)V

    .line 13
    .line 14
    .line 15
    iget-object v0, p0, Lq;->e:Landroid/app/Dialog;

    .line 16
    .line 17
    invoke-virtual {v0}, Landroid/app/Dialog;->dismiss()V

    .line 18
    .line 19
    .line 20
    iget-boolean v0, p0, Lq;->aq:Z

    .line 21
    .line 22
    if-nez v0, :cond_0

    .line 23
    .line 24
    iget-object v0, p0, Lq;->e:Landroid/app/Dialog;

    .line 25
    .line 26
    invoke-virtual {p0, v0}, Lq;->onDismiss(Landroid/content/DialogInterface;)V

    .line 27
    .line 28
    .line 29
    :cond_0
    iput-object v1, p0, Lq;->e:Landroid/app/Dialog;

    .line 30
    .line 31
    const/4 v0, 0x0

    .line 32
    iput-boolean v0, p0, Lq;->f:Z

    .line 33
    .line 34
    :cond_1
    return-void
.end method

.method public final g()V
    .locals 1

    .line 1
    invoke-super {p0}, Lac;->g()V

    .line 2
    .line 3
    .line 4
    iget-boolean v0, p0, Lq;->ar:Z

    .line 5
    .line 6
    if-nez v0, :cond_0

    .line 7
    .line 8
    iget-boolean v0, p0, Lq;->aq:Z

    .line 9
    .line 10
    if-nez v0, :cond_0

    .line 11
    .line 12
    const/4 v0, 0x1

    .line 13
    iput-boolean v0, p0, Lq;->aq:Z

    .line 14
    .line 15
    :cond_0
    iget-object v0, p0, Lac;->ab:Lcdr;

    .line 16
    .line 17
    iget-object p0, p0, Lq;->ao:Lcds;

    .line 18
    .line 19
    invoke-virtual {v0, p0}, Lcdo;->h(Lcds;)V

    .line 20
    .line 21
    .line 22
    return-void
.end method

.method public final getDialog()Landroid/app/Dialog;
    .locals 0

    .line 1
    iget-object p0, p0, Lq;->e:Landroid/app/Dialog;

    .line 2
    .line 3
    return-object p0
.end method

.method public final getShowsDialog()Z
    .locals 0

    .line 1
    iget-boolean p0, p0, Lq;->d:Z

    .line 2
    .line 3
    return p0
.end method

.method public h(Landroid/os/Bundle;)V
    .locals 3

    .line 1
    iget-object v0, p0, Lq;->e:Landroid/app/Dialog;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    invoke-virtual {v0}, Landroid/app/Dialog;->onSaveInstanceState()Landroid/os/Bundle;

    .line 7
    .line 8
    .line 9
    move-result-object v0

    .line 10
    const-string v2, "android:dialogShowing"

    .line 11
    .line 12
    invoke-virtual {v0, v2, v1}, Landroid/os/Bundle;->putBoolean(Ljava/lang/String;Z)V

    .line 13
    .line 14
    .line 15
    const-string v2, "android:savedDialogState"

    .line 16
    .line 17
    invoke-virtual {p1, v2, v0}, Landroid/os/Bundle;->putBundle(Ljava/lang/String;Landroid/os/Bundle;)V

    .line 18
    .line 19
    .line 20
    :cond_0
    iget v0, p0, Lq;->b:I

    .line 21
    .line 22
    if-eqz v0, :cond_1

    .line 23
    .line 24
    const-string v2, "android:style"

    .line 25
    .line 26
    invoke-virtual {p1, v2, v0}, Landroid/os/Bundle;->putInt(Ljava/lang/String;I)V

    .line 27
    .line 28
    .line 29
    :cond_1
    iget v0, p0, Lq;->c:I

    .line 30
    .line 31
    if-eqz v0, :cond_2

    .line 32
    .line 33
    const-string v2, "android:theme"

    .line 34
    .line 35
    invoke-virtual {p1, v2, v0}, Landroid/os/Bundle;->putInt(Ljava/lang/String;I)V

    .line 36
    .line 37
    .line 38
    :cond_2
    iget-boolean v0, p0, Lq;->al:Z

    .line 39
    .line 40
    if-nez v0, :cond_3

    .line 41
    .line 42
    const-string v0, "android:cancelable"

    .line 43
    .line 44
    invoke-virtual {p1, v0, v1}, Landroid/os/Bundle;->putBoolean(Ljava/lang/String;Z)V

    .line 45
    .line 46
    .line 47
    :cond_3
    iget-boolean v0, p0, Lq;->d:Z

    .line 48
    .line 49
    if-nez v0, :cond_4

    .line 50
    .line 51
    const-string v0, "android:showsDialog"

    .line 52
    .line 53
    invoke-virtual {p1, v0, v1}, Landroid/os/Bundle;->putBoolean(Ljava/lang/String;Z)V

    .line 54
    .line 55
    .line 56
    :cond_4
    iget p0, p0, Lq;->am:I

    .line 57
    .line 58
    const/4 v0, -0x1

    .line 59
    if-eq p0, v0, :cond_5

    .line 60
    .line 61
    const-string v0, "android:backStackId"

    .line 62
    .line 63
    invoke-virtual {p1, v0, p0}, Landroid/os/Bundle;->putInt(Ljava/lang/String;I)V

    .line 64
    .line 65
    .line 66
    :cond_5
    return-void
.end method

.method public final hx()Lah;
    .locals 2

    .line 1
    new-instance v0, Lx;

    .line 2
    .line 3
    invoke-direct {v0, p0}, Lx;-><init>(Lac;)V

    .line 4
    .line 5
    .line 6
    new-instance v1, Lp;

    .line 7
    .line 8
    invoke-direct {v1, p0, v0}, Lp;-><init>(Lq;Lah;)V

    .line 9
    .line 10
    .line 11
    return-object v1
.end method

.method public final hy(Landroid/os/Bundle;)Landroid/view/LayoutInflater;
    .locals 5

    .line 1
    invoke-virtual {p0}, Lac;->au()Landroid/view/LayoutInflater;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    iget-boolean v1, p0, Lq;->d:Z

    .line 6
    .line 7
    const/4 v2, 0x2

    .line 8
    if-eqz v1, :cond_4

    .line 9
    .line 10
    iget-boolean v1, p0, Lq;->an:Z

    .line 11
    .line 12
    if-nez v1, :cond_4

    .line 13
    .line 14
    iget-boolean v1, p0, Lq;->f:Z

    .line 15
    .line 16
    if-nez v1, :cond_2

    .line 17
    .line 18
    const/4 v1, 0x0

    .line 19
    const/4 v3, 0x1

    .line 20
    :try_start_0
    iput-boolean v3, p0, Lq;->an:Z

    .line 21
    .line 22
    invoke-virtual {p0, p1}, Lq;->a(Landroid/os/Bundle;)Landroid/app/Dialog;

    .line 23
    .line 24
    .line 25
    move-result-object p1

    .line 26
    iput-object p1, p0, Lq;->e:Landroid/app/Dialog;

    .line 27
    .line 28
    iget-boolean v4, p0, Lq;->d:Z

    .line 29
    .line 30
    if-eqz v4, :cond_1

    .line 31
    .line 32
    iget v4, p0, Lq;->b:I

    .line 33
    .line 34
    invoke-virtual {p0, p1, v4}, Lq;->m(Landroid/app/Dialog;I)V

    .line 35
    .line 36
    .line 37
    invoke-virtual {p0}, Lac;->w()Landroid/content/Context;

    .line 38
    .line 39
    .line 40
    move-result-object p1

    .line 41
    instance-of v4, p1, Landroid/app/Activity;

    .line 42
    .line 43
    if-eqz v4, :cond_0

    .line 44
    .line 45
    iget-object v4, p0, Lq;->e:Landroid/app/Dialog;

    .line 46
    .line 47
    check-cast p1, Landroid/app/Activity;

    .line 48
    .line 49
    invoke-virtual {v4, p1}, Landroid/app/Dialog;->setOwnerActivity(Landroid/app/Activity;)V

    .line 50
    .line 51
    .line 52
    :cond_0
    iget-object p1, p0, Lq;->e:Landroid/app/Dialog;

    .line 53
    .line 54
    iget-boolean v4, p0, Lq;->al:Z

    .line 55
    .line 56
    invoke-virtual {p1, v4}, Landroid/app/Dialog;->setCancelable(Z)V

    .line 57
    .line 58
    .line 59
    iget-object p1, p0, Lq;->e:Landroid/app/Dialog;

    .line 60
    .line 61
    iget-object v4, p0, Lq;->ak:Landroid/content/DialogInterface$OnCancelListener;

    .line 62
    .line 63
    invoke-virtual {p1, v4}, Landroid/app/Dialog;->setOnCancelListener(Landroid/content/DialogInterface$OnCancelListener;)V

    .line 64
    .line 65
    .line 66
    iget-object p1, p0, Lq;->e:Landroid/app/Dialog;

    .line 67
    .line 68
    iget-object v4, p0, Lq;->a:Landroid/content/DialogInterface$OnDismissListener;

    .line 69
    .line 70
    invoke-virtual {p1, v4}, Landroid/app/Dialog;->setOnDismissListener(Landroid/content/DialogInterface$OnDismissListener;)V

    .line 71
    .line 72
    .line 73
    iput-boolean v3, p0, Lq;->f:Z

    .line 74
    .line 75
    goto :goto_0

    .line 76
    :cond_1
    const/4 p1, 0x0

    .line 77
    iput-object p1, p0, Lq;->e:Landroid/app/Dialog;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 78
    .line 79
    :goto_0
    iput-boolean v1, p0, Lq;->an:Z

    .line 80
    .line 81
    goto :goto_1

    .line 82
    :catchall_0
    move-exception p1

    .line 83
    iput-boolean v1, p0, Lq;->an:Z

    .line 84
    .line 85
    throw p1

    .line 86
    :cond_2
    :goto_1
    invoke-static {v2}, Laz;->Z(I)Z

    .line 87
    .line 88
    .line 89
    move-result p1

    .line 90
    if-eqz p1, :cond_3

    .line 91
    .line 92
    invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 93
    .line 94
    .line 95
    :cond_3
    iget-object p0, p0, Lq;->e:Landroid/app/Dialog;

    .line 96
    .line 97
    if-eqz p0, :cond_5

    .line 98
    .line 99
    invoke-virtual {p0}, Landroid/app/Dialog;->getContext()Landroid/content/Context;

    .line 100
    .line 101
    .line 102
    move-result-object p0

    .line 103
    invoke-virtual {v0, p0}, Landroid/view/LayoutInflater;->cloneInContext(Landroid/content/Context;)Landroid/view/LayoutInflater;

    .line 104
    .line 105
    .line 106
    move-result-object v0

    .line 107
    goto :goto_2

    .line 108
    :cond_4
    invoke-static {v2}, Laz;->Z(I)Z

    .line 109
    .line 110
    .line 111
    move-result p1

    .line 112
    if-eqz p1, :cond_5

    .line 113
    .line 114
    invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 115
    .line 116
    .line 117
    :cond_5
    :goto_2
    return-object v0
.end method

.method public i()V
    .locals 2

    .line 1
    invoke-super {p0}, Lac;->i()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Lq;->e:Landroid/app/Dialog;

    .line 5
    .line 6
    if-eqz v0, :cond_0

    .line 7
    .line 8
    const/4 v1, 0x0

    .line 9
    iput-boolean v1, p0, Lq;->ap:Z

    .line 10
    .line 11
    invoke-virtual {v0}, Landroid/app/Dialog;->show()V

    .line 12
    .line 13
    .line 14
    iget-object v0, p0, Lq;->e:Landroid/app/Dialog;

    .line 15
    .line 16
    invoke-virtual {v0}, Landroid/app/Dialog;->getWindow()Landroid/view/Window;

    .line 17
    .line 18
    .line 19
    move-result-object v0

    .line 20
    invoke-virtual {v0}, Landroid/view/Window;->getDecorView()Landroid/view/View;

    .line 21
    .line 22
    .line 23
    move-result-object v0

    .line 24
    invoke-static {v0, p0}, Lbos;->g(Landroid/view/View;Lcdh;)V

    .line 25
    .line 26
    .line 27
    invoke-static {v0, p0}, Lbos;->f(Landroid/view/View;Lceo;)V

    .line 28
    .line 29
    .line 30
    invoke-static {v0, p0}, Lbqh;->j(Landroid/view/View;Lckr;)V

    .line 31
    .line 32
    .line 33
    :cond_0
    return-void
.end method

.method public final j()V
    .locals 0

    .line 1
    invoke-super {p0}, Lac;->j()V

    .line 2
    .line 3
    .line 4
    iget-object p0, p0, Lq;->e:Landroid/app/Dialog;

    .line 5
    .line 6
    if-eqz p0, :cond_0

    .line 7
    .line 8
    invoke-virtual {p0}, Landroid/app/Dialog;->hide()V

    .line 9
    .line 10
    .line 11
    :cond_0
    return-void
.end method

.method public final k(Landroid/os/Bundle;)V
    .locals 1

    .line 1
    invoke-super {p0, p1}, Lac;->k(Landroid/os/Bundle;)V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Lq;->e:Landroid/app/Dialog;

    .line 5
    .line 6
    if-eqz v0, :cond_0

    .line 7
    .line 8
    if-eqz p1, :cond_0

    .line 9
    .line 10
    const-string v0, "android:savedDialogState"

    .line 11
    .line 12
    invoke-virtual {p1, v0}, Landroid/os/Bundle;->getBundle(Ljava/lang/String;)Landroid/os/Bundle;

    .line 13
    .line 14
    .line 15
    move-result-object p1

    .line 16
    if-eqz p1, :cond_0

    .line 17
    .line 18
    iget-object p0, p0, Lq;->e:Landroid/app/Dialog;

    .line 19
    .line 20
    invoke-virtual {p0, p1}, Landroid/app/Dialog;->onRestoreInstanceState(Landroid/os/Bundle;)V

    .line 21
    .line 22
    .line 23
    :cond_0
    return-void
.end method

.method public final l(Landroid/view/LayoutInflater;Landroid/view/ViewGroup;Landroid/os/Bundle;)V
    .locals 0

    .line 1
    invoke-super {p0, p1, p2, p3}, Lac;->l(Landroid/view/LayoutInflater;Landroid/view/ViewGroup;Landroid/os/Bundle;)V

    .line 2
    .line 3
    .line 4
    iget-object p1, p0, Lq;->R:Landroid/view/View;

    .line 5
    .line 6
    if-nez p1, :cond_0

    .line 7
    .line 8
    iget-object p1, p0, Lq;->e:Landroid/app/Dialog;

    .line 9
    .line 10
    if-eqz p1, :cond_0

    .line 11
    .line 12
    if-eqz p3, :cond_0

    .line 13
    .line 14
    const-string p1, "android:savedDialogState"

    .line 15
    .line 16
    invoke-virtual {p3, p1}, Landroid/os/Bundle;->getBundle(Ljava/lang/String;)Landroid/os/Bundle;

    .line 17
    .line 18
    .line 19
    move-result-object p1

    .line 20
    if-eqz p1, :cond_0

    .line 21
    .line 22
    iget-object p0, p0, Lq;->e:Landroid/app/Dialog;

    .line 23
    .line 24
    invoke-virtual {p0, p1}, Landroid/app/Dialog;->onRestoreInstanceState(Landroid/os/Bundle;)V

    .line 25
    .line 26
    .line 27
    :cond_0
    return-void
.end method

.method public m(Landroid/app/Dialog;I)V
    .locals 1

    .line 1
    const/4 p0, 0x1

    .line 2
    if-eq p2, p0, :cond_0

    .line 3
    .line 4
    const/4 v0, 0x2

    .line 5
    if-eq p2, v0, :cond_0

    .line 6
    .line 7
    const/4 v0, 0x3

    .line 8
    if-ne p2, v0, :cond_1

    .line 9
    .line 10
    invoke-virtual {p1}, Landroid/app/Dialog;->getWindow()Landroid/view/Window;

    .line 11
    .line 12
    .line 13
    move-result-object p2

    .line 14
    if-eqz p2, :cond_0

    .line 15
    .line 16
    const/16 v0, 0x18

    .line 17
    .line 18
    invoke-virtual {p2, v0}, Landroid/view/Window;->addFlags(I)V

    .line 19
    .line 20
    .line 21
    :cond_0
    invoke-virtual {p1, p0}, Landroid/app/Dialog;->requestWindowFeature(I)Z

    .line 22
    .line 23
    .line 24
    :cond_1
    return-void
.end method

.method public final n(Laz;Ljava/lang/String;)V
    .locals 3

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-boolean v0, p0, Lq;->aq:Z

    .line 3
    .line 4
    const/4 v1, 0x1

    .line 5
    iput-boolean v1, p0, Lq;->ar:Z

    .line 6
    .line 7
    new-instance v2, Lc;

    .line 8
    .line 9
    invoke-direct {v2, p1}, Lc;-><init>(Laz;)V

    .line 10
    .line 11
    .line 12
    invoke-virtual {v2}, Lbj;->n()V

    .line 13
    .line 14
    .line 15
    invoke-virtual {v2, v0, p0, p2, v1}, Lbj;->e(ILac;Ljava/lang/String;I)V

    .line 16
    .line 17
    .line 18
    invoke-virtual {v2, v0, v1}, Lc;->h(ZZ)V

    .line 19
    .line 20
    .line 21
    return-void
.end method

.method public final o(Laz;Ljava/lang/String;)V
    .locals 3

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-boolean v0, p0, Lq;->aq:Z

    .line 3
    .line 4
    const/4 v1, 0x1

    .line 5
    iput-boolean v1, p0, Lq;->ar:Z

    .line 6
    .line 7
    new-instance v2, Lc;

    .line 8
    .line 9
    invoke-direct {v2, p1}, Lc;-><init>(Laz;)V

    .line 10
    .line 11
    .line 12
    invoke-virtual {v2}, Lbj;->n()V

    .line 13
    .line 14
    .line 15
    invoke-virtual {v2, v0, p0, p2, v1}, Lbj;->e(ILac;Ljava/lang/String;I)V

    .line 16
    .line 17
    .line 18
    invoke-virtual {v2}, Lbj;->c()V

    .line 19
    .line 20
    .line 21
    return-void
.end method

.method public onCancel(Landroid/content/DialogInterface;)V
    .locals 0

    .line 1
    return-void
.end method

.method public onDismiss(Landroid/content/DialogInterface;)V
    .locals 0

    .line 1
    iget-boolean p1, p0, Lq;->ap:Z

    .line 2
    .line 3
    if-nez p1, :cond_1

    .line 4
    .line 5
    const/4 p1, 0x3

    .line 6
    invoke-static {p1}, Laz;->Z(I)Z

    .line 7
    .line 8
    .line 9
    move-result p1

    .line 10
    if-eqz p1, :cond_0

    .line 11
    .line 12
    invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 13
    .line 14
    .line 15
    :cond_0
    const/4 p1, 0x1

    .line 16
    invoke-virtual {p0, p1, p1}, Lq;->p(ZZ)V

    .line 17
    .line 18
    .line 19
    :cond_1
    return-void
.end method

.method public final p(ZZ)V
    .locals 4

    .line 1
    iget-boolean v0, p0, Lq;->aq:Z

    .line 2
    .line 3
    if-nez v0, :cond_5

    .line 4
    .line 5
    const/4 v0, 0x1

    .line 6
    iput-boolean v0, p0, Lq;->aq:Z

    .line 7
    .line 8
    const/4 v1, 0x0

    .line 9
    iput-boolean v1, p0, Lq;->ar:Z

    .line 10
    .line 11
    iget-object v2, p0, Lq;->e:Landroid/app/Dialog;

    .line 12
    .line 13
    if-eqz v2, :cond_1

    .line 14
    .line 15
    const/4 v3, 0x0

    .line 16
    invoke-virtual {v2, v3}, Landroid/app/Dialog;->setOnDismissListener(Landroid/content/DialogInterface$OnDismissListener;)V

    .line 17
    .line 18
    .line 19
    iget-object v2, p0, Lq;->e:Landroid/app/Dialog;

    .line 20
    .line 21
    invoke-virtual {v2}, Landroid/app/Dialog;->dismiss()V

    .line 22
    .line 23
    .line 24
    if-nez p2, :cond_1

    .line 25
    .line 26
    invoke-static {}, Landroid/os/Looper;->myLooper()Landroid/os/Looper;

    .line 27
    .line 28
    .line 29
    move-result-object p2

    .line 30
    iget-object v2, p0, Lq;->ai:Landroid/os/Handler;

    .line 31
    .line 32
    invoke-virtual {v2}, Landroid/os/Handler;->getLooper()Landroid/os/Looper;

    .line 33
    .line 34
    .line 35
    move-result-object v2

    .line 36
    if-ne p2, v2, :cond_0

    .line 37
    .line 38
    iget-object p2, p0, Lq;->e:Landroid/app/Dialog;

    .line 39
    .line 40
    invoke-virtual {p0, p2}, Lq;->onDismiss(Landroid/content/DialogInterface;)V

    .line 41
    .line 42
    .line 43
    goto :goto_0

    .line 44
    :cond_0
    iget-object p2, p0, Lq;->ai:Landroid/os/Handler;

    .line 45
    .line 46
    iget-object v2, p0, Lq;->aj:Ljava/lang/Runnable;

    .line 47
    .line 48
    invoke-virtual {p2, v2}, Landroid/os/Handler;->post(Ljava/lang/Runnable;)Z

    .line 49
    .line 50
    .line 51
    :cond_1
    :goto_0
    iput-boolean v0, p0, Lq;->ap:Z

    .line 52
    .line 53
    iget p2, p0, Lq;->am:I

    .line 54
    .line 55
    if-ltz p2, :cond_3

    .line 56
    .line 57
    invoke-virtual {p0}, Lac;->G()Laz;

    .line 58
    .line 59
    .line 60
    move-result-object p2

    .line 61
    iget v0, p0, Lq;->am:I

    .line 62
    .line 63
    if-ltz v0, :cond_2

    .line 64
    .line 65
    new-instance v1, Lax;

    .line 66
    .line 67
    invoke-direct {v1, p2, v0}, Lax;-><init>(Laz;I)V

    .line 68
    .line 69
    .line 70
    invoke-virtual {p2, v1, p1}, Laz;->I(Law;Z)V

    .line 71
    .line 72
    .line 73
    const/4 p1, -0x1

    .line 74
    iput p1, p0, Lq;->am:I

    .line 75
    .line 76
    goto :goto_1

    .line 77
    :cond_2
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 78
    .line 79
    const-string p1, "Bad id: "

    .line 80
    .line 81
    invoke-static {v0, p1}, La;->cd(ILjava/lang/String;)Ljava/lang/String;

    .line 82
    .line 83
    .line 84
    move-result-object p1

    .line 85
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 86
    .line 87
    .line 88
    throw p0

    .line 89
    :cond_3
    invoke-virtual {p0}, Lac;->G()Laz;

    .line 90
    .line 91
    .line 92
    move-result-object p2

    .line 93
    new-instance v2, Lc;

    .line 94
    .line 95
    invoke-direct {v2, p2}, Lc;-><init>(Laz;)V

    .line 96
    .line 97
    .line 98
    invoke-virtual {v2}, Lbj;->n()V

    .line 99
    .line 100
    .line 101
    invoke-virtual {v2, p0}, Lbj;->i(Lac;)V

    .line 102
    .line 103
    .line 104
    if-eqz p1, :cond_4

    .line 105
    .line 106
    invoke-virtual {v2, v0, v0}, Lc;->h(ZZ)V

    .line 107
    .line 108
    .line 109
    goto :goto_1

    .line 110
    :cond_4
    invoke-virtual {v2, v1, v0}, Lc;->h(ZZ)V

    .line 111
    .line 112
    .line 113
    :cond_5
    :goto_1
    return-void
.end method

.method public final setShowsDialog(Z)V
    .locals 0

    .line 1
    const/4 p1, 0x0

    .line 2
    iput-boolean p1, p0, Lq;->d:Z

    .line 3
    .line 4
    return-void
.end method
