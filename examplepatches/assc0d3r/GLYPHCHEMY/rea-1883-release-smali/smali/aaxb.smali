.class public final Laaxb;
.super Laawz;
.source "PG"

# interfaces
.implements Laayj;


# direct methods
.method public constructor <init>()V
    .locals 0

    .line 5
    const/4 p0, 0x0

    throw p0
.end method

.method public constructor <init>(Laaxc;)V
    .locals 0

    .line 1
    invoke-direct {p0, p1}, Laawz;-><init>(Laaxe;)V

    .line 2
    .line 3
    .line 4
    return-void
.end method


# virtual methods
.method public final bridge synthetic K()Laaxe;
    .locals 0

    .line 1
    invoke-virtual {p0}, Laaxb;->a()Laaxc;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final bridge synthetic M()Laayi;
    .locals 0

    .line 1
    invoke-virtual {p0}, Laaxb;->a()Laaxc;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method protected final P()V
    .locals 2

    .line 1
    invoke-super {p0}, Laawz;->P()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Laaxb;->b:Laaxe;

    .line 5
    .line 6
    check-cast v0, Laaxc;

    .line 7
    .line 8
    iget-object v0, v0, Laaxc;->w:Laawv;

    .line 9
    .line 10
    sget-object v1, Laawv;->a:Laawv;

    .line 11
    .line 12
    if-eq v0, v1, :cond_0

    .line 13
    .line 14
    iget-object p0, p0, Laaxb;->b:Laaxe;

    .line 15
    .line 16
    check-cast p0, Laaxc;

    .line 17
    .line 18
    iget-object v0, p0, Laaxc;->w:Laawv;

    .line 19
    .line 20
    invoke-virtual {v0}, Laawv;->b()Laawv;

    .line 21
    .line 22
    .line 23
    move-result-object v0

    .line 24
    iput-object v0, p0, Laaxc;->w:Laawv;

    .line 25
    .line 26
    :cond_0
    return-void
.end method

.method public final a()Laaxc;
    .locals 2

    .line 1
    iget-object v0, p0, Laaxb;->b:Laaxe;

    .line 2
    .line 3
    check-cast v0, Laaxc;

    .line 4
    .line 5
    invoke-virtual {v0}, Laaxe;->R()Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    iget-object v1, p0, Laaxb;->b:Laaxe;

    .line 10
    .line 11
    if-nez v0, :cond_0

    .line 12
    .line 13
    check-cast v1, Laaxc;

    .line 14
    .line 15
    goto :goto_0

    .line 16
    :cond_0
    check-cast v1, Laaxc;

    .line 17
    .line 18
    iget-object v0, v1, Laaxc;->w:Laawv;

    .line 19
    .line 20
    invoke-virtual {v0}, Laawv;->e()V

    .line 21
    .line 22
    .line 23
    invoke-super {p0}, Laawz;->K()Laaxe;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    move-object v1, p0

    .line 28
    check-cast v1, Laaxc;

    .line 29
    .line 30
    :goto_0
    return-object v1
.end method

.method public final b(Labjf;)V
    .locals 2

    .line 1
    invoke-virtual {p0}, Laawz;->O()V

    .line 2
    .line 3
    .line 4
    iget-object p0, p0, Laaxb;->b:Laaxe;

    .line 5
    .line 6
    check-cast p0, Labjr;

    .line 7
    .line 8
    sget-object v0, Labjr;->a:Labjr;

    .line 9
    .line 10
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 11
    .line 12
    .line 13
    iget-object v0, p0, Labjr;->b:Laaxu;

    .line 14
    .line 15
    invoke-interface {v0}, Laaxu;->c()Z

    .line 16
    .line 17
    .line 18
    move-result v1

    .line 19
    if-nez v1, :cond_0

    .line 20
    .line 21
    invoke-static {v0}, Laaxe;->E(Laaxu;)Laaxu;

    .line 22
    .line 23
    .line 24
    move-result-object v0

    .line 25
    iput-object v0, p0, Labjr;->b:Laaxu;

    .line 26
    .line 27
    :cond_0
    iget-object p0, p0, Labjr;->b:Laaxu;

    .line 28
    .line 29
    invoke-interface {p0, p1}, Laaxu;->add(Ljava/lang/Object;)Z

    .line 30
    .line 31
    .line 32
    return-void
.end method

