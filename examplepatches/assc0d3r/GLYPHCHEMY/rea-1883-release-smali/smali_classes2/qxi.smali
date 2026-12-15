.class public abstract Lqxi;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final p:Landroid/content/Context;

.field public final q:Lqzm;

.field protected final r:Lqxf;

.field public final s:Lmrd;

.field public t:Landroid/view/View;

.field public u:Landroid/view/View;

.field protected v:Lqxg;


# direct methods
.method public constructor <init>(Landroid/content/Context;Lqxf;Lmrd;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lqxi;->p:Landroid/content/Context;

    .line 5
    .line 6
    invoke-static {p1}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 7
    .line 8
    .line 9
    move-result-object p1

    .line 10
    iput-object p1, p0, Lqxi;->q:Lqzm;

    .line 11
    .line 12
    iput-object p2, p0, Lqxi;->r:Lqxf;

    .line 13
    .line 14
    iput-object p3, p0, Lqxi;->s:Lmrd;

    .line 15
    .line 16
    return-void
.end method


# virtual methods
.method public abstract a()I
.end method

.method protected abstract b(Landroid/view/View;)Landroid/view/View;
.end method

.method public e(Landroid/view/View;)V
    .locals 2

    .line 1
    iget-object p0, p0, Lqxi;->r:Lqxf;

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    const/4 v1, 0x1

    .line 5
    invoke-interface {p0, p1, v0, v1}, Lqxf;->i(Landroid/view/View;Landroid/animation/Animator;Z)V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public f(Landroid/view/View;)V
    .locals 4

    .line 1
    iget-object v0, p0, Lqxi;->t:Landroid/view/View;

    .line 2
    .line 3
    if-eqz v0, :cond_2

    .line 4
    .line 5
    iput-object p1, p0, Lqxi;->u:Landroid/view/View;

    .line 6
    .line 7
    invoke-virtual {p0}, Lqxi;->j()Z

    .line 8
    .line 9
    .line 10
    move-result v1

    .line 11
    if-eqz v1, :cond_1

    .line 12
    .line 13
    sget-boolean v1, Lmqs;->a:Z

    .line 14
    .line 15
    if-eqz v1, :cond_0

    .line 16
    .line 17
    const/4 v1, 0x1

    .line 18
    invoke-virtual {v0, v1}, Landroid/view/View;->setImportantForAccessibility(I)V

    .line 19
    .line 20
    .line 21
    iget-object v1, p0, Lqxi;->s:Lmrd;

    .line 22
    .line 23
    iget-object v2, p0, Lqxi;->p:Landroid/content/Context;

    .line 24
    .line 25
    invoke-virtual {p0}, Lqxi;->a()I

    .line 26
    .line 27
    .line 28
    move-result v3

    .line 29
    invoke-virtual {v2, v3}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 30
    .line 31
    .line 32
    move-result-object v2

    .line 33
    invoke-interface {v1, v2}, Lmrd;->b(Ljava/lang/CharSequence;)Ljava/lang/CharSequence;

    .line 34
    .line 35
    .line 36
    move-result-object v1

    .line 37
    invoke-static {v0, v1}, Lfe$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/View;Ljava/lang/CharSequence;)V

    .line 38
    .line 39
    .line 40
    goto :goto_0

    .line 41
    :cond_0
    iget-object v1, p0, Lqxi;->s:Lmrd;

    .line 42
    .line 43
    invoke-virtual {p0}, Lqxi;->a()I

    .line 44
    .line 45
    .line 46
    move-result v2

    .line 47
    invoke-interface {v1, v2}, Lmrd;->h(I)V

    .line 48
    .line 49
    .line 50
    :cond_1
    :goto_0
    iget-object v1, p0, Lqxi;->p:Landroid/content/Context;

    .line 51
    .line 52
    invoke-static {v1}, Lskw;->b(Landroid/content/Context;)I

    .line 53
    .line 54
    .line 55
    move-result v1

    .line 56
    invoke-virtual {v0, v1}, Landroid/view/View;->setLayoutDirection(I)V

    .line 57
    .line 58
    .line 59
    invoke-virtual {p0, v0, p1}, Lqxi;->g(Landroid/view/View;Landroid/view/View;)V

    .line 60
    .line 61
    .line 62
    :cond_2
    return-void
.end method

.method protected g(Landroid/view/View;Landroid/view/View;)V
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public j()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method

.method public final k(Landroid/view/View;)V
    .locals 0

    .line 1
    invoke-virtual {p0, p1}, Lqxi;->b(Landroid/view/View;)Landroid/view/View;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    iput-object p1, p0, Lqxi;->t:Landroid/view/View;

    .line 6
    .line 7
    return-void
.end method

.method public final l()V
    .locals 3

    .line 1
    iget-object v0, p0, Lqxi;->t:Landroid/view/View;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    invoke-virtual {p0, v0}, Lqxi;->e(Landroid/view/View;)V

    .line 7
    .line 8
    .line 9
    iput-object v1, p0, Lqxi;->t:Landroid/view/View;

    .line 10
    .line 11
    :cond_0
    iget-object v0, p0, Lqxi;->u:Landroid/view/View;

    .line 12
    .line 13
    if-eqz v0, :cond_1

    .line 14
    .line 15
    const/4 v2, 0x0

    .line 16
    invoke-virtual {v0, v2}, Landroid/view/View;->setVisibility(I)V

    .line 17
    .line 18
    .line 19
    iput-object v1, p0, Lqxi;->u:Landroid/view/View;

    .line 20
    .line 21
    :cond_1
    return-void
.end method

.method public final m()Z
    .locals 1

    .line 1
    iget-object v0, p0, Lqxi;->t:Landroid/view/View;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object p0, p0, Lqxi;->r:Lqxf;

    .line 6
    .line 7
    invoke-interface {p0, v0}, Lqxf;->A(Landroid/view/View;)Z

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    if-eqz p0, :cond_0

    .line 12
    .line 13
    const/4 p0, 0x1

    .line 14
    goto :goto_0

    .line 15
    :cond_0
    const/4 p0, 0x0

    .line 16
    :goto_0
    return p0
.end method
