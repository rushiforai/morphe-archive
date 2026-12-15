.class public Ladlv;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field private final a:Ladbg;

.field public final e:Ladbg;

.field public final f:Ladbg;


# direct methods
.method public constructor <init>()V
    .locals 3

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    sget-object v0, Ladbh;->a:Ladbh;

    .line 5
    .line 6
    new-instance v1, Ladbg;

    .line 7
    .line 8
    invoke-direct {v1, p0, v0}, Ladbg;-><init>(Ljava/lang/Object;Lacyz;)V

    .line 9
    .line 10
    .line 11
    iput-object v1, p0, Ladlv;->e:Ladbg;

    .line 12
    .line 13
    new-instance v1, Ladbg;

    .line 14
    .line 15
    invoke-direct {v1, p0, v0}, Ladbg;-><init>(Ljava/lang/Object;Lacyz;)V

    .line 16
    .line 17
    .line 18
    iput-object v1, p0, Ladlv;->f:Ladbg;

    .line 19
    .line 20
    new-instance v1, Ladbg;

    .line 21
    .line 22
    const/4 v2, 0x0

    .line 23
    invoke-direct {v1, v2, v0}, Ladbg;-><init>(Ljava/lang/Object;Lacyz;)V

    .line 24
    .line 25
    .line 26
    iput-object v1, p0, Ladlv;->a:Ladbg;

    .line 27
    .line 28
    return-void
.end method

