.class abstract Lacir;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lacho;


# direct methods
.method public constructor <init>()V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    return-void
.end method


# virtual methods
.method protected abstract a()Lacho;
.end method

.method public b(Lacce;Lacca;Labyz;[Labzf;)Lachb;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final c()Lacak;
    .locals 0

    .line 1
    invoke-virtual {p0}, Lacir;->a()Lacho;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-interface {p0}, Lacho;->c()Lacak;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    return-object p0
.end method

.method public final d(Laclf;)Ljava/lang/Runnable;
    .locals 0

    .line 1
    invoke-virtual {p0}, Lacir;->a()Lacho;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-interface {p0, p1}, Lacho;->d(Laclf;)Ljava/lang/Runnable;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    return-object p0
.end method

.method public q(Lacdg;)V
    .locals 0

    .line 1
    invoke-virtual {p0}, Lacir;->a()Lacho;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-interface {p0, p1}, Lacho;->q(Lacdg;)V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public r(Lacdg;)V
    .locals 0

    .line 1
    invoke-virtual {p0}, Lacir;->a()Lacho;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-interface {p0, p1}, Lacho;->r(Lacdg;)V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public final t()Labyv;
    .locals 0

    .line 1
    invoke-virtual {p0}, Lacir;->a()Lacho;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-interface {p0}, Lacho;->t()Labyv;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    return-object p0
.end method

.method public final toString()Ljava/lang/String;
    .locals 2

    .line 1
    invoke-static {p0}, Lwcs;->bI(Ljava/lang/Object;)Lwrj;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    const-string v1, "delegate"

    .line 6
    .line 7
    invoke-virtual {p0}, Lacir;->a()Lacho;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    invoke-virtual {v0, v1, p0}, Lwrj;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 12
    .line 13
    .line 14
    invoke-virtual {v0}, Lwrj;->toString()Ljava/lang/String;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    return-object p0
.end method
