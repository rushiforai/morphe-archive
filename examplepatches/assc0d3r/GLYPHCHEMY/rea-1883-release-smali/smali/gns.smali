.class final Lgns;
.super Lmvl;
.source "PG"


# instance fields
.field final synthetic a:Lgnv;


# direct methods
.method public constructor <init>(Lgnv;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lgns;->a:Lgnv;

    .line 5
    .line 6
    invoke-direct {p0}, Lmvl;-><init>()V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final c(Z)V
    .locals 1

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    iget-object p0, p0, Lgns;->a:Lgnv;

    .line 4
    .line 5
    iget p1, p0, Lgnv;->m:I

    .line 6
    .line 7
    const/4 v0, 0x2

    .line 8
    if-ne p1, v0, :cond_0

    .line 9
    .line 10
    sget-object p1, Lxqi;->n:Lxqi;

    .line 11
    .line 12
    invoke-virtual {p0, p1}, Lgnv;->c(Lxqi;)V

    .line 13
    .line 14
    .line 15
    :cond_0
    return-void
.end method

.method public final d(Z)V
    .locals 1

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    iget-object p0, p0, Lgns;->a:Lgnv;

    .line 4
    .line 5
    iget p1, p0, Lgnv;->m:I

    .line 6
    .line 7
    const/4 v0, 0x2

    .line 8
    if-ne p1, v0, :cond_0

    .line 9
    .line 10
    sget-object p1, Lxqi;->m:Lxqi;

    .line 11
    .line 12
    invoke-virtual {p0, p1}, Lgnv;->c(Lxqi;)V

    .line 13
    .line 14
    .line 15
    :cond_0
    return-void
.end method

.method public final e(Z)V
    .locals 1

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    iget-object p0, p0, Lgns;->a:Lgnv;

    .line 4
    .line 5
    iget p1, p0, Lgnv;->m:I

    .line 6
    .line 7
    const/4 v0, 0x2

    .line 8
    if-ne p1, v0, :cond_0

    .line 9
    .line 10
    sget-object p1, Lxqi;->p:Lxqi;

    .line 11
    .line 12
    invoke-virtual {p0, p1}, Lgnv;->c(Lxqi;)V

    .line 13
    .line 14
    .line 15
    :cond_0
    return-void
.end method

.method public final f(Z)V
    .locals 1

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    iget-object p0, p0, Lgns;->a:Lgnv;

    .line 4
    .line 5
    iget p1, p0, Lgnv;->m:I

    .line 6
    .line 7
    const/4 v0, 0x2

    .line 8
    if-ne p1, v0, :cond_0

    .line 9
    .line 10
    sget-object p1, Lxqi;->o:Lxqi;

    .line 11
    .line 12
    invoke-virtual {p0, p1}, Lgnv;->c(Lxqi;)V

    .line 13
    .line 14
    .line 15
    :cond_0
    return-void
.end method
