.class public final Lkpf;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lkpl;
.implements Lpvx;


# static fields
.field private static final a:Lxhg;


# instance fields
.field private b:Landroid/view/View;

.field private c:Landroid/view/View;

.field private d:Lkpk;

.field private e:Ljava/lang/Runnable;

.field private f:Z

.field private final g:Loki;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/universaldictation/ui/viewcontainer/PopupViewContainer"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lkpf;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Loki;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lkpf;->g:Loki;

    .line 5
    .line 6
    return-void
.end method

.method private final k()Landroid/view/View;
    .locals 1

    .line 1
    iget-object p0, p0, Lkpf;->g:Loki;

    .line 2
    .line 3
    invoke-virtual {p0}, Loki;->A()Lpvz;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    sget-object v0, Lqgi;->b:Lqgi;

    .line 8
    .line 9
    invoke-interface {p0, v0}, Lpvz;->a(Lqgi;)Landroid/view/View;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    return-object p0
.end method

.method private final l(Landroid/view/View;Landroid/view/View;)V
    .locals 7

    .line 1
    iget-object p0, p0, Lkpf;->g:Loki;

    .line 2
    .line 3
    invoke-virtual {p0}, Loki;->E()Lqxf;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    const/4 v5, 0x0

    .line 8
    const/4 v6, 0x0

    .line 9
    const/16 v3, 0x26b

    .line 10
    .line 11
    const/4 v4, 0x0

    .line 12
    move-object v1, p1

    .line 13
    move-object v2, p2

    .line 14
    invoke-static/range {v0 .. v6}, Lrfl;->i(Lqxf;Landroid/view/View;Landroid/view/View;IIILandroid/animation/Animator;)V

    .line 15
    .line 16
    .line 17
    return-void
.end method


