.class final Lkqm;
.super Lpmi;
.source "PG"

# interfaces
.implements Lqtb;


# instance fields
.field private final synthetic $cid:I

.field final synthetic a:Ljava/lang/Object;

.field private final b:Lqey;


# direct methods
.method public constructor <init>(Lkqg;Lqey;I)V
    .locals 0

    .line 1
    iput p3, p0, Lkqm;->$cid:I

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lkqm;->a:Ljava/lang/Object;

    .line 7
    .line 8
    invoke-direct {p0}, Lpmi;-><init>()V

    .line 9
    .line 10
    .line 11
    iput-object p2, p0, Lkqm;->b:Lqey;

    .line 12
    .line 13
    return-void
.end method

.method public constructor <init>(Lkqn;Lqey;I)V
    .locals 0

    .line 14
    iput p3, p0, Lkqm;->$cid:I

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Lkqm;->a:Ljava/lang/Object;

    invoke-direct {p0}, Lpmi;-><init>()V

    iput-object p2, p0, Lkqm;->b:Lqey;

    return-void
.end method

.method private final i()V
    .locals 2

    .line 1
    iget-object v0, p0, Lkqm;->b:Lqey;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object p0, p0, Lkqm;->a:Ljava/lang/Object;

    .line 6
    .line 7
    invoke-static {v0}, Lojj;->d(Lqey;)Lojj;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    sget-object v1, Lkrl;->e:Ljava/lang/Object;

    .line 12
    .line 13
    iput-object v1, v0, Lojj;->l:Ljava/lang/Object;

    .line 14
    .line 15
    check-cast p0, Lkqn;

    .line 16
    .line 17
    iget-object p0, p0, Lkqn;->b:Ljava/util/function/Consumer;

    .line 18
    .line 19
    invoke-static {p0, v0}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Consumer;Ljava/lang/Object;)V

    .line 20
    .line 21
    .line 22
    :cond_0
    return-void
.end method

.method private final j()V
    .locals 1

    .line 1
    iget-object v0, p0, Lkqm;->b:Lqey;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object p0, p0, Lkqm;->a:Ljava/lang/Object;

    .line 6
    .line 7
    invoke-static {v0}, Lojj;->d(Lqey;)Lojj;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    check-cast p0, Lkqg;

    .line 12
    .line 13
    iget-object p0, p0, Lkqg;->c:Ljava/util/function/Consumer;

    .line 14
    .line 15
    invoke-static {p0, v0}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Consumer;Ljava/lang/Object;)V

    .line 16
    .line 17
    .line 18
    :cond_0
    return-void
.end method


