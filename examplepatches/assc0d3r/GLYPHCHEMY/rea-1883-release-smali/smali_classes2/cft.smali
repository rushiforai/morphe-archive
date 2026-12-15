.class public final Lcft;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/window/OnBackAnimationCallback;


# instance fields
.field final synthetic a:Lcfu;


# direct methods
.method public constructor <init>(Lcfu;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lcft;->a:Lcfu;

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final onBackCancelled()V
    .locals 5

    .line 1
    iget-object p0, p0, Lcft;->a:Lcfu;

    .line 2
    .line 3
    iget-object v0, p0, Lcfp;->d:Lcsv;

    .line 4
    .line 5
    if-eqz v0, :cond_4

    .line 6
    .line 7
    iget-boolean v1, p0, Lcfp;->c:Z

    .line 8
    .line 9
    const/4 v2, 0x0

    .line 10
    if-nez v1, :cond_0

    .line 11
    .line 12
    invoke-virtual {v0, p0, v2}, Lcsv;->t(Lcfp;Lcfk;)V

    .line 13
    .line 14
    .line 15
    :cond_0
    iget-object v0, v0, Lcsv;->c:Ljava/lang/Object;

    .line 16
    .line 17
    check-cast v0, Lcfq;

    .line 18
    .line 19
    iget-object v1, v0, Lcfq;->e:Lcfp;

    .line 20
    .line 21
    invoke-static {p0, v1}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 22
    .line 23
    .line 24
    move-result v1

    .line 25
    const/4 v3, 0x0

    .line 26
    if-eqz v1, :cond_3

    .line 27
    .line 28
    iget v1, v0, Lcfq;->d:I

    .line 29
    .line 30
    const/4 v4, -0x1

    .line 31
    if-ne v1, v4, :cond_3

    .line 32
    .line 33
    iget-object v1, v0, Lcfq;->c:Lcfm;

    .line 34
    .line 35
    if-nez v1, :cond_1

    .line 36
    .line 37
    invoke-virtual {v0, v4}, Lcfq;->a(I)Lcfm;

    .line 38
    .line 39
    .line 40
    move-result-object v1

    .line 41
    :cond_1
    iput-object v2, v0, Lcfq;->c:Lcfm;

    .line 42
    .line 43
    iput v3, v0, Lcfq;->d:I

    .line 44
    .line 45
    iput-object v2, v0, Lcfq;->e:Lcfp;

    .line 46
    .line 47
    if-eqz v1, :cond_2

    .line 48
    .line 49
    invoke-virtual {v1}, Lcfm;->a()V

    .line 50
    .line 51
    .line 52
    :cond_2
    iget-object v0, v0, Lcfq;->f:Ladjd;

    .line 53
    .line 54
    sget-object v1, Lcfr;->a:Lcfr;

    .line 55
    .line 56
    invoke-virtual {v0, v1}, Ladjd;->e(Ljava/lang/Object;)V

    .line 57
    .line 58
    .line 59
    :cond_3
    iput-boolean v3, p0, Lcfp;->c:Z

    .line 60
    .line 61
    :cond_4
    return-void
.end method

.method public final onBackInvoked()V
    .locals 0

    .line 1
    iget-object p0, p0, Lcft;->a:Lcfu;

    .line 2
    .line 3
    invoke-virtual {p0}, Lcfp;->b()V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final onBackProgressed(Landroid/window/BackEvent;)V
    .locals 2

    .line 1
    const-string v0, "backEvent"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-static {p1}, Lbot;->n(Landroid/window/BackEvent;)Lcfk;

    .line 7
    .line 8
    .line 9
    move-result-object p1

    .line 10
    iget-object p0, p0, Lcft;->a:Lcfu;

    .line 11
    .line 12
    iget-object v0, p0, Lcfp;->d:Lcsv;

    .line 13
    .line 14
    if-eqz v0, :cond_2

    .line 15
    .line 16
    iget-boolean v1, p0, Lcfp;->c:Z

    .line 17
    .line 18
    if-eqz v1, :cond_2

    .line 19
    .line 20
    iget-object v0, v0, Lcsv;->c:Ljava/lang/Object;

    .line 21
    .line 22
    check-cast v0, Lcfq;

    .line 23
    .line 24
    iget-object v1, v0, Lcfq;->e:Lcfp;

    .line 25
    .line 26
    invoke-static {p0, v1}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 27
    .line 28
    .line 29
    move-result p0

    .line 30
    if-eqz p0, :cond_2

    .line 31
    .line 32
    iget p0, v0, Lcfq;->d:I

    .line 33
    .line 34
    const/4 v1, -0x1

    .line 35
    if-ne p0, v1, :cond_2

    .line 36
    .line 37
    iget-object p0, v0, Lcfq;->c:Lcfm;

    .line 38
    .line 39
    if-nez p0, :cond_0

    .line 40
    .line 41
    invoke-virtual {v0, v1}, Lcfq;->a(I)Lcfm;

    .line 42
    .line 43
    .line 44
    move-result-object p0

    .line 45
    :cond_0
    if-eqz p0, :cond_1

    .line 46
    .line 47
    invoke-virtual {p0, p1}, Lcfm;->c(Lcfk;)V

    .line 48
    .line 49
    .line 50
    :cond_1
    iget-object p0, v0, Lcfq;->f:Ladjd;

    .line 51
    .line 52
    new-instance v0, Lcfs;

    .line 53
    .line 54
    invoke-direct {v0, p1}, Lcfs;-><init>(Lcfk;)V

    .line 55
    .line 56
    .line 57
    invoke-virtual {p0, v0}, Ladjd;->e(Ljava/lang/Object;)V

    .line 58
    .line 59
    .line 60
    :cond_2
    return-void
.end method

.method public final onBackStarted(Landroid/window/BackEvent;)V
    .locals 2

    .line 1
    const-string v0, "backEvent"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Lcft;->a:Lcfu;

    .line 7
    .line 8
    invoke-static {p1}, Lbot;->n(Landroid/window/BackEvent;)Lcfk;

    .line 9
    .line 10
    .line 11
    move-result-object p1

    .line 12
    iget-object v0, p0, Lcfp;->d:Lcsv;

    .line 13
    .line 14
    if-eqz v0, :cond_0

    .line 15
    .line 16
    iget-boolean v1, p0, Lcfp;->c:Z

    .line 17
    .line 18
    if-nez v1, :cond_0

    .line 19
    .line 20
    invoke-virtual {v0, p0, p1}, Lcsv;->t(Lcfp;Lcfk;)V

    .line 21
    .line 22
    .line 23
    const/4 p1, 0x1

    .line 24
    iput-boolean p1, p0, Lcfp;->c:Z

    .line 25
    .line 26
    :cond_0
    return-void
.end method
