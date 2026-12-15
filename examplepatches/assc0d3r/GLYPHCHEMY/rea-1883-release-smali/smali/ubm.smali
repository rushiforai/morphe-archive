.class public final Lubm;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Luau;


# instance fields
.field public final a:Ljava/util/concurrent/Executor;

.field public final b:Lvow;

.field private final c:Lucg;


# direct methods
.method public constructor <init>(Lucg;Lvow;Ljava/util/concurrent/Executor;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lubm;->c:Lucg;

    .line 5
    .line 6
    iput-object p2, p0, Lubm;->b:Lvow;

    .line 7
    .line 8
    iput-object p3, p0, Lubm;->a:Ljava/util/concurrent/Executor;

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final a(Ltxq;)Lycb;
    .locals 4

    .line 1
    sget v0, Lucy;->a:I

    .line 2
    .line 3
    iget-object v0, p0, Lubm;->c:Lucg;

    .line 4
    .line 5
    invoke-virtual {v0}, Lucg;->d()J

    .line 6
    .line 7
    .line 8
    move-result-wide v0

    .line 9
    const-wide/16 v2, 0x3e8

    .line 10
    .line 11
    div-long/2addr v0, v2

    .line 12
    iget-wide v2, p1, Ltxq;->k:J

    .line 13
    .line 14
    add-long/2addr v0, v2

    .line 15
    invoke-static {p1, v0, v1}, Lvki;->X(Ltxq;J)Ltxq;

    .line 16
    .line 17
    .line 18
    move-result-object p1

    .line 19
    new-instance v0, Ljava/util/ArrayList;

    .line 20
    .line 21
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 22
    .line 23
    .line 24
    invoke-interface {v0, p1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 25
    .line 26
    .line 27
    invoke-virtual {p0, v0}, Lubm;->m(Ljava/util/List;)Lycb;

    .line 28
    .line 29
    .line 30
    move-result-object p0

    .line 31
    return-object p0
.end method

.method public final b()Lycb;
    .locals 3

    .line 1
    invoke-virtual {p0}, Lubm;->k()Lycb;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-static {v0}, Luds;->d(Lycb;)Luds;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    new-instance v1, Lubi;

    .line 10
    .line 11
    const/4 v2, 0x2

    .line 12
    invoke-direct {v1, p0, v2}, Lubi;-><init>(Ljava/lang/Object;I)V

    .line 13
    .line 14
    .line 15
    iget-object p0, p0, Lubm;->a:Ljava/util/concurrent/Executor;

    .line 16
    .line 17
    invoke-virtual {v0, v1, p0}, Luds;->g(Lyah;Ljava/util/concurrent/Executor;)Luds;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    return-object p0
.end method

.method public final c()Lycb;
    .locals 4

    .line 1
    new-instance v0, Ljava/util/ArrayList;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 4
    .line 5
    .line 6
    new-instance v1, Luam;

    .line 7
    .line 8
    const/16 v2, 0xf

    .line 9
    .line 10
    invoke-direct {v1, v0, v2}, Luam;-><init>(Ljava/lang/Object;I)V

    .line 11
    .line 12
    .line 13
    iget-object v2, p0, Lubm;->a:Ljava/util/concurrent/Executor;

    .line 14
    .line 15
    iget-object p0, p0, Lubm;->b:Lvow;

    .line 16
    .line 17
    invoke-virtual {p0, v1, v2}, Lvow;->a(Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    invoke-static {p0}, Luds;->d(Lycb;)Luds;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    new-instance v1, Luam;

    .line 26
    .line 27
    const/16 v3, 0x10

    .line 28
    .line 29
    invoke-direct {v1, v0, v3}, Luam;-><init>(Ljava/lang/Object;I)V

    .line 30
    .line 31
    .line 32
    invoke-virtual {p0, v1, v2}, Luds;->e(Lwqz;Ljava/util/concurrent/Executor;)Luds;

    .line 33
    .line 34
    .line 35
    move-result-object p0

    .line 36
    return-object p0
.end method

.method public final d()Lycb;
    .locals 4

    .line 1
    new-instance v0, Ljava/util/ArrayList;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 4
    .line 5
    .line 6
    new-instance v1, Luam;

    .line 7
    .line 8
    const/16 v2, 0xb

    .line 9
    .line 10
    invoke-direct {v1, v0, v2}, Luam;-><init>(Ljava/lang/Object;I)V

    .line 11
    .line 12
    .line 13
    iget-object v2, p0, Lubm;->a:Ljava/util/concurrent/Executor;

    .line 14
    .line 15
    iget-object p0, p0, Lubm;->b:Lvow;

    .line 16
    .line 17
    invoke-virtual {p0, v1, v2}, Lvow;->a(Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    invoke-static {p0}, Luds;->d(Lycb;)Luds;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    new-instance v1, Luam;

    .line 26
    .line 27
    const/16 v3, 0xc

    .line 28
    .line 29
    invoke-direct {v1, v0, v3}, Luam;-><init>(Ljava/lang/Object;I)V

    .line 30
    .line 31
    .line 32
    invoke-virtual {p0, v1, v2}, Luds;->e(Lwqz;Ljava/util/concurrent/Executor;)Luds;

    .line 33
    .line 34
    .line 35
    move-result-object p0

    .line 36
    return-object p0
.end method

.method public final e()Lycb;
    .locals 3

    .line 1
    iget-object v0, p0, Lubm;->b:Lvow;

    .line 2
    .line 3
    invoke-virtual {v0}, Lvow;->d()Lycb;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    new-instance v1, Ltyp;

    .line 8
    .line 9
    const/16 v2, 0x14

    .line 10
    .line 11
    invoke-direct {v1, v2}, Ltyp;-><init>(I)V

    .line 12
    .line 13
    .line 14
    iget-object p0, p0, Lubm;->a:Ljava/util/concurrent/Executor;

    .line 15
    .line 16
    invoke-static {v0, v1, p0}, Lwcs;->H(Lycb;Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    return-object p0
.end method

.method public final f()Lycb;
    .locals 0

    .line 1
    sget-object p0, Lybx;->a:Lycb;

    .line 2
    .line 3
    return-object p0
.end method

.method public final g(Ltxx;)Lycb;
    .locals 3

    .line 1
    invoke-static {p1}, Lvki;->V(Ltxx;)Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    iget-object v0, p0, Lubm;->b:Lvow;

    .line 6
    .line 7
    invoke-virtual {v0}, Lvow;->d()Lycb;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    new-instance v1, Luam;

    .line 12
    .line 13
    const/16 v2, 0xd

    .line 14
    .line 15
    invoke-direct {v1, p1, v2}, Luam;-><init>(Ljava/lang/Object;I)V

    .line 16
    .line 17
    .line 18
    iget-object p0, p0, Lubm;->a:Ljava/util/concurrent/Executor;

    .line 19
    .line 20
    invoke-static {v0, v1, p0}, Lwcs;->H(Lycb;Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    return-object p0
.end method

.method public final h(Ltxx;)Lycb;
    .locals 3

    .line 1
    invoke-static {p1}, Lvki;->V(Ltxx;)Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    iget-object v0, p0, Lubm;->b:Lvow;

    .line 6
    .line 7
    invoke-virtual {v0}, Lvow;->d()Lycb;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    new-instance v1, Luam;

    .line 12
    .line 13
    const/16 v2, 0x9

    .line 14
    .line 15
    invoke-direct {v1, p1, v2}, Luam;-><init>(Ljava/lang/Object;I)V

    .line 16
    .line 17
    .line 18
    iget-object p0, p0, Lubm;->a:Ljava/util/concurrent/Executor;

    .line 19
    .line 20
    invoke-static {v0, v1, p0}, Lwcs;->H(Lycb;Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    return-object p0
.end method

.method public final i(Ltxx;)Lycb;
    .locals 2

    .line 1
    invoke-static {p1}, Lvki;->V(Ltxx;)Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    new-instance v0, Luam;

    .line 6
    .line 7
    const/16 v1, 0xe

    .line 8
    .line 9
    invoke-direct {v0, p1, v1}, Luam;-><init>(Ljava/lang/Object;I)V

    .line 10
    .line 11
    .line 12
    iget-object p1, p0, Lubm;->a:Ljava/util/concurrent/Executor;

    .line 13
    .line 14
    iget-object p0, p0, Lubm;->b:Lvow;

    .line 15
    .line 16
    invoke-virtual {p0, v0, p1}, Lvow;->a(Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    invoke-static {p0}, Luds;->d(Lycb;)Luds;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    new-instance v0, Lubl;

    .line 25
    .line 26
    const/4 v1, 0x5

    .line 27
    invoke-direct {v0, v1}, Lubl;-><init>(I)V

    .line 28
    .line 29
    .line 30
    invoke-virtual {p0, v0, p1}, Luds;->e(Lwqz;Ljava/util/concurrent/Executor;)Luds;

    .line 31
    .line 32
    .line 33
    move-result-object p0

    .line 34
    new-instance v0, Lubl;

    .line 35
    .line 36
    const/4 v1, 0x6

    .line 37
    invoke-direct {v0, v1}, Lubl;-><init>(I)V

    .line 38
    .line 39
    .line 40
    const-class v1, Ljava/io/IOException;

    .line 41
    .line 42
    invoke-virtual {p0, v1, v0, p1}, Luds;->a(Ljava/lang/Class;Lwqz;Ljava/util/concurrent/Executor;)Luds;

    .line 43
    .line 44
    .line 45
    move-result-object p0

    .line 46
    return-object p0
.end method

.method public final j(Ljava/util/List;)Lycb;
    .locals 2

    .line 1
    new-instance v0, Luam;

    .line 2
    .line 3
    const/16 v1, 0xa

    .line 4
    .line 5
    invoke-direct {v0, p1, v1}, Luam;-><init>(Ljava/lang/Object;I)V

    .line 6
    .line 7
    .line 8
    iget-object p1, p0, Lubm;->a:Ljava/util/concurrent/Executor;

    .line 9
    .line 10
    iget-object p0, p0, Lubm;->b:Lvow;

    .line 11
    .line 12
    invoke-virtual {p0, v0, p1}, Lvow;->a(Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    invoke-static {p0}, Luds;->d(Lycb;)Luds;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    new-instance v0, Ltyp;

    .line 21
    .line 22
    const/16 v1, 0x12

    .line 23
    .line 24
    invoke-direct {v0, v1}, Ltyp;-><init>(I)V

    .line 25
    .line 26
    .line 27
    invoke-virtual {p0, v0, p1}, Luds;->e(Lwqz;Ljava/util/concurrent/Executor;)Luds;

    .line 28
    .line 29
    .line 30
    move-result-object p0

    .line 31
    new-instance v0, Ltyp;

    .line 32
    .line 33
    const/16 v1, 0x13

    .line 34
    .line 35
    invoke-direct {v0, v1}, Ltyp;-><init>(I)V

    .line 36
    .line 37
    .line 38
    const-class v1, Ljava/io/IOException;

    .line 39
    .line 40
    invoke-virtual {p0, v1, v0, p1}, Luds;->a(Ljava/lang/Class;Lwqz;Ljava/util/concurrent/Executor;)Luds;

    .line 41
    .line 42
    .line 43
    move-result-object p0

    .line 44
    return-object p0
.end method

.method public final k()Lycb;
    .locals 2

    .line 1
    new-instance v0, Lubl;

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    invoke-direct {v0, v1}, Lubl;-><init>(I)V

    .line 5
    .line 6
    .line 7
    iget-object v1, p0, Lubm;->a:Ljava/util/concurrent/Executor;

    .line 8
    .line 9
    iget-object p0, p0, Lubm;->b:Lvow;

    .line 10
    .line 11
    invoke-virtual {p0, v0, v1}, Lvow;->a(Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    return-object p0
.end method

.method public final l(Ltxx;Ltxq;)Lycb;
    .locals 3

    .line 1
    invoke-static {p1}, Lvki;->V(Ltxx;)Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    new-instance v0, Ltci;

    .line 6
    .line 7
    const/16 v1, 0x9

    .line 8
    .line 9
    const/4 v2, 0x0

    .line 10
    invoke-direct {v0, p1, p2, v1, v2}, Ltci;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 11
    .line 12
    .line 13
    iget-object p1, p0, Lubm;->a:Ljava/util/concurrent/Executor;

    .line 14
    .line 15
    iget-object p0, p0, Lubm;->b:Lvow;

    .line 16
    .line 17
    invoke-virtual {p0, v0, p1}, Lvow;->a(Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    invoke-static {p0}, Luds;->d(Lycb;)Luds;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    new-instance p2, Lubl;

    .line 26
    .line 27
    const/4 v0, 0x2

    .line 28
    invoke-direct {p2, v0}, Lubl;-><init>(I)V

    .line 29
    .line 30
    .line 31
    invoke-virtual {p0, p2, p1}, Luds;->e(Lwqz;Ljava/util/concurrent/Executor;)Luds;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    new-instance p2, Lubl;

    .line 36
    .line 37
    const/4 v0, 0x3

    .line 38
    invoke-direct {p2, v0}, Lubl;-><init>(I)V

    .line 39
    .line 40
    .line 41
    const-class v0, Ljava/io/IOException;

    .line 42
    .line 43
    invoke-virtual {p0, v0, p2, p1}, Luds;->a(Ljava/lang/Class;Lwqz;Ljava/util/concurrent/Executor;)Luds;

    .line 44
    .line 45
    .line 46
    move-result-object p0

    .line 47
    return-object p0
.end method

.method public final m(Ljava/util/List;)Lycb;
    .locals 2

    .line 1
    new-instance v0, Luam;

    .line 2
    .line 3
    const/16 v1, 0x8

    .line 4
    .line 5
    invoke-direct {v0, p1, v1}, Luam;-><init>(Ljava/lang/Object;I)V

    .line 6
    .line 7
    .line 8
    iget-object p1, p0, Lubm;->a:Ljava/util/concurrent/Executor;

    .line 9
    .line 10
    iget-object p0, p0, Lubm;->b:Lvow;

    .line 11
    .line 12
    invoke-virtual {p0, v0, p1}, Lvow;->a(Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    invoke-static {p0}, Luds;->d(Lycb;)Luds;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    new-instance v0, Lubl;

    .line 21
    .line 22
    const/4 v1, 0x0

    .line 23
    invoke-direct {v0, v1}, Lubl;-><init>(I)V

    .line 24
    .line 25
    .line 26
    invoke-virtual {p0, v0, p1}, Luds;->e(Lwqz;Ljava/util/concurrent/Executor;)Luds;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    new-instance v0, Lubl;

    .line 31
    .line 32
    const/4 v1, 0x4

    .line 33
    invoke-direct {v0, v1}, Lubl;-><init>(I)V

    .line 34
    .line 35
    .line 36
    const-class v1, Ljava/io/IOException;

    .line 37
    .line 38
    invoke-virtual {p0, v1, v0, p1}, Luds;->a(Ljava/lang/Class;Lwqz;Ljava/util/concurrent/Executor;)Luds;

    .line 39
    .line 40
    .line 41
    move-result-object p0

    .line 42
    return-object p0
.end method