# virtual methods
.method public final a(Z)V
    .locals 6

    .line 1
    iget v0, p0, Lkqm;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    if-eqz v0, :cond_2

    .line 5
    .line 6
    const/4 v0, 0x0

    .line 7
    if-eq v1, p1, :cond_0

    .line 8
    .line 9
    const/4 v2, -0x1

    .line 10
    goto :goto_0

    .line 11
    :cond_0
    move v2, v0

    .line 12
    :goto_0
    iget-object v3, p0, Lkqm;->a:Ljava/lang/Object;

    .line 13
    .line 14
    check-cast v3, Lkqg;

    .line 15
    .line 16
    iget-object v4, v3, Lkqg;->a:Lkrl;

    .line 17
    .line 18
    iget-object v4, v4, Lkrl;->h:Lqzm;

    .line 19
    .line 20
    const-string v5, "contact_permission_status"

    .line 21
    .line 22
    invoke-virtual {v4, v5, v2}, Lcgm;->g(Ljava/lang/String;I)V

    .line 23
    .line 24
    .line 25
    invoke-static {}, Lqte;->s()Z

    .line 26
    .line 27
    .line 28
    move-result v2

    .line 29
    if-eqz v2, :cond_1

    .line 30
    .line 31
    invoke-direct {p0}, Lkqm;->j()V

    .line 32
    .line 33
    .line 34
    goto :goto_1

    .line 35
    :cond_1
    invoke-virtual {v3, p0}, Lkqg;->d(Lpmi;)V

    .line 36
    .line 37
    .line 38
    sget-object v2, Lyav;->a:Lyav;

    .line 39
    .line 40
    invoke-virtual {p0, v2}, Lpmi;->e(Ljava/util/concurrent/Executor;)V

    .line 41
    .line 42
    .line 43
    :goto_1
    xor-int/2addr p1, v1

    .line 44
    iget-object p0, v3, Lkqg;->b:Lqhw;

    .line 45
    .line 46
    sget-object v2, Lsmt;->n:Lsmt;

    .line 47
    .line 48
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 49
    .line 50
    .line 51
    move-result-object p1

    .line 52
    new-array v1, v1, [Ljava/lang/Object;

    .line 53
    .line 54
    aput-object p1, v1, v0

    .line 55
    .line 56
    invoke-interface {p0, v2, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 57
    .line 58
    .line 59
    goto :goto_3

    .line 60
    :cond_2
    iget-object v0, p0, Lkqm;->a:Ljava/lang/Object;

    .line 61
    .line 62
    check-cast v0, Lkqn;

    .line 63
    .line 64
    invoke-virtual {v0, p1}, Lkqn;->h(Z)Z

    .line 65
    .line 66
    .line 67
    move-result v2

    .line 68
    invoke-virtual {v0, v2, p1}, Lkqn;->f(ZZ)V

    .line 69
    .line 70
    .line 71
    if-nez p1, :cond_3

    .line 72
    .line 73
    iget-object p0, v0, Lkqn;->a:Lkrl;

    .line 74
    .line 75
    invoke-virtual {p0}, Lkrl;->i()V

    .line 76
    .line 77
    .line 78
    goto :goto_2

    .line 79
    :cond_3
    invoke-static {}, Lqte;->s()Z

    .line 80
    .line 81
    .line 82
    move-result v3

    .line 83
    if-eqz v3, :cond_4

    .line 84
    .line 85
    invoke-direct {p0}, Lkqm;->i()V

    .line 86
    .line 87
    .line 88
    goto :goto_2

    .line 89
    :cond_4
    invoke-virtual {v0, p0}, Lkqn;->e(Lpmi;)V

    .line 90
    .line 91
    .line 92
    sget-object v3, Lyav;->a:Lyav;

    .line 93
    .line 94
    invoke-virtual {p0, v3}, Lpmi;->e(Ljava/util/concurrent/Executor;)V

    .line 95
    .line 96
    .line 97
    :goto_2
    xor-int/2addr p1, v1

    .line 98
    invoke-virtual {v0, v2, p1}, Lkqn;->b(ZZ)V

    .line 99
    .line 100
    .line 101
    sput-boolean v2, Lvki;->p:Z

    .line 102
    .line 103
    :goto_3
    return-void
.end method

.method public final b()V
    .locals 2

    .line 1
    iget v0, p0, Lkqm;->$cid:I

    .line 2
    .line 3
    iget-object p0, p0, Lkqm;->a:Ljava/lang/Object;

    .line 4
    .line 5
    const/4 v1, 0x0

    .line 6
    if-eqz v0, :cond_0

    .line 7
    .line 8
    check-cast p0, Lkqg;

    .line 9
    .line 10
    invoke-virtual {p0, v1}, Lkqg;->d(Lpmi;)V

    .line 11
    .line 12
    .line 13
    goto :goto_0

    .line 14
    :cond_0
    check-cast p0, Lkqn;

    .line 15
    .line 16
    invoke-virtual {p0, v1}, Lkqn;->e(Lpmi;)V

    .line 17
    .line 18
    .line 19
    :goto_0
    return-void
.end method

.method public final hw(Landroid/view/inputmethod/EditorInfo;Landroid/view/inputmethod/EditorInfo;ZZ)V
    .locals 0

    .line 1
    iget p1, p0, Lkqm;->$cid:I

    .line 2
    .line 3
    const/4 p2, 0x0

    .line 4
    if-eqz p1, :cond_0

    .line 5
    .line 6
    invoke-direct {p0}, Lkqm;->j()V

    .line 7
    .line 8
    .line 9
    iget-object p0, p0, Lkqm;->a:Ljava/lang/Object;

    .line 10
    .line 11
    check-cast p0, Lkqg;

    .line 12
    .line 13
    invoke-virtual {p0, p2}, Lkqg;->d(Lpmi;)V

    .line 14
    .line 15
    .line 16
    goto :goto_0

    .line 17
    :cond_0
    iget-object p1, p0, Lkqm;->a:Ljava/lang/Object;

    .line 18
    .line 19
    check-cast p1, Lkqn;

    .line 20
    .line 21
    invoke-virtual {p1}, Lkqn;->g()Z

    .line 22
    .line 23
    .line 24
    move-result p3

    .line 25
    if-eqz p3, :cond_1

    .line 26
    .line 27
    invoke-direct {p0}, Lkqm;->i()V

    .line 28
    .line 29
    .line 30
    :cond_1
    invoke-virtual {p1, p2}, Lkqn;->e(Lpmi;)V

    .line 31
    .line 32
    .line 33
    :goto_0
    return-void
.end method
