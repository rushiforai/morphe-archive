.class final Lhus;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lrmn;


# instance fields
.field final synthetic a:Lmvg;

.field final synthetic b:Lhut;


# direct methods
.method public constructor <init>(Lhut;Lmvg;)V
    .locals 0

    .line 1
    iput-object p2, p0, Lhus;->a:Lmvg;

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lhus;->b:Lhut;

    .line 7
    .line 8
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 9
    .line 10
    .line 11
    return-void
.end method


# virtual methods
.method public final a()Landroid/view/inputmethod/EditorInfo;
    .locals 0

    .line 1
    iget-object p0, p0, Lhus;->b:Lhut;

    .line 2
    .line 3
    iget-object p0, p0, Lhut;->n:Landroid/view/inputmethod/EditorInfo;

    .line 4
    .line 5
    return-object p0
.end method

.method public final b()Lqxf;
    .locals 0

    .line 1
    iget-object p0, p0, Lhus;->b:Lhut;

    .line 2
    .line 3
    iget-object p0, p0, Lhut;->p:Lhuz;

    .line 4
    .line 5
    iget-object p0, p0, Lhuz;->a:Lhva;

    .line 6
    .line 7
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    invoke-virtual {p0}, Loki;->E()Lqxf;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    return-object p0
.end method

.method public final c(Lojj;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lhus;->b:Lhut;

    .line 2
    .line 3
    iget-object p0, p0, Lhut;->p:Lhuz;

    .line 4
    .line 5
    invoke-virtual {p0, p1}, Lhuz;->b(Lojj;)V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public final d(Landroid/view/View;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lhus;->b:Lhut;

    .line 2
    .line 3
    iget-object p0, p0, Lhut;->p:Lhuz;

    .line 4
    .line 5
    invoke-virtual {p0, p1}, Lhuz;->c(Landroid/view/View;)V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public final e(Landroid/view/View;)V
    .locals 1

    .line 1
    iget-object v0, p0, Lhus;->b:Lhut;

    .line 2
    .line 3
    iget-object v0, v0, Lhut;->p:Lhuz;

    .line 4
    .line 5
    iget-object p0, p0, Lhus;->a:Lmvg;

    .line 6
    .line 7
    invoke-virtual {v0, p0, p1}, Lhuz;->a(Lmvg;Landroid/view/View;)V

    .line 8
    .line 9
    .line 10
    return-void
.end method

.method public final synthetic f(Landroid/view/View;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final g(Landroid/view/View;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic h(Landroid/content/Context;Lj$/util/Optional;)V
    .locals 0

    .line 1
    invoke-static {p1, p2}, Lkwf;->H(Landroid/content/Context;Lj$/util/Optional;)V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public final i(Ljava/lang/String;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lhus;->b:Lhut;

    .line 2
    .line 3
    iget-object p0, p0, Lhut;->p:Lhuz;

    .line 4
    .line 5
    iget-object p0, p0, Lhuz;->a:Lhva;

    .line 6
    .line 7
    invoke-virtual {p0, p1}, Lhva;->x(Ljava/lang/String;)V

    .line 8
    .line 9
    .line 10
    return-void
.end method

.method public final j()V
    .locals 0

    .line 1
    iget-object p0, p0, Lhus;->b:Lhut;

    .line 2
    .line 3
    invoke-static {p0}, Lhut;->q(Lhut;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final k()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lhus;->b:Lhut;

    .line 2
    .line 3
    iget-boolean p0, p0, Lhut;->m:Z

    .line 4
    .line 5
    return p0
.end method

.method public final l()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lhus;->b:Lhut;

    .line 2
    .line 3
    iget-object p0, p0, Lhut;->p:Lhuz;

    .line 4
    .line 5
    iget-object p0, p0, Lhuz;->a:Lhva;

    .line 6
    .line 7
    invoke-virtual {p0}, Lhva;->z()Z

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    return p0
.end method

.method public final m()I
    .locals 0

    .line 1
    iget-object p0, p0, Lhus;->b:Lhut;

    .line 2
    .line 3
    iget p0, p0, Lhtw;->j:I

    .line 4
    .line 5
    return p0
.end method

.method public final n()V
    .locals 0

    .line 1
    iget-object p0, p0, Lhus;->b:Lhut;

    .line 2
    .line 3
    invoke-static {p0}, Lhut;->s(Lhut;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method
