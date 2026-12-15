.class final Lwuj;
.super Lwuk;
.source "PG"


# instance fields
.field volatile a:J

.field b:Lwus;

.field c:Lwus;

.field volatile d:J

.field e:Lwus;

.field f:Lwus;


# direct methods
.method public constructor <init>(Ljava/lang/ref/ReferenceQueue;Ljava/lang/Object;ILwus;)V
    .locals 0

    .line 1
    invoke-direct {p0, p1, p2, p3, p4}, Lwuk;-><init>(Ljava/lang/ref/ReferenceQueue;Ljava/lang/Object;ILwus;)V

    .line 2
    .line 3
    .line 4
    const-wide p1, 0x7fffffffffffffffL

    .line 5
    .line 6
    .line 7
    .line 8
    .line 9
    iput-wide p1, p0, Lwuj;->a:J

    .line 10
    .line 11
    sget p3, Lwur;->x:I

    .line 12
    .line 13
    sget-object p3, Lwtw;->a:Lwtw;

    .line 14
    .line 15
    iput-object p3, p0, Lwuj;->b:Lwus;

    .line 16
    .line 17
    iput-object p3, p0, Lwuj;->c:Lwus;

    .line 18
    .line 19
    iput-wide p1, p0, Lwuj;->d:J

    .line 20
    .line 21
    iput-object p3, p0, Lwuj;->e:Lwus;

    .line 22
    .line 23
    iput-object p3, p0, Lwuj;->f:Lwus;

    .line 24
    .line 25
    return-void
.end method


# virtual methods
.method public final b()J
    .locals 2

    .line 1
    iget-wide v0, p0, Lwuj;->a:J

    .line 2
    .line 3
    return-wide v0
.end method

.method public final c()J
    .locals 2

    .line 1
    iget-wide v0, p0, Lwuj;->d:J

    .line 2
    .line 3
    return-wide v0
.end method

.method public final f()Lwus;
    .locals 0

    .line 1
    iget-object p0, p0, Lwuj;->b:Lwus;

    .line 2
    .line 3
    return-object p0
.end method

.method public final g()Lwus;
    .locals 0

    .line 1
    iget-object p0, p0, Lwuj;->e:Lwus;

    .line 2
    .line 3
    return-object p0
.end method

.method public final h()Lwus;
    .locals 0

    .line 1
    iget-object p0, p0, Lwuj;->c:Lwus;

    .line 2
    .line 3
    return-object p0
.end method

.method public final i()Lwus;
    .locals 0

    .line 1
    iget-object p0, p0, Lwuj;->f:Lwus;

    .line 2
    .line 3
    return-object p0
.end method

.method public final k(J)V
    .locals 0

    .line 1
    iput-wide p1, p0, Lwuj;->a:J

    .line 2
    .line 3
    return-void
.end method

.method public final l(Lwus;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lwuj;->b:Lwus;

    .line 2
    .line 3
    return-void
.end method

.method public final m(Lwus;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lwuj;->e:Lwus;

    .line 2
    .line 3
    return-void
.end method

.method public final n(Lwus;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lwuj;->c:Lwus;

    .line 2
    .line 3
    return-void
.end method

.method public final o(Lwus;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lwuj;->f:Lwus;

    .line 2
    .line 3
    return-void
.end method

.method public final q(J)V
    .locals 0

    .line 1
    iput-wide p1, p0, Lwuj;->d:J

    .line 2
    .line 3
    return-void
.end method