# virtual methods
.method public final synthetic a(Lqge;Lqgi;Landroid/view/View;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic d(Lqgi;Landroid/view/View;Landroid/view/View;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic e(Lqgi;Landroid/view/View;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic f(Lqgi;Landroid/view/View;Z)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic g(Lqgi;Landroid/view/View;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic gw(Lqge;Lqgi;Landroid/view/View;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final gx(Lqge;Lqgi;Landroid/view/View;)V
    .locals 2

    .line 1
    iget-object p1, p0, Lkpf;->b:Landroid/view/View;

    .line 2
    .line 3
    if-eqz p1, :cond_0

    .line 4
    .line 5
    invoke-direct {p0}, Lkpf;->k()Landroid/view/View;

    .line 6
    .line 7
    .line 8
    move-result-object p2

    .line 9
    iget-object p3, p0, Lkpf;->c:Landroid/view/View;

    .line 10
    .line 11
    if-eq p2, p3, :cond_0

    .line 12
    .line 13
    iget-object p3, p0, Lkpf;->g:Loki;

    .line 14
    .line 15
    invoke-virtual {p3}, Loki;->E()Lqxf;

    .line 16
    .line 17
    .line 18
    move-result-object p3

    .line 19
    const/4 v0, 0x0

    .line 20
    const/4 v1, 0x1

    .line 21
    invoke-interface {p3, p1, v0, v1}, Lqxf;->l(Landroid/view/View;Landroid/animation/Animator;Z)V

    .line 22
    .line 23
    .line 24
    iput-object p2, p0, Lkpf;->c:Landroid/view/View;

    .line 25
    .line 26
    iget-object p1, p0, Lkpf;->b:Landroid/view/View;

    .line 27
    .line 28
    if-eqz p1, :cond_0

    .line 29
    .line 30
    if-eqz p2, :cond_0

    .line 31
    .line 32
    invoke-direct {p0, p1, p2}, Lkpf;->l(Landroid/view/View;Landroid/view/View;)V

    .line 33
    .line 34
    .line 35
    :cond_0
    return-void
.end method

.method public final h()V
    .locals 5

    .line 1
    iget-object v0, p0, Lkpf;->b:Landroid/view/View;

    .line 2
    .line 3
    iget-object v1, p0, Lkpf;->d:Lkpk;

    .line 4
    .line 5
    if-eqz v0, :cond_2

    .line 6
    .line 7
    if-eqz v1, :cond_2

    .line 8
    .line 9
    iget-boolean v2, p0, Lkpf;->f:Z

    .line 10
    .line 11
    const/4 v3, 0x0

    .line 12
    if-eqz v2, :cond_0

    .line 13
    .line 14
    iget-object v2, p0, Lkpf;->g:Loki;

    .line 15
    .line 16
    invoke-virtual {v2}, Loki;->A()Lpvz;

    .line 17
    .line 18
    .line 19
    move-result-object v2

    .line 20
    sget-object v4, Lqgi;->a:Lqgi;

    .line 21
    .line 22
    check-cast v2, Lpwo;

    .line 23
    .line 24
    invoke-virtual {v2, v3, v4, p0}, Lpwo;->C(Lqge;Lqgi;Lpvx;)V

    .line 25
    .line 26
    .line 27
    const/4 v2, 0x0

    .line 28
    iput-boolean v2, p0, Lkpf;->f:Z

    .line 29
    .line 30
    :cond_0
    iget-object v2, p0, Lkpf;->g:Loki;

    .line 31
    .line 32
    invoke-virtual {v2}, Loki;->E()Lqxf;

    .line 33
    .line 34
    .line 35
    move-result-object v2

    .line 36
    const/4 v4, 0x1

    .line 37
    invoke-interface {v2, v0, v3, v4}, Lqxf;->i(Landroid/view/View;Landroid/animation/Animator;Z)V

    .line 38
    .line 39
    .line 40
    invoke-interface {v1}, Lkpk;->d()V

    .line 41
    .line 42
    .line 43
    iget-object v0, p0, Lkpf;->e:Ljava/lang/Runnable;

    .line 44
    .line 45
    if-eqz v0, :cond_1

    .line 46
    .line 47
    invoke-interface {v0}, Ljava/lang/Runnable;->run()V

    .line 48
    .line 49
    .line 50
    :cond_1
    iput-object v3, p0, Lkpf;->b:Landroid/view/View;

    .line 51
    .line 52
    iput-object v3, p0, Lkpf;->d:Lkpk;

    .line 53
    .line 54
    :cond_2
    return-void
.end method

.method public final i()Z
    .locals 1

    .line 1
    iget-object v0, p0, Lkpf;->b:Landroid/view/View;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object v0, p0, Lkpf;->g:Loki;

    .line 6
    .line 7
    invoke-virtual {v0}, Loki;->E()Lqxf;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    iget-object p0, p0, Lkpf;->b:Landroid/view/View;

    .line 12
    .line 13
    invoke-interface {v0, p0}, Lqxf;->A(Landroid/view/View;)Z

    .line 14
    .line 15
    .line 16
    move-result p0

    .line 17
    if-eqz p0, :cond_0

    .line 18
    .line 19
    const/4 p0, 0x1

    .line 20
    goto :goto_0

    .line 21
    :cond_0
    const/4 p0, 0x0

    .line 22
    :goto_0
    return p0
.end method

.method public final j(Lkpk;Ljava/lang/Runnable;)Z
    .locals 7

    .line 1
    iget-object v0, p0, Lkpf;->d:Lkpk;

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    if-ne v0, p1, :cond_0

    .line 5
    .line 6
    invoke-virtual {p0}, Lkpf;->i()Z

    .line 7
    .line 8
    .line 9
    move-result v0

    .line 10
    if-nez v0, :cond_4

    .line 11
    .line 12
    :cond_0
    invoke-virtual {p0}, Lkpf;->h()V

    .line 13
    .line 14
    .line 15
    invoke-direct {p0}, Lkpf;->k()Landroid/view/View;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    const/4 v2, 0x0

    .line 20
    if-nez v0, :cond_1

    .line 21
    .line 22
    sget-object p1, Lkpf;->a:Lxhg;

    .line 23
    .line 24
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 25
    .line 26
    .line 27
    move-result-object p1

    .line 28
    check-cast p1, Lxhd;

    .line 29
    .line 30
    const/16 p2, 0x37

    .line 31
    .line 32
    const-string v0, "PopupViewContainer.java"

    .line 33
    .line 34
    const-string v1, "com/google/android/apps/inputmethod/libs/universaldictation/ui/viewcontainer/PopupViewContainer"

    .line 35
    .line 36
    const-string v3, "showView"

    .line 37
    .line 38
    invoke-interface {p1, v1, v3, p2, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 39
    .line 40
    .line 41
    move-result-object p1

    .line 42
    check-cast p1, Lxhd;

    .line 43
    .line 44
    const-string p2, "No anchor view [SDG]"

    .line 45
    .line 46
    invoke-interface {p1, p2}, Lxhd;->t(Ljava/lang/String;)V

    .line 47
    .line 48
    .line 49
    const/4 p1, 0x0

    .line 50
    iput-object p1, p0, Lkpf;->b:Landroid/view/View;

    .line 51
    .line 52
    iput-object p1, p0, Lkpf;->d:Lkpk;

    .line 53
    .line 54
    goto :goto_1

    .line 55
    :cond_1
    invoke-interface {p1}, Lkpk;->a()I

    .line 56
    .line 57
    .line 58
    move-result v3

    .line 59
    iget-object v4, p0, Lkpf;->g:Loki;

    .line 60
    .line 61
    invoke-virtual {v4}, Loki;->j()Landroid/content/Context;

    .line 62
    .line 63
    .line 64
    move-result-object v5

    .line 65
    invoke-static {v5}, Lpiq;->F(Landroid/content/Context;)Lpiq;

    .line 66
    .line 67
    .line 68
    invoke-static {}, Laakf;->l()Lpho;

    .line 69
    .line 70
    .line 71
    move-result-object v5

    .line 72
    if-eqz v5, :cond_2

    .line 73
    .line 74
    invoke-interface {v5}, Lpho;->h()Lskw;

    .line 75
    .line 76
    .line 77
    move-result-object v5

    .line 78
    invoke-virtual {v5}, Lskw;->a()I

    .line 79
    .line 80
    .line 81
    move-result v5

    .line 82
    goto :goto_0

    .line 83
    :cond_2
    move v5, v2

    .line 84
    :goto_0
    invoke-virtual {v4}, Loki;->E()Lqxf;

    .line 85
    .line 86
    .line 87
    move-result-object v6

    .line 88
    invoke-interface {v6, v3}, Lqxf;->c(I)Landroid/view/View;

    .line 89
    .line 90
    .line 91
    move-result-object v3

    .line 92
    invoke-virtual {v3, v5}, Landroid/view/View;->setLayoutDirection(I)V

    .line 93
    .line 94
    .line 95
    invoke-virtual {v3, v1}, Landroid/view/View;->setEnabled(Z)V

    .line 96
    .line 97
    .line 98
    invoke-virtual {v3, v1}, Landroid/view/View;->setClickable(Z)V

    .line 99
    .line 100
    .line 101
    iput-object v3, p0, Lkpf;->b:Landroid/view/View;

    .line 102
    .line 103
    iput-object p1, p0, Lkpf;->d:Lkpk;

    .line 104
    .line 105
    iput-object p2, p0, Lkpf;->e:Ljava/lang/Runnable;

    .line 106
    .line 107
    invoke-virtual {v4}, Loki;->j()Landroid/content/Context;

    .line 108
    .line 109
    .line 110
    move-result-object p2

    .line 111
    invoke-interface {p1, p0, v3, p2}, Lkpk;->c(Lkpl;Landroid/view/View;Landroid/content/Context;)V

    .line 112
    .line 113
    .line 114
    iget-object p2, p0, Lkpf;->d:Lkpk;

    .line 115
    .line 116
    if-eq p2, p1, :cond_3

    .line 117
    .line 118
    :goto_1
    move v1, v2

    .line 119
    goto :goto_2

    .line 120
    :cond_3
    iput-object v0, p0, Lkpf;->c:Landroid/view/View;

    .line 121
    .line 122
    invoke-direct {p0, v3, v0}, Lkpf;->l(Landroid/view/View;Landroid/view/View;)V

    .line 123
    .line 124
    .line 125
    invoke-virtual {v4}, Loki;->A()Lpvz;

    .line 126
    .line 127
    .line 128
    move-result-object p2

    .line 129
    sget-object v0, Lqgi;->a:Lqgi;

    .line 130
    .line 131
    invoke-interface {p2, v0, p0}, Lpvz;->h(Lqgi;Lpvx;)Z

    .line 132
    .line 133
    .line 134
    move-result p2

    .line 135
    iput-boolean p2, p0, Lkpf;->f:Z

    .line 136
    .line 137
    invoke-interface {p1}, Lkpk;->e()V

    .line 138
    .line 139
    .line 140
    :cond_4
    :goto_2
    return v1
.end method
