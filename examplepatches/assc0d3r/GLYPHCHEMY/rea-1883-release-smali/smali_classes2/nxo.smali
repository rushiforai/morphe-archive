.class public final Lnxo;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public a:Z

.field public final b:Ljava/lang/Object;

.field public final c:Ljava/lang/Object;

.field public d:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Landroid/content/Context;Lmus;)V
    .locals 2

    .line 34
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    const/4 v0, 0x1

    iput-boolean v0, p0, Lnxo;->a:Z

    iput-object p1, p0, Lnxo;->c:Ljava/lang/Object;

    new-instance v0, Lmzy;

    invoke-virtual {p1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    move-result-object p1

    const v1, 0x7f0c0006

    invoke-virtual {p1, v1}, Landroid/content/res/Resources;->getInteger(I)I

    move-result p1

    invoke-direct {v0, p2, p1}, Lmzy;-><init>(Lmus;I)V

    iput-object v0, p0, Lnxo;->b:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lqhw;)V
    .locals 0

    .line 33
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    invoke-static {p1}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    move-result-object p1

    iput-object p1, p0, Lnxo;->b:Ljava/lang/Object;

    iput-object p2, p0, Lnxo;->c:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Lj$/time/Duration;Lycf;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    iput-boolean v0, p0, Lnxo;->a:Z

    .line 6
    .line 7
    new-instance v0, Ljuo;

    .line 8
    .line 9
    const/16 v1, 0xe

    .line 10
    .line 11
    invoke-direct {v0, v1}, Ljuo;-><init>(I)V

    .line 12
    .line 13
    .line 14
    iput-object v0, p0, Lnxo;->d:Ljava/lang/Object;

    .line 15
    .line 16
    iput-object p1, p0, Lnxo;->b:Ljava/lang/Object;

    .line 17
    .line 18
    new-instance p1, Lorg;

    .line 19
    .line 20
    new-instance v0, Lnme;

    .line 21
    .line 22
    const/16 v1, 0xc

    .line 23
    .line 24
    invoke-direct {v0, p0, v1}, Lnme;-><init>(Ljava/lang/Object;I)V

    .line 25
    .line 26
    .line 27
    invoke-direct {p1, v0, p2}, Lorg;-><init>(Ljava/lang/Runnable;Lycf;)V

    .line 28
    .line 29
    .line 30
    iput-object p1, p0, Lnxo;->c:Ljava/lang/Object;

    .line 31
    .line 32
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Runnable;)V
    .locals 1

    .line 1
    iget-boolean v0, p0, Lnxo;->a:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iput-object p1, p0, Lnxo;->d:Ljava/lang/Object;

    .line 6
    .line 7
    goto :goto_0

    .line 8
    :cond_0
    invoke-interface {p1}, Ljava/lang/Runnable;->run()V

    .line 9
    .line 10
    .line 11
    :goto_0
    return-void
.end method

.method public final b()V
    .locals 1

    .line 1
    iget-boolean v0, p0, Lnxo;->a:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    const/4 v0, 0x0

    .line 6
    iput-boolean v0, p0, Lnxo;->a:Z

    .line 7
    .line 8
    iget-object p0, p0, Lnxo;->d:Ljava/lang/Object;

    .line 9
    .line 10
    if-eqz p0, :cond_0

    .line 11
    .line 12
    check-cast p0, Lnod;

    .line 13
    .line 14
    invoke-static {p0}, Lnnx;->a(Lnod;)V

    .line 15
    .line 16
    .line 17
    :cond_0
    return-void
.end method

.method public final c()V
    .locals 1

    .line 1
    iget-object v0, p0, Lnxo;->d:Ljava/lang/Object;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    check-cast v0, Landroid/animation/Animator;

    .line 6
    .line 7
    invoke-virtual {v0}, Landroid/animation/Animator;->isRunning()Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    if-eqz v0, :cond_0

    .line 12
    .line 13
    iget-object v0, p0, Lnxo;->d:Ljava/lang/Object;

    .line 14
    .line 15
    check-cast v0, Landroid/animation/Animator;

    .line 16
    .line 17
    invoke-virtual {v0}, Landroid/animation/Animator;->cancel()V

    .line 18
    .line 19
    .line 20
    :cond_0
    iget-object p0, p0, Lnxo;->b:Ljava/lang/Object;

    .line 21
    .line 22
    check-cast p0, Lmzy;

    .line 23
    .line 24
    invoke-virtual {p0}, Lmzy;->a()V

    .line 25
    .line 26
    .line 27
    return-void