.method public final c(Ljava/lang/Iterable;)V
    .locals 2

    .line 1
    invoke-virtual {p0}, Laawz;->O()V

    .line 2
    .line 3
    .line 4
    iget-object p0, p0, Laaxb;->b:Laaxe;

    .line 5
    .line 6
    check-cast p0, Labmb;

    .line 7
    .line 8
    sget-object v0, Labmb;->a:Labmb;

    .line 9
    .line 10
    iget-object v0, p0, Labmb;->e:Laaxu;

    .line 11
    .line 12
    invoke-interface {v0}, Laaxu;->c()Z

    .line 13
    .line 14
    .line 15
    move-result v1

    .line 16
    if-nez v1, :cond_0

    .line 17
    .line 18
    invoke-static {v0}, Laaxe;->E(Laaxu;)Laaxu;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    iput-object v0, p0, Labmb;->e:Laaxu;

    .line 23
    .line 24
    :cond_0
    iget-object p0, p0, Labmb;->e:Laaxu;

    .line 25
    .line 26
    invoke-static {p1, p0}, Laavo;->C(Ljava/lang/Iterable;Ljava/util/List;)V

    .line 27
    .line 28
    .line 29
    return-void
.end method

.method public final d(Lablw;)V
    .locals 2

    .line 1
    invoke-virtual {p0}, Laawz;->O()V

    .line 2
    .line 3
    .line 4
    iget-object p0, p0, Laaxb;->b:Laaxe;

    .line 5
    .line 6
    check-cast p0, Labmb;

    .line 7
    .line 8
    sget-object v0, Labmb;->a:Labmb;

    .line 9
    .line 10
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 11
    .line 12
    .line 13
    iget-object v0, p0, Labmb;->c:Laaxu;

    .line 14
    .line 15
    invoke-interface {v0}, Laaxu;->c()Z

    .line 16
    .line 17
    .line 18
    move-result v1

    .line 19
    if-nez v1, :cond_0

    .line 20
    .line 21
    invoke-static {v0}, Laaxe;->E(Laaxu;)Laaxu;

    .line 22
    .line 23
    .line 24
    move-result-object v0

    .line 25
    iput-object v0, p0, Labmb;->c:Laaxu;

    .line 26
    .line 27
    :cond_0
    iget-object p0, p0, Labmb;->c:Laaxu;

    .line 28
    .line 29
    invoke-interface {p0, p1}, Laaxu;->add(Ljava/lang/Object;)Z

    .line 30
    .line 31
    .line 32
    return-void
.end method

.method public final e(Laawz;)V
    .locals 2

    .line 1
    invoke-virtual {p0}, Laawz;->O()V

    .line 2
    .line 3
    .line 4
    iget-object p0, p0, Laaxb;->b:Laaxe;

    .line 5
    .line 6
    check-cast p0, Lzfh;

    .line 7
    .line 8
    invoke-virtual {p1}, Laawz;->J()Laaxe;

    .line 9
    .line 10
    .line 11
    move-result-object p1

    .line 12
    check-cast p1, Lzgy;

    .line 13
    .line 14
    sget-object v0, Lzfh;->a:Lzfh;

    .line 15
    .line 16
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 17
    .line 18
    .line 19
    iget-object v0, p0, Lzfh;->c:Laaxu;

    .line 20
    .line 21
    invoke-interface {v0}, Laaxu;->c()Z

    .line 22
    .line 23
    .line 24
    move-result v1

    .line 25
    if-nez v1, :cond_0

    .line 26
    .line 27
    invoke-static {v0}, Laaxe;->E(Laaxu;)Laaxu;

    .line 28
    .line 29
    .line 30
    move-result-object v0

    .line 31
    iput-object v0, p0, Lzfh;->c:Laaxu;

    .line 32
    .line 33
    :cond_0
    iget-object p0, p0, Lzfh;->c:Laaxu;

    .line 34
    .line 35
    invoke-interface {p0, p1}, Laaxu;->add(Ljava/lang/Object;)Z

    .line 36
    .line 37
    .line 38
    return-void
.end method