.method private final a()Ladlv;
    .locals 7

    .line 1
    :goto_0
    iget-object v0, p0, Ladlv;->f:Ladbg;

    .line 2
    .line 3
    iget-object v1, v0, Ladbg;->a:Ljava/lang/Object;

    .line 4
    .line 5
    check-cast v1, Ladlv;

    .line 6
    .line 7
    const/4 v2, 0x0

    .line 8
    move-object v3, v1

    .line 9
    move-object v4, v2

    .line 10
    :goto_1
    iget-object v5, v3, Ladlv;->e:Ladbg;

    .line 11
    .line 12
    iget-object v5, v5, Ladbg;->a:Ljava/lang/Object;

    .line 13
    .line 14
    if-ne v5, p0, :cond_1

    .line 15
    .line 16
    if-eq v1, v3, :cond_0

    .line 17
    .line 18
    invoke-virtual {v0, v1, v3}, Ladbg;->d(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 19
    .line 20
    .line 21
    move-result v0

    .line 22
    if-eqz v0, :cond_3

    .line 23
    .line 24
    :cond_0
    move-object v2, v3

    .line 25
    goto :goto_2

    .line 26
    :cond_1
    invoke-virtual {p0}, Ladlv;->jC()Z

    .line 27
    .line 28
    .line 29
    move-result v6

    .line 30
    if-eqz v6, :cond_2

    .line 31
    .line 32
    :goto_2
    return-object v2

    .line 33
    :cond_2
    instance-of v6, v5, Ladlz;

    .line 34
    .line 35
    if-eqz v6, :cond_5

    .line 36
    .line 37
    if-eqz v4, :cond_4

    .line 38
    .line 39
    check-cast v5, Ladlz;

    .line 40
    .line 41
    iget-object v5, v5, Ladlz;->a:Ladlv;

    .line 42
    .line 43
    iget-object v6, v4, Ladlv;->e:Ladbg;

    .line 44
    .line 45
    invoke-virtual {v6, v3, v5}, Ladbg;->d(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 46
    .line 47
    .line 48
    move-result v3

    .line 49
    if-eqz v3, :cond_3

    .line 50
    .line 51
    move-object v3, v4

    .line 52
    move-object v4, v2

    .line 53
    goto :goto_3

    .line 54
    :cond_3
    goto :goto_0

    .line 55
    :cond_4
    iget-object v3, v3, Ladlv;->f:Ladbg;

    .line 56
    .line 57
    iget-object v3, v3, Ladbg;->a:Ljava/lang/Object;

    .line 58
    .line 59
    check-cast v3, Ladlv;

    .line 60
    .line 61
    goto :goto_3

    .line 62
    :cond_5
    if-nez v5, :cond_6

    .line 63
    .line 64
    const-string v4, "null cannot be cast to non-null type kotlinx.coroutines.internal.LockFreeLinkedListNode"

    .line 65
    .line 66
    invoke-static {v4}, Lacyo;->h(Ljava/lang/String;)V

    .line 67
    .line 68
    .line 69
    :cond_6
    check-cast v5, Ladlv;

    .line 70
    .line 71
    move-object v4, v3

    .line 72
    move-object v3, v5

    .line 73
    :goto_3
    goto :goto_1
.end method


# virtual methods
.method public final f()Ljava/lang/Object;
    .locals 0

    .line 1
    iget-object p0, p0, Ladlv;->e:Ladbg;

    .line 2
    .line 3
    iget-object p0, p0, Ladbg;->a:Ljava/lang/Object;

    .line 4
    .line 5
    return-object p0
.end method

.method public final g()Ladlv;
    .locals 1

    .line 1
    invoke-virtual {p0}, Ladlv;->f()Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    instance-of v0, p0, Ladlz;

    .line 6
    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    move-object v0, p0

    .line 10
    check-cast v0, Ladlz;

    .line 11
    .line 12
    goto :goto_0

    .line 13
    :cond_0
    const/4 v0, 0x0

    .line 14
    :goto_0
    if-nez v0, :cond_2

    .line 15
    .line 16
    if-nez p0, :cond_1

    .line 17
    .line 18
    const-string v0, "null cannot be cast to non-null type kotlinx.coroutines.internal.LockFreeLinkedListNode"

    .line 19
    .line 20
    invoke-static {v0}, Lacyo;->h(Ljava/lang/String;)V

    .line 21
    .line 22
    .line 23
    :cond_1
    check-cast p0, Ladlv;

    .line 24
    .line 25
    goto :goto_1

    .line 26
    :cond_2
    iget-object p0, v0, Ladlz;->a:Ladlv;

    .line 27
    .line 28
    :goto_1
    return-object p0
.end method

.method public final h()Ladlv;
    .locals 1

    .line 1
    invoke-direct {p0}, Ladlv;->a()Ladlv;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    iget-object p0, p0, Ladlv;->f:Ladbg;

    .line 8
    .line 9
    iget-object p0, p0, Ladbg;->a:Ljava/lang/Object;

    .line 10
    .line 11
    check-cast p0, Ladlv;

    .line 12
    .line 13
    move-object v0, p0

    .line 14
    :goto_0
    invoke-virtual {v0}, Ladlv;->jC()Z

    .line 15
    .line 16
    .line 17
    move-result p0

    .line 18
    if-eqz p0, :cond_0

    .line 19
    .line 20
    iget-object p0, v0, Ladlv;->f:Ladbg;

    .line 21
    .line 22
    iget-object p0, p0, Ladbg;->a:Ljava/lang/Object;

    .line 23
    .line 24
    move-object v0, p0

    .line 25
    check-cast v0, Ladlv;

    .line 26
    .line 27
    goto :goto_0

    .line 28
    :cond_0
    return-object v0
.end method

.method public final i()Ladlz;
    .locals 2

    .line 1
    iget-object v0, p0, Ladlv;->a:Ladbg;

    .line 2
    .line 3
    iget-object v1, v0, Ladbg;->a:Ljava/lang/Object;

    .line 4
    .line 5
    check-cast v1, Ladlz;

    .line 6
    .line 7
    if-nez v1, :cond_0

    .line 8
    .line 9
    new-instance v1, Ladlz;

    .line 10
    .line 11
    invoke-direct {v1, p0}, Ladlz;-><init>(Ladlv;)V

    .line 12
    .line 13
    .line 14
    invoke-virtual {v0, v1}, Ladbg;->b(Ljava/lang/Object;)V

    .line 15
    .line 16
    .line 17
    :cond_0
    return-object v1
.end method

.method public final j(I)V
    .locals 1

    .line 1
    new-instance v0, Ladls;

    .line 2
    .line 3
    invoke-direct {v0, p1}, Ladls;-><init>(I)V

    .line 4
    .line 5
    .line 6
    invoke-virtual {p0, v0, p1}, Ladlv;->l(Ladlv;I)Z

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method public jC()Z
    .locals 0

    .line 1
    invoke-virtual {p0}, Ladlv;->f()Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    instance-of p0, p0, Ladlz;

    .line 6
    .line 7
    return p0
.end method

.method public final k(Ladlv;)V
    .locals 3

    .line 1
    :goto_0
    iget-object v0, p1, Ladlv;->f:Ladbg;

    .line 2
    .line 3
    iget-object v1, v0, Ladbg;->a:Ljava/lang/Object;

    .line 4
    .line 5
    check-cast v1, Ladlv;

    .line 6
    .line 7
    invoke-virtual {p0}, Ladlv;->f()Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    move-result-object v2

    .line 11
    if-ne v2, p1, :cond_0

    .line 12
    .line 13
    invoke-virtual {v0, v1, p0}, Ladbg;->d(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 14
    .line 15
    .line 16
    move-result v0

    .line 17
    if-eqz v0, :cond_1

    .line 18
    .line 19
    invoke-virtual {p0}, Ladlv;->jC()Z

    .line 20
    .line 21
    .line 22
    move-result p0

    .line 23
    if-eqz p0, :cond_0

    .line 24
    .line 25
    invoke-direct {p1}, Ladlv;->a()Ladlv;

    .line 26
    .line 27
    .line 28
    :cond_0
    return-void

    .line 29
    :cond_1
    goto :goto_0
.end method

.method public final l(Ladlv;I)Z
    .locals 3

    .line 1
    :goto_0
    invoke-virtual {p0}, Ladlv;->h()Ladlv;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    instance-of v1, v0, Ladls;

    .line 6
    .line 7
    const/4 v2, 0x1

    .line 8
    if-eqz v1, :cond_1

    .line 9
    .line 10
    move-object p0, v0

    .line 11
    check-cast p0, Ladls;

    .line 12
    .line 13
    iget p0, p0, Ladls;->a:I

    .line 14
    .line 15
    and-int/2addr p0, p2

    .line 16
    const/4 v1, 0x0

    .line 17
    if-nez p0, :cond_0

    .line 18
    .line 19
    invoke-virtual {v0, p1, p2}, Ladlv;->l(Ladlv;I)Z

    .line 20
    .line 21
    .line 22
    move-result p0

    .line 23
    if-nez p0, :cond_3

    .line 24
    .line 25
    :cond_0
    move v2, v1

    .line 26
    goto :goto_1

    .line 27
    :cond_1
    iget-object v1, p1, Ladlv;->f:Ladbg;

    .line 28
    .line 29
    invoke-virtual {v1, v0}, Ladbg;->b(Ljava/lang/Object;)V

    .line 30
    .line 31
    .line 32
    iget-object v1, p1, Ladlv;->e:Ladbg;

    .line 33
    .line 34
    invoke-virtual {v1, p0}, Ladbg;->b(Ljava/lang/Object;)V

    .line 35
    .line 36
    .line 37
    iget-object v0, v0, Ladlv;->e:Ladbg;

    .line 38
    .line 39
    invoke-virtual {v0, p0, p1}, Ladbg;->d(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 40
    .line 41
    .line 42
    move-result v0

    .line 43
    if-nez v0, :cond_2

    .line 44
    .line 45
    goto :goto_0

    .line 46
    :cond_2
    invoke-virtual {p1, p0}, Ladlv;->k(Ladlv;)V

    .line 47
    .line 48
    .line 49
    :cond_3
    :goto_1
    return v2
.end method

.method public final m()V
    .locals 4

    .line 1
    :goto_0
    invoke-virtual {p0}, Ladlv;->f()Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    instance-of v1, v0, Ladlz;

    .line 6
    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    check-cast v0, Ladlz;

    .line 10
    .line 11
    iget-object p0, v0, Ladlz;->a:Ladlv;

    .line 12
    .line 13
    goto :goto_1

    .line 14
    :cond_0
    if-ne v0, p0, :cond_1

    .line 15
    .line 16
    check-cast v0, Ladlv;

    .line 17
    .line 18
    goto :goto_1

    .line 19
    :cond_1
    if-nez v0, :cond_2

    .line 20
    .line 21
    const-string v1, "null cannot be cast to non-null type kotlinx.coroutines.internal.LockFreeLinkedListNode"

    .line 22
    .line 23
    invoke-static {v1}, Lacyo;->h(Ljava/lang/String;)V

    .line 24
    .line 25
    .line 26
    :cond_2
    move-object v1, v0

    .line 27
    check-cast v1, Ladlv;

    .line 28
    .line 29
    invoke-virtual {v1}, Ladlv;->i()Ladlz;

    .line 30
    .line 31
    .line 32
    move-result-object v2

    .line 33
    iget-object v3, p0, Ladlv;->e:Ladbg;

    .line 34
    .line 35
    invoke-virtual {v3, v0, v2}, Ladbg;->d(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 36
    .line 37
    .line 38
    move-result v0

    .line 39
    if-eqz v0, :cond_3

    .line 40
    .line 41
    invoke-direct {v1}, Ladlv;->a()Ladlv;

    .line 42
    .line 43
    .line 44
    :goto_1
    return-void

    .line 45
    :cond_3
    goto :goto_0
.end method

.method public toString()Ljava/lang/String;
    .locals 2

    .line 1
    new-instance v0, Ladlu;

    .line 2
    .line 3
    invoke-direct {v0, p0}, Ladlu;-><init>(Ljava/lang/Object;)V

    .line 4
    .line 5
    .line 6
    invoke-static {p0}, Ladcl;->b(Ljava/lang/Object;)Ljava/lang/String;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    new-instance v1, Ljava/lang/StringBuilder;

    .line 11
    .line 12
    invoke-direct {v1}, Ljava/lang/StringBuilder;-><init>()V

    .line 13
    .line 14
    .line 15
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 16
    .line 17
    .line 18
    const/16 v0, 0x40

    .line 19
    .line 20
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 21
    .line 22
    .line 23
    invoke-virtual {v1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 24
    .line 25
    .line 26
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    return-object p0
.end method
