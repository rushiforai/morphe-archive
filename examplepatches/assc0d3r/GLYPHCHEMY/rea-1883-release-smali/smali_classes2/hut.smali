.class public final Lhut;
.super Lhtw;
.source "PG"


# instance fields
.field public k:Lrmo;

.field public final l:Lojl;

.field public m:Z

.field public n:Landroid/view/inputmethod/EditorInfo;

.field public o:Z

.field public final p:Lhuz;

.field private final q:Lqhw;

.field private r:Lj$/time/Instant;


# direct methods
.method public constructor <init>(Landroid/content/Context;Lqhw;Lhuz;)V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    filled-new-array {v0}, [I

    .line 3
    .line 4
    .line 5
    move-result-object v0

    .line 6
    invoke-direct {p0, p1, v0}, Lhtw;-><init>(Landroid/content/Context;[I)V

    .line 7
    .line 8
    .line 9
    new-instance p1, Lhhm;

    .line 10
    .line 11
    const/4 v0, 0x2

    .line 12
    invoke-direct {p1, p0, v0}, Lhhm;-><init>(Ljava/lang/Object;I)V

    .line 13
    .line 14
    .line 15
    iput-object p1, p0, Lhut;->l:Lojl;

    .line 16
    .line 17
    iput-object p2, p0, Lhut;->q:Lqhw;

    .line 18
    .line 19
    iput-object p3, p0, Lhut;->p:Lhuz;

    .line 20
    .line 21
    return-void
.end method

.method static synthetic q(Lhut;)V
    .locals 0

    .line 1
    invoke-super {p0}, Lhtw;->l()V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method static synthetic s(Lhut;)V
    .locals 1

    .line 1
    const/4 v0, 0x1

    .line 2
    invoke-super {p0, v0}, Lhtw;->k(Z)V

    .line 3
    .line 4
    .line 5
    return-void
.end method


# virtual methods
.method public final a()Landroid/content/Context;
    .locals 0

    .line 1
    iget-object p0, p0, Lhut;->p:Lhuz;

    .line 2
    .line 3
    iget-object p0, p0, Lhuz;->a:Lhva;

    .line 4
    .line 5
    invoke-virtual {p0}, Lojv;->ag()Landroid/content/Context;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    return-object p0
.end method

.method protected final b(Ljava/lang/String;)Lmvd;
    .locals 3

    .line 1
    new-instance v0, Lhuq;

    .line 2
    .line 3
    const/4 v1, 0x2

    .line 4
    invoke-direct {v0, p0, v1}, Lhuq;-><init>(Ljava/lang/Object;I)V

    .line 5
    .line 6
    .line 7
    new-instance v1, Lhur;

    .line 8
    .line 9
    const/4 v2, 0x0

    .line 10
    invoke-direct {v1, p0, v2}, Lhur;-><init>(Ljava/lang/Object;I)V

    .line 11
    .line 12
    .line 13
    invoke-virtual {p0, p1, v0, v1}, Lhut;->o(Ljava/lang/String;Lmvc;Lmuz;)Lmvd;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    return-object p0
.end method

.method protected final c(Ljava/lang/String;)Lmvd;
    .locals 2

    .line 1
    new-instance v0, Lhuq;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-direct {v0, p0, v1}, Lhuq;-><init>(Ljava/lang/Object;I)V

    .line 5
    .line 6
    .line 7
    sget-object p0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 8
    .line 9
    const/4 v1, 0x0

    .line 10
    invoke-static {p1, v0, v1, p0}, Lhvd;->a(Ljava/lang/String;Lmvc;Lmuz;Ljava/lang/Boolean;)Lmuy;

    .line 11
    .line 12
    .line 13
    move-result-object p0

    .line 14
    const/16 p1, -0x274c

    .line 15
    .line 16
    invoke-virtual {p0, p1, v1}, Lmuy;->p(ILjava/lang/Object;)V

    .line 17
    .line 18
    .line 19
    sget-object p1, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 20
    .line 21
    const-string v0, "closeAction"

    .line 22
    .line 23
    invoke-virtual {p0, v0, p1}, Lmuy;->c(Ljava/lang/String;Ljava/lang/Object;)V

    .line 24
    .line 25
    .line 26
    const-string v0, "highlighted"

    .line 27
    .line 28
    invoke-virtual {p0, v0, p1}, Lmuy;->c(Ljava/lang/String;Ljava/lang/Object;)V

    .line 29
    .line 30
    .line 31
    invoke-virtual {p0}, Lmuy;->a()Lmvd;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    return-object p0
.end method

.method public final f(Landroid/view/inputmethod/EditorInfo;Landroid/view/inputmethod/EditorInfo;Z)V
    .locals 3

    .line 1
    iput-object p1, p0, Lhut;->n:Landroid/view/inputmethod/EditorInfo;

    .line 2
    .line 3
    const/4 v0, 0x1

    .line 4
    iput-boolean v0, p0, Lhut;->m:Z

    .line 5
    .line 6
    iget-object v0, p0, Lhut;->p:Lhuz;

    .line 7
    .line 8
    iget-object v0, v0, Lhuz;->a:Lhva;

    .line 9
    .line 10
    invoke-virtual {v0}, Lojv;->aj()Loki;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    iget-object v1, p0, Lhut;->l:Lojl;

    .line 15
    .line 16
    const/16 v2, 0x63

    .line 17
    .line 18
    invoke-virtual {v0, v1, v2}, Loki;->Y(Lojl;I)V

    .line 19
    .line 20
    .line 21
    invoke-super {p0, p1, p2, p3}, Lhtw;->f(Landroid/view/inputmethod/EditorInfo;Landroid/view/inputmethod/EditorInfo;Z)V

    .line 22
    .line 23
    .line 24
    return-void
.end method

.method public final g()V
    .locals 1

    .line 1
    const/4 v0, 0x1

    .line 2
    iput-boolean v0, p0, Lhut;->o:Z

    .line 3
    .line 4
    iget-object v0, p0, Lhut;->k:Lrmo;

    .line 5
    .line 6
    if-eqz v0, :cond_0

    .line 7
    .line 8
    invoke-virtual {v0}, Lrmo;->e()V

    .line 9
    .line 10
    .line 11
    :cond_0
    invoke-super {p0}, Lhtw;->g()V

    .line 12
    .line 13
    .line 14
    return-void
.end method

.method public final m(I)V
    .locals 2

    .line 1
    iget-object p0, p0, Lhut;->p:Lhuz;

    .line 2
    .line 3
    iget-object p0, p0, Lhuz;->a:Lhva;

    .line 4
    .line 5
    iget-object p0, p0, Lhva;->c:Lhun;

    .line 6
    .line 7
    if-eqz p0, :cond_1

    .line 8
    .line 9
    const/4 v0, 0x3

    .line 10
    const/4 v1, 0x1

    .line 11
    if-eq p1, v0, :cond_0

    .line 12
    .line 13
    const/4 v0, 0x2

    .line 14
    if-eq p1, v0, :cond_0

    .line 15
    .line 16
    const/4 v1, 0x0

    .line 17
    :cond_0
    iget-boolean p1, p0, Lhun;->l:Z

    .line 18
    .line 19
    if-eq p1, v1, :cond_1

    .line 20
    .line 21
    iput-boolean v1, p0, Lhun;->l:Z

    .line 22
    .line 23
    if-nez v1, :cond_1

    .line 24
    .line 25
    invoke-virtual {p0}, Lhun;->g()V

    .line 26
    .line 27
    .line 28
    :cond_1
    return-void
.end method

.method public final o(Ljava/lang/String;Lmvc;Lmuz;)Lmvd;
    .locals 1

    .line 1
    sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 2
    .line 3
    invoke-static {p1, p2, p3, v0}, Lhvd;->a(Ljava/lang/String;Lmvc;Lmuz;Ljava/lang/Boolean;)Lmuy;

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    new-instance p2, Lhug;

    .line 8
    .line 9
    const/4 p3, 0x6

    .line 10
    invoke-direct {p2, p0, p3}, Lhug;-><init>(Ljava/lang/Object;I)V

    .line 11
    .line 12
    .line 13
    invoke-virtual {p1, p2}, Lmuy;->q(Ljava/lang/Runnable;)V

    .line 14
    .line 15
    .line 16
    invoke-virtual {p1}, Lmuy;->a()Lmvd;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    return-object p0
.end method

.method public final p(Lmvg;I)Lrmo;
    .locals 1

    .line 1
    new-instance v0, Lhus;

    .line 2
    .line 3
    invoke-direct {v0, p0, p1}, Lhus;-><init>(Lhut;Lmvg;)V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Lhut;->q:Lqhw;

    .line 7
    .line 8
    invoke-static {v0, p0, p1, p2}, Lhvg;->b(Lrmn;Lqhw;Lmvg;I)Lrmo;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    return-object p0
.end method

.method public final r(Lmvg;Landroid/view/View;)V
    .locals 6

    .line 1
    iget-boolean v0, p0, Lhut;->o:Z

    .line 2
    .line 3
    if-nez v0, :cond_3

    .line 4
    .line 5
    iget-object v0, p0, Lhut;->p:Lhuz;

    .line 6
    .line 7
    invoke-virtual {v0, p1, p2}, Lhuz;->a(Lmvg;Landroid/view/View;)V

    .line 8
    .line 9
    .line 10
    iget-object v1, p0, Lhut;->q:Lqhw;

    .line 11
    .line 12
    iget-object v2, p0, Lhut;->r:Lj$/time/Instant;

    .line 13
    .line 14
    invoke-static {v1, v2}, Lhvd;->d(Lqhw;Lj$/time/Instant;)V

    .line 15
    .line 16
    .line 17
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    iput-object v1, p0, Lhut;->r:Lj$/time/Instant;

    .line 22
    .line 23
    new-instance v1, Lqey;

    .line 24
    .line 25
    sget-object v2, Lqhh;->c:Lqhh;

    .line 26
    .line 27
    const v3, 0x7fffffff

    .line 28
    .line 29
    .line 30
    const/16 v4, -0x27f9

    .line 31
    .line 32
    const/4 v5, 0x0

    .line 33
    invoke-direct {v1, v4, v5, v2, v3}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 34
    .line 35
    .line 36
    invoke-static {v1}, Lojj;->d(Lqey;)Lojj;

    .line 37
    .line 38
    .line 39
    move-result-object v1

    .line 40
    invoke-virtual {v0, v1}, Lhuz;->b(Lojj;)V

    .line 41
    .line 42
    .line 43
    sget-object v0, Lmvg;->a:Lmvg;

    .line 44
    .line 45
    if-ne p1, v0, :cond_0

    .line 46
    .line 47
    sget-object v0, Lhwn;->a:Lqpc;

    .line 48
    .line 49
    invoke-static {v0}, Lqpg;->g(Lqpc;)Z

    .line 50
    .line 51
    .line 52
    goto :goto_0

    .line 53
    :cond_0
    sget-object v0, Lhwn;->a:Lqpc;

    .line 54
    .line 55
    invoke-static {v0}, Lqpg;->h(Lqpc;)Z

    .line 56
    .line 57
    .line 58
    :goto_0
    iget-object v0, p0, Lhut;->k:Lrmo;

    .line 59
    .line 60
    if-eqz v0, :cond_1

    .line 61
    .line 62
    iget-object v1, v0, Lrmo;->c:Lmvg;

    .line 63
    .line 64
    if-eq p1, v1, :cond_1

    .line 65
    .line 66
    iget v1, v0, Lrmo;->j:I

    .line 67
    .line 68
    invoke-virtual {v0}, Lrmo;->d()V

    .line 69
    .line 70
    .line 71
    iget-object v0, p0, Lhut;->k:Lrmo;

    .line 72
    .line 73
    invoke-virtual {v0}, Lrmo;->e()V

    .line 74
    .line 75
    .line 76
    invoke-virtual {p0, p1, v1}, Lhut;->p(Lmvg;I)Lrmo;

    .line 77
    .line 78
    .line 79
    move-result-object v0

    .line 80
    iput-object v0, p0, Lhut;->k:Lrmo;

    .line 81
    .line 82
    :cond_1
    iget-object p0, p0, Lhut;->k:Lrmo;

    .line 83
    .line 84
    if-eqz p0, :cond_3

    .line 85
    .line 86
    const-string v0, "position"

    .line 87
    .line 88
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 89
    .line 90
    .line 91
    const-string v0, "view"

    .line 92
    .line 93
    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 94
    .line 95
    .line 96
    iget-object v0, p0, Lrmo;->c:Lmvg;

    .line 97
    .line 98
    if-ne p1, v0, :cond_2

    .line 99
    .line 100
    iget-object p1, p0, Lrmo;->b:Lrmn;

    .line 101
    .line 102
    invoke-interface {p1}, Lrmn;->m()I

    .line 103
    .line 104
    .line 105
    move-result p1

    .line 106
    const/4 v0, 0x2

    .line 107
    if-ne p1, v0, :cond_3

    .line 108
    .line 109
    iget-object p1, p0, Lrmo;->g:Landroid/view/View;

    .line 110
    .line 111
    invoke-static {p1, p2}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 112
    .line 113
    .line 114
    move-result p1

    .line 115
    if-nez p1, :cond_3

    .line 116
    .line 117
    invoke-virtual {p0}, Lrmo;->f()V

    .line 118
    .line 119
    .line 120
    iput-object p2, p0, Lrmo;->g:Landroid/view/View;

    .line 121
    .line 122
    goto :goto_1

    .line 123
    :cond_2
    invoke-virtual {p0}, Lrmo;->f()V

    .line 124
    .line 125
    .line 126
    :cond_3
    :goto_1
    return-void
.end method