.method public final f(Laegx;)Ljava/lang/Object;
    .locals 1

    .line 1
    iget-object p0, p0, Laaxb;->b:Laaxe;

    .line 2
    .line 3
    check-cast p0, Laaxc;

    .line 4
    .line 5
    invoke-virtual {p0, p1}, Laaxc;->d(Laegx;)V

    .line 6
    .line 7
    .line 8
    iget-object p0, p0, Laaxc;->w:Laawv;

    .line 9
    .line 10
    iget-object v0, p1, Laegx;->a:Ljava/lang/Object;

    .line 11
    .line 12
    check-cast v0, Laaxd;

    .line 13
    .line 14
    invoke-virtual {p0, v0}, Laawv;->j(Laaxd;)Ljava/lang/Object;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    if-nez p0, :cond_0

    .line 19
    .line 20
    iget-object p0, p1, Laegx;->d:Ljava/lang/Object;

    .line 21
    .line 22
    goto :goto_0

    .line 23
    :cond_0
    invoke-virtual {p1, p0}, Laegx;->b(Ljava/lang/Object;)V

    .line 24
    .line 25
    .line 26
    :goto_0
    return-object p0
.end method

.method public final g(Laegx;)Z
    .locals 0

    .line 1
    iget-object p0, p0, Laaxb;->b:Laaxe;

    .line 2
    .line 3
    check-cast p0, Laaxc;

    .line 4
    .line 5
    invoke-virtual {p0, p1}, Laaxc;->d(Laegx;)V

    .line 6
    .line 7
    .line 8
    iget-object p0, p0, Laaxc;->w:Laawv;

    .line 9
    .line 10
    iget-object p1, p1, Laegx;->a:Ljava/lang/Object;

    .line 11
    .line 12
    check-cast p1, Laaxd;

    .line 13
    .line 14
    invoke-virtual {p0, p1}, Laawv;->l(Laaxd;)Z

    .line 15
    .line 16
    .line 17
    move-result p0

    .line 18
    return p0
.end method

.method public final h(Laegx;Ljava/lang/Object;)V
    .locals 2

    .line 1
    sget v0, Laaxe;->cS:I

    .line 2
    .line 3
    iget-object v0, p1, Laegx;->b:Ljava/lang/Object;

    .line 4
    .line 5
    iget-object v1, p0, Laawz;->a:Laaxe;

    .line 6
    .line 7
    if-ne v0, v1, :cond_2

    .line 8
    .line 9
    invoke-virtual {p0}, Laawz;->O()V

    .line 10
    .line 11
    .line 12
    iget-object v0, p0, Laaxb;->b:Laaxe;

    .line 13
    .line 14
    check-cast v0, Laaxc;

    .line 15
    .line 16
    iget-object v0, v0, Laaxc;->w:Laawv;

    .line 17
    .line 18
    iget-boolean v1, v0, Laawv;->c:Z

    .line 19
    .line 20
    if-eqz v1, :cond_0

    .line 21
    .line 22
    invoke-virtual {v0}, Laawv;->b()Laawv;

    .line 23
    .line 24
    .line 25
    move-result-object v0

    .line 26
    iget-object p0, p0, Laaxb;->b:Laaxe;

    .line 27
    .line 28
    check-cast p0, Laaxc;

    .line 29
    .line 30
    iput-object v0, p0, Laaxc;->w:Laawv;

    .line 31
    .line 32
    :cond_0
    iget-object p0, p1, Laegx;->a:Ljava/lang/Object;

    .line 33
    .line 34
    check-cast p0, Laaxd;

    .line 35
    .line 36
    invoke-virtual {p0}, Laaxd;->a()Laazr;

    .line 37
    .line 38
    .line 39
    move-result-object p1

    .line 40
    sget-object v1, Laazr;->h:Laazr;

    .line 41
    .line 42
    if-ne p1, v1, :cond_1

    .line 43
    .line 44
    check-cast p2, Laaxi;

    .line 45
    .line 46
    invoke-interface {p2}, Laaxi;->a()I

    .line 47
    .line 48
    .line 49
    move-result p1

    .line 50
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 51
    .line 52
    .line 53
    move-result-object p2

    .line 54
    :cond_1
    invoke-virtual {v0, p0, p2}, Laawv;->k(Laaxd;Ljava/lang/Object;)V

    .line 55
    .line 56
    .line 57
    return-void

    .line 58
    :cond_2
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 59
    .line 60
    const-string p1, "This extension is for a different message type.  Please make sure that you are not suppressing any generics type warnings."

    .line 61
    .line 62
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 63
    .line 64
    .line 65
    throw p0
.end method
