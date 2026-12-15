.class public final Laaqk;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Laawz;)V
    .locals 0

    .line 15
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Laaqk;->a:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Labql;)V
    .locals 0

    .line 14
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iget-object p1, p1, Labql;->a:Ljava/lang/Object;

    iput-object p1, p0, Laaqk;->a:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Laefp;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    sget-object v0, Laegp;->a:[B

    .line 5
    .line 6
    iput-object p1, p0, Laaqk;->a:Ljava/lang/Object;

    .line 7
    .line 8
    move-object v0, p1

    .line 9
    check-cast v0, Laefp;

    .line 10
    .line 11
    iput-object p0, p1, Laefp;->a:Ljava/lang/Object;

    .line 12
    .line 13
    return-void
.end method


# virtual methods
.method public final synthetic a()Labiy;
    .locals 1

    .line 1
    iget-object p0, p0, Laaqk;->a:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast p0, Laawz;

    .line 4
    .line 5
    invoke-virtual {p0}, Laawz;->J()Laaxe;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    const-string v0, "build(...)"

    .line 10
    .line 11
    invoke-static {p0, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 12
    .line 13
    .line 14
    check-cast p0, Labiy;

    .line 15
    .line 16
    return-object p0
.end method

.method public final b(IZ)V
    .locals 0

    .line 1
    iget-object p0, p0, Laaqk;->a:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast p0, Laefp;

    .line 4
    .line 5
    invoke-virtual {p0, p1, p2}, Laefp;->s(IZ)V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public final c(ILaefu;)V
    .locals 0

    .line 1
    iget-object p0, p0, Laaqk;->a:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast p0, Laefp;

    .line 4
    .line 5
    invoke-virtual {p0, p1, p2}, Laefp;->t(ILaefu;)V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public final d(ID)V
    .locals 0

    .line 1
    iget-object p0, p0, Laaqk;->a:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast p0, Laefp;

    .line 4
    .line 5
    invoke-virtual {p0, p1, p2, p3}, Laefp;->l(ID)V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public final e(II)V
    .locals 0

    .line 1
    iget-object p0, p0, Laaqk;->a:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast p0, Laefp;

    .line 4
    .line 5
    invoke-virtual {p0, p1, p2}, Laefp;->z(II)V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public final f(II)V
    .locals 0

    .line 1
    iget-object p0, p0, Laaqk;->a:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast p0, Laefp;

    .line 4
    .line 5
    invoke-virtual {p0, p1, p2}, Laefp;->v(II)V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public final g(IJ)V
    .locals 0

    .line 1
    iget-object p0, p0, Laaqk;->a:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast p0, Laefp;

    .line 4
    .line 5
    invoke-virtual {p0, p1, p2, p3}, Laefp;->x(IJ)V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public final h(IF)V
    .locals 0

    .line 1
    iget-object p0, p0, Laaqk;->a:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast p0, Laefp;

    .line 4
    .line 5
    invoke-virtual {p0, p1, p2}, Laefp;->n(IF)V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public final i(ILjava/lang/Object;Laehl;)V
    .locals 2

    .line 1
    shl-int/lit8 p1, p1, 0x3

    .line 2
    .line 3
    check-cast p2, Laefk;

    .line 4
    .line 5
    iget-object v0, p0, Laaqk;->a:Ljava/lang/Object;

    .line 6
    .line 7
    check-cast v0, Laefp;

    .line 8
    .line 9
    or-int/lit8 v1, p1, 0x3

    .line 10
    .line 11
    invoke-virtual {v0, v1}, Laefp;->F(I)V

    .line 12
    .line 13
    .line 14
    invoke-interface {p3, p2, p0}, Laehl;->j(Ljava/lang/Object;Laaqk;)V

    .line 15
    .line 16
    .line 17
    or-int/lit8 p1, p1, 0x4

    .line 18
    .line 19
    invoke-virtual {v0, p1}, Laefp;->F(I)V

    .line 20
    .line 21
    .line 22
    return-void
.end method

.method public final j(II)V
    .locals 0

    .line 1
    iget-object p0, p0, Laaqk;->a:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast p0, Laefp;

    .line 4
    .line 5
    invoke-virtual {p0, p1, p2}, Laefp;->z(II)V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public final k(IJ)V
    .locals 0

    .line 1
    iget-object p0, p0, Laaqk;->a:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast p0, Laefp;

    .line 4
    .line 5
    invoke-virtual {p0, p1, p2, p3}, Laefp;->G(IJ)V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public final l(ILjava/lang/Object;Laehl;)V
    .locals 1

    .line 1
    shl-int/lit8 p1, p1, 0x3

    .line 2
    .line 3
    check-cast p2, Laefk;

    .line 4
    .line 5
    iget-object v0, p0, Laaqk;->a:Ljava/lang/Object;

    .line 6
    .line 7
    check-cast v0, Laefp;

    .line 8
    .line 9
    or-int/lit8 p1, p1, 0x2

    .line 10
    .line 11
    invoke-virtual {v0, p1}, Laefp;->F(I)V

    .line 12
    .line 13
    .line 14
    invoke-virtual {p2, p3}, Laefk;->b(Laehl;)I

    .line 15
    .line 16
    .line 17
    move-result p1

    .line 18
    invoke-virtual {v0, p1}, Laefp;->F(I)V

    .line 19
    .line 20
    .line 21
    invoke-interface {p3, p2, p0}, Laehl;->j(Ljava/lang/Object;Laaqk;)V

    .line 22
    .line 23
    .line 24
    return-void
.end method

.method public final m(II)V
    .locals 0

    .line 1
    iget-object p0, p0, Laaqk;->a:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast p0, Laefp;

    .line 4
    .line 5
    invoke-virtual {p0, p1, p2}, Laefp;->v(II)V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public final n(IJ)V
    .locals 0

    .line 1
    iget-object p0, p0, Laaqk;->a:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast p0, Laefp;

    .line 4
    .line 5
    invoke-virtual {p0, p1, p2, p3}, Laefp;->x(IJ)V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public final o(II)V
    .locals 1

    .line 1
    iget-object p0, p0, Laaqk;->a:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast p0, Laefp;

    .line 4
    .line 5
    shl-int/lit8 v0, p2, 0x1

    .line 6
    .line 7
    shr-int/lit8 p2, p2, 0x1f

    .line 8
    .line 9
    xor-int/2addr v0, p2

    .line 10
    invoke-virtual {p0, p1, v0}, Laefp;->E(II)V

    .line 11
    .line 12
    .line 13
    return-void
.end method

.method public final p(IJ)V
    .locals 3

    .line 1
    iget-object p0, p0, Laaqk;->a:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast p0, Laefp;

    .line 4
    .line 5
    const/4 v0, 0x1

    .line 6
    shl-long v0, p2, v0

    .line 7
    .line 8
    const/16 v2, 0x3f

    .line 9
    .line 10
    shr-long/2addr p2, v2

    .line 11
    xor-long/2addr v0, p2

    .line 12
    invoke-virtual {p0, p1, v0, v1}, Laefp;->G(IJ)V

    .line 13
    .line 14
    .line 15
    return-void
.end method

.method public final q(II)V
    .locals 0

    .line 1
    iget-object p0, p0, Laaqk;->a:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast p0, Laefp;

    .line 4
    .line 5
    invoke-virtual {p0, p1, p2}, Laefp;->E(II)V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public final r(IJ)V
    .locals 0

    .line 1
    iget-object p0, p0, Laaqk;->a:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast p0, Laefp;

    .line 4
    .line 5
    invoke-virtual {p0, p1, p2, p3}, Laefp;->G(IJ)V

    .line 6
    .line 7
    .line 8
    return-void
.end method
