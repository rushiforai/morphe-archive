.class public Lak;
.super Lah;
.source "PG"


# instance fields
.field public final b:Landroid/app/Activity;

.field public final c:Landroid/content/Context;

.field public final d:Landroid/os/Handler;

.field public final e:Laz;


# direct methods
.method public constructor <init>(Landroid/app/Activity;Landroid/content/Context;Landroid/os/Handler;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Lah;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lak;->b:Landroid/app/Activity;

    .line 5
    .line 6
    iput-object p2, p0, Lak;->c:Landroid/content/Context;

    .line 7
    .line 8
    iput-object p3, p0, Lak;->d:Landroid/os/Handler;

    .line 9
    .line 10
    new-instance p1, Laz;

    .line 11
    .line 12
    invoke-direct {p1}, Laz;-><init>()V

    .line 13
    .line 14
    .line 15
    iput-object p1, p0, Lak;->e:Laz;

    .line 16
    .line 17
    return-void
.end method


# virtual methods
.method public a(I)Landroid/view/View;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public b()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public e()V
    .locals 0

    .line 1
    return-void
.end method

.method public final h(Landroid/content/Intent;ILandroid/os/Bundle;)V
    .locals 1

    .line 1
    const-string v0, "intent"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const/4 v0, -0x1

    .line 7
    if-ne p2, v0, :cond_0

    .line 8
    .line 9
    iget-object p0, p0, Lak;->c:Landroid/content/Context;

    .line 10
    .line 11
    invoke-virtual {p0, p1, p3}, Landroid/content/Context;->startActivity(Landroid/content/Intent;Landroid/os/Bundle;)V

    .line 12
    .line 13
    .line 14
    return-void

    .line 15
    :cond_0
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 16
    .line 17
    const-string p1, "Starting activity with a requestCode requires a FragmentActivity host"

    .line 18
    .line 19
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 20
    .line 21
    .line 22
    throw p0
.end method