.end method

.method public final d(Landroid/view/View;)V
    .locals 4

    .line 1
    invoke-virtual {p1}, Landroid/view/View;->getVisibility()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_3

    .line 6
    .line 7
    iget-boolean v0, p0, Lnxo;->a:Z

    .line 8
    .line 9
    const/4 v1, 0x0

    .line 10
    if-eqz v0, :cond_2

    .line 11
    .line 12
    iget-object v0, p0, Lnxo;->d:Ljava/lang/Object;

    .line 13
    .line 14
    if-nez v0, :cond_0

    .line 15
    .line 16
    iget-object v0, p0, Lnxo;->c:Ljava/lang/Object;

    .line 17
    .line 18
    check-cast v0, Landroid/content/Context;

    .line 19
    .line 20
    const v2, 0x7f02000d

    .line 21
    .line 22
    .line 23
    invoke-static {v0, v2}, Landroid/animation/AnimatorInflater;->loadAnimator(Landroid/content/Context;I)Landroid/animation/Animator;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    check-cast v0, Landroid/animation/ObjectAnimator;

    .line 28
    .line 29
    new-instance v2, Lnaa;

    .line 30
    .line 31
    const-class v3, Ljava/lang/Float;

    .line 32
    .line 33
    invoke-direct {v2, p0, v3}, Lnaa;-><init>(Lnxo;Ljava/lang/Class;)V

    .line 34
    .line 35
    .line 36
    invoke-virtual {v0, v2}, Landroid/animation/ObjectAnimator;->setProperty(Landroid/util/Property;)V

    .line 37
    .line 38
    .line 39
    new-instance v2, Lnab;

    .line 40
    .line 41
    invoke-direct {v2, p0}, Lnab;-><init>(Lnxo;)V

    .line 42
    .line 43
    .line 44
    invoke-virtual {v0, v2}, Landroid/animation/ObjectAnimator;->addListener(Landroid/animation/Animator$AnimatorListener;)V

    .line 45
    .line 46
    .line 47
    iput-object v0, p0, Lnxo;->d:Ljava/lang/Object;

    .line 48
    .line 49
    goto :goto_0

    .line 50
    :cond_0
    check-cast v0, Landroid/animation/Animator;

    .line 51
    .line 52
    invoke-virtual {v0}, Landroid/animation/Animator;->isRunning()Z

    .line 53
    .line 54
    .line 55
    move-result v0

    .line 56
    if-eqz v0, :cond_1

    .line 57
    .line 58
    iget-object v0, p0, Lnxo;->d:Ljava/lang/Object;

    .line 59
    .line 60
    check-cast v0, Landroid/animation/Animator;

    .line 61
    .line 62
    invoke-virtual {v0}, Landroid/animation/Animator;->cancel()V

    .line 63
    .line 64
    .line 65
    :cond_1
    :goto_0
    iget-object v0, p0, Lnxo;->d:Ljava/lang/Object;

    .line 66
    .line 67
    check-cast v0, Landroid/animation/Animator;

    .line 68
    .line 69
    invoke-virtual {v0, p1}, Landroid/animation/Animator;->setTarget(Ljava/lang/Object;)V

    .line 70
    .line 71
    .line 72
    iget-object v0, p0, Lnxo;->d:Ljava/lang/Object;

    .line 73
    .line 74
    invoke-virtual {p1, v1}, Landroid/view/View;->setVisibility(I)V

    .line 75
    .line 76
    .line 77
    iget-object p0, p0, Lnxo;->b:Ljava/lang/Object;

    .line 78
    .line 79
    new-instance v1, Lhdr;

    .line 80
    .line 81
    const/16 v2, 0xf

    .line 82
    .line 83
    invoke-direct {v1, p1, v2}, Lhdr;-><init>(Ljava/lang/Object;I)V

    .line 84
    .line 85
    .line 86
    check-cast p0, Lmzy;

    .line 87
    .line 88
    invoke-virtual {p0, v1}, Lmzy;->b(Lwrm;)V

    .line 89
    .line 90
    .line 91
    check-cast v0, Landroid/animation/Animator;

    .line 92
    .line 93
    invoke-virtual {v0}, Landroid/animation/Animator;->start()V

    .line 94
    .line 95
    .line 96
    goto :goto_1

    .line 97
    :cond_2
    invoke-virtual {p1, v1}, Landroid/view/View;->setVisibility(I)V

    .line 98
    .line 99
    .line 100
    :cond_3
    :goto_1
    return-void
.end method
